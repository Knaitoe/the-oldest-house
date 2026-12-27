package io.github.knaitoe.theoldesthouse.labyrinth;

import io.github.knaitoe.theoldesthouse.house.Chunks;
import io.github.knaitoe.theoldesthouse.house.HouseWatchers;
import io.github.knaitoe.theoldesthouse.network.HouseFadePayload;
import io.github.knaitoe.theoldesthouse.network.HousePackets;
import java.util.*;
import javax.annotation.Nullable;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.component.DataComponents;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.decoration.ItemFrame;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.component.CustomData;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.block.*;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;

/**
 * 0.4.833: the eight visits to the family that lives in the copy of a reader's home. LiteraryCopies lays the copy, {@link FamilyHouse} says
 * where in it everybody and everything is, and here is what happens there. A visit is had once the reader has seen or done its one thing;
 * the next time they come in it is the next one. Nothing changes its place while anybody looks at it.
 */
final class FamilyVisits {
    private static final LabyrinthPlace P=LabyrinthPlace.FAMILY_COPY;
    private static final int F=Block.UPDATE_CLIENTS|Block.UPDATE_KNOWN_SHAPE;
    private static final int LOOK=1,TOUR=2,EXTRA=3,DINNER=4,MISSING=5,OTHERS=6,HEIRLOOM=7,LEAVE=8;
    /** In the copy's record: which laying of it this is, and what has come to stand in it since. */
    static final String LAID="Laid0833";
    private static final String DOOR="ExtraDoor0833",OPEN="ExtraOpen0833",WEAPON="Heirloom";
    /** In the reader's own: what is forgotten when they come in again. */
    private static final String SHUT="Shut0833",CUE="Cue0833",QUIET="Quiet0833",KNOCKS="Knocks0833",ANSWER="Answer0833",OUT="Out0833";
    private FamilyVisits(){}

    /** They come in by the hall: everything of this visit is still to be said. */
    static void arrived(CompoundTag own,CompoundTag meta){for(var key:List.of(SHUT,CUE,QUIET,KNOCKS,ANSWER,OUT,FamilyPride.KEY))own.remove(key);own.putInt(LAID,meta.getInt(LAID));}
    static AABB box(FamilyHouse house,BlockPos b){return AABB.of(house.box().moved(b.getX(),b.getY(),b.getZ()));}
    private static boolean locked(CompoundTag own){return own.getInt("Visit")<=LOOK&&!own.getBoolean("Admitted");}
    private static boolean changed(CompoundTag own){return own.getInt("Visit")>=OTHERS;}
    private static void hall(ServerPlayer p,BlockPos b,double z){p.teleportTo(p.serverLevel(),b.getX()+.5,b.getY(),b.getZ()+z,180,0);}

    // ------------------------------------------------------------------ the family
    private static final String[] NAMES={"The father","The mother","The youngest","The other child"};
    private static final String[] KEYS={FamilyHouse.FATHER,FamilyHouse.MOTHER,FamilyHouse.YOUNGEST,FamilyHouse.NEW_CHILD};
    private static final int FATHER=0,MOTHER=1,YOUNGEST=2,OTHER=3;
    /** The names under which they are remembered. */
    static final List<String> PEOPLE=List.of(KEYS);
    private static Vec3 place(FamilyHouse house,int who,int visit){
        if(who==YOUNGEST&&visit==MISSING)return Vec3.atBottomCenterOf(FamilyPlan.landing(house.extra()));
        return house.people().get(who==FATHER&&(visit==DINNER||visit==MISSING)?FamilyHouse.FATHER_DINNER:who==YOUNGEST&&visit==DINNER?FamilyHouse.YOUNGEST_DINNER:KEYS[who]);
    }
    /** What they stand turned to while nobody talks to them. */
    private static Vec3 turned(FamilyHouse house,int who,int visit){
        if(who==YOUNGEST&&visit==MISSING)return Vec3.atCenterOf(house.extra().at());
        return Vec3.atCenterOf(visit==DINNER||visit==MISSING||who==MOTHER||who==OTHER?house.kitchen():who==FATHER?house.front():house.bed());
    }
    /** Whether anybody looks at somebody who stands there, or would see them if they did. */
    private static boolean seen(ServerLevel l,Vec3 feet){
        for(var p:l.players()){
            if(!p.isAlive()||p.isSleeping()||p.distanceToSqr(feet)>48*48)continue;var eye=p.getEyePosition();var look=p.getLookAngle();
            for(double up:new double[]{.2,1,1.7}){
                var part=feet.add(0,up,0);var way=part.subtract(eye);if(way.lengthSqr()>2.25&&look.dot(way.normalize())<.26)continue;
                if(l.clip(new ClipContext(eye,part,ClipContext.Block.VISUAL,ClipContext.Fluid.NONE,p)).getType()==HitResult.Type.MISS)return true;
            }
        }
        return false;
    }
    /**
     * One of them, where they are to be on this visit; they go there, and others take their place, only while nobody looks, or as the reader comes
     * in. Null while there is nobody.
     */
    private static @Nullable LiteraryActor person(ServerPlayer p,BlockPos b,FamilyHouse house,int who,CompoundTag own,boolean entering){
        int visit=own.getInt("Visit");if(who==OTHER&&!changed(own))return null;
        var l=p.serverLevel();var rel=place(house,who,visit);var spot=rel.add(b.getX(),b.getY(),b.getZ());boolean free=entering||!seen(l,spot);
        boolean fresh=!LiteraryVignettes.shared(p,P).hasUUID(LiteraryVignettes.actorId(p,P,KEYS[who],true));if(fresh&&!free)return null;
        var a=LiteraryVignettes.actor(p,P,KEYS[who],who==FATHER?LiteraryActor.FAMILY_FATHER:who==MOTHER?LiteraryActor.FAMILY_MOTHER:LiteraryActor.FAMILY_CHILD,BlockPos.containing(rel.x,rel.y+.01,rel.z),true);if(a==null)return null;
        if(fresh||a.distanceToSqr(spot)>.01&&free&&(entering||!seen(l,a.position()))){
            var to=turned(house,who,visit).add(b.getX(),b.getY(),b.getZ()).subtract(spot);float yaw=(float)Math.toDegrees(Math.atan2(-to.x,to.z));
            a.moveTo(spot.x,spot.y,spot.z,yaw,0);a.setYBodyRot(yaw);a.setYHeadRot(yaw);
        }
        int phase=changed(own)?1:0;if(a.phase()!=phase&&(fresh||entering||!seen(l,a.position())))a.appearance(a.role(),phase);
        return a;
    }
    private static int who(LiteraryActor a,ServerPlayer p){
        if(a.role()==LiteraryActor.FAMILY_FATHER)return FATHER;if(a.role()==LiteraryActor.FAMILY_MOTHER)return MOTHER;
        var s=LiteraryVignettes.shared(p,P);var id=LiteraryVignettes.actorId(p,P,KEYS[OTHER],true);return s.hasUUID(id)&&s.getUUID(id).equals(a.getUUID())?OTHER:YOUNGEST;
    }
    /** Whoever comes near one of them is looked at; on the day on which they stay too long, from wherever one of them sees them. */
    private static void look(ServerPlayer p,CompoundTag own,BlockPos b,FamilyHouse house,int who,int visit,@Nullable LiteraryActor a){
        if(a==null)return;var proud=visit==TOUR?FamilyPride.of(own,TOLD.indexOf(who)):null;a.mind((proud==null?turned(house,who,visit):Vec3.atCenterOf(proud.at())).add(b.getX(),b.getY(),b.getZ()));double far=visit>=LEAVE?16:5;if(p.distanceToSqr(a)<=far*far)a.regard(p);
    }
    private static boolean meets(ServerPlayer p,@Nullable LiteraryActor a,double far){return a!=null&&p.distanceToSqr(a)<=far*far&&a.hasLineOfSight(p);}
    private static void say(LiteraryActor a,int who,CompoundTag own,String line){a.say(NAMES[who],line);own.putLong(QUIET,a.level().getGameTime()+Dialogue.ticks(line)+10);}
    /** Nobody talks while another of them does. */
    private static boolean quiet(ServerPlayer p,CompoundTag own){return p.level().getGameTime()>=own.getLong(QUIET);}
    /** Something said of their own accord, once a visit. */
    private static boolean cue(ServerPlayer p,CompoundTag own,int number,@Nullable LiteraryActor a,int who,double far,String line){
        if((own.getInt(CUE)>>number&1)!=0||!quiet(p,own)||!meets(p,a,far))return false;own.putInt(CUE,own.getInt(CUE)|1<<number);say(a,who,own,line);return true;
    }

    // ------------------------------------------------------------------ the visits
    /** Who shows which room, the bedroom, the kitchen and the front door, and what they say of it: by what has been changed there at home ({@link FamilyPride.Kind}), or last that nothing has. */
    private static final List<Integer> TOLD=List.of(YOUNGEST,MOTHER,FATHER);
    private static final String[][] ROOMS={
        {"This is our bedroom. We kept the window.","This is our bedroom. We kept that wall.","This is our bedroom. We kept the old door.","This is our bedroom. We kept everything where it was.","This is our bedroom. There was never anything over there.","This is our bedroom. We kept it the way it was."},
        {"We are proud of that window. We would never take it out.","We are proud of that wall. We would never take it down.","We are proud of that door. We would never take it off.","We are proud of the old kitchen. We never move anything.","We are proud of all this room. We would never fill it.","We are proud of the old kitchen. We have not changed it."},
        {"This was always our front door. That was always a window.","This was always our front door. That was always a wall.","This was always our front door. We never wanted another.","This was always our front door. That has always stood there.","This was always our front door. We never put anything there.","This was always our front door."}};
    private static final String NO_KITCHEN="There was no kitchen when we came. We eat standing up.",OTHER_DOOR="This was always our front door. That one was always there too.";
    private static String proud(ServerPlayer p,FamilyHouse house,int room,@Nullable FamilyPride.Change change){
        int kind=change==null?ROOMS[room].length-1:change.kind().ordinal();var taken=LiteraryCopies.taken(p);
        if(TOLD.get(room)==MOTHER&&kind>=FamilyPride.Kind.THING.ordinal()&&taken!=null&&taken.stateAt(house.home(house.kitchen())) instanceof BlockState was&&!cooks(was))return NO_KITCHEN;
        return TOLD.get(room)==FATHER&&change!=null&&change.kind()==FamilyPride.Kind.DOOR&&!house.leaves().contains(change.at())?OTHER_DOOR:ROOMS[room][kind];
    }
    private static boolean cooks(BlockState s){return s.is(Blocks.CRAFTING_TABLE)||s.getBlock() instanceof AbstractFurnaceBlock||s.getBlock() instanceof CampfireBlock||s.getBlock() instanceof AbstractCauldronBlock;}
    static void tick(ServerPlayer p,CompoundTag own,BlockPos b,FamilyHouse house,CompoundTag meta){
        // Its blocks are all that is waited for. A server that is behind is long in taking up what else belongs to so many chunks, and until
        // then nobody was at home; each of the family comes as soon as the spot they stand on does.
        var l=p.serverLevel();var all=box(house,b);IndianLakeRooms.keepLoaded(l,b,all);if(!Chunks.all(l,all))return;
        int visit=own.getInt("Visit");long now=l.getGameTime();
        // Whoever went to sleep in a copy that has been laid again since may have a wall where they lay down.
        if(own.getInt(LAID)!=meta.getInt(LAID)){own.putInt(LAID,meta.getInt(LAID));hall(p,b,-2.5);}
        // As they come in everything is put where it is to be this time; from then on only what nobody looks at.
        boolean entering=!own.getBoolean(SHUT);if(entering){own.putBoolean(SHUT,true);front(l,b,house,false,locked(own));}
        extra(p,own,b,house,meta,visit,entering);if(visit>=OTHERS)photograph(l,b,house,entering);
        var father=person(p,b,house,FATHER,own,entering);var mother=person(p,b,house,MOTHER,own,entering);var youngest=person(p,b,house,YOUNGEST,own,entering);var other=person(p,b,house,OTHER,own,entering);
        look(p,own,b,house,FATHER,visit,father);look(p,own,b,house,MOTHER,visit,mother);look(p,own,b,house,YOUNGEST,visit,youngest);look(p,own,b,house,OTHER,visit,other);
        if(own.contains(OUT)&&now>=own.getLong(OUT)){own.remove(OUT);front(l,b,house,false,false);hall(p,b,FamilyPlan.END+.5);}
        boolean had=own.getInt("Beat")>=visit;
        switch(visit){
            case LOOK->{
                if(own.getBoolean("Admitted")&&own.getInt("Present")>=100&&p.getZ()<b.getZ()+house.front().getZ())own.putInt("Beat",visit);
                if(had&&own.getInt("ThisVisitTicks")>=900)cue(p,own,0,father,FATHER,10,"That will do for today. Come again.");
            }
            case TOUR->{
                // Each of them stands by the thing they have to show, and looks over at what they are proud of.
                if(!FamilyPride.known(p,own,b,house,TOLD.stream().map(who->place(house,who,visit)).toList()))return;int rooms=own.getInt("Tour");var people=new LiteraryActor[]{youngest,mother,father};int next=-1;
                for(int i=0;i<3;i++)if((rooms>>i&1)==0&&meets(p,people[i],8)&&(next<0||p.distanceToSqr(people[i])<p.distanceToSqr(people[next])))next=i;
                if(next>=0&&quiet(p,own)){
                    var proud=FamilyPride.of(own,next);var line=proud(p,house,next,proud);say(people[next],TOLD.get(next),own,line);own.putInt("Tour",rooms|=1<<next);
                    if(proud!=null)people[next].glance(Vec3.atCenterOf(b.offset(proud.at())),25,Dialogue.ticks(line));
                }
                if(rooms==7)own.putInt("Beat",visit);
            }
            case EXTRA->{
                if(meta.getBoolean(DOOR)&&HouseWatchers.sees(p,b.offset(house.extra().at()).getCenter())){own.putBoolean("ExtraSeen",true);own.putInt("Beat",visit);}
                else cue(p,own,0,father,FATHER,8,"We found another door. I would not have put one there.");
            }
            case DINNER->{if(!had)cue(p,own,0,father,FATHER,8,"There is a place for you. Will you eat with us?");else if(own.getBoolean("DinnerEaten"))cue(p,own,1,mother,MOTHER,10,"There is always enough for one more.");}
            case MISSING->{
                if(!had){
                    cue(p,own,0,father,FATHER,8,own.getBoolean("DinnerRefused")?"She waited for you to sit down. Then she was gone.":"She was at the table a minute ago. You know this house.");
                    if(youngest!=null&&now%100<5)l.playSound(null,youngest.blockPosition(),LiteraryRegistry.GIGGLE.get(),SoundSource.BLOCKS,3F,1);
                }
                if(youngest!=null&&youngest.getY()<b.getY()+house.extra().at().getY()-3&&meets(p,youngest,3)){own.putBoolean("FoundChild",true);own.putInt("Beat",visit);cue(p,own,1,youngest,YOUNGEST,3,"It goes further down. I counted.");}
            }
            case OTHERS->{
                if(father!=null&&father.phase()==1){own.putBoolean("FamilyChanged",true);if(HouseWatchers.sees(p,father.getEyePosition()))own.putInt("Beat",visit);cue(p,own,0,father,FATHER,8,"Can we help you? We have lived here a long time.");}
            }
            case HEIRLOOM->{
                if(!meta.hasUUID(WEAPON)&&!hangs(p,b,house,meta,entering)){if(father!=null&&WeaponHistory.remembered(p)==null)cue(p,own,0,father,FATHER,24,"You have not brought a weapon with days in it. Carry one before you return.");return;}
                if(own.getBoolean("HeirloomTaken"))own.putInt("Beat",visit);else cue(p,own,1,father,FATHER,8,"That was on the wall when we came. We never took it down.");
            }
            default->{
                if(own.getInt("ThisVisitTicks")<300||father==null||own.getBoolean("Ready"))return;
                if(!own.getBoolean("AskedToLeave")){own.putBoolean("AskedToLeave",true);nearer(p,b,house,father);say(father,FATHER,own,"We have been polite. It is time for you to leave.");}
                else if(quiet(p,own)&&now>=own.getLong(QUIET)+300){nearer(p,b,house,father);say(father,FATHER,own,"You know where the door is. You always did.");}
            }
        }
    }
    /** He comes to whichever room the reader is in; nobody sees him come. */
    private static void nearer(ServerPlayer p,BlockPos b,FamilyHouse house,LiteraryActor father){
        var l=p.serverLevel();if(meets(p,father,10)||seen(l,father.position()))return;
        house.people().values().stream().map(at->at.add(b.getX(),b.getY(),b.getZ())).filter(at->at.distanceToSqr(p.position())>4&&at.distanceToSqr(p.position())<p.distanceToSqr(father)&&!seen(l,at)
            &&l.getEntitiesOfClass(LiteraryActor.class,new AABB(at,at).inflate(.6)).isEmpty()).min(Comparator.comparingDouble(at->at.distanceToSqr(p.position()))).ifPresent(at->father.moveTo(at.x,at.y,at.z,father.getYRot(),0));
    }

    // ------------------------------------------------------------------ the two doors, the photograph and the weapon
    /** Their front door, both leaves of it: an iron one that is not locked stays open, there is no hand that opens it. */
    private static void front(ServerLevel l,BlockPos b,FamilyHouse house,boolean open,boolean locked){
        for(var leaf:house.leaves()){var at=b.offset(leaf);var s=l.getBlockState(at);if(s.getBlock() instanceof DoorBlock door){boolean now=open||!locked&&!door.type().canOpenByHand();if(s.getValue(DoorBlock.OPEN)!=now)l.setBlock(at,s.setValue(DoorBlock.OPEN,now),F);}}
    }
    /** From the third visit on there is a door nobody built, with a stair closed in behind it, and from the fifth it stands open. */
    private static void extra(ServerPlayer p,CompoundTag own,BlockPos b,FamilyHouse house,CompoundTag meta,int visit,boolean entering){
        if(visit<EXTRA||meta.getBoolean(OPEN))return;var l=p.serverLevel();var at=b.offset(house.extra().at());
        if((!meta.getBoolean(DOOR)||visit>=MISSING)&&(entering||!LiteraryVignettes.watched(l,at.getCenter())&&!LiteraryVignettes.watched(l,at.above().getCenter())))stands(l,b,house,meta,visit>=MISSING);
        if(own.getInt(KNOCKS)>0&&l.getGameTime()>=own.getLong(ANSWER)){own.putInt(KNOCKS,own.getInt(KNOCKS)-1);own.putLong(ANSWER,l.getGameTime()+10);l.playSound(null,at.relative(house.extra().facing()),SoundEvents.ZOMBIE_ATTACK_IRON_DOOR,SoundSource.BLOCKS,.3F,.6F);}
    }
    private static void stands(ServerLevel l,BlockPos b,FamilyHouse house,CompoundTag meta,boolean open){
        var door=house.extra();var foot=b.offset(door.at());
        if(!meta.getBoolean(DOOR)){var stair=FamilyPlan.stair(l,foot,door.facing());stair.forEach((at,s)->clear(l,at,s));stair.keySet().forEach(at->WayIn.unhang(Ground.of(l),at));}
        for(int y=0;y<=1;y++)clear(l,foot.above(y),Blocks.AIR.defaultBlockState());NovelRooms.door(l,foot,door.facing(),Blocks.IRON_DOOR,open);
        for(int y=0;y<=1;y++)WayIn.unhang(Ground.of(l),foot.above(y));meta.putBoolean(DOOR,true);if(open)meta.putBoolean(OPEN,true);LiteraryCopies.still(l,box(house,b));LiteraryCopies.get(l.getServer()).setDirty();
    }
    /** Lays a block where one of the home's stood, which leaves nothing behind. */
    private static void clear(ServerLevel l,BlockPos at,BlockState s){if(l.getBlockEntity(at) instanceof net.minecraft.world.Clearable held)held.clearContent();l.setBlock(at,s,F);}
    private static void photograph(ServerLevel l,BlockPos b,FamilyHouse house,boolean entering){
        var at=b.offset(house.photo().at());var s=l.getBlockState(at);
        if(s.is(LiteraryRegistry.PROP.get())&&s.getValue(LiteraryPropBlock.KIND)==LiteraryPropBlock.Kind.PHOTO&&s.getValue(LiteraryPropBlock.STAGE)==1&&(entering||!LiteraryVignettes.watched(l,at.getCenter())))l.setBlock(at,s.setValue(LiteraryPropBlock.STAGE,2),F);
    }
    /** The copy of the weapon that remembers the most of the reader, in the one frame that is not locked. */
    private static boolean hangs(ServerPlayer p,BlockPos b,FamilyHouse house,CompoundTag meta,boolean entering){
        var favorite=WeaponHistory.remembered(p);var sample=favorite==null?ItemStack.EMPTY:WeaponHistory.sample(p,favorite);if(sample.isEmpty())return false;
        var l=p.serverLevel();var at=b.offset(house.frame().at());var facing=house.frame().facing();if(!entering&&LiteraryVignettes.watched(l,at.getCenter()))return false;
        var wall=at.relative(facing.getOpposite());if(!l.getBlockState(wall).isFaceSturdy(l,wall,facing))l.setBlock(wall,Blocks.LIGHT_GRAY_TERRACOTTA.defaultBlockState(),F);
        WeaponHistory.markCopy(sample);var frame=new ItemFrame(l,at,facing);frame.addTag(LiteraryCopies.HEIRLOOM);frame.getPersistentData().putUUID("Reader",p.getUUID());LiteraryCopies.fixFrame(frame);frame.setItem(sample,false);
        if(!l.addFreshEntity(frame))return false;meta.putUUID(WEAPON,frame.getUUID());LiteraryCopies.get(p.server).setDirty();return true;
    }
    static boolean take(ServerPlayer p,ItemFrame frame){
        var d=LabyrinthData.get(p.server);var own=LiteraryVignettes.personal(d,p.getUUID(),P);if(own.getInt("Visit")!=HEIRLOOM||own.getBoolean("HeirloomTaken")||frame.getItem().isEmpty())return false;
        if(!p.getMainHandItem().isEmpty()){notice(p,"You would need a hand free to take it down.");return true;}
        var actual=frame.getItem().copy();WeaponHistory.markCopy(actual);frame.setItem(ItemStack.EMPTY,false);own.putBoolean("HeirloomTaken",true);own.putInt("Beat",HEIRLOOM);LiteraryVignettes.save(d,p.getUUID(),P,own);LiteraryVignettes.give(p,actual);return true;
    }

    // ------------------------------------------------------------------ the reader's hand
    private static void notice(ServerPlayer p,String line){p.displayClientMessage(Component.literal(line),true);}
    private static void line(ServerPlayer p,String line){p.displayClientMessage(Component.literal(line).withStyle(ChatFormatting.GRAY,ChatFormatting.ITALIC),false);}
    /** A knock: at their front door he answers, and at the other one something does. */
    static void knock(ServerPlayer p,CompoundTag own,BlockPos b,FamilyHouse house,CompoundTag meta,BlockPos at){
        var l=p.serverLevel();var rel=at.subtract(b);var extra=house.extra().at();
        if(meta.getBoolean(DOOR)&&!meta.getBoolean(OPEN)&&(rel.equals(extra)||rel.equals(extra.above()))){own.putInt(KNOCKS,Math.min(3,own.getInt(KNOCKS)+1));own.putLong(ANSWER,l.getGameTime()+30);return;}
        if(!house.leaves().contains(rel))return;l.playSound(null,at,SoundEvents.WOOD_HIT,SoundSource.BLOCKS,.6F,1);var father=person(p,b,house,FATHER,own,false);
        if(locked(own)){own.putBoolean("Knocked",true);if(father!=null)say(father,FATHER,own,"What do you want? This is our house.");}else if(father!=null&&p.distanceToSqr(father)<144)say(father,FATHER,own,"It is open.");
    }
    static boolean click(ServerPlayer p,CompoundTag own,BlockPos b,FamilyHouse house,CompoundTag meta,BlockPos at){
        var l=p.serverLevel();var rel=at.subtract(b);var s=l.getBlockState(at);var extra=house.extra();
        if(house.leaves().contains(rel)&&locked(own)){knock(p,own,b,house,meta,at);var father=person(p,b,house,FATHER,own,false);if(father!=null)welcome(p,own,father);return true;}
        if(meta.getBoolean(DOOR)&&(rel.equals(extra.at())||rel.equals(extra.at().above()))){
            if(own.getInt("Visit")<MISSING)notice(p,"You did not build this door.");else if(!meta.getBoolean(OPEN))stands(l,b,house,meta,true);return true;
        }
        if(meta.getBoolean(OPEN)&&s.getBlock() instanceof DoorBlock&&(rel.equals(FamilyPlan.last(extra))||rel.equals(FamilyPlan.last(extra).above()))){notice(p,"The handle turns. The door does not open.");return true;}
        if(s.getBlock() instanceof DoorBlock&&locked(own)){notice(p,"It is locked.");return true;}
        if(rel.equals(house.photo().at())&&s.is(LiteraryRegistry.PROP.get())){line(p,s.getValue(LiteraryPropBlock.STAGE)==2?"Four people in front of a house. It is this house. The dust on the frame has not been touched.":"Three people in front of a house. It is this house.");return true;}
        return false;
    }
    /** What they say to somebody who comes up and speaks to them, for each of the visits. */
    private static final String[][] LINES={
        {"It came with everything in it.","It needed very little work.","We do not use that door.","She made enough for five.","She knows this house. So do you.","Have we met? People say that here.","That was on the wall when we came. We never took it down.","Stay a little. Not long."},
        {"You look like you know your way around.","The cupboards were empty when we came.","It is locked. Not from this side.","He would like to ask you himself.","She only hides where you would.","You look like somebody. I cannot think who.","It is the only thing here that comes off the wall.","He will not ask twice."},
        {"That is my bed.","There was a dent in the pillow when we came.","If you knock, it knocks back.","We always set one more.","It goes further down. I counted.","Somebody had my bed before me.","It is heavier than it looks.","You can come back when we are gone."},
        {"","","","","","Are you the one who built it?","Is that one yours?","Who minds the house then?"}};
    static void talk(ServerPlayer p,CompoundTag own,LiteraryActor a){
        int visit=own.getInt("Visit"),who=who(a,p);boolean choice=locked(own)||visit==DINNER&&own.getInt("Beat")<DINNER||visit>=LEAVE&&own.getBoolean("AskedToLeave")&&!own.getBoolean("Ready");
        if(choice&&who==FATHER){welcome(p,own,a);return;}
        String line=visit>=LEAVE&&own.getBoolean("Ready")&&who==FATHER?"Thank you for minding the place while we were away.":LINES[who][Math.clamp(visit,1,8)-1];if(!line.isEmpty())say(a,who,own,line);
    }
    private static void welcome(ServerPlayer p,CompoundTag own,LiteraryActor a){
        int visit=own.getInt("Visit");Map<Integer,ItemStack> icons=new HashMap<>();
        if(visit>=LEAVE){icons.put(0,LiteraryChoiceMenu.icon(Items.OAK_DOOR,"I will leave"));icons.put(4,LiteraryChoiceMenu.icon(Items.BARRIER,"I am staying"));}
        else if(visit==DINNER){icons.put(2,LiteraryChoiceMenu.icon(Items.SUSPICIOUS_STEW,"Accept dinner"));icons.put(4,LiteraryChoiceMenu.icon(Items.BOWL,"Refuse dinner"));}
        else icons.put(0,LiteraryChoiceMenu.icon(Items.OAK_DOOR,"May I come in?"));
        LiteraryChoiceMenu.open(p,"The father's welcome",icons,()->LiteraryVignettes.inside(p,P)&&p.distanceToSqr(a)<36,slot->{
            var d=LabyrinthData.get(p.server);var now=LiteraryVignettes.personal(d,p.getUUID(),P);boolean staying=false;if(now.getInt("Visit")!=visit||!icons.containsKey(slot))return false;
            if(visit>=LEAVE){
                if(now.getBoolean("Ready"))return false;staying=slot==4;say(a,FATHER,now,"Thank you for minding the place while we were away.");
                LiteraryVignettes.ready(p,P,now,staying?"refused_the_familys_request_to_leave":"left_when_the_family_asked");
            }else if(visit==DINNER){
                if(now.getInt("Beat")>=DINNER)return false;if(slot==2)served(p,now,a);
                else{now.putBoolean("DinnerRefused",true);now.putInt("Beat",DINNER);say(a,FATHER,now,"I thought you would stay for dinner.");now.putLong(OUT,p.level().getGameTime()+45);HousePackets.send(p,new HouseFadePayload(40,20,30));}
            }else{
                boolean knocked=now.getBoolean("Knocked");now.putBoolean("Admitted",true);var b=LiteraryCopies.base(p.server,p.getUUID(),P);var house=LiteraryCopies.house(p);if(b!=null&&house!=null)front(p.serverLevel(),b,house,true,false);
                say(a,FATHER,now,knocked?"A quick look. We have lived here a long time.":"We did not hear you knock. A quick look, then.");
            }
            LiteraryVignettes.save(d,p.getUUID(),P,now);
            if(staying){HousePackets.send(p,new HouseFadePayload(20,40,40));LabyrinthDoors.goToJunction(p);}
            return true;});
    }
    /** A bowl of stew, and another for whoever has lost theirs. */
    private static void served(ServerPlayer p,CompoundTag now,LiteraryActor a){
        if(now.hasUUID("MealToken")){var token=now.getUUID("MealToken");if(StoryThings.carries(p,s->s.is(LiteraryRegistry.STEW.get())&&s.has(DataComponents.CUSTOM_DATA)&&s.get(DataComponents.CUSTOM_DATA).copyTag().hasUUID("MealToken")&&s.get(DataComponents.CUSTOM_DATA).copyTag().getUUID("MealToken").equals(token))){say(a,FATHER,now,"You have yours. Eat it while it is hot.");return;}}
        var meal=LiteraryVignettes.mark(p,P,"Dinner",new ItemStack(LiteraryRegistry.STEW.get()));var token=UUID.randomUUID();CustomData.update(DataComponents.CUSTOM_DATA,meal,t->t.putUUID("MealToken",token));
        now.putUUID("MealToken",token);now.putBoolean("DinnerGiven",true);LiteraryVignettes.give(p,meal);say(a,FATHER,now,"Eat it while it is hot.");
    }
}
