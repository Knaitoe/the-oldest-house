package io.github.knaitoe.theoldesthouse.labyrinth;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import net.minecraft.core.BlockPos;
import net.minecraft.core.SectionPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.block.state.BlockState;

/** Ordered construction commands, executed only on the server thread in bounded slices. */
public final class BuildBlocks {
    public static final int MAX_VISITS = 4096;
    static final long BUDGET_NANOS = 6_000_000L;
    private static Plan recording;
    private BuildBlocks() {}
    public static boolean isRecording(ServerLevel level){return recording!=null&&recording.level==level;}

    private static BlockState nativeShape(ServerLevel level,BlockPos at,BlockState state){
        if(state.getBlock() instanceof net.minecraft.world.level.block.IronBarsBlock&&!state.is(net.minecraft.world.level.block.Blocks.IRON_BARS))
            for(var side:net.minecraft.core.Direction.Plane.HORIZONTAL){var next=at.relative(side);state=state.updateShape(side,level.getBlockState(next),level,at,next);}
        return state;
    }

    /**
     * 0.4.220 (owner: "yet more disconnected banisters"): builders lay fences, walls and panes with known shapes, so a rail
     * placed before its neighbour never joined it. These blocks are recorded as they are placed and, once the whole plan has
     * run, each is given the connections vanilla would give it against what now stands beside it. Iron bars keep the shape
     * they were placed with (pipes and grilles are drawn by hand), and a fence under a carpet or pressure plate is a table leg.
     * 0.4.827: iron bars placed with no side at all that stand beside others are a row, and join like the rest: round Dead Air's marsh, along
     * the crossing's landing and before the cemetery each stood as a post by itself. One with no other beside it is a pipe, and stays one.
     */
    public static boolean joins(BlockState state){
        var block=state.getBlock();
        return block instanceof net.minecraft.world.level.block.FenceBlock||block instanceof net.minecraft.world.level.block.WallBlock
                ||block instanceof net.minecraft.world.level.block.IronBarsBlock&&(!state.is(net.minecraft.world.level.block.Blocks.IRON_BARS)||bare(state));
    }
    private static boolean bare(BlockState state){
        return state.is(net.minecraft.world.level.block.Blocks.IRON_BARS)&&!state.getValue(net.minecraft.world.level.block.IronBarsBlock.NORTH)&&!state.getValue(net.minecraft.world.level.block.IronBarsBlock.EAST)
                &&!state.getValue(net.minecraft.world.level.block.IronBarsBlock.SOUTH)&&!state.getValue(net.minecraft.world.level.block.IronBarsBlock.WEST);
    }
    private static boolean pipe(ServerLevel level,BlockPos at,BlockState state){
        if(!bare(state))return false;
        for(var side:net.minecraft.core.Direction.Plane.HORIZONTAL)if(level.getBlockState(at.relative(side)).is(net.minecraft.world.level.block.Blocks.IRON_BARS))return false;
        return true;
    }
    private static final int JOIN_FLAGS=net.minecraft.world.level.block.Block.UPDATE_CLIENTS|net.minecraft.world.level.block.Block.UPDATE_KNOWN_SHAPE|net.minecraft.world.level.block.Block.UPDATE_SUPPRESS_DROPS;
    /** Give a fence, wall or pane the connections vanilla would, against its neighbours as they stand now. */
    public static void join(ServerLevel level,BlockPos at){
        var state=level.getBlockState(at);if(!joins(state)||pipe(level,at,state))return;
        if(state.getBlock() instanceof net.minecraft.world.level.block.FenceBlock){var above=level.getBlockState(at.above());
            if(above.getBlock() instanceof net.minecraft.world.level.block.CarpetBlock||above.getBlock() instanceof net.minecraft.world.level.block.BasePressurePlateBlock)return;}
        var shaped=state;
        for(var side:net.minecraft.core.Direction.Plane.HORIZONTAL){var next=at.relative(side);var joined=shaped.updateShape(side,level.getBlockState(next),level,at,next);if(!knocks(level,at,shaped,joined))shaped=joined;}
        if(shaped.getBlock() instanceof net.minecraft.world.level.block.WallBlock){var up=at.above();var raised=shaped.updateShape(net.minecraft.core.Direction.UP,level.getBlockState(up),level,at,up);if(!knocks(level,at,shaped,raised))shaped=raised;}
        if(!shaped.equals(state))level.setBlock(at,shaped,JOIN_FLAGS);
    }
    /**
     * 0.4.570: whether a new connection would knock something off a wall. A fence's or wall's arm collides a block and a half
     * high, so one under a frame or a painting reaches into it, and vanilla drops a hanging thing that touches a block the next
     * time it looks (every hundred ticks). Such an arm is not grown: what hangs there stays, and the rail stops short of the wall.
     */
    private static boolean knocks(ServerLevel level,BlockPos at,BlockState before,BlockState after){
        if(after.equals(before))return false;
        var added=net.minecraft.world.phys.shapes.Shapes.joinUnoptimized(after.getCollisionShape(level,at),before.getCollisionShape(level,at),net.minecraft.world.phys.shapes.BooleanOp.ONLY_FIRST);
        if(added.isEmpty())return false;
        var boxes=added.toAabbs();
        for(var hung:level.getEntitiesOfClass(net.minecraft.world.entity.decoration.HangingEntity.class,added.bounds().move(at).inflate(1)))
            for(var box:boxes)if(box.move(at).intersects(hung.getBoundingBox()))return true;
        return false;
    }

    /** The last command of a plan: every fence, wall and pane it placed joins what stands beside it. Which those are is known once its parts are worked out. */
    private static final class Join implements Command {
        private final java.util.Collection<BlockPos> placed;
        private List<BlockPos> cells;
        private int cursor;
        Join(java.util.Collection<BlockPos> placed){this.placed=placed;}
        public boolean step(ServerLevel level){if(cells==null)cells=List.copyOf(placed);if(cursor<cells.size())join(level,cells.get(cursor));return ++cursor>=cells.size();}
    }

    private interface Command {
        boolean step(ServerLevel level);
        default BlockState stateAt(BlockPos pos) { return null; }
        /** Whether its last step may have been more than a block or two: the clock is looked at right after it. */
        default boolean heavy() { return false; }
    }

    /**
     * 0.4.835: a part of a scene that is worked out only when its turn comes, once all before it stands. To think a whole countryside out in one tick
     * holds the server up as laying it in one does. {@link #part}
     */
    private static final class Part implements Command {
        private final java.util.LinkedHashSet<BlockPos> joins;
        private Runnable author;
        private List<Command> commands;
        private int cursor;
        Part(java.util.LinkedHashSet<BlockPos> joins, Runnable author) { this.joins = joins; this.author = author; }
        public boolean step(ServerLevel level) {
            if (commands == null) {
                Plan plan = new Plan(level, joins);
                recording = plan;
                try { author.run(); } finally { recording = null; }
                commands = plan.commands;
                author = null;
                return commands.isEmpty();
            }
            if (commands.get(cursor).step(level)) cursor++;
            if (cursor < commands.size()) return false;
            commands = List.of();
            return true;
        }
        public boolean heavy() { return cursor == 0 || commands.isEmpty() || cursor < commands.size() && commands.get(cursor).heavy(); }
    }

    private static final class Fill implements Command {
        private final BlockPos low, high;
        private final BlockState state;
        private final int flags, width, depth;
        private final boolean exact;
        private final long size;
        private long cursor;
        Fill(BlockPos a, BlockPos b, BlockState state, int flags, boolean exact) {
            low = new BlockPos(Math.min(a.getX(), b.getX()), Math.min(a.getY(), b.getY()), Math.min(a.getZ(), b.getZ()));
            high = new BlockPos(Math.max(a.getX(), b.getX()), Math.max(a.getY(), b.getY()), Math.max(a.getZ(), b.getZ()));
            this.state = state; this.flags = flags; this.exact = exact;
            width = high.getX() - low.getX() + 1; depth = high.getZ() - low.getZ() + 1;
            size = (long) width * depth * (high.getY() - low.getY() + 1);
        }
        public boolean step(ServerLevel level) {
            long column = cursor / width;
            BlockPos pos = low.offset((int)(cursor % width), (int)(column / depth), (int)(column % depth));
            var shaped=exact?state:nativeShape(level,pos,state);
            if (!level.getBlockState(pos).equals(shaped)) level.setBlock(pos, shaped, flags);
            return ++cursor == size;
        }
        public BlockState stateAt(BlockPos pos) {
            return pos.getX() >= low.getX() && pos.getX() <= high.getX()
                    && pos.getY() >= low.getY() && pos.getY() <= high.getY()
                    && pos.getZ() >= low.getZ() && pos.getZ() <= high.getZ() ? state : null;
        }
    }

    /** One block: the lighter form of a one-block Fill, since scenery is mostly single blocks. */
    private static final class Place implements Command {
        private final BlockPos pos;
        private final BlockState state;
        private final int flags;
        private final boolean exact;
        Place(BlockPos pos, BlockState state, int flags, boolean exact) { this.pos = pos.immutable(); this.state = state; this.flags = flags; this.exact = exact; }
        public boolean step(ServerLevel level) {
            var shaped = exact ? state : nativeShape(level, pos, state);
            if (!level.getBlockState(pos).equals(shaped)) level.setBlock(pos, shaped, flags);
            return true;
        }
        public BlockState stateAt(BlockPos at) { return pos.equals(at) ? state : null; }
    }

    /**
     * Clearing a large box to air, one chunk section at a time. A section that is already empty
     * (most of an outdoor scene's sky, or a fresh slot) costs one visit instead of 4,096; others
     * are cleared block by block as a Fill would. The end state is the same as a Fill's.
     */
    private static final class Clear implements Command {
        private final BlockPos low, high;
        private final BlockState state;
        private final int flags, sectionsX, sectionsZ, sections, sectionX0, sectionY0, sectionZ0;
        private int section;
        private long inner = -1;
        Clear(BlockPos low, BlockPos high, BlockState state, int flags) {
            this.low = low; this.high = high; this.state = state; this.flags = flags;
            sectionX0 = low.getX() >> 4; sectionY0 = low.getY() >> 4; sectionZ0 = low.getZ() >> 4;
            sectionsX = (high.getX() >> 4) - sectionX0 + 1; sectionsZ = (high.getZ() >> 4) - sectionZ0 + 1;
            sections = sectionsX * sectionsZ * ((high.getY() >> 4) - sectionY0 + 1);
        }
        public boolean step(ServerLevel level) {
            int sx = sectionX0 + section % sectionsX, sz = sectionZ0 + section / sectionsX % sectionsZ;
            int sy = sectionY0 + section / (sectionsX * sectionsZ);
            if (inner < 0) {
                var chunk = level.getChunk(sx, sz);
                int index = chunk.getSectionIndexFromSectionY(sy);
                if (index < 0 || index >= chunk.getSectionsCount() || chunk.getSection(index).hasOnlyAir())
                    return ++section == sections;
                inner = 0;
            }
            int x0 = Math.max(low.getX(), sx << 4), x1 = Math.min(high.getX(), (sx << 4) + 15);
            int y0 = Math.max(low.getY(), sy << 4), y1 = Math.min(high.getY(), (sy << 4) + 15);
            int z0 = Math.max(low.getZ(), sz << 4), z1 = Math.min(high.getZ(), (sz << 4) + 15);
            int w = x1 - x0 + 1, d = z1 - z0 + 1;
            BlockPos pos = new BlockPos(x0 + (int) (inner % w), y0 + (int) (inner / ((long) w * d)), z0 + (int) (inner / w % d));
            if (!level.getBlockState(pos).equals(state)) level.setBlock(pos, state, flags);
            if (++inner < (long) w * d * (y1 - y0 + 1)) return false;
            inner = -1;
            return ++section == sections;
        }
        public BlockState stateAt(BlockPos pos) {
            return pos.getX() >= low.getX() && pos.getX() <= high.getX()
                    && pos.getY() >= low.getY() && pos.getY() <= high.getY()
                    && pos.getZ() >= low.getZ() && pos.getZ() <= high.getZ() ? state : null;
        }
    }

    public static final class Plan {
        private final ServerLevel level;
        private final List<Command> commands = new ArrayList<>();
        /**
         * Recording happens synchronously, so later authored reads must not walk the entire construction plan. The last command of
         * one block is kept for its cell, those of a whole box for every chunk section they reach, both with their place in the order.
         * 0.4.826: they were kept by chunk column, and a scene of many props looked through thousands of them for every block it read.
         */
        private final Map<Long, Ordered> cells = new HashMap<>();
        private final Map<Long, List<Ordered>> boxes = new HashMap<>();
        private record Ordered(int order, Command command) {}
        private int cursor;
        private int lastVisits;
        /** Every cell this plan lays a fence, wall or pane in, its parts' own included, joined to its neighbors once the plan has run. */
        private final java.util.LinkedHashSet<BlockPos> joins;
        /** Whether some of it is worked out only when its turn comes ({@link Part}). */
        private boolean parts;
        private Plan(ServerLevel level) { this(level, new java.util.LinkedHashSet<>()); }
        private Plan(ServerLevel level, java.util.LinkedHashSet<BlockPos> joins) { this.level = level; this.joins = joins; }

        private void add(Command command, BlockPos a, BlockPos b) {
            Ordered placed = new Ordered(commands.size(), command);
            commands.add(command);
            if (a.equals(b)) { cells.put(a.asLong(), placed); return; }
            for (int x = Math.min(a.getX(), b.getX()) >> 4; x <= Math.max(a.getX(), b.getX()) >> 4; x++)
                for (int y = Math.min(a.getY(), b.getY()) >> 4; y <= Math.max(a.getY(), b.getY()) >> 4; y++)
                    for (int z = Math.min(a.getZ(), b.getZ()) >> 4; z <= Math.max(a.getZ(), b.getZ()) >> 4; z++)
                        boxes.computeIfAbsent(SectionPos.asLong(x, y, z), ignored -> new ArrayList<>()).add(placed);
        }

        private void add(Command command) {
            commands.add(command);
        }

        private void lay(BlockPos a, BlockPos b, BlockState state, int flags, boolean exact) {
            if (a.equals(b)) { add(new Place(a, state, flags, exact), a, a); return; }
            Fill fill = new Fill(a, b, state, flags, exact);
            add(state.isAir() && fill.size > 4096 ? new Clear(fill.low, fill.high, state, flags) : fill, fill.low, fill.high);
        }

        private BlockState authoredStateAt(BlockPos pos) {
            Ordered cell = cells.get(pos.asLong());
            List<Ordered> local = boxes.getOrDefault(SectionPos.asLong(pos), List.of());
            for (int i = local.size() - 1; i >= 0; i--) {
                Ordered box = local.get(i);
                if (cell != null && box.order() < cell.order()) break;
                BlockState state = box.command().stateAt(pos);
                if (state != null) return state;
            }
            return cell == null ? null : cell.command().stateAt(pos);
        }

        /** A hard position limit also bounds slices on faster machines. */
        public boolean tick() {
            lastVisits = 0;
            long deadline = System.nanoTime() + BUDGET_NANOS;
            while (cursor < commands.size() && lastVisits < MAX_VISITS) {
                Command command = commands.get(cursor);
                if (command.step(level)) cursor++;
                lastVisits++;
                if ((command.heavy() || (lastVisits & 31) == 0) && System.nanoTime() >= deadline) break;
            }
            return cursor == commands.size();
        }
        public int lastVisits() { return lastVisits; }
        /** A private first-build job can resume without revisiting applied commands or player edits. */
        public net.minecraft.nbt.CompoundTag checkpoint(){
            var t=new net.minecraft.nbt.CompoundTag();t.putInt("Count",commands.size());t.putInt("Cursor",cursor);
            if(cursor<commands.size()){var c=commands.get(cursor);if(c instanceof Fill f)t.putLong("FillIndex",f.cursor);else if(c instanceof Clear clear){t.putInt("ClearSection",clear.section);t.putLong("ClearCell",clear.inner);}}
            return t;
        }
        /**
         * Takes up a saved cursor, and says whether it did. A cursor that does not fit this plan was saved against another
         * one: an earlier version of the scene with other commands (0.4.766 added two to the porch), or a save cut off
         * part-way. It cannot be mapped onto this plan, so the plan is left at its first command and the build starts over.
         * This used to throw. Every caller resumes from a server tick, so the server stopped, and stopped again on each
         * restart, for as long as that cursor stayed in the save. Starting over costs the slices already spent: a block
         * command only sets a cell that differs. A callback that had already run under the old plan runs again.
         * 0.4.835: a plan with parts is gone through from the beginning too. What a part lays may go by what those before it drew or found, and
         * nobody knows that any more. Whoever takes such a plan up clears away first what had been hung and set down there.
         */
        public boolean resume(net.minecraft.nbt.CompoundTag t){
            if(t.isEmpty()||parts)return false;
            int next=t.getInt("Cursor");
            if(t.getInt("Count")!=commands.size()||next<0||next>commands.size())return startOver(t);
            if(next<commands.size()){var c=commands.get(next);
                if(c instanceof Fill f){long i=t.getLong("FillIndex");if(i<0||i>=f.size)return startOver(t);f.cursor=i;}
                else if(c instanceof Clear clear){int section=t.getInt("ClearSection");long cell=t.getLong("ClearCell");if(section<0||section>=clear.sections||cell< -1||cell>=4096)return startOver(t);clear.section=section;clear.inner=cell;}}
            cursor=next;return true;
        }
        private boolean startOver(net.minecraft.nbt.CompoundTag saved){
            io.github.knaitoe.theoldesthouse.TheOldestHouse.LOGGER.warn("A saved construction cursor (command {} of {}) does not fit this build's plan of {} commands; building from the start",saved.getInt("Cursor"),saved.getInt("Count"),commands.size());
            return false;
        }
        /** The recorded native state without applying a plan; upgrade comparisons never execute its callbacks. */
        public BlockState plannedState(BlockPos at){return authoredStateAt(at);}
        /** Commands and the most block positions they can visit (an empty section counts once). */
        public String describe() {
            long visits = 0;
            for (Command command : commands)
                visits += command instanceof Fill fill ? fill.size : command instanceof Clear clear ? clear.sections : 1;
            return commands.size() + " commands, at most " + visits + " visits";
        }
    }

    /** 0.4.835: the same plan with nothing left for later, parts and all: for whoever has to know what will stand where before any of it does ({@link Plan#plannedState}). */
    public static Plan foreseen(ServerLevel level, Runnable author) {
        outright = true;
        try { return record(level, author); } finally { outright = false; }
    }
    private static boolean outright;

    public static Plan record(ServerLevel level, Runnable author) {
        if (recording != null) throw new IllegalStateException("Nested construction plan");
        Plan plan = new Plan(level);
        recording = plan;
        try { author.run(); } finally { recording = null; }
        if (!plan.joins.isEmpty() || plan.parts) plan.add(new Join(plan.joins));
        return plan;
    }

    /**
     * Records a plan and runs it out at once: what a fixture builds this way is what the House builds in slices, with nothing in it that
     * play would lose. 0.4.826: a place's builder that writes to the level itself writes before the plan runs, and the plan clears it away.
     */
    public static void whole(ServerLevel level, Runnable author) { finish(record(level, author)); }
    static void finish(Plan plan) {
        for (int slices = 0; !plan.tick(); slices++)
            if (slices > 1_000_000) throw new IllegalStateException("A construction plan waits for something: " + plan.describe());
    }

    static void finish(Stages stages) {
        for (int slices = 0; !stages.tick(); slices++)
            if (slices > 1_000_000) throw new IllegalStateException("A construction plan waits for something");
    }

    /**
     * 0.4.835: work that comes in several plans. Each looks at what stands there, so each is worked out when the one before it has run; one that
     * finds nothing to do gives none.
     */
    static final class Stages {
        private final java.util.ArrayDeque<java.util.function.Supplier<Plan>> left;
        private Plan plan;
        Stages(List<java.util.function.Supplier<Plan>> all) { left = new java.util.ArrayDeque<>(all); }
        /** Works for a slice; true once nothing is left. A plan that is not at its end ends the slice, however little of its time it took. */
        boolean tick() {
            long deadline = System.nanoTime() + BUDGET_NANOS;
            do {
                if (plan == null) {
                    if (left.isEmpty()) return true;
                    plan = left.poll().get();
                } else if (plan.tick()) plan = null;
                else return false;
            } while (System.nanoTime() < deadline);
            return plan == null && left.isEmpty();
        }
    }

    public static void box(ServerLevel level, BlockPos a, BlockPos b, BlockState state, int flags) {
        // Panes need native neighbour shapes; known-shape placement leaves separate glass posts.
        if(state.getBlock() instanceof net.minecraft.world.level.block.IronBarsBlock&&!state.is(net.minecraft.world.level.block.Blocks.IRON_BARS))
            flags &= ~net.minecraft.world.level.block.Block.UPDATE_KNOWN_SHAPE;
        if (recording != null && recording.level == level) {
            if (joins(state)) for (BlockPos pos : BlockPos.betweenClosed(a, b)) recording.joins.add(pos.immutable());
            recording.lay(a, b, state, flags, false);
        } else {
            for (BlockPos pos : BlockPos.betweenClosed(a, b)) level.setBlock(pos, nativeShape(level,pos,state), flags);
            // Placed directly, outside a plan: the box and the cells round it join once it is all in place.
            if (joins(state) && (flags & net.minecraft.world.level.block.Block.UPDATE_KNOWN_SHAPE) != 0
                    && (long) (Math.abs(a.getX() - b.getX()) + 3) * (Math.abs(a.getZ() - b.getZ()) + 3) * (Math.abs(a.getY() - b.getY()) + 1) <= 4096)
                for (BlockPos pos : BlockPos.betweenClosed(new BlockPos(Math.min(a.getX(), b.getX()) - 1, Math.min(a.getY(), b.getY()), Math.min(a.getZ(), b.getZ()) - 1),
                        new BlockPos(Math.max(a.getX(), b.getX()) + 1, Math.max(a.getY(), b.getY()), Math.max(a.getZ(), b.getZ()) + 1))) join(level, pos);
        }
    }

    public static void set(ServerLevel level, BlockPos pos, BlockState state, int flags) {
        box(level, pos, pos, state, flags);
    }

    /**
     * 0.4.835: a box of one block just as it is drawn, for whoever draws each arm of a fence and each side of a pane by hand. It is neither shaped to
     * what stands beside it when it is laid nor joined to it once everything stands.
     */
    public static void exact(ServerLevel level, BlockPos a, BlockPos b, BlockState state, int flags) {
        if (recording != null && recording.level == level) recording.lay(a, b, state, flags, true);
        else for (BlockPos pos : BlockPos.betweenClosed(a, b)) level.setBlock(pos, state, flags);
    }
    public static void exact(ServerLevel level, BlockPos pos, BlockState state, int flags) { exact(level, pos, pos, state, flags); }

    /**
     * 0.4.826: a plant, whole and rooted. On gravel, sand or a trodden path it gets a patch of coarse earth under it; on anything else a
     * plant could not root in (a stair, a plank, a hatch) it is left out, since it would fall at the first touch beside it.
     */
    public static boolean plant(ServerLevel level,BlockPos pos,BlockState plant,int flags){
        var under=state(level,pos.below());
        if(!under.is(net.minecraft.tags.BlockTags.DIRT)&&!under.is(net.minecraft.world.level.block.Blocks.FARMLAND)
                &&!(plant.is(net.minecraft.world.level.block.Blocks.DEAD_BUSH)&&under.is(net.minecraft.tags.BlockTags.DEAD_BUSH_MAY_PLACE_ON))){
            if(!under.is(net.minecraft.world.level.block.Blocks.GRAVEL)&&!under.is(net.minecraft.world.level.block.Blocks.DIRT_PATH)&&!under.is(net.minecraft.tags.BlockTags.SAND))return false;
            set(level,pos.below(),net.minecraft.world.level.block.Blocks.COARSE_DIRT.defaultBlockState(),flags);
        }
        var half=net.minecraft.world.level.block.state.properties.BlockStateProperties.DOUBLE_BLOCK_HALF;
        if(plant.hasProperty(half)){
            set(level,pos,plant.setValue(half,net.minecraft.world.level.block.state.properties.DoubleBlockHalf.LOWER),flags);
            set(level,pos.above(),plant.setValue(half,net.minecraft.world.level.block.state.properties.DoubleBlockHalf.UPPER),flags);
        }else set(level,pos,plant,flags);
        return true;
    }

    /** Recheck real bodies at execution, since a companion can enter a recorded edit between slices. */
    public static boolean guardedSet(ServerLevel level,BlockPos pos,BlockState state,int flags,java.util.function.BooleanSupplier guard){
        if(recording!=null&&recording.level==level){
            var before=state(level,pos);
            recording.add(new Command(){
                public boolean step(ServerLevel ignored){var actual=level.getBlockState(pos);if(!actual.equals(before)&&!actual.equals(state))return true;if(!guard.getAsBoolean())return false;if(!actual.equals(state))level.setBlock(pos,state,flags);return true;}
                public BlockState stateAt(BlockPos at){return pos.equals(at)?state:null;}
            },pos,pos);return true;
        }
        if(!guard.getAsBoolean())return false;if(!level.getBlockState(pos).equals(state))level.setBlock(pos,state,flags);return true;
    }

    /** A cell protected after recording is skipped; observers still pause the remaining plan. */
    public static void protectedSet(ServerLevel level,BlockPos position,BlockState state,int flags,java.util.function.BooleanSupplier guard,java.util.Set<BlockPos> keep){
        var pos=position.immutable();if(keep.contains(pos))return;
        if(recording!=null&&recording.level==level){var before=state(level,pos);recording.add(new Command(){
            public boolean step(ServerLevel ignored){if(keep.contains(pos))return true;var actual=level.getBlockState(pos);if(!actual.equals(before)&&!actual.equals(state))return true;if(!guard.getAsBoolean())return false;if(!actual.equals(state))level.setBlock(pos,state,flags);return true;}
            public BlockState stateAt(BlockPos at){return pos.equals(at)?state:null;}
        },pos,pos);}else if(guard.getAsBoolean())set(level,pos,state,flags);
    }

    /** Read earlier authored commands when a later prop depends on them. */
    public static BlockState state(ServerLevel level, BlockPos pos) {
        if (recording != null && recording.level == level) {
            BlockState state = recording.authoredStateAt(pos);
            if (state != null) return state;
        }
        return level.getBlockState(pos);
    }

    /** Native books, sign text and actors are installed once, after their supporting blocks. */
    public static void after(ServerLevel level, Runnable action) {
        if (recording != null && recording.level == level) {
            recording.add(new Command() {
                public boolean step(ServerLevel ignored) { action.run(); return true; }
                public boolean heavy() { return true; }
            });
        } else action.run();
    }

    /**
     * 0.4.835: a part of a scene for itself, worked out when all before it stands. It reads what is there, and what comes after it does so too
     * only if it is a part as well: whatever is worked out with the whole cannot see what a part will lay.
     */
    public static void part(ServerLevel level, Runnable author) {
        if (recording != null && recording.level == level && !outright) { recording.add(new Part(recording.joins, author)); recording.parts = true; }
        else author.run();
    }

    /** 0.4.835: a scene's pieces, each a part for itself, in their order. */
    public static void parts(ServerLevel level, Runnable... pieces) { for (Runnable piece : pieces) part(level, piece); }

    /** 0.4.835: the same for what is laid row by row, so many rows a part. */
    public static void parts(ServerLevel level, int from, int to, int rows, java.util.function.IntConsumer row) {
        for (int start = from; start <= to; start += rows) {
            int first = start, last = Math.min(to, start + rows - 1);
            part(level, () -> { for (int at = first; at <= last; at++) row.accept(at); });
        }
    }

    /** 0.4.835: what comes after a scene's own pieces and goes by what they have laid: a part itself if any of them was one, worked out with the whole otherwise. */
    public static void then(ServerLevel level, Runnable author) {
        if (recording != null && recording.level == level && recording.parts) part(level, author);
        else author.run();
    }

    /** 0.4.835: a piece of work done a little at a time. It is asked again, in this tick or the next, until it says that nothing of it is left. */
    public static void until(ServerLevel level, java.util.function.BooleanSupplier work) {
        if (recording != null && recording.level == level) {
            recording.add(new Command() {
                public boolean step(ServerLevel ignored) { return work.getAsBoolean(); }
                public boolean heavy() { return true; }
            });
        } else while (!work.getAsBoolean()) { }
    }

    /**
     * 0.4.835: the same work for one layer of a place after another, from the first to the last, as many of them a step as come to some four thousand
     * cells. Outside a plan it is all done at once, in the same order.
     */
    static void layers(ServerLevel level, int from, int to, int cells, java.util.function.IntConsumer layer) {
        int most = Math.max(1, MAX_VISITS / Math.max(1, cells));
        for (int start = from; start <= to; start += most) {
            int first = start, last = Math.min(to, start + most - 1);
            after(level, () -> { for (int at = first; at <= last; at++) layer.accept(at); });
        }
    }
}
