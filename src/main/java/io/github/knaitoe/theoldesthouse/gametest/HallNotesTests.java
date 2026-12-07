package io.github.knaitoe.theoldesthouse.gametest;

import io.github.knaitoe.theoldesthouse.TheOldestHouse;
import io.github.knaitoe.theoldesthouse.house.*;
import java.util.List;
import net.minecraft.gametest.framework.*;
import net.neoforged.neoforge.gametest.*;

/**
 * 0.4.790, the owner's hallway notes (docs/superpowers/specs/2026-12-07-hallway-notes-design.md): The Solitary Hand, seven pages on a
 * sheet pinned to a bare hall wall, and six short stories among the hall papers, in ten new hands.
 */
@GameTestHolder(TheOldestHouse.MOD_ID)
@PrefixGameTestTemplate(false)
public final class HallNotesTests {
    static final List<HouseWriting.WritingStyle> NEW_HANDS=List.of(HouseWriting.WritingStyle.SOLITARY,HouseWriting.WritingStyle.FORMAL,
        HouseWriting.WritingStyle.REDPEN,HouseWriting.WritingStyle.CLERK,HouseWriting.WritingStyle.SIGNATURE,HouseWriting.WritingStyle.REPLY1,
        HouseWriting.WritingStyle.REPLY2,HouseWriting.WritingStyle.REPLY3,HouseWriting.WritingStyle.REPLY4,HouseWriting.WritingStyle.REPLY5);

    /** Each new hand is its own font, measured glyph by glyph; the Solitary Hand's letters stand a pixel apart, its words wider; the
     * teacher writes in red. */
    @GameTest(template="empty",batch="hall_notes_hands")
    public static void everyNewHandIsMeasured(GameTestHelper h){
        for(var style:NEW_HANDS){
            h.assertTrue(CorrespondenceTexts.advance(style,'a')<8,"measured, not the bound: "+style);
            h.assertTrue(style.font()!=null&&style.font().toString().equals(TheOldestHouse.MOD_ID+":"+style.name().toLowerCase(java.util.Locale.ROOT)),"its own font: "+style+" "+style.font());
        }
        h.assertTrue(CorrespondenceTexts.advance(HouseWriting.WritingStyle.SOLITARY,' ')==7,"a wide word gap: "+CorrespondenceTexts.advance(HouseWriting.WritingStyle.SOLITARY,' '));
        h.assertTrue(CorrespondenceTexts.advance(HouseWriting.WritingStyle.FORMAL,' ')==4,"the usual word gap elsewhere");
        h.assertTrue(CorrespondenceTexts.advance(HouseWriting.WritingStyle.SOLITARY,'o')==6,"a pixel apart: "+CorrespondenceTexts.advance(HouseWriting.WritingStyle.SOLITARY,'o'));
        var red=HouseWriting.page(HouseWriting.WritingStyle.REDPEN,"See me.");
        h.assertTrue(red.getStyle().getColor()!=null&&red.getStyle().getColor().getValue()==0xB3261E,"in red: "+red.getStyle().getColor());
        h.succeed();
    }
}
