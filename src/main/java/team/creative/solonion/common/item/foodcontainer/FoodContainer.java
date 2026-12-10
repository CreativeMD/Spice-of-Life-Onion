/**
 * Much of the following code was adapted from Cyclic's storage bag code.
 * Copyright for portions of the code are held by Samson Basset (Lothrazar)
 * as part of Cyclic, under the MIT license.
 */
package team.creative.solonion.common.item.foodcontainer;

import net.minecraft.world.SimpleContainer;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ContainerInput;
import net.minecraft.world.inventory.ContainerListener;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import team.creative.solonion.common.item.SOLOnionItems;

public class FoodContainer extends AbstractContainerMenu {
    public static final int PLAYERSIZE = 4 * 9;
    
    public ItemStack containerItem;
    public int nslots;
    
    private Inventory playerInventory;
    
    public FoodContainer(int id, Inventory playerInventory, Player player) {
        super(SOLOnionItems.FOOD_CONTAINER.value(), id);
        
        // When we hit the hotkey to open a food container, check held items first
        if (player.getMainHandItem().getItem() instanceof FoodContainerItem)
            containerItem = player.getMainHandItem();
        else if (player.getOffhandItem().getItem() instanceof FoodContainerItem)
            containerItem = player.getOffhandItem();
        else
            for (ItemStack stack : playerInventory.getNonEquipmentItems())
                if (stack.getItem() instanceof FoodContainerItem) {
                    containerItem = stack;
                    break;
                }
            
        this.playerInventory = playerInventory;
        var itemHandler = FoodContainerItem.getContainer(containerItem);
        SimpleContainer container = itemHandler;
        
        if (itemHandler != null) {
            nslots = itemHandler.getContainerSize();
            int slotsPerRow = itemHandler.getContainerSize();
            if (itemHandler.getContainerSize() > 9)
                slotsPerRow = itemHandler.getContainerSize() / 2;
            int xStart = (2 * 8 + 9 * 18 - slotsPerRow * 18) / 2;
            int yStart = 17 + 18;
            if (itemHandler.getContainerSize() > 9)
                yStart = 17 + (84 - 36 - 23) / 2;
            for (int j = 0; j < itemHandler.getContainerSize(); j++) {
                int row = j / slotsPerRow;
                int col = j % slotsPerRow;
                int xPos = xStart + col * 18;
                int yPos = yStart + row * 18;
                this.addSlot(new FoodSlot(container, j, xPos, yPos));
            }
        }
        
        addSlotListener(new ContainerListener() {
            
            @Override
            public void slotChanged(AbstractContainerMenu menu, int slot, ItemStack stack) {
                if (slot < container.getContainerSize())
                    FoodContainerItem.setContainer(containerItem, container);
            }
            
            @Override
            public void dataChanged(AbstractContainerMenu p_150524_, int p_150525_, int p_150526_) {}
        });
        
        layoutPlayerInventorySlots(8, 84);
    }
    
    @Override
    public void clicked(int slotId, int dragType, ContainerInput clickTypeIn, Player player) {
        if (!(slotId < 0 || slotId >= this.slots.size())) {
            ItemStack clickedStack = this.slots.get(slotId).getItem();
            if (clickedStack.getItem() instanceof FoodContainerItem)
                return;
        }
        
        super.clicked(slotId, dragType, clickTypeIn, player);
    }
    
    @Override
    public ItemStack quickMoveStack(Player player, int slotId) {
        Slot clickedSlot = slots.get(slotId);
        if (clickedSlot == null || slotId < 0 || !clickedSlot.hasItem())
            return ItemStack.EMPTY;
        
        ItemStack clickedStack = clickedSlot.getItem();
        if (!FoodSlot.canHold(clickedStack))
            return ItemStack.EMPTY;
        
        final ItemStack unchangedCopy = clickedStack.copy();
        if (slotId < nslots) {
            // Item is in the FoodContainer, move it to inventory
            if (!moveItemStackTo(clickedStack, nslots, nslots + PLAYERSIZE, false))
                return ItemStack.EMPTY;
            
        } else {
            // Item is in the inventory, move it to the FoodContainer
            if (!moveItemStackTo(clickedStack, 0, nslots, false))
                return ItemStack.EMPTY;
        }
        
        if (clickedStack.isEmpty())
            clickedSlot.set(ItemStack.EMPTY);
        else
            clickedSlot.setChanged();
        
        if (clickedStack.getCount() == unchangedCopy.getCount())
            return ItemStack.EMPTY;
        
        clickedSlot.onTake(player, clickedStack);
        return clickedStack;
    }
    
    private int addSlotRange(Inventory handler, int index, int x, int y, int amount, int dx, Slot.Section section) {
        for (int i = 0; i < amount; i++) {
            addSlot(new Slot(handler, index, x, y, section));
            x += dx;
            index++;
        }
        return index;
    }
    
    private int addSlotBox(Inventory handler, int index, int x, int y, int horAmount, int dx, int verAmount, int dy, Slot.Section section) {
        for (int j = 0; j < verAmount; j++) {
            index = addSlotRange(handler, index, x, y, horAmount, dx, section);
            y += dy;
        }
        return index;
    }
    
    protected void layoutPlayerInventorySlots(int leftCol, int topRow) {
        // Player inventory
        addSlotBox(playerInventory, 9, leftCol, topRow, 9, 18, 3, 18, Slot.Section.INVENTORY);
        // Hotbar
        topRow += 58;
        addSlotRange(playerInventory, 0, leftCol, topRow, 9, 18, Slot.Section.INVENTORY);
    }
    
    @Override
    public boolean stillValid(Player player) {
        return true;
    }
}
