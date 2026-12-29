package io.github.knaitoe.theoldesthouse.labyrinth;

import java.util.Arrays;
import javax.annotation.Nullable;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.protocol.game.ClientboundStopSoundPacket;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.HorizontalDirectionalBlock;
import net.minecraft.world.phys.Vec3;

/**
 * 0.4.782, Further Down: what is behind the hall's apartment doors, heard through them, and how each answers a knock. Every beat is
 * timed off the room's own age, kept in the reader's visit, so it waits while they are away and goes on when they come back.
 */
public final class HouseReadHallDoors {
    private HouseReadHallDoors(){}
    private static final int F=Block.UPDATE_CLIENTS|Block.UPDATE_KNOWN_SHAPE;

    /** What carries through a flat's door now; null for nothing. The old woman's door carries nothing: her crying would be a voice. */
    public static @Nullable DoorSounds.Carry through(CompoundTag visit,HouseReadHall.Flat flat){
        return switch(flat){
            case KID->kidBusy(visit)?null:DoorSounds.Carry.BALL;
            // The music cuts dead at the knock; the dog leaves off for the door; the television and the tap go off a moment later.
            case MUSIC->knocked(visit,flat)?null:DoorSounds.Carry.MUSIC;
            case DOG->knocked(visit,flat)?null:DoorSounds.Carry.DOG;
            // 0.4.783: while its door stands open the set is off, then snow; once it has slammed, the static goes on through it.
            case TELEVISION->visit.getBoolean("TvSlammed")?DoorSounds.Carry.TELEVISION:visit.contains("TvOpenAt")||beat(visit,flat)>=1?null:DoorSounds.Carry.TELEVISION;
            case WATER->beat(visit,flat)>=5?null:DoorSounds.Carry.WATER;
            case WOMAN->null;
        };
    }
    static void knocked(ServerPlayer p,BlockPos b,CompoundTag visit,int age,HouseReadHall.Flat flat){
        if(flat==HouseReadHall.Flat.KID){kidKnocked(p,visit,age);return;}
        // Doors 2 to 5 answer their first knock only; later knocks sound, and nothing answers. From the knock, someone is looking out.
        if(flat==HouseReadHall.Flat.WOMAN){womanKnocked(p,b,visit,age);return;}
        // 0.4.783: the television door, once it has opened behind the reader, answers nothing.
        if(flat==HouseReadHall.Flat.TELEVISION&&visit.contains("TvOpenAt"))return;
        if(knocked(visit,flat))return;
        visit.putInt(key(flat)+"KnockedAt",age);turn(p.serverLevel(),b.offset(flat.foot().above()));
        var door=b.offset(flat.door);
        if(flat==HouseReadHall.Flat.MUSIC){stop(p,DoorSounds.Carry.MUSIC);HouseReadHall.heard(p,"hall_music_stop",door);}
        if(flat==HouseReadHall.Flat.DOG)stop(p,DoorSounds.Carry.DOG);
    }
    static void tick(ServerPlayer p,BlockPos b,CompoundTag visit,int age){
        kid(p,b,visit,age);
        woman(p,b,visit,age);
        television(p,b,visit,age);
        dogBarks(p,b,visit,age);
        leaks(p,b,visit,age);
        darken(p,b,visit);
        for(var flat:ANSWERING){
            if(!knocked(visit,flat)||flat==HouseReadHall.Flat.TELEVISION&&visit.contains("TvOpenAt"))continue;int since=age-visit.getInt(key(flat)+"KnockedAt"),beat=beat(visit,flat);var at=beats(flat);
            while(beat<at.length&&since>=at[beat]){answer(p,b,flat,beat);beat++;visit.putInt(key(flat)+"Beat",beat);}
        }
        // After the tap is turned, a slow leak, heard near the door.
        var water=HouseReadHall.Flat.WATER;
        if(beat(visit,water)>=beats(water).length&&age-visit.getInt("WaterKnockedAt")>=DRIPS&&age-visit.getInt("WaterDripAt")>=DRIP&&near(p,b.offset(water.door),8)){
            visit.putInt("WaterDripAt",age);LiteraryVignettes.heard(p,HouseReadRegistry.DRIP.get(),b.offset(water.door),.6f,1f);HouseReadHall.heard(p,"hall_drip",b.offset(water.door));}
    }
    /** Cuts a carry this reader may be hearing through a door, at once. */
    static void stop(ServerPlayer p,DoorSounds.Carry carry){p.connection.send(new ClientboundStopSoundPacket(carry.soundId(),SoundSource.AMBIENT));}

    // ------------------------------------------------------------------------------------------------ doors 2 to 5
    private static final java.util.List<HouseReadHall.Flat> ANSWERING=java.util.List.of(HouseReadHall.Flat.MUSIC,HouseReadHall.Flat.DOG,HouseReadHall.Flat.TELEVISION,HouseReadHall.Flat.WATER);
    /** How near the dog door a reader is barked at, and how often while they stay; how near the water door the leak is heard. */
    static final int BARK_NEAR=5,BARK_EVERY=100,DRIP=40,DRIPS=210;
    /** Each door's answer, in ticks from its first knock. */
    static int[] beats(HouseReadHall.Flat flat){
        return switch(flat){
            // Feet come to stand at the door, pair after pair, until the light under it is blocked; then the card.
            case MUSIC->new int[]{20,40,60,80};
            // Scratching at the foot of the door, at the peephole, at the top of the frame; one whine; the light out; the tag.
            case DOG->new int[]{10,35,60,90,100,130};
            case TELEVISION->new int[]{10};
            // Running water rises; through the peephole and under the door; spreading; the door bulging; the tap turned; falling away.
            case WATER->new int[]{10,30,50,70,110,130,170};
            default->new int[0];
        };
    }
    static String key(HouseReadHall.Flat flat){var k=flat.key();return Character.toUpperCase(k.charAt(0))+k.substring(1);}
    private static boolean knocked(CompoundTag visit,HouseReadHall.Flat flat){return visit.contains(key(flat)+"KnockedAt");}
    private static int beat(CompoundTag visit,HouseReadHall.Flat flat){return visit.getInt(key(flat)+"Beat");}
    private static boolean near(ServerPlayer p,BlockPos door,double reach){var c=net.minecraft.world.phys.Vec3.atBottomCenterOf(door);double dx=p.getX()-c.x,dz=p.getZ()-c.z;return dx*dx+dz*dz<=reach*reach;}
    private static void answer(ServerPlayer p,BlockPos b,HouseReadHall.Flat flat,int beat){
        var l=p.serverLevel();var door=b.offset(flat.door);var foot=b.offset(flat.foot());var peep=foot.above();var in=b.offset(flat.foot().relative(flat.facing().getOpposite()));
        switch(flat){
            case MUSIC->{
                if(beat<3){lift(l,foot,beat+1);LiteraryVignettes.heard(p,HouseReadRegistry.STEP.get(),foot,.7f,.9f+.05f*beat);HouseReadHall.heard(p,"hall_feet",foot);}
                else{put(l,in,HouseReadPropBlock.Part.INVITATION,flat);LiteraryVignettes.heard(p,net.minecraft.sounds.SoundEvents.BOOK_PAGE_TURN,foot,.8f,1f);HouseReadHall.heard(p,"hall_invitation",in);}
            }
            case DOG->{
                if(beat<3){var at=door.above(beat);LiteraryVignettes.heard(p,HouseReadRegistry.SCRATCH.get(),at,.8f,1f);HouseReadHall.heard(p,"hall_scratch",at);}
                else if(beat==3){LiteraryVignettes.heard(p,net.minecraft.sounds.SoundEvents.WOLF_WHINE,door,.8f,1f);HouseReadHall.heard(p,"hall_whine",door);}
                else if(beat==4)turn(l,foot);
                else{put(l,in,HouseReadPropBlock.Part.COLLAR_TAG,flat);LiteraryVignettes.heard(p,net.minecraft.sounds.SoundEvents.CHAIN_STEP,foot,.8f,1.2f);HouseReadHall.heard(p,"hall_tag",in);}
            }
            case TELEVISION->{turn(l,foot);stop(p,DoorSounds.Carry.TELEVISION);LiteraryVignettes.heard(p,HouseReadRegistry.TV_OFF.get(),door,.8f,1f);HouseReadHall.heard(p,"hall_tv_off",door);}
            case WATER->{
                switch(beat){
                    case 0->{LiteraryVignettes.heard(p,HouseReadRegistry.WATER_RISE.get(),door,.9f,1f);HouseReadHall.heard(p,"hall_water_rise",door);}
                    case 1->{lift(l,peep,2);lift(l,foot,1);}
                    case 2->lift(l,foot,2);
                    case 3->{lift(l,peep,3);lift(l,foot,3);}
                    case 4->{stop(p,DoorSounds.Carry.WATER);LiteraryVignettes.heard(p,HouseReadRegistry.TAP_OFF.get(),door,.9f,1f);HouseReadHall.heard(p,"hall_tap_off",door);}
                    case 5->{lift(l,peep,1);lift(l,foot,2);}
                    default->lift(l,foot,1);
                }
            }
            default->{}
        }
    }
    /** The dog barks at a reader coming near its door, and again every few seconds while they stay, until its door is knocked. */
    private static void dogBarks(ServerPlayer p,BlockPos b,CompoundTag visit,int age){
        var dog=HouseReadHall.Flat.DOG;var door=b.offset(dog.door);
        if(knocked(visit,dog)||!near(p,door,BARK_NEAR)||visit.contains("DogBarkAt")&&age-visit.getInt("DogBarkAt")<BARK_EVERY)return;
        visit.putInt("DogBarkAt",age);LiteraryVignettes.heard(p,net.minecraft.sounds.SoundEvents.WOLF_AMBIENT,door,1f,1f);HouseReadHall.heard(p,"hall_bark",door);
    }
    /** How near a door what carries through it is heard leaking out into the hall. */
    static final int LEAK_NEAR=5;
    /**
     * What carries through each door leaks out under it into the hall, quieter, heard within a few blocks of the door, as the dog's
     * barking is. The door the reader stands at is heard through it instead, by the House's listening.
     */
    private static void leaks(ServerPlayer p,BlockPos b,CompoundTag visit,int age){
        var at=DoorSounds.nearestClosed(p,LabyrinthData.get(p.server));
        for(var flat:HouseReadHall.Flat.values()){
            var carry=through(visit,flat);var door=b.offset(flat.door);String key=key(flat)+"LeakAt";
            if(carry==null||!near(p,door,LEAK_NEAR)||at!=null&&at.lower.equals(door)||visit.contains(key)&&age-visit.getInt(key)<carry.every)continue;
            visit.putInt(key,age);var c=net.minecraft.world.phys.Vec3.atBottomCenterOf(door).add(0,.3,0);
            p.connection.send(new net.minecraft.network.protocol.game.ClientboundSoundPacket(net.minecraft.core.Holder.direct(carry.sound.get()),SoundSource.AMBIENT,c.x,c.y,c.z,.4F,.95F,p.getRandom().nextLong()));
            HouseReadHall.heard(p,"hall_leak",door);
        }
    }
    private static void lift(net.minecraft.server.level.ServerLevel l,BlockPos at,int lifted){var s=l.getBlockState(at);if(s.is(HouseReadRegistry.FITTING.get()))BuildBlocks.set(l,at,s.setValue(HouseReadPropBlock.LIFTED,lifted),F);}
    /** 0.4.783: how far past a struck door the reader walks before the lamp over it goes out. */
    static final double PAST=2;
    /**
     * The hall goes dark behind the reader and stays dark: the lamp over each door they struck, once they are {@link #PAST} beyond it,
     * and by {@link HouseReadHall#FAR} every peephole. Only fittings are turned, so a door standing open keeps its empty face.
     */
    private static void darken(ServerPlayer p,BlockPos b,CompoundTag visit){
        var l=p.serverLevel();double z=p.getZ()-b.getZ();
        for(var flat:HouseReadHall.Flat.values()){var k=key(flat);
            if(visit.getBoolean(k+"Struck")&&!visit.getBoolean(k+"LampOut")&&z<flat.door.getZ()+.5-PAST){visit.putBoolean(k+"LampOut",true);turn(l,b.offset(flat.foot().above(3)));}}
        if(!visit.getBoolean("PeepsDark")&&z<HouseReadHall.FAR){visit.putBoolean("PeepsDark",true);
            for(var flat:HouseReadHall.Flat.values())turn(l,b.offset(flat.foot().above()));}
    }
    private static void turn(net.minecraft.server.level.ServerLevel l,BlockPos at){var s=l.getBlockState(at);if(s.is(HouseReadRegistry.FITTING.get()))BuildBlocks.set(l,at,s.setValue(HouseReadPropBlock.TURNED,true),F);}
    private static void put(net.minecraft.server.level.ServerLevel l,BlockPos at,HouseReadPropBlock.Part part,HouseReadHall.Flat flat){
        if(NavigationAids.isClear(l.getBlockState(at)))BuildBlocks.set(l,at,HouseReadRooms.part(part).setValue(HorizontalDirectionalBlock.FACING,flat.facing().getOpposite()),F);
    }

    // ------------------------------------------------------------------------------------------------ 0.4.783: the door behind
    /** The television's beats, in ticks from the reader turning to face it: the picture, static again, the slam. */
    public static final int T_PICTURE=20,T_STATIC=60,T_SLAM=80;
    /** How far off the reader's look something may be and still be faced, and how far away. */
    static final double FACE_CONE=35,FACE_FAR=16;
    /** Whether the reader is facing a point: within {@link #FACE_CONE} degrees of their look and {@link #FACE_FAR} blocks. */
    public static boolean facing(ServerPlayer p,Vec3 at){
        var to=at.subtract(p.getEyePosition());double far=to.length();if(far<1e-3||far>FACE_FAR)return false;
        return p.getLookAngle().dot(to.scale(1/far))>=Math.cos(Math.toRadians(FACE_CONE));
    }
    /**
     * Once the reader is past the middle of the hall, the television door creaks open behind them, onto the set, off. If they turn to
     * face it, it comes on to snow, then a picture of this hall from behind with a figure in it in the reader's skin (drawn by the
     * client: the set turned), then snow again, and the door slams on it, waiting for a reader in its doorway to be out of it. After
     * that the static goes on through the door, and the door answers nothing and never opens again.
     */
    /**
     * Whether the reader can see the set's screen: facing it, and the line from their eyes to it passing through the television's
     * doorway, between its jambs and under its head, wherever it crosses the door's two faces ahead of them.
     */
    static boolean sees(ServerPlayer p,BlockPos b){
        var screen=HouseReadHall.screen(b);if(!facing(p,screen))return false;
        var eyes=p.getEyePosition();var door=b.offset(HouseReadHall.Flat.TELEVISION.door);
        for(int face=0;face<=1;face++){double x=door.getX()+face;if(eyes.x>=x)continue;
            double t=(x-eyes.x)/(screen.x-eyes.x);if(t<0||t>1)continue;
            double y=eyes.y+(screen.y-eyes.y)*t,z=eyes.z+(screen.z-eyes.z)*t;
            if(z<=door.getZ()+.05||z>=door.getZ()+.95||y<=door.getY()||y>=door.getY()+2)return false;}
        return true;
    }
    private static void television(ServerPlayer p,BlockPos b,CompoundTag visit,int age){
        if(visit.getBoolean("TvSlammed"))return;
        var flat=HouseReadHall.Flat.TELEVISION;var l=p.serverLevel();var door=b.offset(flat.door);var foot=b.offset(flat.foot());var set=b.offset(HouseReadHall.TV_AT);
        if(!visit.contains("TvOpenAt")){
            if(p.getZ()>=b.getZ()+HouseReadHall.MIDDLE||facing(p,Vec3.atCenterOf(door)))return;
            visit.putInt("TvOpenAt",age);stop(p,DoorSounds.Carry.TELEVISION);
            // What is on its face in the hall is not there while it stands open, as at her door.
            BuildBlocks.set(l,foot,Blocks.AIR.defaultBlockState(),F);BuildBlocks.set(l,foot.above(),Blocks.AIR.defaultBlockState(),F);
            var s=l.getBlockState(door);if(s.getBlock() instanceof net.minecraft.world.level.block.DoorBlock d)d.setOpen(null,l,s,door,true);
            LiteraryVignettes.heard(p,HouseReadRegistry.DOOR_CREAK.get(),door.above(),.9f,1f);HouseReadHall.heard(p,"hall_creak",door);
            return;
        }
        if(!visit.contains("TvTurnedAt")){
            if(!sees(p,b))return;
            visit.putInt("TvTurnedAt",age);screen(l,set,3,false);
            LiteraryVignettes.heard(p,HouseReadRegistry.TV_STATIC.get(),set,.8f,1f);HouseReadHall.heard(p,"hall_static",set);
        }
        int since=age-visit.getInt("TvTurnedAt"),beat=visit.getInt("TvBeat");
        if(beat==0&&since>=T_PICTURE){beat++;screen(l,set,3,true);HouseReadHall.heard(p,"hall_picture",set);}
        if(beat==1&&since>=T_STATIC){beat++;screen(l,set,3,false);LiteraryVignettes.heard(p,HouseReadRegistry.TV_STATIC.get(),set,.8f,1f);HouseReadHall.heard(p,"hall_static",set);}
        if(beat==2&&since>=T_SLAM&&!doorway(p,door)){beat++;visit.putBoolean("TvSlammed",true);
            var s=l.getBlockState(door);if(s.getBlock() instanceof net.minecraft.world.level.block.DoorBlock)l.setBlock(door,s.setValue(net.minecraft.world.level.block.DoorBlock.OPEN,false),Block.UPDATE_ALL);
            LiteraryVignettes.heard(p,HouseReadRegistry.SLAM.get(),door.above(),1f,1f);HouseReadHall.heard(p,"hall_tv_slam",door);
            // Its peephole black at once; the blue under it lit again, the static going on behind it.
            BuildBlocks.set(l,foot.above(),HouseReadRooms.part(HouseReadPropBlock.Part.PEEPHOLE).setValue(HorizontalDirectionalBlock.FACING,flat.facing().getOpposite()).setValue(HouseReadPropBlock.TURNED,true),F);
            BuildBlocks.set(l,foot,HouseReadRooms.part(HouseReadPropBlock.Part.UNDER_BLUE).setValue(HorizontalDirectionalBlock.FACING,flat.facing().getOpposite()),F);}
        visit.putInt("TvBeat",beat);
    }
    /** The set's screen: a channel (3 is snow) and whether it is turned (off on channel 0; the hall from behind, on snow's channel). */
    private static void screen(net.minecraft.server.level.ServerLevel l,BlockPos at,int channel,boolean turned){
        var s=l.getBlockState(at);if(s.is(HouseReadRegistry.FITTING.get()))BuildBlocks.set(l,at,s.setValue(HouseReadPropBlock.LIFTED,channel).setValue(HouseReadPropBlock.TURNED,turned),F);
    }

    // ------------------------------------------------------------------------------------------------ the old woman
    /** Her beats, in ticks from her first knock: the light under the door, the chain, the door, her line, she sees who it is, (0.4.786,
     * owner: "give the old woman a brief pause and a "you're not danny," before she lunges and retreats") a pause and her second line,
     * the lean, the slam. */
    public static final int W_LIGHT=10,W_CHAIN=25,W_OPEN=35,W_LINE=45,W_SEES=85,W_NOT=115,W_LEAN=135,W_SLAM=155;
    /** How far short of the reader's eyes her face comes, how far from her door she leans at most, and over how many ticks. */
    public static final double LEAN_SHORT=.7,LEAN_MOST=2.5;
    public static final int LEAN_TICKS=6;
    static final String LINE="Danny? You've got your key, love.",NOT_DANNY="You're not Danny.",CRYING="Behind the door, she is crying.";
    /** Her two skins' own colours, fair and dark, as tools/paint_house_read_cast.py paints them. */
    private static final int FAIR_SKIN=0xE9CDB9,DARK_SKIN=0x5B3B2B;
    /** Her look for a reader: whichever of her two skins is further from the reader's own tone; one the House has not read gets the fair. */
    public static int womanSkin(int tone){
        if(tone<0)return HouseReadHall.WOMAN_FAIR;
        return far(tone,DARK_SKIN)>far(tone,FAIR_SKIN)?HouseReadHall.WOMAN_DARK:HouseReadHall.WOMAN_FAIR;
    }
    private static int far(int a,int b){int r=(a>>16&255)-(b>>16&255),g=(a>>8&255)-(b>>8&255),bl=(a&255)-(b&255);return r*r+g*g+bl*bl;}
    private static void woman(ServerPlayer p,BlockPos b,CompoundTag visit,int age){
        if(!visit.contains("WomanKnockedAt")||visit.getBoolean("WomanSlammed"))return;
        var flat=HouseReadHall.Flat.WOMAN;var l=p.serverLevel();var door=b.offset(flat.door);var foot=b.offset(flat.foot());
        int since=age-visit.getInt("WomanKnockedAt"),beat=visit.getInt("WomanBeat");
        if(beat==0&&since>=W_LIGHT){beat++;
            // A light comes on inside, and under the door.
            BuildBlocks.set(l,foot,HouseReadRooms.part(HouseReadPropBlock.Part.UNDER_LIGHT).setValue(HorizontalDirectionalBlock.FACING,flat.facing().getOpposite()),F);
            var lamp=b.offset(HouseReadHall.HOARD_LIGHT);var s=l.getBlockState(lamp);if(s.is(HouseReadRegistry.FITTING.get()))BuildBlocks.set(l,lamp,s.setValue(HouseReadPropBlock.TURNED,false),F);
            HouseReadHall.heard(p,"hall_woman_light",foot);}
        if(beat==1&&since>=W_CHAIN){beat++;LiteraryVignettes.heard(p,HouseReadRegistry.DOOR_CHAIN.get(),door.above(),.8f,1f);HouseReadHall.heard(p,"hall_chain",door);}
        if(beat==2&&since>=W_OPEN){beat++;
            // The door opens on her; what was on its face in the hall is not there while it stands open.
            BuildBlocks.set(l,foot,Blocks.AIR.defaultBlockState(),F);BuildBlocks.set(l,foot.above(),Blocks.AIR.defaultBlockState(),F);
            var s=l.getBlockState(door);if(s.getBlock() instanceof net.minecraft.world.level.block.DoorBlock d)d.setOpen(null,l,s,door,true);
            visit.putInt("WomanSkin",womanSkin(HouseReadKitchen.tone(LabyrinthData.get(p.server),p.getUUID())));HouseReadHall.heard(p,"hall_woman_open",door);}
        if(beat==3&&since>=W_LINE){beat++;HouseReadSites.called(p,LINE);HouseReadHall.heard(p,"hall_woman_line",door);}
        if(beat==4&&since>=W_SEES){beat++;HouseReadHall.heard(p,"hall_woman_sees",door);}
        if(beat==5&&since>=W_NOT){beat++;HouseReadSites.called(p,NOT_DANNY);HouseReadHall.heard(p,"hall_woman_not",door);}
        if(beat==6&&since>=W_LEAN){beat++;HouseReadHall.heard(p,"hall_woman_lean",door);}
        // The slam waits for a reader standing in her doorway to be out of it.
        if(beat==7&&since>=W_SLAM&&!doorway(p,door)){beat++;visit.putBoolean("WomanSlammed",true);
            if(visit.hasUUID("Woman")&&l.getEntity(visit.getUUID("Woman")) instanceof LiteraryActor a)a.discard();visit.remove("Woman");
            var s=l.getBlockState(door);if(s.getBlock() instanceof net.minecraft.world.level.block.DoorBlock)l.setBlock(door,s.setValue(net.minecraft.world.level.block.DoorBlock.OPEN,false),Block.UPDATE_ALL);
            LiteraryVignettes.heard(p,HouseReadRegistry.SLAM.get(),door.above(),1f,1f);HouseReadHall.heard(p,"hall_slam",door);
            // Its peephole black at once; her light still on inside, under the door.
            BuildBlocks.set(l,foot.above(),HouseReadRooms.part(HouseReadPropBlock.Part.PEEPHOLE).setValue(HorizontalDirectionalBlock.FACING,flat.facing().getOpposite()).setValue(HouseReadPropBlock.TURNED,true),F);
            BuildBlocks.set(l,foot,HouseReadRooms.part(HouseReadPropBlock.Part.UNDER_LIGHT).setValue(HorizontalDirectionalBlock.FACING,flat.facing().getOpposite()),F);}
        visit.putInt("WomanBeat",beat);
        if(beat<3||beat>7)return;
        // From the door opening to the slam she stands in her doorway, found by her UUID, and stood there again if she is missing.
        var a=standing(p,b,visit);if(a==null)return;
        int gesture=switch(beat){case 3->HouseReadHall.HOPEFUL;case 4->HouseReadHall.SPEAKING;case 5->HouseReadHall.SCOWL;case 6->HouseReadHall.SCOWL_SPEAKING;default->HouseReadHall.LEAN;};if(a.gesture()!=gesture)a.gesture(gesture);
        var home=Vec3.atBottomCenterOf(b.offset(HouseReadHall.HOARD_DOORWAY));var at=home;
        if(beat==7){double t=Math.min(1,(since-W_LEAN)/(double)LEAN_TICKS);var to=lean(p,b);at=home.add(to.subtract(home).scale(t));}
        var eyes=p.getEyePosition();float yaw=(float)(Math.toDegrees(Math.atan2(eyes.z-at.z,eyes.x-at.x))-90);
        a.moveTo(at.x,at.y,at.z,yaw,0);a.setYHeadRot(yaw);a.yBodyRot=yaw;
    }
    /** A knock on the old woman's door: the first starts her answer; while she answers, nothing. */
    private static void womanKnocked(ServerPlayer p,BlockPos b,CompoundTag visit,int age){
        if(!visit.contains("WomanKnockedAt")){visit.putInt("WomanKnockedAt",age);return;}
        if(!visit.getBoolean("WomanSlammed"))return;
        // Every knock after the slam finds her crying, sat against the door: her shape in the light under it, the door shifting in its
        // frame. The first is how the reader finds out; a knock after that is the one the House remembers.
        var flat=HouseReadHall.Flat.WOMAN;var door=b.offset(flat.door);var foot=b.offset(flat.foot());
        DoorSounds.cue(p,CRYING);
        BuildBlocks.set(p.serverLevel(),foot,HouseReadRooms.part(HouseReadPropBlock.Part.UNDER_SHADOW).setValue(HorizontalDirectionalBlock.FACING,flat.facing().getOpposite()),F);
        io.github.knaitoe.theoldesthouse.network.HousePackets.send(p,new io.github.knaitoe.theoldesthouse.network.HouseDoorShiftPayload(door.immutable()));
        LiteraryVignettes.heard(p,net.minecraft.sounds.SoundEvents.WOODEN_DOOR_CLOSE,door,.4f,1.6f);HouseReadHall.heard(p,"hall_crying",door);
        if(visit.getBoolean("CryingShown"))visit.putBoolean("KnockedCrying",true);else visit.putBoolean("CryingShown",true);
    }
    /** Where her feet go as she leans out: her face {@link #LEAN_SHORT} short of the reader's eyes, coming from her doorway, and no further than {@link #LEAN_MOST} from her door. */
    static Vec3 lean(ServerPlayer p,BlockPos b){
        var door=Vec3.atBottomCenterOf(b.offset(HouseReadHall.Flat.WOMAN.door));var from=Vec3.atBottomCenterOf(b.offset(HouseReadHall.HOARD_DOORWAY));var eyes=p.getEyePosition();
        var way=new Vec3(eyes.x-from.x,0,eyes.z-from.z);double far=way.length();if(far<1e-3)return from;way=way.scale(1/far);
        var to=from.add(way.scale(Math.max(0,far-LEAN_SHORT)));
        var off=new Vec3(to.x-door.x,0,to.z-door.z);double out=off.length();
        return out>LEAN_MOST?door.add(off.scale(LEAN_MOST/out)):to;
    }
    /** Whether any of the reader's body is in the door's two cells, where a shutting leaf would close on them. */
    private static boolean doorway(ServerPlayer p,BlockPos door){return p.getBoundingBox().intersects(new net.minecraft.world.phys.AABB(door).expandTowards(0,1,0));}
    /**
     * 0.4.783: the reader has stepped through the silent door. Whatever stood open behind them is shut, quietly: the old woman gone in
     * and her door shut, the television's door shut, each face put back as its slam would have left it.
     */
    static void settle(ServerPlayer p,BlockPos b,CompoundTag visit){
        var l=p.serverLevel();
        if(visit.contains("WomanKnockedAt")&&!visit.getBoolean("WomanSlammed")){var flat=HouseReadHall.Flat.WOMAN;var door=b.offset(flat.door);var foot=b.offset(flat.foot());
            if(visit.hasUUID("Woman")&&l.getEntity(visit.getUUID("Woman")) instanceof LiteraryActor a)a.discard();visit.remove("Woman");
            for(var a:l.getEntitiesOfClass(LiteraryActor.class,HouseReadHall.bounds(b).inflate(8),a->a.role()==LiteraryActor.SILHOUETTE&&HouseReadHall.woman(a.phase())&&a.owner().filter(p.getUUID()::equals).isPresent()))a.discard();
            shut(l,door);visit.putBoolean("WomanSlammed",true);visit.putInt("WomanBeat",8);
            if(!l.getBlockState(foot.above()).is(HouseReadRegistry.FITTING.get()))BuildBlocks.set(l,foot.above(),HouseReadRooms.part(HouseReadPropBlock.Part.PEEPHOLE).setValue(HorizontalDirectionalBlock.FACING,flat.facing().getOpposite()).setValue(HouseReadPropBlock.TURNED,true),F);
            if(!l.getBlockState(foot).is(HouseReadRegistry.FITTING.get()))BuildBlocks.set(l,foot,HouseReadRooms.part(HouseReadPropBlock.Part.UNDER_LIGHT).setValue(HorizontalDirectionalBlock.FACING,flat.facing().getOpposite()),F);}
        if(visit.contains("TvOpenAt")&&!visit.getBoolean("TvSlammed")){var flat=HouseReadHall.Flat.TELEVISION;var foot=b.offset(flat.foot());
            shut(l,b.offset(flat.door));visit.putBoolean("TvSlammed",true);
            BuildBlocks.set(l,foot.above(),HouseReadRooms.part(HouseReadPropBlock.Part.PEEPHOLE).setValue(HorizontalDirectionalBlock.FACING,flat.facing().getOpposite()).setValue(HouseReadPropBlock.TURNED,true),F);
            BuildBlocks.set(l,foot,HouseReadRooms.part(HouseReadPropBlock.Part.UNDER_BLUE).setValue(HorizontalDirectionalBlock.FACING,flat.facing().getOpposite()),F);}
    }
    private static void shut(net.minecraft.server.level.ServerLevel l,BlockPos door){var s=l.getBlockState(door);if(s.getBlock() instanceof net.minecraft.world.level.block.DoorBlock&&s.getValue(net.minecraft.world.level.block.DoorBlock.OPEN))l.setBlock(door,s.setValue(net.minecraft.world.level.block.DoorBlock.OPEN,false),Block.UPDATE_ALL);}
    private static @Nullable LiteraryActor standing(ServerPlayer p,BlockPos b,CompoundTag visit){
        var l=p.serverLevel();
        if(visit.hasUUID("Woman")&&l.getEntity(visit.getUUID("Woman")) instanceof LiteraryActor a&&a.isAlive())return a;
        var spot=Vec3.atBottomCenterOf(b.offset(HouseReadHall.HOARD_DOORWAY));
        if(!l.areEntitiesLoaded(net.minecraft.world.level.ChunkPos.asLong(BlockPos.containing(spot))))return null;
        // One already standing there (found before the UUID was kept, or after a reload) is her.
        for(var a:l.getEntitiesOfClass(LiteraryActor.class,new net.minecraft.world.phys.AABB(spot,spot).inflate(4),x->x.role()==LiteraryActor.SILHOUETTE&&HouseReadHall.woman(x.phase())&&x.owner().filter(p.getUUID()::equals).isPresent())){visit.putUUID("Woman",a.getUUID());return a;}
        var a=LiteraryRegistry.ACTOR.get().create(l);if(a==null)return null;
        a.appearance(LiteraryActor.SILHOUETTE,visit.contains("WomanSkin")?visit.getInt("WomanSkin"):HouseReadHall.WOMAN_FAIR);a.bind(LabyrinthPlace.READ_FURTHER_DOWN,p.getUUID());
        a.setNoGravity(true);a.noPhysics=true;a.setNoAi(true);a.setCustomNameVisible(false);a.moveTo(spot.x,spot.y,spot.z,90,0);a.setYHeadRot(90);a.yBodyRot=90;a.gesture(HouseReadHall.HOPEFUL);
        if(!l.addFreshEntity(a))return null;visit.putUUID("Woman",a.getUUID());return a;
    }

    // ------------------------------------------------------------------------------------------------ the kid, and the dad
    /** The ticks between knocks that still make one round, and after a round's last knock before it ends. */
    public static final int ROUND=20;
    /** After a round ends, how long before the kid's first knock back. */
    static final int FIRST=12;
    /** The dad's beat, in ticks from the end of the third answer: his steps, his line, the hit, the ball out, the ball stopped. */
    static final int STEPS=20,CUT=60,HIT=80,BALL_OUT=120,BALL_STOPPED=126;
    private static final int MOST=7,KEPT=32;

    /** The kid's gaps for the reader's: the same, at most seven of them, except that a shave and a haircut gets two bits back. */
    public static int[] answer(int[] gaps){return haircut(gaps)?new int[]{Math.min(gaps[0],gaps[3])}:Arrays.copyOf(gaps,Math.min(MOST,gaps.length));}
    /** Five knocks whose middle two gaps are each at most three quarters of the shorter of the outer two. */
    public static boolean haircut(int[] gaps){
        if(gaps.length!=4)return false;int quarter=Math.min(gaps[0],gaps[3]);return gaps[1]*4<=quarter*3&&gaps[2]*4<=quarter*3;
    }
    /** While a round is open, while the kid answers, and from the dad on, the ball is still. */
    private static boolean kidBusy(CompoundTag visit){
        return visit.getIntArray("KidKnocks").length>0||visit.getIntArray("KidReplies").length>0||visit.contains("DadAt")||visit.getBoolean("KidDone");
    }
    private static void kidKnocked(ServerPlayer p,CompoundTag visit,int age){
        // Until the dad comes, the kid answers every knock; a knock while they are answering is not part of a round.
        if(visit.getBoolean("KidDone")||visit.contains("DadAt")||visit.getInt("KidRounds")>=3||visit.getIntArray("KidReplies").length>0)return;
        var knocks=visit.getIntArray("KidKnocks");if(knocks.length==0)stop(p,DoorSounds.Carry.BALL);
        if(knocks.length<KEPT){knocks=Arrays.copyOf(knocks,knocks.length+1);knocks[knocks.length-1]=age;}
        visit.putIntArray("KidKnocks",knocks);
    }
    private static void kid(ServerPlayer p,BlockPos b,CompoundTag visit,int age){
        var flat=HouseReadHall.Flat.KID;var door=b.offset(flat.door);var foot=b.offset(flat.foot());
        // A round ends a moment after its last knock; the kid's knocks come back a moment after that, as many and spaced the same.
        var knocks=visit.getIntArray("KidKnocks");
        if(knocks.length>0&&age>=knocks[knocks.length-1]+ROUND){
            var gaps=new int[knocks.length-1];for(int i=1;i<knocks.length;i++)gaps[i-1]=knocks[i]-knocks[i-1];
            var answer=answer(gaps);var replies=new int[answer.length+1];replies[0]=knocks[knocks.length-1]+ROUND+FIRST;for(int i=0;i<answer.length;i++)replies[i+1]=replies[i]+answer[i];
            visit.remove("KidKnocks");visit.putIntArray("KidReplies",replies);visit.putInt("KidRounds",visit.getInt("KidRounds")+1);
        }
        var replies=visit.getIntArray("KidReplies");
        if(replies.length>0&&age>=replies[0]){
            LiteraryVignettes.heard(p,HouseReadRegistry.SMALL_KNOCK.get(),foot,.9f,1f);HouseReadHall.heard(p,"hall_kid_knock",door);
            replies=Arrays.copyOfRange(replies,1,replies.length);
            if(replies.length>0)visit.putIntArray("KidReplies",replies);
            else{visit.remove("KidReplies");if(visit.getInt("KidRounds")>=3)visit.putInt("DadAt",age);}
        }
        // On the third round, the dad.
        if(!visit.contains("DadAt"))return;
        int since=age-visit.getInt("DadAt"),beat=visit.getInt("DadBeat");var l=p.serverLevel();
        if(beat==0&&since>=STEPS){visit.putInt("DadBeat",++beat);LiteraryVignettes.heard(p,HouseReadRegistry.HEAVY_STEPS.get(),b.offset(flat.door.relative(flat.facing())),1f,1f);HouseReadHall.heard(p,"hall_dad",door);}
        if(beat==1&&since>=CUT){visit.putInt("DadBeat",++beat);HouseReadSites.called(p,"Cut that out.");}
        if(beat==2&&since>=HIT){visit.putInt("DadBeat",++beat);visit.putBoolean("KidDone",true);
            LiteraryVignettes.heard(p,HouseReadRegistry.HIT.get(),door,1f,1f);HouseReadHall.heard(p,"hall_hit",door);
            turn(l,foot.above());}
        // A moment later the kid's ball rolls out from under the door and stops in the hall.
        var in=flat.foot().relative(flat.facing().getOpposite());var center=new BlockPos(0,0,flat.door.getZ());
        if(beat==3&&since>=BALL_OUT){visit.putInt("DadBeat",++beat);LiteraryVignettes.heard(p,HouseReadRegistry.BALL_ROLL.get(),foot,.8f,1f);ball(l,b.offset(in),flat);HouseReadHall.heard(p,"hall_ball",b.offset(in));}
        if(beat==4&&since>=BALL_STOPPED){visit.putInt("DadBeat",++beat);if(!in.equals(center)){BuildBlocks.set(l,b.offset(in),Blocks.AIR.defaultBlockState(),F);ball(l,b.offset(center),flat);}}
    }
    private static void ball(net.minecraft.server.level.ServerLevel l,BlockPos at,HouseReadHall.Flat flat){put(l,at,HouseReadPropBlock.Part.RUBBER_BALL,flat);}
}
