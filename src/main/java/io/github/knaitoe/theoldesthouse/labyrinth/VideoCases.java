package io.github.knaitoe.theoldesthouse.labyrinth;

import com.google.gson.JsonParser;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.*;
import javax.annotation.Nullable;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;

/**
 * 0.4.830, Work print: the films on the closed shop's shelves (docs/WORK_PRINT_0_4_203.md). Which of them stands where, and what each cover says, is one table
 * (the_oldest_house/video_cases.json), written by the tool that lays the cases on the shelves (tools/draw_work_print_art.py, tools/work_print_cases.py), so that a hand on a cover
 * finds the film that is drawn there.
 */
public final class VideoCases {
    private VideoCases(){}
    /** A film: its name and the line on its cover. */
    public record Title(String id,String name,String line){}
    private static final Map<String,Title> TITLES=new LinkedHashMap<>();
    /** By the shelf's kind and stage: the upper row and the lower one, three cases to a row from the left, an empty name for a gap. */
    private static final Map<String,List<String>> LOOKS=new HashMap<>();
    /** What the shop's posters are for, by the poster's stage. */
    private static final List<String> POSTERS=new ArrayList<>();
    static{
        try(var in=VideoCases.class.getResourceAsStream("/the_oldest_house/video_cases.json")){
            var root=JsonParser.parseReader(new InputStreamReader(Objects.requireNonNull(in),StandardCharsets.UTF_8)).getAsJsonObject();
            for(var e:root.getAsJsonObject("titles").entrySet()){var o=e.getValue().getAsJsonObject();TITLES.put(e.getKey(),new Title(e.getKey(),o.get("name").getAsString(),o.get("line").getAsString()));}
            for(var e:root.getAsJsonObject("shelves").entrySet()){var row=new ArrayList<String>();for(var one:e.getValue().getAsJsonArray())row.add(one.getAsString());LOOKS.put(e.getKey(),List.copyOf(row));}
            for(var one:root.getAsJsonArray("posters"))POSTERS.add(one.getAsString());
        }catch(java.io.IOException ex){throw new IllegalStateException(ex);}
    }
    /** A film that can be watched, as its case has it. */
    public static Title title(ShelfFilm film){return TITLES.get(film.key);}
    public static Collection<Title> titles(){return Collections.unmodifiableCollection(TITLES.values());}
    /** What stands on a shelf, upper row first, from the left; null for a gap. Empty for anything that is no shelf. */
    public static List<Title> on(BlockState s){
        var kind=WorkPrintBlock.kind(s);if(kind==null)return List.of();
        var names=LOOKS.get(kind.getSerializedName()+"_"+s.getValue(WorkPrintBlock.STAGE));if(names==null)return List.of();
        var out=new ArrayList<Title>();for(var n:names)out.add(TITLES.get(n));return out;
    }
    /** Where the middle of a case is on its shelf, from the shelf's own corner: for whoever stands before it. */
    public static Vec3 middle(BlockState s,int which){
        double across=(2.8+5.2*(which%3))/16,up=which<3?12.5/16:4.5/16;
        return switch(s.getValue(WorkPrintBlock.FACING)){case SOUTH->new Vec3(across,up,14/16D);case EAST->new Vec3(14/16D,up,1-across);case WEST->new Vec3(2/16D,up,across);default->new Vec3(1-across,up,2/16D);};
    }
    /** The film a hand is laid on, by where on the shelf's front it is; null for a gap, for the boards' ends and for whatever is no shelf. */
    public static @Nullable Title at(BlockState s,BlockPos pos,Vec3 hit,Direction side){
        var row=on(s);if(row.isEmpty()||side!=s.getValue(WorkPrintBlock.FACING))return null;
        double x=hit.x-pos.getX(),z=hit.z-pos.getZ(),across=16*switch(side){case SOUTH->x;case EAST->1-z;case WEST->z;default->1-x;};
        return row.get((hit.y-pos.getY()>=8.5/16?0:3)+Math.clamp((long)Math.floor((across-.2)/5.2),0,2));
    }
    /** A hand on a case: what it is called, what it promises, and whether there is a tape in it. Six of them are to be had (0.4.831, {@link ShelfFilms}): one of each at a time. */
    static boolean look(ServerPlayer p,BlockPos pos,Vec3 hit,Direction side){
        var state=p.level().getBlockState(pos);
        if(WorkPrintBlock.is(state,WorkPrintBlock.Kind.POSTER)){var t=TITLES.get(POSTERS.get(state.getValue(WorkPrintBlock.STAGE)));p.displayClientMessage(Component.literal("A poster. "+t.name().toUpperCase(Locale.ROOT)+". \""+t.line()+"\""),true);return true;}
        var film=at(state,pos,hit,side);if(film==null)return false;
        var reel=ShelfFilm.of(film.id());boolean has=reel!=null&&StoryThings.carries(p,s->ShelfFilms.film(s)==reel);
        if(reel!=null&&!has)LiteraryVignettes.give(p,new ItemStack(WorkPrintRegistry.FILMS.get(reel).get()));
        p.displayClientMessage(Component.literal(film.name().toUpperCase(Locale.ROOT)+". \""+film.line()+"\" "+(reel==null?"The case is empty.":has?"You have it with you.":"The tape is still in it. You take it down.")),true);return true;
    }
}
