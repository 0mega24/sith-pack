package com.glodblock.github.modularbees.dynamic;

import net.minecraft.network.chat.Component;
import net.minecraft.server.packs.PackType;
import net.minecraft.server.packs.repository.Pack;
import net.minecraft.server.packs.repository.PackSource;
import net.minecraft.server.packs.repository.RepositorySource;

import java.util.function.Consumer;

public record MBPackSource(String name, PackType type, Pack.ResourcesSupplier resources) implements RepositorySource {

    @Override
    public void loadPacks(Consumer<Pack> onLoad) {
        onLoad.accept(Pack.readMetaAndCreate(
                this.name,
                Component.literal(this.name),
                true,
                this.resources,
                this.type,
                Pack.Position.BOTTOM,
                PackSource.BUILT_IN
        ));
    }

}
