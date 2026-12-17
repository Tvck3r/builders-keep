package com.builderkeep;

import com.mojang.logging.LogUtils;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.CreativeModeTabs;
import net.minecraft.world.item.Item;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.common.Mod;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.BuildCreativeModeTabContentsEvent;
import net.neoforged.neoforge.event.level.BlockEvent;
import net.neoforged.neoforge.event.server.ServerStartedEvent;
import net.neoforged.neoforge.event.tick.PlayerTickEvent;
import net.neoforged.neoforge.registries.DeferredItem;
import net.neoforged.neoforge.registries.DeferredRegister;
import org.slf4j.Logger;

@Mod(BuilderKeep.MODID)
public class BuilderKeep
{
    public static final String MODID = "builderkeep";
    private static final Logger LOGGER = LogUtils.getLogger();

    private static final DeferredRegister.Items ITEMS = DeferredRegister.createItems(MODID);
    public static final DeferredItem<KeepWandItem> KEEP_WAND =
      ITEMS.registerItem("keep_wand", KeepWandItem::new, new Item.Properties().stacksTo(1));

    /** How far (blocks) kept positions are highlighted around a player holding the wand. */
    private static final int HIGHLIGHT_RANGE = 24;

    public BuilderKeep(final IEventBus modBus)
    {
        ITEMS.register(modBus);
        modBus.addListener(BuilderKeep::addToCreativeTab);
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

    /** A player breaking a kept block releases it, so a later build can use that spot again. */
    private static void onBlockBroken(final BlockEvent.BreakEvent event)
    {
        if (event.getLevel() instanceof ServerLevel level)
        {
            KeepData.get(level).remove(event.getPos());
        }
    }

    /** Once a second, mark kept blocks near a player holding the wand (server-side particles, no client code). */
    private static void onPlayerTick(final PlayerTickEvent.Post event)
    {
        if (!(event.getEntity() instanceof ServerPlayer player) || player.tickCount % 20 != 0)
        {
            return;
        }
        if (!player.getMainHandItem().is(KEEP_WAND.get()) && !player.getOffhandItem().is(KEEP_WAND.get()))
        {
            return;
        }

        final ServerLevel level = player.serverLevel();
        final BlockPos center = player.blockPosition();
        for (final BlockPos pos : KeepData.get(level).positions())
        {
            if (pos.closerThan(center, HIGHLIGHT_RANGE))
            {
                level.sendParticles(player, ParticleTypes.HAPPY_VILLAGER, true,
                  pos.getX() + 0.5, pos.getY() + 1.1, pos.getZ() + 0.5, 3, 0.3, 0.1, 0.3, 0);
            }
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
