package dev.jsinco.brewery.bukkit.recipe;

import dev.jsinco.brewery.api.brew.Brew;
import dev.jsinco.brewery.api.brew.BrewScore;
import dev.jsinco.brewery.api.brew.BrewingStep;
import dev.jsinco.brewery.api.ingredient.UncheckedIngredient;
import dev.jsinco.brewery.api.recipe.component.BrewConsumeAnimation;
import dev.jsinco.brewery.api.recipe.component.BrewCustomModelData;
import dev.jsinco.brewery.api.recipe.RecipeEffects;
import dev.jsinco.brewery.api.recipe.RecipeResult;
import dev.jsinco.brewery.api.recipe.component.BrewRarity;
import dev.jsinco.brewery.api.util.BreweryKey;
import dev.jsinco.brewery.api.util.Logger;
import dev.jsinco.brewery.api.util.Tri;
import dev.jsinco.brewery.bukkit.TheBrewingProject;
import dev.jsinco.brewery.bukkit.api.integration.IntegrationTypes;
import dev.jsinco.brewery.bukkit.api.integration.ItemIntegration;
import dev.jsinco.brewery.bukkit.brew.BrewAdapterAccess;
import dev.jsinco.brewery.bukkit.ingredient.BukkitIngredientManager;
import dev.jsinco.brewery.bukkit.ingredient.UncheckedIngredientImpl;
import dev.jsinco.brewery.bukkit.util.BukkitMessageUtil;
import dev.jsinco.brewery.bukkit.util.DataComponentUtil;
import dev.jsinco.brewery.configuration.BrewTooltipType;
import dev.jsinco.brewery.configuration.Config;
import dev.jsinco.brewery.configuration.DrunkenModifierSection;
import dev.jsinco.brewery.effect.DrunkStateImpl;
import dev.jsinco.brewery.util.BrewUtil;
import dev.jsinco.brewery.util.ClassUtil;
import dev.jsinco.brewery.util.MessageUtil;
import io.papermc.paper.datacomponent.DataComponentTypes;
import io.papermc.paper.datacomponent.item.*;
import net.kyori.adventure.key.Key;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.NamedTextColor;
import net.kyori.adventure.text.format.TextDecoration;
import net.kyori.adventure.text.minimessage.MiniMessage;
import net.kyori.adventure.text.minimessage.tag.resolver.Placeholder;
import net.kyori.adventure.text.minimessage.tag.resolver.TagResolver;
import net.kyori.adventure.text.minimessage.translation.Argument;
import net.kyori.adventure.translation.GlobalTranslator;
import net.kyori.adventure.util.TriState;
import org.bukkit.Color;
import org.bukkit.Material;
import org.bukkit.NamespacedKey;
import org.bukkit.enchantments.Enchantment;
import org.bukkit.inventory.ItemRarity;
import org.bukkit.inventory.ItemStack;
import org.jspecify.annotations.NonNull;
import org.jspecify.annotations.Nullable;

import java.util.Collection;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Objects;
import java.util.UUID;
import java.util.stream.Stream;

public class BukkitRecipeResult implements RecipeResult<ItemStack> {

    public static final @NonNull RecipeResult<ItemStack> GENERIC = new Builder()
            .lore(List.of())
            .name("Generic")
            .recipeEffects(RecipeEffectsImpl.GENERIC)
            .build();
    private final boolean glint;
    private final BrewCustomModelData customModelData;
    private final @Nullable NamespacedKey itemModel;
    private final @Nullable UncheckedIngredientImpl customId;

    private final String name;
    private final List<String> lore;

    private final RecipeEffectsImpl recipeEffects;
    private final Color color;
    private final boolean appendBrewInfoLore;

    private final @Nullable Float consumeSeconds;
    private final @Nullable BrewConsumeAnimation consumeAnimation;
    private final Tri<NamespacedKey> consumeSound;
    private final TriState consumeParticles;

    private final TriState canSprint;
    private final @Nullable Float speedMultiplier;
    private final TriState interactVibrations;

    private final BrewRarity rarity;
    private final @Nullable NamespacedKey tooltipStyle;

    private final @Nullable Float cooldownSeconds;
    private final @Nullable NamespacedKey cooldownGroup;

    private final @Nullable String customData;

    private BukkitRecipeResult(Builder builder) {
        this.glint = builder.glint;
        this.customModelData = builder.customModelData;
        this.itemModel = builder.itemModel;
        this.recipeEffects = builder.recipeEffects;
        this.name = builder.name;
        this.lore = builder.lore;
        this.color = builder.color;
        this.appendBrewInfoLore = builder.appendBrewInfoLore;
        this.customId = builder.customId == null ? null : new UncheckedIngredientImpl(builder.customId);
        this.consumeSeconds = builder.consumeSeconds;
        this.consumeAnimation = builder.consumeAnimation;
        this.consumeSound = builder.consumeSound;
        this.consumeParticles = builder.consumeParticles;
        this.canSprint = builder.canSprint;
        this.speedMultiplier = builder.speedMultiplier;
        this.interactVibrations = builder.interactVibrations;
        this.rarity = builder.rarity;
        this.tooltipStyle = builder.tooltipStyle;
        this.cooldownSeconds = builder.cooldownSeconds;
        this.cooldownGroup = builder.cooldownGroup;
        this.customData = builder.customData;
    }

    @Override
    public ItemStack newBrewItem(@NonNull BrewScore score, @NonNull Brew brew, Brew.@NonNull State state) {
        ItemStack itemStack = newLorelessItem();
        applyLore(itemStack, score, brew, state);
        return itemStack;
    }

    @Override
    public ItemStack newLorelessItem() {
        if (itemOutputOverride() != null) {
            ItemStack itemStack = itemOutputOverride().retrieve()
                    .flatMap(BukkitIngredientManager.INSTANCE::toItem)
                    .orElse(null);

            if (itemStack != null) {
                applyData(itemStack);
                return itemStack;
            }
            Logger.logErr("Invalid or uninitialized customId for recipe: " + name());
        }
        ItemStack itemStack = new ItemStack(Material.POTION);
        applyData(itemStack);
        return itemStack;
    }

    @Override
    public RecipeEffects effects() {
        return recipeEffects();
    }

    @Override
    public java.awt.Color brewColor() {
        return new java.awt.Color(color.asRGB());
    }

    @Override
    public Component displayName() {
        return MiniMessage.miniMessage().deserialize(name());
    }

    @Override
    public String name() {
        return name;
    }

    @Override
    public List<Component> staticLore() {
        return lore().stream()
                .map(MiniMessage.miniMessage()::deserialize)
                .toList();
    }

    @Override
    public List<String> lore() {
        return lore;
    }

    private void applyData(ItemStack itemStack) {
        BrewAdapterAccess.hideTooltips(itemStack);
        itemStack.setData(DataComponentTypes.CUSTOM_NAME, MessageUtil.miniMessage(name())
                .decoration(TextDecoration.ITALIC, false)
                .colorIfAbsent(NamedTextColor.WHITE)
        );
        if (glint()) {
            itemStack.setData(DataComponentTypes.ENCHANTMENTS, ItemEnchantments.itemEnchantments().add(Enchantment.MENDING, 1));
        }
        if (customModelData != null) {
            itemStack.setData(DataComponentTypes.CUSTOM_MODEL_DATA, CustomModelData.customModelData()
                    .addFloats(customModelData.floats())
                    .addFlags(customModelData.flags())
                    .addStrings(customModelData.strings())
                    .addColors(customModelData.colors().stream()
                            .map(color -> Color.fromRGB(color.getRGB() & 0xFFFFFF))
                            .toList()
                    )
                    .build()
            );
        }
        if (itemModel() != null) {
            itemStack.setData(DataComponentTypes.ITEM_MODEL, itemModel());
        }
        applyConsumable(itemStack);
        applyUseEffects(itemStack);
        switch (rarity) {
            case UNCOMMON -> itemStack.setData(DataComponentTypes.RARITY, ItemRarity.UNCOMMON);
            case RARE -> itemStack.setData(DataComponentTypes.RARITY, ItemRarity.RARE);
            case EPIC -> itemStack.setData(DataComponentTypes.RARITY, ItemRarity.EPIC);
        }
        if (tooltipStyle != null) {
            itemStack.setData(DataComponentTypes.TOOLTIP_STYLE, tooltipStyle);
        }
        if (cooldownSeconds != null) {
            itemStack.setData(DataComponentTypes.USE_COOLDOWN, UseCooldown.useCooldown(cooldownSeconds).cooldownGroup(cooldownGroup).build());
        }
        if (customData != null) {
            DataComponentUtil.mergeCustomData(itemStack, customData);
        }
        recipeEffects().applyTo(itemStack);
        itemStack.setData(DataComponentTypes.POTION_CONTENTS, PotionContents.potionContents()
                .customColor(color)
        );
    }

    private void applyConsumable(ItemStack itemStack) {
        Consumable existing = itemStack.getData(DataComponentTypes.CONSUMABLE);
        Consumable.Builder builder = existing != null ? existing.toBuilder() : DataComponentUtil.defaultConsumable();
        if (consumeSeconds != null) {
            builder.consumeSeconds(consumeSeconds);
        }
        if (consumeAnimation != null) {
            builder.animation(DataComponentUtil.toItemUseAnimation(consumeAnimation));
        }
        switch (consumeSound) {
            case Tri.Value(NamespacedKey key) -> DataComponentUtil.withSound(builder, key);
            case Tri.Empty<?> ignored -> DataComponentUtil.withSound(builder, null);
            case Tri.Unset<?> ignored -> {}
        }
        if (consumeParticles != TriState.NOT_SET) {
            builder.hasConsumeParticles(consumeParticles.toBooleanOrElse(false));
        }
        Consumable consumable = builder.build();
        if (!consumable.equals(existing)) {
            itemStack.setData(DataComponentTypes.CONSUMABLE, consumable);
        }
    }

    private void applyUseEffects(ItemStack itemStack) {
        if (ClassUtil.exists("io.papermc.paper.datacomponent.item.UseEffects")) {
            UseEffects existing = itemStack.getData(DataComponentTypes.USE_EFFECTS);
            UseEffects.Builder builder = existing != null
                    ? UseEffects.useEffects()
                            .canSprint(existing.canSprint())
                            .speedMultiplier(existing.speedMultiplier())
                            .interactVibrations(existing.interactVibrations())
                    : UseEffects.useEffects();
            if (canSprint != TriState.NOT_SET) {
                builder.canSprint(canSprint.toBooleanOrElse(false));
            }
            if (speedMultiplier != null) {
                builder.speedMultiplier(speedMultiplier);
            }
            if (interactVibrations != TriState.NOT_SET) {
                builder.interactVibrations(interactVibrations.toBooleanOrElse(false));
            }
            UseEffects useEffects = builder.build();
            if (!useEffects.equals(existing)) {
                itemStack.setData(DataComponentTypes.USE_EFFECTS, useEffects);
            }
        }
    }

    private void applyLore(ItemStack itemStack, BrewScore score, Brew brew, Brew.State state) {
        Stream.Builder<Component> fullLoreBuilder = Stream.builder();
        TagResolver resolver = TagResolver.resolver(MessageUtil.recipeEffectsResolver(recipeEffects()), MessageUtil.brewScoreResolver(score));
        List<BrewingStep> completedSteps = brew.getCompletedSteps();
        for (BrewTooltipType tooltipType : Config.config().brewTooltipOrder()) {
            if (!appendBrewInfoLore() && BrewTooltipType.RECIPE_LORE != tooltipType) {
                continue;
            }
            switch (tooltipType) {
                case RECIPE_LORE -> lore().stream()
                        .map(line -> MessageUtil.miniMessage(line, MessageUtil.getScoreTagResolver(score)))
                        .forEach(fullLoreBuilder);
                case SCORE -> {
                    switch (state) {
                        case Brew.State.Brewing() ->
                                fullLoreBuilder.add(Component.translatable("tbp.brew.tooltip.quality-brewing", Argument.tagResolver(resolver)));
                        case Brew.State.Other() ->
                                fullLoreBuilder.add(Component.translatable("tbp.brew.tooltip.quality", Argument.tagResolver(resolver)));
                        case Brew.State.Seal(String ignored) ->
                                fullLoreBuilder.add(Component.translatable("tbp.brew.tooltip.quality-sealed", Argument.tagResolver(resolver)));
                    }
                }
                case MODIFIER -> applyDrunkenTooltips(state, fullLoreBuilder, resolver);
                case SEALED_TEXT -> {
                    if (state instanceof Brew.State.Seal(String message) && message != null) {
                        fullLoreBuilder.add(Component.translatable("tbp.brew.tooltip.volume", Argument.tagResolver(
                                TagResolver.resolver(resolver, Placeholder.parsed("volume", message)))
                        ));
                    }
                }
                case BREWERS -> applyBrewersTooltip(brew, fullLoreBuilder);
                case STEPS -> {
                    switch (state) {
                        case Brew.State.Brewing ignored -> {
                            MessageUtil.compileBrewInfo(completedSteps, score, false).forEach(fullLoreBuilder::add);
                        }
                        case Brew.State.Other ignored -> {
                            addLastStepLore(brew, fullLoreBuilder, score, state);
                        }
                        case Brew.State.Seal ignored -> {
                            addLastStepLore(brew, fullLoreBuilder, score, state);
                        }
                    }
                }
                case EMPTY_LINE -> fullLoreBuilder.add(Component.empty());
            }
        }
        itemStack.setData(DataComponentTypes.LORE, ItemLore.lore(
                fullLoreBuilder.build()
                        .map(component -> component.decorationIfAbsent(TextDecoration.ITALIC, TextDecoration.State.FALSE))
                        .map(component -> component.colorIfAbsent(NamedTextColor.GRAY))
                        .map(component -> GlobalTranslator.render(component, Config.config().language()))
                        .toList()
        ));
    }

    private void applyBrewersTooltip(Brew brew, Stream.Builder<Component> streamBuilder) {
        Collection<UUID> brewers = switch (Config.config().brewersDisplay()) {
            case NONE -> List.of();
            case FIRST_STEP -> brew.getCompletedSteps().stream().findFirst()
                    .map(BrewingStep::brewers)
                    .orElseGet(LinkedHashSet::new);
            case LEAD_BREWER -> brew.leadBrewer().stream().toList();
            case LAST_STEP -> brew.lastCompletedStep()
                    .brewers();
            case ALL -> brew.getBrewers();
        };
        if (!brewers.isEmpty()) {
            streamBuilder.add(
                    MessageUtil.translated("tbp.brew.tooltip.brewer",
                            Placeholder.component("brewers", brewers.stream()
                                    .map(BukkitMessageUtil::uuidToPlayerName)
                                    .collect(Component.toComponent()))
                    ));
        }
    }

    private void addLastStepLore(Brew brew, Stream.Builder<Component> streamBuilder, BrewScore score, Brew.State state) {
        int lastIndex = brew.getCompletedSteps().size() - 1;
        BrewingStep lastCompleted = brew.lastCompletedStep();
        streamBuilder.add(lastCompleted.infoDisplay(state,
                        MessageUtil.getBrewStepTagResolver(
                                lastCompleted,
                                score.getPartialScores(lastIndex),
                                score.brewDifficulty(),
                                BrewUtil.hasPreviousIngredientStep(brew.getCompletedSteps(), lastIndex))
                )
        );
    }

    private void applyDrunkenTooltips(Brew.State state, Stream.Builder<Component> streamBuilder, TagResolver resolver) {
        DrunkenModifierSection.modifiers().drunkenTooltips()
                .stream()
                .filter(modifierTooltip -> modifierTooltip.filter().evaluate(DrunkStateImpl.compileVariables(recipeEffects().getModifiers(), null, 0D)) > 0)
                .map(modifierTooltip -> modifierTooltip.getTooltip(state))
                .filter(Objects::nonNull)
                .map(miniMessage -> MessageUtil.miniMessage(miniMessage, resolver))
                .forEach(streamBuilder::add);
    }

    public String getName() {
        return this.name();
    }

    public Color getColor() {
        return this.color;
    }

    @Override
    public boolean glint() {
        return glint;
    }

    @Override
    public int customModelData() {
        return customModelData.legacyCustomModelData().orElse(-1);
    }

    @Override
    public @Nullable BrewCustomModelData customModelDataComponent() {
        return customModelData;
    }
    @Override
    public @Nullable Key itemModel() {
        return itemModel;
    }

    @Override
    public @Nullable UncheckedIngredient itemOutputOverride() {
        return customId;
    }

    @Override
    public @Nullable Float consumeSeconds() {
        return consumeSeconds;
    }

    @Override
    public @Nullable BrewConsumeAnimation consumeAnimation() {
        return consumeAnimation;
    }

    @Override
    public @Nullable Tri<? extends Key> consumeSound() {
        return consumeSound;
    }

    @Override
    public TriState consumeParticles() {
        return consumeParticles;
    }

    @Override
    public TriState canSprint() {
        return canSprint;
    }

    @Override
    public @Nullable Float speedMultiplier() {
        return speedMultiplier;
    }

    @Override
    public TriState interactVibrations() {
        return interactVibrations;
    }

    @Override
    public BrewRarity rarity() {
        return rarity;
    }

    @Override
    public @Nullable Key tooltipStyle() {
        return tooltipStyle;
    }

    @Override
    public @Nullable Float cooldownSeconds() {
        return cooldownSeconds;
    }

    @Override
    public @Nullable Key cooldownGroup() {
        return cooldownGroup;
    }

    @Override
    public @Nullable String customData() {
        return customData;
    }

    @Override
    public RecipeEffectsImpl recipeEffects() {
        return recipeEffects;
    }

    @Override
    public boolean appendBrewInfoLore() {
        return appendBrewInfoLore;
    }

    public static class Builder implements dev.jsinco.brewery.api.util.Builder<RecipeResult<ItemStack>> {

        private boolean glint;
        private @Nullable BrewCustomModelData customModelData;
        private @Nullable NamespacedKey itemModel;
        private @Nullable String name;
        private @Nullable List<String> lore;
        private RecipeEffectsImpl recipeEffects;
        private Color color = Color.BLUE;
        private boolean appendBrewInfoLore = true;
        private @Nullable BreweryKey customId;
        private @Nullable Float consumeSeconds;
        private @Nullable BrewConsumeAnimation consumeAnimation;
        private Tri<NamespacedKey> consumeSound = Tri.unset();
        private TriState consumeParticles = TriState.NOT_SET;
        private TriState canSprint = TriState.NOT_SET;
        private @Nullable Float speedMultiplier;
        private TriState interactVibrations = TriState.NOT_SET;
        private BrewRarity rarity = BrewRarity.COMMON;
        private @Nullable NamespacedKey tooltipStyle;
        private @Nullable Float cooldownSeconds;
        private @Nullable NamespacedKey cooldownGroup;
        private @Nullable String customData;

        public Builder glint(boolean glint) {
            this.glint = glint;
            return this;
        }

        public Builder customModelData(int customModelData) {
            this.customModelData = new BrewCustomModelData(customModelData);
            return this;
        }

        public Builder customModelData(BrewCustomModelData customModelDataComponent) {
            this.customModelData = customModelDataComponent;
            return this;
        }

        public Builder itemModel(@Nullable String itemModel) {
            if (itemModel != null) {
                NamespacedKey key = NamespacedKey.fromString(itemModel);
                if (key == null) {
                    throw new IllegalArgumentException("Illegal namespaced key");
                }
                this.itemModel = key;
            } else {
                this.itemModel = null;
            }
            return this;
        }

        public Builder recipeEffects(@NonNull RecipeEffectsImpl recipeEffects) {
            this.recipeEffects = Objects.requireNonNull(recipeEffects);
            return this;
        }

        public Builder color(@NonNull Color color) {
            this.color = color;
            return this;
        }

        public Builder appendBrewInfoLore(boolean appendBrewInfoLore) {
            this.appendBrewInfoLore = appendBrewInfoLore;
            return this;
        }

        public Builder customId(@Nullable String customId) {
            if (customId == null) {
                this.customId = null;
                return this;
            }
            BreweryKey namespacedKey = BreweryKey.parse(customId, "minecraft");
            List<String> ids = TheBrewingProject.getInstance().getIntegrationManager().retrieve(IntegrationTypes.ITEM)
                    .stream().map(ItemIntegration::getId)
                    .toList();
            if (ids.contains(namespacedKey.namespace()) || "minecraft".equals(namespacedKey.namespace())) {
                this.customId = namespacedKey;
                return this;
            }
            throw new IllegalArgumentException("Unknown key, can not identify namespace: " + namespacedKey);
        }

        public Builder consumeSeconds(@Nullable Float consumeSeconds) {
            if (consumeSeconds != null && consumeSeconds < 0.0f) {
                throw new IllegalArgumentException("Consume seconds must be non-negative but was " + consumeSeconds);
            }
            this.consumeSeconds = consumeSeconds;
            return this;
        }

        public Builder consumeAnimation(@Nullable BrewConsumeAnimation consumeAnimation) {
            this.consumeAnimation = consumeAnimation;
            return this;
        }

        public Builder consumeSound(@Nullable String consumeSound) {
            if (consumeSound == null) {
                this.consumeSound = Tri.unset();
                return this;
            }
            if (consumeSound.isEmpty() || "-".equals(consumeSound)) {
                this.consumeSound = Tri.empty();
                return this;
            }
            NamespacedKey soundKey = NamespacedKey.fromString(consumeSound);
            if (soundKey == null) {
                throw new IllegalArgumentException("Illegal namespaced key");
            }
            if (soundKey.equals(DataComponentUtil.EMPTY_SOUND_KEY)) {
                this.consumeSound = Tri.empty();
                return this;
            }
            this.consumeSound = Tri.value(soundKey);
            return this;
        }

        public Builder consumeParticles(TriState consumeParticles) {
            this.consumeParticles = consumeParticles;
            return this;
        }

        public Builder canSprint(TriState canSprint) {
            this.canSprint = canSprint;
            return this;
        }

        public Builder speedMultiplier(@Nullable Float speedMultiplier) {
            if (speedMultiplier != null && (speedMultiplier < 0.0f || 1.0f < speedMultiplier)) {
                throw new IllegalArgumentException("Speed multiplier must be between 0.0 and 1.0 but was " + speedMultiplier);
            }
            this.speedMultiplier = speedMultiplier;
            return this;
        }

        public Builder interactVibrations(TriState interactVibrations) {
            this.interactVibrations = interactVibrations;
            return this;
        }

        public Builder tooltipStyle(@Nullable String tooltipStyle) {
            if (tooltipStyle != null) {
                NamespacedKey key = NamespacedKey.fromString(tooltipStyle);
                if (key == null) {
                    throw new IllegalArgumentException("Illegal namespaced key");
                }
                this.tooltipStyle = key;
            } else {
                this.tooltipStyle = null;
            }
            return this;
        }

        public Builder rarity(BrewRarity rarity) {
            this.rarity = rarity;
            return this;
        }

        public Builder cooldownSeconds(@Nullable Float cooldownSeconds) {
            if (cooldownSeconds != null && cooldownSeconds < 0.0f) {
                throw new IllegalArgumentException("Cooldown seconds must be non-negative but was " + cooldownSeconds);
            }
            this.cooldownSeconds = cooldownSeconds;
            return this;
        }

        public Builder cooldownGroup(@Nullable String cooldownGroup) {
            if (cooldownGroup != null) {
                NamespacedKey key = NamespacedKey.fromString(cooldownGroup);
                if (key == null) {
                    throw new IllegalArgumentException("Illegal namespaced key");
                }
                this.cooldownGroup = key;
            } else {
                this.cooldownGroup = null;
            }
            return this;
        }

        public Builder customData(@Nullable String customData) {
            this.customData = customData;
            return this;
        }

        public BukkitRecipeResult build() {
            Objects.requireNonNull(name, "Names not initialized, a recipe has to have names");
            Objects.requireNonNull(recipeEffects, "Effects not initialized, a recipe has to have effects");
            if (lore == null) {
                lore = List.of();
            }
            return new BukkitRecipeResult(this);
        }

        public Builder name(String name) {
            this.name = name;
            return this;
        }

        public Builder lore(List<String> lore) {
            this.lore = lore;
            return this;
        }
    }
}
