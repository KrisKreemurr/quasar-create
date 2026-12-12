package dev.engine_room.flywheel.impl;

import com.mojang.brigadier.Command;
import com.mojang.brigadier.arguments.IntegerArgumentType;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;

import dev.engine_room.flywheel.api.backend.Backend;
import dev.engine_room.flywheel.api.backend.BackendManager;
import dev.engine_room.flywheel.backend.BackendDebugFlags;
import net.minecraft.client.Minecraft;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.commands.arguments.coordinates.BlockPosArgument;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.Entity;
import net.neoforged.neoforge.client.event.RegisterClientCommandsEvent;
import net.neoforged.neoforge.common.ModConfigSpec.BooleanValue;
import net.neoforged.neoforge.common.ModConfigSpec.ConfigValue;

public final class FlwCommands {
	private FlwCommands() {
	}

	public static void registerClientCommands(RegisterClientCommandsEvent event) {
		LiteralArgumentBuilder<CommandSourceStack> command = Commands.literal("flywheel");

		ConfigValue<String> backendValue = NeoForgeFlwConfig.INSTANCE.client.backend;
		command.then(Commands.literal("backend")
				.executes(context -> {
					Backend backend = BackendManager.currentBackend();
					String idStr = Backend.REGISTRY.getIdOrThrow(backend)
							.toString();
					sendMessage(context.getSource(), Component.translatable("command.flywheel.backend.get", idStr));
					return Command.SINGLE_SUCCESS;
				})
				.then(Commands.literal("DEFAULT")
					.executes(context -> {
						backendValue.set(FlwConfig.DEFAULT_BACKEND_STR);

						// Reload renderers so we can report the actual backend.
						reloadLevelRenderer();

						Backend actualBackend = BackendManager.currentBackend();
						String actualIdStr = Backend.REGISTRY.getIdOrThrow(actualBackend)
								.toString();
						sendMessage(context.getSource(), Component.translatable("command.flywheel.backend.set", actualIdStr));
						return Command.SINGLE_SUCCESS;
					})));

		BooleanValue limitUpdatesValue = NeoForgeFlwConfig.INSTANCE.client.limitUpdates;
		command.then(Commands.literal("limitUpdates")
				.executes(context -> {
					if (limitUpdatesValue.get()) {
						sendMessage(context.getSource(), Component.translatable("command.flywheel.limit_updates.get.on"));
					} else {
						sendMessage(context.getSource(), Component.translatable("command.flywheel.limit_updates.get.off"));
					}
					return Command.SINGLE_SUCCESS;
				})
				.then(Commands.literal("on")
						.executes(context -> {
							limitUpdatesValue.set(true);
							sendMessage(context.getSource(), Component.translatable("command.flywheel.limit_updates.set.on"));
							reloadLevelRenderer();
							return Command.SINGLE_SUCCESS;
						}))
				.then(Commands.literal("off")
						.executes(context -> {
							limitUpdatesValue.set(false);
							sendMessage(context.getSource(), Component.translatable("command.flywheel.limit_updates.set.off"));
							reloadLevelRenderer();
							return Command.SINGLE_SUCCESS;
						})));

		// Quasar MC (26.4): lightSmoothness and "backend <id>" are gone - their custom argument types can't
		// exist on 26.4, and they only configured the removed GPU backend.

		command.then(createDebugCommand());

		event.getDispatcher().register(command);
	}

	/**
	 * Minecraft 26.2 split the old renderer reload into teardown and reconstruction methods.
	 * Calling resetLevelRenderData() by itself leaves viewArea null and crashes on the next frame.
	 */
	private static void reloadLevelRenderer() {
		Minecraft minecraft = Minecraft.getInstance();
		if (minecraft.level == null) {
			return;
		}

		minecraft.levelRenderer.invalidateCompiledGeometry(minecraft.level, minecraft.options,
			minecraft.gameRenderer.mainCamera(), minecraft.getBlockColors());
		FlwImplXplat.INSTANCE.dispatchReloadLevelRendererEvent(minecraft.level);
	}

	private static LiteralArgumentBuilder<CommandSourceStack> createDebugCommand() {
		var debug = Commands.literal("debug");

		debug.then(Commands.literal("crumbling")
				.then(Commands.argument("pos", BlockPosArgument.blockPos())
						.then(Commands.argument("stage", net.minecraft.commands.arguments.IntegerArgument.integer(0, 9))
								.executes(context -> {
									Entity executor = context.getSource()
											.getEntity();

									if (executor == null) {
										return 0;
									}

									BlockPos pos = BlockPosArgument.getBlockPos(context, "pos");
									int value = net.minecraft.commands.arguments.IntegerArgument.getInteger(context, "stage");

									executor.level()
											.destroyBlockProgress(executor.getId(), pos, value);

									return Command.SINGLE_SUCCESS;
								}))));


		debug.then(Commands.literal("frustum")
				.then(Commands.literal("capture")
						.executes(context -> {
							return Command.SINGLE_SUCCESS;
						}))
				.then(Commands.literal("unpause")
						.executes(context -> {
							return Command.SINGLE_SUCCESS;
						})));

		debug.then(Commands.literal("lightSections")
				.then(Commands.literal("on")
						.executes(context -> {
							BackendDebugFlags.LIGHT_STORAGE_VIEW = true;
							return Command.SINGLE_SUCCESS;
						}))
				.then(Commands.literal("off")
						.executes(context -> {
							BackendDebugFlags.LIGHT_STORAGE_VIEW = false;
							return Command.SINGLE_SUCCESS;
						})));

		debug.then(Commands.literal("pauseUpdates")
				.then(Commands.literal("on")
						.executes(context -> {
							ImplDebugFlags.PAUSE_UPDATES = true;
							return Command.SINGLE_SUCCESS;
						}))
				.then(Commands.literal("off")
						.executes(context -> {
							ImplDebugFlags.PAUSE_UPDATES = false;
							return Command.SINGLE_SUCCESS;
						})));

		debug.then(Commands.literal("info")
				.executes(context -> {
					context.getSource()
							.sendSystemMessage(FlwDebugInfo.getDebugCommandInfo());
					return Command.SINGLE_SUCCESS;
				}));

		return debug;
	}

	private static void sendMessage(CommandSourceStack source, Component message) {
		source.sendSuccess(() -> message, true);
	}

	private static void sendFailure(CommandSourceStack source, Component message) {
		source.sendFailure(message);
	}
}
