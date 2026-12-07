package io.github.knaitoe.theoldesthouse.gametest;

import io.github.knaitoe.theoldesthouse.TheOldestHouse;
import io.github.knaitoe.theoldesthouse.house.*;
import java.util.*;
import net.minecraft.core.component.DataComponents;
import net.minecraft.gametest.framework.*;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.Style;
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

    /** Each run of a page's text with its font and ink: (font or "", color or -1, text with the child's letters made plain). */
    record Run(String font,int color,String text){}
    static List<Run> runs(Component page){
        var out=new ArrayList<Run>();
        page.visit((Style style,String text)->{out.add(new Run(style.getFont()==null||style.getFont().equals(Style.DEFAULT_FONT)?"":style.getFont().getPath(),
            style.getColor()==null?-1:style.getColor().getValue(),HouseWriting.plain(text)));return Optional.empty();},Style.EMPTY);
        return out;
    }
    static List<Component> pages(net.minecraft.world.item.ItemStack book){return book.get(DataComponents.WRITTEN_BOOK_CONTENT).pages().stream().map(p->p.raw()).toList();}
    static final Map<String,String> FACTS=Map.of("reader","Reader","companion","a companion","possession","a thing");
    static CorrespondenceTexts.Note note(HouseWriting.WritingStyle style,String text){return new CorrespondenceTexts.Note("TEST","A test","Unsigned",style,"",0,0,HouseMarginalia.Thread.ROOM,text);}

    /** A page can change hands mid-way: the pupil's writing, the teacher's red, the tag's print; the markers are not printed. */
    @GameTest(template="empty",batch="hall_notes_mixed")
    public static void aPageMixesItsHands(GameTestHelper h){
        var runs=pages(CorrespondenceTexts.book(note(HouseWriting.WritingStyle.CHILD,"[[CHILD]]my home [[REDPEN]]See me. [[PLAIN]]Case: open."),FACTS)).stream().flatMap(p->runs(p).stream()).toList();
        h.assertTrue(runs.stream().noneMatch(r->r.text().contains("[[")||r.text().contains("]]")),"no marker printed: "+runs);
        h.assertTrue(runs.stream().anyMatch(r->r.font().equals("child")&&r.text().contains("my home")),"the pupil's: "+runs);
        h.assertTrue(runs.stream().anyMatch(r->r.font().equals("redpen")&&r.color()==HouseWriting.RED_INK&&r.text().contains("See me.")),"the teacher's, in red: "+runs);
        h.assertTrue(runs.stream().anyMatch(r->r.font().isEmpty()&&r.color()==-1&&r.text().contains("Case: open.")),"print: "+runs);
        h.succeed();
    }
    /** The Solitary Hand runs down the middle of the page: each line set in by three wide spaces and no wider than 72 pixels, with
     * the blank line between steps kept. */
    @GameTest(template="empty",batch="hall_notes_column")
    public static void theSolitaryColumnIsNarrow(GameTestHelper h){
        var text="1. my eyes do not see. they send.\n\n2. what they send goes down two wires into a skull. it is dark inside a skull.\n\n"
            +"3. so this hall is drawn in the dark, by me, a little late.\n\n4. i have never once been out here.\n\nmore when i have checked.";
        var lines=new ArrayList<String>();
        for(var p:pages(CorrespondenceTexts.book(note(HouseWriting.WritingStyle.SOLITARY,text),FACTS)))lines.addAll(Arrays.asList(p.getString().split("\n",-1)));
        boolean blank=false;
        for(var line:lines){
            if(line.isBlank()){blank=true;continue;}
            h.assertTrue(line.startsWith("   ")&&!line.startsWith("    "),"set in by three spaces: '"+line+"'");
            int width=line.substring(3).codePoints().map(cp->CorrespondenceTexts.advance(HouseWriting.WritingStyle.SOLITARY,cp)).sum();
            h.assertTrue(width<=72,"narrow: "+width+" '"+line+"'");
        }
        h.assertTrue(blank,"a blank line between steps: "+lines);
        h.succeed();
    }
    /** Every note there was lays out exactly as before: the pages of the 108 originals and the 46 novel papers, fingerprinted. */
    static final int UNMARKED=204720487;
    @GameTest(template="empty",batch="hall_notes_unmarked")
    public static void anUnmarkedNoteIsUnchanged(GameTestHelper h){
        var all=new StringBuilder();var notes=new ArrayList<>(CorrespondenceTexts.originals());notes.addAll(NovelCorrespondence.all());
        for(var n:notes)for(var p:pages(CorrespondenceTexts.book(n,FACTS)))all.append(n.id()).append(':').append(Component.Serializer.toJson(p,h.getLevel().registryAccess())).append('\n');
        h.assertTrue(all.toString().hashCode()==UNMARKED,"the same pages: "+all.toString().hashCode()+" over "+notes.size());
        h.succeed();
    }
}
