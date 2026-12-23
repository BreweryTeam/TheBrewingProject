package dev.jsinco.brewery.configuration;

import dev.jsinco.brewery.configuration.serializers.*;
import eu.okaeri.configs.serdes.OkaeriSerdes;

public final class BrewerySerdes {
    private BrewerySerdes() {}

    public static final OkaeriSerdes SERDES = new OkaeriSerdesBuilder()
            .add(new BlockReplacementSerializer())
            .add(new KeySerializer())
            .add(new BreweryLocationSerializer())
            .add(new ComponentSerializer())
            .add(new ConditionSerializer())
            .add(new ConsumableSerializer())
            .add(new CustomEventSerializer())
            .add(new DrunkenModifierSerializer())
            .add(new EventProbabilitySerializer())
            .add(new EventRegistrySerializer())
            .add(new EventStepSerializer())
            .add(new FeaturePredicateSerializer())
            .add(new IntervalSerializer())
            .add(new LocaleSerializer())
            .add(new MinutesDurationSerializer())
            .add(new TicksDurationSerializer())
            .add(new ModifierDisplaySerializer())
            .add(new ModifierExpressionSerializer())
            .add(new ModifierTooltipSerializer())
            .add(new NamedDrunkEventSerializer())
            .add(new ParticleDefinitionSerializer())
            .add(new RangeDSerializer())
            .add(new RangeFSerializer())
            .add(new RangeISerializer())
            .add(new SecretKeySerializer())
            .add(new SoundDefinitionSerializer())
            .build();

}
