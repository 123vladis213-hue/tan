package ru.meme.ipoteka.logic;

import net.minecraft.server.level.ServerPlayer;
import net.minecraftforge.event.RegisterCommandsEvent;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;

public class ForgeEvents {
    @SubscribeEvent public void commands(RegisterCommandsEvent e) { IpotekaCommands.register(e.getDispatcher()); }
    @SubscribeEvent public void playerTick(TickEvent.PlayerTickEvent e) {
        if (e.phase == TickEvent.Phase.END && e.player instanceof ServerPlayer sp) MortgageManager.tick(sp);
    }
    @SubscribeEvent public void serverTick(TickEvent.ServerTickEvent e) { if (e.phase == TickEvent.Phase.END) Scenes.tick(); }
}
