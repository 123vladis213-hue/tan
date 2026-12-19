package ru.meme.ipoteka.block;

import com.mojang.serialization.MapCodec;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.ItemInteractionResult;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.level.block.state.properties.IntegerProperty;
import net.minecraft.world.phys.BlockHitResult;
import ru.meme.ipoteka.entity.TankEntity;
import ru.meme.ipoteka.logic.Quests;
import ru.meme.ipoteka.registry.ModEntities;
import ru.meme.ipoteka.registry.ModItems;

/** Сварочный стенд. Лист стали -> сварка (5 раз) -> 8 листов -> пушка -> ПКМ пустой рукой = танк. */
public class TankFactoryBlock extends Block {
    public static final MapCodec<TankFactoryBlock> CODEC = simpleCodec(TankFactoryBlock::new);
    public static final IntegerProperty SHEETS = IntegerProperty.create("sheets", 0, 8);
    public static final IntegerProperty CANNON = IntegerProperty.create("cannon", 0, 4);
    public static final IntegerProperty WELD = IntegerProperty.create("weld", 0, 4);
    public static final BooleanProperty PENDING = BooleanProperty.create("pending");

    public TankFactoryBlock(Properties p) {
        super(p);
        registerDefaultState(stateDefinition.any().setValue(SHEETS, 0).setValue(CANNON, 0).setValue(WELD, 0).setValue(PENDING, false));
    }

    @Override protected MapCodec<? extends Block> codec() { return CODEC; }
    @Override protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> b) { b.add(SHEETS, CANNON, WELD, PENDING); }

    private static void msg(Player p, String s) { p.displayClientMessage(Component.literal(s), true); }

    @Override
    protected ItemInteractionResult useItemOn(ItemStack stack, BlockState st, Level lv, BlockPos pos, Player pl, InteractionHand hand, BlockHitResult hit) {
        Item it = stack.getItem();
        boolean ours = it == ModItems.STEEL_SHEET.get() || it == ModItems.WELDING_TORCH.get() || it instanceof ModItems.CannonItem;
        if (!ours) return ItemInteractionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION;
        if (lv.isClientSide) return ItemInteractionResult.SUCCESS;
        ServerLevel sl = (ServerLevel) lv;
        int sheets = st.getValue(SHEETS), weld = st.getValue(WELD), cannon = st.getValue(CANNON);
        boolean pending = st.getValue(PENDING);

        if (it == ModItems.STEEL_SHEET.get()) {
            if (pending) msg(pl, "Лист уже приложен. Бери сварку и вари!");
            else if (sheets >= 8) msg(pl, "Корпус готов (8/8). Ставь пушку.");
            else {
                if (!pl.getAbilities().instabuild) stack.shrink(1);
                lv.setBlock(pos, st.setValue(PENDING, true), 3);
                lv.playSound(null, pos, SoundEvents.ANVIL_PLACE, SoundSource.BLOCKS, 0.8f, 1.2f);
                msg(pl, "Лист приложен. Теперь приваривай (ПКМ сварочным аппаратом).");
            }
        } else if (it == ModItems.WELDING_TORCH.get()) {
            if (!pending) { msg(pl, "Нечего варить. Сначала приложи стальной лист."); return ItemInteractionResult.CONSUME; }
            stack.hurtAndBreak(1, pl, LivingEntity.getSlotForHand(hand));
            sl.sendParticles(ParticleTypes.ELECTRIC_SPARK, pos.getX() + .5, pos.getY() + 1.0, pos.getZ() + .5, 18, .35, .2, .35, .15);
            sl.sendParticles(ParticleTypes.FLAME, pos.getX() + .5, pos.getY() + 1.0, pos.getZ() + .5, 4, .2, .1, .2, .02);
            lv.playSound(null, pos, SoundEvents.FLINTANDSTEEL_USE, SoundSource.BLOCKS, 1f, 0.6f);
            if (weld + 1 >= 5) {
                lv.setBlock(pos, st.setValue(WELD, 0).setValue(PENDING, false).setValue(SHEETS, sheets + 1), 3);
                lv.playSound(null, pos, SoundEvents.ANVIL_USE, SoundSource.BLOCKS, 0.7f, 1.5f);
                msg(pl, "Лист приварен! Корпус: " + (sheets + 1) + "/8");
            } else {
                lv.setBlock(pos, st.setValue(WELD, weld + 1), 3);
                msg(pl, "Сварка: " + (weld + 1) + "/5 (держи ровно!)");
            }
        } else if (it instanceof ModItems.CannonItem c) {
            if (sheets < 8) msg(pl, "Сначала приварь корпус (8 листов). Пушку на соплях не повесишь.");
            else if (cannon > 0) msg(pl, "Пушка уже стоит: " + ModItems.CAL[cannon - 1] + " мм");
            else {
                if (!pl.getAbilities().instabuild) stack.shrink(1);
                lv.setBlock(pos, st.setValue(CANNON, ModItems.calIndex(c.caliber)), 3);
                lv.playSound(null, pos, SoundEvents.ANVIL_USE, SoundSource.BLOCKS, 1f, 0.5f);
                msg(pl, "Пушка " + c.caliber + " мм установлена! ПКМ пустой рукой = сборка танка.");
            }
        }
        return ItemInteractionResult.SUCCESS;
    }

    @Override
    protected InteractionResult useWithoutItem(BlockState st, Level lv, BlockPos pos, Player pl, BlockHitResult hit) {
        if (lv.isClientSide) return InteractionResult.SUCCESS;
        int sheets = st.getValue(SHEETS), cannon = st.getValue(CANNON);
        if (sheets >= 8 && cannon > 0) {
            TankEntity tank = new TankEntity(ModEntities.TANK.get(), lv);
            tank.setCaliber(ModItems.CAL[cannon - 1]);
            tank.moveTo(pos.getX() + .5, pos.getY() + 1.0, pos.getZ() + .5, pl.getYRot(), 0);
            lv.addFreshEntity(tank);
            lv.setBlock(pos, defaultBlockState(), 3);
            lv.playSound(null, pos, SoundEvents.ANVIL_LAND, SoundSource.BLOCKS, 1f, 0.7f);
            ((ServerLevel) lv).sendParticles(ParticleTypes.CLOUD, pos.getX() + .5, pos.getY() + 1.5, pos.getZ() + .5, 30, 1, .5, 1, .05);
            msg(pl, "ТАНК СОБРАН! ПКМ по нему чтобы сесть. Снаряды держи в руке, ПКМ = выстрел.");
            if (pl instanceof ServerPlayer sp) Quests.grant(sp, "tank");
        } else {
            msg(pl, "Корпус: " + sheets + "/8, лист " + (st.getValue(PENDING) ? "приложен" : "нет") + ", пушка: " + (cannon > 0 ? ModItems.CAL[cannon - 1] + " мм" : "нет"));
        }
        return InteractionResult.SUCCESS;
    }
}
