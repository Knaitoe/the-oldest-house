package io.github.knaitoe.theoldesthouse.client;
import io.github.knaitoe.theoldesthouse.TheOldestHouse;
import io.github.knaitoe.theoldesthouse.labyrinth.*;
import com.mojang.blaze3d.vertex.*;
import com.mojang.math.Axis;
import net.minecraft.client.Minecraft;
import net.minecraft.client.model.*;
import net.minecraft.client.model.geom.*;
import net.minecraft.client.model.geom.builders.*;
import net.minecraft.client.renderer.*;
import net.minecraft.client.renderer.blockentity.*;
import net.minecraft.client.renderer.entity.*;
import net.minecraft.core.*;
import net.minecraft.nbt.*;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.block.Block;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.EntityRenderersEvent;
/** Tailored, posed human cast, antlerless cow elk and bounded native fan/miniature renderers. */
@EventBusSubscriber(modid=TheOldestHouse.MOD_ID,bus=EventBusSubscriber.Bus.MOD,value=Dist.CLIENT)
public final class LiteraryRenderers {
    public static final ModelLayerLocation CAST=layer("literary_cast"),ELK=layer("literary_elk"),ELK_EYES=layer("literary_elk_eyes"),CRUTCH=layer("rabbit_crutch"),FAN=layer("literary_fan"),WITCH=layer("hollow_witch"),WOLF=layer("hollow_wolf"),HORSE=layer("hollow_horse");
    private static ModelLayerLocation layer(String name){return new ModelLayerLocation(ResourceLocation.fromNamespaceAndPath(TheOldestHouse.MOD_ID,name),"main");}
    static ResourceLocation texture(String name){return ResourceLocation.fromNamespaceAndPath(TheOldestHouse.MOD_ID,"textures/entity/literary_"+name+".png");}
    public static ResourceLocation skin(int role,int phase){if(role==LiteraryActor.STRANGER&&phase==io.github.knaitoe.theoldesthouse.labyrinth.HallWalkers.HOLLOWAY)return texture("kitchen_holloway");if(role==LiteraryActor.STRANGER&&io.github.knaitoe.theoldesthouse.labyrinth.HeDidIt.cast(phase))return texture(io.github.knaitoe.theoldesthouse.labyrinth.HeDidIt.skin(phase));if(role==LiteraryActor.STRANGER&&io.github.knaitoe.theoldesthouse.labyrinth.OffSeason.cast(phase))return texture(io.github.knaitoe.theoldesthouse.labyrinth.OffSeason.skin(phase));if(role==LiteraryActor.SILHOUETTE&&io.github.knaitoe.theoldesthouse.labyrinth.HouseReadHall.woman(phase))return texture(phase==io.github.knaitoe.theoldesthouse.labyrinth.HouseReadHall.WOMAN_FAIR?"read_old_woman_fair":"read_old_woman_dark");if(role==LiteraryActor.STRANGER&&io.github.knaitoe.theoldesthouse.labyrinth.LowryPeople.cast(phase))return texture(io.github.knaitoe.theoldesthouse.labyrinth.LowryPeople.skin(phase));if(role==LiteraryActor.STRANGER&&phase==io.github.knaitoe.theoldesthouse.labyrinth.RepairVisit.RESIDENT)return texture("repair_resident");if(role==LiteraryActor.STRANGER&&io.github.knaitoe.theoldesthouse.labyrinth.GoodNightPeople.cast(phase))return texture(io.github.knaitoe.theoldesthouse.labyrinth.GoodNightPeople.skin(phase));if(role==LiteraryActor.STRANGER&&io.github.knaitoe.theoldesthouse.labyrinth.NightCollection.collector(phase))return texture(phase==io.github.knaitoe.theoldesthouse.labyrinth.NightCollection.FIRST?"collection_first":"collection_second");if(role==LiteraryActor.STRANGER&&io.github.knaitoe.theoldesthouse.labyrinth.ColdRoom.cast(phase))return texture(io.github.knaitoe.theoldesthouse.labyrinth.ColdRoom.skin(phase));if(role==LiteraryActor.STRANGER&&io.github.knaitoe.theoldesthouse.labyrinth.Waxworks.cast(phase))return texture(io.github.knaitoe.theoldesthouse.labyrinth.Waxworks.skin(phase));if(role==LiteraryActor.STRANGER&&io.github.knaitoe.theoldesthouse.labyrinth.LodgingPeople.cast(phase))return texture(io.github.knaitoe.theoldesthouse.labyrinth.LodgingPeople.skin(phase));if(role==LiteraryActor.STRANGER&&io.github.knaitoe.theoldesthouse.labyrinth.LongerRowan.cast(phase))return texture(io.github.knaitoe.theoldesthouse.labyrinth.LongerRowan.skin(phase));if(role==LiteraryActor.STRANGER&&BikeNightSpecters.cast(phase))return texture(BikeNightSpecters.skin(phase));if(role==LiteraryActor.STRANGER&&io.github.knaitoe.theoldesthouse.labyrinth.CalderPeople.cast(phase))return texture(io.github.knaitoe.theoldesthouse.labyrinth.CalderPeople.skin(phase,BikeNightMistClient.morning()));if(role==LiteraryActor.STRANGER&&io.github.knaitoe.theoldesthouse.labyrinth.PellPeople.cast(phase))return texture(io.github.knaitoe.theoldesthouse.labyrinth.PellPeople.skin(phase));if(role==LiteraryActor.STRANGER&&io.github.knaitoe.theoldesthouse.labyrinth.BikeNightGus.cast(phase))return texture(io.github.knaitoe.theoldesthouse.labyrinth.BikeNightGus.skin(phase));if(role==LiteraryActor.STRANGER&&io.github.knaitoe.theoldesthouse.labyrinth.BikeNightBullies.cast(phase))return texture(io.github.knaitoe.theoldesthouse.labyrinth.BikeNightBullies.skin(phase));if(HouseReadShelter.role(role))return texture("read_"+(role==LiteraryActor.READ_MAN?"man":"woman")+switch(Math.min(2,phase>>1)){case 1->"_40";case 2->"_old";default->"";}+((phase&1)==1?"_smile":""));if(role==LiteraryActor.LAKE_TESS)return texture("lake_tess");if(role==LiteraryActor.LAKE_THEO)return texture("lake_theo");if(role==LiteraryActor.LAKE_WAX)return texture("lake_wax");if(role==LiteraryActor.SILHOUETTE&&io.github.knaitoe.theoldesthouse.labyrinth.HouseReadPorch.cast(phase))return texture("read_cook");String[] roles={"mother","dancer","red_figure","coffin_woman","lady","silhouette","brother","father","visitor","killer","family_father","family_mother","family_child","old_man","stranger","camera"};String name=roles[Math.max(0,Math.min(15,role))];if(role==LiteraryActor.SILHOUETTE&&phase==4)return texture("plain_boy");if(role==LiteraryActor.SILHOUETTE&&phase==5)return texture("quiet_walker");if(role==LiteraryActor.SILHOUETTE&&phase==6)return texture("devils_double");if(role==LiteraryActor.STRANGER&&phase>=4&&phase<4+BAR.length)return texture("bar_"+BAR[phase-4]);if(role==LiteraryActor.STRANGER&&phase>=9&&phase<9+COTTAGE.length)return texture("paw_"+COTTAGE[phase-9]);if(role==LiteraryActor.STRANGER&&phase>=14&&phase<14+MOVIE.length)return texture("movie_"+MOVIE[phase-14]);if(role==LiteraryActor.STRANGER&&phase>=21&&phase<21+COSTUME.length)return texture("costume_"+COSTUME[phase-21]);if(role==LiteraryActor.STRANGER&&phase>=34&&phase<34+WINTER.length)return texture("winter_"+WINTER[phase-34]);if(role==LiteraryActor.STRANGER&&phase>=38&&phase<38+USHER.length)return texture("usher_"+USHER[phase-38]);if(role==LiteraryActor.STRANGER&&phase>=39&&phase<39+CLOSING.length)return texture("closing_"+CLOSING[phase-39]);if(role==LiteraryActor.STRANGER&&phase>=41&&phase<41+POLYBIUS.length)return texture("polybius_"+POLYBIUS[phase-41]);if(role==LiteraryActor.STRANGER&&phase==43)return texture("replacement");if(role==LiteraryActor.STRANGER&&io.github.knaitoe.theoldesthouse.labyrinth.PittGame.bradPhase(phase))return texture("pitt_brad");if(role==LiteraryActor.STRANGER&&io.github.knaitoe.theoldesthouse.labyrinth.Polybius.regular(phase))return texture("polybius_kid_"+(char)('a'+phase-io.github.knaitoe.theoldesthouse.labyrinth.Polybius.REGULAR_PHASE));if(role==LiteraryActor.STRANGER&&io.github.knaitoe.theoldesthouse.labyrinth.Polybius.teen(phase))return texture("polybius_teen");if(role==LiteraryActor.STRANGER&&phase==io.github.knaitoe.theoldesthouse.labyrinth.VacantPossession.TENANT)return texture("vacant_tenant");if(role==LiteraryActor.STRANGER&&phase==io.github.knaitoe.theoldesthouse.labyrinth.LastSwimmer.ATTENDANT)return texture("swimmer_attendant");if(role==LiteraryActor.STRANGER&&(io.github.knaitoe.theoldesthouse.labyrinth.LastSwimmer.swimmer(phase)||phase==io.github.knaitoe.theoldesthouse.labyrinth.LastSwimmer.STOOD))return texture("swimmer_swimmer");if(role==LiteraryActor.STRANGER&&phase==io.github.knaitoe.theoldesthouse.labyrinth.WindowCleaner.CLEANER)return texture("window_cleaner");if(role==LiteraryActor.STRANGER&&phase==io.github.knaitoe.theoldesthouse.labyrinth.NightOperator.OPERATOR)return texture("night_operator");if(role==LiteraryActor.STRANGER&&io.github.knaitoe.theoldesthouse.labyrinth.PeopleLights.kelly(phase))return texture("people_kelly");if(role==LiteraryActor.STRANGER&&phase==io.github.knaitoe.theoldesthouse.labyrinth.PeopleLights.MARK)return texture("people_mark");if(role==LiteraryActor.STRANGER&&phase==io.github.knaitoe.theoldesthouse.labyrinth.PeopleLights.STAN)return texture("people_stan");if(role==LiteraryActor.STRANGER&&phase==io.github.knaitoe.theoldesthouse.labyrinth.PlaceForYou.MARA)return texture("place_mara");if(role==LiteraryActor.STRANGER&&phase==io.github.knaitoe.theoldesthouse.labyrinth.PlaceForYou.KIT)return texture("place_kit");if(role==LiteraryActor.STRANGER&&phase==io.github.knaitoe.theoldesthouse.labyrinth.PlaceForYou.THEO)return texture("place_theo");if(role==LiteraryActor.STRANGER&&(io.github.knaitoe.theoldesthouse.labyrinth.PlaceForYou.alex(phase)||io.github.knaitoe.theoldesthouse.labyrinth.PlaceForYou.ren(phase))){int age=io.github.knaitoe.theoldesthouse.labyrinth.PlaceForYou.alex(phase)?phase-io.github.knaitoe.theoldesthouse.labyrinth.PlaceForYou.ALEX:phase-io.github.knaitoe.theoldesthouse.labyrinth.PlaceForYou.REN;return texture("read_"+(io.github.knaitoe.theoldesthouse.labyrinth.PlaceForYou.alex(phase)?"man":"woman")+(age==1?"_40":age==2?"_old":""));}if(role==LiteraryActor.STRANGER&&phase==io.github.knaitoe.theoldesthouse.labyrinth.NightOperator.OPERATOR_BARE)return texture("night_operator_bare");if(role==LiteraryActor.STRANGER&&io.github.knaitoe.theoldesthouse.labyrinth.Truant.phase(phase))return texture(phase==io.github.knaitoe.theoldesthouse.labyrinth.Truant.LEER?"truant_leer":"truant");if(role==LiteraryActor.STRANGER&&phase==io.github.knaitoe.theoldesthouse.labyrinth.SecondPerson.IRIS)return texture("flat_iris");if(role==LiteraryActor.STRANGER&&phase==io.github.knaitoe.theoldesthouse.labyrinth.SecondPerson.SAM)return texture("flat_sam");if(role==LiteraryActor.STRANGER&&phase==io.github.knaitoe.theoldesthouse.labyrinth.SecondPerson.DEV)return texture("flat_dev");if(role==LiteraryActor.STRANGER&&io.github.knaitoe.theoldesthouse.labyrinth.NotYet.cast(phase))return texture(io.github.knaitoe.theoldesthouse.labyrinth.NotYet.skin(phase));if(role==LiteraryActor.STRANGER&&io.github.knaitoe.theoldesthouse.labyrinth.LastSeen.cast(phase))return texture(io.github.knaitoe.theoldesthouse.labyrinth.LastSeen.skin(phase));if(role==LiteraryActor.STRANGER&&io.github.knaitoe.theoldesthouse.labyrinth.Fallow.cast(phase))return texture(io.github.knaitoe.theoldesthouse.labyrinth.Fallow.skin(phase));if(role==LiteraryActor.STRANGER&&io.github.knaitoe.theoldesthouse.labyrinth.TheListPeople.cast(phase))return texture(io.github.knaitoe.theoldesthouse.labyrinth.TheListPeople.skin(phase));if(role==LiteraryActor.STRANGER&&io.github.knaitoe.theoldesthouse.labyrinth.TheListSearch.cast(phase))return texture(io.github.knaitoe.theoldesthouse.labyrinth.TheListSearch.skin(phase));if(role==LiteraryActor.STRANGER&&phase==io.github.knaitoe.theoldesthouse.labyrinth.King.PHASE)return texture("king");if(role==LiteraryActor.STRANGER&&io.github.knaitoe.theoldesthouse.labyrinth.KingBrothers.cast(phase))return texture(io.github.knaitoe.theoldesthouse.labyrinth.KingBrothers.skin(phase));if(role==LiteraryActor.STRANGER&&io.github.knaitoe.theoldesthouse.labyrinth.KingFeast.guest(phase))return skin(role,io.github.knaitoe.theoldesthouse.labyrinth.KingFeast.original(phase));if(role==LiteraryActor.STRANGER&&phase==io.github.knaitoe.theoldesthouse.labyrinth.KingQueen.PHASE)return texture("king_queen");if(role==LiteraryActor.STRANGER&&phase==io.github.knaitoe.theoldesthouse.labyrinth.KingGuard.PHASE)return texture("king_guard");if(role==LiteraryActor.STRANGER&&phase==io.github.knaitoe.theoldesthouse.labyrinth.KingCaterpillar.PHASE)return texture("king_caterpillar");if(role==LiteraryActor.STRANGER&&phase==io.github.knaitoe.theoldesthouse.labyrinth.KingForest.KNIGHT)return texture("king_knight");if(role==LiteraryActor.STRANGER&&phase>=io.github.knaitoe.theoldesthouse.labyrinth.KingCourt.KING&&phase<=io.github.knaitoe.theoldesthouse.labyrinth.KingCourt.CAT)return texture(switch(phase){case io.github.knaitoe.theoldesthouse.labyrinth.KingCourt.KING->"king_hearts_king";case io.github.knaitoe.theoldesthouse.labyrinth.KingCourt.QUEEN->"king_hearts_queen";case io.github.knaitoe.theoldesthouse.labyrinth.KingCourt.HERALD->"king_herald";default->"king_cat";});if(role==LiteraryActor.STRANGER&&phase==io.github.knaitoe.theoldesthouse.labyrinth.SecondPerson.HANNAH)return texture("flat_hannah");if(role==LiteraryActor.STRANGER&&phase==io.github.knaitoe.theoldesthouse.labyrinth.SecondPerson.MARCUS)return texture("flat_marcus");if(role==LiteraryActor.STRANGER&&phase==io.github.knaitoe.theoldesthouse.labyrinth.SecondPerson.AGENT)return texture("flat_agent");if(role==LiteraryActor.STRANGER&&io.github.knaitoe.theoldesthouse.labyrinth.KitchenVisitors.visitor(phase))return texture(switch(phase){case io.github.knaitoe.theoldesthouse.labyrinth.KitchenVisitors.JOHNNY->"truant";case io.github.knaitoe.theoldesthouse.labyrinth.KitchenVisitors.HOLLOWAY->"kitchen_holloway";case io.github.knaitoe.theoldesthouse.labyrinth.KitchenVisitors.TENANT->"vacant_tenant";default->"stranger_1";});if(role==LiteraryActor.STRANGER&&io.github.knaitoe.theoldesthouse.labyrinth.SpeakUp.diner(phase))return texture(io.github.knaitoe.theoldesthouse.labyrinth.SpeakUp.skin(phase));if(role==LiteraryActor.STRANGER&&io.github.knaitoe.theoldesthouse.labyrinth.MarshSupper.cast(phase))return texture(io.github.knaitoe.theoldesthouse.labyrinth.MarshSupper.skin(phase));if(role==LiteraryActor.STRANGER&&io.github.knaitoe.theoldesthouse.labyrinth.Drawing.cast(phase))return texture(io.github.knaitoe.theoldesthouse.labyrinth.Drawing.skin(phase));if(role==LiteraryActor.STRANGER&&io.github.knaitoe.theoldesthouse.labyrinth.Corner.cast(phase))return texture(io.github.knaitoe.theoldesthouse.labyrinth.Corner.skin(phase));if(role==LiteraryActor.STRANGER&&io.github.knaitoe.theoldesthouse.labyrinth.Kept.cast(phase))return texture(io.github.knaitoe.theoldesthouse.labyrinth.Kept.skin(phase));if(role==LiteraryActor.STRANGER&&io.github.knaitoe.theoldesthouse.labyrinth.LastOrders.cast(phase))return texture(io.github.knaitoe.theoldesthouse.labyrinth.LastOrders.skin(phase));if(role==LiteraryActor.STRANGER&&io.github.knaitoe.theoldesthouse.labyrinth.BorrascaPeople.cast(phase))return texture(io.github.knaitoe.theoldesthouse.labyrinth.BorrascaPeople.skin(phase));if(role==LiteraryActor.STRANGER&&io.github.knaitoe.theoldesthouse.labyrinth.LastCrossing.cast(phase))return texture(io.github.knaitoe.theoldesthouse.labyrinth.LastCrossing.skin(phase));if(role==LiteraryActor.STRANGER&&io.github.knaitoe.theoldesthouse.labyrinth.Pinehook.cast(phase))return texture(io.github.knaitoe.theoldesthouse.labyrinth.Pinehook.skin(phase));if(role==LiteraryActor.STRANGER&&phase==io.github.knaitoe.theoldesthouse.labyrinth.TallGrass.DRIVER)return texture("grass_driver");if(role==LiteraryActor.STRANGER)name+="_"+Math.min(3,phase);else if(role==LiteraryActor.SILHOUETTE&&phase>0)name+="_"+Math.min(3,phase);else if(role==LiteraryActor.FATHER&&phase>=2)name+=phase>=3?"_mangled":"_bandaged";else if(role>=LiteraryActor.FAMILY_FATHER&&role<=LiteraryActor.FAMILY_CHILD&&phase>0)name+="_changed";return texture(name);}
    @SubscribeEvent public static void layers(EntityRenderersEvent.RegisterLayerDefinitions e){e.registerLayerDefinition(CAST,CastModel::layer);e.registerLayerDefinition(UncannyActorRenderer.BENT,UncannyActorRenderer::bentLayer);e.registerLayerDefinition(UncannyActorRenderer.WIDE,()->UncannyActorRenderer.layer(false));e.registerLayerDefinition(UncannyActorRenderer.SLIM,()->UncannyActorRenderer.layer(true));e.registerLayerDefinition(PlainFigureModel.LAYER,PlainFigureModel::layer);e.registerLayerDefinition(CRUTCH,CrutchLayer::layer);e.registerLayerDefinition(WITCH,WitchLayer::layer);e.registerLayerDefinition(WOLF,WolfLayer::layer);e.registerLayerDefinition(HORSE,RiderLayer::layer);e.registerLayerDefinition(KingKnightRenderer.HORSE,KingKnightRenderer::horseLayer);e.registerLayerDefinition(GhostsCastModel.LAYER,GhostsCastModel::layer);e.registerLayerDefinition(ELK,ElkModel::layer);e.registerLayerDefinition(ELK_EYES,ElkEyes::layer);e.registerLayerDefinition(FAN,ModelRenderer::fanLayer);e.registerLayerDefinition(LookoutRenderers.WHISTLER,LookoutRenderers::layer);e.registerLayerDefinition(PellHair.LAYER,PellHair::layer);}
    @SubscribeEvent public static void renderers(EntityRenderersEvent.RegisterRenderers e){e.registerEntityRenderer(net.minecraft.world.entity.EntityType.ITEM,ServedMealRenderer::new);e.registerEntityRenderer(LiteraryRegistry.ACTOR.get(),CastRenderer::new);e.registerEntityRenderer(LiteraryRegistry.ELK.get(),ElkRenderer::new);e.registerBlockEntityRenderer(LiteraryRegistry.MODEL.get(),ModelRenderer::new);}
    /** The Last Stop's own skins, on the existing stranger phases four through eight. */
    static final String[] BAR={"marla","russ","denny","wade","hollis"};
    /** Three Fingers (0.4.81): the cottage's people on stranger phases nine to thirteen, each in their own skin. */
    static final String[] COTTAGE={"walter","ruth","will","sergeant","messenger"};
    /** Movie Night (0.4.102): the projectionist, the ticket seller, the Pruitts and the two in the canoe, on stranger phases fourteen to twenty. */
    static final String[] MOVIE={"ray","dot","frank","june","jamie","bobby","lynn"};
    /** Costume Night (0.4.103): Hank, then the twelve entrants in number order, on stranger phases twenty-one to thirty-three. */
    static final String[] COSTUME={"hank","tina","danny","ron","kaylee","marcus","shelly","owen","brooke","wes","rosa","pip","lyle"};
    /** Winter Lake (0.4.104): Bud, Hank, Clay and Lonnie, the boys from the shallows, that winter, on stranger phases thirty-four to thirty-seven. */
    static final String[] WINTER={"bud","hank","clay","lonnie"};
    /** Usher (0.4.182): Roderick on stranger phase thirty-eight. */
    static final String[] USHER={"roderick"};
    static final String[] CLOSING={"chad","daisy"};
    /** Polybius (0.4.217): the two men in suits by the black cabinet, on stranger phases forty-one and forty-two. */
    static final String[] POLYBIUS={"a","b"};
    /** The seat an actor has been placed in, if any (labyrinth.ActorSeat, 0.4.560: the server knows it too). */
    static io.github.knaitoe.theoldesthouse.labyrinth.ActorSeat seat(LiteraryActor a){return io.github.knaitoe.theoldesthouse.labyrinth.ActorSeat.of(a);}
    public static final class CastModel extends HumanoidModel<LiteraryActor>{private final ModelPart ears,coat,gown,mask,bandage,hood,lakeHair,eyelids,leftOwn,porchHeld;private int shelterGesture;
        /** 0.4.840: the long coat and the gown of somebody who sits: the coat ends at the seat, the gown lies along the thighs. */
        private final ModelPart coatSat,lap;
        /** 0.4.228: how solid the actor is drawn (1 solid); set by the renderer for a faded actor and put back after. */
        float alpha=1;
        @Override public void renderToBuffer(PoseStack p,VertexConsumer b,int light,int overlay,int color){
            int c=alpha<1?net.minecraft.util.FastColor.ARGB32.color(Math.max(0,Math.min(255,(int)(alpha*255))),color):color;
            if(!jointed){thighRight.visible=thighLeft.visible=false;super.renderToBuffer(p,b,light,overlay,c);return;}
            // Jointed legs: the thighs and shins drawn where the legs are, at the hips and knees asked for, the straight legs put away.
            boolean r=rightLeg.visible,l=leftLeg.visible;joint(thighRight,shinRight,rightLeg,hipRight,kneeRight);joint(thighLeft,shinLeft,leftLeg,hipLeft,kneeLeft);
            thighRight.visible=r;thighLeft.visible=l;rightLeg.visible=leftLeg.visible=false;
            super.renderToBuffer(p,b,light,overlay,c);rightLeg.visible=r;leftLeg.visible=l;thighRight.visible=thighLeft.visible=false;
        }
        private static void joint(ModelPart thigh,ModelPart shin,ModelPart leg,float hip,float knee){thigh.x=leg.x;thigh.y=leg.y;thigh.z=leg.z;thigh.yRot=leg.yRot;thigh.zRot=leg.zRot;thigh.xRot=hip;shin.xRot=knee;}
        /**
         * December 8 (the owner: "can you give the npcs jointed legs so their feet actually touch the ground?"): each leg in two at the
         * knee, thigh and shin on the leg's own skin, so a sitter's shins come down to the floor and a crouch folds. The hip turns the
         * thigh (as a leg's xRot), the knee turns the shin against it. Set for one frame; the next setup clears it.
         */
        public void knees(float hipR,float kneeR,float hipL,float kneeL){jointed=true;hipRight=hipR;kneeRight=kneeR;hipLeft=hipL;kneeLeft=kneeL;}
        private boolean jointed;private float hipRight,kneeRight,hipLeft,kneeLeft;
        private ModelPart thighRight,shinRight,thighLeft,shinLeft;
        /** 0.4.569: a Pell person's face this frame (PellFaces): whose it is, and the upper and lower halves drawn over it from their sheet
         *  (PellFaces.Layer). The painted face shuts its own eyes, so the cast's lids are put away. -1 for anyone else. */
        private int faceWho=-1,faceUpper,faceLower;
        public void face(int who,int upper,int lower){faceWho=who;faceUpper=upper;faceLower=lower;eyelids.visible=false;}
        public int faceWho(){return faceWho;}public int faceUpper(){return faceUpper;}public int faceLower(){return faceLower;}
        private final LakeHouseHair lakeHairMotion;
        /** The elk killer's own tailoring (0.4.50) and the crew's hard hats; hidden on everyone else. */
        private final ModelPart killerHood,killerMask,killerCoat,killerBelt,sleeveRight,sleeveLeft,tailRight,tailLeft,bootRight,bootLeft,toeRight,toeLeft,axe,hardHat;
        /** 0.4.532: the right arm again, in two from the elbow, for a pose that bends it; drawn in the arm's place only then. */
        private final ModelPart bentArm,forearm;
        /** 0.4.602: and the left arm in two, for somebody held by both wrists (Daniel in his frame). */
        private final ModelPart bentArmLeft,forearmLeft;
        private float walk,amount;
        /** 0.4.679: the two bent arms, which hang from the root in the arms' place, so a build sets them out with the arms (CastBuilds). */
        public ModelPart[] bentArms(){return new ModelPart[]{bentArm,bentArmLeft};}
        public CastModel(ModelPart r){super(r);ears=head.getChild("ears");ears.visible=false;coat=body.getChild("coat");gown=body.getChild("gown");coatSat=body.getChild("coat_sat");lap=rightLeg.getChild("lap");coatSat.visible=lap.visible=false;mask=head.getChild("mask");eyelids=head.getChild("eyelids");bandage=leftLeg.getChild("bandage");hood=head.getChild("hood");
            lakeHair=head.getChild("lake_hair");lakeHairMotion=new LakeHouseHair(lakeHair);killerHood=head.getChild("killer_hood");killerMask=head.getChild("killer_mask");hardHat=head.getChild("hard_hat");killerCoat=body.getChild("killer_coat");killerBelt=body.getChild("killer_belt");
            sleeveRight=rightArm.getChild("killer_sleeve");sleeveLeft=leftArm.getChild("killer_sleeve");axe=rightArm.getChild("killer_axe");porchHeld=rightArm.getChild("porch_held");
            tailRight=rightLeg.getChild("killer_tail");tailLeft=leftLeg.getChild("killer_tail");bootRight=rightLeg.getChild("killer_boot");bootLeft=leftLeg.getChild("killer_boot");toeRight=rightLeg.getChild("killer_toe");toeLeft=leftLeg.getChild("killer_toe");
            bentArm=r.getChild("bent_arm");forearm=bentArm.getChild("forearm");bentArm.visible=false;bentArmLeft=r.getChild("bent_arm_left");forearmLeft=bentArmLeft.getChild("forearm");bentArmLeft.visible=false;bentArmLeft.getChild("own").visible=false;forearmLeft.getChild("own").visible=false;leftOwn=leftArm.getChild("own");leftOwn.visible=false;
            thighRight=r.getChild("thigh_right");shinRight=thighRight.getChild("shin");thighLeft=r.getChild("thigh_left");shinLeft=thighLeft.getChild("shin");thighRight.visible=thighLeft.visible=false;}
        /**
         * 0.4.566 (owner, of June after the laundry door: "you've bandaged both of her hands. i'm assuming this is a mirroring issue"):
         * the classic body draws its left arm from the right arm's pixels, mirrored, so a tea towel round one hand was round both. A
         * skin with arms of its own (the painter paints both: tools/paint_character_skins.py) has its left arm drawn from its own.
         */
        public void ownLeftArm(boolean own){leftArm.skipDraw=own;leftOwn.visible=own;bentArmLeft.skipDraw=own;forearmLeft.skipDraw=own;bentArmLeft.getChild("own").visible=own;forearmLeft.getChild("own").visible=own;}
        @Override protected Iterable<ModelPart> bodyParts(){return com.google.common.collect.Iterables.concat(super.bodyParts(),java.util.List.of(bentArm,bentArmLeft,thighRight,thighLeft));}
        /** 0.4.532: whether the right arm is drawn bent (June on the telephone). */
        public boolean onPhone(){return bentArm.visible;}

        /**
         * 0.4.532: from the model's space to the receiver June holds on the telephone, at its middle: against the right side of her
         * head, the earpiece up and back at her ear and the mouthpiece down and forward at her mouth, its back to her cheek. It goes
         * with her head; her bent hand is round it.
         */
        public void receiver(PoseStack p){head.translateAndRotate(p);p.translate(-5.3F/16,-2.9F/16,-1.4F/16);p.mulPose(Axis.XP.rotationDegrees(126.87F));p.mulPose(Axis.YP.rotationDegrees(90));p.scale(.55F,.55F,.55F);}
        public static LayerDefinition layer(){var m=HumanoidModel.createMesh(CubeDeformation.NONE,0);var r=m.getRoot();r.getChild("head").addOrReplaceChild("ears",CubeListBuilder.create().texOffs(122,60).addBox(-3.5F,-10,-1,2,2,1).texOffs(122,60).addBox(1.5F,-10,-1,2,2,1),PartPose.ZERO);r.getChild("body").addOrReplaceChild("coat",CubeListBuilder.create().texOffs(64,28).addBox(-4.4F,1,-2.4F,8.8F,17,4.8F),PartPose.ZERO);r.getChild("body").addOrReplaceChild("gown",CubeListBuilder.create().texOffs(96,28).addBox(-5,9,-3,10,14,6,new CubeDeformation(.2F)),PartPose.ZERO);r.getChild("head").addOrReplaceChild("eyelids",CubeListBuilder.create().texOffs(8,13).addBox(-4,-4,-4.03F,8,1,0,java.util.Set.of(Direction.NORTH)),PartPose.ZERO);r.getChild("head").addOrReplaceChild("mask",CubeListBuilder.create().texOffs(64,0).addBox(-4.15F,-8.2F,-4.5F,8.3F,8.5F,1),PartPose.ZERO);r.getChild("head").addOrReplaceChild("hood",CubeListBuilder.create().texOffs(82,0).addBox(-4.4F,-8.4F,-4.4F,8.8F,8.8F,8.8F),PartPose.ZERO);r.getChild("left_leg").addOrReplaceChild("bandage",CubeListBuilder.create().texOffs(112,0).addBox(-2,5,-2,4,5,4,new CubeDeformation(.2F)),PartPose.ZERO);r.getChild("left_arm").addOrReplaceChild("own",CubeListBuilder.create().texOffs(32,48).addBox(-1,-2,-2,4,12,4),PartPose.ZERO);r.addOrReplaceChild("herd_eyes",CubeListBuilder.create().texOffs(0,0).addBox(-4,0,0,1,1,1).addBox(3,0,0,1,1,1),PartPose.ZERO);
            // Integer UV footprints with deformation, so every face of the killer's atlas is painted exactly.
            var head=r.getChild("head");var body=r.getChild("body");
            body.addOrReplaceChild("coat_sat",CubeListBuilder.create().texOffs(64,28).addBox(-4.4F,1,-2.4F,8.8F,11.1F,4.8F),PartPose.ZERO);
            r.getChild("right_leg").addOrReplaceChild("lap",CubeListBuilder.create().texOffs(96,28).addBox(-3.1F,0,-3,10,14,6,new CubeDeformation(.2F,0,-.8F)),PartPose.offset(0,-2,0));
            LakeHouseHair.layer(head);
            head.addOrReplaceChild("killer_hood",CubeListBuilder.create().texOffs(64,0).addBox(-4,-8,-4,8,8,8,new CubeDeformation(.62F)),PartPose.ZERO);
            head.addOrReplaceChild("killer_mask",CubeListBuilder.create().texOffs(96,0).addBox(-4,-8,-5,8,8,1,new CubeDeformation(.25F)),PartPose.ZERO);
            head.addOrReplaceChild("hard_hat",CubeListBuilder.create().texOffs(64,0).addBox(-4,-10,-4,8,3,8,new CubeDeformation(.35F)).texOffs(64,16).addBox(-5,-8,-5,10,1,10),PartPose.ZERO);
            body.addOrReplaceChild("killer_coat",CubeListBuilder.create().texOffs(64,16).addBox(-4,0,-2,8,12,4,new CubeDeformation(.42F)),PartPose.ZERO);
            body.addOrReplaceChild("killer_belt",CubeListBuilder.create().texOffs(0,48).addBox(-4,9,-2,8,2,4,new CubeDeformation(.6F)),PartPose.ZERO);
            r.getChild("right_arm").addOrReplaceChild("killer_sleeve",CubeListBuilder.create().texOffs(88,16).addBox(-3,-2,-2,4,12,4,new CubeDeformation(.32F)),PartPose.ZERO);
            r.getChild("left_arm").addOrReplaceChild("killer_sleeve",CubeListBuilder.create().texOffs(88,16).mirror().addBox(-1,-2,-2,4,12,4,new CubeDeformation(.32F)),PartPose.ZERO);
            // 0.4.786: what the porch's parent has in their hand, a long thin thing with a grip, all of it black: a knife or a spatula.
            r.getChild("right_arm").addOrReplaceChild("porch_held",CubeListBuilder.create().texOffs(40,20).addBox(-.5F,-1,-.5F,1,3,1).texOffs(40,20).addBox(-.75F,2,-.25F,1.5F,6,.5F),PartPose.offset(-1,9,0));
            r.getChild("right_arm").addOrReplaceChild("killer_axe",CubeListBuilder.create().texOffs(48,32).addBox(-1.5F,9.5F,-9,1,1,10).texOffs(72,32).addBox(-2,8,-10,2,5,3),PartPose.ZERO);
            for(var leg:new String[]{"right_leg","left_leg"}){var part=r.getChild(leg);boolean left=leg.startsWith("left");
                part.addOrReplaceChild("killer_tail",CubeListBuilder.create().texOffs(0,32).mirror(left).addBox(-2,0,-2,4,6,4,new CubeDeformation(.52F)),PartPose.ZERO);
                part.addOrReplaceChild("killer_boot",CubeListBuilder.create().texOffs(16,32).mirror(left).addBox(-2,7,-2,4,5,4,new CubeDeformation(.38F)),PartPose.ZERO);
                part.addOrReplaceChild("killer_toe",CubeListBuilder.create().texOffs(32,32).mirror(left).addBox(-2,10,-3,4,2,1,new CubeDeformation(.38F)),PartPose.ZERO);}
            // 0.4.532: the right arm in two, shoulder to elbow and elbow to hand, on the arm's own skin: the upper half takes the top
            // of its sides and the shoulder, the lower half the rest and the hand. Where they meet, both ends show the sleeve at the
            // elbow, so a bent joint is not open.
            var sides=java.util.EnumSet.of(Direction.NORTH,Direction.SOUTH,Direction.EAST,Direction.WEST);
            var top=java.util.EnumSet.copyOf(sides);top.add(Direction.DOWN);
            var bent=r.addOrReplaceChild("bent_arm",CubeListBuilder.create().texOffs(40,16).addBox(-3,-2,-2,4,6,4,top).texOffs(36,24).addBox(-3,4,-2,4,0,4,java.util.Set.of(Direction.UP)),PartPose.offset(-5,2,0));
            bent.addOrReplaceChild("forearm",CubeListBuilder.create().texOffs(40,22).addBox(-3,0,-2,4,6,4,sides).texOffs(40,24).addBox(-3,0,-2,4,0,4,java.util.Set.of(Direction.DOWN)).texOffs(40,16).addBox(-3,6,-2,4,0,4,java.util.Set.of(Direction.UP)),PartPose.offset(0,4,0));
            // 0.4.602: the left arm the same, from the right arm's pixels mirrored, as the whole left arm is.
            var bentLeft=r.addOrReplaceChild("bent_arm_left",CubeListBuilder.create().texOffs(40,16).mirror().addBox(-1,-2,-2,4,6,4,top).texOffs(36,24).mirror().addBox(-1,4,-2,4,0,4,java.util.Set.of(Direction.UP)),PartPose.offset(5,2,0));
            var foreLeft=bentLeft.addOrReplaceChild("forearm",CubeListBuilder.create().texOffs(40,22).mirror().addBox(-1,0,-2,4,6,4,sides).texOffs(40,24).mirror().addBox(-1,0,-2,4,0,4,java.util.Set.of(Direction.DOWN)).texOffs(40,16).mirror().addBox(-1,6,-2,4,0,4,java.util.Set.of(Direction.UP)),PartPose.offset(0,4,0));
            // 0.4.607: and on the left arm's own pixels, for those whose left arm is painted for itself (a wound on one hand only).
            bentLeft.addOrReplaceChild("own",CubeListBuilder.create().texOffs(32,48).addBox(-1,-2,-2,4,6,4,top).texOffs(28,56).addBox(-1,4,-2,4,0,4,java.util.Set.of(Direction.UP)),PartPose.ZERO);
            foreLeft.addOrReplaceChild("own",CubeListBuilder.create().texOffs(32,54).addBox(-1,0,-2,4,6,4,sides).texOffs(32,56).addBox(-1,0,-2,4,0,4,java.util.Set.of(Direction.DOWN)).texOffs(32,48).addBox(-1,6,-2,4,0,4,java.util.Set.of(Direction.UP)),PartPose.ZERO);
            // December 8: each leg in two at the knee, on the leg's pixels: the thigh the top half, the shin the bottom half and two
            // pixels up into the thigh, so a bent knee is closed. The left from the right's pixels mirrored, as the whole left leg is.
            for(boolean left:new boolean[]{false,true}){
                var thigh=r.addOrReplaceChild(left?"thigh_left":"thigh_right",CubeListBuilder.create().texOffs(0,16).mirror(left).addBox(-2,0,-2,4,6,4),PartPose.offset(left?1.9F:-1.9F,12,0));
                thigh.addOrReplaceChild("shin",CubeListBuilder.create().texOffs(0,20).mirror(left).addBox(-2,-2,-2,4,8,4,new CubeDeformation(-.01F)),PartPose.offset(0,6,0));}
            return LayerDefinition.create(m,128,64);}
        private void dress(int role,int phase){coatSat.visible=lap.visible=false;leftLeg.visible=rightLeg.visible=true;body.visible=true;ears.visible=false;leftArm.visible=!(role==LiteraryActor.STRANGER&&io.github.knaitoe.theoldesthouse.labyrinth.Corner.oneArm(phase));bentArm.visible=false;bentArmLeft.visible=false;rightArm.visible=true;boolean bar=role==LiteraryActor.STRANGER&&phase>=4&&phase<4+BAR.length;int cottage=role==LiteraryActor.STRANGER&&phase>=9&&phase<9+COTTAGE.length?phase-9:-1;int movie=role==LiteraryActor.STRANGER&&phase>=14&&phase<14+MOVIE.length?phase-14:-1;int costume=role==LiteraryActor.STRANGER&&phase>=21&&phase<21+COSTUME.length?phase-21:-1;int winter=role==LiteraryActor.STRANGER&&phase>=34&&phase<34+WINTER.length?phase-34:-1;boolean closing=role==LiteraryActor.STRANGER&&phase>=39&&phase<39+CLOSING.length;coat.visible=role==LiteraryActor.FATHER||role==LiteraryActor.FAMILY_FATHER||role==LiteraryActor.OLD_MAN||role==LiteraryActor.VISITOR||role==LiteraryActor.STRANGER&&cottage<0&&movie<0&&costume<0&&winter<0&&!closing&&!(io.github.knaitoe.theoldesthouse.labyrinth.LodgingPeople.cast(phase)&&io.github.knaitoe.theoldesthouse.labyrinth.LodgingPeople.gown(phase))&&(!bar||phase==4)||cottage==0||cottage==3||cottage==4;gown.visible=role==LiteraryActor.LADY||role==LiteraryActor.READ_WOMAN||role==LiteraryActor.SILHOUETTE&&io.github.knaitoe.theoldesthouse.labyrinth.HouseReadHall.woman(phase)||role==LiteraryActor.COFFIN_WOMAN||role==LiteraryActor.FAMILY_MOTHER||cottage==1||movie==3||costume==1||costume==6||costume==10||costume==12||role==LiteraryActor.LAKE_WAX||role==LiteraryActor.STRANGER&&io.github.knaitoe.theoldesthouse.labyrinth.CalderPeople.cast(phase)&&io.github.knaitoe.theoldesthouse.labyrinth.CalderPeople.gown(phase)&&!BikeNightMistClient.morning()||role==LiteraryActor.STRANGER&&io.github.knaitoe.theoldesthouse.labyrinth.LodgingPeople.cast(phase)&&io.github.knaitoe.theoldesthouse.labyrinth.LodgingPeople.gown(phase);mask.visible=role==LiteraryActor.DANCER||role==LiteraryActor.RED_FIGURE;hood.visible=false;porchHeld.visible=false;bandage.visible=role==LiteraryActor.FATHER&&phase>=2;
            boolean killer=role==LiteraryActor.KILLER;for(var part:new ModelPart[]{killerHood,killerMask,killerCoat,killerBelt,sleeveRight,sleeveLeft,tailRight,tailLeft,bootRight,bootLeft,toeRight,toeLeft,axe})part.visible=killer;hardHat.visible=role==LiteraryActor.STRANGER&&io.github.knaitoe.theoldesthouse.labyrinth.PittGame.bradPhase(phase);lakeHair.visible=role==LiteraryActor.LAKE_TESS;hat.visible=!killer&&role!=LiteraryActor.LAKE_TESS;}
        public void pose(int role,int phase,float age){eyelids.visible=false;body.zScale=1;faceWho=-1;dress(role,phase);
            if(HouseReadShelter.role(role)){
                boolean man=role==LiteraryActor.READ_MAN;float sway=(float)Math.sin(age*.06F);
                switch(shelterGesture){
                    // 0.4.172 (owner: "Fix the posture"): the rail lean only on the rail. Off it they stand and walk as anyone does,
                    // hold out a hand, dance, and step back after.
                    case HouseReadShelter.STAND->{body.yRot+=sway*.04F;}
                    case HouseReadShelter.HAND->{rightArm.xRot=-1.1F;rightArm.yRot=-.18F;rightArm.zRot=0;leftArm.xRot=.05F;leftArm.yRot=0;leftArm.zRot=-.06F;head.xRot=.06F;body.yRot=sway*.03F;}
                    case HouseReadShelter.DANCE->{
                        // A slow dance: both hands at the partner's waist, swaying from foot to foot. 0.4.787: they were up on the partner's
                        // shoulders; the reader's arms are there now (client.DanceClient), where the reader sees them.
                        body.yRot=sway*.12F;body.zRot=sway*.03F;
                        rightArm.xRot=leftArm.xRot=-1.0F;rightArm.yRot=-.12F+body.yRot;leftArm.yRot=.12F+body.yRot;rightArm.zRot=leftArm.zRot=0;
                        rightLeg.xRot=sway*.12F;leftLeg.xRot=-sway*.12F;rightLeg.yRot=leftLeg.yRot=0;head.zRot=man?.07F:-.07F;}
                    case HouseReadShelter.AFTER->{rightArm.xRot=leftArm.xRot=-.42F;rightArm.yRot=leftArm.yRot=0;rightArm.zRot=-.28F;leftArm.zRot=.28F;head.xRot=.05F;}
                    default->{
                        // 0.4.159: leaning back on the rail with both elbows on the wood, the two mirror images, moving the same small amount.
                        float drift=(float)Math.sin(age*.027F)*.04F;
                        body.xRot=-.12F;body.y+=(float)Math.sin(age*.035F)*.06F;head.xRot=.08F;head.yRot=man?.32F:-.32F;
                        leftArm.xRot=.5F;rightArm.xRot=.5F;leftArm.zRot=-.2F;rightArm.zRot=.2F;
                        if(man){rightArm.xRot=.42F+drift;}else{leftArm.xRot=.42F+drift;}
                        if((phase&1)==1){head.zRot=man?.035F:-.035F;head.yRot=0;}
                    }
                }
            }
            if(role==LiteraryActor.DANCER){
                // Neither the clock nor a reader's private stop should leave vanilla arm bob playing.
                leftArm.xRot=rightArm.xRot=-.8F;leftArm.zRot=-.55F;rightArm.zRot=.55F;
                body.yRot=phase==1?(float)Math.sin(age*.045)*.18F:0;
                leftLeg.xRot=phase==1?(float)Math.sin(age*.08)*.22F:0;rightLeg.xRot=-leftLeg.xRot;
            }
            if(role==LiteraryActor.OLD_MAN){body.xRot=.19F;head.xRot=.14F;leftArm.xRot=rightArm.xRot=-.1F;}
            if(role==LiteraryActor.COFFIN_WOMAN&&phase==1)laidOut();
            if(role==LiteraryActor.FATHER)father(phase,age);
            if(role==LiteraryActor.BROTHER&&phase>0)asleep(age);
            if(role==LiteraryActor.STRANGER&&io.github.knaitoe.theoldesthouse.labyrinth.PeopleLights.inBed(phase))asleep(age);
            // 0.4.253: Kelly asleep on the floor, pulling herself along by her arms, one and then the other; her legs trail; her face slack.
            if(role==LiteraryActor.STRANGER&&io.github.knaitoe.theoldesthouse.labyrinth.PeopleLights.dragging(phase)){float pull=age*.05F;body.xRot=0;head.xRot=-.3F;head.zRot=.12F;rightArm.xRot=-2.7F+(float)Math.sin(pull)*.65F;leftArm.xRot=-2.7F-(float)Math.sin(pull)*.65F;rightArm.zRot=.22F;leftArm.zRot=-.22F;leftLeg.xRot=rightLeg.xRot=0;leftLeg.yRot=rightLeg.yRot=0;leftLeg.zRot=-.04F;rightLeg.zRot=.04F;hat.copyFrom(head);}
            if(role==LiteraryActor.KILLER)killer(phase,age);
            // 0.4.227: the last swimmer swims the same crawl as Tess, slower.
            if(role==LiteraryActor.STRANGER&&io.github.knaitoe.theoldesthouse.labyrinth.LastSwimmer.swimmer(phase)){float stroke=age*.07F;body.xRot=0;head.xRot=-.8F;leftArm.xRot=rightArm.xRot=-2.65F+(float)Math.sin(stroke)*.55F;leftArm.zRot=-.18F-Math.max(0,(float)Math.cos(stroke))*.5F;rightArm.zRot=-leftArm.zRot;leftLeg.xRot=(float)Math.sin(age*.14)*.18F;rightLeg.xRot=-leftLeg.xRot;hat.copyFrom(head);}
            // 0.4.654: the swimmer out of the water, standing on the great staircase (labyrinth.StairCompany): arms down, head a little bowed.
            if(role==LiteraryActor.STRANGER&&phase==io.github.knaitoe.theoldesthouse.labyrinth.LastSwimmer.STOOD)head.xRot=.3F;
            if(LiteraryActor.lakePartner(role)){
                if(phase==2||phase==6){float stroke=age*.095F;body.xRot=0;head.xRot=-.8F;leftArm.xRot=rightArm.xRot=-2.65F+(float)Math.sin(stroke)*.55F;leftArm.zRot=-.18F-Math.max(0,(float)Math.cos(stroke))*.5F;rightArm.zRot=-leftArm.zRot;leftLeg.xRot=(float)Math.sin(age*.18)*.18F;rightLeg.xRot=-leftLeg.xRot;hat.copyFrom(head);}
                else if(phase==1){leftLeg.xRot=rightLeg.xRot=-1.45F;leftLeg.yRot=.12F;rightLeg.yRot=-.12F;leftArm.xRot=rightArm.xRot=-.35F;leftArm.zRot=-.12F;rightArm.zRot=.12F;}
                // Hanging upright in the water: one arm straight up, the other out for balance, treading slowly.
                else if(phase==3){float tread=age*.14F;rightArm.xRot=-2.95F+(float)Math.sin(age*.22F)*.07F;rightArm.zRot=.1F;leftArm.xRot=-.3F+(float)Math.sin(tread)*.2F;leftArm.zRot=-.5F-(float)Math.cos(tread)*.15F;leftLeg.xRot=(float)Math.sin(tread)*.3F;rightLeg.xRot=-leftLeg.xRot;head.xRot=-.25F;hat.copyFrom(head);}
                else if(phase==4){body.xRot=.2F;leftArm.xRot=-.75F;rightArm.xRot=-1.2F;}
            }
            if(role==LiteraryActor.LAKE_WAX){head.xRot=.2F;leftArm.xRot=-.9F;rightArm.xRot=-1.7F+(float)Math.sin(age*.035)*.18F;}

        }
        /** A guarded left leg bears less weight each night; the final state cannot take a stride. */
        private void father(int phase,float age){
            float breath=(float)Math.sin(age*.065F),stride=(float)Math.cos(walk*.6662F);
            if(phase==4){
                float lift=(float)Math.sin(age*.21F);body.xRot=.3F;head.xRot=.12F;leftLeg.xRot=-.35F+lift*.08F;rightLeg.xRot=-.42F+lift*.08F;leftArm.xRot=rightArm.xRot=-.35F+lift*.18F;leftArm.zRot=-.18F;rightArm.zRot=.18F;body.y+=Math.max(0,lift)*.7F;
            }else if(phase>=3){
                body.xRot=.38F;body.zRot=-.12F;head.xRot+=.2F;
                leftLeg.xRot=-.8F;leftLeg.zRot=-.28F;rightLeg.xRot=-1.15F;
                leftArm.xRot=-.55F;rightArm.xRot=-.4F;rightArm.zRot=.23F;
                for(var part:new ModelPart[]{head,body,leftArm,rightArm,leftLeg,rightLeg})part.y+=5;
                body.y+=breath*.12F;
            }else{
                float pain=phase>=2?1F:.3F;
                leftLeg.xRot=.18F*pain-stride*amount*(.65F-.43F*pain);
                rightLeg.xRot=stride*amount*.85F;
                leftLeg.zRot=-.05F*pain;body.zRot=-.075F*pain;
                body.xRot+=.08F*pain;body.y+=(float)Math.sin(walk*1.33F)*amount*.45F*pain;
                rightArm.xRot=-.2F*pain;rightArm.zRot=.2F*pain;
                leftArm.xRot=-stride*amount*.28F;
            }
            hat.copyFrom(head);
        }
        public void animateFather(int phase,float stride,float strength,float age){
            for(var part:new ModelPart[]{head,body,leftArm,rightArm,leftLeg,rightLeg})part.getAllParts().forEach(ModelPart::resetPose);
            young=false;walk=stride;amount=strength;pose(LiteraryActor.FATHER,phase,age);
        }
        /**
         * Watching (0), searching (1), running (2), crouched at the pile (3); and (0.4.120) hacking at a carcass (4), hauling
         * one by a leg (5), rocked back by a shove (6), the axe up in both hands (7) and dragging a reader (8). He carries
         * himself low and heavy and makes no sound of his own; a blow is a two-handed overhead chop out of the raised axe.
         */
        private void killer(int phase,float age){
            float breath=(float)Math.sin(age*.07F);
            rightArm.zRot+=.1F;leftArm.zRot-=.1F;
            switch(phase){
                case 1->{float stride=walk*.42F,swing=(float)Math.cos(stride),plant=Math.abs((float)Math.sin(stride));
                    body.xRot+=.2F;head.xRot+=.18F;
                    leftLeg.xRot=swing*1.0F*amount;rightLeg.xRot=-swing*1.0F*amount;
                    leftArm.xRot=swing*.35F*amount;rightArm.xRot=-.22F-swing*.12F*amount;rightArm.zRot=.18F;
                    body.zRot=(float)Math.sin(stride)*.08F*amount;body.yRot=(float)Math.sin(stride)*.1F*amount;
                    lower(plant*.8F*amount);head.yRot+=(float)Math.sin(age*.045F)*.7F;}
                case 2->{float stride=walk*.6662F,swing=(float)Math.cos(stride);
                    body.xRot=.62F;head.xRot=-.42F;leftLeg.xRot=swing*1.4F*amount;rightLeg.xRot=-swing*1.4F*amount;
                    leftArm.xRot=-1.15F-swing*.35F*amount;leftArm.zRot=-.28F;rightArm.xRot=-2.7F+swing*.12F*amount;rightArm.zRot=.25F;
                    body.yRot=swing*.12F*amount;lower(Math.abs((float)Math.sin(stride))*.7F*amount);}
                case 3->{body.xRot=.62F;head.xRot=.5F;head.zRot=.34F;leftArm.xRot=-1.3F;leftArm.yRot=.25F;rightArm.xRot=-.55F;
                    leftLeg.xRot=-.5F;rightLeg.xRot=.28F;}
                case 4->{body.xRot=.72F;head.xRot=.6F;head.zRot=.1F;leftLeg.xRot=-.45F;rightLeg.xRot=.3F;leftLeg.zRot=-.08F;rightLeg.zRot=.08F;
                    leftArm.xRot=-1.15F;leftArm.zRot=-.22F;rightArm.xRot=-2.55F+breath*.05F;rightArm.zRot=.12F;lower(1.2F+breath*.3F);}
                case 5->{float stride=walk*.4F,swing=(float)Math.cos(stride);
                    body.xRot=.58F;head.xRot=-.15F;leftLeg.xRot=swing*.75F*amount;rightLeg.xRot=-swing*.75F*amount;
                    leftArm.xRot=.7F;leftArm.zRot=-.14F;leftArm.yRot=.12F;rightArm.xRot=-.3F-swing*.15F*amount;rightArm.zRot=.2F;
                    body.yRot=-.12F;lower(Math.abs((float)Math.sin(stride))*.6F*amount);}
                case 6->{body.xRot=-.2F;head.xRot=-.38F;head.zRot=.14F;leftArm.xRot=-.6F;leftArm.zRot=-.85F;rightArm.xRot=-.9F;rightArm.zRot=.6F;
                    rightLeg.xRot=.5F;leftLeg.xRot=-.18F;}
                case 7->{float tremble=(float)Math.sin(age*1.7F)*.03F;
                    body.xRot=-.14F;head.xRot=-.18F;rightArm.xRot=-3.05F+tremble;rightArm.zRot=-.08F;leftArm.xRot=-2.75F+tremble;leftArm.zRot=.38F;
                    leftLeg.xRot=-.32F;rightLeg.xRot=.32F;}
                case 8->{float stride=walk*.45F,swing=(float)Math.cos(stride);
                    body.xRot=.55F;head.xRot=.08F;leftLeg.xRot=swing*.85F*amount;rightLeg.xRot=-swing*.85F*amount;
                    leftArm.xRot=.9F;leftArm.zRot=-.06F;rightArm.xRot=-.22F-swing*.1F*amount;rightArm.zRot=.2F;
                    // Now and then he looks back over his shoulder at what he is pulling.
                    float glance=net.minecraft.util.Mth.clamp(((float)Math.sin(age*.035F)-.82F)*8,0,1);head.yRot+=glance*1.9F;head.xRot-=glance*.3F;
                    lower(Math.abs((float)Math.sin(stride))*.8F*amount);}
                default->{body.xRot+=.2F;head.xRot+=.12F;
                    float tic=net.minecraft.util.Mth.clamp(((float)Math.sin(age*.031F)-.96F)*25,0,1);
                    head.yRot+=(float)Math.sin(age*.025F)*.3F;head.zRot=(float)Math.sin(age*.013F)*.18F+tic*.4F;
                    rightArm.xRot=-.15F+breath*.03F;leftArm.xRot=.04F-breath*.03F;lower(breath*.35F);}
            }
            if(attackTime>0){float t=attackTime;rightArm.xRot=-3.05F+t*3.6F;rightArm.yRot=0;rightArm.zRot=.1F;leftArm.xRot=-2.75F+t*3.15F;leftArm.zRot=.38F*(1-t);
                body.xRot+=(float)Math.sin(t*Math.PI)*.45F;head.xRot+=t*.25F;}
            // Coat tails trail the stride; they hang a little behind whichever leg is forward.
            tailRight.xRot=Math.max(0,-rightLeg.xRot)*.35F;tailLeft.xRot=Math.max(0,-leftLeg.xRot)*.35F;
        }
        /** The killer's leaning phases take the native crouch's offsets, so the torso stays on the legs. */
        static boolean crouches(int phase){return switch(phase){case 2,3,4,5,8->true;default->false;};}
        /**
         * 0.4.602, the lodging house (labyrinth.LodgingPeople), after a seat has had its say: Rae's hands together in front of her, working
         * at each other; Dan's hand in his coat pocket, and held out to be looked at; Vera's hands at work on the table; Daniel held in his
         * frame, elbows down and wrists up at the straps either side of him, his head hanging unless he is speaking; a failed body's arms up
         * behind its head to the post, a palm flat on a hatch with the head tipped to it, fingers hooked round a door's frame.
         */
        /**
         * 0.4.622, A Little Longer (labyrinth.LongerRowan): Rowan seated at the bench with both hands in the back of the radio, the
         * fingers at work by turns, the head bent to it and moving a little with the tune they hum; at the shelf, one hand up at a tag
         * on a set and the head tipped to read it; at the counter, both hands on its top, leaning on them, the head up to the door.
         * Walking is the ordinary walk.
         */
        /**
         * 0.4.643, A sort of thing (labyrinth.KingBrothers): the two brothers. Arm in arm, each with his inner arm over the other's
         * shoulders (Tweedledum stands on the left of the pair, so it is his right arm and his brother's left); pointing the way with
         * the free arm, straight out to the side, in opposite directions; dressing, both hands busy at the chest with knots and
         * bolsters; fighting, the sword arm up and coming down by turns, the other arm out to guard; running, both arms up.
         */
        void brothers(int gesture,float age,boolean dum,boolean speaking){
            final int LINKED=0,POINTING=1,DRESSING=2,FIGHTING=3,RUNNING=4,ALONE=5;
            float sway=net.minecraft.util.Mth.sin(age*.06F)*.04F;
            // The inner arm over the other's shoulders: raised out to the side and a little forward, the hand coming down on him.
            if(gesture==LINKED||gesture==POINTING){
                if(dum){rightArm.zRot=1.95F+sway;rightArm.xRot=-.25F;rightArm.yRot=0;}else{leftArm.zRot=-1.95F-sway;leftArm.xRot=-.25F;leftArm.yRot=0;}
            }
            switch(gesture){
                case LINKED->{if(dum){leftArm.xRot=.05F;leftArm.zRot=-.08F;}else{rightArm.xRot=.05F;rightArm.zRot=.08F;}}
                case POINTING->{
                    // The free arm straight out to his own side, finger first: the two of them point opposite ways.
                    if(dum){leftArm.zRot=-1.45F+sway;leftArm.xRot=-.15F;leftArm.yRot=0;if(!speaking)head.yRot+=.35F;}
                    else{rightArm.zRot=1.45F-sway;rightArm.xRot=-.15F;rightArm.yRot=0;if(!speaking)head.yRot-=.35F;}
                }
                case DRESSING->{float t=net.minecraft.util.Mth.sin(age*.35F+(dum?0:1.7F));
                    rightArm.xRot=-1.15F+t*.18F;rightArm.yRot=-.45F;rightArm.zRot=0;leftArm.xRot=-1.15F-t*.18F;leftArm.yRot=.45F;leftArm.zRot=0;
                    if(!speaking)head.xRot+=.35F;}
                case FIGHTING->{float t=(age*.22F+(dum?0:3.1F))%((float)Math.PI*2);float down=t<Math.PI?net.minecraft.util.Mth.sin(t):0;
                    rightArm.xRot=-2.7F+down*2.1F;rightArm.yRot=-.1F;rightArm.zRot=.1F;leftArm.xRot=-1.0F;leftArm.yRot=.5F;leftArm.zRot=0;
                    body.yRot=-.15F+down*.3F;}
                case RUNNING->{float t=net.minecraft.util.Mth.sin(age*.9F);
                    rightArm.xRot=-2.8F+t*.3F;rightArm.zRot=.2F;leftArm.xRot=-2.8F-t*.3F;leftArm.zRot=-.2F;}
                // 0.4.654, one of them on his own on the great staircase (labyrinth.StairCompany): the arm that would be over his
                // brother's shoulders hangs at his side, and he points the way with the other, as he does arm in arm.
                case ALONE->{
                    if(dum){rightArm.xRot=.05F;rightArm.yRot=0;rightArm.zRot=.08F;leftArm.zRot=-1.45F+sway;leftArm.xRot=-.15F;leftArm.yRot=0;if(!speaking)head.yRot+=.35F;}
                    else{leftArm.xRot=.05F;leftArm.yRot=0;leftArm.zRot=-.08F;rightArm.zRot=1.45F-sway;rightArm.xRot=-.15F;rightArm.yRot=0;if(!speaking)head.yRot-=.35F;}
                }
                default->{}
            }
        }
        /**
         * 0.4.644, A sort of thing (labyrinth.KingQueen): the Queen. Waiting, her hands folded at her waist; running on the spot with a
         * reader by the hand, her right arm out to the side holding theirs, the other arm pumping and her knees coming up fast; walking,
         * the ordinary walk; looking back at the peg from the far side of the field, pointing to it.
         */
        void queen(int gesture,float age,boolean speaking){
            final int WAITING=0,RUNNING=1,LOOKING=3;
            switch(gesture){
                case WAITING->{rightArm.xRot=-.9F;rightArm.yRot=-.6F;rightArm.zRot=0;leftArm.xRot=-.9F;leftArm.yRot=.6F;leftArm.zRot=0;}
                case RUNNING->{float t=net.minecraft.util.Mth.sin(age*.95F);
                    rightArm.xRot=-.35F;rightArm.yRot=0;rightArm.zRot=.95F;
                    leftArm.xRot=-t*1.1F;leftArm.yRot=0;leftArm.zRot=-.08F;
                    rightLeg.xRot=t*1.15F;leftLeg.xRot=-t*1.15F;rightLeg.yRot=leftLeg.yRot=0;
                    if(!speaking)head.xRot-=.12F;}
                case LOOKING->{rightArm.xRot=-1.45F;rightArm.yRot=-.08F;rightArm.zRot=0;leftArm.xRot=.05F;leftArm.yRot=0;leftArm.zRot=-.06F;}
                default->{}
            }
        }
        /**
         * 0.4.644, A sort of thing (labyrinth.KingGuard): the Guard. Standing, his hands behind his back; looking at a reader through his
         * glass, both hands up to his eyes; the glass lowered, held at his chest in both hands.
         */
        void guard(int gesture,float age){
            final int STANDING=0,LOOKING=1,LOWERED=2;
            switch(gesture){
                case STANDING->{rightArm.xRot=.5F;rightArm.yRot=.4F;rightArm.zRot=0;leftArm.xRot=.5F;leftArm.yRot=-.4F;leftArm.zRot=0;}
                case LOOKING->{float t=net.minecraft.util.Mth.sin(age*.08F)*.03F;rightArm.xRot=-1.95F+t;rightArm.yRot=-.5F;rightArm.zRot=0;leftArm.xRot=-1.95F+t;leftArm.yRot=.5F;leftArm.zRot=0;}
                case LOWERED->{rightArm.xRot=-.85F;rightArm.yRot=-.38F;rightArm.zRot=0;leftArm.xRot=-.85F;leftArm.yRot=.38F;leftArm.zRot=0;}
                default->{}
            }
        }
        /**
         * 0.4.645, A sort of thing (labyrinth.KingCaterpillar): the Caterpillar, seated on the mushroom's cap (ActorSeat lowers it and
         * bends its knees). Sitting, its arms folded in front of it and its body swaying a little, slowly; speaking, one hand raised
         * and turning as it talks, the other still folded.
         */
        /**
         * 0.4.646, A sort of thing (labyrinth.KingCourt): the court of cards. The King of Hearts stands with his hands together in front;
         * the Queen of Hearts the same, and points at the dock to sentence (and up at the Cat when it is over them); the herald holds his
         * scroll up in both hands to read. The Cat is only its head, with its ears, bobbing a little in the air.
         */
        void court(int phase,int gesture,float age,boolean speaking){
            final int KING=223,QUEEN=224,HERALD=225,READING=1,LOOKING_UP=2;
            if(phase==226){
                body.visible=false;leftArm.visible=false;rightArm.visible=false;leftLeg.visible=false;rightLeg.visible=false;coat.visible=false;gown.visible=false;
                ears.visible=true;head.y+=net.minecraft.util.Mth.sin(age*.08F)*.6F;head.zRot=net.minecraft.util.Mth.sin(age*.05F)*.08F;hat.copyFrom(head);return;
            }
            // The card is painted on the body: the long coat strangers wear would cover it.
            coat.visible=false;
            float breathe=net.minecraft.util.Mth.sin(age*.07F)*.03F;
            if(phase==HERALD){
                if(gesture==READING){rightArm.xRot=-1.15F+breathe;rightArm.yRot=-.32F;rightArm.zRot=0;leftArm.xRot=-1.15F-breathe;leftArm.yRot=.32F;leftArm.zRot=0;}
                else{rightArm.xRot=breathe;rightArm.yRot=0;rightArm.zRot=.06F;leftArm.xRot=-breathe;leftArm.yRot=0;leftArm.zRot=-.06F;}
                return;
            }
            // The King and Queen: hands together at the waist.
            rightArm.xRot=-.55F+breathe;rightArm.yRot=-.5F;rightArm.zRot=0;leftArm.xRot=-.55F-breathe;leftArm.yRot=.5F;leftArm.zRot=0;
            if(phase==QUEEN&&gesture==READING){rightArm.xRot=-1.55F;rightArm.yRot=-.1F;}
            if(phase==QUEEN&&gesture==LOOKING_UP){rightArm.xRot=-2.55F;rightArm.yRot=-.15F;}
            if(phase==KING&&speaking){rightArm.xRot=-1.05F+net.minecraft.util.Mth.sin(age*.3F)*.1F;rightArm.yRot=-.2F;}
        }
        /** Sitting on a seat this many pixels high: hips down onto it (over the model's scale), legs forward, hands in the lap. */
        void sit(float seatHeight,float scale){
            float lower=12-seatHeight/Math.max(.1F,scale);for(var part:new ModelPart[]{head,body,leftArm,rightArm,leftLeg,rightLeg})part.y+=lower;
            leftLeg.xRot=rightLeg.xRot=-1.45F;leftLeg.yRot=.1F;rightLeg.yRot=-.1F;leftArm.xRot=rightArm.xRot=-.35F;
        }
        /**
         * 0.4.840: whoever has both legs out before them has their coat down to the seat and no farther, and their gown over the thighs:
         * both hung from the shoulders to the shins, through the chair and out below it. After every pose, so that one that leaves the
         * coat off still does. The gown goes with the right leg and is turned back by as much as that leg stands out to the side.
         */
        private void sat(){
            if(!riding&&!(jointed?hipRight<-1&&hipLeft<-1:rightLeg.xRot<-1&&leftLeg.xRot<-1))return;
            if(coat.visible){coat.visible=false;coatSat.visible=true;}
            if(gown.visible&&rightLeg.visible&&!jointed){gown.visible=false;lap.visible=true;lap.zRot=-rightLeg.yRot;lap.yScale=12F/14;}
        }
        /** Set for the pencil pass over a guest at the feast: the hat layer would draw every edge of the head twice, a cage round it. */
        boolean pencil;
        /**
         * 0.4.648, A sort of thing (labyrinth.KingFeast): a guest at the feast, seated (ActorSeat lowers the hips to the chair's seat and
         * bends the knees) and sat up to the table, two pixels forward on the seat, with the hands flat on the cloth: the shoulders are
         * five pixels over the board's top, so an arm at {@link #AT_TABLE} comes down onto it with its underside clear of the table's
         * edge. Their long coats would go down through the seat. Filled in, each is at table in their own way: the Guard lifts a hand to
         * his mouth as at a glass, the Knight nods forward and catches himself, the herald raises a hand as if to read something out,
         * the Kings and Queens keep their hands together, and whoever is speaking talks with a hand. Nobody cuts anything: everything
         * on the table has been introduced. Drawn, they are as still as a drawing.
         */
        /** 0.4.771, Until Evening (labyrinth/LowryPeople): seated, the long coat's skirt is left off (it would hang down through the
         * chair; the coat painted on the body and arms still reads as one). Hands in the lap; asleep with the chin down; bent over a
         * pad or a letter in the lap, the pencil hand moving; or holding a hand of cards. */
        void lowry(int gesture,float age,boolean seated,int id){
            if(seated)coat.visible=false;
            float t=age+id*13;
            switch(gesture){
                case io.github.knaitoe.theoldesthouse.labyrinth.LowryPeople.SIT->{if(seated){rightArm.xRot=-.45F;leftArm.xRot=-.45F;rightArm.yRot=-.25F;leftArm.yRot=.25F;}}
                case io.github.knaitoe.theoldesthouse.labyrinth.LowryPeople.DOZE->{head.xRot=.6F;head.yRot=0;hat.xRot=head.xRot;hat.yRot=0;rightArm.xRot=-.4F;leftArm.xRot=-.4F;rightArm.yRot=-.3F;leftArm.yRot=.3F;body.xRot=.08F;}
                case io.github.knaitoe.theoldesthouse.labyrinth.LowryPeople.PAD->{head.xRot=.45F;hat.xRot=head.xRot;leftArm.xRot=-.8F;leftArm.yRot=.3F;rightArm.xRot=-.95F+net.minecraft.util.Mth.sin(t*.35F)*.05F;rightArm.yRot=-.2F+net.minecraft.util.Mth.cos(t*.27F)*.06F;}
                case io.github.knaitoe.theoldesthouse.labyrinth.LowryPeople.CARDS->{head.xRot=.3F;hat.xRot=head.xRot;leftArm.xRot=-1.05F;leftArm.yRot=.45F;rightArm.xRot=-1.0F+net.minecraft.util.Mth.sin(t*.2F)*.08F;rightArm.yRot=-.4F;}
                case io.github.knaitoe.theoldesthouse.labyrinth.LowryPeople.DRIVE->{rightArm.xRot=-1.25F;leftArm.xRot=-1.25F;rightArm.yRot=-.18F;leftArm.yRot=.18F;}
                // 0.4.775, the watch (labyrinth/LowryWatch): down on the floor, arms over the head; and striking down at someone there, once
                // a blow (every fifteen ticks), the head bent to them.
                case io.github.knaitoe.theoldesthouse.labyrinth.LowryPeople.DOWN->{for(var part:new ModelPart[]{rightLeg,leftLeg}){part.xRot=0;part.yRot=0;part.zRot=0;}rightArm.xRot=-2.6F;leftArm.xRot=-2.4F;rightArm.yRot=-.5F;leftArm.yRot=.5F;head.xRot=0;head.yRot=.35F;hat.copyFrom(head);body.xRot=0;}
                case io.github.knaitoe.theoldesthouse.labyrinth.LowryPeople.STRIKE->{float swing=net.minecraft.util.Mth.sin(t*(net.minecraft.util.Mth.TWO_PI/15F));rightArm.xRot=-1.7F+swing*1.1F;rightArm.yRot=-.15F;leftArm.xRot=-.4F;head.xRot=.55F;hat.copyFrom(head);body.xRot=.22F+swing*.08F;}
                // 0.4.788, the camp (labyrinth/LowryHours): dead in the chair, the head fallen forward and over, the arms hanging.
                case io.github.knaitoe.theoldesthouse.labyrinth.LowryPeople.DEAD->{head.xRot=.95F;head.yRot=0;head.zRot=.35F;hat.copyFrom(head);rightArm.xRot=-.1F;leftArm.xRot=-.12F;rightArm.yRot=0;leftArm.yRot=0;rightArm.zRot=.08F;leftArm.zRot=-.08F;body.xRot=.3F;}
                // 0.4.789, the camp, part 2. Eating: what they were given held up to the mouth, the head down to it, a little chewing.
                case io.github.knaitoe.theoldesthouse.labyrinth.LowryPeople.EAT->{float chew=net.minecraft.util.Mth.sin(t*.9F)*.04F;head.xRot=.3F;head.yRot=0;hat.copyFrom(head);rightArm.xRot=-1.95F+chew;rightArm.yRot=-.5F;rightArm.zRot=0;leftArm.xRot=-.55F;leftArm.yRot=.3F;}
                // Shivering: the arms wrapped round the middle, the head down, a fast shake through the arms and the head.
                case io.github.knaitoe.theoldesthouse.labyrinth.LowryPeople.SHIVER->{float shake=net.minecraft.util.Mth.sin(t*2.1F)*.03F;head.xRot=.5F;head.yRot=0;head.zRot=shake;hat.copyFrom(head);rightArm.xRot=-.9F+shake;rightArm.yRot=-.9F;rightArm.zRot=0;leftArm.xRot=-.9F-shake;leftArm.yRot=.9F;leftArm.zRot=0;body.xRot=.12F;}
                // Too weak to sit: on the side across two seats (setupRotations lays them so), the knees drawn up, the hands together.
                case io.github.knaitoe.theoldesthouse.labyrinth.LowryPeople.ACROSS->{leftLeg.xRot=rightLeg.xRot=-1.9F;leftLeg.yRot=rightLeg.yRot=0;rightArm.xRot=-1.05F;rightArm.yRot=-.45F;leftArm.xRot=-1.0F;leftArm.yRot=.45F;head.xRot=.3F;head.yRot=0;hat.copyFrom(head);}
                // 0.4.792, the first night (labyrinth/LowryBedtime): asleep on the side, as across the seats but the lower arm up under the head
                // and the upper one over in front; across the seats the knees drawn up tight, on the floor (SLEEP) less, one before the other.
                case io.github.knaitoe.theoldesthouse.labyrinth.LowryPeople.BUNK,io.github.knaitoe.theoldesthouse.labyrinth.LowryPeople.SLEEP->{boolean floor=gesture==io.github.knaitoe.theoldesthouse.labyrinth.LowryPeople.SLEEP;leftLeg.xRot=floor?-1.35F:-1.9F;rightLeg.xRot=floor?-1.0F:-1.75F;leftLeg.yRot=rightLeg.yRot=0;
                    leftArm.xRot=-2.85F;leftArm.yRot=.15F;leftArm.zRot=0;rightArm.xRot=-.95F;rightArm.yRot=-.5F;rightArm.zRot=0;head.xRot=.12F;head.yRot=0;head.zRot=0;hat.copyFrom(head);}
                // On the back on the floor (laid by setupRotations): the arms at the sides, the legs straight, the head turned a little;
                // and a cut body the same, under its coat (the cut sheet, LowryPeople.dressed).
                case io.github.knaitoe.theoldesthouse.labyrinth.LowryPeople.FLOOR,io.github.knaitoe.theoldesthouse.labyrinth.LowryPeople.CUT->{laidStill(gesture==io.github.knaitoe.theoldesthouse.labyrinth.LowryPeople.CUT?.15F:.4F);}
                // Carried: as on the floor, but the head fallen back and the arms hanging from the shoulders.
                case io.github.knaitoe.theoldesthouse.labyrinth.LowryPeople.BORNE->{laidStill(.2F);head.xRot=-.45F;hat.copyFrom(head);rightArm.xRot=-.25F;leftArm.xRot=-.25F;rightArm.zRot=.35F;leftArm.zRot=-.35F;}
                // The one at the head of a body, behind it: stooped, both arms down and forward under its shoulders.
                case io.github.knaitoe.theoldesthouse.labyrinth.LowryPeople.BEAR_HEAD->{stoop(.4F);coat.visible=false;rightArm.xRot=-.75F;rightArm.yRot=-.25F;leftArm.xRot=-.75F;leftArm.yRot=.25F;head.xRot=.45F;hat.copyFrom(head);}
                // The one at its feet, ahead of it and walking on: a little bent, the hands back at the hips round the ankles.
                case io.github.knaitoe.theoldesthouse.labyrinth.LowryPeople.BEAR_FEET->{body.xRot=.12F;rightArm.xRot=.4F;leftArm.xRot=.4F;rightArm.yRot=.15F;leftArm.yRot=-.15F;rightArm.zRot=.1F;leftArm.zRot=-.1F;head.xRot=.1F;hat.copyFrom(head);}
                // Dragging a body by the wrists, walking backward: stooped low, the arms down and forward to them.
                case io.github.knaitoe.theoldesthouse.labyrinth.LowryPeople.DRAG->{stoop(.8F);coat.visible=false;rightArm.xRot=-.5F;rightArm.yRot=-.12F;leftArm.xRot=-.5F;leftArm.yRot=.12F;head.xRot=.2F;hat.copyFrom(head);}
                // Dragged: on the back, the arms up over the head, by the wrists.
                case io.github.knaitoe.theoldesthouse.labyrinth.LowryPeople.DRAGGED->{laidStill(.25F);rightArm.xRot=-2.85F;leftArm.xRot=-2.85F;rightArm.zRot=.12F;leftArm.zRot=-.12F;}
                // Holding someone down: kneeling on them, both arms straight down onto them.
                case io.github.knaitoe.theoldesthouse.labyrinth.LowryPeople.PIN->{kneel();coat.visible=false;rightArm.xRot=-.55F;leftArm.xRot=-.55F;rightArm.yRot=-.1F;leftArm.yRot=.1F;body.xRot=.35F;head.xRot=.55F;hat.copyFrom(head);}
                // Held down: on the back, the arms out, a slow struggle in them and the legs.
                case io.github.knaitoe.theoldesthouse.labyrinth.LowryPeople.PINNED->{laidStill(.5F);float pull=net.minecraft.util.Mth.sin(t*.2F)*.18F;rightArm.zRot=1.3F+pull;leftArm.zRot=-1.3F+pull;rightLeg.xRot=net.minecraft.util.Mth.sin(t*.15F)*.15F;leftLeg.xRot=-rightLeg.xRot;head.yRot=net.minecraft.util.Mth.sin(t*.11F)*.5F;hat.copyFrom(head);}
                // Striking with a slat, both hands on it: up over the head and down, once a blow (every eighteen ticks).
                case io.github.knaitoe.theoldesthouse.labyrinth.LowryPeople.SLAT->{float swing=net.minecraft.util.Mth.sin(t*(net.minecraft.util.Mth.TWO_PI/18F));rightArm.xRot=-2.2F+swing*1.0F;leftArm.xRot=-2.2F+swing*1.0F;rightArm.yRot=-.3F;leftArm.yRot=.3F;rightArm.zRot=0;leftArm.zRot=0;head.xRot=.4F;hat.copyFrom(head);body.xRot=.15F+swing*.1F;}
                // Kneeling at a body to cut it: the right hand working forward and back, the left holding, the head bent to it.
                case io.github.knaitoe.theoldesthouse.labyrinth.LowryPeople.KNEEL->{kneel();coat.visible=false;rightArm.xRot=-1.0F+net.minecraft.util.Mth.sin(t*.5F)*.35F;rightArm.yRot=-.2F;leftArm.xRot=-.7F;leftArm.yRot=.25F;body.xRot=.35F;head.xRot=.7F;hat.copyFrom(head);}
                // At the fire with something to cook: standing, both arms out at the waist, still.
                case io.github.knaitoe.theoldesthouse.labyrinth.LowryPeople.COOK->{rightArm.xRot=-.85F;leftArm.xRot=-.85F;rightArm.yRot=-.15F;leftArm.yRot=.15F;head.xRot=.4F;hat.copyFrom(head);}
                // 0.4.791, the camp, part 3. A child in the arms: standing, a little back under the weight, both forearms forward and in
                // under what is held, the head bent to it.
                case io.github.knaitoe.theoldesthouse.labyrinth.LowryPeople.CRADLE->{coat.visible=false;body.xRot=-.06F;rightArm.xRot=-1.15F;leftArm.xRot=-1.05F;rightArm.yRot=-.55F;leftArm.yRot=.6F;rightArm.zRot=0;leftArm.zRot=0;head.xRot=.55F;head.yRot=0;hat.copyFrom(head);}
                // Reaching after a body carried off: leaning on toward it, both arms out at the shoulders, the hands open, the head up to it.
                case io.github.knaitoe.theoldesthouse.labyrinth.LowryPeople.REACH->{float sway=net.minecraft.util.Mth.sin(t*.4F)*.06F;body.xRot=.3F;rightArm.xRot=-1.55F+sway;leftArm.xRot=-1.5F-sway;rightArm.yRot=-.08F;leftArm.yRot=.08F;rightArm.zRot=0;leftArm.zRot=0;head.xRot=-.25F;head.yRot=0;hat.copyFrom(head);}
                default->{}
            }
        }
        /** 0.4.789: laid still on the back (setupRotations lays the body down): the arms at the sides, the legs straight, the head turned. */
        private void laidStill(float turn){
            for(var part:new ModelPart[]{rightArm,leftArm,rightLeg,leftLeg}){part.xRot=0;part.yRot=0;part.zRot=0;}
            rightArm.zRot=.08F;leftArm.zRot=-.08F;body.xRot=0;head.xRot=0;head.yRot=turn;head.zRot=0;hat.copyFrom(head);
        }
        /** 0.4.789: stooped from the hips, as a crouch: the body forward, the head and the arms lowered with it, the legs back under it.
         * The coat's skirt is left off for it (it would swing out behind as the body bends). */
        private void stoop(float lean){
            body.xRot=lean;float drop=lean*6.4F;body.y+=drop*.5F;head.y+=drop;rightArm.y+=drop;leftArm.y+=drop;rightLeg.z+=lean*8;leftLeg.z+=lean*8;rightLeg.y+=lean*.4F;leftLeg.y+=lean*.4F;
        }
        /** 0.4.789: on the knees: lowered seven pixels, the legs back along the floor from the hips. */
        private void kneel(){
            for(var part:new ModelPart[]{head,body,leftArm,rightArm,leftLeg,rightLeg})part.y+=7;
            rightLeg.xRot=leftLeg.xRot=1.5F;rightLeg.yRot=leftLeg.yRot=0;rightLeg.zRot=.05F;leftLeg.zRot=-.05F;
        }
        /**
         * 0.4.789: one of Lowry's people in a gesture, dressed as the renderer dresses them, for a review frame drawn without a world
         * (client.LowryPoseProof). seat is the seat's height in pixels (0 off a seat): the hips lowered onto it and the legs forward, as
         * the renderer seats anyone.
         */
        public void lowryFrame(int phase,int gesture,float age,int seat){
            head.getAllParts().forEach(ModelPart::resetPose);body.getAllParts().forEach(ModelPart::resetPose);leftLeg.getAllParts().forEach(ModelPart::resetPose);
            rightLeg.getAllParts().forEach(ModelPart::resetPose);leftArm.getAllParts().forEach(ModelPart::resetPose);rightArm.getAllParts().forEach(ModelPart::resetPose);
            young=false;dress(LiteraryActor.STRANGER,phase);ownLeftArm(false);
            if(seat>0)sit(seat,1);
            lowry(gesture,age,seat>0,0);sat();
            hat.copyFrom(head);
        }
        void feast(int phase,float age,boolean speaking,boolean filled,int id){
            coat.visible=false;gown.visible=false;hat.visible=!pencil;
            for(var part:new ModelPart[]{head,body,leftArm,rightArm,leftLeg,rightLeg})part.z-=2;
            rightArm.xRot=AT_TABLE;rightArm.yRot=-.2F;rightArm.zRot=0;leftArm.xRot=AT_TABLE;leftArm.yRot=.2F;leftArm.zRot=0;
            hat.copyFrom(head);
            if(!filled)return;
            // Breathing lifts the forearms a hair off the cloth and sets them down again; never down into it.
            float breathe=(net.minecraft.util.Mth.sin(age*.07F+id)+1)*.012F;
            rightArm.xRot-=breathe;leftArm.xRot-=breathe;head.xRot+=net.minecraft.util.Mth.sin(age*.031F+id*.7F)*.05F;
            final int GUARD=229,KNIGHT=230,HERALD=231,HEARTS_KING=232;
            // Something done at table, once in a while: up over a second and a half, then down.
            float at=(age+id*37)%220,lift=at<34?net.minecraft.util.Mth.sin(at/34F*net.minecraft.util.Mth.PI):0;
            switch(phase){
                case GUARD->{rightArm.xRot=AT_TABLE-lift*.62F;rightArm.yRot=-.2F-lift*.3F;head.xRot-=lift*.16F;}
                case KNIGHT->{head.xRot+=.55F*lift;rightArm.yRot=-.3F;leftArm.yRot=.3F;}
                case HERALD->{leftArm.xRot=AT_TABLE-lift*.55F;leftArm.yRot=.2F+lift*.15F;}
                case HEARTS_KING->{rightArm.yRot=-.42F;leftArm.yRot=.42F;}
                default->{rightArm.yRot=-.38F;leftArm.yRot=.38F;}
            }
            if(speaking){float t=net.minecraft.util.Mth.sin(age*.3F);rightArm.xRot=-1.78F+t*.14F;rightArm.yRot=-.25F+t*.1F;}
            hat.copyFrom(head);
        }
        /** An arm from a seated guest's shoulder down onto the feast's table: the hand's underside a quarter of a pixel over the cloth. */
        static final float AT_TABLE=-1.28F;
        void caterpillar(int gesture,float age){
            final int SPEAKING=1;
            // Its long ringed coat is its body down to the cap: no legs show under it.
            leftLeg.visible=rightLeg.visible=false;
            float sway=net.minecraft.util.Mth.sin(age*.05F)*.06F;body.zRot+=sway;head.zRot+=sway*.6F;
            leftArm.xRot=-.9F;leftArm.yRot=.6F;leftArm.zRot=0;
            if(gesture==SPEAKING){float t=net.minecraft.util.Mth.sin(age*.3F);rightArm.xRot=-1.65F+t*.12F;rightArm.yRot=-.25F+t*.1F;rightArm.zRot=.1F;}
            else{rightArm.xRot=-.9F;rightArm.yRot=-.6F;rightArm.zRot=0;}
        }
        private void longer(int gesture,float age,boolean speaking){
            final int WORK=1,SHELF=2,COUNTER=3,HURRY=4,STOOP=5,SHOW=6,REST=7;
            switch(gesture){
                case WORK->{float r=net.minecraft.util.Mth.sin(age*.31F),q=net.minecraft.util.Mth.cos(age*.23F);
                    rightArm.xRot=-1.02F+r*.06F;rightArm.yRot=-.22F+q*.03F;rightArm.zRot=0;leftArm.xRot=-.98F-q*.05F;leftArm.yRot=.26F;leftArm.zRot=0;
                    if(!speaking){head.xRot+=.38F;head.zRot+=net.minecraft.util.Mth.sin(age*.075F)*.05F;head.yRot+=net.minecraft.util.Mth.sin(age*.0375F)*.04F;}}
                case SHELF->{float t=net.minecraft.util.Mth.sin(age*.09F);
                    rightArm.xRot=-1.75F+t*.05F;rightArm.yRot=-.12F;rightArm.zRot=0;leftArm.xRot=.05F;leftArm.yRot=0;leftArm.zRot=-.04F;
                    if(!speaking){head.xRot-=.12F;head.zRot+=.1F;}}
                case COUNTER->{rightArm.xRot=-.72F;rightArm.yRot=-.2F;rightArm.zRot=0;leftArm.xRot=-.72F;leftArm.yRot=.2F;leftArm.zRot=0;
                    body.xRot+=.12F;rightLeg.xRot=leftLeg.xRot=0;if(!speaking)head.xRot-=.18F;}
                // 0.4.623, the workbench chapter (labyrinth.LongerBench). Hurrying, while a reader holds the panel: the screwdriver hand
                // quick and small, the other flat on the case, the head down close to it.
                case HURRY->{float r=net.minecraft.util.Mth.sin(age*.95F),q=net.minecraft.util.Mth.cos(age*1.3F);
                    rightArm.xRot=-1.1F+r*.1F;rightArm.yRot=-.28F+q*.06F;rightArm.zRot=0;leftArm.xRot=-1.05F;leftArm.yRot=.34F;leftArm.zRot=0;
                    if(!speaking)head.xRot+=.48F;}
                // Stooping for the screw on the floor: bent from the hips, which stay over the feet, the knees a little bent, one hand
                // down to the boards and the other on a knee, looking at the floor.
                case STOOP->{
                    // Vanilla's crouch, taken further: the body tipped forward from the shoulders with the hips pushed back over the
                    // heels (the legs' tops move back with them), so the parts stay joined as they do when a player crouches.
                    body.xRot=.66F;body.y=3.9F;head.y=5.2F;head.xRot=.75F;
                    rightArm.y=leftArm.y=6.3F;rightLeg.z=leftLeg.z=7.2F;rightLeg.y=leftLeg.y=12.6F;rightLeg.xRot=leftLeg.xRot=0;rightLeg.yRot=leftLeg.yRot=0;
                    rightArm.xRot=-.62F;rightArm.yRot=.05F;rightArm.zRot=.06F;leftArm.xRot=-.28F;leftArm.yRot=.12F;leftArm.zRot=-.1F;}
                // Turned to the reader in the chair, holding the route out on its paper in one hand, the other on a knee.
                case SHOW->{rightArm.xRot=-1.32F;rightArm.yRot=-.18F;rightArm.zRot=0;leftArm.xRot=-.55F;leftArm.yRot=.1F;leftArm.zRot=-.05F;}
                // The tool put down: hands in the lap, sitting back.
                case REST->{float b=net.minecraft.util.Mth.sin(age*.05F)*.02F;rightArm.xRot=-.62F+b;rightArm.yRot=.22F;rightArm.zRot=.05F;leftArm.xRot=-.62F+b;leftArm.yRot=-.22F;leftArm.zRot=-.05F;
                    body.xRot-=.05F;}
                // 0.4.624, the kettle chapter (labyrinth.LongerKettle). At the kettle, standing: the right hand forward on its handle and
                // switch, the left at the side, the head down to it.
                case 8->{rightArm.xRot=-1.18F;rightArm.yRot=-.08F;rightArm.zRot=0;leftArm.xRot=.06F;leftArm.yRot=0;leftArm.zRot=-.05F;if(!speaking)head.xRot+=.32F;}
                // Carrying the two cups: both hands in front at the waist, close together, the cups held between them.
                case 9->{rightArm.xRot=-.82F;rightArm.yRot=-.32F;rightArm.zRot=0;leftArm.xRot=-.82F;leftArm.yRot=.36F;leftArm.zRot=0;if(!speaking)head.xRot+=.18F;}
                // Pouring: the right hand lifting the kettle off its base and tipping it, slowly, toward the cups; the left steadying
                // the lid; the head bent to watch the cups fill.
                case 10->{float tip=net.minecraft.util.Mth.clamp(net.minecraft.util.Mth.sin(age*.06F)*.5F+.5F,0,1);
                    rightArm.xRot=-1.3F-.12F*tip;rightArm.yRot=-.12F;rightArm.zRot=-.18F-.22F*tip;leftArm.xRot=-1.42F;leftArm.yRot=.42F;leftArm.zRot=0;if(!speaking)head.xRot+=.4F;}
                // Sat with the cup: held in the right hand above the lap, raised to drink every few seconds (the head tipping back a
                // little to it); the left hand on the knee, or holding the toast when there is some.
                case 11->{float c=(age%140)/140F;float sip=c<.09F?net.minecraft.util.Mth.sin(c/.09F*net.minecraft.util.Mth.PI):0;
                    rightArm.xRot=-.95F-.95F*sip;rightArm.yRot=-.3F+.28F*sip;rightArm.zRot=0;leftArm.xRot=-.58F;leftArm.yRot=.18F;leftArm.zRot=-.05F;
                    if(!speaking)head.xRot+=.1F-.32F*sip;}
                // 0.4.625, the radio chapter (labyrinth.LongerRadio): at the sink with their cup, both hands down in the basin, scrubbing
                // round it, the shoulders a little hunched to the job, the head down: busy with something that does not need doing.
                case 12->{float r=net.minecraft.util.Mth.sin(age*.42F),q=net.minecraft.util.Mth.cos(age*.42F);
                    rightArm.xRot=-.78F+r*.07F;rightArm.yRot=-.34F+q*.08F;rightArm.zRot=0;leftArm.xRot=-.72F;leftArm.yRot=.38F;leftArm.zRot=0;
                    body.xRot+=.1F;if(!speaking)head.xRot+=.42F;}
                // 0.4.626, the roof (labyrinth.LongerRoof). Pointing up at the patch of sky between the buildings, sitting: the right arm
                // raised up and forward, the head tipped back to follow it.
                case 13->{rightArm.xRot=-2.75F;rightArm.yRot=-.25F;rightArm.zRot=-.5F;leftArm.xRot=-.5F;leftArm.yRot=.12F;leftArm.zRot=-.05F;head.xRot-=.5F;head.yRot-=.18F;}
                // A hand held out to the reader on the bench beside them: the left arm forward and out toward them, palm up, steady.
                case 14->{float hold=net.minecraft.util.Mth.sin(age*.07F)*.015F;leftArm.xRot=-1.02F+hold;leftArm.yRot=.62F;leftArm.zRot=-.12F;rightArm.xRot=-.42F;rightArm.yRot=.08F;rightArm.zRot=.04F;}
                // Leaning in to them: the body tipped toward the bench beside, the head with it and down a little.
                case 15->{body.zRot-=.2F;head.zRot-=.24F;head.xRot+=.12F;head.x+=1.1F;leftArm.x+=1.1F;rightArm.x+=1.1F;leftArm.xRot=-.62F;leftArm.yRot=.3F;rightArm.xRot=-.42F;rightArm.yRot=.08F;}
                default->{}
            }
        }
        private void lodging(int gesture,float age,boolean speaking){
            final int WAIT=1,POCKET=2,SHOW=3,WORK=4,HELD=5,TIED=6,HATCH=7,FRAME=8,STRAIN=9,BATTER=10,REACH=11,DRAG=12,HURT=13,PIN=14,KEY=15;
            float fret=net.minecraft.util.Mth.sin(age*.11F);
            switch(gesture){
                case WAIT->{rightArm.xRot=-.62F+fret*.03F;rightArm.yRot=-.5F;rightArm.zRot=0;leftArm.xRot=-.62F-fret*.03F;leftArm.yRot=.5F;leftArm.zRot=0;}
                case POCKET->{rightArm.xRot=.14F;rightArm.yRot=0;rightArm.zRot=-.07F;if(!speaking)head.xRot+=.1F;}
                case SHOW->{rightArm.xRot=-1.2F;rightArm.yRot=-.3F;rightArm.zRot=0;if(!speaking)head.xRot+=.22F;}
                // 0.4.608: Rae with the key low in her right hand, the left cupped under it, her head bowed over it.
                case KEY->{rightArm.xRot=-.72F;rightArm.yRot=-.32F;rightArm.zRot=0;leftArm.xRot=-.58F;leftArm.yRot=.42F;leftArm.zRot=0;head.xRot+=.48F;}
                case WORK->{rightArm.xRot=-.95F+fret*.07F;rightArm.yRot=-.14F;rightArm.zRot=0;leftArm.xRot=-.95F-fret*.07F;leftArm.yRot=.14F;leftArm.zRot=0;if(!speaking)head.xRot+=.2F;}
                case HELD->{
                    // 0.4.607: strapped at the wrists either side of the frame's low half, the arms hanging straight and a little out,
                    // pulling now and then (the straps were at his shoulders, and the folded arms read as stumps).
                    float pull=Math.max(0,net.minecraft.util.Mth.sin(age*.045F))*.04F;
                    rightArm.xRot=.04F;rightArm.yRot=0;rightArm.zRot=.03F+pull;leftArm.xRot=.04F;leftArm.yRot=0;leftArm.zRot=-.03F-pull;
                    if(!speaking)head.xRot+=.32F;}
                case STRAIN->{
                    // 0.4.605: against the straps, the wrists where they are held; the body jerked forward off the plaster and the head up,
                    // shouting; a heel driven back against the frame on each blow.
                    // the wrists held where the straps are, so as the body comes forward the arms are left behind it.
                    float jerk=Math.abs(net.minecraft.util.Mth.sin(age*.52F));
                    rightArm.xRot=.06F+.34F*jerk;rightArm.yRot=0;rightArm.zRot=.03F+.06F*jerk;leftArm.xRot=.06F+.34F*jerk;leftArm.yRot=0;leftArm.zRot=-.03F-.06F*jerk;
                    body.xRot+=.07F*jerk;head.xRot-=.28F+.06F*jerk;rightLeg.xRot=.42F*jerk;leftLeg.xRot=-.05F*jerk;}
                case TIED->{rightArm.xRot=-3.3F;rightArm.yRot=0;rightArm.zRot=-.14F;leftArm.xRot=-3.3F;leftArm.yRot=0;leftArm.zRot=.14F;head.xRot+=.4F;}
                // 0.4.611 (LodgingMeeting, N11): Daniel with the weapon raised over Dan, the other hand out to keep him off;
                case 20->{float tr=net.minecraft.util.Mth.sin(age*.6F)*.04F;rightArm.xRot=-2.75F+tr;rightArm.yRot=-.15F;rightArm.zRot=-.12F;
                    leftArm.xRot=-1.15F;leftArm.yRot=.25F;leftArm.zRot=0;body.xRot+=.06F;head.xRot-=.05F;}
                // Dan with both hands on somebody's arms in front of him, leaning back against their weight;
                case 21->{float pull=net.minecraft.util.Mth.sin(age*.5F)*.05F;rightArm.xRot=-1.12F+pull;rightArm.yRot=-.38F;rightArm.zRot=0;
                    leftArm.xRot=-1.12F-pull;leftArm.yRot=.38F;leftArm.zRot=0;body.xRot-=.08F;if(!speaking)head.xRot+=.08F;}
                // Dan with both hands up between himself and the room, palms out, elbows bent.
                case 22->{rightArm.visible=false;leftArm.visible=false;bentArm.visible=true;bentArmLeft.visible=true;
                    bentArm.xRot=-.55F;bentArm.yRot=.35F;bentArm.zRot=.2F;forearm.xRot=-2.35F;forearm.yRot=0;forearm.zRot=0;
                    bentArmLeft.xRot=-.55F;bentArmLeft.yRot=-.35F;bentArmLeft.zRot=-.2F;forearmLeft.xRot=-2.35F;forearmLeft.yRot=0;forearmLeft.zRot=0;}
                // 0.4.614 (LodgingComplete, E2): Dan with his right hand flat over his own mouth, the elbow out; the other hand hanging.
                case 23->{rightArm.visible=false;bentArm.visible=true;
                    float tr=net.minecraft.util.Mth.sin(age*.7F)*.015F;
                    bentArm.xRot=-1.1F;bentArm.yRot=-.8F;bentArm.zRot=.35F;forearm.xRot=-2.45F+tr;forearm.yRot=0;forearm.zRot=-.6F;
                    leftArm.xRot=.05F;leftArm.yRot=0;leftArm.zRot=-.04F;head.xRot+=.12F;}
                // Rae with both hands up at his wrist, drawing it down, leaning in to him.
                case 24->{rightArm.xRot=-1.3F;rightArm.yRot=-.3F;rightArm.zRot=0;leftArm.xRot=-1.2F;leftArm.yRot=.34F;leftArm.zRot=0;body.xRot+=.06F;head.xRot-=.06F;}
                // 0.4.615 (LodgingSever, E3): Daniel on the bench, hands on his knees, leaning forward now and then to stand and sitting back;
                case 25->{float lean=Math.max(0,net.minecraft.util.Mth.sin(age*.06F));lean=lean*lean;
                    rightArm.xRot=-.42F-.12F*lean;rightArm.yRot=-.1F;rightArm.zRot=0;leftArm.xRot=-.42F-.12F*lean;leftArm.yRot=.1F;leftArm.zRot=0;
                    body.xRot+=.38F*lean;head.xRot-=.15F*lean;if(!speaking)head.xRot+=.15F;}
                // a failed body sat on the boards, its hands in its lap, its head down.
                // 0.4.616 (LodgingNeither): dead where he fell, laid flat by setupRotations: arms loose at the sides, one a little out,
                // legs straight, the head turned away a little.
                case 27->{rightArm.xRot=0;rightArm.yRot=0;rightArm.zRot=.35F;leftArm.xRot=-.15F;leftArm.yRot=0;leftArm.zRot=-.12F;rightLeg.xRot=0;leftLeg.xRot=.06F;rightLeg.yRot=leftLeg.yRot=0;rightLeg.zRot=.04F;leftLeg.zRot=-.08F;head.xRot=0;head.yRot=.5F;head.zRot=0;body.xRot=0;}
                // Dead in the straps: hanging forward from them, the head fallen on the chest, the arms down and a little forward, the knees gone.
                case 28->{rightArm.xRot=-.18F;rightArm.yRot=0;rightArm.zRot=.06F;leftArm.xRot=-.14F;leftArm.yRot=0;leftArm.zRot=-.06F;head.xRot=.95F;head.yRot=.12F;head.zRot=.08F;body.xRot+=.22F;rightLeg.xRot=-.12F;leftLeg.xRot=-.08F;}
                case 26->{rightArm.xRot=-.4F;rightArm.yRot=-.35F;rightArm.zRot=0;leftArm.xRot=-.4F;leftArm.yRot=.35F;leftArm.zRot=0;head.xRot+=.6F;body.xRot+=.12F;}
                // 0.4.610 (LodgingCellar): the dead post's body with the wedge out, coming loose at the joins in four stages, awake, trembling.
                // The parts drift from their sockets (a gap opens at shoulder and neck) as well as turning; arms' x set from their rest,
                // never added to, so nothing walks off across frames.
                case 16,17,18,19->{int k=gesture-15;float tr=net.minecraft.util.Mth.sin(age*1.7F)*.025F,tr2=net.minecraft.util.Mth.sin(age*2.3F+1F)*.02F;
                    float rx=rightArm.getInitialPose().x,lx=leftArm.getInitialPose().x;
                    // the left wrist stays roped to the post until the third stage, then the arm slides off it sideways, down the post
                    leftArm.xRot=-3.3F+tr;leftArm.yRot=0;leftArm.zRot=.14F;leftArm.x=lx;
                    // the right wrist slips the rope first, then the whole arm drops away from the shoulder
                    if(k==1){rightArm.xRot=-2.85F+tr2;rightArm.yRot=0;rightArm.zRot=-.32F;rightArm.x=rx;}
                    else{rightArm.xRot=-.4F+tr2;rightArm.yRot=.1F;rightArm.zRot=.12F;rightArm.y+=k>=4?2F:1.2F;rightArm.x=rx-(k>=4?1.2F:.6F);}
                    head.xRot+=.4F+tr2;
                    if(k>=2){head.y+=k==2?.8F:k==3?1.6F:2.4F;head.zRot=k==2?.35F:k==3?.55F:.75F;}
                    if(k>=3){leftArm.xRot=(k>=4?-2.45F:-2.8F)+tr;leftArm.zRot=k>=4?1.25F:.85F;leftArm.y+=k>=4?2F:1F;leftArm.x=lx+(k>=4?1.2F:.6F);rightLeg.yRot=.55F;rightLeg.zRot=.12F;}
                    if(k>=4){body.zRot=.1F;leftLeg.yRot=-.3F;}}
                case HATCH->{rightArm.xRot=-1.75F;rightArm.yRot=0;rightArm.zRot=0;head.zRot=.2F;}
                case FRAME->{leftArm.xRot=-1.4F;leftArm.yRot=.55F;leftArm.zRot=0;head.xRot+=net.minecraft.util.Mth.sin(age*.25F)*.05F;}
                // 0.4.606 (N4): a failed body at a door, both fists coming down on it in turn, the shoulders behind each, the head down;
                case BATTER->{float r=net.minecraft.util.Mth.sin(age*.55F),q=net.minecraft.util.Mth.sin(age*.55F+3.1F);
                    rightArm.xRot=-2.3F+.7F*Math.max(0,r);rightArm.yRot=-.15F;rightArm.zRot=0;leftArm.xRot=-2.3F+.7F*Math.max(0,q);leftArm.yRot=.15F;leftArm.zRot=0;
                    body.xRot+=.12F+.05F*Math.abs(r);head.xRot+=.3F;}
                // walking with its arms out at the height of a face, the fingers a little apart, the head pushed forward;
                case REACH->{float sway=net.minecraft.util.Mth.sin(age*.2F)*.06F;rightArm.xRot=-1.45F+sway;rightArm.yRot=-.12F;rightArm.zRot=0;leftArm.xRot=-1.5F-sway;leftArm.yRot=.12F;leftArm.zRot=0;
                    body.xRot+=.1F;head.xRot-=.08F;}
                // walking somebody back by the arm: one arm out behind and low, holding, the other out in front;
                case DRAG->{rightArm.xRot=.55F;rightArm.yRot=0;rightArm.zRot=.18F;leftArm.xRot=-1.3F;leftArm.yRot=.2F;leftArm.zRot=0;body.xRot+=.14F;head.xRot+=.1F;}
                // Dan, his cut hand held up to his chest in the other, looking at it;
                // 0.4.607: both elbows bent, the cut hand drawn in to the chest and the other cupped under it.
                case HURT->{rightArm.visible=false;leftArm.visible=false;bentArm.visible=true;bentArmLeft.visible=true;
                    float shake=net.minecraft.util.Mth.sin(age*.9F)*.02F;
                    bentArm.xRot=-.3F;bentArm.yRot=-.7F;bentArm.zRot=-.1F;forearm.xRot=-1.75F+shake;forearm.yRot=0;forearm.zRot=0;
                    bentArmLeft.xRot=-.25F;bentArmLeft.yRot=.62F;bentArmLeft.zRot=.1F;forearmLeft.xRot=-1.45F;forearmLeft.yRot=0;forearmLeft.zRot=0;
                    if(!speaking)head.xRot+=.42F;}
                // Vera with the pin raised to the hand he holds out, the other hand steadying his wrist.
                case PIN->{rightArm.xRot=-1.35F;rightArm.yRot=-.32F;rightArm.zRot=0;leftArm.xRot=-1.1F;leftArm.yRot=.25F;leftArm.zRot=0;if(!speaking)head.xRot+=.3F;}
                default->{}
            }
            hat.copyFrom(head);
        }
        /**
         * 0.4.622: Rowan in one of their gestures, dressed as the renderer dresses them, for a review frame drawn without a world. seat is
         * the seat's height in pixels (0 standing): the hips lowered onto it and the legs forward, as the renderer seats anyone. swing above 0
         * puts the legs and arms mid-stride.
         */
        public void longerFrame(int phase,int gesture,float age,float swing,int seat){
            head.getAllParts().forEach(ModelPart::resetPose);body.getAllParts().forEach(ModelPart::resetPose);leftLeg.getAllParts().forEach(ModelPart::resetPose);
            rightLeg.getAllParts().forEach(ModelPart::resetPose);leftArm.getAllParts().forEach(ModelPart::resetPose);rightArm.getAllParts().forEach(ModelPart::resetPose);
            dress(LiteraryActor.STRANGER,phase);ownLeftArm(true);
            if(swing>0){rightLeg.xRot=.62F*swing;leftLeg.xRot=-.62F*swing;rightArm.xRot=-.45F*swing;leftArm.xRot=.45F*swing;}
            if(seat>0){float lower=12-seat;for(var part:new ModelPart[]{head,body,leftArm,rightArm,leftLeg,rightLeg})part.y+=lower;leftLeg.xRot=rightLeg.xRot=-1.45F;leftLeg.yRot=.1F;rightLeg.yRot=-.1F;}
            longer(gesture,age,false);
            hat.copyFrom(head);
        }
        /**
         * 0.4.606: the lodging house's people in one of their gestures, dressed as the renderer dresses them, for a review frame drawn
         * without a world (no actor to read). swing above 0 puts the legs and the free arm mid-stride.
         */
        public void lodgingFrame(int phase,int gesture,float age,float swing){
            head.getAllParts().forEach(ModelPart::resetPose);body.getAllParts().forEach(ModelPart::resetPose);leftLeg.getAllParts().forEach(ModelPart::resetPose);
            rightLeg.getAllParts().forEach(ModelPart::resetPose);leftArm.getAllParts().forEach(ModelPart::resetPose);rightArm.getAllParts().forEach(ModelPart::resetPose);
            dress(LiteraryActor.STRANGER,phase);ownLeftArm(true);
            if(swing>0){rightLeg.xRot=.62F*swing;leftLeg.xRot=-.62F*swing;rightArm.xRot=-.45F*swing;leftArm.xRot=.45F*swing;}
            // 0.4.610: the dead post's body sits on the floor in play (ActorSeat 1), so it is drawn seated here as the renderer seats it.
            if(phase==io.github.knaitoe.theoldesthouse.labyrinth.LodgingPeople.FIRST+io.github.knaitoe.theoldesthouse.labyrinth.LodgingPeople.FAILED_POST
                &&(gesture==io.github.knaitoe.theoldesthouse.labyrinth.LodgingPeople.TIED||io.github.knaitoe.theoldesthouse.labyrinth.LodgingPeople.loose(gesture))||gesture==25||gesture==26){
                for(var part:new ModelPart[]{head,body,leftArm,rightArm,leftLeg,rightLeg})part.y+=11;leftLeg.xRot=rightLeg.xRot=-1.45F;leftLeg.yRot=.1F;rightLeg.yRot=-.1F;leftArm.xRot=rightArm.xRot=-.35F;}
            lodging(gesture,age,false);
        }
        /** December 8: A Good Night Out's people in one of their gestures, dressed and seated as the renderer does it, for a review
         *  frame drawn without a world (GoodNightCastProof). seat is the chair's height in pixels, 0 for none. */
        public void goodNightFrame(int phase,int gesture,float age,int seat){
            // A model is born young: drawn outside an entity renderer, it is made grown-up here, or the proofs draw a child's big head
            // on a half-sized body, sunk into the chair.
            young=false;crouching=false;riding=false;jointed=false;
for(var part:new ModelPart[]{head,body,leftLeg,rightLeg,leftArm,rightArm})part.getAllParts().forEach(ModelPart::resetPose);
            dress(LiteraryActor.STRANGER,phase);ownLeftArm(false);
            goodNightPose(phase,gesture,age,0,seat>0);
            if(seat>0)sit(seat,1);
            sat();hat.copyFrom(head);
        }
        /** Down from the hips: the head, torso and arms together, the feet where they are. */
        private void lower(float by){head.y+=by;body.y+=by;leftArm.y+=by;rightArm.y+=by;}
        @Override public void setupAnim(LiteraryActor a,float walk,float amount,float age,float yaw,float pitch){head.getAllParts().forEach(ModelPart::resetPose);body.getAllParts().forEach(ModelPart::resetPose);leftLeg.getAllParts().forEach(ModelPart::resetPose);rightLeg.getAllParts().forEach(ModelPart::resetPose);leftArm.getAllParts().forEach(ModelPart::resetPose);rightArm.getAllParts().forEach(ModelPart::resetPose);jointed=false;this.walk=walk;this.amount=amount;crouching=a.getPose()==net.minecraft.world.entity.Pose.CROUCHING||(a.role()==LiteraryActor.KILLER&&crouches(a.phase()));super.setupAnim(a,walk,amount,age,yaw,pitch);shelterGesture=HouseReadShelter.role(a.role())?a.gesture():HouseReadShelter.LEAN;pose(a.role(),a.phase(),age);
            if(a.role()==LiteraryActor.FATHER){switch(a.gesture()){
                case 1->{rightArm.xRot=-1.45F;rightArm.yRot=-.45F;rightArm.zRot=.18F;head.yRot-=.25F;}
                case 2->{leftArm.xRot=rightArm.xRot=-1.2F;leftArm.yRot=.3F;rightArm.yRot=-.3F;body.xRot+=.12F;head.xRot+=.2F;}
                case 3->{rightArm.xRot=-.45F+(float)Math.sin(age*.12F)*.08F;rightArm.zRot=.18F;head.xRot+=.18F;}
                default->{}
            }hat.copyFrom(head);}
            if(a.reaching())reaching();
            if(a.role()==LiteraryActor.SILHOUETTE&&io.github.knaitoe.theoldesthouse.labyrinth.HouseReadPorch.cast(a.phase()))porch(a.phase(),a.gesture(),age);
            if(a.role()==LiteraryActor.SILHOUETTE&&io.github.knaitoe.theoldesthouse.labyrinth.HouseReadHall.woman(a.phase())){hallWoman(a.gesture(),age);PellFaces.hall(this,a,age);}
            if(a.role()==LiteraryActor.STRANGER&&io.github.knaitoe.theoldesthouse.labyrinth.Truant.phase(a.phase()))truant(a.gesture(),age);
            if(a.role()==LiteraryActor.STRANGER&&io.github.knaitoe.theoldesthouse.labyrinth.Pinehook.cast(a.phase())){pinehook(a.gesture(),age);PellFaces.pinehook(this,a,age);}
            if(a.role()==LiteraryActor.STRANGER&&io.github.knaitoe.theoldesthouse.labyrinth.Drawing.cast(a.phase()))drawing(a.gesture(),age);
            if(a.role()==LiteraryActor.STRANGER&&io.github.knaitoe.theoldesthouse.labyrinth.Corner.cast(a.phase()))corner(a.gesture(),age);
            if(a.role()==LiteraryActor.STRANGER&&io.github.knaitoe.theoldesthouse.labyrinth.LastSeen.cast(a.phase()))lastSeen(a.gesture(),age);
            if(a.role()==LiteraryActor.STRANGER&&io.github.knaitoe.theoldesthouse.labyrinth.NightCollection.collector(a.phase()))collector(a.gesture(),age);
            if(a.role()==LiteraryActor.STRANGER&&io.github.knaitoe.theoldesthouse.labyrinth.GoodNightPeople.cast(a.phase()))goodNight(a,a.gesture(),age);
            if(a.role()==LiteraryActor.STRANGER&&io.github.knaitoe.theoldesthouse.labyrinth.OffSeason.cast(a.phase()))offSeason(a.gesture(),age);
            if(a.role()==LiteraryActor.STRANGER&&io.github.knaitoe.theoldesthouse.labyrinth.Fallow.cast(a.phase()))fallow(a.gesture(),age);
            if(io.github.knaitoe.theoldesthouse.labyrinth.TheListPeople.pageUp(a))pageUp(age);
            if(a.role()==LiteraryActor.STRANGER&&io.github.knaitoe.theoldesthouse.labyrinth.TheListPeople.cast(a.phase()))hunted(a.gesture(),age,amount);
            if(a.role()==LiteraryActor.STRANGER&&io.github.knaitoe.theoldesthouse.labyrinth.BikeNightGus.cast(a.phase()))gus(a,a.gesture(),age);
            if(a.role()==LiteraryActor.STRANGER&&io.github.knaitoe.theoldesthouse.labyrinth.BikeNightBullies.cast(a.phase()))bully(a,a.gesture(),age);
            if(a.role()==LiteraryActor.STRANGER&&io.github.knaitoe.theoldesthouse.labyrinth.CalderPeople.cast(a.phase()))people(a,a.gesture(),age);
            if(a.role()==LiteraryActor.STRANGER&&io.github.knaitoe.theoldesthouse.labyrinth.PellPeople.cast(a.phase()))pell(a.gesture(),age);
            if(a.role()==LiteraryActor.STRANGER&&BikeNightSpecters.cast(a.phase())&&a.gesture()==BikeNightSpecters.FLY)astride(age);
            if(a.role()==LiteraryActor.STRANGER&&BikeNightSpecters.cast(a.phase())&&a.gesture()==BikeNightSpecters.DRIFT)adrift(age+a.getId()*7);
            if(a.role()==LiteraryActor.STRANGER&&a.phase()==BikeNightSpecters.WOLF&&a.gesture()>=BikeNightSpecters.RUN)onFour(a.gesture(),age);
            if(a.role()==LiteraryActor.STRANGER&&(a.phase()==BikeNightSpecters.GHOUL||a.phase()==BikeNightSpecters.GOBLIN)&&a.gesture()==BikeNightSpecters.UP)popped(a.phase(),age+a.getId()*5);
            // One model draws the whole cast: what the rider's seat moves sideways is put back for everybody else.
            head.visible=!(a.role()==LiteraryActor.STRANGER&&a.phase()==BikeNightSpecters.RIDER);
            rightLeg.x=rightLeg.getInitialPose().x;leftLeg.x=leftLeg.getInitialPose().x;
            if(!head.visible){hat.visible=false;mounted(age);}
            if(a.role()==LiteraryActor.STRANGER&&io.github.knaitoe.theoldesthouse.labyrinth.Kept.cast(a.phase()))kept(a.gesture(),age,a.getId());
            if(a.role()==LiteraryActor.STRANGER&&io.github.knaitoe.theoldesthouse.labyrinth.NotYet.cast(a.phase()))mended(a.gesture(),age,a.getId());
            if(a.role()==LiteraryActor.STRANGER&&io.github.knaitoe.theoldesthouse.labyrinth.Waxworks.cast(a.phase()))wax(a);
            // 0.4.221: the arcade's regulars, hands on the stick and the buttons, working them.
            // 0.4.224: the pizza counter's teenager, slumped on the counter, chin on a fist, the other hand flat on a magazine, head tipped.
            if(a.role()==LiteraryActor.STRANGER&&io.github.knaitoe.theoldesthouse.labyrinth.Polybius.teen(a.phase())){rightArm.xRot=-2.1F;rightArm.yRot=.35F;rightArm.zRot=.15F;leftArm.xRot=-1.15F;leftArm.yRot=-.1F;head.xRot=.32F+net.minecraft.util.Mth.sin(age*.05F)*.03F;head.zRot=-.22F;body.xRot=.22F;rightLeg.xRot=-.1F;}
            if(a.role()==LiteraryActor.STRANGER&&io.github.knaitoe.theoldesthouse.labyrinth.Polybius.regular(a.phase())){rightArm.xRot=-1.05F+net.minecraft.util.Mth.sin(age*.9F)*.08F;leftArm.xRot=-1.05F+net.minecraft.util.Mth.cos(age*1.3F)*.06F;rightArm.yRot=-.18F;leftArm.yRot=.18F;head.xRot=.08F;}
            if(a.role()==LiteraryActor.LAKE_TESS)lakeHairMotion.pose(a,age);
            // 0.4.819: He Did It. Bea counting, bathing; the friend's proportions and the parts of him that show.
            head.xScale=head.yScale=head.zScale=hat.xScale=hat.yScale=hat.zScale=rightArm.yScale=leftArm.yScale=rightLeg.yScale=leftLeg.yScale=1;
            if(a.role()==LiteraryActor.STRANGER&&io.github.knaitoe.theoldesthouse.labyrinth.HeDidIt.cast(a.phase()))heDidIt(a.phase(),a.gesture(),age);
            // An actor placed in a chair sits in it: hips on the seat, legs forward. 0.4.527: the model is drawn at the actor's scale,
            // so a child's hips are lowered by the seat's height over that scale; a full-sized drop sank them into the seat.
            var chair=seat(a);if(chair!=null){sit(chair.seatHeight(),a.getScale());if(chair.facing()!=null){float front=chair.facing().toYRot();head.yRot=net.minecraft.util.Mth.wrapDegrees(front+net.minecraft.util.Mth.clamp(net.minecraft.util.Mth.wrapDegrees(a.yBodyRot+yaw-front),-LiteraryActor.HEAD_TURN,LiteraryActor.HEAD_TURN)-a.yBodyRot)*net.minecraft.util.Mth.DEG_TO_RAD;}hat.copyFrom(head);}
            // 0.4.771: Lowry Transfer's people, sat in coats on the bolted chairs, dozing, at a pad, or with their hands in their laps.
            if(io.github.knaitoe.theoldesthouse.labyrinth.LowryPeople.is(a)){
                lowry(a.gesture(),age,chair!=null,a.getId());
                EnsembleFaces.lowryHead(this,a.gesture(),a.rhythm(),a.speaking(),age-a.tickCount,a.getId());
            }
            // 0.4.681: sat on the cellar's floor in Fallow's buried days; after the seat has lowered them and put the legs out.
            if(a.role()==LiteraryActor.STRANGER&&io.github.knaitoe.theoldesthouse.labyrinth.Fallow.cast(a.phase()))fallowSat(a.gesture(),age,a.getId());
            if(a.role()==LiteraryActor.STRANGER&&io.github.knaitoe.theoldesthouse.labyrinth.LodgingPeople.cast(a.phase()))lodging(a.gesture(),age,a.speaking()>0);
            if(a.role()==LiteraryActor.STRANGER&&io.github.knaitoe.theoldesthouse.labyrinth.LongerRowan.cast(a.phase()))longer(a.gesture(),age,a.speaking()>0);
            if(a.role()==LiteraryActor.STRANGER&&io.github.knaitoe.theoldesthouse.labyrinth.KingBrothers.cast(a.phase()))brothers(a.gesture(),age,a.phase()==io.github.knaitoe.theoldesthouse.labyrinth.KingBrothers.DUM,a.speaking()>0);
            if(a.role()==LiteraryActor.STRANGER&&a.phase()==io.github.knaitoe.theoldesthouse.labyrinth.KingQueen.PHASE)queen(a.gesture(),age,a.speaking()>0);
            if(a.role()==LiteraryActor.STRANGER&&a.phase()==io.github.knaitoe.theoldesthouse.labyrinth.KingGuard.PHASE)guard(a.gesture(),age);
            if(a.role()==LiteraryActor.STRANGER&&a.phase()==io.github.knaitoe.theoldesthouse.labyrinth.KingCaterpillar.PHASE)caterpillar(a.gesture(),age);
            if(a.role()==LiteraryActor.STRANGER&&a.phase()>=io.github.knaitoe.theoldesthouse.labyrinth.KingCourt.KING&&a.phase()<=io.github.knaitoe.theoldesthouse.labyrinth.KingCourt.CAT)court(a.phase(),a.gesture(),age,a.speaking()>0);
            if(a.role()==LiteraryActor.STRANGER&&a.phase()==io.github.knaitoe.theoldesthouse.labyrinth.KingForest.KNIGHT)knight(a.gesture(),age);
            if(a.role()==LiteraryActor.STRANGER&&io.github.knaitoe.theoldesthouse.labyrinth.KingFeast.guest(a.phase()))feast(a.phase(),age,a.speaking()>0,a.fade()<50,a.getId());
            if(a.role()==LiteraryActor.STRANGER&&io.github.knaitoe.theoldesthouse.labyrinth.PellPeople.cast(a.phase())){pellSitting(a.gesture(),age,(a.level().getGameTime()%72000L)+(age-a.tickCount));PellFaces.apply(this,a,age);
                // 0.4.602 (owner: "maybe remove her hat at bedtime?"): Tilly's sunhat is on the hat layer, and comes off for bed: while her
                // hair is brushed and while she sleeps.
                if(a.phase()==io.github.knaitoe.theoldesthouse.labyrinth.PellPeople.FIRST+io.github.knaitoe.theoldesthouse.labyrinth.PellPeople.TILLY&&(a.gesture()==io.github.knaitoe.theoldesthouse.labyrinth.PellPeople.ASLEEP||a.gesture()==io.github.knaitoe.theoldesthouse.labyrinth.PellPeople.BRUSHED))hat.visible=false;}
            if(a.role()==LiteraryActor.STRANGER&&io.github.knaitoe.theoldesthouse.labyrinth.LastOrders.cast(a.phase()))orders(a.gesture(),age,a.getId());
            if(a.role()==LiteraryActor.BROTHER||a.role()==LiteraryActor.FAMILY_CHILD||a.role()==LiteraryActor.SILHOUETTE&&a.phase()==4){
                var motion=HumanoidMotion.sample(a,age-a.tickCount);
                if(chair==null&&!(a.role()==LiteraryActor.BROTHER&&a.phase()>0))HumanoidMotion.gait(this,motion);
                if(!(a.role()==LiteraryActor.BROTHER&&a.phase()>0))body.yRot+=.02F*net.minecraft.util.Mth.sin(age*.037F+a.getId()*1.7F);HumanoidMotion.connect(this);
            }
            if(a.role()==LiteraryActor.STRANGER&&a.phase()==io.github.knaitoe.theoldesthouse.labyrinth.HeDidIt.BEA&&a.gesture()==io.github.knaitoe.theoldesthouse.labyrinth.HeDidIt.STAND){
                var motion=HumanoidMotion.sample(a,age-a.tickCount);
                HumanoidMotion.gait(this,motion);HumanoidMotion.connect(this);
            }
            if(a.crawling())crawl(walk,amount);
            // The custom name and role travel with the spawn packet. The server's scene string does not.
            if(RecentActorMotion.ceilingChild(a))
                DinnerboneIdle.pose(this,a.level().getGameTime(),age-a.tickCount,a.getUUID().hashCode());
            sat();
            RecentActorMotion.blend(a,age,this,coat,gown,mask,bandage,hood,lakeHair);
        }
        /**
         * 0.4.783, the old woman in the knock hall (HouseReadHall): a little stooped; her hands together at her front while she hopes,
         * one coming up a little as she speaks; arms down and the head a little forward when she scowls, and as she says (0.4.786) he is
         * not Danny; and leaning out of her door
         * at the hips, the head tipped back to look, a hand on each side of the frame.
         */
        private void hallWoman(int gesture,float age){
            float breath=net.minecraft.util.Mth.sin(age*.08F)*.03F;
            switch(gesture){
                case io.github.knaitoe.theoldesthouse.labyrinth.HouseReadHall.LEAN->{
                    body.xRot=.45F;body.y=3.2F;head.y=4.2F;head.xRot-=.3F;leftArm.y=rightArm.y=5.2F;leftLeg.z=rightLeg.z=4F;leftLeg.y=rightLeg.y=12.2F;
                    rightArm.xRot=leftArm.xRot=-1.35F;rightArm.yRot=.55F;leftArm.yRot=-.55F;rightArm.zRot=leftArm.zRot=0;}
                case io.github.knaitoe.theoldesthouse.labyrinth.HouseReadHall.SCOWL,io.github.knaitoe.theoldesthouse.labyrinth.HouseReadHall.SCOWL_SPEAKING->{
                    body.xRot=.08F;head.xRot+=.15F;rightArm.xRot=leftArm.xRot=0;rightArm.zRot=.04F;leftArm.zRot=-.04F;}
                case io.github.knaitoe.theoldesthouse.labyrinth.HouseReadHall.SPEAKING->{
                    body.xRot=.08F;rightArm.xRot=-.6F+net.minecraft.util.Mth.sin(age*.2F)*.08F;rightArm.yRot=-.25F;leftArm.xRot=-.4F+breath;leftArm.yRot=.35F;}
                default->{body.xRot=.08F;rightArm.xRot=leftArm.xRot=-.42F+breath;rightArm.yRot=-.38F;leftArm.yRot=.38F;}
            }
            hat.copyFrom(head);
        }
        /**
         * 0.4.764, the porch's shapes (HouseReadPorch): working at the counter, a knife going, a hand flat to the glass, a plate carried
         * in both hands, stock still, sat on the step with the hands on the knees, an arm raised, and at the door with one hand low and
         * the other back out of the light. 0.4.786 (owner: "supposed to be a silhouette, carrying something that might be a weapon or
         * something more mundane"): the parent has a long thin thing in their right hand, hanging from the fist, or pointing on from it
         * at the counter, or across the knee sat down; not while the hand is on the glass, raised, or under a plate.
         */
        private void porch(int phase,int gesture,float age){
            float sway=net.minecraft.util.Mth.sin(age*.05F)*.05F;
            porchHeld.visible=phase==io.github.knaitoe.theoldesthouse.labyrinth.HouseReadPorch.COOK&&gesture!=io.github.knaitoe.theoldesthouse.labyrinth.HouseReadPorch.GLASS
                &&gesture!=io.github.knaitoe.theoldesthouse.labyrinth.HouseReadPorch.RAISED&&gesture!=io.github.knaitoe.theoldesthouse.labyrinth.HouseReadPorch.CARRY;
            porchHeld.xRot=gesture==io.github.knaitoe.theoldesthouse.labyrinth.HouseReadPorch.CHOP?-1.3F:gesture==io.github.knaitoe.theoldesthouse.labyrinth.HouseReadPorch.SIT?-1F:0;
            switch(gesture){
                case io.github.knaitoe.theoldesthouse.labyrinth.HouseReadPorch.CHOP->{leftArm.xRot=-.75F;leftArm.yRot=.2F;rightArm.xRot=-.55F-.5F*Math.max(0,net.minecraft.util.Mth.sin(age*.45F));rightArm.yRot=-.15F;body.yRot=sway*.4F;}
                case io.github.knaitoe.theoldesthouse.labyrinth.HouseReadPorch.GLASS->{rightArm.xRot=-1.75F;rightArm.yRot=-.12F;rightArm.zRot=0;leftArm.xRot=0;}
                case io.github.knaitoe.theoldesthouse.labyrinth.HouseReadPorch.CARRY->{rightArm.xRot=leftArm.xRot=-1.05F;rightArm.yRot=-.12F;leftArm.yRot=.12F;}
                case io.github.knaitoe.theoldesthouse.labyrinth.HouseReadPorch.STILL->{rightArm.xRot=leftArm.xRot=0;rightArm.zRot=.04F;leftArm.zRot=-.04F;}
                case io.github.knaitoe.theoldesthouse.labyrinth.HouseReadPorch.SIT->{rightArm.xRot=leftArm.xRot=-.6F;rightArm.zRot=.05F;leftArm.zRot=-.05F;}
                case io.github.knaitoe.theoldesthouse.labyrinth.HouseReadPorch.RAISED->{rightArm.xRot=-2.75F;rightArm.zRot=.12F;leftArm.xRot=0;}
                case io.github.knaitoe.theoldesthouse.labyrinth.HouseReadPorch.DOORWAY->{rightArm.xRot=-.15F;rightArm.zRot=.08F;leftArm.xRot=.55F;leftArm.zRot=.05F;}
                default->{rightArm.xRot=-.5F;leftArm.xRot=-.45F;body.yRot=sway;}
            }
        }
        /**
         * 0.4.410, the Kept: sat on the floor with the knees drawn up and the arms round them; walking hunched, head down, arms hanging; a
         * hand flat on a cell's door, the head bowed to it; both hands to the face; both hands out toward the crate. Thin and slow in all of it.
         */
        /**
         * 0.4.663, Not Yet: one of the three in the long room, on their back and past moving. Everything is still and straight, the
         * arms close along the sides, the head on the pillow; the eyes stay open. Only the breath moves, slow, in the chest, each of
         * them at their own time.
         */
        /**
         * 0.4.749, the waxworks: a figure on its mark, set the way the modeller set it. Nothing moves, not the breath, not the eyes:
         * no blink, no sway. The head keeps the turn the server gives it (part 2's look), and the rest holds its pose.
         */
        public void wax(LiteraryActor a){wax(a.gesture());head.yRot+=WaxClient.turn(a)*net.minecraft.util.Mth.DEG_TO_RAD;hat.copyFrom(head);var copy=WaxClient.mirror(a);if(copy!=null)copied(copy);eyelids.visible=WaxClient.blinking(a);}
        /** 0.4.750: the statesman copying the reader in front of him (WaxClient.mirror). */
        void copied(float[] c){
            head.yRot=c[0]*net.minecraft.util.Mth.DEG_TO_RAD;head.xRot=c[1]*net.minecraft.util.Mth.DEG_TO_RAD;
            if(c[2]>0){body.xRot=.5F;rightArm.xRot+=.4F;leftArm.xRot+=.4F;rightLeg.z=leftLeg.z=4F;rightLeg.y=leftLeg.y=12.2F;head.y=4.2F;body.y=3.2F;leftArm.y=rightArm.y=5.2F;}
            hat.copyFrom(head);
        }
        public void wax(int pose){
            float hx=head.xRot,hy=head.yRot;
            for(var part:new ModelPart[]{head,body,leftArm,rightArm,leftLeg,rightLeg}){part.xRot=0;part.yRot=0;part.zRot=0;}
            head.xRot=hx;head.yRot=hy;
            switch(pose){
                case io.github.knaitoe.theoldesthouse.labyrinth.WaxSite.LAPEL->{rightArm.xRot=-1.05F;rightArm.yRot=-.55F;rightArm.zRot=.2F;leftArm.zRot=-.06F;}
                case io.github.knaitoe.theoldesthouse.labyrinth.WaxSite.POINT->{rightArm.xRot=-1.6F;rightArm.yRot=-.1F;leftArm.zRot=-.08F;}
                case io.github.knaitoe.theoldesthouse.labyrinth.WaxSite.DISH->{rightArm.xRot=-1.15F;leftArm.xRot=-1.15F;rightArm.yRot=.25F;leftArm.yRot=-.25F;head.xRot+=.25F;}
                case io.github.knaitoe.theoldesthouse.labyrinth.WaxSite.SEATED->{rightArm.xRot=-.9F;leftArm.xRot=-.9F;rightArm.yRot=.2F;leftArm.yRot=-.2F;rightLeg.xRot=-1.57F;leftLeg.xRot=-1.57F;}
                case io.github.knaitoe.theoldesthouse.labyrinth.WaxSite.WORKING->{rightArm.xRot=-.95F;leftArm.xRot=-.75F;rightArm.yRot=.15F;leftArm.yRot=-.3F;head.xRot+=.45F;body.xRot=.18F;}
                case io.github.knaitoe.theoldesthouse.labyrinth.WaxSite.CANDLE->{rightArm.xRot=-1.35F;rightArm.yRot=-.15F;leftArm.xRot=-.5F;leftArm.zRot=-.1F;head.xRot-=.1F;}
                case io.github.knaitoe.theoldesthouse.labyrinth.WaxSite.SPADE->{rightArm.xRot=-.6F;leftArm.xRot=-.45F;rightArm.yRot=.35F;leftArm.yRot=.25F;body.xRot=.22F;head.xRot+=.2F;}
                case io.github.knaitoe.theoldesthouse.labyrinth.WaxSite.RISING->{rightArm.xRot=-.35F;leftArm.xRot=-.35F;rightArm.zRot=.45F;leftArm.zRot=-.45F;rightLeg.xRot=-1.57F;leftLeg.xRot=-1.57F;}
                case io.github.knaitoe.theoldesthouse.labyrinth.WaxSite.CLASPED->{rightArm.xRot=-.55F;leftArm.xRot=-.55F;rightArm.yRot=.5F;leftArm.yRot=-.5F;}
                case io.github.knaitoe.theoldesthouse.labyrinth.WaxSite.UNFINISHED->{rightArm.visible=false;leftArm.zRot=-.05F;}
                case io.github.knaitoe.theoldesthouse.labyrinth.WaxSite.COVERED->{rightArm.zRot=.04F;leftArm.zRot=-.04F;}
                case io.github.knaitoe.theoldesthouse.labyrinth.WaxSite.TICKETS->{rightArm.xRot=-.8F;leftArm.xRot=-.7F;rightArm.yRot=.1F;}
                case io.github.knaitoe.theoldesthouse.labyrinth.WaxSite.DOORMAN->{rightArm.xRot=-.2F;leftArm.xRot=-.2F;rightArm.zRot=.05F;leftArm.zRot=-.05F;head.xRot-=.05F;}
                default->{rightArm.zRot=.05F;leftArm.zRot=-.05F;}
            }
            eyelids.visible=false;hat.copyFrom(head);
        }
        public void mended(int gesture,float age,int id){
            for(var part:new ModelPart[]{head,body,leftArm,rightArm,leftLeg,rightLeg}){part.xRot=0;part.yRot=0;part.zRot=0;}
            rightArm.zRot=.03F;leftArm.zRot=-.03F;leftLeg.zRot=-.02F;rightLeg.zRot=.02F;
            body.zScale=1+.035F*(.5F+.5F*net.minecraft.util.Mth.sin(age*.055F+id*1.7F));
            eyelids.visible=false;hat.copyFrom(head);
        }
        void kept(int gesture,float age,int id){
            float sway=net.minecraft.util.Mth.sin(age*.06F+id)*.03F;
            switch(gesture){
                case io.github.knaitoe.theoldesthouse.labyrinth.Kept.SIT->{for(var part:new ModelPart[]{head,body,leftArm,rightArm,leftLeg,rightLeg})part.y+=10;leftLeg.xRot=rightLeg.xRot=-2.3F;leftLeg.yRot=.25F;rightLeg.yRot=-.25F;leftArm.xRot=rightArm.xRot=-1.6F;leftArm.yRot=.45F;rightArm.yRot=-.45F;body.xRot=.35F;head.xRot=.45F+sway;}
                case io.github.knaitoe.theoldesthouse.labyrinth.Kept.HUNCH->{body.xRot+=.3F;head.xRot+=.45F;head.y+=1.2F;leftArm.xRot+=.15F;rightArm.xRot+=.15F;leftArm.zRot=.06F;rightArm.zRot=-.06F;}
                case io.github.knaitoe.theoldesthouse.labyrinth.Kept.HAND->{rightArm.xRot=-1.6F;rightArm.yRot=-.1F;rightArm.zRot=0;leftArm.xRot=.05F;head.xRot=.4F+sway;body.xRot=.12F;}
                case io.github.knaitoe.theoldesthouse.labyrinth.Kept.WEEP->{rightArm.xRot=leftArm.xRot=-2.0F;rightArm.yRot=-.55F;leftArm.yRot=.55F;head.xRot=.55F+net.minecraft.util.Mth.sin(age*.5F)*.04F;body.xRot=.3F;}
                case io.github.knaitoe.theoldesthouse.labyrinth.Kept.REACH->{rightArm.xRot=leftArm.xRot=-1.15F+sway;rightArm.yRot=-.15F;leftArm.yRot=.15F;body.xRot=.18F;head.xRot=.3F;}
                default->{body.xRot+=.15F;head.xRot+=.25F;}
            }
            hat.copyFrom(head);
        }
        /**
         * 0.4.416, Last orders: a dart drawn back by the ear; staring across the table, arms on it, the head not moving at all; bent low
         * over the cloth along a cue, drawing it back and forward; a hand at the mouth to whistle; the next booth's two leaning in over
         * their table; both hands laid flat on the table.
         */
        void orders(int gesture,float age,int id){
            float sway=net.minecraft.util.Mth.sin(age*.07F+id)*.03F;
            switch(gesture){
                case io.github.knaitoe.theoldesthouse.labyrinth.LastOrders.THROW->{rightArm.xRot=-2.5F+sway;rightArm.yRot=-.15F;rightArm.zRot=0;leftArm.xRot=-.5F;leftArm.yRot=.2F;body.yRot=-.12F;head.xRot=-.05F;}
                case io.github.knaitoe.theoldesthouse.labyrinth.LastOrders.STARE->{leftArm.xRot=rightArm.xRot=-1.15F;leftArm.yRot=.18F;rightArm.yRot=-.18F;head.xRot=.08F;head.yRot=0;head.zRot=0;}
                case io.github.knaitoe.theoldesthouse.labyrinth.LastOrders.CUE->{body.xRot=.5F;body.y=3.2F;head.y=4.2F;leftArm.y=rightArm.y=5.2F;leftLeg.z=rightLeg.z=4F;leftLeg.y=rightLeg.y=12.2F;head.xRot=-.3F;leftArm.xRot=-1.45F;leftArm.yRot=.35F;rightArm.xRot=-.65F+net.minecraft.util.Mth.sin(age*.25F)*.18F;rightArm.yRot=-.1F;}
                case io.github.knaitoe.theoldesthouse.labyrinth.LastOrders.WHISTLE->{rightArm.xRot=-2.1F;rightArm.yRot=-.5F;rightArm.zRot=0;head.xRot=-.18F;}
                case io.github.knaitoe.theoldesthouse.labyrinth.LastOrders.LEAN->{body.xRot+=.18F;head.xRot=.32F+sway;head.y+=.8F;leftArm.xRot=rightArm.xRot=-1.0F;leftArm.yRot=.12F;rightArm.yRot=-.12F;}
                case io.github.knaitoe.theoldesthouse.labyrinth.LastOrders.HANDS->{leftArm.xRot=rightArm.xRot=-1.4F;leftArm.yRot=.15F;rightArm.yRot=-.15F;head.xRot=.12F;}
                default->{}
            }
            hat.copyFrom(head);
        }
        /** 0.4.479, Bike night's three: on a bike, hands on the bars and legs going round with its cranks; pointing; coughing into both hands; kicking sand; arms folded; reaching. */
        void bully(LiteraryActor a,int gesture,float age){
            switch(gesture){
                case io.github.knaitoe.theoldesthouse.labyrinth.BikeNightBullies.RIDE->onBike(a,age);
                case io.github.knaitoe.theoldesthouse.labyrinth.BikeNightBullies.POINT->{rightArm.xRot=-1.5F;rightArm.yRot=-.1F;rightArm.zRot=0;}
                case io.github.knaitoe.theoldesthouse.labyrinth.BikeNightBullies.COUGH->{rightArm.xRot=leftArm.xRot=-2.25F;rightArm.yRot=-.55F;leftArm.yRot=.55F;rightArm.zRot=leftArm.zRot=0;head.xRot=.45F+net.minecraft.util.Mth.sin(age*1.4F)*.12F;body.xRot=.2F;}
                case io.github.knaitoe.theoldesthouse.labyrinth.BikeNightBullies.KICK->{rightLeg.xRot=-1.1F+net.minecraft.util.Mth.sin(age*.9F)*.3F;leftArm.xRot=-.4F;rightArm.xRot=.4F;}
                case io.github.knaitoe.theoldesthouse.labyrinth.BikeNightBullies.ARMS->{rightArm.xRot=leftArm.xRot=-.95F;rightArm.yRot=-.75F;leftArm.yRot=.75F;rightArm.zRot=leftArm.zRot=0;}
                case io.github.knaitoe.theoldesthouse.labyrinth.BikeNightBullies.REACH->{rightArm.xRot=-1.35F;rightArm.yRot=-.05F;rightArm.zRot=0;body.xRot=.1F;}
                default->{}
            }
            hat.copyFrom(head);
        }
        /**
         * 0.4.485, Bike night's people on the pavements: both arms up for a rider going by, or the one that has no pillowcase in it;
         * hands cupped to shout at one of the three; and the two on the hood, sitting back on their hands with their legs out along it.
         */
        /**
         * 0.4.524, the Pell house's people (PellPeople): Tilly's cane held out ahead of her in her right hand, its tip on the ground
         * in front of her feet; Gail's folder held flat to her chest, her right forearm across it and her left hand over it.
         */
        public void pell(int gesture,float age){
            // 0.4.568 (the owner: "Do you not see the dark line on her face?"): the Pell people's faces have their eyes half a row higher
            // than the shut lids sat, so the lids covered the lower half of each eye and the row under it. (The line itself was the lids'
            // back face, which took the side of the head's hair; the lids have only their front now, in layer().)
            eyelids.y=-.5F;
            switch(gesture){
                case io.github.knaitoe.theoldesthouse.labyrinth.PellPeople.CANE->{rightArm.xRot=-.32F+net.minecraft.util.Mth.sin(age*.09F)*.03F;rightArm.yRot=-.08F;rightArm.zRot=.04F;}
                case io.github.knaitoe.theoldesthouse.labyrinth.PellPeople.FOLDER->{rightArm.xRot=-.78F;rightArm.yRot=-.5F;rightArm.zRot=0;leftArm.xRot=-.7F;leftArm.yRot=.56F;leftArm.zRot=0;}
                // 0.4.544: Gail holding a page out from her folder for a reader to see, her right arm out and the page in its hand, the
                // folder against her chest in her left (PellPages).
                case io.github.knaitoe.theoldesthouse.labyrinth.PellPeople.SHOW->{rightArm.xRot=-1.2F+net.minecraft.util.Mth.sin(age*.07F)*.02F;rightArm.yRot=-.12F;rightArm.zRot=0;leftArm.xRot=-.8F;leftArm.yRot=.5F;leftArm.zRot=0;}
                // 0.4.527: asleep, lying along the bed (CastRenderer.setupRotations lays the body down).
                case io.github.knaitoe.theoldesthouse.labyrinth.PellPeople.ASLEEP->asleep(age);
                // 0.4.540: Nessa in the freezer: as asleep, but nothing moves; not the breath, not the head.
                case io.github.knaitoe.theoldesthouse.labyrinth.PellPeople.STILL->still();
                // 0.4.530: June at the line at night, kneeling up on the grass and bent forward from the hips over the paint, her left
                // hand flat on the grass, her right drawing the brush along the line and back, her head down to her work.
                case io.github.knaitoe.theoldesthouse.labyrinth.PellPeople.PAINT->{
                    float stroke=net.minecraft.util.Mth.sin(age*.32F);
                    // The hips stand a thigh above the ground over the knees; the shins lie on the grass behind them, inside the
                    // ground where a knee rests (a leg is one piece, so it cannot fold). The body bends from the hips, not the neck:
                    // its pivot is set back along the lean so its lower end stays on them, and the head and shoulders go forward with it.
                    float lean=1F,c=net.minecraft.util.Mth.cos(lean),s=net.minecraft.util.Mth.sin(lean),hips=18;
                    leftLeg.y=rightLeg.y=hips;leftLeg.z=rightLeg.z=0;leftLeg.xRot=rightLeg.xRot=-.1F;leftLeg.yRot=-.05F;rightLeg.yRot=.05F;leftLeg.zRot=rightLeg.zRot=0;
                    body.xRot=lean;body.y=hips-12*c;body.z=-12*s;
                    head.y=body.y;head.z=body.z;head.xRot=lean+.25F;head.yRot=0;head.zRot=0;
                    leftArm.y=rightArm.y=body.y+2*c;leftArm.z=rightArm.z=body.z+2*s;
                    // The brush hand a little behind straight down, so the brush held in it points down onto the line; it sweeps
                    // along the line and back.
                    rightArm.xRot=.25F+stroke*.05F;rightArm.yRot=stroke*.3F;rightArm.zRot=.04F;
                    leftArm.xRot=-.15F;leftArm.yRot=0;leftArm.zRot=-.12F;
                }
                // 0.4.532: June on the telephone: her right arm bent, the elbow out at her side and the hand up at her cheek round
                // the receiver (CastModel.receiver), her left arm across her waist, and her head to the front, where the receiver is.
                // A straight arm cannot bring a hand to the ear, so the arm is drawn in two (bent_arm) in its place.
                case io.github.knaitoe.theoldesthouse.labyrinth.PellPeople.PHONE->{
                    rightArm.visible=false;bentArm.visible=true;bentArm.x=rightArm.x;bentArm.y=rightArm.y;bentArm.z=rightArm.z;
                    bentArm.xRot=-.3F;bentArm.yRot=0;bentArm.zRot=1.25F;forearm.xRot=-2.9F;forearm.yRot=0;forearm.zRot=-.85F;
                    leftArm.xRot=-.6F;leftArm.yRot=.55F;leftArm.zRot=0;head.yRot=0;head.xRot=.05F;head.zRot=0;
                }
                // 0.4.532: holding the receiver out at arm's length for somebody to take.
                case io.github.knaitoe.theoldesthouse.labyrinth.PellPeople.OFFER->{rightArm.xRot=-1.25F;rightArm.yRot=-.1F;rightArm.zRot=0;}
                // 0.4.533: June swimming her lengths at first light, face down (CastRenderer.setupRotations lays her along the water):
                // the swimmer's stroke, both arms reaching ahead and pulling back by turns, her head up to see the wall coming, and
                // her legs kicking from the hip.
                case io.github.knaitoe.theoldesthouse.labyrinth.PellPeople.SWIM->{
                    // 0.4.533: June's crawl, laid face down along the water (CastRenderer.setupRotations): each arm in turn reaches
                    // ahead, pulls down through the water to her hip and comes back over above the surface, swung wide; her head turned
                    // to one side to breathe while her right arm comes over; her legs kicking. A stroke every thirty ticks.
                    float turn=(float)(Math.PI*2),phase=(age*turn/30F)%turn,other=(phase+(float)Math.PI)%turn;
                    body.xRot=0;head.xRot=-.3F;head.zRot=0;
                    rightArm.xRot=phase-(float)Math.PI;leftArm.xRot=other-(float)Math.PI;rightArm.yRot=leftArm.yRot=0;
                    rightArm.zRot=.12F+Math.max(0,net.minecraft.util.Mth.sin(rightArm.xRot))*.4F;leftArm.zRot=-.12F-Math.max(0,net.minecraft.util.Mth.sin(leftArm.xRot))*.4F;
                    head.yRot=-.75F*Math.max(0,net.minecraft.util.Mth.sin(rightArm.xRot));
                    leftLeg.xRot=net.minecraft.util.Mth.sin(age*.55F)*.3F;rightLeg.xRot=-leftLeg.xRot;leftLeg.yRot=rightLeg.yRot=0;leftLeg.zRot=rightLeg.zRot=0;
                }
                // 0.4.534: Callum struggling with a reader for the knife: both arms out in front of him, pulling back against their
                // hold, jerking; his head down over it.
                case io.github.knaitoe.theoldesthouse.labyrinth.PellPeople.STRUGGLE->{
                    float jerk=net.minecraft.util.Mth.sin(age*.95F),twist=net.minecraft.util.Mth.sin(age*.61F);
                    rightArm.xRot=-1.15F+jerk*.28F;leftArm.xRot=-1.3F-jerk*.22F;
                    rightArm.yRot=-.32F+twist*.12F;leftArm.yRot=.36F-twist*.1F;rightArm.zRot=.06F;leftArm.zRot=-.06F;
                    head.xRot=.38F;head.yRot=twist*.15F;
                }
                // 0.4.534: and his fist coming at their face: the right arm thrown up and forward, the left drawn back.
                case io.github.knaitoe.theoldesthouse.labyrinth.PellPeople.LUNGE->{
                    rightArm.xRot=-2.05F;rightArm.yRot=.18F;rightArm.zRot=0;leftArm.xRot=.55F;leftArm.yRot=0;leftArm.zRot=-.1F;
                    head.xRot=-.15F;head.yRot=0;
                }
                // 0.4.530: Callum crouched, as a reader crouches, a beat late: the game's own crouch.
                case io.github.knaitoe.theoldesthouse.labyrinth.PellPeople.CROUCH->{
                    body.xRot=.5F;rightArm.xRot+=.4F;leftArm.xRot+=.4F;rightLeg.z=leftLeg.z=4;rightLeg.y=leftLeg.y=12.2F;
                    head.y=4.2F;body.y=3.2F;leftArm.y=rightArm.y=5.2F;
                }
                // 0.4.538: Callum on the last night, sat on the grass inside the line: his legs out in front of him along the ground
                // (the hips two pixels up, so the legs lie on it), his body upright on them. Eating, what he was given is held in his
                // left hand in his lap and his right goes to his mouth and back, his head bowed to it; after, both hands in his lap.
                // His head keeps its own pitch (he looks up when he says his name), only bowed further while he eats.
                // 0.4.541: at first light, sat the same way at the end of the path by the front door, his shoes on (PellDawn).
                case io.github.knaitoe.theoldesthouse.labyrinth.PellPeople.EATING,io.github.knaitoe.theoldesthouse.labyrinth.PellPeople.SITTING,io.github.knaitoe.theoldesthouse.labyrinth.PellPeople.STEP->{
                    float hips=22;
                    leftLeg.y=rightLeg.y=hips;leftLeg.z=rightLeg.z=0;leftLeg.xRot=rightLeg.xRot=-(float)Math.PI/2;leftLeg.yRot=-.12F;rightLeg.yRot=.12F;leftLeg.zRot=rightLeg.zRot=0;
                    body.xRot=0;body.y=hips-12;body.z=0;
                    head.y=body.y;head.z=0;
                    leftArm.y=rightArm.y=body.y+2;leftArm.z=rightArm.z=0;
                    if(gesture==io.github.knaitoe.theoldesthouse.labyrinth.PellPeople.EATING){
                        float bite=Math.max(0,net.minecraft.util.Mth.sin(age*.22F));
                        leftArm.xRot=-.85F;leftArm.yRot=.25F;leftArm.zRot=0;
                        rightArm.xRot=-.9F-bite*.95F;rightArm.yRot=-.35F-bite*.15F;rightArm.zRot=0;
                        head.xRot+=.3F-bite*.12F;
                    }else{
                        leftArm.xRot=-.5F;leftArm.yRot=.22F;leftArm.zRot=0;rightArm.xRot=-.5F;rightArm.yRot=-.22F;rightArm.zRot=0;
                    }
                }
                // 0.4.539, midnight in the pool: June behind Tilly in the water, both arms forward and down to the girl's shoulders and
                // her head bowed over her; pressing her under, the arms straighter and further down, her head down into it; and standing
                // in the water with her arms down, held a little out from her sides.
                case io.github.knaitoe.theoldesthouse.labyrinth.PellPeople.HOLD->{
                    rightArm.xRot=leftArm.xRot=-1.05F+net.minecraft.util.Mth.sin(age*.05F)*.03F;rightArm.yRot=.18F;leftArm.yRot=-.18F;rightArm.zRot=leftArm.zRot=0;
                    head.xRot+=.35F;
                }
                case io.github.knaitoe.theoldesthouse.labyrinth.PellPeople.PRESS->{rightArm.xRot=leftArm.xRot=-.62F;rightArm.yRot=.14F;leftArm.yRot=-.14F;rightArm.zRot=leftArm.zRot=0;head.xRot+=.55F;}
                case io.github.knaitoe.theoldesthouse.labyrinth.PellPeople.WADE->{
                    float sway=net.minecraft.util.Mth.sin(age*.06F)*.06F;
                    rightArm.xRot=-.1F+sway;leftArm.xRot=-.1F-sway;rightArm.yRot=leftArm.yRot=0;rightArm.zRot=.28F;leftArm.zRot=-.28F;
                }
                // 0.4.539: June leading Tilly by the hand, a step ahead of her, her left hand back and down to the girl's (her right
                // swings as she walks); and Tilly with her right hand up and out ahead of her in the hand she holds.
                case io.github.knaitoe.theoldesthouse.labyrinth.PellPeople.LEADS,io.github.knaitoe.theoldesthouse.labyrinth.PellPeople.LEADS_SWIM->{leftArm.xRot=.5F;leftArm.yRot=0;leftArm.zRot=-.12F;}
                // 0.4.567: June walking a reader out of the shed a step ahead of them, her right hand back and a little out to their arm;
                // her left, with the lantern, swings as she walks.
                case io.github.knaitoe.theoldesthouse.labyrinth.PellPeople.SHOWING->{rightArm.xRot=.62F;rightArm.yRot=0;rightArm.zRot=.14F;}
                case io.github.knaitoe.theoldesthouse.labyrinth.PellPeople.LED,io.github.knaitoe.theoldesthouse.labyrinth.PellPeople.JUNE_LED->{rightArm.xRot=-.85F+net.minecraft.util.Mth.sin(age*.09F)*.04F;rightArm.yRot=-.1F;rightArm.zRot=0;}
                // 0.4.541: Tilly at Nessa's window at first light, her right hand up by her face, waving at the street; her left at her side.
                case io.github.knaitoe.theoldesthouse.labyrinth.PellPeople.WAVE->{
                    rightArm.xRot=-2.55F;rightArm.yRot=0;rightArm.zRot=-.18F+net.minecraft.util.Mth.sin(age*.32F)*.32F;
                    leftArm.xRot=0;leftArm.yRot=0;leftArm.zRot=-.05F;
                }
                // 0.4.570, their own small things while the house waits (PellIdle). Where each looks is the server's (the head's pitch),
                // so a reader who comes close is looked at. June at the stove: her right hand going round the pot with the spoon, her
                // left on the bench beside it.
                case PellPeople.STIR->{
                    float s=age*.26F;
                    rightArm.xRot=-1.05F+net.minecraft.util.Mth.sin(s)*.07F;rightArm.yRot=-.12F+net.minecraft.util.Mth.cos(s)*.13F;rightArm.zRot=0;
                    leftArm.xRot=-.62F;leftArm.yRot=.22F;leftArm.zRot=0;
                }
                // Wiping the end of the table down: her right hand flat on it going side to side, her left steadying her on its edge.
                case PellPeople.WIPE->{
                    float s=net.minecraft.util.Mth.sin(age*.2F);
                    rightArm.xRot=-.98F;rightArm.yRot=s*.38F;rightArm.zRot=0;
                    leftArm.xRot=-.72F;leftArm.yRot=.32F;leftArm.zRot=0;head.yRot+=s*.06F;
                }
                // At the sink, or the kettle: both hands forward at the bench, busy with something.
                case PellPeople.WASH->{
                    float s=net.minecraft.util.Mth.sin(age*.3F)*.06F;
                    rightArm.xRot=-.92F+s;leftArm.xRot=-.92F-s;rightArm.yRot=-.16F;leftArm.yRot=.16F;rightArm.zRot=leftArm.zRot=0;
                }
                // Tilly feeling along something with her free hand flat on it, slowly, her cane down in the other; her head tipped to listen.
                case PellPeople.FEEL->{
                    leftArm.xRot=-1.15F+net.minecraft.util.Mth.sin(age*.07F)*.06F;leftArm.yRot=.12F+net.minecraft.util.Mth.sin(age*.045F)*.22F;leftArm.zRot=0;
                    // The cane as she holds it standing (CANE), its tip on the floor: with the arm let down it went through the boards.
                    rightArm.xRot=-.32F;rightArm.yRot=-.08F;rightArm.zRot=.04F;head.zRot+=.14F;
                }
                // Her fingers up on the height marks by the door, going over them, the cane down in her other hand.
                case PellPeople.MEASURE->{
                    leftArm.xRot=-2.45F+net.minecraft.util.Mth.sin(age*.06F)*.12F;leftArm.yRot=.08F;leftArm.zRot=0;
                    rightArm.xRot=-.32F;rightArm.yRot=-.08F;rightArm.zRot=.04F;
                }
                // Callum wringing the hem of his jumper in both hands, twisting it.
                case PellPeople.WRING->{
                    float t=net.minecraft.util.Mth.sin(age*.42F)*.14F;
                    rightArm.xRot=-.62F+t*.5F;leftArm.xRot=-.62F-t*.5F;rightArm.yRot=-.52F;leftArm.yRot=.52F;rightArm.zRot=t;leftArm.zRot=t;
                }
                // 0.4.601: Tilly on a reader's arm (PellArm): her left hand up and out at it, the cane down ahead of her in her right
                // as she holds it standing (CANE).
                case PellPeople.ARM->{
                    leftArm.xRot=-.95F+net.minecraft.util.Mth.sin(age*.09F)*.03F;leftArm.yRot=.34F;leftArm.zRot=0;
                    rightArm.xRot=-.32F;rightArm.yRot=-.08F;rightArm.zRot=.04F;
                }
                // 0.4.601, catch (PellCatch): Callum's hands out in front of him, a little apart, for a ball coming or one in them;
                // and his arms out straight after it, thrown.
                case PellPeople.CATCH->{rightArm.xRot=leftArm.xRot=-1.05F;rightArm.yRot=-.26F;leftArm.yRot=.26F;rightArm.zRot=leftArm.zRot=0;}
                case PellPeople.THROW->{rightArm.xRot=leftArm.xRot=-1.7F;rightArm.yRot=-.1F;leftArm.yRot=.1F;rightArm.zRot=leftArm.zRot=0;}
                default->{}
            }
            hat.copyFrom(head);
        }
        /**
         * 0.4.570 (the owner: "the NPCs should also have more idle behavior in Pell house, as they do on ghosts set"): the living layer
         * the Ghosts set's family has (GhostsCastModel.living), on the Pell house's people, over whatever pose they are in. Breath at
         * each one's own rate in the shoulders, the arms and the head; standing still, the weight going slowly from one leg to the other;
         * June, Gail and Tilly's heads drifting a little (Callum's does not: he watches); and June talking with a hand, Gail nodding over
         * her folder. Not asleep, not lying still, and not Nessa.
         */
        public void pellLiving(int who,int gesture,float age,int id,boolean speaking,boolean seated){
            pellLiving(who,gesture,age,id,speaking?1F:0F,seated);
        }
        void pellLiving(int who,int gesture,float age,int id,float speaking,boolean seated){
            if(who==PellPeople.NESSA||gesture==PellPeople.ASLEEP||gesture==PellPeople.STILL)return;
            float rate=who==PellPeople.JUNE?.07F:who==PellPeople.TILLY?.1F:who==PellPeople.CALLUM?.09F:.075F;
            float breath=net.minecraft.util.Mth.sin(age*rate+id*1.7F);
            leftArm.y-=breath*.18F;rightArm.y-=breath*.18F;head.y-=breath*.14F;
            boolean walking=amount>.12F,standing=!seated&&(gesture==0||gesture==PellPeople.CANE||gesture==PellPeople.FOLDER);
            if(standing&&!walking){
                float w=net.minecraft.util.Mth.sin(age*.025F+id*1.9F);
                body.zRot+=w*.03F;head.zRot-=w*.015F;(w>0?leftLeg:rightLeg).xRot-=Math.abs(w)*.05F;
            }
            if(who!=PellPeople.CALLUM&&!walking){head.yRot+=net.minecraft.util.Mth.sin(age*.013F+id*2.3F)*.05F;head.xRot+=net.minecraft.util.Mth.sin(age*.019F+id)*.025F;}
            if(speaking>0){
                head.xRot+=net.minecraft.util.Mth.sin(age*.42F)*.04F*speaking;
                if(who==PellPeople.JUNE&&gesture==0&&!walking){float g=speaking*(.5F+.5F*net.minecraft.util.Mth.sin(age*.14F+id));rightArm.xRot-=.3F*g;rightArm.yRot-=.12F*g;}
            }
            hat.copyFrom(head);
        }
        /**
         * 0.4.527, bedtime at the Pell house, sitting on the edge of Nessa's bed: June brushing Tilly's hair, her right hand up at the
         * girl's head drawing the brush down and lifting it again, her left in her lap, her head bent to it; Tilly, being brushed, her
         * head bowed a little and still.
         */
        public void pellSitting(int gesture,float age){pellSitting(gesture,age,age);}
        /**
         * 0.4.566 (owner, of bedtime: "any way to improve that?"; the brush had been a flat picture held up like a paddle above Tilly's
         * head, and her arm only rocked up and down). {@code shared} is the level's own time, so that June's stroke and Tilly's head keep
         * together though each has an age of their own. June sits to Tilly's left, turned to her: her right arm goes up and across, the
         * brush (a small solid one, tools/draw_pell_people.py) runs on past her fist and bends down onto the girl's crown, and each stroke
         * draws it down the back of her head to the nape, slowly, then lifts it off and brings it back over the top, quicker. Tilly's head
         * gives to each stroke, a little back and to the side, and comes forward again.
         */
        public void pellSitting(int gesture,float age,float shared){
            switch(gesture){
                case io.github.knaitoe.theoldesthouse.labyrinth.PellPeople.BRUSH->{
                    float p=brushPhase(shared),x,y,lift=0;
                    if(p<BRUSH_DOWN){float t=smooth(p/BRUSH_DOWN);x=net.minecraft.util.Mth.lerp(t,CROWN_X,NAPE_X);y=net.minecraft.util.Mth.lerp(t,CROWN_Y,NAPE_Y);}
                    else{float t=smooth((p-BRUSH_DOWN)/(1-BRUSH_DOWN));x=net.minecraft.util.Mth.lerp(t,NAPE_X,CROWN_X);y=net.minecraft.util.Mth.lerp(t,NAPE_Y,CROWN_Y);lift=net.minecraft.util.Mth.sin(t*net.minecraft.util.Mth.PI);}
                    rightArm.xRot=x-lift*.3F;rightArm.yRot=y-lift*.12F;rightArm.zRot=0;
                    leftArm.xRot=-.55F;leftArm.yRot=.1F;leftArm.zRot=0;head.xRot+=.32F;head.zRot+=.06F;}
                case io.github.knaitoe.theoldesthouse.labyrinth.PellPeople.BRUSHED->{
                    float p=brushPhase(shared),tug=p<BRUSH_DOWN?net.minecraft.util.Mth.sin(p/BRUSH_DOWN*net.minecraft.util.Mth.PI):0;
                    head.xRot+=.28F-tug*.14F;head.zRot+=tug*.05F;leftArm.xRot=rightArm.xRot=-.45F;}
                // 0.4.540: June on the stool by the freezer, her right hand out on its plastic, her left in her lap.
                case io.github.knaitoe.theoldesthouse.labyrinth.PellPeople.BY_HER->{rightArm.xRot=-1.05F;rightArm.yRot=-.12F;rightArm.zRot=0;leftArm.xRot=-.5F;leftArm.yRot=.18F;leftArm.zRot=0;head.xRot+=.35F;}
                default->{return;}
            }
            hat.copyFrom(head);
        }
        /** 0.4.566: the share of a stroke of June's brush (PellPeople.BRUSH_STROKE) spent drawing it down the hair; the rest lifts it back. */
        static final float BRUSH_DOWN=.65F;
        /** 0.4.566: June's right arm with the brush on Tilly's crown, and down at her nape (from where they sit on the edge of the bed). */
        static final float CROWN_X=-2F,CROWN_Y=.83F,NAPE_X=-1.56F,NAPE_Y=1.08F;
        static float brushPhase(float shared){return (shared%io.github.knaitoe.theoldesthouse.labyrinth.PellPeople.BRUSH_STROKE)/io.github.knaitoe.theoldesthouse.labyrinth.PellPeople.BRUSH_STROKE;}
        static float smooth(float t){t=net.minecraft.util.Mth.clamp(t,0,1);return t*t*(3-2*t);}
        void people(LiteraryActor a,int gesture,float age){
            boolean bag=io.github.knaitoe.theoldesthouse.labyrinth.CalderPeople.carries(a.phase());
            if(io.github.knaitoe.theoldesthouse.labyrinth.CalderPeople.hood(a.phase())){rightLeg.xRot=leftLeg.xRot=-1.5F;rightLeg.yRot=-.1F;leftLeg.yRot=.1F;rightLeg.zRot=leftLeg.zRot=0;rightArm.xRot=leftArm.xRot=.55F;rightArm.yRot=leftArm.yRot=0;rightArm.zRot=.12F;leftArm.zRot=-.12F;}
            switch(gesture){
                case io.github.knaitoe.theoldesthouse.labyrinth.CalderPeople.CHEER->{float up=-2.9F+net.minecraft.util.Mth.sin(age*.6F+a.getId())*.14F;leftArm.xRot=up;leftArm.yRot=0;leftArm.zRot=.3F;if(!bag){rightArm.xRot=up;rightArm.yRot=0;rightArm.zRot=-.3F;}}
                case io.github.knaitoe.theoldesthouse.labyrinth.CalderPeople.PUSH->{rightArm.xRot=leftArm.xRot=-1.2F;rightArm.yRot=-.1F;leftArm.yRot=.1F;rightArm.zRot=leftArm.zRot=0;body.xRot=.1F;}
                case io.github.knaitoe.theoldesthouse.labyrinth.CalderPeople.BOO->{leftArm.xRot=-2.05F;leftArm.yRot=.55F;leftArm.zRot=0;if(!bag){rightArm.xRot=-2.05F;rightArm.yRot=-.55F;rightArm.zRot=0;}}
                default->{}
            }
            hat.copyFrom(head);
        }
        /** Somebody on a bike: hands on the bars, leaning to them, and legs going round with its cranks. */
        /**
         * 0.4.499, the Hollow's witch on her broom: leaning along it, her hands on the stick ahead of her, her legs forward along it
         * and a little apart, her head up to see where she is going; she rides a little up and down on the air.
         */
        void astride(float age){
            float lean=.3F,bob=net.minecraft.util.Mth.sin(age*.3F)*.04F;
            body.xRot=lean;head.xRot=-.3F+bob;head.yRot*=.4F;hat.copyFrom(head);
            rightArm.xRot=leftArm.xRot=-.55F+bob;rightArm.yRot=-.3F;leftArm.yRot=.3F;rightArm.zRot=leftArm.zRot=0;
            rightLeg.xRot=leftLeg.xRot=-1.3F;rightLeg.yRot=.14F;leftLeg.yRot=-.14F;rightLeg.zRot=leftLeg.zRot=0;
            rightLeg.z=leftLeg.z=12*net.minecraft.util.Mth.sin(lean);rightLeg.y=leftLeg.y=12*net.minecraft.util.Mth.cos(lean);
        }
        /**
         * 0.4.500, the Hollow's ghosts: hanging in the air as they go, their feet a little behind them and together, their arms a
         * little out from their sides, their heads down; all of it moving slowly, each one out of step with the others.
         */
        void adrift(float age){
            float slow=net.minecraft.util.Mth.sin(age*.07F);
            body.xRot=.12F;head.xRot=.3F+slow*.05F;head.yRot=slow*.12F;hat.copyFrom(head);
            rightArm.xRot=leftArm.xRot=.18F+slow*.06F;rightArm.yRot=leftArm.yRot=0;rightArm.zRot=.2F+slow*.05F;leftArm.zRot=-.2F-slow*.05F;
            rightLeg.xRot=leftLeg.xRot=.42F+slow*.05F;rightLeg.yRot=leftLeg.yRot=0;rightLeg.zRot=.03F;leftLeg.zRot=-.03F;
            rightLeg.z=leftLeg.z=12*net.minecraft.util.Mth.sin(.12F);rightLeg.y=leftLeg.y=12*net.minecraft.util.Mth.cos(.12F);
        }
        /**
         * 0.4.503, what jumps out in the Hollow, once it is out. The ghoul has both arms out ahead of it and up, one higher than
         * the other, and its head on one side. The goblin has its arms up and wide and its feet apart, its head back, and shakes
         * its arms at whoever is coming.
         */
        void popped(int phase,float age){
            float shake=net.minecraft.util.Mth.sin(age*.9F);
            if(phase==BikeNightSpecters.GHOUL){
                rightArm.xRot=-1.75F+shake*.05F;leftArm.xRot=-2.2F-shake*.05F;rightArm.yRot=-.12F;leftArm.yRot=.2F;rightArm.zRot=leftArm.zRot=0;
                head.xRot=-.15F;head.yRot=0;head.zRot=.3F;
            }else{
                rightArm.xRot=leftArm.xRot=-2.9F;rightArm.yRot=leftArm.yRot=0;rightArm.zRot=-.7F+shake*.18F;leftArm.zRot=.7F-shake*.18F;
                head.xRot=-.3F;head.yRot=0;head.zRot=shake*.1F;
                rightLeg.xRot=leftLeg.xRot=0;rightLeg.zRot=.25F;leftLeg.zRot=-.25F;
            }
            hat.copyFrom(head);
        }
        /**
         * 0.4.501, the Hollow's werewolf, down on four legs: his back level, his arms and legs under him, his head up. Running,
         * his front pair and his back pair swing against each other; gathered to leap, he is lower with his arms braced ahead and
         * his legs folded; in the air he is stretched out, arms ahead and legs behind.
         */
        void onFour(int gesture,float age){
            boolean run=gesture==BikeNightSpecters.RUN,leap=gesture==BikeNightSpecters.LEAP;
            float lean=leap?1.5F:1.35F,drop=leap?8:run?10:13,swing=run?net.minecraft.util.Mth.sin(age*.9F)*.8F:0;
            body.xRot=lean;body.y=drop;head.y=drop;head.xRot=leap?-.1F:run?-.15F:.15F;head.yRot*=.5F;hat.copyFrom(head);
            rightArm.y=leftArm.y=2+drop;rightArm.yRot=leftArm.yRot=0;rightArm.zRot=.06F;leftArm.zRot=-.06F;
            rightArm.xRot=leftArm.xRot=leap?-1.9F:run?swing:-.5F;
            float hipY=drop+12*net.minecraft.util.Mth.cos(lean),hipZ=12*net.minecraft.util.Mth.sin(lean);
            rightLeg.y=leftLeg.y=hipY;rightLeg.z=leftLeg.z=hipZ;rightLeg.yRot=leftLeg.yRot=0;rightLeg.zRot=leftLeg.zRot=0;
            rightLeg.xRot=leftLeg.xRot=leap?1.2F:run?-swing:.55F;
        }
        /** How far up a rider's seat is from where they would stand, in the model's pixels: the height of the horse's back. */
        static final float SADDLE=11;
        /**
         * 0.4.502, the Hollow's headless rider, in his saddle: lifted by the height of his horse's back, his legs down either
         * side of it, leaning into the gallop with one hand on the reins and the other out behind, rising and falling with it.
         */
        void mounted(float age){
            float beat=net.minecraft.util.Mth.sin(age*.8F),up=SADDLE+beat*.6F;
            body.y=-up;body.xRot=.22F;head.y=-up;
            rightArm.y=leftArm.y=2-up;rightArm.xRot=-.9F+beat*.08F;rightArm.yRot=-.15F;rightArm.zRot=0;leftArm.xRot=.5F-beat*.2F;leftArm.yRot=0;leftArm.zRot=-.35F;
            float hipY=-up+12*net.minecraft.util.Mth.cos(.22F),hipZ=12*net.minecraft.util.Mth.sin(.22F);
            rightLeg.y=leftLeg.y=hipY;rightLeg.z=leftLeg.z=hipZ;rightLeg.xRot=leftLeg.xRot=-.35F;rightLeg.yRot=leftLeg.yRot=0;rightLeg.zRot=.62F;leftLeg.zRot=-.62F;
            rightLeg.x=-3.4F;leftLeg.x=3.4F;
        }
        /**
         * 0.4.647, A sort of thing (labyrinth.KingForest): the Knight. On his horse (client.KingKnightRenderer) he sits up in the saddle,
         * both hands forward on the reins, rising a little with its walk; off it he lies on his back in the path (the renderer lays the
         * model down), one arm flung out and a knee up, his head turned toward the horse. His long coat would hide the surcoat painted
         * on his body.
         */
        void knight(int gesture,float age){
            coat.visible=false;gown.visible=false;
            if((gesture&io.github.knaitoe.theoldesthouse.labyrinth.KingForest.FALLEN)!=0){
                rightArm.xRot=-.15F;rightArm.yRot=0;rightArm.zRot=1.1F;leftArm.xRot=.1F;leftArm.yRot=0;leftArm.zRot=-.45F;
                rightLeg.xRot=-.75F;rightLeg.zRot=.08F;leftLeg.xRot=.05F;leftLeg.zRot=-.1F;
                head.xRot=-.15F;head.yRot=.35F;hat.copyFrom(head);return;
            }
            boolean moving=(gesture&io.github.knaitoe.theoldesthouse.labyrinth.KingForest.MOVING)!=0;
            float beat=moving?net.minecraft.util.Mth.sin(age*.55F*2):net.minecraft.util.Mth.sin(age*.07F)*.25F,up=SADDLE+Math.abs(beat)*.45F;
            body.y=-up;body.xRot=.06F;head.y=-up;
            rightArm.y=leftArm.y=2-up;rightArm.xRot=-.72F+beat*.06F;rightArm.yRot=-.12F;rightArm.zRot=0;leftArm.xRot=-.72F-beat*.06F;leftArm.yRot=.12F;leftArm.zRot=0;
            float hipY=-up+12*net.minecraft.util.Mth.cos(.06F),hipZ=12*net.minecraft.util.Mth.sin(.06F);
            // Astride: the thighs go out over the saddle's edges and the legs hang close down the horse's sides, a little forward.
            rightLeg.y=leftLeg.y=hipY;rightLeg.z=leftLeg.z=hipZ;rightLeg.xRot=leftLeg.xRot=-.32F;rightLeg.yRot=leftLeg.yRot=0;rightLeg.zRot=.15F;leftLeg.zRot=-.15F;
            rightLeg.x=-4.7F;leftLeg.x=4.7F;
            hat.copyFrom(head);
        }
        /** 0.4.519: on the bike they are riding, posed by its own shape (BikeRiderPose); getting on or off one, as before. */
        void onBike(LiteraryActor a,float age){
            if(a.getVehicle() instanceof RiddenBike bike){
                float partial=net.minecraft.util.Mth.clamp(age-a.tickCount,0,1);var look=BikeLook.of(bike);
                BikeRiderPose.pose(this,a.getScale(),BikeRiderPose.feet(a,bike,partial),look.axleX(),look.axleY(),bike.crank(partial));
                return;
            }
            float crank=0;
            rightArm.xRot=leftArm.xRot=-1.2F;rightArm.yRot=-.22F;leftArm.yRot=.22F;rightArm.zRot=leftArm.zRot=0;body.xRot=.16F;
            rightLeg.xRot=-.5F+net.minecraft.util.Mth.sin(crank)*.45F;leftLeg.xRot=-.5F-net.minecraft.util.Mth.sin(crank)*.45F;rightLeg.yRot=leftLeg.yRot=0;rightLeg.z=leftLeg.z=1.8F;
        }
        /** 0.4.476, Bike night's Gus: a wave; pointing; both arms up; both hands out to push; his hands on the seesaw's handle; a shrug; and (0.4.483) on his bike. */
        void gus(LiteraryActor a,int gesture,float age){
            switch(gesture){
                case io.github.knaitoe.theoldesthouse.labyrinth.BikeNightGus.RIDE->onBike(a,age);
                case io.github.knaitoe.theoldesthouse.labyrinth.BikeNightGus.WAVE->{rightArm.xRot=-2.7F;rightArm.yRot=0;rightArm.zRot=-.25F+net.minecraft.util.Mth.sin(age*.5F)*.35F;}
                case io.github.knaitoe.theoldesthouse.labyrinth.BikeNightGus.POINT->{rightArm.xRot=-1.45F;rightArm.yRot=-.1F;rightArm.zRot=0;}
                case io.github.knaitoe.theoldesthouse.labyrinth.BikeNightGus.CHEER->{float up=-2.9F+net.minecraft.util.Mth.sin(age*.6F)*.12F;rightArm.xRot=leftArm.xRot=up;rightArm.yRot=leftArm.yRot=0;rightArm.zRot=-.3F;leftArm.zRot=.3F;}
                case io.github.knaitoe.theoldesthouse.labyrinth.BikeNightGus.PUSH->{rightArm.xRot=leftArm.xRot=-1.5F;rightArm.yRot=-.12F;leftArm.yRot=.12F;rightArm.zRot=leftArm.zRot=0;body.xRot=.12F;}
                case io.github.knaitoe.theoldesthouse.labyrinth.BikeNightGus.SIT->{rightArm.xRot=leftArm.xRot=-.95F;rightArm.yRot=-.28F;leftArm.yRot=.28F;rightArm.zRot=leftArm.zRot=0;}
                case io.github.knaitoe.theoldesthouse.labyrinth.BikeNightGus.SHRUG->{rightArm.xRot=leftArm.xRot=-.35F;rightArm.yRot=leftArm.yRot=0;rightArm.zRot=-.55F;leftArm.zRot=.55F;head.zRot=.12F;}
                default->{}
            }
            hat.copyFrom(head);
        }
        /** 0.4.408, the house on the corner: her one hand held out to be taken; held in someone's, a little forward; laid flat on the last door. */
        void corner(int gesture,float age){
            switch(gesture){
                case io.github.knaitoe.theoldesthouse.labyrinth.Corner.HAND_OUT->{rightArm.xRot=-1.2F;rightArm.yRot=-.15F;rightArm.zRot=0;head.xRot=.05F+net.minecraft.util.Mth.sin(age*.1F)*.02F;}
                case io.github.knaitoe.theoldesthouse.labyrinth.Corner.HOLDING->{rightArm.xRot=-.55F;rightArm.yRot=-.35F;rightArm.zRot=0;}
                case io.github.knaitoe.theoldesthouse.labyrinth.Corner.TOUCH->{rightArm.xRot=-1.7F;rightArm.yRot=0;rightArm.zRot=0;head.xRot=-.1F;}
                default->{}
            }
            hat.copyFrom(head);
        }
        /** 0.4.669, Last Seen: a wrist held and drawn along, the arm out ahead; holding a child's wrist, the arm back; both hands up on the
         *  city's wire; a folded coat carried over both forearms. */
        /**
         * 0.4.809, The Night Collection: a collector wheeling a bin by its handle, both hands low in front; both hands up, tipping it or
         * throwing something in; carrying something at the chest; closing a gate with both hands, the head bent to the latch.
         */
        /**
         * 0.4.810, A Good Night Out (labyrinth.GoodNightPeople): Ruth, the bartender and the guests. Dancing badly and happily; holding a
         * partner; sitting at a table; wiping the bar and counting the till; reaching for him; calling; down behind something with the
         * arms over the head; knocked down and slumped; crawling along the floor; leaning on someone; kneeling by him; holding his coat.
         */
        void goodNight(LiteraryActor a,int gesture,float age){goodNightPose(a.phase(),gesture,age,a.getId(),seat(a)!=null);}
        /**
         * December 8 (the owner: seated patrons on the floor beside their chairs, the bartender's arms out of his body at odd angles,
         * people folded up): the chair seats a sitter itself (sit, after this), so SIT here only sinks someone with no chair under them;
         * and every lean, crouch and slump turns the head, the body and the arms together about the hips (bend), so nothing comes
         * loose. Crawling and the dead are laid on the floor by the renderer (GoodNightDead.lay): Ruth on her back, the bartender face
         * down with his right arm torn away (GoodNightDead draws it beside him, with the wounds and the blood).
         */
        void goodNightPose(int phase,int gesture,float age,int id,boolean seated){
            float s=age*.2F+id;boolean barman=phase==io.github.knaitoe.theoldesthouse.labyrinth.GoodNightPeople.BARMAN;
            switch(gesture){
                case io.github.knaitoe.theoldesthouse.labyrinth.GoodNightPeople.DANCE->{rightArm.xRot=-1.1F+net.minecraft.util.Mth.sin(s*2)*.4F;leftArm.xRot=-1.1F-net.minecraft.util.Mth.sin(s*2)*.4F;rightArm.zRot=.3F;leftArm.zRot=-.3F;body.zRot=net.minecraft.util.Mth.sin(s)*.1F;
                    rightLeg.xRot=net.minecraft.util.Mth.sin(s)*.35F;leftLeg.xRot=-net.minecraft.util.Mth.sin(s)*.35F;head.zRot=net.minecraft.util.Mth.sin(s+.6F)*.1F;}
                case io.github.knaitoe.theoldesthouse.labyrinth.GoodNightPeople.PARTNER->{float w=age*.14F;rightArm.xRot=-1.3F;rightArm.yRot=.25F;rightArm.zRot=0;leftArm.xRot=-.7F;leftArm.zRot=-.5F;leftArm.yRot=0;body.zRot=net.minecraft.util.Mth.sin(w)*.06F;
                    rightLeg.xRot=net.minecraft.util.Mth.sin(w)*.25F;leftLeg.xRot=-net.minecraft.util.Mth.sin(w)*.25F;}
                // In a chair, the chair seats them (sit); only on the floor with nothing under them do they go down themselves.
                case io.github.knaitoe.theoldesthouse.labyrinth.GoodNightPeople.SIT->{if(!seated){sink(10);rightLeg.xRot=leftLeg.xRot=-1.45F;rightLeg.yRot=-.1F;leftLeg.yRot=.1F;}
                    // In a chair the thighs lie along the seat and the shins come straight down, the feet on the floor, one a little forward.
                    else knees(-1.45F,1.4F,-1.4F,1.15F);rightLeg.zRot=leftLeg.zRot=0;
                    rightArm.xRot=leftArm.xRot=-.55F;rightArm.zRot=leftArm.zRot=0;rightArm.yRot=-.15F;leftArm.yRot=.15F;}
                case io.github.knaitoe.theoldesthouse.labyrinth.GoodNightPeople.WIPE->{rightArm.xRot=-.75F;rightArm.yRot=net.minecraft.util.Mth.sin(age*.3F)*.45F;rightArm.zRot=0;leftArm.xRot=-.4F;leftArm.yRot=0;leftArm.zRot=0;head.xRot=.2F;bend(.15F);}
                case io.github.knaitoe.theoldesthouse.labyrinth.GoodNightPeople.COUNT->{rightArm.xRot=leftArm.xRot=-.75F;rightArm.yRot=-.2F;leftArm.yRot=.2F;rightArm.zRot=leftArm.zRot=0;rightArm.xRot+=net.minecraft.util.Mth.sin(age*.9F)*.08F;head.xRot=.45F;bend(.1F);}
                case io.github.knaitoe.theoldesthouse.labyrinth.GoodNightPeople.REACH->{rightArm.xRot=-1.3F;rightArm.yRot=-.1F;rightArm.zRot=0;leftArm.xRot=-.95F;leftArm.yRot=0;leftArm.zRot=0;bend(.08F);}
                case io.github.knaitoe.theoldesthouse.labyrinth.GoodNightPeople.CALL->{rightArm.xRot=-.4F;leftArm.xRot=-.4F;rightArm.yRot=leftArm.yRot=0;rightArm.zRot=.2F;leftArm.zRot=-.2F;head.xRot=-.2F;}
                // Cowering (the owner: "improve their cowering render", then "give the npcs different cowers"): each person their own,
                // all shaking. coward(phase) picks which.
                case io.github.knaitoe.theoldesthouse.labyrinth.GoodNightPeople.COWER->{float shake=net.minecraft.util.Mth.sin(age*1.7F)*.035F,rock=net.minecraft.util.Mth.sin(age*.21F+id)*.05F;
                    switch(coward(phase)){
                        // Squatted on the heels, knees to the chest, curled over them, the forearms crossed over the back of the head.
                        case 0->{sink(8);knees(-2.05F,2.4F,-1.95F,2.3F);rightLeg.yRot=.12F;leftLeg.yRot=-.12F;
                            rightArm.xRot=leftArm.xRot=-2.55F+shake;rightArm.yRot=-.45F;leftArm.yRot=.45F;rightArm.zRot=.75F;leftArm.zRot=-.75F;
                            head.xRot=.8F;head.zRot=shake;bend(.42F+rock);}
                        // Sat on the floor with the back to whatever is there, the knees drawn up, the arms locked round the shins and the
                        // face pressed into the knees, rocking.
                        case 1->{sink(10);knees(-2.2F,2.65F,-2.15F,2.6F);rightLeg.yRot=.08F;leftLeg.yRot=-.08F;
                            rightArm.xRot=leftArm.xRot=-.95F+shake;rightArm.yRot=.55F;leftArm.yRot=-.55F;rightArm.zRot=-.1F;leftArm.zRot=.1F;
                            head.xRot=.75F;head.zRot=shake;bend(.18F+rock*2);}
                        // Down on both knees, folded forward with the forehead near the floor, the hands clasped over the back of the head.
                        case 2->{sink(9);knees(-1.5F,2.95F,-1.45F,2.95F);
                            rightArm.xRot=leftArm.xRot=-2.85F+shake;rightArm.yRot=-.2F;leftArm.yRot=.2F;rightArm.zRot=.42F;leftArm.zRot=-.42F;
                            head.xRot=.3F;head.zRot=shake;bend(1.2F+rock*.6F);}
                        // Half down on one knee, the other foot planted to run, one arm up across the face and the other hand on the floor,
                        // the head turned to watch for him over the arm.
                        default->{sink(6);knees(-1.55F,1.6F,.12F,1.45F);rightLeg.yRot=-.15F;
                            leftArm.xRot=-1.95F+shake;leftArm.yRot=.65F;leftArm.zRot=0;rightArm.xRot=-.45F;rightArm.yRot=0;rightArm.zRot=.25F;
                            head.xRot=-.05F;head.yRot=-.55F+rock*3;head.zRot=shake;bend(.28F);}
                    }}
                // Knocked down: sat on the floor against the bar, the legs out, leant back on it, the head lolled, the arms limp.
                case io.github.knaitoe.theoldesthouse.labyrinth.GoodNightPeople.SLUMP->{sink(10);rightLeg.xRot=leftLeg.xRot=-1.45F;rightLeg.yRot=.3F;leftLeg.yRot=-.2F;rightLeg.zRot=leftLeg.zRot=0;
                    rightArm.xRot=-.1F;leftArm.xRot=.05F;rightArm.yRot=leftArm.yRot=0;rightArm.zRot=.3F;leftArm.zRot=-.25F;head.xRot=.6F;head.yRot=0;head.zRot=.3F;bend(-.22F);}
                // Laid face down (GoodNightDead.lay): dragging himself along by the arms, the head up to see where he goes.
                case io.github.knaitoe.theoldesthouse.labyrinth.GoodNightPeople.CRAWL->{float w=age*.25F;rightArm.xRot=-2.95F+net.minecraft.util.Mth.sin(w)*.3F;leftArm.xRot=-2.95F-net.minecraft.util.Mth.sin(w)*.3F;rightArm.zRot=.15F;leftArm.zRot=-.15F;
                    rightArm.yRot=leftArm.yRot=0;rightLeg.xRot=net.minecraft.util.Mth.sin(w)*.12F;leftLeg.xRot=-net.minecraft.util.Mth.sin(w)*.12F;rightLeg.zRot=.06F;leftLeg.zRot=-.06F;
                    head.xRot=-.95F;head.yRot=0;head.zRot=0;body.xRot=0;}
                case io.github.knaitoe.theoldesthouse.labyrinth.GoodNightPeople.LEAN->{rightArm.xRot=-.3F;rightArm.zRot=-1.1F;leftArm.xRot=-.2F;leftArm.zRot=.15F;body.zRot=-.12F;head.zRot=-.1F;head.xRot=.25F;}
                // On one knee by him: the right foot planted forward, the left knee on the floor, leant over him, the hands down to him.
                case io.github.knaitoe.theoldesthouse.labyrinth.GoodNightPeople.KNEEL->{sink(5);knees(-1.45F,1.45F,.25F,1.35F);rightLeg.yRot=leftLeg.yRot=0;rightLeg.zRot=leftLeg.zRot=0;
                    rightArm.xRot=leftArm.xRot=-.85F;rightArm.yRot=-.2F;leftArm.yRot=.2F;rightArm.zRot=leftArm.zRot=0;head.xRot=.35F;bend(.3F);}
                case io.github.knaitoe.theoldesthouse.labyrinth.GoodNightPeople.COAT->{rightArm.xRot=leftArm.xRot=-.95F;rightArm.yRot=-.55F;leftArm.yRot=.55F;rightArm.zRot=leftArm.zRot=0;head.xRot=.3F;}
                // Dead where they were killed, laid on the floor (GoodNightDead.lay). Ruth on her back, the head turned hard aside, one arm
                // flung up past it, the other out, the legs apart; the bartender face down, the head wrenched round, the right arm gone at
                // the shoulder (GoodNightDead draws it on the floor beside him), the left out, the legs splayed.
                case io.github.knaitoe.theoldesthouse.labyrinth.GoodNightPeople.FALLEN->{body.xRot=body.yRot=body.zRot=0;
                    if(barman){rightArm.visible=false;head.xRot=-.15F;head.yRot=-1.05F;head.zRot=.1F;leftArm.xRot=-.45F;leftArm.yRot=0;leftArm.zRot=-.75F;
                        rightLeg.xRot=.05F;leftLeg.xRot=-.08F;rightLeg.yRot=.25F;leftLeg.yRot=-.15F;rightLeg.zRot=.16F;leftLeg.zRot=-.2F;}
                    else{head.xRot=-.4F;head.yRot=1.2F;head.zRot=.2F;rightArm.xRot=-2.85F;rightArm.yRot=0;rightArm.zRot=.3F;leftArm.xRot=.1F;leftArm.yRot=0;leftArm.zRot=-.95F;
                        rightLeg.xRot=-.1F;leftLeg.xRot=.06F;rightLeg.yRot=-.2F;leftLeg.yRot=.5F;rightLeg.zRot=.14F;leftLeg.zRot=-.22F;}}
                default->{}
            }
            hat.copyFrom(head);
        }
        /** The head, the body and the arms turned together about the hips by this much (forward is positive), the legs left where they are:
         *  each pivot is carried round the hip point and each part turned with it, so the shoulders stay on the body and the head on the neck. */
        /** Which way this person cowers: each of the club's people their own (0 to 3), in the order the cast is listed. */
        static int coward(int phase){var all=io.github.knaitoe.theoldesthouse.labyrinth.GoodNightPeople.ALL;for(int i=0;i<all.length;i++)if(all[i]==phase)return i%4;return 0;}
        void bend(float by){
            float hx=body.y+12*net.minecraft.util.Mth.cos(body.xRot),hz=body.z+12*net.minecraft.util.Mth.sin(body.xRot);
            float c=net.minecraft.util.Mth.cos(by),n=net.minecraft.util.Mth.sin(by);
            for(var part:new ModelPart[]{head,body,rightArm,leftArm}){float vy=part.y-hx,vz=part.z-hz;part.y=hx+vy*c-vz*n;part.z=hz+vy*n+vz*c;part.xRot+=by;}
        }
        /** The whole figure brought down by some pixels (sitting, kneeling, down on the floor). */
        private void sink(float px){head.y+=px;body.y+=px;rightArm.y+=px;leftArm.y+=px;rightLeg.y+=px;leftLeg.y+=px;}
        /**
         * 0.4.814, Off Season (labyrinth.OffSeason): Mrs. Penrose stands with her hands folded; the thing in the linen sits on the edge
         * of the spare bed with its face to the guest's, or kneels astride a sleeper's chest, bent over their face with its hands on it.
         */
        void offSeason(int gesture,float age){
            switch(gesture){
                case io.github.knaitoe.theoldesthouse.labyrinth.OffSeason.PERCH->{sink(10);rightLeg.xRot=leftLeg.xRot=-1.45F;rightLeg.yRot=leftLeg.yRot=0;
                    rightArm.xRot=leftArm.xRot=-.5F;rightArm.zRot=leftArm.zRot=0;head.xRot=.45F+net.minecraft.util.Mth.sin(age*.05F)*.05F;}
                case io.github.knaitoe.theoldesthouse.labyrinth.OffSeason.ASTRIDE->{sink(5);knees(-.25F,1.55F,-.25F,1.55F);rightLeg.zRot=.35F;leftLeg.zRot=-.35F;
                    bend(.75F);rightArm.xRot=-1.6F+net.minecraft.util.Mth.sin(age*.08F)*.06F;leftArm.xRot=-1.6F-net.minecraft.util.Mth.sin(age*.08F)*.06F;rightArm.zRot=.15F;leftArm.zRot=-.15F;head.xRot+=.15F;}
                default->{rightArm.xRot=leftArm.xRot=-.55F;rightArm.yRot=-.45F;leftArm.yRot=.45F;rightArm.zRot=leftArm.zRot=0;}
            }
        }
        /** 0.4.819: He Did It. Bea (a child, by the actor's scale) counting with her hands over her eyes, or sat low in the bath;
         *  the friend with a big head, long arms and short legs, and, when only part of him shows, only that part: his legs under the bed,
         *  a hand round a door, his head round a corner. The model is shared, so dress() and the head line put the parts back each frame. */
        void heDidIt(int phase,int gesture,float age){
            if(phase==io.github.knaitoe.theoldesthouse.labyrinth.HeDidIt.BEA){switch(gesture){
                case io.github.knaitoe.theoldesthouse.labyrinth.HeDidIt.COUNT->{rightArm.xRot=leftArm.xRot=-2.35F;rightArm.yRot=-.55F;leftArm.yRot=.55F;rightArm.zRot=leftArm.zRot=0;head.xRot=.3F;}
                case io.github.knaitoe.theoldesthouse.labyrinth.HeDidIt.BATHE->{sink(9);knees(-1.45F,0,-1.45F,0);rightArm.xRot=leftArm.xRot=-.3F;rightArm.zRot=.25F;leftArm.zRot=-.25F;head.xRot=.12F+net.minecraft.util.Mth.sin(age*.07F)*.05F;}
                default->{}
            }hat.copyFrom(head);return;}
            head.xScale=head.yScale=head.zScale=1.3F;rightArm.yScale=leftArm.yScale=1.3F;rightLeg.yScale=leftLeg.yScale=.75F;sink(3);
            rightArm.xRot+=net.minecraft.util.Mth.sin(age*.04F)*.04F;leftArm.xRot-=net.minecraft.util.Mth.sin(age*.04F)*.04F;
            switch(gesture){
                case io.github.knaitoe.theoldesthouse.labyrinth.HeDidIt.LEGS->{head.visible=false;body.visible=false;rightArm.visible=leftArm.visible=false;}
                case io.github.knaitoe.theoldesthouse.labyrinth.HeDidIt.HAND->{head.visible=false;body.visible=false;leftArm.visible=false;rightLeg.visible=leftLeg.visible=false;rightArm.xRot=-1.5F;rightArm.yRot=-.2F;}
                case io.github.knaitoe.theoldesthouse.labyrinth.HeDidIt.PEEK->{body.visible=false;rightArm.visible=leftArm.visible=false;rightLeg.visible=leftLeg.visible=false;head.zRot=.35F;}
                default->{}
            }
            hat.copyFrom(head);hat.xScale=head.xScale;hat.yScale=head.yScale;hat.zScale=head.zScale;hat.visible&=head.visible;
        }
        void collector(int gesture,float age){
            switch(gesture){
                case io.github.knaitoe.theoldesthouse.labyrinth.NightCollection.WHEEL->{rightArm.xRot=leftArm.xRot=-.62F;rightArm.yRot=-.12F;leftArm.yRot=.12F;rightArm.zRot=leftArm.zRot=0;}
                case io.github.knaitoe.theoldesthouse.labyrinth.NightCollection.LIFT->{rightArm.xRot=leftArm.xRot=-2.2F;rightArm.yRot=-.1F;leftArm.yRot=.1F;rightArm.zRot=leftArm.zRot=0;head.xRot=-.2F;}
                case io.github.knaitoe.theoldesthouse.labyrinth.NightCollection.CARRY->{rightArm.xRot=leftArm.xRot=-.95F;rightArm.yRot=-.36F;leftArm.yRot=.36F;rightArm.zRot=leftArm.zRot=0;}
                case io.github.knaitoe.theoldesthouse.labyrinth.NightCollection.GATE->{rightArm.xRot=leftArm.xRot=-1.1F;rightArm.yRot=-.22F;leftArm.yRot=.22F;rightArm.zRot=leftArm.zRot=0;head.xRot=.45F;}
                default->{}
            }
            hat.copyFrom(head);
        }
        void lastSeen(int gesture,float age){
            switch(gesture){
                case io.github.knaitoe.theoldesthouse.labyrinth.LastSeen.LED->{rightArm.xRot=-1.05F;rightArm.yRot=.2F;rightArm.zRot=0;head.xRot=.18F;}
                case io.github.knaitoe.theoldesthouse.labyrinth.LastSeen.LEADING->{leftArm.xRot=.38F;leftArm.yRot=0;leftArm.zRot=-.1F;}
                case io.github.knaitoe.theoldesthouse.labyrinth.LastSeen.MESH->{rightArm.xRot=leftArm.xRot=-2.05F;rightArm.yRot=-.14F;leftArm.yRot=.14F;rightArm.zRot=leftArm.zRot=0;head.xRot=-.12F;}
                case io.github.knaitoe.theoldesthouse.labyrinth.LastSeen.CARRY->{rightArm.xRot=leftArm.xRot=-.85F;rightArm.yRot=-.38F;leftArm.yRot=.38F;rightArm.zRot=leftArm.zRot=0;}
                // 0.4.670: a man's flashlight held out ahead of him at shoulder height, turned a little as it sweeps; the length of wood hangs
                // from the other hand.
                case io.github.knaitoe.theoldesthouse.labyrinth.LastSeen.FLASH->{rightArm.xRot=-1.32F;rightArm.yRot=-.08F+(float)Math.sin(age*.04F)*.12F;rightArm.zRot=0;leftArm.xRot=.12F;leftArm.zRot=-.06F;head.xRot=.12F;}
                default->{}
            }
            hat.copyFrom(head);
        }
        /**
         * 0.4.673, Fallow: both hands up into the car on the lift, the wrench turning in one, the head back to see; an arm reaching up into
         * the car or out to a cooler's shelf; a paper cup carried in both hands at the chest, the head bent to it; kneeling on the
         * forecourt beside the bean, sitting back on the heels, the hands in the lap and the head bowed to it; the pot tipped over a cup.
         */
        /** 0.4.707: Amber's page held up to her window: the right arm straight out toward the glass and a little to her right, where the
         * window is, the hand steady but for a breath. */
        /**
         * 0.4.708, The list's hunt: running, leaned into it, the arms pumping harder than a walk's; hidden, sat on the floor with the
         * knees drawn up, the arms round them and the head down, the breath going fast in the shoulders; cowering, down on the heels and
         * bent over, the arms up over the head. A swing is the game's own attack swing. 0.4.709, the catch: fighting a grip, flinching from
         * the hook, on the knees on it, slumped over, fallen face down.
         */
        public void hunted(int gesture,float age,float amount){
            switch(gesture){
                case io.github.knaitoe.theoldesthouse.labyrinth.TheListHunt.RUNNING->{body.xRot+=.18F*Math.min(1,amount*1.5F);head.xRot-=.12F*Math.min(1,amount*1.5F);
                    rightArm.xRot*=1.35F;leftArm.xRot*=1.35F;rightArm.zRot+=.08F;leftArm.zRot-=.08F;}
                case io.github.knaitoe.theoldesthouse.labyrinth.TheListHunt.HIDING->{float b=net.minecraft.util.Mth.sin(age*.55F)*.035F;
                    // 0.4.708, seen in the frames: the game's crouch only bends the back a little, and from the front a hidden name read
                    // as standing. Down on the floor instead, the knees drawn up, the arms round them and the head down on them.
                    low(21.5F,.42F+b,-1.95F);
                    rightArm.xRot=-1.0F+b;leftArm.xRot=-1.0F+b;rightArm.yRot=-.36F;leftArm.yRot=.36F;rightArm.zRot=.06F;leftArm.zRot=-.06F;
                    head.xRot=.82F-b;head.yRot=0;head.zRot=0;}
                case io.github.knaitoe.theoldesthouse.labyrinth.TheListHunt.COWERING->{float b=net.minecraft.util.Mth.sin(age*.7F)*.03F;
                    // Down on the heels, the thighs along the floor, bent over them with the arms up over the head.
                    low(20F,.62F+b,-1.3F);
                    rightArm.xRot=-2.55F+b;leftArm.xRot=-2.55F-b;rightArm.yRot=-.25F;leftArm.yRot=.25F;rightArm.zRot=.42F;leftArm.zRot=-.42F;head.xRot=1.0F;head.yRot=0;head.zRot=0;}
                // 0.4.709, the catch. Held: both hands at the slasher's chest shoving in turn, the head wrenched away, a foot back to push off.
                case io.github.knaitoe.theoldesthouse.labyrinth.TheListHunt.STRUGGLING->{float w=net.minecraft.util.Mth.sin(age*.9F),v=net.minecraft.util.Mth.cos(age*.9F);
                    rightArm.xRot=-1.45F+w*.3F;leftArm.xRot=-1.45F-w*.3F;rightArm.yRot=-.25F;leftArm.yRot=.25F;rightArm.zRot=0;leftArm.zRot=0;
                    body.yRot=w*.18F;head.yRot=.55F+v*.25F;head.xRot=-.15F;head.zRot=0;rightLeg.xRot=.45F;leftLeg.xRot=-.25F;}
                // The hook coming up: the head back, the hands up in front of the face.
                case io.github.knaitoe.theoldesthouse.labyrinth.TheListHunt.RECOIL->{head.xRot=-.5F;head.yRot=0;head.zRot=0;body.xRot=-.18F;rightArm.xRot=-2.2F;leftArm.xRot=-2.0F;rightArm.yRot=-.55F;leftArm.yRot=.5F;
                    rightArm.zRot=.1F;leftArm.zRot=-.1F;rightLeg.xRot=.25F;leftLeg.xRot=-.1F;}
                // On the knees on it, held up straight by it: the arms hanging, the head fallen back.
                case io.github.knaitoe.theoldesthouse.labyrinth.TheListHunt.KNEELING->{float b=net.minecraft.util.Mth.sin(age*.4F)*.03F;low(18F,-.12F,-.1F);
                    rightArm.xRot=.08F+b;leftArm.xRot=.04F-b;rightArm.yRot=0;leftArm.yRot=0;rightArm.zRot=.14F;leftArm.zRot=-.14F;head.xRot=-.65F;head.yRot=.12F;head.zRot=0;}
                // It out of them: slumped forward over the knees, the arms hanging, the head down.
                case io.github.knaitoe.theoldesthouse.labyrinth.TheListHunt.SLUMPED->{low(18F,.95F,-.1F);rightArm.xRot=-.25F;leftArm.xRot=-.2F;rightArm.yRot=0;leftArm.yRot=0;rightArm.zRot=.08F;leftArm.zRot=-.06F;
                    head.xRot=.9F;head.yRot=0;head.zRot=.15F;}
                // Fallen, face down (laid by setupRotations): the arms loose at the sides, one out a little, the head turned on the ground.
                case io.github.knaitoe.theoldesthouse.labyrinth.TheListHunt.FALLEN->{rightArm.xRot=0;rightArm.yRot=0;rightArm.zRot=.4F;leftArm.xRot=-.1F;leftArm.yRot=0;leftArm.zRot=-.15F;rightLeg.xRot=0;leftLeg.xRot=.05F;
                    rightLeg.yRot=leftLeg.yRot=0;rightLeg.zRot=.05F;leftLeg.zRot=-.08F;head.xRot=0;head.yRot=.6F;head.zRot=0;body.xRot=0;}
                // 0.4.711, the boards. Forced over the row: on the knees on the plank, the legs back along it, bent over its far edge with the
                // throat across it, the head through the gap under the next row; the hands flat on the plank either side pushing, the head
                // straining up against the plank above and twisting.
                case io.github.knaitoe.theoldesthouse.labyrinth.TheListHunt.OVER->{float w=net.minecraft.util.Mth.sin(age*.9F),v=net.minecraft.util.Mth.cos(age*.7F);
                    low(19.5F,1.9F+w*.03F,1.2F);
                    rightArm.xRot=-.25F+w*.15F;leftArm.xRot=-.25F-w*.15F;rightArm.yRot=0;leftArm.yRot=0;rightArm.zRot=1.35F;leftArm.zRot=-1.35F;
                    head.xRot=2.0F+v*.12F;head.yRot=w*.3F;head.zRot=0;}
                // Hung there dead: slumped further over the edge, the arms hanging down over it, the head hanging under the next row.
                case io.github.knaitoe.theoldesthouse.labyrinth.TheListHunt.HUNG->{low(19.5F,2.0F,1.2F);
                    rightArm.xRot=-.45F;leftArm.xRot=-.4F;rightArm.yRot=0;leftArm.yRot=0;rightArm.zRot=.12F;leftArm.zRot=-.1F;
                    head.xRot=2.6F;head.yRot=0;head.zRot=.15F;}
                // 0.4.713, the line. On the back across it (laid by setupRotations), held up at the middle by the riser: the legs down to
                // the grass on the near side kicking, the head hung back to it on the far side and rolling, the hands at the belly where
                // the head comes out, pulling at it.
                case io.github.knaitoe.theoldesthouse.labyrinth.TheListHunt.IMPALED->{float w=net.minecraft.util.Mth.sin(age*1.1F),v=net.minecraft.util.Mth.cos(age*.8F);
                    rightLeg.xRot=.95F+w*.12F;leftLeg.xRot=.85F-w*.12F;rightLeg.yRot=0;leftLeg.yRot=0;rightLeg.zRot=.08F;leftLeg.zRot=-.08F;
                    rightArm.xRot=-.45F+v*.08F;leftArm.xRot=-.4F-v*.08F;rightArm.yRot=0;leftArm.yRot=0;rightArm.zRot=-.55F;leftArm.zRot=.55F;
                    head.xRot=-1.05F+w*.05F;head.yRot=v*.25F;head.zRot=0;body.xRot=0;}
                // Still on it: the legs gone slack to the grass, the arms fallen out either side, the head right back.
                case io.github.knaitoe.theoldesthouse.labyrinth.TheListHunt.SPITTED->{rightLeg.xRot=1.05F;leftLeg.xRot=.95F;rightLeg.yRot=0;leftLeg.yRot=0;rightLeg.zRot=.1F;leftLeg.zRot=-.12F;
                    rightArm.xRot=.35F;leftArm.xRot=.3F;rightArm.yRot=0;leftArm.yRot=0;rightArm.zRot=.95F;leftArm.zRot=-.9F;
                    head.xRot=-1.25F;head.yRot=.2F;head.zRot=0;body.xRot=0;}
                // 0.4.714, the fryer. Stood in front of it and bent over it from the hips, the face held down in the oil: the hands
                // flat on its top either side pushing, the head twisting against the hold, the feet scrabbling at the floor.
                case io.github.knaitoe.theoldesthouse.labyrinth.TheListHunt.FRYING->{float w=net.minecraft.util.Mth.sin(age*1.2F),v=net.minecraft.util.Mth.cos(age*.9F);
                    low(12F,1.22F+w*.03F,0F);
                    rightLeg.xRot=.18F+w*.22F;leftLeg.xRot=-.1F-w*.22F;
                    rightArm.xRot=-.55F+v*.12F;leftArm.xRot=-.55F-v*.12F;rightArm.yRot=0;leftArm.yRot=0;rightArm.zRot=1.05F+w*.1F;leftArm.zRot=-1.05F+w*.1F;
                    head.xRot=1.75F+v*.06F;head.yRot=w*.3F;head.zRot=0;}
                // Still there: sunk further over it, the knees given, the face still in the oil. Bent over the west vat, the right
                // shoulder is at the fryer's edge and that arm hangs straight down its side; the left is over the fryer, and that arm
                // lies back across its top to the splash.
                case io.github.knaitoe.theoldesthouse.labyrinth.TheListHunt.FRIED->{low(13F,1.35F,.12F);
                    rightLeg.xRot=.14F;leftLeg.xRot=.1F;
                    rightArm.xRot=.08F;rightArm.yRot=0;rightArm.zRot=.14F;leftArm.xRot=-1.68F;leftArm.yRot=0;leftArm.zRot=-.3F;
                    head.xRot=1.85F;head.yRot=.15F;head.zRot=.1F;}
                // 0.4.715, the car door. On the knees beside the car, bent toward it with the head pushed in at the open door, the
                // hands flat on the car's side either side of the opening pushing back, the head turning against the hold.
                case io.github.knaitoe.theoldesthouse.labyrinth.TheListHunt.DOORED->{float w=net.minecraft.util.Mth.sin(age*1.0F),v=net.minecraft.util.Mth.cos(age*.8F);
                    low(18F,.62F+w*.04F,-.1F);
                    rightArm.xRot=-1.25F+v*.1F;leftArm.xRot=-1.25F-v*.1F;rightArm.yRot=0;leftArm.yRot=0;rightArm.zRot=.45F+w*.08F;leftArm.zRot=-.45F+w*.08F;
                    head.xRot=.55F+v*.08F;head.yRot=w*.35F;head.zRot=0;}
                // Still there: slumped against the car on the knees, the door shut on the head; one arm hanging down the car's side, the
                // other fallen in over the sill, the head down and turned.
                case io.github.knaitoe.theoldesthouse.labyrinth.TheListHunt.SLAMMED->{low(18F,.8F,-.1F);
                    rightArm.xRot=-.15F;rightArm.yRot=0;rightArm.zRot=.1F;leftArm.xRot=-1.45F;leftArm.yRot=0;leftArm.zRot=-.12F;
                    head.xRot=.75F;head.yRot=.3F;head.zRot=.35F;}
                // 0.4.716, the pumpjack. On the knees beside its gearbox, bowed right over with the head down on the ground in the
                // weight's slot, the crown toward the gearbox and the cheek on the ground; the arms out flat to either side pushing to
                // lift, the head twisting against the hold.
                case io.github.knaitoe.theoldesthouse.labyrinth.TheListHunt.PUMPED->{float w=net.minecraft.util.Mth.sin(age*1.1F),v=net.minecraft.util.Mth.cos(age*.85F);
                    low(18F,1.69F+w*.02F,-.1F);
                    rightArm.xRot=-.55F+w*.15F;leftArm.xRot=-.55F-w*.15F;rightArm.yRot=0;leftArm.yRot=0;rightArm.zRot=1.3F+v*.08F;leftArm.zRot=-1.3F+v*.08F;
                    head.xRot=1.69F+v*.04F;head.yRot=0;head.zRot=1.2F+w*.12F;}
                // Still there: sunk flat, the weight down on the head; the arms gone slack out along the ground.
                case io.github.knaitoe.theoldesthouse.labyrinth.TheListHunt.PINNED->{low(17.5F,1.72F,-.08F);
                    rightArm.xRot=-.2F;rightArm.yRot=0;rightArm.zRot=1.42F;leftArm.xRot=-.6F;leftArm.yRot=0;leftArm.zRot=-1.38F;
                    head.xRot=1.72F;head.yRot=0;head.zRot=1.28F;}
                // 0.4.717, the stock tank. Pressed against its wall and bent over the rim from the hips, the head pushed down under the
                // water; the hands on the rim either side shoving to lift, the head twisting against the hold, the feet scrabbling.
                case io.github.knaitoe.theoldesthouse.labyrinth.TheListHunt.DUNKED->{float w=net.minecraft.util.Mth.sin(age*1.4F),v=net.minecraft.util.Mth.cos(age*1.1F);
                    low(10.7F,2F+w*.04F,0F);
                    rightLeg.xRot=.25F+w*.3F;leftLeg.xRot=.25F-w*.3F;
                    rightArm.xRot=.35F+v*.15F;leftArm.xRot=.35F-v*.15F;rightArm.yRot=0;leftArm.yRot=0;rightArm.zRot=.55F+w*.1F;leftArm.zRot=-.55F+w*.1F;
                    head.xRot=2.6F+v*.08F;head.yRot=w*.35F;head.zRot=0;}
                // Come up: the head and shoulders up out of the water, thrown back, gasping; the hands braced on the rim.
                case io.github.knaitoe.theoldesthouse.labyrinth.TheListHunt.SURFACED->{float w=net.minecraft.util.Mth.sin(age*2.2F);
                    low(10.7F,.75F,0F);
                    rightLeg.xRot=.2F;leftLeg.xRot=.25F;
                    rightArm.xRot=-.6F;leftArm.xRot=-.6F;rightArm.yRot=0;leftArm.yRot=0;rightArm.zRot=.35F;leftArm.zRot=-.35F;
                    head.xRot=-.55F+w*.08F;head.yRot=0;head.zRot=0;}
                // Still: slumped over the rim, the head under the water, both arms hanging down into it.
                case io.github.knaitoe.theoldesthouse.labyrinth.TheListHunt.SUNK->{low(10.4F,2.05F,0F);
                    rightLeg.xRot=.18F;leftLeg.xRot=.12F;
                    rightArm.xRot=-.15F;rightArm.yRot=0;rightArm.zRot=.08F;leftArm.xRot=-.25F;leftArm.yRot=0;leftArm.zRot=-.06F;
                    head.xRot=2.7F;head.yRot=.15F;head.zRot=.1F;}
                // 0.4.718, the gin's auger: stood in the trough with the legs going down into the screw, leaning back from it, the arms out
                // to the trough's sides bracing and shoving, the head thrown about.
                case io.github.knaitoe.theoldesthouse.labyrinth.TheListHunt.AUGERED->{float w=net.minecraft.util.Mth.sin(age*1.7F),v=net.minecraft.util.Mth.cos(age*1.3F);
                    low(12F,-.22F+w*.05F,0F);
                    rightArm.xRot=-.35F+v*.2F;leftArm.xRot=-.35F-v*.2F;rightArm.yRot=0;leftArm.yRot=0;rightArm.zRot=1.25F+w*.12F;leftArm.zRot=-1.25F+w*.12F;
                    head.xRot=-.45F+v*.15F;head.yRot=w*.4F;head.zRot=0;}
                // Still: slumped forward over the trough, down in it to the waist, the arms hanging over its sides.
                case io.github.knaitoe.theoldesthouse.labyrinth.TheListHunt.MANGLED->{low(12F,.6F,0F);
                    rightArm.xRot=.15F;rightArm.yRot=0;rightArm.zRot=.95F;leftArm.xRot=.25F;leftArm.yRot=0;leftArm.zRot=-.9F;
                    head.xRot=.95F;head.yRot=-.2F;head.zRot=.1F;}
                // 0.4.719, the gin's press: stood in its chamber shoving both hands up at the ram, the head bowed under it.
                case io.github.knaitoe.theoldesthouse.labyrinth.TheListHunt.PRESSED->{float w=net.minecraft.util.Mth.sin(age*2.1F);
                    rightArm.xRot=-2.95F+w*.06F;leftArm.xRot=-2.95F-w*.06F;rightArm.yRot=0;leftArm.yRot=0;rightArm.zRot=-.12F;leftArm.zRot=.12F;
                    head.xRot=.55F;head.yRot=w*.15F;head.zRot=0;}
                // Bent double under it, the knees going, the hands still up against it.
                case io.github.knaitoe.theoldesthouse.labyrinth.TheListHunt.BENT->{float w=net.minecraft.util.Mth.sin(age*2.4F);
                    low(18F,.4F,-.7F);back(3F);
                    rightArm.xRot=-2.6F+w*.08F;leftArm.xRot=-2.6F-w*.08F;rightArm.yRot=0;leftArm.yRot=0;rightArm.zRot=-.2F;leftArm.zRot=.2F;
                    head.xRot=.85F;head.yRot=0;head.zRot=0;}
                // Crushed: folded down in the chamber under the ram, the arms gone slack.
                case io.github.knaitoe.theoldesthouse.labyrinth.TheListHunt.FOLDED->{low(21F,1.0F,-1.45F);back(7F);
                    rightArm.xRot=-.35F;rightArm.yRot=0;rightArm.zRot=.5F;leftArm.xRot=-.2F;leftArm.yRot=0;leftArm.zRot=-.6F;
                    head.xRot=1.25F;head.yRot=.25F;head.zRot=.15F;}
                default->{}
            }
            hat.copyFrom(head);
        }
        /**
         * 0.4.708: sat or knelt low on the floor. The hips at a height in the model's own pixels (the floor is at 24), the thighs swung
         * forward by an angle from hanging, and the back leaned forward from the hips; the head and arms go with the shoulders.
         */
        void low(float hips,float lean,float thigh){
            float c=net.minecraft.util.Mth.cos(lean),s=net.minecraft.util.Mth.sin(lean);
            leftLeg.y=rightLeg.y=hips;leftLeg.z=rightLeg.z=0;leftLeg.xRot=rightLeg.xRot=thigh;leftLeg.yRot=-.12F;rightLeg.yRot=.12F;leftLeg.zRot=-.05F;rightLeg.zRot=.05F;
            body.xRot=lean;body.y=hips-12*c;body.z=-12*s;
            head.y=body.y;head.z=body.z;
            leftArm.y=rightArm.y=body.y+2*c;leftArm.z=rightArm.z=body.z+2*s;
        }
        /** 0.4.719: the whole body set back this many of the model's pixels, so a low pose that reaches forward stays in a one-block box. */
        void back(float px){body.z+=px;head.z+=px;leftArm.z+=px;rightArm.z+=px;leftLeg.z+=px;rightLeg.z+=px;}
        public void pageUp(float age){rightArm.xRot=-1.5F+net.minecraft.util.Mth.sin(age*.05F)*.03F;rightArm.yRot=.55F;rightArm.zRot=0;}
        void fallow(int gesture,float age){
            switch(gesture){
                case io.github.knaitoe.theoldesthouse.labyrinth.Fallow.WORK->{
                    float turn=net.minecraft.util.Mth.sin(age*.35F);
                    rightArm.xRot=-2.7F+turn*.12F;rightArm.yRot=-.15F;rightArm.zRot=turn*.06F;leftArm.xRot=-2.85F;leftArm.yRot=.2F;leftArm.zRot=0;head.xRot=-.7F;
                }
                case io.github.knaitoe.theoldesthouse.labyrinth.Fallow.REACH->{rightArm.xRot=-2.1F;rightArm.yRot=-.1F;rightArm.zRot=0;leftArm.xRot=-.2F;head.xRot=-.35F;}
                case io.github.knaitoe.theoldesthouse.labyrinth.Fallow.CUP->{rightArm.xRot=leftArm.xRot=-.95F;rightArm.yRot=-.42F;leftArm.yRot=.42F;rightArm.zRot=leftArm.zRot=0;head.xRot=.4F;}
                case io.github.knaitoe.theoldesthouse.labyrinth.Fallow.KNEEL->{
                    // As June kneels at the line (PAINT): the hips a thigh above the ground over the knees, the shins in the ground behind
                    // them; here upright but for a little lean, and the head bowed over the cup on the ground beside her.
                    float lean=.3F,c=net.minecraft.util.Mth.cos(lean),sn=net.minecraft.util.Mth.sin(lean),hips=18;
                    leftLeg.y=rightLeg.y=hips;leftLeg.z=rightLeg.z=0;leftLeg.xRot=rightLeg.xRot=-.1F;leftLeg.yRot=-.05F;rightLeg.yRot=.05F;leftLeg.zRot=rightLeg.zRot=0;
                    body.xRot=lean;body.y=hips-12*c;body.z=-12*sn;
                    head.y=body.y;head.z=body.z;head.xRot=lean+.55F+net.minecraft.util.Mth.sin(age*.05F)*.03F;head.yRot=0;head.zRot=0;
                    leftArm.y=rightArm.y=body.y+2*c;leftArm.z=rightArm.z=body.z+2*sn;
                    rightArm.xRot=-.55F;rightArm.yRot=-.25F;rightArm.zRot=0;leftArm.xRot=-.5F;leftArm.yRot=.3F;leftArm.zRot=0;
                }
                // 0.4.674: both arms under the child he carries, forearms crossed at her, the head up to see where he is going.
                case io.github.knaitoe.theoldesthouse.labyrinth.Fallow.CARRY->{rightArm.xRot=leftArm.xRot=-1.05F;rightArm.yRot=-.5F;leftArm.yRot=.5F;rightArm.zRot=leftArm.zRot=0;head.xRot=-.1F;}
                case io.github.knaitoe.theoldesthouse.labyrinth.Fallow.POUR->{
                    float tip=net.minecraft.util.Mth.sin(age*.08F)*.05F;
                    rightArm.xRot=-1.25F;rightArm.yRot=-.2F;rightArm.zRot=.35F+tip;leftArm.xRot=-.95F;leftArm.yRot=.35F;leftArm.zRot=0;head.xRot=.35F;
                }
                default->{}
            }
            hat.copyFrom(head);
        }
        /**
         * 0.4.681, Fallow's buried days (labyrinth.FallowBuried): sat on the cellar's floor, the legs out in front and the hands on the
         * thighs, the head a little down, breathing; and dozing there at night, slumped,
         * the arms folded in the lap and the head down on the chest, tipped to one side. Each breathes on their own count.
         */
        void fallowSat(int gesture,float age,int id){
            if(gesture!=io.github.knaitoe.theoldesthouse.labyrinth.Fallow.SIT&&gesture!=io.github.knaitoe.theoldesthouse.labyrinth.Fallow.DOZE)return;
            float breath=net.minecraft.util.Mth.sin((age+id*13)*.07F);
            // The legs are one piece each, so on a floor they lie flat out in front, and the hips sit a thigh's half-thickness up (two
            // pixels of the model's own) so the backs of the legs rest on the boards rather than through them, at any scale.
            float lift=leftLeg.y-22;for(var part:new ModelPart[]{head,body,leftArm,rightArm,leftLeg,rightLeg})part.y-=lift;
            leftLeg.xRot=rightLeg.xRot=-(float)Math.PI/2;leftLeg.yRot=-.18F;rightLeg.yRot=.18F;
            if(gesture==io.github.knaitoe.theoldesthouse.labyrinth.Fallow.SIT){
                body.xRot=.05F+breath*.01F;
                // The hands down on the thighs.
                rightArm.xRot=leftArm.xRot=-.62F;rightArm.yRot=-.12F;leftArm.yRot=.12F;rightArm.zRot=.06F;leftArm.zRot=-.06F;
                head.xRot=.18F+breath*.02F;head.zRot=0;
            }else{
                // The torso hangs from the neck in this model, so a slump is the head and arms come forward rather than the torso tipped.
                body.xRot=.1F+breath*.012F;head.z-=1.2F;rightArm.z-=.6F;leftArm.z-=.6F;
                rightArm.xRot=-.7F;leftArm.xRot=-.62F;rightArm.yRot=-.62F;leftArm.yRot=.58F;rightArm.zRot=leftArm.zRot=0;
                head.xRot=.72F+breath*.03F;head.yRot=0;head.zRot=(id&1)==0?.16F:-.16F;
            }
            hat.copyFrom(head);
        }
        /** 0.4.407, the drawing: the list held up to read from; both hands on the box, holding it steady; a slip held out at arm's length; a stone held low at the side. */
        void drawing(int gesture,float age){
            switch(gesture){
                case io.github.knaitoe.theoldesthouse.labyrinth.Drawing.READ->{rightArm.xRot=-1.05F;rightArm.yRot=-.25F;leftArm.xRot=-.95F;leftArm.yRot=.35F;head.xRot=.35F;}
                case io.github.knaitoe.theoldesthouse.labyrinth.Drawing.STEADY->{rightArm.xRot=-.8F;leftArm.xRot=-.8F;rightArm.yRot=-.3F;leftArm.yRot=.3F;body.xRot+=.12F;head.xRot+=.2F;}
                case io.github.knaitoe.theoldesthouse.labyrinth.Drawing.HOLD_OUT->{rightArm.xRot=-1.55F;rightArm.yRot=0;rightArm.zRot=0;leftArm.xRot=-.1F;head.xRot=-.05F+net.minecraft.util.Mth.sin(age*.2F)*.02F;}
                case io.github.knaitoe.theoldesthouse.labyrinth.Drawing.HOLDING->{rightArm.xRot=-.25F;rightArm.zRot=.08F;leftArm.xRot=.05F;head.xRot=.08F;}
                default->{}
            }
            hat.copyFrom(head);
        }
        /** 0.4.364, Pinehook: knuckles to a window, rapping; a hand pressed to the side, bent over it; a hand held low and a little forward. */
        void pinehook(int gesture,float age){
            switch(gesture){
                case io.github.knaitoe.theoldesthouse.labyrinth.Pinehook.KNOCKING->{float rap=net.minecraft.util.Mth.abs(net.minecraft.util.Mth.sin(age*.55F));rightArm.xRot=-1.9F+rap*.35F;rightArm.yRot=-.15F;rightArm.zRot=0;head.xRot=.05F;}
                case io.github.knaitoe.theoldesthouse.labyrinth.Pinehook.HURT->{leftArm.xRot=-.85F;leftArm.yRot=.75F;leftArm.zRot=.2F;rightArm.xRot=-.35F;rightArm.zRot=.15F;body.xRot+=.28F;head.xRot+=.35F;}
                case io.github.knaitoe.theoldesthouse.labyrinth.Pinehook.KNIFE->{rightArm.xRot=-.55F;rightArm.yRot=-.1F;rightArm.zRot=.05F;leftArm.xRot=-.2F;head.xRot+=.15F;}
                // 0.4.367: lying still (the body laid down in setupRotations): arms at the sides, legs straight, the head turned a little.
                case io.github.knaitoe.theoldesthouse.labyrinth.Pinehook.DOWN->{for(var part:new ModelPart[]{rightArm,leftArm,rightLeg,leftLeg}){part.xRot=0;part.yRot=0;}rightArm.zRot=.08F;leftArm.zRot=-.08F;rightLeg.zRot=0;leftLeg.zRot=0;head.xRot=0;head.yRot=.35F;body.xRot=0;}
                // Held: both hands behind the back, the head down.
                case io.github.knaitoe.theoldesthouse.labyrinth.Pinehook.HELD->{rightArm.xRot=.45F;rightArm.yRot=.25F;rightArm.zRot=.3F;leftArm.xRot=.45F;leftArm.yRot=-.25F;leftArm.zRot=-.3F;head.xRot=.5F;body.xRot+=.12F;}
                default->{}
            }
        }
        /** On all fours, the way she goes (Costume Night's crawl, 0.4.103): the torso level at hip height, the head up, arms and legs as four legs. */
        public void crawl(float walk,float amount){
            float step=net.minecraft.util.Mth.cos(walk*.9F)*.5F*Math.min(1,amount*1.6F);
            body.y=12;body.z=-6;body.xRot=(float)(Math.PI/2);body.yRot=0;body.zRot=0;gown.visible=false;
            head.y=12;head.z=-6;head.xRot=-.15F;
            for(var arm:new ModelPart[]{rightArm,leftArm}){arm.y=13;arm.z=-5;arm.yRot=0;arm.zRot=0;}
            for(var leg:new ModelPart[]{rightLeg,leftLeg}){leg.y=12;leg.z=6;leg.yRot=0;leg.zRot=0;}
            rightArm.xRot=step;leftArm.xRot=-step;rightLeg.xRot=-step;leftLeg.xRot=step;hat.copyFrom(head);
        }
        /** A preview of the crawl for native proofs, on the given skin's dressing. */
        public void previewCrawl(int role,int phase,float age){preview(role,phase,age);crawl(age*.4F,.6F);}
        public void previewLakeHair(boolean drifting,float age){lakeHairMotion.preview(drifting,age);}
        /** Script poses on the same baked joints, with native actor scale applied by the caller. */
        /** 0.4.172: a shelter stranger's gesture (HouseReadShelter), for native proofs. */
        public void previewShelter(int role,int phase,int gesture,float age){shelterGesture=gesture;preview(role,phase,age);shelterGesture=HouseReadShelter.LEAN;}
        /** 0.4.783: the knock hall's old woman (HouseReadHall) in one of her gestures, her face with it, for native proofs. */
        public void previewHall(int phase,int gesture,boolean speaking,float age){preview(LiteraryActor.SILHOUETTE,phase,age);hallWoman(gesture,age);PellFaces.hallPreview(this,phase,gesture,speaking?2:0);}
        public void preview(int role,int phase,float age){
            for(var part:new ModelPart[]{head,body,leftArm,rightArm,leftLeg,rightLeg})part.getAllParts().forEach(ModelPart::resetPose);
            young=false;attackTime=0;crouching=false;riding=false;walk=age*.4F;amount=.6F;
            pose(role,phase,age);hat.copyFrom(head);
            if(role==LiteraryActor.BROTHER||role==LiteraryActor.FAMILY_CHILD||role==LiteraryActor.SILHOUETTE&&phase==4)HumanoidMotion.connect(this);
        }
        /** 0.4.202 (owner: "give npcs an actual sleeping animation"): asleep on the back, arms loose at the sides, the head
         *  turned a little on the pillow, eyes shut, and a slow breath in the chest. */
        public void still(){
            for(var part:new ModelPart[]{head,body,leftArm,rightArm,leftLeg,rightLeg}){part.xRot=0;part.yRot=0;part.zRot=0;}
            rightArm.zRot=.04F;leftArm.zRot=-.04F;body.zScale=1;eyelids.visible=true;hat.copyFrom(head);
        }
        /**
         * 0.4.587 (owner: "corpse is still moving her arms in house of usher"): laid out on her back and still. She had no pose of her
         * own, so she kept the idle sway every standing figure has, and at its widest it carried her hands out through the coffin's
         * sides. Nothing of her moves now: nothing breathes, sways or turns. Her arms lie close along her sides, turned a little in,
         * with her hands on the front of her legs, inside the boards. Her painted face already has its eyes shut.
         */
        public void laidOut(){
            for(var part:new ModelPart[]{head,body,leftArm,rightArm,leftLeg,rightLeg}){part.xRot=0;part.yRot=0;part.zRot=0;}
            rightArm.zRot=-.05F;leftArm.zRot=.05F;rightArm.xRot=leftArm.xRot=-.12F;body.zScale=1;hat.copyFrom(head);
        }
        public void asleep(float age){
            for(var part:new ModelPart[]{head,body,leftArm,rightArm,leftLeg,rightLeg}){part.xRot=0;part.yRot=0;part.zRot=0;}
            head.yRot=.22F+.04F*net.minecraft.util.Mth.sin(age*.011F);rightArm.zRot=.06F;leftArm.zRot=-.06F;rightArm.xRot=leftArm.xRot=.04F;
            leftLeg.zRot=-.03F;rightLeg.zRot=.03F;body.zScale=1+.05F*(.5F+.5F*net.minecraft.util.Mth.sin(age*.09F));eyelids.visible=true;hat.copyFrom(head);
        }
        /**
         * 0.4.264, Johnny Truant's gestures (labyrinth/Truant): a hand out to his right on a door he is holding; a hand forward at
         * shoulder height, between someone's shoulders; his lamp lifted; the lean round a corner, his head and shoulder out to his left
         * and that hand on the jamb; and both arms up, flinching. 0.4.282 adds the push, looking over an edge, the reach across his lamp,
         * a page held close, and a hand up on a door frame.
         */
        public void truant(int gesture,float age){
            switch(gesture){
                case io.github.knaitoe.theoldesthouse.labyrinth.Truant.HOLD->{rightArm.xRot=-1.35F;rightArm.yRot=.75F;body.yRot+=.18F;}
                case io.github.knaitoe.theoldesthouse.labyrinth.Truant.STEADY->{rightArm.xRot=-1.5F;rightArm.yRot=.12F;leftArm.xRot=-.25F;body.xRot+=.06F;}
                case io.github.knaitoe.theoldesthouse.labyrinth.Truant.LAMP->{rightArm.xRot=-1.85F+net.minecraft.util.Mth.sin(age*.08F)*.03F;rightArm.yRot=-.3F;head.xRot+=.08F;}
                case io.github.knaitoe.theoldesthouse.labyrinth.Truant.PEEK->{body.zRot=.2F;head.x+=2.6F;head.y+=.7F;head.zRot=.3F;leftArm.x+=1.4F;leftArm.zRot=.2F;leftArm.xRot=-1.55F;leftArm.yRot=-.3F;rightArm.zRot=.2F;}
                case io.github.knaitoe.theoldesthouse.labyrinth.Truant.FLINCH->{leftArm.xRot=rightArm.xRot=-2.1F;leftArm.yRot=.55F;rightArm.yRot=-.55F;body.xRot-=.1F;head.xRot+=.35F;}
                // 0.4.282: both hands forward, the push; bent over an edge, looking down; reaching across his lamp, a hand out for a wrist;
                // bent over a page held in both hands; a hand up on a door frame.
                case io.github.knaitoe.theoldesthouse.labyrinth.Truant.PUSH->{leftArm.xRot=rightArm.xRot=-1.6F;leftArm.yRot=.16F;rightArm.yRot=-.16F;body.xRot+=.3F;head.xRot+=.1F;}
                case io.github.knaitoe.theoldesthouse.labyrinth.Truant.OVER->{body.xRot+=.45F;head.xRot+=.8F;leftArm.xRot=rightArm.xRot=.25F;leftArm.zRot=-.14F;rightArm.zRot=.14F;}
                case io.github.knaitoe.theoldesthouse.labyrinth.Truant.REACH->{leftArm.xRot=-1.45F;leftArm.yRot=.65F;rightArm.xRot=-1.1F;rightArm.yRot=-.12F;body.xRot+=.1F;}
                case io.github.knaitoe.theoldesthouse.labyrinth.Truant.PAGE->{rightArm.xRot=leftArm.xRot=-.95F;rightArm.yRot=-.32F;leftArm.yRot=.32F;head.xRot+=.5F;}
                case io.github.knaitoe.theoldesthouse.labyrinth.Truant.FRAME->{rightArm.xRot=-2.65F;rightArm.yRot=.2F;rightArm.zRot=.28F;leftArm.xRot=-.15F;body.yRot-=.08F;}
                default->{}
            }
            hat.copyFrom(head);
        }
        public void reaching(){leftArm.xRot=rightArm.xRot=-1.45F;leftArm.yRot=.28F;rightArm.yRot=-.28F;body.xRot+=.12F;}
        /** The killer's motion as the renderer drives it, for native proofs: phase, stride, swing and an attack in progress. */
        public void animateKiller(int phase,float walk,float amount,float age,float attack){for(var part:new ModelPart[]{head,body,leftArm,rightArm,leftLeg,rightLeg})part.getAllParts().forEach(ModelPart::resetPose);
            this.walk=walk;this.amount=amount;attackTime=attack;crouching=crouches(phase);young=false;riding=false;
            dress(LiteraryActor.KILLER,phase);
            float swing=(float)Math.cos(walk*.6662F)*amount;rightLeg.xRot=swing*1.4F;leftLeg.xRot=-swing*1.4F;rightArm.xRot=-swing;leftArm.xRot=swing;
            if(crouching){body.xRot=.5F;rightArm.xRot+=.4F;leftArm.xRot+=.4F;rightLeg.z=4.0F;leftLeg.z=4.0F;rightLeg.y=12.2F;leftLeg.y=12.2F;head.y=4.2F;body.y=3.2F;leftArm.y=5.2F;rightArm.y=5.2F;}
            killer(phase,age);}
        /** A body left where it fell: on its back (0), face down (1), slumped in a chair (2) or curled on its side (3). */
        /** Drawn by the block entity renderer, never by an entity renderer, so it resets the adult pose itself (a model is born young). */
        public void corpse(boolean crew,int variant,int stage){
            for(var part:new ModelPart[]{head,body,leftArm,rightArm,leftLeg,rightLeg})part.getAllParts().forEach(ModelPart::resetPose);
            attackTime=0;crouching=false;young=false;riding=false;dress(-1,0);hat.visible=false;gown.visible=!crew&&variant==0;hardHat.visible=crew&&variant!=2;
            switch(stage){
                case 0->{leftArm.zRot=-.42F;rightArm.zRot=.3F;rightArm.xRot=-.2F;leftLeg.zRot=-.08F;rightLeg.zRot=.1F;head.yRot=.55F;head.xRot=-.2F;}
                case 1->{rightArm.xRot=-2.9F;rightArm.zRot=.12F;leftArm.zRot=-.15F;head.yRot=-.7F;leftLeg.xRot=.12F;rightLeg.zRot=.08F;}
                case 2->{float lower=4;for(var part:new ModelPart[]{head,body,leftArm,rightArm,leftLeg,rightLeg})part.y+=lower;leftLeg.xRot=rightLeg.xRot=-1.45F;leftLeg.yRot=.12F;rightLeg.yRot=-.1F;body.xRot=.72F;head.xRot=.95F;head.zRot=.2F;head.z-=3.5F;leftArm.z-=3;rightArm.z-=3;leftArm.y+=1.5F;rightArm.y+=1.5F;leftArm.xRot=-1.05F;rightArm.xRot=-.95F;rightArm.zRot=.2F;}
                default->{leftLeg.xRot=rightLeg.xRot=-1.15F;leftLeg.zRot=.05F;body.xRot=.35F;head.xRot=.55F;leftArm.xRot=rightArm.xRot=-1.2F;leftArm.yRot=.3F;rightArm.yRot=-.3F;}
            }
        }
    }
    /** Native lying body fits the two-block casket, face up; no entity movement or respawn. */
    /** 0.4.202 (owner: "give npcs an actual sleeping animation"): a sleeper lies along the bed they are in, the way the game lays
     *  a sleeping player down: the head on the pillow at the head of the bed, the body back toward its foot, on the mattress. The
     *  pose stack is world-aligned at the actor and already scaled by its size. False when there is no bed under them. */
    /** 0.4.822: Kelly asleep in the People Lights house's own bed (its head cell, the pillow there), or on the loft's air mattress (along the way she faces). */
    public static boolean lieOnPeopleBed(net.minecraft.world.entity.LivingEntity a,PoseStack p,float scale){
        var at=a.blockPosition();var s=a.level().getBlockState(at);var B=io.github.knaitoe.theoldesthouse.labyrinth.PeopleLightsBlock.Kind.BED;var M=io.github.knaitoe.theoldesthouse.labyrinth.PeopleLightsBlock.Kind.MATTRESS;
        var kind=io.github.knaitoe.theoldesthouse.labyrinth.PeopleLightsBlock.kind(s);
        if(kind!=B&&kind!=M){at=at.below();s=a.level().getBlockState(at);kind=io.github.knaitoe.theoldesthouse.labyrinth.PeopleLightsBlock.kind(s);if(kind!=B&&kind!=M)return false;}
        var head=kind==M?net.minecraft.core.Direction.fromYRot(a.getYRot()):s.getValue(io.github.knaitoe.theoldesthouse.labyrinth.PeopleLightsBlock.FACING);
        // 0.4.830: a little further down it. Her head is turned to one side, and its corner was in the headboard, and out over the mattress's end.
        p.translate(-head.getStepX()*.15F/scale,0,-head.getStepZ()*.15F/scale);
        if(kind==M)lie(a,p,scale,at,head,io.github.knaitoe.theoldesthouse.labyrinth.PeopleLightsRest.MATTRESS);
        else lie(a,p,scale,s.getValue(io.github.knaitoe.theoldesthouse.labyrinth.PeopleLightsBlock.STAGE)==0?at:at.relative(head),head,io.github.knaitoe.theoldesthouse.labyrinth.PeopleLightsRest.BED);
        return true;
    }
    public static boolean lieInBed(net.minecraft.world.entity.LivingEntity a,PoseStack p,float scale){
        var at=a.blockPosition();var s=a.level().getBlockState(at);
        if(!(s.getBlock() instanceof net.minecraft.world.level.block.BedBlock)){at=at.below();s=a.level().getBlockState(at);if(!(s.getBlock() instanceof net.minecraft.world.level.block.BedBlock))return false;}
        var head=s.getValue(net.minecraft.world.level.block.BedBlock.FACING);
        var pillow=s.getValue(net.minecraft.world.level.block.BedBlock.PART)==net.minecraft.world.level.block.state.properties.BedPart.HEAD?at:at.relative(head);
        lie(a,p,scale,pillow,head,.5625);
        return true;
    }
    /** 0.4.527: one of the Pell house's people asleep along the bed or mattress under them (PellThing.lieHeight): Tilly in Nessa's bed,
     *  Callum on his mattress in the circle. False when there is none. */
    public static boolean lieOnPell(net.minecraft.world.entity.LivingEntity a,PoseStack p,float scale){
        var at=a.blockPosition();var s=a.level().getBlockState(at);int top=io.github.knaitoe.theoldesthouse.labyrinth.PellThing.lieHeight(s);
        if(top<0){at=at.below();s=a.level().getBlockState(at);top=io.github.knaitoe.theoldesthouse.labyrinth.PellThing.lieHeight(s);if(top<0)return false;}
        lie(a,p,scale,io.github.knaitoe.theoldesthouse.labyrinth.PellThing.pillow(at,s),s.getValue(io.github.knaitoe.theoldesthouse.labyrinth.PellThing.FACING).getOpposite(),top/16.0);
        return true;
    }
    /** 0.4.540: Nessa laid along the freezer she is in, on her back, her head at its lock end (half 0), on its floor three up. */
    public static boolean lieInFreezer(net.minecraft.world.entity.LivingEntity a,PoseStack p,float scale){
        var at=a.blockPosition();var s=a.level().getBlockState(at);
        if(!io.github.knaitoe.theoldesthouse.labyrinth.PellThing.is(s,io.github.knaitoe.theoldesthouse.labyrinth.PellThing.Kind.FREEZER)&&!io.github.knaitoe.theoldesthouse.labyrinth.PellThing.is(s,io.github.knaitoe.theoldesthouse.labyrinth.PellThing.Kind.FREEZER_OPEN))return false;
        var f=s.getValue(io.github.knaitoe.theoldesthouse.labyrinth.PellThing.FACING);
        var lock=(s.getValue(io.github.knaitoe.theoldesthouse.labyrinth.PellThing.STAGE)&1)==0?at:at.relative(f.getClockWise());
        lie(a,p,scale,lock,f.getClockWise(),3/16.0);
        return true;
    }
    /** 0.4.663: one of the long room's three laid along the ward cot under them, their head on its pillow at the wall, on its mattress nine up. */
    public static boolean lieOnNotYet(net.minecraft.world.entity.LivingEntity a,PoseStack p,float scale){
        var at=a.blockPosition();var s=a.level().getBlockState(at);
        if(!io.github.knaitoe.theoldesthouse.labyrinth.NotYetBlock.is(s,io.github.knaitoe.theoldesthouse.labyrinth.NotYetBlock.Kind.COT)){at=at.below();s=a.level().getBlockState(at);if(!io.github.knaitoe.theoldesthouse.labyrinth.NotYetBlock.is(s,io.github.knaitoe.theoldesthouse.labyrinth.NotYetBlock.Kind.COT))return false;}
        lie(a,p,scale,at,s.getValue(io.github.knaitoe.theoldesthouse.labyrinth.NotYetBlock.FACING).getOpposite(),9/16.0);
        return true;
    }
    /** 0.4.702: the reader's parents in The list, each along their side of the bed, the head on the pillow at the headboard, on the
     * comforter eight up. */
    public static boolean lieOnTheList(net.minecraft.world.entity.LivingEntity a,PoseStack p,float scale){
        var at=a.blockPosition();var s=a.level().getBlockState(at);
        if(!io.github.knaitoe.theoldesthouse.labyrinth.TheListBlock.is(s,io.github.knaitoe.theoldesthouse.labyrinth.TheListBlock.Kind.BED)){at=at.below();s=a.level().getBlockState(at);if(!io.github.knaitoe.theoldesthouse.labyrinth.TheListBlock.is(s,io.github.knaitoe.theoldesthouse.labyrinth.TheListBlock.Kind.BED))return false;}
        lie(a,p,scale,at,s.getValue(io.github.knaitoe.theoldesthouse.labyrinth.TheListBlock.FACING).getOpposite(),8/16.0);
        return true;
    }
    /** 0.4.754: the daughter in the cold room's iron bed, on her back, her head on the pillow at the east wall, on the mattress ten up. */
    public static boolean lieOnColdBed(net.minecraft.world.entity.LivingEntity a,PoseStack p,float scale){
        var at=a.blockPosition();var s=a.level().getBlockState(at);
        if(!io.github.knaitoe.theoldesthouse.labyrinth.ColdBlock.is(s,io.github.knaitoe.theoldesthouse.labyrinth.ColdBlock.Kind.BED)){at=at.below();s=a.level().getBlockState(at);if(!io.github.knaitoe.theoldesthouse.labyrinth.ColdBlock.is(s,io.github.knaitoe.theoldesthouse.labyrinth.ColdBlock.Kind.BED))return false;}
        lie(a,p,scale,at,s.getValue(io.github.knaitoe.theoldesthouse.labyrinth.ColdBlock.FACING).getOpposite(),(s.getValue(io.github.knaitoe.theoldesthouse.labyrinth.ColdBlock.STAGE)>=2?13:10)/16.0);
        return true;
    }
    /** The body laid along a bed whose pillow is in this cell and whose head is this way, its top this high above the cell's floor. */
    private static void lie(net.minecraft.world.entity.LivingEntity a,PoseStack p,float scale,net.minecraft.core.BlockPos pillow,net.minecraft.core.Direction head,double top){
        float reach=a.getEyeHeight(net.minecraft.world.entity.Pose.STANDING)-.1F*scale;
        double x=pillow.getX()+.5-head.getStepX()*reach-a.getX(),y=pillow.getY()+top+.125*scale-a.getY(),z=pillow.getZ()+.5-head.getStepZ()*reach-a.getZ();
        p.translate(x/scale,y/scale,z/scale);
        p.mulPose(Axis.YP.rotationDegrees(switch(head){case SOUTH->90F;case WEST->0F;case NORTH->270F;default->180F;}));
        p.mulPose(Axis.ZP.rotationDegrees(90F));p.mulPose(Axis.YP.rotationDegrees(270F));
    }
    public static void bedPose(PoseStack p,float scale){p.translate(0,.5625/scale+.25,-.35);p.mulPose(Axis.XP.rotationDegrees(90));}
    /**
     * 0.4.587 (owner: "she's also slightly edging outside of the coffin"): she lay seven pixels up, so her face stood more than two
     * pixels over the coffin's rim. Her back is on the bed now (three pixels up, and her body 1.7 deep at this size), her face under
     * the rim, her feet .15 short of the foot board and her head as far short of the head board.
     */
    public static void coffinPose(PoseStack p){p.translate(0,.29375,-.35);p.mulPose(Axis.XP.rotationDegrees(90));p.scale(.85F,.85F,.85F);}
    static void crutches(CastModel model,ModelPart pole,PoseStack p,MultiBufferSource out,int light){for(var arm:new ModelPart[]{model.leftArm,model.rightArm}){p.pushPose();arm.translateAndRotate(p);p.translate(0,.32,0);pole.render(p,out.getBuffer(RenderType.entityCutoutNoCull(ResourceLocation.withDefaultNamespace("textures/block/spruce_log.png"))),light,net.minecraft.client.renderer.texture.OverlayTexture.NO_OVERLAY);p.popPose();}}
    /**
     * 0.4.220: Brad's helmet lamp, lit. The model is drawn again through the lamp's glow mask (black everywhere but the glass),
     * full bright and added over him: white while the draft blows, amber when it is about to die.
     */
    private static final class BradLampLayer extends net.minecraft.client.renderer.entity.layers.RenderLayer<LiteraryActor,CastModel>{
        BradLampLayer(CastRenderer parent){super(parent);}
        @Override public void render(PoseStack p,MultiBufferSource out,int light,LiteraryActor a,float walk,float amount,float partial,float age,float yaw,float pitch){
            int lit=a.phase()-io.github.knaitoe.theoldesthouse.labyrinth.PittGame.BRAD_PHASE;if(a.role()!=LiteraryActor.STRANGER||lit<1||lit>2)return;
            getParentModel().renderToBuffer(p,out.getBuffer(RenderType.eyes(texture("pitt_brad_lamp"))),LightTexture.FULL_BRIGHT,net.minecraft.client.renderer.texture.OverlayTexture.NO_OVERLAY,lit==1?0xFFFFFFFF:0xFFFFB040);
        }
    }
    /**
     * 0.4.499, the Hollow's witch: her hat, on her head whatever she is doing, and her broom under her while she flies. Their boxes
     * and where each starts on their sheet are the numbers tools/draw_calder_specters_art.py draws them from.
     */
    private static final class WitchLayer extends net.minecraft.client.renderer.entity.layers.RenderLayer<LiteraryActor,CastModel>{
        static final ResourceLocation THINGS=texture("hollow_witch_things");
        private final ModelPart hat,broom;
        WitchLayer(CastRenderer parent,EntityRendererProvider.Context c){super(parent);var root=c.bakeLayer(WITCH);hat=root.getChild("hat");broom=root.getChild("broom");}
        static LayerDefinition layer(){
            var mesh=new MeshDefinition();
            // On the head: a brim, and a crown in three that leans back at its tip.
            mesh.getRoot().addOrReplaceChild("hat",CubeListBuilder.create().texOffs(0,0).addBox(-5,-9,-5,10,1,10).texOffs(0,11).addBox(-3,-12,-3,6,3,6).texOffs(24,11).addBox(-2,-15,-2,4,3,4).texOffs(40,11).addBox(-1,-18,0,2,3,2),PartPose.ZERO);
            // Under her hips, as she leans: the stick out ahead of her and behind, and the bristles at its back.
            mesh.getRoot().addOrReplaceChild("broom",CubeListBuilder.create().texOffs(0,20).addBox(-.5F,12.6F,-11,1,1,26).texOffs(0,47).addBox(-2.5F,10.6F,15,5,5,7),PartPose.ZERO);
            return LayerDefinition.create(mesh,64,64);
        }
        static void draw(CastModel model,ModelPart hat,ModelPart broom,boolean flying,PoseStack p,MultiBufferSource out,int light){
            var buffer=out.getBuffer(RenderType.entityCutoutNoCull(THINGS));
            p.pushPose();model.head.translateAndRotate(p);hat.render(p,buffer,light,net.minecraft.client.renderer.texture.OverlayTexture.NO_OVERLAY);p.popPose();
            if(flying)broom.render(p,buffer,light,net.minecraft.client.renderer.texture.OverlayTexture.NO_OVERLAY);
        }
        @Override public void render(PoseStack p,MultiBufferSource out,int light,LiteraryActor a,float walk,float amount,float partial,float age,float yaw,float pitch){
            if(a.role()!=LiteraryActor.STRANGER||a.phase()!=BikeNightSpecters.WITCH||a.isInvisible())return;
            draw(getParentModel(),hat,broom,a.gesture()==BikeNightSpecters.FLY,p,out,light);
        }
    }
    /**
     * The witch as the game draws her, for the proof's page: the cast's own model in her skin, astride or standing, with her hat and
     * her broom. The pose stack is the model's own space (y down, sixteenths of a block).
     */
    public static void drawWitch(PoseStack p,MultiBufferSource out,int light,boolean flying,float age){
        var models=Minecraft.getInstance().getEntityModels();var model=new CastModel(models.bakeLayer(CAST));var things=models.bakeLayer(WITCH);
        model.young=false;model.dress(LiteraryActor.STRANGER,BikeNightSpecters.WITCH);
        if(flying)model.astride(age);
        model.renderToBuffer(p,out.getBuffer(RenderType.entityCutoutNoCull(skin(LiteraryActor.STRANGER,BikeNightSpecters.WITCH))),light,net.minecraft.client.renderer.texture.OverlayTexture.NO_OVERLAY,-1);
        WitchLayer.draw(model,things.getChild("hat"),things.getChild("broom"),flying,p,out,light);
    }
    /**
     * 0.4.501, the Hollow's werewolf: his muzzle with its nose and his two ears, on his head; and his tail, from the foot of his
     * back. Their boxes and where each starts on their sheet are the numbers tools/draw_calder_specters_art.py draws them from.
     */
    private static final class WolfLayer extends net.minecraft.client.renderer.entity.layers.RenderLayer<LiteraryActor,CastModel>{
        static final ResourceLocation THINGS=texture("hollow_wolf_things");
        private final ModelPart face,tail;
        WolfLayer(CastRenderer parent,EntityRendererProvider.Context c){super(parent);var root=c.bakeLayer(WOLF);face=root.getChild("face");tail=root.getChild("tail");}
        static LayerDefinition layer(){
            var mesh=new MeshDefinition();
            mesh.getRoot().addOrReplaceChild("face",CubeListBuilder.create().texOffs(0,0).addBox(-2,-4,-7,4,3,3).texOffs(14,0).addBox(-1,-4.4F,-7.6F,2,1,1).texOffs(22,0).addBox(-4,-11,-1,2,3,2).texOffs(22,0).mirror().addBox(2,-11,-1,2,3,2),PartPose.ZERO);
            // On along the line of his back from where his legs begin, lifted a little.
            mesh.getRoot().addOrReplaceChild("tail",CubeListBuilder.create().texOffs(0,8).addBox(-1.5F,0,-1.5F,3,9,3),PartPose.offsetAndRotation(0,11.5F,1.5F,.4F,0,0));
            return LayerDefinition.create(mesh,64,32);
        }
        static void draw(CastModel model,ModelPart face,ModelPart tail,PoseStack p,MultiBufferSource out,int light){
            var buffer=out.getBuffer(RenderType.entityCutoutNoCull(THINGS));
            p.pushPose();model.head.translateAndRotate(p);face.render(p,buffer,light,net.minecraft.client.renderer.texture.OverlayTexture.NO_OVERLAY);p.popPose();
            p.pushPose();model.body.translateAndRotate(p);tail.render(p,buffer,light,net.minecraft.client.renderer.texture.OverlayTexture.NO_OVERLAY);p.popPose();
        }
        @Override public void render(PoseStack p,MultiBufferSource out,int light,LiteraryActor a,float walk,float amount,float partial,float age,float yaw,float pitch){
            if(a.role()!=LiteraryActor.STRANGER||a.phase()!=BikeNightSpecters.WOLF||a.isInvisible())return;
            draw(getParentModel(),face,tail,p,out,light);
        }
    }
    /**
     * 0.4.502, the Hollow's headless rider's horse, under him: a barrel, the stump of a neck, a tail, a saddle on its cloth, and
     * four legs that go in pairs. Its boxes and where each starts on its sheet are the numbers
     * tools/draw_calder_specters_art.py draws them from.
     */
    private static final class RiderLayer extends net.minecraft.client.renderer.entity.layers.RenderLayer<LiteraryActor,CastModel>{
        static final ResourceLocation HORSE_SHEET=texture("hollow_horse");
        private final ModelPart horse;
        RiderLayer(CastRenderer parent,EntityRendererProvider.Context c){super(parent);horse=c.bakeLayer(HORSE);}
        static LayerDefinition layer(){
            var mesh=new MeshDefinition();var root=mesh.getRoot();
            // Its back is thirteen pixels up; it stands on legs twelve long.
            var barrel=root.addOrReplaceChild("barrel",CubeListBuilder.create().texOffs(0,0).addBox(-5,-10,-11,10,10,22).texOffs(0,48).addBox(-5,-11,-4,10,1,8),PartPose.offset(0,12,0));
            barrel.addOrReplaceChild("neck",CubeListBuilder.create().texOffs(16,32).addBox(-2,-9,-3,4,9,6),PartPose.offsetAndRotation(0,-7,-9,.6F,0,0));
            barrel.addOrReplaceChild("tail",CubeListBuilder.create().texOffs(36,32).addBox(-1.5F,0,0,3,12,3),PartPose.offsetAndRotation(0,-9,11,.5F,0,0));
            for(var leg:new String[]{"front_left","front_right","back_left","back_right"})
                root.addOrReplaceChild(leg,CubeListBuilder.create().texOffs(0,32).addBox(-2,0,-2,4,12,4),PartPose.offset(leg.endsWith("left")?3:-3,12,leg.startsWith("front")?-8:8));
            return LayerDefinition.create(mesh,64,64);
        }
        static void draw(ModelPart horse,float age,PoseStack p,MultiBufferSource out,int light){
            float beat=net.minecraft.util.Mth.sin(age*.8F),swing=beat*.85F;
            var barrel=horse.getChild("barrel");barrel.y=12-beat*.6F;barrel.xRot=-beat*.05F;barrel.getChild("tail").xRot=.9F+beat*.2F;
            horse.getChild("front_left").xRot=horse.getChild("front_right").xRot=-.3F+swing;horse.getChild("back_left").xRot=horse.getChild("back_right").xRot=.3F-swing;
            for(var leg:new String[]{"front_left","front_right","back_left","back_right"})horse.getChild(leg).y=12-beat*.6F;
            horse.render(p,out.getBuffer(RenderType.entityCutoutNoCull(HORSE_SHEET)),light,net.minecraft.client.renderer.texture.OverlayTexture.NO_OVERLAY);
        }
        @Override public void render(PoseStack p,MultiBufferSource out,int light,LiteraryActor a,float walk,float amount,float partial,float age,float yaw,float pitch){
            if(a.role()!=LiteraryActor.STRANGER||a.phase()!=BikeNightSpecters.RIDER||a.isInvisible())return;
            draw(horse,age,p,out,light);
        }
    }
    /** The headless rider on his horse as the game draws them, for the proof's page. */
    public static void drawRider(PoseStack p,MultiBufferSource out,int light,float age){
        var models=Minecraft.getInstance().getEntityModels();var model=new CastModel(models.bakeLayer(CAST));
        model.young=false;model.dress(LiteraryActor.STRANGER,BikeNightSpecters.RIDER);model.head.visible=false;model.hat.visible=false;model.mounted(age);
        model.renderToBuffer(p,out.getBuffer(RenderType.entityCutoutNoCull(skin(LiteraryActor.STRANGER,BikeNightSpecters.RIDER))),light,net.minecraft.client.renderer.texture.OverlayTexture.NO_OVERLAY,-1);
        RiderLayer.draw(models.bakeLayer(HORSE),age,p,out,light);
    }
    /** The werewolf as the game draws him, for the proof's page: running, gathered, or in the air. */
    public static void drawWolf(PoseStack p,MultiBufferSource out,int light,int gesture,float age){
        var models=Minecraft.getInstance().getEntityModels();var model=new CastModel(models.bakeLayer(CAST));var things=models.bakeLayer(WOLF);
        model.young=false;model.dress(LiteraryActor.STRANGER,BikeNightSpecters.WOLF);model.onFour(gesture,age);
        model.renderToBuffer(p,out.getBuffer(RenderType.entityCutoutNoCull(skin(LiteraryActor.STRANGER,BikeNightSpecters.WOLF))),light,net.minecraft.client.renderer.texture.OverlayTexture.NO_OVERLAY,-1);
        WolfLayer.draw(model,things.getChild("face"),things.getChild("tail"),p,out,light);
    }
    /** What jumps out in the Hollow as the game draws it, for the proof's page: the cast's own model in the ghoul's skin or the goblin's, waiting or out with its arms up. */
    public static void drawPop(PoseStack p,MultiBufferSource out,int light,int phase,boolean up,float age){
        var model=new CastModel(Minecraft.getInstance().getEntityModels().bakeLayer(CAST));
        model.young=false;model.dress(LiteraryActor.STRANGER,phase);if(up)model.popped(phase,age);
        model.renderToBuffer(p,out.getBuffer(RenderType.entityCutoutNoCull(skin(LiteraryActor.STRANGER,phase))),light,net.minecraft.client.renderer.texture.OverlayTexture.NO_OVERLAY,-1);
    }
    /**
     * 0.4.519, somebody on a bike as the game draws them, for the proof's page: the bike's look and one of the cast in their skin and
     * at their size, hips on its saddle (in blocks), posed by BikeRiderPose with its cranks at that angle. The pose is at the road under
     * the bike's middle, in blocks, y up; the bike and its rider face yaw.
     */
    public static void drawRider(PoseStack p,MultiBufferSource out,int light,int phase,float size,BikeLook look,double saddle,float yaw,float crank){
        look.draw(p,out.getBuffer(Sheets.cutoutBlockSheet()),yaw,0,0,0,crank,light,false);
        var model=new CastModel(Minecraft.getInstance().getEntityModels().bakeLayer(CAST));
        model.young=false;model.dress(LiteraryActor.STRANGER,phase);
        float feet=(float)(saddle-RiddenBike.CAST_HIPS*size);
        BikeRiderPose.pose(model,size,feet*16,look.axleX(),look.axleY(),crank);
        p.pushPose();p.translate(0,feet,0);p.scale(size,size,size);p.mulPose(Axis.YP.rotationDegrees(180-yaw));p.scale(-1,-1,1);p.translate(0,-1.501F,0);
        model.renderToBuffer(p,out.getBuffer(RenderType.entityCutoutNoCull(skin(LiteraryActor.STRANGER,phase))),light,net.minecraft.client.renderer.texture.OverlayTexture.NO_OVERLAY,-1);
        p.popPose();
    }
    /** One of the Hollow's ghosts as the game draws it, for the proof's page: the cast's own model in its skin, adrift, half there. */
    public static void drawGhost(PoseStack p,MultiBufferSource out,int light,int which,float age){
        var model=new CastModel(Minecraft.getInstance().getEntityModels().bakeLayer(CAST));int phase=BikeNightSpecters.GHOST+which;
        model.young=false;model.dress(LiteraryActor.STRANGER,phase);model.adrift(age);
        int alpha=Math.round(255*(1-BikeNightSpecters.GHOST_FADE/100F));
        model.renderToBuffer(p,out.getBuffer(RenderType.entityTranslucent(skin(LiteraryActor.STRANGER,phase))),light,net.minecraft.client.renderer.texture.OverlayTexture.NO_OVERLAY,alpha<<24|0xffffff);
    }
    private static final class CrutchLayer extends net.minecraft.client.renderer.entity.layers.RenderLayer<LiteraryActor,CastModel>{
        private final ModelPart pole;
        CrutchLayer(CastRenderer parent,EntityRendererProvider.Context c){super(parent);pole=c.bakeLayer(CRUTCH).getChild("pole");}
        static LayerDefinition layer(){var mesh=new MeshDefinition();mesh.getRoot().addOrReplaceChild("pole",CubeListBuilder.create().texOffs(0,0).addBox(-.7F,-1,-1,1.4F,22,1.4F).texOffs(0,0).addBox(-2,-1,-1,4,1.4F,1.4F),PartPose.ZERO);return LayerDefinition.create(mesh,16,16);}
        @Override public void render(PoseStack p,MultiBufferSource out,int light,LiteraryActor a,float walk,float amount,float partial,float age,float yaw,float pitch){if(a.role()!=LiteraryActor.FATHER||a.phase()!=4)return;crutches(getParentModel(),pole,p,out,light);}
    }
    /** The carcass he hauls off by a hind leg (0.4.120), drawn behind his left hand. */
    /** 0.4.251: the window cleaner's bucket and brush; nobody else in the cast carries what is in their hands. */
    /**
     * 0.4.775 and 0.4.789: one of Lowry's people laid down for their gesture (labyrinth.LowryPeople), the pose stack the actor's own, its
     * feet at the origin and turned to its facing: face down on the floor (DOWN, the watch); on the back, the head away from the facing
     * (FLOOR, CUT, DRAGGED, PINNED, and BORNE, held up between two); on the side across two seats, the seated body turned over onto its
     * left side and raised onto the seats (ACROSS, and 0.4.792 asleep there, BUNK); and (0.4.792) asleep on the floor, turned over the same
     * way and raised only so far that the lower arm, up under the head, is half in the floor (SLEEP).
     */
    /** How far one asleep on the floor on their side is raised, in blocks, to the middle of the body. */
    static final double SLEEP_UP=.32;
    public static void lowryLaid(PoseStack p,int gesture){
        if(gesture==io.github.knaitoe.theoldesthouse.labyrinth.LowryPeople.DOWN){p.mulPose(Axis.XP.rotationDegrees(-90));p.translate(0,-1,.16);return;}
        if(io.github.knaitoe.theoldesthouse.labyrinth.LowryPeople.lying(gesture)||gesture==io.github.knaitoe.theoldesthouse.labyrinth.LowryPeople.BORNE){p.mulPose(Axis.XP.rotationDegrees(90));p.translate(0,-1,-.14);return;}
        if(gesture==io.github.knaitoe.theoldesthouse.labyrinth.LowryPeople.ACROSS||gesture==io.github.knaitoe.theoldesthouse.labyrinth.LowryPeople.BUNK){p.mulPose(Axis.ZP.rotationDegrees(90));p.translate(.68,-1,0);return;}
        if(gesture==io.github.knaitoe.theoldesthouse.labyrinth.LowryPeople.SLEEP){p.mulPose(Axis.ZP.rotationDegrees(90));p.translate(SLEEP_UP,-1,0);}
    }
    private static final class CleanerKit extends net.minecraft.client.renderer.entity.layers.ItemInHandLayer<LiteraryActor,CastModel>{
        private final net.minecraft.client.renderer.ItemInHandRenderer hands;
        CleanerKit(CastRenderer parent,EntityRendererProvider.Context c){super(parent,c.getItemInHandRenderer());hands=c.getItemInHandRenderer();}
        /** 0.4.532: on the telephone, the receiver in June's bent hand is drawn at her ear (CastModel.receiver), as it is, at its own size. */
        @Override protected void renderArmWithItem(net.minecraft.world.entity.LivingEntity e,net.minecraft.world.item.ItemStack s,net.minecraft.world.item.ItemDisplayContext ctx,net.minecraft.world.entity.HumanoidArm arm,PoseStack p,MultiBufferSource out,int light){
            // 0.4.609: Vera's hands are on the pin while she pricks a hand; what she holds (the key Rae brought her) is in her pocket for it.
            if(e instanceof LiteraryActor a&&io.github.knaitoe.theoldesthouse.labyrinth.LodgingPeople.is(a)&&a.gesture()==io.github.knaitoe.theoldesthouse.labyrinth.LodgingPeople.PIN)return;
            // 0.4.607: Daniel, strapped, holds what he is given down against the frame, along his leg, not out at the room.
            if(e instanceof LiteraryActor a&&io.github.knaitoe.theoldesthouse.labyrinth.LodgingPeople.is(a)&&strapped(a.gesture())&&!s.isEmpty()){
                p.pushPose();getParentModel().translateToHand(arm,p);heldDown(p,arm==net.minecraft.world.entity.HumanoidArm.LEFT);hands.renderItem(e,s,ctx,arm==net.minecraft.world.entity.HumanoidArm.LEFT,p,out,light);p.popPose();return;}
            // 0.4.707: Amber's page, up at the end of her arm and flat across it, so its face is to the glass and the street.
            if(e instanceof LiteraryActor a&&arm==net.minecraft.world.entity.HumanoidArm.RIGHT&&io.github.knaitoe.theoldesthouse.labyrinth.TheListPeople.pageUp(a)){
                p.pushPose();getParentModel().translateToHand(arm,p);page(p,out,light);p.popPose();return;}
            if(arm!=net.minecraft.world.entity.HumanoidArm.RIGHT||!getParentModel().onPhone()){super.renderArmWithItem(e,s,ctx,arm,p,out,light);return;}
            if(s.isEmpty())return;
            p.pushPose();getParentModel().receiver(p);hands.renderItem(e,s,net.minecraft.world.item.ItemDisplayContext.NONE,false,p,out,light);p.popPose();
        }
        @Override public void render(PoseStack p,MultiBufferSource out,int light,LiteraryActor a,float walk,float amount,float partial,float age,float yaw,float pitch){if(a.role()==LiteraryActor.STRANGER&&(a.phase()==io.github.knaitoe.theoldesthouse.labyrinth.WindowCleaner.CLEANER||io.github.knaitoe.theoldesthouse.labyrinth.Drawing.cast(a.phase())||io.github.knaitoe.theoldesthouse.labyrinth.CalderPeople.carries(a.phase())||io.github.knaitoe.theoldesthouse.labyrinth.PellPeople.carries(a.phase())||io.github.knaitoe.theoldesthouse.labyrinth.LodgingPeople.cast(a.phase())||io.github.knaitoe.theoldesthouse.labyrinth.TheListPeople.carries(a.phase())||io.github.knaitoe.theoldesthouse.labyrinth.TheListSearch.cast(a.phase())||io.github.knaitoe.theoldesthouse.labyrinth.LowryPeople.cast(a.phase())))super.render(p,out,light,a,walk,amount,partial,age,yaw,pitch);}
    }
    /** 0.4.707: the page Amber holds up (drawn by tools/draw_the_list_art.py). */
    private static final ResourceLocation PAGE=ResourceLocation.fromNamespaceAndPath(TheOldestHouse.MOD_ID,"textures/entity/the_list/page.png");
    /** 0.4.707: from the right hand of an arm held straight out (after translateToHand), a notebook page held by its lower edge, flat
     * across the arm so its face is the way the arm points: vanilla's hand set-up, on past the fist, and up by most of the page. Its
     * writing reads left to right from in front of it. */
    public static void page(PoseStack p,MultiBufferSource out,int light){
        p.pushPose();p.mulPose(Axis.XP.rotationDegrees(-90));p.mulPose(Axis.YP.rotationDegrees(180));p.translate(1/16F,.22F,-.74F);
        var vc=out.getBuffer(RenderType.entityCutoutNoCull(PAGE));
        for(int i=0;i<4;i++)vc.addVertex(p.last(),i==0||i==3?-.25F:.25F,i<2?-.25F:.25F,0).setColor(-1).setUv(i==0||i==3?1:0,i<2?1:0).setOverlay(net.minecraft.client.renderer.texture.OverlayTexture.NO_OVERLAY).setLight(light).setNormal(p.last(),0,0,1);
        p.popPose();
    }
    static boolean strapped(int gesture){return gesture==io.github.knaitoe.theoldesthouse.labyrinth.LodgingPeople.HELD||gesture==io.github.knaitoe.theoldesthouse.labyrinth.LodgingPeople.STRAIN;}
    /** 0.4.607: from a hanging hand, a held thing turned to hang down along the leg (vanilla's hand set-up, then a quarter turn back). */
    public static void heldDown(PoseStack p,boolean left){p.mulPose(Axis.XP.rotationDegrees(-90));p.mulPose(Axis.YP.rotationDegrees(180));p.translate((left?-1:1)/16F,.125F,-.625F);p.mulPose(Axis.XP.rotationDegrees(-78));}
    /** 0.4.253: Kelly's wheelchair, the same model as the empty chair block, drawn under her while she sits in it, turned with her. */
    private static final class WheelchairLayer extends net.minecraft.client.renderer.entity.layers.RenderLayer<LiteraryActor,CastModel>{
        WheelchairLayer(CastRenderer parent){super(parent);}
        @Override public void render(PoseStack p,MultiBufferSource out,int light,LiteraryActor a,float walk,float amount,float partial,float age,float yaw,float pitch){
            if(a.role()!=LiteraryActor.STRANGER||!io.github.knaitoe.theoldesthouse.labyrinth.PeopleLights.inChair(a.phase()))return;
            p.pushPose();p.translate(0,1.501,0);p.scale(-1,-1,1);p.translate(-.5,0,-.5);
            Minecraft.getInstance().getBlockRenderer().renderSingleBlock(io.github.knaitoe.theoldesthouse.labyrinth.PeopleLightsBlock.of(io.github.knaitoe.theoldesthouse.labyrinth.PeopleLightsBlock.Kind.CHAIR,Direction.NORTH),p,out,light,net.minecraft.client.renderer.texture.OverlayTexture.NO_OVERLAY);
            p.popPose();
        }
    }
    private static final class HaulLayer extends net.minecraft.client.renderer.entity.layers.RenderLayer<LiteraryActor,CastModel>{
        private final ElkModel elk;
        HaulLayer(CastRenderer parent,EntityRendererProvider.Context c){super(parent);elk=new ElkModel(c.bakeLayer(ELK));}
        @Override public void render(PoseStack p,MultiBufferSource out,int light,LiteraryActor a,float walk,float amount,float partial,float age,float yaw,float pitch){
            if(a.role()!=LiteraryActor.KILLER||a.phase()!=ElkHunt.HAUL)return;haul(elk,p,out,light,walk);}
    }
    /** From a cast layer's model space: a carcass on its side behind the left hand, head away, swaying as it drags. */
    public static void haul(ElkModel elk,PoseStack p,MultiBufferSource out,int light,float walk){
        p.pushPose();p.translate(0,1.501,0);p.scale(-1,-1,1);
        p.translate(-.3,0,1.55);p.mulPose(Axis.YP.rotationDegrees((float)Math.sin(walk*.4F)*5));p.scale(.85F,.85F,.85F);p.translate(-.5,0,-.5);
        ModelRenderer.carcassPose(p,Direction.NORTH,0,1);elk.dead(1,11L);
        elk.renderToBuffer(p,out.getBuffer(RenderType.entityCutoutNoCull(texture("elk_carcass"))),light,net.minecraft.client.renderer.texture.OverlayTexture.NO_OVERLAY,0xffffffff);p.popPose();
    }
    private static final class CastRenderer extends MobRenderer<LiteraryActor,CastModel>{private final ModelPart eyes;private final PlainFigureModel.Renderer plain;private final GhostsCastModel.Renderer ghosts;private final GhostsPropRenderer ghostsProps;private final BorrascaNativeArt.CastRenderer borrasca;private final UncannyActorRenderer uncanny;private final HouseHumanRenderers.ActorRenderer harrigan;private final DareRenderers.Kid dareKid;private final LookoutRenderers.Whistler whistler;private final LookoutRenderers.Double lookoutDouble;private final SecondPersonRenderers.Resident resident;private final LodgingRenderers.DoubleRenderer lodgingDouble;private final KingKnightRenderer knight;CastRenderer(EntityRendererProvider.Context c){super(c,new CastModel(c.bakeLayer(CAST)),.2F);knight=new KingKnightRenderer(c);lodgingDouble=new LodgingRenderers.DoubleRenderer(c);dareKid=new DareRenderers.Kid(c);whistler=new LookoutRenderers.Whistler(c);lookoutDouble=new LookoutRenderers.Double(c);resident=new SecondPersonRenderers.Resident(c);eyes=c.bakeLayer(CAST).getChild("herd_eyes");plain=new PlainFigureModel.Renderer(c);ghosts=new GhostsCastModel.Renderer(c);ghostsProps=new GhostsPropRenderer(c);borrasca=new BorrascaNativeArt.CastRenderer(c);harrigan=new HouseHumanRenderers.ActorRenderer(c);uncanny=new UncannyActorRenderer(c);addLayer(new CrutchLayer(this,c));addLayer(new WitchLayer(this,c));addLayer(new WolfLayer(this,c));addLayer(new RiderLayer(this,c));addLayer(new BradLampLayer(this));addLayer(new HaulLayer(this,c));addLayer(new CleanerKit(this,c));addLayer(new WheelchairLayer(this));addLayer(new PellHair.Layer(this,c));addLayer(new PellFaces.Layer(this));addLayer(new TheListMarks.Wound(this));addLayer(new GoodNightDead.Layer(this));}@Override public void render(LiteraryActor a,float yaw,float partial,PoseStack p,MultiBufferSource out,int light){if(a.shape()&&!StairShapes.drawing()){StairShapes.draw(a,partial,out,buffers->render(a,yaw,partial,p,buffers,LightTexture.FULL_BRIGHT));return;}if(a.role()==LiteraryActor.STAND_IN){StairStandIns.render(a,partial,p,out,light);return;}if(a.role()==LiteraryActor.TETHER_SUIT){TetherSuitRenderer.render(a,partial,p,out,light);return;}if(a.role()==LiteraryActor.WHISTLER){whistler.render(a,yaw,partial,p,out,light);return;}if(a.role()==LiteraryActor.LOOKOUT_DOUBLE||io.github.knaitoe.theoldesthouse.labyrinth.Fallow.viewersFace(a)){lookoutDouble.render(a,yaw,partial,p,out,light);return;}if(a.role()==LiteraryActor.SP_RESIDENT){resident.render(a,yaw,partial,p,out,light);return;}if(a.role()==LiteraryActor.LODGING_DOUBLE){lodgingDouble.render(a,yaw,partial,p,out,light);return;}if(a.role()==LiteraryActor.STRANGER&&a.phase()==io.github.knaitoe.theoldesthouse.labyrinth.KingForest.KNIGHT){knight.render(a,partial,p,out,light);return;}if(LiteraryActor.dareKid(a.role())){dareKid.render(a,yaw,partial,p,out,light);return;}if((UncannyStories.role(a.role())||a.role()==LiteraryActor.ROAD_WOMAN)){uncanny.render(a,yaw,partial,p,out,light);return;}if(PlainFigureModel.matches(a.role(),a.phase())){plain.render(a,yaw,partial,p,out,light);return;}if(a.role()==LiteraryActor.HARRIGAN||a.role()==LiteraryActor.HARRIGAN_MOURNER){harrigan.render(a,yaw,partial,p,out,light);return;}if(a.role()>=LiteraryActor.BORRASCA_KYLE&&a.role()<=LiteraryActor.BORRASCA_PRESCOTT){borrasca.render(a,yaw,partial,p,out,light);return;}if(a.role()>=LiteraryActor.GHOST_PLAYHOUSE&&a.role()<=LiteraryActor.GHOST_DRAWER){ghostsProps.render(a,yaw,partial,p,out,light);return;}if(a.role()>=LiteraryActor.GHOST_MARJORIE&&a.role()<=LiteraryActor.GHOST_PRIEST){ghosts.render(a,yaw,partial,p,out,light);return;}if(a.role()==LiteraryActor.RED_FIGURE&&a.phase()==3){p.pushPose();p.translate(0,1.45,0);p.mulPose(Axis.YP.rotationDegrees(-yaw));eyes.render(p,out.getBuffer(RenderType.eyes(texture("herd_eyes"))),LightTexture.FULL_BRIGHT,net.minecraft.client.renderer.texture.OverlayTexture.NO_OVERLAY);p.popPose();return;}if(io.github.knaitoe.theoldesthouse.labyrinth.KingFeast.is(a)&&a.fade()>0){var pencil=out.getBuffer(RenderType.lines());MultiBufferSource edges=type->new KingClient.Edges(pencil);getModel().pencil=true;getModel().alpha=1;KingClient.outlining(true);try{super.render(a,yaw,partial,p,edges,light);}finally{KingClient.outlining(false);getModel().pencil=false;}}getModel().alpha=1-a.fade()/100F;getModel().ownLeftArm(ownArms(a));try{super.render(a,yaw,partial,p,out,light);PellPhoneCord.draw(getModel(),a,partial,p,out,light);}finally{getModel().alpha=1;getModel().ownLeftArm(false);}}
        /** 0.4.566: the Pell house's people, whose painted arms differ (June's wrapped right hand, the paint at her nails). */
        private static boolean ownArms(LiteraryActor a){return a.role()==LiteraryActor.STRANGER&&(io.github.knaitoe.theoldesthouse.labyrinth.PellPeople.cast(a.phase())||io.github.knaitoe.theoldesthouse.labyrinth.LodgingPeople.cast(a.phase()));}@Override protected net.minecraft.client.renderer.RenderType getRenderType(LiteraryActor a,boolean body,boolean translucent,boolean glowing){return a.fade()>0&&body?net.minecraft.client.renderer.RenderType.entityTranslucent(getTextureLocation(a)):super.getRenderType(a,body,translucent,glowing);}@Override public ResourceLocation getTextureLocation(LiteraryActor a){if(a.role()==LiteraryActor.STRANGER){String worn=io.github.knaitoe.theoldesthouse.labyrinth.PellPeople.dressed(a.phase(),a.gesture(),a.marks());if(worn!=null)return texture(worn);worn=io.github.knaitoe.theoldesthouse.labyrinth.LodgingPeople.dressed(a.phase(),a.marks());if(worn!=null)return texture(worn);worn=io.github.knaitoe.theoldesthouse.labyrinth.LastSeen.dressed(a.phase(),a.marks());if(worn!=null)return texture(worn);worn=io.github.knaitoe.theoldesthouse.labyrinth.HeDidIt.dressed(a.phase(),a.marks());if(worn!=null)return texture(worn);worn=io.github.knaitoe.theoldesthouse.labyrinth.PeopleLights.dressed(a.phase(),a.marks());if(worn!=null)return texture(worn);worn=io.github.knaitoe.theoldesthouse.labyrinth.Fallow.dressed(a.phase(),a.marks());if(worn!=null)return texture(worn);worn=io.github.knaitoe.theoldesthouse.labyrinth.LowryPeople.dressed(a.phase(),a.gesture(),a.marks());if(worn!=null)return texture(worn);}return skin(a.role(),a.phase());}@Override protected void setupRotations(LiteraryActor a,PoseStack p,float age,float yaw,float partial,float scale){if(a.getVehicle() instanceof RiddenBike bike){BikeRiderPose.lean(p,a,bike,partial,scale);yaw=BikeRiderPose.yaw(bike,partial);}if(a.role()==LiteraryActor.BROTHER&&a.phase()>0&&lieInBed(a,p,scale))return;if(a.role()==LiteraryActor.STRANGER&&io.github.knaitoe.theoldesthouse.labyrinth.PeopleLights.inBed(a.phase())&&(lieInBed(a,p,scale)||lieOnPeopleBed(a,p,scale)))return;if(a.role()==LiteraryActor.STRANGER&&io.github.knaitoe.theoldesthouse.labyrinth.PellPeople.cast(a.phase())&&a.gesture()==io.github.knaitoe.theoldesthouse.labyrinth.PellPeople.ASLEEP&&lieOnPell(a,p,scale))return;if(a.role()==LiteraryActor.STRANGER&&io.github.knaitoe.theoldesthouse.labyrinth.PellPeople.cast(a.phase())&&a.gesture()==io.github.knaitoe.theoldesthouse.labyrinth.PellPeople.STILL&&lieInFreezer(a,p,scale))return;if(a.role()==LiteraryActor.STRANGER&&io.github.knaitoe.theoldesthouse.labyrinth.NotYet.cast(a.phase())&&lieOnNotYet(a,p,scale))return;if(a.role()==LiteraryActor.STRANGER&&io.github.knaitoe.theoldesthouse.labyrinth.TheListPeople.asleep(a.phase())&&lieOnTheList(a,p,scale))return;if(a.role()==LiteraryActor.STRANGER&&io.github.knaitoe.theoldesthouse.labyrinth.ColdRoom.cast(a.phase())&&a.phase()==io.github.knaitoe.theoldesthouse.labyrinth.ColdRoom.FIRST+io.github.knaitoe.theoldesthouse.labyrinth.ColdRoom.GIRL&&lieOnColdBed(a,p,scale))return;var chair=seat(a);var facing=chair==null?null:chair.facing();boolean lying=a.role()==LiteraryActor.COFFIN_WOMAN&&a.phase()==1;super.setupRotations(a,p,age,(lying||a.role()==LiteraryActor.BROTHER&&a.phase()>0)?0:facing==null?yaw:facing.toYRot(),partial,scale);if(a.role()==LiteraryActor.LAKE_TESS&&(a.phase()==2||a.phase()==6)){p.mulPose(Axis.XP.rotationDegrees(-90-a.getViewXRot(partial)));p.translate(0,-1,.3);}if(a.role()==LiteraryActor.STRANGER&&io.github.knaitoe.theoldesthouse.labyrinth.LastSwimmer.swimmer(a.phase())){p.mulPose(Axis.XP.rotationDegrees(-90));p.translate(0,-1,.3);}if(a.role()==LiteraryActor.STRANGER&&io.github.knaitoe.theoldesthouse.labyrinth.PellPeople.cast(a.phase())&&a.gesture()==io.github.knaitoe.theoldesthouse.labyrinth.PellPeople.SWIM){p.mulPose(Axis.XP.rotationDegrees(-90));p.translate(0,-1,.3);}if(a.role()==LiteraryActor.STRANGER&&io.github.knaitoe.theoldesthouse.labyrinth.PeopleLights.dragging(a.phase())){p.mulPose(Axis.XP.rotationDegrees(-90));p.translate(0,-1,.16);}if(a.role()==LiteraryActor.STRANGER&&io.github.knaitoe.theoldesthouse.labyrinth.Pinehook.cast(a.phase())&&a.gesture()==io.github.knaitoe.theoldesthouse.labyrinth.Pinehook.DOWN){p.mulPose(Axis.XP.rotationDegrees(-90));p.translate(0,-1,.16);}if(a.role()==LiteraryActor.STRANGER&&io.github.knaitoe.theoldesthouse.labyrinth.LowryPeople.cast(a.phase()))lowryLaid(p,a.gesture());if(a.role()==LiteraryActor.STRANGER&&a.phase()==io.github.knaitoe.theoldesthouse.labyrinth.HeDidIt.BEA){
                float rest=io.github.knaitoe.theoldesthouse.labyrinth.HeDidIt.lying(a.gesture(),partial);
                if(rest>0){p.mulPose(Axis.XP.rotationDegrees(-90*rest));p.translate(0,-rest,.16*rest);}
            }if(a.role()==LiteraryActor.STRANGER&&io.github.knaitoe.theoldesthouse.labyrinth.LodgingPeople.cast(a.phase())&&a.gesture()==io.github.knaitoe.theoldesthouse.labyrinth.LodgingNeither.DOWN){p.mulPose(Axis.XP.rotationDegrees(-90));p.translate(0,-1,.16);}if(a.role()==LiteraryActor.STRANGER&&io.github.knaitoe.theoldesthouse.labyrinth.TheListPeople.cast(a.phase())&&a.gesture()==io.github.knaitoe.theoldesthouse.labyrinth.TheListHunt.FALLEN){p.mulPose(Axis.XP.rotationDegrees(-90));p.translate(0,-1,.16);}if(a.role()==LiteraryActor.STRANGER&&io.github.knaitoe.theoldesthouse.labyrinth.TheListPeople.cast(a.phase())&&(a.gesture()==io.github.knaitoe.theoldesthouse.labyrinth.TheListHunt.IMPALED||a.gesture()==io.github.knaitoe.theoldesthouse.labyrinth.TheListHunt.SPITTED)){p.mulPose(Axis.XP.rotationDegrees(90));p.translate(0,-1.06,-.72);}GoodNightDead.lay(a,p);if(lying)coffinPose(p);if(a.role()==LiteraryActor.BROTHER&&a.phase()>0)bedPose(p,.58F);}@Override public boolean shouldRender(LiteraryActor a,net.minecraft.client.renderer.culling.Frustum f,double x,double y,double z){var p=Minecraft.getInstance().player;return !(a.role()==LiteraryActor.COFFIN_WOMAN&&a.phase()==2)&&(a.scene().equals(LabyrinthPlace.FAMILY_COPY.id())||a.scene().equals(LabyrinthPlace.OLD_CABIN.id())||a.owner().isEmpty()||a.role()==LiteraryActor.LODGING_DOUBLE||p!=null&&a.owner().get().equals(io.github.knaitoe.theoldesthouse.labyrinth.GhostsCrew.castRole(a.role())?GhostsTakeClient.cast(p.getUUID()):p.getUUID())||a.role()==LiteraryActor.LAKE_WAX&&LakePartnerLook.shared(a.owner().get()))&&(a.role()==LiteraryActor.WHISTLER?whistler.shouldRender(a,f,x,y,z):a.role()==LiteraryActor.LOOKOUT_DOUBLE?lookoutDouble.shouldRender(a,f,x,y,z):(UncannyStories.role(a.role())||a.role()==LiteraryActor.ROAD_WOMAN)?uncanny.shouldRender(a,f,x,y,z):a.role()==LiteraryActor.HARRIGAN?harrigan.shouldRender(a,f,x,y,z):super.shouldRender(a,f,x,y,z));}}
    public static final class ElkModel extends EntityModel<LiteraryElk>{private final ModelPart root;public ElkModel(ModelPart r){root=r;}
        public static LayerDefinition layer(){var m=new MeshDefinition();var r=m.getRoot();r.addOrReplaceChild("body",CubeListBuilder.create().texOffs(0,0).addBox(-5,-6,-10,10,12,23),PartPose.offset(0,11,0));r.addOrReplaceChild("neck",CubeListBuilder.create().texOffs(0,36).addBox(-3.5F,-6,-4,7,15,8),PartPose.offsetAndRotation(0,7,-9,-.4F,0,0));var h=r.addOrReplaceChild("head",CubeListBuilder.create().texOffs(68,0).addBox(-4,-3.5F,-8,8,7,10).texOffs(68,20).addBox(-3,0,-12,6,4,5),PartPose.offset(0,3,-12));h.addOrReplaceChild("ear_left",CubeListBuilder.create().texOffs(100,20).addBox(0,-2,-1,6,3,2),PartPose.offsetAndRotation(3,-2,0,0,0,-.4F));h.addOrReplaceChild("ear_right",CubeListBuilder.create().texOffs(100,20).addBox(-6,-2,-1,6,3,2),PartPose.offsetAndRotation(-3,-2,0,0,0,.4F));for(int i=0;i<4;i++)r.addOrReplaceChild("leg"+i,CubeListBuilder.create().texOffs(32,38).addBox(-1.5F,0,-1.5F,3,13,3).texOffs(48,38).addBox(-2,11,-2,4,2,4),PartPose.offset(i%2==0?-3.5F:3.5F,11,i<2?-7:9));r.addOrReplaceChild("tail",CubeListBuilder.create().texOffs(68,38).addBox(-1,-1,0,2,2,5),PartPose.offsetAndRotation(0,8,12,.2F,0,0));return LayerDefinition.create(m,128,64);}
        @Override public void setupAnim(LiteraryElk a,float walk,float amount,float age,float yaw,float pitch){root.getAllParts().forEach(ModelPart::resetPose);root.getChild("head").yRot=yaw*.01745F;root.getChild("head").xRot=pitch*.01745F;for(int i=0;i<4;i++)root.getChild("leg"+i).xRot=(float)Math.cos(walk*.6662F+(i==0||i==3?0:Math.PI))*amount*.8F;}
        public void lying(){root.getAllParts().forEach(ModelPart::resetPose);for(int i=0;i<4;i++)root.getChild("leg"+i).xRot=-.6F;}
        /** A carcass where the crew left it: legs stiff (or folded under, 3), the head dropped and turned by how it fell. */
        public void dead(int stage,long seed){root.getAllParts().forEach(ModelPart::resetPose);var r=new java.util.Random(seed);
            for(int i=0;i<4;i++){var leg=root.getChild("leg"+i);leg.xRot=stage==3?(i<2?-1.25F:1.15F):(i<2?-.3F:.35F)+(r.nextFloat()-.5F)*.3F;leg.zRot=(r.nextFloat()-.5F)*.25F;}
            var head=root.getChild("head");head.xRot=.5F+(r.nextFloat()-.5F)*.3F;head.yRot=switch(stage){case 1->1.15F;case 2->-.45F;case 3->.6F;default->.25F;};head.zRot=(r.nextFloat()-.5F)*.3F;
            head.getChild("ear_left").zRot=.35F;head.getChild("ear_right").zRot=-.35F;root.getChild("tail").xRot=-.3F;}
        @Override public void renderToBuffer(PoseStack p,VertexConsumer b,int light,int overlay,int color){root.render(p,b,light,overlay,color);}}
    public static final class ElkEyes extends net.minecraft.client.renderer.entity.layers.RenderLayer<LiteraryElk,ElkModel>{
        private final ModelPart eyes;
        ElkEyes(ElkRenderer parent,EntityRendererProvider.Context c){super(parent);eyes=c.bakeLayer(ELK_EYES).getChild("eyes");}
        /**
         * 0.4.656 (the owner: "its glowing eyes are on the front of its head while it still has its normal black eyes on the side"):
         * the glow lies over the eyes painted on each side of the head, a pixel and a half square and two pixels back from its front
         * (tools/paint_character_skins.py, elk_skin), standing a tenth of a pixel off the side so it is drawn over them. Until then it
         * was a pair of slits on the front of the head, where an elk has no eyes.
         */
        public static LayerDefinition layer(){var mesh=new MeshDefinition();mesh.getRoot().addOrReplaceChild("eyes",CubeListBuilder.create().texOffs(0,0).addBox(-4.1F,-1F,-6F,.2F,1.5F,1.5F).addBox(3.9F,-1F,-6F,.2F,1.5F,1.5F),PartPose.ZERO);return LayerDefinition.create(mesh,128,64);}
        public static void draw(ElkModel model,ModelPart eyes,PoseStack p,MultiBufferSource out){p.pushPose();model.root.getChild("head").translateAndRotate(p);eyes.render(p,out.getBuffer(RenderType.eyes(texture("herd_eyes"))),LightTexture.FULL_BRIGHT,net.minecraft.client.renderer.texture.OverlayTexture.NO_OVERLAY);p.popPose();}
        @Override public void render(PoseStack p,MultiBufferSource out,int light,LiteraryElk a,float walk,float amount,float partial,float age,float yaw,float pitch){if(a.owner().isPresent()&&!a.isInvisible())draw(getParentModel(),eyes,p,out);}
    }
    private static final class ElkRenderer extends MobRenderer<LiteraryElk,ElkModel>{ElkRenderer(EntityRendererProvider.Context c){super(c,new ElkModel(c.bakeLayer(ELK)),.5F);addLayer(new ElkEyes(this,c));}@Override public ResourceLocation getTextureLocation(LiteraryElk a){return texture(io.github.knaitoe.theoldesthouse.labyrinth.PeopleLights.deer(a)?"people_deer":a.wounded()?"elk_wounded":"elk");}@Override public boolean shouldRender(LiteraryElk a,net.minecraft.client.renderer.culling.Frustum f,double x,double y,double z){var p=Minecraft.getInstance().player;return (a.owner().isEmpty()||p!=null&&a.owner().get().equals(p.getUUID()))&&super.shouldRender(a,f,x,y,z);}}
    public static final class ModelRenderer implements BlockEntityRenderer<LiteraryModelBlockEntity>{private final ModelPart fan;private final ElkModel elk;private final HumanoidModel<?> tiny,tinySlim;private final CastModel miniatureFigure,corpse;private final ElkModel carcass;
        public ModelRenderer(BlockEntityRendererProvider.Context c){fan=c.bakeLayer(FAN);elk=new ElkModel(c.bakeLayer(ELK));tiny=new PlayerModel<>(c.bakeLayer(ModelLayers.PLAYER),false);tinySlim=new PlayerModel<>(c.bakeLayer(ModelLayers.PLAYER_SLIM),true);miniatureFigure=new CastModel(c.bakeLayer(CAST));corpse=new CastModel(c.bakeLayer(CAST));carcass=new ElkModel(c.bakeLayer(ELK));}
        public static LayerDefinition fanLayer(){var m=new MeshDefinition();var r=m.getRoot();r.addOrReplaceChild("hub",CubeListBuilder.create().texOffs(0,0).addBox(-3,-2,-3,6,4,6),PartPose.ZERO);r.addOrReplaceChild("hanger",CubeListBuilder.create().texOffs(76,0).addBox(-1,2,-1,2,18.5F,2).texOffs(86,0).addBox(-3,18.5F,-3,6,2,6),PartPose.ZERO);for(int i=0;i<4;i++)r.addOrReplaceChild("blade"+i,CubeListBuilder.create().texOffs(24,0).addBox(2,-1,-2,22,1.5F,4),PartPose.rotation(0,(float)(i*Math.PI/2),.025F));return LayerDefinition.create(m,128,64);}
        /** The ceiling attachment stays still while the hub and blades turn. */
        public static void renderFan(ModelPart fan,PoseStack pose,MultiBufferSource out,int light,int overlay,float angle){var vertices=out.getBuffer(RenderType.entityCutoutNoCull(texture("fan")));fan.getChild("hanger").render(pose,vertices,light,overlay);pose.pushPose();pose.mulPose(Axis.YP.rotation(angle));fan.getChild("hub").render(pose,vertices,light,overlay);for(int i=0;i<4;i++)fan.getChild("blade"+i).render(pose,vertices,light,overlay,i%2==0?0xffffffff:0xffa0a0a0);pose.popPose();}
        @Override public void render(LiteraryModelBlockEntity e,float partial,PoseStack p,MultiBufferSource out,int light,int overlay){var state=e.getBlockState();if(state.is(LiteraryRegistry.FROZEN.get())){var original=LiteraryFrozenBlock.original(e.getLevel(),e.getBlockPos());if(!original.isAir())Minecraft.getInstance().getBlockRenderer().renderSingleBlock(original,p,out,light,overlay);return;}if(!state.is(LiteraryRegistry.PROP.get()))return;var kind=state.getValue(LiteraryPropBlock.KIND);var mc=Minecraft.getInstance();if(mc.player==null)return;
            if(kind==LiteraryPropBlock.Kind.JAR){FireflyJar.render(p,out,e.getLevel()==null?partial:(double)e.getLevel().getGameTime()+partial,e.getBlockPos(),overlay);return;}
            if(kind==LiteraryPropBlock.Kind.LEDGER){if(EndingBookClient.visible(e.getBlockPos()))mc.getBlockRenderer().getModelRenderer().renderModel(p.last(),out.getBuffer(RenderType.cutout()),state,mc.getBlockRenderer().getBlockModel(state),1F,1F,1F,light,overlay);return;}
            if(kind==LiteraryPropBlock.Kind.FAN){double age=e.getLevel()==null?0:(double)e.getLevel().getGameTime()+partial;float angle=(float)((age*.055)%(2*Math.PI));p.pushPose();p.translate(.5,.72,.5);renderFan(fan,p,out,light,overlay,angle);p.popPose();ElkFanOutline.render(e.getBlockPos(),p,out,light,overlay);double height=mc.player.getEyeY()-e.getBlockPos().getY();if(LiteraryView.models().getInt("FanOutline")==0&&mc.options.getCameraType().isFirstPerson()&&height>-1.8&&height<1&&mc.player.distanceToSqr(e.getBlockPos().getCenter())<25){int floorLight=e.getLevel()==null?light:LevelRenderer.getLightColor(e.getLevel(),e.getBlockPos().below(LiteraryRooms.FAN.getY()));fanElk(elk,p,out,floorLight,overlay,LiteraryView.models().getBoolean("Scar"));}return;}
            if(kind==LiteraryPropBlock.Kind.CARCASS){carcass(carcass,state,net.minecraft.util.Mth.getSeed(e.getBlockPos()),p,out,light,overlay);return;}
            if(kind==LiteraryPropBlock.Kind.GUEST_BODY||kind==LiteraryPropBlock.Kind.CREW_BODY){corpse(corpse,state,net.minecraft.util.Mth.getSeed(e.getBlockPos()),kind==LiteraryPropBlock.Kind.CREW_BODY,p,out,light,overlay);return;}
            if(kind==LiteraryPropBlock.Kind.MINIATURE){var list=LiteraryView.models().getList("Models",Tag.TAG_COMPOUND);int index=Math.min(2,state.getValue(LiteraryPropBlock.STAGE));if(index>=list.size())return;var model=list.getCompound(index);miniature(model,mc.player.getSkin().texture(),mc.player.getSkin().model()==net.minecraft.client.resources.PlayerSkin.Model.SLIM?tinySlim:tiny,miniatureFigure,p,out,light,overlay);return;}
            if(kind==LiteraryPropBlock.Kind.TELEVISION){var view=LiteraryView.models();p.pushPose();p.translate(.5,0,.5);p.mulPose(Axis.YP.rotationDegrees(-state.getValue(LiteraryPropBlock.FACING).toYRot()));p.translate(-.5,0,-.5);screen(view.getIntArray("Screen"),view.getBoolean("ScreenDark"),view.getInt("ScreenStorm"),p,out);p.popPose();return;}
            String text=e.display().getString("Text");
            // The nursery wall: chalked large above the photograph, in letters the reader cannot miss.
            if(kind==LiteraryPropBlock.Kind.PHOTO&&state.getValue(LiteraryPropBlock.STAGE)==3){String[] lines=text.isEmpty()?new String[]{"HELP "+mc.player.getGameProfile().getName().toUpperCase(java.util.Locale.ROOT),"COME HOME"}:new String[]{text};
                p.pushPose();p.translate(.5,1.9,.5);p.mulPose(Axis.YP.rotationDegrees(-state.getValue(LiteraryPropBlock.FACING).toYRot()));p.translate(0,0,.502);p.scale(.026F,-.026F,.026F);
                for(int i=0;i<lines.length;i++)mc.font.drawInBatch(lines[i],-mc.font.width(lines[i])/2F,i*11,0xffe4dfd0,false,p.last().pose(),out,net.minecraft.client.gui.Font.DisplayMode.NORMAL,0,light);p.popPose();return;}
            if(kind==LiteraryPropBlock.Kind.TRUNK_MARK){if(text.isEmpty())text=mc.player.getGameProfile().getName()+", come home";p.pushPose();p.translate(.5,.6,.5);p.mulPose(Axis.YP.rotationDegrees(-state.getValue(LiteraryPropBlock.FACING).toYRot()));p.translate(0,0,.41);p.scale(.009F,-.009F,.009F);mc.font.drawInBatch(text,-mc.font.width(text)/2F,0,0xffd0bca0,false,p.last().pose(),out,net.minecraft.client.gui.Font.DisplayMode.NORMAL,0,light);p.popPose();}
        }
        /** The fan's image is a full elk on the actual room floor, using native model axes and the floor's light. */
        public static void fanElk(ElkModel elk,PoseStack p,MultiBufferSource out,int light,int overlay,boolean wounded){
            p.pushPose();fanElkPose(p);elk.dead(0,83);
            elk.renderToBuffer(p,out.getBuffer(RenderType.entityCutoutNoCull(texture(wounded?"elk_wounded":"elk"))),light,overlay,0xffffffff);p.popPose();
        }
        public static void fanElkPose(PoseStack p){p.translate(0,-LiteraryRooms.FAN.getY(),0);carcassPose(p,Direction.NORTH,0,0);}
        /** Elk carcasses are the jointed elk on its side (0-2, 2 skinned) or folded on its belly (3), never a block of hide. */
        public static void carcass(ElkModel elk,net.minecraft.world.level.block.state.BlockState s,long seed,PoseStack p,MultiBufferSource out,int light,int overlay){
            int stage=s.getValue(LiteraryPropBlock.STAGE);var r=new java.util.Random(seed);p.pushPose();
            carcassPose(p,s.getValue(LiteraryPropBlock.FACING),(r.nextFloat()-.5F)*40,stage);
            elk.dead(stage,seed);elk.renderToBuffer(p,out.getBuffer(RenderType.entityCutoutNoCull(texture(stage==2?"elk_carcass_skinned":"elk_carcass"))),light,overlay,0xffffffff);p.popPose();}
        /** From the block's corner to elk model space: on its side (0-2) with the body's flank on the floor, or on its belly (3). */
        public static void carcassPose(PoseStack p,Direction facing,float turn,int stage){p.translate(.5,0,.5);p.mulPose(Axis.YP.rotationDegrees(-facing.toYRot()+turn));
            if(stage==3){p.scale(-1,-1,1);p.translate(0,-17/16F,0);}
            else{p.translate(0,5/16F,0);p.mulPose(Axis.ZP.rotationDegrees(stage==1?-90:90));p.scale(-1,-1,1);p.translate(0,-11/16F,0);}}
        /** From the block's corner to humanoid model space for a body: lying two blocks long, or seated over its block. */
        public static void corpsePose(PoseStack p,Direction facing,int stage){p.translate(.5,0,.5);p.mulPose(Axis.YP.rotationDegrees(-facing.toYRot()));
            switch(stage){
                case 0->{p.translate(0,3/16F,-1);p.mulPose(Axis.XP.rotationDegrees(90));}
                case 1->{p.translate(0,3/16F,1);p.mulPose(Axis.XP.rotationDegrees(-90));}
                case 2->p.mulPose(Axis.YP.rotationDegrees(180));
                default->{p.translate(1,4/16F,0);p.mulPose(Axis.ZP.rotationDegrees(90));}
            }
            p.scale(-1,-1,1);p.translate(0,-1.501,0);}
        /** A passenger or one of the road crew: on the back (0), face down (1), slumped in a chair (2), curled (3). Two blocks long. */
        public static void corpse(CastModel m,net.minecraft.world.level.block.state.BlockState s,long seed,boolean crew,PoseStack p,MultiBufferSource out,int light,int overlay){
            int stage=s.getValue(LiteraryPropBlock.STAGE),variant=(int)Math.floorMod(seed>>>7,4);var facing=s.getValue(LiteraryPropBlock.FACING);
            if(stage==2)Minecraft.getInstance().getBlockRenderer().renderSingleBlock(io.github.knaitoe.theoldesthouse.house.HouseBlocks.HOUSEHOLD_FURNITURE.get().defaultBlockState().setValue(io.github.knaitoe.theoldesthouse.house.HouseholdFurnitureBlock.KIND,crew?io.github.knaitoe.theoldesthouse.house.HouseholdFurnitureBlock.Kind.KITCHEN_STOOL:io.github.knaitoe.theoldesthouse.house.HouseholdFurnitureBlock.Kind.CANE_CHAIR).setValue(io.github.knaitoe.theoldesthouse.house.HouseholdFurnitureBlock.FACING,facing),p,out,light,overlay);
            p.pushPose();corpsePose(p,facing,stage);m.corpse(crew,variant,stage);
            m.renderToBuffer(p,out.getBuffer(RenderType.entityCutoutNoCull(texture((crew?"crew_":"guest_")+variant))),light,overlay,0xffffffff);p.popPose();}
        /** Model-space feet are at y=1.5; place them on the sampled room's floor top. */
        public static void miniaturePersonPose(PoseStack p,int z){p.translate(4,1,z);p.scale(.35F,-.35F,-.35F);p.translate(0,-1.501,0);}
        public static void miniature(CompoundTag model,ResourceLocation playerSkin,HumanoidModel<?> tiny,CastModel figure,PoseStack p,MultiBufferSource out,int light,int overlay){var mc=Minecraft.getInstance();int[] blocks=model.getIntArray("Blocks");p.pushPose();p.translate(.14,.3125,.14);p.scale(.09F,.09F,.09F);for(int i=0;i<Math.min(256,blocks.length);i++){var s=Block.stateById(blocks[i]);if(s.isAir())continue;p.pushPose();p.translate(i%8,i/64,(i/8)%8);mc.getBlockRenderer().renderSingleBlock(s,p,out,light,overlay);p.popPose();}tiny.young=false;tiny.riding=false;tiny.attackTime=0;for(var part:new ModelPart[]{tiny.head,tiny.body,tiny.leftArm,tiny.rightArm,tiny.leftLeg,tiny.rightLeg})part.getAllParts().forEach(ModelPart::resetPose);tiny.hat.copyFrom(tiny.head);if(tiny instanceof PlayerModel<?> player){player.jacket.copyFrom(player.body);player.leftSleeve.copyFrom(player.leftArm);player.rightSleeve.copyFrom(player.rightArm);player.leftPants.copyFrom(player.leftLeg);player.rightPants.copyFrom(player.rightLeg);}p.pushPose();miniaturePersonPose(p,4);tiny.renderToBuffer(p,out.getBuffer(RenderType.entityCutoutNoCull(playerSkin)),light,overlay,0xffffffff);p.popPose();if(model.getBoolean("Behind")){p.pushPose();miniaturePersonPose(p,6);figure.preview(LiteraryActor.SILHOUETTE,0,0);figure.renderToBuffer(p,out.getBuffer(RenderType.entityCutoutNoCull(texture("silhouette"))),light,overlay,0xff191719);p.popPose();}p.popPose();}
        public static void screen(int[] pixels,boolean dark,PoseStack pose,MultiBufferSource out){screen(pixels,dark,0,pose,out);}
        /** The picture under the reader's own storm: darker, bluer, with rain running down the glass as it grows. */
        public static int stormed(int rgb,int i,int storm,long time){if(storm<=0)return rgb;float k=Math.min(1,storm/100F)*.62F;int r=(int)((rgb>>16&255)*(1-k)+26*k),g=(int)((rgb>>8&255)*(1-k)+33*k),b=(int)((rgb&255)*(1-k)+44*k);
            int x=i%24,y=i/24;
            int waterline=16-Math.max(0,storm-28)*12/72;
            if(storm>28&&y>=waterline){int ripple=Math.floorMod(x+(int)(time/5)+y*3,7);r=23+ripple*2;g=56+ripple*3;b=79+ripple*4;}
            else if(storm>35&&Math.floorMod(x*7+y-(int)(time/2)*(1+x%3),11)==0){r=Math.min(255,r+40);g=Math.min(255,g+44);b=Math.min(255,b+52);}return r<<16|g<<8|b;}
        public static void screen(int[] pixels,boolean dark,int storm,PoseStack pose,MultiBufferSource out){if(pixels.length!=384)return;var vertices=out.getBuffer(RenderType.entityCutoutNoCull(ResourceLocation.withDefaultNamespace("textures/block/white_concrete.png")));var matrix=pose.last().pose();long time=Minecraft.getInstance().level==null?0:Minecraft.getInstance().level.getGameTime();for(int i=0;i<384;i++){int rgb=dark?0x080a0b:stormed(pixels[i],i,storm,time);float x=.125F+(i%24)*(.625F/24),y=.125F+(15-i/24)*(.5F/16),right=x+.625F/24,top=y+.5F/16;for(var pt:new float[][]{{x,y},{right,y},{right,top},{x,top}})vertices.addVertex(matrix,pt[0],pt[1],.775F).setColor(rgb>>16&255,rgb>>8&255,rgb&255,255).setUv(.5F,.5F).setOverlay(net.minecraft.client.renderer.texture.OverlayTexture.NO_OVERLAY).setLight(LightTexture.FULL_BRIGHT).setNormal(0,0,1);}}
        @Override public boolean shouldRenderOffScreen(LiteraryModelBlockEntity e){return e.getBlockState().is(LiteraryRegistry.PROP.get())&&switch(e.getBlockState().getValue(LiteraryPropBlock.KIND)){case FAN,CARCASS,GUEST_BODY,CREW_BODY->true;default->false;};}
        @Override public int getViewDistance(){return 48;}
        /** Carcasses and bodies reach past their own block; keep them drawn while any of them is in view. */
        @Override public net.minecraft.world.phys.AABB getRenderBoundingBox(LiteraryModelBlockEntity e){
            if(e.getBlockState().is(LiteraryRegistry.PROP.get())&&e.getBlockState().getValue(LiteraryPropBlock.KIND)==LiteraryPropBlock.Kind.FAN)
                return new net.minecraft.world.phys.AABB(net.minecraft.world.phys.Vec3.atLowerCornerOf(e.getBlockPos().offset(-3,-LiteraryRooms.FAN.getY(),-3)),net.minecraft.world.phys.Vec3.atLowerCornerOf(e.getBlockPos().offset(4,3,4)));
            return new net.minecraft.world.phys.AABB(e.getBlockPos()).inflate(2);
        }
    }
}
