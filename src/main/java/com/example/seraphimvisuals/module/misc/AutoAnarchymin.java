package com.example.seraphimvisuals.module.misc;

import com.example.seraphimvisuals.module.Category;
import com.example.seraphimvisuals.module.Module;
import com.example.seraphimvisuals.setting.NumberSetting;
import com.example.seraphimvisuals.util.server.FunTimeOnlineClient;
import com.example.seraphimvisuals.util.server.FunTimeOnlineClient.AnarchyMinimum;
import com.example.seraphimvisuals.util.server.FunTimeUtil;
import java.util.Locale;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import net.minecraft.client.network.ServerInfo;
import net.minecraft.scoreboard.Scoreboard;
import net.minecraft.scoreboard.ScoreboardDisplaySlot;
import net.minecraft.scoreboard.ScoreboardEntry;
import net.minecraft.scoreboard.ScoreboardObjective;
import net.minecraft.scoreboard.Team;
import net.minecraft.text.Text;
import net.minecraft.util.Formatting;

public class AutoAnarchymin extends Module {
    private static final Pattern ANARCHY_ID = Pattern.compile("(?i)(?:anarchy|an|анарх(?:ия|ии)?)\\s*[-#\u2116:]?\\s*(\\d{1,4})");
    private static final Pattern DUELS = Pattern.compile("(?i)(?:duels?|дуэл\\w*)");
    private static final long REPEAT_COOLDOWN_MS = 60_000L;

    private final NumberSetting refreshSeconds = new NumberSetting("Интервал проверки", 30.0, 10.0, 300.0, 1.0);
    private long nextCheckMs = 0L;
    private long processedFetchMs = -1L;
    private long lastSendMs = 0L;
    private String lastSentCommand = "";
    private boolean wasInLobby = false;
    private int lastWorldId = -1;
    private String lastWorldKey = "";

    public AutoAnarchymin() {
        super("AutoAnarchymin (FT)", "Только для FunTime: в лобби подключается к анархии с наименьшим онлайном", Category.MISC);
        this.addSettings(this.refreshSeconds);
    }

    @Override
    public void onEnable() {
        this.resetState(true);
    }

    @Override
    public void onDisable() {
        this.resetState(false);
    }

    @Override
    public void onTick() {
        if (this.mc.player == null || this.mc.world == null || this.mc.getNetworkHandler() == null) {
            this.resetState(false);
            return;
        }

        if (!this.isInFunTimeLobby()) {
            this.wasInLobby = false;
            return;
        }

        long now = System.currentTimeMillis();
        int worldId = System.identityHashCode(this.mc.world);
        String worldKey = this.mc.world.getRegistryKey().getValue().toString();
        if (!this.wasInLobby || worldId != this.lastWorldId || !worldKey.equals(this.lastWorldKey)) {
            this.wasInLobby = true;
            this.lastWorldId = worldId;
            this.lastWorldKey = worldKey;
            this.nextCheckMs = 0L;
            this.lastSendMs = 0L;
            this.lastSentCommand = "";
            AnarchyMinimum cached = FunTimeOnlineClient.getCachedMinimum();
            this.processedFetchMs = cached == null ? -1L : cached.fetchedAtMs();
        }

        if (now >= this.nextCheckMs) {
            long interval = Math.max(10L, Math.min(300L, this.refreshSeconds.getIntValue())) * 1000L;
            this.nextCheckMs = now + interval;
            FunTimeOnlineClient.refreshAsync(null);
        }

        AnarchyMinimum minimum = FunTimeOnlineClient.getCachedMinimum();
        if (minimum == null || minimum.fetchedAtMs() == this.processedFetchMs) {
            return;
        }

        this.processedFetchMs = minimum.fetchedAtMs();
        if (!this.isInFunTimeLobby()) {
            return;
        }

        String command = "an" + minimum.anarchyId();
        if (command.equals(this.lastSentCommand) && now - this.lastSendMs < REPEAT_COOLDOWN_MS) {
            return;
        }

        this.mc.getNetworkHandler().sendChatCommand(command);
        this.lastSentCommand = command;
        this.lastSendMs = now;
    }

    private void resetState(boolean skipCurrentCache) {
        this.nextCheckMs = 0L;
        this.lastSendMs = 0L;
        this.lastSentCommand = "";
        this.wasInLobby = false;
        this.lastWorldId = -1;
        this.lastWorldKey = "";
        this.processedFetchMs = -1L;
        if (!skipCurrentCache) {
            AnarchyMinimum cached = FunTimeOnlineClient.getCachedMinimum();
            this.processedFetchMs = cached == null ? -1L : cached.fetchedAtMs();
        }
    }

    private boolean isInFunTimeLobby() {
        if (!FunTimeUtil.isFunTimeServer(this.mc)) {
            return false;
        }

        ServerInfo entry = this.mc.getCurrentServerEntry();
        String address = entry != null && entry.address != null ? entry.address.toLowerCase(Locale.ROOT) : "";
        if (containsAnarchyId(address) || containsDuels(address)) {
            return false;
        }
        if (containsLobbyWord(address)) {
            return true;
        }

        String scoreboard = this.readScoreboard();
        if (containsAnarchyId(scoreboard) || containsDuels(scoreboard)) {
            return false;
        }
        if (containsLobbyWord(scoreboard)) {
            return true;
        }

        return address.contains("funtime") || scoreboard.toLowerCase(Locale.ROOT).contains("funtime");
    }

    private String readScoreboard() {
        StringBuilder builder = new StringBuilder();
        Scoreboard scoreboard = this.mc.world == null ? null : this.mc.world.getScoreboard();
        if (scoreboard == null) {
            return "";
        }

        ScoreboardObjective objective = scoreboard.getObjectiveForSlot(ScoreboardDisplaySlot.SIDEBAR);
        if (objective == null) {
            return "";
        }

        appendLine(builder, objective.getDisplayName());
        for (ScoreboardEntry entry : scoreboard.getScoreboardEntries(objective)) {
            Team team = scoreboard.getScoreHolderTeam(entry.owner());
            if (team == null) {
                appendLine(builder, Text.literal(entry.owner()));
            } else {
                builder.append(Formatting.strip(team.getPrefix().getString()))
                    .append(' ')
                    .append(Formatting.strip(entry.owner()))
                    .append(' ')
                    .append(Formatting.strip(team.getSuffix().getString()))
                    .append('\n');
            }
        }

        return builder.toString();
    }

    private static void appendLine(StringBuilder builder, Text text) {
        if (text != null) {
            String value = Formatting.strip(text.getString());
            if (value != null && !value.isBlank()) {
                builder.append(value).append('\n');
            }
        }
    }

    private static boolean containsAnarchyId(String text) {
        if (text == null || text.isBlank()) {
            return false;
        }

        Matcher matcher = ANARCHY_ID.matcher(text);
        return matcher.find();
    }

    private static boolean containsDuels(String text) {
        return text != null && DUELS.matcher(text).find();
    }

    private static boolean containsLobbyWord(String text) {
        if (text == null || text.isBlank()) {
            return false;
        }

        String lower = text.toLowerCase(Locale.ROOT);
        return lower.contains("лобб")
            || lower.contains("lobby")
            || lower.contains("hub")
            || lower.contains("хаб")
            || lower.contains("spawn")
            || lower.contains("спавн");
    }
}
