package io.github.knaitoe.theoldesthouse.labyrinth;

import io.github.knaitoe.theoldesthouse.labyrinth.FamilyHouse.Hung;
import java.util.*;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.entity.ai.village.poi.PoiTypes;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.block.*;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.DoubleBlockHalf;
import net.minecraft.world.level.levelgen.structure.BoundingBox;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.common.Tags;

/**
 * 0.4.833: how the copy of a reader's home is laid for the family that lives in it (LiteraryCopies): worked out on {@link Paper} before a
 * block of it stands, beside the server's own thread.
 *
 * <p>The home is turned so that one goes out by its front door to the south, and moved so that whoever comes out of the House's hall stands
 * about ten steps before that door. What lies behind them is left out; gray walls stand round the rest. Everybody of the family stands where
 * they can be met, by the door, in the kitchen and by the bed, and what is not in reach of somebody on their own feet gets a way to it, a
 * ladder out of it or boards over it. The photograph and the weapon hang on walls of that home, and the door nobody built goes where the
 * home loses least by the stair behind it.
 */
final class FamilyPlan {
    /** The last row of the home, the wall with the hall's mouth in it, and where whoever comes in stands. */
    static final int END=-8,WALL=-7;
    private static final BlockPos START=new BlockPos(0,0,-3);
    /** The House's own halls: their walls, floor and ceiling. */
    static final BlockState GRAY=Blocks.LIGHT_GRAY_TERRACOTTA.defaultBlockState(),FLOOR=Blocks.SMOOTH_STONE.defaultBlockState(),CEILING=Blocks.STONE.defaultBlockState();
    private static final BlockState AIR=Blocks.AIR.defaultBlockState();
    /** How many rows a passage may run on under the open sky so that the kitchen is not cut off, and how far from the bed the extra door may be. */
    private static final int ROWS=12,FAR=24;
    /** How far the stair behind that door goes, on and down; how many places are tried for it, and what is no place at all. */
    private static final int LONG=9,DEEP=7,TRIES=12,NO=5000;

    /** The home, turned; what is laid over it and round it; and what the visits need to know. */
    final RoomSnapshot home;final Paper paper;final FamilyHouse house;
    private final Set<BlockPos> rails=new LinkedHashSet<>();

    private final Set<BlockPos> kept=new HashSet<>();
    private final BoundingBox all;
    private OnFoot ways;private Set<OnFoot.Spot> back;

    /** @param hung cells of the home, from its bed, in which a frame hangs */
    FamilyPlan(RoomSnapshot taken,CompoundTag meta,Collection<BlockPos> hung){
        var zero=BlockPos.ZERO;var plain=new Paper(taken,zero,Integer.MAX_VALUE);var front=FrontDoor.of(plain,zero,meta);
        var turn=Arrays.stream(Rotation.values()).filter(r->r.rotate(front.out())==Direction.SOUTH).findFirst().orElseThrow();home=taken.turned(turn);
        var before=front.before().rotate(turn);var foot=home.stateAt(zero).getBlock() instanceof BedBlock?zero.relative(BedBlock.getConnectedDirection(home.stateAt(zero))):zero;
        // The last row lies behind whoever comes in, and at the least three rows behind the bed and the kitchen.
        int bed=Math.max(0,foot.getZ())+3;var table=kitchen(Math.max(before.getZ(),bed));int end=Math.max(before.getZ(),Math.max(bed,table==null?bed:table.getZ()+3)),rows=end-before.getZ();
        var shift=new BlockPos(-before.getX(),-before.getY(),END-end);paper=new Paper(home,shift,END);var laid=paper.box();
        var door=front.door().rotate(turn).offset(shift);
        if(!(paper.getBlockState(door).getBlock() instanceof DoorBlock)){var hang=Blocks.OAK_DOOR.defaultBlockState().setValue(DoorBlock.FACING,Direction.NORTH);paper.put(door,hang);paper.put(door.above(),hang.setValue(DoorBlock.HALF,DoubleBlockHalf.UPPER));if(!paper.getBlockState(door.below()).isFaceSturdy(paper,door.below(),Direction.UP))paper.put(door.below(),FLOOR);}
        var leaves=List.copyOf(FrontDoor.leaves(paper,door));int top=walls(laid);hall(laid,rows);
        all=new BoundingBox(Math.min(laid.minX(),-3),laid.minY()-DEEP,laid.minZ(),Math.max(laid.maxX(),3),laid.maxY()+2,0);
        kept.addAll(leaves);for(int z=0;z<=2;z++)for(int y=0;y<=1;y++)kept.add(door.relative(Direction.NORTH,z).above(y));for(var cell:hung)kept.add(cell.rotate(turn).offset(shift));
        var shut=new ArrayList<BlockPos>();
        for(var at:BlockPos.betweenClosed(laid.minX(),laid.minY(),laid.minZ(),laid.maxX(),laid.maxY(),laid.maxZ())){
            var s=paper.getBlockState(at);
            // Somebody went up and down there, and opened it with a hand: it stands open now.
            if(s.getBlock() instanceof TrapDoorBlock&&!s.getValue(TrapDoorBlock.OPEN)){var under=paper.getBlockState(at.below());if(under.getBlock() instanceof LadderBlock&&under.getValue(LadderBlock.FACING)==s.getValue(TrapDoorBlock.FACING))paper.put(at,paper.real(at).setValue(TrapDoorBlock.OPEN,true));}
        }
        for(var at:leaves){var s=paper.real(at);if(s.getBlock() instanceof DoorBlock one&&!one.type().canOpenByHand()&&!s.getValue(DoorBlock.OPEN)){shut.add(at);paper.put(at,s.setValue(DoorBlock.OPEN,true));}}

        var sleeps=zero.offset(shift);var cooks=table==null?door.north():table.offset(shift);look();
        reach(door,new HashSet<>(leaves),3.2);reach(sleeps,Set.of(sleeps,sleeps.above()),3.2);reach(cooks,Set.of(cooks,cooks.above()),3.2);
        var people=new LinkedHashMap<String,Vec3>();
        people.put(FamilyHouse.FATHER,stand(door,new HashSet<>(leaves),2.4,people,true));people.put(FamilyHouse.MOTHER,stand(cooks,Set.of(cooks,cooks.above()),1.5,people,false));people.put(FamilyHouse.YOUNGEST,stand(sleeps,Set.of(sleeps,sleeps.above()),1.5,people,false));
        for(var name:List.of(FamilyHouse.FATHER_DINNER,FamilyHouse.YOUNGEST_DINNER,FamilyHouse.NEW_CHILD))people.put(name,stand(cooks,Set.of(cooks,cooks.above()),1.5,people,false));
        for(var at:people.values()){var cell=BlockPos.containing(at.x,at.y+.49,at.z);kept.add(cell);kept.add(cell.above());}
        var photo=hang(sleeps);keep(photo);var frame=hang(cooks);keep(frame);
        for(int i=0;i<12&&Footing.round(paper,all,kept,START);i++);
        look();var extra=extra(sleeps,people.values(),List.of(photo.at(),frame.at()));
        for(var at:shut)paper.put(at,paper.real(at).setValue(DoorBlock.OPEN,false));
        house=new FamilyHouse(new BoundingBox(Math.min(laid.minX()-1,-7),Math.min(laid.minY(),extra.at().getY()-DEEP)-1,laid.minZ()-1,Math.max(laid.maxX()+1,7),Math.max(top,5),1+LabyrinthPlaces.VESTIBULE_DEPTH),turn,shift,leaves,sleeps,cooks,people,photo,frame,extra);
    }

    // ------------------------------------------------------------------ the House's own part
    /** The nearest thing to the bed at which one cooks, or else keeps what one eats, that is not cut off with what lies behind the reader; from the bed, turned. */
    private BlockPos kitchen(int end){
        List<java.util.function.Predicate<BlockState>> kinds=List.of(s->s.is(Blocks.CRAFTING_TABLE),s->s.getBlock() instanceof AbstractFurnaceBlock||s.getBlock() instanceof CampfireBlock||s.getBlock() instanceof AbstractCauldronBlock,s->s.getBlock() instanceof AbstractChestBlock||s.is(Blocks.BARREL));
        for(var kind:kinds){
            BlockPos best=null;for(var at:BlockPos.betweenClosed(home.min(),home.max()))if(at.getZ()+3<=end+ROWS&&kind.test(home.stateAt(at))&&(best==null||at.distSqr(BlockPos.ZERO)<best.distSqr(BlockPos.ZERO)))best=at.immutable();
            if(best!=null)return best;
        }
        return null;
    }
    /** Gray walls round the home on every side and a floor under it, three blocks higher than anything in it; how high they go. */
    private int walls(BoundingBox laid){
        int top=laid.minY();for(var at:BlockPos.betweenClosed(laid.minX(),laid.minY(),laid.minZ(),laid.maxX(),laid.maxY(),laid.maxZ()))if(at.getY()>top&&!paper.real(at).isAir())top=at.getY();top=Math.max(top+3,6);
        for(int x=laid.minX()-1;x<=laid.maxX()+1;x++){
            for(int y=laid.minY()-1;y<=top;y++){paper.put(new BlockPos(x,y,laid.minZ()-1),GRAY);paper.put(new BlockPos(x,y,WALL),GRAY);}
            for(int z=laid.minZ();z<=END;z++)paper.put(new BlockPos(x,laid.minY()-1,z),GRAY);
        }
        for(int z=laid.minZ();z<=END;z++)for(int y=laid.minY();y<=top;y++){paper.put(new BlockPos(laid.minX()-1,y,z),GRAY);paper.put(new BlockPos(laid.maxX()+1,y,z),GRAY);}
        return top;
    }
    /** The hall one comes in by, as the House's halls are; and where the ground before the front door does not reach to the wall, a passage on to it. */
    private void hall(BoundingBox laid,int rows){
        for(int z=WALL;z<=0;z++)for(int x=-3;x<=3;x++)for(int y=-1;y<=3;y++)if(z>WALL||Math.abs(x)<3)paper.put(new BlockPos(x,y,z),y==-1?FLOOR:y==3?z==WALL?GRAY:CEILING:Math.abs(x)==3||z==0&&(x!=0||y>1)?GRAY:AIR);
        paper.put(new BlockPos(0,2,-4),Blocks.SOUL_LANTERN.defaultBlockState().setValue(LanternBlock.HANGING,true));
        for(int z=END;z>END-rows;z--)for(int x=-2;x<=2;x++)for(int y=-1;y<=3;y++)paper.put(new BlockPos(x,y,z),y==-1?FLOOR:y==3?CEILING:Math.abs(x)==2?GRAY:AIR);
        for(int z=END-3;z>END-rows;z-=8)paper.put(new BlockPos(0,2,z),Blocks.SOUL_LANTERN.defaultBlockState().setValue(LanternBlock.HANGING,true));
        // Its mouth: not wider than what lies behind it, nor open to the sea.
        for(int x=-2;x<=2;x++)for(int y=0;y<=2;y++){var out=new BlockPos(x,y,END);if(rows>0?Math.abs(x)>1:x!=0&&(x<laid.minX()||x>laid.maxX()||!paper.getFluidState(out).isEmpty()))paper.put(out.south(),GRAY);}
        var first=new BlockPos(0,0,END-rows);
        for(int y=0;y<=1;y++){var at=first.above(y);if(!paper.getBlockState(at).getCollisionShape(paper,at).isEmpty()&&y>0||!paper.getFluidState(at).isEmpty())paper.put(at,AIR);}
        if(Double.isNaN(WayIn.ground(paper,first)))paper.put(first.below(),FLOOR);
    }

    // ------------------------------------------------------------------ where one gets to
    private void look(){ways=OnFoot.from(paper,all,START);back=ways.thereAndBack();}
    private static BlockPos cell(OnFoot.Spot spot){return BlockPos.containing(spot.x(),spot.y()+.49,spot.z());}
    /** Dry floors one gets to and comes back from, with room for somebody and the thing before their eyes, those first that are as far from it as is wanted. */
    private List<OnFoot.Spot> floors(BlockPos thing,Set<BlockPos> itself,double wanted,double far){
        var at=Vec3.atBottomCenterOf(thing);var seen=thing.getCenter().add(0,.3,0);
        return back.stream().filter(s->s.z()<=END&&s.distance(at.x,at.y,at.z)<=far&&ways.onGround(s)).filter(s->{
            var on=paper.getBlockState(BlockPos.containing(s.x(),s.y()-.1,s.z()));var in=paper.getBlockState(BlockPos.containing(s.x(),s.y()+.1,s.z()));
            return !(on.getBlock() instanceof BedBlock)&&!(in.getBlock() instanceof DoorBlock)&&!(in.getBlock() instanceof FenceGateBlock)&&FrontDoor.sees(paper,FrontDoor.eye(s),seen,itself);
        }).sorted(Comparator.comparingDouble(s->Math.abs(s.distance(at.x,at.y,at.z)-wanted))).toList();
    }
    /** Where nobody gets to a thing on their own feet, a way to a floor beside it is opened, or laid, with as little work as can be. */
    private void reach(BlockPos thing,Set<BlockPos> itself,double far){
        for(int tries=0;tries<2&&floors(thing,itself,1.5,far).isEmpty();tries++){
            var beside=new ArrayList<BlockPos>();
            for(var at:BlockPos.betweenClosed(thing.offset(-3,-2,-3),thing.offset(3,2,3)))if(at.getZ()<=END&&paper.box().isInside(at)&&WayIn.stands(paper,at)&&Vec3.atBottomCenterOf(at).distanceTo(Vec3.atBottomCenterOf(thing))<=far&&FrontDoor.sees(paper,Vec3.atBottomCenterOf(at).add(0,1.62,0),thing.getCenter().add(0,.3,0),itself))beside.add(at.immutable());
            beside.sort(Comparator.comparingDouble(at->at.distSqr(thing)));
            if(beside.isEmpty())for(var side:Direction.Plane.HORIZONTAL){var at=thing.relative(side);if(at.getZ()<=END&&paper.box().isInside(at)&&WayIn.room(paper,at)){beside.add(at);break;}}
            var starts=back.stream().filter(s->ways.onGround(s)&&s.z()<=END).sorted(Comparator.comparingDouble(s->s.distance(thing.getX()+.5,thing.getY(),thing.getZ()+.5))).limit(200).map(FamilyPlan::cell).toList();if(starts.isEmpty())starts=List.of(new BlockPos(0,0,END));
            WayIn best=null;
            for(var at:beside.subList(0,Math.min(5,beside.size()))){
                var near=BoundingBox.encapsulatingPositions(List.of(at,starts.getFirst())).orElseThrow().inflatedBy(6);var box=paper.box();
                var within=new BoundingBox(Math.max(near.minX(),box.minX()),Math.max(near.minY(),box.minY()+1),Math.max(near.minZ(),box.minZ()),Math.min(near.maxX(),box.maxX()),Math.min(near.maxY(),box.maxY()-2),Math.min(near.maxZ(),box.maxZ()));
                var way=WayIn.find(paper,within,starts,at);if(way!=null&&(best==null||way.cost()<best.cost()))best=way;
            }
            if(best==null)return;
            best.lay();kept.addAll(best.room());rails.addAll(Footing.edges(paper,best,paper.box()));for(var at:rails)paper.put(at,Blocks.STONE_BRICK_WALL.defaultBlockState());look();
        }
    }
    /**
     * A floor by a thing for one of them, on which nobody else stands: one where they are seen from wherever somebody steps up to the thing, if there is
     * one; and behind the thing for whoever answers a door. On the furniture only where there is no room beside it.
     */
    private Vec3 stand(BlockPos thing,Set<BlockPos> itself,double wanted,Map<String,Vec3> others,boolean behind){
        Vec3 best=null;double most=-1;var from=floors(thing,itself,0,8).stream().filter(s->!behind||s.z()<thing.getZ()).limit(10).map(FrontDoor::eye).toList();
        if(behind&&from.isEmpty())return stand(thing,itself,wanted,others,false);
        for(boolean any:new boolean[]{false,true}){
            for(double far:new double[]{3.6,4.8,8}){
                for(var s:floors(thing,itself,wanted,far)){
                    if(behind&&s.z()>=thing.getZ()||!any&&!plain(s))continue;var at=new Vec3(s.x()+.5,s.y(),s.z()+.5);if(others.values().stream().anyMatch(other->other.distanceToSqr(at)<.9)||thing.equals(cell(s)))continue;
                    double share=from.stream().filter(eye->FrontDoor.sees(paper,eye,FrontDoor.eye(s),itself)).count()/(double)from.size();if(share==1)return at;if(share>most){most=share;best=at;}
                }
                if(most>=.5)break;
            }
            if(best!=null)return best;
        }
        return behind?stand(thing,itself,wanted,others,false):others.isEmpty()?Vec3.atBottomCenterOf(thing.north()):others.values().iterator().next();
    }
    /** Whether that is a floor, and not the top of a furnace or of anything else that stands on one. */
    private boolean plain(OnFoot.Spot s){return !thing(s)&&ways.before(s).stream().anyMatch(one->(one.x()!=s.x()||one.z()!=s.z())&&Math.abs(one.y()-s.y())<.51&&!thing(one));}
    private boolean thing(OnFoot.Spot s){var on=BlockPos.containing(s.x(),s.y()-.1,s.z());var under=paper.getBlockState(on);return dear(on,under)||under.is(Blocks.CRAFTING_TABLE)||under.getBlock() instanceof BedBlock;}

    // ------------------------------------------------------------------ what hangs on the walls
    private void keep(Hung one){kept.add(one.at());kept.add(one.at().relative(one.facing().getOpposite()));}
    /** On a whole wall of that home, at the height of somebody's eyes, as near to a thing as can be; where there is no wall, on a post of its own. */
    private Hung hang(BlockPos thing){
        var near=back.stream().filter(s->ways.onGround(s)&&s.z()<=END&&s.distance(thing.getX()+.5,thing.getY(),thing.getZ()+.5)<11).toList();Hung best=null;double least=Double.MAX_VALUE;
        for(var at:BlockPos.betweenClosed(thing.offset(-8,-2,-8),thing.offset(8,4,8))){
            if(at.getZ()>END||kept.contains(at)||!paper.getBlockState(at).isAir()||at.distSqr(thing)>=least)continue;
            for(var facing:Direction.Plane.HORIZONTAL){
                var wall=at.relative(facing.getOpposite());var s=paper.getBlockState(wall);if(paper.own(wall)==null||paper.laid().containsKey(wall)||paper.holds(wall)||!s.isCollisionShapeFullBlock(paper,wall)||!s.canOcclude()||s.getBlock() instanceof LeavesBlock)continue;
                var here=at.immutable();var middle=here.getCenter();
                var from=near.stream().filter(spot->{double up=here.getY()-spot.y();return up>.4&&up<2.1&&spot.distance(middle.x,here.getY()-1,middle.z)<2.6&&(spot.x()-here.getX())*facing.getStepX()+(spot.z()-here.getZ())*facing.getStepZ()>=0&&FrontDoor.sees(paper,FrontDoor.eye(spot),middle,Set.of(here));}).findFirst().orElse(null);
                if(from==null)continue;double cost=at.distSqr(thing)+(here.getY()-from.y()>.8&&here.getY()-from.y()<1.2?0:6);if(cost<least){least=cost;best=new Hung(here,facing);}
            }
        }
        if(best!=null)return best;
        for(var s:floors(thing,Set.of(thing,thing.above()),3,8)){
            var foot=cell(s);if(kept.contains(foot)||foot.equals(thing))continue;
            for(var facing:Direction.Plane.HORIZONTAL){
                var at=foot.above().relative(facing);if(kept.contains(at)||!paper.getBlockState(at).isAir()||!Footing.open(paper,at.below())||!Footing.open(paper,foot.relative(facing.getOpposite()))||!Footing.open(paper,foot.relative(facing.getClockWise())))continue;
                paper.put(foot,GRAY);paper.put(foot.above(),GRAY);look();if(back.stream().anyMatch(one->one.distance(at.getX()+.5,at.getY()-1,at.getZ()+.5)<2.6))return new Hung(at,facing);
                paper.laid().remove(foot);paper.laid().remove(foot.above());look();
            }
        }
        return new Hung(thing.above(2),Direction.SOUTH);
    }

    // ------------------------------------------------------------------ the door nobody built
    /**
     * What stands round it and behind it: a wall where it stands in none, and a gray stair one block wide, five steps down between walls, and at its
     * foot a landing, a lamp and a shut door. The door itself is not in it, nor any whole block that is there and does as well as a gray one would.
     */
    static Map<BlockPos,BlockState> stair(BlockGetter ground,BlockPos door,Direction down){
        var all=new LinkedHashMap<BlockPos,BlockState>();var side=down.getClockWise();
        for(int across=-1;across<=1;across++)for(int y=-1;y<=2;y++){var at=door.relative(side,across).above(y);if((across!=0||y<0||y>1)&&!whole(ground,at))all.put(at,GRAY);}
        for(int i=1;i<=LONG;i++){
            int floor=i<=5?-i:-6,ceiling=i==1?2:i<=5?4-i:-2;
            for(int across=-1;across<=1;across++)for(int y=floor-1;y<=ceiling;y++){
                var s=GRAY;
                if(across==0&&i<LONG&&y>=floor&&y<ceiling)s=y==floor?i<=5?Blocks.STONE_BRICK_STAIRS.defaultBlockState().setValue(StairBlock.FACING,down.getOpposite()):FLOOR
                    :i==8?y==-5||y==-4?Blocks.DARK_OAK_DOOR.defaultBlockState().setValue(DoorBlock.FACING,down).setValue(DoorBlock.HALF,y==-5?DoubleBlockHalf.LOWER:DoubleBlockHalf.UPPER):GRAY
                    :i==7&&y==-3?Blocks.SOUL_LANTERN.defaultBlockState().setValue(LanternBlock.HANGING,true):AIR;
                var at=door.relative(down,i).relative(side,across).above(y);
                if((y!=ceiling&&(across==0||y!=floor-1))||!whole(ground,at))all.put(at,s);
            }
        }
        return all;
    }
    private static boolean whole(BlockGetter ground,BlockPos at){var s=ground.getBlockState(at);return s.canOcclude()&&s.isCollisionShapeFullBlock(ground,at)&&!(s.getBlock() instanceof FallingBlock);}
    /** Where the youngest waits: on the landing. */
    static BlockPos landing(Hung extra){return extra.at().relative(extra.facing(),6).below(5);}
    /** The door at the end of it, which nobody opens. */
    static BlockPos last(Hung extra){return extra.at().relative(extra.facing(),8).below(5);}
    private record Way(Hung door,double cost){}
    private Hung extra(BlockPos bed,Collection<Vec3> people,List<BlockPos> hung){
        var box=paper.box();var walked=new HashSet<BlockPos>();for(var s:back){var feet=BlockPos.containing(s.x(),s.y()+.01,s.z());walked.add(feet);walked.add(feet.above());}
        var sky=new int[box.getXSpan()][box.getZSpan()];for(int x=0;x<sky.length;x++)for(int z=0;z<sky[x].length;z++){int y=box.maxY();while(y>=box.minY()&&paper.getBlockState(new BlockPos(box.minX()+x,y,box.minZ()+z)).getCollisionShape(paper,new BlockPos(box.minX()+x,y,box.minZ()+z)).isEmpty())y--;sky[x][z]=y;}
        var home=indoors(bed,sky);var rooms=new HashSet<BlockPos>();for(var s:home){rooms.add(cell(s));rooms.add(cell(s).above());}
        var all=new ArrayList<Way>();
        for(var s:back){
            double far=s.distance(bed.getX()+.5,bed.getY(),bed.getZ()+.5);if(far>FAR||s.z()>END||!ways.onGround(s))continue;var from=cell(s);if(Math.abs(s.y()-from.getY())>.07)continue;
            // In their house, or if there is none in a cave rather than in a hole in the garden; and not toward whoever comes in.
            double where=home.contains(s)?0:under(s,sky)?1500:1800;
            for(var down:Direction.Plane.HORIZONTAL){double cost=cost(from.relative(down),down,box,walked,rooms);if(cost<NO)all.add(new Way(new Hung(from.relative(down),down),cost+far+where+(down==Direction.SOUTH?400:0)));}
        }
        all.sort(Comparator.comparingDouble(Way::cost));
        // Where it does not do in one place, it does not do a step further along the same wall either.
        var not=new ArrayList<Hung>();
        for(var way:all){
            if(not.size()>=TRIES)break;if(not.stream().anyMatch(one->one.facing()==way.door.facing()&&one.at().closerThan(way.door.at(),2.5)))continue;
            if(leaves(way.door,people,hung))return way.door;not.add(way.door);
        }
        return all.isEmpty()?new Hung(bed.above(3),Direction.NORTH):all.getFirst().door;
    }
    /**
     * Where one gets to from the bed without coming out under the sky; and if it is behind a door, only what is: not the porch. Nowhere if the bed
     * stands in the open.
     */
    private Set<OnFoot.Spot> indoors(BlockPos bed,int[][] sky){
        var out=new HashSet<OnFoot.Spot>();var next=new ArrayDeque<OnFoot.Spot>();
        for(var s:back)if(cell(s).equals(START)&&out.add(s))next.add(s);
        while(!next.isEmpty())for(var s:ways.before(next.poll()))if(back.contains(s)&&!(paper.getBlockState(cell(s)).getBlock() instanceof DoorBlock)&&out.add(s))next.add(s);
        var beside=floors(bed,Set.of(bed,bed.above()),1.5,3.2);if(beside.stream().anyMatch(out::contains))out.clear();
        var in=new HashSet<OnFoot.Spot>();for(var s:beside)if(under(s,sky)&&in.add(s))next.add(s);
        while(!next.isEmpty())for(var s:ways.before(next.poll()))if(back.contains(s)&&!out.contains(s)&&under(s,sky)&&in.add(s))next.add(s);
        return in;
    }
    /** Whether there is anything over whoever stands there. */
    private boolean under(OnFoot.Spot s,int[][] sky){var at=cell(s);var box=paper.box();return box.isInside(at)&&sky[at.getX()-box.minX()][at.getZ()-box.minZ()]>at.getY();}
    /**
     * What the home loses if the door goes there: least where two whole blocks of a wall make room for it and there is only earth behind them, more
     * where the stair stands out on the grass, and most where it takes room from another of their rooms.
     */
    private double cost(BlockPos door,Direction down,BoundingBox box,Set<BlockPos> walked,Set<BlockPos> rooms){
        double cost=0;
        for(var at:List.of(door,door.above())){
            if(!box.isInside(at)||kept.contains(at)||paper.laid().containsKey(at))return NO;var s=paper.getBlockState(at);if(paper.holds(at)||s.getBlock() instanceof BedBlock||s.getBlock() instanceof DoorBlock)return NO;
            if(dear(at,s))cost+=500;if(!s.isCollisionShapeFullBlock(paper,at)||!s.canOcclude())cost+=300;for(var side:List.of(down.getClockWise(),down.getCounterClockWise()))if(!paper.getBlockState(at.relative(side)).isCollisionShapeFullBlock(paper,at.relative(side)))cost+=10;
        }
        for(var at:stair(paper,door,down).keySet()){
            // Under the lowest row of the home there is only the gray floor.
            if(at.getY()<box.minY()&&box.isInside(at.atY(box.minY())))continue;
            if(!box.isInside(at)||kept.contains(at)||paper.laid().containsKey(at))return NO;var s=paper.getBlockState(at);
            cost+=s.getBlock() instanceof BedBlock||s.getBlock() instanceof DoorBlock||s.is(Blocks.CRAFTING_TABLE)?1500:dear(at,s)?500:s.getBlock() instanceof TransparentBlock||s.getBlock() instanceof IronBarsBlock?60:rooms.contains(at)?150:s.isAir()||!s.getFluidState().isEmpty()?walked.contains(at)?4:2:s.getCollisionShape(paper,at).isEmpty()||s.isCollisionShapeFullBlock(paper,at)?0:6;if(cost>=NO)return NO;
        }
        return cost;
    }
    /** Whether whoever lives there would miss it: nobody builds a wall of bookshelves, of what they work at or of gold. */
    private boolean dear(BlockPos at,BlockState s){return paper.holds(at)||s.is(Tags.Blocks.BOOKSHELVES)||s.is(Tags.Blocks.STORAGE_BLOCKS)||s.getBlock() instanceof AnvilBlock||PoiTypes.forState(s).isPresent();}
    /**
     * Whether one still gets to everything, and out of everything, with the door open and its stair there; and down that stair. Its walls are a step
     * up to where nobody got before: what they could fall into from there gets a ladder as well, and keeps it if the door goes there. It leans on
     * something else, for they come later.
     */
    private boolean leaves(Hung door,Collection<Vec3> people,List<BlockPos> hung){
        var before=new LinkedHashMap<>(paper.laid());var there=new LinkedHashMap<>(stair(paper,door.at(),door.facing()));
        var open=Blocks.IRON_DOOR.defaultBlockState().setValue(DoorBlock.FACING,door.facing()).setValue(DoorBlock.OPEN,true);there.put(door.at(),open);there.put(door.at().above(),open.setValue(DoorBlock.HALF,DoubleBlockHalf.UPPER));
        there.forEach(paper::put);var firm=new HashSet<>(kept);firm.addAll(there.keySet());for(int i=0;i<12&&Footing.round(paper,all,firm,START);i++);
        var now=OnFoot.from(paper,all,START);var still=now.thereAndBack();var beside=door.at().relative(door.facing().getOpposite());
        boolean does=still.size()==now.reached().size()&&people.stream().allMatch(p->near(still,p,.1))&&hung.stream().allMatch(at->near(still,Vec3.atBottomCenterOf(at.below()),2.6))
            &&near(still,Vec3.atBottomCenterOf(beside),.6)&&near(still,Vec3.atBottomCenterOf(landing(door)),.6);
        there.keySet().forEach(at->{var s=before.get(at);if(s==null)paper.laid().remove(at);else paper.put(at,s);});
        if(!does){paper.laid().clear();paper.laid().putAll(before);}return does;
    }
    private static boolean near(Set<OnFoot.Spot> spots,Vec3 at,double far){return spots.stream().anyMatch(s->s.distance(at.x,at.y,at.z)<=far);}
}
