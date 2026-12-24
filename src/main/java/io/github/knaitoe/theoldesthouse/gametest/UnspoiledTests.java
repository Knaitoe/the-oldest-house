package io.github.knaitoe.theoldesthouse.gametest;

import io.github.knaitoe.theoldesthouse.TheOldestHouse;
import io.github.knaitoe.theoldesthouse.house.HouseBetweenRoom;
import io.github.knaitoe.theoldesthouse.house.HouseSavedData;
import io.github.knaitoe.theoldesthouse.labyrinth.*;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import net.minecraft.commands.arguments.EntityAnchorArgument;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.registries.Registries;
import net.minecraft.gametest.framework.AfterBatch;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.NbtUtils;
import net.minecraft.nbt.Tag;
import net.minecraft.network.protocol.game.ClientboundContainerSetContentPacket;
import net.minecraft.network.protocol.game.ClientboundSetHealthPacket;
import net.minecraft.network.protocol.game.ClientboundSystemChatPacket;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.projectile.Arrow;
import net.minecraft.world.entity.projectile.ThrownTrident;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.*;
import net.minecraft.world.level.block.entity.DecoratedPotBlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.DoubleBlockHalf;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;

/**
 * 0.4.830: what a reader's hand cannot wash away, use up or tread down on the House's own ground; what is still theirs to use; and that a
 * lit portal near their bed is copied cold.
 */
@GameTestHolder(TheOldestHouse.MOD_ID+"_literary") @PrefixGameTestTemplate(false)
public final class UnspoiledTests {
    private UnspoiledTests(){}
    /** An ordinary room with a story's last account lying on its sideboard. */
    private static final LabyrinthPlace ROOM=LabyrinthPlace.LAYERED_MAN;
    private static final int QUIET=Block.UPDATE_CLIENTS|Block.UPDATE_KNOWN_SHAPE;
    private static LiteraryTests.Fixture active;
    private static HomeRooms homes;
    private static LiteraryTests.Fixture fixture(GameTestHelper h){close();return active=new LiteraryTests.Fixture(h);}
    private static void close(){
        if(active==null)return;
        if(homes!=null){active.in.getServer().overworld().getDataStorage().set("the_oldest_house_home_rooms",homes);homes=null;}
        active.close();active=null;
    }
    private static ServerPlayer reader(LiteraryTests.Fixture f,String name){var p=NativeTestPlayers.survival(f.h,name);p.setNoGravity(true);f.players.add(p);return p;}
    private static void to(ServerPlayer p,ServerLevel l,BlockPos at){p.teleportTo(l,at.getX()+.5,at.getY(),at.getZ()+1.5,180,0);p.hasChangedDimension();p.setDeltaMovement(Vec3.ZERO);}

    // ------------------------------------------------------------------ buckets
    /** A block of stone with one open cell in it, and back to nothing. */
    private static void basin(ServerLevel l,BlockPos at,boolean stands){for(var c:BlockPos.betweenClosed(at.offset(-1,-1,-1),at.offset(1,0,1)))l.setBlock(c,(stands&&!c.equals(at)?Blocks.STONE:Blocks.AIR).defaultBlockState(),QUIET);}
    /** A bucket used on whatever the reader looks at, as the game has it once the block itself has nothing to say; answers what is in the hand then. */
    private static ItemStack pour(ServerPlayer p,InteractionHand hand,Item bucket,Vec3 at){
        p.lookAt(EntityAnchorArgument.Anchor.EYES,at);p.setItemInHand(hand,new ItemStack(bucket));
        p.gameMode.useItem(p,p.level(),p.getItemInHand(hand),hand);return p.getItemInHand(hand).copy();
    }
    /** The one tool no protection saw: a story's ledger, papers and small things wash away, and its own water can be carried off. */
    @GameTest(template="empty",batch="unspoiled_water",timeoutTicks=2400)
    public static void aBucketNeitherWashesAStoryAwayNorDrainsIt(GameTestHelper h){
        var f=fixture(h);var p=f.player("pourer",ROOM);var l=f.in;var b=f.base(ROOM);var ledger=b.offset(UncannyRooms.account(ROOM));var basin=b.offset(2,-1,-3);
        var was=l.getBlockState(ledger);var held=new ItemStack[2];var said=new int[2];
        h.startSequence().thenExecute(()->f.chunks.hold(l,new AABB(b.getX()-9,b.getY()-7,b.getZ()-32,b.getX()+10,b.getY()+6,b.getZ()+1)))
            .thenWaitUntil(()->h.assertTrue(f.chunks.entityTicking(l,ledger,basin),"the room is resident and ticks"))
            .thenExecute(()->{
                h.assertTrue(was.getBlock() instanceof UncannyPropBlock&&was.getValue(UncannyPropBlock.KIND)==UncannyPropBlock.Kind.LEDGER,"the last account lies there: "+was);
                l.setBlock(basin,Blocks.WATER.defaultBlockState(),3);NativeTestPlayers.flush(p);NativeTestPlayers.packets(p);
                f.at(p,ROOM,-2.5,0,-3.6);held[0]=pour(p,InteractionHand.MAIN_HAND,Items.WATER_BUCKET,Vec3.atBottomCenterOf(ledger).add(0,.1,0));
                f.at(p,ROOM,2.5,0,-4.6);held[1]=pour(p,InteractionHand.OFF_HAND,Items.BUCKET,Vec3.atCenterOf(basin));
                NativeTestPlayers.flush(p);
                for(var packet:NativeTestPlayers.packets(p))if(packet instanceof ClientboundSystemChatPacket line&&line.content().getString().contains("bucket"))said[0]++;else if(packet instanceof ClientboundContainerSetContentPacket)said[1]++;
            }).thenIdle(40).thenExecute(()->{
                var wrong=new ArrayList<String>();
                if(!l.getBlockState(ledger).equals(was))wrong.add("where the account lay there is "+l.getBlockState(ledger));
                int wet=0;for(var at:BlockPos.betweenClosed(b.offset(-7,0,-14),b.offset(7,3,-2)))if(!l.getFluidState(at).isEmpty())wet++;
                if(wet>0)wrong.add(wet+" cells of the room are under water");
                if(!held[0].is(Items.WATER_BUCKET))wrong.add("the full bucket is "+held[0]);
                if(!l.getFluidState(basin).isSource())wrong.add("the room's own water is gone: "+l.getBlockState(basin));
                if(!held[1].is(Items.BUCKET))wrong.add("the empty bucket is "+held[1]);
                if(said[0]!=2)wrong.add("the reader is told "+said[0]+" times");
                if(said[1]!=2)wrong.add("the reader's own hand is put right "+said[1]+" times");
                h.assertTrue(wrong.isEmpty(),"a bucket does nothing in a story: "+wrong);
            }).thenIdle(1).thenSucceed();
    }
    @AfterBatch(batch="unspoiled_water") public static void waterDone(ServerLevel l){close();}

    /** Nor in the room between the two rooms, nor in a dream, where every click on a block is stopped already: a bucket goes by the reader's look alone. */
    @GameTest(template="empty",batch="unspoiled_between",timeoutTicks=600)
    public static void norDoesABucketBetweenTheRoomsOrInADream(GameTestHelper h){
        var f=fixture(h);var p=reader(f,"wader");var s=p.server;var wrong=new ArrayList<String>();HouseSavedData.get(s).markRoomArmed();
        for(var l:List.of(f.in,f.out)){
            var where=l==f.in?"between the rooms":"in the dream";var at=l==f.in?HouseBetweenRoom.pocketOrigin(f.origin).above(20):SphinxDream.site(s,0).above(100);
            f.chunks.hold(l,new AABB(at).inflate(3));basin(l,at,true);to(p,l,at.above());p.moveTo(at.getX()+.5,at.getY()+1,at.getZ()+.5);
            if(!pour(p,InteractionHand.MAIN_HAND,Items.WATER_BUCKET,Vec3.atBottomCenterOf(at)).is(Items.WATER_BUCKET)||!l.getFluidState(at).isEmpty())wrong.add(where+" it pours");
            l.setBlock(at,Blocks.WATER.defaultBlockState(),QUIET);
            if(!pour(p,InteractionHand.MAIN_HAND,Items.BUCKET,Vec3.atBottomCenterOf(at)).is(Items.BUCKET)||!l.getFluidState(at).isSource())wrong.add(where+" it fills");
            basin(l,at,false);
        }
        h.assertTrue(wrong.isEmpty(),"a bucket does nothing there either: "+wrong);h.succeed();
    }
    @AfterBatch(batch="unspoiled_between") public static void betweenDone(ServerLevel l){close();}

    // ------------------------------------------------------------------ the bare hand, and what is in it
    /** One thing a click in the ordinary game uses up, fills or empties; {@code tells}: something is said when it won't. */
    private record Click(String what,BlockState stands,ItemStack with,InteractionHand hand,Vec3 at,Direction face,boolean tells){
        Click(String what,BlockState stands,ItemStack with,boolean tells){this(what,stands,with,InteractionHand.MAIN_HAND,new Vec3(.5,.5,.5),Direction.UP,tells);}
    }
    private static List<Click> clicks(){
        var candle=Blocks.CANDLE.defaultBlockState().setValue(CandleBlock.CANDLES,2).setValue(CandleBlock.LIT,true);
        var water=Blocks.WATER_CAULDRON.defaultBlockState().setValue(LayeredCauldronBlock.LEVEL,3);
        var shelf=Blocks.CHISELED_BOOKSHELF.defaultBlockState().setValue(BlockStateProperties.HORIZONTAL_FACING,Direction.SOUTH)
                .setValue(BlockStateProperties.CHISELED_BOOKSHELF_SLOT_1_OCCUPIED,true).setValue(BlockStateProperties.CHISELED_BOOKSHELF_SLOT_5_OCCUPIED,true);
        return List.of(
                new Click("a burning candle",candle,ItemStack.EMPTY,true),
                new Click("a burning candle, by the other hand",candle,ItemStack.EMPTY,InteractionHand.OFF_HAND,new Vec3(.5,.3,.5),Direction.UP,true),
                new Click("a planted pot",Blocks.POTTED_FERN.defaultBlockState(),ItemStack.EMPTY,true),
                new Click("an empty pot and a fern",Blocks.FLOWER_POT.defaultBlockState(),new ItemStack(Items.FERN),false),
                new Click("a jar and a sword",Blocks.DECORATED_POT.defaultBlockState(),new ItemStack(Items.DIAMOND_SWORD),true),
                new Click("a cauldron of water and a bottle",water,new ItemStack(Items.GLASS_BOTTLE),false),
                new Click("a cauldron of water and a bucket",water,new ItemStack(Items.BUCKET),false),
                new Click("a dry cauldron and a bucket of water",Blocks.CAULDRON.defaultBlockState(),new ItemStack(Items.WATER_BUCKET),false),
                new Click("a composter and seeds",Blocks.COMPOSTER.defaultBlockState(),new ItemStack(Items.WHEAT_SEEDS,3),false),
                new Click("a full composter",Blocks.COMPOSTER.defaultBlockState().setValue(ComposterBlock.LEVEL,8),ItemStack.EMPTY,false),
                new Click("the last slice of a cake",Blocks.CAKE.defaultBlockState().setValue(CakeBlock.BITES,6),ItemStack.EMPTY,true),
                new Click("a shelf of painted books and a book",shelf,new ItemStack(Items.BOOK),InteractionHand.MAIN_HAND,new Vec3(.1,.8,1),Direction.SOUTH,false));
    }
    /** Stands the thing there, clicks it once as the game has it, and answers everything that came of it; the cell is empty again afterward. */
    private static List<String> click(ServerPlayer p,ServerLevel l,BlockPos at,Click c){
        l.setBlock(at,c.stands,QUIET);p.getInventory().clearContent();p.setHealth(20);p.getFoodData().setFoodLevel(6);p.setItemInHand(c.hand,c.with.copy());p.doTick();NativeTestPlayers.flush(p);NativeTestPlayers.packets(p);
        p.gameMode.useItemOn(p,l,p.getItemInHand(c.hand),c.hand,new BlockHitResult(Vec3.atLowerCornerOf(at).add(c.at),c.face,at,false));p.doTick();NativeTestPlayers.flush(p);
        boolean told=false,put=false,fed=!(c.stands.getBlock() instanceof CakeBlock);for(var packet:NativeTestPlayers.packets(p)){told|=packet instanceof ClientboundSystemChatPacket;put|=packet instanceof ClientboundContainerSetContentPacket;fed|=packet instanceof ClientboundSetHealthPacket;}
        var out=new ArrayList<String>();var now=l.getBlockState(at);
        if(!now.equals(c.stands))out.add("it is "+now);
        if(l.getBlockEntity(at) instanceof DecoratedPotBlockEntity pot&&!pot.getTheItem().isEmpty())out.add("it holds "+pot.getTheItem());
        if(!ItemStack.matches(p.getItemInHand(c.hand),c.with))out.add("in the hand is "+p.getItemInHand(c.hand));
        for(int i=0;i<p.getInventory().getContainerSize();i++){var s=p.getInventory().getItem(i);if(!s.isEmpty()&&s!=p.getItemInHand(c.hand))out.add("in the pack is "+s);}
        if(out.isEmpty()&&c.tells&&!told)out.add("nothing is said");
        if(out.isEmpty()&&!(put&&fed))out.add("the reader's own screen is not put right");
        l.setBlock(at,Blocks.AIR.defaultBlockState(),QUIET);l.getEntitiesOfClass(ItemEntity.class,new AABB(at).inflate(4)).forEach(Entity::discard);p.getInventory().clearContent();
        return out;
    }
    /** In a story, in a hall and aboard a yacht under the sky: whoever comes after finds it as it was, and the hand keeps what it held. */
    @GameTest(template="empty",batch="unspoiled_hand",timeoutTicks=600)
    public static void nothingThatStandsInTheHouseIsUsedUpByAHand(GameTestHelper h){
        var f=fixture(h);var p=reader(f,"handler");f.build(ROOM);var wrong=new ArrayList<String>();
        for(var place:List.of(ROOM,LabyrinthPlace.STRAIGHT_HALL,LabyrinthPlace.ELK_CARCASSES)){
            var l=f.level(place);var at=f.base(place).offset(place==LabyrinthPlace.ELK_CARCASSES?new BlockPos(0,5,-4):new BlockPos(0,0,-5));f.chunks.hold(l,new AABB(at).inflate(2));to(p,l,at);
            for(var c:clicks())for(var came:click(p,l,at,c))wrong.add(place.id()+", "+c.what+": "+came);
        }
        // Whoever crouches with something in hand asks nothing of the pot, and is told nothing about it.
        p.setShiftKeyDown(true);var torch=new Click("a planted pot, crouched, with a torch",Blocks.POTTED_FERN.defaultBlockState(),new ItemStack(Items.TORCH),true);
        if(!click(p,f.out,f.base(LabyrinthPlace.ELK_CARCASSES).offset(0,5,-4),torch).equals(List.of("nothing is said")))wrong.add("crouched with a torch, a reader hears about the pot");
        p.setShiftKeyDown(false);
        h.assertTrue(wrong.isEmpty(),"used up on the House's own ground: "+wrong);h.succeed();
    }
    @AfterBatch(batch="unspoiled_hand") public static void handDone(ServerLevel l){close();}

    /** At home and in the manor the same clicks and the same buckets do what they always did; and what readers may set down in the endless hallway is theirs there. */
    @GameTest(template="empty",batch="unspoiled_own",timeoutTicks=600)
    public static void whatIsTheReadersOwnIsStillTheirsToUse(GameTestHelper h){
        var f=fixture(h);var p=reader(f,"owner");var wrong=new ArrayList<String>();var home=h.absolutePos(new BlockPos(1,2,1));var manor=f.origin.offset(15,1,10);
        for(var l:List.of(h.getLevel(),f.in)){
            var at=l==f.in?manor:home;var where=l==f.in?"the manor":"home";f.chunks.hold(l,new AABB(at).inflate(3));
            basin(l,at,true);
            to(p,l,at);for(var c:clicks())if(click(p,l,at,c).stream().allMatch(s->s.startsWith("the reader's")||s.startsWith("nothing")))wrong.add(where+": "+c.what+" is not to be used");
            p.moveTo(at.getX()+.5,at.getY()+1,at.getZ()+.5);
            var emptied=pour(p,InteractionHand.MAIN_HAND,Items.WATER_BUCKET,Vec3.atBottomCenterOf(at));if(!emptied.is(Items.BUCKET)||!l.getFluidState(at).isSource())wrong.add(where+": a bucket does not pour");
            var filled=pour(p,InteractionHand.MAIN_HAND,Items.BUCKET,Vec3.atBottomCenterOf(at));if(!filled.is(Items.WATER_BUCKET)||!l.getFluidState(at).isEmpty())wrong.add(where+": a bucket does not fill");
            basin(l,at,false);
        }
        var candle=clicks().getFirst();var hall=f.base(LabyrinthPlace.LONG_HALLWAY).offset(3,0,-6);f.chunks.hold(f.in,new AABB(hall).inflate(2));to(p,f.in,hall);
        h.assertTrue(LabyrinthLoops.allowsPlacing(f.in,hall,candle.stands),"a reader may set a candle down in the endless hallway");
        if(!click(p,f.in,hall,candle).stream().anyMatch(s->s.contains("lit=false")))wrong.add("the candle a reader set down in the endless hallway cannot be put out");
        h.assertTrue(wrong.isEmpty(),"no longer the reader's own to use: "+wrong);h.succeed();
    }
    @AfterBatch(batch="unspoiled_own") public static void ownDone(ServerLevel l){close();}

    /** The House's fields stay sown however hard somebody comes down on them; a reader's own field does not. */
    @GameTest(template="empty",batch="unspoiled_field",timeoutTicks=600)
    public static void noFieldOfTheHouseIsTrampled(GameTestHelper h){
        var f=fixture(h);var p=reader(f,"leaper");var wrong=new ArrayList<String>();
        record Field(String whose,ServerLevel l,BlockPos at,boolean kept){}
        for(var field:List.of(new Field("the barn's",f.in,f.base(LabyrinthPlace.BARN_WELL).offset(0,0,-20),true),new Field("the storm field",f.level(LabyrinthPlace.YARD_STORM_FIELD),f.base(LabyrinthPlace.YARD_STORM_FIELD).offset(0,0,-20),true),
                new Field("the dream's",f.out,SphinxDream.site(p.server,0).above(100),true),new Field("the reader's own",h.getLevel(),h.absolutePos(new BlockPos(1,1,1)),false))){
            var l=field.l;var at=field.at;f.chunks.hold(l,new AABB(at).inflate(2));var soil=Blocks.FARMLAND.defaultBlockState();
            l.setBlock(at,soil,QUIET);l.setBlock(at.above(),Blocks.WHEAT.defaultBlockState().setValue(CropBlock.AGE,7),QUIET);to(p,l,at.above());p.setHealth(20);Blocks.FARMLAND.fallOn(l,soil,at,p,4);
            if((l.getBlockState(at).is(Blocks.FARMLAND)&&l.getBlockState(at.above()).is(Blocks.WHEAT))!=field.kept)wrong.add(field.whose+": "+l.getBlockState(at)+" under "+l.getBlockState(at.above()));
            for(var c:List.of(at.above(),at))l.setBlock(c,Blocks.AIR.defaultBlockState(),QUIET);
        }
        h.assertTrue(wrong.isEmpty(),"a jump treads down the reader's own field and no other: "+wrong);h.succeed();
    }
    @AfterBatch(batch="unspoiled_field") public static void fieldDone(ServerLevel l){close();}

    /** The one weapon that passes the House's door may be a bow or a trident; what the game lets a shot break stays whole there, and nowhere else. */
    @GameTest(template="empty",batch="unspoiled_shot",timeoutTicks=600)
    public static void noShotBreaksWhatStandsInTheHouse(GameTestHelper h){
        var f=fixture(h);var p=reader(f,"archer");var wrong=new ArrayList<String>();
        for(var l:List.of(h.getLevel(),f.in,f.out)){
            boolean home=l==h.getLevel();var at=home?h.absolutePos(new BlockPos(1,1,1)):l==f.in?f.base(ROOM).offset(0,0,-5):f.base(LabyrinthPlace.ELK_CARCASSES).offset(0,5,-4);f.chunks.hold(l,new AABB(at).inflate(2));to(p,l,at);
            for(var stands:List.of(Blocks.DECORATED_POT.defaultBlockState(),Blocks.CHORUS_FLOWER.defaultBlockState(),Blocks.POINTED_DRIPSTONE.defaultBlockState())){
                l.setBlock(at,stands,QUIET);var shot=stands.is(Blocks.POINTED_DRIPSTONE)?new ThrownTrident(l,p,new ItemStack(Items.TRIDENT)):new Arrow(l,p,new ItemStack(Items.ARROW),new ItemStack(Items.BOW));
                shot.setDeltaMovement(0,0,-2);stands.onProjectileHit(l,stands,new BlockHitResult(Vec3.atCenterOf(at),Direction.SOUTH,at,false),shot);
                if(l.getBlockState(at).equals(stands)==home)wrong.add((home?"at home ":l==f.in?"in a room ":"aboard the yacht ")+l.getBlockState(at)+" stands where there was "+stands.getBlock());
                l.setBlock(at,Blocks.AIR.defaultBlockState(),QUIET);l.getEntitiesOfClass(ItemEntity.class,new AABB(at).inflate(4)).forEach(Entity::discard);
            }
        }
        h.assertTrue(wrong.isEmpty(),"a shot breaks what is the reader's own, and nothing of the House's: "+wrong);h.succeed();
    }
    @AfterBatch(batch="unspoiled_shot") public static void shotDone(ServerLevel l){close();}

    // ------------------------------------------------------------------ portals
    private static final BlockState SHEET=Blocks.NETHER_PORTAL.defaultBlockState();
    /** Something no home here has, standing where a snapshot is to say there was a portal. */
    private static final BlockState MARK=Blocks.LIGHT_BLUE_STAINED_GLASS.defaultBlockState();
    private static List<BlockPos> portals(ServerLevel l,BlockPos from,BlockPos to){var out=new ArrayList<BlockPos>();for(var at:BlockPos.betweenClosed(from,to))if(l.getBlockState(at).getBlock() instanceof Portal)out.add(at.immutable());return out;}
    /** A snapshot's saved form as a version before this one kept it, with a lit portal where {@link #MARK} stands. */
    private static CompoundTag asKeptBefore(RoomSnapshot room){
        var tag=room.save();var palette=tag.getList("Palette",Tag.TAG_COMPOUND);
        for(int i=0;i<palette.size();i++)if(palette.getCompound(i).getString("Name").equals("minecraft:light_blue_stained_glass"))palette.set(i,NbtUtils.writeBlockState(SHEET));
        return tag;
    }
    private static int portalsIn(RoomSnapshot room){int n=0;for(var at:BlockPos.betweenClosed(room.min(),room.max()))if(room.stateAt(at).getBlock() instanceof Portal)n++;return n;}
    /** The Red Room and the dream: copied from a bedroom with a lit portal in it, read back from an older world's record, and standing already. */
    @GameTest(template="empty",batch="unspoiled_room",timeoutTicks=1200)
    public static void aLitPortalInTheirRoomIsCopiedCold(GameTestHelper h){
        var f=fixture(h);var p=reader(f,"sleeper");var l=h.getLevel();var o=h.absolutePos(BlockPos.ZERO).offset(-260,6,220);var s=l.getServer();var wrong=new ArrayList<String>();
        f.chunks.hold(l,new AABB(o).expandTowards(9,7,9).inflate(1));
        for(var at:BlockPos.betweenClosed(0,0,0,8,6,8)){boolean inside=at.getX()>0&&at.getX()<8&&at.getY()>0&&at.getY()<6&&at.getZ()>0&&at.getZ()<8;l.setBlock(o.offset(at),(inside?Blocks.AIR:Blocks.STONE_BRICKS).defaultBlockState(),QUIET);}
        l.setBlock(o.offset(0,3,4),MARK,QUIET);
        for(int x=2;x<=5;x++)for(int y=1;y<=5;y++)l.setBlock(o.offset(x,y,2),x==2||x==5||y==1||y==5?Blocks.OBSIDIAN.defaultBlockState():SHEET,QUIET);
        var door=Blocks.OAK_DOOR.defaultBlockState().setValue(DoorBlock.FACING,Direction.WEST);l.setBlock(o.offset(8,1,5),door,QUIET);l.setBlock(o.offset(8,2,5),door.setValue(DoorBlock.HALF,DoubleBlockHalf.UPPER),QUIET);
        h.assertTrue(portals(l,o,o.offset(8,6,8)).size()==6,"a lit portal stands in the bedroom");
        var room=RedRoom.capture(l,o.offset(4,1,5),5L,1L,0L);h.assertTrue(room!=null,"the bedroom is copied");
        if(portalsIn(room)>0)wrong.add("copied: "+portalsIn(room)+" cells of a working portal");
        var before=RoomSnapshot.load(asKeptBefore(room),l.registryAccess().lookupOrThrow(Registries.BLOCK));if(portalsIn(before)>0)wrong.add("read back from an older world: "+portalsIn(before));
        homes=HomeRooms.get(s);var rooms=new HomeRooms();s.overworld().getDataStorage().set("the_oldest_house_home_rooms",rooms);rooms.setSnapshot(p.getUUID(),room);
        var b=f.base(LabyrinthPlace.RED_ROOM);var box=LabyrinthPlace.RED_ROOM.room();var from=b.offset(box.minX(),box.minY(),box.minZ());var to=b.offset(box.maxX(),box.maxY(),box.maxZ());
        f.chunks.hold(f.in,new AABB(Vec3.atLowerCornerOf(from),Vec3.atLowerCornerOf(to)).inflate(8));
        h.assertTrue(RedRoom.prepare(p),"the Red Room is made theirs");
        var frame=new ArrayList<BlockPos>();for(var at:BlockPos.betweenClosed(from,to))if(f.in.getBlockState(at).is(Blocks.OBSIDIAN))frame.add(at.immutable());
        h.assertTrue(frame.size()==14,"the frame is copied, all of it: "+frame.size());
        if(!portals(f.in,from,to).isEmpty())wrong.add("in the Red Room: "+portals(f.in,from,to).size());
        // As a version before this one left it standing.
        var low=frame.getFirst();var high=frame.getFirst();for(var at:frame){low=new BlockPos(Math.min(low.getX(),at.getX()),Math.min(low.getY(),at.getY()),Math.min(low.getZ(),at.getZ()));high=new BlockPos(Math.max(high.getX(),at.getX()),Math.max(high.getY(),at.getY()),Math.max(high.getZ(),at.getZ()));}
        for(var at:BlockPos.betweenClosed(low,high))if(!f.in.getBlockState(at).is(Blocks.OBSIDIAN))f.in.setBlock(at,SHEET,QUIET);
        var older=new HomeRooms();older.setSnapshot(p.getUUID(),room);older.setPlaced(older.choiceFor(p.getUUID()));s.overworld().getDataStorage().set("the_oldest_house_home_rooms",older);
        h.assertTrue(portals(f.in,from,to).size()==6,"the Red Room of an older world, already theirs");
        for(var at:BlockPos.betweenClosed(o,o.offset(8,6,8)))l.setBlock(at,Blocks.AIR.defaultBlockState(),QUIET);
        h.startSequence().thenIdle(40).thenExecute(()->{
            int left=portals(f.in,from,to).size();if(left>0)wrong.add("in a Red Room that stood already, two seconds later: "+left);
            h.assertTrue(wrong.isEmpty(),"the portal beside a reader's bed leads nowhere in a copy of the room: "+wrong);
        }).thenIdle(1).thenSucceed();
    }
    @AfterBatch(batch="unspoiled_room") public static void roomDone(ServerLevel l){close();}

    /** The old man's copy of a reader's home, begun by a version before this one; and one that stands already. */
    @GameTest(template="empty",batch="unspoiled_home",timeoutTicks=2400)
    public static void aHomeCopiedWithItsPortalLeadsNowhereElse(GameTestHelper h){
        var f=fixture(h);var p=reader(f,"dweller");var s=p.server;var place=LabyrinthPlace.OLD_CABIN;var wrong=new ArrayList<String>();
        var home=new RoomSnapshot.Builder(new BlockPos(-8,-8,-8),new BlockPos(7,15,7),Blocks.AIR.defaultBlockState());
        for(int x=-8;x<=7;x++)for(int z=-8;z<=7;z++)home.set(new BlockPos(x,-1,z),Blocks.OAK_PLANKS.defaultBlockState(),null);
        for(int x=-2;x<=1;x++)for(int y=-1;y<=3;y++)home.set(new BlockPos(x,y,5),x==-2||x==1||y==-1||y==3?Blocks.OBSIDIAN.defaultBlockState():MARK,null);
        var kept=asKeptBefore(home.build(0,0,0));var list=new ListTag();
        for(int i=0;i<2;i++){
            var copy=new CompoundTag();copy.putUUID("Reader",i==0?p.getUUID():UUID.randomUUID());copy.putString("Place",place.id());copy.putInt("Index",i);copy.putLong("Bed",BlockPos.ZERO.asLong());copy.putLong("Day",0);
            copy.putInt("CaptureCursor",256);copy.putInt("BuildCursor",i==0?0:16*24*16);copy.putBoolean("Captured",true);copy.putBoolean("Built",i>0);copy.put("Snapshot",kept);copy.put("Meta",new CompoundTag());copy.put("Entities",new ListTag());list.add(copy);
        }
        var record=new CompoundTag();record.put("Copies",list);record.putInt("NextIndex",2);record.put("Readers",new ListTag());
        // Where the first and the second copy of all are laid (LiteraryCopies.address); the second is there already.
        var b=new BlockPos(f.base(place).getX()+4096,80,f.base(place).getZ());var stood=b.offset(256,0,0);for(var at:List.of(b,stood))f.chunks.hold(f.out,new AABB(at).expandTowards(0,0,-24).inflate(12));
        h.startSequence().thenWaitUntil(()->h.assertTrue(f.chunks.ready(),"their ground is resident"))
            .thenExecute(()->{
                for(int x=-2;x<=1;x++)for(int y=-1;y<=3;y++)f.out.setBlock(stood.offset(x,y,-11),x==-2||x==1||y==-1||y==3?Blocks.OBSIDIAN.defaultBlockState():SHEET,QUIET);
                h.assertTrue(portals(f.out,stood.offset(-8,-8,-24),stood.offset(7,15,-9)).size()==6,"a copy laid by a version before this one");
                s.overworld().getDataStorage().set("the_oldest_house_literary_copies",LiteraryCopies.load(record,s.registryAccess()));
            }).thenWaitUntil(()->h.assertTrue(b.equals(LiteraryCopies.base(s,p.getUUID(),place)),"the copy stands")).thenIdle(2)
            .thenExecute(()->{
                for(var at:List.of(b,stood)){
                    var which=at==b?"laid now":"that stood already";int left=portals(f.out,at.offset(-8,-8,-24),at.offset(7,15,-9)).size();if(left>0)wrong.add("in a copy "+which+": "+left+" cells of a working portal");
                    for(int x=-2;x<=1;x++)for(int y=-1;y<=3;y++)if((x==-2||x==1||y==-1||y==3)&&!f.out.getBlockState(at.offset(x,y,-11)).is(Blocks.OBSIDIAN))wrong.add("in a copy "+which+" the frame is broken: "+f.out.getBlockState(at.offset(x,y,-11)));
                }
                h.assertTrue(wrong.isEmpty(),"nobody leaves a story for the Nether: "+wrong);
            }).thenIdle(1).thenSucceed();
    }
    @AfterBatch(batch="unspoiled_home") public static void homeDone(ServerLevel l){close();}
}
