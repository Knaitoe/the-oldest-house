package io.github.knaitoe.theoldesthouse.client;

import io.github.knaitoe.theoldesthouse.TheOldestHouse;
import io.github.knaitoe.theoldesthouse.labyrinth.DanielEntity;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import net.minecraft.client.model.HierarchicalModel;
import net.minecraft.client.model.geom.*;
import net.minecraft.client.model.geom.builders.*;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;

/**
 * 0.4.810, A Good Night Out (GoodNightOut, docs/GOOD_NIGHT_OUT_0_4_810.md): Daniel as one rig, the man and the thing he becomes.
 * <p>
 * Every joint (hips, body, neck, head, jaw, ears, shoulders, elbows, wrists, fingers, claws, knees, ankles) carries two sets of boxes:
 * the man's ({@code man_}) and the beast's ({@code beast_}). As {@link DanielEntity#change()} goes from 0 to 1 the joints move from the
 * man's places to the beast's, the beast's boxes grow out through the man's clothes, and the man's are stretched and then gone. The
 * right side goes first, and the jaw last. There is no swap and no cut: whatever is drawn is him partway.
 * <p>
 * tools/draw_daniel.py is the one place the boxes and the two sets of joint places are written down: it draws the skin
 * (textures/entity/daniel.png) and writes the parts and the joint table between the marked lines below. How the joints move is written
 * here by hand.
 */
public final class DanielModel extends HierarchicalModel<DanielEntity> {
    public static final ModelLayerLocation LAYER=new ModelLayerLocation(ResourceLocation.fromNamespaceAndPath(TheOldestHouse.MOD_ID,"daniel"),"main");
    public static final ResourceLocation SKIN=ResourceLocation.fromNamespaceAndPath(TheOldestHouse.MOD_ID,"textures/entity/daniel.png");
    private final ModelPart root;
    private final ModelPart[] joints=new ModelPart[JOINTS.length];
    private final Map<String,ModelPart> named=new HashMap<>();
    private final List<ModelPart> man=new ArrayList<>(),beast=new ArrayList<>(),jacket=new ArrayList<>(),rightBeast=new ArrayList<>(),headBeast=new ArrayList<>();
    private ModelPart held,manJaw,manHead,sinew;
    /** The tiles of his skin: each one's outward direction (x, y, z, as the game's axes run), when it starts to go, and its twist. */
    private final Map<ModelPart,float[]> tiles=new HashMap<>();
    /** The mane's locks, which grow out to their length; the claws and fingers, which push out first. */
    private final List<ModelPart> locks=new ArrayList<>(),talons=new ArrayList<>(),manHands=new ArrayList<>(),legs=new ArrayList<>();
    private final ModelPart hips,body,neck,head,jaw,rightArm,leftArm,rightForearm,leftForearm,rightHand,leftHand,rightFingers,leftFingers,rightClaws,leftClaws,
        rightLeg,leftLeg,rightShin,leftShin,rightFoot,leftFoot,rightEar,leftEar;
    public DanielModel(ModelPart baked){
        root=baked.getChild("root");
        collect(root,"root");
        for(int i=0;i<JOINTS.length;i++)joints[i]=named.get(JOINTS[i]);
        hips=named.get("hips");body=named.get("body");neck=named.get("neck");head=named.get("head");jaw=named.get("jaw");
        rightArm=named.get("right_arm");leftArm=named.get("left_arm");rightForearm=named.get("right_forearm");leftForearm=named.get("left_forearm");
        rightHand=named.get("right_hand");leftHand=named.get("left_hand");rightFingers=named.get("right_fingers");leftFingers=named.get("left_fingers");
        rightClaws=named.get("right_claws");leftClaws=named.get("left_claws");rightLeg=named.get("right_leg");leftLeg=named.get("left_leg");
        rightShin=named.get("right_shin");leftShin=named.get("left_shin");rightFoot=named.get("right_foot");leftFoot=named.get("left_foot");
        rightEar=named.get("right_ear");leftEar=named.get("left_ear");
        manJaw=named.get("man_jaw");manHead=named.get("man_head");sinew=named.get("man_sinew");
        for(var e:named.entrySet()){String n=e.getKey();
            if(n.startsWith("beast_mane")||n.startsWith("beast_ruff")||n.startsWith("beast_crest"))locks.add(e.getValue());
            if(n.startsWith("beast_")&&(n.contains("finger")||n.contains("claw")||n.contains("thumb")))talons.add(e.getValue());
            if(n.startsWith("man_")&&n.endsWith("_hand"))manHands.add(e.getValue());
            if(n.startsWith("beast_")&&(n.endsWith("_leg")||n.endsWith("_shin")||n.endsWith("_foot")))legs.add(e.getValue());
            float[] tile=tileOf(n);if(tile!=null)tiles.put(e.getValue(),tile);}
    }
    private void collect(ModelPart p,String name){
        named.put(name,p);
        if(name.startsWith("man_")){if(name.contains("jacket"))jacket.add(p);else man.add(p);}
        if(name.startsWith("beast_")){if(name.equals("beast_held"))held=p;else{beast.add(p);if(name.startsWith("beast_right")||name.equals("beast_body"))rightBeast.add(p);if(name.equals("beast_head")||name.equals("beast_jaw")||name.contains("ear"))headBeast.add(p);}}
        for(String kid:CHILDREN.getOrDefault(name,new String[0]))collect(p.getChild(kid),kid);
    }
    @Override public ModelPart root(){return root;}

    public static LayerDefinition createBodyLayer(){
        MeshDefinition mesh=new MeshDefinition();
        // <parts: written by tools/draw_daniel.py; change them there>
        PartDefinition root=mesh.getRoot().addOrReplaceChild("root",CubeListBuilder.create(),PartPose.offset(0,24,0));
        PartDefinition hips=root.addOrReplaceChild("hips",CubeListBuilder.create(),PartPose.offset(0,-12,0));
        hips.addOrReplaceChild("beast_hips",CubeListBuilder.create().texOffs(46,55).addBox(-5,0,-2.5F,10,2,5).texOffs(152,37).addBox(-4,-1,-2.5F,8,4,5).texOffs(122,37).addBox(-4,0,-3.5F,8,2,7)
                .texOffs(48,37).addBox(-5.5F,-2,-4,11,1,8).texOffs(32,74).addBox(-1,-2.5F,-4.6F,2,2,1).texOffs(76,55).addBox(-4,-4,-2.5F,8,2,5),PartPose.offset(0,0,0));
        PartDefinition body=hips.addOrReplaceChild("body",CubeListBuilder.create(),PartPose.offset(0,-2,0));
        body.addOrReplaceChild("man_jacket",CubeListBuilder.create().texOffs(0,0).addBox(-4,-10,-2,8,12,4,new CubeDeformation(0.25F)),PartPose.offset(0,0,0));
        body.addOrReplaceChild("man_body_f0",CubeListBuilder.create().texOffs(168,63).addBox(-1.5F,0,0,3,4,1),PartPose.offset(-2.5F,-10,-2));
        body.addOrReplaceChild("man_body_f1",CubeListBuilder.create().texOffs(60,70).addBox(-1.5F,0,0,3,3,1),PartPose.offset(-2.5F,-6,-2));
        body.addOrReplaceChild("man_body_f2",CubeListBuilder.create().texOffs(88,63).addBox(-1.5F,0,0,3,5,1),PartPose.offset(-2.5F,-3,-2));
        body.addOrReplaceChild("man_body_f3",CubeListBuilder.create().texOffs(184,63).addBox(-1,0,0,2,4,1),PartPose.offset(0,-10,-2));
        body.addOrReplaceChild("man_body_f4",CubeListBuilder.create().texOffs(100,70).addBox(-1,0,0,2,3,1),PartPose.offset(0,-6,-2));
        body.addOrReplaceChild("man_body_f5",CubeListBuilder.create().texOffs(104,63).addBox(-1,0,0,2,5,1),PartPose.offset(0,-3,-2));
        body.addOrReplaceChild("man_body_f6",CubeListBuilder.create().texOffs(176,63).addBox(-1.5F,0,0,3,4,1),PartPose.offset(2.5F,-10,-2));
        body.addOrReplaceChild("man_body_f7",CubeListBuilder.create().texOffs(68,70).addBox(-1.5F,0,0,3,3,1),PartPose.offset(2.5F,-6,-2));
        body.addOrReplaceChild("man_body_f8",CubeListBuilder.create().texOffs(96,63).addBox(-1.5F,0,0,3,5,1),PartPose.offset(2.5F,-3,-2));
        body.addOrReplaceChild("man_body_b9",CubeListBuilder.create().texOffs(32,70).addBox(-2,0,-1,4,3,1),PartPose.offset(2,-10,2));
        body.addOrReplaceChild("man_body_b10",CubeListBuilder.create().texOffs(48,63).addBox(-2,0,-1,4,5,1),PartPose.offset(2,-7,2));
        body.addOrReplaceChild("man_body_b11",CubeListBuilder.create().texOffs(140,63).addBox(-2,0,-1,4,4,1),PartPose.offset(2,-2,2));
        body.addOrReplaceChild("man_body_b12",CubeListBuilder.create().texOffs(22,70).addBox(-2,0,-1,4,3,1),PartPose.offset(-2,-10,2));
        body.addOrReplaceChild("man_body_b13",CubeListBuilder.create().texOffs(58,63).addBox(-2,0,-1,4,5,1),PartPose.offset(-2,-7,2));
        body.addOrReplaceChild("man_body_b14",CubeListBuilder.create().texOffs(150,63).addBox(-2,0,-1,4,4,1),PartPose.offset(-2,-2,2));
        body.addOrReplaceChild("man_body_r15",CubeListBuilder.create().texOffs(250,55).addBox(0,0,-1,1,5,2),PartPose.offset(-4,-10,0));
        body.addOrReplaceChild("man_body_r16",CubeListBuilder.create().texOffs(118,46).addBox(0,0,-1,1,7,2),PartPose.offset(-4,-5,0));
        body.addOrReplaceChild("man_body_l17",CubeListBuilder.create().texOffs(28,55).addBox(-1,0,-1,1,6,2),PartPose.offset(4,-10,0));
        body.addOrReplaceChild("man_body_l18",CubeListBuilder.create().texOffs(34,55).addBox(-1,0,-1,1,6,2),PartPose.offset(4,-4,0));
        body.addOrReplaceChild("man_body_t19",CubeListBuilder.create().texOffs(222,70).addBox(-1.5F,0,-1,3,1,2),PartPose.offset(-1.5F,-10,0));
        body.addOrReplaceChild("man_body_t20",CubeListBuilder.create().texOffs(232,70).addBox(-1.5F,0,-1,3,1,2),PartPose.offset(1.5F,-10,0));
        body.addOrReplaceChild("man_sinew",CubeListBuilder.create().texOffs(132,74).addBox(-1,-1,-0.5F,2,1,1).texOffs(132,74).addBox(-1,-4,-0.5F,2,1,1).texOffs(132,74).addBox(-1,-6,-0.5F,2,1,1)
                .texOffs(132,74).addBox(-1,-9,-0.5F,2,1,1),PartPose.offset(0,0,-1.5F));
        PartDefinition beastBody=body.addOrReplaceChild("beast_body",CubeListBuilder.create().texOffs(76,27).addBox(-4.5F,-6,-2.5F,9,5,5).texOffs(136,0).addBox(-3.5F,-7,-2.5F,7,7,5).texOffs(108,0).addBox(-3.5F,-6,-3.5F,7,5,7)
                .texOffs(86,37).addBox(-6,-9,-3,12,3,6).texOffs(128,16).addBox(-5,-10,-3,10,5,6).texOffs(92,16).addBox(-5,-9,-4,10,3,8)
                .texOffs(0,27).addBox(-7.5F,-13,-4,15,3,7).texOffs(68,0).addBox(-6.5F,-14,-4,13,5,7).texOffs(24,0).addBox(-6.5F,-13,-5,13,3,9)
                .texOffs(0,37).addBox(-8.5F,-15,-3,17,2,7).texOffs(48,16).addBox(-7.5F,-16,-3,15,4,7).texOffs(0,16).addBox(-7.5F,-15,-4,15,2,9)
                .texOffs(124,46).addBox(-5,-17,-1,10,2,6).texOffs(104,27).addBox(-4,-18,-1,8,4,6).texOffs(44,27).addBox(-4,-17,-2,8,2,8)
                .texOffs(228,55).addBox(-8,-15,-5.6F,3,6,1).mirror().texOffs(228,55).addBox(5,-15,-5.6F,3,6,1).mirror(false).texOffs(236,55).addBox(-8,-16,4.6F,3,6,1).mirror()
                .texOffs(236,55).addBox(5,-16,4.6F,3,6,1),PartPose.offset(0,0,0));
        beastBody.addOrReplaceChild("beast_mane0",CubeListBuilder.create().texOffs(128,63).addBox(-2,-3,-1,4,3,2).texOffs(24,74).addBox(-1.5F,-5,-0.5F,3,2,1).texOffs(128,74).addBox(-0.5F,-7,-0.5F,1,2,1),PartPose.offsetAndRotation(0,-16.5F,5,-2,0,0));
        beastBody.addOrReplaceChild("beast_mane1",CubeListBuilder.create().texOffs(42,70).addBox(-1.5F,-2,-1,3,2,2).texOffs(98,74).addBox(-1,-4,-0.5F,2,2,1).texOffs(128,74).addBox(-0.5F,-6,-0.5F,1,2,1),PartPose.offsetAndRotation(0,-12.5F,5.5F,-2.15F,0,0));
        beastBody.addOrReplaceChild("beast_mane2",CubeListBuilder.create().texOffs(42,70).addBox(-1.5F,-2,-1,3,2,2).texOffs(98,74).addBox(-1,-4,-0.5F,2,2,1).texOffs(158,74).addBox(-0.5F,-5,-0.5F,1,1,1),PartPose.offsetAndRotation(0,-8.5F,4.5F,-2.3F,0,0));
        beastBody.addOrReplaceChild("beast_mane3r",CubeListBuilder.create().texOffs(42,70).addBox(-1.5F,-2,-1,3,2,2).texOffs(98,74).addBox(-1,-4,-0.5F,2,2,1).texOffs(128,74).addBox(-0.5F,-6,-0.5F,1,2,1),PartPose.offsetAndRotation(-3.5F,-16,4.5F,-1.85F,0,-0.4F));
        beastBody.addOrReplaceChild("beast_mane3l",CubeListBuilder.create().texOffs(42,70).addBox(-1.5F,-2,-1,3,2,2).texOffs(98,74).addBox(-1,-4,-0.5F,2,2,1).texOffs(128,74).addBox(-0.5F,-6,-0.5F,1,2,1),PartPose.offsetAndRotation(3.5F,-16,4.5F,-1.85F,0,0.4F));
        beastBody.addOrReplaceChild("beast_mane4r",CubeListBuilder.create().texOffs(42,70).addBox(-1.5F,-2,-1,3,2,2).texOffs(98,74).addBox(-1,-4,-0.5F,2,2,1).texOffs(158,74).addBox(-0.5F,-5,-0.5F,1,1,1),PartPose.offsetAndRotation(-6.5F,-14.5F,3,-1.6F,0,-0.8F));
        beastBody.addOrReplaceChild("beast_mane4l",CubeListBuilder.create().texOffs(42,70).addBox(-1.5F,-2,-1,3,2,2).texOffs(98,74).addBox(-1,-4,-0.5F,2,2,1).texOffs(158,74).addBox(-0.5F,-5,-0.5F,1,1,1),PartPose.offsetAndRotation(6.5F,-14.5F,3,-1.6F,0,0.8F));
        beastBody.addOrReplaceChild("beast_mane5r",CubeListBuilder.create().texOffs(42,70).addBox(-1.5F,-2,-1,3,2,2).texOffs(98,74).addBox(-1,-4,-0.5F,2,2,1).texOffs(158,74).addBox(-0.5F,-5,-0.5F,1,1,1),PartPose.offsetAndRotation(-4,-11.5F,5,-2.1F,0,-0.45F));
        beastBody.addOrReplaceChild("beast_mane5l",CubeListBuilder.create().texOffs(42,70).addBox(-1.5F,-2,-1,3,2,2).texOffs(98,74).addBox(-1,-4,-0.5F,2,2,1).texOffs(158,74).addBox(-0.5F,-5,-0.5F,1,1,1),PartPose.offsetAndRotation(4,-11.5F,5,-2.1F,0,0.45F));
        PartDefinition neck=body.addOrReplaceChild("neck",CubeListBuilder.create(),PartPose.offset(0,-9,0));
        PartDefinition beastNeck=neck.addOrReplaceChild("beast_neck",CubeListBuilder.create().texOffs(156,46).addBox(-3,-3,-2,6,4,4).texOffs(194,27).addBox(-2,-4,-2,4,6,4).texOffs(154,27).addBox(-2,-3,-3,4,4,6),PartPose.offset(0,0,0));
        beastNeck.addOrReplaceChild("beast_ruff0",CubeListBuilder.create().texOffs(128,63).addBox(-2,-3,-1,4,3,2).texOffs(24,74).addBox(-1.5F,-5,-0.5F,3,2,1).texOffs(128,74).addBox(-0.5F,-7,-0.5F,1,2,1),PartPose.offsetAndRotation(0,-3,2.5F,-1.45F,0,0));
        beastNeck.addOrReplaceChild("beast_ruff1r",CubeListBuilder.create().texOffs(42,70).addBox(-1.5F,-2,-1,3,2,2).texOffs(98,74).addBox(-1,-4,-0.5F,2,2,1).texOffs(128,74).addBox(-0.5F,-6,-0.5F,1,2,1),PartPose.offsetAndRotation(-2.5F,-2.5F,2,-1.3F,0,-0.5F));
        beastNeck.addOrReplaceChild("beast_ruff1l",CubeListBuilder.create().texOffs(42,70).addBox(-1.5F,-2,-1,3,2,2).texOffs(98,74).addBox(-1,-4,-0.5F,2,2,1).texOffs(128,74).addBox(-0.5F,-6,-0.5F,1,2,1),PartPose.offsetAndRotation(2.5F,-2.5F,2,-1.3F,0,0.5F));
        beastNeck.addOrReplaceChild("beast_ruff2r",CubeListBuilder.create().texOffs(92,70).addBox(-1,-2,-1,2,2,2).texOffs(154,74).addBox(-0.5F,-3,-0.5F,1,1,1).texOffs(158,74).addBox(-0.5F,-4,-0.5F,1,1,1),PartPose.offsetAndRotation(-3,-0.5F,0,-0.6F,0,-1.2F));
        beastNeck.addOrReplaceChild("beast_ruff2l",CubeListBuilder.create().texOffs(92,70).addBox(-1,-2,-1,2,2,2).texOffs(154,74).addBox(-0.5F,-3,-0.5F,1,1,1).texOffs(158,74).addBox(-0.5F,-4,-0.5F,1,1,1),PartPose.offsetAndRotation(3,-0.5F,0,-0.6F,0,1.2F));
        PartDefinition head=neck.addOrReplaceChild("head",CubeListBuilder.create(),PartPose.offset(0,-1,0));
        PartDefinition manHead=head.addOrReplaceChild("man_head",CubeListBuilder.create(),PartPose.offset(0,0,0));
        manHead.addOrReplaceChild("man_head_f0",CubeListBuilder.create().texOffs(0,74).addBox(-1.5F,0,0,3,2,1),PartPose.offset(-2.5F,-8,-4));
        manHead.addOrReplaceChild("man_head_f1",CubeListBuilder.create().texOffs(76,70).addBox(-1.5F,0,0,3,3,1),PartPose.offset(-2.5F,-6,-4));
        manHead.addOrReplaceChild("man_head_f2",CubeListBuilder.create().texOffs(44,74).addBox(-1,0,0,2,2,1),PartPose.offset(0,-8,-4));
        manHead.addOrReplaceChild("man_head_f3",CubeListBuilder.create().texOffs(106,70).addBox(-1,0,0,2,3,1),PartPose.offset(0,-6,-4));
        manHead.addOrReplaceChild("man_head_f4",CubeListBuilder.create().texOffs(8,74).addBox(-1.5F,0,0,3,2,1),PartPose.offset(2.5F,-8,-4));
        manHead.addOrReplaceChild("man_head_f5",CubeListBuilder.create().texOffs(84,70).addBox(-1.5F,0,0,3,3,1),PartPose.offset(2.5F,-6,-4));
        manHead.addOrReplaceChild("man_head_b6",CubeListBuilder.create().texOffs(68,63).addBox(-2,0,-1,4,5,1),PartPose.offset(2,-8,4));
        manHead.addOrReplaceChild("man_head_b7",CubeListBuilder.create().texOffs(78,63).addBox(-2,0,-1,4,5,1),PartPose.offset(-2,-8,4));
        manHead.addOrReplaceChild("man_head_r8",CubeListBuilder.create().texOffs(12,55).addBox(0,0,-1.5F,1,5,3),PartPose.offset(-4,-8,1.5F));
        manHead.addOrReplaceChild("man_head_r9",CubeListBuilder.create().texOffs(20,55).addBox(0,0,-1.5F,1,5,3),PartPose.offset(-4,-8,-1.5F));
        manHead.addOrReplaceChild("man_head_l10",CubeListBuilder.create().texOffs(0,63).addBox(-1,0,-1,1,5,2),PartPose.offset(4,-8,-2));
        manHead.addOrReplaceChild("man_head_l11",CubeListBuilder.create().texOffs(108,46).addBox(-1,0,-2,1,5,4),PartPose.offset(4,-8,1));
        manHead.addOrReplaceChild("man_head_t12",CubeListBuilder.create().texOffs(218,63).addBox(-1.5F,0,-1.5F,3,1,3),PartPose.offset(-1.5F,-8,1.5F));
        manHead.addOrReplaceChild("man_head_t13",CubeListBuilder.create().texOffs(230,63).addBox(-1.5F,0,-1.5F,3,1,3),PartPose.offset(-1.5F,-8,-1.5F));
        manHead.addOrReplaceChild("man_head_t14",CubeListBuilder.create().texOffs(242,63).addBox(-1.5F,0,-1.5F,3,1,3),PartPose.offset(1.5F,-8,1.5F));
        manHead.addOrReplaceChild("man_head_t15",CubeListBuilder.create().texOffs(0,70).addBox(-1.5F,0,-1.5F,3,1,3),PartPose.offset(1.5F,-8,-1.5F));
        PartDefinition beastHead=head.addOrReplaceChild("beast_head",CubeListBuilder.create().texOffs(202,37).addBox(-3,-4,-4,6,4,5).texOffs(214,16).addBox(-2,-5,-4,4,6,5).texOffs(192,16).addBox(-2,-4,-5,4,4,7)
                .texOffs(206,70).addBox(-3.5F,-5,-5.5F,7,2,1).texOffs(62,46).addBox(-4,-3,-4,1,4,5).mirror().texOffs(62,46).addBox(3,-3,-4,1,4,5).mirror(false)
                .texOffs(158,55).addBox(-2.5F,-3,-8,5,4,3).texOffs(174,55).addBox(-2,-2,-12,4,3,4).texOffs(206,63).addBox(-1.5F,-4,-8,3,1,3)
                .texOffs(12,70).addBox(-1,-3,-11.5F,2,1,3).texOffs(242,70).addBox(-1.5F,-2,-12.8F,3,2,1).texOffs(102,55).addBox(-2,1,-11.5F,4,1,6)
                .texOffs(104,74).addBox(-2,2,-11,1,2,1).mirror().texOffs(104,74).addBox(1,2,-11,1,2,1),PartPose.offset(0,0,0));
        beastHead.addOrReplaceChild("beast_crest0",CubeListBuilder.create().texOffs(42,70).addBox(-1.5F,-2,-1,3,2,2).texOffs(98,74).addBox(-1,-4,-0.5F,2,2,1).texOffs(158,74).addBox(-0.5F,-5,-0.5F,1,1,1),PartPose.offsetAndRotation(0,-4.5F,1,-1.7F,0,0));
        beastHead.addOrReplaceChild("beast_crest1r",CubeListBuilder.create().texOffs(92,70).addBox(-1,-2,-1,2,2,2).texOffs(154,74).addBox(-0.5F,-3,-0.5F,1,1,1).texOffs(158,74).addBox(-0.5F,-4,-0.5F,1,1,1),PartPose.offsetAndRotation(-3.5F,0,0,-1.2F,0,-1.3F));
        beastHead.addOrReplaceChild("beast_crest1l",CubeListBuilder.create().texOffs(92,70).addBox(-1,-2,-1,2,2,2).texOffs(154,74).addBox(-0.5F,-3,-0.5F,1,1,1).texOffs(158,74).addBox(-0.5F,-4,-0.5F,1,1,1),PartPose.offsetAndRotation(3.5F,0,0,-1.2F,0,1.3F));
        PartDefinition jaw=head.addOrReplaceChild("jaw",CubeListBuilder.create(),PartPose.offset(0,0,-2));
        jaw.addOrReplaceChild("man_jaw",CubeListBuilder.create().texOffs(160,16).addBox(-4,-3,-2,8,3,8),PartPose.offset(0,0,0));
        jaw.addOrReplaceChild("beast_jaw",CubeListBuilder.create().texOffs(132,27).addBox(-1.5F,0,-8,3,2,8).texOffs(122,55).addBox(-1.5F,-1,-7.5F,3,1,6).texOffs(138,74).addBox(-1.5F,-2,-7,1,1,1).mirror()
                .texOffs(138,74).addBox(0.5F,-2,-7,1,1,1),PartPose.offset(0,0,0));
        PartDefinition rightEar=head.addOrReplaceChild("right_ear",CubeListBuilder.create(),PartPose.offset(-3,-4,0));
        rightEar.addOrReplaceChild("beast_right_ear",CubeListBuilder.create().texOffs(52,70).addBox(-1.5F,-3,-0.5F,3,3,1).texOffs(38,74).addBox(-1,-5,-0.5F,2,2,1).texOffs(108,74).addBox(-0.5F,-7,-0.5F,1,2,1),PartPose.offset(0,0,0));
        PartDefinition leftEar=head.addOrReplaceChild("left_ear",CubeListBuilder.create(),PartPose.offset(3,-4,0));
        leftEar.addOrReplaceChild("beast_left_ear",CubeListBuilder.create().mirror().texOffs(52,70).addBox(-1.5F,-3,-0.5F,3,3,1).texOffs(38,74).addBox(-1,-5,-0.5F,2,2,1).texOffs(108,74).addBox(-0.5F,-7,-0.5F,1,2,1),PartPose.offset(0,0,0));
        PartDefinition rightArm=body.addOrReplaceChild("right_arm",CubeListBuilder.create(),PartPose.offset(-5,-8,0));
        rightArm.addOrReplaceChild("man_right_arm_f0",CubeListBuilder.create().texOffs(124,70).addBox(-1,0,0,2,3,1),PartPose.offset(-2,-2,-2));
        rightArm.addOrReplaceChild("man_right_arm_f1",CubeListBuilder.create().texOffs(62,74).addBox(-1,0,0,2,2,1),PartPose.offset(-2,1,-2));
        rightArm.addOrReplaceChild("man_right_arm_f2",CubeListBuilder.create().texOffs(130,70).addBox(-1,0,0,2,3,1),PartPose.offset(0,-2,-2));
        rightArm.addOrReplaceChild("man_right_arm_f3",CubeListBuilder.create().texOffs(68,74).addBox(-1,0,0,2,2,1),PartPose.offset(0,1,-2));
        rightArm.addOrReplaceChild("man_right_arm_b4",CubeListBuilder.create().texOffs(50,74).addBox(-1,0,-1,2,2,1),PartPose.offset(0,-2,2));
        rightArm.addOrReplaceChild("man_right_arm_b5",CubeListBuilder.create().texOffs(112,70).addBox(-1,0,-1,2,3,1),PartPose.offset(0,0,2));
        rightArm.addOrReplaceChild("man_right_arm_b6",CubeListBuilder.create().texOffs(56,74).addBox(-1,0,-1,2,2,1),PartPose.offset(-2,-2,2));
        rightArm.addOrReplaceChild("man_right_arm_b7",CubeListBuilder.create().texOffs(118,70).addBox(-1,0,-1,2,3,1),PartPose.offset(-2,0,2));
        rightArm.addOrReplaceChild("man_right_arm_r8",CubeListBuilder.create().texOffs(12,63).addBox(0,0,-1,1,5,2),PartPose.offset(-3,-2,0));
        rightArm.addOrReplaceChild("man_right_arm_l9",CubeListBuilder.create().texOffs(6,63).addBox(-1,0,-1,1,5,2),PartPose.offset(1,-2,0));
        rightArm.addOrReplaceChild("man_right_arm_t10",CubeListBuilder.create().texOffs(16,74).addBox(-1,0,-1,2,1,2),PartPose.offset(-1,-2,0));
        rightArm.addOrReplaceChild("man_right_jacket",CubeListBuilder.create().texOffs(16,46).addBox(-3,-2,-2,4,5,4,new CubeDeformation(0.25F)),PartPose.offset(0,0,0));
        rightArm.addOrReplaceChild("beast_right_arm",CubeListBuilder.create().texOffs(190,55).addBox(-3.5F,-1,-1.5F,5,4,3).texOffs(74,46).addBox(-2.5F,-2,-1.5F,3,6,3).texOffs(0,46).addBox(-2.5F,-1,-2.5F,3,4,5)
                .texOffs(216,46).addBox(-3,3,-2,4,4,4).texOffs(206,55).addBox(-2.5F,6,-1.5F,3,4,3).texOffs(176,46).addBox(-3.5F,-2,-2.5F,5,3,5),PartPose.offset(0,0,0));
        PartDefinition rightForearm=rightArm.addOrReplaceChild("right_forearm",CubeListBuilder.create(),PartPose.offset(0,3,0));
        rightForearm.addOrReplaceChild("man_right_forearm_f0",CubeListBuilder.create().texOffs(86,74).addBox(-1,0,0,2,2,1),PartPose.offset(-2,0,-2));
        rightForearm.addOrReplaceChild("man_right_forearm_f1",CubeListBuilder.create().texOffs(148,70).addBox(-1,0,0,2,3,1),PartPose.offset(-2,2,-2));
        rightForearm.addOrReplaceChild("man_right_forearm_f2",CubeListBuilder.create().texOffs(92,74).addBox(-1,0,0,2,2,1),PartPose.offset(0,0,-2));
        rightForearm.addOrReplaceChild("man_right_forearm_f3",CubeListBuilder.create().texOffs(154,70).addBox(-1,0,0,2,3,1),PartPose.offset(0,2,-2));
        rightForearm.addOrReplaceChild("man_right_forearm_b4",CubeListBuilder.create().texOffs(136,70).addBox(-1,0,-1,2,3,1),PartPose.offset(0,0,2));
        rightForearm.addOrReplaceChild("man_right_forearm_b5",CubeListBuilder.create().texOffs(74,74).addBox(-1,0,-1,2,2,1),PartPose.offset(0,3,2));
        rightForearm.addOrReplaceChild("man_right_forearm_b6",CubeListBuilder.create().texOffs(142,70).addBox(-1,0,-1,2,3,1),PartPose.offset(-2,0,2));
        rightForearm.addOrReplaceChild("man_right_forearm_b7",CubeListBuilder.create().texOffs(80,74).addBox(-1,0,-1,2,2,1),PartPose.offset(-2,3,2));
        rightForearm.addOrReplaceChild("man_right_forearm_r8",CubeListBuilder.create().texOffs(196,63).addBox(0,0,-1,1,3,2),PartPose.offset(-3,0,0));
        rightForearm.addOrReplaceChild("man_right_forearm_r9",CubeListBuilder.create().texOffs(166,70).addBox(0,0,-1,1,2,2),PartPose.offset(-3,3,0));
        rightForearm.addOrReplaceChild("man_right_forearm_l10",CubeListBuilder.create().texOffs(160,70).addBox(-1,0,-1,1,2,2),PartPose.offset(1,0,0));
        rightForearm.addOrReplaceChild("man_right_forearm_l11",CubeListBuilder.create().texOffs(190,63).addBox(-1,0,-1,1,3,2),PartPose.offset(1,2,0));
        rightForearm.addOrReplaceChild("man_right_jacket_cuff",CubeListBuilder.create().texOffs(32,46).addBox(-3,0,-2,4,5,4,new CubeDeformation(0.25F)),PartPose.offset(0,0,0));
        rightForearm.addOrReplaceChild("beast_right_forearm",CubeListBuilder.create().texOffs(116,63).addBox(-1.5F,-1,-1,3,2,3).texOffs(48,46).addBox(-2,0,-1.5F,4,6,3).texOffs(98,46).addBox(-1.5F,5,-1,3,7,2)
                .texOffs(244,55).addBox(-2,1,-0.5F,1,5,2),PartPose.offset(0,0,0));
        PartDefinition rightHand=rightForearm.addOrReplaceChild("right_hand",CubeListBuilder.create(),PartPose.offset(0,5,0));
        rightHand.addOrReplaceChild("man_right_hand",CubeListBuilder.create().texOffs(18,63).addBox(-3,0,-2,4,2,4),PartPose.offset(0,0,0));
        PartDefinition beastRightHand=rightHand.addOrReplaceChild("beast_right_hand",CubeListBuilder.create().texOffs(34,63).addBox(-2.5F,0,-1,5,4,2),PartPose.offset(0,0,0));
        PartDefinition beastRightThumb=beastRightHand.addOrReplaceChild("beast_right_thumb",CubeListBuilder.create().texOffs(202,70).addBox(-0.5F,0,-0.5F,1,3,1),PartPose.offsetAndRotation(2.5F,1.5F,-0.5F,-0.4F,0,0.5F));
        beastRightThumb.addOrReplaceChild("beast_right_thumb_claw",CubeListBuilder.create().texOffs(112,74).addBox(-0.5F,0,-0.5F,1,2,1).texOffs(142,74).addBox(-0.5F,1.7F,-0.5F,1,1,1,new CubeDeformation(-0.15F)).texOffs(146,74).addBox(-0.5F,2.4F,-0.5F,1,1,1,new CubeDeformation(-0.3F)),PartPose.offsetAndRotation(0,3,0,-0.5F,0,0));
        PartDefinition rightFingers=rightHand.addOrReplaceChild("right_fingers",CubeListBuilder.create(),PartPose.offset(0,2,0));
        PartDefinition rightClaws=rightFingers.addOrReplaceChild("right_claws",CubeListBuilder.create(),PartPose.offset(0,1,0));
        rightClaws.addOrReplaceChild("beast_right_claws",CubeListBuilder.create(),PartPose.offset(0,0,0));
        PartDefinition beastRightFingers=rightFingers.addOrReplaceChild("beast_right_fingers",CubeListBuilder.create(),PartPose.offset(0,0,0));
        PartDefinition beastRightFinger0=beastRightFingers.addOrReplaceChild("beast_right_finger0",CubeListBuilder.create().texOffs(202,63).addBox(-0.5F,0,-0.5F,1,4,1),PartPose.offsetAndRotation(-2,0,0,0,0,0.3F));
        PartDefinition beastRightFinger0Tip=beastRightFinger0.addOrReplaceChild("beast_right_finger0_tip",CubeListBuilder.create().texOffs(124,74).addBox(-0.5F,0,-0.5F,1,2,1),PartPose.offsetAndRotation(0,4,0,-0.3F,0,0));
        beastRightFinger0Tip.addOrReplaceChild("beast_right_claw0",CubeListBuilder.create().texOffs(112,74).addBox(-0.5F,0,-0.5F,1,2,1).texOffs(116,74).addBox(-0.5F,1.7F,-0.5F,1,2,1,new CubeDeformation(-0.15F)).texOffs(120,74).addBox(-0.5F,3.4F,-0.5F,1,2,1,new CubeDeformation(-0.3F)),PartPose.offsetAndRotation(0,2,0,-0.4F,0,0));
        PartDefinition beastRightFinger1=beastRightFingers.addOrReplaceChild("beast_right_finger1",CubeListBuilder.create().texOffs(202,63).addBox(-0.5F,0,-0.5F,1,4,1),PartPose.offset(0,0,0));
        PartDefinition beastRightFinger1Tip=beastRightFinger1.addOrReplaceChild("beast_right_finger1_tip",CubeListBuilder.create().texOffs(124,74).addBox(-0.5F,0,-0.5F,1,2,1),PartPose.offsetAndRotation(0,4,0,-0.3F,0,0));
        beastRightFinger1Tip.addOrReplaceChild("beast_right_claw1",CubeListBuilder.create().texOffs(112,74).addBox(-0.5F,0,-0.5F,1,2,1).texOffs(116,74).addBox(-0.5F,1.7F,-0.5F,1,2,1,new CubeDeformation(-0.15F)).texOffs(120,74).addBox(-0.5F,3.4F,-0.5F,1,2,1,new CubeDeformation(-0.3F)),PartPose.offsetAndRotation(0,2,0,-0.4F,0,0));
        PartDefinition beastRightFinger2=beastRightFingers.addOrReplaceChild("beast_right_finger2",CubeListBuilder.create().texOffs(202,63).addBox(-0.5F,0,-0.5F,1,4,1),PartPose.offsetAndRotation(2,0,0,0,0,-0.3F));
        PartDefinition beastRightFinger2Tip=beastRightFinger2.addOrReplaceChild("beast_right_finger2_tip",CubeListBuilder.create().texOffs(124,74).addBox(-0.5F,0,-0.5F,1,2,1),PartPose.offsetAndRotation(0,4,0,-0.3F,0,0));
        beastRightFinger2Tip.addOrReplaceChild("beast_right_claw2",CubeListBuilder.create().texOffs(112,74).addBox(-0.5F,0,-0.5F,1,2,1).texOffs(116,74).addBox(-0.5F,1.7F,-0.5F,1,2,1,new CubeDeformation(-0.15F)).texOffs(120,74).addBox(-0.5F,3.4F,-0.5F,1,2,1,new CubeDeformation(-0.3F)),PartPose.offsetAndRotation(0,2,0,-0.4F,0,0));
        PartDefinition leftArm=body.addOrReplaceChild("left_arm",CubeListBuilder.create(),PartPose.offset(5,-8,0));
        leftArm.addOrReplaceChild("man_left_arm_f0",CubeListBuilder.create().mirror().texOffs(124,70).addBox(-1,0,0,2,3,1),PartPose.offset(2,-2,-2));
        leftArm.addOrReplaceChild("man_left_arm_f1",CubeListBuilder.create().mirror().texOffs(62,74).addBox(-1,0,0,2,2,1),PartPose.offset(2,1,-2));
        leftArm.addOrReplaceChild("man_left_arm_f2",CubeListBuilder.create().mirror().texOffs(130,70).addBox(-1,0,0,2,3,1),PartPose.offset(0,-2,-2));
        leftArm.addOrReplaceChild("man_left_arm_f3",CubeListBuilder.create().mirror().texOffs(68,74).addBox(-1,0,0,2,2,1),PartPose.offset(0,1,-2));
        leftArm.addOrReplaceChild("man_left_arm_b4",CubeListBuilder.create().mirror().texOffs(50,74).addBox(-1,0,-1,2,2,1),PartPose.offset(0,-2,2));
        leftArm.addOrReplaceChild("man_left_arm_b5",CubeListBuilder.create().mirror().texOffs(112,70).addBox(-1,0,-1,2,3,1),PartPose.offset(0,0,2));
        leftArm.addOrReplaceChild("man_left_arm_b6",CubeListBuilder.create().mirror().texOffs(56,74).addBox(-1,0,-1,2,2,1),PartPose.offset(2,-2,2));
        leftArm.addOrReplaceChild("man_left_arm_b7",CubeListBuilder.create().mirror().texOffs(118,70).addBox(-1,0,-1,2,3,1),PartPose.offset(2,0,2));
        leftArm.addOrReplaceChild("man_left_arm_r8",CubeListBuilder.create().mirror().texOffs(12,63).addBox(-1,0,-1,1,5,2),PartPose.offset(3,-2,0));
        leftArm.addOrReplaceChild("man_left_arm_l9",CubeListBuilder.create().mirror().texOffs(6,63).addBox(0,0,-1,1,5,2),PartPose.offset(-1,-2,0));
        leftArm.addOrReplaceChild("man_left_arm_t10",CubeListBuilder.create().mirror().texOffs(16,74).addBox(-1,0,-1,2,1,2),PartPose.offset(1,-2,0));
        leftArm.addOrReplaceChild("man_left_jacket",CubeListBuilder.create().mirror().texOffs(16,46).addBox(-1,-2,-2,4,5,4,new CubeDeformation(0.25F)),PartPose.offset(0,0,0));
        leftArm.addOrReplaceChild("beast_left_arm",CubeListBuilder.create().mirror().texOffs(190,55).addBox(-1.5F,-1,-1.5F,5,4,3).texOffs(74,46).addBox(-0.5F,-2,-1.5F,3,6,3).texOffs(0,46).addBox(-0.5F,-1,-2.5F,3,4,5)
                .texOffs(216,46).addBox(-1,3,-2,4,4,4).texOffs(206,55).addBox(-0.5F,6,-1.5F,3,4,3).texOffs(176,46).addBox(-1.5F,-2,-2.5F,5,3,5),PartPose.offset(0,0,0));
        PartDefinition leftForearm=leftArm.addOrReplaceChild("left_forearm",CubeListBuilder.create(),PartPose.offset(0,3,0));
        leftForearm.addOrReplaceChild("man_left_forearm_f0",CubeListBuilder.create().mirror().texOffs(86,74).addBox(-1,0,0,2,2,1),PartPose.offset(2,0,-2));
        leftForearm.addOrReplaceChild("man_left_forearm_f1",CubeListBuilder.create().mirror().texOffs(148,70).addBox(-1,0,0,2,3,1),PartPose.offset(2,2,-2));
        leftForearm.addOrReplaceChild("man_left_forearm_f2",CubeListBuilder.create().mirror().texOffs(92,74).addBox(-1,0,0,2,2,1),PartPose.offset(0,0,-2));
        leftForearm.addOrReplaceChild("man_left_forearm_f3",CubeListBuilder.create().mirror().texOffs(154,70).addBox(-1,0,0,2,3,1),PartPose.offset(0,2,-2));
        leftForearm.addOrReplaceChild("man_left_forearm_b4",CubeListBuilder.create().mirror().texOffs(136,70).addBox(-1,0,-1,2,3,1),PartPose.offset(0,0,2));
        leftForearm.addOrReplaceChild("man_left_forearm_b5",CubeListBuilder.create().mirror().texOffs(74,74).addBox(-1,0,-1,2,2,1),PartPose.offset(0,3,2));
        leftForearm.addOrReplaceChild("man_left_forearm_b6",CubeListBuilder.create().mirror().texOffs(142,70).addBox(-1,0,-1,2,3,1),PartPose.offset(2,0,2));
        leftForearm.addOrReplaceChild("man_left_forearm_b7",CubeListBuilder.create().mirror().texOffs(80,74).addBox(-1,0,-1,2,2,1),PartPose.offset(2,3,2));
        leftForearm.addOrReplaceChild("man_left_forearm_r8",CubeListBuilder.create().mirror().texOffs(196,63).addBox(-1,0,-1,1,3,2),PartPose.offset(3,0,0));
        leftForearm.addOrReplaceChild("man_left_forearm_r9",CubeListBuilder.create().mirror().texOffs(166,70).addBox(-1,0,-1,1,2,2),PartPose.offset(3,3,0));
        leftForearm.addOrReplaceChild("man_left_forearm_l10",CubeListBuilder.create().mirror().texOffs(160,70).addBox(0,0,-1,1,2,2),PartPose.offset(-1,0,0));
        leftForearm.addOrReplaceChild("man_left_forearm_l11",CubeListBuilder.create().mirror().texOffs(190,63).addBox(0,0,-1,1,3,2),PartPose.offset(-1,2,0));
        leftForearm.addOrReplaceChild("man_left_jacket_cuff",CubeListBuilder.create().mirror().texOffs(32,46).addBox(-1,0,-2,4,5,4,new CubeDeformation(0.25F)),PartPose.offset(0,0,0));
        leftForearm.addOrReplaceChild("beast_left_forearm",CubeListBuilder.create().mirror().texOffs(116,63).addBox(-1.5F,-1,-1,3,2,3).texOffs(48,46).addBox(-2,0,-1.5F,4,6,3).texOffs(98,46).addBox(-1.5F,5,-1,3,7,2)
                .texOffs(244,55).addBox(1,1,-0.5F,1,5,2),PartPose.offset(0,0,0));
        PartDefinition leftHand=leftForearm.addOrReplaceChild("left_hand",CubeListBuilder.create(),PartPose.offset(0,5,0));
        leftHand.addOrReplaceChild("man_left_hand",CubeListBuilder.create().mirror().texOffs(18,63).addBox(-1,0,-2,4,2,4),PartPose.offset(0,0,0));
        PartDefinition beastLeftHand=leftHand.addOrReplaceChild("beast_left_hand",CubeListBuilder.create().mirror().texOffs(34,63).addBox(-2.5F,0,-1,5,4,2),PartPose.offset(0,0,0));
        PartDefinition beastLeftThumb=beastLeftHand.addOrReplaceChild("beast_left_thumb",CubeListBuilder.create().mirror().texOffs(202,70).addBox(-0.5F,0,-0.5F,1,3,1),PartPose.offsetAndRotation(-2.5F,1.5F,-0.5F,-0.4F,0,-0.5F));
        beastLeftThumb.addOrReplaceChild("beast_left_thumb_claw",CubeListBuilder.create().mirror().texOffs(112,74).addBox(-0.5F,0,-0.5F,1,2,1).texOffs(142,74).addBox(-0.5F,1.7F,-0.5F,1,1,1,new CubeDeformation(-0.15F)).texOffs(146,74).addBox(-0.5F,2.4F,-0.5F,1,1,1,new CubeDeformation(-0.3F)),PartPose.offsetAndRotation(0,3,0,-0.5F,0,0));
        PartDefinition leftFingers=leftHand.addOrReplaceChild("left_fingers",CubeListBuilder.create(),PartPose.offset(0,2,0));
        PartDefinition leftClaws=leftFingers.addOrReplaceChild("left_claws",CubeListBuilder.create(),PartPose.offset(0,1,0));
        leftClaws.addOrReplaceChild("beast_left_claws",CubeListBuilder.create(),PartPose.offset(0,0,0));
        PartDefinition beastLeftFingers=leftFingers.addOrReplaceChild("beast_left_fingers",CubeListBuilder.create(),PartPose.offset(0,0,0));
        PartDefinition beastLeftFinger0=beastLeftFingers.addOrReplaceChild("beast_left_finger0",CubeListBuilder.create().mirror().texOffs(202,63).addBox(-0.5F,0,-0.5F,1,4,1),PartPose.offsetAndRotation(2,0,0,0,0,-0.3F));
        PartDefinition beastLeftFinger0Tip=beastLeftFinger0.addOrReplaceChild("beast_left_finger0_tip",CubeListBuilder.create().mirror().texOffs(124,74).addBox(-0.5F,0,-0.5F,1,2,1),PartPose.offsetAndRotation(0,4,0,-0.3F,0,0));
        beastLeftFinger0Tip.addOrReplaceChild("beast_left_claw0",CubeListBuilder.create().mirror().texOffs(112,74).addBox(-0.5F,0,-0.5F,1,2,1).texOffs(116,74).addBox(-0.5F,1.7F,-0.5F,1,2,1,new CubeDeformation(-0.15F)).texOffs(120,74).addBox(-0.5F,3.4F,-0.5F,1,2,1,new CubeDeformation(-0.3F)),PartPose.offsetAndRotation(0,2,0,-0.4F,0,0));
        PartDefinition beastLeftFinger1=beastLeftFingers.addOrReplaceChild("beast_left_finger1",CubeListBuilder.create().mirror().texOffs(202,63).addBox(-0.5F,0,-0.5F,1,4,1),PartPose.offset(0,0,0));
        PartDefinition beastLeftFinger1Tip=beastLeftFinger1.addOrReplaceChild("beast_left_finger1_tip",CubeListBuilder.create().mirror().texOffs(124,74).addBox(-0.5F,0,-0.5F,1,2,1),PartPose.offsetAndRotation(0,4,0,-0.3F,0,0));
        beastLeftFinger1Tip.addOrReplaceChild("beast_left_claw1",CubeListBuilder.create().mirror().texOffs(112,74).addBox(-0.5F,0,-0.5F,1,2,1).texOffs(116,74).addBox(-0.5F,1.7F,-0.5F,1,2,1,new CubeDeformation(-0.15F)).texOffs(120,74).addBox(-0.5F,3.4F,-0.5F,1,2,1,new CubeDeformation(-0.3F)),PartPose.offsetAndRotation(0,2,0,-0.4F,0,0));
        PartDefinition beastLeftFinger2=beastLeftFingers.addOrReplaceChild("beast_left_finger2",CubeListBuilder.create().mirror().texOffs(202,63).addBox(-0.5F,0,-0.5F,1,4,1),PartPose.offsetAndRotation(-2,0,0,0,0,0.3F));
        PartDefinition beastLeftFinger2Tip=beastLeftFinger2.addOrReplaceChild("beast_left_finger2_tip",CubeListBuilder.create().mirror().texOffs(124,74).addBox(-0.5F,0,-0.5F,1,2,1),PartPose.offsetAndRotation(0,4,0,-0.3F,0,0));
        beastLeftFinger2Tip.addOrReplaceChild("beast_left_claw2",CubeListBuilder.create().mirror().texOffs(112,74).addBox(-0.5F,0,-0.5F,1,2,1).texOffs(116,74).addBox(-0.5F,1.7F,-0.5F,1,2,1,new CubeDeformation(-0.15F)).texOffs(120,74).addBox(-0.5F,3.4F,-0.5F,1,2,1,new CubeDeformation(-0.3F)),PartPose.offsetAndRotation(0,2,0,-0.4F,0,0));
        leftHand.addOrReplaceChild("beast_held",CubeListBuilder.create().texOffs(196,0).addBox(-2,0,-1,4,9,3),PartPose.offset(0,2,0));
        PartDefinition rightLeg=hips.addOrReplaceChild("right_leg",CubeListBuilder.create(),PartPose.offset(-2,0,0));
        rightLeg.addOrReplaceChild("man_right_leg",CubeListBuilder.create().texOffs(210,27).addBox(-2,0,-2,4,6,4),PartPose.offset(0,0,0));
        rightLeg.addOrReplaceChild("beast_right_leg",CubeListBuilder.create().texOffs(174,27).addBox(-3,0,-2,6,6,4).texOffs(180,0).addBox(-2,-1,-2,4,8,4).texOffs(160,0).addBox(-2,0,-3,4,6,6)
                .texOffs(178,37).addBox(-3,7,-3,6,3,6).texOffs(224,37).addBox(-2.5F,6,-2.5F,5,4,5),PartPose.offset(0,0,0));
        PartDefinition rightShin=rightLeg.addOrReplaceChild("right_shin",CubeListBuilder.create(),PartPose.offset(0,6,0));
        rightShin.addOrReplaceChild("man_right_shin_f0",CubeListBuilder.create().texOffs(172,70).addBox(-1,0,0,2,3,1),PartPose.offset(-1,0,-2));
        rightShin.addOrReplaceChild("man_right_shin_f1",CubeListBuilder.create().texOffs(178,70).addBox(-1,0,0,2,3,1),PartPose.offset(-1,3,-2));
        rightShin.addOrReplaceChild("man_right_shin_f2",CubeListBuilder.create().texOffs(184,70).addBox(-1,0,0,2,3,1),PartPose.offset(1,0,-2));
        rightShin.addOrReplaceChild("man_right_shin_f3",CubeListBuilder.create().texOffs(190,70).addBox(-1,0,0,2,3,1),PartPose.offset(1,3,-2));
        rightShin.addOrReplaceChild("man_right_shin_b4",CubeListBuilder.create().texOffs(218,55).addBox(-2,0,-1,4,6,1),PartPose.offset(0,0,2));
        rightShin.addOrReplaceChild("man_right_shin_r5",CubeListBuilder.create().texOffs(40,55).addBox(0,0,-1,1,6,2),PartPose.offset(-2,0,0));
        rightShin.addOrReplaceChild("man_right_shin_l6",CubeListBuilder.create().texOffs(110,63).addBox(-1,0,-1,1,4,2),PartPose.offset(2,0,0));
        rightShin.addOrReplaceChild("man_right_shin_l7",CubeListBuilder.create().texOffs(196,70).addBox(-1,0,-1,1,2,2),PartPose.offset(2,4,0));
        rightShin.addOrReplaceChild("beast_right_shin",CubeListBuilder.create().texOffs(232,46).addBox(-2,0,-2,4,4,4).texOffs(0,55).addBox(-1.5F,3,-1.5F,3,5,3).texOffs(196,46).addBox(-2.5F,0,-2.5F,5,3,5)
                .texOffs(160,63).addBox(-1.5F,1,2,3,4,1),PartPose.offset(0,0,0));
        PartDefinition rightFoot=rightShin.addOrReplaceChild("right_foot",CubeListBuilder.create(),PartPose.offset(0,6,0));
        rightFoot.addOrReplaceChild("beast_right_foot",CubeListBuilder.create().texOffs(86,46).addBox(-1.5F,0,-1.5F,3,6,3).texOffs(140,55).addBox(-2,6,-4,4,2,5).texOffs(150,74).addBox(-2,7,-5,1,1,1)
                .texOffs(150,74).addBox(-1,7,-5,1,1,1).texOffs(150,74).addBox(0,7,-5,1,1,1).texOffs(150,74).addBox(1,7,-5,1,1,1),PartPose.offset(0,0,0));
        PartDefinition leftLeg=hips.addOrReplaceChild("left_leg",CubeListBuilder.create(),PartPose.offset(2,0,0));
        leftLeg.addOrReplaceChild("man_left_leg",CubeListBuilder.create().mirror().texOffs(210,27).addBox(-2,0,-2,4,6,4),PartPose.offset(0,0,0));
        leftLeg.addOrReplaceChild("beast_left_leg",CubeListBuilder.create().mirror().texOffs(174,27).addBox(-3,0,-2,6,6,4).texOffs(180,0).addBox(-2,-1,-2,4,8,4).texOffs(160,0).addBox(-2,0,-3,4,6,6)
                .texOffs(178,37).addBox(-3,7,-3,6,3,6).texOffs(224,37).addBox(-2.5F,6,-2.5F,5,4,5),PartPose.offset(0,0,0));
        PartDefinition leftShin=leftLeg.addOrReplaceChild("left_shin",CubeListBuilder.create(),PartPose.offset(0,6,0));
        leftShin.addOrReplaceChild("man_left_shin_f0",CubeListBuilder.create().mirror().texOffs(172,70).addBox(-1,0,0,2,3,1),PartPose.offset(1,0,-2));
        leftShin.addOrReplaceChild("man_left_shin_f1",CubeListBuilder.create().mirror().texOffs(178,70).addBox(-1,0,0,2,3,1),PartPose.offset(1,3,-2));
        leftShin.addOrReplaceChild("man_left_shin_f2",CubeListBuilder.create().mirror().texOffs(184,70).addBox(-1,0,0,2,3,1),PartPose.offset(-1,0,-2));
        leftShin.addOrReplaceChild("man_left_shin_f3",CubeListBuilder.create().mirror().texOffs(190,70).addBox(-1,0,0,2,3,1),PartPose.offset(-1,3,-2));
        leftShin.addOrReplaceChild("man_left_shin_b4",CubeListBuilder.create().mirror().texOffs(218,55).addBox(-2,0,-1,4,6,1),PartPose.offset(0,0,2));
        leftShin.addOrReplaceChild("man_left_shin_r5",CubeListBuilder.create().mirror().texOffs(40,55).addBox(-1,0,-1,1,6,2),PartPose.offset(2,0,0));
        leftShin.addOrReplaceChild("man_left_shin_l6",CubeListBuilder.create().mirror().texOffs(110,63).addBox(0,0,-1,1,4,2),PartPose.offset(-2,0,0));
        leftShin.addOrReplaceChild("man_left_shin_l7",CubeListBuilder.create().mirror().texOffs(196,70).addBox(0,0,-1,1,2,2),PartPose.offset(-2,4,0));
        leftShin.addOrReplaceChild("beast_left_shin",CubeListBuilder.create().mirror().texOffs(232,46).addBox(-2,0,-2,4,4,4).texOffs(0,55).addBox(-1.5F,3,-1.5F,3,5,3).texOffs(196,46).addBox(-2.5F,0,-2.5F,5,3,5)
                .texOffs(160,63).addBox(-1.5F,1,2,3,4,1),PartPose.offset(0,0,0));
        PartDefinition leftFoot=leftShin.addOrReplaceChild("left_foot",CubeListBuilder.create(),PartPose.offset(0,6,0));
        leftFoot.addOrReplaceChild("beast_left_foot",CubeListBuilder.create().mirror().texOffs(86,46).addBox(-1.5F,0,-1.5F,3,6,3).texOffs(140,55).addBox(-2,6,-4,4,2,5).texOffs(150,74).addBox(1,7,-5,1,1,1)
                .texOffs(150,74).addBox(0,7,-5,1,1,1).texOffs(150,74).addBox(-1,7,-5,1,1,1).texOffs(150,74).addBox(-2,7,-5,1,1,1),PartPose.offset(0,0,0));
        // </parts>
        return LayerDefinition.create(mesh,256,256);
    }
    // <joints: written by tools/draw_daniel.py; change them there>
    private static final String[] JOINTS={"hips","body","neck","head","jaw","right_ear","left_ear","right_arm","right_forearm","right_hand","right_fingers","right_claws","left_arm","left_forearm","left_hand","left_fingers","left_claws","right_leg","right_shin","right_foot","left_leg","left_shin","left_foot"};
    private static final float[][] MAN={{0,-12,0,0,0,0},{0,-2,0,0,0,0},{0,-9,0,0,0,0},{0,-1,0,0,0,0},{0,0,-2,0,0,0},{-3,-4,0,0,0,0},{3,-4,0,0,0,0},{-5,-8,0,0,0,0},{0,3,0,0,0,0},{0,5,0,0,0,0},{0,2,0,0,0,0},{0,1,0,0,0,0},{5,-8,0,0,0,0},{0,3,0,0,0,0},{0,5,0,0,0,0},{0,2,0,0,0,0},{0,1,0,0,0,0},{-2,0,0,0,0,0},{0,6,0,0,0,0},{0,6,0,0,0,0},{2,0,0,0,0,0},{0,6,0,0,0,0},{0,6,0,0,0,0}},
        BEAST={{0,-22.778F,1,0,0,0},{0,-3,0,0.6F,0,0},{0,-15,-3,-0.85F,0,0},{0,-3,-2,0.3F,0,0},{0,1,-4,0,0,0},{-2,-5,0,-0.25F,0,-0.22F},{2,-5,0,-0.25F,0,0.22F},{-8,-13.5F,-1,-0.75F,0,0.05F},{-1,10,0,-0.3F,0,0},{0,12,0,0,0,0},{0,4,0,0.1F,0,0},{0,4,0,0,0,0},{8,-13.5F,-1,-0.75F,0,-0.05F},{1,10,0,-0.3F,0,0},{0,12,0,0,0,0},{0,4,0,0.1F,0,0},{0,4,0,0,0,0},{-3.5F,0,0,-0.45F,0,0.05F},{0,9,0,1.05F,0,0},{0,8,0,-0.6F,0,0},{3.5F,0,0,-0.45F,0,-0.05F},{0,9,0,1.05F,0,0},{0,8,0,-0.6F,0,0}};
    private static final Map<String,String[]> CHILDREN=new HashMap<>();
    static{
        CHILDREN.put("root",new String[]{"hips"});
        CHILDREN.put("hips",new String[]{"beast_hips","body","right_leg","left_leg"});
        CHILDREN.put("body",new String[]{"man_jacket","man_body_f0","man_body_f1","man_body_f2","man_body_f3","man_body_f4","man_body_f5","man_body_f6","man_body_f7","man_body_f8","man_body_b9","man_body_b10","man_body_b11","man_body_b12","man_body_b13","man_body_b14","man_body_r15","man_body_r16","man_body_l17","man_body_l18","man_body_t19","man_body_t20","man_sinew","beast_body","neck","right_arm","left_arm"});
        CHILDREN.put("beast_body",new String[]{"beast_mane0","beast_mane1","beast_mane2","beast_mane3r","beast_mane3l","beast_mane4r","beast_mane4l","beast_mane5r","beast_mane5l"});
        CHILDREN.put("neck",new String[]{"beast_neck","head"});
        CHILDREN.put("beast_neck",new String[]{"beast_ruff0","beast_ruff1r","beast_ruff1l","beast_ruff2r","beast_ruff2l"});
        CHILDREN.put("head",new String[]{"man_head","beast_head","jaw","right_ear","left_ear"});
        CHILDREN.put("man_head",new String[]{"man_head_f0","man_head_f1","man_head_f2","man_head_f3","man_head_f4","man_head_f5","man_head_b6","man_head_b7","man_head_r8","man_head_r9","man_head_l10","man_head_l11","man_head_t12","man_head_t13","man_head_t14","man_head_t15"});
        CHILDREN.put("beast_head",new String[]{"beast_crest0","beast_crest1r","beast_crest1l"});
        CHILDREN.put("jaw",new String[]{"man_jaw","beast_jaw"});
        CHILDREN.put("right_ear",new String[]{"beast_right_ear"});
        CHILDREN.put("left_ear",new String[]{"beast_left_ear"});
        CHILDREN.put("right_arm",new String[]{"man_right_arm_f0","man_right_arm_f1","man_right_arm_f2","man_right_arm_f3","man_right_arm_b4","man_right_arm_b5","man_right_arm_b6","man_right_arm_b7","man_right_arm_r8","man_right_arm_l9","man_right_arm_t10","man_right_jacket","beast_right_arm","right_forearm"});
        CHILDREN.put("right_forearm",new String[]{"man_right_forearm_f0","man_right_forearm_f1","man_right_forearm_f2","man_right_forearm_f3","man_right_forearm_b4","man_right_forearm_b5","man_right_forearm_b6","man_right_forearm_b7","man_right_forearm_r8","man_right_forearm_r9","man_right_forearm_l10","man_right_forearm_l11","man_right_jacket_cuff","beast_right_forearm","right_hand"});
        CHILDREN.put("right_hand",new String[]{"man_right_hand","beast_right_hand","right_fingers"});
        CHILDREN.put("beast_right_hand",new String[]{"beast_right_thumb"});
        CHILDREN.put("beast_right_thumb",new String[]{"beast_right_thumb_claw"});
        CHILDREN.put("right_fingers",new String[]{"right_claws","beast_right_fingers"});
        CHILDREN.put("right_claws",new String[]{"beast_right_claws"});
        CHILDREN.put("beast_right_fingers",new String[]{"beast_right_finger0","beast_right_finger1","beast_right_finger2"});
        CHILDREN.put("beast_right_finger0",new String[]{"beast_right_finger0_tip"});
        CHILDREN.put("beast_right_finger0_tip",new String[]{"beast_right_claw0"});
        CHILDREN.put("beast_right_finger1",new String[]{"beast_right_finger1_tip"});
        CHILDREN.put("beast_right_finger1_tip",new String[]{"beast_right_claw1"});
        CHILDREN.put("beast_right_finger2",new String[]{"beast_right_finger2_tip"});
        CHILDREN.put("beast_right_finger2_tip",new String[]{"beast_right_claw2"});
        CHILDREN.put("left_arm",new String[]{"man_left_arm_f0","man_left_arm_f1","man_left_arm_f2","man_left_arm_f3","man_left_arm_b4","man_left_arm_b5","man_left_arm_b6","man_left_arm_b7","man_left_arm_r8","man_left_arm_l9","man_left_arm_t10","man_left_jacket","beast_left_arm","left_forearm"});
        CHILDREN.put("left_forearm",new String[]{"man_left_forearm_f0","man_left_forearm_f1","man_left_forearm_f2","man_left_forearm_f3","man_left_forearm_b4","man_left_forearm_b5","man_left_forearm_b6","man_left_forearm_b7","man_left_forearm_r8","man_left_forearm_r9","man_left_forearm_l10","man_left_forearm_l11","man_left_jacket_cuff","beast_left_forearm","left_hand"});
        CHILDREN.put("left_hand",new String[]{"man_left_hand","beast_left_hand","left_fingers","beast_held"});
        CHILDREN.put("beast_left_hand",new String[]{"beast_left_thumb"});
        CHILDREN.put("beast_left_thumb",new String[]{"beast_left_thumb_claw"});
        CHILDREN.put("left_fingers",new String[]{"left_claws","beast_left_fingers"});
        CHILDREN.put("left_claws",new String[]{"beast_left_claws"});
        CHILDREN.put("beast_left_fingers",new String[]{"beast_left_finger0","beast_left_finger1","beast_left_finger2"});
        CHILDREN.put("beast_left_finger0",new String[]{"beast_left_finger0_tip"});
        CHILDREN.put("beast_left_finger0_tip",new String[]{"beast_left_claw0"});
        CHILDREN.put("beast_left_finger1",new String[]{"beast_left_finger1_tip"});
        CHILDREN.put("beast_left_finger1_tip",new String[]{"beast_left_claw1"});
        CHILDREN.put("beast_left_finger2",new String[]{"beast_left_finger2_tip"});
        CHILDREN.put("beast_left_finger2_tip",new String[]{"beast_left_claw2"});
        CHILDREN.put("right_leg",new String[]{"man_right_leg","beast_right_leg","right_shin"});
        CHILDREN.put("right_shin",new String[]{"man_right_shin_f0","man_right_shin_f1","man_right_shin_f2","man_right_shin_f3","man_right_shin_b4","man_right_shin_r5","man_right_shin_l6","man_right_shin_l7","beast_right_shin","right_foot"});
        CHILDREN.put("right_foot",new String[]{"beast_right_foot"});
        CHILDREN.put("left_leg",new String[]{"man_left_leg","beast_left_leg","left_shin"});
        CHILDREN.put("left_shin",new String[]{"man_left_shin_f0","man_left_shin_f1","man_left_shin_f2","man_left_shin_f3","man_left_shin_b4","man_left_shin_r5","man_left_shin_l6","man_left_shin_l7","beast_left_shin","left_foot"});
        CHILDREN.put("left_foot",new String[]{"beast_left_foot"});
    }
    // </joints>

    private static float smooth(float a,float b,float v){float k=Mth.clamp((v-a)/(b-a),0,1);return k*k*(3-2*k);}

    @Override public void setupAnim(DanielEntity e,float swing,float amount,float age,float yaw,float pitch){
        pose(e.form(),e.act(),e.actAge()+(age-(int)age),e.change(),e.jacket(),e.holding(),swing,amount,age,yaw,pitch);
    }
    private float twitchAt;private boolean holdingNow;
    /** The whole pose from plain values, so it can be drawn without an entity (DanielVisualProof). */
    public void pose(int form,int act,float t,float change,boolean jacketOn,boolean holding,float swing,float amount,float age,float yaw,float pitch){
        root.getAllParts().forEach(ModelPart::resetPose);twitchAt=change;holdingNow=holding;
        float c=form==DanielEntity.HUMAN?0:form==DanielEntity.BEAST||form==DanielEntity.DEAD?1:change;
        // Where the joints are: the man's places, the beast's, or between.
        float k=smooth(.12F,.9F,c);
        for(int i=0;i<joints.length;i++){var j=joints[i];if(j==null)continue;float[] a=MAN[i],b=BEAST[i];
            j.x=Mth.lerp(k,a[0],b[0]);j.y=Mth.lerp(k,a[1],b[1]);j.z=Mth.lerp(k,a[2],b[2]);j.xRot=Mth.lerp(k,a[3],b[3]);j.yRot=Mth.lerp(k,a[4],b[4]);j.zRot=Mth.lerp(k,a[5],b[5]);}
        // Whose boxes are drawn, and how big.
        float stretch=1+.14F*smooth(.25F,.75F,c);boolean manShown=c<.82F;
        for(var p:man){p.visible=manShown;if(tiles.containsKey(p))continue;p.xScale=p.zScale=stretch;p.yScale=1+.06F*smooth(.25F,.75F,c);}
        for(var p:jacket){p.visible=jacketOn&&c<.04F;}
        for(var p:beast){float start=talons.contains(p)?.08F:locks.contains(p)?.22F:legs.contains(p)?.4F:rightBeast.contains(p)?.06F:headBeast.contains(p)?.3F:.14F;float g=smooth(start,.95F,c);p.visible=c>start;float s=.5F+.5F*g;p.xScale=p.yScale=p.zScale=s;}
        if(c>0&&c<1)tearing(c);
        if(held!=null)held.visible=holding&&form==DanielEntity.BEAST;
        boolean walking=amount>.05F;float w=swing*.6662F;float a=Math.min(1,amount);
        if(form==DanielEntity.HUMAN)man(act,t,w,a,yaw,pitch);
        else if(form==DanielEntity.CHANGING)changing(c,t,age,w,a);
        else if(form==DanielEntity.DEAD)lie();
        else beast(act,t,w,a,walking,yaw,pitch);
    }

    // ------------------------------------------------------------------------------------------------ the man
    private void man(int act,float t,float w,float a,float yaw,float pitch){
        head.yRot=yaw*Mth.DEG_TO_RAD;head.xRot=pitch*Mth.DEG_TO_RAD;
        rightLeg.xRot=Mth.cos(w)*1.2F*a;leftLeg.xRot=Mth.cos(w+Mth.PI)*1.2F*a;rightShin.xRot=Math.max(0,-Mth.sin(w))*.6F*a;leftShin.xRot=Math.max(0,Mth.sin(w))*.6F*a;
        rightArm.xRot=Mth.cos(w+Mth.PI)*.8F*a;leftArm.xRot=Mth.cos(w)*.8F*a;rightForearm.xRot=-.15F;leftForearm.xRot=-.15F;
        switch(act){
            case DanielEntity.DANCE->{float s=t*.22F;hips.x+=Mth.sin(s)*1.2F;body.zRot=Mth.sin(s)*.12F;rightArm.xRot=-1.2F+Mth.sin(s*2)*.5F;leftArm.xRot=-1.2F-Mth.sin(s*2)*.5F;
                rightArm.zRot=.3F;leftArm.zRot=-.3F;rightForearm.xRot=-.9F;leftForearm.xRot=-.9F;rightLeg.xRot=Mth.sin(s)*.35F;leftLeg.xRot=-Mth.sin(s)*.35F;head.zRot=Mth.sin(s+.6F)*.1F;}
            case DanielEntity.PARTNER->{float s=t*.14F;hips.x+=Mth.sin(s)*.9F;rightArm.xRot=-1.3F;rightArm.zRot=-.25F;rightForearm.xRot=-.5F;leftArm.xRot=-.6F;leftArm.zRot=.55F;leftForearm.xRot=-1.2F;
                rightLeg.xRot=Mth.sin(s)*.25F;leftLeg.xRot=-Mth.sin(s)*.25F;body.zRot=Mth.sin(s)*.06F;}
            case DanielEntity.SIT->{sit();float s=t*.08F;head.xRot=-.1F+Mth.sin(s)*.04F;rightArm.xRot=-.55F;leftArm.xRot=-.55F;rightForearm.xRot=-.5F;leftForearm.xRot=-.5F;}
            case DanielEntity.LAUGH->{sit();float s=t*.9F;head.xRot=-.45F+Mth.sin(s)*.08F;body.xRot=-.12F+Mth.sin(s)*.05F;rightArm.xRot=-.7F;leftArm.xRot=-.4F;leftForearm.xRot=-.8F;}
            case DanielEntity.DRINK->{sit();float lift=Mth.clamp(t/10F,0,1);rightArm.xRot=-.6F-lift*.9F;rightArm.yRot=.35F*lift;rightForearm.xRot=-1.4F*lift-.3F;head.xRot=-.25F*lift;leftArm.xRot=-.55F;leftForearm.xRot=-.5F;}
            case DanielEntity.SWEAT->{sit();float s=t*.1F;rightArm.xRot=-2.3F;rightArm.yRot=.5F;rightForearm.xRot=-.9F+Mth.sin(s)*.15F;head.xRot=.15F;body.xRot=.08F;}
            case DanielEntity.CATCH->{float snap=Mth.clamp(t/2F,0,1);rightArm.xRot=-1.35F*snap;rightArm.yRot=-.35F*snap;rightForearm.xRot=-.2F;head.xRot=.35F;body.xRot=.1F;if(t>14)sit();}
            case DanielEntity.BACK->{float s=t*.6F;body.xRot=.35F+Mth.sin(s)*.04F;leftArm.xRot=.6F;leftArm.zRot=.4F;leftForearm.xRot=-1.6F;rightArm.xRot=-.9F+Mth.sin(s*1.7F)*.1F;rightArm.zRot=-.3F;
                head.xRot=-.2F;neck.xRot=Mth.sin(s*2.3F)*.05F;rightShin.xRot=.2F;leftShin.xRot=.2F;}
            case DanielEntity.BRACE->{body.xRot=.4F;rightArm.xRot=-1.2F;leftArm.xRot=-1.2F;}
            default->{float breath=Mth.sin(t*.06F)*.02F;body.xRot+=breath;}
        }
        // From the turn on, he cannot keep still: a shoulder, the fingers, the jaw go on their own.
        float twitch=twitchAt;
        if(twitch>0){float n=t*1.7F;rightArm.zRot+=Mth.sin(n*1.3F)*Mth.sin(n*.31F)*.18F*twitch*12;rightFingers.xRot+=Math.abs(Mth.sin(n*2.1F))*.6F*twitch*12;
            leftFingers.xRot+=Math.abs(Mth.sin(n*1.7F+1))*.5F*twitch*12;head.zRot+=Mth.sin(n*.9F)*Mth.sin(n*.23F)*.1F*twitch*12;}
    }
    /** Sitting on a folding chair: the hips down to its seat, the thighs out level, the shins down. */
    private void sit(){hips.y+=7.5F;rightLeg.xRot=-1.45F;leftLeg.xRot=-1.45F;rightShin.xRot=1.45F;leftShin.xRot=1.45F;rightLeg.yRot=.1F;leftLeg.yRot=-.1F;}

    // ------------------------------------------------------------------------------------------------ the change
    private void changing(float c,float t,float age,float w,float a){
        float n=age*.9F;
        // It comes in surges: the back bows, a shoulder goes up, the arms jerk out and the head goes back, with a laugh in it.
        float surge=Math.abs(Mth.sin(n*.37F))*Math.abs(Mth.sin(n*.13F+1));
        body.xRot+=.25F*c+surge*.25F;rightArm.zRot+=-.25F*surge-.15F*c;rightArm.xRot+=-.4F*surge;leftArm.xRot+=Mth.sin(n*.5F)*.2F;
        head.xRot+=-.5F*surge+.15F*c;head.zRot+=Mth.sin(n*.71F)*.12F;jaw.xRot+=.35F*surge+.1F*c;
        rightFingers.xRot+=.4F+Mth.sin(n*2.3F)*.3F;leftFingers.xRot+=.3F+Mth.sin(n*1.9F)*.3F;rightClaws.xRot+=.3F;leftClaws.xRot+=.3F;
        rightLeg.xRot+=Mth.cos(w)*.6F*a-.1F*surge;leftLeg.xRot+=Mth.cos(w+Mth.PI)*.6F*a;rightShin.xRot+=.25F*surge;leftShin.xRot+=.15F*surge;
        // The bones going: the right elbow bends back the wrong way; the left shoulder drops out of its socket; the spine cracks
        // forward; the neck pulls out long and the head is thrown back.
        float elbow=snap(c,.18F),shoulder=snap(c,.31F),spine=snap(c,.42F),neckGoes=snap(c,.54F);
        rightForearm.xRot+=1.1F*elbow;rightArm.zRot-=.2F*elbow;
        leftArm.y+=2.2F*shoulder;leftArm.zRot-=.55F*shoulder;leftArm.xRot+=.3F*shoulder;
        body.xRot+=.55F*spine;head.xRot-=.3F*spine;
        neck.z-=2.2F*neckGoes;neck.y-=1.2F*neckGoes;head.xRot-=.6F*neckGoes;jaw.xRot+=.4F*neckGoes;
        // Down against the stage, near the end: one knee to the floor.
        if(c>.5F&&c<.85F){float down=smooth(.5F,.62F,c)*(1-smooth(.78F,.85F,c));hips.y+=5*down;rightLeg.xRot-=1.1F*down;rightShin.xRot+=1.6F*down;leftLeg.xRot-=.3F*down;leftShin.xRot+=.4F*down;
            rightArm.xRot-=1.1F*down;rightForearm.xRot-=.5F*down;}
    }

    /**
     * The man's body giving way, which the joints' slow move from his places to the beast's does not show by itself. The claws come
     * out of his fingers first; his arms swell in the sleeves; the shirt tears down the front and its halves swing open and hang off
     * the shoulders as the chest comes through; the locks of the mane burst out through the back and grow to their length; his own
     * mouth and chin are wrenched down with the jaw and torn away as the muzzle pushes out; then his head is gone. Through it the
     * bones go one at a time, each a sudden wrong angle that eases (changing() adds them): an elbow, a shoulder, the spine, the neck.
     */
    private void tearing(float c){
        for(var p:talons){p.yScale*=.2F+.8F*smooth(.08F,.3F,c);}
        for(var p:locks){p.yScale*=smooth(.22F,.5F,c);p.xScale*=.6F+.4F*smooth(.22F,.5F,c);}
        for(var p:manHands){p.visible&=c<.3F;}
        // His skin: first the whole of him swells and pushes it out; then tile by tile it cracks loose, curls away from its top edge
        // and slides off, faster as it goes, crumpling, until it is gone and the beast is there under it.
        float bulge=.9F*smooth(.08F,.4F,c);
        for(var e:tiles.entrySet()){var p=e.getKey();float[] t=e.getValue();float start=t[3];
            // It hangs on: it barely leaves him, it sags, and then its own weight takes it down him.
            float crack=smooth(start-.08F,start,c),u=smooth(start,start+.3F,c),out=bulge+.3F*crack+.5F*u;
            p.x+=t[0]*out;p.y+=t[1]*out+11*u*u*u;p.z+=t[2]*out;
            // It only lifts at its foot, then hangs: a tile that turned far would stand out from his bent back like a quill.
            float curl=.5F*smooth(0,.5F,u);
            if(t[2]<0)p.xRot-=curl;else if(t[2]>0)p.xRot+=curl;else if(t[0]<0)p.zRot+=curl;else if(t[0]>0)p.zRot-=curl;else p.xRot+=.8F*u;
            p.yRot+=t[4]*u;float crumple=1-.35F*u;p.xScale*=crumple;p.zScale*=crumple;
            p.visible&=u<.9F;}
        if(sinew!=null){float rip=smooth(.3F,.5F,c);sinew.xScale*=1+6*rip;sinew.visible&=c>.32F&&c<.5F;}
        // His mouth and chin, wrenched down with the jaw and torn off as the muzzle pushes out.
        float wrench=smooth(.24F,.48F,c);
        if(manJaw!=null){manJaw.xRot+=.95F*wrench;manJaw.y+=1.8F*wrench;manJaw.zRot+=.2F*wrench;manJaw.visible&=c<.56F;}
    }
    /**
     * A tile of the man's skin from its name, man_<piece>_<face letter><n> (tools/draw_daniel.py): its outward direction, when it
     * goes (the arms first, then the chest, the head, the shins; each tile a little apart from its neighbours), and which way it
     * twists as it falls. A left limb's tiles are the right's mirrored, so their sides swap.
     */
    private static float[] tileOf(String n){
        if(!n.startsWith("man_")||n.contains("jacket"))return null;
        int cut=n.lastIndexOf('_');if(cut<0||cut+2>n.length())return null;
        char f=n.charAt(cut+1);String rest=n.substring(cut+2);
        if(rest.isEmpty()||!rest.chars().allMatch(Character::isDigit)||"fbrlt".indexOf(f)<0)return null;
        boolean left=n.contains("_left_");
        float x=f=='r'?(left?1:-1):f=='l'?(left?-1:1):0,y=f=='t'?-1:0,z=f=='f'?-1:f=='b'?1:0;
        float base=n.contains("_forearm_")?.2F:n.contains("_arm_")?.24F:n.startsWith("man_body")?.3F:n.startsWith("man_head")?.42F:.48F;
        int h=Math.abs(n.hashCode());
        return new float[]{x,y,z,base+(h%97)/97F*.16F,((h/97)%2==0?1:-1)*(.2F+(h%13)/13F*.4F)};
    }
    /** A bone going: nothing, then all at once a wrong angle, then easing off. */
    private static float snap(float c,float at){return smooth(at,at+.015F,c)*(1-smooth(at+.07F,at+.16F,c));}

    // ------------------------------------------------------------------------------------------------ the beast
    private void beast(int act,float t,float w,float a,boolean walking,float yaw,float pitch){
        head.yRot=Mth.clamp(yaw,-60,60)*Mth.DEG_TO_RAD*.7F;neck.yRot=Mth.clamp(yaw,-60,60)*Mth.DEG_TO_RAD*.3F;head.xRot+=pitch*Mth.DEG_TO_RAD*.5F;
        float breath=Mth.sin(t*.12F);body.xRot+=breath*.03F;jaw.xRot+=.08F+breath*.04F;
        // An uneven walk, upright and heavy.
        rightLeg.xRot+=Mth.cos(w)*.7F*a;leftLeg.xRot+=Mth.cos(w+Mth.PI)*.7F*a;rightShin.xRot+=Math.max(0,Mth.sin(w))*.5F*a;leftShin.xRot+=Math.max(0,-Mth.sin(w))*.5F*a;
        rightArm.xRot+=Mth.cos(w+Mth.PI)*.5F*a;leftArm.xRot+=Mth.cos(w)*.45F*a;
        switch(act){
            case DanielEntity.STALK->{body.xRot+=.25F;hips.y-=2;rightLeg.xRot-=.3F;leftLeg.xRot-=.3F;rightShin.xRot+=.4F;leftShin.xRot+=.4F;head.xRot-=.2F;rightArm.xRot-=.25F;leftArm.xRot-=.25F;
                rightEar.xRot-=.3F;leftEar.xRot-=.3F;jaw.xRot+=.1F;}
            case DanielEntity.WINDUP->{float p=Mth.clamp(t/12F,0,1);body.xRot+=.35F*p;hips.y-=3*p;rightLeg.xRot-=.6F*p;leftLeg.xRot-=.4F*p;rightShin.xRot+=.9F*p;leftShin.xRot+=.7F*p;
                rightArm.xRot+=.7F*p;leftArm.xRot+=.7F*p;rightArm.zRot-=.3F*p;leftArm.zRot+=.3F*p;head.xRot-=.35F*p;jaw.xRot+=.4F*p;rightEar.xRot-=.6F*p;leftEar.xRot-=.6F*p;}
            case DanielEntity.CHARGE_RUN,DanielEntity.RUN->{float s=t*.9F;body.xRot+=.6F;hips.y-=2.5F;rightArm.xRot=-.9F+Mth.cos(s)*1.1F;leftArm.xRot=-.9F+Mth.cos(s+Mth.PI*.85F)*1.1F;
                rightLeg.xRot=Mth.cos(s+Mth.PI)*1.1F-.5F;leftLeg.xRot=Mth.cos(s+Mth.PI*.15F)*1.1F-.5F;rightShin.xRot+=.5F+Mth.sin(s)*.4F;leftShin.xRot+=.5F-Mth.sin(s)*.4F;head.xRot-=.55F;jaw.xRot+=.25F;
                if(act==DanielEntity.RUN){jaw.xRot-=.2F;rightEar.xRot+=.2F;leftEar.xRot+=.2F;}}
            case DanielEntity.LUNGE->{float p=Mth.clamp(t/5F,0,1);body.xRot+=.4F*p;rightArm.xRot-=1.9F*p;leftArm.xRot-=1.7F*p;rightArm.zRot+=.25F*p;leftArm.zRot-=.25F*p;rightForearm.xRot+=.3F*p;leftForearm.xRot+=.3F*p;
                jaw.xRot+=.7F*p;head.xRot-=.3F*p;rightClaws.xRot+=.5F*p;leftClaws.xRot+=.5F*p;}
            case DanielEntity.SWEEP->{float p=Mth.clamp(t/6F,0,1);rightArm.xRot-=1.4F;rightArm.yRot+=-.9F+1.8F*p;rightArm.zRot-=.4F;body.yRot=-.3F+.6F*p;jaw.xRot+=.5F;}
            case DanielEntity.TEAR->{float s=t*.7F;body.xRot+=.4F;rightArm.xRot=-1.7F+Mth.sin(s)*1.1F;leftArm.xRot=-1.7F+Mth.sin(s+Mth.PI)*1.1F;rightClaws.xRot+=.6F;leftClaws.xRot+=.6F;jaw.xRot+=.55F;head.xRot-=.2F;}
            case DanielEntity.RECOGNIZE,DanielEntity.WHIMPER->{
                // He softens: upright, the head tipped, the ears slowly down, one hand out, the jaw working as if there were a word in it.
                float p=Mth.clamp(t/25F,0,1);body.xRot-=.35F*p;hips.y+=1*p;head.zRot+=.25F*p;head.xRot+=.15F*p;rightEar.zRot-=.5F*p;leftEar.zRot+=.5F*p;rightEar.xRot+=.4F*p;leftEar.xRot+=.4F*p;
                rightArm.xRot-=.9F*p;rightForearm.xRot-=.3F*p;rightFingers.xRot-=.3F*p;rightClaws.xRot-=.2F*p;jaw.xRot+=(.25F+Mth.sin(t*.25F)*.2F)*p;
                if(act==DanielEntity.WHIMPER){head.xRot+=.35F;body.xRot+=.15F;}}
            case DanielEntity.STAGGER->{float s=t*.5F;body.zRot+=Mth.sin(s)*.25F;head.zRot+=Mth.sin(s*1.6F)*.35F;head.xRot+=.3F;rightArm.zRot-=.4F+Mth.sin(s)*.2F;leftArm.zRot+=.4F-Mth.sin(s)*.2F;
                rightLeg.zRot+=Mth.sin(s)*.12F;leftLeg.zRot+=Mth.sin(s)*.12F;}
            case DanielEntity.DANCE_STEP->{float s=t*.22F;hips.x+=Mth.sin(s)*1.5F;body.zRot+=Mth.sin(s)*.15F;rightArm.xRot-=1.1F+Mth.sin(s*2)*.4F;leftArm.xRot-=1.1F-Mth.sin(s*2)*.4F;
                rightLeg.xRot+=Mth.sin(s)*.3F;leftLeg.xRot-=Mth.sin(s)*.3F;jaw.xRot+=.2F;}
            case DanielEntity.HANDLE->{float s=t*.6F;rightArm.xRot-=1.25F;rightForearm.xRot+=.2F;rightHand.yRot=Mth.sin(s)*.5F;rightFingers.xRot+=.7F;body.xRot-=.1F;head.xRot+=.1F;}
            case DanielEntity.EXAMINE->{float s=t*.05F;body.xRot-=.3F;rightArm.xRot-=1.5F;leftArm.xRot-=1.3F;rightArm.yRot+=.4F;leftArm.yRot-=.4F;rightForearm.xRot-=.6F;leftForearm.xRot-=.6F;
                rightHand.yRot=Mth.sin(s)*.6F;leftHand.yRot=-Mth.sin(s+1)*.6F;rightFingers.xRot=Mth.sin(s*3)*.4F+.2F;leftFingers.xRot=Mth.sin(s*3+1)*.4F+.2F;head.xRot+=.45F;head.yRot=Mth.sin(s*.7F)*.3F;jaw.xRot+=.15F;}
            case DanielEntity.STAND->{jaw.xRot+=.2F;}
            default->{}
        }
        if(holdingNow){leftArm.xRot-=.6F;leftForearm.xRot-=.4F;leftFingers.xRot+=.8F;}
    }
    /** Where he fell: on his side, the arms out, still. */
    private void lie(){root.zRot=Mth.HALF_PI;root.y=24-6;root.x=-14;body.xRot=.2F;head.xRot=.2F;jaw.xRot=.3F;rightArm.xRot=-1.2F;leftArm.xRot=-.4F;rightLeg.xRot=-.4F;leftLeg.xRot=.2F;rightShin.xRot=.6F;leftShin.xRot=.3F;
        rightFingers.xRot=.6F;leftFingers.xRot=.6F;rightEar.zRot=-.4F;leftEar.zRot=.4F;}
}
