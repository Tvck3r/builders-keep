package com.builderkeep;

import it.unimi.dsi.fastutil.longs.LongOpenHashSet;
import it.unimi.dsi.fastutil.longs.LongSet;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.saveddata.SavedData;

import java.util.List;

/**
 * The kept block positions of one dimension, saved with the world (data/builderkeep.dat).
 */
public class KeepData extends SavedData
{
    private static final String FILE = BuilderKeep.MODID;
    private static final String TAG_POSITIONS = "positions";

    private final LongSet positions = new LongOpenHashSet();

    public static KeepData get(final ServerLevel level)
    {
        return level.getDataStorage().computeIfAbsent(new Factory<>(KeepData::new, KeepData::load, null), FILE);
    }

    /**
     * Whether the builder must leave the block at this position alone. A kept position that has
     * turned to air (moved by a piston, blown up...) is released instead.
     */
    public static boolean isKept(final Level level, final BlockPos pos)
    {
        if (!(level instanceof ServerLevel serverLevel))
        {
            return false;
        }
        final KeepData data = get(serverLevel);
        if (!data.positions.contains(pos.asLong()))
        {
            return false;
        }
        if (level.getBlockState(pos).isAir())
        {
            data.remove(pos);
            return false;
        }
        return true;
    }

    /** @return true if the position is now kept, false if it was released. */
    public boolean toggle(final BlockPos pos)
    {
        final boolean kept = positions.add(pos.asLong()) || !positions.remove(pos.asLong());
        setDirty();
        return kept;
    }

    public void remove(final BlockPos pos)
    {
        if (positions.remove(pos.asLong()))
        {
            setDirty();
        }
    }

    public List<BlockPos> positions()
    {
        return positions.longStream().mapToObj(BlockPos::of).toList();
    }

    private static KeepData load(final CompoundTag tag, final HolderLookup.Provider registries)
    {
        final KeepData data = new KeepData();
        for (final long pos : tag.getLongArray(TAG_POSITIONS))
        {
            data.positions.add(pos);
        }
        return data;
    }

    @Override
    public CompoundTag save(final CompoundTag tag, final HolderLookup.Provider registries)
    {
        tag.putLongArray(TAG_POSITIONS, positions.toLongArray());
        return tag;
    }
}
