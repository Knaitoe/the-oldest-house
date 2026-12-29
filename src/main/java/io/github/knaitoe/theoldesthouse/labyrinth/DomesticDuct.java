package io.github.knaitoe.theoldesthouse.labyrinth;

import io.github.knaitoe.theoldesthouse.house.*;
import net.minecraft.core.*;
import net.minecraft.server.level.*;
import net.minecraft.sounds.*;
import net.minecraft.world.entity.Pose;
import net.minecraft.world.level.block.*;
import net.minecraft.world.phys.*;

/** A low hatch on the inside of two homes. Real cells through the existing solid hall wall. */
final class DomesticDuct {
    private DomesticDuct(){}
    private record Route(BlockPos inside,Direction out,int length){
        BlockPos at(int i){return inside.relative(out,i);}
    }
    private static Route route(DomesticLives.Home h){
        return switch(h.id()){
            case "family" -> new Route(new BlockPos(-7,0,-24),Direction.EAST,6);
            case "drinker" -> new Route(new BlockPos(-4,0,-24),Direction.SOUTH,4);
            default -> null;
        };
    }
    static boolean mouth(DomesticLives.Home h,BlockPos r){
        var route=route(h);return route!=null&&r.equals(route.at(-1));
    }
    private static final int FLAGS=Block.UPDATE_CLIENTS|Block.UPDATE_KNOWN_SHAPE;
    static void prepare(ServerLevel l,BlockPos b,DomesticLives.Home home){
        var route=route(home);if(route==null)return;
        var tag=LabyrinthData.get(l.getServer()).state(DomesticLives.STATE);String key=DomesticLives.key(b,home);
        if(!tag.getBoolean(key)||tag.contains(key+":join"))return;
        var hatch=b.offset(route.inside());
        if(!Chunks.column(l,hatch)||!l.getBlockState(hatch).is(DomesticRegistry.material(home.paper()))||l.getBlockEntity(hatch)!=null)return;
        if(!tag.getBoolean(key+":duct"))l.setBlock(hatch,Blocks.WAXED_CHISELED_COPPER.defaultBlockState(),FLAGS);
        else open(l,b,home,route);
    }
    private static boolean open(ServerLevel l,BlockPos b,DomesticLives.Home home,Route route){
        for(int i=-1;i<=route.length();i++){
            var at=b.offset(route.at(i));
            if(!Chunks.column(l,at)||l.getBlockEntity(at)!=null||!l.getBlockState(at.below()).isFaceSturdy(l,at.below(),Direction.UP))return false;
            var s=l.getBlockState(at);
            if(i==-1||i==route.length()){
                if(!s.getCollisionShape(l,at).isEmpty()||!l.getBlockState(at.above()).getCollisionShape(l,at.above()).isEmpty())return false;
            }else if(i==0){
                if(!s.is(Blocks.WAXED_CHISELED_COPPER)&&!s.is(DomesticRegistry.material(home.paper())))return false;
            }else if(!s.isAir()&&!s.is(Blocks.OAK_PLANKS)&&!s.is(Blocks.SPRUCE_PLANKS)&&!HallFinish.fabric(s))return false;
        }
        for(int i=0;i<route.length();i++){
            var at=b.offset(route.at(i));
            l.setBlock(at,Blocks.AIR.defaultBlockState(),FLAGS);
            if(i==0||i==route.length()-1){
                var above=l.getBlockState(at.above());
                if(l.getBlockEntity(at.above())==null&&(above.is(DomesticRegistry.material(home.paper()))||HallFinish.fabric(above)))
                    l.setBlock(at.above(),Blocks.WAXED_CUT_COPPER.defaultBlockState(),FLAGS);
            }
        }
        return true;
    }
    static boolean use(ServerPlayer p,BlockHitResult hit){
        var l=p.serverLevel();var at=hit.getBlockPos();var state=l.getBlockState(at);
        if(!state.is(Blocks.WAXED_CHISELED_COPPER)&&!state.is(Blocks.WAXED_CUT_COPPER))return false;
        var origin=HouseSavedData.get(p.server).houseOrigin();if(origin==null)return false;
        for(var home:DomesticLives.HOMES){
            var route=route(home);if(route==null)continue;
            var b=LabyrinthPlaces.base(origin,home.hall());if(b==null)continue;
            var data=LabyrinthData.get(p.server);var tag=data.state(DomesticLives.STATE);var key=DomesticLives.key(b,home);
            if(!tag.getBoolean(key)||tag.contains(key+":join"))continue;
            if(at.equals(b.offset(route.at(0)))&&hit.getDirection()==route.out().getOpposite()){
                if(!open(l,b,home,route)){PuzzleRooms.say(p,"Something's blocking the vent.");return true;}
                tag.putBoolean(key+":duct",true);data.setState(DomesticLives.STATE,tag);
                l.playSound(null,at,SoundEvents.IRON_TRAPDOOR_OPEN,SoundSource.BLOCKS,.8F,.67F);
                PuzzleRooms.say(p,"The copper lip is low. Crouch, and you could crawl through.");return true;
            }
            if(!tag.getBoolean(key+":duct"))continue;
            int end=at.equals(b.offset(route.at(0)).above())?0:at.equals(b.offset(route.at(route.length()-1)).above())?route.length()-1:-1;
            if(end<0)continue;
            if(!p.isShiftKeyDown()){PuzzleRooms.say(p,"The copper lip is low. Crouch, and you could crawl through.");return true;}
            var entry=at.below();
            if(!p.blockPosition().equals(b.offset(route.at(end==0?-1:route.length())))||p.getForcedPose()!=null||p.isPassenger()
                    ||!p.onGround()||!NavigationAids.isClear(l.getBlockState(entry))||Occupancy.anyone(l,entry))return true;
            p.setPose(Pose.SWIMMING);
            p.teleportTo(l,entry.getX()+.5,entry.getY(),entry.getZ()+.5,p.getYRot(),0);
            return true;
        }
        return false;
    }
}
