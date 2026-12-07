package io.github.knaitoe.theoldesthouse.gametest;

import io.github.knaitoe.theoldesthouse.TheOldestHouse;
import io.github.knaitoe.theoldesthouse.labyrinth.*;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;

/**
 * 0.4.800, the owner's playtest notes that are not Truant's, Kept's or the kitchen's: the dark drop with no bottom to see, and the Red
 * Death mask worn.
 */
@GameTestHolder(TheOldestHouse.MOD_ID+"_exploration") @PrefixGameTestTemplate(false)
public final class PlaytestNotesTests {
    private PlaytestNotesTests(){}
    private static ItemStack masque(MasqueBlock.Kind kind){return StoryPieces.stackOf(LiteraryRegistry.MASQUE.get().defaultBlockState().setValue(MasqueBlock.KIND,kind));}

    /** "The user shouldn't be able to see the bottom on this map": the dark closes in nearer than the drop's floor is from the walkway,
     * and not so near that the walkway itself goes dark. */
    @GameTest(template="empty",batch="playtest_notes")
    public static void theDropHasNoBottomToSee(GameTestHelper h){
        h.assertTrue(DarkHalls.EDGE_SIGHT<-(DarkHalls.EDGE_DROP-1),"the floor of the drop is past the dark: "+DarkHalls.EDGE_SIGHT+" against "+(-(DarkHalls.EDGE_DROP-1)));
        h.assertTrue(DarkHalls.EDGE_SIGHT>=8&&DarkHalls.EDGE_NEAR<DarkHalls.EDGE_SIGHT,"the walkway ahead is seen: "+DarkHalls.EDGE_SIGHT);
        h.succeed();
    }

    /** "The Red Death mask, make it wearable": it goes on the head, from the hand or by the inventory, and nothing else of the Masque does. */
    @GameTest(template="empty",batch="playtest_notes")
    public static void theMaskIsWorn(GameTestHelper h){
        var p=NativeTestPlayers.survival(h,"masked_reader");
        try{
            var mask=masque(MasqueBlock.Kind.MASK);
            h.assertTrue(PieceItem.mask(mask),"the mask is known for one");
            h.assertTrue(p.getEquipmentSlotForItem(mask)==EquipmentSlot.HEAD,"it belongs on the head");
            var clock=masque(MasqueBlock.Kind.CLOCK_FACE);
            h.assertTrue(!PieceItem.mask(clock)&&p.getEquipmentSlotForItem(clock)!=EquipmentSlot.HEAD,"the clock's face does not");
            p.setItemInHand(InteractionHand.MAIN_HAND,mask.copy());
            var used=p.getMainHandItem().use(p.serverLevel(),p,InteractionHand.MAIN_HAND);
            h.assertTrue(used.getResult().consumesAction()&&PieceItem.mask(p.getItemBySlot(EquipmentSlot.HEAD)),"used from the hand, it is put on: "+p.getItemBySlot(EquipmentSlot.HEAD));
            h.assertTrue(p.getMainHandItem().isEmpty(),"and is no longer in the hand");
        }finally{NativeTestPlayers.remove(p);}
        h.succeed();
    }

    /** "Try to make those 'blinding' rooms truly dazzling/blinding": looking into an open cell from the hall takes the whole of a reader's
     * sight, and more the nearer and straighter; a shut door lets only a thread out; looking away, none; inside a cell, all of it. */
    @GameTest(template="empty",batch="playtest_notes")
    public static void theCellsBlind(GameTestHelper h){
        int east=1;var eye=new net.minecraft.world.phys.Vec3(10,1.62,-79.5);var at=new net.minecraft.world.phys.Vec3(1,0,0);
        h.assertTrue(KeptSite.CELL_DOORS[east].getX()>0&&KeptSite.CELL_DOORS[east].getZ()==-80,"the first east cell");
        double open=KeptSite.glare(eye,at,east,true),far=KeptSite.glare(new net.minecraft.world.phys.Vec3(0,1.62,-79.5),at,east,true);
        h.assertTrue(open>=.95,"looked straight into, near, an open cell takes the whole of sight: "+open);
        h.assertTrue(far>0&&far<open,"from further off, less: "+far);
        h.assertTrue(KeptSite.glare(eye,at.scale(-1),east,true)==0,"looking away, none");
        double shut=KeptSite.glare(new net.minecraft.world.phys.Vec3(13,1.62,-79.5),at,east,false);
        h.assertTrue(shut>0&&shut<.2,"a shut door, a thread round its edge: "+shut);
        h.assertTrue(KeptSite.glare(new net.minecraft.world.phys.Vec3(-10,1.62,-79.5),at,east,true)<open,"from across the hall, less");
        h.assertTrue(KeptSite.inCell(new net.minecraft.world.phys.Vec3(19,1.62,-79.5)),"inside a cell is inside the glare");
        h.succeed();
    }
}
