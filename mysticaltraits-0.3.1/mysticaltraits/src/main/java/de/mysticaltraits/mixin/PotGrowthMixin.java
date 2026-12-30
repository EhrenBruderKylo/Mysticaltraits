package de.mysticaltraits.mixin;

import de.mysticaltraits.PotHooks;
import net.minecraft.world.level.Level;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Coerce;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Pseudo
@Mixin(targets = "net.darkhax.botanypots.common.impl.Helpers", remap = false)
public class PotGrowthMixin {
    @Inject(method = "getRequiredGrowthTicks", at = @At("RETURN"), cancellable = true)
    private static void mysticaltraits$ticks(@Coerce Object context, Level level, @Coerce Object crop,
            @Coerce Object soil, CallbackInfoReturnable<Integer> cir) {
        cir.setReturnValue(PotHooks.growthTicks(context, cir.getReturnValueI()));
    }
}
