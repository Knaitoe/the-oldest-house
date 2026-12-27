package io.github.knaitoe.theoldesthouse.gametest;
import io.github.knaitoe.theoldesthouse.TheOldestHouse;
import io.github.knaitoe.theoldesthouse.house.*;
import io.github.knaitoe.theoldesthouse.labyrinth.*;
import java.util.*;
import net.minecraft.core.*;
import net.minecraft.gametest.framework.*;
import net.minecraft.nbt.*;
import net.minecraft.server.level.*;
import net.minecraft.world.*;
import net.minecraft.world.entity.*;
import net.minecraft.world.item.*;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.block.*;
import net.minecraft.world.phys.*;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.entity.player.PlayerInteractEvent;
import net.neoforged.neoforge.gametest.*;

@GameTestHolder(TheOldestHouse.MOD_ID)
@PrefixGameTestTemplate(false)
public final class ClassicsTests {
    private static Fixture listening,haunting,nursery,upgrade,panelEdit;
    static final class Fixture implements AutoCloseable {
        final GameTestHelper h;final ServerLevel l;final BlockPos origin,b;final LabyrinthPlace place;
        final HouseSavedData oldHouse;final LabyrinthData oldData;final List<ServerPlayer> players=new ArrayList<>();final List<BlockPos> held=new ArrayList<>();
        Fixture(GameTestHelper h,int x,LabyrinthPlace place){this.h=h;this.place=place;l=HouseTestLevel.get(h.getLevel().getServer(),HouseDimensions.INTERIOR);oldHouse=HouseSavedData.get(l.getServer());oldData=LabyrinthData.get(l.getServer());origin=new BlockPos(x,80,x);var house=new HouseSavedData();house.markSpawned(origin);house.markInteriorInitialized();l.getServer().overworld().getDataStorage().set("the_oldest_house",house);l.getServer().overworld().getDataStorage().set("the_oldest_house_labyrinth",new LabyrinthData());b=LabyrinthPlaces.base(origin,place);ClassicsRooms.build(l,b,place);LabyrinthBuilder.registerDoors(data(),place,b);data().setBuilt(LabyrinthBuilder.VERSION,origin);IndianLakeRooms.keepLoaded(l,b,place);}
        void hold(BlockPos at){held.add(at.immutable());l.getChunkSource().addRegionTicket(TicketType.PORTAL,new net.minecraft.world.level.ChunkPos(at),3,at);l.getChunk(at);}
        LabyrinthData data(){return LabyrinthData.get(l.getServer());}
        CompoundTag own(ServerPlayer p){return ClassicsVignettes.personal(data(),p.getUUID());}
        ServerPlayer player(String name){var p=NativeTestPlayers.survival(h,name);p.teleportTo(l,b.getX()+.5,b.getY(),b.getZ()-11.5,180,0);p.hasChangedDimension();players.add(p);ClassicsVignettes.onArrive(p,place);return p;}
        void at(ServerPlayer p,double x,double y,double z){p.moveTo(b.getX()+x,b.getY()+y,b.getZ()+z);p.setDeltaMovement(Vec3.ZERO);}
        void click(ServerPlayer p,BlockPos pos){p.moveTo(b.offset(pos).getX()+.5,b.getY(),b.offset(pos).getZ()+2.5);var at=b.offset(pos);NeoForge.EVENT_BUS.post(new PlayerInteractEvent.RightClickBlock(p,InteractionHand.MAIN_HAND,at,new BlockHitResult(at.getCenter(),Direction.SOUTH,at,false)));}
        void read(ServerPlayer p,BlockPos pos){click(p,pos);var menu=(ClassicsVignettes.PageMenu)p.containerMenu;int count=menu.book().get(net.minecraft.core.component.DataComponents.WRITTEN_BOOK_CONTENT).pages().size();h.assertTrue(menu.clickMenuButton(p,100+count-1),"the actual native last page is read");}
        void reload(){var loaded=LabyrinthData.FACTORY.deserializer().apply(data().save(new CompoundTag(),l.registryAccess()),l.registryAccess());l.getServer().overworld().getDataStorage().set("the_oldest_house_labyrinth",loaded);}
        @Override public void close(){for(var at:held)l.getChunkSource().removeRegionTicket(TicketType.PORTAL,new net.minecraft.world.level.ChunkPos(at),3,at);for(var p:players)NativeTestPlayers.remove(p);var entities=new ArrayList<Entity>();for(var e:l.getAllEntities())if(e.blockPosition().distSqr(b)<150*150&&(e instanceof SeanceActor||e instanceof Display.TextDisplay||e instanceof net.minecraft.world.entity.item.ItemEntity))entities.add(e);entities.forEach(Entity::discard);var bounds=IndianLakeRooms.bounds(b,place);for(int x=((int)bounds.minX-1)>>4;x<=((int)bounds.maxX+1)>>4;x++)for(int z=((int)bounds.minZ-1)>>4;z<=((int)bounds.maxZ+1)>>4;z++)l.getChunkSource().removeRegionTicket(TicketType.PORTAL,new net.minecraft.world.level.ChunkPos(x,z),3,b);l.getServer().overworld().getDataStorage().set("the_oldest_house",oldHouse);l.getServer().overworld().getDataStorage().set("the_oldest_house_labyrinth",oldData);LabyrinthBuilder.clearAll();}
    }
    private static void entranceIsWalkable(Fixture f){for(int z=0;z>=-10;z--){var at=f.b.offset(0,0,z);f.h.assertTrue(f.l.noCollision(null,new AABB(at.getX()+.2,at.getY()+.01,at.getZ()+.2,at.getX()+.8,at.getY()+1.8,at.getZ()+.8)),"the real native player body walks from the entry through the landing into "+f.place.id()+" at "+z);}}
    @AfterBatch(batch="classic_listening") public static void c1(ServerLevel l){if(listening!=null){listening.close();listening=null;}}
    @AfterBatch(batch="classic_haunting") public static void c2(ServerLevel l){if(haunting!=null){haunting.close();haunting=null;}}
    @AfterBatch(batch="classic_nursery") public static void c3(ServerLevel l){if(nursery!=null){nursery.close();nursery=null;}}
    @AfterBatch(batch="classic_panel_edit0493") public static void panelEditDone(ServerLevel l){if(panelEdit!=null){panelEdit.close();panelEdit=null;}}
    @GameTest(template="empty",batch="classic_panel_edit0493",timeoutTicks=120)
    public static void anEditedWallpaperSeamDoesNotCrashOrInventAnOriginal(GameTestHelper h){
        panelEdit=new Fixture(h,47500,LabyrinthPlace.WALLPAPER_NURSERY);var f=panelEdit;var p=f.player("pattern_edit_reader");
        var rel=ClassicsRooms.PANELS.getFirst();var at=f.b.offset(rel);f.at(p,rel.getX()+.5,0,rel.getZ()+2.5);
        var before=f.own(p).copy();f.l.setBlock(at,Blocks.GOLD_BLOCK.defaultBlockState(),3);
        var use=new PlayerInteractEvent.RightClickBlock(p,InteractionHand.MAIN_HAND,at,new BlockHitResult(at.getCenter(),Direction.SOUTH,at,false));
        NeoForge.EVENT_BUS.post(use);
        h.assertTrue(!use.isCanceled()&&f.l.getBlockState(at).is(Blocks.GOLD_BLOCK),"an edited block at the old seam is left to its own native interaction without reading a missing wallpaper property");
        h.assertTrue(f.own(p).equals(before)&&WitnessAccount.count(f.data(),p.getUUID())==0,"the edit neither produces a hidden original nor invents personal reading or ending credit");h.succeed();
    }
    /**
     * 0.4.828: each landing ran on past the room's own wall and stood two blocks deep inside the room, a bare box round the door with a gap over
     * it. Its doorstep was a strip of wall, one lone panel sat low in each of its side walls, and its lamp hung at the height of a reader's eyes.
     */
    @GameTest(template="empty") public static void eachLandingEndsAtItsRoomsOwnWall(GameTestHelper h){
        record Room(LabyrinthPlace place,int wall,int half,Block paper,Block foot,Block boards){}
        var l=HouseTestLevel.get(h.getLevel().getServer(),HouseDimensions.INTERIOR);var b=new BlockPos(50700,80,50700);var wrong=new TreeSet<String>();
        for(var r:List.of(new Room(LabyrinthPlace.SEANCE,-7,10,ClassicsRegistry.SEANCE_WALL.get(),ClassicsRegistry.WAINSCOT.get(),Blocks.DARK_OAK_PLANKS),
                new Room(LabyrinthPlace.WALLPAPER_NURSERY,-6,8,ClassicsRegistry.WALLPAPER.get(),Blocks.STRIPPED_BIRCH_WOOD,Blocks.BIRCH_PLANKS))){
            var plan=BuildBlocks.foreseen(l,()->ClassicsRooms.build(l,b,r.place()));var name=r.place().id();
            java.util.function.Function<BlockPos,net.minecraft.world.level.block.state.BlockState> at=rel->{var s=plan.plannedState(b.offset(rel));return s==null?Blocks.AIR.defaultBlockState():s;};
            for(int x=-5;x<=5;x++)for(int y=0;y<=5;y++)for(int z=r.wall()-2;z<r.wall();z++)if(!at.apply(new BlockPos(x,y,z)).isAir())wrong.add(name+": the landing stands inside the room");
            for(int x=-r.half();x<=r.half();x++)for(int y=0;y<=6;y++){
                if(Math.abs(x)<=1&&y<=3)continue; // the doorway and its frame
                var is=at.apply(new BlockPos(x,y,r.wall()));var ought=y==0?r.foot():y==6?r.boards():r.paper();
                // 0.4.845: asked for by what it shows the room; the nursery's landing has walls of its own on the other side.
                if(!DrawnShapes.face(is,Direction.NORTH).equals(DrawnShapes.face(ought.defaultBlockState(),Direction.NORTH)))wrong.add(name+": "+(y==0?"the wainscot":y==6?"the cornice":"the paper")+" does not run along the whole wall around the door");
            }
            for(int z:new int[]{r.wall(),0})if(!at.apply(new BlockPos(0,-1,z)).is(r.boards()))wrong.add(name+": the doorstep at z "+z+" is "+at.apply(new BlockPos(0,-1,z)).getBlock());
            for(int x:new int[]{-4,4})for(int z=r.wall()+1;z<=-1;z++)if(!at.apply(new BlockPos(x,0,z)).is(r.foot()))wrong.add(name+": the landing's wainscot has gaps");
            int lamp=-1;for(int x=-3;x<=3;x++)for(int y=0;y<=4;y++)for(int z=r.wall()+1;z<=-1;z++)if(at.apply(new BlockPos(x,y,z)).is(Blocks.LANTERN))lamp=y;
            if(lamp<3)wrong.add(name+": the landing's lamp hangs at "+lamp);
        }
        h.assertTrue(wrong.isEmpty(),wrong.size()+": "+String.join("; ",wrong));h.succeed();
    }
    /** 0.4.843: four blocks make the one table. Each had stood on four legs of its own, so that sixteen stood under it where the sitters' knees go. */
    @GameTest(template="empty") public static void theTableTheySitAtStandsOnFourLegs(GameTestHelper h){
        var l=HouseTestLevel.get(h.getLevel().getServer(),HouseDimensions.INTERIOR);var b=new BlockPos(50700,80,50700);var plan=BuildBlocks.foreseen(l,()->ClassicsRooms.build(l,b,LabyrinthPlace.SEANCE));
        var stands=new ArrayList<String>();var seen=new ArrayList<String>();
        for(int x=-1;x<=0;x++)for(int z=-16;z<=-15;z++){
            var s=plan.plannedState(b.offset(x,0,z));h.assertTrue(s!=null&&s.is(ClassicsRegistry.TABLE.get()),"the table stands at "+x+", "+z);
            for(var leg:s.getShape(net.minecraft.world.level.EmptyBlockGetter.INSTANCE,BlockPos.ZERO).toAabbs())if(leg.minY<.01)stands.add(String.format("%.2f, %.2f",x+leg.getCenter().x,z+15+leg.getCenter().z));
            for(var leg:DrawnShapes.of(s).orElseThrow())if(leg.minY<.01)seen.add(String.format("%.2f, %.2f",x+leg.getCenter().x,z+15+leg.getCenter().z));
        }
        var corners=Set.of("-0.88, -0.88","-0.88, 0.88","0.88, -0.88","0.88, 0.88");
        h.assertTrue(stands.size()==4&&Set.copyOf(stands).equals(corners),"one leg at each corner of the whole table: "+stands);
        h.assertTrue(seen.size()==4&&Set.copyOf(seen).equals(corners),"and drawn there: "+seen);h.succeed();
    }
    @GameTest(template="empty") public static void twoCompleteSourcesAppendAndQuotaRoundsUp(GameTestHelper h){
        h.assertTrue(LabyrinthPlace.SEANCE.slot()==40&&LabyrinthPlace.WALLPAPER_NURSERY.slot()==41&&WitnessAccount.Story.values().length==WitnessPool.SOURCES&&WitnessAccount.REQUIRED==WitnessPool.REQUIRED,"two complete native sources append without renumbering the original places");
        for(int y:new int[]{65,80,150,250})for(var place:List.of(LabyrinthPlace.SEANCE,LabyrinthPlace.WALLPAPER_NURSERY)){var o=new BlockPos(0,y,0);var b=LabyrinthPlaces.base(o,place);var slot=LabyrinthPlaces.slotBounds(o,place);h.assertTrue(b!=null&&slot.isInside(b.offset(place.room().minX(),-1,place.room().minZ()))&&slot.isInside(b.offset(place.room().maxX(),7,0)),"new native room and ceiling fit at manor height "+y);}
        h.assertTrue(WitnessAccount.requiredForPoolSize(18)==14&&WitnessAccount.requiredForPoolSize(19)==15,"the new boundary still derives from seventy-five percent");h.succeed();
    }
    @GameTest(template="empty",batch="classic_listening",timeoutTicks=2400) public static void nativeSittingPausesAwayAndRequiresPersonalFinalReading(GameTestHelper h){
        listening=new Fixture(h,46500,LabyrinthPlace.SEANCE);var f=listening;entranceIsWalkable(f);var p=f.player("seance_listener");var peer=f.player("seance_observer");peer.setGameMode(GameType.SPECTATOR);
        h.runAfterDelay(110,()->{h.assertTrue(f.own(p).getInt("ListenTicks")>50,"actual present native sight advances the sitting");f.at(p,30,0,-10);});
        final int[] paused={0};h.runAfterDelay(130,()->paused[0]=f.own(p).getInt("ListenTicks"));
        h.runAfterDelay(160,()->{h.assertTrue(f.own(p).getInt("ListenTicks")==paused[0]&&f.own(peer).getInt("ListenTicks")==0,"away and observer time cannot finish a sitting");f.at(p,.5,0,-11.5);p.setYRot(180);});
        h.succeedWhen(()->{h.assertTrue(f.own(p).getBoolean("SeanceFinished"),"the complete present sitting finishes");h.assertTrue(WitnessAccount.count(f.data(),p.getUUID())==0,"listening alone is not the inspected ending");h.assertTrue(p.getCamera()==p,"borrowed client eyes never replace the native player camera or physically move them");
            var identities=ClassicsVignettes.cast(f.l).stream().map(Entity::getUUID).toList();h.assertTrue(identities.size()==4,"four real actors have persistent native identities");f.read(p,ClassicsRooms.ALBUM);h.assertTrue(WitnessAccount.has(f.data(),p.getUUID(),WitnessAccount.Story.SEANCE)&&!WitnessAccount.has(f.data(),peer.getUUID(),WitnessAccount.Story.SEANCE),"only the actual reader gets this source");
            f.read(p,ClassicsRooms.ALBUM);h.assertTrue(p.getInventory().countItem(ClassicsRegistry.PLANCHETTE.get())==1,"the three-dimensional keepsake is finite");f.reload();h.assertTrue(f.own(p).getBoolean("SeanceFinished")&&identities.equals(ClassicsVignettes.cast(f.l).stream().map(Entity::getUUID).toList()),"saved progression does not restage the native family");});
    }
    @GameTest(template="empty",batch="classic_haunting",timeoutTicks=260) public static void actualDistinctDisturbancesFleeAndShuttersGateTheWing(GameTestHelper h){
        haunting=new Fixture(h,46900,LabyrinthPlace.SEANCE);var f=haunting;var p=f.player("seance_haunter");var peer=f.player("seance_later_reader");f.at(peer,35,0,-10);
        h.runAfterDelay(15,()->{var cast=ClassicsVignettes.cast(f.l);h.assertTrue(cast.size()==4,"the family is at the table");
            for(var a:cast){var chair=f.b.offset(SeanceSeating.CHAIRS.get(a.role()));h.assertTrue(a.seated()&&a.getVehicle() instanceof SeatEntity&&a.getVehicle().blockPosition().equals(chair),"role "+a.role()+" begins on its own actual chair anchor");}
            for(var at:new BlockPos[]{ClassicsRooms.CUPBOARD,ClassicsRooms.GRACE,ClassicsRooms.SITTING,ClassicsRooms.ALBUM})h.assertTrue(f.l.getBlockState(f.b.offset(at)).is(ClassicsRegistry.FITTING.get()),"the drawing room's own furniture stands at "+at);
            f.click(p,ClassicsRooms.CUPBOARD);h.assertTrue(f.l.getBlockState(f.b.offset(ClassicsRooms.CUPBOARD)).getValue(SeanceFittingBlock.OPEN),"the cupboard's doors swing open");
            f.click(p,ClassicsRooms.CUPBOARD);h.assertTrue(!f.l.getBlockState(f.b.offset(ClassicsRooms.CUPBOARD)).getValue(SeanceFittingBlock.OPEN),"and shut again");h.assertTrue(Integer.bitCount(f.own(p).getInt("Disturbances"))==1,"repeated cupboard use cannot invent another disturbance");f.click(p,ClassicsRooms.CANDLES.get(0));f.click(p,ClassicsRooms.CANDLES.get(1));h.assertTrue(f.own(p).getBoolean("SeanceFinished")&&f.data().state(ClassicsVignettes.STATE).getBoolean("SittingEnded"),"two real extinguished candles and a cupboard drive the family out");
            h.assertTrue(!ClassicsVignettes.wingReady(f.l,f.b),"the open shutters and side door block the locked wing");for(var pos:ClassicsRooms.SHUTTERS){var at=f.b.offset(pos);f.l.setBlock(at,f.l.getBlockState(at).setValue(TrapDoorBlock.OPEN,true),3);}NovelRooms.door(f.l,f.b.offset(-5,0,-22),Direction.SOUTH,Blocks.DARK_OAK_DOOR,false);NovelRooms.door(f.l,f.b.offset(0,0,1),Direction.SOUTH,Blocks.OAK_DOOR,false);
            f.click(p,ClassicsRooms.GATE);h.assertTrue(f.l.getBlockState(f.b.offset(ClassicsRooms.GATE)).getValue(DoorBlock.OPEN),"native closed doors and shutters permit the actual wing entrance");
            f.read(peer,ClassicsRooms.ALBUM);h.assertTrue(!WitnessAccount.has(f.data(),peer.getUUID(),WitnessAccount.Story.SEANCE),"a borrowed shared outcome and an unread sitting do not confer credit");f.read(p,ClassicsRooms.ALBUM);h.assertTrue(WitnessAccount.has(f.data(),p.getUUID(),WitnessAccount.Story.SEANCE),"the person who haunted the family can inspect their own ending");
            var prior=f.own(peer).copy();var borrowed=ItemStack.parseOptional(peer.registryAccess(),f.own(p).getCompound("Original_Album"));ClassicsVignettes.readCollected(peer,borrowed);var borrowedMenu=(ClassicsVignettes.PageMenu)peer.containerMenu;h.assertTrue(borrowedMenu.clickMenuButton(peer,103)&&f.own(peer).equals(prior),"trading the actual original album cannot assign its authorship or reading to a peer");f.at(peer,.5,0,-11.5);peer.setYRot(180);});
        h.runAfterDelay(140,()->{h.assertTrue(f.own(peer).getInt("Exposure")>=100,"a later explorer must actually observe the empty sitting");f.read(peer,ClassicsRooms.GRACE);f.read(peer,ClassicsRooms.SITTING);f.read(peer,ClassicsRooms.ALBUM);h.assertTrue(WitnessAccount.has(f.data(),peer.getUUID(),WitnessAccount.Story.SEANCE)&&f.own(peer).getString("SeanceOutcome").isEmpty(),"the later reader can resolve their own examined aftermath without inheriting the haunting");f.reload();h.assertTrue(WitnessAccount.count(f.data(),peer.getUUID())==1&&WitnessAccount.count(f.data(),p.getUUID())==1,"both personal accounts persist independently");peer.setGameMode(GameType.SPECTATOR);h.assertTrue(!ClassicsVignettes.inside(peer,LabyrinthPlace.SEANCE),"observer mode is authoritative");h.succeed();});
    }
    private static Fixture copied;
    @AfterBatch(batch="classic_copy0557") public static void copyDone(ServerLevel l){SceneInstances.fixtureCap(null);SceneInstances.clear();if(copied!=null){copied.close();copied=null;}}
    /**
     * 0.4.557 (owner, 13 November: "All multiplayer vignettes should be hooked through that system. If full"): four readers at the séance
     * are full to a fifth, never to one of the four. The fifth's door waits while a second house is made ready, a million blocks west, and
     * they go in by its own door. Its family is its own, not the first's; the fifth's three disturbances drive that family out and end
     * that sitting only, while the first family stays seated at their table with nobody's sitting ended; and the door between the rooms
     * carries voices from the first house and nothing from the second.
     */
    @GameTest(template="empty",batch="classic_copy0557",timeoutTicks=24000)
    public static void aFifthReaderIsGivenASeanceHouseOfTheirOwn(GameTestHelper h){
        copied=new Fixture(h,49300,LabyrinthPlace.SEANCE);var f=copied;var P=LabyrinthPlace.SEANCE;var server=f.l.getServer();
        var four=new ServerPlayer[ClassicsVignettes.PLACES];final ServerPlayer[] fifth={null};final BlockPos[] theirs={null};final Set<UUID> firstFamily=new HashSet<>();
        SceneInstances.fixtureCap(1);
        java.util.function.BiConsumer<ServerPlayer,BlockPos> clickThere=(p,rel)->{var at=theirs[0].offset(rel);p.moveTo(at.getX()+.5,theirs[0].getY(),at.getZ()+2.5);NeoForge.EVENT_BUS.post(new PlayerInteractEvent.RightClickBlock(p,InteractionHand.MAIN_HAND,at,new BlockHitResult(at.getCenter(),Direction.SOUTH,at,false)));};
        h.startSequence().thenExecute(()->{
                h.assertTrue(SceneInstances.copyable(P)&&SceneInstances.party(P)==ClassicsVignettes.PLACES&&ClassicsVignettes.PLACES==4,"a séance house has copies, four places to a house: an unseen guest for each of the family");
                // The four face the door, so none of them sits through to the medium's words while the second house is made.
                for(int i=0;i<four.length;i++){four[i]=f.player("seance_copy"+i);four[i].setYRot(0);four[i].setYHeadRot(0);}
                fifth[0]=NativeTestPlayers.survival(h,"seance_copy_fifth");f.players.add(fifth[0]);
                fifth[0].teleportTo(f.l,f.origin.getX()+.5,f.origin.getY()+2,f.origin.getZ()+.5,0,0);fifth[0].setNoGravity(true);fifth[0].setDeltaMovement(Vec3.ZERO);
                h.assertTrue(SceneInstances.held(server,P,0,fifth[0].getUUID())==4&&SceneInstances.held(server,P,0,four[0].getUUID())==3,"the house is full to a fifth, never to one of the four");
                var e=SceneInstances.enter(fifth[0],P);
                h.assertTrue(e.door()==null&&e.waiting()&&SceneInstances.copies(f.data(),P)==1,"the fifth's door waits while a house of their own is made ready: "+e);
            })
            .thenWaitUntil(()->h.assertTrue(ClassicsVignettes.cast(f.l).size()==4,"the first family is at their table"))
            .thenWaitUntil(()->h.assertTrue(SceneInstances.built(f.data(),P,1)&&!SceneInstances.building(),"waiting for the second house to stand"))
            .thenExecute(()->{
                ClassicsVignettes.cast(f.l).forEach(a->firstFamily.add(a.getUUID()));
                theirs[0]=SceneInstances.base(server,P,1);
                h.assertTrue(theirs[0].getX()<=f.b.getX()-SceneInstances.WEST&&theirs[0].getY()==f.b.getY()&&theirs[0].getZ()==f.b.getZ(),"it stands a million blocks west of the first: "+theirs[0]);
                var e=SceneInstances.enter(fifth[0],P);
                h.assertTrue(e.door()!=null&&e.copy()==1&&e.door().id.equals(SceneInstances.doorId(P,1,"entry")),"the fifth goes in by its own door: "+e);
                var room=IndianLakeRooms.bounds(theirs[0],P);
                for(int x=(int)Math.floor(room.minX);x<=(int)Math.ceil(room.maxX)+15;x+=16)for(int z=(int)Math.floor(room.minZ);z<=(int)Math.ceil(room.maxZ)+15;z+=16)f.hold(new BlockPos(Math.min(x,(int)Math.ceil(room.maxX)),theirs[0].getY(),Math.min(z,(int)Math.ceil(room.maxZ))));
                var p=fifth[0];p.setNoGravity(false);p.teleportTo(f.l,theirs[0].getX()+.5,theirs[0].getY(),theirs[0].getZ()-11.5,180,0);p.hasChangedDimension();p.setDeltaMovement(Vec3.ZERO);ClassicsVignettes.onArrive(p,P);
                h.assertTrue(ClassicsVignettes.inside(p,P)&&theirs[0].equals(ClassicsVignettes.base(p,P))&&SceneInstances.of(p,P)==1,"the fifth is in the second house");
                var seen=new StringBuilder();for(var at:new BlockPos[]{ClassicsRooms.CUPBOARD,ClassicsRooms.GRACE,ClassicsRooms.SITTING,ClassicsRooms.ALBUM})seen.append(at.toShortString()).append('=').append(f.l.getBlockState(theirs[0].offset(at))).append(" / ").append(f.l.getBlockState(f.b.offset(at))).append("; ");
                for(var at:new BlockPos[]{ClassicsRooms.CUPBOARD,ClassicsRooms.GRACE,ClassicsRooms.SITTING,ClassicsRooms.ALBUM})h.assertTrue(f.l.getBlockState(theirs[0].offset(at)).is(ClassicsRegistry.FITTING.get()),"the second house's drawing room has its own furniture (second / first): "+seen);
            })
            .thenWaitUntil(()->h.assertTrue(ClassicsVignettes.cast(f.l,1).size()==4,"the second house's family sits down: "+ClassicsVignettes.cast(f.l,1).size()))
            .thenExecute(()->{
                var second=ClassicsVignettes.cast(f.l,1);
                for(var a:second)h.assertTrue(!firstFamily.contains(a.getUUID())&&a.position().distanceTo(Vec3.atCenterOf(theirs[0]))<30,"each of the second family is their own and at their own table: role "+a.role());
                h.assertTrue(ClassicsVignettes.cast(f.l,0).stream().map(Entity::getUUID).collect(java.util.stream.Collectors.toSet()).equals(firstFamily),"and the first family is the first family still");
                var p=fifth[0];clickThere.accept(p,ClassicsRooms.CUPBOARD);clickThere.accept(p,ClassicsRooms.CANDLES.get(0));clickThere.accept(p,ClassicsRooms.CANDLES.get(1));
                h.assertTrue(Integer.bitCount(f.own(p).getInt("Disturbances"))==3&&f.own(p).getBoolean("SeanceFinished"),"three disturbances in the second house are the fifth's own");
                h.assertTrue(ClassicsVignettes.world(f.data(),1).getBoolean("SittingEnded")&&"drove_the_family_out".equals(ClassicsVignettes.world(f.data(),1).getString("SharedOutcome")),"they end the second house's sitting");
                h.assertTrue(!ClassicsVignettes.world(f.data(),0).getBoolean("SittingEnded"),"and not the first's");
                for(var q:four)h.assertTrue(!f.own(q).getBoolean("SeanceFinished")&&f.own(q).getInt("Disturbances")==0,"nobody in the first house is finished by it: "+q.getGameProfile().getName());
                for(var a:ClassicsVignettes.cast(f.l,0))h.assertTrue(a.seated()&&!a.afraid(),"the first family is not frightened by a ghost in another house: role "+a.role());
                h.assertTrue(ClassicsVignettes.familyGone(server,f.data(),theirs[0])&&!ClassicsVignettes.familyGone(server,f.data(),f.b),"the door between the rooms carries nothing from the second house and voices from the first");
                p.moveTo(theirs[0].getX()+.5,theirs[0].getY(),theirs[0].getZ()-11.5);p.setDeltaMovement(Vec3.ZERO);
            })
            .thenWaitUntil(()->h.assertTrue(ClassicsVignettes.world(f.data(),1).getBoolean("Fled0477"),"the second family gets up and leaves their drawing room"))
            .thenExecute(()->{
                for(var a:ClassicsVignettes.cast(f.l,1)){var rel=a.position().subtract(theirs[0].getX(),theirs[0].getY(),theirs[0].getZ());h.assertTrue(rel.x<0&&rel.z< -23&&!a.seated(),"role "+a.role()+" of the second family is in their back room: "+rel);}
                for(var a:ClassicsVignettes.cast(f.l,0))h.assertTrue(a.seated()&&!a.afraid(),"while the first family still sits at their table: role "+a.role());
                h.assertTrue(!ClassicsVignettes.world(f.data(),0).getBoolean("Fled0477")&&!ClassicsVignettes.world(f.data(),0).getBoolean("Fleeing0477"),"and never set off after them");
                var gone=new ArrayList<Entity>();for(var e:f.l.getAllEntities())if(e.blockPosition().distSqr(theirs[0])<150*150&&(e instanceof SeanceActor||e instanceof Display.TextDisplay||e instanceof net.minecraft.world.entity.item.ItemEntity))gone.add(e);gone.forEach(Entity::discard);
            }).thenSucceed();
    }
    private static Fixture flight;
    @AfterBatch(batch="classic_flight0477") public static void flightDone(ServerLevel l){if(flight!=null){flight.close();flight=null;}}
    @GameTest(template="empty",batch="classic_flight0477",timeoutTicks=2400) public static void touchedTheyEachFlinchDrivenOutTheyLeaveAndTheIronDoorIsNotThereForTheGhost(GameTestHelper h){
        flight=new Fixture(h,48700,LabyrinthPlace.SEANCE);var f=flight;var p=f.player("seance_ghost");
        java.util.function.Function<Integer,SeanceActor> role=r->ClassicsVignettes.cast(f.l).stream().filter(a->a.role()==r).findFirst().orElseThrow();
        java.util.function.Function<SeanceActor,String> said=a->f.l.getEntitiesOfClass(Display.TextDisplay.class,a.getBoundingBox().inflate(4),d->d.getTags().contains("SeanceSpeech")&&d.getPersistentData().hasUUID("Speaker")&&d.getPersistentData().getUUID("Speaker").equals(a.getUUID())).stream().map(d->d.saveWithoutId(new CompoundTag()).getString("text")).findFirst().orElse("");
        h.startSequence().thenWaitUntil(()->h.assertTrue(ClassicsVignettes.cast(f.l).size()==4,"the family is seated")).thenExecute(()->{
            var medium=role.apply(0);var daughter=role.apply(3);
            for(var a:List.of(medium,daughter)){f.at(p,a.getX()-f.b.getX(),0,a.getZ()-f.b.getZ()+1.2);NeoForge.EVENT_BUS.post(new PlayerInteractEvent.EntityInteract(p,InteractionHand.MAIN_HAND,a));}
            h.assertTrue(medium.afraid()&&daughter.afraid()&&said.apply(medium).contains("shoulder")&&said.apply(daughter).contains("holding my hand"),"each one touched flinches and says it in their own words");
            h.assertTrue(!f.data().state(ClassicsVignettes.STATE).getBoolean("SittingEnded")&&f.own(p).getInt("Disturbances")==0,"a touch unsettles the sitting but is not one of the disturbances");
            f.click(p,ClassicsRooms.CUPBOARD);f.click(p,ClassicsRooms.CANDLES.get(0));f.click(p,ClassicsRooms.CANDLES.get(1));
            h.assertTrue(f.data().state(ClassicsVignettes.STATE).getBoolean("SittingEnded"),"three disturbances drive them out");f.at(p,.5,0,-11.5);
        }).thenWaitUntil(()->h.assertTrue(f.data().state(ClassicsVignettes.STATE).getBoolean("Fled0477"),"the family gets up and leaves the drawing room")).thenExecute(()->{
            for(var a:ClassicsVignettes.cast(f.l)){var rel=a.position().subtract(f.b.getX(),f.b.getY(),f.b.getZ());h.assertTrue(rel.x<0&&rel.z< -23&&!a.seated()&&a.afraid(),"role "+a.role()+" is in the back room: "+rel);}
            var door=f.l.getBlockState(f.b.offset(-5,0,-22));h.assertTrue(door.getBlock() instanceof DoorBlock&&!door.getValue(DoorBlock.OPEN),"and the last one in shut the door behind them");
            var gate=f.l.getBlockState(f.b.offset(ClassicsRooms.GATE));h.assertTrue(!gate.getValue(DoorBlock.OPEN),"the iron door is still locked");
            p.moveTo(f.b.getX()+ClassicsRooms.GATE.getX()+.5,f.b.getY(),f.b.getZ()-21.3,180,0);p.setYHeadRot(180);p.setDeltaMovement(Vec3.ZERO);
        }).thenWaitUntil(()->h.assertTrue(p.getZ()-f.b.getZ()< -22.5,"leaning into it, the ghost is through: z="+(p.getZ()-f.b.getZ()))).thenExecute(()->{
            h.assertTrue(!f.l.getBlockState(f.b.offset(ClassicsRooms.GATE)).getValue(DoorBlock.OPEN)&&f.own(p).getBoolean("WalkedThrough0477"),"without the door ever opening");
            f.read(p,ClassicsRooms.ALBUM);h.assertTrue(WitnessAccount.has(f.data(),p.getUUID(),WitnessAccount.Story.SEANCE),"and the album on the other side is theirs to read");
        }).thenSucceed();
    }
    private static Fixture bareHand;
    @AfterBatch(batch="classic_hand0826") public static void bareHandDone(ServerLevel l){if(bareHand!=null){bareHand.close();bareHand=null;}}
    /**
     * 0.4.826: only an axe took the paper off, the drawers at the hall take every axe, and nothing in the room said so or held one. A bare
     * hand works a seam loose: twice it lifts a little, the third time it comes away. A seam nobody has seen her behind stays shut.
     */
    @GameTest(template="empty",batch="classic_hand0826",timeoutTicks=2400) public static void aBareHandWorriesTheSeamLoose(GameTestHelper h){
        bareHand=new Fixture(h,50100,LabyrinthPlace.WALLPAPER_NURSERY);var f=bareHand;var p=f.player("nursery_hand");var rel=ClassicsRooms.PANELS.get(0);var at=f.b.offset(rel);
        java.util.function.Supplier<List<String>> worry=()->{NativeTestPlayers.messages(p);f.click(p,rel);NativeTestPlayers.flush(p);return NativeTestPlayers.messages(p);};
        java.util.function.BooleanSupplier peeled=()->f.l.getBlockState(at).getValue(WallpaperPanelBlock.PEELED);
        for(int i=0;i<4;i++){var said=worry.get();h.assertTrue(!peeled.getAsBoolean()&&f.own(p).getInt("Found")==0&&said.stream().anyMatch(m->m.contains("old paste")),"a blind guess lifts nothing, and says so: "+said);}
        f.at(p,rel.getX()+.5,0,-24.5);p.setYRot(180);p.setXRot(0);
        h.startSequence().thenWaitUntil(()->h.assertTrue((f.own(p).getInt("Seen")&1)!=0,"she has been seen behind the first seam")).thenExecute(()->{
            var first=worry.get();h.assertTrue(!peeled.getAsBoolean()&&!first.isEmpty()&&first.stream().noneMatch(m->m.contains("old paste")),"the first touch lifts its edge: "+first);
            var second=worry.get();h.assertTrue(!peeled.getAsBoolean()&&!second.isEmpty()&&!second.equals(first),"the second a little more: "+second);
            worry.get();h.assertTrue(peeled.getAsBoolean()&&f.own(p).getInt("Found")==1&&p.containerMenu instanceof ClassicsVignettes.PageMenu,"the third takes it off, and the page is there to read");}).thenSucceed();
    }
    @GameTest(template="empty",batch="classic_nursery",timeoutTicks=2400) public static void watchingNativePatternAndReturningExposesFourFiniteOriginals(GameTestHelper h){
        nursery=new Fixture(h,47300,LabyrinthPlace.WALLPAPER_NURSERY);var f=nursery;entranceIsWalkable(f);var p=f.player("pattern_reader");var peer=f.player("pattern_peer");peer.setGameMode(GameType.SPECTATOR);p.setItemInHand(InteractionHand.MAIN_HAND,new ItemStack(Items.IRON_AXE));
        for(var panel:ClassicsRooms.PANELS){h.assertTrue(f.l.getBlockState(f.b.offset(panel)).is(ClassicsRegistry.WALLPAPER.get())&&f.l.getBlockState(f.b.offset(panel).above()).is(ClassicsRegistry.WALLPAPER.get())&&f.l.getBlockState(f.b.offset(panel).below()).is(Blocks.STRIPPED_BIRCH_WOOD),"seams lie in the continuous native wall above its rail");}
        h.assertTrue(!ClassicsVignettes.peel(p,0)&&f.own(p).getInt("Found")==0,"a blind guess cannot expose a page");final int[] stage={0},away={0};
        h.onEachTick(()->{int index=stage[0];if(index==4){f.at(peer,-3.5,0,-24.5);peer.setYRot(180);peer.setXRot(0);if((f.own(peer).getInt("Seen")&1)==0)return;h.assertTrue(ClassicsVignettes.peel(peer,0),"a later actual sighting can read a seam that is already physically torn");var ownMenu=(ClassicsVignettes.PageMenu)peer.containerMenu;h.assertTrue(ownMenu.clickMenuButton(peer,3)&&!ownMenu.clickMenuButton(peer,3)&&f.own(peer).getInt("Found")==1,"the shared scar gives each examiner one finite personal original");h.assertTrue(!WitnessAccount.has(f.data(),peer.getUUID(),WitnessAccount.Story.WALLPAPER),"one own page still cannot inherit another examiner's complete outcome");f.reload();h.assertTrue(f.own(p).getInt("Found")==15&&f.own(peer).getInt("Found")==1,"distinct readings survive a real data reload");stage[0]=5;h.succeed();return;}if(index>=5)return;if(away[0]>0){if(--away[0]==0){f.at(p,.5,0,-22.5);ClassicsVignettes.onArrive(p,LabyrinthPlace.WALLPAPER_NURSERY);}return;}
            var at=f.b.offset(ClassicsRooms.PANELS.get(index));f.at(p,ClassicsRooms.PANELS.get(index).getX()+.5,0,-24.5);p.setYRot(180);p.setXRot(0);
            if((f.own(p).getInt("Seen")&(1<<index))==0)return;h.assertTrue(ClassicsVignettes.peel(p,index),"an actual seen seam opens with the native axe");var menu=(ClassicsVignettes.PageMenu)p.containerMenu;h.assertTrue(menu.clickMenuButton(p,3),"the original page can be taken once");h.assertTrue(!menu.clickMenuButton(p,3),"the source does not refill");
            if(index<3){h.assertTrue(!ClassicsVignettes.peel(p,index+1),"another page requires a later visit");stage[0]++;f.at(p,40,0,-5);away[0]=5;}
            else{h.assertTrue(WitnessAccount.count(f.data(),p.getUUID())==0,"taking the final page has not read its ending");h.assertTrue(menu.clickMenuButton(p,101),"the actual final native page is read");h.assertTrue(WitnessAccount.has(f.data(),p.getUUID(),WitnessAccount.Story.WALLPAPER)&&!WitnessAccount.has(f.data(),peer.getUUID(),WitnessAccount.Story.WALLPAPER),"all four personally seen pages resolve only their reader");h.assertTrue(p.getInventory().countItem(ClassicsRegistry.FOLIO.get())==1,"the assembled native three-dimensional folio is finite");var saved=f.own(p).getCompound("Original_Wallpaper0").copy();f.reload();h.assertTrue(f.own(p).getInt("Found")==15&&saved.equals(f.own(p).getCompound("Original_Wallpaper0")),"reload preserves the exact first original and complete personal progression");peer.setGameMode(GameType.SURVIVAL);peer.setItemInHand(InteractionHand.MAIN_HAND,new ItemStack(Items.IRON_AXE));f.at(peer,-3.5,0,-24.5);ClassicsVignettes.onArrive(peer,LabyrinthPlace.WALLPAPER_NURSERY);h.assertTrue(!ClassicsVignettes.peel(peer,0),"an explorer who was observing receives no prior sighting or inherited seam");var borrowed=ItemStack.parseOptional(peer.registryAccess(),f.own(p).getCompound("Original_Wallpaper3"));ClassicsVignettes.readCollected(peer,borrowed);h.assertTrue(((ClassicsVignettes.PageMenu)peer.containerMenu).clickMenuButton(peer,101)&&f.own(peer).getInt("Found")==0&&!WitnessAccount.has(f.data(),peer.getUUID(),WitnessAccount.Story.WALLPAPER),"the original final page is readable by a peer without transferring its progress or credit");stage[0]=4;}
        });
    }
}
