package io.github.knaitoe.theoldesthouse.gametest;

import io.github.knaitoe.theoldesthouse.TheOldestHouse;
import io.github.knaitoe.theoldesthouse.house.*;
import io.github.knaitoe.theoldesthouse.labyrinth.*;
import java.util.*;
import java.util.regex.Pattern;
import net.minecraft.commands.arguments.EntityAnchorArgument;
import net.minecraft.core.*;
import net.minecraft.core.component.DataComponents;
import net.minecraft.gametest.framework.*;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.*;
import net.minecraft.world.*;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.phys.*;
import net.minecraft.world.level.block.*;
import net.neoforged.neoforge.gametest.*;
import io.github.knaitoe.theoldesthouse.network.HouseBodiesPayload;
import static io.github.knaitoe.theoldesthouse.labyrinth.HouseRead.Trait.*;

/** 0.4.159: the House's read of the reader, from the quiet rooms' signals to the account, the book, the glass and the deal. */
@GameTestHolder(TheOldestHouse.MOD_ID+"_house_read") @PrefixGameTestTemplate(false)
public final class HouseReadReaderTests {
    private static LiteraryTests.Fixture active;
    @AfterBatch(batch="read_logic") public static void logicDone(ServerLevel ignored){close();}
    @AfterBatch(batch="read_eaves") public static void eavesDone(ServerLevel ignored){close();}
    @AfterBatch(batch="read_yard") public static void yardDone(ServerLevel ignored){close();}
    @AfterBatch(batch="read_glass") public static void glassDone(ServerLevel ignored){close();}
    @AfterBatch(batch="read_body163") public static void bodyDone(ServerLevel ignored){close();}
    @AfterBatch(batch="read_evening") public static void eveningDone(ServerLevel ignored){close();}
    @AfterBatch(batch="read_supper") public static void supperDone(ServerLevel ignored){close();}
    @AfterBatch(batch="read_pet") public static void petDone(ServerLevel ignored){close();}
    private static void close(){HouseReadSites.clear();if(active!=null){active.close();active=null;}}
    private static LiteraryTests.Fixture fixture(GameTestHelper h){active=new LiteraryTests.Fixture(h);return active;}
    private static ServerPlayer player(GameTestHelper h,LiteraryTests.Fixture f,String name){var p=NativeTestPlayers.survival(h,name);f.players.add(p);io.github.knaitoe.theoldesthouse.opening.OpeningSequence.state(p).markEntered();p.setNoGravity(true);return p;}
    private static void transition(ServerPlayer p){if(LabyrinthDoors.isBusy(p))HouseTransitionEvents.onPlayerTick(new net.neoforged.neoforge.event.tick.PlayerTickEvent.Post(p));}
    private static void click(ServerPlayer p,BlockPos at){p.gameMode.useItemOn(p,p.serverLevel(),p.getMainHandItem(),InteractionHand.MAIN_HAND,new BlockHitResult(at.getCenter(),Direction.SOUTH,at,false));}
    private static LabyrinthData.Door source(LiteraryTests.Fixture f){var at=f.origin.offset(0,0,-5);for(var pos:BlockPos.betweenClosed(at.offset(-4,-1,-3),at.offset(4,-1,5)))f.in.setBlock(pos,Blocks.OAK_PLANKS.defaultBlockState(),18);NovelRooms.door(f.in,at,Direction.SOUTH,Blocks.OAK_DOOR,false);var door=new LabyrinthData.Door("native/read/source",f.in.dimension(),at,Direction.SOUTH,LabyrinthData.DEALT,false);f.data().putDoor(door);return door;}
    private static void stand(ServerPlayer p,ServerLevel l,BlockPos at,double x,double y,double z){p.stopRiding();p.teleportTo(l,at.getX()+x,at.getY()+y,at.getZ()+z,180,0);p.setDeltaMovement(Vec3.ZERO);p.connection.resetPosition();p.hasChangedDimension();}
    private static void seed(ServerPlayer p,HouseReadSites.Room room,LabyrinthData.Door from){var d=LabyrinthData.get(p.server);var own=HouseReadSites.state(p.server,p.getUUID());var visit=own.getCompound(room.key());visit.putBoolean("Entered",true);visit.putBoolean("Here",true);visit.putString("SourceDoor",from.id);visit.putString("NextPlace",LabyrinthPlace.GRAY_CORRIDOR.id());own.put(room.key(),visit);own.putString("Active",room.key());d.setStateEntry(HouseReadSites.STATE,p.getUUID().toString(),own);}
    private static boolean ready(ServerPlayer p,HouseReadSites.Room room){boolean ready=HouseReadSites.prepare(p,room)!=null;if(!ready)java.util.concurrent.locks.LockSupport.parkNanos(2_000_000L);return ready;}
    private static CompoundTag visit(ServerPlayer p,HouseReadSites.Room room){return HouseReadSites.state(p.server,p.getUUID()).getCompound(room.key());}
    private static HouseRead.Category raw(ServerPlayer p,HouseRead.Trait t){return HouseRead.raw(LabyrinthData.get(p.server),p.getUUID(),t);}
    private static CompoundTag tag(Object... pairs){var t=new CompoundTag();for(int i=0;i<pairs.length;i+=2){if(pairs[i+1] instanceof String v)t.putString((String)pairs[i],v);else if(pairs[i+1] instanceof Integer v)t.putInt((String)pairs[i],v);else t.putBoolean((String)pairs[i],(Boolean)pairs[i+1]);}return t;}
    private static void night(LabyrinthData d,UUID id,CompoundTag seen){var own=d.stateEntry(HouseRead.STATE,id.toString());own.put("Seen",seen);d.setStateEntry(HouseRead.STATE,id.toString(),own);}
    private static long looks(ServerPlayer p){var queue=new ArrayDeque<net.minecraft.network.protocol.Packet<?>>(NativeTestPlayers.packets(p));long n=0;while(!queue.isEmpty()){var packet=queue.removeFirst();if(packet instanceof net.minecraft.network.protocol.BundlePacket<?> bundle)bundle.subPackets().forEach(queue::add);else if(packet instanceof net.minecraft.network.protocol.common.ClientboundCustomPayloadPacket c&&c.payload() instanceof io.github.knaitoe.theoldesthouse.network.HouseReadLookPayload)n++;}return n;}
    private static boolean isPart(ServerLevel l,BlockPos at,HouseReadPropBlock.Part part){var s=l.getBlockState(at);return s.getBlock() instanceof HouseReadPropBlock&&s.getValue(HouseReadPropBlock.PART)==part;}
    /** The dust sent to a reader since the last look, added to {@code seen}: [0] the yard's fireflies (the only dust sent to be seen from afar, each on its own heading), [1] the moths at the bulb. Stove steam is not dust and is not counted. */
    private static void particles(ServerPlayer p,long[] seen){var queue=new ArrayDeque<net.minecraft.network.protocol.Packet<?>>(NativeTestPlayers.packets(p));while(!queue.isEmpty()){var packet=queue.removeFirst();if(packet instanceof net.minecraft.network.protocol.BundlePacket<?> bundle)bundle.subPackets().forEach(queue::add);else if(packet instanceof net.minecraft.network.protocol.game.ClientboundLevelParticlesPacket c&&c.getParticle() instanceof net.minecraft.core.particles.DustParticleOptions)seen[c.isOverrideLimiter()&&c.getCount()==0?0:1]++;}}
    private static final Pattern GENDERED=Pattern.compile("\\b(he|she|him|his|her|hers|himself|herself)\\b",Pattern.CASE_INSENSITIVE);
    private static final String OWNER="You read the local page until the door clicked, and put the silk on before the bathroom light went out. In the hall, you took the trench coat off the peg without looking in the glass, stood by the girl under the eaves until the song finished, and went straight in when the whistle blew.";

    private static List<HouseBodiesPayload> bodies(ServerPlayer p){
        var out=new ArrayList<HouseBodiesPayload>();var queue=new ArrayDeque<net.minecraft.network.protocol.Packet<?>>(NativeTestPlayers.packets(p));
        while(!queue.isEmpty()){var packet=queue.removeFirst();if(packet instanceof net.minecraft.network.protocol.BundlePacket<?> bundle)bundle.subPackets().forEach(queue::add);else if(packet instanceof net.minecraft.network.protocol.common.ClientboundCustomPayloadPacket c&&c.payload() instanceof HouseBodiesPayload b)out.add(b);}
        return out;
    }

    /**
     * 0.4.163, the owner: "have you implemented the check for 'human' skins yet? my player skin is still displaying." 0.4.201, the
     * owner: "the skin layering over human minecraft skins is more than a little faulty. if you can't fix that confidently, just
     * give all players a house skin inside the house." Every reader wears the body inside the House, whatever their skin.
     */
    @GameTest(template="empty",batch="read_body163",timeoutTicks=2400)
    public static void everyReaderWearsTheBodyTheHouseReadInsideTheHouseOnly(GameTestHelper h){
        // The skin colours the default skins' tones and the faces drawn on a body are found by.
        for(int c:new int[]{0xf5d6c6,0xe0ac69,0xc68642,0x8d5524,0x5c3a21,0x3b2219})h.assertTrue(HouseBodies.skinColour(c>>16&255,c>>8&255,c&255),"every human skin tone reads as skin: "+Integer.toHexString(c));
        for(int c:new int[]{0x5ea948,0x3c3c3c,0xbebebe,0x4682dc,0x46825e,0x191919})h.assertTrue(!HouseBodies.skinColour(c>>16&255,c>>8&255,c&255),"greens, greys, blues and black do not: "+Integer.toHexString(c));
        var f=fixture(h);var p=player(h,f,"body_read");var q=player(h,f,"body_unread");var d=f.data();
        // The body follows the read; what isn't read takes the neutral choices.
        h.assertTrue(HouseBodies.body(d,p.getUUID()).equals(new HouseBodies.Body(0,0,0,-1,-1)),"an unread reader is a young adult in plain clothes with short hair, in their account's default colours");
        HouseRead.restart(p,AGE,"ANALOG");HouseRead.restart(p,HAIR,"BRAIDED_AND_OILED");HouseRead.restart(p,SELF,"FEM");
        h.assertTrue(HouseBodies.body(d,p.getUUID()).equals(new HouseBodies.Body(2,0,2,-1,-1)),"age and hair follow the read; the clothes wait for a settled presentation: "+HouseBodies.body(d,p.getUUID()));
        HouseRead.signal(p,SELF,"FEM",true);
        h.assertTrue(HouseBodies.body(d,p.getUUID()).equals(new HouseBodies.Body(2,2,2,-1,-1))&&HouseBodies.body(d,p.getUUID()).sheet().equals("older_fem_braids"),"settled, the clothes follow too: "+HouseBodies.body(d,p.getUUID()).sheet());
        // Every reader, and only inside the House.
        stand(p,f.out,f.origin,0,0,0);stand(q,f.out,f.origin,2,0,0);
        h.assertTrue(HouseBodies.worn(p)!=null&&HouseBodies.worn(p).sheet().equals("older_fem_braids")&&HouseBodies.worn(q)!=null&&HouseBodies.worn(q).sheet().equals("young_plain_short"),"inside the House every reader wears the body the House read: "+HouseBodies.worn(p)+" / "+HouseBodies.worn(q));
        bodies(p);bodies(q);HouseBodies.sync(p.server);
        for(var reader:List.of(p,q)){var sent=bodies(reader);h.assertTrue(sent.size()==1&&sent.getFirst().bodies().stream().anyMatch(e->e.reader().equals(p.getUUID())&&e.body().sheet().equals("older_fem_braids"))&&sent.getFirst().bodies().stream().anyMatch(e->e.reader().equals(q.getUUID())&&e.body().sheet().equals("young_plain_short")),"every reader there is told both bodies (other tests' readers in the House may be listed too): "+sent);}
        HouseBodies.sync(p.server);h.assertTrue(bodies(p).isEmpty(),"nothing is sent again until something changes");
        stand(p,h.getLevel(),h.absolutePos(BlockPos.ZERO).above(),0,0,0);
        h.assertTrue(HouseBodies.worn(p)==null,"outside the House their own skin returns");HouseBodies.sync(p.server);var after=bodies(q);
        h.assertTrue(after.size()==1&&after.getFirst().bodies().stream().noneMatch(e->e.reader().equals(p.getUUID()))&&after.getFirst().bodies().stream().anyMatch(e->e.reader().equals(q.getUUID())),"and everyone is told: "+after);
        stand(p,f.out,f.origin,0,0,0);
        try{HouseConfig.HOUSE_BODIES.set(false);h.assertTrue(HouseBodies.worn(p)==null&&HouseBodies.worn(q)==null,"the server option turns the House's body off for everyone");}finally{HouseConfig.HOUSE_BODIES.set(true);}
        // The tone drawn at the kitchen table colours the body, not the reader's own skin.
        String crayon=HouseReadKitchen.SKIN.stream().sorted().findFirst().orElseThrow();int drawn=Integer.parseInt(crayon.substring(1),16);
        HouseRead.restart(q,HouseRead.Trait.TONE,crayon);var toned=HouseBodies.worn(q);
        h.assertTrue(toned!=null&&toned.tone()==drawn&&toned.sheet().equals("young_plain_short"),"the drawn tone colours the House's body: "+toned);
        bodies(q);HouseBodies.sync(q.server);var told=bodies(q);
        h.assertTrue(told.size()==1&&told.getFirst().bodies().stream().anyMatch(e->e.reader().equals(q.getUUID())&&e.body().tone()==drawn),"every reader is told the body in that tone: "+told);
        stand(q,h.getLevel(),h.absolutePos(BlockPos.ZERO).above(),2,0,0);
        h.assertTrue(HouseBodies.worn(q)==null,"outside the House their own skin returns");
        // A hung picture is personal, survives a save, and reaches both observers through the native payload.
        HouseRead.see(p,HouseReadSites.Room.KITCHEN,t->{t.putBoolean("Hung",true);t.putInt("Hair",16);});
        HouseRead.see(q,HouseReadSites.Room.KITCHEN,t->{t.putBoolean("Hung",true);t.putInt("Hair",17);});
        var loaded=LabyrinthData.FACTORY.deserializer().apply(d.save(new CompoundTag(),f.in.registryAccess()),f.in.registryAccess());
        h.assertTrue(HouseBodies.body(loaded,p.getUUID()).hair()==HouseReadKitchen.rgb(16)&&HouseBodies.body(loaded,q.getUUID()).hair()==HouseReadKitchen.rgb(17),"the saved drawing keeps the two readers' hair colours apart");
        stand(p,f.out,f.origin,0,0,0);stand(q,f.out,f.origin,2,0,0);
        bodies(p);bodies(q);HouseBodies.sync(p.server);
        var observed=new HashMap<UUID,HouseBodiesPayload>();
        SceneReady.when(h,()->{
            for(var observer:List.of(p,q))for(var message:bodies(observer))observed.put(observer.getUUID(),message);
            for(var observer:List.of(p,q)){
                var message=observed.get(observer.getUUID());
                if(message==null||message.bodies().stream().noneMatch(e->e.reader().equals(p.getUUID())&&e.body().hair()==HouseReadKitchen.rgb(16))
                    ||message.bodies().stream().noneMatch(e->e.reader().equals(q.getUUID())&&e.body().hair()==HouseReadKitchen.rgb(17)))return "both drawn hair colours at "+observer.getGameProfile().getName();
            }
            return null;
        },2,100,h::succeed);
    }

    /** Every observation each room's clause can be written from: all its branches. */
    private static List<List<CompoundTag>> variants(){
        var waiting=new ArrayList<CompoundTag>(List.of(tag("First","paper","Kept","paper","Waited",true),tag("First","magazine","Kept","magazine","Waited",true),tag("First","glasses","Kept","glasses","Waited",true),tag("First","phone","Kept","phone","Waited",true),tag("First","tv","Kept","channels"),tag("First","tv","Kept","cart","Waited",true),tag("First","cooler","Kept","cart","Waited",true),tag("First","paper","Kept","chair","Waited",true),tag("First","glasses","Kept","paper","Waited",true),tag("First","phone","Waited",true),tag("First","cooler"),tag("Sat",true,"Waited",true),tag("Waited",true)));
        var bathroom=new ArrayList<CompoundTag>();for(int i=0;i<16;i++){bathroom.add(tag("Item",i,"Used",i,"LightOff",true));bathroom.add(tag("Item",i,"LightOff",i%3!=2));}
        bathroom.addAll(List.of(tag("Item",3,"Used",7,"LightOff",true),tag("Item",0,"Used",4,"Tap",true,"LightOff",true),tag("Item",11,"Used",11,"Tap",true,"LightOff",true),tag("Used",2),tag("Untouched",true,"LightOff",true),tag("Tap",true)));
        var coatroom=new ArrayList<CompoundTag>();for(String coat:new String[]{"wool","trench","barn"})for(String mirror:new String[]{"","looked","turned_after","covered_after"})coatroom.add(tag("Coat",coat,"Mirror",mirror));
        coatroom.addAll(List.of(tag("Coat","trench","Boots","trench"),tag("Coat","wool","Boots","trench","Mixed",true),tag("Boots","barn"),tag("Coat","barn","Mirror","turned_before","MirrorFirst",true),tag("Mirror","covered_before","MirrorFirst",true)));
        var shelter=new ArrayList<CompoundTag>();for(String stood:new String[]{"man","woman","middle","lantern"})for(boolean song:new boolean[]{false,true})shelter.add(tag("Stood",stood,"Song",song));for(String looked:new String[]{"man","woman","both"})shelter.add(tag("Looked",looked));
        var porch=new ArrayList<CompoundTag>(List.of(tag("First","in"),tag("First","in","Table",true),tag("First","lattice"),tag("First","lattice","Hidden",true),tag("First","window"),tag("First","window","Hidden",true),tag("First","road"),tag("First","road","Trees",true),tag("Out","kitchen"),tag("Out","gate"),tag("Out","road")));
        return List.of(waiting,bathroom,coatroom,shelter,porch);
    }
    private static void reads(GameTestHelper h,CompoundTag seen,boolean older,String home){
        var clauses=HouseReadProse.clauses(seen,older);String text=HouseReadProse.opening(clauses,HouseReadProse.close(home));String body=text.split("\n\n")[0];
        h.assertTrue(!clauses.isEmpty()&&!text.isEmpty(),"a night with rooms in it has an opening: "+seen);
        var sentences=body.split("(?<=\\.) ");int expected=clauses.size()>2&&clauses.getFirst().room()<HouseReadProse.COATROOM?2:1;
        h.assertTrue(sentences.length==expected,"one breath, or two from the hall on: "+body);
        for(String sentence:sentences)h.assertTrue(Character.isUpperCase(sentence.charAt(0))&&sentence.endsWith(".")&&!sentence.substring(0,sentence.length()-1).contains("."),"each sentence begins and ends cleanly: "+sentence);
        h.assertTrue(!body.contains("  ")&&!body.contains(" ,")&&!body.contains(",,")&&!body.contains("..")&&!body.contains("and and"),"no seams in the stitching: "+body);
        for(var c:clauses)h.assertTrue(body.contains(c.phrase())||c.locator()!=null&&body.contains(c.phrase().replace(c.locator(),"")),"every room's clause is there, in its place: "+c.phrase());
        int last=-1;for(var c:clauses){int at=body.indexOf(c.locator()!=null&&!body.contains(c.phrase())?c.phrase().replace(c.locator(),""):c.phrase());h.assertTrue(at>last,"the rooms come in their own order: "+body);last=at;}
        h.assertTrue(!GENDERED.matcher(text).find(),"the House's own writing never genders the reader: "+text);
        for(String page:HouseReadProse.pages(text))h.assertTrue(page.length()<=180&&!page.isBlank(),"each page fits a book page: "+page);
        h.assertTrue(String.join(" ",HouseReadProse.pages(text)).replaceAll("\\s+"," ").equals(text.replaceAll("\\s+"," ")),"pagination keeps every word");
    }

    @GameTest(template="empty",batch="read_logic",timeoutTicks=400)
    public static void theReadSettlesOnAgreementAndEveryNightReadsAsOneBreath(GameTestHelper h){
        var f=fixture(h);var p=player(h,f,"logic_reader");var q=player(h,f,"logic_other");
        // Strengths: a second never stands alone, agreement settles, disagreement is uncertain and the next decides.
        HouseRead.signal(p,AGE,"ANALOG",true);h.assertTrue(raw(p,AGE).strength()==HouseRead.Strength.UNKNOWN,"a second signal never stands alone");
        HouseRead.signal(p,AGE,"ANALOG",false);h.assertTrue(raw(p,AGE).equals(new HouseRead.Category("ANALOG",HouseRead.Strength.TENTATIVE))&&HouseRead.category(p,AGE).isPresent(),"one signal is tentative");
        HouseRead.signal(p,AGE,"ANALOG",true);h.assertTrue(raw(p,AGE).strength()==HouseRead.Strength.SETTLED,"two that agree settle it");
        HouseRead.signal(p,HAIR,"WRAPPED",false);HouseRead.signal(p,HAIR,"BRUSHED_DRY",true);h.assertTrue(raw(p,HAIR).strength()==HouseRead.Strength.UNCERTAIN&&HouseRead.hair(p,false).isEmpty()&&HouseRead.category(p,HAIR).isEmpty(),"two that disagree are uncertain, and read as unknown");
        HouseRead.signal(p,HAIR,"BRUSHED_DRY",true);h.assertTrue(raw(p,HAIR).equals(new HouseRead.Category("BRUSHED_DRY",HouseRead.Strength.SETTLED)),"the next decides, settled when seen twice");
        HouseRead.signal(p,HOME,"HAVEN",false);HouseRead.signal(p,HOME,"DANGER",true);HouseRead.signal(p,HOME,"RUNAWAY",true);h.assertTrue(raw(p,HOME).equals(new HouseRead.Category("RUNAWAY",HouseRead.Strength.TENTATIVE)),"a third, different signal decides tentatively");
        HouseRead.signal(p,SELF,"FEM",false);HouseRead.restart(p,SELF,"UNSEEN");h.assertTrue(raw(p,SELF).equals(new HouseRead.Category("UNSEEN",HouseRead.Strength.TENTATIVE))&&HouseRead.signals(p,SELF)==1,"a room revising its own first instinct starts the trait again");
        HouseRead.signal(p,DRAWN_TO,"NOT_A_READ",false);h.assertTrue(raw(p,DRAWN_TO).strength()==HouseRead.Strength.UNKNOWN,"an unknown value is never stored");
        h.assertTrue(raw(q,AGE).strength()==HouseRead.Strength.UNKNOWN&&HouseRead.seen(f.data(),q.getUUID()).isEmpty(),"another reader's record is untouched");
        // The server option: a trait turned off is never inferred and its saved read is ignored.
        HouseRead.signal(q,DRAWN_TO,"WOMEN",false);HouseRead.signal(q,DRAWN_TO,"WOMEN",true);
        if(HouseConfig.SPEC.isLoaded()){
            HouseConfig.READ_DRAWN_TO.set(false);try{HouseRead.signal(p,DRAWN_TO,"MEN",false);h.assertTrue(HouseRead.signals(p,DRAWN_TO)==0&&HouseRead.drawnTo(q).isEmpty()&&HouseRead.category(p,AGE).isPresent(),"with who a reader is drawn to turned off, nothing about it is read or used; the rest still is");}finally{HouseConfig.READ_DRAWN_TO.set(true);}
            HouseConfig.READ_READERS.set(false);try{HouseRead.signal(q,HOME,"HAVEN",false);h.assertTrue(HouseRead.signals(q,HOME)==0&&HouseRead.category(p,AGE).isEmpty(),"with inference off nobody is read");}finally{HouseConfig.READ_READERS.set(true);}
        }
        h.assertTrue(HouseRead.drawnTo(q).equals("WOMEN"),"turned back on, the kept read returns");
        f.reload();var d=f.data();h.assertTrue(HouseRead.raw(d,p.getUUID(),AGE).strength()==HouseRead.Strength.SETTLED,"the read survives a saved-data reload");
        // The account opening: the owner's own example night, then every combination of rooms and every branch of every room.
        var owner=tag();owner.put("waiting",tag("First","paper","Kept","paper","Waited",true));owner.put("bathroom",tag("Item",0,"Used",0,"LightOff",true));owner.put("coatroom",tag("Coat","trench"));owner.put("shelter",tag("Stood","woman","Song",true));owner.put("porch",tag("First","in"));
        h.assertTrue(HouseReadProse.opening(owner,false,"").equals(OWNER),"the owner's night reads exactly as the owner wrote it: "+HouseReadProse.opening(owner,false,""));
        h.assertTrue(HouseReadProse.opening(owner,true,"HAVEN").contains("stood by the woman under the eaves")&&HouseReadProse.opening(owner,true,"HAVEN").endsWith(HouseReadProse.close("HAVEN")),"an older reader's stranger is the woman, and HOME closes the opening");
        var all=variants();String[] keys={"waiting","bathroom","coatroom","shelter","porch"};String[] homes={"","HAVEN","DANGER","RUNAWAY"};
        for(int mask=1;mask<32;mask++){var seen=new CompoundTag();for(int r=0;r<5;r++)if((mask&1<<r)!=0)seen.put(keys[r],all.get(r).get(mask%all.get(r).size()));reads(h,seen,mask%3==0,homes[mask%4]);}
        for(int r=0;r<5;r++)for(var v:all.get(r)){var seen=owner.copy();seen.put(keys[r],v);reads(h,seen,r==3,homes[r%4]);var alone=new CompoundTag();alone.put(keys[r],v);reads(h,alone,false,"");}
        h.assertTrue(HouseReadProse.opening(new CompoundTag(),false,"HAVEN").isEmpty()&&HouseReadProse.pages("").isEmpty(),"a reader the House could not read keeps today's opening");
        // The account itself: two readers with different nights open differently; an unread reader's opens as today.
        night(d,p.getUUID(),owner);var other=owner.copy();other.put("waiting",tag("First","phone","Kept","phone","Waited",true));other.put("coatroom",tag("Coat","wool","Mirror","turned_after"));other.put("porch",tag("First","road","Trees",true));night(d,q.getUUID(),other);
        var first=WitnessAccount.book(d,p.getUUID(),"reader",false).get(DataComponents.WRITTEN_BOOK_CONTENT).pages().getFirst().raw().getString();var second=WitnessAccount.book(d,q.getUUID(),"other",false).get(DataComponents.WRITTEN_BOOK_CONTENT).pages().getFirst().raw().getString();
        var unread=WitnessAccount.book(d,new UUID(159,1),"unread",false).get(DataComponents.WRITTEN_BOOK_CONTENT).pages().getFirst().raw().getString();
        h.assertTrue(first.startsWith("You read the local page")&&!first.equals(second)&&unread.startsWith("AN ACCOUNT"),"two friends' accounts open with their own nights; an unread one opens as before");
        // The House of Leaves: unchanged with no record, and two readers' leaves differ where the read writes them.
        var facts=List.of(StaircaseProse.fact("walked",9000,"").orElseThrow(),StaircaseProse.fact("bread",40,"").orElseThrow(),StaircaseProse.fact("deaths",3,"").orElseThrow(),StaircaseProse.fact("manor",4,"").orElseThrow());
        var a=new StaircaseProse.Read(3,"trench","","woman",true,false,"in","kitchen","HAVEN");var b=new StaircaseProse.Read(9,"wool","turned_after","lantern",false,true,"road","road","RUNAWAY");
        var endings=new HashSet<String>();
        for(long seed=0;seed<16;seed++){
            var plain=StaircaseProse.compose("reader",facts,seed);h.assertTrue(plain.equals(StaircaseProse.compose("reader",facts,seed,StaircaseProse.Read.NONE)),"with no read the book is today's book");
            var withA=StaircaseProse.compose("reader",facts,seed,a);var withB=StaircaseProse.compose("reader",facts,seed,b);
            h.assertTrue(withA.leaves().get(1).contains("the scalp oil")&&withA.leaves().get(1).contains("the trench coat")&&withA.leaves().get(2).contains("beside the girl")&&withA.leaves().get(3).contains("through the screen door"),"the hands, the eaves and the door are the reader's own: "+withA.leaves());
            h.assertTrue(withB.leaves().get(1).contains("turned the glass")||withB.leaves().get(1).contains("pocket comb"),"another reader's hands are their own");h.assertTrue(withB.leaves().get(2).contains("lantern")&&withB.leaves().get(3).contains("gravel"),"and so are their eaves and their door");
            h.assertTrue(!withA.leaves().get(4).equals(plain.leaves().get(4))&&!withA.leaves().get(4).equals(withB.leaves().get(4)),"the last leaf changes with home");endings.add(withA.voice()+":"+withA.leaves().get(4));
            for(var story:List.of(withA,withB))for(String leaf:story.leaves())h.assertTrue(!GENDERED.matcher(leaf).find(),"the book never genders the reader: "+leaf);
            // 0.4.373: the narrator follows AGE when it is known: the ledger, the letter, the witness or the survey; otherwise the seed's own.
            h.assertTrue(StaircaseProse.compose("reader",facts,seed,a,"").equals(withA),"with no age read the voice is the seed's");
            h.assertTrue(StaircaseProse.compose("reader",facts,seed,a,"ANALOG").voice()==StaircaseProse.Voice.LEDGER&&StaircaseProse.compose("reader",facts,seed,a,"TRANSITIONAL").voice()==StaircaseProse.Voice.LETTER,"an older reader's book is a ledger, a middle reader's a letter");
            var young=StaircaseProse.compose("reader",facts,seed,a,"DIGITAL").voice();h.assertTrue(young==StaircaseProse.Voice.WITNESS||young==StaircaseProse.Voice.SURVEY,"a younger reader's book is a witness or a survey: "+young);
            if(withA.voice()==StaircaseProse.Voice.WITNESS||withA.voice()==StaircaseProse.Voice.SURVEY)h.assertTrue(young==withA.voice(),"and the one the seed drew, when it is one of those");
        }
        h.assertTrue(StaircaseAccount.read(d,p.getUUID()).routine()==0&&StaircaseAccount.read(d,p.getUUID()).door().equals("in")&&StaircaseAccount.read(d,new UUID(159,1)).equals(StaircaseProse.Read.NONE),"the book takes only the reader's own observations");
        // The House's version of the reader, sent only to that reader.
        HouseRead.restart(q,SELF,"MASC");HouseRead.signal(q,SELF,"MASC",true);HouseRead.restart(q,AGE,"ANALOG");var look=HouseReadLook.of(q);
        h.assertTrue(look.coat().equals("wool")&&look.glasses()&&!look.unseen(),"a settled presentation wears the coat taken; an older read wears glasses: "+look);
        HouseRead.restart(q,SELF,"UNSEEN");h.assertTrue(HouseReadLook.of(q).unseen()&&HouseReadLook.of(q).coat().equals("wool"),"a reader the glass did not agree with keeps the coat there, and has no face");
        looks(p);looks(q);HouseReadLook.send(q);long toQ=looks(q),toP=looks(p);h.assertTrue(toQ==1&&toP==0,"a reader's look goes only to their own client: "+toQ+" / "+toP);
        // A settled RUNAWAY is dealt roads and open air twice as often; nothing else changes.
        int before=LabyrinthDealer.dealWeight(d,q.getUUID(),LabyrinthPlace.PLAIN),indoor=LabyrinthDealer.dealWeight(d,q.getUUID(),LabyrinthPlace.HARRIGAN);
        HouseRead.restart(q,HOME,"RUNAWAY");h.assertTrue(LabyrinthDealer.dealWeight(d,q.getUUID(),LabyrinthPlace.PLAIN)==before,"a tentative read changes no deal");
        HouseRead.signal(q,HOME,"RUNAWAY",true);h.assertTrue(LabyrinthDealer.dealWeight(d,q.getUUID(),LabyrinthPlace.PLAIN)==before*2&&LabyrinthDealer.dealWeight(d,q.getUUID(),LabyrinthPlace.HARRIGAN)==indoor,"settled, the road and open air come up twice as often");
        h.succeed();
    }

    @GameTest(template="empty",batch="read_eaves",timeoutTicks=4000)
    public static void standingBesideTheWomanThroughTheSongReadsItAndTheStrangersAreTheReadersAge(GameTestHelper h){
        var f=fixture(h);var p=player(h,f,"eaves_reader");var at=f.origin.offset(0,0,-5);f.chunks.hold(f.in,new AABB(at).inflate(8));BlockPos[] b={null};LabyrinthData.Door[] from={null};
        HouseRead.signal(p,AGE,"ANALOG",false);
        h.onEachTick(()->{transition(p);if(b[0]!=null&&visit(p,HouseReadSites.Room.SHELTER).hasUUID("Woman")&&f.in.getEntity(visit(p,HouseReadSites.Room.SHELTER).getUUID("Woman")) instanceof LiteraryActor w)p.lookAt(EntityAnchorArgument.Anchor.EYES,w.getEyePosition());});
        h.startSequence().thenWaitUntil(()->h.assertTrue(f.chunks.ready(),"source loaded")).thenExecute(()->{from[0]=source(f);stand(p,f.in,at,.5,0,2);HouseReadSites.prepare(p,HouseReadSites.Room.SHELTER);})
          .thenWaitUntil(()->h.assertTrue(ready(p,HouseReadSites.Room.SHELTER),"the shelter is built"))
          .thenExecute(()->{b[0]=HouseReadSites.base(p.server,p.getUUID(),HouseReadSites.Room.SHELTER);f.chunks.hold(f.in,HouseReadRooms.bounds(b[0],HouseReadSites.Room.SHELTER));seed(p,HouseReadSites.Room.SHELTER,from[0]);stand(p,f.in,b[0],8,0,-8.5);})
          .thenWaitUntil(()->h.assertTrue(visit(p,HouseReadSites.Room.SHELTER).hasUUID("Woman")&&visit(p,HouseReadSites.Room.SHELTER).hasUUID("Man")&&f.in.getEntity(visit(p,HouseReadSites.Room.SHELTER).getUUID("Woman"))!=null&&f.in.getEntity(visit(p,HouseReadSites.Room.SHELTER).getUUID("Man"))!=null,"both strangers are there"))
          .thenExecute(()->{var t=visit(p,HouseReadSites.Room.SHELTER);for(String key:List.of("Man","Woman")){var a=(LiteraryActor)f.in.getEntity(t.getUUID(key));f.extras.add(a);h.assertTrue(a.phase()==HouseReadShelter.phase(2,false),"an older reader's strangers are older too");}})
          .thenWaitUntil(()->h.assertTrue(visit(p,HouseReadSites.Room.SHELTER).getInt("SongAge")>=900,"the whole song plays"))
          .thenExecute(()->{
              var seen=HouseRead.seen(f.data(),p.getUUID()).getCompound("shelter");var read=raw(p,DRAWN_TO);
              h.assertTrue(seen.getString("Looked").equals("woman")&&seen.getString("Stood").equals("woman")&&seen.getBoolean("Song"),"her share of the reader's gaze and time, and staying beside her to the end, are kept: "+seen);
              h.assertTrue(read.equals(new HouseRead.Category("WOMEN",HouseRead.Strength.SETTLED))&&HouseRead.drawnTo(p).equals("WOMEN"),"the first share and the song's end agree and settle it: "+read);
              var woman=(LiteraryActor)f.in.getEntity(visit(p,HouseReadSites.Room.SHELTER).getUUID("Woman"));h.assertTrue(woman.phase()==HouseReadShelter.phase(2,true),"she gives the reader her half-smile");
              h.assertTrue(HouseReadProse.opening(f.data(),p.getUUID()).equals("Under the eaves, you stood by the woman until the song finished."),"the account says who the reader stood by, by the reader's age: "+HouseReadProse.opening(f.data(),p.getUUID()));
          }).thenSucceed();
    }

    @GameTest(template="empty",batch="read_yard",timeoutTicks=6000)
    public static void thePorchReadsWhatEachReaderDoesFirstWhenTheWhistleBlows(GameTestHelper h){
        var f=fixture(h);var in=player(h,f,"yard_in");var hid=player(h,f,"yard_hid");var ran=player(h,f,"yard_ran");var readers=List.of(in,hid,ran);var at=f.origin.offset(0,0,-5);f.chunks.hold(f.in,new AABB(at).inflate(8));Map<UUID,BlockPos> base=new HashMap<>();LabyrinthData.Door[] from={null};
        h.onEachTick(()->readers.forEach(HouseReadReaderTests::transition));
        var sequence=h.startSequence().thenWaitUntil(()->h.assertTrue(f.chunks.ready(),"source loaded")).thenExecute(()->{from[0]=source(f);for(var p:readers){stand(p,f.in,at,.5,0,2);HouseReadSites.prepare(p,HouseReadSites.Room.PORCH);}});
        for(var p:readers)sequence.thenWaitUntil(()->h.assertTrue(ready(p,HouseReadSites.Room.PORCH),"each reader's own yard is built"));
        sequence.thenExecute(()->{for(var p:readers){var b=HouseReadSites.base(p.server,p.getUUID(),HouseReadSites.Room.PORCH);base.put(p.getUUID(),b);f.chunks.hold(f.out,HouseReadRooms.bounds(b,HouseReadSites.Room.PORCH));seed(p,HouseReadSites.Room.PORCH,from[0]);stand(p,f.out,b,-9.5,0,2.5);}})
          .thenWaitUntil(()->h.assertTrue(readers.stream().allMatch(p->visit(p,HouseReadSites.Room.PORCH).contains("Whistle")),"reaching the swing set brings the whistle at once"))
          .thenExecute(()->{stand(in,f.out,base.get(in.getUUID()),.5,3,-12.5);stand(hid,f.out,base.get(hid.getUUID()),.5,0,-5);stand(ran,f.out,base.get(ran.getUUID()),13.5,0,-20);})
          .thenIdle(5).thenExecute(()->{
              h.assertTrue(raw(in,HOME).equals(new HouseRead.Category("HAVEN",HouseRead.Strength.TENTATIVE)),"going in when the whistle blows is a haven, tentatively");
              h.assertTrue(raw(hid,HOME).equals(new HouseRead.Category("DANGER",HouseRead.Strength.TENTATIVE)),"ducking under the porch is danger, tentatively");
              h.assertTrue(raw(ran,HOME).equals(new HouseRead.Category("RUNAWAY",HouseRead.Strength.TENTATIVE)),"walking down the gravel to the road is running, tentatively");
              stand(ran,f.out,base.get(ran.getUUID()),13.5,0,-30.5);
          }).thenIdle(3).thenExecute(()->h.assertTrue(raw(ran,HOME).equals(new HouseRead.Category("RUNAWAY",HouseRead.Strength.SETTLED)),"past the mailbox into the trees without turning back settles it"))
          .thenWaitUntil(()->h.assertTrue(visit(hid,HouseReadSites.Room.PORCH).getBoolean("LightsOut"),"the kitchen light goes off over the hidden reader"))
          .thenExecute(()->{
              h.assertTrue(raw(hid,HOME).equals(new HouseRead.Category("DANGER",HouseRead.Strength.SETTLED)),"still hidden when the light goes off settles it");
              h.assertTrue(HouseReadProse.opening(f.data(),hid.getUUID()).endsWith(HouseReadProse.close("DANGER"))&&HouseReadProse.opening(f.data(),ran.getUUID()).contains("walked down the gravel to the road when the whistle blew and kept on past the mailbox into the trees without looking back"),"each account recites that reader's own yard, and closes with what home was");
              h.assertTrue(StaircaseAccount.read(f.data(),ran.getUUID()).door().equals("road")&&StaircaseAccount.read(f.data(),in.getUUID()).door().equals("in"),"and each book's door is theirs");
              h.assertTrue(LabyrinthDealer.dealWeight(f.data(),ran.getUUID(),LabyrinthPlace.PLAIN)==2*LabyrinthDealer.dealWeight(f.data(),in.getUUID(),LabyrinthPlace.PLAIN),"the reader who took the road is dealt the open air more often");
          }).thenSucceed();
    }

    /**
     * 0.4.764 (the owner, November 25: "Something should immediately attract the reader and beckon them inside - a silhouette through
     * the window - it should seem simultaneously comforting and dangerous ... allow players their own interpretation of danger or
     * safety."): the porch read two ways. A shape at the kitchen window, a small one upstairs, one in the front-room chair, one next
     * door and a dog, all this reader's; ten lines said once each; the truck at ninety seconds and the doorway after it; boots overhead
     * and the plate in the oven for the reader under the porch; and what each did with it kept beside the read, which is unchanged.
     */
    @GameTest(template="empty",batch="read_evening",timeoutTicks=8000)
    public static void thePorchEveningIsReadTwoWaysAndEachReaderKeepsWhatTheyDidWithIt(GameTestHelper h){
        var f=fixture(h);var in=player(h,f,"evening_in");var hid=player(h,f,"evening_hid");var readers=List.of(in,hid);long[] air={0,0};var at=f.origin.offset(0,0,-5);f.chunks.hold(f.in,new AABB(at).inflate(8));Map<UUID,BlockPos> base=new HashMap<>();LabyrinthData.Door[] from={null};
        h.onEachTick(()->readers.forEach(HouseReadReaderTests::transition));
        var sequence=h.startSequence().thenWaitUntil(()->h.assertTrue(f.chunks.ready(),"source loaded")).thenExecute(()->{from[0]=source(f);for(var p:readers){stand(p,f.in,at,.5,0,2);HouseReadSites.prepare(p,HouseReadSites.Room.PORCH);}});
        for(var p:readers)sequence.thenWaitUntil(()->h.assertTrue(ready(p,HouseReadSites.Room.PORCH),"each reader's own yard is built"));
        sequence.thenExecute(()->{for(var p:readers){var b=HouseReadSites.base(p.server,p.getUUID(),HouseReadSites.Room.PORCH);base.put(p.getUUID(),b);f.chunks.hold(f.out,HouseReadRooms.bounds(b,HouseReadSites.Room.PORCH));seed(p,HouseReadSites.Room.PORCH,from[0]);stand(p,f.out,b,.5,0,9.5);}})
          .thenWaitUntil(()->h.assertTrue(readers.stream().allMatch(p->visit(p,HouseReadSites.Room.PORCH).hasUUID("Cook")&&visit(p,HouseReadSites.Room.PORCH).hasUUID("Dog")&&visit(p,HouseReadSites.Room.PORCH).hasUUID("Small")),"each yard has its own shapes and its own dog"))
          .thenExecute(()->{
              var b=base.get(in.getUUID());var cook=(LiteraryActor)f.out.getEntity(visit(in,HouseReadSites.Room.PORCH).getUUID("Cook"));
              h.assertTrue(cook!=null&&cook.role()==LiteraryActor.SILHOUETTE&&cook.phase()==HouseReadPorch.COOK&&cook.owner().orElse(null).equals(in.getUUID()),"the one who cooked is a shape bound to its reader");
              h.assertTrue(cook.position().distanceTo(Vec3.atLowerCornerOf(b).add(-1.5,3,-9.75))<.6&&cook.gesture()==HouseReadPorch.CHOP,"before the whistle it stands at the counter behind the kitchen window, working: "+cook.position()+" "+cook.gesture());
              h.assertTrue(!cook.broadcastToPlayer(hid),"and nobody else's game is sent it");
              h.assertTrue(!visit(in,HouseReadSites.Room.PORCH).contains("Whistle"),"nothing calls yet");
              // 0.4.766: the strap on its nail by the door and the small shoes on the top step.
              h.assertTrue(isPart(f.out,b.offset(HouseReadPorch.STRAP_AT),HouseReadPropBlock.Part.STRAP)&&isPart(f.out,b.offset(HouseReadPorch.SHOES_AT),HouseReadPropBlock.Part.SHOES),"the strap hangs by the door and the shoes are on the top step");
              // 0.4.767: a stair's upper tread is its back half, so shoes standing on it end there; and they stop nobody on the way up.
              var shoes=b.offset(HouseReadPorch.SHOES_AT);var worn=f.out.getBlockState(shoes);
              h.assertTrue(worn.getShape(f.out,shoes).max(net.minecraft.core.Direction.Axis.Z)<=.5&&worn.getCollisionShape(f.out,shoes).isEmpty(),"the shoes stand wholly on the upper tread and are stepped past: "+worn.getShape(f.out,shoes).bounds());
              h.assertTrue(!isPart(f.out,b.offset(HouseReadPorch.MILK_AT),HouseReadPropBlock.Part.MILK),"and no milk is poured yet");
          })
          .thenWaitUntil(()->{particles(in,air);h.assertTrue(air[0]>0&&air[1]>0,"fireflies over the yard, and the moths at the bulb, are sent to the reader: "+air[0]+" fireflies, "+air[1]+" moths");})
          .thenWaitUntil(()->h.assertTrue(readers.stream().allMatch(p->visit(p,HouseReadSites.Room.PORCH).contains("Whistle")),"six seconds in, the whistle"))
          .thenExecute(()->{var cook=(LiteraryActor)f.out.getEntity(visit(in,HouseReadSites.Room.PORCH).getUUID("Cook"));h.assertTrue(cook.gesture()!=HouseReadPorch.CHOP,"at the whistle the knife stops and the head comes up");})
          .thenWaitUntil(()->h.assertTrue(visit(in,HouseReadSites.Room.PORCH).getCompound("Said").getBoolean(HouseReadPorch.SEE_YOU),"twenty seconds stood still on the lawn: I can see you out there"))
          .thenExecute(()->{
              // Under the porch for one; the other waits on in the yard.
              stand(hid,f.out,base.get(hid.getUUID()),.5,0,-5);
              var v=visit(in,HouseReadSites.Room.PORCH);h.assertTrue(v.getCompound("Said").getAllKeys().stream().allMatch(k->k.equals(HouseReadPorch.SEE_YOU)||k.equals(HouseReadPorch.AGAIN)),"each line once, and only what was earned: "+v.getCompound("Said"));
              v.putInt("Age",HouseReadPorch.TRUCK-2);})
          .thenWaitUntil(()->h.assertTrue(visit(hid,HouseReadSites.Room.PORCH).getCompound("Said").getBoolean(HouseReadPorch.OVEN),"under the porch when the window closes: boots overhead, then the plate is in the oven"))
          .thenWaitUntil(()->h.assertTrue(visit(hid,HouseReadSites.Room.PORCH).getBoolean("LightsOut"),"and then the lights go"))
          .thenExecute(()->h.assertTrue(raw(hid,HOME).equals(new HouseRead.Category("DANGER",HouseRead.Strength.SETTLED)),"the read is still only the answer"))
          .thenWaitUntil(()->h.assertTrue(visit(in,HouseReadSites.Room.PORCH).getCompound("Said").getBoolean(HouseReadPorch.HOME),"ninety seconds still outside: headlights, a door, boots, and look who's home"))
          .thenExecute(()->{var v=visit(in,HouseReadSites.Room.PORCH);h.assertTrue(!visit(hid,HouseReadSites.Room.PORCH).contains("Truck"),"no truck for the reader whose evening already ended");v.putInt("Age",v.getInt("Truck")+HouseReadPorch.DOORWAY_AFTER-2);})
          .thenWaitUntil(()->h.assertTrue(visit(in,HouseReadSites.Room.PORCH).getString("CookAt").equals("door"),"thirty seconds after it the one who cooked comes to the door"))
          .thenExecute(()->{var b=base.get(in.getUUID());h.assertTrue(f.out.getBlockState(b.offset(HouseReadRooms.SCREEN)).getValue(DoorBlock.OPEN),"and the screen door stands open");stand(in,f.out,b,.5,0,.5);})
          .thenWaitUntil(()->h.assertTrue(visit(in,HouseReadSites.Room.PORCH).getCompound("Said").getBoolean(HouseReadPorch.THERE),"the bottom step: there you are"))
          .thenExecute(()->stand(in,f.out,base.get(in.getUUID()),.5,3,-12.5))
          .thenWaitUntil(()->h.assertTrue(visit(in,HouseReadSites.Room.PORCH).getCompound("Said").getBoolean(HouseReadPorch.SHUT),"in through the door: shut it behind you"))
          .thenExecute(()->{var b=base.get(in.getUUID());HouseReadPorch.openScreen(in,b,false);})
          .thenWaitUntil(()->h.assertTrue(HouseRead.seen(f.data(),in.getUUID()).getCompound("porch").getBoolean("Shut"),"shutting it is kept"))
          .thenWaitUntil(()->h.assertTrue(visit(in,HouseReadSites.Room.PORCH).getBoolean("Milk")&&isPart(f.out,base.get(in.getUUID()).offset(HouseReadPorch.MILK_AT),HouseReadPropBlock.Part.MILK),"a while after coming in, sat or not, a glass of milk is set down by the plate"))
          .thenExecute(()->h.assertTrue(!isPart(f.out,base.get(hid.getUUID()).offset(HouseReadPorch.MILK_AT),HouseReadPropBlock.Part.MILK),"and only for the reader who came in"))
          .thenExecute(()->{
              h.assertTrue(raw(in,HOME).equals(new HouseRead.Category("HAVEN",HouseRead.Strength.TENTATIVE)),"going in is still a haven, however late");
              var porch=HouseReadProse.porch(HouseRead.seen(f.data(),in.getUUID()).getCompound("porch"));
              h.assertTrue(porch.contains("once somebody had come to the door for you")&&porch.contains("shut the screen door behind you"),"the account says when and what, and draws nothing from it: "+porch);
              var dog=f.out.getEntity(visit(hid,HouseReadSites.Room.PORCH).getUUID("Dog"));h.assertTrue(dog instanceof net.minecraft.world.entity.animal.Wolf w&&w.isInSittingPose()&&!w.isTame(),"the dog went under the porch at the whistle and lay down, and is nobody's");
              for(var line:HouseReadPorch.LINES)h.assertTrue(!line.contains("you're")&&!line.matches(".*\\b(honey|sweetheart|kiddo|mom|dad)\\b.*"),"no line says who the speaker is to the reader: "+line);
          }).thenSucceed();
    }

    /**
     * 0.4.794, the owner: "let the player pet the puppy by right clicking". A right click on the dog reaches the server as it does from
     * a real client, the interaction at a point first: the reader's hand pats it, once however the click arrives; it turns to them and
     * stays put for the pat, and once the pat is over it goes back to following them. The pat is kept beside the read.
     */
    @GameTest(template="empty",batch="read_pet",timeoutTicks=3000)
    public static void thePorchDogIsPettedByHand(GameTestHelper h){
        var f=fixture(h);var p=player(h,f,"petter");var at=f.origin.offset(0,0,-5);f.chunks.hold(f.in,new AABB(at).inflate(8));BlockPos[] base={null};LabyrinthData.Door[] from={null};Vec3[] held={null};
        h.onEachTick(()->transition(p));
        java.util.function.Supplier<net.minecraft.world.entity.animal.Wolf> dog=()->{var v=visit(p,HouseReadSites.Room.PORCH);return v.hasUUID("Dog")&&f.out.getEntity(v.getUUID("Dog")) instanceof net.minecraft.world.entity.animal.Wolf w?w:null;};
        java.util.function.Supplier<Long> pats=()->visit(p,HouseReadSites.Room.PORCH).getList("Actions",net.minecraft.nbt.Tag.TAG_STRING).stream().filter(s->s.getAsString().equals("petted the dog")).count();
        h.startSequence().thenWaitUntil(()->h.assertTrue(f.chunks.ready(),"source loaded")).thenExecute(()->{from[0]=source(f);stand(p,f.in,at,.5,0,2);HouseReadSites.prepare(p,HouseReadSites.Room.PORCH);})
          .thenWaitUntil(()->h.assertTrue(ready(p,HouseReadSites.Room.PORCH),"the yard is built"))
          .thenExecute(()->{base[0]=HouseReadSites.base(p.server,p.getUUID(),HouseReadSites.Room.PORCH);f.chunks.hold(f.out,HouseReadRooms.bounds(base[0],HouseReadSites.Room.PORCH));seed(p,HouseReadSites.Room.PORCH,from[0]);visit(p,HouseReadSites.Room.PORCH).putInt("WhistleAgain",1_000_000);stand(p,f.out,base[0],-1.5,0,6.5);})
          .thenWaitUntil(()->{var w=dog.get();h.assertTrue(w!=null&&w.distanceTo(p)<2.6,"the dog comes to the reader in the yard (the whistle held off): "+(w==null?"none":w.position()));})
          .thenExecute(()->{var w=dog.get();
              p.connection.handleInteract(net.minecraft.network.protocol.game.ServerboundInteractPacket.createInteractionPacket(w,false,InteractionHand.MAIN_HAND,new Vec3(0,.5,0)));
              h.assertTrue(HouseReadPorch.petting(w),"a right click on the dog pats it");
              var d=p.position().subtract(w.position());float toward=(float)(net.minecraft.util.Mth.atan2(-d.x,d.z)*net.minecraft.util.Mth.RAD_TO_DEG);
              h.assertTrue(Math.abs(net.minecraft.util.Mth.wrapDegrees(w.getYHeadRot()-toward))<15,"it turns to the reader: "+w.getYHeadRot()+" to "+toward);
              h.assertTrue(pats.get()==1,"the pat kept beside the read");
              // The plain interaction too, as a client that sends both would: still one pat.
              p.connection.handleInteract(net.minecraft.network.protocol.game.ServerboundInteractPacket.createInteractionPacket(w,false,InteractionHand.MAIN_HAND));
              h.assertTrue(pats.get()==1,"one pat for one click: "+pats.get());
              held[0]=w.position();stand(p,f.out,base[0],3.5,0,7.5);})
          .thenIdle(HouseReadPorch.PAT-8)
          .thenExecute(()->{var w=dog.get();h.assertTrue(HouseReadPorch.petting(w)&&w.position().distanceTo(held[0])<.05,"it stays put for the pat: "+w.position()+" from "+held[0]);})
          .thenWaitUntil(()->{var w=dog.get();h.assertTrue(!HouseReadPorch.petting(w)&&w.distanceTo(p)<2.6,"the pat over, it follows the reader again: "+w.position());})
          .thenExecute(()->{var w=dog.get();p.connection.handleInteract(net.minecraft.network.protocol.game.ServerboundInteractPacket.createInteractionPacket(w,false,InteractionHand.MAIN_HAND,new Vec3(0,.5,0)));
              h.assertTrue(HouseReadPorch.petting(w)&&pats.get()==1,"petted again, and the read keeps it once: "+pats.get());})
          .thenSucceed();
    }

    /**
     * 0.4.769, the owner's notes: the dog seemed trapped under the porch ("play fetch, give a ball in the yard"), the bath mats under
     * the porch are a den, the table has "actual edible food", and "the solo parent should sort of hover near the player after feeding
     * them, observe theem eating". The den and bowl are under the porch and the ball on the grass; the ball picked up brings the dog
     * out of the den, and thrown, it is brought back to the reader's hand; the supper is eaten a bite at a time, half and then clean,
     * and feeds the reader; and once the milk is down the parent stays a couple of steps from the reader until a while after.
     */
    @GameTest(template="empty",batch="read_supper",timeoutTicks=6000)
    public static void thePorchDogFetchesItsBallAndTheSupperIsEatenWhileTheParentWatches(GameTestHelper h){
        var f=fixture(h);var p=player(h,f,"supper");var at=f.origin.offset(0,0,-5);f.chunks.hold(f.in,new AABB(at).inflate(8));BlockPos[] base={null};LabyrinthData.Door[] from={null};
        h.onEachTick(()->transition(p));
        java.util.function.Supplier<net.minecraft.world.entity.animal.Wolf> dog=()->f.out.getEntity(visit(p,HouseReadSites.Room.PORCH).getUUID("Dog")) instanceof net.minecraft.world.entity.animal.Wolf w?w:null;
        java.util.function.Supplier<LiteraryActor> cook=()->f.out.getEntity(visit(p,HouseReadSites.Room.PORCH).getUUID("Cook")) instanceof LiteraryActor a?a:null;
        java.util.function.Supplier<Boolean> holding=()->p.getMainHandItem().is(HouseReadRegistry.BALL.get())&&HouseReadSites.loan(p.getMainHandItem(),p.getUUID());
        // 0.4.786 (owner: "make sure they're not walking through the table while they loiter around the player"): from the milk on, the
        // parent's body never stands in the table, a chair or anything else solid in the house, but their own armchair.
        boolean[] watching={false};List<String> through=new ArrayList<>();
        h.onEachTick(()->{if(!watching[0]||through.size()>=3)return;var c=cook.get();if(c==null)return;var box=c.getBoundingBox().deflate(.06,.1,.06);
            for(var q:BlockPos.betweenClosed(BlockPos.containing(box.minX,box.minY,box.minZ),BlockPos.containing(box.maxX,box.maxY,box.maxZ))){var st=f.out.getBlockState(q);if(isPart(f.out,q,HouseReadPropBlock.Part.ARMCHAIR))continue;var shape=st.getCollisionShape(f.out,q);
                if(!shape.isEmpty()&&shape.toAabbs().stream().anyMatch(a->a.move(q).intersects(box))){through.add(f.out.getBlockState(q)+" at "+q.subtract(base[0])+" with the parent at "+c.position().subtract(Vec3.atLowerCornerOf(base[0])));break;}}});
        h.startSequence().thenWaitUntil(()->h.assertTrue(f.chunks.ready(),"source loaded")).thenExecute(()->{from[0]=source(f);stand(p,f.in,at,.5,0,2);HouseReadSites.prepare(p,HouseReadSites.Room.PORCH);})
          .thenWaitUntil(()->h.assertTrue(ready(p,HouseReadSites.Room.PORCH),"the yard is built"))
          .thenExecute(()->{base[0]=HouseReadSites.base(p.server,p.getUUID(),HouseReadSites.Room.PORCH);f.chunks.hold(f.out,HouseReadRooms.bounds(base[0],HouseReadSites.Room.PORCH));seed(p,HouseReadSites.Room.PORCH,from[0]);stand(p,f.out,base[0],.5,0,9.5);})
          .thenWaitUntil(()->h.assertTrue(visit(p,HouseReadSites.Room.PORCH).hasUUID("Dog")&&visit(p,HouseReadSites.Room.PORCH).hasUUID("Cook"),"the dog and the parent are in the yard"))
          .thenExecute(()->{
              var b=base[0];
              h.assertTrue(isPart(f.out,b.offset(HouseReadPorch.DEN_AT),HouseReadPropBlock.Part.DEN)&&isPart(f.out,b.offset(HouseReadPorch.BOWL_AT),HouseReadPropBlock.Part.BOWL),"under the porch, the den's blanket and the bowl beside it");
              for(var pos:BlockPos.betweenClosed(b.offset(-5,0,-7),b.offset(5,1,-3)))h.assertTrue(!isPart(f.out,pos,HouseReadPropBlock.Part.BATH_MAT),"and no bath mat on the dirt at "+pos);
              var ball=b.offset(HouseReadPorch.BALL_AT);h.assertTrue(isPart(f.out,ball,HouseReadPropBlock.Part.BALL)&&f.out.getBlockState(ball).getCollisionShape(f.out,ball).isEmpty()&&f.out.getBlockState(ball.below()).is(Blocks.GRASS_BLOCK),"the ball lies on the grass, and nobody trips on it");
              var supper=b.offset(HouseReadPorch.SUPPER_AT);h.assertTrue(isPart(f.out,supper,HouseReadPropBlock.Part.SUPPER)&&!f.out.getBlockState(supper).getValue(HouseReadPropBlock.WRITING)&&!f.out.getBlockState(supper).getValue(HouseReadPropBlock.TURNED),"supper on the table, not touched");
          })
          .thenWaitUntil(()->{var w=dog.get();h.assertTrue(visit(p,HouseReadSites.Room.PORCH).contains("Whistle")&&w!=null&&w.isInSittingPose()&&w.position().distanceTo(Vec3.atLowerCornerOf(base[0]).add(-2.5,.12,-5.5))<.2,"at the whistle the dog goes through the lattice and lies down on its blanket: "+(w==null?"none":w.position()));})
          .thenExecute(()->{var b=base[0];stand(p,f.out,b,-3.5,0,5.6);click(p,b.offset(HouseReadPorch.BALL_AT));
              h.assertTrue(holding.get()&&f.out.getBlockState(b.offset(HouseReadPorch.BALL_AT)).isAir(),"the ball picked up is lent into the hand, and gone from the grass");})
          .thenWaitUntil(()->{var w=dog.get();h.assertTrue(!w.isInSittingPose()&&HouseReadPorch.region(w.getX()-base[0].getX(),w.getZ()-base[0].getZ())==0&&w.distanceTo(p)<3,"the ball in hand brings the dog out from under the porch to the reader: "+w.position());})
          .thenExecute(()->{stand(p,f.out,base[0],.5,0,6.5);p.setYRot(90);p.setXRot(-8);p.gameMode.useItem(p,f.out,p.getMainHandItem(),InteractionHand.MAIN_HAND);
              h.assertTrue(!holding.get()&&!f.out.getEntitiesOfClass(net.minecraft.world.entity.item.ItemEntity.class,HouseReadRooms.bounds(base[0],HouseReadSites.Room.PORCH),e->e.getItem().is(HouseReadRegistry.BALL.get())).isEmpty(),"thrown, the ball leaves the hand and flies");})
          .thenWaitUntil(()->h.assertTrue(!dog.get().getMainHandItem().isEmpty(),"the dog runs it down and takes it up in its mouth"))
          .thenWaitUntil(()->h.assertTrue(holding.get()&&dog.get().getMainHandItem().isEmpty()&&visit(p,HouseReadSites.Room.PORCH).getBoolean("Fetched"),"and brings it back to the reader's hand"))
          .thenExecute(()->{var b=base[0];stand(p,f.out,b,1.5,3,-15.5);var v=visit(p,HouseReadSites.Room.PORCH);v.putBoolean("Milk",true);v.putInt("MilkFrom",-1000);p.getFoodData().setFoodLevel(8);watching[0]=true;})
          .thenWaitUntil(()->{var c=cook.get();double d=Math.hypot(c.getX()-p.getX(),c.getZ()-p.getZ());h.assertTrue(d>1.3&&d<2.6&&c.gesture()==HouseReadPorch.STILL,"with the milk down, the parent stands a couple of steps from the reader and watches: "+d+" "+c.gesture());})
          // Across the table from them, and back: the parent goes round it.
          .thenExecute(()->stand(p,f.out,base[0],.5,3,-19.5))
          .thenWaitUntil(()->{var c=cook.get();double d=Math.hypot(c.getX()-p.getX(),c.getZ()-p.getZ());h.assertTrue(d>1.3&&d<2.6&&c.gesture()==HouseReadPorch.STILL,"the reader across the table, the parent comes round to them: "+d+" "+c.position().subtract(Vec3.atLowerCornerOf(base[0])));})
          .thenIdle(60).thenExecute(()->stand(p,f.out,base[0],1.5,3,-15.5))
          .thenWaitUntil(()->{var c=cook.get();double d=Math.hypot(c.getX()-p.getX(),c.getZ()-p.getZ());h.assertTrue(d>1.3&&d<2.6&&c.gesture()==HouseReadPorch.STILL,"and back again: "+d);})
          .thenExecute(()->h.assertTrue(through.isEmpty(),"the parent never walks through the table or a chair: "+through))
          .thenExecute(()->{var supper=base[0].offset(HouseReadPorch.SUPPER_AT);click(p,supper);click(p,supper);h.assertTrue(visit(p,HouseReadSites.Room.PORCH).getInt("Bites")==1,"one bite at a time");})
          .thenIdle(HouseReadPorch.BITE_TICKS+1).thenExecute(()->{var supper=base[0].offset(HouseReadPorch.SUPPER_AT);click(p,supper);h.assertTrue(f.out.getBlockState(supper).getValue(HouseReadPropBlock.WRITING)&&!f.out.getBlockState(supper).getValue(HouseReadPropBlock.TURNED),"two bites in, half of it is gone");})
          .thenIdle(HouseReadPorch.BITE_TICKS+1).thenExecute(()->click(p,base[0].offset(HouseReadPorch.SUPPER_AT)))
          .thenIdle(HouseReadPorch.BITE_TICKS+1).thenExecute(()->{var supper=base[0].offset(HouseReadPorch.SUPPER_AT);click(p,supper);var v=visit(p,HouseReadSites.Room.PORCH);
              h.assertTrue(f.out.getBlockState(supper).getValue(HouseReadPropBlock.TURNED)&&v.contains("AteAt")&&p.getFoodData().getFoodLevel()>8,"four, and the plate is clean and the reader fed: "+p.getFoodData().getFoodLevel());
              var actions=v.getList("Actions",net.minecraft.nbt.Tag.TAG_STRING).toString();h.assertTrue(actions.contains("ate everything on the plate")&&actions.contains("played fetch with the dog"),"both kept beside the read: "+actions);
              var c=cook.get();h.assertTrue(Math.hypot(c.getX()-p.getX(),c.getZ()-p.getZ())<2.6,"the parent is still there while the plate is cleared");
              v.putInt("AteAt",v.getInt("Age")-HouseReadPorch.HOVER_AFTER);})
          .thenWaitUntil(()->{var c=cook.get();h.assertTrue(c.gesture()==HouseReadPorch.SIT&&c.position().distanceTo(Vec3.atLowerCornerOf(base[0]).add(3.5,3,-9.5))<.1,"a while after, back to the chair by the front window: "+c.position());})
          .thenExecute(()->h.assertTrue(through.isEmpty(),"nor on the way back to the chair, which they sit in: "+through))
          .thenSucceed();
    }

    /**
     * 0.4.826: the ball comes back to the hand the reader sees. It goes into the slot it was thrown from, which is in hand from then on; their
     * own game, which had turned to another slot while the dog ran, was not told, and what they saw and what they held were two different things.
     */
    @GameTest(template="empty",batch="read_fetch",timeoutTicks=6000)
    public static void theBallComesBackToTheHandTheReaderSees(GameTestHelper h){
        var f=fixture(h);var p=player(h,f,"fetch");var at=f.origin.offset(0,0,-5);f.chunks.hold(f.in,new AABB(at).inflate(8));BlockPos[] base={null};LabyrinthData.Door[] from={null};var porch=HouseReadSites.Room.PORCH;
        h.onEachTick(()->transition(p));
        java.util.function.Supplier<Boolean> holding=()->p.getMainHandItem().is(HouseReadRegistry.BALL.get())&&HouseReadSites.loan(p.getMainHandItem(),p.getUUID());
        h.startSequence().thenWaitUntil(()->h.assertTrue(f.chunks.ready(),"source loaded")).thenExecute(()->{from[0]=source(f);stand(p,f.in,at,.5,0,2);HouseReadSites.prepare(p,porch);})
          .thenWaitUntil(()->h.assertTrue(ready(p,porch),"the yard is built"))
          .thenExecute(()->{base[0]=HouseReadSites.base(p.server,p.getUUID(),porch);f.chunks.hold(f.out,HouseReadRooms.bounds(base[0],porch));seed(p,porch,from[0]);stand(p,f.out,base[0],.5,0,9.5);})
          .thenWaitUntil(()->h.assertTrue(visit(p,porch).hasUUID("Dog")&&f.out.getEntity(visit(p,porch).getUUID("Dog"))!=null,"the dog is in the yard"))
          .thenExecute(()->{
              p.getInventory().selected=0;stand(p,f.out,base[0],-3.5,0,5.6);click(p,base[0].offset(HouseReadPorch.BALL_AT));h.assertTrue(holding.get(),"the ball picked up is in the hand");
              stand(p,f.out,base[0],.5,0,6.5);p.setYRot(90);p.setXRot(-8);p.gameMode.useItem(p,f.out,p.getMainHandItem(),InteractionHand.MAIN_HAND);h.assertTrue(!holding.get(),"and thrown");
              // They turn to another slot while the dog runs, as their own game would tell it.
              p.connection.handleSetCarriedItem(new net.minecraft.network.protocol.game.ServerboundSetCarriedItemPacket(5));NativeTestPlayers.packets(p);
          })
          .thenWaitUntil(()->h.assertTrue(visit(p,porch).getBoolean("Fetched"),"the dog brings it back"))
          .thenExecute(()->{
              NativeTestPlayers.flush(p);int seen=5;for(var x:HouseReadTests.packets(p))if(x instanceof net.minecraft.network.protocol.game.ClientboundSetCarriedItemPacket c)seen=c.getSlot();
              h.assertTrue(holding.get()&&seen==p.getInventory().selected,"the ball is in hand in slot "+p.getInventory().selected+", and the slot they see in hand is "+seen);
          }).thenSucceed();
    }
    @AfterBatch(batch="read_fetch") public static void fetchDone(ServerLevel ignored){close();}

    /** What asking once allocates, once the asking has settled: the least of several goes. */
    private static long cost(Runnable ask){
        var threads=(com.sun.management.ThreadMXBean)java.lang.management.ManagementFactory.getThreadMXBean();long least=Long.MAX_VALUE;
        for(int i=0;i<20;i++){long before=threads.getCurrentThreadAllocatedBytes();ask.run();least=Math.min(least,threads.getCurrentThreadAllocatedBytes()-before);}
        return least;
    }
    /**
     * 0.4.826: whether a reader is in a quiet room is asked of everybody in the House on every tick. It is told from where they stand, and costs
     * the same however many readers' records are kept; it had copied every one of them, several times over. Anyone's room is still known to
     * whoever stands in it, and as theirs only to the one it was built for.
     */
    @GameTest(template="empty",batch="read_cost",timeoutTicks=400)
    public static void askingWhoIsInAQuietRoomDoesNotCopyEveryRecord(GameTestHelper h){
        var f=fixture(h);var p=player(h,f,"cost_reader");var friend=player(h,f,"cost_friend");var d=f.data();var kitchen=HouseReadSites.Room.KITCHEN;
        java.util.function.BiConsumer<UUID,Integer> keep=(id,index)->{
            var own=new CompoundTag();own.putInt("Index",index);
            for(var room:HouseReadSites.CHAIN){var v=new CompoundTag();v.putBoolean("Entered",true);v.putBoolean("Built",true);v.putString("SourceDoor","native/read/source");v.putString("NextPlace",LabyrinthPlace.GRAY_CORRIDOR.id());
                var acts=new net.minecraft.nbt.ListTag();for(int i=0;i<8;i++)acts.add(net.minecraft.nbt.StringTag.valueOf("did a thing in the room, number "+i));v.put("Actions",acts);own.put(room.key(),v);}
            d.setStateEntry(HouseReadSites.STATE,id.toString(),own);};
        keep.accept(p.getUUID(),0);var world=new CompoundTag();world.putInt("NextIndex",401);d.setStateEntry(HouseReadSites.STATE,"World",world);
        p.teleportTo(f.in,f.origin.getX()+.5,f.origin.getY()+2,f.origin.getZ()+.5,0,0);
        Runnable ask=()->{h.assertTrue(!HouseReadSites.contains(p)&&HouseReadSites.inside(p)==null,"in the House's own ground, in nobody's room");};
        long one=cost(ask);for(int i=1;i<=400;i++)keep.accept(new UUID(826,i),i);long many=cost(ask);
        h.assertTrue(many<=one+4096,"with four hundred readers' records kept it costs what it did with one: "+one+" bytes, then "+many);
        // In the room itself: the one it was built for, and a friend who only stands in it.
        var b=HouseReadSites.base(p.server,p.getUUID(),kitchen);
        for(var q:List.of(p,friend))q.teleportTo(f.in,b.getX()+.5,b.getY(),b.getZ()-3.5,0,0);
        h.assertTrue(HouseReadSites.contains(p)&&HouseReadSites.inside(p)==kitchen,"in their own kitchen: "+HouseReadSites.inside(p));
        h.assertTrue(HouseReadSites.contains(friend)&&HouseReadSites.inside(friend)==null,"a friend in it is in a quiet room, and not one of their own: "+HouseReadSites.inside(friend));
        var other=HouseReadSites.base(p.server,new UUID(826,7),kitchen);p.teleportTo(f.in,other.getX()+.5,other.getY(),other.getZ()-3.5,0,0);
        h.assertTrue(HouseReadSites.contains(p)&&HouseReadSites.inside(p)==null,"and so with another reader's: "+HouseReadSites.inside(p));
        h.assertTrue(HouseReadSites.areas(p.server,true).size()==401&&HouseReadSites.areas(p.server,false).size()==401*6,"every reader's yard and every other room of theirs is somewhere: "+HouseReadSites.areas(p.server,true).size()+" and "+HouseReadSites.areas(p.server,false).size());
        // Not built yet, it is nowhere anyone is.
        var own=d.stateEntry(HouseReadSites.STATE,new UUID(826,7).toString());own.getCompound(kitchen.key()).putBoolean("Built",false);d.setStateEntry(HouseReadSites.STATE,new UUID(826,7).toString(),own);
        h.assertTrue(!HouseReadSites.contains(p),"one that has not been built is not a room yet");
        h.succeed();
    }
    @AfterBatch(batch="read_cost") public static void costDone(ServerLevel ignored){close();}

    @GameTest(template="empty",batch="read_glass",timeoutTicks=4000)
    public static void theHallGlassTurnedBeforeOrAfterDressingAndAMixedOutfitAreRead(GameTestHelper h){
        var f=fixture(h);var unseen=player(h,f,"glass_before");var mixed=player(h,f,"glass_mixed");var at=f.origin.offset(0,0,-5);f.chunks.hold(f.in,new AABB(at).inflate(8));Map<UUID,BlockPos> base=new HashMap<>();LabyrinthData.Door[] from={null};
        h.onEachTick(()->{transition(unseen);transition(mixed);});
        h.startSequence().thenWaitUntil(()->h.assertTrue(f.chunks.ready(),"source loaded")).thenExecute(()->{from[0]=source(f);for(var p:List.of(unseen,mixed)){stand(p,f.in,at,.5,0,2);HouseReadSites.prepare(p,HouseReadSites.Room.COATROOM);}})
          .thenWaitUntil(()->h.assertTrue(ready(unseen,HouseReadSites.Room.COATROOM),"the first coatroom is built")).thenWaitUntil(()->h.assertTrue(ready(mixed,HouseReadSites.Room.COATROOM),"the second coatroom is built"))
          .thenExecute(()->{
              for(var p:List.of(unseen,mixed)){var b=HouseReadSites.base(p.server,p.getUUID(),HouseReadSites.Room.COATROOM);base.put(p.getUUID(),b);seed(p,HouseReadSites.Room.COATROOM,from[0]);}
              var b=base.get(unseen.getUUID());h.assertTrue(f.in.getBlockState(b.offset(3,0,-2)).getValue(HouseReadPropBlock.PART)==HouseReadPropBlock.Part.BENCH,"the hall has its wooden bench");stand(unseen,f.in,b,2.5,0,-6.5);click(unseen,b.offset(HouseReadRooms.MIRROR));
              h.assertTrue(raw(unseen,SELF).equals(new HouseRead.Category("UNSEEN",HouseRead.Strength.SETTLED)),"turning the glass to the wall before dressing settles it");
              var peg=b.offset(HouseReadRooms.PEGS.get(0));stand(unseen,f.in,b,-1.5,0,-1.5);click(unseen,peg);var took=((HouseReadRegistry.Garment)unseen.getItemBySlot(EquipmentSlot.CHEST).getItem()).cloth;
              h.assertTrue(raw(unseen,SELF).value().equals("UNSEEN")&&HouseRead.seen(f.data(),unseen.getUUID()).getCompound("coatroom").getString("CoatId").equals(took)&&HouseRead.seen(f.data(),unseen.getUUID()).getCompound("coatroom").getString("Coat").equals(HouseReadWardrobe.SETS[HouseReadWardrobe.set(took)]),"the coat taken afterwards is only observed, by itself and by its set");
              h.assertTrue(HouseReadLook.of(unseen).unseen()&&HouseReadLook.of(unseen).coat().equals(took),"in glass and copies the coat shows and the face does not");
              h.assertTrue(HouseReadProse.coatroom(HouseRead.seen(f.data(),unseen.getUUID()).getCompound("coatroom")).startsWith("turned the hall glass to the wall before you took"),"the account says so in that order");
              // The second reader takes a coat from the wool or trench set and boots from the other of those two sets.
              var m=base.get(mixed.getUUID());BlockPos coat=null,boots=null;int coatSet=-1;
              for(var rel:HouseReadRooms.PEGS){var g=HouseReadWardrobe.of(f.in.getBlockState(m.offset(rel)).getValue(HouseReadPropBlock.PART));if(coat==null&&g!=null&&g.set()<2){coat=m.offset(rel);coatSet=g.set();}}
              for(var rel:HouseReadWardrobe.BOOT_PLACES){var g=HouseReadWardrobe.of(f.in.getBlockState(m.offset(rel)).getValue(HouseReadPropBlock.PART));if(g!=null&&g.set()<2&&g.set()!=coatSet)boots=m.offset(rel);}
              h.assertTrue(coat!=null&&boots!=null,"the wardrobe has a coat from one of those sets and boots from the other");
              stand(mixed,f.in,m,-.5,0,-2);click(mixed,coat);h.assertTrue(raw(mixed,SELF).equals(new HouseRead.Category(coatSet==0?"MASC":"FEM",HouseRead.Strength.TENTATIVE)),"the first coat sets the presentation tentatively");
              click(mixed,boots);h.assertTrue(raw(mixed,SELF).equals(new HouseRead.Category("ANDROGYNOUS",HouseRead.Strength.TENTATIVE)),"one garment from each side reads as neither: "+raw(mixed,SELF));
              stand(mixed,f.in,m,2.5,0,-6.5);click(mixed,m.offset(HouseReadRooms.MIRROR));h.assertTrue(raw(mixed,SELF).equals(new HouseRead.Category("UNSEEN",HouseRead.Strength.TENTATIVE))&&HouseRead.seen(f.data(),mixed.getUUID()).getCompound("coatroom").getString("Mirror").equals("turned_after"),"turning the glass after dressing makes UNSEEN the House's first guess");
          }).thenSucceed();
    }
}
