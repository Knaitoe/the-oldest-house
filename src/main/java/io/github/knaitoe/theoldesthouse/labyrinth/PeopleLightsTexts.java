package io.github.knaitoe.theoldesthouse.labyrinth;

import io.github.knaitoe.theoldesthouse.house.HouseWriting;
import java.util.*;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;

/**
 * 0.4.817, After the People Lights Have Gone Off, the reader as Mark (docs/PEOPLE_LIGHTS_0_4_817.md, after the title story of Stephen
 * Graham Jones's collection): every fixed line of the story, each used once by {@link PeopleLights}; Stan's check, the room's source;
 * the account built from what the reader did and did not do; the Witness pool line per outcome. Narration is Mark's confession, first
 * person and past tense; speech is "who: said" in chat; cues are what the reader can do here.
 */
public final class PeopleLightsTexts {
    private PeopleLightsTexts(){}
    private static final int PAGE=150;
    static List<Component> styled(HouseWriting.WritingStyle style,String text){var out=new ArrayList<Component>();for(String p:LookoutTexts.pages(text,PAGE))out.add(HouseWriting.page(style,p));return out;}

    /** 0.4.822: the line through the gate. It explains nothing: the house is only a house at night, one light on high up. */
    public static final String HINT="One window lit, high up under the roof. Somebody is still awake in there.";
    /**
     * 0.4.822: who Kelly is for this reader, kept in their record: "woman" or "man" by the house's read of who they are drawn to (Kelly
     * is a man for a reader drawn to men, a woman otherwise), or "friend" for a reader drawn to no one (Kelly a woman, the same
     * tenderness without the kiss). Every line with Kelly in it is written with the tokens below and told through {@link #as}.
     */
    public static final String PARTNER="Partner0822";
    /** 0.4.830: the name of whoever was Mark, in the record of a friend who was in the house with him. */
    public static final String MARK="Mark0830";
    public static String partner(String drawnTo){return switch(drawnTo){case "MEN"->"man";case "NO_ONE"->"friend";default->"woman";};}
    public static boolean man(String partner){return "man".equals(partner);}
    /** A line told for this reader's Kelly: {she} {She} {her} (whose) {Her} {him} (whom) {hers} {herself} {wife}. */
    public static String as(String text,String partner){
        boolean m=man(partner);
        return text.replace("{she}",m?"he":"she").replace("{She}",m?"He":"She").replace("{her}",m?"his":"her").replace("{Her}",m?"His":"Her")
            .replace("{him}",m?"him":"her").replace("{hers}",m?"his":"hers").replace("{herself}",m?"himself":"herself").replace("{wife}",m?"husband":"wife");
    }
    /** 0.4.823: there is no porch light yet; the house's own lights are on for a reader who has been here before. */
    public static final String AFTER="The lights are on downstairs. You know this house too well to knock.";

    // ------------------------------------------------------------------------------------------------ narration
    public static final String N_WOKE_FALLING="My {wife} says {she} woke falling.";
    /** 0.4.822, the opening on the loft. */
    public static final String N_LOFT="Our first night in the house. No railing on the loft yet, so of course that's where we slept, on the air mattress, up in the rafters like it was camping.";
    public static final String N_KISS_LOFT="{She} pulled me down by the collar and kissed me, and the whole house smelled like sawdust and {her} shampoo.";
    public static final String N_CLOSE_LOFT="{She} put {her} head on my shoulder and we lay there listening to the house settle around us.";
    public static final String N_WOKE_NOISE="A clatter, and then a squirrel, chattering somewhere in the walls. {Her} side of the mattress was empty.";
    public static final String K_OUR_HOUSE_LOFT="Our house.";
    public static final String M_OUR_HOUSE_LOFT="Our house.";
    public static final String C_LIE_DOWN="Kelly, on the mattress.";
    public static final String C_SLEEP="The mattress. Sleep.";
    public static final String C_THEIRS="That's between the two of them.";
    public static final String N_NOT_HOW="But that's not how any of it went.";
    public static final String N_TOWNHOUSE="I took the left side because in the townhouse the left side was the door side, and the door side was mine.";
    public static final String N_NO_EXCUSE="Which is no excuse, I know.";
    public static final String N_RATTLE="If anything nudged it in the night, the lighter would rattle in it. That was the whole idea.";
    public static final String N_THREE_SECONDS="I'm thinking it took {him} between three and four seconds to reach the concrete.";
    public static final String N_KNELT="{Her} teeth had gone through {her} lip. There was blood coming from {her} ear, not much, a thin line of it. {Her} eyes were open, and there was sawdust on them.";
    public static final String N_STAN_WORKS="Stan went down on one knee and spat into {her} eyes and rubbed them wet with his thumb, and got {him} to cough, and pulled {her} head into his chest. He never once looked at me.";
    public static final String N_WHERE_I_WAS="I was up in the loft, listening to a squirrel chatter.";
    public static final String N_WHY_UP_THERE="\"Why way the hell up there?\" he said to me, in the hallway, and I shrugged.";
    public static final String N_FINISHED="But the house, our house. It's finished, now. It's ours.";
    public static final String N_DIVIDED="The house was divided now, {her} floor and mine, and a house divided against itself, I was finding out, was fine.";
    public static final String N_CAN_STAND="Can stand forever.";
    public static final String N_FEAR="for fear that {she}'d look over at me";
    public static final String N_STEELED="On the stairs I steeled myself not to look to either side, "+N_FEAR+".";
    public static final String N_SURFACES="I could hear which room {she} was in: the big tiles of the foyer, the boards of the living room, the little tiles of the kitchen, and the runner in the hall, which was almost nothing.";
    public static final String N_WHEELS_STOP="{Her} wheels stopped. Something else started: pull, pull, breathe.";
    public static final String N_LEG="A side view of a leg on the foyer floor.";
    public static final String N_BACK_UP="{She} pulled {herself} back up onto the couch, hauled each leg up after {him}, and unpaused {her} show,";
    public static final String N_NOT_FIRST="and probably not for the first time.";
    public static final String N_RUNNER="I carried it out over my shoulder like a body, and put it in the garage.";
    public static final String N_WINE="Two glasses of wine at the table, {hers} left half full, and to bed in the finished house.";
    public static final String N_LEFT_SIDE="my left side of the bed, it's not jinxed now.";
    public static final String N_LEFT_SIDE_FULL="I lay down on the left, "+N_LEFT_SIDE;
    public static final String N_STREAKS="On the second pass {her} thighs left streaks on the tile.";
    public static final String N_RUBBED="I sat down by it and rubbed it with my hand, and it got larger.";
    public static final String N_AWAIT="I turned my head to the kitchen, to await {her} return.";
    public static final String N_ADVANTAGE="taking advantage of {her} condition";
    public static final String N_KISS="My foot found {her} chair and pushed {him} back inside, "+N_ADVANTAGE+".";
    public static final String N_GAUZE="There was gauze on my hand, and {her} eyes kept going to it.";
    public static final String N_HIP="In the shower I found the spot on my right hip, coarse, hairless, the size of a mouth, where my thigh stops being mine.";
    public static final String N_TRASHCAN="Sitting in {her} chair I could see the fortune trashcan and the tax return, and I could feel the house waiting for me to misjudge.";
    public static final String N_MISJUDGE="all it had to do was let me misjudge once.";
    public static final String N_DEAL="The house didn't have to do anything; "+N_MISJUDGE;
    public static final String N_HAULED="Something hauled the chair back, and in the storeroom the ladder creaked with a body coming up it.";
    public static final String N_COUCH="When {she} wheeled off, the show paused itself until {she} was back.";
    public static final String N_CHARADE="Twenty seconds in bed and I changed my mind about the one-more-night charade.";
    public static final String N_TEA="Drops into sawdust, one, then another. Tea. Lemonade.";
    public static final String N_TASTE="I licked it off my palm. I'm not going to tell you what it tasted like.";
    public static final String N_LINE="The line of porch light under the door was a thin lit strip.";
    public static final String N_MARBLE="its black marble eyes judging me.";
    public static final String N_SHADOW="A shadow at the base of the door, and the squirrel outside, "+N_MARBLE;
    public static final String N_DREAM="The yellow line. \"Careful,\" {she} said. {Her} firm young thigh.";
    public static final String N_WOKE_SLOW="I came to slowly. The line was unbroken; the door was shut. Kelly was asleep with {her} mouth at my hip, a hickey there, {her} pupils black, a string of wet shadow from hip to mouth.";
    public static final String N_DRAWN="something's being steadily drawn from them.";
    public static final String N_LEGS="My legs won't take me. It's like "+N_DRAWN+" Beside me {her} left foot curls against the pillow.";
    public static final List<String> N_CLOSING=List.of("Of course.","My {wife} says {she} woke falling.","What {she} doesn't know, though, it's that I was already down here, waiting for {him}.",
        "That I was going to catch {him} all along.","That one of these nights we're going to walk upstairs together, hand in hand.","That, in some houses, love really can last forever.");
    public static final String N_SWUNG="The door swung shut on its own weight.";
    public static final String N_NOT_COUNTRY="We aren't country people.";
    public static final String N_SOLD_LAST="{Her} foot never curled against the pillow. I never found out what the drop tastes like.";
    public static final String N_FAULT="It's my fault, what happened to Kelly.";
    /** 0.4.823: Kelly's mirror, lowered. */
    public static final String N_MIRROR="I moved the mirror down to where {she} could see {herself} from {her} chair.";

    // ------------------------------------------------------------------------------------------------ speech
    public static final String K_RAILING_FIRST="Railing first.";
    public static final String K_ANTS="My dad used to do that off the deck, with the ants. He'd time them.";
    public static final String K_DIDNT_WAKE="I didn't want to wake you.";
    public static final String K_TREE="Go make like a tree.";
    public static final String K_WHAT_DOING="What are you doing?";
    public static final String K_COLD="It's getting cold.";
    public static final String K_FATHER="What was my dad doing here?";
    public static final String K_OUR_HOUSE="But this is our house. Our home.";
    public static final String K_HAPPY_BIRTHDAY="Happy birthday,";
    public static final String K_ONE_MORE="Okay. My dad, the deal. The gift. Just one more night. We'll call him in the morning. Together.";
    public static final String K_ATHLETIC="You're just saying that because I'm so athletic.";
    public static final String K_WHATS_WITH_YOU="What's with you tonight?";
    public static final String K_DIFFERENT="You're different.";
    public static final String K_DONT_SELL="I don't want to sell.";
    public static final String K_SCARED="You're scared.";
    public static final String M_I_KNOW="I know.";
    public static final String M_LOVE="I love you.";
    public static final String M_YOU="You.";
    public static final String M_UPSTAIRS="Should we go upstairs?";
    public static final String M_SELL="Stan. Fair price. Tomorrow.";
    public static final String M_SELL_EARLY="Stan. Buy it back. Fair price.";
    public static final String M_NEED_ANYTHING="Need anything before I go up?";
    public static final String M_LIE="Asking about your birthday.";
    public static final String M_TRUTH="He wants to buy the house.";
    public static final String M_NOT_AWAKE="{She} wasn't awake.";
    public static final String M_SLEEPWALKING="Sleepwalking.";
    public static final String M_GENEROUS="It's a generous offer.";
    public static final String M_BUY_BACK="You're trying to buy {him} back.";
    public static final String M_TAKE_CARE="I can take care of {him}.";
    public static final String S_OFFER="I'll buy it back off you. What you paid, and what you've put in, and the fair price on top of that.";
    public static final String S_REPLY_GENEROUS="It's not an offer. It's a check.";
    public static final String S_REPLY_BUY_BACK="{She} was never for sale, Mark. The house was.";
    public static final String S_REPLY_TAKE_CARE="You were asleep.";
    public static final String S_WHY_CALL="Then why'd you call me?";
    public static final String S_PANTYHOSE="{She} used to put pantyhose over {her} head and run through the sprinkler. I was supposed to chase {him}. I never caught {him} once.";

    // ------------------------------------------------------------------------------------------------ cues
    public static final String C_GO_IN="The car's lights are on. Go in.";
    public static final String C_CLOSER="Closer to the edge.";
    public static final String C_BUCKET="The bucket. Set it at the edge.";
    public static final String C_OFF_TO_WORK="Off to work.";
    public static final String C_RUG="The rug.";
    public static final String C_FORWARD_BACK="Forward. Back.";
    public static final String C_THE_DOOR="The door.";
    public static final String C_CATCH_ONE="Catch one.";
    public static final String C_WINDOW="The window.";
    public static final String C_HIS_PHONE="It's Mark's to pick up.";
    public static final String C_TALKING_TO_MARK="He's talking to Mark.";
    public static final String C_NOBODY="Nobody is there.";
    public static final String C_RIGHT_THERE="{She} is standing right there.";
    public static final String C_HEARTBEAT="... thump. ... thump.";
    public static final String C_SIT_BY_HER="You sit by {him}. The show is on.";
    public static final String C_MAINTENANCE="The hinge screws on the kitchen door. The sump float. The flange behind {her} toilet.";
    public static final String C_HINGE="The hinge screws, tightened.";
    public static final String C_SUMP="The sump float, freed.";
    public static final String C_FLANGE="The flange behind {her} toilet, seated.";
    public static final String C_HERS_TO_ANSWER="{She}'s talking to Mark.";
    /** 0.4.823: the second day's shower, her spare chair, the last evening's couch, the bedroom door once it is locked. */
    public static final String C_SHOWER="The shower, upstairs.";
    public static final String C_SPARE_CHAIR="{Her} spare chair, at the top of the stairs.";
    public static final String C_COUCH="The couch. Sit with {him}.";
    public static final String C_LOCKED="Locked.";
    public static final String C_PHONE_IDLE="The kitchen phone, on the wall at a height someone sitting can reach.";

    /** Stan's check, written on the porch and left on the kitchen table under the coffee pot: the room's source. */
    public static ItemStack source(){
        var hand=HouseWriting.WritingStyle.WILL;var pages=new ArrayList<Component>();
        pages.add(HouseWriting.page(hand,"CASHIER'S CHECK\n\nPay to the order of Mark and Kelly\n\nthe fair price, and more than fair\n\nMemo: the house"));
        pages.add(HouseWriting.page(hand,"For the house. Tomorrow.\n\nDad"));
        return HouseWriting.book("Stan's check","Stan",pages);
    }

    /** The Witness pool line for an outcome; a reader of the first build of this house, a guest in it, keeps a guest's line. */
    public static String witness(String outcome){
        return switch(outcome){
            case "sold"->"I was Mark. I slept through it. In the end I picked up the phone, and Stan bought the house back.";
            case "left_together"->"I was a guest in the house. They called Stan together, and went out to him through the garage.";
            case "shared_the_downstairs"->"I was a guest in the house. They stayed, but not the way they had been. Mark brought his work down.";
            case "gave_them_the_night"->"I was a guest in the house. They wanted one more night, and I gave it to them and left.";
            case "one_more_night"->"I was a guest in the house. They wanted one more night. I stayed, and in the morning his legs were numb.";
            default->"I was Mark. I slept through it. Then I was awake for it and still did nothing. The house offered me a trade and I called it love.";
        };
    }
    /** 0.4.830: the same for one reader: a friend who was in the house with Mark was not Mark, and does not say so. */
    public static String witness(CompoundTag own,String outcome){
        if(!"companion".equals(own.getString("Role"))||guest(outcome))return witness(outcome);
        return "I was in the house with Mark. He slept through it. "+("sold".equals(outcome)?"In the end he picked up the phone, and Stan bought the house back.":"Then he was awake for it and still did nothing. I was awake too.");
    }
    static boolean guest(String outcome){return switch(outcome){case "left_together","shared_the_downstairs","gave_them_the_night","one_more_night"->true;default->false;};}
    /** What the reader sees in the corner of their screen when it is over; 0.4.823: only Mark crawls, a companion walks out. */
    public static String ended(String outcome,boolean mark){
        if("sold".equals(outcome))return "Stan's truck, and the house behind you with the lights on and nobody in it.";
        return mark?"The garage's back door. You get there on your hands.":"The garage's back door. You can still walk there.";
    }
    /** The account, in Mark's words, from what the reader did and did not do; a companion's, in theirs. */
    public static String afterwards(String reader,CompoundTag own){
        return as(told(reader,own),own.getString(PARTNER));
    }
    private static String told(String reader,CompoundTag own){
        var outcome=own.getString("Outcome");boolean sold="sold".equals(outcome);
        if(guest(outcome))return "I was a guest in the house, before it was Mark's to answer for. "+witness(outcome).substring("I was a guest in the house. ".length());
        if("companion".equals(own.getString("Role"))){
            var c=new StringBuilder("I was in the house with Mark. ");
            c.append(own.getBoolean("SawBehindTheChair")?"{She} stood behind his chair the whole time he rocked it. I said so. He didn't turn around. ":own.getBoolean("SawTheOther")?"I saw {him} standing at the loft rail. I said so. Mark never looked. ":"I never saw what Mark was listening to. ");
            c.append(sold?"Mark sold.":"Mark stayed. Mark's legs went in the night, and I took the stairs.");
            return c.toString();
        }
        var t=new StringBuilder(N_FAULT).append(' ');
        int up=own.contains("GotUpAfter")?own.getInt("GotUpAfter"):-1;
        if(up==PeopleLights.STAN_COMES/20)t.append("I never got up until Stan was already on the floor with {him}. ");
        else if(up>=0)t.append("I lay there ").append(up).append(up==1?" second":" seconds").append(" before I got up. ");
        if(own.getBoolean("KissedOnTheLoft"))t.append("The first night, up in the rafters, I kissed {him} and said our house. ");
        else if(own.getBoolean("HeldOnTheLoft"))t.append("The first night, up in the rafters, {she} put {her} head on my shoulder. ");
        if(own.getBoolean("DroppedStraws"))t.append("I dropped straws over the edge to hear them land. ");
        if(own.getBoolean("SetTheBucket"))t.append("I set a chicken bucket as a railing. ");
        if(own.getBoolean("WentOverTheEdge"))t.append("I went over the edge myself, to see. ");
        if(own.getBoolean("LookedOverTheRail"))t.append("On the stair I looked down the well. ");
        if(own.getBoolean("SawFromTheRail"))t.append("From the rail I watched {him} pull {herself} across the tile. ");
        // 0.4.826: from here down, what he did not do is told only when it was there to be done: where he was when he heard her first, whether anybody had asked him.
        var heard=own.getString("PullFrom");
        if(own.getBoolean("WentDownForTheFirstPull"))t.append(heard.equals("down")?"The first time I heard {him} I went to {him}. ":"The first time I heard {him} I went down. ");
        else if(!heard.isEmpty())t.append(heard.equals("desk")&&!own.getBoolean("SawFromTheRail")?"I stayed at the desk. ":"The first time I heard {him} I didn't go to {him}. ");
        if(own.getBoolean("RunnerInTheGarage"))t.append("I rolled the runner up and carried it out to the garage. ");
        else if(own.getBoolean("RolledTheRunner"))t.append("I rolled the runner up and put it down again. ");else if(!heard.isEmpty())t.append("I left the runner down. ");
        if(own.getBoolean("CameWhenCalled"))t.append("When {she} called me to lunch I came. ");
        if(own.getBoolean("LayThere"))t.append("The second night I lay there and listened. ");
        if(own.getBoolean("FollowedHer"))t.append("I followed {him} around the ground floor in the dark. ");
        if(own.getBoolean("RubbedTheBlood"))t.append("I knelt and rubbed at the blood on the tile. ");
        if(own.getBoolean("WasBitten"))t.append("{She} bit me. ");
        if(own.getBoolean("SaidSleepwalking"))t.append("I could say the word. Sleepwalking. ");else if(own.getBoolean("AskedOnThePorch"))t.append("I couldn't say the word. ");
        switch(own.getString("OfferReply")){
            case "generous"->t.append("To his offer I said, \"").append(M_GENEROUS).append("\" ");
            case "buy_her_back"->t.append("To his offer I said, \"").append(M_BUY_BACK).append("\" ");
            case "take_care"->t.append("To his offer I said, \"").append(M_TAKE_CARE).append("\" ");
            default->{}
        }
        if(own.getBoolean("LiedAtBreakfast"))t.append("At breakfast I lied to {him} about {her} father. ");else if(own.getBoolean("TruthAtBreakfast"))t.append("I told {him} the truth, and {she} said happy birthday. ");
        else if(own.getBoolean("AskedAtBreakfast"))t.append("{She} asked what {her} father was doing here, and I never answered. ");
        if(own.getBoolean("SecondDay"))t.append(own.getBoolean("SatInHerChair")?"I sat in {her} chair. ":"I never sat in {her} chair. ");
        if(own.getBoolean("RockedAtTheLip"))t.append("At the lip of the stair I rocked it. ");
        if(own.getBoolean("PushedPast"))t.append("I took the push that would have gone over. ");
        if(own.getBoolean("DidTheMaintenance"))t.append("I did the maintenance. ");
        if(own.getBoolean("LoweredTheMirror"))t.append("I moved {her} mirror down where {she} could see {herself}. ");
        if(own.getBoolean("LookedUp"))t.append("From the couch I looked up, and {she} was at the rail. ");
        if(own.getBoolean("LickedTheDrop"))t.append("I caught a drop and licked it off my palm. ");
        if(sold){
            t.append(own.getBoolean("SoldBeforeThePull")?"I sold before I'd heard anything. I don't know what I was afraid of. ":own.getBoolean("GotUpInTheNight")?"The second time I heard {him} I got up. In the end I picked up the phone. ":"In the end I picked up the phone. ");
            t.append(N_NOT_COUNTRY).append(' ').append(N_SOLD_LAST);
            if(own.getBoolean("WentDownForTheFirstPull")&&own.getBoolean("FollowedHer")&&own.getBoolean("TruthAtBreakfast"))t.append(" I did everything a husband does. I still don't have a lighter in my car.");
        }
        else t.append(String.join(" ",N_CLOSING));
        return t.toString();
    }
    /** The account as a book. */
    public static ItemStack account(String reader,CompoundTag own){
        var pages=styled(HouseWriting.WritingStyle.PLAIN,afterwards(reader,own));
        pages.add(HouseWriting.page(HouseWriting.WritingStyle.PLAIN,"After \"After the People Lights Have Gone Off,\" by Stephen Graham Jones."));
        return HouseWriting.book("After the people lights",reader,pages);
    }
}
