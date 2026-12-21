package me.cortex.voxy.client.mixin.iris;

import me.cortex.voxy.client.core.IGetVoxyRenderSystem;
import net.irisshaders.iris.pipeline.PipelineManager;
import net.minecraft.client.Minecraft;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(value = PipelineManager.class, remap = false)
public class MixinPipelineManager {
    @Inject(method = "destroyPipeline", at = @At("HEAD"))
    private void voxy$releaseRenderer(CallbackInfo ci) {
        var levelRenderer = (IGetVoxyRenderSystem) Minecraft.getInstance().levelRenderer;
        if (levelRenderer != null) levelRenderer.voxy$beforeIrisPipelineDestroy();
    }

    @Inject(method = "preparePipeline", at = @At("RETURN"))
    private void voxy$rebuildRenderer(CallbackInfoReturnable<?> cir) {
        var levelRenderer = (IGetVoxyRenderSystem) Minecraft.getInstance().levelRenderer;
        if (levelRenderer != null) levelRenderer.voxy$afterIrisPipelinePrepare();
    }
}
