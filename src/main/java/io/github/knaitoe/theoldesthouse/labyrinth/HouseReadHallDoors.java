package io.github.knaitoe.theoldesthouse.labyrinth;

import javax.annotation.Nullable;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerPlayer;

/**
 * 0.4.782, Further Down: what is behind the hall's apartment doors, heard through them, and how each answers a knock. Every beat is
 * timed off the room's own age, kept in the reader's visit, so it waits while they are away and goes on when they come back.
 */
public final class HouseReadHallDoors {
    private HouseReadHallDoors(){}

    /** What carries through a flat's door before it has answered. The old woman's door carries nothing: her crying would be a voice. */
    public static @Nullable DoorSounds.Carry through(CompoundTag visit,HouseReadHall.Flat flat){
        return switch(flat){
            case KID->DoorSounds.Carry.BALL;
            case MUSIC->DoorSounds.Carry.MUSIC;
            case DOG->DoorSounds.Carry.DOG;
            case TELEVISION->DoorSounds.Carry.TELEVISION;
            case WATER->DoorSounds.Carry.WATER;
            case WOMAN->null;
        };
    }
    static void knocked(ServerPlayer p,BlockPos b,CompoundTag visit,int age,HouseReadHall.Flat flat){}
    static void tick(ServerPlayer p,BlockPos b,CompoundTag visit,int age){}
}
