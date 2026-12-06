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
            case MUSIC->DoorSounds.Carry.MUSIC;
            case DOG->DoorSounds.Carry.DOG;
            case TELEVISION->DoorSounds.Carry.TELEVISION;
            case WATER->DoorSounds.Carry.WATER;
            case WOMAN->null;
        };
    }
    static void knocked(ServerPlayer p,BlockPos b,CompoundTag visit,int age,HouseReadHall.Flat flat){
        if(flat==HouseReadHall.Flat.KID)kidKnocked(p,visit,age);
    }
    static void tick(ServerPlayer p,BlockPos b,CompoundTag visit,int age){
        kid(p,b,visit,age);
    }
    /** Cuts a carry this reader may be hearing through a door, at once. */
    static void stop(ServerPlayer p,DoorSounds.Carry carry){p.connection.send(new ClientboundStopSoundPacket(carry.sound.getId(),SoundSource.AMBIENT));}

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
            var peep=foot.above();var s=l.getBlockState(peep);if(s.is(HouseReadRegistry.FITTING.get()))BuildBlocks.set(l,peep,s.setValue(HouseReadPropBlock.TURNED,true),F);}
        // A moment later the kid's ball rolls out from under the door and stops in the hall.
        var in=flat.foot().relative(flat.facing().getOpposite());var center=new BlockPos(0,0,flat.door.getZ());
        if(beat==3&&since>=BALL_OUT){visit.putInt("DadBeat",++beat);LiteraryVignettes.heard(p,HouseReadRegistry.BALL_ROLL.get(),foot,.8f,1f);ball(l,b.offset(in),flat);HouseReadHall.heard(p,"hall_ball",b.offset(in));}
        if(beat==4&&since>=BALL_STOPPED){visit.putInt("DadBeat",++beat);if(!in.equals(center)){BuildBlocks.set(l,b.offset(in),Blocks.AIR.defaultBlockState(),F);ball(l,b.offset(center),flat);}}
    }
    private static void ball(net.minecraft.server.level.ServerLevel l,BlockPos at,HouseReadHall.Flat flat){
        if(l.getBlockState(at).isAir())BuildBlocks.set(l,at,HouseReadRooms.part(HouseReadPropBlock.Part.RUBBER_BALL).setValue(HorizontalDirectionalBlock.FACING,flat.facing().getOpposite()),F);
    }
}
