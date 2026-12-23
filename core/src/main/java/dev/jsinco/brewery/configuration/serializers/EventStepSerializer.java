package dev.jsinco.brewery.configuration.serializers;

import com.google.common.base.Preconditions;
import dev.jsinco.brewery.api.effect.modifier.DrunkenModifier;
import dev.jsinco.brewery.api.event.EventStep;
import dev.jsinco.brewery.api.event.EventStepProperty;
import dev.jsinco.brewery.api.event.IntegrationEvent;
import dev.jsinco.brewery.api.event.NamedDrunkEvent;
import dev.jsinco.brewery.api.event.step.*;
import dev.jsinco.brewery.api.math.RangeD;
import dev.jsinco.brewery.api.math.RangeI;
import dev.jsinco.brewery.api.moment.Interval;
import dev.jsinco.brewery.api.moment.Moment;
import dev.jsinco.brewery.api.util.BreweryKey;
import dev.jsinco.brewery.api.util.BreweryRegistry;
import dev.jsinco.brewery.api.vector.BreweryLocation;
import dev.jsinco.brewery.configuration.DrunkenModifierSection;
import dev.jsinco.brewery.time.TimeUtil;
import eu.okaeri.configs.schema.GenericsDeclaration;
import eu.okaeri.configs.serdes.DeserializationData;
import eu.okaeri.configs.serdes.ObjectSerializer;
import eu.okaeri.configs.serdes.SerializationData;
import net.kyori.adventure.key.Key;
import org.jspecify.annotations.NonNull;

import java.util.HashMap;
import java.util.Locale;
import java.util.Map;
import java.util.stream.Collectors;

public class EventStepSerializer implements ObjectSerializer<EventStep> {
    @Override
    public boolean supports(@NonNull Class<?> type) {
        return EventStep.class.isAssignableFrom(type);
    }

    @Override
    public void serialize(@NonNull EventStep object, @NonNull SerializationData data, @NonNull GenericsDeclaration generics) {
        Map<String, Object> output = new HashMap<>();
        for (EventStepProperty property : object.properties()) {
            output.putAll(switch (property) {
                case ApplyPotionEffect applyPotionEffect -> Map.of(
                        "effect", applyPotionEffect.potionEffectName(),
                        "duration", applyPotionEffect.durationBounds().asString(),
                        "amplifier", applyPotionEffect.amplifierBounds().asString()
                );
                case ConditionalWaitStep conditionalWaitStep -> Map.of(
                        "wait-condition", conditionalWaitStep.condition()
                );
                case ConditionalStep conditionalStep -> Map.of(
                        "if-condition", conditionalStep.condition()
                );
                case ConsumeStep consumeStep -> Map.of(
                        "consume", consumeStep.modifiers().entrySet()
                                .stream()
                                .collect(Collectors.toMap(entry -> entry.getKey().name(), Map.Entry::getValue))
                );
                case CustomEventStep customEvent -> Map.of(
                        "event", customEvent.customEventKey().key()
                );
                case NamedDrunkEvent namedDrunkEvent -> Map.of(
                        "named-event", namedDrunkEvent.key().key()
                );
                case SendCommand sendCommand -> Map.of(
                        "as", sendCommand.senderType().toString().toLowerCase(Locale.ROOT),
                        "command", sendCommand.command()
                );
                case Teleport teleport -> Map.of(
                        "location", teleport.location()
                );
                case Damage damage -> Map.of(
                        "damage", damage.damage(),
                        "percent", damage.percent(),
                        "include-absorption", damage.includeAbsorption(),
                        "damage-type", damage.damageType()
                );
                case Heal heal -> Map.of(
                        "heal", heal.heal(),
                        "percent", heal.percent(),
                        "include-absorption", heal.includeAbsorption(),
                        "reason", heal.reason()
                );
                case SetHealth setHealth -> Map.of(
                        "set-health", setHealth.health(),
                        "percent", setHealth.percent(),
                        "include-absorption", setHealth.includeAbsorption()
                );
                case Oxygen oxygen -> Map.of(
                        "oxygen", oxygen.oxygen()
                );
                case SetOxygen setOxygen -> Map.of(
                        "set-oxygen", setOxygen.oxygen()
                );
                case IntegrationEvent integrationEvent -> Map.of("integration-event", integrationEvent);
                case WaitStep waitStep -> Map.of("wait-duration", TimeUtil.minimalString(waitStep.durationTicks()));
                default -> throw new IllegalArgumentException("Unsupported event step: " + property);
            });
        }
        data.setValue(output);
    }

    @Override
    public EventStep deserialize(@NonNull DeserializationData data, @NonNull GenericsDeclaration generics) {
        EventStep.Builder eventStepBuilder = new EventStep.Builder();
        // Backwards compatibility
        if (data.containsKey("type")) {
            NamedDrunkEvent namedDrunkEvent = BreweryRegistry.DRUNK_EVENT.get(BreweryKey.parse(data.get("type", String.class)));
            if (namedDrunkEvent != null) {
                eventStepBuilder.addProperty(namedDrunkEvent);
            }
        }
        if (data.containsKey("named-event")) {
            String string = data.get("named-event", String.class);
            NamedDrunkEvent namedDrunkEvent = BreweryRegistry.DRUNK_EVENT.get(BreweryKey.parse(string));
            Preconditions.checkArgument(namedDrunkEvent != null, "Unknown predefined drunk event: " + string);
            eventStepBuilder.addProperty(namedDrunkEvent);
        }
        if (data.containsKey("event")) {
            NamedDrunkEvent namedDrunkEvent = BreweryRegistry.DRUNK_EVENT.get(BreweryKey.parse(data.get("event", String.class)));
            eventStepBuilder.addProperty(namedDrunkEvent != null ? namedDrunkEvent : new CustomEventStep(BreweryKey.parse(data.get("event", String.class))));
        }
        if (data.containsKey("command")) {
            SendCommand.CommandSenderType senderType = data.get("as", SendCommand.CommandSenderType.class);
            String command = data.get("command", String.class);
            Preconditions.checkArgument(command != null, "Command can not be empty");
            eventStepBuilder.addProperty(new SendCommand(command, senderType == null ? SendCommand.CommandSenderType.SERVER : senderType));
        }
        Preconditions.checkArgument(!data.containsKey("condition") || !data.containsKey("wait-condition"), "Duplicate condition types 'condition' and 'wait-condition'");
        if (data.containsKey("condition")) {
            Condition condition = data.get("condition", Condition.class);
            Preconditions.checkArgument(condition != null, "Condition can not be empty");
            Preconditions.checkArgument(condition.getClass() != Condition.HasPermission.class, "Unimplemented wait condition: 'has-permission', use if-condition instead");
            Preconditions.checkArgument(condition.getClass() != Condition.NotCondition.class, "Unimplemented wait condition: 'not', use if-condition instead");
            Preconditions.checkArgument(condition.getClass() != Condition.ModifierAbove.class, "Unimplemented wait condition: 'modifier-above', use if-condition instead");
            eventStepBuilder.addProperty(new ConditionalWaitStep(condition));
        }
        if (data.containsKey("wait-condition")) {
            Condition condition = data.get("wait-condition", Condition.class);
            Preconditions.checkArgument(condition != null, "Condition can not be empty");
            Preconditions.checkArgument(condition.getClass() != Condition.HasPermission.class, "Unimplemented wait condition: has-permission, use if-condition instead");
            Preconditions.checkArgument(condition.getClass() != Condition.NotCondition.class, "Unimplemented wait condition: 'not', use if-condition instead");
            Preconditions.checkArgument(condition.getClass() != Condition.ModifierAbove.class, "Unimplemented wait condition: 'modifier-above', use if-condition instead");
            eventStepBuilder.addProperty(new ConditionalWaitStep(condition));
        }
        if (data.containsKey("if-condition")) {
            Condition condition = data.get("if-condition", Condition.class);
            Preconditions.checkArgument(condition != null, "Condition can not be empty");
            eventStepBuilder.addProperty(new ConditionalStep(condition));
        }
        if (data.containsKey("duration") && !data.containsKey("effect")) {
            String duration = data.get("duration", String.class);
            Preconditions.checkArgument(duration != null, "Duration can not be empty");
            eventStepBuilder.addProperty(new WaitStep((int) TimeUtil.parse(duration, TimeUtil.TimeUnit.SECONDS)));
        }
        if (data.containsKey("wait-duration")) {
            String duration = data.get("wait-duration", String.class);
            Preconditions.checkArgument(duration != null, "Duration can not be empty");
            eventStepBuilder.addProperty(new WaitStep((int) TimeUtil.parse(duration, TimeUtil.TimeUnit.SECONDS)));
        }
        if (data.containsKey("effect")) {
            String effect = data.get("effect", String.class);
            Interval amplifier = data.get("amplifier", Interval.class);
            Interval duration = data.get("duration", Interval.class);
            eventStepBuilder.addProperty(new ApplyPotionEffect(effect,
                    amplifier == null ? new Interval(1, 1) : amplifier,
                    duration == null ? new Interval(10 * Moment.SECOND, 10 * Moment.SECOND) : duration
            ));
        }
        if (data.containsKey("location")) {
            BreweryLocation.Uncompiled breweryLocation = data.get("location", BreweryLocation.Uncompiled.class);
            Preconditions.checkArgument(breweryLocation != null, "Location can not be empty");
            eventStepBuilder.addProperty(new Teleport(breweryLocation));
        }
        if (data.containsKey("damage")) {
            RangeD damage = data.get("damage", RangeD.class);
            boolean percent = data.getOr("percent", Boolean.class, false);
            boolean includeAbsorption = data.getOr("include-absorption", Boolean.class, true);
            Key damageType = data.getOr("damage-type", Key.class, Damage.DEFAULT_DAMAGE_TYPE);
            eventStepBuilder.addProperty(new Damage(damage, percent, includeAbsorption, damageType));
        }
        if (data.containsKey("heal")) {
            RangeD heal = data.get("heal", RangeD.class);
            boolean percent = data.getOr("percent", Boolean.class, false);
            boolean includeAbsorption = data.getOr("include-absorption", Boolean.class, true);
            Heal.Reason reason = data.getOr("reason", Heal.Reason.class, Heal.Reason.CUSTOM);
            eventStepBuilder.addProperty(new Heal(heal, percent, includeAbsorption, reason));
        }
        if (data.containsKey("set-health")) {
            RangeD health = data.get("set-health", RangeD.class);
            boolean percent = data.getOr("percent", Boolean.class, false);
            boolean includeAbsorption = data.getOr("include-absorption", Boolean.class, true);
            eventStepBuilder.addProperty(new SetHealth(health, percent, includeAbsorption));
        }
        if (data.containsKey("oxygen")) {
            RangeI oxygen = data.get("oxygen", RangeI.class);
            eventStepBuilder.addProperty(new Oxygen(oxygen));
        }
        if (data.containsKey("set-oxygen")) {
            RangeI oxygen = data.get("set-oxygen", RangeI.class);
            eventStepBuilder.addProperty(new SetOxygen(oxygen));
        }
        Map<DrunkenModifier, Double> modifiers;
        if (data.containsKey("consume")) {
            Map<String, Double> modifiersData = data.getAsMap("consume", String.class, Double.class);
            modifiers = DrunkenModifierSection.modifiers().drunkenModifiers()
                    .stream()
                    .filter(modifier -> modifiersData.containsKey(modifier.name()))
                    .collect(Collectors.toUnmodifiableMap(modifier -> modifier, modifier -> modifiersData.get(modifier.name())));
        } else {
            Map<String, Object> modifiersData = data.asMap();
            modifiers = DrunkenModifierSection.modifiers().drunkenModifiers()
                    .stream()
                    .filter(modifier -> modifiersData.containsKey(modifier.name()) && modifiersData.get(modifier.name()) instanceof Number)
                    .collect(Collectors.toUnmodifiableMap(modifier -> modifier, modifier -> data.get(modifier.name(), Double.class)));
        }
        if (!modifiers.isEmpty()) {
            eventStepBuilder.addProperty(new ConsumeStep(modifiers));
        }
        if (data.containsKey("integration-event")) {
            eventStepBuilder.addProperty(data.get("integration-event", IntegrationEvent.class));
        }
        EventStep eventStep = eventStepBuilder.build();
        if (eventStep.properties().isEmpty()) {
            throw new IllegalArgumentException("Unknown step type");
        }
        return eventStep;
    }
}
