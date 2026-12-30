package ru.companionlife.world;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.level.storage.LevelResource;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructurePlaceSettings;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructureTemplate;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.level.LevelEvent;
import ru.companionlife.CompanionLife;
import ru.companionlife.entity.CompanionEntity;
import ru.companionlife.registry.ModEntities;

/**
 * On a brand new world, place one companion house next to the spawn point.
 * The house is Alice's or Mira's, chosen at random, and the companion waits inside.
 * A flag file in the world folder makes sure this runs only once.
 * Older worlds get the houses from the normal worldgen structure set (use /locate).
 */
@EventBusSubscriber(modid = CompanionLife.MOD_ID)
public final class CompanionWorldEvents {
    private static final String FLAG_FILE = "companionlife_spawn_house.flag";

    private CompanionWorldEvents() {}

    @SubscribeEvent
    public static void onLevelLoad(LevelEvent.Load event) {
        if (!(event.getLevel() instanceof ServerLevel level)) return;
        if (level.dimension() != Level.OVERWORLD) return;

        MinecraftServer server = level.getServer();
        Path flag = server.getWorldPath(LevelResource.ROOT).resolve(FLAG_FILE);
        if (Files.exists(flag)) return;
        try {
            Files.createFile(flag);
        } catch (IOException e) {
            return;
        }

        boolean alice = level.random.nextBoolean();
        int characterId = alice ? 0 : 1;
        ResourceLocation templateId = ResourceLocation.fromNamespaceAndPath(CompanionLife.MOD_ID,
                alice ? "alice_house" : "mira_house");

        BlockPos spawn = level.getSharedSpawnPos();
        int x = spawn.getX() + 8;
        int z = spawn.getZ() + 8;
        int y = level.getHeight(Heightmap.Types.WORLD_SURFACE, x, z);
        BlockPos origin = new BlockPos(x, y, z);

        StructureTemplate template = server.getStructureManager().getOrCreate(templateId);
        template.placeInWorld(level, origin, origin, new StructurePlaceSettings(), level.random, Block.UPDATE_CLIENTS);

        CompanionEntity companion = ModEntities.COMPANION.get().create(level);
        if (companion == null) return;
        companion.setCharacterId(characterId);
        companion.setFollowing(false); // waits at home until someone talks to her
        companion.moveTo(x + 3.5, y + 1, z + 3.5, 0, 0);
        level.addFreshEntity(companion);
    }
}
