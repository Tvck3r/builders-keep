package com.builderkeep;

import com.mojang.logging.LogUtils;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.CreativeModeTabs;
import net.minecraft.world.item.Item;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.common.Mod;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.BuildCreativeModeTabContentsEvent;
import net.neoforged.neoforge.event.level.BlockEvent;
import net.neoforged.neoforge.event.server.ServerStartedEvent;
import net.neoforged.neoforge.event.tick.PlayerTickEvent;
import net.neoforged.neoforge.network.PacketDistributor;
import net.neoforged.neoforge.network.event.RegisterPayloadHandlersEvent;
import net.neoforged.neoforge.registries.DeferredItem;
import net.neoforged.neoforge.registries.DeferredRegister;
import org.slf4j.Logger;

import java.util.List;

@Mod(BuilderKeep.MODID)
public class BuilderKeep
{
    public static final String MODID = "builderkeep";
    private static final Logger LOGGER = LogUtils.getLogger();

    private static final DeferredRegister.Items ITEMS = DeferredRegister.createItems(MODID);
    public static final DeferredItem<KeepWandItem> KEEP_WAND =
      ITEMS.registerItem("keep_wand", KeepWandItem::new, new Item.Properties().stacksTo(1));

    /** How far (blocks) kept positions are outlined around a player holding the wand. */
    private static final int HIGHLIGHT_RANGE = 32;

    public BuilderKeep(final IEventBus modBus)
    {
        ITEMS.register(modBus);
        modBus.addListener(BuilderKeep::addToCreativeTab);
        modBus.addListener(BuilderKeep::registerPayloads);
        NeoForge.EVENT_BUS.addListener(BuilderKeep::onBlockBroken);
        NeoForge.EVENT_BUS.addListener(BuilderKeep::onPlayerTick);
        NeoForge.EVENT_BUS.addListener(BuilderKeep::onServerStarted);
    }

    private static void addToCreativeTab(final BuildCreativeModeTabContentsEvent event)
    {
        if (event.getTabKey() == CreativeModeTabs.TOOLS_AND_UTILITIES)
        {
            event.accept(KEEP_WAND);
        }
    }

    /** Optional, so a client without the mod can still join a server that has it. */
    private static void registerPayloads(final RegisterPayloadHandlersEvent event)
    {
        event.registrar("1").optional().playToClient(KeptPositionsPayload.TYPE, KeptPositionsPayload.STREAM_CODEC,
          (payload, context) -> com.builderkeep.client.KeepHighlightRenderer.update(payload.positions()));
    }

    public static boolean isHoldingWand(final Player player)
    {
        return player.getMainHandItem().is(KEEP_WAND.get()) || player.getOffhandItem().is(KEEP_WAND.get());
    }

    /** Send the kept positions around this player to their client, for the outline. */
    public static void syncHighlights(final ServerPlayer player)
    {
        final BlockPos center = player.blockPosition();
        final List<BlockPos> near = KeepData.get(player.serverLevel()).positions().stream()
          .filter(pos -> pos.closerThan(center, HIGHLIGHT_RANGE))
          .toList();
        PacketDistributor.sendToPlayer(player, new KeptPositionsPayload(near));
    }

    /** A player breaking a kept block releases it, so a later build can use that spot again. */
    private static void onBlockBroken(final BlockEvent.BreakEvent event)
    {
        if (event.getLevel() instanceof ServerLevel level)
        {
            KeepData.get(level).remove(event.getPos());
        }
    }

    /** Twice a second, refresh the outline for a player holding the wand. */
    private static void onPlayerTick(final PlayerTickEvent.Post event)
    {
        if (event.getEntity() instanceof ServerPlayer player && player.tickCount % 10 == 0 && isHoldingWand(player))
        {
            syncHighlights(player);
        }
    }

    /** Fail loudly if MineColonies changed and the builder hook no longer applies. */
    private static void onServerStarted(final ServerStartedEvent event)
    {
        try
        {
            final Class<?> ai = Class.forName("com.minecolonies.core.entity.ai.workers.AbstractEntityAIStructure");
            if (KeepAware.class.isAssignableFrom(ai))
            {
                LOGGER.info("Builder's Keep: builder hook active");
            }
            else
            {
                LOGGER.error("Builder's Keep: builder hook NOT applied; kept blocks will not be protected");
            }
        }
        catch (final ClassNotFoundException e)
        {
            LOGGER.error("Builder's Keep: MineColonies builder AI not found", e);
        }
    }
}
