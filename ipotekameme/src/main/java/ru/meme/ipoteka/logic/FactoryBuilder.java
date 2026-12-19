package ru.meme.ipoteka.logic;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.*;
import net.minecraft.world.level.block.entity.ChestBlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import ru.meme.ipoteka.registry.ModBlocks;
import ru.meme.ipoteka.registry.ModItems;

/** Танковый завод 21x13x8: три сварочных стенда, наковальни, склад с листами, пушками и снарядами. */
public final class FactoryBuilder {
    private FactoryBuilder() {}
    static final int W = 21, D = 13, H = 8;

    public static void build(ServerLevel l, BlockPos o) {
        BlockState air = Blocks.AIR.defaultBlockState();
        for (int x = 0; x < W; x++) for (int y = 0; y < H; y++) for (int z = 0; z < D; z++) {
            boolean wallX = x == 0 || x == W - 1, wallZ = z == 0 || z == D - 1;
            BlockState s = air;
            if (y == 0) {
                boolean stripe = (x == 1 || x == W - 2 || z == 1 || z == D - 2);
                s = stripe ? (((x + z) / 2) % 2 == 0 ? Blocks.YELLOW_CONCRETE : Blocks.BLACK_CONCRETE).defaultBlockState() : Blocks.POLISHED_ANDESITE.defaultBlockState();
            } else if (y == H - 1) {
                s = (x % 5 == 2 && z % 4 == 2) ? Blocks.SEA_LANTERN.defaultBlockState() : Blocks.SMOOTH_STONE.defaultBlockState();
            } else if (wallX || wallZ) {
                boolean pillar = (x % 5 == 0 && wallZ) || (z % 6 == 0 && wallX) || x == 0 && z == 0;
                s = pillar ? Blocks.IRON_BLOCK.defaultBlockState() : Blocks.STONE_BRICKS.defaultBlockState();
                if ((y == 4 || y == 5) && !pillar) s = Blocks.IRON_BARS.defaultBlockState();
                if (z == 0 && x >= 8 && x <= 12 && y <= 5) s = air;      // ворота
            } else if (y == 6 && z == 6) {
                s = Blocks.IRON_BARS.defaultBlockState();                // рельса крана
            }
            l.setBlock(o.offset(x, y, z), s, 3);
        }
        for (int x : new int[]{4, 10, 16}) {
            l.setBlock(o.offset(x, 1, 6), ModBlocks.TANK_FACTORY.get().defaultBlockState(), 3);
            l.setBlock(o.offset(x, 1, 3), Blocks.ANVIL.defaultBlockState(), 3);
            l.setBlock(o.offset(x + 2, 1, 9), Blocks.GRINDSTONE.defaultBlockState(), 3);
        }
        l.setBlock(o.offset(2, 1, 2), Blocks.BLAST_FURNACE.defaultBlockState(), 3);
        l.setBlock(o.offset(18, 1, 2), Blocks.SMITHING_TABLE.defaultBlockState(), 3);
        l.setBlock(o.offset(19, 1, 2), Blocks.CRAFTING_TABLE.defaultBlockState(), 3);
        stock(l, o.offset(3, 1, D - 2), new ItemStack[]{new ItemStack(ModItems.STEEL_SHEET.get(), 64), new ItemStack(ModItems.STEEL_SHEET.get(), 64), new ItemStack(ModItems.WELDING_TORCH.get()), new ItemStack(ModItems.WELDING_TORCH.get())});
        ItemStack[] cannons = new ItemStack[4]; ItemStack[] shells = new ItemStack[4];
        for (int i = 0; i < 4; i++) { cannons[i] = new ItemStack(ModItems.CANNONS.get(ModItems.CAL[i]).get()); shells[i] = new ItemStack(ModItems.SHELLS.get(ModItems.CAL[i]).get(), 16); }
        stock(l, o.offset(5, 1, D - 2), cannons);
        stock(l, o.offset(7, 1, D - 2), shells);
    }

    private static void stock(ServerLevel l, BlockPos p, ItemStack[] items) {
        l.setBlock(p, Blocks.CHEST.defaultBlockState().setValue(ChestBlock.FACING, Direction.NORTH), 3);
        if (l.getBlockEntity(p) instanceof ChestBlockEntity c) for (int i = 0; i < items.length; i++) c.setItem(i, items[i]);
    }
}
