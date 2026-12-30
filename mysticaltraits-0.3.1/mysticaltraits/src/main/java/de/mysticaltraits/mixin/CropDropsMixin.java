package de.mysticaltraits.mixin;

import de.mysticaltraits.Traits;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.CropBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.storage.loot.LootParams;
import net.minecraft.world.level.storage.loot.parameters.LootContextParams;
import net.minecraft.world.phys.Vec3;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Pseudo
@Mixin(targets = {
        "com.blakebr0.mysticalagriculture.block.MysticalCropBlock",
        "com.blakebr0.mysticalagriculture.block.InferiumCropBlock"
}, remap = false)
public class CropDropsMixin {
    @Inject(method = "getDrops", at = @At("RETURN"), cancellable = true)
    private void mysticaltraits$drops(BlockState state, LootParams.Builder builder,
                                      CallbackInfoReturnable<List<ItemStack>> cir) {
        Vec3 origin = builder.getOptionalParameter(LootContextParams.ORIGIN);
        if (origin == null || !Traits.isCrop(state)) return;
        int[] v = Traits.of(builder.getLevel()).get(BlockPos.containing(origin));
        boolean mature = ((CropBlock) state.getBlock()).isMaxAge(state);
        List<ItemStack> drops = new ArrayList<>();
        for (ItemStack original : cir.getReturnValue()) {
            ItemStack stack = original.copy();
            String path = BuiltInRegistries.ITEM.getKey(stack.getItem()).getPath();
            if (stack.getItem() instanceof BlockItem item && item.getBlock() == state.getBlock()) {
                Traits.write(stack, v);
            } else if (mature && path.endsWith("_essence") && !path.equals("fertilized_essence")
                    && builder.getLevel().random.nextFloat() < v[1] * 0.2f) {
                stack.grow(1);
            }
            drops.add(stack);
        }
        cir.setReturnValue(drops);
    }
}
