package org.hanayori.scilla.world;

import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.world.AsyncStructureSpawnEvent;
import org.bukkit.event.world.WorldInitEvent;
import org.bukkit.generator.structure.Structure;
import org.hanayori.aster.component.Service;

/** Passes structures to the world's generator before the terrain around them is generated. */
@Service
public class StructureListener implements Listener {

    @EventHandler
    public void onWorldInit(WorldInitEvent event) {
        if (event.getWorld().getGenerator() instanceof ScillaChunkGenerator generator) {
            generator.loadStructures(event.getWorld().getWorldPath());
        }
    }

    @EventHandler(priority = EventPriority.HIGHEST, ignoreCancelled = true)
    public void onStructureSpawn(AsyncStructureSpawnEvent event) {
        // Trail ruins are buried on purpose, so the land above them doesn't need to be level
        boolean buried = Structure.TRAIL_RUINS.equals(event.getStructure());
        if (event.getWorld().getGenerator() instanceof ScillaChunkGenerator generator
                && !generator.acceptStructure(event.getBoundingBox(), buried)) {
            event.setCancelled(true);
        }
    }
}
