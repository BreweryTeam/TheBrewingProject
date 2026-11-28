package dev.jsinco.brewery.api.recipe.component;

public enum BrewConsumeAnimation {
    NONE,
    EAT,
    DRINK,
    BLOCK,
    BOW,
    /** Is an alias for {@link #SPEAR} before 1.21.11 */
    TRIDENT,
    CROSSBOW,
    SPYGLASS,
    TOOT_HORN,
    BRUSH,
    BUNDLE,
    /** Uses the trident animation before 1.21.11 */
    SPEAR;
}
