package io.github.knaitoe.theoldesthouse.house;

import com.google.gson.*;
import java.io.*;
import java.nio.charset.StandardCharsets;
import java.util.*;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;

/** Authored prose, with native book pages and stable writer hands. No player state lives here. */
public final class CorrespondenceTexts {
    public record Note(String id, String title, String author, HouseWriting.WritingStyle style,
                       String chain, int installment, int depth, HouseMarginalia.Thread surface, String text) {}
    /** A glyph, whether it is struck out, and the hand it is written in (0.4.790: a page may change hands). */
    private record Glyph(int codePoint, boolean erased, HouseWriting.WritingStyle hand) {}
    /** 0.4.790: a form feed in a note's text ends the page, so the next part starts a fresh one. */
    private static final List<Glyph> PAGE_BREAK=List.of(new Glyph('\f',false,HouseWriting.WritingStyle.PLAIN));
    private static final List<Note> NOTES = loadNotes();
    private static final JsonObject ADVANCES = resource("advances").getAsJsonObject();
    private CorrespondenceTexts() {}

    private static JsonElement resource(String name) {
        try (var stream = CorrespondenceTexts.class.getResourceAsStream("/data/the_oldest_house/correspondence/"+name+".json")) {
            if (stream == null) throw new IllegalStateException("Missing correspondence: "+name);
            return JsonParser.parseReader(new InputStreamReader(stream, StandardCharsets.UTF_8));
        } catch (IOException e) { throw new IllegalStateException("Cannot read correspondence: "+name,e); }
    }
    private static List<Note> loadNotes() {
        var result = new ArrayList<Note>();
        for (var entry : resource("letters").getAsJsonArray()) {
            var n = entry.getAsJsonObject();
            result.add(new Note(n.get("id").getAsString(),n.get("title").getAsString(),n.get("author").getAsString(),
                    HouseWriting.WritingStyle.valueOf(n.get("style").getAsString()),n.get("chain").getAsString(),
                    n.get("installment").getAsInt(),n.get("depth").getAsInt(),
                    HouseMarginalia.Thread.valueOf(n.get("surface").getAsString()),n.get("text").getAsString()));
        }
        if (result.size()!=108 || result.stream().map(Note::id).distinct().count()!=108)
            throw new IllegalStateException("The approved correspondence must contain 108 distinct notes");
        return List.copyOf(result);
    }
    public static List<Note> originals() { return NOTES; }
    public static List<Note> all() {
        var all=new ArrayList<>(NOTES);all.addAll(NovelCorrespondence.all());all.addAll(HallNotes.all());return List.copyOf(all);
    }
    public static Note find(String id) { return all().stream().filter(n->n.id().equals(id)).findFirst().orElse(null); }
    public static ItemStack book(Note note, Map<String,String> facts) {
        String text=note.text();
        for (var fact:facts.entrySet()) text=text.replace("{"+fact.getKey()+"}",fact.getValue());
        if (text.contains("{reader}") || text.contains("{possession}") || text.contains("{companion}"))
            throw new IllegalArgumentException("Missing actual personal fact for "+note.id());
        return HouseWriting.book(note.title(),note.author(),pages(note.style(),text,NovelCorrespondence.contains(note.id()),HallNotes.contains(note.id())));
    }
    /** How far a glyph advances the pen in a hand's font: never less than the font's own, so text measured with it is never cut. */
    public static int advance(HouseWriting.WritingStyle style,int cp) {
        var table=ADVANCES.getAsJsonObject(style.name());
        String glyph=new String(Character.toChars(cp));
        // Unknown Unicode and the one plain-font memo use a conservative native glyph bound.
        return table!=null&&table.has(glyph)?table.get(glyph).getAsInt():cp==' '?4:cp<128?8:16;
    }
    /** 0.4.790: the game's own print at its own widths, rounded up where a glyph is in doubt (most letters 6, i and the stops 2, l 3,
     * t and f 5, a space 4), for the hallway notes' print; a page's text is 100 of the book's 114 pixels, so the rounding never spills.
     * The older notes keep the 8 bound they were laid out with. */
    public static int print(int cp){
        if(cp==' ')return 4;
        if(cp>=128)return 16;
        if("!,.:;i|'".indexOf(cp)>=0)return 2;
        if("l`".indexOf(cp)>=0)return 3;
        if("I[]\"".indexOf(cp)>=0)return 4;
        if("tfk<>(){}*".indexOf(cp)>=0)return 5;
        return cp=='@'||cp=='~'?7:6;
    }
    /** 0.4.790: how wide a hand's lines run, and what each line is set in by: the Solitary Hand runs down the middle of the page. */
    public static int column(HouseWriting.WritingStyle style){return style==HouseWriting.WritingStyle.SOLITARY?72:100;}
    public static String indent(HouseWriting.WritingStyle style){return style==HouseWriting.WritingStyle.SOLITARY?"   ":"";}
    /** 0.4.790: {@code [[NAME]]}, a hand by its {@link HouseWriting.WritingStyle} name, changes the hand until the next; null if none
     * starts at {@code offset}. */
    private static HouseWriting.WritingStyle marker(String text,int offset){
        if(!text.startsWith("[[",offset))return null;
        int end=text.indexOf("]]",offset+2);if(end<0)return null;
        try{return HouseWriting.WritingStyle.valueOf(text.substring(offset+2,end));}catch(IllegalArgumentException e){return null;}
    }
    private static List<Component> pages(HouseWriting.WritingStyle style,String text,boolean source,boolean print) {
        java.util.function.ToIntBiFunction<HouseWriting.WritingStyle,Integer> advance=(hand,cp)->print&&hand==HouseWriting.WritingStyle.PLAIN?print(cp):advance(hand,cp);
        var glyphs=new ArrayList<Glyph>();boolean erased=false;var hand=style;
        for(int offset=0;offset<text.length();) {
            if(text.startsWith("~~",offset)){erased=!erased;offset+=2;continue;}
            var next=marker(text,offset);if(next!=null){hand=next;offset=text.indexOf("]]",offset)+2;continue;}
            int cp=text.codePointAt(offset);offset+=Character.charCount(cp);glyphs.add(new Glyph(cp,erased,hand));
        }
        int limit=column(style);var indent=indent(style);
        var lines=new ArrayList<List<Glyph>>();var line=new ArrayList<Glyph>();int width=0;
        for(int at=0;at<glyphs.size();) {
            var g=glyphs.get(at);
            if(g.codePoint()=='\n'){lines.add(List.copyOf(line));line.clear();width=0;at++;continue;}
            if(g.codePoint()=='\f'){trim(line);if(!line.isEmpty())lines.add(List.copyOf(line));lines.add(PAGE_BREAK);line.clear();width=0;at++;continue;}
            if(g.codePoint()==' '){
                // A source separator must become either a space or a line break. Dropping it
                // near the width limit can join dots, short words or cipher initials.
                // Retain the old authored pagination path; already saved books are immutable.
                int space=advance.applyAsInt(g.hand(),(int)' ');
                if(source&&!line.isEmpty()&&width+space>limit){trim(line);lines.add(List.copyOf(line));line.clear();width=0;}
                if(!line.isEmpty()&&width+space<=limit){line.add(g);width+=space;}at++;continue;
            }
            int end=at,wordWidth=0;
            while(end<glyphs.size()&&glyphs.get(end).codePoint()!=' '&&glyphs.get(end).codePoint()!='\n'&&glyphs.get(end).codePoint()!='\f'){
                var w=glyphs.get(end++);wordWidth+=advance.applyAsInt(w.hand(),w.codePoint());
            }
            if(!line.isEmpty()&&width+wordWidth>limit){trim(line);lines.add(List.copyOf(line));line.clear();width=0;}
            while(at<end){g=glyphs.get(at++);int size=advance.applyAsInt(g.hand(),g.codePoint());
                if(width+size>limit&&!line.isEmpty()){lines.add(List.copyOf(line));line.clear();width=0;}
                line.add(g);width+=size;
            }
        }
        trim(line);if(!line.isEmpty())lines.add(List.copyOf(line));
        var pages=new ArrayList<Component>();
        for(int start=0;start<lines.size();) {
            while(start<lines.size()&&(lines.get(start).isEmpty()||lines.get(start)==PAGE_BREAK))start++;
            if(start==lines.size())break;
            int end=start;while(end<lines.size()&&end<start+12&&lines.get(end)!=PAGE_BREAK)end++;
            int next=end;
            while(end>start&&lines.get(end-1).isEmpty())end--;
            var page=Component.empty();
            for(int row=start;row<end;row++) {
                if(row>start)page.append(HouseWriting.page(style,"\n"));
                if(!indent.isEmpty()&&!lines.get(row).isEmpty())page.append(HouseWriting.page(style,indent));
                var buffer=new StringBuilder();boolean strike=false;var run=style;
                for(var glyph:lines.get(row)) {
                    if((glyph.erased()!=strike||glyph.hand()!=run)&&!buffer.isEmpty()){append(page,run,buffer.toString(),strike);buffer.setLength(0);}
                    strike=glyph.erased();run=glyph.hand();buffer.appendCodePoint(glyph.codePoint());
                }
                if(!buffer.isEmpty())append(page,run,buffer.toString(),strike);
            }
            pages.add(page);start=next;
        }
        return List.copyOf(pages);
    }
    private static void trim(ArrayList<Glyph> line){while(!line.isEmpty()&&line.getLast().codePoint()==' ')line.removeLast();}
    private static void append(net.minecraft.network.chat.MutableComponent page,HouseWriting.WritingStyle style,String text,boolean erased){
        page.append(HouseWriting.page(style,text).copy().withStyle(s->s.withStrikethrough(erased)));
    }
    /** Player-chosen names are displayed as literal text; never interpret them as markup. */
    public static String literal(String input) {
        var out=new StringBuilder();input.codePoints().filter(cp->!Character.isISOControl(cp)&&cp!='~'&&cp!='{'&&cp!='}')
                .limit(48).forEach(out::appendCodePoint);
        // 0.4.790: nor as a change of hand.
        var text=out.toString();while(text.contains("[["))text=text.replace("[[","[");
        return text.isEmpty()?"an unnamed belonging":text;
    }
}
