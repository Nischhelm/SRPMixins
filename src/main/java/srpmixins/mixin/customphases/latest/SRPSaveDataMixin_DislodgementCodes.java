package srpmixins.mixin.customphases.latest;

import com.dhanantry.scapeandrunparasites.network.SRPCommandEvolution;
import com.dhanantry.scapeandrunparasites.util.config.SRPConfigSystems;
import com.dhanantry.scapeandrunparasites.world.SRPSaveData;
import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import net.minecraft.world.World;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import srpmixins.util.SRPVersions;
import srpmixins.util.customphasemechanics.SRPSaveDataInterface;

//SRPSaveDataMixin_Dislodgements for SRP 1.10.9 and 1.10.10, which keep dislodgements as codes per position in the save data
@SRPVersions(since = "1.10.9", until = "1.10.11")
@Mixin(SRPSaveData.class)
public abstract class SRPSaveDataMixin_DislodgementCodes {
    @Shadow(remap = false) public abstract String getCurrentCodeU(int id);
    @Shadow(remap = false) public abstract String getCurrentCodeUD(int id);
    @Shadow(remap = false) public abstract int getCurrentCode(int id, int position);
    @Shadow(remap = false) public abstract int[] getDisloValues(int id);
    @Shadow(remap = false) public abstract int getCurrentCodeDuration(int id, int position);
    @Shadow(remap = false) public abstract boolean setCurrentCode(int id, int position, int code, int time, World world, boolean start, int pointCost);
    @Shadow(remap = false) public abstract boolean setTotalKills(int dimId, int points, boolean plus, World world, boolean canChangePhase, int srcId);

    @Unique
    private SRPSaveData srpmixins$codesTarget() {
        return ((SRPSaveDataInterface) this).srpmixins$getForwardTarget();
    }

    @WrapMethod(method = "getCurrentCodeU", remap = false)
    private String srpmixins_forward_getCurrentCodeU(int id, Operation<String> original) {
        SRPSaveData target = this.srpmixins$codesTarget();
        return target == null ? original.call(id) : ((SRPSaveDataMixin_DislodgementCodes) (Object) target).getCurrentCodeU(id);
    }

    @WrapMethod(method = "getCurrentCodeUD", remap = false)
    private String srpmixins_forward_getCurrentCodeUD(int id, Operation<String> original) {
        SRPSaveData target = this.srpmixins$codesTarget();
        return target == null ? original.call(id) : ((SRPSaveDataMixin_DislodgementCodes) (Object) target).getCurrentCodeUD(id);
    }

    @WrapMethod(method = "getCurrentCode", remap = false)
    private int srpmixins_forward_getCurrentCode(int id, int position, Operation<Integer> original) {
        SRPSaveData target = this.srpmixins$codesTarget();
        return target == null ? original.call(id, position) : ((SRPSaveDataMixin_DislodgementCodes) (Object) target).getCurrentCode(id, position);
    }

    @WrapMethod(method = "getDisloValues", remap = false)
    private int[] srpmixins_forward_getDisloValues(int id, Operation<int[]> original) {
        SRPSaveData target = this.srpmixins$codesTarget();
        return target == null ? original.call(id) : ((SRPSaveDataMixin_DislodgementCodes) (Object) target).getDisloValues(id);
    }

    @WrapMethod(method = "getCurrentCodeDuration", remap = false)
    private int srpmixins_forward_getCurrentCodeDuration(int id, int position, Operation<Integer> original) {
        SRPSaveData target = this.srpmixins$codesTarget();
        return target == null ? original.call(id, position) : ((SRPSaveDataMixin_DislodgementCodes) (Object) target).getCurrentCodeDuration(id, position);
    }

    //Player, chunk and combined data pay for dislodgements with their own points, the dislodgement itself starts in the dimension wide data
    @WrapMethod(method = "setCurrentCode", remap = false)
    private boolean srpmixins_forward_setCurrentCode(int id, int position, int code, int time, World world, boolean start, int pointCost, Operation<Boolean> original) {
        SRPSaveData target = this.srpmixins$codesTarget();
        if(target == null) return original.call(id, position, code, time, world, start, pointCost);
        if(pointCost < 0) return false;

        SRPSaveData data = (SRPSaveData) (Object) this;
        boolean costsPoints = pointCost > 0 && SRPConfigSystems.useEvolution;
        if(costsPoints && data.getTotalKills(id) - pointCost < SRPCommandEvolution.getNeededPoints(data.getEvolutionPhase(id))) return false;
        if(!((SRPSaveDataMixin_DislodgementCodes) (Object) target).setCurrentCode(id, position, code, time, world, start, 0)) return false;
        //Source id 70+ is SRP's dislodgement cost, only used for SRP's debug log
        if(costsPoints) this.setTotalKills(id, -pointCost, true, world, false, 70 + position);
        return true;
    }
}
