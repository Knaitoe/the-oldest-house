package io.github.knaitoe.theoldesthouse.network;

import io.github.knaitoe.theoldesthouse.TheOldestHouse;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;

/**
 * From the client: the held frame of the crossing with this token has lifted, so the player sees the far side. A door
 * the crossing came through opens now rather than at its fallback.
 */
public record HouseTransitionLiftedPayload(int token) implements CustomPacketPayload {
    public static final Type<HouseTransitionLiftedPayload> TYPE = new Type<>(
            ResourceLocation.fromNamespaceAndPath(TheOldestHouse.MOD_ID, "transition_lifted")
    );

    public static final StreamCodec<FriendlyByteBuf, HouseTransitionLiftedPayload> STREAM_CODEC =
            StreamCodec.composite(
                    ByteBufCodecs.VAR_INT,
                    HouseTransitionLiftedPayload::token,
                    HouseTransitionLiftedPayload::new
            );

    @Override
    public Type<HouseTransitionLiftedPayload> type() {
        return TYPE;
    }
}
