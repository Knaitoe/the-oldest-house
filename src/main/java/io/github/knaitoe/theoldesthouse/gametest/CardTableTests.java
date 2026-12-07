package io.github.knaitoe.theoldesthouse.gametest;

import io.github.knaitoe.theoldesthouse.TheOldestHouse;
import io.github.knaitoe.theoldesthouse.labyrinth.CardTables;
import io.github.knaitoe.theoldesthouse.labyrinth.InBetween;
import java.util.HashSet;
import java.util.List;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.Vec3;
import net.minecraft.gametest.framework.*;
import net.neoforged.neoforge.gametest.*;

/** 0.4.797, cards: In-Between and its tables (docs/superpowers/plans/2026-12-07-until-evening-the-camp-part-8.md). */
@GameTestHolder(TheOldestHouse.MOD_ID+"_until_evening")
@PrefixGameTestTemplate(false)
public final class CardTableTests {
    private CardTableTests(){}
    static int c(int rank){return InBetween.card(rank,0);}

    // ------------------------------------------------------------------------------------------------ Task 1: the rules
    @GameTest(template="empty",batch="card_pure",timeoutTicks=200)
    public static void theRules(GameTestHelper h){
        h.assertTrue(InBetween.spread(c(5),c(9)),"5 and 9 have room");
        h.assertFalse(InBetween.spread(c(5),c(6)),"5 and 6 have none");
        h.assertFalse(InBetween.spread(c(7),InBetween.card(7,2)),"a pair has none");
        h.assertTrue(InBetween.gap(c(5),c(9))==3,"three between 5 and 9");
        h.assertTrue(InBetween.outcome(c(5),c(9),InBetween.card(7,1))==InBetween.WIN,"7 between 5 and 9");
        h.assertTrue(InBetween.outcome(c(9),c(5),InBetween.card(7,1))==InBetween.WIN,"either way round");
        h.assertTrue(InBetween.outcome(c(5),c(9),InBetween.card(9,3))==InBetween.POST,"9 is the post");
        h.assertTrue(InBetween.outcome(c(5),c(9),InBetween.card(5,2))==InBetween.POST,"5 is the post");
        h.assertTrue(InBetween.outcome(c(5),c(9),InBetween.card(12,0))==InBetween.LOSE,"a queen is outside");
        h.assertTrue(InBetween.outcome(c(5),c(9),InBetween.card(2,0))==InBetween.LOSE,"a 2 is outside");
        h.assertTrue(InBetween.outcome(c(2),c(14),InBetween.card(13,0))==InBetween.WIN,"the ace is high");
        h.assertTrue(InBetween.stakes(c(3),c(12),7)&&!InBetween.stakes(c(3),c(9),7),"a dealer stakes on seven between");
        h.assertTrue(InBetween.red(InBetween.card(4,1))&&InBetween.red(InBetween.card(4,2))&&!InBetween.red(InBetween.card(4,0))&&!InBetween.red(InBetween.card(4,3)),"diamonds and hearts are red");
        h.assertTrue("10♥".equals(InBetween.name(InBetween.card(10,2)))&&"A♠".equals(InBetween.name(InBetween.card(14,3))),"written short");
        h.succeed();
    }

    @GameTest(template="empty",batch="card_pure",timeoutTicks=200)
    public static void aSeededDeck(GameTestHelper h){
        var one=new InBetween.Deck(42);var two=new InBetween.Deck(42);var seen=new HashSet<Integer>();
        for(int i=0;i<52-InBetween.Deck.LOW+1;i++){int x=one.draw();h.assertTrue(x==two.draw(),"one seed, one order");seen.add(x);}
        h.assertTrue(seen.size()==52-InBetween.Deck.LOW+1,"no card twice before the shuffle");
        h.assertTrue(one.left()==InBetween.Deck.LOW-1,"down to under ten");
        one.draw();h.assertTrue(one.left()==51,"gathered and shuffled again under ten");
        var other=new InBetween.Deck(43);boolean differs=false;var third=new InBetween.Deck(42);
        for(int i=0;i<10;i++)if(other.draw()!=third.draw())differs=true;
        h.assertTrue(differs,"another seed, another order");
        for(int i=0;i<200;i++){var two2=new InBetween.Deck(i).two();h.assertTrue(InBetween.spread(two2[0],two2[1]),"two up always have room");}
        for(int i=0;i<200;i++){var w=new InBetween.Deck(i).wide(9);h.assertTrue(InBetween.gap(w[0],w[1])>=9,"a dealer's own wide hand");}
        h.succeed();
    }

    @GameTest(template="empty",batch="card_pure",timeoutTicks=200)
    public static void pickGivesTheOutcome(GameTestHelper h){
        int a=c(4),b=InBetween.card(10,1);
        for(int s=0;s<50;s++){
            var d=new InBetween.Deck(s);
            h.assertTrue(InBetween.between(a,b,d.pick(a,b,InBetween.WIN)),"a win is between");
            h.assertTrue(InBetween.outcome(a,b,d.pick(a,b,InBetween.LOSE))==InBetween.LOSE,"a loss is outside");
            int post=d.pick(a,b,InBetween.POST);h.assertTrue(InBetween.rank(post)==4||InBetween.rank(post)==10,"the post is a 4 or a 10");
        }
        var d=new InBetween.Deck(7);var seen=new HashSet<Integer>();
        for(int i=0;i<52-InBetween.Deck.LOW;i++)h.assertTrue(seen.add(i%3==0?d.pick(a,b,InBetween.WIN):d.draw()),"no card dealt twice in a deck");
        h.succeed();
    }

    @GameTest(template="empty",batch="card_pure",timeoutTicks=200)
    public static void theSnowIsRare(GameTestHelper h){
        int n=0;for(long s=1;s<=8000;s++)if(CardTables.snows(s))n++;
        h.assertTrue(n>=700&&n<=1300,"about one game in eight snows: "+n);
        h.assertFalse(CardTables.snows(0),"a seed of none never snows");
        h.assertTrue(CardTables.SNOW_CHANCE==8&&CardTables.SNOW_AFTER==600&&CardTables.SNOW_FULL==6000,"the snow's values");
        h.succeed();
    }
    // ------------------------------------------------------------------------------------------------ the surface
    /** The cards are played on what is under the players: stone, a rug over planks, snow over dirt; over a seat, the floor under it. */
    @GameTest(template="empty",batch="card_pure",timeoutTicks=200)
    public static void whatIsUnderThem(GameTestHelper h){
        var l=h.getLevel();
        h.setBlock(1,1,1,Blocks.STONE);
        h.setBlock(3,1,1,Blocks.OAK_PLANKS);h.setBlock(3,2,1,Blocks.RED_CARPET);
        h.setBlock(5,1,1,Blocks.DIRT);h.setBlock(5,2,1,Blocks.SNOW);
        h.setBlock(7,1,1,Blocks.OAK_PLANKS);h.setBlock(7,2,1,Blocks.OAK_STAIRS);
        h.assertTrue(CardTables.surface(l,List.of(h.absoluteVec(new Vec3(1.5,2,1.5))))==Block.getId(Blocks.STONE.defaultBlockState()),"stone");
        h.assertTrue(CardTables.surface(l,List.of(h.absoluteVec(new Vec3(3.5,2.0625,1.5))))==Block.getId(Blocks.RED_CARPET.defaultBlockState()),"the rug");
        h.assertTrue(CardTables.surface(l,List.of(h.absoluteVec(new Vec3(5.5,2.125,1.5))))==Block.getId(Blocks.SNOW.defaultBlockState()),"the snow");
        h.assertTrue(CardTables.surface(l,List.of(h.absoluteVec(new Vec3(7.5,2.5,1.5))))==Block.getId(Blocks.OAK_PLANKS.defaultBlockState()),"the floor under the seat");
        h.assertTrue(CardTables.surface(l,List.of(h.absoluteVec(new Vec3(1.5,2,1.5)),h.absoluteVec(new Vec3(1.5,2,1.5))))==Block.getId(Blocks.STONE.defaultBlockState()),"two on stone");
        h.succeed();
    }
}
