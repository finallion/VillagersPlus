package com.lion.villagersplus.util;

import com.lion.villagersplus.VillagersPlus;
import com.lion.villagersplus.mixin.StructurePoolAccessor;
import com.mojang.datafixers.util.Pair;
import net.minecraft.core.Holder;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.MinecraftServer;
import net.minecraft.world.level.levelgen.structure.pools.SinglePoolElement;
import net.minecraft.world.level.levelgen.structure.pools.StructurePoolElement;
import net.minecraft.world.level.levelgen.structure.pools.StructureTemplatePool;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructureProcessorList;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Map;

public class StructurePoolAddition {
    private static final ResourceKey<StructureProcessorList> EMPTY_PROCESSOR_LIST_KEY = ResourceKey.create(Registries.PROCESSOR_LIST, Identifier.fromNamespaceAndPath("minecraft", "empty"));
    /// Replaces the chiseled stone of the miner house with ores. See [OreVeinProcessor].
    private static final ResourceKey<StructureProcessorList> MINER_PROCESSOR_LIST_KEY = ResourceKey.create(Registries.PROCESSOR_LIST, Identifier.fromNamespaceAndPath(VillagersPlus.MOD_ID, "miner_ores"));
    private static final int FOREIGN_WEIGHT_DIVISOR = 4;
    private static final Map<String, List<Identifier>> VILLAGE_POOLS = Map.of(
            "plains", pools("minecraft:village/plains/houses", "kaisyn:village/meadow_swiss/houses", "kaisyn:village/birch_forest_romanian/houses", "repurposed_structures:villages/oak/houses", "repurposed_structures:villages/birch/houses", "repurposed_structures:villages/cherry/houses"),
            "desert", pools("minecraft:village/desert/houses", "kaisyn:village/badlands_pueblo/houses", "repurposed_structures:villages/badlands/houses"),
            "savanna", pools("minecraft:village/savanna/houses"),
            "snowy", pools("minecraft:village/snowy/houses", "kaisyn:village/snowy_taiga_viking/houses", "repurposed_structures:villages/mountains/houses"),
            "taiga", pools("minecraft:village/taiga/houses", "kaisyn:village/old_growth_taiga_polish/houses", "repurposed_structures:villages/giant_taiga/houses")
    );

    private static List<Identifier> pools(String... ids) {
        return Arrays.stream(ids)
                .map(id -> Identifier.parse(id))
                .toList();
    }

    /// Foreign village pools are small. A quarter of the configured weight keeps their own houses in the majority.
    private static int weightFor(Identifier pool, int weight) {
        return pool.getNamespace().equals("minecraft") ? weight : (weight + 3) / FOREIGN_WEIGHT_DIVISOR;
    }

    /// The shaft mixin targets the vanilla jigsaw class. Repurposed Structures villages use their own class.
    private static boolean hasMinerShaft(Identifier pool) {
        return !pool.getNamespace().equals("repurposed_structures");
    }

    public static void registerJigsaws(MinecraftServer server) {
        Registry<StructureTemplatePool> templatePoolRegistry = server.registryAccess().lookupOrThrow(Registries.TEMPLATE_POOL);
        Registry<StructureProcessorList> processorListRegistry = server.registryAccess().lookupOrThrow(Registries.PROCESSOR_LIST);
        Holder<StructureProcessorList> minerProcessors = processorList(processorListRegistry, MINER_PROCESSOR_LIST_KEY);

        for (Identifier pool : VILLAGE_POOLS.get("plains")) {
            addBuildingToPool(templatePoolRegistry, processorListRegistry, pool, "villagersplus:village/plains/plains_alchemist", weightFor(pool, VillagersPlus.CONFIG.plains_alchemist_weight));
            addBuildingToPool(templatePoolRegistry, processorListRegistry, pool, "villagersplus:village/plains/plains_oceanographer", weightFor(pool, VillagersPlus.CONFIG.plains_oceanographer_weight));
            addBuildingToPool(templatePoolRegistry, processorListRegistry, pool, "villagersplus:village/plains/plains_horticulturist", weightFor(pool, VillagersPlus.CONFIG.plains_horticulturist_weight));
            addBuildingToPool(templatePoolRegistry, processorListRegistry, pool, "villagersplus:village/plains/plains_occultist", weightFor(pool, VillagersPlus.CONFIG.plains_occultist_weight));
            if (hasMinerShaft(pool)) {
                addBuildingToPool(templatePoolRegistry, pool, "villagersplus:village/plains/plains_miner", weightFor(pool, VillagersPlus.CONFIG.plains_miner_weight), minerProcessors);
            }
        }

        for (Identifier pool : VILLAGE_POOLS.get("taiga")) {
            addBuildingToPool(templatePoolRegistry, processorListRegistry, pool, "villagersplus:village/taiga/taiga_alchemist", weightFor(pool, VillagersPlus.CONFIG.taiga_alchemist_weight));
            addBuildingToPool(templatePoolRegistry, processorListRegistry, pool, "villagersplus:village/taiga/taiga_oceanographer", weightFor(pool, VillagersPlus.CONFIG.taiga_oceanographer_weight));
            addBuildingToPool(templatePoolRegistry, processorListRegistry, pool, "villagersplus:village/taiga/taiga_horticulturist", weightFor(pool, VillagersPlus.CONFIG.taiga_horticulturist_weight));
            addBuildingToPool(templatePoolRegistry, processorListRegistry, pool, "villagersplus:village/taiga/taiga_occultist", weightFor(pool, VillagersPlus.CONFIG.taiga_occultist_weight));
            if (hasMinerShaft(pool)) {
                addBuildingToPool(templatePoolRegistry, pool, "villagersplus:village/taiga/taiga_miner", weightFor(pool, VillagersPlus.CONFIG.taiga_miner_weight), minerProcessors);
            }
        }

        for (Identifier pool : VILLAGE_POOLS.get("savanna")) {
            addBuildingToPool(templatePoolRegistry, processorListRegistry, pool, "villagersplus:village/savanna/savanna_alchemist", weightFor(pool, VillagersPlus.CONFIG.savanna_alchemist_weight));
            addBuildingToPool(templatePoolRegistry, processorListRegistry, pool, "villagersplus:village/savanna/savanna_oceanographer", weightFor(pool, VillagersPlus.CONFIG.savanna_oceanographer_weight));
            addBuildingToPool(templatePoolRegistry, processorListRegistry, pool, "villagersplus:village/savanna/savanna_horticulturist", weightFor(pool, VillagersPlus.CONFIG.savanna_horticulturist_weight));
            addBuildingToPool(templatePoolRegistry, processorListRegistry, pool, "villagersplus:village/savanna/savanna_occultist", weightFor(pool, VillagersPlus.CONFIG.savanna_occultist_weight));
            addBuildingToPool(templatePoolRegistry, pool, "villagersplus:village/savanna/savanna_miner", weightFor(pool, VillagersPlus.CONFIG.savanna_miner_weight), minerProcessors);
        }

        for (Identifier pool : VILLAGE_POOLS.get("snowy")) {
            addBuildingToPool(templatePoolRegistry, processorListRegistry, pool, "villagersplus:village/snowy/snowy_alchemist", weightFor(pool, VillagersPlus.CONFIG.snowy_alchemist_weight));
            addBuildingToPool(templatePoolRegistry, processorListRegistry, pool, "villagersplus:village/snowy/snowy_oceanographer", weightFor(pool, VillagersPlus.CONFIG.snowy_oceanographer_weight));
            addBuildingToPool(templatePoolRegistry, processorListRegistry, pool, "villagersplus:village/snowy/snowy_horticulturist", weightFor(pool, VillagersPlus.CONFIG.snowy_horticulturist_weight));
            addBuildingToPool(templatePoolRegistry, processorListRegistry, pool, "villagersplus:village/snowy/snowy_occultist", weightFor(pool, VillagersPlus.CONFIG.snowy_occultist_weight));
        }

        for (Identifier pool : VILLAGE_POOLS.get("desert")) {
            addBuildingToPool(templatePoolRegistry, processorListRegistry, pool, "villagersplus:village/desert/desert_alchemist", weightFor(pool, VillagersPlus.CONFIG.desert_alchemist_weight));
            addBuildingToPool(templatePoolRegistry, processorListRegistry, pool, "villagersplus:village/desert/desert_oceanographer", weightFor(pool, VillagersPlus.CONFIG.desert_oceanographer_weight));
            addBuildingToPool(templatePoolRegistry, processorListRegistry, pool, "villagersplus:village/desert/desert_horticulturist", weightFor(pool, VillagersPlus.CONFIG.desert_horticulturist_weight));
            addBuildingToPool(templatePoolRegistry, processorListRegistry, pool, "villagersplus:village/desert/desert_occultist", weightFor(pool, VillagersPlus.CONFIG.desert_occultist_weight));
        }
    }

    public static void addBuildingToPool(
            Registry<StructureTemplatePool> templatePoolRegistry,
            Registry<StructureProcessorList> processorListRegistry,
            Identifier poolRL,
            String nbtPieceRL,
            int weight
    ) {
        addBuildingToPool(templatePoolRegistry, poolRL, nbtPieceRL, weight, processorListRegistry.getOrThrow(EMPTY_PROCESSOR_LIST_KEY));
    }

    /// Looks up a processor list, falling back to the empty one when a datapack removed ours.
    private static Holder<StructureProcessorList> processorList(
            Registry<StructureProcessorList> registry,
            ResourceKey<StructureProcessorList> key
    ) {
        return registry.get(key).map(entry -> (Holder<StructureProcessorList>) entry).orElseGet(() -> {
            VillagersPlus.LOGGER.warn("Processor list {} is missing, placing that building unprocessed", key.identifier());
            return registry.getOrThrow(EMPTY_PROCESSOR_LIST_KEY);
        });
    }

    public static void addBuildingToPool(
            Registry<StructureTemplatePool> templatePoolRegistry,
            Identifier poolRL,
            String nbtPieceRL,
            int weight,
            Holder<StructureProcessorList> processorList
    ) {
        StructureTemplatePool pool = templatePoolRegistry.getValue(poolRL);

        if (pool == null) {
            return;
        }

        SinglePoolElement piece = SinglePoolElement.single(nbtPieceRL, processorList).apply(StructureTemplatePool.Projection.RIGID);

        for (int i = 0; i < weight; i++) {
            ((StructurePoolAccessor) pool).getTemplates().add(piece);
        }

        List<Pair<StructurePoolElement, Integer>> listOfPieceEntries = new ArrayList<>(((StructurePoolAccessor) pool).getRawTemplates());
        listOfPieceEntries.add(new Pair<>(piece, weight));
        ((StructurePoolAccessor) pool).setRawTemplates(listOfPieceEntries);
    }
}
