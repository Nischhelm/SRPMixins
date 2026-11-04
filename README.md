# SRPMixins

Tweaks and Fixes for SRParasites

Originally intended for SRParasites to work better with RLCraft

## Contents

### Stat Increase Rules
- Parasite stats (Health, Armor, Damage, KB Resistance, ...) can be changed with rules depending on dimension, phase, parasite, parasite group, variant, blood moons and node count
- Dimension specific drop chance for parasite parts

### Phase point tweaks/fixes
- Fixes the phase sometimes randomly resetting to 0 in single player
- Fixes killing parasites being able to reduce phase by underflowing the point limit, after which any action that increases points again will decrease phase
- Fixed Multiplayer Sleeping Penalty being counted per sleeping player
- Bloody Clock also shows the progress to next phase in %
- Each player can have their own phases, making late joins in multiplayer less bad
- Phase mechanics can also be applied to chunks instead of whole dimensions, making the infestation grow only where players stay for a while. Custom starting phases can be set per biome.
- Player phases and chunk phases can be combined, the phase at a position is then the higher one of the nearest player and the chunk
- Added phase limit from which on Adapted mobs despawning gives a point penalty
- Adds a minimum phase for parasitic biome spreading giving point penalty

### Damage tweaks/fixes
- Fixed Wraith/Bogle/Dreadnaught/Overlord/Haunter dmgs not being properly declared/used
- Disabled Succors having 2x the Atk stat of their thrower, instead adds a fixed configable dmg

### Lure + Carcass tweaks/fixes
- Adds phase specific multipliers to carcass point reduction values
- Carcass needs all lures to be the same type
- Allows carcasses to reduce points during cooldown
- Using lures adds cooldown time to current instead of overwriting it

### Weapon tweaks/fixes
- Fixes living/sentient weapons not working against parasites
- Makes living weapons keep their nbt (enchants etc) when evolving to sentient
- Disables writing the --> xyz (srpkills) tooltip on sentient weapons

### Adaptation fixes

- Fixes living/sentient armor using the last checked point multiplier for the total reduction points instead of the appropriate per armor piece (matters when wearing both living and sentient pieces)
- Fixes adaptation adapting to "" if there is no immediate attacking entity involved
- Fixes blacklist check also checking the "Else" blacklist even though it shouldn't

### Nexus/Deterrent tweaks/fixes
- Cap Nexus Type spawns to 15 (custom mob cap)
- Added whitelist for Nexus/Deterrent types to not take dmg over time in too low phases
- Plays respective sounds when Dispatchers or Beckons of higher stages naturally spawn
- Blocks Stage 3 Beckons from upgrading to Stage 4 if there is already a Stage 4 Beckon nearby (20 Blocks)
- Fixes Beckons removing the infested blocks around them on Stage upgrade if evolution phases are disabled

### General tweaks/fixes
- Fixed Rage and Heightened Senses applying random UUID attribute modifiers which can accumulate modifiers on repeated restarts
- Fixes potion effects being applied on client side making them never run out but also not do anything
- Fixes SRP spamming debug logs when players touch a scent
- Fixes COTH immune mobs getting converted/feralised anyway
- Tweaks assimilated and feral enderman tp radius for performance
- Nerf Assimilated Endermen in End dimension to stop the utter chaos
  - Added custom mob cap for Endermen turning to Assimilated Endermen in the End Dimension
  - Made Assimilated Endermen always be able to despawn in the End Dimension, even when coming from COTH
- Adds Biome specific blacklist for spawning parasites
- Allows for turning SRP lists to proper wildcardable lists (safer to use but enabling this makes you have to go through all SRP configs and fixing them)
- For performance, SRPMixins saves various results of String operations in cache instead of doing them over and over

### Tweaks intended for RLCraft
- Fix Lycanite spawner jsons not picking up SRP mobs

Suggested Config Files for running SRPMixins with RLCraft in RLCraft Parasited.zip

Built upon FermiumTemplateMod by fonnymunkey, needs FermiumBooter
https://github.com/fonnymunkey/FermiumTemplateMod/
