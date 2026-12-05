package com.example.seraphimvisuals.client.gui;

import com.example.seraphimvisuals.account.AccountManager;
import com.example.seraphimvisuals.account.AccountManager$Account;
import com.example.seraphimvisuals.client.gui.font.FontManager;
import com.example.seraphimvisuals.client.gui.render.RoundedRenderer;
import com.example.seraphimvisuals.util.animation.AnimationUtil;
import com.example.seraphimvisuals.util.render.RenderUtil;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.client.gui.Click;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.screen.multiplayer.MultiplayerScreen;
import net.minecraft.client.gui.screen.option.OptionsScreen;
import net.minecraft.client.gui.screen.world.SelectWorldScreen;
import net.minecraft.client.input.CharInput;
import net.minecraft.client.input.KeyInput;
import net.minecraft.text.Text;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.MathHelper;
import org.lwjgl.glfw.GLFW;

public class SeraphimMainMenuScreen extends Screen {
    private static final Identifier BACKGROUND = Identifier.of("seraphimvisuals", "textures/mainmenu/background.png");
    private static final Identifier LOGO = Identifier.of("seraphimvisuals", "textures/branding/logo.png");
    private static final int BG_W = 4928;
    private static final int BG_H = 3264;
    private static final int LOGO_W = 755;
    private static final int LOGO_H = 724;

    private final List<MenuButton> buttons = new ArrayList<>();
    private long lastFrameTime = 0L;
    private float fadeAnim = 0.0F;
    private float accountAnim = 0.0F;
    private boolean accountsOpen = false;

    private String accountInput = "";
    private boolean accountInputFocused = false;
    private float accountScroll = 0.0F;
    private float accountScrollTarget = 0.0F;

    public SeraphimMainMenuScreen() {
        super(Text.literal("Seraphim Visuals"));
    }

    @Override
    protected void init() {
        this.rebuildButtons();
    }

    private void rebuildButtons() {
        this.buttons.clear();
        int centerX = this.width / 2;
        float ui = getUiScale();
        int btnW = (int) (260.0F * ui);
        int btnH = (int) (36.0F * ui);
        int gap = (int) (10.0F * ui);
        int exitW = (int) (180.0F * ui);
        int exitH = (int) (30.0F * ui);
        int extraGap = (int) (6.0F * ui);

        int totalHeight = btnH * 4 + gap * 3 + extraGap + exitH;
        int startY = this.height / 2 - totalHeight / 2 + (int) (28.0F * ui);

        this.buttons.add(new MenuButton(centerX - btnW / 2, startY, btnW, btnH, "Одиночная игра", () -> this.client.setScreen(new SelectWorldScreen(this))));
        this.buttons.add(new MenuButton(centerX - btnW / 2, startY + btnH + gap, btnW, btnH, "Мультиплеер", () -> this.client.setScreen(new MultiplayerScreen(this))));
        this.buttons.add(new MenuButton(centerX - btnW / 2, startY + (btnH + gap) * 2, btnW, btnH, "Аккаунты", () -> {
            this.accountsOpen = !this.accountsOpen;
            this.accountInputFocused = false;
        }));
        this.buttons.add(new MenuButton(centerX - btnW / 2, startY + (btnH + gap) * 3, btnW, btnH, "Настройки", () -> this.client.setScreen(new OptionsScreen(this, this.client.options))));

        int exitY = startY + (btnH + gap) * 4 + extraGap;
        this.buttons.add(new MenuButton(centerX - exitW / 2, exitY, exitW, exitH, "Выйти", () -> this.client.scheduleStop()));
    }

    private float getUiScale() {
        float scaleW = this.width / 1600.0F;
        float scaleH = this.height / 900.0F;
        float scale = Math.min(scaleW, scaleH);
        return MathHelper.clamp(scale * 1.1F, 0.6F, 1.3F);
    }

    @Override
    public void render(DrawContext context, int mouseX, int mouseY, float deltaTicks) {
        long now = System.currentTimeMillis();
        float dt = this.lastFrameTime == 0L ? 0.016F : (now - this.lastFrameTime) / 1000.0F;
        this.lastFrameTime = now;
        dt = MathHelper.clamp(dt, 0.0001F, 0.05F);

        this.fadeAnim = AnimationUtil.smoothRate(1.0F, this.fadeAnim, 8.0F, dt);
        this.accountAnim = AnimationUtil.smoothRate(this.accountsOpen ? 1.0F : 0.0F, this.accountAnim, 10.0F, dt);
        this.accountScroll = AnimationUtil.smoothScroll(this.accountScrollTarget, this.accountScroll, 18.0F, dt);

        renderBackgroundCover(context);
        int dimAlpha = (int) (150.0F * this.fadeAnim);
        context.fill(0, 0, this.width, this.height, (dimAlpha << 24));

        float ui = getUiScale();
        float panelW = 320.0F * ui;
        float panelH = 360.0F * ui;
        float slideY = (1.0F - this.fadeAnim) * 18.0F * ui - this.accountAnim * 70.0F * ui;
        float panelX = (this.width - panelW) / 2.0F;
        float panelY = (this.height - panelH) / 2.0F + slideY;

        RenderUtil.drawRoundedBlur(context, panelX, panelY, panelW, panelH, 12.0F * ui, 4);
        RenderUtil.drawRoundedRect(context, panelX, panelY, panelW, panelH, 12.0F * ui, withAlpha(0x0A0A0F, 140 * this.fadeAnim));
        RenderUtil.drawRoundedRect(context, panelX, panelY, panelW, 1.0F, 0.0F, withAlpha(0xFFFFFF, 18 * this.fadeAnim));
        drawRoundedOutline(context, panelX, panelY, panelW, panelH, 12.0F * ui, withAlpha(0xFFFFFF, 28 * this.fadeAnim));

        float logoH = 58.0F * ui;
        float logoW = logoH * ((float) LOGO_W / (float) LOGO_H);
        float logoX = panelX + (panelW - logoW) / 2.0F;
        float logoY = panelY + 18.0F * ui;
        RenderUtil.shaderColor(1.0F, 1.0F, 1.0F, this.fadeAnim);
        RenderUtil.drawTexture(context, LOGO, logoX, logoY, logoW, logoH, 0.0F, 0.0F, LOGO_W, LOGO_H, LOGO_W, LOGO_H);
        RenderUtil.shaderColor(1.0F, 1.0F, 1.0F, 1.0F);

        String title = "Seraphim Visuals";
        String subtitle = "Добро пожаловать в Seraphim";
        float titleSize = 0.86F * ui;
        float subtitleSize = 0.38F * ui;
        float titleW = FontManager.getScaledTextWidth(title, titleSize);
        float subtitleW = FontManager.getScaledTextWidth(subtitle, subtitleSize);
        float titleY = logoY + logoH + 8.0F * ui;
        float subtitleY = titleY + FontManager.getScaledTextHeight(titleSize) + 4.0F * ui;
        drawGradientText(context, title, panelX + (panelW - titleW) / 2.0F, titleY, titleSize, this.fadeAnim);
        FontManager.drawCustomTextScaled(context, subtitle, panelX + (panelW - subtitleW) / 2.0F, subtitleY, withAlpha(0xD0D0D0, 190 * this.fadeAnim), false, subtitleSize);

        float buttonsTop = subtitleY + FontManager.getScaledTextHeight(subtitleSize) + 18.0F * ui;
        layoutAndRenderButtons(context, mouseX, mouseY, ui, dt, panelX, panelW, buttonsTop);

        if (this.accountAnim > 0.01F) {
            renderAccountPanel(context, mouseX, mouseY, ui, panelX, panelW, panelY + panelH + 10.0F * ui);
        }

        String footer = "Seraphim Visuals • " + safeUsername();
        float footerSize = 0.32F * ui;
        float footerW = FontManager.getScaledTextWidth(footer, footerSize);
        FontManager.drawCustomTextScaled(context, footer, (this.width - footerW) / 2.0F, this.height - 14.0F * ui, withAlpha(0xFFFFFF, 90 * this.fadeAnim), false, footerSize);
    }

    private void layoutAndRenderButtons(DrawContext context, int mouseX, int mouseY, float ui, float dt, float panelX, float panelW, float buttonsTop) {
        int btnW = (int) (panelW - 40.0F * ui);
        int btnH = (int) (32.0F * ui);
        int gap = (int) (8.0F * ui);
        int exitW = (int) (btnW * 0.62F);
        int exitH = (int) (28.0F * ui);
        int x = (int) (panelX + (panelW - btnW) / 2.0F);
        int y = (int) buttonsTop;

        setButton(0, x, y, btnW, btnH);
        setButton(1, x, y + btnH + gap, btnW, btnH);
        setButton(2, x, y + (btnH + gap) * 2, btnW, btnH);
        setButton(3, x, y + (btnH + gap) * 3, btnW, btnH);
        int exitY = y + (btnH + gap) * 4 + (int) (4.0F * ui);
        setButton(4, (int) (panelX + (panelW - exitW) / 2.0F), exitY, exitW, exitH);

        for (MenuButton b : this.buttons) {
            b.render(context, mouseX, mouseY, this.fadeAnim, ui, dt);
        }
    }

    private void setButton(int index, int x, int y, int w, int h) {
        if (index < 0 || index >= this.buttons.size()) return;
        MenuButton b = this.buttons.get(index);
        b.x = x;
        b.y = y;
        b.width = w;
        b.height = h;
    }

    private void renderAccountPanel(DrawContext context, int mouseX, int mouseY, float ui, float panelX, float panelW, float panelY) {
        float alpha = this.fadeAnim * this.accountAnim;
        float panelH = 170.0F * ui;
        float x = panelX;
        float y = panelY;
        float w = panelW;
        float r = 10.0F * ui;

        RenderUtil.drawRoundedBlur(context, x, y, w, panelH, r, 4);
        RenderUtil.drawRoundedRect(context, x, y, w, panelH, r, withAlpha(0x0A0A0F, 150 * alpha));
        drawRoundedOutline(context, x, y, w, panelH, r, withAlpha(0xFFFFFF, 26 * alpha));

        FontManager.drawCustomTextScaled(context, "Аккаунты", x + 12.0F * ui, y + 10.0F * ui, withAlpha(0xFFFFFF, 220 * alpha), false, 0.42F * ui);
        String cur = "Текущий: " + safeUsername();
        float curSize = 0.34F * ui;
        float curW = FontManager.getScaledTextWidth(cur, curSize);
        FontManager.drawCustomTextScaled(context, cur, x + w - 12.0F * ui - curW, y + 11.0F * ui, withAlpha(0xB8C8FF, 200 * alpha), false, curSize);

        float listX = x + 10.0F * ui;
        float listY = y + 28.0F * ui;
        float listW = w - 20.0F * ui;
        float listH = panelH - 62.0F * ui;
        float rowH = 18.0F * ui;
        RenderUtil.drawRoundedRect(context, listX, listY, listW, listH, 6.0F * ui, withAlpha(0xFFFFFF, 10 * alpha));

        List<AccountManager$Account> accounts = AccountManager.getAccounts();
        float contentH = accounts.size() * rowH;
        float maxScroll = Math.max(0.0F, contentH - listH);
        this.accountScrollTarget = MathHelper.clamp(this.accountScrollTarget, 0.0F, maxScroll);
        this.accountScroll = MathHelper.clamp(this.accountScroll, 0.0F, maxScroll);

        String selected = AccountManager.getSelectedName();
        int start = Math.max(0, (int) (this.accountScroll / rowH));
        int visibleRows = (int) Math.ceil(listH / rowH) + 1;
        int end = Math.min(accounts.size(), start + visibleRows);
        for (int i = start; i < end; i++) {
            AccountManager$Account acc = accounts.get(i);
            float rowY = listY + i * rowH - this.accountScroll;
            if (rowY + rowH < listY || rowY > listY + listH) continue;
            boolean hovered = mouseX >= listX && mouseX <= listX + listW && mouseY >= rowY && mouseY <= rowY + rowH;
            boolean isSel = selected != null && selected.equalsIgnoreCase(acc.getNickname());
            int rowBg = isSel ? withAlpha(0x87A0FF, 55 * alpha) : (hovered ? withAlpha(0xFFFFFF, 18 * alpha) : 0);
            if (rowBg != 0) {
                RenderUtil.drawRoundedRect(context, listX + 2.0F * ui, rowY + 1.0F, listW - 4.0F * ui, rowH - 2.0F, 4.0F * ui, rowBg);
            }
            int nameColor = isSel ? withAlpha(0xB8C8FF, 230 * alpha) : withAlpha(0xE0E0E0, 210 * alpha);
            FontManager.drawCustomTextScaled(context, acc.getNickname(), listX + 8.0F * ui, rowY + 4.0F * ui, nameColor, false, 0.36F * ui);

            float delX = listX + listW - 18.0F * ui;
            boolean delHover = mouseX >= delX && mouseX <= delX + 14.0F * ui && mouseY >= rowY + 2.0F * ui && myYCheck(mouseY, rowY, ui);
            int delColor = delHover ? withAlpha(0xFF6666, 220 * alpha) : withAlpha(0xAAAAAA, 160 * alpha);
            FontManager.drawCustomTextScaled(context, "x", delX + 4.0F * ui, rowY + 4.0F * ui, delColor, false, 0.36F * ui);
        }

        float inputY = y + panelH - 26.0F * ui;
        float inputH = 16.0F * ui;
        float inputX = listX;
        float addW = 34.0F * ui;
        float rndW = 48.0F * ui;
        float openW = 44.0F * ui;
        float inputW = listW - addW - rndW - openW - 9.0F * ui;
        boolean inputHover = mouseX >= inputX && mouseX <= inputX + inputW && mouseY >= inputY && mouseY <= inputY + inputH;
        RenderUtil.drawRoundedRect(context, inputX, inputY, inputW, inputH, 4.0F * ui, withAlpha(0xFFFFFF, (accountInputFocused ? 24 : inputHover ? 16 : 10) * alpha));
        drawRoundedOutline(context, inputX, inputY, inputW, inputH, 4.0F * ui, withAlpha(accountInputFocused ? 0x87A0FF : 0xFFFFFF, (accountInputFocused ? 90 : 20) * alpha));
        String shown = accountInput.isEmpty() && !accountInputFocused ? "Никнейм..." : accountInput + (accountInputFocused && (System.currentTimeMillis() / 500L) % 2 == 0 ? "_" : "");
        int inputTextColor = accountInput.isEmpty() && !accountInputFocused ? withAlpha(0x999999, 180 * alpha) : withAlpha(0xE8E8E8, 220 * alpha);
        FontManager.drawCustomTextScaled(context, shown, inputX + 6.0F * ui, inputY + 4.0F * ui, inputTextColor, false, 0.34F * ui);

        float addX = inputX + inputW + 3.0F * ui;
        drawSmallButton(context, "Add", addX, inputY, addW, inputH, ui, alpha, mouseX, mouseY);
        float rndX = addX + addW + 3.0F * ui;
        drawSmallButton(context, "Rand", rndX, inputY, rndW, inputH, ui, alpha, mouseX, mouseY);
        float openX = rndX + rndW + 3.0F * ui;
        drawSmallButton(context, "Полный", openX, inputY, openW, inputH, ui, alpha, mouseX, mouseY);
    }

    private boolean myYCheck(double mouseY, float rowY, float ui) {
        return mouseY <= rowY + 16.0F * ui;
    }

    private void drawSmallButton(DrawContext context, String text, float x, float y, float w, float h, float ui, float alpha, int mouseX, int mouseY) {
        boolean hover = mouseX >= x && mouseX <= x + w && mouseY >= y && mouseY <= y + h;
        RenderUtil.drawRoundedRect(context, x, y, w, h, 4.0F * ui, withAlpha(0x87A0FF, (hover ? 70 : 38) * alpha));
        drawRoundedOutline(context, x, y, w, h, 4.0F * ui, withAlpha(0xFFFFFF, (hover ? 40 : 18) * alpha));
        float ts = 0.32F * ui;
        float tw = FontManager.getScaledTextWidth(text, ts);
        FontManager.drawCustomTextScaled(context, text, x + (w - tw) / 2.0F, y + (h - FontManager.getScaledTextHeight(ts)) / 2.0F - 0.5F * ui, withAlpha(0xFFFFFF, 220 * alpha), false, ts);
    }

    private void drawRoundedOutline(DrawContext context, float x, float y, float w, float h, float r, int color) {
        RoundedRenderer.drawRoundedOutline(context, x, y, w, h, r, 1.0F, color);
    }

    private void renderBackgroundCover(DrawContext context) {
        float screenAspect = (float) this.width / Math.max(1, this.height);
        float imageAspect = (float) BG_W / (float) BG_H;
        float drawW;
        float drawH;
        if (screenAspect > imageAspect) {
            drawW = this.width * 1.02F;
            drawH = drawW / imageAspect;
        } else {
            drawH = this.height * 1.02F;
            drawW = drawH * imageAspect;
        }
        float x = (this.width - drawW) / 2.0F;
        float y = (this.height - drawH) / 2.0F;
        RenderUtil.drawTexture(context, BACKGROUND, x, y, drawW, drawH, 0.0F, 0.0F, BG_W, BG_H, BG_W, BG_H);
    }

    private void drawGradientText(DrawContext context, String text, float x, float y, float size, float alpha) {
        float totalW = FontManager.getScaledTextWidth(text, size);
        if (totalW <= 0.0F || alpha <= 0.01F) return;
        float time = (System.currentTimeMillis() % 8000L) / 8000.0F;
        float cursor = x;
        for (int i = 0; i < text.length(); i++) {
            String ch = String.valueOf(text.charAt(i));
            float cw = FontManager.getScaledTextWidth(ch, size);
            if (!ch.trim().isEmpty() && cw > 0.001F) {
                float ratio = (cursor - x + cw * 0.5F) / totalW;
                float wave = (float) (Math.sin((ratio + time) * Math.PI * 2.0) * 0.5 + 0.5);
                int col = lerpColor(0xFFFFFF, 0xAFCBFF, wave);
                int a = (int) (255.0F * alpha);
                FontManager.drawCustomTextScaled(context, ch, cursor, y, (a << 24) | (col & 0xFFFFFF), false, size);
            }
            cursor += cw;
        }
    }

    private static int lerpColor(int c1, int c2, float t) {
        t = MathHelper.clamp(t, 0.0F, 1.0F);
        int r1 = (c1 >> 16) & 0xFF, g1 = (c1 >> 8) & 0xFF, b1 = c1 & 0xFF;
        int r2 = (c2 >> 16) & 0xFF, g2 = (c2 >> 8) & 0xFF, b2 = c2 & 0xFF;
        int r = (int) (r1 + (r2 - r1) * t);
        int g = (int) (g1 + (g2 - g1) * t);
        int b = (int) (b1 + (b2 - b1) * t);
        return (r << 16) | (g << 8) | b;
    }

    private static int withAlpha(int rgb, float alpha) {
        int a = MathHelper.clamp((int) alpha, 0, 255);
        return (a << 24) | (rgb & 0xFFFFFF);
    }

    private String safeUsername() {
        return this.client != null && this.client.getSession() != null ? this.client.getSession().getUsername() : "Player";
    }

    @Override
    public boolean mouseClicked(Click click, boolean doubled) {
        double mx = click.x();
        double my = click.y();
        if (click.button() == 0) {
            if (this.accountAnim > 0.01F && handleAccountPanelClick(mx, my)) {
                return true;
            }
            for (MenuButton button : this.buttons) {
                if (button.isHovered(mx, my)) {
                    button.onClick();
                    return true;
                }
            }
            this.accountInputFocused = false;
        }
        return super.mouseClicked(click, doubled);
    }

    private boolean handleAccountPanelClick(double mx, double my) {
        float ui = getUiScale();
        float panelW = 320.0F * ui;
        float panelH = 360.0F * ui;
        float slideY = (1.0F - this.fadeAnim) * 18.0F * ui - this.accountAnim * 70.0F * ui;
        float panelX = (this.width - panelW) / 2.0F;
        float panelY = (this.height - panelH) / 2.0F + slideY;
        float x = panelX;
        float y = panelY + panelH + 10.0F * ui;
        float w = panelW;
        float h = 170.0F * ui;
        if (mx < x || mx > x + w || my < y || my > y + h) {
            this.accountInputFocused = false;
            return false;
        }

        float listX = x + 10.0F * ui;
        float listY = y + 28.0F * ui;
        float listW = w - 20.0F * ui;
        float listH = h - 62.0F * ui;
        float rowH = 18.0F * ui;

        List<AccountManager$Account> accounts = AccountManager.getAccounts();
        int start = Math.max(0, (int) (this.accountScroll / rowH));
        int visibleRows = (int) Math.ceil(listH / rowH) + 1;
        int end = Math.min(accounts.size(), start + visibleRows);
        for (int i = start; i < end; i++) {
            AccountManager$Account acc = accounts.get(i);
            float rowY = listY + i * rowH - this.accountScroll;
            if (rowY + rowH < listY || rowY > listY + listH) continue;
            float delX = listX + listW - 18.0F * ui;
            if (mx >= delX && mx <= delX + 14.0F * ui && my >= rowY + 2.0F * ui && my <= rowY + 16.0F * ui) {
                AccountManager.remove(acc);
                return true;
            }
            if (mx >= listX && mx <= listX + listW - 20.0F * ui && my >= rowY && my <= rowY + rowH) {
                AccountManager.select(acc);
                return true;
            }
        }

        float inputY = y + h - 26.0F * ui;
        float inputH = 16.0F * ui;
        float inputX = listX;
        float addW = 34.0F * ui;
        float rndW = 48.0F * ui;
        float openW = 44.0F * ui;
        float inputW = listW - addW - rndW - openW - 9.0F * ui;
        if (mx >= inputX && mx <= inputX + inputW && my >= inputY && my <= inputY + inputH) {
            this.accountInputFocused = true;
            return true;
        }
        float addX = inputX + inputW + 3.0F * ui;
        if (mx >= addX && mx <= addX + addW && my >= inputY && my <= inputY + inputH) {
            addAccountFromInput();
            return true;
        }
        float rndX = addX + addW + 3.0F * ui;
        if (mx >= rndX && mx <= rndX + rndW && my >= inputY && my <= inputY + inputH) {
            AccountManager.addRandomAccount();
            return true;
        }
        float openX = rndX + rndW + 3.0F * ui;
        if (mx >= openX && mx <= openX + openW && my >= inputY && my <= inputY + inputH) {
            this.client.setScreen(new SeraphimAccountsScreen(this));
            return true;
        }

        this.accountInputFocused = false;
        return true;
    }

    private void addAccountFromInput() {
        String sanitized = AccountManager.sanitizeNickname(this.accountInput);
        if (sanitized == null) return;
        AccountManager$Account acc = AccountManager.addAccount(sanitized);
        if (acc != null) {
            AccountManager.select(acc);
            this.accountInput = "";
            this.accountInputFocused = false;
        }
    }

    @Override
    public boolean mouseScrolled(double mouseX, double mouseY, double horizontalAmount, double verticalAmount) {
        if (this.accountAnim > 0.01F) {
            float ui = getUiScale();
            float panelW = 320.0F * ui;
            float panelH = 360.0F * ui;
            float slideY = (1.0F - this.fadeAnim) * 18.0F * ui - this.accountAnim * 70.0F * ui;
            float panelX = (this.width - panelW) / 2.0F;
            float panelY = (this.height - panelH) / 2.0F + slideY;
            float y = panelY + panelH + 10.0F * ui;
            float h = 170.0F * ui;
            float listX = panelX + 10.0F * ui;
            float listY = y + 28.0F * ui;
            float listW = panelW - 20.0F * ui;
            float listH = h - 62.0F * ui;
            if (mouseX >= listX && mouseX <= listX + listW && mouseY >= listY && mouseY <= listY + listH) {
                float rowH = 18.0F * ui;
                float maxScroll = Math.max(0.0F, AccountManager.getAccounts().size() * rowH - listH);
                this.accountScrollTarget = MathHelper.clamp(this.accountScrollTarget - (float) verticalAmount * rowH, 0.0F, maxScroll);
                return true;
            }
        }
        return super.mouseScrolled(mouseX, mouseY, horizontalAmount, verticalAmount);
    }

    @Override
    public boolean keyPressed(KeyInput input) {
        if (this.accountInputFocused) {
            int key = input.key();
            if (key == GLFW.GLFW_KEY_ESCAPE) {
                this.accountInputFocused = false;
                return true;
            }
            if (key == GLFW.GLFW_KEY_BACKSPACE) {
                if (!this.accountInput.isEmpty()) {
                    this.accountInput = this.accountInput.substring(0, this.accountInput.length() - 1);
                }
                return true;
            }
            if (key == GLFW.GLFW_KEY_ENTER || key == GLFW.GLFW_KEY_KP_ENTER) {
                addAccountFromInput();
                return true;
            }
        }
        return super.keyPressed(input);
    }

    @Override
    public boolean charTyped(CharInput input) {
        if (this.accountInputFocused) {
            String text = input.asString();
            if (!text.isEmpty()) {
                for (int i = 0; i < text.length() && this.accountInput.length() < 16; i++) {
                    char c = text.charAt(i);
                    if (Character.isLetterOrDigit(c) || c == '_') {
                        this.accountInput += c;
                    }
                }
            }
            return true;
        }
        return super.charTyped(input);
    }

    @Override
    public boolean shouldPause() {
        return false;
    }

    private static final class MenuButton {
        int x;
        int y;
        int width;
        int height;
        final String label;
        final Runnable action;
        float hoverAnim = 0.0F;

        MenuButton(int x, int y, int width, int height, String label, Runnable action) {
            this.x = x;
            this.y = y;
            this.width = width;
            this.height = height;
            this.label = label;
            this.action = action;
        }

        boolean isHovered(double mouseX, double mouseY) {
            return mouseX >= this.x && mouseX < this.x + this.width && mouseY >= this.y && mouseY < this.y + this.height;
        }

        void onClick() {
            this.action.run();
        }

        void render(DrawContext context, int mouseX, int mouseY, float fadeAnim, float ui, float dt) {
            boolean hovered = isHovered(mouseX, mouseY);
            float target = hovered ? 1.0F : 0.0F;
            this.hoverAnim = MathHelper.clamp(this.hoverAnim + (target - this.hoverAnim) * dt * 12.0F, 0.0F, 1.0F);

            float scale = 1.0F - 0.03F * this.hoverAnim;
            float drawW = this.width * scale;
            float drawH = this.height * scale;
            float drawX = this.x + (this.width - drawW) / 2.0F;
            float drawY = this.y + (this.height - drawH) / 2.0F;

            int bgAlpha = (int) ((115 + 45 * this.hoverAnim) * fadeAnim);
            int borderAlpha = (int) ((28 + 70 * this.hoverAnim) * fadeAnim);
            int accentAlpha = (int) (38 * this.hoverAnim * fadeAnim);

            RenderUtil.drawRoundedRect(context, drawX, drawY, drawW, drawH, 7.0F * ui, (borderAlpha << 24) | 0xFFFFFF);
            RenderUtil.drawRoundedRect(context, drawX + 1.0F, drawY + 1.0F, drawW - 2.0F, drawH - 2.0F, 6.0F * ui, (bgAlpha << 24) | 0x101018);
            if (accentAlpha > 0) {
                RenderUtil.drawRoundedRect(context, drawX + 1.0F, drawY + 1.0F, drawW - 2.0F, drawH - 2.0F, 6.0F * ui, (accentAlpha << 24) | 0x87A0FF);
            }

            float textSize = 0.42F * ui * scale;
            float textW = FontManager.getScaledTextWidth(this.label, textSize);
            float textH = FontManager.getScaledTextHeight(textSize);
            float tx = drawX + (drawW - textW) / 2.0F;
            float ty = drawY + (drawH - textH) / 2.0F - 1.0F * ui * scale;
            int textRgb = lerpColor(0xDADADA, 0xFFFFFF, this.hoverAnim);
            int alpha = (int) (255 * fadeAnim);
            FontManager.drawCustomTextScaled(context, this.label, tx, ty, (alpha << 24) | textRgb, false, textSize);
        }

        private static int lerpColor(int c1, int c2, float t) {
            t = MathHelper.clamp(t, 0.0F, 1.0F);
            int r1 = (c1 >> 16) & 0xFF, g1 = (c1 >> 8) & 0xFF, b1 = c1 & 0xFF;
            int r2 = (c2 >> 16) & 0xFF, g2 = (c2 >> 8) & 0xFF, b2 = c2 & 0xFF;
            int r = (int) (r1 + (r2 - r1) * t);
            int g = (int) (g1 + (g2 - g1) * t);
            int b = (int) (b1 + (b2 - b1) * t);
            return (r << 16) | (g << 8) | b;
        }
    }
}
