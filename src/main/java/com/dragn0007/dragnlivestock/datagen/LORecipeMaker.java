package com.dragn0007.dragnlivestock.datagen;

import com.dragn0007.dragnlivestock.LivestockOverhaul;
import com.dragn0007.dragnlivestock.compat.medievalembroidery.MECompatItems;
import com.dragn0007.dragnlivestock.datagen.conditions.BlanketConfigCondition;
import com.dragn0007.dragnlivestock.datagen.conditions.HolidayConfigCondition;
import com.dragn0007.dragnlivestock.datagen.conditions.LOMAConfigCondition;
import com.dragn0007.dragnlivestock.items.LOItems;
import com.dragn0007.dragnlivestock.util.LOTags;
import net.minecraft.advancements.critereon.ItemPredicate;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.data.PackOutput;
import net.minecraft.data.recipes.*;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.ItemTags;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.item.DyeItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.level.ItemLike;
import net.minecraftforge.common.Tags;
import net.minecraftforge.common.crafting.ConditionalRecipe;
import net.minecraftforge.common.crafting.conditions.ICondition;
import net.minecraftforge.common.crafting.conditions.IConditionBuilder;
import net.minecraftforge.common.crafting.conditions.ModLoadedCondition;

import java.util.function.Consumer;

public class LORecipeMaker extends RecipeProvider implements IConditionBuilder {
    private static final String ME = "medievalembroidery";

    public LORecipeMaker(PackOutput output) {
        super(output);
    }

    @Override
    public void buildRecipes(Consumer<FinishedRecipe> out) {
        tools(out);
        wagons(out);
        saddles(out);
        holiday(out);
        themedBlankets(out);
        horseArmor(out);
        food(out);
        cooking(out);
        medievalEmbroidery(out);
        colorRecipes(out);
    }

    // -- tools & misc --

    private void tools(Consumer<FinishedRecipe> out) {
        ShapedRecipeBuilder.shaped(RecipeCategory.MISC, LOItems.ANIMAL_CRATE.get())
                .define('A', Items.DIAMOND)
                .define('B', Items.LEAD)
                .define('C', ItemTags.PLANKS)
                .pattern("BCB")
                .pattern("CAC")
                .pattern("BCB")
                .unlockedBy("has_planks", has(ItemTags.PLANKS))
                .save(out);

        ShapedRecipeBuilder.shaped(RecipeCategory.MISC, LOItems.VARA.get())
                .define('A', Items.STICK)
                .define('B', Items.IRON_NUGGET)
                .pattern("  B")
                .pattern(" A ")
                .pattern("A  ")
                .unlockedBy("has_stick", has(Items.STICK))
                .save(out);

        ShapelessRecipeBuilder.shapeless(RecipeCategory.MISC, LOItems.MOUNT_REGISTRY.get())
                .requires(Items.BOOK)
                .requires(LOItems.MOUNT_KEY.get())
                .unlockedBy("has_book", has(Items.BOOK))
                .save(out);

        ShapedRecipeBuilder.shaped(RecipeCategory.MISC, LOItems.MOUNT_KEY.get())
                .define('A', LOTags.Items.GOLD_METAL_NUGGETS)
                .pattern(" A")
                .pattern("A ")
                .unlockedBy("has_gold", has(LOTags.Items.GOLD_METAL_NUGGETS))
                .save(out);

        ShapedRecipeBuilder.shaped(RecipeCategory.MISC, LOItems.LIGHT_HORSE_ARMOR_SMITHING_TEMPLATE.get(), 3)
                .define('A', Items.LEATHER)
                .define('B', Items.PAPER)
                .define('C', LOTags.Items.CRAFTING_METALS)
                .pattern("BAB")
                .pattern("ACA")
                .pattern("CBC")
                .unlockedBy("has_paper", has(Items.PAPER))
                .save(out);

        ShapedRecipeBuilder.shaped(RecipeCategory.MISC, LOItems.MAGNIFYING_GLASS.get())
                .define('A', Items.GLASS)
                .define('B', Items.STICK)
                .pattern("  A")
                .pattern(" B ")
                .pattern("B  ")
                .unlockedBy("has_glass", has(Items.GLASS))
                .save(out);

        ShapedRecipeBuilder.shaped(RecipeCategory.MISC, LOItems.SPINDLE.get())
                .define('A', Items.STICK)
                .define('B', Items.IRON_NUGGET)
                .pattern("BAB")
                .pattern(" A ")
                .pattern(" A ")
                .unlockedBy("has_stick", has(Items.STICK))
                .save(out);

        ShapedRecipeBuilder.shaped(RecipeCategory.MISC, LOItems.UTILITY_KNIFE.get())
                .define('A', Tags.Items.STONE)
                .define('B', Items.STICK)
                .pattern(" A")
                .pattern("B ")
                .unlockedBy("has_stone", has(Tags.Items.STONE))
                .save(out);

        ShapedRecipeBuilder.shaped(RecipeCategory.MISC, LOItems.MANE_SCISSORS.get())
                .define('A', LOTags.Items.CRAFTING_METALS)
                .define('B', LOTags.Items.CRAFTING_METAL_NUGGETS)
                .pattern("A A")
                .pattern("A A")
                .pattern("BAB")
                .unlockedBy("has_iron", has(LOTags.Items.CRAFTING_METALS))
                .save(out);

        ShapedRecipeBuilder.shaped(RecipeCategory.MISC, LOItems.TAIL_SCISSORS.get())
                .define('A', LOTags.Items.CRAFTING_METALS)
                .define('B', LOTags.Items.CRAFTING_METAL_NUGGETS)
                .pattern("A A")
                .pattern("A A")
                .pattern("ABA")
                .unlockedBy("has_iron", has(LOTags.Items.CRAFTING_METALS))
                .save(out);

        // gender test strips: 2 paper makes 4; a used strip turns back into a blank one
        ShapelessRecipeBuilder.shapeless(RecipeCategory.MISC, LOItems.GENDER_TEST_STRIP.get(), 4)
                .requires(Items.PAPER, 2)
                .unlockedBy("has_paper", has(Items.PAPER))
                .save(out);

        ShapelessRecipeBuilder.shapeless(RecipeCategory.MISC, LOItems.GENDER_TEST_STRIP.get(), 1)
                .requires(LOItems.MALE_GENDER_TEST_STRIP.get())
                .unlockedBy("has_paper", has(Items.PAPER))
                .save(out, lo("gender_test_strip_from_male"));

        ShapelessRecipeBuilder.shapeless(RecipeCategory.MISC, LOItems.GENDER_TEST_STRIP.get(), 1)
                .requires(LOItems.FEMALE_GENDER_TEST_STRIP.get())
                .unlockedBy("has_paper", has(Items.PAPER))
                .save(out, lo("gender_test_strip_from_female"));


    }

    // -- rabbit hutches (unused) --

//        rabbitHutch(out, LOBlocks.ACACIA_RABBIT_HUTCH.get(), Blocks.ACACIA_LOG, Blocks.ACACIA_PLANKS);
//        rabbitHutch(out, LOBlocks.BAMBOO_RABBIT_HUTCH.get(), Blocks.BAMBOO_BLOCK, Blocks.BAMBOO_PLANKS);
//        rabbitHutch(out, LOBlocks.BIRCH_RABBIT_HUTCH.get(), Blocks.BIRCH_LOG, Blocks.BIRCH_PLANKS);
//        rabbitHutch(out, LOBlocks.CHERRY_RABBIT_HUTCH.get(), Blocks.CHERRY_LOG, Blocks.CHERRY_PLANKS);
//        rabbitHutch(out, LOBlocks.CRIMSON_RABBIT_HUTCH.get(), Blocks.CRIMSON_STEM, Blocks.CRIMSON_PLANKS);
//        rabbitHutch(out, LOBlocks.DARK_OAK_RABBIT_HUTCH.get(), Blocks.DARK_OAK_LOG, Blocks.DARK_OAK_PLANKS);
//        rabbitHutch(out, LOBlocks.JUNGLE_RABBIT_HUTCH.get(), Blocks.JUNGLE_LOG, Blocks.JUNGLE_PLANKS);
//        rabbitHutch(out, LOBlocks.MANGROVE_RABBIT_HUTCH.get(), Blocks.MANGROVE_LOG, Blocks.MANGROVE_PLANKS);
//        rabbitHutch(out, LOBlocks.OAK_RABBIT_HUTCH.get(), Blocks.OAK_LOG, Blocks.OAK_PLANKS);
//        rabbitHutch(out, LOBlocks.SPRUCE_RABBIT_HUTCH.get(), Blocks.SPRUCE_LOG, Blocks.SPRUCE_PLANKS);
//        rabbitHutch(out, LOBlocks.WARPED_RABBIT_HUTCH.get(), Blocks.WARPED_STEM, Blocks.WARPED_PLANKS);

    // 4 hutches: AAA / BCB / BBB, with A = log, B = planks, C = stick

//    private void rabbitHutch(Consumer<FinishedRecipe> out, ItemLike hutch, ItemLike log, ItemLike planks) {
//        ShapedRecipeBuilder.shaped(RecipeCategory.MISC, hutch, 4)
//                .define('A', log)
//                .define('B', planks)
//                .define('C', Items.STICK)
//                .pattern("AAA")
//                .pattern("BCB")
//                .pattern("BBB")
//                .unlockedBy("has_log", has(log))
//                .save(out);
//    }

    // -- wagons / carts / harnesses --

    // wagon parts
    private void wagons(Consumer<FinishedRecipe> out) {
        ShapedRecipeBuilder.shaped(RecipeCategory.MISC, LOItems.WAGON_WHEEL_FRAME.get())
                .define('A', ItemTags.PLANKS)
                .define('B', Items.STICK)
                .pattern("BBB")
                .pattern("BAB")
                .pattern("BBB")
                .unlockedBy("has_wood", has(ItemTags.PLANKS))
                .save(out);

        ShapedRecipeBuilder.shaped(RecipeCategory.MISC, LOItems.WAGON_BODY.get())
                .define('A', ItemTags.PLANKS)
                .define('B', Items.STICK)
                .define('C', LOTags.Items.CRAFTING_METALS)
                .pattern("AAA")
                .pattern("AAA")
                .pattern("BCB")
                .unlockedBy("has_wood", has(ItemTags.PLANKS))
                .save(out);

        ShapedRecipeBuilder.shaped(RecipeCategory.MISC, LOItems.WAGON_COVER.get())
                .define('A', Items.LEATHER)
                .define('B', ItemTags.WOOL)
                .pattern("BBB")
                .pattern("BAB")
                .pattern("A A")
                .unlockedBy("has_wool", has(ItemTags.WOOL))
                .save(out);

        ShapedRecipeBuilder.shaped(RecipeCategory.MISC, LOItems.WAGON_HARNESS.get())
                .define('A', Items.LEATHER)
                .define('B', LOTags.Items.CRAFTING_METAL_NUGGETS)
                .pattern("AAA")
                .pattern("BAB")
                .pattern("A A")
                .unlockedBy("has_leather", has(Items.LEATHER))
                .save(out);

        // harnesses
        ShapelessRecipeBuilder.shapeless(RecipeCategory.MISC, LOItems.BLACK_WAGON_HARNESS.get())
                .requires(LOItems.WAGON_HARNESS.get())
                .requires(Items.BLACK_DYE)
                .unlockedBy("has_harness", has(LOItems.WAGON_HARNESS.get()))
                .save(out);

        ShapedRecipeBuilder.shaped(RecipeCategory.MISC, LOItems.RODEO_HARNESS.get())
                .define('A', Items.LEATHER)
                .define('B', LOTags.Items.CRAFTING_METAL_NUGGETS)
                .pattern("A A")
                .pattern("BAB")
                .pattern("A A")
                .unlockedBy("has_leather", has(Items.LEATHER))
                .save(out);

        // wagons / carts
        // A = wagon body, B = wagon axel, C = wagon cover

        vehicle(LOItems.COVERED_WAGON.get(), ItemTags.PLANKS, true, true)
                .pattern(" C ")
                .pattern("#A#")
                .pattern("B B")
                .save(out);

        vehicle(LOItems.LIVESTOCK_WAGON.get(), Items.STICK, true, false)
                .pattern("###")
                .pattern("#A#")
                .pattern("B B")
                .save(out);

        vehicle(LOItems.LUMBER_WAGON.get(), ItemTags.LOGS, true, false)
                .pattern("#A#")
                .pattern("B B")
                .save(out);

        vehicle(LOItems.GOODS_CART.get(), ItemTags.PLANKS, true, true)
                .pattern(" C ")
                .pattern("#A#")
                .pattern(" B ")
                .save(out);

        vehicle(LOItems.MINING_CART.get(), Tags.Items.STONE, true, false)
                .pattern("#A#")
                .pattern(" B ")
                .save(out);

        vehicle(LOItems.TRANSPORT_CART.get(), Items.CHEST, true, false)
                .pattern(" A#")
                .pattern(" B ")
                .save(out);

        vehicle(LOItems.PLOW.get(), ItemTags.HOES, true, false)
                .pattern(" # ")
                .pattern("#A#")
                .pattern(" B ")
                .save(out);

        vehicle(LOItems.MOWER.get(), ItemTags.SHOVELS, true, false)
                .pattern(" # ")
                .pattern("#A#")
                .pattern(" B ")
                .save(out);

        vehicle(LOItems.COUPE.get(), ItemTags.PLANKS, true, true)
                .pattern("#C#")
                .pattern("#A#")
                .pattern("B B")
                .save(out);

        vehicle(LOItems.CABRIOLET.get(), ItemTags.PLANKS, true, true)
                .pattern("C ")
                .pattern("A#")
                .pattern("B ")
                .save(out);

        // the sleigh has no axel; its C is a chest
        ShapedRecipeBuilder.shaped(RecipeCategory.MISC, LOItems.SLEIGH.get())
                .define('#', LOTags.Items.CRAFTING_METALS)
                .define('A', LOItems.WAGON_BODY.get())
                .define('C', Items.CHEST)
                .pattern("#  ")
                .pattern("#AC")
                .pattern("###")
                .unlockedBy("has_wood", has(ItemTags.PLANKS))
                .save(out);
    }

    // vehicle helper
    // A = wagon body, B = wagon axel, C = wagon cover, '#' = its own material

    private ShapedRecipeBuilder vehicle(ItemLike result, Object material, boolean axel, boolean cover) {
        ShapedRecipeBuilder builder = ShapedRecipeBuilder.shaped(RecipeCategory.MISC, result)
                .define('#', ingredient(material))
                .define('A', LOItems.WAGON_BODY.get());
        if (axel) builder.define('B', LOItems.WAGON_AXEL.get());
        if (cover) builder.define('C', LOItems.WAGON_COVER.get());
        return builder.unlockedBy("has_wood", has(ItemTags.PLANKS));
    }

    // -- saddles --

    private void saddles(Consumer<FinishedRecipe> out) {
        ShapedRecipeBuilder.shaped(RecipeCategory.MISC, Items.SADDLE)
                .define('A', Items.LEATHER)
                .define('B', LOTags.Items.CRAFTING_METAL_NUGGETS)
                .pattern("AAA")
                .pattern("A A")
                .pattern("B B")
                .unlockedBy("has_leather", has(Items.LEATHER))
                .save(out);

        ShapedRecipeBuilder.shaped(RecipeCategory.MISC, LOItems.LIGHT_SADDLE.get())
                .define('A', Items.LEATHER)
                .define('B', LOTags.Items.CRAFTING_METAL_NUGGETS)
                .pattern("AAA")
                .pattern("B B")
                .unlockedBy("has_leather", has(Items.LEATHER))
                .save(out);

        ShapedRecipeBuilder.shaped(RecipeCategory.MISC, LOItems.HEAVY_SADDLE.get())
                .define('A', Items.LEATHER)
                .define('B', LOTags.Items.CRAFTING_METAL_NUGGETS)
                .pattern("AAA")
                .pattern("AAA")
                .pattern("B B")
                .unlockedBy("has_leather", has(Items.LEATHER))
                .save(out);

        // dyed saddles: saddle + dye
        dyedSaddle(out, LOItems.BLACK_SADDLE.get(), Items.SADDLE, Items.BLACK_DYE);
        dyedSaddle(out, LOItems.WHITE_SADDLE.get(), Items.SADDLE, Items.WHITE_DYE);
        dyedSaddle(out, LOItems.BLACK_LIGHT_SADDLE.get(), LOItems.LIGHT_SADDLE.get(), Items.BLACK_DYE);
        dyedSaddle(out, LOItems.WHITE_LIGHT_SADDLE.get(), LOItems.LIGHT_SADDLE.get(), Items.WHITE_DYE);
        dyedSaddle(out, LOItems.BLACK_HEAVY_SADDLE.get(), LOItems.HEAVY_SADDLE.get(), Items.BLACK_DYE);
        dyedSaddle(out, LOItems.WHITE_HEAVY_SADDLE.get(), LOItems.HEAVY_SADDLE.get(), Items.WHITE_DYE);
    }

    private void dyedSaddle(Consumer<FinishedRecipe> out, ItemLike result, ItemLike saddle, ItemLike dye) {
        ShapelessRecipeBuilder.shapeless(RecipeCategory.MISC, result)
                .requires(saddle)
                .requires(dye)
                .unlockedBy("has_saddle", has(Items.SADDLE))
                .save(out);
    }

    // -- holiday stuff --
    // only used up when holiday config is enabled

    private void holiday(Consumer<FinishedRecipe> out) {
        // holiday tack: tack + red dye + gold
        holidayTack(out, LOItems.HOLIDAY_WAGON_HARNESS.get(), LOItems.WAGON_HARNESS.get(), "has_harness", LOItems.WAGON_HARNESS.get());
        holidayTack(out, LOItems.HOLIDAY_SADDLE.get(), Items.SADDLE, "has_saddle", Items.SADDLE);
        holidayTack(out, LOItems.HOLIDAY_LIGHT_SADDLE.get(), LOItems.LIGHT_SADDLE.get(), "has_saddle", Items.SADDLE);
        holidayTack(out, LOItems.HOLIDAY_HEAVY_SADDLE.get(), LOItems.HEAVY_SADDLE.get(), "has_saddle", Items.SADDLE);

        conditional(out, holidayOn(),
                ShapelessRecipeBuilder.shapeless(RecipeCategory.MISC, LOItems.RED_NOSE.get())
                        .requires(Items.RED_DYE, 4)
                        .unlockedBy("has_red_dye", has(Items.RED_DYE)));

        conditional(out, holidayOn(),
                ShapedRecipeBuilder.shaped(RecipeCategory.MISC, LOItems.RAINBOW_STRING_LIGHTS.get())
                        .define('A', LOTags.Items.STRING)
                        .define('B', Items.RED_DYE)
                        .define('C', Items.YELLOW_DYE)
                        .define('D', Items.BLUE_DYE)
                        .pattern("B D")
                        .pattern(" A ")
                        .pattern("D C")
                        .unlockedBy("has_string", has(LOTags.Items.STRING)));

        stringLights(out, LOItems.YELLOW_STRING_LIGHTS.get(), Items.YELLOW_DYE);
        stringLights(out, LOItems.RED_STRING_LIGHTS.get(), Items.RED_DYE);
        stringLights(out, LOItems.BLUE_STRING_LIGHTS.get(), Items.BLUE_DYE);
    }

    private void holidayTack(Consumer<FinishedRecipe> out, ItemLike result, ItemLike tack, String unlockName, ItemLike unlockItem) {
        conditional(out, holidayOn(),
                ShapelessRecipeBuilder.shapeless(RecipeCategory.MISC, result)
                        .requires(tack)
                        .requires(Items.RED_DYE)
                        .requires(LOTags.Items.GOLD_METALS)
                        .unlockedBy(unlockName, has(unlockItem)));
    }

    private void stringLights(Consumer<FinishedRecipe> out, ItemLike result, ItemLike dye) {
        conditional(out, holidayOn(),
                ShapedRecipeBuilder.shaped(RecipeCategory.MISC, result)
                        .define('A', LOTags.Items.STRING)
                        .define('B', dye)
                        .pattern("B B")
                        .pattern(" A ")
                        .pattern("B B")
                        .unlockedBy("has_string", has(LOTags.Items.STRING)));
    }

    // -- themed blankets --
    // only used when blanket config is enabled

    private void themedBlankets(Consumer<FinishedRecipe> out) {
        // carpets A, B, C; D = gold nugget (used in medieval variant)
        themedBlanket(out, "american", Items.BLUE_CARPET, Items.RED_CARPET, Items.WHITE_CARPET, LOTags.Items.GOLD_METAL_NUGGETS);
        themedBlanket(out, "autumn", Items.PURPLE_CARPET, Items.ORANGE_CARPET, Items.BROWN_CARPET, LOTags.Items.GOLD_METAL_NUGGETS);
        themedBlanket(out, "peach", Items.PINK_CARPET, Items.RED_CARPET, Items.WHITE_CARPET, LOTags.Items.GOLD_METAL_NUGGETS);
        themedBlanket(out, "spring", Items.PINK_CARPET, Items.LIGHT_BLUE_CARPET, Items.YELLOW_CARPET, LOTags.Items.GOLD_METAL_NUGGETS);
        themedBlanket(out, "summer", Items.ORANGE_CARPET, Items.RED_CARPET, Items.YELLOW_CARPET, LOTags.Items.GOLD_METAL_NUGGETS);
        themedBlanket(out, "winter", Items.LIGHT_BLUE_CARPET, Items.WHITE_CARPET, Items.BROWN_CARPET, LOTags.Items.GOLD_METAL_NUGGETS);
        themedBlanket(out, "pride", Items.RED_CARPET, Items.YELLOW_CARPET, Items.BLUE_CARPET, Items.PURPLE_CARPET);
        themedBlanket(out, "lesbian", Items.ORANGE_CARPET, Items.WHITE_CARPET, Items.PINK_CARPET, LOTags.Items.GOLD_METAL_NUGGETS);
        themedBlanket(out, "nonbinary", Items.YELLOW_CARPET, Items.WHITE_CARPET, Items.PURPLE_CARPET, LOTags.Items.GOLD_METAL_NUGGETS);
        themedBlanket(out, "bi", Items.PINK_CARPET, Items.PURPLE_CARPET, Items.BLUE_CARPET, LOTags.Items.GOLD_METAL_NUGGETS);
        themedBlanket(out, "trans", Items.PINK_CARPET, Items.WHITE_CARPET, Items.BLUE_CARPET, LOTags.Items.GOLD_METAL_NUGGETS);

        // elderberry
        blanket(out, "elderberry_medieval_blanket", Items.BLUE_CARPET, null, null, LOTags.Items.GOLD_METAL_NUGGETS, "DAD", "DDD");
        blanket(out, "elderberry_modern_blanket", Items.BLUE_CARPET, null, LOTags.Items.GOLD_METAL_NUGGETS, null, "AAA", "CC ");
        blanket(out, "elderberry_racing_blanket", Items.BLUE_CARPET, null, LOTags.Items.GOLD_METAL_NUGGETS, null, "AAA", "C  ");
        blanket(out, "elderberry_western_blanket", Items.BLUE_CARPET, null, LOTags.Items.GOLD_METAL_NUGGETS, null, "AAA", "CCC");
    }

    // blanket styles per theme
    private void themedBlanket(Consumer<FinishedRecipe> out, String theme, ItemLike a, ItemLike b, ItemLike c, Object medievalD) {
        blanket(out, theme + "_medieval_blanket", a, b, c, medievalD, "ABB", "CDC");
        blanket(out, theme + "_modern_blanket", a, b, c, null, "ABB", "CC ");
        blanket(out, theme + "_racing_blanket", a, b, c, null, "ABB", "C  ");
        blanket(out, theme + "_western_blanket", a, b, c, null, "ABB", "CCC");
    }

    // blanket helper
    private void blanket(Consumer<FinishedRecipe> out, String name, Object a, Object b, Object c, Object d, String... pattern) {
        ShapedRecipeBuilder builder = ShapedRecipeBuilder.shaped(RecipeCategory.MISC, item(name));
        if (a != null) builder.define('A', ingredient(a));
        if (b != null) builder.define('B', ingredient(b));
        if (c != null) builder.define('C', ingredient(c));
        if (d != null) builder.define('D', ingredient(d));
        for (String row : pattern) builder.pattern(row);
        conditional(out, blanketsOn(), builder.unlockedBy("has_carpet", has(ItemTags.WOOL_CARPETS)));
    }

    // -- horse armor --
    private void horseArmor(Consumer<FinishedRecipe> out) {
        ShapedRecipeBuilder.shaped(RecipeCategory.MISC, Items.LEATHER_HORSE_ARMOR)
                .define('A', Items.LEATHER)
                .define('B', ItemTags.WOOL_CARPETS)
                .pattern("  A")
                .pattern("AAA")
                .pattern("ABA")
                .unlockedBy("has_leather", has(Items.LEATHER))
                .save(out);

        horseArmor(out, LOItems.CHAINMAIL_HORSE_ARMOR.get(), Items.CHAIN);
        horseArmor(out, Items.IRON_HORSE_ARMOR, Items.IRON_INGOT);
        horseArmor(out, Items.GOLDEN_HORSE_ARMOR, LOTags.Items.GOLD_METALS);
        horseArmor(out, Items.DIAMOND_HORSE_ARMOR, Items.DIAMOND);
        horseArmor(out, LOItems.EMERALD_HORSE_ARMOR.get(), Items.EMERALD);
        horseArmor(out, LOItems.QUARTZ_HORSE_ARMOR.get(), Items.QUARTZ);
        horseArmor(out, LOItems.COPPER_HORSE_ARMOR.get(), Items.COPPER_INGOT);
    }

    private void horseArmor(Consumer<FinishedRecipe> out, ItemLike armor, Object material) {
        ShapedRecipeBuilder.shaped(RecipeCategory.MISC, armor)
                .define('A', Items.LEATHER)
                .define('B', ItemTags.WOOL_CARPETS)
                .define('C', ingredient(material))
                .pattern("  C")
                .pattern("CCC")
                .pattern("ABA")
                .unlockedBy("has_leather", has(Items.LEATHER))
                .save(out);
    }

    // -- food --

    private void food(Consumer<FinishedRecipe> out) {
        // milk jugs
        milkJug(out, LOItems.COW_MILK_JUG.get(), Items.MILK_BUCKET);
        milkJug(out, LOItems.SHEEP_MILK_JUG.get(), LOItems.SHEEP_MILK_BUCKET.get());
        milkJug(out, LOItems.LLAMA_MILK_JUG.get(), LOItems.LLAMA_MILK_BUCKET.get());
        milkJug(out, LOItems.GOAT_MILK_JUG.get(), LOItems.GOAT_MILK_BUCKET.get());

        // raw cheese
        rawCheese(out, LOItems.RAW_CHEESE.get(), LOItems.COW_MILK_JUG.get());
        rawCheese(out, LOItems.RAW_SHEEP_CHEESE.get(), LOItems.SHEEP_MILK_JUG.get());
        rawCheese(out, LOItems.RAW_LLAMA_CHEESE.get(), LOItems.LLAMA_MILK_JUG.get());
        rawCheese(out, LOItems.RAW_GOAT_CHEESE.get(), LOItems.GOAT_MILK_JUG.get());

        // jerky strips
        strips(out, LOItems.BEEF_STRIPS.get(), LOTags.Items.MAKES_BEEF_JERKY);
        strips(out, LOItems.CHICKEN_STRIPS.get(), LOTags.Items.MAKES_CHICKEN_JERKY);
        strips(out, LOItems.PORK_STRIPS.get(), LOTags.Items.MAKES_PORK_JERKY);
        strips(out, LOItems.MUTTON_STRIPS.get(), LOTags.Items.MAKES_MUTTON_JERKY);
        strips(out, LOItems.FISH_STRIPS.get(), LOTags.Items.MAKES_FISH_JERKY);
        strips(out, LOItems.GAME_STRIPS.get(), LOTags.Items.MAKES_GAME_JERKY);
        strips(out, LOItems.GENERIC_STRIPS.get(), LOTags.Items.MAKES_GENERIC_JERKY);

        // soups
        soup(out, LOItems.CARROT_SOUP.get(), Items.CARROT, 6);
        soup(out, LOItems.GLOW_BERRY_SOUP.get(), Items.GLOW_BERRIES, 6);
        soup(out, LOItems.MELON_SOUP.get(), Items.MELON_SLICE, 6);
        soup(out, LOItems.POTATO_SOUP.get(), Items.POTATO, 6);
        soup(out, LOItems.PUMPKIN_SOUP.get(), Items.PUMPKIN, 3);
        soup(out, LOItems.SWEET_BERRY_SOUP.get(), Items.SWEET_BERRIES, 6);

        ShapelessRecipeBuilder.shapeless(RecipeCategory.MISC, LOItems.GRAIN_SOUP.get())
                .requires(Items.WHEAT, 5)
                .requires(LOTags.Items.MILK)
                .requires(Items.BOWL)
                .unlockedBy("has_bowl", has(Items.BOWL))
                .save(out);

        ShapelessRecipeBuilder.shapeless(RecipeCategory.MISC, LOItems.OMELETTE.get(), 1)
                .requires(LOTags.Items.EGG)
                .requires(LOTags.Items.EGG)
                .requires(LOTags.Items.VEGETABLES)
                .unlockedBy("has_egg", has(LOTags.Items.EGG))
                .save(out);

        ShapelessRecipeBuilder.shapeless(RecipeCategory.MISC, LOItems.EGG_SALAD.get(), 1)
                .requires(LOTags.Items.EGG)
                .requires(LOTags.Items.EGG)
                .requires(Items.BOWL)
                .unlockedBy("has_egg", has(LOTags.Items.EGG))
                .save(out);

        // any egg makes a vanilla egg
        ShapelessRecipeBuilder.shapeless(RecipeCategory.MISC, Items.EGG)
                .requires(LOTags.Items.EGG)
                .unlockedBy("has_egg", has(LOTags.Items.EGG))
                .save(out);

        ShapedRecipeBuilder.shaped(RecipeCategory.MISC, LOItems.CHEESECAKE.get())
                .define('A', LOTags.Items.CHEESE)
                .define('B', LOTags.Items.MILK)
                .define('C', LOTags.Items.EGG)
                .define('D', Items.SUGAR)
                .pattern("BBB")
                .pattern("DCD")
                .pattern("BAB")
                .unlockedBy("has_milk", has(LOTags.Items.MILK))
                .save(out);

        // vanilla cake
        ShapedRecipeBuilder.shaped(RecipeCategory.MISC, Items.CAKE)
                .define('A', LOTags.Items.MILK)
                .define('C', Items.SUGAR)
                .define('D', Items.WHEAT)
                .define('E', LOTags.Items.EGG)
                .pattern("AAA")
                .pattern("CEC")
                .pattern("DDD")
                .unlockedBy("has_wheat", has(Items.WHEAT))
                .save(out);
    }

    private void milkJug(Consumer<FinishedRecipe> out, ItemLike jug, ItemLike bucket) {
        ShapelessRecipeBuilder.shapeless(RecipeCategory.MISC, jug, 3)
                .requires(bucket)
                .unlockedBy("has_milk", has(LOTags.Items.MILK))
                .save(out);
    }

    private void rawCheese(Consumer<FinishedRecipe> out, ItemLike cheese, ItemLike jug) {
        ShapelessRecipeBuilder.shapeless(RecipeCategory.MISC, cheese)
                .requires(jug, 2)
                .unlockedBy("has_milk", has(LOTags.Items.MILK))
                .save(out);
    }

    private void strips(Consumer<FinishedRecipe> out, ItemLike strips, TagKey<Item> meat) {
        ShapelessRecipeBuilder.shapeless(RecipeCategory.MISC, strips, 2)
                .requires(LOItems.UTILITY_KNIFE.get())
                .requires(meat)
                .unlockedBy("has_knife", has(LOItems.UTILITY_KNIFE.get()))
                .save(out);
    }

    private void soup(Consumer<FinishedRecipe> out, ItemLike soup, ItemLike ingredient, int amount) {
        ShapelessRecipeBuilder.shapeless(RecipeCategory.MISC, soup)
                .requires(ingredient, amount)
                .requires(Items.BOWL)
                .unlockedBy("has_bowl", has(Items.BOWL))
                .save(out);
    }

    // -- cooking --

    private void cooking(Consumer<FinishedRecipe> out) {
        cookEveryWay(out, "horse", LOItems.HORSE.get(), LOItems.COOKED_HORSE.get());
        cookEveryWay(out, "llama", LOItems.LLAMA.get(), LOItems.COOKED_LLAMA.get());
        cookEveryWay(out, "unicorn", LOItems.UNICORN.get(), LOItems.COOKED_UNICORN.get());
        cookEveryWay(out, "camel", LOItems.CAMEL.get(), LOItems.COOKED_CAMEL.get());
        cookEveryWay(out, "chevon", LOItems.CHEVON.get(), LOItems.COOKED_CHEVON.get());
        cookEveryWay(out, "frog", LOItems.FROG.get(), LOItems.COOKED_FROG.get());
        cookEveryWay(out, "grub", LOItems.GRUB.get(), LOItems.COOKED_GRUB.get());
        cookEveryWay(out, "caribou", LOItems.CARIBOU.get(), LOItems.COOKED_CARIBOU.get());
    }

    // smoker (5s), furnace (10s) and campfire (30s)
    private void cookEveryWay(Consumer<FinishedRecipe> out, String name, ItemLike raw, ItemLike cooked) {
        String unlock = "has_" + name;
        SimpleCookingRecipeBuilder.smoking(Ingredient.of(raw), RecipeCategory.MISC, cooked, 0.35F, 100)
                .unlockedBy(unlock, has(raw))
                .save(out, new ResourceLocation(LivestockOverhaul.MODID, "cooked_" + name + "_smoking"));
        SimpleCookingRecipeBuilder.smelting(Ingredient.of(raw), RecipeCategory.MISC, cooked, 0.35F, 200)
                .unlockedBy(unlock, has(raw))
                .save(out, new ResourceLocation(LivestockOverhaul.MODID, "cooked_" + name + "_smelting"));
        SimpleCookingRecipeBuilder.campfireCooking(Ingredient.of(raw), RecipeCategory.MISC, cooked, 0.35F, 600)
                .unlockedBy(unlock, has(raw))
                .save(out, new ResourceLocation(LivestockOverhaul.MODID, "cooked_" + name + "_campfire_cooking"));
    }

    // -- 16 color recipes --

    private void colorRecipes(Consumer<FinishedRecipe> out) {
        for (DyeColor color : DyeColor.values()) {
            String name = color.getName();
            Item wool = BuiltInRegistries.ITEM.get(new ResourceLocation("minecraft", name + "_wool"));
            Item carpet = BuiltInRegistries.ITEM.get(new ResourceLocation("minecraft", name + "_carpet"));
            Item staple = LOItems.WOOL_STAPLES.get(color).get();
            Item woolDye = LOItems.WOOL_DYE.get(color).get();
            Item dye = DyeItem.byColor(color);

            // blankets
            ShapedRecipeBuilder.shaped(RecipeCategory.MISC, LOItems.MODERN_BLANKETS.get(color).get())
                    .define('A', carpet)
                    .pattern("AAA")
                    .pattern("AA ")
                    .unlockedBy("has_carpet", has(ItemTags.WOOL_CARPETS))
                    .save(out, lo(name + "_modern_blanket"));

            ShapedRecipeBuilder.shaped(RecipeCategory.MISC, LOItems.RACING_BLANKETS.get(color).get())
                    .define('A', carpet)
                    .pattern("AAA")
                    .pattern("A  ")
                    .unlockedBy("has_carpet", has(ItemTags.WOOL_CARPETS))
                    .save(out, lo(name + "_racing_blanket"));

            ShapedRecipeBuilder.shaped(RecipeCategory.MISC, LOItems.WESTERN_BLANKETS.get(color).get())
                    .define('A', carpet)
                    .pattern("AAA")
                    .pattern("AAA")
                    .unlockedBy("has_carpet", has(ItemTags.WOOL_CARPETS))
                    .save(out, lo(name + "_western_blanket"));

            ShapedRecipeBuilder.shaped(RecipeCategory.MISC, LOItems.MEDIEVAL_BLANKETS.get(color).get())
                    .define('A', carpet)
                    .define('B', LOTags.Items.GOLD_METAL_NUGGETS)
                    .pattern("AAA")
                    .pattern("BAB")
                    .unlockedBy("has_carpet", has(ItemTags.WOOL_CARPETS))
                    .save(out, lo(name + "_medieval_blanket"));

            ShapedRecipeBuilder.shaped(RecipeCategory.MISC, LOItems.GRUB_SWEATERS.get(color).get())
                    .define('B', carpet)
                    .pattern("BB")
                    .unlockedBy("has_carpet", has(ItemTags.WOOL_CARPETS))
                    .save(out, lo(name + "_grub_sweater"));

            // wool and staples
            ShapedRecipeBuilder.shaped(RecipeCategory.MISC, wool, 8)
                    .define('A', woolDye)
                    .define('B', ItemTags.WOOL)
                    .pattern("BBB")
                    .pattern("BAB")
                    .pattern("BBB")
                    .unlockedBy("has_wool", has(ItemTags.WOOL))
                    .save(out, lo(name + "_wool_from_wool_dye_8"));

            ShapelessRecipeBuilder.shapeless(RecipeCategory.MISC, wool, 2)
                    .requires(staple)
                    .requires(LOItems.SPINDLE.get())
                    .unlockedBy("has_staple", has(LOTags.Items.WOOL_STAPLES))
                    .save(out, lo(name + "_wool_from_staple"));

            ShapelessRecipeBuilder.shapeless(RecipeCategory.MISC, staple)
                    .requires(LOTags.Items.WOOL_STAPLES)
                    .requires(woolDye)
                    .unlockedBy("has_staple", has(LOTags.Items.WOOL_STAPLES))
                    .save(out, lo(name + "_wool_staple"));

            ShapedRecipeBuilder.shaped(RecipeCategory.MISC, staple, 8)
                    .define('A', woolDye)
                    .define('B', LOTags.Items.WOOL_STAPLES)
                    .pattern("BBB")
                    .pattern("BAB")
                    .pattern("BBB")
                    .unlockedBy("has_staple", has(LOTags.Items.WOOL_STAPLES))
                    .save(out, lo(name + "_wool_staple_8"));

            ShapelessRecipeBuilder.shapeless(RecipeCategory.MISC, woolDye, 8)
                    .requires(dye, 2)
                    .unlockedBy("has_dye", has(Tags.Items.DYES))
                    .save(out, lo(name + "_wool_dye"));

            ShapelessRecipeBuilder.shapeless(RecipeCategory.MISC, LOItems.BRAND_TAGS.get(color).get(), 12)
                    .requires(LOTags.Items.STRING)
                    .requires(Items.PAPER)
                    .requires(dye)
                    .unlockedBy("has_paper", has(Items.PAPER))
                    .save(out, lo(name + "_brand_tag"));

            // accented saddles
            accentedSaddle(out, LOItems.ACCENTED_SADDLES.get(color).get(), Items.SADDLE, wool, name + "_accented_saddle");
            accentedSaddle(out, LOItems.ACCENTED_LIGHT_SADDLES.get(color).get(), LOItems.LIGHT_SADDLE.get(), wool, name + "_accented_light_saddle");
            accentedSaddle(out, LOItems.ACCENTED_HEAVY_SADDLES.get(color).get(), LOItems.HEAVY_SADDLE.get(), wool, name + "_accented_heavy_saddle");

            // Medieval Embroidery caparisons
            solidCaparisons(out, color, carpet);

            // black saddles and black checkered caparisons have no black-on-black version
            if (color != DyeColor.BLACK) {
                accentedSaddle(out, LOItems.ACCENTED_BLACK_SADDLES.get(color).get(), LOItems.BLACK_SADDLE.get(), wool, name + "_accented_black_saddle");
                accentedSaddle(out, LOItems.ACCENTED_BLACK_LIGHT_SADDLES.get(color).get(), LOItems.BLACK_LIGHT_SADDLE.get(), wool, name + "_accented_black_light_saddle");
                accentedSaddle(out, LOItems.ACCENTED_BLACK_HEAVY_SADDLES.get(color).get(), LOItems.BLACK_HEAVY_SADDLE.get(), wool, name + "_accented_black_heavy_saddle");
                checkerCaparisons(out, color, carpet, Items.BLACK_CARPET, "black_",
                        MECompatItems.BLACK_CHECKER_CAPARISON_CAPES.get(color).get(),
                        MECompatItems.BLACK_CHECKER_CAPARISON_FULLS.get(color).get(),
                        MECompatItems.BLACK_CHECKER_CAPARISON_HALFS.get(color).get(),
                        MECompatItems.BLACK_CHECKER_CAPARISON_SHOULDERS.get(color).get());
            }

            // the same for white
            if (color != DyeColor.WHITE) {
                accentedSaddle(out, LOItems.ACCENTED_WHITE_SADDLES.get(color).get(), LOItems.WHITE_SADDLE.get(), wool, name + "_accented_white_saddle");
                accentedSaddle(out, LOItems.ACCENTED_WHITE_LIGHT_SADDLES.get(color).get(), LOItems.WHITE_LIGHT_SADDLE.get(), wool, name + "_accented_white_light_saddle");
                accentedSaddle(out, LOItems.ACCENTED_WHITE_HEAVY_SADDLES.get(color).get(), LOItems.WHITE_HEAVY_SADDLE.get(), wool, name + "_accented_white_heavy_saddle");
                checkerCaparisons(out, color, carpet, Items.WHITE_CARPET, "white_",
                        MECompatItems.WHITE_CHECKER_CAPARISON_CAPES.get(color).get(),
                        MECompatItems.WHITE_CHECKER_CAPARISON_FULLS.get(color).get(),
                        MECompatItems.WHITE_CHECKER_CAPARISON_HALFS.get(color).get(),
                        MECompatItems.WHITE_CHECKER_CAPARISON_SHOULDERS.get(color).get());
            }
        }
    }

    private void accentedSaddle(Consumer<FinishedRecipe> out, ItemLike result, ItemLike saddle, ItemLike wool, String id) {
        conditional(out, mountAdditionsOn(), lo(id),
                ShapedRecipeBuilder.shaped(RecipeCategory.MISC, result)
                        .define('A', saddle)
                        .define('B', wool)
                        .pattern("AB")
                        .unlockedBy("has_wool", has(ItemTags.WOOL)));
    }

    private void solidCaparisons(Consumer<FinishedRecipe> out, DyeColor color, ItemLike carpet) {
        String name = color.getName();
        caparison(out, MECompatItems.SOLID_CAPARISON_CAPES.get(color).get(), carpet, null,
                name + "_caparison_cape", "AA", "BA");
        caparison(out, MECompatItems.SOLID_CAPARISON_FULLS.get(color).get(), carpet, null,
                name + "_caparison_full", "  A", "AAA", "BAB");
        caparison(out, MECompatItems.SOLID_CAPARISON_HALFS.get(color).get(), carpet, null,
                name + "_caparison_half", "AA ", "BAB");
        caparison(out, MECompatItems.SOLID_CAPARISON_SHOULDERS.get(color).get(), carpet, null,
                name + "_caparison_shoulder", " A", "AA", "AB");
    }

    private void checkerCaparisons(Consumer<FinishedRecipe> out, DyeColor color, ItemLike carpet, ItemLike checker, String prefix,
                                   ItemLike cape, ItemLike full, ItemLike half, ItemLike shoulder) {
        String name = prefix + color.getName();
        caparison(out, cape, carpet, checker, name + "_caparison_cape", "CA", "BA");
        caparison(out, full, carpet, checker, name + "_caparison_full", "  C", "ACA", "BAB");
        caparison(out, half, carpet, checker, name + "_caparison_half", "AC ", "BAB");
        caparison(out, shoulder, carpet, checker, name + "_caparison_shoulder", " C", "CA", "AB");
    }

    // A = the color's carpet, B = gold nuggets, C = the checker carpet (if any)
    private void caparison(Consumer<FinishedRecipe> out, ItemLike result, ItemLike carpet, ItemLike checker, String id, String... pattern) {
        ShapedRecipeBuilder builder = ShapedRecipeBuilder.shaped(RecipeCategory.MISC, result)
                .define('A', carpet)
                .define('B', LOTags.Items.GOLD_METAL_NUGGETS);
        if (checker != null) builder.define('C', checker);
        for (String row : pattern) builder.pattern(row);
        conditional(out, embroideryLoaded(), new ResourceLocation(ME, id),
                builder.unlockedBy("has_carpet", has(ItemTags.WOOL_CARPETS)));
    }

    // -- Medieval Embroidery compat --
    // used when ME is loaded

    private void medievalEmbroidery(Consumer<FinishedRecipe> out) {
        conditional(out, embroideryLoaded(),
                ShapedRecipeBuilder.shaped(RecipeCategory.MISC, MECompatItems.LEATHER_RUMP_STRAPS.get())
                        .define('A', Items.LEATHER)
                        .define('B', LOTags.Items.CRAFTING_METAL_NUGGETS)
                        .pattern("BAB")
                        .pattern("A A")
                        .pattern("A A")
                        .unlockedBy("has_iron", has(LOTags.Items.CRAFTING_METAL_NUGGETS)));

        dyedRumpStraps(out, MECompatItems.BLACK_RUMP_STRAPS.get(), Items.BLACK_DYE);
        dyedRumpStraps(out, MECompatItems.WHITE_RUMP_STRAPS.get(), Items.WHITE_DYE);
    }

    private void dyedRumpStraps(Consumer<FinishedRecipe> out, ItemLike result, ItemLike dye) {
        conditional(out, embroideryLoaded(),
                ShapelessRecipeBuilder.shapeless(RecipeCategory.MISC, result)
                        .requires(MECompatItems.LEATHER_RUMP_STRAPS.get())
                        .requires(dye)
                        .unlockedBy("has_rump_straps", has(MECompatItems.LEATHER_RUMP_STRAPS.get())));
    }

    // -- util --

    // recipe loading conditions
    private static ICondition holidayOn() {
        return new HolidayConfigCondition(lo("holiday_config_condition"));
    }

    private static ICondition blanketsOn() {
        return new BlanketConfigCondition(lo("blanket_config_condition"));
    }

    private static ICondition mountAdditionsOn() {
        return new LOMAConfigCondition(lo("mount_additions_config_condition"));
    }

    private static ICondition embroideryLoaded() {
        return new ModLoadedCondition(ME);
    }

    // conditional recipe loader
    private static void conditional(Consumer<FinishedRecipe> out, ICondition condition, RecipeBuilder recipe) {
        conditional(out, condition, BuiltInRegistries.ITEM.getKey(recipe.getResult()), recipe);
    }

    private static void conditional(Consumer<FinishedRecipe> out, ICondition condition, ResourceLocation id, RecipeBuilder recipe) {
        ConditionalRecipe.builder()
                .addCondition(condition)
                .addRecipe(recipe::save)
                .build(out, id);
    }

    private static ResourceLocation lo(String path) {
        return new ResourceLocation(LivestockOverhaul.MODID, path);
    }

    // typo-catcher 9000
    private static Item item(String name) {
        Item item = BuiltInRegistries.ITEM.get(lo(name));
        if (item == Items.AIR) {
            throw new IllegalStateException("No item called " + lo(name));
        }
        return item;
    }

    // item or tag as crafting ingredient
    @SuppressWarnings("unchecked")
    private static Ingredient ingredient(Object itemOrTag) {
        if (itemOrTag instanceof TagKey<?> tag) {
            return Ingredient.of((TagKey<Item>) tag);
        }
        return Ingredient.of((ItemLike) itemOrTag);
    }
}
