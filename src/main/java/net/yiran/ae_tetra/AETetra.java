package net.yiran.ae_tetra;

import appeng.api.storage.StorageCells;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.fml.loading.FMLEnvironment;
import net.yiran.ae_tetra.ae.TetraCellHandler;
import net.yiran.ae_tetra.ae.TetraModularCellItem;
import com.mojang.logging.LogUtils;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.Item;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.event.BuildCreativeModeTabContentsEvent;
import net.minecraftforge.eventbus.api.EventPriority;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.event.lifecycle.FMLCommonSetupEvent;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;
import net.yiran.ae_tetra.client.GuiStatBars;
import org.slf4j.Logger;

@SuppressWarnings("removal")
@Mod(AETetra.MODID)
public class AETetra {
    public static final String MODID = "ae_tetra";
    private static final Logger LOGGER = LogUtils.getLogger();
    public static final DeferredRegister<Item> ITEMS = DeferredRegister.create(ForgeRegistries.ITEMS, MODID);
    public static final RegistryObject<Item> CELL = ITEMS.register("modular_cell", () -> new TetraModularCellItem(new Item.Properties().stacksTo(1)));


    public AETetra() {
        IEventBus modEventBus = FMLJavaModLoadingContext.get().getModEventBus();
        modEventBus.addListener(EventPriority.LOWEST,this::onCommonSetup);
        modEventBus.addListener(this::onBuildCreativeModeTab);
        ITEMS.register(modEventBus);
        MinecraftForge.EVENT_BUS.register(this);
        if(FMLEnvironment.dist == Dist.CLIENT) {
            modEventBus.addListener(GuiStatBars::onClientSetup);
        }
    }

    private void onCommonSetup(final FMLCommonSetupEvent event) {
        StorageCells.addCellHandler(TetraCellHandler.INSTANCE);
    }

    public void onBuildCreativeModeTab(BuildCreativeModeTabContentsEvent event) {
        if (event.getTabKey() == ResourceKey.create(Registries.CREATIVE_MODE_TAB, new ResourceLocation("tetra", "default"))) {
            event.accept(CELL.get().getDefaultInstance());
        }
    }
}
