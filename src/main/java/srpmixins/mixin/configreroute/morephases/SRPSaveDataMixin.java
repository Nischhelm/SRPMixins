package srpmixins.mixin.configreroute.morephases;

import com.dhanantry.scapeandrunparasites.world.SRPSaveData;
import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import fermiumbooter.annotations.MixinConfig;
import net.minecraft.world.World;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import srpmixins.Tags;
import srpmixins.config.ConfigHandler;
import srpmixins.config.folders.tweaks.MorePhasesConfig;
import srpmixins.network.PhaseWarningOverhaul;
import srpmixins.util.customphasemechanics.SRPSaveDataInterface;

import java.util.UUID;
import srpmixins.util.SRPVersions;

@SRPVersions(until = "1.10.0")
@Mixin(SRPSaveData.class)
@MixinConfig.ConfigToggle(file = Tags.MODID, category = MorePhasesConfig.DIR, defaultEnabled = false,
        name = MorePhasesConfig.ENABLE_MORE_PHASES
)
public abstract class SRPSaveDataMixin {
    @Shadow(remap = false) public abstract byte getEvolutionPhase(int id);
    @Shadow(remap = false) public abstract boolean setEvolutionPhase(int id, byte in, boolean override, World worldIn, boolean canChangePhase);
    @Shadow(remap = false) public abstract boolean setTotalKills(int id, int in, boolean plus, World worldIn, boolean canChangePhase);

    @WrapMethod(method = "checkKills", remap = false)
    private boolean srpmixins_checkKills(int dimId, int currPoints, World worldIn, boolean canChangePhase, Operation<Boolean> original){
        byte currPhase = getEvolutionPhase(dimId);
        UUID playerUUID = ConfigHandler.tweaks.phases.custom.isEnabled() ? ((SRPSaveDataInterface) this).srpmixins$getUUID() : null;

        //Phase up
        if(currPhase >= -1 && currPhase < ConfigHandler.tweaks.phases.morePhases.maxEvolutionPhase && currPoints >= ConfigHandler.tweaks.phases.morePhases.get(currPhase+1).points) {
            if(setEvolutionPhase(dimId, (byte) (currPhase + 1), false, worldIn, canChangePhase)) { //will always be true if increasing
                PhaseWarningOverhaul.alertOnePlayer(worldIn, playerUUID, ConfigHandler.tweaks.phases.morePhases.get(currPhase+1).warning, currPhase+1);
                return false;
            }
        }
        //Phase down
        else if(currPhase > 0 && currPhase <= ConfigHandler.tweaks.phases.morePhases.maxEvolutionPhase && currPoints < ConfigHandler.tweaks.phases.morePhases.get(currPhase).points) {
            if(setEvolutionPhase(dimId, (byte) (currPhase - 1), false, worldIn, canChangePhase)) {
                PhaseWarningOverhaul.alertOnePlayer(worldIn, playerUUID, "Phase decreased", -7); //TODO: localise
                return true;
            }
        }
        return false;
    }

    @WrapMethod(method = "checkPhase", remap = false)
    private void srpmixins_checkPhase(int dimId, byte phase, World worldIn, Operation<Void> original) {
        if (phase == -1) this.setTotalKills(dimId, -10, false, worldIn, true);
        else if(phase >= 0 && phase <= ConfigHandler.tweaks.phases.morePhases.maxEvolutionPhase)
            this.setTotalKills(dimId, ConfigHandler.tweaks.phases.morePhases.get(phase).points, false, worldIn, true);
    }

    @WrapMethod(method = "getDelay", remap = false)
    private int srpmixins_getDelay(byte phase, Operation<Integer> original) {
        if(phase < 0 || phase > ConfigHandler.tweaks.phases.morePhases.maxEvolutionPhase) return 0;
        return ConfigHandler.tweaks.phases.morePhases.get(phase).delay;
    }
}
