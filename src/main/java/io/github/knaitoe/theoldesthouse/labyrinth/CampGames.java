package io.github.knaitoe.theoldesthouse.labyrinth;

import io.github.knaitoe.theoldesthouse.house.Chunks;
import io.github.knaitoe.theoldesthouse.labyrinth.CampFittingBlock.Kind;
import io.github.knaitoe.theoldesthouse.labyrinth.CampPlanItem.Plan;
import io.github.knaitoe.theoldesthouse.network.CampPlanPayload;
import io.github.knaitoe.theoldesthouse.network.HousePackets;
import java.util.List;
import javax.annotation.Nullable;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Blocks;

/**
 * 0.4.829 (docs/CAMP_GAMES_0_4_829.md): the two games as Camp Blood has them, the table in Cabin One and the three targets of the archery range, and
 * the sheets they were built from. One hangs on the wall by the cubbies, in reach of the table, the other on the board at the end of the line. Every reader may take
 * their own and carry it home: it is what the recipe is made round ({@link CampPlanItem}).
 */
public final class CampGames {
    private CampGames(){}
    /** The near corner of the table, which runs east; the feet of the targets, which look east to the line; and where the two sheets hang. */
    public static final BlockPos TABLE=new BlockPos(-18,0,-28),TABLE_SHEET=new BlockPos(-17,1,-32),RANGE_BOARD=new BlockPos(-12,0,-37);
    public static final List<BlockPos> TARGETS=List.of(new BlockPos(-24,0,-45),new BlockPos(-24,0,-42),new BlockPos(-24,0,-39));
    /** The two porch chairs for whoever is watching the table; the second had stood where one of the players does. */
    static final BlockPos WATCHING=new BlockPos(-24,0,-27),IN_THE_WAY=new BlockPos(-20,0,-27);

    static void table(ServerLevel l,BlockPos b){
        TableTennisBlock.place(l,b.offset(TABLE),Direction.EAST);
        BuildBlocks.set(l,b.offset(TABLE_SHEET),CampFittingBlock.of(Kind.PLAN,Direction.SOUTH),18);
        BuildBlocks.set(l,b.offset(WATCHING),CampFittingBlock.of(Kind.CHAIR,Direction.EAST,1),18);
    }
    static void range(ServerLevel l,BlockPos b){
        for(var t:TARGETS)ArcheryTargetBlock.place(l,b.offset(t),Direction.EAST);
        BuildBlocks.set(l,b.offset(RANGE_BOARD),CampFittingBlock.of(Kind.RULES,Direction.EAST),18);
    }
    /** A camp built with 0.4.828 had both games to look at and no more. They are put right the next time somebody is there. */
    static void renew(ServerLevel l,BlockPos b){
        var t=b.offset(TABLE);
        if(Chunks.here(l,t)&&Chunks.here(l,b.offset(WATCHING))&&CampFittingBlock.is(l.getBlockState(t),Kind.PINGPONG)){
            if(CampFittingBlock.is(l.getBlockState(b.offset(IN_THE_WAY)),Kind.CHAIR))l.setBlock(b.offset(IN_THE_WAY),Blocks.AIR.defaultBlockState(),18);
            table(l,b);
        }
        if(TARGETS.stream().allMatch(at->Chunks.here(l,b.offset(at)))&&Chunks.here(l,b.offset(RANGE_BOARD))&&CampFittingBlock.is(l.getBlockState(b.offset(TARGETS.get(0))),Kind.TARGET))range(l,b);
    }

    // ---------------------------------------------------------------------------------------------------------------------- the sheets
    /** Whether a reader has a sheet of their own on them. */
    static boolean carries(ServerPlayer p,Plan plan){return p.getInventory().contains(s->s.is(CampGamesRegistry.plan(plan))&&KeepsakeKeyItem.mine(s,p));}
    /** A sheet is taken from its nail, and read. One who has theirs already only reads it again; there is always another under it for the next. */
    static void take(ServerPlayer p,Plan plan,BlockPos at){
        had(p,plan);
        if(!carries(p,plan)){
            LiteraryVignettes.give(p,sheet(p,plan));
            p.serverLevel().playSound(null,at,CampGamesRegistry.PLAN_TAKEN.get(),SoundSource.BLOCKS,.8F,1);
            p.displayClientMessage(Component.literal("You take the sheet off its nail. There's another under it."),true);
        }
        HousePackets.send(p,new CampPlanPayload(plan.ordinal()));
    }
    /** A sheet as its reader's own, which the recipe asks for. */
    static ItemStack sheet(ServerPlayer p,Plan plan){return LiteraryVignettes.mark(p,LabyrinthPlace.CAMP_BLOOD,plan.key,new ItemStack(CampGamesRegistry.plan(plan)));}
    /** A reader has had a sheet, from its nail or from a drawer: they know how to build from it, and it does not turn up in a drawer again. */
    static void had(ServerPlayer p,Plan plan){
        learn(p,plan);var d=LabyrinthData.get(p.server);var own=LiteraryVignettes.personal(d,p.getUUID(),LabyrinthPlace.CAMP_BLOOD);
        if(own.getBoolean("Had"+plan.key))return;own.putBoolean("Had"+plan.key,true);LiteraryVignettes.save(d,p.getUUID(),LabyrinthPlace.CAMP_BLOOD,own);
    }
    /**
     * The sheet a reader came away without, the table's first, or null. The camp is over for good once a reader has got past the last cabin, and one
     * who had other things on their mind there, or who was there before the games could be played, finds its sheets in the House's drawers
     * ({@link HouseDrawers}).
     */
    static @Nullable Plan left(ServerPlayer p){
        var own=LiteraryVignettes.personal(LabyrinthData.get(p.server),p.getUUID(),LabyrinthPlace.CAMP_BLOOD);if(!own.getBoolean("Completed"))return null;
        for(var plan:Plan.values())if(!own.getBoolean("Had"+plan.key)&&!carries(p,plan))return plan;
        return null;
    }
    /** What is on the sheet goes into the reader's recipe book. */
    static void learn(ServerPlayer p,Plan plan){p.server.getRecipeManager().byKey(CampGamesRegistry.recipe(plan)).ifPresent(r->p.awardRecipes(List.of(r)));}
    /** Whoever takes a paddle or a bow in the camp is told once where its sheet hangs, in one line ({@link PairGame#sheets}). */
    static void told(ServerPlayer p,Plan plan){
        if(!LiteraryVignettes.inside(p,LabyrinthPlace.CAMP_BLOOD)||carries(p,plan))return;
        var d=LabyrinthData.get(p.server);var own=LiteraryVignettes.personal(d,p.getUUID(),LabyrinthPlace.CAMP_BLOOD);String once="Told"+plan.key;
        if(own.getBoolean(once))return;own.putBoolean(once,true);LiteraryVignettes.save(d,p.getUUID(),LabyrinthPlace.CAMP_BLOOD,own);
        String line=plan==Plan.ARCHERY?"A sheet on the board by the line shows how to build a target.":"A sheet by the cubbies shows how to build a table like this.";
        p.displayClientMessage(Component.literal(line).withStyle(ChatFormatting.GRAY,ChatFormatting.ITALIC),false);
    }
}
