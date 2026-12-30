package ru.companionlife;

import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.common.Mod;
import ru.companionlife.registry.ModCreativeTabs;
import ru.companionlife.registry.ModEntities;
import ru.companionlife.registry.ModItems;

@Mod(CompanionLife.MOD_ID)
public final class CompanionLife {
    public static final String MOD_ID = "companionlife";

    public CompanionLife(IEventBus modBus) {
        ModEntities.ENTITY_TYPES.register(modBus);
        ModItems.ITEMS.register(modBus);
        ModCreativeTabs.TABS.register(modBus);
        modBus.addListener(ModEntities::registerAttributes);
    }
}
