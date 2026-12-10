package com.chronodawn.client.renderer;

import com.chronodawn.entities.misc.TemporalEchoDecoyEntity;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.Minecraft;
import net.minecraft.client.model.PlayerModel;
import net.minecraft.client.model.geom.ModelLayers;
import net.minecraft.client.multiplayer.ClientPacketListener;
import net.minecraft.client.multiplayer.PlayerInfo;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.LivingEntityRenderer;
import net.minecraft.client.resources.DefaultPlayerSkin;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;

/**
 * Draws the Temporal Echo decoy as a translucent copy of the player who left it.
 *
 * <p>The skin comes from the connected player whose name the decoy carries, falling back to
 * the default skin when that player is not known. Armor and held items are not drawn.
 */
public class TemporalEchoDecoyRenderer
    extends LivingEntityRenderer<TemporalEchoDecoyEntity, TemporalEchoDecoyRenderer.GhostModel> {

    private static final float MAX_ALPHA = 0.55f;

    private final GhostModel wideModel;
    private final GhostModel slimModel;

    public TemporalEchoDecoyRenderer(EntityRendererProvider.Context context) {
        super(context, new GhostModel(context.bakeLayer(ModelLayers.PLAYER), false), 0.0f);
        this.wideModel = this.model;
        this.slimModel = new GhostModel(context.bakeLayer(ModelLayers.PLAYER_SLIM), true);
    }

    @Override
    public void render(TemporalEchoDecoyEntity entity, float yaw, float partialTick, PoseStack poseStack,
                       net.minecraft.client.renderer.MultiBufferSource buffer, int packedLight) {
        // Fade out over the last second of the decoy's lifetime.
        float remaining = TemporalEchoDecoyEntity.LIFETIME_TICKS - (entity.tickCount + partialTick);
        float fade = Mth.clamp(remaining / 20.0f, 0.0f, 1.0f);
        GhostModel selected = isSlim(entity) ? this.slimModel : this.wideModel;
        selected.alpha = MAX_ALPHA * fade;
        this.model = selected;
        super.render(entity, yaw, partialTick, poseStack, buffer, packedLight);
    }

    @Override
    public ResourceLocation getTextureLocation(TemporalEchoDecoyEntity entity) {
        return skin(entity);
    }

    @Override
    protected RenderType getRenderType(TemporalEchoDecoyEntity entity, boolean bodyVisible, boolean translucent,
                                       boolean glowing) {
        return RenderType.entityTranslucent(this.getTextureLocation(entity));
    }

    @Override
    protected boolean shouldShowName(TemporalEchoDecoyEntity entity) {
        return false;
    }

    private static PlayerInfo info(TemporalEchoDecoyEntity entity) {
        String name = entity.getAfterimageName();
        ClientPacketListener connection = Minecraft.getInstance().getConnection();
        return name != null && connection != null ? connection.getPlayerInfo(name) : null;
    }

    private static boolean isSlim(TemporalEchoDecoyEntity entity) {
        PlayerInfo info = info(entity);
        String model = info != null ? info.getModelName() : DefaultPlayerSkin.getSkinModelName(entity.getUUID());
        return "slim".equals(model);
    }

    private static ResourceLocation skin(TemporalEchoDecoyEntity entity) {
        PlayerInfo info = info(entity);
        return info != null ? info.getSkinLocation() : DefaultPlayerSkin.getDefaultSkin(entity.getUUID());
    }

    /** Player model whose every part is drawn with a mutable alpha. */
    public static class GhostModel extends PlayerModel<TemporalEchoDecoyEntity> {
        float alpha = MAX_ALPHA;

        public GhostModel(net.minecraft.client.model.geom.ModelPart root, boolean slim) {
            super(root, slim);
        }

        @Override
        public void renderToBuffer(PoseStack poseStack, VertexConsumer buffer, int packedLight, int packedOverlay,
                                   float red, float green, float blue, float alpha) {
            super.renderToBuffer(poseStack, buffer, packedLight, packedOverlay, red, green, blue, this.alpha);
        }
    }
}
