package io.github.knaitoe.theoldesthouse.labyrinth;

import io.github.knaitoe.theoldesthouse.house.Chunks;
import io.github.knaitoe.theoldesthouse.journal.TornPages;
import java.util.List;
import javax.annotation.Nullable;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Block;

/**
 * 0.4.776, Until Evening, part 6 (docs/UNTIL_EVENING_0_4_776.md): the power and the fires.
 *
 * The power goes as the night after day 14 comes (or at the next dawn, if that night was missed): every ceiling light in the copy goes
 * out, with the breakers' clunk. At the dawn into day 17 a bin stands at each camp, on air only. The reader's camp's has the camp's five
 * slats in it ({@code Run.fuel}) and burns what it is given that will burn: a paperback, the route map, a coat, cigarettes, a journal's torn
 * page (gone for good: TornPages.burn), Walt's letter (part 6, LowryLetter). Own "Burned" counts each kind. At the dawn into day 19 the
 * other camps' bins go cold; 0.4.777: Ashby's burns on, Benny's fire (LowryLast).
 * <p>
 * 0.4.788, the camp (LowryHours): the camp lights its slats as the power goes, and the fire burns down a quarter of the day at a time
 * ({@code Run.heat}), {@link LowryCamp#HEAT_PER} quarters for each thing in it. Lit, it keeps the six warm; in embers, at the last of
 * it, still; out, they grow cold, and the cold kills as hunger does. Whatever is burned lights it again. The bin shows it: lit, embers,
 * cold.
 */
public final class LowryFire {
    private LowryFire(){}
    /** The day index whose night the power goes in; the first day the bins burn; the dawn the other camps' go out; the camp's slats. */
    static final int POWER_OFF=5,BINS_ON=6,COLD_ON=7,SLATS=5;
    /** The camps' bins, in camp order (Ashby, the reader's, first), from the copy's base. */
    static final List<BlockPos> BINS=List.of(new BlockPos(-12,0,-173),new BlockPos(12,0,-161),new BlockPos(1,0,-174),new BlockPos(-11,0,-162));
    /** Where the breakers are heard from: the middle of the waiting room, under the ceiling. */
    private static final BlockPos BREAKERS=new BlockPos(0,3,-167);

    /** For tests: whether the power is still on in a copy (true if it is not running). */
    public static boolean power(BlockPos b){var r=UntilEvening.run(b);return r==null||r.power;}
    /** For tests: how many things the reader's camp's bin has burned, its slats with them; -1 before it stands. */
    public static int fuel(BlockPos b){var r=UntilEvening.run(b);return r==null?-1:r.fuel;}
    /** 0.4.788, for tests: the reader's camp's fire, in quarters of burning left; -1 before the power goes, or if the copy is not running. */
    public static int heat(BlockPos b){var r=UntilEvening.run(b);return r==null?-1:r.heat;}
    /** For tests: sets the reader's camp's fire. */
    public static void heat(BlockPos b,int n){var r=UntilEvening.run(b);if(r!=null)r.heat=Math.max(-1,n);}

    /** The night's start: after day 14, the power goes. */
    static void night(ServerLevel l,UntilEvening.Run r){if(r.day>=POWER_OFF&&r.power)cut(l,r);}
    private static void cut(ServerLevel l,UntilEvening.Run r){
        // 0.4.788: the camp lights its slats as the lights go (LowryHours).
        r.power=false;r.heat=SLATS*LowryCamp.HEAT_PER;lights(l,r);
        var at=r.base.offset(BREAKERS);if(Chunks.here(l,at))l.playSound(null,at,LowryRegistry.POWER.get(),SoundSource.BLOCKS,1.5F,1F);
        UntilEvening.save(l,r);
    }
    /** At each dawn, and every second from day 4 (UntilEvening's keeping): the power stays gone, put out if its night was missed; the
     * bins stand as the day has them, and the reader's camp's has its slats. */
    static void keep(ServerLevel l,UntilEvening.Run r){
        // 0.4.777: once the bay doors are open on day 19 the power is back (LowryLast).
        if(r.day>POWER_OFF&&r.power&&r.doorsAt<0)cut(l,r);
        lights(l,r);if(r.doorsAt>=0)lit(l,r);
        if(r.day<BINS_ON)return;
        if(r.fuel<0){r.fuel=SLATS;UntilEvening.save(l,r);}
        for(int i=0;i<BINS.size();i++)bin(l,r,i);
    }
    /** One camp's bin as the day has it. 0.4.777: into day 19 the other camps' are cold; Ashby's burns on, Benny's fire. 0.4.788: before
     * then, Ashby's is as its fire is: lit, embers at the last of it, or cold. */
    private static int stage(UntilEvening.Run r,int i){
        // 0.4.794: lit while the afternoon's meat cooks on it (LowryMeal).
        if(i==0&&LowryMeal.cooking(r))return 1;
        return i>0?r.day<COLD_ON?1:0:r.day>=UntilEvening.LAST?1:r.heat>LowryCamp.HEAT_PER?1:r.heat>0?2:0;
    }
    /** 0.4.826: whether the reader's camp's bin burns, or lies in embers (LowryWords). */
    static boolean burning(UntilEvening.Run r){return r.day>=BINS_ON&&stage(r,0)!=0;}
    /** One camp's bin, put as it stands now. */
    private static void bin(ServerLevel l,UntilEvening.Run r,int i){
        var want=LowryBlock.of(LowryBlock.Kind.BIN,Direction.NORTH,stage(r,i));
        var c=r.base.offset(BINS.get(i));if(!Chunks.here(l,c))return;var s=l.getBlockState(c);
        if(NavigationAids.isClear(s)||LowryBlock.is(s,LowryBlock.Kind.BIN)&&!s.equals(want))l.setBlock(c,want,Block.UPDATE_CLIENTS);
    }
    /** Every ceiling light out, once the power is gone. */
    private static void lights(ServerLevel l,UntilEvening.Run r){
        if(r.power)return;
        for(var at:LowrySite.LIGHTS){
            var c=r.base.offset(at);if(!Chunks.here(l,c))continue;var s=l.getBlockState(c);
            if(LowryBlock.is(s,LowryBlock.Kind.CEILING_LIGHT)&&LowryBlock.stage(s)!=1)l.setBlock(c,s.setValue(LowryBlock.STAGE,1),Block.UPDATE_CLIENTS);
        }
    }
    /** 0.4.777: every ceiling light lit, once the bay doors are open (LowryLast). */
    static void lit(ServerLevel l,UntilEvening.Run r){lit(l,r.base);}
    private static void lit(ServerLevel l,BlockPos b){
        for(var at:LowrySite.LIGHTS){
            var c=b.offset(at);if(!Chunks.here(l,c))continue;var s=l.getBlockState(c);
            if(LowryBlock.is(s,LowryBlock.Kind.CEILING_LIGHT)&&LowryBlock.stage(s)!=0)l.setBlock(c,s.setValue(LowryBlock.STAGE,0),Block.UPDATE_CLIENTS);
        }
    }
    /** For the next party (UntilEvening's tidy): the lights lit and the bins gone. */
    static void tidy(ServerLevel l,BlockPos b){
        lit(l,b);
        for(var at:BINS){var c=b.offset(at);if(Chunks.here(l,c)&&LowryBlock.is(l.getBlockState(c),LowryBlock.Kind.BIN))l.setBlock(c,net.minecraft.world.level.block.Blocks.AIR.defaultBlockState(),Block.UPDATE_CLIENTS);}
    }

    /** What a thing burns as, for own "Burned", in the given stay; null if it will not burn. */
    static @Nullable String burns(ItemStack s,long run){
        if(s.is(LowryRegistry.PAPERBACK.get()))return "paperback";
        if(s.is(LowryRegistry.ROUTE_MAP.get()))return "map";
        if(s.is(LowryRegistry.COAT.get()))return "coat";
        if(s.is(LowryRegistry.CIGARETTES.get()))return "cigarettes";
        if(TornPages.ref(s)!=null)return "page";
        if(s.is(LowryRegistry.LETTER.get()))return "letter";
        if(LowryLast.ours(s,run))return "plate";
        // 0.4.789: a chair's slat (LowryRegistry.SLAT).
        if(s.is(LowryRegistry.SLAT.get()))return "slat";
        return null;
    }
    /** A hand on a bin. The reader's camp's burns one of what the hand holds, if it will burn, or says it will not; an empty hand does
     * nothing. 0.4.788: lit, in embers or cold, and what is burned lights it again. The other camps' are theirs. True when the hand was
     * taken. */
    static boolean burn(ServerPlayer p,UntilEvening.Run r,BlockPos at){
        int i=BINS.indexOf(at.subtract(r.base));if(i!=0)return false;
        var l=p.serverLevel();var s=l.getBlockState(at);if(!LowryBlock.is(s,LowryBlock.Kind.BIN))return false;
        var held=p.getMainHandItem();if(held.isEmpty())return false;
        var kind=burns(held,r.id);
        if(kind==null){LowryQuarters.tell(p,LowryTexts.BIN_NO);return true;}
        if(kind.equals("page"))TornPages.burn(p.server,TornPages.ref(held));
        held.shrink(1);r.fuel=Math.max(SLATS,r.fuel)+1;r.heat=Math.max(0,r.heat)+LowryCamp.HEAT_PER;bin(l,r,0);
        // 0.4.788: each of the six living is warmed by it, and thinks a little better of the reader (LowryRegard).
        for(int w=0;w<LowryBox.SIX;w++)if(!LowryDeaths.gone(r,w))LowryRegard.change(r,p.getUUID(),w,LowryCamp.WARMED);
        var d=LabyrinthData.get(p.server);var own=LiteraryVignettes.personal(d,p.getUUID(),UntilEvening.PLACE);
        var burned=own.getCompound("Burned");burned.putInt(kind,burned.getInt(kind)+1);own.put("Burned",burned);LiteraryVignettes.save(d,p.getUUID(),UntilEvening.PLACE,own);
        l.playSound(null,at,SoundEvents.CAMPFIRE_CRACKLE,SoundSource.BLOCKS,1.2F,1F);
        l.sendParticles(ParticleTypes.FLAME,at.getX()+.5,at.getY()+1,at.getZ()+.5,12,.2,.2,.2,.02);
        UntilEvening.save(l,r);return true;
    }
}
