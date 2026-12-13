package srpmixins.util;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;

import java.util.Arrays;

public abstract class OperationUtil {
    /** Lets a handler for a newer SRP signature with extra trailing parameters reuse the handler for the older signature */
    public static <R> Operation<R> appendArgs(Operation<R> original, Object... extra) {
        return args -> {
            Object[] all = Arrays.copyOf(args, args.length + extra.length);
            System.arraycopy(extra, 0, all, args.length, extra.length);
            return original.call(all);
        };
    }
}
