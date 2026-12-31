package dev.jsinco.brewery.api.effect.attribute;

/**
 * An operation an attribute modifier can perform.
 * Attributes are applied in enum order, then clamped to the attribute's minimum and maximum value.
 */
public enum AttributeModifierOperation {
    /**
     * Adds all of the modifiers' amounts to the base attribute.
     */
    ADD_VALUE("add_value"),
    /**
     * Multiplies the base attribute by (1 + sum of modifiers' amounts).
     */
    ADD_MULTIPLIED_BASE("add_multiplied_base"),
    /**
     * Multiplies the base attribute by (1 + modifiers' amount) for every modifier.
     */
    ADD_MULTIPLIED_TOTAL("add_multiplied_total");

    private final String name;

    AttributeModifierOperation(String name) {
        this.name = name;
    }

    public String getName() {
        return name;
    }
}