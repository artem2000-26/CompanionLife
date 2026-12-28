package ru.companionlife.registry;

import net.minecraft.world.item.Item;
import net.neoforged.neoforge.registries.DeferredRegister;
import net.neoforged.neoforge.registries.DeferredHolder;
import ru.companionlife.CompanionLife;
import ru.companionlife.item.CompanionSummonItem;

public final class ModItems {
    public static final DeferredRegister.Items ITEMS = DeferredRegister.createItems(CompanionLife.MOD_ID);
    public static final DeferredHolder<Item, Item> ALICE_CHARM = ITEMS.register("alice_charm",
            () -> new CompanionSummonItem(0, new Item.Properties().stacksTo(1)));
    public static final DeferredHolder<Item, Item> MIRA_CHARM = ITEMS.register("mira_charm",
            () -> new CompanionSummonItem(1, new Item.Properties().stacksTo(1)));
    private ModItems() {}
}
