package net.createmod.catnip.api.client.gui.element;

import net.minecraft.client.gui.GuiGraphicsExtractor;

/**
 * Quasar MC: the original clipped the element with a raw OpenGL stencil buffer.
 * The pack is Vulkan-only (no OpenGL calls allowed), so for now the mask pass is
 * skipped and the element is drawn unclipped. TODO: clip with the GUI scissor
 * (graphics.enableScissor) where the stencil shape is a rectangle.
 */
public interface StencilElement extends RenderElement {
	@Override
	default void submit(GuiGraphicsExtractor graphics) {
		graphics.pose().pushMatrix();
		transform(graphics);
		prepareStencil(graphics);
		// renderStencil(graphics) would draw the mask shape visibly without a stencil buffer
		prepareElement(graphics);
		renderElement(graphics);
		cleanUp(graphics);
		graphics.pose().popMatrix();
	}

	void renderStencil(GuiGraphicsExtractor graphics);

	void renderElement(GuiGraphicsExtractor graphics);

	default void transform(GuiGraphicsExtractor graphics) {
		graphics.pose().translate(getX(), getY());
	}

	default void prepareStencil(GuiGraphicsExtractor graphics) {}

	default void prepareElement(GuiGraphicsExtractor graphics) {}

	default void cleanUp(GuiGraphicsExtractor graphics) {}
}
