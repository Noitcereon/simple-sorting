package com.noitcereon.simplesorting.sorting;

import net.minecraft.core.Holder;
import net.minecraft.world.Container;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import net.minecraft.world.item.enchantment.ItemEnchantments;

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

    private record EnchantmentSortKey(String id, int level) implements Comparable<EnchantmentSortKey> {
        @Override
        public int compareTo(EnchantmentSortKey other) {
            int idComparison = this.id.compareTo(other.id);
            if (idComparison != 0) {
                return idComparison;
            }
            return Integer.compare(this.level, other.level);
        }
    }

    public static void sortInventory(Container inventory) {
        Map<Integer, ItemStack> inventoryMap = convertInventoryToMap(inventory);
        List<Map.Entry<Integer, ItemStack>> entriesWithValueSorted = inventoryMap.entrySet().stream()
                .sorted((entry, entry2) -> compareItemStacks(entry.getValue(), entry2.getValue()))
                .toList();

        Map<Integer, ItemStack> sortedInventoryMap = combineAndSortItemStacks(entriesWithValueSorted);
        inventory.clearContent();
        int slot = 0;
        for (Map.Entry<Integer, ItemStack> entry : sortedInventoryMap.entrySet()) {
                inventory.setItem(slot, entry.getValue());
                slot++;
        }
    }

    private static int compareItemStacks(ItemStack first, ItemStack second) {
        int itemIdComparison = Integer.compare(Item.getId(first.getItem()), Item.getId(second.getItem()));
        if (itemIdComparison != 0) {
            return itemIdComparison;
        }
        return compareEnchantments(
                EnchantmentHelper.getEnchantmentsForCrafting(first),
                EnchantmentHelper.getEnchantmentsForCrafting(second)
        );
    }

    private static int compareEnchantments(ItemEnchantments first, ItemEnchantments second) {
        if (first.isEmpty() && second.isEmpty()) {
            return 0;
        }
        List<EnchantmentSortKey> firstKeys = extractSortedEnchantmentKeys(first);
        List<EnchantmentSortKey> secondKeys = extractSortedEnchantmentKeys(second);
        int sharedLength = Math.min(firstKeys.size(), secondKeys.size());
        for (int i = 0; i < sharedLength; i++) {
            int comparison = firstKeys.get(i).compareTo(secondKeys.get(i));
            if (comparison != 0) {
                return comparison;
            }
        }
        return Integer.compare(firstKeys.size(), secondKeys.size());
    }

    private static List<EnchantmentSortKey> extractSortedEnchantmentKeys(ItemEnchantments enchantments) {
        return enchantments.entrySet().stream()
                .map(entry -> new EnchantmentSortKey(getEnchantmentSortId(entry.getKey()), entry.getIntValue()))
                .sorted()
                .toList();
    }

    private static String getEnchantmentSortId(Holder<Enchantment> enchantment) {
        return enchantment.unwrapKey()
                .map(key -> key.location().toString())
                .orElseGet(() -> enchantment.value().description().getString());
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
            ItemStack stack = entry.getValue();
            if (itemStacksOfTheSameItemExists(entriesWithValueSorted, stack.getItem()) && stack.getItem().getDefaultMaxStackSize() != 1) {
                List<Map.Entry<Integer, ItemStack>> stacksOfTheSameItem = entriesWithValueSorted
                        .stream()
                        .filter(entryValueHasTheSameItemId(stack))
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
    private static boolean itemStacksOfTheSameItemExists(List<Map.Entry<Integer, ItemStack>> entriesWithValueSorted, Item item) {
        int count = entriesWithValueSorted.stream().filter(entry -> entry.getValue().getItem().equals(item)).toList().size();
        return count > 1;
    }

    private static Predicate<Map.Entry<Integer, ItemStack>> entryValueHasTheSameItemId(ItemStack stack) {
        return anyEntry -> Item.getId(anyEntry.getValue().getItem()) == Item.getId(stack.getItem());
    }

    private static Collection<ItemStack> combineStacksOfTheSameItem(List<Map.Entry<Integer, ItemStack>> stacksOfTheSameItem) {
        Item item = stacksOfTheSameItem.get(1).getValue().getItem();
        ItemStack nonFullStack = new ItemStack(item, 0);
        Collection<ItemStack> combinedStacks = new ArrayList<>();
        for (Map.Entry<Integer, ItemStack> entry : stacksOfTheSameItem) {
            if(isRenamedItem(entry)){
                combinedStacks.add(entry.getValue());
                continue;
            }
            int entryItemAmount = entry.getValue().getCount();
            int newAmount = nonFullStack.getCount() + entryItemAmount;
            if (newAmount >= item.getDefaultMaxStackSize()) {
                ItemStack fullStack = new ItemStack(item, item.getDefaultMaxStackSize());
                combinedStacks.add(fullStack);
                newAmount -= item.getDefaultMaxStackSize();
            }
            nonFullStack.setCount(newAmount);
        }
        if (nonFullStack.getCount() > 0) combinedStacks.add(nonFullStack);
        return combinedStacks;
    }

    /**
     *
     * @param entry A map entry representing a slot in an inventory {@code Map.Entry<Slot, ItemStack>}
     * @return True if it is a renamed item. Otherwise, false.
     */
    private static boolean isRenamedItem(Map.Entry<Integer, ItemStack> entry) {
        String defaultName = entry.getValue().getItem().getDefaultInstance().getHoverName().getString();
        String entryName = entry.getValue().getHoverName().getString();
        return !entryName.equals(defaultName);
    }
}
