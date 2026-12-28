# Sithcraft Makefile. `make` or `make help` lists the targets. Needs Python 3 with Pillow, packwiz, JDK 17 and gh.

SHELL := bash
.SHELLFLAGS := -euo pipefail -c
.DELETE_ON_ERROR:
.DEFAULT_GOAL := help
.SUFFIXES:
MAKEFLAGS += --warn-undefined-variables --no-builtin-rules --no-print-directory

VERSION := $(shell sed -n 's/^version = "\(.*\)"/\1/p' pack/pack.toml)
LAST := $(shell git describe --tags --match 'v*' --abbrev=0 2>/dev/null || true)
N ?=

.PHONY: help
help: ## Show this help
	@awk 'BEGIN {FS = ":.*?## "; printf "Usage: make <verb> [VAR=value]\n"} \
	  /^##@/ {printf "\n\033[1m%s\033[0m\n", substr($$0, 5)} \
	  /^[a-z0-9\/]+:.*?## / {printf "  \033[36m%-10s\033[0m %s\n", $$1, $$2}' $(MAKEFILE_LIST)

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
	cd mods && ./gradlew build && ./gradlew :companion:runGameTestServer

##@ Release
.PHONY: jar packs release
jar: ## Before the merge: upload Sith Companion as mods-N and point the pack at it (N=number)
	@[ -n "$(N)" ] || { echo "usage: make jar N=3"; exit 2; }
	python3 tools/jar.py $(N)
	cd pack && packwiz refresh

packs: ## Before the merge: upload the resource packs as packs-N and point the pack and the server at them (N=number)
	@[ -n "$(N)" ] || { echo "usage: make packs N=2"; exit 2; }
	python3 tools/respack.py $(N)
	cd pack && packwiz refresh

release: check instance ## After the merge: tag main with the notes from CHANGELOG.md
	@[ "$$(git branch --show-current)" = main ] && [ -z "$$(git status --porcelain)" ] || { echo "only from main without open changes"; exit 1; }
	git fetch -q origin main && git diff --quiet origin/main
	awk '/^## /{on = ($$2 == "$(VERSION)"); next} on' CHANGELOG.md > out/notes.md
	@grep -q . out/notes.md || { echo "CHANGELOG.md says nothing about $(VERSION)"; exit 1; }
	git push -q origin main:release # the launchers read this branch, the server the tag of the newest release
	gh release create "v$(VERSION)" out/Sithcraft.zip --title "Sithcraft $(VERSION)" --notes-file out/notes.md --latest
