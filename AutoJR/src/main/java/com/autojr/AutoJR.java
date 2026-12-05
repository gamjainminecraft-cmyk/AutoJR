package com.autojr;

import com.autojr.command.CommandJR;
import com.autojr.config.JRConfig;
import com.autojr.event.DamageEventHandler;
import net.minecraftforge.client.ClientCommandHandler;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.common.Mod.EventHandler;
import net.minecraftforge.fml.common.event.FMLInitializationEvent;
import net.minecraftforge.fml.common.event.FMLPreInitializationEvent;

@Mod(
    modid = AutoJR.MODID,
    name = AutoJR.NAME,
    version = AutoJR.VERSION,
    clientSideOnly = true
)
public class AutoJR {

    public static final String MODID   = "autojr";
    public static final String NAME    = "AutoJR";
    public static final String VERSION = "1.0.0";

    @EventHandler
    public void preInit(FMLPreInitializationEvent event) {
        JRConfig.load(event.getSuggestedConfigurationFile());
    }

    @EventHandler
    public void init(FMLInitializationEvent event) {
        MinecraftForge.EVENT_BUS.register(new DamageEventHandler());
        ClientCommandHandler.instance.registerCommand(new CommandJR());
    }
}
