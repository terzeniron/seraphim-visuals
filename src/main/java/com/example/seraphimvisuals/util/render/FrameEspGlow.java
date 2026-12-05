package com.example.seraphimvisuals.util.render;

import com.example.seraphimvisuals.mixin.accessor.PostEffectPassAccessor;
import com.example.seraphimvisuals.mixin.accessor.PostEffectProcessorAccessor;
import com.example.seraphimvisuals.module.ModuleManager;
import com.example.seraphimvisuals.module.render.FrameESP;
import com.mojang.blaze3d.buffers.GpuBuffer;
import com.mojang.blaze3d.systems.RenderSystem;
import java.nio.ByteBuffer;
import java.util.List;
import java.util.Map;
import net.minecraft.client.gl.PostEffectPass;
import net.minecraft.client.gl.PostEffectProcessor;
import org.lwjgl.system.MemoryUtil;

public final class FrameEspGlow {
    private static volatile PostEffectProcessor processor;
    private static ByteBuffer scratch;
    private static float lastSize = Float.NaN;

    private FrameEspGlow() {
    }

    public static void setProcessor(PostEffectProcessor value) {
        processor = value;
        lastSize = Float.NaN;
    }

    public static void update() {
        try {
            PostEffectProcessor proc = processor;
            if (proc == null) {
                return;
            }

            FrameESP frameEsp = ModuleManager.INSTANCE == null ? null : ModuleManager.INSTANCE.getModule(FrameESP.class);
            com.example.seraphimvisuals.module.render.GlowOptimization glowOptimization =
                ModuleManager.INSTANCE == null ? null : ModuleManager.INSTANCE.getModule(com.example.seraphimvisuals.module.render.GlowOptimization.class);

            boolean frameEspActive = frameEsp != null && frameEsp.isEnabled();
            boolean glowOptActive = glowOptimization != null && glowOptimization.isEnabled();
            if (!frameEspActive && !glowOptActive) {
                if (lastSize == 0.0F) {
                    writeSize(proc, 1.0F);
                    lastSize = Float.NaN;
                }
                return;
            }

            // Glow Optimization: минимальный размер шейдера для дешёвого контура
            float size = glowOptActive ? 0.0F : FrameESP.glowSize.getFloatValue();
            if (size == lastSize) {
                return;
            }

            List<PostEffectPass> passes = ((PostEffectProcessorAccessor) proc).seraphimvisuals$getPasses();
            if (passes == null) {
                return;
            }

            boolean written = false;
            for (PostEffectPass pass : passes) {
                Map buffers = ((PostEffectPassAccessor) pass).seraphimvisuals$getUniformBuffers();
                GpuBuffer buffer;
                if (buffers != null && (buffer = (GpuBuffer) buffers.get("GlowParams")) != null) {
                    if (scratch == null) {
                        scratch = MemoryUtil.memAlloc(16);
                    }

                    scratch.clear();
                    scratch.putFloat(size).putFloat(0.0F).putFloat(0.0F).putFloat(0.0F);
                    scratch.flip();
                    RenderSystem.getDevice().createCommandEncoder().writeToBuffer(buffer.slice(), scratch);
                    written = true;
                }
            }

            if (written) {
                lastSize = size;
            }
        } catch (Throwable ignored) {
        }
    }

    private static void writeSize(PostEffectProcessor proc, float size) {
        try {
            List<PostEffectPass> passes = ((PostEffectProcessorAccessor) proc).seraphimvisuals$getPasses();
            if (passes == null) {
                return;
            }
            for (PostEffectPass pass : passes) {
                Map buffers = ((PostEffectPassAccessor) pass).seraphimvisuals$getUniformBuffers();
                GpuBuffer buffer;
                if (buffers != null && (buffer = (GpuBuffer) buffers.get("GlowParams")) != null) {
                    if (scratch == null) {
                        scratch = MemoryUtil.memAlloc(16);
                    }
                    scratch.clear();
                    scratch.putFloat(size).putFloat(0.0F).putFloat(0.0F).putFloat(0.0F);
                    scratch.flip();
                    RenderSystem.getDevice().createCommandEncoder().writeToBuffer(buffer.slice(), scratch);
                }
            }
        } catch (Throwable ignored) {
        }
    }
}
