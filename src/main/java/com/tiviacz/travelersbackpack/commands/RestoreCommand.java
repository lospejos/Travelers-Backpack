package com.tiviacz.travelersbackpack.commands;

import net.minecraft.util.Prediction;
import com.mojang.brigadier.CommandDispatcher;
import net.minecraft.commands.arguments.StringArgument;
import net.minecraft.commands.suggestions.SuggestionProviders;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import com.mojang.brigadier.suggestion.SuggestionProvider;
import com.mojang.brigadier.suggestion.Suggestions;
import com.tiviacz.travelersbackpack.common.BackpackManager;
import net.minecraft.commands.CommandBuildContext;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.commands.arguments.EntityArgument;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.permissions.PermissionCheck;
import net.minecraft.server.permissions.Permissions;
import net.minecraft.world.item.ItemStack;

import java.io.File;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

public class RestoreCommand {
    private static final SuggestionProvider<CommandSourceStack> SUGGESTION_PROVIDER = SuggestionProviders.serverOnly((server, context, builder) -> {
        File backpacksFolder = BackpackManager.getBackpackFolder(server.overworld());
        if(backpacksFolder.listFiles() == null) return Suggestions.empty();

        List<String> backpackEntries = new ArrayList<>();

        for(File file : backpacksFolder.listFiles((dir, name) -> name.matches("^[0-9a-f]{8}-[0-9a-f]{4}-[0-9a-f]{4}-[0-9a-f]{4}-[0-9a-f]{12}$"))) {
            if(file.listFiles() == null) continue;

            backpackEntries.addAll(Arrays.stream(file.listFiles()).collect(ArrayList::new, (list, backpack) -> list.add(backpack.getName()), List::addAll));
        }
        String remaining = builder.getRemainingLowerCase();
        backpackEntries.stream().filter(entry -> entry.toLowerCase().startsWith(remaining)).forEach(builder::suggest);
        return builder.buildFuture();
    });

    public RestoreCommand(CommandDispatcher<CommandSourceStack> dispatcher, CommandBuildContext commandBuildContext, Commands.CommandSelection commandSelection) {
        LiteralArgumentBuilder<CommandSourceStack> tbCommand = Commands.literal("tb").requires(Commands.hasPermission(new PermissionCheck.Require(Permissions.COMMANDS_GAMEMASTER)));

        tbCommand.then(Commands.literal("restore")
                .then(Commands.argument("target", EntityArgument.player())
                        .then(Commands.argument("backpack_id", StringArgument.string()).suggests(SUGGESTION_PROVIDER)
                                .executes(source -> restoreBackpack(source.getSource(), StringArgument.getString(source, "backpack_id"), EntityArgument.getPlayer(source, "target"))))));

        dispatcher.register(tbCommand);
    }

    public int restoreBackpack(CommandSourceStack source, String backpackID, ServerPlayer player) {
        ItemStack backpack = BackpackManager.getBackpack(player.level(), backpackID);
        if(backpack == null || backpack.isEmpty()) {
            source.sendFailure(Component.literal("Backpack with ID " + backpackID + " not found"));
            return 0;
        }
        if(!player.getInventory().add(backpack)) {
            player.drop(backpack, false, Prediction.SERVER_ONLY);
        }
        source.sendSuccess(() -> Component.literal("Successfully restored " + player.getDisplayName().getString() + "'s backpack"), true);
        return 1;
    }
}