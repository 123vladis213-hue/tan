package ru.meme.ipoteka.registry;

import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.food.FoodProperties;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.*;
import net.minecraft.world.level.Level;
import net.minecraftforge.registries.*;
import ru.meme.ipoteka.IpotekaMod;
import ru.meme.ipoteka.entity.TankEntity;
import ru.meme.ipoteka.logic.MortgageManager;

import java.util.LinkedHashMap;
import java.util.Map;

public class ModItems {
    public static final DeferredRegister<Item> ITEMS = DeferredRegister.create(ForgeRegistries.ITEMS, IpotekaMod.MODID);
    public static final int[] CAL = {45, 76, 122, 152};

    public static final RegistryObject<Item> MORTGAGE_CONTRACT = ITEMS.register("mortgage_contract", () -> new ContractItem(new Item.Properties().stacksTo(1)));
    public static final RegistryObject<Item> STEEL_SHEET = ITEMS.register("steel_sheet", () -> new Item(new Item.Properties()));
    public static final RegistryObject<Item> WELDING_TORCH = ITEMS.register("welding_torch", () -> new Item(new Item.Properties().durability(200)));
    public static final RegistryObject<Item> SCRAP_METAL = ITEMS.register("scrap_metal", () -> new Item(new Item.Properties()));
    public static final RegistryObject<Item> ARMOR_CHUNK = ITEMS.register("armor_chunk", () -> new Item(new Item.Properties()));
    public static final RegistryObject<Item> CREW_HELMET = ITEMS.register("crew_helmet", () -> new Item(new Item.Properties().stacksTo(1)));
    public static final RegistryObject<Item> CREW_GLOVE = ITEMS.register("crew_glove", () -> new Item(new Item.Properties().stacksTo(1)));
    public static final RegistryObject<Item> CREW_SANDWICH = ITEMS.register("crew_sandwich",
            () -> new Item(new Item.Properties().food(new FoodProperties.Builder().nutrition(8).saturationModifier(0.8f).build())));
    public static final RegistryObject<Item> TANK_FACTORY = ITEMS.register("tank_factory",
            () -> new BlockItem(ModBlocks.TANK_FACTORY.get(), new Item.Properties()));

    public static final Map<Integer, RegistryObject<Item>> SHELLS = new LinkedHashMap<>();
    public static final Map<Integer, RegistryObject<Item>> CANNONS = new LinkedHashMap<>();
    static {
        for (int c : CAL) {
            SHELLS.put(c, ITEMS.register("shell_" + c, () -> new ShellItem(c, new Item.Properties().stacksTo(16))));
            CANNONS.put(c, ITEMS.register("cannon_" + c, () -> new CannonItem(c, new Item.Properties().stacksTo(1))));
        }
    }

    public static int calIndex(int cal) { for (int i = 0; i < CAL.length; i++) if (CAL[i] == cal) return i + 1; return 1; }

    public static class ContractItem extends Item {
        public ContractItem(Properties p) { super(p); }
        @Override public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
            ItemStack s = player.getItemInHand(hand);
            if (!level.isClientSide && player instanceof ServerPlayer sp) {
                if (MortgageManager.sign(sp) && !player.getAbilities().instabuild) s.shrink(1);
            }
            return InteractionResultHolder.sidedSuccess(s, level.isClientSide);
        }
    }

    public static class CannonItem extends Item {
        public final int caliber;
        public CannonItem(int caliber, Properties p) { super(p); this.caliber = caliber; }
    }

    public static class ShellItem extends Item {
        public final int caliber;
        public ShellItem(int caliber, Properties p) { super(p); this.caliber = caliber; }
        @Override public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
            ItemStack s = player.getItemInHand(hand);
            if (player.getVehicle() instanceof TankEntity tank) {
                if (!level.isClientSide && tank.fire(player, caliber)) {
                    if (!player.getAbilities().instabuild) s.shrink(1);
                    player.getCooldowns().addCooldown(this, tank.reloadTicks());
                }
                return InteractionResultHolder.sidedSuccess(s, level.isClientSide);
            }
            return InteractionResultHolder.pass(s);
        }
    }
}
