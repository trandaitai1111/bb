package ac.grim.grimac.platform.bukkit.events;

import ac.grim.grimac.GrimAPI;
import ac.grim.grimac.platform.bukkit.utils.convert.BukkitConversionUtils;
import ac.grim.grimac.player.GrimPlayer;
import ac.grim.grimac.shaded.com.github.retrooper.packetevents.protocol.world.BlockFace;
import ac.grim.grimac.shaded.com.github.retrooper.packetevents.util.Vector3d;
import ac.grim.grimac.shaded.com.github.retrooper.packetevents.util.Vector3i;
import ac.grim.grimac.utils.collisions.datatypes.SimpleCollisionBox;
import ac.grim.grimac.utils.data.PistonData;
import java.util.ArrayList;
import java.util.List;
import org.bukkit.Material;
import org.bukkit.block.Block;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.block.BlockPistonExtendEvent;
import org.bukkit.event.block.BlockPistonRetractEvent;

public class PistonEvent implements Listener {
   private final Material SLIME_BLOCK = Material.getMaterial("SLIME_BLOCK");
   private final Material HONEY_BLOCK = Material.getMaterial("HONEY_BLOCK");
   private static final double MAX_HORIZONTAL_DISTANCE = (double)24.0F;
   private static final double MAX_VERTICAL_DISTANCE = (double)64.0F;

   private static boolean isCloseEnough(Vector3i vectorA, Vector3d vectorB) {
      return Math.abs((double)vectorA.getX() - vectorB.getX()) <= (double)24.0F && Math.abs((double)vectorA.getY() - vectorB.getY()) <= (double)64.0F && Math.abs((double)vectorA.getZ() - vectorB.getZ()) <= (double)24.0F;
   }

   @EventHandler(
      priority = EventPriority.MONITOR,
      ignoreCancelled = true
   )
   public void onPistonPushEvent(BlockPistonExtendEvent event) {
      boolean hasSlimeBlock = false;
      boolean hasHoneyBlock = false;
      List<SimpleCollisionBox> boxes = new ArrayList();

      for(Block block : event.getBlocks()) {
         boxes.add((new SimpleCollisionBox((double)0.0F, (double)0.0F, (double)0.0F, (double)1.0F, (double)1.0F, (double)1.0F, true)).offset((double)block.getX(), (double)block.getY(), (double)block.getZ()));
         boxes.add((new SimpleCollisionBox((double)0.0F, (double)0.0F, (double)0.0F, (double)1.0F, (double)1.0F, (double)1.0F, true)).offset((double)(block.getX() + event.getDirection().getModX()), (double)(block.getY() + event.getDirection().getModY()), (double)(block.getZ() + event.getDirection().getModZ())));
         if (block.getType() == this.SLIME_BLOCK) {
            hasSlimeBlock = true;
         }

         if (block.getType() == this.HONEY_BLOCK) {
            hasHoneyBlock = true;
         }
      }

      Block piston = event.getBlock();
      boxes.add((new SimpleCollisionBox((double)0.0F, (double)0.0F, (double)0.0F, (double)1.0F, (double)1.0F, (double)1.0F, true)).offset((double)(piston.getX() + event.getDirection().getModX()), (double)(piston.getY() + event.getDirection().getModY()), (double)(piston.getZ() + event.getDirection().getModZ())));
      int chunkX = event.getBlock().getX() >> 4;
      int chunkZ = event.getBlock().getZ() >> 4;
      BlockFace blockFace = BukkitConversionUtils.fromBukkitFace(event.getDirection());
      Vector3i sourcePos = new Vector3i(piston.getX(), piston.getY(), piston.getZ());

      for(GrimPlayer player : GrimAPI.INSTANCE.getPlayerDataManager().getEntries()) {
         if (isCloseEnough(sourcePos, player.compensatedEntities.self.trackedServerPosition.getPos()) && player.compensatedWorld.isChunkLoaded(chunkX, chunkZ)) {
            int lastTrans = player.lastTransactionSent.get();
            PistonData data = new PistonData(blockFace, boxes, lastTrans, true, hasSlimeBlock, hasHoneyBlock);
            player.latencyUtils.addRealTimeTaskAsync(lastTrans, () -> player.compensatedWorld.activePistons.add(data));
         }
      }

   }

   @EventHandler(
      priority = EventPriority.MONITOR,
      ignoreCancelled = true
   )
   public void onPistonRetractEvent(BlockPistonRetractEvent event) {
      boolean hasSlimeBlock = false;
      boolean hasHoneyBlock = false;
      List<SimpleCollisionBox> boxes = new ArrayList();
      BlockFace face = BukkitConversionUtils.fromBukkitFace(event.getDirection());
      if (event.getBlocks().isEmpty()) {
         Block piston = event.getBlock();
         boxes.add((new SimpleCollisionBox((double)0.0F, (double)0.0F, (double)0.0F, (double)1.0F, (double)1.0F, (double)1.0F, true)).offset((double)(piston.getX() + face.getModX()), (double)(piston.getY() + face.getModY()), (double)(piston.getZ() + face.getModZ())));
      }

      for(Block block : event.getBlocks()) {
         boxes.add((new SimpleCollisionBox((double)0.0F, (double)0.0F, (double)0.0F, (double)1.0F, (double)1.0F, (double)1.0F, true)).offset((double)block.getX(), (double)block.getY(), (double)block.getZ()));
         boxes.add((new SimpleCollisionBox((double)0.0F, (double)0.0F, (double)0.0F, (double)1.0F, (double)1.0F, (double)1.0F, true)).offset((double)(block.getX() + face.getModX()), (double)(block.getY() + face.getModY()), (double)(block.getZ() + face.getModZ())));
         if (block.getType() == this.SLIME_BLOCK) {
            hasSlimeBlock = true;
         }

         if (block.getType() == this.HONEY_BLOCK) {
            hasHoneyBlock = true;
         }
      }

      int chunkX = event.getBlock().getX() >> 4;
      int chunkZ = event.getBlock().getZ() >> 4;
      Vector3i sourcePos = new Vector3i(event.getBlock().getX(), event.getBlock().getY(), event.getBlock().getZ());

      for(GrimPlayer player : GrimAPI.INSTANCE.getPlayerDataManager().getEntries()) {
         if (isCloseEnough(sourcePos, player.compensatedEntities.self.trackedServerPosition.getPos()) && player.compensatedWorld.isChunkLoaded(chunkX, chunkZ)) {
            int lastTrans = player.lastTransactionSent.get();
            PistonData data = new PistonData(face, boxes, lastTrans, false, hasSlimeBlock, hasHoneyBlock);
            player.latencyUtils.addRealTimeTaskAsync(lastTrans, () -> player.compensatedWorld.activePistons.add(data));
         }
      }

   }
}
