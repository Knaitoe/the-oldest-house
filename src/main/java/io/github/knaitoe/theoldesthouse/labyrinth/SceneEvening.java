package io.github.knaitoe.theoldesthouse.labyrinth;

import java.util.UUID;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerPlayer;

/**
 * 0.4.826: the evening a reader is in, for the scenes that are put back once they have stood empty (SceneReset): the Repair Visit, The Other
 * Platform, The Night Collection. A scene's record has an id until it is put back, and each reader keeps the id of the evening they came
 * into. A reader who logs back in to a scene put back meanwhile is seen by it to be on no evening at all, and arrives again; and what was
 * done on one evening neither decides nor tells of another.
 */
final class SceneEvening {
    private SceneEvening(){}
    /** The id of the evening this scene's record is of. */
    static String id(CompoundTag t){if(!t.contains("Run"))t.putString("Run",UUID.randomUUID().toString());return t.getString("Run");}
    /** Whether the evening this reader came into is still going on. */
    static boolean goesOn(CompoundTag t,CompoundTag own){return t.contains("Base")&&t.contains("Run")&&t.getString("Run").equals(own.getString("Run"));}
    /** A reader comes in; true on another evening than their last. Then what they did there ({@code doings}) begins again; or, if they had come to an ending there and not yet read the account, it is kept as it stands. */
    static boolean begin(ServerPlayer p,LabyrinthPlace place,CompoundTag t,CompoundTag own,String... doings){
        var id=id(t);if(id.equals(own.getString("Run")))return false;own.putString("Run",id);
        if(!own.getBoolean("Ready"))for(var key:doings)own.remove(key);
        else if(!own.contains(ACCOUNT))own.put(ACCOUNT,LiteraryVignettes.mark(p,place,"Ending",LiteraryTexts.ending(p,place,own)).save(p.registryAccess()));
        return true;
    }
    /** Where a reader's account is kept once it is written out (LiteraryVignettes.open). */
    static final String ACCOUNT="Original_Ending";
}
