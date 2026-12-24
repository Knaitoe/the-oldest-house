package io.github.knaitoe.theoldesthouse.labyrinth;

import io.github.knaitoe.theoldesthouse.house.Chunks;
import io.github.knaitoe.theoldesthouse.house.HouseCalendar;
import io.github.knaitoe.theoldesthouse.house.HouseDimensionMirror;
import com.mojang.serialization.MapCodec;
import io.github.knaitoe.theoldesthouse.TheOldestHouse;
import java.util.UUID;
import javax.annotation.Nullable;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.Tag;
import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientGamePacketListener;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.core.registries.Registries;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.*;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.common.util.TriState;
import net.neoforged.neoforge.event.entity.player.ItemEntityPickupEvent;
import net.neoforged.neoforge.event.tick.PlayerTickEvent;

/**
 * He Did It (HeDidIt, docs/HE_DID_IT_0_4_819.md): The Drawing, the artifact of a sitter who mostly let Bea have her way, and what it
 * does once it hangs on a wall in their own world.
 * <p>
 * <b>The pocket.</b> While it hangs anywhere, an item their pack cannot take, walked over in their own world, goes to him instead, if
 * he is holding nothing or holds the same thing with room for more: "He's got it." As soon as their pack has a free slot, he puts it
 * there; there is nothing to click. The stack is kept on the reader's record, not in their pack, so it is not among what they lose
 * when they die, and it waits for them. The picture shows his hands full or empty. Taking the drawing down switches the pocket off.
 * <p>
 * <b>Inside the House.</b> Now and then a door the House would have shut behind them is held open ({@link #holdsOpen}).
 */
@EventBusSubscriber(modid=TheOldestHouse.MOD_ID)
public final class TheDrawing {
    private TheDrawing(){}
    /** Where each reader's drawings hang (their dimension and place), and what he is holding for them. */
    public static final String HUNG="he_did_it_drawings_0819",POCKET="he_did_it_pocket_0819";
    /** One door in this many that would have shut behind them is held open. */
    public static final int HELD_ONE_IN=4;
    public static final String GOT_IT="He's got it.",WONT_HANG="It isn't yours to hang.",DOOR_HELD="The door stays open behind you.";

    static void cue(ServerPlayer p,String line){p.displayClientMessage(Component.literal(line).withStyle(ChatFormatting.GRAY,ChatFormatting.ITALIC),true);}
    static CompoundTag hungRecord(MinecraftServer s,UUID owner){return LabyrinthData.get(s).stateEntry(HUNG,owner.toString());}
    static void hungRecord(MinecraftServer s,UUID owner,CompoundTag t){LabyrinthData.get(s).setStateEntry(HUNG,owner.toString(),t);}
    /** Whether one of this reader's drawings hangs anywhere. */
    public static boolean hung(MinecraftServer s,UUID owner){return !hungRecord(s,owner).getList("At",Tag.TAG_COMPOUND).isEmpty();}
    static void hang(ServerLevel l,BlockPos at,UUID owner){
        var t=hungRecord(l.getServer(),owner);var list=t.getList("At",Tag.TAG_COMPOUND);
        for(int i=0;i<list.size();i++)if(same(list.getCompound(i),l,at))return;
        var e=new CompoundTag();e.putString("Dim",l.dimension().location().toString());e.putLong("Pos",at.asLong());list.add(e);t.put("At",list);hungRecord(l.getServer(),owner,t);
    }
    static void unhang(ServerLevel l,BlockPos at,UUID owner){
        var t=hungRecord(l.getServer(),owner);var list=t.getList("At",Tag.TAG_COMPOUND);
        for(int i=list.size()-1;i>=0;i--)if(same(list.getCompound(i),l,at))list.remove(i);t.put("At",list);hungRecord(l.getServer(),owner,t);
    }
    private static boolean same(CompoundTag e,Level l,BlockPos at){return e.getLong("Pos")==at.asLong()&&e.getString("Dim").equals(l.dimension().location().toString());}

    // ------------------------------------------------------------------------------------------------ the pocket
    public static ItemStack pocket(ServerPlayer p){var t=LabyrinthData.get(p.server).stateEntry(POCKET,p.getStringUUID());return t.contains("Item")?ItemStack.parseOptional(p.registryAccess(),t.getCompound("Item")):ItemStack.EMPTY;}
    static void pocket(ServerPlayer p,ItemStack s){
        var t=new CompoundTag();if(!s.isEmpty())t.put("Item",s.save(p.registryAccess()));LabyrinthData.get(p.server).setStateEntry(POCKET,p.getStringUUID(),t);holding(p,!s.isEmpty());
    }
    /** Whether their pack has nowhere at all for any of this. */
    static boolean full(Player p,ItemStack s){var inv=p.getInventory();if(inv.getFreeSlot()>=0)return false;for(int i=0;i<inv.items.size();i++){var x=inv.items.get(i);if(ItemStack.isSameItemSameComponents(x,s)&&x.getCount()<x.getMaxStackSize())return false;}return true;}
    /** Walking over something their pack cannot take: he takes what he can of it, if his hands are free for it. True when he took any. */
    public static boolean offer(ServerPlayer p,ItemEntity e){
        var s=e.getItem();if(s.isEmpty()||e.hasPickUpDelay()||!Artifacts.ownWorld(p)||!hung(p.server,p.getUUID())||!full(p,s))return false;
        var held=pocket(p);
        if(!held.isEmpty()&&(!ItemStack.isSameItemSameComponents(held,s)||held.getCount()>=held.getMaxStackSize()))return false;
        int room=held.isEmpty()?s.getMaxStackSize():held.getMaxStackSize()-held.getCount();int n=Math.min(room,s.getCount());if(n<=0)return false;
        var now=held.isEmpty()?s.copyWithCount(n):held.copyWithCount(held.getCount()+n);
        s.shrink(n);if(s.isEmpty())e.discard();else e.setItem(s);
        pocket(p,now);
        p.serverLevel().playSound(null,p.blockPosition(),SoundEvents.ITEM_PICKUP,SoundSource.PLAYERS,.2F,1.4F);cue(p,GOT_IT);
        return true;
    }
    @SubscribeEvent public static void pickup(ItemEntityPickupEvent.Pre e){
        if(e.getPlayer() instanceof ServerPlayer p&&offer(p,e.getItemEntity()))e.setCanPickup(TriState.FALSE);
    }
    /** He hands it back as soon as there is room in their pack. */
    public static boolean giveBack(ServerPlayer p){
        if(!Artifacts.ownWorld(p))return false;var held=pocket(p);if(held.isEmpty()||p.getInventory().getFreeSlot()<0)return false;
        var back=held.copy();p.getInventory().add(back);pocket(p,back);p.inventoryMenu.broadcastChanges();return true;
    }
    @SubscribeEvent public static void tick(PlayerTickEvent.Post e){
        if(e.getEntity() instanceof ServerPlayer p&&p.isAlive()&&p.tickCount%10==0)giveBack(p);
    }
    /** The hands in every one of their drawings that is loaded, full or empty. */
    static void holding(ServerPlayer p,boolean full){
        var list=hungRecord(p.server,p.getUUID()).getList("At",Tag.TAG_COMPOUND);
        for(int i=0;i<list.size();i++){
            var at=list.getCompound(i);var key=ResourceKey.create(Registries.DIMENSION,ResourceLocation.parse(at.getString("Dim")));var l=p.server.getLevel(key);if(l==null)continue;
            var pos=BlockPos.of(at.getLong("Pos"));if(!Chunks.here(l,pos))continue;var s=l.getBlockState(pos);
            if(s.is(HeDidItRegistry.DRAWING.get())&&s.getValue(Hung.HOLDING)!=full)l.setBlock(pos,s.setValue(Hung.HOLDING,full),Block.UPDATE_CLIENTS);
        }
    }

    // ------------------------------------------------------------------------------------------------ inside the House
    /** Now and then, for a reader whose drawing hangs, a door the House would shut behind them stays open. */
    public static boolean holdsOpen(ServerPlayer p,BlockPos door){
        if(!hung(p.server,p.getUUID()))return false;
        long day=HouseCalendar.today(p.server);
        if(Math.floorMod(java.util.Objects.hash(p.getUUID(),door.asLong(),day),HELD_ONE_IN)!=0)return false;
        cue(p,DOOR_HELD);return true;
    }

    // ------------------------------------------------------------------------------------------------ hanging it
    /** Put up on a wall by its own reader, like a picture. */
    public static InteractionResult hangUp(UseOnContext c){
        var face=c.getClickedFace();if(face.getAxis()==Direction.Axis.Y||!(c.getPlayer() instanceof ServerPlayer p))return c.getLevel().isClientSide&&face.getAxis()!=Direction.Axis.Y?InteractionResult.SUCCESS:InteractionResult.PASS;
        var stack=c.getItemInHand();
        if(!Artifacts.mine(stack,p,Artifacts.Kind.DRAWING)){cue(p,WONT_HANG);return InteractionResult.FAIL;}
        var l=p.serverLevel();var at=c.getClickedPos().relative(face);
        if(!l.getBlockState(at).canBeReplaced()||!l.getBlockState(c.getClickedPos()).isFaceSturdy(l,c.getClickedPos(),face))return InteractionResult.FAIL;
        l.setBlock(at,HeDidItRegistry.DRAWING.get().defaultBlockState().setValue(Hung.FACING,face).setValue(Hung.HOLDING,!pocket(p).isEmpty()),Block.UPDATE_ALL);
        if(l.getBlockEntity(at) instanceof Sheet sheet){sheet.owner=p.getUUID();sheet.name=p.getGameProfile().getName();sheet.kept=stack.copyWithCount(1);sheet.setChanged();l.sendBlockUpdated(at,sheet.getBlockState(),sheet.getBlockState(),Block.UPDATE_CLIENTS);}
        hang(l,at,p.getUUID());
        stack.shrink(1);
        l.playSound(null,at,SoundEvents.PAINTING_PLACE,SoundSource.BLOCKS,.8F,1.2F);
        return InteractionResult.CONSUME;
    }
    /** The rolled-up drawing: used on a wall, it hangs there. */
    public static final class Rolled extends Item {
        public Rolled(Properties p){super(p);}
        @Override public InteractionResult useOn(UseOnContext c){return hangUp(c);}
    }

    /** The drawing on the wall: flat against the side opposite its facing, his hands full or empty. */
    public static final class Hung extends HorizontalDirectionalBlock implements EntityBlock {
        public static final MapCodec<Hung> CODEC=simpleCodec(Hung::new);
        public static final BooleanProperty HOLDING=BooleanProperty.create("holding");
        public Hung(Properties p){super(p);registerDefaultState(stateDefinition.any().setValue(FACING,Direction.NORTH).setValue(HOLDING,false));}
        @Override protected MapCodec<? extends HorizontalDirectionalBlock> codec(){return CODEC;}
        @Override protected void createBlockStateDefinition(StateDefinition.Builder<Block,BlockState> b){b.add(FACING,HOLDING);}
        @Override protected VoxelShape getShape(BlockState s,BlockGetter l,BlockPos p,CollisionContext c){return MarshBlock.turned(s.getValue(FACING),1,1,15,15,15,16);}
        @Override protected boolean canSurvive(BlockState s,LevelReader l,BlockPos p){var wall=p.relative(s.getValue(FACING).getOpposite());return l.getBlockState(wall).isFaceSturdy(l,wall,s.getValue(FACING));}
        @Override protected BlockState updateShape(BlockState s,Direction d,BlockState n,net.minecraft.world.level.LevelAccessor l,BlockPos p,BlockPos np){
            return d==s.getValue(FACING).getOpposite()&&!canSurvive(s,l,p)?net.minecraft.world.level.block.Blocks.AIR.defaultBlockState():s;
        }
        @Override public @Nullable BlockEntity newBlockEntity(BlockPos p,BlockState s){return new Sheet(p,s);}
        /** Taken down by its own reader, it goes back into their pack; anyone else leaves it on the floor. */
        @Override public BlockState playerWillDestroy(Level l,BlockPos p,BlockState s,Player who){
            if(!l.isClientSide&&l.getBlockEntity(p) instanceof Sheet sheet&&who.getUUID().equals(sheet.owner)&&!sheet.kept.isEmpty()&&who instanceof ServerPlayer sp){
                LiteraryVignettes.give(sp,sheet.kept.copy());sheet.kept=ItemStack.EMPTY;
            }
            return super.playerWillDestroy(l,p,s,who);
        }
        @Override protected void onRemove(BlockState s,Level l,BlockPos p,BlockState now,boolean moved){
            if(!now.is(this)&&l instanceof ServerLevel sl&&l.getBlockEntity(p) instanceof Sheet sheet){
                if(!sheet.kept.isEmpty())Block.popResource(sl,p,sheet.kept.copy());
                if(sheet.owner!=null)unhang(sl,p,sheet.owner);
            }
            super.onRemove(s,l,p,now,moved);
        }
    }
    /** Whose drawing it is, their name in her hand under their figure, and the sheet itself, kept to give back. */
    public static final class Sheet extends BlockEntity implements HouseDimensionMirror.Keeps {
        public @Nullable UUID owner;public String name="";ItemStack kept=ItemStack.EMPTY;
        public Sheet(BlockPos p,BlockState s){super(HeDidItRegistry.DRAWING_ENTITY.get(),p,s);}
        @Override public String kept(){return "Kept";}
        @Override protected void saveAdditional(CompoundTag t,HolderLookup.Provider r){
            super.saveAdditional(t,r);if(owner!=null)t.putUUID("Owner",owner);t.putString("Name",name);if(!kept.isEmpty())t.put("Kept",kept.save(r));
        }
        @Override protected void loadAdditional(CompoundTag t,HolderLookup.Provider r){
            super.loadAdditional(t,r);owner=t.hasUUID("Owner")?t.getUUID("Owner"):null;name=t.getString("Name");kept=t.contains("Kept")?ItemStack.parseOptional(r,t.getCompound("Kept")):ItemStack.EMPTY;
        }
        /** The client is told whose name to write, never the sheet it keeps. */
        @Override public CompoundTag getUpdateTag(HolderLookup.Provider r){var t=new CompoundTag();t.putString("Name",name);return t;}
        @Override public Packet<ClientGamePacketListener> getUpdatePacket(){return ClientboundBlockEntityDataPacket.create(this);}
        @Override public void handleUpdateTag(CompoundTag t,HolderLookup.Provider r){name=t.getString("Name");}
        @Override public void onDataPacket(net.minecraft.network.Connection c,ClientboundBlockEntityDataPacket pkt,HolderLookup.Provider r){name=pkt.getTag().getString("Name");}
    }
}
