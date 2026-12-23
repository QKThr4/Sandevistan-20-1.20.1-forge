package com.sandevistanmod.mixin;

import com.sandevistanmod.logic.HackSignal;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.RedStoneWireBlock;
import net.minecraft.world.level.block.state.BlockState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(RedStoneWireBlock.class)
public abstract class RedStoneWireBlockMixin {
    /** O po de redstone hackeado nao recalcula a propria forca (ligado nao volta a ligar, desligado nao volta a desligar) enquanto o hack durar. */
    @Inject(method = "neighborChanged", at = @At("HEAD"), cancellable = true, require = 0)
    private void sandevistan$hold(BlockState state, Level level, BlockPos pos, Block block, BlockPos fromPos, boolean moving, CallbackInfo ci) {
        if (HackSignal.forced(level, pos) >= 0) ci.cancel();
    }
}
