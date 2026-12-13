package srpmixins.sourcedim.roots;

import com.dhanantry.scapeandrunparasites.init.SRPBlocks;
import com.dhanantry.scapeandrunparasites.util.ParasiteEventWorld;
import com.dhanantry.scapeandrunparasites.world.SRPWorldData;
import net.minecraft.block.Block;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.network.play.server.SPacketSoundEffect;
import net.minecraft.util.SoundCategory;
import net.minecraft.util.SoundEvent;
import net.minecraft.util.text.TextComponentString;
import net.minecraftforge.common.DimensionManager;
import srpmixins.registry.ModSounds;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;
import net.minecraft.world.WorldServer;
import net.minecraftforge.event.entity.player.PlayerEvent;
import net.minecraftforge.event.world.BlockEvent;
import net.minecraftforge.event.world.ExplosionEvent;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import net.minecraftforge.fml.common.gameevent.TickEvent;
import srpmixins.config.ConfigHandler;
import srpmixins.config.IntRange;
import srpmixins.mixin.sourcedim.SRPWorldDataAccessor;
import srpmixins.sourcedim.SRPWorldProvider;
import srpmixins.sourcedim.portal.SourcePortalData;
import srpmixins.sourcedim.portal.SourcePortals;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;

/**
 * Root organs: every node and colony in the {@link srpmixins.config.folders.SourceDimConfig#rootDimensions} dimensions
 * gets a root in the source dimension at the same x/z.
 * <ul>
 *     <li>In its own dimension, a portal Big Ball grows near the node/colony, leading to the root.
 *     The core can't be broken there anymore (only in creative).</li>
 *     <li>The root grows the first time its area in the source dimension is loaded, with a portal Big Ball next to it
 *     as the way back.</li>
 *     <li>Destroying the root's core kills the node/colony. A node's parasite biome then recedes, see {@link RootRecession}.</li>
 * </ul>
 * Everything runs from world ticks, so nodes that were made while their dimension or the source dimension wasn't loaded
 * still get handled once they are.
 */
public class SourceRoots {

    /** How often (in ticks) each world checks its nodes, colonies and roots. */
    private static final int CHECK_INTERVAL = 40;

    /** A root grows once the source dimension has the chunks this far around it loaded: as far as its portal ball can be, plus the ball itself. */
    private static int rootLoadedRadius() {
        return Math.max(16, RootGenerator.portalDistance().getMax() + 8);
    }

    /** The node's ball only grows once the chunks this far around the core are loaded, so it doesn't load new ones. */
    private static final int NODE_BALL_LOADED_RADIUS = 40;

    /** Roots within this distance of a portal trip's destination grow right away, so the trip arrives at the root. */
    private static final double ROOT_GROW_ON_ARRIVAL_RADIUS = 96.0D;

    public static boolean isRootDimension(int dimension) {
        if (dimension == SRPWorldProvider.DIMENSION_ID) return false;
        for (int dim : ConfigHandler.tweaks.sourcedim.roots.rootDimensions) if (dim == dimension) return true;
        return false;
    }

    /** Where the node compass points in the source dimension: the closest node root, there are no nodes there */
    public static BlockPos nearestNodeRootForCompass(World world, BlockPos currentPos) {
        BlockPos nearest = null;
        double nearestDistSq = Double.MAX_VALUE;
        for (SourceRootData.Root root : SourceRootData.get(world).roots) {
            if (root.colony || root.pendingKill) continue;
            //Roots that haven't grown yet will grow right there
            BlockPos target = root.rootCorePos != null ? root.rootCorePos : new BlockPos(root.corePos.getX(), currentPos.getY(), root.corePos.getZ());
            double distSq = target.distanceSq(currentPos);
            if (distSq < nearestDistSq) {
                nearestDistSq = distSq;
                nearest = target;
            }
        }
        return nearest;
    }

    static boolean isCore(Block block) {
        return block == SRPBlocks.BiomeHeart || block == SRPBlocks.ColonyHeart;
    }

    // ---------------------------------------------------------------------------------------------------------------
    // Ticking
    // ---------------------------------------------------------------------------------------------------------------

    @SubscribeEvent
    public void onWorldTick(TickEvent.WorldTickEvent event) {
        if (event.phase != TickEvent.Phase.END || event.world.isRemote) return;
        World world = event.world;
        if (SRPWorldProvider.isSourceDimension(world)) RootAlert.tick(world);
        if (world.getTotalWorldTime() % CHECK_INTERVAL != 0) return;

        int dimension = world.provider.getDimension();
        SourceRootData data = SourceRootData.get(world);

        if (dimension == SRPWorldProvider.DIMENSION_ID) {
            for (SourceRootData.Root root : data.roots) {
                if (root.pendingKill) continue;
                if (root.rootCorePos == null) {
                    BlockPos center = new BlockPos(root.corePos.getX(), 100, root.corePos.getZ());
                    if (world.isAreaLoaded(center, rootLoadedRadius())) growRoot(world, data, root);
                } else if (world.isBlockLoaded(root.rootCorePos) && !isCore(world.getBlockState(root.rootCorePos).getBlock())) {
                    //Root core is gone: the node/colony dies, the next time its dimension ticks
                    root.pendingKill = true;
                    data.markDirty();
                }
            }
        } else if (isRootDimension(dimension)) {
            syncWithSRP(world, data, false);
            syncWithSRP(world, data, true);
            for (Iterator<SourceRootData.Root> it = data.roots.iterator(); it.hasNext(); ) {
                SourceRootData.Root root = it.next();
                if (root.dimension != dimension) continue;
                if (root.pendingKill) {
                    if (killNodeOrColony(world, data, root)) {
                        it.remove();
                        data.markDirty();
                    }
                } else if (!root.converted) {
                    growNodeBall(world, data, root);
                }
            }
            RootRecession.tick(world, data);
        }
    }

    /**
     * Adds a root for every node/colony SRP knows about in this dimension that doesn't have one yet, and drops roots
     * whose node/colony is gone some other way (creative mode, commands). Their portal ball stays.
     */
    private static void syncWithSRP(World world, SourceRootData data, boolean colonies) {
        SRPWorldDataAccessor srp = (SRPWorldDataAccessor) SRPWorldData.get(world);
        List<Integer> xs = colonies ? srp.srpmixins$getColonyX() : srp.srpmixins$getNodeX();
        List<Integer> ys = colonies ? srp.srpmixins$getColonyY() : srp.srpmixins$getNodeY();
        List<Integer> zs = colonies ? srp.srpmixins$getColonyZ() : srp.srpmixins$getNodeZ();
        int dimension = world.provider.getDimension();

        for (int i = 0; i < xs.size(); i++) {
            if (data.find(dimension, colonies, xs.get(i), zs.get(i)) != null) continue;
            SourceRootData.Root root = new SourceRootData.Root();
            root.dimension = dimension;
            root.colony = colonies;
            root.corePos = new BlockPos(xs.get(i), ys.get(i), zs.get(i));
            data.roots.add(root);
            data.markDirty();
        }

        for (Iterator<SourceRootData.Root> it = data.roots.iterator(); it.hasNext(); ) {
            SourceRootData.Root root = it.next();
            if (root.dimension != dimension || root.colony != colonies || root.pendingKill) continue;
            if (indexOf(xs, zs, root.corePos.getX(), root.corePos.getZ()) >= 0) continue;
            it.remove();
            data.markDirty();
        }
    }

    private static int indexOf(List<Integer> xs, List<Integer> zs, int x, int z) {
        for (int i = 0; i < xs.size(); i++) if (xs.get(i) == x && zs.get(i) == z) return i;
        return -1;
    }

    /** Grows the portal ball near a node/colony, once its core is there and its surroundings are loaded. */
    private static void growNodeBall(World world, SourceRootData data, SourceRootData.Root root) {
        BlockPos core = root.corePos;
        if (!world.isAreaLoaded(core, NODE_BALL_LOADED_RADIUS)) return;
        if (!isCore(world.getBlockState(core).getBlock())) return;
        IntRange distance = ConfigHandler.tweaks.sourcedim.roots.portalBallDistance;
        root.nodePortalPos = SourcePortals.growPortalBallNear(world, core.getX(), core.getY(), core.getZ(), distance.min, distance.getMax());
        //Marked done even if no ball fit, so it doesn't try (and carve) again every few seconds
        root.converted = true;
        data.markDirty();
    }

    private static void growRoot(World sourceWorld, SourceRootData data, SourceRootData.Root root) {
        RootGenerator.Result result = RootGenerator.generate(sourceWorld, root.corePos.getX(), root.corePos.getZ(), root.colony);
        root.rootCorePos = result.core;
        data.markDirty();
    }

    /**
     * Grows the roots near a portal trip's destination in the source dimension right away (loading their chunks),
     * so the trip arrives at the root instead of growing a new Big Ball.
     */
    public static void growRootsNear(WorldServer sourceWorld, double x, double z) {
        SourceRootData data = SourceRootData.get(sourceWorld);
        double maxDistSq = ROOT_GROW_ON_ARRIVAL_RADIUS * ROOT_GROW_ON_ARRIVAL_RADIUS;
        for (SourceRootData.Root root : new ArrayList<>(data.roots)) {
            if (root.rootCorePos != null || root.pendingKill) continue;
            double dx = root.corePos.getX() - x, dz = root.corePos.getZ() - z;
            if (dx * dx + dz * dz <= maxDistSq) growRoot(sourceWorld, data, root);
        }
    }

    /**
     * Kills the node/colony of a destroyed root in its own dimension.
     * @return true once done (SRP list updated and the blocks removed)
     */
    private static boolean killNodeOrColony(World world, SourceRootData data, SourceRootData.Root root) {
        BlockPos core = root.corePos;
        SRPWorldDataAccessor srp = (SRPWorldDataAccessor) SRPWorldData.get(world);
        List<Integer> xs = root.colony ? srp.srpmixins$getColonyX() : srp.srpmixins$getNodeX();
        List<Integer> zs = root.colony ? srp.srpmixins$getColonyZ() : srp.srpmixins$getNodeZ();

        if (indexOf(xs, zs, core.getX(), core.getZ()) >= 0) {
            if (root.colony) {
                ParasiteEventWorld.removeColonyInWorld(world, core);
            } else {
                int age = ParasiteEventWorld.getHeartAgePostion(world, core);
                ParasiteEventWorld.removeHeartInWorld(world, core);
                //No longer a portal, so its ball isn't protected and recedes with the rest of the biome
                if (root.nodePortalPos != null) SourcePortalData.get(world).remove(root.nodePortalPos);
                RootRecession.start(world, data, core, age);
            }
            announceDeath(world, root.colony);
        }

        //The blocks can only go once the chunk is loaded, until then the root stays in the list
        if (!world.isBlockLoaded(core)) return false;
        if (isCore(world.getBlockState(core).getBlock())) world.setBlockToAir(core);
        return true;
    }

    /**
     * Tells everyone in the node's dimension and in the source dimension that it died, like SRP's warning when a node
     * appears, and plays SRP's warning sound reversed and fading out for each of them.
     */
    private static void announceDeath(World nodeWorld, boolean colony) {
        String message = colony ? ConfigHandler.tweaks.sourcedim.roots.colonyDeathMessage : ConfigHandler.tweaks.sourcedim.roots.nodeDeathMessage;
        SoundEvent sound = colony ? ModSounds.COLONY_DEATH : ModSounds.NODE_DEATH;
        List<EntityPlayer> players = new ArrayList<>(nodeWorld.playerEntities);
        World source = DimensionManager.getWorld(SRPWorldProvider.DIMENSION_ID);
        if (source != null) players.addAll(source.playerEntities);

        for (EntityPlayer player : players) {
            if (!(player instanceof EntityPlayerMP)) continue;
            if (!message.isEmpty()) player.sendMessage(new TextComponentString(message));
            ((EntityPlayerMP) player).connection.sendPacket(new SPacketSoundEffect(sound, SoundCategory.HOSTILE,
                    player.posX, player.posY, player.posZ, 1.0F, 1.0F));
        }
    }

    // ---------------------------------------------------------------------------------------------------------------
    // Cores can't be broken outside the source dimension anymore
    // ---------------------------------------------------------------------------------------------------------------

    private static boolean isProtectedCore(World world, BlockPos pos) {
        return isRootDimension(world.provider.getDimension()) && isCore(world.getBlockState(pos).getBlock());
    }

    @SubscribeEvent
    public void onBreakSpeed(PlayerEvent.BreakSpeed event) {
        if (event.getEntityPlayer().isCreative()) return;
        if (isRootDimension(event.getEntityPlayer().world.provider.getDimension()) && isCore(event.getState().getBlock()))
            event.setNewSpeed(0.0F);
    }

    @SubscribeEvent
    public void onBreak(BlockEvent.BreakEvent event) {
        if (event.getPlayer() != null && event.getPlayer().isCreative()) return;
        if (event.getWorld() instanceof World && isProtectedCore((World) event.getWorld(), event.getPos())) event.setCanceled(true);
    }

    @SubscribeEvent
    public void onExplosion(ExplosionEvent.Detonate event) {
        World world = event.getWorld();
        if (!isRootDimension(world.provider.getDimension())) return;
        event.getAffectedBlocks().removeIf(pos -> isCore(world.getBlockState(pos).getBlock()));
    }
}
