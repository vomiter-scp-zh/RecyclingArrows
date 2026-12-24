package com.vomiter.recyclingarrows.client;

import com.geckolib.animatable.GeoAnimatable;
import com.geckolib.constant.dataticket.DataTicket;
import com.geckolib.renderer.base.GeoRenderer;
import com.geckolib.renderer.base.GeoRenderState;
import com.geckolib.renderer.base.RenderPassInfo;
import com.geckolib.renderer.layer.GeoRenderLayer;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.world.entity.Entity;

public class RecyclingArrowGeoLayer<T extends Entity & GeoAnimatable, R extends GeoRenderState>
        extends GeoRenderLayer<T, Void, R> {
    private static final DataTicket<RecyclingArrowRenderData> ARROWS =
            DataTicket.create("recyclingarrows:embedded_arrows", RecyclingArrowRenderData.class);

    public RecyclingArrowGeoLayer(GeoRenderer<T, Void, R> renderer) {
        super(renderer);
    }

    @Override
    public void addRenderData(T entity, Void related, R state, float partialTick) {
        state.addGeckolibData(ARROWS, RecyclingArrowRenderHelper.extract(entity, partialTick, true));
    }

    @Override
    public void submitRenderTask(RenderPassInfo<R> pass, SubmitNodeCollector collector) {
        var data = pass.getGeckolibData(ARROWS);
        if (data != null) {
            // GeckoLib already exposes camera state on its render pass.
            data.submit(pass.poseStack(), collector, pass.cameraState(), pass.packedLight());
        }
    }
}
