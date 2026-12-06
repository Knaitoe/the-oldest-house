package io.github.knaitoe.theoldesthouse.labyrinth;

import java.io.ByteArrayInputStream;
import java.io.DataInputStream;
import java.io.IOException;
import java.nio.ByteBuffer;
import java.nio.channels.FileChannel;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardOpenOption;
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
import net.minecraft.nbt.NbtAccounter;
import net.minecraft.nbt.NbtIo;
import net.minecraft.nbt.Tag;
import net.minecraft.network.chat.Component;
import net.minecraft.world.level.chunk.storage.RegionFileVersion;

/**
 * 0.4.784, Further Down (docs/FURTHER_DOWN_0_4_784.md): the names of one player's named, tamed animals, read from the saves on the
 * computer it runs on. It only reads: each region file is opened read-only and taken apart here, not through the game's RegionFile,
 * which opens a file for writing and pads it when it closes. It is run by the client for its own player, and nothing it finds is sent
 * anywhere. A save is read from its entity region files (the game's own format since entities were stored apart from chunks); a save
 * without them, or a file or chunk that will not read, is skipped. It stops at its cap.
 */
public final class PetNames {
    private PetNames(){}
    /** How much it reads: saves (most recently played first), region files a save, bytes a file, and time in all. */
    public record Cap(int saves,int files,long bytes,long millis){public static final Cap DEFAULT=new Cap(8,64,32L<<20,3000);}
    /** The longest name the tag shows. */
    public static final int LONGEST=24;
    /** The most one chunk is read into, in bytes as the game counts them; a chunk asking for more is skipped. */
    public static final long LIMIT=16L<<20;
    private static final String[] FOLDERS={"entities","DIM-1/entities","DIM1/entities"};
    /** A region file's sectors, its two header sectors (where each chunk is, and when it was written), and a chunk kept in a file of its own. */
    private static final int SECTOR=4096,HEADER=2*SECTOR,EXTERNAL=0x80;
    /** The House's own dog (opening/Hillary): tamed by the reader, but named by the House, so not one of their pets. Her mark, as it is saved. */
    private static final String HILLARY=io.github.knaitoe.theoldesthouse.opening.OpeningRegistry.HILLARY.getId().toString();

    /** The names of {@code owner}'s named, tamed animals in the saves under {@code saves}, other than {@code skip}, each once, newest save first. */
    public static List<String> read(Path saves,@Nullable String skip,UUID owner,Cap cap){
        long until=System.currentTimeMillis()+cap.millis();var names=new LinkedHashSet<String>();
        for(var save:saves(saves,skip,cap)){
            int files=0;
            for(var folder:FOLDERS){
                for(var file:regions(save.resolve(folder))){
                    if(files++>=cap.files()||System.currentTimeMillis()>until)break;
                    region(file,owner,cap,until,names);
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
    private static void region(Path file,UUID owner,Cap cap,long until,LinkedHashSet<String> names){
        try(var in=FileChannel.open(file,StandardOpenOption.READ)){
            long size=in.size();if(size<HEADER||size>cap.bytes())return;
            var head=ByteBuffer.allocate(SECTOR);if(!fill(in,head,0))return;
            for(int i=0;i<SECTOR/4;i++){
                int packed=head.getInt(i*4);if(packed==0)continue;
                if(System.currentTimeMillis()>until)return;
                long at=(long)((packed>>>8)&0xFFFFFF)*SECTOR;int sectors=packed&0xFF;
                if(at<HEADER||sectors==0||at+5>size)continue;
                // A file another game is writing may end part way through its last sector: what is there is read.
                var data=ByteBuffer.allocate((int)Math.min((long)sectors*SECTOR,size-at));if(!fill(in,data,at))continue;
                int length=data.getInt(0);byte kind=data.get(4);
                if(length<=1||length-1>data.capacity()-5||(kind&EXTERNAL)!=0)continue;
                var version=RegionFileVersion.fromId(kind);if(version==null||version==RegionFileVersion.VERSION_CUSTOM)continue;
                try(var chunk=new DataInputStream(version.wrap(new ByteArrayInputStream(data.array(),5,length-1)))){chunk(NbtIo.read(chunk,NbtAccounter.create(LIMIT)),owner,names);}
                catch(IOException|RuntimeException|StackOverflowError e){/* one chunk that will not read, or asks for more than LIMIT, is skipped */}
            }
        }catch(IOException|RuntimeException e){/* a region file that will not open is skipped */}
    }
    /** Fills {@code to} from {@code at} in the file; false if the file ends first. */
    private static boolean fill(FileChannel in,ByteBuffer to,long at)throws IOException{
        while(to.hasRemaining())if(in.read(to,at+to.position())<0)return false;
        return true;
    }
    private static void chunk(CompoundTag chunk,UUID owner,LinkedHashSet<String> names){
        for(var t:chunk.getList("Entities",Tag.TAG_COMPOUND))animal((CompoundTag)t,owner,names);
    }
    private static void animal(CompoundTag e,UUID owner,LinkedHashSet<String> names){
        boolean houses=e.getCompound("neoforge:attachments").contains(HILLARY);
        if(!houses&&e.contains("Owner",Tag.TAG_INT_ARRAY)&&UUIDUtil.uuidFromIntArray(e.getIntArray("Owner")).equals(owner)&&e.contains("CustomName",Tag.TAG_STRING)){
            var name=plain(e.getString("CustomName"));if(name!=null)names.add(name);}
        // A pet riding something, or carrying a rider, is saved inside it.
        for(var t:e.getList("Passengers",Tag.TAG_COMPOUND))animal((CompoundTag)t,owner,names);
    }
    /** A saved custom name as plain text: its JSON read, formatting stripped, trimmed and cut to {@link #LONGEST}; null for none. */
    public static @Nullable String plain(String customName){
        String text;
        try{var c=Component.Serializer.fromJson(customName,RegistryAccess.EMPTY);if(c==null)return null;text=c.getString();}
        catch(RuntimeException|StackOverflowError e){return null;}
        return clean(text);
    }
    /** A name already in plain text, formatting and control characters stripped, trimmed and cut to {@link #LONGEST}; null for none. */
    public static @Nullable String clean(@Nullable String text){
        if(text==null)return null;text=ChatFormatting.stripFormatting(text);if(text==null)return null;
        text=text.replaceAll("\\p{Cntrl}","").strip();if(text.isEmpty())return null;
        return text.length()>LONGEST?text.substring(0,LONGEST).strip():text;
    }
}
