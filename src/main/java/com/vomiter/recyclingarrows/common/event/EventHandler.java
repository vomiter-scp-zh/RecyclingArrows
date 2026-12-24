package com.vomiter.recyclingarrows.common.event;

import com.vomiter.recyclingarrows.Config;
import com.vomiter.recyclingarrows.Helpers;
import com.vomiter.recyclingarrows.RecyclingArrows;
import com.vomiter.recyclingarrows.common.arrow.data.ArrowDropDataManager;
import com.vomiter.recyclingarrows.common.arrow.platform.EntityArrowStorageAccess;
import com.vomiter.recyclingarrows.common.command.ModCommand;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ShearsItem;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.AddServerReloadListenersEvent;
import net.minecraft.server.level.ServerLevel;
import net.neoforged.neoforge.event.RegisterCommandsEvent;
import net.neoforged.neoforge.event.entity.living.LivingConversionEvent;
import net.neoforged.neoforge.event.entity.player.PlayerInteractEvent;
import net.neoforged.neoforge.event.tick.EntityTickEvent;

import java.util.Objects;

public class EventHandler {
    public static void init() {
        final IEventBus bus = NeoForge.EVENT_BUS;
        bus.addListener(EventHandler::onRegisterCommands);
        bus.addListener(EventHandler::onAddReloadListener);
        bus.addListener(EventHandler::onLivingTick);
        bus.addListener(EventHandler::onInteract);
        bus.addListener(EventHandler::onRightClickAir);
        bus.addListener(EventHandler::onConversion);
    }

    public static void onRegisterCommands(RegisterCommandsEvent event) {
        ModCommand.register(event.getDispatcher());
    }

    public static void onAddReloadListener(AddServerReloadListenersEvent event) {
        event.addListener(ArrowDropDataManager.RELOAD_LISTENER_ID, ArrowDropDataManager.INSTANCE);
    }

    public static void onLivingTick(EntityTickEvent.Post event){
        if (!(event.getEntity() instanceof LivingEntity living) || !(living.level() instanceof ServerLevel serverLevel)) return;
        if(living.tickCount % 500 != 0) return;
        if(!living.getRandom().nextBoolean()) return;
        var storedArrow = RecyclingArrows.ARROW_HIT_SERVICE.removeArrow(living);
        if(storedArrow == null) return;
        if(living instanceof Player player){
            player.sendOverlayMessage(Component.translatable("msg.recyclingarrows.arrow_drop"));
        }
        var items = ArrowDropDataManager.INSTANCE.resolveDrops(storedArrow, living.getRandom());
        items.forEach(stack -> living.spawnAtLocation(serverLevel, stack));
    }

    public static void onRightClickAir(PlayerInteractEvent.RightClickItem event){
        Player player = event.getEntity();
        if (!(player.level() instanceof ServerLevel serverLevel)) return;
        if(player.isCrouching() && player.getMainHandItem().getItem() instanceof ShearsItem shears){
            var storedArrow = RecyclingArrows.ARROW_HIT_SERVICE.removeArrow(player);
            if(storedArrow == null) return;
            player.hurtServer(serverLevel, player.damageSources().playerAttack(event.getEntity()), 0.5f);
            event.getEntity().getItemInHand(event.getHand()).hurtAndBreak(1, event.getEntity(), Objects.requireNonNull(Helpers.getHandSlot(event.getHand())));
            player.sendOverlayMessage(Component.translatable("msg.recyclingarrows.arrow_remove"));
            var items = ArrowDropDataManager.INSTANCE.resolveDrops(storedArrow, player.getRandom());
            items.forEach(stack -> player.spawnAtLocation(serverLevel, stack));
            event.setCanceled(true);
        }
    }

    public static void onInteract(PlayerInteractEvent.EntityInteract event){
        if (!(event.getTarget() instanceof LivingEntity living) || !(living.level() instanceof ServerLevel serverLevel)) return;
        if(!(event.getEntity().getItemInHand(event.getHand()).getItem() instanceof ShearsItem shears)) return;
        var storedArrow = RecyclingArrows.ARROW_HIT_SERVICE.removeArrow(living);
        if(storedArrow == null) return;
        living.hurtServer(serverLevel, living.damageSources().playerAttack(event.getEntity()), 0.5f);
        event.getEntity().getItemInHand(event.getHand()).hurtAndBreak(1, event.getEntity(), Objects.requireNonNull(Helpers.getHandSlot(event.getHand())));
        var items = ArrowDropDataManager.INSTANCE.resolveDrops(storedArrow, living.getRandom());
        items.forEach(stack -> living.spawnAtLocation(serverLevel, stack));
        event.setCanceled(true);
    }

    public static void onConversion(LivingConversionEvent.Post event) {
        if (!Config.KEEP_ARROW_AFTER_CONVERSION.get()) return;

        var source = EntityArrowStorageAccess.getOrThrow(event.getEntity());
        if (source.getArrows().isEmpty()) return;

        var destination = EntityArrowStorageAccess.getOrThrow(event.getOutcome());
        source.getArrows().forEach(destination::addArrow);
        RecyclingArrows.arrowSyncService.sync(event.getOutcome());
    }
}
