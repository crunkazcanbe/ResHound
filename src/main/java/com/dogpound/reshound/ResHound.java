package com.dogpound.reshound;

import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.common.event.FMLInitializationEvent;
import net.minecraftforge.fml.relauncher.Side;
import net.minecraftforge.fml.relauncher.SideOnly;

/**
 * ResHound — a tiny client-side mod for 1.12.2 (Cleanroom / LWJGL3).
 *
 * Adds a "Resolution" button to the Video Settings screen. Clicking it cycles
 * through every resolution your monitor reports (auto-detected via GLFW) and
 * applies it live by resizing the game window — works in windowed mode, no
 * fullscreen required.
 */
@Mod(modid = ResHound.MODID, name = ResHound.NAME, version = ResHound.VERSION,
     clientSideOnly = true, acceptedMinecraftVersions = "[1.12.2]")
public class ResHound {
    public static final String MODID = "reshound";
    public static final String NAME = "ResHound";
    public static final String VERSION = "1.0.0";

    @Mod.EventHandler
    @SideOnly(Side.CLIENT)
    public void init(FMLInitializationEvent e) {
        MinecraftForge.EVENT_BUS.register(new ResHoundGui());
    }
}
