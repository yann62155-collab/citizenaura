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

    public static final StreamCodec<RegistryFriendlyByteBuf, AuraSyncPayload> STREAM_CODEC =
            StreamCodec.composite(
                    ByteBufCodecs.STRING_UTF8, AuraSyncPayload::playerId,
                    ByteBufCodecs.STRING_UTF8, AuraSyncPayload::playerName,
                    ByteBufCodecs.VAR_INT, AuraSyncPayload::color,
                    ByteBufCodecs.STRING_UTF8, AuraSyncPayload::style,
                    ByteBufCodecs.BOOL, AuraSyncPayload::remove,
                    ByteBufCodecs.BOOL, AuraSyncPayload::clearAll,
                    ByteBufCodecs.STRING_UTF8, AuraSyncPayload::settings,
                    AuraSyncPayload::new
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
