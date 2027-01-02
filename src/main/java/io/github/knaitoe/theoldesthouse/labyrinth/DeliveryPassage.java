package io.github.knaitoe.theoldesthouse.labyrinth;

import io.github.knaitoe.theoldesthouse.TheOldestHouse;
import io.github.knaitoe.theoldesthouse.house.Chunks;
import io.github.knaitoe.theoldesthouse.house.HouseSavedData;
import io.github.knaitoe.theoldesthouse.house.HouseholdFurnitureBlock;
import java.util.*;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.NbtUtils;
import net.minecraft.network.chat.Component;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.Display;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.DoubleBlockHalf;
import net.minecraft.world.phys.AABB;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.tick.ServerTickEvent;

/**
 * 0.4.801, the Delivery Passage (docs/design/specs/2026-12-07-new-halls-and-hazards-design.md, the owner: "A narrow service corridor
 * crowded with parcels on wheeled cages. Moving one cage opens the route but blocks a different doorway. Behind the last cage is a room
 * already furnished with the objects pictured on the boxes.").
 *
 * <p>The corridor is two cages wide (x -1 and 0) from the way in to z -26. A side passage opens west at z -10 to the west door, and one
 * east at z -18 to the east door. At the end, the sitting room, with the far door in its back wall. The cages stand in rows across the
 * corridor. Pushed out of its row, a cage goes on to stand in front of a side passage further along, or in it, and that door is shut off
 * until it is moved again. Any arrangement can be undone by pulling.
 *
 * <p>The cages are blocks, so every reader sees the same arrangement and anyone can move them. They go back where they started when
 * the hall is rebuilt, and once nobody has been in it for a minute.
 */
@EventBusSubscriber(modid=TheOldestHouse.MOD_ID)
public final class DeliveryPassage {
    private DeliveryPassage(){}
    public static final LabyrinthPlace PLACE=LabyrinthPlace.DELIVERY_PASSAGE;
    public static final String STATE="delivery_passage";
    public static final int WEST_X=-1,EAST_X=0,NEAR_Z=-1,FAR_Z=-26,WEST_Z=-10,EAST_Z=-18,PASSAGE_LEN=4,ROOM_NEAR=-27,ROOM_FAR=-35,AWAY=1200;
    /** Where a reader stands to be through each way out: in the west passage, in the east passage, in the room. */
    public static final Cell WEST_WAY=new Cell(-2-PASSAGE_LEN,WEST_Z),EAST_WAY=new Cell(2+PASSAGE_LEN,EAST_Z),ROOM_WAY=new Cell(-1,ROOM_NEAR-1);
    public static final Cell START=new Cell(0,0);
    /** DP-03: how long, in ticks, a moved cage is seen rolling from the cell it left, and the tag on what is seen. */
    public static final int ROLL=5,OVERLAP=4;public static final String LIVED_TAG="the_oldest_house.delivery_lived";public static final String ROLL_TAG="the_oldest_house.cage_roll";

    public record Cell(int x,int z){
        public Cell step(Direction d){return new Cell(x+d.getStepX(),z+d.getStepZ());}
        BlockPos at(BlockPos base,int y){return base.offset(x,y,z);}
    }
    public record Cage(Cell cell,DeliveryCageBlock.Picture picture){}
    /** Where the cages stand to begin with: four rows across the corridor, two of them with a cage behind. */
    public static final List<Cage> START_CAGES=List.of(
            new Cage(new Cell(-1,-5),DeliveryCageBlock.Picture.LAMP),new Cage(new Cell(0,-5),DeliveryCageBlock.Picture.KETTLE),
            new Cage(new Cell(-1,-13),DeliveryCageBlock.Picture.CLOCK),new Cage(new Cell(0,-13),DeliveryCageBlock.Picture.RUG),
            new Cage(new Cell(-1,-14),DeliveryCageBlock.Picture.ARMCHAIR),
            new Cage(new Cell(-1,-21),DeliveryCageBlock.Picture.STANDARD_LAMP),new Cage(new Cell(0,-21),DeliveryCageBlock.Picture.LAMP),
            new Cage(new Cell(0,-22),DeliveryCageBlock.Picture.CLOCK),
            new Cage(new Cell(-1,-25),DeliveryCageBlock.Picture.ARMCHAIR),new Cage(new Cell(0,-25),DeliveryCageBlock.Picture.KETTLE));

    /** Where a cage may stand: the corridor, the two side passages short of their doors, and the room's first row. */
    public static boolean track(Cell c){
        if((c.x()==WEST_X||c.x()==EAST_X)&&c.z()<=NEAR_Z&&c.z()>=ROOM_NEAR)return true;
        if(c.z()==WEST_Z&&c.x()<=-2&&c.x()>=-1-PASSAGE_LEN)return true;
        return c.z()==EAST_Z&&c.x()>=1&&c.x()<=1+PASSAGE_LEN;
    }
    /** Where a reader may walk: the cages' track, the way in, the cells by the side doors, and the room. */
    public static boolean floor(Cell c){
        if(track(c)||c.equals(START)||c.equals(WEST_WAY)||c.equals(EAST_WAY))return true;
        return c.z()<=ROOM_NEAR&&c.z()>=ROOM_FAR&&c.x()>=-4&&c.x()<=4&&!furniture(c);
    }
    /** The cells of the room taken by its furniture, which a reader goes round. */
    static boolean furniture(Cell c){return FURNITURE.containsKey(c);}
    private static final Map<Cell,BlockState> FURNITURE=new HashMap<>();
    private static Map<Cell,BlockState> furniture(){
        if(FURNITURE.isEmpty()){
            FURNITURE.put(new Cell(-3,-31),HouseholdFurnitureBlock.state(HouseholdFurnitureBlock.Kind.FLORAL_ARMCHAIR,Direction.EAST));
            // Side tables whose tops are the top of their block, so the lamp and the kettle stand on them (the owner, 8 December:
            // "the items in the pushing boxes hallway are floating above their tables").
            FURNITURE.put(new Cell(-4,-33),HouseReadRegistry.FITTING.get().defaultBlockState().setValue(HouseReadPropBlock.PART,HouseReadPropBlock.Part.SIDE_TABLE).setValue(net.minecraft.world.level.block.HorizontalDirectionalBlock.FACING,Direction.EAST));
            FURNITURE.put(new Cell(3,-33),FeetUpBlock.of(FeetUpBlock.Kind.FLOOR_LAMP,Direction.WEST));
            FURNITURE.put(new Cell(3,-29),HouseReadRegistry.FITTING.get().defaultBlockState().setValue(HouseReadPropBlock.PART,HouseReadPropBlock.Part.SIDE_TABLE).setValue(net.minecraft.world.level.block.HorizontalDirectionalBlock.FACING,Direction.WEST));
        }
        return FURNITURE;
    }

    // ---- the cages in the world ----

    public static void build(ServerLevel l,BlockPos b){
        var plywood=HallRegistry.surface("floor_worn").defaultBlockState();var block=HallRegistry.surface("plaster").defaultBlockState();
        var ceiling=HallRegistry.surface("ceiling").defaultBlockState();
        var r=PLACE.room();HallwayVariants.box(l,b,r.minX(),r.minY(),r.minZ(),r.maxX(),r.maxY(),0,block);
        // The corridor, three high, the side passages and the room.
        HallwayVariants.box(l,b,WEST_X,0,FAR_Z,EAST_X,2,NEAR_Z,HallwayVariants.air());
        HallwayVariants.box(l,b,WEST_X,-1,ROOM_NEAR,EAST_X,-1,NEAR_Z,plywood);HallwayVariants.box(l,b,WEST_X,3,FAR_Z,EAST_X,3,NEAR_Z,ceiling);
        HallwayVariants.box(l,b,-2-PASSAGE_LEN,0,WEST_Z,-2,2,WEST_Z,HallwayVariants.air());HallwayVariants.box(l,b,-2-PASSAGE_LEN,-1,WEST_Z,-2,-1,WEST_Z,plywood);
        HallwayVariants.box(l,b,1,0,EAST_Z,2+PASSAGE_LEN,2,EAST_Z,HallwayVariants.air());HallwayVariants.box(l,b,1,-1,EAST_Z,2+PASSAGE_LEN,-1,EAST_Z,plywood);
        HallwayVariants.box(l,b,-4,0,ROOM_FAR,4,2,ROOM_NEAR,HallwayVariants.air());
        HallwayVariants.box(l,b,-4,-1,ROOM_FAR,4,-1,ROOM_NEAR,HallRegistry.surface("floor").defaultBlockState());
        HallwayVariants.box(l,b,-4,3,ROOM_FAR,4,3,ROOM_NEAR,ceiling);
        HallwayVariants.trim(l,b,PLACE,false,at->false);
        // A strip of lights down the corridor, and the room's own lamp. (0.4.841: under the ceiling, not in it; a box rolls along beneath them.)
        for(int z=-3;z>=FAR_Z;z-=6)HallwayVariants.set(l,b,0,2,z,TrialBlock.of(TrialBlock.Kind.STILL_LAMP,1));
        // The room: laid out with what the boxes say, as if somebody lives here.
        // One rug, each block its own share of it (the owner: "the rug is fucked up": it was sixteen little rugs).
        for(int x=-2;x<=1;x++)for(int z=-30;z>=-33;z--)HallwayVariants.set(l,b,x,0,z,DeliveryRugBlock.cell(x+2,-30-z));
        for(var e:furniture().entrySet())HallwayVariants.set(l,b,e.getKey().x(),0,e.getKey().z(),e.getValue());
        HallwayVariants.set(l,b,-4,1,-33,VacantBlock.of(VacantBlock.Kind.LAMP,Direction.EAST));
        // The standard lamp's shade on its stem: it stood as a stem alone ("i assume that podium is not intended to be empty?").
        HallwayVariants.set(l,b,3,1,-33,FeetUpBlock.of(FeetUpBlock.Kind.FLOOR_LAMP,Direction.WEST,1));
        HallwayVariants.set(l,b,3,1,-29,PlaceForYouBlock.of(PlaceForYouBlock.Kind.KETTLE,Direction.WEST));
        HallwayVariants.set(l,b,-2,1,ROOM_FAR,HouseReadRegistry.FITTING.get().defaultBlockState().setValue(HouseReadPropBlock.PART,HouseReadPropBlock.Part.WALL_CLOCK)
                .setValue(net.minecraft.world.level.block.HorizontalDirectionalBlock.FACING,Direction.SOUTH));
        lived(l,b);
        reset(l,b);
    }
    /**
     * DP-04: the room is already lived in. A book left face down on the armchair's seat and a throw over its back, in the light of the
     * lamp beside it. They are seen, not stood on or picked up, so the room's floor and the route through it are as they were; made
     * again when the hall is rebuilt, never doubled.
     */
    static void lived(ServerLevel l,BlockPos b){
        var chair=b.offset(-3,0,-31);
        for(var e:l.getEntities((Entity)null,new AABB(chair).inflate(2),e->e.getTags().contains(LIVED_TAG)))e.discard();
        var book=new CompoundTag();book.putString("id","minecraft:item_display");
        var item=new CompoundTag();item.putString("id","minecraft:book");item.putInt("count",1);book.put("item",item);
        book.put("transformation",SubmergedDoorway.encode(new com.mojang.math.Transformation(new org.joml.Vector3f(),
            new org.joml.Quaternionf().rotateY(.5F).rotateX((float)(Math.PI/2)),new org.joml.Vector3f(.42F,.42F,.42F),new org.joml.Quaternionf())));
        spawn(l,book,chair.getX()+.55,chair.getY()+.52,chair.getZ()+.45);
        var thrown=new CompoundTag();thrown.putString("id","minecraft:block_display");
        thrown.put("block_state",net.minecraft.nbt.NbtUtils.writeBlockState(Blocks.BROWN_CARPET.defaultBlockState()));
        // Over the back, which is to the west: folded down behind it, a little off square.
        thrown.put("transformation",SubmergedDoorway.encode(new com.mojang.math.Transformation(new org.joml.Vector3f(-.04F,0,-.4F),
            new org.joml.Quaternionf().rotateZ((float)(Math.PI/2-.12)),new org.joml.Vector3f(.55F,1F,.8F),new org.joml.Quaternionf())));
        spawn(l,thrown,chair.getX()+.2,chair.getY()+.45,chair.getZ()+.5);
    }
    private static void spawn(ServerLevel l,CompoundTag tag,double x,double y,double z){
        var e=EntityType.loadEntityRecursive(tag,l,c->{c.moveTo(x,y,z,0,0);return c;});
        if(e!=null){e.addTag(LIVED_TAG);l.addFreshEntity(e);}
    }
    /**
     * Whether the cages can be put back now: each starting place holds its own cage already, or is empty, with nothing in it: no
     * pet, no cart or boat, nothing dropped. Nothing left in the hall is shut in or written over by the reset; it waits and tries again.
     */
    public static boolean canReset(ServerLevel l,BlockPos b){
        for(var cage:START_CAGES){var c=cage.cell();
            if(DeliveryCageBlock.is(l.getBlockState(c.at(b,0))))continue;
            for(int y=0;y<=1;y++)if(!NavigationAids.isClear(l.getBlockState(c.at(b,y))))return false;
            var at=c.at(b,0);if(!l.getEntities((net.minecraft.world.entity.Entity)null,new AABB(at.getX(),at.getY(),at.getZ(),at.getX()+1,at.getY()+2,at.getZ()+1),e->!e.isSpectator()&&!e.getTags().contains(ROLL_TAG)).isEmpty())return false;}
        return true;
    }
    /** The cages back where they started, and none anywhere else on their track. */
    public static void reset(ServerLevel l,BlockPos b){
        for(var it=ROLLS.values().iterator();it.hasNext();){var r=it.next();if(r.level()==l){r.seen().forEach(Entity::discard);it.remove();}}
        for(var e:l.getEntities((Entity)null,new AABB(b).inflate(48),e->e.getTags().contains(ROLL_TAG)))e.discard();
        var left=cages(l,b);left.removeAll(startCells());
        for(var c:trackCells())for(int y=0;y<=1;y++)if(DeliveryCageBlock.is(l.getBlockState(c.at(b,y))))HallwayVariants.set(l,b,c.x(),y,c.z(),HallwayVariants.air());
        for(var cage:START_CAGES)place(l,b,cage.cell(),cage.picture());
        for(var c:left)for(int y=0;y<=1;y++)NavigationAids.wipe(l,c.at(b,y));
    }
    static List<Cell> trackCells(){
        var out=new ArrayList<Cell>();
        for(int z=NEAR_Z;z>=ROOM_NEAR;z--)for(int x=WEST_X;x<=EAST_X;x++)out.add(new Cell(x,z));
        for(int x=-2;x>=-1-PASSAGE_LEN;x--)out.add(new Cell(x,WEST_Z));
        for(int x=1;x<=1+PASSAGE_LEN;x++)out.add(new Cell(x,EAST_Z));
        return out;
    }
    private static void place(ServerLevel l,BlockPos b,Cell c,DeliveryCageBlock.Picture picture){place(l,b,c,picture,false);}
    /** Set down in a cell; a cage that is about to be seen rolling there is set down undrawn, in one change, so it never shows early. */
    private static void place(ServerLevel l,BlockPos b,Cell c,DeliveryCageBlock.Picture picture,boolean rolling){
        HallwayVariants.set(l,b,c.x(),0,c.z(),DeliveryCageBlock.of(picture,DoubleBlockHalf.LOWER).setValue(DeliveryCageBlock.ROLLING,rolling));
        HallwayVariants.set(l,b,c.x(),1,c.z(),DeliveryCageBlock.of(picture,DoubleBlockHalf.UPPER).setValue(DeliveryCageBlock.ROLLING,rolling));
    }
    /** The cages as they stand now, each by the cell its lower half is in. */
    public static Set<Cell> cages(ServerLevel l,BlockPos b){
        var out=new HashSet<Cell>();
        for(var c:trackCells()){var s=l.getBlockState(c.at(b,0));if(DeliveryCageBlock.is(s)&&s.getValue(DeliveryCageBlock.HALF)==DoubleBlockHalf.LOWER)out.add(c);}
        return out;
    }

    /** A right-click on a cage: pushed away from the reader, or pulled towards them if they crouch. */
    public static void handle(ServerLevel l,BlockPos at,ServerPlayer p){
        var origin=HouseSavedData.get(l.getServer()).houseOrigin();if(origin==null)return;
        var b=LabyrinthPlaces.base(origin,PLACE);if(b==null)return;
        var s=l.getBlockState(at);if(!DeliveryCageBlock.is(s))return;
        var lower=s.getValue(DeliveryCageBlock.HALF)==DoubleBlockHalf.UPPER?at.below():at;
        var cell=new Cell(lower.getX()-b.getX(),lower.getZ()-b.getZ());if(!track(cell))return;
        double dx=p.getX()-(lower.getX()+.5),dz=p.getZ()-(lower.getZ()+.5);
        var toward=Math.abs(dx)>=Math.abs(dz)?(dx>0?Direction.EAST:Direction.WEST):(dz>0?Direction.SOUTH:Direction.NORTH);
        boolean pull=p.isShiftKeyDown();var dir=pull?toward:toward.getOpposite();
        var target=cell.step(dir);
        if(!free(l,b,target)){p.displayClientMessage(Component.literal(pull&&occupied(l,b,target)?"Step back to pull it.":"It won't go."),true);
            l.playSound(null,lower,SoundEvents.CHAIN_HIT,SoundSource.BLOCKS,.6F,.6F);return;}
        var picture=s.getValue(DeliveryCageBlock.PICTURE);
        // Pushed again before it has arrived: the roll in hand ends here, and the next one starts from this cell.
        var rolling=ROLLS.remove(lower);if(rolling!=null)rolling.seen().forEach(Entity::discard);
        for(int y=0;y<=1;y++)HallwayVariants.set(l,b,cell.x(),y,cell.z(),HallwayVariants.air());
        place(l,b,target,picture,true);
        // 0.4.854: what had been drawn on it goes with it. An arrow left in the air there lay between every hand but one and the cage.
        for(int y=0;y<=1;y++)NavigationAids.wipe(l,cell.at(b,y));
        startRoll(l,lower,target.at(b,0),picture);
        l.playSound(null,target.at(b,0),SoundEvents.CHAIN_PLACE,SoundSource.BLOCKS,.8F,.55F+l.random.nextFloat()*.1F);
        l.playSound(null,target.at(b,0),SoundEvents.MINECART_RIDING,SoundSource.BLOCKS,.25F,1.4F);
    }
    /** Whether a cage can roll into a cell: on its track, nothing in it, and nobody standing there. */
    static boolean free(ServerLevel l,BlockPos b,Cell c){
        if(!track(c))return false;
        for(int y=0;y<=1;y++)if(!NavigationAids.isClear(l.getBlockState(c.at(b,y))))return false;
        return !occupied(l,b,c);
    }
    private static boolean occupied(ServerLevel l,BlockPos b,Cell c){
        var at=c.at(b,0);var box=new AABB(at.getX(),at.getY(),at.getZ(),at.getX()+1,at.getY()+2,at.getZ()+1);
        return !l.getEntities((Entity)null,box,e->!e.isSpectator()&&!e.getTags().contains(ROLL_TAG)&&(e instanceof LivingEntity||e instanceof net.minecraft.world.entity.vehicle.Boat||e instanceof net.minecraft.world.entity.vehicle.AbstractMinecart)).isEmpty();
    }

    /** A cage seen rolling: what is seen, where it is going, and how long it has been going. */
    private record Roll(ServerLevel level,BlockPos to,List<Display.BlockDisplay> seen,int[] age){}
    private static final Map<BlockPos,Roll> ROLLS=new HashMap<>();
    /**
     * DP-03: the cage already stands in its new cell, collision and all, so every reader walks into it in the same place; it is not
     * drawn there yet. What is drawn is the same cage, top and bottom, in the cell it left, which slides over into the new one.
     */
    private static void startRoll(ServerLevel l,BlockPos from,BlockPos to,DeliveryCageBlock.Picture picture){
        for(int y=0;y<=1;y++){var at=to.above(y);var st=l.getBlockState(at);if(DeliveryCageBlock.is(st))l.setBlock(at,st.setValue(DeliveryCageBlock.ROLLING,true),2);}
        var seen=new ArrayList<Display.BlockDisplay>();
        for(int y=0;y<=1;y++){var tag=new CompoundTag();tag.putString("id","minecraft:block_display");
            tag.put("block_state",NbtUtils.writeBlockState(DeliveryCageBlock.of(picture,y==0?DoubleBlockHalf.LOWER:DoubleBlockHalf.UPPER)));
            tag.putInt("teleport_duration",ROLL);var at=from.above(y);
            var e=EntityType.loadEntityRecursive(tag,l,c->{c.moveTo(at.getX(),at.getY(),at.getZ(),0,0);return c;});
            if(e instanceof Display.BlockDisplay d){d.addTag(ROLL_TAG);if(l.addFreshEntity(d))seen.add(d);}}
        ROLLS.put(to.immutable(),new Roll(l,to.immutable(),seen,new int[]{0}));
    }
    /** Every tick: what is seen of each rolling cage slides over, the wheels rattle, and once it is there the cage is drawn again. */
    public static void roll(MinecraftServer server){
        for(var it=ROLLS.values().iterator();it.hasNext();){var r=it.next();var l=r.level();
            // 0.4.826: left rolling by a world since closed, whose blocks nobody answers for any more. That hall draws its own cage again.
            if(l.getServer()!=server){it.remove();continue;}
            int age=++r.age()[0];
            if(age==1)for(int y=0;y<r.seen().size();y++){var at=r.to().above(y);r.seen().get(y).moveTo(at.getX(),at.getY(),at.getZ());}
            if(age<=ROLL&&age%2==1)l.playSound(null,r.to(),SoundEvents.CHAIN_STEP,SoundSource.BLOCKS,.35F,.7F+.05F*age);
            // There: the cage is drawn again first, and what slid over is taken away only once the client has surely drawn it,
            // so neither the cage nor its copy is ever missing for a frame (the owner: "the boxes also flicker when interacted with").
            if(age==ROLL+1)shown(l,r);
            if(age<ROLL+1+OVERLAP)continue;
            r.seen().forEach(Entity::discard);it.remove();
        }
    }
    private static void shown(ServerLevel l,Roll r){
        for(int y=0;y<=1;y++){var at=r.to().above(y);var st=l.getBlockState(at);if(DeliveryCageBlock.is(st)&&st.getValue(DeliveryCageBlock.ROLLING))l.setBlock(at,st.setValue(DeliveryCageBlock.ROLLING,false),2);}
    }
    /** A cage left undrawn with nothing rolling to it (the server stopped mid-roll) is drawn again; and stray rolls are cleared. */
    static void settle(ServerLevel l,BlockPos b){
        var active=new HashSet<Entity>();for(var r:ROLLS.values())if(r.level()==l)active.addAll(r.seen());
        for(var e:l.getEntities((Entity)null,new AABB(b).inflate(48),e->e.getTags().contains(ROLL_TAG)))if(!active.contains(e))e.discard();
        for(var c:trackCells())for(int y=0;y<=1;y++){var at=c.at(b,y);var st=l.getBlockState(at);
            if(DeliveryCageBlock.is(st)&&st.getValue(DeliveryCageBlock.ROLLING)&&!ROLLS.containsKey(c.at(b,0)))l.setBlock(at,st.setValue(DeliveryCageBlock.ROLLING,false),2);}
    }

    // ---- nobody here for a minute ----

    @SubscribeEvent public static void tick(ServerTickEvent.Post e){tick(e.getServer());}
    public static void tick(MinecraftServer server){
        if(!ROLLS.isEmpty())roll(server);
        if(server.getTickCount()%20==0)idle(server);
    }
    /** Every second: counts how long the hall has stood empty, and puts the cages back after {@link #AWAY} ticks of it. */
    public static void idle(MinecraftServer server){
        var origin=HouseSavedData.get(server).houseOrigin();if(origin==null)return;
        var data=LabyrinthData.get(server);if(!LabyrinthBuilder.isPlaceReady(data,PLACE))return;
        var b=LabyrinthPlaces.base(origin,PLACE);var l=server.getLevel(NovelRooms.dimension(PLACE));if(b==null||l==null)return;
        var room=PLACE.room();var box=new AABB(b.getX()+room.minX(),b.getY()+room.minY(),b.getZ()+room.minZ(),b.getX()+room.maxX()+1,b.getY()+room.maxY()+1,b.getZ()+room.maxZ()+2);
        if(!Chunks.all(l,box))return; // the whole of it: the cages stand three chunks in from the door
        settle(l,b);
        // The clock on the wall is going: a tick each second, quiet, heard only in the room.
        var clock=b.offset(-2,1,ROOM_FAR);
        for(var p:server.getPlayerList().getPlayers())if(p.level()==l&&!p.isSpectator()&&p.getZ()-b.getZ()<=ROOM_NEAR+.5&&p.getZ()-b.getZ()>=ROOM_FAR-.5&&Math.abs(p.getX()-b.getX())<=5)
            p.connection.send(new net.minecraft.network.protocol.game.ClientboundSoundPacket(net.minecraft.core.Holder.direct(SoundEvents.WOODEN_BUTTON_CLICK_OFF),SoundSource.BLOCKS,clock.getX()+.5,clock.getY()+.5,clock.getZ()+.5,.12F,1.9F,l.random.nextLong()));
        var t=data.stateEntry(STATE,Long.toString(b.asLong()));
        boolean someone=server.getPlayerList().getPlayers().stream().anyMatch(p->p.level()==l&&!p.isSpectator()&&box.contains(p.position()));
        int away=someone?0:t.getInt("Away")+20;
        if(away>=AWAY&&!cages(l,b).equals(startCells())&&canReset(l,b)){reset(l,b);away=0;}
        if(away!=t.getInt("Away")){t.putInt("Away",away);data.setStateEntry(STATE,Long.toString(b.asLong()),t);}
    }
    static Set<Cell> startCells(){var out=new HashSet<Cell>();for(var c:START_CAGES)out.add(c.cell());return out;}

    // ---- what can be reached ----

    /** The cells a reader can walk to from {@code from} with the cages where they are. */
    public static Set<Cell> reach(Set<Cell> cages,Cell from){
        var seen=new HashSet<Cell>();if(!floor(from)||cages.contains(from))return seen;var todo=new ArrayDeque<Cell>();seen.add(from);todo.add(from);
        while(!todo.isEmpty()){var c=todo.poll();for(var d:Direction.Plane.HORIZONTAL){var n=c.step(d);if(floor(n)&&!cages.contains(n)&&seen.add(n))todo.add(n);}}
        return seen;
    }
    /**
     * Whether a reader coming in can, by pushing and pulling, stand at {@code goal}. A push needs the reader beside the cage on the far
     * side from where it goes; a pull needs them two cells off in the way it comes, with the cell between empty.
     */
    public static boolean solvable(Set<Cell> start,Cell goal,int limit){return solvable(start,START,goal,limit);}
    /** Whether one reader at {@code from} can get to {@code goal} in at most {@code moves} pushes and pulls of their own: a short way out. */
    public static boolean within(Set<Cell> cages,Cell from,Cell goal,int moves){
        var reach=reach(cages,from);if(reach.contains(goal))return true;if(moves<=0)return false;
        for(var c:cages)for(var d:Direction.Plane.HORIZONTAL){
            var to=c.step(d);if(!track(to)||cages.contains(to))continue;
            var next=new HashSet<>(cages);next.remove(c);next.add(to);
            for(var stand:List.of(c.step(d.getOpposite()),to.step(d)))if(reach.contains(stand)&&within(next,stand,goal,moves-1))return true;
        }
        return false;
    }
    /** The same, for one reader standing at {@code from}: whether by their own pushing and pulling they can stand at {@code goal}. */
    public static boolean solvable(Set<Cell> start,Cell from,Cell goal,int limit){
        record State(Set<Cell> cages,Cell region){}
        var order=Comparator.comparingInt(Cell::x).thenComparingInt(Cell::z);
        var seen=new HashSet<State>();var todo=new ArrayDeque<State>();
        var first=reach(start,from);if(first.isEmpty())return false;
        var initial=new State(Set.copyOf(start),first.stream().min(order).orElseThrow());
        seen.add(initial);todo.add(initial);
        while(!todo.isEmpty()){
            var state=todo.poll();var region=reach(state.cages(),state.region());if(region.contains(goal))return true;
            for(var c:state.cages())for(var d:Direction.Plane.HORIZONTAL){
                var to=c.step(d);if(!track(to)||state.cages().contains(to))continue;
                var next=new HashSet<>(state.cages());next.remove(c);next.add(to);
                // Push and pull can start in different regions after a cage divides a passage.
                for(var stand:List.of(c.step(d.getOpposite()),to.step(d))){
                    if(!region.contains(stand))continue;
                    var component=reach(next,stand);if(component.isEmpty())continue;
                    var n=new State(Set.copyOf(next),component.stream().min(order).orElseThrow());
                    if(seen.size()>=limit&&!seen.contains(n))continue;
                    if(seen.add(n))todo.add(n);
                }
            }
        }
        return false;
    }
}
