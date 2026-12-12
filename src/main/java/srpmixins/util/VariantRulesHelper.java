package srpmixins.util;

import com.dhanantry.scapeandrunparasites.entity.ai.misc.EntityParasiteBase;
import com.dhanantry.scapeandrunparasites.util.config.SRPConfig;
import com.dhanantry.scapeandrunparasites.util.config.SRPConfigSystems;
import com.dhanantry.scapeandrunparasites.world.SRPWorldData;
import net.minecraft.entity.IEntityLivingData;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import srpmixins.config.SRPConfigProvider;
import srpmixins.config.providers.SRPMobConfigProvider;
import srpmixins.rules.rule.VariantDisableRule;
import srpmixins.rules.ruleset.StatIncreaseRuleSet;
import srpmixins.rules.ruleset.VariantDisableRuleSet;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

//Shared by the VariantMixin classes, which replace the variant choice in onInitialSpawn of each parasite with variants
public class VariantRulesHelper {
    public static byte ignoreOriginalHandling(byte original){
        if(VariantDisableRuleSet.INSTANCE.hasNoRules()) return original; //Soft-disable mixin if no rules
        return (byte) (SRPConfigProvider.getMaxPhase() + 1);
    }

    public static double changeVariants(EntityParasiteBase para, CallbackInfoReturnable<IEntityLivingData> cir, IEntityLivingData livingData){
    if(VariantDisableRuleSet.INSTANCE.hasNoRules() && StatIncreaseRuleSet.INSTANCE.hasNoRules()) return SRPConfig.variantChance; //Soft-disable mixin if no rules
    if(para.world.isRemote) return SRPConfig.variantChance;
    if(para.canChangeVariant) return 0; //afaik just for variant staff but idk
    if(para.getPhaseCreated() < SRPConfigSystems.evolutionParasiteAlwaysVariant && para.getRNG().nextFloat() >= SRPConfig.variantChance) return 0; //normal type, no variant

    int paraId = para.getParasiteIDRegister();

    String mobName = SRPMobConfigProvider.paraIdToMobName.get(paraId);
    List<VariantDisableRule.EnumVariant> availableVariants = new ArrayList<>(SRPMobConfigProvider.mobNameToVariantsMap.get(mobName));
    if(availableVariants.isEmpty()) return SRPConfig.variantChance; //This shouldn't happen (as we only target classes with variants) but if there are no registered variants, just let SRP do its thing

    Map<String, Object> actualValues = new HashMap<>();
    actualValues.put("dim", para.world.provider.getDimension());
    actualValues.put("phase", para.getPhaseCreated());
    actualValues.put("mob", paraId);
    actualValues.put("group", SRPMobConfigProvider.getParaGroup(paraId));
    actualValues.put("nodes", SRPWorldData.get(para.world).getNodes("x").size());

    VariantDisableRule.EnumVariant chosenVariant = VariantDisableRuleSet.INSTANCE.getRandomVariant(actualValues, availableVariants, para.getRNG());
    if(chosenVariant != null) //null = all variants disabled
        para.setSkin(chosenVariant.skinId);

    cir.setReturnValue(livingData); //Original code will not run
    return 0;
    }
}
