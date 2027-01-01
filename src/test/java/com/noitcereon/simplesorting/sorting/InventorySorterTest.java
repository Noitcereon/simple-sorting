package com.noitcereon.simplesorting.sorting;

import net.minecraft.core.Holder;
import net.minecraft.core.component.DataComponentPatch;
import net.minecraft.core.component.DataComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.Bootstrap;
import net.minecraft.SharedConstants;
import net.minecraft.world.Container;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import net.minecraft.world.item.enchantment.EnchantmentInstance;
import net.minecraft.world.item.enchantment.Enchantments;
import net.minecraft.world.item.enchantment.ItemEnchantments;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import static org.junit.jupiter.api.Assertions.*;

class InventorySorterTest {
    private final int slotOne = 0;
    private final int slotTwo = 1;
    private final int slotThree = 2;
    private final int slotFour = 3;
    private final int slotFive = 4;
    private final int slotSix = 5;
    private final int slotEight = 7;
    private final int slotTen = 9;
    private final int slotThirtyTwo = 31;
    private static final Logger LOG = LoggerFactory.getLogger(InventorySorterTest.class);

    @BeforeAll
    static void setup() {
        SharedConstants.tryDetectVersion(); // In Yarn mapping it was called "SharedConstants.createGameVersion(). which I think makes more sense."
        Bootstrap.bootStrap();
    }

    @Test
    void given100DirtBlocks_WhenSortingInventory_ThenCombineIntoTwoStacksInFirstAndSecondSlot() {
        // Arrange
        Container inventory = new SimpleContainer(32);
        inventory.setItem(slotOne, new ItemStack(Items.DIRT, 5));
        inventory.setItem(slotFour, new ItemStack(Items.DIRT, 32));
        inventory.setItem(slotSix, new ItemStack(Items.DIRT, 32));
        inventory.setItem(slotThirtyTwo, new ItemStack(Items.DIRT, 32));
        int expectedDirtInSlotOne = 64;
        int expectedDirtInSlotTwo = 37;
        String expectedItemName = "Dirt";

        // Act
        InventorySorter.sortInventory(inventory);

        // Assert
        ItemStack stackInSlotOne = inventory.getItem(slotOne);
        ItemStack stackInSlotTwo = inventory.getItem(slotTwo);
        int actualAmountInSlotOne = stackInSlotOne.getCount();
        int actualAmountInSlotTwo = stackInSlotTwo.getCount();
        String actualItemNameSlotOne = stackInSlotOne.getItemName().getString();
        String actualItemNameSlotTwo = stackInSlotTwo.getItemName().getString();
        assertEquals(expectedItemName, actualItemNameSlotOne);
        assertEquals(expectedItemName, actualItemNameSlotTwo);
        assertEquals(expectedDirtInSlotOne, actualAmountInSlotOne);
        assertEquals(expectedDirtInSlotTwo, actualAmountInSlotTwo);
    }

    @Test
    void given69Eggs_WhenSortingInventory_ThenCombineIntoFiveStacks() {
        // Arrange
        Container inventory = new SimpleContainer(32);
        int eggAmountSixteen = 16;
        int eggAmountThree = 3;
        int eggAmountTwo = 2;
        inventory.setItem(slotOne, new ItemStack(Items.EGG, eggAmountSixteen));
        inventory.setItem(slotFour, new ItemStack(Items.EGG, eggAmountSixteen));
        inventory.setItem(slotTen, new ItemStack(Items.EGG, eggAmountSixteen));
        inventory.setItem(slotSix, new ItemStack(Items.EGG, eggAmountSixteen));
        inventory.setItem(slotEight, new ItemStack(Items.EGG, eggAmountThree));
        inventory.setItem(slotThirtyTwo, new ItemStack(Items.EGG, eggAmountTwo));

        String expectedItemName = "Egg";
        int expectedEggsInFirstFourSlots = 16;
        int expectedEggsInSlotFive = 5;

        // Act
        InventorySorter.sortInventory(inventory);

        // Assert
        ItemStack stackInSlotOne = inventory.getItem(slotOne);
        ItemStack stackInSlotTwo = inventory.getItem(slotTwo);
        ItemStack stackInSlotThree = inventory.getItem(slotThree);
        ItemStack stackInSlotFour = inventory.getItem(slotFour);
        ItemStack stackInSlotFive = inventory.getItem(slotFive);

        int actualAmountInSlotOne = stackInSlotOne.getCount();
        int actualAmountInSlotTwo = stackInSlotTwo.getCount();
        int actualAmountInSlotThree = stackInSlotThree.getCount();
        int actualAmountInSlotFour = stackInSlotFour.getCount();
        int actualAmountInSlotFive = stackInSlotFive.getCount();
        String actualItemNameSlotOne = stackInSlotOne.getItemName().getString();
        String actualItemNameSlotTwo = stackInSlotTwo.getItemName().getString();
        String actualItemNameSlotThree = stackInSlotThree.getItemName().getString();
        String actualItemNameSlotFour = stackInSlotFour.getItemName().getString();
        String actualItemNameSlotFive = stackInSlotFive.getItemName().getString();

        assertEquals(expectedItemName, actualItemNameSlotOne);
        assertEquals(expectedItemName, actualItemNameSlotTwo);
        assertEquals(expectedItemName, actualItemNameSlotThree);
        assertEquals(expectedItemName, actualItemNameSlotFour);
        assertEquals(expectedItemName, actualItemNameSlotFive);

        assertEquals(expectedEggsInFirstFourSlots, actualAmountInSlotOne);
        assertEquals(expectedEggsInFirstFourSlots, actualAmountInSlotTwo);
        assertEquals(expectedEggsInFirstFourSlots, actualAmountInSlotThree);
        assertEquals(expectedEggsInFirstFourSlots, actualAmountInSlotFour);
        assertEquals(expectedEggsInSlotFive, actualAmountInSlotFive);
    }

    @Test
    void given3Pickaxes_WhenSortingInventory_ThenDoNotCombine() {
        // Arrange
        Container inventory = new SimpleContainer(32);
        int expectedStackSize = 1;

        ItemStack expectedItemSlotOne = new ItemStack(Items.DIAMOND_PICKAXE, expectedStackSize);
        ItemStack expectedItemSlotTwo = new ItemStack(Items.DIAMOND_PICKAXE, expectedStackSize);
        ItemStack expectedItemSlotThree = new ItemStack(Items.DIAMOND_PICKAXE, expectedStackSize);
        inventory.setItem(slotTwo, expectedItemSlotOne);
        inventory.setItem(slotFour, expectedItemSlotTwo);
        inventory.setItem(slotTen, expectedItemSlotThree);

        // Act
        InventorySorter.sortInventory(inventory);

        // Assert
        ItemStack actualItemSlotOne = inventory.getItem(slotOne);

        assertEquals(expectedItemSlotOne, actualItemSlotOne);
        assertEquals(expectedStackSize, actualItemSlotOne.getCount());
    }

    @Test
    void givenNamedShulkerAndNormalShulkers_WhenSortingInventory_DontCombine() {
        // Arrange
        Container inventory = new SimpleContainer(32);
        int expectedStackSize = 1;
        ItemStack renamedShulker = new ItemStack(Items.SHULKER_BOX, expectedStackSize);
        String shulkerCustomName = "Renamed Shulker";

        renamedShulker.update(DataComponents.CUSTOM_NAME, Component.literal(shulkerCustomName), text -> text);
        ItemStack defaultShulker = new ItemStack(Items.SHULKER_BOX, expectedStackSize);
        inventory.setItem(slotFour, renamedShulker);
        inventory.setItem(slotTwo, defaultShulker);
        inventory.setItem(slotThirtyTwo, defaultShulker);

        // Act
        InventorySorter.sortInventory(inventory);

        // Assert
        ItemStack firstStackInInventory = inventory.getItem(slotOne);
        assertEquals(expectedStackSize, firstStackInInventory.getCount());
        assertTrue(inventory.hasAnyMatching(
                stack -> stack.getHoverName().getString()
                        .equals(shulkerCustomName)));
    }

    @Test
    void givenFilledShulkerAndNormalShulker_WhenSortingInventory_DontCombineFilledShulker() {
        // This test case is not implemented, since I could not find a way to put a shulkerbox with items into an inventory.
        // I tried by ItemStack from ShulkerBoxEntity.createNbt(), but this created a "0 Air" ItemStack.
        // Feel free to make a pull request with this test case implemented.
        LOG.warn("Test not implemented: givenFilledShulkerAndNormalShulker_WhenSortingInventory_DontCombineFilledShulker");
        assertTrue(true);
    }

    @Test
    void givenRenamedNameTagAndDefaultNameTags_WhenSortingInventory_DontCombineRenamedTagWithDefaultNameTags() {
        // Arrange
        Container inventory = new SimpleContainer(32);
        ItemStack defaultNameTag = new ItemStack(Items.NAME_TAG, 1);
        String tagName = "Bob";
        ItemStack renamedNameTag = new ItemStack(Items.NAME_TAG, 1);
        DataComponentPatch renamePatch = DataComponentPatch.builder().set(DataComponents.CUSTOM_NAME, Component.literal(tagName)).build();
        renamedNameTag.applyComponents(renamePatch);
        inventory.setItem(slotThree, defaultNameTag);
        inventory.setItem(slotEight, defaultNameTag);
        inventory.setItem(slotTen, defaultNameTag);
        inventory.setItem(slotFive, renamedNameTag);
        int expectedAccumulatedStacks = 3;
        // Act
        InventorySorter.sortInventory(inventory);

        // Assert
        ItemStack stackInSlotTwo = inventory.getItem(slotTwo);
        assertTrue(inventory.hasAnyMatching(itemStack -> itemStack.getHoverName().getString().equals(tagName)));
        assertEquals(expectedAccumulatedStacks, stackInSlotTwo.getCount());
    }

    @Test
    void givenBlastProtectionBooksOutOfOrder_WhenSortingInventory_ThenSortByLevelAscending() {
        // Arrange
        Container inventory = new SimpleContainer(32);
        Holder<Enchantment> blastProtection = enchantmentHolder(Enchantments.BLAST_PROTECTION);
        ItemStack bookLevelFour = EnchantmentHelper.createBook(new EnchantmentInstance(blastProtection, 4));
        ItemStack bookLevelTwo = EnchantmentHelper.createBook(new EnchantmentInstance(blastProtection, 2));
        ItemStack bookLevelOne = EnchantmentHelper.createBook(new EnchantmentInstance(blastProtection, 1));
        ItemStack bookLevelThree = EnchantmentHelper.createBook(new EnchantmentInstance(blastProtection, 3));

        inventory.setItem(slotOne, bookLevelFour);
        inventory.setItem(slotThree, bookLevelTwo);
        inventory.setItem(slotFive, bookLevelOne);
        inventory.setItem(slotEight, bookLevelThree);

        // Act
        InventorySorter.sortInventory(inventory);

        // Assert
        assertEquals(1, storedEnchantmentLevel(inventory.getItem(slotOne), blastProtection));
        assertEquals(2, storedEnchantmentLevel(inventory.getItem(slotTwo), blastProtection));
        assertEquals(3, storedEnchantmentLevel(inventory.getItem(slotThree), blastProtection));
        assertEquals(4, storedEnchantmentLevel(inventory.getItem(slotFour), blastProtection));
    }

    @Test
    void givenDifferentEnchantedBooks_WhenSortingInventory_ThenSortByEnchantmentIdAndLevel() {
        // Arrange
        Container inventory = new SimpleContainer(32);
        Holder<Enchantment> aquaAffinity = enchantmentHolder(Enchantments.AQUA_AFFINITY);
        Holder<Enchantment> blastProtection = enchantmentHolder(Enchantments.BLAST_PROTECTION);
        Holder<Enchantment> sharpness = enchantmentHolder(Enchantments.SHARPNESS);

        ItemStack sharpnessFive = EnchantmentHelper.createBook(new EnchantmentInstance(sharpness, 5));
        ItemStack blastProtectionTwo = EnchantmentHelper.createBook(new EnchantmentInstance(blastProtection, 2));
        ItemStack aquaAffinityOne = EnchantmentHelper.createBook(new EnchantmentInstance(aquaAffinity, 1));
        ItemStack blastProtectionOne = EnchantmentHelper.createBook(new EnchantmentInstance(blastProtection, 1));

        inventory.setItem(slotOne, sharpnessFive);
        inventory.setItem(slotTwo, blastProtectionTwo);
        inventory.setItem(slotThree, aquaAffinityOne);
        inventory.setItem(slotFour, blastProtectionOne);

        // Act
        InventorySorter.sortInventory(inventory);

        // Assert
        assertEquals(1, storedEnchantmentLevel(inventory.getItem(slotOne), aquaAffinity));
        assertEquals(1, storedEnchantmentLevel(inventory.getItem(slotTwo), blastProtection));
        assertEquals(2, storedEnchantmentLevel(inventory.getItem(slotThree), blastProtection));
        assertEquals(5, storedEnchantmentLevel(inventory.getItem(slotFour), sharpness));
    }

    @Test
    void givenMultiEnchantmentBooks_WhenSortingInventory_ThenSortDeterministically() {
        // Arrange
        Container inventory = new SimpleContainer(32);
        Holder<Enchantment> mending = enchantmentHolder(Enchantments.MENDING);
        Holder<Enchantment> sharpness = enchantmentHolder(Enchantments.SHARPNESS);
        Holder<Enchantment> unbreaking = enchantmentHolder(Enchantments.UNBREAKING);

        ItemStack sharpnessAndUnbreaking = createEnchantedBook(
                new EnchantmentInstance(unbreaking, 3),
                new EnchantmentInstance(sharpness, 4)
        );
        ItemStack sharpnessOnly = createEnchantedBook(new EnchantmentInstance(sharpness, 4));
        ItemStack mendingAndSharpness = createEnchantedBook(
                new EnchantmentInstance(sharpness, 4),
                new EnchantmentInstance(mending, 1)
        );

        inventory.setItem(slotOne, sharpnessAndUnbreaking);
        inventory.setItem(slotTwo, sharpnessOnly);
        inventory.setItem(slotThree, mendingAndSharpness);

        // Act
        InventorySorter.sortInventory(inventory);

        // Assert: minecraft:mending < minecraft:sharpness < minecraft:unbreaking
        assertEquals(1, storedEnchantmentLevel(inventory.getItem(slotOne), mending));
        assertEquals(4, storedEnchantmentLevel(inventory.getItem(slotOne), sharpness));
        assertEquals(4, storedEnchantmentLevel(inventory.getItem(slotTwo), sharpness));
        assertEquals(0, storedEnchantmentLevel(inventory.getItem(slotTwo), unbreaking));
        assertEquals(4, storedEnchantmentLevel(inventory.getItem(slotThree), sharpness));
        assertEquals(3, storedEnchantmentLevel(inventory.getItem(slotThree), unbreaking));
    }

    private static Holder<Enchantment> enchantmentHolder(ResourceKey<Enchantment> key) {
        return Holder.Reference.createStandAlone(null, key);
    }

    private static ItemStack createEnchantedBook(EnchantmentInstance... instances) {
        ItemStack book = new ItemStack(Items.ENCHANTED_BOOK);
        ItemEnchantments.Mutable mutable = new ItemEnchantments.Mutable(ItemEnchantments.EMPTY);
        for (EnchantmentInstance instance : instances) {
            mutable.set(instance.enchantment(), instance.level());
        }
        book.set(DataComponents.STORED_ENCHANTMENTS, mutable.toImmutable());
        return book;
    }

    private static int storedEnchantmentLevel(ItemStack stack, Holder<Enchantment> enchantment) {
        return stack.getOrDefault(DataComponents.STORED_ENCHANTMENTS, ItemEnchantments.EMPTY).getLevel(enchantment);
    }
}