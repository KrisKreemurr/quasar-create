package com.simibubi.create.content.contraptions.render.mesh;

import java.util.Iterator;
import java.util.Map;
import java.util.IdentityHashMap;
import java.util.function.Function;

import org.joml.Matrix4f;

import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.BufferBuilder;
import com.mojang.blaze3d.vertex.ByteBufferBuilder;
import com.mojang.blaze3d.vertex.MeshData;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.QuadInstance;
import com.mojang.renderpearl.api.buffers.GpuBuffer;
import com.simibubi.create.Create;
import com.simibubi.create.content.contraptions.AbstractContraptionEntity;
import com.simibubi.create.content.contraptions.render.ClientContraption;
import com.simibubi.create.foundation.virtualWorld.VirtualRenderWorld;

import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.block.BlockStateModelSet;
import net.minecraft.client.renderer.block.ModelBlockRenderer;
import net.minecraft.client.renderer.block.dispatch.BlockStateModel;
import net.minecraft.client.renderer.rendertype.RenderType;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.core.BlockPos;
import net.minecraft.util.LightCoordsUtil;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.client.event.RegisterFeatureRenderersEvent;
import net.neoforged.neoforge.client.submit.RenderPhaseKeys;

/**
 * Quasar: contraption blocks are meshed once (like terrain, through the vanilla block tesselator, so
 * connected textures and smooth lighting work) and kept on the GPU. Each frame only the transform is sent.
 * The mesh is rebuilt when the contraption's blocks change or the outside light at the contraption changes
 * (at most a few times a second while moving through changing light).
 */
public final class ContraptionMeshes {
	private ContraptionMeshes() {}

	private static final long MIN_REBUILD_NANOS = 150_000_000L;
	private static final long UNUSED_NANOS = 10_000_000_000L;

	private static final Map<ClientContraption, ContraptionMesh> MESHES = new IdentityHashMap<>();
	private static boolean enabled = true;
	private static long lastSweep;

	// F3 stats
	private static int builds, buildsShown;
	private static long buildNanos, buildNanosShown;
	private static long statsStart;

	public static void register(RegisterFeatureRenderersEvent event) {
		event.register(ContraptionMeshRenderer.TYPE, new ContraptionMeshRenderer());
	}

	public static boolean enabled() {
		return enabled;
	}

	static void fail(String what, Throwable t) {
		if (!enabled)
			return;
		enabled = false;
		Create.LOGGER.error("[Quasar] Cached contraption meshes turned off after an error while {}; using the old per-frame path", what, t);
	}

	/** Submits the contraption's cached block mesh. Returns false if the caller should draw the old way. */
	public static boolean submit(AbstractContraptionEntity entity, VirtualRenderWorld renderWorld,
		ClientContraption clientContraption, Function<BlockState, BlockState> stateAdjuster, int outsideLight,
		PoseStack ms, SubmitNodeCollector collector) {
		if (!enabled)
			return false;
		try {
			long now = System.nanoTime();
			ContraptionMesh mesh = MESHES.computeIfAbsent(clientContraption, c -> new ContraptionMesh());
			mesh.lastUsedNanos = now;
			boolean structureChanged = mesh.structureVersion != clientContraption.structureVersion();
			boolean lightChanged = mesh.outsideLight != outsideLight;
			if (structureChanged || (lightChanged && now - mesh.builtAtNanos > MIN_REBUILD_NANOS))
				build(mesh, renderWorld, clientContraption, stateAdjuster, outsideLight, now);
			if (mesh.isDrawable()) {
				// keep the shared quad index buffer from shrinking below what this mesh needs
				RenderSystem.getSequentialBuffer(mesh.topology())
					.requestIndexCount(mesh.indexCount());
				collector.submitSpecial(RenderPhaseKeys.SOLID,
					new ContraptionMeshRenderer.Submit(new Matrix4f(ms.last()
						.pose()), mesh));
			}
			sweep(now);
			return true;
		} catch (Throwable t) {
			fail("building a contraption mesh", t);
			return false;
		}
	}

	private static void build(ContraptionMesh mesh, VirtualRenderWorld renderWorld, ClientContraption clientContraption,
		Function<BlockState, BlockState> stateAdjuster, int outsideLight, long now) {
		long start = System.nanoTime();
		mesh.structureVersion = clientContraption.structureVersion();
		mesh.outsideLight = outsideLight;
		mesh.builtAtNanos = now;

		Minecraft mc = Minecraft.getInstance();
		RenderType renderType = RenderTypes.cutoutMovingBlock();
		BlockStateModelSet models = mc.getModelManager()
			.getBlockStateModelSet();
		ModelBlockRenderer tesselator = new ModelBlockRenderer(true, true, mc.getBlockColors());

		try (ByteBufferBuilder bytes = new ByteBufferBuilder(1 << 16)) {
			BufferBuilder builder = new BufferBuilder(bytes, renderType.primitiveTopology(), renderType.format());
			// 26.4: BufferBuilder has no putBlockBakedQuad; place each quad with a translated pose.
			com.mojang.blaze3d.vertex.PoseStack quadPose = new com.mojang.blaze3d.vertex.PoseStack();
			ClientContraption.RenderedBlocks blocks = clientContraption.getRenderedBlocks();
			for (BlockPos pos : blocks.positions()) {
				BlockState state = stateAdjuster.apply(blocks.lookup()
					.apply(pos));
				if (state.getRenderShape() != RenderShape.MODEL)
					continue;
				BlockStateModel model = models.get(state);
				tesselator.tesselateBlock((x, y, z, quad, instance) -> {
					applyOutsideLight(instance, outsideLight);
					quadPose.last().pose().translation(x, y, z);
					builder.putBakedQuad(quadPose.last(), quad, instance);
				}, pos.getX(), pos.getY(), pos.getZ(), renderWorld, pos, state, model, state.getSeed(pos));
			}

			MeshData data = builder.build();
			if (data == null) {
				mesh.clear();
			} else {
				try (data) {
					MeshData.DrawState draw = data.drawState();
					GpuBuffer buffer = RenderSystem.getDevice()
						.createBuffer(() -> "Create contraption mesh", GpuBuffer.USAGE_VERTEX, data.vertexBuffer());
					mesh.set(renderType, buffer, RenderSystem.getSequentialBuffer(draw.primitiveTopology())
						.type(), draw.primitiveTopology(), draw.indexCount(), draw.vertexCount());
				}
			}
		}

		builds++;
		buildNanos += System.nanoTime() - start;
	}

	private static void applyOutsideLight(QuadInstance instance, int outsideLight) {
		for (int i = 0; i < 4; i++)
			instance.setLightCoords(i, LightCoordsUtil.max(instance.getLightCoords(i), outsideLight));
	}

	private static void sweep(long now) {
		if (now - lastSweep < 1_000_000_000L)
			return;
		lastSweep = now;
		Iterator<ContraptionMesh> it = MESHES.values()
			.iterator();
		while (it.hasNext()) {
			ContraptionMesh mesh = it.next();
			if (now - mesh.lastUsedNanos > UNUSED_NANOS) {
				mesh.close();
				it.remove();
			}
		}
		if (statsStart == 0 || now - statsStart > 2_000_000_000L) {
			buildsShown = builds;
			buildNanosShown = buildNanos;
			builds = 0;
			buildNanos = 0;
			statsStart = now;
		}
	}

	/** F3: cached contraption meshes. */
	public static String f3Line() {
		if (!enabled)
			return "Create contraptions: cached meshes OFF (error, see log)";
		int count = 0;
		long verts = 0;
		for (ContraptionMesh mesh : MESHES.values()) {
			if (mesh.isDrawable()) {
				count++;
				verts += mesh.vertexCount;
			}
		}
		int curves = com.simibubi.create.content.trains.track.TrackCurveMeshes.curveCount();
		if (count == 0 && buildsShown == 0 && curves == 0)
			return null;
		return String.format(java.util.Locale.ROOT, "Create contraptions: %d cached meshes, %d vertices on GPU, %d rebuilds in 2 s (%.2f ms each) | curved track baked: %d %s",
			count, verts, buildsShown, buildsShown == 0 ? 0 : buildNanosShown / 1e6 / buildsShown, curves,
			com.simibubi.create.content.trains.track.TrackCurveMeshes.enabled ? "" : "(OFF, see log)");
	}
}
