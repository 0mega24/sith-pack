package com.glodblock.github.modularbees.network;

import com.glodblock.github.modularbees.ModularBees;
import com.glodblock.github.glodium.network.NetworkHandler;
import com.glodblock.github.glodium.network.packet.CGenericPacket;
import com.glodblock.github.glodium.network.packet.SGenericPacket;

public class MBNetworkHandler extends NetworkHandler {

    public static final MBNetworkHandler INSTANCE = new MBNetworkHandler();

    public MBNetworkHandler() {
        super(ModularBees.MODID);
        registerPacket(SGenericPacket.class, SMBGenericPacket::new);
        registerPacket(CGenericPacket.class, CMBGenericPacket::new);
        registerPacket(SMBFieldAutoUpdate.class, SMBFieldAutoUpdate::new);
        registerPacket(SMBHighlighter.class, SMBHighlighter::new);
    }

}
