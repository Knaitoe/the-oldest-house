package io.github.knaitoe.theoldesthouse.labyrinth;

import java.util.Arrays;
import javax.annotation.Nullable;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.protocol.game.ClientboundStopSoundPacket;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.HorizontalDirectionalBlock;

/**
 * 0.4.782, Further Down: what is behind the hall's apartment doors, heard through them, and how each answers a knock. Every beat is
 * timed off the room's own age, kept in the reader's visit, so it waits while they are away and goes on when they come back.
 */
public final class HouseReadHallDoors {
    private HouseReadHallDoors(){}
    private static final int F=Block.UPDATE_CLIENTS|Block.UPDATE_KNOWN_SHAPE;

    /** What carries through a flat's door now; null for nothing. The old woman's door carries nothing: her crying would be a voice. */
    public static @Nullable DoorSounds.Carry through(CompoundTag visit,HouseReadHall.Flat flat){
        return switch(flat){
            case KID->kidBusy(visit)?null:DoorSounds.Carry.BALL;
            // The music cuts dead at the knock; the dog leaves off for the door; the television and the tap go off a moment later.
            case MUSIC->knocked(visit,flat)?null:DoorSounds.Carry.MUSIC;
            case DOG->knocked(visit,flat)?null:DoorSounds.Carry.DOG;
            case TELEVISION->beat(visit,flat)>=1?null:DoorSounds.Carry.TELEVISION;
            case WATER->beat(visit,flat)>=5?null:DoorSounds.Carry.WATER;
            case WOMAN->null;
        };
    }
    static void knocked(ServerPlayer p,BlockPos b,CompoundTag visit,int age,HouseReadHall.Flat flat){
        if(flat==HouseReadHall.Flat.KID){kidKnocked(p,visit,age);return;}
        // Doors 2 to 5 answer their first knock only; later knocks sound, and nothing answers. From the knock, someone is looking out.
        if(flat==HouseReadHall.Flat.WOMAN||knocked(visit,flat))return;
        visit.putInt(key(flat)+"KnockedAt",age);turn(p.serverLevel(),b.offset(flat.foot().above()));
        var door=b.offset(flat.door);
        if(flat==HouseReadHall.Flat.MUSIC){stop(p,DoorSounds.Carry.MUSIC);HouseReadHall.heard(p,"hall_music_stop",door);}
        if(flat==HouseReadHall.Flat.DOG)stop(p,DoorSounds.Carry.DOG);
    }
    static void tick(ServerPlayer p,BlockPos b,CompoundTag visit,int age){
        kid(p,b,visit,age);
        dogBarks(p,b,visit,age);
        leaks(p,b,visit,age);
        for(var flat:ANSWERING){
            if(!knocked(visit,flat))continue;int since=age-visit.getInt(key(flat)+"KnockedAt"),beat=beat(visit,flat);var at=beats(flat);
            while(beat<at.length&&since>=at[beat]){answer(p,b,flat,beat);beat++;visit.putInt(key(flat)+"Beat",beat);}
        }
        // After the tap is turned, a slow leak, heard near the door.
        var water=HouseReadHall.Flat.WATER;
        if(beat(visit,water)>=beats(water).length&&age-visit.getInt("WaterKnockedAt")>=DRIPS&&age-visit.getInt("WaterDripAt")>=DRIP&&near(p,b.offset(water.door),8)){
            visit.putInt("WaterDripAt",age);LiteraryVignettes.heard(p,HouseReadRegistry.DRIP.get(),b.offset(water.door),.6f,1f);HouseReadHall.heard(p,"hall_drip",b.offset(water.door));}
    }
    /** Cuts a carry this reader may be hearing through a door, at once. */
    static void stop(ServerPlayer p,DoorSounds.Carry carry){p.connection.send(new ClientboundStopSoundPacket(carry.soundId(),SoundSource.AMBIENT));}

    // ------------------------------------------------------------------------------------------------ doors 2 to 5
    private static final java.util.List<HouseReadHall.Flat> ANSWERING=java.util.List.of(HouseReadHall.Flat.MUSIC,HouseReadHall.Flat.DOG,HouseReadHall.Flat.TELEVISION,HouseReadHall.Flat.WATER);
    /** How near the dog door a reader is barked at, and how often while they stay; how near the water door the leak is heard. */
    static final int BARK_NEAR=5,BARK_EVERY=100,DRIP=40,DRIPS=210;
    /** Each door's answer, in ticks from its first knock. */
    static int[] beats(HouseReadHall.Flat flat){
        return switch(flat){
            // Feet come to stand at the door, pair after pair, until the light under it is blocked; then the card.
            case MUSIC->new int[]{20,40,60,80};
            // Scratching at the foot of the door, at the peephole, at the top of the frame; one whine; the light out; the tag.
            case DOG->new int[]{10,35,60,90,100,130};
            case TELEVISION->new int[]{10};
            // Running water rises; through the peephole and under the door; spreading; the door bulging; the tap turned; falling away.
            case WATER->new int[]{10,30,50,70,110,130,170};
            default->new int[0];
        };
    }
    private static String key(HouseReadHall.Flat flat){var k=flat.key();return Character.toUpperCase(k.charAt(0))+k.substring(1);}
    private static boolean knocked(CompoundTag visit,HouseReadHall.Flat flat){return visit.contains(key(flat)+"KnockedAt");}
    private static int beat(CompoundTag visit,HouseReadHall.Flat flat){return visit.getInt(key(flat)+"Beat");}
    private static boolean near(ServerPlayer p,BlockPos door,double reach){var c=net.minecraft.world.phys.Vec3.atBottomCenterOf(door);double dx=p.getX()-c.x,dz=p.getZ()-c.z;return dx*dx+dz*dz<=reach*reach;}
    private static void answer(ServerPlayer p,BlockPos b,HouseReadHall.Flat flat,int beat){
        var l=p.serverLevel();var door=b.offset(flat.door);var foot=b.offset(flat.foot());var peep=foot.above();var in=b.offset(flat.foot().relative(flat.facing().getOpposite()));
        switch(flat){
            case MUSIC->{
                if(beat<3){lift(l,foot,beat+1);LiteraryVignettes.heard(p,HouseReadRegistry.STEP.get(),foot,.7f,.9f+.05f*beat);HouseReadHall.heard(p,"hall_feet",foot);}
                else{put(l,in,HouseReadPropBlock.Part.INVITATION,flat);LiteraryVignettes.heard(p,net.minecraft.sounds.SoundEvents.BOOK_PAGE_TURN,foot,.8f,1f);HouseReadHall.heard(p,"hall_invitation",in);}
            }
            case DOG->{
                if(beat<3){var at=door.above(beat);LiteraryVignettes.heard(p,HouseReadRegistry.SCRATCH.get(),at,.8f,1f);HouseReadHall.heard(p,"hall_scratch",at);}
                else if(beat==3){LiteraryVignettes.heard(p,net.minecraft.sounds.SoundEvents.WOLF_WHINE,door,.8f,1f);HouseReadHall.heard(p,"hall_whine",door);}
                else if(beat==4)turn(l,foot);
                else{put(l,in,HouseReadPropBlock.Part.COLLAR_TAG,flat);LiteraryVignettes.heard(p,net.minecraft.sounds.SoundEvents.CHAIN_STEP,foot,.8f,1.2f);HouseReadHall.heard(p,"hall_tag",in);}
            }
            case TELEVISION->{turn(l,foot);stop(p,DoorSounds.Carry.TELEVISION);LiteraryVignettes.heard(p,HouseReadRegistry.TV_OFF.get(),door,.8f,1f);HouseReadHall.heard(p,"hall_tv_off",door);}
            case WATER->{
                switch(beat){
                    case 0->{LiteraryVignettes.heard(p,HouseReadRegistry.WATER_RISE.get(),door,.9f,1f);HouseReadHall.heard(p,"hall_water_rise",door);}
                    case 1->{lift(l,peep,2);lift(l,foot,1);}
                    case 2->lift(l,foot,2);
                    case 3->{lift(l,peep,3);lift(l,foot,3);}
                    case 4->{stop(p,DoorSounds.Carry.WATER);LiteraryVignettes.heard(p,HouseReadRegistry.TAP_OFF.get(),door,.9f,1f);HouseReadHall.heard(p,"hall_tap_off",door);}
                    case 5->{lift(l,peep,1);lift(l,foot,2);}
                    default->lift(l,foot,1);
                }
            }
            default->{}
        }
    }
    /** The dog barks at a reader coming near its door, and again every few seconds while they stay, until its door is knocked. */
    private static void dogBarks(ServerPlayer p,BlockPos b,CompoundTag visit,int age){
        var dog=HouseReadHall.Flat.DOG;var door=b.offset(dog.door);
        if(knocked(visit,dog)||!near(p,door,BARK_NEAR)||visit.contains("DogBarkAt")&&age-visit.getInt("DogBarkAt")<BARK_EVERY)return;
        visit.putInt("DogBarkAt",age);LiteraryVignettes.heard(p,net.minecraft.sounds.SoundEvents.WOLF_AMBIENT,door,1f,1f);HouseReadHall.heard(p,"hall_bark",door);
    }
    /** How near a door what carries through it is heard leaking out into the hall. */
    static final int LEAK_NEAR=5;
    /**
     * What carries through each door leaks out under it into the hall, quieter, heard within a few blocks of the door, as the dog's
     * barking is. The door the reader stands at is heard through it instead, by the House's listening.
     */
    private static void leaks(ServerPlayer p,BlockPos b,CompoundTag visit,int age){
        var at=DoorSounds.nearestClosed(p,LabyrinthData.get(p.server));
        for(var flat:HouseReadHall.Flat.values()){
            var carry=through(visit,flat);var door=b.offset(flat.door);String key=key(flat)+"LeakAt";
            if(carry==null||!near(p,door,LEAK_NEAR)||at!=null&&at.lower.equals(door)||visit.contains(key)&&age-visit.getInt(key)<carry.every)continue;
            visit.putInt(key,age);var c=net.minecraft.world.phys.Vec3.atBottomCenterOf(door).add(0,.3,0);
            p.connection.send(new net.minecraft.network.protocol.game.ClientboundSoundPacket(net.minecraft.core.Holder.direct(carry.sound.get()),SoundSource.AMBIENT,c.x,c.y,c.z,.4F,.95F,p.getRandom().nextLong()));
            HouseReadHall.heard(p,"hall_leak",door);
        }
    }
    private static void lift(net.minecraft.server.level.ServerLevel l,BlockPos at,int lifted){var s=l.getBlockState(at);if(s.is(HouseReadRegistry.FITTING.get()))BuildBlocks.set(l,at,s.setValue(HouseReadPropBlock.LIFTED,lifted),F);}
    private static void turn(net.minecraft.server.level.ServerLevel l,BlockPos at){var s=l.getBlockState(at);if(s.is(HouseReadRegistry.FITTING.get()))BuildBlocks.set(l,at,s.setValue(HouseReadPropBlock.TURNED,true),F);}
    private static void put(net.minecraft.server.level.ServerLevel l,BlockPos at,HouseReadPropBlock.Part part,HouseReadHall.Flat flat){
        if(l.getBlockState(at).isAir())BuildBlocks.set(l,at,HouseReadRooms.part(part).setValue(HorizontalDirectionalBlock.FACING,flat.facing().getOpposite()),F);
    }

    // ------------------------------------------------------------------------------------------------ the kid, and the dad
    /** The ticks between knocks that still make one round, and after a round's last knock before it ends. */
    public static final int ROUND=20;
    /** After a round ends, how long before the kid's first knock back. */
    static final int FIRST=12;
    /** The dad's beat, in ticks from the end of the third answer: his steps, his line, the hit, the ball out, the ball stopped. */
    static final int STEPS=20,CUT=60,HIT=80,BALL_OUT=120,BALL_STOPPED=126;
    private static final int MOST=7,KEPT=32;

    /** The kid's gaps for the reader's: the same, at most seven of them, except that a shave and a haircut gets two bits back. */
    public static int[] answer(int[] gaps){return haircut(gaps)?new int[]{Math.min(gaps[0],gaps[3])}:Arrays.copyOf(gaps,Math.min(MOST,gaps.length));}
    /** Five knocks whose middle two gaps are each at most three quarters of the shorter of the outer two. */
    public static boolean haircut(int[] gaps){
        if(gaps.length!=4)return false;int quarter=Math.min(gaps[0],gaps[3]);return gaps[1]*4<=quarter*3&&gaps[2]*4<=quarter*3;
    }
    /** While a round is open, while the kid answers, and from the dad on, the ball is still. */
    private static boolean kidBusy(CompoundTag visit){
        return visit.getIntArray("KidKnocks").length>0||visit.getIntArray("KidReplies").length>0||visit.contains("DadAt")||visit.getBoolean("KidDone");
    }
    private static void kidKnocked(ServerPlayer p,CompoundTag visit,int age){
        // Until the dad comes, the kid answers every knock; a knock while they are answering is not part of a round.
        if(visit.getBoolean("KidDone")||visit.contains("DadAt")||visit.getInt("KidRounds")>=3||visit.getIntArray("KidReplies").length>0)return;
        var knocks=visit.getIntArray("KidKnocks");if(knocks.length==0)stop(p,DoorSounds.Carry.BALL);
        if(knocks.length<KEPT){knocks=Arrays.copyOf(knocks,knocks.length+1);knocks[knocks.length-1]=age;}
        visit.putIntArray("KidKnocks",knocks);
    }
    private static void kid(ServerPlayer p,BlockPos b,CompoundTag visit,int age){
        var flat=HouseReadHall.Flat.KID;var door=b.offset(flat.door);var foot=b.offset(flat.foot());
        // A round ends a moment after its last knock; the kid's knocks come back a moment after that, as many and spaced the same.
        var knocks=visit.getIntArray("KidKnocks");
        if(knocks.length>0&&age>=knocks[knocks.length-1]+ROUND){
            var gaps=new int[knocks.length-1];for(int i=1;i<knocks.length;i++)gaps[i-1]=knocks[i]-knocks[i-1];
            var answer=answer(gaps);var replies=new int[answer.length+1];replies[0]=knocks[knocks.length-1]+ROUND+FIRST;for(int i=0;i<answer.length;i++)replies[i+1]=replies[i]+answer[i];
            visit.remove("KidKnocks");visit.putIntArray("KidReplies",replies);visit.putInt("KidRounds",visit.getInt("KidRounds")+1);
        }
        var replies=visit.getIntArray("KidReplies");
        if(replies.length>0&&age>=replies[0]){
            LiteraryVignettes.heard(p,HouseReadRegistry.SMALL_KNOCK.get(),foot,.9f,1f);HouseReadHall.heard(p,"hall_kid_knock",door);
            replies=Arrays.copyOfRange(replies,1,replies.length);
            if(replies.length>0)visit.putIntArray("KidReplies",replies);
            else{visit.remove("KidReplies");if(visit.getInt("KidRounds")>=3)visit.putInt("DadAt",age);}
        }
        // On the third round, the dad.
        if(!visit.contains("DadAt"))return;
        int since=age-visit.getInt("DadAt"),beat=visit.getInt("DadBeat");var l=p.serverLevel();
        if(beat==0&&since>=STEPS){visit.putInt("DadBeat",++beat);LiteraryVignettes.heard(p,HouseReadRegistry.HEAVY_STEPS.get(),b.offset(flat.door.relative(flat.facing())),1f,1f);HouseReadHall.heard(p,"hall_dad",door);}
        if(beat==1&&since>=CUT){visit.putInt("DadBeat",++beat);HouseReadSites.called(p,"Cut that out.");}
        if(beat==2&&since>=HIT){visit.putInt("DadBeat",++beat);visit.putBoolean("KidDone",true);
            LiteraryVignettes.heard(p,HouseReadRegistry.HIT.get(),door,1f,1f);HouseReadHall.heard(p,"hall_hit",door);
            turn(l,foot.above());}
        // A moment later the kid's ball rolls out from under the door and stops in the hall.
        var in=flat.foot().relative(flat.facing().getOpposite());var center=new BlockPos(0,0,flat.door.getZ());
        if(beat==3&&since>=BALL_OUT){visit.putInt("DadBeat",++beat);LiteraryVignettes.heard(p,HouseReadRegistry.BALL_ROLL.get(),foot,.8f,1f);ball(l,b.offset(in),flat);HouseReadHall.heard(p,"hall_ball",b.offset(in));}
        if(beat==4&&since>=BALL_STOPPED){visit.putInt("DadBeat",++beat);if(!in.equals(center)){BuildBlocks.set(l,b.offset(in),Blocks.AIR.defaultBlockState(),F);ball(l,b.offset(center),flat);}}
    }
    private static void ball(net.minecraft.server.level.ServerLevel l,BlockPos at,HouseReadHall.Flat flat){put(l,at,HouseReadPropBlock.Part.RUBBER_BALL,flat);}
}
