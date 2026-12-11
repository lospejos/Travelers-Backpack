package com.tiviacz.travelersbackpack.init;

import com.tiviacz.travelersbackpack.TravelersBackpack;
import com.tiviacz.travelersbackpack.fluids.PotionFluid;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.Identifier;
import net.minecraft.world.level.material.FlowingFluid;

public class ModFluids {
    //Single fluid since 26.4; id kept as "potion_still" so saved fluid variants still resolve
    public static final FlowingFluid POTION = register("potion_still", new PotionFluid());

    private static FlowingFluid register(String name, FlowingFluid flowableFluid) {
        return Registry.register(BuiltInRegistries.FLUID, Identifier.fromNamespaceAndPath(TravelersBackpack.MODID, name), flowableFluid);
    }
}