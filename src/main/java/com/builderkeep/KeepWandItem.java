package com.builderkeep;

import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.context.UseOnContext;

/**
 * Right-click a block to keep it (builders won't remove or replace it); right-click again to release it.
 */
public class KeepWandItem extends Item
{
    public KeepWandItem(final Properties properties)
    {
        super(properties);
    }

    @Override
    public InteractionResult useOn(final UseOnContext context)
    {
        if (context.getLevel() instanceof ServerLevel level && context.getPlayer() instanceof ServerPlayer player)
        {
            final boolean kept = KeepData.get(level).toggle(context.getClickedPos());
            final Component block = level.getBlockState(context.getClickedPos()).getBlock().getName();
            player.displayClientMessage(
              Component.translatable(kept ? "message.builderkeep.kept" : "message.builderkeep.released", block), true);
            BuilderKeep.syncHighlights(player);
        }
        return InteractionResult.sidedSuccess(context.getLevel().isClientSide);
    }
}
