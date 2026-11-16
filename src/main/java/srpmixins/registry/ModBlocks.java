package srpmixins.registry;

import com.dhanantry.scapeandrunparasites.SRPMain;
import net.minecraft.block.Block;
import net.minecraft.client.renderer.block.model.ModelResourceLocation;
import net.minecraft.item.Item;
import net.minecraft.item.ItemBlock;
import net.minecraftforge.client.event.ModelRegistryEvent;
import net.minecraftforge.client.model.ModelLoader;
import net.minecraftforge.fml.relauncher.Side;
import net.minecraftforge.fml.relauncher.SideOnly;
import net.minecraftforge.event.RegistryEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import srpmixins.block.BlockBleachedBone;
import srpmixins.block.BlockRootLight;
import srpmixins.block.BlockSourcePortal;

@Mod.EventBusSubscriber
public class ModBlocks {
    //Always registered, so worlds don't lose the block when the source dimension gets toggled off and on again
    public static final BlockSourcePortal SOURCE_PORTAL = new BlockSourcePortal();
    public static final BlockBleachedBone BLEACHED_BONE = new BlockBleachedBone();
    public static final BlockRootLight ROOT_LIGHT = new BlockRootLight();

    @SubscribeEvent
    public static void registerBlocks(RegistryEvent.Register<Block> event) {
        event.getRegistry().registerAll(SOURCE_PORTAL, BLEACHED_BONE, ROOT_LIGHT);
    }

    /** Bleached bone gets an item, so it can be built with (the portal doesn't, it only exists in portal balls). */
    @SubscribeEvent
    public static void registerItems(RegistryEvent.Register<Item> event) {
        BLEACHED_BONE.setCreativeTab(SRPMain.SRP_CREATIVETAB);
        event.getRegistry().register(new ItemBlock(BLEACHED_BONE).setRegistryName(BLEACHED_BONE.getRegistryName()));
    }

    @SubscribeEvent @SideOnly(Side.CLIENT)
    public static void registerModels(ModelRegistryEvent event) {
        ModelLoader.setCustomModelResourceLocation(Item.getItemFromBlock(BLEACHED_BONE), 0,
                new ModelResourceLocation(BLEACHED_BONE.getRegistryName(), "inventory"));
    }
}
