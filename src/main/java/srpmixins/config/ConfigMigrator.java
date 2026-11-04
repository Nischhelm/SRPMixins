package srpmixins.config;

import meldexun.betterconfig.api.ConfigMigrationHelper;
import srpmixins.Tags;
import meldexun.betterconfig.api.tree.IConfigCategory;
import meldexun.betterconfig.api.tree.IConfigContext;
import meldexun.betterconfig.api.tree.IConfigElement;
import meldexun.betterconfig.api.tree.IConfigList;
import meldexun.betterconfig.api.tree.IConfigValue;
import org.apache.maven.artifact.versioning.ArtifactVersion;
import srpmixins.config.folders.tweaks.MobTweaks;

import javax.annotation.Nullable;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public class ConfigMigrator {
    public static <T extends IConfigContext<T>> void handleMigration(IConfigCategory<T> general, T context, @Nullable ArtifactVersion fileVersion) {
        if (general.getElements().isEmpty() && general.getSubCategories().isEmpty()) return; // fresh config
        if (fileVersion == null && general.getSubCategories().containsKey("adaptation")) {
            try {
                migrateToBetterConfig(general, context);
            } catch (Exception e) {
                Tags.LOGGER.error("SRPMixins config migration failed", e);
                throw new RuntimeException("SRPMixins config migration failed", e);
            }
        }
    }

    // ---------------------------------------------------------------- Forge config -> BetterConfig 1.0

    private static <T extends IConfigContext<T>> void migrateToBetterConfig(IConfigCategory<T> general, T context) {
        migrateDamageFixToggles(general, context);
        migrateStringLists(general, context);
        migrateMorePhases(general, context);
        migrateMoreScents(general, context);

        // Plain moves, generated from the config layout
        move(general, context, "adaptation", "Fix Adaptation While Burning", "Fix Adaptation While Burning", "Fixes", "Adaptation");
        move(general, context, "adaptation", "Fix Null Adaptation", "Fix Null Adaptation", "Fixes", "Adaptation");
        move(general, context, "adaptation", "Fix Blacklist Check", "Fix Blacklist Check", "Fixes", "Adaptation");
        move(general, context, "adaptation", "Fix Adaptation Bonus Config", "Fix Adaptation Bonus Config", "Fixes", "Adaptation");
        move(general, context, "adaptation", "Fix Adaptation to Indirect Damages", "Fix Adaptation to Indirect Damages", "Fixes", "Adaptation");
        move(general, context, "coth", "Fix srpcothimmunity tag", "Fix srpcothimmunity tag", "Fixes", "Call of the Hive");
        move(general, context, "coth", "Fix Min Assimilations Zero", "Fix Min Assimilations Zero", "Fixes", "Call of the Hive");
        move(general, context, "coth", "Fix Feral Bear Creation", "Fix Feral Bear Creation", "Fixes", "Call of the Hive");
        move(general, context, "coth", "Fix Infect Nearby Visibility", "Fix Infect Nearby Visibility", "Fixes", "Call of the Hive");
        move(general, context, "coth", "Call OnDeath when converting", "Call OnDeath when converting", "Fixes", "Call of the Hive");
        move(general, context, "coth", "Fix Camouflage", "Fix Camouflage", "Fixes", "Call of the Hive");
        move(general, context, "coth", "Fix Assim turn to Feral", "Fix Assim turn to Feral", "Fixes", "Call of the Hive");
        move(general, context, "coth", "Fix Sim Adventurer Points", "Fix Sim Adventurer Points", "Fixes", "Call of the Hive");
        move(general, context, "coth", "Sim Adventurer Min Assimilations", "Sim Adventurer Min Assimilations", "Fixes", "Call of the Hive");
        move(general, context, "damage fixes", "Damage Fix: Overlord projectile base damage", "Overlord projectile base damage", "Fixes", "Damage");
        move(general, context, "damage fixes", "Damage Fix: Haunter projectile base damage", "Haunter projectile base damage", "Fixes", "Damage");
        move(general, context, "damage fixes", "Damage Fix: Dreadnaught melee aura base damage", "Dreadnaught melee aura base damage", "Fixes", "Damage");
        move(general, context, "damage fixes", "Damage Fix: Bogle melee aura base damage", "Bogle melee aura base damage", "Fixes", "Damage");
        move(general, context, "damage fixes", "Damage Fix: Wraith melee aura base damage", "Wraith melee aura base damage", "Fixes", "Damage");
        move(general, context, "damage fixes", "Fix Spineball Armor Damage", "Fix Spineball Armor Damage", "Fixes", "Damage");
        move(general, context, "deterrents and nexus", "Fix Infested Block Reversion", "Fix Infested Block Reversion", "Fixes", "Infestation and Deterrents");
        move(general, context, "deterrents and nexus", "Fix Block Infestation Limit", "Fix Block Infestation Limit", "Fixes", "Infestation and Deterrents");
        move(general, context, "deterrents and nexus", "Fix Block Infestation Beckon Upgrade", "Fix Block Infestation Beckon Upgrade", "Fixes", "Infestation and Deterrents");
        move(general, context, "deterrents and nexus", "Fix Infinite Dispatchers", "Fix Infinite Dispatchers", "Fixes", "Infestation and Deterrents");
        move(general, context, "evolution phase points", "Fix phase point reduction", "Fix phase point reduction", "Fixes", "Phases and Points");
        move(general, context, "evolution phase points", "Fix Phase Resets", "Fix Phase Resets", "Fixes", "Phases and Points");
        move(general, context, "evolution phase points", "Fix Node Resets", "Fix Node Resets", "Fixes", "Phases and Points");
        move(general, context, "evolution phase points", "Fix Adapted Penalty on Instant Despawn", "Fix Adapted Penalty on Instant Despawn", "Fixes", "Phases and Points");
        move(general, context, "evolution phase points", "Fix Parasites Unlocking", "Fix Parasites Unlocking", "Fixes", "Phases and Points");
        move(general, context, "spawning", "Fix Spawning Entirely", "Fix Spawning Entirely", "Fixes", "Spawning");
        move(general, context, "spawning", "Fix Spawner Block spawning", "Fix Spawner Block spawning", "Fixes", "Spawning");
        move(general, context, "spawning", "Fix Colony Lock - requires SRP config change", "Fix Colony Lock - requires SRP config change", "Fixes", "Spawning");
        move(general, context, "spawning", "Fix Evolution Lock", "Fix Evolution Lock", "Fixes", "Spawning");
        move(general, context, "spawning", "Fix Parasite Biome Spawns", "Fix Parasite Biome Spawns", "Fixes", "Spawning");
        move(general, context, "spawning", "Fix Colony Carrier Type Id", "Fix Colony Carrier Type Id", "Fixes", "Spawning");
        move(general, context, "spawning", "Fix Colony Lock in Para Biome", "Fix Colony Lock in Para Biome", "Fixes", "Spawning");
        move(general, context, "various", "Fix Wave Entities Early Death", "Fix Wave Entities Early Death", "Fixes", "Spawning");
        move(general, context, "water parasites", "Enable Water Spawns", "Enable Water Spawns", "Fixes", "Spawning");
        move(general, context, "lures and carcasses", "Fix Carcasses not working during cooldown", "Fix Carcasses not working during cooldown", "Fixes", "Lures and Carcasses");
        move(general, context, "lures and carcasses", "Fix Cooldown Overflow", "Fix Cooldown Overflow", "Fixes", "Lures and Carcasses");
        move(general, context, "lures and carcasses", "Fix Carcass Scent Level", "Fix Carcass Scent Level", "Fixes", "Lures and Carcasses");
        move(general, context, "lures and carcasses", "Force carcass all same lure type", "Force carcass all same lure type", "Fixes", "Lures and Carcasses");
        move(general, context, "parasite biome", "Biome Spread Performance Overhaul", "Biome Spread Performance Overhaul", "Fixes", "Parasite Biome");
        move(general, context, "parasite biome", "Fix Parasitic Biome spreading limit", "Fix Parasitic Biome spreading limit", "Fixes", "Parasite Biome");
        move(general, context, "parasite biome", "Fix Parasite Bush Generation Lag", "Fix Parasite Bush Generation Lag", "Fixes", "Parasite Biome");
        move(general, context, "parasite biome", "Fix SRP Biome Packet", "Fix SRP Biome Packet", "Fixes", "Parasite Biome");
        move(general, context, "potions", "Needler Fix", "Needler Fix", "Fixes", "Potions");
        move(general, context, "potions", "Needler Fix - Allow on Players", "Needler Fix - Allow on Players", "Fixes", "Potions");
        move(general, context, "potions", "Needler Fix - Dmg Multi for Players", "Needler Fix - Dmg Multi for Players", "Fixes", "Potions");
        move(general, context, "potions", "Fix clientside potions", "Fix clientside potions", "Fixes", "Potions");
        move(general, context, "potions", "Fix attribute potions", "Fix attribute potions", "Fixes", "Potions");
        move(general, context, "srp weapons", "Fix parasite weapon damage", "Fix parasite weapon damage", "Fixes", "Weapons");
        move(general, context, "srp weapons", "Fix parasite weapon evolution NBT loss", "Fix parasite weapon evolution NBT loss", "Fixes", "Weapons");
        move(general, context, "srp weapons", "Fix Sentient Maul Lang Key", "Fix Sentient Maul Lang Key", "Fixes", "Weapons");
        move(general, context, "various", "Fix Config List Parsing", "Fix Config List Parsing", "Fixes", "Config Handling");
        move(general, context, "various", "Use Forgotten Configs", "Use Forgotten Configs", "Fixes", "Config Handling");
        move(general, context, "various", "Fix Empty Whitelists read as Blacklists", "Fix Empty Whitelists read as Blacklists", "Fixes", "Config Handling");
        move(general, context, "various", "SRPModelBiped Render Crash Fix", "SRPModelBiped Render Crash Fix", "Fixes", "Client and Rendering");
        move(general, context, "various", "Fix Gnat Client Crash", "Fix Gnat Client Crash", "Fixes", "Client and Rendering");
        move(general, context, "various", "Fix Multiple Phase Warnings", "Fix Multiple Phase Warnings", "Fixes", "Client and Rendering");
        move(general, context, "various", "Fix Dispatcher Stage IV Head", "Fix Dispatcher Stage IV Head", "Fixes", "Client and Rendering");
        move(general, context, "various", "Fix Right Clicking Parasite Entities", "Fix Right Clicking Parasite Entities", "Fixes", "Various");
        move(general, context, "various", "Fix Paras Regaining Tendrils", "Fix Paras Regaining Tendrils", "Fixes", "Various");
        move(general, context, "various", "Fix Zero Hardness Break", "Fix Zero Hardness Break", "Fixes", "Various");
        move(general, context, "various", "Disable Scent Debug", "Disable Scent Debug", "Fixes", "Various");
        move(general, context, "various", "Make Strange Bones stack to 16", "Make Strange Bones stack to 16", "Fixes", "Various");
        move(general, context, "various", "Fix SRP Command Autocompletion", "Fix SRP Command Autocompletion", "Fixes", "Various");
        move(general, context, "player phases", "Use Player Phases", "Use Player Phases", "Tweaks", "Phases", "Custom Phases");
        move(general, context, "chunk phases", "Use Chunk Phases", "Use Chunk Phases", "Tweaks", "Phases", "Custom Phases");
        move(general, context, "player phases", "Player Phases Legacy Patch", "Player Phases Legacy Patch", "Tweaks", "Phases", "Custom Phases");
        move(general, context, "player phases", "Modify srpevolution Command", "Modify srpevolution Command", "Tweaks", "Phases", "Custom Phases");
        move(general, context, "player phases", "Tick cooldowns individually", "Tick cooldowns individually", "Tweaks", "Phases", "Custom Phases");
        move(general, context, "chunk phases", "Chunk spacing", "Chunk Spacing", "Tweaks", "Phases", "Custom Phases");
        move(general, context, "chunk phases", "Region update radius", "Chunk Region Update Radius", "Tweaks", "Phases", "Custom Phases");
        move(general, context, "chunk phases", "Dimension blacklist", "Chunk Phases Dimension Blacklist", "Tweaks", "Phases", "Custom Phases");
        move(general, context, "chunk phases", "Dimension blacklist is whitelist", "Chunk Phases Dimension Blacklist is Whitelist", "Tweaks", "Phases", "Custom Phases");
        move(general, context, "evolution phase points", "Bloody Clock percentage", "Bloody Clock percentage", "Tweaks", "Phases", "Phase Points");
        move(general, context, "evolution phase points", "Bloody Clock shows cooldown", "Bloody Clock shows cooldown", "Tweaks", "Phases", "Phase Points");
        move(general, context, "evolution phase points", "Flat sleep point penalty", "Flat sleep point penalty", "Tweaks", "Phases", "Phase Points");
        move(general, context, "evolution phase points", "Adapted Despawn Penalty First Phase", "Adapted Despawn Penalty First Phase", "Tweaks", "Phases", "Phase Points");
        move(general, context, "evolution phase points", "Biome Spreading Penalty First Phase", "Biome Spreading Penalty First Phase", "Tweaks", "Phases", "Phase Points");
        move(general, context, "evolution phase points", "Infestation Penalty First Phase", "Infestation Penalty First Phase", "Tweaks", "Phases", "Phase Points");
        move(general, context, "evolution phase points", "Allow Parasite Name in Unlock Message", "Allow Parasite Name in Unlock Message", "Tweaks", "Phases", "Phase Points");
        moveMap(general, context, "evolution phase points", "Custom Unlock Messages", "Custom Unlock Messages", "Tweaks", "Phases", "Phase Points");
        move(general, context, "evolution phase points", "XP Phase Multipliers", "XP Phase Multipliers", "Tweaks", "Phases", "Phase Points");
        move(general, context, "evolution phase points", "Phaselocked Node/Colony Bonuses", "Phaselocked Node/Colony Bonuses", "Tweaks", "Phases", "Phase Points");
        move(general, context, "rules", "Min/Max Days per Phase/Dimension", "Min/Max Days per Phase/Dimension", "Tweaks", "Phases", "Phase Points");
        move(general, context, "adaptation", "Overhaul Adaptation", "Overhaul Adaptation", "Tweaks", "Adaptation");
        move(general, context, "adaptation", "Fire Multiplier Dmg Types", "Fire Multiplier Dmg Types", "Tweaks", "Adaptation");
        move(general, context, "adaptation", "Burning Adaptation Effectiveness", "Burning Adaptation Effectiveness", "Tweaks", "Adaptation");
        move(general, context, "adaptation", "Fire Damage Multiplier Override", "Fire Damage Multiplier Override", "Tweaks", "Adaptation");
        move(general, context, "adaptation", "Adaptation Reset Item", "Adaptation Reset Item", "Tweaks", "Adaptation");
        move(general, context, "adaptation", "Adaptation Second Reset Item", "Adaptation Second Reset Item", "Tweaks", "Adaptation");
        move(general, context, "coth", "Sim Big Spider Min Assimilations", "Sim Big Spider Min Assimilations", "Tweaks", "Call of the Hive");
        move(general, context, "coth", "Boss loot ignores COTH", "Boss loot ignores COTH", "Tweaks", "Call of the Hive");
        move(general, context, "assimilated and feral endermen", "Assimilated/Feral Endermen tp radius", "Assimilated/Feral Endermen tp radius", "Tweaks", "Mobs", "Endermen");
        move(general, context, "assimilated and feral endermen", "Modify Assim/Feral Endermen target tp radius", "Modify Assim/Feral Endermen target tp radius", "Tweaks", "Mobs", "Endermen");
        move(general, context, "assimilated and feral endermen", "Assimilated Endermen min target tp radius", "Assimilated Endermen min target tp radius", "Tweaks", "Mobs", "Endermen");
        move(general, context, "assimilated and feral endermen", "Assimilated Endermen max target tp radius", "Assimilated Endermen max target tp radius", "Tweaks", "Mobs", "Endermen");
        move(general, context, "assimilated and feral endermen", "Feral Endermen min target tp radius", "Feral Endermen min target tp radius", "Tweaks", "Mobs", "Endermen");
        move(general, context, "assimilated and feral endermen", "Feral Endermen max target tp radius", "Feral Endermen max target tp radius", "Tweaks", "Mobs", "Endermen");
        move(general, context, "water parasites", "Water Parasites Target Squids", "Water Parasites Target Squids", "Tweaks", "Mobs", "Water Parasites");
        move(general, context, "water parasites", "Assimilated Squid Attack Range", "Assimilated Squid Attack Range", "Tweaks", "Mobs", "Water Parasites");
        move(general, context, "rules", "Stat Increase Rules", "Stat Increase Rules", "Tweaks", "Mobs");
        move(general, context, "srp mob config", "Enable Mob Configs", "Enable Mob Configs", "Tweaks", "Mobs");
        move(general, context, "srp mob config", "SRP Mob Config", "SRP Mob Config", "Tweaks", "Mobs");
        move(general, context, "damage fixes", "Fix Succor Damage - Dealt damage", "Succor Fixed Damage - Dealt Damage", "Tweaks", "Mobs");
        move(general, context, "damage fixes", "Fix Arachnida Pull", "Arachnida Pull Hit Range", "Tweaks", "Mobs");
        move(general, context, "damage fixes", "Fix Arachnida Pull - Primitive Range", "Arachnida Pull Hit Range - Primitive", "Tweaks", "Mobs");
        move(general, context, "damage fixes", "Fix Arachnida Pull - Adapted Range", "Arachnida Pull Hit Range - Adapted", "Tweaks", "Mobs");
        move(general, context, "damage fixes", "Viral stack speed on touch", "Viral stack speed on touch", "Tweaks", "Mobs");
        move(general, context, "various", "Rupters Avoid Players", "Rupters Avoid Players", "Tweaks", "Mobs");
        move(general, context, "rules", "Parasite Mob Cap Rules", "Parasite Mob Cap Rules", "Tweaks", "Spawning", "Mob Caps");
        move(general, context, "deterrents and nexus", "Nexus Mob Cap", "Nexus Mob Cap", "Tweaks", "Spawning", "Mob Caps");
        move(general, context, "water parasites", "Water Parasite Mob Cap", "Water Parasite Mob Cap", "Tweaks", "Spawning", "Mob Caps");
        move(general, context, "assimilated and feral endermen", "End Simmermen Conversion Cap", "End Simmermen Conversion Cap", "Tweaks", "Spawning", "Mob Caps");
        move(general, context, "spawning", "Parasite Spawning Biome Blacklist per dimension is whitelist", "Parasite Spawning Biome Blacklist per dimension is whitelist", "Tweaks", "Spawning");
        move(general, context, "spawning", "Conversion Phase Lock Rules - Auto fill", "Conversion Phase Lock Rules - Auto fill", "Tweaks", "Spawning");
        move(general, context, "spawning", "Min Blocklight Threshold", "Min Blocklight Threshold", "Tweaks", "Spawning");
        move(general, context, "rules", "Variant Disable Rules", "Variant Disable Rules", "Tweaks", "Spawning");
        move(general, context, "rules", "Despawn Timer Rules", "Despawn Timer Rules", "Tweaks", "Spawning");
        move(general, context, "assimilated and feral endermen", "End Simmermen despawn", "End Simmermen despawn", "Tweaks", "Spawning");
        move(general, context, "deterrents and nexus", "Infestation Performance Overhaul", "Infestation Performance Overhaul", "Tweaks", "Infestation and Deterrents");
        move(general, context, "deterrents and nexus", "Circular Infestation Area", "Circular Infestation Area", "Tweaks", "Infestation and Deterrents");
        move(general, context, "deterrents and nexus", "Disable Infestation Reversion", "Disable Infestation Reversion", "Tweaks", "Infestation and Deterrents");
        move(general, context, "deterrents and nexus", "Quenchs Remove Remains", "Quenchs Remove Remains", "Tweaks", "Infestation and Deterrents");
        move(general, context, "deterrents and nexus", "Stop Infested Block Beckon Despawn", "Stop Infested Block Beckon Despawn", "Tweaks", "Infestation and Deterrents");
        move(general, context, "deterrents and nexus", "Limit Stage 4 Beckons", "Limit Stage 4 Beckons", "Tweaks", "Infestation and Deterrents");
        move(general, context, "deterrents and nexus", "Deterrents take damage from low phase whitelist ", "Deterrents take damage from low phase whitelist", "Tweaks", "Infestation and Deterrents");
        move(general, context, "deterrents and nexus", "Deterrent whitelist is blacklist", "Deterrent whitelist is blacklist", "Tweaks", "Infestation and Deterrents");
        move(general, context, "deterrents and nexus", "Infested Grass Rarity", "Infested Grass Rarity", "Tweaks", "Infestation and Deterrents");
        move(general, context, "deterrents and nexus", "Play high stage Beckon+Dispatcher spawn sounds", "Play high stage Beckon+Dispatcher spawn sounds", "Tweaks", "Infestation and Deterrents");
        move(general, context, "parasite biome", "Smooth Parasitic Biome Fog", "Smooth Parasitic Biome Fog", "Tweaks", "Parasite Biome");
        move(general, context, "parasite biome", "Fix Parasitic Biome Fog", "Per Player Parasitic Biome Fog", "Tweaks", "Parasite Biome");
        move(general, context, "parasite biome", "Node/Colony Removal Check Frequency", "Node/Colony Removal Check Frequency", "Tweaks", "Parasite Biome");
        move(general, context, "parasite biome", "Biome Purifier - Tweak+Fix", "Tweak Biome Purifier", "Tweaks", "Biome Purifier");
        move(general, context, "parasite biome", "Biome Purifier - Infestation Reversion Range", "Infestation Reversion Range", "Tweaks", "Biome Purifier");
        move(general, context, "parasite biome", "Biome Purifier - Apply Glowing To All", "Apply Glowing To All", "Tweaks", "Biome Purifier");
        move(general, context, "parasite biome", "Biome Purifier - Glowing Duration", "Glowing Duration", "Tweaks", "Biome Purifier");
        move(general, context, "parasite biome", "Biome Purifier - Rage Duration", "Rage Duration", "Tweaks", "Biome Purifier");
        move(general, context, "parasite biome", "Biome Purifier - Effect range", "Effect Range", "Tweaks", "Biome Purifier");
        move(general, context, "lures and carcasses", "Carcass Phase dependent ", "Carcass Phase Dependent", "Tweaks", "Lures and Carcasses");
        move(general, context, "lures and carcasses", "Carcass Phase Multipliers", "Carcass Phase Multipliers", "Tweaks", "Lures and Carcasses");
        move(general, context, "lures and carcasses", "Lures stack cooldown", "Lures stack cooldown", "Tweaks", "Lures and Carcasses");
        move(general, context, "lures and carcasses", "Block Lures until respective phase", "Block Lures until respective phase", "Tweaks", "Lures and Carcasses");
        move(general, context, "lures and carcasses", "Carcasses decrease max one phase", "Carcasses decrease max one phase", "Tweaks", "Lures and Carcasses");
        move(general, context, "srp weapons", "Disable Sentient Evolution Mechanic", "Disable Sentient Evolution Mechanic", "Tweaks", "Weapons and Armor");
        move(general, context, "srp weapons", "Remove Parasite Kills tooltip from sentient weapons", "Remove Parasite Kills tooltip from sentient weapons", "Tweaks", "Weapons and Armor");
        move(general, context, "srp weapons", "Sentient Armor+Bow Evolution", "Sentient Armor+Bow Evolution", "Tweaks", "Weapons and Armor");
        move(general, context, "srp weapons", "Keep Evolved Gear", "Keep Evolved Gear", "Tweaks", "Weapons and Armor");
        move(general, context, "srp weapons", "Repairable Gear", "Repairable Gear", "Tweaks", "Weapons and Armor");
        move(general, context, "srp weapons", "Armor Evolution System", "Armor Evolution System", "Tweaks", "Weapons and Armor");
        move(general, context, "srp weapons", "Evolution Only From Parasites", "Evolution Only From Parasites", "Tweaks", "Weapons and Armor");
        moveMap(general, context, "srp weapons", "Weapon Attack Speeds", "Weapon Attack Speeds", "Tweaks", "Weapons and Armor");
        move(general, context, "potions", "Foster Chance", "Foster Chance", "Tweaks", "Potions");
        move(general, context, "potions", "Fear Damage Only When Flying", "Fear Damage Only When Flying", "Tweaks", "Potions");
        move(general, context, "various", "Node Compass max distance", "Node Compass max distance", "Tweaks", "Items and Blocks");
        move(general, context, "various", "Food Steal Item Blacklist is Whitelist", "Food Steal Item Blacklist is Whitelist", "Tweaks", "Items and Blocks");
        move(general, context, "various", "Use Vanilla Loot Tables", "Use Vanilla Loot Tables", "Tweaks", "Items and Blocks");
        move(general, context, "various", "SRP Blacklists are Wildcard-able", "SRP Blacklists are Wildcard-able", "Tweaks", "Various");
        move(general, context, "various", "Alt Phase Sounds", "Alt Phase Sounds", "Tweaks", "Various");
        move(general, context, "source dim", "Enable Source Dimension", "Enable Source Dimension", "Tweaks", "Source Dimension");
        move(general, context, "player phases", "Player Phases debug mode", "Player Phases debug mode", "Debug");
        move(general, context, "evolution phase points", "Phases reset debug mode", "Phases reset debug mode", "Debug");

        migrateDimensionMultipliers(general, context);

        IConfigCategory<T> enchantments = moveCategory(general, "enchantments", "Enchantments", category(general, context, "Tweaks"));
        if (enchantments != null) {
            renameCategory(enchantments, "parasite piercer", "Parasite Piercer");
            renameCategory(enchantments, "parasite slicer", "Parasite Slicer");
        }
        move(general, context, "mod compats", "Enable OverLast custom phases", "Custom Phases Compat", "Mod Compat", "OverLast");
        move(general, context, "mod compats", "OverLast HUD Without Points", "HUD Without Points", "Mod Compat", "OverLast");
        move(general, context, "mod compats", "OverLast HUD GL State Fix", "HUD GL State Fix", "Mod Compat", "OverLast");
        move(general, context, "mod compats", "OverLast HUD Point Changes", "HUD Point Changes", "Mod Compat", "OverLast");
        move(general, context, "mod compats", "Scape and Spartan: Parasites Compat - Ignore Dmg Cap", "Ignore Dmg Cap", "Mod Compat", "Scape and Spartan Parasites");
        move(general, context, "mod compats", "In Control Compat - Add Rules", "Add SRP Rules", "Mod Compat", "In Control");
        move(general, context, "mod compats", "Antique Atlas Compat - Render Biome Tile", "Render Biome Tile", "Mod Compat", "Antique Atlas");
        move(general, context, "mod compats", "Hordes Compat - Register Conditions & ValueGetters", "Register Conditions & ValueGetters", "Mod Compat", "The Hordes");
        move(general, context, "mod compats", "SRPExtra Compat - Fix serverside damageAni issues", "Fix serverside damageAni issues", "Mod Compat", "SRPExtra");
        move(general, context, "mod compats", "Simple Voice Chat Compat", "Parasites Hear Players", "Mod Compat", "Simple Voice Chat");
        move(general, context, "mod compats", "Simple Voice Chat Compat - Volume Threshold", "Volume Threshold", "Mod Compat", "Simple Voice Chat");
        move(general, context, "mod compats", "Simple Voice Chat Compat - Max Distance", "Max Distance", "Mod Compat", "Simple Voice Chat");
        move(general, context, "mod compats", "Simple Voice Chat Compat - Notify Player", "Notify Player", "Mod Compat", "Simple Voice Chat");

        // Everything left in old categories doesn't exist anymore
        for (String oldCategory : new String[]{"adaptation", "chunk phases", "coth", "damage fixes", "deterrents and nexus", "dimension multipliers",
                "lures and carcasses", "more phases", "parasite biome", "player phases", "evolution phase points", "potions", "rules",
                "assimilated and feral endermen", "spawning", "srp mob config", "various", "water parasites", "srp weapons", "source dim", "more scents", "mod compats"})
            general.getSubCategories().remove(oldCategory);
    }

    private static <T extends IConfigContext<T>> void migrateDamageFixToggles(IConfigCategory<T> general, T context) {
        IConfigCategory<T> damageFixes = general.getSubCategories().get("damage fixes");
        if (damageFixes == null) return;
        String globalSwitch = getValue(damageFixes, "Damage Fix: Global switch", "true");
        String succorFix = getValue(damageFixes, "Fix Succor Damage", "true");

        IConfigCategory<T> damage = category(general, context, "Fixes", "Damage");
        damage.getElements().put("Fix Melee Aura and Homing Missile Damage", value(context, globalSwitch));
        damage.getElements().put("Projectiles Use Attack Attribute", value(context, globalSwitch));
        category(general, context, "Tweaks", "Mobs").getElements().put("Succor Fixed Damage",
                value(context, String.valueOf(Boolean.parseBoolean(globalSwitch) && Boolean.parseBoolean(succorFix))));
    }

    private static <T extends IConfigContext<T>> void migrateStringLists(IConfigCategory<T> general, T context) {
        // Pattern: key, value
        listToMap(general, context, "adaptation", "Adaptation Type Overrides", 2, "Adaptation Type Overrides", "Tweaks", "Adaptation");
        listToMap(general, context, "chunk phases", "Custom Biome Start Phases", 2, "Chunk Biome Start Phases", "Tweaks", "Phases", "Custom Phases");
        listToMap(general, context, "coth", "Min Feralisations", 2, "Min Feralisations", "Tweaks", "Call of the Hive");
        listToMap(general, context, "spawning", "Summoning Overhaul - Max Summon Points", 2, "Summoning Overhaul - Max Summon Points", "Tweaks", "Spawning");
        // Pattern: item, optional metadata
        listToMap(general, context, "various", "Food Steal Item Blacklist", 1, "Food Steal Item Blacklist", "Tweaks", "Items and Blocks");
        // Pattern: key, value, value, ...
        listToMapOfLists(general, context, "various", "Block Break Blacklist", "Block Break Blacklist", "Tweaks", "Items and Blocks");
        // Pattern: dimension, biome (one biome per line, lines with the same dimension get merged)
        listToMapOfLists(general, context, "spawning", "Parasite Spawning Biome Blacklist per dimension", "Parasite Spawning Biome Blacklist per dimension", "Tweaks", "Spawning");

        // Pattern: mobIn, mobOut, minPhase
        IConfigList<T> conversionRules = removeList(general, "spawning", "Conversion Phase Lock Rules");
        if (conversionRules != null) {
            IConfigList<T> newList = context.createList();
            for (String line : values(conversionRules)) {
                String[] split = line.split(",");
                if (split.length < 3) continue;
                newList.getList().add(dataEntry(context, "Parasite In", split[0].trim(), "Parasite Out", split[1].trim(), "Min Phase", split[2].trim()));
            }
            category(general, context, "Tweaks", "Spawning").getElements().put("Conversion Phase Lock Rules", newList);
        }
    }

    private static <T extends IConfigContext<T>> void migrateMorePhases(IConfigCategory<T> general, T context) {
        IConfigCategory<T> old = general.getSubCategories().get("more phases");
        if (old == null) return;
        IConfigCategory<T> morePhases = category(general, context, "Tweaks", "Phases", "More Phases");
        moveElement(old, "Enable More Phases", "Enable More Phases", morePhases);
        moveElement(old, "Max Phase", "Max Phase", morePhases);

        String[][] perPhase = {
                {"Phase Points", "Points"},
                {"Phase Killcount Plus", "Killcount Plus"},
                {"Phase Warning Message", "Warning Message"},
                {"Phase Delay", "Delay"},
                {"Sleep Penalty", "Sleep Penalty"},
                {"Spawning - Minimum Parasite Type ID", "Minimum Parasite Type ID"},
                {"Spawning - Maximum Parasite Type ID", "Maximum Parasite Type ID"},
                {"Reinforcement System Chance", "Reinforcement System Chance"},
                {"Odds Residue Spawns Beckon", "Odds Residue Spawns Beckon"},
                {"Scent Death Bonus", "Scent Death Bonus"},
                {"Scent Reaction Bonus", "Scent Reaction Bonus"},
                {"Mobs Spawn With COTH Chance", "Mobs Spawn With COTH Chance"},
                {"Crop Grow Stunned", "Crop Grow Stunned"}
        };
        List<IConfigCategory<T>> phases = new ArrayList<>();
        for (String[] names : perPhase) {
            IConfigList<T> list = removeList(old, names[0]);
            if (list == null) continue;
            List<String> values = indexedValues(list);
            for (int phase = 0; phase < values.size(); phase++)
                phaseCategory(phases, phase, context).getElements().put(names[1], value(context, values.get(phase)));
        }
        IConfigList<T> nexusGrowPenalty = removeList(old, "Nexus Grow Stun Chance");
        if (nexusGrowPenalty != null) {
            List<String> values = indexedValues(nexusGrowPenalty);
            for (int phase = 0; phase < values.size(); phase++) {
                String[] split = values.get(phase).split(";");
                if (split.length < 3) continue;
                IConfigCategory<T> phaseCategory = phaseCategory(phases, phase, context);
                phaseCategory.getElements().put("Nexus Grow Stun Chance - Stage I", value(context, split[0].trim()));
                phaseCategory.getElements().put("Nexus Grow Stun Chance - Stage II", value(context, split[1].trim()));
                phaseCategory.getElements().put("Nexus Grow Stun Chance - Stage III", value(context, split[2].trim()));
            }
        }
        IConfigList<T> phaseList = context.createList();
        for (IConfigCategory<T> phase : phases) phaseList.getList().add(asElement(phase));
        morePhases.getElements().put("Phases", phaseList);

        // Pattern: [phases]; modid:mobname; minGroupCount; maxGroupCount; weight
        IConfigList<T> spawnList = removeList(old, "Spawning - Phase Spawn List");
        if (spawnList != null) {
            IConfigList<T> newList = context.createList();
            for (String line : values(spawnList)) {
                String[] split = line.split(";");
                if (split.length < 5) continue;
                newList.getList().add(dataEntry(context,
                        "Phases", split[0].trim().replace("[", "").replace("]", "").trim(),
                        "Mob", split[1].trim(),
                        "Min Group Count", split[2].trim(),
                        "Max Group Count", split[3].trim(),
                        "Weight", split[4].trim()));
            }
            morePhases.getElements().put("Phase Spawn List", newList);
        }
    }

    private static <T extends IConfigContext<T>> IConfigCategory<T> phaseCategory(List<IConfigCategory<T>> phases, int phase, T context) {
        while (phases.size() <= phase) phases.add(context.createCategory());
        return phases.get(phase);
    }

    private static <T extends IConfigContext<T>> void migrateMoreScents(IConfigCategory<T> general, T context) {
        IConfigCategory<T> old = general.getSubCategories().get("more scents");
        if (old == null) return;
        IConfigCategory<T> scents = category(general, context, "Tweaks", "Scents");
        moveElement(old, "Enable More Scents", "Enable More Scents", scents);
        moveElement(old, "Max Scent Level", "Max Scent Level", scents);

        List<IConfigCategory<T>> levels = new ArrayList<>();
        IConfigList<T> pointsRequired = removeList(old, "Points Required");
        if (pointsRequired != null) {
            List<String> values = indexedValues(pointsRequired);
            for (int level = 0; level < values.size(); level++)
                phaseCategory(levels, level, context).getElements().put("Points Required", value(context, values.get(level)));
        }
        // Pattern: min - max
        String[][] minMax = {{"Wave Count", "Min Waves", "Max Waves"}, {"Mobs per Wave Count", "Min Mobs per Wave", "Max Mobs per Wave"}};
        for (String[] names : minMax) {
            IConfigList<T> list = removeList(old, names[0]);
            if (list == null) continue;
            List<String> values = indexedValues(list);
            for (int level = 0; level < values.size(); level++) {
                String[] split = values.get(level).split("-");
                if (split.length < 2) continue;
                IConfigCategory<T> levelCategory = phaseCategory(levels, level, context);
                levelCategory.getElements().put(names[1], value(context, split[0].trim()));
                levelCategory.getElements().put(names[2], value(context, split[1].trim()));
            }
        }
        IConfigList<T> levelList = context.createList();
        for (IConfigCategory<T> level : levels) levelList.getList().add(asElement(level));
        scents.getElements().put("Scent Levels", levelList);

        // Pattern: [levels]; modid:entity; optional weight
        IConfigList<T> waveSpawnList = removeList(old, "Wave Spawn List");
        if (waveSpawnList != null) {
            IConfigList<T> newList = context.createList();
            for (String line : values(waveSpawnList)) {
                String[] split = line.split(";");
                if (split.length < 2) continue;
                newList.getList().add(dataEntry(context,
                        "Scent Levels", split[0].trim().replace("[", "").replace("]", "").trim(),
                        "Mob", split[1].trim(),
                        "Weight", split.length > 2 ? split[2].trim() : "1"));
            }
            scents.getElements().put("Wave Spawn List", newList);
        }

        // Pattern: group or name; value
        IConfigList<T> deathValues = removeList(old, "Mob Death Values");
        if (deathValues != null) {
            IConfigCategory<T> map = context.createCategory();
            for (String line : values(deathValues)) {
                String[] split = line.split(";");
                if (split.length != 2) continue;
                map.getElements().put(split[0].trim(), value(context, split[1].trim()));
            }
            scents.getSubCategories().put("Mob Death Values", map);
        }
    }

    /**
     * Health, damage, armor and knockback resistance multipliers become Stat Increase Rules, drop chance multipliers become a map. Mob cap multipliers are gone.
     */
    private static <T extends IConfigContext<T>> void migrateDimensionMultipliers(IConfigCategory<T> general, T context) {
        IConfigCategory<T> old = general.getSubCategories().get("dimension multipliers");
        if (old == null) return;
        if (!Boolean.parseBoolean(getValue(old, "Parasite Stat+Drop Multiplier: Global switch", "true"))) return;

        IConfigCategory<T> mobs = category(general, context, "Tweaks", "Mobs");

        IConfigList<T> dropMultis = removeList(old, "Parasite Drop chance Multipliers");
        if (dropMultis != null) {
            IConfigCategory<T> map = context.createCategory();
            for (String line : values(dropMultis)) {
                String[] split = line.split(",");
                if (split.length < 2 || isOne(split[1])) continue;
                map.getElements().put(split[0].trim(), value(context, split[1].trim()));
            }
            mobs.getSubCategories().put("Parasite Drop Chance Multipliers", map);
        }

        String[][] stats = {
                {"Parasite Health Multipliers", "HP"},
                {"Parasite Dmg Multipliers", "ATK"},
                {"Parasite Armor Multipliers", "ARMOR"},
                {"Parasite KBRes Multipliers", "KBRES"}
        };
        java.util.Map<String, StringBuilder> rulesPerDim = new java.util.LinkedHashMap<>();
        for (String[] stat : stats) {
            IConfigList<T> list = removeList(old, stat[0]);
            if (list == null) continue;
            for (String line : values(list)) {
                String[] split = line.split(",");
                if (split.length < 2 || isOne(split[1])) continue;
                rulesPerDim.computeIfAbsent(split[0].trim(), dim -> new StringBuilder("[dim = " + dim + "]"))
                        .append(" [").append(stat[1]).append(" = ").append(split[1].trim()).append("]");
            }
        }
        if (rulesPerDim.isEmpty()) return;

        IConfigElement<T> statRulesElement = mobs.getElements().get("Stat Increase Rules");
        IConfigList<T> statRules;
        if (statRulesElement instanceof IConfigList) statRules = (IConfigList<T>) statRulesElement;
        else {
            statRules = context.createList();
            for (String rule : new MobTweaks().statIncreaseRules) statRules.getList().add(value(context, rule));
            mobs.getElements().put("Stat Increase Rules", statRules);
        }
        for (StringBuilder rule : rulesPerDim.values()) statRules.getList().add(value(context, rule.toString()));
    }

    private static boolean isOne(String number) {
        try {
            return Math.abs(Float.parseFloat(number.trim()) - 1F) < 1e-3;
        } catch (NumberFormatException e) {
            return false;
        }
    }

    // ---------------------------------------------------------------- Helpers

    private static <T extends IConfigContext<T>> void move(IConfigCategory<T> general, T context, String oldCategory, String oldName, String newName, String... newPath) {
        IConfigCategory<T> src = general.getSubCategories().get(oldCategory);
        if (src == null || !src.getElements().containsKey(oldName)) return;
        ConfigMigrationHelper.moveElement(src, oldName, category(general, context, newPath), newName);
    }

    /**
     * Forge writes maps as lower case categories
     */
    private static <T extends IConfigContext<T>> void moveMap(IConfigCategory<T> general, T context, String oldCategory, String oldName, String newName, String... newPath) {
        IConfigCategory<T> src = general.getSubCategories().get(oldCategory);
        if (src == null) return;
        moveCategory(src, oldName.toLowerCase(Locale.ROOT), newName, category(general, context, newPath));
    }

    @Nullable
    private static <T extends IConfigContext<T>> IConfigCategory<T> moveCategory(IConfigCategory<T> src, String oldName, String newName, IConfigCategory<T> dst) {
        if (!src.getSubCategories().containsKey(oldName)) return null;
        return ConfigMigrationHelper.moveCategory(src, oldName, dst, newName);
    }

    private static <T extends IConfigContext<T>> void renameCategory(IConfigCategory<T> parent, String oldName, String newName) {
        if (parent.getSubCategories().containsKey(oldName)) ConfigMigrationHelper.renameCategory(parent, oldName, newName);
    }

    private static <T extends IConfigContext<T>> void moveElement(IConfigCategory<T> src, String oldName, String newName, IConfigCategory<T> dst) {
        if (src.getElements().containsKey(oldName)) ConfigMigrationHelper.moveElement(src, oldName, dst, newName);
    }

    private static <T extends IConfigContext<T>> IConfigCategory<T> category(IConfigCategory<T> general, T context, String... path) {
        IConfigCategory<T> current = general;
        for (String name : path) current = current.getSubCategories().computeIfAbsent(name, k -> context.createCategory());
        return current;
    }

    @Nullable
    private static <T extends IConfigContext<T>> IConfigList<T> removeList(IConfigCategory<T> general, String oldCategory, String oldName) {
        IConfigCategory<T> src = general.getSubCategories().get(oldCategory);
        return src == null ? null : removeList(src, oldName);
    }

    @Nullable
    private static <T extends IConfigContext<T>> IConfigList<T> removeList(IConfigCategory<T> src, String oldName) {
        IConfigElement<T> element = src.getElements().remove(oldName);
        return element instanceof IConfigList ? (IConfigList<T>) element : null;
    }

    private static <T extends IConfigContext<T>> List<String> values(IConfigList<T> list) {
        List<String> values = new ArrayList<>();
        for (String value : indexedValues(list))
            if (!value.trim().isEmpty()) values.add(value);
        return values;
    }

    /**
     * Keeps empty entries, for lists where the index matters (one entry per phase or scent level)
     */
    private static <T extends IConfigContext<T>> List<String> indexedValues(IConfigList<T> list) {
        List<String> values = new ArrayList<>();
        for (IConfigElement<T> element : list.getList())
            if (element instanceof IConfigValue) values.add(((IConfigValue<T>) element).getValue() == null ? "" : ((IConfigValue<T>) element).getValue());
        return values;
    }

    private static <T extends IConfigContext<T>> String getValue(IConfigCategory<T> src, String name, String fallback) {
        IConfigElement<T> element = src.getElements().get(name);
        return element instanceof IConfigValue ? ((IConfigValue<T>) element).getValue() : fallback;
    }

    private static <T extends IConfigContext<T>> IConfigValue<T> value(T context, String value) {
        IConfigValue<T> configValue = context.createValue();
        configValue.setValue(value);
        return configValue;
    }

    /**
     * Data class entry of a list, given as alternating names and values
     */
    private static <T extends IConfigContext<T>> IConfigElement<T> dataEntry(T context, String... namesAndValues) {
        IConfigCategory<T> entry = context.createCategory();
        for (int i = 0; i + 1 < namesAndValues.length; i += 2)
            entry.getElements().put(namesAndValues[i], value(context, namesAndValues[i + 1]));
        return asElement(entry);
    }

    /**
     * IConfigCategory isn't an IConfigElement in the api, but the implementation is
     */
    @SuppressWarnings("unchecked")
    private static <T extends IConfigContext<T>> IConfigElement<T> asElement(IConfigCategory<T> category) {
        return (IConfigElement<T>) category;
    }

    /**
     * Turns "key, value" lines into a map. Lines with only a key get -1 as value if minParts is 1
     */
    private static <T extends IConfigContext<T>> void listToMap(IConfigCategory<T> general, T context, String oldCategory, String oldName, int minParts, String newName, String... newPath) {
        IConfigList<T> list = removeList(general, oldCategory, oldName);
        if (list == null) return;
        IConfigCategory<T> map = context.createCategory();
        for (String line : values(list)) {
            String[] split = line.split(",");
            if (split.length < minParts) continue;
            map.getElements().put(split[0].trim(), value(context, split.length > 1 ? split[1].trim() : "-1"));
        }
        category(general, context, newPath).getSubCategories().put(newName, map);
    }

    /**
     * Turns "key, value, value, ..." lines into a map of lists, merging lines with the same key
     */
    private static <T extends IConfigContext<T>> void listToMapOfLists(IConfigCategory<T> general, T context, String oldCategory, String oldName, String newName, String... newPath) {
        IConfigList<T> list = removeList(general, oldCategory, oldName);
        if (list == null) return;
        IConfigCategory<T> map = context.createCategory();
        for (String line : values(list)) {
            String[] split = line.split(",");
            IConfigElement<T> existing = map.getElements().computeIfAbsent(split[0].trim(), k -> context.createList());
            if (!(existing instanceof IConfigList)) continue;
            for (int i = 1; i < split.length; i++)
                if (!split[i].trim().isEmpty()) ((IConfigList<T>) existing).getList().add(value(context, split[i].trim()));
        }
        category(general, context, newPath).getSubCategories().put(newName, map);
    }
}
