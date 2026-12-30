package ru.companionlife.registry;

import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.CreativeModeTabs;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;
import ru.companionlife.CompanionLife;

public final class ModCreativeTabs {
    public static final DeferredRegister<CreativeModeTab> TABS =
            DeferredRegister.create(Registries.CREATIVE_MODE_TAB, CompanionLife.MOD_ID);

    public static final DeferredHolder<CreativeModeTab, CreativeModeTab> COMPANION_TAB = TABS.register("companion_tab",
            () -> CreativeModeTab.builder()
                    .title(Component.translatable("itemGroup.companionlife"))
                    .icon(() -> ModItems.ALICE_CHARM.get().getDefaultInstance())
                    .displayItems((parameters, output) -> {
                        output.accept(ModItems.ALICE_CHARM.get());
                        output.accept(ModItems.MIRA_CHARM.get());
                        output.accept(ModItems.ALICE_SPAWN_EGG.get());
                        output.accept(ModItems.MIRA_SPAWN_EGG.get());
                    })
                    .build());

    private ModCreativeTabs() {}
}
