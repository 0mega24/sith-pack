package com.glodblock.github.modularbees.network;

import com.glodblock.github.glodium.network.packet.CGenericPacket;

public class CMBGenericPacket extends CGenericPacket {

    public CMBGenericPacket() {
        // NO-OP
    }

    public CMBGenericPacket(String name) {
        super(name);
    }

    public CMBGenericPacket(String name, Object... paras) {
        super(name, paras);
    }
}
