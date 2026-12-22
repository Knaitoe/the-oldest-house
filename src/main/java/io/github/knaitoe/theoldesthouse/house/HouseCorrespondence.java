package io.github.knaitoe.theoldesthouse.house;

import io.github.knaitoe.theoldesthouse.TheOldestHouse;
import io.github.knaitoe.theoldesthouse.labyrinth.*;
import java.util.*;
import net.minecraft.core.BlockPos;
import net.minecraft.core.component.DataComponents;
import net.minecraft.nbt.*;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.SimpleMenuProvider;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.LecternMenu;
import net.minecraft.world.inventory.SimpleContainerData;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.CustomData;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.player.PlayerInteractEvent;

/** Finite personal originals on existing paper surfaces; no scenery migration or story authority. */
@EventBusSubscriber(modid=TheOldestHouse.MOD_ID)
public final class HouseCorrespondence {
    public static final String ID="house_correspondence_0431";
    public record Encounter(String binding,String note,String legacy,int chapter,ItemStack book,boolean taken) {}
    private static final List<CorrespondenceTexts.Note> CATALOGUE=build();
    /** The 108 originals and the 17 legacy chapters: the old positions a saved {@code Cursor} counts in. */
    public static final int ORIGINAL_COUNT=CorrespondenceTexts.originals().size()+Arrays.stream(HouseMarginalia.Thread.values()).mapToInt(t->t.chapters).sum();
    private static final int NOVEL_END=ORIGINAL_COUNT+NovelCorrespondence.halls().size();
    private HouseCorrespondence() {}
    /** Every note a hall paper can hold, in saved-cursor order. */
    public static List<CorrespondenceTexts.Note> catalogue(){return CATALOGUE;}
    private static List<CorrespondenceTexts.Note> build() {
        var all=new ArrayList<>(CorrespondenceTexts.originals());
        int[] gates={0,6,8,12,16};
        for(var thread:HouseMarginalia.Thread.values())for(int n=0;n<thread.chapters;n++)
            all.add(new CorrespondenceTexts.Note("R_"+thread.getSerializedName()+"_"+n,"","",
                    HouseWriting.WritingStyle.PLAIN,"legacy_"+thread.getSerializedName(),n,gates[n],thread,""));
        // Append after all 125 old positions: saved cursors and legacy IDs keep their meaning.
        all.addAll(NovelCorrespondence.halls());
        // 0.4.790: the hallway notes after the novel papers, so their cursor keeps its meaning too.
        all.addAll(HallNotes.all());return List.copyOf(all);
    }
    public static CompoundTag record(LabyrinthData data,UUID reader){return data.stateEntry(ID,reader.toString());}
    static void save(LabyrinthData data,UUID reader,CompoundTag own){var all=data.state(ID);all.put(reader.toString(),own);data.setState(ID,all);}
    /** Called only by actual arrival/return callbacks, never by a tick or page click. */
    public static void crossed(ServerPlayer reader){
        if(!reader.isAlive()||reader.gameMode.getGameModeForPlayer()==net.minecraft.world.level.GameType.SPECTATOR)return;
        var data=LabyrinthData.get(reader.server);var own=record(data,reader.getUUID());
        own.putLong("Step",own.getLong("Step")+1);save(data,reader.getUUID(),own);
    }
    public static Encounter bind(ServerPlayer reader,BlockPos surface,HouseMarginalia.Thread thread){
        var data=LabyrinthData.get(reader.server);var own=record(data,reader.getUUID());
        String key=surface.asLong()+":"+thread.getSerializedName()+":"+HouseMarginalia.band(data.returnDepth(reader.getUUID()));
        var bindings=own.getCompound("Bindings");var entry=bindings.getCompound(key);long step=own.getLong("Step");
        if(!entry.contains("Step")||entry.getLong("Step")!=step){
            entry=new CompoundTag();entry.putLong("Step",step);
            var old=HouseMarginalia.record(data,reader.getUUID()).getCompound("Bindings").getCompound(key);
            if(old.contains("Book")&&!own.getCompound("LegacyUsed").getBoolean(key)){
                entry.putString("Legacy",key);entry.putInt("Chapter",old.getInt("Chapter"));
                if(old.getBoolean("Finished")||old.getInt("Chapter")<0){var used=own.getCompound("LegacyUsed");used.putBoolean(key,true);own.put("LegacyUsed",used);}
            }else{
                // 0.4.199: a reader who has eaten in the House hears about it from the other room first.
                var note=remark(own);if(note==null)note=choose(reader,own,thread);entry.putString("Note",note.id());
                var books=own.getCompound("Books");
                if(!books.contains(note.id())){
                    Map<String,String> facts=facts(reader,own,note,true);
                    if(HouseRemarks.find(note.id())!=null)facts.put("food",own.getString("AteFood"));
                    ItemStack book=note.chain().startsWith("legacy_")?MarginaliaTexts.book(reader,note.surface(),note.installment()):CorrespondenceTexts.book(note,facts);
                    var custom=new CompoundTag();custom.putUUID("CorrespondenceReader",reader.getUUID());custom.putString("CorrespondenceId",note.id());
                    book.set(DataComponents.CUSTOM_DATA,CustomData.of(custom));books.put(note.id(),book.save(reader.registryAccess()));own.put("Books",books);
                }
            }
            bindings.put(key,entry);own.put("Bindings",bindings);save(data,reader.getUUID(),own);
        }
        String legacy=entry.getString("Legacy"),id=entry.getString("Note");
        var stored=legacy.isEmpty()?own.getCompound("Books").getCompound(id)
                :HouseMarginalia.record(data,reader.getUUID()).getCompound("Bindings").getCompound(legacy).getCompound("Book");
        boolean taken=legacy.isEmpty()?own.getCompound("Taken").getBoolean(id)
                :HouseMarginalia.record(data,reader.getUUID()).getCompound("Bindings").getCompound(legacy).getBoolean("Taken");
        return new Encounter(key,id,legacy,entry.getInt("Chapter"),ItemStack.parseOptional(reader.registryAccess(),stored),taken);
    }
    /** The next note from the other room, once per meal, a crossing or more after it and three after the last. */
    private static CorrespondenceTexts.Note remark(CompoundTag own){
        int written=own.getInt("Remarks");long step=own.getLong("Step");
        if(written>=HouseRemarks.NOTES.size()||own.getInt("Ate")<=own.getInt("RemarkedAte")||step<=own.getLong("AteStep")
                ||own.contains("RemarkStep")&&step-own.getLong("RemarkStep")<3)return null;
        own.putInt("Remarks",written+1);own.putInt("RemarkedAte",own.getInt("Ate"));own.putLong("RemarkStep",step);
        return HouseRemarks.NOTES.get(written);
    }
    /** A real meal finished in the House: the reader's own native use of a food, never a spectator's. */
    @SubscribeEvent public static void ate(net.neoforged.neoforge.event.entity.living.LivingEntityUseItemEvent.Finish event){
        if(!(event.getEntity() instanceof ServerPlayer reader)||!reader.isAlive()||reader.gameMode.getGameModeForPlayer()==net.minecraft.world.level.GameType.SPECTATOR
                ||!reader.level().dimension().equals(HouseDimensions.INTERIOR)||!event.getItem().has(DataComponents.FOOD))return;
        var data=LabyrinthData.get(reader.server);var own=record(data,reader.getUUID());
        own.putInt("Ate",own.getInt("Ate")+1);own.putLong("AteStep",own.getLong("Step"));
        own.putString("AteFood",CorrespondenceTexts.literal(event.getItem().getItem().getDescription().getString().toLowerCase(Locale.ROOT)));
        save(data,reader.getUUID(),own);
    }
    private static CorrespondenceTexts.Note choose(ServerPlayer reader,CompoundTag own,HouseMarginalia.Thread surface){
        // 0.4.790: a page of the Solitary Hand dealt to this reader in this hall is on the papers they open in it, until they read it.
        if(SolitaryHand.due(own))return SolitaryHand.page(own);
        // A return gives this poem its setting. Existing bindings and originals still win in bind().
        var roots=CorrespondenceTexts.find(NovelCorrespondence.ROOTS);
        if(surface==HouseMarginalia.Thread.ROOM&&eligible(reader,own,roots))return roots;
        // A source find may share every fourth completed reading, without consuming the old cursor.
        // Historical poems and letters are optional and never a new progression checklist.
        if(Math.floorMod(own.getInt("ReadCount"),4)==3){var source=source(reader,own,surface,true);if(source!=null)return source;}
        // 0.4.790: the six stories have the reading one after it, and come before the novel papers once the originals are read.
        if(Math.floorMod(own.getInt("ReadCount"),4)==1){var story=story(reader,own,surface,true);if(story!=null)return story;}
        int cursor=Math.floorMod(own.getInt("Cursor"),ORIGINAL_COUNT);
        CorrespondenceTexts.Note chosen=null;int best=Integer.MAX_VALUE;
        for(int i=0;i<ORIGINAL_COUNT;i++){
            var n=CATALOGUE.get(i);if(!eligible(reader,own,n))continue;
            int score=Math.floorMod(i-cursor,ORIGINAL_COUNT)+(n.surface()==surface?0:14);
            if(score<best){best=score;chosen=n;}
        }
        if(chosen!=null)return chosen;
        var story=story(reader,own,surface,false);if(story!=null)return story;
        var source=source(reader,own,surface,false);if(source!=null)return source;
        // Revisit an existing original when the next installments are not yet due. Never mint filler.
        var books=own.getCompound("Books");
        // The Solitary Hand's pages are read off their own sheet, never a paper.
        for(int i=0;i<CATALOGUE.size();i++){var n=CATALOGUE.get((cursor+i)%CATALOGUE.size());if(books.contains(n.id())&&!n.chain().equals(HallNotes.SOLITARY))return n;}
        throw new IllegalStateException("No mundane first letter available");
    }
    private static CorrespondenceTexts.Note source(ServerPlayer p,CompoundTag own,HouseMarginalia.Thread surface,boolean match){
        var sources=NovelCorrespondence.halls();int cursor=Math.floorMod(own.getInt("NovelCursor"),sources.size());
        for(int step=0;step<sources.size();step++){var n=sources.get((cursor+step)%sources.size());if((!match||n.surface()==surface)&&eligible(p,own,n))return n;}
        return null;
    }
    private static CorrespondenceTexts.Note story(ServerPlayer p,CompoundTag own,HouseMarginalia.Thread surface,boolean match){
        var stories=HallNotes.stories();int cursor=Math.floorMod(own.getInt("HallCursor"),stories.size());
        for(int step=0;step<stories.size();step++){var n=stories.get((cursor+step)%stories.size());if((!match||n.surface()==surface)&&eligible(p,own,n))return n;}
        return null;
    }
    private static boolean eligible(ServerPlayer p,CompoundTag own,CorrespondenceTexts.Note n){
        var data=LabyrinthData.get(p.server);
        if(own.getCompound("Read").getBoolean(n.id())||n.chain().equals(HallNotes.SOLITARY))return false;
        if(n.id().equals(NovelCorrespondence.ROOTS))return HouseExperience.record(data,p.getUUID()).getInt("Returns")>0;
        if(data.returnDepth(p.getUUID())<n.depth())return false;
        if(!n.chain().isEmpty()){
            int next=own.getCompound("Next").getInt(n.chain());
            if(n.chain().startsWith("legacy_"))next=Math.max(next,HouseMarginalia.next(data,p.getUUID(),n.surface()));
            if(n.installment()!=next)return false;
            var steps=own.getCompound("ChainStep");
            // The hallway notes' chains come one to a hall; the others wait two crossings (four before a fifth installment).
            int spacing=HallNotes.contains(n.id())?1:n.installment()==5?4:2;
            if(steps.contains(n.chain())&&own.getLong("Step")-steps.getLong(n.chain())<spacing)return false;
        }
        if(n.chain().equals("L")&&!own.getCompound("Facts").getCompound("L").contains("possession")&&lost(p)==null)return false;
        var experience=HouseExperience.record(data,p.getUUID());
        return switch(n.id()){
            case "P01"->experience.getInt("Care")>0&&experience.hasUUID("CaredPet")&&!experience.getString("CaredName").isBlank();
            case "P02"->experience.getInt("ManorReturns")>=2;
            case "P03"->HollowayVignette.personal(data,p.getUUID()).getBoolean("Looted");
            case "P04"->actualMarks(p,data)>=2;
            case "P05"->!own.getString("SafeRetreat").isBlank();
            case "P06"->retainedPhoto(p,data);
            case "P07"->!experience.getCompound("ReplySent").isEmpty();
            case "P08"->lost(p)!=null;
            default->true;
        };
    }
    public static boolean available(ServerPlayer reader,String id){
        var note=CATALOGUE.stream().filter(n->n.id().equals(id)).findFirst().orElse(null);
        return note!=null&&eligible(reader,record(LabyrinthData.get(reader.server),reader.getUUID()),note);
    }
    /** The caller has completed the actual doorway move, including any cross-dimension fade. */
    public static void returnedSafely(ServerPlayer reader,String source){
        if(!reader.isAlive()||reader.gameMode.getGameModeForPlayer()==net.minecraft.world.level.GameType.SPECTATOR||source.isEmpty())return;
        var data=LabyrinthData.get(reader.server);var experience=HouseExperience.record(data,reader.getUUID());
        if(!source.equals(experience.getString("LastRetreat")))return;
        var story=WitnessAccount.Story.of(source);
        if(story!=null&&WitnessAccount.has(data,reader.getUUID(),story))return;
        var own=record(data,reader.getUUID());own.putString("SafeRetreat",source);save(data,reader.getUUID(),own);
    }
    private static int actualMarks(ServerPlayer reader,LabyrinthData data){
        int count=0;var marks=data.state("navigation_marks").getList("Marks",Tag.TAG_COMPOUND);
        for(int i=0;i<marks.size();i++){
            var mark=marks.getCompound(i);if(!mark.hasUUID("Owner")||!reader.getUUID().equals(mark.getUUID("Owner")))continue;
            for(var level:reader.server.getAllLevels())if(level.dimension().location().toString().equals(mark.getString("Dimension"))){
                BlockPos at=BlockPos.of(mark.getLong("Pos"));
                if(Chunks.column(level,at)&&level.getBlockState(at).is(mark.getBoolean("Chalk")?HouseBlocks.CHALK_MARK.get():HouseBlocks.TRAIL_LINE.get())&&level.getBlockState(at).canSurvive(level,at))count++;
                break;
            }
            if(count>=2)return count;
        }return count;
    }
    private static boolean retainedPhoto(ServerPlayer reader,LabyrinthData data){
        var own=NovelVignettes.personal(data,reader.getUUID());if(!own.contains("Photo")||own.getBoolean("PhotoGivenAway"))return false;
        var original=ItemStack.parseOptional(reader.registryAccess(),own.getCompound("Photo"));
        var expected=original.getOrDefault(DataComponents.CUSTOM_DATA,CustomData.EMPTY).copyTag();
        if(!expected.hasUUID(NovelVignettes.PHOTO_ID))return false;
        var items=new ArrayList<>(reader.getInventory().items);items.add(reader.containerMenu.getCarried());items.addAll(reader.getInventory().offhand);
        for(var item:items){var tag=item.getOrDefault(DataComponents.CUSTOM_DATA,CustomData.EMPTY).copyTag();
            if(tag.hasUUID(NovelVignettes.PHOTO_OWNER)&&tag.hasUUID(NovelVignettes.PHOTO_ID)
                    &&reader.getUUID().equals(tag.getUUID(NovelVignettes.PHOTO_OWNER))
                    &&expected.getUUID(NovelVignettes.PHOTO_ID).equals(tag.getUUID(NovelVignettes.PHOTO_ID)))return true;
        }return false;
    }
    private static MotherCollection.Entry lost(ServerPlayer reader){
        return MotherCollection.get(reader.server).all().stream()
                .filter(e->!e.pet&&reader.getUUID().equals(e.owner)&&e.claimant==null&&!e.item(reader.registryAccess()).isEmpty())
                .min(Comparator.comparing(e->e.id)).orElse(null);
    }
    private static Map<String,String> facts(ServerPlayer reader,CompoundTag own,CorrespondenceTexts.Note note,boolean snapshot){
        var values=new HashMap<String,String>();values.put("reader",CorrespondenceTexts.literal(reader.getGameProfile().getName()));
        var experience=HouseExperience.record(LabyrinthData.get(reader.server),reader.getUUID());
        if(!experience.getString("CaredName").isBlank())values.put("companion",experience.getBoolean("CaredNamed")?CorrespondenceTexts.literal(experience.getString("CaredName")):"your companion");
        var held=lost(reader);if(held!=null)values.put("possession",CorrespondenceTexts.literal(held.name));
        if(note.chain().equals("L")||note.chain().equals("N")){
            var all=own.getCompound("Facts");var stored=all.getCompound(note.chain());
            if(stored.isEmpty()&&snapshot){for(var value:values.entrySet())stored.putString(value.getKey(),value.getValue());all.put(note.chain(),stored);own.put("Facts",all);}
            for(String key:stored.getAllKeys())values.put(key,stored.getString(key));
        }
        return values;
    }
    public static void finish(ServerPlayer reader,Encounter encountered,HouseMarginalia.Thread thread){
        var data=LabyrinthData.get(reader.server);var own=record(data,reader.getUUID());
        if(!encountered.legacy().isEmpty()){
            HouseMarginalia.finishLegacy(reader,encountered.legacy(),thread,encountered.chapter());
            var used=own.getCompound("LegacyUsed");used.putBoolean(encountered.legacy(),true);own.put("LegacyUsed",used);
        }else{
            var read=own.getCompound("Read");if(read.getBoolean(encountered.note()))return;
            read.putBoolean(encountered.note(),true);own.put("Read",read);own.putInt("ReadCount",own.getInt("ReadCount")+1);
            for(int i=0;i<CATALOGUE.size();i++)if(CATALOGUE.get(i).id().equals(encountered.note())){
                var n=CATALOGUE.get(i);
                if(i<ORIGINAL_COUNT)own.putInt("Cursor",(i+1)%ORIGINAL_COUNT);
                else if(i<NOVEL_END)own.putInt("NovelCursor",(i-ORIGINAL_COUNT+1)%NovelCorrespondence.halls().size());
                else if(!n.chain().equals(HallNotes.SOLITARY))own.putInt("HallCursor",(HallNotes.stories().indexOf(n)+1)%HallNotes.stories().size());
                if(n.chain().equals(HallNotes.SOLITARY)){
                    // Reading a page restarts the count of halls, and the next is never dealt in the hall where this one was read.
                    own.putInt("SolitaryWaited",0);own.putString("SolitaryPlace",HouseExperience.record(data,reader.getUUID()).getString("CurrentPlace"));
                }
                if(!n.chain().isEmpty()){
                    var next=own.getCompound("Next");next.putInt(n.chain(),Math.max(next.getInt(n.chain()),n.installment()+1));own.put("Next",next);
                    var steps=own.getCompound("ChainStep");steps.putLong(n.chain(),own.getLong("Step"));own.put("ChainStep",steps);
                }break;
            }
        }save(data,reader.getUUID(),own);
    }
    public static boolean taken(ServerPlayer reader,Encounter encountered){
        var data=LabyrinthData.get(reader.server);
        return encountered.legacy().isEmpty()?record(data,reader.getUUID()).getCompound("Taken").getBoolean(encountered.note())
                :HouseMarginalia.record(data,reader.getUUID()).getCompound("Bindings").getCompound(encountered.legacy()).getBoolean("Taken");
    }
    public static void take(ServerPlayer reader,Encounter encountered,HouseMarginalia.Thread thread){
        var data=LabyrinthData.get(reader.server);
        if(!encountered.legacy().isEmpty()){
            HouseMarginalia.takeLegacy(reader,encountered.legacy());finish(reader,encountered,thread);
        }else{
            var own=record(data,reader.getUUID());var taken=own.getCompound("Taken");taken.putBoolean(encountered.note(),true);own.put("Taken",taken);save(data,reader.getUUID(),own);
        }
    }
    /** Reading a collected original uses the same native page buttons as paper on a desk. */
    @SubscribeEvent public static void readOriginal(PlayerInteractEvent.RightClickItem event){
        if(event.isCanceled()||!(event.getEntity() instanceof ServerPlayer reader)||!reader.isAlive()||reader.gameMode.getGameModeForPlayer()==net.minecraft.world.level.GameType.SPECTATOR)return;
        var book=reader.getItemInHand(event.getHand());var custom=book.getOrDefault(DataComponents.CUSTOM_DATA,CustomData.EMPTY).copyTag();
        if(!custom.hasUUID("CorrespondenceReader")||!reader.getUUID().equals(custom.getUUID("CorrespondenceReader")))return;
        var id=custom.getString("CorrespondenceId");var data=LabyrinthData.get(reader.server);
        var expected=ItemStack.parseOptional(reader.registryAccess(),record(data,reader.getUUID()).getCompound("Books").getCompound(id));
        if(expected.isEmpty()||!ItemStack.isSameItemSameComponents(book,expected))return;
        event.setCanceled(true);event.setCancellationResult(InteractionResult.SUCCESS);
        reader.openMenu(new SimpleMenuProvider((menu,inventory,player)->new OriginalMenu(menu,reader,id,expected),Component.literal("Correspondence")));
    }
    public static final class OriginalMenu extends LecternMenu {
        private final ServerPlayer reader;
        private final Encounter original;
        private final HouseMarginalia.Thread thread;
        private final int count;
        private OriginalMenu(int menu,ServerPlayer reader,String id,ItemStack book){
            super(menu,container(book),new SimpleContainerData(1));this.reader=reader;
            var note=CATALOGUE.stream().filter(n->n.id().equals(id)).findFirst().orElseGet(()->Objects.requireNonNull(HouseRemarks.find(id)));thread=note.surface();
            original=new Encounter("",id,"",0,book.copy(),true);
            count=book.get(DataComponents.WRITTEN_BOOK_CONTENT).pages().size();
            if(count==1)finish(reader,original,thread);
        }
        private static SimpleContainer container(ItemStack book){var display=new SimpleContainer(1);display.setItem(0,book.copy());return display;}
        @Override public boolean stillValid(Player player){
            if(player!=reader||!reader.isAlive()||reader.gameMode.getGameModeForPlayer()==net.minecraft.world.level.GameType.SPECTATOR)return false;
            for(int slot=0;slot<reader.getInventory().getContainerSize();slot++)
                if(ItemStack.isSameItemSameComponents(reader.getInventory().getItem(slot),original.book()))return true;
            return false;
        }
        @Override public boolean clickMenuButton(Player player,int button){
            if(!stillValid(player)||button==3||button>=100&&button-100>=count
                    ||button==1&&getPage()<=0||button==2&&getPage()>=count-1)return false;
            boolean changed=super.clickMenuButton(player,button);
            if(changed&&getPage()>=count-1)finish(reader,original,thread);
            return changed;
        }
    }
    /** Clearly labelled missing facts are confined to operator specimens; previews never save progress. */
    public static ItemStack preview(ServerPlayer reader,String id){
        var note=CorrespondenceTexts.find(id);if(note==null)return ItemStack.EMPTY;
        var values=facts(reader,record(LabyrinthData.get(reader.server),reader.getUUID()),note,false);
        values.putIfAbsent("companion","a companion (preview)");values.putIfAbsent("possession","a lost belonging (preview)");
        return CorrespondenceTexts.book(note,values);
    }
    public static List<ItemStack> samples(ServerPlayer reader){return CorrespondenceTexts.all().stream().map(n->preview(reader,n.id())).toList();}
}
