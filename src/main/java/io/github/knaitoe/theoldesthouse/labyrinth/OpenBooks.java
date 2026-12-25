package io.github.knaitoe.theoldesthouse.labyrinth;

import io.github.knaitoe.theoldesthouse.TheOldestHouse;
import io.github.knaitoe.theoldesthouse.house.HouseSavedData;
import java.util.List;
import java.util.function.Supplier;
import javax.annotation.Nullable;
import net.minecraft.core.BlockPos;
import net.minecraft.core.component.DataComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.*;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.LecternMenu;
import net.minecraft.world.inventory.SimpleContainerData;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.CustomData;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.LecternBlock;
import net.minecraft.world.level.block.entity.LecternBlockEntity;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.player.PlayerInteractEvent;

/**
 * 0.4.826: the House's books that lie on a stand for everybody. The game's own lectern gives its one copy to whoever presses "Take Book",
 * and turns the page for all who read at it: the first reader carried Tom's note out of the junction for good, and with Mr. Harrigan's book
 * his story ended there. Each reader now opens these for themself, nobody carries one off, and a stand that lost its book in an older world
 * has it again at the next click.
 *
 * <p>0.4.832: the record in the Mother's den is meant to be carried off, since she goes for whoever brings it to her. "Take Book" gives a
 * reader a copy of their own there, one at a time, and the record stays on its stand.
 */
@EventBusSubscriber(modid=TheOldestHouse.MOD_ID)
public final class OpenBooks {
    private OpenBooks(){}
    private record Stand(LabyrinthPlace place,BlockPos rel,Supplier<ItemStack> book,boolean along){Stand(LabyrinthPlace place,BlockPos rel,Supplier<ItemStack> book){this(place,rel,book,false);}}
    /**
     * The stands no story opens itself. Mr. Harrigan's two are opened by his own story, which counts the pages, and the quiet room's by
     * QuietRooms, which has another note there for each rest.
     */
    private static final List<Stand> STANDS=List.of(
        new Stand(LabyrinthPlace.JUNCTION,LabyrinthLighting.TOM_NOTE,LabyrinthLighting::tomsNote),
        new Stand(LabyrinthPlace.PRESERVED_CAVE,IndianLakeArchitecture.WATERLINE,IndianLakeArchitecture::waterline),
        new Stand(LabyrinthPlace.BLIND_STRETCH,BlindStretch.NOTE,HotelTexts::blind),
        new Stand(LabyrinthPlace.MOTHER_DEN,MotherOfStrays.RECORD,MotherOfStrays::denNote,true));

    /** The House's own stand here, or null where the stand is not one of its. */
    private static @Nullable Stand stand(ServerLevel l,BlockPos at){
        var origin=HouseSavedData.get(l.getServer()).houseOrigin();if(origin==null)return null;
        for(var stand:STANDS){var b=l.dimension().equals(NovelRooms.dimension(stand.place()))?LabyrinthPlaces.base(origin,stand.place()):null;if(b!=null&&at.equals(b.offset(stand.rel())))return stand;}
        return null;
    }
    @SubscribeEvent(priority=EventPriority.HIGH) public static void click(PlayerInteractEvent.RightClickBlock e){
        if(e.getLevel().isClientSide()||e.getHand()!=InteractionHand.MAIN_HAND||!(e.getEntity() instanceof ServerPlayer p)||p.isSpectator())return;
        if(!(p.serverLevel().getBlockState(e.getPos()).getBlock() instanceof LecternBlock))return;
        var stand=stand(p.serverLevel(),e.getPos());if(stand==null)return;
        // Once she is gone, whoever bows over her record hears from it how she went (WitnessAccount.inspect).
        if(stand.place()==LabyrinthPlace.MOTHER_DEN&&p.isShiftKeyDown()&&MotherCollection.get(p.server).banished())return;
        if(!open(p,e.getPos(),stand.book().get(),0,stand.along()))return;
        e.setCanceled(true);e.setCancellationResult(InteractionResult.SUCCESS);
    }
    /**
     * This reader's own view of the book on the stand here, open at this page. False where the stand holds a book that is not the House's:
     * whoever laid it there can take it back.
     */
    static boolean open(ServerPlayer p,BlockPos at,ItemStack original,int page){return open(p,at,original,page,false);}
    private static boolean open(ServerPlayer p,BlockPos at,ItemStack original,int page,boolean along){
        var l=p.serverLevel();if(!(l.getBlockEntity(at) instanceof LecternBlockEntity stand))return false;
        if(!stand.hasBook())stand.setBook(original.copy());
        var book=stand.getBook().copy();if(!title(book).equals(title(original)))return false;
        shown(l,at);view(p,at,book,page,along?original:null);
        return true;
    }
    /**
     * A paper that is this reader's alone, read at the stand here (0.4.834). What lies there for everybody stays there, and lies there again
     * where an older world has lost it.
     */
    static void own(ServerPlayer p,BlockPos at,Supplier<ItemStack> lying,ItemStack paper){
        again(p.serverLevel(),at,lying);shown(p.serverLevel(),at);view(p,at,paper.copy(),0,null);
    }
    private static void view(ServerPlayer p,BlockPos at,ItemStack book,int page,@Nullable ItemStack along){
        if(along==null)CustomData.update(DataComponents.CUSTOM_DATA,book,t->t.putBoolean("HouseReadNote",true)); // the reader's screen has no "Take Book" for it
        p.openMenu(new SimpleMenuProvider((id,inv,reader)->new View(id,p,at.immutable(),book,page,new SimpleContainer(1),along),Component.literal(title(book))));
    }
    /** A stand that holds a book shows it. */
    private static void shown(ServerLevel l,BlockPos at){
        var s=l.getBlockState(at);if(s.hasProperty(LecternBlock.HAS_BOOK)&&!s.getValue(LecternBlock.HAS_BOOK))l.setBlock(at,s.setValue(LecternBlock.HAS_BOOK,true),Block.UPDATE_ALL);
    }
    /** A stand whose book was carried off in an older world has it again. */
    static void again(ServerLevel l,BlockPos at,Supplier<ItemStack> original){
        if(!(l.getBlockEntity(at) instanceof LecternBlockEntity stand)||stand.hasBook())return;
        stand.setBook(original.get());shown(l,at);
    }
    private static String title(ItemStack book){var content=book.get(DataComponents.WRITTEN_BOOK_CONTENT);return content==null?"":content.title().raw();}
    private static final class View extends LecternMenu {
        private final ServerPlayer reader;private final BlockPos at;private final int pages;private final @Nullable ItemStack along;
        View(int id,ServerPlayer reader,BlockPos at,ItemStack book,int page,SimpleContainer shown,@Nullable ItemStack along){
            super(id,shown,new SimpleContainerData(1));this.reader=reader;this.at=at;this.along=along;
            var content=book.get(DataComponents.WRITTEN_BOOK_CONTENT);pages=content==null?1:content.pages().size();shown.setItem(0,book);setData(0,Math.clamp(page,0,pages-1));
        }
        @Override public boolean stillValid(Player p){return p==reader&&reader.isAlive()&&reader.distanceToSqr(at.getCenter())<=64&&reader.level().getBlockState(at).getBlock() instanceof LecternBlock;}
        @Override public boolean clickMenuButton(Player p,int button){
            if(!stillValid(p))return false;
            if(button==3){
                if(along==null)return false;
                if(!StoryThings.carries(reader,s->title(s).equals(title(along))))LiteraryVignettes.give(reader,along.copy());
                reader.closeContainer();return true;
            }
            int to=button>=100?button-100:button==1?getPage()-1:button==2?getPage()+1:-1;
            return to>=0&&to<pages&&super.clickMenuButton(p,button);
        }
    }
}
