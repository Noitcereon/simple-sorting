package com.noitcereon.simplesorting.sorting;

import net.minecraft.world.Container;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;

import java.util.ArrayList;
import java.util.Collection;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Predicate;

public class InventorySorter {
    private InventorySorter(){
        // Prevent instantiation of utility method
    }
    public static void sortInventory(Container inventory) {
        Map<Integer, ItemStack> inventoryMap = convertInventoryToMap(inventory);
        List<Map.Entry<Integer, ItemStack>> entriesWithValueSorted = inventoryMap.entrySet().stream().sorted((entry, entry2) -> {
            int itemId = Item.getId(entry.getValue().getItem());
            int itemId2 = Item.getId(entry2.getValue().getItem());

            return Integer.compare(itemId, itemId2);
        }).toList();

        Map<Integer, ItemStack> sortedInventoryMap = combineAndSortItemStacks(entriesWithValueSorted);
        inventory.clearContent();
        int slot = 0;
        for (Map.Entry<Integer, ItemStack> entry : sortedInventoryMap.entrySet()) {
                inventory.setItem(slot, entry.getValue());
                slot++;
        }
    }

    /**
     *
     * @param inventory An object that implements the default Minecraft Inventory interface.
     * @return <p>Map<Integer, ItemStack></p> <p>Integer = slot </p><p> ItemStack = the ItemStack.</p>
     */
    private static Map<Integer, ItemStack> convertInventoryToMap(Container inventory) {
        Map<Integer, ItemStack> inventoryMap = HashMap.newHashMap(inventory.getContainerSize());
        for (int i = 0; i < inventory.getContainerSize(); i++) {
            ItemStack stack = inventory.getItem(i);
            inventoryMap.put(i, stack);
        }
        return inventoryMap;
    }
    private static Map<Integer, ItemStack> combineAndSortItemStacks(List<Map.Entry<Integer, ItemStack>> entriesWithValueSorted) {
        Map<Integer, ItemStack> sortedInventoryMap = new HashMap<>();
        int nextSpot = 1;
        ArrayList<Integer> entryKeysMarkedForSkipping = new ArrayList<>();
        for (var entry : entriesWithValueSorted) {
            if (entryKeysMarkedForSkipping.contains(entry.getKey())) continue;
            ItemStack itemStack = entry.getValue();
            if (itemStacksOfTheSameItemExists(entriesWithValueSorted, itemStack) && itemStack.getItem().getDefaultMaxStackSize() != 1) {
                List<Map.Entry<Integer, ItemStack>> stacksOfTheSameItem = entriesWithValueSorted
                        .stream()
                        .filter(entryValueHasTheSameItemIdAndComponents(itemStack))
                        .toList();

                Collection<ItemStack> combinedStacks = combineStacksOfTheSameItem(stacksOfTheSameItem);
                // Mark entries used, so we don't add additional items to the inventory.
                stacksOfTheSameItem.forEach(x -> entryKeysMarkedForSkipping.add(x.getKey()));

                for (ItemStack combinedStack : combinedStacks) {
                    sortedInventoryMap.put(nextSpot, combinedStack);
                    nextSpot++;
                }
            } else {
                sortedInventoryMap.putIfAbsent(nextSpot, entry.getValue());
            }
            nextSpot++;
        }
        return sortedInventoryMap;
    }
    private static boolean itemStacksOfTheSameItemExists(List<Map.Entry<Integer, ItemStack>> entriesWithValueSorted, ItemStack itemStack) {
        return entriesWithValueSorted.stream().anyMatch(entry -> ItemStack.isSameItemSameComponents(entry.getValue(), itemStack));
    }

    private static Predicate<Map.Entry<Integer, ItemStack>> entryValueHasTheSameItemIdAndComponents(ItemStack stack) {
        return anyEntry -> ItemStack.isSameItemSameComponents(stack, anyEntry.getValue());
    }

    private static Collection<ItemStack> combineStacksOfTheSameItem(List<Map.Entry<Integer, ItemStack>> stacksOfTheSameItem) {
        if(stacksOfTheSameItem.isEmpty()){
            throw new IllegalArgumentException("stacksOfTheSameItem is empty. Cannot combine empty stacks in combineStacksOfTheSameItem.");
        }
        Item item = stacksOfTheSameItem.getFirst().getValue().getItem();
        final int minimumStackAmountToNotMakeItemIntoAirDuringCopy = 1;
        ItemStack nonFullStack = stacksOfTheSameItem.getFirst().getValue().copyWithCount(minimumStackAmountToNotMakeItemIntoAirDuringCopy);
        Collection<ItemStack> combinedStacks = new ArrayList<>();
        for (Map.Entry<Integer, ItemStack> entry : stacksOfTheSameItem) {
            int entryItemAmount = entry.getValue().getCount();
            int newAmount = nonFullStack.getCount() + entryItemAmount;
            if (newAmount >= item.getDefaultMaxStackSize()) {
                ItemStack fullStack = nonFullStack.copyWithCount(item.getDefaultMaxStackSize());
                combinedStacks.add(fullStack);
                newAmount -= item.getDefaultMaxStackSize();
            }
            nonFullStack.setCount(newAmount);
        }
        if (nonFullStack.getCount() > 0) {
            combinedStacks.add(nonFullStack.copyWithCount(nonFullStack.getCount() - minimumStackAmountToNotMakeItemIntoAirDuringCopy));
        }
        return combinedStacks;
    }
}
