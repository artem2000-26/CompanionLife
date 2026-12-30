package ru.companionlife.registry;

import net.minecraft.world.item.Item;
import net.neoforged.neoforge.registries.DeferredRegister;
import net.neoforged.neoforge.registries.DeferredHolder;
import ru.companionlife.CompanionLife;
import ru.companionlife.item.CompanionSummonItem;

public final class ModItems {
    public static final DeferredRegister.Items ITEMS = DeferredRegister.createItems(CompanionLife.MOD_ID);

    // Amulets: survival crafting / loot. One use per summon.
    public static final DeferredHolder<Item, Item> ALICE_CHARM = ITEMS.register("alice_charm",
            () -> new CompanionSummonItem(0, new Item.Properties().stacksTo(1)));
    public static final DeferredHolder<Item, Item> MIRA_CHARM = ITEMS.register("mira_charm",
            () -> new CompanionSummonItem(1, new Item.Properties().stacksTo(1)));

    // Summon eggs: same effect, not consumed in creative mode, meant for the creative tab.
    public static final DeferredHolder<Item, Item> ALICE_SPAWN_EGG = ITEMS.register("alice_spawn_egg",
            () -> new CompanionSummonItem(0, new Item.Properties().stacksTo(1)));
    public static final DeferredHolder<Item, Item> MIRA_SPAWN_EGG = ITEMS.register("mira_spawn_egg",
            () -> new CompanionSummonItem(1, new Item.Properties().stacksTo(1)));

    private ModItems() {}
}
