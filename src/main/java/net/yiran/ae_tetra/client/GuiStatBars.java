package net.yiran.ae_tetra.client;

import net.yiran.ae_tetra.tetra.ItemEffects;
import net.minecraftforge.fml.event.lifecycle.FMLClientSetupEvent;
import se.mickelus.tetra.blocks.workbench.gui.WorkbenchStatsGui;
import se.mickelus.tetra.gui.stats.bar.GuiStatBar;
import se.mickelus.tetra.gui.stats.getter.*;
import se.mickelus.tetra.gui.stats.sorting.BasicStatSorter;
import se.mickelus.tetra.gui.stats.sorting.StatSorters;
import se.mickelus.tetra.items.modular.impl.holo.gui.craft.HoloStatsGui;

public class GuiStatBars {
    public static void onClientSetup(final FMLClientSetupEvent event) {
        var getter = new AEStatGetterEffectLevel(ItemEffects.Bytes, 256);
        addStatBar(
                new GuiStatBar(
                        0, 0, 59,
                        "tetra.stats." + ItemEffects.Bytes.getKey(),
                        0, 1, false, false, false, getter,
                        LabelGetterBasic.integerLabel, new TooltipGetterInteger("tetra.stats." + ItemEffects.Bytes.getKey() + ".tooltip", getter)
                )
        );
        StatSorters.staticSorters.add(
                new BasicStatSorter(
                        getter,
                        "tetra.stats." + ItemEffects.Bytes.getKey(),
                        GuiStatBars::toScientific
                )
        );


        getter = new AEStatGetterEffectLevel(ItemEffects.Types);
        addStatBar(
                new GuiStatBar(
                        0, 0, 59,
                        "tetra.stats." + ItemEffects.Types.getKey(),
                        0, 1, false, false, false, getter,
                        LabelGetterBasic.integerLabel, new TooltipGetterInteger("tetra.stats." + ItemEffects.Types.getKey() + ".tooltip", getter)
                )
        );
        StatSorters.staticSorters.add(
                new BasicStatSorter(
                        getter,
                        "tetra.stats." + ItemEffects.Types.getKey(),
                        StatFormat.noDecimal
                )
        );


        getter = new AEStatGetterEffectLevel(ItemEffects.IdleDrain, 0.1);
        addStatBar(
                new GuiStatBar(
                        0, 0, 59,
                        "tetra.stats." + ItemEffects.IdleDrain.getKey(),
                        0, 1, false, false, false, getter,
                        LabelGetterBasic.decimalLabel, new TooltipGetterDecimalSingle("tetra.stats." + ItemEffects.IdleDrain.getKey() + ".tooltip", getter)
                )
        );
        StatSorters.staticSorters.add(
                new BasicStatSorter(
                        getter,
                        "tetra.stats." + ItemEffects.IdleDrain.getKey(),
                        StatFormat.oneDecimal
                )
        );
    }

    public static void addStatBar(GuiStatBar bar) {
        WorkbenchStatsGui.addBar(bar);
        HoloStatsGui.addBar(bar);
    }


    public static String toScientific(double value) {
        double absValue = Math.abs(value);
        if (absValue < 100) {
            return value+"";
        }
        boolean isNegative = value < 0;

        // 计算10的幂次
        int exponent = (int) Math.floor(Math.log10(absValue));
        double mantissa = absValue / Math.pow(10, exponent);

        // 四舍五入到1位有效数字
        long roundedMantissa = Math.round(mantissa);

        // 处理进位情况（如9.5四舍五入后变成10）
        if (roundedMantissa == 10) {
            roundedMantissa = 1;
            exponent++;
        }

        // 构建结果字符串
        StringBuilder result = new StringBuilder();
        if (isNegative) {
            result.append("-");
        }
        result.append(roundedMantissa).append("E").append(exponent);

        return result.toString();
    }

}
