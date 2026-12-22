package io.github.knaitoe.theoldesthouse.labyrinth;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import javax.annotation.Nullable;
import net.minecraft.core.BlockPos;
import net.minecraft.core.component.DataComponents;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.WrittenBookContent;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;

/**
 * 0.4.788, Until Evening, the camp, part 1 (docs/superpowers/specs/2026-12-07-until-evening-the-camp-design.md): the count. The owner:
 * "make sure the player realizes it's their responsibility to keep their 'tribe' warm and fed." Odile has kept a tally on the back of a
 * sheet of the route map since the bus stopped. On day 2, a little into the morning, she gives it to the reader in the building nearest
 * her: she cannot keep it, she says; she would give it all to the boy. It is lent, like everything of the terminal's, but it alone can be
 * set down and picked up by another reader. Opened, it says how things stand now: how each of the six is, who is gone and on what day,
 * each reader on the roll, and what is in the box. A lost count is not replaced.
 */
public final class LowryCount extends Item {
    public LowryCount(Properties p){super(p);}
    /** How far into day 2 Odile hands it over. */
    public static final int AT=600;

    @Override public InteractionResultHolder<ItemStack> use(Level level,Player player,InteractionHand hand){
        var stack=player.getItemInHand(hand);
        if(player instanceof ServerPlayer p)read(p,hand);
        return InteractionResultHolder.sidedSuccess(stack,level.isClientSide());
    }
    /** The count in a reader's hand, written out as things stand in the copy they are in, and opened. Outside one it opens as it was
     * last written. */
    public static void read(ServerPlayer p,InteractionHand hand){
        var stack=p.getItemInHand(hand);if(!stack.is(LowryRegistry.COUNT.get()))return;
        var b=LiteraryVignettes.base(p,UntilEvening.PLACE);var r=b==null?null:UntilEvening.run(b);
        if(r!=null)stack.set(DataComponents.WRITTEN_BOOK_CONTENT,page(p.server,r));
        if(!stack.has(DataComponents.WRITTEN_BOOK_CONTENT))return;
        // 0.4.798: opened on the House's lectern view; the vanilla item view opens only written books, so the count never opened.
        p.inventoryMenu.broadcastChanges();NativeItemReader.open(p,stack,hand);LowryReading.read(p,LowryReading.COUNT);
    }
    /** The count's page for a stay. */
    static WrittenBookContent page(MinecraftServer s,UntilEvening.Run r){
        var odile=r.gone.get(LowryPeople.ODILE);
        String hand=odile==null?"In Odile's hand.":"In Odile's hand to day "+board(odile[0])+". In yours after.";
        var lines=new ArrayList<String>();
        for(int w=0;w<LowryBox.SIX;w++){
            var g=r.gone.get(w);
            lines.add(LowryTexts.NAMES[w]+" - "+(g!=null?"gone, day "+board(g[0]):LowryCamp.word(r.need[w],r.warmth[w])));
        }
        // Each reader on the roll, by their own gauge; a reader's warmth is their own business, and taken as full.
        var d=LabyrinthData.get(s);
        for(var id:r.roll){
            var name=name(s,id);if(name==null)continue;var own=LiteraryVignettes.personal(d,id,UntilEvening.PLACE);
            lines.add(name+" - "+(own.contains(LowryHunger.GAUGE)?LowryCamp.word(own.getInt(LowryHunger.GAUGE),LowryCamp.MAX):"-"));
        }
        return LowryTexts.count(hand,lines,r.box==null?0:LowryBox.count(r.box));
    }
    private static int board(int day){return UntilEvening.BOARD[Math.max(0,Math.min(UntilEvening.BOARD.length-1,day))];}
    static @Nullable String name(MinecraftServer s,UUID id){
        var p=s.getPlayerList().getPlayer(id);if(p!=null)return p.getGameProfile().getName();
        var cache=s.getProfileCache();if(cache==null)return null;return cache.get(id).map(g->g.getName()).orElse(null);
    }

    /** In the waking day of day 2, from {@link #AT}, once: Odile, living, gives the count to the committed reader in the building nearest
     * her. With none there, she waits. */
    static void hand(ServerLevel l,UntilEvening.Run r,List<ServerPlayer> in){
        if(r.counted||r.day<1||r.day>=UntilEvening.LAST||r.dayT()<AT||LowryDeaths.gone(r,LowryPeople.ODILE))return;
        var a=LowryPeople.find(l,r.base,LowryPeople.ODILE);if(a==null||LowryPeople.asleep(a.gesture()))return;
        var room=LowrySite.WAITING_ROOM.move(Vec3.atLowerCornerOf(r.base));
        ServerPlayer to=null;double best=Double.MAX_VALUE;
        for(var p:in){
            if(!p.isAlive()||p.isSpectator()||!r.committed.contains(p.getUUID())||!room.contains(p.position()))continue;
            double d=p.distanceToSqr(a);if(d<best){best=d;to=p;}
        }
        if(to==null)return;
        r.counted=true;
        var line=LowryTexts.left(r,LowryTexts.COUNT_HANDED);a.sayTo(to,LowryTexts.NAMES[LowryPeople.ODILE],line);a.speaks(line);
        var d=LabyrinthData.get(l.getServer());var own=LiteraryVignettes.personal(d,to.getUUID(),UntilEvening.PLACE);
        LowryThings.lend(to,new ItemStack(LowryRegistry.COUNT.get()),r.id,own);LiteraryVignettes.save(d,to.getUUID(),UntilEvening.PLACE,own);
        UntilEvening.save(l,r);
    }
    /** For tests: whether Odile has given the count over in a copy. */
    public static boolean handed(BlockPos b){var r=UntilEvening.run(b);return r!=null&&r.counted;}
}
