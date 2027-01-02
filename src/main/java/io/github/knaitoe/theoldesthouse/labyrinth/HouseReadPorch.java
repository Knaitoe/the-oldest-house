package io.github.knaitoe.theoldesthouse.labyrinth;

import java.util.List;
import javax.annotation.Nullable;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.LongTag;
import net.minecraft.nbt.Tag;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.animal.Wolf;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.DoorBlock;
import net.minecraft.world.level.block.LightBlock;
import net.minecraft.world.phys.Vec3;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.player.AttackEntityEvent;
import net.neoforged.neoforge.event.entity.player.PlayerInteractEvent;

/**
 * 0.4.764, the porch read two ways (docs/PORCH_EVENING_PROPOSAL.md; the owner, November 25: "Something should immediately attract
 * the reader and beckon them inside - a silhouette through the window - it should seem simultaneously comforting and dangerous.
 * Outside, there should similarly be things both distracting and potentially warding them away from the danger. The dialogue, cues,
 * and interactions have to be deliberate and intentional and allow players their own interpretation of danger or safety.").
 * <p>
 * Every cue here is one thing that can be taken as safe or as a threat, and nothing says which. The one who cooked is only ever a
 * shape: at the counter behind the kitchen window, in the doorway against the light, on the top step. Their ten lines are said once
 * each, flat, on the action bar. The yard's things pull the other way: a swing, a dropped bicycle, the den under the porch, a dog that
 * knows the whistle, a small shape at the window upstairs, a neighbor at the fence. The truck at ninety seconds and the doorway after
 * it press a reader who has decided nothing. HOME is still read only from the answer (in, under, down the road); what the reader did
 * with the room's doubles is kept beside it and recited without comment.
 * <p>
 * Everything here belongs to one reader: the actors are owner-bound, the dog is in their own yard, the sounds are theirs alone.
 * <p>
 * 0.4.769 (the owner: "the armchair figure should be the solo parent ... you could have the figure outside - still a silhouette -
 * could be a fellow child, relationship ambiguous to the player"): one parent, drawn as a person, who cooked and who sits in the
 * front-room chair by the window; next door, a child, still only a shape; and the truck is theirs, not this house's. 0.4.786 (the
 * owner: "the sitting person in the kitchen/porch vignette was supposed to be a silhouette, carrying something that might be a weapon
 * or something more mundane"): the parent is a shape again, with a long thin thing in their hand (LiteraryRenderers.CastModel.porch).
 */
@EventBusSubscriber(modid=io.github.knaitoe.theoldesthouse.TheOldestHouse.MOD_ID)
public final class HouseReadPorch {
    private HouseReadPorch(){}
    /** On the silhouette's role: the parent (the one who cooked, in the front-room chair; drawn as a person from 0.4.769 to 0.4.786), the small
     *  shape upstairs, and the child next door. SITTER was the second shape in the chair until 0.4.769, and the shape behind the waiting room's glass
     *  until 0.4.786; nobody wears it now. */
    public static final int COOK=7,SMALL=8,SITTER=9,NEIGHBOR=10;
    public static boolean cast(int phase){return phase>=COOK&&phase<=NEIGHBOR;}
    /** The cook's poses: standing and swaying, chopping, a hand to the glass, carrying, stock still, sat on the step, an arm raised, at
     *  the door with one hand low and the other out of the light. Never five, which is the shared crawl. */
    public static final int IDLE=0,CHOP=1,GLASS=2,CARRY=3,STILL=4,SIT=6,RAISED=7,DOORWAY=8;
    /** Ninety seconds in, the truck; thirty seconds after it, the doorway; fifteen there, then the step; thirty on the step. */
    public static final int TRUCK=1800,DOORWAY_AFTER=600,ON_STEP=300,STEP_WAIT=600;
    /** The ten lines, each said once (docs/PORCH_EVENING_PROPOSAL.md, "What is said"). The first is the owner's (HouseReadTexts.SUPPER). */
    public static final String SEE_YOU="I can see you out there.",SWING="Five minutes. I mean it.",ROAD="Don't make me come out there.",
        AGAIN="I'm not calling again.",HOME="Look who's home.",THERE="There you are.",BITE="Well, come on. I won't bite.",SHUT="Shut it behind you. Lock it.",
        OVEN="Your plate's in the oven.",NEXT_DOOR="You go on in now. You know how they get.";
    public static final List<String> LINES=List.of(SEE_YOU,SWING,ROAD,AGAIN,HOME,THERE,BITE,SHUT,OVEN,NEXT_DOOR);
    /** The letter in the mailbox. */
    public static final String LETTER="A letter addressed to the house, not opened. The postmark is from a long way off.";
    // Where things are, from the yard's base.
    static final Vec3 COUNTER=new Vec3(-1.5,3,-9.75),TABLE_SIDE=new Vec3(-1.6,3,-15.4),SHOULDER=new Vec3(1.4,3,-15.4),
        INSIDE_DOOR=new Vec3(.5,3,-9.0),PORCH=new Vec3(.5,3,-5.5),STEP_SEAT=new Vec3(-.1,3,-2.5),SMALL_AT=new Vec3(.5,8,-9.4),
        DOG_START=new Vec3(-4.5,0,1.5),DOG_DEN=new Vec3(-2.5,.12,-5.5);
    /** 0.4.769: the den under the porch, an old blanket the dog lies on, and its water bowl beside it (they were two bath mats on the
     *  dirt); the dog's ball on the grass; the supper on the table, where the plate kept warm was. */
    public static final BlockPos DEN_AT=new BlockPos(-3,0,-6),BOWL_AT=new BlockPos(-2,0,-6),BALL_AT=new BlockPos(-4,0,4),SUPPER_AT=new BlockPos(0,4,-17);
    /** 0.4.769: the parent's chair by the front window, and where they stand at that window with a hand on the glass. */
    static final Vec3 CHAIR=new Vec3(3.5,3,-9.5),GLASS_SIDE=new Vec3(3.5,3,-8.72);
    /** 0.4.769: the child next door, sat on the edge of their porch toward the fence; their front door, and inside it. */
    static final Vec3 NEIGHBOR_AT=new Vec3(-17.35,1,-17.5),NEIGHBOR_DOOR=new Vec3(-18.5,1,-20.2),NEIGHBOR_IN=new Vec3(-19.5,1,-24.5);
    public static final BlockPos NEXT_DOOR_FRONT=new BlockPos(-19,1,-21),NEXT_DOOR_BACK=new BlockPos(-20,1,-27);
    public static final BlockPos STOVE_AT=new BlockPos(3,3,-23),ARMCHAIR_AT=new BlockPos(3,3,-10),UPSTAIRS=new BlockPos(0,8,-8),BIKE_AT=new BlockPos(12,0,-12);
    static final String DOG_TAG="house_read_porch_dog";
    /** 0.4.766: the strap on its nail beside the screen door, the small shoes on the top step, and where the milk is set down. */
    public static final BlockPos STRAP_AT=new BlockPos(-1,4,-7),SHOES_AT=new BlockPos(1,3,-2),MILK_AT=new BlockPos(1,4,-17);
    /** How long after coming in, if the reader has not sat down, the one who cooked brings the milk anyway. */
    public static final int MILK_UNSAT=200;
    /** Where the fireflies gather thickest: the trees round the yard and the gravel road out. */
    static final int[][] FIREFLY_SPOTS={{-19,-35},{19,-33},{18,-13},{-19,8},{19,8},{7,-43},{13,-30},{13,-40},{13,0}};
    static final net.minecraft.core.particles.DustParticleOptions FIREFLY=new net.minecraft.core.particles.DustParticleOptions(new org.joml.Vector3f(.85F,1F,.4F),.55F),
        MOTH=new net.minecraft.core.particles.DustParticleOptions(new org.joml.Vector3f(.62F,.57F,.5F),.4F);
    /** Glide speed indoors, a block every twelve ticks or so. */
    static final double PACE=.085;

    /** The yard's added things: the counter at the kitchen window, the stove, the front-room chair, the window upstairs and a light
     *  behind it, the den under the porch, the bicycle, the neighbor's porch and the fence between. */
    public static void build(net.minecraft.server.level.ServerLevel l,BlockPos b){
        HouseReadRooms.fitting(l,b,-3,3,-9,HouseReadPropBlock.Part.TABLE_END,Direction.EAST);HouseReadRooms.fitting(l,b,-2,3,-9,HouseReadPropBlock.Part.TABLE_END,Direction.WEST);
        put(l,b,STOVE_AT,io.github.knaitoe.theoldesthouse.house.TractHouseBlock.of(io.github.knaitoe.theoldesthouse.house.TractHouseBlock.Kind.STOVE,Direction.SOUTH));
        HouseReadRooms.fitting(l,b,ARMCHAIR_AT.getX(),ARMCHAIR_AT.getY(),ARMCHAIR_AT.getZ(),HouseReadPropBlock.Part.ARMCHAIR,Direction.SOUTH);
        // 0.4.766: a strap on a nail beside the door, and small shoes on the top step with their toes to the wall.
        HouseReadRooms.fitting(l,b,STRAP_AT.getX(),STRAP_AT.getY(),STRAP_AT.getZ(),HouseReadPropBlock.Part.STRAP,Direction.SOUTH);
        HouseReadRooms.fitting(l,b,SHOES_AT.getX(),SHOES_AT.getY(),SHOES_AT.getZ(),HouseReadPropBlock.Part.SHOES,Direction.SOUTH);
        for(int y=0;y<2;y++)put(l,b,UPSTAIRS.above(y),HouseReadRegistry.WINDOW.get().defaultBlockState());
        put(l,b,new BlockPos(0,8,-11),Blocks.LIGHT.defaultBlockState().setValue(LightBlock.LEVEL,9));
        // The den: an old blanket folded into a bed on the dirt, the dog's bowl beside it, and its ball out on the grass.
        HouseReadRooms.fitting(l,b,DEN_AT.getX(),DEN_AT.getY(),DEN_AT.getZ(),HouseReadPropBlock.Part.DEN,Direction.SOUTH);
        HouseReadRooms.fitting(l,b,BOWL_AT.getX(),BOWL_AT.getY(),BOWL_AT.getZ(),HouseReadPropBlock.Part.BOWL,Direction.SOUTH);
        HouseReadRooms.fitting(l,b,BALL_AT.getX(),BALL_AT.getY(),BALL_AT.getZ(),HouseReadPropBlock.Part.BALL,Direction.SOUTH);
        put(l,b,BIKE_AT,BorrascaShopBlock.of(BorrascaShopBlock.Kind.BIKE,Direction.EAST,1));
        // Next door: a porch floor, posts, a roof, a light by their door, and a fence between.
        for(int x=-21;x<=-17;x++)for(int z=-20;z<=-15;z++){put(l,b,new BlockPos(x,0,z),HouseReadRegistry.PORCH_BOARDS.get().defaultBlockState());for(int y=1;y<=3;y++)put(l,b,new BlockPos(x,y,z),Blocks.AIR.defaultBlockState());}
        // 0.4.769: and a house behind it, where there was only a wall: clapboard under a gabled shingle roof, a window beside the shut
        // front door and one on the side toward the yard, a back door, and a lamp lit inside.
        for(int x=-23;x<=-17;x++)for(int z=-27;z<=-21;z++){put(l,b,new BlockPos(x,0,z),HouseReadRegistry.PORCH_BOARDS.get().defaultBlockState());for(int y=1;y<=4;y++)put(l,b,new BlockPos(x,y,z),next(x,z));}
        for(int k=0;k<4;k++){int y=5+k;
            for(int z=-28;z<=-20;z++){put(l,b,new BlockPos(-24+k,y,z),HouseReadRegistry.SHINGLE_STAIRS.get().defaultBlockState().setValue(net.minecraft.world.level.block.StairBlock.FACING,Direction.EAST));put(l,b,new BlockPos(-16-k,y,z),HouseReadRegistry.SHINGLE_STAIRS.get().defaultBlockState().setValue(net.minecraft.world.level.block.StairBlock.FACING,Direction.WEST));}
            for(int x=-23+k;x<=-17-k;x++)for(int z:new int[]{-27,-21})put(l,b,new BlockPos(x,y,z),HouseReadRegistry.CLAPBOARD.get().defaultBlockState());}
        for(int z=-28;z<=-20;z++){put(l,b,new BlockPos(-20,8,z),HouseReadRegistry.SHINGLES.get().defaultBlockState());put(l,b,new BlockPos(-20,9,z),HouseReadRegistry.SHINGLE_SLAB.get().defaultBlockState());}
        for(var w:new BlockPos[]{new BlockPos(-22,2,-21),new BlockPos(-21,2,-21),new BlockPos(-17,2,-24),new BlockPos(-17,2,-25)})for(int y=0;y<2;y++)put(l,b,w.above(y),HouseReadRegistry.WINDOW.get().defaultBlockState());
        HouseReadRooms.door(l,b,NEXT_DOOR_FRONT,HouseReadRegistry.PANEL_DOOR.get(),Direction.SOUTH);HouseReadRooms.door(l,b,NEXT_DOOR_BACK,HouseReadRegistry.PANEL_DOOR.get(),Direction.NORTH);
        put(l,b,new BlockPos(-20,3,-24),Blocks.LIGHT.defaultBlockState().setValue(LightBlock.LEVEL,10));
        // 0.4.842: a lamp on a table, where the light is seen to come from.
        HouseReadRooms.fitting(l,b,-22,1,-23,HouseReadPropBlock.Part.SIDE_TABLE,Direction.EAST);HouseReadRooms.fitting(l,b,-22,2,-23,HouseReadPropBlock.Part.LAMP,Direction.EAST);
        for(int[] post:new int[][]{{-21,-15},{-17,-15}})for(int y=1;y<=3;y++)put(l,b,new BlockPos(post[0],y,post[1]),HouseReadRegistry.POST.get().defaultBlockState());
        for(int x=-21;x<=-17;x++)for(int z=-20;z<=-15;z++)put(l,b,new BlockPos(x,4,z),HouseReadRegistry.SHINGLE_SLAB.get().defaultBlockState());
        HouseReadRooms.fitting(l,b,-18,3,-20,HouseReadPropBlock.Part.PORCH_LIGHT,Direction.SOUTH);
    }
    /** One block of next door's walls, boarded outside and papered within (0.4.842; it had been boards on both sides), or the air between them. */
    private static net.minecraft.world.level.block.state.BlockState next(int x,int z){
        boolean side=x==-23||x==-17,end=z==-27||z==-21;if(!side&&!end)return Blocks.AIR.defaultBlockState();if(side&&end)return HouseReadRegistry.CLAPBOARD.get().defaultBlockState();
        return HouseReadRegistry.LINED.get().defaultBlockState().setValue(net.minecraft.world.level.block.HorizontalDirectionalBlock.FACING,x==-23?Direction.EAST:x==-17?Direction.WEST:z==-27?Direction.SOUTH:Direction.NORTH);
    }
    private static final int F=net.minecraft.world.level.block.Block.UPDATE_CLIENTS|net.minecraft.world.level.block.Block.UPDATE_KNOWN_SHAPE;
    private static void put(net.minecraft.server.level.ServerLevel l,BlockPos b,BlockPos rel,net.minecraft.world.level.block.state.BlockState s){BuildBlocks.set(l,b.offset(rel),s,F);}

    static Vec3 at(BlockPos b,Vec3 rel){return new Vec3(b.getX()+rel.x,b.getY()+rel.y,b.getZ()+rel.z);}
    private static @Nullable LiteraryActor actor(ServerPlayer p,CompoundTag t,String key){return t.hasUUID(key)&&p.serverLevel().getEntity(t.getUUID(key)) instanceof LiteraryActor a?a:null;}
    private static @Nullable Wolf dog(ServerPlayer p,CompoundTag t){return t.hasUUID("Dog")&&p.serverLevel().getEntity(t.getUUID("Dog")) instanceof Wolf w?w:null;}

    /** The four shapes and the dog, made once each where their spot is loaded. */
    static void ensure(ServerPlayer p,BlockPos b,CompoundTag t){
        record Who(String key,int phase,Vec3 at,float yaw){}
        // 0.4.769: one parent. A yard made before still has a second shape in the front-room chair; it goes.
        if(t.hasUUID("Sitter")){if(p.serverLevel().getEntity(t.getUUID("Sitter")) instanceof LiteraryActor old)old.discard();if(p.serverLevel().areEntitiesLoaded(net.minecraft.world.level.ChunkPos.asLong(BlockPos.containing(at(b,CHAIR)))))t.remove("Sitter");}
        for(var who:List.of(new Who("Cook",COOK,COUNTER,0),new Who("Small",SMALL,SMALL_AT,0),new Who("Neighbor",NEIGHBOR,NEIGHBOR_AT,-90))){
            if(t.hasUUID(who.key()))continue;var spot=at(b,who.at());if(!p.serverLevel().areEntitiesLoaded(net.minecraft.world.level.ChunkPos.asLong(BlockPos.containing(spot))))continue;
            var a=LiteraryRegistry.ACTOR.get().create(p.serverLevel());if(a==null)continue;
            a.appearance(LiteraryActor.SILHOUETTE,who.phase());a.bind(LabyrinthPlace.READ_PORCH,p.getUUID());a.setNoGravity(true);a.noPhysics=true;a.setNoAi(true);a.setCustomNameVisible(false);
            a.moveTo(spot.x,spot.y,spot.z,who.yaw(),0);a.setYHeadRot(who.yaw());a.yBodyRot=who.yaw();
            a.gesture(who.phase()==COOK?CHOP:who.phase()==SMALL?GLASS:SIT);
            if(p.serverLevel().addFreshEntity(a))t.putUUID(who.key(),a.getUUID());
        }
        if(!t.hasUUID("Dog")){var spot=at(b,DOG_START);if(p.serverLevel().areEntitiesLoaded(net.minecraft.world.level.ChunkPos.asLong(BlockPos.containing(spot)))){var w=EntityType.WOLF.create(p.serverLevel());
            if(w!=null){w.setNoAi(true);w.setInvulnerable(true);w.setPersistenceRequired();w.noPhysics=true;w.setNoGravity(true);w.addTag(DOG_TAG);w.getPersistentData().putUUID("Reader",p.getUUID());w.moveTo(spot.x,spot.y,spot.z,180,0);if(p.serverLevel().addFreshEntity(w))t.putUUID("Dog",w.getUUID());}}}
    }

    /** Once each: the voice from the kitchen, on the action bar. */
    static boolean say(ServerPlayer p,CompoundTag t,String line){var said=t.getCompound("Said");if(said.getBoolean(line))return false;said.putBoolean(line,true);t.put("Said",said);show(p,t,line);return true;}
    /** 0.4.769 (the owner: "The new text appears briefly but is overtaken"): each line is left up this long before the next one takes
     *  its place on the action bar; a line that comes sooner waits its turn. */
    static final int LINE_TICKS=70;
    static void show(ServerPlayer p,CompoundTag t,String line){
        int age=t.getInt("Age"),at=t.getInt("LineAt");var queue=t.getList("LineQueue",Tag.TAG_STRING);
        if(queue.isEmpty()&&(!t.contains("LineAt")||age<at||age-at>=LINE_TICKS)){t.putInt("LineAt",age);HouseReadSites.called(p,line);return;}
        queue.add(net.minecraft.nbt.StringTag.valueOf(line));t.put("LineQueue",queue);
    }
    private static void queued(ServerPlayer p,CompoundTag t,int age){
        var queue=t.getList("LineQueue",Tag.TAG_STRING);int at=t.getInt("LineAt");if(queue.isEmpty()||age>=at&&age-at<LINE_TICKS)return;
        var line=queue.getString(0);queue.remove(0);t.put("LineQueue",queue);t.putInt("LineAt",age);HouseReadSites.called(p,line);
    }
    static void heard(ServerPlayer p,SoundEvent s,BlockPos at,float volume,float pitch){LiteraryVignettes.heard(p,s,at,volume,pitch);}

    /** Glides a shape toward a spot inside the house; true once it is there. */
    private static boolean glide(Entity a,Vec3 to,float faceWhenThere){return glide(a,to,faceWhenThere,PACE);}
    private static boolean glide(Entity a,Vec3 to,float faceWhenThere,double pace){
        var d=to.subtract(a.position());double len=d.length();
        if(len<.05){a.setPos(to);a.setYRot(faceWhenThere);if(a instanceof LiteraryActor l)l.yBodyRot=faceWhenThere;else if(a instanceof net.minecraft.world.entity.LivingEntity l){l.yBodyRot=faceWhenThere;l.setYHeadRot(faceWhenThere);}return true;}
        var step=d.scale(Math.min(1,pace/len));a.setPos(a.position().add(step));float yaw=(float)(Mth.atan2(-d.x,d.z)*Mth.RAD_TO_DEG);a.setYRot(yaw);
        if(a instanceof net.minecraft.world.entity.LivingEntity l){l.yBodyRot=yaw;l.setYHeadRot(yaw);}return false;
    }
    /**
     * 0.4.786 (the owner: "make sure they're not walking through the table while they loiter around the player"): the parent's ways
     * about the house go round what stands in it. Straight to the spot when the body clears everything on the way; otherwise over the
     * house's open floor, a cell at a time, heading for the furthest cell of the way it can reach in a straight line. Their own
     * armchair, which they sit in, is never in the way. With no way there at all, they stay where they are.
     */
    static final double BODY=.3,BODY_HIGH=1.75;
    private static boolean walk(LiteraryActor a,BlockPos b,Vec3 to,float face){
        var next=toward(a.level(),b,a.position(),to);if(next==null)return false;
        boolean last=next.distanceToSqr(to)<1e-6;return glide(a,next,last?face:a.getYRot())&&last;
    }
    /** Where to head next on the way from one spot in the house to another; null when there is no way. */
    static @Nullable Vec3 toward(net.minecraft.world.level.Level l,BlockPos b,Vec3 from,Vec3 to){
        if(line(l,from,to))return to;
        int y=Mth.floor(from.y+.01);var start=new BlockPos(Mth.floor(from.x),y,Mth.floor(from.z));var goal=new BlockPos(Mth.floor(to.x),y,Mth.floor(to.z));
        var prev=new java.util.HashMap<BlockPos,BlockPos>();var queue=new java.util.ArrayDeque<BlockPos>();prev.put(start,start);queue.add(start);
        while(!queue.isEmpty()&&!prev.containsKey(goal)){var c=queue.poll();
            for(var d:Direction.Plane.HORIZONTAL){var n=c.relative(d);
                if(prev.containsKey(n)||n.getX()<b.getX()-7||n.getX()>b.getX()+7||n.getZ()<b.getZ()-25||n.getZ()>b.getZ()-7)continue;
                if(!n.equals(goal)&&!clear(l,new Vec3(n.getX()+.5,from.y,n.getZ()+.5)))continue;
                prev.put(n,c);queue.add(n);}}
        if(goal.equals(start))return to;if(!prev.containsKey(goal))return null;
        var way=new java.util.ArrayList<Vec3>();for(var c=goal;!c.equals(start);c=prev.get(c))way.add(0,new Vec3(c.getX()+.5,from.y,c.getZ()+.5));
        way.set(way.size()-1,to);
        for(int i=way.size()-1;i>0;i--)if(line(l,from,way.get(i)))return way.get(i);
        return way.get(0);
    }
    /** Whether a body standing at a spot clears everything solid but the parent's own armchair. */
    static boolean clear(net.minecraft.world.level.Level l,Vec3 at){
        var box=new net.minecraft.world.phys.AABB(at.x-BODY,at.y+.05,at.z-BODY,at.x+BODY,at.y+BODY_HIGH,at.z+BODY);
        for(var q:BlockPos.betweenClosed(BlockPos.containing(box.minX,box.minY,box.minZ),BlockPos.containing(box.maxX,box.maxY,box.maxZ))){
            var s=l.getBlockState(q);if(s.is(HouseReadRegistry.FITTING.get())&&s.getValue(HouseReadPropBlock.PART)==HouseReadPropBlock.Part.ARMCHAIR)continue;
            var shape=s.getCollisionShape(l,q);if(shape.isEmpty())continue;
            for(var part:shape.toAabbs())if(part.move(q).intersects(box))return false;}
        return true;
    }
    /**
     * Whether a body clears everything on the straight way between two spots, looked at every fifth of a block. The last step onto a
     * spot is not looked at, since some are set close against what they are for (the counter, the window).
     */
    private static boolean line(net.minecraft.world.level.Level l,Vec3 from,Vec3 to){
        double len=from.distanceTo(to);int n=Math.max(1,(int)Math.ceil(len/.2));
        for(int i=1;i<=n;i++){var at=from.lerp(to,i/(double)n);if(at.distanceTo(to)>BODY+.05&&!clear(l,at))return false;}return true;
    }
    private static void look(LiteraryActor a,Vec3 at,boolean down){var d=at.subtract(a.getEyePosition());float yaw=(float)(Mth.atan2(-d.x,d.z)*Mth.RAD_TO_DEG);float body=a.yBodyRot;float turn=Mth.clamp(Mth.wrapDegrees(yaw-body),-70,70);a.setYHeadRot(body+turn);a.setXRot(down?35:(float)Mth.clamp(-Mth.atan2(d.y,Math.sqrt(d.x*d.x+d.z*d.z))*Mth.RAD_TO_DEG,-30,30));}

    static boolean onGravel(ServerPlayer p){var below=p.serverLevel().getBlockState(p.blockPosition().below());return below.is(Blocks.GRAVEL);}
    static boolean onSteps(ServerPlayer p,BlockPos b){return p.getY()<b.getY()+3&&Math.abs(p.getX()-b.getX()-.5)<1.6&&p.getZ()>b.getZ()-2.2&&p.getZ()<b.getZ()+1.2;}
    static boolean atScreen(ServerPlayer p,BlockPos b){return p.getY()>=b.getY()+2.8&&Math.abs(p.getX()-b.getX()-.5)<1.8&&p.getZ()>b.getZ()-7.9&&p.getZ()<b.getZ()-5.5;}
    static boolean outside(ServerPlayer p,BlockPos b){return p.getZ()>b.getZ()-8||p.getZ()<b.getZ()-24||p.getY()<b.getY()+2.8;}
    static boolean atSwing(ServerPlayer p,BlockPos b){return p.getX()>b.getX()-11.5&&p.getX()<b.getX()-7.5&&Math.abs(p.getZ()-b.getZ()-2.5)<1.6;}
    static boolean atFence(ServerPlayer p,BlockPos b){return p.getX()<b.getX()-13.5&&p.getZ()>b.getZ()-24&&p.getZ()<b.getZ()-12;}

    /**
     * Each tick of the yard for its reader. {@code cue} is the whistle's age (0 before it), {@code first} what the reader answered.
     * Called from HouseReadSites.porch after the read itself, so this never changes HOME; it only sets what is seen and heard, and
     * keeps what the reader did with it.
     */
    static void tick(ServerPlayer p,BlockPos b,CompoundTag t,int age,int cue,String first,boolean wentIn,boolean under,boolean road){
        ensure(p,b,t);queued(p,t,age);var cook=actor(p,t,"Cook");var eye=p.getEyePosition();boolean out=outside(p,b)&&!wentIn;
        // How still the reader is: ten seconds without going half a block makes the shape go still too.
        double lx=t.getDouble("LastX"),lz=t.getDouble("LastZ");if(age==1||Math.abs(p.getX()-lx)+Math.abs(p.getZ()-lz)>.5){t.putDouble("LastX",p.getX());t.putDouble("LastZ",p.getZ());t.putInt("StillSince",age);}
        int still=age-t.getInt("StillSince");
        // The swing still moving when the reader comes into the yard.
        if(age==2)for(int x=-10;x<=-9;x++){var seat=b.offset(x,0,2);var s=p.serverLevel().getBlockState(seat);if(HouseReadSwing.is(s))p.serverLevel().setBlock(seat,s.setValue(HouseReadPropBlock.TURNED,true),3);}
        if(age==60)for(int x=-10;x<=-9;x++){var seat=b.offset(x,0,2);var s=p.serverLevel().getBlockState(seat);if(HouseReadSwing.is(s)&&!p.isPassenger())p.serverLevel().setBlock(seat,HouseReadSwing.still(s),3);}
        if(!t.contains("Arrived"))t.putInt("Arrived",age);
        if(gravelOnce(p,t))t.putBoolean("Stopped",true);
        // The lines, by where the reader is and what they have done.
        if(cue>0&&out){
            if(still>=400&&age>cue+60&&!under)say(p,t,SEE_YOU);
            if(atSwing(p,b))say(p,t,SWING);
            if(road)say(p,t,ROAD);
            if(onSteps(p,b))say(p,t,THERE);
            if(atScreen(p,b)){int at=t.getInt("AtScreen")+1;t.putInt("AtScreen",at);if(at>=40)say(p,t,BITE);}else t.putInt("AtScreen",0);
        }
        if(atFence(p,b)&&!wentIn&&!t.contains("NeighborIn")&&say(p,t,NEXT_DOOR)){var n=actor(p,t,"Neighbor");if(n!=null)n.gesture(RAISED);}
        if(wentIn&&say(p,t,SHUT))t.putInt("InAt",age);
        // The dishes stop once somebody else is home.
        // The truck, if the reader is still outside at ninety seconds.
        if(age>=TRUCK&&!t.contains("Truck")&&out&&!road&&!t.getBoolean("PastMailbox")&&!t.getBoolean("LightsOut")){t.putInt("Truck",age);if(first.isEmpty())t.putBoolean("BeforeAnswerAtTruck",true);}
        if(t.contains("Truck"))truck(p,b,t,age-t.getInt("Truck"));
        // The doorway, if still outside thirty seconds after it.
        if(t.contains("Truck")&&!t.contains("Doorway")&&out&&!road&&!under&&!t.getBoolean("LightsOut")&&age>=t.getInt("Truck")+DOORWAY_AFTER){t.putInt("Doorway",age);if(first.isEmpty())t.putBoolean("BeforeAnswerAtDoorway",true);}
        if(cook!=null)cook(p,b,t,cook,age,cue,first,wentIn,under,road,still,eye);
        air(p,b,t,age);
        var small=actor(p,t,"Small");if(small!=null){small.gesture(GLASS);if(cue>0)look(small,eye,false);}
        var n=actor(p,t,"Neighbor");if(n!=null)neighbor(p,b,t,n,age,eye);
        var w=dog(p,t);if(w!=null)dog(p,b,t,w,cue,under);
        if(age%100==0)keepBall(p,b,t);
        // What the reader did with it, kept beside the read.
        if(wentIn&&t.contains("InAt")&&!t.contains("Door")){var door=p.serverLevel().getBlockState(b.offset(HouseReadRooms.SCREEN));boolean shut=door.getBlock() instanceof DoorBlock&&!door.getValue(DoorBlock.OPEN);
            if(shut&&age>t.getInt("InAt")+4){t.putString("Door","shut");HouseRead.flag(p,HouseReadSites.Room.PORCH,"Shut");}
            else if(age>t.getInt("InAt")+400||p.isPassenger()){t.putString("Door","open");HouseRead.flag(p,HouseReadSites.Room.PORCH,"LeftOpen");}}
        if(!first.isEmpty()&&!t.getBoolean("Lateness")){t.putBoolean("Lateness",true);if(t.getBoolean("BeforeAnswerAtDoorway"))HouseRead.flag(p,HouseReadSites.Room.PORCH,"ComeOutFor");else if(t.getBoolean("BeforeAnswerAtTruck"))HouseRead.flag(p,HouseReadSites.Room.PORCH,"AfterTruck");}
    }
    /**
     * 0.4.766, the owner: fireflies and other particles, each reader's own. Fireflies over the yard, thickest at the trees and the
     * road and drifting away from the house; moths at the porch bulb while it is on; steam off the stove while someone cooks.
     * The drift is in where they appear: ahead of the reader, on the side away from the house. A mote's own motion is the
     * game's, which scatters dust whichever way it is sent. 0.4.767: they are sent whenever the reader is outside, as the
     * as-built note says; they used to stop for good once the reader had been indoors, so the yard was bare on the way out.
     */
    private static void air(ServerPlayer p,BlockPos b,CompoundTag t,int age){
        var l=p.serverLevel();var rng=l.random;boolean lit=!t.getBoolean("LightsOut");
        if(outside(p,b)&&age%3==0){
            var away=p.position().subtract(at(b,new Vec3(.5,3,-16)));away=new Vec3(away.x,0,away.z);away=away.lengthSqr()<1e-4?new Vec3(0,0,1):away.normalize();
            Vec3 spot;
            if(rng.nextInt(5)<2){var s=FIREFLY_SPOTS[rng.nextInt(FIREFLY_SPOTS.length)];spot=new Vec3(b.getX()+s[0]+.5+rng.nextGaussian()*2.5,b.getY()+.4+rng.nextDouble()*2.8,b.getZ()+s[1]+.5+rng.nextGaussian()*2.5);}
            else{double ahead=3+rng.nextDouble()*7;spot=p.position().add(away.scale(ahead)).add(rng.nextGaussian()*2.4,.3+rng.nextDouble()*2.2,rng.nextGaussian()*2.4);}
            if(!inHouse(b,spot))l.sendParticles(p,FIREFLY,true,spot.x,spot.y,spot.z,0,away.x,.12,away.z,.015);
        }
        if(lit&&age%5==0){var bulb=at(b,new Vec3(1.5,4.45,-6.55));l.sendParticles(p,MOTH,false,bulb.x+rng.nextGaussian()*.28,bulb.y+rng.nextGaussian()*.2,bulb.z+Math.abs(rng.nextGaussian())*.3,1,.02,.02,.02,0);}
        if(lit&&age%12==0){var top=at(b,new Vec3(STOVE_AT.getX()+.5,STOVE_AT.getY()+1.05,STOVE_AT.getZ()+.5));l.sendParticles(p,net.minecraft.core.particles.ParticleTypes.WHITE_SMOKE,false,top.x,top.y,top.z,1,.12,.02,.12,.004);}
    }
    /** Inside the house's own walls, where no firefly comes. */
    static boolean inHouse(BlockPos b,Vec3 at){double x=at.x-b.getX(),y=at.y-b.getY(),z=at.z-b.getZ();return x>-6.5&&x<7&&z>-24.5&&z<-7.5&&y>2;}
    private static boolean gravelOnce(ServerPlayer p,CompoundTag t){return !t.getBoolean("Stopped")&&onGravel(p);}

    /** 0.4.769: how far off the parent stands while the reader eats, and how long they stay after the plate is clean. */
    static final double HOVER=1.9;
    public static final int HOVER_AFTER=240;
    /**
     * 0.4.769 (the owner: "the solo parent should sort of hover near the player after feeding them, observe theem eating"): once the
     * milk is down, the parent stays near the reader wherever they are in the house, a couple of steps off and never at their side,
     * drifting a little one way and back, and watches them. They go back to the chair a while after the plate is clean.
     */
    private static void hover(ServerPlayer p,BlockPos b,CompoundTag t,LiteraryActor cook,int age,Vec3 eye){
        var me=new Vec3(p.getX(),b.getY()+3,p.getZ());var off=cook.position().subtract(me).multiply(1,0,1);
        // The side they keep to is taken when they start, and again if the reader walks off from them.
        if(!t.contains("HoverYaw")||off.length()>HOVER*2.2){if(off.lengthSqr()<1e-4)off=new Vec3(1,0,0);t.putFloat("HoverYaw",(float)Mth.atan2(off.z,off.x));}
        double yaw=t.getFloat("HoverYaw")+Math.sin(age/90.0)*.5;
        // 0.4.786: the spot on the side they keep to, or failing that the nearest round from it they can stand in and get to.
        Vec3 to=null;
        for(int k=0;k<=12&&to==null;k++){double turn=yaw+(k%2==1?1:-1)*((k+1)/2)*Math.PI/6;
            var spot=me.add(Math.cos(turn)*HOVER,0,Math.sin(turn)*HOVER);spot=new Vec3(Mth.clamp(spot.x,b.getX()-3.6,b.getX()+4.4),b.getY()+3,Mth.clamp(spot.z,b.getZ()-22.6,b.getZ()-9.4));
            if(clear(cook.level(),spot)&&toward(cook.level(),b,cook.position(),spot)!=null)to=spot;}
        cook.gesture(to==null||walk(cook,b,to,cook.getYRot())?STILL:IDLE);
        float face=(float)(Mth.atan2(-(eye.x-cook.getX()),eye.z-cook.getZ())*Mth.RAD_TO_DEG);cook.setYRot(face);cook.yBodyRot=face;look(cook,eye,false);
    }
    /** 0.4.769: to the front-room chair and sat in it, facing the window, hands on the knees; true once there. */
    private static boolean sit(LiteraryActor a,BlockPos b){if(walk(a,b,at(b,CHAIR),0)){a.gesture(SIT);return true;}a.gesture(IDLE);return false;}
    /**
     * The parent. Before the whistle, at the counter behind the kitchen window, chopping with the head down; after it, across to the
     * chair by the front window and sat there facing the yard, the head turned to the reader; once up to the glass with a hand flat on
     * it, and once to the counter for the plate and to the table with it. When the reader comes in, back to the chair, sat with the
     * head down; the milk; at the reader's shoulder a moment when they sit. 0.4.769 (the owner: "the armchair figure should be the
     * solo parent"): the chair was a second shape's and the stove was where this one went; there is one parent, and the chair is theirs.
     */
    private static void cook(ServerPlayer p,BlockPos b,CompoundTag t,LiteraryActor cook,int age,int cue,String first,boolean wentIn,boolean under,boolean road,int still,Vec3 eye){
        String place=t.getString("CookAt");boolean out=outside(p,b)&&!wentIn;
        if(wentIn){
            if(p.isPassenger()&&!t.contains("SatAt"))t.putInt("SatAt",age);
            // 0.4.766: a glass of milk set down by the plate, when the reader sits or a while after coming in if they do not;
            // the parent stands at the chair a moment with it, and goes back.
            if(!t.contains("MilkFrom")){int from=Math.min(t.contains("SatAt")?t.getInt("SatAt")+40:Integer.MAX_VALUE,t.contains("InAt")?t.getInt("InAt")+MILK_UNSAT:Integer.MAX_VALUE);if(age>=from)t.putInt("MilkFrom",age);}
            if(t.contains("MilkFrom")&&age<t.getInt("MilkFrom")+100){
                if(!walk(cook,b,at(b,SHOULDER),90)){cook.gesture(CARRY);return;}
                if(!t.getBoolean("Milk")){var cell=b.offset(MILK_AT);if(NavigationAids.isClear(p.serverLevel().getBlockState(cell))){put(p.serverLevel(),b,MILK_AT,HouseReadRooms.part(HouseReadPropBlock.Part.MILK));heard(p,SoundEvents.GLASS_PLACE,cell,.5f,1.3f);}t.putBoolean("Milk",true);}
                cook.gesture(STILL);look(cook,Vec3.atCenterOf(b.offset(MILK_AT)),true);return;
            }
            boolean shoulder=t.contains("SatAt")&&age>=t.getInt("SatAt")+40&&age<t.getInt("SatAt")+120;
            if(shoulder){cook.gesture(STILL);if(walk(cook,b,at(b,SHOULDER),90))look(cook,eye,true);}
            else if(place.equals("door")||place.equals("step")||place.equals("porch")){cook.gesture(IDLE);if(glide(cook,at(b,place.equals("door")?INSIDE_DOOR:PORCH),180))t.putString("CookAt",place.equals("door")?"counter":"door");}
            else if(t.getBoolean("Milk")&&inHouse(b,p.position())&&(!t.contains("AteAt")||age<t.getInt("AteAt")+HOVER_AFTER))hover(p,b,t,cook,age,eye);
            else{t.remove("HoverYaw");if(sit(cook,b)){cook.setYHeadRot(cook.yBodyRot);cook.setXRot(38);}}
            return;
        }
        // Down the road: in the doorway with one arm up, for as long as the reader looks back, and gone after.
        if(road){
            var house=at(b,new Vec3(.5,5,-12));boolean back=p.getLookAngle().dot(house.subtract(eye).normalize())>.5;
            if(back&&!t.getBoolean("WaveGone")&&p.getZ()<b.getZ()-18){if(!t.getBoolean("Waving")){t.putBoolean("Waving",true);cook.setPos(at(b,INSIDE_DOOR));cook.setYRot(0);cook.yBodyRot=0;openScreen(p,b,true);HouseRead.flag(p,HouseReadSites.Room.PORCH,"SawWave");}cook.gesture(RAISED);look(cook,eye,false);t.putInt("AwayFor",0);}
            else if(t.getBoolean("Waving")){int away=t.getInt("AwayFor")+1;t.putInt("AwayFor",away);if(away>=20){t.putBoolean("Waving",false);t.putBoolean("WaveGone",true);cook.setPos(at(b,CHAIR));cook.setYRot(0);cook.yBodyRot=0;cook.gesture(SIT);openScreen(p,b,false);}}
            return;
        }
        // The doorway, then the step, then back in to the chair with the door left open.
        if(t.contains("Doorway")){
            int since=age-t.getInt("Doorway");
            if(since==0){openScreen(p,b,true);heard(p,SoundEvents.WOODEN_DOOR_OPEN,b.offset(HouseReadRooms.SCREEN),.6f,.9f);}
            if(since<ON_STEP){cook.gesture(DOORWAY);if(glide(cook,at(b,INSIDE_DOOR),0))look(cook,eye,false);t.putString("CookAt","door");return;}
            if(since<ON_STEP+STEP_WAIT){if(glide(cook,at(b,since<ON_STEP+40?PORCH:STEP_SEAT),0)){cook.gesture(since<ON_STEP+40?IDLE:SIT);t.putString("CookAt",since<ON_STEP+40?"porch":"step");}else cook.gesture(IDLE);if(cook.gesture()==SIT)look(cook,eye,false);return;}
            if(!place.equals("in")){cook.gesture(IDLE);var to=place.equals("step")?PORCH:place.equals("porch")?INSIDE_DOOR:CHAIR;if(glide(cook,at(b,to),to==CHAIR?0:180))t.putString("CookAt",place.equals("step")?"porch":place.equals("porch")?"door":"in");}
            else{cook.gesture(SIT);look(cook,eye,false);}
            return;
        }
        // Under the porch when the whistle's window closes: up out of the chair, stood still, looking down.
        if(under&&first.equals("lattice")){cook.gesture(STILL);look(cook,eye,true);return;}
        int since=cue>0?age-cue:-1;
        if(t.contains("Truck")){if(sit(cook,b))look(cook,eye,false);return;}
        if(cue<=0){
            walk(cook,b,at(b,COUNTER),0);cook.gesture(t.getBoolean("Stopped")?STILL:CHOP);look(cook,eye,true);
            if(cook.gesture()==CHOP&&age%14==0)heard(p,SoundEvents.WOOD_HIT,b.offset(-2,4,-9),.3f,1.7f);
            return;
        }
        // Once, a while after the whistle: up to the counter for the plate, to the table with it, and back to the chair.
        if(since>=700&&since<700+260&&out){int stage=t.getInt("PlateStage");
            if(stage==0){cook.gesture(IDLE);if(walk(cook,b,at(b,COUNTER),0))t.putInt("PlateStage",1);}
            else if(stage==1){cook.gesture(CARRY);if(walk(cook,b,at(b,TABLE_SIDE),180))t.putInt("PlateStage",2);}
            else if(sit(cook,b))look(cook,eye,false);
            return;}
        // Once: up to the window, a hand flat on the glass.
        if(since>=400&&since<470&&out){if(walk(cook,b,at(b,GLASS_SIDE),0)){cook.gesture(GLASS);look(cook,eye,false);}else cook.gesture(IDLE);return;}
        if(sit(cook,b))look(cook,eye,false);
    }
    /**
     * 0.4.769: the child next door, only a shape, sat on the edge of their porch toward the fence and watching. At the fence they get
     * up and lift a hand, and sit again. Once the truck is in behind their house and their back door has gone, they get up and go in
     * at the front, and the door shuts behind them.
     */
    private static void neighbor(ServerPlayer p,BlockPos b,CompoundTag t,LiteraryActor n,int age,Vec3 eye){
        if(t.contains("NeighborIn"))return;
        if(t.contains("Truck")&&age-t.getInt("Truck")>=CALLED_IN){n.gesture(IDLE);
            if(!t.getBoolean("NeighborAtDoor")){if(glide(n,at(b,NEIGHBOR_DOOR),180)){t.putBoolean("NeighborAtDoor",true);door(p,b,NEXT_DOOR_FRONT,true);heard(p,SoundEvents.WOODEN_DOOR_OPEN,b.offset(NEXT_DOOR_FRONT),.5f,1.1f);}return;}
            if(glide(n,at(b,NEIGHBOR_IN),180)){t.putInt("NeighborIn",age);door(p,b,NEXT_DOOR_FRONT,false);heard(p,SoundEvents.WOODEN_DOOR_CLOSE,b.offset(NEXT_DOOR_FRONT),.5f,1.1f);}
            return;}
        if(n.gesture()==RAISED){int lift=t.getInt("NeighborWave")+1;t.putInt("NeighborWave",lift);if(lift>60)n.gesture(SIT);}else if(n.gesture()!=SIT){if(glide(n,at(b,NEIGHBOR_AT),-90))n.gesture(SIT);}
        look(n,eye,false);
    }
    private static void door(ServerPlayer p,BlockPos b,BlockPos rel,boolean open){for(var pos:List.of(b.offset(rel),b.offset(rel).above())){var d=p.serverLevel().getBlockState(pos);if(d.getBlock() instanceof DoorBlock&&d.getValue(DoorBlock.OPEN)!=open)p.serverLevel().setBlock(pos,d.setValue(DoorBlock.OPEN,open),3);}}
    public static void openScreen(ServerPlayer p,BlockPos b,boolean open){door(p,b,HouseReadRooms.SCREEN,open);}

    /**
     * The truck. 0.4.769: it is next door's; there is one parent here and nobody else comes home to this house. Headlights come down
     * the road and swing across behind the house to theirs; the engine runs a moment too long; a truck door, steps on the grass and
     * their back door, all out of sight. The child on their porch gets up and goes in (neighbor), and from this house: "Look who's home."
     */
    static final BlockPos[] SWEEP={new BlockPos(13,1,-40),new BlockPos(13,1,-34),new BlockPos(12,1,-29),new BlockPos(6,1,-27),new BlockPos(-3,1,-27),new BlockPos(-11,1,-27),new BlockPos(-18,1,-29)};
    /** When, after the truck, the child next door gets up to go in: just after their back door. */
    public static final int CALLED_IN=SWEEP.length*12+185;
    private static void truck(ServerPlayer p,BlockPos b,CompoundTag t,int since){
        var sweep=SWEEP;
        if(since==0){heard(p,BikeNightRegistry.ENGINE.get(),b.offset(13,1,-40),1.2f,.7f);}
        int step=since/12;var lit=t.getList("Lights",Tag.TAG_LONG);
        if(since%12==0&&step<=sweep.length){for(var l:lit){var pos=BlockPos.of(((LongTag)l).getAsLong());if(p.serverLevel().getBlockState(pos).is(Blocks.LIGHT))p.serverLevel().setBlock(pos,Blocks.AIR.defaultBlockState(),3);}lit=new ListTag();
            if(step<sweep.length)for(int dx=-1;dx<=1;dx+=2){var pos=b.offset(sweep[step]).offset(dx,0,0);if(p.serverLevel().getBlockState(pos).isAir()){p.serverLevel().setBlock(pos,Blocks.LIGHT.defaultBlockState().setValue(LightBlock.LEVEL,15),3);lit.add(LongTag.valueOf(pos.asLong()));}}
            t.put("Lights",lit);}
        if(since==sweep.length*12+40){var pos=b.offset(sweep[sweep.length-1]);if(p.serverLevel().getBlockState(pos).isAir()){p.serverLevel().setBlock(pos,Blocks.LIGHT.defaultBlockState().setValue(LightBlock.LEVEL,15),3);var held=new ListTag();held.add(LongTag.valueOf(pos.asLong()));t.put("Lights",held);}}
        if(since==sweep.length*12+120){for(var l:t.getList("Lights",Tag.TAG_LONG)){var pos=BlockPos.of(((LongTag)l).getAsLong());if(p.serverLevel().getBlockState(pos).is(Blocks.LIGHT))p.serverLevel().setBlock(pos,Blocks.AIR.defaultBlockState(),3);}t.remove("Lights");heard(p,SoundEvents.IRON_DOOR_CLOSE,b.offset(-18,1,-30),.9f,.8f);}
        for(int i=0;i<3;i++)if(since==sweep.length*12+140+i*10)heard(p,SoundEvents.GRASS_STEP,b.offset(-18-i,0,-29+i/2),.9f,.9f);
        if(since==sweep.length*12+175)heard(p,SoundEvents.WOODEN_DOOR_OPEN,b.offset(NEXT_DOOR_BACK),.8f,.9f);
        if(since==sweep.length*12+190)heard(p,SoundEvents.WOODEN_DOOR_CLOSE,b.offset(NEXT_DOOR_BACK),.8f,.9f);
        if(since==sweep.length*12+220)say(p,t,HOME);
    }

    /**
     * The dog comes to the reader in the yard; at the whistle it goes under the porch and lies down on its blanket.
     * <p>
     * 0.4.769 (the owner's note: the dog seemed trapped under the porch; "play fetch, give a ball in the yard"): its ball lies on the
     * grass. A reader who picks it up has the dog at their heels, out of the den if it is there; thrown, the dog runs after it and
     * brings it back to their hand, or, if they have gone up on the porch or into the house, leaves it at the foot of the steps.
     * Whenever it is not wanted, it goes back to the reader or the den as before.
     */
    private static void dog(ServerPlayer p,BlockPos b,CompoundTag t,Wolf w,int cue,boolean under){
        if(cue>0&&!t.getBoolean("DogWent")){t.putBoolean("DogWent",true);heard(p,SoundEvents.WOLF_WHINE,w.blockPosition(),.6f,1);}
        // 0.4.794: patted, it stays where it is, turned to whoever pats it, until the pat is over.
        if(petting(w))return;
        if(!w.getMainHandItem().isEmpty()){bring(p,b,t,w);return;}
        var ball=loose(p,b);
        if(ball!=null){
            var rel=ball.position().subtract(Vec3.atLowerCornerOf(b));boolean flying=!ball.onGround();
            boolean after=flying?fetchable(b,new Vec3(ball.getX(),b.getY(),ball.getZ()))&&region(rel.x,rel.z)!=1:fetchable(b,ball.position());
            if(after){
                w.setInSittingPose(false);route(w,b,new Vec3(rel.x,0,rel.z),RUN,w.getYRot());
                if(!flying&&Math.hypot(w.getX()-ball.getX(),w.getZ()-ball.getZ())<.6){w.setItemSlot(EquipmentSlot.MAINHAND,ball.getItem().copy());w.setDropChance(EquipmentSlot.MAINHAND,0);ball.discard();heard(p,SoundEvents.WOLF_AMBIENT,w.blockPosition(),.5f,1.2f);}
                return;
            }
        }
        boolean holding=holdsBall(p),down=p.getY()<b.getY()+1.5&&fetchable(b,p.position());
        if(cue>0&&!(holding&&down)){if(route(w,b,DOG_DEN,PACE,90)&&!w.isInSittingPose())w.setInSittingPose(true);return;}
        var to=p.position().subtract(w.position()).multiply(1,0,1);double len=to.length();
        if(len>2.2&&len<(holding?40:16)&&down){w.setInSittingPose(false);var stop=p.position().subtract(to.normalize().scale(2.2)).subtract(Vec3.atLowerCornerOf(b));route(w,b,new Vec3(stop.x,0,stop.z),holding?RUN:TROT,w.getYRot());}
        else if(len<=2.2)face(w,p.position());
    }
    /** The dog's pace: a trot after the reader, a run after the ball. */
    static final double TROT=.12,RUN=.2;
    /** 0.4.769: where the dog leaves the ball for a reader up on the porch or in the house: the foot of the steps. */
    static final Vec3 FEET=new Vec3(.5,0,1.8);
    static final String DROPPED="HouseReadPorchDropped";
    static boolean holdsBall(ServerPlayer p){var hand=p.getMainHandItem();return hand.is(HouseReadRegistry.BALL.get())&&HouseReadSites.loan(hand,p.getUUID());}
    /** The reader's ball loose in the yard, thrown or dropped, but not one the dog has just left at the steps. */
    private static @Nullable ItemEntity loose(ServerPlayer p,BlockPos b){
        for(var e:p.serverLevel().getEntitiesOfClass(ItemEntity.class,HouseReadRooms.bounds(b,HouseReadSites.Room.PORCH),e->e.getItem().is(HouseReadRegistry.BALL.get())&&HouseReadSites.loan(e.getItem(),p.getUUID())&&!e.getPersistentData().getBoolean(DROPPED)))return e;
        return null;
    }
    /** Back with the ball: to a reader down in the yard or under the porch, into their hand; otherwise to the foot of the steps. */
    private static void bring(ServerPlayer p,BlockPos b,CompoundTag t,Wolf w){
        w.setInSittingPose(false);
        if(p.getY()<b.getY()+1.5&&fetchable(b,p.position())){
            var to=p.position().subtract(w.position()).multiply(1,0,1);double len=to.length();
            if(len>1.4){var stop=p.position().subtract(to.normalize().scale(1.2)).subtract(Vec3.atLowerCornerOf(b));route(w,b,new Vec3(stop.x,0,stop.z),RUN,w.getYRot());return;}
            w.setItemSlot(EquipmentSlot.MAINHAND,ItemStack.EMPTY);face(w,p.position());
            HouseReadMoments.borrow(p,HouseReadSites.Room.PORCH,new ItemStack(HouseReadRegistry.BALL.get()),false);
            heard(p,SoundEvents.WOLF_PANT,w.blockPosition(),.6f,1.1f);HouseReadSites.remember(t,"Fetched","played fetch with the dog");
            return;
        }
        if(!route(w,b,FEET,RUN,180))return;
        var ball=w.getMainHandItem().copy();w.setItemSlot(EquipmentSlot.MAINHAND,ItemStack.EMPTY);
        var mouth=w.position().add(Vec3.directionFromRotation(0,w.getYRot()).scale(.5)).add(0,.3,0);
        var e=new ItemEntity(p.serverLevel(),mouth.x,mouth.y,mouth.z,ball,0,0,0);e.setPickUpDelay(10);e.setTarget(p.getUUID());e.getPersistentData().putBoolean(DROPPED,true);p.serverLevel().addFreshEntity(e);
        heard(p,SoundEvents.WOLF_PANT,w.blockPosition(),.5f,1.1f);
    }
    private static void face(Wolf w,Vec3 at){var d=at.subtract(w.position());float yaw=(float)(Mth.atan2(-d.x,d.z)*Mth.RAD_TO_DEG);w.setYRot(yaw);w.yBodyRot=yaw;w.setYHeadRot(yaw);}
    /** Somewhere the dog will go for the ball, from the yard's base: down on the ground in the yard, under the porch or along the
     *  house, not over the fence, past the trees or inside the foundation. */
    public static boolean fetchable(BlockPos b,Vec3 at){
        double x=at.x-b.getX(),y=at.y-b.getY(),z=at.z-b.getZ();
        return y>-.6&&y<1.2&&x>-14.4&&x<19.5&&z>-23&&z<12.5&&!(x>-6&&x<7&&z<=-8);
    }
    /**
     * 0.4.769: where a spot on the ground is, from the yard's base: 0 the open yard, 1 under the porch, -2 or 2 along the west or east
     * side of the porch and the house. The lattice is open at z -5 on both sides; the porch's middle is x .5.
     */
    public static int region(double x,double z){if(x>-6&&x<7&&z<-2&&z>-8)return 1;if(z<-1.6&&x<=-6)return -2;if(z<-1.6&&x>=7)return 2;return 0;}
    /** Just inside a side's opening, just outside it, and out in the front yard clear of the corner post. */
    private static Vec3 inner(int s){return new Vec3(s<0?-5.2:6.2,0,-4.5);}
    private static Vec3 gap(int s){return new Vec3(s<0?-6.5:7.5,0,-4.5);}
    private static Vec3 outer(int s){return new Vec3(s<0?-6.5:7.5,0,-1.2);}
    private static boolean near(double x,double z,Vec3 to,double within){return Math.hypot(x-to.x,z-to.z)<within;}
    /**
     * Moves the dog a step toward a spot (from the yard's base), going round through an opening in the lattice when it or the spot is
     * under the porch, and out past the corner post when it or the spot is along a side; true once there. Before 0.4.769 it went in a
     * straight line, and back out of the den through the lattice.
     */
    private static boolean route(Wolf w,BlockPos b,Vec3 to,double pace,float face){
        double x=w.getX()-b.getX(),z=w.getZ()-b.getZ();int from=region(x,z),there=region(to.x,to.z);var next=to;
        if(from!=there){
            if(from==1){int s=there==0?(to.x>.5?1:-1):Integer.signum(there);next=near(x,z,inner(s),.9)?gap(s):inner(s);}
            else if(from!=0){int s=Integer.signum(from);next=there==1?(near(x,z,gap(s),.95)?inner(s):gap(s)):outer(s);}
            else{int s=there==1?(x>.5?1:-1):Integer.signum(there);next=near(x,z,outer(s),.55)?gap(s):outer(s);}
        }
        return glide(w,at(b,next),face,pace)&&next==to;
    }

    // The dog is the yard's, not the reader's: no taming, no leads, no harm.
    private static boolean porchDog(Entity e){return e instanceof Wolf w&&w.getTags().contains(DOG_TAG);}
    /**
     * 0.4.794 (the owner: "let the player pet the puppy by right clicking"): a hand on the dog is a pat, as with a companion
     * (opening.CompanionOrders.pet): the hand strokes its head, it leans into it and wags, and it turns to whoever pats it and stays put
     * until the pat is over. A right click reaches the server first as the interaction at a point, and before this the pat waited on the
     * plain interaction, which that one, answered, never let through: nothing happened. Either now pats, once for one click.
     */
    public static final int PAT=44;
    static final String PAT_UNTIL="HouseReadPatUntil";
    /** Whether the dog is being patted. */
    public static boolean petting(Wolf w){return w.level().getGameTime()<w.getPersistentData().getLong(PAT_UNTIL);}
    private static void pat(ServerPlayer p,Wolf w){
        var l=p.serverLevel();long now=l.getGameTime();var data=w.getPersistentData();
        // One pat at a time, and a moment between: both halves of one click, or a held button, are one pat.
        if(now<data.getLong(PAT_UNTIL)+4)return;
        data.putLong(PAT_UNTIL,now+PAT);
        face(w,p.position());
        heard(p,SoundEvents.WOLF_PANT,w.blockPosition(),.6f,1.2f);
        l.sendParticles(net.minecraft.core.particles.ParticleTypes.HEART,w.getX(),w.getY()+w.getBbHeight()+.2,w.getZ(),2,.2,.1,.2,0);
        for(var viewer:l.players())if(viewer.distanceToSqr(w)<4096)
            io.github.knaitoe.theoldesthouse.network.HousePackets.send(viewer,new io.github.knaitoe.theoldesthouse.network.PettingPayload(p.getId(),w.getId(),PAT));
        var own=HouseReadSites.state(p.server,p.getUUID());var visit=own.getCompound(HouseReadSites.Room.PORCH.key());
        HouseReadSites.remember(visit,"Petted","petted the dog");own.put(HouseReadSites.Room.PORCH.key(),visit);HouseReadSites.save(p.server,p.getUUID(),own);
    }
    // Answered with no swing of the arm: the pat is the hand's motion.
    @SubscribeEvent public static void pet(PlayerInteractEvent.EntityInteract e){
        if(!porchDog(e.getTarget()))return;e.setCanceled(true);e.setCancellationResult(net.minecraft.world.InteractionResult.CONSUME);
        if(!e.getLevel().isClientSide&&e.getHand()==net.minecraft.world.InteractionHand.MAIN_HAND&&e.getEntity() instanceof ServerPlayer p)pat(p,(Wolf)e.getTarget());
    }
    @SubscribeEvent public static void petSpecific(PlayerInteractEvent.EntityInteractSpecific e){
        if(!porchDog(e.getTarget()))return;e.setCanceled(true);e.setCancellationResult(net.minecraft.world.InteractionResult.CONSUME);
        if(!e.getLevel().isClientSide&&e.getHand()==net.minecraft.world.InteractionHand.MAIN_HAND&&e.getEntity() instanceof ServerPlayer p)pat(p,(Wolf)e.getTarget());
    }
    @SubscribeEvent public static void harm(AttackEntityEvent e){if(porchDog(e.getTarget()))e.setCanceled(true);}

    /**
     * 0.4.769: the porch's own objects. The supper on the table is eaten a bite at a time (the owner's note: "actual edible food at
     * the table"), and the dog's ball is picked up off the grass. False for anything else, which HouseReadSites goes on to handle.
     */
    static boolean use(ServerPlayer p,BlockPos b,BlockPos at,HouseReadPropBlock.Part part){
        if(part==HouseReadPropBlock.Part.SUPPER){eat(p,at);return true;}
        if(part==HouseReadPropBlock.Part.WALL_CLOCK){p.displayClientMessage(Component.literal("The kitchen clock says about half past six."),true);return true;}
        if(part==HouseReadPropBlock.Part.BALL){
            p.serverLevel().setBlock(at,Blocks.AIR.defaultBlockState(),Block.UPDATE_ALL);
            HouseReadMoments.borrow(p,HouseReadSites.Room.PORCH,new ItemStack(HouseReadRegistry.BALL.get()),false);
            heard(p,SoundEvents.ITEM_PICKUP,at,.4f,1.3f);HouseReadSites.act(p,HouseReadSites.Room.PORCH,"picked up the dog's ball");return true;
        }
        return false;
    }
    /** Bites to a plate, half of them to half eaten; and the least time between two. */
    public static final int BITES=4,BITE_TICKS=16;
    private static void eat(ServerPlayer p,BlockPos at){
        var l=p.serverLevel();var s=l.getBlockState(at);
        if(s.getValue(HouseReadPropBlock.TURNED)){p.displayClientMessage(Component.literal("The plate is clean."),true);return;}
        var own=HouseReadSites.state(p.server,p.getUUID());var t=own.getCompound(HouseReadSites.Room.PORCH.key());int age=t.getInt("Age");
        if(t.contains("BiteAt")&&age>=t.getInt("BiteAt")&&age-t.getInt("BiteAt")<BITE_TICKS)return;
        int bites=t.getInt("Bites")+1;t.putInt("Bites",bites);t.putInt("BiteAt",age);
        p.getFoodData().eat(3,.6f);
        heard(p,SoundEvents.GENERIC_EAT,p.blockPosition(),.6f,.9f+l.random.nextFloat()*.2f);
        var mouth=p.getEyePosition().add(p.getLookAngle().scale(.3)).subtract(0,.15,0);
        l.sendParticles(p,new net.minecraft.core.particles.ItemParticleOption(net.minecraft.core.particles.ParticleTypes.ITEM,new ItemStack(net.minecraft.world.item.Items.COOKED_BEEF)),false,mouth.x,mouth.y,mouth.z,6,.08,.05,.08,.04);
        if(bites>=BITES){l.setBlock(at,s.setValue(HouseReadPropBlock.TURNED,true).setValue(HouseReadPropBlock.WRITING,false),Block.UPDATE_CLIENTS);t.putInt("AteAt",age);}
        else if(bites>=BITES/2&&!s.getValue(HouseReadPropBlock.WRITING))l.setBlock(at,s.setValue(HouseReadPropBlock.WRITING,true),Block.UPDATE_CLIENTS);
        own.put(HouseReadSites.Room.PORCH.key(),t);HouseReadSites.save(p.server,p.getUUID(),own);
        HouseReadSites.act(p,HouseReadSites.Room.PORCH,bites>=BITES?"ate everything on the plate":"ate some of the supper");
    }
    /** 0.4.769: the ball thrown from the reader's hand; only they can pick it up again, and the dog goes after it. */
    public static boolean toss(ServerPlayer p,ItemStack ball){
        if(HouseReadSites.inside(p)!=HouseReadSites.Room.PORCH||!HouseReadSites.loan(ball,p.getUUID()))return false;
        var l=p.serverLevel();var eye=p.getEyePosition();var look=p.getLookAngle();
        var e=new ItemEntity(l,eye.x+look.x*.4,eye.y-.2,eye.z+look.z*.4,ball.copyWithCount(1));
        e.setDeltaMovement(look.scale(.75).add(0,.18,0));e.setPickUpDelay(30);e.setTarget(p.getUUID());
        if(!l.addFreshEntity(e))return false;
        heard(p,SoundEvents.SNOWBALL_THROW,p.blockPosition(),.4f,.7f);HouseReadSites.act(p,HouseReadSites.Room.PORCH,"threw the ball for the dog");
        return true;
    }
    /** Somewhere for the ball: on the grass, thrown, in the dog's mouth or in the reader's things. If it is none of those (it lay
     *  where the dog would not go until it was gone), it is back on the grass where it started. */
    private static void keepBall(ServerPlayer p,BlockPos b,CompoundTag t){
        var l=p.serverLevel();var at=b.offset(BALL_AT);if(l.getBlockState(at).is(HouseReadRegistry.FITTING.get())||!NavigationAids.isClear(l.getBlockState(at)))return;
        var w=dog(p,t);if(w!=null&&!w.getMainHandItem().isEmpty())return;
        if(!l.getEntitiesOfClass(ItemEntity.class,HouseReadRooms.bounds(b,HouseReadSites.Room.PORCH),e->e.getItem().is(HouseReadRegistry.BALL.get())).isEmpty())return;
        for(int i=0;i<p.getInventory().getContainerSize();i++)if(p.getInventory().getItem(i).is(HouseReadRegistry.BALL.get()))return;
        if(p.containerMenu.getCarried().is(HouseReadRegistry.BALL.get()))return;
        put(l,b,BALL_AT,HouseReadRooms.part(HouseReadPropBlock.Part.BALL));
    }
    /** 0.4.769: on leaving, the ball comes out of the dog's mouth and goes back on the grass. */
    static void left(ServerPlayer p,CompoundTag t){
        var l=p.server.getLevel(HouseReadSites.Room.PORCH.dimension());var b=HouseReadSites.stood(p.server,p.getUUID(),HouseReadSites.Room.PORCH);if(l==null||b==null)return;
        if(t.hasUUID("Dog")&&l.getEntity(t.getUUID("Dog")) instanceof Wolf w)w.setItemSlot(EquipmentSlot.MAINHAND,ItemStack.EMPTY);
        for(var e:l.getEntitiesOfClass(ItemEntity.class,HouseReadRooms.bounds(b,HouseReadSites.Room.PORCH),e->e.getItem().is(HouseReadRegistry.BALL.get())))e.discard();
        if(NavigationAids.isClear(l.getBlockState(b.offset(BALL_AT))))put(l,b,BALL_AT,HouseReadRooms.part(HouseReadPropBlock.Part.BALL));
    }

    /** The mailbox's letter, on the action bar. */
    static void letter(ServerPlayer p){p.displayClientMessage(Component.literal(LETTER).withStyle(ChatFormatting.GRAY,ChatFormatting.ITALIC),true);}
}
