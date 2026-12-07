package io.github.knaitoe.theoldesthouse.house;

import com.google.gson.*;
import java.io.*;
import java.nio.charset.StandardCharsets;
import java.util.*;

/**
 * 0.4.790, the owner's hallway notes: six short stories found among the hall papers, and The Solitary Hand, whose seven pages are
 * dealt to a reader one at a time on the papers of an ordinary hall's side rooms (see {@link SolitaryHand} and
 * docs/superpowers/specs/2026-12-07-hallway-notes-design.md).
 */
public final class HallNotes {
    public static final String SOLITARY="HN_SOLITARY";
    /** The hands that would tell a reader who wrote a note. */
    private static final Set<HouseWriting.WritingStyle> NAMED=EnumSet.of(HouseWriting.WritingStyle.WILL,HouseWriting.WritingStyle.KAREN,
        HouseWriting.WritingStyle.ZAMPANO,HouseWriting.WritingStyle.PELAFINA,HouseWriting.WritingStyle.JOHNNY);
    private static final List<CorrespondenceTexts.Note> NOTES=load();
    private HallNotes(){}
    private static List<CorrespondenceTexts.Note> load(){
        var all=new ArrayList<CorrespondenceTexts.Note>();
        try(var stream=HallNotes.class.getResourceAsStream("/data/the_oldest_house/correspondence/hall_notes.json")){
            if(stream==null)throw new IllegalStateException("Missing hall notes");
            for(var entry:JsonParser.parseReader(new InputStreamReader(stream,StandardCharsets.UTF_8)).getAsJsonArray()){
                var n=entry.getAsJsonObject();all.add(new CorrespondenceTexts.Note(n.get("id").getAsString(),n.get("title").getAsString(),n.get("author").getAsString(),
                        HouseWriting.WritingStyle.valueOf(n.get("style").getAsString()),n.get("chain").getAsString(),n.get("installment").getAsInt(),n.get("depth").getAsInt(),
                        HouseMarginalia.Thread.valueOf(n.get("surface").getAsString()),n.get("text").getAsString()));
            }
        }catch(IOException e){throw new IllegalStateException("Cannot read hall notes",e);}
        if(all.size()!=23||all.stream().map(CorrespondenceTexts.Note::id).distinct().count()!=23||!all.stream().allMatch(n->contains(n.id())))
            throw new IllegalStateException("The hall notes must be 23 distinct HN_ notes");
        var chains=new LinkedHashMap<String,List<Integer>>();
        for(var n:all){
            if(!n.chain().isEmpty())chains.computeIfAbsent(n.chain(),c->new ArrayList<>()).add(n.installment());
            if(NAMED.contains(n.style())||NAMED.stream().anyMatch(s->n.text().contains("[["+s.name()+"]]")))throw new IllegalStateException("A named hand in "+n.id());
        }
        for(var chain:chains.entrySet())for(int i=0;i<chain.getValue().size();i++)
            if(chain.getValue().get(i)!=i)throw new IllegalStateException("Chain "+chain.getKey()+" is out of order");
        return List.copyOf(all);
    }
    /** All 23, in the json's order: the six stories, then the Solitary Hand. */
    public static List<CorrespondenceTexts.Note> all(){return NOTES;}
    /** The six stories' 16 papers, which the hall papers choose among. */
    public static List<CorrespondenceTexts.Note> stories(){return NOTES.stream().filter(n->!n.chain().equals(SOLITARY)).toList();}
    /** The Solitary Hand's seven pages, in order. */
    public static List<CorrespondenceTexts.Note> solitary(){return NOTES.stream().filter(n->n.chain().equals(SOLITARY)).toList();}
    public static boolean contains(String id){return id.startsWith("HN_");}
}
