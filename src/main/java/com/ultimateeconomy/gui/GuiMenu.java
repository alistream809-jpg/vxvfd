package com.ultimateeconomy.gui;

import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.Container;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.ChestMenu;
import net.minecraft.world.inventory.ClickType;
import net.minecraft.world.inventory.MenuType;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;

/**
 * A server-side-only 6-row chest menu. Vanilla's click logic is never run, so items can never be taken
 * out of, put into, swapped, shift-clicked or dragged through this menu: every click is just a "button press"
 * that we handle ourselves. This is what makes the shop immune to duplication tricks.
 */
public class GuiMenu extends ChestMenu {
    public static final int SIZE = 54;

    public interface Click {
        void on(ServerPlayer player, ClickType type, int button);
    }

    public interface InventoryClick {
        void on(ServerPlayer player, ItemStack clicked);
    }

    private final SimpleContainer box;
    private final Click[] actions = new Click[SIZE];
    private InventoryClick inventoryAction;

    public GuiMenu(int id, Inventory playerInv) {
        this(id, playerInv, new SimpleContainer(SIZE));
    }

    private GuiMenu(int id, Inventory playerInv, SimpleContainer container) {
        super(MenuType.GENERIC_9x6, id, playerInv, (Container) container, 6);
        this.box = container;
    }

    public GuiMenu set(int slot, ItemStack stack, Click click) {
        box.setItem(slot, stack);
        actions[slot] = click;
        return this;
    }

    public GuiMenu set(int slot, ItemStack stack) {
        return set(slot, stack, null);
    }

    public GuiMenu onInventoryClick(InventoryClick click) {
        this.inventoryAction = click;
        return this;
    }

    public void fillEmpty(ItemStack filler) {
        for (int i = 0; i < SIZE; i++) {
            if (box.getItem(i).isEmpty()) box.setItem(i, filler.copy());
        }
    }

    @Override
    public void clicked(int slotId, int button, ClickType type, Player player) {
        if (player instanceof ServerPlayer sp && (type == ClickType.PICKUP || type == ClickType.QUICK_MOVE)) {
            if (slotId >= 0 && slotId < SIZE) {
                Click c = actions[slotId];
                if (c != null) c.on(sp, type, button);
            } else if (slotId >= SIZE && slotId < this.slots.size() && inventoryAction != null) {
                Slot slot = this.slots.get(slotId);
                ItemStack st = slot.getItem();
                if (!st.isEmpty()) inventoryAction.on(sp, st.copy());
            }
        }
        // Undo anything the client predicted locally (picked-up item on the cursor, moved stacks...).
        if (player instanceof ServerPlayer sp && sp.containerMenu == this) {
            this.sendAllDataToRemote();
        }
    }

    @Override
    public ItemStack quickMoveStack(Player player, int index) {
        return ItemStack.EMPTY;
    }

    @Override
    public boolean canTakeItemForPickAll(ItemStack stack, Slot slot) {
        return false;
    }

    @Override
    public boolean canDragTo(Slot slot) {
        return false;
    }

    @Override
    public boolean stillValid(Player player) {
        return true;
    }
}
