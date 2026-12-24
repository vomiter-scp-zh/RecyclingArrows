package com.vomiter.recyclingarrows.client;

import net.minecraft.client.renderer.state.level.CameraRenderState;

/** Camera context is valid only during synchronous LivingEntityRenderer.submit. */
public final class CameraRenderScope implements AutoCloseable {
    private static final ThreadLocal<CameraRenderState> CURRENT = new ThreadLocal<>();
    private final CameraRenderState previous;

    private CameraRenderScope(CameraRenderState camera) {
        previous = CURRENT.get();
        CURRENT.set(camera);
    }

    public static CameraRenderScope enter(CameraRenderState camera) {
        return new CameraRenderScope(camera);
    }

    public static CameraRenderState current() {
        return CURRENT.get();
    }

    @Override
    public void close() {
        if (previous == null) CURRENT.remove();
        else CURRENT.set(previous);
    }
}
