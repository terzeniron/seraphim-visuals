package com.example.seraphimvisuals.module;

import com.example.seraphimvisuals.SeraphimVisuals;
import com.example.seraphimvisuals.compat.WorldRenderContext;
import com.example.seraphimvisuals.module.misc.AnarchyFinder;
import com.example.seraphimvisuals.module.misc.AHHelper;
import com.example.seraphimvisuals.module.misc.AucSearch;
import com.example.seraphimvisuals.module.misc.InventoryManager;
import com.example.seraphimvisuals.module.misc.AutoAnarchymin;
import com.example.seraphimvisuals.module.misc.AutoEvent;
import com.example.seraphimvisuals.module.misc.EventMarker;
import com.example.seraphimvisuals.module.misc.AutoLogin;
import com.example.seraphimvisuals.module.misc.AutoMessage;
import com.example.seraphimvisuals.module.misc.AutoReconnect;
import com.example.seraphimvisuals.module.misc.AutoResell;
import com.example.seraphimvisuals.module.misc.ChatHelper;
import com.example.seraphimvisuals.module.misc.ClanInvest;
import com.example.seraphimvisuals.module.misc.CustomSword;
import com.example.seraphimvisuals.module.misc.FTBulldozer;
import com.example.seraphimvisuals.module.misc.FTHelper;
import com.example.seraphimvisuals.module.misc.FTRegion;
import com.example.seraphimvisuals.module.misc.FakePlayer;
import com.example.seraphimvisuals.module.misc.FastLabel;
import com.example.seraphimvisuals.module.misc.FriendAdd;
import com.example.seraphimvisuals.module.misc.FreeFPS;
import com.example.seraphimvisuals.module.misc.Freelook;
import com.example.seraphimvisuals.module.misc.HWHelper;
import com.example.seraphimvisuals.module.misc.Joiner;
import com.example.seraphimvisuals.module.misc.Macros;
import com.example.seraphimvisuals.module.misc.NoCapsLock;
import com.example.seraphimvisuals.module.misc.PlsSpec;
import com.example.seraphimvisuals.module.misc.PickUpLogger;
import com.example.seraphimvisuals.module.misc.PvPSafe;
import com.example.seraphimvisuals.module.misc.StreamerMode;
import com.example.seraphimvisuals.module.misc.TotemTracker;
import com.example.seraphimvisuals.module.misc.Xeaklt;
import com.example.seraphimvisuals.module.player.AutoEat;
import com.example.seraphimvisuals.module.player.AutoSprint;
import com.example.seraphimvisuals.module.player.AutoSwap;
import com.example.seraphimvisuals.module.player.ClickPearl;
import com.example.seraphimvisuals.module.player.ElytraSwap;
import com.example.seraphimvisuals.module.player.FastExp;
import com.example.seraphimvisuals.module.player.HealHelper;
import com.example.seraphimvisuals.module.player.ItemScroller;
import com.example.seraphimvisuals.module.player.LockSlot;
import com.example.seraphimvisuals.module.player.QuickRespawn;
import com.example.seraphimvisuals.module.player.ShiftTap;
import com.example.seraphimvisuals.module.player.TapeMouse;
import com.example.seraphimvisuals.module.render.Ambience;
import com.example.seraphimvisuals.module.render.Animations;
import com.example.seraphimvisuals.module.render.AppleSkin;
import com.example.seraphimvisuals.module.render.ArmorNotifier;
import com.example.seraphimvisuals.module.render.AspectRatio;
import com.example.seraphimvisuals.module.render.BlockOverlay;
import com.example.seraphimvisuals.module.render.Cape;
import com.example.seraphimvisuals.module.render.ChangeHand;
import com.example.seraphimvisuals.module.render.ClickGui;
import com.example.seraphimvisuals.module.render.Cooldowns;
import com.example.seraphimvisuals.module.render.Crosshair;
import com.example.seraphimvisuals.module.render.Cubes;
import com.example.seraphimvisuals.module.render.CustomHand;
import com.example.seraphimvisuals.module.render.CustomHitBox;
import com.example.seraphimvisuals.module.render.CustomModels;
import com.example.seraphimvisuals.module.render.CustomWorld;
import com.example.seraphimvisuals.module.render.EffectRemind;
import com.example.seraphimvisuals.module.render.Emotions;
import com.example.seraphimvisuals.module.render.Firefly;
import com.example.seraphimvisuals.module.render.FogBlur;
import com.example.seraphimvisuals.module.render.FrameESP;
import com.example.seraphimvisuals.module.render.FriendChecks;
import com.example.seraphimvisuals.module.render.FriendLabels;
import com.example.seraphimvisuals.module.render.FriendMarkers;
import com.example.seraphimvisuals.module.render.Gamma;
import com.example.seraphimvisuals.module.render.GuiCustomized;
import com.example.seraphimvisuals.module.render.Hands;
import com.example.seraphimvisuals.module.render.Hats;
import com.example.seraphimvisuals.module.render.HitBubbles;
import com.example.seraphimvisuals.module.render.HitColor;
import com.example.seraphimvisuals.module.render.HitCounter;
import com.example.seraphimvisuals.module.render.HitRange;
import com.example.seraphimvisuals.module.render.Hud;
import com.example.seraphimvisuals.module.render.ItemHelper;
import com.example.seraphimvisuals.module.render.JumpCircle;
import com.example.seraphimvisuals.module.render.Karaoke;
import com.example.seraphimvisuals.module.render.KillEffect;
import com.example.seraphimvisuals.module.render.MainMenu;
import com.example.seraphimvisuals.module.render.Markers;
import com.example.seraphimvisuals.module.render.MeteorFly;
import com.example.seraphimvisuals.module.render.NameTag;
import com.example.seraphimvisuals.module.render.NoFluids;
import com.example.seraphimvisuals.module.render.NoRender;
import com.example.seraphimvisuals.module.render.Optimization;
import com.example.seraphimvisuals.module.render.Particles;
import com.example.seraphimvisuals.module.render.PotionHighlight;
import com.example.seraphimvisuals.module.render.Prediction;
import com.example.seraphimvisuals.module.render.Saturation;
import com.example.seraphimvisuals.module.render.Scoreboard;
import com.example.seraphimvisuals.module.render.GlowOptimization;

import com.example.seraphimvisuals.module.render.ShulkerPreview;
import com.example.seraphimvisuals.module.render.SpeechBubbles;
import com.example.seraphimvisuals.module.render.Split;
import com.example.seraphimvisuals.module.render.SwingAnimation;
import com.example.seraphimvisuals.module.render.TargetESP;
import com.example.seraphimvisuals.module.render.TntTimer;
import com.example.seraphimvisuals.module.render.Trails;
import com.example.seraphimvisuals.module.render.ViewModel;
import com.example.seraphimvisuals.module.render.Wave;
import com.example.seraphimvisuals.module.render.WorldLines;
import com.example.seraphimvisuals.module.render.Zoom;
import com.example.seraphimvisuals.util.render.RenderUtil;
import java.lang.reflect.Field;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.IdentityHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;
import net.minecraft.util.math.Vec3d;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.util.math.MatrixStack;

public class ModuleManager {
    public static final ModuleManager INSTANCE = new ModuleManager();
    private static final double FAR_WORLD_COORD = 5000000.0;
    private static final double EXTREME_WORLD_COORD = 1.8E7;
    private static final double TELEPORT_DISTANCE_SQ = 262144.0;
    private static final long TELEPORT_SETTLE_MS = 2500L;
    private final List<Module> modules = new ArrayList<>();
    private final Map<Class<?>, Module> moduleByClass = new IdentityHashMap<>();
    private final Map<Class<?>, Long> lastRenderErrorLog = new IdentityHashMap<>();
    private final Set<Module> farWorldRenderModules = Collections.newSetFromMap(new IdentityHashMap<>());
    private Vec3d lastWorldRenderCameraPos = null;
    private long lastFarWorldTeleportMs = 0L;

    private ModuleManager() {
        this.addModule(new QuickRespawn());
        this.addModule(new TapeMouse());
        this.addModule(new LockSlot());
        this.addModule(new ItemScroller());
        this.addModule(new ShiftTap());
        this.addModule(new AutoSprint());
        this.addModule(new MainMenu());
        this.addModule(new Hud());
        this.addModule(new NoRender());
        this.addFarWorldRenderModule(new GlowOptimization());

        this.addModule(new NoFluids());
        this.addModule(new Crosshair());
        this.addModule(new AspectRatio());
        this.addModule(new HitColor());
        this.addFarWorldRenderModule(new Ambience());
        this.addFarWorldRenderModule(new HitBubbles());
        this.addFarWorldRenderModule(new Cubes());
        this.addFarWorldRenderModule(new Particles());
        this.addFarWorldRenderModule(new JumpCircle());
        this.addFarWorldRenderModule(new Wave());
        this.addFarWorldRenderModule(new WorldLines());
        this.addModule(new HitRange());
        this.addModule(new HitCounter());
        this.addModule(new AutoSwap());
        this.addModule(new ElytraSwap());
        this.addModule(new ClickPearl());
        this.addModule(new AutoEat());
        this.addModule(new CustomModels());
        this.addFarWorldRenderModule(new TargetESP());
        this.addModule(new FrameESP());
        this.addFarWorldRenderModule(new Trails());
        this.addModule(new CustomHitBox());
        this.addModule(new BlockOverlay());
        this.addModule(new TntTimer());
        this.addModule(new Cooldowns());
        this.addModule(new Scoreboard());
        this.addModule(new CustomWorld());
        this.addModule(new Emotions());
        this.addFarWorldRenderModule(new Split());
        this.addFarWorldRenderModule(new Firefly());
        this.addFarWorldRenderModule(new KillEffect());
        this.addFarWorldRenderModule(new Prediction());
        this.addModule(new ItemHelper());
        this.addModule(new FTHelper());
        this.addModule(new FTRegion());
        this.addModule(new FTBulldozer());
        this.addModule(new AucSearch());
        this.addModule(new AHHelper());
        this.addModule(new InventoryManager());
        this.addModule(new AutoReconnect());
        this.addModule(new PickUpLogger());
        this.addModule(new AutoEvent());
        this.addModule(new AutoAnarchymin());
        this.addModule(new EventMarker());
        this.addModule(new AutoResell());
        this.addModule(new ClanInvest());
        this.addModule(new AutoMessage());
        this.addModule(new AutoLogin());
        this.addModule(new NoCapsLock());
        this.addModule(new CustomSword());
        this.addModule(new HWHelper());
        this.addModule(new Joiner());
        this.addModule(new Macros());
        this.addModule(new PlsSpec());
        this.addModule(new PvPSafe());
        this.addModule(new ChangeHand());
        this.addModule(new CustomHand());
        this.addModule(new ViewModel());
        this.addModule(new ClickGui());
        this.addModule(new Markers());
        this.addFarWorldRenderModule(new Hats());
        this.addModule(new SwingAnimation());
        this.addModule(new StreamerMode());
        this.addModule(new FreeFPS());
        this.addModule(new Freelook());
        this.addModule(new FakePlayer());
        this.addModule(new NameTag());
        this.addModule(new Hands());
        this.addModule(new SpeechBubbles());
        this.addModule(new FastLabel());
        this.addModule(new FriendAdd());
        this.addModule(new Xeaklt());
        this.addModule(new TotemTracker());
        this.addModule(new Cape());
        this.addFarWorldRenderModule(new MeteorFly());
        this.addModule(new Zoom());
        this.addModule(new Gamma());
        this.addModule(new Animations());
        this.addModule(new FastExp());
        this.addModule(new ChatHelper());
        this.addModule(new FriendChecks());
        this.addFarWorldRenderModule(new FriendLabels());
        this.addFarWorldRenderModule(new FriendMarkers());
        this.addFarWorldRenderModule(new Karaoke());
        this.addModule(new ArmorNotifier());
        this.addModule(new AnarchyFinder());
        this.addModule(new ShulkerPreview());
        this.addModule(new HealHelper());
        this.addModule(new EffectRemind());
        this.addModule(new GuiCustomized());
        this.addModule(new PotionHighlight());
        this.addModule(new Optimization());
        this.addModule(new Saturation());
        this.addModule(new AppleSkin());
        this.addModule(new FogBlur());
    }

    public <T extends Module> T getModule(Class<T> clazz) {
        return clazz.cast(this.moduleByClass.get(clazz));
    }

    private void addModule(Module module) {
        if (module != null && ModuleProfile.shouldRegister(module.getName())) {
            this.modules.add(module);
            this.moduleByClass.put(module.getClass(), module);
        }
    }

    private void addFarWorldRenderModule(Module module) {
        if (module != null && ModuleProfile.shouldRegister(module.getName())) {
            this.modules.add(module);
            this.moduleByClass.put(module.getClass(), module);
            this.farWorldRenderModules.add(module);
        }
    }

    public void onUpdate() {
        for (Module module : this.modules) {
            if (module.isEnabled()) {
                module.onTick();
            }
        }
    }

    public void onHudRender(DrawContext context) {
        for (Module module : this.modules) {
            if (module.isEnabled()) {
                try {
                    module.onHudRender(context);
                } catch (Throwable throwable) {
                    this.reportRenderFailure(module, throwable);
                }
            }
        }
    }

    public void onWorldRender(WorldRenderContext context) {
        this.updateFarWorldTeleport(context);

        for (Module module : this.modules) {
            if (module.isEnabled() && !this.shouldSkipFarWorldRender(module, context)) {
                int depth = matrixDepth(context.matrixStack());

                try {
                    module.onWorldRender(context);
                } catch (Throwable throwable) {
                    this.reportRenderFailure(module, throwable);
                } finally {
                    restoreMatrixStack(context.matrixStack(), depth);
                    this.restoreWorldRenderState();
                }
            }
        }
    }

    public void reportRenderFailure(Module module, Throwable throwable) {
        if (module != null && throwable != null) {
            long now = System.currentTimeMillis();
            Long last = this.lastRenderErrorLog.get(module.getClass());
            if (last == null || now - last >= 10000L) {
                this.lastRenderErrorLog.put(module.getClass(), now);
                SeraphimVisuals.LOGGER.error("Render failure in module {} ({})", new Object[]{module.getName(), module.getClass().getSimpleName(), throwable});
            }
        }
    }

    private boolean shouldSkipFarWorldRender(Module module, WorldRenderContext context) {
        try {
            Vec3d pos = context.camera().getCameraPos();
            double maxCoord = Math.max(Math.abs(pos.x), Math.abs(pos.z));
            if (maxCoord >= 1.8E7) {
                return this.farWorldRenderModules.contains(module)
                    || module instanceof CustomModels
                    || module instanceof CustomHitBox
                    || module instanceof BlockOverlay;
            } else {
                return maxCoord < 5000000.0
                    ? false
                    : this.farWorldRenderModules.contains(module) && System.currentTimeMillis() - this.lastFarWorldTeleportMs < 2500L;
            }
        } catch (Throwable ignored) {
            return false;
        }
    }

    private void updateFarWorldTeleport(WorldRenderContext context) {
        try {
            Vec3d pos = context.camera().getCameraPos();
            double maxCoord = Math.max(Math.abs(pos.x), Math.abs(pos.z));
            if (this.lastWorldRenderCameraPos != null && maxCoord >= 5000000.0 && pos.squaredDistanceTo(this.lastWorldRenderCameraPos) > 262144.0) {
                this.lastFarWorldTeleportMs = System.currentTimeMillis();
            }

            this.lastWorldRenderCameraPos = pos;
        } catch (Throwable var5) {
        }
    }

    private void restoreWorldRenderState() {
        try {
            RenderUtil.resetShaderColor();
        } catch (Throwable var2) {
        }
    }

    public static int matrixDepth(MatrixStack matrices) {
        try {
            for (Field field : matrices.getClass().getDeclaredFields()) {
                field.setAccessible(true);
                if (field.get(matrices) instanceof Collection collection) {
                    return collection.size();
                }
            }
        } catch (Throwable var7) {
        }

        return -1;
    }

    public static void restoreMatrixStack(MatrixStack matrices, int depth) {
        if (depth >= 0) {
            try {
                while (matrixDepth(matrices) > depth) {
                    matrices.pop();
                }
            } catch (Throwable var3) {
            }
        }
    }

    public static void clearMatrixStack(MatrixStack matrices) {
        try {
            while (!matrices.isEmpty()) {
                matrices.pop();
            }
        } catch (Throwable var2) {
        }
    }

    public List<Module> getModules() {
        return this.modules;
    }

    public List<Module> getModulesByCategory(Category category) {
        return this.modules.stream().filter(module -> module.getCategory() == category).collect(Collectors.toList());
    }
}
