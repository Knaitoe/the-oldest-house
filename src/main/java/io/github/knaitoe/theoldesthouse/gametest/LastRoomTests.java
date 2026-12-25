package io.github.knaitoe.theoldesthouse.gametest;

import io.github.knaitoe.theoldesthouse.TheOldestHouse;
import io.github.knaitoe.theoldesthouse.house.HouseKeeping;
import io.github.knaitoe.theoldesthouse.journal.Journals;
import io.github.knaitoe.theoldesthouse.journal.PostMortem;
import io.github.knaitoe.theoldesthouse.journal.Quotes;
import io.github.knaitoe.theoldesthouse.labyrinth.*;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.component.DataComponents;
import net.minecraft.gametest.framework.*;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.projectile.ThrownTrident;
import net.minecraft.world.inventory.LecternMenu;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.component.WrittenBookContent;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.LecternBlock;
import net.minecraft.world.level.block.entity.LecternBlockEntity;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.gametest.*;

/**
 * 0.4.826: the last room, for a reader who has lost something. It asks for the weapon they have used most, and only that one wounds; one
 * that was worn out, burnt or lost out of the world stayed the one that was asked for, and neither the fight nor the release could be had
 * any more. Now the next one is asked for (docs/FAVORITE_ITEM_0_4_704.md). And a reader killed there lost their journal for good, which is
 * never the Mother's: it is with them where they wake (docs/JOURNAL_POST_MORTEM_0_4_199.md).
 */
@GameTestHolder(TheOldestHouse.MOD_ID + "_multiplayer")
@PrefixGameTestTemplate(false)
public final class LastRoomTests {
    /** A weapon of this reader's with so many uses behind it. */
    private static ItemStack used(ServerPlayer p, Item item, int uses) {
        var stack = new ItemStack(item);
        WeaponHistory.record(p, stack, uses);
        return stack;
    }

    /** Worn out in the hand by one more blow, as the game does it. */
    private static void wearOut(GameTestHelper h, ServerPlayer p, ItemStack stack) {
        p.setItemInHand(InteractionHand.MAIN_HAND, stack);
        stack.setDamageValue(stack.getMaxDamage() - 1);
        stack.hurtAndBreak(1, p, EquipmentSlot.MAINHAND);
        h.assertTrue(p.getMainHandItem().isEmpty(), "it comes apart in the hand");
    }

    private static boolean strike(ServerPlayer p, MinotaurEntity creature, ItemStack weapon) {
        p.setItemInHand(InteractionHand.MAIN_HAND, weapon);
        creature.stagger();
        return creature.hurt(p.damageSources().playerAttack(p), 8);
    }

    private static MinotaurEntity opponent(GameTestHelper h, StaircaseAccessTests.Fixture f, ServerPlayer p) {
        h.assertTrue(FinaleController.start(p), "the fight begins");
        return (MinotaurEntity) f.level.getEntity(FinaleProgress.player(p.server, p.getUUID()).getUUID("Creature"));
    }

    /** However it goes, the House knows: worn out in the hand or shot to pieces, burnt, fallen out of the world, thrown and not fetched. */
    @GameTest(template = "empty", batch = "last_room_ways", timeoutTicks = 100)
    public static void aWeaponThatIsGoneIsNobodysFavorite(GameTestHelper h) {
        var level = h.getLevel();
        ServerPlayer p = NativeTestPlayers.survival(h, "lost_ways", UUID.randomUUID());
        HouseKeeping.get(p.server).forget(p.getUUID());
        try {
            var last = used(p, Items.STONE_AXE, 5);
            UUID next = WeaponHistory.identity(last);
            var wrong = new ArrayList<String>();
            java.util.function.BiConsumer<String, Runnable> way = (how, happens) -> {
                happens.run();
                if (!next.equals(WeaponHistory.favorite(p))) wrong.add(how);
            };
            way.accept("a sword worn out in the hand", () -> wearOut(h, p, used(p, Items.IRON_SWORD, 200)));
            way.accept("a bow shot to pieces", () -> {
                var bow = used(p, Items.BOW, 210);
                bow.setDamageValue(bow.getMaxDamage() - 1);
                p.setItemInHand(InteractionHand.MAIN_HAND, bow);
                p.getInventory().setItem(8, new ItemStack(Items.ARROW, 4));
                bow.releaseUsing(level, p, bow.getUseDuration(p) - 30);
                h.assertTrue(p.getMainHandItem().isEmpty(), "the bow comes apart as it looses");
            });
            way.accept("a sword burnt in lava", () -> {
                var e = new ItemEntity(level, p.getX(), p.getY() + 1, p.getZ(), used(p, Items.IRON_SWORD, 220));
                level.addFreshEntity(e);
                e.hurt(level.damageSources().lava(), 5);
                h.assertTrue(e.isRemoved(), "it burns");
            });
            way.accept("a sword fallen out of the world", () -> {
                var e = new ItemEntity(level, p.getX(), p.getY() + 1, p.getZ(), used(p, Items.IRON_SWORD, 230));
                level.addFreshEntity(e);
                e.setPos(e.getX(), level.getMinBuildHeight() - 70, e.getZ());
                e.baseTick();
                h.assertTrue(e.isRemoved(), "it is gone");
            });
            way.accept("a trident thrown and never fetched", () -> {
                var e = new ThrownTrident(level, p, used(p, Items.TRIDENT, 240));
                level.addFreshEntity(e);
                var tag = new net.minecraft.nbt.CompoundTag();
                e.addAdditionalSaveData(tag);
                tag.putShort("life", (short) 1199);
                e.readAdditionalSaveData(tag);
                e.tickDespawn();
                h.assertTrue(e.isRemoved(), "it is gone");
            });
            h.assertTrue(wrong.isEmpty(), "the House still asks for a weapon that is gone: " + wrong);

            // What is only out of the hand is not gone.
            var kept = used(p, Items.DIAMOND_SWORD, 300);
            UUID mine = WeaponHistory.identity(kept);
            var fallen = new ItemEntity(level, p.getX(), p.getY() + 1, p.getZ(), kept.copy());
            level.addFreshEntity(fallen);
            fallen.discard();
            h.assertTrue(mine.equals(WeaponHistory.favorite(p)), "one that somebody has picked up is still the favorite");
            wearOut(h, p, kept);
            h.assertTrue(next.equals(WeaponHistory.favorite(p)) && mine.equals(WeaponHistory.remembered(p)) && WeaponHistory.sample(p, mine).is(Items.DIAMOND_SWORD),
                    "worn out, it is not asked for any more, and the House remembers it as it was");
        } finally {
            NativeTestPlayers.remove(p);
        }
        h.succeed();
    }

    @GameTest(template = "empty", batch = "last_room_fight", timeoutTicks = 2400)
    public static void theLastFightCanBeWonAfterAFavoriteHasWornOut(GameTestHelper h) {
        PlaytestCommandTests.run(h, 571000, (f, t) -> {
            var p = PlaytestCommandTests.source(h, f, "worn_out_reader");
            PlaytestCommandTests.prisoner(f);
            var next = used(p, Items.IRON_SWORD, 5);
            wearOut(h, p, used(p, Items.IRON_SWORD, 250));
            p.setItemInHand(InteractionHand.MAIN_HAND, next);
            var creature = opponent(h, f, p);
            h.assertTrue(!strike(p, creature, new ItemStack(Items.IRON_SWORD)), "a sword they never used passes through");
            h.assertTrue(strike(p, creature, next) && creature.motion() == MinotaurEntity.WOUNDED, "the one they have used most of those there are wounds it");
            return true;
        });
    }

    @GameTest(template = "empty", batch = "last_room_midway", timeoutTicks = 2400)
    public static void aFightGoesOnWithTheNextWeaponWhenTheFirstIsLostInIt(GameTestHelper h) {
        PlaytestCommandTests.run(h, 571500, (f, t) -> {
            var p = PlaytestCommandTests.source(h, f, "midway_reader");
            PlaytestCommandTests.prisoner(f);
            var first = used(p, Items.IRON_SWORD, 250);
            var next = used(p, Items.IRON_AXE, 5);
            p.setItemInHand(InteractionHand.MAIN_HAND, first);
            p.getInventory().setItem(4, next);
            var creature = opponent(h, f, p);
            h.assertTrue(!strike(p, creature, next), "while the first is there, only it wounds");
            p.getInventory().setItem(4, next);
            wearOut(h, p, first);
            wearOut(h, p, next);
            ItemStack given = ItemStack.EMPTY;
            for (var s : p.getInventory().items) if (s.is(Items.STONE_SWORD)) given = s;
            h.assertTrue(!given.isEmpty(), "with none left, a stone sword is in the pack, as for a reader who came without a weapon");
            h.assertTrue(strike(p, creature, given) && creature.motion() == MinotaurEntity.WOUNDED, "and it wounds");
            return true;
        });
    }

    /** A chest at home or the bottom of the sea: the House cannot tell. It asks for what they have brought. On her shelf it can be fetched. */
    @GameTest(template = "empty", batch = "last_room_elsewhere", timeoutTicks = 2400)
    public static void theFightAsksForAWeaponTheReaderHasBrought(GameTestHelper h) {
        PlaytestCommandTests.run(h, 572000, (f, t) -> {
            var p = PlaytestCommandTests.source(h, f, "elsewhere_reader");
            PlaytestCommandTests.prisoner(f);
            var away = used(p, Items.IRON_SWORD, 250);
            var brought = used(p, Items.IRON_AXE, 5);
            UUID shelf = WeaponHistory.identity(away);
            p.setItemInHand(InteractionHand.MAIN_HAND, brought);
            h.assertTrue(WeaponHistory.identity(brought).equals(WeaponHistory.asked(p, List.of())), "neither with them nor on her shelf: the axe they did bring is asked for");
            h.assertTrue(shelf.equals(WeaponHistory.asked(p, List.of(away))) && shelf.equals(WeaponHistory.favorite(p)), "lying beside the cell, the favorite is");
            var mother = MotherCollection.get(p.server);
            p.server.overworld().getDataStorage().set("the_oldest_house_mother", new MotherCollection());
            try {
                MotherCollection.get(p.server).keepItem(away.copy(), p.registryAccess(), p.getUUID(), p.serverLevel().getGameTime());
                h.assertTrue(shelf.equals(WeaponHistory.asked(p, List.of())), "on her shelf, it is asked for still: they are told where it is");
                p.server.overworld().getDataStorage().set("the_oldest_house_mother", new MotherCollection());
                MotherCollection.get(p.server).keepFinaleItem(away.copy(), p.registryAccess(), UUID.randomUUID(), p.serverLevel().getGameTime());
                h.assertTrue(WeaponHistory.identity(brought).equals(WeaponHistory.asked(p, List.of())), "kept for good, since somebody else died here with it, it can never be fetched and is not asked for");
            } finally {
                p.server.overworld().getDataStorage().set("the_oldest_house_mother", mother);
            }
            var creature = opponent(h, f, p);
            h.assertTrue(strike(p, creature, brought) && creature.motion() == MinotaurEntity.WOUNDED, "the axe wounds it");
            return true;
        });
    }

    @GameTest(template = "empty", batch = "last_room_release", timeoutTicks = 2400)
    public static void theReleaseCanBeHadAfterAFavoriteHasWornOut(GameTestHelper h) {
        PlaytestCommandTests.run(h, 572500, (f, t) -> {
            var p = PlaytestCommandTests.source(h, f, "release_reader");
            PlaytestCommandTests.prisoner(f);
            var cell = FinaleArchitecture.cell(f.origin);
            p.teleportTo(f.level, cell.getX() + .5, cell.getY(), cell.getZ() - 1.5, 0, 0);
            for (var story : WitnessAccount.Story.values()) WitnessAccount.resolve(f.data(), p.getUUID(), story, "heard");
            WitnessAccount.markRead(f.data(), p.getUUID());
            var next = used(p, Items.IRON_AXE, 5);
            wearOut(h, p, used(p, Items.IRON_SWORD, 250));
            p.getInventory().setItem(4, next);
            p.setShiftKeyDown(true);
            h.assertTrue(!WitnessEnding.begin(p), "the axe in their pack is to be laid down first");
            p.getInventory().setItem(4, ItemStack.EMPTY);
            var laid = new ItemEntity(f.level, cell.getX() + 1.5, cell.getY(), cell.getZ() - 1.5, next);
            f.level.addFreshEntity(laid);
            h.assertTrue(WitnessEnding.begin(p), "with the axe beside the cell, the release begins");
            var record = FinaleProgress.player(p.server, p.getUUID());
            h.assertTrue(record.hasUUID("LaidDown") && record.getUUID("LaidDown").equals(laid.getUUID()) && FinaleProgress.phase(record) == FinaleProgress.Phase.RELEASE, "and the axe is what they laid down");
            p.setShiftKeyDown(false);
            return true;
        });
    }

    private static void write(GameTestHelper h, Journals data, ServerPlayer p, String words) {
        p.getInventory().setItem(5, data.issue(p));
        h.assertTrue(Journals.edit(p, 1, JournalTests.page(words)) == Journals.Edit.ACCEPTED, "they write in it, in the House");
    }

    private static ServerPlayer killed(StaircaseAccessTests.Fixture f, ServerPlayer p) {
        // Nothing hurts a reader whose client has not yet said that it is through to the other dimension.
        p.hasChangedDimension();
        p.hurt(p.damageSources().genericKill(), Float.MAX_VALUE);
        return again(f, p);
    }

    private static ServerPlayer again(StaircaseAccessTests.Fixture f, ServerPlayer p) {
        var fresh = p.server.getPlayerList().respawn(p, false, Entity.RemovalReason.KILLED);
        fresh.connection.player = fresh;
        f.players.remove(p);
        f.players.add(fresh);
        fresh.hasChangedDimension();
        fresh.setNoGravity(true);
        return fresh;
    }

    private static boolean shelfHoldsAJournal(ServerPlayer p) {
        return MotherCollection.get(p.server).all().stream().anyMatch(e -> !e.pet && Journals.owner(e.item(p.registryAccess())) != null);
    }

    /** Killed in the fight, everything they carry is the Mother's for good, but no journal: their own is with them in the cell, and a friend's goes back to the friend. */
    @GameTest(template = "empty", batch = "last_room_journal", timeoutTicks = 2400)
    public static void aReaderKilledInTheFightHasTheirJournalInTheCellAndItsLastPageOutside(GameTestHelper h) {
        ServerPlayer[] who = {null, null};
        MotherCollection[] mother = {null};
        PlaytestCommandTests.run(h, 573000, (f, t) -> {
            var data = Journals.get(f.level.getServer());
            if (who[0] == null) {
                who[0] = PlaytestCommandTests.source(h, f, "journal_fight");
                who[1] = PlaytestCommandTests.source(h, f, "journal_friend");
                PlaytestCommandTests.prisoner(f);
                write(h, data, who[0], "I counted the stairs on the way down and lost count twice.");
                who[0].getInventory().setItem(6, data.issue(who[1]));
                return false;
            }
            UUID id = who[0].getUUID(), friend = who[1].getUUID();
            if (mother[0] == null) {
                if (data.page(id, 1).text().isEmpty()) return false;
                mother[0] = MotherCollection.get(who[0].server);
                who[0].server.overworld().getDataStorage().set("the_oldest_house_mother", new MotherCollection());
                try {
                    h.assertTrue(FinaleController.start(who[0]), "the fight begins");
                    who[0] = killed(f, who[0]);
                    h.assertTrue(FinaleProgress.phase(who[0].server, id) == FinaleProgress.Phase.IMPRISONED && FinaleArchitecture.inCell(f.origin, who[0].position()), "they wake in the cell: " + FinaleProgress.phase(who[0].server, id) + " at " + who[0].position().subtract(Vec3.atLowerCornerOf(FinaleArchitecture.base(f.origin))));
                    h.assertTrue(!shelfHoldsAJournal(who[0]), "no journal is on the Mother's shelves");
                } finally {
                    who[0].server.overworld().getDataStorage().set("the_oldest_house_mother", mother[0]);
                }
                h.assertTrue(data.carries(who[0]) && data.wear(id) == 1 && data.contents(id).getIntArray("Soaked").length == 1 && data.page(id, 1).text().startsWith("I counted"),
                        "their journal is with them there, a stage more worn, and every word is still in it: carried " + data.carries(who[0]) + ", wear " + data.wear(id));
                return false;
            }
            if (!data.carries(who[1])) return false;
            h.assertTrue(data.wear(friend) == 1, "the friend's has found its way back to the friend");
            FinaleController.walkOut(who[0], f.origin);
            h.assertTrue(FinaleProgress.phase(who[0].server, id) == FinaleProgress.Phase.LOCKED_OUT && data.carries(who[0]) && Quotes.endingPage(who[0].server, id) == 2, "outside they still have it, with the House's last page in it");
            return true;
        });
    }

    /** Killed on the way up, they wake outside and are not let in again. Nothing that waits in the House could reach them any more. */
    @GameTest(template = "empty", batch = "last_room_outside", timeoutTicks = 2400)
    public static void aReaderTheHouseIsShutToGetsTheirJournalWhereTheyAre(GameTestHelper h) {
        ServerPlayer[] who = {null};
        int[] stage = {0};
        PlaytestCommandTests.run(h, 573500, (f, t) -> {
            var data = Journals.get(f.level.getServer());
            if (who[0] == null) {
                who[0] = PlaytestCommandTests.source(h, f, "journal_escape");
                write(h, data, who[0], "I will not look back on the way up.");
                return false;
            }
            UUID id = who[0].getUUID();
            if (stage[0] == 0) {
                if (data.page(id, 1).text().isEmpty()) return false;
                var record = FinaleProgress.player(who[0].server, id);
                record.putString("Phase", FinaleProgress.Phase.ESCAPE.name());
                FinaleProgress.save(who[0].server, id, record);
                who[0] = killed(f, who[0]);
                h.assertTrue(FinaleProgress.phase(who[0].server, id) == FinaleProgress.Phase.LOCKED_OUT && who[0].serverLevel() == who[0].server.overworld(), "they wake outside: " + FinaleProgress.phase(who[0].server, id) + " in " + who[0].serverLevel().dimension().location());
                h.assertTrue(data.carries(who[0]) && data.wear(id) == 1 && Quotes.endingPage(who[0].server, id) == 2, "with their journal, and the House's last page in it: carried " + data.carries(who[0]) + ", last page " + Quotes.endingPage(who[0].server, id));
                // Burnt out there afterwards, it does not wait for a door that never opens again.
                data.markLost(JournalTests.held(who[0]));
                who[0].getInventory().clearContent();
                stage[0] = 1;
                return false;
            }
            if (!data.carries(who[0])) return false;
            h.assertTrue(data.wear(id) == 2, "it is back in their hands, a stage more worn");
            return true;
        });
    }

    /** What waits for a hall, or lies in one, is out of reach once the House is shut to its reader: it comes to them, no worse for that. */
    @GameTest(template = "empty", batch = "last_room_shut", timeoutTicks = 2400)
    public static void aJournalLeftInTheHouseComesToAReaderItIsShutTo(GameTestHelper h) {
        ServerPlayer[] who = {null};
        int[] stage = {0};
        PlaytestCommandTests.run(h, 574000, (f, t) -> {
            var data = Journals.get(f.level.getServer());
            if (who[0] == null) {
                who[0] = PlaytestCommandTests.source(h, f, "journal_shut");
                who[0].getInventory().setItem(5, data.issue(who[0]));
            }
            var server = who[0].server;
            UUID id = who[0].getUUID();
            if (stage[0] == 0 || stage[0] == 2) {
                // First in a story room, where it is not left lying; then in a hall, where it is.
                boolean story = stage[0] == 0;
                var at = LabyrinthPlaces.base(f.origin, story ? LabyrinthPlace.HILL_NURSERY : LabyrinthPlace.STRAIGHT_HALL).offset(0, 1, story ? -6 : -3);
                FinaleProgress.phase(server, id, FinaleProgress.Phase.UNSEEN);
                who[0].teleportTo(f.level, at.getX() + .5, at.getY(), at.getZ() + .5, 0, 0);
                who[0] = killed(f, who[0]);
                int worn = story ? 1 : 2;
                h.assertTrue(PostMortem.waiting(server, id) == (story ? PostMortem.HALLS : 0) && data.wear(id) == worn && !data.returnLost(who[0]) && !data.carries(who[0]),
                        "left in the House, it stays there while they can come for it: waiting " + PostMortem.waiting(server, id) + ", wear " + data.wear(id));
                FinaleProgress.phase(server, id, FinaleProgress.Phase.LOCKED_OUT);
                stage[0]++;
                return false;
            }
            if (!data.carries(who[0])) return false;
            h.assertTrue(data.wear(id) == (stage[0] == 1 ? 1 : 2) && PostMortem.waiting(server, id) == 0, "with the House shut to them it is in their hands, no worse for that: wear " + data.wear(id));
            return stage[0]++ == 3;
        });
    }

    private static boolean refused(ServerPlayer p) {
        NativeTestPlayers.flush(p);
        return NativeTestPlayers.messages(p).stream().anyMatch(line -> line.contains("Hear more rooms"));
    }

    private static LecternMenu read(GameTestHelper h, ServerPlayer p, BlockPos stand) {
        p.gameMode.useItemOn(p, p.serverLevel(), p.getMainHandItem(), InteractionHand.MAIN_HAND, new BlockHitResult(Vec3.atCenterOf(stand), Direction.UP, stand, false));
        h.assertTrue(p.containerMenu instanceof LecternMenu, "the stand before the cell opens for " + p.getGameProfile().getName() + ": " + p.containerMenu);
        return (LecternMenu) p.containerMenu;
    }

    /**
     * The stand before the cell is there for everybody who has come down, and what each reads at it is their own account. The one copy that
     * lay on it used to be written over at every click, so whoever read there had the next reader's pages under their eyes, turned with
     * them, and could carry them off.
     */
    @GameTest(template = "empty", batch = "last_room_stand", timeoutTicks = 2400)
    public static void twoAtTheCellsStandEachReadTheirOwnAccount(GameTestHelper h) {
        PlaytestCommandTests.run(h, 574500, (f, t) -> {
            var stand = FinaleArchitecture.lectern(f.origin);
            f.put(f.level, stand, Blocks.AIR.defaultBlockState());
            FinaleArchitecture.stand(f.level, f.origin);
            var desk = (LecternBlockEntity) f.level.getBlockEntity(stand);
            var play = desk.getBook().copy();
            h.assertTrue(f.level.getBlockState(stand).getValue(LecternBlock.HAS_BOOK), "the play lies open on the stand for all to see");
            var first = PlaytestCommandTests.source(h, f, "first_reader");
            var second = PlaytestCommandTests.source(h, f, "second_reader");
            for (var p : List.of(first, second)) p.teleportTo(f.level, stand.getX() + .5, stand.getY(), stand.getZ() + 2, 180, 0);
            WitnessAccount.resolve(f.data(), first.getUUID(), WitnessAccount.Story.FLOORBOARDS, "heard");
            WitnessAccount.resolve(f.data(), first.getUUID(), WitnessAccount.Story.CLAP, "heard");
            WitnessAccount.resolve(f.data(), second.getUUID(), WitnessAccount.Story.HARRIGAN, "heard");
            java.util.function.Function<ServerPlayer, WrittenBookContent> account =
                    p -> WitnessAccount.book(f.data(), p.getUUID(), p.getGameProfile().getName(), false).get(DataComponents.WRITTEN_BOOK_CONTENT);
            java.util.function.Function<LecternMenu, WrittenBookContent> open = menu -> menu.getBook().get(DataComponents.WRITTEN_BOOK_CONTENT);

            var one = read(h, first, stand);
            h.assertTrue(open.apply(one).equals(account.apply(first)), "the first reads their own account");
            h.assertTrue(one.clickMenuButton(first, LecternMenu.BUTTON_NEXT_PAGE) && one.getPage() == 1, "and turns to its second page");
            var two = read(h, second, stand);
            h.assertTrue(open.apply(two).equals(account.apply(second)) && two.getPage() == 0, "the second opens theirs at its first page: " + two.getPage());
            h.assertTrue(first.containerMenu == one && open.apply(one).equals(account.apply(first)) && one.getPage() == 1,
                    "and the first still has their own before them, at the page they were on: " + open.apply(one).author() + ", page " + one.getPage());
            h.assertTrue(two.clickMenuButton(second, LecternMenu.BUTTON_NEXT_PAGE) && one.getPage() == 1 && two.getPage() == 1, "each turns their own pages");
            h.assertTrue(!one.clickMenuButton(first, LecternMenu.BUTTON_TAKE_BOOK) && !two.clickMenuButton(second, LecternMenu.BUTTON_TAKE_BOOK), "there is nothing to take from it");
            for (var p : List.of(first, second)) {
                long carried = p.getInventory().items.stream().filter(s -> s.has(DataComponents.WRITTEN_BOOK_CONTENT)).count();
                h.assertTrue(carried == 1 && p.getInventory().items.stream().anyMatch(s -> WitnessAccount.ownedBook(s, p.getUUID())),
                        "each has one copy of their own to carry, as before: " + carried);
            }
            h.assertTrue(ItemStack.isSameItemSameComponents(desk.getBook(), play), "the play is still what lies on the stand: " + desk.getBook().getHoverName().getString());

            h.assertTrue(refused(second), "whoever has heard too little is told so");
            // Whoever is past choosing reads their own there as well, not what somebody else left open, and nobody sends them back for more.
            second.closeContainer();
            FinaleProgress.phase(second.server, second.getUUID(), FinaleProgress.Phase.FIGHT);
            h.assertTrue(open.apply(read(h, second, stand)).equals(account.apply(second)), "in the fight it is their own account still");
            h.assertTrue(!refused(second), "and nobody tells them there to hear more rooms");
            second.closeContainer();
            FinaleProgress.phase(second.server, second.getUUID(), FinaleProgress.Phase.ESCAPED);
            h.assertTrue(open.apply(read(h, second, stand)).equals(WitnessAccount.book(f.data(), second.getUUID(), second.getGameProfile().getName(), true).get(DataComponents.WRITTEN_BOOK_CONTENT))
                    && !refused(second), "once it is behind them it is the completed one");
            // A world from before, in which somebody carried the book off.
            first.closeContainer();
            desk.setBook(ItemStack.EMPTY);
            f.level.setBlock(stand, f.level.getBlockState(stand).setValue(LecternBlock.HAS_BOOK, false), 3);
            h.assertTrue(open.apply(read(h, first, stand)).equals(account.apply(first)), "at an empty stand they read their own all the same");
            h.assertTrue(ItemStack.isSameItemSameComponents(desk.getBook(), play) && f.level.getBlockState(stand).getValue(LecternBlock.HAS_BOOK), "and the play is on it again");
            // And the stand as it was laid until 0.4.833: the play on it, and nothing of it to be seen.
            first.closeContainer();
            f.level.setBlock(stand, f.level.getBlockState(stand).setValue(LecternBlock.HAS_BOOK, false), 3);
            h.assertTrue(ItemStack.isSameItemSameComponents(desk.getBook(), play), "the play is on it all the while");
            h.assertTrue(open.apply(read(h, first, stand)).equals(account.apply(first)) && f.level.getBlockState(stand).getValue(LecternBlock.HAS_BOOK), "and from the first reading on it is seen there");
            first.closeContainer();
            second.closeContainer();
            return true;
        });
    }

    @AfterBatch(batch = "last_room_stand") public static void standDone(ServerLevel l) { PlaytestCommandTests.cleanup(); }
    @AfterBatch(batch = "last_room_journal") public static void journalDone(ServerLevel l) { PlaytestCommandTests.cleanup(); }
    @AfterBatch(batch = "last_room_outside") public static void outsideDone(ServerLevel l) { PlaytestCommandTests.cleanup(); }
    @AfterBatch(batch = "last_room_shut") public static void shutDone(ServerLevel l) { PlaytestCommandTests.cleanup(); }
    @AfterBatch(batch = "last_room_fight") public static void fightDone(ServerLevel l) { PlaytestCommandTests.cleanup(); }
    @AfterBatch(batch = "last_room_midway") public static void midwayDone(ServerLevel l) { PlaytestCommandTests.cleanup(); }
    @AfterBatch(batch = "last_room_elsewhere") public static void elsewhereDone(ServerLevel l) { PlaytestCommandTests.cleanup(); }
    @AfterBatch(batch = "last_room_release") public static void releaseDone(ServerLevel l) { PlaytestCommandTests.cleanup(); }
}
