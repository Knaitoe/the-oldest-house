package io.github.knaitoe.theoldesthouse.labyrinth;

import io.github.knaitoe.theoldesthouse.house.*;
import io.github.knaitoe.theoldesthouse.network.*;
import java.util.*;
import javax.annotation.Nullable;
import net.minecraft.core.*;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.*;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.*;
import net.minecraft.sounds.*;
import net.minecraft.world.*;
import net.minecraft.world.entity.*;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.*;
import net.minecraft.world.item.component.CustomData;
import net.minecraft.world.level.block.*;
import net.minecraft.world.phys.*;
import static io.github.knaitoe.theoldesthouse.labyrinth.UncannyPropBlock.Kind.*;

/** Actual verbs and consequences. Clocks advance only for present, living readers outside a reading menu. */
public final class UncannyStories {
    public static final String WORLD="uncanny_world_04113";
    private static final int F=UncannyRooms.FLAGS;
    private UncannyStories(){}
    public static boolean role(int role){return role>=LiteraryActor.UNCANNY_PROPPED&&role<=LiteraryActor.UNCANNY_VISITOR||role==LiteraryActor.UNCANNY_PARENT;}
    public static boolean green(CompoundTag own){return own.getBoolean("TunnelPassed130")||own.getInt("UncannyAge")%240>=140;}
    public static boolean failed(CompoundTag own){return own.getBoolean("UncannyFailed");}
    static CompoundTag world(ServerLevel l,BlockPos b,LabyrinthPlace place){return LabyrinthData.get(l.getServer()).stateEntry(WORLD,place.id()+":"+b.asLong());}
    static void world(ServerLevel l,BlockPos b,LabyrinthPlace place,CompoundTag tag){LabyrinthData.get(l.getServer()).setStateEntry(WORLD,place.id()+":"+b.asLong(),tag);}
    public static @Nullable LiteraryActor actor(ServerPlayer p,CompoundTag own,String key){return own.hasUUID(key)&&p.serverLevel().getEntity(own.getUUID(key)) instanceof LiteraryActor a?a:null;}
    static boolean actorsLoaded(ServerLevel l,BlockPos b,LabyrinthPlace place){var r=place.room();for(int x=(b.getX()+r.minX())>>4;x<=(b.getX()+r.maxX())>>4;x++)for(int z=(b.getZ()+r.minZ())>>4;z<=(b.getZ()+r.maxZ())>>4;z++)if(!Chunks.chunk(l,x,z)||!l.areEntitiesLoaded(net.minecraft.world.level.ChunkPos.asLong(x,z)))return false;return true;}
    private static @Nullable LiteraryActor create(ServerLevel l,BlockPos b,LabyrinthPlace place,CompoundTag tag,String key,int role,BlockPos rel,@Nullable UUID reader){
        UUID restore=null;
        if(tag.hasUUID(key)){
            if(l.getEntity(tag.getUUID(key)) instanceof LiteraryActor a){tag.remove("Missing_"+key);return a;}
            // Itemless figures can recover a genuinely missing saved body, retaining its UUID. Never guess across unloaded sections.
            if(role!=LiteraryActor.UNCANNY_GIANT&&role!=LiteraryActor.UNCANNY_VISITOR||!actorsLoaded(l,b,place))return null;
            if(!tag.contains("Missing_"+key)){tag.putLong("Missing_"+key,l.getGameTime());return null;}
            if(l.getGameTime()-tag.getLong("Missing_"+key)<80)return null;restore=tag.getUUID(key);
        }
        var at=b.offset(rel);if(!l.areEntitiesLoaded(net.minecraft.world.level.ChunkPos.asLong(at)))return null;
        var a=LiteraryRegistry.ACTOR.get().create(l);if(a==null)return null;if(restore!=null)a.setUUID(restore);
        a.bind(place,reader);a.appearance(role,0);a.moveTo(at.getX()+.5,at.getY(),at.getZ()+.5,180,0);a.setDeltaMovement(Vec3.ZERO);
        if(role==LiteraryActor.UNCANNY_WAITRESS)DinerWalk.register(a,b,true);
        if(restore!=null&&role==LiteraryActor.UNCANNY_VISITOR&&tag.contains("FoyerPose131")){var pose=tag.getCompound("FoyerPose131");a.moveTo(b.getX()+pose.getDouble("X"),b.getY()+pose.getDouble("Y"),b.getZ()+pose.getDouble("Z"),pose.getFloat("Yaw"),0);}
        if(role==LiteraryActor.UNCANNY_FALSE_WAITRESS){a.noPhysics=true;a.setNoGravity(true);}
        if(!l.addFreshEntity(a))return null;tag.putUUID(key,a.getUUID());tag.remove("Missing_"+key);return a;
    }
    public static void prepare(ServerLevel l,BlockPos b,LabyrinthPlace place){
        var shared=world(l,b,place);
        if(place==LabyrinthPlace.PAINTED_INTERIOR)UncannyRooms.footOfTheWall(l,b);
        if(place==LabyrinthPlace.SECOND_WAITRESS)create(l,b,place,shared,"Waitress",LiteraryActor.UNCANNY_WAITRESS,new BlockPos(-8,0,-9),null);
        if(place==LabyrinthPlace.LAYERED_MAN){var worker=create(l,b,place,shared,"Peeler",LiteraryActor.UNCANNY_PEELER,new BlockPos(-3,-5,-19),null);if(worker!=null&&!shared.getBoolean("Rescued")&&!shared.hasUUID("EscortOwner")&&!shared.getBoolean("ToolGiven")){var blade=new ItemStack(Items.IRON_AXE);blade.setDamageValue(blade.getMaxDamage()-9);worker.setItemSlot(EquipmentSlot.MAINHAND,blade);shared.putBoolean("ToolGiven",true);}}
        world(l,b,place,shared);
    }
    /** A visit to be begun over once the room is all there. */
    private static final String AGAIN="Again0826";
    /**
     * 0.4.826: a reader in by one of the House's doors. A room that caught them the last time is theirs to try again (0.4.599), so the
     * visit begins over: until then the House never dealt it to them again, and one put back in it by hand found it lost already.
     */
    public static void come(ServerPlayer p,LabyrinthPlace place,CompoundTag own){
        if(place!=LabyrinthPlace.MOTION_LIGHT&&failed(own)&&!own.getBoolean("Completed"))own.putBoolean(AGAIN,true);
        if(place==LabyrinthPlace.LAYERED_MAN)UncannyCellar.come(p,LiteraryVignettes.base(p,place));
        arrive(p,place,own);
    }
    /**
     * What a reader's record keeps of a visit to each room, which the next begins without. What they read, took and were told stays, and
     * so does what they did to the room itself (the board they pried off, the cuts). The foyer begins its own over (FoyerEncounter).
     */
    private static boolean ofTheVisit(LabyrinthPlace place,String key){return switch(place){
        case PAINTED_INTERIOR->List.of("EdgeSeen","Edge","NextWoodSound").contains(key);
        case SECOND_WAITRESS->key.startsWith("Diner")||key.startsWith("Meal")||key.startsWith("Second")||key.startsWith("BoothPressure")
            ||List.of("Breakfast130","OrderPlacedAt130","OriginalMeal","PlatePos131","PlateEntity","AskedMeal","AskedRota","Refused","SawSecond","NextRattleSound","UncannyStage").contains(key);
        case MISSING_SLEEP->List.of("Sleeps","FirstSleepAge","SecondSleepAge","NightClock","DollLeg201","AtDoorAge201","ParentsLine201","DollGone201","Slaughter201","BlockedDoor","MarionetteSeen",
            "OwnFaceSeen","EmptyBedSeen","FirstView","FeedsSeen","MonitorTicks","Greeted201","GreetedAt201","UncannyStage").contains(key);
        case TUNNEL_PERIPHERY->List.of("GreenSteps","LastX","LastZ","TunnelStarted127","UncannyStage",OUT).contains(key);
        case LAYERED_MAN->List.of("Engulfment","Escorting","CellarWasBelow130","CellarWorkedBelow131","RetreatPleaStage133").contains(key);
        default->false;};}
    /** The visit begun over: the reader's record of it, and what it left standing in the room. */
    private static void again(ServerPlayer p,BlockPos b,LabyrinthPlace place,CompoundTag own){
        own.remove(AGAIN);if(!failed(own)||own.getBoolean("Completed"))return;var l=p.serverLevel();
        switch(place){
            case PAINTED_INTERIOR->{for(int i=0;i<4;i++){var a=actor(p,own,"CastP"+i);if(a!=null)a.moveTo(Vec3.atBottomCenterOf(b.offset(PROPPED[i])));}}
            case SECOND_WAITRESS->{
                var plate=own.contains("PlatePos131")?BlockPos.of(own.getLong("PlatePos131")):null;
                if(plate!=null&&DinerPlate.of(p,plate))l.setBlock(plate,Blocks.AIR.defaultBlockState(),F);
                var fake=actor(p,own,"CastFake");if(fake!=null){fake.setItemSlot(EquipmentSlot.MAINHAND,ItemStack.EMPTY);fake.gesture(0);fake.appearance(LiteraryActor.UNCANNY_FALSE_WAITRESS,0);fake.noPhysics=true;fake.setNoGravity(true);fake.moveTo(Vec3.atBottomCenterOf(b.offset(-8,0,-27)));}
            }
            case MISSING_SLEEP->SplitFeedNight.again(p,b);
            case LAYERED_MAN->UncannyCellar.key(p,own);
            case TUNNEL_PERIPHERY->{var giant=actor(p,own,"CastGiant");if(giant!=null)TunnelStride.home(giant,giantHome(l,b));}
            default->{}
        }
        for(var key:List.copyOf(own.getAllKeys()))if(ofTheVisit(place,key))own.remove(key);
        for(var key:List.of("UncannyFailed","Failure","Ready"))own.remove(key);
        own.putInt("UncannyAge",0);own.putInt("NightClock",0);
    }
    /** Where the boarded house's family stands before anyone has looked. */
    private static final BlockPos[] PROPPED={new BlockPos(-6,0,-18),new BlockPos(6,0,-18),new BlockPos(-6,0,-25),new BlockPos(6,0,-25)};
    public static void arrive(ServerPlayer p,LabyrinthPlace place,CompoundTag own){
        var b=LiteraryVignettes.base(p,place);if(b==null)return;if(place==LabyrinthPlace.LAYERED_MAN)UncannyCellar.arrive(p,b);prepare(p.serverLevel(),b,place);
        // The tunnel is too long to be all there at once; its woman went back to her place when it was over.
        if(own.getBoolean(AGAIN)&&(place==LabyrinthPlace.TUNNEL_PERIPHERY||actorsLoaded(p.serverLevel(),b,place)))again(p,b,place,own);
        if(!own.contains("UncannyAge")){own.putInt("UncannyAge",0);own.putInt("NightClock",0);}
        if(place==LabyrinthPlace.PAINTED_INTERIOR)for(int i=0;i<4;i++)create(p.serverLevel(),b,place,own,"CastP"+i,LiteraryActor.UNCANNY_PROPPED,PROPPED[i],p.getUUID());
        if(place==LabyrinthPlace.SECOND_WAITRESS){
            create(p.serverLevel(),b,place,own,"CastFake",LiteraryActor.UNCANNY_FALSE_WAITRESS,new BlockPos(-8,0,-27),p.getUUID());
            if(!own.contains("OriginalMeal")&&!own.getBoolean("MealReleased")){
                var s=new ItemStack(UncannyRegistry.MEAL.get());CustomData.update(DataComponents.CUSTOM_DATA,s,t->{t.putUUID("UncannyMealOwner",p.getUUID());t.putUUID("UncannyMeal",UUID.randomUUID());});own.put("OriginalMeal",s.save(p.registryAccess()));
            }
        }
        if(place==LabyrinthPlace.TUNNEL_PERIPHERY){var giant=create(p.serverLevel(),b,place,own,"CastGiant",LiteraryActor.UNCANNY_GIANT,giantHome(p.serverLevel(),b).subtract(b),p.getUUID());if(giant!=null)TunnelStride.remember(giant,giantHome(p.serverLevel(),b));}
        if(place==LabyrinthPlace.MISSING_SLEEP){create(p.serverLevel(),b,place,own,"CastParentA",LiteraryActor.UNCANNY_PARENT,SplitFeedNight.BED_A,p.getUUID());create(p.serverLevel(),b,place,own,"CastParentB",LiteraryActor.UNCANNY_PARENT,SplitFeedNight.BED_B,p.getUUID());SplitFeedNight.parents(p,b,own);}
        if(place==LabyrinthPlace.MISSING_SLEEP){var doll=create(p.serverLevel(),b,place,own,"CastDoll",LiteraryActor.UNCANNY_MARIONETTE,new BlockPos(1,5,-27),p.getUUID());if(doll!=null&&!own.getBoolean("DollBatGiven")){doll.setItemSlot(EquipmentSlot.MAINHAND,new ItemStack(UncannyRegistry.BAT.get()));own.putBoolean("DollBatGiven",true);}}
        if(place==LabyrinthPlace.MOTION_LIGHT)create(p.serverLevel(),b,place,own,"CastVisitor",LiteraryActor.UNCANNY_VISITOR,new BlockPos(0,0,-18),p.getUUID());
        if(place==LabyrinthPlace.LAYERED_MAN&&!own.getBoolean("HelpCalled127")&&!own.getBoolean("Completed")&&!failed(own)){
            var shared=world(p.serverLevel(),b,place);
            if(!shared.getBoolean("Rescued")&&shared.hasUUID("Peeler")&&p.serverLevel().getEntity(shared.getUUID("Peeler")) instanceof LiteraryActor worker){
                own.putBoolean("HelpCalled127",true);p.displayClientMessage(Component.literal("“Hey. Down here. Please. I need another pair of hands.”"),false);
                heard(p,NovelRegistry.WELL_BREATH.get(),worker.getEyePosition(),.45F,.85F);
            }
        }
        if(place==LabyrinthPlace.SECOND_WAITRESS)UncannyDiner.greet(p,b,own);
        own.putBoolean("UncannyArrived",true);
    }
    public static void reader(ServerPlayer p,BlockPos b,LabyrinthPlace place,CompoundTag own){
        if(!LiteraryVignettes.participant(p)||!LiteraryVignettes.inside(p,place))return;
        if(place==LabyrinthPlace.TUNNEL_PERIPHERY)reenter(p,b,own);
        arrive(p,place,own);observe(p,b,place,own);
        if(place==LabyrinthPlace.TUNNEL_PERIPHERY)settle(p,b,own);
        if(place==LabyrinthPlace.MOTION_LIGHT){FoyerEncounter.tick(p,b,own);return;}
        UncannyReading.resolve(p,place,own);
        if(place==LabyrinthPlace.MOTION_LIGHT)FoyerMotion.dark(p.serverLevel(),b);
        if(place==LabyrinthPlace.LAYERED_MAN&&!failed(own)&&p.containerMenu==p.inventoryMenu)UncannyCellar.physical(p,b,own);
        if(place==LabyrinthPlace.SECOND_WAITRESS&&!own.getBoolean("Completed")&&!failed(own)){own.putInt("DinerPresence133",Math.min(72000,own.getInt("DinerPresence133")+5));if(p.containerMenu==p.inventoryMenu)DinerPlate.migrate(p,b,own);}
        if(place==LabyrinthPlace.TUNNEL_PERIPHERY&&own.getBoolean("Completed")&&!own.getBoolean("TunnelExit130")&&p.getZ()<b.getZ()+TunnelPassage.exit(p.serverLevel(),b)){own.putBoolean("TunnelExit130",true);LiteraryVignettes.save(LabyrinthData.get(p.server),p.getUUID(),place,own);LabyrinthDoors.goToJunction(p);return;}
        // 0.4.201: the split-feed night runs on after the parents' door is shut, so what was coming still reaches it, tries the
        // knob and folds away.
        if(place==LabyrinthPlace.MISSING_SLEEP&&own.getBoolean("Completed")&&!failed(own)&&own.getInt("Sleeps")>=2&&!own.getBoolean("DollGone201")){own.putInt("UncannyAge",own.getInt("UncannyAge")+5);bedroom(p,b,own);return;}
        if(own.getBoolean("Completed")||failed(own)||p.containerMenu!=p.inventoryMenu)return;
        int age=own.getInt("UncannyAge")+5;own.putInt("UncannyAge",age);
        switch(place){
            case PAINTED_INTERIOR->boarded(p,b,own);case SECOND_WAITRESS->diner(p,b,own);case TUNNEL_PERIPHERY->tunnel(p,b,own);
            case MISSING_SLEEP->bedroom(p,b,own);case LAYERED_MAN->cellar(p,b,own);case MOTION_LIGHT->foyer(p,b,own);default->{}
        }
    }
    /** How long a reader must have been out of the tunnel for coming back to count as coming back. */
    public static final int AWAY_TICKS=60;
    /**
     * 0.4.201 (owner: "The vignette also doesnt reset upon re-entry"): a reader who comes back into the tunnel after time away
     * starts it over: the signals from the beginning, the woman waiting unseen at the start (0.4.272), and a catch forgotten. A passage
     * already made (ready or read) is kept. Being caught leaves the reader inside, so it resets only once they have left.
     */
    static void reenter(ServerPlayer p,BlockPos b,CompoundTag own){
        long now=p.serverLevel().getGameTime(),last=own.getLong("TunnelSeen201");own.putLong("TunnelSeen201",now);
        if(last==0||now-last<=AWAY_TICKS)return;
        // 0.4.240 (owner: "bent necked woman doesnt properly reset once players exit the vignette"): she is back at her place,
        // unseen, whenever the reader comes back, a passage made or not; only the reader's progress is kept once they are through.
        var giant=actor(p,own,"CastGiant");
        if(giant!=null)TunnelStride.home(giant,giantHome(p.serverLevel(),b));
        if(own.getBoolean("Completed")||own.getBoolean("TunnelPassed130"))return;
        for(var key:List.of("UncannyFailed","Failure","Ready","GreenSteps","LastX","LastZ","TunnelStarted127","UncannyStage",OUT))own.remove(key);
        own.putInt("UncannyAge",0);
    }
    /**
     * 0.4.272 (owner: "Bent-neck lady needs revamped – She needs to spawn invisible, untouchable, at start of hallway. Not teleport
     * there after player has entered. She needs to give player 3 seconds of grace so as to not immediately, accidentally touch
     * them/end the vignette. She also needs to properly reset after vignette has concluded"). Her place is the start of the tunnel,
     * the first cell inside its mouth. She is made there when her reader first comes in, unseen and with nothing to touch (no hit, no
     * push, nothing to aim at; LiteraryActor), and she comes out where she stands: nothing ever carries her up behind the reader.
     */
    public static final BlockPos GIANT_HOME=new BlockPos(0,0,-2);
    public static BlockPos giantHome(ServerLevel l,BlockPos b){return b.offset(GIANT_HOME);}
    /** Once she is out, how long (ticks of the reader's own clock) she stands before she may follow or touch them. */
    public static final int GRACE=60;
    /** The reader's own clock when she came out. */
    public static final String OUT="TunnelOut272";
    /** Whether she is still giving the reader their three seconds. */
    public static boolean grace(CompoundTag own){int since=own.getInt("UncannyAge")-own.getInt(OUT);return own.contains(OUT)&&since>=0&&since<GRACE;}
    /**
     * Once the tunnel is over for this reader (caught, through, or read), she is back at her place, unseen, and stays there: a reader
     * walking back the way they came never finds her standing where it ended.
     */
    static void settle(ServerPlayer p,BlockPos b,CompoundTag own){
        if(!failed(own)&&!own.getBoolean("TunnelPassed130")&&!own.getBoolean("Completed"))return;
        var giant=actor(p,own,"CastGiant");if(giant==null)return;var home=giantHome(p.serverLevel(),b);
        if(giant.phase()!=0||giant.position().distanceToSqr(Vec3.atBottomCenterOf(home))>.01)TunnelStride.home(giant,home);
    }
    static void ready(ServerPlayer p,LabyrinthPlace place,CompoundTag own,String outcome){if(LiteraryVignettes.participant(p)&&!failed(own)){LiteraryVignettes.ready(p,place,own,outcome);UncannyReading.resolve(p,place,own);}}
    private static boolean seen(ServerPlayer p,LiteraryActor a){return a!=null&&HouseWatchers.sees(p,a.getEyePosition());}
    private static void observe(ServerPlayer p,BlockPos b,LabyrinthPlace place,CompoundTag own){
        if(place==LabyrinthPlace.SECOND_WAITRESS){var a=actor(p,own,"CastFake");if(a!=null&&a.phase()>=1&&seen(p,a))own.putBoolean("SawSecond",true);}
        if(place==LabyrinthPlace.TUNNEL_PERIPHERY&&green(own)){var a=actor(p,own,"CastGiant");if(a!=null&&a.phase()>0&&seen(p,a))own.putBoolean("StoopingSeen",true);}
        if(place==LabyrinthPlace.MOTION_LIGHT){var a=actor(p,own,"CastVisitor");if(a!=null&&a.phase()>=1&&seen(p,a))own.putBoolean("VisitorSeen",true);}
        if(place==LabyrinthPlace.LAYERED_MAN&&p.getY()<b.getY()-1){own.putBoolean("CellarEntered",true);var shared=world(p.serverLevel(),b,place);if(shared.hasUUID("Peeler")&&p.serverLevel().getEntity(shared.getUUID("Peeler")) instanceof LiteraryActor a&&seen(p,a)){own.putBoolean("WorkerSeen",true);if(shared.getInt("Age")>=400)own.putBoolean("BladeSeen",true);}}
    }
    static void heard(ServerPlayer p,SoundEvent sound,Vec3 at,float volume,float pitch){
        p.connection.send(new net.minecraft.network.protocol.game.ClientboundSoundPacket(net.minecraft.core.registries.BuiltInRegistries.SOUND_EVENT.wrapAsHolder(sound),SoundSource.BLOCKS,at.x,at.y,at.z,volume,pitch,p.getRandom().nextLong()));
    }
    private static void cue(ServerPlayer p,String text){p.displayClientMessage(Component.literal(text).withStyle(net.minecraft.ChatFormatting.GRAY),true);}
    /** Ambient sounds leave real gaps; their schedule is personal and follows the occupied story clock. */
    private static boolean ambient(ServerPlayer p,CompoundTag own,String key,int age,int minimum,int variation){
        if(!own.contains(key)){own.putInt(key,age+minimum+p.getRandom().nextInt(variation+1));return false;}
        if(age<own.getInt(key))return false;
        own.putInt(key,age+minimum+p.getRandom().nextInt(variation+1));return true;
    }
    static void caught(ServerPlayer p,BlockPos b,LabyrinthPlace place,CompoundTag own,String outcome){
        if(failed(own)||own.getBoolean("Completed"))return;own.putBoolean("UncannyFailed",true);own.putString("Failure",outcome);own.putBoolean("Ready",false);
        // 0.4.599: the room has put them out; it is gone from the door they came by (VignetteGate.failed).
        VignetteGate.failed(p);
        HousePackets.send(p,new HouseFadePayload(10,8,16));var safe=Vec3.atBottomCenterOf(b.offset(0,0,-3));
        p.teleportTo(p.serverLevel(),safe.x,safe.y,safe.z,0,0);p.hasChangedDimension();p.setDeltaMovement(Vec3.ZERO);p.connection.resetPosition();
        // 0.4.191: answering her, the reader leaves in her black frost.
        if(place==LabyrinthPlace.SECOND_WAITRESS)ContestTrades.blackFrost(p);
        // 0.4.272: the touch ends it, and she is gone from where it happened, back at her place unseen.
        if(place==LabyrinthPlace.TUNNEL_PERIPHERY){var giant=actor(p,own,"CastGiant");if(giant!=null)TunnelStride.home(giant,giantHome(p.serverLevel(),b));}
        cue(p,switch(place){case SECOND_WAITRESS->"The place setting in front of you is empty.";case TUNNEL_PERIPHERY->"A hand on the back of your neck.";case MISSING_SLEEP->"The monitor is still showing the empty bed.";case MOTION_LIGHT->"The buzzer stops.";case LAYERED_MAN->"Warm tallow closes over your boots.";default->"You are facing the painted sun again.";});
    }
    private static void boarded(ServerPlayer p,BlockPos b,CompoundTag own){
        int age=own.getInt("UncannyAge");if(age==0)return;int nearest=0;double proximity=100;
        for(int i=0;i<4;i++){
            var a=actor(p,own,"CastP"+i);if(a==null)continue;a.appearance(LiteraryActor.UNCANNY_PROPPED,i+1);
            if(a.getBoundingBox().inflate(.12,.03,.12).intersects(p.getBoundingBox())&&UncannySenses.clear(p,a.getEyePosition())){caught(p,b,LabyrinthPlace.PAINTED_INTERIOR,own,"touched_by_the_family");return;}
            double angle=UncannySenses.angle(p,a.getEyePosition()),half=UncannySenses.halfFov(p);
            if(angle>half*.52&&angle<half*1.04&&UncannySenses.clear(p,a.getEyePosition())){
                double d=a.distanceToSqr(p);if(d<proximity){proximity=d;var look=UncannySenses.look(p);var delta=a.position().subtract(p.position());nearest=look.x*delta.z-look.z*delta.x>0?1:-1;}
                own.putInt("EdgeSeen",own.getInt("EdgeSeen")|1<<i);
            }else if(age%30==0&&!UncannySenses.mirror(p)){
                double yaw=Math.atan2(UncannySenses.look(p).z,UncannySenses.look(p).x)+(i%2==0?-1:1)*half*.91;
                // "Until you back into a corner": there the edges of the view have nowhere left to push them.
                double radius=corner(p)?1:Math.max(1.15,4-age/650.);var target=p.position().add(Math.cos(yaw)*radius,0,Math.sin(yaw)*radius);
                // The original crosses physical floor space while hidden by the direct-gaze rule.
                if(target.x>b.getX()-7&&target.x<b.getX()+7&&target.z<b.getZ()-15&&target.z>b.getZ()-27)SceneFootpaths.step(a,target,.32);
            }
        }
        own.putInt("Edge",nearest);
        if(nearest!=0&&ambient(p,own,"NextWoodSound",age,160,120)){var right=new Vec3(-p.getLookAngle().z,0,p.getLookAngle().x).scale(nearest*2.5);heard(p,SoundEvents.WOOD_STEP,p.position().add(right),.25F,.8F);}
        if((own.getInt("EdgeSeen")!=0||own.getBoolean("BoardOpened"))&&p.getX()>b.getX()+8.5&&p.getZ()<b.getZ()-16)ready(p,LabyrinthPlace.PAINTED_INTERIOR,own,"left_by_the_unpainted_door");
        if(proximity<2.25&&corner(p)&&!own.getBoolean("Ready"))caught(p,b,LabyrinthPlace.PAINTED_INTERIOR,own,"backed_into_the_corners");
    }
    private static boolean corner(ServerPlayer p){
        // A real corner: a wall on one side and another at right angles to it. A doorway's two jambs are not one.
        var at=p.blockPosition();boolean z=false,x=false;
        for(var d:Direction.Plane.HORIZONTAL)if(!p.serverLevel().getBlockState(at.relative(d)).getCollisionShape(p.serverLevel(),at.relative(d)).isEmpty()){if(d.getAxis()==Direction.Axis.Z)z=true;else x=true;}
        return z&&x;
    }
    private static void transformWaitress(ServerPlayer p,LiteraryActor fake,CompoundTag own,String cause){
        if(!own.getBoolean("DinerTransformed133")){
            own.putBoolean("DinerTransformed133",true);own.putInt("DinerTransformAge133",own.getInt("UncannyAge"));own.putString("DinerTransformCause133",cause);fake.gesture(1);heard(p,SoundEvents.SPIDER_AMBIENT,fake.getEyePosition(),.5F,.55F);
        }fake.appearance(LiteraryActor.UNCANNY_FALSE_WAITRESS,3);fake.noPhysics=false;fake.setNoGravity(false);
    }
    private static void diner(ServerPlayer p,BlockPos b,CompoundTag own){
        int age=own.getInt("UncannyAge");var fake=actor(p,own,"CastFake");if(fake==null)return;
        boolean hosted=UncannyDiner.host(p,b,own),expired=own.getInt("DinerPresence133")>=3600;
        if(!hosted&&!expired&&!own.getBoolean("DinerTransformed133")){fake.appearance(LiteraryActor.UNCANNY_FALSE_WAITRESS,0);return;}
        var serving=Vec3.atBottomCenterOf(b.offset(3,0,-19));
        if(!own.getBoolean("SecondPlaced131")&&!own.getBoolean("MealReleased")&&fake.phase()<2){
            var box=fake.getBoundingBox().move(serving.subtract(fake.position()));
            if(p.serverLevel().getBlockCollisions(fake,box).iterator().hasNext()||!p.serverLevel().getEntitiesOfClass(net.minecraft.world.entity.LivingEntity.class,box,e->e!=fake&&e.isAlive()&&!(e instanceof LiteraryActor other&&other.owner().isPresent()&&!other.owner().get().equals(p.getUUID()))).isEmpty())return;
            fake.appearance(LiteraryActor.UNCANNY_FALSE_WAITRESS,0);if(!own.contains("SecondManifestAge131"))own.putInt("SecondManifestAge131",hosted?own.getInt("DinerHostedAt127"):age);
            fake.moveTo(serving);fake.setDeltaMovement(Vec3.ZERO);own.putBoolean("SecondPlaced131",true);
        }
        int manifestation=Math.max(0,age-own.getInt("SecondManifestAge131")),stage=manifestation<6?0:manifestation<30?1:2;
        if(own.getBoolean("MealEaten127")||own.getBoolean("DinerTransformed133")||expired&&stage>=2){transformWaitress(p,fake,own,own.getBoolean("MealEaten127")?"meal":"time");stage=3;}
        else{fake.appearance(LiteraryActor.UNCANNY_FALSE_WAITRESS,stage);fake.noPhysics=stage<2;fake.setNoGravity(stage<2);}own.putInt("UncannyStage",stage);
        if(age>0&&ambient(p,own,"NextRattleSound",age,180,160))heard(p,SoundEvents.CHAIN_STEP,Vec3.atCenterOf(b.offset(UncannyRooms.DINER_TABLE)),.18F,1.65F);
        if(age>0&&age%60==0)p.serverLevel().sendParticles(p,ParticleTypes.ASH,true,b.getX()+8,b.getY()+1.1,b.getZ()-19,9,.35,.2,.4,.005);
        if(hosted&&stage>=2&&!own.getBoolean("MealReleased")){
            var target=Vec3.atBottomCenterOf(b.offset(3,0,-19));DinerWalk.follow(fake,target,.13);
            if(fake.position().distanceToSqr(target)<.4&&own.contains("OriginalMeal")){var meal=ItemStack.parseOptional(p.registryAccess(),own.getCompound("OriginalMeal"));fake.setItemSlot(EquipmentSlot.MAINHAND,meal);own.remove("OriginalMeal");own.putBoolean("MealReleased",true);}
        }
        if(own.getBoolean("MealReleased")&&!own.getBoolean("MealServed")&&!fake.getMainHandItem().isEmpty()){
            fake.gesture(1);var at=DinerPlate.serve(p,b,fake.getMainHandItem());
            if(at!=null){fake.setItemSlot(EquipmentSlot.MAINHAND,ItemStack.EMPTY);own.putLong("PlatePos131",at.asLong());own.putBoolean("MealServed",true);ask(p,fake,own);}
        }
        if(stage>=2&&(own.getBoolean("MealServed")||stage==3))UncannyDiner.pressure(p,fake,b,own);
        if(stage==2&&own.getInt("DinerFollowed201")>=UncannyDiner.FOLLOWED_UNTIL_SHE_CHANGES){
            transformWaitress(p,fake,own,"followed");stage=3;own.putInt("UncannyStage",stage);
            fake.say(WAITRESS,"Sit down.");
        }
        if(stage==3&&age-own.getInt("DinerTransformAge133")>=280&&!own.getBoolean("Ready")){
            DinerWalk.follow(fake,p.position(),.15);
            if(fake.getBoundingBox().inflate(.08).intersects(p.getBoundingBox())&&UncannySenses.clear(p,fake.getEyePosition()))caught(p,b,LabyrinthPlace.SECOND_WAITRESS,own,own.getBoolean("MealEaten127")?"ate_what_she_brought":"stayed_after_closing");
        }
        boolean front=p.getZ()>b.getZ()-2&&Math.abs(p.getX()-b.getX())<2;
        if(own.getBoolean("SawSecond")&&front){own.putBoolean("Refused",!own.getBoolean("MealEaten127"));ready(p,LabyrinthPlace.SECOND_WAITRESS,own,own.getBoolean("MealEaten127")?"left_after_tasting_the_meal":own.getBoolean("MealServed")?"left_the_plate_and_walked_out":"left_before_the_plate");}
    }
    private static void ask(ServerPlayer p,LiteraryActor fake,CompoundTag own){own.putBoolean("AskedMeal",true);fake.say(WAITRESS,"How's your meal?");}
    /** 0.4.675 (owner: "doubled dialogue"): her lines are her caption, with this name, and not quoted again in the action bar. */
    public static final String WAITRESS="Waitress";
    public static void ate(ServerPlayer p,ItemStack s){
        var c=s.get(DataComponents.CUSTOM_DATA);if(c==null||!c.copyTag().hasUUID("UncannyMealOwner")||!c.copyTag().getUUID("UncannyMealOwner").equals(p.getUUID())||!LiteraryVignettes.inside(p,LabyrinthPlace.SECOND_WAITRESS))return;
        var d=LabyrinthData.get(p.server);var own=LiteraryVignettes.personal(d,p.getUUID(),LabyrinthPlace.SECOND_WAITRESS);if(failed(own)||own.getBoolean("Completed"))return;
        if(!own.getBoolean("MealEaten127"))own.putInt("MealEatenAt127",own.getInt("UncannyAge"));own.putBoolean("MealEaten127",true);own.putInt("MealPortions133",Math.min(UncannyMealItem.PORTIONS,Math.max(own.getInt("MealPortions133"),UncannyMealItem.bites(s)+1)));
        var fake=actor(p,own,"CastFake");if(fake!=null)transformWaitress(p,fake,own,"meal");LiteraryVignettes.save(d,p.getUUID(),LabyrinthPlace.SECOND_WAITRESS,own);
    }
    private static void tunnel(ServerPlayer p,BlockPos b,CompoundTag own){
        int age=own.getInt("UncannyAge");var giant=actor(p,own,"CastGiant");if(age==0||own.getBoolean("TunnelPassed130"))return;
        double moved=own.contains("LastX")?Math.hypot(p.getX()-own.getDouble("LastX"),p.getZ()-own.getDouble("LastZ")):0;
        if(green(own)&&own.contains("LastZ")&&p.getZ()<own.getDouble("LastZ")-.08)own.putInt("GreenSteps",own.getInt("GreenSteps")+1);
        own.putDouble("LastX",p.getX());own.putDouble("LastZ",p.getZ());
        // Moving through real green signals is a route, even if the reader never
        // gives the dormant woman an unseen opportunity to appear behind them.
        if(p.getZ()<b.getZ()+TunnelPassage.pass(p.serverLevel(),b)&&(own.getInt("GreenSteps")>=5||p.getZ()<b.getZ()+TunnelPassage.exit(p.serverLevel(),b)&&own.getInt("UncannyAge")>=160)){
            own.putBoolean("TunnelPassed130",true);if(giant!=null)TunnelStride.home(giant,giantHome(p.serverLevel(),b));ready(p,LabyrinthPlace.TUNNEL_PERIPHERY,own,"passed_the_last_green_signal");return;
        }
        if(giant==null)return;
        if(!own.getBoolean("TunnelStarted127")){
            if(giant.phase()>0&&own.contains("LastZ"))own.putBoolean("TunnelStarted127",true);
            else{
                // 0.4.272: she has stood at the start of the tunnel all along, unseen. She comes out where she is, once the reader
                // is well in and not looking her way; nothing carries her up behind them.
                giant.appearance(LiteraryActor.UNCANNY_GIANT,0);
                if(age<160||p.getZ()>b.getZ()-12)return;
                var eye=giant.getEyePosition();
                if(UncannySenses.angle(p,eye)<UncannySenses.halfFov(p)&&UncannySenses.clear(p,eye))return;
                own.putBoolean("TunnelStarted127",true);own.putInt(OUT,age);
            }
        }
        int stage=green(own)?1:2;boolean grace=grace(own);
        if(own.getInt("UncannyStage")!=stage)heard(p,green(own)?SoundEvents.NOTE_BLOCK_HAT.value():SoundEvents.NOTE_BLOCK_BASS.value(),p.position().add(0,2,-4),.2F,green(own)?1.7F:.6F);
        // For her first three seconds out she stands as she does at a green light, whatever the signal, and cannot touch anyone.
        giant.appearance(LiteraryActor.UNCANNY_GIANT,grace?1:stage);own.putInt("UncannyStage",stage);
        if(green(own)||grace){giant.setDeltaMovement(Vec3.ZERO);}
        else{
            TunnelStride.seek(giant,p.position().add(0,0,1));
            if(giant.distanceToSqr(p)<1.7&&age>120&&!own.getBoolean("Ready"))caught(p,b,LabyrinthPlace.TUNNEL_PERIPHERY,own,"paced_to_the_last_red_light");
        }
    }
    private static void bedroom(ServerPlayer p,BlockPos b,CompoundTag own){
        // 0.4.201: one sleep starts the night (owner: "the player should only need to sleep once").
        var doll=actor(p,own,"CastDoll");if(doll==null)return;SplitFeedNight.parents(p,b,own);
        int sleeps=own.getInt("Sleeps");boolean night=sleeps>=2;
        doll.appearance(LiteraryActor.UNCANNY_MARIONETTE,night&&!own.getBoolean("DollGone201")&&!failed(own)?1:0);own.putInt("UncannyStage",night?2:0);
        var lens=p.getPersistentData().getCompound(UncannySenses.LENS);
        if(UncannySenses.fresh(p)&&lens.getInt("Monitor")>=0&&p.distanceToSqr(b.offset(UncannyRooms.MONITOR_AT).getCenter())<25&&UncannySenses.clear(p,Vec3.atLowerCornerOf(b.offset(UncannyRooms.MONITOR_AT)).add(.5,.6,.93))){
            int channel=lens.getInt("Monitor");own.putInt("FeedsSeen",own.getInt("FeedsSeen")|1<<channel);own.putInt("MonitorTicks",own.getInt("MonitorTicks")+5);
            if(night&&channel==0)own.putBoolean("EmptyBedSeen",true);
            if(night&&channel==1&&doll.getZ()<b.getZ()-15&&doll.phase()==1){own.putBoolean("OwnFaceSeen",true);if(own.getString("FirstView").isEmpty())own.putString("FirstView","camera");}
        }
        if(!night){SplitFeedNight.greet(p,b,own);return;}
        if(doll.phase()==1){var delta=doll.getEyePosition().subtract(UncannySenses.eye(p));if(delta.lengthSqr()<100&&UncannySenses.look(p).dot(delta.normalize())>.8&&UncannySenses.clear(p,doll.getEyePosition())){own.putBoolean("MarionetteSeen",true);if(own.getString("FirstView").isEmpty())own.putString("FirstView","hall");}}
        if(!own.getBoolean("Ready")&&own.getBoolean("BlockedDoor")&&(own.getBoolean("MarionetteSeen")||own.getBoolean("OwnFaceSeen")))ready(p,LabyrinthPlace.MISSING_SLEEP,own,"closed_the_door_on_the_other_feed");
        SplitFeedNight.night(p,b,own,doll);
    }
    private static void cellar(ServerPlayer p,BlockPos b,CompoundTag own){UncannyCellar.tick(p,b,own);}
    private static void foyer(ServerPlayer p,BlockPos b,CompoundTag own){FoyerEncounter.tick(p,b,own);}
    public static String sign(ServerPlayer p,BlockPos b,CompoundTag own){
        var place=LiteraryVignettes.current(p);if(place==LabyrinthPlace.TUNNEL_PERIPHERY){
            // "They stopped flashing detour warnings ten minutes ago. Now they just flicker on and off, counting down how many steps I have left."
            // A blank (a space, not an empty line, which the sign renderer reads as the diner's own lettering) is the sign switched off.
            // 0.4.272: the count starts once she is out; before that the old warning, and once the reader is through or caught, nothing.
            int age=own.getInt("UncannyAge");if(own.getBoolean("TunnelPassed130")||failed(own))return " ";if(age<120||!own.getBoolean("TunnelStarted127"))return "DETOUR / USE OTHER CROSSING";if(age/10%4==3)return " ";
            var giant=actor(p,own,"CastGiant");if(giant==null)return " ";
            return Math.max(0,(int)Math.ceil((Math.sqrt(giant.distanceToSqr(p))-1.3)/.8))+" STEPS";
        }
        if(place==LabyrinthPlace.MISSING_SLEEP)return own.getInt("Sleeps")>=2?"CAM 02 / Subject whistling":"CAM 01 / Bed empty / 00:00 → 06:00";
        return "";
    }
    public static boolean click(ServerPlayer p,BlockPos b,BlockPos rel,LabyrinthPlace place,CompoundTag own){
        if(place==LabyrinthPlace.SECOND_WAITRESS&&DinerPlate.at(p.serverLevel(),b.offset(rel))!=null){boolean used=DinerPlate.use(p,b.offset(rel));if(used)own.merge(LiteraryVignettes.personal(LabyrinthData.get(p.server),p.getUUID(),place));return used;}
        if(place==LabyrinthPlace.PAINTED_INTERIOR&&p.serverLevel().getBlockState(b.offset(rel)).is(UncannyRegistry.PROP.get())){
            var kind=p.serverLevel().getBlockState(b.offset(rel)).getValue(UncannyPropBlock.KIND);
            if(kind==PAINTED_BOARD||kind==SUN_BOARD){own.putBoolean("BoardOpened",true);
                if(kind==SUN_BOARD){for(int y=0;y<=1;y++){var at=b.offset(0,y,-15);var s=p.serverLevel().getBlockState(at);if(s.is(UncannyRegistry.PROP.get())&&s.getValue(UncannyPropBlock.KIND)==SUN_BOARD)p.serverLevel().setBlock(at,Blocks.AIR.defaultBlockState(),F);}cue(p,"The painted sun comes away from the frame.");}
                else{p.serverLevel().setBlock(b.offset(rel),Blocks.AIR.defaultBlockState(),F);cue(p,"Cold earth presses against the back of the paint.");}
                heard(p,SoundEvents.WOOD_BREAK,b.offset(rel).getCenter(),.5F,.8F);return true;
            }
        }
        if(place==LabyrinthPlace.MISSING_SLEEP){
            if(rel.equals(UncannyRooms.MONITOR_AT)){UncannySenses.send(p,true);return true;}
            if(p.serverLevel().getBlockState(b.offset(rel)).getBlock() instanceof BedBlock){
                // The parents' beds are theirs; the reader's own bed is slept in once.
                if(!rel.equals(UncannyRooms.BED_AT)&&!rel.equals(UncannyRooms.BED_AT.north()))return true;
                if(own.getInt("Sleeps")>=2){cue(p,"You are not tired. Not any more.");return true;}
                own.putInt("Sleeps",2);own.putInt("NightClock",own.getInt("NightClock")+7200);own.putInt("FirstSleepAge",own.getInt("UncannyAge"));own.putInt("SecondSleepAge",own.getInt("UncannyAge"));
                HousePackets.send(p,new HouseFadePayload(8,8,16));var target=b.offset(-6,5,-24);p.teleportTo(p.serverLevel(),target.getX()+.5,target.getY(),target.getZ()+.5,0,0);p.hasChangedDimension();p.setDeltaMovement(Vec3.ZERO);p.connection.resetPosition();
                // 0.4.201 (owner: "the door to the parent's room should be opened upon waking even if the player closed it
                // previously"): they asked for it open, and it is open now.
                setDoor(p.serverLevel(),b.offset(UncannyRooms.PARENTS_DOOR),true);own.putBoolean("BlockedDoor",false);
                cue(p,"06:00. You wake with dried mud on your feet.");return true;
            }
            if((rel.equals(UncannyRooms.PARENTS_DOOR)||rel.equals(UncannyRooms.PARENTS_DOOR.above()))&&own.getInt("Sleeps")>=2){
                // Once it is shut on what was coming (or once they are gone) it stays as it is.
                if(own.getBoolean("Ready")||own.getBoolean("Completed")||failed(own)){cue(p,failed(own)?"It will not close now.":"You keep it shut.");return true;}
                var door=p.serverLevel().getBlockState(b.offset(UncannyRooms.PARENTS_DOOR));boolean close=door.getValue(DoorBlock.OPEN);
                setDoor(p.serverLevel(),b.offset(UncannyRooms.PARENTS_DOOR),!close);own.putBoolean("BlockedDoor",close);
                if(close&&(own.getBoolean("MarionetteSeen")||own.getBoolean("OwnFaceSeen")))ready(p,place,own,"closed_the_door_on_the_other_feed");
                return true;
            }
        }
        if(place==LabyrinthPlace.LAYERED_MAN){
            if(rel.equals(UncannyRooms.TOOL)&&!own.getBoolean("CleaverTaken")){own.putBoolean("CleaverTaken",true);LiteraryVignettes.reward(p,place,own,"Cleaver",new ItemStack(UncannyRegistry.CLEAVER.get()));CellarDialogue.actions(p,b,own,world(p.serverLevel(),b,place));return true;}
            var s=p.serverLevel().getBlockState(b.offset(rel));if(s.is(UncannyRegistry.PROP.get())&&s.getValue(UncannyPropBlock.KIND)==FLESH)return peel(p,b,rel,own);
            if(s.is(UncannyRegistry.FLESH.get()))return peel(p,b,rel,own);
            if((rel.equals(UncannyRooms.CELLAR_DOOR)||rel.equals(UncannyRooms.CELLAR_DOOR.above()))&&p.getY()>=b.getY()&&world(p.serverLevel(),b,place).getInt("Age")>=800&&!own.getBoolean("Helped")&&own.getBoolean("CellarEntered")&&(own.getBoolean("WorkerSeen")||own.getInt("Peeled")>0)&&s.getBlock() instanceof DoorBlock&&s.getValue(DoorBlock.OPEN)){setDoor(p.serverLevel(),b.offset(UncannyRooms.CELLAR_DOOR),false);own.putBoolean("SealedCellar",true);var shared=world(p.serverLevel(),b,place);own.putBoolean("WorkerAlreadySafe",shared.getBoolean("Rescued"));if(shared.hasUUID("EscortOwner")&&shared.getUUID("EscortOwner").equals(p.getUUID())){shared.remove("EscortOwner");world(p.serverLevel(),b,place,shared);}ready(p,place,own,"closed_the_cellar_after_the_blade_broke");return true;}
        }
        if(place==LabyrinthPlace.MOTION_LIGHT){
            if(rel.equals(FoyerMotion.PULL))return FoyerMotion.pull(p,b,own);
            if(rel.equals(UncannyRooms.INTERCOM)){if(!FoyerEncounter.warned(own)){cue(p,"The brass button clicks. Nothing answers it. Words are scratched into the wall beside it.");return true;}FoyerEncounter.admit(p,b,own,"pressed_the_buzzer_release");return true;}
            if(rel.equals(FoyerEncounter.GLASS_DOOR)||rel.equals(FoyerEncounter.GLASS_DOOR.above())){FoyerEncounter.admit(p,b,own,"opened_the_courtyard_door");return true;}
            if(rel.equals(UncannyRooms.HINGED)||rel.equals(UncannyRooms.HINGED.above())){own.putBoolean("HingeSeen",true);setDoor(p.serverLevel(),b.offset(UncannyRooms.HINGED),true);return true;}
            if((UncannyRooms.FALSE_DOORS.contains(rel)||UncannyRooms.FALSE_DOORS.stream().anyMatch(r->r.above().equals(rel)))&&p.serverLevel().getBlockState(b.offset(rel)).is(UncannyRegistry.PROP.get())&&p.serverLevel().getBlockState(b.offset(rel)).getValue(UncannyPropBlock.KIND)==FALSE_DOOR){own.putBoolean("FalseExamined",true);cue(p,"The frame has no hinge pins.");return true;}
        }
        return false;
    }
    public static boolean peel(ServerPlayer p,BlockPos b,BlockPos rel,CompoundTag own){
        var held=p.getMainHandItem();if(!held.is(UncannyRegistry.CLEAVER.get())&&!(held.getItem() instanceof AxeItem)){cue(p,"The cleaver is on the workbench.");return true;}
        var at=b.offset(rel);var s=p.serverLevel().getBlockState(at);if(!UncannyFleshBlock.is(s))return false;
        if(p.distanceToSqr(at.getCenter())>36)return false;long now=p.serverLevel().getGameTime();if(own.contains("LastPeelAt")&&now-own.getLong("LastPeelAt")<8)return true;
        if(!p.serverLevel().destroyBlock(at,false,p))return false;own.putLong("LastPeelAt",now);recordCut(p,b,rel,own);
        if(!held.is(UncannyRegistry.CLEAVER.get()))held.hurtAndBreak(1,p,EquipmentSlot.MAINHAND);return true;
    }
    /** Shared by native completed mining and the deliberate right-click cut. */
    public static void recordCut(ServerPlayer p,BlockPos b,BlockPos rel,CompoundTag own){
        own.putInt("Peeled",own.getInt("Peeled")+1);var shared=world(p.serverLevel(),b,LabyrinthPlace.LAYERED_MAN);
        long now=p.serverLevel().getGameTime();shared.putLong("LastPeel",now);shared.putLong("LastPlayerPeel",now);
        UncannyCellar.cut(p.serverLevel(),b,rel,shared);own.putInt("Engulfment",Math.max(0,own.getInt("Engulfment")-6));
        CellarDialogue.cut(p,b,rel,own,shared);world(p.serverLevel(),b,LabyrinthPlace.LAYERED_MAN,shared);
    }
    public static void talk(ServerPlayer p,LiteraryActor a,LabyrinthPlace place,CompoundTag own){
        if(!LiteraryVignettes.participant(p)||!LiteraryVignettes.inside(p,place))return;
        if(place==LabyrinthPlace.SECOND_WAITRESS&&a.role()==LiteraryActor.UNCANNY_WAITRESS)UncannyDiner.talk(p,a,LiteraryVignettes.base(p,place),own);
        if(place==LabyrinthPlace.SECOND_WAITRESS&&a.role()==LiteraryActor.UNCANNY_FALSE_WAITRESS&&own.getBoolean("AskedMeal")&&!own.getBoolean("Ready")){String line=own.getBoolean("MealEaten127")?"There. That wasn’t so hard, was it?":"You haven’t even tasted it. Tell me what’s wrong.";a.say(WAITRESS,line);}
        if(place==LabyrinthPlace.LAYERED_MAN&&a.role()==LiteraryActor.UNCANNY_PEELER&&!UncannyCellar.askToLeave(p,LiteraryVignettes.base(p,place),own))CellarDialogue.worker(p,own);
    }
    public static boolean locked(ServerPlayer p){if(!LiteraryVignettes.inside(p,LabyrinthPlace.MISSING_SLEEP))return false;var own=LiteraryVignettes.personal(LabyrinthData.get(p.server),p.getUUID(),LabyrinthPlace.MISSING_SLEEP);return own.getInt("Sleeps")>0&&!own.getBoolean("BlockedDoor")&&!failed(own)&&!own.getBoolean("Completed");}
    public static void finishReward(ServerPlayer p,LabyrinthPlace place,CompoundTag own){
        if(place==LabyrinthPlace.PAINTED_INTERIOR)LiteraryVignettes.reward(p,place,own,"BoneRing",new ItemStack(UncannyRegistry.BONE_RING.get()));
        if(place==LabyrinthPlace.MISSING_SLEEP)LiteraryVignettes.reward(p,place,own,"SmokyMirror",new ItemStack(UncannyRegistry.SMOKY_MIRROR.get()));
        // 0.4.191: leaving after tasting her meal costs a moment of nausea.
        if(place==LabyrinthPlace.SECOND_WAITRESS&&own.getBoolean("MealEaten127"))ContestTrades.nausea(p);
    }
    public static void setDoor(ServerLevel l,BlockPos at,boolean open){for(int y=0;y<2;y++){var s=l.getBlockState(at.above(y));if(s.getBlock() instanceof DoorBlock)l.setBlock(at.above(y),s.setValue(DoorBlock.OPEN,open),F);}}
    private static void nativeStep(LiteraryActor a,Vec3 target,double step){var delta=target.subtract(a.position());if(delta.lengthSqr()>.001)a.move(MoverType.SELF,delta.length()<=step?delta:delta.normalize().scale(step));a.setDeltaMovement(Vec3.ZERO);}
}
