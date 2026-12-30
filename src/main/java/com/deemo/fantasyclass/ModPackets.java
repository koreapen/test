package com.deemo.fantasyclass;

import net.fabricmc.fabric.api.networking.v1.PacketByteBufs;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.util.Identifier;
import net.minecraft.text.Text;

public final class ModPackets {
    public static final Identifier SELECT_CLASS =
            new Identifier("fantasyclass", "select_class");
    public static final Identifier USE_ABILITY =
            new Identifier("fantasyclass", "use_ability");

    private ModPackets() {}

    public static void registerServerReceivers() {
        ServerPlayNetworking.registerGlobalReceiver(SELECT_CLASS,
                (server, player, handler, buf, responseSender) -> {
                    String id = buf.readString(32);
                    server.execute(() -> {
                        ClassType type = ClassType.fromId(id);
                        if (type == null) return;
                        ClassData.get(server).set(player.getUuid(), type);
                        AbilityHandler.applyPassive(player, type);
                        player.sendMessage(Text.literal("직업이 " + type.displayName + "으로 선택되었습니다."), false);
                    });
                });

        ServerPlayNetworking.registerGlobalReceiver(USE_ABILITY,
                (server, player, handler, buf, responseSender) ->
                        server.execute(() -> AbilityHandler.use(player)));
    }

    public static void sendClassSelection(ClassType type) {
        var buf = PacketByteBufs.create();
        buf.writeString(type.name());
        net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking.send(SELECT_CLASS, buf);
    }

    public static void sendAbilityUse() {
        var buf = PacketByteBufs.create();
        net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking.send(USE_ABILITY, buf);
    }
}
