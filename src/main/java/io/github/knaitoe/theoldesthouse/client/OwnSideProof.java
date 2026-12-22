package io.github.knaitoe.theoldesthouse.client;

import com.mojang.blaze3d.platform.NativeImage;
import com.mojang.blaze3d.vertex.ByteBufferBuilder;
import io.github.knaitoe.theoldesthouse.TheOldestHouse;
import io.github.knaitoe.theoldesthouse.labyrinth.BorrascaArcade;
import io.github.knaitoe.theoldesthouse.labyrinth.BorrascaCards;
import io.github.knaitoe.theoldesthouse.labyrinth.LowryRegistry;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.function.Consumer;
import net.minecraft.client.Minecraft;
import net.minecraft.client.Screenshot;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.resources.sounds.SimpleSoundInstance;
import net.minecraft.client.resources.sounds.SoundInstance;
import net.minecraft.client.sounds.SoundEventListener;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.RandomSource;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.RenderFrameEvent;

/**
 * 0.4.826: three things of a reader's own side of the game that only a running game shows.
 * <ul>
 * <li>A record played at home under the golden helmet is still the jukebox's own: the game knows it is playing, and can stop it.</li>
 * <li>A loop that the game has dropped with every other sound, as it does when the sound device changes, comes back; so does one whose
 * slider has been at nothing for a moment.</li>
 * <li>A picture of many small squares goes to the screen as one drawing, and looks just as it did square by square.</li>
 * </ul>
 */
@EventBusSubscriber(modid=TheOldestHouse.MOD_ID,value=Dist.CLIENT)
public final class OwnSideProof extends Screen {
    /** How many drawings one picture may take: all its squares are one, and its words, where it has any, a few more. */
    private static final int MOST=24;
    private record Picture(String name,Consumer<GuiGraphics> draw){}
    /** Counts what goes to the graphics card. */
    private static final class Counting extends MultiBufferSource.BufferSource {
        int drawings;
        Counting(ByteBufferBuilder memory){super(memory,new java.util.LinkedHashMap<>());}
        @Override public void endBatch(net.minecraft.client.renderer.RenderType type){if(startedBuilders.containsKey(type))drawings++;super.endBatch(type);}
    }
    private final List<Picture> pictures=new ArrayList<>();private final List<String> wrong=new ArrayList<>(),seen=new ArrayList<>();
    private int ticks,frame,drawings;private int[] together;private boolean heard;
    private double master,music,ambient;private SoundInstance record;private LowryRideClient.Loop wind;private float range=-1;
    private final SoundEventListener listener=(sound,events,far)->{if(sound.getLocation().equals(SoundEvents.STONE_STEP.getLocation()))range=far;};
    public OwnSideProof(){super(Component.literal("Own side"));}

    // ------------------------------------------------------------------ what is heard
    private static void loud(SoundSource source,double volume){Minecraft.getInstance().options.getSoundSourceOptionInstance(source).set(volume);}
    /** How many of the game's channels for long sounds are in use, or for the rest, from its own debug line ("Sounds: 1/247 + 0/8"). */
    private static int playing(boolean streamed){var m=java.util.regex.Pattern.compile(": (\\d+)/\\d+ \\+ (\\d+)/").matcher(Minecraft.getInstance().getSoundManager().getDebugString());return m.find()?Integer.parseInt(m.group(streamed?2:1)):-1;}
    @Override public void tick(){
        var mc=Minecraft.getInstance();var sounds=mc.getSoundManager();if(heard)return;ticks++;
        if(ticks==1){
            // Loud enough to be played at all, whatever the options say, and without the title's own music among the long sounds.
            master=mc.options.getSoundSourceVolume(SoundSource.MASTER);music=mc.options.getSoundSourceVolume(SoundSource.MUSIC);ambient=mc.options.getSoundSourceVolume(SoundSource.AMBIENT);
            loud(SoundSource.MASTER,1);loud(SoundSource.MUSIC,0);loud(SoundSource.AMBIENT,1);
        }
        if(ticks==15){
            if(playing(true)!=0)wrong.add("something else is playing before the record: "+sounds.getDebugString());
            LakeHouseAtmosphere.worn=true;sounds.addListener(listener);
            record=new SimpleSoundInstance(ResourceLocation.fromNamespaceAndPath(TheOldestHouse.MOD_ID,"staircase.descent"),SoundSource.RECORDS,1,1,RandomSource.create(),false,0,SoundInstance.Attenuation.NONE,0,0,0,true);sounds.play(record);
            sounds.play(new SimpleSoundInstance(SoundEvents.STONE_STEP.getLocation(),SoundSource.BLOCKS,4,1,RandomSource.create(),false,0,SoundInstance.Attenuation.LINEAR,0,0,0,false));
        }
        if(ticks==25){
            if(playing(true)!=1)wrong.add("the record did not start under the helmet: "+sounds.getDebugString());
            if(!sounds.isActive(record))wrong.add("under the helmet the game does not know the music it is playing, and would start it again every tick");
            if(range<=0||range>40)wrong.add("a loud step that carries 64 blocks carries "+range+" under the helmet: it does not muffle");
            sounds.stop(record);
        }
        if(ticks==45){
            if(playing(true)!=0)wrong.add("a record taken out of its jukebox under the helmet plays on");
            LakeHouseAtmosphere.worn=false;sounds.removeListener(listener);sounds.stop();
        }
        // The wind at Lowry, asked for every tick as the coach asks for it.
        if(ticks>45)wind=LowryRideClient.loop(mc,wind,LowryRegistry.WIND.get(),SoundSource.AMBIENT,.5F,1);
        if(ticks==60){if(!sounds.isActive(wind))wrong.add("the wind did not start");sounds.reload();}
        if(ticks==120){
            if(!sounds.isActive(wind))wrong.add("the wind never comes back after the sound device changes");
            loud(SoundSource.AMBIENT,0);
        }
        // The game goes on calling a sound active that its slider has cut off, so its channels are counted.
        if(ticks==130){if(playing(false)!=0)wrong.add("something plays with its slider at nothing: "+sounds.getDebugString());loud(SoundSource.AMBIENT,1);}
        if(ticks==190){
            if(playing(false)!=1)wrong.add("the wind never comes back after its slider was at nothing for a moment: "+sounds.getDebugString());
            if(wrong.isEmpty())seen.add("a record stops under the helmet; the wind comes back");
            sounds.stop();loud(SoundSource.MASTER,master);loud(SoundSource.MUSIC,music);loud(SoundSource.AMBIENT,ambient);heard=true;
        }
    }

    // ------------------------------------------------------------------ what is seen
    /** Each picture drawn alone, from the same numbers every time. */
    private void pictures(){
        pictures.add(new Picture("the way out's static",g->WayOutClient.Overlay.snow(g,width,height,.7F,RandomSource.create(7))));
        pictures.add(new Picture("the static after the knife",g->PellCutClient.Overlay.snow(g,width,height,.7F,RandomSource.create(8))));
        pictures.add(new Picture("the phone's picture",g->PhonePlaybackScreen.picture(g,20,20,width-40,height-40,PhonePlaybackScreen.Shot.STEEPLE,PhonePlaybackScreen.Shot.SKY,.5F,31)));
        pictures.add(new Picture("a worn journal",g->{JournalPageRenderer.paper(g,20,10,true,false,4,3);JournalPageRenderer.paper(g,20+JournalPageRenderer.W,10,false,false,4,4);}));
        pictures.add(new Picture("the moon from under the water",g->LakePhoneClient.waterline(g,width,height,40)));
        for(int game=0;game<2;game++){var play=BorrascaArcade.of(game,434L+game,null);var hand=new BorrascaArcade.Hand(434L+game,game==0?BorrascaArcade.ROUND:BorrascaArcade.FISHES);for(int t=0;t<300&&!play.over();t++)play.tick(hand.keys(play));
            pictures.add(new Picture("the cabinet's game "+game,g->{g.pose().pushPose();g.pose().scale(2,2,1);BorrascaArcadeScreen.draw(g,font,play,9);g.pose().popPose();}));}
        var envelope=BorrascaCards.board(2).stream().filter(BorrascaCards.Piece::envelope).findFirst().orElseThrow();
        pictures.add(new Picture("an envelope turned over",g->BorrascaCardsScreen.large(g,font,envelope,true)));
        pictures.add(new Picture("the letter's envelope",g->BorrascaLetterScreen.envelope(g,font,true,false)));
    }
    @Override public void renderBackground(GuiGraphics g,int x,int y,float partial){}
    @Override public void render(GuiGraphics g,int x,int y,float partial){
        if(pictures.isEmpty())pictures();
        g.fill(0,0,width,height,0xFF2A3A33);g.flush();
        if(frame/2>=pictures.size())return;
        // First as the game draws it, then again with every square sent by itself.
        var mc=Minecraft.getInstance();var picture=pictures.get(frame/2);
        try(var memory=new ByteBufferBuilder(1<<16)){
            var counting=new Counting(memory);var hand=frame%2==0?new GuiGraphics(mc,counting):new GuiGraphics(mc,counting){@Override public void drawManaged(Runnable squares){squares.run();}};
            com.mojang.blaze3d.systems.RenderSystem.enableBlend();picture.draw().accept(hand);hand.flush();drawings=counting.drawings;
        }
    }
    @SubscribeEvent public static void frame(RenderFrameEvent.Post e)throws Exception{
        var mc=Minecraft.getInstance();if(!Boolean.getBoolean("the_oldest_house.fontSmoke")||!(mc.screen instanceof OwnSideProof p)||p.pictures.isEmpty())return;
        if(p.frame/2<p.pictures.size()){
            int[] now;String name=p.pictures.get(p.frame/2).name();
            try(NativeImage image=Screenshot.takeScreenshot(mc.getMainRenderTarget())){now=image.getPixelsRGBA();
                if(p.frame%2==0){var dir=Path.of("../build/font-smoke");Files.createDirectories(dir);image.writeToFile(dir.resolve("native-own-side-"+p.frame/2+".png"));}}
            if(p.frame%2==0){p.together=now;p.seen.add(name+" "+p.drawings);if(p.drawings>MOST)p.wrong.add(name+" goes to the screen in "+p.drawings+" drawings");}
            else{
                int other=0;for(int i=0;i<now.length;i++)if(now[i]!=p.together[i])other++;
                p.seen.add("of "+p.drawings);if(other>0)p.wrong.add(name+" looks different drawn all at once, at "+other+" pixels");
            }
            p.frame++;return;
        }
        if(!p.heard)return;
        TheOldestHouse.LOGGER.info("OWN SIDE MEASURED: {}",String.join(", ",p.seen));
        if(!p.wrong.isEmpty()){for(var w:p.wrong)TheOldestHouse.LOGGER.error("OWN SIDE MEASURED WRONG: {}",w);throw new IllegalStateException(String.join("; ",p.wrong));}
        Files.writeString(Path.of("../build/font-smoke/own-side-passed.txt"),String.join("\n",p.seen)+"\n");
        TheOldestHouse.LOGGER.info("OWN SIDE CHECK PASSED");mc.setScreen(new SceneVisualProof());
    }
}
