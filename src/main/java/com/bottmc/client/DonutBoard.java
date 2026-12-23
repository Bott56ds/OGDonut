package com.bottmc.client;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.world.scores.DisplaySlot;
import net.minecraft.world.scores.PlayerTeam;
import java.util.*;

// original classic-style sidebar, filled from the server's own scoreboard lines
public final class DonutBoard {
    private static final String[] KEYS = {"money", "shard", "kill", "death", "playtime"};
    private static final String[] LABELS = {"$ Money", "\u2605 Shards", "\u2694 Kills", "\u2620 Deaths", "\u231A Playtime"};
    private static final int[] COLORS = {0xFF55FF55, 0xFFAA00FF, 0xFFFF3030, 0xFFFF8800, 0xFFFFE030};
    private static final String SMALL = "ᴀʙᴄᴅᴇꜰɢʜɪᴊᴋʟᴍɴᴏᴘǫʀꜱᴛᴜᴠᴡʏᴢ", PLAIN = "abcdefghijklmnopqrstuvwyz";
    private static String logged = "";

    private static String plain(String s) {
        StringBuilder out = new StringBuilder();
        for (char ch : s.replaceAll("§.", "").toCharArray()) {
            int i = SMALL.indexOf(ch);
            out.append(i < 0 ? ch : PLAIN.charAt(i));
        }
        return out.toString();
    }

    public static boolean draw(GuiGraphicsExtractor g) {
        Minecraft c = Minecraft.getInstance();
        if (c.level == null || c.player == null) return false;
        var board = c.level.getScoreboard();
        var objective = board.getDisplayObjective(DisplaySlot.SIDEBAR);
        if (objective == null) return false;
        String[] values = new String[KEYS.length];
        StringBuilder all = new StringBuilder();
        int found = 0;
        for (var e : board.listPlayerScores(objective)) {
            String line = plain(PlayerTeam.formatNameForTeam(board.getPlayersTeam(e.owner()), e.ownerName()).getString());
            all.append(line).append(" / ");
            String low = line.toLowerCase(Locale.ROOT);
            for (int i = 0; i < KEYS.length; i++) {
                int at = low.indexOf(KEYS[i]);
                if (at < 0 || values[i] != null) continue;
                values[i] = line.substring(at + KEYS[i].length()).replaceFirst("^[sS]?[\\s:]*", "").trim();
                found++;
            }
        }
        if (found < 2) { // not a Donut-style board: keep the normal one
            if (!all.toString().equals(logged)) System.out.println("[BOTT] scoreboard: " + (logged = all.toString()));
            return false;
        }
        var info = c.player.connection.getPlayerInfo(c.player.getUUID());
        int w = 110, x = g.guiWidth() - w - 2, y = g.guiHeight() / 2 - 48;
        g.fill(x, y, x + w, y + 96, 0x70000000);
        g.centeredText(c.font, "DonutSMP", x + w / 2, y + 4, 0xFF1E90FF);
        for (int i = 0; i < KEYS.length; i++) {
            int row = y + 18 + i * 11;
            g.text(c.font, LABELS[i], x + 4, row, COLORS[i]);
            g.text(c.font, values[i] == null ? "-" : values[i], x + 8 + c.font.width(LABELS[i]), row, 0xFFFFFFFF);
        }
        g.centeredText(c.font, "Ping (" + (info == null ? "?" : info.getLatency()) + "ms)", x + w / 2, y + 82, 0xFFAAAAAA);
        return true;
    }
}
