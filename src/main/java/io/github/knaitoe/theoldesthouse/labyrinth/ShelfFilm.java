package io.github.knaitoe.theoldesthouse.labyrinth;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Consumer;
import javax.annotation.Nullable;
import net.minecraft.core.Holder;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;

/**
 * 0.4.831 (owner, December 24: "a handful of Minecraft flavored spoofs of popular horror flicks"): the six films in the shop whose cases
 * still have a tape in them, as they are written down: how long each shot is, what is said in it and what is heard. The server plays the
 * sounds by it, and every reader's own client shoots the pictures ({@code client/film}). Of a real film there is no more here than a nod.
 */
public enum ShelfFilm {
    /** A family alone in a big hotel over the winter, and one of them has stopped crafting. */
    MINING("mining",s->s
        .shot("title",104).tune(4,13,On.DRUM,.9F,"f4 e4 f4 d4 e4 c4 d4 d4")
        .shot("hall",112).say(6,34,"[rattle]").say(42,70,"[carpet]").say(78,108,"[rattle]").hear(4,SoundEvents.MINECART_RIDING,.5F,1.1F).hear(76,SoundEvents.MINECART_RIDING,.5F,1.1F)
        .shot("twins",172).say(14,64,"Come and trade with us.").say(70,100,"Forever.").say(106,136,"And ever.").say(140,170,"And ever.")
            .note(0,On.BASS,.9F,"f#3").note(68,On.BASS,.9F,"g3").note(104,On.BASS,.9F,"g#3").note(138,On.BASS,.9F,"a3").hear(12,SoundEvents.VILLAGER_AMBIENT,.6F,1.6F).hear(16,SoundEvents.VILLAGER_AMBIENT,.6F,1.62F)
        .shot("kid",74).say(10,68,"But I haven't any emeralds.").hear(8,SoundEvents.VILLAGER_NO,.7F,1.6F)
        .shot("page",112).each(4,108,7,SoundEvents.VILLAGER_WORK_CARTOGRAPHER,.35F,1.5F)
        .shot("door",112).hear(20,SoundEvents.ZOMBIE_ATTACK_WOODEN_DOOR,.6F,.9F).hear(48,SoundEvents.ZOMBIE_ATTACK_WOODEN_DOOR,.6F,.9F).hear(50,SoundEvents.VILLAGER_HURT,.6F,1.1F).hear(76,SoundEvents.ZOMBIE_ATTACK_WOODEN_DOOR,.7F,.85F).hear(100,SoundEvents.ZOMBIE_BREAK_WOODEN_DOOR,.6F,1)
        .shot("face",152).say(12,62,"Heeeere's Creepy!").say(70,126,"How are you even holding that?").note(6,On.SNARE,.7F,"f#4").hear(68,SoundEvents.VILLAGER_AMBIENT,.6F,1.1F).hear(122,SoundEvents.CREEPER_PRIMED,.9F,1)
        .shot("boom",34).hear(0,SoundEvents.GENERIC_EXPLODE,.8F,.9F)
        .shot("photo",150).tune(6,9,On.HARP,.5F,"a4 c5 e5 - e5 d5 c5 - b4 d5 f5 - e5 - c5 -")
        .shot("end",46)),
    /** Whoever does not sleep for three nights is visited. */
    OAK_STREET("nightmare",s->s
        .shot("title",104).tune(4,7,On.CHIME,.5F,"e5 c5 e5 c5 d5 b4 g4 - e5 c5 e5 c5 d5 g#4")
        .shot("night1",82).say(10,76,"Night one. She was not sleepy.").each(8,80,20,SoundEvents.WOODEN_BUTTON_CLICK_ON,.25F,1.8F)
        .shot("night2",82).say(8,76,"Night two. She was still not sleepy.").each(8,80,20,SoundEvents.WOODEN_BUTTON_CLICK_ON,.25F,1.6F)
        .shot("night3",92).say(8,86,"Night three. She had stopped blinking.").each(8,90,20,SoundEvents.WOODEN_BUTTON_CLICK_ON,.3F,1.2F)
        .shot("claws",104).say(16,92,"[Something scrapes along the wall.]").hear(14,SoundEvents.GRINDSTONE_USE,.35F,1.7F).hear(56,SoundEvents.GRINDSTONE_USE,.35F,1.4F)
        .shot("window",124).say(30,66,"...Hello?").hear(28,SoundEvents.VILLAGER_AMBIENT,.6F,1.3F).hear(70,SoundEvents.PHANTOM_AMBIENT,.7F,1).hear(104,SoundEvents.PHANTOM_SWOOP,.9F,1).hear(107,SoundEvents.GLASS_HIT,1,.7F)
        .shot("run",50).each(2,48,5,SoundEvents.WOOD_STEP,.6F,1.1F)
        .shot("bed",130).say(26,104,"You may not rest now; there are monsters nearby").hear(8,SoundEvents.WOOL_PLACE,.6F,1).note(26,On.BIT,.35F,"f#3").hear(112,SoundEvents.PHANTOM_AMBIENT,.9F,.8F)
        .shot("pounce",30).hear(2,SoundEvents.PHANTOM_SWOOP,1,1.1F).hear(16,SoundEvents.PHANTOM_BITE,1,.8F)
        .shot("morning",132).say(14,64,"Night four.").say(70,128,"She slept like a log.").tune(8,8,On.CHIME,.45F,"c5 e5 g4 e5 c5 - g4 -")
        .shot("end",46)),
    /** Something lives in the drains, and it is very friendly. */
    HIM("him",s->s
        .shot("title",104).rain().tune(6,8,On.BELL,.45F,"a4 - c5 b4 - g#4 a4 - e4 - f4 e4")
        .shot("gutter",112).rain().say(12,60,"Wait! Come back!").hear(10,SoundEvents.VILLAGER_AMBIENT,.6F,1.6F).each(4,108,6,SoundEvents.GENERIC_SPLASH,.12F,1.5F)
        .shot("drain",60).rain().hear(34,SoundEvents.GENERIC_SPLASH,.4F,1.1F).say(38,58,"Oh.")
        .shot("eyes",196).rain().say(28,88,"Would you like your boat back?").say(96,134,"And a balloon?").say(142,194,"We all mine down here.").hear(8,SoundEvents.AMBIENT_CAVE,.8F,1)
        .shot("think",64).rain().say(14,58,"[He thinks about it.]").hear(12,SoundEvents.VILLAGER_AMBIENT,.6F,1.5F)
        .shot("block",80).rain().hear(22,SoundEvents.STONE_PLACE,1,.8F).say(32,74,"No, thanks.").hear(30,SoundEvents.VILLAGER_NO,.6F,1.6F)
        .shot("after",122).rain().say(18,44,"[...]").say(54,100,"[from below] That's fair.").hear(108,SoundEvents.CHICKEN_EGG,.7F,1.6F)
        .shot("end",46)),
    /** Nobody knows what the chickens want. */
    CHICKENS("chickens",s->s
        .shot("title",96).each(2,92,6,SoundEvents.PARROT_FLY,.6F,.8F).each(10,90,26,SoundEvents.CHICKEN_HURT,.4F,.8F)
        .shot("bench1",62).tune(6,8,On.FLUTE,.3F,"g4 a4 b4 g4 e4 -").hear(52,SoundEvents.CHICKEN_AMBIENT,.5F,1)
        .shot("fence1",36).hear(16,SoundEvents.CHICKEN_AMBIENT,.6F,1)
        .shot("bench2",48).tune(4,8,On.FLUTE,.3F,"g4 a4 b4 g4 e4")
        .shot("fence2",36).hear(8,SoundEvents.CHICKEN_AMBIENT,.6F,1.1F).hear(22,SoundEvents.CHICKEN_AMBIENT,.6F,.9F)
        .shot("bench3",48).tune(4,8,On.FLUTE,.3F,"g4 a4 b4 g4")
        .shot("fence3",44).each(4,40,7,SoundEvents.CHICKEN_AMBIENT,.6F,1)
        .shot("turn",70).say(26,62,"[Bwok.]").hear(26,SoundEvents.CHICKEN_AMBIENT,.9F,.7F)
        .shot("run",130).say(10,60,"They can't even fly!").say(68,124,"They don't need to!").each(0,126,5,SoundEvents.CHICKEN_HURT,.45F,1).each(6,120,17,SoundEvents.VILLAGER_HURT,.4F,1.1F)
        .shot("booth",172).say(12,86,"Hello? Yes. Chickens. ...About four hundred.").say(94,164,"No, I will not hold.").each(8,164,19,SoundEvents.GLASS_HIT,.5F,.9F).each(20,160,34,SoundEvents.EGG_THROW,.5F,.8F)
        .shot("dawn",134).say(24,84,"[Nobody breathes.]").each(10,126,14,SoundEvents.GRASS_STEP,.2F,1)
        .shot("rider",66).hear(20,SoundEvents.CHICKEN_AMBIENT,.8F,.8F).say(20,60,"[Bwok.]")
        .shot("end",46)),
    /** A silent film, and very old. */
    NOSFERENDER("nosferender",s->s
        .shot("title",104).tune(2,4,On.ORGAN,.5F,"a4 g4 a4 - - - g4 f4 e4 d4 c#4 - d4 - - -")
        .shot("castle",84).tune(4,9,On.ORGAN,.35F,"d4 f4 a4 g#4 a4 f4 d4 -")
        .shot("card1",78).shot("card2",70).note(4,On.BASS,.8F,"c4")
        .shot("door",110).hear(8,SoundEvents.WOODEN_DOOR_OPEN,.6F,.6F).tune(24,8,On.ORGAN,.35F,"d4 - e4 f4 - e4 c#4 -").hear(60,SoundEvents.ENDERMAN_AMBIENT,.6F,.7F)
        .shot("card3",84)
        .shot("stair",124).tune(4,8,On.ORGAN,.4F,"d4 d#4 e4 f4 f#4 g4 g#4 a4 a#4 b4 c5 c#5 d5")
        .shot("room",108).hear(16,SoundEvents.WOODEN_DOOR_OPEN,.6F,.5F).hear(70,SoundEvents.ENDERMAN_STARE,.8F,1)
        .shot("near",64).hear(16,SoundEvents.ENDERMAN_TELEPORT,.7F,1).hear(32,SoundEvents.ENDERMAN_TELEPORT,.7F,1.1F).hear(46,SoundEvents.ENDERMAN_SCREAM,.9F,1)
        .shot("card4",64)
        .shot("drip",126).hear(20,SoundEvents.POINTED_DRIPSTONE_DRIP_WATER,1,1).hear(24,SoundEvents.ENDERMAN_HURT,.7F,1).hear(32,SoundEvents.ENDERMAN_TELEPORT,.7F,1).hear(58,SoundEvents.POINTED_DRIPSTONE_DRIP_WATER,1,1.1F).hear(62,SoundEvents.ENDERMAN_HURT,.7F,1.1F).hear(70,SoundEvents.ENDERMAN_TELEPORT,.7F,1.1F).hear(92,SoundEvents.ENDERMAN_DEATH,.7F,1).hear(104,SoundEvents.GRASS_PLACE,.8F,.8F)
        .shot("card5",92).tune(6,8,On.ORGAN,.4F,"d4 f#4 a4 d5 - a4 f#4 d4")
        .shot("end",60)),
    /** They hear everything. They would like to hear nothing. */
    QUIET("quiet",s->s
        .shot("title",88)
        .shot("walk",142).say(20,60,"[softly] Hrm.").say(76,118,"[softly] Hrm.").each(6,138,11,SoundEvents.WOOL_STEP,.25F,1).hear(18,SoundEvents.VILLAGER_AMBIENT,.12F,1).hear(74,SoundEvents.VILLAGER_AMBIENT,.12F,1.5F)
        .shot("foot",96).say(14,90,"[The chicken is thinking about it.]").hear(60,SoundEvents.SCULK_CLICKING,.25F,1)
        .shot("bwok",44).say(6,42,"BWOK.").hear(6,SoundEvents.CHICKEN_AMBIENT,1.2F,.9F).hear(12,SoundEvents.SCULK_CLICKING,1,1)
        .shot("shriek",54).hear(4,SoundEvents.SCULK_SHRIEKER_SHRIEK,.8F,1)
        .shot("rise",116).hear(0,SoundEvents.WARDEN_EMERGE,.8F,1).each(10,110,24,SoundEvents.WARDEN_HEARTBEAT,.8F,1)
        .shot("sniff",164).say(20,72,"[Nobody breathes.]").say(88,126,"[Nobody.]").hear(30,SoundEvents.WARDEN_SNIFF,.8F,1).hear(104,SoundEvents.WARDEN_SNIFF,1,.9F).each(4,160,20,SoundEvents.WARDEN_HEARTBEAT,.8F,1.1F)
        .shot("nose",70).say(38,68,"[Hrmm.]").each(2,36,14,SoundEvents.WARDEN_HEARTBEAT,.9F,1.2F).hear(38,SoundEvents.VILLAGER_AMBIENT,.8F,1)
        .shot("boom",44).hear(2,SoundEvents.WARDEN_SONIC_BOOM,1,1)
        .shot("after",126).say(76,116,"[Bwok.]").hear(74,SoundEvents.CHICKEN_AMBIENT,.35F,1).each(20,120,8,SoundEvents.CHICKEN_STEP,.3F,1)
        .shot("end",46));

    /** A shot: what it is called, and where in the film it stands. */
    public record Shot(String name,int start,int ticks){}
    /** A line and the ticks of the film it is up. */
    public record Said(int from,int to,String line){}
    /** A sound at a tick of the film, from the set. */
    public record Cue(int at,SoundEvent sound,float volume,float pitch){}

    /** The key of its cover and its title ({@link VideoCases}). */
    public final String key;public final List<Shot> shots;public final List<Said> said;public final List<Cue> cues;private final int length;
    ShelfFilm(String key,Consumer<Script> written){
        this.key=key;var s=new Script();s.shot("ident",58).hear(15,SoundEvents.VILLAGER_AMBIENT,key.equals("quiet")?.1F:.8F,.9F);if(key.equals("quiet"))s.say(16,54,"[hrmm]");written.accept(s);
        shots=List.copyOf(s.shots);said=List.copyOf(s.said);cues=List.copyOf(s.cues);length=s.end;
    }
    public int length(){return length;}
    public Shot at(int tick){for(var s:shots)if(tick<s.start+s.ticks)return s;return shots.getLast();}
    public Shot shot(String name){for(var s:shots)if(s.name.equals(name))return s;throw new IllegalArgumentException(name);}
    @Nullable public String said(int tick){for(var s:said)if(tick>=s.from&&tick<s.to)return s.line;return null;}
    @Nullable public static ShelfFilm of(String key){for(var f:values())if(f.key.equals(key))return f;return null;}

    /** What the note blocks stand on. */
    private static final class On {
        static final Holder<SoundEvent> HARP=SoundEvents.NOTE_BLOCK_HARP,BASS=SoundEvents.NOTE_BLOCK_BASS,DRUM=SoundEvents.NOTE_BLOCK_DIDGERIDOO,BELL=SoundEvents.NOTE_BLOCK_BELL,CHIME=SoundEvents.NOTE_BLOCK_CHIME,
            FLUTE=SoundEvents.NOTE_BLOCK_FLUTE,ORGAN=SoundEvents.NOTE_BLOCK_BIT,BIT=SoundEvents.NOTE_BLOCK_BIT,SNARE=SoundEvents.NOTE_BLOCK_SNARE;
    }

    /** A film as it is written: shot after shot, each with what is said and heard in it, counted from its own beginning. */
    static final class Script {
        private final List<Shot> shots=new ArrayList<>();private final List<Said> said=new ArrayList<>();private final List<Cue> cues=new ArrayList<>();private int end;
        private int start(){return shots.getLast().start;}
        Script shot(String name,int ticks){shots.add(new Shot(name,end,ticks));end+=ticks;return this;}
        Script say(int from,int to,String line){said.add(new Said(start()+from,start()+to,line));return this;}
        Script hear(int at,SoundEvent s,float volume,float pitch){cues.add(new Cue(start()+at,s,volume,pitch));return this;}
        Script hear(int at,Holder<SoundEvent> s,float volume,float pitch){return hear(at,s.value(),volume,pitch);}
        /** The same again and again, never quite the same. */
        Script each(int from,int to,int step,SoundEvent s,float volume,float pitch){for(int t=from,n=0;t<to;t+=step,n++)hear(t,s,volume,pitch*(1+((n*7)%5-2)*.04F));return this;}
        Script rain(){int n=shots.getLast().ticks;for(int t=0;t<n;t+=14)hear(t,SoundEvents.WEATHER_RAIN,.16F,1);return this;}
        Script note(int at,Holder<SoundEvent> on,float volume,String note){return hear(at,on.value(),volume,pitch(note));}
        /** Notes of the same length one after the other; {@code -} is a rest. */
        Script tune(int at,int step,Holder<SoundEvent> on,float volume,String notes){for(var n:notes.split(" ")){if(!n.equals("-"))note(at,on,volume,n);at+=step;}return this;}
    }
    /** A note block's own range: from f sharp under the middle c to the second one over it. */
    static float pitch(String note){
        int name="c.d.ef.g.a.b".indexOf(note.charAt(0)),half=note.length()>2?1:0,octave=note.charAt(note.length()-1)-'0';int n=(octave-4)*12+name+half-6;
        if(name<0||n<-12||n>12)throw new IllegalArgumentException(note);return (float)Math.pow(2,n/12.0);
    }
}
