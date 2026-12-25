package io.github.knaitoe.theoldesthouse.client;

import io.github.knaitoe.theoldesthouse.labyrinth.Carry;
import io.github.knaitoe.theoldesthouse.network.CarryPayload;
import net.minecraft.client.Minecraft;

/** 0.4.836: wind and water on the reader's own client: added to the step they are making, and never put in its place (labyrinth.Carry). */
public final class CarryClient {
    private CarryClient() {
    }

    public static void accept(CarryPayload carry) {
        var reader = Minecraft.getInstance().player;
        if (reader == null || !reader.isAlive() || reader.isSpectator()) return;
        reader.setDeltaMovement(Carry.carried(reader.getDeltaMovement(), carry.way(), carry.push(), carry.least(), carry.most()));
    }
}
