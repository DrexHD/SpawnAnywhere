package me.drex.spawnanywhere.command;

import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import me.drex.spawnanywhere.SpawnAnywhere;
import me.drex.spawnanywhere.data.Location;
import me.drex.spawnanywhere.data.SpawnAnywhereData;
import net.fabricmc.fabric.api.permission.v1.PermissionPredicates;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.server.permissions.PermissionLevel;
import net.minecraft.server.level.ServerPlayer;

import java.util.function.BiFunction;

public class SpawnAnywhereCommand {

    public static void register(CommandDispatcher<CommandSourceStack> dispatcher) {
        dispatcher.register(
            Commands.literal("spawnanywhere")
                .requires(PermissionPredicates.require(Identifier.fromNamespaceAndPath("spawnanywhere", "root"), PermissionLevel.GAMEMASTERS))
                .then(
                    Commands.literal("setspawn")
                        .requires(PermissionPredicates.require(Identifier.fromNamespaceAndPath("spawnanywhere", "setspawn"), PermissionLevel.GAMEMASTERS))
                        .executes(context -> setLocation(context, SpawnAnywhereData::withSpawnLocation, "spawn"))
                )
                .then(
                    Commands.literal("setrespawn")
                        .requires(PermissionPredicates.require(Identifier.fromNamespaceAndPath("spawnanywhere", "setrespawn"), PermissionLevel.GAMEMASTERS))
                        .executes(context -> setLocation(context, SpawnAnywhereData::withRespawnLocation, "respawn"))
                )
        );
    }

    private static int setLocation(CommandContext<CommandSourceStack> context, BiFunction<SpawnAnywhereData, Location, SpawnAnywhereData> function, String type) throws CommandSyntaxException {
        ServerPlayer player = context.getSource().getPlayerOrException();
        Location location = new Location(player);
        SpawnAnywhere.DATA = function.apply(SpawnAnywhere.DATA, location);
        BlockPos pos = location.pos();
        context.getSource().sendSuccess(() -> Component.literal("Set %s location to %d, %d, %d [%.1f, %.1f] in %s".formatted(type, pos.getX(), pos.getY(), pos.getZ(), location.yRot(), location.xRot(), location.dimension().identifier())), true);
        SpawnAnywhere.save(context.getSource().getServer());
        return 1;
    }

}