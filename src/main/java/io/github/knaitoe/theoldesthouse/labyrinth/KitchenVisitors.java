package io.github.knaitoe.theoldesthouse.labyrinth;

import io.github.knaitoe.theoldesthouse.TheOldestHouse;
import io.github.knaitoe.theoldesthouse.house.HouseDimensions;
import io.github.knaitoe.theoldesthouse.house.HouseSavedData;
import io.github.knaitoe.theoldesthouse.house.HouseWatchers;
import io.github.knaitoe.theoldesthouse.house.HouseWriting;
import java.util.ArrayList;
import java.util.EnumSet;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import javax.annotation.Nullable;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ItemParticleOption;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.StringTag;
import net.minecraft.nbt.Tag;
import net.minecraft.network.chat.Component;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.SimpleMenuProvider;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.LecternMenu;
import net.minecraft.world.inventory.SimpleContainerData;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.DoorBlock;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.server.ServerStoppedEvent;
import net.neoforged.neoforge.event.tick.ServerTickEvent;
import io.github.knaitoe.theoldesthouse.labyrinth.KitchenCooking.Cook;
import io.github.knaitoe.theoldesthouse.labyrinth.KitchenCooking.Dish;
import io.github.knaitoe.theoldesthouse.labyrinth.KitchenCooking.Seasoning;
import io.github.knaitoe.theoldesthouse.labyrinth.KitchenCooking.Texture;

/**
 * 0.4.331: people who come into the familiar kitchen (docs/KITCHEN_0_4_331.md). The owner: "Add NPCs that visit the kitchen? Truant?
 * Holloway? Maybe unnamed NPCs – other travelers, or NPCs from the lengthier vignettes? There are some NPCs that claim to leave their
 * homes or houses."
 * <p>
 * While someone is in the kitchen, now and then someone else comes in, sits at the table a while and goes:
 * Johnny, from his places; Holloway, while he lives; the tenant from Vacant Possession, once a reader in the kitchen has carried the
 * last of their things down; and someone passing through, another person lost in the House. One at a time, the same one for
 * everybody there. They can be talked to, and they take food: each answers to its broad strokes ({@link KitchenCooking}) in their own
 * way, remembers what each reader gave them, and the first time a reader cooks them something they love, tells that reader something
 * about themselves. What they ate, who made it and what they said is written in the kitchen's book on the counter, for anyone.
 * <p>
 * Nothing here frightens anyone, and nothing is a story: no Witness, no account.
 * <p>
 * 0.4.600 (the cast checks, run on the kitchen): they come and go by the kitchen's own door, which opens for them and is shut
 * behind them. Nobody is made where a reader can see, and nobody is put away where a reader can see: a visitor is made in the
 * passage behind the shut door, and is gone from there once it has shut behind them again ({@link #behind}, {@link #doorFor}).
 * Until now they were made a step inside one of the far doors, with a door's sound and no door opening, and were gone at it the
 * same way. Getting up, they walk from where they are; they used to be put a step back from their chair, or at it from the
 * doorway. And there is one of each of them: Johnny does not come while he is with somebody in a hall of his own, nor Holloway
 * while somebody is at his camp, and each gets up and goes if somebody finds him there ({@link #elsewhere}).
 */
@EventBusSubscriber(modid=TheOldestHouse.MOD_ID)
public final class KitchenVisitors {
    private KitchenVisitors(){}
    public static final String STATE="kitchen_visitors_0331",SHARED="Shared",BOOK_TAG="the_oldest_house_kitchen_book";
    public static final int JOHNNY=100,HOLLOWAY=101,TENANT=102,TRAVELLER=103;
    public static boolean visitor(int phase){return phase>=JOHNNY&&phase<=TRAVELLER;}
    /** In seconds of time with someone in the kitchen: the first visit, the gap between visits, how long one stays, and after eating. */
    public static final int FIRST=40,GAP=180,GAP_SPREAD=120,STAY=150,AFTER_MEAL=60,MEALS=2,WALK_LIMIT=15;
    public static final BlockPos BOOK=new BlockPos(-5,0,-2);
    static final int ARRIVING=1,SEATED=2,LEAVING=3;

    /** What someone likes and does not, by stroke. */
    record Palate(Set<Texture> likeT,Set<Seasoning> likeS,Set<Cook> likeC,Set<Texture> hateT,Set<Seasoning> hateS,Set<Cook> hateC){}
    /**
     * Everything a visitor says. 0.4.800 (the owner's playtest notes): pools in place of single lines, turned over as a reader talks to
     * them. What they remember of the last meal goes by how it went: {@code fondly} for one they loved, {@code fair} for one that was all
     * right, {@code sore} for one that was wrong; each takes the strokes of the dish. {@code regular} is for a reader who has fed them
     * {@link #REGULAR} times or more.
     */
    record Voice(String name,String book,List<String> greet,List<String> fondly,List<String> fair,List<String> sore,List<String> hungry,List<String> history,
                 List<String> loved,List<String> good,List<String> polite,Map<Object,String> dislike,String underdone,String burnt,String full,String refuse,
                 List<String> stay,List<String> leaving,List<String> regular,String story){}
    record Visitor(int phase,Palate palate,Voice voice){}
    /** Meals from one reader before a visitor knows them for it. */
    public static final int REGULAR=3;

    static final List<Visitor> CAST=List.of(
        new Visitor(JOHNNY,new Palate(EnumSet.of(Texture.CRISP),EnumSet.of(Seasoning.SHARP,Seasoning.SALTY),EnumSet.of(Cook.WELL_DONE,Cook.BURNT),EnumSet.of(Texture.CREAMY),EnumSet.of(Seasoning.SWEET),EnumSet.noneOf(Cook.class)),
            new Voice("Johnny","Johnny",
                List.of("Is there coffee? No. Fine. I'll sit.","Don't get up. I know where the chairs are.","Somebody left the light on in here. I followed it.",
                        "I was passing. I'm always passing."),
                List.of("You again. Last time it was %s. I've been thinking about it.","You did me %s last time. I'd have that again.",
                        "I keep tasting %s. That was you, wasn't it."),
                List.of("Last time it was %s. It was fine. I'm not complaining.","You gave me %s. I ate all of it. From me that's a review."),
                List.of("Last time it was %s. I've had worse. I've had better, too.","You gave me %s last time. I'm braver now."),
                List.of("I don't really eat. I graze. Something with an edge to it, if you're making something.","Pickles. Anything sharp. Something that bites back.",
                        "If it's crisp, I'll eat it. If it's soft, I'll still eat it, but I'll talk about it."),
                List.of("I worked in a shop once where the only food was what the place next door threw out at closing. Pickles, mostly. I got a taste for it.",
                        "There's a counter I keep meaning to go back to. Eight stools. I can't remember the street.",
                        "I keep ending up in other people's kitchens. I don't mind. Nobody asks you anything in a kitchen.",
                        "I used to sleep on a night bus that went round and round. Cheapest bed in the city. You learn the stops in your sleep.",
                        "There's a hall I keep going back to. It's the same every time. I'm not."),
                List.of("Oh, that's got teeth. Good.","That's it. That's the thing.","Now that bites back. Thank you."),
                List.of("Yeah. That's all right.","Not bad. Not bad at all.","I'd eat that again."),
                List.of("Thanks. Really.","Thanks. It's food. I mean that kindly."),
                Map.of(Seasoning.SWEET,"Too sweet. Like being talked down to.",Texture.CREAMY,"It's like eating a pillow. I'll finish it."),
                "Still cold in the middle. I've had worse. Recently.","Burnt on the bottom. Honestly? Fine.",
                "I couldn't. I mean it.","I'll pass.",
                List.of("Thanks. I might.","Careful. I take people up on that.","I'll stay till the light changes."),
                List.of("Somewhere to be. Probably not, but still.","I'll let myself out. I always do.","Right. Thanks for the chair."),
                List.of("You keep feeding me. People will talk.","This is getting to be a habit. I don't have many good ones."),
                "The best thing I ever ate was at four in the morning, out of a paper tray, on a curb, with people I don't talk to any more. This is close.")),
        new Visitor(HOLLOWAY,new Palate(EnumSet.of(Texture.CRISP),EnumSet.of(Seasoning.SALTY),EnumSet.of(Cook.WELL_DONE,Cook.BURNT),EnumSet.of(Texture.SOFT,Texture.CREAMY),EnumSet.of(Seasoning.SWEET),EnumSet.of(Cook.UNDERDONE)),
            new Voice("Holloway","Holloway",
                List.of("Don't mind me. I'll not be long.","Is the fire in? Good. I'll sit near it.","I left the camp banked. It'll keep an hour.",
                        "Evening. If it is evening. I lose track down there."),
                List.of("Last time you gave me %s. I remember a good meal.","I still think about %s. That was cooked properly.",
                        "You did me %s last time. Salt and fire. I've had it in my head since."),
                List.of("Last time it was %s. It kept me going. That's what food's for.","You gave me %s. I ate it. I don't waste."),
                List.of("Last time you gave me %s. I ate it. I'll not pretend I liked it.","Last time it was %s. I was up half the night with it. Cook it through.",
                        "You gave me %s. I've eaten worse, but not by much."),
                List.of("I could eat. Salt, and cooked hard. Down there you learn not to trust anything soft.",
                        "Hungry? I've been hungry since the first week. You stop noticing. Then somebody asks.",
                        "Anything with salt on it. I'll not be fussy, except about that."),
                List.of("Seven days down we ran out of everything but salt pork. Ate it every way there is. Never got sick of it, which tells you something about me.",
                        "I kept the camp. Somebody has to keep the camp, or there's nothing to come back to.",
                        "The others went on ahead. I stayed with the fire. I'm still not sure which of us was right.",
                        "I keep a count of the days on the barrel lid. I've lost count of the count.",
                        "You hear things down there you'd swear were people. You go and look the first few times."),
                List.of("That's a proper camp meal. Thank you.","Now that's cooked. That's how you cook.","Salt and char. You've done this before."),
                List.of("That'll do. That'll do fine.","Good. Fills the hole.","Plain and hot. No complaints."),
                List.of("Obliged.","Thank you. I'll not waste it."),
                Map.of(Texture.SOFT,"Slop. I'll eat it. I've eaten worse off a boot.",Texture.CREAMY,"Slop. I'll eat it. I've eaten worse off a boot.",Seasoning.SWEET,"Sweet. Never had the taste for it."),
                "It's not done. You learn to cook it through, down there, or you learn the other way.","Bit of char never hurt anyone.",
                "No more. I'll walk heavy.","Not that.",
                List.of("Thanks. I might.","Not long. Somebody has to see to the fire.","Kind of you. I'll sit while it's warm."),
                List.of("I'll get back. There's a lot of dark to keep an eye on.","The fire'll be low. I'll go.","Obliged for the chair. Keep your door shut."),
                List.of("You feed me more than I feed myself.","I'd keep a place for you at the fire, if you came down. Don't come down."),
                "My brother cooked like this. Salt and fire and no talking. I haven't thought about him in a long time.")),
        new Visitor(TENANT,new Palate(EnumSet.of(Texture.SOFT,Texture.CREAMY),EnumSet.of(Seasoning.PLAIN,Seasoning.SWEET),EnumSet.of(Cook.THROUGH),EnumSet.noneOf(Texture.class),EnumSet.of(Seasoning.FIERY,Seasoning.SHARP),EnumSet.of(Cook.BURNT)),
            new Voice("The tenant","The tenant from the flat",
                List.of("I don't have a kitchen at the moment. It's nice to sit in one.","Sorry. Is it all right if I sit? I won't touch anything.",
                        "I keep walking into kitchens. Habit."),
                List.of("You fed me last time. %s. I've been thinking about it.","Last time you made %s. I nearly wrote it down so I'd remember."),
                List.of("You gave me %s last time. It was very kind of you.","Last time it was %s. I was glad of it."),
                List.of("Last time it was %s. I didn't like to say.","You gave me %s. I'm sure it was my mouth, not the food."),
                List.of("A little. Something soft. I lost the knack of chewing, with all that carrying.","I'd better not. Well. A little. If it's soft.",
                        "I haven't cooked since the van came. I don't know where the pans went."),
                List.of("Everything went down to the van. I kept thinking I'd left the kettle on.",
                        "The new people will paint over the marks on the doorframe. I suppose that's right.",
                        "I keep the keys in my pocket. I don't know who to give them back to.",
                        "The new people asked if the radiator in the back bedroom works. I said yes. It doesn't.",
                        "I used to know which stair creaked. I'd step over it coming in late, every time, for years."),
                List.of("That's what my kitchen used to smell like. Thank you.","Oh. That's like home. The old one.","I'd forgotten food could be like that."),
                List.of("That's very kind.","That's lovely. Thank you."),
                List.of("Thank you. Really.","That was very good of you."),
                Map.of(Seasoning.FIERY,"Oh, that's got a kick. I'll go slowly.",Seasoning.SHARP,"Sharp. My mouth isn't what it was."),
                "Not quite there, is it. Never mind.","It's caught on the bottom. Never mind.",
                "No more for me. Really.","I'd rather not.",
                List.of("Thanks. I might.","I shouldn't. Just a minute more, then.","I'll keep out of the way."),
                List.of("I have the keys to hand back. I keep forgetting where.","I'll go before I get used to it.","Thank you for the chair. I'll put it back."),
                List.of("You always feed me. I don't know what I've done to deserve it.","If I had a kitchen I'd have you round. I'd do it properly."),
                "We had a table like this. Four chairs, one that wobbled. I always sat on that one, so nobody else had to.")),
        new Visitor(TRAVELLER,new Palate(EnumSet.of(Texture.SOFT,Texture.CREAMY),EnumSet.of(Seasoning.SALTY,Seasoning.EARTHY),EnumSet.of(Cook.THROUGH,Cook.WELL_DONE),EnumSet.noneOf(Texture.class),EnumSet.of(Seasoning.BITTER,Seasoning.MUDDLED),EnumSet.of(Cook.UNDERDONE)),
            new Voice("The traveler","Someone passing through",
                List.of("Is this the kitchen? Everyone says there's a kitchen.","Oh, it's the kitchen again. Good. I thought I'd lost it.",
                        "Is anyone sitting here? I'll move if they are."),
                List.of("I found it again. And you. Last time you made %s.","You made %s last time. I've been looking for this room ever since."),
                List.of("Last time it was %s. It was hot. That counts for a lot.","You gave me %s. I remember the plate, mostly."),
                List.of("Last time it was %s. I ate it anyway. I was very hungry.","You gave me %s. I'm not complaining. I'm just remembering."),
                List.of("I've been eating what I find in drawers. Anything hot would be something.","Is anything hot? I'll eat it standing.",
                        "I had half a biscuit from a drawer upstairs. That was yesterday, I think."),
                List.of("I came in through a door in my own hallway. I've been looking for it since.",
                        "Some of the rooms have people in them. Some of them talk to you. I stopped answering.",
                        "I left a coat on a chair somewhere. If you see it, it isn't mine any more.",
                        "There was a room full of coats. I tried them all on. None of them were mine either.",
                        "I asked a man in a hall which way was out. He pointed at me."),
                List.of("Hot. Salt. I could cry.","Oh. Oh, that's good.","That's the best thing I've eaten in here."),
                List.of("That's really good.","Thank you. That's warm all the way down."),
                List.of("Thank you. I mean it.","Thanks. That'll keep me going."),
                Map.of(Seasoning.BITTER,"Bitter. That's all right, I'm awake now.",Seasoning.MUDDLED,"There's a lot going on in this."),
                "It's fine. It's warm, mostly.","A bit burnt. Still warm.",
                "I couldn't fit another thing.","No, thank you.",
                List.of("Thanks. I might.","Could I? Just till my feet stop.","I'd like that. I don't stay anywhere long."),
                List.of("I'm going to try the next door. Maybe it's mine.","I'll try left this time. I always go right.","If I find my door, I'll leave it open for you."),
                List.of("You're always here. Are you lost too?","I've started to think of this as my kitchen. Sorry. Yours."),
                "Someone made soup like this for me once, when I was ill, and sat on the end of the bed while I ate it. I'd forgotten that.")));
    public static @Nullable Visitor cast(int phase){for(var v:CAST)if(v.phase()==phase)return v;return null;}

    // ------------------------------------------------------------------ state
    static CompoundTag shared(MinecraftServer s){return LabyrinthData.get(s).stateEntry(STATE,SHARED);}
    static void shared(MinecraftServer s,CompoundTag t){LabyrinthData.get(s).setStateEntry(STATE,SHARED,t);}
    static CompoundTag memory(MinecraftServer s,UUID reader){return LabyrinthData.get(s).stateEntry(STATE,reader.toString());}
    static void memory(MinecraftServer s,UUID reader,CompoundTag t){LabyrinthData.get(s).setStateEntry(STATE,reader.toString(),t);}
    /** One walk in or out: the points still to reach. Not saved; a visitor caught mid-walk by a restart sits down or is gone. */
    private static final Map<UUID,List<Vec3>> WALKS=new HashMap<>();
    /** A line to say once a mouthful is swallowed. */
    private record Pending(UUID actor,String text,long at){}
    private static final List<Pending> PENDING=new ArrayList<>();

    @Nullable static BlockPos base(MinecraftServer s){return KitchenFittings.base(s);}
    static List<ServerPlayer> inKitchen(MinecraftServer s){var origin=HouseSavedData.get(s).houseOrigin();var out=new ArrayList<ServerPlayer>();if(origin==null)return out;for(var p:s.getPlayerList().getPlayers())if(p.isAlive()&&FamiliarRoom.inKitchen(p,origin))out.add(p);return out;}
    public static @Nullable LiteraryActor current(ServerLevel l){var t=shared(l.getServer());return t.hasUUID("Actor")&&l.getEntity(t.getUUID("Actor")) instanceof LiteraryActor a&&a.isAlive()?a:null;}
    /** Who could come in now: Holloway only while he lives, the tenant only once someone here has carried their things down. */
    static List<Visitor> available(MinecraftServer s,List<ServerPlayer> here){
        var data=LabyrinthData.get(s);var out=new ArrayList<Visitor>();
        for(var v:CAST){
            if(v.phase()==HOLLOWAY&&data.state(HollowayVignette.ID).getBoolean("ActorDead"))continue;
            if(v.phase()==TENANT&&here.stream().noneMatch(p->movedOut(data,p.getUUID())))continue;
            if(elsewhere(s,v.phase()))continue;
            out.add(v);
        }
        return out;
    }
    /** Who could come in now, by phase: for tests. */
    public static List<Integer> availablePhases(MinecraftServer s){return available(s,inKitchen(s)).stream().map(Visitor::phase).toList();}
    /** How often each comes, before the rest: someone passing through most, Johnny often, Holloway and the tenant less. */
    public static int baseWeight(int phase){return switch(phase){case TRAVELLER->4;case JOHNNY->3;default->2;};}
    /**
     * 0.4.332: who comes in is weighted, not taken in turn. Each has their own weight; someone nobody in the kitchen has fed yet is
     * twice as likely, so a group comes to meet everyone; the one who just left does not come straight back while anyone else could.
     */
    public static int weight(MinecraftServer s,int phase,List<ServerPlayer> here,int last,int available){
        if(phase==last&&available>1)return 0;
        int w=baseWeight(phase);
        boolean met=here.stream().anyMatch(p->memory(s,p.getUUID()).getCompound("V"+phase).getInt("Fed")>0);
        return met?w:w*2;
    }
    static Visitor pick(MinecraftServer s,List<Visitor> pool,List<ServerPlayer> here,int last,net.minecraft.util.RandomSource random){
        int total=0;int[] w=new int[pool.size()];
        for(int i=0;i<pool.size();i++){w[i]=weight(s,pool.get(i).phase(),here,last,pool.size());total+=w[i];}
        if(total<=0)return pool.get(0);int roll=random.nextInt(total);
        for(int i=0;i<pool.size();i++){roll-=w[i];if(roll<0)return pool.get(i);}
        return pool.get(pool.size()-1);
    }
    static boolean movedOut(LabyrinthData data,UUID reader){var own=LiteraryVignettes.personal(data,reader,VacantPossession.PLACE);var outcome=own.getString("Outcome");return !outcome.isEmpty()&&!VacantPossession.kept(outcome);}

    // ------------------------------------------------------------------ the clock
    @SubscribeEvent public static void tick(ServerTickEvent.Post e){
        var s=e.getServer();var l=s.getLevel(HouseDimensions.INTERIOR);var b=base(s);if(l==null||b==null)return;
        var a=current(l);
        if(a!=null){walk(l,a);doorFor(l,b,a);}
        for(var it=PENDING.iterator();it.hasNext();){var p=it.next();if(l.getGameTime()<p.at())continue;it.remove();if(l.getEntity(p.actor()) instanceof LiteraryActor who&&who.isAlive()){who.setItemInHand(InteractionHand.MAIN_HAND,ItemStack.EMPTY);speak(who,p.text());}}
        if(s.getTickCount()%20==0)second(s,l,b);
    }
    /**
     * 0.4.602: a visitor the kitchen has forgotten. One whose chunk was not loaded when the kitchen looked for them is let go
     * ({@link #current} finds nobody), and comes back with the chunk beside whoever came next: two Johnnys. Any visitor's body in
     * and round the kitchen other than {@code keep} is put away, when the kitchen is empty and before anyone new is made.
     */
    static void strays(ServerLevel l,BlockPos b,@Nullable LiteraryActor keep){
        for(var v:l.getEntitiesOfClass(LiteraryActor.class,new AABB(b).inflate(32),v->v!=keep&&v.role()==LiteraryActor.STRANGER&&cast(v.phase())!=null)){WALKS.remove(v.getUUID());v.discard();}
    }
    /**
     * 0.4.663 (run 1695): whether the kitchen and the passage behind its door have their people in, every chunk of them ticking
     * entities. A visitor made into a chunk that did not yet was out of the kitchen's sight from the start: the next second it
     * found nobody, let them go and sent another, and the first came in with the chunk to stand beside the second (two travellers
     * on a loaded server, the kitchen's first case of the run). Nobody is made, looked for or let go until it has.
     */
    static boolean awake(ServerLevel l,BlockPos b){
        var box=IndianLakeRooms.bounds(b,FamiliarRoom.KITCHEN);
        for(int x=net.minecraft.util.Mth.floor(box.minX)>>4;x<=net.minecraft.util.Mth.floor(box.maxX-1)>>4;x++)
            for(int z=net.minecraft.util.Mth.floor(box.minZ)>>4;z<=net.minecraft.util.Mth.floor(box.maxZ-1)>>4;z++)
                if(!l.isPositionEntityTicking(new BlockPos(x<<4,b.getY(),z<<4)))return false;
        return true;
    }
    /** Once a second while anyone is in the kitchen. */
    static void second(MinecraftServer s,ServerLevel l,BlockPos b){
        var here=inKitchen(s);var t=shared(s);var a=current(l);
        if(here.isEmpty()){
            // Nobody to sit with: whoever was here has gone by the time anyone comes back.
            if(a!=null){a.discard();WALKS.remove(a.getUUID());}
            strays(l,b,null);
            if(t.getBoolean("Opened")&&doorwayClear(l,b)){t.remove("Opened");LabyrinthDoors.setDoorOpen(l,b.offset(ENTRY),false,null);shared(s,t);}
            if(t.contains("Who")){t.remove("Who");t.remove("Actor");t.putInt("Next",t.getInt("Occ")+GAP);shared(s,t);}
            return;
        }
        // 0.4.663: with somebody in it, the clock waits for the kitchen to come in: whoever is there is neither let go nor sent
        // again before it has. (Empty, it lets them go as before; a body that comes back with its chunk is put away as a stray.)
        if(!awake(l,b))return;
        int occ=t.getInt("Occ")+1;t.putInt("Occ",occ);if(occ%5==1)ensureBook(l,b);if(!t.contains("Next"))t.putInt("Next",FIRST);
        if(!t.contains("Who")){
            if(occ>=t.getInt("Next")){var pool=available(s,here);if(!pool.isEmpty()){
                var pick=pick(s,pool,here,t.getInt("LastWho"),l.getRandom());
                shared(s,t);arrive(l,b,pick.phase());return;}}
            shared(s,t);return;
        }
        if(a==null){t.remove("Who");t.remove("Actor");t.putInt("Next",occ+GAP);shared(s,t);return;}
        int stage=t.getInt("Stage"),since=occ-t.getInt("StageAt");
        if(stage==ARRIVING&&(!WALKS.containsKey(a.getUUID())||since>WALK_LIMIT)){sit(l,b,a,t);t.putInt("Stage",SEATED);t.putInt("StageAt",occ);greetAll(l,a,here);}
        else if(stage==SEATED){
            boolean done=t.getBoolean("Fed")?occ-t.getInt("FedAt")>=AFTER_MEAL:since>=STAY;
            // 0.4.600: somebody has found him where he lives. There is one of him, and it is not the one at this table.
            if(done||elsewhere(s,a.phase()))leave(l,b,a,t,occ);
            else if(since%45==20&&!t.getBoolean("Fed")){var v=cast(a.phase());if(v!=null)speak(a,pick(v.voice().hungry(),t.getInt("Round")+since/45));}
        }
        else if(stage==LEAVING&&(!WALKS.containsKey(a.getUUID())&&!seen(l,a.position())||since>WALK_LIMIT*2)){
            // 0.4.600: out, the door shut behind them, and nobody looking. (Somebody standing in the doorway to watch keeps them
            // there half a minute at most.)
            WALKS.remove(a.getUUID());a.discard();t.remove("Who");t.remove("Actor");t.putInt("LastWho",a.phase());t.putInt("Next",occ+GAP+l.getRandom().nextInt(GAP_SPREAD));
            if(t.getBoolean("Opened")&&doorwayClear(l,b)){t.remove("Opened");LabyrinthDoors.setDoorOpen(l,b.offset(ENTRY),false,null);}
        }
        shared(s,t);
    }

    // ------------------------------------------------------------------ coming and going
    /**
     * 0.4.600: the kitchen's own door, the floor in front of it inside, and the places in the passage behind it where somebody is
     * made, or stops once out: two cells back from the door (a look at a shut door counts the cell right behind it as seen,
     * HouseWatchers), the middle first and then either side.
     */
    static final BlockPos ENTRY=new BlockPos(0,0,1);
    static final Vec3 IN_FRONT=new Vec3(.5,0,-1.5);
    static final Vec3[] BEHIND={new Vec3(.5,0,3.5),new Vec3(1.5,0,3.5),new Vec3(-.5,0,3.5)};
    /** Ticks somebody stands behind the shut door before it opens for them. */
    public static final int DOOR_WAIT=12;
    static Vec3 at(BlockPos b,Vec3 rel){return new Vec3(b.getX()+rel.x,b.getY()+rel.y,b.getZ()+rel.z);}
    /** Whether any reader can see somebody standing here. */
    static boolean seen(ServerLevel l,Vec3 feet){
        for(var p:l.players())if(p.isAlive()&&!p.isSpectator()&&(HouseWatchers.sees(p,feet.add(0,1.62,0))||HouseWatchers.sees(p,feet.add(0,.3,0))))return true;
        return false;
    }
    /** A place behind the door with room to stand that no reader can see, or null: the passage is in somebody's sight, or blocked. */
    static @Nullable Vec3 behind(ServerLevel l,BlockPos b){
        if(!(l.getBlockState(b.offset(ENTRY)).getBlock() instanceof DoorBlock))return null;
        for(var rel:BEHIND){
            var at=at(b,rel);
            if(l.noCollision(new AABB(at.x-.3,at.y,at.z-.3,at.x+.3,at.y+1.8,at.z+.3))&&!seen(l,at))return at;
        }
        return null;
    }
    /** Whether the kitchen's own door stands open. Public for tests. */
    public static boolean doorOpen(ServerLevel l,BlockPos b){var state=l.getBlockState(b.offset(ENTRY));return state.getBlock() instanceof DoorBlock&&state.getValue(DoorBlock.OPEN);}
    /** Nobody standing in the doorway itself: a door is not shut on a reader. */
    static boolean doorwayClear(ServerLevel l,BlockPos b){
        return l.getEntitiesOfClass(Player.class,new AABB(b.getX()-.25,b.getY(),b.getZ()-.25,b.getX()+1.25,b.getY()+2,b.getZ()+2.25),p->!p.isSpectator()).isEmpty();
    }
    /**
     * The door, for whoever is coming or going. It opens when somebody behind it has waited their moment, or when somebody leaving
     * is a step from it; it is shut again once they are clear of it, by them, if it was they who opened it. A door a reader left
     * open, or wedged, stays as the reader left it.
     */
    static void doorFor(ServerLevel l,BlockPos b,LiteraryActor a){
        var s=l.getServer();var t=shared(s);int stage=t.getInt("Stage");double z=a.getZ()-b.getZ();
        boolean want=stage==ARRIVING?a.tickCount>=DOOR_WAIT&&z>-1:stage==LEAVING&&z>-2.5&&z<3;
        boolean open=doorOpen(l,b);
        if(want&&!open){LabyrinthDoors.setDoorOpen(l,b.offset(ENTRY),true,null);t.putBoolean("Opened",true);shared(s,t);}
        else if(!want&&open&&t.getBoolean("Opened")&&doorwayClear(l,b)){LabyrinthDoors.setDoorOpen(l,b.offset(ENTRY),false,null);t.remove("Opened");shared(s,t);}
        else if(!want&&!open&&t.getBoolean("Opened")){t.remove("Opened");shared(s,t);}
    }
    /**
     * Somebody comes to the kitchen: made in the passage behind its shut door, out of everyone's sight, to come in by it and make
     * for a chair. Null if there is nowhere out of sight for them yet (the clock tries again in a second). Public for tests.
     */
    public static @Nullable LiteraryActor arrive(ServerLevel l,BlockPos b,int phase){
        var v=cast(phase);if(v==null)return null;var s=l.getServer();
        if(!awake(l,b))return null;
        var start=behind(l,b);if(start==null)return null;
        var old=current(l);if(old!=null){WALKS.remove(old.getUUID());old.discard();}
        strays(l,b,null);
        var a=LiteraryRegistry.ACTOR.get().create(l);if(a==null)return null;
        a.bind(FamiliarRoom.KITCHEN,null);a.appearance(LiteraryActor.STRANGER,phase);a.setNoGravity(true);a.setCustomNameVisible(false);
        a.moveTo(start.x,start.y,start.z,180,0);a.setYBodyRot(180);a.setYHeadRot(180);
        if(!l.addFreshEntity(a))return null;
        var t=shared(s);t.putInt("Who",phase);t.putUUID("Actor",a.getUUID());t.remove("Door");t.remove("Opened");t.putInt("Stage",ARRIVING);t.putInt("StageAt",t.getInt("Occ"));
        t.putBoolean("Fed",false);t.putInt("Meals",0);t.putInt("Round",t.getInt("Round")+1);
        var in=at(b,IN_FRONT);var path=new ArrayList<Vec3>();
        if(start.distanceToSqr(at(b,BEHIND[0]))>.01)path.add(at(b,BEHIND[0]));
        path.add(in);
        var chair=chair(l,b,in);
        if(chair!=null){t.putLong("Chair",chair.subtract(b).asLong());path.add(stepOut(l,b,chair));path.add(Vec3.atBottomCenterOf(chair));}
        else{t.remove("Chair");path.add(Vec3.atBottomCenterOf(b.offset(2,0,-5)));}
        WALKS.put(a.getUUID(),path);
        shared(s,t);return a;
    }
    /**
     * 0.4.600: whether this visitor is with somebody where he lives. Johnny is one man (Truant): he is in a hall of his own for as
     * long as a reader is in one. Holloway keeps his camp while a reader is at it.
     */
    static boolean elsewhere(MinecraftServer s,int phase){
        if(phase==JOHNNY)return Truant.withSomeone()||HallWalkers.walking(HallWalkers.Who.TRUANT);
        if(phase!=HOLLOWAY)return false;
        if(HallWalkers.walking(HallWalkers.Who.HOLLOWAY))return true;
        var origin=HouseSavedData.get(s).houseOrigin();if(origin==null)return false;
        for(var p:s.getPlayerList().getPlayers())if(p.isAlive()&&!p.isSpectator()&&LabyrinthDoors.placeOf(p,origin)==LabyrinthPlace.HOLLOWAY_CAMP)return true;
        return false;
    }
    /**
     * A free chair at the table: no one sitting in it or standing in it, the nearest the door. 0.4.659: the table has one chair at it
     * now, and the kitchen's others stand against its walls; with none free at the table, a free one by a wall whose front is clear.
     * Public for tests.
     */
    public static @Nullable BlockPos chair(ServerLevel l,BlockPos b,Vec3 from){
        var table=b.offset(FamiliarRoom.TABLE);
        var at=nearestFree(l,b,BlockPos.betweenClosed(table.offset(-2,0,-2),table.offset(2,0,2)),from);
        return at!=null?at:nearestFree(l,b,BlockPos.betweenClosed(b.offset(-5,0,-14),b.offset(5,0,-1)),from);
    }
    private static @Nullable BlockPos nearestFree(ServerLevel l,BlockPos b,Iterable<BlockPos> cells,Vec3 from){
        BlockPos best=null;double bestD=Double.MAX_VALUE;
        for(var at:cells){
            if(!TraceBlock.is(l.getBlockState(at),TraceBlock.Kind.CHAIR))continue;var c=Vec3.atBottomCenterOf(at);
            if(!l.getEntitiesOfClass(Player.class,new AABB(at).inflate(.2,.5,.2)).isEmpty())continue;
            var step=BlockPos.containing(stepOut(l,b,at));if(!l.getBlockState(step).getCollisionShape(l,step).isEmpty()||!l.getBlockState(step.above()).getCollisionShape(l,step.above()).isEmpty())continue;
            double d=c.distanceToSqr(from);if(d<bestD){bestD=d;best=at.immutable();}
        }
        return best;
    }
    /**
     * 0.4.659: where a visitor stands to sit down in a chair and stands up out of it: behind a chair drawn up to the table, in front of
     * one that is not (one by a wall has its back to it). A chair gone from where it was: a step back from it away from the table.
     * Public for tests.
     */
    public static Vec3 stepOut(ServerLevel l,BlockPos b,BlockPos chair){
        var c=Vec3.atBottomCenterOf(chair);var s=l.getBlockState(chair);
        if(!TraceBlock.is(s,TraceBlock.Kind.CHAIR))return c.add(c.subtract(Vec3.atBottomCenterOf(b.offset(FamiliarRoom.TABLE))).normalize());
        var f=s.getValue(TraceBlock.FACING);var side=TraceBlock.is(l.getBlockState(chair.relative(f)),TraceBlock.Kind.TABLE)?f.getOpposite():f;
        return c.add(side.getStepX(),0,side.getStepZ());
    }
    /** Steps toward the next point, a walking pace. Somebody just made behind the door stands there a moment first. */
    static void walk(ServerLevel l,LiteraryActor a){
        var path=WALKS.get(a.getUUID());if(path==null||path.isEmpty()||a.tickCount<DOOR_WAIT)return;var to=path.get(0);var at=a.position();
        double dx=to.x-at.x,dz=to.z-at.z,dist=Math.sqrt(dx*dx+dz*dz);
        if(dist<.08){path.remove(0);if(path.isEmpty())WALKS.remove(a.getUUID());return;}
        double step=Math.min(.1,dist);float yaw=(float)Math.toDegrees(Math.atan2(-dx,dz));
        a.moveTo(at.x+dx/dist*step,to.y,at.z+dz/dist*step,yaw,0);a.setYBodyRot(yaw);a.setYHeadRot(yaw);
    }
    /** Into the chair, facing the table; 0.4.659: or, in a chair that is not at it, the way the chair faces. */
    static void sit(ServerLevel l,BlockPos b,LiteraryActor a,CompoundTag t){
        WALKS.remove(a.getUUID());if(!t.contains("Chair"))return;var chair=b.offset(BlockPos.of(t.getLong("Chair")));
        var s=l.getBlockState(chair);if(!TraceBlock.is(s,TraceBlock.Kind.CHAIR))return;
        var c=Vec3.atBottomCenterOf(chair);var d=Vec3.atBottomCenterOf(b.offset(FamiliarRoom.TABLE)).subtract(c);float yaw=(float)Math.toDegrees(Math.atan2(-d.x,d.z));
        var f=s.getValue(TraceBlock.FACING);if(!TraceBlock.is(l.getBlockState(chair.relative(f)),TraceBlock.Kind.TABLE))yaw=f.toYRot();
        a.moveTo(c.x,c.y,c.z,yaw,0);a.setYBodyRot(yaw);a.setYHeadRot(yaw);
    }
    /**
     * A word, and away by the door: up and a step back from the table if they were sitting at it, then to the door, through it,
     * and a little way along the passage and to one side. They walk it from where they are.
     */
    static void leave(ServerLevel l,BlockPos b,LiteraryActor a,CompoundTag t,int occ){
        var v=cast(a.phase());if(v!=null)speak(a,pick(v.voice().leaving(),t.getInt("Round")));
        var path=new ArrayList<Vec3>();
        if(t.getInt("Stage")==SEATED&&t.contains("Chair"))path.add(stepOut(l,b,b.offset(BlockPos.of(t.getLong("Chair")))));
        path.add(at(b,IN_FRONT));path.add(at(b,BEHIND[0]));
        var aside=at(b,BEHIND[1]);if(l.noCollision(new AABB(aside.x-.3,aside.y,aside.z-.3,aside.x+.3,aside.y+1.8,aside.z+.3)))path.add(aside);
        WALKS.put(a.getUUID(),path);t.putInt("Stage",LEAVING);t.putInt("StageAt",occ);
    }
    /** Said above their head, for whoever is there. */
    static void speak(LiteraryActor a,String text){a.say(text);a.speaks(text);}
    static void greetAll(ServerLevel l,LiteraryActor a,List<ServerPlayer> here){
        var v=cast(a.phase());if(v==null)return;
        if(a.phase()==HOLLOWAY&&here.stream().anyMatch(p->HollowayVignette.personal(LabyrinthData.get(l.getServer()),p.getUUID()).getBoolean("Looted"))){speak(a,"One of you has been in my barrel. I'll sit anyway.");return;}
        speak(a,pick(v.voice().greet(),shared(l.getServer()).getInt("Round")));
    }

    // ------------------------------------------------------------------ talking and eating
    /** A hand on a visitor: food is offered, anything else is a word. */
    public static void interact(ServerPlayer p,LiteraryActor a,ItemStack held){
        var v=cast(a.phase());if(v==null)return;
        if(!held.isEmpty()&&held.get(net.minecraft.core.component.DataComponents.FOOD)!=null){offer(p,a,held);return;}
        talk(p,a,v);
    }
    static void talk(ServerPlayer p,LiteraryActor a,Visitor v){
        var key="kitchen_"+v.phase();var mem=memory(p.server,p.getUUID());var vm=mem.getCompound("V"+v.phase());
        String open=opening(v.phase(),vm,known(p.server,p.getUUID(),v.phase()));int spoke=vm.getInt("Spoke");
        mem.put("V"+v.phase(),vm);memory(p.server,p.getUUID(),mem);
        Talk.begin(p,key,v.voice().name());
        Talk.line(p,v.voice().name(),open);
        Talk.ask(p,List.of(
            Talk.reply("Are you hungry?",who->{var line=pick(v.voice().hungry(),spoke);Talk.line(who,v.voice().name(),line);speak(a,line);Talk.end(who);}),
            Talk.reply("Where have you come from?",who->{var m=memory(who.server,who.getUUID());var vm2=m.getCompound("V"+v.phase());int told=vm2.getInt("Told");
                var line=pick(v.voice().history(),told);vm2.putInt("Told",told+1);m.put("V"+v.phase(),vm2);memory(who.server,who.getUUID(),m);
                Talk.line(who,v.voice().name(),line);speak(a,line);Talk.end(who);}),
            Talk.reply("Stay as long as you like.",who->{var t=shared(who.server);if(t.getInt("Who")==v.phase()){t.putInt("StageAt",t.getInt("StageAt")+60);shared(who.server,t);}
                var line=pick(v.voice().stay(),spoke);Talk.line(who,v.voice().name(),line);speak(a,line);Talk.end(who);}),
            Talk.act("Leave them be.",Talk::close)));
    }
    /** The n-th line of a pool, round and round. */
    static String pick(List<String> pool,int n){return pool.get(Math.floorMod(n,pool.size()));}
    /** For tests: one of a visitor's pools by name: greet, hungry, history, stay, leaving, regular, loved, good, polite. */
    public static List<String> pool(int phase,String which){
        var v=cast(phase);if(v==null)return List.of();var w=v.voice();
        return switch(which){case "greet"->w.greet();case "hungry"->w.hungry();case "history"->w.history();case "stay"->w.stay();case "leaving"->w.leaving();
            case "regular"->w.regular();case "loved"->w.loved();case "good"->w.good();case "polite"->w.polite();default->List.of();};
    }
    /**
     * 0.4.800: how a visitor opens a talk with a reader whose memory of them is {@code vm} (counted in it as {@code Spoke}). What they know of
     * the reader from where they live ({@link #known}) the first time; to a regular, every other time, that they keep being fed; else the
     * last meal, by how it went; else a greeting. Each pool is turned over a line a talk. Public for tests.
     */
    public static String opening(int phase,CompoundTag vm,@Nullable String known){
        var v=cast(phase);if(v==null)return "";var w=v.voice();int n=vm.getInt("Spoke");vm.putInt("Spoke",n+1);
        if(known!=null&&!vm.getBoolean("Knew")){vm.putBoolean("Knew",true);return known;}
        if(vm.getInt("Fed")>=REGULAR&&n%2==1)return pick(w.regular(),n/2);
        if(vm.contains("Last")){var d=Dish.load(vm.getCompound("Last"));int how=verdict(v,d);
            return String.format(java.util.Locale.ROOT,pick(how>0?w.fondly():how<0?w.sore():w.fair(),n),d.strokes());}
        return pick(w.greet(),n);
    }
    /** How a meal went for a visitor, as {@link #response} has it: 1 loved, -1 wrong (the cook they cannot stand, or more they hate than like), 0 all right. */
    static int verdict(Visitor v,Dish d){
        var pal=v.palate();
        if(d.cook()==Cook.UNDERDONE&&!pal.likeC().contains(Cook.UNDERDONE)||d.cook()==Cook.BURNT&&!pal.likeC().contains(Cook.BURNT))return -1;
        int score=score(pal,d);return score>=2?1:score<0?-1:0;
    }
    /** What a visitor knows of a reader from where the visitor lives, or null. */
    static @Nullable String known(MinecraftServer s,UUID reader,int phase){
        var data=LabyrinthData.get(s);
        return known(phase,phase==HOLLOWAY?HollowayVignette.personal(data,reader):new CompoundTag(),phase==TENANT&&movedOut(data,reader),phase==JOHNNY?Truant.record(s,reader):new CompoundTag());
    }
    /**
     * 0.4.800: Holloway knows a reader who sat at his fire three times and took nothing (his camp's {@code Honest0505}); the tenant, the
     * reader who carried their things down; Johnny, a reader he has met in his hall. 0.4.826: one he did harm to (the record's Harm), he
     * owns to it; one who struck him (Struck), he remembers that. Public for tests.
     */
    public static @Nullable String known(int phase,CompoundTag camp,boolean carried,CompoundTag truant){
        return switch(phase){
            case HOLLOWAY->camp.getBoolean("Honest0505")?"You came to my fire three times and never put a hand in the barrel. Sit where I can see you. I mean that kindly.":null;
            case TENANT->carried?"You're the one who carried my things down. Every box. I never said thank you. Thank you.":null;
            case JOHNNY->!truant.getString("Harm").isEmpty()?"I wasn't good to you, down there. I haven't forgotten it. I'm better company up here."
                :truant.getInt("Struck")>0?"You hurt me, down in the hall. I'm not going to make a thing of it. I remember, that's all."
                :truant.getInt("Meetings")>0?"We've met. Down in the hall. I'm better company up here.":null;
            default->null;
        };
    }
    /**
     * Something to eat, held out. They take one, eat it, and say what they make of it once they have; the reader's own memory and the
     * kitchen's book keep it. Returns what they will say, or null if they did not take it. Public for tests.
     */
    public static @Nullable String offer(ServerPlayer p,LiteraryActor a,ItemStack held){
        var v=cast(a.phase());if(v==null)return null;var s=p.server;var l=p.serverLevel();var t=shared(s);
        if(a.phase()==HOLLOWAY&&HollowayVignette.personal(LabyrinthData.get(s),p.getUUID()).getBoolean("Looted")){speak(a,"Not from you.");return null;}
        var dish=KitchenCooking.strokes(held);
        if(dish==null){speak(a,v.voice().refuse());return null;}
        if(t.getInt("Who")==a.phase()&&t.getInt("Meals")>=MEALS){speak(a,v.voice().full());return null;}
        boolean made=KitchenCooking.read(held)!=null;var eaten=held.copyWithCount(1);String foodName=eaten.getHoverName().getString();
        if(!p.getAbilities().instabuild)held.shrink(1);
        // A bowl comes back to the hand that held it out.
        if(eaten.is(Items.MUSHROOM_STEW)||eaten.is(Items.RABBIT_STEW)||eaten.is(Items.BEETROOT_SOUP)||made&&dish.texture()!=Texture.CRISP){var bowl=new ItemStack(Items.BOWL);if(!p.getInventory().add(bowl))p.drop(bowl,false);}
        var mem=memory(s,p.getUUID());var vm=mem.getCompound("V"+v.phase());
        String line=response(v,dish,made&&!vm.getBoolean("Loved"),vm.getInt("Fed"));
        if(made&&score(v.palate(),dish)>=2)vm.putBoolean("Loved",true);
        vm.putInt("Fed",vm.getInt("Fed")+1);vm.put("Last",dish.save());mem.put("V"+v.phase(),vm);memory(s,p.getUUID(),mem);
        if(t.getInt("Who")==a.phase()){t.putBoolean("Fed",true);t.putInt("FedAt",t.getInt("Occ"));t.putInt("Meals",t.getInt("Meals")+1);shared(s,t);}
        a.setItemInHand(InteractionHand.MAIN_HAND,eaten);
        for(int i=0;i<3;i++)l.playSound(null,a.blockPosition(),SoundEvents.GENERIC_EAT,SoundSource.NEUTRAL,.5F,.9F+l.getRandom().nextFloat()*.2F);
        l.sendParticles(new ItemParticleOption(ParticleTypes.ITEM,eaten),a.getX(),a.getEyeY()-.2,a.getZ(),8,.1,.05,.1,.02);
        PENDING.add(new Pending(a.getUUID(),line,l.getGameTime()+40));
        write(s,v.voice().book()+" ate "+(made?dish.strokes():foodName.toLowerCase(java.util.Locale.ROOT))+(made&&!dish.by().isEmpty()?", made by "+dish.by():"")+", from "+p.getGameProfile().getName()+" and said: \""+line+"\"");
        return line;
    }
    static int score(Palate pal,Dish d){
        int n=0;if(pal.likeT().contains(d.texture()))n++;if(pal.likeS().contains(d.seasoning()))n++;if(pal.likeC().contains(d.cook()))n++;
        if(pal.hateT().contains(d.texture()))n--;if(pal.hateS().contains(d.seasoning()))n--;if(pal.hateC().contains(d.cook()))n--;return n;
    }
    /** What they make of it: the cook first if it was wrong, then what they cannot stand, then how much they liked it. */
    static String response(Visitor v,Dish d,boolean firstLove,int n){
        var pal=v.palate();var voice=v.voice();int score=score(pal,d);
        if(d.cook()==Cook.UNDERDONE&&!pal.likeC().contains(Cook.UNDERDONE))return voice.underdone();
        if(d.cook()==Cook.BURNT&&!pal.likeC().contains(Cook.BURNT))return voice.burnt();
        if(score<=0){if(pal.hateS().contains(d.seasoning())&&voice.dislike().containsKey(d.seasoning()))return voice.dislike().get(d.seasoning());if(pal.hateT().contains(d.texture())&&voice.dislike().containsKey(d.texture()))return voice.dislike().get(d.texture());}
        if(score>=2)return firstLove?pick(voice.loved(),n)+" "+voice.story():pick(voice.loved(),n);
        if(d.cook()==Cook.BURNT)return voice.burnt();
        return pick(score==1?voice.good():voice.polite(),n);
    }
    /** Struck: they get up and go. */
    public static void struck(ServerPlayer p,LiteraryActor a){
        var l=p.serverLevel();var b=base(p.server);var t=shared(p.server);if(b==null||t.getInt("Who")!=a.phase()||t.getInt("Stage")==LEAVING)return;
        speak(a,"All right. I'll go.");leave(l,b,a,t,t.getInt("Occ"));shared(p.server,t);
    }

    // ------------------------------------------------------------------ the kitchen's book
    public static final int ENTRIES=40;
    public static List<String> book(MinecraftServer s){var out=new ArrayList<String>();for(var e:shared(s).getList("Book",Tag.TAG_STRING))out.add(e.getAsString());return out;}
    static void write(MinecraftServer s,String entry){var t=shared(s);var list=t.getList("Book",Tag.TAG_STRING);list.add(StringTag.valueOf(entry));while(list.size()>ENTRIES)list.remove(0);t.put("Book",list);shared(s,t);}
    /** The book lying on the counter by the door, for anyone to read. */
    static void ensureBook(ServerLevel l,BlockPos b){
        var top=Vec3.atBottomCenterOf(b.offset(BOOK)).add(0,1.01,0);
        if(!l.getEntitiesOfClass(net.minecraft.world.entity.Display.ItemDisplay.class,new AABB(b.offset(BOOK).above()).inflate(.2),d->d.getTags().contains(BOOK_TAG)).isEmpty())return;
        KitchenFittings.lay(l,top,new ItemStack(Items.WRITABLE_BOOK),90,BOOK_TAG,.45F);
    }
    static ItemStack written(MinecraftServer s){
        var entries=book(s);var pages=new ArrayList<String>();
        pages.add("What was eaten here.\n\nWho came to the table, what they were given, and what they said about it.");
        if(entries.isEmpty())pages.add("Nothing yet.");
        var page=new StringBuilder();
        for(int i=entries.size()-1;i>=0;i--){var e=entries.get(i);if(page.length()>0&&page.length()+e.length()>230){pages.add(page.toString());page.setLength(0);}page.append(page.length()>0?"\n\n":"").append(e);}
        if(page.length()>0)pages.add(page.toString());
        return HouseWriting.book("What was eaten here","the kitchen",HouseWriting.WritingStyle.PLAIN,pages);
    }
    /** A hand on the book: read it. It cannot be taken. */
    public static boolean read(ServerPlayer p){
        var book=written(p.server);var c=new SimpleContainer(1);c.setItem(0,book);
        p.openMenu(new SimpleMenuProvider((id,inv,who)->new LecternMenu(id,c,new SimpleContainerData(1)){@Override public boolean clickMenuButton(Player pl,int button){return button!=3&&super.clickMenuButton(pl,button);}},Component.literal("What was eaten here")));
        return true;
    }

    @SubscribeEvent public static void stopped(ServerStoppedEvent e){WALKS.clear();PENDING.clear();}
}
