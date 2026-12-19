package ru.meme.ipoteka.logic;

import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.ClickEvent;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.HoverEvent;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.BlockTags;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.item.FallingBlockEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.Heightmap;
import ru.meme.ipoteka.entity.ExcavatorEntity;
import ru.meme.ipoteka.entity.UtilityWorkerEntity;
import ru.meme.ipoteka.registry.ModEntities;

import java.util.UUID;

/** Состояния: 0 нет ипотеки, 1 идёт отсчёт до визита, 2 коммунальщик ждёт ответа, 3 идёт снос. */
public final class MortgageManager {
    private static final String ROOT = "ipotekameme";
    public static final int PERIOD = 20 * 90;      // секунд до визита коммунальщика (поменяй на своё)
    public static final int PAY_COST = 5;          // золотых слитков за платёж
    private MortgageManager() {}

    public static CompoundTag data(Player p) {
        CompoundTag root = p.getPersistentData();
        if (!root.contains(Player.PERSISTED_NBT_TAG)) root.put(Player.PERSISTED_NBT_TAG, new CompoundTag());
        CompoundTag persisted = root.getCompound(Player.PERSISTED_NBT_TAG);
        if (!persisted.contains(ROOT)) persisted.put(ROOT, new CompoundTag());
        return persisted.getCompound(ROOT);
    }
    private static BlockPos home(CompoundTag d) { return new BlockPos(d.getInt("hx"), d.getInt("hy"), d.getInt("hz")); }
    private static void red(ServerPlayer p, String s) { p.sendSystemMessage(Component.literal(s).withStyle(ChatFormatting.RED)); }

    public static boolean sign(ServerPlayer sp) {
        CompoundTag d = data(sp);
        if (d.getInt("state") != 0) { red(sp, "Ипотека уже оформлена. Банк помнит о вас."); return false; }
        BlockPos h = sp.blockPosition();
        d.putInt("state", 1); d.putInt("timer", PERIOD);
        d.putInt("hx", h.getX()); d.putInt("hy", h.getY()); d.putInt("hz", h.getZ());
        Quests.grant(sp, "signed");
        Scenes.title(sp, "§6ИПОТЕКА ОФОРМЛЕНА", "§730 лет · 17% · дом здесь: " + h.getX() + " " + h.getY() + " " + h.getZ());
        Scenes.script(sp, 50, new String[][]{
                {"Диктор", "Поздравляем! Вы стали владельцем мелкого шрифта."},
                {"Диктор", "Первый платёж через " + (PERIOD / 20) + " секунд. Коммунальщик уже выехал (на всякий случай)."}});
        return true;
    }

    public static void tick(ServerPlayer sp) {
        if (sp.tickCount % 20 != 0) return;
        CompoundTag d = data(sp);
        int st = d.getInt("state");
        if (st == 1) {
            int t = d.getInt("timer") - 20; d.putInt("timer", t);
            if (t == 200) sp.displayClientMessage(Component.literal("Вы слышите, как к дому подъезжает «Газель» ЖЭКа..."), true);
            if (t <= 0) summon(sp, d);
        } else if (st == 2) {
            int t = d.getInt("timer") - 20; d.putInt("timer", t);
            if (t <= 0) {
                d.putInt("state", 1); d.putInt("timer", PERIOD);
                clearWorkers(sp);
                Scenes.say(sp, "Коммунальщик", "Не дождался. Начислил пени 100%. Приду ещё.");
            }
        }
    }

    private static void summon(ServerPlayer sp, CompoundTag d) {
        ServerLevel sl = sp.serverLevel();
        d.putInt("state", 2); d.putInt("timer", 20 * 120);
        UtilityWorkerEntity w = new UtilityWorkerEntity(ModEntities.WORKER.get(), sl);
        BlockPos at = sl.getHeightmapPos(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, sp.blockPosition().offset(3, 0, 3));
        w.moveTo(at.getX() + .5, at.getY(), at.getZ() + .5, 0, 0);
        sl.addFreshEntity(w);
        Scenes.title(sp, "§eПРИШЁЛ КОММУНАЛЬЩИК", "§7Кликни по нему или выбери вариант ниже");
        Scenes.script(sp, 50, new String[][]{
                {"Коммунальщик", "Здравствуйте, Геннадий, ЖЭК №7. Пришёл по поводу задолженности."},
                {"Коммунальщик", "Платить будем?"}});
        Scenes.later(110, () -> options(sp));
    }

    private static void options(ServerPlayer sp) {
        MutableComponent pay = Component.literal("[Заплатить " + PAY_COST + " зол. слитков]").withStyle(s -> s.withColor(ChatFormatting.GREEN)
                .withClickEvent(new ClickEvent(ClickEvent.Action.RUN_COMMAND, "/ipoteka pay")).withHoverEvent(new HoverEvent(HoverEvent.Action.SHOW_TEXT, Component.literal("Скучно, но безопасно"))));
        MutableComponent no = Component.literal("[Я НЕ БУДУ ПЛАТИТЬ]").withStyle(s -> s.withColor(ChatFormatting.RED).withBold(true)
                .withClickEvent(new ClickEvent(ClickEvent.Action.RUN_COMMAND, "/ipoteka refuse")).withHoverEvent(new HoverEvent(HoverEvent.Action.SHOW_TEXT, Component.literal("Дом станет физичным. Позвонят экскаватору."))));
        MutableComponent talk = Component.literal("[Поговорить]").withStyle(s -> s.withColor(ChatFormatting.YELLOW)
                .withClickEvent(new ClickEvent(ClickEvent.Action.RUN_COMMAND, "/ipoteka talk")));
        sp.sendSystemMessage(Component.literal("  ").append(pay).append(Component.literal("  ")).append(no).append(Component.literal("  ")).append(talk));
    }

    private static final String[] SMALLTALK = {
            "Знаете, тут по закону полагается платить. Я не придумал, я просто передаю.",
            "Мой дед говорил: коммуналка — это как море, только платить надо за воду.",
            "У меня ипотека тоже. Я сюда на работу устроился из-за неё. Замкнутый круг.",
            "А вот экскаватор у нас новый. Любит работу. Особенно сносить.",
            "Вы не подумайте, я не злой. Я просто в жёлтой жилетке."};

    public static void talk(ServerPlayer sp) {
        int st = data(sp).getInt("state");
        if (st != 2) { Scenes.say(sp, "Коммунальщик", st == 3 ? "Мне с вами нельзя, я в процессе сноса." : "Я вас не знаю. Вы не должник. Пока."); return; }
        Scenes.say(sp, "Коммунальщик", SMALLTALK[sp.getRandom().nextInt(SMALLTALK.length)]);
        options(sp);
    }

    public static void pay(ServerPlayer sp) {
        CompoundTag d = data(sp);
        if (d.getInt("state") != 2 && d.getInt("state") != 1) { red(sp, "Платить нечего. Пока."); return; }
        int have = 0;
        for (int i = 0; i < sp.getInventory().getContainerSize(); i++) { ItemStack s = sp.getInventory().getItem(i); if (s.is(Items.GOLD_INGOT)) have += s.getCount(); }
        if (have < PAY_COST && !sp.getAbilities().instabuild) { red(sp, "Нужно " + PAY_COST + " золотых слитков. У вас " + have + ". Может, всё-таки отказаться?"); return; }
        if (!sp.getAbilities().instabuild) {
            int left = PAY_COST;
            for (int i = 0; i < sp.getInventory().getContainerSize() && left > 0; i++) {
                ItemStack s = sp.getInventory().getItem(i);
                if (s.is(Items.GOLD_INGOT)) { int n = Math.min(left, s.getCount()); s.shrink(n); left -= n; }
            }
        }
        d.putInt("state", 1); d.putInt("timer", PERIOD); d.putInt("payments", d.getInt("payments") + 1);
        clearWorkers(sp);
        Quests.grant(sp, "paid");
        Scenes.say(sp, "Коммунальщик", "Спасибо. Платёж №" + d.getInt("payments") + ". Осталось всего 359. Хорошего дня!");
    }

    public static void refuse(ServerPlayer sp) {
        CompoundTag d = data(sp);
        int st = d.getInt("state");
        if (st != 1 && st != 2) { red(sp, "Отказываться не от чего: ипотеки нет."); return; }
        d.putInt("state", 3);
        BlockPos home = home(d);
        ServerLevel sl = sp.serverLevel();
        Quests.grant(sp, "refused");
        Scenes.title(sp, "§cВЫ НЕ БУДЕТЕ ПЛАТИТЬ", "§7Коммунальщик достаёт рацию");
        Scenes.script(sp, 50, new String[][]{
                {"Вы", "Я. Не. Буду. Платить."},
                {"Коммунальщик", "Вы же понимаете, что дом тогда юридически станет... физичным?"},
                {"Вы", "Пусть."},
                {"Коммунальщик", "Алло, диспетчер? Выпускайте «Экскаватор ЖКХ». Под снос. Да, как обычно."},
                {"Диктор", "С этой секунды ваш дом подчиняется законам физики."}});
        Scenes.later(50 * 5, () -> makePhysical(sl, home));
        Scenes.later(50 * 5 + 100, () -> spawnExcavator(sp, sl, home));
        Scenes.later(50 * 5 + 160, () -> Scenes.say(sp, "Экскаватор", "*рычание гидравлики*"));
    }

    private static boolean natural(BlockState s) {
        return s.is(BlockTags.DIRT) || s.is(BlockTags.BASE_STONE_OVERWORLD) || s.is(BlockTags.SAND) || s.is(BlockTags.LEAVES) || s.is(BlockTags.SNOW);
    }

    /** Дом (куб 11x11, 7 в высоту) перестаёт быть статичным: каждый блок взлетает и падает. */
    private static void makePhysical(ServerLevel sl, BlockPos home) {
        RandomSource r = sl.random; int n = 0;
        for (int y = 6; y >= 0; y--) for (int dx = -5; dx <= 5; dx++) for (int dz = -5; dz <= 5; dz++) {
            if (n >= 700) break;
            BlockPos p = home.offset(dx, y, dz);
            BlockState s = sl.getBlockState(p);
            if (s.isAir() || s.getDestroySpeed(sl, p) < 0 || natural(s) || !s.getFluidState().isEmpty()) continue;
            if (sl.getBlockEntity(p) != null) { sl.destroyBlock(p, true); continue; }
            FallingBlockEntity fb = FallingBlockEntity.fall(sl, p, s);
            fb.setDeltaMovement((r.nextDouble() - .5) * .6, .3 + r.nextDouble() * .5, (r.nextDouble() - .5) * .6);
            fb.hurtMarked = true; n++;
        }
        sl.playSound(null, home, SoundEvents.ANVIL_LAND, SoundSource.BLOCKS, 2f, 0.4f);
        sl.sendParticles(ParticleTypes.EXPLOSION_EMITTER, home.getX() + .5, home.getY() + 2, home.getZ() + .5, 4, 3, 1, 3, 0);
    }

    private static void spawnExcavator(ServerPlayer sp, ServerLevel sl, BlockPos home) {
        ExcavatorEntity e = new ExcavatorEntity(ModEntities.EXCAVATOR.get(), sl);
        BlockPos at = sl.getHeightmapPos(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, home.offset(16, 0, 0));
        e.moveTo(at.getX() + .5, at.getY(), at.getZ() + .5, 90, 0);
        e.init(sp.getUUID(), home);
        sl.addFreshEntity(e);
        clearWorkers(sp);
    }

    /** Экскаватор закончил: у игрока теперь квартира. */
    public static void onEvicted(MinecraftServer server, UUID owner) {
        if (server == null || owner == null) return;
        ServerPlayer sp = server.getPlayerList().getPlayer(owner);
        if (sp == null) return;
        CompoundTag d = data(sp);
        d.putInt("state", 0); d.putInt("evicted", d.getInt("evicted") + 1);
        Quests.grant(sp, "evicted");
        Scenes.title(sp, "§aВАМ ВЫДАНА КВАРТИРА", "§75 этажей, лифта нет, лестница-стремянка есть");
        Scenes.script(sp, 50, new String[][]{
                {"Коммунальщик", "Вот ваша новая квартира. Хрущёвка. Не благодарите."},
                {"Коммунальщик", "Кстати, в подарок от застройщика сундук на первом этаже. Там листы и сварка."},
                {"Диктор", "Совет: стальные листы, сварка, пушка, и никаких больше коммунальщиков. Завод: /ipoteka zavod"}});
    }

    private static void clearWorkers(ServerPlayer sp) {
        sp.serverLevel().getEntitiesOfClass(UtilityWorkerEntity.class, sp.getBoundingBox().inflate(64)).forEach(w -> w.discard());
    }

    public static void status(ServerPlayer sp) {
        CompoundTag d = data(sp);
        String[] names = {"ипотеки нет", "идёт отсчёт до визита", "коммунальщик ждёт ответа", "идёт снос"};
        sp.sendSystemMessage(Component.literal("Статус: " + names[Math.min(3, d.getInt("state"))] + " | платежей: " + d.getInt("payments") + " | до визита: " + (d.getInt("timer") / 20) + " с"));
    }
}
