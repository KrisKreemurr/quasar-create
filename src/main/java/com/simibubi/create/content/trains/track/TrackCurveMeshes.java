package com.simibubi.create.content.trains.track;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Set;
import java.util.WeakHashMap;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.PoseStack.Pose;
import com.mojang.blaze3d.vertex.QuadInstance;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.simibubi.create.Create;
import com.simibubi.create.content.trains.track.BezierConnection.GirderAngles;
import com.simibubi.create.content.trains.track.BezierConnection.SegmentAngles;
import com.simibubi.create.foundation.model.CreateStandaloneModels;

import net.createmod.catnip.api.data.Iterate;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.renderer.block.dispatch.BlockStateModelPart;
import net.minecraft.client.renderer.chunk.ChunkSectionLayer;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.client.resources.model.ModelManager;
import net.minecraft.client.resources.model.geometry.BakedQuad;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.SectionPos;
import net.minecraft.util.LightCoordsUtil;
import net.minecraft.world.level.Level;
import net.neoforged.neoforge.client.event.AddSectionGeometryEvent;

/**
 * Quasar: curved track (and its girders) is baked into the chunk section meshes like terrain, instead of being
 * redrawn by the block entity renderer every frame. Each curve segment goes into the section it lies in, so
 * section culling stays correct. Sections are marked dirty when a curve appears, changes or disappears.
 */
public final class TrackCurveMeshes {
	private TrackCurveMeshes() {}

	public static boolean enabled = true;

	/** Client track block entities that own at least one curve. */
	private static final Set<TrackBlockEntity> CURVES = Collections.newSetFromMap(new WeakHashMap<>());

	private record Part(Pose root, Pose local, BlockStateModelPart model, int light) {}

	// --- registry (client main thread) ---

	/** Call on the client before a track block entity's curves change; marks the old curve's sections dirty. */
	public static void beforeChange(TrackBlockEntity be) {
		if (!enabled)
			return;
		markDirty(be);
	}

	/** Call on the client after a track block entity's curves changed (or it loaded). */
	public static void afterChange(TrackBlockEntity be) {
		if (!enabled)
			return;
		boolean hasCurve = be.connections.values()
			.stream()
			.anyMatch(BezierConnection::isPrimary);
		if (hasCurve)
			CURVES.add(be);
		else
			CURVES.remove(be);
		markDirty(be);
	}

	public static void removed(TrackBlockEntity be) {
		if (!enabled)
			return;
		if (CURVES.remove(be))
			markDirty(be);
	}

	public static boolean bakes(TrackBlockEntity be) {
		return enabled;
	}

	private static void markDirty(TrackBlockEntity be) {
		Minecraft mc = Minecraft.getInstance();
		ClientLevel level = be.getLevel() instanceof ClientLevel cl ? cl : mc.level;
		if (level == null)
			return;
		BlockPos bePos = be.getBlockPos();
		for (BezierConnection bc : be.connections.values()) {
			if (!bc.isPrimary())
				continue;
			int minX = Integer.MAX_VALUE, minY = Integer.MAX_VALUE, minZ = Integer.MAX_VALUE;
			int maxX = Integer.MIN_VALUE, maxY = Integer.MIN_VALUE, maxZ = Integer.MIN_VALUE;
			SegmentAngles segments = bc.getBakedSegments();
			for (int i = 1; i < segments.length; i++) {
				BlockPos p = segments.lightPosition[i].offset(bePos);
				int sx = SectionPos.blockToSectionCoord(p.getX()), sy = SectionPos.blockToSectionCoord(p.getY()),
					sz = SectionPos.blockToSectionCoord(p.getZ());
				minX = Math.min(minX, sx);
				minY = Math.min(minY, sy);
				minZ = Math.min(minZ, sz);
				maxX = Math.max(maxX, sx);
				maxY = Math.max(maxY, sy);
				maxZ = Math.max(maxZ, sz);
			}
			if (minX == Integer.MAX_VALUE)
				continue;
			level.setSectionRangeDirty(minX, minY, minZ, maxX, maxY, maxZ);
		}
	}

	// --- baking ---

	public static void onAddSectionGeometry(AddSectionGeometryEvent event) {
		if (!enabled || CURVES.isEmpty())
			return;
		try {
			Level level = event.getLevel();
			BlockPos origin = event.getSectionOrigin();
			long section = SectionPos.asLong(origin);
			List<Part> parts = collect(level, origin, section);
			if (parts.isEmpty())
				return;
			event.addRenderer(context -> {
				try {
					com.mojang.blaze3d.vertex.SectionBufferBuilder consumer = context.getOrCreateChunkBuffer(ChunkSectionLayer.CUTOUT);
					QuadInstance instance = new QuadInstance();
					instance.setColor(0xFFFFFFFF);
					instance.setOverlayCoords(OverlayTexture.NO_OVERLAY);
					PoseStack pose = new PoseStack();
					for (Part part : parts) {
						pose.last()
							.pose()
							.set(part.root()
								.pose())
							.mul(part.local()
								.pose());
						pose.last()
							.normal()
							.set(part.root()
								.normal())
							.mul(part.local()
								.normal());
						instance.setLightCoords(part.light());
						emit(part.model()
							.getQuads(null), pose.last(), consumer, instance);
						for (Direction side : Iterate.directions)
							emit(part.model()
								.getQuads(side), pose.last(), consumer, instance);
					}
				} catch (Throwable t) {
					fail(t);
				}
			});
		} catch (Throwable t) {
			fail(t);
		}
	}

	/**
	 * 26.4: section meshes store baked quads plus a per-face offset, so each model quad is baked
	 * into a new section-local quad (positions through the pose, nearest face direction) and added
	 * at offset zero.
	 */
	private static void emit(List<BakedQuad> quads, Pose pose, com.mojang.blaze3d.vertex.SectionBufferBuilder consumer,
							 QuadInstance instance) {
		for (BakedQuad quad : quads) {
			org.joml.Vector3f[] corners = new org.joml.Vector3f[4];
			for (int i = 0; i < 4; i++)
				corners[i] = pose.pose().transformPosition(quad.position(i), new org.joml.Vector3f());
			org.joml.Vector3f normal = pose.transformNormal(quad.direction().getUnitVec3f(), new org.joml.Vector3f());
			BakedQuad placed = new BakedQuad(corners[0], corners[1], corners[2], corners[3],
				quad.packedUV(0), quad.packedUV(1), quad.packedUV(2), quad.packedUV(3),
				Direction.getApproximateNearest(normal.x(), normal.y(), normal.z()), quad.materialInfo(),
				net.neoforged.neoforge.client.model.quad.BakedNormals.UNSPECIFIED, quad.bakedColors());
			consumer.addQuad(0, 0, 0, placed, instance);
		}
	}

	private static List<Part> collect(Level level, BlockPos origin, long section) {
		List<Part> parts = new ArrayList<>();
		ModelManager models = Minecraft.getInstance()
			.getModelManager();
		BlockStateModelPart tie = models.getStandaloneModel(CreateStandaloneModels.TRACK_TIE);
		BlockStateModelPart left = models.getStandaloneModel(CreateStandaloneModels.TRACK_SEGMENT_LEFT);
		BlockStateModelPart right = models.getStandaloneModel(CreateStandaloneModels.TRACK_SEGMENT_RIGHT);
		BlockStateModelPart girderTop = models.getStandaloneModel(CreateStandaloneModels.GIRDER_SEGMENT_TOP);
		BlockStateModelPart girderMiddle = models.getStandaloneModel(CreateStandaloneModels.GIRDER_SEGMENT_MIDDLE);
		BlockStateModelPart girderBottom = models.getStandaloneModel(CreateStandaloneModels.GIRDER_SEGMENT_BOTTOM);

		for (TrackBlockEntity be : new ArrayList<>(CURVES)) {
			if (be.isRemoved() || be.getLevel() != level)
				continue;
			BlockPos bePos = be.getBlockPos();
			PoseStack rootStack = new PoseStack();
			rootStack.translate(bePos.getX() - origin.getX(), bePos.getY() - origin.getY(), bePos.getZ() - origin.getZ());
			Pose root = rootStack.last();

			for (BezierConnection bc : be.connections.values()) {
				if (!bc.isPrimary())
					continue;
				SegmentAngles segments = bc.getBakedSegments();
				for (int i = 1; i < segments.length; i++) {
					BlockPos at = segments.lightPosition[i].offset(bePos);
					if (SectionPos.asLong(at) != section)
						continue;
					int light = LightCoordsUtil.getLightCoords(level, at);
					add(parts, root, segments.tieTransform[i], tie, light);
					add(parts, root, segments.railTransforms[i].getFirst(), left, light);
					add(parts, root, segments.railTransforms[i].getSecond(), right, light);
				}
				if (!bc.hasGirder)
					continue;
				GirderAngles girders = bc.getBakedGirders();
				for (int i = 1; i < girders.length; i++) {
					BlockPos at = girders.lightPosition[i].offset(bePos);
					if (SectionPos.asLong(at) != section)
						continue;
					int light = LightCoordsUtil.getLightCoords(level, at);
					for (boolean first : Iterate.trueAndFalse) {
						add(parts, root, girders.beams[i].get(first), girderMiddle, light);
						add(parts, root, girders.beamCaps[i].get(true)
							.get(first), girderTop, light);
						add(parts, root, girders.beamCaps[i].get(false)
							.get(first), girderBottom, light);
					}
				}
			}
		}
		return parts;
	}

	private static void add(List<Part> parts, Pose root, Pose local, BlockStateModelPart model, int light) {
		if (local != null && model != null)
			parts.add(new Part(root, local, model, light));
	}

	private static void fail(Throwable t) {
		if (!enabled)
			return;
		enabled = false;
		Create.LOGGER.error("[Quasar] Baking curved track into chunk meshes failed; falling back to per-frame drawing", t);
	}

	/** F3 helper: curves being baked. */
	public static int curveCount() {
		return CURVES.size();
	}
}
