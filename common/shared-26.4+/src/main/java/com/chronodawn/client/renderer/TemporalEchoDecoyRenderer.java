package com.chronodawn.client.renderer;

import com.chronodawn.entities.misc.TemporalEchoDecoyEntity;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.Minecraft;
import net.minecraft.client.model.EntityModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.player.PlayerModel;
import net.minecraft.client.model.geom.ModelLayers;
import net.minecraft.client.multiplayer.ClientPacketListener;
import net.minecraft.client.multiplayer.PlayerInfo;
import net.minecraft.client.renderer.rendertype.RenderType;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.LivingEntityRenderer;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.state.AvatarRenderState;
import net.minecraft.client.renderer.entity.state.LivingEntityRenderState;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.client.resources.DefaultPlayerSkin;
import net.minecraft.resources.Identifier;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.player.PlayerModelType;
import net.minecraft.world.entity.player.PlayerSkin;

/**
 * Draws the Temporal Echo decoy as a translucent copy of the player who left it.
 *
 * <p>The skin comes from the connected player whose name the decoy carries, falling back to
 * the default skin when that player is not known. Armor and held items are not drawn.
 */
public class TemporalEchoDecoyRenderer
    extends LivingEntityRenderer<TemporalEchoDecoyEntity, TemporalEchoDecoyRenderer.DecoyRenderState,
        TemporalEchoDecoyRenderer.GhostModel> {

    private static final float MAX_ALPHA = 0.55f;

    private final GhostModel wideModel;
    private final GhostModel slimModel;

    public TemporalEchoDecoyRenderer(EntityRendererProvider.Context context) {
        super(context, new GhostModel(context.bakeLayer(ModelLayers.PLAYER), false), 0.0f);
        this.wideModel = this.model;
        this.slimModel = new GhostModel(context.bakeLayer(ModelLayers.PLAYER_SLIM), true);
    }

    @Override
    public DecoyRenderState createRenderState() {
        return new DecoyRenderState();
    }

    @Override
    public void extractRenderState(TemporalEchoDecoyEntity entity, DecoyRenderState state, float partialTick) {
        super.extractRenderState(entity, state, partialTick);
        // Fade out over the last second of the decoy's lifetime.
        float remaining = TemporalEchoDecoyEntity.LIFETIME_TICKS - (entity.tickCount + partialTick);
        state.alpha = MAX_ALPHA * Math.clamp(remaining / 20.0f, 0.0f, 1.0f);
        state.skin = skin(entity);
    }

    @Override
    public void submit(DecoyRenderState state, PoseStack poseStack, SubmitNodeCollector collector,
                       CameraRenderState camera) {
        GhostModel selected = state.skin.model() == PlayerModelType.SLIM ? this.slimModel : this.wideModel;
        this.model = selected;
        super.submit(state, poseStack, collector, camera);
    }

    @Override
    public Identifier getTextureLocation(DecoyRenderState state) {
        return state.skin.body().texturePath();
    }

    @Override
    protected RenderType getRenderType(DecoyRenderState state, boolean bodyVisible, boolean translucent,
                                       boolean glowing) {
        return RenderTypes.entityTranslucent(this.getTextureLocation(state));
    }

    // Alpha goes through the model tint, because Model.renderToBuffer is final in this version.
    @Override
    protected int getModelTint(DecoyRenderState state) {
        return (Math.clamp((int) (state.alpha * 255.0f), 0, 255) << 24) | 0xFFFFFF;
    }

    @Override
    protected boolean shouldShowName(TemporalEchoDecoyEntity entity, double distanceToCameraSq) {
        return false;
    }

    private static PlayerSkin skin(TemporalEchoDecoyEntity entity) {
        String name = entity.getAfterimageName();
        ClientPacketListener connection = Minecraft.getInstance().getConnection();
        PlayerInfo info = name != null && connection != null ? connection.getPlayerInfo(name) : null;
        return info != null ? info.getSkin() : DefaultPlayerSkin.get(entity.getUUID());
    }

    /**
     * Deliberately not an {@link AvatarRenderState}: the entity render dispatcher picks the vanilla
     * player renderer for any state of that type, which would draw the decoy opaque and skip the fade.
     */
    public static class DecoyRenderState extends LivingEntityRenderState {
        public float alpha = MAX_ALPHA;
        public PlayerSkin skin;
    }

    /** Reuses {@link PlayerModel}'s pose logic by feeding it a private {@link AvatarRenderState}. */
    public static class GhostModel extends EntityModel<DecoyRenderState> {
        private final PlayerModel delegate;
        private final AvatarRenderState avatar = new AvatarRenderState();

        public GhostModel(ModelPart root, boolean slim) {
            super(root);
            this.delegate = new PlayerModel(root, slim);
            this.avatar.showHat = true;
            this.avatar.showJacket = true;
            this.avatar.showLeftPants = true;
            this.avatar.showRightPants = true;
            this.avatar.showLeftSleeve = true;
            this.avatar.showRightSleeve = true;
        }

        @Override
        public void setupAnim(DecoyRenderState state) {
            super.setupAnim(state);
            avatar.ageInTicks = state.ageInTicks;
            avatar.bodyRot = state.bodyRot;
            avatar.yRot = state.yRot;
            avatar.xRot = state.xRot;
            avatar.walkAnimationPos = state.walkAnimationPos;
            avatar.walkAnimationSpeed = state.walkAnimationSpeed;
            avatar.pose = state.pose;
            avatar.isBaby = state.isBaby;
            delegate.setupAnim(avatar);
        }
    }
}
