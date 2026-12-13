package srpmixins.util;

import com.dhanantry.scapeandrunparasites.world.SRPWorldData;
import net.minecraft.util.math.BlockPos;
import srpmixins.config.ConfigHandler;

import java.lang.invoke.MethodHandle;
import java.lang.invoke.MethodHandles;
import java.lang.reflect.Method;
import java.util.List;
import java.util.function.IntUnaryOperator;

public abstract class NodeCompassHelper {
    private static MethodHandle convertDayToAgeNodeLatest;

    /** SRP 1.10+ SRPWorldData.convertDayToAgeNode(int), which SRPMixins can't compile against. Only usable if {@link SRPVersion#isLegacy()} is false */
    public static int convertDayToAgeNodeLatest(SRPWorldData data, int nodeAge) {
        try {
            if (convertDayToAgeNodeLatest == null) {
                Method method = SRPWorldData.class.getDeclaredMethod("convertDayToAgeNode", int.class);
                method.setAccessible(true);
                convertDayToAgeNodeLatest = MethodHandles.lookup().unreflect(method);
            }
            return (int) convertDayToAgeNodeLatest.invokeExact(data, nodeAge);
        } catch (Throwable e) {
            throw new RuntimeException("SRPMixins: could not call SRPWorldData.convertDayToAgeNode(int)", e);
        }
    }

    /** Nearest node within the configured max distance of its stage, or null if there is none */
    public static BlockPos nearestNodeInRange(SRPWorldData data, BlockPos currentPos, IntUnaryOperator nodeAgeToStage) {
        List<Integer> x = data.getNodes("x");
        List<Integer> y = data.getNodes("y");
        List<Integer> z = data.getNodes("z");
        List<Integer> a = data.getNodes("a");

        double minDist = Integer.MAX_VALUE;
        BlockPos nearestNodePos = null;

        for(int i = 0; i < x.size(); i++) {
            BlockPos nodePos = new BlockPos(x.get(i), y.get(i), z.get(i));
            double currDist = Math.sqrt(nodePos.distanceSq(currentPos));
            int stage = nodeAgeToStage.applyAsInt(a.get(i));
            if(currDist <= ConfigHandler.tweaks.items.nodeCompassMaxDist[stage-1] && currDist < minDist) {
                minDist = currDist;
                nearestNodePos = nodePos;
            }
        }

        return nearestNodePos;
    }
}
