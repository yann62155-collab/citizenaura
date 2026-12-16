package fr.citizen.aura.network;

import fr.citizen.aura.CitizenAura;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;

public record AuraSyncPayload(
        String playerId,
        String playerName,
        int color,
        String style,
        boolean remove,
        boolean clearAll,
        String settings
) implements CustomPacketPayload {
    public static final Type<AuraSyncPayload> TYPE =
            new Type<>(ResourceLocation.fromNamespaceAndPath(CitizenAura.MOD_ID, "aura_sync"));

    // A custom codec is used because StreamCodec.composite supports at most six fields
    // in the Minecraft 1.21.1 API, while this payload carries seven.
    public static final StreamCodec<RegistryFriendlyByteBuf, AuraSyncPayload> STREAM_CODEC =
            StreamCodec.of(
                    (buf, payload) -> {
                        ByteBufCodecs.STRING_UTF8.encode(buf, payload.playerId());
                        ByteBufCodecs.STRING_UTF8.encode(buf, payload.playerName());
                        ByteBufCodecs.VAR_INT.encode(buf, payload.color());
                        ByteBufCodecs.STRING_UTF8.encode(buf, payload.style());
                        ByteBufCodecs.BOOL.encode(buf, payload.remove());
                        ByteBufCodecs.BOOL.encode(buf, payload.clearAll());
                        ByteBufCodecs.STRING_UTF8.encode(buf, payload.settings());
                    },
                    buf -> new AuraSyncPayload(
                            ByteBufCodecs.STRING_UTF8.decode(buf),
                            ByteBufCodecs.STRING_UTF8.decode(buf),
                            ByteBufCodecs.VAR_INT.decode(buf),
                            ByteBufCodecs.STRING_UTF8.decode(buf),
                            ByteBufCodecs.BOOL.decode(buf),
                            ByteBufCodecs.BOOL.decode(buf),
                            ByteBufCodecs.STRING_UTF8.decode(buf)
                    )
            );

    public static AuraSyncPayload upsert(java.util.UUID id, String name, int color, String style) {
        return new AuraSyncPayload(id.toString(), name, color, style, false, false, "16777215,1,1,1");
    }

    public static AuraSyncPayload remove(java.util.UUID id) {
        return new AuraSyncPayload(id.toString(), "", 0, "", true, false, "");
    }

    public static AuraSyncPayload clear() {
        return new AuraSyncPayload("", "", 0, "", false, true, "");
    }

    public static AuraSyncPayload upsert(java.util.UUID id, String name, int color, String style,
                                         int secondaryColor, float scale, float intensity, float speed) {
        String settings = (secondaryColor & 0xFFFFFF) + "," + scale + "," + intensity + "," + speed;
        return new AuraSyncPayload(id.toString(), name, color, style, false, false, settings);
    }

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }
}
