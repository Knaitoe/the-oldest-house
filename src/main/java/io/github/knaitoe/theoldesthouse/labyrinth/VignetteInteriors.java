package io.github.knaitoe.theoldesthouse.labyrinth;
import io.github.knaitoe.theoldesthouse.house.Chunks;
import io.github.knaitoe.theoldesthouse.house.HouseSavedData;
import java.util.*;
import net.minecraft.core.*;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.block.*;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import static io.github.knaitoe.theoldesthouse.labyrinth.VignetteInteriorBlock.Kind.*;

/** Explicit authored refits of older rooms, including bounded, resident-only saved-world migration. The house of Usher left this list in 0.4.181, when UsherHouse began building it whole with its own fittings. */
public final class VignetteInteriors {
 public static final String STATE="vignette_interiors_0125b";
 public static final List<LabyrinthPlace> PLACES=List.of(LabyrinthPlace.FLOORBOARDS,LabyrinthPlace.HIDE_AND_CLAP,LabyrinthPlace.SEANCE,LabyrinthPlace.WALLPAPER_NURSERY,
  LabyrinthPlace.HILL_NURSERY,LabyrinthPlace.MINIATURES,LabyrinthPlace.CRIMSON_HALL,LabyrinthPlace.CONFESSION,
  LabyrinthPlace.END_WORLD_CABIN,LabyrinthPlace.HOLLOWAY_CAMP);
 private static final int FLAGS=Block.UPDATE_CLIENTS|Block.UPDATE_KNOWN_SHAPE;
 public record Edit(BlockPos relative,BlockState expected,BlockState next){}
 private static Work work;
 private static final class Work {
  final ServerLevel level;final BlockPos origin,base;final LabyrinthPlace place;final List<Edit> edits;int cursor;
  Work(ServerLevel l,BlockPos o,LabyrinthPlace p){level=l;origin=o.immutable();place=p;base=LabyrinthPlaces.base(o,p);edits=plan(p);}
 }
 private VignetteInteriors(){}
 private static String key(BlockPos o,LabyrinthPlace p){return o.asLong()+":"+p.id();}
 public static boolean applies(LabyrinthPlace p){return PLACES.contains(p);}
 private static final Map<LabyrinthPlace,Set<BlockPos>> CLAIMS=new java.util.concurrent.ConcurrentHashMap<>();
 /**
  * 0.4.827: whether one of the room's own partitions or fittings goes into this open cell. The passes before this one hang lamps and set furniture
  * wherever they find room; a lantern in the line of the confession's wall had left a hole in it.
  */
 static boolean claimed(LabyrinthPlace p,int x,int y,int z){
  return applies(p)&&CLAIMS.computeIfAbsent(p,k->{var cells=new HashSet<BlockPos>();for(var e:plan(k))if(e.expected().isAir())cells.add(e.relative());return Set.copyOf(cells);}).contains(new BlockPos(x,y,z));
 }
 private static void fill(List<Edit> e,int x0,int y0,int z0,int x1,int y1,int z1,Block old,VignetteInteriorBlock.Kind next){
  for(int y=y0;y<=y1;y++)for(int z=z0;z<=z1;z++)for(int x=x0;x<=x1;x++)e.add(new Edit(new BlockPos(x,y,z),old.defaultBlockState(),VignetteInteriorBlock.of(next,Direction.NORTH)));
 }
 private static void shell(List<Edit> e,int x0,int x1,int z0,int z1,int y0,int y1,Block old,VignetteInteriorBlock.Kind next){
  fill(e,x0,y0,z0,x1,y1,z0,old,next);fill(e,x0,y0,z1,x1,y1,z1,old,next);fill(e,x0,y0,z0+1,x0,y1,z1-1,old,next);fill(e,x1,y0,z0+1,x1,y1,z1-1,old,next);
 }
 private static void fit(List<Edit> e,int x,int y,int z,VignetteInteriorBlock.Kind k,Direction f){e.add(new Edit(new BlockPos(x,y,z),Blocks.AIR.defaultBlockState(),VignetteHandlingBlock.replacement(k)==null?VignetteInteriorBlock.of(k,f):VignetteHandlingBlock.of(VignetteHandlingBlock.replacement(k),f)));}
 private static void fit(List<Edit> e,int x,int y,int z,VignetteInteriorBlock.Kind k){fit(e,x,y,z,k,Direction.SOUTH);}
 /** Two boards and a rail: a room's wainscot carried on beside a door, where the room's own had been kept off. */
 private static void dado(List<Edit> e,int x,int z,Block foot,Block wall,Block boards,Block rail){swap(e,x,0,z,foot,boards);swap(e,x,1,z,wall,boards);swap(e,x,2,z,wall,rail);}
 private static void swap(List<Edit> e,int x,int y,int z,Block old,Block next){e.add(new Edit(new BlockPos(x,y,z),old.defaultBlockState(),next.defaultBlockState()));}
 /** Human-scaled partitions, with deliberate full-height openings; never sealed fake doors. */
 private static void partition(List<Edit> e,int x,int z,VignetteInteriorBlock.Kind dado,VignetteInteriorBlock.Kind paper){
  fill(e,x,0,z,x,0,z,Blocks.AIR,dado);fill(e,x,1,z,x,3,z,Blocks.AIR,paper);
 }
 /** No note spawns or invented lore. Story actors, finite originals and routes retain their existing anchors. */
 public static List<Edit> plan(LabyrinthPlace p){var e=new ArrayList<Edit>();switch(p){
  case FLOORBOARDS->{
   shell(e,-6,6,-10,0,1,3,Blocks.BROWN_TERRACOTTA,SICKROOM_PLASTER);for(int x:new int[]{-1,1})swap(e,x,0,-10,Blocks.BROWN_TERRACOTTA,Blocks.DARK_OAK_PLANKS);
   fill(e,-5,-1,-9,5,-1,-1,Blocks.SPRUCE_PLANKS,SICKROOM_BOARDS);
   fit(e,-5,0,-2,MEDICINE_PRESS,Direction.EAST);fit(e,-5,0,-1,SICKROOM_WASHSTAND,Direction.EAST);
  }
  case HIDE_AND_CLAP->{
   shell(e,-6,6,-13,0,1,3,Blocks.LIGHT_BLUE_TERRACOTTA,CLAP_STARS);for(int x:new int[]{-1,1})swap(e,x,0,-13,Blocks.LIGHT_BLUE_TERRACOTTA,Blocks.BIRCH_PLANKS);
   fill(e,-5,-1,-12,5,-1,-1,Blocks.BIRCH_PLANKS,CLAP_BOARDS);
   fit(e,5,0,-12,TOY_CUPBOARD,Direction.WEST);fit(e,5,1,-12,TOY_PIANO,Direction.WEST);
  }
  case SEANCE->{fit(e,8,0,-12,SEANCE_SIDEBOARD);fit(e,8,1,-12,TEA_SERVICE);fit(e,7,0,-12,SEANCE_SIDEBOARD);fit(e,7,1,-12,PARLOUR_MUSIC_BOX);fit(e,8,0,-29,LINEN_PRESS);fit(e,8,1,-29,SEWING_BASKET);}
  case WALLPAPER_NURSERY->{
   // The original yellow paper, peel seams and all their textures are the story.
   fit(e,8,0,-24,LINEN_PRESS,Direction.WEST);fit(e,8,1,-24,SEWING_BASKET,Direction.WEST);fit(e,-7,0,-16,ROCKING_HORSE,Direction.EAST);
  }
  case HILL_NURSERY->{
   shell(e,-3,3,-43,0,1,4,Blocks.CALCITE,HILL_ROSES);
   // 0.4.828: the hall's wainscot goes on beside its two doors. A strip of paper over a white stone had been left there.
   for(int z:new int[]{-43,0})dado(e,1,z,Blocks.CALCITE,Blocks.CALCITE,Blocks.SPRUCE_PLANKS,Blocks.STRIPPED_DARK_OAK_WOOD);
   for(int side:new int[]{-1,1}){int x0=side<0?-14:4,x1=side<0?-4:14;
    shell(e,x0,x1,-24,-10,1,5,Blocks.CALCITE,HILL_ROSES);shell(e,x0,x1,-24,-10,0,0,Blocks.DARK_OAK_PLANKS,HILL_DADO);
    fill(e,x0+1,-1,-23,x1-1,-1,-11,Blocks.DARK_OAK_PLANKS,HILL_FLOOR);
    fit(e,side*12,0,-18,LINEN_PRESS,side<0?Direction.EAST:Direction.WEST);fit(e,side*12,1,-18,HILL_LAMP);
    fit(e,side*13,1,-15,HILL_HEIGHT_MARKS,side<0?Direction.EAST:Direction.WEST);
   }fit(e,11,0,-23,ROCKING_HORSE,Direction.WEST);fit(e,-12,0,-23,SEWING_BASKET,Direction.EAST);
  }
  case MINIATURES->{
   shell(e,-14,14,-30,0,1,6,Blocks.CALCITE,WORKSHOP_PLASTER);
   for(int x:new int[]{-1,1})dado(e,x,0,Blocks.CALCITE,Blocks.CALCITE,Blocks.OAK_PLANKS,Blocks.STRIPPED_OAK_WOOD);
   for(int z:new int[]{-29,-26,-25})dado(e,14,z,Blocks.DARK_OAK_PLANKS,Blocks.CALCITE,Blocks.OAK_PLANKS,Blocks.STRIPPED_OAK_WOOD);
   swap(e,0,2,0,Blocks.CALCITE,Blocks.STRIPPED_OAK_WOOD);swap(e,14,2,-27,Blocks.CALCITE,Blocks.STRIPPED_OAK_WOOD);swap(e,14,0,-28,Blocks.DARK_OAK_PLANKS,Blocks.STRIPPED_DARK_OAK_LOG);
   // 0.4.839: the long window at the end of the room looks out on the garden at dusk, one house far off with a light in it. (A gray sheet had stood behind its glass.)
   for(int x=-8;x<=8;x++)for(int y=2;y<=4;y++)e.add(new Edit(new BlockPos(x,y,-30),Blocks.GLASS.defaultBlockState(),
    VignetteInteriorBlock.of(WORKSHOP_PANES,y==2?Direction.SOUTH:y==3?Direction.WEST:Direction.NORTH).setValue(VignetteInteriorBlock.ACTIVE,x==3&&y==3)));
   fit(e,-10,0,-9,BENCH_END,Direction.SOUTH);fit(e,-10,0,-10,BENCH_MIDDLE,Direction.NORTH);fit(e,-10,0,-11,BENCH_END,Direction.NORTH);
   fit(e,-10,1,-9,DRAFTING_BOARD);fit(e,-10,1,-10,MODEL_TOOLS);fit(e,-10,1,-11,TASK_LAMP);fit(e,-11,0,-11,MODEL_DRAWERS,Direction.EAST);
   fit(e,10,0,-23,CRAFT_BENCH);fit(e,10,1,-23,MODEL_TOOLS);fit(e,11,0,-23,MODEL_DRAWERS,Direction.WEST);
   fit(e,-8,0,-8,BENCH_CORNER,Direction.NORTH);fit(e,-7,0,-8,BENCH_EDGE,Direction.NORTH);fit(e,-6,0,-8,BENCH_CORNER,Direction.EAST);
   fit(e,-8,0,-7,BENCH_CORNER,Direction.WEST);fit(e,-7,0,-7,BENCH_EDGE,Direction.SOUTH);fit(e,-6,0,-7,BENCH_CORNER,Direction.SOUTH);
   fit(e,-8,1,-7,DRAFTING_BOARD);fit(e,-7,1,-7,MODEL_TOOLS);fit(e,-6,1,-8,MODEL_DRAWERS);fit(e,-8,1,-8,TASK_LAMP);
   fit(e,5,0,-8,BENCH_END,Direction.WEST);fit(e,6,0,-8,BENCH_END,Direction.EAST);fit(e,5,1,-8,DRAFTING_BOARD);fit(e,6,1,-8,MODEL_TOOLS);
   fit(e,-13,4,-11,MODEL_PLAN,Direction.EAST);fit(e,-13,4,-10,MODEL_PLAN,Direction.EAST);fit(e,13,3,-23,MODEL_PLAN,Direction.WEST);
  }
  case CRIMSON_HALL->{
   shell(e,-18,18,-43,0,1,5,Blocks.POLISHED_BLACKSTONE_BRICKS,CRIMSON_SILK);
   for(int z:new int[]{-43,0}){
    dado(e,1,z,Blocks.POLISHED_BLACKSTONE_BRICKS,Blocks.POLISHED_BLACKSTONE_BRICKS,Blocks.DARK_OAK_PLANKS,Blocks.STRIPPED_DARK_OAK_WOOD);
    swap(e,0,2,z,Blocks.POLISHED_BLACKSTONE_BRICKS,Blocks.STRIPPED_DARK_OAK_WOOD);
   }
   for(int x:new int[]{-11,11}){fit(e,x,0,-32,CYLINDER_CABINET);fit(e,x,1,-32,CYLINDER_HORN);fit(e,x,0,-29,FOLDING_MUSIC_STAND);fit(e,x<0?-17:17,2,-8,CRIMSON_COAT_HOOK,x<0?Direction.EAST:Direction.WEST);}
   fill(e,-17,-1,-42,-15,-1,-1,LiteraryRegistry.RED_FLOOR.get(),CRIMSON_WALNUT);fill(e,15,-1,-42,17,-1,-1,LiteraryRegistry.RED_FLOOR.get(),CRIMSON_WALNUT);
  }
  case CONFESSION->{
   shell(e,-12,12,-33,0,1,7,LiteraryRegistry.DARK_PANEL.get(),CONFESSION_PAPER);shell(e,-12,12,-33,0,0,0,Blocks.DARK_OAK_PLANKS,CONFESSION_OAK);
   // 0.4.843: the two end walls stand on the old paneling, not on planks: the room's own wainscot had gone along its two long sides only.
   for(int z:new int[]{-33,0})fill(e,-12,0,z,12,0,z,LiteraryRegistry.DARK_PANEL.get(),CONFESSION_OAK);
   // An interview room inside the archive: central entrance and a two-block side opening to the blank-book shelves.
   for(int x:new int[]{-3,5})for(int z=-27;z<=-12;z++)if(!(x==-3&&(z==-24||z==-23)))partition(e,x,z,CONFESSION_OAK,CONFESSION_PAPER);
   for(int x=-3;x<=5;x++)for(int z:new int[]{-27,-12})if(!(z==-12&&x>=0&&x<=2))partition(e,x,z,CONFESSION_OAK,CONFESSION_PAPER);
   for(int z:new int[]{-12,-13})fit(e,-8,0,z,DICTATION_DESK);fit(e,-8,1,-12,INK_SET);fit(e,-8,1,-13,BEDSIDE_LAMP);fit(e,-9,0,-12,DICTATION_FILES,Direction.EAST);fit(e,8,0,-12,DICTATION_FILES,Direction.WEST);fit(e,8,1,-12,DESK_BELL);
  }
  case END_WORLD_CABIN->{
   // 0.4.406: the outer walls are the cabin's own (RoomShell.CABIN_WALL, this pine within); the partitions take the pine here.
   fill(e,-4,0,-34,-4,5,-25,Blocks.SPRUCE_PLANKS,HOLIDAY_PINE);fill(e,-11,0,-25,-4,5,-25,Blocks.SPRUCE_PLANKS,HOLIDAY_PINE);
   fill(e,-11,-1,-24,-5,-1,-14,Blocks.SPRUCE_PLANKS,HOLIDAY_TILE);fit(e,-9,0,-22,HOLIDAY_LARDER,Direction.EAST);fit(e,-9,1,-22,HOLIDAY_CROCKERY);fit(e,-9,0,-21,HOLIDAY_SINK,Direction.EAST);
  }
  case HOLLOWAY_CAMP->{fit(e,-5,0,-6,CAMP_KIT,Direction.EAST);fit(e,4,0,-10,CAMP_WORKTABLE);fit(e,4,1,-10,DRAFTING_BOARD);fit(e,5,0,-10,CAMP_WORKTABLE);fit(e,5,1,-10,TASK_LAMP);}
  default->{}
 }
 var unique=new LinkedHashMap<BlockPos,Edit>();for(var edit:e)unique.put(edit.relative(),edit);return List.copyOf(unique.values());
 }
 private static boolean safe(ServerLevel l,BlockPos at,Edit e,boolean recording){
  var actual=recording?BuildBlocks.state(l,at):l.getBlockState(at);if(!actual.equals(e.expected())||l.getBlockEntity(at)!=null)return false;
  if(e.expected().isAir()){
   var support=!e.next().is(LiteraryRegistry.HANDLING.get())&&e.next().getValue(VignetteInteriorBlock.KIND).wall()?at.relative(e.next().getValue(VignetteInteriorBlock.FACING).getOpposite()):at.below();
   var below=recording?BuildBlocks.state(l,support):l.getBlockState(support);
   if(below.getCollisionShape(l,support).isEmpty()||below.getCollisionShape(l,support).max(Direction.Axis.Y)<.99)return false;
  }
  return l.getEntities((Entity)null,new AABB(at).inflate(.01),Entity::isAlive).isEmpty();
 }
 public static void fresh(ServerLevel l,BlockPos o,LabyrinthPlace p){
  if(!applies(p))return;var b=LabyrinthPlaces.base(o,p);
  for(var e:plan(p)){var at=b.offset(e.relative());if(safe(l,at,e,true))BuildBlocks.guardedSet(l,at,e.next(),FLAGS,()->safe(l,at,e,false)||l.getBlockState(at).equals(e.next()));}
  BuildBlocks.after(l,()->mark(l,o,p));
 }
 private static void mark(ServerLevel l,BlockPos o,LabyrinthPlace p){var d=LabyrinthData.get(l.getServer());var t=d.state(STATE);t.putBoolean(key(o,p),true);d.setState(STATE,t);}
 private static boolean loaded(ServerLevel l,AABB a){
  for(int x=(int)Math.floor(a.minX)>>4;x<=((int)Math.ceil(a.maxX)-1)>>4;x++)for(int z=(int)Math.floor(a.minZ)>>4;z<=((int)Math.ceil(a.maxZ)-1)>>4;z++)if(!Chunks.chunk(l,x,z)||!l.areEntitiesLoaded(ChunkPos.asLong(x,z)))return false;return true;
 }
 private static boolean vacant(ServerLevel l,AABB a){return SceneReview.vacant(l,a);}
 /** At most 256 visits or 3ms per tick. Modified cells and all BEs are skipped, never rebuilt or restocked. */
 public static boolean step(ServerLevel l,BlockPos o,LabyrinthPlace p){
  if(!applies(p))return true;var d=LabyrinthData.get(l.getServer());if(d.state(STATE).getBoolean(key(o,p)))return true;
  var a=SceneReview.area(LabyrinthPlaces.base(o,p),p);if(!loaded(l,a)||!vacant(l,a))return false;
  if(work==null)work=new Work(l,o,p);if(work.level!=l||work.place!=p||!work.origin.equals(o))return false;
  int visits=0;long deadline=System.nanoTime()+3_000_000L;
  while(work.cursor<work.edits.size()&&visits++<256&&System.nanoTime()<deadline){var e=work.edits.get(work.cursor++);var at=work.base.offset(e.relative());if(safe(l,at,e,false))l.setBlock(at,e.next(),FLAGS);}
  if(work.cursor<work.edits.size())return false;mark(l,o,p);work=null;return true;
 }
 public static void tick(MinecraftServer s){
  if(s instanceof net.minecraft.gametest.framework.GameTestServer||LabyrinthBuilder.isCarving())return;
  var o=HouseSavedData.get(s).houseOrigin();if(o==null){work=null;return;}
  if(work!=null){if(work.level.getServer()!=s||!work.origin.equals(o)){work=null;return;}step(work.level,o,work.place);return;}
  if(s.getTickCount()%40!=0||!o.equals(LabyrinthData.get(s).builtOrigin()))return;
  for(var p:PLACES){if(LabyrinthData.get(s).door(p.entryDoorId())==null||LabyrinthData.get(s).state(STATE).getBoolean(key(o,p)))continue;var l=s.getLevel(NovelRooms.dimension(p));
   if(l!=null&&loaded(l,SceneReview.area(LabyrinthPlaces.base(o,p),p))&&vacant(l,SceneReview.area(LabyrinthPlaces.base(o,p),p))){step(l,o,p);break;}}
 }
}
