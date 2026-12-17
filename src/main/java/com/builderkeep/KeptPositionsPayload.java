package com.builderkeep;

import io.netty.buffer.ByteBuf;
import net.minecraft.core.BlockPos;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;

import java.util.List;

/**
 * Server to client: the kept positions near a player holding the wand, for the outline renderer.
 */
public record KeptPositionsPayload(List<BlockPos> positions) implements CustomPacketPayload
{
    public static final Type<KeptPositionsPayload> TYPE =
      new Type<>(ResourceLocation.fromNamespaceAndPath(BuilderKeep.MODID, "kept_positions"));

    public static final StreamCodec<ByteBuf, KeptPositionsPayload> STREAM_CODEC =
      BlockPos.STREAM_CODEC.apply(ByteBufCodecs.list()).map(KeptPositionsPayload::new, KeptPositionsPayload::positions);

    @Override
    public Type<KeptPositionsPayload> type()
    {
        return TYPE;
    }
}
