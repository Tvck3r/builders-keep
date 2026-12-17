package com.builderkeep;

import com.minecolonies.api.colony.IColony;
import com.minecolonies.api.colony.IColonyManager;
import com.minecolonies.api.colony.permissions.Action;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.context.UseOnContext;

/**
 * Right-click a block to keep it (builders won't remove or replace it); right-click again to release it.
 * Inside a colony this needs that colony's "manage huts" permission (officers and the owner by default).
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
            final IColony colony = IColonyManager.getInstance().getColonyByPosFromWorld(level, context.getClickedPos());
            if (colony != null && !colony.getPermissions().hasPermission(player, Action.MANAGE_HUTS))
            {
                player.displayClientMessage(Component.translatable("message.builderkeep.no_permission", colony.getName()), true);
                return InteractionResult.FAIL;
            }
            final boolean kept = KeepData.get(level).toggle(context.getClickedPos());
            final Component block = level.getBlockState(context.getClickedPos()).getBlock().getName();
            player.displayClientMessage(
              Component.translatable(kept ? "message.builderkeep.kept" : "message.builderkeep.released", block), true);
            BuilderKeep.syncHighlights(player);
        }
        return InteractionResult.sidedSuccess(context.getLevel().isClientSide);
    }
}
