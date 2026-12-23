package com.sandevistanmod.mixin;

import com.sandevistanmod.logic.HackSignal;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.block.RedstoneTorchBlock;
import net.minecraft.world.level.block.state.BlockState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(RedstoneTorchBlock.class)
public abstract class RedstoneTorchBlockMixin {
    /** A tocha hackeada nao se recalcula (nao volta sozinha ao estado normal) enquanto o hack durar. */
    @Inject(method = "tick", at = @At("HEAD"), cancellable = true, require = 0)
    private void sandevistan$hold(BlockState state, ServerLevel level, BlockPos pos, RandomSource random, CallbackInfo ci) {
        if (HackSignal.forced(level, pos) >= 0) ci.cancel();
    }
}
