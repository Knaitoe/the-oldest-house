package io.github.knaitoe.theoldesthouse.labyrinth;

import io.github.knaitoe.theoldesthouse.TheOldestHouse;
import io.github.knaitoe.theoldesthouse.house.HouseSavedData;
import java.util.*;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.BlockParticleOption;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.LongTag;
import net.minecraft.nbt.Tag;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.LanternBlock;
import net.minecraft.world.level.block.SlabBlock;
import net.minecraft.world.level.block.state.properties.SlabType;
import net.minecraft.world.phys.Vec3;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.player.PlayerInteractEvent;

/**
 * 0.4.805, the Rainward Fence (docs/design/specs/2026-12-07-new-halls-and-hazards-design.md, 3). The owner: "Wind drives rain
 * through a line of fences. Something heavy moves through the vegetation whenever the gusts rise. Players advance between solid
 * windbreaks, using flattened grass and rattling wire to judge its approach. The shelter ahead must remain visible."
 *
 * <p>A yard field crossed by five lines of wire ({@link #LINES}), long grass between them, board windbreaks standing in each line
 * ({@link #WINDBREAKS}), and at the far end a lit lean-to with the onward door in its back wall, seen from the gate over everything.
 * It rains throughout. Calm and gust alternate on the hall's clock: the wind rises and the wire sings {@link #WARN} ahead, then a gust
 * of {@link #GUST} pushes any reader in the open back toward the gate; one in the lee of a windbreak is not pushed. During a gust
 * something heavy, never seen, moves through the grass a cell every {@link #STEP} ticks, curving toward the nearest reader in the open,
 * or first toward a line a reader has shaken. The grass it goes through lies flat through the next calm and stands up again when the
 * gust after it ends; wire it brushes rattles and sheds water. If it reaches a reader in the open it knocks them down, back to the last
 * windbreak they stood behind, for two hearts and never the last. A reader behind a windbreak is never reached. All of it is the
 * hazard's room tag (HallwayHazards), shared by every reader in the field.
 */
@EventBusSubscriber(modid=TheOldestHouse.MOD_ID)
public final class RainwardFence {
    private RainwardFence(){}
    public static final LabyrinthPlace PLACE=LabyrinthPlace.RAINWARD_FENCE;
    public static final int WEST=-10,EAST=10,NEAR=-3,SHELTER=-40,BACK=-46;
    public static final int[] LINES={-8,-15,-22,-29,-36};
    /** Each windbreak: its line's index and the west end of its three boards. None covers x 0, so the shelter is seen from the gate. */
    public static final int[][] WINDBREAKS={{0,-8},{0,2},{1,-5},{1,5},{2,-9},{2,-4},{2,4},{3,-6},{3,2},{4,-8},{4,2},{4,6}};
    /** Ticks of warning, of gust, of calm at least and at most; ticks to a step of the heavy thing; push of a gust; its blow; its reach. */
    public static final int WARN=30,GUST=80,CALM_MIN=160,CALM_MAX=280,STEP=3,BLOW=4,AWAY=200;
    public static final double PUSH=.06,REACH=1.3;
    public static final int CALM=0,WARNING=1,GUSTING=2;
    public static final int[] START={-9,-11};

    public static boolean windbreak(int x,int z){for(var w:WINDBREAKS)if(LINES[w[0]]==z&&x>=w[1]&&x<=w[1]+2)return true;return false;}
    public static boolean gap(int x,int z){for(var w:WINDBREAKS)if(LINES[w[0]]==z&&x==w[1]+3)return true;return false;}
    public static int line(int z){for(int i=0;i<LINES.length;i++)if(LINES[i]==z)return i;return -1;}
    /** The windbreak a body at (x, z), relative to the field, is in the lee of, or -1. */
    public static int lee(double x,double z){
        for(int i=0;i<WINDBREAKS.length;i++){var w=WINDBREAKS[i];int l=LINES[w[0]];
            if(x>=w[1]-.2&&x<=w[1]+3.2&&z>=l+1&&z<=l+3.5)return i;}
        return -1;
    }
    /** Out in the field with nothing between them and the wind. */
    public static boolean open(BlockPos b,ServerPlayer p){
        double x=p.getX()-b.getX(),z=p.getZ()-b.getZ();
        return !p.isSpectator()&&z<NEAR&&z>SHELTER+.5&&lee(x,z)<0;
    }
    public static int phase(CompoundTag room){return room.getInt("Phase");}
    /** What the weather last gave this reader where they stood: calm, rising_open, rising_lee, gust_open or gust_lee. */
    public static String cue(CompoundTag room,ServerPlayer p){return room.getString("Cue"+p.getUUID());}
    public static int[] thing(CompoundTag room){return room.contains("TX")?new int[]{room.getInt("TX"),room.getInt("TZ")}:START.clone();}
    public static int lure(CompoundTag room){return room.contains("Lure")?room.getInt("Lure"):-1;}

    // ---- the field ----

    public static void build(ServerLevel l,BlockPos b){
        var r=PLACE.room();
        HallwayVariants.box(l,b,r.minX(),-3,r.minZ(),r.maxX(),-2,0,Blocks.DIRT.defaultBlockState());
        HallwayVariants.box(l,b,r.minX(),-1,r.minZ(),r.maxX(),-1,0,Blocks.GRASS_BLOCK.defaultBlockState());
        HallwayVariants.box(l,b,r.minX(),0,r.minZ(),r.maxX(),r.maxY(),0,HallwayVariants.air());
        var leaves=Blocks.SPRUCE_LEAVES.defaultBlockState().setValue(net.minecraft.world.level.block.LeavesBlock.PERSISTENT,true);
        for(int x=r.minX();x<=r.maxX();x++)for(int z=r.minZ();z<=0;z++)if(x<WEST||x>EAST||z<BACK||z>-2)HallwayVariants.box(l,b,x,0,z,x,9,z,leaves);
        var gravel=PuzzleRegistry.yardMaterial("wet_gravel").defaultBlockState();
        // The gate, cut through the hedge.
        HallwayVariants.box(l,b,-1,0,-2,1,3,0,HallwayVariants.air());HallwayVariants.box(l,b,-1,-1,-3,1,-1,0,gravel);
        // The lines: posts, wire, the gaps laid back, and the boards.
        var boards=Blocks.SPRUCE_PLANKS.defaultBlockState();
        for(int z:LINES)for(int x=WEST;x<=EAST;x++){
            if(windbreak(x,z)){HallwayVariants.box(l,b,x,0,z,x,1,z,boards);continue;}
            int stage=gap(x,z)?3:Math.floorMod(x,3)==0?0:1;
            HallwayVariants.set(l,b,x,0,z,TheListBlock.of(TheListBlock.Kind.PASTURE,Direction.NORTH,stage));
        }
        // The long grass between the lines.
        for(int z=NEAR;z>SHELTER;z--){if(line(z)>=0)continue;for(int x=WEST;x<=EAST;x++)if(Math.floorMod(x*7+z*13,9)!=0)HallwayVariants.set(l,b,x,0,z,grass());}
        // The shelter: a lean-to of boards, lit, its back wall the hedge's, the door in it.
        HallwayVariants.box(l,b,-4,-1,BACK,4,-1,SHELTER,gravel);
        HallwayVariants.box(l,b,-4,0,BACK,4,4,SHELTER,HallwayVariants.air());
        HallwayVariants.box(l,b,-4,0,BACK,4,3,BACK,boards);HallwayVariants.box(l,b,-1,0,BACK,1,2,BACK,HallwayVariants.air());
        for(int x:new int[]{-4,4})HallwayVariants.box(l,b,x,0,BACK,x,2,SHELTER-2,boards);
        for(int x:new int[]{-4,4})HallwayVariants.box(l,b,x,0,SHELTER,x,2,SHELTER,Blocks.SPRUCE_FENCE.defaultBlockState());
        var slab=Blocks.SPRUCE_SLAB.defaultBlockState();
        HallwayVariants.box(l,b,-5,3,SHELTER,5,3,SHELTER-2,slab.setValue(SlabBlock.TYPE,SlabType.TOP));
        HallwayVariants.box(l,b,-5,4,SHELTER-3,5,4,BACK,slab.setValue(SlabBlock.TYPE,SlabType.BOTTOM));
        HallwayVariants.box(l,b,-5,3,SHELTER-3,5,3,BACK,boards);
        // 0.4.826: the beam the lantern hangs from; it had hung from the roof's upper half slabs, half a block under them.
        HallwayVariants.box(l,b,-4,3,SHELTER-2,4,3,SHELTER-2,boards);
        HallwayVariants.set(l,b,0,2,SHELTER-2,Blocks.LANTERN.defaultBlockState().setValue(LanternBlock.HANGING,true));
        HallwayVariants.box(l,b,3,0,SHELTER+1,3,3,SHELTER+1,Blocks.SPRUCE_FENCE.defaultBlockState());
        HallwayVariants.set(l,b,3,4,SHELTER+1,Blocks.LANTERN.defaultBlockState());
        HallwayVariants.set(l,b,-3,0,BACK+1,Blocks.BARREL.defaultBlockState());
    }
    static net.minecraft.world.level.block.state.BlockState grass(){return YardBlock.of(YardBlock.Kind.GRASS,Direction.NORTH,0);}
    static net.minecraft.world.level.block.state.BlockState flat(){return YardBlock.of(YardBlock.Kind.TRAMPLED,Direction.NORTH,0);}
    static void save(ServerLevel l,BlockPos b,CompoundTag room){LabyrinthData.get(l.getServer()).setStateEntry(HallwayHazards.STATE,Long.toString(b.asLong()),room);}

    // ---- shaking a line ----

    @SubscribeEvent public static void shaken(PlayerInteractEvent.RightClickBlock e){
        if(e.getHand()!=InteractionHand.MAIN_HAND||!(e.getEntity() instanceof ServerPlayer p)||!(p.level() instanceof ServerLevel l))return;
        var origin=HouseSavedData.get(l.getServer()).houseOrigin();if(origin==null||!l.dimension().equals(NovelRooms.dimension(PLACE)))return;
        var b=LabyrinthPlaces.base(origin,PLACE);if(b==null)return;
        var at=e.getPos();int x=at.getX()-b.getX(),z=at.getZ()-b.getZ(),i=line(z);
        if(i<0||x<WEST||x>EAST||at.getY()!=b.getY()||windbreak(x,z))return;
        var room=HallwayHazards.state(l,b);shake(l,b,room,i,x);save(l,b,room);
        p.swing(InteractionHand.MAIN_HAND,true);e.setCanceled(true);e.setCancellationResult(InteractionResult.CONSUME);
    }
    /** A reader shakes a line: it rattles along its length, and at the next gust the heavy thing goes there first. */
    public static void shake(ServerLevel l,BlockPos b,CompoundTag room,int line,int x){
        room.putInt("Lure",line);room.putInt("LureX",x);rattle(l,b,x,LINES[line],1F);
    }
    static void rattle(ServerLevel l,BlockPos b,int x,int z,float loud){
        l.playSound(null,b.getX()+x+.5,b.getY()+.8,b.getZ()+z+.5,SoundEvents.CHAIN_HIT,SoundSource.BLOCKS,loud,.7F);
        l.playSound(null,b.getX()+x+.5,b.getY()+.8,b.getZ()+z+.5,SoundEvents.CHAIN_STEP,SoundSource.BLOCKS,loud*.8F,.9F);
        l.sendParticles(ParticleTypes.FALLING_WATER,b.getX()+x+.5,b.getY()+1,b.getZ()+z+.5,14,2.5,.3,.1,0);
    }

    // ---- each tick ----

    public static void tick(ServerLevel l,BlockPos b,CompoundTag room,long clock,List<ServerPlayer> readers){
        long now=l.getGameTime();
        if(room.contains("Seen")&&now-room.getLong("Seen")>AWAY)reset(l,b,room,clock);
        room.putLong("Seen",now);
        if(!room.contains("Until"))room.putLong("Until",clock+CALM_MIN);
        for(var p:readers){int k=lee(p.getX()-b.getX(),p.getZ()-b.getZ());if(k>=0)room.putInt("Lee"+p.getUUID(),k);}
        weather(l,b,room,clock,readers);
        if(phase(room)==GUSTING){
            for(var p:readers)if(open(b,p))Carry.wind(p,new Vec3(0,0,PUSH),1);
            if(clock%STEP==0)move(l,b,room,readers);
            reach(l,b,room,readers);
        }
        if(clock%4==0)for(var p:readers)feel(l,b,room,p);
    }
    /** RF-04: what the weather does where one reader stands, so calm, the rising wind and the gust read apart, and in the wind, being
     * out in it reads apart from being behind boards or under the lean-to. Each reader is sent their own particles, so no reader's
     * weather is decided by where another stands. */
    /** A sound for one reader alone, so a reader behind boards and one in the open each hear their own wind. */
    static void hear(ServerLevel l,ServerPlayer p,net.minecraft.core.Holder<net.minecraft.sounds.SoundEvent> s,SoundSource src,double z,double up,float vol,float pitch){
        p.connection.send(new net.minecraft.network.protocol.game.ClientboundSoundPacket(s,src,p.getX(),p.getY()+up,z,vol,pitch,l.random.nextLong()));
    }
    static void feel(ServerLevel l,BlockPos b,CompoundTag room,ServerPlayer p){
        int phase=phase(room);boolean out=open(b,p);
        String cue=phase==CALM?"calm":(phase==WARNING?"rising_":"gust_")+(out?"open":"lee");
        room.putString("Cue"+p.getUUID(),cue);
        double x=p.getX(),y=p.getY(),z=p.getZ();
        // The rain, driven toward the gate: light in the calm, heavier as the wind rises, sheeting in a gust unless boards break it.
        int rain=switch(cue){case "calm"->12;case "rising_open","rising_lee"->22;case "gust_open"->48;default->20;};
        l.sendParticles(p,ParticleTypes.FALLING_WATER,true,x,y+3.5,z-3,rain,6,1.5,6,0);
        var grass=new BlockParticleOption(ParticleTypes.BLOCK,Blocks.SHORT_GRASS.defaultBlockState());
        var leaves=new BlockParticleOption(ParticleTypes.BLOCK,Blocks.OAK_LEAVES.defaultBlockState());
        switch(cue){
            // The grass starts to lean and bits of it lift and go downwind, toward the gate.
            case "rising_open"->{for(int i=0;i<5;i++)l.sendParticles(p,grass,false,x+(l.random.nextDouble()-.5)*6,y+.2,z-2+(l.random.nextDouble()-.5)*4,0,0,.08,.35,1);}
            case "rising_lee"->{for(int i=0;i<2;i++)l.sendParticles(p,grass,false,x+(l.random.nextDouble()-.5)*6,y+.6,z-3,0,0,.02,.25,1);}
            // In the open, leaves and torn grass go past at head height; behind boards they go over the top.
            case "gust_open"->{for(int i=0;i<8;i++)l.sendParticles(p,i%2==0?leaves:grass,false,x+(l.random.nextDouble()-.5)*5,y+.5+l.random.nextDouble()*1.5,z-3,0,0,.03,.9,1);
                l.sendParticles(p,ParticleTypes.CLOUD,false,x,y+1,z-2,0,0,0,.5,1);}
            case "gust_lee"->{for(int i=0;i<4;i++)l.sendParticles(p,leaves,false,x+(l.random.nextDouble()-.5)*4,y+2.6,z-2,0,0,.02,.8,1);}
            default->{}
        }
    }
    /** Calm, then the wind rising and the wire singing, then the gust, then calm again for a while that is never the same twice. */
    public static void weather(ServerLevel l,BlockPos b,CompoundTag room,long clock,List<ServerPlayer> readers){
        int phase=phase(room);
        if(clock<room.getLong("Until")){
            // The wire sings louder and higher as the warning runs on.
            if(phase==WARNING&&clock%8==0){float up=1F-(room.getLong("Until")-clock)/(float)WARN;
                for(int z:LINES)l.playSound(null,b.getX()+.5,b.getY()+1,b.getZ()+z+.5,PuzzleRegistry.HUM.get(),SoundSource.BLOCKS,.45F+.4F*up,1.6F+.3F*up);}
            // The gust: full in the open; behind boards, a muffled roar over the top and the boards knocking.
            if(phase==GUSTING&&clock%20==0)for(var p:readers){
                if(open(b,p))hear(l,p,PuzzleRegistry.YARD_WIND,SoundSource.WEATHER,p.getZ()-6,2,1.4F,.8F);
                else{hear(l,p,PuzzleRegistry.YARD_WIND,SoundSource.WEATHER,p.getZ()-6,4,.6F,.55F);
                    hear(l,p,net.minecraft.core.Holder.direct(SoundEvents.WOOD_HIT),SoundSource.BLOCKS,p.getZ()-1,1,.5F,.7F);}}
            return;
        }
        switch(phase){
            case CALM->{room.putInt("Phase",WARNING);room.putLong("Until",clock+WARN);
                for(var p:readers)l.playSound(null,p.getX(),p.getY()+2,p.getZ()-8,PuzzleRegistry.YARD_WIND.get(),SoundSource.WEATHER,1F,.6F);}
            case WARNING->{room.putInt("Phase",GUSTING);room.putLong("Until",clock+GUST);room.putInt("Gusts",room.getInt("Gusts")+1);}
            default->{room.putInt("Phase",CALM);room.putLong("Until",clock+CALM_MIN+l.random.nextInt(CALM_MAX-CALM_MIN+1));
                // The grass from the gust before last stands up again; the one just gone stays down.
                var old=room.getList("Old",Tag.TAG_LONG).copy();old.removeAll(room.getList("Trail",Tag.TAG_LONG));
                stand(l,b,old);room.put("Old",room.getList("Trail",Tag.TAG_LONG));room.remove("Trail");}
        }
    }
    private static void stand(ServerLevel l,BlockPos b,net.minecraft.nbt.ListTag cells){
        for(var t:cells){var at=b.offset(BlockPos.of(((LongTag)t).getAsLong()));if(YardBlock.is(l.getBlockState(at),YardBlock.Kind.TRAMPLED))l.setBlock(at,grass(),Block.UPDATE_CLIENTS);}
    }
    /** Where it heads: a shaken line first, then the nearest reader in the open; with nobody in the open, it stays down. */
    public static int[] target(BlockPos b,CompoundTag room,List<ServerPlayer> readers){
        int[] at=thing(room);int lure=lure(room);
        if(lure>=0){int lx=room.getInt("LureX"),lz=LINES[lure]+1;if(Math.abs(at[0]-lx)+Math.abs(at[1]-lz)>1)return new int[]{lx,lz};room.remove("Lure");}
        ServerPlayer near=null;double best=Double.MAX_VALUE;
        for(var p:readers)if(open(b,p)){double d=Math.pow(p.getX()-b.getX()-at[0]-.5,2)+Math.pow(p.getZ()-b.getZ()-at[1]-.5,2);if(d<best){best=d;near=p;}}
        return near==null?null:new int[]{near.getBlockX()-b.getX(),near.getBlockZ()-b.getZ()};
    }
    /** The first cell of the shortest way through the field from {@code at} to {@code to}, round the boards; null if there is none. */
    static int[] round(int[] at,int[] to){
        int w=EAST-WEST+1,h=NEAR-SHELTER;var from=new int[w*h];java.util.Arrays.fill(from,-1);var todo=new ArrayDeque<Integer>();
        java.util.function.IntBinaryOperator id=(x,z)->(x-WEST)*h+(NEAR-z);int start=id.applyAsInt(at[0],at[1]);if(start<0||start>=from.length)return null;
        from[start]=start;todo.add(start);int goal=-1;
        while(!todo.isEmpty()){int c=todo.poll(),cx=c/h+WEST,cz=NEAR-c%h;
            if(Math.abs(cx-to[0])+Math.abs(cz-to[1])<=1){goal=c;break;}
            for(int[] d:new int[][]{{1,0},{-1,0},{0,1},{0,-1}}){int nx=cx+d[0],nz=cz+d[1];
                if(nx<WEST||nx>EAST||nz>NEAR||nz<=SHELTER||windbreak(nx,nz))continue;int n=id.applyAsInt(nx,nz);if(from[n]>=0)continue;from[n]=c;todo.add(n);}}
        if(goal<0||goal==start)return null;
        int c=goal;while(from[c]!=start)c=from[c];
        return new int[]{c/h+WEST,NEAR-c%h};
    }
    /** A cell toward its target, the long way first and every third step the short way, so its track curves; never through boards. */
    public static void move(ServerLevel l,BlockPos b,CompoundTag room,List<ServerPlayer> readers){
        var to=target(b,room,readers);if(to==null)return;
        int[] at=thing(room);int dx=Integer.signum(to[0]-at[0]),dz=Integer.signum(to[1]-at[1]);if(dx==0&&dz==0)return;
        int n=room.getInt("Steps")+1;room.putInt("Steps",n);
        boolean alongX=Math.abs(to[0]-at[0])>Math.abs(to[1]-at[1]);if(n%3==0&&dx!=0&&dz!=0)alongX=!alongX;
        int nx=at[0]+(alongX?dx:0),nz=at[1]+(alongX?0:dz);
        // Boards in its way: it finds a way round through the field rather than stopping at them, or turning back and forth before them.
        if(windbreak(nx,nz)){var step=round(at,to);if(step==null)return;nx=step[0];nz=step[1];}
        else if(nx<WEST||nx>EAST){nx=at[0]+(alongX?0:dx);nz=at[1]+(alongX?dz:0);if(nx==at[0]&&nz==at[1]||windbreak(nx,nz))return;}
        if(nz>NEAR||nz<=SHELTER)return;
        room.putInt("TX",nx);room.putInt("TZ",nz);
        var cell=b.offset(nx,0,nz);
        var bs=l.getBlockState(cell);
        if(YardBlock.is(bs,YardBlock.Kind.GRASS)||YardBlock.is(bs,YardBlock.Kind.TRAMPLED)){
            if(YardBlock.is(bs,YardBlock.Kind.GRASS))l.setBlock(cell,flat(),Block.UPDATE_CLIENTS);
            var trail=room.getList("Trail",Tag.TAG_LONG);var tag=LongTag.valueOf(new BlockPos(nx,0,nz).asLong());if(!trail.contains(tag))trail.add(tag);room.put("Trail",trail);
        }
        l.playSound(null,cell,SoundEvents.GRASS_BREAK,SoundSource.HOSTILE,1F,.45F);
        if(n%4==0)l.playSound(null,cell,PuzzleRegistry.YARD_FOLLOW.get(),SoundSource.HOSTILE,.9F,.6F);
        if(line(nz)>=0||line(nz-1)>=0||line(nz+1)>=0){int z=line(nz)>=0?nz:line(nz-1)>=0?nz-1:nz+1;rattle(l,b,nx,z,.9F);}
    }
    /** It knocks down a reader in the open it has reached, back to the last windbreak they stood behind. */
    public static void reach(ServerLevel l,BlockPos b,CompoundTag room,List<ServerPlayer> readers){
        int[] at=thing(room);
        for(var p:readers){
            // Down once a gust: whoever it has knocked down it leaves until the next.
            if(!open(b,p)||room.getInt("Down"+p.getUUID())==room.getInt("Gusts")+1)continue;
            double dx=p.getX()-b.getX()-at[0]-.5,dz=p.getZ()-b.getZ()-at[1]-.5;if(dx*dx+dz*dz>REACH*REACH)continue;
            knocked(l,b,room,p);
        }
    }
    public static void knocked(ServerLevel l,BlockPos b,CompoundTag room,ServerPlayer p){
        if(p.getHealth()>1F)p.hurt(l.damageSources().generic(),Math.min(BLOW,p.getHealth()-1F));
        room.putInt("Down"+p.getUUID(),room.getInt("Gusts")+1);
        // Back behind the windbreak they last stood behind, if that is a windbreak of this field and there is room there; else to the gate.
        String key="Lee"+p.getUUID();double x=.5,z=-1.5;int k=room.contains(key)?room.getInt(key):-1;
        if(k>=0&&k<WINDBREAKS.length){var w=WINDBREAKS[k];double wx=w[1]+1.5,wz=LINES[w[0]]+1.6;
            var box=p.getBoundingBox().move(b.getX()+wx-p.getX(),b.getY()-p.getY(),b.getZ()+wz-p.getZ());
            if(l.noCollision(p,box)){x=wx;z=wz;}}
        p.teleportTo(l,b.getX()+x,b.getY(),b.getZ()+z,p.getYRot(),p.getXRot());p.setDeltaMovement(0,0,0);p.hurtMarked=true;
        p.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN,40,3,false,false,false));
        l.playSound(null,p.getX(),p.getY(),p.getZ(),SoundEvents.PLAYER_ATTACK_KNOCKBACK,SoundSource.HOSTILE,1F,.5F);
        l.playSound(null,p.getX(),p.getY(),p.getZ(),SoundEvents.GRASS_BREAK,SoundSource.HOSTILE,1F,.4F);
        p.displayClientMessage(Component.literal("Something heavy comes out of the grass and you are down."),true);
    }
    /** The field put right once it has been empty a while: the grass up, the heavy thing back where it starts, calm. */
    public static void reset(ServerLevel l,BlockPos b,CompoundTag room,long clock){
        stand(l,b,room.getList("Old",Tag.TAG_LONG));stand(l,b,room.getList("Trail",Tag.TAG_LONG));
        for(var k:new ArrayList<>(room.getAllKeys()))if(!k.equals("Clock"))room.remove(k);
        room.putInt("Phase",CALM);room.putLong("Until",clock+CALM_MIN);
    }
}
