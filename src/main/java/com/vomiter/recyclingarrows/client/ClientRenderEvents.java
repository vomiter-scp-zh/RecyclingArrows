package com.vomiter.recyclingarrows.client;

import com.mojang.blaze3d.platform.Window;
import com.vomiter.recyclingarrows.common.arrow.data.StoredArrowStack;
import com.vomiter.recyclingarrows.common.arrow.platform.EntityArrowStorageAccess;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.LivingEntityRenderer;
import net.minecraft.world.entity.player.PlayerModelType;
import com.google.common.reflect.TypeToken;
import net.minecraft.client.renderer.entity.state.LivingEntityRenderState;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.HitResult;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.ModList;
import net.neoforged.neoforge.client.event.EntityRenderersEvent;
import net.neoforged.neoforge.client.event.RenderGuiLayerEvent;
import net.neoforged.neoforge.client.gui.VanillaGuiLayers;
import net.neoforged.neoforge.client.renderstate.RegisterRenderStateModifiersEvent;
import net.neoforged.neoforge.common.NeoForge;

import java.util.List;

public final class ClientRenderEvents {

    public static void init(IEventBus modBus){
        modBus.addListener(ClientRenderEvents::onAddLayers);
        modBus.addListener(ClientRenderEvents::onRegisterRenderStateModifiers);
        NeoForge.EVENT_BUS.addListener(ForgeEvents::onRenderGameOverlayPost);
    }

    public static void onRegisterRenderStateModifiers(RegisterRenderStateModifiersEvent event) {
        // NeoForge clears custom render data after vanilla extraction; register at this later hook.
        event.registerEntityModifier(new TypeToken<LivingEntityRenderer<LivingEntity, LivingEntityRenderState, ?>>() {},
                (entity, state) -> state.setRenderData(RecyclingArrowRenderData.KEY,
                        RecyclingArrowRenderHelper.extract(entity, state.partialTick, false)));
    }

    public static void onAddLayers(EntityRenderersEvent.AddLayers event) {
        for (PlayerModelType skin : event.getSkins()) {
            EntityRenderer<?, ?> renderer = event.getPlayerRenderer(skin);
            if (renderer instanceof LivingEntityRenderer<?, ?, ?> livingRenderer) {
                addLayerUnchecked(livingRenderer);
            }
            var mannequin = event.getMannequinRenderer(skin);
            if (mannequin != null) {
                addLayerUnchecked(mannequin);
            }
        }

        for (EntityType<?> type : event.getEntityTypes()) {
            tryAddLayerToEntityRenderer(event, type);
        }
    }

    public static final class ForgeEvents {

        public static void onRenderGameOverlayPost(RenderGuiLayerEvent.Post event){
            final Minecraft minecraft = Minecraft.getInstance();
            final Player player = minecraft.player;
            final Window window = minecraft.getWindow();
            if (player != null)
            {
                if (
                    event.getName().equals(VanillaGuiLayers.CROSSHAIR)
                    && minecraft.screen == null
                    && (! player.isShiftKeyDown())
                ) {
                    HitResult hitResult = minecraft.hitResult;

                    if (hitResult instanceof EntityHitResult entityHitResult
                            && entityHitResult.getEntity() instanceof LivingEntity livingEntity) {
                        var holder = EntityArrowStorageAccess.getNullable(livingEntity);
                        if (holder == null) return;

                        List<StoredArrowStack> stacks = holder.getArrows();
                        if (stacks.isEmpty()) return;
                        for (int i = 0; i < stacks.size(); i++) {
                            var count = stacks.get(i).getCount();
                            Item item = BuiltInRegistries.ITEM.getValue(stacks.get(i).getArrow().itemId());
                            if (item == null) continue;
                            int x = window.getGuiScaledWidth() / 2 + 3;
                            int y = window.getGuiScaledHeight() / 2 - 16 + 24 * i;
                            ArrowScreenOverlay.drawArrowIndicator(
                                    minecraft,
                                    event.getGuiGraphics(),
                                    item.getDefaultInstance(),
                                    count,
                                    x, y
                            );
                        }

                    }
                }
            }
        }

    }

    private static void tryAddLayerToEntityRenderer(EntityRenderersEvent.AddLayers event, EntityType<?> type) {
        EntityRenderer<?, ?> renderer = event.getRenderer(type);
        if (renderer instanceof LivingEntityRenderer<?, ?, ?> livingRenderer) {
            addLayerUnchecked(livingRenderer);
        } else if (ModList.get().isLoaded("geckolib")) {
            GeckoLibCompat.addLayer(renderer);
        }
    }

    @SuppressWarnings({"rawtypes", "unchecked"})
    private static void addLayerUnchecked(LivingEntityRenderer<?, ?, ?> renderer) {
        LivingEntityRenderer raw = renderer;
        raw.addLayer(new RecyclingArrowLayer(raw));
    }
}
