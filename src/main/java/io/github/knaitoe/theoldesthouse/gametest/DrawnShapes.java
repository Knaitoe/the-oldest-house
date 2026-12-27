package io.github.knaitoe.theoldesthouse.gametest;

import com.google.gson.*;
import io.github.knaitoe.theoldesthouse.TheOldestHouse;
import java.awt.image.BufferedImage;
import java.io.*;
import java.nio.charset.StandardCharsets;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;
import javax.imageio.ImageIO;
import net.minecraft.core.Direction;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.Property;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.shapes.*;

/**
 * 0.4.828: what a reader sees of a block of the House's own, box by box, read from the model it is drawn with. Its outline is often one rough
 * box round all of that, which may touch the floor where the thing itself does not, or end short of the arm that holds it to the wall.
 */
final class DrawnShapes {
    private static final Map<BlockState,Optional<List<AABB>>> DRAWN=new ConcurrentHashMap<>();
    private static final Map<String,Optional<JsonObject>> READ=new ConcurrentHashMap<>();
    private static final Map<BlockState,Integer> CLOSED=new ConcurrentHashMap<>();
    private static final Map<String,Boolean> WHOLE=new ConcurrentHashMap<>();
    private DrawnShapes(){}
    /** The boxes this state is drawn with, from the corner of its cell; nothing where the game's own models or something other than a model draw it. */
    static Optional<List<AABB>> of(BlockState state){return DRAWN.computeIfAbsent(state,k->read(k,false));}
    /**
     * 0.4.838: which of the eight parts of its cell a block of the House's own fills, with pictures that have no hole in them, whatever it says about closing
     * off what is behind it: many say no for all their pieces because of a few. x, y and z of the part are its bits 0, 1 and 2.
     */
    static int closed(BlockState state){
        var known=CLOSED.get(state);if(known!=null)return known;
        int all=0;var boxes=read(state,true).orElse(List.of());VoxelShape shape=Shapes.empty();for(var one:boxes)shape=Shapes.or(shape,Shapes.create(one));
        for(int i=0;i<8&&!boxes.isEmpty();i++){double x=i%2*.5,y=i/2%2*.5,z=i/4*.5;if(!Shapes.joinIsNotEmpty(Shapes.box(x,y,z,x+.5,y+.5,z+.5),shape,BooleanOp.ONLY_FIRST))all|=1<<i;}
        CLOSED.put(state,all);return all;
    }
    /** The models this state is drawn with, of several looks the first; nothing for the game's own blocks. */
    private static List<JsonObject> parts(BlockState state){
        var id=BuiltInRegistries.BLOCK.getKey(state.getBlock());if(!id.getNamespace().equals(TheOldestHouse.MOD_ID))return List.of();
        var file=json("blockstates/"+id.getPath());if(file.isEmpty())return List.of();
        var parts=new ArrayList<JsonObject>();
        if(file.get().has("variants"))for(var one:file.get().getAsJsonObject("variants").entrySet())if(is(state,one.getKey())){parts.add(first(one.getValue()));break;}
        if(file.get().has("multipart"))for(var one:file.get().getAsJsonArray("multipart")){var part=one.getAsJsonObject();if(!part.has("when")||when(state,part.getAsJsonObject("when")))parts.add(first(part.get("apply")));}
        return parts;
    }
    /**
     * 0.4.845: the picture a whole block shows to whoever looks at one side of it: that of the largest face on that border of its cell. The game's own blocks
     * are known by their names only.
     */
    static String face(BlockState state,Direction side){
        String best=BuiltInRegistries.BLOCK.getKey(state.getBlock()).toString();double most=0;
        for(var part:parts(state)){
            var model=part.get("model").getAsString();int x=turns(part,"x"),y=turns(part,"y");var pictures=pictures(model);
            Direction own=null;for(var d:Direction.values())if(turned(d,x,y)==side)own=d;
            var elements=elements(model);String found=null;double area=0;
            if(elements==null){found=cubeFace(model,own);area=found==null?0:1;}
            else for(var one:elements){
                var element=one.getAsJsonObject();if(!element.has("faces")||!element.getAsJsonObject("faces").has(own.getName()))continue;
                var box=box(element);double wide=own.getAxis()==Direction.Axis.X?box.getZsize():box.getXsize(),high=own.getAxis()==Direction.Axis.Y?box.getZsize():box.getYsize();
                double at=switch(own){case UP->16-box.maxY;case DOWN->box.minY;case NORTH->box.minZ;case SOUTH->16-box.maxZ;case WEST->box.minX;case EAST->16-box.maxX;};
                if(Math.abs(at)<.01&&wide*high/256>area){area=wide*high/256;found=element.getAsJsonObject("faces").getAsJsonObject(own.getName()).get("texture").getAsString();}
            }
            for(int i=0;i<8&&found!=null&&found.startsWith("#");i++)found=pictures.get(found.substring(1));
            if(found!=null&&area>most){most=area;best=found;}
        }
        return best;
    }
    private static Direction turned(Direction d,int x,int y){
        for(int i=0;i<x;i++)d=switch(d){case UP->Direction.NORTH;case NORTH->Direction.DOWN;case DOWN->Direction.SOUTH;case SOUTH->Direction.UP;default->d;};
        for(int i=0;i<y;i++)if(d.getAxis()!=Direction.Axis.Y)d=d.getClockWise();
        return d;
    }
    /** What one of the game's own whole cubes calls the picture on a side. */
    private static String cubeFace(String model,Direction own){
        String last=model;
        for(int i=0;i<8&&last.startsWith(TheOldestHouse.MOD_ID+":");i++){var file=json("models/"+last.substring(TheOldestHouse.MOD_ID.length()+1));if(file.isEmpty()||!file.get().has("parent"))return null;last=file.get().get("parent").getAsString();}
        boolean flat=own.getAxis()==Direction.Axis.Y;
        return switch(last.substring(last.indexOf(':')+1)){
            case "block/cube_all","block/cube_mirrored_all"->"#all";case "block/cube_bottom_top"->flat?own==Direction.UP?"#top":"#bottom":"#side";
            case "block/cube_column","block/cube_column_mirrored"->flat?"#end":"#side";case "block/cube_top"->own==Direction.UP?"#top":"#side";
            case "block/orientable"->flat?"#top":own==Direction.NORTH?"#front":"#side";case "block/cube","block/cube_mirrored"->"#"+own.getName();default->null;};
    }
    /** @param tight only what is drawn with pictures that have no hole in them, and whole cubes made after the game's own as well. */
    private static Optional<List<AABB>> read(BlockState state,boolean tight){
        var parts=parts(state);if(parts.isEmpty())return Optional.empty();
        var boxes=new ArrayList<AABB>();
        for(var part:parts){
            var model=part.get("model").getAsString();var elements=elements(model);
            if(elements==null){if(!tight||!cube(model))return Optional.empty();boxes.add(new AABB(0,0,0,1,1,1));continue;}
            int x=turns(part,"x"),y=turns(part,"y");
            for(var one:elements){var element=one.getAsJsonObject();if(element.has("faces")&&element.getAsJsonObject("faces").size()>0&&(!tight||whole(element,model)))boxes.add(thick(turned(box(element),x,y)));}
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
    /** The pictures of a model by the names its faces call them, its own before those of the model it is made after. */
    private static Map<String,String> pictures(String model){
        var all=new HashMap<String,String>();
        for(int i=0;i<8&&model!=null&&model.startsWith(TheOldestHouse.MOD_ID+":");i++){
            var file=json("models/"+model.substring(TheOldestHouse.MOD_ID.length()+1));if(file.isEmpty())break;
            if(file.get().has("textures"))for(var one:file.get().getAsJsonObject("textures").entrySet())all.putIfAbsent(one.getKey(),one.getValue().getAsString());
            model=file.get().has("parent")?file.get().get("parent").getAsString():null;
        }
        return all;
    }
    /** A model without parts of its own that is made after one of the game's whole cubes. */
    private static boolean cube(String model){
        var pictures=pictures(model);String last=model;
        for(int i=0;i<8&&last.startsWith(TheOldestHouse.MOD_ID+":");i++){var file=json("models/"+last.substring(TheOldestHouse.MOD_ID.length()+1));if(file.isEmpty()||!file.get().has("parent"))return false;last=file.get().get("parent").getAsString();}
        var name=last.substring(last.indexOf(':')+1);
        return(name.startsWith("block/cube")||name.startsWith("block/orientable"))&&!pictures.isEmpty()&&pictures.values().stream().allMatch(p->whole(p,pictures));
    }
    private static boolean whole(JsonObject element,String model){
        var pictures=pictures(model);
        for(var face:element.getAsJsonObject("faces").entrySet())if(!whole(face.getValue().getAsJsonObject().get("texture").getAsString(),pictures))return false;
        return true;
    }
    /** Whether a picture has no hole in it. Of the game's own nothing is known here, so they count as if they had. */
    private static boolean whole(String picture,Map<String,String> pictures){
        for(int i=0;i<8&&picture!=null&&picture.startsWith("#");i++)picture=pictures.get(picture.substring(1));
        if(picture==null||!picture.startsWith(TheOldestHouse.MOD_ID+":"))return false;
        return WHOLE.computeIfAbsent(picture.substring(TheOldestHouse.MOD_ID.length()+1),k->{
            try(var in=TheOldestHouse.class.getResourceAsStream("/assets/"+TheOldestHouse.MOD_ID+"/textures/"+k+".png")){
                BufferedImage im=in==null?null:ImageIO.read(in);if(im==null)return false;
                if(im.getColorModel().hasAlpha())for(int y=0;y<im.getHeight();y++)for(int x=0;x<im.getWidth();x++)if(im.getRGB(x,y)>>>24!=255)return false;
                return true;
            }catch(IOException e){throw new UncheckedIOException(e);}
        });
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
