package dev.jsinco.brewery.bukkit.command;

import com.mojang.brigadier.arguments.DoubleArgumentType;
import com.mojang.brigadier.arguments.LongArgumentType;
import com.mojang.brigadier.builder.ArgumentBuilder;
import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import com.mojang.brigadier.exceptions.SimpleCommandExceptionType;
import dev.jsinco.brewery.api.effect.attribute.AttributeEffect;
import dev.jsinco.brewery.api.effect.attribute.AttributeEffectInstance;
import dev.jsinco.brewery.api.effect.attribute.AttributeModifierId;
import dev.jsinco.brewery.api.effect.attribute.AttributeModifierOperation;
import dev.jsinco.brewery.bukkit.TheBrewingProject;
import dev.jsinco.brewery.bukkit.command.argument.EnumArgument;
import dev.jsinco.brewery.bukkit.effect.attribute.AttributesManagerImpl;
import dev.jsinco.brewery.bukkit.util.BukkitMessageUtil;
import dev.jsinco.brewery.util.MessageUtil;
import io.papermc.paper.command.brigadier.CommandSourceStack;
import io.papermc.paper.command.brigadier.Commands;
import io.papermc.paper.command.brigadier.argument.ArgumentTypes;
import io.papermc.paper.command.brigadier.argument.resolvers.selector.PlayerSelectorArgumentResolver;
import io.papermc.paper.registry.RegistryKey;
import net.kyori.adventure.key.Key;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.JoinConfiguration;
import net.kyori.adventure.text.minimessage.tag.resolver.Placeholder;
import org.bukkit.NamespacedKey;
import org.bukkit.Registry;
import org.bukkit.attribute.Attribute;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;

import java.util.Comparator;
import java.util.List;
import java.util.Locale;

public class AttributeCommand {

    private static final SimpleCommandExceptionType ERROR_NOT_PLAYER = new SimpleCommandExceptionType(
            // "A player is required to run this command here"
            BukkitMessageUtil.toBrigadier("permissions.requires.player")
    );
    private static final int DEFAULT_DURATION = 30;

    public static ArgumentBuilder<CommandSourceStack, ?> command() {
        return Commands.literal("attribute")
                .then(getBranch())
                .then(giveBranch())
                .then(clearBranch());
    }

    private static ArgumentBuilder<CommandSourceStack, ?> getBranch() {
        return Commands.literal("get")
                .then(Commands.argument("player", ArgumentTypes.player())
                        .executes(context -> {
                            get(context, true);
                            return 1;
                        })
                )
                .executes(context -> {
                    get(context, false);
                    return 1;
                });
    }

    private static void get(
            CommandContext<CommandSourceStack> context,
            boolean suppliedPlayer
    ) throws CommandSyntaxException {
        Player player;
        if (suppliedPlayer) {
            PlayerSelectorArgumentResolver resolver = context.getArgument("player", PlayerSelectorArgumentResolver.class);
            player = resolver.resolve(context.getSource()).getFirst();
        } else {
            if (context.getSource().getExecutor() instanceof Player executor) {
                player = executor;
            } else {
                throw ERROR_NOT_PLAYER.create();
            }
        }

        CommandSender sender = context.getSource().getSender();
        MessageUtil.message(sender, "tbp.command.attribute.get.header",
                BukkitMessageUtil.getPlayerTagResolver(player)
        );
        List<AttributeEffect> effects = TheBrewingProject.getInstance().getAttributesManager().getActiveEffects(player);
        if (effects.isEmpty()) {
            sender.sendMessage(Component.translatable("tbp.command.attribute.get.none-active"));
        } else {
            effects.stream()
                    .sorted(Comparator.comparing(AttributeEffect::attributeKey))
                    .forEach(effect -> sender.sendMessage(display(effect)));
        }
    }

    private static ArgumentBuilder<CommandSourceStack, ?> giveBranch() {
        return Commands.literal("give")
                .then(Commands.argument("players", ArgumentTypes.player())
                        .then(Commands.argument("attribute", ArgumentTypes.resource(RegistryKey.ATTRIBUTE))
                                .then(Commands.argument("amount", DoubleArgumentType.doubleArg())
                                        .then(Commands.argument("duration", LongArgumentType.longArg(1))
                                                .then(Commands.argument("operation", new EnumArgument<>(AttributeModifierOperation.class))
                                                        .then(Commands.argument("id", ArgumentTypes.key())
                                                                .executes(context ->
                                                                        give(context, true, true, true))
                                                        )
                                                        .executes(context ->
                                                                give(context, true, true, false))
                                                )
                                                .executes(context ->
                                                        give(context, true, false, false))
                                        )
                                        .executes(context ->
                                                give(context, false, false, false))
                                )
                        )
                );
    }

    private static int give(
            CommandContext<CommandSourceStack> context,
            boolean suppliedDuration,
            boolean suppliedOperation,
            boolean suppliedId
    ) throws CommandSyntaxException {
        PlayerSelectorArgumentResolver resolver = context.getArgument("players", PlayerSelectorArgumentResolver.class);
        List<Player> players = resolver.resolve(context.getSource());

        Attribute attribute = context.getArgument("attribute", Attribute.class);

        double amount = context.getArgument("amount", Double.class);

        long duration = suppliedDuration
                ? context.getArgument("duration", Long.class)
                : DEFAULT_DURATION;

        AttributeModifierOperation operation = suppliedOperation
                ? context.getArgument("operation", AttributeModifierOperation.class)
                : AttributeModifierOperation.ADD_VALUE;

        Key id = suppliedId
                ? context.getArgument("id", Key.class)
                : defaultKey(attribute, operation);

        AttributesManagerImpl manager = TheBrewingProject.getInstance().getAttributesManager();
        AttributeEffect effect = new AttributeEffect(
                new AttributeModifierId(attribute.key(), id),
                operation,
                new AttributeEffectInstance(amount, duration * 20)
        );
        for (Player player : players) {
            manager.apply(player, effect);
        }

        CommandSender sender = context.getSource().getSender();
        if (players.size() == 1) {
            MessageUtil.message(sender, "tbp.command.attribute.give.single",
                    Placeholder.component("modifier", display(effect)),
                    BukkitMessageUtil.getPlayerTagResolver(players.getFirst())
            );
        } else {
            MessageUtil.message(sender, "tbp.command.attribute.give.multiple",
                    Placeholder.component("modifier", display(effect)),
                    Placeholder.unparsed("num_players", String.valueOf(players.size()))
            );
        }
        return players.size();
    }

    private static NamespacedKey defaultKey(Attribute attribute, AttributeModifierOperation operation) {
        return TheBrewingProject.key("attribute/" + attribute.key().namespace() +
                "/" + attribute.key().value()
                + "/" + operation.name().toLowerCase(Locale.ROOT));
    }

    private static ArgumentBuilder<CommandSourceStack, ?> clearBranch() {
        return Commands.literal("clear")
                .then(Commands.argument("players", ArgumentTypes.player())
                        .then(Commands.argument("attribute", ArgumentTypes.resource(RegistryKey.ATTRIBUTE))
                                .then(Commands.argument("id", ArgumentTypes.key())
                                        .executes(context ->
                                                clear(context, true, true, true))
                                )
                                .executes(context ->
                                        clear(context, true, true, false))
                        )
                        .executes(context ->
                                clear(context, true, false, false))
                )
                .executes(context ->
                        clear(context, false, false, false));
    }

    private static int clear(
            CommandContext<CommandSourceStack> context,
            boolean suppliedPlayers,
            boolean suppliedAttribute,
            boolean suppliedId
    ) throws CommandSyntaxException {
        List<Player> players;
        if (suppliedPlayers) {
            PlayerSelectorArgumentResolver resolver = context.getArgument("players", PlayerSelectorArgumentResolver.class);
            players = resolver.resolve(context.getSource());
        } else {
            if (context.getSource().getExecutor() instanceof Player executor) {
                players = List.of(executor);
            } else {
                throw ERROR_NOT_PLAYER.create();
            }
        }

        Attribute attribute = suppliedAttribute
                ? context.getArgument("attribute", Attribute.class)
                : null;

        Key id = suppliedId
                ? context.getArgument("id", Key.class)
                : null;

        if (attribute != null && id != null) {
            clearSpecific(context, players, attribute, id);
        } else if (attribute != null) {
            clearAttribute(context, players, attribute);
        } else {
            clearEverything(context, players);
        }
        return players.size();
    }

    private static void clearSpecific(CommandContext<CommandSourceStack> context, List<Player> players, Attribute attribute, Key id) {
        CommandSender sender = context.getSource().getSender();
        AttributesManagerImpl manager = TheBrewingProject.getInstance().getAttributesManager();
        for (Player player : players) {
            manager.remove(player, new AttributeModifierId(attribute.key(), id));
        }
        if (players.size() == 1) {
            MessageUtil.message(sender, "tbp.command.attribute.clear.specific.success.single",
                    Placeholder.unparsed("id", id.asString()),
                    BukkitMessageUtil.getPlayerTagResolver(players.getFirst())
            );
        } else {
            MessageUtil.message(sender, "tbp.command.attribute.clear.specific.success.multiple",
                    Placeholder.unparsed("id", id.asString()),
                    Placeholder.unparsed("num_players", String.valueOf(players.size()))
            );
        }
    }

    private static void clearAttribute(CommandContext<CommandSourceStack> context, List<Player> players, Attribute attribute) {
        CommandSender sender = context.getSource().getSender();
        AttributesManagerImpl manager = TheBrewingProject.getInstance().getAttributesManager();
        for (Player player : players) {
            manager.removeAll(player, attribute.key());
        }
        if (players.size() == 1) {
            MessageUtil.message(sender, "tbp.command.attribute.clear.attribute.single",
                    Placeholder.component("attribute", attributeTypeDisplayName(attribute)),
                    BukkitMessageUtil.getPlayerTagResolver(players.getFirst())
            );
        } else {
            MessageUtil.message(sender, "tbp.command.attribute.clear.attribute.multiple",
                    Placeholder.component("attribute", attributeTypeDisplayName(attribute)),
                    Placeholder.unparsed("num_players", String.valueOf(players.size()))
            );
        }
    }

    private static void clearEverything(CommandContext<CommandSourceStack> context, List<Player> players) {
        CommandSender sender = context.getSource().getSender();
        AttributesManagerImpl manager = TheBrewingProject.getInstance().getAttributesManager();
        for (Player player : players) {
            manager.clear(player);
        }
        if (players.size() == 1) {
            MessageUtil.message(sender, "tbp.command.attribute.clear.everything.single",
                    BukkitMessageUtil.getPlayerTagResolver(players.getFirst())
            );
        } else {
            MessageUtil.message(sender, "tbp.command.attribute.clear.everything.multiple",
                    Placeholder.unparsed("num_players", String.valueOf(players.size()))
            );
        }
    }

    private static Component display(AttributeEffect effect) {
        return Component.join(JoinConfiguration.spaces(),
                Component.text(effect.modifierKey().asString()),
                attributeTypeDisplayName(effect.attributeKey()),
                display(effect.operation(), effect.instance())
        );
    }

    private static Component display(AttributeModifierOperation operation, AttributeEffectInstance instance) {
        String value = switch (operation) {
            case ADD_VALUE -> String.format("%+f", instance.amount());
            case ADD_MULTIPLIED_BASE -> String.format("%+f%%", instance.amount() / 100.0);
            case ADD_MULTIPLIED_TOTAL -> String.format("×%f", instance.amount() + 1.0);
        };
        Component displayed = Component.text(String.format("%s %dt", value, instance.duration()));
        if (instance.hidden() != null) {
            return displayed.append(Component.text(", ")).append(display(operation, instance.hidden()));
        }
        return displayed;
    }

    private static Component attributeTypeDisplayName(Attribute attribute) {
        return attributeTypeDisplayName(attribute.key());
    }

    private static Component attributeTypeDisplayName(Key attributeKey) {
        Attribute attribute = Registry.ATTRIBUTE.get(attributeKey);
        return attribute != null
                ? Component.translatable(attribute.translationKey())
                : Component.text(attributeKey.asString());
    }
}
