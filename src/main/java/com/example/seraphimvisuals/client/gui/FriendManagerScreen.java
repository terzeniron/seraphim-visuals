package com.example.seraphimvisuals.client.gui;

import com.example.seraphimvisuals.friend.FriendManager;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.Click;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.client.gui.widget.TextFieldWidget;
import net.minecraft.client.input.KeyInput;
import net.minecraft.text.Text;

import java.util.List;

public class FriendManagerScreen extends Screen {
    private TextFieldWidget nameField;
    private TextFieldWidget aliasField;
    private int scrollOffset;
    private String selectedFriend;
    private List<String> cachedFriends;

    public FriendManagerScreen() {
        super(Text.of("Friend Manager"));
    }

    @Override
    protected void init() {
        int centerX = this.width / 2;
        int centerY = this.height / 2;
        this.cachedFriends = FriendManager.INSTANCE.getSortedFriends();
        if (this.selectedFriend != null && !this.cachedFriends.contains(this.selectedFriend)) {
            this.selectedFriend = null;
        }

        this.nameField = new TextFieldWidget(this.textRenderer, centerX - 100, centerY - 150, 200, 20, Text.of("Name"));
        this.nameField.setMaxLength(64);
        this.nameField.setText(this.selectedFriend == null ? "" : this.selectedFriend);
        this.addDrawableChild(this.nameField);

        this.addDrawableChild(ButtonWidget.builder(Text.of("Add"), button -> {
            String name = this.nameField.getText().trim();
            if (!name.isEmpty()) {
                FriendManager.INSTANCE.addFriend(name);
                this.nameField.setText("");
                this.refresh();
            }
        }).dimensions(centerX - 100, centerY - 124, 96, 20).build());

        this.addDrawableChild(ButtonWidget.builder(Text.of("Remove"), button -> {
            String name = this.nameField.getText().trim();
            if (!name.isEmpty()) {
                FriendManager.INSTANCE.removeFriend(name);
                this.nameField.setText("");
                this.selectedFriend = null;
                this.refresh();
            }
        }).dimensions(centerX + 4, centerY - 124, 96, 20).build());

        this.aliasField = new TextFieldWidget(this.textRenderer, centerX - 100, centerY - 96, 200, 20, Text.of("Alias"));
        this.aliasField.setMaxLength(64);
        this.aliasField.setText(this.selectedFriend == null ? "" : FriendManager.INSTANCE.getAlias(this.selectedFriend));
        this.addDrawableChild(this.aliasField);

        this.addDrawableChild(ButtonWidget.builder(Text.of("Set alias"), button -> {
            if (this.selectedFriend != null) {
                FriendManager.INSTANCE.setAlias(this.selectedFriend, this.aliasField.getText().trim());
                this.refresh();
            }
        }).dimensions(centerX - 100, centerY - 70, 96, 20).build());

        this.addDrawableChild(ButtonWidget.builder(Text.of("Clear all"), button -> {
            FriendManager.INSTANCE.clearFriends();
            this.selectedFriend = null;
            this.nameField.setText("");
            this.aliasField.setText("");
            this.refresh();
        }).dimensions(centerX + 4, centerY - 70, 96, 20).build());
    }

    @Override
    public void render(DrawContext context, int mouseX, int mouseY, float delta) {
        super.render(context, mouseX, mouseY, delta);
        int centerX = this.width / 2;
        int centerY = this.height / 2;

        context.drawCenteredTextWithShadow(this.textRenderer, Text.of("Friends (" + this.cachedFriends.size() + ")"), centerX, centerY - 170, 0xFFFF55FF);
        context.drawCenteredTextWithShadow(this.textRenderer, Text.of("Select a friend, then edit alias or nickname"), centerX, centerY - 156, 0xFFAAAAAA);

        int listX = centerX - 100;
        int listY = centerY - 36;
        int rowHeight = 34;
        int visibleRows = Math.max(1, (this.height - listY - 40) / rowHeight);
        int maxScroll = Math.max(0, this.cachedFriends.size() - visibleRows);
        this.scrollOffset = Math.min(this.scrollOffset, maxScroll);

        context.drawVerticalLine(listX - 4, listY - 4, listY + visibleRows * rowHeight + 4, 0xFF555555);
        context.drawVerticalLine(listX + 204, listY - 4, listY + visibleRows * rowHeight + 4, 0xFF555555);

        for (int row = 0; row < visibleRows && row + this.scrollOffset < this.cachedFriends.size(); row++) {
            String name = this.cachedFriends.get(row + this.scrollOffset);
            int y = listY + row * rowHeight;
            boolean selected = name.equals(this.selectedFriend);
            if (selected) {
                context.fill(listX - 4, y - 2, listX + 204, y + rowHeight - 2, 0x44AA55FF);
            }
            context.drawTextWithShadow(this.textRenderer, Text.of(name), listX, y, selected ? 0xFFFFFFFF : 0xFFDDDDDD);
            context.drawTextWithShadow(
                this.textRenderer,
                Text.of("Alias: " + FriendManager.INSTANCE.getAlias(name) + " | Added: " + FriendManager.INSTANCE.getAddedAt(name)),
                listX,
                y + 12,
                0xFF888888
            );
        }
    }

    @Override
    public boolean mouseScrolled(double mouseX, double mouseY, double horizontalAmount, double verticalAmount) {
        int centerY = this.height / 2;
        int listY = centerY - 36;
        if (mouseY >= listY && mouseY <= this.height - 40) {
            int maxScroll = Math.max(0, this.cachedFriends.size() - Math.max(1, (this.height - listY - 40) / 34));
            this.scrollOffset = (int) Math.max(0, Math.min(maxScroll, this.scrollOffset - verticalAmount));
            return true;
        }
        return super.mouseScrolled(mouseX, mouseY, horizontalAmount, verticalAmount);
    }

    @Override
    public boolean mouseClicked(Click click, boolean doubled) {
        double mouseX = click.x();
        double mouseY = click.y();
        int centerX = this.width / 2;
        int centerY = this.height / 2;
        int listX = centerX - 100;
        int listY = centerY - 36;
        if (click.button() == 0 && mouseX >= listX - 4 && mouseX <= listX + 204 && mouseY >= listY && mouseY < this.height - 40) {
            int row = (int) ((mouseY - listY) / 34) + this.scrollOffset;
            if (row >= 0 && row < this.cachedFriends.size()) {
                this.selectedFriend = this.cachedFriends.get(row);
                if (this.nameField != null) {
                    this.nameField.setText(this.selectedFriend);
                }
                if (this.aliasField != null) {
                    this.aliasField.setText(FriendManager.INSTANCE.getAlias(this.selectedFriend));
                }
                return true;
            }
        }
        return super.mouseClicked(click, doubled);
    }

    @Override
    public boolean keyPressed(KeyInput input) {
        if (input.key() == 256 && MinecraftClient.getInstance().player != null) {
            FriendManager.INSTANCE.save();
        }
        return super.keyPressed(input);
    }

    private void refresh() {
        this.cachedFriends = FriendManager.INSTANCE.getSortedFriends();
        MinecraftClient.getInstance().setScreen(this);
    }

    @Override
    public boolean shouldPause() {
        return false;
    }
}
