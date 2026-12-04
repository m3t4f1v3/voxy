package me.cortex.voxy.client.mixin.minecraft;

import me.cortex.voxy.client.config.VoxyConfig;
import me.cortex.voxy.client.core.IGetVoxyRenderSystem;

import net.minecraft.client.Camera;
import net.minecraft.client.renderer.FogRenderer;
import net.minecraft.client.renderer.FogRenderer.FogMode;

import net.minecraft.world.level.material.FogType;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import com.mojang.blaze3d.systems.RenderSystem;

@Mixin(value = FogRenderer.class, remap = true)
public class MixinFogRenderer {
    @Inject(
        method = "setupFog(Lnet/minecraft/client/Camera;Lnet/minecraft/client/renderer/FogRenderer$FogMode;FZF)V",
        at = @At("TAIL")
    )
    private static void voxy$overrideFog(
        Camera camera,
        FogMode fogMode,
        float viewDistance,
        boolean thickFog,
        float tickDelta,
        CallbackInfo ci
    ) {
        var vrs = IGetVoxyRenderSystem.getNullable();
        if (vrs == null) return;

        if (RenderSystem.getShaderFogEnd() < 10.0f) return;

        // Adjust sky fog so it always looks smooth and doesn't change with render distance
        if (fogMode == FogMode.FOG_SKY) {
            RenderSystem.setShaderFogStart(0);
            RenderSystem.setShaderFogEnd(VoxyConfig.CONFIG.skyFogDistance);
        }

        if (fogMode == FogMode.FOG_TERRAIN) {
            // Do NOT override unique fog (water, lava, powder snow...), it's meant for restricting vision
            if (camera.getFluidInCamera() != FogType.NONE) {
                vrs.setCapturedFog(RenderSystem.getShaderFogStart(), RenderSystem.getShaderFogEnd(), RenderSystem.getShaderFogColor());
                return;
            }

            // Fog spans from the camera to the edge of the LOD render distance, shared by vanilla chunks and LODs
            float fogEnd = VoxyConfig.CONFIG.sectionRenderDistance * 32 * 16;
            vrs.setCapturedFog(0, fogEnd, RenderSystem.getShaderFogColor());

            if (!VoxyConfig.CONFIG.useEnvironmentalFog || VoxyConfig.CONFIG.fogIntensity <= 0.0f) {
                RenderSystem.setShaderFogStart(999999999);
                RenderSystem.setShaderFogEnd(999999999);
                return;
            }

            RenderSystem.setShaderFogStart(0);
            RenderSystem.setShaderFogEnd(voxy$matchedVanillaFogEnd(fogEnd, viewDistance));
        }
    }

    // Vanilla fog end that matches voxy's LOD fog (intensity and curve included) at the vanilla render distance
    private static float voxy$matchedVanillaFogEnd(float lodEnd, float seam) {
        if (seam <= 0 || lodEnd <= 0) return lodEnd;

        float t = voxy$smoothstep(seam / lodEnd);
        float density = VoxyConfig.CONFIG.fogDensity;
        if (density > 0.0f) t = (float) ((Math.exp(density * t) - 1.0) / (Math.exp(density) - 1.0));
        float target = Math.min(Math.max(t * VoxyConfig.CONFIG.fogIntensity, 0.0f), 1.0f);

        if (target >= 1.0f) return seam;
        if (target <= 1e-6f) return lodEnd;

        // Inverse smoothstep
        double x = 0.5 - Math.sin(Math.asin(1.0 - 2.0 * target) / 3.0);
        return x <= 1e-6 ? lodEnd : (float) (seam / x);
    }

    private static float voxy$smoothstep(float x) {
        float t = Math.min(Math.max(x, 0.0f), 1.0f);
        return t * t * (3.0f - 2.0f * t);
    }
}
