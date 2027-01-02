package io.github.knaitoe.theoldesthouse.gametest;

import io.github.knaitoe.theoldesthouse.TheOldestHouse;
import io.github.knaitoe.theoldesthouse.house.*;
import io.github.knaitoe.theoldesthouse.labyrinth.*;
import java.util.*;
import net.minecraft.commands.arguments.EntityAnchorArgument;
import net.minecraft.core.*;
import net.minecraft.core.component.DataComponents;
import net.minecraft.gametest.framework.*;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.*;
import net.minecraft.world.*;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.inventory.LecternMenu;
import net.minecraft.world.item.*;
import net.minecraft.world.phys.*;
import net.minecraft.world.level.block.*;
import net.neoforged.neoforge.gametest.*;

@GameTestHolder(TheOldestHouse.MOD_ID+"_house_read") @PrefixGameTestTemplate(false)
public final class HouseReadTests {
    private static LiteraryTests.Fixture active;
    @AfterBatch(batch="read_wardrobe") public static void wardrobeDone(ServerLevel ignored){close();}
    @AfterBatch(batch="read_route") public static void routeDone(ServerLevel ignored){close();}
    @AfterBatch(batch="read_porch") public static void porchDone(ServerLevel ignored){close();}
    @AfterBatch(batch="read_waiting") public static void waitingDone(ServerLevel ignored){close();}
    @AfterBatch(batch="read_routine") public static void routineDone(ServerLevel ignored){close();}
    @AfterBatch(batch="read_light") public static void lightDone(ServerLevel ignored){close();}
    @AfterBatch(batch="read_shelter") public static void shelterDone(ServerLevel ignored){close();}
    @AfterBatch(batch="read_shelter_ends") public static void shelterEndsDone(ServerLevel ignored){close();}
    @AfterBatch(batch="read_benches") public static void benchesDone(ServerLevel ignored){close();}
    @AfterBatch(batch="read_jukebox") public static void jukeboxDone(ServerLevel ignored){close();}
    @AfterBatch(batch="read_table_hand") public static void tableHandDone(ServerLevel ignored){close();}
    @AfterBatch(batch="read_way_round") public static void wayRoundDone(ServerLevel ignored){close();}
    @AfterBatch(batch="read_porch_behind") public static void porchBehindDone(ServerLevel ignored){close();}
    @AfterBatch(batch="read_kitchen") public static void kitchenDone(ServerLevel ignored){close();}
    @AfterBatch(batch="read_closet") public static void closetDone(ServerLevel ignored){close();}
    @AfterBatch(batch="read_manual_card") public static void manualCardDone(ServerLevel ignored){close();}
    static void close(){HouseReadSites.clear();if(active!=null){active.close();active=null;}}
    static LiteraryTests.Fixture fixture(GameTestHelper h){active=new LiteraryTests.Fixture(h);return active;}
    static ServerPlayer player(GameTestHelper h,LiteraryTests.Fixture f,String name){var p=NativeTestPlayers.survival(h,name);f.players.add(p);io.github.knaitoe.theoldesthouse.opening.OpeningSequence.state(p).markEntered();p.setNoGravity(true);return p;}
    static java.util.List<net.minecraft.network.protocol.Packet<?>> packets(ServerPlayer p){var out=new java.util.ArrayList<net.minecraft.network.protocol.Packet<?>>();var queue=new java.util.ArrayDeque<net.minecraft.network.protocol.Packet<?>>(NativeTestPlayers.packets(p));while(!queue.isEmpty()){var packet=queue.removeFirst();if(packet instanceof net.minecraft.network.protocol.BundlePacket<?> bundle){for(var child:bundle.subPackets())queue.add(child);}else out.add(packet);}return out;}
    static void transition(ServerPlayer p){if(LabyrinthDoors.isBusy(p))HouseTransitionEvents.onPlayerTick(new net.neoforged.neoforge.event.tick.PlayerTickEvent.Post(p));}
    static void click(ServerPlayer p,BlockPos at){p.gameMode.useItemOn(p,p.serverLevel(),p.getMainHandItem(),InteractionHand.MAIN_HAND,new BlockHitResult(at.getCenter(),Direction.SOUTH,at,false));}
    static LabyrinthData.Door source(LiteraryTests.Fixture f){var at=f.origin.offset(0,0,-5);for(var pos:BlockPos.betweenClosed(at.offset(-4,-1,-3),at.offset(4,-1,5)))f.in.setBlock(pos,Blocks.OAK_PLANKS.defaultBlockState(),18);NovelRooms.door(f.in,at,Direction.SOUTH,Blocks.OAK_DOOR,false);var door=new LabyrinthData.Door("native/read/source",f.in.dimension(),at,Direction.SOUTH,LabyrinthData.DEALT,false);f.data().putDoor(door);return door;}
    static void stand(ServerPlayer p,ServerLevel l,BlockPos at,double x,double y,double z){p.stopRiding();p.teleportTo(l,at.getX()+x,at.getY()+y,at.getZ()+z,180,0);p.setDeltaMovement(Vec3.ZERO);p.connection.resetPosition();p.hasChangedDimension();}
    static void seed(ServerPlayer p,HouseReadSites.Room room,LabyrinthData.Door from){var d=LabyrinthData.get(p.server);var own=HouseReadSites.state(p.server,p.getUUID());var visit=own.getCompound(room.key());visit.putBoolean("Entered",true);visit.putBoolean("Here",true);visit.putString("SourceDoor",from.id);visit.putString("NextPlace",LabyrinthPlace.GRAY_CORRIDOR.id());own.put(room.key(),visit);own.putString("Active",room.key());d.setStateEntry(HouseReadSites.STATE,p.getUUID().toString(),own);}
    static boolean ready(ServerPlayer p,HouseReadSites.Room room){boolean ready=HouseReadSites.prepare(p,room)!=null;if(!ready)java.util.concurrent.locks.LockSupport.parkNanos(2_000_000L);return ready;}
    static CompoundTag visit(ServerPlayer p,HouseReadSites.Room room){return HouseReadSites.state(p.server,p.getUUID()).getCompound(room.key());}
    static boolean said(java.util.List<net.minecraft.network.protocol.Packet<?>> packets,String words){return packets.stream().anyMatch(x->x instanceof net.minecraft.network.protocol.game.ClientboundSystemChatPacket chat&&chat.content().getString().contains(words));}

    @GameTest(template="empty",batch="read_manual_card",timeoutTicks=6000)
    public static void manualStoryCardsHoldOnlyTheirReaderAndReleaseOnDone(GameTestHelper h){
        var f=fixture(h);
        var p=player(h,f,"manual_card");
        var peer=player(h,f,"timed_card");
        var at=f.origin.offset(0,0,-5);
        var kitchen=HouseReadSites.Room.KITCHEN;
        f.chunks.hold(f.in,new AABB(at).inflate(8));
        int[] opening={0},closing={0},age={0};
        h.onEachTick(()->{transition(p);transition(peer);});
        h.startSequence()
            .thenWaitUntil(()->h.assertTrue(f.chunks.ready(),"source loaded"))
            .thenExecute(()->{
                var from=source(f);
                for(var reader:List.of(p,peer)){
                    stand(reader,f.in,at,.5,0,2);
                    HouseReadSites.owe(f.data(),reader.getUUID(),from.id);
                    h.assertTrue(HouseReadSites.offer(reader,from,LabyrinthPlace.GRAY_CORRIDOR),"the door offers a private kitchen");
                }
            })
            .thenWaitUntil(()->{
                var card=HouseReadStory.last(p.getUUID());
                h.assertTrue(card!=null&&HouseReadStory.holding(p),"the opening card is showing");
                opening[0]=card.token();
            })
            .thenExecute(()->{
                age[0]=visit(p,kitchen).getInt("Age");
                HouseReadStory.cardAction(p,opening[0],false);
                HouseReadStory.cardAction(peer,opening[0],false);
                HouseReadStory.cardAction(p,opening[0]+17,true);
            })
            .thenWaitUntil(()->h.assertTrue(HouseReadSites.inside(peer)==kitchen&&visit(peer,kitchen).getInt("Age")>0,
                    "the other reader's timed card lifts and their kitchen continues"))
            .thenIdle(400)
            .thenExecute(()->{
                h.assertTrue(HouseReadStory.holding(p)&&visit(p,kitchen).getInt("Age")==age[0],"the manual card and its room are still held after their normal deadline");
                HouseReadStory.cardAction(p,opening[0],true);
                h.assertTrue(!HouseReadStory.holding(p),"Done releases the opening hold");
                var own=HouseReadSites.state(p.server,p.getUUID());
                var visit=own.getCompound(kitchen.key());visit.putBoolean("Hung",true);own.put(kitchen.key(),visit);
                f.data().setStateEntry(HouseReadSites.STATE,p.getUUID().toString(),own);
                var door=f.data().door("house_read/"+p.getUUID()+"/kitchen/entry");
                stand(p,f.in,door.lower,.5,0,-1.5);
                h.assertTrue(HouseReadSites.door(p,door)&&HouseReadStory.closing(p),"the completed room's entry starts its closing card");
                closing[0]=HouseReadStory.last(p.getUUID()).token();
                HouseReadStory.cardAction(p,closing[0],false);
                HouseReadStory.cardAction(p,opening[0],true);
            })
            .thenIdle(250)
            .thenExecute(()->{
                h.assertTrue(HouseReadSites.inside(p)==kitchen&&HouseReadStory.closing(p),"the previous card's Done cannot release the closing transition");
                HouseReadStory.cardAction(p,closing[0],true);
                HouseReadStory.cardAction(p,closing[0],true);
            })
            .thenWaitUntil(()->h.assertTrue(HouseReadSites.inside(p)==null&&!LabyrinthDoors.isBusy(p)&&!HouseReadStory.closing(p),
                    "Done releases the native closing transition once"))
            .thenSucceed();
    }

    /** The tin's crayons, as the reader's own copy of the kitchen holds them: the left half's ten, then the right half's. */
    private static int[] tin(ServerLevel l,BlockPos b,BlockPos half){return l.getBlockEntity(b.offset(half)) instanceof HouseReadPropBlock.Fitting t?t.read().getIntArray("Colours"):new int[0];}
    /** Takes the crayon of one colour from wherever it lies in the tin, by its place. */
    private static void pick(ServerPlayer p,ServerLevel l,BlockPos b,int colour){
        for(var half:List.of(HouseReadKitchen.TIN_LEFT_AT,HouseReadKitchen.TIN_RIGHT_AT)){int[] in=tin(l,b,half);for(int slot=0;slot<in.length;slot++)if(in[slot]==colour){
            var at=b.offset(half);double[] box=HouseReadKitchen.slot(slot);var hit=new Vec3(at.getX()+(box[0]+box[1])/32,at.getY()+1.6/16,at.getZ()+(box[2]+box[3])/32);
            p.gameMode.useItemOn(p,l,p.getMainHandItem(),InteractionHand.MAIN_HAND,new BlockHitResult(hit,Direction.UP,at,false));return;}}
    }
    /** Colours the pixel at a column and row of the drawing with the crayon in hand. */
    private static void draw(ServerPlayer p,ServerLevel l,BlockPos b,int col,int row){var at=b.offset(HouseReadKitchen.SHEET_AT);p.gameMode.useItemOn(p,l,p.getMainHandItem(),InteractionHand.MAIN_HAND,new BlockHitResult(new Vec3(at.getX()+(col+.5)/16,at.getY()+.25/16,at.getZ()+(row+.5)/16),Direction.UP,at,false));}

    /** 0.4.826: a drawing that has a face and no crayon on it yet says what it is waiting for, spelled as the House's other lines are. */
    @GameTest(template="empty",batch="read_kitchen_look",timeoutTicks=6000)
    public static void aDrawingWithOnlyAFaceIsWaitingToBeColoredIn(GameTestHelper h){
        var f=fixture(h);var p=player(h,f,"kitchen_look");var K=HouseReadSites.Room.KITCHEN;
        h.startSequence().thenWaitUntil(()->h.assertTrue(ready(p,K),"the kitchen finishes")).thenExecute(()->{
            seed(p,K,new LabyrinthData.Door("native/kitchen/source",f.in.dimension(),f.origin,Direction.SOUTH,LabyrinthData.DEALT,false));var b=HouseReadSites.base(p.server,p.getUUID(),K);stand(p,f.in,b,.5,0,-3.5);
            // The pencil out of the margin, a face, and the pencil back.
            draw(p,f.in,b,14,4);h.assertTrue(HouseReadKitchen.held(p)==HouseReadKitchen.PENCIL,"the pencil is in the hand");draw(p,f.in,b,7,5);draw(p,f.in,b,14,4);h.assertTrue(HouseReadKitchen.held(p)<0,"and back in the margin");
            NativeTestPlayers.messages(p);draw(p,f.in,b,7,7);NativeTestPlayers.flush(p);var told=NativeTestPlayers.messages(p);
            h.assertTrue(told.contains("A drawing of you, in pencil, waiting to be colored in."),"an empty hand on it: "+told);
        }).thenSucceed();
    }
    @AfterBatch(batch="read_kitchen_look") public static void kitchenLookDone(ServerLevel ignored){close();}

    /**
     * 0.4.168 (owner: "The skin-color selection should be the first vignette the player encounters"): the kitchen table. The
     * tin holds every skin crayon once, in a place shuffled for each reader; the face sets the read, the hands settle it, and
     * nothing else does; the doors open once the picture is up on the fridge.
     */
    @GameTest(template="empty",batch="read_kitchen",timeoutTicks=6000)
    public static void theKitchenTableReadsOnlyTheFaceTheReaderDrawsAndOpensOnceThePictureIsUp(GameTestHelper h){
        var f=fixture(h);var p=player(h,f,"kitchen_reader");var at=f.origin.offset(0,0,-5);var target=f.origin.offset(0,0,-45);f.chunks.hold(f.in,new AABB(at).inflate(8));f.chunks.hold(f.in,new AABB(target).inflate(7));BlockPos[] b={null};LabyrinthData.Door[] from={null};ItemStack[] own={null};h.onEachTick(()->transition(p));
        var K=HouseReadSites.Room.KITCHEN;
        h.startSequence().thenWaitUntil(()->h.assertTrue(f.chunks.ready(),"source loaded")).thenExecute(()->{from[0]=source(f);for(var pos:BlockPos.betweenClosed(target.offset(-4,-1,-5),target.offset(4,-1,5)))f.in.setBlock(pos,Blocks.OAK_PLANKS.defaultBlockState(),18);LabyrinthBuilder.buildCorridor(f.in,target);LabyrinthBuilder.registerDoors(f.data(),LabyrinthPlace.GRAY_CORRIDOR,target);stand(p,f.in,at,.5,0,2);HouseReadSites.prepare(p,K);})
          .thenWaitUntil(()->h.assertTrue(ready(p,K),"the actual kitchen finishes"))
          .thenExecute(()->{
              b[0]=HouseReadSites.base(p.server,p.getUUID(),K);HouseReadAudit.check(h,f.in,b[0],K);seed(p,K,from[0]);stand(p,f.in,b[0],.5,0,-3.5);
              h.assertTrue(HouseReadSites.next(p.server,new UUID(168,0))==K,"the kitchen table is the first quiet room a reader meets");
              var parts=Map.of(HouseReadKitchen.SHEET_AT,HouseReadPropBlock.Part.SHEET,HouseReadKitchen.TIN_LEFT_AT,HouseReadPropBlock.Part.TIN_LEFT,HouseReadKitchen.TIN_RIGHT_AT,HouseReadPropBlock.Part.TIN_RIGHT,HouseReadKitchen.FRIDGE_AT,HouseReadPropBlock.Part.FRIDGE,HouseReadKitchen.FRIDGE_AT.above(),HouseReadPropBlock.Part.FRIDGE_TOP,HouseReadKitchen.RADIO_AT,HouseReadPropBlock.Part.RADIO);
              for(var e:parts.entrySet()){var s=f.in.getBlockState(b[0].offset(e.getKey()));h.assertTrue(s.is(HouseReadRegistry.FITTING.get())&&s.getValue(HouseReadPropBlock.PART)==e.getValue(),"the kitchen has its "+e.getValue());}
              // 0.4.769 (the owner: "This needs to be turned into an actual rug."): one rug, laid in the floor under the table and all four
              // chairs, each block of it its own share of the one picture; no runner mats are left on it.
              var cells=new TreeSet<Integer>();
              for(int x=0;x<HouseReadRug.WIDE;x++)for(int z=0;z<HouseReadRug.DEEP;z++){var cell=b[0].offset(HouseReadKitchen.RUG_NW.offset(x,0,z));var s=f.in.getBlockState(cell);var above=f.in.getBlockState(cell.above());
                  h.assertTrue(s.is(HouseReadRegistry.KITCHEN_RUG.get())&&s.getValue(HouseReadRug.CELL)==z*HouseReadRug.WIDE+x,"the rug's cell "+x+","+z+" lies in the floor in its place: "+s);cells.add(s.getValue(HouseReadRug.CELL));
                  h.assertTrue(!(above.is(HouseReadRegistry.FITTING.get())&&above.getValue(HouseReadPropBlock.PART)==HouseReadPropBlock.Part.RUNNER),"no runner mat is left on the rug at "+cell.above().subtract(b[0]).toShortString());}
              h.assertTrue(cells.size()==HouseReadRug.WIDE*HouseReadRug.DEEP,"every share of the rug once: "+cells.size());
              for(var on:List.of(new BlockPos(-3,0,-5),new BlockPos(3,0,-5),new BlockPos(0,0,-4),new BlockPos(0,0,-6),new BlockPos(-2,0,-5),new BlockPos(0,0,-5),new BlockPos(2,0,-5))){
                  var s=f.in.getBlockState(b[0].offset(on));var under=f.in.getBlockState(b[0].offset(on).below());var part=s.is(HouseReadRegistry.FITTING.get())?s.getValue(HouseReadPropBlock.PART):null;
                  h.assertTrue((part==HouseReadPropBlock.Part.CHAIR||part==HouseReadPropBlock.Part.TABLE_END||part==HouseReadPropBlock.Part.TABLE_MID)&&under.is(HouseReadRegistry.KITCHEN_RUG.get()),"the table and every chair stand on the rug: "+on.toShortString()+" "+part+" over "+under);}
              for(var round:List.of(HouseReadKitchen.RUG_NW.offset(-1,0,0),HouseReadKitchen.RUG_NW.offset(0,0,-1),HouseReadKitchen.RUG_NW.offset(HouseReadRug.WIDE,0,HouseReadRug.DEEP-1),HouseReadKitchen.RUG_NW.offset(HouseReadRug.WIDE-1,0,HouseReadRug.DEEP)))
                  h.assertTrue(f.in.getBlockState(b[0].offset(round)).is(HouseReadRegistry.LINOLEUM.get()),"around the rug, the kitchen's linoleum: "+round.toShortString());
              // Every skin crayon once along the backs of the two halves, the eight others along the fronts, in this reader's own order.
              int[] left=tin(f.in,b[0],HouseReadKitchen.TIN_LEFT_AT),right=tin(f.in,b[0],HouseReadKitchen.TIN_RIGHT_AT);var backs=new TreeSet<Integer>();var fronts=new TreeSet<Integer>();
              for(int[] half:List.of(left,right)){h.assertTrue(half.length==10,"each half holds ten crayons");for(int k=0;k<10;k++)(k<6?backs:fronts).add(half[k]);}
              h.assertTrue(backs.size()==12&&backs.first()==0&&backs.last()==11&&fronts.size()==8&&fronts.first()==12&&fronts.last()==19,"twelve skin crayons and eight others, each once: "+backs+" "+fronts);
              h.assertTrue(!Arrays.equals(HouseReadKitchen.order(p.getUUID()),HouseReadKitchen.order(new UUID(168,1)))&&left[0]==HouseReadKitchen.order(p.getUUID())[0],"no crayon has the same place for every reader");
              h.assertTrue(HouseReadKitchen.SKIN.size()==14&&HouseReadKitchen.person(13)&&HouseReadKitchen.person(14)&&!HouseReadKitchen.person(18)&&!HouseReadKitchen.person(19)&&!HouseReadKitchen.person(12)&&HouseReadKitchen.hairColour(12)&&!HouseReadKitchen.hairColour(19),"a face can be any skin crayon or a brown; blue, green or black is play");
              // Both doors stay shut until the picture is up.
              var entry=f.data().door("house_read/"+p.getUUID()+"/kitchen/entry");h.assertTrue(entry!=null&&!HouseReadStory.ready(p,K),"the kitchen's way back is registered and its doors are locked");HouseReadSites.door(p,entry);h.assertTrue(HouseReadSites.inside(p)==K&&!HouseReadStory.closing(p),"the locked door keeps the reader in the kitchen");
              own[0]=new ItemStack(Items.COMPASS);own[0].set(DataComponents.CUSTOM_NAME,Component.literal("Original pocket compass"));p.setItemInHand(InteractionHand.MAIN_HAND,own[0].copy());
              // A crayon comes into the hand and leaves its place; the same one again puts it back.
              pick(p,f.in,b[0],4);h.assertTrue(HouseReadKitchen.held(p)==4&&HouseReadSites.loan(p.getMainHandItem(),p.getUUID())&&p.getMainHandItem().get(DataComponents.DYED_COLOR).rgb()==HouseReadKitchen.rgb(4),"the crayon comes into the hand in its own colour");
              boolean taken=false;for(var half:List.of(HouseReadKitchen.TIN_LEFT_AT,HouseReadKitchen.TIN_RIGHT_AT))if(f.in.getBlockEntity(b[0].offset(half)) instanceof HouseReadPropBlock.Fitting t&&t.read().getInt("Taken")>=0)taken=true;h.assertTrue(taken,"and leaves its place in the tin");
              pick(p,f.in,b[0],4);h.assertTrue(ItemStack.matches(own[0],p.getMainHandItem())&&HouseReadKitchen.held(p)<0,"picking the same crayon again puts it back, and the reader's own item returns");
              // The face sets the read; a different face disagrees; hands in that crayon settle it.
              h.assertTrue(HouseReadKitchen.waiting(p).contains("nothing's on it yet"),"before anything is drawn the door says the picture is still blank: "+HouseReadKitchen.waiting(p));
              pick(p,f.in,b[0],4);draw(p,f.in,b[0],7,4);
              h.assertTrue(HouseRead.raw(f.data(),p.getUUID(),HouseRead.Trait.TONE).equals(new HouseRead.Category(HouseReadKitchen.hex(4),HouseRead.Strength.TENTATIVE)),"the first face sets the tone, tentatively: "+HouseRead.raw(f.data(),p.getUUID(),HouseRead.Trait.TONE));
              pick(p,f.in,b[0],9);draw(p,f.in,b[0],8,5);h.assertTrue(HouseRead.raw(f.data(),p.getUUID(),HouseRead.Trait.TONE).strength()==HouseRead.Strength.UNCERTAIN,"a face coloured again in another crayon disagrees");
              draw(p,f.in,b[0],1,10);h.assertTrue(HouseRead.raw(f.data(),p.getUUID(),HouseRead.Trait.TONE).equals(new HouseRead.Category(HouseReadKitchen.hex(9),HouseRead.Strength.SETTLED)),"hands in the face's crayon settle it");
              pick(p,f.in,b[0],19);draw(p,f.in,b[0],7,1);h.assertTrue(HouseReadKitchen.hair(f.data(),p.getUUID())==HouseReadKitchen.rgb(19)&&HouseBodies.body(f.data(),p.getUUID()).hair()==HouseReadKitchen.rgb(19),"hair coloured green colours the reader's own hair green, at once");
              pick(p,f.in,b[0],12);draw(p,f.in,b[0],6,2);h.assertTrue(HouseReadKitchen.hair(f.data(),p.getUUID())==HouseReadKitchen.rgb(12),"coloured over, the hair takes the new crayon before the picture is hung");
              var body=HouseBodies.body(f.data(),p.getUUID());h.assertTrue(body.tone()==HouseReadKitchen.rgb(9)&&body.hair()==HouseReadKitchen.rgb(12),"the reader wears the drawn hair while the picture is still on the table: "+body);
              var sheet=(HouseReadPropBlock.Fitting)f.in.getBlockEntity(b[0].offset(HouseReadKitchen.SHEET_AT));h.assertTrue(sheet.read().getInt("Face")==9&&sheet.read().getInt("Hands")==9&&sheet.read().getInt("Hair")==12&&sheet.read().getInt("Clothes")<0,"the drawing keeps each part's colour for the client to draw: "+sheet.read());
              // 0.4.196: the pencil down the margin draws the face and the body, a child's way, and the House keeps what was drawn.
              h.assertTrue(sheet.read().getInt("Mood")==0&&sheet.read().getInt("Body")==0&&!sheet.read().getBoolean("PencilTaken"),"the drawing begins with no face and nothing below the shirt, the pencil in the margin");
              draw(p,f.in,b[0],14,4);h.assertTrue(HouseReadKitchen.held(p)==HouseReadKitchen.PENCIL&&p.getMainHandItem().get(DataComponents.CUSTOM_MODEL_DATA)!=null&&sheet.read().getBoolean("PencilTaken"),"the pencil comes into the hand in place of the crayon and leaves the margin");
              draw(p,f.in,b[0],7,5);draw(p,f.in,b[0],8,5);
              h.assertTrue(sheet.read().getInt("Mood")==2&&HouseReadKitchen.mood(f.data(),p.getUUID())==2&&HouseRead.seen(f.data(),p.getUUID()).getCompound("kitchen").getInt("FirstMood")==1,"each stroke on the face rubs it out and draws the next: smiling, then sad: "+sheet.read());
              draw(p,f.in,b[0],7,13);h.assertTrue(sheet.read().getInt("Body")==1&&HouseReadKitchen.form(f.data(),p.getUUID())==1,"below the shirt the pencil draws trousers");
              draw(p,f.in,b[0],7,12);var drawnBody=HouseBodies.body(f.data(),p.getUUID());
              h.assertTrue(sheet.read().getInt("Body")==2&&drawnBody.presentation()==2&&drawnBody.face()==2&&drawnBody.tone()==HouseReadKitchen.rgb(9),"again, a dress: the House's body is the one drawn, with the face drawn: "+drawnBody);
              draw(p,f.in,b[0],7,1);h.assertTrue(sheet.read().getInt("Body")==2&&sheet.read().getInt("Mood")==2,"the pencil on the hair only goes over the lines");
              var worn=HouseBodies.worn(p);h.assertTrue(worn!=null&&worn.presentation()==2&&worn.face()==2&&worn.tone()==HouseReadKitchen.rgb(9)&&worn.hair()==HouseReadKitchen.rgb(12),"the reader wears the drawn tone, hair, body and face on the House's body: "+worn);
              // The last crayon wins; a reader can change their mind before hanging the sheet.
              pick(p,f.in,b[0],16);draw(p,f.in,b[0],6,2);
              h.assertTrue(HouseReadKitchen.hair(f.data(),p.getUUID())==HouseReadKitchen.rgb(16),"changing the drawn hair changes the reader's hair with it");
              // The crayon goes back to the tin; the fridge takes the picture only from the reader's hand.
              pick(p,f.in,b[0],16);
              h.assertTrue(HouseReadKitchen.held(p)<0&&!HouseReadKitchen.carrying(p),"the crayon goes back to the tin");
              stand(p,f.in,b[0],3.5,0,-8.5);click(p,b[0].offset(HouseReadKitchen.FRIDGE_AT));h.assertTrue(!visit(p,K).getBoolean("Hung"),"the fridge waits for the picture to be brought over");
              // 0.4.202: a door tried before the picture is up says what it is waiting for.
              h.assertTrue(HouseReadKitchen.waiting(p).contains("still on the table"),"a drawn picture left on the table: the door says where it should go: "+HouseReadKitchen.waiting(p));
              draw(p,f.in,b[0],7,7);h.assertTrue(HouseReadKitchen.waiting(p).contains("goes up on the fridge"),"with the picture in hand, the door says to put it up: "+HouseReadKitchen.waiting(p));
              // 0.4.769 (the owner: "Try to copy the user's actual picture onto the held item?"): the picture in hand carries the drawing
              // as it is on the sheet, for the client to draw there; it is still the picture by its own mark and model.
              var lifted=p.getMainHandItem();var carried=HouseReadKitchen.drawing(lifted);
              h.assertTrue(lifted.is(HouseReadRegistry.CRAYON.get())&&lifted.get(DataComponents.CUSTOM_DATA).copyTag().getBoolean("Picture")&&lifted.get(DataComponents.CUSTOM_MODEL_DATA)!=null&&lifted.get(DataComponents.CUSTOM_MODEL_DATA).value()==2,"the lifted picture is still the picture: "+lifted);
              h.assertTrue(carried!=null&&carried.equals(HouseReadKitchen.drawing(sheet.read()))&&carried.getInt("Face")==9&&carried.getInt("Hands")==9&&carried.getInt("Hair")==16&&carried.getInt("Clothes")<0&&carried.getInt("Body")==2&&carried.getInt("Mood")==2,"the lifted picture carries the reader's own drawing: "+carried);
              h.assertTrue(HouseReadKitchen.carrying(p)&&f.in.getBlockState(b[0].offset(HouseReadKitchen.SHEET_AT)).getValue(HouseReadPropBlock.TURNED),"an empty hand picks the finished picture up off the table");
              draw(p,f.in,b[0],7,7);h.assertTrue(!HouseReadKitchen.carrying(p)&&!f.in.getBlockState(b[0].offset(HouseReadKitchen.SHEET_AT)).getValue(HouseReadPropBlock.TURNED),"and puts it back down on the table");
              draw(p,f.in,b[0],7,7);h.assertTrue(HouseReadKitchen.carrying(p)&&carried.equals(HouseReadKitchen.drawing(p.getMainHandItem())),"picked up again, the picture carries the same drawing: "+HouseReadKitchen.drawing(p.getMainHandItem()));
              // Up on the fridge: the picture leaves the hand, the doors open.
              stand(p,f.in,b[0],3.5,0,-8.5);click(p,b[0].offset(HouseReadKitchen.FRIDGE_AT));
              var top=(HouseReadPropBlock.Fitting)f.in.getBlockEntity(b[0].offset(HouseReadKitchen.FRIDGE_AT.above()));
              h.assertTrue(top.read().getInt("Hair")==16&&HouseReadKitchen.hair(f.data(),p.getUUID())==HouseReadKitchen.rgb(16)&&HouseBodies.body(f.data(),p.getUUID()).hair()==HouseReadKitchen.rgb(16),"the fridge keeps the final drawn hair on the body");
              h.assertTrue(HouseReadProse.kitchen(HouseRead.seen(f.data(),p.getUUID()).getCompound("kitchen")).contains("filled in the hair"),"the account remembers the act without naming a colour");
              h.assertTrue(visit(p,K).getBoolean("Hung")&&f.in.getBlockState(b[0].offset(HouseReadKitchen.SHEET_AT)).getValue(HouseReadPropBlock.TURNED)&&f.in.getBlockState(b[0].offset(HouseReadKitchen.FRIDGE_AT.above())).getValue(HouseReadPropBlock.TURNED)&&top.read().getInt("Face")==9,"the picture goes up on the fridge door and leaves the table");
              h.assertTrue(HouseReadStory.ready(p,K)&&f.in.getBlockState(b[0].offset(HouseReadKitchen.EXIT)).getValue(DoorBlock.OPEN),"with the picture up, the hall door past the fridge opens");
              h.assertTrue(ItemStack.matches(own[0],p.getMainHandItem()),"the picture leaves the hand and the reader's own item comes back");
              var seen=HouseRead.seen(f.data(),p.getUUID()).getCompound("kitchen");h.assertTrue(HouseReadProse.kitchen(seen).equals("drew yourself sad, with a tear, in a dress, at the kitchen table, face and hands alike, and filled in the hair and put the picture up on the fridge")&&StaircaseAccount.read(f.data(),p.getUUID()).drewHands()&&StaircaseAccount.read(f.data(),p.getUUID()).drewHair()&&StaircaseProse.hands(StaircaseAccount.read(f.data(),p.getUUID())).contains("filled in the hair")&&StaircaseAccount.read(f.data(),p.getUUID()).drawn().equals("sad, with a tear, in a dress"),"the account and the book recite the act and what the pencil drew, never a colour: "+HouseReadProse.kitchen(seen));
              h.assertTrue(!sheet.read().getBoolean("PencilTaken"),"the pencil goes back with the picture up");
              HouseReadExport.save(f.in,b[0],K,"kitchen_picture_up");
          })
          .thenIdle(120).thenExecute(()->{h.assertTrue(HouseReadSites.inside(p)==K&&!HouseReadStory.closing(p),"with the picture up the kitchen waits for the reader to walk through the open door; no timer ends it first");
              // 0.4.185: in the crayon room the reader is a child's height, the eyes just over the table top.
              h.assertTrue(HouseReadKitchen.small(p)&&Math.abs(p.getScale()-.7F)<.01F&&p.getEyeHeight()>1F&&p.getEyeHeight()<1.2F,"at the kitchen table the reader is a child's height, eyes just over the table top: "+p.getScale()+" "+p.getEyeHeight());
              stand(p,f.in,b[0],5.5,0,-13);})
          .thenWaitUntil(()->h.assertTrue(HouseReadSites.inside(p)==null&&!LabyrinthDoors.isBusy(p),"walking through the open hall door, the House takes the reader on"))
          .thenWaitUntil(()->h.assertTrue(!HouseReadKitchen.small(p)&&Math.abs(p.getScale()-1F)<.01F,"out of the kitchen the reader is their own height again: "+p.getScale()))
          .thenExecute(()->{var shown=HouseReadStory.last(p.getUUID());h.assertTrue(shown!=null&&shown.text().equals(HouseReadStory.closing(K))&&shown.sound().equals("minecraft:block.iron_trapdoor.close"),"the kitchen is cut off with the fridge door and the House's closing line: "+shown);
              h.assertTrue(ItemStack.matches(own[0],p.getMainHandItem())&&p.getInventory().items.stream().noneMatch(i->HouseReadSites.loan(i,p.getUUID())),"no crayon leaves the kitchen");})
          .thenSucceed();
    }

    /** 0.4.166: the House's story about the reader, a line as each quiet room begins and ends. */
    @GameTest(template="empty")
    public static void theHouseStoryWelcomesTheReaderAndEndsOnItsWarningWithoutNamingThem(GameTestHelper h){
        var words=new ArrayList<String>(List.of(HouseReadStory.WELCOME,HouseReadStory.HAUNTED,HouseReadStory.WARNING_LEAD,HouseReadStory.WARNING));
        for(var room:HouseReadSites.Room.values()){words.addAll(List.of(HouseReadStory.opening(room).split(HouseReadStory.PAGE,-1)));h.assertTrue(room==HouseReadSites.Room.FURTHER_DOWN?HouseReadStory.opening(room).split(HouseReadStory.PAGE,-1).length==2:!HouseReadStory.opening(room).contains(HouseReadStory.PAGE),"every opening is one card, but Further Down's two, the lived-in place and the errand: "+room);words.add(HouseReadStory.closing(room));h.assertTrue(!HouseReadStory.opening(room).isBlank()&&!HouseReadStory.closing(room).isBlank(),"every quiet room has its opening and closing line: "+room);}
        h.assertTrue(HouseReadStory.WELCOME.startsWith("Come in")&&HouseReadStory.WARNING.equals("This House Has Ghosts in It"),"the story welcomes the reader in and ends on the warning, the title: this House has ghosts in it");
        var forbidden=java.util.regex.Pattern.compile("\\b(he|she|him|her|his|hers|man|woman|boy|girl|son|daughter|brother|sister|black|white|brown|young|old|older|younger)\\b",java.util.regex.Pattern.CASE_INSENSITIVE);
        // 0.4.201: the owner's "Old arguments" ages the arguments, not anyone in the house.
        for(String line:words){h.assertTrue(!forbidden.matcher(line.replace("Old arguments","arguments")).find(),"the House's story never genders the reader, names a colour or an age: "+line);h.assertTrue(!line.contains(HouseReadStory.PAGE),"each line is one page");}
        for(String line:words){int t=HouseReadStory.ticks(line);h.assertTrue(t>=40&&t<=200,"each page holds long enough to read and no longer: "+t+" for "+line);}
        h.assertTrue(HouseReadStory.ticks(HouseReadStory.WELCOME+HouseReadStory.PAGE+HouseReadStory.opening(HouseReadSites.Room.WAITING))==HouseReadStory.page(HouseReadStory.WELCOME)+HouseReadStory.page(HouseReadStory.opening(HouseReadSites.Room.WAITING)),"a card's length is the sum of its pages, as the client counts it");
        h.succeed();
    }

    /** 0.4.703 (owner: "Get rid of monster sounds in clothing room vignette"): the game's own monsters and cave sounds stay out of the quiet rooms. */
    @GameTest(template="empty")
    public static void quietRoomsKeepOutTheGamesOwnMonstersAndCaveSounds(GameTestHelper h){
        var origin=new BlockPos(0,64,0);var coat=new BlockPos(8192+3*4096,80,-HouseReadSites.Room.COATROOM.offsetZ);double m=LabyrinthSpawnRules.QUIET_MARGIN;
        h.assertTrue(HouseReadSites.nearRoom(origin,HouseDimensions.INTERIOR,coat.getX()+.5,coat.getY(),coat.getZ()-4.5,m),"a monster in a reader's coatroom is near a quiet room");
        h.assertTrue(HouseReadSites.nearRoom(origin,HouseDimensions.INTERIOR,coat.getX()+.5,coat.getY()-20,coat.getZ()-4.5,m),"so is one in a cave under it");
        h.assertTrue(!HouseReadSites.nearRoom(origin,HouseDimensions.INTERIOR,coat.getX()+.5,coat.getY()-60,coat.getZ()-4.5,m),"one far below it is not");
        h.assertTrue(!HouseReadSites.nearRoom(origin,net.minecraft.world.level.Level.OVERWORLD,coat.getX()+.5,coat.getY(),coat.getZ()-4.5,m),"nor one in another dimension");
        var porch=new BlockPos(8192,80,-HouseReadSites.Room.PORCH.offsetZ);
        h.assertTrue(HouseReadSites.nearRoom(origin,HouseDimensions.OUTSIDE,porch.getX()+.5,porch.getY(),porch.getZ()+.5,m),"the porch, outside, is kept the same way");
        var mc=(java.util.function.Function<String,net.minecraft.resources.ResourceLocation>)net.minecraft.resources.ResourceLocation::withDefaultNamespace;
        h.assertTrue(HouseReadSites.quietens(mc.apply("ambient.cave"),net.minecraft.sounds.SoundSource.AMBIENT,false),"the cave's groans are not heard");
        h.assertTrue(HouseReadSites.quietens(mc.apply("entity.zombie.ambient"),net.minecraft.sounds.SoundSource.HOSTILE,false),"nor a monster's voice");
        h.assertTrue(HouseReadSites.quietens(mc.apply("weather.rain"),net.minecraft.sounds.SoundSource.WEATHER,false)&&!HouseReadSites.quietens(mc.apply("weather.rain"),net.minecraft.sounds.SoundSource.WEATHER,true),"rain is not heard indoors, but is on the porch");
        h.assertTrue(!HouseReadSites.quietens(mc.apply("block.wooden_door.open"),net.minecraft.sounds.SoundSource.BLOCKS,false)&&!HouseReadSites.quietens(mc.apply("entity.player.hurt"),net.minecraft.sounds.SoundSource.PLAYERS,false),"doors and the reader's own body are heard");
        h.assertTrue(!HouseReadSites.quietens(net.minecraft.resources.ResourceLocation.fromNamespaceAndPath(TheOldestHouse.MOD_ID,"read.hanger"),net.minecraft.sounds.SoundSource.AMBIENT,false),"the room's own sounds are kept");
        h.succeed();
    }

    @GameTest(template="empty",batch="read_wardrobe",timeoutTicks=5000)
    public static void coatroomScreenLeadsOnAndRestoresOriginalGearAfterReload(GameTestHelper h){
        var f=fixture(h);var p=player(h,f,"coat_reader");var peer=player(h,f,"coat_observer");var sourceAt=f.origin.offset(0,0,-5);var hall=LabyrinthPlace.GRAY_CORRIDOR;var target=f.base(hall);
        f.chunks.hold(f.in,new AABB(sourceAt).inflate(8));f.chunks.hold(f.in,new AABB(target).inflate(8));BlockPos[] b={null};LabyrinthData.Door[] from={null};ItemStack[] gear={null,null};h.onEachTick(()->transition(p));
        h.startSequence().thenWaitUntil(()->h.assertTrue(f.chunks.ready(),"the native source and onward hall are resident")).thenExecute(()->{
              from[0]=source(f);LabyrinthBuilder.buildCorridor(f.in,target);LabyrinthBuilder.registerDoors(f.data(),hall,target);
              stand(p,f.in,sourceAt,.5,0,2.5);HouseReadSites.prepare(p,HouseReadSites.Room.COATROOM);
          })
          .thenWaitUntil(()->h.assertTrue(ready(p,HouseReadSites.Room.COATROOM),"the bounded production coatroom finishes"))
          .thenExecute(()->{
              b[0]=HouseReadSites.base(p.server,p.getUUID(),HouseReadSites.Room.COATROOM);HouseReadAudit.check(h,f.in,b[0],HouseReadSites.Room.COATROOM);
              // 0.4.703 (owner: "Get rid of monster sounds in clothing room vignette"): no game monster is let in, to be heard through the walls.
              var zombie=net.minecraft.world.entity.EntityType.ZOMBIE.create(f.in);zombie.moveTo(b[0].getX()+.5,b[0].getY(),b[0].getZ()-4.5);h.assertTrue(!f.in.addFreshEntity(zombie),"no game monster is let into the coatroom");seed(p,HouseReadSites.Room.COATROOM,from[0]);stand(p,f.in,b[0],.5,0,.5);stand(peer,f.in,b[0],2.5,0,.5);
              for(int i=0;i<36;i++)p.getInventory().setItem(i,new ItemStack(Items.COBBLESTONE,64));gear[0]=new ItemStack(Items.DIAMOND_CHESTPLATE);gear[0].set(DataComponents.CUSTOM_NAME,Component.literal("Original coat armour"));gear[0].setDamageValue(37);gear[1]=new ItemStack(Items.DIAMOND_BOOTS);gear[1].setDamageValue(19);p.setItemSlot(EquipmentSlot.CHEST,gear[0].copy());p.setItemSlot(EquipmentSlot.FEET,gear[1].copy());
              // 0.4.166: until the House has seen the reader dress (or turn the glass away), the door back and the curtain stay shut.
              var locked=LabyrinthData.get(p.server).door("house_read/"+p.getUUID()+"/coatroom/entry");click(p,locked.lower);var curtain=b[0].offset(HouseReadRooms.CURTAIN_AT);
              h.assertTrue(HouseReadSites.inside(p)==HouseReadSites.Room.COATROOM&&!LabyrinthDoors.isBusy(p)&&!HouseReadStory.ready(p,HouseReadSites.Room.COATROOM)&&!f.in.getBlockState(curtain).getCollisionShape(f.in,curtain).isEmpty(),"the door back is locked and the curtain stops a body until the room has its answer");
              p.lookAt(EntityAnchorArgument.Anchor.EYES,b[0].offset(HouseReadRooms.UMBRELLA_AT).getCenter());
              var peg=b[0].offset(HouseReadRooms.PEGS.get(0));var part=f.in.getBlockState(peg).getValue(HouseReadPropBlock.PART);HouseReadSites.use(peer,peg,part);h.assertTrue(peer.getItemBySlot(EquipmentSlot.CHEST).isEmpty(),"an observer cannot borrow another reader's clothes");
              click(p,peg);var set=HouseReadWardrobe.of(part).set();BlockPos boots=null;for(var rel:HouseReadWardrobe.BOOT_PLACES)if(HouseReadWardrobe.of(f.in.getBlockState(b[0].offset(rel)).getValue(HouseReadPropBlock.PART)).set()==set)boots=b[0].offset(rel);click(p,boots);h.assertTrue(HouseReadSites.loan(p.getItemBySlot(EquipmentSlot.CHEST),p.getUUID())&&HouseReadSites.loan(p.getItemBySlot(EquipmentSlot.FEET),p.getUUID()),"actual block use equips both original room loans even with a full pack");
          }).thenIdle(6).thenExecute(()->{
              h.assertTrue(p.getTicksFrozen()==0&&!visit(p,HouseReadSites.Room.COATROOM).getBoolean("Written"),"clothing lifts the harmless frost and a watched slip stays blank");p.setYRot(180);p.setXRot(0);
              var curtain=b[0].offset(HouseReadRooms.CURTAIN_AT);h.assertTrue(HouseReadStory.ready(p,HouseReadSites.Room.COATROOM)&&f.in.getBlockState(curtain).getCollisionShape(f.in,curtain).isEmpty(),"once dressed, the room has its answer and the curtain parts");
          }).thenWaitUntil(()->h.assertTrue(visit(p,HouseReadSites.Room.COATROOM).getBoolean("Written"),"the slip acquires writing only after looking away"))
          .thenExecute(()->{
              stand(p,f.in,b[0],2.5,0,.5);click(p,b[0].offset(HouseReadRooms.UMBRELLA_AT));h.assertTrue(p.containerMenu instanceof LecternMenu&&!p.containerMenu.clickMenuButton(p,3),"the note opens actual native pages and cannot be printed or taken");p.closeContainer();
              // 0.4.150: two seconds at the glass in the borrowed coat, looking into it, is kept.
              stand(p,f.in,b[0],2.5,0,-5.5);p.lookAt(EntityAnchorArgument.Anchor.EYES,b[0].offset(HouseReadRooms.MIRROR).above().getCenter());
          }).thenIdle(45).thenExecute(()->{
              var read=HouseRead.raw(f.data(),p.getUUID(),HouseRead.Trait.SELF);var cloth=((HouseReadRegistry.Garment)p.getItemBySlot(EquipmentSlot.CHEST).getItem()).cloth;h.assertTrue(read.strength()==HouseRead.Strength.SETTLED&&read.value().equals(new String[]{"MASC","FEM","ANDROGYNOUS"}[HouseReadWardrobe.set(cloth)]),"the first coat sets the presentation and two seconds at the glass in it settle it: "+read);
              h.assertTrue(HouseReadLook.of(p).coat().equals(cloth)&&!HouseReadLook.of(p).unseen()&&HouseReadLook.of(peer).coat().isEmpty(),"the House's version of the reader wears the coat they took, and nobody else's");
              var seen=visit(p,HouseReadSites.Room.COATROOM);h.assertTrue(seen.getBoolean("AtMirror")&&seen.getList("Actions",net.minecraft.nbt.Tag.TAG_STRING).stream().anyMatch(t->t.getAsString().equals("stood at the hall glass in the borrowed coat")),"standing at the glass in the borrowed coat is kept");
              var glass=b[0].offset(HouseReadRooms.MIRROR);stand(p,f.in,b[0],2.5,0,-6.5);click(p,glass);h.assertTrue(f.in.getBlockState(glass).getValue(HouseReadPropBlock.TURNED),"native glass use turns the actual mirror to its wooden back");click(p,b[0].offset(HouseReadRooms.TOWEL_AT));h.assertTrue(f.in.getBlockState(glass).getValue(HouseReadPropBlock.PART)==HouseReadPropBlock.Part.COVERED_MIRROR&&f.in.getBlockState(b[0].offset(HouseReadRooms.TOWEL_AT)).getValue(HouseReadPropBlock.TURNED),"the towel from the bar beside it physically covers the same glass");click(p,glass);h.assertTrue(f.in.getBlockState(glass).getValue(HouseReadPropBlock.PART)==HouseReadPropBlock.Part.MIRROR,"the same mirror can be uncovered again");
              f.reload();h.assertTrue(visit(p,HouseReadSites.Room.COATROOM).getBoolean("CapturedChest")&&visit(p,HouseReadSites.Room.COATROOM).getBoolean("Written"),"native saved-data reload preserves gear custody and the unseen writing");
              HouseReadExport.save(f.in,b[0],HouseReadSites.Room.COATROOM,"coatroom");var entry=LabyrinthData.get(p.server).door("house_read/"+p.getUUID()+"/coatroom/entry");stand(p,f.in,b[0],.5,0,1);click(p,entry.lower);
              var shown=HouseReadStory.last(p.getUUID());h.assertTrue(shown!=null&&shown.text().equals(HouseReadStory.closing(HouseReadSites.Room.COATROOM))&&!shown.sound().isEmpty()&&!shown.title()&&HouseReadSites.inside(p)==HouseReadSites.Room.COATROOM&&HouseReadStory.closing(p),"the complete room's door opens onto the House's closing line on black, heard cut off, before the reader is taken: "+shown);
          }).thenWaitUntil(()->h.assertTrue(HouseReadSites.inside(p)==null&&!LabyrinthDoors.isBusy(p),"after the closing line the screen door takes the reader out"))
          .thenExecute(()->{
              h.assertTrue(ItemStack.matches(gear[0],p.getItemBySlot(EquipmentSlot.CHEST))&&ItemStack.matches(gear[1],p.getItemBySlot(EquipmentSlot.FEET)),"the exact original gear, names and damage return to their original slots");for(int i=0;i<36;i++)h.assertTrue(p.getInventory().getItem(i).is(Items.COBBLESTONE)&&p.getInventory().getItem(i).getCount()==64,"a full original pack is unchanged");
              h.assertTrue(p.serverLevel()==f.in&&LabyrinthPlaces.placeAt(f.origin,p.blockPosition())==hall,"the screen door leads into the dealt hall, keeping the reader off the original side of the source door");
              var back=f.data().peekReturn(p.getUUID());h.assertTrue(f.data().returnCount(p.getUUID())==1&&back!=null&&back.pos().equals(Vec3.atBottomCenterOf(sourceAt))&&p.getHealth()==20,"the quiet room preserves one real crossing and the exact original way back");
          }).thenSucceed();
    }

    /** The garment hanging or standing at one place in a reader's coatroom, if any. */
    private static HouseReadWardrobe.Garment at(ServerLevel l,BlockPos at){var state=l.getBlockState(at);return state.is(HouseReadRegistry.FITTING.get())?HouseReadWardrobe.of(state.getValue(HouseReadPropBlock.PART)):null;}
    private static BlockPos find(ServerLevel l,BlockPos b,String id){for(var rel:HouseReadWardrobe.coatHooks())if(at(l,b.offset(rel)) instanceof HouseReadWardrobe.Garment g&&g.id().equals(id))return b.offset(rel);for(var rel:HouseReadWardrobe.BOOT_PLACES)if(at(l,b.offset(rel)) instanceof HouseReadWardrobe.Garment g&&g.id().equals(id))return b.offset(rel);for(var rel:HouseReadWardrobe.RAIL)if(at(l,b.offset(rel)) instanceof HouseReadWardrobe.Garment g&&g.id().equals(id))return b.offset(rel);return null;}

    /**
     * 0.4.169 (owner: "a drastically wider variety of clothes, each guessing something about the player's personality. maybe add
     * a brief history to each piece of cloth"): twelve coats and six pairs of boots, each once, in an order of the reader's own;
     * each carries its past in its tooltip and, put on for the first time, has the House say what it guesses. The first coat
     * still sets the read by its set, and the account names the garment itself; an older read keeps its words.
     */
    @GameTest(template="empty",batch="read_closet",timeoutTicks=5000)
    public static void theWardrobeHangsEveryGarmentOnceWithItsPastAndWhatItLooksLike(GameTestHelper h){
        var f=fixture(h);var p=player(h,f,"wardrobe_reader");var other=player(h,f,"wardrobe_other");var sourceAt=f.origin.offset(0,0,-5);f.chunks.hold(f.in,new AABB(sourceAt).inflate(8));BlockPos[] b={null,null};LabyrinthData.Door[] from={null};h.onEachTick(()->{transition(p);transition(other);});
        h.startSequence().thenWaitUntil(()->h.assertTrue(f.chunks.ready(),"native source is resident")).thenExecute(()->{from[0]=source(f);for(var r:List.of(p,other)){stand(r,f.in,sourceAt,.5,0,2.5);HouseReadSites.prepare(r,HouseReadSites.Room.COATROOM);}})
          .thenWaitUntil(()->h.assertTrue(ready(p,HouseReadSites.Room.COATROOM),"the first coatroom finishes")).thenWaitUntil(()->h.assertTrue(ready(other,HouseReadSites.Room.COATROOM),"the second coatroom finishes"))
          .thenExecute(()->{
              b[0]=HouseReadSites.base(p.server,p.getUUID(),HouseReadSites.Room.COATROOM);b[1]=HouseReadSites.base(p.server,other.getUUID(),HouseReadSites.Room.COATROOM);HouseReadAudit.check(h,f.in,b[0],HouseReadSites.Room.COATROOM);
              h.assertTrue(HouseReadWardrobe.coats().size()==12&&HouseReadWardrobe.footwear().size()==6&&HouseReadWardrobe.coatHooks().size()==12,"twelve coats, six pairs of boots, a hook for every coat");
              for(var g:HouseReadWardrobe.ALL){h.assertTrue(find(f.in,b[0],g.id())!=null&&find(f.in,b[1],g.id())!=null,"every garment is in each reader's wardrobe: "+g.id());h.assertTrue(!g.history().isBlank()&&!g.look().isBlank()&&g.set()>=0&&g.set()<3,"every garment has a past, a look and a set: "+g.id());
                  for(String text:List.of(g.history(),g.look()))for(String word:List.of("boy","girl","young"," old ","white","black","brown")){String lower=" "+text.toLowerCase(Locale.ROOT)+" ";h.assertTrue(!lower.contains(word),"no garment's words read the reader's gender, colour or age: "+g.id()+" / "+word);}}
              h.assertTrue(f.in.getBlockState(b[0].offset(HouseReadWardrobe.EMPTY_HOOK)).getValue(HouseReadPropBlock.PART)==HouseReadPropBlock.Part.EMPTY_HANGER,"the hanger by the door stays empty");
              boolean differ=false;for(var rel:HouseReadWardrobe.coatHooks())differ|=at(f.in,b[0].offset(rel))!=at(f.in,b[1].offset(rel));h.assertTrue(differ,"two readers' wardrobes hang in different orders");
              seed(p,HouseReadSites.Room.COATROOM,from[0]);stand(p,f.in,b[0],.5,0,-2);
              var tail=find(f.in,b[0],"ringmaster");click(p,tail);var worn=p.getItemBySlot(EquipmentSlot.CHEST);
              h.assertTrue(worn.getItem() instanceof HouseReadRegistry.Garment g&&g.cloth.equals("ringmaster")&&HouseReadSites.loan(worn,p.getUUID())&&f.in.getBlockState(tail).getValue(HouseReadPropBlock.TURNED),"the tailcoat comes off its hook onto the reader, lent");
              var lines=new ArrayList<Component>();worn.getItem().appendHoverText(worn,Item.TooltipContext.EMPTY,lines,TooltipFlag.NORMAL);h.assertTrue(lines.stream().anyMatch(c->c.getString().equals("Belonged to a circus performer. The lining is darned in a dozen threads.")),"its past is in its tooltip: "+lines);
              var seen=HouseRead.seen(f.data(),p.getUUID()).getCompound("coatroom");h.assertTrue(seen.getString("CoatId").equals("ringmaster")&&seen.getString("Coat").equals("wool")&&HouseRead.raw(f.data(),p.getUUID(),HouseRead.Trait.SELF).equals(new HouseRead.Category("MASC",HouseRead.Strength.TENTATIVE)),"the first coat reads by its set and is kept by itself");
              var swing=find(f.in,b[0],"swing_coat");click(p,swing);h.assertTrue(!f.in.getBlockState(tail).getValue(HouseReadPropBlock.TURNED)&&f.in.getBlockState(swing).getValue(HouseReadPropBlock.TURNED)&&((HouseReadRegistry.Garment)p.getItemBySlot(EquipmentSlot.CHEST).getItem()).cloth.equals("swing_coat"),"a second coat goes on and the first goes back on its hook");
              // 0.4.172: an everyday outfit comes off the rail in place of a coat, and the coat goes back on its hook. The rail is on
              // the back wall: step up to it, since its far end can be just out of reach from the middle of the room (run 1338).
              stand(p,f.in,b[0],-1.5,0,-6.5);var tee=find(f.in,b[0],"tee_jeans");h.assertTrue(p.distanceToSqr(tee.getCenter())<=36,"the rail is within reach: "+tee);click(p,tee);h.assertTrue(f.in.getBlockState(tee).getValue(HouseReadPropBlock.TURNED)&&!f.in.getBlockState(swing).getValue(HouseReadPropBlock.TURNED)&&((HouseReadRegistry.Garment)p.getItemBySlot(EquipmentSlot.CHEST).getItem()).cloth.equals("tee_jeans"),"the t-shirt and jeans come off the rail in place of the coat, which goes back on its hook");
              h.assertTrue(visit(p,HouseReadSites.Room.COATROOM).getList("Guessed",net.minecraft.nbt.Tag.TAG_STRING).size()==3&&HouseRead.seen(f.data(),p.getUUID()).getCompound("coatroom").getString("CoatId").equals("ringmaster"),"each garment is guessed once; the first coat is still the one the House keeps");
              stand(p,f.in,b[0],.5,0,-2);click(p,find(f.in,b[0],"galoshes"));h.assertTrue(HouseRead.seen(f.data(),p.getUUID()).getCompound("coatroom").getString("BootsId").equals("galoshes"),"the boots are kept by themselves");
              seen=HouseRead.seen(f.data(),p.getUUID()).getCompound("coatroom");String said=HouseReadProse.coatroom(seen);
              h.assertTrue(said.startsWith("took the ringmaster's tailcoat off the peg in the hall and the galoshes from the mat"),"the account names the garments themselves: "+said);
              h.assertTrue(StaircaseProse.hands(StaircaseAccount.read(f.data(),p.getUUID())).contains("the ringmaster's tailcoat"),"and so does the book");
              var old=new CompoundTag();old.putString("Coat","trench");old.putString("Boots","wool");h.assertTrue(HouseReadProse.coatroom(old).startsWith("took the trench coat off the peg in the hall and the heavy leather boots from the mat"),"an older read keeps its words: "+HouseReadProse.coatroom(old));
              HouseReadSites.left(p);boolean back=true;for(var g:HouseReadWardrobe.ALL)back&=!f.in.getBlockState(find(f.in,b[0],g.id())).getValue(HouseReadPropBlock.TURNED);
              h.assertTrue(back&&p.getItemBySlot(EquipmentSlot.CHEST).isEmpty()&&p.getItemBySlot(EquipmentSlot.FEET).isEmpty(),"leaving puts every garment back and takes none away");
          }).thenIdle(2).thenExecute(()->{
              // The lines reach the reader's connection once it has flushed, a tick later.
              var lines=packets(p).stream().filter(x->x instanceof net.minecraft.network.protocol.game.ClientboundSystemChatPacket).map(x->((net.minecraft.network.protocol.game.ClientboundSystemChatPacket)x).content().getString()).toList();
              String tail=HouseReadWardrobe.byId("ringmaster").look();h.assertTrue(lines.stream().filter(l->l.equals(tail)).count()==1&&lines.contains(HouseReadWardrobe.byId("swing_coat").look())&&lines.contains(HouseReadWardrobe.byId("galoshes").look())&&lines.contains(HouseReadWardrobe.byId("tee_jeans").look()),"the House says what each garment looks like the first time it goes on, once: "+lines);
              for(var g:HouseReadWardrobe.ALL)h.assertTrue(!g.look().startsWith("You ")&&!g.look().contains(" you "),"0.4.172: the line describes the garment, not the reader: "+g.look());
              var outfit=new net.minecraft.nbt.CompoundTag();outfit.putString("Coat","barn");outfit.putString("CoatId","tee_jeans");var told=HouseReadProse.coatroom(outfit);
              h.assertTrue(told.equals("took the t-shirt and jeans off the rail in the hall without looking in the glass"),"an outfit taken first comes off the rail in the account: "+told);
              h.assertTrue(HouseReadWardrobe.outfits().size()==3&&HouseReadWardrobe.coats().size()==12&&HouseReadWardrobe.ALL.size()==21,"twelve coats, six pairs of boots and three outfits");
          }).thenSucceed();
    }

    @GameTest(template="empty",batch="read_route",timeoutTicks=7000)
    public static void savedInterleavedVisitsStillRejoinTheSameOrdinaryHallIndependently(GameTestHelper h){
        var f=fixture(h);var a=player(h,f,"quiet_a");var b=player(h,f,"quiet_b");var at=f.origin.offset(0,0,-5);var target=f.origin.offset(0,0,-45);f.chunks.hold(f.in,new AABB(at).inflate(6));f.chunks.hold(f.in,new AABB(target).inflate(7));LabyrinthData.Door[] from={null};BlockPos[] ab={null},bb={null};h.onEachTick(()->{transition(a);transition(b);});
        var notEntered=NativeTestPlayers.survival(h,"quiet_before_opening");f.players.add(notEntered);HouseReadSites.prepareNext(notEntered);h.assertTrue(!HouseReadSites.state(notEntered.server,notEntered.getUUID()).contains("Index"),"preparing an ordinary arrival before the opening cannot allocate or queue a quiet room");
        h.startSequence().thenWaitUntil(()->h.assertTrue(f.chunks.ready(),"both native shared doorways are resident")).thenExecute(()->{
            from[0]=source(f);for(var pos:BlockPos.betweenClosed(target.offset(-4,-1,-5),target.offset(4,-1,5)))f.in.setBlock(pos,Blocks.OAK_PLANKS.defaultBlockState(),18);LabyrinthBuilder.buildCorridor(f.in,target);LabyrinthBuilder.registerDoors(f.data(),LabyrinthPlace.GRAY_CORRIDOR,target);
            for(var p:List.of(a,b)){stand(p,f.in,at,.5,0,2);f.data().deal(p.getUUID(),from[0],LabyrinthPlace.GRAY_CORRIDOR.id(),false);HouseReadSites.prepare(p,HouseReadSites.Room.WAITING);}
          }).thenWaitUntil(()->h.assertTrue(ready(a,HouseReadSites.Room.WAITING),"the first saved private site is resident")).thenExecute(()->{seed(a,HouseReadSites.Room.WAITING,from[0]);stand(a,f.in,HouseReadSites.base(a.server,a.getUUID(),HouseReadSites.Room.WAITING),.5,0,.5);}).thenWaitUntil(()->h.assertTrue(ready(b,HouseReadSites.Room.WAITING),"the second saved private site is resident")).thenExecute(()->{seed(b,HouseReadSites.Room.WAITING,from[0]);stand(b,f.in,HouseReadSites.base(b.server,b.getUUID(),HouseReadSites.Room.WAITING),.5,0,.5);}).thenWaitUntil(()->{boolean present=HouseReadSites.inside(a)==HouseReadSites.Room.WAITING&&HouseReadSites.inside(b)==HouseReadSites.Room.WAITING&&!LabyrinthDoors.isBusy(a)&&!LabyrinthDoors.isBusy(b);if(!present)java.util.concurrent.locks.LockSupport.parkNanos(2_000_000L);h.assertTrue(present,"the same original door gives both actual native players a complete private copy");})
          .thenExecute(()->{ab[0]=HouseReadSites.base(a.server,a.getUUID(),HouseReadSites.Room.WAITING);bb[0]=HouseReadSites.base(b.server,b.getUUID(),HouseReadSites.Room.WAITING);h.assertTrue(!ab[0].equals(bb[0]),"the private copies are distinct physical sites");
              // The first reader picks up the phone at once; the second does nothing at all.
              stand(a,f.in,ab[0],4.5,0,-2);click(a,ab[0].offset(HouseReadRemainingRooms.PHONE_AT));h.assertTrue(a.getMainHandItem().is(HouseReadRegistry.PHONE.get()),"the first reader passes the time with the phone");})
          .thenWaitUntil(()->h.assertTrue(HouseReadMoments.canProceed(a,HouseReadSites.Room.WAITING),"the first reader is called once the forty-second occupied wait finishes"))
          .thenExecute(()->{h.assertTrue(said(packets(a),"Sorry for keeping you waiting"),"the receptionist calls the reader through");stand(a,f.in,ab[0],.5,0,-10.5);click(a,ab[0].offset(HouseReadMoments.exit(HouseReadSites.Room.WAITING)));})
          .thenWaitUntil(()->h.assertTrue(HouseReadSites.inside(a)==null&&!LabyrinthDoors.isBusy(a)&&a.distanceToSqr(target.getCenter())<25,"the first reader goes through the office door into the original ordinary hall"))
          // 0.4.166: the House needs to see how the reader passes the time. Doing nothing keeps the door shut, with the
          // receptionist's word through the glass, until they pick something up; then the call comes and the House takes them.
          .thenWaitUntil(()->h.assertTrue(visit(b,HouseReadSites.Room.WAITING).getInt("Age")>=HouseReadMoments.WAIT+5,"the second reader's forty seconds pass"))
          .thenExecute(()->{h.assertTrue(!HouseReadMoments.canProceed(b,HouseReadSites.Room.WAITING)&&!f.in.getBlockState(bb[0].offset(HouseReadMoments.exit(HouseReadSites.Room.WAITING))).getValue(DoorBlock.OPEN)&&said(packets(b),"It won't be much longer"),"a reader who has done nothing is not called: the door stays shut and the receptionist asks them to wait");
              stand(b,f.in,bb[0],.5,0,1);click(b,bb[0].offset(HouseReadRooms.COAT_ENTRY));h.assertTrue(HouseReadSites.inside(b)==HouseReadSites.Room.WAITING&&!LabyrinthDoors.isBusy(b),"and the door back is locked too");
              stand(b,f.in,bb[0],-3.5,0,-3);click(b,bb[0].offset(HouseReadRemainingRooms.PAPER_AT));b.closeContainer();})
          // 0.4.172: the call opens the office door, and the room ends only as the reader walks through it.
          .thenWaitUntil(()->h.assertTrue(HouseReadMoments.canProceed(b,HouseReadSites.Room.WAITING)&&f.in.getBlockState(bb[0].offset(HouseReadMoments.exit(HouseReadSites.Room.WAITING))).getValue(DoorBlock.OPEN),"once they pick up the paper the receptionist calls the second reader and the office door opens"))
          .thenIdle(80).thenExecute(()->{h.assertTrue(HouseReadSites.inside(b)==HouseReadSites.Room.WAITING&&!HouseReadStory.closing(b),"the room waits for the reader to walk through the open door; no timer ends it first: inside "+HouseReadSites.inside(b)+", closing "+HouseReadStory.closing(b)+", at "+b.position().subtract(Vec3.atLowerCornerOf(bb[0])));stand(b,f.in,bb[0],.5,0,-13);})
          .thenWaitUntil(()->h.assertTrue(HouseReadSites.inside(b)==null&&!LabyrinthDoors.isBusy(b)&&b.position().distanceToSqr(a.position())<.01,"walking through it, the second reader is taken into that same shared hall"))
          .thenExecute(()->{
              h.assertTrue(f.data().returnCount(a.getUUID())==1&&f.data().returnCount(b.getUUID())==1,"each route contains exactly the genuine original forward crossing");var back=new LabyrinthData.Waypoint(from[0].dimension,Vec3.atBottomCenterOf(from[0].lower),from[0].facing.toYRot(),true);var originalKey=f.data().nodeKey(a.getUUID(),LabyrinthPlace.GRAY_CORRIDOR);h.assertTrue(f.data().node(a.getUUID(),originalKey)!=null,"the original destination has the ordinary native remembered map");
              h.assertTrue(HouseReadSites.next(a.server,a.getUUID())==HouseReadSites.Room.KITCHEN&&WitnessAccount.Story.of(LabyrinthPlace.READ_COATROOM.id())==null&&WitnessAccount.Story.of(LabyrinthPlace.READ_PORCH.id())==null&&WitnessAccount.Story.of(LabyrinthPlace.READ_KITCHEN.id())==null,"the next quiet moment is the kitchen table, still unentered and first in the order, and the quiet rooms are not Witness sources");
              var kept=HouseReadSites.state(b.server,b.getUUID()).getCompound("waiting");h.assertTrue(kept.getInt("CalledAt")>=kept.getInt("FirstAge")+60,"the call waits three seconds after a late first pick-up");
          }).thenSucceed();
    }

    /**
     * 0.4.397 (owner: "the far door works for the kitchen vignette. the door inside the home does not work"): a reader who goes into
     * the house before the whistle, and is still inside when it blows, has gone in, and the door inside the house opens.
     */
    @GameTest(template="empty",batch="read_porch_in",timeoutTicks=6000)
    public static void aReaderAlreadyInThePorchHouseWhenTheWhistleBlowsHasGoneIn(GameTestHelper h){
        var f=fixture(h);var p=player(h,f,"porch_early_in");var at=f.origin.offset(0,0,-5);f.chunks.hold(f.in,new AABB(at).inflate(6));BlockPos[] b={null};LabyrinthData.Door[] from={null};h.onEachTick(()->transition(p));
        h.startSequence().thenWaitUntil(()->h.assertTrue(f.chunks.ready(),"the original House door is loaded")).thenExecute(()->{from[0]=source(f);stand(p,f.in,at,.5,0,2);HouseReadSites.prepare(p,HouseReadSites.Room.PORCH);})
          .thenWaitUntil(()->h.assertTrue(ready(p,HouseReadSites.Room.PORCH),"the whole bounded private yard is complete"))
          .thenExecute(()->{b[0]=HouseReadSites.base(p.server,p.getUUID(),HouseReadSites.Room.PORCH);f.chunks.hold(f.out,HouseReadRooms.bounds(b[0],HouseReadSites.Room.PORCH));seed(p,HouseReadSites.Room.PORCH,from[0]);stand(p,f.out,b[0],.5,3,-12.5);})
          .thenWaitUntil(()->h.assertTrue(visit(p,HouseReadSites.Room.PORCH).getBoolean("WentIn"),"the reader is in the house before the whistle: "+visit(p,HouseReadSites.Room.PORCH)))
          .thenExecute(()->h.assertTrue(!visit(p,HouseReadSites.Room.PORCH).contains("Whistle")&&!HouseReadStory.ready(p,HouseReadSites.Room.PORCH)&&HouseReadStory.waiting(p,HouseReadSites.Room.PORCH).contains("Supper isn't on the table yet"),"before the whistle the door inside is shut and says what it waits for"))
          .thenWaitUntil(()->h.assertTrue(HouseRead.seen(f.data(),p.getUUID()).getCompound("porch").getString("First").equals("in"),"once the whistle blows, a reader already inside has gone in: "+HouseRead.seen(f.data(),p.getUUID()).getCompound("porch")))
          .thenExecute(()->{h.assertTrue(HouseReadStory.ready(p,HouseReadSites.Room.PORCH),"and the door inside the house opens");h.assertTrue(HouseRead.raw(f.data(),p.getUUID(),HouseRead.Trait.HOME).value().equals("HAVEN"),"going in reads as the house being a haven, as stepping in during the whistle always did");}).thenSucceed();
    }
    /** 0.4.842: there is ground behind the house to stand on now, a stoop before its front door and the rise the wood stands on. Whoever is there has not gone in. */
    @GameTest(template="empty",batch="read_porch_behind",timeoutTicks=5000)
    public static void whoeverStandsBehindThePorchHouseIsStillOutOfDoors(GameTestHelper h){
        var f=fixture(h);var p=player(h,f,"porch_behind");var at=f.origin.offset(0,0,-5);f.chunks.hold(f.in,new AABB(at).inflate(6));BlockPos[] b={null};LabyrinthData.Door[] from={null};h.onEachTick(()->transition(p));
        h.startSequence().thenWaitUntil(()->h.assertTrue(f.chunks.ready(),"the original House door is loaded")).thenExecute(()->{from[0]=source(f);stand(p,f.in,at,.5,0,2);HouseReadSites.prepare(p,HouseReadSites.Room.PORCH);})
          .thenWaitUntil(()->h.assertTrue(ready(p,HouseReadSites.Room.PORCH),"the whole bounded private yard is complete"))
          .thenExecute(()->{b[0]=HouseReadSites.base(p.server,p.getUUID(),HouseReadSites.Room.PORCH);f.chunks.hold(f.out,HouseReadRooms.bounds(b[0],HouseReadSites.Room.PORCH));yard(h,f.out,b[0]);seed(p,HouseReadSites.Room.PORCH,from[0]);
              h.assertTrue(!f.out.getBlockState(b[0].offset(0,2,-25)).isAir(),"there is a stoop to stand on");stand(p,f.out,b[0],.5,3,-24.6);})
          .thenIdle(6).thenExecute(()->{h.assertTrue(visit(p,HouseReadSites.Room.PORCH).getInt("Age")>2&&!visit(p,HouseReadSites.Room.PORCH).getBoolean("WentIn"),"a reader on the stoop has not gone in: "+visit(p,HouseReadSites.Room.PORCH));
              // Some spot among the trunks with room for a reader, as high as the house's floor or higher.
              Vec3 spot=null;for(int z=-30;z>-57&&spot==null;z--)for(int x=-4;x<=4&&spot==null;x++)for(int y=3;y<9&&spot==null;y++){
                  var feet=b[0].offset(x,y,z);if(f.out.getBlockState(feet.below()).isCollisionShapeFullBlock(f.out,feet.below())&&f.out.noCollision(new AABB(feet).expandTowards(0,1,0)))spot=new Vec3(x+.5,y,z+.5);}
              h.assertTrue(spot!=null,"the ground behind the house lies as high as its floor somewhere");stand(p,f.out,b[0],spot.x,spot.y,spot.z);})
          .thenIdle(6).thenExecute(()->{h.assertTrue(!visit(p,HouseReadSites.Room.PORCH).getBoolean("WentIn"),"nor has one among the trees behind it");
              stand(p,f.out,b[0],.5,3,-24.6);var own=HouseReadSites.state(p.server,p.getUUID());own.getCompound("porch").putInt("Age",HouseReadPorch.TRUCK-2);f.data().setStateEntry(HouseReadSites.STATE,p.getUUID().toString(),own);})
          .thenIdle(6).thenExecute(()->{h.assertTrue(visit(p,HouseReadSites.Room.PORCH).contains("Truck"),"and the evening goes on for whoever is still out there: "+visit(p,HouseReadSites.Room.PORCH));stand(p,f.out,b[0],.5,3,-12.5);})
          .thenIdle(6).thenExecute(()->h.assertTrue(visit(p,HouseReadSites.Room.PORCH).getBoolean("WentIn"),"a reader in the front room has")).thenSucceed();
    }
    /** What stands in the yard stands the right way round, and goes on where it should. */
    private static void yard(GameTestHelper h,ServerLevel l,BlockPos b){
        // The mailbox's door is on its model's north side: it opens toward the drive.
        var box=b.offset(10,0,-23);var s=l.getBlockState(box);h.assertTrue(s.is(HouseReadRegistry.FITTING.get())&&s.getValue(HouseReadPropBlock.PART)==HouseReadPropBlock.Part.MAILBOX,"the mailbox stands at the end of the gravel");
        h.assertTrue(l.getBlockState(box.relative(s.getValue(HorizontalDirectionalBlock.FACING).getOpposite()).below()).is(Blocks.GRAVEL),"and opens toward the drive, not toward the house: "+s.getValue(HorizontalDirectionalBlock.FACING));
        // The clock over the front door keeps the evening's hour, not the real one.
        h.assertTrue(l.getBlockEntity(b.offset(0,5,-23)) instanceof HouseReadPropBlock.Fitting clock&&clock.read().contains("From")&&clock.read().getInt("From")/3600==18,"the kitchen's clock shows an hour of its own, in the evening");
        // The chimney comes up from the floor of the roof space, seen through the window at the back.
        for(int y=8;y<=19;y++)for(int x=3;x<=4;x++)for(int z=-21;z<=-20;z++)h.assertTrue(l.getBlockState(b.offset(x,y,z)).is(HouseReadRegistry.LOT_WALL.get()),"the chimney stands on something: nothing of it at "+x+","+y+","+z);
        // From the side gate's gravel one goes on along worn ground, without a strip of grass between, to where the trees stand.
        var seen=new java.util.HashSet<BlockPos>();var next=new java.util.ArrayDeque<BlockPos>();next.add(new BlockPos(-10,0,-8));int far=0;
        while(!next.isEmpty()){var at=next.poll();if(!seen.add(at)||at.getX()<-31||at.getX()>-7||at.getZ()<-16||at.getZ()>0)continue;int y=8;while(y>-3&&!l.getBlockState(b.offset(at.getX(),y,at.getZ())).isSolidRender(l,b.offset(at.getX(),y,at.getZ())))y--;
            var ground=l.getBlockState(b.offset(at.getX(),y,at.getZ()));if(!ground.is(Blocks.GRAVEL)&&!ground.is(Blocks.COARSE_DIRT))continue;far=Math.min(far,at.getX());for(var side:Direction.Plane.HORIZONTAL)next.add(at.relative(side));}
        h.assertTrue(far<=-27,"the trodden way goes on from the gravel into the trees: it stops at x "+far);
    }
    @GameTest(template="empty",batch="read_porch",timeoutTicks=6000)
    public static void porchWhistleVoiceAndAllQuietWaysOnRemainPersonalAndTheRailWritesUnseen(GameTestHelper h){
        var f=fixture(h);var p=player(h,f,"porch_reader");var peer=player(h,f,"porch_peer");var at=f.origin.offset(0,0,-5);f.chunks.hold(f.in,new AABB(at).inflate(6));BlockPos[] b={null};LabyrinthData.Door[] from={null};h.onEachTick(()->transition(p));
        h.startSequence().thenWaitUntil(()->h.assertTrue(f.chunks.ready(),"the original House door is loaded")).thenExecute(()->{from[0]=source(f);stand(p,f.in,at,.5,0,2);stand(peer,f.in,at,2.5,0,2);HouseReadSites.prepare(p,HouseReadSites.Room.PORCH);})
          .thenWaitUntil(()->h.assertTrue(ready(p,HouseReadSites.Room.PORCH),"the whole bounded private yard is complete"))
          .thenExecute(()->{b[0]=HouseReadSites.base(p.server,p.getUUID(),HouseReadSites.Room.PORCH);f.chunks.hold(f.out,HouseReadRooms.bounds(b[0],HouseReadSites.Room.PORCH));HouseReadAudit.check(h,f.out,b[0],HouseReadSites.Room.PORCH);seed(p,HouseReadSites.Room.PORCH,from[0]);
              // 0.4.166: before the whistle has been answered the gate back to the House is locked.
              var entry=f.data().door("house_read/"+p.getUUID()+"/porch/entry");stand(p,f.out,b[0],.5,0,11.5);click(p,entry.lower);h.assertTrue(HouseReadSites.inside(p)==HouseReadSites.Room.PORCH&&!LabyrinthDoors.isBusy(p)&&!HouseReadStory.ready(p,HouseReadSites.Room.PORCH),"the porch's way back is locked until the House has its answer");
              h.assertTrue(HouseReadStory.waiting(p,HouseReadSites.Room.PORCH).equals("The door won't open. Supper isn't on the table yet."),"before the whistle, the locked door says what it waits for: "+HouseReadStory.waiting(p,HouseReadSites.Room.PORCH));
              stand(p,f.out,b[0],.5,0,8.5);p.lookAt(EntityAnchorArgument.Anchor.EYES,b[0].offset(HouseReadRooms.RAIL_AT).getCenter());HouseReadExport.save(f.out,b[0],HouseReadSites.Room.PORCH,"porch");})
          .thenWaitUntil(()->h.assertTrue(visit(p,HouseReadSites.Room.PORCH).getInt("Age")>=435,"the actual ten-second whistle and quiet observation window finish"))
          .thenExecute(()->{
              var packets=packets(p);h.assertTrue(packets.stream().anyMatch(x->x instanceof net.minecraft.network.protocol.game.ClientboundSoundPacket s&&s.getSound().value()==HouseReadRegistry.WHISTLE.get()),"the actual reader hears the original positional whistle");
              // 0.4.201: the call in for supper is a line of text, not a voice.
              h.assertTrue(packets.stream().anyMatch(x->x instanceof net.minecraft.network.protocol.game.ClientboundSystemChatPacket c&&c.overlay()&&c.content().getString().equals("“"+HouseReadTexts.SUPPER+"”")),"the reader is called in for supper in words on the action bar");
              h.assertTrue(packets(peer).stream().noneMatch(x->x instanceof net.minecraft.network.protocol.game.ClientboundSystemChatPacket c&&c.content().getString().contains(HouseReadTexts.SUPPER)),"the other reader is not called in to this reader's supper");h.assertTrue(!visit(p,HouseReadSites.Room.PORCH).getBoolean("Written"),"watching the rail through the entire window keeps it plain");p.setYRot(0);p.setXRot(0);
              // 0.4.397: after the whistle, the locked door says what it is waiting for.
              h.assertTrue(HouseReadStory.waiting(p,HouseReadSites.Room.PORCH).contains("calling you in"),"after the whistle, the door says someone is calling the reader in: "+HouseReadStory.waiting(p,HouseReadSites.Room.PORCH));
          }).thenWaitUntil(()->h.assertTrue(visit(p,HouseReadSites.Room.PORCH).getBoolean("Written"),"the supplied carving appears only after the actual reader looks away"))
          .thenExecute(()->{
              for(var rel:List.of(new BlockPos(0,3,-24),new BlockPos(-15,0,-8),new BlockPos(14,0,-42)))h.assertTrue(f.data().doorAt(f.out.dimension(),b[0].offset(rel))!=null,"kitchen, side and road each have their own real way on");
              h.assertTrue(!f.out.getBlockState(b[0].offset(HouseReadRooms.SCREEN)).getValue(DoorBlock.OPEN),"the ordinary screen door is a genuine native door");
              var text=String.join(" ",HouseReadTexts.book(true).get(DataComponents.WRITTEN_BOOK_CONTENT).pages().stream().map(page->page.raw().getString()).toList());h.assertTrue(text.equals(HouseReadTexts.PORCH.replace("\n\n"," ")),"all supplied rail prose survives native pagination verbatim");
              // The rail sits in front of the lit front window: looking through its gap at the window from the lawn, and never going in, is the design's DANGER.
              h.assertTrue(HouseRead.raw(f.data(),p.getUUID(),HouseRead.Trait.HOME).equals(new HouseRead.Category("DANGER",HouseRead.Strength.TENTATIVE))&&HouseRead.seen(f.data(),p.getUUID()).getCompound("porch").getString("First").equals("window"),"looking in at the lit window from the lawn and staying out reads danger, tentatively: "+HouseRead.raw(f.data(),p.getUUID(),HouseRead.Trait.HOME));
              f.reload();h.assertTrue(visit(p,HouseReadSites.Room.PORCH).getInt("Age")>=435&&visit(p,HouseReadSites.Room.PORCH).getBoolean("Written"),"the quiet timer and same original rail state survive saved-data reload");
              // 0.4.172 (owner: "The rope swing should be interactive. Players should be able to swing."): the swing seats the reader.
              var swing=b[0].offset(-10,0,2);stand(p,f.out,b[0],-9,0,3.5);click(p,swing);
              h.assertTrue(p.getVehicle() instanceof io.github.knaitoe.theoldesthouse.house.SeatEntity seat&&seat.swinging()&&f.out.getBlockState(swing).getValue(HouseReadPropBlock.TURNED)&&f.out.getBlockState(swing.above()).isAir(),"the rope swing seats the reader, and the still seat and ropes give way to the moving ones");
          }).thenIdle(60).thenExecute(()->{var seat=p.getVehicle();h.assertTrue(seat!=null&&Math.abs(seat.getZ()-(b[0].getZ()+2.5))>.2&&seat.getY()>b[0].getY()+.5,"and swings them along its arc: "+(seat==null?"off":seat.position().subtract(Vec3.atLowerCornerOf(b[0]))));
              // 0.4.423 (owner: "players should be able to jump from swings. The game should give them an appropriate launch based on their
              // velocity"): at full reach, going forward through the bottom of the arc, a jump throws the reader out ahead, off the seat.
              var swinging=(io.github.knaitoe.theoldesthouse.house.SeatEntity)seat;swinging.swing(f.out.getGameTime()-157);
              var pivot=HouseReadSwing.pivot(HouseReadSwing.pair(f.out,b[0].offset(-10,0,2)));var leftFrom=HouseReadSwing.seat(pivot,net.minecraft.core.Direction.NORTH,HouseReadSwing.angle(157));
              var away=HouseReadSwing.jump(p);
              h.assertTrue(away!=null&&!p.isPassenger()&&away.z<-.3&&Math.abs(away.x)<.01&&Math.abs(away.y-HouseReadSwing.HOP)<.03&&p.getDeltaMovement().equals(away),"a jump going forward through the bottom of the arc throws the reader out ahead, faster than the seat was going: "+away);
              h.assertTrue(p.position().distanceTo(leftFrom)<.2,"they leave from the seat, not from beside the swing: "+p.position().subtract(leftFrom));
              // 0.4.443 (owner: "The swing should offer some forward momentum from jumps too"): the legs push off forward on every jump.
              var still=HouseReadSwing.launch(Vec3.ZERO,net.minecraft.core.Direction.NORTH);var back=HouseReadSwing.launch(new Vec3(0,0,.21),net.minecraft.core.Direction.NORTH);
              h.assertTrue(Math.abs(still.z+HouseReadSwing.PUSH)<1e-9&&Math.abs(still.y-HouseReadSwing.HOP)<1e-9&&still.x==0,"where the seat stops, a jump still hops forward: "+still);
              h.assertTrue(back.z>-.01&&back.z<.21*HouseReadSwing.CARRY,"going back, the push forward takes most of the way back off: "+back);
              h.assertTrue(away.z<-.45,"going forward, the push adds to the seat's speed (the seat alone gave about a third of a block a tick): "+away);
          }).thenIdle(3).thenExecute(()->{
              h.assertTrue(packets(p).stream().anyMatch(x->x instanceof net.minecraft.network.protocol.game.ClientboundSetEntityMotionPacket m&&m.getId()==p.getId()&&m.getZa()<-.3),"the reader's own client is told how fast they left");
              // 0.4.443: the empty swing goes on moving while the reader is in the air, so the still seat is not put back under them.
              var swing=b[0].offset(-10,0,2);var seats=f.out.getEntitiesOfClass(io.github.knaitoe.theoldesthouse.house.SeatEntity.class,new net.minecraft.world.phys.AABB(swing).inflate(4));
              h.assertTrue(f.out.getBlockState(swing).getValue(HouseReadPropBlock.TURNED)&&f.out.getBlockState(swing.above()).isAir()&&seats.size()==1&&seats.getFirst().swinging()&&!seats.getFirst().isVehicle(),"the empty swing keeps moving while the reader who jumped is in the air: "+seats.size());
          }).thenIdle(io.github.knaitoe.theoldesthouse.house.SeatEntity.CLEAR+30).thenExecute(()->{
              var swing=b[0].offset(-10,0,2);h.assertTrue(!f.out.getBlockState(swing).getValue(HouseReadPropBlock.TURNED)&&f.out.getBlockState(swing.above()).is(HouseReadRegistry.ROPE.get())&&f.out.getBlockState(swing.east().above(3)).is(HouseReadRegistry.ROPE.get()),"once it has come back through the bottom of its arc the still swing and its ropes are put back");
              h.assertTrue(f.out.getEntitiesOfClass(io.github.knaitoe.theoldesthouse.house.SeatEntity.class,new net.minecraft.world.phys.AABB(swing).inflate(4)).isEmpty(),"and the moving seat is gone");
              h.assertTrue(packets(p).stream().noneMatch(x->x instanceof net.minecraft.network.protocol.game.ClientboundLevelParticlesPacket particles&&particles.getParticle().getType()==net.minecraft.core.particles.ParticleTypes.GLOW),"no sparkles drift over the yard");
              var entry=f.data().door("house_read/"+p.getUUID()+"/porch/entry");stand(p,f.out,b[0],.5,0,11.5);click(p,entry.lower);
          }).thenWaitUntil(()->h.assertTrue(HouseReadSites.inside(p)==null&&!LabyrinthDoors.isBusy(p),"once the House has its answer the actual entry opens, after the closing line"))
          .thenExecute(()->h.assertTrue(p.getHealth()==20&&f.data().returnCount(p.getUUID())==0,"there is no punishment or story credit for this quiet moment")).thenSucceed();
    }
    @GameTest(template="empty",batch="read_waiting",timeoutTicks=6000)
    public static void waitingObjectsArePrivateTheBellNeverShortensTheWaitAndAllBorrowedOriginalsReturn(GameTestHelper h){
        var f=fixture(h);var p=player(h,f,"waiting_reader");var peer=player(h,f,"waiting_peer");var at=f.origin.offset(0,0,-5);f.chunks.hold(f.in,new AABB(at).inflate(8));BlockPos[] b={null},coldCoat={null};LabyrinthData.Door[] from={null};int[] paused={0};ItemStack[] head={null},extra={null};LiteraryActor[] clerk={null};h.onEachTick(()->transition(p));
        h.startSequence().thenWaitUntil(()->h.assertTrue(f.chunks.ready(),"source loaded")).thenExecute(()->{from[0]=source(f);var privateState=HouseReadSites.state(p.server,p.getUUID());privateState.putInt("Index",1390);f.data().setStateEntry(HouseReadSites.STATE,p.getUUID().toString(),privateState);coldCoat[0]=HouseReadSites.base(p.server,p.getUUID(),HouseReadSites.Room.COATROOM);h.assertTrue(f.in.getChunkSource().getChunkNow(coldCoat[0].getX()>>4,coldCoat[0].getZ()>>4)==null,"the unrelated private coatroom begins genuinely unloaded");stand(p,f.in,at,.5,0,2);stand(peer,f.in,at,2.5,0,2);HouseReadSites.prepare(p,HouseReadSites.Room.WAITING);})
          .thenWaitUntil(()->h.assertTrue(ready(p,HouseReadSites.Room.WAITING),"the actual waiting-room copy finishes"))
          .thenExecute(()->{
              b[0]=HouseReadSites.base(p.server,p.getUUID(),HouseReadSites.Room.WAITING);f.chunks.hold(f.in,HouseReadRooms.bounds(b[0],HouseReadSites.Room.WAITING));HouseReadAudit.check(h,f.in,b[0],HouseReadSites.Room.WAITING);
              for(int x:new int[]{-7,7})for(int y=0;y<=3;y++)h.assertTrue(f.in.getBlockState(b[0].offset(x,y,-12)).is(HouseReadRegistry.PANELS.get()),"the side walls stand whole where the reception counter meets them: "+x+","+y);
              seed(p,HouseReadSites.Room.WAITING,from[0]);stand(p,f.in,b[0],-2.5,0,-9.5);click(p,b[0].offset(HouseReadRemainingRooms.BELL_AT));h.assertTrue(!HouseReadMoments.canProceed(p,HouseReadSites.Room.WAITING)&&!f.in.getBlockState(b[0].offset(HouseReadMoments.exit(HouseReadSites.Room.WAITING))).getValue(DoorBlock.OPEN),"a real bell click neither unlocks nor shortens the wait");
              for(int i=0;i<36;i++)p.getInventory().setItem(i,new ItemStack(Items.COBBLESTONE,64));head[0]=new ItemStack(Items.DIAMOND_HELMET);head[0].setDamageValue(41);head[0].set(DataComponents.CUSTOM_NAME,Component.literal("Original waiting hat"));p.setItemSlot(EquipmentSlot.HEAD,head[0].copy());
              stand(p,f.in,b[0],-3.5,0,-3);p.lookAt(EntityAnchorArgument.Anchor.EYES,b[0].offset(HouseReadRemainingRooms.CALENDAR_AT).getCenter());click(p,b[0].offset(HouseReadRemainingRooms.GLASSES_AT));h.assertTrue(HouseReadSites.loan(p.getItemBySlot(EquipmentSlot.HEAD),p.getUUID()),"reading glasses really occupy the head slot with the original safely held");
              h.assertTrue(HouseRead.raw(f.data(),p.getUUID(),HouseRead.Trait.AGE).equals(new HouseRead.Category("ANALOG",HouseRead.Strength.TENTATIVE)),"putting on the reading glasses first reads the reader as older, tentatively");
              click(p,b[0].offset(HouseReadRemainingRooms.PAPER_AT));p.closeContainer();stand(p,f.in,b[0],-3.5,0,-1.5);click(p,b[0].offset(-6,0,-2));h.assertTrue(p.isPassenger()&&p.getMainHandItem().is(HouseReadRegistry.PAPER.get()),"a reader can actually sit with the borrowed newspaper still in hand");
              stand(p,f.in,b[0],4.5,0,-2);click(p,b[0].offset(HouseReadRemainingRooms.PHONE_AT));h.assertTrue(p.getMainHandItem().is(HouseReadRegistry.PHONE.get()),"the actual phone is borrowed into the original hand slot with a full pack");
              // 0.4.786: a shape seated behind the glass under 0.4.765 to 0.4.785, as that code seated it, for the room to take away.
              var old=LiteraryRegistry.ACTOR.get().create(f.in);old.appearance(LiteraryActor.SILHOUETTE,HouseReadPorch.SITTER);old.bind(LabyrinthPlace.READ_WAITING,p.getUUID());old.setNoGravity(true);old.setNoAi(true);old.moveTo(b[0].getX()+2.5,b[0].getY()+.5,b[0].getZ()-13.4,0,0);h.assertTrue(f.in.addFreshEntity(old),"the old shape is seated");
              var planted=HouseReadSites.state(p.server,p.getUUID());var w=planted.getCompound(HouseReadSites.Room.WAITING.key());w.putUUID("Clerk",old.getUUID());planted.put(HouseReadSites.Room.WAITING.key(),w);f.data().setStateEntry(HouseReadSites.STATE,p.getUUID().toString(),planted);clerk[0]=old;
          }).thenIdle(40).thenExecute(()->{
              {h.assertTrue(clerk[0].isRemoved()&&!visit(p,HouseReadSites.Room.WAITING).hasUUID("Clerk"),"0.4.786 (owner: \"it's supposed to be an empty waiting room\"): a shape seated behind the glass before is taken away");
               h.assertTrue(f.in.getEntitiesOfClass(LiteraryActor.class,HouseReadRooms.bounds(b[0],HouseReadSites.Room.WAITING),a->!a.isRemoved()).isEmpty(),"0.4.786: nobody sits behind the frosted glass; the waiting room is empty");
               HouseReadSites.use(p,b[0].offset(-3,1,-12),HouseReadPropBlock.Part.RECEPTION);h.assertTrue(visit(p,HouseReadSites.Room.WAITING).getBoolean("Sheet"),"0.4.765: the sign-in sheet on the counter is read");}
              var phonePackets=packets(p);h.assertTrue(phonePackets.stream().anyMatch(x->x instanceof net.minecraft.network.protocol.common.ClientboundCustomPayloadPacket packet&&packet.payload() instanceof io.github.knaitoe.theoldesthouse.network.HarriganPhonePayload phone&&phone.state().getBoolean("WaitingRoom")),"the existing native phone screen receives only the lock-screen state");
              h.assertTrue(packets(peer).stream().noneMatch(x->x instanceof net.minecraft.network.protocol.common.ClientboundCustomPayloadPacket packet&&packet.payload() instanceof io.github.knaitoe.theoldesthouse.network.HarriganPhonePayload),"a peer receives no private phone data");
              p.drop(false);extra[0]=new ItemStack(Items.APPLE);extra[0].set(DataComponents.CUSTOM_NAME,Component.literal("Original pocket apple"));p.setItemInHand(InteractionHand.MAIN_HAND,extra[0].copy());
              p.gameMode.changeGameModeForPlayer(net.minecraft.world.level.GameType.SPECTATOR);paused[0]=visit(p,HouseReadSites.Room.WAITING).getInt("Age");
          }).thenIdle(25).thenExecute(()->{h.assertTrue(visit(p,HouseReadSites.Room.WAITING).getInt("Age")==paused[0],"an observer cannot advance occupied time");p.gameMode.changeGameModeForPlayer(net.minecraft.world.level.GameType.SURVIVAL);p.setNoGravity(true);f.reload();})
          .thenWaitUntil(()->h.assertTrue(visit(p,HouseReadSites.Room.WAITING).getInt("Age")>=HouseReadMoments.WAIT,"the forty-second occupied wait completes after reload"))
          .thenExecute(()->{
              var seen=HouseRead.seen(f.data(),p.getUUID()).getCompound("waiting");h.assertTrue(seen.getString("First").equals("glasses")&&seen.getString("Kept").equals("glasses")&&HouseRead.raw(f.data(),p.getUUID(),HouseRead.Trait.AGE).equals(new HouseRead.Category("ANALOG",HouseRead.Strength.SETTLED)),"still wearing the glasses when the door clicks settles it; the paper, chair and phone after them are only observed");
              for(var rel:List.of(HouseReadRemainingRooms.PAPER_AT,HouseReadRemainingRooms.CRT_AT,HouseReadRemainingRooms.PHONE_AT)){double d=Math.sqrt(rel.getX()*rel.getX()+rel.getZ()*rel.getZ());h.assertTrue(d>5.5&&d<7.5,"the three ways to pass the time stand about seven blocks from the door: "+rel);}
              h.assertTrue(f.in.getBlockState(b[0].offset(HouseReadRemainingRooms.OUTLET_AT)).getValue(HouseReadPropBlock.PART)==HouseReadPropBlock.Part.OUTLET&&f.in.getBlockState(b[0].offset(7,1,-2)).is(HouseReadRegistry.WINDOW.get()),"the phone charges at its outlet and the phone chair has its clear window onto the lot");
              h.assertTrue(f.in.getBlockState(b[0].offset(HouseReadMoments.exit(HouseReadSites.Room.WAITING))).getValue(DoorBlock.OPEN),"the actual exit opens regardless of what was handled");HouseReadExport.save(f.in,b[0],HouseReadSites.Room.WAITING,"waiting_room");stand(p,f.in,b[0],.5,0,1);click(p,b[0].offset(HouseReadRooms.COAT_ENTRY));
          }).thenWaitUntil(()->h.assertTrue(HouseReadSites.inside(p)==null&&!LabyrinthDoors.isBusy(p),"after the call the native original entry opens too, after the closing line"))
          .thenExecute(()->{h.assertTrue(f.in.getChunkSource().getChunkNow(coldCoat[0].getX()>>4,coldCoat[0].getZ()>>4)==null,"returning borrowed waiting-room objects must not load the unrelated coatroom");h.assertTrue(ItemStack.matches(head[0],p.getItemBySlot(EquipmentSlot.HEAD)),"the original named/damaged helmet returns exactly");for(int i=0;i<36;i++)h.assertTrue(p.getInventory().getItem(i).is(Items.COBBLESTONE)&&p.getInventory().getItem(i).getCount()==64,"the full original pack returns intact");h.assertTrue(f.in.getEntitiesOfClass(net.minecraft.world.entity.item.ItemEntity.class,p.getBoundingBox().inflate(5),e->ItemStack.matches(extra[0],io.github.knaitoe.theoldesthouse.house.FoodGoesOff.withoutClock(e.getItem()))).size()==1,"an item put into the borrowed hand is preserved exactly once even when the original pack is full (an apple, so going off in the House)");h.assertTrue(f.data().returnCount(p.getUUID())==0,"quiet waiting gives no story return or reward");}).thenSucceed();
    }

    @GameTest(template="empty",batch="read_routine",timeoutTicks=6000)
    public static void oneRoutineItemAtATimeIsPickedUpAndUsedAtTheMirrorWhichEndsTheBathroom(GameTestHelper h){
        var f=fixture(h);var p=player(h,f,"routine_reader");var at=f.origin.offset(0,0,-5);var target=f.origin.offset(0,0,-45);f.chunks.hold(f.in,new AABB(at).inflate(8));f.chunks.hold(f.in,new AABB(target).inflate(7));BlockPos[] b={null};LabyrinthData.Door[] from={null};int[] first={-1},second={-1};ItemStack[] own={null};h.onEachTick(()->transition(p));
        h.startSequence().thenWaitUntil(()->h.assertTrue(f.chunks.ready(),"source loaded")).thenExecute(()->{from[0]=source(f);for(var pos:BlockPos.betweenClosed(target.offset(-4,-1,-5),target.offset(4,-1,5)))f.in.setBlock(pos,Blocks.OAK_PLANKS.defaultBlockState(),18);LabyrinthBuilder.buildCorridor(f.in,target);LabyrinthBuilder.registerDoors(f.data(),LabyrinthPlace.GRAY_CORRIDOR,target);stand(p,f.in,at,.5,0,2);HouseReadSites.prepare(p,HouseReadSites.Room.BATHROOM);})
          .thenWaitUntil(()->h.assertTrue(ready(p,HouseReadSites.Room.BATHROOM),"the actual bathroom finishes"))
          .thenExecute(()->{
              b[0]=HouseReadSites.base(p.server,p.getUUID(),HouseReadSites.Room.BATHROOM);HouseReadAudit.check(h,f.in,b[0],HouseReadSites.Room.BATHROOM);seed(p,HouseReadSites.Room.BATHROOM,from[0]);stand(p,f.in,b[0],.5,0,-7.5);
              // 0.4.167: sixteen tools, two to a block, on eight blocks; a set's two blocks side by side.
              var kinds=new HashSet<HouseReadPropBlock.Part>();int[] groups=new int[8];for(int i=0;i<8;i++){var rel=HouseReadRemainingRooms.ROUTINE_PLACES.get(i);h.assertTrue(rel.getY()==1,"every routine sits on the vanity counter");var part=f.in.getBlockState(b[0].offset(rel)).getValue(HouseReadPropBlock.PART);kinds.add(part);groups[i]=HouseReadPropBlock.routine(part);}
              h.assertTrue(kinds.size()==8&&java.util.stream.IntStream.range(0,4).allMatch(k->groups[2*k]/2==groups[2*k+1]/2),"eight distinct routine blocks, each set's pair side by side: "+java.util.Arrays.toString(groups));
              h.assertTrue(f.in.getBlockState(b[0].offset(HouseReadRemainingRooms.POSTCARD_AT)).getValue(HouseReadPropBlock.PART)==HouseReadPropBlock.Part.POSTCARD,"the postcard moved up beside the mirror's top");
              own[0]=new ItemStack(Items.COMPASS);own[0].set(DataComponents.CUSTOM_NAME,Component.literal("Original pocket compass"));p.setItemInHand(InteractionHand.MAIN_HAND,own[0].copy());
              // Pick up one item, then change your mind to an item from another set: the first goes back.
              var a=b[0].offset(HouseReadRemainingRooms.ROUTINE_PLACES.get(0));int ga=HouseReadPropBlock.routine(f.in.getBlockState(a).getValue(HouseReadPropBlock.PART));
              p.gameMode.useItemOn(p,p.serverLevel(),p.getMainHandItem(),InteractionHand.MAIN_HAND,new BlockHitResult(new Vec3(a.getX()+3/16.0,a.getY()+.15,a.getZ()+.5),Direction.UP,a,false));first[0]=HouseReadMoments.PAIRS[ga][0];
              h.assertTrue(p.getMainHandItem().is(HouseReadRegistry.ROUTINES.get(first[0]).get())&&HouseReadSites.loan(p.getMainHandItem(),p.getUUID())&&f.in.getBlockState(a).getValue(HouseReadPropBlock.LIFTED)==1,"the chosen item comes into the hand and leaves its place on the counter");
              h.assertTrue(HouseRead.raw(f.data(),p.getUUID(),HouseRead.Trait.HAIR).equals(new HouseRead.Category(HouseReadMoments.HAIR[HouseReadMoments.set(first[0])],HouseRead.Strength.TENTATIVE)),"the first item sets the routine, tentatively");
              var c=b[0].offset(HouseReadRemainingRooms.ROUTINE_PLACES.get(2));int gc=HouseReadPropBlock.routine(f.in.getBlockState(c).getValue(HouseReadPropBlock.PART));
              p.gameMode.useItemOn(p,p.serverLevel(),p.getMainHandItem(),InteractionHand.MAIN_HAND,new BlockHitResult(new Vec3(c.getX()+12/16.0,c.getY()+.15,c.getZ()+.5),Direction.UP,c,false));second[0]=HouseReadMoments.PAIRS[gc][1];
              h.assertTrue(p.getMainHandItem().is(HouseReadRegistry.ROUTINES.get(second[0]).get())&&f.in.getBlockState(a).getValue(HouseReadPropBlock.LIFTED)==0&&f.in.getBlockState(c).getValue(HouseReadPropBlock.LIFTED)==2,"picking another puts the first back: only one is ever in the hand");
              // 0.4.167: the first tool can be taken up again, and put back by its own place, before anything is used at the glass.
              p.gameMode.useItemOn(p,p.serverLevel(),p.getMainHandItem(),InteractionHand.MAIN_HAND,new BlockHitResult(new Vec3(a.getX()+3/16.0,a.getY()+.15,a.getZ()+.5),Direction.UP,a,false));
              h.assertTrue(p.getMainHandItem().is(HouseReadRegistry.ROUTINES.get(first[0]).get())&&f.in.getBlockState(a).getValue(HouseReadPropBlock.LIFTED)==1&&f.in.getBlockState(c).getValue(HouseReadPropBlock.LIFTED)==0,"a tool put back can be picked up again");
              p.gameMode.useItemOn(p,p.serverLevel(),p.getMainHandItem(),InteractionHand.MAIN_HAND,new BlockHitResult(new Vec3(c.getX()+12/16.0,c.getY()+.15,c.getZ()+.5),Direction.UP,c,false));
              h.assertTrue(p.getInventory().items.stream().filter(i->i.getItem()!=Items.AIR&&HouseReadSites.loan(i,p.getUUID())).count()==1,"never more than one routine item is lent");
              h.assertTrue(HouseRead.raw(f.data(),p.getUUID(),HouseRead.Trait.HAIR).strength()==HouseRead.Strength.UNCERTAIN,"changing one's mind to another set makes the read uncertain");
              // Use it at the mirror: the routine is done, and it ends the bathroom.
              click(p,b[0].offset(HouseReadRemainingRooms.BATH_MIRROR));
              h.assertTrue(HouseRead.raw(f.data(),p.getUUID(),HouseRead.Trait.HAIR).equals(new HouseRead.Category(HouseReadMoments.HAIR[HouseReadMoments.set(second[0])],HouseRead.Strength.SETTLED))&&HouseRead.seen(f.data(),p.getUUID()).getCompound("bathroom").getInt("Used")==second[0],"using the item in hand at the mirror decides the routine");
              var d=b[0].offset(HouseReadRemainingRooms.ROUTINE_PLACES.get(1));p.gameMode.useItemOn(p,p.serverLevel(),p.getMainHandItem(),InteractionHand.MAIN_HAND,new BlockHitResult(new Vec3(d.getX()+.5,d.getY()+.15,d.getZ()+.5),Direction.UP,d,false));
              h.assertTrue(p.getMainHandItem().is(HouseReadRegistry.ROUTINES.get(second[0]).get())&&f.in.getBlockState(d).getValue(HouseReadPropBlock.LIFTED)==0,"after the routine nothing else on the counter can be played with");
              HouseReadExport.save(f.in,b[0],HouseReadSites.Room.BATHROOM,"bathroom_before_bed");
          })
          .thenWaitUntil(()->h.assertTrue(visit(p,HouseReadSites.Room.BATHROOM).getBoolean("LightOff")&&HouseReadMoments.canProceed(p,HouseReadSites.Room.BATHROOM),"the light goes out by itself and the bedroom door opens"))
          .thenExecute(()->{for(var rel:HouseReadRemainingRooms.BATH_LIGHTS)h.assertTrue(f.in.getBlockState(b[0].offset(rel)).getValue(HouseReadPropBlock.TURNED),"both actual lights are off: "+rel);
              {var t=visit(p,HouseReadSites.Room.BATHROOM);h.assertTrue(t.getInt("LightsOutAt")<=HouseReadMoments.KNOCK_AT?!t.getBoolean("Knocked"):t.getBoolean("Knocked")&&t.contains("GoneAt"),"0.4.765: someone knocks from the hall unless the routine is over first, and goes once the light is out: age "+t.getInt("Age")+", lights out "+t.getInt("LightsOutAt"));}
              h.assertTrue(HouseReadProse.bathroom(HouseRead.seen(f.data(),p.getUUID()).getCompound("bathroom")).startsWith("reached for the "+HouseReadMoments.ROUTINES[first[0]]+", then "),"the account says where the hand went first and what was done: "+HouseReadProse.bathroom(HouseRead.seen(f.data(),p.getUUID()).getCompound("bathroom")));})
          .thenIdle(100).thenExecute(()->{h.assertTrue(HouseReadSites.inside(p)==HouseReadSites.Room.BATHROOM&&!HouseReadStory.closing(p),"in the dark the bathroom waits for the reader to walk through to the bedroom; no timer ends it first");stand(p,f.in,b[0],4.5,0,-11.5);})
          .thenWaitUntil(()->h.assertTrue(HouseReadSites.inside(p)==null&&!LabyrinthDoors.isBusy(p),"walking through to the bedroom in the dark, the House takes the reader on"))
          .thenExecute(()->{var shown=HouseReadStory.last(p.getUUID());h.assertTrue(shown!=null&&shown.text().equals(HouseReadStory.closing(HouseReadSites.Room.BATHROOM))&&shown.sound().equals("minecraft:block.lever.click"),"the bathroom is cut off with its own switch and the House's closing line: "+shown);
              h.assertTrue(ItemStack.matches(own[0],p.getMainHandItem())&&p.getInventory().items.stream().noneMatch(i->HouseReadSites.loan(i,p.getUUID())),"the reader's own item is back in their hand and no routine item leaves the bathroom");
              for(var rel:HouseReadRemainingRooms.ROUTINE_PLACES)h.assertTrue(f.in.getBlockState(b[0].offset(rel)).getValue(HouseReadPropBlock.LIFTED)==0,"every routine is back in its place: "+rel);})
          .thenSucceed();
    }

    @GameTest(template="empty",batch="read_light",timeoutTicks=5000)
    public static void theBedroomOpensWithoutTouchingAnyRoutineAndThePostcardNeverChangesInView(GameTestHelper h){
        var f=fixture(h);var p=player(h,f,"night_reader");var at=f.origin.offset(0,0,-5);f.chunks.hold(f.in,new AABB(at).inflate(8));BlockPos[] b={null};LabyrinthData.Door[] from={null};h.onEachTick(()->transition(p));
        h.startSequence().thenWaitUntil(()->h.assertTrue(f.chunks.ready(),"source loaded")).thenExecute(()->{from[0]=source(f);stand(p,f.in,at,.5,0,2);HouseReadSites.prepare(p,HouseReadSites.Room.BATHROOM);})
          .thenWaitUntil(()->h.assertTrue(ready(p,HouseReadSites.Room.BATHROOM),"bathroom ready"))
          .thenExecute(()->{b[0]=HouseReadSites.base(p.server,p.getUUID(),HouseReadSites.Room.BATHROOM);seed(p,HouseReadSites.Room.BATHROOM,from[0]);stand(p,f.in,b[0],.5,0,-.5);p.lookAt(EntityAnchorArgument.Anchor.EYES,b[0].offset(HouseReadRemainingRooms.POSTCARD_AT).getCenter());click(p,b[0].offset(HouseReadRemainingRooms.SWITCH_AT));h.assertTrue(visit(p,HouseReadSites.Room.BATHROOM).getInt("Touches")==0&&!HouseReadMoments.canProceed(p,HouseReadSites.Room.BATHROOM)&&!f.in.getBlockState(b[0].offset(HouseReadMoments.exit(HouseReadSites.Room.BATHROOM))).getValue(DoorBlock.OPEN),"0.4.166: the switch alone no longer opens the bedroom; the House waits for the routine");})
          .thenIdle(8).thenExecute(()->{h.assertTrue(HouseRead.seen(f.data(),p.getUUID()).getCompound("bathroom").getBoolean("Untouched")&&HouseRead.raw(f.data(),p.getUUID(),HouseRead.Trait.HAIR).strength()==HouseRead.Strength.UNKNOWN,"the light turned off without touching anything is kept, and reads no routine yet");h.assertTrue(!visit(p,HouseReadSites.Room.BATHROOM).getBoolean("Written"),"the watched lake postcard remains unchanged");p.setYRot(0);p.setXRot(0);})
          .thenWaitUntil(()->h.assertTrue(visit(p,HouseReadSites.Room.BATHROOM).getBoolean("Written"),"the original postcard gains its writing only unseen"))
          .thenExecute(()->{stand(p,f.in,b[0],.5,0,-6.5);click(p,b[0].offset(HouseReadRemainingRooms.POSTCARD_AT));h.assertTrue(p.containerMenu instanceof LecternMenu&&!p.containerMenu.clickMenuButton(p,3),"the original postcard has actual read-only pages");p.closeContainer();for(var room:HouseReadSites.Room.values()){var words=String.join(" ",HouseReadTexts.book(room).get(DataComponents.WRITTEN_BOOK_CONTENT).pages().stream().map(page->page.raw().getString()).toList());h.assertTrue(words.equals(HouseReadTexts.text(room).replace("\n\n"," ")),"all five owner's passages remain verbatim after native pagination");h.assertTrue(WitnessAccount.Story.of(room.place().id())==null,"a quiet first room is never an extra Witness source");}
              stand(p,f.in,b[0],.5,0,1);click(p,b[0].offset(HouseReadRooms.COAT_ENTRY));h.assertTrue(HouseReadSites.inside(p)==HouseReadSites.Room.BATHROOM&&!LabyrinthDoors.isBusy(p),"the door back is locked in the dark as well");
              // In the dark the routine is still the routine: the first item used at the glass is read, and it opens the bedroom.
              stand(p,f.in,b[0],.5,0,-7.5);var a=b[0].offset(HouseReadRemainingRooms.ROUTINE_PLACES.get(0));int ga=HouseReadPropBlock.routine(f.in.getBlockState(a).getValue(HouseReadPropBlock.PART));
              p.gameMode.useItemOn(p,p.serverLevel(),p.getMainHandItem(),InteractionHand.MAIN_HAND,new BlockHitResult(new Vec3(a.getX()+3/16.0,a.getY()+.15,a.getZ()+.5),Direction.UP,a,false));click(p,b[0].offset(HouseReadRemainingRooms.BATH_MIRROR));
              h.assertTrue(HouseReadMoments.canProceed(p,HouseReadSites.Room.BATHROOM)&&HouseRead.raw(f.data(),p.getUUID(),HouseRead.Trait.HAIR).value().equals(HouseReadMoments.HAIR[HouseReadMoments.set(HouseReadMoments.PAIRS[ga][0])])&&HouseReadLook.of(p).hair()==HouseReadMoments.PAIRS[ga][0],"a routine used at the glass with the light off is read, the room has its answer, and the House keeps the style for its version of the reader");
              stand(p,f.in,b[0],.5,0,1);click(p,b[0].offset(HouseReadRooms.COAT_ENTRY));})
          .thenWaitUntil(()->h.assertTrue(HouseReadSites.inside(p)==null&&!LabyrinthDoors.isBusy(p),"then the door back opens, after the closing line"))
          .thenExecute(()->h.assertTrue(p.getHealth()==20&&f.data().returnCount(p.getUUID())==0,"no wrong answer, health charge or story credit")).thenSucceed();
    }

    @GameTest(template="empty",batch="read_shelter",timeoutTicks=7000)
    public static void theTwoOriginalStrangersComeOnlyWhenLookedAtAndADanceEndsTheSong(GameTestHelper h){
        var f=fixture(h);var p=player(h,f,"shelter_reader");var peer=player(h,f,"shelter_peer");var at=f.origin.offset(0,0,-5);f.chunks.hold(f.in,new AABB(at).inflate(8));BlockPos[] b={null};LabyrinthData.Door[] from={null};UUID[] cast={null,null};double[] start={0,0};UUID[] look={null};
        h.onEachTick(()->{transition(p);if(look[0]!=null&&f.in.getEntity(look[0]) instanceof LiteraryActor a)p.lookAt(EntityAnchorArgument.Anchor.EYES,a.getEyePosition());});
        h.startSequence().thenWaitUntil(()->h.assertTrue(f.chunks.ready(),"source loaded")).thenExecute(()->{from[0]=source(f);stand(p,f.in,at,.5,0,2);stand(peer,f.in,at,2.5,0,2);HouseReadSites.prepare(p,HouseReadSites.Room.SHELTER);})
          .thenWaitUntil(()->h.assertTrue(ready(p,HouseReadSites.Room.SHELTER),"the complete dry pavilion and lake set finish"))
          .thenExecute(()->{b[0]=HouseReadSites.base(p.server,p.getUUID(),HouseReadSites.Room.SHELTER);f.chunks.hold(f.in,HouseReadRooms.bounds(b[0],HouseReadSites.Room.SHELTER));HouseReadAudit.check(h,f.in,b[0],HouseReadSites.Room.SHELTER);seed(p,HouseReadSites.Room.SHELTER,from[0]);stand(p,f.in,b[0],.5,0,-3);h.assertTrue(!HouseReadMoments.canProceed(p,HouseReadSites.Room.SHELTER),"0.4.166: the shelter's doors are locked until the House has its answer");
              var lamp=f.in.getBlockState(b[0].offset(HouseReadRemainingRooms.EXIT_LAMP));h.assertTrue(lamp.getValue(HouseReadPropBlock.PART)==HouseReadPropBlock.Part.PORCH_LIGHT&&lamp.getValue(HouseReadPropBlock.TURNED),"0.4.172: the lamp over the way on is dark");})
          .thenWaitUntil(()->h.assertTrue(visit(p,HouseReadSites.Room.SHELTER).hasUUID("Man")&&visit(p,HouseReadSites.Room.SHELTER).hasUUID("Woman")&&f.in.getEntity(visit(p,HouseReadSites.Room.SHELTER).getUUID("Man")) instanceof LiteraryActor&&f.in.getEntity(visit(p,HouseReadSites.Room.SHELTER).getUUID("Woman")) instanceof LiteraryActor,"both owner-bound originals exist"))
          .thenExecute(()->{
              var t=visit(p,HouseReadSites.Room.SHELTER);cast[0]=t.getUUID("Man");cast[1]=t.getUUID("Woman");for(var id:cast){var a=(LiteraryActor)f.in.getEntity(id);f.extras.add(a);h.assertTrue(a.owner().filter(p.getUUID()::equals).isPresent()&&!a.broadcastToPlayer(peer),"a peer cannot track or pick the reader's private stranger");}
              var man=f.in.getEntity(cast[0]);var woman=f.in.getEntity(cast[1]);double mid=b[0].getX()+.5;h.assertTrue(Math.abs((mid-man.getX())-(woman.getX()-mid))<.01&&man.getZ()==woman.getZ()&&mid-man.getX()>9&&woman.getX()-mid>9,"the two strangers are mirror images on the west and east rails");stand(p,f.in,b[0],-6.5,0,-8.5);
          }).thenIdle(70).thenExecute(()->{
              var boy=(LiteraryActor)f.in.getEntity(cast[0]);h.assertTrue(boy.phase()==1&&boy.gesture()==HouseReadShelter.HAND,"three quiet seconds beside the boy produce the small half-smile, and he holds out a hand");
              {var t=visit(p,HouseReadSites.Room.SHELTER);h.assertTrue(t.getBoolean("LookedUp")&&t.getBoolean("LookedAway")&&(t.getString("LooksUp").equals("Man")||t.getString("LooksUp").equals("Woman")),"0.4.765: one of the two looked up at the reader coming in, then away: "+t.getString("LooksUp"));
               h.assertTrue(t.contains("ManRoomAt")&&Math.abs(boy.getZ()-(b[0].getZ()+HouseReadRemainingRooms.FIGURE_Z))>.5,"0.4.765: the boy made room on his rail as the reader came near: "+(boy.getZ()-b[0].getZ()));}
              f.reload();for(var id:cast)h.assertTrue(f.in.getEntity(id)!=null,"the same original survives saved-data reload");for(int i=0;i<2;i++)start[i]=f.in.getEntity(cast[i]).getX();stand(p,f.in,b[0],.5,0,-9.5);look[0]=cast[1];
          }).thenWaitUntil(()->{var girl=(LiteraryActor)f.in.getEntity(cast[1]);h.assertTrue(girl.gesture()==HouseReadShelter.HAND&&girl.distanceTo(p)<=2.7,"0.4.172: looked at, the girl comes across the floor and holds out a hand: "+girl.distanceTo(p));})
          .thenExecute(()->{
              var boy=(LiteraryActor)f.in.getEntity(cast[0]);var girl=(LiteraryActor)f.in.getEntity(cast[1]);h.assertTrue(girl.getX()<start[1]-5&&girl.distanceTo(p)>=1.9&&Math.abs(boy.getX()-start[0])<.01&&boy.gesture()==HouseReadShelter.LEAN,"only the one looked at comes; the boy, not looked at, stays leaning on his rail");
              h.assertTrue(visit(p,HouseReadSites.Room.SHELTER).contains("WomanShyAt"),"0.4.765: looked at the first time, she looked out at the rain before she came");
              h.assertTrue(packets(p).stream().anyMatch(x->x instanceof net.minecraft.network.protocol.game.ClientboundSoundPacket sound&&HouseReadRegistry.MUSIC.stream().anyMatch(cue->cue.get()==sound.getSound().value())),"the real reader receives the native instrumental");h.assertTrue(packets(peer).stream().noneMatch(x->x instanceof net.minecraft.network.protocol.game.ClientboundSoundPacket sound&&HouseReadRegistry.MUSIC.stream().anyMatch(cue->cue.get()==sound.getSound().value())),"the other reader hears no private song");
              h.assertTrue(!HouseReadMoments.canProceed(p,HouseReadSites.Room.SHELTER),"a held-out hand is not yet an answer");
              look[0]=null;p.interactOn(girl,InteractionHand.MAIN_HAND);var t=visit(p,HouseReadSites.Room.SHELTER);var seen=HouseRead.seen(f.data(),p.getUUID()).getCompound("shelter");
              h.assertTrue(t.getString("Dance").equals("woman")&&seen.getString("Stood").equals("woman")&&seen.getBoolean("Danced")&&HouseRead.raw(f.data(),p.getUUID(),HouseRead.Trait.DRAWN_TO).equals(new HouseRead.Category("WOMEN",HouseRead.Strength.SETTLED)),"taking her hand is a dance, and settles the read: "+seen);
          }).thenWaitUntil(()->{var girl=(LiteraryActor)f.in.getEntity(cast[1]);h.assertTrue(girl.gesture()==HouseReadShelter.DANCE&&girl.distanceTo(p)<1.3,"she dances an arm's length from the reader: gesture "+girl.gesture()+", "+girl.distanceTo(p));})
          .thenExecute(()->{danceWeight(h);var girl=(LiteraryActor)f.in.getEntity(cast[1]);start[0]=Math.atan2(girl.getZ()-p.getZ(),girl.getX()-p.getX());start[1]=0;})
          // 0.4.399, the owner: "continuing to pull against the weight should swirl your partner". The reader keeps leaning away,
          // held where the client's lean holds them (past arm's length, short of the hands' give), and she is swung round them.
          .thenExecuteFor(44,()->{var girl=(LiteraryActor)f.in.getEntity(cast[1]);
              // The way she has gone round the reader since the last tick, added up (she may go most of a turn).
              double was=start[0],is=Math.atan2(girl.getZ()-p.getZ(),girl.getX()-p.getX());start[1]+=Math.atan2(Math.sin(is-was),Math.cos(is-was));start[0]=is;
              var away=p.position().subtract(girl.position()).multiply(1,0,1);
              away=away.lengthSqr()<1e-4?new net.minecraft.world.phys.Vec3(1,0,0):away.normalize();var lean=girl.position().add(away.scale(1.05));
              p.teleportTo(f.in,lean.x,p.getY(),lean.z,p.getYRot(),0);p.setDeltaMovement(net.minecraft.world.phys.Vec3.ZERO);})
          .thenExecute(()->{
              var girl=(LiteraryActor)f.in.getEntity(cast[1]);double d=Math.toDegrees(Math.abs(start[1]));
              h.assertTrue(HouseReadShelter.swirling(girl)!=0&&d>25,"pulled against for two seconds, she is swirled round the reader: "+HouseReadShelter.swirling(girl)+" a tick, "+d+" degrees");
              h.assertTrue(girl.distanceTo(p)>=io.github.knaitoe.theoldesthouse.labyrinth.DanceWeight.HOLD-.05&&girl.distanceTo(p)<=io.github.knaitoe.theoldesthouse.labyrinth.DanceWeight.HOLD+io.github.knaitoe.theoldesthouse.labyrinth.DanceWeight.GIVE+.05,"and stays in the reader's hands: "+girl.distanceTo(p));
              h.assertTrue(girl.gesture()==HouseReadShelter.DANCE,"still dancing");
          })
          .thenWaitUntil(()->h.assertTrue(visit(p,HouseReadSites.Room.SHELTER).getBoolean("Settled"),"the dance ends the song"))
          .thenExecute(()->{
              h.assertTrue(HouseReadMoments.canProceed(p,HouseReadSites.Room.SHELTER)&&visit(p,HouseReadSites.Room.SHELTER).getInt("SongAge")>=900,"after the dance the room is ready, without waiting out the song");
              var exit=b[0].offset(HouseReadMoments.exit(HouseReadSites.Room.SHELTER));h.assertTrue(f.in.getBlockState(exit).getValue(DoorBlock.OPEN)&&!f.in.getBlockState(b[0].offset(HouseReadRemainingRooms.EXIT_LAMP)).getValue(HouseReadPropBlock.TURNED),"the lamp over the way on comes on and its door swings open");
              var sent=packets(p);h.assertTrue(sent.stream().anyMatch(x->x instanceof net.minecraft.network.protocol.game.ClientboundStopSoundPacket),"the jukebox's song is let go");
              h.assertTrue(sent.stream().anyMatch(x->x instanceof net.minecraft.network.protocol.game.ClientboundSystemChatPacket chat&&chat.content().getString().contains("The door under the lamp is open.")),"and the reader is told which door");
          }).thenIdle(10).thenExecute(()->{
              h.assertTrue(((LiteraryActor)f.in.getEntity(cast[1])).gesture()==HouseReadShelter.AFTER,"she lets go and steps back");
              // 0.4.199 (owner: "Make sure npc stops following player after the dance."): once she has stepped back, she stays.
              var girl=(LiteraryActor)f.in.getEntity(cast[1]);start[0]=girl.getX();start[1]=girl.getZ();stand(p,f.in,b[0],5.5,0,-5.5);
          }).thenIdle(30).thenExecute(()->{
              var girl=(LiteraryActor)f.in.getEntity(cast[1]);h.assertTrue(Math.abs(girl.getX()-start[0])<.05&&Math.abs(girl.getZ()-start[1])<.05,"after the dance she stays where she stepped back to, and does not follow the reader: moved "+Math.hypot(girl.getX()-start[0],girl.getZ()-start[1]));
              h.assertTrue(HouseReadProse.shelter(HouseRead.seen(f.data(),p.getUUID()).getCompound("shelter"),false).equals("danced with the girl under the eaves"),"the account says who the reader danced with: "+HouseReadProse.shelter(HouseRead.seen(f.data(),p.getUUID()).getCompound("shelter"),false));
              // As the last quiet room it ends on the House's warning (the other four marked entered).
              var own=HouseReadSites.state(p.server,p.getUUID());for(var room:HouseReadSites.Room.values()){var visit=own.getCompound(room.key());visit.putBoolean("Entered",true);own.put(room.key(),visit);}f.data().setStateEntry(HouseReadSites.STATE,p.getUUID().toString(),own);
              HouseReadExport.save(f.in,b[0],HouseReadSites.Room.SHELTER,"lakeside_shelter");stand(p,f.in,b[0],-2.5,0,.5);click(p,b[0].offset(HouseReadRooms.entry(HouseReadSites.Room.SHELTER)));
              var shown=HouseReadStory.last(p.getUUID());h.assertTrue(shown!=null&&shown.title()&&shown.text().equals(HouseReadStory.closing(HouseReadSites.Room.SHELTER)+HouseReadStory.PAGE+HouseReadStory.HAUNTED+HouseReadStory.PAGE+HouseReadStory.WARNING_LEAD+HouseReadStory.PAGE+HouseReadStory.WARNING),"the last quiet room ends on the warning that this house has ghosts in it: "+shown);
          }).thenWaitUntil(()->h.assertTrue(HouseReadSites.inside(p)==null&&!LabyrinthDoors.isBusy(p),"and then the House takes the reader on"))
          .thenExecute(()->{h.assertTrue(p.getHealth()==20&&f.data().returnCount(p.getUUID())==0,"neither solitude nor company punishes or rewards the reader");h.assertTrue(HouseReadSites.state(p.server,p.getUUID()).getCompound(HouseReadSites.Room.SHELTER.key()).getUUID("Man").equals(cast[0]),"leaving never restages or replaces the original cast");}).thenSucceed();
    }

    /** 0.4.842: the jukebox stands in two halves, and either of them answers. A shelter from before it had its arch is given it. */
    @GameTest(template="empty",batch="read_jukebox",timeoutTicks=4000)
    public static void theJukeboxAnswersAtItsArchAndAnOlderShelterIsGivenOne(GameTestHelper h){
        var f=fixture(h);var p=player(h,f,"jukebox_reader");var at=f.origin.offset(0,0,-5);f.chunks.hold(f.in,new AABB(at).inflate(8));BlockPos[] juke={null};LabyrinthData.Door[] from={null};
        h.onEachTick(()->transition(p));
        h.startSequence().thenWaitUntil(()->h.assertTrue(f.chunks.ready(),"source loaded")).thenExecute(()->{from[0]=source(f);stand(p,f.in,at,.5,0,2);HouseReadSites.prepare(p,HouseReadSites.Room.SHELTER);})
          .thenWaitUntil(()->h.assertTrue(ready(p,HouseReadSites.Room.SHELTER),"the shelter is built"))
          .thenExecute(()->{var b=HouseReadSites.base(p.server,p.getUUID(),HouseReadSites.Room.SHELTER);f.chunks.hold(f.in,HouseReadRooms.bounds(b,HouseReadSites.Room.SHELTER));juke[0]=b.offset(HouseReadRemainingRooms.JUKEBOX_AT);
              h.assertTrue(arched(f,juke[0]),"it is built with its arch");f.in.setBlock(juke[0].above(),Blocks.AIR.defaultBlockState(),18);
              seed(p,HouseReadSites.Room.SHELTER,from[0]);stand(p,f.in,b,.5,0,-1.2);})
          .thenWaitUntil(()->h.assertTrue(arched(f,juke[0]),"and one that stood without it has it now"))
          .thenExecute(()->{h.assertTrue(!visit(p,HouseReadSites.Room.SHELTER).getBoolean("SongStarted"),"nothing plays yet");click(p,juke[0].above());h.assertTrue(visit(p,HouseReadSites.Room.SHELTER).getBoolean("SongStarted"),"a hand on the arch starts the song like one on the buttons");})
          .thenSucceed();
    }
    private static boolean arched(LiteraryTests.Fixture f,BlockPos juke){
        var low=f.in.getBlockState(juke);var high=f.in.getBlockState(juke.above());
        return low.is(HouseReadRegistry.FITTING.get())&&low.getValue(HouseReadPropBlock.PART)==HouseReadPropBlock.Part.JUKEBOX&&high.is(HouseReadRegistry.FITTING.get())&&high.getValue(HouseReadPropBlock.PART)==HouseReadPropBlock.Part.JUKEBOX_TOP
                &&high.getValue(net.minecraft.world.level.block.HorizontalDirectionalBlock.FACING)==low.getValue(net.minecraft.world.level.block.HorizontalDirectionalBlock.FACING);
    }

    /** 0.4.842: the benches at the long tables and along the wall can be sat on. A reader looks the way the bench does, and gets up beside it, not on the table. */
    @GameTest(template="empty",batch="read_benches",timeoutTicks=4000)
    public static void theSheltersBenchesSeatAReaderAndLetThemUpBesideThem(GameTestHelper h){
        var f=fixture(h);var p=player(h,f,"bench_reader");var at=f.origin.offset(0,0,-5);f.chunks.hold(f.in,new AABB(at).inflate(8));LabyrinthData.Door[] from={null};
        h.onEachTick(()->transition(p));
        h.startSequence().thenWaitUntil(()->h.assertTrue(f.chunks.ready(),"source loaded")).thenExecute(()->{from[0]=source(f);stand(p,f.in,at,.5,0,2);HouseReadSites.prepare(p,HouseReadSites.Room.SHELTER);})
          .thenWaitUntil(()->h.assertTrue(ready(p,HouseReadSites.Room.SHELTER),"the shelter is built"))
          .thenExecute(()->{var b=HouseReadSites.base(p.server,p.getUUID(),HouseReadSites.Room.SHELTER);f.chunks.hold(f.in,HouseReadRooms.bounds(b,HouseReadSites.Room.SHELTER));seed(p,HouseReadSites.Room.SHELTER,from[0]);
              // The far bench of the left table, its near one, and the one by the wall one comes in by.
              for(double[] c:new double[][]{{-7,-18,-6.5,-18.8,0},{-7,-16,-6.5,-14.7,180},{-7,1,-6.5,-.2,180}}){var bench=b.offset((int)c[0],0,(int)c[1]);stand(p,f.in,b,c[2],0,c[3]);click(p,bench);
                  h.assertTrue(p.isPassenger()&&Math.abs(net.minecraft.util.Mth.wrapDegrees(p.getYRot()-c[4]))<1,"a reader sits on the bench at "+c[0]+","+c[1]+" and looks to "+c[4]+", now "+p.getYRot()+", sitting "+p.isPassenger());
                  p.stopRiding();h.assertTrue(!p.isPassenger()&&Math.abs(p.getY()-b.getY())<.01&&f.in.noCollision(p)&&p.distanceToSqr(bench.getBottomCenter())<4,"and gets up on the floor beside it: "+p.position().subtract(Vec3.atLowerCornerOf(b)));}
          }).thenSucceed();
    }

    /**
     * 0.4.842: a long table with a bench on either side stands between whoever sits at its far side and the floor. The stranger holds the hand out over it,
     * and whoever takes it is on their feet, on the open floor, before the dance begins; nobody sits down in the middle of one.
     */
    @GameTest(template="empty",batch="read_table_hand",timeoutTicks=5000)
    public static void aHandIsHeldOutOverTheTableAndTheDanceBeginsOnTheOpenFloor(GameTestHelper h){
        var f=fixture(h);var p=player(h,f,"table_reader");var at=f.origin.offset(0,0,-5);f.chunks.hold(f.in,new AABB(at).inflate(8));BlockPos[] b={null};LabyrinthData.Door[] from={null};UUID[] look={null};
        h.onEachTick(()->{transition(p);watch(f,p,look[0]);});
        h.startSequence().thenWaitUntil(()->h.assertTrue(f.chunks.ready(),"source loaded")).thenExecute(()->{from[0]=source(f);stand(p,f.in,at,.5,0,2);HouseReadSites.prepare(p,HouseReadSites.Room.SHELTER);})
          .thenWaitUntil(()->h.assertTrue(ready(p,HouseReadSites.Room.SHELTER),"the shelter is built"))
          .thenExecute(()->{b[0]=HouseReadSites.base(p.server,p.getUUID(),HouseReadSites.Room.SHELTER);f.chunks.hold(f.in,HouseReadRooms.bounds(b[0],HouseReadSites.Room.SHELTER));seed(p,HouseReadSites.Room.SHELTER,from[0]);stand(p,f.in,b[0],-6.5,0,-18.8);})
          .thenWaitUntil(()->h.assertTrue(stranger(f,p,"Man")!=null&&stranger(f,p,"Woman")!=null&&visit(p,HouseReadSites.Room.SHELTER).getBoolean("SongStarted"),"both are on their rails and the song plays"))
          .thenExecute(()->{click(p,b[0].offset(-7,0,-18));h.assertTrue(p.isPassenger(),"the reader sits at the far side of the table");look[0]=stranger(f,p,"Man").getUUID();})
          .thenIdle(260).thenExecute(()->{
              var man=stranger(f,p,"Man");h.assertTrue(man.gesture()==HouseReadShelter.HAND,"looked at from the bench, he comes to the table and holds out a hand: gesture "+man.gesture()+", "+man.distanceTo(p)+" away, at "+man.position().subtract(Vec3.atLowerCornerOf(b[0])));
              h.assertTrue(!f.in.getBlockState(man.blockPosition().below()).isAir()&&man.getY()-b[0].getY()<.1,"and he has not climbed on anything: "+(man.getY()-b[0].getY()));
              h.assertTrue(man.getZ()-b[0].getZ()>-15.2,"he holds it out over the table, from its near side, and has not gone round it: "+man.position().subtract(Vec3.atLowerCornerOf(b[0])));
              look[0]=null;p.interactOn(man,InteractionHand.MAIN_HAND);
              h.assertTrue(visit(p,HouseReadSites.Room.SHELTER).getString("Dance").equals("man"),"the hand can be taken from there");
              h.assertTrue(!p.isPassenger(),"whoever takes it gets up");
          }).thenIdle(40).thenExecute(()->{
              var man=stranger(f,p,"Man");var knee=new Vec3(0,.3,0);
              h.assertTrue(man.gesture()==HouseReadShelter.DANCE&&man.distanceTo(p)<1.3&&f.in.noCollision(p)&&Math.abs(p.getY()-b[0].getY())<.05,"the two dance an arm's length apart on the floor: "+man.distanceTo(p)+", the reader at "+p.position().subtract(Vec3.atLowerCornerOf(b[0])));
              h.assertTrue(f.in.clip(new net.minecraft.world.level.ClipContext(p.position().add(knee),man.position().add(knee),net.minecraft.world.level.ClipContext.Block.COLLIDER,net.minecraft.world.level.ClipContext.Fluid.NONE,p)).getType()==HitResult.Type.MISS,"with no table between them");
              // Room to swing about each other: nothing in the way for a good step on every side of the reader.
              for(int turn=0;turn<8;turn++){double a=turn*Math.PI/4;h.assertTrue(f.in.noCollision(p,p.getBoundingBox().move(Math.cos(a)*.9,0,Math.sin(a)*.9)),"open floor round them, to the side of "+turn*45+" degrees: "+p.position().subtract(Vec3.atLowerCornerOf(b[0])));}
              click(p,b[0].offset(-7,0,-16));h.assertTrue(!p.isPassenger(),"and nobody sits down in the middle of a dance");
          }).thenWaitUntil(()->h.assertTrue(visit(p,HouseReadSites.Room.SHELTER).getBoolean("Settled"),"the dance ends the song"))
          .thenExecute(()->{click(p,b[0].offset(-7,0,-16));h.assertTrue(p.isPassenger(),"after it the benches are there to sit on again");}).thenSucceed();
    }

    /**
     * 0.4.842: the ice chest and the barrel stand between the rails and the two ends of the back wall's benches, and the dock lies a step lower than the deck.
     * A stranger who is looked at comes round the one and down to the other; they had walked against the chest and out over the dock through the air.
     */
    @GameTest(template="empty",batch="read_way_round",timeoutTicks=5000)
    public static void theStrangersComeRoundWhatStandsInTheirWayAndDownToTheDock(GameTestHelper h){
        var f=fixture(h);var p=player(h,f,"corner_reader");var at=f.origin.offset(0,0,-5);f.chunks.hold(f.in,new AABB(at).inflate(8));BlockPos[] b={null};LabyrinthData.Door[] from={null};UUID[] look={null};
        double[] high={0};h.onEachTick(()->{transition(p);watch(f,p,look[0]);if(b[0]!=null)for(String key:List.of("Man","Woman")){var a=stranger(f,p,key);if(a!=null)high[0]=Math.max(high[0],a.getY()-b[0].getY());}});
        var sequence=h.startSequence().thenWaitUntil(()->h.assertTrue(f.chunks.ready(),"source loaded")).thenExecute(()->{from[0]=source(f);stand(p,f.in,at,.5,0,2);HouseReadSites.prepare(p,HouseReadSites.Room.SHELTER);})
          .thenWaitUntil(()->h.assertTrue(ready(p,HouseReadSites.Room.SHELTER),"the shelter is built"))
          .thenExecute(()->{b[0]=HouseReadSites.base(p.server,p.getUUID(),HouseReadSites.Room.SHELTER);f.chunks.hold(f.in,HouseReadRooms.bounds(b[0],HouseReadSites.Room.SHELTER));seed(p,HouseReadSites.Room.SHELTER,from[0]);stand(p,f.in,b[0],.5,0,-5.5);})
          .thenWaitUntil(()->h.assertTrue(stranger(f,p,"Man")!=null&&stranger(f,p,"Woman")!=null&&visit(p,HouseReadSites.Room.SHELTER).getBoolean("SongStarted"),"both are on their rails and the song plays"));
        for(boolean man:new boolean[]{true,false})sequence.thenExecute(()->{int x=man?-9:9;stand(p,f.in,b[0],x+.5,0,-.3);click(p,b[0].offset(x,0,1));h.assertTrue(p.isPassenger(),"the reader sits at the end of the bench by the wall, "+x);look[0]=stranger(f,p,man?"Man":"Woman").getUUID();play(f,p);})
          .thenIdle(300).thenExecute(()->{var a=stranger(f,p,man?"Man":"Woman");h.assertTrue(a.gesture()==HouseReadShelter.HAND&&a.distanceTo(p)<=2.7,(man?"he":"she")+" comes round what stands by the rail and holds out a hand: gesture "+a.gesture()+", "+a.distanceTo(p)+" away, at "+a.position().subtract(Vec3.atLowerCornerOf(b[0])));look[0]=null;});
        // Right behind the far bench of the table: round its end, and not over the table.
        sequence.thenExecute(()->{stand(p,f.in,b[0],-6.5,0,-18.7);look[0]=stranger(f,p,"Man").getUUID();play(f,p);})
          .thenIdle(420).thenExecute(()->{var a=stranger(f,p,"Man");
              h.assertTrue(high[0]<.3,"nobody climbs on a chest, a bench or a table on the way to the reader: up to "+high[0]);
              h.assertTrue(a.gesture()==HouseReadShelter.HAND&&a.distanceTo(p)<=2.7,"he comes round the table to the reader behind it: gesture "+a.gesture()+", "+a.distanceTo(p)+" away, at "+a.position().subtract(Vec3.atLowerCornerOf(b[0])));});
        sequence.thenExecute(()->{stand(p,f.in,b[0],.5,0,-12.5);look[0]=stranger(f,p,"Man").getUUID();play(f,p);})
          .thenWaitUntil(()->h.assertTrue(stranger(f,p,"Man").distanceTo(p)<=2.7,"he follows no one, but comes when he is looked at"))
          .thenExecute(()->{stand(p,f.in,b[0],.5,-1,-25.5);play(f,p);}).thenIdle(360).thenExecute(()->{
              var a=stranger(f,p,"Man");var under=a.position().subtract(Vec3.atLowerCornerOf(b[0]));
              h.assertTrue(f.in.getBlockCollisions(a,a.getBoundingBox().move(0,-.15,0)).iterator().hasNext(),"looked at from the dock, he comes with something under his feet: "+under);
              h.assertTrue(a.gesture()==HouseReadShelter.HAND&&a.distanceTo(p)<=2.7,"down the steps to the reader: gesture "+a.gesture()+", at "+under);
          }).thenSucceed();
    }
    /** The song from its start again: they only come while it plays. */
    private static void play(LiteraryTests.Fixture f,ServerPlayer p){var own=HouseReadSites.state(p.server,p.getUUID());own.getCompound("shelter").putInt("SongAge",0);f.data().setStateEntry(HouseReadSites.STATE,p.getUUID().toString(),own);}
    private static LiteraryActor stranger(LiteraryTests.Fixture f,ServerPlayer p,String key){var t=visit(p,HouseReadSites.Room.SHELTER);return t.hasUUID(key)&&f.in.getEntity(t.getUUID(key)) instanceof LiteraryActor a?a:null;}
    private static void watch(LiteraryTests.Fixture f,ServerPlayer p,UUID who){if(who!=null&&f.in.getEntity(who) instanceof LiteraryActor a)p.lookAt(EntityAnchorArgument.Anchor.EYES,a.getEyePosition());}

    @GameTest(template="empty",batch="read_shelter_ends",timeoutTicks=4000)
    public static void theDockLanternAndBothStrangersAlsoEndTheSongDecisively(GameTestHelper h){
        var f=fixture(h);var lone=player(h,f,"lantern_reader");var pair=player(h,f,"both_reader");var at=f.origin.offset(0,0,-5);f.chunks.hold(f.in,new AABB(at).inflate(8));BlockPos[] b={null,null};LabyrinthData.Door[] from={null};UUID[] look={null};
        h.onEachTick(()->{transition(lone);transition(pair);if(look[0]!=null&&f.in.getEntity(look[0]) instanceof LiteraryActor a)pair.lookAt(EntityAnchorArgument.Anchor.EYES,a.getEyePosition());});
        h.startSequence().thenWaitUntil(()->h.assertTrue(f.chunks.ready(),"source loaded")).thenExecute(()->{from[0]=source(f);stand(lone,f.in,at,.5,0,2);stand(pair,f.in,at,2.5,0,2);HouseReadSites.prepare(lone,HouseReadSites.Room.SHELTER);HouseReadSites.prepare(pair,HouseReadSites.Room.SHELTER);})
          .thenWaitUntil(()->h.assertTrue(ready(lone,HouseReadSites.Room.SHELTER),"the first private shelter is built"))
          .thenExecute(()->{b[0]=HouseReadSites.base(lone.server,lone.getUUID(),HouseReadSites.Room.SHELTER);f.chunks.hold(f.in,HouseReadRooms.bounds(b[0],HouseReadSites.Room.SHELTER));seed(lone,HouseReadSites.Room.SHELTER,from[0]);stand(lone,f.in,b[0],.5,-1,-24.5);})
          .thenWaitUntil(()->h.assertTrue(ready(pair,HouseReadSites.Room.SHELTER),"the second private shelter is built"))
          .thenExecute(()->{b[1]=HouseReadSites.base(pair.server,pair.getUUID(),HouseReadSites.Room.SHELTER);f.chunks.hold(f.in,HouseReadRooms.bounds(b[1],HouseReadSites.Room.SHELTER));seed(pair,HouseReadSites.Room.SHELTER,from[0]);stand(pair,f.in,b[1],.5,0,-9.5);})
          .thenWaitUntil(()->h.assertTrue(visit(lone,HouseReadSites.Room.SHELTER).getBoolean("SongStarted")&&visit(pair,HouseReadSites.Room.SHELTER).hasUUID("Man")&&visit(pair,HouseReadSites.Room.SHELTER).hasUUID("Woman")&&f.in.getEntity(visit(pair,HouseReadSites.Room.SHELTER).getUUID("Man"))!=null,"the song plays in both"))
          .thenExecute(()->{
              click(lone,b[0].offset(HouseReadRemainingRooms.DOCK_LANTERN));var seen=HouseRead.seen(f.data(),lone.getUUID()).getCompound("shelter");
              h.assertTrue(visit(lone,HouseReadSites.Room.SHELTER).getBoolean("Settled")&&HouseReadMoments.canProceed(lone,HouseReadSites.Room.SHELTER)&&seen.getString("Stood").equals("lantern")&&HouseRead.raw(f.data(),lone.getUUID(),HouseRead.Trait.DRAWN_TO).equals(new HouseRead.Category("NO_ONE",HouseRead.Strength.SETTLED)),"using the dock lantern is staying out with neither of them, and ends the song: "+seen);
              h.assertTrue(f.in.getBlockState(b[0].offset(HouseReadMoments.exit(HouseReadSites.Room.SHELTER))).getValue(DoorBlock.OPEN),"and opens the way on");
              look[0]=visit(pair,HouseReadSites.Room.SHELTER).getUUID("Man");
          }).thenWaitUntil(()->h.assertTrue(((LiteraryActor)f.in.getEntity(visit(pair,HouseReadSites.Room.SHELTER).getUUID("Man"))).gesture()==HouseReadShelter.HAND,"the man comes over while looked at"))
          .thenExecute(()->look[0]=visit(pair,HouseReadSites.Room.SHELTER).getUUID("Woman"))
          .thenWaitUntil(()->h.assertTrue(((LiteraryActor)f.in.getEntity(visit(pair,HouseReadSites.Room.SHELTER).getUUID("Woman"))).gesture()==HouseReadShelter.HAND,"then the woman"))
          .thenWaitUntil(()->h.assertTrue(visit(pair,HouseReadSites.Room.SHELTER).getString("Dance").equals("both"),"standing between two held-out hands is a dance with both"))
          .thenExecute(()->{var seen=HouseRead.seen(f.data(),pair.getUUID()).getCompound("shelter");h.assertTrue(seen.getString("Stood").equals("middle")&&HouseRead.raw(f.data(),pair.getUUID(),HouseRead.Trait.DRAWN_TO).equals(new HouseRead.Category("BOTH",HouseRead.Strength.SETTLED)),"and reads as both: "+seen);look[0]=null;})
          .thenWaitUntil(()->h.assertTrue(visit(pair,HouseReadSites.Room.SHELTER).getBoolean("Settled")&&HouseReadMoments.canProceed(pair,HouseReadSites.Room.SHELTER),"the dance ends the song there too"))
          .thenExecute(()->h.assertTrue(HouseReadProse.shelter(HouseRead.seen(f.data(),pair.getUUID()).getCompound("shelter"),false).equals("danced with the two strangers under the eaves"),"the account: "+HouseReadProse.shelter(HouseRead.seen(f.data(),pair.getUUID()).getCompound("shelter"),false)))
          .thenSucceed();
    }

    /**
     * 0.4.397 (owner: "the dancer in the personhood vignette needs weight, so the player swings when they move while dancing"):
     * pushed round, the reader swings about the partner with the view turning with them, and carries on when let go; pulled away
     * or pressed in, the partner's hands give a little and draw them back to arm's length (DanceWeight, run by DanceClient).
     */
    static void danceWeight(GameTestHelper h){
        double[] at={io.github.knaitoe.theoldesthouse.labyrinth.DanceWeight.HOLD,0};double[] turn={0};double[] swung={0},looked={0};
        java.util.function.BiFunction<Double,Double,io.github.knaitoe.theoldesthouse.labyrinth.DanceWeight.Step> step=(wx,wz)->{
            var s=io.github.knaitoe.theoldesthouse.labyrinth.DanceWeight.step(at[0],at[1],0,0,wx,wz,turn[0]);turn[0]=s.turn();
            double before=Math.atan2(at[1],at[0]);at[0]+=s.vx();at[1]+=s.vz();double d=Math.atan2(at[1],at[0])-before;
            swung[0]+=Math.atan2(Math.sin(d),Math.cos(d));looked[0]+=s.yaw();return s;};
        double hold=io.github.knaitoe.theoldesthouse.labyrinth.DanceWeight.HOLD,give=io.github.knaitoe.theoldesthouse.labyrinth.DanceWeight.GIVE,closest=io.github.knaitoe.theoldesthouse.labyrinth.DanceWeight.CLOSEST;
        for(int i=0;i<30;i++){double r=Math.hypot(at[0],at[1]);step.apply(-at[1]/r,at[0]/r);r=Math.hypot(at[0],at[1]);
            h.assertTrue(r>closest-.01&&r<hold+give+.01,"pushed round, the reader stays in the partner's hands: "+r);}
        double degrees=Math.toDegrees(swung[0]);
        h.assertTrue(degrees>90,"a second and a half of pushing round swings the reader a quarter turn or more about the partner: "+degrees);
        h.assertTrue(Math.abs(looked[0]-degrees)<Math.max(8,degrees*.06),"the view turns with the swing, keeping the partner in front: "+looked[0]+" against "+degrees);
        var carried=step.apply(0d,0d);h.assertTrue(Math.hypot(carried.vx(),carried.vz())>.08,"let go, the swing carries on: "+carried);
        for(int i=0;i<60;i++)step.apply(0d,0d);
        h.assertTrue(Math.abs(turn[0])<.002,"and dies away, as a weight does: "+turn[0]);
        for(int i=0;i<40;i++){double r=Math.hypot(at[0],at[1]);step.apply(at[0]/r,at[1]/r);}
        double leaned=Math.hypot(at[0],at[1]);h.assertTrue(leaned>hold+.05&&leaned<=hold+give+.01,"leaning away, the hands give a little and hold: "+leaned);
        for(int i=0;i<30;i++)step.apply(0d,0d);
        h.assertTrue(Math.abs(Math.hypot(at[0],at[1])-hold)<.05,"let go, they draw the reader back to arm's length: "+Math.hypot(at[0],at[1]));
        for(int i=0;i<40;i++){double r=Math.hypot(at[0],at[1]);step.apply(-at[0]/r,-at[1]/r);}
        double pressed=Math.hypot(at[0],at[1]);h.assertTrue(pressed>=closest-.01&&pressed<hold,"pressing in comes closer, never into the partner: "+pressed);
        // 0.4.399: the swirl. A short pull is only a lean; a long one swings the partner round, and let go it carries on, then dies away.
        int wait=io.github.knaitoe.theoldesthouse.labyrinth.DanceWeight.PULL_TICKS;
        h.assertTrue(io.github.knaitoe.theoldesthouse.labyrinth.DanceWeight.swirl(0,true,wait-1,1)==0,"a short pull is only a lean");
        double spin=0;for(int i=0;i<wait+40;i++)spin=io.github.knaitoe.theoldesthouse.labyrinth.DanceWeight.swirl(spin,true,i,-1);
        h.assertTrue(spin<-.15&&spin>=-io.github.knaitoe.theoldesthouse.labyrinth.DanceWeight.SWIRL_MOST,"held, the swirl builds the way the reader was swinging, to its fastest: "+spin);
        double kept=io.github.knaitoe.theoldesthouse.labyrinth.DanceWeight.swirl(spin,false,0,1);h.assertTrue(kept<0&&kept>spin,"let go, it carries on the same way: "+kept);
        for(int i=0;i<90;i++)spin=io.github.knaitoe.theoldesthouse.labyrinth.DanceWeight.swirl(spin,false,0,1);h.assertTrue(spin==0,"and dies away: "+spin);
    }

    @AfterBatch(batch="read_gone") public static void goneDone(ServerLevel ignored){close();}
    @AfterBatch(batch="read_gone_again") public static void goneAgainDone(ServerLevel ignored){close();}
    /** The House on its lot again as it was, and nobody's end written down, for the next round of a case that has taken it away. */
    private static void standing(LiteraryTests.Fixture f){
        var house=new HouseSavedData();house.markSpawned(f.origin);house.markInteriorInitialized();f.in.getServer().overworld().getDataStorage().set("the_oldest_house",house);
        f.data().setState(FinaleProgress.STATE,new CompoundTag());
    }
    /** One look of the House's at its quiet rooms: nothing, or what it threw, which in play stops the server. */
    private static String look(net.minecraft.server.MinecraftServer s){
        try{HouseReadSites.tick(new net.neoforged.neoforge.event.tick.ServerTickEvent.Post(()->true,s));return "";}
        catch(RuntimeException wrong){var from=wrong.getStackTrace();return wrong.getClass().getSimpleName()+(from.length==0?"":" in "+from[0].getFileName()+":"+from[0].getLineNumber());}
    }
    private static int lent(ServerPlayer p){int n=0;for(int i=0;i<p.getInventory().getContainerSize();i++)if(HouseReadSites.loan(p.getInventory().getItem(i),p.getUUID()))n++;return n;}
    /** Takes up what a room lends, by hand. */
    private static void takeUp(LiteraryTests.Fixture f,ServerPlayer p,HouseReadSites.Room room,BlockPos b){
        switch(room){
            case KITCHEN->pick(p,f.in,b,tin(f.in,b,HouseReadKitchen.TIN_LEFT_AT)[0]);
            case WAITING->{click(p,b.offset(HouseReadRemainingRooms.PHONE_AT));stand(p,f.in,b,-3.5,0,-3);click(p,b.offset(HouseReadRemainingRooms.GLASSES_AT));}
            case BATHROOM->click(p,b.offset(HouseReadRemainingRooms.ROUTINE_PLACES.get(0)));
            case COATROOM->click(p,b.offset(HouseReadWardrobe.coatHooks().get(0)));
            case PORCH->click(p,b.offset(HouseReadPorch.BALL_AT));
            default->{}
        }
    }
    /** What a room lends and has not got back in its place. */
    private static String missing(LiteraryTests.Fixture f,HouseReadSites.Room room,BlockPos b){
        var l=room==HouseReadSites.Room.PORCH?f.out:f.in;var out=new ArrayList<String>();
        java.util.function.BiConsumer<BlockPos,java.util.function.Predicate<net.minecraft.world.level.block.state.BlockState>> there=(rel,is)->{var s=l.getBlockState(b.offset(rel));if(!s.is(HouseReadRegistry.FITTING.get())||!is.test(s))out.add(rel.toShortString()+": "+s);};
        switch(room){
            case KITCHEN->{for(var half:List.of(HouseReadKitchen.TIN_LEFT_AT,HouseReadKitchen.TIN_RIGHT_AT))if(!(l.getBlockEntity(b.offset(half)) instanceof HouseReadPropBlock.Fitting t)||t.read().getInt("Taken")>=0&&t.read().contains("Taken"))out.add("a crayon at "+half.toShortString());}
            case WAITING->{for(var rel:List.of(HouseReadRemainingRooms.GLASSES_AT,HouseReadRemainingRooms.PHONE_AT))there.accept(rel,s->!s.getValue(HouseReadPropBlock.TURNED));}
            case BATHROOM->there.accept(HouseReadRemainingRooms.ROUTINE_PLACES.get(0),s->s.getValue(HouseReadPropBlock.LIFTED)==0);
            case COATROOM->there.accept(HouseReadWardrobe.coatHooks().get(0),s->!s.getValue(HouseReadPropBlock.TURNED));
            case PORCH->there.accept(HouseReadPorch.BALL_AT,s->s.getValue(HouseReadPropBlock.PART)==HouseReadPropBlock.Part.BALL);
            default->{}
        }
        return String.join(", ",out);
    }
    /**
     * 0.4.853: the House goes while somebody is in a quiet room, or has left the game in it: another reader's escape brings it down for everybody, or an operator resets it. The room gave back what it
     * had lent by asking where the House stands, and had no answer: in four of the seven rooms that stopped the server, for everybody, again each time that reader came back. They are let go now: what
     * was lent is where it was, what is theirs is in their hand, and a room the House has not had its answer in is still to come, should it ever stand again. A finished one is not asked twice.
     */
    @GameTest(template="empty",batch="read_gone",timeoutTicks=24000)
    public static void everyQuietRoomLetsItsReaderGoWhenTheHouseGoes(GameTestHelper h){
        var f=fixture(h);var friend=player(h,f,"gone_friend");var p=new ServerPlayer[]{player(h,f,"gone_reader")};var server=friend.server;var id=p[0].getUUID();var out=server.overworld();var wrong=new ArrayList<String>();
        var step=f.origin.offset(HouseLayout.FRONT_DOOR.x(),HouseLayout.FRONT_DOOR.y()-1,HouseLayout.FRONT_DOOR.z()-2);f.chunks.hold(out,new AABB(step).inflate(8));
        // The House copies its own yard over the lot while somebody is near: the ground before its door is laid again each time.
        Runnable ground=()->{for(var at:BlockPos.betweenClosed(step.offset(-3,0,-3),step.offset(3,0,0)))out.setBlock(at,Blocks.STONE.defaultBlockState(),3);};
        var seq=h.startSequence().thenWaitUntil(()->h.assertTrue(f.chunks.ready(),"the lot is here"));
        for(boolean escape:new boolean[]{true,false})for(boolean away:new boolean[]{false,true})for(var room:HouseReadSites.Room.values())for(boolean finished:room==HouseReadSites.Room.KITCHEN?new boolean[]{false,true}:new boolean[]{false}){
            String what=room+(finished?", finished":"")+", "+(away?"who has left the game in it":"who is in it")+", "+(escape?"another's escape":"an operator's reset");
            seq.thenWaitUntil(()->h.assertTrue(ready(p[0],room),"built: "+what)).thenExecute(()->{
                boolean porch=room==HouseReadSites.Room.PORCH;var l=porch?f.out:f.in;var b=HouseReadSites.base(server,id,room);
                seed(p[0],room,new LabyrinthData.Door("native/gone/source",f.in.dimension(),f.origin,Direction.SOUTH,LabyrinthData.DEALT,false));stand(p[0],l,b,porch?-3.5:room==HouseReadSites.Room.WAITING?4.5:.5,0,porch?5.6:room==HouseReadSites.Room.BATHROOM?-7.5:-2);
                if(finished){var own=HouseReadSites.state(server,id);var visit=own.getCompound(room.key());visit.putBoolean("Hung",true);own.put(room.key(),visit);f.data().setStateEntry(HouseReadSites.STATE,id.toString(),own);}
                p[0].getInventory().clearContent();p[0].getInventory().selected=0;p[0].getInventory().setItem(0,new ItemStack(Items.APPLE,3));p[0].setItemSlot(EquipmentSlot.HEAD,new ItemStack(Items.IRON_HELMET));p[0].setItemSlot(EquipmentSlot.CHEST,new ItemStack(Items.IRON_CHESTPLATE));
                takeUp(f,p[0],room,b);boolean lends=room!=HouseReadSites.Room.SHELTER&&room!=HouseReadSites.Room.FURTHER_DOWN;
                if(HouseReadSites.inside(p[0])!=room||lends&&!finished&&(lent(p[0])==0||missing(f,room,b).isEmpty()))wrong.add(what+": the case itself took nothing up, in "+HouseReadSites.inside(p[0])+", "+lent(p[0]));
                boolean done=HouseReadStory.ready(p[0],room);
                if(away){f.players.remove(p[0]);NativeTestPlayers.remove(p[0]);}
                if(escape){ground.run();FinaleController.finish(friend,true);if(!HouseSavedData.get(server).isCollapsed())wrong.add(what+": the House did not come down");}else HouseResetTests.reset(server);
                if(away){p[0]=NativeTestPlayers.survival(h,"gone_reader",id);f.players.add(p[0]);p[0].setNoGravity(true);}
                String thrown=look(server);if(!thrown.isEmpty())wrong.add(what+": the server stops: "+thrown);
                var own=HouseReadSites.state(server,id);if(!own.getString("Active").isEmpty())wrong.add(what+": they still count as in "+own.getString("Active"));
                var in=p[0].getInventory();if(lent(p[0])>0||in.getItem(0).getCount()!=3||!in.getItem(0).is(Items.APPLE)||!p[0].getItemBySlot(EquipmentSlot.HEAD).is(Items.IRON_HELMET)||!p[0].getItemBySlot(EquipmentSlot.CHEST).is(Items.IRON_CHESTPLATE))
                    wrong.add(what+": they have "+lent(p[0])+" lent, "+in.getItem(0)+", "+p[0].getItemBySlot(EquipmentSlot.HEAD)+" and "+p[0].getItemBySlot(EquipmentSlot.CHEST));
                if(!missing(f,room,b).isEmpty())wrong.add(what+": not back in the room: "+missing(f,room,b));
                if(own.getCompound(room.key()).getBoolean("Entered")!=done)wrong.add(what+": it is "+(done?"asked again though they had finished it":"never asked again though the House has no answer"));
                // For the next round: the House stands, and nobody is in any room.
                standing(f);own=HouseReadSites.state(server,id);own.remove("Active");own.remove(room.key());f.data().setStateEntry(HouseReadSites.STATE,id.toString(),own);p[0].teleportTo(out,step.getX()+.5,step.getY()+1,step.getZ()+.5,0,0);p[0].hasChangedDimension();
            });
        }
        seq.thenExecute(()->h.assertTrue(wrong.isEmpty(),wrong.size()+" wrong: "+String.join(" | ",wrong))).thenSucceed();
    }
    /** Who and what stands in a reader's room besides them: its people, the dog, and nothing that lies there. */
    private static String cast(ServerLevel l,BlockPos b,HouseReadSites.Room room){
        var count=new TreeMap<String,Integer>();for(var e:l.getEntitiesOfClass(net.minecraft.world.entity.Entity.class,HouseReadRooms.bounds(b,room),e->!(e instanceof net.minecraft.world.entity.player.Player)))count.merge(net.minecraft.core.registries.BuiltInRegistries.ENTITY_TYPE.getKey(e.getType()).getPath(),1,Integer::sum);
        return count.toString();
    }
    /** 0.4.853: a room that is still to come once the House stands again is laid anew, and whoever stood in it the first time is not there twice. */
    @GameTest(template="empty",batch="read_gone_again",timeoutTicks=24000)
    public static void aRoomTheHouseWasTakenFromUnderIsLaidAnewForItsReader(GameTestHelper h){
        var f=fixture(h);var p=player(h,f,"again_reader");var server=p.server;var id=p.getUUID();var wrong=new ArrayList<String>();var seq=h.startSequence();
        for(var room:List.of(HouseReadSites.Room.WAITING,HouseReadSites.Room.SHELTER,HouseReadSites.Room.PORCH,HouseReadSites.Room.FURTHER_DOWN)){
            boolean porch=room==HouseReadSites.Room.PORCH;var l=porch?f.out:f.in;var first=new String[1];var from=new LabyrinthData.Door("native/gone/source",f.in.dimension(),f.origin,Direction.SOUTH,LabyrinthData.DEALT,false);
            Runnable in=()->{seed(p,room,from);stand(p,l,HouseReadSites.base(server,id,room),.5,0,porch?10.5:.5);};
            seq.thenWaitUntil(()->h.assertTrue(ready(p,room),"built: "+room)).thenExecute(in).thenIdle(160).thenExecute(()->{
                var b=HouseReadSites.base(server,id,room);first[0]=cast(l,b,room);HouseResetTests.reset(server);String thrown=look(server);if(!thrown.isEmpty())wrong.add(room+": "+thrown);standing(f);
                var own=HouseReadSites.state(server,id);own.remove("Active");f.data().setStateEntry(HouseReadSites.STATE,id.toString(),own);stand(p,f.in,f.origin,.5,0,-3);
            }).thenWaitUntil(()->h.assertTrue(ready(p,room),"built again: "+room)).thenExecute(()->{if(visit(p,room).getInt("Age")>0)wrong.add(room+": it goes on where it was left, at "+visit(p,room).getInt("Age"));in.run();}).thenIdle(160).thenExecute(()->{
                var b=HouseReadSites.base(server,id,room);var second=cast(l,b,room);if(!second.equals(first[0]))wrong.add(room+": the first time "+first[0]+", the second "+second);
                var own=HouseReadSites.state(server,id);own.remove("Active");f.data().setStateEntry(HouseReadSites.STATE,id.toString(),own);stand(p,f.in,f.origin,.5,0,-3);
            });
        }
        seq.thenExecute(()->h.assertTrue(wrong.isEmpty(),wrong.size()+" wrong: "+String.join(" | ",wrong))).thenSucceed();
    }
}
