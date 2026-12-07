package io.github.knaitoe.theoldesthouse.labyrinth;

import java.util.UUID;
import javax.annotation.Nullable;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;

/**
 * 0.4.788, Until Evening, the camp, part 1 (docs/superpowers/specs/2026-12-07-until-evening-the-camp-design.md): what each of the
 * reader's camp of six thinks of each reader, from -10 to 10 (LowryCamp.regard). Given food, it rises; warmed by what a reader burns, it
 * rises a little; robbed of their share, it falls. Each reader is held apart. What it moves comes in the later parts: who will sit with a
 * reader, who speaks up for them, who will let them eat.
 */
public final class LowryRegard {
    private LowryRegard(){}

    /** One of the six's regard for a reader moves by {@code delta}, held to the reach either way. */
    static void change(UntilEvening.Run r,@Nullable UUID reader,int who,int delta){
        if(reader==null||who<0||who>=LowryBox.SIX||delta==0)return;
        var v=r.regard.computeIfAbsent(reader,k->new int[LowryBox.SIX]);v[who]=LowryCamp.regard(v[who],delta);
    }
    /** 0.4.793, for tests: one of the six's regard for a reader set, held to the reach either way. */
    public static void set(BlockPos b,UUID reader,int who,int v){var r=UntilEvening.run(b);if(r!=null&&who>=0&&who<LowryBox.SIX)r.regard.computeIfAbsent(reader,k->new int[LowryBox.SIX])[who]=LowryCamp.regard(0,v);}
    static int of(UntilEvening.Run r,UUID reader,int who){var v=r.regard.get(reader);return v==null||who<0||who>=LowryBox.SIX?0:v[who];}
    /** One of the six's regard for a reader (0 if the copy is not running, or they have had nothing to do with each other). */
    public static int of(BlockPos b,UUID reader,int who){var r=UntilEvening.run(b);return r==null?0:of(r,reader,who);}

    /** With the stay's run, by reader. */
    static void save(UntilEvening.Run r,CompoundTag t){var g=new CompoundTag();for(var e:r.regard.entrySet())g.putIntArray(e.getKey().toString(),e.getValue());t.put("Regard",g);}
    /** A stay saved before 0.4.788 has none: nobody thinks anything of anyone yet. */
    static void restore(UntilEvening.Run r,CompoundTag t){
        r.regard.clear();var g=t.getCompound("Regard");
        for(var k:g.getAllKeys()){
            UUID id;try{id=UUID.fromString(k);}catch(IllegalArgumentException x){continue;}
            var v=g.getIntArray(k);var a=new int[LowryBox.SIX];
            for(int i=0;i<Math.min(a.length,v.length);i++)a[i]=LowryCamp.regard(0,v[i]);
            r.regard.put(id,a);
        }
    }
}
