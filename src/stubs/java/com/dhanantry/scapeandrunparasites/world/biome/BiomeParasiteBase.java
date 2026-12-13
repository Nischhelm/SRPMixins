package com.dhanantry.scapeandrunparasites.world.biome;

import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;
import net.minecraft.world.biome.Biome;

import java.util.Random;

/** Compile-only stub of SRP 1.10+'s parasite biome base class, only the members SRPMixins uses */
public abstract class BiomeParasiteBase extends Biome {
    public BiomeParasiteBase(BiomeProperties properties) {
        super(properties);
    }

    public void setBlocks() {}

    public abstract float getRedValue();
    public abstract float getGreenValue();
    public abstract float getBlueValue();

    public abstract String[] getBlockList();
    public abstract String getDirt();
    public abstract String getGravel();
    public abstract String getSand();
    public abstract String getLog();
    public abstract String getStone();
    public abstract String getCobblestone();
    public abstract String getSandstone();
    public abstract String getLeaves();
    public abstract String getLeavesG();
    public abstract String getPlank();
    public abstract String getBush();

    public abstract void spawnGenFeatureParasite(World worldIn, BlockPos pos, Random rand);
    public abstract void spawnGenRoofParasite(World worldIn, BlockPos pos, Random rand);
}
