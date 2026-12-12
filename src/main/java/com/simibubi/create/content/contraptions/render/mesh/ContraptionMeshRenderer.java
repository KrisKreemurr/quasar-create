package com.simibubi.create.content.contraptions.render.mesh;

import java.util.List;

import org.joml.Matrix4f;

import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.renderpearl.api.buffers.GpuBuffer;
import com.mojang.renderpearl.api.buffers.GpuBufferSlice;
import com.mojang.renderpearl.api.commands.RenderPass;
import com.simibubi.create.foundation.mixin.accessor.RenderTypeAccessor;

import net.minecraft.client.renderer.StagedVertexBuffer;
import net.minecraft.client.renderer.feature.FeatureFrameContext;
import net.minecraft.client.renderer.feature.FeatureRenderer;
import net.minecraft.client.renderer.feature.FeatureRendererType;
import net.minecraft.client.renderer.feature.submit.SubmitNode;
import net.minecraft.client.renderer.oit.OitStage;
import net.minecraft.client.renderer.rendertype.PreparedRenderType;
import net.minecraft.client.renderer.rendertype.RenderType;

/**
 * Quasar: draws a contraption's cached block mesh (kept on the GPU) with the contraption's transform.
 * Uses the same prepared render type and draw call vanilla uses for moving blocks, only with our
 * persistent vertex buffer and a per-contraption model-view matrix.
 */
public final class ContraptionMeshRenderer implements FeatureRenderer<ContraptionMeshRenderer.Submit> {
	public static final FeatureRendererType<Submit> TYPE = FeatureRendererType.create("create_contraption_mesh");

	public record Submit(Matrix4f pose, ContraptionMesh mesh) implements SubmitNode {
		@Override
		public FeatureRendererType<Submit> featureType() {
			return TYPE;
		}
	}

	@Override
	public void prepareGroup(FeatureFrameContext context, List<Submit> submits, boolean strictlyOrdered) {
	}

	@Override
	public void executeGroup(FeatureFrameContext context, OitStage oitStage, RenderPass pass, int groupIndex,
		List<Submit> submits, boolean strictlyOrdered) {
		for (Submit submit : submits) {
			ContraptionMesh mesh = submit.mesh();
			if (!mesh.isDrawable())
				continue;
			try {
				RenderType renderType = mesh.renderType();
				PreparedRenderType prepared = renderType.prepare();
				Matrix4f modelView = RenderSystem.getModelViewMatrixCopy()
					.mul(submit.pose());
				GpuBufferSlice transforms = ((RenderTypeAccessor) renderType).create$writeDynamicTransforms(modelView);
				// 26.4: a prepared render type is a pipeline per OIT stage; no scissor state any more.
				PreparedRenderType ours = new PreparedRenderType(prepared.name(), prepared.pipelineProvider(),
					transforms, prepared.textures());
				RenderSystem.AutoStorageIndexBuffer quadIndices = RenderSystem.getSequentialBuffer(mesh.topology());
				GpuBuffer indexBuffer = quadIndices.getBuffer(mesh.indexCount());
				StagedVertexBuffer.ExecuteInfo info = new StagedVertexBuffer.ExecuteInfo(mesh.vertexBuffer(), indexBuffer,
					quadIndices.type(), 0, 0, mesh.indexCount(), mesh.topology());
				if (oitStage != null)
					ours.drawFromBufferOit(info, oitStage, pass);
				else
					ours.drawFromBuffer(info, pass);
			} catch (Throwable t) {
				ContraptionMeshes.fail("drawing a contraption mesh", t);
				return;
			}
		}
	}
}
