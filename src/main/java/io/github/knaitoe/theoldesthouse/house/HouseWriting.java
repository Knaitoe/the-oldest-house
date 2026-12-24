package io.github.knaitoe.theoldesthouse.house;

import io.github.knaitoe.theoldesthouse.TheOldestHouse;
import java.util.ArrayList;
import java.util.List;
import javax.annotation.Nullable;
import net.minecraft.core.component.DataComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.network.Filterable;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.component.WrittenBookContent;

/**
 * One rendering vocabulary for the House's authored writing.
 *
 * The fonts are bitmap providers rendered by Minecraft's ordinary text/book
 * renderer. There is no custom framebuffer, emissive layer, translucent
 * world quad or shader hook here, deliberately: Iris/Oculus-style shaders
 * should see these pages exactly as they see vanilla book text.
 */
public final class HouseWriting {
    /**
     * Kept at the original id so resource packs that already replace
     * Navidson's hand continue to work. navidson.json now references the
     * authored Will atlas.
     */
    public static final ResourceLocation WILL_FONT =
            ResourceLocation.fromNamespaceAndPath(TheOldestHouse.MOD_ID, "navidson");
    public static final ResourceLocation KAREN_FONT =
            ResourceLocation.fromNamespaceAndPath(TheOldestHouse.MOD_ID, "karen");
    public static final ResourceLocation ZAMPANO_FONT =
            ResourceLocation.fromNamespaceAndPath(TheOldestHouse.MOD_ID, "zampano");
    public static final ResourceLocation CHILD_FONT =
            ResourceLocation.fromNamespaceAndPath(TheOldestHouse.MOD_ID, "child");
    public static final ResourceLocation CLAW_FONT =
            ResourceLocation.fromNamespaceAndPath(TheOldestHouse.MOD_ID, "claw");

    public static final ResourceLocation PELAFINA_FONT=ResourceLocation.fromNamespaceAndPath(TheOldestHouse.MOD_ID,"pelafina");
    public static final ResourceLocation JOHNNY_FONT=ResourceLocation.fromNamespaceAndPath(TheOldestHouse.MOD_ID,"johnny");
    /** The other hand in a reader's journal (journal/CoAuthor), drawn by tools/draw_journal_art.py; never a book's narrator. */
    public static final ResourceLocation MARGIN_FONT=ResourceLocation.fromNamespaceAndPath(TheOldestHouse.MOD_ID,"margin");

    /** 0.4.790, the hallway notes (HallNotes): ten hands of no named writer, drawn by tools/generate_writing_fonts.py. */
    private static ResourceLocation hand(String name) {
        return ResourceLocation.fromNamespaceAndPath(TheOldestHouse.MOD_ID, name);
    }
    /** The teacher's red ink. */
    public static final int RED_INK = 0xB3261E;

    public enum WritingStyle {
        PLAIN(null),
        WILL(WILL_FONT),
        KAREN(KAREN_FONT),
        ZAMPANO(ZAMPANO_FONT),
        CHILD(CHILD_FONT),
        CLAW(CLAW_FONT),
        PELAFINA(PELAFINA_FONT),
        JOHNNY(JOHNNY_FONT),
        /** The Solitary Hand: upright, each letter a pixel apart, the words wide apart. */
        SOLITARY(hand("solitary")),
        /** The myth: an older, formal hand. */
        FORMAL(hand("formal")),
        /** The teacher's comments, in red. */
        REDPEN(hand("redpen"), RED_INK),
        /** The fields of the police tag, filled in by hand. */
        CLERK(hand("clerk")),
        /** The insurer's inked signature. */
        SIGNATURE(hand("signature")),
        /** The five replies on the found card, each its own. */
        REPLY1(hand("reply1")),
        REPLY2(hand("reply2")),
        REPLY3(hand("reply3")),
        REPLY4(hand("reply4")),
        REPLY5(hand("reply5"));

        @Nullable
        private final ResourceLocation font;
        @Nullable
        private final Integer color;

        WritingStyle(@Nullable ResourceLocation font) {
            this(font, null);
        }

        WritingStyle(@Nullable ResourceLocation font, @Nullable Integer color) {
            this.font = font;
            this.color = color;
        }

        @Nullable
        public ResourceLocation font() {
            return font;
        }

        /** The ink, if not the page's own. */
        @Nullable
        public Integer color() {
            return color;
        }
    }

    private static final String CHILD_ALTERNATE_BASE = "aeiotrshnldcmyug";
    private static final int CHILD_ALT_ONE = 0xE100;
    private static final int CHILD_ALT_TWO = 0xE110;

    private HouseWriting() {
    }

    public static Component page(WritingStyle writing, String text) {
        String rendered = writing == WritingStyle.CHILD ? childHand(text) : text;
        Component component = Component.literal(rendered);
        component = writing.font() == null
                ? component
                : component.copy().withStyle(style -> style.withFont(writing.font()));
        if (writing.color() != null) component = component.copy().withStyle(style -> style.withColor(writing.color()));
        return HouseText.color(component);
    }

    /**
     * Swaps a minority of common lowercase letters for hand-drawn alternates.
     * The choice is deterministic, so reopening a page never makes the writing
     * crawl around, while repeated letters stop looking mechanically stamped.
     */
    static String childHand(String text) {
        StringBuilder result = new StringBuilder(text.length());
        for (int i = 0; i < text.length(); i++) {
            char letter = text.charAt(i);
            int alternate = CHILD_ALTERNATE_BASE.indexOf(letter);
            if (alternate < 0) {
                result.append(letter);
                continue;
            }

            int pick = Math.floorMod(i * 31 + text.length() * 17 + letter * 13, 7);
            if (pick == 0 || pick == 1) {
                result.append((char) (CHILD_ALT_ONE + alternate));
            } else if (pick == 4) {
                result.append((char) (CHILD_ALT_TWO + alternate));
            } else {
                result.append(letter);
            }
        }
        return result.toString();
    }

    /** The plain letters behind a child's hand: each hand-drawn alternate back to the letter it stands for. */
    public static String plain(String text) {
        StringBuilder result = new StringBuilder(text.length());
        for (int i = 0; i < text.length(); i++) {
            char c = text.charAt(i);
            int one = c - CHILD_ALT_ONE, two = c - CHILD_ALT_TWO;
            if (one >= 0 && one < CHILD_ALTERNATE_BASE.length()) result.append(CHILD_ALTERNATE_BASE.charAt(one));
            else if (two >= 0 && two < CHILD_ALTERNATE_BASE.length()) result.append(CHILD_ALTERNATE_BASE.charAt(two));
            else result.append(c);
        }
        return result.toString();
    }

    public static ItemStack book(String title, String author, WritingStyle writing, List<String> pages) {
        List<Component> rendered = new ArrayList<>();
        for (String page : pages) {
            rendered.add(page(writing, page));
        }
        return book(title, author, rendered);
    }

    public static ItemStack book(String title, String author, List<Component> pages) {
        List<Filterable<Component>> filtered = pages(pages.stream().map(HouseText::color).toList());
        ItemStack book = new ItemStack(Items.WRITTEN_BOOK);
        // The native saved/wire title is limited to 32 UTF-16 units. Keep the full
        // authored heading as the item's name without changing any original page.
        String savedTitle = title;
        if (title.length() > 32) {
            savedTitle = title.substring(0, Character.isHighSurrogate(title.charAt(31)) ? 31 : 32);
            book.set(DataComponents.CUSTOM_NAME, Component.literal(title));
        }
        book.set(DataComponents.WRITTEN_BOOK_CONTENT, new WrittenBookContent(
                Filterable.passThrough(savedTitle), author, 0, filtered, true));
        return book;
    }

    /** The pages as a book holds them. What is too long for one goes on overleaf in its own hand: the game shows fourteen lines and drops the rest (0.4.830, BookPages). */
    public static List<Filterable<Component>> pages(List<Component> pages) {
        List<Filterable<Component>> whole = new ArrayList<>();
        for (Component page : pages) for (Component part : BookPages.whole(page)) whole.add(Filterable.passThrough(part));
        return whole;
    }

    /** Six short specimens for /ghosthouse writing samples. */
    public static List<ItemStack> samples() {
        ItemStack will = book(
                "Writing sample: Will", "Will Navidson", WritingStyle.WILL,
                List.of("Measured the north wall twice. Inside is still longer.\n\n"
                        + "Tom says I am holding the tape wrong. I am writing that down so he has to say it again.")
        );

        ItemStack karen = book(
                "Writing sample: Karen", "Karen Green", WritingStyle.KAREN,
                List.of("I know what color the rug was yesterday.\n\n"
                        + "I also know how ridiculous that sentence sounds. Both things can be true.")
        );

        Component zampanoPage = Component.empty()
                .append(page(WritingStyle.ZAMPANO,
                        "APPENDIX C. The corridor cannot be reconciled with the exterior measurements. "))
                .append(page(WritingStyle.ZAMPANO, "The discrepancy is probably clerical.")
                        .copy().withStyle(style -> style.withFont(ZAMPANO_FONT).withStrikethrough(true)))
                .append(page(WritingStyle.ZAMPANO,
                        "\n\n[No. Check the third survey again.]"));
        ItemStack zampano = book(
                "Writing sample: Zampano", "Zampano", List.of(zampanoPage)
        );

        ItemStack child = book(
                "Writing sample: child", "Daisy", WritingStyle.CHILD,
                List.of("the house came back again.\n\ni counted 32 steps but dad says 31.\n\n"
                        + "i drew the door so i remember it.")
        );

        ItemStack pelafina = book("Writing sample: Pelafina", "Pelafina", WritingStyle.PELAFINA,
                List.of("My dear child,\n\nThe House has kept your letter.\n\n\u201cDo not come for me.\u201d\n\n"
                        + "That is a request. It is not an address."));
        ItemStack claw = book("Writing sample: claw", "?", WritingStyle.CLAW,
                List.of("YOU ARE USELESS.\n\nTHE HOUSE KNOWS.\n\nYOU ARE USELESS."));
        return List.of(will, karen, zampano, child, pelafina, claw);
    }

    public static List<ResourceLocation> sampleFonts() {
        return List.of(WILL_FONT, KAREN_FONT, ZAMPANO_FONT, CHILD_FONT, PELAFINA_FONT, CLAW_FONT);
    }
}
