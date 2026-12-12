package com.chronodawn.neoforge.client;

import com.chronodawn.ChronoDawn;
import com.chronodawn.client.CobwebColorProvider;
import com.chronodawn.client.LeafColorProvider;
import com.chronodawn.client.TemporalGrassEdgeTint;
import com.chronodawn.client.TemporalPlantColorProvider;
import com.chronodawn.client.model.*;
import com.chronodawn.client.particle.ChronoDawnPortalParticle;
import com.chronodawn.client.particle.ChronoShieldEchoParticle;
import com.chronodawn.client.particle.TimeLeafParticle;
import com.chronodawn.client.renderer.*;
import com.chronodawn.client.renderer.mobs.*;
import com.chronodawn.gui.ChronicleScreen;
import com.chronodawn.gui.data.ChronicleData;
import com.chronodawn.items.ChronicleBookItem;
import com.chronodawn.registry.ModBlockEntities;
import com.chronodawn.registry.ModBlocks;
import com.chronodawn.registry.ModEntities;
import com.chronodawn.registry.ModFluids;
import com.chronodawn.registry.ModParticles;
import dev.architectury.registry.registries.RegistrySupplier;
import net.minecraft.client.color.block.BlockTintSource;
import net.minecraft.client.core.registries.ClientRegistries;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleType;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.entity.EntityType;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.client.extensions.common.IClientFluidExtensions;
import net.neoforged.neoforge.client.registries.DependentDeferredRegister;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.RegisterEvent;
import net.minecraft.client.particle.FlameParticle;
import net.minecraft.client.renderer.block.BlockAndTintGetter;
import net.minecraft.client.renderer.block.FluidModel;
import net.minecraft.client.renderer.blockentity.ChestRenderer;
import net.minecraft.client.resources.model.sprite.Material;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.Identifier;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.fml.event.lifecycle.FMLClientSetupEvent;
import net.neoforged.neoforge.client.event.*;
import net.neoforged.neoforge.client.extensions.common.RegisterClientExtensionsEvent;
import net.neoforged.neoforge.event.entity.player.PlayerInteractEvent;

import java.util.List;

/**
 * NeoForge client-side initialization for ChronoDawn mod.
 *
 * Handles client-only registrations such as:
 * - Block render layers (for transparent/cutout blocks)
 * - Block color providers (for tinted blocks like leaves)
 * - Entity renderers
 * - Particle effects
 *
 * This class is only loaded on the client side (Dist.CLIENT).
 */
@EventBusSubscriber(modid = ChronoDawn.MOD_ID, value = Dist.CLIENT)
public class ChronoDawnClientNeoForge {

    /**
     * Client setup event handler.
     * Called during FML client setup phase.
     *
     * @param event The client setup event
     */
    @SubscribeEvent
    public static void onClientSetup(FMLClientSetupEvent event) {
        event.enqueueWork(() -> {
            registerBlockColors();
            registerItemProperties();
        });
    }

    /**
     * 26.2: Gui's render pipeline no longer hands a drawable GuiGraphicsExtractor to a
     * plain Mixin injection (see PortalOverlayGuiLayer), so the portal overlay/fade
     * effect is registered through NeoForge's GuiLayer system instead.
     *
     * @param event The GUI layer registration event
     */
    @SubscribeEvent
    // 26.4: RegisterGuiLayersEvent/GuiLayer were renamed to RegisterHudLayersEvent/HudLayer
    public static void onRegisterGuiLayers(RegisterHudLayersEvent event) {
        event.registerAboveAll(Identifier.fromNamespaceAndPath(ChronoDawn.MOD_ID, "portal_overlay"), new PortalOverlayGuiLayer());
    }

    /**
     * Register entity model layers for custom entity models.
     * Called during entity model layer registration phase.
     *
     * @param event The layer definitions registration event
     */
    @SubscribeEvent
    public static void onRegisterLayerDefinitions(EntityRenderersEvent.RegisterLayerDefinitions event) {
        // Register Time Guardian model layer
        event.registerLayerDefinition(
            TimeGuardianRenderer.LAYER_LOCATION,
            TimeGuardianModel::createBodyLayer
        );

        // Register Chronos Warden model layer
        event.registerLayerDefinition(
            ChronosWardenModel.LAYER_LOCATION,
            ChronosWardenModel::createBodyLayer
        );

        // Register Time Tyrant model layer
        event.registerLayerDefinition(
            TimeTyrantRenderer.LAYER_LOCATION,
            TimeTyrantModel::createBodyLayer
        );

        // Register custom mob model layers
        event.registerLayerDefinition(
            TemporalWraithModel.LAYER_LOCATION,
            TemporalWraithModel::createBodyLayer
        );

        event.registerLayerDefinition(
            ClockworkSentinelModel.LAYER_LOCATION,
            ClockworkSentinelModel::createBodyLayer
        );

        event.registerLayerDefinition(
            TimeKeeperModel.LAYER_LOCATION,
            TimeKeeperModel::createBodyLayer
        );

        event.registerLayerDefinition(
            FloqModel.LAYER_LOCATION,
            FloqModel::createBodyLayer
        );

        event.registerLayerDefinition(
            ClockworkColossusRenderer.LAYER_LOCATION,
            ClockworkColossusModel::createBodyLayer
        );

        event.registerLayerDefinition(
            TemporalPhantomRenderer.LAYER_LOCATION,
            TemporalPhantomModel::createBodyLayer
        );

        event.registerLayerDefinition(
            EntropyKeeperRenderer.LAYER_LOCATION,
            EntropyKeeperModel::createBodyLayer
        );

        event.registerLayerDefinition(
            EpochHuskModel.LAYER_LOCATION,
            EpochHuskModel::createBodyLayer
        );

        event.registerLayerDefinition(
            ForgottenMinuteModel.LAYER_LOCATION,
            ForgottenMinuteModel::createBodyLayer
        );

        event.registerLayerDefinition(
            ChronalLeechModel.LAYER_LOCATION,
            ChronalLeechModel::createBodyLayer
        );

        event.registerLayerDefinition(
            MomentCreeperModel.LAYER_LOCATION,
            MomentCreeperModel::createBodyLayer
        );

        event.registerLayerDefinition(
            GlideFishModel.LAYER_LOCATION,
            GlideFishModel::createBodyLayer
        );

        event.registerLayerDefinition(
            TimelineStriderModel.LAYER_LOCATION,
            TimelineStriderModel::createBodyLayer
        );

        event.registerLayerDefinition(
            HourglassGolemModel.LAYER_LOCATION,
            HourglassGolemModel::createBodyLayer
        );

        event.registerLayerDefinition(
            SecondhandArcherModel.LAYER_LOCATION,
            SecondhandArcherModel::createBodyLayer
        );

        event.registerLayerDefinition(
            ParadoxCrawlerModel.LAYER_LOCATION,
            ParadoxCrawlerModel::createBodyLayer
        );

        event.registerLayerDefinition(
            ChronoTurtleModel.LAYER_LOCATION,
            ChronoTurtleModel::createBodyLayer
        );

        event.registerLayerDefinition(
            TimeboundRabbitModel.LAYER_LOCATION,
            TimeboundRabbitModel::createBodyLayer
        );

        event.registerLayerDefinition(
            PulseHogModel.LAYER_LOCATION,
            PulseHogModel::createBodyLayer
        );

        event.registerLayerDefinition(
            SecondwingFowlModel.LAYER_LOCATION,
            SecondwingFowlModel::createBodyLayer
        );

        // Register Ticking Sheep model layers (body + wool)
        event.registerLayerDefinition(
            TickingSheepBodyModel.LAYER_LOCATION,
            TickingSheepBodyModel::createBodyLayer
        );
        event.registerLayerDefinition(
            TickingSheepWoolModel.LAYER_LOCATION,
            TickingSheepWoolModel::createBodyLayer
        );

        // Register Chrono Bovine model layer
        event.registerLayerDefinition(
            ChronoBovineModel.LAYER_LOCATION,
            ChronoBovineModel::createBodyLayer
        );
        event.registerLayerDefinition(
            TemporalCapridModel.LAYER_LOCATION,
            TemporalCapridModel::createBodyLayer
        );

        // Register Chrono Ursid model layer
        event.registerLayerDefinition(
            ChronoUrsidModel.LAYER_LOCATION,
            ChronoUrsidModel::createBodyLayer
        );

        // Register boat and chest boat model layers (version-specific)
        VersionSpecificClientHelper.registerBoatModelLayers(event);

        ChronoDawn.LOGGER.debug("Registered entity model layers for NeoForge");
    }

    /**
     * Register entity renderers for custom entities.
     * Called during entity renderer registration phase.
     *
     * @param event The entity renderers registration event
     */
    // 26.4: EntityRenderersEvent.RegisterRenderers was removed. Renderer providers are entries of vanilla
    // client registries (keyed by the entity/block entity type id), filled through RegisterEvent.
    @SubscribeEvent
    public static void onRegisterEntityRenderers(RegisterEvent event) {
        event.register(ClientRegistries.BLOCK_ENTITY_RENDERER, helper -> {
            // Watchmaker's Chest draws as a plain vanilla chest
            registerBlockEntityRenderer(helper, ModBlockEntities.WATCHMAKER_CHEST.get(), ChestRenderer::new);
        });
        event.register(ClientRegistries.ENTITY_RENDERER,
            helper -> registerEntityRenderers(new EntityRendererRegistrar(helper)));
    }

    private static <T extends net.minecraft.world.level.block.entity.BlockEntity,
            S extends net.minecraft.client.renderer.blockentity.state.BlockEntityRenderState> void
    registerBlockEntityRenderer(
        RegisterEvent.RegisterHelper<net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider<?, ?>> helper,
        net.minecraft.world.level.block.entity.BlockEntityType<? extends T> type,
        net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider<T, S> provider
    ) {
        helper.register(BuiltInRegistries.BLOCK_ENTITY_TYPE.getKey(type), provider);
    }

    /**
     * Adapter that keeps the registration calls below in the shape of the removed
     * EntityRenderersEvent.RegisterRenderers#registerEntityRenderer.
     */
    private static final class EntityRendererRegistrar {
        private final RegisterEvent.RegisterHelper<EntityRendererProvider<?>> helper;

        private EntityRendererRegistrar(RegisterEvent.RegisterHelper<EntityRendererProvider<?>> helper) {
            this.helper = helper;
        }

        <T extends Entity> void registerEntityRenderer(EntityType<? extends T> type, EntityRendererProvider<T> provider) {
            helper.register(BuiltInRegistries.ENTITY_TYPE.getKey(type), provider);
        }
    }

    private static void registerEntityRenderers(EntityRendererRegistrar event) {

        // Register Time Guardian with custom renderer
        event.registerEntityRenderer(
            ModEntities.TIME_GUARDIAN.get(),
            TimeGuardianRenderer::new
        );

        // Register Chronos Warden with custom renderer
        event.registerEntityRenderer(
            ModEntities.CHRONOS_WARDEN.get(),
            ChronosWardenRenderer::new
        );

        // Register Time Tyrant with custom renderer
        event.registerEntityRenderer(
            ModEntities.TIME_TYRANT.get(),
            TimeTyrantRenderer::new
        );

        // Register Time Arrow with custom renderer
        event.registerEntityRenderer(
            ModEntities.TIME_ARROW.get(),
            TimeArrowRenderer::new
        );

        // Register Time Blast with custom renderer
        event.registerEntityRenderer(
            ModEntities.TIME_BLAST.get(),
            TimeBlastRenderer::new
        );

        // Temporal Echo Decoy is drawn as a translucent copy of the wearer
        event.registerEntityRenderer(
            ModEntities.TEMPORAL_ECHO_DECOY.get(),
            com.chronodawn.client.renderer.TemporalEchoDecoyRenderer::new
        );

        // Register Gear Projectile with custom renderer
        event.registerEntityRenderer(
            ModEntities.GEAR_PROJECTILE.get(),
            GearProjectileRenderer::new
        );

        // Register Clockwork Colossus with custom renderer
        event.registerEntityRenderer(
            ModEntities.CLOCKWORK_COLOSSUS.get(),
            ClockworkColossusRenderer::new
        );

        // Register Temporal Phantom with custom renderer
        event.registerEntityRenderer(
            ModEntities.TEMPORAL_PHANTOM.get(),
            TemporalPhantomRenderer::new
        );

        // Register Entropy Keeper with custom renderer
        event.registerEntityRenderer(
            ModEntities.ENTROPY_KEEPER.get(),
            EntropyKeeperRenderer::new
        );

        // Register custom mobs with renderers
        event.registerEntityRenderer(
            ModEntities.TEMPORAL_WRAITH.get(),
            TemporalWraithRenderer::new
        );

        event.registerEntityRenderer(
            ModEntities.CLOCKWORK_SENTINEL.get(),
            ClockworkSentinelRenderer::new
        );

        event.registerEntityRenderer(
            ModEntities.TIME_KEEPER.get(),
            TimeKeeperRenderer::new
        );

        event.registerEntityRenderer(
            ModEntities.FLOQ.get(),
            FloqRenderer::new
        );

        event.registerEntityRenderer(
            ModEntities.EPOCH_HUSK.get(),
            EpochHuskRenderer::new
        );

        event.registerEntityRenderer(
            ModEntities.FORGOTTEN_MINUTE.get(),
            ForgottenMinuteRenderer::new
        );

        event.registerEntityRenderer(
            ModEntities.CHRONAL_LEECH.get(),
            ChronalLeechRenderer::new
        );

        event.registerEntityRenderer(
            ModEntities.MOMENT_CREEPER.get(),
            MomentCreeperRenderer::new
        );

        event.registerEntityRenderer(
            ModEntities.GLIDE_FISH.get(),
            GlideFishRenderer::new
        );

        event.registerEntityRenderer(
            ModEntities.TIMELINE_STRIDER.get(),
            TimelineStriderRenderer::new
        );

        event.registerEntityRenderer(
            ModEntities.HOURGLASS_GOLEM.get(),
            HourglassGolemRenderer::new
        );

        event.registerEntityRenderer(
            ModEntities.SECONDHAND_ARCHER.get(),
            SecondhandArcherRenderer::new
        );

        event.registerEntityRenderer(
            ModEntities.PARADOX_CRAWLER.get(),
            ParadoxCrawlerRenderer::new
        );

        event.registerEntityRenderer(
            ModEntities.CHRONO_TURTLE.get(),
            ChronoTurtleRenderer::new
        );

        event.registerEntityRenderer(
            ModEntities.TIMEBOUND_RABBIT.get(),
            TimeboundRabbitRenderer::new
        );

        event.registerEntityRenderer(
            ModEntities.PULSE_HOG.get(),
            PulseHogRenderer::new
        );

        event.registerEntityRenderer(
            ModEntities.SECONDWING_FOWL.get(),
            SecondwingFowlRenderer::new
        );

        // Register Ticking Sheep renderer
        event.registerEntityRenderer(
            ModEntities.TICKING_SHEEP.get(),
            TickingSheepRenderer::new
        );

        // Register Chrono Bovine renderer
        event.registerEntityRenderer(
            ModEntities.CHRONO_BOVINE.get(),
            ChronoBovineRenderer::new
        );

        // Register Temporal Caprid renderer
        event.registerEntityRenderer(
            ModEntities.TEMPORAL_CAPRID.get(),
            TemporalCapridRenderer::new
        );

        // Register Chrono Ursid renderer
        event.registerEntityRenderer(
            ModEntities.CHRONO_URSID.get(),
            ChronoUrsidRenderer::new
        );

        // Register ChronoDawn Boat with custom renderer
        event.registerEntityRenderer(
            ModEntities.CHRONO_DAWN_BOAT.get(),
            ChronoDawnBoatRenderer::new
        );

        // Register ChronoDawn Chest Boat with custom renderer
        event.registerEntityRenderer(
            ModEntities.CHRONO_DAWN_CHEST_BOAT.get(),
            ChronoDawnChestBoatRenderer::new
        );

        ChronoDawn.LOGGER.debug("Registered entity renderers for NeoForge");
    }

    /**
     * Register block color providers for blocks that need tinting.
     *
     * Time Wood, Dark Time Wood, and Ancient Time Wood leaves use a per-tree
     * palette (cell-hashed by position) supplied by {@link LeafColorProvider}.
     * Textures are grayscale; the tint is applied uniformly to each face.
     */
    @SubscribeEvent
    public static void onRegisterBlockColors(RegisterColorHandlersEvent.BlockTintSources event) {
        // Per-tree color variation for all 3 Time Wood leaf kinds.
        // Item tints for inventory icons are defined in items/<id>.json (1.21.4+).
        event.register(
            List.of(tint((state, world, pos, tintIndex) ->
                LeafColorProvider.colorAt(LeafColorProvider.LeafKind.TIME_WOOD, pos))),
            ModBlocks.TIME_WOOD_LEAVES.get()
        );
        event.register(
            List.of(tint((state, world, pos, tintIndex) ->
                LeafColorProvider.colorAt(LeafColorProvider.LeafKind.DARK_TIME_WOOD, pos))),
            ModBlocks.DARK_TIME_WOOD_LEAVES.get()
        );
        event.register(
            List.of(tint((state, world, pos, tintIndex) ->
                LeafColorProvider.colorAt(LeafColorProvider.LeafKind.ANCIENT_TIME_WOOD, pos))),
            ModBlocks.ANCIENT_TIME_WOOD_LEAVES.get()
        );

        // Register Chrono Melon Stem color (like vanilla melon/pumpkin stems)
        // Color transitions from green (young) to golden-amber (mature)
        event.register(
            List.of(tint((state, world, pos, tintIndex) -> {
                int age = state.getValue(net.minecraft.world.level.block.state.properties.BlockStateProperties.AGE_7);
                // Calculate color based on age (0-7)
                // Young (0): Green (0x5DBF41)
                // Mature (7): Golden-Amber (0xD4AF37)
                int r = (int) (93 + (212 - 93) * age / 7.0);  // 93 -> 212
                int g = (int) (191 + (175 - 191) * age / 7.0); // 191 -> 175
                int b = (int) (65 + (55 - 65) * age / 7.0);   // 65 -> 55
                return (r << 16) | (g << 8) | b;
            })),
            ModBlocks.CHRONO_MELON_STEM.get()
        );

        // Register Attached Chrono Melon Stem color (use mature color - golden-amber)
        event.register(
            List.of(tint((state, world, pos, tintIndex) -> 0xD4AF37)),
            ModBlocks.ATTACHED_CHRONO_MELON_STEM.get()
        );

        // Register Temporal Grass Block color (biome-dependent grass tint with edge blend)
        event.register(
            List.of(tint(TemporalGrassEdgeTint::provide)),
            ModBlocks.TEMPORAL_GRASS_BLOCK.get()
        );

        // Register Temporal Tall Grass + Temporal Fern colors (biome-weighted blend; see TemporalPlantColorProvider).
        event.register(
            List.of(tint((state, world, pos, tintIndex) ->
                TemporalPlantColorProvider.blockTint(world, pos, tintIndex))),
            ModBlocks.TEMPORAL_TALL_GRASS.get(),
            ModBlocks.TEMPORAL_FERN.get(),
            ModBlocks.TEMPORAL_GRASS.get()
        );

        event.register(
            List.of(tint((state, world, pos, tintIndex) ->
                CobwebColorProvider.blockTint(world, pos, tintIndex))),
            ModBlocks.CHRONO_COBWEB.get()
        );

        // Register Temporal Sand / Gravel sand-side gradient: at d=1 from a Temporal
        // Grass Block, pulls the baked sand/gravel color partway toward grass so the
        // boundary blends symmetrically with the grass-side gradient.
        event.register(
            List.of(tint(TemporalGrassEdgeTint::provideForSandGravel)),
            ModBlocks.TEMPORAL_SAND.get(),
            ModBlocks.TEMPORAL_GRAVEL.get()
        );

        ChronoDawn.LOGGER.debug("Registered block color handlers for NeoForge");
    }

    /**
     * Functional shim matching the pre-26.1.2 {@code BlockColor} shape
     * {@code (state, world, pos, tintIndex) -> int}, used by all our color
     * providers/helpers. 26.1.2 replaced the per-block-set {@code BlockColor}
     * callback with a {@link BlockTintSource} list registered per block
     * (index in the list = tint layer, no longer passed to the callback), so
     * this wraps the old-style lambda into one. Always called with
     * {@code tintIndex = 0} since every provider here is single-layer.
     */
    private interface StateWorldPosTintColor {
        int color(BlockState state, BlockAndTintGetter world, BlockPos pos, int tintIndex);
    }

    private static BlockTintSource tint(StateWorldPosTintColor fn) {
        return new BlockTintSource() {
            @Override
            public int color(BlockState state) {
                // Item/inventory rendering has no world context.
                // 26.1.2's tint compositing (net.minecraft.util.ARGB#multiply) multiplies
                // the alpha channel too, not just RGB. Our providers return plain
                // 0xRRGGBB (alpha byte 0), which zeroes the block's alpha and makes it
                // fully invisible - force full opacity since none of our tints are
                // meant to be translucent.
                return 0xFF000000 | fn.color(state, null, BlockPos.ZERO, 0);
            }

            @Override
            public int colorInWorld(BlockState state, BlockAndTintGetter world, BlockPos pos) {
                return 0xFF000000 | fn.color(state, world, pos, 0);
            }
        };
    }

    // Item color registration removed in 1.21.4
    // Item tints are now defined in item model definition JSON files
    // See: https://docs.neoforged.net/primer/docs/1.21.4/

    /**
     * Register particle providers for custom particles.
     *
     * 26.4: RegisterParticleProvidersEvent was removed. Providers are entries of a vanilla client registry,
     * and sprite-set providers must go through NeoForge's DependentDeferredRegister so that the sprite set
     * is bound. It is registered from the mod constructor because a DeferredRegister needs the mod bus.
     *
     * @param modEventBus The mod event bus
     */
    public static void registerParticleProviders(IEventBus modEventBus) {
        DependentDeferredRegister.ParticleProviders event =
            DependentDeferredRegister.createParticleProviders(ChronoDawn.MOD_ID);
        // Register ChronoDawn portal particle provider
        event.registerSpriteRegistration(
            particleType(ModParticles.CHRONO_DAWN_PORTAL),
            ChronoDawnPortalParticle.Provider::new
        );

        // Register Chrono Shield Echo particle provider (Time Echo visualization)
        event.registerSpriteRegistration(
            particleType(ModParticles.CHRONO_SHIELD_ECHO),
            ChronoShieldEchoParticle.Provider::new
        );

        // Register Time Torch flame particle providers (vanilla flame behavior, recolored sprites)
        event.registerSpriteRegistration(
            particleType(ModParticles.PURPLE_TIME_TORCH_FLAME),
            FlameParticle.Provider::new
        );
        event.registerSpriteRegistration(
            particleType(ModParticles.ORANGE_TIME_TORCH_FLAME),
            FlameParticle.Provider::new
        );
        event.registerSpriteRegistration(
            particleType(ModParticles.PINK_TIME_TORCH_FLAME),
            FlameParticle.Provider::new
        );

        // Register leaf particle providers (falling, rising, and night-only glowing petals)
        event.registerSpriteRegistration(
            particleType(ModParticles.TIME_WOOD_LEAF),
            sprites -> new TimeLeafParticle.Provider(sprites, TimeLeafParticle.Motion.FALLING)
        );
        event.registerSpriteRegistration(
            particleType(ModParticles.ANCIENT_TIME_WOOD_LEAF),
            sprites -> new TimeLeafParticle.Provider(sprites, TimeLeafParticle.Motion.RISING)
        );
        event.registerSpriteRegistration(
            particleType(ModParticles.DARK_TIME_WOOD_LEAF),
            sprites -> new TimeLeafParticle.Provider(sprites, TimeLeafParticle.Motion.FALLING)
        );
        event.registerSpriteRegistration(
            particleType(ModParticles.NIGHT_BLOSSOM_PETAL),
            sprites -> new TimeLeafParticle.Provider(sprites, TimeLeafParticle.Motion.GLOWING_FALLING)
        );

        event.register(modEventBus);
        ChronoDawn.LOGGER.debug("Registered particle providers for NeoForge");
    }

    private static <O extends ParticleOptions> DeferredHolder<ParticleType<?>, ParticleType<O>> particleType(
        RegistrySupplier<? extends ParticleType<O>> supplier
    ) {
        return DeferredHolder.create(Registries.PARTICLE_TYPE, supplier.getId());
    }

    /**
     * Register client extensions for fluids.
     * In NeoForge 1.21.2, FluidType.initializeClient() was removed and replaced with
     * RegisterClientExtensionsEvent for registering fluid client extensions.
     *
     * 26.1.2: IClientFluidTypeExtensions dropped getStillTexture()/getFlowingTexture()/
     * getOverlayTexture()/getTintColor() (fog/overlay-only now); still/flowing/overlay
     * textures + tint moved to a separate per-Fluid registration, see
     * {@link #onRegisterFluidModels(RegisterFluidModelsEvent)}.
     * 26.4: FluidType is gone, so the extensions (IClientFluidExtensions) are registered per Fluid.
     * Nothing here (fog color, screen overlay) needs customizing for a water lookalike, so the
     * default extensions are sufficient.
     *
     * @param event The client extensions registration event
     */
    @SubscribeEvent
    public static void onRegisterClientExtensions(RegisterClientExtensionsEvent event) {
        event.registerFluid(IClientFluidExtensions.DEFAULT, ModFluids.DECORATIVE_WATER.get(), ModFluids.DECORATIVE_WATER_FLOWING.get());

        ChronoDawn.LOGGER.debug("Registered fluid client extensions for NeoForge");
    }

    /**
     * Register the still/flowing/overlay textures and tint color for the Decorative
     * Water fluid (26.1.2: moved out of IClientFluidTypeExtensions into a dedicated
     * FluidModel registered per-Fluid, mirroring vanilla water's texture/tint).
     *
     * @param event The fluid model registration event
     */
    @SubscribeEvent
    public static void onRegisterFluidModels(RegisterFluidModelsEvent event) {
        var unbaked = new FluidModel.Unbaked(
            new Material(Identifier.withDefaultNamespace("block/water_still")),
            new Material(Identifier.withDefaultNamespace("block/water_flow")),
            new Material(Identifier.withDefaultNamespace("block/water_overlay")),
            state -> 0xFF3F76E4 // vanilla water tint
        );
        // 26.4: register(Supplier, Unbaked) takes the fluid first
        event.register(ModFluids.DECORATIVE_WATER, unbaked);
        event.register(ModFluids.DECORATIVE_WATER_FLOWING, unbaked);

        ChronoDawn.LOGGER.debug("Registered fluid models for NeoForge");
    }

    /**
     * Legacy method - now replaced by event-based registration.
     * Kept for compatibility with existing code structure.
     */
    private static void registerBlockColors() {
        // Note: Block color registration is now handled by RegisterColorHandlersEvent
    }

    /**
     * Register item properties for dynamic item rendering.
     *
     * Time Compass uses the "angle" property to rotate the needle
     * based on the target structure's position.
     *
     * Note: ItemProperties was removed in 1.21.4. Time Compass angle
     * The Time Compass needle is defined by items/time_compass.json and the
     * lodestone tracker component that TimeCompassItem keeps in sync.
     */
    private static void registerItemProperties() {
        // ItemProperties API removed in 1.21.4. The Time Compass needle comes from
        // items/time_compass.json (Client Items), so nothing to register here.
    }

    /**
     * Calculate the compass needle angle towards a target position.
     * Returns a value between 0.0 and 1.0, where 0.0 is north.
     *
     * @param entity Entity holding the compass
     * @param targetPos Target block position
     * @return Compass angle (0.0 to 1.0)
     */
    private static float calculateCompassAngle(Entity entity, BlockPos targetPos) {
        // Get entity position
        Vec3 entityPos = entity.position();

        // Calculate direction vector to target
        double dx = targetPos.getX() + 0.5 - entityPos.x;
        double dz = targetPos.getZ() + 0.5 - entityPos.z;

        // Calculate angle in radians
        double angleRadians = Math.atan2(dz, dx);

        // Get entity's yaw (body rotation)
        float yaw = entity.getYRot();

        // Convert to compass angle (0.0 = north, clockwise)
        // atan2 returns angle from east axis, so we need to adjust
        double compassAngle = (angleRadians - Math.toRadians(yaw) + Math.PI) / (Math.PI * 2.0);

        // Normalize to 0.0-1.0 range
        return (float) Mth.positiveModulo(compassAngle, 1.0);
    }

    /**
     * Register Chronicle Data resource reload listener.
     * Loads guidebook data from JSON files when resources are loaded/reloaded.
     * In NeoForge 21.5+, RegisterClientReloadListenersEvent was renamed to AddClientReloadListenersEvent.
     *
     * @param event The reload listeners registration event
     */
    @SubscribeEvent
    public static void onAddClientReloadListeners(AddClientReloadListenersEvent event) {
        event.addListener(
            Identifier.fromNamespaceAndPath(ChronoDawn.MOD_ID, "chronicle_data"),
            new net.minecraft.server.packs.resources.SimplePreparableReloadListener<Void>() {
                @Override
                protected Void prepare(net.minecraft.server.packs.resources.ResourceManager resourceManager, net.minecraft.util.profiling.ProfilerFiller profiler) {
                    return null;
                }

                @Override
                protected void apply(Void object, net.minecraft.server.packs.resources.ResourceManager resourceManager, net.minecraft.util.profiling.ProfilerFiller profiler) {
                    ChronicleData.getInstance().load(resourceManager);
                    ChronoDawn.LOGGER.debug("Chronicle data loaded/reloaded");
                }
            }
        );
    }

    /**
     * Event subscriber for FORGE bus events (game events, not mod events).
     * Handles runtime client events like tick events and player interactions.
     */
    @EventBusSubscriber(modid = ChronoDawn.MOD_ID, value = Dist.CLIENT)
    public static class ForgeEventHandlers {
        /**
         * Handle client tick events for portal effects.
         * Called every client tick after all other tick logic completes.
         *
         * @param event The client tick end event
         */
        @SubscribeEvent
        public static void onClientTickEnd(ClientTickEvent.Post event) {
            DevShutdownWorkaround.register();
            // Call portal effect handler (version-specific path)
            VersionSpecificClientHelper.onClientTick();
        }

        /**
         * Handle Chronicle Book item usage.
         * Opens Chronicle GUI when player right-clicks with Chronicle Book.
         *
         * @param event The right-click item event
         */
        @SubscribeEvent
        public static void onRightClickItem(PlayerInteractEvent.RightClickItem event) {
            var stack = event.getItemStack();
            if (stack.getItem() instanceof ChronicleBookItem) {
                if (event.getLevel().isClientSide()) {
                    // 26.2: Minecraft#setScreen(Screen) renamed to setScreenAndShow(Screen).
                    net.minecraft.client.Minecraft.getInstance().setScreenAndShow(new ChronicleScreen());
                }
                event.setCancellationResult(net.minecraft.world.InteractionResult.SUCCESS);
                event.setCanceled(true);
            }
        }
    }
}
