package srpmixins.mixin.customphases.latest;

import com.dhanantry.scapeandrunparasites.network.SRPCommandEvolution;
import com.dhanantry.scapeandrunparasites.util.config.SRPConfigSystems;
import com.dhanantry.scapeandrunparasites.world.SRPSaveData;
import com.dhanantry.scapeandrunparasites.world.dislodgement.DimDislodgements;
import com.dhanantry.scapeandrunparasites.world.dislodgement.DislodgementType;
import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import net.minecraft.world.World;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import srpmixins.util.SRPVersions;
import srpmixins.util.customphasemechanics.SRPSaveDataInterface;

//Dislodgements stay dimension wide, player, chunk and combined data take them from the dimension's data
@SRPVersions(since = "1.10.11")
@Mixin(SRPSaveData.class)
public abstract class SRPSaveDataMixin_Dislodgements {
    @Shadow(remap = false) public abstract DimDislodgements getDislodgements(int id);
    @Shadow(remap = false) public abstract boolean startDislodgement(int id, DislodgementType type, int value, int duration, World world, boolean start, int pointCost);
    @Shadow(remap = false) public abstract boolean setTotalKills(int dimId, int points, boolean plus, World world, boolean canChangePhase, int srcId);

    @WrapMethod(method = "getDislodgements", remap = false)
    private DimDislodgements srpmixins_forward_getDislodgements(int id, Operation<DimDislodgements> original) {
        SRPSaveData target = ((SRPSaveDataInterface) this).srpmixins$getForwardTarget();
        if(target == null) return original.call(id);
        else return ((SRPSaveDataMixin_Dislodgements) (Object) target).getDislodgements(id);
    }

    //Chunk and combined data pay for dislodgements with their own points, the dislodgement itself starts in the dimension wide data
    @WrapMethod(method = "startDislodgement", remap = false)
    private boolean srpmixins_forward_startDislodgement(int id, DislodgementType type, int value, int duration, World world, boolean start, int pointCost, Operation<Boolean> original) {
        SRPSaveDataInterface self = (SRPSaveDataInterface) this;
        SRPSaveData target = self.srpmixins$forwardsPlayerState() ? self.srpmixins$getForwardTarget() : null;
        if(target == null) return original.call(id, type, value, duration, world, start, pointCost);
        if(pointCost < 0) return false;

        SRPSaveData data = (SRPSaveData) (Object) this;
        boolean costsPoints = pointCost > 0 && SRPConfigSystems.useEvolution;
        if(costsPoints && data.getTotalKills(id) - pointCost < SRPCommandEvolution.getNeededPoints(data.getEvolutionPhase(id))) return false;
        if(!((SRPSaveDataMixin_Dislodgements) (Object) target).startDislodgement(id, type, value, duration, world, start, 0)) return false;
        //Source id 70+ is SRP's dislodgement cost, only used for SRP's debug log
        if(costsPoints) this.setTotalKills(id, -pointCost, true, world, false, 70);
        return true;
    }
}
