package dev.jsinco.brewery.bukkit.recipe;

import dev.jsinco.brewery.api.brew.BrewQuality;
import dev.jsinco.brewery.api.moment.Interval;
import dev.jsinco.brewery.api.recipe.QualityData;
import dev.jsinco.brewery.api.recipe.RecipeEffect;
import dev.jsinco.brewery.api.recipe.RecipeResult;
import dev.jsinco.brewery.api.recipe.component.BrewConsumeAnimation;
import dev.jsinco.brewery.api.recipe.component.BrewCustomModelData;
import dev.jsinco.brewery.api.recipe.component.BrewRarity;
import dev.jsinco.brewery.api.util.Tri;
import net.kyori.adventure.key.Key;
import net.kyori.adventure.text.format.NamedTextColor;
import net.kyori.adventure.util.RGBLike;
import net.kyori.adventure.util.TriState;
import org.bukkit.NamespacedKey;
import org.bukkit.inventory.ItemStack;
import org.junit.jupiter.api.Test;
import org.simpleyaml.configuration.ConfigurationSection;
import org.simpleyaml.configuration.file.YamlFile;

import java.io.File;
import java.io.FileWriter;
import java.io.IOException;
import java.util.List;
import java.util.function.Consumer;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

@SuppressWarnings("deprecation") // deprecated API still needs tests
class BukkitRecipeResultReaderTest {

    @Test
    void readRecipeResults_minimalConfig() throws IOException {
        ConfigurationSection section = createConfig("""
                potion-attributes:
                  name: "Test Brew"
                  color: "BLUE"
                """);

        QualityData<RecipeResult<ItemStack>> result = new BukkitRecipeResultReader().readRecipeResults(section, null);

        assertNotNull(result);
        assertEquals(3, BrewQuality.values().length);
        assertEquals("Test Brew", result.get(BrewQuality.BAD).name());
        assertEquals("Test Brew", result.get(BrewQuality.GOOD).name());
        assertEquals("Test Brew", result.get(BrewQuality.EXCELLENT).name());
        assertColorEquals(NamedTextColor.BLUE, result.get(BrewQuality.BAD).brewColor());
        assertColorEquals(NamedTextColor.BLUE, result.get(BrewQuality.GOOD).brewColor());
        assertColorEquals(NamedTextColor.BLUE, result.get(BrewQuality.EXCELLENT).brewColor());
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
                - All Lore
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

        QualityData<RecipeResult<ItemStack>> result = new BukkitRecipeResultReader().readRecipeResults(section, null);

        assertQuality(result, BrewQuality.BAD, r -> {
            assertEquals("Bad Brew", r.name());
            assertColorEquals(NamedTextColor.RED, r.brewColor());
            assertEquals(100, r.customModelData());
            assertEquals(NamespacedKey.fromString("minecraft:bad"), r.itemModel());
            assertFalse(r.glint());
            assertEquals(List.of("All Lore", "Bad Lore"), r.lore());
            assertFalse(r.appendBrewInfoLore());
        });

        assertQuality(result, BrewQuality.GOOD, r -> {
            assertEquals("Good Brew", r.name());
            assertColorEquals(NamedTextColor.GREEN, r.brewColor());
            assertEquals(200, r.customModelData());
            assertEquals(NamespacedKey.fromString("minecraft:good"), r.itemModel());
            assertTrue(r.glint());
            assertEquals(List.of("All Lore", "Good Lore"), r.lore());
            assertTrue(r.appendBrewInfoLore());
        });

        assertQuality(result, BrewQuality.EXCELLENT, r -> {
            assertEquals("Excellent Brew", r.name());
            assertColorEquals(NamedTextColor.BLUE, r.brewColor());
            assertEquals(300, r.customModelData());
            assertEquals(NamespacedKey.fromString("minecraft:excellent"), r.itemModel());
            assertTrue(r.glint());
            assertEquals(List.of("All Lore", "Excellent Lore"), r.lore());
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
    void readRecipeResults_qualitySpecificValues_emptyString_bad() throws IOException {
        ConfigurationSection section = createConfig("""
                potion-attributes:
                  name: "/Good Brew/Excellent Brew"
                  color: "RED"
                """);

        QualityData<RecipeResult<ItemStack>> result = new BukkitRecipeResultReader().readRecipeResults(section, null);
        assertEquals("", result.get(BrewQuality.BAD).name());
        assertEquals("Good Brew", result.get(BrewQuality.GOOD).name());
        assertEquals("Excellent Brew", result.get(BrewQuality.EXCELLENT).name());
    }

    @Test
    void readRecipeResults_qualitySpecificValues_emptyString_good() throws IOException {
        ConfigurationSection section = createConfig("""
                potion-attributes:
                  name: "Bad Brew//Excellent Brew"
                  color: "RED"
                """);

        QualityData<RecipeResult<ItemStack>> result = new BukkitRecipeResultReader().readRecipeResults(section, null);
        assertEquals("Bad Brew", result.get(BrewQuality.BAD).name());
        assertEquals("", result.get(BrewQuality.GOOD).name());
        assertEquals("Excellent Brew", result.get(BrewQuality.EXCELLENT).name());
    }

    @Test
    void readRecipeResults_qualitySpecificValues_emptyString_excellent() throws IOException {
        ConfigurationSection section = createConfig("""
                potion-attributes:
                  name: "Bad Brew/Good Brew/"
                  color: "RED"
                """);

        QualityData<RecipeResult<ItemStack>> result = new BukkitRecipeResultReader().readRecipeResults(section, null);
        assertEquals("Bad Brew", result.get(BrewQuality.BAD).name());
        assertEquals("Good Brew", result.get(BrewQuality.GOOD).name());
        assertEquals("", result.get(BrewQuality.EXCELLENT).name());
    }

    @Test
    void readRecipeResults_qualitySpecificValues_emptyString_required() throws IOException {
        ConfigurationSection section = createConfig("""
                potion-attributes:
                  name: "Sample Brew"
                  color: "RED/GREEN/"
                """);

        assertThrows(Exception.class, () -> new BukkitRecipeResultReader().readRecipeResults(section, null));
    }

    @Test
    void readRecipeResults_qualitySpecificValues_emptyString_optional() throws IOException {
        ConfigurationSection section = createConfig("""
                potion-attributes:
                  name: "Sample Brew"
                  color: "RED"
                  item-model: "//minecraft:excellent"
                """);

        QualityData<RecipeResult<ItemStack>> result = new BukkitRecipeResultReader().readRecipeResults(section, null);
        assertNull(result.get(BrewQuality.BAD).itemModel());
        assertNull(result.get(BrewQuality.GOOD).itemModel());
        assertEquals(NamespacedKey.fromString("minecraft:excellent"), result.get(BrewQuality.EXCELLENT).itemModel());
    }

    @Test
    void readRecipeResults_qualitySpecificValues_emptyString_optionalTyped() throws IOException {
        ConfigurationSection section = createConfig("""
                potion-attributes:
                  name: "Sample Brew"
                  color: "RED"
                  glint: "/true/true"
                """);

        QualityData<RecipeResult<ItemStack>> result = new BukkitRecipeResultReader().readRecipeResults(section, null);
        assertFalse(result.get(BrewQuality.BAD).glint());
        assertTrue(result.get(BrewQuality.GOOD).glint());
        assertTrue(result.get(BrewQuality.EXCELLENT).glint());
    }

    @Test
    void readRecipeResults_qualitySpecificValues_object_required() throws IOException {
        ConfigurationSection section = createConfig("""
            potion-attributes:
              name:
                bad: "Bad Brew"
                good: "Good Brew"
                excellent: "Excellent Brew"
              color: "RED"
            """);

        QualityData<RecipeResult<ItemStack>> result = new BukkitRecipeResultReader().readRecipeResults(section, null);
        assertEquals("Bad Brew", result.get(BrewQuality.BAD).name());
        assertEquals("Good Brew", result.get(BrewQuality.GOOD).name());
        assertEquals("Excellent Brew", result.get(BrewQuality.EXCELLENT).name());
    }

    @Test
    void readRecipeResults_qualitySpecificValues_object_requiredUnset() throws IOException {
        ConfigurationSection section = createConfig("""
            potion-attributes:
              name:
                bad: "Bad Brew"
                good: "Good Brew"
              color: "RED"
            """);

        assertThrows(Exception.class, () -> new BukkitRecipeResultReader().readRecipeResults(section, null));
    }

    @Test
    void readRecipeResults_qualitySpecificValues_object_optional() throws IOException {
        ConfigurationSection section = createConfig("""
            potion-attributes:
              name: "Sample Brew"
              color: "RED"
              item-model:
                bad: "minecraft:bad"
                good: "minecraft:good"
                excellent: "minecraft:excellent"
            """);

        QualityData<RecipeResult<ItemStack>> result = new BukkitRecipeResultReader().readRecipeResults(section, null);
        assertEquals(NamespacedKey.fromString("minecraft:bad"), result.get(BrewQuality.BAD).itemModel());
        assertEquals(NamespacedKey.fromString("minecraft:good"), result.get(BrewQuality.GOOD).itemModel());
        assertEquals(NamespacedKey.fromString("minecraft:excellent"), result.get(BrewQuality.EXCELLENT).itemModel());
    }

    @Test
    void readRecipeResults_qualitySpecificValues_object_optionalUnset() throws IOException {
        ConfigurationSection section = createConfig("""
            potion-attributes:
              name: "Sample Brew"
              color: "RED"
              item-model:
                excellent: "minecraft:excellent"
            """);

        QualityData<RecipeResult<ItemStack>> result = new BukkitRecipeResultReader().readRecipeResults(section, null);
        assertNull(result.get(BrewQuality.BAD).itemModel());
        assertNull(result.get(BrewQuality.GOOD).itemModel());
        assertEquals(NamespacedKey.fromString("minecraft:excellent"), result.get(BrewQuality.EXCELLENT).itemModel());
    }

    @Test
    void readRecipeResults_qualitySpecificLists() throws IOException {
        ConfigurationSection section = createConfig("""
            potion-attributes:
              name: "Sample Brew"
              color: "RED"
              lore:
                - +Bad Lore
                - ++Good Lore
                - +++Excellent Lore
            """);

        QualityData<RecipeResult<ItemStack>> result = new BukkitRecipeResultReader().readRecipeResults(section, null);
        assertEquals(List.of("Bad Lore"), result.get(BrewQuality.BAD).lore());
        assertEquals(List.of("Good Lore"), result.get(BrewQuality.GOOD).lore());
        assertEquals(List.of("Excellent Lore"), result.get(BrewQuality.EXCELLENT).lore());
    }

    @Test
    void readRecipeResults_qualitySpecificLists_value() throws IOException {
        ConfigurationSection section = createConfig("""
            potion-attributes:
              name: "Sample Brew"
              color: "RED"
              lore: "Bad Lore/Good Lore/Excellent Lore"
            """);

        QualityData<RecipeResult<ItemStack>> result = new BukkitRecipeResultReader().readRecipeResults(section, null);
        assertEquals(List.of("Bad Lore"), result.get(BrewQuality.BAD).lore());
        assertEquals(List.of("Good Lore"), result.get(BrewQuality.GOOD).lore());
        assertEquals(List.of("Excellent Lore"), result.get(BrewQuality.EXCELLENT).lore());
    }

    @Test
    void readRecipeResults_qualitySpecificLists_object() throws IOException {
        ConfigurationSection section = createConfig("""
            potion-attributes:
              name: "Sample Brew"
              color: "RED"
              lore:
                bad: "Bad Lore"
                good: "Good Lore"
                excellent: "Excellent Lore"
            """);

        QualityData<RecipeResult<ItemStack>> result = new BukkitRecipeResultReader().readRecipeResults(section, null);
        assertEquals(List.of("Bad Lore"), result.get(BrewQuality.BAD).lore());
        assertEquals(List.of("Good Lore"), result.get(BrewQuality.GOOD).lore());
        assertEquals(List.of("Excellent Lore"), result.get(BrewQuality.EXCELLENT).lore());
    }

    @Test
    void readRecipeResults_qualitySpecificLists_lists() throws IOException {
        ConfigurationSection section = createConfig("""
            potion-attributes:
              name: "Sample Brew"
              color: "RED"
              lore:
                bad:
                  - "Bad Lore"
                good:
                  - "Good Lore"
                excellent:
                  - "Excellent Lore"
            """);

        QualityData<RecipeResult<ItemStack>> result = new BukkitRecipeResultReader().readRecipeResults(section, null);
        assertEquals(List.of("Bad Lore"), result.get(BrewQuality.BAD).lore());
        assertEquals(List.of("Good Lore"), result.get(BrewQuality.GOOD).lore());
        assertEquals(List.of("Excellent Lore"), result.get(BrewQuality.EXCELLENT).lore());
    }

    @Test
    void readRecipeResults_noEffectsOrModifiers() throws IOException {
        ConfigurationSection section = createConfig("""
                potion-attributes:
                  name: "Simple Brew"
                  color: "AQUA"
                """);

        QualityData<RecipeResult<ItemStack>> result = new BukkitRecipeResultReader().readRecipeResults(section, null);

        for (BrewQuality quality : BrewQuality.values()) {
            assertTrue(result.get(quality).recipeEffects().effects().isEmpty());
            assertTrue(result.get(quality).recipeEffects().modifiersChange().isEmpty());
            assertTrue(result.get(quality).recipeEffects().events().isEmpty());
        }
    }

    @Test
    void readRecipeResults_effect() throws IOException {
        ConfigurationSection section = createConfig("""
                potion-attributes:
                  name: "Test Brew"
                  color: "BLUE"
                effects:
                  - STRENGTH/2/400
                """);

        QualityData<RecipeResult<ItemStack>> result = new BukkitRecipeResultReader().readRecipeResults(section, null);

        assertNotNull(result);
        for (BrewQuality quality : BrewQuality.values()) {
            List<? extends RecipeEffect> effects = result.get(quality).recipeEffects().effects();
            assertEquals(1, effects.size());
            RecipeEffect effect = effects.getFirst();
            assertEquals(Key.key("strength"), effect.effectTypeKey());
            assertEquals(new Interval(2, 2), effect.amplifierRange());
            assertEquals(new Interval(400*20, 400*20), effect.durationRange());
        }
    }

    @Test
    void readRecipeResults_customModelData_legacyFormat() throws IOException {
        ConfigurationSection section = createConfig("""
                potion-attributes:
                  name: "Test Brew"
                  color: "BLUE"
                  custom-model-data: "10/20/30"
                """);

        QualityData<RecipeResult<ItemStack>> result = new BukkitRecipeResultReader().readRecipeResults(section, null);

        assertQuality(result, BrewQuality.BAD, r -> {
            assertEquals(10, r.customModelData());
            assertEquals(new BrewCustomModelData(10), r.customModelDataComponent());
        });
        assertQuality(result, BrewQuality.GOOD, r -> {
            assertEquals(20, r.customModelData());
            assertEquals(new BrewCustomModelData(20), r.customModelDataComponent());
        });
        assertQuality(result, BrewQuality.EXCELLENT, r -> {
            assertEquals(30, r.customModelData());
            assertEquals(new BrewCustomModelData(30), r.customModelDataComponent());
        });
    }

    @Test
    void readRecipeResults_customModelData_legacyFormatFloat() throws IOException {
        ConfigurationSection section = createConfig("""
                potion-attributes:
                  name: "Test Brew"
                  color: "BLUE"
                  custom-model-data: "1.1/1.2/1.3"
                """);

        QualityData<RecipeResult<ItemStack>> result = new BukkitRecipeResultReader().readRecipeResults(section, null);

        assertQuality(result, BrewQuality.BAD, r -> {
            assertEquals(-1, r.customModelData());
            assertEquals(new BrewCustomModelData(1.1f), r.customModelDataComponent());
        });
        assertQuality(result, BrewQuality.GOOD, r -> {
            assertEquals(-1, r.customModelData());
            assertEquals(new BrewCustomModelData(1.2f), r.customModelDataComponent());
        });
        assertQuality(result, BrewQuality.EXCELLENT, r -> {
            assertEquals(-1, r.customModelData());
            assertEquals(new BrewCustomModelData(1.3f), r.customModelDataComponent());
        });
    }

    @Test
    void readRecipeResults_customModelData_modernFormat() throws IOException {
        ConfigurationSection section = createConfig("""
                potion-attributes:
                  name: "Test Brew"
                  color: "BLUE"
                  custom-model-data:
                    floats: "10/20/30"
                    flags: "false/true/true"
                    strings: "bad/good/excellent"
                    colors: "#ff0000/#00ff00/#0000ff"
                """);

        QualityData<RecipeResult<ItemStack>> result = new BukkitRecipeResultReader().readRecipeResults(section, null);

        assertQuality(result, BrewQuality.BAD, r -> {
            assertEquals(-1, r.customModelData());
            assertEquals(
                    customModelData(10, false, "bad", java.awt.Color.decode("#ff0000")),
                    r.customModelDataComponent()
            );
        });
        assertQuality(result, BrewQuality.GOOD, r -> {
            assertEquals(-1, r.customModelData());
            assertEquals(
                    customModelData(20, true, "good", java.awt.Color.decode("#00ff00")),
                    r.customModelDataComponent()
            );
        });
        assertQuality(result, BrewQuality.EXCELLENT, r -> {
            assertEquals(-1, r.customModelData());
            assertEquals(
                    customModelData(30, true, "excellent", java.awt.Color.decode("#0000ff")),
                    r.customModelDataComponent()
            );
        });
    }

    @Test
    void readRecipeResults_customModelData_modernListFormat() throws IOException {
        ConfigurationSection section = createConfig("""
                potion-attributes:
                  name: "Test Brew"
                  color: "BLUE"
                  custom-model-data:
                    floats:
                      - "+10"
                      - "++20"
                      - "+++30"
                    flags:
                      - "+false"
                      - "++true"
                      - "+++true"
                    strings:
                      - "+bad"
                      - "++good"
                      - "+++excellent"
                    colors:
                      - "+#ff0000"
                      - "++#00ff00"
                      - "+++#0000ff"
                """);

        QualityData<RecipeResult<ItemStack>> result = new BukkitRecipeResultReader().readRecipeResults(section, null);

        assertQuality(result, BrewQuality.BAD, r -> {
            assertEquals(-1, r.customModelData());
            assertEquals(
                    customModelData(10, false, "bad", java.awt.Color.decode("#ff0000")),
                    r.customModelDataComponent()
            );
        });
        assertQuality(result, BrewQuality.GOOD, r -> {
            assertEquals(-1, r.customModelData());
            assertEquals(
                    customModelData(20, true, "good", java.awt.Color.decode("#00ff00")),
                    r.customModelDataComponent()
            );
        });
        assertQuality(result, BrewQuality.EXCELLENT, r -> {
            assertEquals(-1, r.customModelData());
            assertEquals(
                    customModelData(30, true, "excellent", java.awt.Color.decode("#0000ff")),
                    r.customModelDataComponent()
            );
        });
    }

    @Test
    void readRecipeResults_consumeSeconds_singleValue() throws IOException {
        ConfigurationSection section = createConfig("""
                potion-attributes:
                  name: "Test"
                  color: "BLUE"
                  consume-seconds: "1.6"
                """);
        QualityData<RecipeResult<ItemStack>> result = new BukkitRecipeResultReader().readRecipeResults(section, null);
        for (BrewQuality q : BrewQuality.values()) {
            assertEquals(1.6f, result.get(q).consumeSeconds());
        }
    }

    @Test
    void readRecipeResults_consumeSeconds_qualityFactored() throws IOException {
        ConfigurationSection section = createConfig("""
                potion-attributes:
                  name: "Test"
                  color: "BLUE"
                  consume-seconds: "1.6/1.4/1.2"
                """);
        QualityData<RecipeResult<ItemStack>> result = new BukkitRecipeResultReader().readRecipeResults(section, null);
        assertEquals(1.6f, result.get(BrewQuality.BAD).consumeSeconds());
        assertEquals(1.4f, result.get(BrewQuality.GOOD).consumeSeconds());
        assertEquals(1.2f, result.get(BrewQuality.EXCELLENT).consumeSeconds());
    }

    @Test
    void readRecipeResults_consumeSeconds_invalid() throws IOException {
        ConfigurationSection section = createConfig("""
                potion-attributes:
                  name: "Test"
                  color: "BLUE"
                  consume-seconds: "-1.0"
                """);
        assertThrows(IllegalArgumentException.class, () ->
                new BukkitRecipeResultReader().readRecipeResults(section, null));
    }

    @Test
    void readRecipeResults_consumeSeconds_omitted() throws IOException {
        ConfigurationSection section = createConfig("""
                potion-attributes:
                  name: "Test"
                  color: "BLUE"
                """);
        QualityData<RecipeResult<ItemStack>> result = new BukkitRecipeResultReader().readRecipeResults(section, null);
        for (BrewQuality q : BrewQuality.values()) {
            assertNull(result.get(q).consumeSeconds());
        }
    }

    @Test
    void readRecipeResults_consumeAnimation_singleValue() throws IOException {
        ConfigurationSection section = createConfig("""
                potion-attributes:
                  name: "Test"
                  color: "BLUE"
                  consume-animation: "TOOT_HORN"
                """);
        QualityData<RecipeResult<ItemStack>> result = new BukkitRecipeResultReader().readRecipeResults(section, null);
        for (BrewQuality q : BrewQuality.values()) {
            assertEquals(BrewConsumeAnimation.TOOT_HORN, result.get(q).consumeAnimation());
        }
    }

    @Test
    void readRecipeResults_consumeAnimation_qualityFactored() throws IOException {
        ConfigurationSection section = createConfig("""
                potion-attributes:
                  name: "Test"
                  color: "BLUE"
                  consume-animation: "EAT/DRINK/TOOT_HORN"
                """);
        QualityData<RecipeResult<ItemStack>> result = new BukkitRecipeResultReader().readRecipeResults(section, null);
        assertEquals(BrewConsumeAnimation.EAT, result.get(BrewQuality.BAD).consumeAnimation());
        assertEquals(BrewConsumeAnimation.DRINK, result.get(BrewQuality.GOOD).consumeAnimation());
        assertEquals(BrewConsumeAnimation.TOOT_HORN, result.get(BrewQuality.EXCELLENT).consumeAnimation());
    }

    @Test
    void readRecipeResults_consumeAnimation_omitted() throws IOException {
        ConfigurationSection section = createConfig("""
                potion-attributes:
                  name: "Test"
                  color: "BLUE"
                """);
        QualityData<RecipeResult<ItemStack>> result = new BukkitRecipeResultReader().readRecipeResults(section, null);
        for (BrewQuality q : BrewQuality.values()) {
            assertNull(result.get(q).consumeAnimation());
        }
    }

    @Test
    void readRecipeResults_consumeSound_valid() throws IOException {
        ConfigurationSection section = createConfig("""
                potion-attributes:
                  name: "Test"
                  color: "BLUE"
                  consume-sound: "minecraft:entity.villager.trade"
                """);
        QualityData<RecipeResult<ItemStack>> result = new BukkitRecipeResultReader().readRecipeResults(section, null);
        for (BrewQuality q : BrewQuality.values()) {
            assertEquals(Tri.value(NamespacedKey.fromString("minecraft:entity.villager.trade")), result.get(q).consumeSound());
        }
    }

    @Test
    void readRecipeResults_consumeSound_empty() throws IOException {
        ConfigurationSection section = createConfig("""
                potion-attributes:
                  name: "Test"
                  color: "BLUE"
                  consume-sound: "-"
                """);
        QualityData<RecipeResult<ItemStack>> result = new BukkitRecipeResultReader().readRecipeResults(section, null);
        for (BrewQuality q : BrewQuality.values()) {
            assertEquals(Tri.empty(), result.get(q).consumeSound());
        }
    }

    @Test
    void readRecipeResults_consumeSound_intentionallyEmpty() throws IOException {
        ConfigurationSection section = createConfig("""
                potion-attributes:
                  name: "Test"
                  color: "BLUE"
                  consume-sound: "minecraft:intentionally_empty"
                """);
        QualityData<RecipeResult<ItemStack>> result = new BukkitRecipeResultReader().readRecipeResults(section, null);
        for (BrewQuality q : BrewQuality.values()) {
            assertEquals(Tri.empty(), result.get(q).consumeSound());
        }
    }

    @Test
    void readRecipeResults_consumeSound_qualityFactored() throws IOException {
        ConfigurationSection section = createConfig("""
                potion-attributes:
                  name: "Test"
                  color: "BLUE"
                  consume-sound: "minecraft:entity.villager.trade/minecraft:entity.villager.trade/minecraft:entity.villager.trade"
                """);
        QualityData<RecipeResult<ItemStack>> result = new BukkitRecipeResultReader().readRecipeResults(section, null);
        for (BrewQuality q : BrewQuality.values()) {
            assertEquals(Tri.value(NamespacedKey.fromString("minecraft:entity.villager.trade")), result.get(q).consumeSound());
        }
    }

    @Test
    void readRecipeResults_consumeSound_omitted() throws IOException {
        ConfigurationSection section = createConfig("""
                potion-attributes:
                  name: "Test"
                  color: "BLUE"
                """);
        QualityData<RecipeResult<ItemStack>> result = new BukkitRecipeResultReader().readRecipeResults(section, null);
        for (BrewQuality q : BrewQuality.values()) {
            assertEquals(Tri.unset(), result.get(q).consumeSound());
        }
    }

    @Test
    void readRecipeResults_consumeParticles_singleFalse() throws IOException {
        ConfigurationSection section = createConfig("""
                potion-attributes:
                  name: "Test"
                  color: "BLUE"
                  consume-particles: false
                """);
        QualityData<RecipeResult<ItemStack>> result = new BukkitRecipeResultReader().readRecipeResults(section, null);
        for (BrewQuality q : BrewQuality.values()) {
            assertEquals(TriState.FALSE, result.get(q).consumeParticles());
        }
    }

    @Test
    void readRecipeResults_consumeParticles_singleTrue() throws IOException {
        ConfigurationSection section = createConfig("""
                potion-attributes:
                  name: "Test"
                  color: "BLUE"
                  consume-particles: true
                """);
        QualityData<RecipeResult<ItemStack>> result = new BukkitRecipeResultReader().readRecipeResults(section, null);
        for (BrewQuality q : BrewQuality.values()) {
            assertEquals(TriState.TRUE, result.get(q).consumeParticles());
        }
    }

    @Test
    void readRecipeResults_consumeParticles_qualityFactored() throws IOException {
        ConfigurationSection section = createConfig("""
                potion-attributes:
                  name: "Test"
                  color: "BLUE"
                  consume-particles: "false/true/false"
                """);
        QualityData<RecipeResult<ItemStack>> result = new BukkitRecipeResultReader().readRecipeResults(section, null);
        assertEquals(TriState.FALSE, result.get(BrewQuality.BAD).consumeParticles());
        assertEquals(TriState.TRUE, result.get(BrewQuality.GOOD).consumeParticles());
        assertEquals(TriState.FALSE, result.get(BrewQuality.EXCELLENT).consumeParticles());
    }

    @Test
    void readRecipeResults_consumeParticles_omitted() throws IOException {
        ConfigurationSection section = createConfig("""
                potion-attributes:
                  name: "Test"
                  color: "BLUE"
                """);
        QualityData<RecipeResult<ItemStack>> result = new BukkitRecipeResultReader().readRecipeResults(section, null);
        for (BrewQuality q : BrewQuality.values()) {
            assertEquals(TriState.NOT_SET, result.get(q).consumeParticles());
        }
    }

    @Test
    void readRecipeResults_canSprint_notSet() throws IOException {
        ConfigurationSection section = createConfig("""
                potion-attributes:
                  name: "Test"
                  color: "BLUE"
                """);
        QualityData<RecipeResult<ItemStack>> result = new BukkitRecipeResultReader().readRecipeResults(section, null);
        for (BrewQuality q : BrewQuality.values()) {
            assertEquals(TriState.NOT_SET, result.get(q).canSprint());
        }
    }

    @Test
    void readRecipeResults_canSprint_singleValue() throws IOException {
        ConfigurationSection section = createConfig("""
                potion-attributes:
                  name: "Test"
                  color: "BLUE"
                  can-sprint: true
                """);
        QualityData<RecipeResult<ItemStack>> result = new BukkitRecipeResultReader().readRecipeResults(section, null);
        for (BrewQuality q : BrewQuality.values()) {
            assertEquals(TriState.TRUE, result.get(q).canSprint());
        }
    }

    @Test
    void readRecipeResults_canSprint_qualityFactored() throws IOException {
        ConfigurationSection section = createConfig("""
                potion-attributes:
                  name: "Test"
                  color: "BLUE"
                  can-sprint: "true/false/true"
                """);
        QualityData<RecipeResult<ItemStack>> result = new BukkitRecipeResultReader().readRecipeResults(section, null);
        assertEquals(TriState.TRUE, result.get(BrewQuality.BAD).canSprint());
        assertEquals(TriState.FALSE, result.get(BrewQuality.GOOD).canSprint());
        assertEquals(TriState.TRUE, result.get(BrewQuality.EXCELLENT).canSprint());
    }

    @Test
    void readRecipeResults_canSprint_invalidValue() throws IOException {
        ConfigurationSection section = createConfig("""
                potion-attributes:
                  name: "Test"
                  color: "BLUE"
                  can-sprint: "maybe"
                """);
        QualityData<RecipeResult<ItemStack>> result = new BukkitRecipeResultReader().readRecipeResults(section, null);
        for (BrewQuality q : BrewQuality.values()) {
            assertEquals(TriState.FALSE, result.get(q).canSprint());
        }
    }

    @Test
    void readRecipeResults_speedMultiplier_notSet() throws IOException {
        ConfigurationSection section = createConfig("""
                potion-attributes:
                  name: "Test"
                  color: "BLUE"
                """);
        QualityData<RecipeResult<ItemStack>> result = new BukkitRecipeResultReader().readRecipeResults(section, null);
        for (BrewQuality q : BrewQuality.values()) {
            assertNull(result.get(q).speedMultiplier());
        }
    }

    @Test
    void readRecipeResults_speedMultiplier_singleValue() throws IOException {
        ConfigurationSection section = createConfig("""
                potion-attributes:
                  name: "Test"
                  color: "BLUE"
                  speed-multiplier: "0.5"
                """);
        QualityData<RecipeResult<ItemStack>> result = new BukkitRecipeResultReader().readRecipeResults(section, null);
        for (BrewQuality q : BrewQuality.values()) {
            assertEquals(0.5f, result.get(q).speedMultiplier());
        }
    }

    @Test
    void readRecipeResults_speedMultiplier_qualityFactored() throws IOException {
        ConfigurationSection section = createConfig("""
                potion-attributes:
                  name: "Test"
                  color: "BLUE"
                  speed-multiplier: "0.0/0.2/1.0"
                """);
        QualityData<RecipeResult<ItemStack>> result = new BukkitRecipeResultReader().readRecipeResults(section, null);
        assertEquals(0.0f, result.get(BrewQuality.BAD).speedMultiplier());
        assertEquals(0.2f, result.get(BrewQuality.GOOD).speedMultiplier());
        assertEquals(1.0f, result.get(BrewQuality.EXCELLENT).speedMultiplier());
    }

    @Test
    void readRecipeResults_speedMultiplier_outOfRange() throws IOException {
        ConfigurationSection section = createConfig("""
                potion-attributes:
                  name: "Test"
                  color: "BLUE"
                  speed-multiplier: "2.0"
                """);
        assertThrows(IllegalArgumentException.class, () ->
                new BukkitRecipeResultReader().readRecipeResults(section, null));
    }

    @Test
    void readRecipeResults_speedMultiplier_invalidValue() throws IOException {
        ConfigurationSection section = createConfig("""
                potion-attributes:
                  name: "Test"
                  color: "BLUE"
                  speed-multiplier: "not-a-number"
                """);
        assertThrows(IllegalArgumentException.class, () ->
                new BukkitRecipeResultReader().readRecipeResults(section, null)
        );
    }

    @Test
    void readRecipeResults_interactVibrations_notSet() throws IOException {
        ConfigurationSection section = createConfig("""
                potion-attributes:
                  name: "Test"
                  color: "BLUE"
                """);
        QualityData<RecipeResult<ItemStack>> result = new BukkitRecipeResultReader().readRecipeResults(section, null);
        for (BrewQuality q : BrewQuality.values()) {
            assertEquals(TriState.NOT_SET, result.get(q).interactVibrations());
        }
    }

    @Test
    void readRecipeResults_interactVibrations_singleValue() throws IOException {
        ConfigurationSection section = createConfig("""
                potion-attributes:
                  name: "Test"
                  color: "BLUE"
                  interact-vibrations: false
                """);
        QualityData<RecipeResult<ItemStack>> result = new BukkitRecipeResultReader().readRecipeResults(section, null);
        for (BrewQuality q : BrewQuality.values()) {
            assertEquals(TriState.FALSE, result.get(q).interactVibrations());
        }
    }

    @Test
    void readRecipeResults_interactVibrations_qualityFactored() throws IOException {
        ConfigurationSection section = createConfig("""
                potion-attributes:
                  name: "Test"
                  color: "BLUE"
                  interact-vibrations: "true/false/true"
                """);
        QualityData<RecipeResult<ItemStack>> result = new BukkitRecipeResultReader().readRecipeResults(section, null);
        assertEquals(TriState.TRUE, result.get(BrewQuality.BAD).interactVibrations());
        assertEquals(TriState.FALSE, result.get(BrewQuality.GOOD).interactVibrations());
        assertEquals(TriState.TRUE, result.get(BrewQuality.EXCELLENT).interactVibrations());
    }

    @Test
    void readRecipeResults_interactVibrations_invalidValue() throws IOException {
        ConfigurationSection section = createConfig("""
                potion-attributes:
                  name: "Test"
                  color: "BLUE"
                  interact-vibrations: "maybe"
                """);
        QualityData<RecipeResult<ItemStack>> result = new BukkitRecipeResultReader().readRecipeResults(section, null);
        for (BrewQuality q : BrewQuality.values()) {
            assertEquals(TriState.FALSE, result.get(q).interactVibrations());
        }
    }

    @Test
    void readRecipeResults_rarity_defaultIsCommon() throws IOException {
        ConfigurationSection section = createConfig("""
                potion-attributes:
                  name: "Test Brew"
                  color: "BLUE"
                """);

        QualityData<RecipeResult<ItemStack>> result = new BukkitRecipeResultReader().readRecipeResults(section, null);

        for (BrewQuality quality : BrewQuality.values()) {
            assertEquals(BrewRarity.COMMON, result.get(quality).rarity());
        }
    }

    @Test
    void readRecipeResults_rarity_supportedValues() throws IOException {
        ConfigurationSection section = createConfig("""
                potion-attributes:
                  name: "Test Brew"
                  color: "BLUE"
                  rarity: "COMMON"
                """);

        QualityData<RecipeResult<ItemStack>> result = new BukkitRecipeResultReader().readRecipeResults(section, null);

        for (BrewQuality quality : BrewQuality.values()) {
            assertEquals(BrewRarity.COMMON, result.get(quality).rarity());
        }

        section = createConfig("""
                potion-attributes:
                  name: "Test Brew"
                  color: "BLUE"
                  rarity: "UNCOMMON"
                """);

        result = new BukkitRecipeResultReader().readRecipeResults(section, null);

        for (BrewQuality quality : BrewQuality.values()) {
            assertEquals(BrewRarity.UNCOMMON, result.get(quality).rarity());
        }

        section = createConfig("""
                potion-attributes:
                  name: "Test Brew"
                  color: "BLUE"
                  rarity: "RARE"
                """);

        result = new BukkitRecipeResultReader().readRecipeResults(section, null);

        for (BrewQuality quality : BrewQuality.values()) {
            assertEquals(BrewRarity.RARE, result.get(quality).rarity());
        }

        section = createConfig("""
                potion-attributes:
                  name: "Test Brew"
                  color: "BLUE"
                  rarity: "EPIC"
                """);

        result = new BukkitRecipeResultReader().readRecipeResults(section, null);

        for (BrewQuality quality : BrewQuality.values()) {
            assertEquals(BrewRarity.EPIC, result.get(quality).rarity());
        }
    }

    @Test
    void readRecipeResults_rarity_qualityFactoredValues() throws IOException {
        ConfigurationSection section = createConfig("""
                potion-attributes:
                  name: "Test Brew"
                  color: "BLUE"
                  rarity: "COMMON/UNCOMMON/RARE"
                """);

        QualityData<RecipeResult<ItemStack>> result = new BukkitRecipeResultReader().readRecipeResults(section, null);

        assertEquals(BrewRarity.COMMON, result.get(BrewQuality.BAD).rarity());
        assertEquals(BrewRarity.UNCOMMON, result.get(BrewQuality.GOOD).rarity());
        assertEquals(BrewRarity.RARE, result.get(BrewQuality.EXCELLENT).rarity());
    }

    @Test
    void readRecipeResults_rarity_rejectsInvalidValue() throws IOException {
        ConfigurationSection section = createConfig("""
                potion-attributes:
                  name: "Test Brew"
                  color: "BLUE"
                  rarity: "INVALID"
                """);

        assertThrows(IllegalArgumentException.class, () ->
                new BukkitRecipeResultReader().readRecipeResults(section, null)
        );
    }

    @Test
    void readRecipeResults_rarity_rejectsInvalidQualityFactoredValue() throws IOException {
        ConfigurationSection section = createConfig("""
                potion-attributes:
                  name: "Test Brew"
                  color: "BLUE"
                  rarity: "COMMON/INVALID/RARE"
                """);

        assertThrows(IllegalArgumentException.class, () ->
                new BukkitRecipeResultReader().readRecipeResults(section, null)
        );
    }

    @Test
    void readRecipeResults_tooltipStyle_defaultIsNull() throws IOException {
        ConfigurationSection section = createConfig("""
                potion-attributes:
                  name: "Test Brew"
                  color: "BLUE"
                """);

        QualityData<RecipeResult<ItemStack>> result = new BukkitRecipeResultReader().readRecipeResults(section, null);

        for (BrewQuality quality : BrewQuality.values()) {
            assertNull(result.get(quality).tooltipStyle());
        }
    }

    @Test
    void readRecipeResults_tooltipStyle_supportedValues() throws IOException {
        ConfigurationSection section = createConfig("""
                potion-attributes:
                  name: "Test Brew"
                  color: "BLUE"
                  tooltip-style: "custom:bad"
                """);

        QualityData<RecipeResult<ItemStack>> result = new BukkitRecipeResultReader().readRecipeResults(section, null);

        for (BrewQuality quality : BrewQuality.values()) {
            assertEquals(NamespacedKey.fromString("custom:bad"), result.get(quality).tooltipStyle());
        }

        section = createConfig("""
                potion-attributes:
                  name: "Test Brew"
                  color: "BLUE"
                  tooltip-style: "custom:good"
                """);

        result = new BukkitRecipeResultReader().readRecipeResults(section, null);

        for (BrewQuality quality : BrewQuality.values()) {
            assertEquals(NamespacedKey.fromString("custom:good"), result.get(quality).tooltipStyle());
        }

        section = createConfig("""
                potion-attributes:
                  name: "Test Brew"
                  color: "BLUE"
                  tooltip-style: "custom:excellent"
                """);

        result = new BukkitRecipeResultReader().readRecipeResults(section, null);

        for (BrewQuality quality : BrewQuality.values()) {
            assertEquals(NamespacedKey.fromString("custom:excellent"), result.get(quality).tooltipStyle());
        }
    }

    @Test
    void readRecipeResults_tooltipStyle_qualityFactoredValues() throws IOException {
        ConfigurationSection section = createConfig("""
                potion-attributes:
                  name: "Test Brew"
                  color: "BLUE"
                  tooltip-style: "custom:bad/custom:good/custom:excellent"
                """);

        QualityData<RecipeResult<ItemStack>> result = new BukkitRecipeResultReader().readRecipeResults(section, null);

        assertEquals(NamespacedKey.fromString("custom:bad"), result.get(BrewQuality.BAD).tooltipStyle());
        assertEquals(NamespacedKey.fromString("custom:good"), result.get(BrewQuality.GOOD).tooltipStyle());
        assertEquals(NamespacedKey.fromString("custom:excellent"), result.get(BrewQuality.EXCELLENT).tooltipStyle());
    }

    @Test
    void readRecipeResults_tooltipStyle_rejectsInvalidValue() throws IOException {
        ConfigurationSection section = createConfig("""
                potion-attributes:
                  name: "Test Brew"
                  color: "BLUE"
                  tooltip-style: "INVALID"
                """);

        assertThrows(IllegalArgumentException.class, () ->
                new BukkitRecipeResultReader().readRecipeResults(section, null)
        );
    }

    @Test
    void readRecipeResults_cooldownSeconds_singleValue() throws IOException {
        ConfigurationSection section = createConfig("""
                    potion-attributes:
                      name: "Test"
                      color: "BLUE"
                      cooldown-seconds: "20"
                """);
        QualityData<RecipeResult<ItemStack>> result = new BukkitRecipeResultReader().readRecipeResults(section, null);
        for (BrewQuality q : BrewQuality.values()) {
            assertEquals(20f, result.get(q).cooldownSeconds());
        }
    }

    @Test
    void readRecipeResults_cooldownSeconds_qualityFactored() throws IOException {
        ConfigurationSection section = createConfig("""
                    potion-attributes:
                      name: "Test"
                      color: "BLUE"
                      cooldown-seconds: "20/15/10"
                """);
        QualityData<RecipeResult<ItemStack>> result = new BukkitRecipeResultReader().readRecipeResults(section, null);
        assertEquals(20f, result.get(BrewQuality.BAD).cooldownSeconds());
        assertEquals(15f, result.get(BrewQuality.GOOD).cooldownSeconds());
        assertEquals(10f, result.get(BrewQuality.EXCELLENT).cooldownSeconds());
    }

    @Test
    void readRecipeResults_cooldownSeconds_omitted() throws IOException {
        ConfigurationSection section = createConfig("""
                potion-attributes:
                  name: "Test"
                  color: "BLUE"
                """);
        QualityData<RecipeResult<ItemStack>> result = new BukkitRecipeResultReader().readRecipeResults(section, null);
        for (BrewQuality q : BrewQuality.values()) {
            assertNull(result.get(q).cooldownSeconds());
        }
    }

    @Test
    void readRecipeResults_cooldownSeconds_invalid() throws IOException {
        ConfigurationSection section = createConfig("""
                potion-attributes:
                  name: "Test"
                  color: "BLUE"
                  cooldown-seconds: -1.0
                """);
        assertThrows(IllegalArgumentException.class, () ->
                new BukkitRecipeResultReader().readRecipeResults(section, null));
    }

    @Test
    void readRecipeResults_cooldownGroup_singleValue() throws IOException {
        ConfigurationSection section = createConfig("""
                    potion-attributes:
                      name: "Test"
                      color: "BLUE"
                      cooldown-group: "custom:special_brews"
                """);
        QualityData<RecipeResult<ItemStack>> result = new BukkitRecipeResultReader().readRecipeResults(section, null);
        for (BrewQuality q : BrewQuality.values()) {
            assertEquals(NamespacedKey.fromString("custom:special_brews"), result.get(q).cooldownGroup());
        }
    }

    @Test
    void readRecipeResults_cooldownGroup_qualityFactored() throws IOException {
        ConfigurationSection section = createConfig("""
                    potion-attributes:
                      name: "Test"
                      color: "BLUE"
                      cooldown-group: "custom:bad/custom:good/custom:excellent"
                """);
        QualityData<RecipeResult<ItemStack>> result = new BukkitRecipeResultReader().readRecipeResults(section, null);
        assertEquals(NamespacedKey.fromString("custom:bad"), result.get(BrewQuality.BAD).cooldownGroup());
        assertEquals(NamespacedKey.fromString("custom:good"), result.get(BrewQuality.GOOD).cooldownGroup());
        assertEquals(NamespacedKey.fromString("custom:excellent"), result.get(BrewQuality.EXCELLENT).cooldownGroup());
    }

    @Test
    void readRecipeResults_cooldownGroup_omitted() throws IOException {
        ConfigurationSection section = createConfig("""
                potion-attributes:
                  name: "Test"
                  color: "BLUE"
                """);
        QualityData<RecipeResult<ItemStack>> result = new BukkitRecipeResultReader().readRecipeResults(section, null);
        for (BrewQuality q : BrewQuality.values()) {
            assertNull(result.get(q).cooldownGroup());
        }
    }

    @Test
    void readRecipeResults_customData() throws IOException {
        ConfigurationSection section = createConfig("""
                potion-attributes:
                  name: "Test"
                  color: "BLUE"
                  custom-data: "{smithed:{ignore:{crafting:1b}}}"
                """);
        QualityData<RecipeResult<ItemStack>> result = new BukkitRecipeResultReader().readRecipeResults(section, null);
        for (BrewQuality q : BrewQuality.values()) {
            assertEquals("{smithed:{ignore:{crafting:1b}}}", result.get(q).customData());
        }
    }

    @Test
    void readRecipeResults_customData_qualityFactored() throws IOException {
        ConfigurationSection section = createConfig("""
                potion-attributes:
                  name: "Test"
                  color: "BLUE"
                  custom-data: "//{smithed:{ignore:{crafting:1b}}}"
                """);
        QualityData<RecipeResult<ItemStack>> result = new BukkitRecipeResultReader().readRecipeResults(section, null);
        assertNull(result.get(BrewQuality.BAD).customData());
        assertNull(result.get(BrewQuality.GOOD).customData());
        assertEquals("{smithed:{ignore:{crafting:1b}}}", result.get(BrewQuality.EXCELLENT).customData());
    }

    @Test
    void readRecipeResults_customData_qualityFactoredObject() throws IOException {
        ConfigurationSection section = createConfig("""
            potion-attributes:
              name: "Test"
              color: "BLUE"
              custom-data:
                excellent: "{smithed:{ignore:{crafting:1b}}}"
            """);
        QualityData<RecipeResult<ItemStack>> result = new BukkitRecipeResultReader().readRecipeResults(section, null);
        assertNull(result.get(BrewQuality.BAD).customData());
        assertNull(result.get(BrewQuality.GOOD).customData());
        assertEquals("{smithed:{ignore:{crafting:1b}}}", result.get(BrewQuality.EXCELLENT).customData());
    }

    @Test
    void readRecipeResults_customData_omitted() throws IOException {
        ConfigurationSection section = createConfig("""
                potion-attributes:
                  name: "Test"
                  color: "BLUE"
                """);
        QualityData<RecipeResult<ItemStack>> result = new BukkitRecipeResultReader().readRecipeResults(section, null);
        for (BrewQuality q : BrewQuality.values()) {
            assertNull(result.get(q).customData());
        }
    }

    private static ConfigurationSection createConfig(String yaml) throws IOException {
        File tempFile = File.createTempFile("test", ".yml");
        tempFile.deleteOnExit();
        try (FileWriter writer = new FileWriter(tempFile)) {
            writer.write(yaml);
        }
        YamlFile yamlFile = new YamlFile(tempFile);
        yamlFile.load();
        return yamlFile.getConfigurationSection("");
    }

    private static BrewCustomModelData customModelData(float f, boolean b, String s, java.awt.Color c) {
        return new BrewCustomModelData(List.of(f), List.of(b), List.of(s), List.of(c));
    }

    private static void assertQuality(QualityData<RecipeResult<ItemStack>> result, BrewQuality quality,
                                      Consumer<RecipeResult<ItemStack>> assertions) {
        RecipeResult<ItemStack> recipeResult = result.get(quality);
        assertNotNull(recipeResult, "Quality " + quality + " should not be null");
        assertions.accept(recipeResult);
    }

    private static void assertRecipeEffects(QualityData<RecipeResult<ItemStack>> result, BrewQuality quality,
                                            Consumer<RecipeEffectsImpl> assertions) {
        RecipeResult<ItemStack> recipeResult = result.get(quality);
        assertNotNull(recipeResult, "Quality " + quality + " should not be null");
        assertNotNull(recipeResult.recipeEffects(), "RecipeEffects should not be null for " + quality);
        assertInstanceOf(RecipeEffectsImpl.class, recipeResult.recipeEffects(), "Should be RecipeEffectsImpl");
        assertions.accept((RecipeEffectsImpl) recipeResult.recipeEffects());
    }

    private static void assertColorEquals(RGBLike expected, java.awt.Color actual) {
        assertEquals(expected.red() << 16 | expected.green() << 8 | expected.blue(), actual.getRGB() & 0xFFFFFF);
    }

}
