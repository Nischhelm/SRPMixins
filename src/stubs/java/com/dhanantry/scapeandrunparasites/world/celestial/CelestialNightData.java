package com.dhanantry.scapeandrunparasites.world.celestial;

import net.minecraft.world.World;

import java.util.Set;

/** Compile-only stub of SRP 1.10+'s celestial night state, only the members SRPMixins uses */
public class CelestialNightData {
    public static CelestialNightData get(World world) {
        return null;
    }

    public DimState getOrCreate(int dim) {
        return null;
    }

    public static class DimState {
        public long nightIndex;
        public final Set<String> active = null;
        public final Set<String> forced = null;
    }
}
