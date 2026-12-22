package io.github.knaitoe.theoldesthouse.labyrinth;

import io.github.knaitoe.theoldesthouse.TheOldestHouse;
import javax.annotation.Nullable;
import net.minecraft.core.BlockPos;
import net.minecraft.core.component.DataComponents;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.Tag;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.item.ItemStack;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.player.PlayerInteractEvent;

/**
 * 0.4.799, Until Evening, the camp, part 10 (docs/superpowers/plans/2026-12-07-until-evening-the-camp-part-10.md): one reader going
 * through another's pockets.
 * <ul>
 * <li>A crouching, empty-handed use on another reader of the same stay who is asleep or down from blows ({@link #dozing}) goes through
 * their pockets ({@link #rob}). Only Lowry's own things can be taken ({@link #ours}), one of the first found, in this order: Walt's
 * letter, Odile's count, the plate, a piece of meat, a paperback, a quarter, the cigarettes, a coat carried (not worn), food.</li>
 * <li>Seen by nobody, it is the robber's (own {@code RobbedReaders}). Seen, nothing is taken and the robber is caught as at Walt's lap
 * (LowryLetter.fromLap); one of the six who saw tells the one robbed (LowryTexts.SAW_POCKETS; their own {@code RobbedBy}).</li>
 * <li>Once a robber, a reader and a waking day; a second try that day does nothing.</li>
 * </ul>
 */
@EventBusSubscriber(modid=TheOldestHouse.MOD_ID)
public final class LowryReaders {
    private LowryReaders(){}

    /** Whether a thing is Lowry's own and of this stay: what one reader can take from another. */
    public static boolean ours(ItemStack s,long run){
        if(s.isEmpty()||run==0)return false;
        if(s.is(LowryRegistry.LETTER.get())){var d=s.get(DataComponents.CUSTOM_DATA);return d!=null&&d.copyTag().getLong(LowryLetter.RUN)==run;}
        if(LowryLast.ours(s,run))return true;
        return LowryThings.lentIn(s)==run;
    }
    /** The order a hand finds things in: the letter, the count, the plate, the meat, a paperback, a quarter, the cigarettes, a coat, food. */
    private static int kind(ItemStack s){
        if(s.is(LowryRegistry.LETTER.get()))return 0;
        if(s.is(LowryRegistry.COUNT.get()))return 1;
        if(s.is(LowryRegistry.PLATE.get()))return 2;
        if(s.is(LowryRegistry.COOKED_MEAT.get())||s.is(LowryRegistry.MEAT.get()))return 3;
        if(s.is(LowryRegistry.PAPERBACK.get()))return 4;
        if(s.is(LowryRegistry.QUARTER.get()))return 5;
        if(s.is(LowryRegistry.CIGARETTES.get()))return 6;
        if(s.is(LowryRegistry.COAT.get()))return 7;
        return s.has(DataComponents.FOOD)?8:-1;
    }
    /** How the account says a thing taken. */
    private static String said(ItemStack s){
        return switch(kind(s)){case 0->"Walt's letter";case 1->"Odile's count";case 2->"the plate";case 3->"a piece of meat";case 4->"a paperback";
            case 5->"a quarter";case 6->"a pack of cigarettes";case 7->"a coat";default->"food";};
    }
    /** Asleep, or down from blows. */
    static boolean dozing(UntilEvening.Run r,ServerPlayer q){return q.isSleeping()||r.readerDown.containsKey(q.getUUID());}

    /** A crouching, empty-handed use on another reader. */
    @SubscribeEvent public static void use(PlayerInteractEvent.EntityInteract e){
        if(e.getLevel().isClientSide()||e.getHand()!=InteractionHand.MAIN_HAND)return;
        if(!(e.getEntity() instanceof ServerPlayer p)||!(e.getTarget() instanceof ServerPlayer q)||!p.isShiftKeyDown()||!p.getMainHandItem().isEmpty())return;
        var b=LiteraryVignettes.base(p,UntilEvening.PLACE);if(b==null)return;
        if(rob(p,q,b))e.setCanceled(true);
    }
    /** For tests and {@link #use}: p's hand in q's pockets, in the stay at {@code b}. True when the hand was taken. */
    public static boolean rob(ServerPlayer p,ServerPlayer q,BlockPos b){
        var r=UntilEvening.run(b);if(r==null||p==q||!r.bayDown||!r.committed.contains(p.getUUID())||!r.committed.contains(q.getUUID())||!dozing(r,q))return false;
        var d=LabyrinthData.get(p.server);var own=LiteraryVignettes.personal(d,p.getUUID(),UntilEvening.PLACE);var before=own.copy();
        // 0.4.826: being caught at it writes to the record itself (LowryTheft, LowryBox), so only what is changed here is laid over it.
        boolean took=rob(p,q,r,own);LiteraryVignettes.saveOver(d,p.getUUID(),UntilEvening.PLACE,before,own);return took;
    }
    static boolean rob(ServerPlayer p,ServerPlayer q,UntilEvening.Run r,CompoundTag own){
        // Once a robber, a reader and a waking day.
        var key=p.getUUID()+">"+q.getUUID();if(r.robTries.getOrDefault(key,-1)==r.day)return true;r.robTries.put(key,r.day);
        var inv=q.getInventory();int at=-1,best=99;
        for(int i=0;i<inv.items.size();i++){var s=inv.items.get(i);int k=kind(s);if(k>=0&&k<best&&ours(s,r.id)){best=k;at=i;}}
        if(at<0){p.displayClientMessage(Component.literal(LowryTexts.POCKETS_EMPTY),true);return true;}
        var l=p.serverLevel();int saw=LowryPeople.seenBy(l,r.base,p,q.getUUID());
        String robber=p.getGameProfile().getName(),robbed=q.getGameProfile().getName();int board=LowryAccount.board(r.day);
        if(saw==-1){
            var s=inv.items.get(at).split(1);inv.setChanged();String what=said(s);
            if(s.is(LowryRegistry.LETTER.get())){r.letter=p.getUUID();if(own.getInt("Letter")==0)own.putInt("Letter",3);}
            if(LowryThings.lent(s))LowryThings.lend(p,s,r.id,own);else if(!p.getInventory().add(s))p.drop(s,false);
            var list=own.getList("RobbedReaders",Tag.TAG_COMPOUND);var t=new CompoundTag();t.putInt("Day",board);t.putString("Name",robbed);t.putString("Thing",what);
            if(!q.isSleeping())t.putInt("Down",1);list.add(t);own.put("RobbedReaders",list);
            p.displayClientMessage(Component.literal(LowryTexts.robbed(robbed,what)),true);
        }else{
            if(LowryPeople.ashby(saw)){
                LowryPeople.witnessed(p,r.base,own,saw);LowryTheft.caught(p,r,saw,own);
                var a=LowryPeople.find(l,r.base,saw);var line=LowryTexts.sawPockets(robber);
                if(a!=null){a.sayTo(q,LowryTexts.NAMES[saw],line);a.speaks(line);}
                var d=LabyrinthData.get(p.server);var theirs=LiteraryVignettes.personal(d,q.getUUID(),UntilEvening.PLACE);
                var list=theirs.getList("RobbedBy",Tag.TAG_COMPOUND);var t=new CompoundTag();t.putInt("Day",board);t.putString("Name",robber);t.putString("Seer",LowryTexts.NAMES[saw]);
                if(!q.isSleeping())t.putInt("Down",1);list.add(t);theirs.put("RobbedBy",list);LiteraryVignettes.save(d,q.getUUID(),UntilEvening.PLACE,theirs);
            }else if(LowryBox.catches(saw))LowryBox.caught(p,r,LowryPeople.camp(saw),saw);
            else LowryPeople.witnessed(p,r.base,own,saw,false);
        }
        UntilEvening.save(l,r);return true;
    }

    // ------------------------------------------------------------------------------------------------ for tests
    /** For tests: a thing of this stay's, lent to a reader. */
    public static void lendFor(BlockPos b,ServerPlayer q,ItemStack s){
        var r=UntilEvening.run(b);if(r==null)return;var d=LabyrinthData.get(q.server);var own=LiteraryVignettes.personal(d,q.getUUID(),UntilEvening.PLACE);
        LowryThings.lend(q,s,r.id,own);LiteraryVignettes.save(d,q.getUUID(),UntilEvening.PLACE,own);
    }
    /** For tests: Walt's letter given to a reader, as on day 17. */
    public static void letterFor(BlockPos b,ServerPlayer q){
        var r=UntilEvening.run(b);if(r==null)return;r.letter=q.getUUID();var s=LowryLetter.letter(r);if(!q.getInventory().add(s))q.drop(s,false);
    }
}
