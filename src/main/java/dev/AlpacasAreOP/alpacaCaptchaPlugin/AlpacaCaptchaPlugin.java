package dev.AlpacasAreOP.alpacaCaptchaPlugin;

import com.mojang.brigadier.Command;
import io.papermc.paper.command.brigadier.Commands;
import io.papermc.paper.command.brigadier.argument.ArgumentTypes;
import io.papermc.paper.command.brigadier.argument.resolvers.selector.PlayerSelectorArgumentResolver;
import io.papermc.paper.plugin.lifecycle.event.types.LifecycleEvents;
import org.bukkit.entity.Player;
import org.bukkit.plugin.java.JavaPlugin;

public final class AlpacaCaptchaPlugin extends JavaPlugin {

    @Override
    public void onEnable() {
        this.getLifecycleManager().registerEventHandler(LifecycleEvents.COMMANDS, event ->
            event.registrar().register(
                Commands.literal("captcha")
                    .then(Commands.argument("player", ArgumentTypes.player())
                        .executes(context -> {
                            final PlayerSelectorArgumentResolver resolver = context.getArgument("player", PlayerSelectorArgumentResolver.class);
                            final Player player = resolver.resolve(context.getSource()).getFirst();
                            return Command.SINGLE_SUCCESS;
                        })
                    )
                    .build()
            )
        );
    }

    @Override
    public void onDisable() {
        // Plugin shutdown logic
    }
}
