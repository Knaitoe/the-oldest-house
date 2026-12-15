package io.github.knaitoe.theoldesthouse.labyrinth;

import io.github.knaitoe.theoldesthouse.TheOldestHouse;
import io.github.knaitoe.theoldesthouse.network.TalkPayload;
import java.util.*;
import java.util.function.Consumer;
import java.util.function.Predicate;
import net.minecraft.nbt.*;
import net.minecraft.server.level.ServerPlayer;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;
import net.neoforged.neoforge.event.server.ServerStoppedEvent;
import net.neoforged.neoforge.event.tick.ServerTickEvent;

/**
 * 0.4.257, the conversation panel (docs/A_PLACE_FOR_YOU_0_4_257.md). One reader's open exchange: who it is with, the lines said
 * so far (the reader's own replies among them) and the replies on offer. The panel only shows it and sends back which reply was
 * chosen; the scene decides the rest. Each offer has its own token, so a reply is honoured once and a stale click does nothing.
 * Closing the panel leaves the exchange waiting; the scene reopens it with {@link #resume} when the reader turns back to whoever
 * it is with. Nothing here is shared with another reader. The open exchange is not saved (a scene keeps its own story and offers its
 * question again), but what the panel showed is kept for the reader's journal (0.4.266, TalkHistory).
 */
@EventBusSubscriber(modid=TheOldestHouse.MOD_ID)
public final class Talk {
    private Talk(){}
    /** A reply: what it says (its intention, in the reader's words), what happens when it is chosen, and whether it is said aloud. */
    public record Reply(String label,Consumer<ServerPlayer> then,boolean spoken){
        public Reply(String label,Consumer<ServerPlayer> then){this(label,then,true);}
    }
    /** Something the reader says: chosen, it shows over their head for anyone near enough to hear (0.4.329, Spoken). */
    public static Reply reply(String label,Consumer<ServerPlayer> then){return new Reply(label,then,true);}
    /** Something the reader does rather than says (take the cup, keep walking, write a word): nobody hears it. */
    public static Reply act(String label,Consumer<ServerPlayer> then){return new Reply(label,then,false);}
    /** The most lines one exchange keeps for the panel; older ones drop off the top. */
    public static final int MAX_LINES=48;

    static final class Exchange {
        final String key,who;int token;boolean ended;
        Predicate<ServerPlayer> available;
        // Only explicitly cast lines move a mouth. The last person clicked might be a different actor entirely.
        final Map<String,UUID> cast=new HashMap<>();
        // A panel can put up two people's lines in a single frame. Keep the first face for a beat.
        UUID lastVoice;String lastText;long lastAt=-1;
        Answer next;
        long disconnectedAt=-1;
        final List<String[]> lines=new ArrayList<>();List<Reply> replies=List.of();
        /** 0.4.266: the exchange as kept for the reader's journal (TalkHistory): its number, where and when, and every line, past the panel's 48. */
        int number;String where="";long day;final List<String[]> all=new ArrayList<>();
        Exchange(String key,String who){this.key=key;this.who=who;}
        Exchange(ServerPlayer p,String key,String who){this(key,who);number=TalkHistory.next(p);where=TalkHistory.where(p);day=TalkHistory.day(p);}
    }
    private record Answer(UUID actor,long cue,long at){}
    private static final Map<UUID,Exchange> OPEN=new HashMap<>();
    private static int tokens=1;
    public static void clearAll(){OPEN.clear();}

    // ------------------------------------------------------------------------------------------------ for scenes
    /** Starts a new exchange with someone, setting aside any other the reader had open. */
    public static void begin(ServerPlayer p,String key,String who){OPEN.put(p.getUUID(),new Exchange(p,key,who));}
    /** Give the speaking part in a panel to the actor in this specific copy of the scene. */
    static void begin(ServerPlayer p,String key,String who,LiteraryActor actor){
        begin(p,key,who);
        cast(p,who,actor.getUUID());
    }
    static void cast(ServerPlayer p,String who,UUID id){
        var e=OPEN.get(p.getUUID());
        if(e!=null&&id!=null&&!who.isEmpty())e.cast.put(who,id);
    }
    /** An encounter may keep its exchange across a disconnect while the same offer is still available. */
    static void beginResumable(ServerPlayer p,String key,String who,Predicate<ServerPlayer> available){
        begin(p,key,who);
        OPEN.get(p.getUUID()).available=available;
    }
    /** The key of the reader's open exchange, or empty. */
    public static String key(ServerPlayer p){var e=OPEN.get(p.getUUID());return e==null?"":e.key;}
    /** A line said in the reader's open exchange (a new one is begun with the speaker if none is). The panel is not sent until {@link #ask} or {@link #end}. */
    public static void line(ServerPlayer p,String speaker,String text){
        var e=OPEN.computeIfAbsent(p.getUUID(),k->new Exchange(p,speaker,speaker));e.lines.add(new String[]{speaker,text});e.all.add(new String[]{speaker,text});
        var id=e.cast.get(speaker);
        if(id!=null){
            long now=p.serverLevel().getGameTime();
            if(e.lastAt==now&&e.lastVoice!=null&&!id.equals(e.lastVoice)
                    &&p.serverLevel().getEntity(e.lastVoice) instanceof LiteraryActor first&&first.speaking()>0){
                // Casey answers over Jude. Leave the transcript immediate and stagger only the performances.
                int beat=Math.min(34,first.speaking());
                first.speaks(e.lastText,beat);
                e.next=new Answer(id,SpeechRhythm.cue(text,SpeechRhythm.MAX),now+beat);
            }else{
                e.next=null;
                voice(p,id,SpeechRhythm.cue(text,SpeechRhythm.MAX));
            }
            e.lastAt=now;e.lastVoice=id;e.lastText=text;
        }else if(!speaker.isEmpty())LiteraryActor.panelLine(p);
        while(e.lines.size()>MAX_LINES)e.lines.removeFirst();while(e.all.size()>TalkHistory.LINES)e.all.removeFirst();
    }
    private static void voice(ServerPlayer p,UUID id,long cue){
        if(p.serverLevel().getEntity(id) instanceof LiteraryActor a&&a.isAlive()&&!a.isInvisible()
                &&a.broadcastToPlayer(p)&&a.distanceToSqr(p)<=24*24){
            a.perform(cue);
            if(a.distanceToSqr(p)<=64)a.spokenTo(p);
        }
    }
    /** Offers replies and opens the panel (or brings an open one up to date). */
    public static void ask(ServerPlayer p,List<Reply> replies){
        var e=OPEN.get(p.getUUID());if(e==null)return;e.replies=List.copyOf(replies);e.ended=replies.isEmpty();e.token=tokens++;send(p,e,true);
    }
    public static void ask(ServerPlayer p,Reply... replies){ask(p,List.of(replies));}
    /** The exchange has said what it had to: the panel stays open to be read, with nothing left to choose. */
    public static void end(ServerPlayer p){ask(p,List.of());}
    /**
     * Whether the reader's open exchange has just set down this line, so its transcript already keeps it (TalkHistory.overheard leaves
     * such a line to the transcript, rather than keeping it twice). Only the last few lines are looked at.
     */
    static boolean holds(ServerPlayer p,String text){
        var e=OPEN.get(p.getUUID());if(e==null)return false;
        for(int i=e.all.size()-1;i>=Math.max(0,e.all.size()-8);i--)if(e.all.get(i)[1].equals(text))return true;
        return false;
    }
    /** Whether the reader has an exchange with replies still open. */
    public static boolean waiting(ServerPlayer p){var e=OPEN.get(p.getUUID());return e!=null&&!e.replies.isEmpty();}
    public static boolean waiting(ServerPlayer p,String key){var e=OPEN.get(p.getUUID());return e!=null&&!e.replies.isEmpty()&&e.key.equals(key);}
    static boolean interrupted(ServerPlayer p,String key){
        var e=OPEN.get(p.getUUID());
        return e!=null&&e.disconnectedAt>=0&&e.key.equals(key);
    }
    /** Reopens this speaker's current question or the end of an interrupted exchange. */
    public static boolean resume(ServerPlayer p,String key){
        var e=OPEN.get(p.getUUID());
        if(e==null||!e.key.equals(key)||e.replies.isEmpty()&&e.disconnectedAt<0)return false;
        if(e.available!=null&&!e.available.test(p)){close(p);return false;}
        if(e.disconnectedAt>=0){
            e.disconnectedAt=-1;
            e.token=tokens++;
        }
        send(p,e,true);
        return true;
    }
    /** Closes the reader's exchange and its panel. */
    public static void close(ServerPlayer p){if(OPEN.remove(p.getUUID())!=null)io.github.knaitoe.theoldesthouse.network.HousePackets.send(p,new TalkPayload(false,new CompoundTag()));}

    // ------------------------------------------------------------------------------------------------ from the panel
    /** A reply from the panel: honoured once, for the offer it was made to, and only while that offer stands. */
    public static void reply(ServerPlayer p,int token,int index){
        var e=OPEN.get(p.getUUID());if(e==null||e.disconnectedAt>=0||e.token!=token||index<0||index>=e.replies.size())return;
        // 0.4.767: an offer outlives its reader's death, and what follows an answer acts on the reader's world where they stand.
        // A reader who has died, or is only watching, answers nothing; the panel is gone from their screen already.
        if(!p.isAlive()||p.isSpectator())return;
        if(e.available!=null&&!e.available.test(p)){close(p);return;}
        e.next=null;e.lastVoice=null;
        var chosen=e.replies.get(index);e.replies=List.of();e.token=tokens++;
        // 0.4.354: what's said comes out as the reader's voice makes it, and the panel shows the reader the same words everyone heard.
        String said=chosen.spoken()?Spoken.voice(p,chosen.label()):chosen.label();
        e.lines.add(new String[]{"",said});
        // 0.4.275: kept marked as the reader's own reply, so it is never taken for a line of narration (the listener offers it back).
        e.all.add(new String[]{"",said,"R"});
        if(chosen.spoken())Spoken.sayAsHeard(p,said);
        chosen.then().accept(p);
        // A reply that asked nothing further leaves the exchange to be read.
        var now=OPEN.get(p.getUUID());if(now==e&&e.replies.isEmpty()&&!e.ended){e.ended=true;send(p,e,false);}
    }

    // ------------------------------------------------------------------------------------------------ for tests
    /** The replies the reader is being offered, in order. */
    public static List<String> replies(ServerPlayer p){var e=OPEN.get(p.getUUID());return e==null?List.of():e.replies.stream().map(Reply::label).toList();}
    /** The open exchange's lines, as "speaker: text" (the reader's own as "you: text"). */
    public static List<String> lines(ServerPlayer p){var e=OPEN.get(p.getUUID());if(e==null)return List.of();return e.lines.stream().map(l->(l[0].isEmpty()?"you":l[0])+": "+l[1]).toList();}
    public static int token(ServerPlayer p){var e=OPEN.get(p.getUUID());return e==null?-1:e.token;}
    /** Chooses the offered reply that starts with these words, as the panel would; false if none does. */
    public static boolean choose(ServerPlayer p,String start){var list=replies(p);for(int i=0;i<list.size();i++)if(list.get(i).startsWith(start)){reply(p,token(p),i);return true;}return false;}

    private static void send(ServerPlayer p,Exchange e,boolean open){
        var t=new CompoundTag();t.putInt("Token",e.token);t.putString("Who",e.who);t.putBoolean("Ended",e.ended);
        var lines=new ListTag();for(var l:e.lines){var line=new CompoundTag();line.putString("S",l[0]);line.putString("T",l[1]);lines.add(line);}t.put("Lines",lines);
        var replies=new ListTag();for(var r:e.replies)replies.add(StringTag.valueOf(r.label()));t.put("Replies",replies);
        io.github.knaitoe.theoldesthouse.network.HousePackets.send(p,new TalkPayload(open,t));
        // What reached the panel is the reader's to keep (TalkHistory), with their own replies.
        TalkHistory.keep(p,e.number,e.who,e.where,e.day,e.all);
    }
    @SubscribeEvent public static void logout(PlayerEvent.PlayerLoggedOutEvent event){
        if(!(event.getEntity() instanceof ServerPlayer p))return;
        var exchange=OPEN.get(p.getUUID());
        if(exchange==null)return;
        if(exchange.available==null)OPEN.remove(p.getUUID());
        else exchange.disconnectedAt=p.server.overworld().getGameTime();
    }

    @SubscribeEvent public static void expire(ServerTickEvent.Post event){
        long now=event.getServer().overworld().getGameTime();
        for(var entry:OPEN.entrySet()){
            var e=entry.getValue();var next=e.next;
            if(next==null||next.at()>now)continue;
            e.next=null;
            var p=event.getServer().getPlayerList().getPlayer(entry.getKey());
            if(p!=null&&p.isAlive()&&!p.isSpectator()&&e.disconnectedAt<0)voice(p,next.actor(),next.cue());
        }
        if(now%20==0)OPEN.values().removeIf(e->e.disconnectedAt>=0&&now-e.disconnectedAt>Truant.APART);
    }

    @SubscribeEvent public static void stopped(ServerStoppedEvent event){clearAll();}
}
