package io.github.knaitoe.theoldesthouse.labyrinth;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Comparator;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.UUID;
import java.util.stream.Stream;
import javax.annotation.Nullable;
import net.minecraft.ChatFormatting;
import net.minecraft.core.RegistryAccess;
import net.minecraft.core.UUIDUtil;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.NbtIo;
import net.minecraft.nbt.Tag;
import net.minecraft.network.chat.Component;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.chunk.storage.RegionFile;
import net.minecraft.world.level.chunk.storage.RegionStorageInfo;

/**
 * 0.4.784, Further Down (docs/FURTHER_DOWN_0_4_784.md): the names of one player's named, tamed animals, read from the saves on the
 * computer it runs on. It only reads; it is run by the client for its own player, and nothing it finds is sent anywhere. A save is
 * read from its entity region files (the game's own format since entities were stored apart from chunks); a save without them, or
 * a file that will not read, is skipped. It stops at its cap.
 */
public final class PetNames {
    private PetNames(){}
    /** How much it reads: saves (most recently played first), region files a save, bytes a file, and time in all. */
    public record Cap(int saves,int files,long bytes,long millis){public static final Cap DEFAULT=new Cap(8,64,32L<<20,3000);}
    /** The longest name the tag shows. */
    public static final int LONGEST=24;
    private static final String[] FOLDERS={"entities","DIM-1/entities","DIM1/entities"};

    /** The names of {@code owner}'s named, tamed animals in the saves under {@code saves}, other than {@code skip}, each once, newest save first. */
    public static List<String> read(Path saves,@Nullable String skip,UUID owner,Cap cap){
        long until=System.currentTimeMillis()+cap.millis();var names=new LinkedHashSet<String>();
        for(var save:saves(saves,skip,cap)){
            int files=0;
            for(var folder:FOLDERS){
                for(var file:regions(save.resolve(folder))){
                    if(files++>=cap.files()||System.currentTimeMillis()>until)break;
                    region(save,file,owner,cap,names);
                }
            }
            if(System.currentTimeMillis()>until)break;
        }
        return List.copyOf(names);
    }
    private static List<Path> saves(Path saves,@Nullable String skip,Cap cap){
        if(!Files.isDirectory(saves))return List.of();
        try(Stream<Path> all=Files.list(saves)){
            return all.filter(p->Files.isRegularFile(p.resolve("level.dat"))&&!p.getFileName().toString().equals(skip))
                .sorted(Comparator.comparingLong(PetNames::played).reversed()).limit(Math.max(0,cap.saves())).toList();
        }catch(IOException|RuntimeException e){return List.of();}
    }
    private static long played(Path save){try{return Files.getLastModifiedTime(save.resolve("level.dat")).toMillis();}catch(IOException e){return 0;}}
    private static List<Path> regions(Path folder){
        if(!Files.isDirectory(folder))return List.of();
        try(Stream<Path> all=Files.list(folder)){return all.filter(p->p.getFileName().toString().endsWith(".mca")).sorted().toList();}
        catch(IOException|RuntimeException e){return List.of();}
    }
    private static void region(Path save,Path file,UUID owner,Cap cap,LinkedHashSet<String> names){
        try{
            long size=Files.size(file);if(size<8192||size>cap.bytes())return;
            try(var region=new RegionFile(new RegionStorageInfo(save.getFileName().toString(),Level.OVERWORLD,"entities"),file,file.getParent(),false)){
                for(int x=0;x<32;x++)for(int z=0;z<32;z++){
                    var at=new ChunkPos(x,z);if(!region.hasChunk(at))continue;
                    try(var in=region.getChunkDataInputStream(at)){if(in!=null)chunk(NbtIo.read(in),owner,names);}
                    catch(IOException|RuntimeException e){/* one chunk that will not read is skipped */}
                }
            }
        }catch(IOException|RuntimeException e){/* a region file that will not open is skipped */}
    }
    private static void chunk(CompoundTag chunk,UUID owner,LinkedHashSet<String> names){
        for(var t:chunk.getList("Entities",Tag.TAG_COMPOUND))animal((CompoundTag)t,owner,names);
    }
    private static void animal(CompoundTag e,UUID owner,LinkedHashSet<String> names){
        if(e.contains("Owner",Tag.TAG_INT_ARRAY)&&UUIDUtil.uuidFromIntArray(e.getIntArray("Owner")).equals(owner)&&e.contains("CustomName",Tag.TAG_STRING)){
            var name=plain(e.getString("CustomName"));if(name!=null)names.add(name);}
        // A pet riding something, or carrying a rider, is saved inside it.
        for(var t:e.getList("Passengers",Tag.TAG_COMPOUND))animal((CompoundTag)t,owner,names);
    }
    /** A saved custom name as plain text: its JSON read, formatting stripped, trimmed and cut to {@link #LONGEST}; null for none. */
    public static @Nullable String plain(String customName){
        String text;
        try{var c=Component.Serializer.fromJson(customName,RegistryAccess.EMPTY);if(c==null)return null;text=c.getString();}
        catch(RuntimeException e){return null;}
        return clean(text);
    }
    /** A name already in plain text, formatting and control characters stripped, trimmed and cut to {@link #LONGEST}; null for none. */
    public static @Nullable String clean(@Nullable String text){
        if(text==null)return null;text=ChatFormatting.stripFormatting(text);if(text==null)return null;
        text=text.replaceAll("\\p{Cntrl}","").strip();if(text.isEmpty())return null;
        return text.length()>LONGEST?text.substring(0,LONGEST).strip():text;
    }
}
