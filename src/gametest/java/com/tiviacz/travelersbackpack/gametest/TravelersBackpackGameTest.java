package com.tiviacz.travelersbackpack.gametest;

import com.tiviacz.travelersbackpack.TravelersBackpack;
import com.tiviacz.travelersbackpack.blockentity.BackpackBlockEntity;
import com.tiviacz.travelersbackpack.init.ModBlocks;
import com.tiviacz.travelersbackpack.init.ModItems;
import net.fabricmc.fabric.api.client.gametest.v1.FabricClientGameTest;
import net.fabricmc.fabric.api.client.gametest.v1.context.ClientGameTestContext;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.Identifier;
import net.minecraft.world.item.ItemStack;

/** Smoke test: mod loads in a real client + world, registries are filled, backpack block places with its block entity. */
public final class TravelersBackpackGameTest implements FabricClientGameTest {
    @Override
    public void runTest(ClientGameTestContext ctx) {
        try (var sp = ctx.worldBuilder().create()) {
            ctx.waitTicks(20);

            check("backpack item registered", BuiltInRegistries.ITEM.containsKey(Identifier.fromNamespaceAndPath(TravelersBackpack.MODID, "standard")));
            check("potion fluid registered", BuiltInRegistries.FLUID.containsKey(Identifier.fromNamespaceAndPath(TravelersBackpack.MODID, "potion_still")));

            sp.getServer().runOnServer(server -> {
                var player = server.getPlayerList().getPlayers().get(0);
                var level = player.level();
                BlockPos pos = player.blockPosition().offset(2, 0, 0);
                level.setBlockAndUpdate(pos, ModBlocks.STANDARD_TRAVELERS_BACKPACK.defaultBlockState());
                check("backpack block placed", level.getBlockState(pos).is(ModBlocks.STANDARD_TRAVELERS_BACKPACK));
                check("backpack block entity created", level.getBlockEntity(pos) instanceof BackpackBlockEntity);
                player.getInventory().add(new ItemStack(ModItems.STANDARD_TRAVELERS_BACKPACK));
            });
            ctx.waitTicks(10);
            System.out.println("TB-GAMETEST screenshot " + ctx.takeScreenshot("travelersbackpack_smoke"));
        }
        System.out.println("TB-GAMETEST OK");
    }

    private static void check(String what, boolean ok) {
        if (!ok) throw new AssertionError("TB-GAMETEST FAIL " + what);
        System.out.println("TB-GAMETEST PASS " + what);
    }
}
