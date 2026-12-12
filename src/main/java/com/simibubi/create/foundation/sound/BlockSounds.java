package com.simibubi.create.foundation.sound;

import java.util.Optional;

import org.jetbrains.annotations.Nullable;

import com.simibubi.create.Create;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.sounds.BlockSoundSet;
import net.minecraft.world.level.block.state.BlockState;

/**
 * Quasar MC (Minecraft 26.4): block sounds are data-driven {@link BlockSoundSet}s, addressed by
 * key and resolved through the level's registries. Create's own sets live in
 * {@code data/create/block_sound_set}; this class names them and plays a set's sounds.
 */
public final class BlockSounds {
	/** Item vaults placed in a batch (schematics, contraptions): quiet netherite sounds. */
	public static final ResourceKey<BlockSoundSet> SILENCED_NETHERITE = key("silenced_netherite");
	/** Fluid tanks placed in a batch: quiet metal sounds. */
	public static final ResourceKey<BlockSoundSet> SILENCED_METAL = key("silenced_metal");
	/** Block of Experience: low-pitched amethyst. */
	public static final ResourceKey<BlockSoundSet> EXPERIENCE_BLOCK = key("experience_block");

	private BlockSounds() {}

	private static ResourceKey<BlockSoundSet> key(String id) {
		return ResourceKey.create(Registries.BLOCK_SOUND_SET, Create.asResource(id));
	}

	/** The sound set a state uses at a position (positional overrides included). */
	public static BlockSoundSet of(BlockState state, LevelReader level, BlockPos pos, @Nullable Entity entity) {
		return state.getSounds(level, pos, entity);
	}

	/** The sound set a state uses, ignoring positional overrides. */
	public static BlockSoundSet of(BlockState state, LevelReader level) {
		return state.getSounds(level);
	}

	/** A sound set by key, or {@link BlockSoundSet#EMPTY} if the registry lacks it. */
	public static BlockSoundSet get(LevelReader level, ResourceKey<BlockSoundSet> key) {
		return level.registryAccess().get(key).map(Holder::value).orElse(BlockSoundSet.EMPTY);
	}

	/** Plays {@code sound} at the centre of {@code pos}, if the set has one. */
	public static void play(Level level, @Nullable Entity except, BlockPos pos, Optional<Holder<SoundEvent>> sound,
							SoundSource source, float volume, float pitch) {
		sound.ifPresent(s -> level.playSound(except, pos.getX() + 0.5, pos.getY() + 0.5, pos.getZ() + 0.5, s, source, volume, pitch));
	}
}
