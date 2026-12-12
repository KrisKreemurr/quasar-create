package com.simibubi.create.infrastructure.command;

import com.mojang.brigadier.arguments.FloatArgumentType;
import com.mojang.brigadier.builder.ArgumentBuilder;

import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.network.chat.Component;

public class DebugValueCommand {

	public static float value = 0;

	public static ArgumentBuilder<CommandSourceStack, ?> register() {
		return Commands.literal("debugValue")
			.requires(Commands.hasPermission(net.minecraft.commands.CommandPermissionLevels.LEVEL_GAMEMASTERS))
			.then(Commands.argument("value", net.minecraft.commands.arguments.FloatArgument.floatArg())
				.executes((ctx) -> {
					value = net.minecraft.commands.arguments.FloatArgument.getFloat(ctx, "value");
					ctx.getSource().sendSuccess(() -> {
						return Component.literal("Set value to: " + value);
					}, true);
					return 1;
				}));

	}
}
