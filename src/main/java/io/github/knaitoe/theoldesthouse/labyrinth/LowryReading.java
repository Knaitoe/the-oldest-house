package io.github.knaitoe.theoldesthouse.labyrinth;

import io.github.knaitoe.theoldesthouse.house.HouseWriting;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.component.DataComponents;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.CustomData;

/**
 * 0.4.798, Until Evening, the camp, part 9 (docs/design/plans/2026-12-07-until-evening-the-camp-part-9.md): reading.
 * <ul>
 * <li>The paperbacks: six on the break room's shelf, one of each {@link #TITLE}, and one in each other camp: Ada's hymns, Benny's
 * crosswords, a Corliss passenger's romance, and the western Lyle trades. Each has a name written inside its cover.</li>
 * <li>Walt's letter to his daughter ({@link #letter}): a part for each waking day, to day 17, the last his leave.</li>
 * <li>The passenger list on the office desk ({@link #list}): the dispatcher's pages, then every name off the four coaches, the dead
 * crossed off as they go.</li>
 * <li>What a reader read in a stay ({@link #read}): own {@code Read}, for the account.</li>
 * </ul>
 */
public final class LowryReading {
    private LowryReading(){}
    /** The six paperbacks, in the shelf's order. */
    public static final int WESTERN=0,NURSE=1,SPY=2,BIRDS=3,CROSSWORDS=4,HYMNS=5,TITLES=6;
    /** What a reader read in a stay, as bits of own {@code Read}; a paperback is {@link #book}. */
    public static final int LETTER=1,LIST=2,COUNT=4;
    public static int book(int title){return 8<<title;}
    /** A paperback's title, in its custom data. */
    static final String TITLE_KEY="LowryTitle";
    /** How many characters a page holds. */
    static final int PAGE=150;

    public static final String[] TITLE={"Dust at Little Bend","Night Ward","The Lisbon Courier","Birds of the Plains States",
        "Crosswords for the Road","Hymns for Travelers"};
    private static final String[] AUTHOR={"Wade Corrigan","Laurel Hayes","Martin Vail","A Pocket Guide","Puzzle Press","Collected"};
    /** Who wrote their name inside the shelf's copies: travelers who left them behind. */
    static final String[] SHELF={"Earl Pruitt","Dot Mercer","H. Lindqvist","R. Okafor","Jo Anne Kessler","The Church of the Open Door, Box 14"};
    /** Who wrote their name inside the camps' copies. */
    public static final String ADA_INSIDE="Ada Wren",BENNY_INSIDE="Benny",CORLISS_INSIDE="Peg Sorensen",LYLE_INSIDE="Lyle B.";

    private static final String[] TEXT={
        // The western.
        """
        Chapter Nine.

        The stage came into Little Bend an hour after dark, two days late, with one horse lame and the driver walking beside it.

        Cole Tanner stood on the hotel porch and counted the passengers down. Four. There had been six at Fort Ames.

        "Where are the others?" he asked. The driver did not look at him. "Snow in the pass," he said. "We waited as long as we could."

        Tanner went in and asked for coffee and did not drink it. Out in the street the wind came off the flats and put the lamps out one
        by one.
        """,
        // The nurse romance.
        """
        Chapter Four.

        Nurse Ellen Hart had worked nights at Mercy General for three winters, and she had never once been late.

        Tonight she was. The buses had stopped at Pine Street and she had walked the last mile in the snow, her cap in her coat pocket to
        keep it dry.

        Dr. Paul Avery was waiting at the desk on Ward Six. "Miss Hart," he said. "I had begun to think we'd lost you."

        "You'd have had to look harder than that," she said, and took the chart from his hand.

        He watched her go down the ward from bed to bed, and it was some time before he remembered what he had come for.
        """,
        // The spy story.
        """
        Chapter Twelve.

        The train stood at the frontier for six hours, and nobody told the passengers why.

        Harrow sat by the window with the case between his feet and read the same page of his newspaper until he knew it by heart.

        At midnight two men in long coats came down the corridor and looked at every face. They looked at his longer than the rest.

        "Papers." Harrow gave them. The man turned them over twice and handed them back. "You are a long way from home, Mr. Ellis."

        "Further every day," said Harrow, who was not Mr. Ellis, and went back to his newspaper.
        """,
        // The field guide.
        """
        SNOW BUNTING. Large flocks in open fields in winter, white wings flashing as they rise. Feeds on seeds blown clear of the snow.

        HORNED LARK. Walks; does not hop. Black mask and two small black horns. Found on bare ground and on roadsides the plows have cleared.

        ROUGH-LEGGED HAWK. A winter visitor from the north. Hovers over open fields, hunting mice under the snow. In pencil in the margin:
        one on the fence at the Lowry exit.

        COMMON RAVEN. Larger than a crow, with a wedge-shaped tail and a deep croak. Follows the highways for what dies on them.

        NORTHERN SHRIKE. A gray songbird that hunts like a hawk. Hangs what it catches on thorns and wire, and comes back to it when food is
        short.
        """,
        // The crosswords, half done in pen.
        """
        PUZZLE 31. ACROSS: 1. Long trip (7) JOURNEY. 5. Frozen rain (5) SLEET. 8. Place to wait (5) LOBBY. 9. Not on time (4) LATE.

        DOWN: 1. Carry-on (3) BAG. 2. Winter month, short (3) JAN. 3. What a ticket buys (4) FARE. 6. Not found (4) LOST.

        PUZZLE 32. ACROSS: 1. Seat on a coach (5) _____. 4. Warm thing to wear (4) COAT. 7. A little bite (6) MORSEL. 10. Plenty (6) ______.

        DOWN: 1. Keep for later (5) STORE. 2. Hunger, in a word (4) ____. 5. What the snow does (5) ______.

        PUZZLE 33. Not started. In pen, across the grid: 4 DAYS. Then, under it, crossed out: 7.
        """,
        // The hymns.
        """
        No. 12. FOR THOSE ON THE ROAD.
        Keep watch on all who travel late,
        On every road, at every gate;
        Where snow lies deep and fires burn low,
        Go with them all the way they go.

        No. 13. IN TIME OF WANT.
        When bread is short and nights are long,
        Give us the strength to keep from wrong;
        And if we cannot keep from wrong,
        Forgive us, and still make us strong.

        No. 14. AT EVENING.
        The day is gone, the light is gray,
        We have not traveled far today;
        Stay with us here until the dawn,
        And wake us when the night is gone.

        No. 15. FOR THE DEPARTED.
        We lay them down and say each name,
        And do not ask who was to blame;
        Receive them where the road runs clear,
        And keep their places while we're here.
        """
    };

    /** A paperback of {@code title}, with {@code inside} written inside its cover. */
    public static ItemStack paperback(int title,String inside){
        var s=new ItemStack(LowryRegistry.PAPERBACK.get());
        var pages=new ArrayList<Component>();
        pages.add(page(TITLE[title]+"\n"+AUTHOR[title]+"\n\nInside the cover, in pen: "+inside+(inside.endsWith(".")?"":".")));
        for(var t:split(TEXT[title]))pages.add(page(t));
        var book=HouseWriting.book(TITLE[title],AUTHOR[title],pages);
        s.set(DataComponents.WRITTEN_BOOK_CONTENT,book.get(DataComponents.WRITTEN_BOOK_CONTENT));
        s.set(DataComponents.CUSTOM_NAME,Component.literal(TITLE[title]));
        CustomData.update(DataComponents.CUSTOM_DATA,s,t->t.putInt(TITLE_KEY,title));
        return s;
    }
    /** A paperback's title, or -1 for none. */
    public static int title(ItemStack s){
        if(!s.is(LowryRegistry.PAPERBACK.get()))return -1;var d=s.get(DataComponents.CUSTOM_DATA);
        return d==null||!d.copyTag().contains(TITLE_KEY)?-1:d.copyTag().getInt(TITLE_KEY);
    }
    /** Who wrote their name inside the shelf's copy of {@code title}. */
    public static String shelfInside(int title){return SHELF[Math.max(0,Math.min(TITLES-1,title))];}
    /** The shelf's next paperback, {@code taken} gone already. */
    static ItemStack shelf(int taken){int t=Math.max(0,Math.min(TITLES-1,taken));return paperback(t,SHELF[t]);}

    // ------------------------------------------------------------------------------------------------ Walt's letter
    /** His daughter's name, at the head of the letter. */
    public static final String DAUGHTER="Annie";
    private static final String[] PARTS={
        "Dear Annie,\n\nI'm on my way to you. I meant to just turn up at the door, but I know I'd lose my nerve on the step, so here it is"
            +" in writing first.\n\nThe bus put us down tonight at a place called Lowry Transfer. The road is shut with snow. They say morning.",
        "Still here. There are six of us off the Ashby coach, and we have the chairs by the window. A woman named Odile writes down who has"
            +" what. I gave her my crackers for the box.",
        "Day four. Nobody tells us anything. The board says DELAYED. There is a boy here, Daniel, about the age you were when your mother"
            +" died. He asks me about my watch, and I let him wind it.",
        "Day seven, I think. Odile keeps the days better than I do. We eat twice a day, a little. The other camps keep to their corners. I"
            +" don't sleep much. I think about the porch at home.",
        "Day ten. Something happened here that I won't put in a letter. I have been trying to work out how I would tell you, and I can't."
            +" We are all thinner. I've stopped writing down the food.",
        "Day fourteen. I'm cold all the time now. I sit as near the fire as they let me.\n\nAnnie, I am sorry about the years we didn't"
            +" talk. That was my doing, not yours. I want it written down somewhere."
    };
    private static final String LAST="Day seventeen. I've told them that when I go, they can use me. I mean it. %s\n\nDon't let anybody"
        +" tell it to you as something it wasn't. Tell your boys their grandfather was warm at the end, even if he wasn't.\n\nI love you."
        +" I always did.\n\nDad";
    private static final String FOR_THE_BOY="I'm old and the boy isn't.",NO_BOY="I'm old, and somebody here ought to get home.";
    /** Where an unfinished letter breaks off, in its last part. */
    private static final String BROKEN="Day seventeen. I've told them that when I go, they can use me. I mean it.\n\nTell your boys their"
        +" grandfather was";

    /**
     * The letter as Walt has written it by board day index {@code day}: a part for each waking day so far (days 1 to 14), and on day 17 the
     * last, his leave. Not {@code finished} (nobody ever gave him anything to eat), the last part breaks off. With the boy gone it asks
     * nothing for him.
     */
    public static List<String> letter(int day,boolean finished,boolean boyGone){
        var out=new ArrayList<String>();int d=Math.max(0,Math.min(UntilEvening.BOARD.length-1,day));
        for(int i=0;i<=Math.min(d,PARTS.length-1);i++)out.add(PARTS[i]);
        if(d>=PARTS.length)out.add(finished?String.format(java.util.Locale.ROOT,LAST,boyGone?NO_BOY:FOR_THE_BOY):BROKEN);
        return out;
    }
    /** The letter's pages as a book. */
    public static ItemStack letterBook(List<String> parts){
        var pages=new ArrayList<Component>();for(var part:parts)for(var t:split(part))pages.add(page(t));
        return HouseWriting.book("Letter","Walt",pages);
    }

    // ------------------------------------------------------------------------------------------------ the passenger list
    /** The crowd's names, as the list has them (LowryPeople.CORLISS_A to GANNETT_D): nowhere else are they named, but for Ruth, whom Ada
     * and the others speak of. 0.4.826: she was down here under another name, and the last, the man killed in the night of day 17, under a
     * woman's. */
    static final String[] CROWD={"Harold Beck","June Ostrowski","Victor Dunn","Carla Mays","Dennis Ruiz","Arthur Combs","Sal Benedetto",
        "Ruth Fogle","Tom Kask","Louis Pratt"};
    /** Lonnie's line: he was put off at the kiosk. */
    static final String SET_DOWN=" - set down at the kiosk",WALKED=" - walked out";

    /** For tests: the list as it stands in the stay at {@code base}, or the dispatcher's pages alone with none running. */
    public static ItemStack list(MinecraftServer s,BlockPos base){var r=UntilEvening.run(base);return r==null?LowryTexts.source():list(s,r);}
    /** A hand on the office desk. In a stay the list is written as it stands now, not shown from the copy the house kept of the reader's
     * first look ({@code Original_Source}), and the stay keeps that it was read; outside one it opens as the house keeps it. {@code own}
     * is the record the caller saves. */
    static void openList(ServerPlayer p,CompoundTag own,BlockPos desk){
        var b=LiteraryVignettes.base(p,UntilEvening.PLACE);var r=b==null?null:UntilEvening.run(b);
        if(r!=null&&LiteraryVignettes.inside(p,UntilEvening.PLACE)){own.remove("Original_Source");own.putInt("Read",own.getInt("Read")|LIST);}
        LiteraryVignettes.open(p,UntilEvening.PLACE,own,"Source",r!=null?list(p.server,r):LowryTexts.source(),desk);
    }
    /** For tests: a hand on the office desk, with the reader's own record. */
    public static void openList(ServerPlayer p,BlockPos desk){
        var d=LabyrinthData.get(p.server);var own=LiteraryVignettes.personal(d,p.getUUID(),UntilEvening.PLACE);
        openList(p,own,desk);LiteraryVignettes.save(d,p.getUUID(),UntilEvening.PLACE,own);
    }
    /** The list as it stands in a stay: the dispatcher's pages, then the four coaches by camp, the dead struck through. */
    static ItemStack list(MinecraftServer s,UntilEvening.Run r){
        var pages=new ArrayList<Component>();
        var src=LowryTexts.source().get(DataComponents.WRITTEN_BOOK_CONTENT);
        if(src!=null)for(var p:src.pages())pages.add(p.raw());
        for(var camp:new LowryPeople.Camp[]{LowryPeople.Camp.ASHBY,LowryPeople.Camp.CORLISS,LowryPeople.Camp.SUMNER_FALLS,LowryPeople.Camp.GANNETT}){
            var lines=new ArrayList<Component>();
            for(int w=0;w<LowryPeople.CAST;w++){
                if(LowryPeople.camp(w)!=camp||w==LowryPeople.DRIVER||w==LowryPeople.CLERK||w==LowryPeople.LONNIE)continue;
                lines.add(name(w,r));
            }
            if(camp==LowryPeople.Camp.ASHBY)for(var id:r.roll){var n=LowryCount.name(s,id);if(n!=null)lines.add(Component.literal(n));}
            // The final review of 0.4.798: a reader gone dead from the stay stays on the list, struck through, as the camp's dead do.
            if(camp==LowryPeople.Camp.ASHBY)r.lost.forEach((id,n)->{if(!r.roll.contains(id))lines.add(Component.literal(n).withStyle(ChatFormatting.STRIKETHROUGH));});
            if(camp==LowryPeople.Camp.ASHBY)lines.add(Component.literal(LowryTexts.NAMES[LowryPeople.LONNIE]+SET_DOWN));
            pages.addAll(sheet("FROM "+LowryTexts.campName(camp).toUpperCase(java.util.Locale.ROOT),lines));
        }
        return HouseWriting.book("A passenger list","Lowry Transfer",pages);
    }
    /** One passenger's line: their name, struck through once they are dead. */
    static Component name(int w,UntilEvening.Run r){
        String n=w>=LowryPeople.CORLISS_A&&w<=LowryPeople.GANNETT_D?CROWD[w-LowryPeople.CORLISS_A]:LowryTexts.NAMES[w];
        // The man who walked out on the first day is not known to be dead; the list says where he went.
        if(w==LowryPeople.WALKER&&r.walked)return Component.literal(n+WALKED);
        MutableComponent c=Component.literal(n);
        return LowryDeaths.gone(r,w)?c.withStyle(ChatFormatting.STRIKETHROUGH):c;
    }
    /** A heading and its lines, ten to a page. */
    private static List<Component> sheet(String head,List<Component> lines){
        var out=new ArrayList<Component>();
        for(int i=0;i<Math.max(1,lines.size());i+=10){
            var page=Component.literal(head+(i>0?", CONT.":"")+"\n\n");
            for(int j=i;j<Math.min(lines.size(),i+10);j++){page.append(lines.get(j));page.append("\n");}
            out.add(page);
        }
        return out;
    }

    // ------------------------------------------------------------------------------------------------ reading
    /** A held paper read by a reader inside the stay: kept in own {@code Read}. Outside a stay, nothing is kept. */
    public static void read(ServerPlayer p,int bit){
        if(!LiteraryVignettes.inside(p,UntilEvening.PLACE))return;
        var d=LabyrinthData.get(p.server);var own=LiteraryVignettes.personal(d,p.getUUID(),UntilEvening.PLACE);
        if((own.getInt("Read")&bit)==bit)return;own.putInt("Read",own.getInt("Read")|bit);LiteraryVignettes.save(d,p.getUUID(),UntilEvening.PLACE,own);
    }
    /** What bit reading a held stack is: the letter, the count or a paperback's title; 0 for none. */
    static int bit(ItemStack s){
        if(s.is(LowryRegistry.LETTER.get()))return LETTER;
        if(s.is(LowryRegistry.COUNT.get()))return COUNT;
        int t=title(s);return t<0?0:book(t);
    }

    private static Component page(String text){return HouseWriting.page(HouseWriting.WritingStyle.PLAIN,text);}
    /** A text in pages of {@link #PAGE} characters, keeping its line breaks within a paragraph. */
    static List<String> split(String text){
        var out=new ArrayList<String>();
        for(var para:text.strip().split("\\n\\s*\\n")){
            String p=para.strip();
            // Verse keeps its lines; prose, which only its source wraps, runs on.
            if(p.lines().count()>1&&p.lines().allMatch(l->l.strip().length()<48)){out.add(p.lines().map(String::strip).reduce((a,b)->a+"\n"+b).orElse(""));continue;}
            out.addAll(LookoutTexts.pages(p.replaceAll("\\s*\\n\\s*"," "),PAGE));
        }
        return out;
    }
}
