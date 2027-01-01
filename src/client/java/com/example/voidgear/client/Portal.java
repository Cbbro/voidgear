package com.example.voidgear.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import org.joml.Vector3f;

/** Quad helpers for drawing with the end portal render type, which only needs positions. */
final class Portal {
	private Portal() {
	}

	/** Emits a quad, flipping the corner order if needed so that it faces along the normal. */
	static void quad(VertexConsumer buffer, PoseStack.Pose pose, Vector3f a, Vector3f b, Vector3f c, Vector3f d, Vector3f normal) {
		boolean facesOut = new Vector3f(b).sub(a).cross(new Vector3f(c).sub(a)).dot(normal) > 0;
		Vector3f[] corners = facesOut ? new Vector3f[] {a, b, c, d} : new Vector3f[] {d, c, b, a};

		for (Vector3f corner : corners) {
			buffer.addVertex(pose, corner.x, corner.y, corner.z);
		}
	}

	/** An axis aligned box. */
	static void box(VertexConsumer buffer, PoseStack.Pose pose, float x0, float y0, float z0, float x1, float y1, float z1) {
		Vector3f a = new Vector3f(x0, y0, z0), b = new Vector3f(x1, y0, z0), c = new Vector3f(x1, y0, z1), d = new Vector3f(x0, y0, z1);
		Vector3f e = new Vector3f(x0, y1, z0), f = new Vector3f(x1, y1, z0), g = new Vector3f(x1, y1, z1), h = new Vector3f(x0, y1, z1);
		quad(buffer, pose, a, b, c, d, new Vector3f(0, -1, 0));
		quad(buffer, pose, e, f, g, h, new Vector3f(0, 1, 0));
		quad(buffer, pose, a, b, f, e, new Vector3f(0, 0, -1));
		quad(buffer, pose, d, c, g, h, new Vector3f(0, 0, 1));
		quad(buffer, pose, a, d, h, e, new Vector3f(-1, 0, 0));
		quad(buffer, pose, b, c, g, f, new Vector3f(1, 0, 0));
	}
}
