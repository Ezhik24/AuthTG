package org.ezhik.authTG.security;

import org.bukkit.GameMode;
import org.bukkit.Location;
import org.bukkit.World;
import org.bukkit.block.Block;
import org.bukkit.entity.Player;

public final class GroundSafety {
    private GroundSafety() {
    }

    public static boolean moveToGroundIfNeeded(Player player) {
        if (player == null || !player.isOnline() || player.getAllowFlight()) return false;

        GameMode gameMode = player.getGameMode();
        if (gameMode != GameMode.SURVIVAL && gameMode != GameMode.ADVENTURE) return false;

        Location current = player.getLocation();
        World world = current.getWorld();
        if (world == null || hasSupportBelow(current)) return false;

        int blockX = current.getBlockX();
        int blockZ = current.getBlockZ();
        int startY = Math.min(current.getBlockY() - 1, world.getMaxHeight() - 1);

        for (int y = startY; y >= world.getMinHeight(); y--) {
            Block ground = world.getBlockAt(blockX, y, blockZ);
            if (!ground.getType().isSolid()) continue;

            Block feet = world.getBlockAt(blockX, y + 1, blockZ);
            Block head = world.getBlockAt(blockX, y + 2, blockZ);
            if (!feet.isPassable() || !head.isPassable()) continue;

            Location safe = new Location(world, current.getX(), y + 1.05, current.getZ(),
                    current.getYaw(), current.getPitch());
            player.setFallDistance(0.0F);
            return player.teleport(safe);
        }
        return false;
    }

    private static boolean hasSupportBelow(Location location) {
        return location.clone().subtract(0.0, 0.15, 0.0).getBlock().getType().isSolid();
    }
}
