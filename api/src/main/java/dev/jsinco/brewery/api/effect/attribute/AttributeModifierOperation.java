package dev.jsinco.brewery.api.effect.attribute;

/**
 * An operation an attribute modifier can perform.
 * Attributes are applied in enum order, then clamped to the attribute's minimum and maximum value.
 */
public enum AttributeModifierOperation {
    /**
     * Adds all of the modifiers' amounts to the base attribute.
     */
    ADD_NUMBER("add_value"),
    /**
     * Multiplies the base attribute by (1 + sum of modifiers' amounts).
     */
    ADD_SCALAR("add_multiplied_base"),
    /**
     * Multiplies the base attribute by (1 + modifiers' amounts) for every modifier.
     */
    MULTIPLY_SCALAR_1("add_multiplied_total");

    private final String name;

    AttributeModifierOperation(String name) {
        this.name = name;
    }

    public String getName() {
        return name;
    }
}