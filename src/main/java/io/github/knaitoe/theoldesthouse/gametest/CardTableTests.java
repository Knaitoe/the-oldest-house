package io.github.knaitoe.theoldesthouse.gametest;

import io.github.knaitoe.theoldesthouse.TheOldestHouse;
import io.github.knaitoe.theoldesthouse.labyrinth.CardTables;
import io.github.knaitoe.theoldesthouse.labyrinth.InBetween;
import io.github.knaitoe.theoldesthouse.labyrinth.LowryCards;
import io.github.knaitoe.theoldesthouse.labyrinth.PackOfCards;
import io.github.knaitoe.theoldesthouse.network.CardActionPayload;
import java.util.HashSet;
import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.core.component.DataComponents;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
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

    /** A loss wanted where no card is outside (a two and an ace): the post instead. */
    @GameTest(template="empty",batch="card_pure",timeoutTicks=200)
    public static void noLossFallsToThePost(GameTestHelper h){
        for(long seed=1;seed<40;seed++){var d=new InBetween.Deck(seed);int x=d.pick(c(2),c(14),InBetween.LOSE);
            h.assertTrue(InBetween.outcome(c(2),c(14),x)==InBetween.POST,"the post: "+InBetween.name(x));}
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

    // ------------------------------------------------------------------------------------------------ Task 5: cards among players
    /** Two players on a stone floor, three blocks apart. */
    static ServerPlayer[] two(GameTestHelper h,int n){
        for(int x=0;x<8;x++)for(int z=0;z<8;z++)h.setBlock(x,1,z,Blocks.STONE);
        var out=new ServerPlayer[n];
        for(int i=0;i<n;i++){out[i]=h.makeMockServerPlayerInLevel();var at=h.absoluteVec(new Vec3(1.5+i*3,2,1.5));out[i].teleportTo(h.getLevel(),at.x,at.y,at.z,java.util.Set.of(),0,0);}
        return out;
    }
    /** Off the server's list of players and away from any table, or the tests after see them. */
    static void done(ServerPlayer... ps){for(var p:ps){var t=CardTables.at(p.getUUID());if(t!=null)CardTables.close(t,"");p.server.getPlayerList().remove(p);}}
    static net.minecraft.world.item.ItemStack pack(){return PackOfCards.signed("Ro",LowryCards.INSCRIPTION[0]);}

    /** The pack dealt: the other asked and sat; one each in; the holder's turn first; a win takes from the pot; the turn passes. */
    @GameTest(template="empty",batch="card_players",timeoutTicks=200)
    public static void twoPlayersPlay(GameTestHelper h){
        var ps=two(h,2);var a=ps[0];var b=ps[1];
        try{
            h.assertTrue(PackOfCards.deal(a,b,pack()).isEmpty(),"asked");
            var t=CardTables.at(a.getUUID());h.assertTrue(t!=null&&t.players(),"the holder sits");
            h.assertTrue("Ro's pack".equals(CardTables.view(t,a).title()),"the signer's pack: "+CardTables.view(t,a).title());
            var asked=CardTables.view(t,b);h.assertTrue(asked.phase()==CardTables.ASKED&&asked.said().endsWith(" deals you in."),"dealt in: "+asked.said());
            CardTables.act(b,new CardActionPayload(t.id,CardTables.SIT,0));
            h.assertTrue(t.seats.size()==2&&t.pot==2&&t.shells.get(a.getUUID())==CardTables.SHELLS-1&&t.shells.get(b.getUUID())==CardTables.SHELLS-1,"one each in: "+t.pot);
            h.assertTrue(a.getUUID().equals(t.turnId()),"the holder first");
            var v=CardTables.view(t,a);h.assertTrue(v.mine()&&v.stakes().contains("Stake 2"),"stakes: "+v.stakes());h.assertFalse(CardTables.view(t,b).mine(),"not theirs");
            t.force=InBetween.WIN;CardTables.act(a,new CardActionPayload(t.id,CardTables.STAKE,v.stakes().indexOf("Stake 2")));
            h.assertTrue(t.shells.get(a.getUUID())==CardTables.SHELLS+1&&t.pot==0,"the pot won: "+t.shells.get(a.getUUID())+" "+t.pot);
            CardTables.act(a,new CardActionPayload(t.id,CardTables.AGAIN,0));
            h.assertTrue(b.getUUID().equals(t.turnId())&&t.pot==2,"the turn passes, the pot put in again: "+t.pot);
            t.force=InBetween.POST;var w=CardTables.view(t,b);CardTables.act(b,new CardActionPayload(t.id,CardTables.STAKE,w.stakes().indexOf("Stake 1")));
            h.assertTrue(t.shells.get(b.getUUID())==CardTables.SHELLS-4&&t.pot==4,"the post pays double: "+t.shells.get(b.getUUID())+" "+t.pot);
            CardTables.act(b,new CardActionPayload(t.id,CardTables.LEAVE,0));h.assertFalse(CardTables.open(t),"under two, the table closes");
        }finally{done(a,b);}
        h.succeed();
    }
    @GameTest(template="empty",batch="card_players",timeoutTicks=200)
    public static void noThanks(GameTestHelper h){
        var ps=two(h,2);var a=ps[0];var b=ps[1];
        try{
            h.assertTrue(PackOfCards.deal(a,b,pack()).isEmpty(),"asked");var t=CardTables.at(a.getUUID());
            CardTables.act(b,new CardActionPayload(t.id,CardTables.NO,0));
            h.assertFalse(CardTables.open(t),"no table");h.assertTrue(CardTables.at(a.getUUID())==null&&CardTables.at(b.getUUID())==null,"nobody sits");
            h.assertTrue(PackOfCards.deal(a,b,pack()).equals(b.getGameProfile().getName()+" said no thanks."),"not asked again at once");
            h.assertTrue(CardTables.at(a.getUUID())==null,"still no table");
        }finally{done(a,b);}
        h.succeed();
    }
    /** Someone at another table, or far off: nothing opens, and the holder is told. */
    @GameTest(template="empty",batch="card_players",timeoutTicks=200)
    public static void notWhereTheyCannotSit(GameTestHelper h){
        var ps=two(h,3);var a=ps[0];var b=ps[1];var c=ps[2];
        try{
            h.assertTrue(PackOfCards.deal(c,b,pack()).isEmpty(),"b asked by c");
            h.assertTrue(PackOfCards.deal(a,b,pack()).endsWith(" is at a table already."),"b is asked elsewhere");h.assertTrue(CardTables.at(a.getUUID())==null,"a not sat");
            var far=h.absoluteVec(new Vec3(1.5,2,7.5));c.teleportTo(h.getLevel(),far.x,far.y,far.z,java.util.Set.of(),0,0);
            var t=CardTables.at(c.getUUID());CardTables.act(b,new CardActionPayload(t.id,CardTables.NO,0));
            h.assertTrue(PackOfCards.deal(a,c,pack()).equals(PackOfCards.NOBODY),"too far");h.assertTrue(CardTables.at(a.getUUID())==null,"still nobody sits");
            h.assertTrue(PackOfCards.deal(a,a,pack()).equals(PackOfCards.NOBODY),"not to themselves");
        }finally{done(a,b,c);}
        h.succeed();
    }
    /** Both seats see the one snow, at one age. */
    @GameTest(template="empty",batch="card_players",timeoutTicks=200)
    public static void theSnowIsShared(GameTestHelper h){
        var ps=two(h,2);var a=ps[0];var b=ps[1];
        try{
            PackOfCards.deal(a,b,pack());var t=CardTables.at(a.getUUID());CardTables.act(b,new CardActionPayload(t.id,CardTables.SIT,0));
            var x=CardTables.view(t,a);var y=CardTables.view(t,b);
            h.assertTrue(x.snow()==t.snow&&y.snow()==t.snow&&x.age()==y.age(),"one snow");
            h.assertTrue(x.surface()==Block.getId(Blocks.STONE.defaultBlockState())&&y.surface()==x.surface(),"on the stone floor: "+x.surface());
        }finally{done(a,b);}
        h.succeed();
    }

    // ------------------------------------------------------------------------------------------------ 0.4.798: for emeralds, or for fun
    static int em(ServerPlayer p){return p.getInventory().countItem(Items.EMERALD);}
    static void em(ServerPlayer p,int n){p.getInventory().add(new ItemStack(Items.EMERALD,n));}
    static ItemStack emeraldPack(){var s=pack();PackOfCards.emeralds(s,true);return s;}
    static void act(ServerPlayer p,CardTables.Table t,int action,int arg){CardTables.act(p,new CardActionPayload(t.id,action,arg));}
    static void stakeOn(GameTestHelper h,CardTables.Table t,ServerPlayer p,String label,int out){
        var v=CardTables.view(t,p);int i=v.stakes().indexOf(label);h.assertTrue(v.mine()&&i>=0,"may stake "+label+": "+v.stakes());
        t.a=InBetween.card(5,0);t.b=InBetween.card(10,1);t.force=out;act(p,t,CardTables.STAKE,i);
    }

    /** Used in the air, the pack turns between for fun and for emeralds and says so; the lid says which, under what is signed. */
    @GameTest(template="empty",batch="card_emeralds",timeoutTicks=200)
    public static void thePackSaysWhatItIsFor(GameTestHelper h){
        var a=two(h,1)[0];
        try{
            var s=pack();h.assertFalse(PackOfCards.emeralds(s),"for fun at first");
            h.assertTrue(PackOfCards.toggle(a,s).equals(PackOfCards.FOR_EMERALDS)&&PackOfCards.emeralds(s),"for emeralds");
            var lore=s.get(DataComponents.LORE);h.assertTrue(lore!=null&&lore.lines().size()==3&&lore.lines().get(2).getString().equals(PackOfCards.EMERALDS_LORE),"the lid says so");
            h.assertTrue(lore.lines().get(1).getString().equals(LowryCards.INSCRIPTION[0]),"still signed");
            h.assertTrue(PackOfCards.toggle(a,s).equals(PackOfCards.FOR_FUN)&&!PackOfCards.emeralds(s),"for fun again");
            h.assertTrue(s.get(DataComponents.LORE).lines().size()==2,"the lid as signed");
        }finally{done(a);}
        h.succeed();
    }
    /** For emeralds: one each in from what they carry; a win takes from the pot; the post pays double; getting up ends it, and the pot is
     * shared between the two. */
    @GameTest(template="empty",batch="card_emeralds",timeoutTicks=200)
    public static void playedForEmeralds(GameTestHelper h){
        var ps=two(h,2);var a=ps[0];var b=ps[1];
        try{
            em(a,10);em(b,10);
            h.assertTrue(PackOfCards.deal(a,b,emeraldPack()).isEmpty(),"asked");var t=CardTables.at(a.getUUID());
            h.assertTrue(t.emeralds&&CardTables.view(t,a).title().equals("Ro's pack, for emeralds"),"the title says so: "+CardTables.view(t,a).title());
            h.assertTrue(CardTables.view(t,b).said().endsWith(" deals you in, for emeralds."),"the ask says so: "+CardTables.view(t,b).said());
            act(b,t,CardTables.SIT,0);
            h.assertTrue(t.pot==2&&em(a)==9&&em(b)==9,"one each in: "+t.pot+" "+em(a)+" "+em(b));
            h.assertTrue(CardTables.view(t,a).seats().startsWith("Emeralds: "),"the seats count emeralds: "+CardTables.view(t,a).seats());
            stakeOn(h,t,a,"Stake 2",InBetween.WIN);h.assertTrue(em(a)==11&&t.pot==0,"the pot won: "+em(a)+" "+t.pot);
            h.assertTrue(t.said.endsWith("They take 2 emeralds."),"said: "+t.said);
            act(a,t,CardTables.AGAIN,0);h.assertTrue(b.getUUID().equals(t.turnId())&&t.pot==2&&em(a)==10&&em(b)==8,"one each in again: "+t.pot+" "+em(a)+" "+em(b));
            stakeOn(h,t,b,"Stake 1",InBetween.POST);h.assertTrue(em(b)==6&&t.pot==4,"the post pays double: "+em(b)+" "+t.pot);
            act(b,t,CardTables.LEAVE,0);h.assertFalse(CardTables.open(t),"the game over");
            h.assertTrue(em(a)==12&&em(b)==8,"the pot shared out: "+em(a)+" "+em(b));
        }finally{done(a,b);}
        h.succeed();
    }
    /** Nothing to stake, no game: a holder with none is told; one asked with none cannot sit. */
    @GameTest(template="empty",batch="card_emeralds",timeoutTicks=200)
    public static void noEmeraldsNoGame(GameTestHelper h){
        var ps=two(h,2);var a=ps[0];var b=ps[1];
        try{
            h.assertTrue(PackOfCards.deal(a,b,emeraldPack()).equals(CardTables.NO_EMERALDS),"the holder has none");h.assertTrue(CardTables.at(a.getUUID())==null,"no table");
            em(a,5);h.assertTrue(PackOfCards.deal(a,b,emeraldPack()).isEmpty(),"asked");var t=CardTables.at(a.getUUID());
            h.assertTrue(PackOfCards.deal(a,b,pack()).equals(CardTables.FOR_EMERALDS_GAME),"the game dealt is for emeralds");
            act(b,t,CardTables.SIT,0);h.assertTrue(CardTables.at(b.getUUID())==null,"one with none does not sit");h.assertFalse(CardTables.open(t),"nobody else asked: the table closes");
            h.assertTrue(em(a)==5,"nothing moved");
        }finally{done(a,b);}
        h.succeed();
    }
    /** Of three, one who gets up leaves what they put in; the last two share it when the game ends. */
    @GameTest(template="empty",batch="card_emeralds",timeoutTicks=200)
    public static void whoGetsUpLeavesTheirPart(GameTestHelper h){
        var ps=two(h,3);var a=ps[0];var b=ps[1];var c=ps[2];
        // Within four blocks of the holder, as a pack deals.
        var near=h.absoluteVec(new Vec3(1.5,2,4.5));c.teleportTo(h.getLevel(),near.x,near.y,near.z,java.util.Set.of(),0,0);
        try{
            for(var p:ps)em(p,10);
            PackOfCards.deal(a,b,emeraldPack());var t=CardTables.at(a.getUUID());h.assertTrue(PackOfCards.deal(a,c,emeraldPack()).isEmpty(),"c asked too");
            act(b,t,CardTables.SIT,0);act(c,t,CardTables.SIT,0);h.assertTrue(t.seats.size()==3&&t.pot==2,"three sit: "+t.seats.size()+" "+t.pot);
            stakeOn(h,t,a,"Stake 1",InBetween.LOSE);h.assertTrue(em(a)==8&&t.pot==3,"a loses one: "+em(a)+" "+t.pot);
            act(a,t,CardTables.LEAVE,0);h.assertTrue(CardTables.open(t)&&t.pot==3&&em(a)==8,"the game goes on, the pot kept");
            act(b,t,CardTables.LEAVE,0);h.assertFalse(CardTables.open(t),"under two, it ends");
            h.assertTrue(em(a)==8&&em(b)+em(c)==22&&Math.abs(em(b)-em(c))<=2,"shared by the last two: "+em(b)+" "+em(c));
        }finally{done(a,b,c);}
        h.succeed();
    }
    /** A seat who dies has no share: the one left takes the pot. */
    @GameTest(template="empty",batch="card_emeralds",timeoutTicks=200)
    public static void theDeadHaveNoShare(GameTestHelper h){
        var ps=two(h,2);var a=ps[0];var b=ps[1];
        try{
            em(a,10);em(b,10);PackOfCards.deal(a,b,emeraldPack());var t=CardTables.at(a.getUUID());act(b,t,CardTables.SIT,0);
            b.setHealth(0);CardTables.tick(a.server);b.setHealth(20);
            h.assertFalse(CardTables.open(t),"over");h.assertTrue(em(a)==11&&em(b)==9,"the pot to the living: "+em(a)+" "+em(b));
        }finally{done(a,b);}
        h.succeed();
    }
    /** Everyone gone at once: the pot is left on what they played on. */
    @GameTest(template="empty",batch="card_emeralds",timeoutTicks=200)
    public static void thePotIsLeftWhereItWasPlayed(GameTestHelper h){
        var ps=two(h,2);var a=ps[0];var b=ps[1];var s=a.server;
        em(a,10);em(b,10);PackOfCards.deal(a,b,emeraldPack());var t=CardTables.at(a.getUUID());act(b,t,CardTables.SIT,0);
        s.getPlayerList().remove(a);s.getPlayerList().remove(b);CardTables.tick(s);
        h.assertFalse(CardTables.open(t),"over");
        int n=0;for(var e:h.getLevel().getEntitiesOfClass(net.minecraft.world.entity.item.ItemEntity.class,new net.minecraft.world.phys.AABB(h.absolutePos(BlockPos.ZERO)).inflate(12)))
            if(e.getItem().is(Items.EMERALD)){n+=e.getItem().getCount();e.discard();}
        h.assertTrue(n==2,"two on the floor: "+n);
        h.succeed();
    }
    /** For fun, nobody's emeralds move. */
    @GameTest(template="empty",batch="card_emeralds",timeoutTicks=200)
    public static void forFunNothingMoves(GameTestHelper h){
        var ps=two(h,2);var a=ps[0];var b=ps[1];
        try{
            em(a,10);em(b,10);PackOfCards.deal(a,b,pack());var t=CardTables.at(a.getUUID());act(b,t,CardTables.SIT,0);
            h.assertFalse(t.emeralds,"for fun");h.assertFalse(CardTables.view(t,b).seats().contains("Emeralds"),"shells: "+CardTables.view(t,b).seats());
            stakeOn(h,t,a,"Stake 2",InBetween.LOSE);act(a,t,CardTables.LEAVE,0);
            h.assertTrue(em(a)==10&&em(b)==10,"the emeralds untouched: "+em(a)+" "+em(b));
        }finally{done(a,b);}
        h.succeed();
    }
    /** The server stopping: the pot shared out while they are still here. */
    @GameTest(template="empty",batch="card_stop",timeoutTicks=200)
    public static void stoppingSharesThePot(GameTestHelper h){
        var ps=two(h,2);var a=ps[0];var b=ps[1];
        try{
            em(a,10);em(b,10);PackOfCards.deal(a,b,emeraldPack());var t=CardTables.at(a.getUUID());act(b,t,CardTables.SIT,0);h.assertTrue(t.pot==2,"one each in");
            CardTables.stopping(a.server);h.assertFalse(CardTables.open(t),"closed");h.assertTrue(em(a)==10&&em(b)==10,"each has theirs back: "+em(a)+" "+em(b));
        }finally{done(a,b);}
        h.succeed();
    }
    /** The final review of 0.4.798: only emeralds that leave a seat go into the pot. One whose emeralds are all in the crafting grid or on
     * the cursor puts nothing in, and keeps them. */
    @GameTest(template="empty",batch="card_emeralds",timeoutTicks=200)
    public static void onlyWhatLeavesGoesIn(GameTestHelper h){
        var ps=two(h,3);var a=ps[0];var b=ps[1];var c=ps[2];
        var near=h.absoluteVec(new Vec3(1.5,2,4.5));c.teleportTo(h.getLevel(),near.x,near.y,near.z,java.util.Set.of(),0,0);
        try{
            for(var p:ps)em(p,10);
            PackOfCards.deal(a,b,emeraldPack());var t=CardTables.at(a.getUUID());PackOfCards.deal(a,c,emeraldPack());
            act(b,t,CardTables.SIT,0);act(c,t,CardTables.SIT,0);h.assertTrue(t.seats.size()==3&&t.pot==2,"three sit: "+t.pot);
            c.getInventory().clearContent();c.inventoryMenu.getCraftSlots().setItem(0,new ItemStack(Items.EMERALD,5));c.inventoryMenu.setCarried(new ItemStack(Items.EMERALD,5));
            stakeOn(h,t,a,"Stake 2",InBetween.WIN);int all=em(a)+em(b)+t.pot;
            act(a,t,CardTables.AGAIN,0);
            h.assertTrue(t.pot==2&&em(a)+em(b)+t.pot==all,"one each in from the two who carry some, nothing made: "+t.pot+", "+(em(a)+em(b)+t.pot)+" of "+all);
            h.assertTrue(c.inventoryMenu.getCraftSlots().getItem(0).getCount()==5&&c.inventoryMenu.getCarried().getCount()==5,"c's are where they were");
        }finally{c.inventoryMenu.setCarried(ItemStack.EMPTY);c.inventoryMenu.getCraftSlots().clearContent();done(a,b,c);}
        h.succeed();
    }
    /** The final review of 0.4.798: a pot the server lost without stopping (a crash) is kept with the world, and shared out among its seats
     * when the server starts again, each as they come back. */
    @GameTest(template="empty",batch="card_stop",timeoutTicks=200)
    public static void aCrashGivesThePotBack(GameTestHelper h){
        var ps=two(h,2);var a=ps[0];var b=ps[1];
        try{
            em(a,10);em(b,10);PackOfCards.deal(a,b,emeraldPack());var t=CardTables.at(a.getUUID());act(b,t,CardTables.SIT,0);
            h.assertTrue(t.pot==2&&em(a)==9&&em(b)==9,"one each in");
            CardTables.forgetAll();h.assertFalse(CardTables.open(t),"the tables gone with the process");
            CardTables.started(a.server);CardTables.back(a);
            h.assertTrue(em(a)==10&&em(b)==9,"a has theirs back as they come in: "+em(a)+" "+em(b));
            CardTables.back(b);CardTables.back(a);
            h.assertTrue(em(a)==10&&em(b)==10,"b too, and only once: "+em(a)+" "+em(b));
        }finally{CardTables.forgetAll();done(a,b);}
        h.succeed();
    }
    /** 0.4.826: someone with a chest open is not dealt in over it: the holder is told, and the chest stays open; shut, they are asked. */
    @GameTest(template="empty",batch="card_players",timeoutTicks=200)
    public static void notOutOfAnOpenChest(GameTestHelper h){
        var ps=two(h,2);var a=ps[0];var b=ps[1];
        try{
            b.openMenu(new net.minecraft.world.SimpleMenuProvider((id,inv,p)->net.minecraft.world.inventory.ChestMenu.threeRows(id,inv),net.minecraft.network.chat.Component.literal("Chest")));
            var open=b.containerMenu;h.assertTrue(open!=b.inventoryMenu,"a chest open");
            var said=PackOfCards.deal(a,b,pack());h.assertTrue(said.equals(b.getGameProfile().getName()+" is busy."),"the holder is told: \""+said+"\"");
            h.assertTrue(CardTables.at(a.getUUID())==null&&b.containerMenu==open,"no table, and the chest still open");
            b.closeContainer();h.assertTrue(PackOfCards.deal(a,b,pack()).isEmpty(),"asked once it is shut");
        }finally{b.closeContainer();done(a,b);}
        h.succeed();
    }
    /** 0.4.826: one has lost their last shells into the pot: the other is not said to have every shell while most of them lie there. */
    @GameTest(template="empty",batch="card_players",timeoutTicks=200)
    public static void theLastWithShells(GameTestHelper h){
        var ps=two(h,2);var a=ps[0];var b=ps[1];
        try{
            PackOfCards.deal(a,b,pack());var t=CardTables.at(a.getUUID());act(b,t,CardTables.SIT,0);
            stakeOn(h,t,a,"Stake 2",InBetween.LOSE);act(a,t,CardTables.AGAIN,0);
            stakeOn(h,t,b,"Stake 2",InBetween.POST);act(b,t,CardTables.AGAIN,0);
            act(a,t,CardTables.PASS,0);stakeOn(h,t,b,"Stake 5",InBetween.POST);act(b,t,CardTables.AGAIN,0);
            act(a,t,CardTables.PASS,0);stakeOn(h,t,b,"Stake 5",InBetween.LOSE);
            int held=t.shells.get(a.getUUID()),pot=t.pot;h.assertTrue(t.shells.get(b.getUUID())==0&&pot>held,"one out, and most of the shells in the pot: "+t.shells+" "+pot);
            act(b,t,CardTables.AGAIN,0);
            h.assertFalse(t.said.contains("every shell"),"holding "+held+" with "+pot+" in the pot: "+t.said);
            h.assertTrue(t.said.startsWith(a.getGameProfile().getName()+" is the last with shells. A new game."),"said: "+t.said);
        }finally{done(a,b);}
        h.succeed();
    }
}
