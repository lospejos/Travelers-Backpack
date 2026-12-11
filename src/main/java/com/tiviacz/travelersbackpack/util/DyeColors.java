package com.tiviacz.travelersbackpack.util;

import net.minecraft.world.item.DyeColor;
import net.minecraft.world.level.material.MapColor;

//26.4 removed getMapColor()/getTextureDiffuseColor() from DyeColor; values copied from the pre-26.4 enum, indexed by DyeColor#getId
public class DyeColors {
    private static final MapColor[] MAP_COLORS = {
            MapColor.SNOW, MapColor.COLOR_ORANGE, MapColor.COLOR_MAGENTA, MapColor.COLOR_LIGHT_BLUE,
            MapColor.COLOR_YELLOW, MapColor.COLOR_LIGHT_GREEN, MapColor.COLOR_PINK, MapColor.COLOR_GRAY,
            MapColor.COLOR_LIGHT_GRAY, MapColor.COLOR_CYAN, MapColor.COLOR_PURPLE, MapColor.COLOR_BLUE,
            MapColor.COLOR_BROWN, MapColor.COLOR_GREEN, MapColor.COLOR_RED, MapColor.COLOR_BLACK
    };

    private static final int[] TEXTURE_DIFFUSE_COLORS = {
            0xF9FFFE, 0xF9801D, 0xC74EBD, 0x3AB3DA,
            0xFED83D, 0x80C71F, 0xF38BAA, 0x474F52,
            0x9D9D97, 0x169C9C, 0x8932B8, 0x3C44AA,
            0x835432, 0x5E7C16, 0xB02E26, 0x1D1D21
    };

    public static MapColor getMapColor(DyeColor color) {
        return MAP_COLORS[color.getId()];
    }

    public static int getTextureDiffuseColor(DyeColor color) {
        return TEXTURE_DIFFUSE_COLORS[color.getId()];
    }
}
