package srpmixins.util.customphasemechanics;

import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.util.math.BlockPos;

import javax.annotation.Nullable;
import java.util.function.Supplier;

//Position or player for code that reads the phase without knowing where or for whom, like the reinforcement chance or OverLast's OverUtil
public class CustomPhaseContext {
    @Nullable private static BlockPos pos = null;
    @Nullable private static EntityPlayer player = null;

    public static <T> T at(BlockPos pos, Supplier<T> action) {
        BlockPos previous = CustomPhaseContext.pos;
        CustomPhaseContext.pos = pos;
        try {
            return action.get();
        } finally {
            CustomPhaseContext.pos = previous;
        }
    }

    //Only set on the server thread, the client thread would otherwise see the server's player
    public static <T> T forPlayer(@Nullable EntityPlayer player, Supplier<T> action) {
        if(player == null || player.world.isRemote) return action.get();
        EntityPlayer previous = CustomPhaseContext.player;
        CustomPhaseContext.player = player;
        try {
            return action.get();
        } finally {
            CustomPhaseContext.player = previous;
        }
    }

    @Nullable
    public static BlockPos getPos() {
        return pos;
    }

    @Nullable
    public static EntityPlayer getPlayer() {
        return player;
    }
}
