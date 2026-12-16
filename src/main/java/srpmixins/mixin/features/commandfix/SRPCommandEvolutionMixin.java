package srpmixins.mixin.features.commandfix;

import com.dhanantry.scapeandrunparasites.network.SRPCommandEvolution;
import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import com.llamalad7.mixinextras.sugar.Local;
import fermiumbooter.annotations.MixinConfig;
import net.minecraft.command.CommandBase;
import net.minecraft.command.ICommand;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Overwrite;
import org.spongepowered.asm.mixin.injection.At;

import java.util.List;
import srpmixins.Tags;
import srpmixins.config.folders.fixes.VariousFixes;
import srpmixins.util.SRPVersions;

// fixed in SRP 1.10.x
@SRPVersions(until = "1.10.0")
@Mixin(SRPCommandEvolution.class)
@MixinConfig.ConfigToggle(file = Tags.MODID, category = VariousFixes.DIR, defaultEnabled = true,
        name = VariousFixes.FIX_SRP_COMMAND_AUTOCOMPLETION
)
public abstract class SRPCommandEvolutionMixin implements ICommand {
    /**
     * @author Nischhelm
     * @reason incorrectly overridden
     */
    @Overwrite(remap = false)
    public int compareTo(ICommand arg0) {
        return this.getName().compareTo(arg0.getName());
    }

    @ModifyReturnValue(
            method = "getTabCompletions",
            at = @At(value = "RETURN")
    )
    public List<String> getTabCompletionsComplete(List<String> original, @Local(argsOnly = true) String[] args) {
        if (args.length == 1) return CommandBase.getListOfStringsMatchingLastWord(args, original);
        else return original;
    }
}
