package srpmixins.util.customphasemechanics;

import net.minecraft.util.math.BlockPos;

import javax.annotation.Nullable;
import java.util.function.Supplier;

//Position for SRP code that reads the phase without knowing where, like the reinforcement chance
public class CustomPhaseContext {
    @Nullable private static BlockPos pos = null;

    public static <T> T at(BlockPos pos, Supplier<T> action) {
        BlockPos previous = CustomPhaseContext.pos;
        CustomPhaseContext.pos = pos;
        try {
            return action.get();
        } finally {
            CustomPhaseContext.pos = previous;
        }
    }

    @Nullable
    public static BlockPos getPos() {
        return pos;
    }
}
