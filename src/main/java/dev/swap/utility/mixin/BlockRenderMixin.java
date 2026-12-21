package dev.swap.utility.mixin;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import dev.swap.utility.SwapUtilityClient;
import dev.swap.utility.XRayBlocks;
import net.minecraft.client.renderer.block.BlockRenderDispatcher;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.BlockAndTintGetter;
import net.minecraft.world.level.block.state.BlockState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

// Не проверено на реальном JAR 26.3: имя/сигнатура метода требуют сверки с маппингами 26.3.
@Mixin(BlockRenderDispatcher.class)
public abstract class BlockRenderMixin {
    @Inject(method = "renderBatched", at = @At("HEAD"), cancellable = true, require = 0)
    private void swaputility$filterXray(
        BlockState state,
        BlockPos pos,
        BlockAndTintGetter level,
        PoseStack poseStack,
        VertexConsumer consumer,
        boolean checkSides,
        CallbackInfo ci
    ) {
        if (SwapUtilityClient.xrayEnabled && !XRayBlocks.isTarget(state.getBlock())) {
            ci.cancel();
        }
    }
}
