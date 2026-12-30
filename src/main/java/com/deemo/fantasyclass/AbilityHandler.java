package com.deemo.fantasyclass;

import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.minecraft.entity.effect.StatusEffectInstance;
import net.minecraft.entity.effect.StatusEffects;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.text.Text;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

public final class AbilityHandler {
    private static final Map<UUID, Long> COOLDOWNS = new HashMap<>();
    private static final long COOLDOWN_TICKS = 30L * 20L;

    private AbilityHandler() {}

    public static void register() {
        ServerTickEvents.END_SERVER_TICK.register(server -> {
            for (ServerPlayerEntity player : server.getPlayerManager().getPlayerList()) {
                ClassType type = ClassData.get(server).get(player.getUuid());
                if (type != null) applyPassive(player, type);
            }
        });
    }

    public static void applyPassive(ServerPlayerEntity player, ClassType type) {
        switch (type) {
            case WARRIOR -> refresh(player, StatusEffects.STRENGTH, 0);
            case MAGE -> refresh(player, StatusEffects.HASTE, 0);
            case ROGUE -> refresh(player, StatusEffects.SPEED, 0);
        }
    }

    private static void refresh(ServerPlayerEntity player,
                                net.minecraft.entity.effect.StatusEffect effect,
                                int amplifier) {
        StatusEffectInstance current = player.getStatusEffect(effect);
        if (current == null || current.getDuration() <= 25) {
            player.addStatusEffect(new StatusEffectInstance(
                    effect, 60, amplifier, true, false, true));
        }
    }

    public static void use(ServerPlayerEntity player) {
        ClassType type = ClassData.get(player.getServer()).get(player.getUuid());
        if (type == null) {
            player.sendMessage(Text.literal("먼저 직업을 선택하세요. (/J 키)"), true);
            return;
        }

        long now = player.getServerWorld().getTime();
        long last = COOLDOWNS.getOrDefault(player.getUuid(), Long.MIN_VALUE / 2);
        if (now - last < COOLDOWN_TICKS) {
            long left = (COOLDOWN_TICKS - (now - last) + 19) / 20;
            player.sendMessage(Text.literal("스킬 재사용 대기시간: " + left + "초"), true);
            return;
        }

        switch (type) {
            case WARRIOR -> {
                player.addStatusEffect(new StatusEffectInstance(StatusEffects.STRENGTH, 160, 1));
                player.addStatusEffect(new StatusEffectInstance(StatusEffects.RESISTANCE, 160, 0));
            }
            case MAGE -> {
                player.addStatusEffect(new StatusEffectInstance(StatusEffects.REGENERATION, 160, 1));
                player.addStatusEffect(new StatusEffectInstance(StatusEffects.HASTE, 160, 1));
            }
            case ROGUE -> {
                player.addStatusEffect(new StatusEffectInstance(StatusEffects.SPEED, 160, 2));
                player.addStatusEffect(new StatusEffectInstance(StatusEffects.INVISIBILITY, 100, 0));
            }
        }

        COOLDOWNS.put(player.getUuid(), now);
        player.sendMessage(Text.literal(type.displayName + " 스킬을 사용했습니다!"), true);
    }
}
