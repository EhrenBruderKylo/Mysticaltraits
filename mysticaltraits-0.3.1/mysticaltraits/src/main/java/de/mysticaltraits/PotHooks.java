package de.mysticaltraits;

import java.lang.reflect.Method;
import java.util.HashMap;
import java.util.Map;
import java.util.function.Consumer;
import net.minecraft.core.BlockPos;
import net.minecraft.core.GlobalPos;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.ItemLike;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;

/** Verbindet die Werte mit Botany Pots. */
public final class PotHooks {
    private static final Map<GlobalPos, Long> LAST_ROLL = new HashMap<>();

    public static ItemStack seed(Object context) {
        return item(context, "getSeedItem");
    }

    private static ItemStack item(Object context, String name) {
        try {
            Method m = Class.forName("net.darkhax.botanypots.common.api.context.BotanyPotContext")
                    .getMethod(name);
            return (ItemStack) m.invoke(context);
        } catch (ReflectiveOperationException ex) {
            throw new IllegalStateException(ex);
        }
    }

    private static Block mysticalBlock(ItemStack seed) {
        if (seed.getItem() instanceof BlockItem item && Traits.isCrop(item.getBlock().defaultBlockState())) {
            return item.getBlock();
        }
        return null;
    }

    /** Wachstum 5 bedeutet doppelte Geschwindigkeit. */
    public static int growthTicks(Object context, int ticks) {
        ItemStack seed = seed(context);
        if (mysticalBlock(seed) == null) return ticks;
        return Math.max(1, Math.round(ticks / (1f + 0.2f * Traits.read(seed)[0])));
    }

    public static void harvest(Object crop, Object context, Level level, Consumer<ItemStack> out, BlockPos pos) {
        ItemStack seed = seed(context);
        Block block = mysticalBlock(seed);
        int[] v = Traits.read(seed);
        if (block == null) {
            invokeHarvest(crop, context, level, out);
            return;
        }
        Object mystical = call(block, "getCrop");
        Item essence = ((ItemLike) call(mystical, "getEssenceItem")).asItem();
        // Essenz aus dem Topf verwerfen, Samen und Fertilized Essence behalten.
        invokeHarvest(crop, context, level, drop -> {
            if (drop.getItem() == essence) return;
            ItemStack stack = drop.copy();
            if (stack.getItem() == seed.getItem()) Traits.write(stack, v);
            out.accept(stack);
        });
        // Pro Ernte nur einmal, wie bei einer Pflanze auf Farmland.
        GlobalPos key = GlobalPos.of(level.dimension(), pos.immutable());
        Long last = LAST_ROLL.put(key, level.getGameTime());
        if (level.isClientSide || (last != null && last == level.getGameTime())) return;
        // 4 bis 6 Essenz; hoeherer Ertrag verschiebt das Ergebnis nach oben.
        int count = 4 + level.random.nextInt(2);
        if (level.random.nextFloat() < v[1] * 0.2f) count++;
        out.accept(new ItemStack(essence, count));
        improve(level, pos, seed, block);
    }

    private static Object call(Object target, String name, Object... args) {
        try {
            for (Method m : target.getClass().getMethods()) {
                if (m.getName().equals(name) && m.getParameterCount() == args.length) {
                    return m.invoke(target, args);
                }
            }
            throw new IllegalStateException(name + " nicht gefunden");
        } catch (ReflectiveOperationException ex) {
            throw new IllegalStateException(ex);
        }
    }

    private static void invokeHarvest(Object crop, Object context, Level level, Consumer<ItemStack> out) {
        try {
            for (Method m : Class.forName("net.darkhax.botanypots.common.api.data.recipes.crop.Crop").getMethods()) {
                if (m.getName().equals("onHarvest") && m.getParameterCount() == 3) {
                    m.invoke(crop, context, level, out);
                    return;
                }
            }
            throw new IllegalStateException("onHarvest nicht gefunden");
        } catch (ReflectiveOperationException ex) {
            throw new IllegalStateException(ex);
        }
    }

    /** Ein Wurf pro Ernte, entspricht sieben Wachstumsschritten auf dem Feld. */
    private static void improve(Level level, BlockPos pos, ItemStack seed, Block block) {
        float step = Math.max(0.01f, 0.07f - 0.01f * MysticalTraits.tier(block));
        if (level.random.nextFloat() >= 1 - Math.pow(1 - step, 7)) return;
        int[] v = Traits.read(seed);
        int i = level.random.nextInt(2);
        if (v[i] >= Traits.MAX) i = 1 - i;
        if (v[i] >= Traits.MAX) return;
        v[i]++;
        Traits.write(seed, v);
        level.blockEntityChanged(pos);
        BlockState state = level.getBlockState(pos);
        level.sendBlockUpdated(pos, state, state, 3);
    }
}
