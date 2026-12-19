package ru.meme.ipoteka.logic;

import net.minecraft.advancements.AdvancementHolder;
import net.minecraft.server.level.ServerPlayer;
import ru.meme.ipoteka.IpotekaMod;

public final class Quests {
    private Quests() {}
    public static void grant(ServerPlayer p, String id) {
        AdvancementHolder adv = p.server.getAdvancements().get(IpotekaMod.id(id));
        if (adv == null) return;
        var prog = p.getAdvancements().getOrStartProgress(adv);
        if (prog.isDone()) return;
        for (String c : prog.getRemainingCriteria()) p.getAdvancements().award(adv, c);
    }
}
