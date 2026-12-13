# Moved

The adaptation capability was replaced: 
adaptations now stay in SRP's own armor NBT, 
and the parsed version is cached on the ItemStack via a interface+field injection by mixin.
That needs no extra syncing to the client, as the data runs on the stacks NBT

- New version: [util/adaptation](../../util/adaptation) and [AdaptationItemStackMixin](../../mixin/vanilla/AdaptationItemStackMixin.java)
- Old capability version: [2.10.2.1](https://github.com/Nischhelm/SRPMixins/tree/2.10.2.1/src/main/java/srpmixins/capability/adaptation)
