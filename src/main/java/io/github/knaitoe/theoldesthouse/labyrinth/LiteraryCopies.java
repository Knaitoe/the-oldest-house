package io.github.knaitoe.theoldesthouse.labyrinth;
import io.github.knaitoe.theoldesthouse.TheOldestHouse;
import io.github.knaitoe.theoldesthouse.house.*;
import java.util.*;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.CompletionException;
import javax.annotation.Nullable;
import net.minecraft.core.*;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.Registries;
import net.minecraft.nbt.*;
import net.minecraft.network.chat.Component;
import net.minecraft.server.*;
import net.minecraft.server.level.*;
import net.minecraft.world.*;
import net.minecraft.world.entity.*;
import net.minecraft.world.entity.decoration.*;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.*;
import net.minecraft.world.item.component.CustomData;
import net.minecraft.world.level.*;
import net.minecraft.world.level.block.*;
import net.minecraft.world.level.block.piston.PistonBaseBlock;
import net.minecraft.world.level.block.entity.*;
import net.minecraft.world.level.block.state.*;
import net.minecraft.world.level.block.state.properties.*;
import net.minecraft.world.level.levelgen.structure.BoundingBox;
import net.minecraft.world.level.saveddata.SavedData;
import net.minecraft.world.phys.*;
import net.neoforged.bus.api.*;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.player.PlayerInteractEvent;
import net.neoforged.neoforge.event.entity.player.AttackEntityEvent;
import net.neoforged.neoforge.event.entity.EntityJoinLevelEvent;
import net.neoforged.neoforge.event.entity.living.LivingDropsEvent;
/** Private frozen native homes. Capture and construction resume from saved cursors; originals never refill. */
@EventBusSubscriber(modid=TheOldestHouse.MOD_ID)
public final class LiteraryCopies extends SavedData {
    public static final String PROJECTION="LiteraryCopyProjection",HEIRLOOM="LiteraryCopyHeirloom";
    private static final int F=Block.UPDATE_CLIENTS|Block.UPDATE_KNOWN_SHAPE;
    private static final TicketType<String> CAPTURE_TICKET=TicketType.create(TheOldestHouse.MOD_ID+"_literary_capture",String::compareTo);
    private record CaptureLease(ServerLevel level,List<ChunkPos> chunks) {}
    private final Map<String,CaptureLease> captureLeases=new HashMap<>();
    private static LiteraryCopies leasedData;
    public static final Factory<LiteraryCopies> FACTORY=new Factory<>(LiteraryCopies::new,LiteraryCopies::load);
    private static final class Copy {
        final UUID reader;final LabyrinthPlace place;final int index;final BlockPos bed;final long day;RoomSnapshot snapshot;RoomSnapshot.Builder capture;int capturedColumns,buildCursor;boolean captured,built;CompoundTag meta=new CompoundTag();ListTag entities=new ListTag();
        /** The work on what stands round it, while it is under way; a server that stops in the middle of it lays the whole copy again. */
        @Nullable OldMansRoom room;
        /** The same for the house a family is to live in (0.4.833): what is being worked out beside the server's own thread, and what of it goes round the home. */
        @Nullable CompletableFuture<FamilyPlan> plan;@Nullable List<BlockPos> round;private boolean failed;
        private @Nullable FamilyHouse house;
        @Nullable FamilyHouse house(){if(house==null&&place==LabyrinthPlace.FAMILY_COPY)house=FamilyHouse.read(meta);return house;}
        Copy(UUID reader,LabyrinthPlace p,int index,BlockPos bed,long day){this.reader=reader;place=p;this.index=index;this.bed=bed.immutable();this.day=day;int half=p==LabyrinthPlace.FAMILY_COPY?32:8,below=p==LabyrinthPlace.FAMILY_COPY?16:8,height=p==LabyrinthPlace.FAMILY_COPY?48:24;capture=new RoomSnapshot.Builder(new BlockPos(-half,-below,-half),new BlockPos(half-1,height-below-1,half-1),Blocks.AIR.defaultBlockState());}
        int offset(){return meta.contains("SceneOffset")?meta.getInt("SceneOffset"):place==LabyrinthPlace.FAMILY_COPY?-34:-16;}
        String key(){return reader+"/"+place.id();}
    }
    private final Map<String,Copy> copies=new LinkedHashMap<>();private final Map<UUID,CompoundTag> readers=new LinkedHashMap<>();private int nextIndex;
    public static LiteraryCopies get(MinecraftServer s){return s.overworld().getDataStorage().computeIfAbsent(FACTORY,"the_oldest_house_literary_copies");}
    private Copy copy(UUID reader,LabyrinthPlace p){return copies.get(reader+"/"+p.id());}
    private static BlockPos address(MinecraftServer s,Copy c){var o=HouseSavedData.get(s).houseOrigin();if(o==null)return null;var b=LabyrinthPlaces.base(o,c.place);return b==null?null:new BlockPos(b.getX()+4096+c.index*256,80,b.getZ());}
    /**
     * 0.4.342: the door this reader has used most, which the House takes for their front door; null before any. Since the home bed
     * (HomeBed), it is the opening's own count: a door near their home, off any district's land, and never one anywhere else.
     */
    public static @Nullable BlockPos front(ServerPlayer p){
        var home=io.github.knaitoe.theoldesthouse.opening.HomeBed.of(p).orElse(null);if(home==null)return null;
        return io.github.knaitoe.theoldesthouse.opening.Doorsteps.mostUsedDoor(p.server.overworld(),io.github.knaitoe.theoldesthouse.opening.OpeningSequence.state(p),home,io.github.knaitoe.theoldesthouse.opening.OpeningConfig.DOORSTEP_SEARCH_RADIUS.getAsInt());
    }
    /** For the cases: whether a copy of {@code p} has been begun for this reader, and the nights in a home bed counted for them. */
    public static boolean begun(MinecraftServer s,UUID reader,LabyrinthPlace p){return get(s).copy(reader,p)!=null;}
    public static int nights(MinecraftServer s,UUID reader){var own=get(s).readers.get(reader);return own==null?0:own.getInt("Nights");}
    public static @Nullable BlockPos base(MinecraftServer s,UUID reader,LabyrinthPlace p){var c=get(s).copy(reader,p);return c==null||!c.built?null:address(s,c);}
    public static @Nullable LabyrinthPlace placeAt(MinecraftServer s,BlockPos at){for(var c:get(s).copies.values()){var b=address(s,c);if(b!=null&&c.built&&bounds(b,c).contains(Vec3.atCenterOf(at)))return c.place;}return null;}
    /** The family's house of this reader, once it is known how it stands. */
    static @Nullable FamilyHouse house(ServerPlayer p){var c=get(p.server).copy(p.getUUID(),LabyrinthPlace.FAMILY_COPY);return c==null?null:c.house();}
    /** What was taken of their home that night, and the bed in their own world from which it is counted. */
    static @Nullable RoomSnapshot taken(ServerPlayer p){var c=get(p.server).copy(p.getUUID(),LabyrinthPlace.FAMILY_COPY);return c==null?null:c.snapshot;}
    static @Nullable BlockPos bed(ServerPlayer p){var c=get(p.server).copy(p.getUUID(),LabyrinthPlace.FAMILY_COPY);return c==null?null:c.bed;}
    private static AABB bounds(BlockPos b,Copy c){
        var house=c.house();if(house!=null){var box=FamilyVisits.box(house,b).inflate(2);return new AABB(box.minX,box.minY,box.minZ,box.maxX,box.maxY,b.getZ()+10);}
        var min=c.snapshot==null?new BlockPos(-34,-17,-34):c.snapshot.min();var max=c.snapshot==null?new BlockPos(34,33,34):c.snapshot.max();return new AABB(b.getX()+min.getX()-3,b.getY()+min.getY()-3,b.getZ()+min.getZ()+c.offset()-3,b.getX()+max.getX()+4,b.getY()+max.getY()+4,b.getZ()+10);
    }
    /** Which copied home a spot lies in or hard by, by where the House stands alone ({@link #address}): all that a reader's own screen knows of it. */
    public static @Nullable LabyrinthPlace about(BlockPos origin,BlockPos at){
        for(var place:List.of(LabyrinthPlace.OLD_CABIN,LabyrinthPlace.FAMILY_COPY)){
            var b=LabyrinthPlaces.base(origin,place);if(b==null)continue;int along=at.getX()-b.getX()-4096+128,in=b.getZ()-at.getZ();
            if(along>=0&&Math.abs(Math.floorMod(along,256)-128)<=(place==LabyrinthPlace.FAMILY_COPY?72:48)&&in>=-16&&in<=96)return place;
        }
        return null;
    }
    public static boolean contains(MinecraftServer s,UUID reader,LabyrinthPlace place,Vec3 point){var c=get(s).copy(reader,place);var b=c==null?null:address(s,c);return c!=null&&c.built&&b!=null&&bounds(b,c).contains(point);}
    public static boolean protectedPosition(MinecraftServer s,BlockPos at){for(var c:get(s).copies.values()){var b=address(s,c);if(b!=null&&bounds(b,c).contains(Vec3.atCenterOf(at)))return true;}return false;}
    public static List<AABB> outdoorAreas(MinecraftServer server) {
        List<AABB> areas = new ArrayList<>();
        for (var copy : get(server).copies.values()) {
            var base = address(server, copy);
            if (copy.built && base != null) areas.add(bounds(base, copy));
        }
        return areas;
    }

    private static void markProjectionItem(ItemStack item){
        CustomData.update(DataComponents.CUSTOM_DATA,item,tag->{tag.remove(WeaponHistory.ORIGINAL);tag.putBoolean(WeaponHistory.COPY,true);});
    }

    /** Native equipment stays visible, but neither interaction packet can exchange it. */
    private static void freezeProjection(Entity entity) {
        entity.setInvulnerable(true);
        if (entity instanceof LivingEntity living) {
            for (var slot : EquipmentSlot.values()) {
                var item = living.getItemBySlot(slot);
                if (!item.isEmpty()) markProjectionItem(item);
            }
        }
        if (entity instanceof ItemFrame frame) {
            if (!frame.getItem().isEmpty()) markProjectionItem(frame.getItem());
            fixFrame(frame);
        }
        if (entity instanceof ArmorStand stand) {
            stand.setNoGravity(true);
            var tag = new CompoundTag();
            stand.saveWithoutId(tag);
            tag.putInt("DisabledSlots", 0x7fffffff);
            stand.readAdditionalSaveData(tag);
        }
    }

    @SubscribeEvent(priority=EventPriority.LOWEST)
    public static void repairProjection(EntityJoinLevelEvent event) {
        if (!event.isCanceled() && event.getLevel() instanceof ServerLevel
                && event.getEntity().getTags().contains(PROJECTION)) freezeProjection(event.getEntity());
    }

    @SubscribeEvent(priority=EventPriority.HIGHEST)
    public static void specificProjection(PlayerInteractEvent.EntityInteractSpecific event) {
        if (event.getTarget().getTags().contains(PROJECTION)) {
            event.setCanceled(true);
            event.setCancellationResult(InteractionResult.FAIL);
        }
    }

    @SubscribeEvent(priority=EventPriority.HIGHEST)
    public static void projectionAttack(AttackEntityEvent event) {
        if (event.getTarget().getTags().contains(PROJECTION)) event.setCanceled(true);
    }

    @SubscribeEvent(priority=EventPriority.HIGHEST)
    public static void projectionDrops(LivingDropsEvent event) {
        if (event.getEntity().getTags().contains(PROJECTION)) { event.getDrops().clear(); event.setCanceled(true); }
    }
    public static @Nullable LabyrinthData.Door prepareEntry(ServerPlayer p,LabyrinthPlace place){var c=get(p.server).copy(p.getUUID(),place);if(c==null||!c.built||place==LabyrinthPlace.FAMILY_COPY&&(c.house()==null||HouseCalendar.today(p.server)-c.day<14))return null;return LabyrinthData.get(p.server).door(c.key()+"/entry");}
    public static @Nullable LabyrinthData.Door entry(ServerPlayer p,LabyrinthPlace place){var c=get(p.server).copy(p.getUUID(),place);return c==null?null:LabyrinthData.get(p.server).door(c.key()+"/entry");}
    public static void tick(MinecraftServer server){var data=get(server);if(leasedData!=data){clearAll();leasedData=data;}var lab=LabyrinthData.get(server);for(var p:server.getPlayerList().getPlayers()){
            if(!LiteraryVignettes.participant(p))continue;var own=data.readers.computeIfAbsent(p.getUUID(),id->new CompoundTag());if(!own.getBoolean("HouseSeen")&&(HouseDimensions.isHouseDimension(p.level().dimension())||!lab.visited(p.getUUID()).isEmpty())){own.putBoolean("HouseSeen",true);data.setDirty();}
            // Only a night in their own bed (HomeBed) is copied or counted: a bed they were given, or one on a district's land, is not their home.
            if(!p.level().dimension().equals(Level.OVERWORLD)||!p.isSleeping()||p.getSleepingPos().isEmpty()||!io.github.knaitoe.theoldesthouse.opening.HomeBed.isHomeBed(p.serverLevel(),p.getSleepingPos().get()))continue;var bed=p.getSleepingPos().get();long day=HouseCalendar.today(server);boolean newNight=own.getLong("SleepDay")!=day+1;if(newNight){own.putLong("SleepDay",day+1);own.putInt("Nights",own.getInt("Nights")+1);data.setDirty();}
            if(data.copy(p.getUUID(),LabyrinthPlace.OLD_CABIN)==null){var c=new Copy(p.getUUID(),LabyrinthPlace.OLD_CABIN,data.nextIndex++,bed,day);data.copies.put(c.key(),c);data.setDirty();}
            var front=newNight&&own.getBoolean("HouseSeen")?front(p):null;
            if(newNight&&own.getBoolean("HouseSeen")&&(own.getInt("Nights")>=3||front!=null)&&hasHomeDoor(server.overworld(),bed)&&data.copy(p.getUUID(),LabyrinthPlace.FAMILY_COPY)==null){var c=new Copy(p.getUUID(),LabyrinthPlace.FAMILY_COPY,data.nextIndex++,bed,day);if(front!=null)c.meta.putLong("OriginalFront",front.asLong());data.copies.put(c.key(),c);data.setDirty();}
        }
        boolean again=false;int budget=2,buildBudget=4096;for(var c:data.copies.values()){
            if(!c.captured&&budget>0){int used=data.capture(server,c,budget);budget-=used;}
            if(c.captured&&!c.built&&buildBudget>0){int used=data.construct(server,c,buildBudget);buildBudget-=used;}
            if(c.built&&!c.meta.getBoolean("Cold0830"))data.cool(server,c);
            if(c.built&&!again&&(c.place==LabyrinthPlace.OLD_CABIN?!c.meta.getBoolean(OldMansRoom.SETTLED):c.house()==null&&!c.failed)){again=true;data.layAgain(server,c);}
            if(c.built){boolean ready=c.place==LabyrinthPlace.OLD_CABIN||c.house()!=null&&HouseCalendar.today(server)-c.day>=14;String key="literary_copy_"+c.reader+"_"+c.place.id();if(lab.isReady(key)!=ready)lab.setReady(key,ready);}
        }
        // A door opened by hand beside a pond in a copy would set the pond going.
        for(var p:server.getPlayerList().getPlayers())if(p.level().dimension().equals(HouseDimensions.OUTSIDE))for(var place:List.of(LabyrinthPlace.FAMILY_COPY,LabyrinthPlace.OLD_CABIN)){
            var c=data.copy(p.getUUID(),place);var b=c==null?null:address(server,c);if(b!=null&&c.built&&bounds(b,c).contains(p.position()))still(p.serverLevel(),bounds(b,c));
        }
    }
    /** A copy laid by a version before 0.4.830 may hold a working portal of that home (RoomSnapshot): put out once, the first time its ground is there. */
    private void cool(MinecraftServer s,Copy c){var b=address(s,c);var l=s.getLevel(HouseDimensions.OUTSIDE);var all=b==null||l==null?null:bounds(b,c);if(all==null||!Chunks.all(l,all))return;RoomSnapshot.cool(l,BoundingBox.fromCorners(BlockPos.containing(all.getMinPosition()),BlockPos.containing(all.getMaxPosition())));c.meta.putBoolean("Cold0830",true);setDirty();}
    private int capture(MinecraftServer s,Copy c,int budget){var l=s.overworld();int half=c.place==LabyrinthPlace.FAMILY_COPY?32:8,below=c.place==LabyrinthPlace.FAMILY_COPY?16:8,height=c.place==LabyrinthPlace.FAMILY_COPY?48:24;int size=half*2;int minX=c.bed.getX()-half,minZ=c.bed.getZ()-half;int cols=((minX+size-1)>>4)-(minX>>4)+1,rows=((minZ+size-1)>>4)-(minZ>>4)+1,total=cols*rows,used=0;
        // Entity sections become available after their block chunks. Keep the entire
        // bounded source loaded across capture ticks so earlier sections cannot unload
        // while the final section is still pending. Each copy owns a separate lease.
        if(!captureLeases.containsKey(c.key())){
            var chunks=new ArrayList<ChunkPos>();
            for(int x=minX>>4;x<=((minX+size-1)>>4);x++)for(int z=minZ>>4;z<=((minZ+size-1)>>4);z++){
                var chunk=new ChunkPos(x,z);l.getChunkSource().addRegionTicket(CAPTURE_TICKET,chunk,3,c.key());chunks.add(chunk);
            }
            captureLeases.put(c.key(),new CaptureLease(l,chunks));
        }
        while(c.capturedColumns<total&&used<budget){int cx=(minX>>4)+c.capturedColumns%cols,cz=(minZ>>4)+c.capturedColumns/cols;l.getChunk(cx,cz);for(int x=Math.max(minX,cx*16);x<Math.min(minX+size,cx*16+16);x++)for(int z=Math.max(minZ,cz*16);z<Math.min(minZ+size,cz*16+16);z++)for(int y=c.bed.getY()-below;y<c.bed.getY()+height-below;y++){
                var at=new BlockPos(x,y,z);var state=l.getBlockState(at);var be=l.getBlockEntity(at);CompoundTag tag=null;if(be instanceof SignBlockEntity||be instanceof BannerBlockEntity||be instanceof SkullBlockEntity)tag=be.saveWithFullMetadata(l.registryAccess());c.capture.set(at.subtract(c.bed),state,tag);
                // The capture's own bed, and the table and door nearest it; their front door, if it is in the box, before any nearer door.
                if(state.getBlock() instanceof DoorBlock&&state.getValue(DoorBlock.HALF)==DoubleBlockHalf.LOWER){boolean original=c.meta.contains("OriginalFront")&&c.meta.getLong("OriginalFront")==at.asLong();
                    if(original||!c.meta.getBoolean("FrontOriginal")&&nearer(c.meta,"Front",at.subtract(c.bed))){c.meta.putLong("Front",at.subtract(c.bed).asLong());c.meta.putString("FrontFacing",state.getValue(DoorBlock.FACING).getName());if(original)c.meta.putBoolean("FrontOriginal",true);}}
                if(state.getBlock() instanceof BedBlock&&nearer(c.meta,"Bedroom",at.subtract(c.bed)))c.meta.putLong("Bedroom",at.subtract(c.bed).asLong());if(state.is(Blocks.CRAFTING_TABLE)&&nearer(c.meta,"Kitchen",at.subtract(c.bed)))c.meta.putLong("Kitchen",at.subtract(c.bed).asLong());}
            c.capturedColumns++;used++;setDirty();}
        if(c.capturedColumns>=total){
            boolean entitiesReady=true;
            for(int x=minX>>4;x<=((minX+size-1)>>4);x++)for(int z=minZ>>4;z<=((minZ+size-1)>>4);z++){l.getChunk(x,z);entitiesReady&=l.areEntitiesLoaded(ChunkPos.asLong(x,z));}
            if(!entitiesReady)return used;
            c.snapshot=c.capture.build(s.overworld().getGameTime(),c.day,c.bed.asLong());c.captured=true;c.capture=null;var box=new AABB(Vec3.atLowerCornerOf(c.bed.offset(-half,-below,-half)),Vec3.atLowerCornerOf(c.bed.offset(half,height-below,half)));for(var e:l.getEntities((Entity)null,box,LiteraryCopies::captures)){if(c.entities.size()>=48)break;var tag=captured(e);if(tag!=null){tag.putDouble("CopyX",e.getX()-c.bed.getX());tag.putDouble("CopyY",e.getY()-c.bed.getY());tag.putDouble("CopyZ",e.getZ()-c.bed.getZ());c.entities.add(tag);}}releaseCapture(c.key());setDirty();}
        return used;
    }
    /**
     * What a copied home takes of what lives round its bed: its animals, frames and stands, and never a neighbour's own people
     * ({@link Neighbours#LEFT_ALONE}, docs/NEIGHBOURS.md R9).
     */
    public static boolean captures(Entity e){return (e instanceof TamableAnimal||e instanceof net.minecraft.world.entity.animal.Animal||e instanceof ItemFrame||e instanceof ArmorStand)&&!Neighbours.leftAlone(e);}
    /**
     * What a copied home keeps of one it takes: its saved data without its identity, owner, lead or riders, and without its NeoForge
     * data or attachments, the House's or a neighbour's, which are gameplay identity, as the mirror's projections carry none. Null if
     * it would not save.
     */
    @Nullable public static CompoundTag captured(Entity e){
        var tag=new CompoundTag();if(!e.save(tag))return null;
        for(String key:new String[]{"UUID","Owner",net.minecraft.world.entity.Leashable.LEASH_TAG,"Passengers","NeoForgeData",net.neoforged.neoforge.attachment.AttachmentHolder.ATTACHMENTS_NBT_KEY})tag.remove(key);
        return tag;
    }
    /** Whether {@code rel}, from the capture's bed, is nearer it than what {@code meta} holds under {@code key}, or nothing is held. */
    private static boolean nearer(CompoundTag meta,String key,BlockPos rel){return !meta.contains(key)||rel.distSqr(BlockPos.ZERO)<BlockPos.of(meta.getLong(key)).distSqr(BlockPos.ZERO);}
    private void releaseCapture(String key){
        var lease=captureLeases.remove(key);
        if(lease!=null)for(var chunk:lease.chunks)lease.level.getChunkSource().removeRegionTicket(CAPTURE_TICKET,chunk,3,key);
    }
    /** Runtime leases are recreated from saved cursors and never survive a store/server reset. */
    public static void clearAll(){
        if(leasedData!=null)for(var key:new ArrayList<>(leasedData.captureLeases.keySet()))leasedData.releaseCapture(key);
        leasedData=null;
    }
    public static int heldCaptureChunks(){return leasedData==null?0:leasedData.captureLeases.values().stream().mapToInt(lease->lease.chunks.size()).sum();}
    private static boolean hasHomeDoor(ServerLevel l,BlockPos bed){for(var at:BlockPos.betweenClosed(bed.offset(-24,-8,-24),bed.offset(24,8,24)))if(l.getBlockState(at).getBlock() instanceof DoorBlock)return true;return false;}
    static void fixFrame(ItemFrame frame){var t=new CompoundTag();frame.saveWithoutId(t);t.putBoolean("Fixed",true);frame.readAdditionalSaveData(t);frame.setInvulnerable(true);}
    private static BlockState freeze(BlockState s){if(s.hasProperty(BlockStateProperties.POWERED))s=s.setValue(BlockStateProperties.POWERED,false);if(s.hasProperty(BlockStateProperties.POWER))s=s.setValue(BlockStateProperties.POWER,0);if(s.hasProperty(BlockStateProperties.ENABLED))s=s.setValue(BlockStateProperties.ENABLED,false);if(s.hasProperty(BlockStateProperties.LIT)&&s.getBlock() instanceof RedstoneLampBlock)s=s.setValue(BlockStateProperties.LIT,false);return s;}
    /** Lays one block of a copy: what runs on its own is stopped, what was written on it is written on it again, and what it held is gone. */
    private static void lay(ServerLevel l,BlockPos at,BlockState state,@Nullable CompoundTag tag){
        boolean frozen=LiteraryFrozenBlock.freezes(state);l.setBlock(at,frozen?LiteraryRegistry.FROZEN.get().defaultBlockState():freeze(state),F);var be=l.getBlockEntity(at);
        if(frozen&&be instanceof LiteraryModelBlockEntity display){var nativeState=new CompoundTag();nativeState.put("FrozenState",NbtUtils.writeBlockState(state));display.display(nativeState);}
        if(!frozen&&tag!=null&&be!=null){tag=tag.copy();tag.putInt("x",at.getX());tag.putInt("y",at.getY());tag.putInt("z",at.getZ());be.loadWithComponents(tag,l.registryAccess());be.setChanged();}
        if(be instanceof net.minecraft.world.Container container)container.clearContent();
    }
    /** One of those who live in a copied home, or what hangs or stands in it, from the place's base; turned as the home is. */
    private static void live(ServerLevel l,BlockPos b,CompoundTag tag,Vec3 rel,Rotation turn,float degrees){
        tag.putUUID("UUID",UUID.randomUUID());var spot=rel.add(b.getX(),b.getY(),b.getZ());var target=BlockPos.containing(spot);
        // 0.4.826: read where it is to be, not where it was taken from: the game writes an error for a frame that hangs far from where it says it is.
        var place=new ListTag();for(double d:new double[]{spot.x,spot.y,spot.z})place.add(DoubleTag.valueOf(d));tag.put("Pos",place);if(tag.contains("TileX")){tag.putInt("TileX",target.getX());tag.putInt("TileY",target.getY());tag.putInt("TileZ",target.getZ());}
        if(turn!=Rotation.NONE){
            var looks=tag.getList("Rotation",Tag.TAG_FLOAT);if(looks.size()==2){var now=new ListTag();now.add(FloatTag.valueOf(looks.getFloat(0)+degrees));now.add(FloatTag.valueOf(looks.getFloat(1)));tag.put("Rotation",now);}
            if(tag.contains("Facing",Tag.TAG_BYTE)){
                var facing=Direction.from3DDataValue(tag.getByte("Facing"));tag.putByte("Facing",(byte)turn.rotate(facing).get3DDataValue());
                // On a floor or a ceiling it is the thing in the frame that turns, a map by quarters and all else by eighths.
                if(facing.getAxis().isVertical()){int quarters=(int)degrees/90*(tag.getCompound("Item").getString("id").equals("minecraft:filled_map")?1:2);tag.putByte("ItemRotation",(byte)Math.floorMod(tag.getByte("ItemRotation")+(facing==Direction.UP?quarters:-quarters),8));}
            }
        }
        var e=EntityType.loadEntityRecursive(tag,l,entity->entity);if(e==null)return;e.moveTo(spot.x,spot.y,spot.z,e.getYRot(),e.getXRot());e.addTag(PROJECTION);e.setInvulnerable(true);if(e instanceof Mob mob){mob.setNoAi(true);mob.setPersistenceRequired();}if(e instanceof TamableAnimal tame)tame.setOwnerUUID(null);
        if(e instanceof ItemFrame frame){var item=frame.getItem();if(WeaponHistory.weapon(item))markProjectionItem(item);frame.setItem(item,false);fixFrame(frame);}if(e instanceof ArmorStand stand){stand.setNoGravity(true);for(var slot:EquipmentSlot.values()){var item=stand.getItemBySlot(slot);if(WeaponHistory.weapon(item))markProjectionItem(item);}}
        freezeProjection(e);l.addFreshEntity(e);
    }
    private static Vec3 home(CompoundTag entity){return new Vec3(entity.getDouble("CopyX"),entity.getDouble("CopyY"),entity.getDouble("CopyZ"));}
    private int construct(MinecraftServer s,Copy c,int budget){var b=address(s,c);var l=s.getLevel(HouseDimensions.OUTSIDE);if(b==null||l==null)return 0;if(c.place==LabyrinthPlace.FAMILY_COPY)return family(s,l,b,c,budget);
        var min=c.snapshot.min();int offset=c.offset(),used=0;
        while(c.buildCursor<c.snapshot.blockCount()&&used<budget){var rel=c.snapshot.local(c.buildCursor++);lay(l,b.offset(rel).offset(0,0,offset),c.snapshot.stateAt(rel),c.snapshot.blockEntityAt(rel));used++;}
        still(l,AABB.encapsulatingFullBlocks(b.offset(min).offset(0,0,offset),b.offset(c.snapshot.max()).offset(0,0,offset)));setDirty();
        if(c.buildCursor>=c.snapshot.blockCount()){
            if(c.room==null)c.room=new OldMansRoom(l,b,c.meta);if(!c.room.work())return budget;c.room=null;
            for(int i=0;i<c.entities.size();i++){var tag=c.entities.getCompound(i).copy();live(l,b,tag,home(tag).add(0,0,offset),Rotation.NONE,0);}
            OldMansRoom.frames(l,bounds(b,c));entry(s,l,b,c);
        }return used;
    }
    /** The door in, the paper beside it and the ledger. */
    private void entry(MinecraftServer s,ServerLevel l,BlockPos b,Copy c){
        NovelRooms.door(l,b.offset(0,0,1),Direction.SOUTH,Blocks.DARK_OAK_DOOR,false);LiteraryRooms.paper(l,b,LiteraryRooms.source(c.place),LiteraryTexts.source(c.place),LiteraryRooms.holder(c.place));
        var end=LiteraryRooms.ending(c.place);if(c.place==LabyrinthPlace.FAMILY_COPY)NovelRooms.furniture(l,b.offset(end.below()),HouseholdFurnitureBlock.Kind.BEDSIDE_TABLE,Direction.EAST);LiteraryRooms.prop(l,b,end,LiteraryPropBlock.Kind.LEDGER,c.place==LabyrinthPlace.FAMILY_COPY?Direction.EAST:Direction.SOUTH);
        LabyrinthData.get(s).putDoor(new LabyrinthData.Door(c.key()+"/entry",HouseDimensions.OUTSIDE,b.offset(0,0,1),Direction.SOUTH,LabyrinthData.RETURN,false));c.built=true;setDirty();
    }

    // ------------------------------------------------------------------ 0.4.833: the family's house
    /** In the record of a copy that an older version laid: how much of it has been taken away. */
    private static final String SWEEP="Sweep0833";
    /**
     * How the house is to stand, worked out beside the server's own thread; null while it is not known yet. It takes seconds: on a thread of its own, or a
     * small machine would make no land meanwhile. A home that cannot be worked out is never dealt.
     */
    private static @Nullable FamilyPlan plan(Copy c){
        if(c.failed)return null;
        if(c.plan==null){
            var home=c.snapshot;var meta=c.meta.copy();var hung=new ArrayList<BlockPos>();for(int i=0;i<c.entities.size();i++)if(c.entities.getCompound(i).contains("TileX"))hung.add(BlockPos.containing(home(c.entities.getCompound(i))));
            c.plan=CompletableFuture.supplyAsync(()->new FamilyPlan(home,meta,hung),net.minecraft.Util.ioPool());
        }
        if(!c.plan.isDone())return null;
        try{return c.plan.join();}catch(CompletionException why){c.failed=true;c.plan=null;TheOldestHouse.LOGGER.error("The home that {} slept in cannot be made the family's",c.reader,why);return null;}
    }
    private int family(MinecraftServer s,ServerLevel l,BlockPos b,Copy c,int budget){
        var plan=plan(c);if(plan==null)return 0;if(c.meta.contains(SWEEP))return sweep(l,b,c,plan,budget);
        if(c.round==null){
            c.meta.put(FamilyHouse.KEY,plan.house.write());c.house=plan.house;c.buildCursor=0;setDirty();
            c.round=plan.paper.laid().keySet().stream().filter(at->plan.paper.own(at)==null).toList();
        }
        var all=bounds(b,c);if(s.getTickCount()%20==0)IndianLakeRooms.keepLoaded(l,b,all);if(!Chunks.all(l,all))return 0;
        var laid=plan.paper.laid();int most=c.round.size()+plan.home.blockCount(),used=0;
        while(c.buildCursor<most&&used<budget){
            int i=c.buildCursor++;used++;if(i<c.round.size()){lay(l,b.offset(c.round.get(i)),laid.get(c.round.get(i)),null);continue;}
            var rel=plan.home.local(i-c.round.size());var at=rel.offset(plan.house.shift());if(at.getZ()>FamilyPlan.END)continue;
            var other=laid.get(at);if(other!=null)lay(l,b.offset(at),other,null);else lay(l,b.offset(at),plan.home.stateAt(rel),plan.home.blockEntityAt(rel));
        }
        toTheHall(l,b,all);still(l,all);setDirty();if(c.buildCursor<most)return used;
        for(var at:laid.keySet())if(at.getZ()<=FamilyPlan.WALL)WayIn.unhang(Ground.of(l),b.offset(at));
        for(int i=0;i<c.entities.size();i++){
            var tag=c.entities.getCompound(i).copy();var rel=plan.house.of(home(tag));var at=BlockPos.containing(rel);var there=laid.get(at);
            if(at.getZ()<=FamilyPlan.END&&(there==null||there.isAir()))live(l,b,tag,rel,plan.house.turn(),plan.house.degrees());
        }
        OldMansRoom.frames(l,all);LabyrinthBuilder.entrance(l,b,FamilyPlan.GRAY,FamilyPlan.FLOOR,FamilyPlan.CEILING);
        var photo=plan.house.photo();var wall=b.offset(photo.at()).relative(photo.facing().getOpposite());if(!l.getBlockState(wall).isFaceSturdy(l,wall,photo.facing()))l.setBlock(wall,FamilyPlan.GRAY,F);
        LiteraryRooms.prop(l,b,photo.at(),LiteraryPropBlock.Kind.PHOTO,photo.facing());l.setBlock(b.offset(photo.at()),l.getBlockState(b.offset(photo.at())).setValue(LiteraryPropBlock.STAGE,1),F);
        for(var e:l.getEntitiesOfClass(net.minecraft.world.entity.item.ItemEntity.class,all))e.setNoGravity(false);
        c.meta.remove("SceneOffset");c.meta.putInt(FamilyVisits.LAID,c.meta.getInt(FamilyVisits.LAID)+1);c.plan=null;c.round=null;entry(s,l,b,c);still(l,all);return used;
    }
    /** Whoever is anywhere there while it is laid. */
    private static void toTheHall(ServerLevel l,BlockPos b,AABB all){
        for(var p:l.players()){
            if(p.getX()<all.minX||p.getX()>all.maxX||p.getZ()<all.minZ||p.getZ()>all.maxZ||p.getY()>all.maxY)continue;var at=p.position().subtract(b.getX()+.5,b.getY(),b.getZ());
            if(Math.abs(at.x)>2.5||at.y<0||at.y>3||at.z>0||at.z<FamilyPlan.WALL+1){p.stopRiding();p.teleportTo(l,b.getX()+.5,b.getY(),b.getZ()-2.5,180,0);p.resetFallDistance();}
        }
    }
    /**
     * A copy laid by an older version goes, with the walk to it: the home stands elsewhere now, and turned. Before any of it does the new hall stands,
     * for whoever comes into the game meanwhile; things that lie about come to lie in it.
     */
    private int sweep(ServerLevel l,BlockPos b,Copy c,FamilyPlan plan,int budget){
        var all=bounds(b,c);if(l.getServer().getTickCount()%20==0)IndianLakeRooms.keepLoaded(l,b,all);if(!Chunks.all(l,all))return 0;var laid=plan.paper.laid();
        int x=(int)all.minX,y=(int)all.minY,z=(int)all.minZ,wide=(int)all.maxX-x,deep=(int)all.maxZ-z,most=wide*deep*((int)all.maxY-y),i=c.meta.getInt(SWEEP),used=0;
        if(i==0)for(var one:laid.entrySet())if(one.getKey().getZ()>FamilyPlan.WALL){if(l.getBlockEntity(b.offset(one.getKey())) instanceof net.minecraft.world.Clearable held)held.clearContent();lay(l,b.offset(one.getKey()),one.getValue(),null);}
        toTheHall(l,b,all);
        for(var e:l.getEntitiesOfClass(net.minecraft.world.entity.item.ItemEntity.class,all)){e.setNoGravity(true);e.setDeltaMovement(Vec3.ZERO);e.moveTo(b.getX()+.5,b.getY()+.1,b.getZ()-1.5);}
        for(;i<most&&used<budget;i++,used++){
            var at=new BlockPos(x+i%wide,y+i/(wide*deep),z+i/wide%deep);if(at.getZ()>b.getZ()+FamilyPlan.WALL&&laid.containsKey(at.subtract(b))||l.getBlockState(at).isAir())continue;
            if(l.getBlockEntity(at) instanceof net.minecraft.world.Clearable held)held.clearContent();l.setBlock(at,Blocks.AIR.defaultBlockState(),F);
        }
        still(l,all);if(i<most)c.meta.putInt(SWEEP,i);else c.meta.remove(SWEEP);setDirty();return used;
    }
    /**
     * 0.4.832: what is copied stands still, as it was that night. Sand, gravel and water have nothing under them or beside them where the
     * copy ends: left to the game's own clock a beach or a desert under a home ran out into the void within a minute.
     */
    public static void still(ServerLevel l,AABB all){var box=BoundingBox.fromCorners(BlockPos.containing(all.getMinPosition()),BlockPos.containing(all.getMaxPosition()));l.getBlockTicks().clearArea(box);l.getFluidTicks().clearArea(box);}
    /** Whether all the ground of a box is there, and whoever stands on it. */
    static boolean whole(ServerLevel l,AABB all){
        if(!Chunks.all(l,all))return false;
        for(int x=net.minecraft.util.Mth.floor(all.minX)>>4;x<=net.minecraft.util.Mth.floor(all.maxX)>>4;x++)for(int z=net.minecraft.util.Mth.floor(all.minZ)>>4;z<=net.minecraft.util.Mth.floor(all.maxZ)>>4;z++)if(!l.areEntitiesLoaded(ChunkPos.asLong(x,z)))return false;
        return true;
    }
    /**
     * An old man's cabin laid by a version before 0.4.832 may have no way in, its lamp in the rock and its sand gone; and a family's house laid
     * before 0.4.833 may have the family in its walls and its front door out of reach. They are laid again once, one at a time, as soon as the
     * ground is there and nobody is in them.
     */
    private void layAgain(MinecraftServer s,Copy c){
        var b=address(s,c);var l=s.getLevel(HouseDimensions.OUTSIDE);if(b==null||l==null)return;boolean family=c.place==LabyrinthPlace.FAMILY_COPY;
        var plan=family?plan(c):null;if(family&&plan==null)return;var all=family?bounds(b,c).minmax(FamilyVisits.box(plan.house,b)):bounds(b,c);
        if(s.getTickCount()%100==0)IndianLakeRooms.keepLoaded(l,b,all);
        for(var p:l.players())if(all.contains(p.position()))return;
        if(!whole(l,all))return;
        for(var e:l.getEntities((Entity)null,all,e->e.getTags().contains(PROJECTION)||family&&(e.getTags().contains(HEIRLOOM)||e instanceof LiteraryActor a&&a.scene().equals(c.place.id()))))e.discard();
        if(family){LiteraryVignettes.forget(LabyrinthData.get(s),c.place,c.reader,FamilyVisits.PEOPLE);for(var key:List.of("Extra","StairMade","Heirloom"))c.meta.remove(key);c.meta.putInt(SWEEP,0);}
        c.buildCursor=0;c.built=false;setDirty();
    }
    /** Another name every visit. It is set as they come in; he says it once he has them before him ({@link #sceneTick}): his ground may not be there yet. */
    private static final String[] NAMES={"Elias","Samuel","Joseph","Daniel","Thomas","Isaac","Jonah","Arthur"};
    public static void arrived(ServerPlayer p,LabyrinthPlace place){
        var c=get(p.server).copy(p.getUUID(),place);if(c==null||!c.built)return;
        var d=LabyrinthData.get(p.server);var own=LiteraryVignettes.personal(d,p.getUUID(),place);if(place==LabyrinthPlace.FAMILY_COPY)FamilyVisits.arrived(own,c.meta);else own.putString("Name",NAMES[Math.floorMod(own.getInt("Visit")-1,NAMES.length)]);LiteraryVignettes.save(d,p.getUUID(),place,own);
    }
    /** The old man, in his place: a cabin that was laid again has him elsewhere than where he used to stand. Null while his ground is still coming in. */
    private static @Nullable LiteraryActor oldMan(ServerPlayer p,Copy c){
        var at=OldMansRoom.man(c.meta);var man=LiteraryVignettes.actor(p,LabyrinthPlace.OLD_CABIN,"OldMan",LiteraryActor.OLD_MAN,at,true);
        if(man!=null){var spot=Vec3.atBottomCenterOf(address(p.server,c).offset(at));if(man.distanceToSqr(spot)>.01)man.moveTo(spot.x,spot.y,spot.z,man.getYRot(),0);}
        return man;
    }
    public static void knock(ServerPlayer p,BlockPos at){
        var c=get(p.server).copy(p.getUUID(),LabyrinthPlace.FAMILY_COPY);if(c==null||!c.built||c.house()==null||!LiteraryVignettes.inside(p,LabyrinthPlace.FAMILY_COPY))return;
        var d=LabyrinthData.get(p.server);var own=LiteraryVignettes.personal(d,p.getUUID(),LabyrinthPlace.FAMILY_COPY);FamilyVisits.knock(p,own,address(p.server,c),c.house(),c.meta,at);LiteraryVignettes.save(d,p.getUUID(),LabyrinthPlace.FAMILY_COPY,own);
    }
    public static boolean click(ServerPlayer p,LabyrinthPlace place,BlockPos at,CompoundTag own){
        var c=get(p.server).copy(p.getUUID(),place);return c!=null&&c.house()!=null&&FamilyVisits.click(p,own,address(p.server,c),c.house(),c.meta,at);
    }
    public static void talk(ServerPlayer p,LabyrinthPlace place,@Nullable LiteraryActor a,CompoundTag own){if(a==null)return;if(place==LabyrinthPlace.OLD_CABIN){var favorite=WeaponHistory.favorite(p);var hand=p.getMainHandItem();String words=hand.isEmpty()?"Bring the weapon that remembers the most of you.":WeaponHistory.wounds(hand,favorite)?"This one is the original. It has been with you.":hand.has(DataComponents.CUSTOM_DATA)&&hand.get(DataComponents.CUSTOM_DATA).copyTag().getBoolean(WeaponHistory.COPY)?"This one is the House's copy. It has no days in it.":"That weapon is real, but it is not the one I am waiting for.";a.say(words);p.displayClientMessage(Component.literal(words),false);return;}
        FamilyVisits.talk(p,own,a);
    }
    public static void sceneTick(ServerPlayer p,LabyrinthPlace place,CompoundTag own){var c=get(p.server).copy(p.getUUID(),place);if(c==null)return;var b=address(p.server,c);if(place==LabyrinthPlace.OLD_CABIN){
            var man=oldMan(p,c);if(man==null)return;int visit=own.getInt("Visit");
            if(own.getInt("Met0832")!=visit&&p.distanceToSqr(man)<=36&&man.hasLineOfSight(p)){own.putInt("Met0832",visit);own.putInt("Beat",visit);man.say("My name is "+own.getString("Name")+". This was your room once.");}
            if(c.meta.getBoolean(OldMansRoom.SETTLED)&&own.getInt("Present")%30==0){String code=morse(own.getString("Name"));int i=own.getInt("Present")/30%(code.length()+8);BuildBlocks.set(p.serverLevel(),b.offset(OldMansRoom.lamp(c.meta)),ManorBlock.of(ManorBlock.Kind.SIGNAL_LAMP,Direction.NORTH,i<code.length()&&code.charAt(i)!=' '?1:0),F);}return;}
        if(c.house()!=null)FamilyVisits.tick(p,own,b,c.house(),c.meta);
    }
    @SubscribeEvent(priority=EventPriority.LOWEST) public static void latches(PlayerInteractEvent.RightClickBlock e){if(e.isCanceled()||!(e.getEntity() instanceof ServerPlayer p)||!e.getLevel().dimension().equals(HouseDimensions.OUTSIDE)||!protectedPosition(p.server,e.getPos()))return;if(e.getLevel().getBlockEntity(e.getPos()) instanceof net.minecraft.world.Container||e.getLevel().getBlockState(e.getPos()).is(Blocks.ENDER_CHEST)){e.setCanceled(true);e.setCancellationResult(net.minecraft.world.InteractionResult.FAIL);p.displayClientMessage(Component.literal("The compartment is empty. The latch will not move."),true);}}
    @SubscribeEvent(priority=EventPriority.LOWEST) public static void frame(PlayerInteractEvent.EntityInteract e){
        if(e.isCanceled()||!(e.getEntity() instanceof ServerPlayer p)||!(e.getTarget() instanceof ItemFrame frame))return;if(frame.getTags().contains(PROJECTION)){e.setCanceled(true);return;}
        if(!frame.getTags().contains(HEIRLOOM)||e.getHand()!=InteractionHand.MAIN_HAND||!LiteraryVignettes.inside(p,LabyrinthPlace.FAMILY_COPY)||!frame.getPersistentData().hasUUID("Reader")||!frame.getPersistentData().getUUID("Reader").equals(p.getUUID())||p.distanceToSqr(frame)>36)return;
        if(FamilyVisits.take(p,frame)){e.setCanceled(true);e.setCancellationResult(InteractionResult.SUCCESS);}
    }
    @SubscribeEvent(priority=EventPriority.LOWEST) public static void projections(PlayerInteractEvent.EntityInteract e){if(e.getTarget().getTags().contains(PROJECTION))e.setCanceled(true);}
    @SubscribeEvent(priority=EventPriority.LOWEST) public static void containers(PlayerInteractEvent.RightClickBlock e){if(e.isCanceled()||!(e.getEntity() instanceof ServerPlayer p))return;if(!p.level().dimension().equals(HouseDimensions.OUTSIDE)||!protectedPosition(p.server,e.getPos()))return;var be=p.serverLevel().getBlockEntity(e.getPos());if(be instanceof net.minecraft.world.Container&&!(be instanceof LecternBlockEntity)){e.setCanceled(true);p.displayClientMessage(Component.literal("The copy is locked and empty."),true);}}
    /** One part a visit, each bought by answering that visit's whole name; the third readies the account (0.4.105). */
    public static final String[] STORY={
        "You waited for the whole name. It is only today's. The House never had the one I came in with.",
        "I went down your stairs once with the sword I had used for years. I had taken it down from the wall of a kitchen that looked like mine. Every nick was where it should be.",
        "It was the House's. The beast did not even turn around for it. When I came out of the cell there was no door left for me, so the House lends me rooms like this one. Look at what you carry before you go down."};
    /** The old man's answer to a name typed in his cabin, or null when it is not today's name. */
    public static @Nullable String answer(CompoundTag own,String text){if(!own.getString("Name").equalsIgnoreCase(text.trim()))return null;own.putBoolean("MorseAnswered",true);int told=own.getInt("Told0506");
        if(told>=STORY.length||own.getInt("AnsweredVisit0506")==own.getInt("Visit"))return "You waited for the whole name. Most people bring only the first letter.";
        own.putInt("Told0506",told+1);own.putInt("AnsweredVisit0506",own.getInt("Visit"));return STORY[told];}
    public static void nameSpoken(ServerPlayer p,String text){var d=LabyrinthData.get(p.server);var own=LiteraryVignettes.personal(d,p.getUUID(),LabyrinthPlace.OLD_CABIN);int before=own.getInt("Told0506");String words=answer(own,text);if(words==null)return;own.putInt("Beat",Math.max(own.getInt("Beat"),own.getInt("Visit")));var c=get(p.server).copy(p.getUUID(),LabyrinthPlace.OLD_CABIN);var a=c==null?null:oldMan(p,c);if(a!=null&&own.getInt("Told0506")==before)a.say(words);p.displayClientMessage(Component.literal(words),false);if(before<STORY.length&&own.getInt("Told0506")==STORY.length)LiteraryVignettes.ready(p,LabyrinthPlace.OLD_CABIN,own,"heard_how_he_came_to_sit_here");LiteraryVignettes.save(d,p.getUUID(),LabyrinthPlace.OLD_CABIN,own);}
    private static String morse(String word){String[] code={".-","-...","-.-.","-..",".","..-.","--.","....","..",".---","-.-",".-..","--","-.","---",".--.","--.-",".-.","...","-","..-","...-",".--","-..-","-.--","--.."};var out=new StringBuilder();for(char c:word.toLowerCase(java.util.Locale.ROOT).toCharArray())if(c>='a'&&c<='z'){for(char pulse:code[c-'a'].toCharArray())out.append(pulse=='.'?"x ":"xxx ");out.append("  ");}return out.toString();}
    @Override public CompoundTag save(CompoundTag t,HolderLookup.Provider r){var list=new ListTag();for(var c:copies.values()){var s=new CompoundTag();s.putUUID("Reader",c.reader);s.putString("Place",c.place.id());s.putInt("Index",c.index);s.putLong("Bed",c.bed.asLong());s.putLong("Day",c.day);s.putInt("CaptureCursor",c.capturedColumns);s.putInt("BuildCursor",c.buildCursor);s.putBoolean("Captured",c.captured);s.putBoolean("Built",c.built);s.put("Snapshot",c.snapshot!=null?c.snapshot.save():c.capture.build(0,c.day,c.bed.asLong()).save());s.put("Meta",c.meta);s.put("Entities",c.entities);list.add(s);}t.put("Copies",list);t.putInt("NextIndex",nextIndex);var people=new ListTag();readers.forEach((id,state)->{var own=state.copy();own.putUUID("Reader",id);people.add(own);});t.put("Readers",people);return t;}
    public static LiteraryCopies load(CompoundTag t,HolderLookup.Provider r){var d=new LiteraryCopies();d.nextIndex=t.getInt("NextIndex");var list=t.getList("Copies",Tag.TAG_COMPOUND);for(int i=0;i<list.size();i++){var s=list.getCompound(i);var p=LabyrinthPlace.byId(s.getString("Place"));if(p!=LabyrinthPlace.FAMILY_COPY&&p!=LabyrinthPlace.OLD_CABIN)continue;var c=new Copy(s.getUUID("Reader"),p,s.getInt("Index"),BlockPos.of(s.getLong("Bed")),s.getLong("Day"));c.capturedColumns=s.getInt("CaptureCursor");c.buildCursor=s.getInt("BuildCursor");c.captured=s.getBoolean("Captured");c.built=s.getBoolean("Built");boolean begun=!c.built&&c.buildCursor>0;if(!c.built)c.buildCursor=0;c.snapshot=RoomSnapshot.load(s.getCompound("Snapshot"),r.lookupOrThrow(Registries.BLOCK));if(c.snapshot==null)continue;if(!c.captured){for(var pos:BlockPos.betweenClosed(c.snapshot.min(),c.snapshot.max()))c.capture.set(pos,c.snapshot.stateAt(pos),c.snapshot.blockEntityAt(pos));c.snapshot=null;}else c.capture=null;c.meta=s.getCompound("Meta").copy();if(begun&&p==LabyrinthPlace.FAMILY_COPY&&c.house()==null&&!c.meta.contains(SWEEP))c.meta.putInt(SWEEP,0);c.entities=s.getList("Entities",Tag.TAG_COMPOUND).copy();d.copies.put(c.key(),c);}var people=t.getList("Readers",Tag.TAG_COMPOUND);for(int i=0;i<people.size();i++){var own=people.getCompound(i);if(own.hasUUID("Reader"))d.readers.put(own.getUUID("Reader"),own.copy());}return d;}
}
