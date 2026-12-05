package com.example.seraphimvisuals.util.render;

import com.mojang.blaze3d.pipeline.RenderPipeline;
import com.mojang.blaze3d.pipeline.RenderPipeline.Snippet;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import net.minecraft.client.gl.RenderPipelines;
import net.minecraft.client.render.RenderLayer;
import net.minecraft.client.render.RenderSetup;
import net.minecraft.client.render.RenderSetup.OutlineMode;
import net.minecraft.util.Identifier;

public final class HitColorRenderLayers {
    private static final RenderPipeline TINT_PIPELINE = RenderPipeline.builder(snippet("ENTITY_SNIPPET"))
        .withLocation(Identifier.of("seraphimvisuals", "pipeline/hit_color_tint"))
        .withFragmentShader(Identifier.of("seraphimvisuals", "core/hit_color_entity"))
        .withShaderDefine("ALPHA_CUTOUT", 0.1F)
        .withShaderDefine("PER_FACE_LIGHTING")
        .withSampler("Sampler1")
        .withCull(false)
        .build();
    private static final RenderPipeline FULL_PIPELINE = RenderPipeline.builder(snippet("ENTITY_SNIPPET"))
        .withLocation(Identifier.of("seraphimvisuals", "pipeline/hit_color_full"))
        .withFragmentShader(Identifier.of("seraphimvisuals", "core/hit_color_entity"))
        .withShaderDefine("ALPHA_CUTOUT", 0.1F)
        .withShaderDefine("PER_FACE_LIGHTING")
        .withShaderDefine("FULL_COLOR")
        .withSampler("Sampler1")
        .withCull(false)
        .build();
    private static final Map<Identifier, RenderLayer> TINT_LAYERS = new ConcurrentHashMap<>();
    private static final Map<Identifier, RenderLayer> FULL_LAYERS = new ConcurrentHashMap<>();

    private static Snippet snippet(String name) {
        String[] aliases = aliasesForSnippet(name);
        for (String alias : aliases) {
            try {
                Field f = RenderPipelines.class.getDeclaredField(alias);
                f.setAccessible(true);
                Object value = f.get(null);
                if (value instanceof Snippet snippet) {
                    return snippet;
                }
            } catch (Exception ignored) {
            }
        }

        String[] parts = name.toUpperCase().split("_");
        for (Field f : RenderPipelines.class.getDeclaredFields()) {
            if (!Snippet.class.isAssignableFrom(f.getType()) || !java.lang.reflect.Modifier.isStatic(f.getModifiers())) {
                continue;
            }
            String fieldName = f.getName().toUpperCase();
            boolean all = true;
            for (String part : parts) {
                if (!part.isEmpty() && !fieldName.contains(part)) {
                    all = false;
                    break;
                }
            }
            if (all) {
                try {
                    f.setAccessible(true);
                    Object value = f.get(null);
                    if (value instanceof Snippet snippet) {
                        return snippet;
                    }
                } catch (Exception ignored) {
                }
            }
        }

        for (String alias : aliases) {
            for (Field f : RenderPipelines.class.getDeclaredFields()) {
                if (!Snippet.class.isAssignableFrom(f.getType()) || !java.lang.reflect.Modifier.isStatic(f.getModifiers())) {
                    continue;
                }
                if (!f.getName().equals(alias)) {
                    continue;
                }
                try {
                    f.setAccessible(true);
                    Object value = f.get(null);
                    if (value instanceof Snippet snippet) {
                        return snippet;
                    }
                } catch (Exception ignored) {
                }
            }
        }

        throw new RuntimeException(new NoSuchFieldException(name));
    }

    private static String[] aliasesForSnippet(String name) {
        if ("TRANSFORMS_AND_PROJECTION_SNIPPET".equals(name)) {
            return new String[]{"TRANSFORMS_AND_PROJECTION_SNIPPET", "field_60125", "aM"};
        }
        if ("ENTITY_SNIPPET".equals(name)) {
            return new String[]{"ENTITY_SNIPPET", "field_56854", "aU"};
        }
        return new String[]{name};
    }

    private static RenderLayer createLayer(String name, RenderSetup setup) {
        try {
            Method m = RenderLayer.class.getDeclaredMethod("of", String.class, RenderSetup.class);
            m.setAccessible(true);
            return (RenderLayer)m.invoke(null, name, setup);
        } catch (Exception ignored) {
        }

        for (Method m : RenderLayer.class.getDeclaredMethods()) {
            if (!java.lang.reflect.Modifier.isStatic(m.getModifiers())) {
                continue;
            }
            if (!RenderLayer.class.isAssignableFrom(m.getReturnType())) {
                continue;
            }
            Class<?>[] params = m.getParameterTypes();
            if (params.length == 2 && params[0] == String.class && params[1] == RenderSetup.class) {
                try {
                    m.setAccessible(true);
                    return (RenderLayer)m.invoke(null, name, setup);
                } catch (Exception ignored) {
                }
            }
        }

        throw new RuntimeException(new NoSuchMethodException("RenderLayer.of(String, RenderSetup)"));
    }

    private HitColorRenderLayers() {
    }

    public static RenderLayer tint(Identifier texture) {
        return TINT_LAYERS.computeIfAbsent(texture, id -> create("seraphimvisuals_hit_color_tint", TINT_PIPELINE, id));
    }

    public static RenderLayer full(Identifier texture) {
        return FULL_LAYERS.computeIfAbsent(texture, id -> create("seraphimvisuals_hit_color_full", FULL_PIPELINE, id));
    }

    private static RenderLayer create(String name, RenderPipeline pipeline, Identifier texture) {
        RenderSetup setup = RenderSetup.builder(pipeline)
            .texture("Sampler0", texture)
            .useLightmap()
            .useOverlay()
            .crumbling()
            .outlineMode(OutlineMode.AFFECTS_OUTLINE)
            .build();
        return createLayer(name, setup);
    }
}
