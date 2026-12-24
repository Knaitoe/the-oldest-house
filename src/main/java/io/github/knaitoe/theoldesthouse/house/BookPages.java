package io.github.knaitoe.theoldesthouse.house;

import com.google.gson.JsonParser;
import java.io.IOException;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.ComponentContents;
import net.minecraft.network.chat.Style;
import net.minecraft.network.chat.contents.PlainTextContents;
import net.minecraft.resources.ResourceLocation;

/**
 * 0.4.580: prose cut into book pages that the game shows whole. A book's page is 114 pixels wide and fourteen lines high, and the game
 * draws nothing past the fourteenth line: text that runs longer is cut off there without a mark. The Witness account put each room on one
 * page whatever its length, so a room with much to say after it (what happened afterwards, who else was there) lost its end.
 *
 * <p>lines() counts the lines the game wraps a page's text to. split() fills each page with whole sentences, so that a page ends where a
 * sentence does, and breaks a sentence between words only when it is longer than a page by itself. A head (a room's title) stays over
 * the first of its text.
 *
 * <p>0.4.830: every letter is measured as wide as its hand draws it, to the pixel (data/correspondence/widths.json, by
 * tools/measure_book_widths.py; the client's font check holds it against the game), and lines are broken where the game breaks them. And
 * whole() does for any page of any paper what split() does for the account.
 */
public final class BookPages {
    private BookPages(){}
    /** A page's width in pixels and its height in lines, as the game's book screen wraps and draws it. */
    public static final int WIDTH=114,LINES=14;
    /** Written so by habit before a name, or as an initial: a full stop that ends no sentence. */
    private static final List<String> TITLES=List.of("Mr","Mrs","Ms","Dr","St","No");

    /** How far each letter moves the pen, by the name of the font it is drawn in. The game's own print stands in for whatever a hand has no letter for. */
    private static final Map<String,Map<Integer,Integer>> WIDTHS=widths();
    /** What nothing here knows is as wide as the widest letter the game's own print draws in a word of ours. */
    private static final int WIDEST=9;
    private static Map<String,Map<Integer,Integer>> widths(){
        try(var stream=BookPages.class.getResourceAsStream("/data/the_oldest_house/correspondence/widths.json")){
            if(stream==null)throw new IllegalStateException("Missing correspondence: widths");
            var fonts=new HashMap<String,Map<Integer,Integer>>();
            for(var font:JsonParser.parseReader(new InputStreamReader(stream,StandardCharsets.UTF_8)).getAsJsonObject().entrySet()){
                var letters=new HashMap<Integer,Integer>();
                for(var wide:font.getValue().getAsJsonObject().entrySet())wide.getValue().getAsString().codePoints().forEach(cp->letters.put(cp,Integer.valueOf(wide.getKey())));
                fonts.put(font.getKey(),letters);
            }
            fonts.values().forEach(letters->fonts.get("default").forEach(letters::putIfAbsent));
            return Map.copyOf(fonts);
        }catch(IOException e){throw new IllegalStateException("Cannot read correspondence: widths",e);}
    }
    /** Every font's letters and their widths, for the client's font check. */
    public static Map<String,Map<Integer,Integer>> measured(){return WIDTHS;}
    private static Map<Integer,Integer> font(ResourceLocation id){var print=WIDTHS.get("default");return id.getNamespace().equals("minecraft")?print:WIDTHS.getOrDefault(id.getPath(),print);}

    /** A page letter by letter, as the game draws it: each in its own hand, and as wide as that hand makes it. */
    private record Letters(String text,Style[] styles,int[] widths){
        static Letters of(Component page){
            var text=new StringBuilder();var styles=new ArrayList<Style>();
            page.visit((style,part)->{text.append(part);for(int i=0;i<part.length();i++)styles.add(style);return Optional.empty();},Style.EMPTY);
            var widths=new int[text.length()];
            for(int at=0;at<widths.length;){int cp=text.codePointAt(at);var style=styles.get(at);widths[at]=font(style.getFont()).getOrDefault(cp,WIDEST)+(style.isBold()?1:0);at+=Character.charCount(cp);}
            return new Letters(text.toString(),styles.toArray(Style[]::new),widths);
        }
        static Letters of(HouseWriting.WritingStyle style,String text){
            String written=style==HouseWriting.WritingStyle.CHILD?HouseWriting.childHand(text):text;var letters=font(style.font()==null?Style.DEFAULT_FONT:style.font());
            var widths=new int[written.length()];
            for(int at=0;at<widths.length;){int cp=written.codePointAt(at);widths[at]=letters.getOrDefault(cp,WIDEST);at+=Character.charCount(cp);}
            return new Letters(written,null,widths);
        }
        /**
         * The lines the game wraps these letters to: it ends a line at a line's end, or at the last space before the one that does not fit
         * any more, or, in a word wider than the page, before that letter.
         */
        int lines(int from,int to){
            int lines=0;
            for(int at=from;at<to;){
                lines++;int used=0,space=-1,next=to;
                for(int i=at;i<to;i++){
                    char c=text.charAt(i);if(c=='\n'){next=i+1;break;}
                    if(c==' ')space=i;
                    if(used>0&&used+widths[i]>WIDTH){next=space>=0?space+1:i;break;}
                    used+=widths[i];
                }
                at=next;
            }
            return lines;
        }
        int end(){int end=text.length();while(end>0&&Character.isWhitespace(text.charAt(end-1)))end--;return end;}
        private boolean fits(int from,int to){return lines(from,to)<=LINES;}
        /** A piece of the text without the spaces and the empty lines round it, or null where there is nothing else. */
        private int[] piece(int from,int to){
            while(from<to&&Character.isWhitespace(text.charAt(from)))from++;
            while(to>from&&Character.isWhitespace(text.charAt(to-1)))to--;
            return from<to?new int[]{from,to}:null;
        }
        /** What a page may end after: every line, and every sentence of a line. A sentence longer than a page is cut between its words. */
        private List<int[]> pieces(){
            var out=new ArrayList<int[]>();String read=HouseWriting.plain(text);int end=end();
            for(int line=0;line<end;){
                int stop=read.indexOf('\n',line);if(stop<0||stop>end)stop=end;
                int from=line;
                for(int to:ends(read.substring(line,stop))){
                    var piece=piece(from,line+to);from=line+to;
                    while(piece!=null&&!fits(piece[0],piece[1])){int full=full(piece[0],piece[1]);out.add(piece(piece[0],full));piece=piece(full,piece[1]);}
                    if(piece!=null)out.add(piece);
                }
                line=stop+1;
            }
            return out;
        }
        /** Where the last word ends that a page beginning here still shows, or the last letter of a word too long for any page. */
        private int full(int from,int to){
            int full=from;
            for(int at=from+1;at<=to;at++)if(at==to||text.charAt(at)==' '){if(!fits(from,at))break;full=at;}
            if(full==from)for(full=from+1;full<to&&fits(from,full+1);)full++;
            return full;
        }
        /** Whether a piece only leads in the next: words before a colon, or a heading with an empty line under it. */
        private boolean leads(int[] piece,int[] next){
            String read=HouseWriting.plain(text.substring(piece[0],piece[1]));
            return read.endsWith(":")||text.substring(piece[1],next[0]).chars().filter(c->c=='\n').count()>1&&read.equals(read.toUpperCase(java.util.Locale.ROOT));
        }
        /** A part of the page, every letter in the hand it was written in. */
        private Component part(int from,int to){
            var runs=new ArrayList<Component>();
            for(int at=from,next;at<to;at=next){
                for(next=at+1;next<to&&styles[next].equals(styles[at]);)next++;
                runs.add(Component.literal(text.substring(at,next)).withStyle(styles[at]));
            }
            if(runs.size()==1)return runs.getFirst();
            var out=Component.empty();runs.forEach(out::append);return out;
        }
    }
    /** Whether a page is all written out here. What only the reader's own game can spell (a key's name, a line in their language) is not measured by us. */
    private static boolean written(Component page){
        ComponentContents says=page.getContents();
        return says instanceof PlainTextContents&&page.getSiblings().stream().allMatch(BookPages::written);
    }
    /** The lines the game wraps this page's text to. A line break in the text ends a line; an empty line is a line. */
    public static int lines(HouseWriting.WritingStyle style,String text){var letters=Letters.of(style,text);return letters.lines(0,letters.end());}
    /** The lines the game wraps a page to, whatever hands it is written in. */
    public static int lines(Component page){var letters=Letters.of(page);return letters.lines(0,letters.end());}
    /**
     * The page, and on pages of their own after it whatever the game would have cut off at its foot. Each ends where a line or a sentence
     * does, a heading stays with what it heads, and every letter keeps its hand, its color and its crossing out. A page the game shows whole
     * is the same page.
     */
    public static List<Component> whole(Component page){
        var letters=Letters.of(page);
        if(letters.fits(0,letters.end())||!written(page))return List.of(page);
        // Each page by its first piece and the one after its last.
        var pieces=letters.pieces();var pages=new ArrayList<int[]>();
        for(int first=0;first<pieces.size();){
            int next=first+1;
            while(next<pieces.size()&&letters.fits(pieces.get(first)[0],pieces.get(next)[1]))next++;
            while(next<pieces.size()&&next-first>1&&letters.leads(pieces.get(next-1),pieces.get(next)))next--;
            pages.add(new int[]{first,next});first=next;
        }
        // A last page of a line or two takes the piece before it, as split() does, and whatever only leads in what it has taken.
        while(pages.size()>1){
            var last=pages.getLast();var before=pages.get(pages.size()-2);int from=before[1]-1,to=pieces.getLast()[1];
            if(from==before[0]||!letters.fits(pieces.get(from)[0],to))break;
            if(letters.lines(pieces.get(last[0])[0],to)>2&&!letters.leads(pieces.get(from),pieces.get(last[0])))break;
            before[1]--;last[0]--;
        }
        return pages.stream().map(at->letters.part(pieces.get(at[0])[0],pieces.get(at[1]-1)[1])).toList();
    }
    /** Whether the game shows a page of this text whole. */
    public static boolean fits(HouseWriting.WritingStyle style,String text){return lines(style,text)<=LINES;}

    /** A sentence, and what parts it from the one before it when both are on a page: a space, a line's end, or an empty line. */
    private record Unit(String text,String gap){}
    /**
     * A paragraph's sentences: each ends at a full stop, a question mark or an exclamation mark, with any closing quotation mark or bracket
     * after it. What follows in lower case carries the sentence on ("Is that all?" she said; I waited... and it came), so no page ends there.
     */
    public static List<String> sentences(String paragraph){
        var out=new ArrayList<String>();int from=0;
        for(int end:ends(paragraph)){out.add(paragraph.substring(from,end).strip());from=end;}
        return out;
    }
    /** Where each of a paragraph's sentences ends. */
    private static List<Integer> ends(String paragraph){
        var out=new ArrayList<Integer>();int from=0;
        for(int at=0;at<paragraph.length();at++){
            char c=paragraph.charAt(at);if(c!='.'&&c!='?'&&c!='!')continue;
            int end=at+1;while(end<paragraph.length()&&"\"'\u201d\u2019)]".indexOf(paragraph.charAt(end))>=0)end++;
            if(end<paragraph.length()&&paragraph.charAt(end)!=' ')continue;
            int next=end;while(next<paragraph.length()&&paragraph.charAt(next)==' ')next++;
            if(next<paragraph.length()&&Character.isLowerCase(paragraph.charAt(next)))continue;
            if(c=='.'){int word=at;while(word>from&&Character.isLetter(paragraph.charAt(word-1)))word--;String before=paragraph.substring(word,at);
                if(TITLES.contains(before)||before.length()==1&&Character.isUpperCase(before.charAt(0)))continue;}
            out.add(end);from=end;at=end-1;
        }
        if(from<paragraph.length()&&!paragraph.substring(from).isBlank())out.add(paragraph.length());
        return out;
    }
    private static String render(String head,List<Unit> page){
        var text=new StringBuilder(head.isEmpty()?"":head+"\n\n");
        for(int i=0;i<page.size();i++){if(i>0)text.append(page.get(i).gap());text.append(page.get(i).text());}
        return text.toString();
    }
    /**
     * The text in pages, each of which the game shows whole. The head, if there is one, stands over the first page's text with an empty
     * line under it. A line's end in the text, and an empty line between paragraphs, are kept where both sides of them are on one page.
     */
    public static List<String> split(HouseWriting.WritingStyle style,String head,String text){
        var units=new ArrayList<Unit>();String gap="\n";
        for(String line:text.strip().split("\n",-1)){
            String body=line.strip().replaceAll("[ \\t]+"," ");
            if(body.isEmpty()){gap="\n\n";continue;}
            boolean first=true;
            for(String sentence:sentences(body)){units.add(new Unit(sentence,first?gap:" "));first=false;}
            gap="\n";
        }
        var pages=new ArrayList<List<Unit>>();var page=new ArrayList<Unit>();
        for(int i=0;i<units.size();i++){
            var unit=units.get(i);String over=pages.isEmpty()?head:"";
            page.add(unit);
            if(fits(style,render(over,page)))continue;
            page.removeLast();
            if(!page.isEmpty()){pages.add(page);page=new ArrayList<>();i--;continue;}
            // A sentence longer than a page: as many of its words as the page holds, and the rest goes on as a sentence of its own.
            String[] words=unit.text().split(" ");int take=1;
            while(take<words.length&&fits(style,render(over,List.of(new Unit(String.join(" ",java.util.Arrays.copyOf(words,take+1)),unit.gap())))))take++;
            pages.add(new ArrayList<>(List.of(new Unit(String.join(" ",java.util.Arrays.copyOf(words,take)),unit.gap()))));
            if(take<words.length)units.set(i--,new Unit(String.join(" ",java.util.Arrays.copyOfRange(words,take,words.length))," "));
        }
        if(!page.isEmpty())pages.add(page);
        // A last page of a line or two takes the sentence before it, and the one before that, until it is more than two lines or the page
        // before it is down to one sentence.
        while(pages.size()>1){
            var last=pages.getLast();var before=pages.get(pages.size()-2);
            if(lines(style,render("",last))>2||before.size()<2)break;
            var moved=new ArrayList<Unit>();moved.add(before.getLast());moved.addAll(last);
            if(!fits(style,render("",moved)))break;
            before.removeLast();pages.set(pages.size()-1,moved);
        }
        var out=new ArrayList<String>();
        for(int i=0;i<pages.size();i++)out.add(render(i==0?head:"",pages.get(i)));
        if(out.isEmpty()&&!head.isEmpty())out.add(head);
        return List.copyOf(out);
    }
}
