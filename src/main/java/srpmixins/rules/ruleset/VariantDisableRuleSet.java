package srpmixins.rules.ruleset;

import srpmixins.config.ConfigHandler;
import srpmixins.rules.rule.VariantDisableRule;

import java.util.List;
import java.util.Map;
import java.util.Random;

public class VariantDisableRuleSet extends GenericRuleSet<VariantDisableRule> {
    public static VariantDisableRuleSet INSTANCE;

    @Override
    public List<String> getConfigEntry() {
        return ConfigHandler.tweaks.spawning.variantDisableRules;
    }

    @Override
    public VariantDisableRule constructRule(String configLine) {
        return new VariantDisableRule(configLine);
    }

    public VariantDisableRule.EnumVariant getRandomVariant(Map<String, Object> actualValues, List<VariantDisableRule.EnumVariant> availableVariants, Random rand) {
        for(VariantDisableRule rule : allRules) rule.disableVariants(availableVariants, actualValues);

        if(availableVariants.isEmpty()) return null;
        return availableVariants.get(rand.nextInt(availableVariants.size()));
    }
}
