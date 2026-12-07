package io.github.knaitoe.theoldesthouse.gametest;

import io.github.knaitoe.theoldesthouse.TheOldestHouse;
import io.github.knaitoe.theoldesthouse.house.*;
import io.github.knaitoe.theoldesthouse.labyrinth.LabyrinthPlace;
import java.util.*;
import net.minecraft.core.component.DataComponents;
import net.minecraft.gametest.framework.*;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.Style;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.ItemStack;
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
    /** A name a player chose is printed as written: a marker in it never changes the hand. */
    @GameTest(template="empty",batch="hall_notes_mixed")
    public static void aNameIsNeverAHand(GameTestHelper h){
        var name=CorrespondenceTexts.literal("[[REDPEN]]a red [[CLAW]]scarf");
        h.assertTrue(!name.contains("[[")&&name.contains("a red")&&name.contains("scarf"),"no marker left in a name: "+name);
        var runs=pages(CorrespondenceTexts.book(note(HouseWriting.WritingStyle.KAREN,"You left {possession} here."),Map.of("possession",name))).stream().flatMap(p->runs(p).stream()).toList();
        h.assertTrue(runs.stream().filter(r->!r.text().isBlank()).allMatch(r->r.font().equals("karen")),"one hand: "+runs);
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

    static String id(ItemStack book){return book.getOrDefault(DataComponents.CUSTOM_DATA,net.minecraft.world.item.component.CustomData.EMPTY).copyTag().getString("CorrespondenceId");}
    static String text(ItemStack book){return HouseWriting.plain(pages(book).stream().map(Component::getString).reduce("",(a,b)->a+"\n"+b)).replaceAll("\\s+"," ");}
    /** Everything a hand wrote on a book's pages, its lines joined. */
    static String hand(List<Run> runs,String font){return String.join(" ",runs.stream().filter(r->r.font().equals(font)&&!r.text().isBlank()).map(r->r.text().strip()).toList());}
    static List<Run> runs(ItemStack book){return pages(book).stream().flatMap(p->runs(p).stream()).toList();}
    /** Marks a reader's notes read, as if they had read them, and sets their count of readings. */
    static void read(MarginaliaTests.Fixture f,ServerPlayer p,Collection<String> ids,int count){
        var own=HouseCorrespondence.record(f.data(),p.getUUID());var read=own.getCompound("Read");
        for(var id:ids)read.putBoolean(id,true);own.put("Read",read);own.putInt("ReadCount",count);put(f,p,own);
    }
    static void put(MarginaliaTests.Fixture f,ServerPlayer p,CompoundTag own){var all=f.data().state(HouseCorrespondence.ID);all.put(p.getUUID().toString(),own);f.data().setState(HouseCorrespondence.ID,all);}
    static List<String> originals(){return HouseCorrespondence.catalogue().subList(0,HouseCorrespondence.ORIGINAL_COUNT).stream().map(CorrespondenceTexts.Note::id).toList();}

    private static MarginaliaTests.Fixture notices,solitary,positions;
    @AfterBatch(batch="hall_notes_notices") public static void cleanNotices(ServerLevel l){if(notices!=null){notices.close();notices=null;}}
    @AfterBatch(batch="hall_notes_solitary_papers") public static void cleanSolitary(ServerLevel l){if(solitary!=null){solitary.close();solitary=null;}}
    @AfterBatch(batch="hall_notes_positions") public static void cleanPositions(ServerLevel l){if(positions!=null){positions.close();positions=null;}}

    /** The notices are separate papers, read in order, one to a hall: the next waits for the reader's next crossing. */
    @GameTest(template="empty",batch="hall_notes_notices",timeoutTicks=100)
    public static void theNoticesComeInOrderOnePerHall(GameTestHelper h){
        notices=new MarginaliaTests.Fixture(h,711000,false);var f=notices;var p=f.player();
        h.runAfterDelay(8,()->{
            read(f,p,originals(),1);
            var first=f.open(p,HouseMarginalia.Thread.HOUSEKEEPING);var book=first.book().copy();
            h.assertTrue(id(book).equals("HN_N14"),"the first notice: "+id(book));
            h.assertTrue(text(book).contains("NOTICE TO RESIDENTS")&&text(book).contains("No. 14.")&&text(book).contains("No workmen have been engaged.")&&text(book).strip().endsWith("The Management"),"headed and signed: "+text(book));
            f.end(p,first);p.closeContainer();
            h.assertTrue(HouseCorrespondence.record(f.data(),p.getUUID()).getCompound("Read").getBoolean("HN_N14"),"read to the end");
            var again=f.open(p,HouseMarginalia.Thread.CALLS);h.assertTrue(!id(again.book()).equals("HN_N15"),"not two notices in one hall: "+id(again.book()));p.closeContainer();
            HouseCorrespondence.crossed(p);
            var next=f.open(p,HouseMarginalia.Thread.ROOM);h.assertTrue(id(next.book()).equals("HN_N15"),"the next notice in the next hall: "+id(next.book()));p.closeContainer();
            h.succeed();
        });
    }
    /** The insurer's letters are print, and each is signed by hand. */
    @GameTest(template="empty",batch="hall_notes_letters")
    public static void theLettersAreSignedInInk(GameTestHelper h){
        var runs=runs(CorrespondenceTexts.book(CorrespondenceTexts.find("HN_C1"),FACTS));
        h.assertTrue(runs.stream().anyMatch(r->r.font().isEmpty()&&r.text().contains("Dear Sir,")),"print: "+runs);
        h.assertTrue(text(CorrespondenceTexts.book(CorrespondenceTexts.find("HN_C1"),FACTS)).contains("Yours faithfully,")&&runs.stream().anyMatch(r->r.font().isEmpty()&&r.text().contains("faithfully,")),"closed in print: "+runs);
        var signed=String.join(" ",runs.stream().filter(r->r.font().equals("signature")).map(r->r.text().strip()).toList());
        h.assertTrue(signed.equals("for the Claims Department"),"signed: "+signed);
        for(int n=1;n<=4;n++){var note=CorrespondenceTexts.find("HN_C"+n);
            h.assertTrue(note.chain().equals("HN_CLAIMS")&&note.installment()==n-1&&note.surface()==HouseMarginalia.Thread.CALLS&&note.text().startsWith("Dear Sir,"),"the letters in order: "+n);}
        h.succeed();
    }
    /** The paper, the myth, the exercise book and the card are each one paper, found whole. */
    @GameTest(template="empty",batch="hall_notes_wholes")
    public static void theWholesAreFoundWhole(GameTestHelper h){
        for(var id:List.of("HN_PAPER","HN_BOOK","HN_MYTH","HN_CARD"))h.assertTrue(CorrespondenceTexts.find(id).chain().isEmpty(),"whole: "+id);
        var exercise=CorrespondenceTexts.book(CorrespondenceTexts.find("HN_BOOK"),FACTS);
        var leaves=pages(exercise).stream().map(p->HouseWriting.plain(p.getString()).replaceAll("\\s+"," ")).toList();
        int returned=0,house=0;while(returned<leaves.size()&&!leaves.get(returned).contains("Returned to owner:"))returned++;while(house<leaves.size()&&!leaves.get(house).startsWith("My House"))house++;
        h.assertTrue(leaves.get(0).startsWith("EVIDENCE")&&returned<house&&house<leaves.size()&&!leaves.get(returned).contains("My House"),"the tag, inside the front cover, comes first, and the first piece starts a fresh page: "+leaves);
        for(var piece:List.of("What I Did At The Weekend","My Family","When I Grow Up"))h.assertTrue(leaves.stream().anyMatch(l->l.startsWith(piece)),"each piece starts a page: "+piece);
        var runs=runs(exercise);
        h.assertTrue(hand(runs,"clerk").contains("one school exercise book.")&&hand(runs,"clerk").contains("open."),"the tag's fields, filled in by hand: "+hand(runs,"clerk"));
        for(var piece:List.of("My House","What I Did At The Weekend","My Family","When I Grow Up"))
            h.assertTrue(hand(runs,"child").contains(piece),"the pupil's piece: "+piece);
        h.assertTrue(text(exercise).contains("the window is on the rong side")&&text(exercise).contains("the sealing is for small people"),"the pupil's spelling is kept");
        for(var red:List.of("Lovely imagination!","Good describing words.","I rang home."))
            h.assertTrue(hand(runs,"redpen").contains(red)&&runs.stream().filter(r->r.font().equals("redpen")&&!r.text().isBlank()).allMatch(r->r.color()==HouseWriting.RED_INK||r.text().strip().equalsIgnoreCase("house")),"the teacher, in red: "+red);
        int last=0;for(int i=0;i<runs.size();i++)if(runs.get(i).text().contains("When I"))last=i;
        h.assertTrue(last>0&&runs.subList(last,runs.size()).stream().noneMatch(r->r.color()==HouseWriting.RED_INK),"no red on the last piece: "+runs.subList(last,runs.size()));
        h.assertTrue(!text(exercise).contains("There is no red")&&!text(exercise).contains("In red:")&&!text(exercise).contains("Stapled"),"what describes the page is not written on it");
        var card=runs(CorrespondenceTexts.book(CorrespondenceTexts.find("HN_CARD"),FACTS));
        for(int n=1;n<=5;n++){var hand="reply"+n;h.assertTrue(card.stream().anyMatch(r->r.font().equals(hand)&&r.text().contains("Applied for")),"a reply: "+hand);}
        h.assertTrue(card.getFirst().font().equals("claw")&&card.getFirst().text().contains("FOUND."),"the card's own lettering first: "+card.getFirst());
        int reply=0;for(int i=0;i<card.size();i++)if(card.get(i).font().startsWith("reply"))reply=i;
        var after=card.subList(reply+1,card.size());
        h.assertTrue(card.get(reply).font().equals("reply5")&&card.get(reply).text().strip().endsWith("I will"),"the fifth reply breaks off: "+card.get(reply));
        h.assertTrue(after.stream().allMatch(r->r.font().equals("claw")||r.text().isBlank())&&hand(after,"claw").startsWith("FOUND. One right glove.")&&hand(after,"claw").endsWith("Owners may apply."),"it ends on the second FOUND., in claw: "+after);
        h.assertTrue(card.stream().noneMatch(r->r.text().contains("hand:")||r.text().contains("stops there")),"what describes the card is not written on it");
        var myth=runs(CorrespondenceTexts.book(CorrespondenceTexts.find("HN_MYTH"),FACTS));
        h.assertTrue(myth.stream().filter(r->!r.text().isBlank()).allMatch(r->r.font().equals("formal"))&&hand(myth,"formal").startsWith("The Man Who Counted"),"the myth, in its formal hand: "+myth);
        var paper=text(CorrespondenceTexts.book(CorrespondenceTexts.find("HN_PAPER"),FACTS));
        h.assertTrue(paper.contains("Non-Conservation of Corridor Length")&&paper.contains("he is in the low millions."),"the paper, whole: "+paper);
        h.succeed();
    }
    /** A Solitary page is never a paper's own choice: with none dealt, a reader who has read everything else is never shown one. */
    @GameTest(template="empty",batch="hall_notes_solitary_papers",timeoutTicks=100)
    public static void theSolitaryPagesComeOnlyWhenDealt(GameTestHelper h){
        solitary=new MarginaliaTests.Fixture(h,713000,false);var f=solitary;var p=f.player();
        h.runAfterDelay(8,()->{
            h.assertTrue(!HouseCorrespondence.available(p,"HN_SOL1"),"not among the papers' notes");
            var others=HouseCorrespondence.catalogue().stream().map(CorrespondenceTexts.Note::id).filter(id->!id.startsWith("HN_SOL")).toList();
            read(f,p,others,others.size());
            // A reader who has read a page found earlier, and an ordinary note: a paper with nothing new shows them a note again, never the page.
            var own=HouseCorrespondence.record(f.data(),p.getUUID());var books=new CompoundTag();
            for(var id:List.of("A01","HN_SOL1"))books.put(id,CorrespondenceTexts.book(CorrespondenceTexts.find(id),FACTS).save(p.registryAccess()));
            own.put("Books",books);own.putInt("Cursor",124);put(f,p,own);
            for(var thread:HouseMarginalia.Thread.values()){
                var menu=f.open(p,thread);h.assertTrue(!id(menu.book()).startsWith("HN_SOL")&&!menu.book().isEmpty(),"no Solitary page on a paper: "+id(menu.book()));p.closeContainer();
                HouseCorrespondence.crossed(p);
            }
            h.succeed();
        });
    }
    /** Old saves: the first 125 positions and the 45 novel papers are where they were, and the cursor still points at the same note. */
    @GameTest(template="empty",batch="hall_notes_positions",timeoutTicks=100)
    public static void theOldPositionsKeepTheirMeaning(GameTestHelper h){
        var all=HouseCorrespondence.catalogue();
        h.assertTrue(HouseCorrespondence.ORIGINAL_COUNT==125&&all.size()==125+45+23,"the runs: "+HouseCorrespondence.ORIGINAL_COUNT+" "+all.size());
        h.assertTrue(all.get(0).id().equals("A01")&&all.get(107).id().equals("S11"),"the originals: "+all.get(0).id()+" "+all.get(107).id());
        h.assertTrue(all.get(108).id().equals("R_housekeeping_0")&&all.get(124).id().equals("R_poems_4"),"the legacy chapters: "+all.get(108).id()+" "+all.get(124).id());
        h.assertTrue(all.get(125).id().equals("HOL_Z01")&&all.get(169).id().equals("HOL_P07"),"the novel papers: "+all.get(125).id()+" "+all.get(169).id());
        h.assertTrue(all.get(170).id().startsWith("HN_")&&all.getLast().id().equals("HN_SOL7"),"the hall notes after them: "+all.get(170).id()+" "+all.getLast().id());
        positions=new MarginaliaTests.Fixture(h,715000,false);var f=positions;var p=f.player();
        h.runAfterDelay(8,()->{
            var own=HouseCorrespondence.record(f.data(),p.getUUID());own.putInt("Cursor",7);put(f,p,own);
            var menu=f.open(p,HouseMarginalia.Thread.POEMS);h.assertTrue(id(menu.book()).equals("H01"),"the cursor's own original: "+id(menu.book()));p.closeContainer();
            h.succeed();
        });
    }

    // The Solitary Hand: seven pages, dealt one at a time on the side rooms' papers in ordinary halls.
    private static final Map<String,MarginaliaTests.Fixture> HALLS=new HashMap<>();
    static MarginaliaTests.Fixture fixture(GameTestHelper h,String batch,int coordinate){var f=new MarginaliaTests.Fixture(h,coordinate,false);HALLS.put(batch,f);return f;}
    static void clean(String batch){var f=HALLS.remove(batch);if(f!=null)f.close();}
    @AfterBatch(batch="hall_notes_sol_dealt") public static void cleanDealt(ServerLevel l){clean("hall_notes_sol_dealt");}
    @AfterBatch(batch="hall_notes_sol_missed") public static void cleanMissed(ServerLevel l){clean("hall_notes_sol_missed");}
    @AfterBatch(batch="hall_notes_sol_two") public static void cleanTwo(ServerLevel l){clean("hall_notes_sol_two");}
    @AfterBatch(batch="hall_notes_sol_taken") public static void cleanTaken(ServerLevel l){clean("hall_notes_sol_taken");}
    @AfterBatch(batch="hall_notes_sol_last") public static void cleanLast(ServerLevel l){clean("hall_notes_sol_last");}
    @AfterBatch(batch="hall_notes_sol_place") public static void cleanPlace(ServerLevel l){clean("hall_notes_sol_place");}
    static CompoundTag own(MarginaliaTests.Fixture f,ServerPlayer p){return HouseCorrespondence.record(f.data(),p.getUUID());}
    static void next(MarginaliaTests.Fixture f,ServerPlayer p,int page){var own=own(f,p);var next=own.getCompound("Next");next.putInt(HallNotes.SOLITARY,page);own.put("Next",next);put(f,p,own);}
    /** Arrives in ordinary halls until a page is dealt; how many it took. */
    static int dealt(MarginaliaTests.Fixture f,ServerPlayer p){
        int arrivals=0;while(arrivals<10&&!SolitaryHand.due(own(f,p))){HouseExperience.arrived(p,arrivals%2==0?LabyrinthPlace.STRAIGHT_HALL:LabyrinthPlace.CROSS_HALL);arrivals++;}
        return arrivals;
    }

    /** Each ordinary hall is counted; by the fourth the page is certain, and it is on the papers of that hall. Read, it restarts the
     * count, and the next waits for another hall. */
    @GameTest(template="empty",batch="hall_notes_sol_dealt",timeoutTicks=100)
    public static void aPageIsDealtByTheFourthHall(GameTestHelper h){
        var f=fixture(h,"hall_notes_sol_dealt",721000);var p=f.player();
        h.runAfterDelay(8,()->{
            int arrivals=0;
            while(!SolitaryHand.due(own(f,p))&&arrivals<SolitaryHand.CERTAIN){HouseExperience.arrived(p,LabyrinthPlace.STRAIGHT_HALL);arrivals++;
                h.assertTrue(own(f,p).getInt("SolitaryWaited")==arrivals,"each hall counted: "+own(f,p).getInt("SolitaryWaited"));}
            h.assertTrue(SolitaryHand.due(own(f,p)),"certain by the fourth hall: "+arrivals);
            var menu=f.open(p,HouseMarginalia.Thread.ROOM);h.assertTrue(id(menu.book()).equals("HN_SOL1"),"page one, on a paper: "+id(menu.book()));
            h.assertTrue(menu.book().get(DataComponents.WRITTEN_BOOK_CONTENT).title().raw().equals("a page")&&menu.book().get(DataComponents.WRITTEN_BOOK_CONTENT).author().equals("Unsigned"),"a page, unsigned");
            f.end(p,menu);p.closeContainer();
            var own=own(f,p);
            h.assertTrue(own.getCompound("Next").getInt(HallNotes.SOLITARY)==1&&own.getInt("SolitaryWaited")==0&&own.getString("SolitaryPlace").equals(LabyrinthPlace.STRAIGHT_HALL.id()),"read: the count restarts "+own);
            var again=f.open(p,HouseMarginalia.Thread.CALLS);h.assertTrue(!id(again.book()).startsWith("HN_SOL"),"one page a crossing: "+id(again.book()));p.closeContainer();
            HouseExperience.arrived(p,LabyrinthPlace.BENT_HALL);
            h.assertTrue(own(f,p).getInt("SolitaryWaited")==1&&SolitaryHand.page(own(f,p)).id().equals("HN_SOL2"),"page two is owed, and the count starts again at one");
            h.succeed();
        });
    }
    /** A page dealt and not read waits: the next hall still owes it, and the count goes on. */
    @GameTest(template="empty",batch="hall_notes_sol_missed",timeoutTicks=100)
    public static void aMissedPageWaits(GameTestHelper h){
        var f=fixture(h,"hall_notes_sol_missed",722000);var p=f.player();
        h.runAfterDelay(8,()->{
            int arrivals=dealt(f,p);h.assertTrue(arrivals<=SolitaryHand.CERTAIN,"dealt: "+arrivals);
            // The next hall, unread: still page one, and the count goes on rather than starting again.
            HouseExperience.arrived(p,LabyrinthPlace.BENT_HALL);var own=own(f,p);
            h.assertTrue(own.getInt("SolitaryWaited")==arrivals+1&&SolitaryHand.owed(own)&&SolitaryHand.page(own).id().equals("HN_SOL1"),"still page one, still counting: "+own.getInt("SolitaryWaited"));
            int more=0;while(!SolitaryHand.due(own(f,p))&&more<SolitaryHand.CERTAIN){HouseExperience.arrived(p,more%2==0?LabyrinthPlace.STRAIGHT_HALL:LabyrinthPlace.CROSS_HALL);more++;}
            h.assertTrue(SolitaryHand.due(own(f,p))&&own(f,p).getInt("SolitaryWaited")<=Math.max(SolitaryHand.CERTAIN,arrivals+1),"dealt again, certain once the count is four: "+own(f,p).getInt("SolitaryWaited"));
            var menu=f.open(p,HouseMarginalia.Thread.HOUSEKEEPING);h.assertTrue(id(menu.book()).equals("HN_SOL1"),"found later: "+id(menu.book()));p.closeContainer();
            h.succeed();
        });
    }
    /** Two readers at one paper: each reads their own page, and neither one's reading moves the other's place in the chain. */
    @GameTest(template="empty",batch="hall_notes_sol_two",timeoutTicks=100)
    public static void twoReadersReadTheirOwnPages(GameTestHelper h){
        var f=fixture(h,"hall_notes_sol_two",723000);var a=f.player();var b=f.player();
        h.runAfterDelay(8,()->{
            next(f,a,2);
            h.assertTrue(dealt(f,a)<=SolitaryHand.CERTAIN&&dealt(f,b)<=SolitaryHand.CERTAIN,"both dealt");
            var first=f.open(a,HouseMarginalia.Thread.ROOM);h.assertTrue(id(first.book()).equals("HN_SOL3"),"A's page three: "+id(first.book()));f.end(a,first);a.closeContainer();
            h.assertTrue(own(f,b).getCompound("Next").getInt(HallNotes.SOLITARY)==0,"A's reading leaves B where they were");
            var second=f.open(b,HouseMarginalia.Thread.ROOM);h.assertTrue(id(second.book()).equals("HN_SOL1"),"B's page one, off the same paper: "+id(second.book()));f.end(b,second);b.closeContainer();
            h.assertTrue(own(f,a).getCompound("Next").getInt(HallNotes.SOLITARY)==3&&own(f,b).getCompound("Next").getInt(HallNotes.SOLITARY)==1,"each their own");
            h.succeed();
        });
    }
    /** A page can be taken, like the other hall notes. */
    @GameTest(template="empty",batch="hall_notes_sol_taken",timeoutTicks=100)
    public static void aPageCanBeTaken(GameTestHelper h){
        var f=fixture(h,"hall_notes_sol_taken",724000);var p=f.player();
        h.runAfterDelay(8,()->{
            dealt(f,p);var menu=f.open(p,HouseMarginalia.Thread.POEMS);h.assertTrue(id(menu.book()).equals("HN_SOL1")&&menu.clickMenuButton(p,3),"taken");p.closeContainer();
            h.assertTrue(p.getInventory().items.stream().anyMatch(s->id(s).equals("HN_SOL1"))&&own(f,p).getCompound("Taken").getBoolean("HN_SOL1"),"in the reader's hands");
            h.succeed();
        });
    }
    /** After page seven nothing more is owed or dealt, and the last page says so. */
    @GameTest(template="empty",batch="hall_notes_sol_last",timeoutTicks=100)
    public static void pageSevenIsTheLast(GameTestHelper h){
        var f=fixture(h,"hall_notes_sol_last",725000);var p=f.player();
        h.runAfterDelay(8,()->{
            next(f,p,7);
            for(int i=0;i<6;i++)HouseExperience.arrived(p,LabyrinthPlace.STRAIGHT_HALL);
            h.assertTrue(!SolitaryHand.owed(own(f,p))&&!SolitaryHand.due(own(f,p))&&own(f,p).getInt("SolitaryWaited")==0,"nothing owed, nothing counted");
            var menu=f.open(p,HouseMarginalia.Thread.ROOM);h.assertTrue(!id(menu.book()).startsWith("HN_SOL"),"no page: "+id(menu.book()));p.closeContainer();
            h.assertTrue(CorrespondenceTexts.find("HN_SOL7").text().endsWith("you can stop looking for the next one.")&&CorrespondenceTexts.find("HN_SOL8")==null,"the last page, and no eighth");
            h.succeed();
        });
    }
    /** Only ordinary halls count, and the next page is never dealt in the hall where the last was read. */
    @GameTest(template="empty",batch="hall_notes_sol_place",timeoutTicks=100)
    public static void notInTheHallOfTheLastPage(GameTestHelper h){
        var f=fixture(h,"hall_notes_sol_place",726000);var p=f.player();
        h.runAfterDelay(8,()->{
            for(var place:List.of(LabyrinthPlace.JUNCTION,LabyrinthPlace.QUIET_ROOM))HouseExperience.arrived(p,place);
            h.assertTrue(own(f,p).getInt("SolitaryWaited")==0,"the junction and the quiet room are not counted");
            var own=own(f,p);own.putString("SolitaryPlace",LabyrinthPlace.STRAIGHT_HALL.id());put(f,p,own);
            for(int i=0;i<8;i++){HouseExperience.arrived(p,LabyrinthPlace.STRAIGHT_HALL);h.assertTrue(!SolitaryHand.due(own(f,p)),"never where the last was read");}
            HouseExperience.arrived(p,LabyrinthPlace.BENT_HALL);h.assertTrue(SolitaryHand.due(own(f,p)),"certain in another hall");
            h.succeed();
        });
    }
}
