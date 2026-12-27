package io.github.knaitoe.theoldesthouse.labyrinth;

import io.github.knaitoe.theoldesthouse.house.HouseholdFurnitureBlock;
import java.util.*;
import net.minecraft.core.*;
import net.minecraft.core.registries.Registries;
import net.minecraft.nbt.*;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.block.*;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.*;
import net.minecraft.world.phys.*;
import static io.github.knaitoe.theoldesthouse.labyrinth.HouseholdFittingBlock.Kind.*;
import static io.github.knaitoe.theoldesthouse.labyrinth.HouseholdScenery.*;
import static io.github.knaitoe.theoldesthouse.labyrinth.StaircaseLeakProps.Kind.*;

/** A compact saved palette is the room's original template, including its empty cells. */
public final class StaircaseLeakRooms {
    /**
     * The five leaks, then (0.4.214) the household's own rooms behind its doors (StaircaseHousehold). A household room keeps the
     * leak engine's pocket slot, saved template, return and restoration; it stands in the same street.
     */
    public enum Kind { KITCHEN,LAUNDRY,CAR,REPAIR,LATE_KITCHEN,DINING,BEDROOM,MENDING,DAWN,DRIVE,YARD,LAYBY,LANDING;
        public boolean household(){return ordinal()>=DINING.ordinal();}
    }
    public static final BlockPos MIN=new BlockPos(-12,-3,-20),MAX=new BlockPos(12,8,11);
    private static final int SX=25,SY=12,SZ=32;
    public static final int CELLS=SX*SY*SZ;
    private StaircaseLeakRooms(){}
    public static Kind kind(int index){return switch(index){case 0->Kind.KITCHEN;case 12->Kind.LAUNDRY;case 6->Kind.CAR;case 9->Kind.REPAIR;case 32->Kind.LATE_KITCHEN;default->null;};}
    public static BlockPos base(BlockPos origin,int slot){return new BlockPos(origin.getX()+8192+Math.floorMod(slot,64)*64,80,origin.getZ()+8192+Math.floorDiv(slot,64)*64);}
    public static AABB bounds(BlockPos base){return new AABB(Vec3.atLowerCornerOf(base.offset(MIN)),Vec3.atLowerCornerOf(base.offset(MAX).offset(1,1,1)));}
    public static Vec3 spawn(BlockPos base,Kind kind){if(kind==Kind.DRIVE)return new Vec3(base.getX()+1.5,base.getY(),base.getZ()+.5);if(kind.household())return StaircaseHouseholdRooms.spawn(base,kind);return kind==Kind.CAR?new Vec3(base.getX()+1.5,base.getY(),base.getZ()+.5):new Vec3(base.getX()+1.5,base.getY(),base.getZ()-2.5);}
    public static boolean inside(BlockPos base,Kind kind,Vec3 p){if(kind==Kind.DRIVE)return bounds(base).contains(p);if(kind.household())return StaircaseHouseholdRooms.inside(base,kind,p);int half=kind==Kind.REPAIR?4:3;return kind==Kind.CAR?bounds(base).contains(p):p.x>base.getX()-half-.7&&p.x<base.getX()+half+.7&&p.z>base.getZ()-(kind==Kind.KITCHEN||kind==Kind.LATE_KITCHEN?6:7)+.2&&p.z<base.getZ()+.5&&p.y>=base.getY()-.5&&p.y<base.getY()+4.5;}
    public static BlockPos position(BlockPos base,int i){return base.offset(MIN.getX()+i%SX,MIN.getY()+i/(SX*SZ),MIN.getZ()+i/SX%SZ);}
    private static int index(int x,int y,int z){return (y-MIN.getY())*SX*SZ+(z-MIN.getZ())*SX+x-MIN.getX();}

    public static final class Template {
        public final List<BlockState> palette;public final int[] cells;
        private Template(List<BlockState> palette,int[] cells){this.palette=palette;this.cells=cells;}
        public BlockState state(int i){return palette.get(cells[i]);}
        public CompoundTag save(){
            var t=new CompoundTag();var p=new ListTag();for(var s:palette)p.add(NbtUtils.writeBlockState(s));t.put("Palette",p);
            var runs=new ArrayList<Integer>();for(int i=0;i<cells.length;){int id=cells[i],end=i+1;while(end<cells.length&&cells[end]==id)end++;runs.add(id);runs.add(end-i);i=end;}
            t.putIntArray("Runs",runs.stream().mapToInt(Integer::intValue).toArray());return t;
        }
        public static Template load(ServerLevel l,CompoundTag t){
            var palette=new ArrayList<BlockState>();for(var n:t.getList("Palette",Tag.TAG_COMPOUND))palette.add(NbtUtils.readBlockState(l.registryAccess().lookupOrThrow(Registries.BLOCK),(CompoundTag)n));
            int[] runs=t.getIntArray("Runs"),cells=new int[CELLS];int cursor=0;
            for(int i=0;i+1<runs.length;i+=2){int end=Math.min(CELLS,cursor+runs[i+1]);Arrays.fill(cells,cursor,end,runs[i]);cursor=end;}
            if(cursor!=CELLS||palette.isEmpty())throw new IllegalArgumentException("Incomplete saved staircase room template");return new Template(palette,cells);
        }
    }
    /** What the rooms look like by now. A room a reader was given before it looked like this is laid anew before their next visit (StaircaseLeaks.allocate). */
    static final int LOOK=848;
    static final class Plan {
        final BlockState[] cells=new BlockState[CELLS];Plan(){Arrays.fill(cells,Blocks.AIR.defaultBlockState());}
        void put(int x,int y,int z,BlockState state){if(x>=MIN.getX()&&x<=MAX.getX()&&y>=MIN.getY()&&y<=MAX.getY()&&z>=MIN.getZ()&&z<=MAX.getZ())cells[index(x,y,z)]=state;}
        void box(int x0,int y0,int z0,int x1,int y1,int z1,BlockState state){for(int y=y0;y<=y1;y++)for(int z=z0;z<=z1;z++)for(int x=x0;x<=x1;x++)put(x,y,z,state);}
        void prop(int x,int y,int z,StaircaseLeakProps.Kind kind){put(x,y,z,StaircaseLeakProps.state(kind));}
        /** Only where nothing stands yet. */
        void fill(int x,int y,int z,BlockState state){if(x>=MIN.getX()&&x<=MAX.getX()&&y>=MIN.getY()&&y<=MAX.getY()&&z>=MIN.getZ()&&z<=MAX.getZ()&&cells[index(x,y,z)].isAir())cells[index(x,y,z)]=state;}
        void door(int x,int z,Block door){var s=door.defaultBlockState().setValue(DoorBlock.FACING,Direction.SOUTH);put(x,0,z,s);put(x,1,z,s.setValue(DoorBlock.HALF,DoubleBlockHalf.UPPER));}
        Template done(){var ids=new LinkedHashMap<BlockState,Integer>();int[] encoded=new int[CELLS];for(int i=0;i<CELLS;i++){var s=cells[i];encoded[i]=ids.computeIfAbsent(s,k->ids.size());}return new Template(List.copyOf(ids.keySet()),encoded);}
    }
    public static Template authored(Kind kind,int[] kitchenCups){
        var p=new Plan();
        switch(kind){
            case KITCHEN,LATE_KITCHEN->kitchen(p,kind==Kind.LATE_KITCHEN,kitchenCups);
            case LAUNDRY->laundry(p);
            case CAR->car(p);
            case REPAIR->repair(p);
            default->StaircaseHouseholdRooms.authored(kind,p);
        }
        return p.done();
    }
    // 0.4.848: the rooms themselves (docs/STAIRCASE_ROOMS_0_4_848.md); their walls, street, yard and car are HouseholdScenery's.
    /** Ruth's kitchen after supper (sheet 0), its counter two blocks deep under the window; and late the same night (sheet 32), with the cups where this reader hung them. */
    private static void kitchen(Plan p,boolean late,int[] kitchenCups){
        yard(p,-6,false,Hour.NIGHT,!late);passage(p,false);shell(p,4,-6,mat("lino"),paper(HouseholdPaperBlock.Course.FOOT));window(p,Direction.SOUTH,1,1,-6,3,HouseholdWindowBlock.Curtain.CHECK);
        p.box(-4,1,-6,0,1,-6,mat("tiles"));for(int x:new int[]{-4,4})p.box(x,1,-5,x,1,-4,mat("tiles"));
        for(int x=-3;x<=3;x++)p.put(x,0,-5,fitting(BASE_BACK,Direction.SOUTH));units(p,-3,-4,Direction.SOUTH,BASE_SINK,BASE_DOORS,BASE_DRAWERS,BASE_DOORS,BASE_DOORS,COOKER,BASE_DOORS);
        p.prop(-3,1,-4,late?SINK_EMPTY:SINK_FULL);p.prop(2,1,-4,KETTLE_COLD);p.prop(2,2,-4,SMALL_LIGHT);p.put(0,1,-5,fitting(CADDIES,Direction.SOUTH));p.put(-2,3,-5,fitting(SHELF_JARS,Direction.SOUTH));p.put(-1,3,-5,fitting(SHELF_BOOKS,Direction.SOUTH));
        for(int i=0;i<3;i++){
            if(late){int color=kitchenCups.length==3?Math.max(0,Math.min(2,kitchenCups[i])):i;p.prop(i-2,2,-5,new StaircaseLeakProps.Kind[]{CUP_HUNG_BLUE,CUP_HUNG_CREAM,CUP_HUNG_RED}[color]);}
            else{p.prop(i-2,1,-4,new StaircaseLeakProps.Kind[]{CUP_BLUE,CUP_CREAM,CUP_RED}[i]);p.prop(i-2,2,-5,HOOK);}
        }
        if(!late)p.prop(1,1,-4,PLATE);p.prop(3,1,-4,late?GERANIUM_PLATE:GERANIUM);p.put(3,1,-2,thing(TOWEL,Direction.EAST));p.prop(0,3,-3,LIGHT);
        // The larder by the west wall, a chair on either side of the door, and the little table with Ruth's apron over the chair at it.
        p.put(-3,0,-2,fitting(LARDER_LOW,Direction.EAST));p.put(-3,1,-2,fitting(LARDER_HIGH,Direction.EAST));p.put(-2,0,-1,StaircaseHouseholdRooms.chair(Direction.NORTH));p.put(-2,2,-1,fitting(SAMPLER,Direction.NORTH));
        p.put(3,0,-1,fitting(TABLE,Direction.WEST));p.put(2,0,-1,StaircaseHouseholdRooms.chair(Direction.EAST));p.prop(2,1,-1,APRON);if(!late)p.prop(3,1,-1,TEACUP_EMPTY);
    }
    /** The bedroom upstairs with Saturday's washing on the stripped bed (sheet 12), its window over the yard. */
    private static void laundry(Plan p){
        yard(p,-7,true,Hour.NIGHT,false);passage(p,true);shell(p,4,-7,mat("boards"),paper(HouseholdPaperBlock.Course.FOOT));window(p,Direction.SOUTH,0,1,-7,2,HouseholdWindowBlock.Curtain.ROSE);rug(p,WovenRugBlock.Weave.RAG,-1,-4,1,-2);
        p.prop(-2,0,-5,BED_FOOT_BARE);p.prop(-2,0,-6,BED_HEAD_BARE);p.prop(-2,1,-5,LAUNDRY);p.prop(-2,1,-6,SHIRTS);p.prop(-1,0,-6,TROUSERS);p.put(-3,0,-6,furniture(HouseholdFurnitureBlock.Kind.BEDSIDE_TABLE,Direction.SOUTH));p.prop(-3,1,-6,CANDLE);
        p.put(2,0,-6,furniture(HouseholdFurnitureBlock.Kind.CHEST_OF_DRAWERS,Direction.SOUTH));p.prop(2,1,-6,LIST_SPOT);p.put(3,0,-6,fitting(WARDROBE_LOW,Direction.SOUTH));p.put(3,1,-6,fitting(WARDROBE_HIGH,Direction.SOUTH));
        p.put(3,0,-2,fitting(LINEN_BIN,Direction.WEST));p.put(-3,0,-2,thing(CLOTHES_HORSE,Direction.EAST));p.put(-3,2,-4,fitting(FRAME_HILLS,Direction.EAST));p.prop(0,3,-3,LIGHT);
    }
    /** The passenger seat of Mara's car in the street at night (sheet 6), with the shopping in the footwell and the driver's belt fastened over nobody. */
    private static void car(Plan p){
        along(p);HouseholdScenery.car(p,0,0,Direction.NORTH);p.put(0,1,-1,thing(RADIO,Direction.SOUTH));p.prop(1,0,-1,BREAD_BAG);p.prop(-1,1,0,BELT);p.put(0,1,0,light(9));
    }
    /** The front room with the drawer that sticks (sheet 9). Its door is the house's front door, and Mara's car stands outside with the passenger door open. */
    private static void repair(Plan p){
        street(p);HouseholdScenery.car(p,4,6,Direction.WEST);doorOpen(p,4,6,Direction.WEST);shell(p,5,-7,mat("boards"),paper(HouseholdPaperBlock.Course.FOOT));window(p,Direction.NORTH,3,1,0,2,HouseholdWindowBlock.Curtain.RED);rug(p,WovenRugBlock.Weave.HEARTH,-1,-5,1,-3);
        p.prop(-2,0,-6,DRAWER);p.prop(-2,1,-6,CANDLE);p.put(-2,2,-6,fitting(FRAME_HILLS,Direction.SOUTH));p.put(0,0,-6,fitting(HEARTH_LIT,Direction.SOUTH));p.prop(0,1,-6,CLOCK);p.put(0,2,-6,fitting(FRAME_SHIP,Direction.SOUTH));p.put(1,0,-6,fitting(COAL_SCUTTLE,Direction.SOUTH));
        p.put(3,2,-6,fitting(SHELF_BOOKS,Direction.SOUTH));p.put(4,0,-6,fitting(PLANT_STAND,Direction.SOUTH));p.put(-2,0,-3,furniture(HouseholdFurnitureBlock.Kind.GREEN_ARMCHAIR,Direction.EAST));p.put(2,0,-3,furniture(HouseholdFurnitureBlock.Kind.FLORAL_ARMCHAIR,Direction.WEST));
        p.put(3,0,-3,fitting(TABLE,Direction.WEST));p.prop(3,1,-3,CUP_CREAM);p.put(-4,0,-3,furniture(HouseholdFurnitureBlock.Kind.CHEST_OF_DRAWERS,Direction.EAST));p.put(-4,1,-3,thing(VASE_FLOWERS,Direction.EAST));p.put(-4,2,-4,fitting(SAMPLER,Direction.EAST));
        p.put(-2,1,-1,fitting(COAT_PEGS,Direction.NORTH));p.prop(0,3,-3,LIGHT);corners(p,5,-7);
    }
}
