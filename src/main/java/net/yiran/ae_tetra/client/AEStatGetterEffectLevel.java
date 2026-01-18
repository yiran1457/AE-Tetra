package net.yiran.ae_tetra.client;

import net.yiran.ae_tetra.ae.TetraModularCellItem;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import se.mickelus.tetra.effect.ItemEffect;
import se.mickelus.tetra.gui.stats.getter.StatGetterEffectLevel;

public class AEStatGetterEffectLevel extends StatGetterEffectLevel {
    public AEStatGetterEffectLevel(ItemEffect effect, double multiplier, double base) {
        super(effect, multiplier, base);
    }

    public AEStatGetterEffectLevel(ItemEffect effect, double multiplier) {
        super(effect, multiplier);
    }

    public AEStatGetterEffectLevel(ItemEffect effect) {
        super(effect);
    }

    /**
     * 仅ae物品显示
     */
    @Override
    public boolean shouldShow(Player player, ItemStack currentStack, ItemStack previewStack) {
        return currentStack.getItem() instanceof TetraModularCellItem;
    }
}
