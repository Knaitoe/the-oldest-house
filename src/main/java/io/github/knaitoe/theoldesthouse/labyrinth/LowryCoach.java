package io.github.knaitoe.theoldesthouse.labyrinth;

import io.github.knaitoe.theoldesthouse.labyrinth.LowryBlock.Kind;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

/**
 * 0.4.770, Until Evening (docs/UNTIL_EVENING_0_4_770.md): one night coach. The origin is the middle of the rear wall's inside at walking
 * height. Inside, x -2..2, y 0..2, z 0..-15: an aisle down x 0, twelve rows of seat pairs facing the front from z -2 to z -13, the
 * driver's seat at the front left, the step down to the front door at the front right. The shell: walls at x -3 and x 3, the front wall
 * with the dash and windshield at z -16, the rear wall at z 1, the floor at y -1 and the roof at y 3. The front door is in the right
 * wall at z -14, two high, one step down to the ground outside. The rear door is the House's door, or drawn like it. A coach parked in
 * the bay is the same body with nothing inside it.
 */
public final class LowryCoach {
    private LowryCoach(){}
    private static final int F=Block.UPDATE_CLIENTS|Block.UPDATE_KNOWN_SHAPE;
    public enum Variant{INTERIOR,EXTERIOR}
    /** The front door's lower half, where a reader steps out onto the ground, and the rear door's lower half. */
    public static final BlockPos FRONT_DOOR=new BlockPos(3,0,-14),STEP_OUT=new BlockPos(4,-1,-14),REAR=new BlockPos(0,0,1);
    /** 0.4.777: the dashboard clock, on R's dash in front of the driver's left hand. */
    public static final BlockPos DASH_CLOCK=new BlockPos(-1,1,-15);
    /** The first and last rows of seats; the side windows run along them. */
    static final int FIRST_ROW=-2,LAST_ROW=-13;

    private static void set(ServerLevel l,BlockPos o,int x,int y,int z,BlockState s){BuildBlocks.set(l,o.offset(x,y,z),s,F);}
    private static BlockState fit(Kind k,Direction d){return LowryBlock.of(k,d,0);}

    /** 0.4.777: the dash clock on R's dash, reading as it does on the way in (LowryOut). */
    static void dashClock(ServerLevel l,BlockPos o){set(l,o,DASH_CLOCK.getX(),DASH_CLOCK.getY(),DASH_CLOCK.getZ(),fit(Kind.DASH_CLOCK,Direction.SOUTH));}
    public static void build(ServerLevel l,BlockPos o,Variant v){
        var body=Blocks.SMOOTH_SANDSTONE.defaultBlockState();var under=Blocks.BLACK_CONCRETE.defaultBlockState();
        for(int x=-3;x<=3;x++)for(int z=-16;z<=1;z++){
            set(l,o,x,-1,z,Math.abs(x)==3||z==-16||z==1?under:v==Variant.INTERIOR?Blocks.GRAY_CONCRETE.defaultBlockState():body);
            set(l,o,x,3,z,v==Variant.INTERIOR?body:fit(Kind.SHELL_ROOF,Direction.NORTH));
        }
        if(v==Variant.EXTERIOR){exterior(l,o,body);return;}
        for(int x=-2;x<=2;x++)for(int y=0;y<=2;y++)for(int z=-15;z<=0;z++)set(l,o,x,y,z,Blocks.AIR.defaultBlockState());
        for(int z=-15;z<=0;z++)for(int side:new int[]{-3,3}){
            var in=side<0?Direction.EAST:Direction.WEST;
            boolean windows=z<=FIRST_ROW&&z>=LAST_ROW;
            set(l,o,side,0,z,fit(Kind.PANEL,in));
            set(l,o,side,1,z,fit(windows?Kind.WINDOW:Kind.PANEL,in));
            set(l,o,side,2,z,fit(windows?Kind.WINDOW:Kind.PANEL,in));
        }
        for(int y=0;y<=2;y++){
            for(int side:new int[]{-3,3}){set(l,o,side,y,-16,fit(Kind.PANEL,Direction.SOUTH));set(l,o,side,y,1,fit(Kind.PANEL,Direction.NORTH));}
            for(int x=-2;x<=2;x++){
                set(l,o,x,y,-16,fit(y==0?Kind.DASH:Kind.WINDSHIELD,Direction.SOUTH));
                set(l,o,x,y,1,fit(Kind.PANEL,Direction.NORTH));
            }
        }
        for(int z=FIRST_ROW;z>=LAST_ROW;z--)for(int x:new int[]{-2,-1,1,2})set(l,o,x,0,z,fit(Kind.SEAT,Direction.NORTH));
        set(l,o,-2,0,-15,fit(Kind.SEAT_DRIVER,Direction.NORTH));
        for(int x=1;x<=2;x++)for(int z=-15;z<=-14;z++)set(l,o,x,-1,z,fit(Kind.STAIRWELL,Direction.NORTH));
        set(l,o,FRONT_DOOR.getX(),-1,FRONT_DOOR.getZ(),fit(Kind.STAIRWELL,Direction.NORTH));
        setFrontDoor(l,o,false,false);
        for(int z=0;z>=-15;z-=3)set(l,o,0,2,z,fit(Kind.ROOF_LIGHT,Direction.NORTH));
        set(l,o,REAR.getX(),0,REAR.getZ(),fit(Kind.REAR_DOOR,Direction.SOUTH));
        set(l,o,REAR.getX(),1,REAR.getZ(),fit(Kind.REAR_DOOR_TOP,Direction.SOUTH));
    }

    /** 0.4.837: the back of the coach one comes in by, behind its rear door, shut at its far end; the hall one came from is laid in it as far as it is seen (OwnEntrance). */
    static void back(ServerLevel l,BlockPos o){
        int end=OwnEntrance.DEPTH+2;
        for(int z=2;z<=end;z++)for(int x=-3;x<=3;x++){
            boolean side=Math.abs(x)==3,wall=side||z==end;
            set(l,o,x,-1,z,(wall?Blocks.BLACK_CONCRETE:Blocks.GRAY_CONCRETE).defaultBlockState());
            for(int y=0;y<=2;y++)set(l,o,x,y,z,wall?fit(Kind.PANEL,!side?Direction.NORTH:x<0?Direction.EAST:Direction.WEST):Blocks.AIR.defaultBlockState());
            set(l,o,x,3,z,Blocks.SMOOTH_SANDSTONE.defaultBlockState());
        }
    }

    /** A parked coach: the body, its windows and wheels, its front toward the terminal, and nothing inside. */
    private static void exterior(ServerLevel l,BlockPos o,BlockState body){
        for(int x=-2;x<=2;x++)for(int y=0;y<=2;y++)for(int z=-15;z<=0;z++)set(l,o,x,y,z,body);
        for(int z=-16;z<=1;z++)for(int side:new int[]{-3,3}){
            boolean windows=z<=FIRST_ROW&&z>=LAST_ROW,wheel=z==-3||z==-12;
            set(l,o,side,0,z,fit(wheel?Kind.SHELL_WHEEL:Kind.SHELL,Direction.NORTH));
            set(l,o,side,1,z,fit(windows?Kind.SHELL_WINDOW:Kind.SHELL,Direction.NORTH));
            set(l,o,side,2,z,fit(windows?Kind.SHELL_WINDOW:Kind.SHELL,Direction.NORTH));
        }
        for(int x=-2;x<=2;x++){
            set(l,o,x,0,-16,fit(Kind.SHELL_FRONT,Direction.NORTH));
            for(int y=1;y<=2;y++)set(l,o,x,y,-16,fit(Kind.SHELL_WINDOW,Direction.NORTH));
            for(int y=0;y<=2;y++)set(l,o,x,y,1,fit(Kind.SHELL,Direction.NORTH));
        }
    }

    /** Whether a point is inside a coach's interior, the step down to its front door included. */
    public static boolean aboard(BlockPos o,Vec3 pos){return new AABB(o.getX()-2,o.getY()-1,o.getZ()-15,o.getX()+3,o.getY()+3,o.getZ()+1).contains(pos);}
    /** Whether a body is clear of a coach: of its interior, its step down and its front doorway, so its door can shut without catching it. */
    public static boolean clear(BlockPos o,AABB body){return !new AABB(o.getX()-2,o.getY()-1,o.getZ()-15,o.getX()+4,o.getY()+3,o.getZ()+1).intersects(body);}

    /** Opens or shuts the front door, with its sound. */
    public static void setFrontDoor(ServerLevel l,BlockPos o,boolean open){setFrontDoor(l,o,open,true);}
    static void setFrontDoor(ServerLevel l,BlockPos o,boolean open,boolean sound){
        int stage=open?1:0;
        set(l,o,FRONT_DOOR.getX(),0,FRONT_DOOR.getZ(),LowryBlock.of(Kind.FRONT_DOOR,Direction.WEST,stage));
        set(l,o,FRONT_DOOR.getX(),1,FRONT_DOOR.getZ(),LowryBlock.of(Kind.FRONT_DOOR_TOP,Direction.WEST,stage));
        set(l,o,FRONT_DOOR.getX(),2,FRONT_DOOR.getZ(),fit(Kind.PANEL,Direction.WEST));
        if(sound)l.playSound(null,o.offset(FRONT_DOOR),LowryRegistry.COACH_DOOR.get(),SoundSource.BLOCKS,1F,1F);
    }
}
