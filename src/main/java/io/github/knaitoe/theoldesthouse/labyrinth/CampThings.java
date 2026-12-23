package io.github.knaitoe.theoldesthouse.labyrinth;

import io.github.knaitoe.theoldesthouse.labyrinth.CampFittingBlock.Kind;
import java.util.*;
import javax.annotation.Nullable;
import net.minecraft.core.*;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.*;
import net.minecraft.sounds.*;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.level.block.*;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.DoubleBlockHalf;

import static io.github.knaitoe.theoldesthouse.labyrinth.CampFittingBlock.*;

/**
 * 0.4.828 (docs/CAMP_BLOOD_CABINS_0_4_828.md): what a hand does with the camp's gear, and what the director does about it.
 * <p>
 * Readers open trunks, light lamps, work the stoves, the taps and the small radio, turn the buddy board's tags and the chore wheel,
 * serve the ping-pong ball off the end of its table, and look at the rest. All of that stands in the one camp its readers share; the letters and journals are each reader's own copies.
 * <p>
 * He keeps the last session's day still. Whatever he finds open, lit or running in a cabin he walks through he goes to and puts right
 * with his own hand before he goes on, so a lid left up holds him for a moment, the lamps go out one by one behind him, and the ball
 * is back on its table. The radio
 * and a running tap he hears from farther off, and leaves his rounds for: once for each reader, as with the mess hall's bell. A man on
 * somebody's track stops for none of it.
 */
public final class CampThings {
    private static final LabyrinthPlace PLACE=LabyrinthPlace.CAMP_BLOOD;
    /** How many blocks off he hears the small radio, and the wash trough's tap; how long either keeps him from his rounds. */
    public static final int RADIO_HEARD=48,TAP_HEARD=24,LURE=600;
    /** How near he comes to a thing, how long his hand is at it, how long he tries to get to one, and how long he then lets it be. */
    private static final double REACH=2.2;
    private static final int HAND=12,TRY=200,LEAVE=400;
    /** How long a shut door holds him: his hand on the latch. */
    public static final int LATCH=15;
    /** The names on the chore wheel, by its notch. */
    private static final String[] CHORES={"FLAG","TABLES","SWEEPING","FIREWOOD","LATRINE","REST"};
    private static final int[] ROWS={-26,-57,-83};
    private CampThings(){}

    /** Which cabin this cell of the camp is in, 0 to 5 as they are numbered from the gate, west row first; -1 for none. */
    public static int cabin(BlockPos rel){if(rel.getY()<0||rel.getY()>4)return -1;
        for(int row=0;row<2;row++)for(int i=0;i<3;i++)if(Math.abs(rel.getX()-(row==0?-20:20))<=8&&Math.abs(rel.getZ()-ROWS[i])<=6)return row*3+i;return -1;}
    /** The cell of a trunk: at the foot of the bunk in this column, in the north row (side -1) or the south. */
    private static BlockPos trunk(int cabin,int u,int side){return new BlockPos(cabin<3?-20+u:20-u,0,ROWS[cabin%3]+side*4);}
    /** The one trunk of each cabin that has a letter home in it. */
    private static final List<BlockPos> LETTERS=List.of(trunk(0,7,-1),trunk(1,-4,-1),trunk(2,4,1),trunk(3,7,1),trunk(4,-4,1),trunk(5,4,1));
    /** What is in the others. */
    private static final Map<BlockPos,String> TRUNKS=Map.ofEntries(
            Map.entry(trunk(0,-7,-1),"Sweaters, sunburn cream, a roll of film nobody has sent off. A whistle on a lace."),
            Map.entry(trunk(0,4,-1),"Comics, a harmonica, half a bag of pretzels."),
            Map.entry(trunk(0,5,-1),"A yo-yo, a magnifying glass, a leaf with a hole burned through it."),
            Map.entry(trunk(0,-7,1),"Swim things rolled in a towel. They're still wet."),
            Map.entry(trunk(0,-5,1),"A scrapbook. Ticket stubs, a gum wrapper, a page left for August."),
            Map.entry(trunk(0,-4,1),"Shirts with name tapes, folded the way somebody's mother folds."),
            Map.entry(trunk(0,4,1),"A jar of pennies, a slingshot, a library book due in June."),
            Map.entry(trunk(0,5,1),"A pillowcase of laundry, and a dime taped to a card with a telephone number."),
            Map.entry(trunk(0,7,1),"Writing paper and a roll of stamps. The top sheet says Dear Mom and stops."),
            Map.entry(trunk(1,-7,-1),"Two towels, goggles, a bottle of ear drops."),
            Map.entry(trunk(1,-5,-1),"Swim fins. One has a name in it and the other has somebody else's."),
            Map.entry(trunk(1,4,-1),"A length of rope, worn soft. Somebody has been practicing one knot."),
            Map.entry(trunk(1,5,-1),"A diving mask, its strap mended with tape."),
            Map.entry(trunk(1,7,-1),"A swimming badge still in its envelope, with a needle and thread."),
            Map.entry(trunk(1,-7,1),"A raincoat, a jar of sand, a snail shell in a sock."),
            Map.entry(trunk(1,-5,1),"Fishing line wound on a stick. The hook is in a cork."),
            Map.entry(trunk(1,-4,1),"A swimsuit, dried in the shape it was dropped in."),
            Map.entry(trunk(1,4,1),"A deck of cards that has been in the lake. It dried in one piece."),
            Map.entry(trunk(1,5,1),"A beach towel, folded so the hole doesn't show."),
            Map.entry(trunk(1,7,1),"A trophy wrapped in a T-shirt. Second place."),
            Map.entry(trunk(2,-7,-1),"A checklist taped inside the lid. Every line is ticked but BLANKET."),
            Map.entry(trunk(2,-5,-1),"Shirts, with every button done up."),
            Map.entry(trunk(2,-4,-1),"Everything folded in thirds, with a ruler on top."),
            Map.entry(trunk(2,4,-1),"Socks, rolled, smallest to largest."),
            Map.entry(trunk(2,5,-1),"Shoe polish, two brushes, a rag folded in quarters."),
            Map.entry(trunk(2,7,-1),"Under the shirts, half a sandwich in a napkin. It has gone gray."),
            Map.entry(trunk(2,5,1),"A comb, a hand mirror, a bar of soap with its wrapper put back on."),
            Map.entry(trunk(2,7,1),"Folded blankets, and nothing underneath them."),
            Map.entry(trunk(2,-7,1),"A flashlight, four bus timetables, a pencil sharpened at both ends."),
            Map.entry(trunk(3,4,-1),"Felt, glue, a jar of dolls' eyes, all looking up."),
            Map.entry(trunk(3,5,-1),"Paper strips and a pot of paste, enough for a chain nobody has made."),
            Map.entry(trunk(3,7,-1),"Shirts stiff with paint. One has a small handprint on the back."),
            Map.entry(trunk(3,4,1),"The floor of a birdhouse, with a name burned into it."),
            Map.entry(trunk(3,5,1),"A clay bowl with a thumbprint in the bottom."),
            Map.entry(trunk(4,7,-1),"Road maps, and a carton of flashlight batteries. All of them are dead."),
            Map.entry(trunk(4,-7,-1),"A stuffed bear under a sweatshirt, where nobody would see it."),
            Map.entry(trunk(4,-5,-1),"A night-light, and a sock to keep the bulb in."),
            Map.entry(trunk(4,-4,-1),"Baseball cards in a rubber band. The top one is worn white."),
            Map.entry(trunk(4,-7,1),"A shoebox with holes in the lid. Grass inside, and nothing else."),
            Map.entry(trunk(4,-5,1),"Eleven letters from home, tied with a shoelace. They have all been opened."),
            Map.entry(trunk(4,4,1),"An alarm clock wrapped in a pillowcase, stopped at twenty to eleven."),
            Map.entry(trunk(4,5,1),"Two tin cans, and the string between them."),
            Map.entry(trunk(4,7,1),"Nine pairs of socks, every one with somebody else's name in it."),
            Map.entry(trunk(5,-7,-1),"Everything is still in it: shirts, a compass, a bag of marbles. No sneakers."),
            Map.entry(trunk(5,-4,-1),"Emptied to the paper lining. A name has been scratched out of the lid."));

    /** What there is to see on a thing that does nothing else, or null where a look tells no more than the thing itself. */
    private static @Nullable String look(Kind kind,int stage){return switch(kind){
        case SHELF->new String[]{"Field guides, and a book of knots with its cover gone.","A tin box, batteries, a coil of line.","Cups for swimming, archery and tug of war. This summer's is blank.",
                "Enamel mugs, each with a name on the bottom.","Poster paint, and brushes in a can. The water has dried around them.","Buttons, beads, pine cones, each in its jar."}[stage];
        case PEGS->new String[]{"Slickers, buttoned to the neck on their pegs.","A canteen, a satchel, a cap. The canteen is full.","Towels with the camp's name on the hem.",
                "A sweatshirt and a flannel shirt. Somebody has tied the sleeves together.","Nothing on the pegs. The name tapes have been peeled off.","A counselor's jacket, a cap, a whistle."}[stage];
        case CUBBY->new String[]{"Shorts, shirts, a pair of boots.","Shirts, and books from the lending shelf.","Blankets for cold nights, and shoes that didn't fit in a trunk.",
                "Towels, folded in thirds. Every fold is on the same side.","Dust, and one thing nobody came back for.","Cloth, cardboard boxes, jars of odds and ends."}[stage];
        case POSTER->new String[]{"The camp from above: six cabins, a mess hall, a fire ring. The service road runs off the edge.","Leaves of three, let it be.",
                "In case of fire, walk to the flagpole and wait to be counted.","The deep end test: two lengths, tread water, float.","Postcards, pinned up by their corners. Lakes, mostly.",
                "Squares of newspaper on a nail. August 10, every one of them."}[stage];
        case CHART->"Ticks for every cabin, every day. They go on past the tenth of August and onto the wall.";
        case PHOTOS->stage<5?"The whole camp in its rows, one summer. A tall man stands at the end of the last one.":"This summer's. The tall man is at the end of the last row, just where he was in all the others.";
        case GAMES->new String[]{"Checkers, stopped in the middle.","Cards, dealt and never picked up.","Comics, read soft.","A jigsaw of a lake. The piece with the swimmer is missing.",
                "Jacks, a ball, a yo-yo with a knot in its string.","A flask, and cups. The cocoa has dried to a ring in them."}[stage];
        case CRAFT->new String[]{"Paint pots, with a skin on every color.","A birdhouse, nailed and sanded.","A birdhouse, half painted.","A finished birdhouse, with a name on the bottom.",
                "A small loom with half a pot holder on it.","Lanyards, braided until the lace ran out."}[stage];
        case NATURE->new String[]{"Holes punched in the lid. The moth is alive.","Pine cones, by size.","A box turtle's shell, empty and very clean.","A nest with nothing in it.",
                "Pressed leaves, each with its name.","Stones from the lake, with labels. The last label says DON'T KNOW."}[stage];
        case SPORTS->stage==0?"Bats, a mitt, a few balls.":stage==1?"Two bows, and a quiver with room for seven more arrows.":"Fishing rods, a creel, a net.";
        case BAGS->new String[]{"A frame pack, strapped shut.","A duffel, packed until the zipper gave.","A suitcase. The tag says PARENT PICKUP, AUG 10.","Luggage for one. Both tags say PARENT PICKUP, AUG 10.",
                "A sleeping bag, rolled and tied.","Laundry. It was meant to go out on Tuesday."}[stage];
        case SHOES->new String[]{"Boots, the laces tucked in.","Sneakers, worn down on one side.","Flip-flops.","Rubber boots, with an inch of water in one.","One sneaker, for a left foot. The lace is still tied.",
                "Sandals, with sand in the buckles."}[stage];
        case PRINTS->stage<2?"Hands in paint, each with a name under it.":"The big hand has no name under it. A line runs across the palm where no paint took.";
        case RANGE->"Oatmeal, gone as hard as the pot.";
        case COUNTER->new String[]{"Trays, stacked wet.","The coffee urn is warm.","The sink is dry.","Bread, sliced for sixty. It has gone hard."}[Math.min(stage,3)];
        case MEAL->new String[]{"A full tray. The milk has turned.","A pitcher, and cups nobody filled.","Two plates, scraped.","Ketchup, mustard, a cup.","A cup on its side. The spill has dried around it."}[Math.min(stage,4)];
        case MAIL->"Letters home, tied by cabin. The stamps are on, and none of them has been canceled.";
        case BOARDS->"Three boards, pushed off from the inside. The nails are bent outward.";
        case TARGET->stage==0?"Not a mark on it.":"The arrows are still in it. Somebody was called away.";
        case STICKS->"Peeled sticks, black at the ends.";
        case FIRESTONE->"The stones are warm on the side toward the fire.";
        case BANNER_A,BANNER_B,BANNER_C->stage<5?"A bed sheet, hemmed by hand and painted. It has hung here all session.":"The paint stops at the third letter. The rest is still in pencil.";
        case EASEL->new String[]{"The lake, on a good day. The paint is dry.","A cabin, with its door left open.","The campfire, at night. Nobody has been painted round it.","A deer. Its legs gave somebody trouble.",
                "The whole camp in its rows. The one at the end has been painted over, taller each time.","A circle in pencil. It was going to be a face."}[stage];
        default->null;};}

    private static void say(ServerPlayer p,String line){p.displayClientMessage(Component.literal(line),true);}
    private static void hear(ServerLevel l,BlockPos at,SoundEvent sound,float volume,float pitch){l.playSound(null,at,sound,SoundSource.BLOCKS,volume,pitch);}

    /** A right-click on one of the camp's things. The caller saves the reader's record. */
    static boolean click(ServerPlayer p,BlockPos b,BlockPos rel,CompoundTag own,BlockState s){
        if(!is(s))return false;var l=p.serverLevel();var at=b.offset(rel);var kind=s.getValue(KIND);int stage=s.getValue(STAGE);boolean on=s.getValue(ON);
        switch(kind){
            case TRUNK->{turn(l,at,s,!on);if(on)return true;int letter=LETTERS.indexOf(rel);
                if(letter>=0)LiteraryVignettes.open(p,PLACE,own,"Letter"+letter,CampSession.letter(letter),at);else say(p,TRUNKS.getOrDefault(rel,"Clothes, and a pair of shoes."));return true;}
            case LAMP,STOVE,PRIVY->{turn(l,at,s,!on);return true;}
            case TRANSISTOR->{turn(l,at,s,!on);if(!on)lure(p,b,rel,own,"RadioHeard",RADIO_HEARD,"The tune gets out into the trees. Somewhere in the camp, footsteps stop, and turn this way.");return true;}
            case TROUGH->{turn(l,at,s,!on);if(!on)lure(p,b,rel,own,"TapHeard",TAP_HEARD,"Water drums on the tin. Not far off, footsteps stop, and turn this way.");return true;}
            case TAGS->{int next=Math.floorMod(stage+1,4);l.setBlock(at,s.setValue(STAGE,next),Block.UPDATE_ALL);hear(l,at,SoundEvents.ITEM_FRAME_ROTATE_ITEM,.8F,1.2F);
                say(p,next==0?"Every tag is turned back but one. Its nail has rusted through it.":"You turn a row of tags to red: in the water.");return true;}
            case WHEEL->{int next=Math.floorMod(stage+1,6);l.setBlock(at,s.setValue(STAGE,next),Block.UPDATE_ALL);hear(l,at,SoundEvents.ITEM_FRAME_ROTATE_ITEM,.8F,.8F);say(p,"The pointer clicks round to "+CHORES[next]+".");return true;}
            case PINGPONG->{var ball=ball(at,s);var t=l.getBlockState(ball);if(!is(t,Kind.PINGPONG))return true;
                if(t.getValue(ON)){say(p,"The ball is somewhere under the bunks.");return true;}
                turn(l,ball,t,true);say(p,"You serve. The ball goes off the far end and keeps on clicking.");CarcassHunt.noise(p,at);return true;}
            case GUITAR->{for(float pitch:new float[]{.595F,.794F,1.059F,1.3F})l.playSound(null,at,SoundEvents.NOTE_BLOCK_GUITAR.value(),SoundSource.RECORDS,.8F,pitch);say(p,"Four strings of the six. It carries.");CarcassHunt.noise(p,at);return true;}
            default->{}
        }
        var seen=p.getMainHandItem().isEmpty()&&!seat(s)&&!kind.low()?look(kind,stage):null;if(seen==null)return false;say(p,seen);return true;
    }

    /** The cell of the ping-pong table that its ball lies on, by the net. */
    private static BlockPos ball(BlockPos at,BlockState s){int col=s.getValue(STAGE)%3,row=s.getValue(STAGE)/3;var f=s.getValue(FACING);return at.relative(f.getClockWise(),1-col).relative(f,row);}

    /** Opens it, lights it or sets it going, or puts it back, with the sound it makes. One tap runs along the whole trough. */
    private static void turn(ServerLevel l,BlockPos at,BlockState s,boolean on){
        switch(s.getValue(KIND)){
            case TROUGH->{var along=s.getValue(FACING).getClockWise();for(int i=-2;i<=2;i++){var q=at.relative(along,i);var t=l.getBlockState(q);if(is(t,Kind.TROUGH)&&t.getValue(FACING)==s.getValue(FACING))l.setBlock(q,t.setValue(ON,on),Block.UPDATE_ALL);}
                hear(l,at,SoundEvents.LEVER_CLICK,.6F,on?.8F:.7F);}
            case TRANSISTOR->{hear(l,at,SoundEvents.LEVER_CLICK,.4F,on?1.5F:1.3F);play(l,at,s,on);}
            case PINGPONG->{l.setBlock(at,s.setValue(ON,on),Block.UPDATE_ALL);if(on)hear(l,at,LiteraryRegistry.CAMP_PINGPONG.get(),.9F,1);else hear(l,at,SoundEvents.WOODEN_BUTTON_CLICK_OFF,.5F,2);}
            case TRUNK->{l.setBlock(at,s.setValue(ON,on),Block.UPDATE_ALL);hear(l,at,on?SoundEvents.CHEST_OPEN:SoundEvents.CHEST_CLOSE,.45F,1.05F);}
            case LAMP->{l.setBlock(at,s.setValue(ON,on),Block.UPDATE_ALL);hear(l,at,on?SoundEvents.FLINTANDSTEEL_USE:SoundEvents.CANDLE_EXTINGUISH,on?.5F:1,1);}
            case STOVE->{l.setBlock(at,s.setValue(ON,on),Block.UPDATE_ALL);hear(l,at,on?SoundEvents.IRON_TRAPDOOR_OPEN:SoundEvents.IRON_TRAPDOOR_CLOSE,.5F,.8F);}
            default->{l.setBlock(at,s.setValue(ON,on),Block.UPDATE_ALL);hear(l,at,on?SoundEvents.WOODEN_TRAPDOOR_OPEN:SoundEvents.WOODEN_TRAPDOOR_CLOSE,.5F,.9F);}
        }
    }

    /** What he hears from farther off than the next room, and leaves his rounds for: once for each reader, and only when he is near enough. */
    private static void lure(ServerPlayer p,BlockPos b,BlockPos rel,CompoundTag own,String mark,int heard,String line){
        if(own.getBoolean(mark))return;var a=CampSession.killer(p);if(a==null||a.distanceToSqr(b.offset(rel).getCenter())>heard*heard)return;
        own.putBoolean(mark,true);CampSession.lure(a,rel);say(p,line);
    }

    // ------------------------------------------------------------------------------------------------ the director

    private static boolean wrong(BlockState s){return is(s)&&s.getValue(ON)&&s.getValue(KIND).moves();}
    private static double away(LiteraryActor a,BlockPos at){double x=at.getX()+.5-a.getX(),z=at.getZ()+.5-a.getZ();return x*x+z*z;}
    private static void forget(LiteraryActor a,CompoundTag s){for(var key:List.of("Chore","ChoreSince","ChoreHand"))s.remove(key);CampSession.state(a,s);}

    /**
     * What he turns aside for: the nearest thing in the cabin he is walking through, or within three blocks of him out of doors, that is
     * open, lit or running. Returns the cell he makes for (his own, while his hand is at it), or null when everything is as it should be.
     */
    static @Nullable BlockPos chore(ServerLevel l,BlockPos b,LiteraryActor a){
        var s=CampSession.state(a);int clock=s.getInt("Clock");BlockPos at=s.contains("Chore")?BlockPos.of(s.getLong("Chore")):null;
        if(at!=null&&(CampSession.bellCalling(a)||!wrong(l.getBlockState(at)))){forget(a,s);at=null;}
        if(at!=null&&clock-s.getInt("ChoreSince")>TRY){s.putLong("ChoreLeft",at.asLong());s.putInt("ChoreLeftUntil",clock+LEAVE);forget(a,s);at=null;}
        if(at==null){
            if(CampSession.bellCalling(a)||a.tickCount%10!=0)return null;
            var here=a.blockPosition();int cabin=cabin(here.subtract(b));var left=clock<s.getInt("ChoreLeftUntil")?BlockPos.of(s.getLong("ChoreLeft")):null;
            var from=cabin<0?here.offset(-3,0,-3):b.offset(cabin<3?-27:13,0,ROWS[cabin%3]-6);var to=cabin<0?here.offset(3,2,3):from.offset(14,2,12);
            for(var q:BlockPos.betweenClosed(from,to))if(!q.equals(left)&&wrong(l.getBlockState(q))&&(at==null||away(a,q)<away(a,at)))at=q.immutable();
            if(at==null)return null;
            s.putLong("Chore",at.asLong());s.putInt("ChoreSince",clock);s.remove("ChoreHand");CampSession.state(a,s);
        }
        if(away(a,at)>REACH*REACH)return new BlockPos(at.getX(),b.getY(),at.getZ());
        a.setYRot((float)Math.toDegrees(Math.atan2(a.getX()-at.getX()-.5,at.getZ()+.5-a.getZ())));a.yBodyRot=a.getYRot();
        int hand=s.getInt("ChoreHand")+1;if(hand==HAND-6)a.swing(InteractionHand.MAIN_HAND);
        if(hand<HAND){s.putInt("ChoreHand",hand);CampSession.state(a,s);}
        else{turn(l,at,l.getBlockState(at),false);forget(a,s);CampSession.answered(a,at.subtract(b));}
        return BlockPos.containing(a.getX(),b.getY(),a.getZ());
    }

    /** Whether he is held up at a shut door this tick. He lifts the latch and it stands open again, as the camp's doors do; a door out of the camp is not his to open. */
    static boolean latch(ServerLevel l,LiteraryActor a,BlockPos next){
        for(var at:List.of(a.blockPosition(),new BlockPos(next.getX(),a.getBlockY(),next.getZ()))){var s=l.getBlockState(at);
            if(!(s.getBlock() instanceof DoorBlock door)||s.getValue(DoorBlock.OPEN)||!door.type().canOpenByHand()||away(a,at)>1.7)continue;
            if(LabyrinthData.get(l.getServer()).doorAt(l.dimension(),s.getValue(DoorBlock.HALF)==DoubleBlockHalf.UPPER?at.below():at)!=null)continue;
            var kept=CampSession.state(a);int held=kept.getInt("Latch")+1;
            if(held==1)hear(l,at,SoundEvents.WOODEN_TRAPDOOR_OPEN,.35F,1.5F);
            if(held<LATCH){kept.putInt("Latch",held);CampSession.state(a,kept);return true;}
            kept.remove("Latch");CampSession.state(a,kept);door.setOpen(a,l,s,at,true);return true;}
        return false;
    }

    /** A blow reaches as far as it does on level ground, and up to a reader on an upper bunk; not among the rafters. */
    static boolean reach(LiteraryActor a,ServerPlayer p){double x=p.getX()-a.getX(),z=p.getZ()-a.getZ(),y=p.getY()-a.getY();return x*x+z*z+(y>0&&y<=2.6?0:y*y)<3.5;}
}
