package ru.meme.ipoteka.logic;

import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.game.ClientboundSetSubtitleTextPacket;
import net.minecraft.network.protocol.game.ClientboundSetTitleTextPacket;
import net.minecraft.network.protocol.game.ClientboundSetTitlesAnimationPacket;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;

import java.util.ArrayList;
import java.util.List;

/** Мини-движок катсцен: реплики с задержкой, титры, отложенные действия. */
public final class Scenes {
    private static final class Task { int left; final Runnable run; Task(int l, Runnable r) { left = l; run = r; } }
    private static final List<Task> TASKS = new ArrayList<>();
    private Scenes() {}

    public static void later(int ticks, Runnable r) { TASKS.add(new Task(ticks, r)); }

    public static void tick() {
        if (TASKS.isEmpty()) return;
        List<Runnable> ready = new ArrayList<>();
        TASKS.removeIf(t -> { if (--t.left <= 0) { ready.add(t.run); return true; } return false; });
        ready.forEach(Runnable::run);
    }

    public static void say(ServerPlayer p, String who, String text) {
        if (p.hasDisconnected()) return;
        ChatFormatting col = switch (who) { case "Коммунальщик" -> ChatFormatting.YELLOW; case "Вы" -> ChatFormatting.AQUA; case "Диктор" -> ChatFormatting.GRAY; case "Экскаватор" -> ChatFormatting.GOLD; default -> ChatFormatting.GREEN; };
        p.sendSystemMessage(Component.literal("[" + who + "] ").withStyle(col).append(Component.literal(text).withStyle(ChatFormatting.WHITE)));
        p.playNotifySound(SoundEvents.EXPERIENCE_ORB_PICKUP, SoundSource.NEUTRAL, 0.6f, 0.8f);
    }

    /** lines: {кто, что}. Каждая следующая реплика через gap тиков. */
    public static void script(ServerPlayer p, int gap, String[][] lines) {
        for (int i = 0; i < lines.length; i++) { final String[] l = lines[i]; later(1 + i * gap, () -> say(p, l[0], l[1])); }
    }

    public static void title(ServerPlayer p, String title, String sub) {
        if (p.hasDisconnected()) return;
        p.connection.send(new ClientboundSetTitlesAnimationPacket(10, 60, 15));
        p.connection.send(new ClientboundSetSubtitleTextPacket(Component.literal(sub)));
        p.connection.send(new ClientboundSetTitleTextPacket(Component.literal(title)));
    }
}
