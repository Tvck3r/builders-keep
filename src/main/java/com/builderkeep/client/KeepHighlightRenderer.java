package com.builderkeep.client;

import com.builderkeep.BuilderKeep;
import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.blaze3d.vertex.VertexFormat;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.LevelRenderer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.RenderLevelStageEvent;

import java.util.List;
import java.util.OptionalDouble;

/**
 * Outlines kept blocks, through walls, while the local player holds the wand.
 */
@EventBusSubscriber(modid = BuilderKeep.MODID, value = Dist.CLIENT)
public final class KeepHighlightRenderer
{
    private static final float RED = 0.25F, GREEN = 1.0F, BLUE = 0.45F, ALPHA = 1.0F;

    /** Latest kept positions sent by the server; only refreshed while the wand is held. */
    private static List<BlockPos> positions = List.of();

    private KeepHighlightRenderer()
    {
    }

    public static void update(final List<BlockPos> newPositions)
    {
        positions = newPositions;
    }

    @SubscribeEvent
    public static void onRenderLevel(final RenderLevelStageEvent event)
    {
        if (event.getStage() != RenderLevelStageEvent.Stage.AFTER_PARTICLES || positions.isEmpty())
        {
            return;
        }
        final Player player = Minecraft.getInstance().player;
        if (player == null || !BuilderKeep.isHoldingWand(player))
        {
            return;
        }

        final Vec3 camera = event.getCamera().getPosition();
        final PoseStack pose = event.getPoseStack();
        final MultiBufferSource.BufferSource buffers = Minecraft.getInstance().renderBuffers().bufferSource();
        final VertexConsumer lines = buffers.getBuffer(OutlineType.SEE_THROUGH);

        pose.pushPose();
        pose.translate(-camera.x, -camera.y, -camera.z);
        for (final BlockPos pos : positions)
        {
            LevelRenderer.renderLineBox(pose, lines, new AABB(pos).inflate(0.003), RED, GREEN, BLUE, ALPHA);
        }
        pose.popPose();
        buffers.endBatch(OutlineType.SEE_THROUGH);
    }

    /** Vanilla's line render type, but thicker and drawn without depth testing so it shows through blocks. */
    private abstract static class OutlineType extends RenderType
    {
        private static final RenderType SEE_THROUGH = create(BuilderKeep.MODID + "_outline",
          DefaultVertexFormat.POSITION_COLOR_NORMAL, VertexFormat.Mode.LINES, 1536,
          CompositeState.builder()
            .setShaderState(RENDERTYPE_LINES_SHADER)
            .setLineState(new LineStateShard(OptionalDouble.of(3.0)))
            .setLayeringState(VIEW_OFFSET_Z_LAYERING)
            .setTransparencyState(TRANSLUCENT_TRANSPARENCY)
            .setOutputState(ITEM_ENTITY_TARGET)
            .setWriteMaskState(COLOR_WRITE)
            .setCullState(NO_CULL)
            .setDepthTestState(NO_DEPTH_TEST)
            .createCompositeState(false));

        private OutlineType(final String name, final VertexFormat format, final VertexFormat.Mode mode, final int bufferSize,
          final boolean affectsCrumbling, final boolean sortOnUpload, final Runnable setup, final Runnable clear)
        {
            super(name, format, mode, bufferSize, affectsCrumbling, sortOnUpload, setup, clear);
        }
    }
}
