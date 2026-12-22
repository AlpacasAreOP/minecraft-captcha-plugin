package dev.AlpacasAreOP.alpacaCaptchaPlugin;

import com.mojang.brigadier.Command;
import dev.AlpacasAreOP.alpacaCaptchaPlugin.listeners.CaptchaListener;
import io.papermc.paper.command.brigadier.Commands;
import io.papermc.paper.command.brigadier.argument.ArgumentTypes;
import io.papermc.paper.command.brigadier.argument.resolvers.selector.PlayerSelectorArgumentResolver;
import io.papermc.paper.plugin.lifecycle.event.types.LifecycleEvents;
import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.MapMeta;
import org.bukkit.map.MapCanvas;
import org.bukkit.map.MapRenderer;
import org.bukkit.map.MapView;
import org.bukkit.plugin.java.JavaPlugin;

import java.awt.Color;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

public final class AlpacaCaptchaPlugin extends JavaPlugin {

    private final Map<UUID, Integer> captchaSlots = new HashMap<>();

    @Override
    public void onEnable() {
        this.getServer().getPluginManager().registerEvents(new CaptchaListener(this), this);
        this.getLifecycleManager().registerEventHandler(LifecycleEvents.COMMANDS, event ->
            event.registrar().register(
                Commands.literal("captcha")
                    .then(Commands.argument("player", ArgumentTypes.player())
                        .executes(context -> {
                            final PlayerSelectorArgumentResolver resolver = context.getArgument("player", PlayerSelectorArgumentResolver.class);
                            final Player player = resolver.resolve(context.getSource()).getFirst();
                            this.giveCaptchaMap(player);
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

    public boolean isCaptchaSlot(final UUID playerId, final int slot) {
        final Integer forcedSlot = this.captchaSlots.get(playerId);
        return forcedSlot != null && forcedSlot == slot;
    }

    public boolean hasCaptcha(final UUID playerId) {
        return this.captchaSlots.containsKey(playerId);
    }

    private void giveCaptchaMap(final Player player) {
        final ItemStack mapItem = ItemStack.of(Material.FILLED_MAP);
        final MapView mapView = Bukkit.createMap(player.getWorld());
        mapView.getRenderers().forEach(mapView::removeRenderer);
        mapView.addRenderer(new MapRenderer() {
            @Override
            public void render(final MapView view, final MapCanvas canvas, final Player rendererPlayer) {
                for (int x = 0; x < 128; x++) {
                    for (int y = 0; y < 128; y++) {
                        canvas.setPixelColor(x, y, Color.BLUE);
                    }
                }
            }
        });

        mapItem.editMeta(MapMeta.class, meta -> meta.setMapView(mapView));

        final int slot = player.getInventory().getHeldItemSlot();
        player.getInventory().setItemInMainHand(mapItem);
        player.getInventory().setHeldItemSlot(slot);
        this.captchaSlots.put(player.getUniqueId(), slot);
    }
}
