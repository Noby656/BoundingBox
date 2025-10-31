package com.example.boundingboxmod;

import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.event.BuildCreativeModeTabContentsEvent;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.event.lifecycle.FMLClientSetupEvent;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

import com.example.boundingboxmod.block.BoundingBoxBlock;

import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.CreativeModeTabs;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.Block;

@Mod(BoundingBoxMod.MOD_ID)
public class BoundingBoxMod {
    public static final String MOD_ID = "boundingboxmod";

    public static final DeferredRegister<Block> BLOCKS = DeferredRegister.create(ForgeRegistries.BLOCKS, MOD_ID);
    public static final DeferredRegister<Item> ITEMS = DeferredRegister.create(ForgeRegistries.ITEMS, MOD_ID);

    public static final RegistryObject<Block> BOUNDING_BOX_BLOCK = BLOCKS.register("bounding_box_block",
            () -> new BoundingBoxBlock(
                    net.minecraft.world.level.block.state.BlockBehaviour.Properties.copy(
                            net.minecraft.world.level.block.Blocks.COBBLESTONE)));

    public static final RegistryObject<Item> BOUNDING_BOX_BLOCK_ITEM = ITEMS.register("bounding_box_block",
            () -> new BlockItem(BOUNDING_BOX_BLOCK.get(), new Item.Properties()));

    public BoundingBoxMod() {
        IEventBus modBus = FMLJavaModLoadingContext.get().getModEventBus();

        BLOCKS.register(modBus);
        ITEMS.register(modBus);
        modBus.addListener(this::addToCreativeTab);

        modBus.addListener(this::onClientSetup);
    }

    private void onClientSetup(final FMLClientSetupEvent event) {
        MinecraftForge.EVENT_BUS.register(BoundingBoxRenderer.class);
    }
    private void addToCreativeTab(BuildCreativeModeTabContentsEvent event) {
        if (event.getTabKey() == CreativeModeTabs.BUILDING_BLOCKS) {
            event.accept(BOUNDING_BOX_BLOCK_ITEM);
        }
    }
}
