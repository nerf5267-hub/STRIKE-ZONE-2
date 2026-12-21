package dev.swap.utility.mixin;

import com.mojang.blaze3d.textures.GpuTexture;
import dev.swap.utility.SwapUtilityClient;
import net.minecraft.client.renderer.LightTexture;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyVariable;

// Не проверено на реальном JAR 26.3: имя/сигнатура метода требуют сверки с маппингами 26.3.
@Mixin(LightTexture.class)
public abstract class LightmapMixin {
    @ModifyVariable(method = "updateLightTexture", at = @At("STORE"), ordinal = 0, require = 0)
    private float swaputility$fullBrightGamma(float value) {
        return SwapUtilityClient.fullBrightEnabled ? 1.0f : value;
    }
}
