package com.vomiter.recyclingarrows.client;

import com.geckolib.renderer.GeoEntityRenderer;
import net.minecraft.client.renderer.entity.EntityRenderer;

@SuppressWarnings({"rawtypes", "unchecked"})
public class GeckoLibCompat {
    static void addLayer(EntityRenderer<?, ?> renderer) {
        if (renderer instanceof GeoEntityRenderer geoRenderer) {
            geoRenderer.withRenderLayer(new RecyclingArrowGeoLayer(geoRenderer));
        }
    }
}
