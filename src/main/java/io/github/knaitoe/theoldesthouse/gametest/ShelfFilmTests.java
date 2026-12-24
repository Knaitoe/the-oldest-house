package io.github.knaitoe.theoldesthouse.gametest;

import io.github.knaitoe.theoldesthouse.TheOldestHouse;
import io.github.knaitoe.theoldesthouse.labyrinth.*;
import io.github.knaitoe.theoldesthouse.network.ShelfFilmPayload;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.gametest.framework.*;
import net.minecraft.network.protocol.common.ClientboundCustomPayloadPacket;
import net.minecraft.network.protocol.game.ClientboundSoundPacket;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.entity.player.PlayerInteractEvent;
import net.neoforged.neoforge.gametest.*;

/**
 * 0.4.831: the films on the closed shop's shelves (docs/WORK_PRINT_0_4_203.md). Six cases still have their tapes in them. One put into the deck in the back room plays for
 * everybody who is there, from the same moment, with its sounds; the story's own tape goes before it; and the case can be carried home, to a set of the reader's own.
 */
@GameTestHolder(TheOldestHouse.MOD_ID+"_literary") @PrefixGameTestTemplate(false)
public final class ShelfFilmTests {
    private ShelfFilmTests(){}
    private static final LabyrinthPlace P=LabyrinthPlace.WORK_PRINT;
    private static LiteraryTests.Fixture active;private static NativeTestChunks ground;private static final List<ServerPlayer> AT_HOME=new ArrayList<>();
    private static LiteraryTests.Fixture fixture(GameTestHelper h){close();active=new LiteraryTests.Fixture(h);return active;}
    private static void close(){
        if(active!=null){active.close();active=null;}if(ground!=null){ground.close();ground=null;}
        for(var p:AT_HOME)NativeTestPlayers.remove(p);AT_HOME.clear();ShelfFilms.clearAll();
    }
    private static ItemStack cased(ShelfFilm film){return new ItemStack(WorkPrintRegistry.FILMS.get(film).get());}
    private static int carried(ServerPlayer p,ShelfFilm film){return p.getInventory().countItem(WorkPrintRegistry.FILMS.get(film).get());}
    private static int stage(ServerLevel l,BlockPos at){return l.getBlockState(at).getValue(WorkPrintBlock.STAGE);}
    private static void hand(ServerPlayer p,ItemStack s){p.setItemInHand(InteractionHand.MAIN_HAND,s);}
    private static String said(ServerPlayer p){NativeTestPlayers.flush(p);return String.join(" / ",NativeTestPlayers.messages(p));}
    /** What a player was sent since anybody last asked: of the sets round them, the latest last, and what came out of those sets. */
    private record News(List<ShelfFilmPayload> told,List<ClientboundSoundPacket> heard){
        ShelfFilmPayload last(){return told.isEmpty()?null:told.getLast();}
        boolean of(ShelfFilm film){for(var t:told)if(t.reel()==film)return true;return false;}
        boolean over(){return !told.isEmpty()&&told.getLast().reel()==null;}
    }
    private static News news(ServerPlayer p){
        NativeTestPlayers.flush(p);var told=new ArrayList<ShelfFilmPayload>();var heard=new ArrayList<ClientboundSoundPacket>();
        for(var packet:NativeTestPlayers.packets(p)){
            if(packet instanceof ClientboundSoundPacket s&&s.getSource()==SoundSource.RECORDS)heard.add(s);
            else if(packet instanceof ClientboundCustomPayloadPacket c&&c.payload() instanceof ShelfFilmPayload t)told.add(t);
        }
        return new News(told,heard);
    }
    /** A hand on the middle of a case on its shelf. */
    private static void browse(ServerPlayer p,BlockPos shelf,int which){
        var s=p.level().getBlockState(shelf);var side=s.getValue(WorkPrintBlock.FACING);p.moveTo(shelf.getX()+.5+side.getStepX()*1.5,Math.floor(p.getY()),shelf.getZ()+.5+side.getStepZ()*1.5);
        NeoForge.EVENT_BUS.post(new PlayerInteractEvent.RightClickBlock(p,InteractionHand.MAIN_HAND,shelf,new BlockHitResult(VideoCases.middle(s,which).add(shelf.getX(),shelf.getY(),shelf.getZ()),side,shelf,false)));
    }

    /** Each film as it is written: shot after shot without a gap, every line up long enough to be read and alone, every sound inside it; and its case is on a shelf. */
    @GameTest(template="empty")
    public static void everyFilmIsWrittenWholeAndStandsOnAShelf(GameTestHelper h){
        var shelved=new java.util.HashSet<String>();
        for(var kind:List.of(WorkPrintBlock.Kind.SHELF,WorkPrintBlock.Kind.SHELF_CULT,WorkPrintBlock.Kind.SHELF_NEW))for(int stage=0;stage<4;stage++)
            for(var t:VideoCases.on(WorkPrintBlock.of(kind,Direction.NORTH,stage)))if(t!=null)shelved.add(t.id());
        for(var film:ShelfFilm.values()){
            var name=film.key+": ";int at=0;
            for(var s:film.shots){h.assertTrue(s.start()==at&&s.ticks()>=20,name+s.name()+" begins where the one before it ends, and is there to be seen");at+=s.ticks();}
            h.assertTrue(at==film.length()&&at>=700&&at<=1300,name+"between half a minute and a minute: "+at);
            ShelfFilm.Said before=null;
            for(var line:film.said){
                h.assertTrue(line.from()>=0&&line.to()<=film.length()&&film.at(line.from())==film.at(line.to()-1),name+"said in one shot: "+line.line());
                h.assertTrue(line.to()-line.from()>=Math.max(24,8+line.line().length()*1.15),name+"up long enough to be read: "+line.line()+" "+(line.to()-line.from()));
                h.assertTrue(line.line().length()<=52,name+"no longer than two lines under the picture: "+line.line());
                h.assertTrue(before==null||line.from()>=before.to(),name+"one after the other: "+line.line());before=line;
            }
            h.assertTrue(film.cues.size()>=10,name+"is heard");
            for(var c:film.cues)h.assertTrue(c.at()>=0&&c.at()<film.length()&&c.volume()>0&&c.volume()<=1.3F&&c.pitch()>=.5F&&c.pitch()<=2,name+"a sound inside it, as the game can play it: "+c);
            h.assertTrue(VideoCases.title(film)!=null&&shelved.contains(film.key),name+"its case is on a shelf");
            var item=WorkPrintRegistry.FILMS.get(film).get();h.assertTrue(item.film==film&&ShelfFilms.film(new ItemStack(item))==film,name+"and is a thing to be carried");
            h.assertTrue(net.minecraft.locale.Language.getInstance().getOrDefault(item.getDescriptionId()).equals(VideoCases.title(film).name()),name+"by its own name: "+net.minecraft.locale.Language.getInstance().getOrDefault(item.getDescriptionId()));
        }
        h.succeed();
    }

    /** Six of the cases have their tapes in them: the first hand on one takes it, the next has it already. The others are empty. */
    @GameTest(template="empty",batch="shelf_film_cases",timeoutTicks=2400)
    public static void aCaseWithItsTapeInItCanBeTaken(GameTestHelper h){
        var f=fixture(h);var p=f.player("shelf_film_takes",P);var l=f.in;var b=f.base(P);int taken=0,empty=0;said(p);
        for(var at:BlockPos.betweenClosed(b.offset(-7,0,-8),b.offset(7,1,-2))){
            var s=l.getBlockState(at);var row=VideoCases.on(s);if(row.isEmpty()||!l.getBlockState(at.relative(s.getValue(WorkPrintBlock.FACING))).isAir())continue;
            for(int i=0;i<row.size();i++){
                var title=row.get(i);if(title==null)continue;var film=ShelfFilm.of(title.id());int had=film==null?0:carried(p,film);
                browse(p,at.immutable(),i);var line=said(p);h.assertTrue(line.contains(title.name().toUpperCase(Locale.ROOT)),"still read aloud: "+line);
                if(film==null){empty++;h.assertTrue(line.contains("The case is empty."),"nothing in "+title.name()+": "+line);continue;}
                h.assertTrue(carried(p,film)==1&&!line.contains("empty"),"one of "+title.name()+", whoever asks for how many: "+carried(p,film)+", "+line);if(had==0)taken++;
            }
        }
        h.assertTrue(taken==ShelfFilm.values().length&&empty>=60,"every film there is to be had, and the rest are empty: "+taken+", "+empty);
        h.succeed();
    }
    @AfterBatch(batch="shelf_film_cases") public static void casesDone(ServerLevel l){close();}

    /** Whoever puts it in, everybody in the shop sees it from the same moment and hears it, whoever comes later comes in the middle, and it has nothing to do with the count. */
    @GameTest(template="empty",batch="shelf_film_shop",timeoutTicks=2400)
    public static void aFilmPlaysForEverybodyInTheShop(GameTestHelper h){
        var f=fixture(h);var a=f.player("shelf_film_a",P);var c=f.player("shelf_film_c",P);var l=f.in;var b=f.base(P);var crt=b.offset(WorkPrintShop.CRT);var film=ShelfFilm.HIM;
        long[] start={0};ServerPlayer[] late=new ServerPlayer[2];
        h.startSequence().thenExecute(()->{
            f.at(c,P,1.5,0,-17);hand(a,cased(film));news(a);news(c);f.click(a,P,WorkPrintShop.CART);start[0]=l.getGameTime();
            h.assertTrue(ShelfFilms.on(l,crt)==film&&stage(l,crt)==2&&stage(l,b.offset(WorkPrintShop.CART))==1,"the tape is in the deck and the set shows it");
            h.assertTrue(carried(a,film)==1,"the case is still in the hand");
            for(var p:List.of(a,c)){var told=news(p).last();h.assertTrue(told!=null&&told.reel()==film&&told.set().equals(crt)&&told.start()==start[0],"both are told, and from when: "+told);}
        }).thenIdle(45).thenExecute(()->{
            h.assertTrue(stage(l,crt)==2&&stage(l,b.offset(WorkPrintShop.CART))==1&&ShelfFilms.at(l,crt)==l.getGameTime()-start[0],"it runs on, by the world's own clock: "+ShelfFilms.at(l,crt));
            int said=0;for(var cue:film.cues)if(cue.at()<=ShelfFilms.at(l,crt))said++;
            for(var p:List.of(a,c)){var n=news(p);h.assertTrue(said>0&&n.heard().size()==said,"both hear all of it so far: "+n.heard().size()+" of "+said);h.assertTrue(n.told().isEmpty(),"and are told once: "+n.told());}
            late[0]=f.player("shelf_film_late",P);
            // Whoever leaves the game in the middle of it and comes back is told again.
            NativeTestPlayers.remove(c);f.players.remove(c);late[1]=NativeTestPlayers.survival(h,"shelf_film_c",c.getUUID());f.players.add(late[1]);
            late[1].teleportTo(l,b.getX()+1.5,b.getY(),b.getZ()-17,180,0);late[1].hasChangedDimension();late[1].setNoGravity(true);
        }).thenIdle(1).thenWaitUntil(()->{
            for(var p:late){var told=news(p).last();if(told!=null){h.assertTrue(told.reel()==film&&told.start()==start[0],"the same film from the same moment: "+told);p.addTag("shelf_film_told");}}
            for(var p:late)h.assertTrue(p.getTags().contains("shelf_film_told"),"waiting for whoever comes later to be told");
        }).thenExecute(()->{
            hand(a,ItemStack.EMPTY);news(a);news(late[0]);f.click(a,P,WorkPrintShop.CRT);
            h.assertTrue(ShelfFilms.on(l,crt)==null&&stage(l,crt)==1&&stage(l,b.offset(WorkPrintShop.CART))==0,"an empty hand takes the tape out, and there is snow again");
            h.assertTrue(news(a).over()&&news(late[0]).over(),"everybody is told that it is over");
            var own=f.own(a,P);h.assertTrue(!own.contains("FirstDay")&&own.getInt("Viewings")==0&&!own.getBoolean("Ringing"),"and no count begins with it: "+own);
        }).thenSucceed();
    }
    @AfterBatch(batch="shelf_film_shop") public static void shopDone(ServerLevel l){close();}

    /** Whoever has put a tape in has its case in the hand, and sits down with it. */
    @GameTest(template="empty",batch="shelf_film_seat",timeoutTicks=2400)
    public static void oneSitsDownWithTheCaseInTheHand(GameTestHelper h){
        var f=fixture(h);var p=f.player("shelf_film_sits",P);var chair=f.base(P).offset(1,0,-18);p.moveTo(chair.getX()+.5,chair.getY(),chair.getZ()+1.5,180,40);
        java.util.function.Consumer<ItemStack> sit=held->{hand(p,held);p.gameMode.useItemOn(p,f.in,p.getMainHandItem(),InteractionHand.MAIN_HAND,new BlockHitResult(Vec3.atCenterOf(chair),Direction.SOUTH,chair,false));};
        sit.accept(new ItemStack(net.minecraft.world.item.Items.TORCH));h.assertTrue(!p.isPassenger(),"with anything else in it, not: as at every other seat");
        sit.accept(cased(ShelfFilm.HIM));h.assertTrue(p.isPassenger()&&carried(p,ShelfFilm.HIM)==1,"in the chair, the case still in the hand");
        h.succeed();
    }
    @AfterBatch(batch="shelf_film_seat") public static void seatDone(ServerLevel l){close();}

    /** From its first tick to its last, with every sound in it once, and then the set goes back to its snow by itself. */
    @GameTest(template="empty",batch="shelf_film_end",timeoutTicks=2400)
    public static void aFilmRunsToItsEnd(GameTestHelper h){
        var f=fixture(h);var p=f.player("shelf_film_sees",P);var l=f.in;var b=f.base(P);var crt=b.offset(WorkPrintShop.CRT);var film=ShelfFilm.HIM;long[] start={0};
        h.startSequence().thenExecute(()->{hand(p,cased(film));f.click(p,P,WorkPrintShop.CRT);start[0]=l.getGameTime();h.assertTrue(ShelfFilms.on(l,crt)==film,"it plays");f.at(p,P,.5,0,-17);news(p);})
            .thenWaitUntil(()->h.assertTrue(ShelfFilms.on(l,crt)==null,"waiting for the end of it: "+ShelfFilms.at(l,crt)))
            .thenExecute(()->{
                long ran=l.getGameTime()-start[0];h.assertTrue(ran>=film.length()&&ran<=film.length()+2,"as long as it is: "+ran+" of "+film.length());
                var n=news(p);h.assertTrue(n.heard().size()==film.cues.size(),"every sound of it once: "+n.heard().size()+" of "+film.cues.size());h.assertTrue(n.over(),"and told that it is over");
                h.assertTrue(stage(l,crt)==1,"snow again");
            }).thenSucceed();
    }
    @AfterBatch(batch="shelf_film_end") public static void endDone(ServerLevel l){close();}

    /** The deck is the story's first of all: its tape puts a film from the shelf out for everybody, and while it runs no case is taken in. */
    @GameTest(template="empty",batch="shelf_film_yields",timeoutTicks=2400)
    public static void theStorysOwnTapeGoesFirst(GameTestHelper h){
        var f=fixture(h);var a=f.player("shelf_film_first",P);var c=f.player("shelf_film_tape",P);var l=f.in;var b=f.base(P);var crt=b.offset(WorkPrintShop.CRT);
        h.startSequence().thenExecute(()->{
            hand(a,cased(ShelfFilm.MINING));f.click(a,P,WorkPrintShop.CART);h.assertTrue(ShelfFilms.on(l,crt)==ShelfFilm.MINING,"a film from the shelf plays");
            hand(a,cased(ShelfFilm.QUIET));news(a);f.click(a,P,WorkPrintShop.CART);h.assertTrue(ShelfFilms.on(l,crt)==ShelfFilm.QUIET&&news(a).last().reel()==ShelfFilm.QUIET&&carried(a,ShelfFilm.QUIET)==1,"another case, another film");
            f.click(c,P,WorkPrintShop.RETURNS);h.assertTrue(c.getInventory().countItem(WorkPrintRegistry.TAPE.get())==1,"a friend has the tape without a label");
            for(int i=0;i<c.getInventory().getContainerSize();i++)if(c.getInventory().getItem(i).is(WorkPrintRegistry.TAPE.get())){var tape=c.getInventory().getItem(i).copy();c.getInventory().setItem(i,ItemStack.EMPTY);hand(c,tape);break;}
            news(a);f.click(c,P,WorkPrintShop.CART);
            h.assertTrue(WorkPrint.viewing(c.getUUID())&&ShelfFilms.on(l,crt)==null,"it plays, and the film from the shelf does not");h.assertTrue(news(a).over(),"whoever was watching that is told");
            said(a);f.click(a,P,WorkPrintShop.CART);h.assertTrue(ShelfFilms.on(l,crt)==null&&carried(a,ShelfFilm.QUIET)==1&&said(a).contains("Somebody else's tape is playing."),"and none is taken in until it is over");
        }).thenIdle(25).thenExecute(()->h.assertTrue(stage(l,crt)==2&&stage(l,b.offset(WorkPrintShop.CART))==1&&WorkPrint.viewing(c.getUUID()),"the tape runs on"))
        .thenExecute(()->WorkPrint.fastForward(c,WorkPrint.REEL_TICKS)).thenWaitUntil(()->h.assertTrue(!WorkPrint.viewing(c.getUUID()),"waiting for the end of the tape")).thenIdle(25).thenExecute(()->{
            f.click(a,P,WorkPrintShop.CART);h.assertTrue(ShelfFilms.on(l,crt)==ShelfFilm.QUIET,"and then it can be put in again");news(a);
            hand(c,new ItemStack(WorkPrintRegistry.COPY.get()));f.click(c,P,WorkPrintShop.CART);
            h.assertTrue(WorkPrint.viewing(c.getUUID())&&ShelfFilms.on(l,crt)==null&&news(a).over(),"a copy that somebody has made of the tape goes first as well");
        }).thenSucceed();
    }
    @AfterBatch(batch="shelf_film_yields") public static void yieldsDone(ServerLevel l){close();}

    /** Snow shows hands on the glass to whoever has had the last call and stays before it. A film does not. */
    @GameTest(template="empty",batch="shelf_film_snow",timeoutTicks=2400)
    public static void aFilmIsNotTheSnowBehindIt(GameTestHelper h){
        var f=fixture(h);var p=f.player("shelf_film_snow",P);var l=f.in;var crt=f.base(P).offset(WorkPrintShop.CRT);
        h.startSequence().thenExecute(()->{
            var own=f.own(p,P);own.putBoolean("LastCallHeard",true);LiteraryVignettes.save(f.data(),p.getUUID(),P,own);
            hand(p,cased(ShelfFilm.CHICKENS));f.click(p,P,WorkPrintShop.CART);f.at(p,P,.5,0,-18);f.look(p,crt);
        }).thenIdle(45).thenExecute(()->{
            h.assertTrue(ShelfFilms.on(l,crt)==ShelfFilm.CHICKENS&&f.own(p,P).getInt("SnowWatched")==0,"with a film on there is no snow to be watched: "+f.own(p,P).getInt("SnowWatched"));
            hand(p,ItemStack.EMPTY);f.click(p,P,WorkPrintShop.CART);f.at(p,P,.5,0,-18);f.look(p,crt);
        }).thenIdle(45).thenExecute(()->h.assertTrue(f.own(p,P).getInt("SnowWatched")>0,"without it there is")).thenSucceed();
    }
    @AfterBatch(batch="shelf_film_snow") public static void snowDone(ServerLevel l){close();}

    /** Nobody left in the shop, or the world closed: nothing plays on. */
    @GameTest(template="empty",batch="shelf_film_left",timeoutTicks=2400)
    public static void nothingPlaysOnOnceEverybodyHasGone(GameTestHelper h){
        var f=fixture(h);var p=f.player("shelf_film_goes",P);var l=f.in;var crt=f.base(P).offset(WorkPrintShop.CRT);
        h.startSequence().thenIdle(25).thenExecute(()->{hand(p,cased(ShelfFilm.NOSFERENDER));f.click(p,P,WorkPrintShop.CART);h.assertTrue(ShelfFilms.on(l,crt)==ShelfFilm.NOSFERENDER,"it plays");})
            .thenIdle(25).thenExecute(()->{h.assertTrue(ShelfFilms.on(l,crt)==ShelfFilm.NOSFERENDER,"and plays on while they are there");f.leave(p);})
            .thenIdle(45).thenExecute(()->{h.assertTrue(ShelfFilms.on(l,crt)==null&&stage(l,crt)==1,"the shop is set for its next visitor");f.arrive(p,P);})
            .thenIdle(5).thenExecute(()->{
                f.click(p,P,WorkPrintShop.CART);h.assertTrue(ShelfFilms.on(l,crt)==ShelfFilm.NOSFERENDER,"once more");
                LiteraryVignettes.stopped();h.assertTrue(ShelfFilms.on(l,crt)==null,"a server that stops forgets it");
            }).thenSucceed();
    }
    @AfterBatch(batch="shelf_film_left") public static void leftDone(ServerLevel l){close();}

    /** A set of the reader's own, cut for home from the story's pieces, plays them as well; whoever is near sees it with them. */
    @GameTest(template="empty",batch="shelf_film_home",timeoutTicks=4000)
    public static void aSetAtHomePlaysTheShopsFilmsToo(GameTestHelper h){
        close();var l=h.getLevel();var set=h.absolutePos(new BlockPos(2,2,2));var film=ShelfFilm.HIM;ground=new NativeTestChunks();ground.hold(l,new AABB(set).inflate(20));
        var a=NativeTestPlayers.survival(h,"shelf_film_home");var c=NativeTestPlayers.survival(h,"shelf_film_guest");AT_HOME.addAll(List.of(a,c));long[] start={0};
        Runnable use=()->a.gameMode.useItemOn(a,l,a.getMainHandItem(),InteractionHand.MAIN_HAND,new BlockHitResult(Vec3.atCenterOf(set).add(0,0,-.5),Direction.NORTH,set,false));
        h.startSequence().thenWaitUntil(()->h.assertTrue(ground.ready()&&ground.ticking(),"waiting for the ground")).thenExecute(()->{
            l.setBlockAndUpdate(set,WorkPrintBlock.of(WorkPrintBlock.Kind.CRT,Direction.NORTH));
            for(var p:List.of(a,c)){p.setNoGravity(true);p.moveTo(set.getX()+(p==a?.5:3.5),set.getY(),set.getZ()-2,0,0);news(p);}
            hand(a,cased(film));use.run();start[0]=l.getGameTime();
            h.assertTrue(ShelfFilms.on(l,set)==film&&stage(l,set)==2&&carried(a,film)==1,"the tape is in, the set is on, the case in the hand");
            h.assertTrue(news(a).of(film)&&news(c).of(film),"both are told");
            hand(a,cased(ShelfFilm.QUIET));use.run();h.assertTrue(ShelfFilms.on(l,set)==ShelfFilm.QUIET&&news(c).of(ShelfFilm.QUIET),"another one instead");
            hand(a,ItemStack.EMPTY);use.run();h.assertTrue(ShelfFilms.on(l,set)==null&&stage(l,set)==0&&news(c).over(),"an empty hand takes it out, and the set is dark as it was before both");
            hand(a,cased(film));use.run();h.assertTrue(ShelfFilms.on(l,set)==film,"and in again");
            l.setBlockAndUpdate(set,Blocks.AIR.defaultBlockState());news(c);
        }).thenIdle(3).thenExecute(()->{
            h.assertTrue(ShelfFilms.on(l,set)==null&&news(c).over(),"a set that is taken down plays nothing");
            l.setBlockAndUpdate(set,WorkPrintBlock.of(WorkPrintBlock.Kind.CRT,Direction.NORTH));use.run();h.assertTrue(stage(l,set)==2,"put up again");
            // The world is closed in the middle of it, and opened again.
            ShelfFilms.clearAll();start[0]=l.getGameTime();
        }).thenIdle(1).thenWaitUntil(()->h.assertTrue(stage(l,set)==0,"waiting for the set to go dark by itself: "+(l.getGameTime()-start[0])))
        .thenExecute(()->{h.assertTrue(l.getGameTime()-start[0]<=100,"within a few seconds");close();}).thenSucceed();
    }
    @AfterBatch(batch="shelf_film_home") public static void homeDone(ServerLevel l){close();}
}
