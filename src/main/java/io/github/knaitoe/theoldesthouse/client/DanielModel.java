package io.github.knaitoe.theoldesthouse.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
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
    private ModelPart held,manJaw,manHead,sinew,maskBrow,maskEyes,maskMouth,beastNeck;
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
        beastNeck=named.get("beast_neck");maskBrow=named.get("mask_brow");maskEyes=named.get("mask_eyes");maskMouth=named.get("mask_mouth");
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
        hips.addOrReplaceChild("beast_hips",CubeListBuilder.create().texOffs(0,55).addBox(-5,0,-2.5F,10,2,5).texOffs(152,37).addBox(-4,-1,-2.5F,8,4,5).texOffs(122,37).addBox(-4,0,-3.5F,8,2,7)
                .texOffs(48,37).addBox(-5.5F,-2,-4,11,1,8).texOffs(176,71).addBox(-1,-2.5F,-4.6F,2,2,1).texOffs(30,55).addBox(-4,-4,-2.5F,8,2,5),PartPose.offset(0,0,0));
        PartDefinition body=hips.addOrReplaceChild("body",CubeListBuilder.create(),PartPose.offset(0,-2,0));
        body.addOrReplaceChild("man_jacket",CubeListBuilder.create().texOffs(0,0).addBox(-4,-10,-2,8,12,4,new CubeDeformation(0.25F)),PartPose.offset(0,0,0));
        PartDefinition manBodyF0=body.addOrReplaceChild("man_body_f0",CubeListBuilder.create().texOffs(0,67).addBox(-2.5F,0,0,3,3,1).texOffs(186,75).addBox(0.5F,1,0,1,2,1).texOffs(28,83).addBox(1.5F,2,0,1,1,1)
                .texOffs(190,78).addBox(-2.5F,3,0,3,1,1).texOffs(32,83).addBox(0.5F,0,0,1,1,1).texOffs(190,75).addBox(1.5F,0,0,1,2,1),PartPose.offset(-1.5F,-10,-2));
        manBodyF0.addOrReplaceChild("man_body_f0_lo",CubeListBuilder.create().texOffs(230,67).addBox(-2.5F,1,0,1,3,1).texOffs(138,62).addBox(-1.5F,1,0,1,4,1).texOffs(194,75).addBox(-0.5F,1,0,1,2,1)
                .texOffs(36,83).addBox(0.5F,1,0,1,1,1).texOffs(40,83).addBox(-2.5F,4,0,1,1,1).texOffs(44,83).addBox(-0.5F,3,0,1,1,1)
                .texOffs(48,83).addBox(0.5F,0,0,1,1,1).texOffs(198,75).addBox(1.5F,0,0,1,2,1),PartPose.offset(0,2,0));
        manBodyF0.addOrReplaceChild("man_body_f0_s0",CubeListBuilder.create().texOffs(90,75).addBox(-0.5F,-0.5F,0,1,1,2,new CubeDeformation(-0.3F)),PartPose.offset(-2,2.5F,1));
        manBodyF0.addOrReplaceChild("man_body_f0_s1",CubeListBuilder.create().texOffs(90,75).addBox(-0.5F,-0.5F,0,1,1,2,new CubeDeformation(-0.3F)),PartPose.offset(2,2.5F,1));
        PartDefinition manBodyF1=body.addOrReplaceChild("man_body_f1",CubeListBuilder.create().texOffs(52,83).addBox(-1.5F,0,0,1,1,1).texOffs(202,75).addBox(-0.5F,0,0,1,2,1).texOffs(56,83).addBox(0.5F,1,0,1,1,1),PartPose.offset(0.5F,-10,-2));
        manBodyF1.addOrReplaceChild("man_body_f1_lo",CubeListBuilder.create().texOffs(60,83).addBox(-1.5F,2,0,1,1,1).texOffs(0,81).addBox(-0.5F,1,0,2,1,1).texOffs(64,83).addBox(-1.5F,1,0,1,1,1)
                .texOffs(68,83).addBox(-1.5F,3,0,1,1,1).texOffs(6,81).addBox(-0.5F,0,0,2,1,1).texOffs(206,75).addBox(-0.5F,2,0,1,2,1),PartPose.offset(0,2,0));
        manBodyF1.addOrReplaceChild("man_body_f1_s0",CubeListBuilder.create().texOffs(90,75).addBox(-0.5F,-0.5F,0,1,1,2,new CubeDeformation(-0.3F)),PartPose.offset(-1,0.5F,1));
        PartDefinition manBodyF2=body.addOrReplaceChild("man_body_f2",CubeListBuilder.create().texOffs(8,67).addBox(-1.5F,0,0,3,3,1).texOffs(198,78).addBox(-1.5F,3,0,3,1,1),PartPose.offset(2.5F,-10,-2));
        manBodyF2.addOrReplaceChild("man_body_f2_lo",CubeListBuilder.create().texOffs(72,83).addBox(-1.5F,2,0,1,1,1).texOffs(210,75).addBox(-0.5F,2,0,1,2,1).texOffs(62,62).addBox(0.5F,1,0,2,4,1)
                .texOffs(76,83).addBox(-2.5F,2,0,1,1,1).texOffs(214,75).addBox(-1.5F,3,0,1,2,1).texOffs(80,83).addBox(-0.5F,1,0,1,1,1)
                .texOffs(84,83).addBox(-0.5F,4,0,1,1,1).texOffs(88,83).addBox(1.5F,0,0,1,1,1),PartPose.offset(-1,2,0));
        manBodyF2.addOrReplaceChild("man_body_f2_s0",CubeListBuilder.create().texOffs(90,75).addBox(-0.5F,-0.5F,0,1,1,2,new CubeDeformation(-0.3F)),PartPose.offset(-1,2.5F,1));
        manBodyF2.addOrReplaceChild("man_body_f2_s1",CubeListBuilder.create().texOffs(90,75).addBox(-0.5F,-0.5F,0,1,1,2,new CubeDeformation(-0.3F)),PartPose.offset(0,2.5F,1));
        PartDefinition manBodyF3=body.addOrReplaceChild("man_body_f3",CubeListBuilder.create().texOffs(92,83).addBox(-2.5F,3,0,1,1,1).texOffs(16,67).addBox(-1.5F,1,0,3,3,1).texOffs(96,83).addBox(-2.5F,2,0,1,1,1)
                .texOffs(100,83).addBox(-1.5F,0,0,1,1,1).texOffs(234,67).addBox(1.5F,2,0,1,3,1),PartPose.offset(-0.5F,-6,-2));
        manBodyF3.addOrReplaceChild("man_body_f3_lo",CubeListBuilder.create().texOffs(32,62).addBox(-1.5F,1,0,3,4,1).texOffs(238,67).addBox(-2.5F,1,0,1,3,1).texOffs(104,83).addBox(-1.5F,0,0,1,1,1)
                .texOffs(142,62).addBox(1.5F,1,0,1,4,1),PartPose.offset(1,3,0));
        manBodyF3.addOrReplaceChild("man_body_f3_s0",CubeListBuilder.create().texOffs(90,75).addBox(-0.5F,-0.5F,0,1,1,2,new CubeDeformation(-0.3F)),PartPose.offset(-1,3.5F,1));
        manBodyF3.addOrReplaceChild("man_body_f3_s1",CubeListBuilder.create().texOffs(90,75).addBox(-0.5F,-0.5F,0,1,1,2,new CubeDeformation(-0.3F)),PartPose.offset(0,3.5F,1));
        PartDefinition manBodyF4=body.addOrReplaceChild("man_body_f4",CubeListBuilder.create().texOffs(218,75).addBox(-1.5F,1,0,1,2,1).texOffs(194,71).addBox(-0.5F,2,0,2,2,1).texOffs(108,83).addBox(-1.5F,0,0,1,1,1)
                .texOffs(222,75).addBox(-0.5F,0,0,1,2,1).texOffs(112,83).addBox(0.5F,1,0,1,1,1).texOffs(116,83).addBox(0.5F,4,0,1,1,1),PartPose.offset(2.5F,-5,-2));
        manBodyF4.addOrReplaceChild("man_body_f4_lo",CubeListBuilder.create().texOffs(98,67).addBox(-1,1,0,2,3,1).texOffs(12,81).addBox(-1,0,0,2,1,1),PartPose.offset(0.5F,3,0));
        manBodyF4.addOrReplaceChild("man_body_f4_s0",CubeListBuilder.create().texOffs(90,75).addBox(-0.5F,-0.5F,0,1,1,2,new CubeDeformation(-0.3F)),PartPose.offset(1,3.5F,1));
        manBodyF4.addOrReplaceChild("man_body_f4_s1",CubeListBuilder.create().texOffs(90,75).addBox(-0.5F,-0.5F,0,1,1,2,new CubeDeformation(-0.3F)),PartPose.offset(-1,2.5F,1));
        PartDefinition manBodyF5=body.addOrReplaceChild("man_body_f5",CubeListBuilder.create().texOffs(242,67).addBox(-2.5F,0,0,1,3,1).texOffs(18,81).addBox(-1.5F,2,0,2,1,1).texOffs(226,75).addBox(-1.5F,0,0,1,2,1)
                .texOffs(120,83).addBox(-0.5F,1,0,1,1,1).texOffs(124,83).addBox(0.5F,2,0,1,1,1).texOffs(230,75).addBox(1.5F,2,0,1,2,1),PartPose.offset(-1.5F,-4,-2));
        manBodyF5.addOrReplaceChild("man_body_f5_lo",CubeListBuilder.create().texOffs(24,67).addBox(-2.5F,1,0,3,3,1).texOffs(206,78).addBox(-2.5F,0,0,3,1,1).texOffs(146,62).addBox(0.5F,0,0,1,4,1)
                .texOffs(128,83).addBox(1.5F,1,0,1,1,1),PartPose.offset(0,2,0));
        manBodyF5.addOrReplaceChild("man_body_f5_s0",CubeListBuilder.create().texOffs(90,75).addBox(-0.5F,-0.5F,0,1,1,2,new CubeDeformation(-0.3F)),PartPose.offset(-2,2.5F,1));
        PartDefinition manBodyB6=body.addOrReplaceChild("man_body_b6",CubeListBuilder.create().texOffs(68,67).addBox(0,0,-1,2,3,1).texOffs(170,81).addBox(-1,0,-1,1,1,1).texOffs(150,75).addBox(-1,2,-1,1,2,1)
                .texOffs(174,81).addBox(-2,3,-1,1,1,1).texOffs(226,78).addBox(0,3,-1,2,1,1).texOffs(178,81).addBox(-1,1,-1,1,1,1)
                .texOffs(210,67).addBox(-2,0,-1,1,3,1),PartPose.offset(2,-10,2));
        manBodyB6.addOrReplaceChild("man_body_b6_lo",CubeListBuilder.create().texOffs(74,67).addBox(0.5F,1,-1,2,3,1).texOffs(214,67).addBox(-0.5F,2,-1,1,3,1).texOffs(154,75).addBox(-1.5F,2,-1,1,2,1)
                .texOffs(232,78).addBox(0.5F,0,-1,2,1,1).texOffs(182,81).addBox(0.5F,4,-1,1,1,1).texOffs(238,78).addBox(-1.5F,1,-1,2,1,1)
                .texOffs(186,81).addBox(-1.5F,4,-1,1,1,1).texOffs(158,75).addBox(-2.5F,1,-1,1,2,1),PartPose.offset(-0.5F,2,0));
        manBodyB6.addOrReplaceChild("man_body_b6_s0",CubeListBuilder.create().texOffs(84,75).addBox(-0.5F,-0.5F,-2,1,1,2,new CubeDeformation(-0.3F)),PartPose.offset(-1.5F,3.5F,-1));
        manBodyB6.addOrReplaceChild("man_body_b6_s1",CubeListBuilder.create().texOffs(84,75).addBox(-0.5F,-0.5F,-2,1,1,2,new CubeDeformation(-0.3F)),PartPose.offset(1.5F,2.5F,-1));
        PartDefinition manBodyB7=body.addOrReplaceChild("man_body_b7",CubeListBuilder.create().texOffs(190,81).addBox(1,1,-1,1,1,1).texOffs(80,67).addBox(-1,0,-1,2,3,1).texOffs(194,81).addBox(-2,1,-1,1,1,1)
                .texOffs(162,75).addBox(2,0,-1,1,2,1).texOffs(198,81).addBox(1,0,-1,1,1,1).texOffs(202,81).addBox(-2,0,-1,1,1,1)
                .texOffs(166,75).addBox(-2,2,-1,1,2,1).texOffs(206,81).addBox(-3,2,-1,1,1,1),PartPose.offset(0,-10,2));
        manBodyB7.addOrReplaceChild("man_body_b7_lo",CubeListBuilder.create().texOffs(218,67).addBox(-0.5F,0,-1,1,3,1).texOffs(210,81).addBox(-1.5F,0,-1,1,1,1).texOffs(214,81).addBox(-1.5F,2,-1,1,1,1)
                .texOffs(218,81).addBox(0.5F,0,-1,1,1,1).texOffs(170,75).addBox(0.5F,2,-1,1,2,1).texOffs(222,81).addBox(-0.5F,3,-1,1,1,1)
                .texOffs(226,81).addBox(-1.5F,1,-1,1,1,1),PartPose.offset(-0.5F,3,0));
        manBodyB7.addOrReplaceChild("man_body_b7_s0",CubeListBuilder.create().texOffs(84,75).addBox(-0.5F,-0.5F,-2,1,1,2,new CubeDeformation(-0.3F)),PartPose.offset(-0.5F,2.5F,-1));
        manBodyB7.addOrReplaceChild("man_body_b7_s1",CubeListBuilder.create().texOffs(84,75).addBox(-0.5F,-0.5F,-2,1,1,2,new CubeDeformation(-0.3F)),PartPose.offset(1.5F,1.5F,-1));
        PartDefinition manBodyB8=body.addOrReplaceChild("man_body_b8",CubeListBuilder.create().texOffs(230,81).addBox(0,0,-1,1,1,1).texOffs(234,81).addBox(0,2,-1,1,1,1).texOffs(86,67).addBox(-2,0,-1,2,3,1)
                .texOffs(238,81).addBox(1,2,-1,1,1,1).texOffs(242,81).addBox(0,1,-1,1,1,1),PartPose.offset(-2,-10,2));
        manBodyB8.addOrReplaceChild("man_body_b8_lo",CubeListBuilder.create().texOffs(246,81).addBox(0,2,-1,1,1,1).texOffs(92,67).addBox(-2,1,-1,2,3,1).texOffs(222,67).addBox(1,0,-1,1,3,1)
                .texOffs(174,75).addBox(0,0,-1,1,2,1).texOffs(250,81).addBox(0,3,-1,1,1,1).texOffs(244,78).addBox(-2,0,-1,2,1,1),PartPose.offset(0,2,0));
        manBodyB8.addOrReplaceChild("man_body_b8_s0",CubeListBuilder.create().texOffs(84,75).addBox(-0.5F,-0.5F,-2,1,1,2,new CubeDeformation(-0.3F)),PartPose.offset(-1.5F,2.5F,-1));
        manBodyB8.addOrReplaceChild("man_body_b8_s1",CubeListBuilder.create().texOffs(84,75).addBox(-0.5F,-0.5F,-2,1,1,2,new CubeDeformation(-0.3F)),PartPose.offset(-0.5F,2.5F,-1));
        PartDefinition manBodyB9=body.addOrReplaceChild("man_body_b9",CubeListBuilder.create().texOffs(188,71).addBox(0,1,-1,2,2,1).texOffs(178,75).addBox(-1,2,-1,1,2,1).texOffs(0,83).addBox(1,0,-1,1,1,1)
                .texOffs(250,78).addBox(0,3,-1,2,1,1).texOffs(4,83).addBox(-1,1,-1,1,1,1).texOffs(8,83).addBox(-1,4,-1,1,1,1)
                .texOffs(12,83).addBox(-2,2,-1,1,1,1),PartPose.offset(2,-5,2));
        manBodyB9.addOrReplaceChild("man_body_b9_lo",CubeListBuilder.create().texOffs(56,62).addBox(0.5F,0,-1,2,4,1).texOffs(226,67).addBox(-0.5F,1,-1,1,3,1).texOffs(182,75).addBox(-1.5F,2,-1,1,2,1)
                .texOffs(16,83).addBox(-0.5F,0,-1,1,1,1).texOffs(20,83).addBox(-1.5F,1,-1,1,1,1).texOffs(24,83).addBox(-2.5F,3,-1,1,1,1),PartPose.offset(-0.5F,3,0));
        manBodyB9.addOrReplaceChild("man_body_b9_s0",CubeListBuilder.create().texOffs(84,75).addBox(-0.5F,-0.5F,-2,1,1,2,new CubeDeformation(-0.3F)),PartPose.offset(0.5F,2.5F,-1));
        manBodyB9.addOrReplaceChild("man_body_b9_s1",CubeListBuilder.create().texOffs(84,75).addBox(-0.5F,-0.5F,-2,1,1,2,new CubeDeformation(-0.3F)),PartPose.offset(1.5F,2.5F,-1));
        PartDefinition manBodyB10=body.addOrReplaceChild("man_body_b10",CubeListBuilder.create().texOffs(56,67).addBox(-0.5F,0,-1,2,3,1).texOffs(126,75).addBox(-1.5F,0,-1,1,2,1).texOffs(130,75).addBox(1.5F,1,-1,1,2,1)
                .texOffs(138,81).addBox(-1.5F,2,-1,1,1,1).texOffs(194,67).addBox(-2.5F,0,-1,1,3,1),PartPose.offset(-0.5F,-4,2));
        manBodyB10.addOrReplaceChild("man_body_b10_lo",CubeListBuilder.create().texOffs(142,81).addBox(1,1,-1,1,1,1).texOffs(198,67).addBox(0,1,-1,1,3,1).texOffs(202,67).addBox(-1,0,-1,1,3,1)
                .texOffs(146,81).addBox(-2,1,-1,1,1,1).texOffs(214,78).addBox(0,0,-1,2,1,1).texOffs(134,75).addBox(1,2,-1,1,2,1)
                .texOffs(150,81).addBox(-1,3,-1,1,1,1).texOffs(154,81).addBox(-2,0,-1,1,1,1).texOffs(158,81).addBox(-2,2,-1,1,1,1),PartPose.offset(-0.5F,2,0));
        manBodyB10.addOrReplaceChild("man_body_b10_s0",CubeListBuilder.create().texOffs(84,75).addBox(-0.5F,-0.5F,-2,1,1,2,new CubeDeformation(-0.3F)),PartPose.offset(-1,1.5F,-1));
        manBodyB10.addOrReplaceChild("man_body_b10_s1",CubeListBuilder.create().texOffs(84,75).addBox(-0.5F,-0.5F,-2,1,1,2,new CubeDeformation(-0.3F)),PartPose.offset(1,2.5F,-1));
        PartDefinition manBodyB11=body.addOrReplaceChild("man_body_b11",CubeListBuilder.create().texOffs(62,67).addBox(-1,1,-1,2,3,1).texOffs(220,78).addBox(-1,0,-1,2,1,1),PartPose.offset(-3,-5,2));
        manBodyB11.addOrReplaceChild("man_body_b11_lo",CubeListBuilder.create().texOffs(162,81).addBox(0.5F,3,-1,1,1,1).texOffs(138,75).addBox(-0.5F,2,-1,1,2,1).texOffs(206,67).addBox(-1.5F,1,-1,1,3,1)
                .texOffs(142,75).addBox(0.5F,1,-1,1,2,1).texOffs(146,75).addBox(-0.5F,0,-1,1,2,1).texOffs(166,81).addBox(-1.5F,0,-1,1,1,1),PartPose.offset(0.5F,3,0));
        manBodyB11.addOrReplaceChild("man_body_b11_s0",CubeListBuilder.create().texOffs(84,75).addBox(-0.5F,-0.5F,-2,1,1,2,new CubeDeformation(-0.3F)),PartPose.offset(-0.5F,3.5F,-1));
        PartDefinition manBodyR12=body.addOrReplaceChild("man_body_r12",CubeListBuilder.create().texOffs(246,67).addBox(0,0,0,1,3,1).texOffs(234,75).addBox(0,0,-1,1,2,1).texOffs(136,83).addBox(0,2,-1,1,1,1),PartPose.offset(-4,-10,0));
        manBodyR12.addOrReplaceChild("man_body_r12_lo",CubeListBuilder.create().texOffs(238,75).addBox(0,1,0,1,2,1).texOffs(250,67).addBox(0,0,-1,1,3,1).texOffs(140,83).addBox(0,0,0,1,1,1)
                .texOffs(212,71).addBox(0,3,-1,1,1,2),PartPose.offset(0,2,0));
        manBodyR12.addOrReplaceChild("man_body_r12_s0",CubeListBuilder.create().texOffs(114,81).addBox(0,-0.5F,-0.5F,2,1,1,new CubeDeformation(-0.3F)),PartPose.offset(1,1.5F,-0.5F));
        manBodyR12.addOrReplaceChild("man_body_r12_s1",CubeListBuilder.create().texOffs(114,81).addBox(0,-0.5F,-0.5F,2,1,1,new CubeDeformation(-0.3F)),PartPose.offset(1,2.5F,0.5F));
        PartDefinition manBodyR13=body.addOrReplaceChild("man_body_r13",CubeListBuilder.create().texOffs(80,62).addBox(0,1,-1,1,3,2).texOffs(218,71).addBox(0,0,-1,1,1,2).texOffs(224,71).addBox(0,4,-1,1,1,2),PartPose.offset(-4,-6,0));
        manBodyR13.addOrReplaceChild("man_body_r13_lo",CubeListBuilder.create().texOffs(240,55).addBox(0,0,-1,1,4,2),PartPose.offset(0,4,0));
        manBodyR13.addOrReplaceChild("man_body_r13_s0",CubeListBuilder.create().texOffs(114,81).addBox(0,-0.5F,-0.5F,2,1,1,new CubeDeformation(-0.3F)),PartPose.offset(1,3.5F,0.5F));
        manBodyR13.addOrReplaceChild("man_body_r13_s1",CubeListBuilder.create().texOffs(114,81).addBox(0,-0.5F,-0.5F,2,1,1,new CubeDeformation(-0.3F)),PartPose.offset(1,3.5F,-0.5F));
        PartDefinition manBodyL14=body.addOrReplaceChild("man_body_l14",CubeListBuilder.create().texOffs(68,62).addBox(-1,0,-1,1,3,2),PartPose.offset(4,-10,0));
        manBodyL14.addOrReplaceChild("man_body_l14_lo",CubeListBuilder.create().texOffs(74,62).addBox(-1,1,-1,1,3,2).texOffs(200,71).addBox(-1,0,-1,1,1,2),PartPose.offset(0,2,0));
        manBodyL14.addOrReplaceChild("man_body_l14_s0",CubeListBuilder.create().texOffs(108,81).addBox(-2,-0.5F,-0.5F,2,1,1,new CubeDeformation(-0.3F)),PartPose.offset(-1,2.5F,0.5F));
        manBodyL14.addOrReplaceChild("man_body_l14_s1",CubeListBuilder.create().texOffs(108,81).addBox(-2,-0.5F,-0.5F,2,1,1,new CubeDeformation(-0.3F)),PartPose.offset(-1,2.5F,-0.5F));
        PartDefinition manBodyL15=body.addOrReplaceChild("man_body_l15",CubeListBuilder.create().texOffs(104,67).addBox(-1,1,-1,1,2,2).texOffs(206,71).addBox(-1,3,-1,1,1,2).texOffs(132,83).addBox(-1,0,0,1,1,1),PartPose.offset(4,-5,0));
        manBodyL15.addOrReplaceChild("man_body_l15_lo",CubeListBuilder.create().texOffs(234,55).addBox(-1,0,-1,1,4,2),PartPose.offset(0,3,0));
        manBodyL15.addOrReplaceChild("man_body_l15_s0",CubeListBuilder.create().texOffs(108,81).addBox(-2,-0.5F,-0.5F,2,1,1,new CubeDeformation(-0.3F)),PartPose.offset(-1,2.5F,0.5F));
        PartDefinition manBodyT16=body.addOrReplaceChild("man_body_t16",CubeListBuilder.create().texOffs(104,71).addBox(-2,0,-1,3,1,2).texOffs(230,71).addBox(1,0,-1,1,1,2),PartPose.offset(-1,-10,0));
        manBodyT16.addOrReplaceChild("man_body_t16_s0",CubeListBuilder.create().texOffs(156,78).addBox(-0.5F,0,-0.5F,1,2,1,new CubeDeformation(-0.3F)),PartPose.offset(-1.5F,1,-0.5F));
        manBodyT16.addOrReplaceChild("man_body_t16_s1",CubeListBuilder.create().texOffs(156,78).addBox(-0.5F,0,-0.5F,1,2,1,new CubeDeformation(-0.3F)),PartPose.offset(-0.5F,1,-0.5F));
        PartDefinition manBodyT17=body.addOrReplaceChild("man_body_t17",CubeListBuilder.create().texOffs(114,71).addBox(-1,0,-1,3,1,2).texOffs(144,83).addBox(-2,0,0,1,1,1),PartPose.offset(1,-10,0));
        manBodyT17.addOrReplaceChild("man_body_t17_s0",CubeListBuilder.create().texOffs(156,78).addBox(-0.5F,0,-0.5F,1,2,1,new CubeDeformation(-0.3F)),PartPose.offset(0.5F,1,-0.5F));
        manBodyT17.addOrReplaceChild("man_body_t17_s1",CubeListBuilder.create().texOffs(156,78).addBox(-0.5F,0,-0.5F,1,2,1,new CubeDeformation(-0.3F)),PartPose.offset(-0.5F,1,-0.5F));
        body.addOrReplaceChild("man_sinew",CubeListBuilder.create().texOffs(120,81).addBox(-1,-1,-0.5F,2,1,1).texOffs(120,81).addBox(-1,-4,-0.5F,2,1,1).texOffs(120,81).addBox(-1,-6,-0.5F,2,1,1)
                .texOffs(120,81).addBox(-1,-9,-0.5F,2,1,1),PartPose.offset(0,0,-1.5F));
        PartDefinition beastBody=body.addOrReplaceChild("beast_body",CubeListBuilder.create().texOffs(76,27).addBox(-4.5F,-6,-2.5F,9,5,5).texOffs(136,0).addBox(-3.5F,-7,-2.5F,7,7,5).texOffs(108,0).addBox(-3.5F,-6,-3.5F,7,5,7)
                .texOffs(86,37).addBox(-6,-9,-3,12,3,6).texOffs(128,16).addBox(-5,-10,-3,10,5,6).texOffs(92,16).addBox(-5,-9,-4,10,3,8)
                .texOffs(0,27).addBox(-7.5F,-13,-4,15,3,7).texOffs(68,0).addBox(-6.5F,-14,-4,13,5,7).texOffs(24,0).addBox(-6.5F,-13,-5,13,3,9)
                .texOffs(0,37).addBox(-8.5F,-15,-3,17,2,7).texOffs(48,16).addBox(-7.5F,-16,-3,15,4,7).texOffs(0,16).addBox(-7.5F,-15,-4,15,2,9)
                .texOffs(108,46).addBox(-5,-17,-1,10,2,6).texOffs(104,27).addBox(-4,-18,-1,8,4,6).texOffs(44,27).addBox(-4,-17,-2,8,2,8)
                .texOffs(182,55).addBox(-8,-15,-5.6F,3,6,1).mirror().texOffs(182,55).addBox(5,-15,-5.6F,3,6,1).mirror(false).texOffs(190,55).addBox(-8,-16,4.6F,3,6,1).mirror()
                .texOffs(190,55).addBox(5,-16,4.6F,3,6,1),PartPose.offset(0,0,0));
        beastBody.addOrReplaceChild("beast_mane0",CubeListBuilder.create().texOffs(12,62).addBox(-2,-3,-1,4,3,2).texOffs(168,71).addBox(-1.5F,-5,-0.5F,3,2,1).texOffs(160,78).addBox(-0.5F,-7,-0.5F,1,2,1),PartPose.offsetAndRotation(0,-16.5F,5,-2,0,0));
        beastBody.addOrReplaceChild("beast_mane1",CubeListBuilder.create().texOffs(238,62).addBox(-1.5F,-2,-1,3,2,2).texOffs(96,75).addBox(-1,-4,-0.5F,2,2,1).texOffs(160,78).addBox(-0.5F,-6,-0.5F,1,2,1),PartPose.offsetAndRotation(0,-12.5F,5.5F,-2.15F,0,0));
        beastBody.addOrReplaceChild("beast_mane2",CubeListBuilder.create().texOffs(238,62).addBox(-1.5F,-2,-1,3,2,2).texOffs(96,75).addBox(-1,-4,-0.5F,2,2,1).texOffs(28,87).addBox(-0.5F,-5,-0.5F,1,1,1),PartPose.offsetAndRotation(0,-8.5F,4.5F,-2.3F,0,0));
        beastBody.addOrReplaceChild("beast_mane3r",CubeListBuilder.create().texOffs(238,62).addBox(-1.5F,-2,-1,3,2,2).texOffs(96,75).addBox(-1,-4,-0.5F,2,2,1).texOffs(160,78).addBox(-0.5F,-6,-0.5F,1,2,1),PartPose.offsetAndRotation(-3.5F,-16,4.5F,-1.85F,0,-0.4F));
        beastBody.addOrReplaceChild("beast_mane3l",CubeListBuilder.create().texOffs(238,62).addBox(-1.5F,-2,-1,3,2,2).texOffs(96,75).addBox(-1,-4,-0.5F,2,2,1).texOffs(160,78).addBox(-0.5F,-6,-0.5F,1,2,1),PartPose.offsetAndRotation(3.5F,-16,4.5F,-1.85F,0,0.4F));
        beastBody.addOrReplaceChild("beast_mane4r",CubeListBuilder.create().texOffs(238,62).addBox(-1.5F,-2,-1,3,2,2).texOffs(96,75).addBox(-1,-4,-0.5F,2,2,1).texOffs(28,87).addBox(-0.5F,-5,-0.5F,1,1,1),PartPose.offsetAndRotation(-6.5F,-14.5F,3,-1.6F,0,-0.8F));
        beastBody.addOrReplaceChild("beast_mane4l",CubeListBuilder.create().texOffs(238,62).addBox(-1.5F,-2,-1,3,2,2).texOffs(96,75).addBox(-1,-4,-0.5F,2,2,1).texOffs(28,87).addBox(-0.5F,-5,-0.5F,1,1,1),PartPose.offsetAndRotation(6.5F,-14.5F,3,-1.6F,0,0.8F));
        beastBody.addOrReplaceChild("beast_mane5r",CubeListBuilder.create().texOffs(238,62).addBox(-1.5F,-2,-1,3,2,2).texOffs(96,75).addBox(-1,-4,-0.5F,2,2,1).texOffs(28,87).addBox(-0.5F,-5,-0.5F,1,1,1),PartPose.offsetAndRotation(-4,-11.5F,5,-2.1F,0,-0.45F));
        beastBody.addOrReplaceChild("beast_mane5l",CubeListBuilder.create().texOffs(238,62).addBox(-1.5F,-2,-1,3,2,2).texOffs(96,75).addBox(-1,-4,-0.5F,2,2,1).texOffs(28,87).addBox(-0.5F,-5,-0.5F,1,1,1),PartPose.offsetAndRotation(4,-11.5F,5,-2.1F,0,0.45F));
        PartDefinition neck=body.addOrReplaceChild("neck",CubeListBuilder.create(),PartPose.offset(0,-9,0));
        PartDefinition beastNeck=neck.addOrReplaceChild("beast_neck",CubeListBuilder.create().texOffs(140,46).addBox(-3,-3,-2,6,4,4).texOffs(194,27).addBox(-2,-4,-2,4,6,4).texOffs(154,27).addBox(-2,-3,-3,4,4,6),PartPose.offset(0,0,0));
        beastNeck.addOrReplaceChild("beast_ruff0",CubeListBuilder.create().texOffs(12,62).addBox(-2,-3,-1,4,3,2).texOffs(168,71).addBox(-1.5F,-5,-0.5F,3,2,1).texOffs(160,78).addBox(-0.5F,-7,-0.5F,1,2,1),PartPose.offsetAndRotation(0,-3,2.5F,-1.45F,0,0));
        beastNeck.addOrReplaceChild("beast_ruff1r",CubeListBuilder.create().texOffs(238,62).addBox(-1.5F,-2,-1,3,2,2).texOffs(96,75).addBox(-1,-4,-0.5F,2,2,1).texOffs(160,78).addBox(-0.5F,-6,-0.5F,1,2,1),PartPose.offsetAndRotation(-2.5F,-2.5F,2,-1.3F,0,-0.5F));
        beastNeck.addOrReplaceChild("beast_ruff1l",CubeListBuilder.create().texOffs(238,62).addBox(-1.5F,-2,-1,3,2,2).texOffs(96,75).addBox(-1,-4,-0.5F,2,2,1).texOffs(160,78).addBox(-0.5F,-6,-0.5F,1,2,1),PartPose.offsetAndRotation(2.5F,-2.5F,2,-1.3F,0,0.5F));
        beastNeck.addOrReplaceChild("beast_ruff2r",CubeListBuilder.create().texOffs(48,67).addBox(-1,-2,-1,2,2,2).texOffs(24,87).addBox(-0.5F,-3,-0.5F,1,1,1).texOffs(28,87).addBox(-0.5F,-4,-0.5F,1,1,1),PartPose.offsetAndRotation(-3,-0.5F,0,-0.6F,0,-1.2F));
        beastNeck.addOrReplaceChild("beast_ruff2l",CubeListBuilder.create().texOffs(48,67).addBox(-1,-2,-1,2,2,2).texOffs(24,87).addBox(-0.5F,-3,-0.5F,1,1,1).texOffs(28,87).addBox(-0.5F,-4,-0.5F,1,1,1),PartPose.offsetAndRotation(3,-0.5F,0,-0.6F,0,1.2F));
        PartDefinition head=neck.addOrReplaceChild("head",CubeListBuilder.create(),PartPose.offset(0,-1,0));
        PartDefinition manHead=head.addOrReplaceChild("man_head",CubeListBuilder.create(),PartPose.offset(0,0,0));
        PartDefinition manHeadF0=manHead.addOrReplaceChild("man_head_f0",CubeListBuilder.create().texOffs(128,67).addBox(-1.5F,0,0,2,3,1).texOffs(188,83).addBox(0.5F,0,0,1,1,1),PartPose.offset(-2.5F,-8,-4));
        manHeadF0.addOrReplaceChild("man_head_f0_lo",CubeListBuilder.create().texOffs(16,78).addBox(-0.5F,1,0,1,2,1).texOffs(192,83).addBox(-0.5F,0,0,1,1,1),PartPose.offset(-1,2,0));
        manHeadF0.addOrReplaceChild("man_head_f0_s0",CubeListBuilder.create().texOffs(90,75).addBox(-0.5F,-0.5F,0,1,1,2,new CubeDeformation(-0.3F)),PartPose.offset(-1,2.5F,1));
        PartDefinition manHeadF1=manHead.addOrReplaceChild("man_head_f1",CubeListBuilder.create().texOffs(20,78).addBox(-2.5F,0,0,1,2,1).texOffs(42,81).addBox(-1.5F,0,0,2,1,1).texOffs(24,78).addBox(0.5F,0,0,1,2,1)
                .texOffs(196,83).addBox(1.5F,1,0,1,1,1).texOffs(200,83).addBox(1.5F,0,0,1,1,1),PartPose.offset(0.5F,-8,-4));
        manHeadF1.addOrReplaceChild("man_head_f1_s0",CubeListBuilder.create().texOffs(90,75).addBox(-0.5F,-0.5F,0,1,1,2,new CubeDeformation(-0.3F)),PartPose.offset(0,0.5F,1));
        PartDefinition manHeadF2=manHead.addOrReplaceChild("man_head_f2",CubeListBuilder.create().texOffs(204,83).addBox(-0.5F,0,0,1,1,1).texOffs(208,83).addBox(-0.5F,2,0,1,1,1).texOffs(4,71).addBox(0.5F,0,0,1,3,1)
                .texOffs(212,83).addBox(-1.5F,0,0,1,1,1).texOffs(216,83).addBox(-0.5F,1,0,1,1,1),PartPose.offset(2.5F,-8,-4));
        manHeadF2.addOrReplaceChild("man_head_f2_lo",CubeListBuilder.create().texOffs(28,78).addBox(-0.5F,1,0,1,2,1).texOffs(220,83).addBox(-0.5F,0,0,1,1,1),PartPose.offset(1,2,0));
        manHeadF2.addOrReplaceChild("man_head_f2_s0",CubeListBuilder.create().texOffs(90,75).addBox(-0.5F,-0.5F,0,1,1,2,new CubeDeformation(-0.3F)),PartPose.offset(0,0.5F,1));
        PartDefinition manHeadB3=manHead.addOrReplaceChild("man_head_b3",CubeListBuilder.create().texOffs(110,67).addBox(0.5F,0,-1,2,3,1).texOffs(242,75).addBox(-0.5F,0,-1,1,2,1).texOffs(148,83).addBox(-1.5F,2,-1,1,1,1)
                .texOffs(152,83).addBox(-0.5F,2,-1,1,1,1).texOffs(246,75).addBox(-1.5F,0,-1,1,2,1).texOffs(156,83).addBox(-2.5F,2,-1,1,1,1),PartPose.offset(1.5F,-8,4));
        manHeadB3.addOrReplaceChild("man_head_b3_lo",CubeListBuilder.create().texOffs(236,71).addBox(0.5F,1,-1,2,2,1).texOffs(0,71).addBox(-0.5F,0,-1,1,3,1).texOffs(250,75).addBox(-1.5F,1,-1,1,2,1)
                .texOffs(160,83).addBox(-2.5F,1,-1,1,1,1).texOffs(24,81).addBox(0.5F,0,-1,2,1,1).texOffs(30,81).addBox(-2.5F,0,-1,2,1,1)
                .texOffs(164,83).addBox(-2.5F,2,-1,1,1,1),PartPose.offset(0,2,0));
        manHeadB3.addOrReplaceChild("man_head_b3_s0",CubeListBuilder.create().texOffs(84,75).addBox(-0.5F,-0.5F,-2,1,1,2,new CubeDeformation(-0.3F)),PartPose.offset(0,1.5F,-1));
        manHeadB3.addOrReplaceChild("man_head_b3_s1",CubeListBuilder.create().texOffs(84,75).addBox(-0.5F,-0.5F,-2,1,1,2,new CubeDeformation(-0.3F)),PartPose.offset(-1,2.5F,-1));
        PartDefinition manHeadB4=manHead.addOrReplaceChild("man_head_b4",CubeListBuilder.create().texOffs(0,78).addBox(1,0,-1,1,2,1).texOffs(116,67).addBox(-1,0,-1,2,3,1).texOffs(168,83).addBox(1,2,-1,1,1,1)
                .texOffs(4,78).addBox(-2,0,-1,1,2,1),PartPose.offset(-1,-8,4));
        manHeadB4.addOrReplaceChild("man_head_b4_lo",CubeListBuilder.create().texOffs(172,83).addBox(0,2,-1,1,1,1).texOffs(242,71).addBox(-1,0,-1,2,2,1),PartPose.offset(0,2,0));
        manHeadB4.addOrReplaceChild("man_head_b4_s0",CubeListBuilder.create().texOffs(84,75).addBox(-0.5F,-0.5F,-2,1,1,2,new CubeDeformation(-0.3F)),PartPose.offset(0.5F,2.5F,-1));
        manHeadB4.addOrReplaceChild("man_head_b4_s1",CubeListBuilder.create().texOffs(84,75).addBox(-0.5F,-0.5F,-2,1,1,2,new CubeDeformation(-0.3F)),PartPose.offset(1.5F,1.5F,-1));
        PartDefinition manHeadB5=manHead.addOrReplaceChild("man_head_b5",CubeListBuilder.create().texOffs(248,71).addBox(-2,0,-1,2,2,1).texOffs(176,83).addBox(1,1,-1,1,1,1).texOffs(8,78).addBox(0,0,-1,1,2,1)
                .texOffs(36,81).addBox(-2,2,-1,2,1,1),PartPose.offset(-2,-8,4));
        manHeadB5.addOrReplaceChild("man_head_b5_lo",CubeListBuilder.create().texOffs(12,78).addBox(0,1,-1,1,2,1).texOffs(122,67).addBox(-2,0,-1,2,3,1).texOffs(180,83).addBox(1,2,-1,1,1,1)
                .texOffs(184,83).addBox(0,0,-1,1,1,1),PartPose.offset(0,2,0));
        manHeadB5.addOrReplaceChild("man_head_b5_s0",CubeListBuilder.create().texOffs(84,75).addBox(-0.5F,-0.5F,-2,1,1,2,new CubeDeformation(-0.3F)),PartPose.offset(-1.5F,1.5F,-1));
        PartDefinition manHeadR6=manHead.addOrReplaceChild("man_head_r6",CubeListBuilder.create().texOffs(44,78).addBox(0,0,1.5F,1,2,1).texOffs(92,62).addBox(0,0,-0.5F,1,3,2).texOffs(48,78).addBox(0,0,-1.5F,1,2,1)
                .texOffs(232,83).addBox(0,2,1.5F,1,1,1).texOffs(236,83).addBox(0,2,-1.5F,1,1,1).texOffs(52,78).addBox(0,1,-2.5F,1,2,1),PartPose.offset(-4,-8,0.5F));
        manHeadR6.addOrReplaceChild("man_head_r6_lo",CubeListBuilder.create().texOffs(8,71).addBox(0,0,1.5F,1,3,1).texOffs(134,67).addBox(0,1,-0.5F,1,2,2).texOffs(12,71).addBox(0,0,-1.5F,1,3,1)
                .texOffs(6,75).addBox(0,0,-0.5F,1,1,2).texOffs(240,83).addBox(0,0,-2.5F,1,1,1),PartPose.offset(0,2,0));
        manHeadR6.addOrReplaceChild("man_head_r6_s0",CubeListBuilder.create().texOffs(114,81).addBox(0,-0.5F,-0.5F,2,1,1,new CubeDeformation(-0.3F)),PartPose.offset(1,2.5F,0));
        manHeadR6.addOrReplaceChild("man_head_r6_s1",CubeListBuilder.create().texOffs(114,81).addBox(0,-0.5F,-0.5F,2,1,1,new CubeDeformation(-0.3F)),PartPose.offset(1,1.5F,2));
        PartDefinition manHeadR7=manHead.addOrReplaceChild("man_head_r7",CubeListBuilder.create().texOffs(140,67).addBox(0,0,-2,1,2,2).texOffs(12,75).addBox(0,0,0,1,1,2).texOffs(244,83).addBox(0,2,-1,1,1,1),PartPose.offset(-4,-8,-1));
        manHeadR7.addOrReplaceChild("man_head_r7_lo",CubeListBuilder.create().texOffs(98,62).addBox(0,1,-1.5F,1,3,2).texOffs(56,78).addBox(0,2,0.5F,1,2,1).texOffs(248,83).addBox(0,0,-1.5F,1,1,1),PartPose.offset(0,1,-0.5F));
        manHeadR7.addOrReplaceChild("man_head_r7_s0",CubeListBuilder.create().texOffs(114,81).addBox(0,-0.5F,-0.5F,2,1,1,new CubeDeformation(-0.3F)),PartPose.offset(1,1.5F,-1.5F));
        PartDefinition manHeadL8=manHead.addOrReplaceChild("man_head_l8",CubeListBuilder.create().texOffs(40,62).addBox(-1,0,-2,1,2,3).texOffs(0,75).addBox(-1,2,-2,1,1,2).texOffs(32,78).addBox(-1,1,1,1,2,1),PartPose.offset(4,-8,-1));
        manHeadL8.addOrReplaceChild("man_head_l8_lo",CubeListBuilder.create().texOffs(172,55).addBox(-1,1,-2.5F,1,3,4).texOffs(224,83).addBox(-1,0,-0.5F,1,1,1).texOffs(36,78).addBox(-1,2,1.5F,1,2,1),PartPose.offset(0,1,0.5F));
        manHeadL8.addOrReplaceChild("man_head_l8_s0",CubeListBuilder.create().texOffs(108,81).addBox(-2,-0.5F,-0.5F,2,1,1,new CubeDeformation(-0.3F)),PartPose.offset(-1,1.5F,-1.5F));
        manHeadL8.addOrReplaceChild("man_head_l8_s1",CubeListBuilder.create().texOffs(108,81).addBox(-2,-0.5F,-0.5F,2,1,1,new CubeDeformation(-0.3F)),PartPose.offset(-1,1.5F,-0.5F));
        PartDefinition manHeadL9=manHead.addOrReplaceChild("man_head_l9",CubeListBuilder.create().texOffs(48,62).addBox(-1,0,-1,1,2,3).texOffs(40,78).addBox(-1,0,-2,1,2,1).texOffs(32,67).addBox(-1,2,-1,1,1,3),PartPose.offset(4,-8,1));
        manHeadL9.addOrReplaceChild("man_head_l9_lo",CubeListBuilder.create().texOffs(86,62).addBox(-1,0,-0.5F,1,3,2).texOffs(228,83).addBox(-1,0,-1.5F,1,1,1),PartPose.offset(0,2,0.5F));
        manHeadL9.addOrReplaceChild("man_head_l9_s0",CubeListBuilder.create().texOffs(108,81).addBox(-2,-0.5F,-0.5F,2,1,1,new CubeDeformation(-0.3F)),PartPose.offset(-1,1.5F,1.5F));
        manHeadL9.addOrReplaceChild("man_head_l9_s1",CubeListBuilder.create().texOffs(108,81).addBox(-2,-0.5F,-0.5F,2,1,1,new CubeDeformation(-0.3F)),PartPose.offset(-1,1.5F,-0.5F));
        PartDefinition manHeadT10=manHead.addOrReplaceChild("man_head_t10",CubeListBuilder.create().texOffs(218,62).addBox(-2,0,-1.5F,2,1,3).texOffs(252,83).addBox(0,0,0.5F,1,1,1).texOffs(18,75).addBox(0,0,-1.5F,1,1,2)
                .texOffs(0,85).addBox(1,0,0.5F,1,1,1),PartPose.offset(-1,-8,1.5F));
        manHeadT10.addOrReplaceChild("man_head_t10_lo",CubeListBuilder.create().texOffs(228,62).addBox(-2,0,-2,2,1,3).texOffs(4,85).addBox(0,0,0,1,1,1).texOffs(8,85).addBox(0,0,-2,1,1,1)
                .texOffs(48,81).addBox(-2,0,1,2,1,1).texOffs(54,81).addBox(0,0,-1,2,1,1),PartPose.offset(0,0,-2.5F));
        manHeadT10.addOrReplaceChild("man_head_t10_s0",CubeListBuilder.create().texOffs(156,78).addBox(-0.5F,0,-0.5F,1,2,1,new CubeDeformation(-0.3F)),PartPose.offset(0.5F,1,1));
        manHeadT10.addOrReplaceChild("man_head_t10_s1",CubeListBuilder.create().texOffs(156,78).addBox(-0.5F,0,-0.5F,1,2,1,new CubeDeformation(-0.3F)),PartPose.offset(-0.5F,1,-1));
        PartDefinition manHeadT11=manHead.addOrReplaceChild("man_head_t11",CubeListBuilder.create().texOffs(24,75).addBox(-1.5F,0,-1,1,1,2).texOffs(184,62).addBox(-0.5F,0,-1,3,1,3).texOffs(12,85).addBox(-2.5F,0,0,1,1,1)
                .texOffs(16,85).addBox(-1.5F,0,1,1,1,1).texOffs(20,85).addBox(-1.5F,0,-2,1,1,1).texOffs(24,85).addBox(0.5F,0,-2,1,1,1),PartPose.offset(0.5F,-8,1));
        manHeadT11.addOrReplaceChild("man_head_t11_lo",CubeListBuilder.create().texOffs(28,85).addBox(-1.5F,0,-1,1,1,1).texOffs(196,62).addBox(-0.5F,0,-2,3,1,3).texOffs(32,85).addBox(-2.5F,0,-1,1,1,1)
                .texOffs(36,85).addBox(-1.5F,0,0,1,1,1).texOffs(40,85).addBox(-1.5F,0,-2,1,1,1).texOffs(44,85).addBox(1.5F,0,1,1,1,1),PartPose.offset(0,0,-2));
        manHeadT11.addOrReplaceChild("man_head_t11_s0",CubeListBuilder.create().texOffs(156,78).addBox(-0.5F,0,-0.5F,1,2,1,new CubeDeformation(-0.3F)),PartPose.offset(2,1,-0.5F));
        manHeadT11.addOrReplaceChild("man_head_t11_s1",CubeListBuilder.create().texOffs(156,78).addBox(-0.5F,0,-0.5F,1,2,1,new CubeDeformation(-0.3F)),PartPose.offset(1,1,-0.5F));
        head.addOrReplaceChild("mask_brow",CubeListBuilder.create().texOffs(232,85).addBox(-3,2,0,1,1,1).texOffs(124,71).addBox(-2,1,0,4,2,1).texOffs(236,85).addBox(2,2,0,1,1,1)
                .texOffs(240,85).addBox(-3,1,0,1,1,1).texOffs(96,81).addBox(-1,3,0,2,1,1).texOffs(244,85).addBox(2,1,0,1,1,1)
                .texOffs(248,85).addBox(3,2,0,1,1,1),PartPose.offset(0,-8,-4));
        head.addOrReplaceChild("mask_eyes",CubeListBuilder.create().texOffs(158,62).addBox(-3,0,0,6,3,1).texOffs(148,78).addBox(3,0,0,1,2,1).texOffs(80,71).addBox(-4,0,0,1,3,1)
                .texOffs(102,81).addBox(-3,-1,0,2,1,1).texOffs(252,85).addBox(2,-1,0,1,1,1).texOffs(0,87).addBox(3,2,0,1,1,1),PartPose.offset(0,-5,-4));
        PartDefinition beastHead=head.addOrReplaceChild("beast_head",CubeListBuilder.create().texOffs(202,37).addBox(-3,-4,-4,6,4,5).texOffs(214,16).addBox(-2,-5,-4,4,6,5).texOffs(192,16).addBox(-2,-4,-5,4,4,7)
                .texOffs(88,71).addBox(-3.5F,-5,-5.5F,7,2,1).texOffs(62,46).addBox(-4,-3,-4,1,4,5).mirror().texOffs(62,46).addBox(3,-3,-4,1,4,5).mirror(false)
                .texOffs(112,55).addBox(-2.5F,-3,-8,5,4,3).texOffs(128,55).addBox(-2,-2,-12,4,3,4).texOffs(172,62).addBox(-1.5F,-4,-8,3,1,3)
                .texOffs(208,62).addBox(-1,-3,-11.5F,2,1,3).texOffs(144,71).addBox(-1.5F,-2,-12.8F,3,2,1).texOffs(56,55).addBox(-2,1,-11.5F,4,1,6)
                .texOffs(102,75).addBox(-2,2,-11,1,2,1).mirror().texOffs(102,75).addBox(1,2,-11,1,2,1),PartPose.offset(0,0,0));
        beastHead.addOrReplaceChild("beast_crest0",CubeListBuilder.create().texOffs(238,62).addBox(-1.5F,-2,-1,3,2,2).texOffs(96,75).addBox(-1,-4,-0.5F,2,2,1).texOffs(28,87).addBox(-0.5F,-5,-0.5F,1,1,1),PartPose.offsetAndRotation(0,-4.5F,1,-1.7F,0,0));
        beastHead.addOrReplaceChild("beast_crest1r",CubeListBuilder.create().texOffs(48,67).addBox(-1,-2,-1,2,2,2).texOffs(24,87).addBox(-0.5F,-3,-0.5F,1,1,1).texOffs(28,87).addBox(-0.5F,-4,-0.5F,1,1,1),PartPose.offsetAndRotation(-3.5F,0,0,-1.2F,0,-1.3F));
        beastHead.addOrReplaceChild("beast_crest1l",CubeListBuilder.create().texOffs(48,67).addBox(-1,-2,-1,2,2,2).texOffs(24,87).addBox(-0.5F,-3,-0.5F,1,1,1).texOffs(28,87).addBox(-0.5F,-4,-0.5F,1,1,1),PartPose.offsetAndRotation(3.5F,0,0,-1.2F,0,1.3F));
        PartDefinition jaw=head.addOrReplaceChild("jaw",CubeListBuilder.create(),PartPose.offset(0,0,-2));
        jaw.addOrReplaceChild("man_jaw",CubeListBuilder.create().texOffs(160,16).addBox(-4,-3,-2,8,3,8),PartPose.offset(0,0,0));
        jaw.addOrReplaceChild("mask_mouth",CubeListBuilder.create().texOffs(4,87).addBox(-3,0,0,1,1,1).texOffs(134,71).addBox(-2,0,0,4,2,1).texOffs(8,87).addBox(2,0,0,1,1,1)
                .texOffs(152,78).addBox(-4,-1,0,1,2,1).texOffs(164,78).addBox(-3,-1,0,7,1,1).texOffs(12,87).addBox(-3,1,0,1,1,1)
                .texOffs(16,87).addBox(2,1,0,1,1,1),PartPose.offset(0,-2,-2));
        jaw.addOrReplaceChild("beast_jaw",CubeListBuilder.create().texOffs(132,27).addBox(-1.5F,0,-8,3,2,8).texOffs(76,55).addBox(-1.5F,-1,-7.5F,3,1,6).texOffs(126,81).addBox(-1.5F,-2,-7,1,1,1).mirror()
                .texOffs(126,81).addBox(0.5F,-2,-7,1,1,1),PartPose.offset(0,0,0));
        PartDefinition rightEar=head.addOrReplaceChild("right_ear",CubeListBuilder.create(),PartPose.offset(-3,-4,0));
        rightEar.addOrReplaceChild("beast_right_ear",CubeListBuilder.create().texOffs(248,62).addBox(-1.5F,-3,-0.5F,3,3,1).texOffs(182,71).addBox(-1,-5,-0.5F,2,2,1).texOffs(106,75).addBox(-0.5F,-7,-0.5F,1,2,1),PartPose.offset(0,0,0));
        PartDefinition leftEar=head.addOrReplaceChild("left_ear",CubeListBuilder.create(),PartPose.offset(3,-4,0));
        leftEar.addOrReplaceChild("beast_left_ear",CubeListBuilder.create().mirror().texOffs(248,62).addBox(-1.5F,-3,-0.5F,3,3,1).texOffs(182,71).addBox(-1,-5,-0.5F,2,2,1).texOffs(106,75).addBox(-0.5F,-7,-0.5F,1,2,1),PartPose.offset(0,0,0));
        PartDefinition rightArm=body.addOrReplaceChild("right_arm",CubeListBuilder.create(),PartPose.offset(-5,-8,0));
        PartDefinition manRightArmF0=rightArm.addOrReplaceChild("man_right_arm_f0",CubeListBuilder.create().texOffs(24,71).addBox(-2,0,0,1,3,1).texOffs(36,75).addBox(-1,1,0,2,2,1).texOffs(72,85).addBox(-1,0,0,1,1,1)
                .texOffs(72,78).addBox(1,1,0,1,2,1),PartPose.offset(-1,-2,-2));
        manRightArmF0.addOrReplaceChild("man_right_arm_f0_lo",CubeListBuilder.create().texOffs(152,71).addBox(-2,1,0,3,2,1).texOffs(76,85).addBox(1,1,0,1,1,1).texOffs(180,78).addBox(-2,0,0,4,1,1)
                .texOffs(80,85).addBox(1,2,0,1,1,1),PartPose.offset(0,2,0));
        manRightArmF0.addOrReplaceChild("man_right_arm_f0_s0",CubeListBuilder.create().texOffs(90,75).addBox(-0.5F,-0.5F,0,1,1,2,new CubeDeformation(-0.3F)),PartPose.offset(-0.5F,2.5F,1));
        manRightArmF0.addOrReplaceChild("man_right_arm_f0_s1",CubeListBuilder.create().texOffs(90,75).addBox(-0.5F,-0.5F,0,1,1,2,new CubeDeformation(-0.3F)),PartPose.offset(-1.5F,2.5F,1));
        PartDefinition manRightArmF1=rightArm.addOrReplaceChild("man_right_arm_f1",CubeListBuilder.create().texOffs(66,81).addBox(-1.5F,0,0,2,1,1).texOffs(76,78).addBox(0.5F,0,0,1,2,1).texOffs(72,81).addBox(-1.5F,1,0,2,1,1),PartPose.offset(-0.5F,-2,-2));
        manRightArmF1.addOrReplaceChild("man_right_arm_f1_lo",CubeListBuilder.create().texOffs(84,85).addBox(-0.5F,0,0,1,1,1).texOffs(88,85).addBox(-0.5F,2,0,1,1,1).texOffs(92,85).addBox(-0.5F,1,0,1,1,1),PartPose.offset(1,2,0));
        manRightArmF1.addOrReplaceChild("man_right_arm_f1_s0",CubeListBuilder.create().texOffs(90,75).addBox(-0.5F,-0.5F,0,1,1,2,new CubeDeformation(-0.3F)),PartPose.offset(-1,0.5F,1));
        PartDefinition manRightArmB2=rightArm.addOrReplaceChild("man_right_arm_b2",CubeListBuilder.create().texOffs(60,78).addBox(0,0,-1,1,2,1).texOffs(16,71).addBox(-1,0,-1,1,3,1).texOffs(48,85).addBox(0,2,-1,1,1,1),PartPose.offset(0,-2,2));
        manRightArmB2.addOrReplaceChild("man_right_arm_b2_lo",CubeListBuilder.create().texOffs(20,71).addBox(0,0,-1,1,3,1).texOffs(52,85).addBox(-1,1,-1,1,1,1).texOffs(56,85).addBox(-1,0,-1,1,1,1),PartPose.offset(0,2,0));
        manRightArmB2.addOrReplaceChild("man_right_arm_b2_s0",CubeListBuilder.create().texOffs(84,75).addBox(-0.5F,-0.5F,-2,1,1,2,new CubeDeformation(-0.3F)),PartPose.offset(-0.5F,2.5F,-1));
        PartDefinition manRightArmB3=rightArm.addOrReplaceChild("man_right_arm_b3",CubeListBuilder.create().texOffs(30,75).addBox(-1.5F,0,-1,2,2,1).texOffs(64,78).addBox(0.5F,0,-1,1,2,1).texOffs(60,81).addBox(-1.5F,2,-1,2,1,1),PartPose.offset(-1.5F,-2,2));
        manRightArmB3.addOrReplaceChild("man_right_arm_b3_lo",CubeListBuilder.create().texOffs(60,85).addBox(0,3,-1,1,1,1).texOffs(146,67).addBox(-2,1,-1,2,3,1).texOffs(64,85).addBox(1,3,-1,1,1,1)
                .texOffs(68,78).addBox(0,1,-1,1,2,1).texOffs(68,85).addBox(-2,0,-1,1,1,1),PartPose.offset(0.5F,1,0));
        manRightArmB3.addOrReplaceChild("man_right_arm_b3_s0",CubeListBuilder.create().texOffs(84,75).addBox(-0.5F,-0.5F,-2,1,1,2,new CubeDeformation(-0.3F)),PartPose.offset(0,1.5F,-1));
        PartDefinition manRightArmR4=rightArm.addOrReplaceChild("man_right_arm_r4",CubeListBuilder.create().texOffs(110,62).addBox(0,0,-1,1,3,2),PartPose.offset(-3,-2,0));
        manRightArmR4.addOrReplaceChild("man_right_arm_r4_lo",CubeListBuilder.create().texOffs(158,67).addBox(0,1,-1,1,2,2).texOffs(48,75).addBox(0,0,-1,1,1,2),PartPose.offset(0,2,0));
        manRightArmR4.addOrReplaceChild("man_right_arm_r4_s0",CubeListBuilder.create().texOffs(114,81).addBox(0,-0.5F,-0.5F,2,1,1,new CubeDeformation(-0.3F)),PartPose.offset(1,2.5F,-0.5F));
        manRightArmR4.addOrReplaceChild("man_right_arm_r4_s1",CubeListBuilder.create().texOffs(114,81).addBox(0,-0.5F,-0.5F,2,1,1,new CubeDeformation(-0.3F)),PartPose.offset(1,2.5F,0.5F));
        PartDefinition manRightArmL5=rightArm.addOrReplaceChild("man_right_arm_l5",CubeListBuilder.create().texOffs(104,62).addBox(-1,0,-1,1,3,2),PartPose.offset(1,-2,0));
        manRightArmL5.addOrReplaceChild("man_right_arm_l5_lo",CubeListBuilder.create().texOffs(152,67).addBox(-1,1,-1,1,2,2).texOffs(42,75).addBox(-1,0,-1,1,1,2),PartPose.offset(0,2,0));
        manRightArmL5.addOrReplaceChild("man_right_arm_l5_s0",CubeListBuilder.create().texOffs(108,81).addBox(-2,-0.5F,-0.5F,2,1,1,new CubeDeformation(-0.3F)),PartPose.offset(-1,2.5F,0.5F));
        manRightArmL5.addOrReplaceChild("man_right_arm_l5_s1",CubeListBuilder.create().texOffs(108,81).addBox(-2,-0.5F,-0.5F,2,1,1,new CubeDeformation(-0.3F)),PartPose.offset(-1,2.5F,-0.5F));
        PartDefinition manRightArmT6=rightArm.addOrReplaceChild("man_right_arm_t6",CubeListBuilder.create().texOffs(160,71).addBox(-1,0,-1,2,1,2),PartPose.offset(-1,-2,0));
        manRightArmT6.addOrReplaceChild("man_right_arm_t6_s0",CubeListBuilder.create().texOffs(156,78).addBox(-0.5F,0,-0.5F,1,2,1,new CubeDeformation(-0.3F)),PartPose.offset(-0.5F,1,-0.5F));
        rightArm.addOrReplaceChild("man_right_jacket",CubeListBuilder.create().texOffs(16,46).addBox(-3,-2,-2,4,5,4,new CubeDeformation(0.25F)),PartPose.offset(0,0,0));
        rightArm.addOrReplaceChild("beast_right_arm",CubeListBuilder.create().texOffs(144,55).addBox(-3.5F,-1,-1.5F,5,4,3).texOffs(74,46).addBox(-2.5F,-2,-1.5F,3,6,3).texOffs(0,46).addBox(-2.5F,-1,-2.5F,3,4,5)
                .texOffs(200,46).addBox(-3,3,-2,4,4,4).texOffs(160,55).addBox(-2.5F,6,-1.5F,3,4,3).texOffs(160,46).addBox(-3.5F,-2,-2.5F,5,3,5),PartPose.offset(0,0,0));
        PartDefinition rightForearm=rightArm.addOrReplaceChild("right_forearm",CubeListBuilder.create(),PartPose.offset(0,3,0));
        PartDefinition manRightForearmF0=rightForearm.addOrReplaceChild("man_right_forearm_f0",CubeListBuilder.create().texOffs(84,78).addBox(-1.5F,0,0,1,2,1).texOffs(104,85).addBox(-0.5F,0,0,1,1,1).texOffs(108,85).addBox(-0.5F,1,0,1,1,1)
                .texOffs(112,85).addBox(0.5F,0,0,1,1,1),PartPose.offset(-1.5F,0,-2));
        manRightForearmF0.addOrReplaceChild("man_right_forearm_f0_lo",CubeListBuilder.create().texOffs(40,71).addBox(-1,1,0,1,3,1).texOffs(116,85).addBox(0,3,0,1,1,1).texOffs(120,85).addBox(-1,0,0,1,1,1)
                .texOffs(124,85).addBox(0,2,0,1,1,1),PartPose.offset(-0.5F,1,0));
        manRightForearmF0.addOrReplaceChild("man_right_forearm_f0_s0",CubeListBuilder.create().texOffs(90,75).addBox(-0.5F,-0.5F,0,1,1,2,new CubeDeformation(-0.3F)),PartPose.offset(-1,1.5F,1));
        PartDefinition manRightForearmF1=rightForearm.addOrReplaceChild("man_right_forearm_f1",CubeListBuilder.create().texOffs(128,85).addBox(-1,1,0,1,1,1).texOffs(44,71).addBox(0,0,0,1,3,1).texOffs(88,78).addBox(1,0,0,1,2,1)
                .texOffs(132,85).addBox(-2,1,0,1,1,1).texOffs(136,85).addBox(-1,0,0,1,1,1).texOffs(140,85).addBox(-1,2,0,1,1,1),PartPose.offset(-1,0,-2));
        manRightForearmF1.addOrReplaceChild("man_right_forearm_f1_lo",CubeListBuilder.create().texOffs(92,78).addBox(-1,1,0,1,2,1).texOffs(96,78).addBox(0,2,0,1,2,1).texOffs(48,71).addBox(1,1,0,1,3,1)
                .texOffs(100,78).addBox(-2,1,0,1,2,1).texOffs(144,85).addBox(-1,3,0,1,1,1).texOffs(148,85).addBox(0,1,0,1,1,1)
                .texOffs(152,85).addBox(1,0,0,1,1,1),PartPose.offset(0,1,0));
        manRightForearmF1.addOrReplaceChild("man_right_forearm_f1_s0",CubeListBuilder.create().texOffs(90,75).addBox(-0.5F,-0.5F,0,1,1,2,new CubeDeformation(-0.3F)),PartPose.offset(0.5F,2.5F,1));
        manRightForearmF1.addOrReplaceChild("man_right_forearm_f1_s1",CubeListBuilder.create().texOffs(90,75).addBox(-0.5F,-0.5F,0,1,1,2,new CubeDeformation(-0.3F)),PartPose.offset(1.5F,1.5F,1));
        PartDefinition manRightForearmB2=rightForearm.addOrReplaceChild("man_right_forearm_b2",CubeListBuilder.create().texOffs(54,75).addBox(-0.5F,0,-1,2,2,1).texOffs(78,81).addBox(-0.5F,2,-1,2,1,1).texOffs(28,71).addBox(-1.5F,0,-1,1,3,1),PartPose.offset(-0.5F,0,2));
        manRightForearmB2.addOrReplaceChild("man_right_forearm_b2_lo",CubeListBuilder.create().texOffs(40,67).addBox(-1,0,-1,3,3,1).texOffs(32,71).addBox(-2,0,-1,1,3,1),PartPose.offset(-0.5F,2,0));
        manRightForearmB2.addOrReplaceChild("man_right_forearm_b2_s0",CubeListBuilder.create().texOffs(84,75).addBox(-0.5F,-0.5F,-2,1,1,2,new CubeDeformation(-0.3F)),PartPose.offset(1,1.5F,-1));
        PartDefinition manRightForearmB3=rightForearm.addOrReplaceChild("man_right_forearm_b3",CubeListBuilder.create().texOffs(60,75).addBox(-1.5F,0,-1,2,2,1).texOffs(80,78).addBox(0.5F,0,-1,1,2,1).texOffs(96,85).addBox(-1.5F,2,-1,1,1,1),PartPose.offset(-1.5F,0,2));
        manRightForearmB3.addOrReplaceChild("man_right_forearm_b3_lo",CubeListBuilder.create().texOffs(36,71).addBox(-1,0,-1,1,3,1).texOffs(100,85).addBox(0,2,-1,1,1,1),PartPose.offset(-0.5F,2,0));
        manRightForearmB3.addOrReplaceChild("man_right_forearm_b3_s0",CubeListBuilder.create().texOffs(84,75).addBox(-0.5F,-0.5F,-2,1,1,2,new CubeDeformation(-0.3F)),PartPose.offset(0,1.5F,-1));
        PartDefinition manRightForearmR4=rightForearm.addOrReplaceChild("man_right_forearm_r4",CubeListBuilder.create().texOffs(116,62).addBox(0,0,-1,1,3,2),PartPose.offset(-3,0,0));
        manRightForearmR4.addOrReplaceChild("man_right_forearm_r4_lo",CubeListBuilder.create().texOffs(164,67).addBox(0,1,-1,1,2,2).texOffs(66,75).addBox(0,0,-1,1,1,2),PartPose.offset(0,2,0));
        manRightForearmR4.addOrReplaceChild("man_right_forearm_r4_s0",CubeListBuilder.create().texOffs(114,81).addBox(0,-0.5F,-0.5F,2,1,1,new CubeDeformation(-0.3F)),PartPose.offset(1,2.5F,0.5F));
        manRightForearmR4.addOrReplaceChild("man_right_forearm_r4_s1",CubeListBuilder.create().texOffs(114,81).addBox(0,-0.5F,-0.5F,2,1,1,new CubeDeformation(-0.3F)),PartPose.offset(1,2.5F,-0.5F));
        PartDefinition manRightForearmL5=rightForearm.addOrReplaceChild("man_right_forearm_l5",CubeListBuilder.create().texOffs(52,71).addBox(-1,0,-1,1,3,1).texOffs(104,78).addBox(-1,0,0,1,2,1).texOffs(156,85).addBox(-1,2,0,1,1,1),PartPose.offset(1,0,0));
        manRightForearmL5.addOrReplaceChild("man_right_forearm_l5_lo",CubeListBuilder.create().texOffs(108,78).addBox(-1,2,-1,1,2,1).texOffs(56,71).addBox(-1,1,0,1,3,1).texOffs(160,85).addBox(-1,1,-1,1,1,1)
                .texOffs(164,85).addBox(-1,0,0,1,1,1),PartPose.offset(0,1,0));
        manRightForearmL5.addOrReplaceChild("man_right_forearm_l5_s0",CubeListBuilder.create().texOffs(108,81).addBox(-2,-0.5F,-0.5F,2,1,1,new CubeDeformation(-0.3F)),PartPose.offset(-1,2.5F,-0.5F));
        rightForearm.addOrReplaceChild("man_right_jacket_cuff",CubeListBuilder.create().texOffs(32,46).addBox(-3,0,-2,4,5,4,new CubeDeformation(0.25F)),PartPose.offset(0,0,0));
        rightForearm.addOrReplaceChild("beast_right_forearm",CubeListBuilder.create().texOffs(0,62).addBox(-1.5F,-1,-1,3,2,3).texOffs(48,46).addBox(-2,0,-1.5F,4,6,3).texOffs(98,46).addBox(-1.5F,5,-1,3,7,2)
                .texOffs(198,55).addBox(-2,1,-0.5F,1,5,2),PartPose.offset(0,0,0));
        PartDefinition rightHand=rightForearm.addOrReplaceChild("right_hand",CubeListBuilder.create(),PartPose.offset(0,5,0));
        rightHand.addOrReplaceChild("man_right_hand",CubeListBuilder.create().texOffs(204,55).addBox(-3,0,-2,4,2,4),PartPose.offset(0,0,0));
        PartDefinition beastRightHand=rightHand.addOrReplaceChild("beast_right_hand",CubeListBuilder.create().texOffs(220,55).addBox(-2.5F,0,-1,5,4,2),PartPose.offset(0,0,0));
        PartDefinition beastRightThumb=beastRightHand.addOrReplaceChild("beast_right_thumb",CubeListBuilder.create().texOffs(84,71).addBox(-0.5F,0,-0.5F,1,3,1),PartPose.offsetAndRotation(2.5F,1.5F,-0.5F,-0.4F,0,0.5F));
        beastRightThumb.addOrReplaceChild("beast_right_thumb_claw",CubeListBuilder.create().texOffs(110,75).addBox(-0.5F,0,-0.5F,1,2,1).texOffs(130,81).addBox(-0.5F,1.7F,-0.5F,1,1,1,new CubeDeformation(-0.15F)).texOffs(134,81).addBox(-0.5F,2.4F,-0.5F,1,1,1,new CubeDeformation(-0.3F)),PartPose.offsetAndRotation(0,3,0,-0.5F,0,0));
        PartDefinition rightFingers=rightHand.addOrReplaceChild("right_fingers",CubeListBuilder.create(),PartPose.offset(0,2,0));
        PartDefinition rightClaws=rightFingers.addOrReplaceChild("right_claws",CubeListBuilder.create(),PartPose.offset(0,1,0));
        rightClaws.addOrReplaceChild("beast_right_claws",CubeListBuilder.create(),PartPose.offset(0,0,0));
        PartDefinition beastRightFingers=rightFingers.addOrReplaceChild("beast_right_fingers",CubeListBuilder.create(),PartPose.offset(0,0,0));
        PartDefinition beastRightFinger0=beastRightFingers.addOrReplaceChild("beast_right_finger0",CubeListBuilder.create().texOffs(134,62).addBox(-0.5F,0,-0.5F,1,4,1),PartPose.offsetAndRotation(-2,0,0,0,0,0.3F));
        PartDefinition beastRightFinger0Tip=beastRightFinger0.addOrReplaceChild("beast_right_finger0_tip",CubeListBuilder.create().texOffs(122,75).addBox(-0.5F,0,-0.5F,1,2,1),PartPose.offsetAndRotation(0,4,0,-0.3F,0,0));
        beastRightFinger0Tip.addOrReplaceChild("beast_right_claw0",CubeListBuilder.create().texOffs(110,75).addBox(-0.5F,0,-0.5F,1,2,1).texOffs(114,75).addBox(-0.5F,1.7F,-0.5F,1,2,1,new CubeDeformation(-0.15F)).texOffs(118,75).addBox(-0.5F,3.4F,-0.5F,1,2,1,new CubeDeformation(-0.3F)),PartPose.offsetAndRotation(0,2,0,-0.4F,0,0));
        PartDefinition beastRightFinger1=beastRightFingers.addOrReplaceChild("beast_right_finger1",CubeListBuilder.create().texOffs(134,62).addBox(-0.5F,0,-0.5F,1,4,1),PartPose.offset(0,0,0));
        PartDefinition beastRightFinger1Tip=beastRightFinger1.addOrReplaceChild("beast_right_finger1_tip",CubeListBuilder.create().texOffs(122,75).addBox(-0.5F,0,-0.5F,1,2,1),PartPose.offsetAndRotation(0,4,0,-0.3F,0,0));
        beastRightFinger1Tip.addOrReplaceChild("beast_right_claw1",CubeListBuilder.create().texOffs(110,75).addBox(-0.5F,0,-0.5F,1,2,1).texOffs(114,75).addBox(-0.5F,1.7F,-0.5F,1,2,1,new CubeDeformation(-0.15F)).texOffs(118,75).addBox(-0.5F,3.4F,-0.5F,1,2,1,new CubeDeformation(-0.3F)),PartPose.offsetAndRotation(0,2,0,-0.4F,0,0));
        PartDefinition beastRightFinger2=beastRightFingers.addOrReplaceChild("beast_right_finger2",CubeListBuilder.create().texOffs(134,62).addBox(-0.5F,0,-0.5F,1,4,1),PartPose.offsetAndRotation(2,0,0,0,0,-0.3F));
        PartDefinition beastRightFinger2Tip=beastRightFinger2.addOrReplaceChild("beast_right_finger2_tip",CubeListBuilder.create().texOffs(122,75).addBox(-0.5F,0,-0.5F,1,2,1),PartPose.offsetAndRotation(0,4,0,-0.3F,0,0));
        beastRightFinger2Tip.addOrReplaceChild("beast_right_claw2",CubeListBuilder.create().texOffs(110,75).addBox(-0.5F,0,-0.5F,1,2,1).texOffs(114,75).addBox(-0.5F,1.7F,-0.5F,1,2,1,new CubeDeformation(-0.15F)).texOffs(118,75).addBox(-0.5F,3.4F,-0.5F,1,2,1,new CubeDeformation(-0.3F)),PartPose.offsetAndRotation(0,2,0,-0.4F,0,0));
        PartDefinition leftArm=body.addOrReplaceChild("left_arm",CubeListBuilder.create(),PartPose.offset(5,-8,0));
        PartDefinition manLeftArmF0=leftArm.addOrReplaceChild("man_left_arm_f0",CubeListBuilder.create().mirror().texOffs(24,71).addBox(1,0,0,1,3,1).texOffs(36,75).addBox(-1,1,0,2,2,1).texOffs(72,85).addBox(0,0,0,1,1,1)
                .texOffs(72,78).addBox(-2,1,0,1,2,1),PartPose.offset(1,-2,-2));
        manLeftArmF0.addOrReplaceChild("man_left_arm_f0_lo",CubeListBuilder.create().mirror().texOffs(152,71).addBox(-1,1,0,3,2,1).texOffs(76,85).addBox(-2,1,0,1,1,1).texOffs(180,78).addBox(-2,0,0,4,1,1)
                .texOffs(80,85).addBox(-2,2,0,1,1,1),PartPose.offset(0,2,0));
        manLeftArmF0.addOrReplaceChild("man_left_arm_f0_s0",CubeListBuilder.create().mirror().texOffs(90,75).addBox(-0.5F,-0.5F,0,1,1,2,new CubeDeformation(-0.3F)),PartPose.offset(0.5F,2.5F,1));
        manLeftArmF0.addOrReplaceChild("man_left_arm_f0_s1",CubeListBuilder.create().mirror().texOffs(90,75).addBox(-0.5F,-0.5F,0,1,1,2,new CubeDeformation(-0.3F)),PartPose.offset(1.5F,2.5F,1));
        PartDefinition manLeftArmF1=leftArm.addOrReplaceChild("man_left_arm_f1",CubeListBuilder.create().mirror().texOffs(66,81).addBox(-0.5F,0,0,2,1,1).texOffs(76,78).addBox(-1.5F,0,0,1,2,1).texOffs(72,81).addBox(-0.5F,1,0,2,1,1),PartPose.offset(0.5F,-2,-2));
        manLeftArmF1.addOrReplaceChild("man_left_arm_f1_lo",CubeListBuilder.create().mirror().texOffs(84,85).addBox(-0.5F,0,0,1,1,1).texOffs(88,85).addBox(-0.5F,2,0,1,1,1).texOffs(92,85).addBox(-0.5F,1,0,1,1,1),PartPose.offset(-1,2,0));
        manLeftArmF1.addOrReplaceChild("man_left_arm_f1_s0",CubeListBuilder.create().mirror().texOffs(90,75).addBox(-0.5F,-0.5F,0,1,1,2,new CubeDeformation(-0.3F)),PartPose.offset(1,0.5F,1));
        PartDefinition manLeftArmB2=leftArm.addOrReplaceChild("man_left_arm_b2",CubeListBuilder.create().mirror().texOffs(60,78).addBox(-1,0,-1,1,2,1).texOffs(16,71).addBox(0,0,-1,1,3,1).texOffs(48,85).addBox(-1,2,-1,1,1,1),PartPose.offset(0,-2,2));
        manLeftArmB2.addOrReplaceChild("man_left_arm_b2_lo",CubeListBuilder.create().mirror().texOffs(20,71).addBox(-1,0,-1,1,3,1).texOffs(52,85).addBox(0,1,-1,1,1,1).texOffs(56,85).addBox(0,0,-1,1,1,1),PartPose.offset(0,2,0));
        manLeftArmB2.addOrReplaceChild("man_left_arm_b2_s0",CubeListBuilder.create().mirror().texOffs(84,75).addBox(-0.5F,-0.5F,-2,1,1,2,new CubeDeformation(-0.3F)),PartPose.offset(0.5F,2.5F,-1));
        PartDefinition manLeftArmB3=leftArm.addOrReplaceChild("man_left_arm_b3",CubeListBuilder.create().mirror().texOffs(30,75).addBox(-0.5F,0,-1,2,2,1).texOffs(64,78).addBox(-1.5F,0,-1,1,2,1).texOffs(60,81).addBox(-0.5F,2,-1,2,1,1),PartPose.offset(1.5F,-2,2));
        manLeftArmB3.addOrReplaceChild("man_left_arm_b3_lo",CubeListBuilder.create().mirror().texOffs(60,85).addBox(-1,3,-1,1,1,1).texOffs(146,67).addBox(0,1,-1,2,3,1).texOffs(64,85).addBox(-2,3,-1,1,1,1)
                .texOffs(68,78).addBox(-1,1,-1,1,2,1).texOffs(68,85).addBox(1,0,-1,1,1,1),PartPose.offset(-0.5F,1,0));
        manLeftArmB3.addOrReplaceChild("man_left_arm_b3_s0",CubeListBuilder.create().mirror().texOffs(84,75).addBox(-0.5F,-0.5F,-2,1,1,2,new CubeDeformation(-0.3F)),PartPose.offset(0,1.5F,-1));
        PartDefinition manLeftArmR4=leftArm.addOrReplaceChild("man_left_arm_r4",CubeListBuilder.create().mirror().texOffs(110,62).addBox(-1,0,-1,1,3,2),PartPose.offset(3,-2,0));
        manLeftArmR4.addOrReplaceChild("man_left_arm_r4_lo",CubeListBuilder.create().mirror().texOffs(158,67).addBox(-1,1,-1,1,2,2).texOffs(48,75).addBox(-1,0,-1,1,1,2),PartPose.offset(0,2,0));
        manLeftArmR4.addOrReplaceChild("man_left_arm_r4_s0",CubeListBuilder.create().mirror().texOffs(114,81).addBox(-2,-0.5F,-0.5F,2,1,1,new CubeDeformation(-0.3F)),PartPose.offset(-1,2.5F,-0.5F));
        manLeftArmR4.addOrReplaceChild("man_left_arm_r4_s1",CubeListBuilder.create().mirror().texOffs(114,81).addBox(-2,-0.5F,-0.5F,2,1,1,new CubeDeformation(-0.3F)),PartPose.offset(-1,2.5F,0.5F));
        PartDefinition manLeftArmL5=leftArm.addOrReplaceChild("man_left_arm_l5",CubeListBuilder.create().mirror().texOffs(104,62).addBox(0,0,-1,1,3,2),PartPose.offset(-1,-2,0));
        manLeftArmL5.addOrReplaceChild("man_left_arm_l5_lo",CubeListBuilder.create().mirror().texOffs(152,67).addBox(0,1,-1,1,2,2).texOffs(42,75).addBox(0,0,-1,1,1,2),PartPose.offset(0,2,0));
        manLeftArmL5.addOrReplaceChild("man_left_arm_l5_s0",CubeListBuilder.create().mirror().texOffs(108,81).addBox(0,-0.5F,-0.5F,2,1,1,new CubeDeformation(-0.3F)),PartPose.offset(1,2.5F,0.5F));
        manLeftArmL5.addOrReplaceChild("man_left_arm_l5_s1",CubeListBuilder.create().mirror().texOffs(108,81).addBox(0,-0.5F,-0.5F,2,1,1,new CubeDeformation(-0.3F)),PartPose.offset(1,2.5F,-0.5F));
        PartDefinition manLeftArmT6=leftArm.addOrReplaceChild("man_left_arm_t6",CubeListBuilder.create().mirror().texOffs(160,71).addBox(-1,0,-1,2,1,2),PartPose.offset(1,-2,0));
        manLeftArmT6.addOrReplaceChild("man_left_arm_t6_s0",CubeListBuilder.create().mirror().texOffs(156,78).addBox(-0.5F,0,-0.5F,1,2,1,new CubeDeformation(-0.3F)),PartPose.offset(0.5F,1,-0.5F));
        leftArm.addOrReplaceChild("man_left_jacket",CubeListBuilder.create().mirror().texOffs(16,46).addBox(-1,-2,-2,4,5,4,new CubeDeformation(0.25F)),PartPose.offset(0,0,0));
        leftArm.addOrReplaceChild("beast_left_arm",CubeListBuilder.create().mirror().texOffs(144,55).addBox(-1.5F,-1,-1.5F,5,4,3).texOffs(74,46).addBox(-0.5F,-2,-1.5F,3,6,3).texOffs(0,46).addBox(-0.5F,-1,-2.5F,3,4,5)
                .texOffs(200,46).addBox(-1,3,-2,4,4,4).texOffs(160,55).addBox(-0.5F,6,-1.5F,3,4,3).texOffs(160,46).addBox(-1.5F,-2,-2.5F,5,3,5),PartPose.offset(0,0,0));
        PartDefinition leftForearm=leftArm.addOrReplaceChild("left_forearm",CubeListBuilder.create(),PartPose.offset(0,3,0));
        PartDefinition manLeftForearmF0=leftForearm.addOrReplaceChild("man_left_forearm_f0",CubeListBuilder.create().mirror().texOffs(84,78).addBox(0.5F,0,0,1,2,1).texOffs(104,85).addBox(-0.5F,0,0,1,1,1).texOffs(108,85).addBox(-0.5F,1,0,1,1,1)
                .texOffs(112,85).addBox(-1.5F,0,0,1,1,1),PartPose.offset(1.5F,0,-2));
        manLeftForearmF0.addOrReplaceChild("man_left_forearm_f0_lo",CubeListBuilder.create().mirror().texOffs(40,71).addBox(0,1,0,1,3,1).texOffs(116,85).addBox(-1,3,0,1,1,1).texOffs(120,85).addBox(0,0,0,1,1,1)
                .texOffs(124,85).addBox(-1,2,0,1,1,1),PartPose.offset(0.5F,1,0));
        manLeftForearmF0.addOrReplaceChild("man_left_forearm_f0_s0",CubeListBuilder.create().mirror().texOffs(90,75).addBox(-0.5F,-0.5F,0,1,1,2,new CubeDeformation(-0.3F)),PartPose.offset(1,1.5F,1));
        PartDefinition manLeftForearmF1=leftForearm.addOrReplaceChild("man_left_forearm_f1",CubeListBuilder.create().mirror().texOffs(128,85).addBox(0,1,0,1,1,1).texOffs(44,71).addBox(-1,0,0,1,3,1).texOffs(88,78).addBox(-2,0,0,1,2,1)
                .texOffs(132,85).addBox(1,1,0,1,1,1).texOffs(136,85).addBox(0,0,0,1,1,1).texOffs(140,85).addBox(0,2,0,1,1,1),PartPose.offset(1,0,-2));
        manLeftForearmF1.addOrReplaceChild("man_left_forearm_f1_lo",CubeListBuilder.create().mirror().texOffs(92,78).addBox(0,1,0,1,2,1).texOffs(96,78).addBox(-1,2,0,1,2,1).texOffs(48,71).addBox(-2,1,0,1,3,1)
                .texOffs(100,78).addBox(1,1,0,1,2,1).texOffs(144,85).addBox(0,3,0,1,1,1).texOffs(148,85).addBox(-1,1,0,1,1,1)
                .texOffs(152,85).addBox(-2,0,0,1,1,1),PartPose.offset(0,1,0));
        manLeftForearmF1.addOrReplaceChild("man_left_forearm_f1_s0",CubeListBuilder.create().mirror().texOffs(90,75).addBox(-0.5F,-0.5F,0,1,1,2,new CubeDeformation(-0.3F)),PartPose.offset(-0.5F,2.5F,1));
        manLeftForearmF1.addOrReplaceChild("man_left_forearm_f1_s1",CubeListBuilder.create().mirror().texOffs(90,75).addBox(-0.5F,-0.5F,0,1,1,2,new CubeDeformation(-0.3F)),PartPose.offset(-1.5F,1.5F,1));
        PartDefinition manLeftForearmB2=leftForearm.addOrReplaceChild("man_left_forearm_b2",CubeListBuilder.create().mirror().texOffs(54,75).addBox(-1.5F,0,-1,2,2,1).texOffs(78,81).addBox(-1.5F,2,-1,2,1,1).texOffs(28,71).addBox(0.5F,0,-1,1,3,1),PartPose.offset(0.5F,0,2));
        manLeftForearmB2.addOrReplaceChild("man_left_forearm_b2_lo",CubeListBuilder.create().mirror().texOffs(40,67).addBox(-2,0,-1,3,3,1).texOffs(32,71).addBox(1,0,-1,1,3,1),PartPose.offset(0.5F,2,0));
        manLeftForearmB2.addOrReplaceChild("man_left_forearm_b2_s0",CubeListBuilder.create().mirror().texOffs(84,75).addBox(-0.5F,-0.5F,-2,1,1,2,new CubeDeformation(-0.3F)),PartPose.offset(-1,1.5F,-1));
        PartDefinition manLeftForearmB3=leftForearm.addOrReplaceChild("man_left_forearm_b3",CubeListBuilder.create().mirror().texOffs(60,75).addBox(-0.5F,0,-1,2,2,1).texOffs(80,78).addBox(-1.5F,0,-1,1,2,1).texOffs(96,85).addBox(0.5F,2,-1,1,1,1),PartPose.offset(1.5F,0,2));
        manLeftForearmB3.addOrReplaceChild("man_left_forearm_b3_lo",CubeListBuilder.create().mirror().texOffs(36,71).addBox(0,0,-1,1,3,1).texOffs(100,85).addBox(-1,2,-1,1,1,1),PartPose.offset(0.5F,2,0));
        manLeftForearmB3.addOrReplaceChild("man_left_forearm_b3_s0",CubeListBuilder.create().mirror().texOffs(84,75).addBox(-0.5F,-0.5F,-2,1,1,2,new CubeDeformation(-0.3F)),PartPose.offset(0,1.5F,-1));
        PartDefinition manLeftForearmR4=leftForearm.addOrReplaceChild("man_left_forearm_r4",CubeListBuilder.create().mirror().texOffs(116,62).addBox(-1,0,-1,1,3,2),PartPose.offset(3,0,0));
        manLeftForearmR4.addOrReplaceChild("man_left_forearm_r4_lo",CubeListBuilder.create().mirror().texOffs(164,67).addBox(-1,1,-1,1,2,2).texOffs(66,75).addBox(-1,0,-1,1,1,2),PartPose.offset(0,2,0));
        manLeftForearmR4.addOrReplaceChild("man_left_forearm_r4_s0",CubeListBuilder.create().mirror().texOffs(114,81).addBox(-2,-0.5F,-0.5F,2,1,1,new CubeDeformation(-0.3F)),PartPose.offset(-1,2.5F,0.5F));
        manLeftForearmR4.addOrReplaceChild("man_left_forearm_r4_s1",CubeListBuilder.create().mirror().texOffs(114,81).addBox(-2,-0.5F,-0.5F,2,1,1,new CubeDeformation(-0.3F)),PartPose.offset(-1,2.5F,-0.5F));
        PartDefinition manLeftForearmL5=leftForearm.addOrReplaceChild("man_left_forearm_l5",CubeListBuilder.create().mirror().texOffs(52,71).addBox(0,0,-1,1,3,1).texOffs(104,78).addBox(0,0,0,1,2,1).texOffs(156,85).addBox(0,2,0,1,1,1),PartPose.offset(-1,0,0));
        manLeftForearmL5.addOrReplaceChild("man_left_forearm_l5_lo",CubeListBuilder.create().mirror().texOffs(108,78).addBox(0,2,-1,1,2,1).texOffs(56,71).addBox(0,1,0,1,3,1).texOffs(160,85).addBox(0,1,-1,1,1,1)
                .texOffs(164,85).addBox(0,0,0,1,1,1),PartPose.offset(0,1,0));
        manLeftForearmL5.addOrReplaceChild("man_left_forearm_l5_s0",CubeListBuilder.create().mirror().texOffs(108,81).addBox(0,-0.5F,-0.5F,2,1,1,new CubeDeformation(-0.3F)),PartPose.offset(1,2.5F,-0.5F));
        leftForearm.addOrReplaceChild("man_left_jacket_cuff",CubeListBuilder.create().mirror().texOffs(32,46).addBox(-1,0,-2,4,5,4,new CubeDeformation(0.25F)),PartPose.offset(0,0,0));
        leftForearm.addOrReplaceChild("beast_left_forearm",CubeListBuilder.create().mirror().texOffs(0,62).addBox(-1.5F,-1,-1,3,2,3).texOffs(48,46).addBox(-2,0,-1.5F,4,6,3).texOffs(98,46).addBox(-1.5F,5,-1,3,7,2)
                .texOffs(198,55).addBox(1,1,-0.5F,1,5,2),PartPose.offset(0,0,0));
        PartDefinition leftHand=leftForearm.addOrReplaceChild("left_hand",CubeListBuilder.create(),PartPose.offset(0,5,0));
        leftHand.addOrReplaceChild("man_left_hand",CubeListBuilder.create().mirror().texOffs(204,55).addBox(-1,0,-2,4,2,4),PartPose.offset(0,0,0));
        PartDefinition beastLeftHand=leftHand.addOrReplaceChild("beast_left_hand",CubeListBuilder.create().mirror().texOffs(220,55).addBox(-2.5F,0,-1,5,4,2),PartPose.offset(0,0,0));
        PartDefinition beastLeftThumb=beastLeftHand.addOrReplaceChild("beast_left_thumb",CubeListBuilder.create().mirror().texOffs(84,71).addBox(-0.5F,0,-0.5F,1,3,1),PartPose.offsetAndRotation(-2.5F,1.5F,-0.5F,-0.4F,0,-0.5F));
        beastLeftThumb.addOrReplaceChild("beast_left_thumb_claw",CubeListBuilder.create().mirror().texOffs(110,75).addBox(-0.5F,0,-0.5F,1,2,1).texOffs(130,81).addBox(-0.5F,1.7F,-0.5F,1,1,1,new CubeDeformation(-0.15F)).texOffs(134,81).addBox(-0.5F,2.4F,-0.5F,1,1,1,new CubeDeformation(-0.3F)),PartPose.offsetAndRotation(0,3,0,-0.5F,0,0));
        PartDefinition leftFingers=leftHand.addOrReplaceChild("left_fingers",CubeListBuilder.create(),PartPose.offset(0,2,0));
        PartDefinition leftClaws=leftFingers.addOrReplaceChild("left_claws",CubeListBuilder.create(),PartPose.offset(0,1,0));
        leftClaws.addOrReplaceChild("beast_left_claws",CubeListBuilder.create(),PartPose.offset(0,0,0));
        PartDefinition beastLeftFingers=leftFingers.addOrReplaceChild("beast_left_fingers",CubeListBuilder.create(),PartPose.offset(0,0,0));
        PartDefinition beastLeftFinger0=beastLeftFingers.addOrReplaceChild("beast_left_finger0",CubeListBuilder.create().mirror().texOffs(134,62).addBox(-0.5F,0,-0.5F,1,4,1),PartPose.offsetAndRotation(2,0,0,0,0,-0.3F));
        PartDefinition beastLeftFinger0Tip=beastLeftFinger0.addOrReplaceChild("beast_left_finger0_tip",CubeListBuilder.create().mirror().texOffs(122,75).addBox(-0.5F,0,-0.5F,1,2,1),PartPose.offsetAndRotation(0,4,0,-0.3F,0,0));
        beastLeftFinger0Tip.addOrReplaceChild("beast_left_claw0",CubeListBuilder.create().mirror().texOffs(110,75).addBox(-0.5F,0,-0.5F,1,2,1).texOffs(114,75).addBox(-0.5F,1.7F,-0.5F,1,2,1,new CubeDeformation(-0.15F)).texOffs(118,75).addBox(-0.5F,3.4F,-0.5F,1,2,1,new CubeDeformation(-0.3F)),PartPose.offsetAndRotation(0,2,0,-0.4F,0,0));
        PartDefinition beastLeftFinger1=beastLeftFingers.addOrReplaceChild("beast_left_finger1",CubeListBuilder.create().mirror().texOffs(134,62).addBox(-0.5F,0,-0.5F,1,4,1),PartPose.offset(0,0,0));
        PartDefinition beastLeftFinger1Tip=beastLeftFinger1.addOrReplaceChild("beast_left_finger1_tip",CubeListBuilder.create().mirror().texOffs(122,75).addBox(-0.5F,0,-0.5F,1,2,1),PartPose.offsetAndRotation(0,4,0,-0.3F,0,0));
        beastLeftFinger1Tip.addOrReplaceChild("beast_left_claw1",CubeListBuilder.create().mirror().texOffs(110,75).addBox(-0.5F,0,-0.5F,1,2,1).texOffs(114,75).addBox(-0.5F,1.7F,-0.5F,1,2,1,new CubeDeformation(-0.15F)).texOffs(118,75).addBox(-0.5F,3.4F,-0.5F,1,2,1,new CubeDeformation(-0.3F)),PartPose.offsetAndRotation(0,2,0,-0.4F,0,0));
        PartDefinition beastLeftFinger2=beastLeftFingers.addOrReplaceChild("beast_left_finger2",CubeListBuilder.create().mirror().texOffs(134,62).addBox(-0.5F,0,-0.5F,1,4,1),PartPose.offsetAndRotation(-2,0,0,0,0,0.3F));
        PartDefinition beastLeftFinger2Tip=beastLeftFinger2.addOrReplaceChild("beast_left_finger2_tip",CubeListBuilder.create().mirror().texOffs(122,75).addBox(-0.5F,0,-0.5F,1,2,1),PartPose.offsetAndRotation(0,4,0,-0.3F,0,0));
        beastLeftFinger2Tip.addOrReplaceChild("beast_left_claw2",CubeListBuilder.create().mirror().texOffs(110,75).addBox(-0.5F,0,-0.5F,1,2,1).texOffs(114,75).addBox(-0.5F,1.7F,-0.5F,1,2,1,new CubeDeformation(-0.15F)).texOffs(118,75).addBox(-0.5F,3.4F,-0.5F,1,2,1,new CubeDeformation(-0.3F)),PartPose.offsetAndRotation(0,2,0,-0.4F,0,0));
        leftHand.addOrReplaceChild("beast_held",CubeListBuilder.create().texOffs(196,0).addBox(-2,0,-1,4,9,3),PartPose.offset(0,2,0));
        PartDefinition rightLeg=hips.addOrReplaceChild("right_leg",CubeListBuilder.create(),PartPose.offset(-2,0,0));
        rightLeg.addOrReplaceChild("man_right_leg",CubeListBuilder.create().texOffs(210,27).addBox(-2,0,-2,4,6,4),PartPose.offset(0,0,0));
        rightLeg.addOrReplaceChild("beast_right_leg",CubeListBuilder.create().texOffs(174,27).addBox(-3,0,-2,6,6,4).texOffs(180,0).addBox(-2,-1,-2,4,8,4).texOffs(160,0).addBox(-2,0,-3,4,6,6)
                .texOffs(178,37).addBox(-3,7,-3,6,3,6).texOffs(224,37).addBox(-2.5F,6,-2.5F,5,4,5),PartPose.offset(0,0,0));
        PartDefinition rightShin=rightLeg.addOrReplaceChild("right_shin",CubeListBuilder.create(),PartPose.offset(0,6,0));
        PartDefinition manRightShinF0=rightShin.addOrReplaceChild("man_right_shin_f0",CubeListBuilder.create().texOffs(170,67).addBox(-1.5F,0,0,2,3,1).texOffs(84,81).addBox(-1.5F,3,0,2,1,1).texOffs(204,85).addBox(0.5F,0,0,1,1,1)
                .texOffs(208,85).addBox(0.5F,2,0,1,1,1),PartPose.offset(-0.5F,0,-2));
        manRightShinF0.addOrReplaceChild("man_right_shin_f0_lo",CubeListBuilder.create().texOffs(176,67).addBox(-1.5F,0,0,2,3,1).texOffs(212,85).addBox(0.5F,0,0,1,1,1).texOffs(216,85).addBox(0.5F,2,0,1,1,1),PartPose.offset(0,3,0));
        manRightShinF0.addOrReplaceChild("man_right_shin_f0_s0",CubeListBuilder.create().texOffs(90,75).addBox(-0.5F,-0.5F,0,1,1,2,new CubeDeformation(-0.3F)),PartPose.offset(-1,2.5F,1));
        manRightShinF0.addOrReplaceChild("man_right_shin_f0_s1",CubeListBuilder.create().texOffs(90,75).addBox(-0.5F,-0.5F,0,1,1,2,new CubeDeformation(-0.3F)),PartPose.offset(0,2.5F,1));
        PartDefinition manRightShinF1=rightShin.addOrReplaceChild("man_right_shin_f1",CubeListBuilder.create().texOffs(182,67).addBox(-0.5F,0,0,2,3,1).texOffs(136,78).addBox(-1.5F,0,0,1,2,1).texOffs(90,81).addBox(-0.5F,3,0,2,1,1),PartPose.offset(0.5F,0,-2));
        manRightShinF1.addOrReplaceChild("man_right_shin_f1_lo",CubeListBuilder.create().texOffs(188,67).addBox(-0.5F,1,0,2,3,1).texOffs(140,78).addBox(-1.5F,1,0,1,2,1).texOffs(220,85).addBox(-0.5F,0,0,1,1,1),PartPose.offset(0,2,0));
        manRightShinF1.addOrReplaceChild("man_right_shin_f1_s0",CubeListBuilder.create().texOffs(90,75).addBox(-0.5F,-0.5F,0,1,1,2,new CubeDeformation(-0.3F)),PartPose.offset(0,2.5F,1));
        manRightShinF1.addOrReplaceChild("man_right_shin_f1_s1",CubeListBuilder.create().texOffs(90,75).addBox(-0.5F,-0.5F,0,1,1,2,new CubeDeformation(-0.3F)),PartPose.offset(1,2.5F,1));
        PartDefinition manRightShinB2=rightShin.addOrReplaceChild("man_right_shin_b2",CubeListBuilder.create().texOffs(72,75).addBox(-1,0,-1,2,2,1).texOffs(168,85).addBox(0,2,-1,1,1,1),PartPose.offset(1,0,2));
        manRightShinB2.addOrReplaceChild("man_right_shin_b2_lo",CubeListBuilder.create().texOffs(150,62).addBox(0.5F,0,-1,1,4,1).texOffs(60,71).addBox(-0.5F,1,-1,1,3,1).texOffs(172,85).addBox(-1.5F,2,-1,1,1,1)
                .texOffs(112,78).addBox(-1.5F,0,-1,1,2,1),PartPose.offset(-0.5F,2,0));
        manRightShinB2.addOrReplaceChild("man_right_shin_b2_s0",CubeListBuilder.create().texOffs(84,75).addBox(-0.5F,-0.5F,-2,1,1,2,new CubeDeformation(-0.3F)),PartPose.offset(0.5F,1.5F,-1));
        PartDefinition manRightShinB3=rightShin.addOrReplaceChild("man_right_shin_b3",CubeListBuilder.create().texOffs(176,85).addBox(0,2,-1,1,1,1).texOffs(116,78).addBox(-1,0,-1,1,2,1).texOffs(64,71).addBox(-2,0,-1,1,3,1)
                .texOffs(120,78).addBox(1,1,-1,1,2,1).texOffs(124,78).addBox(0,0,-1,1,2,1).texOffs(180,85).addBox(-1,2,-1,1,1,1)
                .texOffs(184,85).addBox(-2,3,-1,1,1,1),PartPose.offset(0,0,2));
        manRightShinB3.addOrReplaceChild("man_right_shin_b3_lo",CubeListBuilder.create().texOffs(128,78).addBox(-0.5F,0,-1,1,2,1).texOffs(188,85).addBox(-0.5F,3,-1,1,1,1).texOffs(68,71).addBox(-1.5F,1,-1,1,3,1)
                .texOffs(132,78).addBox(0.5F,0,-1,1,2,1).texOffs(192,85).addBox(0.5F,3,-1,1,1,1).texOffs(196,85).addBox(-0.5F,2,-1,1,1,1)
                .texOffs(200,85).addBox(-1.5F,0,-1,1,1,1),PartPose.offset(-0.5F,2,0));
        manRightShinB3.addOrReplaceChild("man_right_shin_b3_s0",CubeListBuilder.create().texOffs(84,75).addBox(-0.5F,-0.5F,-2,1,1,2,new CubeDeformation(-0.3F)),PartPose.offset(0.5F,2.5F,-1));
        manRightShinB3.addOrReplaceChild("man_right_shin_b3_s1",CubeListBuilder.create().texOffs(84,75).addBox(-0.5F,-0.5F,-2,1,1,2,new CubeDeformation(-0.3F)),PartPose.offset(-0.5F,1.5F,-1));
        PartDefinition manRightShinR4=rightShin.addOrReplaceChild("man_right_shin_r4",CubeListBuilder.create().texOffs(122,62).addBox(0,0,-1,1,3,2),PartPose.offset(-2,0,0));
        manRightShinR4.addOrReplaceChild("man_right_shin_r4_lo",CubeListBuilder.create().texOffs(128,62).addBox(0,1,-1,1,3,2).texOffs(78,75).addBox(0,0,-1,1,1,2),PartPose.offset(0,2,0));
        manRightShinR4.addOrReplaceChild("man_right_shin_r4_s0",CubeListBuilder.create().texOffs(114,81).addBox(0,-0.5F,-0.5F,2,1,1,new CubeDeformation(-0.3F)),PartPose.offset(1,2.5F,-0.5F));
        manRightShinR4.addOrReplaceChild("man_right_shin_r4_s1",CubeListBuilder.create().texOffs(114,81).addBox(0,-0.5F,-0.5F,2,1,1,new CubeDeformation(-0.3F)),PartPose.offset(1,2.5F,0.5F));
        PartDefinition manRightShinL5=rightShin.addOrReplaceChild("man_right_shin_l5",CubeListBuilder.create().texOffs(144,78).addBox(-1,0,-1,1,2,1).texOffs(72,71).addBox(-1,0,0,1,3,1).texOffs(224,85).addBox(-1,2,-1,1,1,1),PartPose.offset(2,0,0));
        manRightShinL5.addOrReplaceChild("man_right_shin_l5_lo",CubeListBuilder.create().texOffs(154,62).addBox(-1,0,-1,1,4,1).texOffs(76,71).addBox(-1,1,0,1,3,1).texOffs(228,85).addBox(-1,0,0,1,1,1),PartPose.offset(0,2,0));
        manRightShinL5.addOrReplaceChild("man_right_shin_l5_s0",CubeListBuilder.create().texOffs(108,81).addBox(-2,-0.5F,-0.5F,2,1,1,new CubeDeformation(-0.3F)),PartPose.offset(-1,2.5F,0.5F));
        manRightShinL5.addOrReplaceChild("man_right_shin_l5_s1",CubeListBuilder.create().texOffs(108,81).addBox(-2,-0.5F,-0.5F,2,1,1,new CubeDeformation(-0.3F)),PartPose.offset(-1,1.5F,-0.5F));
        rightShin.addOrReplaceChild("beast_right_shin",CubeListBuilder.create().texOffs(216,46).addBox(-2,0,-2,4,4,4).texOffs(232,46).addBox(-1.5F,3,-1.5F,3,5,3).texOffs(180,46).addBox(-2.5F,0,-2.5F,5,3,5)
                .texOffs(24,62).addBox(-1.5F,1,2,3,4,1),PartPose.offset(0,0,0));
        PartDefinition rightFoot=rightShin.addOrReplaceChild("right_foot",CubeListBuilder.create(),PartPose.offset(0,6,0));
        rightFoot.addOrReplaceChild("beast_right_foot",CubeListBuilder.create().texOffs(86,46).addBox(-1.5F,0,-1.5F,3,6,3).texOffs(94,55).addBox(-2,6,-4,4,2,5).texOffs(20,87).addBox(-2,7,-5,1,1,1)
                .texOffs(20,87).addBox(-1,7,-5,1,1,1).texOffs(20,87).addBox(0,7,-5,1,1,1).texOffs(20,87).addBox(1,7,-5,1,1,1),PartPose.offset(0,0,0));
        PartDefinition leftLeg=hips.addOrReplaceChild("left_leg",CubeListBuilder.create(),PartPose.offset(2,0,0));
        leftLeg.addOrReplaceChild("man_left_leg",CubeListBuilder.create().mirror().texOffs(210,27).addBox(-2,0,-2,4,6,4),PartPose.offset(0,0,0));
        leftLeg.addOrReplaceChild("beast_left_leg",CubeListBuilder.create().mirror().texOffs(174,27).addBox(-3,0,-2,6,6,4).texOffs(180,0).addBox(-2,-1,-2,4,8,4).texOffs(160,0).addBox(-2,0,-3,4,6,6)
                .texOffs(178,37).addBox(-3,7,-3,6,3,6).texOffs(224,37).addBox(-2.5F,6,-2.5F,5,4,5),PartPose.offset(0,0,0));
        PartDefinition leftShin=leftLeg.addOrReplaceChild("left_shin",CubeListBuilder.create(),PartPose.offset(0,6,0));
        PartDefinition manLeftShinF0=leftShin.addOrReplaceChild("man_left_shin_f0",CubeListBuilder.create().mirror().texOffs(170,67).addBox(-0.5F,0,0,2,3,1).texOffs(84,81).addBox(-0.5F,3,0,2,1,1).texOffs(204,85).addBox(-1.5F,0,0,1,1,1)
                .texOffs(208,85).addBox(-1.5F,2,0,1,1,1),PartPose.offset(0.5F,0,-2));
        manLeftShinF0.addOrReplaceChild("man_left_shin_f0_lo",CubeListBuilder.create().mirror().texOffs(176,67).addBox(-0.5F,0,0,2,3,1).texOffs(212,85).addBox(-1.5F,0,0,1,1,1).texOffs(216,85).addBox(-1.5F,2,0,1,1,1),PartPose.offset(0,3,0));
        manLeftShinF0.addOrReplaceChild("man_left_shin_f0_s0",CubeListBuilder.create().mirror().texOffs(90,75).addBox(-0.5F,-0.5F,0,1,1,2,new CubeDeformation(-0.3F)),PartPose.offset(1,2.5F,1));
        manLeftShinF0.addOrReplaceChild("man_left_shin_f0_s1",CubeListBuilder.create().mirror().texOffs(90,75).addBox(-0.5F,-0.5F,0,1,1,2,new CubeDeformation(-0.3F)),PartPose.offset(0,2.5F,1));
        PartDefinition manLeftShinF1=leftShin.addOrReplaceChild("man_left_shin_f1",CubeListBuilder.create().mirror().texOffs(182,67).addBox(-1.5F,0,0,2,3,1).texOffs(136,78).addBox(0.5F,0,0,1,2,1).texOffs(90,81).addBox(-1.5F,3,0,2,1,1),PartPose.offset(-0.5F,0,-2));
        manLeftShinF1.addOrReplaceChild("man_left_shin_f1_lo",CubeListBuilder.create().mirror().texOffs(188,67).addBox(-1.5F,1,0,2,3,1).texOffs(140,78).addBox(0.5F,1,0,1,2,1).texOffs(220,85).addBox(-0.5F,0,0,1,1,1),PartPose.offset(0,2,0));
        manLeftShinF1.addOrReplaceChild("man_left_shin_f1_s0",CubeListBuilder.create().mirror().texOffs(90,75).addBox(-0.5F,-0.5F,0,1,1,2,new CubeDeformation(-0.3F)),PartPose.offset(0,2.5F,1));
        manLeftShinF1.addOrReplaceChild("man_left_shin_f1_s1",CubeListBuilder.create().mirror().texOffs(90,75).addBox(-0.5F,-0.5F,0,1,1,2,new CubeDeformation(-0.3F)),PartPose.offset(-1,2.5F,1));
        PartDefinition manLeftShinB2=leftShin.addOrReplaceChild("man_left_shin_b2",CubeListBuilder.create().mirror().texOffs(72,75).addBox(-1,0,-1,2,2,1).texOffs(168,85).addBox(-1,2,-1,1,1,1),PartPose.offset(-1,0,2));
        manLeftShinB2.addOrReplaceChild("man_left_shin_b2_lo",CubeListBuilder.create().mirror().texOffs(150,62).addBox(-1.5F,0,-1,1,4,1).texOffs(60,71).addBox(-0.5F,1,-1,1,3,1).texOffs(172,85).addBox(0.5F,2,-1,1,1,1)
                .texOffs(112,78).addBox(0.5F,0,-1,1,2,1),PartPose.offset(0.5F,2,0));
        manLeftShinB2.addOrReplaceChild("man_left_shin_b2_s0",CubeListBuilder.create().mirror().texOffs(84,75).addBox(-0.5F,-0.5F,-2,1,1,2,new CubeDeformation(-0.3F)),PartPose.offset(-0.5F,1.5F,-1));
        PartDefinition manLeftShinB3=leftShin.addOrReplaceChild("man_left_shin_b3",CubeListBuilder.create().mirror().texOffs(176,85).addBox(-1,2,-1,1,1,1).texOffs(116,78).addBox(0,0,-1,1,2,1).texOffs(64,71).addBox(1,0,-1,1,3,1)
                .texOffs(120,78).addBox(-2,1,-1,1,2,1).texOffs(124,78).addBox(-1,0,-1,1,2,1).texOffs(180,85).addBox(0,2,-1,1,1,1)
                .texOffs(184,85).addBox(1,3,-1,1,1,1),PartPose.offset(0,0,2));
        manLeftShinB3.addOrReplaceChild("man_left_shin_b3_lo",CubeListBuilder.create().mirror().texOffs(128,78).addBox(-0.5F,0,-1,1,2,1).texOffs(188,85).addBox(-0.5F,3,-1,1,1,1).texOffs(68,71).addBox(0.5F,1,-1,1,3,1)
                .texOffs(132,78).addBox(-1.5F,0,-1,1,2,1).texOffs(192,85).addBox(-1.5F,3,-1,1,1,1).texOffs(196,85).addBox(-0.5F,2,-1,1,1,1)
                .texOffs(200,85).addBox(0.5F,0,-1,1,1,1),PartPose.offset(0.5F,2,0));
        manLeftShinB3.addOrReplaceChild("man_left_shin_b3_s0",CubeListBuilder.create().mirror().texOffs(84,75).addBox(-0.5F,-0.5F,-2,1,1,2,new CubeDeformation(-0.3F)),PartPose.offset(-0.5F,2.5F,-1));
        manLeftShinB3.addOrReplaceChild("man_left_shin_b3_s1",CubeListBuilder.create().mirror().texOffs(84,75).addBox(-0.5F,-0.5F,-2,1,1,2,new CubeDeformation(-0.3F)),PartPose.offset(0.5F,1.5F,-1));
        PartDefinition manLeftShinR4=leftShin.addOrReplaceChild("man_left_shin_r4",CubeListBuilder.create().mirror().texOffs(122,62).addBox(-1,0,-1,1,3,2),PartPose.offset(2,0,0));
        manLeftShinR4.addOrReplaceChild("man_left_shin_r4_lo",CubeListBuilder.create().mirror().texOffs(128,62).addBox(-1,1,-1,1,3,2).texOffs(78,75).addBox(-1,0,-1,1,1,2),PartPose.offset(0,2,0));
        manLeftShinR4.addOrReplaceChild("man_left_shin_r4_s0",CubeListBuilder.create().mirror().texOffs(114,81).addBox(-2,-0.5F,-0.5F,2,1,1,new CubeDeformation(-0.3F)),PartPose.offset(-1,2.5F,-0.5F));
        manLeftShinR4.addOrReplaceChild("man_left_shin_r4_s1",CubeListBuilder.create().mirror().texOffs(114,81).addBox(-2,-0.5F,-0.5F,2,1,1,new CubeDeformation(-0.3F)),PartPose.offset(-1,2.5F,0.5F));
        PartDefinition manLeftShinL5=leftShin.addOrReplaceChild("man_left_shin_l5",CubeListBuilder.create().mirror().texOffs(144,78).addBox(0,0,-1,1,2,1).texOffs(72,71).addBox(0,0,0,1,3,1).texOffs(224,85).addBox(0,2,-1,1,1,1),PartPose.offset(-2,0,0));
        manLeftShinL5.addOrReplaceChild("man_left_shin_l5_lo",CubeListBuilder.create().mirror().texOffs(154,62).addBox(0,0,-1,1,4,1).texOffs(76,71).addBox(0,1,0,1,3,1).texOffs(228,85).addBox(0,0,0,1,1,1),PartPose.offset(0,2,0));
        manLeftShinL5.addOrReplaceChild("man_left_shin_l5_s0",CubeListBuilder.create().mirror().texOffs(108,81).addBox(0,-0.5F,-0.5F,2,1,1,new CubeDeformation(-0.3F)),PartPose.offset(1,2.5F,0.5F));
        manLeftShinL5.addOrReplaceChild("man_left_shin_l5_s1",CubeListBuilder.create().mirror().texOffs(108,81).addBox(0,-0.5F,-0.5F,2,1,1,new CubeDeformation(-0.3F)),PartPose.offset(1,1.5F,-0.5F));
        leftShin.addOrReplaceChild("beast_left_shin",CubeListBuilder.create().mirror().texOffs(216,46).addBox(-2,0,-2,4,4,4).texOffs(232,46).addBox(-1.5F,3,-1.5F,3,5,3).texOffs(180,46).addBox(-2.5F,0,-2.5F,5,3,5)
                .texOffs(24,62).addBox(-1.5F,1,2,3,4,1),PartPose.offset(0,0,0));
        PartDefinition leftFoot=leftShin.addOrReplaceChild("left_foot",CubeListBuilder.create(),PartPose.offset(0,6,0));
        leftFoot.addOrReplaceChild("beast_left_foot",CubeListBuilder.create().mirror().texOffs(86,46).addBox(-1.5F,0,-1.5F,3,6,3).texOffs(94,55).addBox(-2,6,-4,4,2,5).texOffs(20,87).addBox(1,7,-5,1,1,1)
                .texOffs(20,87).addBox(0,7,-5,1,1,1).texOffs(20,87).addBox(-1,7,-5,1,1,1).texOffs(20,87).addBox(-2,7,-5,1,1,1),PartPose.offset(0,0,0));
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
        CHILDREN.put("body",new String[]{"man_jacket","man_body_f0","man_body_f1","man_body_f2","man_body_f3","man_body_f4","man_body_f5","man_body_b6","man_body_b7","man_body_b8","man_body_b9","man_body_b10","man_body_b11","man_body_r12","man_body_r13","man_body_l14","man_body_l15","man_body_t16","man_body_t17","man_sinew","beast_body","neck","right_arm","left_arm"});
        CHILDREN.put("man_body_f0",new String[]{"man_body_f0_lo","man_body_f0_s0","man_body_f0_s1"});
        CHILDREN.put("man_body_f1",new String[]{"man_body_f1_lo","man_body_f1_s0"});
        CHILDREN.put("man_body_f2",new String[]{"man_body_f2_lo","man_body_f2_s0","man_body_f2_s1"});
        CHILDREN.put("man_body_f3",new String[]{"man_body_f3_lo","man_body_f3_s0","man_body_f3_s1"});
        CHILDREN.put("man_body_f4",new String[]{"man_body_f4_lo","man_body_f4_s0","man_body_f4_s1"});
        CHILDREN.put("man_body_f5",new String[]{"man_body_f5_lo","man_body_f5_s0"});
        CHILDREN.put("man_body_b6",new String[]{"man_body_b6_lo","man_body_b6_s0","man_body_b6_s1"});
        CHILDREN.put("man_body_b7",new String[]{"man_body_b7_lo","man_body_b7_s0","man_body_b7_s1"});
        CHILDREN.put("man_body_b8",new String[]{"man_body_b8_lo","man_body_b8_s0","man_body_b8_s1"});
        CHILDREN.put("man_body_b9",new String[]{"man_body_b9_lo","man_body_b9_s0","man_body_b9_s1"});
        CHILDREN.put("man_body_b10",new String[]{"man_body_b10_lo","man_body_b10_s0","man_body_b10_s1"});
        CHILDREN.put("man_body_b11",new String[]{"man_body_b11_lo","man_body_b11_s0"});
        CHILDREN.put("man_body_r12",new String[]{"man_body_r12_lo","man_body_r12_s0","man_body_r12_s1"});
        CHILDREN.put("man_body_r13",new String[]{"man_body_r13_lo","man_body_r13_s0","man_body_r13_s1"});
        CHILDREN.put("man_body_l14",new String[]{"man_body_l14_lo","man_body_l14_s0","man_body_l14_s1"});
        CHILDREN.put("man_body_l15",new String[]{"man_body_l15_lo","man_body_l15_s0"});
        CHILDREN.put("man_body_t16",new String[]{"man_body_t16_s0","man_body_t16_s1"});
        CHILDREN.put("man_body_t17",new String[]{"man_body_t17_s0","man_body_t17_s1"});
        CHILDREN.put("beast_body",new String[]{"beast_mane0","beast_mane1","beast_mane2","beast_mane3r","beast_mane3l","beast_mane4r","beast_mane4l","beast_mane5r","beast_mane5l"});
        CHILDREN.put("neck",new String[]{"beast_neck","head"});
        CHILDREN.put("beast_neck",new String[]{"beast_ruff0","beast_ruff1r","beast_ruff1l","beast_ruff2r","beast_ruff2l"});
        CHILDREN.put("head",new String[]{"man_head","mask_brow","mask_eyes","beast_head","jaw","right_ear","left_ear"});
        CHILDREN.put("man_head",new String[]{"man_head_f0","man_head_f1","man_head_f2","man_head_b3","man_head_b4","man_head_b5","man_head_r6","man_head_r7","man_head_l8","man_head_l9","man_head_t10","man_head_t11"});
        CHILDREN.put("man_head_f0",new String[]{"man_head_f0_lo","man_head_f0_s0"});
        CHILDREN.put("man_head_f1",new String[]{"man_head_f1_s0"});
        CHILDREN.put("man_head_f2",new String[]{"man_head_f2_lo","man_head_f2_s0"});
        CHILDREN.put("man_head_b3",new String[]{"man_head_b3_lo","man_head_b3_s0","man_head_b3_s1"});
        CHILDREN.put("man_head_b4",new String[]{"man_head_b4_lo","man_head_b4_s0","man_head_b4_s1"});
        CHILDREN.put("man_head_b5",new String[]{"man_head_b5_lo","man_head_b5_s0"});
        CHILDREN.put("man_head_r6",new String[]{"man_head_r6_lo","man_head_r6_s0","man_head_r6_s1"});
        CHILDREN.put("man_head_r7",new String[]{"man_head_r7_lo","man_head_r7_s0"});
        CHILDREN.put("man_head_l8",new String[]{"man_head_l8_lo","man_head_l8_s0","man_head_l8_s1"});
        CHILDREN.put("man_head_l9",new String[]{"man_head_l9_lo","man_head_l9_s0","man_head_l9_s1"});
        CHILDREN.put("man_head_t10",new String[]{"man_head_t10_lo","man_head_t10_s0","man_head_t10_s1"});
        CHILDREN.put("man_head_t11",new String[]{"man_head_t11_lo","man_head_t11_s0","man_head_t11_s1"});
        CHILDREN.put("beast_head",new String[]{"beast_crest0","beast_crest1r","beast_crest1l"});
        CHILDREN.put("jaw",new String[]{"man_jaw","mask_mouth","beast_jaw"});
        CHILDREN.put("right_ear",new String[]{"beast_right_ear"});
        CHILDREN.put("left_ear",new String[]{"beast_left_ear"});
        CHILDREN.put("right_arm",new String[]{"man_right_arm_f0","man_right_arm_f1","man_right_arm_b2","man_right_arm_b3","man_right_arm_r4","man_right_arm_l5","man_right_arm_t6","man_right_jacket","beast_right_arm","right_forearm"});
        CHILDREN.put("man_right_arm_f0",new String[]{"man_right_arm_f0_lo","man_right_arm_f0_s0","man_right_arm_f0_s1"});
        CHILDREN.put("man_right_arm_f1",new String[]{"man_right_arm_f1_lo","man_right_arm_f1_s0"});
        CHILDREN.put("man_right_arm_b2",new String[]{"man_right_arm_b2_lo","man_right_arm_b2_s0"});
        CHILDREN.put("man_right_arm_b3",new String[]{"man_right_arm_b3_lo","man_right_arm_b3_s0"});
        CHILDREN.put("man_right_arm_r4",new String[]{"man_right_arm_r4_lo","man_right_arm_r4_s0","man_right_arm_r4_s1"});
        CHILDREN.put("man_right_arm_l5",new String[]{"man_right_arm_l5_lo","man_right_arm_l5_s0","man_right_arm_l5_s1"});
        CHILDREN.put("man_right_arm_t6",new String[]{"man_right_arm_t6_s0"});
        CHILDREN.put("right_forearm",new String[]{"man_right_forearm_f0","man_right_forearm_f1","man_right_forearm_b2","man_right_forearm_b3","man_right_forearm_r4","man_right_forearm_l5","man_right_jacket_cuff","beast_right_forearm","right_hand"});
        CHILDREN.put("man_right_forearm_f0",new String[]{"man_right_forearm_f0_lo","man_right_forearm_f0_s0"});
        CHILDREN.put("man_right_forearm_f1",new String[]{"man_right_forearm_f1_lo","man_right_forearm_f1_s0","man_right_forearm_f1_s1"});
        CHILDREN.put("man_right_forearm_b2",new String[]{"man_right_forearm_b2_lo","man_right_forearm_b2_s0"});
        CHILDREN.put("man_right_forearm_b3",new String[]{"man_right_forearm_b3_lo","man_right_forearm_b3_s0"});
        CHILDREN.put("man_right_forearm_r4",new String[]{"man_right_forearm_r4_lo","man_right_forearm_r4_s0","man_right_forearm_r4_s1"});
        CHILDREN.put("man_right_forearm_l5",new String[]{"man_right_forearm_l5_lo","man_right_forearm_l5_s0"});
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
        CHILDREN.put("left_arm",new String[]{"man_left_arm_f0","man_left_arm_f1","man_left_arm_b2","man_left_arm_b3","man_left_arm_r4","man_left_arm_l5","man_left_arm_t6","man_left_jacket","beast_left_arm","left_forearm"});
        CHILDREN.put("man_left_arm_f0",new String[]{"man_left_arm_f0_lo","man_left_arm_f0_s0","man_left_arm_f0_s1"});
        CHILDREN.put("man_left_arm_f1",new String[]{"man_left_arm_f1_lo","man_left_arm_f1_s0"});
        CHILDREN.put("man_left_arm_b2",new String[]{"man_left_arm_b2_lo","man_left_arm_b2_s0"});
        CHILDREN.put("man_left_arm_b3",new String[]{"man_left_arm_b3_lo","man_left_arm_b3_s0"});
        CHILDREN.put("man_left_arm_r4",new String[]{"man_left_arm_r4_lo","man_left_arm_r4_s0","man_left_arm_r4_s1"});
        CHILDREN.put("man_left_arm_l5",new String[]{"man_left_arm_l5_lo","man_left_arm_l5_s0","man_left_arm_l5_s1"});
        CHILDREN.put("man_left_arm_t6",new String[]{"man_left_arm_t6_s0"});
        CHILDREN.put("left_forearm",new String[]{"man_left_forearm_f0","man_left_forearm_f1","man_left_forearm_b2","man_left_forearm_b3","man_left_forearm_r4","man_left_forearm_l5","man_left_jacket_cuff","beast_left_forearm","left_hand"});
        CHILDREN.put("man_left_forearm_f0",new String[]{"man_left_forearm_f0_lo","man_left_forearm_f0_s0"});
        CHILDREN.put("man_left_forearm_f1",new String[]{"man_left_forearm_f1_lo","man_left_forearm_f1_s0","man_left_forearm_f1_s1"});
        CHILDREN.put("man_left_forearm_b2",new String[]{"man_left_forearm_b2_lo","man_left_forearm_b2_s0"});
        CHILDREN.put("man_left_forearm_b3",new String[]{"man_left_forearm_b3_lo","man_left_forearm_b3_s0"});
        CHILDREN.put("man_left_forearm_r4",new String[]{"man_left_forearm_r4_lo","man_left_forearm_r4_s0","man_left_forearm_r4_s1"});
        CHILDREN.put("man_left_forearm_l5",new String[]{"man_left_forearm_l5_lo","man_left_forearm_l5_s0"});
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
        CHILDREN.put("right_shin",new String[]{"man_right_shin_f0","man_right_shin_f1","man_right_shin_b2","man_right_shin_b3","man_right_shin_r4","man_right_shin_l5","beast_right_shin","right_foot"});
        CHILDREN.put("man_right_shin_f0",new String[]{"man_right_shin_f0_lo","man_right_shin_f0_s0","man_right_shin_f0_s1"});
        CHILDREN.put("man_right_shin_f1",new String[]{"man_right_shin_f1_lo","man_right_shin_f1_s0","man_right_shin_f1_s1"});
        CHILDREN.put("man_right_shin_b2",new String[]{"man_right_shin_b2_lo","man_right_shin_b2_s0"});
        CHILDREN.put("man_right_shin_b3",new String[]{"man_right_shin_b3_lo","man_right_shin_b3_s0","man_right_shin_b3_s1"});
        CHILDREN.put("man_right_shin_r4",new String[]{"man_right_shin_r4_lo","man_right_shin_r4_s0","man_right_shin_r4_s1"});
        CHILDREN.put("man_right_shin_l5",new String[]{"man_right_shin_l5_lo","man_right_shin_l5_s0","man_right_shin_l5_s1"});
        CHILDREN.put("right_foot",new String[]{"beast_right_foot"});
        CHILDREN.put("left_leg",new String[]{"man_left_leg","beast_left_leg","left_shin"});
        CHILDREN.put("left_shin",new String[]{"man_left_shin_f0","man_left_shin_f1","man_left_shin_b2","man_left_shin_b3","man_left_shin_r4","man_left_shin_l5","beast_left_shin","left_foot"});
        CHILDREN.put("man_left_shin_f0",new String[]{"man_left_shin_f0_lo","man_left_shin_f0_s0","man_left_shin_f0_s1"});
        CHILDREN.put("man_left_shin_f1",new String[]{"man_left_shin_f1_lo","man_left_shin_f1_s0","man_left_shin_f1_s1"});
        CHILDREN.put("man_left_shin_b2",new String[]{"man_left_shin_b2_lo","man_left_shin_b2_s0"});
        CHILDREN.put("man_left_shin_b3",new String[]{"man_left_shin_b3_lo","man_left_shin_b3_s0","man_left_shin_b3_s1"});
        CHILDREN.put("man_left_shin_r4",new String[]{"man_left_shin_r4_lo","man_left_shin_r4_s0","man_left_shin_r4_s1"});
        CHILDREN.put("man_left_shin_l5",new String[]{"man_left_shin_l5_lo","man_left_shin_l5_s0","man_left_shin_l5_s1"});
        CHILDREN.put("left_foot",new String[]{"beast_left_foot"});
    }
    // </joints>

    private static float smooth(float a,float b,float v){float k=Mth.clamp((v-a)/(b-a),0,1);return k*k*(3-2*k);}

    @Override public void setupAnim(DanielEntity e,float swing,float amount,float age,float yaw,float pitch){
        airborne(e.onGround()?0:1,(float)(e.getY()-e.yo));
        pose(e.form(),e.act(),e.actAge()+(age-(int)age),e.change(),e.jacket(),e.holding(),e.masked(),swing,amount,age,yaw,pitch);
        if(e.form()==DanielEntity.HUMAN)jaw.xRot+=.28F*e.speech(age-e.tickCount);
    }
    private float twitchAt;private boolean holdingNow;
    /** Off the floor (1) or on it (0), and how fast he is going up (or, below zero, down), in blocks a tick: from the entity, which every
     *  client is sent, so every reader sees the same leap. */
    private float air,rise;
    public void airborne(float air,float rise){this.air=air;this.rise=rise;}
    /** The whole pose from plain values, so it can be drawn without an entity (DanielVisualProof). */
    public void pose(int form,int act,float t,float change,boolean jacketOn,boolean holding,boolean masked,float swing,float amount,float age,float yaw,float pitch){
        root.getAllParts().forEach(ModelPart::resetPose);twitchAt=change;holdingNow=holding;
        float c=form==DanielEntity.HUMAN?0:form==DanielEntity.BEAST||form==DanielEntity.DEAD?1:change;
        // Where the joints are: the man's places, the beast's, or between.
        float k=smooth(.12F,.9F,c);
        for(int i=0;i<joints.length;i++){var j=joints[i];if(j==null)continue;float[] a=MAN[i],b=BEAST[i];
            j.x=Mth.lerp(k,a[0],b[0]);j.y=Mth.lerp(k,a[1],b[1]);j.z=Mth.lerp(k,a[2],b[2]);j.xRot=Mth.lerp(k,a[3],b[3]);j.yRot=Mth.lerp(k,a[4],b[4]);j.zRot=Mth.lerp(k,a[5],b[5]);}
        // Whose boxes are drawn, and how big.
        float stretch=1+.14F*smooth(.25F,.75F,c);boolean manShown=c<.82F;
        for(var p:man){p.visible=manShown;var tile=tiles.get(p);if(tile!=null){if(tile[5]==SHRED)p.visible=false;continue;}p.xScale=p.zScale=stretch;p.yScale=1+.06F*smooth(.25F,.75F,c);}
        for(var p:jacket){p.visible=jacketOn&&c<.04F;}
        for(var p:beast){float start=talons.contains(p)?.08F:locks.contains(p)?.22F:legs.contains(p)?.4F:rightBeast.contains(p)?.06F:headBeast.contains(p)?.3F:.14F;float g=smooth(start,.95F,c);p.visible=c>start;float s=.5F+.5F*g;p.xScale=p.yScale=p.zScale=s;}
        // A reused model also renders fully human frames, which never enter tearing().
        if(sinew!=null)sinew.visible=c>.32F&&c<.5F;
        if(c>0&&c<1)tearing(c);
        if(held!=null)held.visible=holding&&form==DanielEntity.BEAST;
        boolean walking=amount>.05F;float w=swing*.6662F;float a=Math.min(1,amount);
        if(form==DanielEntity.HUMAN)man(act,t,w,a,yaw,pitch);
        else if(form==DanielEntity.CHANGING)changing(c,t,age,w,a);
        else if(form==DanielEntity.DEAD)lie();
        else beast(act,t,w,a,walking,yaw,pitch);
        mask(form,act,t,c,masked,age);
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
            case DanielEntity.SWEAT->{
                sit();float wipe=smooth(0,5,t)*(1-smooth(16,24,t));
                rightArm.xRot=-.55F-1.75F*wipe;rightArm.yRot=.5F*wipe;
                rightForearm.xRot=-.5F+(-.4F+Mth.sin(t*.15F)*.15F)*wipe;
                leftArm.xRot=-.55F;leftForearm.xRot=-.5F;head.xRot=-.1F+.25F*wipe;body.xRot=.08F*wipe;}
            case DanielEntity.COAT_OFF->{
                sit();float reach=smooth(0,9,t)*(1-smooth(10,19,t));
                body.yRot=-.32F*reach;body.zRot=-.11F*reach;head.xRot=-.1F+.29F*reach;
                rightArm.xRot=-.55F+1.48F*reach;rightArm.zRot=.29F*reach;rightForearm.xRot=-.5F-.24F*reach;
                leftArm.xRot=-.55F-.45F*reach;leftForearm.xRot=-.5F-.42F*reach;}
            case DanielEntity.CATCH->{
                // The hand snaps out, then draws the glass in. His weight never leaves the seat.
                sit();float snap=smooth(0,2,t),back=smooth(6,14,t),hold=1-smooth(21,33,t);
                rightArm.xRot=-.55F+(-.8F*snap+.75F*back)*hold;rightArm.yRot=(-.35F*snap+.25F*back)*hold;
                rightForearm.xRot=-.5F+(.3F*snap-1.1F*back)*hold;
                leftArm.xRot=-.55F;leftForearm.xRot=-.5F;head.xRot=-.1F+(.45F*snap-.1F*back)*hold;
                body.xRot=.1F*snap*(1-back);}
            case DanielEntity.RISE->{
                float u=Mth.clamp(t/DanielEntity.RISE_TICKS,0,1),lean=smooth(0,.36F,u)*(1-smooth(.42F,1,u));
                float seated=1-smooth(.2F,1,u);
                sit(seated);body.xRot=.36F*lean;head.xRot=-.1F*seated-.16F*lean;
                rightArm.xRot=leftArm.xRot=-.55F*seated-.16F*lean;
                rightForearm.xRot=leftForearm.xRot=-.15F-.35F*seated;}
            case DanielEntity.BACK->{
                // His back has gone: bent a little at the hips with the knees soft, one hand pressed flat to the small of it, the other on
                // his thigh, the head down, breathing through it.
                float s=t*.6F,ache=Mth.sin(s)*.04F;body.xRot=.32F+ache;hips.y+=.8F;rightLeg.xRot=-.22F;leftLeg.xRot=-.18F;rightShin.xRot=.38F;leftShin.xRot=.32F;
                leftArm.xRot=.75F;leftArm.zRot=.25F;leftArm.yRot=.35F;leftForearm.xRot=-1.5F;
                rightArm.xRot=-.42F+ache;rightArm.zRot=-.05F;rightForearm.xRot=-.35F;
                head.xRot=.05F;neck.xRot=Mth.sin(s*2.3F)*.04F;}
            case DanielEntity.BRACE->{body.xRot=.4F;rightArm.xRot=-1.2F;leftArm.xRot=-1.2F;}
            default->{float breath=Mth.sin(t*.06F)*.02F;body.xRot+=breath;}
        }
        // From the turn on, he cannot keep still: a shoulder, the fingers, the jaw go on their own.
        float twitch=twitchAt;
        if(twitch>0){float n=t*1.7F;rightArm.zRot+=Mth.sin(n*1.3F)*Mth.sin(n*.31F)*.18F*twitch*12;rightFingers.xRot+=Math.abs(Mth.sin(n*2.1F))*.6F*twitch*12;
            leftFingers.xRot+=Math.abs(Mth.sin(n*1.7F+1))*.5F*twitch*12;head.zRot+=Mth.sin(n*.9F)*Mth.sin(n*.23F)*.1F*twitch*12;}
    }
    /** Sitting on a folding chair: the hips down to its seat, the thighs out level, the shins down. */
    private void sit(){sit(1);}
    private void sit(float amount){
        hips.y+=7.5F*amount;
        rightLeg.xRot=leftLeg.xRot=-1.45F*amount;
        rightShin.xRot=leftShin.xRot=1.45F*amount;
        rightLeg.yRot=.1F*amount;leftLeg.yRot=-.1F*amount;
    }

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
            float crack=smooth(start-.08F,start,c),u=smooth(start,start+.3F,c);
            if(t[5]==STRIP){float out=bulge+.3F*crack+.5F*u;
                p.x+=t[0]*out;p.y+=t[1]*out+11*u*u*u;p.z+=t[2]*out;
                // It only lifts at its foot, then hangs: a strip that turned far would stand out from his bent back like a quill.
                curl(p,t,.5F*smooth(0,.5F,u));
                p.yRot+=t[4]*u;float crumple=1-.35F*u;p.xScale*=crumple;p.zScale*=crumple;
                p.visible&=u<.9F;}
            else if(t[5]==FLAP){
                // The flap under it tears along its own line first, then rolls back on itself further than the strip does, and
                // stretches as it goes, twisting the other way.
                curl(p,t,.18F*crack+1.15F*smooth(0,.7F,u));p.yScale*=1+.4F*u;p.yRot-=t[4]*.7F*u;p.zRot+=t[4]*.35F*crack*(1-u);}
            else{
                // A shred of him still holding on behind it: it draws out long and thin as the strip pulls away, and snaps.
                p.visible=c<.82F&&crack>.3F&&u<.72F;float len=1+2.5F*crack+5*u,thin=1/(1+1.5F*u);
                if(t[2]!=0){p.zScale*=len;p.xScale*=thin;p.yScale*=thin;}
                else if(t[0]!=0){p.xScale*=len;p.yScale*=thin;p.zScale*=thin;}
                else{p.yScale*=len;p.xScale*=thin;p.zScale*=thin;}}}
        if(sinew!=null){float rip=smooth(.3F,.5F,c);sinew.xScale*=1+6*rip;}
        // His mouth and chin, wrenched down with the jaw and torn off as the muzzle pushes out.
        float wrench=smooth(.24F,.48F,c);
        if(manJaw!=null){manJaw.xRot+=.95F*wrench;manJaw.y+=1.8F*wrench;manJaw.zRot+=.2F*wrench;manJaw.visible&=c<.56F;}
    }
    /** The three parts of a strip of his skin (tools/draw_daniel.py): the strip, the flap that hangs from it, a shred of flesh. */
    private static final int STRIP=0,FLAP=1,SHRED=2;
    /** A strip, or its flap, turning away from him at its foot, whichever way its face of him looks. */
    private static void curl(ModelPart p,float[] t,float by){
        if(t[2]<0)p.xRot-=by;else if(t[2]>0)p.xRot+=by;else if(t[0]<0)p.zRot+=by;else if(t[0]>0)p.zRot-=by;else p.xRot+=1.6F*by;}
    /**
     * A part of the man's skin from its name (tools/draw_daniel.py): man_<piece>_<face letter><n> is a strip, with _lo its lower flap
     * and _s<k> a shred of flesh behind it. Returns its outward direction, when it goes (the arms first, then the chest, the head,
     * the shins; each strip a little apart from its neighbours, its flap and shreds with it), which way it twists as it falls, and
     * which of the three it is. A left limb's strips are the right's mirrored, so their sides swap.
     */
    private static float[] tileOf(String n){
        if(!n.startsWith("man_")||n.contains("jacket"))return null;
        int kind=STRIP;String base=n;
        if(n.endsWith("_lo")){kind=FLAP;base=n.substring(0,n.length()-3);}
        else{int s=n.lastIndexOf("_s");if(s>0&&s+2<n.length()&&n.substring(s+2).chars().allMatch(Character::isDigit)){kind=SHRED;base=n.substring(0,s);}}
        int cut=base.lastIndexOf('_');if(cut<0||cut+2>base.length())return null;
        char f=base.charAt(cut+1);String rest=base.substring(cut+2);
        if(rest.isEmpty()||!rest.chars().allMatch(Character::isDigit)||"fbrlt".indexOf(f)<0)return null;
        boolean left=base.contains("_left_");
        float x=f=='r'?(left?1:-1):f=='l'?(left?-1:1):0,y=f=='t'?-1:0,z=f=='f'?-1:f=='b'?1:0;
        float at=base.contains("_forearm_")?.2F:base.contains("_arm_")?.24F:base.startsWith("man_body")?.3F:base.startsWith("man_head")?.42F:.48F;
        int h=Math.abs(base.hashCode());
        return new float[]{x,y,z,at+(h%97)/97F*.16F,((h/97)%2==0?1:-1)*(.2F+(h%13)/13F*.4F),kind};
    }
    // ------------------------------------------------------------------------------------------------ his face
    /**
     * Where each piece of his face sits once it has ridden out on the beast (from its joint, the head's or the jaw's, as the game's
     * axes run): his hair and forehead laid back along the bridge of the muzzle, face up; his eyes and nose standing across the root
     * of the snout, which comes out through him under his nose; his mouth and chin round the root of the lower jaw, which comes out
     * through his mouth. Then how far each is turned, and stretched across and down.
     */
    private static final float[][] MASK={{0,-5F,-4.7F,-1.4F,.85F,1.18F},{0,-4.4F,-8.2F,0,.8F,1},{0,0,-4.3F,0,.75F,1}};
    /**
     * His face, which does not slough off with the rest of his skin. As a man it is simply his face. Through the change it swells out
     * with the rest of him, and then, while the rest sloughs away, it is carried out on the brow and the muzzle as they grow and is
     * stretched over them, torn where they come through it. The beast wears it until it is rid of it: the face loosens as he winds
     * his head round and is gone at the whip (UNMASK_SLING; the server throws it, DanielFace), or slides off the muzzle into his open
     * mouth and is gone when the jaws shut (UNMASK_SWALLOW).
     */
    private void mask(int form,int act,float t,float c,boolean masked,float age){
        if(maskBrow==null)return;
        ModelPart[] ps={maskBrow,maskEyes,maskMouth};
        boolean shown=form==DanielEntity.HUMAN||form==DanielEntity.CHANGING||masked&&!(act==DanielEntity.UNMASK_SLING&&t>=DanielEntity.SLING_AT)
            &&!(act==DanielEntity.UNMASK_SWALLOW&&t>=DanielEntity.SWALLOW_AT);
        for(var p:ps)p.visible=shown;
        if(!shown||form==DanielEntity.HUMAN)return;
        float m=smooth(.4F,.88F,c),s=.5F+.5F*smooth(.3F,.95F,c),bulge=.9F*smooth(.08F,.4F,c)*(1-m);
        for(int i=0;i<3;i++){var p=ps[i];float[] to=MASK[i];
            p.x=Mth.lerp(m,p.x,to[0]*s);p.y=Mth.lerp(m,p.y,to[1]*s);p.z=Mth.lerp(m,p.z,to[2]*s)-bulge;
            p.xRot=Mth.lerp(m,p.xRot,to[3]);p.xScale=Mth.lerp(m,1,to[4]);p.yScale=Mth.lerp(m,1,to[5]*s);
            if(form==DanielEntity.CHANGING)p.xRot+=Mth.sin(age*1.3F+i)*.04F*m;}
        if(act==DanielEntity.UNMASK_SLING){
            float k=smooth(0,DanielEntity.SLING_AT,t);
            maskBrow.xRot+=.5F*k;maskBrow.z-=1.2F*k;maskEyes.z-=1.4F*k;maskEyes.xRot-=.3F*k;maskMouth.z-=1F*k;maskMouth.xRot+=.4F*k;}
        else if(act==DanielEntity.UNMASK_SWALLOW){
            float k=smooth(4,DanielEntity.SWALLOW_AT-2,t);
            maskBrow.y=Mth.lerp(k,maskBrow.y,1.5F);maskBrow.z=Mth.lerp(k,maskBrow.z,-9.5F);maskBrow.xRot+=1.4F*k;
            maskEyes.y=Mth.lerp(k,maskEyes.y,1.2F);maskEyes.z=Mth.lerp(k,maskEyes.z,-10.5F);maskEyes.xRot+=1.1F*k;
            maskMouth.y=Mth.lerp(k,maskMouth.y,-1.5F);maskMouth.z=Mth.lerp(k,maskMouth.z,-6F);maskMouth.xRot-=1.2F*k;
            for(var p:ps){p.xScale*=1-.45F*k;p.yScale*=1-.45F*k;}}
    }
    /** The middle of his head in the model's space as he is posed, in blocks (DanielVisualProof frames its close views on it). */
    public org.joml.Vector3f headAt(){var p=new PoseStack();for(var j:new ModelPart[]{root,hips,body,neck,head})j.translateAndRotate(p);
        var v=new org.joml.Vector4f(0,-3/16F,-4/16F,1);p.last().pose().transform(v);return new org.joml.Vector3f(v.x,v.y,v.z);}
    /** His face as it came off him, laid flat, its middle at the origin and its front toward -z (GoodNightClientEvents' DanielFace). */
    public void face(PoseStack poses,VertexConsumer out,int light,int overlay){
        if(maskBrow==null)return;
        for(var p:new ModelPart[]{maskBrow,maskEyes,maskMouth}){p.resetPose();p.visible=true;}
        poses.pushPose();poses.translate(0,4/16F,3.5F/16);
        maskBrow.render(poses,out,light,overlay);maskEyes.render(poses,out,light,overlay);
        var j=jaw.getInitialPose();poses.translate(j.x/16,j.y/16,j.z/16);maskMouth.render(poses,out,light,overlay);
        poses.popPose();
    }

    /** A bone going: nothing, then all at once a wrong angle, then easing off. */
    private static float snap(float c,float at){return smooth(at,at+.015F,c)*(1-smooth(at+.07F,at+.16F,c));}

    // ------------------------------------------------------------------------------------------------ the beast
    private void beast(int act,float t,float w,float a,boolean walking,float yaw,float pitch){
        head.yRot=Mth.clamp(yaw,-60,60)*Mth.DEG_TO_RAD*.7F;neck.yRot=Mth.clamp(yaw,-60,60)*Mth.DEG_TO_RAD*.3F;head.xRot+=pitch*Mth.DEG_TO_RAD*.5F;
        float breath=Mth.sin(t*.12F);body.xRot+=breath*.03F;jaw.xRot+=.08F+breath*.04F;
        // Never upright and plodding: low, the back bent and the weight forward, the shoulders rolling against the hips, the hands hanging
        // ready. The faster he goes the lower and longer the stride; the head stays level and steady while the body moves under it.
        float run=Mth.clamp((a-.25F)/.55F,0,1),roll=Mth.sin(w)*a;
        body.xRot+=.2F*a+.25F*run;body.yRot+=roll*.14F;body.zRot+=Mth.cos(w)*.06F*a;
        float stride=.75F+.4F*run;
        rightLeg.xRot+=Mth.cos(w)*stride*a-.2F*run;leftLeg.xRot+=Mth.cos(w+Mth.PI)*stride*a-.2F*run;
        rightShin.xRot+=(.15F+Math.max(0,Mth.sin(w))*.85F)*a;leftShin.xRot+=(.15F+Math.max(0,-Mth.sin(w))*.85F)*a;
        rightArm.xRot+=Mth.cos(w+Mth.PI)*(.55F+.45F*run)*a-.25F*a;leftArm.xRot+=Mth.cos(w)*(.55F+.45F*run)*a-.25F*a;
        rightArm.zRot-=.1F*a;leftArm.zRot+=.1F*a;rightForearm.xRot-=(.2F+Math.max(0,Mth.sin(w))*.35F)*a;leftForearm.xRot-=(.2F+Math.max(0,-Mth.sin(w))*.35F)*a;
        head.xRot-=(.2F*a+.25F*run);head.yRot-=roll*.12F;
        rightEar.xRot+=Mth.sin(w*2)*.1F*a;leftEar.xRot+=Mth.sin(w*2+.7F)*.1F*a;
        // Never quite still: the fingers work, the shoulders rise and fall with the breath, the head ticks round at small sounds.
        float idle=1-Math.min(1,a*3);rightFingers.xRot+=(.25F+Mth.sin(t*.21F)*.2F)*idle;leftFingers.xRot+=(.25F+Mth.sin(t*.17F+1)*.2F)*idle;
        rightArm.zRot+=breath*.03F*idle;leftArm.zRot-=breath*.03F*idle;head.yRot+=tick(t)*.35F*idle;rightEar.yRot+=tick(t+40)*.3F*idle;leftEar.yRot-=tick(t+70)*.3F*idle;
        switch(act){
            case DanielEntity.STALK->{
                // Low and slow and deliberate, the belly near the floor: each hand set down before the foot behind it moves, the head
                // level and dead still on the neck while the shoulders roll under it, the ears forward, the jaw shut.
                float s=w;body.xRot+=.6F;body.zRot+=Mth.sin(s)*.05F;
                rightLeg.xRot=-1.05F+Mth.cos(s)*.45F*a;leftLeg.xRot=-1.05F+Mth.cos(s+Mth.PI)*.45F*a;rightShin.xRot=1.75F+Math.max(0,Mth.sin(s))*.4F*a;leftShin.xRot=1.75F+Math.max(0,-Mth.sin(s))*.4F*a;
                rightArm.xRot=-1.05F+Mth.cos(s+Mth.PI*.7F)*.45F*a;leftArm.xRot=-1.05F+Mth.cos(s-Mth.PI*.3F)*.45F*a;rightArm.zRot=-.12F;leftArm.zRot=.12F;
                rightForearm.xRot=-.35F-Math.max(0,Mth.sin(s+Mth.PI*.7F))*.5F*a;leftForearm.xRot=-.35F-Math.max(0,Mth.sin(s-Mth.PI*.3F))*.5F*a;
                rightFingers.xRot=.15F;leftFingers.xRot=.15F;head.xRot=-.75F;head.yRot=yaw*Mth.DEG_TO_RAD*.5F;neck.xRot-=.1F;
                rightEar.xRot-=.45F;leftEar.xRot-=.45F;rightEar.yRot+=.2F;leftEar.yRot-=.2F;jaw.xRot=.04F;}
            case DanielEntity.LOPE->{
                // Running with the scent: on all fours, the back long and flat, the hands reaching out ahead and pulling the ground
                // under him, the legs gathering and driving together, the head low and level between the shoulders, the mouth open.
                float s=w*.85F+t*.25F,gather=Mth.sin(s);body.xRot+=.8F+gather*.1F;body.yRot*=.5F;
                rightLeg.xRot=-.7F+Mth.cos(s)*1.05F;leftLeg.xRot=-.7F+Mth.cos(s+.5F)*1.05F;rightShin.xRot=1.25F+Math.max(0,Mth.sin(s))*.7F;leftShin.xRot=1.25F+Math.max(0,Mth.sin(s+.5F))*.7F;
                rightArm.xRot=-1.35F+Mth.cos(s+Mth.PI)*1.0F;leftArm.xRot=-1.35F+Mth.cos(s+Mth.PI+.45F)*1.0F;rightArm.zRot=-.1F;leftArm.zRot=.1F;
                rightForearm.xRot=-.2F-Math.max(0,Mth.sin(s+Mth.PI))*.7F;leftForearm.xRot=-.2F-Math.max(0,Mth.sin(s+Mth.PI+.45F))*.7F;
                rightClaws.xRot+=.35F;leftClaws.xRot+=.35F;head.xRot=-.95F-gather*.08F;jaw.xRot+=.3F+Math.abs(gather)*.15F;
                rightEar.xRot+=.55F;leftEar.xRot+=.55F;rightEar.zRot-=.15F;leftEar.zRot+=.15F;}
            case DanielEntity.POUNCE->{
                int g=io.github.knaitoe.theoldesthouse.labyrinth.GoodNightBeast.GATHER;
                if(air<.5F&&t<g+2){
                    // Gathered to spring: right down on his haunches, the hindquarters working side to side as he sets his feet, the
                    // hands down in front, the head up and dead still on whoever it is, the lips back.
                    float p=smooth(0,4,t),wag=Mth.sin(t*2.6F)*(1-smooth(4,g,t));hips.x+=wag*.7F*p;body.yRot+=wag*.08F;
                    body.xRot+=.75F*p;rightLeg.xRot=-1.25F*p-.45F*(1-p);leftLeg.xRot=-1.2F*p-.45F*(1-p);rightShin.xRot=2.0F*p+1.05F*(1-p);leftShin.xRot=1.95F*p+1.05F*(1-p);
                    rightArm.xRot=-1.15F*p;leftArm.xRot=-1.1F*p;rightForearm.xRot=-.25F*p;leftForearm.xRot=-.25F*p;rightClaws.xRot+=.4F*p;leftClaws.xRot+=.4F*p;
                    head.xRot=-1.0F*p;jaw.xRot+=.3F*p;rightEar.xRot+=.65F*p;leftEar.xRot+=.65F*p;}
                else leap(1,t);}
            case DanielEntity.HOP->{if(air>.5F)hopping(t);else{float p=1-smooth(0,5,t);body.xRot+=.35F*p;rightLeg.xRot-=.5F*p;leftLeg.xRot-=.5F*p;rightShin.xRot+=.9F*p;leftShin.xRot+=.9F*p;}}
            case DanielEntity.WINDUP->{
                // Set to charge: down low, a hind foot pawing back, the shoulders bunched, the head lowered and the jaws open.
                float p=Mth.clamp(t/8F,0,1),paw=Math.max(0,Mth.sin(t*.9F))*p;body.xRot+=.55F*p;rightLeg.xRot-=.7F*p-paw*.6F;leftLeg.xRot-=.55F*p;rightShin.xRot+=1.1F*p+paw*.3F;leftShin.xRot+=.95F*p;
                rightArm.xRot-=.9F*p;leftArm.xRot-=.9F*p;rightArm.zRot-=.3F*p;leftArm.zRot+=.3F*p;head.xRot-=.55F*p;jaw.xRot+=.45F*p;rightEar.xRot+=.6F*p;leftEar.xRot+=.6F*p;}
            case DanielEntity.RUN->{
                // Away into the woods for the joy of it: bounding, the head up, the ears loose and flopping, the mouth open, the arms
                // flung wide and easy.
                float s=t*.75F,bound=Math.abs(Mth.sin(s));body.xRot+=.3F-bound*.12F;hips.y-=1.2F+bound*1.8F;head.xRot-=.05F+bound*.1F;
                rightLeg.xRot=Mth.cos(s)*1.2F-.25F;leftLeg.xRot=Mth.cos(s+Mth.PI*.2F)*1.2F-.25F;rightShin.xRot+=.4F+Mth.sin(s)*.5F;leftShin.xRot+=.4F-Mth.sin(s)*.5F;
                rightArm.xRot=-.5F+Mth.cos(s+Mth.PI)*1.3F;leftArm.xRot=-.5F+Mth.cos(s+Mth.PI*1.2F)*1.3F;rightArm.zRot-=.35F;leftArm.zRot+=.35F;rightFingers.xRot-=.2F;leftFingers.xRot-=.2F;
                jaw.xRot+=.35F+Mth.sin(s*2)*.12F;rightEar.xRot+=.3F+Mth.sin(s*2+.5F)*.35F;leftEar.xRot+=.3F+Mth.sin(s*2+1.1F)*.35F;rightEar.zRot-=.2F;leftEar.zRot+=.2F;}
            case DanielEntity.CHARGE_RUN->{float s=t*.9F;body.xRot+=.6F;hips.y-=2.5F;rightArm.xRot=-.9F+Mth.cos(s)*1.1F;leftArm.xRot=-.9F+Mth.cos(s+Mth.PI*.85F)*1.1F;
                rightLeg.xRot=Mth.cos(s+Mth.PI)*1.1F-.5F;leftLeg.xRot=Mth.cos(s+Mth.PI*.15F)*1.1F-.5F;rightShin.xRot+=.5F+Mth.sin(s)*.4F;leftShin.xRot+=.5F-Mth.sin(s)*.4F;head.xRot-=.55F;jaw.xRot+=.25F;}
            case DanielEntity.LUNGE->{
                // A snap forward off the back foot, both hands raking down, then back on his haunches.
                float p=smooth(0,3,t),back=smooth(6,12,t),o=p*(1-back);body.xRot+=.55F*o+.25F*back;
                rightLeg.xRot+=.55F*o-.5F*back;leftLeg.xRot-=.8F*o+.4F*back;leftShin.xRot+=.9F*o+.7F*back;rightShin.xRot+=.2F*o+.7F*back;
                float rake=smooth(2,7,t);rightArm.xRot-=2.2F*o-1.2F*rake*o;leftArm.xRot-=2.0F*o-1.1F*rake*o;rightArm.zRot+=.25F*o;leftArm.zRot-=.25F*o;
                rightForearm.xRot+=.3F*o;leftForearm.xRot+=.3F*o;jaw.xRot+=.75F*o;head.xRot-=.35F*o;rightClaws.xRot+=.6F*o;leftClaws.xRot+=.6F*o;}
            case DanielEntity.SWEEP->{float p=Mth.clamp(t/6F,0,1);rightArm.xRot-=1.4F;rightArm.yRot+=-.9F+1.8F*p;rightArm.zRot-=.4F;body.yRot=-.3F+.6F*p;jaw.xRot+=.5F;}
            case DanielEntity.FEED->{
                // Over a body: right down on his haunches, both hands planted on it. Each mouthful, the head goes down into them, worries
                // side to side, wrenches back and up with the neck stretched, and the jaws work at it before the head goes down again.
                float c=t%44F,in=smooth(0,6,t),dip=smooth(0,8,c)*(1-smooth(26,31,c)),worry=smooth(10,13,c)*(1-smooth(23,26,c)),rip=smooth(26,30,c)*(1-smooth(34,44,c)),chew=smooth(30,33,c);
                body.xRot+=.95F*in+.15F*dip;hips.y-=2.5F*in;rightLeg.xRot=-1.35F*in;leftLeg.xRot=-1.25F*in;rightShin.xRot=2.05F*in;leftShin.xRot=2.0F*in;
                rightArm.xRot=-.95F*in+rip*.15F;leftArm.xRot=-.9F*in+rip*.15F;rightArm.zRot=-.18F*in;leftArm.zRot=.18F*in;rightForearm.xRot=-.15F*in;leftForearm.xRot=-.15F*in;
                rightClaws.xRot+=.7F*in;leftClaws.xRot+=.7F*in;rightFingers.xRot+=.5F*in;leftFingers.xRot+=.5F*in;
                head.xRot=.35F*dip-.75F*rip;neck.xRot+=.3F*dip-.35F*rip;head.yRot=Mth.sin(t*1.4F)*.32F*worry;head.zRot=Mth.sin(t*1.4F+.6F)*.12F*worry;body.yRot+=Mth.sin(t*1.4F)*.05F*worry;
                jaw.xRot+=.45F*dip+.25F*rip+Math.max(0F,Mth.sin(t*.95F))*.3F*chew*(1-dip);
                rightEar.xRot+=.6F*in;leftEar.xRot+=.6F*in;rightEar.zRot-=.2F*in;leftEar.zRot+=.2F*in;}
            case DanielEntity.TEAR->{float s=t*.7F;body.xRot+=.4F;rightArm.xRot=-1.7F+Mth.sin(s)*1.1F;leftArm.xRot=-1.7F+Mth.sin(s+Mth.PI)*1.1F;rightClaws.xRot+=.6F;leftClaws.xRot+=.6F;jaw.xRot+=.55F;head.xRot-=.2F;}
            case DanielEntity.RECOGNIZE,DanielEntity.WHIMPER->{
                // He softens: the jaw that hung open closes, the ears go down and back, the shoulders drop and the arms hang; he stands
                // up out of his crouch with the head tipped, one hand a little out, the mouth moving as if there were a word in it.
                float p=DanielEntity.softened(act,t);body.xRot-=.35F*p;hips.y+=1.2F*p;head.zRot+=.25F*p;head.xRot+=.15F*p;
                rightEar.zRot-=.6F*p;leftEar.zRot+=.6F*p;rightEar.xRot+=.55F*p;leftEar.xRot+=.55F*p;
                jaw.xRot-=(.08F+breath*.04F)*p;jaw.xRot+=Math.max(0F,Mth.sin(t*.25F))*.12F*p;
                rightArm.zRot+=.12F*p;leftArm.zRot-=.12F*p;rightArm.y+=.8F*p;leftArm.y+=.8F*p;leftArm.xRot+=.2F*p;
                rightArm.xRot-=.6F*p;rightForearm.xRot-=.3F*p;rightFingers.xRot-=.3F*p;rightClaws.xRot-=.2F*p;
                if(act==DanielEntity.WHIMPER){
                    // The small noise: the head goes down and in, the ears flat, the body curling round itself, a shiver through it.
                    float q=smooth(0,6,t),shiver=Mth.sin(t*2.1F)*.03F;head.xRot+=.4F*q;neck.xRot+=.15F*q;body.xRot+=.2F*q+shiver;rightEar.xRot+=.3F*q;leftEar.xRot+=.3F*q;
                    rightArm.xRot+=.3F*q;rightFingers.xRot+=.5F*q;jaw.xRot+=Mth.sin(t*.9F)*.05F*q;}}
            case DanielEntity.STAGGER->{float s=t*.5F;body.zRot+=Mth.sin(s)*.25F;head.zRot+=Mth.sin(s*1.6F)*.35F;head.xRot+=.3F;rightArm.zRot-=.4F+Mth.sin(s)*.2F;leftArm.zRot+=.4F-Mth.sin(s)*.2F;
                rightLeg.zRot+=Mth.sin(s)*.12F;leftLeg.zRot+=Mth.sin(s)*.12F;}
            case DanielEntity.DANCE_STEP->{
                // The man's dance (man(), DANCE): the same sway of the hips, the same arms bent and pumping on the same count, the head
                // rolling just behind the beat; only heavier, the claws out at the ends of the hands.
                float s=t*.22F;hips.x+=Mth.sin(s)*1.4F;body.zRot=Mth.sin(s)*.13F;rightArm.xRot=-1.2F+Mth.sin(s*2)*.5F;leftArm.xRot=-1.2F-Mth.sin(s*2)*.5F;
                rightArm.zRot=.3F;leftArm.zRot=-.3F;rightForearm.xRot=-.9F;leftForearm.xRot=-.9F;rightLeg.xRot=Mth.sin(s)*.35F;leftLeg.xRot=-Mth.sin(s)*.35F;
                head.zRot=Mth.sin(s+.6F)*.12F;jaw.xRot+=.15F;rightEar.zRot+=Mth.sin(s+.6F)*.12F;leftEar.zRot+=Mth.sin(s+.6F)*.12F;}
            case DanielEntity.HANDLE->{float s=t*.6F;rightArm.xRot-=1.25F;rightForearm.xRot+=.2F;rightHand.yRot=Mth.sin(s)*.5F;rightFingers.xRot+=.7F;body.xRot-=.1F;head.xRot+=.1F;}
            case DanielEntity.EXAMINE->{
                // His hands, held up in front of him and turned over, palm and back; the fingers curl in slowly, one hand and then the
                // other, the claws coming with them, and open again; his head follows whichever hand is moving.
                float s=t*.05F,curlR=.5F-.5F*Mth.cos(t*.16F),curlL=.5F-.5F*Mth.cos(t*.16F-1.6F);
                body.xRot-=.15F;rightArm.xRot-=.75F;leftArm.xRot-=.65F;rightArm.yRot+=.4F;leftArm.yRot-=.4F;rightForearm.xRot-=1.35F;leftForearm.xRot-=1.35F;
                rightHand.yRot=Mth.sin(s)*.9F;leftHand.yRot=-Mth.sin(s+1)*.9F;rightFingers.xRot=-.25F+1.25F*curlR;leftFingers.xRot=-.25F+1.25F*curlL;
                rightClaws.xRot+=.5F*curlR;leftClaws.xRot+=.5F*curlL;head.xRot+=.45F;head.yRot=(curlR-curlL)*.35F;jaw.xRot+=.1F;rightEar.xRot+=.15F;leftEar.xRot+=.15F;}
            case DanielEntity.BREATHE->{
                // His first breath in this body. Dragged in: bent over, the chest heaving, the jaws wide, the ears pinned. Then easier,
                // and then taken for the pleasure of it: upright, the back arched, the head up and the eyes half shut, the arms opening.
                float ease=smooth(30,50,t),hard=1-ease,heave=Mth.sin(t*(.55F-.35F*ease));
                body.xRot+=(.45F+heave*.12F)*hard-(.3F+heave*.05F)*ease;hips.y-=1.5F*hard;head.xRot+=.35F*hard-(.55F+heave*.05F)*ease;neck.xRot-=.2F*ease;
                jaw.xRot+=(.6F+Math.max(0F,heave)*.4F)*hard+(.15F+Math.max(0F,heave)*.1F)*ease;
                rightEar.xRot+=.55F*hard+.25F*ease;leftEar.xRot+=.55F*hard+.25F*ease;
                rightArm.xRot+=.35F*hard-.3F*ease;leftArm.xRot+=.35F*hard-.3F*ease;rightArm.zRot-=.55F*ease;leftArm.zRot+=.55F*ease;rightFingers.xRot+=.6F*hard-.3F*ease;leftFingers.xRot+=.6F*hard-.3F*ease;
                if(beastNeck!=null){beastNeck.xScale*=1+.05F*heave;beastNeck.zScale*=1+.05F*heave;}}
            case DanielEntity.STRENGTH->{
                // It came apart more easily than he knew it would: a start, upright and still, the hands held out and looked at, the ears
                // up, the mouth shut.
                float jolt=smooth(0,3,t),look=smooth(4,12,t);body.xRot-=.35F*jolt;hips.y+=.8F*jolt;head.xRot+=-.25F*jolt*(1-look)+.5F*look;
                rightArm.xRot=-1.1F*jolt-.3F*look;leftArm.xRot=-1F*jolt-.3F*look;rightArm.zRot-=.2F*jolt;leftArm.zRot+=.2F*jolt;rightForearm.xRot=-.4F*look;leftForearm.xRot=-.4F*look;
                rightFingers.xRot=-.35F*jolt;leftFingers.xRot=-.35F*jolt;rightEar.xRot-=.55F*jolt;leftEar.xRot-=.55F*jolt;jaw.xRot-=(.08F+breath*.04F)*jolt;
                head.yRot+=Mth.sin(t*.3F)*.15F*look;}
            case DanielEntity.REACH->{
                // Toward Ruth, slowly: the right hand coming out to her, palm down, the fingers open; the head low and to one side, the
                // ears down, the mouth closed; the left arm held back against him.
                float p=smooth(0,30,t);body.xRot+=.15F*p;head.xRot+=.2F*p;head.zRot+=.22F*p;rightArm.xRot=-1.45F*p;rightArm.yRot+=.15F*p;rightForearm.xRot=-.15F*p;
                rightFingers.xRot=.25F*p;rightClaws.xRot+=.1F*p;leftArm.xRot+=.15F*p;leftArm.zRot+=.1F*p;leftForearm.xRot-=.7F*p;
                rightEar.zRot-=.45F*p;leftEar.zRot+=.45F*p;rightEar.xRot+=.35F*p;leftEar.xRot+=.35F*p;jaw.xRot-=(.08F+breath*.04F)*p;}
            case DanielEntity.DISTRESS->{
                // She pulled away from it. He brings the hand back to his face and looks at it, the claws on it; the head down over
                // it, the ears flat, the shoulders up, a tremor in the hand, the other arm pulled in against him.
                float p=smooth(0,8,t),tremor=Mth.sin(t*1.9F)*.04F;body.xRot+=.25F*p;head.xRot+=.55F*p;head.zRot-=.15F*p;neck.xRot+=.15F*p;
                rightArm.xRot=-.85F*p+tremor;rightArm.yRot-=.35F*p;rightForearm.xRot=-2F*p;rightHand.yRot=(.8F+tremor*2)*p;rightFingers.xRot=-.2F*p+Mth.sin(t*.2F)*.15F*p;
                leftArm.xRot-=.5F*p;leftArm.zRot+=.35F*p;leftForearm.xRot-=1.1F*p;rightArm.y-=.6F*p;leftArm.y-=.6F*p;
                rightEar.zRot-=.7F*p;leftEar.zRot+=.7F*p;rightEar.xRot+=.6F*p;leftEar.xRot+=.6F*p;jaw.xRot-=(.08F+breath*.04F)*p;jaw.xRot+=Math.max(0F,Mth.sin(t*.35F))*.1F*p;}
            case DanielEntity.STAND->{jaw.xRot+=.2F;}
            case DanielEntity.LISTEN->{
                // Stopped dead: upright, the head up and still, the ears up and turned to the sound, the mouth shut, the breath held.
                float p=smooth(0,6,t);body.xRot-=.15F*p;head.xRot-=.2F*p;jaw.xRot-=(.08F+breath*.04F)*p;body.xRot-=breath*.03F*p;
                rightEar.xRot-=.45F*p;leftEar.xRot-=.45F*p;rightEar.yRot+=.25F*p;leftEar.yRot-=.25F*p;rightArm.xRot-=.15F*p;leftArm.xRot-=.15F*p;rightFingers.xRot+=.3F*p;leftFingers.xRot+=.3F*p;}
            case DanielEntity.SNIFF->{
                // Bent low over something, the head down and forward, the nose working in short pulls, the ears back.
                float p=smooth(0,8,t),pull=Mth.sin(t*1.6F)*.05F;body.xRot+=.55F*p;hips.y-=2.5F*p;rightLeg.xRot-=.5F*p;leftLeg.xRot-=.35F*p;rightShin.xRot+=.7F*p;leftShin.xRot+=.55F*p;
                head.xRot+=.35F*p+pull;neck.xRot+=.2F*p;jaw.xRot-=.05F*p;rightEar.xRot+=.35F*p;leftEar.xRot+=.35F*p;rightArm.xRot-=.35F*p;leftArm.xRot-=.2F*p;}
            case DanielEntity.UNMASK_SLING->{
                // He winds his head round to one side, then whips it back the other way, hard, and the face flies off; he shakes his
                // head after it.
                float wind=smooth(0,8,t)*(1-smooth(8,11,t)),whip=smooth(8,11,t)*(1-smooth(16,30,t)),shake=Mth.sin(t*1.3F)*.22F*smooth(11,14,t)*(1-smooth(20,36,t));
                head.yRot+=.75F*wind-.9F*whip;neck.yRot+=.3F*wind-.45F*whip;head.zRot+=.25F*wind-.4F*whip+shake;body.yRot+=.15F*wind-.3F*whip;
                head.xRot+=.15F*wind-.1F*whip;jaw.xRot+=.25F*wind+.5F*whip;rightArm.xRot-=.3F*whip;leftArm.xRot+=.2F*whip;}
            case DanielEntity.UNMASK_SWALLOW->{
                // He tips his head right back with the jaws wide, and the face goes down; they snap shut on it and his throat works.
                int at=DanielEntity.SWALLOW_AT;
                float up=smooth(0,10,t)*(1-smooth(22,36,t)),gape=smooth(2,10,t)*(1-smooth(at-2,at+1,t)),gulp=smooth(at,at+4,t)*(1-smooth(at+8,at+16,t));
                head.xRot-=1.05F*up;neck.xRot-=.35F*up;body.xRot-=.2F*up;jaw.xRot+=1.15F*gape+Mth.sin(t*.9F)*.08F*gulp;rightArm.xRot+=.15F*up;leftArm.xRot+=.15F*up;
                if(beastNeck!=null){beastNeck.xScale*=1+.2F*gulp;beastNeck.zScale*=1+.2F*gulp;}}
            default->{}
        }
        if(holdingNow){leftArm.xRot-=.6F;leftForearm.xRot-=.4F;leftFingers.xRot+=.8F;}
        // Off the floor for any other reason (a step down, a hop over something): the legs tuck under him.
        if(air>.5F&&act!=DanielEntity.POUNCE&&act!=DanielEntity.HOP){rightLeg.xRot=Math.min(rightLeg.xRot,-.9F);leftLeg.xRot=Math.min(leftLeg.xRot,-.75F);rightShin.xRot=Math.max(rightShin.xRot,1.6F);leftShin.xRot=Math.max(leftShin.xRot,1.5F);}
        ground();
        plant(rightArm,rightForearm,rightHand,rightFingers,rightClaws);plant(leftArm,leftForearm,leftHand,leftFingers,leftClaws);
    }
    /** How far the claws reach past their joint, and where the floor is, in the model's own sixteenths below its origin. */
    private static final float CLAW_TIP=6,FLOOR=24;
    /**
     * A hand that would go through the floor is set down on it instead: the elbow bends, a little at a time, until the claws' tips are at
     * the floor, the way a hand takes weight when he goes down low or runs on all fours. Worked through the joints as they are drawn.
     */
    private void plant(ModelPart arm,ModelPart forearm,ModelPart hand,ModelPart fingers,ModelPart claws){
        for(int i=0;i<10&&tipY(arm,forearm,hand,fingers,claws)>FLOOR;i++){forearm.xRot-=.14F;fingers.xRot-=.06F;}
    }
    private final org.joml.Vector3f tip=new org.joml.Vector3f();
    private float tipY(ModelPart... chain){
        var ps=new com.mojang.blaze3d.vertex.PoseStack();root.translateAndRotate(ps);hips.translateAndRotate(ps);body.translateAndRotate(ps);
        for(var part:chain)part.translateAndRotate(ps);
        ps.last().pose().transformPosition(0,CLAW_TIP/16F,0,tip);return tip.y*16;
    }
    /** The hips set where the longer leg puts its foot on the floor, and the feet flat: however his knees bend, he stands on the floor,
     *  neither in it nor over it. In the air, he is where the world has him and the legs hang from the hips. */
    private void ground(){
        float r=reach(rightLeg.xRot,rightShin.xRot),l=reach(leftLeg.xRot,leftShin.xRot);
        if(air<.5F)hips.y=BEAST[0][1]+(REST-Math.max(r,l));
        rightFoot.xRot=-(rightLeg.xRot+rightShin.xRot);leftFoot.xRot=-(leftLeg.xRot+leftShin.xRot);
    }
    private static final float THIGH=BEAST[18][1],SHIN=BEAST[19][1];
    private static float reach(float leg,float shin){return THIGH*Mth.cos(leg)+SHIN*Mth.cos(leg+shin);}
    private static final float REST=reach(BEAST[17][3],BEAST[18][3]);
    /** A small sharp turn of the head now and then, held, and back: listening. */
    private static float tick(float t){float c=t%90;return c<20?0:c<24?smooth(20,24,c)*(((int)(t/90))%2==0?1:-1):c<50?(((int)(t/90))%2==0?1:-1):c<54?(1-smooth(50,54,c))*(((int)(t/90))%2==0?1:-1):0;}
    /** In the air at someone: stretched out long, the arms flung forward with the claws spread, the jaws wide, the legs trailing; then,
     *  coming down, the legs swing under him to land. */
    private void leap(float k,float t){
        float down=Mth.clamp(-rise*5,0,1);
        body.xRot+=(.95F-.35F*down)*k;head.xRot=-1.05F+.35F*down;
        rightArm.xRot=-2.55F+.6F*down;leftArm.xRot=-2.45F+.6F*down;rightArm.zRot=-.38F;leftArm.zRot=.38F;rightForearm.xRot=-.1F;leftForearm.xRot=-.1F;
        rightFingers.xRot=-.3F;leftFingers.xRot=-.3F;rightClaws.xRot+=.7F;leftClaws.xRot+=.7F;jaw.xRot+=1.0F;
        rightLeg.xRot=.75F-1.6F*down;leftLeg.xRot=.55F-1.5F*down;rightShin.xRot=.35F+1.1F*down;leftShin.xRot=.5F+1.0F*down;
        rightEar.xRot+=.8F;leftEar.xRot+=.8F;}
    /** A hop to the side: the knees up under him, the arms out for balance, the head held level and still on whoever it is. */
    private void hopping(float t){
        body.xRot+=.4F;rightLeg.xRot=-1.15F;leftLeg.xRot=-1.0F;rightShin.xRot=1.9F;leftShin.xRot=1.8F;rightArm.xRot=-.6F;leftArm.xRot=-.6F;rightArm.zRot=-.75F;leftArm.zRot=.75F;
        rightForearm.xRot=-.6F;leftForearm.xRot=-.6F;head.xRot=-.6F;rightEar.xRot+=.4F;leftEar.xRot+=.4F;jaw.xRot+=.2F;}
    /** Where he fell: on his side, the arms out, still. */
    private void lie(){root.zRot=Mth.HALF_PI;root.y=24-6;root.x=-14;body.xRot=.2F;head.xRot=.2F;jaw.xRot=.3F;rightArm.xRot=-1.2F;leftArm.xRot=-.4F;rightLeg.xRot=-.4F;leftLeg.xRot=.2F;rightShin.xRot=.6F;leftShin.xRot=.3F;
        rightFingers.xRot=.6F;leftFingers.xRot=.6F;rightEar.zRot=-.4F;leftEar.zRot=.4F;}
}
