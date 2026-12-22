package io.github.knaitoe.theoldesthouse.labyrinth;

import io.github.knaitoe.theoldesthouse.house.HouseWriting;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.Tag;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;

/** 0.4.807, the Repair Visit (RepairVisit, docs/REPAIR_VISIT_0_4_807.md): the job sheet, the resident's words, the house's answers, the account. */
public final class RepairTexts {
    private RepairTexts(){}
    /** The door's line in the House: plain, and nothing in it names where the door goes. */
    public static final String HINT="Somebody is expecting you. The job sheet is on the mat.";

    /** The first paper: the job sheet on the mat inside the front door, as if it came through the letterbox ahead of the reader. */
    public static ItemStack source(){
        return HouseWriting.book("A job sheet","The office",List.of(HouseWriting.page(HouseWriting.WritingStyle.PLAIN,
            "JOB SHEET\n\nAddress: 31 Weir Terrace\nTenant in after five.\n\nJob: water through the kitchen ceiling.\nPriority: today.\n\nAccess: front door.")));
    }

    // ------------------------------------------------------------------------------------------------ the resident
    public static final String WELCOME="Oh, thank goodness. Come in, come in.",HELPER="Oh, and you've brought your helper. Come in, come in.",
        MESS="Sorry about the mess.",SORRY="Sorry about all this.",THE_CHAIR="They move a chair out of your way and put a towel in your hands.";
    /** Talking to them: the evening, the neighbors, the weather. Never the water. */
    public static final List<String> TALK=List.of(
        "It's turned cold, hasn't it. They said frost tonight.",
        "The last one they sent went straight out the back. I never saw what for.",
        "Next door have had their kitchen done. Eight months of drilling.",
        "I was going to do a crumble after. I don't know now.",
        "The bins go Thursday. Or they used to.",
        "She at number nine walks that dog at all hours.",
        "It was lovely this morning. You wouldn't think it now.",
        "You'll stay and have something. There's plenty.",
        "My sister's coming at the weekend, if the roads are all right.",
        "They've had the road up again at the top. Gas, they said.",
        "I like it when it's dark early. I don't know why.");
    public static String talk(int n){return TALK.get(Math.floorMod(n,TALK.size()));}
    /** RV-05: what they say to themselves about their own house, now and then, while they straighten the table. Ordinary irritation,
     * never the water's cause and never the House. */
    public static final List<String> BEATS_HOUSE=List.of(
        "That paper's lifting by the door again. I only did it in the spring.",
        "I keep meaning to get that wallpaper seen to.",
        "Who leaves a fork like that. Me, I suppose."),
      BEATS_WET=List.of(
        "These napkins are wet through. I only put them out.",
        "Look at that. The good tablecloth.",
        "I'll have to put the napkins on the radiator."),
      BEATS_DINNER=List.of(
        "It'll be stone cold before I sit down to it.",
        "I'd only just got the plates warm.",
        "It was nicer where it was. Never mind.");
    public static final String STRAIGHTEN="They straighten the cloth and set the knife and fork square.";
    /** The n-th beat for how the evening is going: the napkins once there is water and it is still coming, dinner once it has been
     * moved, and every third one the house itself. */
    public static String beat(int n,int water,boolean off,int dinner){
        boolean wet=water>=1&&!off,moved=dinner>=1;int k=Math.floorMod(n,3),i=Math.floorMod(n/3,3);
        if(k==2||(!wet&&!moved))return BEATS_HOUSE.get(Math.floorMod(n,BEATS_HOUSE.size()));
        if(wet&&moved)return (k==0?BEATS_WET:BEATS_DINNER).get(i);
        return (wet?BEATS_WET:BEATS_DINNER).get(i);
    }

    // ------------------------------------------------------------------------------------------------ the house
    public static final String TAP_OFF="You turn the tap off. The basin stops filling.",TAP_IS_OFF="The tap is off. The basin is full to the brim and still.",
        TAP_DRY="The tap is off. Nothing comes when you try it.",
        SKIRTING="A skirting board, painted over many times.",SKIRTING_OFF="You pull the skirting board away. Behind it, a pipe with a split in it, spitting water.",
        SPLIT="The split spits water at your hand. You'd need something to wrap it in.",WRAPPED="You wrap the towel round the split, tight, and tuck the end under. The pipe stops spitting.",
        WRAPPED_CLOTH="You wrap it round the split, tight, and tuck the end under. The pipe stops spitting.",
        ANOTHER_TOWEL="They find you another towel from the drawer.",HERE_TOWEL="Here. There's another.",NO_MORE_TOWELS="That's the last of the towels, I'm afraid. Anything will do, a bit of rug.",PAST="Sorry, can I just get past?",
        WRAPPED_DONE="The towel round the pipe is soaked through. It holds.",WRAPPED_DONE_CLOTH="The cloth round the pipe is soaked through. It holds.",
        RUNNER="The runner at the top of the stairs.",LIFTED="You lift the runner and the board under it. A pipe runs under the landing, with a stop valve on it.",
        SEIZED="The valve won't turn. It's seized.",FREED="You hit the valve with the heel of your hand. It gives, and turns.",VALVE_DONE="The valve is turned.",
        CEILING="The ceiling.",BULGE="The ceiling bulges down, heavy and soft. You can't reach it with your hand.",BURST="You push up into the bulge. It bursts.",
        BURST_DONE="Wet plaster hangs down. The wood behind it shows.",
        BROOM="You take the broom.",STOPCOCK_TURN="It moves a little, groaning.",STOPCOCK_OFF="The stopcock turns the last of the way.",STOPCOCK_IS_OFF="It is off.",
        STOPCOCK_DRY="The stopcock, stiff with old paint.",DINNER="Dinner. Two places laid.",PAN="A pan on the table, under the drip, filling.",
        STICKS="The door sticks in its frame.",SLIP="Your feet go from under you on the wet treads.",WRING="Overhead, through the floor, water patters into a bucket.",
        STAND="The hall stand.",BACK_GATE="The back gate.";
    /** With the water off, sitting down to dinner where it was laid last. */
    public static final String EAT="There. Eat it while it's warm.",SAT="You sit down to it. It is still warm.",ATE="You've had yours.";
    /** The things of the house that are not the repairs. */
    public static final String SINK="The tap runs hard.",SINK_THIN="The tap coughs, then runs thin.",SINK_OFF="Nothing comes from the tap.",
        STOVE="The stove, still warm.",DRESSER="Folded sheets in the drawers. Everything in its place.",BED="The bed is made, tight at the corners.",
        HOOKS="Coats on the hooks, still damp from the walk home.",HOOK_TOWEL="A towel hangs among the coats. You take it.",BIN="The bin. The lid is down tight.";

    public static String table(int stage){return (stage&2)!=0?PAN:(stage&1)!=0?DINNER:"The kitchen table.";}

    // ------------------------------------------------------------------------------------------------ the account
    /** The repairs as the account names them, each by its key. */
    static String repair(String key,boolean mine,String who){
        String i=mine?"I":who;
        return switch(key){
            case "tap"->i+" turned off the tap in the bathroom. Then the water came through the bedroom wall.";
            case "pipe"->i+" pulled the skirting off and wrapped the split pipe in the towel. Then the water came down the stairs under the carpet.";
            case "pipe_cloth"->i+" pulled the skirting off and wrapped the split pipe in a bit of cloth. Then the water came down the stairs under the carpet.";
            case "valve"->i+" lifted the board at the top of the stairs and hit the stop valve until it turned. Then the front room ceiling began to come down.";
            case "ceiling"->i+" put something long up through the front room ceiling, and the front room flooded to the ankle. Then it came through the landing ceiling.";
            default->"";
        };
    }
    static String dinner(int at,boolean ate){
        return switch(at){
            case 1->"Dinner was last served in the front room, on the low table.";
            case 2->"Dinner was last served on the landing, on a tray.";
            case 3->"Dinner was last served in the front bedroom, on the bed.";
            default->"Dinner was last served in the kitchen.";
        }+" A place was laid for me."+(ate?" I sat down to it and ate.":"");
    }
    /** The towel wrung overhead, as far as this reader stayed in the house to hear it. */
    static String wrung(int heard){
        return switch(heard){
            case 0->"";
            case 1->" Then, overhead, through the floor, someone wrung out a towel.";
            case 2->" Then, overhead, through the floor, someone wrung out a towel, twice.";
            default->" Then, overhead, through the floor, someone wrung out a towel, twice, and then once more.";
        };
    }
    public static ItemStack account(String name,CompoundTag own){
        var out=new ArrayList<String>();
        out.add(own.getBoolean("Helper")?"I went to a row house about water through a kitchen ceiling. The tenant had the repair person already, and took me for the helper."
            :"I went to a row house about water through a kitchen ceiling. The tenant took me for the repair person.");
        var repairs=own.getList("Repairs",Tag.TAG_STRING);
        if(repairs.isEmpty())out.add("Nothing in the house was mended.");
        else{var sb=new StringBuilder();
            for(int i=0;i<repairs.size();i++){String[] e=repairs.getString(i).split("\\|",2);String who=e.length>1?e[1]:"";
                if(sb.length()>0)sb.append(' ');sb.append(repair(e[0],who.equals(name),who));}
            out.add(sb.toString());}
        if(own.getString("Outcome").equals("turned_it_off_at_the_main")){
            String turner=own.getString("Turner");
            out.add((turner.equals(name)?"I":turner)+" went down the coal hole and along under the floor to the stopcock under the front step, and turned it off. The water stopped everywhere at once."+wrung(own.getInt("Wrung")));
        }else out.add("I left by the front door with the water still running.");
        out.add(dinner(own.getInt("Dinner"),own.getBoolean("Ate")));
        return HouseWriting.book(LiteraryTexts.accountTitle(LabyrinthPlace.REPAIR_VISIT),name,pages(out));
    }
    private static List<Component> pages(List<String> texts){var out=new ArrayList<Component>();for(String text:texts)for(String p:LookoutTexts.pages(text,150))out.add(HouseWriting.page(HouseWriting.WritingStyle.PLAIN,p));return out;}
}
