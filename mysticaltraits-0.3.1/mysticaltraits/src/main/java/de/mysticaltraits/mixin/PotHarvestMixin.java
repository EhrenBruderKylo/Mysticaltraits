package de.mysticaltraits.mixin;

import de.mysticaltraits.PotHooks;
import java.util.function.Consumer;
import net.minecraft.core.BlockPos;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Coerce;
import org.spongepowered.asm.mixin.injection.Redirect;

/** Ernte per Trichtertopf. */
@Pseudo
@Mixin(targets = "net.darkhax.botanypots.common.impl.block.entity.BotanyPotBlockEntity", remap = false)
public class PotHarvestMixin {
    @Redirect(method = "tickPot", at = @At(value = "INVOKE", target = "Lnet/darkhax/botanypots/common/api/data/recipes/crop/Crop;onHarvest(Lnet/darkhax/botanypots/common/api/context/BotanyPotContext;Lnet/minecraft/world/level/Level;Ljava/util/function/Consumer;)V"))
    private static void mysticaltraits$harvest(@Coerce Object crop, @Coerce Object context, Level level,
            Consumer<ItemStack> out, Level potLevel, BlockPos pos) {
        PotHooks.harvest(crop, context, level, out, pos);
    }
}
