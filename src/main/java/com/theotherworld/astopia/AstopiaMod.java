package com.theotherworld.astopia;

import net.minecraftforge.fml.common.Mod;

/**
 * Main entry point for Astōpia.
 *
 * The first milestone deliberately keeps the dimension data-driven. This makes
 * it possible to iterate on world generation without tying the world format
 * to Java registration code.
 */
@Mod(AstopiaMod.MOD_ID)
public final class AstopiaMod {
    public static final String MOD_ID = "astopia";

    public AstopiaMod() {
        // Dimension resources are loaded from the mod's data pack.
    }
}
