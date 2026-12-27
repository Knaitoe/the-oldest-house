package io.github.knaitoe.theoldesthouse.labyrinth;

import io.github.knaitoe.theoldesthouse.TheOldestHouse;
import io.github.knaitoe.theoldesthouse.house.*;
import java.util.*;
import javax.annotation.Nullable;
import net.minecraft.core.BlockPos;
import net.minecraft.core.component.DataComponents;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.CustomData;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.LecternBlock;
import net.minecraft.world.level.block.entity.LecternBlockEntity;
import net.neoforged.bus.api.*;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.player.PlayerInteractEvent;

/** Knowledge belongs to the explorer, never to a traded book or a world's room flags. */
@EventBusSubscriber(modid=TheOldestHouse.MOD_ID)
public final class WitnessAccount {
    public static final String STATE="witness_0410", BOOK_OWNER="HouseWitnessAccount";
    public static final int REQUIRED=requiredForPoolSize(Story.values().length);
    private static final String LEGACY_WHALE="The letters found me in ordinary chests. Their beginnings made a knock. In the middle attic, I read a page without a next date.";
    public enum Story {
        FLOORBOARDS("floorboards", "The floor", "understanding",
                "I took up the board. The sound ended. The words underneath belonged to someone who had stayed to care for him."),
        CLAP("hide_and_clap", "The wardrobe", "survival",
                "The game ended at the wardrobe. There was a drawing inside. A child had left a way to remember the room."),
        HARRIGAN("harrigan", "The study", "connection",
                "Reading had given us somewhere to sit together. The telephone was still there when his voice was gone."),
        MODEL_HOME("model_home", "The window", "survival",
                "The tree had crossed the glass. A room sold as a home could no longer keep the outside out."),
        DROWNED_TOWN("drowned_town", "The lake", "understanding",
                "I dried the school essays and returned for the key. Beneath the lake a preacher was still singing to a full church. I opened the roof, and somewhere under the hill the people who had listened for years stood up."),
        PRESERVED_CAVE("preserved_cave", "The congregation", "understanding",
                "I walked between the people the lake had kept. Their clothes belonged to different years. Their faces had not changed. The canoe was behind the last row."),
        SHALLOWS("shallows", "The boys", "memory",
                "I held her wrists while another boy held her feet, and we swung her out over the water on three. The lake would not take her. The school pages remembered my name among the boys on the bank."),
        PHONE_CANOE("phone_canoe","The recording","memory",
                "I took the canoe over the drowned steeple. The telephone fell. I could still see the sky, but I could no longer turn toward the shore. Something kept recording after my hands were empty."),
        GOATMAN("goatman","The trailer","survival",
                "There were more of us than there were places at the table. Someone knocked at the door and used a voice we knew. I kept it closed until the knocking stopped. I still could not say who had been outside."),
        TED_CAVER("ted_caver","The small passage","survival",
                "I worked until the hole would take my shoulders. Beyond it, the stone moved and the line tightened. I crawled back through the same opening and climbed above the rope. I left without learning what had been pulling it."),
        ZAMPANO("zampano_courtyard","The readers","understanding","I coaxed the cat from the mat and read the survey behind the sealed windows. The gouges had been measured without anyone asking what made them."),
        WHALE("whale","Return to sender","connection","I posted a letter and the answer was already in my hand, dated before I had asked. When a box finally held something for me, it was everything I had sent."),
        BARN_WELL("barn_well","The cover","memory","I climbed below the initials. The cover shut above me. I waited until someone opened it, then climbed back into the yard."),
        PLAIN("plain","The distant frame","memory","The bird circled something beyond the dunes. I held it in the spyglass and heard the shutter. The photograph came with me. The distance remained."),
        HOSPITAL("hospital","The call button","understanding","I stayed through the ward's short night. I pressed the call button. The alarms stopped at dawn, without anyone coming through the door."),
        HOLLOWAY("holloway_camp","The counted lights","survival",
                "I took supplies from the dirt hut. When I returned, someone followed the light I had left. I passed the pillars, somebody's stairs and the broken stone. Beyond the service latch I found a shield and half a map. The missing half looked safer."),
        MOTHER("mother_of_strays", "The keeper", "release",
                "She let something go. For a moment, keeping it safe and keeping it forever were different things."),
        SEANCE("seance","The empty chair","connection",
                "They could hear the cupboard, but they could not see my hand. The album had names beneath its photographs. The last were hers and the children's, in her own hand."),
        WALLPAPER("wallpaper_nursery","The pattern","understanding",
                "I watched the shape cross the seams. Under four strips of paper she had kept her own words. I read the last page before I left."),
        HOTEL("hotel","The closing account","understanding","I was in the photograph, at a party I never went to. The desk had kept everything I had lost, down to the animals. The account was settled, except for a second place setting no one has signed for."),
        HILL_NURSERY("hill_nursery","The returned knocks","understanding","The cellar returned every knock I made. Upstairs, beside the cold door, the children in the photograph had grown up."),
        MINIATURES("miniatures","The little rooms","memory","I recognized the rooms on the tables. In the latest, someone stood just behind my figure, in a room I had crossed alone."),
        MASQUE("masque","The last clock","release","I crossed seven colored rooms and put my hand on the clock. The next chime never came."),
        USHER("usher","The coffin lid","understanding","I returned to the consequence of the lid I had chosen. The sound had followed the stone."),
        WINCHESTER("winchester","The upper ledger","understanding","The clock struck thirteen while I climbed, and the carpenters built only where I was not looking. The upper ledger kept a room for everything I had killed. The last name was mine."),
        CHILD_ROOM("child_room","The disappearing exits","survival","I crawled below the bed after the windows and doors had gone. I found a floor that still led somewhere."),
        CRIMSON_HALL("crimson_hall","The recorded voices","connection","I played all three voices through their endings. Beneath the snow, the floor was red."),
        BLY_ROUTE("bly_route","The wet boards","survival","I waited in a shut cupboard while the drips passed. A child once hid from her in one. She has never opened one."),
        ELK_LOT("elk_lot","The looping field","survival","The field turned back upon itself. The clipping at the parking lot had my name and an ending I had not seen."),
        ELK_FAN("elk_fan","The broken light","understanding","I fixed the light and stood under the turning blades until they threw me out. A tooth was in my hand. When I went back, tape held the shape of the deer."),
        MAPPING_INTERIOR("mapping_interior","The hall at 2:49","connection","Every night at 2:49 he crossed from the kitchen doorway to the hall. Under the house the dirt ran on past the walls, down to water, and I met him there."),
        HOLY_RABBIT("holy_rabbit","The food in the hollow","understanding","The rabbit was alive every morning, and every night the meat came in its skin. Then I saw his legs. I followed the line they left in the snow."),
        CONFESSION("confession","The listener's signature","understanding","I wrote until the speaker began counting the listener. The journal sealed in the wall carried my name."),
        ELK_CARCASSES("elk_carcasses","The passing boots","survival","I held still beneath the hides. Nobody looks twice at a pile of things already dead. When the search ended, I took the service path."),
        COSTUME_NIGHT("costume_night","The thirteenth witch","survival","One witch held still whenever I looked. On every card Hank has kept, the winner is the one by the water. I reached the park grass and kept her in sight."),
        MOVIE_NIGHT("movie_night","The flashes over water","survival","Each burst held her where it found her, and I rowed in the dark between them to the pier. Nobody drowns in Indian Lake. It keeps the people she takes."),
        WINTER_LAKE("winter_lake","The dare","survival","I carried her ribbon out to the hole where she went down, and a hand took it. By June it was back on Hank's table, dry."),
        CAMP_BLOOD("camp_blood","The service road","survival","The essay had remembered an ordinary summer. I escaped beyond the last cabin before that summer returned."),
        DEVILS_ROCK("devils_rock","The eight loose pages","memory","I read the eight pages in order and went out to the rock. Something in his shape ran from me, then after me, until I could not say which of us was chasing. It swam to the island, and his pennies were there."),
        WHEEL("wheel","The numbered doors","memory","Every numbered room had measured me against her. Beyond them, Mother was the size I remembered, and the front door opened onto an outside where I could stand up."),
        GHOSTS_SET("ghosts_set","The tape and the cut","connection","I returned to the family between takes. The girls talked about their books. Before the prayers, Marjorie asked for a blanket. What the family said, what I could find and what the cameras kept did not agree."),
        END_WORLD_CABIN("end_world_cabin","The visitors at dusk","release","I answered the visitors for myself. The screen held the consequence after my answer."),
        FAMILY_COPY("family_copy","The house they remembered","memory","They welcomed me into a house I had actually lived in, and thanked me at the door for looking after it."),
        THREE_FINGERS("three_fingers","The last finger","release","I took the paw out of the fire and wished on it. Every wish came true in the worst way it could. I chose how the last finger fell."),
        LAKE_HOUSE("lake_house","The house in the third lake","connection","There was a house on the bottom of the lake, and every time we went down it let us a little further in. We kept to one rule and didn't ask how. In the end I went back to meet whoever lived there."),
        BORRASCA("borrasca","The name beside mine","understanding","I came back grown. Her name had been cut from the tree. The Sheriff and Prescott had signed for her things. I stopped the machine and brought out her name."),
        PAINTED_INTERIOR("painted_interior","The painted sun","understanding","I took a painted plank down. There was earth behind it, and people in the corners whenever I turned away. I left by the unpainted door."),
        SECOND_WAITRESS("second_waitress","The second apron","understanding","The second waitress became heavy enough to carry a plate. I left her food untouched and asked the waitress on the schedule for the way out."),
        TUNNEL_PERIPHERY("tunnel_periphery","Under the green lights","survival","She kept pace without running. At the green signals she stopped. I reached the place where the ceiling rose before she could stand upright."),
        MISSING_SLEEP("missing_sleep","The empty mattress","memory","The bed was empty during the missing hours. On the monitor the man in the hallway had my face. I closed the other bedroom door before his hand reached it."),
        LAYERED_MAN("layered_man","The cellar shift","understanding","The knife broke against the next wet layer. The man beside the sump was still working when I reached the top step. The cellar was smaller than when I entered."),
        MOTION_LIGHT("motion_light","The unhinged door","survival","Each time the floodlight went out, someone stood closer to the glass. The new door behind me had no hinges. I kept my hand off the buzzer and left by the door that had them."),
        BACKSEAT("backseat","Twenty seconds","survival","I closed the car door against the rain. Something rose behind my shoulder. The trees came through the windshield, and I was back at the House door with my belongings still in my hands."),
        SILO("silo","Yellow dust","memory","I climbed above the corn while a voice below invented places she could have gone. The roof opened onto painted tin. I came back down into the grain."),
        DARE_IN_THE_DARK("dare_in_the_dark","The third count","survival","I shut the door until the latch clicked and said it three times to my own eyes. The handle held from the hall. When it gave, the sheets lay empty on the floor and the glass broke behind me."),
        FEET_UP("feet_up","Feet up","survival","I kept off the floor all the way to the attic. The chairs came while I was not looking; the boards went while I was. Three touches would have put me out, and the lamps would have gone down. I pulled the ladder up after me."),
        WHISTLERS("whistlers","The north tower","survival","I kept my eyes on the boards whenever it whistled and pulled the cords without looking. When the storm stopped there were eight towers around mine, and the one to the north was watching me through binoculars."),
        WORK_PRINT("work_print","Work print","survival","I watched a tape with no label in the back of a closed shop until the film was about me. Seven days, a count on the phone and no voice. I stopped it before it stopped me."),
        POLAROID_TRAIL("polaroid_trail","The yellow balloons","understanding","I stood where every photograph had been taken of me and looked back at where he had stood. In the trees I looked straight up, and there was nobody there, only balloons."),
        LEFT_RIGHT("left_right","The left-right game","survival","I kept to the turns the road gave me and did not look away from her. Past the place where the road fell in, a green wagon was idling with its tailgate down."),
        DEAD_AIR("dead_air","Dead air","understanding","I tuned the set to a channel that was never on the air and walked into the show. At the top of the stair there was nobody in the booth, only a highchair facing nine screens of snow."),
        CLOSING_HALL("closing_hall","The closing hall","survival","I went down a hall that was getting smaller and brought two children back up it. I sent them through first."),
        STOREROOM("storeroom","The storeroom","survival","I didn't turn around. I went into a storeroom for three things on a list in my own handwriting, and I backed out of it with all three."),
        STILLNESS("stillness","The stillness","survival","I let it breathe on me. Something I never saw stood over me in a low hall in the dark, and I counted its breaths, and I did not move."),
        LINE("line","The line","survival","I held on. I followed a line through a dark with no walls, with something coming along it behind me, and I got to the end of it first."),
        OWN_LIGHT("own_light","Your own light","understanding","I let it take them. Something with my walk and my light walked beside me in the dark, and turned back halfway, and I did not follow it."),
        POLYBIUS("polybius","Polybius","survival","I stopped playing. There was a black machine at the back of an arcade with no name on it, and two men who wrote down how I did, and when it asked for me by name I walked away from it."),
        REPLACEMENT("replacement","The replacement","understanding","It wasn't mine. Something wore my companion's noises at my heels down a street of boarded houses, and I found mine shut in a crate in the one house that was open, among the ones that weren't so lucky, and I brought mine home."),
        PEOPLE_LIGHTS("people_lights","After the people lights","understanding","I was in the house, and I slept through it. Then the house asked me what I'd do about the sound downstairs, every night, and I answered it."),
        SECOND_PERSON("second_person","Second person","understanding","Somebody moved into a flat I was already standing in. They could not see me. I moved their things, and they found them, and a year went by in the airing cupboard. When the door was left on the latch, I went."),
        PLACE_FOR_YOU("place_for_you","A place for you","understanding","I was expected at a house I had never lived in. My name was on a card at the table, and somebody there was packing to leave, and before I went I decided what to do about the doors."),
        VACANT_POSSESSION("vacant_possession","Vacant possession","understanding","I helped empty a flat on moving day. Everything I carried down to the van took a little of the person who lived there, until there was one chair left and they were sitting in it. What happened to the chair was up to me."),
        LAST_SWIMMER("last_swimmer","The last swimmer","understanding","I helped close a pool. Someone was still swimming in the last lane, every length the same length on the clock, and we pulled the cover over them anyway, because the card said to. Then something walked across the cover toward me from underneath, and the attendant held the fire door, and I went."),
        DEER_ROAD("deer_road","A deer in the road","understanding","I hit a doe on a county road in the rain. A woman climbed out of her and stood up, taller than she should have, with the neck I knew from the tunnel. I got off the road."),
        STATE_ROUTE("state_route","The median","survival","I crossed four lanes of a state route on foot in the rain for a key in a mailbox, and came back between cars with nobody in them but one. Then every horn went at once, and the lights went out."),
        HOUSEHOLD("household","The household","understanding","I put their things back in order. A household went down the stairs before me, and on a landing near the bottom I counted their cups, and read my own name at the end of their list."),
        GROWING_THINGS("growing_things","Growing things","understanding","I helped a family with their Saturday chores while something came up through their yard. Their father went out to clear the back step and didn't come back in, and at supper his daughter asked whether to bring his plate up."),
        TALL_GRASS("tall_grass","The tall grass","survival","I went into the grass by a county road after a boy who said he couldn't find it. The grass moved me whenever nobody could see, until another car pulled over and I had a chance to shout to the driver."),
        MARSH_SUPPER("marsh_supper","The supper","understanding","I sat down to supper at a farmhouse at the end of a corn maze. The guest went out to look for her ride, and when I came back to the table her chair was gone and they said her ride had come."),
        LAST_CROSSING("last_crossing","The last crossing","survival","I worked three days and three nights at a flood station with a crew, for a keeper who called the roll every morning and one name more at the end of it. On the last night the river came up to the ramp, and we tried to get across."),
        PINEHOOK("pinehook","The weekend at Pinehook","understanding","I spent a weekend at a cabin by a lake where the host had planned every scare, and somebody else had planned one more. By the morning I knew who, and why, and what I had done about it."),
        THE_DRAWING("the_drawing","The drawing","understanding","I stood in a village square on a bright morning and drew a folded slip from a black box like everyone else. Mine was blank. Then a child put a stone in my hand."),
        CORNER_HOUSE("the_house_on_the_corner","The house on the corner","memory","A girl with one arm took me into the empty house on the corner, past the jars and down a corridor longer than the house. She went into the last room. I have the stories she told me about her arm."),
        BLACK_CITY("the_black_city","The city on the ice","understanding","I followed an empty camp's people up a pass to a city of carved stone, read its walls in order down a turning ramp, and outran what came up the tunnel. From the top of the pass I looked back."),
        KEPT("the_kept","The kept","release","I walked with four people a machine had kept, to food it had promised them that could not be opened. One at a time I shut my eyes and opened their doors, and it took my mouth for it."),
        LAST_ORDERS("last_orders","Last orders","survival","I played a stranger for everything on his table and won, and I left it there. When I walked out he was still looking at the seat."),
        BIKE_NIGHT("bike_night","Bike night","survival","I got out of a park on a bike with three coming after me, through a town and up into its graveyard. Where the hill gave out under the stones I rode what was left of it, and came out by the back gate."),
        // 0.4.541 (docs/PELL_HOUSE_DAWN_0_4_541.md): resolved by the account, ready only once Tilly has come out with her own name.
        PELL_HOUSE("pell_house","The Pell house","survival","I stayed three times in a house where a woman had ringed the lot with paint. On the last night my sister kept her own name in the water and came out through a gap in the line, and at first light a car came to the curb."),
        // 0.4.618 (docs/ONES_INSIDE_ACCOUNTS_0_4_618.md): resolved by the account, ready to everybody in the house before one of its four ends played out.
        ONES_INSIDE("ones_already_inside","The ones already inside","understanding","I stayed in a lodging house where one man had been made out of another, and both of them were still in it. The house came to one of its ends while I was there."),
        // 0.4.630 (docs/A_LITTLE_LONGER_0_4_630.md): resolved by the account in the room afterward, ready ten seconds after the cut.
        LITTLE_LONGER("a_little_longer","A little longer","memory","I spent an evening in a radio shop with someone who was fixing a set that kept losing its station. Then the wall by the toaster went back, and they went with it."),
        // 0.4.643 (docs/SLEEPING_KING_0_4_643.md): resolved by the account on the drawing-room's armchair, ready to a reader who said his
        // name, was there when another did, or walked off the board and left him his sleep.
        SLEEPING_KING("a_sort_of_thing","A sort of thing","understanding","I crossed a country drawn in squares to an old man asleep under a tree, and two brothers told me what I was in his dream."),
        // 0.4.666 (docs/NOT_YET_0_4_666.md): resolved by the account in the drawer under the reader's own cot, ready once they stayed down
        // to the end of a trial and the machine looked away.
        NOT_YET("not_yet","Not yet","survival","Deep in the machine there is a ward where it mends what it breaks. It would not let me die. I lay down and stayed down, whatever it did, until it looked away."),
        // 0.4.671 (docs/LAST_SEEN_0_4_671.md): resolved by the account under the reader's own folder in Nora's drawer, ready once they
        // have had the night and opened the drawer on the day after.
        LAST_SEEN("last_seen","Last seen","understanding","Children came back to a park the way they were the day they went, and I took each one the folder with their face in it. The city wanted them gone by morning. My own folder was in her drawer."),
        // 0.4.684 (docs/FALLOW_0_4_684.md): resolved by the account in the keeper's ledger under the counter by the till, ready once the
        // man who came down the road after the light had gone, the reader still at the station.
        FALLOW("fallow","Fallow","survival","A light came over the wheat and brought down a gas station. Afterward a man walked down the road wearing our faces and asked where the girl was."),
        // 0.4.721 (docs/THE_LIST_0_4_721.md): resolved by the account on the tape deck in the reader's room, ready to everyone in Lamesa
        // when the fourth night ends, and to the one who went in wherever they are.
        THE_LIST("the_list","The list","memory","Four nights in a cotton town I wore a sack over my head and carried a hay hook, and there were five names on a list."),
        // 0.4.753 (docs/WAXWORKS_0_4_753.md): resolved by the night guard's log on the security office desk, ready to everyone still on
        // the shift at six with every hour's round in the log.
        WAXWORKS("waxworks","The night shift","survival","I kept a night shift in a wax museum with a flashlight and counted the figures every hour. The plaques said twenty-three."),
        COLD_ROOM("cold_room","The back bedroom","understanding","I knelt by a bed in a cold house on a hill and read from a book, while something in the bed said my name."),
        // 0.4.778 (docs/UNTIL_EVENING_0_4_778.md): resolved by riding out of Lowry Transfer; 0.4.794, by being eaten there (LowryPick); 0.4.795,
        // by walking on into the snow past the cut (LowrySnow). Walking the cut and coming back resolves nothing.
        // 0.4.807 (docs/REPAIR_VISIT_0_4_807.md): resolved by the account on the hall stand, ready to everyone in the house when the stopcock
        // is turned, and to a reader who goes out of the front door with the water still running after a repair.
        // 0.4.808 (docs/OTHER_PLATFORM_0_4_808.md): resolved by the account by the exit gate, or on the near platform for a reader who
        // came down onto the far one, once the reader is out of the train on the platform they were crossing to.
        // 0.4.809 (docs/NIGHT_COLLECTION_0_4_809.md): resolved by the account on the alley wall, once the reader has gone into the alley past
        // number 7: with the bins back, with something let out of the truck, or walking away while it still worked.
        // 0.4.810 (docs/GOOD_NIGHT_OUT_0_4_810.md): resolved by the account by the onward door on the back lot, once the reader has stepped
        // out of the club: having got someone out, having killed him, having seen him go into the trees, or simply having got out.
        // 0.4.814 (docs/OFF_SEASON_0_4_814.md): resolved by the bill on the hall table, after the one quiet night: the whistle in the sea,
        // nothing let it feed, or another reader woke them in time.
        // 0.4.819 (docs/HE_DID_IT_0_4_819.md, after Shirley Jackson's "Charles"): resolved by the page from Bea's drawing pad on the hall
        // table, once the sitter has gone down the hall past the kitchen doorway on the way out.
        HE_DID_IT("he_did_it","He did it","survival","I babysat a little girl for an evening. Whatever went wrong, she said her friend did it. Nobody else was there."),
        OFF_SEASON("off_season","Off season","survival","I stayed at a guesthouse by the sea out of season. There were two beds in my room, and something used the other one."),
        GOOD_NIGHT_OUT("good_night_out","A good night out","survival","I was in a social club at closing time. A man danced with his wife and said he felt better than he had in years."),
        NIGHT_COLLECTION("night_collection","The night collection","understanding","I walked down a dark street while a refuse truck worked its way along it. Something inside the truck answered every house."),
        OTHER_PLATFORM("other_platform","The other platform","survival","I came down onto an empty platform. Across the line somebody stood under a broken light, and the only way across was through the train."),
        REPAIR_VISIT("repair_visit","The repair visit","understanding","I went to a row house to mend a leak. Every repair I made moved the water somewhere else, and the tenant kept moving dinner."),
        UNTIL_EVENING("until_evening","Until evening","survival","I rode a night coach into a snowstorm and stepped down at a terminal where the road had closed. The board counted nineteen days. My receipt was dated the night I rode in.");
        public final String id, title, kind, text;
        Story(String id,String title,String kind,String text){this.id=id;this.title=title;this.kind=kind;this.text=text;}
        public static @Nullable Story of(String id){for(Story story:values())if(story.id.equals(id))return story;return null;}
    }
    private WitnessAccount(){}
    /**
     * Seventy-five percent of shipped Witness stories, rounded up as the pool grows, but never more than CAP. 0.4.684 (owner, November 17):
     * the bar stays where it was approved as the hardest ending (33 of 43, October 7) instead of climbing with every vignette added.
     */
    public static final int CAP=33;
    public static int requiredForPoolSize(int availableStories){return Math.min(CAP,(3*availableStories+3)/4);}
    public static CompoundTag record(LabyrinthData data,UUID player){return data.stateEntry(STATE,player.toString());}
    private static void save(LabyrinthData data,UUID player,CompoundTag record){
        data.setStateEntry(STATE,player.toString(),record);
    }
    /** 0.4.162: who of the reader's party had come through before them, and who was still in the scene, kept beside the story. */
    static void company(LabyrinthData data,UUID player,Story story,List<String> ahead,List<String> behind){
        CompoundTag record=record(data,player),company=record.getCompound("Company"),mine=new CompoundTag();
        mine.put("Ahead",names(ahead));mine.put("Behind",names(behind));company.put(story.id,mine);record.put("Company",company);save(data,player,record);
    }
    private static net.minecraft.nbt.ListTag names(List<String> names){var list=new net.minecraft.nbt.ListTag();for(var name:names)list.add(net.minecraft.nbt.StringTag.valueOf(name));return list;}
    private static List<String> names(CompoundTag tag,String key){var list=tag.getList(key,net.minecraft.nbt.Tag.TAG_STRING);var out=new ArrayList<String>();for(int i=0;i<list.size();i++)out.add(list.getString(i));return out;}
    public static boolean has(LabyrinthData data,UUID player,Story story){return record(data,player).getCompound("Stories").contains(story.id);}
    public static int count(LabyrinthData data,UUID player){
        CompoundTag stories=record(data,player).getCompound("Stories");int count=0;
        for(Story story:Story.values())if(stories.contains(story.id))count++;return count;
    }
    /** Arrival records a beginning only for this actual participant, never a resolution. */
    public static void begin(ServerPlayer player,LabyrinthPlace place){
        Story story=Story.of(place.id());
        if(story==null||player.isSpectator()||!player.isAlive()||FinaleProgress.terminal(FinaleProgress.phase(player.server,player.getUUID())))return;
        LabyrinthData data=LabyrinthData.get(player.server);CompoundTag own=record(data,player.getUUID()),begun=own.getCompound("Begun");
        if(begun.getBoolean(story.id)||has(data,player.getUUID(),story))return;
        begun.putBoolean(story.id,true);own.put("Begun",begun);save(data,player.getUUID(),own);updateBook(player,false);
    }
    public static boolean begun(LabyrinthData data,UUID player,Story story){
        LabyrinthPlace place=LabyrinthPlace.byId(story.id);
        return record(data,player).getCompound("Begun").getBoolean(story.id)
                ||place!=null&&data.visited(player).contains(place.id())
                ||HouseExperience.record(data,player).getCompound("Retreats").getInt(story.id)>0;
    }
    private static Set<String> kinds(LabyrinthData data,UUID player){
        Set<String> kinds=new HashSet<>();CompoundTag stories=record(data,player).getCompound("Stories");
        for(Story story:Story.values())if(stories.contains(story.id))kinds.add(story.kind);return kinds;
    }
    private static String words(int n){
        String[] small={"no","one","two","three","four","five","six","seven","eight","nine","ten","eleven","twelve","thirteen","fourteen","fifteen","sixteen","seventeen","eighteen","nineteen"};
        if(n<20)return small[n];String[] tens={"","","twenty","thirty","forty","fifty","sixty","seventy","eighty","ninety"};
        if(n>=100)return Integer.toString(n);return tens[n/10]+(n%10==0?"":"-"+small[n%10]);
    }
    static String progress(LabyrinthData data,UUID player){
        int n=count(data,player);
        if(ready(data,player))return "The account holds together. The passage at the cell can be read.";
        if(n>=REQUIRED)return "Enough rooms have ended. Their endings are too much alike.";
        if(n*10>=REQUIRED*9)return "Only a few gaps remain.";
        if(n*3>=REQUIRED*2)return "Most of the account is here.";
        if(n*3>=REQUIRED)return "The account is taking shape.";
        return "Much of the account is still unwritten.";
    }
    public static boolean ready(LabyrinthData data,UUID player){
        CompoundTag stories=record(data,player).getCompound("Stories");Set<String> kinds=new HashSet<>();int count=0;
        for(Story story:Story.values())if(stories.contains(story.id)){count++;kinds.add(story.kind);}
        return count>=REQUIRED&&kinds.size()>=2;
    }
    public static boolean resolve(LabyrinthData data,UUID player,Story story,String outcome){
        if(has(data,player,story))return false;
        CompoundTag record=record(data,player),stories=record.getCompound("Stories");
        stories.putString(story.id,outcome);record.put("Stories",stories);
        // 0.4.105: the order rooms ended in, so the account reads as this reader's own journey.
        var order=record.getList("Order",net.minecraft.nbt.Tag.TAG_STRING);order.add(net.minecraft.nbt.StringTag.valueOf(story.id));record.put("Order",order);
        save(data,player,record);ExpeditionRhythm.request(data,player);
        // 0.4.543: after the Pell house failed them, what a reader does later goes into their journal, twisted, in their own hand.
        PellEntries.resolved(data,player,story);
        return true;
    }
    /** 0.4.146: a reader who was part of a shared vignette some other way than acting; their role and who acted are kept with the story. */
    public static boolean resolve(LabyrinthData data,UUID player,Story story,String outcome,VignetteRole role,String actor){
        if(!resolve(data,player,story,outcome))return false;
        if(role==VignetteRole.ACTOR)return true;
        CompoundTag record=record(data,player),roles=record.getCompound("Roles"),mine=new CompoundTag();
        mine.putString("Role",role.id());mine.putString("Actor",actor);roles.put(story.id,mine);record.put("Roles",roles);save(data,player,record);return true;
    }
    /** How this reader was part of the story's ending; every account before 0.4.146 is an actor's. */
    public static VignetteRole role(LabyrinthData data,UUID player,Story story){
        var mine=record(data,player).getCompound("Roles").getCompound(story.id);return mine.contains("Role")?VignetteRole.of(mine.getString("Role")):VignetteRole.ACTOR;
    }
    public static void resolve(ServerPlayer player,Story story,String outcome){
        if(resolved(player,story,outcome,VignetteRole.ACTOR,"")){VignetteThreads.company(player,story);VignetteThreads.ended(player,story,outcome);}
    }
    /** A shared vignette's ending as this reader saw it: they watched, joined partway, or came back to its aftermath. */
    public static void resolveAs(ServerPlayer player,Story story,String outcome,VignetteRole role,String actor){resolved(player,story,outcome,role,actor);}
    private static boolean resolved(ServerPlayer player,Story story,String outcome,VignetteRole role,String actor){
        if(player.isSpectator()||FinaleProgress.terminal(FinaleProgress.phase(player.server,player.getUUID())))return false;
        LabyrinthData data=LabyrinthData.get(player.server);
        if(!resolve(data,player.getUUID(),story,outcome,role,actor))return false;
        CompoundTag stories=record(data,player.getUUID()).getCompound("Stories");Set<String> kinds=new HashSet<>();
        for(Story s:Story.values())if(stories.contains(s.id))kinds.add(s.kind);
        io.github.knaitoe.theoldesthouse.house.PlaytestLog.event(player,"story_resolve","story",story.id,"kind",story.kind,"outcome",outcome,"role",role.id(),"count",count(data,player.getUUID()),"kinds",kinds.size(),"ready",ready(data,player.getUUID()));
        updateBook(player,true);
        io.github.knaitoe.theoldesthouse.journal.CoAuthor.ended(player,story);
        io.github.knaitoe.theoldesthouse.journal.Grounding.ended(player,story);
        // 0.4.199: the twenty rooms that gave nothing to carry out now give an artifact that does something (Artifacts).
        Artifacts.ended(player,story,outcome);
        // 0.4.824: and what their hands did there, to be done once more in the House (HouseAbilities).
        HouseAbilities.ended(player,story,outcome);
        player.displayClientMessage(Component.literal(ready(data,player.getUUID())
                ?"A passage in your account is readable now. It describes a cell."
                :"You can set this part of the account down now."),false);
        HouseAdvancements.sync(player);
        // 0.4.758: the story's pieces, and its keepsake the first time (docs/BUILDING_OUTSIDE_0_4_758.md).
        StoryPieces.ended(player,story);
        return true;
    }
    /**
     * Resolved stories in the order this reader ended them (0.4.105). Records older than that order have no list, so their
     * stories follow, as before, in the order the House added them.
     */
    public static List<Story> inOrder(CompoundTag record){
        var ordered=new ArrayList<Story>();var order=record.getList("Order",net.minecraft.nbt.Tag.TAG_STRING);
        for(int i=0;i<order.size();i++){Story story=Story.of(order.getString(i));if(story!=null&&!ordered.contains(story))ordered.add(story);}
        for(Story story:Story.values())if(!ordered.contains(story))ordered.add(story);
        return ordered;
    }
    public static boolean readPlay(LabyrinthData data,UUID player){return record(data,player).getBoolean("ReadPlay");}
    public static void markRead(LabyrinthData data,UUID player){
        if(!ready(data,player))return;CompoundTag record=record(data,player);record.putBoolean("ReadPlay",true);save(data,player,record);
    }
    public static boolean ownedBook(ItemStack stack,UUID player){
        CustomData custom=stack.get(DataComponents.CUSTOM_DATA);return custom!=null&&custom.copyTag().hasUUID(BOOK_OWNER)
                &&player.equals(custom.copyTag().getUUID(BOOK_OWNER));
    }
    public static ItemStack book(LabyrinthData data,UUID player,String name,boolean epilogue){
        List<Component> pages=new ArrayList<>();
        // 0.4.159: the House opens the account by reciting the reader's habits back to them, in its own plain type.
        for(String page:HouseReadProse.pages(HouseReadProse.opening(data,player)))pages.add(HouseWriting.page(HouseWriting.WritingStyle.PLAIN,page));
        pages.add(HouseWriting.page(HouseWriting.WritingStyle.WILL,
                "AN ACCOUNT\n\nI am writing down what I saw, before I begin remembering something else.\n\nThere are still gaps."));
        int resolved=count(data,player);
        pages.add(HouseWriting.page(HouseWriting.WritingStyle.WILL,"THE ACCOUNT SO FAR\n\nI have heard "+words(resolved)
                +(resolved==1?" room":" rooms")+" to the end.\n\n"+progress(data,player)));
        for(String marks:TrialMarks.pages(data,player))pages.add(HouseWriting.page(HouseWriting.WritingStyle.WILL,marks));
        Set<String> kinds=kinds(data,player);
        if(kinds.size()==1){String missing=switch(kinds.iterator().next()){
            case "survival"->"Everything here ends with me surviving.";
            case "understanding"->"Everything here ends with me understanding something.";
            case "memory"->"Everything here ends with something remembered.";
            case "connection"->"Everything here ends with someone answering.";
            default->"Everything here ends with something let go.";};
            pages.add(HouseWriting.page(HouseWriting.WritingStyle.WILL,"OTHER ENDINGS\n\n"+missing+"\n\nThe account needs another kind of ending."));
        }
        CompoundTag stories=record(data,player).getCompound("Stories");
        for(Story story:inOrder(record(data,player)))if(stories.contains(story.id)){
            String text=stories.getString(story.id).equals("aftermath")
                    ?"Someone reached this room before me. I examined what remained.\n\n"+switch(story){
                        case FLOORBOARDS->"The board was gone. The floor was quiet. There had been somebody waiting beside the bed.";
                        case CLAP->"The wardrobe stood open. The game had ended here. Something had been left inside it.";
                        case HARRIGAN->"The casket was closed. I remembered the study, and the chair where someone had listened.";
                        case MODEL_HOME->"The tree was inside the window. The glass had failed to keep the world outside.";
                        case DROWNED_TOWN->"The church roof was open. The voice below had reached the air. I could hear it from the bank.";
                        case PRESERVED_CAVE->"The pews were empty. The people who had faced the water were standing on its bank. The canoe remained at the back.";
                        case SHALLOWS->"The shore remembered who had been there.";
                        case PHONE_CANOE->"The recording kept looking at the sky.";
                        case TED_CAVER->"The line still descended into the small passage.";
                        case GOATMAN->"The door was closed. The table had too few places.";
                        case ZAMPANO->"The windows stayed sealed. The gouges remained beside the trunk.";
                        case WHALE->"The post had been collected. One pigeonhole was empty in a different way from the others.";
                        case BARN_WELL->"Two pairs of initials remained below the cover.";
                        case PLAIN->"A bird still circled beyond the dunes.";
                        case HOSPITAL->"The chair remained beside the empty incubator.";
                        case HOLLOWAY->"The supplies had been counted. The service latch was still worn.";
                        case MOTHER->"The shelves remained, but she had stopped keeping the things upon them.";
                        case SEANCE->"The chairs were empty. A name had been written below a photograph that was missing.";
                        case WALLPAPER->"The plaster showed through four seams. Someone had kept the pages the room was meant to conceal.";
                        case HOTEL->"The second place was empty. The desk still held the missing things. The heating plant had been attended.";
                        default->story.text;
                    }:story==Story.UNTIL_EVENING?LowryAccount.witness(LiteraryVignettes.personal(data,player,LabyrinthPlace.UNTIL_EVENING),story.text):story==Story.PEOPLE_LIGHTS?PeopleLightsTexts.witness(LiteraryVignettes.personal(data,player,LabyrinthPlace.PEOPLE_LIGHTS),stories.getString(story.id)):story==Story.HOTEL?HotelTexts.witness(stories.getString(story.id)):story==Story.ONES_INSIDE?LodgingTexts.witness(stories.getString(story.id)):story==Story.SLEEPING_KING?KingTexts.witness(stories.getString(story.id)):story==Story.LITTLE_LONGER?LongerTexts.witness(LiteraryVignettes.personal(data,player,LabyrinthPlace.LITTLE_LONGER)):story==Story.BORRASCA?BorrascaTexts.witness(LiteraryVignettes.personal(data,player,LabyrinthPlace.BORRASCA)):story==Story.LAKE_HOUSE?LakeHousePartner.witness(LiteraryVignettes.personal(data,player,LabyrinthPlace.LAKE_HOUSE),story.text):story==Story.SHALLOWS?Shallows.witness(Shallows.personal(data,player),story.text):story==Story.CHILD_ROOM?ChildRoom.witness(LiteraryVignettes.personal(data,player,LabyrinthPlace.CHILD_ROOM),story.text):story==Story.GOATMAN?GoatmanVignette.witness(GoatmanVignette.personal(data,player),story.text):story==Story.PELL_HOUSE?PellTexts.witness(LiteraryVignettes.personal(data,player,LabyrinthPlace.PELL_HOUSE),story.text):story==Story.LAST_CROSSING?LastCrossingTexts.witness(LiteraryVignettes.personal(data,player,LabyrinthPlace.LAST_CROSSING),story.text):story==Story.PLACE_FOR_YOU?PlaceForYouSelf.witness(LiteraryVignettes.personal(data,player,LabyrinthPlace.PLACE_FOR_YOU),PlaceForYouAge.witness(LiteraryVignettes.personal(data,player,LabyrinthPlace.PLACE_FOR_YOU),story.text)):story.text;
            // 0.4.826: a flat emptied together had one last chair, and it was up to one of them.
            if(story==Story.VACANT_POSSESSION)text=VacantTexts.witness(LiteraryVignettes.personal(data,player,LabyrinthPlace.VACANT_POSSESSION),text);
            // Accounts written before 0.4.66 heard the institute end in its middle attic; their words stay theirs.
            boolean attic=story==Story.WHALE&&stories.getString(story.id).equals("read_the_final_page");
            if(attic)text=LEGACY_WHALE;
            // 0.4.146: a reader who watched, joined partway or came back afterwards reads the account drafted for that.
            var role=role(data,player,story);var scene=SharedVignettes.drafted(LabyrinthPlace.byId(story.id));
            if(role!=VignetteRole.ACTOR&&scene!=null){var drafted=scene.line(role,stories.getString(story.id),record(data,player).getCompound("Roles").getCompound(story.id).getString("Actor"));if(drafted!=null)text=drafted;}
            // 0.4.194: what happened afterwards, from the reader's own records: trades, what followed them, what the manor kept.
            if(!attic)text=text+AccountAfterwards.coda(data,player,story);
            // 0.4.162: a reader who came through a scene with others closes on who went ahead of them and who was still in it.
            var together=SharedVignettes.together(LabyrinthPlace.byId(story.id));var company=record(data,player).getCompound("Company").getCompound(story.id);
            if(together!=null&&role==VignetteRole.ACTOR&&!company.isEmpty()&&!stories.getString(story.id).equals("aftermath"))
                text=text+" "+together.coda(data,player,stories.getString(story.id),names(company,"Ahead"),names(company,"Behind"));
            // 0.4.580: a room's account runs on over as many pages as it needs. It was one page whatever its length, and the game draws
            // nothing past a page's fourteenth line.
            for(String page:BookPages.split(HouseWriting.WritingStyle.WILL,attic?"The undated letter":story.title,text))
                pages.add(HouseWriting.page(HouseWriting.WritingStyle.WILL,page));
        }
        for(Story story:Story.values())if(!stories.contains(story.id)&&begun(data,player,story)){
            boolean left=HouseExperience.record(data,player).getCompound("Retreats").getInt(story.id)>0;
            pages.add(HouseWriting.page(HouseWriting.WritingStyle.WILL,story.title+"\n\n"
                    +(left?"I left before I heard the end.":"I crossed its threshold. I have not heard how it ends.")
                    +"\n\nI have left this part unfinished."));
        }
        int n=resolved;
        pages.add(HouseWriting.page(HouseWriting.WritingStyle.ZAMPANO,
                "A PLAY WITHOUT AN AUDIENCE\n\nTHE PRISONER: They draw a monster so that nobody will ask who locked the door.\n\nTHE KEEPER: ")
                .copy().append(Component.literal("There is no one inside.").withStyle(s->s.withColor(0xA52A2A).withStrikethrough(true))));
        if(n>0)pages.add(HouseWriting.page(HouseWriting.WritingStyle.ZAMPANO,
                "THE PRISONER: Who remembers the room when its door is closed?\n\n[The next line has been crossed out.]"));
        if(n>=2)pages.add(HouseWriting.page(HouseWriting.WritingStyle.ZAMPANO,
                "THE WITNESS: I stayed long enough to hear the end.\n\nTHE KEEPER: ")
                .copy().append(Component.literal("There is no one inside.").withStyle(s->s.withColor(0xA52A2A).withStrikethrough(true))));
        if(ready(data,player)){
            pages.add(HouseWriting.page(HouseWriting.WritingStyle.ZAMPANO,
                    "THE WITNESS: There is someone inside.\n\n[The weapon is laid beside the cell. The witness bows, with both hands empty, and opens the door.]"));
            pages.add(HouseWriting.page(HouseWriting.WritingStyle.WILL,
                    "The weapon is the original. The old man can tell you which.\n\nRead the play at the cell's lectern. Do what it says to do.\n\nLeave the door open."));
        }
        if(epilogue){
            // 0.4.199: the way up was shorter than the way down (StaircaseAscent), and Will, who measures, noticed.
            boolean shorter=data.stateEntry(FinaleProgress.STATE,player.toString()).getInt("AscentLifts")>0;
            pages.add(HouseWriting.page(HouseWriting.WritingStyle.WILL,
                    "I returned with what I carried.\n\nI left space for what passed me on the stairs. I can say what I did. I cannot say what the House is."));
            if(shorter)pages.add(HouseWriting.page(HouseWriting.WritingStyle.WILL,
                    "There were fewer coming up."));
            pages.add(HouseWriting.page(HouseWriting.WritingStyle.ZAMPANO,
                    "From inside the cell\n\n[A different hand. No signature follows.]\n\nA door opens. Someone stays to listen.\n\n[Below: Who wrote this? No answer.]"));
        }
        ItemStack book=HouseWriting.book(epilogue?"The completed account":"An account",name,pages);
        CustomData.update(DataComponents.CUSTOM_DATA,book,tag->tag.putUUID(BOOK_OWNER,player));return book;
    }
    public static void updateBook(ServerPlayer player,boolean give){
        List<Integer> slots=new ArrayList<>();
        for(int i=0;i<player.getInventory().getContainerSize();i++)if(ownedBook(player.getInventory().getItem(i),player.getUUID()))slots.add(i);
        boolean cursor=ownedBook(player.containerMenu.getCarried(),player.getUUID()),found=!slots.isEmpty()||cursor;
        if(!give&&!found)return;
        ItemStack book=book(LabyrinthData.get(player.server),player.getUUID(),player.getGameProfile().getName(),false);
        for(int slot:slots)player.getInventory().setItem(slot,book.copy());
        if(cursor)player.containerMenu.setCarried(book.copy());
        if(give&&!found&&!player.getInventory().add(book))player.drop(book,false);
        player.inventoryMenu.broadcastChanges();
    }
    @SubscribeEvent public static void login(net.neoforged.neoforge.event.entity.player.PlayerEvent.PlayerLoggedInEvent event){
        if(event.getEntity() instanceof ServerPlayer player&&!player.isSpectator()
                &&!FinaleProgress.terminal(FinaleProgress.phase(player.server,player.getUUID())))updateBook(player,false);
    }
    public static void onArrive(ServerPlayer player,LabyrinthPlace place){
        LabyrinthData data=LabyrinthData.get(player.server);Story story=Story.of(place.id());
        if(story==null||LiteraryRooms.isLiterary(place)||place==LabyrinthPlace.HOTEL||NovelVignettes.isNovel(place)||ClassicsVignettes.isClassic(place)||!data.isCompleted(place.id())||has(data,player.getUUID(),story))return;
        // A reader in a copy has a story of their own there: the world's finished one is the original's alone.
        if(SceneInstances.copyable(place)&&SceneInstances.of(player,place)>0)return;
        String prop=switch(story){case FLOORBOARDS->"the exposed space beneath the loose board";
            case CLAP->"the open wardrobe";case HARRIGAN->"the casket";case MODEL_HOME->"the child's window";
            case DROWNED_TOWN->"the church's open roof hatch";case PRESERVED_CAVE->"the canoe behind the empty pews";case SHALLOWS->"the bank";case PHONE_CANOE->"the canoe";case GOATMAN->"the trailer door";case TED_CAVER->"the cave landing";case ZAMPANO->"the survey";case WHALE->"the pigeonholes";case BARN_WELL->"the well";case PLAIN->"the distant shape";case HOSPITAL->"the dawn chart";case HOLLOWAY->"the service latch";case MOTHER->"the keeper's record";case SEANCE->"the family album";case WALLPAPER->"the collected pages";case HOTEL->"the closing account";default->"the closing account";};
        player.displayClientMessage(Component.literal("Someone reached the end before you. What they left is at "+prop+"."),false);
    }
    /** Later explorers must inspect a resolved room's ending prop themselves. */
    public static boolean aftermathTarget(LabyrinthData data,LabyrinthPlace place,BlockPos base,BlockPos at){
        if(!data.isCompleted(place.id()))return false;BlockPos rel=at.subtract(base);
        return switch(place){
            case FLOORBOARDS->rel.equals(TellTaleFloorboards.LOOSE_BOARD.below());
            case HIDE_AND_CLAP->{CompoundTag state=data.state(HideAndClap.ID);
                if(!state.getBoolean("Opened")||!state.contains("Wardrobe"))yield false;
                BlockPos wardrobe=BlockPos.of(state.getLong("Wardrobe"));yield rel.equals(wardrobe)||rel.equals(wardrobe.above());}
            case HARRIGAN->rel.distManhattan(HarriganVignette.CASKET)<=1;
            case MODEL_HOME->rel.equals(ModelHome.WINDOW)||rel.equals(ModelHome.WINDOW.above());
            case DROWNED_TOWN->data.state(DrownedTown.ID).getBoolean("RoofOpened")&&rel.equals(DrownedTown.ROOF_HATCH);
            case PRESERVED_CAVE->IndianLakeProgress.deadOnShore(data)&&rel.distManhattan(PreservedCave.CANOE)<=1;
            default->false;
        };
    }
    @SubscribeEvent(priority=EventPriority.HIGH) public static void inspect(PlayerInteractEvent.RightClickBlock event){
        if(!(event.getEntity() instanceof ServerPlayer player)||player.isSpectator()||event.getHand()!=InteractionHand.MAIN_HAND
                ||!player.serverLevel().dimension().equals(HouseDimensions.INTERIOR))return;
        BlockPos origin=HouseSavedData.get(player.server).houseOrigin();if(origin==null)return;
        LabyrinthData data=LabyrinthData.get(player.server);
        if(event.getPos().equals(FinaleArchitecture.lectern(origin))&&player.serverLevel().getBlockEntity(event.getPos()) instanceof LecternBlockEntity){
            // Each reading is generated from this explorer's evidence, and is theirs alone: two at the stand have each their own pages before
            // them (0.4.834). Once their ending has begun, or is behind them, it is there to read and nothing more.
            var phase=FinaleProgress.phase(player.server,player.getUUID());boolean over=FinaleProgress.terminal(phase),choosing=!over&&!FinaleProgress.committed(phase);
            if(choosing&&!ready(data,player.getUUID()))ExpeditionRhythm.refuse(player,event.getPos(),"witness_lectern",progress(data,player.getUUID())+" Hear more rooms to their end.");
            event.setCanceled(true);event.setCancellationResult(InteractionResult.SUCCESS);
            OpenBooks.own(player,event.getPos(),FinaleArchitecture::play,book(data,player.getUUID(),player.getGameProfile().getName(),over));
            if(choosing){markRead(data,player.getUUID());updateBook(player,true);}return;
        }
        LabyrinthPlace place=LabyrinthPlaces.placeAt(origin,player.blockPosition());
        if(place==null||Story.of(place.id())==null)return;
        // 0.4.844: a bare hand is enough for whoever has not got the story yet, and it need not be told to crouch.
        if(!player.isShiftKeyDown()&&!(player.getMainHandItem().isEmpty()&&!has(data,player.getUUID(),Story.of(place.id()))))return;
        // 0.4.826: once somebody has let her go there is nobody in the den to meet. Her record on its stand is what is left of her.
        boolean gone=place==LabyrinthPlace.MOTHER_DEN&&player.getMainHandItem().isEmpty()&&MotherCollection.get(player.server).banished()&&event.getPos().equals(LabyrinthPlaces.base(origin,place).offset(MotherOfStrays.RECORD));
        if(gone||aftermathTarget(data,place,LabyrinthPlaces.base(origin,place),event.getPos())){
            resolve(player,Story.of(place.id()),"aftermath");event.setCanceled(true);event.setCancellationResult(InteractionResult.SUCCESS);
        }
    }
}
