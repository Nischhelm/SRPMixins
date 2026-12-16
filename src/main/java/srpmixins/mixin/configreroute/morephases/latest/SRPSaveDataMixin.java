package srpmixins.mixin.configreroute.morephases.latest;

import com.dhanantry.scapeandrunparasites.world.SRPSaveData;
import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import fermiumbooter.annotations.MixinConfig;
import net.minecraft.world.World;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import srpmixins.Tags;
import srpmixins.config.ConfigHandler;
import srpmixins.config.folders.tweaks.MorePhasesConfig;
import srpmixins.network.PhaseWarningOverhaul;
import srpmixins.util.customphasemechanics.SRPSaveDataInterface;

import java.util.UUID;
import srpmixins.util.SRPVersions;

@SRPVersions(since = "1.10.5")
@Mixin(SRPSaveData.class)
@MixinConfig.ConfigToggle(file = Tags.MODID, category = MorePhasesConfig.DIR, defaultEnabled = false,
        name = MorePhasesConfig.ENABLE_MORE_PHASES
)
public abstract class SRPSaveDataMixin {
    @Shadow(remap = false) public abstract boolean setEvolutionPhase(int id, byte in, boolean override, World worldIn);
    @Shadow(remap = false) public abstract boolean setTotalKills(int id, int in, boolean plus, World worldIn, boolean canChangePhase, int srcId);

    @WrapMethod(method = "checkKills", remap = false)
    private boolean srpmixins_checkKills(int dimId, int currPoints, World worldIn, byte currPhase, Operation<Boolean> original){
        MorePhasesConfig morePhases = ConfigHandler.tweaks.phases.morePhases;

        //Phase up, possibly several phases at once
        if(currPhase >= -1 && currPhase < morePhases.maxEvolutionPhase && currPoints >= morePhases.get(currPhase+1).points) {
            byte newPhase = currPhase;
            while(newPhase < morePhases.maxEvolutionPhase && currPoints >= morePhases.get(newPhase+1).points) newPhase++;
            if(setEvolutionPhase(dimId, newPhase, false, worldIn))
                PhaseWarningOverhaul.alertOnePlayer(worldIn, srpmixins$getPlayerUUID(), morePhases.get(newPhase).warning, newPhase);
        }
        //Phase down
        else if(currPhase > 0 && currPhase <= morePhases.maxEvolutionPhase && currPoints < morePhases.get(currPhase).points) {
            if(setEvolutionPhase(dimId, (byte) (currPhase - 1), false, worldIn))
                PhaseWarningOverhaul.alertOnePlayer(worldIn, srpmixins$getPlayerUUID(), "Phase decreased", -7);
        }
        return true;
    }

    //Player phases only send the warnings to the player whose phase changed
    @Unique
    private UUID srpmixins$getPlayerUUID() {
        return ConfigHandler.tweaks.phases.custom.isEnabled() ? ((SRPSaveDataInterface) this).srpmixins$getUUID() : null;
    }

    @WrapMethod(method = "checkPhase", remap = false)
    private void srpmixins_checkPhase(int dimId, byte phase, World worldIn, Operation<Void> original) {
        //Source ids are only used for SRP's debug log
        if (phase == -1) this.setTotalKills(dimId, -10, false, worldIn, true, 4);
        else if(phase >= 0 && phase <= ConfigHandler.tweaks.phases.morePhases.maxEvolutionPhase)
            this.setTotalKills(dimId, ConfigHandler.tweaks.phases.morePhases.get(phase).points, false, worldIn, true, 5 + phase);
    }

    @WrapMethod(method = "getDelay", remap = false)
    private int srpmixins_getDelay(byte phase, Operation<Integer> original) {
        if(phase < 0 || phase > ConfigHandler.tweaks.phases.morePhases.maxEvolutionPhase) return 0;
        return ConfigHandler.tweaks.phases.morePhases.get(phase).delay;
    }
}
