package com.glodblock.github.modularbees.network;

import com.glodblock.github.glodium.network.packet.SGenericPacket;

public class SMBGenericPacket extends SGenericPacket {

    public SMBGenericPacket() {
        // NO-OP
    }

    public SMBGenericPacket(String name) {
        super(name);
    }

    public SMBGenericPacket(String name, Object... paras) {
        super(name, paras);
    }

}
