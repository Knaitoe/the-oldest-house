package io.github.knaitoe.theoldesthouse.gametest;

import io.github.knaitoe.theoldesthouse.TheOldestHouse;
import io.github.knaitoe.theoldesthouse.labyrinth.PetNames;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.attribute.FileTime;
import java.util.List;
import java.util.UUID;
import net.minecraft.core.UUIDUtil;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.IntArrayTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.NbtIo;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.chunk.storage.RegionFile;
import net.minecraft.world.level.chunk.storage.RegionStorageInfo;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;

/**
 * 0.4.784, Further Down (docs/FURTHER_DOWN_0_4_784.md): the collar tag's name, read from the reader's other saves. Each case writes
 * a small saves folder of its own, with entity region files as the game writes them, and reads it back.
 */
@GameTestHolder(TheOldestHouse.MOD_ID+"_house_read") @PrefixGameTestTemplate(false)
public final class PetNameTests {
    private PetNameTests(){}
    static final UUID READER=UUID.fromString("5a1e0000-0000-4000-8000-000000000784"),OTHER=UUID.fromString("0de70000-0000-4000-8000-000000000784");

    // ------------------------------------------------------------------------------------------------ what a saves folder holds
    static CompoundTag animal(String id,@javax.annotation.Nullable UUID owner,@javax.annotation.Nullable String name){
        var t=new CompoundTag();t.putString("id",id);
        if(owner!=null)t.put("Owner",new IntArrayTag(UUIDUtil.uuidToIntArray(owner)));
        if(name!=null)t.putString("CustomName",name);
        return t;
    }
    /** A save named {@code save} in {@code saves}, played at {@code played} (seconds), with these entities in one chunk of one region file. */
    static Path save(Path saves,String save,long played,CompoundTag... entities)throws IOException{
        var root=played(saves,save,played);
        var chunk=new CompoundTag();var list=new ListTag();for(var e:entities)list.add(e);chunk.put("Entities",list);
        chunk.put("Position",new IntArrayTag(new int[]{0,0}));chunk.putInt("DataVersion",3955);
        write(root,chunk);
        return root;
    }
    /** Writes {@code chunk} as chunk (0, 0) of the save's overworld entity region file, as the game does. */
    static void write(Path root,CompoundTag chunk)throws IOException{
        var folder=root.resolve("entities");Files.createDirectories(folder);
        try(var region=new RegionFile(new RegionStorageInfo(root.getFileName().toString(),Level.OVERWORLD,"entities"),folder.resolve("r.0.0.mca"),folder,false);
            var out=region.getChunkDataOutputStream(new ChunkPos(0,0))){NbtIo.write(chunk,out);}
    }
    /** A save folder with a level.dat played at {@code played} (seconds), and nothing else. */
    static Path played(Path saves,String save,long played)throws IOException{
        var root=saves.resolve(save);Files.createDirectories(root);var level=root.resolve("level.dat");
        Files.write(level,new byte[]{0});Files.setLastModifiedTime(level,FileTime.fromMillis(played*1000));return root;
    }
    static Path saves()throws IOException{var p=Files.createTempDirectory("pet_names");p.toFile().deleteOnExit();return p;}
    static String q(String name){return "\""+name+"\"";}
    interface Check{void run(GameTestHelper h)throws IOException;}
    static void check(GameTestHelper h,Check c){try{c.run(h);}catch(IOException e){h.fail("the test's own saves could not be written: "+e);}h.succeed();}

    // ------------------------------------------------------------------------------------------------ the cases
    @GameTest(template="empty",batch="pet_names")
    public static void onlyTheReadersOwnNamedPetsAreRead(GameTestHelper h){
        check(h,x->{var s=saves();
            save(s,"a",100,animal("minecraft:wolf",READER,q("Biscuit")),animal("minecraft:cat",OTHER,q("Tom")),animal("minecraft:wolf",READER,null),animal("minecraft:horse",null,q("Clover")));
            var got=PetNames.read(s,null,READER,PetNames.Cap.DEFAULT);
            h.assertTrue(got.equals(List.of("Biscuit")),"only the reader's own named, tamed pet: "+got);});
    }

    @GameTest(template="empty",batch="pet_names")
    public static void theSaveBeingPlayedIsSkipped(GameTestHelper h){
        check(h,x->{var s=saves();save(s,"a",100,animal("minecraft:wolf",READER,q("Rex")));save(s,"b",200,animal("minecraft:cat",READER,q("Biscuit")));
            var got=PetNames.read(s,"b",READER,PetNames.Cap.DEFAULT);
            h.assertTrue(got.equals(List.of("Rex")),"the save being played is not one of the others: "+got);});
    }

    @GameTest(template="empty",batch="pet_names")
    public static void theMostRecentlyPlayedSaveComesFirst(GameTestHelper h){
        check(h,x->{var s=saves();save(s,"a",100,animal("minecraft:wolf",READER,q("Rex")));save(s,"b",200,animal("minecraft:cat",READER,q("Biscuit")));
            var got=PetNames.read(s,null,READER,PetNames.Cap.DEFAULT);
            h.assertTrue(got.equals(List.of("Biscuit","Rex")),"newest first: "+got);
            var one=PetNames.read(s,null,READER,new PetNames.Cap(1,64,32<<20,3000));
            h.assertTrue(one.equals(List.of("Biscuit")),"and no more saves than the cap: "+one);});
    }

    @GameTest(template="empty",batch="pet_names")
    public static void aBrokenRegionFileIsSkipped(GameTestHelper h){
        check(h,x->{var s=saves();save(s,"good",100,animal("minecraft:wolf",READER,q("Rex")));
            var bad=s.resolve("bad/entities");Files.createDirectories(bad);Files.write(s.resolve("bad/level.dat"),new byte[]{0});Files.setLastModifiedTime(s.resolve("bad/level.dat"),FileTime.fromMillis(300_000));
            var junk=new byte[100];new java.util.Random(784).nextBytes(junk);Files.write(bad.resolve("r.0.0.mca"),junk);
            Files.createDirectories(s.resolve("old/region"));Files.write(s.resolve("old/level.dat"),new byte[]{0});Files.setLastModifiedTime(s.resolve("old/level.dat"),FileTime.fromMillis(400_000));
            List<String> got;
            try{got=PetNames.read(s,null,READER,PetNames.Cap.DEFAULT);}catch(RuntimeException e){h.fail("a broken save threw: "+e);return;}
            h.assertTrue(got.equals(List.of("Rex")),"the broken save and the old one are skipped, the good one read: "+got);});
    }

    @GameTest(template="empty",batch="pet_names")
    public static void theTagLineTakesTheReadersOwnNameFirst(GameTestHelper h){
        var line=io.github.knaitoe.theoldesthouse.labyrinth.HouseReadHall.tagLine("Biscuit","Rex");
        h.assertTrue(line.equals("A collar tag. It says: Biscuit."),"a name from the reader's other saves comes first: "+line);
        line=io.github.knaitoe.theoldesthouse.labyrinth.HouseReadHall.tagLine(null,"Rex");
        h.assertTrue(line.equals("A collar tag. It says: Rex."),"then one of their pets in this world: "+line);
        line=io.github.knaitoe.theoldesthouse.labyrinth.HouseReadHall.tagLine(null,"");
        h.assertTrue(line.equals("A collar tag. The name has been scratched off."),"then the tag scratched blank: "+line);
        h.succeed();
    }

    @GameTest(template="empty",batch="pet_names")
    public static void petNamesComeOutPlain(GameTestHelper h){
        h.assertTrue("Biscuit".equals(PetNames.plain("{\"text\":\"Bis\",\"extra\":[{\"text\":\"cuit\"}]}")),"text in parts comes out joined: "+PetNames.plain("{\"text\":\"Bis\",\"extra\":[{\"text\":\"cuit\"}]}"));
        h.assertTrue("Rex".equals(PetNames.plain(q("§cRex"))),"formatting codes come off: "+PetNames.plain(q("§cRex")));
        var longName=PetNames.plain(q("x".repeat(100)));
        h.assertTrue(longName!=null&&longName.length()==24,"a long name is cut to 24: "+longName);
        h.assertTrue(PetNames.plain(q("  "))==null&&PetNames.plain("not json {")==null,"a blank or unreadable name is none");
        h.succeed();
    }

    // ------------------------------------------------------------------------------------------------ the final review's cases
    /** Another game holding a save open leaves its region files part of a sector long between writes; reading one changes nothing. */
    @GameTest(template="empty",batch="pet_names")
    public static void readingASaveChangesNothingInIt(GameTestHelper h){
        check(h,x->{var s=saves();var file=save(s,"a",100,animal("minecraft:wolf",READER,q("Rex"))).resolve("entities/r.0.0.mca");
            Files.write(file,new byte[]{1,2,3},java.nio.file.StandardOpenOption.APPEND);Files.setLastModifiedTime(file,FileTime.fromMillis(500_000));
            var before=Files.readAllBytes(file);
            var got=PetNames.read(s,null,READER,PetNames.Cap.DEFAULT);
            h.assertTrue(got.equals(List.of("Rex")),"the save is read: "+got);
            h.assertTrue(java.util.Arrays.equals(before,Files.readAllBytes(file)),"and not a byte of it is changed: "+before.length+" bytes before, "+Files.size(file)+" after");
            h.assertTrue(Files.getLastModifiedTime(file).toMillis()==500_000,"nor when it was last written: "+Files.getLastModifiedTime(file));});
    }

    /** Hillary, the House's own dog: tamed by the reader, named by the House. */
    @GameTest(template="empty",batch="pet_names")
    public static void theHousesOwnDogIsNotOneOfTheirPets(GameTestHelper h){
        check(h,x->{var s=saves();var hillary=animal("minecraft:wolf",READER,q("Hillary"));
            var marks=new CompoundTag();marks.put(io.github.knaitoe.theoldesthouse.opening.OpeningRegistry.HILLARY.getId().toString(),new CompoundTag());hillary.put("neoforge:attachments",marks);
            save(s,"a",100,hillary,animal("minecraft:cat",READER,q("Biscuit")));
            var got=PetNames.read(s,null,READER,PetNames.Cap.DEFAULT);
            h.assertTrue(got.equals(List.of("Biscuit")),"the House's own dog is not one of the reader's pets: "+got);});
    }

    /** Files that pass the size check and still will not read: garbage the size of a real one, a torn chunk, and a chunk longer than its file. */
    @GameTest(template="empty",batch="pet_names")
    public static void brokenFilesPastTheSizeCheckAreSkipped(GameTestHelper h){
        check(h,x->{var s=saves();save(s,"good",100,animal("minecraft:wolf",READER,q("Rex")));var rnd=new java.util.Random(7840);
            var junk=played(s,"junk",300).resolve("entities");Files.createDirectories(junk);var bytes=new byte[16384];rnd.nextBytes(bytes);Files.write(junk.resolve("r.0.0.mca"),bytes);
            var torn=save(s,"torn",400,animal("minecraft:cat",READER,q("Tom"))).resolve("entities/r.0.0.mca");
            var t=Files.readAllBytes(torn);var noise=new byte[t.length-8192-5];rnd.nextBytes(noise);System.arraycopy(noise,0,t,8192+5,noise.length);Files.write(torn,t);
            var cut=save(s,"short",500,animal("minecraft:cat",READER,q("Max"))).resolve("entities/r.0.0.mca");
            var c=Files.readAllBytes(cut);c[8192]=0x7f;Files.write(cut,c);
            List<String> got;
            try{got=PetNames.read(s,null,READER,PetNames.Cap.DEFAULT);}catch(Throwable e){h.fail("a broken save threw: "+e);return;}
            h.assertTrue(got.equals(List.of("Rex")),"only the good save is read: "+got);});
    }

    /** A chunk that asks for more than the reader will take is skipped, not read into memory. */
    @GameTest(template="empty",batch="pet_names")
    public static void aChunkPastTheReadingLimitIsSkipped(GameTestHelper h){
        check(h,x->{var s=saves();var root=played(s,"a",100);
            var chunk=new CompoundTag();var list=new ListTag();list.add(animal("minecraft:wolf",READER,q("Rex")));chunk.put("Entities",list);
            chunk.put("Ballast",new IntArrayTag(new int[(int)(PetNames.LIMIT/4)+1024]));write(root,chunk);
            List<String> got;
            try{got=PetNames.read(s,null,READER,PetNames.Cap.DEFAULT);}catch(Throwable e){h.fail("a chunk past the limit threw: "+e);return;}
            h.assertTrue(got.isEmpty(),"a chunk past the reading limit is skipped: "+got);});
    }

    /** A name nested deeper than any game writes is none, and throws nothing. */
    @GameTest(template="empty",batch="pet_names")
    public static void aNameNestedTooDeepIsNone(GameTestHelper h){
        String deep="[".repeat(20000)+q("Rex")+"]".repeat(20000),got;
        try{got=PetNames.plain(deep);}catch(Throwable e){h.fail("a name nested too deep threw: "+e);return;}
        h.assertTrue(got==null||got.equals("Rex"),"it is none, or plain: "+got);
        h.succeed();
    }
}
