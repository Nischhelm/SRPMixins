package srpmixins.rules.ruleset;

import java.util.List;

import srpmixins.config.ConfigHandler;
import srpmixins.rules.rule.DespawnTimerRule;

import java.util.Map;

public class DespawnTimerRuleSet extends GenericRuleSet<DespawnTimerRule> {
    public static DespawnTimerRuleSet INSTANCE;

    @Override
    public List<String> getConfigEntry() {
        return ConfigHandler.tweaks.spawning.despawnTimerRules;
    }

    @Override
    public DespawnTimerRule constructRule(String configLine) {
        return new DespawnTimerRule(configLine);
    }

    public int getTotalTimer(Map<String, Object> actualValues) {
        int timer = 0;
        for(DespawnTimerRule rule : allRules) timer += rule.getTimer(actualValues);
        return timer;
    }
}
