package net.yiran.ae_tetra.ae;

import appeng.api.storage.cells.ICellHandler;
import appeng.api.storage.cells.ISaveProvider;
import appeng.api.storage.cells.StorageCell;
import net.minecraft.world.item.ItemStack;
import org.jetbrains.annotations.Nullable;

public class TetraCellHandler implements ICellHandler {
    public static TetraCellHandler INSTANCE = new TetraCellHandler();

    @Override
    public boolean isCell(ItemStack itemStack) {
        return TetraCellInventory.isCell(itemStack);
    }

    @Override
    public @Nullable StorageCell getCellInventory(ItemStack itemStack, @Nullable ISaveProvider iSaveProvider) {
        return TetraCellInventory.createInventory(itemStack, iSaveProvider);
    }

}
