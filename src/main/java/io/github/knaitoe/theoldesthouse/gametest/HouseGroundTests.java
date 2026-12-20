package io.github.knaitoe.theoldesthouse.gametest;

import io.github.knaitoe.theoldesthouse.TheOldestHouse;
import io.github.knaitoe.theoldesthouse.house.HouseDimensions;
import io.github.knaitoe.theoldesthouse.labyrinth.*;
import java.util.EnumSet;
import net.minecraft.core.BlockPos;
import net.minecraft.gametest.framework.*;
import net.minecraft.server.level.ServerLevel;
import net.neoforged.neoforge.gametest.*;

/**
 * 0.4.824: the House's own ground (HouseGround), the one line every hand mechanic of the House and every ability earned in a
 * story is held behind. The owner: "Each vignette is its own isolated world. Things can bleed out, but never in".
 */
@GameTestHolder(TheOldestHouse.MOD_ID+"_hall_walkers")
@PrefixGameTestTemplate(false)
public final class HouseGroundTests {
    private HouseGroundTests(){}
    private static LiteraryTests.Fixture active;
    private static LiteraryTests.Fixture fixture(GameTestHelper h){close();active=new LiteraryTests.Fixture(h);return active;}
    private static void close(){if(active!=null){active.close();active=null;}}
    @AfterBatch(batch="house_ground_positions") public static void done0(ServerLevel l){close();}

    /** Every place there is, one by one: no story, no story's annex and no private room is the House's own ground. */
    @GameTest(template="empty",batch="house_ground_every_place",timeoutTicks=100)
    public static void noStoryIsTheHousesOwnGroundPlaceByPlace(GameTestHelper h){
        var own=EnumSet.noneOf(LabyrinthPlace.class);
        for(var place:LabyrinthPlace.values()){
            boolean is=HouseGround.own(place);if(is)own.add(place);
            h.assertTrue(!is||!place.isVignette(),"a story is never the House's own ground: "+place);
            h.assertTrue(!is||place.kind()==LabyrinthPlace.Kind.GRAY,"only what the dealer deals as its own halls and rooms can be: "+place+" is "+place.kind());
            h.assertTrue(!is||!SceneInstances.copyable(place),"nothing copied for each reader is: "+place);
            h.assertTrue(!is||place.slot()>=0&&place.room()!=null,"only a place that is carved is: "+place);
        }
        // Dealt as gray, and a story's all the same.
        for(var annex:new LabyrinthPlace[]{LabyrinthPlace.HOTEL_GROUNDS,LabyrinthPlace.HOTEL_HALLWAY,LabyrinthPlace.FEET_UP_LATER,LabyrinthPlace.SPEAK_UP})
            h.assertTrue(annex.kind()==LabyrinthPlace.Kind.GRAY&&HouseGround.ANNEXES.contains(annex)&&!own.contains(annex),"a story's annex is the story's: "+annex);
        for(var other:new LabyrinthPlace[]{LabyrinthPlace.LAKE_HOUSE_EMPTY,LabyrinthPlace.HALLWAY_END,LabyrinthPlace.READ_KITCHEN,LabyrinthPlace.READ_WAITING,LabyrinthPlace.READ_BATHROOM,LabyrinthPlace.READ_COATROOM,
                LabyrinthPlace.READ_SHELTER,LabyrinthPlace.READ_FURTHER_DOWN,LabyrinthPlace.READ_PORCH,LabyrinthPlace.GOATMAN,LabyrinthPlace.ELK_CARCASSES,LabyrinthPlace.HOTEL,LabyrinthPlace.FEET_UP,LabyrinthPlace.LAKE_HOUSE})
            h.assertTrue(!own.contains(other),"neither a private room, a story's aftermath nor a story: "+other);
        for(var hall:new LabyrinthPlace[]{LabyrinthPlace.JUNCTION,LabyrinthPlace.STRAIGHT_HALL,LabyrinthPlace.BENT_HALL,LabyrinthPlace.CROSS_HALL,LabyrinthPlace.ALCOVE_HALL,LabyrinthPlace.STONE_GALLERY,LabyrinthPlace.LAUNDRY_HALL,
                LabyrinthPlace.PARALLEL_PASSAGE,LabyrinthPlace.DARK_LONG,LabyrinthPlace.GRAY_CORRIDOR,LabyrinthPlace.QUIET_ROOM,LabyrinthPlace.FAMILIAR_KITCHEN,LabyrinthPlace.DUST_HALL,LabyrinthPlace.FIRE_DOORS,LabyrinthPlace.BEHIND_GARAGES})
            h.assertTrue(own.contains(hall),"the House's halls and rooms are its own: "+hall);
        // Counted, so that a place added later is put on one side of the line on purpose: every gray place but the four annexes.
        int gray=0;for(var place:LabyrinthPlace.values())if(place.kind()==LabyrinthPlace.Kind.GRAY)gray++;
        h.assertTrue(own.size()==gray-HouseGround.ANNEXES.size()&&HouseGround.ANNEXES.size()==4,"the House's own ground is every gray place but the annexes: "+own.size()+" of "+gray);
        h.assertTrue(!HouseGround.own(null),"nowhere is not the House's");
        h.succeed();
    }

    /** By position: a hall is found where it stands and in its own dimension only; a story's slot, door strip included, is never found. */
    @GameTest(template="empty",batch="house_ground_positions",timeoutTicks=200)
    public static void aPositionIsTheHousesOnlyInsideOneOfItsOwnPlaces(GameTestHelper h){
        var f=fixture(h);
        var hall=f.base(LabyrinthPlace.STRAIGHT_HALL);var story=f.base(LabyrinthPlace.GOATMAN);var yard=f.base(LabyrinthPlace.BEHIND_GARAGES);var annex=f.base(LabyrinthPlace.HOTEL_HALLWAY);
        h.assertTrue(HouseGround.at(f.in,hall.offset(0,0,-5))==LabyrinthPlace.STRAIGHT_HALL,"inside a hall is the hall");
        h.assertTrue(HouseGround.at(f.out,hall.offset(0,0,-5))==null,"the same numbers in the other dimension are nowhere of the House's");
        h.assertTrue(HouseGround.at(f.out,yard.offset(0,0,-5))==LabyrinthPlace.BEHIND_GARAGES&&HouseGround.at(f.in,yard.offset(0,0,-5))==null,"a yard hall is found outside, where it stands");
        h.assertTrue(HouseGround.at(f.level(LabyrinthPlace.GOATMAN),story.offset(0,0,-5))==null,"inside a story is not");
        h.assertTrue(HouseGround.at(f.level(LabyrinthPlace.GOATMAN),story.offset(0,0,3))==null,"nor is the strip on the story's side of its door, though it is dressed as the hall behind");
        h.assertTrue(HouseGround.at(f.in,annex.offset(0,0,-5))==null,"nor a story's annex");
        h.assertTrue(HouseGround.at(f.in,hall.offset(0,0,3))==LabyrinthPlace.STRAIGHT_HALL&&HouseGround.vestibule(f.in,LabyrinthPlace.STRAIGHT_HALL,hall.offset(0,0,3))&&!HouseGround.vestibule(f.in,LabyrinthPlace.STRAIGHT_HALL,hall.offset(0,0,-5)),
                "a hall's own door strip is the hall's, and known as the strip that is copied over on every arrival");
        h.assertTrue(HouseGround.at(h.getLevel(),hall.offset(0,0,-5))==null,"and nothing out in a reader's own world is");
        var p=NativeTestPlayers.survival(h,"ground_reader");f.players.add(p);
        p.teleportTo(f.in,hall.getX()+.5,hall.getY(),hall.getZ()-4.5,0,0);
        h.assertTrue(HouseGround.stands(p)&&HouseGround.hall(p)==LabyrinthPlace.STRAIGHT_HALL,"a reader in a hall stands on the House's own ground");
        p.teleportTo(f.level(LabyrinthPlace.GOATMAN),story.getX()+.5,story.getY(),story.getZ()-4.5,0,0);
        h.assertTrue(!HouseGround.stands(p)&&HouseGround.hall(p)==null,"a reader in a story does not");
        p.teleportTo(f.in,hall.getX()+.5,hall.getY(),hall.getZ()-4.5,0,0);p.setGameMode(net.minecraft.world.level.GameType.SPECTATOR);
        h.assertTrue(!HouseGround.stands(p),"nor one only watching");
        h.assertTrue(HouseDimensions.isHouseDimension(f.in.dimension()),"the fixture's hall is in the House");
        h.succeed();
    }
}
