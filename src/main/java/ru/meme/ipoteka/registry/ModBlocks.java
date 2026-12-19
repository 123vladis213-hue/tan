package ru.meme.ipoteka.registry;

import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.material.MapColor;
import net.minecraftforge.registries.*;
import ru.meme.ipoteka.IpotekaMod;
import ru.meme.ipoteka.block.TankFactoryBlock;

public class ModBlocks {
    public static final DeferredRegister<Block> BLOCKS = DeferredRegister.create(ForgeRegistries.BLOCKS, IpotekaMod.MODID);
    public static final RegistryObject<Block> TANK_FACTORY = BLOCKS.register("tank_factory",
            () -> new TankFactoryBlock(BlockBehaviour.Properties.of().mapColor(MapColor.METAL).strength(4f, 8f).sound(SoundType.METAL).lightLevel(s -> 7)));
}
