package srpmixins.rules.ruleset;

import java.util.List;

import srpmixins.config.SRPMixinsConfigHandler;
import srpmixins.rules.rule.MobCapRule;

import java.util.Map;

public class MobCapRuleSet extends GenericRuleSet<MobCapRule> {
    public static MobCapRuleSet INSTANCE;

    @Override
    public List<String> getConfigEntry() {
        return SRPMixinsConfigHandler.tweaks.spawning.mobCaps.mobCapRules;
    }

    @Override
    public MobCapRule constructRule(String configLine) {
        return new MobCapRule(configLine);
    }

    public double getTotalMulti(Map<String, Object> actualValues){
        double totalMulti = 1;
        for(MobCapRule rule : allRules) totalMulti *= rule.getMulti(actualValues);
        return totalMulti;
    }
}
