package com.builderkeep.mixin;

import com.builderkeep.KeepAware;
import com.builderkeep.KeepData;
import com.ldtteam.structurize.placement.structure.IStructureHandler;
import com.ldtteam.structurize.util.BlueprintPositionInfo;
import com.minecolonies.core.entity.ai.workers.AbstractEntityAIStructure;
import net.minecraft.core.BlockPos;
import net.neoforged.neoforge.common.util.TriPredicate;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * Every phase of a MineColonies build (resource requests, clearing, upgrade removal, placing, decorating)
 * skips a position when DONT_TOUCH_PREDICATE, skipClearing or skipRemoval says so. Make all three
 * also skip kept positions, so the builder treats them like the blueprint's own substitution blocks.
 */
@Mixin(value = AbstractEntityAIStructure.class, remap = false)
public abstract class AbstractEntityAIStructureMixin implements KeepAware
{
    @Shadow
    protected TriPredicate<BlueprintPositionInfo, BlockPos, IStructureHandler> DONT_TOUCH_PREDICATE;

    @Inject(method = "<init>", at = @At("RETURN"))
    private void builderkeep$keepInDontTouch(final CallbackInfo ci)
    {
        DONT_TOUCH_PREDICATE = DONT_TOUCH_PREDICATE.or((info, pos, handler) -> KeepData.isKept(handler.getWorld(), pos));
    }

    @Inject(method = "skipClearing", at = @At("HEAD"), cancellable = true)
    private void builderkeep$keepOnClear(
      final BlueprintPositionInfo info, final BlockPos pos, final IStructureHandler handler, final CallbackInfoReturnable<Boolean> cir)
    {
        if (KeepData.isKept(handler.getWorld(), pos))
        {
            cir.setReturnValue(true);
        }
    }

    @Inject(method = "skipRemoval", at = @At("HEAD"), cancellable = true)
    private void builderkeep$keepOnRemoval(
      final BlueprintPositionInfo info, final BlockPos pos, final IStructureHandler handler, final CallbackInfoReturnable<Boolean> cir)
    {
        if (KeepData.isKept(handler.getWorld(), pos))
        {
            cir.setReturnValue(true);
        }
    }
}
