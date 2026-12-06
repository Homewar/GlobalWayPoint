package org.lmnx.globalWayPoint;

import java.util.UUID;
import org.bukkit.Bukkit;
import org.bukkit.NamespacedKey;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerChangedWorldEvent;
import org.bukkit.event.player.PlayerQuitEvent;
import org.bukkit.plugin.ServicePriority;
import org.bukkit.plugin.java.JavaPlugin;
import org.lmnx.gwp.Commands;
import org.lmnx.gwp.GlobalWaypointService;
import org.lmnx.gwp.Server;
import org.lmnx.gwp.Wire;

public final class GlobalWayPoint extends JavaPlugin implements Listener {
    private Server backend;

    @Override public void onEnable() {
        backend = new Server(getDataFolder().toPath(), new Server.Platform() {
            @Override public void execute(Runnable task) {
                if (isEnabled()) Bukkit.getScheduler().runTask(GlobalWayPoint.this, task);
            }
            @Override public boolean validPosition(Wire.Draft draft) {
                var key = NamespacedKey.fromString(draft.world());
                var world = key == null ? null : Bukkit.getWorld(key);
                return world != null && draft.y() >= world.getMinHeight() && draft.y() < world.getMaxHeight()
                        && world.getWorldBorder().isInside(new org.bukkit.Location(world, draft.x() + .5, draft.y(), draft.z() + .5));
            }
            @Override public void warn(String message) { getLogger().warning(message); }
        });
        Bukkit.getServicesManager().register(GlobalWaypointService.class, backend, this, ServicePriority.Normal);
        var messenger = Bukkit.getMessenger();
        messenger.registerOutgoingPluginChannel(this, Wire.CHANNEL);
        messenger.registerIncomingPluginChannel(this, Wire.CHANNEL, (channel, player, bytes) -> {
            if (bytes.length > Wire.MAX_BYTES) return;
            if (Bukkit.isPrimaryThread()) backend.receive(peer(player), bytes);
            else {
                byte[] copy = bytes.clone();
                Bukkit.getScheduler().runTask(this, () -> backend.receive(peer(player), copy));
            }
        });
        Bukkit.getPluginManager().registerEvents(this, this);
        Bukkit.getScheduler().runTaskTimer(this, backend::refresh, 10, 10);
        Commands commands = new Commands(backend);
        var command = java.util.Objects.requireNonNull(getCommand("gwp"));
        command.setExecutor((sender, cmd, label, args) -> {
            var position = sender instanceof Player p ? p.getLocation() : null;
            commands.run(peer(sender), String.join(" ", args), position == null ? 0 : position.getBlockX(),
                    position == null ? 0 : position.getBlockY(), position == null ? 0 : position.getBlockZ(),
                    sender::sendPlainMessage);
            return true;
        });
        command.setTabCompleter((sender, cmd, label, args) -> {
            var suggestions = commands.suggest(peer(sender), String.join(" ", args));
            if (args.length <= 1) return suggestions;
            // Bukkit replaces only the final token. UUIDs remain usable for quoted names.
            return args.length == 2 ? suggestions : java.util.List.of();
        });
    }

    private Server.Peer peer(CommandSender sender) {
        UUID playerId = sender instanceof Player p ? p.getUniqueId() : null;
        return new Server.Peer() {
            private Player connected() { return playerId == null ? null : Bukkit.getPlayer(playerId); }
            @Override public UUID id() { return playerId == null ? Server.CONSOLE : playerId; }
            @Override public int rights() {
                var current = playerId == null ? sender : connected();
                if (current == null) return 0;
                int rights = 0;
                for (int i = 0; i < Wire.NODES.length; i++) {
                    if (current.hasPermission("globalwaypoint." + Wire.NODES[i])) rights |= 1 << i;
                }
                return rights;
            }
            @Override public String world() {
                var player = connected();
                return player == null ? null : player.getWorld().getKey().toString();
            }
            @Override public boolean available() {
                var player = connected();
                return player != null && player.isOnline() && player.getListeningPluginChannels().contains(Wire.CHANNEL);
            }
            @Override public void send(byte[] payload) {
                var player = connected();
                if (player != null) player.sendPluginMessage(GlobalWayPoint.this, Wire.CHANNEL, payload);
            }
        };
    }

    @EventHandler public void quit(PlayerQuitEvent event) { backend.disconnect(event.getPlayer().getUniqueId()); }
    @EventHandler public void changedWorld(PlayerChangedWorldEvent event) { backend.refresh(); }

    @Override public void onDisable() {
        Bukkit.getServicesManager().unregisterAll(this);
        if (backend != null) backend.close();
    }
}

