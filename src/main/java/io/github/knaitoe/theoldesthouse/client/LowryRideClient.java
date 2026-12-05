package io.github.knaitoe.theoldesthouse.client;

import io.github.knaitoe.theoldesthouse.network.LowryRidePayload;
import javax.annotation.Nullable;

/** 0.4.770, Until Evening: the night coach's ride as this reader last heard it (LowryRidePayload). The road, the snow and the coach's
 * sounds are drawn from it. */
public final class LowryRideClient {
    private LowryRideClient(){}
    @Nullable private static LowryRidePayload ride;
    public static void accept(LowryRidePayload p){ride=p;}
    @Nullable public static LowryRidePayload ride(){return ride;}
}
