package io.github.knaitoe.theoldesthouse.labyrinth;

import io.github.knaitoe.theoldesthouse.house.Chunks;
import io.github.knaitoe.theoldesthouse.house.HouseBlocks;
import io.github.knaitoe.theoldesthouse.house.HouseDimensions;
import io.github.knaitoe.theoldesthouse.house.HouseSavedData;
import io.github.knaitoe.theoldesthouse.house.HouseWatchers;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.Tag;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.DoorBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.levelgen.structure.BoundingBox;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.entity.player.PlayerInteractEvent;
import net.neoforged.neoforge.event.tick.PlayerTickEvent;

/** Saved, finite, ordinary navigation tools. The House tampers only where nobody can see. */
public final class NavigationAids {
    private static final String STATE="navigation_marks",ACTIVE="HouseTrailActive",LAST="HouseTrailLast",DIM="HouseTrailDimension";
    private static final int FLAGS=Block.UPDATE_CLIENTS|Block.UPDATE_KNOWN_SHAPE;
    private static final UUID EXPLORER=new UUID(0,0);
    private NavigationAids(){}
    public static boolean allowed(ServerPlayer player) {
        return player.isAlive()&&!player.isSpectator();
    }
    public static boolean placeChalk(ServerLevel level,BlockPos pos,Direction face,Direction arrow) {
        BlockState old=level.getBlockState(pos);
        if(!old.isAir()&&!old.is(HouseBlocks.CHALK_MARK.get()))return false;
        BlockPos support=pos.relative(face.getOpposite());
        if(level.getBlockState(support).getCollisionShape(level,support).isEmpty())return false;
        return level.setBlock(pos,HouseBlocks.CHALK_MARK.get().defaultBlockState()
                .setValue(ChalkMarkBlock.FACE,face).setValue(ChalkMarkBlock.ARROW,arrow),FLAGS);
    }
    public static boolean placeLine(ServerLevel level,BlockPos pos) {
        BlockState old=level.getBlockState(pos);
        if(old.is(HouseBlocks.TRAIL_LINE.get()))return false;
        if(!old.isAir()||!level.getBlockState(pos.below()).isCollisionShapeFullBlock(level,pos.below()))return false;
        level.setBlock(pos,HouseBlocks.TRAIL_LINE.get().defaultBlockState(),FLAGS);
        connections(level,pos);
        for(Direction direction:Direction.Plane.HORIZONTAL)connections(level,pos.relative(direction));
        return true;
    }
    /**
     * 0.4.852: nothing stands in this cell but what a reader may have left there. Nobody can take up a string, and a mark is only rubbed out by whoever drew it: so neither keeps anything of the House's from coming where it has to, and it is
     * gone once that is there.
     */
    static boolean isClear(BlockState state){return state.isAir()||isLeft(state);}
    /** A string or a chalk mark. */
    static boolean isLeft(BlockState state){return state.is(HouseBlocks.TRAIL_LINE.get())||state.is(HouseBlocks.CHALK_MARK.get());}
    /** 0.4.852: what stood here has gone, and nothing of what readers had drawn on it or strung over it is left hanging in the air. */
    static void wipe(ServerLevel level,BlockPos gone) {
        for(Direction side:Direction.values()) {
            BlockPos at=gone.relative(side);BlockState is=level.getBlockState(at);
            if(is.is(HouseBlocks.CHALK_MARK.get())?is.getValue(ChalkMarkBlock.FACE)!=side:side!=Direction.UP||!is.is(HouseBlocks.TRAIL_LINE.get()))continue;
            level.setBlock(at,Blocks.AIR.defaultBlockState(),FLAGS);
            for(Direction direction:Direction.Plane.HORIZONTAL)connections(level,at.relative(direction));
        }
    }
    /** 0.4.854: what somebody means whose look ends here: what a string lies on or a mark is drawn on, and anything else itself. */
    static BlockPos meant(net.minecraft.world.level.BlockGetter level,BlockPos at) {
        BlockState is=level.getBlockState(at);if(!isLeft(is))return at;
        return at.relative(is.is(HouseBlocks.CHALK_MARK.get())?is.getValue(ChalkMarkBlock.FACE).getOpposite():Direction.DOWN);
    }
    /**
     * 0.4.854: a bed is pushed aside, a hatch is cut, boards are taken up again, and what readers had drawn on them or strung over them is left in the air, where nobody else can take it away. Near a reader neither hangs there longer than a
     * second, and what has been hanging there from before comes down the same way. In a reader's own world both can be knocked off.
     */
    private static void hanging(ServerPlayer player) {
        ServerLevel level=player.serverLevel();BlockPos here=player.blockPosition();if(HouseDimensions.ownWorld(level))return;
        for(BlockPos at:Leftovers.where(level,BoundingBox.fromCorners(here.offset(-32,-16,-32),here.offset(32,16,32)),NavigationAids::isLeft)) {
            BlockPos on=meant(level,at);if(!Chunks.here(level,on))continue;
            BlockState behind=level.getBlockState(on);if(!isClear(behind)&&!behind.is(Blocks.LIGHT))continue;
            level.setBlock(at,Blocks.AIR.defaultBlockState(),FLAGS);
            for(Direction direction:Direction.Plane.HORIZONTAL)connections(level,at.relative(direction));
        }
    }
    private static void connections(ServerLevel level,BlockPos pos) {
        BlockState state=level.getBlockState(pos);
        if(!state.is(HouseBlocks.TRAIL_LINE.get()))return;
        state=state.setValue(BlockStateProperties.NORTH,level.getBlockState(pos.north()).is(HouseBlocks.TRAIL_LINE.get()))
                .setValue(BlockStateProperties.SOUTH,level.getBlockState(pos.south()).is(HouseBlocks.TRAIL_LINE.get()))
                .setValue(BlockStateProperties.EAST,level.getBlockState(pos.east()).is(HouseBlocks.TRAIL_LINE.get()))
                .setValue(BlockStateProperties.WEST,level.getBlockState(pos.west()).is(HouseBlocks.TRAIL_LINE.get()));
        level.setBlock(pos,state,FLAGS);
    }
    public static void remember(ServerLevel level,BlockPos pos,UUID owner,boolean chalk) {
        LabyrinthData data=LabyrinthData.get(level.getServer());CompoundTag state=data.state(STATE);
        ListTag marks=state.getList("Marks",Tag.TAG_COMPOUND);
        for(int i=marks.size()-1;i>=0;i--)if(marks.getCompound(i).getLong("Pos")==pos.asLong()&&sameDimension(marks.getCompound(i),level))marks.remove(i);
        CompoundTag mark=new CompoundTag();mark.putLong("Pos",pos.asLong());mark.putUUID("Owner",owner);
        mark.putString("Dimension",level.dimension().location().toString());mark.putBoolean("Chalk",chalk);marks.add(mark);
        while(marks.size()>2048)marks.remove(0);
        state.put("Marks",marks);data.setState(STATE,state);
    }
    /** 0.4.851: what these marks are drawn on has gone up or down, and they go with it. Whoever drew one can rub it out there. */
    static void moved(ServerLevel level,Map<BlockPos,BlockState> drawn,int dy) {
        if(drawn.isEmpty())return;
        drawn.forEach((at,mark)->{if(level.getBlockState(at.above(dy)).isAir())level.setBlock(at.above(dy),mark,FLAGS);});
        LabyrinthData data=LabyrinthData.get(level.getServer());CompoundTag state=data.state(STATE);
        ListTag marks=state.getList("Marks",Tag.TAG_COMPOUND);
        for(int i=0;i<marks.size();i++) {
            CompoundTag mark=marks.getCompound(i);BlockPos at=BlockPos.of(mark.getLong("Pos"));
            if(drawn.containsKey(at)&&sameDimension(mark,level))mark.putLong("Pos",at.above(dy).asLong());
        }
        state.put("Marks",marks);data.setState(STATE,state);
    }
    public static boolean erase(ServerPlayer player,BlockPos pos) {
        LabyrinthData data=LabyrinthData.get(player.server);CompoundTag state=data.state(STATE);
        ListTag marks=state.getList("Marks",Tag.TAG_COMPOUND);
        for(int i=0;i<marks.size();i++) {
            CompoundTag mark=marks.getCompound(i);
            if(mark.getLong("Pos")==pos.asLong()&&sameDimension(mark,player.serverLevel())&&mark.hasUUID("Owner")&&player.getUUID().equals(mark.getUUID("Owner"))) {
                if(player.serverLevel().getBlockState(pos).is(HouseBlocks.CHALK_MARK.get()))
                    player.serverLevel().setBlock(pos,Blocks.AIR.defaultBlockState(),FLAGS);
                marks.remove(i);state.put("Marks",marks);data.setState(STATE,state);return true;
            }
        }
        return false;
    }
    /** A right-click on a mark: the reader's own rubs out in a little chalk dust; another hand's stays. */
    public static boolean rub(ServerPlayer player,BlockPos pos) {
        if(!erase(player,pos)){ExpeditionRhythm.refuse(player,pos,"chalk_owner","You can only rub out your own chalk mark.");return false;}
        var centre=pos.getCenter();
        player.serverLevel().sendParticles(new net.minecraft.core.particles.DustParticleOptions(new org.joml.Vector3f(.92F,.91F,.86F),.8F),centre.x,centre.y-.3,centre.z,10,.3,.15,.3,.01);
        player.serverLevel().playSound(null,pos,net.minecraft.sounds.SoundEvents.BRUSH_GENERIC,net.minecraft.sounds.SoundSource.PLAYERS,.6F,1.3F);
        return true;
    }
    public static void toggle(ServerPlayer player) {
        if(!allowed(player))return;
        boolean active=!player.getPersistentData().getBoolean(ACTIVE);
        player.getPersistentData().putBoolean(ACTIVE,active);player.getPersistentData().remove(LAST);
        player.getPersistentData().putString(DIM,player.serverLevel().dimension().location().toString());
        player.displayClientMessage(Component.literal(active?"You knot the string.":"You wind the loose end in."),true);
    }
    /** Crouch with a frame and a token. Use only solid, original maze walls away from the fold seams. */
    private static boolean frame(ServerPlayer p,PlayerInteractEvent.RightClickBlock e){
        if(!p.isShiftKeyDown()||e.getHand()!=InteractionHand.MAIN_HAND||p.getOffhandItem().isEmpty()
                ||!e.getItemStack().is(net.minecraft.world.item.Items.ITEM_FRAME)||p.level().dimension()!=HouseDimensions.INTERIOR)return false;
        var l=p.serverLevel();var wall=e.getPos();var face=e.getHitVec().getDirection();
        if(!face.getAxis().isHorizontal()||!l.getBlockState(wall).is(Blocks.LIGHT_GRAY_TERRACOTTA))return false;
        var origin=HouseSavedData.get(p.server).houseOrigin();if(origin==null)return false;
        var place=LabyrinthPlaces.placeAt(origin,wall);if(!LabyrinthMaze.isMaze(place))return false;
        var base=LabyrinthPlaces.base(origin,place);if(base==null)return false;
        var at=wall.relative(face);var r=at.subtract(base);
        var plan=LabyrinthMaze.layout(p.server,place);
        if(r.getY()!=1||LabyrinthMaze.nearFold(plan,r)||!plan.floor().contains(r.below())||!isClear(l.getBlockState(at)))return false;
        var marker=new net.minecraft.world.entity.decoration.ItemFrame(l,at,face);
        if(!marker.survives())return false;
        marker.setItem(p.getOffhandItem().copyWithCount(1),false);
        if(!l.addFreshEntity(marker))return false;
        if(!p.isCreative()){p.getOffhandItem().shrink(1);e.getItemStack().shrink(1);}
        return true;
    }
    public static void onRightClick(PlayerInteractEvent.RightClickBlock event) {
        if(event.isCanceled()||!(event.getEntity() instanceof ServerPlayer player)||!allowed(player))return;
        ItemStack held=event.getItemStack();

        double reach=player.getAttributeValue(net.minecraft.world.entity.ai.attributes.Attributes.BLOCK_INTERACTION_RANGE);
        if(player.getEyePosition().distanceToSqr(event.getHitVec().getLocation())>reach*reach)return;
        if(frame(player,event)){event.setCanceled(true);event.setCancellationResult(InteractionResult.SUCCESS);return;}
        if(!held.is(LabyrinthRegistry.CHALK.get())&&!held.is(LabyrinthRegistry.TRAIL_SPOOL.get())){handOn(player,event);return;}
        // Marking a handle must not also send the player through it.
        event.setCanceled(true);event.setCancellationResult(InteractionResult.SUCCESS);
        if(held.is(LabyrinthRegistry.TRAIL_SPOOL.get())){toggle(player);return;}
        if(!(player.serverLevel().getBlockState(event.getPos()).getBlock() instanceof DoorBlock)){
            // These tools draw beside a protected surface; native adventure block-building permission is not needed.
            event.setCancellationResult(held.getItem().useOn(new UseOnContext(player,event.getHand(),event.getHitVec())));return;
        }
        BlockPos floor=player.blockPosition();
        if(placeChalk(player.serverLevel(),floor,Direction.UP,player.getDirection())) {
            remember(player.serverLevel(),floor,player.getUUID(),true);
            held.hurtAndBreak(1,player,event.getHand()==InteractionHand.MAIN_HAND?EquipmentSlot.MAINHAND:EquipmentSlot.OFFHAND);
        }else ExpeditionRhythm.refuse(player,floor,"chalk_surface","There is no clear floor for the mark. Try the wall beside the door.");
    }
    /** What a string lies on or a mark is drawn on. Null for anything else, and in a reader's own world, where both can be knocked off. */
    private static BlockHitResult under(ServerPlayer player,BlockPos at,Vec3 where) {
        BlockState is=player.serverLevel().getBlockState(at);if(!isLeft(is)||HouseDimensions.ownWorld(player.level()))return null;
        Direction face=is.is(HouseBlocks.CHALK_MARK.get())?is.getValue(ChalkMarkBlock.FACE):Direction.UP;
        return new BlockHitResult(where,face,at.relative(face.getOpposite()),false);
    }
    /** The block a click is being handed on to, while it is, and whether somebody has taken the click there. */
    private static BlockPos handed;private static boolean taken;
    /**
     * 0.4.852: a string, or a mark somebody else has drawn, is no more in the way of a hand than of a foot. The hand is on what is under it, and only where nothing answers there was the mark itself meant. Whoever tried a loose board with the
     * chalk still in their hand had drawn on it, and nobody else could ever have it up after that; a string laid over it kept it from everybody.
     */
    private static void handOn(ServerPlayer player,PlayerInteractEvent.RightClickBlock event) {
        BlockHitResult under=under(player,event.getPos(),event.getHitVec().getLocation());if(under==null||owns(player,event.getPos()))return;
        handed=under.getBlockPos();taken=false;InteractionResult answer;
        try{answer=player.gameMode.useItemOn(player,player.serverLevel(),event.getItemStack(),event.getHand(),under);}finally{handed=null;}
        if(answer==InteractionResult.PASS&&!taken)return;
        event.setCanceled(true);event.setCancellationResult(answer);
    }
    /** The last to hear of a click: many a story takes one without giving an answer. */
    public static void onClickTaken(PlayerInteractEvent.RightClickBlock event){if(event.isCanceled()&&event.getPos().equals(handed))taken=true;}
    /** And a blow is a blow on what is under it. What this reader may break there comes free of the mark first. */
    public static void onLeftClick(PlayerInteractEvent.LeftClickBlock event) {
        if(event.isCanceled()||event.getAction()!=PlayerInteractEvent.LeftClickBlock.Action.START||!(event.getEntity() instanceof ServerPlayer player)||!allowed(player))return;
        BlockPos at=event.getPos();BlockHitResult under=under(player,at,at.getCenter());if(under==null)return;
        if(NeoForge.EVENT_BUS.post(new PlayerInteractEvent.LeftClickBlock(player,under.getBlockPos(),under.getDirection(),event.getAction())).isCanceled())event.setCanceled(true);
        else if(!LabyrinthDoors.mayBreak(player.serverLevel(),at,player)&&LabyrinthDoors.mayBreak(player.serverLevel(),under.getBlockPos(),player))player.serverLevel().setBlock(at,Blocks.AIR.defaultBlockState(),FLAGS);
    }
    /** Whether a blow here has been handed on to the wall behind a mark: one blow is one knock. */
    public static boolean handsOn(ServerPlayer player,BlockPos at){return under(player,at,at.getCenter())!=null;}
    /** Whether this reader drew the mark that is here. */
    private static boolean owns(ServerPlayer player,BlockPos pos) {
        if(!player.serverLevel().getBlockState(pos).is(HouseBlocks.CHALK_MARK.get()))return false;
        ListTag marks=LabyrinthData.get(player.server).state(STATE).getList("Marks",Tag.TAG_COMPOUND);
        for(int i=0;i<marks.size();i++) {
            CompoundTag mark=marks.getCompound(i);
            if(mark.getLong("Pos")==pos.asLong()&&sameDimension(mark,player.serverLevel())&&mark.hasUUID("Owner")&&player.getUUID().equals(mark.getUUID("Owner")))return true;
        }
        return false;
    }
    public static void onPlayerTick(PlayerTickEvent.Post event) {
        if(!(event.getEntity() instanceof ServerPlayer player)||player.serverLevel().getGameTime()%5!=0)return;
        if(!allowed(player)) {
            player.getPersistentData().remove(ACTIVE);player.getPersistentData().remove(LAST);return;
        }
        String dimension=player.serverLevel().dimension().location().toString();
        if(!dimension.equals(player.getPersistentData().getString(DIM))){player.getPersistentData().remove(LAST);player.getPersistentData().putString(DIM,dimension);}
        if(player.getPersistentData().getBoolean(ACTIVE)&&player.onGround())layTrail(player);
        if((player.serverLevel().getGameTime()/5+player.getId())%4==0)hanging(player);
        if(player.serverLevel().getGameTime()%400==0)maybeAlter(player);
    }
    private static void layTrail(ServerPlayer player) {
        ItemStack spool=ItemStack.EMPTY;
        for(int i=0;i<player.getInventory().getContainerSize();i++) {
            ItemStack item=player.getInventory().getItem(i);
            if(item.is(LabyrinthRegistry.TRAIL_SPOOL.get())){spool=item;break;}
        }
        if(spool.isEmpty()){player.getPersistentData().remove(ACTIVE);return;}
        BlockPos at=player.blockPosition();CompoundTag tag=player.getPersistentData();
        BlockPos from=tag.contains(LAST)?BlockPos.of(tag.getLong(LAST)):at;
        // Steps, doors and folds end a segment. Never draw an impossible line through solid space.
        if(from.getY()!=at.getY()||from.distManhattan(at)>4)from=at;
        BlockPos step=from;
        List<BlockPos> pieces=new ArrayList<>();pieces.add(step);
        while(step.getX()!=at.getX()) {step=step.offset(Integer.compare(at.getX(),step.getX()),0,0);pieces.add(step);}
        while(step.getZ()!=at.getZ()) {step=step.offset(0,0,Integer.compare(at.getZ(),step.getZ()));pieces.add(step);}
        boolean laid=false;
        for(BlockPos piece:pieces) {
            if(spool.isEmpty())break;
            if(placeLine(player.serverLevel(),piece)) {
                remember(player.serverLevel(),piece,player.getUUID(),false);
                spool.hurtAndBreak(1,player,EquipmentSlot.MAINHAND);laid=true;
            }
        }
        // 0.4.191: a reader who retraced Ted's squeeze sometimes feels the cave take the line back.
        if(laid)ContestTrades.laid(player,spool);
        tag.putLong(LAST,at.asLong());
    }
    public static boolean mayAlter(ServerLevel level,BlockPos pos,ServerPlayer player) {
        if(player.distanceToSqr(pos.getCenter())<144)return false;
        return !HouseWatchers.isWatched(level,pos.getCenter())
                &&!HouseWatchers.isWatched(level,pos.getCenter().add(0,-.4,0));
    }
    private static void maybeAlter(ServerPlayer player) {
        if(LabyrinthData.get(player.server).returnDepth(player.getUUID())<6)return;
        LabyrinthData data=LabyrinthData.get(player.server);CompoundTag state=data.state(STATE);
        long now=player.serverLevel().getGameTime();
        if(now-state.getLong("LastAltered")<2400||player.getRandom().nextInt(100)>=4)return;
        BlockPos origin=HouseSavedData.get(player.server).houseOrigin();
        LabyrinthPlace here=origin==null?null:LabyrinthPlaces.placeAt(origin,player.blockPosition());
        alterOne(player,here);
    }
    /** One existing mark, still subject to the original depth, distance, observation and cooldown rules. */
    public static boolean alterOne(ServerPlayer player,LabyrinthPlace here) {
        LabyrinthData data=LabyrinthData.get(player.server);CompoundTag state=data.state(STATE);
        long now=player.serverLevel().getGameTime();BlockPos origin=HouseSavedData.get(player.server).houseOrigin();
        if(origin==null||here==null||!here.isGray()||LabyrinthPacing.quiet(here)
                ||data.returnDepth(player.getUUID())<6
                ||(state.contains("LastAltered")&&now-state.getLong("LastAltered")<2400))return false;
        ListTag marks=state.getList("Marks",Tag.TAG_COMPOUND);
        for(int i=marks.size()-1;i>=0;i--) {
            CompoundTag mark=marks.getCompound(i);
            if(!mark.hasUUID("Owner")||!sameDimension(mark,player.serverLevel()))continue;
            UUID owner=mark.getUUID("Owner");
            if(!owner.equals(player.getUUID())&&!owner.equals(EXPLORER))continue;
            BlockPos pos=BlockPos.of(mark.getLong("Pos"));
            if(!Chunks.column(player.serverLevel(),pos)||!mayAlter(player.serverLevel(),pos,player))continue;
            if(LabyrinthPlaces.placeAt(origin,pos)!=here)continue;
            BlockState old=player.serverLevel().getBlockState(pos);
            if(old.is(HouseBlocks.CHALK_MARK.get())) {
                if(old.getValue(ChalkMarkBlock.FACE)!=Direction.UP)continue;
                player.serverLevel().setBlock(pos,old.setValue(ChalkMarkBlock.ARROW,old.getValue(ChalkMarkBlock.ARROW).getClockWise()),FLAGS);
            } else if(old.is(HouseBlocks.TRAIL_LINE.get())) {
                player.serverLevel().setBlock(pos,Blocks.AIR.defaultBlockState(),FLAGS);
                for(Direction direction:Direction.Plane.HORIZONTAL)connections(player.serverLevel(),pos.relative(direction));
                marks.remove(i);state.put("Marks",marks);
            } else continue;
            state.putLong("LastAltered",now);data.setState(STATE,state);return true;
        }
        return false;
    }
    public static void explorerMark(ServerLevel level,BlockPos pos,Direction arrow) {
        if(placeChalk(level,pos,Direction.UP,arrow))remember(level,pos,EXPLORER,true);
    }
    private static boolean sameDimension(CompoundTag mark,ServerLevel level){
        return mark.contains("Dimension")?mark.getString("Dimension").equals(level.dimension().location().toString()):level.dimension().equals(HouseDimensions.INTERIOR);
    }
}
