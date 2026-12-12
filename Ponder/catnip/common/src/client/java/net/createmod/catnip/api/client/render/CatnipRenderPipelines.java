package net.createmod.catnip.api.client.render;

import com.mojang.renderpearl.api.pipeline.PrimitiveTopology;
import com.mojang.renderpearl.api.pipeline.DepthStencilState;
import com.mojang.blaze3d.pipeline.RenderPipeline;
import com.mojang.blaze3d.pipeline.RenderPipeline.Builder;
import com.mojang.blaze3d.vertex.VertexFormat;

import net.createmod.catnip.api.Catnip;
import net.minecraft.client.gui.GuiPipeline;
import net.minecraft.client.renderer.pipeline.RenderPipelines;
import net.minecraft.client.renderer.pipeline.variant.BlockRenderPipelineVariant;
import net.minecraft.client.renderer.pipeline.variant.GuiRenderPipelineVariant;
import net.minecraft.resources.Identifier;

/// Additional [RenderPipeline]s and [Snippets][RenderPipeline.Snippet]s  provided by Catnip.
public class CatnipRenderPipelines {
	// 26.4: vanilla's GUI and debug snippets are gone; pipelines come from parameterised factories.
	// GUI pipelines derive from the plain GUI pipeline (position + colour, GUI bind groups, no depth),
	// changing only the topology - 26.4's GUI renderer draws each pipeline with its own topology.
	public static final RenderPipeline GUI_TRIANGLES = deriveGui("gui_triangles", PrimitiveTopology.TRIANGLES),
		POSITION_COLOR_STRIP = deriveGui("position_color_strip", PrimitiveTopology.TRIANGLE_STRIP),
		TRIANGLE_FAN = deriveGui("triangle_fan", PrimitiveTopology.TRIANGLE_FAN),

	// Same block shader and vertex format as a translucent block, but
	// without depth writes. Placement ghosts are submitted before translucent
	// chunk blocks, so water can subsequently blend over them just as it did in
	// the pre-26.2 immediate renderer.
	GHOST_BLOCK = registerWithoutDepthWrite("ghost_block",
		RenderPipelines.block(new RenderPipelines.BlockParameters(BlockRenderPipelineVariant.TRANSLUCENT, null)));

	/// The same pipelines as GUI elements return them (26.4 GUI elements name a [GuiPipeline]).
	public static final GuiPipeline GUI_TRIANGLES_GUI = GuiPipeline.of(() -> GUI_TRIANGLES),
		POSITION_COLOR_STRIP_GUI = GuiPipeline.of(() -> POSITION_COLOR_STRIP),
		TRIANGLE_FAN_GUI = GuiPipeline.of(() -> TRIANGLE_FAN);

	public static void init() {}

	private static RenderPipeline deriveGui(String name, PrimitiveTopology topology) {
		RenderPipeline pipeline = RenderPipelines.gui(new RenderPipelines.GuiParameters(GuiRenderPipelineVariant.DEFAULT))
			.toBuilder()
			.withLocation(Catnip.id("pipeline/" + name))
			.withPrimitiveTopology(topology)
			.withCull(false) // breadcrumb arrows are wound either way
			.build();
		RenderPipelineRegistry.INSTANCE.register(pipeline);
		return pipeline;
	}

	private static RenderPipeline registerWithoutDepthWrite(String name, RenderPipeline base) {
		// RenderPipeline#toBuilder copies shaders, defines, bind groups, targets and formats.
		DepthStencilState depth = base.getDepthStencilState();
		Builder builder = base.toBuilder()
			.withLocation(Catnip.id("pipeline/" + name));
		if (depth != null)
			builder.withDepthStencilState(new DepthStencilState(depth.depthTest(), false,
				depth.depthBiasScaleFactor(), depth.depthBiasConstant(), depth.stencilTest()));

		RenderPipeline pipeline = builder.build();
		RenderPipelineRegistry.INSTANCE.register(pipeline);
		return pipeline;
	}
}
