package net.yiran.ae_tetra.ae;

import appeng.api.config.FuzzyMode;
import appeng.api.config.IncludeExclude;
import appeng.api.stacks.AEKeyType;
import appeng.api.stacks.GenericStack;
import appeng.api.storage.cells.ICellWorkbenchItem;
import appeng.api.upgrades.IUpgradeInventory;
import appeng.api.upgrades.UpgradeInventories;
import appeng.api.upgrades.Upgrades;
import appeng.core.AEConfig;
import appeng.core.definitions.AEItems;
import appeng.core.localization.GuiText;
import appeng.core.localization.Tooltips;
import appeng.items.contents.CellConfig;
import appeng.items.storage.StorageCellTooltipComponent;
import appeng.util.ConfigInventory;
import net.yiran.ae_tetra.tetra.ItemEffects;
import com.google.common.collect.Multimap;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.inventory.tooltip.TooltipComponent;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;
import org.jetbrains.annotations.Nullable;
import se.mickelus.tetra.items.modular.IModularItem;
import se.mickelus.tetra.items.modular.ModularItem;
import se.mickelus.tetra.properties.AttributeHelper;

import java.util.*;

public class TetraModularCellItem extends ModularItem implements ICellWorkbenchItem {

    public TetraModularCellItem(Properties properties) {
        super(properties);
        this.majorModuleKeys = new String[]{"cell/core"};
        this.minorModuleKeys = new String[]{"cell/casing", "cell/storage"};
        this.requiredModules = new String[]{"cell/core", "cell/casing", "cell/storage"};


        String storageCellGroup = GuiText.StorageCells.getTranslationKey();

        Upgrades.add(AEItems.FUZZY_CARD, this, 1, storageCellGroup);
        Upgrades.add(AEItems.INVERTER_CARD, this, 1, storageCellGroup);
        Upgrades.add(AEItems.EQUAL_DISTRIBUTION_CARD, this, 1, storageCellGroup);
        Upgrades.add(AEItems.VOID_CARD, this, 1, storageCellGroup);
    }

    //= = = = = = = = = = = = = = = = = = = = = = = = =
    //  tetra 没有耐久，不会损坏，没有属性，不可打磨
    //= = = = = = = = = = = = = = = = = = = = = = = = =

    @Override
    public boolean canGainHoneProgress(ItemStack itemStack) {
        return false;
    }

    @Override
    public int getMaxDamage(ItemStack itemStack) {
        return 0;
    }

    @Override
    public boolean isBroken(int damage, int maxDamage) {
        return false;
    }

    @Override
    public boolean isBroken(ItemStack itemStack) {
        return false;
    }

    @Override
    public Multimap<Attribute, AttributeModifier> getAttributeModifiers(ItemStack itemStack) {
        return AttributeHelper.emptyMap;
    }

    @Override
    public ItemStack getDefaultInstance() {
        ItemStack itemStack = new ItemStack(this);
        IModularItem.putModuleInSlot(itemStack, "cell/casing", "cell/casing/basic", "cell_casing/iron");
        IModularItem.putModuleInSlot(itemStack, "cell/storage", "cell/storage/basic", "cell_storage/empty");
        return itemStack;
    }

    @Override
    public void appendHoverText(ItemStack stack, @Nullable Level world, List<Component> tooltip, TooltipFlag flag) {

        var handler = TetraCellInventory.createInventory(stack, null);
        if (handler == null) {
            return;
        }

        tooltip.add(Tooltips.bytesUsed(handler.getUsedBytes(), handler.getTotalBytes()));
        tooltip.add(Tooltips.typesUsed(handler.getStoredItemTypes(), handler.getTotalItemTypes()));

        if (handler.isPreformatted()) {
            var list = (handler.getPartitionListMode() == IncludeExclude.WHITELIST ? GuiText.Included
                    : GuiText.Excluded)
                    .text();

            if (handler.isFuzzy()) {
                tooltip.add(GuiText.Partitioned.withSuffix(" - ").append(list).append(" ").append(GuiText.Fuzzy.text()));
            } else {
                tooltip.add(
                        GuiText.Partitioned.withSuffix(" - ").append(list).append(" ").append(GuiText.Precise.text()));
            }
        }
        super.appendHoverText(stack, world, tooltip, flag);
    }

    @Override
    public Optional<TooltipComponent> getTooltipImage(ItemStack is) {
        var handler = TetraCellInventory.createInventory(is, null);
        if (handler == null) {
            return Optional.empty();
        }

        var upgradeStacks = new ArrayList<ItemStack>();
        if (AEConfig.instance().isTooltipShowCellUpgrades()) {
            for (var upgrade : handler.getUpgradesInventory()) {
                upgradeStacks.add(upgrade);
            }
        }

        // Find items with the highest stored amount
        boolean hasMoreContent;
        List<GenericStack> content;
        if (AEConfig.instance().isTooltipShowCellContent()) {
            content = new ArrayList<>();

            var maxCountShown = AEConfig.instance().getTooltipMaxCellContentShown();

            var availableStacks = handler.getAvailableStacks();
            for (var entry : availableStacks) {
                content.add(new GenericStack(entry.getKey(), entry.getLongValue()));
            }

            // Fill up with stacks from the filter if it's not inverted
            if (content.size() < maxCountShown && handler.getPartitionListMode() == IncludeExclude.WHITELIST) {
                var config = handler.getConfigInventory();
                for (int i = 0; i < config.size(); i++) {
                    var what = config.getKey(i);
                    if (what != null) {
                        // Don't add it twice
                        if (availableStacks.get(what) <= 0) {
                            content.add(new GenericStack(what, 0));
                        }
                    }
                    if (content.size() > maxCountShown) {
                        break; // Don't need to add filters beyond 6 (to determine if it has more than 5 below)
                    }
                }
            }

            // Sort by amount descending
            content.sort(Comparator.comparingLong(GenericStack::amount).reversed());

            hasMoreContent = content.size() > maxCountShown;
            if (content.size() > maxCountShown) {
                content.subList(maxCountShown, content.size()).clear();
            }
        } else {
            hasMoreContent = false;
            content = Collections.emptyList();
        }

        return Optional.of(new StorageCellTooltipComponent(
                upgradeStacks,
                content,
                hasMoreContent,
                true));
    }

    //= = = = = = = = = = = = = = = = = = = = = = = = =
    //  ae
    //= = = = = = = = = = = = = = = = = = = = = = = = =

    @Override
    public ConfigInventory getConfigInventory(ItemStack is) {
        return CellConfig.create(null, is);
    }

    @Override
    public FuzzyMode getFuzzyMode(ItemStack is) {
        String fz = is.getOrCreateTag().getString("FuzzyMode");
        if (fz.isEmpty()) {
            return FuzzyMode.IGNORE_ALL;
        } else {
            try {
                return FuzzyMode.valueOf(fz);
            } catch (Throwable var4) {
                return FuzzyMode.IGNORE_ALL;
            }
        }
    }

    @Override
    public void setFuzzyMode(ItemStack is, FuzzyMode fzMode) {
        is.getOrCreateTag().putString("FuzzyMode", fzMode.name());
    }

    @Override
    public IUpgradeInventory getUpgrades(ItemStack is) {
        return UpgradeInventories.forItem(is, 4);
    }

    public int getBytesPerType(ItemStack i) {
        //return (int) (getBytes(i) / 128);
        //移除类型字节占用，但是不能为0
        return 1;
    }

    public long getBytes(ItemStack i) {
        return this.getEffectLevel(i, ItemEffects.Bytes) * 256L;
    }

    public double getIdleDrain(ItemStack i) {
        //每tick的耗电量 AE
        return Math.max(0, this.getEffectLevel(i, ItemEffects.IdleDrain) / 10d);
    }

    public boolean storableInStorageCell() {
        return false;
    }

    public AEKeyType getKeyType() {
        return AEKeyType.items();
    }

    public int getTotalTypes(ItemStack i) {
        return this.getEffectLevel(i, ItemEffects.Types);
    }
}
