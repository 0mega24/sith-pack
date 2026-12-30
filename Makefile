# Sithcraft Makefile. `make` or `make help` lists the targets. Needs Python 3 with Pillow, packwiz, JDK 17 and gh.

SHELL := bash
.SHELLFLAGS := -euo pipefail -c
.DELETE_ON_ERROR:
.DEFAULT_GOAL := help
.SUFFIXES:
MAKEFLAGS += --warn-undefined-variables --no-builtin-rules --no-print-directory

LAST := $(shell git tag -l 'v*' --sort=-version:refname | head -n 1)
URL ?=

.PHONY: help
help: ## Show this help
	@awk 'BEGIN {FS = ":.*?## "; printf "Usage: make <verb> [VAR=value]\n"} \
	  /^##@/ {printf "\n\033[1m%s\033[0m\n", substr($$0, 5)} \
	  /^[a-z0-9\/]+:.*?## / {printf "  \033[36m%-15s\033[0m %s\n", $$1, $$2}' $(MAKEFILE_LIST)

##@ Build
.PHONY: book instance
book: ## Write the quest book from quests/
	python3 quests/build.py pack
	cd pack && packwiz refresh

instance: ## Write out/Sithcraft.zip, the file that players import
	python3 tools/prism.py out/Sithcraft.zip

##@ Quality
.PHONY: check test
check: ## Is pack/ complete, and is nothing gone that a saved world uses?
	python3 tools/check.py $(LAST)

test: ## Build the Java mods and play through their tests
	cd mods && ./gradlew build
	@# Gradle calls it a success when a mod does not load and no test runs
	cd mods && ./gradlew :companion:runGameTestServer | tee build/game-tests.log
	@grep -aq "required tests passed" mods/build/game-tests.log || { echo "the game tests did not run or did not pass"; exit 1; }

##@ Release
.PHONY: files release release/publish
files: ## What players would get, in out/release (URL=http://localhost:8000/files to try it in a game)
	cd mods && ./gradlew :companion:assemble :justdirethings:assemble :modularbees:assemble
	python3 tools/release.py files $(URL)

release: ## After the merge: GitHub builds our mods from main and gives them to the players and the server
	@git fetch -q origin main && [ "$$(git rev-parse HEAD)" = "$$(git rev-parse origin/main)" ] || { echo "only from the newest main"; exit 1; }
	git diff --quiet $(LAST) HEAD -- mods || $(MAKE) test
	gh workflow run release.yml --ref main
	@sleep 5
	gh run watch --exit-status "$$(gh run list -w release.yml -e workflow_dispatch -L 1 --json databaseId --jq '.[0].databaseId')"

release/publish: ## Put out/release online; only the workflow runs this
	python3 tools/release.py publish
