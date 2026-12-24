package io.github.knaitoe.theoldesthouse.gametest;

import io.github.knaitoe.theoldesthouse.TheOldestHouse;
import io.github.knaitoe.theoldesthouse.house.BookPages;
import io.github.knaitoe.theoldesthouse.house.HouseText;
import io.github.knaitoe.theoldesthouse.house.HouseWriting;
import io.github.knaitoe.theoldesthouse.labyrinth.*;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.ChatFormatting;
import net.minecraft.core.component.DataComponents;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.network.chat.ClickEvent;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.HoverEvent;
import net.minecraft.network.chat.Style;
import net.minecraft.util.FormattedCharSequence;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;

@GameTestHolder(TheOldestHouse.MOD_ID+"_writing")
@PrefixGameTestTemplate(false)
public final class WritingTests {
    private record Letter(int index, Style style, int cp) {}
    private static List<Letter> letters(FormattedCharSequence sequence) {
        List<Letter> result = new ArrayList<>();
        sequence.accept((index, style, cp) -> { result.add(new Letter(index, style, cp)); return true; });
        return result;
    }

    @GameTest(template = "empty")
    public static void blueWordRespectsBoundariesAndExistingStyles(GameTestHelper helper) {
        Style ink = Style.EMPTY.withColor(ChatFormatting.RED).withFont(HouseWriting.KAREN_FONT)
                .withItalic(true).withStrikethrough(true)
                .withClickEvent(new ClickEvent(ClickEvent.Action.RUN_COMMAND, "/help"))
                .withHoverEvent(new HoverEvent(HoverEvent.Action.SHOW_TEXT, Component.literal("Original annotation")));
        Component original = Component.literal("Household HOUSE's boathouse house2 _house House\u0301 (hOuSe).").withStyle(ink);
        Component colored = HouseText.color(original);
        helper.assertTrue(original.getString().equals(colored.getString()), "formatting changed the story");
        List<Letter> actual = letters(colored.getVisualOrderText());
        for (int i = 0; i < actual.size(); i++) {
            int last = original.getString().indexOf("hOuSe");
            boolean blue = (i >= 10 && i < 15) || (i >= last && i < last + 5);
            helper.assertTrue(actual.get(i).style().equals(blue ? ink.withColor(HouseText.INK_BLUE) : ink),
                    "wrong color or lost annotation at " + i);
        }
        helper.assertTrue(original.getStyle().equals(ink), "the source was mutated");
        helper.succeed();
    }

    /**
     * 0.4.830: the line over the hotbar has a row of its own, nine high and two more on either side; the chat's rows, nine each, come up from forty over the
     * bottom of the screen, and from the third on they lay over it.
     */
    @GameTest(template = "empty")
    public static void whatIsSaidOverTheHotbarStandsClearOfTheChat(GameTestHelper helper) {
        for (int usual : new int[]{68, 78, 88}) for (int rows = 0; rows <= 10; rows++) {
            int chat = rows == 0 ? 0 : 40 + 9 * rows, row = Dialogue.row(usual, chat);
            helper.assertTrue(row - 7 >= chat, rows + " rows of chat reach " + chat + " over the bottom of the screen, and the line's own foot stands at " + (row - 7));
            helper.assertTrue(rows > 2 || row == usual, "with one or two rows of chat it is where the game has it: " + row);
            helper.assertTrue(row >= usual && row <= Math.max(usual, chat + 10), "and no higher than it needs to be: " + row);
        }
        helper.succeed();
    }

    @GameTest(template = "empty")
    public static void blueWordCrossesStyledComponentsAndPreservesSinkIndices(GameTestHelper helper) {
        Style one = Style.EMPTY.withFont(HouseWriting.ZAMPANO_FONT).withBold(true);
        Style two = Style.EMPTY.withFont(HouseWriting.KAREN_FONT).withUnderlined(true);
        FormattedCharSequence original = FormattedCharSequence.composite(
                FormattedCharSequence.forward("a Ho", one), FormattedCharSequence.forward("use!", two));
        List<Letter> before = letters(original), after = letters(HouseText.color(original, 0xFFFFFF));
        helper.assertTrue(before.size() == after.size(), "characters were added or removed");
        for (int i = 0; i < before.size(); i++) {
            Letter old = before.get(i), now = after.get(i);
            helper.assertTrue(old.cp() == now.cp() && old.index() == now.index(), "sink indices changed");
            helper.assertTrue(now.style().equals(i >= 2 && i < 7 ? old.style().withColor(HouseText.SCREEN_BLUE) : old.style()),
                    "a split word lost its original font or emphasis");
        }
        int[] calls = {0};
        helper.assertTrue(!HouseText.color(original, 0).accept((index, style, cp) -> ++calls[0] < 3) && calls[0] == 3,
                "the native sink's early termination was ignored");
        helper.succeed();
    }

    @GameTest(template = "empty")
    public static void savedChildAlternatesRemainBlueAndDoNotChange(GameTestHelper helper) {
        Component page = HouseWriting.page(HouseWriting.WritingStyle.CHILD, "the house's door. house HOUSE.");
        ItemStack book = HouseWriting.book("Old house notes", "Daisy", List.of(page));
        ItemStack restored = ItemStack.parseOptional(helper.getLevel().registryAccess(),
                (net.minecraft.nbt.CompoundTag) book.save(helper.getLevel().registryAccess()));
        Component saved = restored.get(DataComponents.WRITTEN_BOOK_CONTENT).pages().getFirst().raw();
        List<Letter> before = letters(saved.getVisualOrderText()), after = letters(HouseText.color(saved.getVisualOrderText(), 0));
        helper.assertTrue(before.stream().anyMatch(c -> c.cp() >= 0xE100 && c.cp() < 0xE120), "no saved alternate glyphs");
        helper.assertTrue(before.size() == after.size(), "saved letters were decoded into different glyphs");
        for (int i = 0; i < before.size(); i++) {
            boolean word = (i >= 4 && i < 9) || (i >= 18 && i < 23) || (i >= 24 && i < 29);
            helper.assertTrue(before.get(i).cp() == after.get(i).cp(), "a saved alternate changed");
            helper.assertTrue(HouseWriting.CHILD_FONT.equals(after.get(i).style().getFont()), "lost child hand");
            helper.assertTrue(!word || after.get(i).style().getColor().getValue() == HouseText.INK_BLUE, "saved House word is not blue");
        }
        helper.succeed();
    }

    @GameTest(template = "empty")
    public static void displayFormattingLeavesChatAndTranslationsIntact(GameTestHelper helper) {
        Component source = Component.translatableWithFallback("test.house", "Welcome to the %s.", Component.literal("House"));
        FormattedCharSequence sequence = source.getVisualOrderText();
        HouseText.color(sequence, 0xFFFFFF).accept((index, style, cp) -> true);
        helper.assertTrue(source.getContents() instanceof net.minecraft.network.chat.contents.TranslatableContents,
                "the display pass flattened stored translations");
        helper.assertTrue(source.getString().equals("Welcome to the House."), "the displayed words changed");
        helper.assertTrue(source.getStyle().getColor() == null, "the chat source was recolored");
        List<Letter> actual = letters(HouseText.color(sequence, 0xFFFFFF));
        helper.assertTrue(actual.subList(15,20).stream().allMatch(c -> c.style().getColor().getValue() == HouseText.SCREEN_BLUE),
                "a localized House word was missed");
        helper.succeed();
    }

    @GameTest(template = "empty")
    public static void theMinotaurIsRedOnlyInLiterature(GameTestHelper helper) {
        String text = "The Minotaur's house. minotaurs Minotaur2 MINOTAUR";
        FormattedCharSequence sequence = Component.literal(text).getVisualOrderText();
        int first = text.indexOf("Minotaur'"), house = text.indexOf("house"), last = text.indexOf("MINOTAUR");
        // Outside a book or page: chat, tooltips, signs and the HUD keep only the blue House word.
        List<Letter> plain = letters(HouseText.color(sequence, 0));
        for (int i = 0; i < plain.size(); i++) {
            boolean blue = i >= house && i < house + 5;
            helper.assertTrue(blue ? plain.get(i).style().getColor().getValue() == HouseText.INK_BLUE : plain.get(i).style().getColor() == null,
                    "outside literature only the House word is colored, at " + i);
        }
        helper.assertTrue(HouseText.color(Component.literal("the Minotaur")).getString().equals("the Minotaur")
                && letters(HouseText.color(Component.literal("the Minotaur")).getVisualOrderText()).stream().allMatch(c -> c.style().getColor() == null),
                "a baked page outside literature leaves the Minotaur alone");
        List<Letter> before = letters(sequence), inBook;
        HouseText.enterLiterature();
        try {
            inBook = letters(HouseText.color(sequence, 0));
        } finally {
            HouseText.leaveLiterature();
        }
        helper.assertTrue(!HouseText.inLiterature(), "leaving the page ends literature");
        helper.assertTrue(before.size() == inBook.size(), "characters were added or removed");
        for (int i = 0; i < inBook.size(); i++) {
            boolean red = (i >= first && i < first + 8) || (i >= last && i < last + 8), blue = i >= house && i < house + 5;
            var color = inBook.get(i).style().getColor();
            helper.assertTrue(before.get(i).cp() == inBook.get(i).cp() && before.get(i).index() == inBook.get(i).index(), "sink indices changed");
            helper.assertTrue(red ? color != null && color.getValue() == HouseText.INK_RED : blue ? color != null && color.getValue() == HouseText.INK_BLUE : color == null,
                    "in a book the Minotaur is red, the House blue and nothing else, at " + i);
        }
        HouseText.enterLiterature();
        try {
            helper.assertTrue(letters(HouseText.color(Component.literal("the Minotaur").getVisualOrderText(), 0xFFFFFF)).subList(4, 12).stream()
                    .allMatch(c -> c.style().getColor().getValue() == HouseText.SCREEN_RED), "against a dark page the red is the lighter red");
        } finally {
            HouseText.leaveLiterature();
        }
        List<Letter> embers = letters(HouseText.literature(Component.literal("the Minotaur")).getVisualOrderText());
        helper.assertTrue(embers.subList(4, 12).stream().allMatch(c -> c.style().getColor().getValue() == HouseText.INK_RED),
                "literature drawn outside a book (the House of Leaves' embers) carries the red itself");
        helper.succeed();
    }

    /**
     * 0.4.830: the game draws fourteen lines of a page and says nothing about the rest. The notebook in the back seat lost the sentence it was
     * written for, the household's sheets who had signed them, the den's note what to do; and in an old world the camera's print its one
     * line of words.
     */
    @GameTest(template = "empty")
    public static void noFoundPaperRunsPastTheFootOfItsPage(GameTestHelper helper) {
        String wide = "W".repeat(16);
        var papers = new java.util.LinkedHashMap<ItemStack, String>();
        papers.put(BackseatNotebook.original(new java.util.UUID(0, 0)), "was the one holding the wheel steady.");
        papers.put(CampSession.schedule(), "THREE");
        papers.put(CampSession.incident(), "Director's signature");
        papers.put(MotherOfStrays.denNote(), "Stairs rise beside the gallery.");
        papers.put(ModelHome.binder(), "with buyers.");
        ItemStack mill = new ItemStack(net.minecraft.world.item.Items.WRITTEN_BOOK);
        mill.set(DataComponents.WRITTEN_BOOK_CONTENT, MillLetterItem.content());
        papers.put(mill, "The company secretary");
        CompoundTag nights = new CompoundTag();
        for (int i = 0; i < 8; i++) nights.putLong("ArrivalTime" + i, 123_456_789L);
        nights.putInt("ArrivalTicks4", 500);
        var print = DevilsRockNights.motionPrint(nights);
        papers.put(print, "before the image became mine.");
        // A camera prints the hour, as the one at the rock does, and not what the server counts by.
        String hours = print.get(DataComponents.WRITTEN_BOOK_CONTENT).pages().getFirst().raw().getString();
        helper.assertTrue(hours.contains("Page 5: 1:30 AM\n") && hours.contains("Page 1: 1:06 AM\n") && !hours.contains("tick"), "the times on the print: " + hours);
        for (var room : StaircaseLeakRooms.Kind.values()) if (room.household()) for (String result : new String[]{"success", "walked"}) for (boolean other : new boolean[]{false, true}) {
            CompoundTag chore = new CompoundTag();
            chore.putBoolean("Unlaid", other);chore.putBoolean("Wrong", other);
            chore.putString("Button", "the one with the anchor on it");chore.putString("Kept", "the striped pillowcase");
            String text = StaircaseHouseholdTexts.account(room, result, wide, chore);
            papers.put(HouseWriting.book(room + " " + result, "The household", List.of(HouseWriting.page(HouseWriting.WritingStyle.KAREN, text))), text.substring(text.lastIndexOf('\n') + 1));
        }
        List<String> wrong = new ArrayList<>();
        papers.forEach((paper, last) -> {
            var content = paper.get(DataComponents.WRITTEN_BOOK_CONTENT);var all = new StringBuilder();int n = 0;
            for (var page : content.pages()) {
                n++;all.append(page.raw().getString()).append(' ');int lines = BookPages.lines(page.raw());
                if (lines > BookPages.LINES) wrong.add(content.title().raw() + ", page " + n + ": " + lines + " lines");
            }
            if (!all.toString().contains(last)) wrong.add(content.title().raw() + " does not say \"" + last + "\"");
        });
        helper.assertTrue(papers.size() >= 30 && wrong.isEmpty(), "the game cuts these off without a word: " + wrong);
        helper.succeed();
    }

    /** 0.4.830: what is carried over to a page of its own keeps its hand and its crossings out, and a page that was right is left alone. */
    @GameTest(template = "empty")
    public static void aPageTooLongGoesOnOverleafInItsOwnHand(GameTestHelper helper) {
        var page = Component.empty().append(HouseWriting.page(HouseWriting.WritingStyle.WILL, "Measured the north wall again. Inside is still longer. Tom says the house is holding the tape wrong.\n\n"))
                .append(HouseWriting.page(HouseWriting.WritingStyle.ZAMPANO, "The discrepancy is probably clerical. ").copy().withStyle(style -> style.withStrikethrough(true)))
                .append(HouseWriting.page(HouseWriting.WritingStyle.ZAMPANO, "Check the third survey. Then check who made it, and whether anybody saw them do it. "))
                .append(HouseWriting.page(HouseWriting.WritingStyle.KAREN, "I know what color the rug was yesterday, and I know how that sounds. Both things can be true, and in this house both of them are. Will has stopped writing the numbers down where I can see them.\n\nKaren"));
        var whole = BookPages.whole(page);var were = letters(page.getVisualOrderText());var are = new ArrayList<Letter>();
        for (var part : whole) {
            helper.assertTrue(BookPages.lines(part) <= BookPages.LINES && !part.getString().isBlank(), "a part of it the game would cut: " + BookPages.lines(part) + " lines");
            helper.assertTrue(part.getString().equals(part.getString().strip()), "a part that begins or ends with nothing: \"" + part.getString() + "\"");
            are.addAll(letters(part.getVisualOrderText()));
        }
        helper.assertTrue(BookPages.lines(page) > BookPages.LINES && whole.size() == 2, "too long for one page and not for two: " + BookPages.lines(page) + " lines, " + whole.size() + " pages");
        helper.assertTrue(BookPages.sentences(whole.get(0).getString().substring(whole.get(0).getString().lastIndexOf('\n') + 1)).getLast().endsWith("."), "a page ends where a sentence does: " + whole.get(0).getString());
        were.removeIf(letter -> Character.isWhitespace(letter.cp()));are.removeIf(letter -> Character.isWhitespace(letter.cp()));
        helper.assertTrue(were.size() == are.size(), "no letter lost or added: " + were.size() + ", " + are.size());
        for (int i = 0; i < were.size(); i++)
            helper.assertTrue(were.get(i).cp() == are.get(i).cp() && were.get(i).style().equals(are.get(i).style()), "another letter or another hand at " + i);

        var right = HouseWriting.page(HouseWriting.WritingStyle.KAREN, "I know what color the rug was yesterday.\n\nKaren");
        helper.assertTrue(BookPages.whole(right).size() == 1 && BookPages.whole(right).get(0) == right, "a page that was right is the same page");
        // The game's own print, to the pixel: an i is two wide and a page a hundred and fourteen.
        helper.assertTrue(BookPages.lines(Component.literal("i".repeat(57))) == 1 && BookPages.lines(Component.literal("i".repeat(58))) == 2, "fifty-seven letters i to a line");
        helper.assertTrue(BookPages.lines(Component.literal("i".repeat(38)).withStyle(ChatFormatting.BOLD)) == 1 && BookPages.lines(Component.literal("i".repeat(39)).withStyle(ChatFormatting.BOLD)) == 2, "a bold letter is a pixel wider");
        // One sentence that never ends breaks between its words, and one word that never ends anywhere at all.
        String words = "word ".repeat(200).strip(), word = "word".repeat(200);
        helper.assertTrue(BookPages.whole(Component.literal(words)).stream().allMatch(part -> BookPages.lines(part) <= BookPages.LINES && part.getString().startsWith("word") && part.getString().endsWith("word")), "a word was torn in two");
        helper.assertTrue(String.join("", BookPages.whole(Component.literal(word)).stream().map(Component::getString).toList()).equals(word), "a word longer than a page keeps every letter");
        // What only the reader's own game can spell out is not taken apart here.
        var key = Component.translatable("book.byAuthor").append(words);
        helper.assertTrue(BookPages.whole(key).size() == 1 && BookPages.whole(key).get(0) == key, "a line in the reader's own language stays as it is");
        helper.succeed();
    }

    /** 0.4.830: a list, a form and a little map keep the lines they were written in. The stories' pager made one paragraph of them. */
    @GameTest(template = "empty")
    public static void aListKeepsItsLines(GameTestHelper helper) {
        List<String> wrong = new ArrayList<>();
        java.util.function.BiConsumer<ItemStack, String> says = (paper, lines) -> {
            var pages = paper.get(DataComponents.WRITTEN_BOOK_CONTENT).pages().stream().map(page -> page.raw().getString()).toList();
            if (pages.stream().noneMatch(page -> page.contains(lines))) wrong.add(paper.get(DataComponents.WRITTEN_BOOK_CONTENT).title().raw() + ": " + lines.replace("\n", " / ") + " in " + pages);
        };
        says.accept(DeerRoadTexts.source(), "In a collision:\n1. Hazard lights on.\n2. Set your warning triangle on the hatched shoulder behind the vehicle.\n3. Keep off the carriageway.\n4. Flag the next vehicle from the shoulder.");
        says.accept(SwimmerTexts.source(), "\n2. Clear the pool.\n3. Cover on. Two to pull, from the reel side.\n4. Hall lights off, bank by bank.\n5. Out by the fire door. Check it shuts.");
        says.accept(StoreroomTexts.source(), "GET:\n1. ink. black. the big bottle\n2. needles (the sterile ones, in the packs)\n3. ");
        says.accept(LowryTexts.source(), "BAY 1 ......\nBAY 2 ......\nBAY 3 ......\nBAY 4 ......");
        says.accept(LongerTexts.source(), "Set: table radio, walnut case.\nFault: hums. Will not hold a station.\nPromised: Friday.");
        says.accept(NotYetTexts.source(), "BEDS: TWENTY-ONE.\nKEPT: THREE.\nGOT UP: ALL THE REST.");
        says.accept(GrowingThingsTexts.source(), "Don't wait for me.\n\u2014 S.");
        says.accept(LastCrossingTexts.source(), "INTAKE: E, E, H, E\nGAUGE: V, V, V, V\nCABLE: H, P, P, H\nRAMP: P, H, E, E");
        says.accept(PolybiusTexts.account("Explorer", new CompoundTag()), "SUBJECT: Explorer\nSESSIONS: ");
        // The maps: what stands under a thing stands under it in the book's own print too.
        says.accept(PittTexts.account("Explorer", new CompoundTag()), "[2]-O\n     |\n     B\n     |\n    [3]");
        says.accept(PittTexts.account("Explorer", new CompoundTag()), "[1]=TOMB=o\n          hole");
        // Prose that only its source wraps still runs on.
        for (int title = 0; title < LowryReading.TITLES; title++) {
            var pages = LowryReading.paperback(title, "R. Alder").get(DataComponents.WRITTEN_BOOK_CONTENT).pages();
            for (var page : pages) if (page.raw().getString().matches("(?s).*[a-z,] ?\n[a-z].*")) wrong.add("a line broken in the middle of a sentence: " + page.raw().getString().replace("\n", " / "));
        }
        helper.assertTrue(wrong.isEmpty(), "run together: " + wrong);
        helper.succeed();
    }

    @GameTest(template = "empty")
    public static void exportNativeSerialsForClientWrapping(GameTestHelper helper) throws Exception {
        var player = helper.makeMockServerPlayerInLevel();
        try {
            com.google.gson.JsonArray pages = new com.google.gson.JsonArray();
            var specimens = new java.util.ArrayList<>(io.github.knaitoe.theoldesthouse.house.HouseMarginalia.samples(player));
            specimens.addAll(io.github.knaitoe.theoldesthouse.house.HouseCorrespondence.samples(player));
            helper.assertTrue(specimens.size()==125+io.github.knaitoe.theoldesthouse.house.NovelCorrespondence.all().size()+io.github.knaitoe.theoldesthouse.house.HallNotes.all().size(),"the complete original, novel-source and hallway-note correspondence corpus is required: "+specimens.size());
            specimens.addAll(io.github.knaitoe.theoldesthouse.house.ExpeditionInquiry.specimens());
            var staircase=staircaseSpecimens(player);specimens.addAll(staircase);
            for(int draft=0;draft<3;draft++)specimens.add(io.github.knaitoe.theoldesthouse.labyrinth.NovelTexts.archiveDraft(draft));
            var progress=accountSpecimens();specimens.addAll(progress);
            for (ItemStack book : specimens) {
                var content = book.get(DataComponents.WRITTEN_BOOK_CONTENT);
                for (var page : content.pages()) {
                    com.google.gson.JsonObject entry = new com.google.gson.JsonObject();
                    entry.addProperty("title", content.title().raw());
                    com.google.gson.JsonArray segments = new com.google.gson.JsonArray();
                    page.raw().visit((style, text) -> {
                        com.google.gson.JsonObject segment = new com.google.gson.JsonObject();
                        segment.addProperty("text", text);
                        segment.addProperty("font", style.getFont().toString());
                        segment.addProperty("bold", style.isBold());
                        segment.addProperty("strikethrough", style.isStrikethrough());
                        segments.add(segment);
                        return java.util.Optional.empty();
                    }, Style.EMPTY);
                    entry.add("segments", segments);pages.add(entry);
                }
            }
            java.nio.file.Path folder = java.nio.file.Path.of("../build/font-smoke");
            java.nio.file.Files.createDirectories(folder);
            java.nio.file.Files.writeString(folder.resolve("serial-pages.json"), pages.toString());
            helper.assertTrue(staircase.size() >= 16 && specimens.size() == 132 + io.github.knaitoe.theoldesthouse.house.NovelCorrespondence.all().size() + io.github.knaitoe.theoldesthouse.house.HallNotes.all().size() + staircase.size() + progress.size() && pages.size() >= 700, "the real correspondence and personal staircase corpus is incomplete");
        } finally { helper.getLevel().getServer().getPlayerList().remove(player); }
        helper.succeed();
    }
    /**
     * Every staircase leaf the writer can produce at its widest (longest names and places, counts
     * at the native maximum, every narrator, phrasing and frame line), plus real accounts written
     * from a native player's record through every narrator.
     */
    /** Render every new account page, including the widest counts, kind hints and unfinished entries. */
    private static java.util.List<ItemStack> accountSpecimens(){
        var books=new java.util.ArrayList<ItemStack>();
        for(int count:new int[]{0,11,43}){
            var data=new io.github.knaitoe.theoldesthouse.labyrinth.LabyrinthData();var id=java.util.UUID.randomUUID();
            var own=new CompoundTag();var begun=new CompoundTag();
            for(var story:io.github.knaitoe.theoldesthouse.labyrinth.WitnessAccount.Story.values())begun.putBoolean(story.id,true);
            own.put("Begun",begun);data.setStateEntry(io.github.knaitoe.theoldesthouse.labyrinth.WitnessAccount.STATE,id.toString(),own);
            int added=0;
            for(var story:io.github.knaitoe.theoldesthouse.labyrinth.WitnessAccount.Story.values()){
                if(added>=count)break;if(count==11&&!story.kind.equals("survival"))continue;
                io.github.knaitoe.theoldesthouse.labyrinth.WitnessAccount.resolve(data,id,story,"heard");added++;
            }
            var account=io.github.knaitoe.theoldesthouse.labyrinth.WitnessAccount.book(data,id,"reader",false);
            var pages=account.get(DataComponents.WRITTEN_BOOK_CONTENT).pages().stream().map(page->page.raw())
                    .filter(page->{String text=page.getString();return text.contains("THE ACCOUNT SO FAR")||text.contains("OTHER ENDINGS")||text.contains("left this part unfinished");}).toList();
            books.add(io.github.knaitoe.theoldesthouse.house.HouseWriting.book("An account","reader",pages));
        }
        // 0.4.580: every page of the account with every room ended. A room's pages were left out of this check while each room was
        // one page whatever its length; they run on over as many as they need now, and the client's fonts confirm each is shown whole.
        var whole=new io.github.knaitoe.theoldesthouse.labyrinth.LabyrinthData();var reader=java.util.UUID.randomUUID();
        for(var story:io.github.knaitoe.theoldesthouse.labyrinth.WitnessAccount.Story.values())io.github.knaitoe.theoldesthouse.labyrinth.WitnessAccount.resolve(whole,reader,story,"heard");
        books.add(io.github.knaitoe.theoldesthouse.labyrinth.WitnessAccount.book(whole,reader,"reader",false));
        // 0.4.159: the House's opening of the account, at its longest and as the owner wrote it, in its own plain type.
        String[][] nights={{"glasses","paper","4","3","collared_coat","riding_boots","covered_after","lantern","window","RUNAWAY"},{"paper","paper","0","","trench","","","woman","in","HAVEN"},{"phone","phone","11","","barn","barn","turned_after","middle","lattice","DANGER"}};
        for(String[] n:nights){
            var seen=new CompoundTag();var waiting=new CompoundTag();waiting.putString("First",n[0]);waiting.putString("Kept",n[1]);waiting.putBoolean("Waited",true);seen.put("waiting",waiting);
            var bath=new CompoundTag();bath.putInt("Item",Integer.parseInt(n[2]));bath.putInt("Used",Integer.parseInt(n[3].isEmpty()?n[2]:n[3]));bath.putBoolean("Tap",true);bath.putBoolean("LightOff",true);seen.put("bathroom",bath);
            // 0.4.169: a wardrobe garment is kept by itself beside its set; the longest names are the widest pages.
            var coat=new CompoundTag();var worn=io.github.knaitoe.theoldesthouse.labyrinth.HouseReadWardrobe.byId(n[4]);coat.putString("Coat",worn!=null&&!n[4].equals(io.github.knaitoe.theoldesthouse.labyrinth.HouseReadWardrobe.SETS[worn.set()])?io.github.knaitoe.theoldesthouse.labyrinth.HouseReadWardrobe.SETS[worn.set()]:n[4]);if(worn!=null)coat.putString("CoatId",n[4]);
            if(n[5].contains("_"))coat.putString("BootsId",n[5]);else if(!n[5].isEmpty())coat.putString("Boots",n[5]);if(!n[6].isEmpty())coat.putString("Mirror",n[6]);seen.put("coatroom",coat);
            var eaves=new CompoundTag();eaves.putString("Stood",n[7]);eaves.putBoolean("Song",true);seen.put("shelter",eaves);
            var porch=new CompoundTag();porch.putString("First",n[8]);porch.putBoolean("Hidden",true);porch.putBoolean("Table",true);porch.putBoolean("Trees",true);seen.put("porch",porch);
            // 0.4.196: the kitchen table with its widest drawn face and body, on the widest night.
            if(n==nights[0]){var kitchen=new CompoundTag();kitchen.putBoolean("Hung",true);kitchen.putBoolean("Alike",true);kitchen.putInt("Mood",5);kitchen.putInt("Body",1);seen.put("kitchen",kitchen);}
            var pages=io.github.knaitoe.theoldesthouse.labyrinth.HouseReadProse.pages(io.github.knaitoe.theoldesthouse.labyrinth.HouseReadProse.opening(seen,true,n[9])).stream().map(page->io.github.knaitoe.theoldesthouse.house.HouseWriting.page(io.github.knaitoe.theoldesthouse.house.HouseWriting.WritingStyle.PLAIN,page)).toList();
            books.add(io.github.knaitoe.theoldesthouse.house.HouseWriting.book("The House's opening","reader",pages));
        }
        return books;
    }
    private static List<ItemStack> staircaseSpecimens(net.minecraft.server.level.ServerPlayer p) {
        var books=new ArrayList<ItemStack>();var voices=io.github.knaitoe.theoldesthouse.labyrinth.StaircaseProse.Voice.values();var all=io.github.knaitoe.theoldesthouse.labyrinth.StaircaseProse.specimens();
        for(int v=0;v<voices.length;v++){var pages=all.get(v);var hand=io.github.knaitoe.theoldesthouse.labyrinth.StaircaseAccount.hand(voices[v].hand);
            for(int from=0;from<pages.size();from+=50)books.add(HouseWriting.book("Staircase leaf proof "+voices[v]+" "+from,"Widest recorded facts",hand,pages.subList(from,Math.min(pages.size(),from+50))));}
        var seen=new java.util.HashSet<io.github.knaitoe.theoldesthouse.labyrinth.StaircaseProse.Voice>();
        for(long seed=1;seen.size()<voices.length&&seed<400;seed++){
            var story=io.github.knaitoe.theoldesthouse.labyrinth.StaircaseAccount.write(p,new net.minecraft.nbt.CompoundTag(),seed);if(!seen.add(story.voice()))continue;
            var pages=new ArrayList<String>();pages.add(story.front());pages.addAll(story.leaves());
            books.add(HouseWriting.book("Staircase account "+story.voice(),"Native recorded facts",io.github.knaitoe.theoldesthouse.labyrinth.StaircaseAccount.hand(story.voice().hand),pages));
        }
        return books;
    }
}
