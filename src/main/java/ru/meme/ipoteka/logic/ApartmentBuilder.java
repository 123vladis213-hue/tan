package ru.meme.ipoteka.logic;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.*;
import net.minecraft.world.level.block.entity.ChestBlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import ru.meme.ipoteka.registry.ModItems;

/** Пятиэтажная панельная хрущёвка 9x5, внутри стремянка, стол крафта, печь и сундук с подарком. */
public final class ApartmentBuilder {
    private ApartmentBuilder() {}

    public static void build(ServerLevel l, BlockPos home) {
        BlockPos o = home.offset(-4, -1, -2);
        BlockState air = Blocks.AIR.defaultBlockState(), wall = Blocks.LIGHT_GRAY_CONCRETE.defaultBlockState(),
                band = Blocks.WHITE_CONCRETE.defaultBlockState(), floor = Blocks.GRAY_CONCRETE.defaultBlockState(),
                glass = Blocks.GLASS.defaultBlockState(), base = Blocks.STONE_BRICKS.defaultBlockState(),
                ladder = Blocks.LADDER.defaultBlockState().setValue(LadderBlock.FACING, Direction.WEST);
        for (int x = 0; x <= 8; x++) for (int y = 0; y <= 15; y++) for (int z = 0; z <= 4; z++) {
            boolean edge = x == 0 || x == 8 || z == 0 || z == 4;
            BlockState s = air;
            if (y == 0) s = base;
            else if (y == 15) s = floor;
            else if (edge) {
                s = (y % 3 == 0) ? band : wall;
                boolean win = y % 3 == 2 && ((z == 0 || z == 4) && x % 2 == 0 && x > 0 && x < 8 || (x == 0 && z == 2));
                if (win) s = glass;
                if (z == 0 && x == 4 && (y == 1 || y == 2)) s = air;   // входная дверь
            } else if (y % 3 == 0) {
                s = (x == 7 && z == 2) ? air : floor;
                if (y > 0 && z == 2 && (x == 3 || x == 5)) s = Blocks.GLOWSTONE.defaultBlockState();
            }
            if (x == 7 && z == 2 && y >= 1 && y <= 14) s = ladder;
            l.setBlock(o.offset(x, y, z), s, 3);
        }
        l.setBlock(o.offset(2, 1, 2), Blocks.CRAFTING_TABLE.defaultBlockState(), 3);
        l.setBlock(o.offset(3, 1, 3), Blocks.FURNACE.defaultBlockState(), 3);
        BlockPos chest = o.offset(5, 1, 3);
        l.setBlock(chest, Blocks.CHEST.defaultBlockState().setValue(ChestBlock.FACING, Direction.NORTH), 3);
        if (l.getBlockEntity(chest) instanceof ChestBlockEntity c) {
            c.setItem(0, new ItemStack(Items.BREAD, 16));
            c.setItem(1, new ItemStack(ModItems.STEEL_SHEET.get(), 16));
            c.setItem(2, new ItemStack(ModItems.WELDING_TORCH.get()));
            c.setItem(3, new ItemStack(Items.IRON_INGOT, 24));
            c.setItem(4, new ItemStack(Items.GUNPOWDER, 16));
        }
    }
}
