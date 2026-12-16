package srpmixins.mixin.configreroute.morephases.latest;

import com.dhanantry.scapeandrunparasites.util.config.SRPConfigSystems;
import com.dhanantry.scapeandrunparasites.world.SRPSaveData;
import com.dhanantry.scapeandrunparasites.world.SRPWorldData;
import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import fermiumbooter.annotations.MixinConfig;
import net.minecraft.world.World;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import srpmixins.Tags;
import srpmixins.config.folders.tweaks.MorePhasesConfig;
import srpmixins.config.providers.MorePhasesConfigProvider;
import srpmixins.util.SRPVersions;

@SRPVersions(since = "1.10.0")
@Mixin(SRPWorldData.class)
@MixinConfig.ConfigToggle(file = Tags.MODID, category = MorePhasesConfig.DIR, defaultEnabled = false,
        name = MorePhasesConfig.ENABLE_MORE_PHASES
)
public abstract class SRPWorldDataMixin {
    @Unique private static int srpmixins$phaseTenOriginCap = -1;

    @WrapMethod(method = "getOriginCap", remap = false)
    private int srpmixins_getOriginCap(World world, SRPSaveData data, Operation<Integer> original){
        if(!SRPConfigSystems.useEvolution) return original.call(world, data);
        int phase = data.getEvolutionPhase(world.provider.getDimension());
        //SRP's getOriginCap reads the phase from the data, so phase 10's cap comes from the config field directly
        return (int) MorePhasesConfigProvider.getLatestValue(phase, s -> s.originCap, p -> p < 10 ? original.call(world, data) : srpmixins$getPhaseTenOriginCap());
    }

    @WrapMethod(method = "getPhaseSize", remap = false)
    private static double srpmixins_getPhaseSize(int phase, Operation<Double> original){
        return MorePhasesConfigProvider.getLatestValue(phase, s -> s.originBonusSize, original::call);
    }

    @WrapMethod(method = "getPhaseHealth", remap = false)
    private static double srpmixins_getPhaseHealth(int phase, Operation<Double> original){
        return MorePhasesConfigProvider.getLatestValue(phase, s -> s.originBonusHealth, original::call);
    }

    @Unique
    private static int srpmixins$getPhaseTenOriginCap(){
        if(srpmixins$phaseTenOriginCap < 0) {
            try {
                srpmixins$phaseTenOriginCap = SRPConfigSystems.class.getField("phaseOriginTen").getInt(null);
            } catch (ReflectiveOperationException e) {
                srpmixins$phaseTenOriginCap = 0;
            }
        }
        return srpmixins$phaseTenOriginCap;
    }
}
