package io.github.knaitoe.theoldesthouse.labyrinth;

import java.util.HashMap;
import java.util.Map;
import javax.annotation.Nullable;

/**
 * What each vignette is after: the title of its source and who it comes from. Read by the testing panel
 * ({@code VignettePanelScreen}), which names its buttons this way. Where a source gives several vignettes, the title names the
 * part ("Indian Lake: the shallows"). The owner's own stories, and the House's, name themselves.
 */
public final class VignetteSources {
    public record Source(String title,String by){}
    private static final Map<String,Source> SOURCES=new HashMap<>();
    private static final String OWNER="the owner's story",HOUSE="original to the House",POE="Edgar Allan Poe",HOL="Mark Z. Danielewski",
            SGJ="Stephen Graham Jones",TREMBLAY="Paul Tremblay",KING="Stephen King",JACKSON="Shirley Jackson",KLIEWER="Marcus Kliewer",ENRIQUEZ="Mariana Enríquez";
    private static void put(String id,String title,String by){if(SOURCES.put(id,new Source(title,by))!=null)throw new IllegalStateException("Two sources for "+id);}
    static {
        put("floorboards","The Tell-Tale Heart",POE);
        put("masque","The Masque of the Red Death",POE);
        put("usher","The Fall of the House of Usher",POE);
        put("red_room","The Haunting of Hill House: the Red Room","the series, after "+JACKSON);
        put("hill_nursery","The Haunting of Hill House: the nursery","the series, after "+JACKSON);
        put("bly_route","The Haunting of Bly Manor","the series, after Henry James");
        put("hide_and_clap","The Conjuring","the film");
        put("model_home","Poltergeist","the film");
        put("seance","The Others","the film");
        put("miniatures","Hereditary","the film");
        put("child_room","Skinamarink","the film");
        put("crimson_hall","Crimson Peak","the film");
        put("pell_house","Bring Her Back","the film");
        put("wallpaper_nursery","The Yellow Wallpaper","Charlotte Perkins Gilman");
        put("winchester","The Winchester House","the house in San Jose");
        put("hotel","The Shining: the hotel",KING);
        put("harrigan","Mr. Harrigan's Phone",KING);
        put("tall_grass","In the Tall Grass",KING+" and Joe Hill");
        put("zampano_courtyard","House of Leaves: Zampanò's courtyard",HOL);
        put("whale","House of Leaves: the Whalestoe letters",HOL);
        put("barn_well","House of Leaves: the barn and the well",HOL);
        put("plain","House of Leaves: the plain",HOL);
        put("hospital","House of Leaves: the hospital",HOL);
        put("karen_room","House of Leaves: Karen's room",HOL);
        put("holloway_camp","House of Leaves: Holloway's camp",HOL);
        put("closing_hall","House of Leaves: the closing hall",HOL);
        put("storeroom","House of Leaves: Johnny's storeroom",HOL);
        put("stillness","House of Leaves: the growl",HOL);
        put("line","House of Leaves: the line",HOL);
        put("own_light","House of Leaves: your own light",HOL);
        put("drowned_town","Indian Lake: Drowned Town",SGJ);
        put("preserved_cave","Indian Lake: the preserved dead",SGJ);
        put("shallows","Indian Lake: the shallows",SGJ);
        put("phone_canoe","Indian Lake: the phone in the canoe",SGJ);
        put("elk_carcasses","Indian Lake: the elk carcasses",SGJ);
        put("costume_night","Indian Lake: costume night",SGJ);
        put("movie_night","Indian Lake: movie night",SGJ);
        put("winter_lake","Indian Lake: winter",SGJ);
        put("camp_blood","Indian Lake: Camp Blood",SGJ);
        put("elk_lot","The Only Good Indians: the parking lot",SGJ);
        put("elk_fan","The Only Good Indians: the elk",SGJ);
        put("mapping_interior","Mapping the Interior",SGJ);
        put("holy_rabbit","Father, Son, Holy Rabbit",SGJ);
        put("confession","The Buffalo Hunter Hunter",SGJ);
        put("people_lights","After the People Lights Have Gone Off",SGJ);
        put("the_list","I Was a Teenage Slasher",SGJ);
        put("devils_rock","Disappearance at Devil's Rock",TREMBLAY);
        put("wheel","A Haunted House Is a Wheel Upon Which Some Are Broken",TREMBLAY);
        put("ghosts_set","A Head Full of Ghosts",TREMBLAY);
        put("end_world_cabin","The Cabin at the End of the World",TREMBLAY);
        put("growing_things","Growing Things",TREMBLAY);
        put("family_copy","We Used to Live Here: the visits",KLIEWER);
        put("old_cabin","We Used to Live Here: the old man's cabin",KLIEWER);
        put("three_fingers","The Monkey's Paw","W. W. Jacobs");
        put("lake_house","A House at the Bottom of a Lake","Josh Malerman");
        put("borrasca","Borrasca","C. K. Walker");
        put("goatman","Anansi's Goatman","the web story");
        put("ted_caver","Ted the Caver","the web story");
        put("god_of_the_pitt","Ted the Caver: the God of the Pitt","the web story");
        put("left_right","The Left/Right Game","the web serial");
        put("dead_air","Candle Cove: the dead air broadcast","after Kris Straub");
        put("polaroid_trail","Penpal: the balloon trail","Dathan Auerbach");
        put("polybius","Polybius","the arcade legend");
        put("the_drawing","The Lottery",JACKSON);
        put("he_did_it","Charles",JACKSON);
        put("the_house_on_the_corner","Adela's House",ENRIQUEZ);
        put("last_seen","Kids Who Come Back",ENRIQUEZ);
        put("the_black_city","At the Mountains of Madness","H. P. Lovecraft");
        put("the_kept","I Have No Mouth, and I Must Scream","Harlan Ellison");
        put("not_yet","I Have No Mouth, and I Must Scream: the ward","Harlan Ellison");
        put("fallow","Swan Song: the opening","Robert R. McCammon");
        put("a_sort_of_thing","Through the Looking-Glass","Lewis Carroll");
        put("off_season","The Horla; Oh, Whistle, and I'll Come to You","Guy de Maupassant and M. R. James");
        put("last_orders","Last orders","after Rip Van Winkle, the Ancient Mariner and a saloon tale");
        put("mother_of_strays","The Mother of Strays",HOUSE);
        put("nightclub","The nightclub",HOUSE);
        put("way_out","The way out",HOUSE);
        put("feet_up","Feet Up",HOUSE);
        put("work_print","Work Print: the cursed film",HOUSE);
        put("replacement","The replacement",HOUSE);
        put("bike_night","Bike Night",HOUSE);
        put("starward","Starward",HOUSE);
        put("second_person","Second Person",HOUSE);
        put("whistlers","The Whistlers in the Pines",OWNER);
        put("painted_interior","The Boarded House",OWNER);
        put("second_waitress","The Blue-Light Diner",OWNER);
        put("tunnel_periphery","The Stooping Giant",OWNER);
        put("missing_sleep","The Split-Feed Bedroom",OWNER);
        put("layered_man","The Unbuttoned Basement",OWNER);
        put("motion_light","The Buzzer Threshold",OWNER);
        put("backseat","The Backseat",OWNER);
        put("silo","The Silo",OWNER);
        put("dare_in_the_dark","Bloody Mary: Third Floor Girls'",OWNER);
        put("last_swimmer","The Last Swimmer",OWNER);
        put("vacant_possession","Vacant Possession",OWNER);
        put("place_for_you","A Place for You",OWNER);
        put("deer_road","A Deer in the Road",OWNER);
        put("state_route","State Route 9",OWNER);
        put("marsh_supper","The Supper",OWNER);
        put("last_crossing","The Last Crossing",OWNER);
        put("pinehook","Last Weekend at Pinehook",OWNER);
        put("ones_already_inside","The Ones Already Inside",OWNER);
        put("a_little_longer","A Little Longer",OWNER);
        put("waxworks","The Waxworks",OWNER);
        put("cold_room","The Exorcist: the cold room","after William Peter Blatty");
        put("until_evening","Until Evening",OWNER);
        put("tether","Tether",OWNER);
        put("repair_visit","The Repair Visit",OWNER);
        put("other_platform","The Other Platform",OWNER);
        put("night_collection","The Night Collection",OWNER);
        put("good_night_out","A Good Night Out",OWNER);
    }
    private VignetteSources(){}

    /** The source of the vignette with this id, or null for a hall, a quiet room or anything else that is not a vignette. */
    public static @Nullable Source of(String id){return SOURCES.get(id);}
}
