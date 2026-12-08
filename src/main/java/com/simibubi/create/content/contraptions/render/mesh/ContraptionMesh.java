package com.simibubi.create.content.contraptions.render.mesh;

import com.mojang.renderpearl.api.buffers.GpuBuffer;
import com.mojang.renderpearl.api.pipeline.IndexType;
import com.mojang.renderpearl.api.pipeline.PrimitiveTopology;

import net.minecraft.client.renderer.rendertype.RenderType;

/** Quasar: one contraption's block geometry, uploaded to the GPU once. */
public final class ContraptionMesh {
	int structureVersion = Integer.MIN_VALUE;
	int outsideLight = -1;
	long builtAtNanos;
	long lastUsedNanos;

	private RenderType renderType;
	private GpuBuffer vertexBuffer;
	private IndexType indexType;
	private PrimitiveTopology topology;
	private int indexCount;
	int vertexCount;

	void set(RenderType renderType, GpuBuffer vertexBuffer, IndexType indexType, PrimitiveTopology topology,
		int indexCount, int vertexCount) {
		close();
		this.renderType = renderType;
		this.vertexBuffer = vertexBuffer;
		this.indexType = indexType;
		this.topology = topology;
		this.indexCount = indexCount;
		this.vertexCount = vertexCount;
	}

	void clear() {
		close();
		indexCount = 0;
		vertexCount = 0;
	}

	public boolean isDrawable() {
		return vertexBuffer != null && !vertexBuffer.isClosed() && indexCount > 0;
	}

	public RenderType renderType() {
		return renderType;
	}

	public GpuBuffer vertexBuffer() {
		return vertexBuffer;
	}

	public IndexType indexType() {
		return indexType;
	}

	public PrimitiveTopology topology() {
		return topology;
	}

	public int indexCount() {
		return indexCount;
	}

	void close() {
		if (vertexBuffer != null && !vertexBuffer.isClosed())
			vertexBuffer.close();
		vertexBuffer = null;
	}
}
