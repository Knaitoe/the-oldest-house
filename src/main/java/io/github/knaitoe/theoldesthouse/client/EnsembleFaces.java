package io.github.knaitoe.theoldesthouse.client;

import com.mojang.blaze3d.vertex.PoseStack;
import io.github.knaitoe.theoldesthouse.TheOldestHouse;
import io.github.knaitoe.theoldesthouse.labyrinth.*;
import java.util.HashMap;
import java.util.Map;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.resources.ResourceLocation;

/**
 * The Pell face layer's other casts. Index by the skin actually drawn, including alternate
 * clothing, the borrowed faces in Fallow and each stage of hunger at Lowry Transfer.
 * A mask, a wax figure or a stranger outside the cast has no entry. The atlas only paints
 * changed pixels. In particular a neutral listener between blinks is the original skin.
 */
final class EnsembleFaces {
    private EnsembleFaces(){}
    // Order is read by tools/draw_ensemble_faces.py. Four portraits per row.
    private static final String SKINS = """
        literary_bar_denny literary_bar_hollis literary_bar_marla literary_bar_russ
        literary_bar_wade literary_bike_duff literary_bike_gus literary_bike_gus_bare
        literary_bike_ray literary_bike_tully literary_bike_tully_cap literary_calder_cap
        literary_calder_cat_day literary_calder_denim literary_calder_ghost_day literary_calder_letterman
        literary_calder_monster_day literary_calder_mummy_day literary_calder_pumpkin_day literary_calder_robot_day
        literary_calder_scarecrow_day literary_calder_skeleton_day literary_calder_skull_day literary_calder_stock
        literary_calder_sweater literary_calder_vampire_day literary_closing_chad literary_closing_daisy
        literary_cold_mother literary_cold_priest literary_corner_luli literary_corner_nacho
        literary_corner_nacho_grown literary_corner_romina literary_costume_danny literary_costume_hank
        literary_costume_lyle literary_costume_marcus literary_costume_wes literary_crossing_vera
        literary_drawing_albright literary_drawing_bess literary_drawing_dale literary_drawing_dunn
        literary_drawing_nell literary_drawing_pike literary_drawing_ricky literary_drawing_rudd
        literary_drisking_ames literary_drisking_corley literary_drisking_dorsey literary_drisking_dutch
        literary_drisking_earl literary_drisking_fenn literary_drisking_gus literary_drisking_hollis
        literary_drisking_jolene literary_drisking_kurt literary_drisking_lorna literary_drisking_merle
        literary_drisking_neal literary_drisking_odell literary_drisking_pruitt literary_drisking_rowe
        literary_drisking_roy literary_drisking_sherry literary_drisking_vern literary_drisking_webb
        literary_fallow_boyd literary_fallow_faye literary_fallow_harlan literary_fallow_opal
        literary_fallow_otis literary_fallow_stranger literary_flat_dev literary_flat_iris
        literary_flat_sam literary_goodnight_barman literary_goodnight_guest_a literary_goodnight_guest_b
        literary_goodnight_guest_c literary_goodnight_guest_d literary_goodnight_guest_e literary_goodnight_guest_f
        literary_goodnight_guest_g literary_goodnight_ruth literary_hedidit_bea literary_hedidit_bea_scowl
        literary_hedidit_bea_smile literary_kept_petra literary_kept_silas literary_kept_tamsin
        literary_kept_wendell literary_king literary_king_dee literary_king_dum
        literary_king_guard literary_king_hearts_king literary_king_hearts_queen literary_king_herald
        literary_king_queen literary_lake_tess literary_lake_theo literary_lastseen_abril
        literary_lastseen_brian literary_lastseen_daiana literary_lastseen_father literary_lastseen_gran
        literary_lastseen_joel literary_lastseen_lautaro literary_lastseen_luz literary_lastseen_man_a
        literary_lastseen_man_b literary_lastseen_man_c literary_lastseen_micaela literary_lastseen_mother
        literary_lastseen_nora literary_lastseen_ocampo literary_lastseen_patricia literary_lastseen_rocio
        literary_lastseen_santino literary_lastseen_tomas literary_lastseen_tomas_coat literary_lastseen_yanina
        literary_list_amber literary_list_deek literary_list_deputy literary_list_father
        literary_list_janice literary_list_jenna literary_list_lesley literary_list_mel
        literary_list_mother literary_list_searcher_a literary_list_searcher_b literary_list_searcher_c
        literary_list_shannon literary_list_stace literary_list_wes literary_lodging_dan
        literary_lodging_dan_cut literary_lodging_dan_prick literary_lodging_daniel literary_lodging_daniel_cut
        literary_lodging_daniel_prick literary_lodging_rae literary_lodging_vera literary_longer_rowan_man
        literary_longer_rowan_man_coat literary_longer_rowan_woman literary_longer_rowan_woman_coat literary_lowry_ada
        literary_lowry_benny literary_lowry_benny_cut literary_lowry_benny_thin literary_lowry_benny_thinner
        literary_lowry_clerk literary_lowry_cope literary_lowry_corliss_a literary_lowry_corliss_b
        literary_lowry_corliss_c literary_lowry_daniel literary_lowry_daniel_cut literary_lowry_daniel_thin
        literary_lowry_daniel_thinner literary_lowry_dena literary_lowry_driver literary_lowry_gannett_a
        literary_lowry_gannett_b literary_lowry_gannett_c literary_lowry_gannett_d literary_lowry_gil
        literary_lowry_lonnie literary_lowry_lyle literary_lowry_marnie literary_lowry_odile
        literary_lowry_odile_cut literary_lowry_odile_thin literary_lowry_odile_thinner literary_lowry_ro
        literary_lowry_ro_cut literary_lowry_ro_thin literary_lowry_ro_thinner literary_lowry_rudd
        literary_lowry_sumner_a literary_lowry_sumner_b literary_lowry_tran literary_lowry_tran_cut
        literary_lowry_tran_thin literary_lowry_tran_thinner literary_lowry_walker literary_lowry_walt
        literary_lowry_walt_cut literary_lowry_walt_thin literary_lowry_walt_thinner literary_marsh_corinne
        literary_marsh_del literary_marsh_ida literary_marsh_nana literary_marsh_royce
        literary_movie_bobby literary_movie_dot literary_movie_frank literary_movie_jamie
        literary_movie_june literary_movie_lynn literary_movie_ray literary_notyet_bram
        literary_notyet_ines literary_notyet_odile literary_orders_benny literary_orders_cass
        literary_orders_ferris literary_orders_hob literary_orders_mags literary_orders_ott
        literary_orders_stranger literary_paw_messenger literary_paw_ruth literary_paw_sergeant
        literary_paw_walter literary_paw_will literary_people_kelly literary_people_kelly_m
        literary_people_mark literary_people_stan literary_place_kit literary_place_mara
        literary_place_theo literary_polybius_a literary_polybius_b literary_polybius_kid_a
        literary_polybius_kid_b literary_polybius_kid_c literary_polybius_teen literary_supper_dell
        literary_supper_joan literary_supper_pat literary_supper_ruth literary_winter_bud
        literary_winter_clay literary_winter_hank literary_winter_lonnie borrasca_kyle
        borrasca_kimber borrasca_kelly_grown borrasca_eli borrasca_wren
        borrasca_sheriff borrasca_prescott borrasca_worker borrasca_worker_two
        literary_read_man literary_read_woman literary_grass_driver literary_usher_roderick
        literary_flat_hannah literary_flat_marcus literary_flat_agent literary_swimmer_attendant
        literary_window_cleaner literary_night_operator literary_night_operator_bare literary_kitchen_holloway
        literary_offseason_landlady literary_repair_resident literary_vacant_tenant literary_costume_shelly
        literary_truant literary_truant_leer literary_visitor literary_mother
        literary_father literary_father_bandaged literary_old_man literary_brother
        harrigan harrigan_mourner_0 harrigan_mourner_1 harrigan_mourner_2
        uncanny_waitress uncanny_second_waitress literary_pitt_brad literary_stranger_1
        trailer_child_0 trailer_child_1 trailer_child_2 trailer_child_3
        trailer_child_4 trailer_child_5 trailer_child_6 trailer_child_7
        trailer_child_8
        """;
    private static final ResourceLocation ATLAS=texture("ensemble_faces");
    private static final Map<ResourceLocation,Integer> PORTRAITS=new HashMap<>();
    static {
        for(String name:SKINS.strip().split("\\s+"))PORTRAITS.put(texture(name),PORTRAITS.size());
        // Alex and Ren age. Only their lids and lips change, leaving the original grey brows in place.
        for(String name:new String[]{"literary_read_man","literary_read_woman"}){
            int id=PORTRAITS.get(texture(name));
            PORTRAITS.put(texture(name+"_40"),id);
            PORTRAITS.put(texture(name+"_old"),id);
        }
    }
    static int portrait(ResourceLocation skin){return PORTRAITS.getOrDefault(skin,-1);}
    private static ResourceLocation texture(String name){
        return ResourceLocation.fromNamespaceAndPath(TheOldestHouse.MOD_ID,"textures/entity/"+name+".png");
    }

    static final int REST=0,WORRIED=1,WORN=2,SET=3,ATTENTIVE=4;
    /** 0 open, 1 lowered, 2 closed. Each blink has a leading and trailing half-lid. */
    static int lids(float age,int id){
        int period=87+Math.floorMod(id*53,68);
        float t=(age+Math.floorMod(id*37,period))%period;
        return t>=4?0:t<1||t>=3?1:2;
    }
    static boolean quiet(LiteraryActor a){
        if(!a.isAlive()||a.isSleeping())return true;
        int g=a.gesture(),phase=a.phase();
        if(a.role()>=LiteraryActor.BORRASCA_KYLE&&a.role()<=LiteraryActor.BORRASCA_PRESCOTT)
            return g==BorrascaStory.FALLEN||g==BorrascaStory.TORN_DEAD||g==BorrascaStory.LAID_STILL;
        if(a.role()!=LiteraryActor.STRANGER)return false;
        if(LodgingPeople.cast(phase)&&(g==LodgingNeither.DOWN||g==LodgingNeither.SLUMP))return true;
        if(phase==PeopleLights.KELLY_DRAG)return true;
        if(phase==PeopleLights.KELLY_BED&&a.speaking()==0)return true;
        if(LowryPeople.cast(phase))return LowryPeople.still(g);
        if(Fallow.cast(phase))return g==Fallow.DOZE;
        if(GoodNightPeople.cast(phase))return g==GoodNightPeople.FALLEN;
        if(TheListPeople.cast(phase))return TheListPeople.asleep(phase)||switch(g){
            case TheListHunt.SLUMPED,TheListHunt.FALLEN,TheListHunt.HUNG,TheListHunt.SPITTED,
                TheListHunt.FRIED,TheListHunt.SLAMMED,TheListHunt.PINNED,TheListHunt.SUNK,
                TheListHunt.MANGLED,TheListHunt.FOLDED->true;
            default->false;
        };
        return false;
    }

    static int lowryLook(int who,int gesture,int marks,boolean speaking){
        if(LowryPeople.still(gesture))return REST;
        return switch(gesture){
            case LowryPeople.DOWN,LowryPeople.PINNED,LowryPeople.CRADLE,LowryPeople.REACH->WORRIED;
            case LowryPeople.SHIVER,LowryPeople.ACROSS->WORN;
            case LowryPeople.STRIKE,LowryPeople.PIN,LowryPeople.SLAT,LowryPeople.DRAG,
                LowryPeople.BEAR_HEAD,LowryPeople.BEAR_FEET,LowryPeople.KNEEL->SET;
            default->{
                if((marks&3)==2)yield WORN;
                if((marks&3)==1)yield WORRIED;
                if(!speaking)yield REST;
                yield switch(who){
                    case LowryPeople.TRAN,LowryPeople.DANIEL,LowryPeople.MARNIE,LowryPeople.LYLE->WORRIED;
                    case LowryPeople.RUDD,LowryPeople.COPE,LowryPeople.LONNIE->SET;
                    case LowryPeople.WALT,LowryPeople.ADA->WORN;
                    default->ATTENTIVE;
                };
            }
        };
    }

    private static int look(LiteraryActor a,boolean speaking){
        int phase=a.phase(),g=a.gesture();
        if(a.role()==LiteraryActor.STRANGER){
            if(ClosingHall.child(phase)||phase==PeopleLights.KELLY_FLOOR)return WORRIED;
            if(phase==HeDidIt.BEA&&a.marks()==HeDidIt.SCOWL)return SET;
            if(LowryPeople.cast(phase))return lowryLook(LowryPeople.who(a),g,a.marks(),speaking);
            if(Kept.cast(phase)&&(g==Kept.WEEP||g==Kept.HUNCH))return WORRIED;
            if(GoodNightPeople.cast(phase)){
                if(g==GoodNightPeople.SLUMP||g==GoodNightPeople.LEAN)return WORN;
                if(g==GoodNightPeople.COWER||g==GoodNightPeople.CRAWL||g==GoodNightPeople.CALL)return WORRIED;
            }
            if(TheListPeople.cast(phase)&&g>=TheListHunt.HIDING)return WORRIED;
            if(LastSeen.cast(phase)&&(g==LastSeen.LEADING||g==LastSeen.CARRY))return WORRIED;
            if(Drawing.cast(phase)&&g==Drawing.HOLDING)return SET;
            if(KingBrothers.cast(phase)&&g==KingBrothers.FIGHTING)return SET;
            if(LodgingPeople.cast(phase)){
                if(g==LodgingPeople.HURT||g==LodgingPeople.HELD)return WORRIED;
                if(g==LodgingPeople.STRAIN||g==LodgingPeople.GRAB)return SET;
            }
            if(Fallow.cast(phase)&&g==Fallow.KNEEL)return WORRIED;
        }
        return speaking?ATTENTIVE:REST;
    }

    /** Give the speaker a small lift, leaving the scene's targeting, hands and seat alone. */
    static void lowryHead(LiteraryRenderers.CastModel model,int gesture,long cue,int left,float partial,int id){
        if(left<=0)return;
        float lift=switch(gesture){
            case LowryPeople.PAD,LowryPeople.CARDS->.23F;
            case LowryPeople.SIT,LowryPeople.STAND->.055F;
            case LowryPeople.SHIVER->.08F;
            default->0F;
        };
        if(lift>0){
            float strength=SpeechRhythm.emphasis(cue,left,partial,id);
            model.head.xRot-=lift*strength;
            model.hat.copyFrom(model.head);
        }
    }

    static void draw(ModelPart head,ResourceLocation skin,LiteraryActor a,float age,float partial,
                     PoseStack poses,MultiBufferSource out,int light,int overlay){
        if(!head.visible||a.isInvisible()||a.fade()!=0||a.shape())return;
        var portrait=PORTRAITS.get(skin);if(portrait==null)return;
        boolean still=quiet(a);
        boolean speaking=!still&&a.speaking()>0;
        int gaze=still?2:lids(age,a.getId());
        int mouth=speaking?SpeechRhythm.mouth(a.rhythm(),a.speaking(),partial,a.getId()):0;
        // The returned children and the people on the cots look straight through a reader.
        if(!still&&a.role()==LiteraryActor.STRANGER&&(LastSeen.child(a.phase())||NotYet.cast(a.phase())))gaze=0;
        if(!speaking&&LowryPeople.is(a)&&a.gesture()==LowryPeople.EAT)mouth=chew(age,a.getId());
        paint(head,portrait,still?REST:look(a,speaking),gaze,mouth,poses,out,light,overlay);
    }

    /** The cousins have a separate model. Leave the private apparition and the window eyes alone. */
    static void cousin(ModelPart head,ResourceLocation skin,GoatmanChild child,float age,float partial,
                       PoseStack poses,MultiBufferSource out,int light,int overlay){
        if(child.girl()||child.isInvisible()||child.stalkingAppearance()||child.crawling()||child.enteringWindow())return;
        int portrait=portrait(skin);if(portrait<0)return;
        boolean asleep=!child.showsHeldItems();
        int id=child.getId(),left=asleep?0:child.speaking();
        int look=asleep?REST:child.fearStage()>=GoatmanFear.FEAR?WORRIED:left>0?ATTENTIVE:REST;
        paint(head,portrait,look,asleep?2:lids(age,id),SpeechRhythm.mouth(child.rhythm(),left,partial,id),poses,out,light,overlay);
    }

    static int chew(float age,int id){return (age+Math.floorMod(id,8))%8F<3F?1:0;}

    static void paint(ModelPart head,int portrait,int look,int gaze,int mouth,PoseStack poses,
                      MultiBufferSource out,int light,int overlay){
        if(look==REST&&gaze==0&&mouth==0)return;
        var vertices=out.getBuffer(RenderType.entityCutoutNoCull(ATLAS));
        int column=(portrait%4)*16+3*look;
        // Four portraits per row, 128 rows of sixteen pixels.
        float v=(portrait/4)/128F;
        poses.pushPose();head.translateAndRotate(poses);
        if(look!=REST||gaze!=0)PellFaces.half(poses,vertices,light,overlay,-8,-3,
            (column+gaze)/64F,v,(column+gaze+1)/64F,v+10/2048F);
        if(look!=REST||mouth!=0)PellFaces.half(poses,vertices,light,overlay,-3,0,
            (column+mouth)/64F,v+10/2048F,(column+mouth+1)/64F,v+1/128F);
        poses.popPose();
    }

    /** Exercise the actual layer and the selected costume in the native Lowry pose proof. */
    static void preview(ModelPart head,ResourceLocation skin,int who,int gesture,float age,PoseStack poses,
                        MultiBufferSource out,int light,int overlay){
        int eyes=LowryPeople.still(gesture)?2:lids(age,who);
        paint(head,PORTRAITS.get(skin),lowryLook(who,gesture,0,false),eyes,
            gesture==LowryPeople.EAT?chew(age,who):0,poses,out,light,overlay);
    }
}
