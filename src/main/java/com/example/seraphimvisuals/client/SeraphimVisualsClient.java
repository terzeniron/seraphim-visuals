package com.example.seraphimvisuals.client;

import com.example.seraphimvisuals.account.AccountManager;
import com.example.seraphimvisuals.client.gui.font.FontManager;
import com.example.seraphimvisuals.client.gui.hud.Notifications;
import com.example.seraphimvisuals.client.hud.HUD;
import com.example.seraphimvisuals.command.CommandManager;
import com.example.seraphimvisuals.compat.WorldRenderContext;
import com.example.seraphimvisuals.config.ConfigManager;
import com.example.seraphimvisuals.cosmetics.CosmeticsManager;
import com.example.seraphimvisuals.cosmetics.CosmeticsNetworkClient;
import com.example.seraphimvisuals.friend.FriendManager;
import com.example.seraphimvisuals.live.LiveScriptManager;
import com.example.seraphimvisuals.module.Module;
import com.example.seraphimvisuals.module.ModuleManager;
import com.example.seraphimvisuals.module.misc.AutoEvent;
import com.example.seraphimvisuals.module.misc.AutoLogin;
import com.example.seraphimvisuals.module.misc.Globals;
import com.example.seraphimvisuals.module.misc.PlsSpec;
import com.example.seraphimvisuals.module.render.ClickGui;
import com.example.seraphimvisuals.module.render.FogBlur;
import com.example.seraphimvisuals.module.render.GuiCustomized;
import com.example.seraphimvisuals.module.render.Hud;
import com.example.seraphimvisuals.module.render.Saturation;
import com.example.seraphimvisuals.setting.BindSetting;
import com.example.seraphimvisuals.theme.ThemeManager;
import com.example.seraphimvisuals.util.MessengerService;
import com.example.seraphimvisuals.util.integration.DiscordRPC;
import com.example.seraphimvisuals.util.policy.HolyServerPolicy;
import com.example.seraphimvisuals.util.render.StableWorldFrameCapture;
import com.example.seraphimvisuals.util.render.gui.Gifs;
import com.example.seraphimvisuals.util.render.gui.LiveUploader;
import com.example.seraphimvisuals.util.server.AutoReconnectTracker;
import com.example.seraphimvisuals.util.web.DpiBypassProxy;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientLifecycleEvents;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientLifecycleEvents.ClientStarted;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientLifecycleEvents.ClientStopping;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents.EndTick;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.fabricmc.fabric.api.client.message.v1.ClientReceiveMessageEvents;
import net.fabricmc.fabric.api.client.message.v1.ClientSendMessageEvents;
import net.fabricmc.fabric.api.client.message.v1.ClientReceiveMessageEvents.Game;
import net.fabricmc.fabric.api.client.message.v1.ClientSendMessageEvents.AllowChat;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayConnectionEvents;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayConnectionEvents.Disconnect;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayConnectionEvents.Join;
import net.fabricmc.fabric.api.client.rendering.v1.HudRenderCallback;
import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElementRegistry;
import net.fabricmc.fabric.api.client.rendering.v1.hud.VanillaHudElements;
import net.fabricmc.fabric.api.client.rendering.v1.world.WorldRenderEvents;
import net.fabricmc.fabric.api.client.rendering.v1.world.WorldRenderEvents.EndMain;
import net.fabricmc.fabric.api.resource.ResourceManagerHelper;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.client.option.KeyBinding.Category;
import net.minecraft.client.util.InputUtil.Type;
import net.minecraft.resource.ResourceType;
import net.minecraft.util.Formatting;
import net.minecraft.util.Identifier;

public class SeraphimVisualsClient implements ClientModInitializer {
    static KeyBinding openGuiKey;
    static boolean clickGuiBindWasPressed;

    public void onInitializeClient() {
        DpiBypassProxy.enable();
        FontManager.init();
        com.example.seraphimvisuals.util.appleskin.AppleSkinTooltipHandler.init();
        ResourceManagerHelper.get(ResourceType.CLIENT_RESOURCES).registerReloadListener(new SeraphimVisualsClient$1(this));
        CosmeticsManager.INSTANCE.load();
        ThemeManager.INSTANCE.init();
        openGuiKey = KeyBindingHelper.registerKeyBinding(
            new KeyBinding("key.SeraphimVisuals.opengui", Type.KEYSYM, 344, Category.create(Identifier.of("seraphimvisuals", "main")))
        );
        ClientSendMessageEvents.ALLOW_CHAT.register((AllowChat)message -> !CommandManager.INSTANCE.execute(message));
        this.registerRenderCallbacks();
        this.registerLogicCallbacks();
        ClientPlayConnectionEvents.JOIN.register((Join)(handler, sender, client) -> {
            AutoReconnectTracker.captureCurrentServer(client);
            HolyServerPolicy.enforceDisabledModulesForCurrentServer();
            CosmeticsNetworkClient.INSTANCE.sendHello();
            CosmeticsNetworkClient.INSTANCE.requestSync();
        });
        ClientPlayConnectionEvents.DISCONNECT.register((Disconnect)(handler, client) -> AutoReconnectTracker.handleDisconnect());
        ClientLifecycleEvents.CLIENT_STARTED.register((ClientStarted)client -> {
            AccountManager.restoreSelectedSession();
            Gifs.init();
            GuiCustomized.updateModes();
            ConfigManager.INSTANCE.loadConfig("default");
            FriendManager.INSTANCE.load();
            ThemeManager.INSTANCE.loadPersistedSelectedTheme();
            CosmeticsNetworkClient.INSTANCE.init();
            LiveScriptManager.INSTANCE.init();
            DiscordRPC.start();
        });
        ClientLifecycleEvents.CLIENT_STOPPING.register((ClientStopping)client -> {
            LiveScriptManager.INSTANCE.clearVisuals();
            ConfigManager.INSTANCE.saveConfig("default");
            FriendManager.INSTANCE.save();
            DiscordRPC.shutdown();
        });
    }

    void registerRenderCallbacks() {
        HUD hudRenderer = new HUD();
        HudRenderCallback.EVENT.register(hudRenderer);
        HudElementRegistry.attachElementAfter(
            VanillaHudElements.CROSSHAIR, Identifier.of("seraphimvisuals", "notifications_above_crosshair"), hudRenderer::renderNotifications
        );
        WorldRenderEvents.END_MAIN.register((EndMain)fabricContext -> {
            StableWorldFrameCapture.captureCleanWorld();
            FogBlur.renderIfEnabled();
            Saturation.renderIfEnabled();
            WorldRenderContext context = new WorldRenderContext(fabricContext);
            int depth = ModuleManager.matrixDepth(context.matrixStack());

            try {
                ModuleManager.INSTANCE.onWorldRender(context);
                CosmeticsManager.INSTANCE.renderWorld(context);
                LiveScriptManager.INSTANCE.render3D(context);
            } catch (Throwable var7) {
            } finally {
                ModuleManager.restoreMatrixStack(context.matrixStack(), depth);
                ModuleManager.clearMatrixStack(context.matrixStack());
            }
        });
    }

    void registerLogicCallbacks() {
        ClientTickEvents.END_CLIENT_TICK.register((EndTick)client -> {
            LiveScriptManager.INSTANCE.tick();
            MessengerService.tick();
            CosmeticsNetworkClient.INSTANCE.tick();
            LiveUploader.tick();
            Globals.tick();
            boolean guiToggleRequested = false;

            while (openGuiKey.wasPressed()) {
                guiToggleRequested = true;
            }

            if (client.player != null) {
                Integer clickGuiBind = ClickGui.openBind.getValue();
                boolean clickGuiPressed = clickGuiBind != null && clickGuiBind != -1 && BindSetting.isPressed(client.getWindow().getHandle(), clickGuiBind);
                guiToggleRequested |= clickGuiPressed && !clickGuiBindWasPressed;
                clickGuiBindWasPressed = clickGuiPressed;
            } else {
                clickGuiBindWasPressed = false;
            }

            if (guiToggleRequested) {
                boolean handledByScreen = ClickGui.consumeToggleHandledByScreen();
                if (!handledByScreen && !BindSetting.shouldBlockKeyInput()) {
                    ClickGui.toggleMainGui(client);
                }
            }

            if (client.player != null) {
                ModuleManager.INSTANCE.onUpdate();

                for (Module module : ModuleManager.INSTANCE.getModules()) {
                    if (module.getKey() != 0) {
                        boolean isPressed = BindSetting.isPressed(client.getWindow().getHandle(), module.getKey());
                        boolean canHandle = isPressed && !module.wasPressed && !BindSetting.shouldBlockKeyInput()
                            && !HolyServerPolicy.shouldBlockKeybindToggle(module);
                        if (module instanceof PlsSpec spec) {
                            if (canHandle) {
                                spec.sendSpec();
                            }
                        } else if (canHandle) {
                            module.toggle();
                        }

                        module.wasPressed = isPressed;
                    }
                }
            } else {
                Hud hudModule = ModuleManager.INSTANCE.getModule(Hud.class);
                if (hudModule != null && hudModule.isEnabled()) {
                    hudModule.onTick();
                }
            }
        });
        ClientReceiveMessageEvents.GAME.register((Game)(message, overlay) -> {
            String text = Formatting.strip(message.getString());
            if (text == null) {
                text = message.getString();
            }

            AutoLogin autoLogin = ModuleManager.INSTANCE.getModule(AutoLogin.class);
            if (autoLogin != null && autoLogin.isEnabled()) {
                autoLogin.onGameMessage(text);
            }

            if (text.startsWith("[") && text.contains("]")) {
                int idx = text.indexOf(93);
                if (idx >= 0 && idx + 1 < text.length()) {
                    text = text.substring(idx + 1).trim();
                }
            }

            if (text.contains("Координаты:")) {
                String coords = text.substring(text.indexOf("Координаты:") + "Координаты:".length()).trim();
                if (!coords.isEmpty()) {
                    if (Hud.notifications.getValue()) {
                        Notifications.postMessage(Hud.text("Ивент активен: ", "Event active: ") + coords);
                    }

                    AutoEvent autoEvent = ModuleManager.INSTANCE.getModule(AutoEvent.class);
                    if (autoEvent != null && autoEvent.isEnabled() && autoEvent.autoPoint.getValue()) {
                        double[] parsed = parseCoords(coords);
                        if (parsed != null) {
                            CommandManager.INSTANCE.execute(".gps " + parsed[0] + " " + parsed[1]);
                        }
                    }
                }
            }

            if ((text.contains("До следующего ивента:") || text.contains("Начнётся через")) && Hud.notifications.getValue()) {
                String notification = text;
                if (Hud.isEnglish()) {
                    notification = text.replace("До следующего ивента:", "Until next event:").replace("Начнётся через", "Starts in");
                }

                Notifications.postMessage(notification);
            }
        });
    }

    static double[] parseCoords(String text) {
        Matcher matcher = Pattern.compile("-?\\d+(?:[.,]\\d+)?").matcher(text);
        double[] values = new double[3];
        int count = 0;

        while (matcher.find() && count < 3) {
            String value = matcher.group().replace(',', '.');

            try {
                values[count++] = Double.parseDouble(value);
            } catch (NumberFormatException var6) {
            }
        }

        if (count >= 3) {
            return new double[]{values[0], values[2]};
        } else {
            return count == 2 ? new double[]{values[0], values[1]} : null;
        }
    }
}
