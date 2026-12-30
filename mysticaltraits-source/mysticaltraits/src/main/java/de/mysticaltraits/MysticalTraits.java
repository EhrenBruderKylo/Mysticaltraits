package de.mysticaltraits;

import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Block;
import net.neoforged.fml.common.Mod;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.entity.player.ItemTooltipEvent;
import net.neoforged.neoforge.event.level.BlockEvent;
import net.neoforged.neoforge.event.level.block.CropGrowEvent;

@Mod("mysticaltraits")
public class MysticalTraits {
    public MysticalTraits() {
        NeoForge.EVENT_BUS.addListener(this::onPlace);
        NeoForge.EVENT_BUS.addListener(this::beforeGrow);
        NeoForge.EVENT_BUS.addListener(this::afterGrow);
        NeoForge.EVENT_BUS.addListener(this::tooltip);
    }

    private void onPlace(BlockEvent.EntityPlaceEvent e) {
        if (!(e.getLevel() instanceof ServerLevel level) || !Traits.isCrop(e.getPlacedBlock())) return;
        int[] v = {0, 0};
        if (e.getEntity() instanceof Player player) {
            for (InteractionHand hand : InteractionHand.values()) {
                ItemStack stack = player.getItemInHand(hand);
                if (stack.getItem() instanceof BlockItem item && item.getBlock() == e.getPlacedBlock().getBlock()) {
                    v = Traits.read(stack);
                    break;
                }
            }
        }
        Traits.of(level).set(e.getPos(), v);
    }

    /** Jede Wachstumsstufe gibt 8 % Chance auf sicheres Wachsen. */
    private void beforeGrow(CropGrowEvent.Pre e) {
        if (!(e.getLevel() instanceof ServerLevel level) || !Traits.isCrop(e.getState())) return;
        int growth = Traits.of(level).get(e.getPos())[0];
        if (e.getResult() == CropGrowEvent.Pre.Result.DEFAULT && level.random.nextFloat() < growth * 0.08f) {
            e.setResult(CropGrowEvent.Pre.Result.GROW);
        }
    }

    private void afterGrow(CropGrowEvent.Post e) {
        if (!(e.getLevel() instanceof ServerLevel level) || !Traits.isCrop(e.getState())) return;
        float chance = Math.max(0.01f, 0.07f - 0.01f * tier(e.getState().getBlock()));
        if (level.random.nextFloat() >= chance) return;
        Traits traits = Traits.of(level);
        int[] v = traits.get(e.getPos());
        int i = level.random.nextInt(2);
        if (v[i] >= Traits.MAX) i = 1 - i;
        if (v[i] < Traits.MAX) {
            v[i]++;
            traits.set(e.getPos(), v);
        }
    }

    private static int tier(Block block) {
        try {
            Object crop = block.getClass().getMethod("getCrop").invoke(block);
            Object tier = crop.getClass().getMethod("getTier").invoke(crop);
            return (int) tier.getClass().getMethod("getValue").invoke(tier);
        } catch (ReflectiveOperationException ex) {
            return 1;
        }
    }

    private void tooltip(ItemTooltipEvent e) {
        int[] v = Traits.read(e.getItemStack());
        if (v[0] == 0 && v[1] == 0) return;
        e.getToolTip().add(Component.literal("Wachstum: " + v[0] + "/" + Traits.MAX));
        e.getToolTip().add(Component.literal("Ertrag: " + v[1] + "/" + Traits.MAX));
    }
}
