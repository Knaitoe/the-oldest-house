package io.github.knaitoe.theoldesthouse.gametest;

import io.github.knaitoe.theoldesthouse.TheOldestHouse;
import io.github.knaitoe.theoldesthouse.labyrinth.*;
import java.util.HashSet;
import net.minecraft.gametest.framework.*;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.gametest.*;

/**
 * 0.4.789, Until Evening, the camp, part 2 (docs/superpowers/plans/2026-12-07-until-evening-the-camp-part-2.md): how the camp is shown.
 * The poses and what is held in them; how each of the six sits by how they are; where a body lies; the scenes that carry and drag; blood.
 */
@GameTestHolder(TheOldestHouse.MOD_ID+"_until_evening") @PrefixGameTestTemplate(false)
public final class UntilEveningSceneTests {
    private UntilEveningSceneTests(){}
    private static final LabyrinthPlace P=LabyrinthPlace.UNTIL_EVENING;
    @AfterBatch(batch="until_evening_scene_slat") public static void slat(ServerLevel l){UntilEveningTests.close();}

    /** The camp's new poses are each their own gesture, none taken from those before, and the ones on the floor say so. */
    @GameTest(template="empty",batch="until_evening_scene_poses")
    public static void everyPoseIsItsOwn(GameTestHelper h){
        int[] poses={LowryPeople.EAT,LowryPeople.SHIVER,LowryPeople.ACROSS,LowryPeople.FLOOR,LowryPeople.BEAR_HEAD,LowryPeople.BEAR_FEET,LowryPeople.BORNE,
            LowryPeople.DRAG,LowryPeople.DRAGGED,LowryPeople.PIN,LowryPeople.PINNED,LowryPeople.SLAT,LowryPeople.KNEEL,LowryPeople.COOK,LowryPeople.CUT};
        var seen=new HashSet<Integer>();
        for(int g:poses){h.assertTrue(g>LowryPeople.DEAD&&g<64,"a new gesture, in range: "+g);h.assertTrue(seen.add(g),"its own: "+g);}
        h.assertTrue(seen.size()==15,"fifteen");
        var floor=java.util.Set.of(LowryPeople.FLOOR,LowryPeople.DRAGGED,LowryPeople.PINNED,LowryPeople.CUT,LowryPeople.DOWN);
        for(int g=0;g<64;g++)h.assertTrue(LowryPeople.lying(g)==floor.contains(g),"on the floor or not: "+g);
        h.succeed();
    }
    /** Eating, the six hold what they eat: Daniel a candy bar, the rest crackers; striking, a slat; sitting, nothing. */
    @GameTest(template="empty",batch="until_evening_scene_held")
    public static void whatIsHeld(GameTestHelper h){
        h.assertTrue(LowryPeople.held(LowryPeople.WALT,LowryPeople.EAT).is(LowryRegistry.CRACKERS.get()),"Walt, crackers");
        h.assertTrue(LowryPeople.held(LowryPeople.DANIEL,LowryPeople.EAT).is(LowryRegistry.CANDY.get()),"Daniel, a candy bar");
        h.assertTrue(LowryPeople.held(LowryPeople.RO,LowryPeople.SLAT).is(LowryRegistry.SLAT.get()),"Ro, a slat");
        h.assertTrue(LowryPeople.held(LowryPeople.RO,LowryPeople.SIT).isEmpty(),"sitting, nothing");
        h.assertTrue(LowryPeople.held(LowryPeople.RO,LowryPeople.CUT).isEmpty(),"a body, nothing");
        h.succeed();
    }
    /** A cut body of the six is drawn from its own sheet, which is in the mod's art; anyone else, or the six otherwise, as before. */
    @GameTest(template="empty",batch="until_evening_scene_cut_drawn")
    public static void theCutAreDrawnCut(GameTestHelper h){
        int odile=LowryPeople.FIRST+LowryPeople.ODILE;
        h.assertTrue("lowry_odile_cut".equals(LowryPeople.dressed(odile,LowryPeople.CUT,0)),"cut: "+LowryPeople.dressed(odile,LowryPeople.CUT,0));
        h.assertTrue("lowry_odile_thin".equals(LowryPeople.dressed(odile,LowryPeople.SIT,2)),"thin as before");
        h.assertTrue(LowryPeople.dressed(odile,LowryPeople.SIT,0)==null,"her own as before");
        h.assertTrue(LowryPeople.dressed(LowryPeople.FIRST+LowryPeople.RUDD,LowryPeople.CUT,0)==null,"none for Rudd");
        for(int w=LowryPeople.WALT;w<=LowryPeople.DANIEL;w++){
            var name=LowryPeople.dressed(LowryPeople.FIRST+w,LowryPeople.CUT,0);
            h.assertTrue(name!=null&&LowryPeople.class.getResource("/assets/the_oldest_house/textures/entity/literary_"+name+".png")!=null,"a sheet for "+name);
        }
        h.succeed();
    }
    /** A chair's slat burns in the camp's bin as anything else that will burn. */
    @GameTest(template="empty",batch="until_evening_scene_slat",timeoutTicks=4000)
    public static void aSlatBurns(GameTestHelper h){
        var f=UntilEveningTests.fixture(h);var c=new ServerPlayer[1];
        UntilEveningFireTests.toSeventeen(h,f,c,"scene_slat")
            .thenExecute(()->{var b=f.base(P);LowryFire.heat(b,0);
                UntilEveningFireTests.holding(c[0],new ItemStack(LowryRegistry.SLAT.get()));
                h.assertTrue(UntilEveningFireTests.use(f,c[0],UntilEveningFireTests.ours(f)),"burned");
                h.assertTrue(LowryFire.heat(b)==LowryCamp.HEAT_PER,"lit by it: "+LowryFire.heat(b));
                h.assertTrue(c[0].getMainHandItem().isEmpty(),"gone into the fire");})
            .thenSucceed();
    }
}
