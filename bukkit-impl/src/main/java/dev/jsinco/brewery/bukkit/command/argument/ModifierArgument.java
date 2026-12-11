package dev.jsinco.brewery.bukkit.command.argument;

import com.mojang.brigadier.arguments.ArgumentType;
import com.mojang.brigadier.arguments.StringArgumentType;
import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import com.mojang.brigadier.exceptions.DynamicCommandExceptionType;
import com.mojang.brigadier.suggestion.Suggestions;
import com.mojang.brigadier.suggestion.SuggestionsBuilder;
import dev.jsinco.brewery.api.effect.modifier.DrunkenModifier;
import dev.jsinco.brewery.api.effect.modifier.ModifierManager;
import dev.jsinco.brewery.bukkit.TheBrewingProject;
import dev.jsinco.brewery.bukkit.util.BukkitMessageUtil;
import io.papermc.paper.command.brigadier.argument.CustomArgumentType;
import net.kyori.adventure.text.minimessage.tag.resolver.Placeholder;
import org.apache.commons.lang3.ArrayUtils;
import org.jspecify.annotations.NullMarked;

import java.util.HashMap;
import java.util.HashSet;
import java.util.Iterator;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.concurrent.CompletableFuture;

@NullMarked
public class ModifierArgument implements CustomArgumentType.Converted<ModifierArgument.Output, String> {

    private static final DynamicCommandExceptionType MISSING_VALUE = new DynamicCommandExceptionType(value ->
            BukkitMessageUtil.toBrigadier("tbp.command.modifier-argument.missing-value", Placeholder.unparsed("modifier", value.toString()))
    );
    private static final DynamicCommandExceptionType NOT_A_NUMBER = new DynamicCommandExceptionType(value ->
            BukkitMessageUtil.toBrigadier("tbp.command.not-a-number", Placeholder.unparsed("number", value.toString()))
    );
    private static final DynamicCommandExceptionType NOT_MODIFIER = new DynamicCommandExceptionType(value ->
            BukkitMessageUtil.toBrigadier("tbp.command.modifier-argument.not-a-modifier", Placeholder.unparsed("modifier", value.toString()))
    );
    private static final DynamicCommandExceptionType REPEATING_MODIFIER = new DynamicCommandExceptionType(value ->
            BukkitMessageUtil.toBrigadier("tbp.command.modifier-argument.repeating-modifier", Placeholder.unparsed("modifier", value.toString()))
    );

    @Override
    public ModifierArgument.Output convert(String nativeType) throws CommandSyntaxException {
        ModifierManager manager = TheBrewingProject.getInstance()
                .getModifierManager();
        Iterator<String> iterator = List.of(nativeType.split(" "))
                .iterator();
        Map<DrunkenModifier, Double> output = new HashMap<>();
        while (iterator.hasNext()) {
            String modifierName = iterator.next();
            if (!iterator.hasNext()) {
                throw MISSING_VALUE.create(modifierName);
            }
            String valueString = iterator.next();
            double value;
            try {
                value = Double.parseDouble(valueString);
            } catch (IllegalArgumentException e) {
                throw NOT_A_NUMBER.create(valueString);
            }
            Optional<DrunkenModifier> modifierOptional = manager.getModifier(modifierName);
            if (modifierOptional.isEmpty()) {
                throw NOT_MODIFIER.create(modifierName);
            }
            if (output.containsKey(modifierOptional.get())) {
                throw REPEATING_MODIFIER.create(modifierName);
            }
            output.put(modifierOptional.get(), value);
        }
        return new Output(output);
    }

    @Override
    public ArgumentType<String> getNativeType() {
        return StringArgumentType.greedyString();
    }

    @Override
    public <S> CompletableFuture<Suggestions> listSuggestions(CommandContext<S> context, SuggestionsBuilder builder) {
        String[] split = builder.getRemaining().split(" ");
        if (builder.getRemaining().endsWith(" ")) {
            split = ArrayUtils.add(split, "");
        }
        String latest = split[split.length - 1];
        int offset = builder.getInput().lastIndexOf(" ") + 1;
        if (offset > 0) {
            builder = builder.createOffset(offset);
        }
        Set<String> taken = new HashSet<>();
        for (int i = 0; i < split.length - 1; i++) {
            if (i % 2 == 1) {
                continue;
            }
            taken.add(split[i].toLowerCase(Locale.ROOT));
        }
        if (split.length % 2 == 1) {
            TheBrewingProject.getInstance()
                    .getModifierManager()
                    .allModifiers()
                    .stream()
                    .map(DrunkenModifier::name)
                    .filter(name -> !taken.contains(name))
                    .filter(name -> name.toLowerCase(Locale.ROOT).contains(latest.toLowerCase(Locale.ROOT)))
                    .forEach(builder::suggest);
        } else if (latest.isBlank()) {
            builder.suggest(0);
            builder.suggest(25);
            builder.suggest(50);
            builder.suggest(75);
            builder.suggest(100);
        }
        return builder.buildFuture();
    }

    public record Output(Map<DrunkenModifier, Double> value) {

    }
}
