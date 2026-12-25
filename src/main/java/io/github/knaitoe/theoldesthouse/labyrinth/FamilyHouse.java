package io.github.knaitoe.theoldesthouse.labyrinth;

import java.util.*;
import javax.annotation.Nullable;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.Tag;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.level.levelgen.structure.BoundingBox;
import net.minecraft.world.phys.Vec3;

/**
 * 0.4.833: how the family's copy of a reader's home stands, and where in it everybody and everything of the story is ({@link FamilyPlan}), as
 * it is kept in the copy's record. All of it is counted from the place's base.
 *
 * @param box    everything that was laid, with the gray walls round it and the hall
 * @param turn   how it was turned about the head of the bed, and {@code shift}, how far it was moved then
 * @param leaves both halves of the front door, and of the one beside it that opens with it
 * @param people where each of them stands: by the door, in the kitchen, by the bed, and all of them at dinner
 * @param extra  the lower half of the door nobody built, and the way its stair goes down
 */
record FamilyHouse(BoundingBox box,Rotation turn,BlockPos shift,List<BlockPos> leaves,BlockPos bed,BlockPos kitchen,Map<String,Vec3> people,Hung photo,Hung frame,Hung extra) {
    static final String FATHER="Father",MOTHER="Mother",YOUNGEST="Youngest",FATHER_DINNER="FatherAtDinner",YOUNGEST_DINNER="YoungestAtDinner",NEW_CHILD="NewChild";
    /** In the copy's record. */
    static final String KEY="House0833";
    /** Something in a cell, and the way it looks. */
    record Hung(BlockPos at,Direction facing){
        private CompoundTag write(){var t=new CompoundTag();t.putLong("At",at.asLong());t.putString("Facing",facing.getName());return t;}
        private static Hung read(CompoundTag t){return new Hung(BlockPos.of(t.getLong("At")),Objects.requireNonNullElse(Direction.byName(t.getString("Facing")),Direction.SOUTH));}
    }
    BlockPos front(){return leaves.getFirst();}
    /** The cell inside the front door; one goes out by it to the south. */
    BlockPos inside(){return front().north();}
    /** Where a cell of the home, counted from its bed, has come to. */
    BlockPos of(BlockPos cell){return cell.rotate(turn).offset(shift);}
    /** And back: the cell of the home that stands there now. */
    BlockPos home(BlockPos at){return at.subtract(shift).rotate(turn==Rotation.CLOCKWISE_90?Rotation.COUNTERCLOCKWISE_90:turn==Rotation.COUNTERCLOCKWISE_90?Rotation.CLOCKWISE_90:turn);}
    /** The same as {@link #of(BlockPos)} for a point that is not the middle of a cell. */
    Vec3 of(Vec3 point){
        double x=point.x-.5,z=point.z-.5;var at=switch(turn){case CLOCKWISE_90->new Vec3(.5-z,point.y,.5+x);case CLOCKWISE_180->new Vec3(.5-x,point.y,.5-z);case COUNTERCLOCKWISE_90->new Vec3(.5+z,point.y,.5-x);default->point;};
        return at.add(shift.getX(),shift.getY(),shift.getZ());
    }
    /** How far round it was turned, as a body turns. */
    float degrees(){return switch(turn){case CLOCKWISE_90->90;case CLOCKWISE_180->180;case COUNTERCLOCKWISE_90->270;default->0;};}

    CompoundTag write(){
        var t=new CompoundTag();t.putIntArray("Box",new int[]{box.minX(),box.minY(),box.minZ(),box.maxX(),box.maxY(),box.maxZ()});t.putString("Turn",turn.getSerializedName());t.putLong("Shift",shift.asLong());
        t.putLongArray("Leaves",leaves.stream().mapToLong(BlockPos::asLong).toArray());t.putLong("Bed",bed.asLong());t.putLong("Kitchen",kitchen.asLong());
        var all=new CompoundTag();people.forEach((name,at)->all.putIntArray(name,new int[]{(int)Math.round(at.x*64),(int)Math.round(at.y*64),(int)Math.round(at.z*64)}));t.put("People",all);
        t.put("Photo",photo.write());t.put("Frame",frame.write());t.put("Extra",extra.write());return t;
    }
    static @Nullable FamilyHouse read(CompoundTag meta){
        if(!meta.contains(KEY,Tag.TAG_COMPOUND))return null;var t=meta.getCompound(KEY);int[] b=t.getIntArray("Box");if(b.length!=6)return null;
        var turn=Arrays.stream(Rotation.values()).filter(r->r.getSerializedName().equals(t.getString("Turn"))).findFirst().orElse(Rotation.NONE);
        var people=new HashMap<String,Vec3>();var all=t.getCompound("People");for(var name:all.getAllKeys()){int[] at=all.getIntArray(name);if(at.length==3)people.put(name,new Vec3(at[0]/64D,at[1]/64D,at[2]/64D));}
        return new FamilyHouse(new BoundingBox(b[0],b[1],b[2],b[3],b[4],b[5]),turn,BlockPos.of(t.getLong("Shift")),Arrays.stream(t.getLongArray("Leaves")).mapToObj(BlockPos::of).toList(),BlockPos.of(t.getLong("Bed")),BlockPos.of(t.getLong("Kitchen")),people,
            Hung.read(t.getCompound("Photo")),Hung.read(t.getCompound("Frame")),Hung.read(t.getCompound("Extra")));
    }
}
