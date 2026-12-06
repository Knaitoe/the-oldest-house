package io.github.knaitoe.theoldesthouse.network;

import io.github.knaitoe.theoldesthouse.TheOldestHouse;
import net.minecraft.core.BlockPos;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;

/**
 * The server has just opened or shut the House's front or back door (its lower half at {@code door}) in both dimensions:
 * a client near it draws the door swinging there instead of jumping. Sent ahead of the block change itself.
 */
public record HouseDoorSwingPayload(BlockPos door, boolean open) implements CustomPacketPayload {
    public static final Type<HouseDoorSwingPayload> TYPE = new Type<>(
            ResourceLocation.fromNamespaceAndPath(TheOldestHouse.MOD_ID, "door_swing")
    );

    public static final StreamCodec<FriendlyByteBuf, HouseDoorSwingPayload> STREAM_CODEC =
            StreamCodec.composite(
                    BlockPos.STREAM_CODEC,
                    HouseDoorSwingPayload::door,
                    ByteBufCodecs.BOOL,
                    HouseDoorSwingPayload::open,
                    HouseDoorSwingPayload::new
            );

    @Override
    public Type<HouseDoorSwingPayload> type() {
        return TYPE;
    }
}
