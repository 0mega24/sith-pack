package com.glodblock.github.modularbees.xmod.ae;

import com.glodblock.github.modularbees.xmod.ae.container.ContainerMEExport;
import com.glodblock.github.modularbees.xmod.ae.container.ContainerMEImport;
import com.glodblock.github.modularbees.xmod.ae.gui.MEExportGUI;
import com.glodblock.github.modularbees.xmod.ae.gui.MEImportGUI;
import net.minecraft.client.gui.screens.MenuScreens;

public class AEXClientLoader {

    public static void initGui() {
        MenuScreens.register(ContainerMEExport.TYPE.castType(), MEExportGUI::new);
        MenuScreens.register(ContainerMEImport.TYPE.castType(), MEImportGUI::new);
    }

}
