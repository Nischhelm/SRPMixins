package srpmixins.mixin.extraphases;

import com.dhanantry.scapeandrunparasites.util.config.SRPConfig;
import com.dhanantry.scapeandrunparasites.world.SRPSaveData;
import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import com.llamalad7.mixinextras.sugar.Local;
import com.llamalad7.mixinextras.sugar.ref.LocalIntRef;
import fermiumbooter.annotations.MixinConfig;
import net.minecraft.nbt.NBTBase;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.nbt.NBTTagList;
import net.minecraft.world.World;
import net.minecraft.world.storage.WorldSavedData;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import srpmixins.Tags;
import srpmixins.config.ConfigHandler;
import srpmixins.config.SRPConfigProvider;
import srpmixins.config.folders.tweaks.PhasePointsConfig;
import srpmixins.rules.ruleset.MinMaxDayPerPhaseRuleSet;
import srpmixins.util.IIsTicking;
import srpmixins.util.OnlyLatestSRP;
import srpmixins.util.customphasemechanics.CustomPhaseModes;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.Map;

@OnlyLatestSRP
@Mixin(SRPSaveData.class)
@MixinConfig.ConfigToggle(file = Tags.MODID, category = PhasePointsConfig.DIR, defaultEnabled = false,
        name = PhasePointsConfig.MIN_MAX_DAYS_PER_PHASE_DIMENSION,
        condition = MixinConfig.Condition.NOT_EMPTY
)
public abstract class DaysPerPhaseLatest extends WorldSavedData {
    @Shadow(remap = false) private ArrayList<Integer> dimEPid;
    @Shadow(remap = false) private ArrayList<Byte> dimEPevolution;
    //Map<dimId, ticks>
    @Unique private final Map<Integer, Long> srpmixins$lastPhaseChangeTick = new HashMap<>();
    @Unique private final Map<Integer, Long> srpmixins$lastPhaseChangePlayerTick = new HashMap<>(); //for individual player tick, not world

    public DaysPerPhaseLatest(String name) {
        super(name);
    }

    @ModifyReturnValue(method = "writeToNBT", at = @At("TAIL"))
    private NBTTagCompound srpmixins_writeTicks(NBTTagCompound original){
        NBTTagList list = new NBTTagList();
        for(Map.Entry<Integer, Long> entry : srpmixins$lastPhaseChangeTick.entrySet()){
            NBTTagCompound nbt = new NBTTagCompound();
            nbt.setInteger("dimId", entry.getKey());
            nbt.setLong("ticks", entry.getValue());
            list.appendTag(nbt);
        }
        original.setTag("srpmixins_phaseTicks", list);

        if(srpmixins$usePlayerTicks()) {
            list = new NBTTagList();
            for(Map.Entry<Integer, Long> entry : srpmixins$lastPhaseChangePlayerTick.entrySet()){
                NBTTagCompound nbt = new NBTTagCompound();
                nbt.setInteger("dimId", entry.getKey());
                nbt.setLong("ticks", entry.getValue());
                list.appendTag(nbt);
            }
            original.setTag("srpmixins_phasePlayerTicks", list);
        }

        return original;
    }

    @Inject(method = "readFromNBT", at = @At("TAIL"))
    private void srpmixins_readTicks(NBTTagCompound compound, CallbackInfo ci){
        if(compound.hasKey("srpmixins_phaseTicks")) {
            NBTTagList list = compound.getTagList("srpmixins_phaseTicks", 10);
            for (NBTBase nbt : list) {
                NBTTagCompound cmp = (NBTTagCompound) nbt;
                srpmixins$lastPhaseChangeTick.put(cmp.getInteger("dimId"), cmp.getLong("ticks"));
            }
        }

        if(compound.hasKey("srpmixins_phasePlayerTicks")) {
            NBTTagList list = compound.getTagList("srpmixins_phasePlayerTicks", 10);
            for (NBTBase nbt : list) {
                NBTTagCompound cmp = (NBTTagCompound) nbt;
                srpmixins$lastPhaseChangePlayerTick.put(cmp.getInteger("dimId"), cmp.getLong("ticks"));
            }
        }
    }

    //SRP 1.10+ only changes phase in checkKills right after this, depending on the points
    @Inject(
            method = "setTotalKills(IIZLnet/minecraft/world/World;ZZI)Z",
            at = @At(value = "FIELD", target = "Lcom/dhanantry/scapeandrunparasites/util/config/SRPConfigSystems;phaseTenTotalPoints:I", ordinal = 0),
            remap = false
    )
    private void srpmixins_forceOrStopPhaseChange(
            int dimId, int addedPoints, boolean plus, World world, boolean canChangePhase, boolean isFromSleep, int srcID,
            CallbackInfoReturnable<Boolean> cir,
            @Local(name = "kills") LocalIntRef pointsRef
    ){
        if(!canChangePhase) return; //shouldn't happen with phase increases
        if(!plus) return; //not for force
        if(addedPoints < 0) return; //not for reduction
        if(world == null) return;
        if(MinMaxDayPerPhaseRuleSet.INSTANCE.hasNoRules()) return; //no rules set

        int idx = this.dimEPid.indexOf(dimId);
        if(idx == -1) return; //shouldn't happen
        byte currentPhase = this.dimEPevolution.get(idx);

        //No increase above max phase
        if(currentPhase >= SRPConfigProvider.getMaxPhase()) return;

        Map<String, Object> actualValues = new HashMap<>();
        actualValues.put("dim", dimId);
        actualValues.put("phase", currentPhase);

        int minDays = MinMaxDayPerPhaseRuleSet.INSTANCE.getTotalMin(actualValues);
        int maxDays = MinMaxDayPerPhaseRuleSet.INSTANCE.getTotalMax(actualValues);
        if(maxDays == 0 && minDays == Integer.MAX_VALUE) return; //no rule for the current situation

        long ticksElapsed = srpmixins$usePlayerTicks()
                ? ((IIsTicking) this).srpmixins$getTick() - srpmixins$lastPhaseChangePlayerTick.getOrDefault(dimId, 0L)
                : world.getWorldTime() - srpmixins$lastPhaseChangeTick.getOrDefault(dimId, 0L);
        int days = (int) (ticksElapsed / SRPConfig.dayTickValue);
        int newPoints = SRPConfigProvider.getPhaseMinPoints((byte) (currentPhase + 1));

        if (minDays != Integer.MAX_VALUE && days < minDays && pointsRef.get() >= newPoints) // below min days
            pointsRef.set(newPoints - 1); //Set points back to below limit
        else if (maxDays != 0 && days >= maxDays) // above max days
            pointsRef.set(newPoints + 1);
    }

    @Inject(
            method = "setEvolutionPhase",
            at = @At(value = "INVOKE", target = "Lcom/dhanantry/scapeandrunparasites/world/SRPSaveData;checkForUnlock(BILnet/minecraft/world/World;)V"),
            remap = false
    )
    private void srpmixins_resetDays(int id, byte in, boolean override, World worldIn, CallbackInfoReturnable<Boolean> cir){
        if(worldIn != null) srpmixins$lastPhaseChangeTick.put(id, worldIn.getWorldTime());
        if(srpmixins$usePlayerTicks()) srpmixins$lastPhaseChangePlayerTick.put(id, ((IIsTicking) this).srpmixins$getTick());
    }

    //IIsTicking comes from the custom phase mixins, which don't apply with SRP 1.10+ yet
    @Unique
    private boolean srpmixins$usePlayerTicks() {
        return CustomPhaseModes.playerPhases() && ConfigHandler.tweaks.phases.custom.individualTicks && (Object) this instanceof IIsTicking;
    }
}
