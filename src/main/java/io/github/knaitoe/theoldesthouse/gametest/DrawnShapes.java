package io.github.knaitoe.theoldesthouse.gametest;

import com.google.gson.*;
import io.github.knaitoe.theoldesthouse.TheOldestHouse;
import java.io.*;
import java.nio.charset.StandardCharsets;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.Property;
import net.minecraft.world.phys.AABB;

/**
 * 0.4.828: what a reader sees of a block of the House's own, box by box, read from the model it is drawn with. Its outline is often one rough
 * box round all of that, which may touch the floor where the thing itself does not, or end short of the arm that holds it to the wall.
 */
final class DrawnShapes {
    private static final Map<BlockState,Optional<List<AABB>>> DRAWN=new ConcurrentHashMap<>();
    private static final Map<String,Optional<JsonObject>> READ=new ConcurrentHashMap<>();
    private DrawnShapes(){}
    /** The boxes this state is drawn with, from the corner of its cell; nothing where the game's own models or something other than a model draw it. */
    static Optional<List<AABB>> of(BlockState state){return DRAWN.computeIfAbsent(state,DrawnShapes::read);}
    private static Optional<List<AABB>> read(BlockState state){
        var id=BuiltInRegistries.BLOCK.getKey(state.getBlock());if(!id.getNamespace().equals(TheOldestHouse.MOD_ID))return Optional.empty();
        var file=json("blockstates/"+id.getPath());if(file.isEmpty())return Optional.empty();
        var parts=new ArrayList<JsonObject>();
        if(file.get().has("variants"))for(var one:file.get().getAsJsonObject("variants").entrySet())if(is(state,one.getKey())){parts.add(first(one.getValue()));break;}
        if(file.get().has("multipart"))for(var one:file.get().getAsJsonArray("multipart")){var part=one.getAsJsonObject();if(!part.has("when")||when(state,part.getAsJsonObject("when")))parts.add(first(part.get("apply")));}
        var boxes=new ArrayList<AABB>();
        for(var part:parts){
            var elements=elements(part.get("model").getAsString());if(elements==null)return Optional.empty();
            int x=turns(part,"x"),y=turns(part,"y");
            for(var one:elements){var element=one.getAsJsonObject();if(element.has("faces")&&element.getAsJsonObject("faces").size()>0)boxes.add(thick(turned(box(element),x,y)));}
        }
        return boxes.isEmpty()?Optional.empty():Optional.of(List.copyOf(boxes));
    }
    private static JsonObject first(JsonElement one){return one.isJsonArray()?one.getAsJsonArray().get(0).getAsJsonObject():one.getAsJsonObject();}
    private static int turns(JsonObject part,String axis){return part.has(axis)?part.get(axis).getAsInt()/90&3:0;}
    /** The parts of a model, its own or those of the model it is made after; null where that is one of the game's. */
    private static JsonArray elements(String model){
        for(int i=0;i<8;i++){
            if(!model.startsWith(TheOldestHouse.MOD_ID+":"))return null;
            var file=json("models/"+model.substring(TheOldestHouse.MOD_ID.length()+1));if(file.isEmpty())return null;
            if(file.get().has("elements"))return file.get().getAsJsonArray("elements");
            if(!file.get().has("parent"))return null;
            model=file.get().get("parent").getAsString();
        }
        return null;
    }
    /** A leaf, a fringe or a sheet of paper is drawn flat, with nothing to it from the side. It is given what a line would have. */
    private static AABB thick(AABB box){double least=.6/16;return box.inflate(Math.max(0,least-box.getXsize())/2,Math.max(0,least-box.getYsize())/2,Math.max(0,least-box.getZsize())/2);}
    private static AABB box(JsonObject element){
        var from=element.getAsJsonArray("from");var to=element.getAsJsonArray("to");
        double[] a=new double[3],b=new double[3];for(int i=0;i<3;i++){a[i]=from.get(i).getAsDouble();b[i]=to.get(i).getAsDouble();}
        if(element.has("rotation")){
            var turn=element.getAsJsonObject("rotation");double angle=Math.toRadians(turn.get("angle").getAsDouble());
            if(angle!=0){
                int axis="xyz".indexOf(turn.get("axis").getAsString()),u=(axis+1)%3,v=(axis+2)%3;var origin=turn.getAsJsonArray("origin");
                double ou=origin.get(u).getAsDouble(),ov=origin.get(v).getAsDouble(),cos=Math.cos(angle),sin=Math.sin(angle),wide=turn.has("rescale")&&turn.get("rescale").getAsBoolean()?1/cos:1;
                double u0=99,u1=-99,v0=99,v1=-99;
                for(double p:new double[]{a[u],b[u]})for(double q:new double[]{a[v],b[v]}){double pu=ou+((p-ou)*cos-(q-ov)*sin)*wide,pv=ov+((p-ou)*sin+(q-ov)*cos)*wide;u0=Math.min(u0,pu);u1=Math.max(u1,pu);v0=Math.min(v0,pv);v1=Math.max(v1,pv);}
                a[u]=u0;b[u]=u1;a[v]=v0;b[v]=v1;
            }
        }
        return new AABB(a[0],a[1],a[2],b[0],b[1],b[2]);
    }
    /** As the block's state turns its model: over the x axis first, then round. */
    private static AABB turned(AABB box,int x,int y){
        for(int i=0;i<x;i++)box=new AABB(box.minX,box.minZ,16-box.maxY,box.maxX,box.maxZ,16-box.minY);
        for(int i=0;i<y;i++)box=new AABB(16-box.maxZ,box.minY,box.minX,16-box.minZ,box.maxY,box.maxX);
        return new AABB(box.minX/16,box.minY/16,box.minZ/16,box.maxX/16,box.maxY/16,box.maxZ/16);
    }
    private static boolean is(BlockState state,String key){
        for(var pair:key.split(","))if(!pair.isEmpty()){var two=pair.split("=");if(!is(state,two[0],two[1]))return false;}
        return true;
    }
    private static boolean when(BlockState state,JsonObject when){
        if(when.has("OR")){for(var one:when.getAsJsonArray("OR"))if(when(state,one.getAsJsonObject()))return true;return false;}
        if(when.has("AND")){for(var one:when.getAsJsonArray("AND"))if(!when(state,one.getAsJsonObject()))return false;return true;}
        for(var one:when.entrySet())if(!is(state,one.getKey(),one.getValue().getAsString()))return false;
        return true;
    }
    private static boolean is(BlockState state,String name,String values){
        var property=state.getBlock().getStateDefinition().getProperty(name);
        return property!=null&&List.of(values.split("\\|")).contains(value(state,property));
    }
    private static <T extends Comparable<T>> String value(BlockState state,Property<T> property){return property.getName(state.getValue(property));}
    private static Optional<JsonObject> json(String path){
        return READ.computeIfAbsent(path,k->{
            try(var in=TheOldestHouse.class.getResourceAsStream("/assets/"+TheOldestHouse.MOD_ID+"/"+k+".json")){
                return in==null?Optional.empty():Optional.of(JsonParser.parseReader(new InputStreamReader(in,StandardCharsets.UTF_8)).getAsJsonObject());
            }catch(IOException e){throw new UncheckedIOException(e);}
        });
    }
}
