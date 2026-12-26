package io.github.knaitoe.theoldesthouse.gametest;

import io.github.knaitoe.theoldesthouse.TheOldestHouse;
import io.github.knaitoe.theoldesthouse.house.*;
import io.github.knaitoe.theoldesthouse.labyrinth.*;
import java.util.*;
import net.minecraft.core.BlockPos;
import net.minecraft.gametest.framework.*;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.Tag;
import net.minecraft.server.level.*;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.gametest.*;

/** 0.4.805, the Rainward Fence: the field, the gusts, the heavy thing in the grass, and a shaken line. */
@GameTestHolder(TheOldestHouse.MOD_ID+"_exploration") @PrefixGameTestTemplate(false)
public final class RainwardFenceTests {
    private RainwardFenceTests(){}
    private static final LabyrinthPlace P=LabyrinthPlace.RAINWARD_FENCE;
    private static final class Fixture implements AutoCloseable {
        final GameTestHelper h;final ServerLevel level;final BlockPos origin,base;final CompoundTag room=new CompoundTag();
        final HouseSavedData oldHouse;final LabyrinthData oldData;final NativeTestChunks chunks=new NativeTestChunks();final List<ServerPlayer> readers=new ArrayList<>();
        Fixture(GameTestHelper h,int at){
            this.h=h;origin=new BlockPos(at,80,at);var server=h.getLevel().getServer();level=HouseTestLevel.get(server,NovelRooms.dimension(P));
            oldHouse=HouseSavedData.get(server);oldData=LabyrinthData.get(server);
            var house=new HouseSavedData();house.markSpawned(origin);house.markInteriorInitialized();
            var store=server.overworld().getDataStorage();store.set("the_oldest_house",house);store.set("the_oldest_house_labyrinth",new LabyrinthData());
            base=LabyrinthPlaces.base(origin,P);var r=P.room();
            chunks.hold(level,new AABB(base.getX()+r.minX()-2,base.getY()+r.minY()-2,base.getZ()+r.minZ()-2,base.getX()+r.maxX()+3,base.getY()+r.maxY()+3,base.getZ()+18));
        }
        ServerPlayer reader(String name,double x,double z){var p=NativeTestPlayers.survival(h,name);readers.add(p);place(p,x,z);p.setNoGravity(true);
            p.hasChangedDimension();p.invulnerableTime=0;
            try{var f=ServerPlayer.class.getDeclaredField("spawnInvulnerableTime");f.setAccessible(true);f.setInt(p,0);}catch(ReflectiveOperationException e){throw new IllegalStateException(e);}
            return p;}
        void place(ServerPlayer p,double x,double z){p.teleportTo(level,base.getX()+x,base.getY(),base.getZ()+z,180,0);}
        void gust(){room.putInt("Phase",RainwardFence.GUSTING);room.putLong("Until",1_000_000L);}
        void run(Runnable r){h.startSequence().thenWaitUntil(()->h.assertTrue(chunks.ready(),"resident")).thenExecute(()->{try{HallwayVariants.build(level,base,P);r.run();}finally{close();}}).thenSucceed();}
        @Override public void close(){for(var p:readers)NativeTestPlayers.remove(p);chunks.close();var store=level.getServer().overworld().getDataStorage();store.set("the_oldest_house",oldHouse);store.set("the_oldest_house_labyrinth",oldData);}
    }

    /** "Players advance between solid windbreaks", "the shelter ahead must remain visible": five wire lines through long grass, each
     * with windbreaks and a way through, and the lit shelter seen from the gate. */
    @GameTest(template="empty",batch="rainward_field",timeoutTicks=2400)
    public static void theFieldAndTheShelter(GameTestHelper h){
        var f=new Fixture(h,153000);
        f.run(()->{
            h.assertTrue(HallwayVariants.yard(P)&&HallwayVariants.hazard(P)&&HallwayVariants.firstDepth(P)==6&&HallwayVariants.weight(P,6)==7
                &&TrialMarks.name(P).equals("the field the wind came across")&&NovelRooms.outside(P),"a yard hazard with its own mark");
            for(int i=0;i<RainwardFence.LINES.length;i++){int z=RainwardFence.LINES[i],breaks=0,gaps=0;
                for(int x=RainwardFence.WEST;x<=RainwardFence.EAST;x++){var s=f.level.getBlockState(f.base.offset(x,0,z));
                    if(RainwardFence.windbreak(x,z)){h.assertTrue(s.is(Blocks.SPRUCE_PLANKS)&&f.level.getBlockState(f.base.offset(x,1,z)).is(Blocks.SPRUCE_PLANKS),"boards two high");breaks++;}
                    else h.assertTrue(TheListBlock.is(s,TheListBlock.Kind.PASTURE),"wire along the line: "+x+","+z);
                    if(RainwardFence.gap(x,z))gaps++;
                    h.assertTrue(!(RainwardFence.windbreak(x,z)&&Math.abs(x)<=1),"no boards across the gate's view");}
                h.assertTrue(breaks>=6&&gaps>=2,"two or three windbreaks and a way through on line "+i);}
            int grass=0;for(int x=-10;x<=10;x++)if(YardBlock.is(f.level.getBlockState(f.base.offset(x,0,-12)),YardBlock.Kind.GRASS))grass++;
            h.assertTrue(grass>=15,"long grass between the lines: "+grass);
            var eye=new Vec3(f.base.getX()+.5,f.base.getY()+1.62,f.base.getZ()-2.5);var lamp=Vec3.atCenterOf(f.base.offset(3,4,RainwardFence.SHELTER+1));
            var hit=f.level.clip(new ClipContext(eye,lamp,ClipContext.Block.VISUAL,ClipContext.Fluid.NONE,net.minecraft.world.phys.shapes.CollisionContext.empty()));
            h.assertTrue(hit.getType()==HitResult.Type.MISS||hit.getBlockPos().equals(f.base.offset(3,4,RainwardFence.SHELTER+1)),"the shelter's lamp is seen from the gate: "+hit.getBlockPos().subtract(f.base));
            h.assertTrue(f.level.getBlockState(f.base.offset(3,4,RainwardFence.SHELTER+1)).is(Blocks.LANTERN),"and it is lit");
        });
    }

    /** RF-04, "the warning, the calm and the gust should each be told apart, and in the gust whether you are in the open or behind
     * something": each reader is given what the weather is doing where they stand, so the same moment reads differently in the open
     * and in the lee, and the shelter's lamp stays lit through it all. */
    @GameTest(template="empty",batch="rainward_cues",timeoutTicks=2400)
    public static void eachWeatherIsToldApart(GameTestHelper h){
        var f=new Fixture(h,171500);
        f.run(()->{
            var p=f.reader("cue_open",9.5,-38.5);var q=f.reader("cue_lee",-6.5,-6.5);var both=List.of(p,q);
            RainwardFence.tick(f.level,f.base,f.room,4,both);
            String calm=RainwardFence.cue(f.room,p);
            h.assertTrue(calm.equals("calm")&&RainwardFence.cue(f.room,q).equals("calm"),"in the calm only the rain: "+calm);
            f.room.putInt("Phase",RainwardFence.WARNING);f.room.putLong("Until",1_000_000L);
            RainwardFence.tick(f.level,f.base,f.room,8,both);
            String rOpen=RainwardFence.cue(f.room,p),rLee=RainwardFence.cue(f.room,q);
            h.assertTrue(rOpen.equals("rising_open")&&rLee.equals("rising_lee"),"the wind rising, out in it and behind boards: "+rOpen+" "+rLee);
            f.gust();
            RainwardFence.tick(f.level,f.base,f.room,12,both);
            String gOpen=RainwardFence.cue(f.room,p),gLee=RainwardFence.cue(f.room,q);
            h.assertTrue(gOpen.equals("gust_open")&&gLee.equals("gust_lee"),"the gust, out in it and behind boards: "+gOpen+" "+gLee);
            h.assertTrue(new HashSet<>(List.of(calm,rOpen,rLee,gOpen,gLee)).size()==5,"no two alike");
            h.assertTrue(f.level.getBlockState(f.base.offset(3,4,RainwardFence.SHELTER+1)).is(Blocks.LANTERN),"the shelter's lamp still lit");
        });
    }

    /** "Whenever the gusts rise": calm, the wind rising and the wire singing, then a gust that pushes a reader in the open back and not
     * one in the lee of a windbreak; then calm for a while. */
    @GameTest(template="empty",batch="rainward_gusts",timeoutTicks=2400)
    public static void theGustsPushTheOpenOnly(GameTestHelper h){
        var f=new Fixture(h,154000);
        f.run(()->{
            var p=f.reader("rain_open",9.5,-38.5);var q=f.reader("rain_lee",-6.5,-6.5);
            h.assertTrue(RainwardFence.open(f.base,p)&&!RainwardFence.open(f.base,q)&&RainwardFence.lee(-6.5,-6.5)==0,"one in the open, one behind boards");
            long clock=1;var both=List.of(p,q);
            for(;clock<=RainwardFence.CALM_MIN;clock++){RainwardFence.tick(f.level,f.base,f.room,clock,both);h.assertTrue(RainwardFence.phase(f.room)==RainwardFence.CALM,"calm first: "+clock);}
            RainwardFence.tick(f.level,f.base,f.room,++clock,both);h.assertTrue(RainwardFence.phase(f.room)==RainwardFence.WARNING,"then the wind rises");
            for(int t=0;t<RainwardFence.WARN-1;t++)RainwardFence.tick(f.level,f.base,f.room,++clock,both);
            p.setDeltaMovement(Vec3.ZERO);q.setDeltaMovement(Vec3.ZERO);
            RainwardFence.tick(f.level,f.base,f.room,++clock,both);
            h.assertTrue(RainwardFence.phase(f.room)==RainwardFence.GUSTING,"a second and a half later, the gust: "+RainwardFence.phase(f.room));
            RainwardFence.tick(f.level,f.base,f.room,++clock,both);
            h.assertTrue(p.getDeltaMovement().z>0&&q.getDeltaMovement().z==0,"the open reader is pushed back, the one in the lee is not: "+p.getDeltaMovement()+" "+q.getDeltaMovement());
            Carried.byTheirOwnSteps(h,p,"the gust");
            for(int t=0;t<RainwardFence.GUST;t++)RainwardFence.tick(f.level,f.base,f.room,++clock,both);
            long until=f.room.getLong("Until");
            h.assertTrue(RainwardFence.phase(f.room)==RainwardFence.CALM&&until-clock>=RainwardFence.CALM_MIN-1&&until-clock<=RainwardFence.CALM_MAX,"then calm again: "+(until-clock));
        });
    }

    /** "Something heavy moves through the vegetation", "flattened grass and rattling wire": during a gust it goes through the grass
     * toward the nearest reader in the open, laying it flat; the track stays through the next calm and stands up after the gust after;
     * a reader it reaches is knocked back to the last windbreak they stood behind, for two hearts and never the last; one behind boards
     * is never reached. */
    @GameTest(template="empty",batch="rainward_thing",timeoutTicks=2400)
    public static void theHeavyThingInTheGrass(GameTestHelper h){
        var f=new Fixture(h,155000);
        f.run(()->{
            var p=f.reader("rain_walker",.5,-18.5);p.setHealth(20F);
            f.room.putInt("Lee"+p.getUUID(),3);f.gust();
            var start=RainwardFence.thing(f.room);double d0=Math.hypot(start[0]-0,start[1]+19);
            for(int s=0;s<4;s++)RainwardFence.move(f.level,f.base,f.room,List.of(p));
            var at=RainwardFence.thing(f.room);
            h.assertTrue(Math.hypot(at[0],at[1]+19)<d0,"it comes toward the reader in the open: "+at[0]+","+at[1]);
            var trail=f.room.getList("Trail",Tag.TAG_LONG);
            h.assertTrue(!trail.isEmpty(),"it lays the grass flat");
            for(var t:trail)h.assertTrue(YardBlock.is(f.level.getBlockState(f.base.offset(BlockPos.of(((net.minecraft.nbt.LongTag)t).getAsLong()))),YardBlock.Kind.TRAMPLED),"flat where it went");
            long clock=10;
            for(int t=0;t<200&&p.getHealth()==20F;t++)RainwardFence.tick(f.level,f.base,f.room,clock++,List.of(p));
            h.assertTrue(p.getHealth()==20F-RainwardFence.BLOW,"two hearts: "+p.getHealth());
            var w=RainwardFence.WINDBREAKS[3];
            h.assertTrue(Math.abs(p.getX()-f.base.getX()-(w[1]+1.5))<.01&&Math.abs(p.getZ()-f.base.getZ()-(RainwardFence.LINES[w[0]]+1.6))<.01&&!RainwardFence.open(f.base,p),"down, back behind the last windbreak they stood behind");
            var track=f.room.getList("Trail",Tag.TAG_LONG).copy();
            f.room.putLong("Until",clock);RainwardFence.tick(f.level,f.base,f.room,clock++,List.of(p));
            h.assertTrue(RainwardFence.phase(f.room)==RainwardFence.CALM,"calm");
            for(var t:track)h.assertTrue(YardBlock.is(f.level.getBlockState(f.base.offset(BlockPos.of(((net.minecraft.nbt.LongTag)t).getAsLong()))),YardBlock.Kind.TRAMPLED),"the track stays flat through the calm");
            f.gust();f.room.putLong("Until",clock);RainwardFence.tick(f.level,f.base,f.room,clock++,List.of(p));
            for(var t:track)h.assertTrue(YardBlock.is(f.level.getBlockState(f.base.offset(BlockPos.of(((net.minecraft.nbt.LongTag)t).getAsLong()))),YardBlock.Kind.GRASS),"and stands up after the next gust");
            // Behind boards, never reached.
            f.gust();f.room.putInt("TX",w[1]+1);f.room.putInt("TZ",RainwardFence.LINES[w[0]]+1);
            RainwardFence.reach(f.level,f.base,f.room,List.of(p));h.assertTrue(p.getHealth()==20F-RainwardFence.BLOW,"a reader in the lee is never reached");
            p.setHealth(2F);p.invulnerableTime=0;RainwardFence.knocked(f.level,f.base,f.room,p);h.assertTrue(p.getHealth()==1F&&p.isAlive(),"never the last heart");
        });
    }

    /** "A reader can also shake a fence line": at the next gust the heavy thing goes there first, away from a reader in the open. */
    @GameTest(template="empty",batch="rainward_lure",timeoutTicks=2400)
    public static void aShakenLineDrawsIt(GameTestHelper h){
        var f=new Fixture(h,156000);
        f.run(()->{
            var p=f.reader("rain_bait",.5,-12.5);
            f.room.putInt("TX",0);f.room.putInt("TZ",-20);
            RainwardFence.shake(f.level,f.base,f.room,4,8);
            h.assertTrue(RainwardFence.lure(f.room)==4,"the line rattles, and is remembered");
            f.gust();for(int s=0;s<6;s++)RainwardFence.move(f.level,f.base,f.room,List.of(p));
            var at=RainwardFence.thing(f.room);
            h.assertTrue(at[1]<-20||at[0]>0,"it goes to the shaken line, not the reader: "+at[0]+","+at[1]);
            h.assertTrue(Math.abs(at[0]-8)+Math.abs(at[1]+35)<Math.abs(0-8)+Math.abs(-20+35),"nearer the line");
            for(int s=0;s<60;s++)RainwardFence.move(f.level,f.base,f.room,List.of(p));
            h.assertTrue(RainwardFence.lure(f.room)<0,"once there, the line is let go");
            var after=RainwardFence.thing(f.room);
            h.assertTrue(after[1]>-35,"and it turns toward the reader: "+after[0]+","+after[1]);
        });
    }

    /** It finds its way round boards in its way rather than stopping at them; grass it goes back over this gust stays down; a reader it
     * has knocked down is not knocked down again in the same gust, and a lee they no longer have sends them to the gate. */
    @GameTest(template="empty",batch="rainward_round",timeoutTicks=2400)
    public static void itGoesRoundTheBoardsAndKnocksDownOnce(GameTestHelper h){
        var f=new Fixture(h,159000);
        f.run(()->{
            var p=f.reader("rain_round",-2.5,-24.5);p.setHealth(20F);f.gust();
            f.room.putInt("TX",-3);f.room.putInt("TZ",-21);
            for(int s=0;s<20;s++)RainwardFence.move(f.level,f.base,f.room,List.of(p));
            var at=RainwardFence.thing(f.room);
            h.assertTrue(Math.abs(at[0]+3)+Math.abs(at[1]+25)<=1,"round the windbreak to the reader behind it: "+at[0]+","+at[1]);
            // Back over the last gust's track: that grass stays down.
            var x=f.base.offset(0,0,-13);f.level.setBlock(x,YardBlock.of(YardBlock.Kind.TRAMPLED,net.minecraft.core.Direction.NORTH,0),3);
            var old=new net.minecraft.nbt.ListTag();old.add(net.minecraft.nbt.LongTag.valueOf(new BlockPos(0,0,-13).asLong()));f.room.put("Old",old);f.room.remove("Trail");
            f.room.putInt("TX",0);f.room.putInt("TZ",-12);f.place(p,.5,-14.5);
            for(int s=0;s<2;s++)RainwardFence.move(f.level,f.base,f.room,List.of(p));
            f.room.putLong("Until",0);RainwardFence.weather(f.level,f.base,f.room,1,List.of(p));
            h.assertTrue(RainwardFence.phase(f.room)==RainwardFence.CALM&&YardBlock.is(f.level.getBlockState(x),YardBlock.Kind.TRAMPLED),"gone back over, it stays flat");
            // Down once a gust.
            f.gust();f.place(p,.5,-19.5);f.room.putInt("TX",0);f.room.putInt("TZ",-20);f.room.putInt("Lee"+p.getUUID(),99);
            RainwardFence.reach(f.level,f.base,f.room,List.of(p));
            h.assertTrue(p.getHealth()==20F-RainwardFence.BLOW&&Math.abs(p.getZ()-f.base.getZ()+1.5)<.01,"down, and with no windbreak of theirs, back at the gate: "+(p.getZ()-f.base.getZ()));
            f.place(p,.5,-19.5);p.invulnerableTime=0;RainwardFence.reach(f.level,f.base,f.room,List.of(p));
            h.assertTrue(p.getHealth()==20F-RainwardFence.BLOW,"not knocked down again in the same gust");
        });
    }
}
