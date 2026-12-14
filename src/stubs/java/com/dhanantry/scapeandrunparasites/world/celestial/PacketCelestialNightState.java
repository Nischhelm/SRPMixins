package com.dhanantry.scapeandrunparasites.world.celestial;

import io.netty.buffer.ByteBuf;
import net.minecraftforge.fml.common.network.simpleimpl.IMessage;

import java.util.Set;

/** Compile-only stub of SRP 1.10+'s celestial night sync packet, only the members SRPMixins uses */
public class PacketCelestialNightState implements IMessage {
    public PacketCelestialNightState(int dim, int phase, long nightIndex, Set<String> active, Set<String> forced) {
    }

    @Override
    public void fromBytes(ByteBuf buf) {
    }

    @Override
    public void toBytes(ByteBuf buf) {
    }
}
