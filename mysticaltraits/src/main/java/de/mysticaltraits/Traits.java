package de.mysticaltraits;

import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.CustomData;
import net.minecraft.world.level.block.CropBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.saveddata.SavedData;

/** Speichert Wachstum und Ertrag je Pflanzenposition. */
public class Traits extends SavedData {
    public static final int MAX = 5;
    private final CompoundTag data;

    private Traits(CompoundTag data) { this.data = data; }

    public static Traits of(ServerLevel level) {
        return level.getDataStorage().computeIfAbsent(new SavedData.Factory<>(
                () -> new Traits(new CompoundTag()),
                (tag, reg) -> new Traits(tag.getCompound("crops"))), "mysticaltraits");
    }

    @Override
    public CompoundTag save(CompoundTag tag, HolderLookup.Provider reg) {
        tag.put("crops", data.copy());
        return tag;
    }

    public static boolean isCrop(BlockState state) {
        return state.getBlock() instanceof CropBlock
                && BuiltInRegistries.BLOCK.getKey(state.getBlock()).getNamespace().equals("mysticalagriculture");
    }

    public int[] get(BlockPos pos) {
        int[] v = data.getIntArray(Long.toString(pos.asLong()));
        return v.length == 2 ? v.clone() : new int[] {0, 0};
    }

    public void set(BlockPos pos, int[] v) {
        String key = Long.toString(pos.asLong());
        if (v[0] == 0 && v[1] == 0) data.remove(key);
        else data.putIntArray(key, v);
        setDirty();
    }

    public static int[] read(ItemStack stack) {
        CompoundTag t = stack.getOrDefault(DataComponents.CUSTOM_DATA, CustomData.EMPTY).copyTag();
        return new int[] {t.getInt("mt_growth"), t.getInt("mt_yield")};
    }

    public static void write(ItemStack stack, int[] v) {
        if (v[0] == 0 && v[1] == 0) return;
        CustomData.update(DataComponents.CUSTOM_DATA, stack, t -> {
            t.putInt("mt_growth", v[0]);
            t.putInt("mt_yield", v[1]);
        });
    }
}
