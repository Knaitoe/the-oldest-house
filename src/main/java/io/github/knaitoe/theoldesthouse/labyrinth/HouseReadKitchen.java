package io.github.knaitoe.theoldesthouse.labyrinth;

import java.util.*;
import net.minecraft.core.*;
import net.minecraft.core.component.DataComponents;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.*;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.CustomData;
import net.minecraft.world.item.component.DyedItemColor;
import net.minecraft.world.level.block.*;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.*;
import net.minecraft.world.phys.*;
import static io.github.knaitoe.theoldesthouse.labyrinth.HouseReadPropBlock.Part.*;
import static io.github.knaitoe.theoldesthouse.labyrinth.HouseReadSites.Room.KITCHEN;

/**
 * The kitchen table (0.4.168), the first quiet room. The owner: "The skin-color selection should be the first vignette the
 * player encounters." Four o'clock, after school: a drawing of the reader with only its pencil lines, and an open tin of
 * crayons, twelve for skin in an order shuffled for each reader and eight for everything else. The crayon the reader puts on
 * the face is the House's only source for {@code TONE}, and the hair's for the hair colour of the House's body; nothing else
 * reads them, they read nothing else, and the House never names one. Putting the picture up on the fridge is what the room is
 * for, so the doors open once it is up.
 */
public final class HouseReadKitchen {
    private HouseReadKitchen(){}
    public static final BlockPos SHEET_AT=new BlockPos(0,1,-5),TIN_LEFT_AT=new BlockPos(-2,1,-5),TIN_RIGHT_AT=new BlockPos(-1,1,-5),PLATE_AT=new BlockPos(2,1,-5),
        FRIDGE_AT=new BlockPos(3,0,-11),RADIO_AT=new BlockPos(0,1,-11),SINK_AT=new BlockPos(-2,0,-11),CLOCK_AT=new BlockPos(-4,2,-11),EXIT=new BlockPos(5,0,-12),PENDANT_AT=new BlockPos(0,3,-5);
    /** 0.4.769: the rug's north-west cell, in the floor: it runs {@link HouseReadRug#WIDE} blocks east and {@link HouseReadRug#DEEP} south, centered under the table. */
    public static final BlockPos RUG_NW=new BlockPos(-4,-1,-7);
    /** The twelve skin crayons, from very light to very deep, with pink, neutral, golden and olive undertones (the design's own). */
    public static final List<String> TONES=List.of("#f4d6c6","#eecba8","#e3b68a","#d4b28c","#cc9a6e","#bf9070","#ad7a4f","#a3825e","#8a5a3a","#7b5140","#5a3726","#3e261c");
    /** The eight others, for hair, clothes and everything else: black, dark brown, light brown, yellow, orange-red, grey, blue, green. */
    public static final List<String> OTHERS=List.of("#262220","#5b3a24","#a87b4f","#e9c64a","#d4592e","#8d8a86","#3e64b0","#4c9648");
    /** A crayon's colour: 0 to 11 the skin crayons, 12 to 19 the others. */
    public static String hex(int colour){return colour<12?TONES.get(Math.floorMod(colour,12)):OTHERS.get(Math.floorMod(colour-12,8));}
    public static int rgb(int colour){return Integer.parseInt(hex(colour).substring(1),16);}
    /** A colour a face could be: any skin crayon, or either brown. A blue or green face is play. */
    public static boolean person(int colour){return colour>=0&&colour<12||colour==13||colour==14;}
    /** A colour hair could be: black, the browns, yellow, orange-red or grey. */
    public static boolean hairColour(int colour){return colour>=12&&colour<=17;}
    /** The values {@code TONE} can take: the colour of the face, as drawn. */
    public static final Set<String> SKIN=java.util.stream.IntStream.range(0,20).filter(HouseReadKitchen::person).mapToObj(HouseReadKitchen::hex).collect(java.util.stream.Collectors.toUnmodifiableSet());

    // ---- The tin: two blocks, six skin crayons along the back of each and four others along the front.
    /** The skin crayons' places along the tin, per reader: no place is a default, and none is first for everyone. */
    public static int[] order(UUID id){var tones=new ArrayList<Integer>();for(int i=0;i<12;i++)tones.add(i);Collections.shuffle(tones,new Random(id.getMostSignificantBits()^Long.rotateLeft(id.getLeastSignificantBits(),23)^168));return tones.stream().mapToInt(Integer::intValue).toArray();}
    /** The ten crayons in one half of the tin, back row then front. */
    public static int[] colours(UUID owner,boolean right){int[] order=order(owner),out=new int[10];for(int k=0;k<6;k++)out[k]=order[(right?6:0)+k];for(int k=0;k<4;k++)out[6+k]=12+(right?4:0)+k;return out;}
    /** Where each crayon lies in its half of the tin, in pixels: the back row of six, then the front row of four. */
    public static double[] slot(int slot){return slot<6?new double[]{1.6+2.2*slot,3.2+2.2*slot,4,9}:new double[]{2.4+3.2*(slot-6),4.0+3.2*(slot-6),9.6,14.6};}
    /** The crayon under a click on the tin, or -1 for the lid. */
    static int slotAt(BlockPos at,Vec3 hit){
        double x=(hit.x-at.getX())*16,y=(hit.y-at.getY())*16,z=(hit.z-at.getZ())*16;if(z<3.6&&y>1.6)return -1;
        if(z<9.3){int k=(int)Math.floor((x-1.2)/2.2);return Mth.clamp(k,0,5);}
        return 6+Mth.clamp((int)Math.floor((x-1.6)/3.2),0,3);
    }

    // ---- The drawing: four parts to colour, mapped pixel by pixel on the sheet (row 0 is the top of the page, away from the chair).
    public enum Region {FACE,HANDS,HAIR,CLOTHES}
    /**
     * The figure's parts above the waist: f the face, h the hands, r the hair, c the clothes. 0.4.196: a child's big head, and
     * nothing below the shirt and no face until the pencil draws them. The client draws the pencil lines and the crayon from this
     * same map ({@link #figure(int)}), so what is clicked and what is coloured are the same pixels.
     */
    public static final String[] TOP={
        "................",
        ".....rrrrrr.....",
        "....rrrrrrrr....",
        "....rffffffr....",
        "....ffffffff....",
        "....ffffffff....",
        "....ffffffff....",
        ".....ffffff.....",
        "....cccccccc....",
        "..cccccccccccc..",
        ".hhccccccccccchh",
        ".hh..cccccc..hh."};
    /**
     * 0.4.196 (owner: "let the player select a feminine or masculine body, and maybe what kind of face they want \u2013 happy,
     * scared, sad, etc. customization through a child's eyes"): what the pencil draws below the shirt, 1 trousers or 2 a dress
     * (0, nothing yet). A dress's legs are only lines ({@link #LEGS}).
     */
    public static final List<String> BODIES=List.of("trousers","a dress");
    private static final String[][] BOTTOMS={{},
        {".....cccccc.....",".....cc..cc.....",".....cc..cc....."},
        {"....cccccccc....","...cccccccccc...","................"}};
    /** The dress's legs, as pencil lines below its hem. */
    public static final int[][] LEGS={{6,14},{9,14},{6,15},{9,15}};
    /** The whole figure for a body: the top, then what the pencil drew below the shirt. */
    public static String[] figure(int body){
        var rows=new String[16];var bottom=BOTTOMS[Mth.clamp(body,0,BOTTOMS.length-1)];
        for(int i=0;i<16;i++)rows[i]=i<TOP.length?TOP[i]:i-TOP.length<bottom.length?bottom[i-TOP.length]:"................";
        return rows;
    }
    /** The faces the pencil draws, in the order it draws them, 1 to 5 (0, no face yet). */
    public static final List<String> FACES=List.of("smiling","sad","scared","cross","plain");
    /**
     * Each face's pencil marks on the page, as column and row, within the head. 0.4.224 (owner: "can you try adjusting eye shape
     * for faces drawn too?"): the eyes change with the face as well as the mouth: smiling and plain keep their dots, sad eyes
     * droop down and out toward the tear, scared eyes are drawn tall, and cross eyes slant down toward the nose over a flat mouth.
     */
    public static final int[][][] FACE_MARKS={
        {{6,4},{9,4},{5,5},{10,5},{6,6},{7,6},{8,6},{9,6}},
        {{6,3},{5,4},{9,3},{10,4},{7,5},{8,5},{6,6},{9,6}},
        {{6,3},{6,4},{9,3},{9,4},{7,5},{8,5},{7,6},{8,6}},
        {{5,3},{6,4},{10,3},{9,4},{6,6},{7,6},{8,6},{9,6}},
        {{6,4},{9,4},{7,6},{8,6}}};
    /** The sad face's tear, in the blue crayon's colour. */
    public static final int[] TEAR={5,5};
    /** The pencil's value among the crayons: it draws lines, not colour. */
    public static final int PENCIL=20;
    static final int PENCIL_SLOT=-2;
    /** Where the pencil lies on the sheet, in pixels: down the right margin, its point toward the chair. */
    public static final double[] PENCIL_LIES={13.5,14.6,.8,8.4};
    static boolean pencilAt(BlockPos at,Vec3 hit){double x=(hit.x-at.getX())*16,z=(hit.z-at.getZ())*16;return x>=12.5&&z<9;}
    /** The part under a click on the sheet: the nearest marked pixel within two, so a near miss still colours what it meant. */
    static Region regionAt(BlockPos at,Vec3 hit,int body){
        int col=Mth.clamp((int)((hit.x-at.getX())*16),0,15),row=Mth.clamp((int)((hit.z-at.getZ())*16),0,15);Region best=null;int bestDistance=99;var figure=figure(body);
        for(int dz=-2;dz<=2;dz++)for(int dx=-2;dx<=2;dx++){int r=row+dz,c=col+dx;if(r<0||r>15||c<0||c>15)continue;Region found=region(figure[r].charAt(c));int distance=dx*dx+dz*dz;if(found!=null&&distance<bestDistance){best=found;bestDistance=distance;}}
        return best;
    }
    public static Region region(char c){return switch(c){case 'f'->Region.FACE;case 'h'->Region.HANDS;case 'r'->Region.HAIR;case 'c'->Region.CLOTHES;default->null;};}
    static String key(Region r){return switch(r){case FACE->"Face";case HANDS->"Hands";case HAIR->"Hair";case CLOTHES->"Clothes";};}

    // ---- Building.
    private static final int F=Block.UPDATE_CLIENTS|Block.UPDATE_KNOWN_SHAPE;
    private static void box(ServerLevel l,BlockPos b,int x,int y,int z,int X,int Y,int Z,BlockState s){BuildBlocks.box(l,b.offset(x,y,z),b.offset(X,Y,Z),s,F);}
    private static void box(ServerLevel l,BlockPos b,int x,int y,int z,int X,int Y,int Z,Block s){box(l,b,x,y,z,X,Y,Z,s.defaultBlockState());}
    private static void put(ServerLevel l,BlockPos b,BlockPos at,BlockState s){BuildBlocks.set(l,b.offset(at),s,F);}
    private static void fit(ServerLevel l,BlockPos b,BlockPos at,HouseReadPropBlock.Part part,Direction facing){put(l,b,at,HouseReadRooms.part(part).setValue(HorizontalDirectionalBlock.FACING,facing));}
    private static void fit(ServerLevel l,BlockPos b,int x,int y,int z,HouseReadPropBlock.Part part,Direction facing){fit(l,b,new BlockPos(x,y,z),part,facing);}
    public static AABB bounds(BlockPos b){return new AABB(b.getX()-7,b.getY()-3,b.getZ()-17,b.getX()+9,b.getY()+7,b.getZ()+6);}
    /**
     * A family kitchen at four in the afternoon: low gold light through the window over the sink, the radio turned down, the
     * fridge humming, the clock. The table in the middle with four chairs; the drawing in front of the chair nearest the door,
     * the tin to its left and a plate to its right. The way on is the hall door past the fridge.
     */
    static void build(ServerLevel l,BlockPos b,UUID owner){
        HouseReadRemainingRooms.shell(l,b,6,-12,HouseReadRegistry.WALLPAPER.get().defaultBlockState(),HouseReadRegistry.LINOLEUM.get().defaultBlockState(),HouseReadRegistry.CEILING.get().defaultBlockState(),HouseReadRegistry.PANEL_DOOR.get());
        box(l,b,-6,0,-12,6,0,3,HouseReadRegistry.WAINSCOT.get());box(l,b,-5,0,-11,5,0,1,Blocks.AIR.defaultBlockState());box(l,b,0,0,2,0,1,3,Blocks.AIR.defaultBlockState());
        HouseReadRooms.door(l,b,HouseReadRooms.COAT_ENTRY,HouseReadRegistry.PANEL_DOOR.get(),Direction.SOUTH);
        // The counter along the back wall, tiled above, with the sink under the window and the radio beside it.
        for(int x=-5;x<=1;x++)if(x!=-2)put(l,b,new BlockPos(x,0,-11),HouseReadRegistry.COUNTER.get().defaultBlockState());
        box(l,b,-6,1,-12,2,1,-12,HouseReadRegistry.TILE.get());fit(l,b,SINK_AT,SINK,Direction.SOUTH);fit(l,b,RADIO_AT,RADIO,Direction.SOUTH);fit(l,b,CLOCK_AT,WALL_CLOCK,Direction.SOUTH);
        // 0.4.185: the clock's hands move; this one says a little after four whenever it is first seen (client ClockHands).
        BuildBlocks.after(l,()->{if(l.getBlockEntity(b.offset(CLOCK_AT)) instanceof HouseReadPropBlock.Fitting clock){var t=new CompoundTag();t.putString("Clock",CLOCK_AFTER_FOUR);clock.setRead(t);}});
        box(l,b,-3,2,-12,-1,3,-12,HouseReadRegistry.WINDOW.get());
        // Through the window: a yard in the afternoon, a fence and the sky going gold.
        box(l,b,-6,-1,-16,1,-1,-13,Blocks.GRASS_BLOCK.defaultBlockState());box(l,b,-6,-2,-16,1,-2,-13,Blocks.DIRT.defaultBlockState());
        box(l,b,-6,0,-16,1,6,-16,HouseReadRegistry.AFTERNOON.get());box(l,b,-6,0,-15,-6,6,-13,HouseReadRegistry.AFTERNOON.get());box(l,b,1,0,-15,1,6,-13,HouseReadRegistry.AFTERNOON.get());box(l,b,-6,6,-15,1,6,-13,HouseReadRegistry.AFTERNOON.get());
        // 0.4.842: and over the window wall, where the afternoon had stood open on whatever lies round the room.
        box(l,b,-6,5,-12,1,5,-12,HouseReadRegistry.AFTERNOON.get());
        box(l,b,-5,0,-15,0,0,-15,HouseReadRegistry.PICKET.get());box(l,b,-5,1,-14,0,5,-13,Blocks.AIR.defaultBlockState());
        put(l,b,new BlockPos(-3,4,-14),Blocks.LIGHT.defaultBlockState().setValue(LightBlock.LEVEL,13));put(l,b,new BlockPos(-2,2,-10),Blocks.LIGHT.defaultBlockState().setValue(LightBlock.LEVEL,9));
        // The fridge, its drawings and magnets, and the hall door past it.
        fit(l,b,FRIDGE_AT,FRIDGE,Direction.SOUTH);fit(l,b,FRIDGE_AT.above(),FRIDGE_TOP,Direction.SOUTH);
        HouseReadRooms.door(l,b,EXIT,HouseReadRegistry.PANEL_DOOR.get(),Direction.SOUTH);
        box(l,b,3,-1,-16,7,4,-13,HouseReadRegistry.WALLPAPER.get());box(l,b,4,0,-15,6,3,-13,Blocks.AIR.defaultBlockState());box(l,b,4,-1,-15,6,-1,-13,HouseReadRegistry.FLOORBOARDS.get());box(l,b,4,0,-15,6,0,-15,HouseReadRegistry.WAINSCOT.get());
        // The table and its four chairs; the drawing, the tin and the plate on it, and the light over it.
        fit(l,b,-2,0,-5,TABLE_END,Direction.EAST);for(int x=-1;x<=1;x++)fit(l,b,x,0,-5,TABLE_MID,Direction.SOUTH);fit(l,b,2,0,-5,TABLE_END,Direction.WEST);
        fit(l,b,0,0,-4,CHAIR,Direction.SOUTH);fit(l,b,0,0,-6,CHAIR,Direction.NORTH);fit(l,b,-3,0,-5,CHAIR,Direction.WEST);fit(l,b,3,0,-5,CHAIR,Direction.EAST);
        fit(l,b,SHEET_AT,SHEET,Direction.SOUTH);fit(l,b,TIN_LEFT_AT,TIN_LEFT,Direction.SOUTH);fit(l,b,TIN_RIGHT_AT,TIN_RIGHT,Direction.SOUTH);fit(l,b,PLATE_AT,PLATE,Direction.SOUTH);
        fit(l,b,PENDANT_AT,PENDANT,Direction.SOUTH);
        // 0.4.769 (the owner: "This needs to be turned into an actual rug."): one rug under the table and all four chairs, set into the
        // floor in place of the linoleum, with a block of rug to spare around the chairs. It was a runner fitting in each block around
        // the table and chairs, a block apiece, so it lay as about twenty small mats.
        for(int x=0;x<HouseReadRug.WIDE;x++)for(int z=0;z<HouseReadRug.DEEP;z++)put(l,b,RUG_NW.offset(x,0,z),HouseReadRug.cell(x,z));
        // A window onto the front walk by the door.
        box(l,b,6,1,-3,6,2,-2,HouseReadRegistry.WINDOW.get());box(l,b,7,0,-4,8,4,-1,HouseReadRegistry.AFTERNOON.get());box(l,b,7,1,-3,7,2,-2,Blocks.AIR.defaultBlockState());
        // Each half of the tin knows its crayons, which differ for every reader.
        BuildBlocks.after(l,()->{for(var half:List.of(TIN_LEFT_AT,TIN_RIGHT_AT))if(l.getBlockEntity(b.offset(half)) instanceof HouseReadPropBlock.Fitting fitting){var t=new CompoundTag();t.putIntArray("Colours",colours(owner,half.equals(TIN_RIGHT_AT)));t.putInt("Taken",-1);fitting.setRead(t);}
            if(l.getBlockEntity(b.offset(SHEET_AT)) instanceof HouseReadPropBlock.Fitting sheet)sheet.setRead(blank());});
    }
    static CompoundTag blank(){var t=new CompoundTag();for(var r:Region.values())t.putInt(key(r),-1);t.putInt("Body",0);t.putInt("Mood",0);return t;}

    // ---- Using it.
    private static CompoundTag visit(ServerPlayer p){return HouseReadSites.state(p.server,p.getUUID()).getCompound(KITCHEN.key());}
    private static void save(ServerPlayer p,CompoundTag visit){var own=HouseReadSites.state(p.server,p.getUUID());own.put(KITCHEN.key(),visit);HouseReadSites.save(p.server,p.getUUID(),own);}
    private static CompoundTag seen(ServerPlayer p){return HouseRead.seen(LabyrinthData.get(p.server),p.getUUID()).getCompound(KITCHEN.key());}
    /**
     * 0.4.202 (owner: "being met with this for at least ten minutes"): what the kitchen's doors are waiting for, said at the
     * door a reader is trying: something drawn, then the picture in hand, then the picture up on the fridge.
     */
    public static String waiting(ServerPlayer p){
        var b=HouseReadSites.base(p.server,p.getUUID(),KITCHEN);var sheet=b==null?null:fitting(p,b.offset(SHEET_AT));
        if(sheet==null||!coloured(sheet.read()))return "The door won't open. Your picture's on the table, and nothing's on it yet.";
        if(!carrying(p))return "The door won't open. Your picture's still on the table. There's room for it on the fridge door.";
        return "The door won't open. Your picture goes up on the fridge door.";
    }
    private static HouseReadPropBlock.Fitting fitting(ServerPlayer p,BlockPos at){return p.serverLevel().getBlockEntity(at) instanceof HouseReadPropBlock.Fitting f?f:null;}
    /**
     * 0.4.185 (owner: "ensure players are child height too for the crayon vignette"): at the kitchen table the reader is small
     * again, a child's height with the eyes just over the table top and the fridge door above them. Transient, so it is never
     * saved; gone the moment they leave the kitchen, log out or are no longer a living reader.
     */
    static final net.minecraft.resources.ResourceLocation SMALL=net.minecraft.resources.ResourceLocation.fromNamespaceAndPath(io.github.knaitoe.theoldesthouse.TheOldestHouse.MOD_ID,"kitchen_child_scale");
    public static final double SMALL_BY=-.3;
    static void small(ServerPlayer p,boolean on){
        var a=p.getAttribute(Attributes.SCALE);if(a==null)return;
        if(on&&!a.hasModifier(SMALL)){a.addTransientModifier(new AttributeModifier(SMALL,SMALL_BY,AttributeModifier.Operation.ADD_MULTIPLIED_TOTAL));p.refreshDimensions();}
        else if(!on&&a.hasModifier(SMALL)){a.removeModifier(SMALL);p.refreshDimensions();}
    }
    public static boolean small(ServerPlayer p){var a=p.getAttribute(Attributes.SCALE);return a!=null&&a.hasModifier(SMALL);}
    /** The kitchen clock's own time, kept on its fitting for the client: a little after four. */
    public static final String CLOCK_AFTER_FOUR="after_four";
    static boolean kitchenPart(HouseReadPropBlock.Part part){return part==TIN_LEFT||part==TIN_RIGHT||part==SHEET||part==FRIDGE||part==FRIDGE_TOP||part==RADIO;}
    /** The crayon this reader is holding ({@link #PENCIL} for the pencil), or -1. */
    public static int held(ServerPlayer p){var hand=p.getMainHandItem();if(!hand.is(HouseReadRegistry.CRAYON.get())||!HouseReadSites.loan(hand,p.getUUID()))return -1;var data=hand.get(DataComponents.CUSTOM_DATA);return data==null||!data.copyTag().contains("Crayon")?-1:data.copyTag().getInt("Crayon");}
    /** The kitchen's fittings, and its sink, plate and clock. False for anything that is not the kitchen's to answer. */
    public static boolean use(ServerPlayer p,BlockPos at,BlockState state,BlockHitResult hit){
        var part=state.getValue(HouseReadPropBlock.PART);boolean own=HouseReadSites.inside(p)==KITCHEN;
        if(!own)return kitchenPart(part);
        var b=HouseReadSites.base(p.server,p.getUUID(),KITCHEN);if(b==null||!bounds(b).contains(at.getCenter()))return kitchenPart(part);
        switch(part){
            case TIN_LEFT,TIN_RIGHT->tin(p,b,at,hit);
            case SHEET->sheet(p,b,at,hit);
            case FRIDGE,FRIDGE_TOP->fridge(p,b);
            case RADIO->{boolean off=!state.getValue(HouseReadPropBlock.TURNED);p.serverLevel().setBlock(at,state.setValue(HouseReadPropBlock.TURNED,off),Block.UPDATE_CLIENTS);HouseReadSites.sound(p,SoundEvents.LEVER_CLICK,at,.25f);HouseReadSites.act(p,KITCHEN,off?"turned the radio off":"turned the radio back on, low");}
            case SINK,TAP->{HouseReadSites.sound(p,HouseReadRegistry.TAP.get(),at,.4f);HouseReadSites.act(p,KITCHEN,"ran the cold tap at the kitchen sink");}
            case PLATE->{p.displayClientMessage(Component.literal("A sandwich cut into triangles, left out for after school."),true);HouseReadSites.act(p,KITCHEN,"looked at the plate left out for after school");}
            case WALL_CLOCK->p.displayClientMessage(Component.literal("The kitchen clock says a little after four."),true);
            default->{return false;}
        }
        return true;
    }
    private static void tin(ServerPlayer p,BlockPos b,BlockPos at,BlockHitResult hit){
        var fitting=fitting(p,at);if(fitting==null)return;int slot=slotAt(at,hit.getLocation());
        if(slot<0){if(p.serverLevel().getBlockState(b.offset(TIN_LEFT_AT)).getValue(HouseReadPropBlock.WRITING))HouseReadTexts.open(p,KITCHEN);else p.displayClientMessage(Component.literal("A sun with a face, printed inside the lid."),true);return;}
        var t=visit(p);if(t.getBoolean("Hung")){p.displayClientMessage(Component.literal("The picture's done."),true);return;}
        int colour=fitting.read().getIntArray("Colours").length>slot?fitting.read().getIntArray("Colours")[slot]:-1;if(colour<0)return;
        // What the reader holds goes back first; picking the same crayon again just puts it back.
        if(carrying(p)){lift(p,b,false);t=visit(p);}
        boolean same=t.contains("HeldAt")&&t.getLong("HeldAt")==at.asLong()&&t.getInt("HeldSlot")==slot;
        putBack(p,b);if(same){HouseReadSites.act(p,KITCHEN,"put the crayon back in the tin");return;}
        var crayon=new ItemStack(HouseReadRegistry.CRAYON.get());crayon.set(DataComponents.DYED_COLOR,new DyedItemColor(rgb(colour),false));CustomData.update(DataComponents.CUSTOM_DATA,crayon,c->c.putInt("Crayon",colour));
        HouseReadMoments.borrow(p,KITCHEN,crayon,false);
        t=visit(p);t.putLong("HeldAt",at.asLong());t.putInt("HeldSlot",slot);save(p,t);
        var read=fitting.read();read.putInt("Taken",slot);fitting.setRead(read);HouseReadSites.sound(p,SoundEvents.ITEM_PICKUP,at,.25f);
        if(!seen(p).contains("FirstCrayon"))HouseRead.see(p,KITCHEN,s->{s.putInt("FirstCrayon",colour);s.putInt("FirstSlot",slot+(at.equals(b.offset(TIN_RIGHT_AT))?10:0));});
        HouseReadSites.act(p,KITCHEN,"took a crayon from the tin");
    }
    /** 0.4.201: the finished picture in the reader's hand, carried from the table to the fridge. */
    public static boolean carrying(ServerPlayer p){for(int i=0;i<p.getInventory().getContainerSize();i++)if(isPicture(p,p.getInventory().getItem(i)))return true;return isPicture(p,p.containerMenu.getCarried());}
    private static boolean isPicture(ServerPlayer p,ItemStack s){if(!s.is(HouseReadRegistry.CRAYON.get())||!HouseReadSites.loan(s,p.getUUID()))return false;var data=s.get(DataComponents.CUSTOM_DATA);return data!=null&&data.copyTag().getBoolean("Picture");}
    /**
     * 0.4.769 (the owner: "Try to copy the user's actual picture onto the held item?"): the picture lent to the hand carries the
     * drawing as it is on the sheet, under {@link #DRAWING}, and the client draws it in the hand with the same code that draws it on
     * the table and the fridge door. The sheet keeps its own copy and the fridge takes the drawing from the sheet, so a picture put
     * back down and picked up again carries it again; {@code Picture} still says what the stack is.
     */
    private static ItemStack picture(CompoundTag sheet){
        var stack=new ItemStack(HouseReadRegistry.CRAYON.get());stack.set(DataComponents.CUSTOM_NAME,Component.literal("Your picture").withStyle(s->s.withItalic(false)));
        stack.set(DataComponents.CUSTOM_MODEL_DATA,new net.minecraft.world.item.component.CustomModelData(2));CustomData.update(DataComponents.CUSTOM_DATA,stack,c->{c.putBoolean("Picture",true);c.put(DRAWING,drawing(sheet));});return stack;
    }
    /** 0.4.769: where a lent picture keeps its drawing. */
    public static final String DRAWING="Drawing";
    /** The drawing itself out of a sheet's read: each part's crayon (or -1), the body and the face the pencil drew. */
    public static CompoundTag drawing(CompoundTag sheet){var t=new CompoundTag();for(var r:Region.values())t.putInt(key(r),sheet.contains(key(r))?sheet.getInt(key(r)):-1);t.putInt("Body",sheet.getInt("Body"));t.putInt("Mood",sheet.getInt("Mood"));return t;}
    /** The drawing a lent picture carries, or null for a stack that is not one or carries none (drawn as the plain picture). */
    public static @org.jetbrains.annotations.Nullable CompoundTag drawing(ItemStack stack){
        var data=stack.get(DataComponents.CUSTOM_DATA);if(data==null)return null;var t=data.copyTag();
        return t.getBoolean("Picture")&&t.contains(DRAWING,net.minecraft.nbt.Tag.TAG_COMPOUND)?t.getCompound(DRAWING):null;
    }
    /** The sheet taken up off the table, or laid back down on it. */
    private static void lift(ServerPlayer p,BlockPos b,boolean up){
        var at=b.offset(SHEET_AT);var state=p.serverLevel().getBlockState(at);
        if(state.is(HouseReadRegistry.FITTING.get()))p.serverLevel().setBlock(at,state.setValue(HouseReadPropBlock.TURNED,up),Block.UPDATE_CLIENTS);
        var t=visit(p);if(up){var sheet=fitting(p,at);t.putBoolean("Carrying",true);save(p,t);HouseReadMoments.borrow(p,KITCHEN,picture(sheet==null?blank():sheet.read()),false);}
        else{t.remove("Carrying");save(p,t);HouseReadMoments.giveBack(p,KITCHEN,false);}
        HouseReadSites.sound(p,up?SoundEvents.ITEM_PICKUP:SoundEvents.BOOK_PUT,at,.3f);
    }
    /** The crayon in hand back into its place in the tin. */
    static void putBack(ServerPlayer p,BlockPos b){
        var t=visit(p);if(!t.contains("HeldAt"))return;var at=BlockPos.of(t.getLong("HeldAt"));
        if(bounds(b).contains(at.getCenter())){var fitting=fitting(p,at);if(fitting!=null){var read=fitting.read();if(t.getInt("HeldSlot")==PENCIL_SLOT)read.putBoolean("PencilTaken",false);else read.putInt("Taken",-1);fitting.setRead(read);}}
        t.remove("HeldAt");t.remove("HeldSlot");save(p,t);HouseReadMoments.giveBack(p,KITCHEN,false);
    }
    private static void sheet(ServerPlayer p,BlockPos b,BlockPos at,BlockHitResult hit){
        var state=p.serverLevel().getBlockState(at);
        if(state.getValue(HouseReadPropBlock.TURNED)){if(carrying(p)&&!visit(p).getBoolean("Hung")){lift(p,b,false);p.displayClientMessage(Component.literal("You put your picture back down."),true);HouseReadSites.act(p,KITCHEN,"put the picture back down on the table");}return;}
        var fitting=fitting(p,at);if(fitting==null)return;
        int colour=held(p);var read=fitting.read();
        // 0.4.196: the pencil down the margin. Taking it puts back what is in hand; the pencil again puts it back.
        if(pencilAt(at,hit.getLocation())&&(colour==PENCIL||!read.getBoolean("PencilTaken"))){
            var t=visit(p);putBack(p,b);if(colour==PENCIL){HouseReadSites.act(p,KITCHEN,"put the pencil back");return;}
            var pencil=new ItemStack(HouseReadRegistry.CRAYON.get());pencil.set(DataComponents.CUSTOM_NAME,Component.literal("Pencil").withStyle(s->s.withItalic(false)));pencil.set(DataComponents.CUSTOM_MODEL_DATA,new net.minecraft.world.item.component.CustomModelData(1));
            CustomData.update(DataComponents.CUSTOM_DATA,pencil,c->c.putInt("Crayon",PENCIL));HouseReadMoments.borrow(p,KITCHEN,pencil,false);
            t=visit(p);t.putLong("HeldAt",at.asLong());t.putInt("HeldSlot",PENCIL_SLOT);save(p,t);read=fitting.read();read.putBoolean("PencilTaken",true);fitting.setRead(read);
            HouseReadSites.sound(p,SoundEvents.ITEM_PICKUP,at,.25f);HouseReadSites.act(p,KITCHEN,"took the pencil");return;
        }
        // 0.4.201: an empty hand on a finished picture picks it up, to be carried to the fridge.
        if(colour<0&&coloured(read)){lift(p,b,true);p.displayClientMessage(Component.literal("You pick up your picture."),true);HouseReadSites.act(p,KITCHEN,"picked up the picture");return;}
        if(colour<0){p.displayClientMessage(Component.literal(read.getInt("Mood")<=0?"A drawing of you, in pencil. It doesn't have a face yet.":"A drawing of you, in pencil, waiting to be colored in."),true);HouseReadSites.act(p,KITCHEN,"looked at the drawing");return;}
        int body=read.getInt("Body");var region=regionAt(at,hit.getLocation(),body);
        if(colour==PENCIL){pencil(p,at,hit,fitting,region);return;}
        if(region==null){p.displayClientMessage(Component.literal("You draw a line in the margin."),true);return;}
        int before=read.getInt(key(region));read.putInt(key(region),colour);fitting.setRead(read);
        HouseReadSites.sound(p,SoundEvents.UI_CARTOGRAPHY_TABLE_TAKE_RESULT,at,.45f);
        var t=visit(p);t.putBoolean("NoteArmed",true);if(!t.contains("ColouredAt"))t.putInt("ColouredAt",t.getInt("Age"));save(p,t);
        HouseReadSites.act(p,KITCHEN,switch(region){case FACE->"colored the face";case HANDS->"colored the hands";case HAIR->"colored the hair";case CLOTHES->"colored the clothes";});
        signal(p,region,colour,before,read);
    }
    /**
     * 0.4.196: the pencil draws, a child's way. On the face it draws a face, and each time again rubs it out and draws the next:
     * smiling, sad, scared, cross, plain. On the body or below the shirt it draws trousers, or rubs them out for a dress. What is
     * drawn is the reader's own choice and the House keeps it as drawn ({@link #form}, {@link #mood}).
     */
    private static void pencil(ServerPlayer p,BlockPos at,BlockHitResult hit,HouseReadPropBlock.Fitting fitting,@org.jetbrains.annotations.Nullable Region region){
        var read=fitting.read();int row=Mth.clamp((int)((hit.getLocation().z-at.getZ())*16),0,15),col=Mth.clamp((int)((hit.getLocation().x-at.getX())*16),0,15);
        boolean below=row>=12&&col>=2&&col<=13;
        if(region==Region.FACE){
            int mood=read.getInt("Mood")%FACES.size()+1;boolean again=read.getInt("Mood")>0;read.putInt("Mood",mood);fitting.setRead(read);
            HouseRead.see(p,KITCHEN,s->{s.putInt("Mood",mood);if(!s.contains("FirstMood"))s.putInt("FirstMood",mood);});
            p.displayClientMessage(Component.literal((again?"You rub it out and draw yourself ":"You draw yourself ")+faceDrawn(mood)+"."),true);
            HouseReadSites.act(p,KITCHEN,(again?"rubbed out the face and drew it ":"drew the face ")+FACES.get(mood-1));
        }else if(region==Region.CLOTHES||below){
            int body=read.getInt("Body")%BODIES.size()+1;boolean again=read.getInt("Body")>0;read.putInt("Body",body);fitting.setRead(read);
            HouseRead.see(p,KITCHEN,s->{s.putInt("Body",body);if(!s.contains("FirstBody"))s.putInt("FirstBody",body);});
            p.displayClientMessage(Component.literal((again?"You rub it out and draw yourself in ":"You draw yourself in ")+BODIES.get(body-1)+"."),true);
            HouseReadSites.act(p,KITCHEN,(again?"rubbed out the legs and drew ":"drew ")+BODIES.get(body-1));
        }else if(region!=null){p.displayClientMessage(Component.literal("You go over the lines again."),true);return;}
        else{p.displayClientMessage(Component.literal("You draw a line in the margin."),true);return;}
        HouseReadSites.sound(p,SoundEvents.BOOK_PAGE_TURN,at,.35f);
        var t=visit(p);t.putBoolean("NoteArmed",true);save(p,t);
    }
    /** How a face reads in the room's words. */
    /** The face as the House writes it down (its account, the staircase leaves): short, so a leaf keeps to its page. */
    public static String face(int mood){return switch(mood){case 1->"smiling";case 2->"sad, with a tear";case 3->"scared";case 4->"cross";case 5->"with a straight mouth";default->"";};}
    /** The face as it is drawn, said at the table (0.4.224): the eyes too. */
    public static String faceDrawn(int mood){return switch(mood){case 3->"scared, with wide eyes";case 4->"cross, with narrowed eyes";default->face(mood);};}
    /**
     * The read. The first face in a colour a person could be sets {@code TONE} tentatively; hands in the same crayon settle it;
     * a face coloured again in another tone, or hands in another, disagree, and the next decides. A face in blue or green is
     * play and reads nothing. The hair's last colour, if it is a hair colour, is kept for the House's body.
     */
    static void signal(ServerPlayer p,Region region,int colour,int before,CompoundTag sheet){
        var seen=seen(p);if(colour==before)return;
        switch(region){
            case FACE->{
                HouseRead.see(p,KITCHEN,s->{s.putInt("Face",colour);if(!s.contains("FirstFace"))s.putInt("FirstFace",colour);});
                if(!person(colour)){HouseRead.flag(p,KITCHEN,"Play");return;}
                if(!seen.contains("Tone")){HouseRead.first(p,KITCHEN,"Tone",hex(colour));HouseRead.signal(p,HouseRead.Trait.TONE,hex(colour),false);}
                else HouseRead.signal(p,HouseRead.Trait.TONE,hex(colour),true);
            }
            case HANDS->{
                HouseRead.see(p,KITCHEN,s->s.putInt("Hands",colour));
                if(person(colour)&&seen.contains("Tone"))HouseRead.signal(p,HouseRead.Trait.TONE,hex(colour),true);
            }
            case HAIR->HouseRead.see(p,KITCHEN,s->s.putInt("Hair",colour));
            case CLOTHES->HouseRead.see(p,KITCHEN,s->s.putInt("Clothes",colour));
        }
    }
    static boolean coloured(CompoundTag sheet){for(var r:Region.values())if(sheet.contains(key(r))&&sheet.getInt(key(r))>=0)return true;return false;}
    private static void fridge(ServerPlayer p,BlockPos b){
        var t=visit(p);if(t.getBoolean("Hung")){p.displayClientMessage(Component.literal("Your picture, under a magnet."),true);return;}
        var sheetAt=b.offset(SHEET_AT);var sheet=fitting(p,sheetAt);var read=sheet==null?new CompoundTag():sheet.read();
        if(!coloured(read)){p.displayClientMessage(Component.literal(t.getBoolean("FridgeSeen")?"There's room on the door for one more.":"Magnets, and old drawings: a house, a dog, a sun with a face, a rainbow."),true);t.putBoolean("FridgeSeen",true);save(p,t);HouseReadSites.act(p,KITCHEN,"looked at the drawings on the fridge");return;}
        if(!carrying(p)){p.displayClientMessage(Component.literal("There's room on the door for one more. Your picture's still on the table."),true);HouseReadSites.act(p,KITCHEN,"looked at the room on the fridge door");return;}
        var carried=visit(p);carried.remove("Carrying");save(p,carried);HouseReadMoments.giveBack(p,KITCHEN,false);
        var top=b.offset(FRIDGE_AT.above());var door=fitting(p,top);if(door!=null)door.setRead(read);var topState=p.serverLevel().getBlockState(top);if(topState.is(HouseReadRegistry.FITTING.get()))p.serverLevel().setBlock(top,topState.setValue(HouseReadPropBlock.TURNED,true),Block.UPDATE_CLIENTS);
        var sheetState=p.serverLevel().getBlockState(sheetAt);if(sheetState.is(HouseReadRegistry.FITTING.get()))p.serverLevel().setBlock(sheetAt,sheetState.setValue(HouseReadPropBlock.TURNED,true),Block.UPDATE_CLIENTS);
        t=visit(p);t.putBoolean("Hung",true);t.putInt("HungAt",t.getInt("Age"));t.putBoolean("NoteArmed",true);save(p,t);
        boolean alike=read.getInt("Face")>=0&&read.getInt("Face")==read.getInt("Hands");
        HouseRead.see(p,KITCHEN,s->{s.putBoolean("Hung",true);if(alike)s.putBoolean("Alike",true);for(var r:Region.values())if(read.getInt(key(r))>=0)s.putBoolean("Drew"+key(r),true);
            // 0.4.196: the body and the face as they went up on the fridge.
            if(read.getInt("Body")>0)s.putInt("Body",read.getInt("Body"));if(read.getInt("Mood")>0)s.putInt("Mood",read.getInt("Mood"));
            if(read.contains("Hair"))s.putInt("Hair",read.getInt("Hair"));else s.remove("Hair");});
        HouseBodies.sync(p.server);
        HouseReadSites.sound(p,SoundEvents.ITEM_FRAME_ADD_ITEM,top,.5f);HouseReadSites.act(p,KITCHEN,"put the picture up on the fridge");
        unlock(p,b);
    }
    private static void unlock(ServerPlayer p,BlockPos b){for(var at:List.of(b.offset(EXIT),b.offset(EXIT).above())){var s=p.serverLevel().getBlockState(at);if(s.getBlock() instanceof DoorBlock)p.serverLevel().setBlock(at,s.setValue(DoorBlock.OPEN,true),Block.UPDATE_CLIENTS);}HouseReadSites.sound(p,SoundEvents.WOODEN_DOOR_OPEN,b.offset(EXIT),.4f);}
    private static void voice(ServerPlayer p,String words){p.displayClientMessage(Component.literal("“"+words+"”").withStyle(net.minecraft.ChatFormatting.GRAY,net.minecraft.ChatFormatting.ITALIC),false);}
    /** The room's clock: its sounds, the voice from the next room for a reader who has not drawn or not put it up, and the way on. */
    static void tick(ServerPlayer p,BlockPos b,CompoundTag t,int age){
        if(t.getBoolean("Carrying")&&!t.getBoolean("Hung")&&!carrying(p)){var at=b.offset(SHEET_AT);var s=p.serverLevel().getBlockState(at);if(s.is(HouseReadRegistry.FITTING.get()))p.serverLevel().setBlock(at,s.setValue(HouseReadPropBlock.TURNED,false),Block.UPDATE_CLIENTS);t.remove("Carrying");}
        if(age%160==1)HouseReadSites.sound(p,HouseReadRegistry.RADIATOR.get(),b.offset(FRIDGE_AT),.22f);
        if(age%20==1)HouseReadSites.sound(p,HouseReadRegistry.CLOCK.get(),b.offset(CLOCK_AT),.18f);
        var radio=p.serverLevel().getBlockState(b.offset(RADIO_AT));if(age%240==40&&radio.is(HouseReadRegistry.FITTING.get())&&!radio.getValue(HouseReadPropBlock.TURNED))HouseReadSites.sound(p,HouseReadRegistry.NEWS.get(),b.offset(RADIO_AT),.25f);
        if(age>=200)t.putBoolean("NoteArmed",true);
        boolean hung=t.getBoolean("Hung");
        if(!hung&&!t.contains("ColouredAt")&&age==600)voice(p,"Go on, finish your picture. You can put it up on the fridge when you're done.");
        if(!hung&&t.contains("ColouredAt")&&age==Math.max(600,t.getInt("ColouredAt")+600))voice(p,"Put it up on the fridge when you're done, so everybody can see.");
        // 0.4.196: a picture coloured in with no face drawn yet.
        if(!hung&&t.contains("ColouredAt")&&age==Math.max(300,t.getInt("ColouredAt")+300)&&p.serverLevel().getBlockEntity(b.offset(SHEET_AT)) instanceof HouseReadPropBlock.Fitting sheet&&sheet.read().getInt("Mood")<=0)voice(p,"Don't forget to give yourself a face. The pencil's right there.");
        if(hung&&p.getZ()<b.getZ()-12.4&&p.getX()>b.getX()+4&&p.getX()<b.getX()+6)HouseReadSites.leave(p,true);
    }
    /** Leaving: the crayon in hand goes back into the tin. */
    static void left(ServerPlayer p,CompoundTag t){
        var b=HouseReadSites.stood(p.server,p.getUUID(),KITCHEN);var level=p.server.getLevel(KITCHEN.dimension());
        if(b!=null&&level!=null&&t.contains("HeldAt")){var at=BlockPos.of(t.getLong("HeldAt"));if(bounds(b).contains(at.getCenter())&&level.getBlockEntity(at) instanceof HouseReadPropBlock.Fitting f){var read=f.read();if(t.getInt("HeldSlot")==PENCIL_SLOT)read.putBoolean("PencilTaken",false);else read.putInt("Taken",-1);f.setRead(read);}}
        t.remove("HeldAt");t.remove("HeldSlot");
    }
    // ---- What it gives the House's body.
    /** The tone the House's body wears: the face's colour, as read, or -1 for the account's default skin's. */
    public static int tone(LabyrinthData d,UUID reader){String hex=HouseRead.value(d,reader,HouseRead.Trait.TONE,false);return hex.length()==7?Integer.parseInt(hex.substring(1),16):-1;}
    /** 0.4.196: the body the reader drew, 1 trousers or 2 a dress, or 0 for none drawn. */
    public static int form(LabyrinthData d,UUID reader){if(!HouseRead.enabled(HouseRead.Trait.TONE))return 0;return Mth.clamp(HouseRead.seen(d,reader).getCompound(KITCHEN.key()).getInt("Body"),0,BODIES.size());}
    /** 0.4.196: the face the reader drew, 1 to 5 in {@link #FACES}, or 0 for none drawn. */
    public static int mood(LabyrinthData d,UUID reader){if(!HouseRead.enabled(HouseRead.Trait.TONE))return 0;return Mth.clamp(HouseRead.seen(d,reader).getCompound(KITCHEN.key()).getInt("Mood"),0,FACES.size());}
    /**
     * The hair colour the House's body wears: the drawing's hair, in whatever crayon it was coloured, or -1. 0.4.396, the owner:
     * "coloring the hair in hair vignette should color the player's hair, too". The reader's own hair takes the colour as it is
     * coloured in, as the drawn body and face already do, and a blue or green crayon dyes it blue or green.
     */
    public static int hair(LabyrinthData d,UUID reader){if(!HouseRead.enabled(HouseRead.Trait.TONE))return -1;var s=HouseRead.seen(d,reader).getCompound(KITCHEN.key());return s.contains("Hair")&&s.getInt("Hair")>=0?rgb(s.getInt("Hair")):-1;}
}
