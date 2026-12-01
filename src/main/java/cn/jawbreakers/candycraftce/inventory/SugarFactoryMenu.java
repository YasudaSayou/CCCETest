package cn.jawbreakers.candycraftce.inventory;

import cn.jawbreakers.candycraftce.init.CMenus;
import net.minecraft.world.Container;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.*;
import net.minecraft.world.item.ItemStack;

public class SugarFactoryMenu extends AbstractContainerMenu {
	private final Container container;
	private final ContainerData data;

	public SugarFactoryMenu(int id, Inventory inventory) {
		this(id, inventory, new SimpleContainer(2), new SimpleContainerData(3));
	}

	public SugarFactoryMenu(int id, Inventory inventory, Container container, ContainerData data) {
		super(CMenus.SUGAR_FACTORY.get(), id);
		this.container = container;
		this.data = data;
		for (int i = 0; i < 3; ++i) {
			for (int k = 0; k < 9; ++k) {
				addSlot(new Slot(inventory, k + i * 9 + 9, 7 + k * 18, 33 + i * 18));
			}
		}
		for (int i = 0; i < 9; ++i) {
			addSlot(new Slot(inventory, i, 7 + i * 18, 91));
		}
		addSlot(new Slot(container, 0, 7, 7));
		addSlot(new Slot(container, 1, 151, 7));
		addDataSlots(data);
	}

	@Override
	public ItemStack quickMoveStack(Player player, int index) {
		if (index >= 0 && index <= 35) {
			moveItemStackTo(slots.get(index).getItem(), 36, 37, false);
		} else {
			moveItemStackTo(slots.get(index).getItem(), 0, 36, false);
		}
		return ItemStack.EMPTY;
	}

	@Override
	public boolean stillValid(Player player) {
		return container.stillValid(player);
	}

	public boolean isAdvanced() {
		return data.get(2) == 1;
	}
}