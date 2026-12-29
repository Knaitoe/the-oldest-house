package io.github.knaitoe.theoldesthouse.labyrinth;

import io.github.knaitoe.theoldesthouse.house.Chunks;
import io.github.knaitoe.theoldesthouse.house.HouseWatchers;
import java.util.List;
import javax.annotation.Nullable;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.Pose;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.phys.Vec3;

/**
 * The elk carcasses' shared pursuit, with a separate account for each reader.
 *
 * <p>Aboard: he waits below until the reader has found enough of the dead (or long enough has
 * passed), then comes for them; the only way off is over the side. He will not swim after them:
 * he watches from the rail, then reappears unseen in dry tree cover once the reader is ashore. In the woods
 * he walks a search, runs at anyone he sees, and loses them behind trees and undergrowth. A
 * reader who lies still in the hollow under the carcasses brings him into the cave; he passes the
 * gap twice, crouches at the pile, and leaves. Moving while he is near gives them away. Only a
 * reader who held still and watched his boots go by, then reached the crew's gate, has the
 * account the ending ledger takes.
 *
 * One body, target and attack clock. Each reader has to witness the search for themselves.
 */
public final class ElkHunt {
    public static final int ABOARD = 0, HUNTED = 1, IN_WATER = 2, ASHORE = 3, SEARCH = 4, SPENT = 5, DRAGGED = 6;
    /**
     * The killer's model phases: watching, searching, running, crouched at the pile; and (0.4.120) hacking at a carcass,
     * hauling one, rocked back by a shove, the axe raised, and dragging the reader.
     */
    public static final int WATCH = 0, WALK = 1, RUN = 2, PEER = 3, HACK = 4, HAUL = 5, STAGGER = 6, RAISE = 7, DRAG = 8;
    /** Ticks between his blows (0.4.121: 75, a little quicker than the 90 of 0.4.83). */
    public static final int ATTACK_DELAY=75;
    /** The axe goes up this long before it comes down; a shove in that time stops the blow. */
    public static final int WINDUP = 10;
    /** A shove rocks him back this long, and can only do so this often. */
    public static final int STAGGER_TICKS = 25, SHOVE_EVERY = 50;
    private static final int MEMORY_TICKS=160;
    private static final double SEARCH_SPEED = .75, CHASE_SPEED = 1.35;
    /** Cover the visible body beyond the House's short-range scenery observation rule. */
    private static final double RELOCATION_VIEW_RANGE=128;
    private static final int[][] LANDINGS = {{30, -60, 36, -65}, {-26, -58, -32, -64}, {10, -64, 10, -72}};
    private static final LabyrinthPlace PLACE = LabyrinthPlace.ELK_CARCASSES;

    private ElkHunt() {}

    /** A new crossing starts on the yacht again; facts the reader has already earned are kept. */
    public static void arrive(ServerPlayer p, CompoundTag own) {
        own.remove("ElkWatchedPass");
        own.remove("ElkUnderPile");
        own.remove("ElkPileNoise");
        own.remove("ElkFinishedAt");
        own.putInt("ElkWindup",0);
        own.putInt("ElkStagger",0);
        own.putInt("ElkStage", ABOARD);
        own.putInt("ElkSeenVisit", 0);
        own.putInt("ElkClock", 0);
        own.putBoolean("ElkLanded", false);
        own.putBoolean("ElkResetPending", true);
        own.putInt("ElkRoute", 0);
        own.putInt("ElkEmerge", 0);
        own.putInt("ElkHidden", 0);
        own.putBoolean("ElkBetrayed", false);
        own.putBoolean("ElkHintCrawl", false);
        own.putBoolean("ElkFound", false);
        own.remove("ElkLastSeen");
        own.putBoolean("ElkDraggedThisCrossing", false);
        own.putLong("ElkGraceUntil", 0);
        own.putInt("ElkBurial", 0);
    }

    private static final String TARGET="ElkFocus";
    static boolean aimedAt(LiteraryActor a,ServerPlayer p){
        var t=a.getPersistentData();
        return a.owner().map(p.getUUID()::equals).orElseGet(()->t.hasUUID(TARGET)&&p.getUUID().equals(t.getUUID(TARGET)));
    }
    static ServerPlayer focus(LiteraryActor a,ServerLevel l){
        var id=a.owner().orElseGet(()->a.getPersistentData().hasUUID(TARGET)?a.getPersistentData().getUUID(TARGET):null);
        return id==null?null:l.getServer().getPlayerList().getPlayer(id);
    }
    /** The one reader the shared killer is after now. He does not move with nobody to hunt. */
    public static void hunt(LiteraryActor a,ServerPlayer p){a.getPersistentData().putUUID(TARGET,p.getUUID());}
    /** Keep the first live body on old saves. Unloaded legacy bodies retire on their next tick. */
    public static @Nullable LiteraryActor killer(ServerPlayer p,BlockPos b){
        var d=LabyrinthData.get(p.server);
        var world=LiteraryVignettes.shared(d,PLACE);
        boolean changed=false;
        for(var key:List.copyOf(world.getAllKeys())){
            if(!key.startsWith("Killer_")||!world.hasUUID(key))continue;
            var old=p.serverLevel().getEntity(world.getUUID(key));
            if(!(old instanceof LiteraryActor a)||a.role()!=LiteraryActor.KILLER||!PLACE.id().equals(a.scene()))continue;
            if(!world.hasUUID("Killer")&&a.isAlive()){
                world.putUUID("Killer",a.getUUID());a.bind(PLACE,null);
            }else if(world.hasUUID("Killer")&&!world.getUUID("Killer").equals(a.getUUID()))a.discard();
            world.remove(key);changed=true;
        }
        if(changed)LiteraryVignettes.shared(d,PLACE,world);
        var a=LiteraryVignettes.actor(p,PLACE,"Killer",LiteraryActor.KILLER,ElkCarcassMap.KILLER_START,false);
        if(a!=null){
            if(a.owner().isPresent())a.bind(PLACE,null);
            if(a.isNoAi())a.setNoAi(false);
            var range=a.getAttribute(Attributes.FOLLOW_RANGE);
            if(range!=null&&range.getBaseValue()!=72)range.setBaseValue(72);
        }
        return a;
    }

    private record Reader(ServerPlayer p,CompoundTag own){
        int stage(){return own.getInt("ElkStage");}
    }
    private static double priority(Reader r,BlockPos b,LiteraryActor a){
        var p=r.p();var own=r.own();var now=p.serverLevel().getGameTime();
        if(r.stage()==DRAGGED)return 20000;
        boolean current=aimedAt(a,p);
        if(current&&(own.getInt("ElkWindup")>0||own.getInt("ElkEmerge")>0||own.getInt("ElkStagger")>0))return 15000;
        if(r.stage()==SEARCH)return 12000;
        if(r.stage()==HUNTED&&a.distanceToSqr(p)<12&&sees(p,a,b))return 10000-a.distanceTo(p);
        if(r.stage()==SPENT)return -100;
        if(r.stage()==ASHORE&&own.getBoolean("ElkFound"))return 11000;
        if(r.stage()==ASHORE&&now<own.getLong("ElkGraceUntil"))return -50;
        double bias=(current?2:0)-Math.min(100,a.distanceTo(p));
        if(r.stage()==ASHORE||r.stage()==HUNTED){
            if(sees(p,a,b))return 9000+bias;
            if(own.contains("ElkLastSeen")&&now-own.getLong("ElkLastSeen")<MEMORY_TICKS)
                return 7000-(now-own.getLong("ElkLastSeen"));
            if(r.stage()==ASHORE&&hidden(p,b))return 6000+bias;
            // An unseen reader moving behind a bulkhead cannot steer the search.
            return (r.stage()==ASHORE?5000:4000)+(current?2:0);
        }
        if(r.stage()==IN_WATER)return 3000+bias;
        if(!ElkCarcassMap.aboard(rel(p,b)))return 2000;
        return Integer.bitCount(own.getInt("ElkSeenVisit"))*100+Math.min(99,own.getInt("ThisVisitTicks")/10);
    }

    /** Run one movement/attack decision after all personal clocks have advanced. */
    public static void group(List<ServerPlayer> players){
        if(players.isEmpty())return;
        var first=players.getFirst();
        if(!LabyrinthBuilder.isPlaceReady(first.server,PLACE))return;
        var b=LiteraryVignettes.base(first,PLACE);
        if(b==null)return;
        ElkCarcassMap.topRungs(first.serverLevel(),b);
        var a=killer(first,b);if(a==null)return;
        var d=LabyrinthData.get(first.server);
        var group=players.stream().map(p->new Reader(p,LiteraryVignettes.personal(d,p.getUUID(),PLACE))).toList();
        var brain=a.getPersistentData();
        boolean fresh=group.stream().allMatch(r->r.own().getBoolean("ElkResetPending"));
        if(fresh){
            brain.remove(TARGET);brain.remove("ElkOnLand");brain.remove("AxeDue");brain.remove("ElkShovedAt");
        }
        boolean landed=brain.getBoolean("ElkOnLand")||group.stream().anyMatch(r->r.stage()>=ASHORE&&r.own().getBoolean("ElkLanded"));
        boolean revealed=group.stream().anyMatch(r->r.stage()!=ABOARD);
        for(var r:group){
            var own=r.own();var p=r.p();var pos=rel(p,b);
            if(!fresh)own.putBoolean("ElkResetPending",false);
            // 0.4.852: with him ashore too, for one who comes back aboard to nobody else.
            if((revealed||landed)&&r.stage()==ABOARD)setStage(own,HUNTED);
            // 0.4.826: with him ashore, whoever is still on the yacht is nobody's lead: their own way off it is counted here, alone or not.
            if((group.size()>1||landed)&&r.stage()==HUNTED&&own.getInt("ElkEmerge")==0&&!ElkCarcassMap.aboard(pos)&&(p.isInWater()||pos.y<-.5))setStage(own,IN_WATER);
            if((group.size()>1||landed)&&r.stage()==IN_WATER&&ashore(p,pos)){
                setStage(own,ASHORE);own.remove("ElkLastSeen");own.putBoolean("EscapedYacht",true);own.putInt("ElkLand",0);
            }
            if(landed&&r.stage()==ASHORE)own.putBoolean("ElkLanded",true);
        }
        // Only one physical search. A second hider can make the noise that ends it.
        var searching=group.stream().filter(r->r.stage()==SEARCH).findFirst().orElse(null);
        if(searching!=null&&a.position().distanceToSqr(at(b,ElkCarcassMap.PEER))<16*16){
            for(var other:group){
                if(other.stage()!=ASHORE||!other.own().getBoolean("ElkUnderPile")
                        ||other.own().getLong("ElkGraceUntil")>a.level().getGameTime())continue;
                if(hidden(other.p(),b)&&!shifted(other.p(),other.own())&&!other.own().getBoolean("ElkPileNoise"))continue;
                setStage(searching.own(),ASHORE);
                searching.own().putInt("ElkHidden",0);
                searching.own().remove("ElkWatchedPass");
                // Use the ordinary discovery path, including its reach and attack delay.
                setStage(other.own(),SEARCH);
                other.own().putBoolean("ElkBetrayed",true);
                break;
            }
        }
        var lead=group.stream().filter(r->!landed||r.stage()>=ASHORE)
                .max(java.util.Comparator.comparingDouble(r->priority(r,b,a))).orElse(null);
        if(lead==null){KillerNavigation.stop(a);brain.remove(TARGET);}
        else{
            var own=lead.own();var p=lead.p();
            own.remove("ElkUnderPile");
            own.remove("ElkPileNoise");
            own.remove("ElkWatchedPass");
            if(!aimedAt(a,p)){
                KillerNavigation.stop(a);
                a.setNoGravity(false);
                own.putInt("ElkWindup",0);
                brain.putUUID(TARGET,p.getUUID());
            }
            own.putLong("ElkStrikeAt",Math.max(brain.getLong("AxeDue"),own.getLong("ElkStrikeAt")));
            int before=lead.stage();
            tick(p,b,own,a);
            brain.putLong("AxeDue",own.getLong("ElkStrikeAt"));
            if(own.getBoolean("ElkLanded"))brain.putBoolean("ElkOnLand",true);
            for(var other:group)if(other!=lead){
                var peer=other.p();var record=other.own();
                record.putBoolean("ElkResetPending",false);
                noticeBodies(peer,b,record);
                boolean moving=moved(peer,record);
                if(other.stage()==ABOARD&&lead.stage()==HUNTED)setStage(record,HUNTED);
                record.remove("ElkPileNoise");
                record.putBoolean("ElkUnderPile",other.stage()==ASHORE&&hidden(peer,b));
                if(before==SEARCH&&record.getBoolean("ElkUnderPile")&&!moving){
                    if(ElkCarcassMap.inCave(a.position().subtract(b.getX(),b.getY(),b.getZ()))
                            &&HouseWatchers.sees(peer,a.position().add(0,.2,0)))record.putBoolean("ElkWatchedPass",true);
                    if(own.contains("ElkFinishedAt")&&own.getLong("ElkFinishedAt")==a.level().getGameTime()&&record.getBoolean("ElkWatchedPass")){
                        record.putBoolean("BootsSeen",true);record.putBoolean("PassedSearch",true);setStage(record,SPENT);
                    }
                }else record.remove("ElkWatchedPass");
                if(record.getBoolean("PassedSearch")&&record.getBoolean("BootsSeen")&&ElkCarcassMap.nearEnding(rel(peer,b)))
                    LiteraryVignettes.ready(peer,PLACE,record,"held_still_beneath_the_hides_and_left_by_service_path");
            }
        }
        for(var r:group)LiteraryVignettes.save(d,r.p().getUUID(),PLACE,r.own());
    }

    private static Vec3 rel(ServerPlayer p, BlockPos b) {
        return p.position().subtract(b.getX(), b.getY(), b.getZ());
    }

    private static Vec3 at(BlockPos b, BlockPos rel) {
        return Vec3.atBottomCenterOf(b.offset(rel));
    }

    public static boolean hidden(ServerPlayer p, BlockPos b) {
        return ElkCarcassMap.inHollow(rel(p, b)) && p.getPose() == Pose.SWIMMING;
    }

    /** The reader gets down to crawl in front of the pile (by crouching), and stays down beneath it. */
    public static boolean crawl(ServerPlayer p, BlockPos b, boolean crawling) {
        var r = rel(p, b);
        if(ElkCarcassMap.crawlZone(r))return crawling||p.isShiftKeyDown()||ElkCarcassMap.inHollow(r);
        if(!ElkCarcassMap.nearPorthole(r)||(!crawling&&!p.isShiftKeyDown()))return false;
        int x=r.x<0?-9:9;
        for(int z:new int[]{-1,-3,-5,-10,-16})if(Math.abs(r.z-(z+.5))<.85&&YachtGlazingBlock.opening(p.serverLevel().getBlockState(b.offset(x,1,z))))return true;
        return false;
    }

    private static void tick(ServerPlayer p,BlockPos b,CompoundTag own,LiteraryActor killer){
        Vec3 r = rel(p, b);
        if(KillerNavigation.failed(killer)){
            own.remove("ElkLastSeen");own.putBoolean("ElkFound",false);own.putInt("ElkPause",20);
            own.putInt("ElkWaypoint",Math.floorMod(own.getInt("ElkWaypoint")+1,ElkCarcassMap.patrol().size()));
            if(own.getInt("ElkStage")==SEARCH){setStage(own,ASHORE);own.putInt("ElkHidden",0);own.putInt("ElkPasses",0);}
        }
        int stage = own.getInt("ElkStage");
        own.putInt("ElkClock", own.getInt("ElkClock") + 5);
        if (own.getBoolean("ElkResetPending")) {
            own.putBoolean("ElkResetPending", false);
            KillerNavigation.stop(killer);
            killer.setNoGravity(false);
            killer.moveTo(at(b, ElkCarcassMap.KILLER_START));
            killer.appearance(LiteraryActor.KILLER, WATCH);
        }
        noticeBodies(p, b, own);
        boolean moved = moved(p, own);
        ElkDrag.resume(p, b, own);
        if (stage == DRAGGED) {
            // The drag runs every tick on its own clock; a save in the middle of it wakes the reader where it left them.
            if (!ElkDrag.active(p)) ElkDrag.wake(p, b, own, killer);
            return;
        }
        int stagger = own.getInt("ElkStagger");
        if (stagger > 0) {
            own.putInt("ElkStagger", stagger - 5);
            killer.appearance(LiteraryActor.KILLER, STAGGER);
            return;
        }
        switch (stage) {
            case ABOARD -> {
                KillerNavigation.stop(killer);
                killer.appearance(LiteraryActor.KILLER, WATCH);
                int seen = Integer.bitCount(own.getInt("ElkSeenVisit")), t = own.getInt("ThisVisitTicks");
                boolean topside = r.y > ElkCarcassMap.MAIN - .6;
                if (seen >= 3 && t >= 200 || t >= 1200 || topside && seen >= 2 && t >= 300 || !ElkCarcassMap.aboard(r)) reveal(p, b, killer, own, topside);
            }
            case HUNTED -> {
                if (emerging(b, killer, own)) break;
                if (!ElkCarcassMap.aboard(r) && (p.isInWater() || p.getY() < b.getY() - .5)) { setStage(own, IN_WATER); break; }
                if(sees(p,killer,b)){
                    remember(p,own);
                    chase(p,killer,own,CHASE_SPEED*.92);
                }else{
                    // A lost target cannot aim the axe or supply another path update.
                    own.putInt("ElkWindup",0);
                    searchDeck(b,killer,own);
                }
            }
            case IN_WATER -> {
                if (ElkCarcassMap.aboard(r) && !p.isInWater()) { setStage(own, HUNTED); break; }
                watchFromRail(p, b, killer);
                if (ashore(p, r)) {
                    own.remove("ElkLastSeen");
                    setStage(own, ASHORE);
                    own.putBoolean("EscapedYacht", true);
                    own.putInt("ElkLand", 0);
                }
            }
            case ASHORE -> {
                if (p.serverLevel().getGameTime() < own.getLong("ElkGraceUntil")) leave(b, killer, own);
                else hunt(p, b, killer, own, r, moved);
            }
            case SEARCH -> search(p, b, killer, own, r, moved);
            case SPENT -> {
                if (killer.getNavigation().isDone()) {
                    var shore = ElkCarcassMap.standAt(LANDINGS[0][2], LANDINGS[0][3]);
                    if (killer.position().distanceToSqr(at(b, shore)) > 9) KillerNavigation.request(killer,new Vec3(b.getX() + shore.getX() + .5, b.getY() + shore.getY(), b.getZ() + shore.getZ() + .5), SEARCH_SPEED);
                    else { killer.appearance(LiteraryActor.KILLER, WATCH); killer.getLookControl().setLookAt(b.getX(), b.getY() + 4, b.getZ() - 20); }
                }
            }
            default -> setStage(own, ABOARD);
        }
        if (own.getBoolean("PassedSearch") && own.getBoolean("BootsSeen") && ElkCarcassMap.nearEnding(r))
            LiteraryVignettes.ready(p, PLACE, own, "held_still_beneath_the_hides_and_left_by_service_path");
    }

    /** Loud native interactions remember their actual position for the shared killer. */
    public static void noise(ServerPlayer p,BlockPos at){
        if(!LiteraryVignettes.participant(p)||!LiteraryVignettes.inside(p,PLACE))return;
        var d=LabyrinthData.get(p.server);var own=LiteraryVignettes.personal(d,p.getUUID(),PLACE);
        if(!own.getBoolean("Here")||own.getInt("ElkStage")<ASHORE||own.getInt("ElkStage")==DRAGGED||p.serverLevel().getGameTime()<own.getLong("ElkGraceUntil"))return;
        var world=LiteraryVignettes.shared(d,PLACE);String key="Killer";
        if(!world.hasUUID(key)||!(p.serverLevel().getEntity(world.getUUID(key)) instanceof LiteraryActor a)||a.position().distanceToSqr(at.getCenter())>=32*32)return;
        own.putLong("ElkLastSeen",p.serverLevel().getGameTime());own.putDouble("ElkSeenX",at.getX()+.5);own.putDouble("ElkSeenY",at.getY());own.putDouble("ElkSeenZ",at.getZ()+.5);
        if(own.getBoolean("ElkUnderPile")&&a.distanceToSqr(p)<16*16)own.putBoolean("ElkPileNoise",true);
        if(own.getInt("ElkStage")==SEARCH&&a.distanceToSqr(p)<16*16)own.putBoolean("ElkBetrayed",true);
        LiteraryVignettes.save(d,p.getUUID(),PLACE,own);
    }

    private static void setStage(CompoundTag own, int stage) {
        own.putInt("ElkStage", stage);
        own.putInt("ElkClock", 0);
        // A pause or a leg of the stage before is not served as this one's.
        own.putInt("ElkPause", 0);
        own.putInt("ElkStuck", 0);
        own.putInt("ElkWaypoint", -1);
    }

    /** Horizontal movement since the last look, from positions, not the client-driven velocity. */
    private static boolean shifted(ServerPlayer p,CompoundTag own){
        return own.contains("ElkLastX") && Math.hypot(p.getX() - own.getDouble("ElkLastX"), p.getZ() - own.getDouble("ElkLastZ")) > .12;
    }
    private static boolean moved(ServerPlayer p, CompoundTag own) {
        boolean moved = shifted(p,own);
        own.putDouble("ElkLastX", p.getX());
        own.putDouble("ElkLastZ", p.getZ());
        return moved;
    }

    /** Which of the dead this reader has actually looked at, this crossing and in all. */
    private static void noticeBodies(ServerPlayer p, BlockPos b, CompoundTag own) {
        int visit = own.getInt("ElkSeenVisit"), all = own.getInt("ElkSeenAll");
        for (int i = 0; i < ElkCarcassMap.GUESTS.size(); i++) {
            if ((visit & 1 << i) != 0) continue;
            var body = Vec3.atBottomCenterOf(b.offset(ElkCarcassMap.GUESTS.get(i))).add(0, .3, 0);
            if (p.position().distanceToSqr(body) < 100 && HouseWatchers.sees(p, body)) { visit |= 1 << i; all |= 1 << i; }
        }
        own.putInt("ElkSeenVisit", visit);
        own.putInt("ElkSeenAll", all);
    }

    private static void reveal(ServerPlayer p, BlockPos b, LiteraryActor killer, CompoundTag own, boolean topside) {
        setStage(own, HUNTED);
        var level = p.serverLevel();
        if (topside) {
            // He comes up through the foredeck hatch.
            own.putInt("ElkEmerge", 1);
            killer.setNoGravity(true);
            KillerNavigation.stop(killer);
            killer.moveTo(b.getX() + .5, b.getY() + ElkCarcassMap.LOWER, b.getZ() + ElkCarcassMap.HATCH.getZ() + .5, 180, 0);
            level.playSound(null, b.offset(ElkCarcassMap.HATCH), SoundEvents.WOODEN_TRAPDOOR_OPEN, SoundSource.BLOCKS, 1.2F, .7F);
        } else level.playSound(null, b.offset(3, 0, -24), SoundEvents.WOODEN_DOOR_OPEN, SoundSource.BLOCKS, 1.2F, .6F);
        p.displayClientMessage(Component.literal("He is still aboard."), true);
    }

    /** The slow climb out of the hatch, a block at a time, before he steps onto the deck. */
    private static boolean emerging(BlockPos b, LiteraryActor killer, CompoundTag own) {
        int step = own.getInt("ElkEmerge");
        if (step == 0) return false;
        if (step <= ElkCarcassMap.MAIN) {
            killer.setPos(b.getX() + .5, b.getY() + step, b.getZ() + ElkCarcassMap.HATCH.getZ() + .5);
            killer.appearance(LiteraryActor.KILLER, WATCH);
            own.putInt("ElkEmerge", step + 1);
            return true;
        }
        killer.setNoGravity(false);
        killer.moveTo(at(b, ElkCarcassMap.HATCH_DECK));
        own.putInt("ElkEmerge", 0);
        return false;
    }

    private static void remember(ServerPlayer p,CompoundTag own){
        own.putLong("ElkLastSeen",p.serverLevel().getGameTime());
        own.putDouble("ElkSeenX",p.getX());
        own.putDouble("ElkSeenY",p.getY());
        own.putDouble("ElkSeenZ",p.getZ());
    }

    private static void searchDeck(BlockPos b,LiteraryActor killer,CompoundTag own){
        long now=killer.level().getGameTime();
        if(own.contains("ElkLastSeen")&&now-own.getLong("ElkLastSeen")<MEMORY_TICKS){
            var point=new Vec3(own.getDouble("ElkSeenX"),own.getDouble("ElkSeenY"),own.getDouble("ElkSeenZ"));
            if(killer.position().distanceToSqr(point)>1){
                killer.appearance(LiteraryActor.KILLER,WALK);
                KillerNavigation.request(killer,point,1.1);
                return;
            }
            KillerNavigation.stop(killer);
            killer.appearance(LiteraryActor.KILLER,WATCH);
            return;
        }
        // Sweep the ship's centre line on his own deck, never the hidden player's coordinates.
        own.remove("ElkLastSeen");
        boolean upper=killer.getY()>=b.getY()+ElkCarcassMap.MAIN-.6;
        var end=upper?ElkCarcassMap.HATCH_DECK:ElkCarcassMap.KILLER_START;
        int z=(own.getInt("ElkClock")/160)%2==0?-9:end.getZ();
        var goal=at(b,new BlockPos(0,end.getY(),z));
        if(killer.position().distanceToSqr(goal)<1){
            KillerNavigation.stop(killer);
            killer.appearance(LiteraryActor.KILLER,WATCH);
        }else{
            killer.appearance(LiteraryActor.KILLER,WALK);
            KillerNavigation.request(killer,goal,SEARCH_SPEED);
        }
    }

    /** Runs at the reader and strikes when close. Never anyone else. */
    private static void chase(ServerPlayer p, LiteraryActor killer, CompoundTag own, double speed) {
        killer.appearance(LiteraryActor.KILLER, RUN);
        KillerNavigation.request(killer,p.position(),speed);
        killer.getLookControl().setLookAt(p, 30, 30);
        strike(p, killer, own);
    }

    private static boolean reach(ServerPlayer p, LiteraryActor killer, double range) {
        return !KillerDoors.active(killer) && killer.distanceToSqr(p) <= range && LiteraryVignettes.participant(p)
                && killer.level().clip(new net.minecraft.world.level.ClipContext(killer.getEyePosition(),p.getEyePosition(),net.minecraft.world.level.ClipContext.Block.COLLIDER,net.minecraft.world.level.ClipContext.Fluid.NONE,killer)).getType()==net.minecraft.world.phys.HitResult.Type.MISS;
    }

    /**
     * The axe goes up, then comes down (0.4.120): the wind-up is the reader's moment to shove him or get out of reach. Blows
     * stay a saved ATTACK_DELAY apart. The falling blow reaches a little further than he had to be to start it.
     */
    /**
     * 0.4.121: a blow lands in a spray of blood: a burst of dark red off the struck side, thrown on in the swing's direction,
     * and gouts falling to the ground, with a wet sound. Everyone nearby sees it.
     */
    public static void blood(net.minecraft.server.level.ServerLevel l, net.minecraft.world.entity.LivingEntity victim, net.minecraft.world.entity.Entity from) {
        var chest = victim.position().add(0, victim.getBbHeight() * .62, 0);
        var away = victim.position().subtract(from.position()).multiply(1, 0, 1);
        away = away.lengthSqr() < 1e-4 ? new Vec3(0, 0, 1) : away.normalize();
        var dark = new net.minecraft.core.particles.DustParticleOptions(new org.joml.Vector3f(.42F, .02F, .02F), 1.7F);
        var bright = new net.minecraft.core.particles.DustParticleOptions(new org.joml.Vector3f(.68F, .04F, .03F), 1.2F);
        for (int i = 0; i < 6; i++) {
            var at = chest.add(away.scale(.15 + i * .14)).add(0, -i * .05, 0);
            l.sendParticles(i % 2 == 0 ? dark : bright, at.x, at.y, at.z, 5, .16 + i * .03, .12, .16 + i * .03, 0);
        }
        l.sendParticles(new net.minecraft.core.particles.BlockParticleOption(net.minecraft.core.particles.ParticleTypes.BLOCK, net.minecraft.world.level.block.Blocks.REDSTONE_BLOCK.defaultBlockState()),
                chest.x + away.x * .3, chest.y, chest.z + away.z * .3, 16, .22, .2, .22, .18);
        l.sendParticles(net.minecraft.core.particles.ParticleTypes.DAMAGE_INDICATOR, chest.x, chest.y + .2, chest.z, 3, .2, .1, .2, .1);
        l.playSound(null, victim.blockPosition(), SoundEvents.SLIME_BLOCK_BREAK, SoundSource.HOSTILE, .7F, .55F);
    }

    private static boolean strike(ServerPlayer p, LiteraryActor killer, CompoundTag own) {
        long now = p.serverLevel().getGameTime();
        int windup = own.getInt("ElkWindup");
        if (windup > 0) {
            own.putInt("ElkWindup", windup - 5);
            if (windup - 5 > 0) { killer.appearance(LiteraryActor.KILLER, RAISE); killer.getLookControl().setLookAt(p, 30, 30); return true; }
            own.putLong("ElkStrikeAt", now);
            killer.swing(InteractionHand.MAIN_HAND);
            if (reach(p, killer, 4.6)) {
                p.serverLevel().playSound(null, killer.blockPosition(), SoundEvents.PLAYER_ATTACK_STRONG, SoundSource.HOSTILE, 1, .7F);
                if (p.hurt(p.damageSources().mobAttack(killer), 4)) blood(p.serverLevel(), p, killer);
                if (ElkDrag.active(p)) ElkDrag.mark(own);
            } else ElkDrag.sound(p, killer.position(), SoundEvents.PLAYER_ATTACK_SWEEP, .9F, .55F);
            return true;
        }
        if (now - own.getLong("ElkStrikeAt") < ATTACK_DELAY - WINDUP || !reach(p, killer, 3.4)) return false;
        own.putInt("ElkWindup", WINDUP);
        killer.appearance(LiteraryActor.KILLER, RAISE);
        killer.getLookControl().setLookAt(p, 30, 30);
        ElkDrag.sound(p, killer.position(), SoundEvents.ARMOR_EQUIP_LEATHER, 1, .55F);
        return true;
    }

    /**
     * A blow from his reader (0.4.120). It cannot hurt him, but it pushes him off them: a real shove backward, a stagger
     * that stops a raised axe, and a moment before he can swing again. He can only be rocked this way so often; between
     * times a blow just moves him a little.
     */
    public static void shoved(ServerPlayer p, LiteraryActor killer) {
        var d = LabyrinthData.get(p.server);
        var own = LiteraryVignettes.personal(d, p.getUUID(), PLACE);
        if (own.getInt("ElkStage") == DRAGGED) return;
        long now = p.serverLevel().getGameTime();
        var brain=killer.getPersistentData();
        boolean rock = now - brain.getLong("ElkShovedAt") >= SHOVE_EVERY;
        double force = (rock ? .85 : .3) * (p.getMainHandItem().isEmpty() ? .7 : 1);
        KillerNavigation.stop(killer);
        killer.knockback(force, p.getX() - killer.getX(), p.getZ() - killer.getZ());
        killer.hasImpulse = true;
        ElkDrag.sound(p, killer.position(), SoundEvents.PLAYER_ATTACK_KNOCKBACK, 1, .75F);
        if (rock) {
            brain.putLong("ElkShovedAt",now);
            brain.putUUID(TARGET,p.getUUID());
            brain.putLong("AxeDue",now-ATTACK_DELAY+WINDUP+40);
            own.putLong("ElkShovedAt", now);
            own.putInt("ElkStagger", STAGGER_TICKS);
            own.putInt("ElkWindup", 0);
            own.putLong("ElkStrikeAt", Math.max(own.getLong("ElkStrikeAt"), now - ATTACK_DELAY + WINDUP + 40));
            killer.appearance(LiteraryActor.KILLER, STAGGER);
            ElkDrag.sound(p, killer.position(), SoundEvents.GRAVEL_STEP, 1, .6F);
            if (!own.getBoolean("ElkShoveHint")) {
                own.putBoolean("ElkShoveHint", true);
                p.displayClientMessage(Component.literal("He rocks back a step. It does nothing to him."), true);
            }
        }
        // Whatever he was doing, he knows where they are now.
        own.putInt("ElkWork", 0);
        own.putLong("ElkLastSeen", now);
        own.putDouble("ElkSeenX", p.getX());
        own.putDouble("ElkSeenY", p.getY());
        own.putDouble("ElkSeenZ", p.getZ());
        LiteraryVignettes.save(d, p.getUUID(), PLACE, own);
    }

    private static boolean ashore(ServerPlayer p, Vec3 r) {
        return !p.isInWater() && p.onGround() && !ElkCarcassMap.aboard(r);
    }

    private static void watchFromRail(ServerPlayer p, BlockPos b, LiteraryActor killer) {
        killer.appearance(LiteraryActor.KILLER, WATCH);
        BlockPos best = null;
        double bestDistance = Double.MAX_VALUE;
        for (int z = 0; z >= -40; z -= 2) {
            int hw = ElkCarcassMap.halfBeam(z) - 1;
            for (int x : new int[]{-hw, hw}) {
                var rail = new BlockPos(x, ElkCarcassMap.MAIN, z);
                double d = at(b, rail).distanceToSqr(p.position());
                if (d < bestDistance) { bestDistance = d; best = rail; }
            }
        }
        if (best != null && killer.position().distanceToSqr(at(b, best)) > 2.5)
            KillerNavigation.request(killer,new Vec3(b.getX() + best.getX() + .5, b.getY() + best.getY(), b.getZ() + best.getZ() + .5), 1.0);
        killer.getLookControl().setLookAt(p, 20, 20);
    }

    /** Whether he can see the reader: in front of him, in the open, within reach of his eyes. */
    private static boolean sees(ServerPlayer p, LiteraryActor killer, BlockPos b) {
        if (WorkPrint.unseen(p) || hidden(p, b) || !LiteraryVignettes.participant(p) || killer.distanceToSqr(p)>9&&CarcassHunt.concealed(p,b)) return false;
        double range = p.isShiftKeyDown() ? (cover(p) ? 5 : 12) : 28;
        // Bent over his work he sees only what is close and in front of him.
        boolean busy = killer.phase() == HACK || killer.phase() == HAUL;
        if (busy) range = Math.min(range, 9);
        Vec3 to = p.getEyePosition().subtract(killer.getEyePosition());
        double d = to.length();
        if (d > range) return false;
        if (d > (busy ? 3 : 5) && killer.getLookAngle().dot(to.scale(1 / d)) < (busy ? .55 : .2)) return false;
        return killer.hasLineOfSight(p);
    }

    private static boolean cover(ServerPlayer p) {
        var at = p.blockPosition();
        var s = p.serverLevel().getBlockState(at);
        return !s.isAir() && !s.isCollisionShapeFullBlock(p.serverLevel(), at) || p.serverLevel().getBlockState(at.above()).is(net.minecraft.tags.BlockTags.LEAVES);
    }

    private static void hunt(ServerPlayer p, BlockPos b, LiteraryActor killer, CompoundTag own, Vec3 r, boolean moved) {
        var level = p.serverLevel();
        if (!own.getBoolean("ElkLanded")) {
            own.putInt("ElkLand", own.getInt("ElkLand") + 5);
            killer.appearance(LiteraryActor.KILLER, WATCH);
            killer.getLookControl().setLookAt(p, 20, 20);
            if (own.getInt("ElkLand") < 40 || !land(p,b,killer,own)) return;
        }
        if (hidden(p, b) && own.getBoolean("ElkFound")) {
            // Found: he crouches at the gap and reaches in under the hides until the reader gets out.
            var peer = at(b, ElkCarcassMap.PEER);
            if (killer.position().distanceToSqr(peer) > 4) { killer.appearance(LiteraryActor.KILLER, RUN); KillerNavigation.request(killer,new Vec3(peer.x, peer.y, peer.z), CHASE_SPEED); }
            else {
                KillerNavigation.stop(killer);
                killer.appearance(LiteraryActor.KILLER, PEER);
                killer.getLookControl().setLookAt(p, 30, 30);
                long now = level.getGameTime();
                if (now - own.getLong("ElkStrikeAt") >= ATTACK_DELAY) {
                    own.putLong("ElkStrikeAt", now);
                    killer.swing(InteractionHand.MAIN_HAND);
                    if (p.hurt(p.damageSources().mobAttack(killer), 3)) blood(p.serverLevel(), p, killer);
                    if (ElkDrag.active(p)) ElkDrag.mark(own);
                }
            }
            return;
        }
        if (!hidden(p, b)) own.putBoolean("ElkFound", false);
        if (hidden(p, b)) {
            if (moved) { own.putInt("ElkHidden", 0); return; }
            own.putInt("ElkHidden", own.getInt("ElkHidden") + 5);
            if (own.getInt("ElkHidden") == 5 && own.contains("ElkLastSeen") && level.getGameTime() - own.getLong("ElkLastSeen") < 60 && killer.distanceTo(p) < 12)
                own.putBoolean("ElkBetrayed", true); // he saw where they went
            if (own.getInt("ElkHidden") >= 60) {
                setStage(own, SEARCH);
                own.putInt("ElkRoute", 0);
                own.putInt("ElkPasses", 0);
                // A long walk is cut short out of sight: the reader is in the dark under the pile.
                if (killer.position().distanceToSqr(at(b, ElkCarcassMap.MOUTH)) > 70 * 70) {
                    var near = ElkCarcassMap.standAt(2, -167);
                    var point=at(b,near);
                    if(!watched(level,killer,killer.position())&&!watched(level,killer,point)&&level.noCollision(killer,killer.getBoundingBox().move(point.subtract(killer.position())))){
                        KillerNavigation.stop(killer);killer.moveTo(point);
                    }
                }
            }
            return;
        }
        own.putInt("ElkHidden", 0);
        if (ElkCarcassMap.crawlZone(r) && !own.getBoolean("ElkHintCrawl") && p.getPose() != Pose.SWIMMING) {
            own.putBoolean("ElkHintCrawl", true);
            p.displayClientMessage(Component.literal("There is room under the hides."), true);
        }
        long now = level.getGameTime();
        if (sees(p, killer, b)) {
            remember(p,own);
            chase(p, killer, own, CHASE_SPEED);
            return;
        }
        if (strike(p, killer, own)) return;
        if (own.contains("ElkLastSeen") && now - own.getLong("ElkLastSeen") < MEMORY_TICKS) {
            // Where they were last seen, then a look round.
            killer.appearance(LiteraryActor.KILLER, WALK);
            KillerNavigation.request(killer,new Vec3(own.getDouble("ElkSeenX"), own.getDouble("ElkSeenY"), own.getDouble("ElkSeenZ")), 1.1);
            return;
        }
        patrol(p, b, killer, own);
    }

    /** Every actual camera, including spectators, protects a visible body from relocation. */
    private static boolean watched(ServerLevel level,LiteraryActor killer,Vec3 feet){
        for(var reader:level.players()){
            if(reader.isSleeping())continue;
            for(double height:new double[]{.2,killer.getEyeHeight(),killer.getBbHeight()-.1}){
                var point=feet.add(0,height,0);var to=point.subtract(reader.getEyePosition());double distance=to.length();
                if(distance>RELOCATION_VIEW_RANGE)continue;
                if(distance>1.5&&reader.getLookAngle().dot(to.scale(1/distance))<.26)continue;
                var hit=level.clip(new net.minecraft.world.level.ClipContext(reader.getEyePosition(),point,net.minecraft.world.level.ClipContext.Block.VISUAL,net.minecraft.world.level.ClipContext.Fluid.NONE,reader){
                    @Override public net.minecraft.world.phys.shapes.VoxelShape getBlockShape(net.minecraft.world.level.block.state.BlockState block,net.minecraft.world.level.BlockGetter world,BlockPos pos){
                        if(block.is(LiteraryRegistry.YACHT_WINDOW.get())||block.is(LiteraryRegistry.YACHT_PORTHOLE.get())||block.is(net.minecraft.world.level.block.Blocks.GLASS)||block.getBlock() instanceof net.minecraft.world.level.block.StainedGlassBlock||block.getBlock() instanceof net.minecraft.world.level.block.StainedGlassPaneBlock||block.is(net.minecraft.world.level.block.Blocks.GLASS_PANE))return net.minecraft.world.phys.shapes.Shapes.empty();
                        return super.getBlockShape(block,world,pos);
                    }
                });
                if(hit.getType()==net.minecraft.world.phys.HitResult.Type.MISS||hit.getBlockPos().distManhattan(net.minecraft.core.BlockPos.containing(point))<=1)return true;
            }
        }return false;
    }
    /** The original killer reaches dry, rooted tree cover only while both ends are unseen. */
    public static boolean land(ServerPlayer p,BlockPos b,LiteraryActor killer,CompoundTag own){
        var level=p.serverLevel();if(watched(level,killer,killer.position()))return false;
        var r=rel(p,b);Vec3 best=null;double score=Double.MAX_VALUE;
        for(int z=Math.max(-230,(int)r.z-32);z<=Math.min(-82,(int)r.z+32);z+=3)for(int x=Math.max(-56,(int)r.x-32);x<=Math.min(56,(int)r.x+32);x+=3){
            if(!ElkCarcassMap.wooded(x,z)||ElkCarcassMap.lakeWater(x,z)||ElkCarcassMap.stream(x,z))continue;
            var at=b.offset(ElkCarcassMap.standAt(x,z));if(!Chunks.column(level,at)||!level.getFluidState(at).isEmpty()||level.getBlockState(at.below()).getCollisionShape(level,at.below()).isEmpty())continue;
            var point=Vec3.atBottomCenterOf(at);double distance=point.distanceTo(p.position());if(distance<12||distance>45)continue;
            boolean cover=false;
            for(var branch:BlockPos.betweenClosed(at.offset(-3,0,-3),at.offset(3,3,3)))if(level.getBlockState(branch).is(net.minecraft.tags.BlockTags.LOGS)||level.getBlockState(branch).is(net.minecraft.tags.BlockTags.LEAVES)){cover=true;break;}
            if(!cover||!level.noCollision(killer,killer.getBoundingBox().move(point.subtract(killer.position())))||watched(level,killer,point))continue;
            double value=Math.abs(distance-24);if(value<score){score=value;best=point;}
        }
        if(best==null)return false;
        KillerNavigation.stop(killer);killer.setNoGravity(false);killer.moveTo(best);killer.appearance(LiteraryActor.KILLER,WATCH);
        own.putBoolean("ElkLanded",true);own.putInt("ElkWaypoint",-1);own.putInt("ElkPause",30);
        return true;
    }

    private static void patrol(ServerPlayer p, BlockPos b, LiteraryActor killer, CompoundTag own) {
        if (own.getInt("ElkWork") > 0 && work(p, b, killer, own)) return;
        List<BlockPos> points = ElkCarcassMap.patrol();
        int i = own.getInt("ElkWaypoint");
        if (i < 0 || i >= points.size()) {
            // Begin from wherever he came ashore.
            i = nearest(points, killer.position().subtract(b.getX(), b.getY(), b.getZ()));
            own.putInt("ElkWaypoint", i);
        }
        var target = at(b, points.get(i));
        int pause = own.getInt("ElkPause");
        if (pause > 0) {
            own.putInt("ElkPause", pause - 5);
            killer.appearance(LiteraryActor.KILLER, WATCH);
            KillerNavigation.stop(killer);
            return;
        }
        if (killer.position().distanceToSqr(target) < 6) {
            own.putInt("ElkPause", 40 + p.getRandom().nextInt(50));
            // Between legs he often goes back to the dead nearby: hacking at one, or hauling one off to the cave.
            int job = nearestWork(b, killer);
            if (job >= 0 && p.getRandom().nextInt(3) > 0) { own.putInt("ElkWork", job + 1); own.putInt("ElkWorkTicks", 0); own.putInt("ElkPause", 0); }
            // Every other leg he drifts toward the part of the valley the reader is in.
            int next = (i + 1) % points.size();
            if (p.getRandom().nextBoolean()) next = nearest(points, p.position().subtract(b.getX(), b.getY(), b.getZ()), i);
            own.putInt("ElkWaypoint", next);
            own.putDouble("ElkStuckX", killer.getX());
            own.putDouble("ElkStuckZ", killer.getZ());
            own.putInt("ElkStuck", 0);
            return;
        }
        killer.appearance(LiteraryActor.KILLER, WALK);
        if (killer.getNavigation().isDone()) KillerNavigation.request(killer,new Vec3(target.x, target.y, target.z), SEARCH_SPEED);
    }

    private static int nearestWork(BlockPos b, LiteraryActor killer) {
        int best = -1;
        double bestDistance = 40 * 40;
        for (int i = 0; i < ElkCarcassMap.WORK.size(); i++) {
            double distance = at(b, ElkCarcassMap.WORK.get(i).feet()).distanceToSqr(killer.position());
            if (distance < bestDistance) { bestDistance = distance; best = i; }
        }
        return best;
    }

    /**
     * His idle work (0.4.120), the times between his attention to the reader. At a hacking place he stands over a carcass
     * and chops at it for a while. At a hauling place he takes one by a leg and drags it off down the trail into the cave,
     * where he lets it go. He starts a haul only while nobody can see him take it up, and the reader alone hears and sees
     * any of it. Returns false once the work is done.
     */
    private static boolean work(ServerPlayer p, BlockPos b, LiteraryActor killer, CompoundTag own) {
        int index = own.getInt("ElkWork") - 1;
        if (index < 0 || index >= ElkCarcassMap.WORK.size()) { own.putInt("ElkWork", 0); return false; }
        var job = ElkCarcassMap.WORK.get(index);
        var level = p.serverLevel();
        int ticks = own.getInt("ElkWorkTicks");
        if (ticks == 0) {
            var feet = at(b, job.feet());
            if (killer.position().distanceToSqr(feet) > 2.2) {
                killer.appearance(LiteraryActor.KILLER, WALK);
                if (killer.getNavigation().isDone()) KillerNavigation.request(killer, feet, SEARCH_SPEED);
                own.putInt("ElkWorkWalk", own.getInt("ElkWorkWalk") + 5);
                if (own.getInt("ElkWorkWalk") > 600) { own.putInt("ElkWork", 0); own.putInt("ElkWorkWalk", 0); return false; }
                return true;
            }
            if (job.haul() && watched(level, killer, killer.position())) { killer.appearance(LiteraryActor.KILLER, WATCH); return true; }
            KillerNavigation.stop(killer);
            own.putInt("ElkWorkWalk", 0);
            own.putInt("ElkWorkLength", job.haul() ? 0 : 140 + p.getRandom().nextInt(90));
        }
        own.putInt("ElkWorkTicks", ticks + 5);
        var work = job.at().add(b.getX(), b.getY(), b.getZ());
        if (!job.haul()) {
            killer.appearance(LiteraryActor.KILLER, HACK);
            killer.getLookControl().setLookAt(work.x, work.y, work.z);
            if (ticks % 20 == 10) {
                killer.swing(InteractionHand.MAIN_HAND);
                ElkDrag.sound(p, work, SoundEvents.PLAYER_ATTACK_STRONG, .8F, .55F + p.getRandom().nextFloat() * .1F);
                ElkDrag.sound(p, work, SoundEvents.SLIME_SQUISH_SMALL, .9F, .5F);
                level.sendParticles(p, new net.minecraft.core.particles.DustParticleOptions(new org.joml.Vector3f(.42F, .05F, .04F), 1.1F), true, work.x, work.y, work.z, 7, .25, .15, .25, .02);
            }
            if (ticks + 5 >= own.getInt("ElkWorkLength")) { own.putInt("ElkWork", 0); own.putInt("ElkPause", 20); }
            return true;
        }
        // Hauling: down the trail to the mouth and in, slow under the weight.
        var inside = at(b, ElkCarcassMap.CAVE_ENTRY);
        if (killer.position().distanceToSqr(inside) < 4 || ticks > 2400) {
            killer.appearance(LiteraryActor.KILLER, WALK);
            own.putInt("ElkWork", 0);
            own.putInt("ElkWaypoint", -1);
            own.putInt("ElkPause", 30);
            return false;
        }
        killer.appearance(LiteraryActor.KILLER, HAUL);
        if (killer.getNavigation().isDone()) KillerNavigation.request(killer, inside, .55);
        if (ticks % 15 == 0) ElkDrag.sound(p, killer.position(), SoundEvents.ROOTED_DIRT_STEP, .8F, .55F);
        return true;
    }

    /** After the drag: out of the cave, unhurried, then back to his round. */
    private static void leave(BlockPos b, LiteraryActor killer, CompoundTag own) {
        var out = at(b, route(ROUTE.length - 1));
        if (killer.position().distanceToSqr(out) < 6) { KillerNavigation.stop(killer); killer.appearance(LiteraryActor.KILLER, WATCH); return; }
        killer.appearance(LiteraryActor.KILLER, WALK);
        if (killer.getNavigation().isDone()) KillerNavigation.request(killer, out, SEARCH_SPEED);
    }

    private static int nearest(List<BlockPos> points, Vec3 rel) {
        return nearest(points, rel, -1);
    }

    private static int nearest(List<BlockPos> points, Vec3 rel, int except) {
        int best = 0;
        double bestDistance = Double.MAX_VALUE;
        for (int i = 0; i < points.size(); i++) {
            if (i == except) continue;
            double d = Vec3.atBottomCenterOf(points.get(i)).distanceToSqr(rel);
            if (d < bestDistance) { bestDistance = d; best = i; }
        }
        return best;
    }

    /** Route through the cave: in, past the gap twice, a crouch at the pile, and out again. */
    private static final BlockPos[] ROUTE = {ElkCarcassMap.MOUTH, ElkCarcassMap.CAVE_ENTRY, ElkCarcassMap.PASS_WEST, ElkCarcassMap.PASS_EAST,
            ElkCarcassMap.PEER, ElkCarcassMap.CAVE_ENTRY, ElkCarcassMap.MOUTH, ElkCarcassMap.CAVE_EXIT};

    private static BlockPos route(int i) {
        var p = ROUTE[i];
        return p == ElkCarcassMap.CAVE_EXIT ? ElkCarcassMap.standAt(p.getX(), p.getZ()) : p;
    }

    private static void search(ServerPlayer p, BlockPos b, LiteraryActor killer, CompoundTag own, Vec3 r, boolean moved) {
        var level = p.serverLevel();
        int i = own.getInt("ElkRoute");
        boolean near = killer.position().distanceToSqr(at(b, ElkCarcassMap.PEER)) < 16 * 16;
        boolean stillHidden = hidden(p, b);
        // Giving themselves away: moving, or leaving the hollow, while he is close; or he saw them go in.
        if (near && (moved || !stillHidden) || own.getBoolean("ElkBetrayed")) {
            own.putBoolean("ElkBetrayed", false);
            own.putBoolean("ElkFound", stillHidden);
            own.putInt("ElkHidden", 0);
            level.playSound(null, killer.blockPosition(), SoundEvents.MUD_HIT, SoundSource.HOSTILE, 1.4F, .6F);
            p.displayClientMessage(Component.literal("He heard you."), true);
            setStage(own, ASHORE);
            own.putLong("ElkLastSeen", level.getGameTime());
            own.putDouble("ElkSeenX", p.getX());
            own.putDouble("ElkSeenY", p.getY());
            own.putDouble("ElkSeenZ", p.getZ());
            KillerNavigation.request(killer,new Vec3(b.getX() + ElkCarcassMap.PEER.getX() + .5, b.getY() + ElkCarcassMap.CAVE_Y, b.getZ() + ElkCarcassMap.PEER.getZ() + .5), CHASE_SPEED);
            return;
        }
        if (!stillHidden && !near) {
            // Left the hollow before he came: he keeps hunting, starting near the cave.
            setStage(own, ASHORE);
            return;
        }
        if (stillHidden && ElkCarcassMap.inCave(killer.position().subtract(b.getX(), b.getY(), b.getZ()))
                && HouseWatchers.sees(p, killer.position().add(0, .2, 0))) own.putBoolean("BootsSeen", true);
        var target = at(b, route(i));
        int pause = own.getInt("ElkPause");
        if (pause > 0) {
            own.putInt("ElkPause", pause - 5);
            KillerNavigation.stop(killer);
            if (ROUTE[i] == ElkCarcassMap.PEER) {
                killer.appearance(LiteraryActor.KILLER, PEER);
                killer.getLookControl().setLookAt(b.getX() + ElkCarcassMap.GAP_X0 + 1, b.getY() + ElkCarcassMap.CAVE_Y, b.getZ() + ElkCarcassMap.GAP_Z + .5);
                if (pause == 30) level.playSound(null, killer.blockPosition(), SoundEvents.MUD_STEP, SoundSource.HOSTILE, 1, .5F);
            } else killer.appearance(LiteraryActor.KILLER, WATCH);
            if (pause - 5 <= 0) { own.putInt("ElkRoute", i + 1); if (ROUTE[i] == ElkCarcassMap.PASS_WEST || ROUTE[i] == ElkCarcassMap.PASS_EAST) own.putInt("ElkPasses", own.getInt("ElkPasses") + 1); }
            return;
        }
        if (killer.position().distanceToSqr(target) < (i == ROUTE.length - 1 ? 9 : 1.8)) {
            if (i == ROUTE.length - 1) {
                own.putLong("ElkFinishedAt",level.getGameTime());
                own.putBoolean("PassedSearch", true);
                if (own.getBoolean("BootsSeen")) {
                    setStage(own, SPENT);
                    p.displayClientMessage(Component.literal("The boots do not come back. The crew's path leads on to their gate."), true);
                } else {
                    setStage(own, ASHORE);
                    own.putInt("ElkWaypoint", -1);
                    p.displayClientMessage(Component.literal("You never saw him go."), true);
                }
                return;
            }
            own.putInt("ElkPause", ROUTE[i] == ElkCarcassMap.PEER ? 70 : ROUTE[i] == ElkCarcassMap.PASS_WEST || ROUTE[i] == ElkCarcassMap.PASS_EAST ? 20 : 5);
            return;
        }
        killer.appearance(LiteraryActor.KILLER, WALK);
        KillerNavigation.request(killer,new Vec3(target.x, target.y, target.z), i <= 1 ? 1.0 : SEARCH_SPEED);
    }
}
