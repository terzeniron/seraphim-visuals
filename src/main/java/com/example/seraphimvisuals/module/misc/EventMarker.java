package com.example.seraphimvisuals.module.misc;

import com.example.seraphimvisuals.module.Category;
import com.example.seraphimvisuals.module.Module;
import com.example.seraphimvisuals.module.ModuleManager;
import com.example.seraphimvisuals.module.render.Markers;
import com.example.seraphimvisuals.module.render.Markers$MarkerData;
import com.example.seraphimvisuals.util.events.FunTimeEventsClient;
import com.example.seraphimvisuals.util.events.FunTimeEventsClient$FunTimeEvent;
import com.example.seraphimvisuals.util.server.FunTimeUtil;
import java.util.Locale;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import net.minecraft.client.MinecraftClient;

public class EventMarker extends Module {
    private static final Pattern ANARCHY_ADDRESS = Pattern.compile("(?i)(?:anarchy|an)(\\d{1,3})");
    private long lastRefreshMs = 0L;
    private String lastAppliedKey = "";

    public EventMarker() {
        super("Event Marker", "Автоматически создаёт метку event по координатам ивента из API", Category.MISC);
    }

    @Override
    public void onDisable() {
        this.lastAppliedKey = "";
    }

    @Override
    public void onTick() {
        if (this.mc.player == null || this.mc.world == null) {
            return;
        }
        if (!FunTimeUtil.isFunTimeServer(this.mc)) {
            return;
        }

        long now = System.currentTimeMillis();
        if (now - this.lastRefreshMs > 20_000L) {
            this.lastRefreshMs = now;
            FunTimeEventsClient.refreshAsync(null);
        }

        int currentAnarchy = getCurrentAnarchy(this.mc);
        if (currentAnarchy <= 0) {
            return;
        }

        for (FunTimeEventsClient$FunTimeEvent event : FunTimeEventsClient.getEvents()) {
            if (event == null || event.anarchyId != currentAnarchy || !event.hasLocation()) {
                continue;
            }
            String key = event.server + "|" + event.id + "|" + event.x + "|" + event.y + "|" + event.z;
            if (key.equals(this.lastAppliedKey)) {
                return;
            }
            eventMarker(event.x, event.y, event.z);
            this.lastAppliedKey = key;
            return;
        }
    }

    private static int getCurrentAnarchy(MinecraftClient mc) {
        if (mc == null || mc.getCurrentServerEntry() == null) {
            return -1;
        }
        String address = mc.getCurrentServerEntry().address;
        if (address != null) {
            Matcher matcher = ANARCHY_ADDRESS.matcher(address);
            if (matcher.find()) {
                try {
                    return Integer.parseInt(matcher.group(1));
                } catch (NumberFormatException ignored) {
                }
            }
        }
        if (mc.world != null) {
            net.minecraft.scoreboard.ScoreboardObjective obj = mc.world.getScoreboard().getObjectiveForSlot(net.minecraft.scoreboard.ScoreboardDisplaySlot.SIDEBAR);
            if (obj != null) {
                String title = obj.getDisplayName().getString();
                int n = parseAnarchyNumber(title);
                if (n > 0) return n;
                for (net.minecraft.scoreboard.ScoreboardEntry entry : mc.world.getScoreboard().getScoreboardEntries(obj)) {
                    net.minecraft.scoreboard.Team team = mc.world.getScoreboard().getScoreHolderTeam(entry.owner());
                    String line = net.minecraft.text.Text.literal(entry.owner()).getString();
                    if (team != null) line = team.getPrefix().getString() + line + team.getSuffix().getString();
                    n = parseAnarchyNumber(line);
                    if (n > 0) return n;
                }
            }
        }
        return -1;
    }

    private static int parseAnarchyNumber(String text) {
        if (text == null) return -1;
        Matcher m = Pattern.compile("(?i)(?:анарх(?:ия|ии)?|anarchy|an)\\s*[-#№:]?\\s*(\\d{1,3})").matcher(text);
        if (m.find()) {
            try { return Integer.parseInt(m.group(1)); } catch (NumberFormatException ignored) {}
        }
        return -1;
    }

    public static void eventMarker(double x, double z) {
        MinecraftClient mc = MinecraftClient.getInstance();
        double y = mc.player != null ? mc.player.getY() : 64.0;
        eventMarker(x, y, z);
    }

    public static void eventMarker(double x, double y, double z) {
        Markers markers = ModuleManager.INSTANCE.getModule(Markers.class);
        if (markers == null) {
            return;
        }
        markers.getMarkers().removeIf(m -> m != null && "event".equalsIgnoreCase(m.getName()));
        markers.addMarker(new Markers$MarkerData(
            "event",
            x, y, z,
            'A',
            0xFFE53935,
            0xFFFFFFFF,
            0xFFFFFFFF,
            255,
            1.0F,
            Markers.getIconBackgroundColor()
        ));
    }
}
