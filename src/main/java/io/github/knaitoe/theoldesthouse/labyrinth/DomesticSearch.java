package io.github.knaitoe.theoldesthouse.labyrinth;

import io.github.knaitoe.theoldesthouse.house.*;
import io.github.knaitoe.theoldesthouse.network.FurnitureSlidePayload;
import java.util.List;
import net.minecraft.core.*;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.*;
import net.minecraft.sounds.*;
import net.minecraft.world.item.*;
import net.minecraft.world.level.block.*;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;

public final class DomesticSearch {
    private DomesticSearch(){}
    private static final BlockPos CASE=new BlockPos(19,0,-14);
    private static final BlockPos GAP=CASE.south();
    private static final List<BlockPos> PANEL=List.of(GAP,GAP.above(),GAP.west(),GAP.west().above());
    static boolean reserved(DomesticLives.Home home,BlockPos r){
        return home.id().equals("students")&&(PANEL.contains(r)||r.equals(CASE)||r.equals(CASE.north())
            ||r.equals(CASE.west())||r.equals(GAP.west().south()));
    }
    static BlockState restored(BlockPos r,BlockState normal){
        if(r.equals(CASE)||PANEL.contains(r))return Blocks.AIR.defaultBlockState();
        if(r.equals(CASE.north()))return UncannyFurnitureBlock.of(UncannyFurnitureBlock.Kind.BOOKCASE,Direction.NORTH);
        return normal;
    }

    private record Drawer(String text,String keepsake){
        Drawer(String text){this(text,null);}
    }
    private static Drawer contents(BlockPos r,boolean upper){
        return switch(r.getX()){
            case -19 -> upper ? new Drawer("A school envelope marked BEN. Something rattles in it.","first_tooth")
                : new Drawer("Leah drew everybody on the inside of the drawer. You have to pull it all the way out to see Dad.");
            case -16 -> upper ? new Drawer("Two sets of shoelaces. The ends have been stiffened with nail polish.")
                : new Drawer("A pair of new shoes, split at both heels with a kitchen knife.");
            case 15 -> r.getZ()==-14
                ? (upper ? new Drawer("A scrap in the runner reads, “Eli, shove the bookcase up against the red bed. I’ve locked myself out again. — M”")
                    : new Drawer("Four little brass wheels. One still has a twist of red carpet wound around it."))
                : (upper ? new Drawer("A record shop punch card. One more stamp for a free single.","punch_card")
                    : new Drawer("Someone’s tried to cut a key out of a library card. The end snapped off."));
            case -7 -> upper ? new Drawer("A brass clapper from a bicycle bell.","bell_clapper")
                : new Drawer("A roll of photographs. In every one Martin’s running alongside the bike.");
            case -5 -> upper ? new Drawer("A bus timetable folded down to the last run on Sunday.")
                : new Drawer("A little pair of gloves. Black grease across both palms.");
            case -17 -> upper ? new Drawer("A paper twist of blue thread.","blue_thread")
                : new Drawer("A tin of spare buttons. Each is sewn to a scrap of the coat it came from.");
            case -15 -> upper ? new Drawer("An old hearing aid. The battery’s in a saucer beside it.")
                : new Drawer("Ada kept the worn cuffs. There’s enough good cloth on the inside to turn them.");
            default -> null;
        };
    }
    public static boolean handle(ServerPlayer p,BlockHitResult hit){
        var l=p.serverLevel();var at=hit.getBlockPos();var state=l.getBlockState(at);
        if(!(state.getBlock() instanceof UncannyFurnitureBlock)||p.isSpectator()||p.isPassenger()||!p.isAlive()
                ||l.dimension()!=HouseDimensions.INTERIOR||p.distanceToSqr(at.getCenter())>16||!p.getMainHandItem().isEmpty())return false;
        var kind=state.getValue(UncannyFurnitureBlock.KIND);
        boolean high=kind==UncannyFurnitureBlock.Kind.WARDROBE&&hit.getLocation().y-at.getY()>=1.35;
        if(!high&&kind!=UncannyFurnitureBlock.Kind.BOOKCASE&&kind!=UncannyFurnitureBlock.Kind.BEDSIDE&&kind!=UncannyFurnitureBlock.Kind.DESK)return false;
        var origin=HouseSavedData.get(p.server).houseOrigin();if(origin==null)return false;
        for(var home:DomesticLives.HOMES){
            var b=LabyrinthPlaces.base(origin,home.hall());if(b==null)continue;
            var r=at.subtract(b);if(r.getY()!=0||!home.local().isInside(r))continue;
            var data=LabyrinthData.get(p.server);var tag=data.state(DomesticLives.STATE);var key=DomesticLives.key(b,home);
            if(!tag.getBoolean(key)||tag.contains(key+":join"))return false;
            if(kind==UncannyFurnitureBlock.Kind.BOOKCASE){
                if(!home.id().equals("students")||!r.equals(CASE)||tag.getBoolean(key+":passage"))return false;
                if(!open(l,b,home,state)){PuzzleRooms.say(p,"The bookcase catches on something.");return true;}
                HouseCarry.scrape(p,at,true);
                tag.putBoolean(key+":passage",true);data.setState(DomesticLives.STATE,tag);return true;
            }
            if(DomesticLives.plan(home).stream().noneMatch(e->e.at().equals(r)&&e.next().is(state.getBlock())
                    &&e.next().getValue(UncannyFurnitureBlock.KIND)==kind))return false;
            boolean upper=hit.getLocation().y-at.getY()>=.5;
            if(high&&(!p.onGround()||p.getY()-at.getY()<.42)){
                PuzzleRooms.say(p,"Your fingers brush the paper on top. You need something to stand on.");return true;
            }
            Drawer drawer=high?switch(home.id()){
                case "drinker" -> new Drawer("A photograph of Kit with both hands off the handlebars.","kit_photograph");
                case "family" -> r.getX()==-18?new Drawer("A birthday card, addressed in pencil and never signed.","birthday_card")
                    :new Drawer("A school portrait with the proofs still attached.","school_portrait");
                default -> new Drawer("A brown paper pattern for a child's winter coat.","coat_pattern");
            }:contents(r,upper);if(drawer==null)return false;
            // 0.4.824: a keepsake is taken by one reader, not by the world. The House keeps a copy for everyone who looks.
            String taken=key+":drawer:"+r.asLong()+":"+upper+":"+p.getUUID();
            String line=drawer.text();
            if(tag.getBoolean(taken))line=high?"You have already taken what was up here.":"You have already emptied this one.";
            else if(drawer.keepsake()!=null){
                if(p.isShiftKeyDown()){
                    var item=new ItemStack(DomesticRegistry.keepsake(drawer.keepsake()));
                    if(p.getInventory().add(item.copy())){
                        tag.putBoolean(taken,true);data.setState(DomesticLives.STATE,tag);
                        line="You take it with you.";
                    }else line="Your hands are full.";
                }else line+=" Nobody would miss it. Crouch, and it is yours.";
            }
            p.displayClientMessage(Component.literal(line),false);
            // 0.4.824, slice 4: yanked open, a drawer is heard in the hall; eased open, crouched, it is not.
            boolean eased=p.isShiftKeyDown();
            l.playSound(null,at,SoundEvents.WOODEN_TRAPDOOR_OPEN,SoundSource.BLOCKS,eased?.18F:.42F,upper?1.15F:.85F);
            if(!eased)HallWalkers.heard(l,p,at,HallWalkers.LIGHT);
            return true;
        }
        return false;
    }

    private static boolean open(ServerLevel l,BlockPos b,DomesticLives.Home home,BlockState state){
        var from=b.offset(CASE);var to=from.north();
        for(var r:PANEL){
            var at=b.offset(r);
            if(!l.getBlockState(at).is(DomesticRegistry.material(home.paper()))||l.getBlockEntity(at)!=null)return false;
        }
        for(var at:List.of(to,from.west(),b.offset(GAP.west().south()))){
            if(!NavigationAids.isClear(l.getBlockState(at))||!NavigationAids.isClear(l.getBlockState(at.above()))||!l.getBlockState(at.below()).isFaceSturdy(l,at.below(),Direction.UP))return false;
        }
        if(!NavigationAids.isClear(l.getBlockState(from.above()))||Occupancy.anyone(l,from)||Occupancy.anyone(l,to)||Occupancy.anyone(l,to.above()))return false;
        int flags=Block.UPDATE_CLIENTS|Block.UPDATE_KNOWN_SHAPE;
        if(!l.setBlock(to,state,flags))return false;
        if(!l.setBlock(from,Blocks.AIR.defaultBlockState(),flags)){
            l.setBlock(to,Blocks.AIR.defaultBlockState(),flags);return false;
        }
        for(var r:PANEL)l.setBlock(b.offset(r),Blocks.AIR.defaultBlockState(),flags);
        FurnitureSlidePayload.moved(l,from,to);
        l.playSound(null,from,SoundEvents.WOOD_STEP,SoundSource.BLOCKS,1F,.5F);
        return true;
    }
}
