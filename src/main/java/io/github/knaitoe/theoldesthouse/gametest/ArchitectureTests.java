package io.github.knaitoe.theoldesthouse.gametest;

import com.google.gson.*;
import com.mojang.serialization.JsonOps;
import io.github.knaitoe.theoldesthouse.TheOldestHouse;
import io.github.knaitoe.theoldesthouse.house.*;
import io.github.knaitoe.theoldesthouse.labyrinth.*;
import java.nio.file.*;
import java.util.*;
import net.minecraft.core.*;
import net.minecraft.gametest.framework.*;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.item.*;
import net.minecraft.world.level.block.*;
import net.minecraft.world.level.block.entity.BarrelBlockEntity;
import net.minecraft.world.level.block.entity.LecternBlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.neoforged.neoforge.gametest.*;

@GameTestHolder(TheOldestHouse.MOD_ID+"_architecture")
@PrefixGameTestTemplate(false)
public final class ArchitectureTests {
    /** A player pressed into the closed far door's cell is still in the hallway, never ejected through the wall. */
    @GameTest(template="empty") public static void pressingTheHallwayDoorStaysInsideTheHouse(GameTestHelper h){
        var origin=new BlockPos(0,80,0);double x=HouseLayout.AXIS_X+.5,y=origin.getY()+1,door=HouseImpossibleHallway.END_Z_OFFSET;
        h.assertTrue(HouseImpossibleHallway.isInsideWalkableVolume(origin,x,y,door-.3),"standing before the far door is inside");
        h.assertTrue(HouseImpossibleHallway.isInsideWalkableVolume(origin,x,y,door+.51),"pressed against the closed door's back panel is inside");
        h.assertTrue(!HouseImpossibleHallway.isInsideWalkableVolume(origin,x,y,door+1.2),"past the door's cell is outside");
        h.succeed();
    }

    /**
     * 0.4.226: one property on the room, {@link LabyrinthPlace#authored()}, decides what the generic passes may touch. Every pass
     * refuses every room built whole; the rooms the old lists named are built whole; the named refits only name dressed rooms;
     * and a room that does not say otherwise is built whole, so a new one is never dressed by accident.
     */
    @GameTest(template="empty") public static void everyGenericPassLeavesRoomsBuiltWholeAlone(GameTestHelper h){
        int whole=0,dressed=0;
        for(var p:LabyrinthPlace.values()){
            if(p.authored()){whole++;
                h.assertTrue(!ScenePolish.applies(p)&&!SceneCraft.applies(p)&&!SceneReview.applies(p)&&!SceneHuntReview.applies(p)&&!ScenePlaytestRepairs.applies(p)&&!VignetteArchitecture.applies(p)&&!SceneShells.shapes(p),
                        p.id()+" is built whole, and no generic pass touches it");
            }else{dressed++;
                h.assertTrue(p.room()!=null&&p.slot()>=0&&ScenePolish.applies(p),p.id()+" asks for the passes and is polished");}
        }
        for(var p:List.of(LabyrinthPlace.RED_ROOM,LabyrinthPlace.MODEL_HOME,LabyrinthPlace.HOTEL,LabyrinthPlace.HOTEL_GROUNDS,LabyrinthPlace.HOSPITAL,LabyrinthPlace.KAREN_ROOM,
                LabyrinthPlace.ZAMPANO_COURTYARD,LabyrinthPlace.BARN_WELL,LabyrinthPlace.WAY_OUT,LabyrinthPlace.NIGHTCLUB,LabyrinthPlace.SILO,LabyrinthPlace.BACKSEAT,
                LabyrinthPlace.CHILD_ROOM,LabyrinthPlace.MASQUE,LabyrinthPlace.BLY_ROUTE,LabyrinthPlace.USHER,LabyrinthPlace.WINCHESTER,LabyrinthPlace.WHEEL,LabyrinthPlace.GHOSTS_SET,
                LabyrinthPlace.MAPPING_INTERIOR,LabyrinthPlace.DEVILS_ROCK,LabyrinthPlace.ELK_LOT,LabyrinthPlace.ELK_FAN,LabyrinthPlace.THREE_FINGERS,LabyrinthPlace.MOVIE_NIGHT,LabyrinthPlace.COSTUME_NIGHT,
                LabyrinthPlace.WINTER_LAKE,LabyrinthPlace.LAKE_HOUSE,LabyrinthPlace.LAKE_HOUSE_EMPTY,LabyrinthPlace.BORRASCA,LabyrinthPlace.FAMILY_COPY,LabyrinthPlace.OLD_CABIN,
                LabyrinthPlace.WHISTLERS,LabyrinthPlace.WORK_PRINT,LabyrinthPlace.POLAROID_TRAIL,LabyrinthPlace.LEFT_RIGHT,LabyrinthPlace.DEAD_AIR,LabyrinthPlace.PITT,
                LabyrinthPlace.POLYBIUS,LabyrinthPlace.REPLACEMENT,LabyrinthPlace.LAST_SWIMMER,LabyrinthPlace.VACANT_POSSESSION,LabyrinthPlace.PEOPLE_LIGHTS,LabyrinthPlace.MARSH_SUPPER,LabyrinthPlace.THE_DRAWING,LabyrinthPlace.CORNER_HOUSE,LabyrinthPlace.BLACK_CITY,LabyrinthPlace.KEPT,LabyrinthPlace.LAST_ORDERS,LabyrinthPlace.BIKE_NIGHT,LabyrinthPlace.PELL_HOUSE,LabyrinthPlace.ONES_INSIDE,LabyrinthPlace.TALL_GRASS,LabyrinthPlace.GROWING_THINGS,LabyrinthPlace.LAST_CROSSING,LabyrinthPlace.PINEHOOK,LabyrinthPlace.PLACE_FOR_YOU,LabyrinthPlace.SECOND_PERSON,LabyrinthPlace.DEER_ROAD,LabyrinthPlace.STATE_ROUTE,LabyrinthPlace.UNTIL_EVENING,LabyrinthPlace.TETHER,LabyrinthPlace.REPAIR_VISIT,LabyrinthPlace.OTHER_PLATFORM,LabyrinthPlace.NIGHT_COLLECTION,LabyrinthPlace.GOOD_NIGHT_OUT,LabyrinthPlace.OFF_SEASON,LabyrinthPlace.HE_DID_IT,LabyrinthPlace.HALLWAY_END))
            h.assertTrue(p.authored(),p.id()+" is built whole by its own builder");
        for(var p:LabyrinthPlace.values())if(UncannyRooms.isUncanny(p)||DareRooms.is(p)||FeetUpRooms.is(p)||PuzzleRooms.is(p)||HazardVariety.added(p)||DarkHalls.isDark(p)||DarkHalls.horror(p)||HouseReadSites.kind(p)!=null)
            h.assertTrue(p.authored(),p.id()+" belongs to a family built whole");
        for(var p:VignetteInteriors.PLACES)h.assertTrue(!p.authored(),"the old refit names only dressed rooms: "+p.id());
        for(var p:PlaytestScenery130.PLACES)h.assertTrue(!p.authored(),"the 0.4.130 furnishing names only dressed rooms: "+p.id());
        h.assertTrue(whole>0&&dressed==60,"the dressed rooms are the older halls, hazards and scenes ("+dressed+"), the rest are built whole ("+whole+")");
        h.succeed();
    }

    private static AABB box(BlockPos a,BlockPos b){return new AABB(a.getX(),a.getY(),a.getZ(),b.getX(),b.getY(),b.getZ());}
    @GameTest(template="empty",batch="architecture_stair",timeoutTicks=200)
    public static void nativeGreatStaircaseUpgradeWaitsForResidentsAndPreservesEncounter(GameTestHelper h)throws Exception{
        var server=h.getLevel().getServer();var l=HouseTestLevel.get(server);var oldHouse=HouseSavedData.get(server);var oldData=LabyrinthData.get(server);
        BlockPos origin=new BlockPos(85500,80,85500);var house=new HouseSavedData();house.markSpawned(origin);server.overworld().getDataStorage().set("the_oldest_house",house);
        var d=new LabyrinthData();d.setBuilt(LabyrinthBuilder.VERSION,origin);server.overworld().getDataStorage().set("the_oldest_house_labyrinth",d);
        var resident=h.makeMockServerPlayerInLevel();
        try{
            BlockPos base=FinaleArchitecture.base(origin),cache=base.offset(-10,FinaleArchitecture.ARENA,39);
            l.setBlock(cache,Blocks.BARREL.defaultBlockState(),3);var inventory=(BarrelBlockEntity)l.getBlockEntity(cache);inventory.setItem(4,new ItemStack(Items.EMERALD,7));
            l.setBlock(FinaleArchitecture.cell(origin),Blocks.AIR.defaultBlockState(),3);FinaleArchitecture.seal(l,origin,true);
            var state=new CompoundTag();state.putBoolean("Requested",true);state.putBoolean("Ready",true);state.putInt("CarveVersion",410);state.putInt("Cursor",11);state.putLong("Origin",origin.asLong());d.setState("finale_architecture_049",state);
            resident.teleportTo(l,base.getX()+.5,FinaleArchitecture.TOP,base.getZ()+12.5,0,0);
            FinaleArchitecture.tick(server);h.assertTrue(d.state("finale_architecture_049").getInt("Cursor")==11,"occupied old stairs are not altered under an explorer");
            resident.teleportTo(server.overworld(),0,90,0,0,0);
            int guard=0;while(!FinaleArchitecture.ready(server)&&guard++<2000)FinaleArchitecture.tick(server);
            h.assertTrue(FinaleArchitecture.ready(server),"the empty old shaft finishes its native structural upgrade");
            h.assertTrue(l.getBlockEntity(cache)==inventory&&inventory.getItem(0).isEmpty()&&inventory.getItem(4).getCount()==7,"the encounter cache remains the original, without replenishment");
            h.assertTrue(l.getBlockState(FinaleArchitecture.cell(origin)).isAir()&&!l.getBlockState(base.offset(0,FinaleArchitecture.ARENA,29)).isAir(),"the opened cell and closed encounter seal retain their saved physical state");
            h.assertTrue(d.door(FinaleArchitecture.ENTRY).lower.equals(FinaleArchitecture.entry(origin)),"the relocated entrance is registered at the new landing");
            for(var route:List.of(FinaleArchitecture.staircaseRoute(origin),FinaleArchitecture.continuationRoute(origin)))for(var at:route){
                var body=new AABB(at.getX()+.2,at.getY()+.01,at.getZ()+.2,at.getX()+.8,at.getY()+1.8,at.getZ()+.8);
                h.assertTrue(l.noCollision(null,body),"a native player body clears every actual upper and lower tread: "+at);
            }
            // Railings and depth variation must exist beyond the first visible stretch, on both descents.
            Set<Block> treadKinds=new HashSet<>();int checked=0;
            for(int top=FinaleArchitecture.TOP;top>FinaleArchitecture.LOOP_BOTTOM+128;top-=128){
                int rails=0;for(var at:BlockPos.betweenClosed(base.offset(-31,top-127,-31),base.offset(31,top,31)))if(io.github.knaitoe.theoldesthouse.labyrinth.StairWell.isRail(l.getBlockState(at)))rails++;
                h.assertTrue(rails>80,"every full depth band has actual native guard rails: "+top+" / "+rails);checked++;
            }
            // 0.4.376: the well wears its own stone, a darker band in each third of the descent, and its pilasters fluted piers.
            var bands=new java.util.LinkedHashSet<Block>();
            for(int y:new int[]{FinaleArchitecture.TOP-10,FinaleArchitecture.TOP-600,FinaleArchitecture.ARENA-300}){
                var wall=l.getBlockState(base.offset(-FinaleArchitecture.SHAFT_RADIUS,y,5));var pier=l.getBlockState(base.offset(-FinaleArchitecture.SHAFT_RADIUS,y,6));
                // 0.4.593: the piers stand six either side of each wall's middle, and a block proud of it, as pilasters.
                h.assertTrue(l.getBlockState(base.offset(-FinaleArchitecture.FACE,y,6)).is(io.github.knaitoe.theoldesthouse.labyrinth.StairWell.pier(y).getBlock())&&l.getBlockState(base.offset(-FinaleArchitecture.FACE,y,5)).isAir()
                        &&l.getBlockState(base.offset(-FinaleArchitecture.FACE,y,0)).isAir(),"a pilaster stands proud of the wall at "+y+", and none at the wall's middle");
                h.assertTrue(io.github.knaitoe.theoldesthouse.labyrinth.StairWell.isWall(wall)&&io.github.knaitoe.theoldesthouse.labyrinth.StairWell.isWall(pier)&&wall.getBlock()!=pier.getBlock(),"the well's own stone and pier at "+y+": "+wall+" / "+pier);
                h.assertTrue(wall.is(io.github.knaitoe.theoldesthouse.labyrinth.StairWell.stone(y).getBlock()),"in the band for its depth at "+y+": "+wall);bands.add(wall.getBlock());}
            h.assertTrue(bands.size()==3,"three bands of stone down the well: "+bands);
            for(var at:FinaleArchitecture.continuationRoute(origin))treadKinds.add(l.getBlockState(at.below()).getBlock());
            h.assertTrue(checked>=19&&treadKinds.containsAll(List.of(Blocks.TUFF_BRICK_STAIRS,Blocks.DEEPSLATE_BRICK_STAIRS,Blocks.POLISHED_BLACKSTONE_BRICK_STAIRS)),"the lower continuation uses distinct authored native stair materials");
            carried(h,l,origin);
            exportStair(l,origin,"great_staircase",FinaleArchitecture.TOP-144,FinaleArchitecture.TOP+15);
            exportStair(l,origin,"great_staircase_middle",FinaleArchitecture.TOP-640,FinaleArchitecture.TOP-544);
            exportStair(l,origin,"great_staircase_lower",FinaleArchitecture.ARENA-768,FinaleArchitecture.ARENA-672);h.succeed();
        }finally{server.getPlayerList().remove(resident);server.overworld().getDataStorage().set("the_oldest_house",oldHouse);server.overworld().getDataStorage().set("the_oldest_house_labyrinth",oldData);FinaleArchitecture.clearAll();}
    }
    /**
     * 0.4.593 (docs/GREAT_STAIRCASE_0_4_593.md): the stair rests on the well. Measured on the built shaft over the first three
     * hundred blocks of the descent: every landing reaches both walls, its rails stand only toward the well with nine clear
     * blocks between the newels of each flight, every flight is tied to the wall where it passes a pilaster and runs on strings
     * of the well's stone, and the head of the stair is closed.
     */
    private static void carried(GameTestHelper h,net.minecraft.server.level.ServerLevel l,BlockPos origin){
        BlockPos base=FinaleArchitecture.base(origin);int r=FinaleArchitecture.STAIR_RADIUS,face=FinaleArchitecture.FACE,top=FinaleArchitecture.TOP;
        var route=FinaleArchitecture.staircaseRoute(origin);int landings=0,ties=0,strings=0;
        // The staircase's sparse wear breaks a rail away with the tread beside it, and a rail's pier is no exception.
        var worn=new HashSet<BlockPos>();for(var mark:StaircaseWear.marks(origin))worn.addAll(mark.cells());
        java.util.function.Predicate<BlockPos> sturdy=at->l.getBlockState(at).isFaceSturdy(l,at,Direction.UP);
        java.util.function.Predicate<BlockPos> stone=at->io.github.knaitoe.theoldesthouse.labyrinth.StairWell.isWall(l.getBlockState(at));
        java.util.function.Predicate<BlockPos> rail=at->io.github.knaitoe.theoldesthouse.labyrinth.StairWell.isRail(l.getBlockState(at));
        java.util.function.Predicate<BlockPos> clear=at->l.noCollision(null,new AABB(at.getX()+.2,at.getY()+.01,at.getZ()+.2,at.getX()+.8,at.getY()+1.8,at.getZ()+.8));
        // At the wall's face: the pilaster, or the course of stone that crosses it every forty-eight blocks.
        java.util.function.Predicate<BlockPos> faced=at->stone.test(at)||l.getBlockState(at).is(HouseBlocks.STAIRCASE_STONE.get());
        for(int i=0;i+1<route.size()&&route.get(i).getY()>top-300;i++){
            var at=route.get(i);var next=route.get(i+1);int x=at.getX()-base.getX(),z=at.getZ()-base.getZ(),y=at.getY();
            if(Math.abs(x)==r&&Math.abs(z)==r){int sx=Integer.signum(x),sz=Integer.signum(z);landings++;
                for(int w=r-6;w<=face;w++)h.assertTrue(sturdy.test(base.offset(sx*face,y-1,sz*w))&&sturdy.test(base.offset(sx*w,y-1,sz*face))&&sturdy.test(base.offset(sx*(r+7),y-1,sz*w))&&sturdy.test(base.offset(sx*w,y-1,sz*(r+7))),
                        "a landing reaches the faces of both walls, with no gap along them: "+at+" / "+w);
                h.assertTrue(stone.test(base.offset(sx*face,y-3,sz*r))&&stone.test(base.offset(sx*face,y-4,sz*r))&&stone.test(base.offset(sx*r,y-4,sz*face)),"corbelled courses carry the landing's margin along each wall: "+at);
                for(int w=r-5;w<=r+6;w++)h.assertTrue(!rail.test(base.offset(sx*(r+6),y,sz*w))&&!rail.test(base.offset(sx*w,y,sz*(r+6))),"a landing has no rail toward its walls: "+at+" / "+w);
                h.assertTrue(rail.test(base.offset(sx*(r-6),y,sz*(r-6))),"the rail turns the landing's inner corner: "+at);
                for(int up=0;up<2;up++)for(int w:new int[]{-5,5}){var one=base.offset(sx*(r-6),y+up,sz*(r+w));var two=base.offset(sx*(r+w),y+up,sz*(r-6));
                    if(w>0||up==0)h.assertTrue(stone.test(one)&&stone.test(two),"a newel stands either side of each flight: "+at+" / "+w);
                    // 0.4.652: the two at the inner corner stand only as high as the rail, and nothing stands above the corner's rail.
                    else h.assertTrue(clear.test(one)&&clear.test(two)&&clear.test(base.offset(sx*(r-6),y+1,sz*(r-6))),"the inner corner's newels stand only as high as its rail: "+at);}
                for(int w=-4;w<=4;w++)h.assertTrue(clear.test(base.offset(sx*(r-6),y,sz*(r+w)))&&clear.test(base.offset(sx*(r+w),y,sz*(r-6))),"nine clear blocks between the newels: "+at+" / "+w);
                for(int w=r+6;w<face;w++)h.assertTrue(rail.test(base.offset(sx*(r-6),y,sz*w))&&rail.test(base.offset(sx*w,y,sz*(r-6))),"a rail runs from each outer newel to the wall: "+at+" / "+w);
                h.assertTrue(faced.test(base.offset(sx*(r-6),y,sz*face))&&faced.test(base.offset(sx*face,y,sz*(r-6))),"and ends at a pilaster: "+at);
                continue;
            }
            boolean alongX=next.getX()!=at.getX();int along=alongX?x:z,out=Integer.signum(alongX?z:x);
            if(Math.abs(along)>r-7)continue;
            for(int side:new int[]{-5,5}){var string=alongX?base.offset(x,y-1,z+side):base.offset(x+side,y-1,z);
                // The entry hall stands on the first treads' south string.
                if(y>=top-1&&Math.abs(string.getX()-base.getX())<=FinaleArchitecture.HALL_HALF_WIDTH&&string.getZ()-base.getZ()>=r+2)continue;
                h.assertTrue(stone.test(string),"a flight runs on strings of the well's stone: "+at+" / "+side);strings++;}
            if(FinaleArchitecture.pierAt(along)){ties++;
                for(int side:new int[]{-5,5}){var pier=alongX?base.offset(x,y,z+side):base.offset(x+side,y,z);
                    h.assertTrue(worn.contains(pier)||stone.test(pier),"a pier stands in each rail where the flight passes a pilaster: "+at+" / "+side);}
                for(int w=FinaleArchitecture.GAP_FROM;w<face;w++){var tie=alongX?base.offset(x,y-1,out*w):base.offset(out*w,y-1,z);
                    h.assertTrue(stone.test(tie)&&stone.test(tie.above())&&l.getBlockState(tie.above(2)).isAir(),"a tie crosses from the flight to the wall, as high as the rail: "+at+" / "+w);}
                h.assertTrue(faced.test(alongX?base.offset(x,y,out*face):base.offset(out*face,y,z)),"and meets a pilaster: "+at);
            }
        }
        h.assertTrue(landings>=16&&ties>=30&&strings>=1000,"the first three hundred blocks hold their landings, ties and strings: "+landings+" / "+ties+" / "+strings);
        // 0.4.652: no lamp on the well's walls, where 0.4.593 hung one on each wall every ninety-six blocks.
        for(int y=FinaleArchitecture.LOOP_BOTTOM+18;y<top;y+=96)for(int[] w:new int[][]{{-33,0},{33,0},{0,-33},{0,33}})
            h.assertTrue(!l.getBlockState(base.offset(w[0],y,w[1])).is(Blocks.SOUL_LANTERN),"no lamp on the well's wall at "+y);
        // The head of the stair: closed at its west end, clear from the door to its north rail, and no rail inside the entry hall.
        for(int up=0;up<2;up++)h.assertTrue(stone.test(base.offset(-1,top+up,r-5))&&stone.test(base.offset(-1,top+up,r-2)),"posts close the head of the stair");
        for(int z=r-4;z<r-2;z++)h.assertTrue(rail.test(base.offset(-1,top,z)),"a rail closes the head of the stair at "+z);
        for(int z=r-4;z<=r+1;z++)h.assertTrue(clear.test(base.offset(0,top,z)),"the first row is clear from the door to its north rail at "+z);
        h.assertTrue(rail.test(base.offset(0,top,r-5))&&!rail.test(base.offset(0,top,r+5))&&!rail.test(base.offset(1,top,r+5)),"the stair's north rail starts at the corner post, and no rail stands in the entry hall");
        var bar=l.getBlockState(base.offset(-4,top,r-2));h.assertTrue(bar.is(Blocks.IRON_BARS)&&bar.getValue(IronBarsBlock.EAST)&&bar.getValue(IronBarsBlock.WEST),"the walkway's bars are joined into one rail: "+bar);
        // The cap: a rib from each pilaster, open coffers between.
        h.assertTrue(stone.test(base.offset(6,top+14,0))&&stone.test(base.offset(0,top+14,-18))&&l.getBlockState(base.offset(0,top+14,0)).isAir()&&stone.test(base.offset(31,top+14,0))&&l.getBlockState(base.offset(31,top+13,0)).isAir(),"the cap is ribbed and corbelled");
    }
    private static void exportStair(net.minecraft.server.level.ServerLevel l,BlockPos origin,String name,int low,int high)throws Exception{
        BlockPos b=FinaleArchitecture.base(origin);JsonObject file=new JsonObject();file.addProperty("name",name);JsonArray palette=new JsonArray(),blocks=new JsonArray();Map<BlockState,Integer> lookup=new LinkedHashMap<>();
        for(int x=-34;x<34;x++)for(int z=-34;z<34;z++)for(int y=low;y<high;y++){
            var s=l.getBlockState(b.offset(x,y,z));if(s.isAir()||s.is(Blocks.LIGHT))continue;
            boolean visible=false;for(var side:Direction.values())if(l.getBlockState(b.offset(x,y,z).relative(side)).isAir()){visible=true;break;}if(!visible)continue;
            Integer i=lookup.get(s);if(i==null){i=lookup.size();lookup.put(s,i);palette.add(BlockState.CODEC.encodeStart(JsonOps.INSTANCE,s).getOrThrow());}
            JsonArray row=new JsonArray();row.add(x);row.add(y);row.add(z);row.add(i);blocks.add(row);
        }
        file.add("palette",palette);file.add("blocks",blocks);var folder=Path.of("../build/architecture-proof");Files.createDirectories(folder);Files.writeString(folder.resolve(name+".json"),new Gson().toJson(file));
    }
    @GameTest(template="empty",batch="architecture_pass",timeoutTicks=200)
    public static void nativeEverySceneHasSupportedDetailAndPreservesOriginalsOnUpgrade(GameTestHelper h)throws Exception{
        var server=h.getLevel().getServer();var interior=HouseTestLevel.get(server);var oldHouse=HouseSavedData.get(server);var oldData=LabyrinthData.get(server);var oldMother=MotherCollection.get(server);
        BlockPos origin=new BlockPos(84000,80,84000);var house=new HouseSavedData();house.markSpawned(origin);
        server.overworld().getDataStorage().set("the_oldest_house",house);
        var data=new LabyrinthData();server.overworld().getDataStorage().set("the_oldest_house_labyrinth",data);server.overworld().getDataStorage().set("the_oldest_house_mother",new MotherCollection());
        try{
            LabyrinthBuilder.clearAll();LabyrinthBuilder.rebuild(server);LabyrinthBuilder.finishGameTest(server);
            // 0.4.144: every scene's way on stands in its finished scene, with a clear way up to it.
            var missing=new ArrayList<String>();
            for(var scene:OnwardDoors.places()){
                var door=data.door(OnwardDoors.id(scene));if(door==null||!LabyrinthData.DEALT.equals(door.destination)){var spec=OnwardDoors.doorSpec(scene);var lv=HouseTestLevel.get(server,NovelRooms.dimension(scene));var at=spec==null?null:LabyrinthPlaces.base(origin,scene).offset(spec.rel());
                    missing.add(scene.id()+" unregistered"+(at==null?"":": "+lv.getBlockState(at)+"/"+lv.getBlockState(at.above())+" before "+lv.getBlockState(at.relative(spec.facing()))+"/"+lv.getBlockState(at.relative(spec.facing()).above())));continue;}
                var level=HouseTestLevel.get(server,door.dimension);var front=door.lower.relative(door.facing);
                if(!(level.getBlockState(door.lower).getBlock() instanceof DoorBlock&&level.getBlockState(door.lower.above()).getBlock() instanceof DoorBlock))missing.add(scene.id()+" not a door: "+level.getBlockState(door.lower)+"/"+level.getBlockState(door.lower.above()));
                else if(!(level.getBlockState(front).getCollisionShape(level,front).isEmpty()&&level.getBlockState(front.above()).getCollisionShape(level,front.above()).isEmpty()&&level.getBlockState(front).getFluidState().isEmpty()))missing.add(scene.id()+" blocked by "+level.getBlockState(front)+"/"+level.getBlockState(front.above()));
                else{var approach=front.relative(door.facing);var shape=level.getBlockState(approach).getCollisionShape(level,approach);if(!shape.isEmpty()&&shape.max(Direction.Axis.Y)>.125)missing.add(scene.id()+" approach blocked by "+level.getBlockState(approach));}
            }
            h.assertTrue(missing.isEmpty(),"every scene's way on stands as an actual door with a clear cell before it: "+missing);
            for(var scene:LabyrinthPlace.values())if(SceneHuntReview.applies(scene)){var level=HouseTestLevel.get(server,NovelRooms.dimension(scene));var base=LabyrinthPlaces.base(origin,scene);var hide=scene==LabyrinthPlace.ELK_CARCASSES?level.getBlockEntity(base.offset(-2,0,-37)):null;h.assertTrue(SceneHuntReview.apply(level,origin,scene),scene.id()+" completes its actual playtest dressing");if(scene==LabyrinthPlace.ELK_CARCASSES)h.assertTrue(hide!=null&&level.getBlockEntity(base.offset(-2,0,-37))==hide,"the actual original carcass block entity survives its visual and forest upgrade");}
            VignetteAudit.write(server,origin);
            // 0.4.570 (run 1600): nothing hung on a wall in a finished scene is about to fall. Vanilla drops a frame or a painting that
            // touches a block, has lost the block behind it or overlaps another, the next time it looks (every hundred ticks): the
            // clapping room's blindfold went that way, under a bed post the builder had joined to the wall.
            var falling=new ArrayList<String>();int hangings=0;
            for(var scene:LabyrinthPlace.values()){
                var level=HouseTestLevel.get(server,NovelRooms.dimension(scene));BlockPos base=LabyrinthPlaces.base(origin,scene);var r=scene.room();
                if(base==null||r==null||!level.isLoaded(base))continue;
                for(var hung:level.getEntitiesOfClass(net.minecraft.world.entity.decoration.HangingEntity.class,box(base.offset(r.minX()-1,r.minY()-1,r.minZ()-1),base.offset(r.maxX()+1,r.maxY()+2,r.maxZ()+2)))){hangings++;
                    if(!hung.survives())falling.add(scene.id()+" "+hung.getType().toShortString()+"@"+hung.getPos().subtract(base).toShortString()+" facing "+hung.getDirection()+(level.noCollision(hung)?"":" touching a block")+", behind it "+level.getBlockState(hung.getPos().relative(hung.getDirection().getOpposite())));}
            }
            TheOldestHouse.LOGGER.info("Architecture: {} frames and paintings hang in the finished scenes; falling: {}",hangings,falling);
            h.assertTrue(falling.isEmpty(),"nothing hung on a wall in a finished scene is about to fall: "+falling);
            // 0.4.677 (the owner: "there are several signs in last crossing that could benefit from custom textures. i was hoping
            // you'd notice that on your own"): no finished scene has the game's own wooden sign with words typed on it. The short ones
            // are painted boards (BoardSigns); 0.4.678 letters the long notices over plates drawn for them (LetterPlates), so none is
            // let stand. Every lettered plate is found, holds the words its builder wrote, once, and a wall plate has the wall behind it.
            var gameSigns=new ArrayList<String>();var plates=new ArrayList<String>();var plateAdrift=new ArrayList<String>();
            for(var scene:LabyrinthPlace.values()){
                var level=HouseTestLevel.get(server,NovelRooms.dimension(scene));BlockPos base=LabyrinthPlaces.base(origin,scene);var r=scene.room();
                if(base==null||r==null||!level.isLoaded(base))continue;
                var lo=base.offset(r.minX()-1,r.minY()-1,r.minZ()-1);var hi=base.offset(r.maxX()+1,r.maxY()+2,r.maxZ()+1);
                for(int cx=lo.getX()>>4;cx<=hi.getX()>>4;cx++)for(int cz=lo.getZ()>>4;cz<=hi.getZ()>>4;cz++){
                    if(!level.hasChunk(cx,cz))continue;
                    for(var be:level.getChunk(cx,cz).getBlockEntities().values()){
                        var at=be.getBlockPos();
                        if(at.getX()<lo.getX()||at.getX()>hi.getX()||at.getY()<lo.getY()||at.getY()>hi.getY()||at.getZ()<lo.getZ()||at.getZ()>hi.getZ())continue;
                        if(be instanceof net.minecraft.world.level.block.entity.SignBlockEntity sign){
                            var lines=new ArrayList<String>();for(int i=0;i<4;i++){var line=sign.getFrontText().getMessage(i,false).getString();if(!line.isBlank())lines.add(line);}
                            if(!lines.isEmpty())gameSigns.add(scene.id()+"@"+at.subtract(base).toShortString()+" "+lines);
                        }else if(be instanceof io.github.knaitoe.theoldesthouse.labyrinth.LetterPlateEntity plate){
                            var state=level.getBlockState(at);var kind=state.getValue(io.github.knaitoe.theoldesthouse.labyrinth.LetterPlateBlock.KIND);
                            var face=state.getValue(io.github.knaitoe.theoldesthouse.labyrinth.LetterPlateBlock.FACING);
                            plates.add(scene.id()+" "+kind.getSerializedName()+" "+String.join("|",plate.words()));
                            if(plate.look().isBlank())plateAdrift.add(scene.id()+"@"+at.subtract(base).toShortString()+" "+kind+" reads nothing to a hand");
                            var behind=at.relative(face.getOpposite());
                            if(kind.wall&&!level.getBlockState(behind).isFaceSturdy(level,behind,face))plateAdrift.add(scene.id()+"@"+at.subtract(base).toShortString()+" "+kind+" before "+level.getBlockState(behind));
                            if(!kind.wall&&!level.getBlockState(at.below()).isFaceSturdy(level,at.below(),Direction.UP))plateAdrift.add(scene.id()+"@"+at.subtract(base).toShortString()+" "+kind+" staked in "+level.getBlockState(at.below()));
                        }
                    }
                }
            }
            h.assertTrue(gameSigns.isEmpty(),"no finished scene has the game's own wooden sign with words typed on it: "+gameSigns);
            var written=new ArrayList<String>();
            for(var lines:io.github.knaitoe.theoldesthouse.labyrinth.HollowayCamp.NOTE_LINES)written.add(LabyrinthPlace.HOLLOWAY_CAMP.id()+" note "+String.join("|",lines));
            for(var name:io.github.knaitoe.theoldesthouse.labyrinth.ArchiveReaderFiles.NAMES)written.add(LabyrinthPlace.ZAMPANO_COURTYARD.id()+" label "+name);
            written.add(LabyrinthPlace.ELK_CARCASSES.id()+" notice "+String.join("|",io.github.knaitoe.theoldesthouse.labyrinth.ElkCarcassMap.CREW_NOTICE));
            TheOldestHouse.LOGGER.info("Architecture: {} lettered plates in the finished scenes: {}",plates.size(),plates);
            java.util.Collections.sort(written);java.util.Collections.sort(plates);
            h.assertTrue(plates.equals(written),"every lettered plate stands once, with the words its builder wrote: found "+plates+", written "+written);
            h.assertTrue(plateAdrift.isEmpty(),"every lettered plate is held, on a wall or staked in the ground, and reads to a hand: "+plateAdrift);
            // Every painted board stands whole, once; one on a wall has the wall behind it.
            var boards=new java.util.EnumMap<io.github.knaitoe.theoldesthouse.labyrinth.BoardSigns.Sign,Integer>(io.github.knaitoe.theoldesthouse.labyrinth.BoardSigns.Sign.class);var boardAdrift=new ArrayList<String>();
            for(var scene:LabyrinthPlace.values()){
                var level=HouseTestLevel.get(server,NovelRooms.dimension(scene));BlockPos base=LabyrinthPlaces.base(origin,scene);var r=scene.room();
                if(base==null||r==null||!level.isLoaded(base))continue;
                for(var at:BlockPos.betweenClosed(base.offset(r.minX(),r.minY(),r.minZ()),base.offset(r.maxX(),r.maxY()+1,r.maxZ()))){
                    var state=level.getBlockState(at);if(!io.github.knaitoe.theoldesthouse.labyrinth.BoardSignBlock.is(state))continue;
                    var sign=io.github.knaitoe.theoldesthouse.labyrinth.BoardSignBlock.sign(state);boards.merge(sign,1,Integer::sum);
                    var face=state.getValue(io.github.knaitoe.theoldesthouse.labyrinth.BoardSignBlock.FACING);var behind=at.relative(face.getOpposite());
                    if(sign.mount!=io.github.knaitoe.theoldesthouse.labyrinth.BorrascaSigns.Mount.FREE&&!level.getBlockState(behind).isFaceSturdy(level,behind,face))
                        boardAdrift.add(scene.id()+"@"+at.subtract(base).toShortString()+" "+sign+" before "+level.getBlockState(behind));
                }
            }
            // (The graves' tags are built with each reader's own Drisking, not with the scenes; BorrascaTests holds them.)
            for(var sign:io.github.knaitoe.theoldesthouse.labyrinth.BoardSigns.Sign.values())if(!sign.name().startsWith("GRAVE_"))
                h.assertTrue(boards.getOrDefault(sign,0)==sign.pieces(),"the "+sign+" board stands whole, once: "+boards.getOrDefault(sign,0)+" blocks of "+sign.pieces());
            h.assertTrue(boardAdrift.isEmpty(),"every painted board on a wall has the wall behind it: "+boardAdrift);
            // 0.4.583 (the owner: a wall light that reads broken, a lamp floating over the flooded yard): every bulb in the yard is
            // held by something. It hangs from a block over it, is fixed to a wall behind it, or stands on a post that reaches the
            // ground (YardLights mounts each on what is round it once its room is built).
            var unheld=new ArrayList<String>();var mounts=new ArrayList<String>();
            for(var scene:LabyrinthPlace.values()){
                var level=HouseTestLevel.get(server,NovelRooms.dimension(scene));BlockPos base=LabyrinthPlaces.base(origin,scene);var r=scene.room();
                if(base==null||r==null||!level.isLoaded(base))continue;
                for(var at:BlockPos.betweenClosed(base.offset(r.minX(),r.minY(),r.minZ()),base.offset(r.maxX(),r.maxY(),r.maxZ()))){
                    var state=level.getBlockState(at);if(!YardBlock.is(state,YardBlock.Kind.BULB))continue;
                    String where=scene.id()+"@"+at.subtract(base).toShortString(),wrong=YardLights.held(level,at);
                    mounts.add(where+"="+state.getValue(YardBlock.STAGE)+state.getValue(YardBlock.FACING).getName().charAt(0));
                    if(wrong!=null)unheld.add(where+" "+wrong);
                }
            }
            TheOldestHouse.LOGGER.info("Architecture: {} yard bulbs (mount and facing): {}",mounts.size(),mounts);
            h.assertTrue(mounts.size()>=12,"the yard's bulbs were found: "+mounts.size());
            h.assertTrue(unheld.isEmpty(),"every bulb in the yard hangs from a block, is on a wall or stands on a post: "+unheld);
            int dressed=0,props=0;
            // 0.4.201 (owner: "Try to clear the gap between vignette boundaries and doors"): the row the entry door opens onto has a
            // floor wherever the scene's ground runs up behind it.
            var gaps=new ArrayList<String>();
            for(var scene:LabyrinthPlace.values()){
                var level=HouseTestLevel.get(server,NovelRooms.dimension(scene));BlockPos base=LabyrinthPlaces.base(origin,scene);
                if(base==null||!level.isLoaded(base)||!(level.getBlockState(base.offset(0,0,1)).getBlock() instanceof DoorBlock))continue;
                for(int x=-LabyrinthPlaces.VESTIBULE_HALF_WIDTH;x<=LabyrinthPlaces.VESTIBULE_HALF_WIDTH;x++){
                    var row=base.offset(x,-1,0);var behind=base.offset(x,-1,-1);
                    if(level.getBlockState(row).isAir()&&(x==0||level.getBlockState(behind).isCollisionShapeFullBlock(level,behind)))gaps.add(scene.id()+"@"+x);
                }
            }
            h.assertTrue(gaps.isEmpty(),"every entry door opens onto a floor: "+gaps);
            for(var scene:LabyrinthPlace.values()){
                if(!VignetteArchitecture.applies(scene))continue;
                var level=HouseTestLevel.get(server,NovelRooms.dimension(scene));BlockPos base=LabyrinthPlaces.base(origin,scene);var bounds=scene.room();int count=0;
                for(var at:BlockPos.betweenClosed(base.offset(bounds.minX(),bounds.minY(),bounds.minZ()),base.offset(bounds.maxX(),bounds.maxY(),bounds.maxZ()))){
                    var s=level.getBlockState(at);if(s.is(HouseBlocks.SCENE_DETAIL.get())){
                        h.assertTrue(SceneDetailBlock.supported(level,at,s),scene.id()+" has no floating "+s.getValue(SceneDetailBlock.KIND));count++;
                    }else if(scene==LabyrinthPlace.MODEL_HOME&&s.is(HouseBlocks.TRACT_HOUSE.get()))count++; // 0.4.121: the tract house is furnished whole.
                }
                // 0.4.240 (owner: "random clutter decor in plains vignette"): the plain's only placed details were the survey rest, removed;
                // its note stand and its acacias and dunes are what it has. The Red Room is a copy of the reader's own.
                if(scene!=LabyrinthPlace.RED_ROOM&&scene!=LabyrinthPlace.PLAIN){h.assertTrue(count>=2,scene.id()+" has intentional, grounded ambient detail");dressed++;props+=count;}
                for(var door:scene.doors()){
                    var at=base.offset(door.rel());h.assertTrue(level.getBlockState(at).getBlock() instanceof DoorBlock,scene.id()+" retains its actual door");
                    boolean accessible=false;
                    for(var side:List.of(door.facing(),door.facing().getOpposite())){
                        var approach=at.relative(side,2);if(!bounds.isInside(approach.subtract(base)))continue;
                        var shape=level.getBlockState(approach).getCollisionShape(level,approach);if(shape.isEmpty()||shape.max(Direction.Axis.Y)<=.125)accessible=true;
                    }
                    h.assertTrue(accessible,scene.id()+" has a usable interior door approach");
                }
                if(scene!=LabyrinthPlace.RED_ROOM)export(level,base,scene);
            }
            // 0.4.226: the model home is built whole now, so the generic pass above no longer reaches it; its view is exported here (run 1390).
            export(HouseTestLevel.get(server,NovelRooms.dimension(LabyrinthPlace.MODEL_HOME)),LabyrinthPlaces.base(origin,LabyrinthPlace.MODEL_HOME),LabyrinthPlace.MODEL_HOME);
            var looseAndSteps=new ArrayList<String>();
            for(var scene:LabyrinthPlace.values())if(LiteraryRooms.isLiterary(scene)){var level=HouseTestLevel.get(server,NovelRooms.dimension(scene));var base=LabyrinthPlaces.base(origin,scene);h.assertTrue(UncannyRooms.isUncanny(scene)?level.getBlockState(base.offset(LiteraryRooms.source(scene))).is(UncannyRegistry.PROP.get()):scene==LabyrinthPlace.GHOSTS_SET||scene==LabyrinthPlace.WINCHESTER||scene==LabyrinthPlace.MAPPING_INTERIOR||scene==LabyrinthPlace.DEVILS_ROCK||scene==LabyrinthPlace.FAMILY_COPY||scene==LabyrinthPlace.OLD_CABIN||scene==LabyrinthPlace.ELK_CARCASSES||scene==LabyrinthPlace.LAKE_HOUSE||scene==LabyrinthPlace.BORRASCA||scene==LabyrinthPlace.MOVIE_NIGHT||scene==LabyrinthPlace.COSTUME_NIGHT||scene==LabyrinthPlace.WINTER_LAKE||scene==LabyrinthPlace.USHER||scene==LabyrinthPlace.PINEHOOK?level.getBlockEntity(base.offset(LiteraryRooms.source(scene))) instanceof LecternBlockEntity:(scene==LabyrinthPlace.ELK_LOT?RoadhouseBlock.is(level.getBlockState(base.offset(LiteraryRooms.source(scene))),RoadhouseBlock.Kind.REGISTER):scene==LabyrinthPlace.CHILD_ROOM?NurseryBlock.is(level.getBlockState(base.offset(LiteraryRooms.source(scene))),NurseryBlock.Kind.CARD):scene==LabyrinthPlace.THREE_FINGERS?CottageBlock.is(level.getBlockState(base.offset(LiteraryRooms.source(scene))),CottageBlock.Kind.POCKETBOOK):scene==LabyrinthPlace.MASQUE?MasqueBlock.is(level.getBlockState(base.offset(LiteraryRooms.source(scene))),MasqueBlock.Kind.INVITATION):scene==LabyrinthPlace.BLY_ROUTE?ManorBlock.is(level.getBlockState(base.offset(LiteraryRooms.source(scene))),ManorBlock.Kind.NOTE):scene==LabyrinthPlace.DARE_IN_THE_DARK?DareFittingBlock.is(level.getBlockState(base.offset(LiteraryRooms.source(scene))),DareFittingBlock.Kind.NOTE):scene==LabyrinthPlace.FEET_UP?FeetUpBlock.is(level.getBlockState(base.offset(LiteraryRooms.source(scene))),FeetUpBlock.Kind.RULES_PAGE):scene==LabyrinthPlace.WHISTLERS?LookoutBlock.is(level.getBlockState(base.offset(LiteraryRooms.source(scene))),LookoutBlock.Kind.BINDER):scene==LabyrinthPlace.REPLACEMENT?ReplacementBlock.is(level.getBlockState(base.offset(LiteraryRooms.source(scene))),ReplacementBlock.Kind.POSTER):scene==LabyrinthPlace.LAST_SWIMMER?SwimmerBlock.is(level.getBlockState(base.offset(LiteraryRooms.source(scene))),SwimmerBlock.Kind.CLIPBOARD):scene==LabyrinthPlace.PLACE_FOR_YOU?PlaceForYouBlock.is(level.getBlockState(base.offset(LiteraryRooms.source(scene))),PlaceForYouBlock.Kind.CARD):scene==LabyrinthPlace.SECOND_PERSON?SecondPersonBlock.is(level.getBlockState(base.offset(LiteraryRooms.source(scene))),SecondPersonBlock.Kind.BOOK):scene==LabyrinthPlace.DEER_ROAD?DeerRoadBlock.is(level.getBlockState(base.offset(LiteraryRooms.source(scene))),DeerRoadBlock.Kind.NOTICE):scene==LabyrinthPlace.STATE_ROUTE?StateRouteBlock.is(level.getBlockState(base.offset(LiteraryRooms.source(scene))),StateRouteBlock.Kind.MAILBOX):scene==LabyrinthPlace.MARSH_SUPPER?MarshBlock.is(level.getBlockState(base.offset(LiteraryRooms.source(scene))),MarshBlock.Kind.CARD):scene==LabyrinthPlace.THE_DRAWING?DrawingBlock.is(level.getBlockState(base.offset(LiteraryRooms.source(scene))),DrawingBlock.Kind.NOTICE):scene==LabyrinthPlace.CORNER_HOUSE?CornerBlock.is(level.getBlockState(base.offset(LiteraryRooms.source(scene))),CornerBlock.Kind.NOTEBOOK):scene==LabyrinthPlace.BLACK_CITY?CityBlock.is(level.getBlockState(base.offset(LiteraryRooms.source(scene))),CityBlock.Kind.LOGBOOK):scene==LabyrinthPlace.KEPT?KeptBlock.is(level.getBlockState(base.offset(LiteraryRooms.source(scene))),KeptBlock.Kind.PRINTER):scene==LabyrinthPlace.LAST_SEEN?io.github.knaitoe.theoldesthouse.labyrinth.LastSeenBlock.is(level.getBlockState(base.offset(LiteraryRooms.source(scene))),io.github.knaitoe.theoldesthouse.labyrinth.LastSeenBlock.Kind.CARD):scene==LabyrinthPlace.THE_LIST?io.github.knaitoe.theoldesthouse.labyrinth.TheListBlock.is(level.getBlockState(base.offset(LiteraryRooms.source(scene))),io.github.knaitoe.theoldesthouse.labyrinth.TheListBlock.Kind.KITCHEN):scene==LabyrinthPlace.FALLOW?io.github.knaitoe.theoldesthouse.labyrinth.FallowBlock.is(level.getBlockState(base.offset(LiteraryRooms.source(scene))),io.github.knaitoe.theoldesthouse.labyrinth.FallowBlock.Kind.NOTE):scene==LabyrinthPlace.NOT_YET?io.github.knaitoe.theoldesthouse.labyrinth.NotYetBlock.is(level.getBlockState(base.offset(LiteraryRooms.source(scene))),io.github.knaitoe.theoldesthouse.labyrinth.NotYetBlock.Kind.CHART):scene==LabyrinthPlace.HE_DID_IT?io.github.knaitoe.theoldesthouse.labyrinth.HeDidItBlock.is(level.getBlockState(base.offset(LiteraryRooms.source(scene))),io.github.knaitoe.theoldesthouse.labyrinth.HeDidItBlock.Kind.HALL_TABLE):scene==LabyrinthPlace.OFF_SEASON?io.github.knaitoe.theoldesthouse.labyrinth.OffSeasonBlock.is(level.getBlockState(base.offset(LiteraryRooms.source(scene))),io.github.knaitoe.theoldesthouse.labyrinth.OffSeasonBlock.Kind.HALL_TABLE):scene==LabyrinthPlace.COLD_ROOM?io.github.knaitoe.theoldesthouse.labyrinth.ColdBlock.is(level.getBlockState(base.offset(LiteraryRooms.source(scene))),io.github.knaitoe.theoldesthouse.labyrinth.ColdBlock.Kind.HALL_TABLE):scene==LabyrinthPlace.WAXWORKS?io.github.knaitoe.theoldesthouse.labyrinth.WaxBlock.is(level.getBlockState(base.offset(LiteraryRooms.source(scene))),io.github.knaitoe.theoldesthouse.labyrinth.WaxBlock.Kind.NOTICE):scene==LabyrinthPlace.LAST_ORDERS?RoadhouseBlock.is(level.getBlockState(base.offset(LiteraryRooms.source(scene))),RoadhouseBlock.Kind.CORKBOARD):scene==LabyrinthPlace.PELL_HOUSE?io.github.knaitoe.theoldesthouse.labyrinth.PellBlock.is(level.getBlockState(base.offset(LiteraryRooms.source(scene))),io.github.knaitoe.theoldesthouse.labyrinth.PellBlock.Kind.LETTERBOX):scene==LabyrinthPlace.ONES_INSIDE?io.github.knaitoe.theoldesthouse.labyrinth.LodgingBlock.is(level.getBlockState(base.offset(LiteraryRooms.source(scene))),io.github.knaitoe.theoldesthouse.labyrinth.LodgingBlock.Kind.HALL_TABLE):scene==LabyrinthPlace.LITTLE_LONGER?io.github.knaitoe.theoldesthouse.labyrinth.LongerBlock.is(level.getBlockState(base.offset(LiteraryRooms.source(scene))),io.github.knaitoe.theoldesthouse.labyrinth.LongerBlock.Kind.ORDER):scene==LabyrinthPlace.SLEEPING_KING?io.github.knaitoe.theoldesthouse.labyrinth.KingBlock.is(level.getBlockState(base.offset(LiteraryRooms.source(scene))),io.github.knaitoe.theoldesthouse.labyrinth.KingBlock.Kind.PROBLEM):scene==LabyrinthPlace.BIKE_NIGHT?io.github.knaitoe.theoldesthouse.labyrinth.CalderBlock.is(level.getBlockState(base.offset(LiteraryRooms.source(scene))),io.github.knaitoe.theoldesthouse.labyrinth.CalderBlock.Kind.NOTE):scene==LabyrinthPlace.TALL_GRASS?DeerRoadBlock.is(level.getBlockState(base.offset(LiteraryRooms.source(scene))),DeerRoadBlock.Kind.NOTICE):scene==LabyrinthPlace.GROWING_THINGS?GrowingBlock.is(level.getBlockState(base.offset(LiteraryRooms.source(scene))),GrowingBlock.Kind.NOTE):scene==LabyrinthPlace.LAST_CROSSING?CrossingBlock.is(level.getBlockState(base.offset(LiteraryRooms.source(scene))),CrossingBlock.Kind.SLATE):scene==LabyrinthPlace.PEOPLE_LIGHTS?level.getBlockState(base.offset(LiteraryRooms.source(scene))).isAir()&&io.github.knaitoe.theoldesthouse.labyrinth.PeopleLightsBlock.is(level.getBlockState(base.offset(PeopleLightsSite.TABLE)),io.github.knaitoe.theoldesthouse.labyrinth.PeopleLightsBlock.Kind.TABLE):scene==LabyrinthPlace.VACANT_POSSESSION?VacantBlock.is(level.getBlockState(base.offset(LiteraryRooms.source(scene))),VacantBlock.Kind.LIST):scene==LabyrinthPlace.POLYBIUS?PolybiusBlock.is(level.getBlockState(base.offset(LiteraryRooms.source(scene))),PolybiusBlock.Kind.NOTICE):scene==LabyrinthPlace.OWN_LIGHT?HorrorBlock.is(level.getBlockState(base.offset(LiteraryRooms.source(scene))),HorrorBlock.Kind.SCRATCH):scene==LabyrinthPlace.LINE?HorrorBlock.is(level.getBlockState(base.offset(LiteraryRooms.source(scene))),HorrorBlock.Kind.TAG):scene==LabyrinthPlace.STILLNESS?HorrorBlock.is(level.getBlockState(base.offset(LiteraryRooms.source(scene))),HorrorBlock.Kind.LOG):scene==LabyrinthPlace.STOREROOM?HorrorBlock.is(level.getBlockState(base.offset(LiteraryRooms.source(scene))),HorrorBlock.Kind.LIST):scene==LabyrinthPlace.CLOSING_HALL?HorrorBlock.is(level.getBlockState(base.offset(LiteraryRooms.source(scene))),HorrorBlock.Kind.DRAWING):scene==LabyrinthPlace.PITT?PittBlock.is(level.getBlockState(base.offset(LiteraryRooms.source(scene))),PittBlock.Kind.NOTE):scene==LabyrinthPlace.DEAD_AIR?DeadAirBlock.is(level.getBlockState(base.offset(LiteraryRooms.source(scene))),DeadAirBlock.Kind.PRINTOUTS):scene==LabyrinthPlace.LEFT_RIGHT?LeftRightBlock.is(level.getBlockState(base.offset(LiteraryRooms.source(scene))),LeftRightBlock.Kind.TTY):scene==LabyrinthPlace.POLAROID_TRAIL?PolaroidBlock.is(level.getBlockState(base.offset(LiteraryRooms.source(scene))),PolaroidBlock.Kind.TAG):scene==LabyrinthPlace.WORK_PRINT?WorkPrintBlock.is(level.getBlockState(base.offset(LiteraryRooms.source(scene))),WorkPrintBlock.Kind.CARD):scene==LabyrinthPlace.UNTIL_EVENING?io.github.knaitoe.theoldesthouse.labyrinth.LowryBlock.is(level.getBlockState(base.offset(LiteraryRooms.source(scene))),io.github.knaitoe.theoldesthouse.labyrinth.LowryBlock.Kind.PAPERS):scene==LabyrinthPlace.REPAIR_VISIT?io.github.knaitoe.theoldesthouse.labyrinth.RepairBlock.is(level.getBlockState(base.offset(LiteraryRooms.source(scene))),io.github.knaitoe.theoldesthouse.labyrinth.RepairBlock.Kind.DOORMAT):(scene==LabyrinthPlace.TETHER||scene==LabyrinthPlace.STARWARD)?io.github.knaitoe.theoldesthouse.labyrinth.TetherBlock.is(level.getBlockState(base.offset(LiteraryRooms.source(scene))),scene==LabyrinthPlace.TETHER?io.github.knaitoe.theoldesthouse.labyrinth.TetherBlock.Kind.CHECKLIST:io.github.knaitoe.theoldesthouse.labyrinth.TetherBlock.Kind.COURSE_CARD):scene==LabyrinthPlace.NIGHT_COLLECTION?io.github.knaitoe.theoldesthouse.labyrinth.CollectionBlock.is(level.getBlockState(base.offset(LiteraryRooms.source(scene))),io.github.knaitoe.theoldesthouse.labyrinth.CollectionBlock.Kind.CABLE_TIE_NOTICE):scene==LabyrinthPlace.OTHER_PLATFORM?io.github.knaitoe.theoldesthouse.labyrinth.PlatformBlock.is(level.getBlockState(base.offset(LiteraryRooms.source(scene))),io.github.knaitoe.theoldesthouse.labyrinth.PlatformBlock.Kind.NOTICE):scene==LabyrinthPlace.GOOD_NIGHT_OUT?ClubBlock.is(level.getBlockState(base.offset(LiteraryRooms.source(scene))),ClubBlock.Kind.CARD):scene==LabyrinthPlace.WHEEL?io.github.knaitoe.theoldesthouse.house.LifeStageBlock.is(level.getBlockState(base.offset(LiteraryRooms.source(scene))),io.github.knaitoe.theoldesthouse.house.LifeStageBlock.Kind.NOTEBOOK):level.getBlockState(base.offset(LiteraryRooms.source(scene))).is(HouseBlocks.VIGNETTE_DETAIL.get()))&&!SceneHuntReview.sourceBook(level,base,scene).isEmpty(),scene.id()+" has a native themed discovery surface and its preserved original");var entrance=base.offset(0,0,-3);h.assertTrue(level.noCollision(null,new AABB(entrance.getX()+.2,entrance.getY()+.01,entrance.getZ()+.2,entrance.getX()+.8,entrance.getY()+1.8,entrance.getZ()+.8)),scene.id()+" clears the actual entrance body");
                // 0.4.675 (owner: "A little longer vignette spawns players outside the house"): the body clears the doorway itself and every
                // step to there, not only the cell three in. A reader comes through the House's door into the cell at z 0; a wall there put
                // them back out into the vestibule. A door of the scene's own may stand in it.
                for(int z=0;z>=-2;z--){var cell=base.offset(0,0,z);boolean door=level.getBlockState(cell).getBlock() instanceof net.minecraft.world.level.block.DoorBlock;
                    if(!door&&!level.noCollision(null,new AABB(cell.getX()+.2,cell.getY()+.01,cell.getZ()+.2,cell.getX()+.8,cell.getY()+1.8,cell.getZ()+.8)))looseAndSteps.add(scene.id()+" doorway blocked at z "+z+": "+level.getBlockState(cell).getBlock().getName().getString()+" / "+level.getBlockState(cell.above()).getBlock().getName().getString());}if(scene!=LabyrinthPlace.FAMILY_COPY&&scene!=LabyrinthPlace.OLD_CABIN)export(level,base,scene);
                // 0.4.200: the family house has three floors; the scene's own view is the ground floor, and the other two have theirs.
                if(scene==LabyrinthPlace.FEET_UP){export(level,base,scene,"feet_up_upstairs");export(level,base,scene,"feet_up_attic");}
                // 0.4.202: the lookout's clearing is the scene's own view; its cab and the forest of towers have theirs.
                if(scene==LabyrinthPlace.WHISTLERS){export(level,base,scene,"whistlers_cab");export(level,base,scene,"whistlers_towers");}
                // 0.4.521: Bike night's town is the scene's own view; the cemetery's fold's far side (the expanse and the Hollow) has its own.
                if(scene==LabyrinthPlace.BIKE_NIGHT)export(level,base,scene,"bike_night_hollow");
                wallProps(level,base,scene,looseAndSteps);doorSteps(level,base,scene,looseAndSteps);}
            h.assertTrue(looseAndSteps.isEmpty(),"every scene sets its small things on something, has nothing to climb inside a doorway, and leaves its own doorway clear: "+looseAndSteps);
            for(var hazard:LabyrinthPlace.values())if(HazardVariety.added(hazard))export(interior,LabyrinthPlaces.base(origin,hazard),hazard);
            for(var connector:List.of(LabyrinthPlace.TENSION_ROOMS,LabyrinthPlace.YARD_DITCH,LabyrinthPlace.YARD_CLOTHESLINE,LabyrinthPlace.YARD_SURVEY,LabyrinthPlace.YARD_SURVEY_DEEP,LabyrinthPlace.YARD_FLOOD,LabyrinthPlace.YARD_REUNION,LabyrinthPlace.YARD_LONG_DRIVE,LabyrinthPlace.YARD_PORCH_TURN,LabyrinthPlace.YARD_JOISTS,LabyrinthPlace.YARD_STOCK,LabyrinthPlace.YARD_WINDBREAK,LabyrinthPlace.YARD_DITCH_FLOOD,LabyrinthPlace.YARD_STORM_FIELD,LabyrinthPlace.SPEAK_UP))export(HouseTestLevel.get(server,NovelRooms.dimension(connector)),LabyrinthPlaces.base(origin,connector),connector);
            for(var hall:HallwayVariants.PLACES)export(HouseTestLevel.get(server,NovelRooms.dimension(hall)),LabyrinthPlaces.base(origin,hall),hall);
            for(var yard:TruantYard.PLACES)export(HouseTestLevel.get(server,NovelRooms.dimension(yard)),LabyrinthPlaces.base(origin,yard),yard);
            Nightclub.build(interior,LabyrinthPlaces.base(origin,LabyrinthPlace.NIGHTCLUB));
            LabyrinthBuilder.registerDoors(LabyrinthData.get(server),LabyrinthPlace.NIGHTCLUB,LabyrinthPlaces.base(origin,LabyrinthPlace.NIGHTCLUB));
            export(interior,LabyrinthPlaces.base(origin,LabyrinthPlace.NIGHTCLUB),LabyrinthPlace.NIGHTCLUB);
            // Three Fingers (0.4.81): the cottage, its garden and the mill road.
            export(interior,LabyrinthPlaces.base(origin,LabyrinthPlace.THREE_FINGERS),LabyrinthPlace.THREE_FINGERS);
            export(HouseTestLevel.get(server,HouseDimensions.OUTSIDE),LabyrinthPlaces.base(origin,LabyrinthPlace.LAKE_HOUSE_EMPTY),LabyrinthPlace.LAKE_HOUSE_EMPTY);
            // The house at the bottom of the lake, in section through both storeys under the water.
            export(HouseTestLevel.get(server,HouseDimensions.OUTSIDE),LabyrinthPlaces.base(origin,LabyrinthPlace.LAKE_HOUSE),LabyrinthPlace.LAKE_HOUSE,"lake_house_cutaway");
            for(String view:List.of("borrasca_town","borrasca_treehouse","borrasca_refinery","borrasca_gully","borrasca_taking"))export(HouseTestLevel.get(server,HouseDimensions.OUTSIDE),LabyrinthPlaces.base(origin,LabyrinthPlace.BORRASCA),LabyrinthPlace.BORRASCA,view);
            elkStages(h,HouseTestLevel.get(server,HouseDimensions.OUTSIDE),LabyrinthPlaces.base(origin,LabyrinthPlace.ELK_CARCASSES));
            // The hotel (0.4.105) is built whole: its three floors, and the grounds with the rear wall they see.
            export(interior,LabyrinthPlaces.base(origin,LabyrinthPlace.HOTEL),LabyrinthPlace.HOTEL);
            // 0.4.201: Zampano's apartment court is built whole by ZampanoApartment, outside the generic dressing, and exports itself.
            export(HouseTestLevel.get(server,NovelRooms.dimension(LabyrinthPlace.KAREN_ROOM)),LabyrinthPlaces.base(origin,LabyrinthPlace.KAREN_ROOM),LabyrinthPlace.KAREN_ROOM);
            export(HouseTestLevel.get(server,NovelRooms.dimension(LabyrinthPlace.ZAMPANO_COURTYARD)),LabyrinthPlaces.base(origin,LabyrinthPlace.ZAMPANO_COURTYARD),LabyrinthPlace.ZAMPANO_COURTYARD);
            export(HouseTestLevel.get(server,HouseDimensions.OUTSIDE),LabyrinthPlaces.base(origin,LabyrinthPlace.HOTEL_GROUNDS),LabyrinthPlace.HOTEL_GROUNDS);
            // The barn well's farm (0.4.164) is built whole by BarnWell, outside the generic loop, so it is exported here too.
            export(HouseTestLevel.get(server,NovelRooms.dimension(LabyrinthPlace.BARN_WELL)),LabyrinthPlaces.base(origin,LabyrinthPlace.BARN_WELL),LabyrinthPlace.BARN_WELL);
            // The night ward (0.4.199) is built whole by NightWard, outside the generic loop: its door, its anchors and its view.
            var ward=LabyrinthPlaces.base(origin,LabyrinthPlace.HOSPITAL);
            h.assertTrue(interior.getBlockState(ward).getBlock() instanceof DoorBlock&&interior.getBlockState(ward.offset(0,0,-2)).getCollisionShape(interior,ward.offset(0,0,-2)).isEmpty(),"the ward keeps its door and a clear approach inside it");
            h.assertTrue(interior.getBlockState(ward.offset(0,0,-14)).is(NovelRegistry.PROP.get())&&interior.getBlockState(ward.offset(NovelRooms.BUTTON)).is(NovelRegistry.NIGHT_WARD_CALL_BUTTON.get())&&interior.getBlockState(ward.offset(NovelRooms.WARD_NOTE)).getValue(NightWardBlock.KIND)==NightWardBlock.Kind.TUBE_BASE&&interior.getBlockState(ward.offset(NovelRooms.WARD_NOTE).above()).getValue(NightWardBlock.KIND)==NightWardBlock.Kind.TUBE_STATION,"the incubator, the call button and the chart in its station stand where the night needs them");
            int drawn=0;for(var at:BlockPos.betweenClosed(ward.offset(-9,0,-23),ward.offset(9,1,0)))if(interior.getBlockState(at).is(NovelRegistry.NIGHT_WARD_CURTAIN.get()))drawn++;
            h.assertTrue(drawn>=40,"the bays have their curtains: "+drawn);
            export(interior,ward,LabyrinthPlace.HOSPITAL);
            export(interior,LabyrinthPlaces.base(origin,LabyrinthPlace.HOTEL),LabyrinthPlace.HOTEL,"hotel_upstairs");
            export(interior,LabyrinthPlaces.base(origin,LabyrinthPlace.HOTEL),LabyrinthPlace.HOTEL,"hotel_basement");
            export(interior,LabyrinthPlaces.base(origin,LabyrinthPlace.GHOSTS_SET),LabyrinthPlace.GHOSTS_SET,"ghosts_upstairs");
            export(interior,LabyrinthPlaces.base(origin,LabyrinthPlace.GHOSTS_SET),LabyrinthPlace.GHOSTS_SET,"ghosts_basement");
            export(interior,LabyrinthPlaces.base(origin,LabyrinthPlace.BLIND_STRETCH),LabyrinthPlace.BLIND_STRETCH,"blind_stretch");
            // The composed buildings from outside, roofs and all, without the woods' crowns in front of them.
            for(var scene:List.of(LabyrinthPlace.CAMP_BLOOD,LabyrinthPlace.MAPPING_INTERIOR,LabyrinthPlace.END_WORLD_CABIN,LabyrinthPlace.ELK_LOT,LabyrinthPlace.BARN_WELL,LabyrinthPlace.USHER,LabyrinthPlace.DEVILS_ROCK))
                export(HouseTestLevel.get(server,NovelRooms.dimension(scene)),LabyrinthPlaces.base(origin,scene),scene,scene.id()+"_exterior");
            literaryRoutes(h,interior,LabyrinthPlaces.base(origin,LabyrinthPlace.WINCHESTER));
            var newCamp=LabyrinthPlaces.base(origin,LabyrinthPlace.CAMP_BLOOD);var woods=HouseTestLevel.get(server,HouseDimensions.OUTSIDE);
            for(int x:new int[]{-20,20})for(int z:new int[]{-26,-57,-83})for(var at:BlockPos.betweenClosed(newCamp.offset(x-7,0,z-6),newCamp.offset(x+7,10,z+6)))h.assertTrue(!woods.getBlockState(at).is(Blocks.SPRUCE_LEAVES)&&!woods.getBlockState(at).is(Blocks.SPRUCE_LOG)&&!woods.getBlockState(at).is(HouseBlocks.FOREST_COVER.get()),"the camp's forest cannot grow through a furnished cabin or roof");
            // The hotel and its grounds (0.4.105) are built whole by HotelRooms, the barn well's farm (0.4.164) by BarnWell, the night ward (0.4.199) by NightWard and Zampano's apartment court and Karen's room (0.4.201) by ZampanoApartment and KarenRoom, outside the generic dressing.
            h.assertTrue(dressed==15&&props>=60,"all fifteen generically dressed scenes/camps receive supported detail (0.4.226: the model home and the copied Red Room are built whole; 0.4.240: the plain keeps no clutter): "+dressed+" / "+props);
            shellsAndEdges(h,server,origin,data);
            composition(h,server,origin,data);
            frontsAndInteriors(h,server,origin,data);
            var camp=LabyrinthPlaces.base(origin,LabyrinthPlace.EXPLORER_CAMP);var cache=(BarrelBlockEntity)interior.getBlockEntity(camp.offset(LabyrinthCampsite.CACHE));
            cache.clearContent();cache.setItem(7,new ItemStack(Items.DIAMOND,3));
            var mother=LabyrinthPlaces.base(origin,LabyrinthPlace.MOTHER_DEN);var beings=interior.getEntitiesOfClass(Entity.class,box(mother.offset(-11,-5,-26),mother.offset(11,15,1)));
            var ids=beings.stream().map(Entity::getUUID).collect(java.util.stream.Collectors.toSet());
            UUID observer=UUID.randomUUID();WitnessAccount.resolve(data,observer,WitnessAccount.Story.HARRIGAN,"remembered");
            var round=new CompoundTag();round.putInt("ArchitectureRound",137);data.setState(HideAndClap.ID,round);
            // A layout saved by an earlier version is not upgraded in place (0.4.199): the carve finds every place standing and adds nothing.
            data.setBuilt(23,origin);
            h.assertTrue(!LabyrinthBuilder.ensureBuilt(server),"an older layout schedules a carve");LabyrinthBuilder.finishGameTest(server);
            h.assertTrue(LabyrinthBuilder.isBuilt(server),"with every place standing the carve has nothing to add, and the layout is current");
            h.assertTrue(cache==interior.getBlockEntity(camp.offset(LabyrinthCampsite.CACHE))&&cache.getItem(0).isEmpty()&&cache.getItem(7).getCount()==3,"a emptied cache stays the same original inventory");
            h.assertTrue(ids.equals(interior.getEntitiesOfClass(Entity.class,box(mother.offset(-11,-5,-26),mother.offset(11,15,1))).stream().map(Entity::getUUID).collect(java.util.stream.Collectors.toSet())),"native den residents retain their original UUIDs");
            h.assertTrue(WitnessAccount.has(data,observer,WitnessAccount.Story.HARRIGAN)&&data.state(HideAndClap.ID).getInt("ArchitectureRound")==137,"personal evidence and active story state survive the architectural upgrade");
            BlockPos removed=camp.offset(4,1,-9);h.assertTrue(interior.getBlockState(removed).is(HouseBlocks.SCENE_DETAIL.get()),"the camp satchel stands on the original cache");
            interior.setBlock(removed,Blocks.AIR.defaultBlockState(),3);VignetteArchitecture.decorateOnce(interior,origin,LabyrinthPlace.EXPLORER_CAMP);
            h.assertTrue(interior.getBlockState(removed).isAir(),"a completed decoration checkpoint does not respawn removed props");
            // 0.4.199: the vignettes a native view is required for, derived from the places; the workflow checks each has an export and a rendered page.
            Files.writeString(Path.of("../build/architecture-proof/vignettes.txt"),java.util.Arrays.stream(LabyrinthPlace.values()).filter(p->p.isVignette()&&p!=LabyrinthPlace.RED_ROOM).map(LabyrinthPlace::id).collect(java.util.stream.Collectors.joining("\n"))+"\n");
            Files.writeString(Path.of("../build/architecture-proof/manifest.txt"),"Native generated scenes: "+dressed+"\nSupported ambient details: "+props+"\nOld inventories, actors, evidence and story state preserved.\n");
            h.succeed();
        }finally{
            for(var scene:LabyrinthPlace.values())if(VignetteArchitecture.applies(scene)||LiteraryRooms.isLiterary(scene)){
                var level=HouseTestLevel.get(server,NovelRooms.dimension(scene));var base=LabyrinthPlaces.base(origin,scene);var r=scene.room();
                for(var e:level.getEntitiesOfClass(Entity.class,box(base.offset(r.minX()-1,r.minY()-1,r.minZ()-1),base.offset(r.maxX()+1,r.maxY()+2,r.maxZ()+2))))e.discard();
            }
            server.overworld().getDataStorage().set("the_oldest_house",oldHouse);server.overworld().getDataStorage().set("the_oldest_house_labyrinth",oldData);server.overworld().getDataStorage().set("the_oldest_house_mother",oldMother);LabyrinthBuilder.clearAll();LabyrinthDoors.clearAll();
        }
    }
    public static void literaryRoutes(GameTestHelper h,ServerLevel level,BlockPos b){
        // 0.4.201: the Winchester's way up, every piece built as on a night: seven one-wide flights each half a block above the
        // last at its turn, the steps into the ceiling through the cut hatch, the joists and the window in the floor, the boards.
        for(var stage:WinchesterHouse.Stage.values())WinchesterHouse.build(level,b,stage);
        supportedBody(h,level,b,-28,WinchesterHouse.laneFloor(0),-18,"Winchester, behind the brass 13");
        for(int k=0;k<WinchesterHouse.LANES;k++)for(int z=-31;z<=-19;z++)supportedBody(h,level,b,WinchesterHouse.laneX(k),WinchesterHouse.laneFloor(k),z,"Winchester flight "+(k+1));
        for(int k=0;k<WinchesterHouse.LANES-1;k++){int z=k%2==0?-32:-18;supportedBody(h,level,b,WinchesterHouse.laneX(k),WinchesterHouse.laneFloor(k),z,"Winchester turn "+(k+1));
            for(int dx=1;dx<=2;dx++)supportedBody(h,level,b,WinchesterHouse.laneX(k)+dx,WinchesterHouse.laneFloor(k+1),z,"Winchester turn "+(k+1));}
        for(int i=0;i<4;i++)supportedBody(h,level,b,-16,4+i,-32-i,"Winchester steps into the ceiling");
        supportedBody(h,level,b,-15,7,-26,"Winchester room above the stair");supportedBody(h,level,b,-13,7,-26,"Winchester floored edge");
        for(int x=-12;x<=12;x++)supportedBody(h,level,b,x,7,-26,Math.abs(x)<=3?"Winchester window in the floor":"Winchester joist");
        supportedBody(h,level,b,13,7,-26,"Winchester floored edge by the door onto nothing");
        for(int x=15;x<=23;x++)supportedBody(h,level,b,x,7,-26,"Winchester boards over the court");
        for(int z=-58;z<=-27;z++)supportedBody(h,level,b,22,7,z,"Winchester boards across the court");
        for(int z=-68;z<=-60;z++)supportedBody(h,level,b,22,7,z,"Winchester last room");
        h.assertTrue(!level.getBlockState(b.offset(WinchesterHouse.ENDING)).isAir()&&level.getBlockState(b.offset(20,-1,-30)).is(Blocks.HAY_BLOCK),"the upper ledger on its desk, and hay under the court for whoever falls");
        for(var stage:WinchesterHouse.Stage.values())WinchesterHouse.unbuild(level,b,stage);
    }
    private static void supportedBody(GameTestHelper h,ServerLevel level,BlockPos b,int x,double feet,int z,String route){double xx=b.getX()+x,yy=b.getY()+feet,zz=b.getZ()+z;
        h.assertTrue(level.noCollision(null,new AABB(xx+.2,yy+.01,zz+.2,xx+.8,yy+1.8,zz+.8)),route+" clears a native player body at "+x+","+feet+","+z);
        h.assertTrue(!level.noCollision(null,new AABB(xx+.2,yy-.04,zz+.2,xx+.8,yy-.01,zz+.8)),route+" has an actual supporting tread at "+x+","+feet+","+z);
    }
    private static void frontsAndInteriors(GameTestHelper h,net.minecraft.server.MinecraftServer server,BlockPos origin,LabyrinthData data){
        for(var scene:List.of(LabyrinthPlace.GOATMAN,LabyrinthPlace.HOLLOWAY_CAMP))h.assertTrue(data.state(SceneExteriors.STATE).getBoolean(origin.asLong()+":"+scene.id()),scene.id()+" has a finite exterior checkpoint");
        var town=HouseTestLevel.get(server,HouseDimensions.OUTSIDE);var b=LabyrinthPlaces.base(origin,LabyrinthPlace.DROWNED_TOWN);
        int lamps=0;
        for(var e:ProofrockTown.streetlights(b).entrySet()){
            var state=town.getBlockState(e.getKey());h.assertTrue(state.equals(e.getValue()),"a fresh native streetlight stands at its authored address: "+e.getKey().subtract(b)+" actual="+state+" expected="+e.getValue());
            if(state.getValue(TownStreetlightBlock.KIND)==TownStreetlightBlock.Kind.HEAD){lamps++;boolean wet=state.getValue(TownStreetlightBlock.WATERLOGGED);h.assertTrue(state.getLightEmission(town,e.getKey())==(wet?9:15)&&(!wet||state.getFluidState().isSource()),"each fitted native lamp retains its original light level and underwater source");}
        }
        h.assertTrue(lamps==24,"all nineteen street lamps (0.4.77: none on the lane's lawn), the pier lamp and four submerged lamps have actual textured heads");
        // Proofrock (0.4.67): Main Street and the school's ring corridor are clear all the way round, the courtyard is living grass,
        // and the gym's folded bleachers leave a gap she fits under and a reader does not.
        for(var at:List.of(b.offset(0,0,-40),b.offset(-22,0,-65),b.offset(-39,0,-66),b.offset(-30,0,-56),b.offset(-30,0,-79)))h.assertTrue(town.noCollision(null,new AABB(at.getX()+.2,at.getY()+.01,at.getZ()+.2,at.getX()+.8,at.getY()+1.8,at.getZ()+.8)),"Proofrock retains a native player passage at "+at);
        h.assertTrue(town.getBlockState(b.offset(-30,-1,-63)).is(Blocks.GRASS_BLOCK)&&town.getBlockState(b.offset(-6,0,-61)).getBlock() instanceof DoorBlock,"the school courtyard is grass and the front doors are real doors");
        var gap=b.offset(-45,0,-46);
        h.assertTrue(town.getBlockState(gap.above()).is(DrownedTownRegistry.FIXTURE.get())&&!town.noCollision(null,new AABB(gap.getX()+.2,gap.getY()+.01,gap.getZ()+.2,gap.getX()+.8,gap.getY()+1.8,gap.getZ()+.8))
            &&town.noCollision(null,new AABB(gap.getX()+.11,gap.getY()+.01,gap.getZ()+.03,gap.getX()+.89,gap.getY()+.95,gap.getZ()+.97)),"the bleachers leave a gap only the witch fits under");
        var interior=HouseTestLevel.get(server);var trailer=LabyrinthPlaces.base(origin,LabyrinthPlace.GOATMAN);var hut=LabyrinthPlaces.base(origin,LabyrinthPlace.HOLLOWAY_CAMP);var archive=LabyrinthPlaces.base(origin,LabyrinthPlace.ZAMPANO_COURTYARD);
        var ridge=interior.getBlockState(trailer.offset(0,6,-65));
        h.assertTrue(ridge.is(io.github.knaitoe.theoldesthouse.labyrinth.RoomShell.TRAILER_ROOF.get())&&ridge.getValue(SlabBlock.TYPE)==net.minecraft.world.level.block.state.properties.SlabType.DOUBLE&&interior.getBlockState(trailer.offset(5,0,-51)).is(Blocks.IRON_BARS),"the trailer has a stepped metal roof and a physical tow frame");
        // 0.4.382: the trailer wears its own skin. Every wall block faces away from the trailer, the roof is its own sheet over the
        // whole, and the floor is linoleum; no vanilla terracotta, concrete, iron or smooth stone is left in its walls, roof or floor.
        int[] skin=new int[3];List<String> vanilla=new ArrayList<>();
        for(int x=-8;x<=8;x++)for(int z=-77;z<=-55;z++)for(int y=0;y<=7;y++){
            boolean wall=(Math.abs(x)==8||z==-77||z==-55)&&y>=1&&y<=5,roof=y>=6,floor=y==0&&Math.abs(x)<=7&&z>-77&&z<-55;
            if(!wall&&!roof&&!floor)continue;
            var at=trailer.offset(x,y,z);var state=interior.getBlockState(at);
            if(io.github.knaitoe.theoldesthouse.labyrinth.RoomShell.trailer(state))skin[wall?0:roof?1:2]++;
            if(state.getBlock() instanceof io.github.knaitoe.theoldesthouse.labyrinth.RoomShell.Skin){
                var out=state.getValue(io.github.knaitoe.theoldesthouse.labyrinth.RoomShell.Skin.FACING);
                h.assertTrue(Math.abs(x)==8?out==(x<0?Direction.WEST:Direction.EAST):out==(z==-77?Direction.NORTH:Direction.SOUTH),"the trailer's wall at "+x+","+y+","+z+" faces out, not "+out);
            }
            if(state.is(Blocks.WHITE_TERRACOTTA)||state.is(Blocks.LIGHT_GRAY_TERRACOTTA)||state.is(Blocks.CYAN_TERRACOTTA)||state.is(Blocks.IRON_BLOCK)
                    ||state.is(Blocks.LIGHT_GRAY_CONCRETE)||state.is(Blocks.WHITE_CONCRETE)||state.is(Blocks.SMOOTH_STONE_SLAB))vanilla.add(x+","+y+","+z+"="+state.getBlock());
        }
        h.assertTrue(skin[0]>300&&skin[1]==17*23&&skin[2]>150&&vanilla.isEmpty(),"the trailer wears its own walls, roof and floor (walls "+skin[0]+", roof "+skin[1]+", floor "+skin[2]+"; vanilla left "+vanilla.size()+(vanilla.isEmpty()?"":", first "+vanilla.getFirst())+")");
        h.assertTrue(interior.getBlockState(hut.offset(3,3,0)).is(Blocks.STRIPPED_SPRUCE_LOG)&&!interior.getBlockState(hut.offset(0,8,-5)).isAir(),"the dugout has a braced entry and an earth-covered roof");
        // 0.4.201: Zampano's court is one apartment building, built whole: galleries on posts down both wings, a hood over his
        // door, the upper storey's windows, and no exterior pass of its own.
        h.assertTrue(town.getBlockState(archive.offset(12,5,-10)).is(Blocks.SPRUCE_FENCE)&&town.getBlockState(archive.offset(-13,4,-10)).is(Blocks.SPRUCE_PLANKS)
            &&town.getBlockState(archive.offset(12,6,-12)).is(Blocks.STRIPPED_SPRUCE_LOG)&&town.getBlockState(archive.offset(0,3,-18)).is(Blocks.SPRUCE_SLAB)
            &&town.getBlockState(archive.offset(-4,9,-19)).is(Blocks.WHITE_STAINED_GLASS_PANE)&&!data.state(SceneExteriors.STATE).getBoolean(origin.asLong()+":"+LabyrinthPlace.ZAMPANO_COURTYARD.id()),"the apartment court has its galleries, his door's hood and the flats above, and no exterior pass");
    }
    /** 0.4.46: literary rooms and outdoor scenes are composed once, in place, and the generic pass's defects are gone. */
    private static void composition(GameTestHelper h,net.minecraft.server.MinecraftServer server,BlockPos origin,LabyrinthData data){
        var craft=data.state(SceneCraft.STATE);
        for(var scene:LabyrinthPlace.values())if(SceneCraft.applies(scene))h.assertTrue(craft.getBoolean(origin.asLong()+":"+scene.id()),scene.id()+" records its one-time composition");
        for(var scene:LabyrinthPlace.values()){
            if(!LiteraryRooms.isLiterary(scene))continue;
            // 0.4.826: a scene with an outside of its own is looked at for the line it has below, and for nothing else. It was passed over
            // here, and eleven such lines with it: the club's had been out of date since its floor was laid anew, and nothing said so.
            boolean out=NovelRooms.outside(scene);
            var level=HouseTestLevel.get(server,NovelRooms.dimension(scene));var b=LabyrinthPlaces.base(origin,scene);var r=scene.room();int rugs=0,squares=0;
            if(!out)for(var at:BlockPos.betweenClosed(b.offset(r.minX(),r.minY(),r.minZ()),b.offset(r.maxX(),r.maxY(),r.maxZ()))){
                var s=level.getBlockState(at);
                if(s.is(HouseBlocks.RUG_FLOOR.get())||NurseryBlock.is(s,NurseryBlock.Kind.RUG)||ManorBlock.is(s,ManorBlock.Kind.RUG))rugs++;
                if(scene!=LabyrinthPlace.MASQUE&&s.is(net.minecraft.tags.BlockTags.WOOL_CARPETS)&&!level.getBlockState(at.below()).is(Blocks.SCULK_SENSOR)){
                    boolean alone=true;for(int dx=-1;dx<=1;dx++)for(int dz=-1;dz<=1;dz++)if((dx!=0||dz!=0)&&level.getBlockState(at.offset(dx,0,dz)).is(s.getBlock()))alone=false;
                    if(alone)squares++;
                }
            }
            h.assertTrue(squares==0,scene.id()+" keeps no lattice of lone carpet squares: "+squares);
            if(UncannyRooms.isUncanny(scene))uncannyFloor(h,level,b,scene);
            else if(scene==LabyrinthPlace.GHOSTS_SET){int floors=0;for(var at:BlockPos.betweenClosed(b.offset(-19,-1,-45),b.offset(19,-1,-1))){var surface=level.getBlockState(at);if(surface.is(LiteraryRegistry.GHOST_SET.get())&&surface.getValue(GhostsSetBlock.KIND)==GhostsSetBlock.Kind.FLOOR)floors++;}h.assertTrue(floors>=100&&level.getBlockState(b.offset(GhostsSetRooms.TABLE)).is(LiteraryRegistry.GHOST_SET.get()),"the furnished filming home retains its laid native floor and continuous dining table");}
            // 0.4.173: a school corridor and a tiled bathroom lay no rug; their floor is the hall's tile and the bathmat before the glass.
            else if(scene==LabyrinthPlace.DARE_IN_THE_DARK)h.assertTrue(level.getBlockState(b.offset(0,-1,-13)).is(DareRegistry.material("hall_tile"))&&DareFittingBlock.is(level.getBlockState(b.offset(DareRooms.MAT)),DareFittingBlock.Kind.BATHMAT),"the third floor keeps its laid tile and the worn mat before the glass");
            // 0.4.200: the family house lays its own floors, which are lava; the rules lie on the hall table.
            else if(scene==LabyrinthPlace.FEET_UP)h.assertTrue(level.getBlockState(b.offset(0,-1,-3)).is(FeetUpRegistry.material("hall_tile"))&&FeetUpBlock.is(level.getBlockState(b.offset(FeetUpRooms.RULES)),FeetUpBlock.Kind.RULES_PAGE),"the family house keeps its hall tiles and the rules on the hall table");
            // 0.4.203: the video shop lays its own carpet tiles; the rental card lies on the counter, the tape's deck in the back room.
            else if(scene==LabyrinthPlace.WORK_PRINT)h.assertTrue(level.getBlockState(b.offset(0,-1,-3)).is(WorkPrintRegistry.material("carpet"))&&WorkPrintBlock.is(level.getBlockState(b.offset(WorkPrintShop.CARD)),WorkPrintBlock.Kind.CARD)&&WorkPrintBlock.is(level.getBlockState(b.offset(WorkPrintShop.CRT)),WorkPrintBlock.Kind.CRT)&&WorkPrintBlock.is(level.getBlockState(b.offset(WorkPrintShop.MARK)),WorkPrintBlock.Kind.MARK),"the video shop keeps its carpet, the card on the counter, the set in the back room and the mark on the set");
            // 0.4.209: the closing hall is the dark halls' bare ash, with Daisy's drawing on its floor.
            // 0.4.217: the arcade lays its own black carpet wall to wall; the clipping is on the board by the door, the black cabinet at the back.
            // 0.4.218: the street is asphalt and grass; the poster is on the pole, the crate shut in the open house.
            // 0.4.228: the flat keeps its boards, the list by the door, the dresser against the wall and the van at the kerb.
            // 0.4.257: Mara's house keeps lino in the kitchen and boards in the sitting room; the card is at the reader's place, their picture on the fridge, the mailbox at the gate, and the stair's top tread meets the landing.
            // 0.4.274: the flat above the launderette keeps carpet in the sitting room and lino in the kitchen, the book on its bookcase, the boxes, the phone on its table, the airing cupboard's tank, the street's paving and the bus stop's bench.
            else if(scene==LabyrinthPlace.SECOND_PERSON)h.assertTrue(level.getBlockState(b.offset(-4,SecondPersonSite.UP-1,-16)).is(SecondPersonRegistry.material("carpet"))&&level.getBlockState(b.offset(-4,SecondPersonSite.UP-1,-22)).is(SecondPersonRegistry.material("lino"))&&SecondPersonBlock.is(level.getBlockState(b.offset(SecondPersonSite.BOOK)),SecondPersonBlock.Kind.BOOK)&&SecondPersonBlock.is(level.getBlockState(b.offset(SecondPersonSite.SHELF_B)),SecondPersonBlock.Kind.SHELF)&&SecondPersonBlock.is(level.getBlockState(b.offset(SecondPersonSite.PHOTO_BOX)),SecondPersonBlock.Kind.BOX)&&SecondPersonBlock.is(level.getBlockState(b.offset(SecondPersonSite.PHONE)),SecondPersonBlock.Kind.PHONE)&&SecondPersonBlock.is(level.getBlockState(b.offset(SecondPersonSite.TANK)),SecondPersonBlock.Kind.TANK)&&level.getBlockState(b.offset(0,-1,-10)).is(SecondPersonRegistry.material("paving"))&&level.getBlockState(b.offset(SecondPersonSite.BENCH_BOOK)).is(net.minecraft.world.level.block.Blocks.SPRUCE_SLAB)&&level.getBlockState(b.offset(SecondPersonSite.FLAT_DOOR)).getBlock() instanceof net.minecraft.world.level.block.DoorBlock,"the flat keeps its carpet and lino, the book on its bookcase, the boxes, the phone, the airing cupboard's tank, the street's paving and the bus-stop bench");
            else if(scene==LabyrinthPlace.PLACE_FOR_YOU)h.assertTrue(level.getBlockState(b.offset(6,-1,-20)).is(PlaceForYouRegistry.material("lino"))&&level.getBlockState(b.offset(-6,-1,-16)).is(PlaceForYouRegistry.material("boards"))&&PlaceForYouBlock.is(level.getBlockState(b.offset(PlaceForYouSite.CARD)),PlaceForYouBlock.Kind.CARD)&&level.getBlockState(b.offset(PlaceForYouSite.FRIDGE.above())).is(HouseReadRegistry.FITTING.get())&&level.getBlockState(b.offset(PlaceForYouSite.MAILBOX)).is(HouseReadRegistry.FITTING.get())&&level.getBlockState(b.offset(1,4,-21)).getBlock() instanceof net.minecraft.world.level.block.StairBlock&&level.getBlockState(b.offset(1,4,-22)).is(PlaceForYouRegistry.material("boards")),"Mara's house keeps its kitchen lino and sitting-room boards, the card at the reader's place, the picture on the fridge, the mailbox at the gate and a stair that reaches the landing");
            else if(scene==LabyrinthPlace.PEOPLE_LIGHTS)h.assertTrue(level.getBlockState(b.offset(4,-1,-8)).is(PeopleLightsRegistry.material("boards"))&&level.getBlockState(b.offset(0,-1,-8)).is(PeopleLightsRegistry.material("tile_large"))&&PeopleLightsBlock.is(level.getBlockState(b.offset(PeopleLightsSite.NEWEL)),PeopleLightsBlock.Kind.NEWEL)&&PeopleLightsBlock.is(level.getBlockState(b.offset(0,PeopleLightsSite.LOFT,-12)),PeopleLightsBlock.Kind.RAILING)&&PeopleLightsSite.runnerLaid(level,b)&&!PeopleLightsSite.mirrorLowered(level,b)&&PeopleLightsBlock.is(level.getBlockState(b.offset(PeopleLightsSite.CASE_AT)),PeopleLightsBlock.Kind.CASE),"the house Stan built keeps its foyer tile and living-room boards, the newel post, the loft's rail, the runner laid, the mirror where he hung it and Mark's case upstairs");
            else if(scene==LabyrinthPlace.VACANT_POSSESSION)h.assertTrue(level.getBlockState(b.offset(0,-1,-10)).is(VacantRegistry.material("boards"))&&VacantBlock.is(level.getBlockState(b.offset(VacantSite.LIST)),VacantBlock.Kind.LIST)&&VacantBlock.is(level.getBlockState(b.offset(-2,0,-9)),VacantBlock.Kind.DRESSER)&&level.getBlockState(b.offset(12,VacantSite.GROUND-1,-7)).is(VacantRegistry.material("van_floor")),"the flat keeps its boards, the list by the door, the dresser and the van at the kerb");
            // 0.4.227: the pool lays deck tile round the water; the checklist is on the counter, the cover on its reel.
            else if(scene==LabyrinthPlace.LAST_SWIMMER)h.assertTrue(level.getBlockState(b.offset(-12,-1,-20)).is(SwimmerRegistry.material("deck"))&&SwimmerBlock.is(level.getBlockState(b.offset(SwimmerSite.CHECKLIST)),SwimmerBlock.Kind.CLIPBOARD)&&SwimmerBlock.is(level.getBlockState(b.offset(SwimmerSite.REEL_X,0,-20)),SwimmerBlock.Kind.REEL),"the pool keeps its deck, the checklist on the counter and the cover on its reel");
            else if(scene==LabyrinthPlace.REPLACEMENT)h.assertTrue(level.getBlockState(b.offset(0,-1,-20)).is(ReplacementRegistry.material("asphalt"))&&ReplacementBlock.is(level.getBlockState(b.offset(ReplacementSite.POSTER)),ReplacementBlock.Kind.POSTER)&&ReplacementBlock.is(level.getBlockState(b.offset(ReplacementSite.CRATE)),ReplacementBlock.Kind.CRATE),"the street keeps its asphalt, the poster on the pole and the crate in the open house");
            else if(scene==LabyrinthPlace.POLYBIUS)h.assertTrue(level.getBlockState(b.offset(0,-1,-10)).is(PolybiusRegistry.material("carpet"))&&PolybiusBlock.is(level.getBlockState(b.offset(PolybiusSite.NOTICE)),PolybiusBlock.Kind.NOTICE)&&PolybiusBlock.is(level.getBlockState(b.offset(PolybiusSite.CABINETS.get(PolybiusSite.BLACK))),PolybiusBlock.Kind.CABINET),"the arcade keeps its carpet, the notice board and the black cabinet");
            else if(scene==LabyrinthPlace.OWN_LIGHT)h.assertTrue(level.getBlockState(b.offset(-3,-1,-20)).is(DarkHallRegistry.material("floor")),"your own light lays no rug: an ash floor down both branches");
            else if(scene==LabyrinthPlace.LINE)h.assertTrue(level.getBlockState(b.offset(0,-1,-40)).is(DarkHallRegistry.material("floor")),"the line lays no rug: an ash floor in the dark");
            else if(scene==LabyrinthPlace.STILLNESS)h.assertTrue(level.getBlockState(b.offset(0,-1,-24)).is(DarkHallRegistry.material("floor")),"the stillness lays no rug: an ash floor, for the prints");
            else if(scene==LabyrinthPlace.STOREROOM)h.assertTrue(level.getBlockState(b.offset(0,-1,-26)).is(DarkHallRegistry.material("floor"))&&HorrorBlock.shelf(level.getBlockState(b.offset(3,0,-26))),"the storeroom lays no rug: an ash floor between steel shelves");
            else if(scene==LabyrinthPlace.CLOSING_HALL)h.assertTrue(level.getBlockState(b.offset(0,-1,-20)).is(DarkHallRegistry.material("floor"))&&HorrorBlock.is(level.getBlockState(b.offset(ClosingHallSite.DRAWING)),HorrorBlock.Kind.DRAWING),"the closing hall lays no rug, only its ash floor and the drawing");
            // 0.4.410: the machine lays no rug: grating down the corridor, a chequered floor under the hall's tables.
            else if(scene==LabyrinthPlace.KEPT)h.assertTrue(level.getBlockState(b.offset(0,-1,-10)).is(io.github.knaitoe.theoldesthouse.labyrinth.KeptRegistry.material("grating"))&&level.getBlockState(b.offset(0,-1,-80)).is(io.github.knaitoe.theoldesthouse.labyrinth.KeptRegistry.material("checker")),"the machine lays no rug, only its grating and the hall's chequered floor");
            // 0.4.416: the bar lays no rug: bare dark boards, swept, from the door to the board.
            // 0.4.827: the fan room has one bound carpet let into its boards, and no rug of the House's on it.
            else if(scene==LabyrinthPlace.ELK_FAN)h.assertTrue(level.getBlockState(b.offset(-4,-1,-22)).equals(ElkFanBlock.Carpet.at(-4,-22,-4,-22,4,-12))&&level.getBlockState(b.offset(0,-1,-17)).equals(ElkFanBlock.Carpet.at(0,-17,-4,-22,4,-12))&&level.getBlockState(b.offset(6,-1,-14)).equals(ElkFanRegistry.state("boards")),"the fan room keeps its one bound carpet on its boards");
            // 0.4.663: the machine's ward lays no rug of the House's: its own tile in the ward, the machine's grating in the passage.
            else if(scene==LabyrinthPlace.NOT_YET)h.assertTrue(level.getBlockState(b.offset(0,-1,-20)).is(io.github.knaitoe.theoldesthouse.labyrinth.NotYetRegistry.material("tile"))&&level.getBlockState(b.offset(0,-1,-2)).is(io.github.knaitoe.theoldesthouse.labyrinth.KeptRegistry.material("grating"))&&io.github.knaitoe.theoldesthouse.labyrinth.NotYetBlock.is(level.getBlockState(b.offset(io.github.knaitoe.theoldesthouse.labyrinth.NotYetSite.CHART)),io.github.knaitoe.theoldesthouse.labyrinth.NotYetBlock.Kind.CHART),"the machine's ward lays no rug: its own tile, the machine's grating in the passage, and the chart on the wall");
            // 0.4.667: the park lays no rug of the House's: its own paving on the path, the office's own floor inside the door.
            // 0.4.749: the waxworks lays no rug of the House's: the staff's linoleum in the corridor, parquet in the galleries.
            // 0.4.807: the row house lays no rug of the House's: boards in the front room, linoleum in the kitchen, carpet upstairs.
            // 0.4.810: the club lays no rug of the House's: its own parquet, and the dance floor's boards.
            else if(scene==LabyrinthPlace.GOOD_NIGHT_OUT)h.assertTrue(level.getBlockState(b.offset(0,-1,-12)).equals(ClubBlock.of(ClubBlock.Kind.FLOOR,Direction.NORTH,0,1))&&level.getBlockState(b.offset(0,-1,-18)).equals(ClubBlock.of(ClubBlock.Kind.FLOOR,Direction.NORTH,0,2)),"the club lays its own parquet and its dance floor, no rug of the House: "+level.getBlockState(b.offset(0,-1,-12))+" / "+level.getBlockState(b.offset(0,-1,-18)));
            else if(scene==LabyrinthPlace.NIGHT_COLLECTION)h.assertTrue(level.getBlockState(b.offset(0,-1,-8)).is(io.github.knaitoe.theoldesthouse.labyrinth.OrdinaryHallRegistry.collectionMaterial("paving"))&&level.getBlockState(b.offset(0,-1,-4)).is(io.github.knaitoe.theoldesthouse.labyrinth.OrdinaryHallRegistry.collectionMaterial("tarmac")),"the street lays its own pavement and road, no rug of the House");
            else if(scene==LabyrinthPlace.OTHER_PLATFORM)h.assertTrue(level.getBlockState(b.offset(0,-1,-3)).is(io.github.knaitoe.theoldesthouse.labyrinth.PlatformRegistry.material("floor"))&&level.getBlockState(b.offset(0,-1,-13)).is(io.github.knaitoe.theoldesthouse.labyrinth.PlatformRegistry.material("floor")),"the station lays its own platforms, no rug of the House's");
            else if(scene==LabyrinthPlace.REPAIR_VISIT)h.assertTrue(level.getBlockState(b.offset(-1,-1,-3)).is(io.github.knaitoe.theoldesthouse.labyrinth.OrdinaryHallRegistry.repairMaterial("boards"))&&level.getBlockState(b.offset(-2,-1,-11)).is(io.github.knaitoe.theoldesthouse.labyrinth.OrdinaryHallRegistry.repairMaterial("lino"))&&level.getBlockState(b.offset(-1,3,-3)).is(io.github.knaitoe.theoldesthouse.labyrinth.OrdinaryHallRegistry.repairMaterial("bedroom_floor")),"the row house lays its own boards, linoleum and carpet, no rug of the House's");
            // 0.4.819: the family house: boards in the hall, lino in the kitchen.
            else if(scene==LabyrinthPlace.HE_DID_IT)h.assertTrue(level.getBlockState(b.offset(0,-1,-3)).is(io.github.knaitoe.theoldesthouse.labyrinth.HeDidItRegistry.material("hall_boards"))&&level.getBlockState(b.offset(-5,-1,-4)).is(io.github.knaitoe.theoldesthouse.labyrinth.HeDidItRegistry.material("kitchen_lino")),"the family house's own boards and lino");
            // 0.4.814: the guesthouse lays no rug of the House's: lino in the hall, its own runner down the corridor.
            else if(scene==LabyrinthPlace.OFF_SEASON)h.assertTrue(level.getBlockState(b.offset(0,-1,-3)).is(io.github.knaitoe.theoldesthouse.labyrinth.OffSeasonRegistry.material("lino"))&&level.getBlockState(b.offset(0,-1,-8)).is(io.github.knaitoe.theoldesthouse.labyrinth.OffSeasonRegistry.material("runner")),"the guesthouse's own lino and runner");
            else if(scene==LabyrinthPlace.COLD_ROOM)h.assertTrue(level.getBlockState(b.offset(-1,-1,-2)).is(io.github.knaitoe.theoldesthouse.labyrinth.ColdRegistry.material("boards"))&&level.getBlockState(b.offset(-6,-1,-5)).is(io.github.knaitoe.theoldesthouse.labyrinth.ColdRegistry.material("lino")),"the cold room lays no rug, only the hall's boards and the kitchen's linoleum: "+level.getBlockState(b.offset(-1,-1,-2))+" and "+level.getBlockState(b.offset(-6,-1,-5)));
            else if(scene==LabyrinthPlace.WAXWORKS)h.assertTrue(level.getBlockState(b.offset(0,-1,-5)).is(io.github.knaitoe.theoldesthouse.labyrinth.WaxRegistry.material("lino"))&&level.getBlockState(b.offset(-6,-1,-30)).is(io.github.knaitoe.theoldesthouse.labyrinth.WaxRegistry.material("parquet")),"the waxworks lays no rug, only the staff's linoleum and the galleries' parquet: "+level.getBlockState(b.offset(0,-1,-5))+" and "+level.getBlockState(b.offset(-6,-1,-30)));
            else if(scene==LabyrinthPlace.LAST_SEEN)h.assertTrue(level.getBlockState(b.offset(-8,-1,-30)).is(io.github.knaitoe.theoldesthouse.labyrinth.LastSeenRegistry.material("paving"))&&level.getBlockState(b.offset(0,-1,-3)).is(io.github.knaitoe.theoldesthouse.labyrinth.LastSeenRegistry.material("floor")),"the park lays no rug, only its paving and the office's floor");
            // 0.4.672: the station lays no rug of the House's: its own linoleum in the store, the forecourt's concrete outside its door.
            // 0.4.699: Lamesa lays no rug of the House's: the kitchen's own lino inside the back door, South Ninth's caliche out front.
            else if(scene==LabyrinthPlace.THE_LIST)h.assertTrue(level.getBlockState(b.offset(-5,-1,-5)).is(io.github.knaitoe.theoldesthouse.labyrinth.TheListRegistry.material("lino"))&&level.getBlockState(b.offset(0,-1,-28)).is(io.github.knaitoe.theoldesthouse.labyrinth.TheListRegistry.material("caliche")),"Lamesa lays no rug, only the kitchen's lino and the street's caliche");
            else if(scene==LabyrinthPlace.FALLOW)h.assertTrue(level.getBlockState(b.offset(0,-1,-5)).is(io.github.knaitoe.theoldesthouse.labyrinth.FallowRegistry.material("lino"))&&level.getBlockState(b.offset(0,-1,-17)).is(io.github.knaitoe.theoldesthouse.labyrinth.FallowRegistry.material("apron")),"the station lays no rug, only its linoleum and the forecourt's concrete");
            else if(scene==LabyrinthPlace.LAST_ORDERS)h.assertTrue(level.getBlockState(b.offset(0,-1,-10)).is(net.minecraft.world.level.block.Blocks.DARK_OAK_PLANKS)&&level.getBlockState(b.offset(0,-1,-26)).is(net.minecraft.world.level.block.Blocks.DARK_OAK_PLANKS),"the bar lays no rug, only its bare boards");
            // 0.4.549: the lodging house lays no rug of the House's: its own small tiles in the hall and its own runner down the gallery.
            else if(scene==LabyrinthPlace.ONES_INSIDE)h.assertTrue(io.github.knaitoe.theoldesthouse.labyrinth.LodgingFloor.of(io.github.knaitoe.theoldesthouse.labyrinth.LodgingFloor.Pair.TILE).equals(level.getBlockState(b.offset(0,-1,-5)))
                &&io.github.knaitoe.theoldesthouse.labyrinth.LodgingFloor.of(io.github.knaitoe.theoldesthouse.labyrinth.LodgingFloor.Pair.RUNNER).equals(level.getBlockState(b.offset(0,io.github.knaitoe.theoldesthouse.labyrinth.LodgingSite.UPPER_SLAB,-5))),"the lodging house lays its own tiles in the hall and its own runner upstairs");
            // 0.4.621: the radio shop lays no rug of the House's: its own boards in the shop, its own boards in the flat, felt on the roof.
            else if(scene==LabyrinthPlace.LITTLE_LONGER)h.assertTrue(level.getBlockState(b.offset(0,-1,-12)).is(io.github.knaitoe.theoldesthouse.labyrinth.LongerRegistry.material("boards"))&&level.getBlockState(b.offset(-2,io.github.knaitoe.theoldesthouse.labyrinth.LongerSite.UP-1,-15)).is(io.github.knaitoe.theoldesthouse.labyrinth.LongerRegistry.material("flatboards"))&&level.getBlockState(b.offset(0,io.github.knaitoe.theoldesthouse.labyrinth.LongerSite.ROOF-1,-14)).is(io.github.knaitoe.theoldesthouse.labyrinth.LongerRegistry.material("felt")),"the radio shop lays its own boards in the shop and the flat and its felt on the roof, no rug of the House's");
            // 0.4.641: the drawing-room's own hearthrug before the fire, on its own boards.
            else if(scene==LabyrinthPlace.SLEEPING_KING)h.assertTrue(level.getBlockState(b.offset(0,-1,-5)).is(io.github.knaitoe.theoldesthouse.labyrinth.KingRegistry.material("floorboards"))&&io.github.knaitoe.theoldesthouse.labyrinth.KingBlock.is(level.getBlockState(b.offset(io.github.knaitoe.theoldesthouse.labyrinth.KingSite.RUG)),io.github.knaitoe.theoldesthouse.labyrinth.KingBlock.Kind.HEARTHRUG),"the drawing-room has its own boards and its own hearthrug");
            else if(!out&&scene!=LabyrinthPlace.WINCHESTER&&scene!=LabyrinthPlace.MASQUE)h.assertTrue(rugs>=9,scene.id()+" has a laid rug: "+rugs);
            if(out)continue;
            // The discovery paper and the ending can both be reached from the entrance.
            var reached=reachable(level,b,scene);
            for(var paper:List.of(LiteraryRooms.source(scene),LiteraryRooms.ending(scene))){
                boolean near=false;for(var d:Direction.values())near|=reached.contains(b.offset(paper).relative(d));
                h.assertTrue(near,scene.id()+" can be reached at "+paper);
            }
        }
        for(var scene:List.of(LabyrinthPlace.MINIATURES,LabyrinthPlace.USHER,LabyrinthPlace.CRIMSON_HALL,LabyrinthPlace.BLY_ROUTE,LabyrinthPlace.CONFESSION)){
            var level=HouseTestLevel.get(server,NovelRooms.dimension(scene));var b=LabyrinthPlaces.base(origin,scene);var r=scene.room();int hearths=0;
            for(var at:BlockPos.betweenClosed(b.offset(r.minX(),r.minY(),r.minZ()),b.offset(r.maxX(),r.maxY(),r.maxZ())))if(level.getBlockState(at).is(Blocks.CAMPFIRE))hearths++;
            h.assertTrue(hearths==1,scene.id()+" has one hearth: "+hearths);
        }
        // 0.4.77: all three wax cylinders can be reached on foot, the one on the north gallery included.
        {var hall=LabyrinthPlace.CRIMSON_HALL;var hallLevel=HouseTestLevel.get(server,NovelRooms.dimension(hall));var hallBase=LabyrinthPlaces.base(origin,hall);var hallRoom=hall.room();
            var stand=VignetteAudit.walkable(hallLevel,hallBase,hall,hallRoom.minX(),hallRoom.minY(),hallRoom.minZ(),hallRoom.maxX(),hallRoom.maxY(),hallRoom.maxZ());
            for(var cylinder:List.of(new BlockPos(-12,0,-35),new BlockPos(12,0,-35),new BlockPos(0,7,-39))){var centre=net.minecraft.world.phys.Vec3.atCenterOf(hallBase.offset(cylinder));
                h.assertTrue(stand.stream().anyMatch(cell->new net.minecraft.world.phys.Vec3(cell.getX()+.5,cell.getY()+1.62,cell.getZ()+.5).distanceTo(centre)<=4.5),"the crimson hall's cylinder at "+cylinder.toShortString()+" can be reached on foot");}
            h.assertTrue(CrimsonGallery.built(data,hallBase),"a new hall records its gallery as already sound");}
        var hill=LabyrinthPlaces.base(origin,LabyrinthPlace.HILL_NURSERY);var interior=HouseTestLevel.get(server);
        h.assertTrue(interior.getBlockState(hill.offset(LiteraryRooms.ending(LabyrinthPlace.HILL_NURSERY))).is(LiteraryRegistry.PROP.get())&&interior.getBlockState(hill.offset(8,1,-36)).isAir(),"the nursery's ending ledger stands in the cellar, not on its roof");
        // Outdoors: mixed woods instead of planted rows, nothing growing out of the lakes, banks without battlements.
        var outside=HouseTestLevel.get(server,HouseDimensions.OUTSIDE);
        var camp=LabyrinthPlaces.base(origin,LabyrinthPlace.CAMP_BLOOD);var cr=LabyrinthPlace.CAMP_BLOOD.room();var kinds=new HashMap<Block,Integer>();
        for(var at:BlockPos.betweenClosed(camp.offset(cr.minX(),0,cr.minZ()),camp.offset(cr.maxX(),0,cr.maxZ()))){var s=outside.getBlockState(at);if(s.is(net.minecraft.tags.BlockTags.LOGS)&&!outside.getBlockState(at.below()).is(net.minecraft.tags.BlockTags.LOGS))kinds.merge(s.getBlock(),1,Integer::sum);}
        h.assertTrue(kinds.getOrDefault(Blocks.OAK_LOG,0)>=3&&kinds.getOrDefault(Blocks.BIRCH_LOG,0)>=3&&kinds.getOrDefault(Blocks.SPRUCE_LOG,0)>=3,"the camp stands in a mixed wood: "+kinds);
        // The barn is open to a gambrel's rafters, with no flat birch lid left over it.
        var barnBase=LabyrinthPlaces.base(origin,LabyrinthPlace.BARN_WELL);int lid=0;
        for(int x=5;x<=15;x++)for(int z=-34;z<=-17;z++)if(outside.getBlockState(barnBase.offset(x,7,z)).is(Blocks.BIRCH_PLANKS))lid++;
        h.assertTrue(lid==0&&outside.getBlockState(barnBase.offset(10,8,-25)).is(Blocks.DARK_OAK_LOG),"the barn has a gambrel ridge and no flat lid: "+lid+" lid blocks, ridge "+outside.getBlockState(barnBase.offset(10,8,-25)));
        for(var scene:List.of(LabyrinthPlace.COSTUME_NIGHT,LabyrinthPlace.MOVIE_NIGHT,LabyrinthPlace.WINTER_LAKE,LabyrinthPlace.END_WORLD_CABIN)){
            var b=LabyrinthPlaces.base(origin,scene);var r=scene.room();int afloat=0;
            for(var at:BlockPos.betweenClosed(b.offset(r.minX(),0,r.minZ()),b.offset(r.maxX(),0,r.maxZ()))){var below=outside.getBlockState(at.below());if(outside.getBlockState(at).is(net.minecraft.tags.BlockTags.LOGS)&&(below.is(Blocks.WATER)||below.is(Blocks.ICE)))afloat++;}
            h.assertTrue(afloat==0,scene.id()+" grows no tree out of its lake: "+afloat);
        }
        var shallows=LabyrinthPlaces.base(origin,LabyrinthPlace.SHALLOWS);var sr=LabyrinthPlace.SHALLOWS.room();int steps=0,runs=0,previous=Integer.MIN_VALUE;
        for(int z=sr.minZ()+4;z<=-6;z++){
            // 0.4.280: the Idaho bank's top is needles, moss, grass or granite; trunks and boughs are not ground.
            int top=Integer.MIN_VALUE;for(int y=8;y>=-3;y--){var at=shallows.offset(sr.minX(),y,z);var s=outside.getBlockState(at);
                if(s.isCollisionShapeFullBlock(outside,at)&&!s.is(net.minecraft.tags.BlockTags.LOGS)&&!s.is(net.minecraft.tags.BlockTags.LEAVES)){top=y;break;}}
            if(top==Integer.MIN_VALUE){previous=Integer.MIN_VALUE;continue;}
            if(previous!=Integer.MIN_VALUE){runs++;if(top!=previous)steps++;}
            previous=top;
        }
        h.assertTrue(runs>=8&&steps*2<runs,"the shallows bank rises smoothly rather than in a checkerboard: "+steps+"/"+runs);
        // A completed composition is never restaged.
        var miniatures=LabyrinthPlaces.base(origin,LabyrinthPlace.MINIATURES);var mr=LabyrinthPlace.MINIATURES.room();BlockPos grate=null;
        for(var at:BlockPos.betweenClosed(miniatures.offset(mr.minX(),mr.minY(),mr.minZ()),miniatures.offset(mr.maxX(),mr.maxY(),mr.maxZ())))if(interior.getBlockState(at).is(Blocks.CAMPFIRE))grate=at.immutable();
        h.assertTrue(grate!=null,"the workshop has its hearth");
        interior.setBlock(grate,Blocks.AIR.defaultBlockState(),2);SceneCraft.craftOnce(interior,origin,LabyrinthPlace.MINIATURES);
        h.assertTrue(interior.getBlockState(grate).isAir(),"a completed composition does not rebuild what was taken away");
    }

    /** The six authored uncanny spaces have their own flooring, including tile and concrete rather than parlor rugs. */
    private static void uncannyFloor(GameTestHelper h,net.minecraft.server.level.ServerLevel level,BlockPos b,LabyrinthPlace scene){
        h.assertTrue(level.noCollision(null,new AABB(b.getX()+.2,b.getY()+.01,b.getZ()-.8,b.getX()+.8,b.getY()+1.81,b.getZ()+.8)),scene.id()+" connects its return doorway through the actual front wall");
        h.assertTrue(level.getBlockState(b.offset(0,-1,0)).isCollisionShapeFullBlock(level,b.offset(0,-1,0)),scene.id()+" supports the body crossing its return threshold");
        BlockPos start=switch(scene){
            case PAINTED_INTERIOR->new BlockPos(-1,-1,-22);
            case SECOND_WAITRESS->new BlockPos(-1,-1,-16);
            case TUNNEL_PERIPHERY->new BlockPos(-1,-1,-34);
            case MISSING_SLEEP->new BlockPos(-1,4,-20);
            case LAYERED_MAN->new BlockPos(-1,-6,-16);
            case MOTION_LIGHT->new BlockPos(-1,-1,-7);
            default->throw new IllegalArgumentException(scene.id());
        };
        for(var rel:BlockPos.betweenClosed(start,start.offset(2,0,2))){
            Block expected=switch(scene){
                case PAINTED_INTERIOR,MOTION_LIGHT->Blocks.DARK_OAK_PLANKS;
                case SECOND_WAITRESS->UncannyRegistry.material("diner_tile");
                case TUNNEL_PERIPHERY->Blocks.SMOOTH_STONE;
                case LAYERED_MAN->UncannyRegistry.material("cellar_floor");
                case MISSING_SLEEP->UncannyRegistry.material("home_floor");
                default->throw new IllegalArgumentException(scene.id());
            };
            var at=b.offset(rel);var floor=level.getBlockState(at);
            // Under whatever stands on legs a woven rug goes on in the floor itself.
            boolean rug=floor.is(WovenRugs.FLOOR.get())&&!level.getBlockState(at.above()).isAir()&&!level.getBlockState(at.above()).is(WovenRugs.RUG.get());
            h.assertTrue((floor.is(expected)||rug)&&floor.isCollisionShapeFullBlock(level,at),scene.id()+" retains its continuous, supporting authored floor at "+rel+": "+floor);
        }
        if(scene==LabyrinthPlace.MISSING_SLEEP)h.assertTrue(level.getBlockState(b.offset(0,-1,-20)).is(HouseBlocks.RUG_FLOOR.get())&&level.getBlockState(b.offset(4,-1,-20)).is(Blocks.SPRUCE_PLANKS),"the bedroom keeps a supported ground floor beneath its real upper hallway, with its rug let into the boards");
        if(scene==LabyrinthPlace.MOTION_LIGHT)h.assertTrue(level.getBlockState(b.offset(0,-1,-20)).is(Blocks.GRAVEL),"the foyer gives way to the actual gravel floodlight courtyard");
    }
    /** Open space connected to a scene's doorways, through its doors. */
    private static Set<BlockPos> reachable(net.minecraft.server.level.ServerLevel level,BlockPos b,LabyrinthPlace scene){
        var r=scene.room();var seen=new HashSet<BlockPos>();var todo=new ArrayDeque<BlockPos>();
        for(var door:scene.doors())for(int up=0;up<=1;up++){var inward=LabyrinthData.RETURN.equals(door.destination())?door.facing().getOpposite():door.facing();var start=b.offset(door.rel()).relative(inward).above(up);if(r.isInside(start.subtract(b))&&seen.add(start))todo.add(start);}
        while(!todo.isEmpty()){
            var at=todo.poll();
            for(var d:Direction.values()){
                var next=at.relative(d);if(!r.isInside(next.subtract(b))||seen.contains(next))continue;
                var s=level.getBlockState(next);
                // Doors and removable entrance boards open; hatches open and ladders are climbed.
                boolean boards=s.is(UncannyRegistry.PROP.get())&&s.getValue(UncannyPropBlock.KIND)==UncannyPropBlock.Kind.SUN_BOARD;
                if(!s.getCollisionShape(level,next).isEmpty()&&!boards&&!(s.getBlock() instanceof DoorBlock)&&!(s.getBlock() instanceof TrapDoorBlock)&&!(s.getBlock() instanceof LadderBlock))continue;
                seen.add(next);todo.add(next);
            }
        }
        return seen;
    }

    /** 0.4.28: indoor shells read as built rooms, and the outdoor scenes end in land, not invisible walls. */
    private static void shellsAndEdges(GameTestHelper h,net.minecraft.server.MinecraftServer server,BlockPos origin,LabyrinthData data){
        var shells=data.state(SceneShells.STATE);
        for(var scene:LabyrinthPlace.values())if(SceneShells.shapes(scene))
            h.assertTrue(shells.getBoolean(origin.asLong()+":"+scene.id()),scene.id()+" records its one-time shell pass");
        // Fireplaces: a grate set back into the wall, inside a brick or stone surround.
        for(var scene:List.of(LabyrinthPlace.FLOORBOARDS,LabyrinthPlace.HARRIGAN)){
            var level=HouseTestLevel.get(server,NovelRooms.dimension(scene));var b=LabyrinthPlaces.base(origin,scene);var r=scene.room();int grates=0;
            for(var at:BlockPos.betweenClosed(b.offset(r.minX()-3,r.minY(),r.minZ()-3),b.offset(r.maxX()+3,r.maxY(),r.maxZ())))if(level.getBlockState(at).is(Blocks.CAMPFIRE))grates++;
            h.assertTrue(grates==1,scene.id()+" has exactly one fireplace: "+grates);
        }
        // Windows: glass set back behind the wall plane, so each opening has a real reveal.
        for(var scene:List.of(LabyrinthPlace.HIDE_AND_CLAP,LabyrinthPlace.KAREN_ROOM,LabyrinthPlace.HOSPITAL,LabyrinthPlace.WHALE)){
            var level=HouseTestLevel.get(server,NovelRooms.dimension(scene));var b=LabyrinthPlaces.base(origin,scene);var r=scene==LabyrinthPlace.WHALE?WhaleInstitute.INTERIOR:SceneShells.interior(scene);int panes=0;
            for(var at:BlockPos.betweenClosed(b.offset(r.minX()-3,r.minY(),r.minZ()-3),b.offset(r.maxX()+3,r.maxY(),r.maxZ()))){
                var rel=at.subtract(b);boolean outside=rel.getX()<r.minX()-1||rel.getX()>r.maxX()+1||rel.getZ()<r.minZ()-1;
                var st=level.getBlockState(at);if(outside&&(st.is(Blocks.GLASS_PANE)||st.getBlock() instanceof StainedGlassPaneBlock||scene==LabyrinthPlace.WHALE&&st.is(NovelRegistry.WARD_GLASS.get())||scene==LabyrinthPlace.HOSPITAL&&st.is(NovelRegistry.NIGHT_WARD_GLASS.get())))panes++;
            }
            h.assertTrue(panes>=2,scene.id()+" has recessed windows: "+panes);
        }
        // Framing and beams in the study.
        var study=HouseTestLevel.get(server);var hb=LabyrinthPlaces.base(origin,LabyrinthPlace.HARRIGAN);int posts=0,beams=0,plaster=0;
        for(var at:BlockPos.betweenClosed(hb.offset(-8,0,-25),hb.offset(8,6,1))){
            var st=study.getBlockState(at);
            if(st.is(Blocks.STRIPPED_DARK_OAK_LOG))posts++;if(st.is(Blocks.DARK_OAK_LOG))beams++;if(st.is(Blocks.GREEN_TERRACOTTA))plaster++;
        }
        h.assertTrue(posts>=10&&beams>=10&&plaster>=20,"the study is framed, beamed and plastered: "+posts+"/"+beams+"/"+plaster);
        // Outdoor edges: no invisible walls remain around the plain or the courtyard (the way out's own case checks it, 0.4.201).
        var outside=HouseTestLevel.get(server,HouseDimensions.OUTSIDE);
        for(var scene:List.of(LabyrinthPlace.PLAIN,LabyrinthPlace.ZAMPANO_COURTYARD)){
            var b=LabyrinthPlaces.base(origin,scene);int barriers=0;
            for(var at:BlockPos.betweenClosed(b.offset(-31,0,-66),b.offset(31,17,1)))if(outside.getBlockState(at).is(Blocks.BARRIER))barriers++;
            h.assertTrue(barriers==0,scene.id()+" keeps no invisible wall: "+barriers);
        }
        // The plain's dunes rise in steps of two or more from its walkable core: they can be seen, not climbed.
        // The core's scattered slabs are half steps over its own ground, not a rise.
        var plain=LabyrinthPlaces.base(origin,LabyrinthPlace.PLAIN);
        for(int z=-62;z<=-2;z+=4)for(int side:new int[]{-1,1}){
            int previous=-1;
            for(int x=Landscapes.PLAIN_HALF_WIDTH;x<=Landscapes.PLAIN_HALF_WIDTH+14;x++){
                int top=-9;for(int y=14;y>=-3;y--){var st=outside.getBlockState(plain.offset(side*x,y,z));if(!st.isAir()&&!st.is(Blocks.DEAD_BUSH)&&!(st.getBlock() instanceof SlabBlock)){top=y;break;}}
                h.assertTrue(top-previous!=1,"no one-block step climbs the dune at x="+side*x+" z="+z+" ("+previous+" -> "+top+")");
                previous=top;
            }
        }
        // The barn's bank carries a wood, not a flat curtain of leaves. A curtain is one flat top over every column; a wood has open sky between crowns of different heights.
        var barn=LabyrinthPlaces.base(origin,LabyrinthPlace.BARN_WELL);int cells=0,open=0;var tops=new java.util.HashMap<Integer,Integer>();
        for(int x=-23;x<=23;x++)for(int z=-45;z<=4;z++)if(Landscapes.barnEdge(x,z)>=4){
            cells++;int top=Integer.MIN_VALUE;
            for(int y=24;y>=-3;y--)if(outside.getBlockState(barn.offset(x,y,z)).getBlock() instanceof LeavesBlock){top=y;break;}
            if(top==Integer.MIN_VALUE)open++;else tops.merge(top,1,Integer::sum);
        }
        int crowned=cells-open,flattest=tops.values().stream().max(Integer::compare).orElse(0);
        h.assertTrue(open*7>=cells&&flattest*3<crowned&&tops.size()>=5,"the bank's skyline is broken by separate crowns: open "+open+"/"+cells+", commonest top "+flattest+"/"+crowned+", "+tops.size()+" heights");
        // Anyone the plain has seen inside it is returned from beyond its edge.
        var walker=h.makeMockServerPlayerInLevel();
        try{
            walker.gameMode.changeGameModeForPlayer(net.minecraft.world.level.GameType.SURVIVAL);
            // The guard reads coordinates only, so the walker stays in its own level and no arrival handler moves it.
            walker.teleportTo(plain.getX()+.5,plain.getY(),plain.getZ()-20.5);OutdoorBounds.remember(walker);
            var inside=walker.position();walker.teleportTo(plain.getX()+40.5,plain.getY()+12,plain.getZ()-20.5);
            boolean returned=OutdoorBounds.check(walker,origin);
            h.assertTrue(returned&&walker.position().distanceTo(inside)<1.0E-3,"crossing the dunes returns the explorer to where they stood: "+returned+" at "+walker.position().subtract(net.minecraft.world.phys.Vec3.atLowerCornerOf(plain))+", stood at "+inside.subtract(net.minecraft.world.phys.Vec3.atLowerCornerOf(plain)));
            h.assertTrue(!OutdoorBounds.check(walker,origin),"inside the plain nothing moves them");
        }finally{server.getPlayerList().remove(walker);}
    }

    /** 0.4.50: the elk scene is two stages: an enclosed yacht afloat, then woods, a stream and an actual cave under a knoll. */
    private static void elkStages(GameTestHelper h,net.minecraft.server.level.ServerLevel l,BlockPos b)throws Exception{
        h.assertTrue(l.getBlockState(b.offset(9,1,-10)).is(LiteraryRegistry.YACHT_PORTHOLE.get())&&l.getBlockState(b.offset(0,-1,-3)).is(LiteraryRegistry.YACHT_CARPET.get()),"the reader arrives in a yacht cabin with portholes");
        h.assertTrue(l.getBlockState(b.offset(0,-1,-50)).is(Blocks.WATER)&&l.getBlockState(b.offset(14,-1,-10)).is(Blocks.WATER),"the yacht stands in the lake, not on land");
        for(int x=-9;x<=9;x++)for(int y=-1;y<=3;y++)h.assertTrue(!l.getBlockState(b.offset(x,y,0)).is(Blocks.WATER),"no lake water inside the hull at "+x+","+y);
        var door=b.offset(ElkCarcassMap.SERVICE_DOOR);h.assertTrue(l.getBlockState(door).getBlock() instanceof DoorBlock,"the crew's gate is a real door, the scene's way on");
        h.assertTrue(l.getBlockState(b.offset(LiteraryRooms.ending(LabyrinthPlace.ELK_CARCASSES))).is(LiteraryRegistry.PROP.get()),"the ending ledger waits at the gate");
        for(int x=ElkCarcassMap.HOLLOW_X0;x<=ElkCarcassMap.HOLLOW_X1;x++)for(int z=ElkCarcassMap.HOLLOW_Z0;z<=ElkCarcassMap.HOLLOW_Z1;z++){
            var cell=b.offset(x,ElkCarcassMap.CAVE_Y,z);var roof=cell.above();
            h.assertTrue(l.getBlockState(cell).isAir()&&l.getBlockState(roof).is(LiteraryRegistry.PROP.get())&&l.getBlockState(roof).getValue(LiteraryPropBlock.KIND)==LiteraryPropBlock.Kind.CARCASS,"the hollow is one high under the carcasses at "+x+","+z);
        }
        int crew=0,carcasses=0;for(var at:BlockPos.betweenClosed(b.offset(-30,ElkCarcassMap.CAVE_Y,-196),b.offset(-12,ElkCarcassMap.CAVE_Y+4,-182))){var s=l.getBlockState(at);if(!s.is(LiteraryRegistry.PROP.get()))continue;if(s.getValue(LiteraryPropBlock.KIND)==LiteraryPropBlock.Kind.CREW_BODY)crew++;if(s.getValue(LiteraryPropBlock.KIND)==LiteraryPropBlock.Kind.CARCASS)carcasses++;}
        h.assertTrue(crew>=3&&carcasses>=30,"the cave holds the crew among the carcasses: "+crew+" / "+carcasses);
        var chamber=b.offset(ElkCarcassMap.CHAMBER);int roofed=0;for(int dx=-6;dx<=6;dx+=3)for(int dz=-3;dz<=3;dz+=3){var top=chamber.offset(dx,0,dz);while((l.getBlockState(top).isAir()||l.getBlockState(top).is(LiteraryRegistry.PROP.get())||l.getBlockState(top).is(Blocks.HANGING_ROOTS)||l.getBlockState(top).is(Blocks.POINTED_DRIPSTONE))&&top.getY()<b.getY()+20)top=top.above();if(l.getBlockState(top).isCollisionShapeFullBlock(l,top)&&top.getY()<b.getY()+18)roofed++;}
        h.assertTrue(roofed>=13,"the chamber is an actual cave under rock: "+roofed);
        h.assertTrue(Math.abs(ElkCarcassMap.MOUTH.getX())>=8&&ElkCarcassMap.MOUTH.getZ()<-150&&!ElkCarcassMap.wooded(ElkCarcassMap.MOUTH.getX()-8,ElkCarcassMap.MOUTH.getZ()-8),"the cave is off-centre on the outer edge of the western wood");
        int water=0;for(int z=-240;z<=-80;z+=8){double t=ElkCarcassMap.along(0,z);for(int x=-40;x<=60;x++)if(ElkCarcassMap.stream(x,z)&&l.getBlockState(b.offset(x,ElkCarcassMap.streamLevel(ElkCarcassMap.along(x,z)),z)).is(Blocks.WATER)){water++;break;}}
        h.assertTrue(water>=18,"a stream runs the length of the valley: "+water);
        // 0.4.120: the mouth is walked into from the trail, a block at a time; nothing to climb, nothing to break.
        // Down the trail's own line, a step at a time, to the open cell before the passage roof.
        int px=2,pz=-167,ground=elkGround(l,b,px,pz);
        for(int[] to:new int[][]{{-6,-174},{-10,-178}})while(px!=to[0]||pz!=to[1]){
            if(Math.abs(to[0]-px)>=Math.abs(to[1]-pz))px+=Integer.signum(to[0]-px);else pz+=Integer.signum(to[1]-pz);
            int next=elkGround(l,b,px,pz);
            h.assertTrue(Math.abs(next-ground)<=1,"the way into the cave rises or falls one block at a time at "+px+","+pz+": "+ground+" to "+next);
            for(int y=1;y<=2;y++)h.assertTrue(l.getBlockState(b.offset(px,next+y,pz)).getCollisionShape(l,b.offset(px,next+y,pz)).isEmpty(),"headroom on the way in at "+px+","+pz);
            ground=next;
        }
        var mouth=b.offset(ElkCarcassMap.MOUTH);
        h.assertTrue(ground==ElkCarcassMap.MOUTH_Y-1&&!l.getBlockState(mouth.below()).getCollisionShape(l,mouth.below()).isEmpty(),"the mouth's floor is level with the ground in front of it: "+ground);
        for(int y=0;y<=2;y++)h.assertTrue(l.getBlockState(mouth.above(y)).getCollisionShape(l,mouth.above(y)).isEmpty(),"the mouth is open three high");
        h.assertTrue(l.getBlockState(b.offset(ElkCarcassMap.SKID_STEER)).is(LiteraryRegistry.SITE_MACHINE.get())&&l.getBlockState(b.offset(ElkCarcassMap.SKID_STEER)).getValue(SiteMachineBlock.KIND)==SiteMachineBlock.Kind.SKID_0_0_0,"the skid steer is the crew's own machine, bucket down");
        var cab=b.offset(ElkCarcassMap.FLATBED.offset(-1,0,0));
        h.assertTrue(l.getBlockState(cab).is(LiteraryRegistry.SITE_MACHINE.get())&&l.getBlockState(cab).getValue(SiteMachineBlock.KIND)==SiteMachineBlock.Kind.TRUCK_0_0_0&&l.getBlockState(cab).getValue(SiteMachineBlock.FACING)==net.minecraft.core.Direction.EAST,"the flatbed faces the road");
        int machines=0;for(var at:BlockPos.betweenClosed(b.offset(36,ElkCarcassMap.SITE_TOP,-162),b.offset(62,ElkCarcassMap.SITE_TOP+5,-122)))if(l.getBlockState(at).is(LiteraryRegistry.SITE_MACHINE.get()))machines++;
        h.assertTrue(machines==SiteMachineBlock.Kind.values().length,"every cell of the machines, the pipe, the lumber and the toilet stands: "+machines);
        for(var deck:new BlockPos[]{new BlockPos(42,ElkCarcassMap.SITE_TOP+2,-142),new BlockPos(40,ElkCarcassMap.SITE_TOP+2,-142)})
            h.assertTrue(l.getBlockState(b.offset(deck)).is(LiteraryRegistry.PROP.get())&&l.getBlockState(b.offset(deck).below()).is(LiteraryRegistry.SITE_MACHINE.get()),"two carcasses still lie on the deck");
        for(var field:new BlockPos[]{ElkCarcassMap.FIELD_ONE,ElkCarcassMap.FIELD_TWO}){var at=b.offset(field.getX(),ElkCarcassMap.surface(field.getX(),field.getZ())+1,field.getZ());
            h.assertTrue(l.getBlockState(at).is(LiteraryRegistry.PROP.get())&&l.getBlockState(at).getValue(LiteraryPropBlock.KIND)==LiteraryPropBlock.Kind.CARCASS,"a half-dressed carcass lies beside the trail at "+field);}
        for(var work:ElkCarcassMap.WORK){var feet=b.offset(work.feet());h.assertTrue(!l.getBlockState(feet.below()).getCollisionShape(l,feet.below()).isEmpty()&&l.noCollision(new net.minecraft.world.phys.AABB(feet).inflate(-.2,0,-.2).expandTowards(0,.8,0)),"he has standing room where he works at "+work);}
        export(l,b,LabyrinthPlace.ELK_CARCASSES,"elk_yacht");
        export(l,b,LabyrinthPlace.ELK_CARCASSES,"elk_cave");
    }
    /** The height of the first solid ground under the open air at a cell of the elk valley. */
    private static int elkGround(net.minecraft.server.level.ServerLevel l,BlockPos b,int x,int z){
        int y=24;while(y>-10&&(l.getBlockState(b.offset(x,y,z)).getCollisionShape(l,b.offset(x,y,z)).isEmpty()||l.getBlockState(b.offset(x,y,z)).is(net.minecraft.tags.BlockTags.LEAVES)))y--;
        return y;
    }
    public static void export(net.minecraft.server.level.ServerLevel l,BlockPos b,LabyrinthPlace scene)throws Exception{
        export(l,b,scene,scene.id());
    }
    /** Every small thing a scene sets about (a clock, a picture or a coat on a wall, toys, books, a lamp on a table) rests on
     *  something: none of them hang in the air of an open room. All of them are listed, not only the first. */
    private static void wallProps(net.minecraft.server.level.ServerLevel l,BlockPos b,LabyrinthPlace scene,List<String> out){
        var r=scene.room();int lowest=Math.max(r.minY(),-8),highest=Math.min(r.maxY(),14);var loose=new ArrayList<String>();
        for(var z:built(scene))for(var at:BlockPos.betweenClosed(b.offset(r.minX(),lowest,z[0]),b.offset(r.maxX(),highest,z[1]))){
            var state=l.getBlockState(at);
            if(state.is(HouseBlocks.SCENE_DETAIL.get())&&!SceneDetailBlock.supported(l,at,state))
                loose.add(state.getValue(SceneDetailBlock.KIND).getSerializedName()+"@"+at.subtract(b).toShortString());
        }
        if(!loose.isEmpty())out.add(scene.id()+" loose "+loose);
    }
    /** 0.4.202 (owner: "you've again placed stairs in a way players can't move past"): no doorway has a step, a chair or a bed
     *  just inside it. A reader stepping up there still has their head under the door's lintel, so the step cannot be climbed.
     *  A door onto a solid wall (the Winchester's) is not a step. */
    private static void doorSteps(net.minecraft.server.level.ServerLevel l,BlockPos b,LabyrinthPlace scene,List<String> out){
        var r=scene.room();var bad=new ArrayList<String>();
        for(var z:built(scene))for(var at:BlockPos.betweenClosed(b.offset(r.minX(),Math.max(r.minY(),-8),z[0]),b.offset(r.maxX(),Math.min(r.maxY(),14),z[1]))){
            var s=l.getBlockState(at);
            if(!(s.getBlock() instanceof DoorBlock)||s.getValue(DoorBlock.HALF)!=net.minecraft.world.level.block.state.properties.DoubleBlockHalf.LOWER)continue;
            var lintel=at.above(2);if(l.getBlockState(lintel).getCollisionShape(l,lintel).isEmpty())continue;
            var facing=s.getValue(DoorBlock.FACING);
            for(var side:List.of(facing,facing.getOpposite())){
                var c=at.relative(side);var shape=l.getBlockState(c).getCollisionShape(l,c);
                if(shape.isEmpty()||shape.max(Direction.Axis.Y)<=.2)continue;
                var head=c.above();if(!l.getBlockState(head).getCollisionShape(l,head).isEmpty())continue;
                bad.add(at.subtract(b).toShortString()+" "+side.getSerializedName()+" "+l.getBlockState(c).getBlock().getName().getString());
            }
        }
        if(!bad.isEmpty())out.add(scene.id()+" doorway "+bad);
    }
    /** 0.4.521: the rows of a scene that are built on, from south to north as {min z, max z} pairs: its room, but Bike night's are its
     *  town and the cemetery fold's far side, and the thousand rows between them are never built (nor loaded). */
    private static List<int[]> built(LabyrinthPlace scene){
        var r=scene.room();
        return scene==LabyrinthPlace.BIKE_NIGHT?BikeNightFold.built():List.of(new int[]{r.minZ(),r.maxZ()});
    }
    private static void export(net.minecraft.server.level.ServerLevel l,BlockPos b,LabyrinthPlace scene,String name)throws Exception{
        var r=scene.room();JsonObject file=new JsonObject();file.addProperty("name",name);
        JsonArray palette=new JsonArray(),blocks=new JsonArray();Map<BlockState,Integer> lookup=new LinkedHashMap<>();
        int minX=r.minX(),maxX=r.maxX(),minZ=r.minZ(),maxZ=r.maxZ(),minY=Math.max(-1,r.minY()),maxY=Math.min(4,r.maxY());
        if(HazardVariety.added(scene)){minY=r.minY();maxY=r.maxY()-1;}
        if(HallwayVariants.is(scene)){minY=r.minY();maxY=Math.max(4,r.maxY()-2);}
        if(scene==LabyrinthPlace.GOATMAN){minZ=-79;maxZ=-45;}
        if(scene==LabyrinthPlace.HOLLOWAY_CAMP)minZ=-24;
        if(scene==LabyrinthPlace.TED_CAVER){minZ=-8;minY=-1;}
        if(scene==LabyrinthPlace.MOTHER_DEN)maxY=12;
        if(scene==LabyrinthPlace.PRESERVED_CAVE)maxY=4;
        if(scene==LabyrinthPlace.WHALE)maxY=9;
        if(scene==LabyrinthPlace.HOSPITAL)maxY=NightWard.CEILING_Y-1; // 0.4.199: the ward's suspended ceiling comes off
        if(scene==LabyrinthPlace.PLAIN)minZ=-105;
        if(scene==LabyrinthPlace.WAY_OUT){minY=-3;maxY=7;} // 0.4.199: the meadow dips to y -2 and its trees stand above the default cut
        if(LakeLandscape.isLake(scene))maxY=16;
        if(scene==LabyrinthPlace.HOTEL){maxX=28;maxY=4;}
        if(name.equals("hotel_upstairs")){minY=5;maxY=8;}
        if(name.equals("hotel_basement")){minX=-12;maxX=13;minZ=-67;maxZ=-55;minY=-5;maxY=-2;}
        if(name.equals("hotel_grounds")){minX=-28;maxX=28;minZ=-69;maxZ=2;minY=-1;maxY=14;}
        if(scene==LabyrinthPlace.TURNING_LANDING)maxY=7;if(scene==LabyrinthPlace.TWIN_LIFT||scene==LabyrinthPlace.TURNING_STAIR)maxY=11; // 0.4.199: the tall puzzle rooms, up to their upper floors
        if(HallVariations.added(scene))maxY=HallVariations.roof(scene);if(scene==LabyrinthPlace.CRUMBLED_HALL)minY=HallVariations.PIT_FLOOR;
        if(scene==LabyrinthPlace.BLIND_STRETCH)maxY=2;if(LiteraryRooms.isLiterary(scene)){minY=Math.max(scene.room().minY(),-6);maxY=NovelRooms.outside(scene)?Math.min(7,scene.room().maxY()):Math.min(4,scene.room().maxY());if(scene==LabyrinthPlace.WINCHESTER)maxY=10;if(scene==LabyrinthPlace.DEVILS_ROCK)maxY=3;}
        if(scene==LabyrinthPlace.COSTUME_NIGHT||scene==LabyrinthPlace.MOVIE_NIGHT||scene==LabyrinthPlace.WINTER_LAKE)maxY=Math.min(17,r.maxY()-1); // 0.4.279: the Idaho banks climb to seven blocks and their pines stand well above the outdoor cut
        if(scene==LabyrinthPlace.WORK_PRINT)maxY=3;
        // 0.4.521: Bike night's town to the wood behind its cemetery; and the fold's far side, the expanse to the lane past the Hollow, its high ways included.
        if(scene==LabyrinthPlace.BIKE_NIGHT&&!name.equals("bike_night_hollow"))minZ=CalderGraves.WOOD_N-6;
        if(name.equals("bike_night_hollow")){minZ=CalderHollow.WALL-2;maxZ=BikeNightFold.SOUTH+4;maxY=14;}
        if(scene==LabyrinthPlace.OWN_LIGHT){minX=-5;maxX=5;minZ=-50;maxZ=0;minY=-1;maxY=4;} // 0.4.213: the lobby, the branches and the far room
        if(scene==LabyrinthPlace.LINE){minX=-25;maxX=25;minZ=-90;maxZ=0;minY=-1;maxY=6;} // 0.4.212: the hall, the frame and the space
        if(scene==LabyrinthPlace.STILLNESS){minX=-7;maxX=7;minZ=-51;maxZ=0;minY=-1;maxY=4;} // 0.4.211: the low hall
        if(scene==LabyrinthPlace.STOREROOM){minX=-4;maxX=4;minZ=-35;maxZ=0;minY=-1;maxY=5;} // 0.4.210: the hall, the door and the storeroom
        if(scene==LabyrinthPlace.CLOSING_HALL){minX=-19;maxX=5;minZ=-48;maxZ=0;minY=-1;maxY=7;} // 0.4.209: the hall, the squeeze, the room past it and the passage north
        if(scene==LabyrinthPlace.PITT){minX=-24;maxX=24;minZ=-64;maxZ=0;minY=-26;maxY=10;} // 0.4.207: the ledge, the Tomb, the round room, the chimneys and the moor
        if(scene==LabyrinthPlace.DEAD_AIR){minX=-26;maxX=26;minZ=-70;maxZ=0;minY=-1;maxY=12;} // 0.4.206: the set, the hallway, the marsh and the booth
        if(scene==LabyrinthPlace.LEFT_RIGHT){minX=-16;maxX=47;minZ=-60;maxZ=0;minY=-1;maxY=7;} // 0.4.205: the toll, the fork and the salt
        if(scene==LabyrinthPlace.POLAROID_TRAIL){minX=-26;maxX=26;minZ=-152;maxZ=0;minY=-1;maxY=6;} // 0.4.204: the yard to the pines, under the roofs // 0.4.203: under the shop's ceiling tiles and the set's black ceiling
        if(scene==LabyrinthPlace.WHISTLERS){minX=-24;maxX=24;minZ=-58;maxZ=0;minY=-1;maxY=12;}
        if(name.equals("whistlers_cab")){minX=-8;maxX=8;minZ=LookoutTower.CZ-8;maxZ=LookoutTower.CZ+8;minY=LookoutTower.FLOOR;maxY=LookoutTower.ROOF-1;}
        if(name.equals("whistlers_towers")){minX=-38;maxX=38;minZ=LookoutTower.VZ-38;maxZ=LookoutTower.VZ+38;minY=LookoutTower.FLOOR-12;maxY=LookoutTower.ROOF-1;}
        if(name.equals("feet_up_upstairs")){minY=FeetUpRooms.FIRST-1;maxY=FeetUpRooms.ATTIC-2;}
        if(name.equals("feet_up_attic")){minY=FeetUpRooms.ATTIC-1;maxY=FeetUpRooms.ROOF-1;}
        if(scene==LabyrinthPlace.FEET_UP_LATER){minY=FeetUpRooms.PIT;maxY=FeetUpRooms.FIRST-1;} // 0.4.383: the house later, down to the dark and up to its first floor's few boards
        if(scene==LabyrinthPlace.GHOSTS_SET){minY=-1;maxY=3;}
        if(scene==LabyrinthPlace.MISSING_SLEEP){minY=4;maxY=9;}
        if(name.equals("ghosts_upstairs")){minY=4;maxY=9;}
        if(name.equals("ghosts_basement")){minX=3;maxX=11;minZ=-26;maxZ=-13;minY=-5;maxY=-2;}
        boolean exterior=name.endsWith("_exterior");if(exterior){minY=-1;maxY=Math.min(14,r.maxY());}
        // The yacht in section along its keel, decks and hull; the cave sliced through its chamber.
        if(name.equals("elk_yacht")){minX=-12;maxX=0;minZ=-46;maxZ=19;minY=-9;maxY=13;}
        if(name.equals("elk_cave")){minX=-36;maxX=-2;minZ=-202;maxZ=-168;minY=2;maxY=8;}
        if(name.equals("lake_house_cutaway")){minX=-12;maxX=LakeHouse.HX-1;minZ=LakeHouse.HZ_BACK-3;maxZ=LakeHouse.HZ_FRONT-1;minY=LakeHouse.GROUND-2;maxY=LakeHouse.EAVES-1;}
        if(scene==LabyrinthPlace.BORRASCA){minX=-34;maxX=35;minZ=-69;maxZ=0;minY=-1;maxY=4;}
        // 0.4.276: the town whole, roofs and yard trees included, as a reader sees it from the trailhead.
        if(name.equals("borrasca_town")){minX=-36;maxX=36;minZ=BorrascaRooms.TOWN_END-2;maxZ=1;minY=-1;maxY=14;}
        if(name.equals("borrasca_treehouse")){minX=-11;maxX=11;minZ=wz(-108);maxZ=wz(-82);minY=-1+wy(-95);maxY=22+wy(-95);}
        if(name.equals("borrasca_refinery")){minX=-30;maxX=15;minZ=wz(-211);maxZ=wz(-166);minY=10+wy(-190);maxY=16+wy(-190);}
        if(name.equals("borrasca_gully")){minX=-20;maxX=12;minZ=wz(-142);maxZ=wz(-96);minY=-1+wy(-96);maxY=12+wy(-142);}
        if(name.equals("borrasca_taking")){minX=-18;maxX=17;minZ=wz(-169);maxZ=wz(-139);minY=7+wy(-150);maxY=19+wy(-150);}
        for(int x=minX;x<=maxX;x++)for(int y=minY;y<=maxY;y++)for(int z=minZ;z<=maxZ;z++){
            var at=b.offset(x,y,z);var s=l.getBlockState(at);if(s.is(LiteraryRegistry.FROZEN.get()))s=LiteraryFrozenBlock.original(l,at);
            if(s.isAir()||s.is(Blocks.BARRIER)||s.is(Blocks.LIGHT))continue;
            // The Usher house's night is its sky, drawn around it as blocks; a view of the house looks through it.
            if(s.getBlock() instanceof UsherBlock&&s.getValue(UsherBlock.KIND)==UsherBlock.Kind.NIGHT)continue;
            if(s.is(Blocks.WATER)&&(!LakeLandscape.isLake(scene)&&!LiteraryRooms.outside(scene)&&scene!=LabyrinthPlace.USHER||!l.getBlockState(at.above()).isAir()))continue;
            if(exterior&&s.is(net.minecraft.tags.BlockTags.LEAVES))continue;
            // A documented cutaway removes roofs and the near walls, not interior contents.
            if(!exterior&&y>=0&&(x==maxX||z==maxZ||(scene==LabyrinthPlace.WALLPAPER_NURSERY&&x==9)||(scene==LabyrinthPlace.SEANCE&&z==-7)||(scene==LabyrinthPlace.WALLPAPER_NURSERY&&z==-6)))continue;
            if(y>=0&&((scene==LabyrinthPlace.WHALE&&x==13)||(scene==LabyrinthPlace.HOSPITAL&&x==9)
                    ||(scene==LabyrinthPlace.KAREN_ROOM&&x==9)||(scene==LabyrinthPlace.ZAMPANO_COURTYARD&&x==12&&z<=-19)))continue;
            if(!exterior&&y>2&&s.is(Blocks.BIRCH_PLANKS))continue;
            // 0.4.201: Zampano's flat is seen through its ceiling and the storey above it, so its rooms show.
            if(scene==LabyrinthPlace.ZAMPANO_COURTYARD&&y>=4&&Math.abs(x)<=11&&z<=-20&&z>=-38)continue;
            // The institute's ward ceiling comes off; over the dayroom it is the attics' floor and stays.
            if(!exterior&&scene==LabyrinthPlace.WHALE&&y==5&&z>-25&&s.is(Blocks.SMOOTH_STONE))continue;
            boolean exposed=false;for(var side:Direction.values())if(l.getBlockState(at.relative(side)).isAir()||!l.getBlockState(at.relative(side)).isSolid()){exposed=true;break;}
            if(!exposed&&y!=minY)continue;
            Integer index=lookup.get(s);if(index==null){index=lookup.size();lookup.put(s,index);palette.add(BlockState.CODEC.encodeStart(JsonOps.INSTANCE,s).getOrThrow());}
            JsonArray row=new JsonArray();row.add(x);row.add(y);row.add(z);row.add(index);blocks.add(row);
        }
        file.add("palette",palette);file.add("blocks",blocks);Path folder=Path.of("../build/architecture-proof");Files.createDirectories(folder);
        Files.writeString(folder.resolve(name+".json"),new Gson().toJson(file));
    }

    @GameTest(template="empty") public static void ordinaryRoomsKeepOneReadingAndDoNotRemoveAuthoredBooks(GameTestHelper h){
        try(var f=new MarginaliaTests.Fixture(h,205600)){
            var l=f.level;var place=LabyrinthPlace.QUIET_ROOM;var b=LabyrinthPlaces.base(f.origin,place);
            LabyrinthHalls.build(l,b,place);
            var source=b.offset(4,0,-13);var lectern=(net.minecraft.world.level.block.entity.LecternBlockEntity)l.getBlockEntity(source);
            var book=lectern.getBook().copy();
            var paper=b.offset(-3,1,-12);var second=b.offset(2,1,-13);
            l.setBlock(paper,NoteSurfaceBlock.state(HouseMarginalia.Thread.POEMS,Direction.SOUTH),2);
            l.setBlock(second.below(),HouseholdFurnitureBlock.state(HouseholdFurnitureBlock.Kind.CHEST_OF_DRAWERS,Direction.NORTH),2);
            l.setBlock(second,NoteSurfaceBlock.state(HouseMarginalia.Thread.HOUSEKEEPING,Direction.NORTH),2);
            var room=RoomNotes.scopes(l,b,place).getFirst();
            h.assertTrue(RoomNotes.prune(l,room)==2&&l.getBlockState(paper).isAir()&&l.getBlockState(second).isAir(),
                    "the reproduced table/sideboard clutter is removed because this room already has its reading");
            HouseFurnishings.decorate(l,b,place);
            h.assertTrue(!RoomNotes.canAdd(l,paper)&&l.getBlockState(paper).isAir()&&l.getBlockState(second).isAir()
                            &&l.getBlockEntity(source)==lectern&&ItemStack.isSameItemSameComponents(book,lectern.getBook()),
                    "new decoration respects the original readable book, its exact components and its native lectern");
            h.assertTrue(RoomNotes.scopes(l,b,LabyrinthPlace.GOATMAN).isEmpty(),
                    "an authored vignette is explicitly outside incidental-note reduction");
            h.succeed();
        }
    }
    @GameTest(template="empty") public static void separateSideRoomsKeepTheirOwnSingleOriginalAndCollectedNotesStayGone(GameTestHelper h){
        try(var f=new MarginaliaTests.Fixture(h,206200)){
            var l=f.level;var place=LabyrinthPlace.BENT_HALL;var b=LabyrinthPlaces.base(f.origin,place);
            LabyrinthHalls.build(l,b,place);
            var scopes=RoomNotes.scopes(l,b,place);
            var originals=new ArrayList<BlockPos>();
            for(var room:LabyrinthDomestic.fragments(place)){
                var first=b.offset(room.x0(),1,room.z0());var next=first.east();
                for(var at:List.of(first,next)){
                    l.setBlock(at.below(),Blocks.SPRUCE_PLANKS.defaultBlockState(),2);
                    l.setBlock(at,NoteSurfaceBlock.state(HouseMarginalia.Thread.ROOM,Direction.SOUTH),2);
                }
                originals.add(first);
            }
            for(var room:scopes)RoomNotes.prune(l,room);
            for(var room:scopes.subList(0,2)){
                int papers=0;
                for(var at:BlockPos.betweenClosed(BlockPos.containing(room.bounds().minX,room.bounds().minY,room.bounds().minZ),
                        BlockPos.containing(room.bounds().maxX-1,room.bounds().maxY-1,room.bounds().maxZ-1)))
                    if(room.contains(at)&&l.getBlockState(at).is(HouseBlocks.NOTE_SURFACE.get()))papers++;
                h.assertTrue(papers==1,"each actual room across a wall retains one original, independently of the corridor");
            }
            for(var at:originals){h.assertTrue(l.getBlockState(at).is(HouseBlocks.NOTE_SURFACE.get()),"the retained sheet stays at its original coordinates");l.setBlock(at,Blocks.AIR.defaultBlockState(),2);}
            var saved=LabyrinthData.FACTORY.deserializer().apply(f.data().save(new CompoundTag(),l.registryAccess()),l.registryAccess());
            f.level.getServer().overworld().getDataStorage().set("the_oldest_house_labyrinth",saved);
            for(var room:scopes)RoomNotes.prune(l,room);
            h.assertTrue(originals.stream().allMatch(at->l.getBlockState(at).isAir()),"a repeated cleanup after native saved-data reload never replenishes a collected sheet");
            h.succeed();
        }
    }

    /** 0.4.420: where an authored Borrasca row lies on the drawn-out hill, and how far it is raised there. */
    private static int wz(int z){return (int)Math.round(BorrascaRooms.worldZ(z));}
    private static int wy(int z){return (int)Math.round(BorrascaRooms.lift(z));}

}
