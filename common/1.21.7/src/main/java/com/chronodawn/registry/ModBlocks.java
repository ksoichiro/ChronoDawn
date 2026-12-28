package com.chronodawn.registry;

import com.chronodawn.ChronoDawn;
import com.chronodawn.compat.CompatBlockProperties;
import com.chronodawn.blocks.BossRoomBoundaryMarkerBlock;
import com.chronodawn.blocks.BossRoomDoorBlock;
import com.chronodawn.blocks.EntropyCryptTrapdoorBlock;
import com.chronodawn.blocks.ChronoDawnPortalBlock;
import com.chronodawn.blocks.ChronoCoralBlock;
import com.chronodawn.blocks.ClockstoneBlock;
import com.chronodawn.blocks.ClockstoneOre;
import com.chronodawn.blocks.ChroniteOre;
import com.chronodawn.blocks.ChroniteBlock;
import com.chronodawn.blocks.ClockstoneSlab;
import com.chronodawn.blocks.ClockstoneStairs;
import com.chronodawn.blocks.ClockstoneWall;
import com.chronodawn.blocks.ClockTowerTeleporterBlock;
import com.chronodawn.blocks.MemorialPlateBlock;
import com.chronodawn.blocks.TimeCairnDialBlock;
import com.chronodawn.blocks.TimeWellStoneBlock;
import com.chronodawn.blocks.WatchmakerChestBlock;
import com.chronodawn.blocks.SundialGnomonBlock;
import com.chronodawn.blocks.ClockworkBlock;
import com.chronodawn.blocks.ClockworkDialBlock;
import com.chronodawn.blocks.FlowGaugeBlock;
import com.chronodawn.blocks.DecorativeWaterBlock;
import com.chronodawn.blocks.FruitOfTimeBlock;
import com.chronodawn.blocks.FrozenTimeIceBlock;
import com.chronodawn.blocks.ReversingTimeSandstone;
import com.chronodawn.blocks.TemporalBricksBlock;
import com.chronodawn.blocks.TemporalBricksSlab;
import com.chronodawn.blocks.TemporalBricksStairs;
import com.chronodawn.blocks.TemporalBricksWall;
import com.chronodawn.blocks.TemporalMossBlock;
import com.chronodawn.blocks.TemporalDirtBlock;
import com.chronodawn.blocks.TemporalFarmlandBlock;
import com.chronodawn.blocks.TemporalGrassBlock;
import com.chronodawn.blocks.CoarseTemporalDirtBlock;
import com.chronodawn.blocks.TemporalStoneBlock;
import com.chronodawn.blocks.TemporalCobblestoneBlock;
import com.chronodawn.blocks.TemporalStoneStairs;
import com.chronodawn.blocks.TemporalStoneSlab;
import com.chronodawn.blocks.TemporalStoneWall;
import com.chronodawn.blocks.SmoothTemporalStoneBlock;
import com.chronodawn.blocks.SmoothTemporalStoneSlab;
import com.chronodawn.blocks.TemporalCobblestoneStairs;
import com.chronodawn.blocks.TemporalCobblestoneSlab;
import com.chronodawn.blocks.TemporalCobblestoneWall;
import com.chronodawn.blocks.MossyTemporalCobblestoneBlock;
import com.chronodawn.blocks.MossyTemporalCobblestoneStairs;
import com.chronodawn.blocks.MossyTemporalCobblestoneSlab;
import com.chronodawn.blocks.MossyTemporalCobblestoneWall;
import com.chronodawn.blocks.DawnstoneBlock;
import com.chronodawn.blocks.DawnstoneStairs;
import com.chronodawn.blocks.DawnstoneSlab;
import com.chronodawn.blocks.DawnstoneWall;
import com.chronodawn.blocks.DuskstoneBlock;
import com.chronodawn.blocks.DuskstoneStairs;
import com.chronodawn.blocks.DuskstoneSlab;
import com.chronodawn.blocks.DuskstoneWall;
import com.chronodawn.blocks.PolishedDawnstoneBlock;
import com.chronodawn.blocks.PolishedDawnstoneStairs;
import com.chronodawn.blocks.PolishedDawnstoneSlab;
import com.chronodawn.blocks.PolishedDuskstoneBlock;
import com.chronodawn.blocks.PolishedDuskstoneStairs;
import com.chronodawn.blocks.PolishedDuskstoneSlab;
import com.chronodawn.blocks.TemporalStoneBricksBlock;
import com.chronodawn.blocks.TemporalStoneBricksStairs;
import com.chronodawn.blocks.TemporalStoneBricksSlab;
import com.chronodawn.blocks.TemporalStoneBricksWall;
import com.chronodawn.blocks.MossyTemporalStoneBricksBlock;
import com.chronodawn.blocks.CrackedTemporalStoneBricksBlock;
import com.chronodawn.blocks.ChiseledTemporalStoneBricksBlock;
import com.chronodawn.blocks.MossyTemporalStoneBricksStairs;
import com.chronodawn.blocks.MossyTemporalStoneBricksSlab;
import com.chronodawn.blocks.MossyTemporalStoneBricksWall;
import com.chronodawn.blocks.TemporalStoneButton;
import com.chronodawn.blocks.TemporalStonePressurePlate;
import com.chronodawn.blocks.TemporalPointedDripstoneBlock;
import com.chronodawn.blocks.TemporalSand;
import com.chronodawn.blocks.TemporalGravel;
import com.chronodawn.blocks.TemporalSandstone;
import com.chronodawn.blocks.TemporalSandstoneStairs;
import com.chronodawn.blocks.TemporalSandstoneSlab;
import com.chronodawn.blocks.TemporalSandstoneWall;
import com.chronodawn.blocks.TemporalParticleEmitterBlock;
import com.chronodawn.blocks.TimeCrystalBlock;
import com.chronodawn.blocks.EntropyCrystalOre;
import com.chronodawn.blocks.TemporalAmberOre;
import com.chronodawn.blocks.TemporalCoalOre;
import com.chronodawn.blocks.TemporalGoldOre;
import com.chronodawn.blocks.TemporalIronOre;
import com.chronodawn.blocks.TemporalRedstoneOre;
import com.chronodawn.blocks.TimeCrystalOre;
import com.chronodawn.blocks.TimeWoodButton;
import com.chronodawn.blocks.TimeWoodDoor;
import com.chronodawn.blocks.TimeWoodFence;
import com.chronodawn.blocks.TimeWoodFenceGate;
import com.chronodawn.blocks.TimeWoodLeaves;
import com.chronodawn.blocks.TimeWoodLog;
import com.chronodawn.blocks.TimeWoodPlanks;
import com.chronodawn.blocks.TimeWoodPressurePlate;
import com.chronodawn.blocks.TimeWoodSapling;
import com.chronodawn.blocks.TimeWoodSlab;
import com.chronodawn.blocks.TimeWoodStairs;
import com.chronodawn.blocks.TimeWoodTrapdoor;
import com.chronodawn.blocks.StrippedTimeWoodLog;
import com.chronodawn.blocks.UnstableFungus;
import com.chronodawn.blocks.DarkTimeWoodLog;
import com.chronodawn.blocks.DarkTimeWoodLeaves;
import com.chronodawn.blocks.DarkTimeWoodPlanks;
import com.chronodawn.blocks.DarkTimeWoodStairs;
import com.chronodawn.blocks.DarkTimeWoodSlab;
import com.chronodawn.blocks.DarkTimeWoodFence;
import com.chronodawn.blocks.StrippedDarkTimeWoodLog;
import com.chronodawn.blocks.DarkTimeWoodDoor;
import com.chronodawn.blocks.DarkTimeWoodTrapdoor;
import com.chronodawn.blocks.DarkTimeWoodFenceGate;
import com.chronodawn.blocks.DarkTimeWoodButton;
import com.chronodawn.blocks.DarkTimeWoodPressurePlate;
import com.chronodawn.blocks.DarkTimeWoodSapling;
import com.chronodawn.blocks.AncientTimeWoodLog;
import com.chronodawn.blocks.AncientTimeWoodLeaves;
import com.chronodawn.blocks.AncientTimeWoodPlanks;
import com.chronodawn.blocks.AncientTimeWoodStairs;
import com.chronodawn.blocks.AncientTimeWoodSlab;
import com.chronodawn.blocks.AncientTimeWoodFence;
import com.chronodawn.blocks.StrippedAncientTimeWoodLog;
import com.chronodawn.blocks.AncientTimeWoodDoor;
import com.chronodawn.blocks.AncientTimeWoodTrapdoor;
import com.chronodawn.blocks.AncientTimeWoodFenceGate;
import com.chronodawn.blocks.AncientTimeWoodButton;
import com.chronodawn.blocks.AncientTimeWoodPressurePlate;
import com.chronodawn.blocks.AncientTimeWoodSapling;
import com.chronodawn.blocks.TimeWheatBlock;
import com.chronodawn.blocks.TimeWheatBaleBlock;
import com.chronodawn.blocks.TemporalRootBlock;
import com.chronodawn.blocks.ChronoMelonStemBlock;
import com.chronodawn.blocks.AttachedChronoMelonStemBlock;
import com.chronodawn.blocks.ChronoMelonBlock;
import com.chronodawn.blocks.TimelessMushroomBlock;
import com.chronodawn.blocks.TimeBlossomBlock;
import com.chronodawn.blocks.ChronoBloomBlock;
import com.chronodawn.blocks.PottedChronoBloomBlock;
import com.chronodawn.blocks.DawnBellBlock;
import com.chronodawn.blocks.DuskBellBlock;
import com.chronodawn.blocks.TemporalTallGrassBlock;
import com.chronodawn.blocks.TemporalFernBlock;
import com.chronodawn.blocks.TemporalShortGrassBlock;
import com.chronodawn.blocks.FadedTemporalGrassBlock;
import com.chronodawn.blocks.TemporalDeadBushBlock;
import com.chronodawn.blocks.TemporalKelpBlock;
import com.chronodawn.blocks.TemporalKelpPlantBlock;
import com.chronodawn.blocks.TemporalSeagrassBlock;
import com.chronodawn.blocks.TallTemporalSeagrassBlock;
import com.chronodawn.blocks.LumenPolypBlock;
import com.chronodawn.blocks.TimeTorchBlock;
import com.chronodawn.blocks.WallTimeTorchBlock;
import com.chronodawn.blocks.TemporalLanternBlock;
import com.chronodawn.blocks.DawnLanternBlock;
import com.chronodawn.blocks.DuskLanternBlock;
import com.chronodawn.blocks.DeepslateTemporalStoneBlock;
import com.chronodawn.blocks.CobbledDeepslateTemporalStoneBlock;
import com.chronodawn.blocks.CobbledDeepslateTemporalStoneStairs;
import com.chronodawn.blocks.CobbledDeepslateTemporalStoneSlab;
import com.chronodawn.blocks.CobbledDeepslateTemporalStoneWall;
import com.chronodawn.blocks.PolishedDeepslateTemporalStoneBlock;
import com.chronodawn.blocks.PolishedDeepslateTemporalStoneStairs;
import com.chronodawn.blocks.PolishedDeepslateTemporalStoneSlab;
import com.chronodawn.blocks.PolishedDeepslateTemporalStoneWall;
import com.chronodawn.blocks.DeepslateTemporalAmberOre;
import com.chronodawn.blocks.DeepslateTemporalGoldOre;
import com.chronodawn.blocks.DeepslateTemporalRedstoneOre;
import com.chronodawn.blocks.DeepslateClockstoneOre;
import com.chronodawn.blocks.DeepslateChroniteOre;
import com.chronodawn.registry.ModFluids;
import dev.architectury.registry.registries.DeferredRegister;
import dev.architectury.registry.registries.RegistrySupplier;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.FlowerPotBlock;
import net.minecraft.world.level.block.RotatedPillarBlock;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.material.MapColor;
import com.chronodawn.registry.ModBlockId;

/**
 * Architectury Registry wrapper for custom blocks.
 *
 * This class provides a centralized registry for all custom blocks in the ChronoDawn mod.
 * Using Architectury's DeferredRegister ensures cross-loader compatibility between NeoForge and Fabric.
 */
public class ModBlocks {
    public static final DeferredRegister<Block> BLOCKS = DeferredRegister.create(ChronoDawn.MOD_ID, Registries.BLOCK);

    /**
     * Clockstone Ore - Found in Overworld (Ancient Ruins) and ChronoDawn dimension.
     * Drops Clockstone item when mined with appropriate tool.
     */
    public static final RegistrySupplier<Block> CLOCKSTONE_ORE = BLOCKS.register(
        ModBlockId.CLOCKSTONE_ORE.id(),
        () -> new ClockstoneOre(ClockstoneOre.createProperties())
    );

    /**
     * Time Crystal Ore - Rare ore found in ChronoDawn dimension.
     * Drops Time Crystal item when mined with appropriate tool.
     * Spawns at Y: 0-48, vein size 3-5.
     */
    public static final RegistrySupplier<Block> TIME_CRYSTAL_ORE = BLOCKS.register(
        ModBlockId.TIME_CRYSTAL_ORE.id(),
        () -> new TimeCrystalOre(TimeCrystalOre.createProperties())
    );

    // Temporal Ore variants
    public static final RegistrySupplier<Block> TEMPORAL_COAL_ORE = BLOCKS.register(
        ModBlockId.TEMPORAL_COAL_ORE.id(),
        () -> new TemporalCoalOre(TemporalCoalOre.createProperties())
    );

    public static final RegistrySupplier<Block> TEMPORAL_GOLD_ORE = BLOCKS.register(
        ModBlockId.TEMPORAL_GOLD_ORE.id(),
        () -> new TemporalGoldOre(TemporalGoldOre.createProperties())
    );

    public static final RegistrySupplier<Block> TEMPORAL_IRON_ORE = BLOCKS.register(
        ModBlockId.TEMPORAL_IRON_ORE.id(),
        () -> new TemporalIronOre(TemporalIronOre.createProperties())
    );

    public static final RegistrySupplier<Block> TEMPORAL_REDSTONE_ORE = BLOCKS.register(
        ModBlockId.TEMPORAL_REDSTONE_ORE.id(),
        () -> new TemporalRedstoneOre(TemporalRedstoneOre.createProperties())
    );

    public static final RegistrySupplier<Block> ENTROPY_CRYSTAL_ORE = BLOCKS.register(
        ModBlockId.ENTROPY_CRYSTAL_ORE.id(),
        () -> new EntropyCrystalOre(EntropyCrystalOre.createProperties())
    );

    public static final RegistrySupplier<Block> TEMPORAL_AMBER_ORE = BLOCKS.register(
        ModBlockId.TEMPORAL_AMBER_ORE.id(),
        () -> new TemporalAmberOre(TemporalAmberOre.createProperties())
    );

    // Deepslate ores
    public static final RegistrySupplier<Block> DEEPSLATE_TEMPORAL_AMBER_ORE = BLOCKS.register(
        ModBlockId.DEEPSLATE_TEMPORAL_AMBER_ORE.id(),
        () -> new DeepslateTemporalAmberOre(DeepslateTemporalAmberOre.createProperties())
    );
    public static final RegistrySupplier<Block> DEEPSLATE_TEMPORAL_GOLD_ORE = BLOCKS.register(
        ModBlockId.DEEPSLATE_TEMPORAL_GOLD_ORE.id(),
        () -> new DeepslateTemporalGoldOre(DeepslateTemporalGoldOre.createProperties())
    );
    public static final RegistrySupplier<Block> DEEPSLATE_TEMPORAL_REDSTONE_ORE = BLOCKS.register(
        ModBlockId.DEEPSLATE_TEMPORAL_REDSTONE_ORE.id(),
        () -> new DeepslateTemporalRedstoneOre(DeepslateTemporalRedstoneOre.createProperties())
    );
    public static final RegistrySupplier<Block> DEEPSLATE_CLOCKSTONE_ORE = BLOCKS.register(
        ModBlockId.DEEPSLATE_CLOCKSTONE_ORE.id(),
        () -> new DeepslateClockstoneOre(DeepslateClockstoneOre.createProperties())
    );

    /**
     * Chronite Ore - Overworld ore that drops Chronite Shards.
     */
    public static final RegistrySupplier<Block> CHRONITE_ORE = BLOCKS.register(
        ModBlockId.CHRONITE_ORE.id(),
        () -> new ChroniteOre(ChroniteOre.createProperties())
    );

    /**
     * Deepslate Chronite Ore - deepslate variant of Chronite Ore.
     */
    public static final RegistrySupplier<Block> DEEPSLATE_CHRONITE_ORE = BLOCKS.register(
        ModBlockId.DEEPSLATE_CHRONITE_ORE.id(),
        () -> new DeepslateChroniteOre(DeepslateChroniteOre.createProperties())
    );

    /**
     * Chronite Block - Storage block for Chronite Shards.
     * Crafted from 9x Chronite Shard items, and can be uncrafted back into shards.
     */
    public static final RegistrySupplier<Block> CHRONITE_BLOCK = BLOCKS.register(
        ModBlockId.CHRONITE_BLOCK.id(),
        () -> new ChroniteBlock(ChroniteBlock.createProperties())
    );

    /**
     * Clockstone Block - Portal frame building material.
     * Crafted from 9x Clockstone items, used to construct portal frames.
     */
    public static final RegistrySupplier<Block> CLOCKSTONE_BLOCK = BLOCKS.register(
        ModBlockId.CLOCKSTONE_BLOCK.id(),
        () -> new ClockstoneBlock(ClockstoneBlock.createProperties())
    );

    /**
     * Clockstone Stairs - Decorative stair variant of Clockstone Block.
     * Crafted from 6x Clockstone Block in stair pattern.
     */
    public static final RegistrySupplier<Block> CLOCKSTONE_STAIRS = BLOCKS.register(
        ModBlockId.CLOCKSTONE_STAIRS.id(),
        () -> new ClockstoneStairs(ClockstoneStairs.createProperties())
    );

    /**
     * Clockstone Slab - Decorative slab variant of Clockstone Block.
     * Crafted from 3x Clockstone Block in horizontal row.
     */
    public static final RegistrySupplier<Block> CLOCKSTONE_SLAB = BLOCKS.register(
        ModBlockId.CLOCKSTONE_SLAB.id(),
        () -> new ClockstoneSlab(ClockstoneSlab.createProperties())
    );

    /**
     * Clockstone Wall - Decorative wall variant of Clockstone Block.
     * Crafted from 6x Clockstone Block in 2 rows of 3.
     */
    public static final RegistrySupplier<Block> CLOCKSTONE_WALL = BLOCKS.register(
        ModBlockId.CLOCKSTONE_WALL.id(),
        () -> new ClockstoneWall(ClockstoneWall.createProperties())
    );

    /**
     * ChronoDawn Portal - Custom portal block for dimension travel.
     * Forms the interior of ChronoDawn portals when ignited with Time Hourglass.
     * Cannot be obtained as item - only created during portal ignition.
     */
    public static final RegistrySupplier<Block> CHRONO_DAWN_PORTAL = BLOCKS.register(
        ModBlockId.CHRONO_DAWN_PORTAL.id(),
        () -> new ChronoDawnPortalBlock(ChronoDawnPortalBlock.createProperties())
    );

    /**
     * Reversing Time Sandstone - Special block found in ChronoDawn dimension.
     * Automatically restores itself 3 seconds after being destroyed.
     * Cannot be moved by pistons, does not drop items.
     */
    public static final RegistrySupplier<Block> REVERSING_TIME_SANDSTONE = BLOCKS.register(
        ModBlockId.REVERSING_TIME_SANDSTONE.id(),
        () -> new ReversingTimeSandstone(ReversingTimeSandstone.createProperties())
    );

    /**
     * Unstable Fungus - Special block found in ChronoDawn dimension.
     * Applies random speed effects (Speed I or Slowness I) to entities that collide with it.
     * Effect duration: 0.5 seconds.
     */
    public static final RegistrySupplier<Block> UNSTABLE_FUNGUS = BLOCKS.register(
        ModBlockId.UNSTABLE_FUNGUS.id(),
        () -> new UnstableFungus(UnstableFungus.createProperties())
    );

    /**
     * Potted Unstable Fungus - Decorative potted version of Unstable Fungus.
     * Can be created by using Unstable Fungus on a flower pot.
     */
    public static final RegistrySupplier<Block> POTTED_UNSTABLE_FUNGUS = BLOCKS.register(
        ModBlockId.POTTED_UNSTABLE_FUNGUS.id(),
        () -> new FlowerPotBlock(UNSTABLE_FUNGUS.get(), CompatBlockProperties.ofFullCopy(Blocks.FLOWER_POT)
                .setId(net.minecraft.resources.ResourceKey.create(net.minecraft.core.registries.Registries.BLOCK,
                    net.minecraft.resources.ResourceLocation.fromNamespaceAndPath(ChronoDawn.MOD_ID, "potted_unstable_fungus"))))
    );

    /**
     * Time Wood Log - Custom log block for Fruit of Time trees.
     * Forms the trunk of trees found in the ChronoDawn dimension.
     */
    public static final RegistrySupplier<Block> TIME_WOOD_LOG = BLOCKS.register(
        ModBlockId.TIME_WOOD_LOG.id(),
        () -> new TimeWoodLog(TimeWoodLog.createProperties())
    );

    /**
     * Stripped Time Wood Log - Stripped variant of Time Wood Log.
     * Obtained by right-clicking Time Wood Log with an axe.
     */
    public static final RegistrySupplier<Block> STRIPPED_TIME_WOOD_LOG = BLOCKS.register(
        ModBlockId.STRIPPED_TIME_WOOD_LOG.id(),
        () -> new StrippedTimeWoodLog(StrippedTimeWoodLog.createProperties())
    );

    /**
     * Time Wood - All-bark variant of Time Wood Log.
     * Crafted from 4 Time Wood Logs (2x2 pattern).
     * Can be stripped to Stripped Time Wood with an axe.
     */
    public static final RegistrySupplier<Block> TIME_WOOD = BLOCKS.register(
        ModBlockId.TIME_WOOD.id(),
        () -> new RotatedPillarBlock(
            Block.Properties.of()
                .mapColor(MapColor.WOOD)
                .strength(2.0f, 2.0f)
                .sound(SoundType.WOOD)
                .setId(net.minecraft.resources.ResourceKey.create(net.minecraft.core.registries.Registries.BLOCK,
                    net.minecraft.resources.ResourceLocation.fromNamespaceAndPath(ChronoDawn.MOD_ID, "time_wood")))
        )
    );

    /**
     * Stripped Time Wood - Stripped variant of Time Wood.
     * Obtained by right-clicking Time Wood with an axe.
     */
    public static final RegistrySupplier<Block> STRIPPED_TIME_WOOD = BLOCKS.register(
        ModBlockId.STRIPPED_TIME_WOOD.id(),
        () -> new RotatedPillarBlock(
            Block.Properties.of()
                .mapColor(MapColor.WOOD)
                .strength(2.0f, 2.0f)
                .sound(SoundType.WOOD)
                .setId(net.minecraft.resources.ResourceKey.create(net.minecraft.core.registries.Registries.BLOCK,
                    net.minecraft.resources.ResourceLocation.fromNamespaceAndPath(ChronoDawn.MOD_ID, "stripped_time_wood")))
        )
    );

    /**
     * Time Wood Leaves - Custom leaves block for Fruit of Time trees.
     * Forms the canopy of trees found in the ChronoDawn dimension.
     */
    public static final RegistrySupplier<Block> TIME_WOOD_LEAVES = BLOCKS.register(
        ModBlockId.TIME_WOOD_LEAVES.id(),
        () -> new TimeWoodLeaves(TimeWoodLeaves.createProperties())
    );

    /**
     * Time Wood Planks - Crafted building material from Time Wood Logs.
     * Standard planks block with time-themed appearance.
     */
    public static final RegistrySupplier<Block> TIME_WOOD_PLANKS = BLOCKS.register(
        ModBlockId.TIME_WOOD_PLANKS.id(),
        () -> new TimeWoodPlanks(TimeWoodPlanks.createProperties())
    );

    /**
     * Time Wood Sapling - Grows into Fruit of Time trees.
     * Obtained from Time Wood Leaves.
     */
    public static final RegistrySupplier<Block> TIME_WOOD_SAPLING = BLOCKS.register(
        ModBlockId.TIME_WOOD_SAPLING.id(),
        () -> new TimeWoodSapling(TimeWoodSapling.createProperties())
    );

    /**
     * Potted Time Wood Sapling - Decorative potted version of Time Wood Sapling.
     * Can be created by using Time Wood Sapling on a flower pot.
     */
    public static final RegistrySupplier<Block> POTTED_TIME_WOOD_SAPLING = BLOCKS.register(
        ModBlockId.POTTED_TIME_WOOD_SAPLING.id(),
        () -> new FlowerPotBlock(TIME_WOOD_SAPLING.get(), CompatBlockProperties.ofFullCopy(Blocks.FLOWER_POT)
                .setId(net.minecraft.resources.ResourceKey.create(net.minecraft.core.registries.Registries.BLOCK,
                    net.minecraft.resources.ResourceLocation.fromNamespaceAndPath(ChronoDawn.MOD_ID, "potted_time_wood_sapling"))))
    );

    /**
     * Fruit of Time Block - Growing fruit attached to Time Wood Logs.
     * Has 3 growth stages (0-2) and drops Fruit of Time items when mature.
     * Similar to Cocoa blocks in vanilla Minecraft.
     */
    public static final RegistrySupplier<Block> FRUIT_OF_TIME_BLOCK = BLOCKS.register(
        ModBlockId.FRUIT_OF_TIME.id(),
        () -> new FruitOfTimeBlock(FruitOfTimeBlock.createProperties())
    );

    /**
     * Clock Tower Teleporter - Time-themed teleporter for Desert Clock Tower.
     * Requires 3 seconds of charging (holding right-click) before teleporting.
     * UP direction: 4th floor → 5th floor (boss room).
     * DOWN direction: 5th floor → 4th floor (appears after defeating Time Guardian).
     */
    public static final RegistrySupplier<Block> CLOCK_TOWER_TELEPORTER = BLOCKS.register(
        ModBlockId.CLOCK_TOWER_TELEPORTER.id(),
        () -> new ClockTowerTeleporterBlock(
            CompatBlockProperties.ofFullCopy(Blocks.GLOWSTONE)
                .lightLevel(state -> 15)
                .noOcclusion()
                .setId(net.minecraft.resources.ResourceKey.create(net.minecraft.core.registries.Registries.BLOCK,
                    net.minecraft.resources.ResourceLocation.fromNamespaceAndPath(ChronoDawn.MOD_ID, "clock_tower_teleporter")))
        )
    );

    /**
     * Sundial Gnomon - interactive post of the Old Sundial wayside feature.
     * No item: it only appears through worldgen, and breaking it drops iron bars.
     */
    public static final RegistrySupplier<Block> SUNDIAL_GNOMON = BLOCKS.register(
        ModBlockId.SUNDIAL_GNOMON.id(),
        () -> new SundialGnomonBlock(
            CompatBlockProperties.ofFullCopy(Blocks.IRON_BARS)
                .strength(5.0f, 6.0f)
                .noOcclusion()
                .setId(net.minecraft.resources.ResourceKey.create(net.minecraft.core.registries.Registries.BLOCK,
                    net.minecraft.resources.ResourceLocation.fromNamespaceAndPath(ChronoDawn.MOD_ID, "sundial_gnomon")))
        )
    );

    /**
     * Memorial Plate - interactive plate of the Lost Adventurer Memorial wayside feature.
     * No item: it only appears through worldgen, and breaking it drops the plain pressure plate.
     */
    public static final RegistrySupplier<Block> MEMORIAL_PLATE = BLOCKS.register(
        ModBlockId.MEMORIAL_PLATE.id(),
        () -> new MemorialPlateBlock(MemorialPlateBlock.createProperties())
    );

    /**
     * Time Well Stone - activator of the Time Well wayside feature.
     * No item: it only appears through worldgen, and breaking it drops the plain mossy temporal cobblestone.
     */
    public static final RegistrySupplier<Block> TIME_WELL_STONE = BLOCKS.register(
        ModBlockId.TIME_WELL_STONE.id(),
        () -> new TimeWellStoneBlock(TimeWellStoneBlock.createProperties())
    );

    /**
     * Watchmaker's Chest - per-player, take-only chest of the Watchmaker's Camp.
     * No item: it only appears through worldgen when Lootr is not installed, and breaking it drops a plain chest.
     */
    public static final RegistrySupplier<Block> WATCHMAKER_CHEST = BLOCKS.register(
        ModBlockId.WATCHMAKER_CHEST.id(),
        () -> new WatchmakerChestBlock(WatchmakerChestBlock.createProperties())
    );

    /**
     * Time Cairn Dial - activator of the Time Cairn wayside feature.
     * No item: it only appears through worldgen, and breaking it drops the plain clockwork dial.
     */
    public static final RegistrySupplier<Block> TIME_CAIRN_DIAL = BLOCKS.register(
        ModBlockId.TIME_CAIRN_DIAL.id(),
        () -> new TimeCairnDialBlock(TimeCairnDialBlock.createProperties())
    );

    /**
     * Clockwork Block - Decorative block with animated rotating gears theme.
     * Crafted from Clockstone and iron, used for steampunk/mechanical builds.
     */
    public static final RegistrySupplier<Block> CLOCKWORK_BLOCK = BLOCKS.register(
        ModBlockId.CLOCKWORK_BLOCK.id(),
        () -> new ClockworkBlock(ClockworkBlock.createProperties())
    );

    /**
     * Clockwork Dial - Decorative clock face block for time_cairn structures.
     */
    public static final RegistrySupplier<Block> CLOCKWORK_DIAL = BLOCKS.register(
        ModBlockId.CLOCKWORK_DIAL.id(),
        () -> new ClockworkDialBlock(ClockworkDialBlock.createProperties())
    );

    /**
     * Flow Gauge - Shows the speed of time in the Chrono Dawn dimension with a needle and a comparator signal.
     */
    public static final RegistrySupplier<Block> FLOW_GAUGE = BLOCKS.register(
        ModBlockId.FLOW_GAUGE.id(),
        () -> new FlowGaugeBlock(FlowGaugeBlock.createProperties())
    );

    /**
     * Time Crystal Block - Decorative block that emits light.
     * Crafted from 9 Time Crystals, emits light level 10.
     */
    public static final RegistrySupplier<Block> TIME_CRYSTAL_BLOCK = BLOCKS.register(
        ModBlockId.TIME_CRYSTAL_BLOCK.id(),
        () -> new TimeCrystalBlock(TimeCrystalBlock.createProperties())
    );

    /**
     * Temporal Bricks - Building block crafted from Clockstone.
     * Used for construction and has stairs/slabs/walls variants.
     */
    public static final RegistrySupplier<Block> TEMPORAL_BRICKS = BLOCKS.register(
        ModBlockId.TEMPORAL_BRICKS.id(),
        () -> new TemporalBricksBlock(TemporalBricksBlock.createProperties())
    );

    /**
     * Temporal Bricks Stairs - Stair variant of Temporal Bricks.
     */
    public static final RegistrySupplier<Block> TEMPORAL_BRICKS_STAIRS = BLOCKS.register(
        ModBlockId.TEMPORAL_BRICKS_STAIRS.id(),
        () -> new TemporalBricksStairs(TemporalBricksStairs.createProperties())
    );

    /**
     * Temporal Bricks Slab - Slab variant of Temporal Bricks.
     */
    public static final RegistrySupplier<Block> TEMPORAL_BRICKS_SLAB = BLOCKS.register(
        ModBlockId.TEMPORAL_BRICKS_SLAB.id(),
        () -> new TemporalBricksSlab(TemporalBricksSlab.createProperties())
    );

    /**
     * Temporal Bricks Wall - Wall variant of Temporal Bricks.
     */
    public static final RegistrySupplier<Block> TEMPORAL_BRICKS_WALL = BLOCKS.register(
        ModBlockId.TEMPORAL_BRICKS_WALL.id(),
        () -> new TemporalBricksWall(TemporalBricksWall.createProperties())
    );

    /**
     * Time Wood Stairs - Stair variant of Time Wood Planks.
     */
    public static final RegistrySupplier<Block> TIME_WOOD_STAIRS = BLOCKS.register(
        ModBlockId.TIME_WOOD_STAIRS.id(),
        () -> new TimeWoodStairs(TimeWoodStairs.createProperties())
    );

    /**
     * Time Wood Slab - Slab variant of Time Wood Planks.
     */
    public static final RegistrySupplier<Block> TIME_WOOD_SLAB = BLOCKS.register(
        ModBlockId.TIME_WOOD_SLAB.id(),
        () -> new TimeWoodSlab(TimeWoodSlab.createProperties())
    );

    /**
     * Time Wood Fence - Fence variant of Time Wood Planks.
     */
    public static final RegistrySupplier<Block> TIME_WOOD_FENCE = BLOCKS.register(
        ModBlockId.TIME_WOOD_FENCE.id(),
        () -> new TimeWoodFence(TimeWoodFence.createProperties())
    );

    /**
     * Time Wood Door - Wooden door that can be opened/closed.
     * Can be opened manually or with redstone signal.
     */
    public static final RegistrySupplier<Block> TIME_WOOD_DOOR = BLOCKS.register(
        ModBlockId.TIME_WOOD_DOOR.id(),
        () -> new TimeWoodDoor(TimeWoodDoor.createProperties())
    );

    /**
     * Time Wood Trapdoor - Wooden trapdoor that can be opened/closed.
     * Can be placed horizontally or vertically.
     */
    public static final RegistrySupplier<Block> TIME_WOOD_TRAPDOOR = BLOCKS.register(
        ModBlockId.TIME_WOOD_TRAPDOOR.id(),
        () -> new TimeWoodTrapdoor(TimeWoodTrapdoor.createProperties())
    );

    /**
     * Time Wood Fence Gate - Fence gate that connects to fences.
     * Can be opened manually or with redstone signal.
     */
    public static final RegistrySupplier<Block> TIME_WOOD_FENCE_GATE = BLOCKS.register(
        ModBlockId.TIME_WOOD_FENCE_GATE.id(),
        () -> new TimeWoodFenceGate(TimeWoodFenceGate.createProperties())
    );

    /**
     * Time Wood Button - Wooden button that emits redstone signal when pressed.
     * Stays active for 1.5 seconds (30 ticks).
     */
    public static final RegistrySupplier<Block> TIME_WOOD_BUTTON = BLOCKS.register(
        ModBlockId.TIME_WOOD_BUTTON.id(),
        () -> new TimeWoodButton(TimeWoodButton.createProperties())
    );

    /**
     * Time Wood Pressure Plate - Wooden pressure plate that emits redstone signal.
     * Activated by players, mobs, items, and other entities.
     */
    public static final RegistrySupplier<Block> TIME_WOOD_PRESSURE_PLATE = BLOCKS.register(
        ModBlockId.TIME_WOOD_PRESSURE_PLATE.id(),
        () -> new TimeWoodPressurePlate(TimeWoodPressurePlate.createProperties())
    );

    /**
     * Temporal Moss - Decorative moss block exclusive to swamp biome.
     * Spreads to adjacent blocks similar to vanilla moss.
     */
    public static final RegistrySupplier<Block> TEMPORAL_MOSS = BLOCKS.register(
        ModBlockId.TEMPORAL_MOSS.id(),
        () -> new TemporalMossBlock(TemporalMossBlock.createProperties())
    );

    public static final RegistrySupplier<Block> TEMPORAL_DIRT = BLOCKS.register(
        ModBlockId.TEMPORAL_DIRT.id(),
        () -> new TemporalDirtBlock(TemporalDirtBlock.createProperties())
    );

    public static final RegistrySupplier<Block> TEMPORAL_GRASS_BLOCK = BLOCKS.register(
        ModBlockId.TEMPORAL_GRASS_BLOCK.id(),
        () -> new TemporalGrassBlock(TemporalGrassBlock.createProperties())
    );

    public static final RegistrySupplier<Block> COARSE_TEMPORAL_DIRT = BLOCKS.register(
        ModBlockId.COARSE_TEMPORAL_DIRT.id(),
        () -> new CoarseTemporalDirtBlock(CoarseTemporalDirtBlock.createProperties())
    );

    public static final RegistrySupplier<Block> PARCHED_TEMPORAL_DIRT = BLOCKS.register(
        ModBlockId.PARCHED_TEMPORAL_DIRT.id(),
        () -> new Block(net.minecraft.world.level.block.state.BlockBehaviour.Properties.ofFullCopy(Blocks.COARSE_DIRT)
            .strength(0.5f)
            .sound(SoundType.GRAVEL)
            .setId(net.minecraft.resources.ResourceKey.create(net.minecraft.core.registries.Registries.BLOCK,
                net.minecraft.resources.ResourceLocation.fromNamespaceAndPath(ChronoDawn.MOD_ID, ModBlockId.PARCHED_TEMPORAL_DIRT.id()))))
    );

    public static final RegistrySupplier<Block> TEMPORAL_FARMLAND = BLOCKS.register(
        ModBlockId.TEMPORAL_FARMLAND.id(),
        () -> new TemporalFarmlandBlock(TemporalFarmlandBlock.createProperties())
    );

    // Temporal Stone variants
    public static final RegistrySupplier<Block> TEMPORAL_STONE = BLOCKS.register(
        ModBlockId.TEMPORAL_STONE.id(),
        () -> new TemporalStoneBlock(TemporalStoneBlock.createProperties())
    );

    public static final RegistrySupplier<Block> TEMPORAL_COBBLESTONE = BLOCKS.register(
        ModBlockId.TEMPORAL_COBBLESTONE.id(),
        () -> new TemporalCobblestoneBlock(TemporalCobblestoneBlock.createProperties())
    );

    public static final RegistrySupplier<Block> TEMPORAL_STONE_STAIRS = BLOCKS.register(
        ModBlockId.TEMPORAL_STONE_STAIRS.id(),
        () -> new TemporalStoneStairs(TemporalStoneStairs.createProperties())
    );

    public static final RegistrySupplier<Block> TEMPORAL_STONE_SLAB = BLOCKS.register(
        ModBlockId.TEMPORAL_STONE_SLAB.id(),
        () -> new TemporalStoneSlab(TemporalStoneSlab.createProperties())
    );

    public static final RegistrySupplier<Block> SMOOTH_TEMPORAL_STONE = BLOCKS.register(
        ModBlockId.SMOOTH_TEMPORAL_STONE.id(),
        () -> new SmoothTemporalStoneBlock(SmoothTemporalStoneBlock.createProperties())
    );

    public static final RegistrySupplier<Block> SMOOTH_TEMPORAL_STONE_SLAB = BLOCKS.register(
        ModBlockId.SMOOTH_TEMPORAL_STONE_SLAB.id(),
        () -> new SmoothTemporalStoneSlab(SmoothTemporalStoneSlab.createProperties())
    );

    public static final RegistrySupplier<Block> TEMPORAL_STONE_WALL = BLOCKS.register(
        ModBlockId.TEMPORAL_STONE_WALL.id(),
        () -> new TemporalStoneWall(TemporalStoneWall.createProperties())
    );

    public static final RegistrySupplier<Block> TEMPORAL_SAND = BLOCKS.register(
        ModBlockId.TEMPORAL_SAND.id(),
        () -> new TemporalSand(TemporalSand.createProperties())
    );

    public static final RegistrySupplier<Block> TEMPORAL_GRAVEL = BLOCKS.register(
        ModBlockId.TEMPORAL_GRAVEL.id(),
        () -> new TemporalGravel(TemporalGravel.createProperties())
    );

    public static final RegistrySupplier<Block> TEMPORAL_SANDSTONE = BLOCKS.register(
        ModBlockId.TEMPORAL_SANDSTONE.id(),
        () -> new TemporalSandstone(TemporalSandstone.createProperties())
    );

    public static final RegistrySupplier<Block> TEMPORAL_SANDSTONE_STAIRS = BLOCKS.register(
        ModBlockId.TEMPORAL_SANDSTONE_STAIRS.id(),
        () -> new TemporalSandstoneStairs(TemporalSandstoneStairs.createProperties())
    );

    public static final RegistrySupplier<Block> TEMPORAL_SANDSTONE_SLAB = BLOCKS.register(
        ModBlockId.TEMPORAL_SANDSTONE_SLAB.id(),
        () -> new TemporalSandstoneSlab(TemporalSandstoneSlab.createProperties())
    );

    public static final RegistrySupplier<Block> TEMPORAL_SANDSTONE_WALL = BLOCKS.register(
        ModBlockId.TEMPORAL_SANDSTONE_WALL.id(),
        () -> new TemporalSandstoneWall(TemporalSandstoneWall.createProperties())
    );

    // Deepslate Temporal Stone variants
    public static final RegistrySupplier<Block> DEEPSLATE_TEMPORAL_STONE = BLOCKS.register(
        ModBlockId.DEEPSLATE_TEMPORAL_STONE.id(),
        () -> new DeepslateTemporalStoneBlock(DeepslateTemporalStoneBlock.createProperties())
    );
    public static final RegistrySupplier<Block> COBBLED_DEEPSLATE_TEMPORAL_STONE = BLOCKS.register(
        ModBlockId.COBBLED_DEEPSLATE_TEMPORAL_STONE.id(),
        () -> new CobbledDeepslateTemporalStoneBlock(CobbledDeepslateTemporalStoneBlock.createProperties())
    );
    public static final RegistrySupplier<Block> COBBLED_DEEPSLATE_TEMPORAL_STONE_STAIRS = BLOCKS.register(
        ModBlockId.COBBLED_DEEPSLATE_TEMPORAL_STONE_STAIRS.id(),
        () -> new CobbledDeepslateTemporalStoneStairs(CobbledDeepslateTemporalStoneStairs.createProperties())
    );
    public static final RegistrySupplier<Block> COBBLED_DEEPSLATE_TEMPORAL_STONE_SLAB = BLOCKS.register(
        ModBlockId.COBBLED_DEEPSLATE_TEMPORAL_STONE_SLAB.id(),
        () -> new CobbledDeepslateTemporalStoneSlab(CobbledDeepslateTemporalStoneSlab.createProperties())
    );
    public static final RegistrySupplier<Block> COBBLED_DEEPSLATE_TEMPORAL_STONE_WALL = BLOCKS.register(
        ModBlockId.COBBLED_DEEPSLATE_TEMPORAL_STONE_WALL.id(),
        () -> new CobbledDeepslateTemporalStoneWall(CobbledDeepslateTemporalStoneWall.createProperties())
    );
    public static final RegistrySupplier<Block> POLISHED_DEEPSLATE_TEMPORAL_STONE = BLOCKS.register(
        ModBlockId.POLISHED_DEEPSLATE_TEMPORAL_STONE.id(),
        () -> new PolishedDeepslateTemporalStoneBlock(PolishedDeepslateTemporalStoneBlock.createProperties())
    );
    public static final RegistrySupplier<Block> POLISHED_DEEPSLATE_TEMPORAL_STONE_STAIRS = BLOCKS.register(
        ModBlockId.POLISHED_DEEPSLATE_TEMPORAL_STONE_STAIRS.id(),
        () -> new PolishedDeepslateTemporalStoneStairs(PolishedDeepslateTemporalStoneStairs.createProperties())
    );
    public static final RegistrySupplier<Block> POLISHED_DEEPSLATE_TEMPORAL_STONE_SLAB = BLOCKS.register(
        ModBlockId.POLISHED_DEEPSLATE_TEMPORAL_STONE_SLAB.id(),
        () -> new PolishedDeepslateTemporalStoneSlab(PolishedDeepslateTemporalStoneSlab.createProperties())
    );
    public static final RegistrySupplier<Block> POLISHED_DEEPSLATE_TEMPORAL_STONE_WALL = BLOCKS.register(
        ModBlockId.POLISHED_DEEPSLATE_TEMPORAL_STONE_WALL.id(),
        () -> new PolishedDeepslateTemporalStoneWall(PolishedDeepslateTemporalStoneWall.createProperties())
    );

    // Temporal Pointed Dripstone (cave decoration)
    public static final RegistrySupplier<Block> TEMPORAL_POINTED_DRIPSTONE = BLOCKS.register(
        ModBlockId.TEMPORAL_POINTED_DRIPSTONE.id(),
        () -> new TemporalPointedDripstoneBlock(TemporalPointedDripstoneBlock.createProperties())
    );

    public static final RegistrySupplier<Block> TEMPORAL_COBBLESTONE_STAIRS = BLOCKS.register(
        ModBlockId.TEMPORAL_COBBLESTONE_STAIRS.id(),
        () -> new TemporalCobblestoneStairs(TemporalCobblestoneStairs.createProperties())
    );

    public static final RegistrySupplier<Block> TEMPORAL_COBBLESTONE_SLAB = BLOCKS.register(
        ModBlockId.TEMPORAL_COBBLESTONE_SLAB.id(),
        () -> new TemporalCobblestoneSlab(TemporalCobblestoneSlab.createProperties())
    );

    public static final RegistrySupplier<Block> TEMPORAL_COBBLESTONE_WALL = BLOCKS.register(
        ModBlockId.TEMPORAL_COBBLESTONE_WALL.id(),
        () -> new TemporalCobblestoneWall(TemporalCobblestoneWall.createProperties())
    );

    public static final RegistrySupplier<Block> MOSSY_TEMPORAL_COBBLESTONE = BLOCKS.register(
        ModBlockId.MOSSY_TEMPORAL_COBBLESTONE.id(),
        () -> new MossyTemporalCobblestoneBlock(MossyTemporalCobblestoneBlock.createProperties())
    );

    public static final RegistrySupplier<Block> MOSSY_TEMPORAL_COBBLESTONE_STAIRS = BLOCKS.register(
        ModBlockId.MOSSY_TEMPORAL_COBBLESTONE_STAIRS.id(),
        () -> new MossyTemporalCobblestoneStairs(MossyTemporalCobblestoneStairs.createProperties())
    );

    public static final RegistrySupplier<Block> MOSSY_TEMPORAL_COBBLESTONE_SLAB = BLOCKS.register(
        ModBlockId.MOSSY_TEMPORAL_COBBLESTONE_SLAB.id(),
        () -> new MossyTemporalCobblestoneSlab(MossyTemporalCobblestoneSlab.createProperties())
    );

    public static final RegistrySupplier<Block> MOSSY_TEMPORAL_COBBLESTONE_WALL = BLOCKS.register(
        ModBlockId.MOSSY_TEMPORAL_COBBLESTONE_WALL.id(),
        () -> new MossyTemporalCobblestoneWall(MossyTemporalCobblestoneWall.createProperties())
    );

    public static final RegistrySupplier<Block> DAWNSTONE = BLOCKS.register(
        ModBlockId.DAWNSTONE.id(),
        () -> new DawnstoneBlock(DawnstoneBlock.createProperties())
    );

    public static final RegistrySupplier<Block> DAWNSTONE_STAIRS = BLOCKS.register(
        ModBlockId.DAWNSTONE_STAIRS.id(),
        () -> new DawnstoneStairs(DawnstoneStairs.createProperties())
    );

    public static final RegistrySupplier<Block> DAWNSTONE_SLAB = BLOCKS.register(
        ModBlockId.DAWNSTONE_SLAB.id(),
        () -> new DawnstoneSlab(DawnstoneSlab.createProperties())
    );

    public static final RegistrySupplier<Block> DAWNSTONE_WALL = BLOCKS.register(
        ModBlockId.DAWNSTONE_WALL.id(),
        () -> new DawnstoneWall(DawnstoneWall.createProperties())
    );

    public static final RegistrySupplier<Block> DUSKSTONE = BLOCKS.register(
        ModBlockId.DUSKSTONE.id(),
        () -> new DuskstoneBlock(DuskstoneBlock.createProperties())
    );

    public static final RegistrySupplier<Block> DUSKSTONE_STAIRS = BLOCKS.register(
        ModBlockId.DUSKSTONE_STAIRS.id(),
        () -> new DuskstoneStairs(DuskstoneStairs.createProperties())
    );

    public static final RegistrySupplier<Block> DUSKSTONE_SLAB = BLOCKS.register(
        ModBlockId.DUSKSTONE_SLAB.id(),
        () -> new DuskstoneSlab(DuskstoneSlab.createProperties())
    );

    public static final RegistrySupplier<Block> DUSKSTONE_WALL = BLOCKS.register(
        ModBlockId.DUSKSTONE_WALL.id(),
        () -> new DuskstoneWall(DuskstoneWall.createProperties())
    );

    public static final RegistrySupplier<Block> POLISHED_DAWNSTONE = BLOCKS.register(
        ModBlockId.POLISHED_DAWNSTONE.id(),
        () -> new PolishedDawnstoneBlock(PolishedDawnstoneBlock.createProperties())
    );

    public static final RegistrySupplier<Block> POLISHED_DAWNSTONE_STAIRS = BLOCKS.register(
        ModBlockId.POLISHED_DAWNSTONE_STAIRS.id(),
        () -> new PolishedDawnstoneStairs(PolishedDawnstoneStairs.createProperties())
    );

    public static final RegistrySupplier<Block> POLISHED_DAWNSTONE_SLAB = BLOCKS.register(
        ModBlockId.POLISHED_DAWNSTONE_SLAB.id(),
        () -> new PolishedDawnstoneSlab(PolishedDawnstoneSlab.createProperties())
    );

    public static final RegistrySupplier<Block> POLISHED_DUSKSTONE = BLOCKS.register(
        ModBlockId.POLISHED_DUSKSTONE.id(),
        () -> new PolishedDuskstoneBlock(PolishedDuskstoneBlock.createProperties())
    );

    public static final RegistrySupplier<Block> POLISHED_DUSKSTONE_STAIRS = BLOCKS.register(
        ModBlockId.POLISHED_DUSKSTONE_STAIRS.id(),
        () -> new PolishedDuskstoneStairs(PolishedDuskstoneStairs.createProperties())
    );

    public static final RegistrySupplier<Block> POLISHED_DUSKSTONE_SLAB = BLOCKS.register(
        ModBlockId.POLISHED_DUSKSTONE_SLAB.id(),
        () -> new PolishedDuskstoneSlab(PolishedDuskstoneSlab.createProperties())
    );
    public static final RegistrySupplier<Block> TEMPORAL_STONE_BRICKS = BLOCKS.register(
        ModBlockId.TEMPORAL_STONE_BRICKS.id(),
        () -> new TemporalStoneBricksBlock(TemporalStoneBricksBlock.createProperties())
    );
    public static final RegistrySupplier<Block> TEMPORAL_STONE_BRICKS_STAIRS = BLOCKS.register(
        ModBlockId.TEMPORAL_STONE_BRICKS_STAIRS.id(),
        () -> new TemporalStoneBricksStairs(TemporalStoneBricksStairs.createProperties())
    );
    public static final RegistrySupplier<Block> TEMPORAL_STONE_BRICKS_SLAB = BLOCKS.register(
        ModBlockId.TEMPORAL_STONE_BRICKS_SLAB.id(),
        () -> new TemporalStoneBricksSlab(TemporalStoneBricksSlab.createProperties())
    );
    public static final RegistrySupplier<Block> TEMPORAL_STONE_BRICKS_WALL = BLOCKS.register(
        ModBlockId.TEMPORAL_STONE_BRICKS_WALL.id(),
        () -> new TemporalStoneBricksWall(TemporalStoneBricksWall.createProperties())
    );
    public static final RegistrySupplier<Block> MOSSY_TEMPORAL_STONE_BRICKS = BLOCKS.register(
        ModBlockId.MOSSY_TEMPORAL_STONE_BRICKS.id(),
        () -> new MossyTemporalStoneBricksBlock(MossyTemporalStoneBricksBlock.createProperties())
    );
    public static final RegistrySupplier<Block> MOSSY_TEMPORAL_STONE_BRICKS_STAIRS = BLOCKS.register(
        ModBlockId.MOSSY_TEMPORAL_STONE_BRICKS_STAIRS.id(),
        () -> new MossyTemporalStoneBricksStairs(MossyTemporalStoneBricksStairs.createProperties())
    );
    public static final RegistrySupplier<Block> MOSSY_TEMPORAL_STONE_BRICKS_SLAB = BLOCKS.register(
        ModBlockId.MOSSY_TEMPORAL_STONE_BRICKS_SLAB.id(),
        () -> new MossyTemporalStoneBricksSlab(MossyTemporalStoneBricksSlab.createProperties())
    );
    public static final RegistrySupplier<Block> MOSSY_TEMPORAL_STONE_BRICKS_WALL = BLOCKS.register(
        ModBlockId.MOSSY_TEMPORAL_STONE_BRICKS_WALL.id(),
        () -> new MossyTemporalStoneBricksWall(MossyTemporalStoneBricksWall.createProperties())
    );
    public static final RegistrySupplier<Block> CRACKED_TEMPORAL_STONE_BRICKS = BLOCKS.register(
        ModBlockId.CRACKED_TEMPORAL_STONE_BRICKS.id(),
        () -> new CrackedTemporalStoneBricksBlock(CrackedTemporalStoneBricksBlock.createProperties())
    );
    public static final RegistrySupplier<Block> CHISELED_TEMPORAL_STONE_BRICKS = BLOCKS.register(
        ModBlockId.CHISELED_TEMPORAL_STONE_BRICKS.id(),
        () -> new ChiseledTemporalStoneBricksBlock(ChiseledTemporalStoneBricksBlock.createProperties())
    );
    public static final RegistrySupplier<Block> TEMPORAL_STONE_BUTTON = BLOCKS.register(
        ModBlockId.TEMPORAL_STONE_BUTTON.id(),
        () -> new TemporalStoneButton(TemporalStoneButton.createProperties())
    );
    public static final RegistrySupplier<Block> TEMPORAL_STONE_PRESSURE_PLATE = BLOCKS.register(
        ModBlockId.TEMPORAL_STONE_PRESSURE_PLATE.id(),
        () -> new TemporalStonePressurePlate(TemporalStonePressurePlate.createProperties())
    );

    /**
     * Frozen Time Ice - Special ice block exclusive to snowy biome.
     * Does not melt when exposed to light sources, slippery like ice.
     */
    public static final RegistrySupplier<Block> FROZEN_TIME_ICE = BLOCKS.register(
        ModBlockId.FROZEN_TIME_ICE.id(),
        () -> new FrozenTimeIceBlock(FrozenTimeIceBlock.createProperties())
    );

    /**
     * Time Wheat - Custom crop that grows in the ChronoDawn dimension.
     * Has 8 growth stages (0-7) like vanilla wheat.
     * Drops Time Wheat Seeds and Time Wheat (when mature).
     */
    public static final RegistrySupplier<Block> TIME_WHEAT = BLOCKS.register(
        ModBlockId.TIME_WHEAT.id(),
        () -> new TimeWheatBlock(
            Block.Properties.of()
                .mapColor(net.minecraft.world.level.material.MapColor.PLANT)
                .noCollission()
                .randomTicks()
                .instabreak()
                .sound(net.minecraft.world.level.block.SoundType.CROP)
                .pushReaction(net.minecraft.world.level.material.PushReaction.DESTROY)
                .setId(net.minecraft.resources.ResourceKey.create(net.minecraft.core.registries.Registries.BLOCK,
                    net.minecraft.resources.ResourceLocation.fromNamespaceAndPath(ChronoDawn.MOD_ID, "time_wheat")))
        )
    );

    /**
     * Time Wheat Bale - Decorative storage block for Time Wheat.
     * Crafted from 9 Time Wheat items.
     * Can be rotated in 3 axes (like logs).
     * Reduces fall damage by 80% (same as vanilla hay bale).
     */
    public static final RegistrySupplier<Block> TIME_WHEAT_BALE = BLOCKS.register(
        ModBlockId.TIME_WHEAT_BALE.id(),
        () -> new TimeWheatBaleBlock(
            CompatBlockProperties.ofFullCopy(Blocks.HAY_BLOCK)
                .setId(net.minecraft.resources.ResourceKey.create(net.minecraft.core.registries.Registries.BLOCK,
                    net.minecraft.resources.ResourceLocation.fromNamespaceAndPath(ChronoDawn.MOD_ID, "time_wheat_bale")))
        )
    );

    /**
     * Temporal Root - Root vegetable crop that grows on farmland.
     * Has 8 growth stages (0-7) like vanilla carrots/potatoes.
     * Drops Temporal Root items (food + seed).
     */
    public static final RegistrySupplier<Block> TEMPORAL_ROOT = BLOCKS.register(
        ModBlockId.TEMPORAL_ROOT.id(),
        () -> new TemporalRootBlock(
            CompatBlockProperties.ofFullCopy(Blocks.CARROTS)
                .setId(net.minecraft.resources.ResourceKey.create(net.minecraft.core.registries.Registries.BLOCK,
                    net.minecraft.resources.ResourceLocation.fromNamespaceAndPath(ChronoDawn.MOD_ID, "temporal_root")))
        )
    );

    /**
     * Chrono Melon - Full melon block that drops slices.
     * Drops 3-7 Chrono Melon Slices when broken (without Silk Touch).
     * Fortune enchantment increases drop count.
     */
    public static final RegistrySupplier<Block> CHRONO_MELON = BLOCKS.register(
        ModBlockId.CHRONO_MELON.id(),
        () -> new ChronoMelonBlock(
            CompatBlockProperties.ofFullCopy(Blocks.MELON)
                .setId(net.minecraft.resources.ResourceKey.create(net.minecraft.core.registries.Registries.BLOCK,
                    net.minecraft.resources.ResourceLocation.fromNamespaceAndPath(ChronoDawn.MOD_ID, "chrono_melon")))
        )
    );

    /**
     * Chrono Melon Stem - Stem block that grows Chrono Melons.
     * Has 8 growth stages (0-7) like vanilla melon/pumpkin stems.
     * Produces melons on adjacent blocks when mature.
     */
    public static final RegistrySupplier<Block> CHRONO_MELON_STEM = BLOCKS.register(
        ModBlockId.CHRONO_MELON_STEM.id(),
        () -> new ChronoMelonStemBlock(
            CompatBlockProperties.ofFullCopy(Blocks.MELON_STEM)
                .setId(net.minecraft.resources.ResourceKey.create(net.minecraft.core.registries.Registries.BLOCK,
                    net.minecraft.resources.ResourceLocation.fromNamespaceAndPath(ChronoDawn.MOD_ID, "chrono_melon_stem")))
        )
    );

    /**
     * Attached Chrono Melon Stem - Stem attached to a grown Chrono Melon.
     * Appears when a mature stem successfully grows a melon on an adjacent block.
     * Points toward the melon it's attached to.
     */
    public static final RegistrySupplier<Block> ATTACHED_CHRONO_MELON_STEM = BLOCKS.register(
        ModBlockId.ATTACHED_CHRONO_MELON_STEM.id(),
        () -> new AttachedChronoMelonStemBlock(
            CompatBlockProperties.ofFullCopy(Blocks.ATTACHED_MELON_STEM)
                .setId(net.minecraft.resources.ResourceKey.create(net.minecraft.core.registries.Registries.BLOCK,
                    net.minecraft.resources.ResourceLocation.fromNamespaceAndPath(ChronoDawn.MOD_ID, "attached_chrono_melon_stem")))
        )
    );

    /**
     * Timeless Mushroom - Edible mushroom that grows in darkness.
     * Grows in low light (light level 12 or less).
     * Can spread to nearby blocks in darkness.
     * Distinct from Unstable Fungus (silver/white vs purple/blue).
     */
    public static final RegistrySupplier<Block> TIMELESS_MUSHROOM = BLOCKS.register(
        ModBlockId.TIMELESS_MUSHROOM.id(),
        () -> new TimelessMushroomBlock(
            CompatBlockProperties.ofFullCopy(Blocks.BROWN_MUSHROOM)
                .lightLevel(state -> 6)
                .setId(net.minecraft.resources.ResourceKey.create(net.minecraft.core.registries.Registries.BLOCK,
                    net.minecraft.resources.ResourceLocation.fromNamespaceAndPath(ChronoDawn.MOD_ID, "timeless_mushroom")))
        )
    );

    /**
     * Purple Time Blossom - Decorative flower found in the ChronoDawn dimension.
     * Purple variant with time-themed appearance.
     * Can be placed in flower pots.
     */
    public static final RegistrySupplier<Block> PURPLE_TIME_BLOSSOM = BLOCKS.register(
        ModBlockId.PURPLE_TIME_BLOSSOM.id(),
        () -> new TimeBlossomBlock(TimeBlossomBlock.createProperties(ModBlockId.PURPLE_TIME_BLOSSOM.id()))
    );

    /**
     * Orange Time Blossom - Decorative flower found in the ChronoDawn dimension.
     * Orange variant with time-themed appearance.
     * Can be placed in flower pots.
     */
    public static final RegistrySupplier<Block> ORANGE_TIME_BLOSSOM = BLOCKS.register(
        ModBlockId.ORANGE_TIME_BLOSSOM.id(),
        () -> new TimeBlossomBlock(TimeBlossomBlock.createProperties(ModBlockId.ORANGE_TIME_BLOSSOM.id()))
    );

    /**
     * Pink Time Blossom - Decorative flower found in the ChronoDawn dimension.
     * Pink variant with time-themed appearance.
     * Can be placed in flower pots.
     */
    public static final RegistrySupplier<Block> PINK_TIME_BLOSSOM = BLOCKS.register(
        ModBlockId.PINK_TIME_BLOSSOM.id(),
        () -> new TimeBlossomBlock(TimeBlossomBlock.createProperties(ModBlockId.PINK_TIME_BLOSSOM.id()))
    );

    /**
     * Potted Purple Time Blossom - Decorative potted version of Purple Time Blossom.
     * Can be created by using Purple Time Blossom on a flower pot.
     */
    public static final RegistrySupplier<Block> POTTED_PURPLE_TIME_BLOSSOM = BLOCKS.register(
        ModBlockId.POTTED_PURPLE_TIME_BLOSSOM.id(),
        () -> new FlowerPotBlock(PURPLE_TIME_BLOSSOM.get(), CompatBlockProperties.ofFullCopy(Blocks.FLOWER_POT)
                .setId(net.minecraft.resources.ResourceKey.create(net.minecraft.core.registries.Registries.BLOCK,
                    net.minecraft.resources.ResourceLocation.fromNamespaceAndPath(ChronoDawn.MOD_ID, "potted_purple_time_blossom"))))
    );

    /**
     * Potted Orange Time Blossom - Decorative potted version of Orange Time Blossom.
     * Can be created by using Orange Time Blossom on a flower pot.
     */
    public static final RegistrySupplier<Block> POTTED_ORANGE_TIME_BLOSSOM = BLOCKS.register(
        ModBlockId.POTTED_ORANGE_TIME_BLOSSOM.id(),
        () -> new FlowerPotBlock(ORANGE_TIME_BLOSSOM.get(), CompatBlockProperties.ofFullCopy(Blocks.FLOWER_POT)
                .setId(net.minecraft.resources.ResourceKey.create(net.minecraft.core.registries.Registries.BLOCK,
                    net.minecraft.resources.ResourceLocation.fromNamespaceAndPath(ChronoDawn.MOD_ID, "potted_orange_time_blossom"))))
    );

    /**
     * Potted Pink Time Blossom - Decorative potted version of Pink Time Blossom.
     * Can be created by using Pink Time Blossom on a flower pot.
     */
    public static final RegistrySupplier<Block> POTTED_PINK_TIME_BLOSSOM = BLOCKS.register(
        ModBlockId.POTTED_PINK_TIME_BLOSSOM.id(),
        () -> new FlowerPotBlock(PINK_TIME_BLOSSOM.get(), CompatBlockProperties.ofFullCopy(Blocks.FLOWER_POT)
                .setId(net.minecraft.resources.ResourceKey.create(net.minecraft.core.registries.Registries.BLOCK,
                    net.minecraft.resources.ResourceLocation.fromNamespaceAndPath(ChronoDawn.MOD_ID, "potted_pink_time_blossom"))))
    );

    /**
     * Chrono Bloom - Flower that opens and closes with the time of day.
     * Can be placed in flower pots.
     */
    public static final RegistrySupplier<Block> CHRONO_BLOOM = BLOCKS.register(
        ModBlockId.CHRONO_BLOOM.id(),
        () -> new ChronoBloomBlock(ChronoBloomBlock.createProperties(ModBlockId.CHRONO_BLOOM.id()))
    );

    /**
     * Potted Chrono Bloom - Potted version of Chrono Bloom that keeps following the time of day.
     * Can be created by using Chrono Bloom on a flower pot.
     */
    public static final RegistrySupplier<Block> POTTED_CHRONO_BLOOM = BLOCKS.register(
        ModBlockId.POTTED_CHRONO_BLOOM.id(),
        () -> new PottedChronoBloomBlock(CompatBlockProperties.ofFullCopy(Blocks.FLOWER_POT).randomTicks()
                .setId(net.minecraft.resources.ResourceKey.create(net.minecraft.core.registries.Registries.BLOCK,
                    net.minecraft.resources.ResourceLocation.fromNamespaceAndPath(ChronoDawn.MOD_ID, "potted_chrono_bloom"))))
    );

    /**
     * Dawn Bell - Tall blue flower found in the ChronoDawn dimension.
     * Represents the dawn/morning in the time cycle theme.
     * 2 blocks high, cannot be potted.
     */
    public static final RegistrySupplier<Block> DAWN_BELL = BLOCKS.register(
        ModBlockId.DAWN_BELL.id(),
        () -> new DawnBellBlock(DawnBellBlock.createProperties())
    );

    /**
     * Dusk Bell - Tall red flower found in the ChronoDawn dimension.
     * Represents the dusk/evening in the time cycle theme.
     * 2 blocks high, cannot be potted.
     */
    public static final RegistrySupplier<Block> DUSK_BELL = BLOCKS.register(
        ModBlockId.DUSK_BELL.id(),
        () -> new DuskBellBlock(DuskBellBlock.createProperties())
    );

    public static final RegistrySupplier<Block> CHRONO_COBWEB = BLOCKS.register(
        ModBlockId.CHRONO_COBWEB.id(),
        () -> new net.minecraft.world.level.block.WebBlock(CompatBlockProperties.ofFullCopy(Blocks.COBWEB)
            .setId(net.minecraft.resources.ResourceKey.create(net.minecraft.core.registries.Registries.BLOCK,
                com.chronodawn.compat.CompatResourceLocation.create(ChronoDawn.MOD_ID, ModBlockId.CHRONO_COBWEB.id()))))
    );

    public static final RegistrySupplier<Block> TEMPORAL_TALL_GRASS = BLOCKS.register(
        ModBlockId.TEMPORAL_TALL_GRASS.id(),
        () -> new TemporalTallGrassBlock(TemporalTallGrassBlock.createProperties("temporal_tall_grass"))
    );

    public static final RegistrySupplier<Block> TEMPORAL_FERN = BLOCKS.register(
        ModBlockId.TEMPORAL_FERN.id(),
        () -> new TemporalFernBlock(TemporalFernBlock.createProperties("temporal_fern"))
    );

    public static final RegistrySupplier<Block> TEMPORAL_GRASS = BLOCKS.register(
        ModBlockId.TEMPORAL_GRASS.id(),
        () -> new TemporalShortGrassBlock(TemporalShortGrassBlock.createProperties("temporal_grass"))
    );

    public static final RegistrySupplier<Block> FADED_TEMPORAL_GRASS = BLOCKS.register(
        ModBlockId.FADED_TEMPORAL_GRASS.id(),
        () -> new FadedTemporalGrassBlock(FadedTemporalGrassBlock.createProperties("faded_temporal_grass"))
    );

    public static final RegistrySupplier<Block> TEMPORAL_DEAD_BUSH = BLOCKS.register(
        ModBlockId.TEMPORAL_DEAD_BUSH.id(),
        () -> new TemporalDeadBushBlock(TemporalDeadBushBlock.createProperties("temporal_dead_bush"))
    );

    public static final RegistrySupplier<Block> TEMPORAL_KELP = BLOCKS.register(
        ModBlockId.TEMPORAL_KELP.id(),
        () -> new TemporalKelpBlock(TemporalKelpBlock.createProperties(ModBlockId.TEMPORAL_KELP.id()))
    );

    public static final RegistrySupplier<Block> TEMPORAL_KELP_PLANT = BLOCKS.register(
        ModBlockId.TEMPORAL_KELP_PLANT.id(),
        () -> new TemporalKelpPlantBlock(TemporalKelpPlantBlock.createProperties(ModBlockId.TEMPORAL_KELP_PLANT.id()))
    );

    public static final RegistrySupplier<Block> TEMPORAL_SEAGRASS = BLOCKS.register(
        ModBlockId.TEMPORAL_SEAGRASS.id(),
        () -> new TemporalSeagrassBlock(TemporalSeagrassBlock.createProperties(ModBlockId.TEMPORAL_SEAGRASS.id()))
    );

    public static final RegistrySupplier<Block> TALL_TEMPORAL_SEAGRASS = BLOCKS.register(
        ModBlockId.TALL_TEMPORAL_SEAGRASS.id(),
        () -> new TallTemporalSeagrassBlock(TallTemporalSeagrassBlock.createProperties(ModBlockId.TALL_TEMPORAL_SEAGRASS.id()))
    );

    public static final RegistrySupplier<Block> LUMEN_POLYP = BLOCKS.register(
        ModBlockId.LUMEN_POLYP.id(),
        () -> new LumenPolypBlock(LumenPolypBlock.createProperties(ModBlockId.LUMEN_POLYP.id()))
    );

    public static final RegistrySupplier<Block> DAWN_CHRONO_CORAL = BLOCKS.register(
        ModBlockId.DAWN_CHRONO_CORAL.id(),
        () -> new ChronoCoralBlock(ChronoCoralBlock.createProperties(ModBlockId.DAWN_CHRONO_CORAL.id()))
    );

    public static final RegistrySupplier<Block> DUSK_CHRONO_CORAL = BLOCKS.register(
        ModBlockId.DUSK_CHRONO_CORAL.id(),
        () -> new ChronoCoralBlock(ChronoCoralBlock.createProperties(ModBlockId.DUSK_CHRONO_CORAL.id()))
    );

    public static final RegistrySupplier<Block> TWILIGHT_CHRONO_CORAL = BLOCKS.register(
        ModBlockId.TWILIGHT_CHRONO_CORAL.id(),
        () -> new ChronoCoralBlock(ChronoCoralBlock.createProperties(ModBlockId.TWILIGHT_CHRONO_CORAL.id()))
    );

    public static final RegistrySupplier<Block> ETERNAL_CHRONO_CORAL = BLOCKS.register(
        ModBlockId.ETERNAL_CHRONO_CORAL.id(),
        () -> new ChronoCoralBlock(ChronoCoralBlock.createProperties(ModBlockId.ETERNAL_CHRONO_CORAL.id()))
    );

    // === Time Torches ===

    public static final RegistrySupplier<Block> PURPLE_TIME_TORCH = BLOCKS.register(
        ModBlockId.PURPLE_TIME_TORCH.id(),
        () -> new TimeTorchBlock(ModParticles.PURPLE_TIME_TORCH_FLAME, TimeTorchBlock.createProperties("purple_time_torch"))
    );

    public static final RegistrySupplier<Block> ORANGE_TIME_TORCH = BLOCKS.register(
        ModBlockId.ORANGE_TIME_TORCH.id(),
        () -> new TimeTorchBlock(ModParticles.ORANGE_TIME_TORCH_FLAME, TimeTorchBlock.createProperties("orange_time_torch"))
    );

    public static final RegistrySupplier<Block> PINK_TIME_TORCH = BLOCKS.register(
        ModBlockId.PINK_TIME_TORCH.id(),
        () -> new TimeTorchBlock(ModParticles.PINK_TIME_TORCH_FLAME, TimeTorchBlock.createProperties("pink_time_torch"))
    );

    public static final RegistrySupplier<Block> WALL_PURPLE_TIME_TORCH = BLOCKS.register(
        ModBlockId.WALL_PURPLE_TIME_TORCH.id(),
        () -> new WallTimeTorchBlock(ModParticles.PURPLE_TIME_TORCH_FLAME, WallTimeTorchBlock.createProperties("wall_purple_time_torch"))
    );

    public static final RegistrySupplier<Block> WALL_ORANGE_TIME_TORCH = BLOCKS.register(
        ModBlockId.WALL_ORANGE_TIME_TORCH.id(),
        () -> new WallTimeTorchBlock(ModParticles.ORANGE_TIME_TORCH_FLAME, WallTimeTorchBlock.createProperties("wall_orange_time_torch"))
    );

    public static final RegistrySupplier<Block> WALL_PINK_TIME_TORCH = BLOCKS.register(
        ModBlockId.WALL_PINK_TIME_TORCH.id(),
        () -> new WallTimeTorchBlock(ModParticles.PINK_TIME_TORCH_FLAME, WallTimeTorchBlock.createProperties("wall_pink_time_torch"))
    );

    // === Lanterns ===

    public static final RegistrySupplier<Block> TEMPORAL_LANTERN = BLOCKS.register(
        ModBlockId.TEMPORAL_LANTERN.id(),
        () -> new TemporalLanternBlock(TemporalLanternBlock.createProperties())
    );

    public static final RegistrySupplier<Block> DAWN_LANTERN = BLOCKS.register(
        ModBlockId.DAWN_LANTERN.id(),
        () -> new DawnLanternBlock(DawnLanternBlock.createProperties())
    );

    public static final RegistrySupplier<Block> DUSK_LANTERN = BLOCKS.register(
        ModBlockId.DUSK_LANTERN.id(),
        () -> new DuskLanternBlock(DuskLanternBlock.createProperties())
    );

    /**
     * Boss Room Door - Custom iron door with BlockEntity for NBT data storage.
     * Identical appearance to vanilla iron door but can differentiate between:
     * - Entrance door (requires Key to Master Clock)
     * - Boss room door (requires 3x Ancient Gears)
     * Door type is stored in BlockEntity NBT and set in structure files.
     */
    public static final RegistrySupplier<Block> BOSS_ROOM_DOOR = BLOCKS.register(
        ModBlockId.BOSS_ROOM_DOOR.id(),
        () -> new BossRoomDoorBlock(
            CompatBlockProperties.ofFullCopy(Blocks.IRON_DOOR)
                .noOcclusion()
                .setId(net.minecraft.resources.ResourceKey.create(net.minecraft.core.registries.Registries.BLOCK,
                    net.minecraft.resources.ResourceLocation.fromNamespaceAndPath(ChronoDawn.MOD_ID, "boss_room_door")))
        )
    );

    /**
     * Entropy Crypt Trapdoor - Trapdoor that leads to Vault in Entropy Crypt.
     *
     * When a player tries to open it, Entropy Keeper spawns.
     * After the boss is spawned (ACTIVATED=true), functions as normal trapdoor.
     *
     * Task: T237 - Entropy Keeper boss spawn system
     */
    public static final RegistrySupplier<Block> ENTROPY_CRYPT_TRAPDOOR = BLOCKS.register(
        ModBlockId.ENTROPY_CRYPT_TRAPDOOR.id(),
        () -> new EntropyCryptTrapdoorBlock(
            CompatBlockProperties.ofFullCopy(Blocks.IRON_TRAPDOOR)
                .noOcclusion()
                .setId(net.minecraft.resources.ResourceKey.create(net.minecraft.core.registries.Registries.BLOCK,
                    net.minecraft.resources.ResourceLocation.fromNamespaceAndPath(ChronoDawn.MOD_ID, "entropy_crypt_trapdoor")))
        )
    );

    /**
     * Temporal Particle Emitter - Invisible block that emits time distortion particles.
     *
     * Used in Ancient Ruins to visualize Temporal Seal failure.
     * Emits purple portal particles that float upward, indicating temporal energy leakage.
     * Invisible, indestructible, no collision - intended for structure placement only.
     *
     * Task: T115m [US2]
     * Reference: docs/archive/chrono-dawn-mod/lore.md
     */
    public static final RegistrySupplier<Block> TEMPORAL_PARTICLE_EMITTER = BLOCKS.register(
        ModBlockId.TEMPORAL_PARTICLE_EMITTER.id(),
        () -> new TemporalParticleEmitterBlock(TemporalParticleEmitterBlock.createProperties())
    );

    /**
     * Decorative Water - Water block that looks like vanilla water but has a different ID.
     *
     * Used in NBT structure files to distinguish decorative water from Aquifer water.
     * During structure generation:
     * - Aquifer water (minecraft:water) is removed to prevent waterlogging
     * - Decorative water (chronodawn:decorative_water) is preserved
     * - A processor converts decorative water to minecraft:water after placement
     *
     * Creative mode only - place with Decorative Water Bucket.
     *
     * Task: T239 [US3] Guardian Vault & Master Clock waterlogging prevention
     */
    public static final RegistrySupplier<Block> DECORATIVE_WATER = BLOCKS.register(
        ModBlockId.DECORATIVE_WATER.id(),
        () -> new DecorativeWaterBlock(ModFluids.DECORATIVE_WATER.get(), CompatBlockProperties.ofFullCopy(Blocks.WATER)
                .setId(net.minecraft.resources.ResourceKey.create(net.minecraft.core.registries.Registries.BLOCK,
                    net.minecraft.resources.ResourceLocation.fromNamespaceAndPath(ChronoDawn.MOD_ID, "decorative_water"))))
    );

    /**
     * Boss Room Boundary Marker - Special marker block for defining boss room protection areas.
     * Visible during structure editing (Jigsaw-like appearance).
     * Replaced with specified block during world generation.
     * Not included in creative tab - placed via Structure Block.
     */
    public static final RegistrySupplier<Block> BOSS_ROOM_BOUNDARY_MARKER = BLOCKS.register(
        ModBlockId.BOSS_ROOM_BOUNDARY_MARKER.id(),
        () -> new BossRoomBoundaryMarkerBlock(Block.Properties.of()
            .strength(-1.0F, 3600000.0F) // Unbreakable like bedrock
            .noLootTable()
            .noOcclusion()
            .setId(net.minecraft.resources.ResourceKey.create(net.minecraft.core.registries.Registries.BLOCK,
                net.minecraft.resources.ResourceLocation.fromNamespaceAndPath(ChronoDawn.MOD_ID, "boss_room_boundary_marker"))))
    );

    // ===== Dark Time Wood Blocks =====

    /**
     * Dark Time Wood Log - Darker variant of Time Wood Log.
     * Found in tall trees in the ChronoDawn dimension.
     */
    public static final RegistrySupplier<Block> DARK_TIME_WOOD_LOG = BLOCKS.register(
        ModBlockId.DARK_TIME_WOOD_LOG.id(),
        () -> new DarkTimeWoodLog(DarkTimeWoodLog.createProperties())
    );

    /**
     * Stripped Dark Time Wood Log - Stripped variant of Dark Time Wood Log.
     * Obtained by right-clicking Dark Time Wood Log with an axe.
     */
    public static final RegistrySupplier<Block> STRIPPED_DARK_TIME_WOOD_LOG = BLOCKS.register(
        ModBlockId.STRIPPED_DARK_TIME_WOOD_LOG.id(),
        () -> new StrippedDarkTimeWoodLog(StrippedDarkTimeWoodLog.createProperties())
    );

    /**
     * Dark Time Wood - All-bark variant of Dark Time Wood Log.
     * Crafted from 4 Dark Time Wood Logs (2x2 pattern).
     * Can be stripped to Stripped Dark Time Wood with an axe.
     */
    public static final RegistrySupplier<Block> DARK_TIME_WOOD = BLOCKS.register(
        ModBlockId.DARK_TIME_WOOD.id(),
        () -> new RotatedPillarBlock(
            Block.Properties.of()
                .mapColor(MapColor.WOOD)
                .strength(2.0f, 2.0f)
                .sound(SoundType.WOOD)
                .setId(net.minecraft.resources.ResourceKey.create(net.minecraft.core.registries.Registries.BLOCK,
                    net.minecraft.resources.ResourceLocation.fromNamespaceAndPath(ChronoDawn.MOD_ID, "dark_time_wood")))
        )
    );

    /**
     * Stripped Dark Time Wood - Stripped variant of Dark Time Wood.
     * Obtained by right-clicking Dark Time Wood with an axe.
     */
    public static final RegistrySupplier<Block> STRIPPED_DARK_TIME_WOOD = BLOCKS.register(
        ModBlockId.STRIPPED_DARK_TIME_WOOD.id(),
        () -> new RotatedPillarBlock(
            Block.Properties.of()
                .mapColor(MapColor.WOOD)
                .strength(2.0f, 2.0f)
                .sound(SoundType.WOOD)
                .setId(net.minecraft.resources.ResourceKey.create(net.minecraft.core.registries.Registries.BLOCK,
                    net.minecraft.resources.ResourceLocation.fromNamespaceAndPath(ChronoDawn.MOD_ID, "stripped_dark_time_wood")))
        )
    );

    /**
     * Dark Time Wood Leaves - Darker variant of Time Wood Leaves.
     * Forms the canopy of tall dark trees.
     */
    public static final RegistrySupplier<Block> DARK_TIME_WOOD_LEAVES = BLOCKS.register(
        ModBlockId.DARK_TIME_WOOD_LEAVES.id(),
        () -> new DarkTimeWoodLeaves(DarkTimeWoodLeaves.createProperties())
    );

    /**
     * Dark Time Wood Planks - Crafted from Dark Time Wood Logs.
     */
    public static final RegistrySupplier<Block> DARK_TIME_WOOD_PLANKS = BLOCKS.register(
        ModBlockId.DARK_TIME_WOOD_PLANKS.id(),
        () -> new DarkTimeWoodPlanks(DarkTimeWoodPlanks.createProperties())
    );

    /**
     * Dark Time Wood Stairs - Stair variant of Dark Time Wood Planks.
     */
    public static final RegistrySupplier<Block> DARK_TIME_WOOD_STAIRS = BLOCKS.register(
        ModBlockId.DARK_TIME_WOOD_STAIRS.id(),
        () -> new DarkTimeWoodStairs(DarkTimeWoodStairs.createProperties())
    );

    /**
     * Dark Time Wood Slab - Slab variant of Dark Time Wood Planks.
     */
    public static final RegistrySupplier<Block> DARK_TIME_WOOD_SLAB = BLOCKS.register(
        ModBlockId.DARK_TIME_WOOD_SLAB.id(),
        () -> new DarkTimeWoodSlab(DarkTimeWoodSlab.createProperties())
    );

    /**
     * Dark Time Wood Fence - Fence variant of Dark Time Wood Planks.
     */
    public static final RegistrySupplier<Block> DARK_TIME_WOOD_FENCE = BLOCKS.register(
        ModBlockId.DARK_TIME_WOOD_FENCE.id(),
        () -> new DarkTimeWoodFence(DarkTimeWoodFence.createProperties())
    );

    /**
     * Dark Time Wood Door - Wooden door that can be opened/closed.
     */
    public static final RegistrySupplier<Block> DARK_TIME_WOOD_DOOR = BLOCKS.register(
        ModBlockId.DARK_TIME_WOOD_DOOR.id(),
        () -> new DarkTimeWoodDoor(DarkTimeWoodDoor.createProperties())
    );

    /**
     * Dark Time Wood Trapdoor - Wooden trapdoor that can be opened/closed.
     */
    public static final RegistrySupplier<Block> DARK_TIME_WOOD_TRAPDOOR = BLOCKS.register(
        ModBlockId.DARK_TIME_WOOD_TRAPDOOR.id(),
        () -> new DarkTimeWoodTrapdoor(DarkTimeWoodTrapdoor.createProperties())
    );

    /**
     * Dark Time Wood Fence Gate - Fence gate that connects to fences.
     */
    public static final RegistrySupplier<Block> DARK_TIME_WOOD_FENCE_GATE = BLOCKS.register(
        ModBlockId.DARK_TIME_WOOD_FENCE_GATE.id(),
        () -> new DarkTimeWoodFenceGate(DarkTimeWoodFenceGate.createProperties())
    );

    /**
     * Dark Time Wood Button - Wooden button that emits redstone signal.
     */
    public static final RegistrySupplier<Block> DARK_TIME_WOOD_BUTTON = BLOCKS.register(
        ModBlockId.DARK_TIME_WOOD_BUTTON.id(),
        () -> new DarkTimeWoodButton(DarkTimeWoodButton.createProperties())
    );

    /**
     * Dark Time Wood Pressure Plate - Wooden pressure plate that emits redstone signal.
     */
    public static final RegistrySupplier<Block> DARK_TIME_WOOD_PRESSURE_PLATE = BLOCKS.register(
        ModBlockId.DARK_TIME_WOOD_PRESSURE_PLATE.id(),
        () -> new DarkTimeWoodPressurePlate(DarkTimeWoodPressurePlate.createProperties())
    );

    /**
     * Dark Time Wood Sapling - Grows into Dark Time Wood trees (tall variant).
     */
    public static final RegistrySupplier<Block> DARK_TIME_WOOD_SAPLING = BLOCKS.register(
        ModBlockId.DARK_TIME_WOOD_SAPLING.id(),
        () -> new DarkTimeWoodSapling(DarkTimeWoodSapling.createProperties())
    );

    /**
     * Potted Dark Time Wood Sapling - Decorative potted version of Dark Time Wood Sapling.
     */
    public static final RegistrySupplier<Block> POTTED_DARK_TIME_WOOD_SAPLING = BLOCKS.register(
        ModBlockId.POTTED_DARK_TIME_WOOD_SAPLING.id(),
        () -> new FlowerPotBlock(DARK_TIME_WOOD_SAPLING.get(), CompatBlockProperties.ofFullCopy(Blocks.FLOWER_POT)
                .setId(net.minecraft.resources.ResourceKey.create(net.minecraft.core.registries.Registries.BLOCK,
                    net.minecraft.resources.ResourceLocation.fromNamespaceAndPath(ChronoDawn.MOD_ID, "potted_dark_time_wood_sapling"))))
    );

    // ===== Ancient Time Wood Blocks =====

    /**
     * Ancient Time Wood Log - Weathered variant of Time Wood Log.
     * Found in wide-canopy trees in the ChronoDawn dimension.
     */
    public static final RegistrySupplier<Block> ANCIENT_TIME_WOOD_LOG = BLOCKS.register(
        ModBlockId.ANCIENT_TIME_WOOD_LOG.id(),
        () -> new AncientTimeWoodLog(AncientTimeWoodLog.createProperties())
    );

    /**
     * Stripped Ancient Time Wood Log - Stripped variant of Ancient Time Wood Log.
     * Obtained by right-clicking Ancient Time Wood Log with an axe.
     */
    public static final RegistrySupplier<Block> STRIPPED_ANCIENT_TIME_WOOD_LOG = BLOCKS.register(
        ModBlockId.STRIPPED_ANCIENT_TIME_WOOD_LOG.id(),
        () -> new StrippedAncientTimeWoodLog(StrippedAncientTimeWoodLog.createProperties())
    );

    /**
     * Ancient Time Wood - All-bark variant of Ancient Time Wood Log.
     * Crafted from 4 Ancient Time Wood Logs (2x2 pattern).
     * Can be stripped to Stripped Ancient Time Wood with an axe.
     */
    public static final RegistrySupplier<Block> ANCIENT_TIME_WOOD = BLOCKS.register(
        ModBlockId.ANCIENT_TIME_WOOD.id(),
        () -> new RotatedPillarBlock(
            Block.Properties.of()
                .mapColor(MapColor.WOOD)
                .strength(2.0f, 2.0f)
                .sound(SoundType.WOOD)
                .setId(net.minecraft.resources.ResourceKey.create(net.minecraft.core.registries.Registries.BLOCK,
                    net.minecraft.resources.ResourceLocation.fromNamespaceAndPath(ChronoDawn.MOD_ID, "ancient_time_wood")))
        )
    );

    /**
     * Stripped Ancient Time Wood - Stripped variant of Ancient Time Wood.
     * Obtained by right-clicking Ancient Time Wood with an axe.
     */
    public static final RegistrySupplier<Block> STRIPPED_ANCIENT_TIME_WOOD = BLOCKS.register(
        ModBlockId.STRIPPED_ANCIENT_TIME_WOOD.id(),
        () -> new RotatedPillarBlock(
            Block.Properties.of()
                .mapColor(MapColor.WOOD)
                .strength(2.0f, 2.0f)
                .sound(SoundType.WOOD)
                .setId(net.minecraft.resources.ResourceKey.create(net.minecraft.core.registries.Registries.BLOCK,
                    net.minecraft.resources.ResourceLocation.fromNamespaceAndPath(ChronoDawn.MOD_ID, "stripped_ancient_time_wood")))
        )
    );

    /**
     * Ancient Time Wood Leaves - Wider-spreading leaves for ancient trees.
     * Forms a broad canopy on ancient trees.
     */
    public static final RegistrySupplier<Block> ANCIENT_TIME_WOOD_LEAVES = BLOCKS.register(
        ModBlockId.ANCIENT_TIME_WOOD_LEAVES.id(),
        () -> new AncientTimeWoodLeaves(AncientTimeWoodLeaves.createProperties())
    );

    /**
     * Ancient Time Wood Planks - Crafted from Ancient Time Wood Logs.
     */
    public static final RegistrySupplier<Block> ANCIENT_TIME_WOOD_PLANKS = BLOCKS.register(
        ModBlockId.ANCIENT_TIME_WOOD_PLANKS.id(),
        () -> new AncientTimeWoodPlanks(AncientTimeWoodPlanks.createProperties())
    );

    /**
     * Ancient Time Wood Stairs - Stair variant of Ancient Time Wood Planks.
     */
    public static final RegistrySupplier<Block> ANCIENT_TIME_WOOD_STAIRS = BLOCKS.register(
        ModBlockId.ANCIENT_TIME_WOOD_STAIRS.id(),
        () -> new AncientTimeWoodStairs(AncientTimeWoodStairs.createProperties())
    );

    /**
     * Ancient Time Wood Slab - Slab variant of Ancient Time Wood Planks.
     */
    public static final RegistrySupplier<Block> ANCIENT_TIME_WOOD_SLAB = BLOCKS.register(
        ModBlockId.ANCIENT_TIME_WOOD_SLAB.id(),
        () -> new AncientTimeWoodSlab(AncientTimeWoodSlab.createProperties())
    );

    /**
     * Ancient Time Wood Fence - Fence variant of Ancient Time Wood Planks.
     */
    public static final RegistrySupplier<Block> ANCIENT_TIME_WOOD_FENCE = BLOCKS.register(
        ModBlockId.ANCIENT_TIME_WOOD_FENCE.id(),
        () -> new AncientTimeWoodFence(AncientTimeWoodFence.createProperties())
    );

    /**
     * Ancient Time Wood Door - Wooden door that can be opened/closed.
     */
    public static final RegistrySupplier<Block> ANCIENT_TIME_WOOD_DOOR = BLOCKS.register(
        ModBlockId.ANCIENT_TIME_WOOD_DOOR.id(),
        () -> new AncientTimeWoodDoor(AncientTimeWoodDoor.createProperties())
    );

    /**
     * Ancient Time Wood Trapdoor - Wooden trapdoor that can be opened/closed.
     */
    public static final RegistrySupplier<Block> ANCIENT_TIME_WOOD_TRAPDOOR = BLOCKS.register(
        ModBlockId.ANCIENT_TIME_WOOD_TRAPDOOR.id(),
        () -> new AncientTimeWoodTrapdoor(AncientTimeWoodTrapdoor.createProperties())
    );

    /**
     * Ancient Time Wood Fence Gate - Fence gate that connects to fences.
     */
    public static final RegistrySupplier<Block> ANCIENT_TIME_WOOD_FENCE_GATE = BLOCKS.register(
        ModBlockId.ANCIENT_TIME_WOOD_FENCE_GATE.id(),
        () -> new AncientTimeWoodFenceGate(AncientTimeWoodFenceGate.createProperties())
    );

    /**
     * Ancient Time Wood Button - Wooden button that emits redstone signal.
     */
    public static final RegistrySupplier<Block> ANCIENT_TIME_WOOD_BUTTON = BLOCKS.register(
        ModBlockId.ANCIENT_TIME_WOOD_BUTTON.id(),
        () -> new AncientTimeWoodButton(AncientTimeWoodButton.createProperties())
    );

    /**
     * Ancient Time Wood Pressure Plate - Wooden pressure plate that emits redstone signal.
     */
    public static final RegistrySupplier<Block> ANCIENT_TIME_WOOD_PRESSURE_PLATE = BLOCKS.register(
        ModBlockId.ANCIENT_TIME_WOOD_PRESSURE_PLATE.id(),
        () -> new AncientTimeWoodPressurePlate(AncientTimeWoodPressurePlate.createProperties())
    );

    /**
     * Ancient Time Wood Sapling - Grows into Ancient Time Wood trees (wide-canopy variant).
     */
    public static final RegistrySupplier<Block> ANCIENT_TIME_WOOD_SAPLING = BLOCKS.register(
        ModBlockId.ANCIENT_TIME_WOOD_SAPLING.id(),
        () -> new AncientTimeWoodSapling(AncientTimeWoodSapling.createProperties())
    );

    /**
     * Potted Ancient Time Wood Sapling - Decorative potted version of Ancient Time Wood Sapling.
     */
    public static final RegistrySupplier<Block> POTTED_ANCIENT_TIME_WOOD_SAPLING = BLOCKS.register(
        ModBlockId.POTTED_ANCIENT_TIME_WOOD_SAPLING.id(),
        () -> new FlowerPotBlock(ANCIENT_TIME_WOOD_SAPLING.get(), CompatBlockProperties.ofFullCopy(Blocks.FLOWER_POT)
                .setId(net.minecraft.resources.ResourceKey.create(net.minecraft.core.registries.Registries.BLOCK,
                    net.minecraft.resources.ResourceLocation.fromNamespaceAndPath(ChronoDawn.MOD_ID, "potted_ancient_time_wood_sapling"))))
    );

    /**
     * Initialize block registry.
     * This method must be called during mod initialization.
     */
    public static void register() {
        BLOCKS.register();
        ChronoDawn.LOGGER.debug("Registered ModBlocks");
    }
}
