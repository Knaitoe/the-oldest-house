package io.github.knaitoe.theoldesthouse.gametest;

import io.github.knaitoe.theoldesthouse.TheOldestHouse;
import io.github.knaitoe.theoldesthouse.labyrinth.KitchenCooking.Cook;
import io.github.knaitoe.theoldesthouse.labyrinth.KitchenCooking.Dish;
import io.github.knaitoe.theoldesthouse.labyrinth.KitchenCooking.Seasoning;
import io.github.knaitoe.theoldesthouse.labyrinth.KitchenCooking.Texture;
import io.github.knaitoe.theoldesthouse.labyrinth.KitchenVisitors;
import java.util.HashSet;
import java.util.List;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.nbt.CompoundTag;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;

/**
 * 0.4.800, the owner's playtest notes: the kitchen's visitors with more to say. Each has pools of lines, turned over as a reader talks
 * to them; what they remember of the last meal goes by how it went; a reader who keeps feeding them is known; and each knows a reader
 * by what that reader did where they live.
 */
@GameTestHolder(TheOldestHouse.MOD_ID+"_exploration") @PrefixGameTestTemplate(false)
public final class KitchenVoiceTests {
    private KitchenVoiceTests(){}
    private static final List<Integer> ALL=List.of(KitchenVisitors.JOHNNY,KitchenVisitors.HOLLOWAY,KitchenVisitors.TENANT,KitchenVisitors.TRAVELLER);

    private static CompoundTag fedWith(Dish d,int fed){var vm=new CompoundTag();vm.put("Last",d.save());vm.putInt("Fed",fed);return vm;}

    /** The playtest's own case: Holloway given something underdone does not call it a good meal, and does not say the same thing twice running. */
    @GameTest(template="empty",batch="kitchen_voice")
    public static void aBadMealIsRememberedAsOne(GameTestHelper h){
        var raw=new Dish(Texture.CRISP,Seasoning.SALTY,null,Cook.UNDERDONE,4,false,"");
        var vm=fedWith(raw,1);var said=new HashSet<String>();
        for(int i=0;i<4;i++){var line=KitchenVisitors.opening(KitchenVisitors.HOLLOWAY,vm,null);
            h.assertTrue(line.contains(raw.strokes()),"the dish is named: "+line);
            h.assertTrue(!line.contains("good meal")&&!line.contains("cooked properly"),"underdone is not remembered fondly: "+line);said.add(line);}
        h.assertTrue(said.size()>=2,"more than one way of saying it: "+said);
        var good=new Dish(Texture.CRISP,Seasoning.SALTY,null,Cook.WELL_DONE,4,false,"");
        var fond=KitchenVisitors.opening(KitchenVisitors.HOLLOWAY,fedWith(good,1),null);
        h.assertTrue(fond.contains(good.strokes())&&!said.contains(fond),"a meal he loved is remembered another way: "+fond);
        h.succeed();
    }

    /** Every visitor has a pool for each thing they say often; a reader who talks to them on and on hears different openings. */
    @GameTest(template="empty",batch="kitchen_voice")
    public static void everyVisitorHasPools(GameTestHelper h){
        for(int phase:ALL){
            for(var which:List.of("greet","hungry","stay","leaving","regular","loved","good"))
                h.assertTrue(new HashSet<>(KitchenVisitors.pool(phase,which)).size()>=2,phase+" has a pool of "+which);
            h.assertTrue(new HashSet<>(KitchenVisitors.pool(phase,"greet")).size()>=3&&new HashSet<>(KitchenVisitors.pool(phase,"hungry")).size()>=3,phase+" greets and asks in three ways or more");
            h.assertTrue(KitchenVisitors.pool(phase,"history").size()>=5,phase+" has five things to tell of where they came from");
            var vm=new CompoundTag();var said=new HashSet<String>();
            for(int i=0;i<3;i++)said.add(KitchenVisitors.opening(phase,vm,null));
            h.assertTrue(said.size()==3,phase+" opens three talks three ways: "+said);
            h.assertTrue(vm.getInt("Spoke")==3,"the talks are counted");
        }
        h.succeed();
    }

    /** One who has fed them often is known for it, now and then, in place of the last meal. */
    @GameTest(template="empty",batch="kitchen_voice")
    public static void aRegularIsKnown(GameTestHelper h){
        var d=new Dish(Texture.SOFT,Seasoning.PLAIN,null,Cook.THROUGH,4,false,"");
        for(int phase:ALL){
            var vm=fedWith(d,KitchenVisitors.REGULAR);var said=new java.util.ArrayList<String>();
            for(int i=0;i<4;i++)said.add(KitchenVisitors.opening(phase,vm,null));
            h.assertTrue(said.stream().anyMatch(KitchenVisitors.pool(phase,"regular")::contains),phase+" knows a regular: "+said);
            h.assertTrue(said.stream().anyMatch(s->s.contains(d.strokes())),phase+" still remembers the meal too: "+said);
            var once=fedWith(d,1);for(int i=0;i<4;i++)h.assertTrue(!KitchenVisitors.pool(phase,"regular").contains(KitchenVisitors.opening(phase,once,null)),"not after one meal");
        }
        h.succeed();
    }

    /** Each knows a reader by what they did where the visitor lives, and says so the first time they talk, once. */
    @GameTest(template="empty",batch="kitchen_voice")
    public static void theyKnowWhatYouDid(GameTestHelper h){
        var camp=new CompoundTag();camp.putBoolean("Honest0505",true);
        var holloway=KitchenVisitors.known(KitchenVisitors.HOLLOWAY,camp,false,new CompoundTag());
        h.assertTrue(holloway!=null&&holloway.contains("barrel"),"Holloway knows a reader who sat at his fire and took nothing: "+holloway);
        h.assertTrue(KitchenVisitors.known(KitchenVisitors.HOLLOWAY,new CompoundTag(),false,new CompoundTag())==null,"and nothing of a reader he never met");
        h.assertTrue(KitchenVisitors.known(KitchenVisitors.TENANT,new CompoundTag(),true,new CompoundTag())!=null,"the tenant knows who carried their things down");
        h.assertTrue(KitchenVisitors.known(KitchenVisitors.TENANT,new CompoundTag(),false,new CompoundTag())==null,"and not one who did not");
        var met=new CompoundTag();met.putInt("Meetings",2);
        // 0.4.826: Struck is a blow the reader gave him, Harm is something he did to them (Truant.harm).
        var struck=met.copy();struck.putInt("Struck",1);var harmed=met.copy();harmed.putString("Harm","shove");
        var j1=KitchenVisitors.known(KitchenVisitors.JOHNNY,new CompoundTag(),false,met);var j2=KitchenVisitors.known(KitchenVisitors.JOHNNY,new CompoundTag(),false,struck);var j3=KitchenVisitors.known(KitchenVisitors.JOHNNY,new CompoundTag(),false,harmed);
        h.assertTrue(j1!=null&&j1.contains("We've met"),"Johnny knows a reader from his hall: "+j1);
        h.assertTrue(j2!=null&&j2.contains("You hurt me"),"one who struck him there is told of it: "+j2);
        h.assertTrue(j3!=null&&!j3.contains("You hurt me")&&!j3.equals(j1),"and one he did harm to there, who never touched him, is not: "+j3);
        var vm=new CompoundTag();
        h.assertTrue(KitchenVisitors.opening(KitchenVisitors.HOLLOWAY,vm,holloway).equals(holloway),"said the first time they talk");
        h.assertTrue(!KitchenVisitors.opening(KitchenVisitors.HOLLOWAY,vm,holloway).equals(holloway),"and only once");
        h.succeed();
    }
}
