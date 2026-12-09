package me.eccentric_nz.tardischunkgenerator.worldgen.whoniverse;

import org.bukkit.Location;

public record PlayableRegion(String id, int minChunkX, int maxChunkX, int minChunkZ, int maxChunkZ) {
    public double minBlockX() {
        return minChunkX * 16.0;
    }

    public double maxBlockX() {
        return (maxChunkX + 1) * 16.0;
    }

    public double minBlockZ() {
        return minChunkZ * 16.0;
    }

    public double maxBlockZ() {
        return (maxChunkZ + 1) * 16.0;
    }

    public double centerX() {
        return (minBlockX() + maxBlockX()) / 2.0;
    }

    public double centerZ() {
        return (minBlockZ() + maxBlockZ()) / 2.0;
    }

    public double size() {
        return maxBlockX() - minBlockX();
    } // Assumes square regions

    public boolean contains(Location loc) {
        return loc.getX() >= minBlockX() && loc.getX() <= maxBlockX()
                && loc.getZ() >= minBlockZ() && loc.getZ() <= maxBlockZ();
    }

    public boolean contains(int chunkX, int chunkZ) {
        return chunkX >= minChunkX && chunkX <= maxChunkX && chunkZ >= minChunkZ && chunkZ <= maxChunkZ;
    }

    public Location clamp(Location loc) {
        double x = Math.max(minBlockX() + 0.5, Math.min(maxBlockX() - 0.5, loc.getX()));
        double z = Math.max(minBlockZ() + 0.5, Math.min(maxBlockZ() - 0.5, loc.getZ()));
        Location clamped = loc.clone();
        clamped.setX(x);
        clamped.setZ(z);
        return clamped;
    }
}
