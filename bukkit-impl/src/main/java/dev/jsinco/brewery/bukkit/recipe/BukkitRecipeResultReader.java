package dev.jsinco.brewery.bukkit.recipe;

import com.google.common.base.Preconditions;
import dev.jsinco.brewery.api.effect.modifier.DrunkenModifier;
import dev.jsinco.brewery.api.event.EventData;
import dev.jsinco.brewery.api.moment.Interval;
import dev.jsinco.brewery.api.moment.Moment;
import dev.jsinco.brewery.api.recipe.component.BrewConsumeAnimation;
import dev.jsinco.brewery.api.recipe.component.BrewCustomModelData;
import dev.jsinco.brewery.api.recipe.QualityData;
import dev.jsinco.brewery.api.recipe.QualityDataBuilder;
import dev.jsinco.brewery.api.recipe.RecipeResult;
import dev.jsinco.brewery.api.recipe.component.BrewRarity;
import dev.jsinco.brewery.api.util.Logger;
import dev.jsinco.brewery.bukkit.util.color.ColorUtil;
import dev.jsinco.brewery.configuration.DrunkenModifierSection;
import dev.jsinco.brewery.recipes.RecipeResultReader;
import net.kyori.adventure.util.TriState;
import org.bukkit.NamespacedKey;
import org.bukkit.Registry;
import org.bukkit.inventory.ItemStack;
import org.bukkit.potion.PotionEffectType;
import org.jspecify.annotations.NullMarked;
import org.jspecify.annotations.Nullable;
import org.simpleyaml.configuration.ConfigurationSection;

import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.function.Function;

@NullMarked
public class BukkitRecipeResultReader implements RecipeResultReader<ItemStack> {
    @Override
    public QualityData<RecipeResult<ItemStack>> readRecipeResults(ConfigurationSection configurationSection, @Nullable String context) {
        QualityDataBuilder<RecipeResult<ItemStack>, BukkitRecipeResult.Builder> qualityDataBuilder = new QualityDataBuilder<>(BukkitRecipeResult.Builder::new);
        qualityDataBuilder.addOptional(
                getCustomModelData(configurationSection),
                BukkitRecipeResult.Builder::customModelData
        );
        qualityDataBuilder.addOptionalString(
                parseOptionalQFV(configurationSection, "potion-attributes.item-model"),
                BukkitRecipeResult.Builder::itemModel
        );
        qualityDataBuilder.addOptionalStringList(
                parseOptionalQFL(configurationSection, "potion-attributes.lore"),
                BukkitRecipeResult.Builder::lore
        );
        qualityDataBuilder.addOptional(
                parseOptionalQFV(configurationSection, "potion-attributes.glint"),
                Boolean::parseBoolean,
                BukkitRecipeResult.Builder::glint
        );
        qualityDataBuilder.addString(
                parseRequiredQFV(configurationSection, "potion-attributes.name"),
                BukkitRecipeResult.Builder::name
        );
        qualityDataBuilder.add(
                parseRequiredQFV(configurationSection, "potion-attributes.color"),
                ColorUtil::parseColorString,
                BukkitRecipeResult.Builder::color
        );
        qualityDataBuilder.addOptional(
                parseOptionalQFV(configurationSection, "potion-attributes.append-brew-info-lore"),
                Boolean::parseBoolean,
                BukkitRecipeResult.Builder::appendBrewInfoLore
        );
        qualityDataBuilder.addOptionalString(
                parseOptionalQFV(configurationSection, "potion-attributes.custom-id"),
                BukkitRecipeResult.Builder::customId
        );
        qualityDataBuilder.addOptional(
                parseOptionalQFV(configurationSection, "potion-attributes.consume-seconds"),
                Float::parseFloat,
                BukkitRecipeResult.Builder::consumeSeconds
        );
        qualityDataBuilder.addOptional(
                parseOptionalQFV(configurationSection, "potion-attributes.consume-animation"),
                BrewConsumeAnimation::valueOf,
                BukkitRecipeResult.Builder::consumeAnimation
        );
        qualityDataBuilder.addOptionalString(
                parseOptionalQFV(configurationSection, "potion-attributes.consume-sound"),
                BukkitRecipeResult.Builder::consumeSound
        );
        qualityDataBuilder.addOptional(
                parseOptionalQFV(configurationSection, "potion-attributes.consume-particles"),
                s -> Boolean.parseBoolean(s) ? TriState.TRUE : TriState.FALSE,
                BukkitRecipeResult.Builder::consumeParticles
        );
        qualityDataBuilder.addOptional(
                parseOptionalQFV(configurationSection, "potion-attributes.can-sprint"),
                s -> Boolean.parseBoolean(s) ? TriState.TRUE : TriState.FALSE,
                BukkitRecipeResult.Builder::canSprint
        );
        qualityDataBuilder.addOptional(
                parseOptionalQFV(configurationSection, "potion-attributes.speed-multiplier"),
                Float::parseFloat,
                BukkitRecipeResult.Builder::speedMultiplier
        );
        qualityDataBuilder.addOptional(
                parseOptionalQFV(configurationSection, "potion-attributes.interact-vibrations"),
                s -> Boolean.parseBoolean(s) ? TriState.TRUE : TriState.FALSE,
                BukkitRecipeResult.Builder::interactVibrations
        );
        qualityDataBuilder.addOptional(
                parseOptionalQFV(configurationSection, "potion-attributes.rarity"),
                BrewRarity::valueOf,
                BukkitRecipeResult.Builder::rarity
        );
        qualityDataBuilder.addOptionalString(
                parseOptionalQFV(configurationSection, "potion-attributes.tooltip-style"),
                BukkitRecipeResult.Builder::tooltipStyle
        );
        qualityDataBuilder.addOptional(
                parseOptionalQFV(configurationSection, "potion-attributes.cooldown-seconds"),
                Float::parseFloat,
                BukkitRecipeResult.Builder::cooldownSeconds
        );
        qualityDataBuilder.addOptionalString(
                parseOptionalQFV(configurationSection, "potion-attributes.cooldown-group"),
                BukkitRecipeResult.Builder::cooldownGroup
        );
        qualityDataBuilder.addOptionalString(
                parseOptionalQFV(configurationSection, "potion-attributes.custom-data"),
                BukkitRecipeResult.Builder::customData
        );
        qualityDataBuilder.add(
                getRecipeEffects(configurationSection, context),
                BukkitRecipeResult.Builder::recipeEffects
        );
        return qualityDataBuilder.build();
    }

    private static @Nullable QualityData<BrewCustomModelData> getCustomModelData(ConfigurationSection configurationSection) {
        if (!configurationSection.isSet("potion-attributes.custom-model-data")) {
            return null;
        } else if (configurationSection.isConfigurationSection("potion-attributes.custom-model-data")) {
            return getModernCustomModelData(configurationSection.getConfigurationSection("potion-attributes.custom-model-data"));
        } else {
            return QualityData.readQualityFactoredString(configurationSection.getString("potion-attributes.custom-model-data"))
                    .map(Float::parseFloat)
                    .map(BrewCustomModelData::new);
        }
    }

    private static QualityData<BrewCustomModelData> getModernCustomModelData(ConfigurationSection configurationSection) {
        QualityData<List<Float>> floatsData = getCustomModelDataField(configurationSection, "floats", Float::parseFloat);
        QualityData<List<Boolean>> flagsData = getCustomModelDataField(configurationSection, "flags", Boolean::parseBoolean);
        QualityData<List<String>> stringsData = getCustomModelDataField(configurationSection, "strings", s -> s);
        QualityData<List<java.awt.Color>> colorsData = getCustomModelDataField(configurationSection, "colors", s -> new java.awt.Color(ColorUtil.parseColorString(s).asRGB()));
        return QualityData.fromValueMapper(quality -> new BrewCustomModelData(
                floatsData.get(quality),
                flagsData.get(quality),
                stringsData.get(quality),
                colorsData.get(quality)
        ));
    }

    private static <T> QualityData<List<T>> getCustomModelDataField(ConfigurationSection configurationSection, String fieldName, Function<String, T> mapper) {
        QualityData<List<String>> qualityData = parseOptionalQFL(configurationSection, fieldName);
        if (qualityData == null) {
            return QualityData.equalValued(Collections.emptyList());
        }
        return qualityData.map(list -> list.stream().map(mapper).toList());
    }

    private static QualityData<RecipeEffectsImpl> getRecipeEffects(ConfigurationSection configurationSection, @Nullable String context) {
        QualityDataBuilder<RecipeEffectsImpl, RecipeEffectsImpl.Builder> qualityDataBuilder = new QualityDataBuilder<>(RecipeEffectsImpl.Builder::new);
        qualityDataBuilder.addOptionalString(parseOptionalQFV(configurationSection, "messages.action-bar"), RecipeEffectsImpl.Builder::actionBar);
        qualityDataBuilder.addOptionalString(parseOptionalQFV(configurationSection, "messages.title"), RecipeEffectsImpl.Builder::title);
        qualityDataBuilder.addOptionalString(parseOptionalQFV(configurationSection, "messages.message"), RecipeEffectsImpl.Builder::message);
        qualityDataBuilder.addOptionalList(parseOptionalQFL(configurationSection, "effects"), effectParser(context), RecipeEffectsImpl.Builder::effects);
        qualityDataBuilder.addOptionalList(parseOptionalQFL(configurationSection, "events"), EventData::deserialize, RecipeEffectsImpl.Builder::eventData);
        qualityDataBuilder.addOptionalList(configurationSection.getStringList("attribute-modifiers"),
                modifier -> RecipeAttributeModifierImpl.parseConfig(modifier, configurationSection.getName(), context), RecipeEffectsImpl.Builder::attributeModifiers);
        qualityDataBuilder.add(parseModifiers(configurationSection), RecipeEffectsImpl.Builder::addModifiers);
        return qualityDataBuilder.build();
    }

    private static QualityData<Map<DrunkenModifier, Double>> parseModifiers(ConfigurationSection configurationSection) {
        Map<DrunkenModifier, QualityData<Double>> modifierQualityMap = new HashMap<>();
        if (configurationSection.isConfigurationSection("modifiers")) {
            ConfigurationSection qualityDataSection = configurationSection.getConfigurationSection("modifiers");
            for (String modifier : qualityDataSection.getKeys(false)) {
                modifierQualityMap.put(DrunkenModifierSection.modifiers().modifier(modifier), QualityData.readQualityFactoredString(qualityDataSection.getString(modifier))
                        .map(Double::parseDouble)
                );
            }
        }
        QualityData<HashMap<DrunkenModifier, Double>> output = QualityData.fromValueMapper(ignored -> new HashMap<>());
        modifierQualityMap.forEach((modifier, qualityData) -> qualityData.forEach(((quality, aDouble) -> output.get(quality).put(modifier, aDouble))));
        return output.map(Map::copyOf);
    }

    public static Function<String, RecipeEffectImpl> effectParser(@Nullable String context) {
        return effectString -> {
            RecipeEffectImpl effect = getEffect(effectString);
            Interval amplifierRange;
            if (effect.amplifierRange().isInverted()) {
                amplifierRange = new Interval(effect.amplifierRange().stop(), effect.amplifierRange().start());
                if (context != null) {
                    Logger.logWarn("Invalid range for amplifier in effect '%s' at '%s': Expected a min value at the start of range definition"
                            .formatted(effectString, context)
                    );
                }
            } else {
                amplifierRange = effect.amplifierRange();
            }
            Interval durationRange;
            if (effect.durationRange().isInverted()) {
                durationRange = new Interval(effect.durationRange().stop(), effect.durationRange().start());
                if (context != null) {
                    Logger.logWarn("Invalid range for duration in effect '%s' at '%s': Expected a min value at the start of range definition"
                            .formatted(effect, context)
                    );
                }
            } else {
                durationRange = effect.durationRange();
            }
            return new RecipeEffectImpl(effect.type(), amplifierRange, durationRange);
        };
    }

    private static RecipeEffectImpl getEffect(String string) {
        if (!string.contains("/")) {
            NamespacedKey typeKey = NamespacedKey.fromString(string.toLowerCase(Locale.ROOT));
            Preconditions.checkNotNull(typeKey, "invalid effect type: " + string);
            PotionEffectType type = Registry.EFFECT.get(typeKey);
            Preconditions.checkNotNull(type, "effect type does not exist: " + string);
            return new RecipeEffectImpl(type, new Interval(1, 1), new Interval(1, 1));
        }

        String[] parts = string.split("/");
        NamespacedKey typeKey = NamespacedKey.fromString(parts[0].toLowerCase(Locale.ROOT));
        Preconditions.checkNotNull(typeKey, "invalid effect type: " + parts[0]);
        PotionEffectType type = Registry.EFFECT.get(typeKey);
        Preconditions.checkNotNull(type, "effect type does not exist: " + parts[0]);
        Interval durationBounds;
        Interval amplifierBounds;
        if (parts.length == 3) {
            durationBounds = Interval.parse(parts[2]).multiply(Moment.SECOND);
            amplifierBounds = Interval.parse(parts[1]);
        } else {
            if (type.isInstant()) {
                durationBounds = new Interval(1, 1);
                amplifierBounds = Interval.parse(parts[1]);
            } else {
                durationBounds = Interval.parse(parts[1]).multiply(Moment.SECOND);
                amplifierBounds = new Interval(0, 0);
            }
        }
        return new RecipeEffectImpl(type, durationBounds, amplifierBounds);
    }

    private static @Nullable QualityData<String> parseOptionalQFV(ConfigurationSection config, String fieldName) {
        if (!config.isSet(fieldName)) {
            return null;
        }
        if (config.isConfigurationSection(fieldName)) {
            ConfigurationSection section = config.getConfigurationSection(fieldName);
            return QualityData.fromValueMapper(quality -> {
                String qualityKey = quality.toString().toLowerCase(Locale.ROOT);
                if (!section.isSet(qualityKey)) {
                    return "";
                }
                return section.getString(qualityKey);
            });
        }
        return QualityData.readQualityFactoredString(config.getString(fieldName));
    }

    private static QualityData<String> parseRequiredQFV(ConfigurationSection config, String fieldName) {
        if (!config.isSet(fieldName)) {
            throw new IllegalArgumentException("Expected field '" + fieldName + "'!");
        }
        if (config.isConfigurationSection(fieldName)) {
            ConfigurationSection section = config.getConfigurationSection(fieldName);
            return QualityData.fromValueMapper(quality -> {
                String qualityKey = quality.toString().toLowerCase(Locale.ROOT);
                if (!section.isSet(qualityKey)) {
                    throw new IllegalArgumentException("Expected field '" + fieldName + "." + qualityKey + "'!");
                }
                return section.getString(qualityKey);
            });
        }
        return QualityData.readQualityFactoredString(config.getString(fieldName));
    }

    private static @Nullable QualityData<List<String>> parseOptionalQFL(ConfigurationSection config, String fieldName) {
        if (!config.isSet(fieldName)) {
            return QualityData.equalValued(Collections.emptyList());
        }
        if (config.isConfigurationSection(fieldName)) {
            ConfigurationSection section = config.getConfigurationSection(fieldName);
            return QualityData.fromValueMapper(quality -> {
                String qualityKey = quality.toString().toLowerCase(Locale.ROOT);
                if (!section.isSet(qualityKey)) {
                    return List.of();
                }
                if (section.isList(qualityKey)) {
                    return section.getStringList(qualityKey);
                }
                return List.of(section.getString(qualityKey));
            });
        }
        if (config.isList(fieldName)) {
            return QualityData.readQualityFactoredStringList(config.getStringList(fieldName));
        }
        QualityData<String> qualityData = parseOptionalQFV(config, fieldName);
        return qualityData != null ? qualityData.map(List::of) : null;
    }

}
