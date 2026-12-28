package io.github.knaitoe.theoldesthouse.gametest;

import io.github.knaitoe.theoldesthouse.TheOldestHouse;
import io.github.knaitoe.theoldesthouse.house.HouseDimensions;
import io.github.knaitoe.theoldesthouse.labyrinth.*;
import java.util.*;
import java.util.function.Predicate;
import java.util.function.Supplier;
import javax.annotation.Nullable;
import net.minecraft.commands.arguments.EntityAnchorArgument;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.SectionPos;
import net.minecraft.core.component.DataComponents;
import net.minecraft.gametest.framework.AfterBatch;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.nbt.ListTag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.Mth;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.decoration.ItemFrame;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.inventory.ClickType;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.block.*;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BedPart;
import net.minecraft.world.level.block.state.properties.DoubleBlockHalf;
import net.minecraft.world.level.levelgen.structure.BoundingBox;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.entity.player.PlayerInteractEvent;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;

/**
 * 0.4.833: the family that lives in a copy of the reader's home (LiteraryCopies). Whatever that home looks like, its own front door is what one comes
 * up to, all of the family can be met in it, and each of the eight visits can be had by somebody who goes only where their feet take them.
 */
@GameTestHolder(TheOldestHouse.MOD_ID+"_literary") @PrefixGameTestTemplate(false)
public final class FamilyCopyTests {
    private FamilyCopyTests(){}
    private static final LabyrinthPlace P=LabyrinthPlace.FAMILY_COPY;
    private static final int QUIET=Block.UPDATE_CLIENTS|Block.UPDATE_KNOWN_SHAPE;
    private static LiteraryTests.Fixture active;
    static LiteraryTests.Fixture fixture(GameTestHelper h){close();return active=new LiteraryTests.Fixture(h);}
    static void close(){if(active!=null){active.close();active=null;}}

    // ------------------------------------------------------------------ a reader and the copy of their home
    /** Everything there may be of a copy, however it stands: from the place's base as far as the home reaches to any side of its front door. */
    static BoundingBox ground(BlockPos b){return new BoundingBox(b.getX()-68,b.getY()-64,b.getZ()-92,b.getX()+68,b.getY()+68,b.getZ()+20);}
    private static List<BlockPos> find(ServerLevel l,BlockPos b,Predicate<BlockState> which){
        var box=ground(b);var all=new ArrayList<BlockPos>();
        SectionPos.betweenClosedStream(box.minX()>>4,box.minY()>>4,box.minZ()>>4,box.maxX()>>4,box.maxY()>>4,box.maxZ()>>4)
            .filter(at->l.getChunk(at.x(),at.z()).getSection(l.getSectionIndexFromSectionY(at.y())).maybeHas(which))
            .flatMap(SectionPos::blocksInside).filter(at->which.test(l.getBlockState(at))).forEach(at->all.add(at.immutable()));
        return all;
    }
    private static boolean lower(BlockState s,Block door){return s.is(door)&&s.getValue(DoorBlock.HALF)==DoubleBlockHalf.LOWER;}
    /** How a home stands in its copy: where one half of its only bed of this kind has come to, and how far round the whole of it was turned. */
    record Laid(BlockPos bed,Rotation turn){
        static Laid of(ServerLevel l,BlockPos b,Block kind,BedPart half,Direction facing,String name){
            var all=find(l,b,s->s.is(kind)&&s.getValue(BedBlock.PART)==half);if(all.size()!=1)throw new net.minecraft.gametest.framework.GameTestAssertException(name+": "+all.size()+" of its bed");
            var now=l.getBlockState(all.getFirst()).getValue(BedBlock.FACING);return new Laid(all.getFirst(),Arrays.stream(Rotation.values()).filter(by->by.rotate(facing)==now).findFirst().orElseThrow());
        }
        /** The cell that a cell of their home has come to, and the one of their home that a cell of the copy was, both counted from that half of the bed. */
        BlockPos at(BlockPos cell){return bed.offset(cell.rotate(turn));}
        BlockPos was(BlockPos at){return at.subtract(bed).rotate(turn==Rotation.CLOCKWISE_90?Rotation.COUNTERCLOCKWISE_90:turn==Rotation.COUNTERCLOCKWISE_90?Rotation.CLOCKWISE_90:turn);}
    }
    /** One reader, the home they slept in, and where the copy of it has come to stand, told by its bed: how far it was moved, and how it was turned. */
    static final class Guest {
        final LiteraryTests.Fixture f;final ServerPlayer p;final FamilyHomes.Home home;private BlockPos b;private Laid laid;private OnFoot ways;
        Guest(LiteraryTests.Fixture f,ServerPlayer p,FamilyHomes.Home home){this.f=f;this.p=p;this.home=home;}
        ServerLevel l(){return f.out;}
        String name(){return home.name();}
        boolean stands(){
            b=LiteraryCopies.base(p.server,p.getUUID(),P);if(b==null)return false;
            laid=Laid.of(l(),b,Blocks.RED_BED,BedPart.HEAD,home.blocks().stateAt(BlockPos.ZERO).getValue(BedBlock.FACING),name());ways=null;return true;
        }
        BlockPos at(BlockPos cell){return laid.at(cell);}
        BlockPos was(BlockPos at){return laid.was(at);}
        BlockPos front(){return at(home.front());}
        Direction out(){return laid.turn().rotate(home.out());}
        String rel(BlockPos at){return "["+at.subtract(b).toShortString()+"]";}
        List<LiteraryActor> family(){return l().getEntitiesOfClass(LiteraryActor.class,AABB.of(ground(b)),a->a.role()>=LiteraryActor.FAMILY_FATHER&&a.role()<=LiteraryActor.FAMILY_CHILD&&a.owner().filter(p.getUUID()::equals).isPresent());}
        @Nullable LiteraryActor one(int role){var all=family().stream().filter(a->a.role()==role).toList();return all.size()==1?all.getFirst():null;}
        /** Doors of iron that are none of their own. */
        List<BlockPos> extra(){return find(l(),b,s->lower(s,Blocks.IRON_DOOR)).stream().filter(at->{var s=home.blocks().stateAt(was(at));return s==null||!(s.getBlock() instanceof DoorBlock);}).toList();}
        /** Where they get to from the hall they come in by, a door that opens by hand counted as open. */
        OnFoot ways(){return ways==null?ways=OnFoot.from(l(),ground(b),b.offset(0,0,-3)):ways;}
        void changed(){ways=null;}
        /** The same while the front door is shut to them. */
        OnFoot kept(){
            var was=new LinkedHashMap<BlockPos,BlockState>();for(var at:find(l(),b,s->s.is(FamilyHomes.FRONT)))was.put(at,l().getBlockState(at));
            was.keySet().forEach(at->l().setBlock(at,Blocks.STONE.defaultBlockState(),QUIET));var all=OnFoot.from(l(),ground(b),b.offset(0,0,-3));was.forEach((at,s)->l().setBlock(at,s,QUIET));return all;
        }
        CompoundTagView own(){return new CompoundTagView(f.own(p,P));}
    }
    /** What the House has written down of a reader in this story. */
    record CompoundTagView(net.minecraft.nbt.CompoundTag tag){int number(String key){return tag.getInt(key);}boolean flag(String key){return tag.getBoolean(key);}}
    static List<Guest> settle(LiteraryTests.Fixture f,List<FamilyHomes.Home> homes){return settle(f,homes,List.of());}
    static List<Guest> settle(LiteraryTests.Fixture f,List<FamilyHomes.Home> homes,List<ListTag> entities){return settle(f,homes,entities,0);}
    /** The first so many of the copies are as a version before 0.4.833 laid them. */
    static List<Guest> settle(LiteraryTests.Fixture f,List<FamilyHomes.Home> homes,List<ListTag> entities,int before){
        var guests=new ArrayList<Guest>();var record=new LinkedHashMap<UUID,FamilyHomes.Home>();var living=new HashMap<UUID,ListTag>();
        for(int i=0;i<homes.size();i++){
            var p=NativeTestPlayers.survival(f.h,"guest"+i);p.setNoGravity(true);f.players.add(p);guests.add(new Guest(f,p,homes.get(i)));record.put(p.getUUID(),homes.get(i));if(i<entities.size())living.put(p.getUUID(),entities.get(i));
            f.chunks.hold(f.out,AABB.of(ground(address(f,i))));
        }
        var server=f.out.getServer();server.overworld().getDataStorage().set("the_oldest_house_literary_copies",LiteraryCopies.load(FamilyHomes.before(FamilyHomes.family(record,living),before),server.registryAccess()));
        return guests;
    }
    /** Where the copy of this number is laid (LiteraryCopies.address). */
    private static BlockPos address(LiteraryTests.Fixture f,int index){var place=f.base(P);return new BlockPos(place.getX()+4096+256*index,80,place.getZ());}
    /** How a home is to stand is worked out beside the server's own thread, and the test server turns hundreds of ticks meanwhile: one that waits for it takes its time. */
    static void patient(boolean laid){if(!laid)java.util.concurrent.locks.LockSupport.parkNanos(10_000_000);}
    static void allStand(GameTestHelper h,LiteraryTests.Fixture f,List<Guest> guests){
        h.assertTrue(f.chunks.ready(),"their ground is there");patient(guests.stream().allMatch(g->LiteraryCopies.base(g.p.server,g.p.getUUID(),P)!=null));h.assertTrue(guests.stream().allMatch(g->LiteraryCopies.base(g.p.server,g.p.getUUID(),P)!=null),"every home is laid");for(var g:guests)h.assertTrue(g.stands(),g.name()+" stands");
    }
    /** In through the door of the hall, as the House brings them. */
    static void arrive(Guest g){
        g.p.stopRiding();g.p.teleportTo(g.l(),g.b.getX()+.5,g.b.getY(),g.b.getZ()-2.5,180,0);g.p.hasChangedDimension();g.p.setDeltaMovement(Vec3.ZERO);LiteraryVignettes.onArrive(g.p,P);
    }
    private static boolean clear(ServerLevel l,Vec3 eye,Vec3 to,BlockPos... met){
        var hit=l.clip(new ClipContext(eye,to,ClipContext.Block.COLLIDER,ClipContext.Fluid.NONE,CollisionContext.empty()));return hit.getType()==HitResult.Type.MISS||List.of(met).contains(hit.getBlockPos());
    }
    private static Vec3 eye(OnFoot.Spot spot){return new Vec3(spot.x()+.5,spot.y()+1.62,spot.z()+.5);}
    /** Of these spots the nearest within reach of something from which it is seen. */
    private static @Nullable OnFoot.Spot near(ServerLevel l,Collection<OnFoot.Spot> spots,Vec3 at,Vec3 seen,double reach,BlockPos... met){
        return spots.stream().filter(s->s.distance(at.x,at.y,at.z)<=reach).sorted(Comparator.comparingDouble(s->s.distance(at.x,at.y,at.z))).filter(s->clear(l,eye(s),seen,met)).findFirst().orElse(null);
    }
    private static List<FamilyHomes.Home> all(){return Arrays.stream(FamilyHomes.Kind.values()).map(FamilyHomes::of).toList();}

    // ------------------------------------------------------------------ the front door
    /** What keeps this reader from walking up to their own front door, with the door before their eyes from where the hall ends. */
    static List<String> beforeTheDoor(Guest g){
        var wrong=new ArrayList<String>();var l=g.l();var door=g.front();if(!lower(l.getBlockState(door),FamilyHomes.FRONT))return List.of("their front door is not there: "+l.getBlockState(door));
        var eye=Vec3.atBottomCenterOf(g.b.offset(0,0,-8)).add(0,1.62,0);if(!clear(l,eye,door.above().getCenter(),door,door.above()))wrong.add("it is not seen from the end of the hall: it is at "+g.rel(door));
        if(eye.distanceTo(door.getCenter())>14)wrong.add("it is "+Math.round(eye.distanceTo(door.getCenter()))+" blocks off");
        var step=Vec3.atBottomCenterOf(door.relative(g.out()));if(near(l,g.kept().reached(),step,door.above().getCenter(),1.6,door,door.above())==null)wrong.add("nobody gets up to it from outside: it is at "+g.rel(door)+", and one goes out by it to the "+g.out());
        return wrong;
    }
    /** Not their back door, not the end of a gray walk over nothing: their own front door, a few steps before whoever comes out of the House's hall. */
    @GameTest(template="empty",batch="family_door",timeoutTicks=9600)
    public static void theirOwnFrontDoorIsWhatOneComesUpTo(GameTestHelper h){
        var f=fixture(h);var guests=settle(f,all());
        h.startSequence().thenWaitUntil(()->allStand(h,f,guests)).thenExecute(()->{
            var wrong=new ArrayList<String>();for(var g:guests)for(var why:beforeTheDoor(g))wrong.add(g.name()+": "+why);
            h.assertTrue(wrong.isEmpty(),"whoever comes in stands before their own front door: "+wrong);
        }).thenIdle(1).thenSucceed();
    }
    @AfterBatch(batch="family_door") public static void doorDone(ServerLevel l){close();}

    // ------------------------------------------------------------------ the family
    /** What is wrong with where the three of them stand, on a visit on which they are all at home. */
    static List<String> atHome(Guest g){
        var wrong=new ArrayList<String>();var l=g.l();var back=g.ways().thereAndBack();
        for(int role=LiteraryActor.FAMILY_FATHER;role<=LiteraryActor.FAMILY_CHILD;role++){
            String who=role==LiteraryActor.FAMILY_FATHER?"the father":role==LiteraryActor.FAMILY_MOTHER?"the mother":"the youngest";var a=g.one(role);if(a==null){wrong.add("there is not one of "+who);continue;}
            String where=who+" at ["+(a.getX()-g.b.getX())+","+(a.getY()-g.b.getY())+","+(a.getZ()-g.b.getZ())+"]";
            if(!l.noCollision(null,a.getBoundingBox().deflate(.01)))wrong.add(where+" stands in "+l.getBlockState(a.blockPosition())+" and "+l.getBlockState(a.blockPosition().above()));
            if(l.noCollision(null,a.getBoundingBox().move(0,-.6,0)))wrong.add(where+" has nothing under them");if(l.containsAnyLiquid(a.getBoundingBox()))wrong.add(where+" stands in water or worse");
            if(near(l,back,a.position(),a.getEyePosition(),2.6)==null)wrong.add("nobody gets to "+where);
            var door=g.front();if(role==LiteraryActor.FAMILY_FATHER&&a.getZ()>door.getZ()&&near(l,back.stream().filter(s->s.z()<door.getZ()).toList(),door.getCenter(),door.getCenter().add(0,.3,0),3.4,door,door.above())!=null)wrong.add(where+" stands outside his own front door at "+g.rel(door));
            var by=role==LiteraryActor.FAMILY_FATHER?g.front():role==LiteraryActor.FAMILY_CHILD?g.at(BlockPos.ZERO):g.home.kitchen()==null?null:g.at(g.home.kitchen());
            if(by!=null&&(a.position().distanceTo(Vec3.atBottomCenterOf(by))>5||!clear(l,a.getEyePosition(),by.getCenter().add(0,.3,0),by,by.above())))wrong.add(where+" is not by "+(role==LiteraryActor.FAMILY_FATHER?"the front door":role==LiteraryActor.FAMILY_CHILD?"the bed":"the table")+" at "+g.rel(by));
        }
        return wrong;
    }
    /** Who of them stands on a furnace, a chest or a bed, or on anything else that sticks up out of the floor. */
    static List<String> onFurniture(Guest g){
        var wrong=new ArrayList<String>();
        for(var a:g.family()){
            var on=BlockPos.containing(a.getX(),a.getY()-.1,a.getZ());var was=g.home.blocks().stateAt(g.was(on));String where=a.role()+" at ["+(a.getX()-g.b.getX())+","+(a.getY()-g.b.getY())+","+(a.getZ()-g.b.getZ())+"]";
            if(was!=null&&!(was.getBlock() instanceof TransparentBlock)&&dear(was))wrong.add(where+" stands on a "+was.getBlock().getName().getString());
            else if(g.ways().reached().stream().noneMatch(s->Math.abs(s.y()-a.getY())<.51&&Math.abs(s.x()+.5-a.getX())+Math.abs(s.z()+.5-a.getZ())>.9&&Math.abs(s.x()+.5-a.getX())+Math.abs(s.z()+.5-a.getZ())<1.1))wrong.add(where+" stands higher than all there is round them");
        }
        return wrong;
    }
    /** The father inside the front door, the mother in the kitchen and the youngest by the bed, each on a floor that one can walk to. */
    @GameTest(template="empty",batch="family_people",timeoutTicks=9600)
    public static void theFamilyIsAtHomeWhereTheyCanBeMet(GameTestHelper h){
        var f=fixture(h);var guests=settle(f,all());
        h.startSequence().thenWaitUntil(()->allStand(h,f,guests)).thenExecute(()->guests.forEach(g->{var own=f.own(g.p,P);own.putInt("Visit",1);own.putInt("Beat",1);own.putBoolean("Knocked",true);own.putBoolean("Admitted",true);LiteraryVignettes.save(f.data(),g.p.getUUID(),P,own);arrive(g);})).thenIdle(40)
            .thenExecute(()->{
                var wrong=new ArrayList<String>();for(var g:guests)for(var why:atHome(g))wrong.add(g.name()+": "+why);
                h.assertTrue(wrong.isEmpty(),"all of the family are where one meets them: "+wrong);
            }).thenIdle(1).thenExecute(()->onTheirFeet(h,guests,"at home"))
            .thenIdle(1).thenExecute(()->guests.forEach(g->{f.leave(g.p);visit(g,4);})).thenIdle(20).thenExecute(()->onTheirFeet(h,guests,"at dinner"))
            .thenIdle(1).thenExecute(()->guests.forEach(g->{f.leave(g.p);visit(g,6);})).thenIdle(20).thenExecute(()->onTheirFeet(h,guests,"the other family"))
            .thenIdle(1).thenSucceed();
    }
    private static void onTheirFeet(GameTestHelper h,List<Guest> guests,String when){
        var wrong=new ArrayList<String>();for(var g:guests){g.changed();if(g.family().size()!=(when.equals("the other family")?4:3))wrong.add(g.name()+": there are "+g.family().size()+" of them");for(var why:onFurniture(g))wrong.add(g.name()+": "+why);}
        h.assertTrue(wrong.isEmpty(),when+" they stand on the floor: "+wrong);
    }
    @AfterBatch(batch="family_people") public static void peopleDone(ServerLevel l){close();}
    // ------------------------------------------------------------------ on a server that is behind
    private static @Nullable ChunkPos corner;
    /** Whether the game has read yet what lives in this chunk; its blocks are there either way. */
    @SuppressWarnings("unchecked")
    private static void read(ServerLevel l,ChunkPos at,boolean yet){
        try{
            var field=ServerLevel.class.getDeclaredField("entityManager");field.setAccessible(true);var manager=field.get(l);
            var known=manager.getClass().getDeclaredField("chunkLoadStatuses");known.setAccessible(true);var all=(it.unimi.dsi.fastutil.longs.Long2ObjectMap<Object>)known.get(manager);
            all.put(at.toLong(),Arrays.stream(((Enum<?>)all.get(at.toLong())).getDeclaringClass().getEnumConstants()).filter(s->s.toString().equals(yet?"LOADED":"PENDING")).findFirst().orElseThrow());
        }catch(ReflectiveOperationException e){throw new IllegalStateException(e);}
    }
    /**
     * A server that has more to do than it can puts off everything of a chunk but its blocks, for as long as that lasts. The family waited for every
     * corner of the copy, and until then nobody was at home. In this corner none of them has anything to do.
     */
    @GameTest(template="empty",batch="family_corner",timeoutTicks=9600)
    public static void theFamilyDoesNotWaitForTheFarCornersOfTheirGround(GameTestHelper h){
        var f=fixture(h);var guests=settle(f,List.of(FamilyHomes.of(FamilyHomes.Kind.COTTAGE)));var g=guests.getFirst();var stood=new HashMap<Integer,Vec3>();
        h.startSequence().thenWaitUntil(()->allStand(h,f,guests)).thenExecute(()->{
            var one=g.at(FamilyHomes.LOW);var other=g.at(FamilyHomes.HIGH);corner=new ChunkPos(new BlockPos(Math.min(one.getX(),other.getX())+1,0,Math.min(one.getZ(),other.getZ())+1));
            read(g.l(),corner,false);h.assertTrue(!g.l().areEntitiesLoaded(corner.toLong()),"the far corner is still to come");visit(g,1);
        }).thenIdle(45).thenExecute(()->{
            var wrong=atHome(g);h.assertTrue(wrong.isEmpty(),"they are at home: "+wrong);g.family().forEach(a->stood.put(a.role(),a.position()));
            f.leave(g.p);visit(g,4);
        }).thenIdle(45).thenExecute(()->{
            h.assertTrue(!g.l().areEntitiesLoaded(corner.toLong()),"the far corner is still to come");var father=g.one(LiteraryActor.FAMILY_FATHER);h.assertTrue(father!=null,"there is one father");
            var table=Vec3.atBottomCenterOf(g.at(g.home.kitchen()));h.assertTrue(father.position().distanceTo(stood.get(LiteraryActor.FAMILY_FATHER))>1&&father.position().distanceTo(table)<4,"at dinner he is by the table: "+father.position().subtract(Vec3.atLowerCornerOf(g.b))+", the table at "+g.rel(g.at(g.home.kitchen())));
        }).thenIdle(1).thenSucceed();
    }
    @AfterBatch(batch="family_corner") public static void cornerDone(ServerLevel l){if(corner!=null&&active!=null)read(active.out,corner,true);corner=null;close();}

    // ------------------------------------------------------------------ their faces
    /** How far the head of one of them is turned away from somebody, or from something. */
    private static float away(LiteraryActor a,ServerPlayer p){return away(a,p.getEyePosition());}
    private static float away(LiteraryActor a,Vec3 from){var d=from.subtract(a.getEyePosition());return Math.abs(Mth.wrapDegrees(a.getYHeadRot()-(float)(Math.toDegrees(Math.atan2(d.z,d.x))-90)));}
    private static void put(ServerPlayer p,OnFoot.Spot spot,Vec3 look){p.moveTo(spot.x()+.5,spot.y(),spot.z()+.5);p.setDeltaMovement(Vec3.ZERO);p.lookAt(EntityAnchorArgument.Anchor.EYES,look);}
    /**
     * Nobody says anything to somebody who is having their quick look round, but whoever they come near looks at them, goes on looking as they go
     * by, and minds their own things again once they are gone. On the day on which they have stayed too long they are looked at from across the room.
     */
    @GameTest(template="empty",batch="family_faces",timeoutTicks=9600)
    public static void whoeverComesNearOneOfThemIsLookedAt(GameTestHelper h){
        var f=fixture(h);var guests=settle(f,List.of(FamilyHomes.of(FamilyHomes.Kind.COTTAGE)));var g=guests.getFirst();var mother=new LiteraryActor[1];var spots=new OnFoot.Spot[3];
        h.startSequence().thenWaitUntil(()->allStand(h,f,guests)).thenWaitUntil(()->h.assertTrue(f.chunks.ticking(),"people move there")).thenExecute(()->visit(g,1)).thenIdle(40)
            .thenExecute(()->{
                mother[0]=g.one(LiteraryActor.FAMILY_MOTHER);h.assertTrue(mother[0]!=null,"the mother is there");var at=mother[0].position();
                var all=g.ways().thereAndBack().stream().filter(s->s.distance(at.x,at.y,at.z)>1.6&&clear(g.l(),eye(s),mother[0].getEyePosition())).toList();
                double wide=0;for(var one:all)for(var other:all){
                    if(one.distance(at.x,at.y,at.z)>3.4||other.distance(at.x,at.y,at.z)>3.4)continue;var a=new Vec3(one.x()+.5-at.x,0,one.z()+.5-at.z).normalize();var b=new Vec3(other.x()+.5-at.x,0,other.z()+.5-at.z).normalize();
                    double turn=Math.acos(Mth.clamp(a.dot(b),-1,1));if(turn>wide){wide=turn;spots[0]=one;spots[1]=other;}
                }
                h.assertTrue(wide>.7,"she can be stood by on two sides: "+wide);
                spots[2]=all.stream().filter(s->s.distance(at.x,at.y,at.z)>7).min(Comparator.comparingDouble(s->s.distance(at.x,at.y,at.z))).orElse(null);h.assertTrue(spots[2]!=null,"and seen from across the room");
                put(g.p,spots[0],mother[0].getEyePosition());
            }).thenIdle(45)
            .thenExecute(()->{h.assertTrue(away(mother[0],g.p)<12,"she looks at whoever comes up to her: "+away(mother[0],g.p)+" degrees off");put(g.p,spots[1],mother[0].getEyePosition());h.assertTrue(away(mother[0],g.p)>30,"they have gone round her");}).thenIdle(45)
            .thenExecute(()->{h.assertTrue(away(mother[0],g.p)<12,"and goes on looking as they go round her: "+away(mother[0],g.p)+" degrees off");h.assertTrue(mother[0].lastSaid().isEmpty(),"without a word: "+mother[0].lastSaid());put(g.p,spots[2],mother[0].getEyePosition());}).thenIdle(90)
            .thenExecute(()->{float off=away(mother[0],g.at(g.home.kitchen()).getCenter());h.assertTrue(off<12,"once they are across the room she minds her kitchen again: "+off+" degrees off");visit(g,8);}).thenIdle(20)
            .thenExecute(()->put(g.p,spots[2],mother[0].getEyePosition())).thenIdle(45)
            .thenExecute(()->h.assertTrue(away(mother[0],g.p)<12,"on the last day she looks at them from there too: "+away(mother[0],g.p)+" degrees off")).thenIdle(1).thenSucceed();
    }
    @AfterBatch(batch="family_faces") public static void facesDone(ServerLevel l){close();}

    // ------------------------------------------------------------------ the eight visits
    /**
     * Somebody who plays the story through. On every visit they come in by the hall, go only where their feet take them, touch only what they can
     * reach and see from there, and go away again. Each step says what it still waits for; one that waits too long is where they are stuck.
     */
    private static final class Play {
        private static final int PATIENCE=700;
        /** What each of them begins with who shows their room, whatever it is there that they are proud of; and what is said where nobody ever cooked. */
        private static final String BEDROOM="This is our bedroom.",KITCHEN="We are proud of ",PROUD="We are proud of that ",FRONT="This was always our front door.",NONE="There was no kitchen when we came. We eat standing up.";
        final Guest g;final boolean polite;private final ArrayDeque<Map.Entry<String,Supplier<String>>> steps=new ArrayDeque<>();private int waited;String stuck;
        Play(Guest g,boolean polite){this.g=g;this.polite=polite;script();}
        boolean done(){return stuck!=null||steps.isEmpty();}
        void tick(){if(done())return;var step=steps.peek();var why=step.getValue().get();if(why==null){steps.poll();waited=0;}else if(++waited>PATIENCE)stuck=step.getKey()+": "+why;}
        private void then(String what,Supplier<String> step){steps.add(Map.entry(what,step));}
        private void wait(String what,int ticks){int[] left={ticks};then(what,()->left[0]-->0?"it is "+left[0]+" ticks yet":null);}
        private String stand(@Nullable OnFoot.Spot spot,Vec3 look,String nobody){
            if(spot==null)return nobody;g.p.moveTo(spot.x()+.5,spot.y(),spot.z()+.5);g.p.setDeltaMovement(Vec3.ZERO);g.p.lookAt(EntityAnchorArgument.Anchor.EYES,look);return null;
        }
        private String to(BlockPos at,double reach,String what){var c=at.getCenter();return stand(near(g.l(),g.ways().reached(),c,c,reach,at,at.above()),c,"nobody gets to "+what+" at "+g.rel(at));}
        private String to(@Nullable LiteraryActor a,double reach,String who){
            if(a==null)return who+" is not there";g.changed();return stand(near(g.l(),g.ways().reached(),a.position(),a.getEyePosition(),reach),a.getEyePosition(),"nobody gets to "+who+" at "+g.rel(a.blockPosition()));
        }
        private LiteraryActor father(){return g.one(LiteraryActor.FAMILY_FATHER);}
        private void use(BlockPos at){
            NativeTestPlayers.flush(g.p);NativeTestPlayers.messages(g.p);g.p.setItemInHand(InteractionHand.MAIN_HAND,ItemStack.EMPTY);
            g.p.gameMode.useItemOn(g.p,g.l(),ItemStack.EMPTY,InteractionHand.MAIN_HAND,new BlockHitResult(at.getCenter(),Direction.getNearest(g.p.getEyePosition().subtract(at.getCenter())),at,false));
        }
        private String choose(int slot){
            if(!(g.p.containerMenu instanceof LiteraryChoiceMenu menu))return "no choice is offered";if(menu.getSlot(slot).getItem().isEmpty())return "there is nothing to choose there";
            menu.clicked(slot,0,ClickType.PICKUP,g.p);if(g.p.containerMenu==menu)g.p.closeContainer();return null;
        }
        private void come(int visit){
            then("visit "+visit,()->{arrive(g);g.changed();int is=g.own().number("Visit");return is==visit?null:"it is visit "+is;});wait("visit "+visit+", in the hall",12);
        }
        private void beat(int visit,String what){then("visit "+visit+", "+what,()->g.own().number("Beat")>=visit?null:"nothing comes of it");then("visit "+visit+", away again",()->{g.f.leave(g.p);return null;});wait("between two visits",12);}
        private void script(){
            come(1);
            then("visit 1, up to the front door",()->{var door=g.front();return stand(near(g.l(),g.kept().reached(),Vec3.atBottomCenterOf(door.relative(g.out())),door.above().getCenter(),1.6,door,door.above()),door.above().getCenter(),"nobody gets up to it from outside");});
            then("visit 1, the knock",()->{use(g.front());var a=father();return a==null?"there is no father":!a.lastSaid().equals("What do you want? This is our house.")?"the father says \""+a.lastSaid()+"\"":null;});
            then("visit 1, may I come in",()->choose(0));
            then("visit 1, the door is opened",()->g.l().getBlockState(g.front()).getValue(DoorBlock.OPEN)&&g.own().flag("Admitted")?null:"it is still shut");
            then("visit 1, in by it",()->{g.changed();return to(g.front().relative(g.out().getOpposite()),1.6,"the floor behind the front door");});
            beat(1,"a quick look");

            come(2);
            room("the bedroom",()->g.at(BlockPos.ZERO),BEDROOM,1);
            if(g.home.kitchen()!=null)room("the kitchen",()->g.at(g.home.kitchen()),KITCHEN,2);
            then("visit 2, in by the front door",()->{var s=g.l().getBlockState(g.front());if(!s.getValue(DoorBlock.OPEN)){var why=to(g.front(),3.4,"the front door");if(why!=null)return why;use(g.front());}return to(g.front().relative(g.out().getOpposite()),1.6,"the floor behind the front door");});
            said("the front door",List.of(FRONT),4);
            if(g.home.kitchen()==null){then("visit 2, up to the mother",()->to(g.one(LiteraryActor.FAMILY_MOTHER),2.6,"the mother"));said("a home without a table",Arrays.stream(FamilyCopyTests.cooks(g.home)?new String[]{KITCHEN,NONE}:new String[]{PROUD,NONE}).toList(),2);}
            beat(2,"the tour");

            come(3);
            then("visit 3, a door they never built",()->g.extra().size()==1?null:g.extra().size()+" doors of iron");
            then("visit 3, up to it",()->{g.changed();return to(g.extra().getFirst(),4,"the extra door");});
            then("visit 3, it is shut",()->{var at=g.extra().getFirst();use(at);NativeTestPlayers.flush(g.p);var heard=NativeTestPlayers.messages(g.p);return g.l().getBlockState(at).getValue(DoorBlock.OPEN)?"it is open":heard.stream().noneMatch("You did not build this door."::equals)?"it is said of it: "+heard:null;});
            beat(3,"the extra door seen");

            come(4);
            then("visit 4, up to the father",()->to(father(),3,"the father"));
            then("visit 4, the word with him",()->{father().interact(g.p,InteractionHand.MAIN_HAND);return choose(polite?2:4);});
            if(polite)then("visit 4, dinner",()->{
                for(int i=0;i<g.p.getInventory().getContainerSize();i++){var bowl=g.p.getInventory().getItem(i);if(bowl.is(LiteraryRegistry.STEW.get())){g.p.getInventory().setItem(i,ItemStack.EMPTY);bowl.copy().finishUsingItem(g.l(),g.p);g.p.getInventory().clearContent();return null;}}
                return "there is no stew";
            });
            beat(4,polite?"dinner eaten":"dinner refused");

            come(5);
            then("visit 5, the door is open",()->{var all=g.extra();return all.size()==1&&g.l().getBlockState(all.getFirst()).getValue(DoorBlock.OPEN)?null:"it is shut";});
            then("visit 5, after the youngest",()->{
                var a=g.one(LiteraryActor.FAMILY_CHILD);if(a==null)return "she is nowhere";if(a.getY()>g.extra().getFirst().getY()-2)return "she is not below: "+g.rel(a.blockPosition())+", the door is at "+g.rel(g.extra().getFirst());
                var why=to(a,2.6,"the youngest");if(why!=null)return why;return near(g.l(),g.ways().thereAndBack(),a.position(),a.getEyePosition(),2.6)==null?"nobody gets up again from her":null;
            });
            beat(5,"she is found");

            come(6);
            then("visit 6, another family",()->g.family().size()==4&&father()!=null&&father().phase()==1?null:"they are "+g.family().stream().map(a->a.role()+"/"+a.phase()).toList());
            then("visit 6, up to the father",()->to(father(),6,"the father"));
            then("visit 6, their photograph",()->{
                var all=find(g.l(),g.b,s->s.is(LiteraryRegistry.PROP.get())&&s.getValue(LiteraryPropBlock.KIND)==LiteraryPropBlock.Kind.PHOTO);if(all.size()!=1)return all.size()+" photographs";var at=all.getFirst();
                var why=to(at,4,"the photograph");if(why!=null)return why;use(at);NativeTestPlayers.flush(g.p);var heard=NativeTestPlayers.messages(g.p);
                if(heard.stream().noneMatch(line->line.endsWith("people in front of a house. It is this house.")||line.endsWith("The dust on the frame has not been touched.")))return "it is said of it: "+heard;
                return to(father(),6,"the father");
            });
            beat(6,"the other family seen");

            then("the weapon they have used most",()->{WeaponHistory.record(g.p,new ItemStack(Items.IRON_SWORD),5);return null;});
            come(7);
            then("visit 7, the one frame that is not locked",()->{
                var all=g.l().getEntitiesOfClass(ItemFrame.class,AABB.of(ground(g.b)),e->e.getTags().contains(LiteraryCopies.HEIRLOOM));if(all.size()!=1)return all.size()+" of it";var frame=all.getFirst();
                if(!g.l().getBlockState(frame.getPos().relative(frame.getDirection().getOpposite())).isSolid())return "it hangs on "+g.l().getBlockState(frame.getPos().relative(frame.getDirection().getOpposite()));
                var why=stand(near(g.l(),g.ways().reached(),frame.position(),frame.position().add(Vec3.atLowerCornerOf(frame.getDirection().getNormal()).scale(.1)),3.6),frame.position(),"nobody gets to it at "+g.rel(frame.getPos()));if(why!=null)return why;
                g.p.setItemInHand(InteractionHand.MAIN_HAND,ItemStack.EMPTY);NeoForge.EVENT_BUS.post(new PlayerInteractEvent.EntityInteract(g.p,InteractionHand.MAIN_HAND,frame));
                for(int i=0;i<g.p.getInventory().getContainerSize();i++){var s=g.p.getInventory().getItem(i);if(s.is(Items.IRON_SWORD)&&s.has(DataComponents.CUSTOM_DATA)&&s.get(DataComponents.CUSTOM_DATA).copyTag().getBoolean(WeaponHistory.COPY))return null;}
                return "it is not given to them";
            });
            beat(7,"the heirloom taken");

            come(8);
            then("visit 8, it is time to leave",()->g.own().flag("AskedToLeave")?null:"nobody asks them to");
            then("visit 8, up to the father",()->to(father(),3,"the father"));
            then("visit 8, the last word with him",()->{father().interact(g.p,InteractionHand.MAIN_HAND);return choose(polite?0:4);});
            then("visit 8, the welcome is over",()->g.own().flag("Ready")?null:"it is not");
        }
        /** Into one of the rooms of the tour. */
        private void room(String what,Supplier<BlockPos> at,String line,int bit){then("visit 2, "+what,()->to(at.get(),3.4,what));said(what,List.of(line),bit);}
        /** Somebody of the family who is seen from there says what they have to say of it. */
        private void said(String what,List<String> lines,int bit){
            then("visit 2, what they say of "+what,()->g.family().stream().filter(a->lines.stream().anyMatch(a.lastSaid()::startsWith)).anyMatch(a->clear(g.l(),g.p.getEyePosition(),a.getEyePosition()))&&(g.own().number("Tour")&bit)!=0?null:"whom they see there says "+g.family().stream().filter(a->clear(g.l(),g.p.getEyePosition(),a.getEyePosition())).map(LiteraryActor::lastSaid).toList());
        }
    }
    /** Whether there is anything in it over which one cooks. */
    private static boolean cooks(FamilyHomes.Home home){return BlockPos.betweenClosedStream(FamilyHomes.LOW,FamilyHomes.HIGH).map(home.blocks()::stateAt).anyMatch(s->s.is(Blocks.CRAFTING_TABLE)||s.getBlock() instanceof AbstractFurnaceBlock||s.getBlock() instanceof CampfireBlock||s.getBlock() instanceof AbstractCauldronBlock);}
    static void play(GameTestHelper h,LiteraryTests.Fixture f,List<Guest> guests){
        var plays=new ArrayList<Play>();
        h.startSequence().thenWaitUntil(()->allStand(h,f,guests)).thenExecute(()->{for(int i=0;i<guests.size();i++)plays.add(new Play(guests.get(i),i%2==0));})
            .thenWaitUntil(()->{plays.forEach(Play::tick);h.assertTrue(plays.stream().allMatch(Play::done),"they are still at it: "+plays.stream().filter(play->!play.done()).map(play->play.g.name()+" "+play.steps.peek().getKey()).limit(4).toList());})
            .thenExecute(()->{var stuck=plays.stream().filter(play->play.stuck!=null).map(play->play.g.name()+" "+play.stuck).toList();h.assertTrue(stuck.isEmpty(),"all eight visits can be had, but "+stuck.size()+" of "+plays.size()+" are stuck: "+stuck);}).thenIdle(1).thenSucceed();
    }
    /** From the knock to the last word, in every kind of home; one half of them eat what they are given and go when they are asked to, the others do neither. */
    @GameTest(template="empty",batch="family_visits",timeoutTicks=24000)
    public static void allEightVisitsCanBeHad(GameTestHelper h){var f=fixture(h);play(h,f,settle(f,all()));}
    @AfterBatch(batch="family_visits") public static void visitsDone(ServerLevel l){close();}

    // ------------------------------------------------------------------ what they are proud of
    /** What is different at a reader's home now: in which cell of the copy, counted from the place's base, and what is there since. */
    private record Since(int x,int y,int z,BlockState now){}
    private static List<Since> since(Block now,int... cells){var all=new ArrayList<Since>();for(int i=0;i<cells.length;i+=3)all.add(new Since(cells[i],cells[i+1],cells[i+2],now.defaultBlockState()));return all;}
    /** What one of them has to show on the second visit, and what they say of it. Nothing to look at where nothing has changed. */
    private record Shown(int role,String line,List<Since> what){}
    private static final int YOUNGEST=LiteraryActor.FAMILY_CHILD,MOTHER=LiteraryActor.FAMILY_MOTHER,FATHER=LiteraryActor.FAMILY_FATHER;
    /** Their home as it stands in their own world: as it was that night, as far as one sees from where the family shows it, but for this. */
    private static void athome(ServerLevel l,Guest g,int number,Iterable<Since> since){
        var bed=FamilyHomes.bed(number);var places=new ArrayList<>(List.of(BlockPos.ZERO,g.home.front()));if(g.home.kitchen()!=null)places.add(g.home.kitchen());
        for(var place:places)for(var at:BlockPos.betweenClosed(place.offset(-10,-2,-10),place.offset(10,5,10))){var s=g.home.blocks().stateAt(at);if(s!=null)l.setBlock(bed.offset(at),s,QUIET);}
        for(var one:since)l.setBlock(bed.offset(g.was(g.b.offset(one.x,one.y,one.z))),one.now,QUIET);
    }
    /** The cottage with one more door, in its east wall, and nothing but a furnace to cook at. */
    private static FamilyHomes.Home sideDoor(){
        var cottage=FamilyHomes.of(FamilyHomes.Kind.COTTAGE);var made=new RoomSnapshot.Builder(FamilyHomes.LOW,FamilyHomes.HIGH,Blocks.AIR.defaultBlockState());var door=Blocks.BIRCH_DOOR.defaultBlockState().setValue(DoorBlock.FACING,Direction.WEST);
        for(var at:BlockPos.betweenClosed(FamilyHomes.LOW,FamilyHomes.HIGH)){var was=cottage.blocks().stateAt(at);if(!was.isAir()&&!was.is(Blocks.CRAFTING_TABLE))made.set(at.immutable(),was,null);}
        made.set(new BlockPos(5,0,3),door,null);made.set(new BlockPos(5,1,3),door.setValue(DoorBlock.HALF,net.minecraft.world.level.block.state.properties.DoubleBlockHalf.UPPER),null);
        return new FamilyHomes.Home("SIDE",made.build(0,0,0),cottage.front(),cottage.out(),new BlockPos(-3,0,-5),cottage.known());
    }
    /**
     * A window has been walled up at home since that night, a wall taken out, a door, a table, or something stands where there was only floor: each of
     * the three is proud of that very thing, stands turned to it, and looks over at it as they tell of it. Where nothing has changed they say that.
     */
    @GameTest(template="empty",batch="family_pride",timeoutTicks=9600)
    public static void whatTheyAreProudOfIsWhatHasChangedAtHome(GameTestHelper h){
        var f=fixture(h);var cottage=FamilyHomes.of(FamilyHomes.Kind.COTTAGE);var upstairs=FamilyHomes.of(FamilyHomes.Kind.UPSTAIRS);var air=Blocks.AIR;var planks=Blocks.BIRCH_PLANKS;
        var guests=settle(f,List.of(cottage,cottage,upstairs,upstairs,cottage,cottage,FamilyHomes.of(FamilyHomes.Kind.MEADOW),sideDoor(),FamilyHomes.byChance(1),FamilyHomes.of(FamilyHomes.Kind.BARE),upstairs));var home=h.getLevel().getServer().overworld();
        var shown=List.of(
            List.of(new Shown(YOUNGEST,"This is our bedroom. We kept it the way it was.",List.of()),new Shown(MOTHER,"We are proud of the old kitchen. We have not changed it.",List.of()),new Shown(FATHER,"This was always our front door.",List.of())),
            List.of(new Shown(YOUNGEST,"This is our bedroom. We kept the window.",since(planks,-3,1,-24,-3,1,-23,-3,1,-22)),new Shown(MOTHER,"We are proud of that wall. We would never take it down.",since(air,-1,0,-29,-1,1,-29)),
                new Shown(FATHER,"This was always our front door. We never wanted another.",since(air,0,0,-18,0,1,-18))),
            List.of(new Shown(YOUNGEST,"This is our bedroom. We kept the old door.",since(air,-5,5,-27,-5,6,-27)),new Shown(MOTHER,"We are proud of the old kitchen. We never move anything.",since(air,-7,0,-19)),
                new Shown(FATHER,"This was always our front door. We never put anything there.",since(planks,3,0,-21,3,1,-21))),
            List.of(new Shown(YOUNGEST,"This is our bedroom. We kept that wall.",since(air,-8,5,-22,-8,6,-22)),new Shown(MOTHER,"We are proud of all this room. We would never fill it.",since(Blocks.BARREL,-6,0,-23)),
                new Shown(FATHER,"This was always our front door. That was always a wall.",since(Blocks.OAK_DOOR,2,0,-18,2,1,-18))),
            List.of(new Shown(YOUNGEST,"This is our bedroom. We kept everything where it was.",since(air,2,0,-23,2,0,-22)),new Shown(MOTHER,"We are proud of that window. We would never take it out.",since(planks,-3,1,-24)),
                new Shown(FATHER,"This was always our front door. That was always a window.",since(planks,3,1,-18,4,1,-18,5,1,-18))),
            List.of(new Shown(YOUNGEST,"This is our bedroom. There was never anything over there.",since(planks,4,0,-22)),new Shown(MOTHER,"We are proud of that door. We would never take it off.",since(air,5,0,-29,5,1,-29)),
                new Shown(FATHER,"This was always our front door. That has always stood there.",since(air,6,0,-19))),
            List.of(new Shown(YOUNGEST,"This is our bedroom. There was never anything over there.",since(Blocks.BARREL,-3,0,-16)),new Shown(MOTHER,"We are proud of the old kitchen. We have not changed it.",List.of()),new Shown(FATHER,"This was always our front door.",List.of())),
            List.of(new Shown(YOUNGEST,"This is our bedroom. We kept that wall.",since(Blocks.GLASS,7,1,-25)),new Shown(MOTHER,"We are proud of the old kitchen. We never move anything.",since(air,-1,0,-28)),
                new Shown(FATHER,"This was always our front door. That one was always there too.",since(air,7,0,-20,7,1,-20))),
            List.of(new Shown(YOUNGEST,"This is our bedroom. We kept it the way it was.",List.of()),new Shown(MOTHER,"We are proud of the old kitchen. We have not changed it.",List.of()),new Shown(FATHER,"This was always our front door.",List.of())),
            List.of(new Shown(YOUNGEST,"This is our bedroom. We kept it the way it was.",List.of()),new Shown(MOTHER,"There was no kitchen when we came. We eat standing up.",List.of()),new Shown(FATHER,"This was always our front door.",List.of())),
            List.of(new Shown(FATHER,"This was always our front door.",List.of())));
        // And what else is different there, which nobody has a word for: a hole in a wall that nobody goes through, a carpet, a shelf over one's head, what stands in the garden; in the second
        // home a bed that is gone and another window, where there is something to be prouder of; a tree in the open; and a wall that was opened in the copy too, so that one gets to the kitchen.
        var besides=Map.of(0,List.of(since(air,-3,2,-21),since(Blocks.RED_CARPET,2,0,-20),since(Blocks.BOOKSHELF,5,2,-25),since(Blocks.HAY_BLOCK,8,0,-23)),1,List.of(since(air,2,0,-23,2,0,-22),since(planks,3,1,-18)),6,List.of(since(air,5,0,-20,5,1,-20,5,2,-20)),8,List.of(since(air,1,2,-27,1,3,-27)));
        var turned=new HashMap<String,Float>();
        Runnable watch=()->{
            for(int i=0;i<guests.size();i++)for(var one:shown.get(i)){var a=guests.get(i).one(one.role);if(a!=null&&a.lastSaid().equals(one.line)&&a.saying())for(var what:one.what)turned.merge(i+"/"+one.role,away(a,guests.get(i).b.offset(what.x,what.y,what.z).getCenter()),Math::min);}
        };
        java.util.function.IntFunction<List<Guest>> by=role->java.util.stream.IntStream.range(0,guests.size()).filter(i->shown.get(i).stream().anyMatch(one->one.role==role)).mapToObj(guests::get).toList();
        java.util.function.BiConsumer<Integer,List<Guest>> up=(role,who)->who.forEach(g->{var a=g.one(role);h.assertTrue(a!=null,g.name()+": there is one of role "+role);var at=a.position();var spot=near(g.l(),g.ways().thereAndBack().stream().filter(s->s.distance(at.x,at.y,at.z)>1.2).toList(),at,a.getEyePosition(),3.4);h.assertTrue(spot!=null,g.name()+": one gets to role "+role);put(g.p,spot,a.getEyePosition());});
        java.util.function.IntConsumer told=role->{int bit=role==YOUNGEST?1:role==MOTHER?2:4;watch.run();h.assertTrue(by.apply(role).stream().allMatch(g->(g.own().number("Tour")&bit)!=0),"each of them has shown what they have to show: "+guests.stream().map(g->g.own().number("Tour")).toList());};
        h.startSequence().thenWaitUntil(()->allStand(h,f,guests)).thenWaitUntil(()->h.assertTrue(f.chunks.ticking(),"people turn there"))
            .thenExecute(()->{for(int i=0;i<guests.size();i++)athome(home,guests.get(i),i,java.util.stream.Stream.concat(shown.get(i).stream().flatMap(one->one.what.stream()),besides.getOrDefault(i,List.of()).stream().flatMap(List::stream)).toList());})
            .thenWaitUntil(()->h.assertTrue(java.util.stream.IntStream.range(0,guests.size()).noneMatch(i->io.github.knaitoe.theoldesthouse.house.Chunks.here(home,FamilyHomes.bed(i))),"nobody is at home any more, in any of them"))
            .thenExecute(()->guests.forEach(g->visit(g,2))).thenIdle(120)
            .thenExecute(()->{
                var wrong=new ArrayList<String>();
                for(int i=0;i<guests.size();i++)for(var one:shown.get(i))if(!one.what.isEmpty()){
                    var a=guests.get(i).one(one.role);var g=guests.get(i);if(a==null){wrong.add(i+": nobody of role "+one.role);continue;}
                    float off=(float)one.what.stream().mapToDouble(what->away(a,g.b.offset(what.x,what.y,what.z).getCenter())).min().orElseThrow();if(off>15)wrong.add(i+": role "+one.role+" stands "+Math.round(off)+" degrees off");
                }
                h.assertTrue(wrong.isEmpty(),"while nobody is with them they look at what they have to show: "+wrong);
            }).thenIdle(1)
            .thenExecute(()->up.accept(FATHER,by.apply(FATHER))).thenWaitUntil(()->told.accept(FATHER)).thenExecute(()->up.accept(YOUNGEST,by.apply(YOUNGEST))).thenWaitUntil(()->told.accept(YOUNGEST)).thenExecute(()->up.accept(MOTHER,by.apply(MOTHER))).thenWaitUntil(()->told.accept(MOTHER))
            .thenExecute(()->{
                var wrong=new ArrayList<String>();
                for(int i=0;i<guests.size();i++)for(var one:shown.get(i)){var a=guests.get(i).one(one.role);if(a==null||!a.lastSaid().equals(one.line))wrong.add(i+": role "+one.role+" says \""+(a==null?"":a.lastSaid())+"\" and not \""+one.line+"\"");}
                h.assertTrue(wrong.isEmpty(),"what they are proud of is what has changed at home: "+wrong);
            }).thenIdle(1)
            .thenWaitUntil(()->{watch.run();h.assertTrue(guests.stream().allMatch(g->g.family().stream().noneMatch(LiteraryActor::saying)),"they have said it");})
            .thenExecute(()->{
                var wrong=new ArrayList<String>();for(int i=0;i<guests.size();i++)for(var one:shown.get(i))if(!one.what.isEmpty()&&turned.getOrDefault(i+"/"+one.role,180F)>15)wrong.add(i+": role "+one.role+" was never nearer than "+turned.get(i+"/"+one.role)+" degrees");
                h.assertTrue(wrong.isEmpty(),"and they look over at it as they tell of it: "+wrong);
                // The last of them went before they had been upstairs, and walls up the window there before they come again.
                var g=guests.getLast();f.leave(g.p);home.setBlock(FamilyHomes.bed(guests.size()-1).offset(g.was(g.b.offset(-2,6,-18))),planks.defaultBlockState(),QUIET);arrive(g);up.accept(YOUNGEST,List.of(g));
            }).thenWaitUntil(()->{var a=guests.getLast().one(YOUNGEST);h.assertTrue(a!=null&&!a.lastSaid().isEmpty(),"whoever comes again is shown the rest");})
            .thenExecute(()->h.assertTrue(guests.getLast().one(YOUNGEST).lastSaid().equals("This is our bedroom. We kept the window."),"as it is at home by then: "+guests.getLast().one(YOUNGEST).lastSaid())).thenIdle(1).thenSucceed();
    }
    @AfterBatch(batch="family_pride") public static void prideDone(ServerLevel l){close();}

    // ------------------------------------------------------------------ the copy itself
    /** What it is at home, turned as the copy is, and with everything that runs on its own standing still. */
    private static BlockState still(BlockState s,Rotation by){
        var turned=s.rotate(by);if(turned==s&&s.hasProperty(HorizontalDirectionalBlock.FACING))turned=s.setValue(HorizontalDirectionalBlock.FACING,by.rotate(s.getValue(HorizontalDirectionalBlock.FACING)));return turned;
    }
    private static BlockState seen(ServerLevel l,BlockPos at){var s=l.getBlockState(at);return s.is(LiteraryRegistry.FROZEN.get())?LiteraryFrozenBlock.original(l,at):s;}
    /** What somebody would miss if it were gone from their own home. */
    private static boolean dear(BlockState s){
        return s.getBlock() instanceof EntityBlock||s.getBlock() instanceof BedBlock||s.getBlock() instanceof DoorBlock||s.is(Blocks.CRAFTING_TABLE)||s.is(Blocks.BOOKSHELF)||s.getBlock() instanceof AnvilBlock||s.is(Blocks.GLASS)||s.is(Blocks.GLASS_PANE);
    }
    /** Whatever has nothing left to hang on or to stand on: each block of the home is asked as the game asks it. */
    static List<String> onNothing(Guest g){
        var wrong=new ArrayList<String>();
        for(var cell:BlockPos.betweenClosed(FamilyHomes.LOW,FamilyHomes.HIGH)){var at=g.at(cell);if(at.getZ()>g.b.getZ()-8)continue;var s=g.l().getBlockState(at);if(!s.isAir()&&!s.canSurvive(g.l(),at))wrong.add(g.name()+": "+s+" at "+g.rel(at));}
        return wrong;
    }
    /** Block for block: only what is in the way of the story is changed, and none of the things in it are. */
    @GameTest(template="empty",batch="family_blocks",timeoutTicks=9600)
    public static void theCopyIsTheirHomeBlockForBlock(GameTestHelper h){
        var f=fixture(h);var guests=settle(f,all());
        h.startSequence().thenWaitUntil(()->allStand(h,f,guests)).thenExecute(()->{
            var wrong=new ArrayList<String>();
            for(var g:guests){
                int laid=0,other=0;String first="";
                for(var cell:BlockPos.betweenClosed(FamilyHomes.LOW,FamilyHomes.HIGH)){
                    var at=g.at(cell);if(at.getZ()>g.b.getZ()-8)continue;var was=still(g.home.blocks().stateAt(cell),g.laid.turn());if(was.isAir())continue;laid++;var is=seen(g.l(),at);
                    if(was.getBlock() instanceof TrapDoorBlock&&g.home.blocks().stateAt(cell.below()).getBlock() instanceof LadderBlock&&!(is.getBlock() instanceof TrapDoorBlock&&is.getValue(TrapDoorBlock.OPEN)))wrong.add(g.name()+": over the ladder at "+g.rel(at)+" there is "+is);
                    if(is.is(was.getBlock()))continue;
                    if(dear(was))wrong.add(g.name()+": the "+was.getBlock().getName().getString()+" at "+g.rel(at)+" is "+is);else if(other++==0)first=g.rel(at)+" was "+was+", is "+is;
                }
                if(laid<500)wrong.add(g.name()+": only "+laid+" blocks of it were laid");if(other>60)wrong.add(g.name()+": "+other+" blocks are others, as "+first);wrong.addAll(onNothing(g));
            }
            h.assertTrue(wrong.isEmpty(),"it is their home: "+wrong.stream().limit(8).toList());
        }).thenIdle(1).thenSucceed();
    }
    @AfterBatch(batch="family_blocks") public static void blocksDone(ServerLevel l){close();}

    private static Vec3 turned(Vec3 v,Rotation by){
        double x=v.x-.5,z=v.z-.5;return switch(by){case CLOCKWISE_90->new Vec3(.5-z,v.y,.5+x);case CLOCKWISE_180->new Vec3(.5-x,v.y,.5-z);case COUNTERCLOCKWISE_90->new Vec3(.5+z,v.y,.5-x);default->v;};
    }
    private static float round(Rotation by){return switch(by){case CLOCKWISE_90->90;case CLOCKWISE_180->180;case COUNTERCLOCKWISE_90->270;default->0;};}
    /** What lives in the big room: a clock on its west wall, a stand of armor and a sheep, all turned with it. */
    private static ListTag living(ServerLevel l,Rotation by){
        var all=new ListTag();
        var cell=new BlockPos(-12,2,4);var frame=new ItemFrame(l,cell.rotate(by),by.rotate(Direction.EAST));frame.setItem(new ItemStack(Items.CLOCK),false);
        var stand=EntityType.ARMOR_STAND.create(l);var on=turned(new Vec3(2.25,0,-2.5),by);stand.moveTo(on.x,on.y,on.z,30+round(by),0);
        var sheep=EntityType.SHEEP.create(l);on=turned(new Vec3(-2.75,0,-2.25),by);sheep.moveTo(on.x,on.y,on.z,100+round(by),0);sheep.setYBodyRot(sheep.getYRot());sheep.setYHeadRot(sheep.getYRot());
        for(var e:List.<Entity>of(frame,stand,sheep)){var tag=LiteraryCopies.captured(e);tag.putDouble("CopyX",e.getX());tag.putDouble("CopyY",e.getY());tag.putDouble("CopyZ",e.getZ());all.add(tag);}
        return all;
    }
    /**
     * One home, standing at home to each of the four sides. What a reader comes up to is the same every time: beds and doors have their other halves,
     * what hangs on a wall hangs on it, and the clock and the sheep are where they were.
     */
    @GameTest(template="empty",batch="family_turned",timeoutTicks=9600)
    public static void whicheverWayAHomeFacesItsCopyStandsTheSame(GameTestHelper h){
        var f=fixture(h);var ways=Rotation.values();var one=FamilyHomes.of(FamilyHomes.Kind.TROVE);var guests=settle(f,Arrays.stream(ways).map(one::turned).toList(),Arrays.stream(ways).map(by->living(f.out,by)).toList());
        h.startSequence().thenWaitUntil(()->allStand(h,f,guests)).thenExecute(()->{
            var first=guests.getFirst();var wrong=new ArrayList<String>();int looked=0;
            // What was taken down of a home reaches one block farther to the one side of its bed than to the other: only what all four have is asked for.
            BoundingBox all=null;for(var g:guests){var box=BoundingBox.fromCorners(g.at(FamilyHomes.LOW).subtract(g.b),g.at(FamilyHomes.HIGH).subtract(g.b));all=all==null?box:new BoundingBox(Math.max(all.minX(),box.minX()),Math.max(all.minY(),box.minY()),Math.max(all.minZ(),box.minZ()),Math.min(all.maxX(),box.maxX()),Math.min(all.maxY(),box.maxY()),Math.min(all.maxZ(),box.maxZ()));}
            for(var at:BlockPos.betweenClosed(new BlockPos(-34,-20,-75),new BlockPos(34,34,3))){
                if(at.getZ()<=-8?!all.isInside(at):Math.abs(at.getX())>3||at.getY()<-1||at.getY()>3)continue;
                var is=seen(f.out,first.b.offset(at));if(!is.isAir())looked++;
                for(int i=1;i<ways.length;i++){var other=seen(f.out,guests.get(i).b.offset(at));if(!other.equals(is))wrong.add(ways[i].getSerializedName()+" at "+at.toShortString()+": "+other+" for "+is);}
            }
            h.assertTrue(looked>4000&&wrong.isEmpty(),"of "+looked+" blocks "+wrong.size()+" stand otherwise when the home does: "+wrong.stream().limit(6).toList());
            for(var cell:BlockPos.betweenClosed(new BlockPos(-13,0,-13),new BlockPos(13,5,13))){var was=still(one.blocks().stateAt(cell),first.laid.turn());var is=seen(f.out,first.at(cell));if(is.getBlock() instanceof DoorBlock)is=is.setValue(DoorBlock.OPEN,false);if(!was.isAir()&&!is.equals(was))wrong.add(cell.toShortString()+": "+is+" for "+was);}
            h.assertTrue(wrong.isEmpty(),"and each block is as it was at home: "+wrong.stream().limit(6).toList());
            var lives=new ArrayList<List<String>>();for(var g:guests)lives.add(f.out.getEntities((Entity)null,AABB.of(ground(g.b)),e->e.getTags().contains(LiteraryCopies.PROJECTION)).stream().map(e->EntityType.getKey(e.getType()).getPath()+" "+Math.round((e.getX()-g.b.getX())*16)+","+Math.round((e.getY()-g.b.getY())*16)+","+Math.round((e.getZ()-g.b.getZ())*16)+" turned "+Math.floorMod(Math.round(e.getYRot()),360)).sorted().toList());
            h.assertTrue(lives.getFirst().size()==3&&lives.stream().allMatch(lives.getFirst()::equals),"what lives there stands the same as well: "+lives);
            for(var g:guests){var frame=f.out.getEntitiesOfClass(ItemFrame.class,AABB.of(ground(g.b))).getFirst();h.assertTrue(frame.survives(),g.name()+": the clock hangs on its wall");}
        }).thenIdle(1).thenSucceed();
    }
    @AfterBatch(batch="family_turned") public static void turnedDone(ServerLevel l){close();}

    /** Wherever they fall to in it there is a way up again, and there is no way out of it into the dark. */
    @GameTest(template="empty",batch="family_out",timeoutTicks=9600)
    public static void whoeverFallsInTheCopyClimbsOut(GameTestHelper h){
        var f=fixture(h);var guests=settle(f,all());
        h.startSequence().thenWaitUntil(()->allStand(h,f,guests)).thenExecute(()->{
            var wrong=new ArrayList<String>();for(var g:guests)wrong.addAll(noWayBack(g));h.assertTrue(wrong.isEmpty(),"nobody gets back from "+wrong);
            for(var g:guests)wrong.addAll(outOfIt(g));h.assertTrue(wrong.isEmpty(),"the copy is shut in on every side: "+wrong);
            for(var g:guests)wrong.addAll(noRail(g));h.assertTrue(wrong.isEmpty(),"nobody falls far from what was laid for their feet: "+wrong.size()+", as "+wrong.stream().limit(6).toList());
        }).thenIdle(1).thenSucceed();
    }
    @AfterBatch(batch="family_out") public static void outDone(ServerLevel l){close();}
    static List<String> noWayBack(Guest g){var back=g.ways().thereAndBack();var lost=g.ways().reached().stream().filter(s->!back.contains(s)).toList();return lost.isEmpty()?List.of():List.of(g.name()+": "+lost.size()+" of "+g.ways().reached().size()+" spots, as "+lost.getFirst().from(g.b));}
    /** From where on the House's own floor, laid over a drop, a step takes somebody further down than they would jump. */
    static List<String> noRail(Guest g){
        var wrong=new ArrayList<String>();
        for(var low:g.ways().reached())for(var edge:g.ways().before(low)){
            if(edge.y()-low.y()<=3||edge.x()==low.x()&&edge.z()==low.z())continue;var on=BlockPos.containing(edge.x(),edge.y()-.1,edge.z());var was=g.home.blocks().stateAt(g.was(on));
            if(g.l().getBlockState(on).is(Blocks.SMOOTH_STONE)&&(was==null||!was.is(Blocks.SMOOTH_STONE)))wrong.add(g.name()+": "+edge.from(g.b)+" to "+low.from(g.b));
        }
        return wrong;
    }
    /** Through the air and through whatever lets one look through, from the hall: how far it goes to either side, below and behind, and two blocks over all there is in that home. */
    static List<String> outOfIt(Guest g){
        var low=g.at(FamilyHomes.LOW);var high=g.at(FamilyHomes.HIGH);var box=BoundingBox.fromCorners(low,high);int top=box.minY();
        for(var cell:BlockPos.betweenClosed(FamilyHomes.LOW,FamilyHomes.HIGH)){var at=g.at(cell);if(at.getY()>top&&at.getZ()<=g.b.getZ()-8&&!g.home.blocks().stateAt(cell).isAir())top=at.getY();}
        box=new BoundingBox(Math.min(box.minX(),g.b.getX()-7)-1,box.minY()-1,box.minZ()-1,Math.max(box.maxX(),g.b.getX()+7)+1,top+2,g.b.getZ());
        var seen=new HashSet<BlockPos>();var next=new ArrayDeque<BlockPos>(List.of(g.b.offset(0,1,-3)));seen.add(next.peek());
        while(!next.isEmpty()){
            var at=next.poll();
            for(var side:Direction.values()){
                var to=at.relative(side);if(to.getY()>box.maxY()||!seen.add(to)||g.l().getBlockState(to).isSolidRender(g.l(),to))continue;if(to.getZ()>=g.b.getZ()&&Math.abs(to.getX()-g.b.getX())<=1)continue;
                if(!box.isInside(to))return List.of(g.name()+" at "+g.rel(to));next.add(to);
            }
        }
        return List.of();
    }

    /** Sand, gravel and water have nothing under them where the copy ends, and stay where they were all the same. */
    @GameTest(template="empty",batch="family_still",timeoutTicks=9600)
    public static void whatStoodStillAtHomeStandsStillInTheCopy(GameTestHelper h){
        var f=fixture(h);var guests=settle(f,List.of(FamilyHomes.of(FamilyHomes.Kind.ISLAND)));var g=guests.getFirst();
        h.startSequence().thenWaitUntil(()->allStand(h,f,guests)).thenExecute(()->arrive(g)).thenIdle(20).thenExecute(()->{
            // A hand on whatever opens beside it is enough to set such a thing going at home.
            var gate=g.at(new BlockPos(-6,1,-6));h.assertTrue(f.out.getBlockState(gate).is(Blocks.OAK_FENCE_GATE)&&f.out.getBlockState(g.at(new BlockPos(-6,1,-5))).is(Blocks.SAND),"the sand hangs beside the gate");
            g.p.moveTo(gate.getX()+.5,gate.getY()+1,gate.getZ()+.5);g.p.gameMode.useItemOn(g.p,f.out,ItemStack.EMPTY,InteractionHand.MAIN_HAND,new BlockHitResult(gate.getCenter(),Direction.UP,gate,false));h.assertTrue(f.out.getBlockState(gate).getValue(FenceGateBlock.OPEN),"the gate is opened");
        }).thenIdle(280).thenExecute(()->{
            int sand=0,water=0,gone=0,spilled=0;
            for(var cell:BlockPos.betweenClosed(FamilyHomes.LOW,FamilyHomes.HIGH)){
                var at=g.at(cell);if(at.getZ()>g.b.getZ()-8)continue;var was=g.home.blocks().stateAt(cell);var is=f.out.getBlockState(at);boolean one=was.is(Blocks.SAND);if(one)sand++;else if(was.is(Blocks.WATER))water++;else{if(!is.getFluidState().isEmpty())spilled++;continue;}
                if(!is.is(was.getBlock())&&is.getCollisionShape(f.out,at).isEmpty())gone++;
            }
            for(var at:BlockPos.betweenClosed(g.b.offset(-40,-34,-80),g.b.offset(40,40,12))){var was=g.home.blocks().stateAt(g.was(at));if((was==null||at.getZ()>g.b.getZ()-8)&&!f.out.getFluidState(at).isEmpty())spilled++;}
            h.assertTrue(sand>4000&&water>8000&&gone==0&&spilled==0,"of "+sand+" cells of sand and "+water+" of water "+gone+" are gone, and "+spilled+" are wet that never were");
        }).thenIdle(1).thenSucceed();
    }
    @AfterBatch(batch="family_still") public static void stillDone(ServerLevel l){close();}

    // ------------------------------------------------------------------ the door they never built
    /** Where there was only wall at home. Behind it a stair goes down and ends before another door, and nothing of theirs has to go for it. */
    @GameTest(template="empty",batch="family_extra",timeoutTicks=9600)
    public static void theExtraDoorIsWhereThereWasOnlyWall(GameTestHelper h){
        var f=fixture(h);var guests=settle(f,all());var rooms=new HashMap<Guest,Set<BlockPos>>();
        h.startSequence().thenWaitUntil(()->allStand(h,f,guests)).thenExecute(()->{
                var wrong=new ArrayList<String>();for(var g:guests){rooms.put(g,indoors(g));wrong.addAll(onNothing(g));}
                h.assertTrue(wrong.isEmpty(),"before there is such a door nothing leans on what comes with it: "+wrong);guests.forEach(g->visit(g,3));
            }).thenIdle(20)
            .thenExecute(()->{
                var wrong=new ArrayList<String>();
                for(var g:guests){
                    g.changed();var all=g.extra();if(all.size()!=1){wrong.add(g.name()+": "+all.size()+" of it");continue;}var at=all.getFirst();
                    if(!g.home.name().equals("MEADOW"))for(var half:List.of(at,at.above())){var was=g.home.blocks().stateAt(g.was(half));if(was==null||!was.isSolid()||dear(was))wrong.add(g.name()+": "+g.rel(half)+" was "+was);}
                    if(near(f.out,g.ways().thereAndBack(),at.getCenter(),at.getCenter(),4,at,at.above())==null)wrong.add(g.name()+": nobody gets to it at "+g.rel(at));
                    if(f.out.getBlockState(at).getValue(DoorBlock.OPEN))wrong.add(g.name()+": it is open");
                    var down=f.out.getBlockState(at).getValue(DoorBlock.FACING);if(roofed(g.home,BlockPos.ZERO)&&!rooms.get(g).contains(at.relative(down.getOpposite())))wrong.add(g.name()+": at "+g.rel(at)+" it is not in their house");
                    if(down==Direction.SOUTH)wrong.add(g.name()+": its stair is what one sees first, coming in, at "+g.rel(at));
                    if(!g.home.name().equals("ISLAND"))for(var side:List.of(down.getClockWise(),down.getCounterClockWise())){var earth=at.relative(down,6).relative(side,2).below(5);if(!f.out.getBlockState(earth).isSolid())wrong.add(g.name()+": its stair hangs in the air at "+g.rel(earth));}
                    if(g.ways().reached().stream().anyMatch(s->foot(s).equals(at.relative(down))))wrong.add(g.name()+": one walks round it and stands behind it at "+g.rel(at.relative(down)));
                }
                h.assertTrue(wrong.isEmpty(),"there is a door they never built: "+wrong);guests.forEach(g->{g.f.leave(g.p);visit(g,5);});
            }).thenIdle(20).thenExecute(()->{
                var wrong=new ArrayList<String>();
                for(var g:guests){
                    g.changed();var at=g.extra().getFirst();if(!f.out.getBlockState(at).getValue(DoorBlock.OPEN)){wrong.add(g.name()+": it is still shut");continue;}
                    var a=g.one(LiteraryActor.FAMILY_CHILD);if(a==null||a.getY()>at.getY()-3){wrong.add(g.name()+": she is not at the foot of a stair: "+(a==null?"nowhere":g.rel(a.blockPosition())));continue;}
                    var foot=near(f.out,g.ways().thereAndBack(),a.position(),a.getEyePosition(),2.6);if(foot==null)wrong.add(g.name()+": nobody goes down to her and comes back: "+g.rel(a.blockPosition()));
                    for(var cell:BlockPos.betweenClosed(FamilyHomes.LOW,FamilyHomes.HIGH)){var was=still(g.home.blocks().stateAt(cell),g.laid.turn());var to=g.at(cell);if(dear(was)&&to.getZ()<=g.b.getZ()-8&&!seen(f.out,to).is(was.getBlock()))wrong.add(g.name()+": gone for it is the "+was.getBlock().getName().getString()+" at "+g.rel(to));}
                    for(var cell:BlockPos.betweenClosed(at.offset(-10,-3,-10),at.offset(10,3,10))){
                        var was=g.home.blocks().stateAt(g.was(cell));var over=g.home.blocks().stateAt(g.was(cell.above()));
                        if(was!=null&&over!=null&&was.isSolid()&&over.isAir()&&f.out.getBlockState(cell).is(Blocks.LIGHT_GRAY_TERRACOTTA)&&f.out.getBlockState(cell.above()).isAir()&&!was.is(Blocks.LIGHT_GRAY_TERRACOTTA))wrong.add(g.name()+": the ground is gray at "+g.rel(cell));
                    }
                    var gone=new HashSet<>(rooms.get(g));gone.removeAll(indoors(g));if(gone.size()>2)wrong.add(g.name()+": "+gone.size()+" steps of their floors are gone for it, as "+g.rel(gone.iterator().next()));
                    wrong.addAll(noWayBack(g));wrong.addAll(onNothing(g));
                }
                h.assertTrue(wrong.isEmpty(),"and a stair behind it: "+wrong.stream().limit(8).toList());
            }).thenIdle(1).thenSucceed();
    }
    @AfterBatch(batch="family_extra") public static void extraDone(ServerLevel l){close();}
    /** Whether there is anything over a cell of their home. */
    private static boolean roofed(FamilyHomes.Home home,BlockPos cell){for(int y=cell.getY()+1;y<=FamilyHomes.HIGH.getY();y++){var s=home.blocks().stateAt(new BlockPos(cell.getX(),y,cell.getZ()));if(s!=null&&s.isSolid())return true;}return false;}
    private static BlockPos foot(OnFoot.Spot s){return BlockPos.containing(s.x(),s.y()+.49,s.z());}
    /**
     * Where one gets to from their bed without coming out under the sky, or under the eaves where a step to the side is under it; and if the bed
     * is behind a door, only what is.
     */
    private static Set<BlockPos> indoors(Guest g){
        var ways=g.ways();var bed=g.at(BlockPos.ZERO);var seen=new HashSet<OnFoot.Spot>();var next=new ArrayDeque<OnFoot.Spot>();var outside=new HashSet<OnFoot.Spot>();
        for(var s:ways.reached())if(foot(s).equals(g.b.offset(0,0,-3))&&outside.add(s))next.add(s);
        while(!next.isEmpty())for(var one:ways.before(next.poll()))if(!(g.l().getBlockState(foot(one)).getBlock() instanceof DoorBlock)&&outside.add(one))next.add(one);
        var beside=ways.thereAndBack().stream().filter(s->s.distance(bed.getX()+.5,bed.getY(),bed.getZ()+.5)<3&&clear(g.l(),eye(s),bed.getCenter(),bed)).toList();if(beside.stream().anyMatch(outside::contains))outside.clear();
        Predicate<OnFoot.Spot> in=s->{
            var at=g.was(foot(s));if(outside.contains(s)||!roofed(g.home,at))return false;
            for(var side:Direction.Plane.HORIZONTAL){var by=at.relative(side);var there=g.home.blocks().stateAt(by);if(there!=null&&!there.isSolid()&&!(there.getBlock() instanceof DoorBlock)&&!roofed(g.home,by))return false;}return true;
        };
        for(var s:beside)if(in.test(s)&&seen.add(s))next.add(s);
        while(!next.isEmpty())for(var one:ways.before(next.poll()))if(in.test(one)&&seen.add(one))next.add(one);
        var cells=new HashSet<BlockPos>();seen.forEach(s->cells.add(foot(s)));return cells;
    }
    /** On this visit, all those before it had. */
    static void visit(Guest g,int visit){var own=g.f.own(g.p,P);own.putInt("Visit",visit-1);own.putInt("Beat",visit-1);own.putBoolean("Knocked",true);own.putBoolean("Admitted",true);LiteraryVignettes.save(g.f.data(),g.p.getUUID(),P,own);arrive(g);}

    // ------------------------------------------------------------------ copies of older worlds
    /** A home as it was laid before 0.4.833: the way it stood in the world, with its back or its side to a gray walk; and how far to the north. */
    private static int laidBefore(ServerLevel l,BlockPos b,FamilyHomes.Home home){
        int offset=FamilyHomes.meta(home).getInt("SceneOffset");bare(l,b);
        for(var at:BlockPos.betweenClosed(FamilyHomes.LOW,FamilyHomes.HIGH)){var s=home.blocks().stateAt(at);if(!s.isAir())l.setBlock(b.offset(at.getX(),at.getY(),at.getZ()+offset),s,QUIET);}
        for(var at:BlockPos.betweenClosed(b.offset(-4,-1,-9),b.offset(4,-1,4)))l.setBlock(at,Blocks.SMOOTH_STONE.defaultBlockState(),QUIET);
        for(var at:BlockPos.betweenClosed(b.offset(-5,0,-9),b.offset(-5,3,4)))l.setBlock(at,Blocks.GRAY_TERRACOTTA.defaultBlockState(),QUIET);
        NovelRooms.door(l,b.offset(0,0,1),Direction.SOUTH,Blocks.DARK_OAK_DOOR,false);return offset;
    }
    /** Whatever another case has left there goes. */
    private static void bare(ServerLevel l,BlockPos b){
        for(var at:find(l,b,s->!s.isAir())){if(l.getBlockEntity(at) instanceof net.minecraft.world.Clearable held)held.clearContent();l.setBlock(at,Blocks.AIR.defaultBlockState(),QUIET);}
        l.getEntitiesOfClass(ItemEntity.class,AABB.of(ground(b))).forEach(Entity::discard);
    }
    private static boolean inTheHall(ServerPlayer p,BlockPos b){
        var at=p.position().subtract(b.getX()+.5,b.getY(),b.getZ());var under=p.blockPosition().below();
        return Math.abs(at.x)<2&&at.z<0&&at.z>-6.5&&at.y>=0&&at.y<1&&p.level().getBlockState(under).isFaceSturdy(p.level(),under,Direction.UP);
    }
    /**
     * It is laid again once, as soon as nobody is in it, and stands then as one that was never anything else. Nothing is left of the old one, neither
     * its family nor the frame whose weapon was taken; what a reader let lie in it lies in the hall.
     */
    @GameTest(template="empty",batch="family_before",timeoutTicks=9600)
    public static void aCopyOfAnOlderWorldIsLaidAgain(GameTestHelper h){
        var f=fixture(h);var out=f.out;var home=FamilyHomes.of(FamilyHomes.Kind.COTTAGE);var b=address(f,0);var guests=new ArrayList<Guest>();var old=new ArrayList<Entity>();var bed=new BlockPos[1];var mark=new BlockPos[1];
        h.startSequence().thenExecute(()->{f.chunks.hold(out,AABB.of(ground(b)));f.chunks.hold(out,AABB.of(ground(address(f,1))));}).thenWaitUntil(()->h.assertTrue(f.chunks.ready()&&SceneReady.notTicking(out,AABB.of(ground(b)))==null,"the ground is there"))
            .thenExecute(()->{
                bare(out,address(f,1));int offset=laidBefore(out,b,home);guests.addAll(settle(f,List.of(home,home),List.of(),1));var g=guests.getFirst();h.assertTrue(g.stands(),"it stands");bed[0]=g.at(BlockPos.ZERO);arrive(g);
                for(int role=LiteraryActor.FAMILY_FATHER;role<=LiteraryActor.FAMILY_CHILD;role++)old.add(LiteraryVignettes.actor(g.p,P,List.of("Father","Mother","Youngest").get(role-LiteraryActor.FAMILY_FATHER),role,new BlockPos(role-9,0,offset),true));
                out.setBlock(b.offset(2,1,offset+1),Blocks.OAK_PLANKS.defaultBlockState(),QUIET);var frame=new ItemFrame(out,b.offset(2,1,offset+2),Direction.SOUTH);frame.addTag(LiteraryCopies.HEIRLOOM);var stand=EntityType.ARMOR_STAND.create(out);stand.moveTo(b.getX()+.5,b.getY(),b.getZ()+offset+2.5,0,0);stand.addTag(LiteraryCopies.PROJECTION);
                for(var e:List.<Entity>of(frame,stand)){out.addFreshEntity(e);old.add(e);}
                out.addFreshEntity(new ItemEntity(out,b.getX()+1.5,b.getY()+.2,b.getZ()+offset+1.5,new ItemStack(Items.DIAMOND,3),0,0,0));
            }).thenIdle(220).thenExecute(()->{
                var g=guests.getFirst();h.assertTrue(LiteraryCopies.base(g.p.server,g.p.getUUID(),P)!=null&&out.getBlockState(bed[0]).is(Blocks.RED_BED)&&old.stream().noneMatch(Entity::isRemoved),"nothing is moved while somebody is in it");f.leave(g.p);
            }).thenWaitUntil(()->{allStand(h,f,guests);h.assertTrue(!guests.getFirst().at(BlockPos.ZERO).equals(bed[0]),"it is laid again once they have gone");})
            .thenExecute(()->{
                var g=guests.getFirst();var other=address(f,1);int looked=0;var wrong=new ArrayList<String>();
                for(var at:BlockPos.betweenClosed(ground(BlockPos.ZERO).minX(),-20,-90,ground(BlockPos.ZERO).maxX(),50,20)){var is=out.getBlockState(b.offset(at));var as=out.getBlockState(other.offset(at));if(!as.isAir())looked++;if(!is.equals(as))wrong.add(at.toShortString()+" is "+is+" for "+as);}
                h.assertTrue(looked>10000&&wrong.isEmpty(),"and stands as one laid today: "+wrong.size()+" others of "+looked+", as "+wrong.stream().limit(4).toList());
                h.assertTrue(old.stream().allMatch(Entity::isRemoved),"those who were in its walls have gone: "+old.stream().filter(e->!e.isRemoved()).toList());
                mark[0]=g.at(BlockPos.ZERO).above(2);out.setBlock(mark[0],Blocks.GOLD_BLOCK.defaultBlockState(),QUIET);
            }).thenIdle(60).thenExecute(()->{
                var lost=out.getEntitiesOfClass(ItemEntity.class,AABB.of(ground(b)));h.assertTrue(lost.size()==1&&lost.getFirst().getItem().getCount()==3&&lost.getFirst().getZ()>b.getZ()-6&&lost.getFirst().getY()>=b.getY()&&lost.getFirst().onGround(),"what lay in it lies in the hall: "+lost);
                h.assertTrue(out.getBlockState(mark[0]).is(Blocks.GOLD_BLOCK),"and it is not laid a third time");
                var g=guests.getFirst();WeaponHistory.record(g.p,new ItemStack(Items.IRON_SWORD),5);visit(g,7);
            }).thenIdle(20).thenExecute(()->{
                var g=guests.getFirst();var wrong=new ArrayList<>(beforeTheDoor(g));wrong.addAll(noWayBack(g));h.assertTrue(wrong.isEmpty(),"their own front door is before them: "+wrong);
                var frames=out.getEntitiesOfClass(ItemFrame.class,AABB.of(ground(b)),e->e.getTags().contains(LiteraryCopies.HEIRLOOM));h.assertTrue(frames.size()==1&&frames.getFirst().getItem().is(Items.IRON_SWORD),"and the weapon hangs there anew: "+frames);
                h.assertTrue(g.family().size()==4,"four of them live in it: "+g.family());
            }).thenIdle(1).thenSucceed();
    }
    @AfterBatch(batch="family_before") public static void beforeDone(ServerLevel l){close();}
    /**
     * Whoever left the game inside such a copy may have a wall where they stood, or nothing under them while it is laid again. Whenever they come
     * back they stand in the hall; and somebody who left the game in a copy that has not changed since is where they were.
     */
    @GameTest(template="empty",batch="family_back",timeoutTicks=9600)
    public static void whoeverLeftTheGameInAnOlderCopyComesBackInTheHall(GameTestHelper h){
        var f=fixture(h);var out=f.out;var home=FamilyHomes.of(FamilyHomes.Kind.COTTAGE);var guests=new ArrayList<Guest>();var back=new ServerPlayer[2];var spot=new Vec3[2];var bed=new BlockPos[2];var fell=new ArrayList<String>();var inBed=new Vec3[1];
        h.startSequence().thenExecute(()->{for(int i=0;i<2;i++)f.chunks.hold(out,AABB.of(ground(address(f,i))));}).thenWaitUntil(()->h.assertTrue(f.chunks.ready(),"the ground is there"))
            .thenExecute(()->{
                int offset=0;for(int i=0;i<2;i++)offset=laidBefore(out,address(f,i),home);guests.addAll(settle(f,List.of(home,home),List.of(),2));
                for(int i=0;i<2;i++){var g=guests.get(i);h.assertTrue(g.stands(),"it stands");bed[i]=g.at(BlockPos.ZERO);arrive(g);spot[i]=Vec3.atBottomCenterOf(address(f,i).offset(1,0,offset+1));g.p.teleportTo(out,spot[i].x,spot[i].y,spot[i].z,0,0);}
            }).thenIdle(10).thenExecute(()->guests.forEach(g->{NativeTestPlayers.remove(g.p);f.players.remove(g.p);}))
            .thenWaitUntil(()->h.assertTrue(LiteraryCopies.base(out.getServer(),guests.getFirst().p.getUUID(),P)==null,"the first is laid again"))
            .thenExecute(()->back[0]=returns(f,guests.getFirst(),spot[0])).thenIdle(1)
            .thenWaitUntil(()->{
                if(!inTheHall(back[0],address(f,0)))fell.add(back[0].position().subtract(Vec3.atLowerCornerOf(address(f,0))).toString());for(int i=0;i<2;i++)h.assertTrue(guests.get(i).stands()&&!guests.get(i).at(BlockPos.ZERO).equals(bed[i]),"both are laid again");
            }).thenExecute(()->{
                h.assertTrue(fell.isEmpty(),"whoever comes back while it is laid stands in the hall all the time, and not "+fell.size()+" times at "+fell.stream().limit(3).toList());
                // The second comes back to a wall, wherever it was they had stood.
                var b=address(f,1);var wall=BlockPos.betweenClosedStream(b.offset(-10,0,-40),b.offset(10,3,-12)).filter(at->out.getBlockState(at).isSolidRender(out,at)&&out.getBlockState(at.above()).isSolidRender(out,at.above())).findFirst().orElseThrow().immutable();back[1]=returns(f,guests.get(1),Vec3.atBottomCenterOf(wall));
            }).thenIdle(12).thenExecute(()->{
                for(int i=0;i<2;i++)h.assertTrue(inTheHall(back[i],address(f,i)),"whoever comes back stands in the hall: "+back[i].position().subtract(Vec3.atLowerCornerOf(address(f,i))));
                // From now on it is as they left it.
                var g=new Guest(f,back[1],home);h.assertTrue(g.stands(),"it stands");var by=g.ways().reached().stream().filter(s->s.distance(g.at(BlockPos.ZERO).getX()+.5,g.at(BlockPos.ZERO).getY(),g.at(BlockPos.ZERO).getZ()+.5)<3).findFirst().orElseThrow();
                inBed[0]=new Vec3(by.x()+.5,by.y(),by.z()+.5);back[1].teleportTo(out,inBed[0].x,inBed[0].y,inBed[0].z,0,0);
            }).thenIdle(10).thenExecute(()->{var g=new Guest(f,back[1],home);NativeTestPlayers.remove(back[1]);f.players.remove(back[1]);back[1]=returns(f,g,inBed[0]);}).thenIdle(12)
            .thenExecute(()->h.assertTrue(back[1].position().distanceTo(inBed[0])<.1,"and whoever left the game in it since is where they were: "+back[1].position()+" for "+inBed[0])).thenIdle(1).thenSucceed();
    }
    @AfterBatch(batch="family_back") public static void backDone(ServerLevel l){close();}
    /** Somebody who left the game comes back into it, and stands where they stood. */
    private static ServerPlayer returns(LiteraryTests.Fixture f,Guest g,Vec3 at){
        var p=NativeTestPlayers.survival(f.h,g.p.getGameProfile().getName(),g.p.getUUID());p.setNoGravity(true);f.players.add(p);p.teleportTo(f.out,at.x,at.y,at.z,0,0);p.hasChangedDimension();p.setDeltaMovement(Vec3.ZERO);return p;
    }

    // ------------------------------------------------------------------ whatever chance builds
    /** Hills and lakes, rooms of any size, holes and whatever stands about: homes nobody has thought of, and everything asked of the others is asked of them. */
    @GameTest(template="empty",batch="family_chance",timeoutTicks=24000)
    public static void whateverTheyBuiltTheStoryCanBePlayedInIt(GameTestHelper h){
        var f=fixture(h);var homes=new ArrayList<FamilyHomes.Home>();for(long n=1;n<=10;n++)homes.add(FamilyHomes.byChance(n));play(h,f,settle(f,homes));
    }
    @AfterBatch(batch="family_chance") public static void chanceDone(ServerLevel l){close();}
    @GameTest(template="empty",batch="family_chance_stands",timeoutTicks=9600)
    public static void whateverTheyBuiltItStandsAsItShould(GameTestHelper h){
        var f=fixture(h);var homes=new ArrayList<FamilyHomes.Home>();for(long n=11;n<=24;n++)homes.add(FamilyHomes.byChance(n));
        // Homes in which the father had stood outside before his own door.
        for(long n:new long[]{32,37,44})homes.add(FamilyHomes.byChance(n));var guests=settle(f,homes);
        h.startSequence().thenWaitUntil(()->allStand(h,f,guests)).thenExecute(()->guests.forEach(g->visit(g,2))).thenIdle(40).thenExecute(()->{
            var wrong=new ArrayList<String>();for(var g:guests){for(var why:beforeTheDoor(g))wrong.add(g.name()+": "+why);for(var why:atHome(g))wrong.add(g.name()+": "+why);wrong.addAll(noWayBack(g));wrong.addAll(outOfIt(g));wrong.addAll(onNothing(g));}
            h.assertTrue(wrong.isEmpty(),"of "+homes.size()+" homes "+wrong.size()+" things are not as they should be: "+wrong.stream().limit(6).toList());
        }).thenIdle(1).thenSucceed();
    }
    @AfterBatch(batch="family_chance_stands") public static void chanceStandsDone(ServerLevel l){close();}

    // ------------------------------------------------------------------ the day over it
    /** A reader's own screen has one gray noon over the family's house, whatever the hour is at home, and none over the old man's cabin. */
    @GameTest(template="empty",batch="family_day",timeoutTicks=200)
    public static void overTheFamilysHouseItIsAlwaysNoon(GameTestHelper h){
        var origin=new BlockPos(57000,80,57000);var wrong=new ArrayList<String>();
        for(var place:List.of(P,LabyrinthPlace.OLD_CABIN))for(int index:new int[]{0,3}){
            var home=LabyrinthPlaces.base(origin,place);var b=new BlockPos(home.getX()+4096+256*index,80,home.getZ());
            for(var at:place==P?List.of(b,b.offset(0,0,-30),b.offset(-60,5,-40),b.offset(60,-20,-70)):List.of(b,b.offset(0,0,-10))){int hour=SceneClock.at(origin,at,HouseDimensions.OUTSIDE);if(hour!=(place==P?4:0))wrong.add(place+" "+index+" at "+at.subtract(b).toShortString()+": "+hour);}
        }
        h.assertTrue(wrong.isEmpty(),"noon over the one and not over the other: "+wrong);h.succeed();
    }
}
