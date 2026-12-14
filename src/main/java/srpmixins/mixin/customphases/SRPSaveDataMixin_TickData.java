package srpmixins.mixin.customphases;

import fermiumbooter.annotations.MixinConfig;
import srpmixins.Tags;
import srpmixins.config.folders.tweaks.CustomPhasesConfig;
import srpmixins.util.customphasemechanics.CustomPhaseModes;
import com.dhanantry.scapeandrunparasites.world.SRPSaveData;
import net.minecraft.nbt.NBTBase;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.nbt.NBTTagList;
import net.minecraft.world.World;
import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import srpmixins.util.IIsTicking;
import srpmixins.util.SupportsLatestSRP;

import java.util.HashMap;
import java.util.Map;

@SupportsLatestSRP
@Mixin(SRPSaveData.class)
@MixinConfig.ConfigToggle(file = Tags.MODID, category = CustomPhasesConfig.DIR, defaultEnabled = true,
        name = CustomPhasesConfig.TICK_COOLDOWNS_INDIVIDUALLY
)
public abstract class SRPSaveDataMixin_TickData implements IIsTicking {
    //This class overwrites the original cooldown handling (which was sketchy AF) to use a ticking down cooldown system instead
    //Also adds an inherent timer ticking up

    @Inject(method = "writeToNBT", at = @At("TAIL"))
    private void srpmixins_writeTick(NBTTagCompound compound, CallbackInfoReturnable<NBTTagCompound> cir){
        compound.setLong("srpmixins_tick", srpmixins$tickCount);

        NBTTagList list = new NBTTagList();
        for(Map.Entry<Integer, Integer> entry : srpmixins$cooldowns.entrySet()){
            NBTTagCompound nbt = new NBTTagCompound();
            nbt.setInteger("dimId", entry.getKey());
            nbt.setLong("cooldown", entry.getValue());
            list.appendTag(nbt);
        }
        compound.setTag("srpmixins_cooldowns", list);
    }

    @Inject(method = "readFromNBT", at = @At("TAIL"))
    private void srpmixins_readTick(NBTTagCompound compound, CallbackInfo ci){
        this.srpmixins$tickCount = compound.getLong("srpmixins_tick");

        if(compound.hasKey("srpmixins_cooldowns")) {
            NBTTagList list = compound.getTagList("srpmixins_cooldowns", 10);
            for (NBTBase nbt : list) {
                NBTTagCompound cmp = (NBTTagCompound) nbt;
                int dim = cmp.getInteger("dimId");
                int cooldown = cmp.getInteger("cooldown");
                srpmixins$cooldowns.put(dim, cooldown);
            }
        }
    }

    @WrapMethod(method = "getCooldown", remap = false)
    private int srpmixins_getCooldownTick(World worldIn, int dim, Operation<Integer> original){
        if(!CustomPhaseModes.playerPhases()) return original.call(worldIn, dim);
        return srpmixins$cooldowns.getOrDefault(dim, 0) / 20;
    }

    @Unique private long srpmixins$tickCount = 0;
    @Unique private final Map<Integer,Integer> srpmixins$cooldowns = new HashMap<>();

    @Override
    public long srpmixins$getTick() {
        return this.srpmixins$tickCount;
    }

    @Override
    public void srpmixins$setTick(long tick) {
        this.srpmixins$tickCount = tick;
    }

    @Override
    public int srpmixins$getCooldownTicks(int dim) {
        return this.srpmixins$cooldowns.getOrDefault(dim, 0);
    }

    @Override
    public void srpmixins$setCooldownTicks(int dim, int ticks) {
        this.srpmixins$cooldowns.put(dim, ticks);
    }

    @Override
    public void srpmixins$tick(int by) {
        this.srpmixins$tickCount += by; //Tick internal clock up

        for(Integer dim : this.srpmixins$cooldowns.keySet()) {
            int cooldown = this.srpmixins$cooldowns.get(dim);
            if(cooldown <= 0) continue;
            this.srpmixins$cooldowns.put(dim, Math.max(cooldown - by, 0)); //tick cooldowns down
        }
    }
}
