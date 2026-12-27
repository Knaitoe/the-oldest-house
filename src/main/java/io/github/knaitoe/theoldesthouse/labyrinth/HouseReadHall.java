package io.github.knaitoe.theoldesthouse.labyrinth;

import java.util.Locale;
import javax.annotation.Nullable;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.HorizontalDirectionalBlock;
import io.github.knaitoe.theoldesthouse.labyrinth.HouseReadPropBlock.Part;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;

/**
 * 0.4.782, Further Down (the owner's design, December 6): the seventh quiet room, an apartment hall of seven doors that teaches
 * knocking. The reader comes in at the south end; the doors run north along both walls to the silent door at the far end, and past it
 * a small dark space is the way on.
 */
public final class HouseReadHall {
    private HouseReadHall(){}
    private static final int F=Block.UPDATE_CLIENTS|Block.UPDATE_KNOWN_SHAPE;
    /** The hall's walls stand at x = ±{@link #HALF}; its far wall, with the silent door in it, at z = {@link #END}. */
    public static final int HALF=3,END=-40;
    /** The silent door: the way on. */
    public static final BlockPos EXIT=new BlockPos(0,0,END);
    /**
     * The hall has no written note: the owner's draft keeps it out of what the House reads of the reader. The quiet rooms' note spot
     * is an empty cell by the way in, so nothing is ever written there.
     */
    public static final BlockPos NOTE_AT=new BlockPos(2,2,1);

    /** The six apartment doors, in the order the reader passes them. */
    public enum Flat {
        KID(-3,-1),MUSIC(3,-7),DOG(-3,-13),TELEVISION(3,-19),WATER(-3,-25),WOMAN(3,-31);
        public final BlockPos door;
        Flat(int x,int z){door=new BlockPos(x,0,z);}
        /** The door block's facing: out of the hall, so that its leaf sits flush with the hall's wall. */
        public Direction facing(){return door.getX()<0?Direction.WEST:Direction.EAST;}
        /** The hall-side cell in front of the door, where its light, peephole and lamp are. */
        public BlockPos foot(){return door.relative(facing().getOpposite());}
        public String key(){return name().toLowerCase(Locale.ROOT);}
    }

    /** A fitting on a door's face (the carving, a peephole, the light at its foot) is struck as the door it is on; the lamp over it is not. */
    public static BlockPos struck(BlockState s,BlockPos at){
        if(!s.is(HouseReadRegistry.FITTING.get()))return at;
        return switch(s.getValue(HouseReadPropBlock.PART)){
            case CARVING,PEEPHOLE,UNDER_LIGHT,UNDER_BLUE,UNDER_WATER->at.relative(s.getValue(HorizontalDirectionalBlock.FACING).getOpposite());
            default->at;
        };
    }

    // ------------------------------------------------------------------------------------------------ 0.4.783: the old woman
    /** Her two looks, as silhouette phases: fair and dark, one plainly unlike the reader's. */
    public static final int WOMAN_FAIR=11,WOMAN_DARK=12;
    public static boolean woman(int phase){return phase==WOMAN_FAIR||phase==WOMAN_DARK;}
    /** Her face hopeful, hopeful as she speaks, a scowl, the lean out into the hall, and (0.4.786) the scowl as she speaks. */
    public static final int HOPEFUL=0,SPEAKING=1,SCOWL=2,LEAN=3,SCOWL_SPEAKING=4;
    /** Her apartment, behind her door: the doorway she stands in, the child's coat and shoes by it, her light. */
    public static final BlockPos HOARD_DOORWAY=new BlockPos(4,0,-31),HOARD_COAT=new BlockPos(4,0,-30),HOARD_SHOES=new BlockPos(4,0,-32),HOARD_LIGHT=new BlockPos(6,2,-31);

    // ------------------------------------------------------------------------------------------------ 0.4.783: the door behind
    /** Past this line of the hall (its z), the television door opens behind the reader. */
    public static final int MIDDLE=-22;
    /** 0.4.783: past this, every peephole behind the reader is black. */
    public static final int FAR=-33;
    /** 0.4.783: after the step through the silent door, when the many hands start on it, and when the reader is out of the hall. */
    public static final int HANDS=10,OUT=70;
    /** The television's room behind its door: the set across the room, facing the door, and the doorway nobody gets past. */
    public static final BlockPos TV_AT=new BlockPos(6,0,-19),TV_DOORWAY=new BlockPos(4,0,-19);
    /** The middle of the television's screen, in the world: what a reader turns to face. */
    public static net.minecraft.world.phys.Vec3 screen(BlockPos b){return new net.minecraft.world.phys.Vec3(b.getX()+TV_AT.getX()+.11,b.getY()+TV_AT.getY()+1,b.getZ()+TV_AT.getZ()+.44);}

    /** 0.4.842: with the two flats that open, the television's and the old woman's. They had stood beside it, on ground nobody held while the hall was built. */
    public static AABB bounds(BlockPos b){return new AABB(b.getX()-4,b.getY()-3,b.getZ()-45,b.getX()+11,b.getY()+7,b.getZ()+6);}

    static void build(ServerLevel l,BlockPos b){
        BuildBlocks.box(l,b.offset(-4,-3,-45),b.offset(4,6,5),Blocks.AIR.defaultBlockState(),F);
        BlockState wall=HouseReadRegistry.PANELS.get().defaultBlockState(),floor=HouseReadRegistry.CARPET.get().defaultBlockState(),ceiling=HouseReadRegistry.CEILING_TILE.get().defaultBlockState();
        var door=HouseReadRegistry.PANEL_DOOR.get();
        HouseReadRemainingRooms.shell(l,b,HALF,END,wall,floor,ceiling,door);
        // Past the silent door, a small dark space: three wide, three deep, three high.
        BuildBlocks.box(l,b.offset(-2,-1,END-4),b.offset(2,3,END-1),wall,F);
        BuildBlocks.box(l,b.offset(-1,0,END-3),b.offset(1,2,END-1),Blocks.AIR.defaultBlockState(),F);
        BuildBlocks.box(l,b.offset(-1,-1,END-3),b.offset(1,-1,END-1),floor,F);
        HouseReadRooms.door(l,b,EXIT,door,Direction.NORTH);
        for(var flat:Flat.values())HouseReadRooms.door(l,b,flat.door,door,flat.facing());
        // Every door has a peephole at eye height and a lamp over it. The peepholes start lit, but the silent door's.
        for(var flat:Flat.values()){fit(l,b,flat.foot().above(),Part.PEEPHOLE,flat.facing().getOpposite());fit(l,b,flat.foot().above(3),Part.HALL_LAMP,flat.facing().getOpposite());}
        fit(l,b,EXIT.south().above(),HouseReadRooms.part(Part.PEEPHOLE).setValue(HorizontalDirectionalBlock.FACING,Direction.SOUTH).setValue(HouseReadPropBlock.TURNED,true));
        fit(l,b,EXIT.south().above(3),Part.HALL_LAMP,Direction.SOUTH);
        // What leaks out under them: lamplight under the music and the dog, the television's blue, the water door's dry gap, and the
        // kid's carving low on theirs. Nothing under the old woman's door or the silent door.
        fit(l,b,Flat.MUSIC.foot(),Part.UNDER_LIGHT,Flat.MUSIC.facing().getOpposite());fit(l,b,Flat.DOG.foot(),Part.UNDER_LIGHT,Flat.DOG.facing().getOpposite());
        fit(l,b,Flat.TELEVISION.foot(),Part.UNDER_BLUE,Flat.TELEVISION.facing().getOpposite());fit(l,b,Flat.WATER.foot(),Part.UNDER_WATER,Flat.WATER.facing().getOpposite());
        fit(l,b,Flat.KID.foot(),Part.CARVING,Flat.KID.facing().getOpposite());
        hoard(l,b,wall,floor,ceiling);
        television(l,b,wall,floor,ceiling);
    }
    /**
     * 0.4.783: behind the television door, a small dark room with the set across it, facing the door, off. It is the door that opens
     * behind the reader once they are past the middle of the hall. Nobody gets past its doorway.
     */
    private static void television(ServerLevel l,BlockPos b,BlockState wall,BlockState floor,BlockState ceiling){
        BuildBlocks.box(l,b.offset(4,-1,-21),b.offset(7,3,-17),wall,F);
        BuildBlocks.box(l,b.offset(4,0,-20),b.offset(6,2,-18),Blocks.AIR.defaultBlockState(),F);
        BuildBlocks.box(l,b.offset(4,-1,-20),b.offset(6,-1,-18),floor,F);BuildBlocks.box(l,b.offset(4,3,-20),b.offset(6,3,-18),ceiling,F);
        fit(l,b,TV_AT,HouseReadRooms.part(Part.CRT).setValue(HorizontalDirectionalBlock.FACING,Direction.WEST).setValue(HouseReadPropBlock.TURNED,true));
        fit(l,b,TV_DOORWAY,Part.THRESHOLD,Direction.WEST);fit(l,b,TV_DOORWAY.above(),Part.THRESHOLD,Direction.WEST);
    }
    /**
     * 0.4.783: behind the old woman's door, a hoarder's apartment: newspapers stacked to the ceiling with one narrow path between them
     * from the door to a window they block, bags and boxes, and by the door, kept clear of all of it, a child's coat on a low hook and a
     * small pair of shoes. Her light is off until the knock. Nobody gets past the doorway she stands in.
     */
    private static void hoard(ServerLevel l,BlockPos b,BlockState wall,BlockState floor,BlockState ceiling){
        BuildBlocks.box(l,b.offset(4,-1,-34),b.offset(10,3,-28),wall,F);
        BuildBlocks.box(l,b.offset(4,0,-33),b.offset(8,2,-29),Blocks.AIR.defaultBlockState(),F);
        BuildBlocks.box(l,b.offset(4,-1,-33),b.offset(8,-1,-29),floor,F);BuildBlocks.box(l,b.offset(4,3,-33),b.offset(8,3,-29),ceiling,F);
        // Bags and boxes along the path, some on the floor and some up on a stack. Nothing stands on them: 0.4.842, stacks had hung over four of them.
        var heaps=java.util.List.of(new Heap(new BlockPos(5,2,-30),CalderTownBlock.of(CalderTownBlock.Kind.BAGS,Direction.WEST,2)),new Heap(new BlockPos(6,0,-32),CalderTownBlock.of(CalderTownBlock.Kind.BAGS,Direction.EAST,1)),
                new Heap(new BlockPos(5,1,-32),CalderTownBlock.of(CalderTownBlock.Kind.BOXES,Direction.NORTH,1)),new Heap(new BlockPos(7,0,-30),CalderTownBlock.of(CalderTownBlock.Kind.BOXES,Direction.SOUTH,3)),
                new Heap(new BlockPos(6,2,-30),CalderTownBlock.of(CalderTownBlock.Kind.BOXES,Direction.WEST,0)));
        for(int x=4;x<=8;x++)for(int y=0;y<=2;y++)for(int z=-33;z<=-29;z++){var cell=new BlockPos(x,y,z);
            boolean path=z==-31&&x<=7,byDoor=x==4&&(z==-30||z==-32),pane=z==-31&&x==8&&y==2;if(path||byDoor||pane||heaps.stream().anyMatch(heap->heap.keeps(cell)))continue;
            fit(l,b,new BlockPos(x,y,z),HouseReadRooms.part(Part.NEWSPAPERS).setValue(HorizontalDirectionalBlock.FACING,Direction.WEST).setValue(HouseReadPropBlock.LIFTED,(x*3+z*5+y)&3));
        }
        for(var heap:heaps)fit(l,b,heap.at,heap.what);
        // The window at the end of the path, stacks against its lower half, nothing but the night behind it.
        for(int y=1;y<=2;y++){BuildBlocks.set(l,b.offset(9,y,-31),HouseReadRegistry.WINDOW.get().defaultBlockState(),F);BuildBlocks.set(l,b.offset(10,y,-31),HouseReadRegistry.NIGHT.get().defaultBlockState(),F);}
        fit(l,b,new BlockPos(8,0,-31),HouseReadRooms.part(Part.NEWSPAPERS).setValue(HorizontalDirectionalBlock.FACING,Direction.WEST));fit(l,b,new BlockPos(8,1,-31),HouseReadRooms.part(Part.NEWSPAPERS).setValue(HorizontalDirectionalBlock.FACING,Direction.WEST).setValue(HouseReadPropBlock.LIFTED,2));
        fit(l,b,HOARD_COAT,Part.CHILD_COAT,Direction.EAST);fit(l,b,HOARD_SHOES,Part.SHOES,Direction.EAST);
        fit(l,b,HOARD_LIGHT,HouseReadRooms.part(Part.PENDANT).setValue(HorizontalDirectionalBlock.FACING,Direction.WEST).setValue(HouseReadPropBlock.TURNED,true));
        fit(l,b,HOARD_DOORWAY,Part.THRESHOLD,Direction.WEST);fit(l,b,HOARD_DOORWAY.above(),Part.THRESHOLD,Direction.WEST);
    }
    /** Something that lies on top of its stack, or on the floor. It keeps its own cell and the ones above it free of newspapers. */
    private record Heap(BlockPos at,BlockState what){boolean keeps(BlockPos cell){return cell.getX()==at.getX()&&cell.getZ()==at.getZ()&&cell.getY()>=at.getY();}}
    private static void fit(ServerLevel l,BlockPos b,BlockPos at,Part part,Direction facing){fit(l,b,at,HouseReadRooms.part(part).setValue(HorizontalDirectionalBlock.FACING,facing));}
    private static void fit(ServerLevel l,BlockPos b,BlockPos at,BlockState state){BuildBlocks.set(l,b.offset(at),state,F);}

    /** The apartment door a registered door is, in a reader's hall. */
    public static @Nullable Flat flat(LabyrinthData.Door door){
        int at=door.id.lastIndexOf("/apartment_");if(at<0||!door.id.contains("/"+HouseReadSites.Room.FURTHER_DOWN.key()+"/"))return null;
        String key=door.id.substring(at+"/apartment_".length());for(var flat:Flat.values())if(flat.key().equals(key))return flat;return null;
    }

    // ------------------------------------------------------------------------------------------------ knocking and listening
    /** How long an answer from behind a door takes, as a resident's does; how long the silent door's latch takes. */
    public static final int REPLY=DoorSounds.REPLY_AFTER,LATCH=20;
    /** After the way back has answered, how long before it answers again. */
    public static final int BACK_AGAIN=60;
    /** How long the reader stands still before the silent door knocks once from inside. */
    public static final int IDLE=600;
    static final String RESIDENT="From behind the door, someone knocks back. Twice, slowly.";
    static final String HANDS_LINE="On the hall side of the door, many hands start knocking.";

    /**
     * A knock on one of this reader's own hall doors, already sounded and rate-limited by {@link DoorSounds#knock}. The way back answers
     * from the side the reader left; the silent door answers once, and opens to the next knock; the apartment doors answer as their
     * flats do ({@link HouseReadHallDoors}).
     */
    public static void knocked(ServerPlayer p,LabyrinthData.Door door){
        var room=HouseReadSites.Room.FURTHER_DOWN;if(HouseReadSites.inside(p)!=room)return;
        String mine="house_read/"+p.getUUID()+"/"+room.key()+"/";if(!door.id.startsWith(mine))return;
        var b=HouseReadSites.base(p.server,p.getUUID(),room);var own=HouseReadSites.state(p.server,p.getUUID());var visit=own.getCompound(room.key());
        if(b==null||!visit.getBoolean("Entered"))return;int age=visit.getInt("Age");
        String name=door.id.substring(mine.length());var flat=flat(door);
        if(name.equals("entry")){if(age>=visit.getInt("BackQuietUntil")){visit.putInt("BackAt",age+REPLY);visit.putInt("BackQuietUntil",age+BACK_AGAIN);}}
        else if(name.equals("on")){
            if(visit.getBoolean("Unlatched")||visit.contains("UnlatchAt"));
            else if(visit.getBoolean("SilentAnswered"))visit.putInt("UnlatchAt",age+LATCH);
            else if(!visit.contains("SilentAt"))visit.putInt("SilentAt",age+REPLY);
        }
        // 0.4.783: a door the reader has struck, the lamp over it goes out once they have walked on past it.
        else if(flat!=null){visit.putBoolean(HouseReadHallDoors.key(flat)+"Struck",true);HouseReadHallDoors.knocked(p,b,visit,age,flat);}
        own.put(room.key(),visit);HouseReadSites.save(p.server,p.getUUID(),own);
    }
    /** What this reader hears through one of their hall doors; null for nothing. */
    public static @Nullable DoorSounds.Carry through(ServerPlayer p,LabyrinthData.Door door){
        var room=HouseReadSites.Room.FURTHER_DOWN;var flat=flat(door);
        if(flat==null||HouseReadSites.inside(p)!=room||!door.id.startsWith("house_read/"+p.getUUID()+"/"))return null;
        return HouseReadHallDoors.through(HouseReadSites.state(p.server,p.getUUID()).getCompound(room.key()),flat);
    }

    static void tick(ServerPlayer p,BlockPos b,CompoundTag visit,int age){
        // 0.4.783: a hall built before its two rooms existed, and already entered, gets them once, before either door can open on nothing.
        if(!visit.getBoolean("Rooms783")){visit.putBoolean("Rooms783",true);var l=p.serverLevel();
            if(!threshold(l.getBlockState(b.offset(HOARD_DOORWAY)))||!threshold(l.getBlockState(b.offset(TV_DOORWAY)))){
                BlockState wall=HouseReadRegistry.PANELS.get().defaultBlockState(),floor=HouseReadRegistry.CARPET.get().defaultBlockState(),ceiling=HouseReadRegistry.CEILING_TILE.get().defaultBlockState();
                hoard(l,b,wall,floor,ceiling);television(l,b,wall,floor,ceiling);}}
        // The way back: something knocks back from the side the reader left.
        if(visit.contains("BackAt")&&age>=visit.getInt("BackAt")){visit.remove("BackAt");var at=b.offset(HouseReadRooms.COAT_ENTRY);
            LiteraryVignettes.heard(p,DoorSounds.KNOCK_FAR.get(),at,.9f,.9f);DoorSounds.cue(p,"From the other side, someone knocks back.");heard(p,"hall_entry_reply",at);}
        // The silent door answers as a resident's door does, and opens to the next knock.
        var exit=b.offset(EXIT);
        if(visit.contains("SilentAt")&&!visit.getBoolean("SilentAnswered")&&age>=visit.getInt("SilentAt")){visit.putBoolean("SilentAnswered",true);
            LiteraryVignettes.heard(p,DoorSounds.KNOCK_FAR.get(),exit,.9f,.8f);DoorSounds.cue(p,RESIDENT);heard(p,"hall_silent_reply",exit);
            // 0.4.783: its peephole lights, where every other went dark.
            var peep=b.offset(EXIT.south().above());var s=p.serverLevel().getBlockState(peep);
            if(s.is(HouseReadRegistry.FITTING.get()))BuildBlocks.set(p.serverLevel(),peep,s.setValue(HouseReadPropBlock.TURNED,false),F);heard(p,"hall_silent_lit",peep);}
        if(visit.contains("UnlatchAt")&&!visit.getBoolean("Unlatched")&&age>=visit.getInt("UnlatchAt")){visit.putBoolean("Unlatched",true);
            var l=p.serverLevel();var s=l.getBlockState(exit);if(s.getBlock() instanceof net.minecraft.world.level.block.DoorBlock door)door.setOpen(null,l,s,exit,true);
            // 0.4.786 (owner: "peephole remains after door has opened"): its peephole goes with the door, as at her door and the television's.
            var peep=b.offset(EXIT.south().above());if(l.getBlockState(peep).is(HouseReadRegistry.FITTING.get()))BuildBlocks.set(l,peep,Blocks.AIR.defaultBlockState(),F);
            HouseReadSites.sound(p,net.minecraft.sounds.SoundEvents.WOODEN_DOOR_OPEN,exit,.8f);heard(p,"hall_unlatched",exit);}
        // Through it, the door slams behind the reader; a moment later many hands start knocking on it from the hall's side; and a while
        // after that the hall is left behind. Once through, nothing else in the hall goes on.
        if(visit.getBoolean("Unlatched")&&!visit.contains("ThroughAt")&&p.getZ()<b.getZ()+END-.3){visit.putInt("ThroughAt",age);HouseReadHallDoors.settle(p,b,visit);
            var l=p.serverLevel();var s=l.getBlockState(exit);if(s.getBlock() instanceof net.minecraft.world.level.block.DoorBlock)l.setBlock(exit,s.setValue(net.minecraft.world.level.block.DoorBlock.OPEN,false),Block.UPDATE_ALL);
            LiteraryVignettes.heard(p,HouseReadRegistry.SLAM.get(),exit.above(),1f,1f);heard(p,"hall_silent_slam",exit);}
        if(visit.contains("ThroughAt")){int since=age-visit.getInt("ThroughAt");
            if(since>=HANDS&&!visit.getBoolean("HandsKnocked")){visit.putBoolean("HandsKnocked",true);var side=b.offset(EXIT.south());
                LiteraryVignettes.heard(p,HouseReadRegistry.MANY_HANDS.get(),side,1f,1f);DoorSounds.cue(p,HANDS_LINE);heard(p,"hall_many_hands",side);}
            if(since>=OUT)HouseReadSites.leave(p,true);
            return;}
        // Standing still a while, the silent door knocks once from inside.
        double x=p.getX(),z=p.getZ();
        if(!visit.contains("StillX")||Math.abs(x-visit.getDouble("StillX"))>.5||Math.abs(z-visit.getDouble("StillZ"))>.5){visit.putDouble("StillX",x);visit.putDouble("StillZ",z);visit.putInt("StillSince",age);visit.remove("IdleKnocked");}
        else if(!visit.getBoolean("Unlatched")&&!visit.getBoolean("IdleKnocked")&&age-visit.getInt("StillSince")>=IDLE){visit.putBoolean("IdleKnocked",true);
            LiteraryVignettes.heard(p,DoorSounds.KNOCK_FAR.get(),exit,3f,.8f);DoorSounds.cue(p,"Far down the hall, someone knocks once.");heard(p,"hall_idle_knock",exit);}
        HouseReadHallDoors.tick(p,b,visit,age);
    }
    /**
     * 0.4.784: the collar tag's line. The name comes from the reader's other saves first ({@code mine}, read on their own computer),
     * then one of their own named pets in this world ({@code here}); with neither, the tag is scratched blank.
     */
    public static String tagLine(@Nullable String mine,String here){
        String name=mine!=null&&!mine.isBlank()?mine:here!=null&&!here.isBlank()?here:null;
        return name==null?"A collar tag. The name has been scratched off.":"A collar tag. It says: "+name+".";
    }
    /** One of the reader's own named, tamed animals, alive in any loaded level of this world, as plain text; "" for none. Hillary, the House's own dog, is not one. */
    public static String ownPet(ServerPlayer p){
        for(var level:p.server.getAllLevels())for(var e:level.getAllEntities())
            if(e instanceof net.minecraft.world.entity.OwnableEntity pet&&e.isAlive()&&e.hasCustomName()&&p.getUUID().equals(pet.getOwnerUUID())&&io.github.knaitoe.theoldesthouse.opening.Hillary.tagOf(e)==null){
                var name=PetNames.clean(e.getCustomName().getString());if(name!=null)return name;}
        return "";
    }
    private static boolean threshold(BlockState s){return s.is(HouseReadRegistry.FITTING.get())&&s.getValue(HouseReadPropBlock.PART)==Part.THRESHOLD;}
    /** A right-click on one of the hall's fittings. The hall writes nothing to what the House has read of the reader. */
    static void use(ServerPlayer p,BlockPos b,BlockPos at,Part part){
        // 0.4.784: the tag's line is put together on the reader's own computer, which may know a name from their other saves.
        if(part==Part.COLLAR_TAG){io.github.knaitoe.theoldesthouse.network.HousePackets.send(p,new io.github.knaitoe.theoldesthouse.network.HouseTagPayload(ownPet(p)));return;}
        String says=switch(part){case RUBBER_BALL->"A small rubber ball, scuffed.";case INVITATION->"The card says: You're not invited.";default->null;};
        if(says!=null)p.displayClientMessage(net.minecraft.network.chat.Component.literal(says),true);
    }
    /** Noted for tests and diagnostics: a sound this reader's hall made, and where. */
    static void heard(ServerPlayer p,String what,BlockPos at){DoorSounds.note(what,net.minecraft.core.GlobalPos.of(p.level().dimension(),at.immutable()),p.getUUID());}
}
