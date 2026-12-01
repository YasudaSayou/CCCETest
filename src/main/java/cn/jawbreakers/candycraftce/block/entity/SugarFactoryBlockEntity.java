package cn.jawbreakers.candycraftce.block.entity;

import cn.jawbreakers.candycraftce.init.*;
import cn.jawbreakers.candycraftce.inventory.SugarFactoryMenu;
import cn.jawbreakers.candycraftce.recipe.SugarFactoryRecipe;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.NonNullList;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.world.ContainerHelper;
import net.minecraft.world.WorldlyContainer;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ContainerData;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraft.world.item.crafting.RecipeManager;
import net.minecraft.world.item.crafting.SingleRecipeInput;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BaseContainerBlockEntity;
import net.minecraft.world.level.block.state.BlockState;

public class SugarFactoryBlockEntity extends BaseContainerBlockEntity implements WorldlyContainer {
	private static final int[] SLOTS = {0, 1};
	private static final int DEFAULT_PROCESS_TIME = 240;
	private final ContainerData data = new ContainerData() {
		@Override
		public int get(int index) {
			return switch (index) {
				case 1 -> processTime;
				case 2 -> isAdvanced() ? 1 : 0;
				default -> progress;
			};
		}

		@Override
		public void set(int index, int value) {
			if (index == 0) {
				progress = value;
			}
		}

		@Override
		public int getCount() {
			return 3;
		}
	};
	private final RecipeManager.CachedCheck<SingleRecipeInput, SugarFactoryRecipe> quickCheck = RecipeManager.createCheck(CRecipes.SUGAR_FACTORY_RECIPE.get());
	private NonNullList<ItemStack> items = NonNullList.withSize(2, ItemStack.EMPTY);
	private int progress;
	private int processTime = DEFAULT_PROCESS_TIME;

	public SugarFactoryBlockEntity(BlockPos pos, BlockState state) {
		super(CBlockEntities.SUGAR_FACTORY.get(), pos, state);
	}

	public static void serverTick(Level level, BlockPos pos, BlockState state, SugarFactoryBlockEntity blockEntity) {
		ItemStack input = blockEntity.items.get(0);
		ItemStack output = blockEntity.items.get(1);
		SingleRecipeInput recipeInput = new SingleRecipeInput(input);
		RecipeHolder<SugarFactoryRecipe> recipeHolder = blockEntity.quickCheck.getRecipeFor(recipeInput, level).orElse(null);
		boolean hasValidRecipe = false;
		SugarFactoryRecipe recipe = null;
		if (recipeHolder != null) {
			recipe = recipeHolder.value();
			if (!(recipe.getAdvanced() && !blockEntity.isAdvanced())) {
				hasValidRecipe = true;
			}
		}

		if (hasValidRecipe && recipe != null) {
			ItemStack result = recipe.getResultItem(level.registryAccess());
			boolean canOutput = output.isEmpty() || (ItemStack.isSameItemSameComponents(output, result) && output.getCount() + result.getCount() <= output.getMaxStackSize());

			if (canOutput) {
				blockEntity.progress += blockEntity.isAdvanced() ? 2 : 1;
				if (blockEntity.progress >= blockEntity.processTime) {
					input.shrink(1);
					if (output.isEmpty()) {
						blockEntity.items.set(1, result.copy());
					} else {
						output.grow(result.getCount());
					}
					blockEntity.progress = 0;
					setChanged(level, pos, state);
				}
			}
		} else {
			if (blockEntity.progress != 0) {
				blockEntity.progress = 0;
				setChanged(level, pos, state);
			}
		}
	}

	@Override
	protected Component getDefaultName() {
		return Component.translatable(isAdvanced() ? "block.candycraftce.advanced_sugar_factory" : "block.candycraftce.sugar_factory");
	}

	@Override
	protected NonNullList<ItemStack> getItems() {
		return items;
	}

	@Override
	protected void setItems(NonNullList<ItemStack> items) {
		this.items = items;
	}

	@Override
	protected AbstractContainerMenu createMenu(int id, Inventory inventory) {
		return new SugarFactoryMenu(id, inventory, this, data);
	}

	@Override
	protected void loadAdditional(CompoundTag tag, HolderLookup.Provider registries) {
		super.loadAdditional(tag, registries);
		items = NonNullList.withSize(getContainerSize(), ItemStack.EMPTY);
		ContainerHelper.loadAllItems(tag, items, registries);
		progress = tag.getInt("Progress");
	}
	
	@Override
	protected void saveAdditional(CompoundTag tag, HolderLookup.Provider registries) {
		super.saveAdditional(tag, registries);
		ContainerHelper.saveAllItems(tag, items, registries);
		tag.putInt("Progress", progress);
	}

	@Override
	public int getContainerSize() {
		return items.size();
	}

	@Override
	public boolean canPlaceItem(int slot, ItemStack stack) {
		return slot == 0;
	}

	@Override
	public int[] getSlotsForFace(Direction side) {
		return SLOTS;
	}

	@Override
	public boolean canPlaceItemThroughFace(int slot, ItemStack stack, Direction direction) {
		return canPlaceItem(slot, stack);
	}

	@Override
	public boolean canTakeItemThroughFace(int slot, ItemStack stack, Direction direction) {
		return slot == 1;
	}

	public boolean isAdvanced() {
		return this.getBlockState().is(CBlocks.ADVANCED_SUGAR_FACTORY.get());
	}
}