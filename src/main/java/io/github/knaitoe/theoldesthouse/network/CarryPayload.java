package io.github.knaitoe.theoldesthouse.network;

import io.github.knaitoe.theoldesthouse.TheOldestHouse;
import io.netty.buffer.ByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.phys.Vec3;

/** 0.4.836: what carries a reader this tick, for their own client to add to their step (labyrinth.Carry): which way, how much, and between which speeds that way. */
public record CarryPayload(Vec3 way, float push, float least, float most) implements CustomPacketPayload {
    public static final Type<CarryPayload> TYPE = new Type<>(ResourceLocation.fromNamespaceAndPath(TheOldestHouse.MOD_ID, "carry"));
    public static final StreamCodec<ByteBuf, CarryPayload> STREAM_CODEC = StreamCodec.composite(
            ByteBufCodecs.VECTOR3F.map(Vec3::new, Vec3::toVector3f), CarryPayload::way,
            ByteBufCodecs.FLOAT, CarryPayload::push, ByteBufCodecs.FLOAT, CarryPayload::least, ByteBufCodecs.FLOAT, CarryPayload::most, CarryPayload::new);

    @Override
    public Type<CarryPayload> type() {
        return TYPE;
    }
}
