package io.github.knaitoe.theoldesthouse.network;

import io.github.knaitoe.theoldesthouse.TheOldestHouse;
import io.netty.buffer.ByteBuf;
import java.util.List;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;

/**
 * TEMPORARY testing aid: the vignettes an operator can open a test door to, for the testing panel (client.VignettePanelScreen).
 * Each entry is the place's id, a short kind label, and whether it stands built yet. It carries no authority: a click only runs
 * the operator-only test door command.
 */
public record VignettePanelPayload(List<String> ids,List<String> kinds,List<Boolean> ready) implements CustomPacketPayload {
    public static final Type<VignettePanelPayload> TYPE=new Type<>(ResourceLocation.fromNamespaceAndPath(TheOldestHouse.MOD_ID,"vignette_panel"));
    public static final StreamCodec<ByteBuf,VignettePanelPayload> STREAM_CODEC=StreamCodec.composite(
            ByteBufCodecs.STRING_UTF8.apply(ByteBufCodecs.list()),VignettePanelPayload::ids,
            ByteBufCodecs.STRING_UTF8.apply(ByteBufCodecs.list()),VignettePanelPayload::kinds,
            ByteBufCodecs.BOOL.apply(ByteBufCodecs.list()),VignettePanelPayload::ready,
            VignettePanelPayload::new);
    @Override public Type<VignettePanelPayload> type(){return TYPE;}
}
