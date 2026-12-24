package com.vomiter.recyclingarrows.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.vomiter.recyclingarrows.RecyclingArrows;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.state.EntityRenderState;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.util.context.ContextKey;
import net.minecraft.world.phys.Vec3;

import java.util.List;

/** Frame-local arrow render states; no retained living entities or global state map. */
public record RecyclingArrowRenderData(List<ArrowRender<?>> arrows) {
    public static final ContextKey<RecyclingArrowRenderData> KEY =
            new ContextKey<>(RecyclingArrows.modLoc("embedded_arrows"));
    public static final RecyclingArrowRenderData EMPTY = new RecyclingArrowRenderData(List.of());

    public void submit(PoseStack poseStack, SubmitNodeCollector collector, CameraRenderState camera, int light) {
        for (ArrowRender<?> arrow : arrows) {
            arrow.submit(poseStack, collector, camera, light);
        }
    }

    public record ArrowRender<S extends EntityRenderState>(EntityRenderer<?, S> renderer, S state, Vec3 offset) {
        public void submit(PoseStack poseStack, SubmitNodeCollector collector, CameraRenderState camera, int light) {
            poseStack.pushPose();
            try {
                poseStack.translate(offset.x, offset.y, offset.z);
                state.lightCoords = light;
                renderer.submit(state, poseStack, collector, camera);
            } finally {
                poseStack.popPose();
            }
        }
    }
}
