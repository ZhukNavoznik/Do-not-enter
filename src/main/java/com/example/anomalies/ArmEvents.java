package com.example.anomalies;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.HumanoidArm;
import net.minecraft.world.entity.player.Player;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.event.entity.player.AttackEntityEvent;
import net.minecraftforge.event.entity.player.PlayerEvent;
import net.minecraftforge.event.entity.player.PlayerInteractEvent;
import net.minecraftforge.event.level.BlockEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

@Mod.EventBusSubscriber(modid = Anomalies.ID)
public class ArmEvents {
    private static final double CHANCE = 0.20;
    private static final String ROLLED = "anomalies_rolled";
    private static final String DEAD = "anomalies_dead_arm";

    // этот тег сохраняется после смерти
    private static CompoundTag data(Player player) {
        CompoundTag root = player.getPersistentData();
        CompoundTag tag = root.getCompound(Player.PERSISTED_NBT_TAG);
        root.put(Player.PERSISTED_NBT_TAG, tag);
        return tag;
    }

    public static void setDead(Player player, boolean dead) {
        takeOff(player);
        data(player).putBoolean(AMPUTATED, false);
        data(player).putBoolean(DEAD, dead);
        if (!dead) player.removeEffect(ModContent.DEAD_ARM.get());
    }

    private static final String AMPUTATED = "anomalies_amputated";
    private static final String WORN = "anomalies_prosthetic";

    // снимает протез и возвращает предмет игроку
    private static boolean takeOff(Player player) {
        String id = data(player).getString(WORN);
        if (id.isEmpty()) return false;
        data(player).remove(WORN);
        Item item = ForgeRegistries.ITEMS.getValue(new ResourceLocation(id));
        give(player, new ItemStack(item));
        return true;
    }

    private static void give(Player player, ItemStack stack) {
        if (!player.getInventory().add(stack)) player.drop(stack, false);
    }

    private static void say(Player player, String key) {
        player.displayClientMessage(Component.translatable("message.anomalies." + key), true);
    }

    public static boolean useSaw(Player player) {
        if (takeOff(player)) {
            data(player).putBoolean(DEAD, true);
            say(player, "taken_off");
            return false;
        }
        if (!data(player).getBoolean(DEAD)) {
            say(player, "healthy");
            return false;
        }
        if (data(player).getBoolean(AMPUTATED)) {
            say(player, "already");
            return false;
        }
        data(player).putBoolean(AMPUTATED, true);
        player.hurt(player.damageSources().generic(), 6.0F);
        say(player, "amputated");
        return true;
    }

    public static boolean wear(Player player, ItemStack stack) {
        if (!data(player).getBoolean(AMPUTATED)) {
            say(player, "need_amputation");
            return false;
        }
        String id = ForgeRegistries.ITEMS.getKey(stack.getItem()).toString();
        stack.shrink(1);
        takeOff(player);
        data(player).putString(WORN, id);
        data(player).putBoolean(DEAD, false);
        player.removeEffect(ModContent.DEAD_ARM.get());
        say(player, "worn");
        return true;
    }

    private static boolean isDeadHand(Player player, InteractionHand hand) {
        if (!player.hasEffect(ModContent.DEAD_ARM.get())) return false;
        HumanoidArm arm = hand == InteractionHand.MAIN_HAND
            ? player.getMainArm() : player.getMainArm().getOpposite();
        return arm == HumanoidArm.RIGHT;
    }

    @SubscribeEvent
    public static void onLogin(PlayerEvent.PlayerLoggedInEvent event) {
        CompoundTag tag = data(event.getEntity());
        if (tag.getBoolean(ROLLED)) return;
        tag.putBoolean(ROLLED, true);
        tag.putBoolean(DEAD, event.getEntity().getRandom().nextDouble() < CHANCE);
    }

    @SubscribeEvent
    public static void onTick(TickEvent.PlayerTickEvent event) {
        Player player = event.player;
        if (event.phase != TickEvent.Phase.END || player.level().isClientSide) return;
        if (data(player).getBoolean(DEAD) && !player.hasEffect(ModContent.DEAD_ARM.get())) {
            player.addEffect(new MobEffectInstance(ModContent.DEAD_ARM.get(),
                MobEffectInstance.INFINITE_DURATION, 0, false, false, true));
        }
    }

    @SubscribeEvent
    public static void onAttack(AttackEntityEvent event) {
        if (isDeadHand(event.getEntity(), InteractionHand.MAIN_HAND)) event.setCanceled(true);
    }

    @SubscribeEvent
    public static void onBreak(BlockEvent.BreakEvent event) {
        if (isDeadHand(event.getPlayer(), InteractionHand.MAIN_HAND)) event.setCanceled(true);
    }

    @SubscribeEvent
    public static void onLeftClick(PlayerInteractEvent.LeftClickBlock event) {
        if (isDeadHand(event.getEntity(), InteractionHand.MAIN_HAND)) event.setCanceled(true);
    }

    @SubscribeEvent
    public static void onUseItem(PlayerInteractEvent.RightClickItem event) {
        if (isDeadHand(event.getEntity(), event.getHand())) {
            event.setCancellationResult(InteractionResult.PASS);
            event.setCanceled(true);
        }
    }

    @SubscribeEvent
    public static void onUseBlock(PlayerInteractEvent.RightClickBlock event) {
        if (isDeadHand(event.getEntity(), event.getHand())) {
            event.setCancellationResult(InteractionResult.PASS);
            event.setCanceled(true);
        }
    }

    @SubscribeEvent
    public static void onUseEntity(PlayerInteractEvent.EntityInteract event) {
        if (isDeadHand(event.getEntity(), event.getHand())) {
            event.setCancellationResult(InteractionResult.PASS);
            event.setCanceled(true);
        }
    }

    @SubscribeEvent
    public static void onUseEntityAt(PlayerInteractEvent.EntityInteractSpecific event) {
        if (isDeadHand(event.getEntity(), event.getHand())) {
            event.setCancellationResult(InteractionResult.PASS);
            event.setCanceled(true);
        }
    }
}
