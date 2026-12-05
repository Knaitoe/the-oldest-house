package io.github.knaitoe.theoldesthouse.network;

import io.github.knaitoe.theoldesthouse.TheOldestHouse;
import net.minecraft.core.BlockPos;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;

/**
 * The player has turned the handle of the House's front or back door (its lower half at {@code door}): the crossing with
 * this token follows in a moment, and meanwhile their view turns to face the door.
 */
public record HouseDoorHandlePayload(int token, BlockPos door) implements CustomPacketPayload {
    public static final Type<HouseDoorHandlePayload> TYPE = new Type<>(
            ResourceLocation.fromNamespaceAndPath(TheOldestHouse.MOD_ID, "door_handle")
    );

    public static final StreamCodec<FriendlyByteBuf, HouseDoorHandlePayload> STREAM_CODEC =
            StreamCodec.composite(
                    ByteBufCodecs.VAR_INT,
                    HouseDoorHandlePayload::token,
                    BlockPos.STREAM_CODEC,
                    HouseDoorHandlePayload::door,
                    HouseDoorHandlePayload::new
            );

    @Override
    public Type<HouseDoorHandlePayload> type() {
        return TYPE;
    }
}
