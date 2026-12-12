package com.simibubi.create.content.contraptions.mounted;

import java.util.List;
import java.util.Optional;

import org.jetbrains.annotations.Nullable;

import org.apache.commons.lang3.tuple.MutablePair;

import com.simibubi.create.AllDataComponents;
import com.simibubi.create.AllItems;
import com.simibubi.create.api.behaviour.movement.MovementBehaviour;
import com.simibubi.create.api.contraption.ContraptionMovementSetting;
import com.simibubi.create.content.contraptions.AbstractContraptionEntity;
import com.simibubi.create.content.contraptions.Contraption;
import com.simibubi.create.content.contraptions.OrientedContraptionEntity;
import com.simibubi.create.content.contraptions.actors.psi.PortableStorageInterfaceMovement;
import com.simibubi.create.content.contraptions.behaviour.MovementContext;
import com.simibubi.create.content.contraptions.data.ContraptionPickupLimiting;
import com.simibubi.create.content.kinetics.deployer.DeployerFakePlayer;
import com.simibubi.create.foundation.advancement.AllAdvancements;
import com.simibubi.create.foundation.utility.CreateLang;
import com.simibubi.create.infrastructure.config.AllConfigs;

import net.createmod.catnip.api.nbt.NBTHelper;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.dispenser.BlockSource;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.NbtOps;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.EntityTypes;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.vehicle.minecart.AbstractMinecart;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.BaseRailBlock;
import net.minecraft.world.level.block.DispenserBlock;
import net.minecraft.world.level.block.LevelEvent;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.RailShape;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructureTemplate.StructureBlockInfo;
import net.minecraft.world.phys.Vec3;

import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.player.PlayerInteractEvent;

@EventBusSubscriber
public class MinecartContraptionItem extends Item {

	private final EntityType<? extends AbstractMinecart> minecartType;

	public static MinecartContraptionItem rideable(Properties builder) {
		return new MinecartContraptionItem(EntityTypes.MINECART, builder);
	}

	public static MinecartContraptionItem furnace(Properties builder) {
		return new MinecartContraptionItem(EntityTypes.FURNACE_MINECART, builder);
	}

	public static MinecartContraptionItem chest(Properties builder) {
		return new MinecartContraptionItem(EntityTypes.CHEST_MINECART, builder);
	}

	@Override
	public boolean canFitInsideContainerItems() {
		return AllConfigs.server().kinetics.minecartContraptionInContainers.get();
	}

	private MinecartContraptionItem(EntityType<? extends AbstractMinecart> minecartTypeIn, Properties builder) {
		super(builder);
		this.minecartType = minecartTypeIn;
		// Quasar MC (26.4): dispense behaviours are data-driven registry entries; the contraption-placing
		// behaviour isn't ported yet, so dispensers drop these items.
	}


	// Taken and adjusted from MinecartItem
	@Override
	public InteractionResult useOn(UseOnContext context) {
		Level world = context.getLevel();
		BlockPos blockpos = context.getClickedPos();
		BlockState blockstate = world.getBlockState(blockpos);
		if (!blockstate.is(BlockTags.RAILS)) {
			return InteractionResult.FAIL;
		} else {
			ItemStack itemstack = context.getItemInHand();
			if (world instanceof ServerLevel serverlevel) {
				RailShape railshape = blockstate.getBlock() instanceof BaseRailBlock
					? ((BaseRailBlock) blockstate.getBlock()).getRailShape(blockstate, world, blockpos, null)
					: RailShape.NORTH_SOUTH;
				double d0 = 0.0D;
				if (isAscending(railshape)) {
					d0 = 0.5D;
				}

				// 26.4: AbstractMinecart.createMinecart reads the type from the stack's entity data;
				// contraption items carry it as a field instead.
				AbstractMinecart abstractminecartentity = this.minecartType.create(serverlevel, EntitySpawnReason.SPAWN_ITEM_USE);
				if (abstractminecartentity == null)
					return InteractionResult.FAIL;
				abstractminecartentity.setInitialPos((double) blockpos.getX() + 0.5D,
					(double) blockpos.getY() + 0.0625D + d0, (double) blockpos.getZ() + 0.5D);
				if (itemstack.has(DataComponents.CUSTOM_NAME))
					abstractminecartentity.setCustomName(itemstack.getHoverName());
				Player player = context.getPlayer();
				world.addFreshEntity(abstractminecartentity);
				addContraptionToMinecart(world, itemstack, abstractminecartentity,
					player == null ? null : player.getDirection());
			}

			itemstack.shrink(1);
			return InteractionResult.SUCCESS;
		}
	}

	public static void addContraptionToMinecart(Level world, ItemStack itemstack, AbstractMinecart cart,
												@Nullable Direction newFacing) {
		if (itemstack.has(AllDataComponents.MINECRAFT_CONTRAPTION_DATA)) {
			CompoundTag contraptionTag = itemstack.get(AllDataComponents.MINECRAFT_CONTRAPTION_DATA);

			Direction intialOrientation = contraptionTag.getString("InitialOrientation")
				.flatMap(name -> Optional.ofNullable(Direction.byName(name)))
				.orElse(Direction.NORTH);

			Contraption mountedContraption = Contraption.fromNBT(world, contraptionTag, false);
			OrientedContraptionEntity contraptionEntity =
				newFacing == null ? OrientedContraptionEntity.create(world, mountedContraption, intialOrientation)
					: OrientedContraptionEntity.createAtYaw(world, mountedContraption, intialOrientation,
					newFacing.toYRot());

			contraptionEntity.startRiding(cart);
			contraptionEntity.setPos(cart.getX(), cart.getY(), cart.getZ());
			world.addFreshEntity(contraptionEntity);
		}
	}

	public String getDescriptionId(ItemStack stack) {
		return "item.create.minecart_contraption";
	}

	@SubscribeEvent
	public static void wrenchCanBeUsedToPickUpMinecartContraptions(PlayerInteractEvent.EntityInteract event) {
		Entity entity = event.getTarget();
		Player player = event.getEntity();
		if (player == null || entity == null)
			return;
		if (!AllConfigs.server().kinetics.survivalContraptionPickup.get() && !player.isCreative())
			return;

		ItemStack wrench = player.getItemInHand(event.getHand());
		if (!AllItems.WRENCH.isIn(wrench))
			return;
		if (entity instanceof AbstractContraptionEntity)
			entity = entity.getVehicle();
		if (!(entity instanceof AbstractMinecart cart))
			return;
		if (!entity.isAlive())
			return;
		if (player instanceof DeployerFakePlayer dfp && dfp.onMinecartContraption)
			return;
		EntityType<?> type = cart.getType();
		if (type != EntityTypes.MINECART && type != EntityTypes.FURNACE_MINECART && type != EntityTypes.CHEST_MINECART)
			return;
		List<Entity> passengers = cart.getPassengers();
		if (passengers.isEmpty() || !(passengers.get(0) instanceof OrientedContraptionEntity oce))
			return;
		Contraption contraption = oce.getContraption();

		if (ContraptionMovementSetting.isNoPickup(contraption.getBlocks()
			.values())) {
			player.sendOverlayMessage(CreateLang.translateDirect("contraption.minecart_contraption_illegal_pickup")
				.withStyle(ChatFormatting.RED));
			return;
		}

		if (event.getLevel().isClientSide()) {
			event.setCancellationResult(InteractionResult.SUCCESS);
			event.setCanceled(true);
			return;
		}

		contraption.stop(event.getLevel());

		for (MutablePair<StructureBlockInfo, MovementContext> pair : contraption.getActors())
			if (MovementBehaviour.REGISTRY.get(pair.left.state()) instanceof PortableStorageInterfaceMovement psim)
				psim.reset(pair.right);

		ItemStack generatedStack = create(type, oce);
		generatedStack.set(DataComponents.CUSTOM_NAME, entity.getCustomName());

		if (ContraptionPickupLimiting.isTooLargeForPickup(
			ItemStack.OPTIONAL_CODEC.encodeStart(event.getLevel().registryAccess()
				.createSerializationContext(NbtOps.INSTANCE), generatedStack)
				.getOrThrow())) {
			MutableComponent message = CreateLang.translateDirect("contraption.minecart_contraption_too_big")
				.withStyle(ChatFormatting.RED);
			player.sendOverlayMessage(message);
			return;
		}

		if (contraption.getBlocks()
			.size() > 200)
			AllAdvancements.CART_PICKUP.awardTo(player);

		player.getInventory()
			.placeItemBackInInventory(generatedStack, net.minecraft.util.Prediction.SERVER_ONLY);
		oce.discard();
		entity.discard();
		event.setCancellationResult(InteractionResult.SUCCESS);
		event.setCanceled(true);
	}

	public static ItemStack create(EntityType<?> type, OrientedContraptionEntity entity) {
		ItemStack stack = ItemStack.EMPTY;

		if (type == EntityTypes.MINECART)
			stack = AllItems.MINECART_CONTRAPTION.asStack();
		else if (type == EntityTypes.FURNACE_MINECART)
			stack = AllItems.FURNACE_MINECART_CONTRAPTION.asStack();
		else if (type == EntityTypes.CHEST_MINECART)
			stack = AllItems.CHEST_MINECART_CONTRAPTION.asStack();

		if (stack.isEmpty())
			return stack;

		CompoundTag tag = entity.getContraption()
			.writeNBT(entity.registryAccess(), false);
		tag.remove("UUID");
		tag.remove("Pos");
		tag.remove("Motion");

		tag.putString("InitialOrientation", entity.getInitialOrientation()
			.getSerializedName());

		stack.set(AllDataComponents.MINECRAFT_CONTRAPTION_DATA, tag);
		return stack;
	}

	private static boolean isAscending(RailShape shape) {
		return shape == RailShape.ASCENDING_EAST || shape == RailShape.ASCENDING_WEST
			|| shape == RailShape.ASCENDING_NORTH || shape == RailShape.ASCENDING_SOUTH;
	}
}
