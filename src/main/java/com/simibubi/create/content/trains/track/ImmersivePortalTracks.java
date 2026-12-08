package com.simibubi.create.content.trains.track;

import java.lang.reflect.Method;
import java.util.List;

import org.jetbrains.annotations.Nullable;

import com.simibubi.create.Create;
import com.simibubi.create.api.contraption.train.PortalTrackProvider;

import net.createmod.catnip.api.math.BlockFace;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

/**
 * Quasar: train track through Immersive Portals portals (Quasar Portals). Their Nether portals fill the frame with
 * Immersive Portals' own placeholder block instead of vanilla's, so Create's vanilla Nether hook never saw them.
 * This finds the portal entity in front of the track, carries the track's position and direction through the portal's
 * transform, and returns where the matching track goes on the other side. Works for any upright Immersive Portals
 * portal into another dimension (Create's train crossing is built around two different dimensions).
 * Reflection only: Create doesn't depend on Immersive Portals.
 */
public final class ImmersivePortalTracks {
	private ImmersivePortalTracks() {}

	private static final String PORTAL_CLASS = "qouteall.imm_ptl.core.portal.Portal";
	private static final Identifier PLACEHOLDER = Identifier.fromNamespaceAndPath("immersive_portals", "nether_portal_block");

	private static Class<?> portalClass;
	private static Method transformPoint, transformLocalVec, getDestDim;

	public static void register() {
		try {
			portalClass = Class.forName(PORTAL_CLASS, false, ImmersivePortalTracks.class.getClassLoader());
			transformPoint = portalClass.getMethod("transformPoint", Vec3.class);
			transformLocalVec = portalClass.getMethod("transformLocalVec", Vec3.class);
			getDestDim = portalClass.getMethod("getDestDim");
		} catch (Throwable t) {
			return; // Immersive Portals not installed
		}
		AllPortalTracks.tryRegisterIntegration(PLACEHOLDER, ImmersivePortalTracks::findExit);
		Create.LOGGER.info("[Quasar] Train track through Immersive Portals portals enabled");
	}

	@Nullable
	private static PortalTrackProvider.Exit findExit(ServerLevel level, BlockFace inboundTrack) {
		try {
			BlockPos portalPos = inboundTrack.getConnectedPos();
			Direction into = inboundTrack.getFace(); // from the track toward the portal
			Vec3 center = Vec3.atCenterOf(portalPos);

			Entity portal = findPortal(level, portalPos, center, into);
			if (portal == null)
				return null;

			@SuppressWarnings("unchecked")
			ResourceKey<Level> destDim = (ResourceKey<Level>) getDestDim.invoke(portal);
			if (destDim == null || destDim == level.dimension())
				return null; // same-dimension crossing isn't supported by Create's carriages
			ServerLevel otherLevel = level.getServer()
				.getLevel(destDim);
			if (otherLevel == null)
				return null;

			Vec3 exitPoint = (Vec3) transformPoint.invoke(portal, center);
			Vec3 exitDirVec = (Vec3) transformLocalVec.invoke(portal, Vec3.atLowerCornerOf(into.getUnitVec3i()));
			Direction exitDir = Direction.getApproximateNearest(exitDirVec.x, exitDirVec.y, exitDirVec.z);
			if (exitDir.getAxis()
				.isVertical())
				return null; // tilted or floor portals can't carry track

			BlockPos otherPortalPos = BlockPos.containing(exitPoint);
			BlockPos otherTrackPos = otherPortalPos.relative(exitDir);
			return new PortalTrackProvider.Exit(otherLevel, new BlockFace(otherTrackPos, exitDir.getOpposite()));
		} catch (Throwable t) {
			Create.LOGGER.warn("[Quasar] Couldn't link train track through an Immersive Portals portal", t);
			return null;
		}
	}

	/** The portal whose plane the track runs into: facing along the track and passing through the portal block. */
	@Nullable
	private static Entity findPortal(ServerLevel level, BlockPos portalPos, Vec3 center, Direction into) {
		List<Entity> candidates = level.getEntities((Entity) null, new AABB(portalPos).inflate(1.5),
			e -> portalClass.isInstance(e));
		Entity best = null;
		double bestDist = Double.MAX_VALUE;
		Vec3 along = Vec3.atLowerCornerOf(into.getUnitVec3i());
		for (Entity e : candidates) {
			Vec3 normal = portalNormal(e);
			// a portal you can drive into from this side faces back toward the track
			if (normal != null && normal.dot(along) > -0.7)
				continue;
			double d = e.getBoundingBox()
				.distanceToSqr(center);
			if (d < bestDist) {
				bestDist = d;
				best = e;
			}
		}
		return bestDist <= 1.0 ? best : null;
	}

	@Nullable
	private static Vec3 portalNormal(Entity portal) {
		try {
			return (Vec3) portalClass.getMethod("getNormal")
				.invoke(portal);
		} catch (Throwable t) {
			return null;
		}
	}
}
