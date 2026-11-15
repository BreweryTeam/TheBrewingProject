package dev.jsinco.brewery.bukkit.recipe;

import dev.jsinco.brewery.api.brew.BrewQuality;
import dev.jsinco.brewery.api.recipe.QualityData;
import dev.jsinco.brewery.api.recipe.RecipeResult;
import org.bukkit.Color;
import org.bukkit.NamespacedKey;
import org.bukkit.inventory.ItemStack;
import org.junit.jupiter.api.Test;
import org.simpleyaml.configuration.ConfigurationSection;
import org.simpleyaml.configuration.file.YamlFile;

import java.io.File;
import java.io.FileWriter;
import java.io.IOException;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class BukkitRecipeResultReaderTest {

    @Test
    void readRecipeResults_minimalConfig() throws IOException {
        ConfigurationSection section = createConfig("""
            potion-attributes:
              name: "Test Brew"
              color: "BLUE"
            """);

        QualityData<RecipeResult<ItemStack>> result = new BukkitRecipeResultReader().readRecipeResults(section);

        assertNotNull(result);
        assertEquals(3, BrewQuality.values().length);
        assertEquals("Test Brew", result.get(BrewQuality.BAD).name());
        assertEquals("Test Brew", result.get(BrewQuality.GOOD).name());
        assertEquals("Test Brew", result.get(BrewQuality.EXCELLENT).name());
        assertColorEquals(Color.BLUE, result.get(BrewQuality.BAD).brewColor());
        assertColorEquals(Color.BLUE, result.get(BrewQuality.GOOD).brewColor());
        assertColorEquals(Color.BLUE, result.get(BrewQuality.EXCELLENT).brewColor());
    }

    @Test
    void readRecipeResults_qualitySpecificValues() throws IOException {
        ConfigurationSection section = createConfig("""
            potion-attributes:
              name: "Bad Brew/Good Brew/Excellent Brew"
              color: "RED/GREEN/BLUE"
              custom-model-data: "100/200/300"
              item-model: "minecraft:bad/minecraft:good/minecraft:excellent"
              glint: "false/true/true"
              lore:
                - +Bad Lore
                - ++Good Lore
                - +++Excellent Lore
              append-brew-info-lore: "false/true/false"
            messages:
              action-bar: "Bad Action/Good Action/Excellent Action"
              title: "Bad Title/Good Title/Excellent Title"
              message: "Bad Message/Good Message/Excellent Message"
            effects:
              - SPEED/1
              - +++REGENERATION/2/5
            """);

        QualityData<RecipeResult<ItemStack>> result = new BukkitRecipeResultReader().readRecipeResults(section);

        assertQuality(result, BrewQuality.BAD, r -> {
            assertEquals("Bad Brew", r.name());
            assertColorEquals(Color.RED, r.brewColor());
            assertEquals(100, r.customModelData());
            assertEquals(NamespacedKey.fromString("minecraft:bad"), r.itemModel());
            assertFalse(r.glint());
            assertEquals(List.of("Bad Lore"), r.lore());
            assertFalse(r.appendBrewInfoLore());
        });

        assertQuality(result, BrewQuality.GOOD, r -> {
            assertEquals("Good Brew", r.name());
            assertColorEquals(Color.GREEN, r.brewColor());
            assertEquals(200, r.customModelData());
            assertEquals(NamespacedKey.fromString("minecraft:good"), r.itemModel());
            assertTrue(r.glint());
            assertEquals(List.of("Good Lore"), r.lore());
            assertTrue(r.appendBrewInfoLore());
        });

        assertQuality(result, BrewQuality.EXCELLENT, r -> {
            assertEquals("Excellent Brew", r.name());
            assertColorEquals(Color.BLUE, r.brewColor());
            assertEquals(300, r.customModelData());
            assertEquals(NamespacedKey.fromString("minecraft:excellent"), r.itemModel());
            assertTrue(r.glint());
            assertEquals(List.of("Excellent Lore"), r.lore());
            assertFalse(r.appendBrewInfoLore());
        });

        assertRecipeEffects(result, BrewQuality.BAD, e -> {
            assertEquals("Bad Action", e.getActionBar());
            assertEquals("Bad Title", e.getTitle());
            assertEquals("Bad Message", e.getMessage());
            assertEquals(1, e.getEffects().size());
            assertEquals(NamespacedKey.fromString("minecraft:speed"), e.getEffects().getFirst().effectTypeKey());
        });

        assertRecipeEffects(result, BrewQuality.GOOD, e -> {
            assertEquals("Good Action", e.getActionBar());
            assertEquals("Good Title", e.getTitle());
            assertEquals("Good Message", e.getMessage());
            assertEquals(1, e.getEffects().size());
            assertEquals(NamespacedKey.fromString("minecraft:speed"), e.getEffects().getFirst().effectTypeKey());
        });

        assertRecipeEffects(result, BrewQuality.EXCELLENT, e -> {
            assertEquals("Excellent Action", e.getActionBar());
            assertEquals("Excellent Title", e.getTitle());
            assertEquals("Excellent Message", e.getMessage());
            assertEquals(2, e.getEffects().size());
            assertEquals(NamespacedKey.fromString("minecraft:speed"), e.getEffects().getFirst().effectTypeKey());
            assertEquals(NamespacedKey.fromString("minecraft:regeneration"), e.getEffects().get(1).effectTypeKey());
        });
    }

    @Test
    void readRecipeResults_noEffectsOrModifiers() throws IOException {
        ConfigurationSection section = createConfig("""
            potion-attributes:
              name: "Simple Brew"
              color: "AQUA"
            """);

        QualityData<RecipeResult<ItemStack>> result = new BukkitRecipeResultReader().readRecipeResults(section);

        for (BrewQuality quality : BrewQuality.values()) {
            assertTrue(result.get(quality).recipeEffects().effects().isEmpty());
            assertTrue(result.get(quality).recipeEffects().modifiersChange().isEmpty());
            assertTrue(result.get(quality).recipeEffects().events().isEmpty());
        }
    }

    private ConfigurationSection createConfig(String yaml) throws IOException {
        File tempFile = File.createTempFile("test", ".yml");
        tempFile.deleteOnExit();
        try (FileWriter writer = new FileWriter(tempFile)) {
            writer.write(yaml);
        }
        YamlFile yamlFile = new YamlFile(tempFile);
        yamlFile.load();
        return yamlFile.getConfigurationSection("");
    }

    private void assertQuality(QualityData<RecipeResult<ItemStack>> result, BrewQuality quality, java.util.function.Consumer<RecipeResult<ItemStack>> assertions) {
        RecipeResult<ItemStack> recipeResult = result.get(quality);
        assertNotNull(recipeResult, "Quality " + quality + " should not be null");
        assertions.accept(recipeResult);
    }

    private void assertRecipeEffects(QualityData<RecipeResult<ItemStack>> result, BrewQuality quality, java.util.function.Consumer<RecipeEffectsImpl> assertions) {
        RecipeResult<ItemStack> recipeResult = result.get(quality);
        assertNotNull(recipeResult, "Quality " + quality + " should not be null");
        assertNotNull(recipeResult.recipeEffects(), "RecipeEffects should not be null for " + quality);
        assertInstanceOf(RecipeEffectsImpl.class, recipeResult.recipeEffects(), "Should be RecipeEffectsImpl");
        assertions.accept((RecipeEffectsImpl) recipeResult.recipeEffects());
    }

    private void assertColorEquals(Color expected, java.awt.Color actual) {
        assertEquals(expected.asRGB(), actual.getRGB() & 0xFFFFFF);
    }

}
