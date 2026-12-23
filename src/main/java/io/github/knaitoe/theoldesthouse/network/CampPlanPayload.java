package io.github.knaitoe.theoldesthouse.network;
import io.github.knaitoe.theoldesthouse.TheOldestHouse;
import io.netty.buffer.ByteBuf;
import net.minecraft.network.codec.*;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
/** 0.4.829: one of the camp's plans, opened on the screen of the reader who has just taken it down (CampGames; which of CampPlanItem.Plan it is). */
public record CampPlanPayload(int plan) implements CustomPacketPayload {
    public static final Type<CampPlanPayload> TYPE=new Type<>(ResourceLocation.fromNamespaceAndPath(TheOldestHouse.MOD_ID,"camp_plan"));
    public static final StreamCodec<ByteBuf,CampPlanPayload> STREAM_CODEC=StreamCodec.composite(ByteBufCodecs.VAR_INT,CampPlanPayload::plan,CampPlanPayload::new);
    @Override public Type<CampPlanPayload> type(){return TYPE;}
}
