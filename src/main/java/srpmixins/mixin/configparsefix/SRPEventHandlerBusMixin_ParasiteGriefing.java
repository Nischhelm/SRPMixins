package srpmixins.mixin.configparsefix;

import com.dhanantry.scapeandrunparasites.util.config.SRPConfig;
import com.dhanantry.scapeandrunparasites.util.handlers.SRPEventHandlerBus;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.llamalad7.mixinextras.sugar.Local;
import fermiumbooter.annotations.MixinConfig;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;
import scala.tools.asm.Opcodes;
import srpmixins.Tags;
import srpmixins.config.folders.fixes.ConfigFixes;
import srpmixins.util.configparse.Triple;

import java.util.HashMap;
import java.util.Map;
import srpmixins.util.SRPVersions;

@SRPVersions(until = "1.10.0")
@Mixin(SRPEventHandlerBus.class)
@MixinConfig.ConfigToggle(file = Tags.MODID, category = ConfigFixes.DIR, defaultEnabled = true,
        name = ConfigFixes.FIX_CONFIG_LIST_PARSING
)
public abstract class SRPEventHandlerBusMixin_ParasiteGriefing {
    @Unique private static Map<String, Triple<Float, Integer, Integer>> srpmixins$mobGriefTasks = null;
    @Unique private static final String[] srpmixins$emptyList_Grief = {"","","",""};
    @Unique
    private static Triple<Float, Integer, Integer> srpmixins$getGriefingProperties(String itemName){
        if(srpmixins$mobGriefTasks == null){
            srpmixins$mobGriefTasks = new HashMap<>();
            for (String s : SRPConfig.parasiteGriefing){
                String[] split = s.split(";");
                if(split.length < 4) {
                    Tags.LOGGER.warn("SRPMixins unable to parse SRP mob griefing list entry, expected pattern: modid:mobname; hardness; cooldown; range, provided was: {}", s);
                    continue;
                }
                try {
                    String mob = split[0].trim();
                    float hardness = Float.parseFloat(split[1].trim());
                    int cooldown = Integer.parseInt(split[2].trim());
                    int range = Integer.parseInt(split[3].trim());
                    srpmixins$mobGriefTasks.put(mob, new Triple<>(hardness, cooldown, range));
                } catch (Exception e) {
                    Tags.LOGGER.warn("SRPMixins unable to parse SRP mob griefing list entry, expected numbers after the first semicolon, provided was: {}", s);
                }
            }
        }

        return srpmixins$mobGriefTasks.getOrDefault(itemName, null);
    }

    @Redirect(
            method = "setNewParasiteTask",
            at = @At(value = "FIELD", target = "Lcom/dhanantry/scapeandrunparasites/util/config/SRPConfig;parasiteGriefing:[Ljava/lang/String;", opcode = Opcodes.ARRAYLENGTH, args = "array=length"),
            remap = false
    )
    private int srpmixins_onlyLoopOnce(String[] array){
        return Math.min(array.length, 1);
    }

    @WrapOperation(
            method = "setNewParasiteTask",
            at = @At(value = "INVOKE", target = "Ljava/lang/String;split(Ljava/lang/String;)[Ljava/lang/String;"),
            remap = false
    )
    private String[] srpmixins_dontSplit(String instance, String regex, Operation<String[]> original, @Local(argsOnly = true) String mobName){
        if(srpmixins$getGriefingProperties(mobName) != null)
            return new String[]{mobName,"","",""};
        else
            return srpmixins$emptyList_Grief;
    }

    @WrapOperation(
            method = "setNewParasiteTask",
            at = @At(value = "INVOKE", target = "Ljava/lang/Float;parseFloat(Ljava/lang/String;)F"),
            remap = false
    )
    private float srpmixins_dontParseHardness(String s, Operation<Float> original, @Local(argsOnly = true) String mobName){
        return srpmixins$getGriefingProperties(mobName).getLeft();
    }

    @WrapOperation(
            method = "setNewParasiteTask",
            at = @At(value = "INVOKE", target = "Ljava/lang/Integer;parseInt(Ljava/lang/String;)I", ordinal = 0),
            remap = false
    )
    private int srpmixins_dontParseRange_1(String s, Operation<Integer> original, @Local(argsOnly = true) String mobName){
        return srpmixins$getGriefingProperties(mobName).getRight();
    }

    @WrapOperation(
            method = "setNewParasiteTask",
            at = @At(value = "INVOKE", target = "Ljava/lang/Integer;parseInt(Ljava/lang/String;)I", ordinal = 1),
            remap = false
    )
    private int srpmixins_dontParseRange_2(String s, Operation<Integer> original, @Local(argsOnly = true) String mobName){
        return srpmixins$getGriefingProperties(mobName).getRight();
    }

    @WrapOperation(
            method = "setNewParasiteTask",
            at = @At(value = "INVOKE", target = "Ljava/lang/Integer;parseInt(Ljava/lang/String;)I", ordinal = 2),
            remap = false
    )
    private int srpmixins_dontParseCooldown(String s, Operation<Integer> original, @Local(argsOnly = true) String mobName){
        return srpmixins$getGriefingProperties(mobName).getMiddle();
    }
}
