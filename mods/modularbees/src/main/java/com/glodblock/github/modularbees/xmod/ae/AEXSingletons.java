package com.glodblock.github.modularbees.xmod.ae;

import com.glodblock.github.modularbees.common.MBRegistryHandler;
import com.glodblock.github.modularbees.xmod.ae.blocks.BlockMECentrifugeExport;
import com.glodblock.github.modularbees.xmod.ae.blocks.BlockMECentrifugeImport;
import com.glodblock.github.modularbees.xmod.ae.blocks.BlockMEHiveExport;
import com.glodblock.github.modularbees.xmod.ae.blocks.BlockMEHiveImport;
import com.glodblock.github.modularbees.xmod.ae.tileentities.TileMECentrifugeExport;
import com.glodblock.github.modularbees.xmod.ae.tileentities.TileMECentrifugeImport;
import com.glodblock.github.modularbees.xmod.ae.tileentities.TileMEHiveExport;
import com.glodblock.github.modularbees.xmod.ae.tileentities.TileMEHiveImport;

public class AEXSingletons {

    public static BlockMEHiveExport ME_BEEHIVE_EXPORT;
    public static BlockMECentrifugeExport ME_CENTRIFUGE_EXPORT;
    public static BlockMECentrifugeImport ME_CENTRIFUGE_IMPORT;
    public static BlockMEHiveImport ME_BEEHIVE_IMPORT;

    public static void init(MBRegistryHandler regHandler) {
        ME_BEEHIVE_EXPORT = new BlockMEHiveExport();
        ME_CENTRIFUGE_EXPORT = new BlockMECentrifugeExport();
        ME_CENTRIFUGE_IMPORT = new BlockMECentrifugeImport();
        ME_BEEHIVE_IMPORT = new BlockMEHiveImport();
        regHandler.block("me_beehive_export", ME_BEEHIVE_EXPORT, TileMEHiveExport.class, TileMEHiveExport::new);
        regHandler.block("me_centrifuge_export", ME_CENTRIFUGE_EXPORT, TileMECentrifugeExport.class, TileMECentrifugeExport::new);
        regHandler.block("me_centrifuge_import", ME_CENTRIFUGE_IMPORT, TileMECentrifugeImport.class, TileMECentrifugeImport::new);
        regHandler.block("me_beehive_import", ME_BEEHIVE_IMPORT, TileMEHiveImport.class, TileMEHiveImport::new);
    }

}
