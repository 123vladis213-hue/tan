package ru.meme.ipoteka.logic;

import com.mojang.brigadier.CommandDispatcher;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.ItemStack;
import ru.meme.ipoteka.registry.ModItems;

public final class IpotekaCommands {
    private IpotekaCommands() {}

    public static void register(CommandDispatcher<CommandSourceStack> d) {
        d.register(Commands.literal("ipoteka")
            .then(Commands.literal("sign").executes(c -> { MortgageManager.sign(c.getSource().getPlayerOrException()); return 1; }))
            .then(Commands.literal("pay").executes(c -> { MortgageManager.pay(c.getSource().getPlayerOrException()); return 1; }))
            .then(Commands.literal("refuse").executes(c -> { MortgageManager.refuse(c.getSource().getPlayerOrException()); return 1; }))
            .then(Commands.literal("talk").executes(c -> { MortgageManager.talk(c.getSource().getPlayerOrException()); return 1; }))
            .then(Commands.literal("status").executes(c -> { MortgageManager.status(c.getSource().getPlayerOrException()); return 1; }))
            .then(Commands.literal("zavod").requires(s -> s.hasPermission(2)).executes(c -> {
                ServerPlayer p = c.getSource().getPlayerOrException();
                FactoryBuilder.build(p.serverLevel(), p.blockPosition().below().offset(-10, 0, 4));
                p.sendSystemMessage(Component.literal("Завод построен рядом. Ворота с южной стороны (z-). Удачной сварки!"));
                return 1; }))
            .then(Commands.literal("kit").requires(s -> s.hasPermission(2)).executes(c -> {
                ServerPlayer p = c.getSource().getPlayerOrException();
                p.addItem(new ItemStack(ModItems.STEEL_SHEET.get(), 16)); p.addItem(new ItemStack(ModItems.WELDING_TORCH.get()));
                p.addItem(new ItemStack(ModItems.TANK_FACTORY.get()));
                for (int cal : ModItems.CAL) { p.addItem(new ItemStack(ModItems.CANNONS.get(cal).get())); p.addItem(new ItemStack(ModItems.SHELLS.get(cal).get(), 16)); }
                return 1; }))
        );
    }
}
