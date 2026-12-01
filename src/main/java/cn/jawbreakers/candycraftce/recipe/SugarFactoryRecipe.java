package cn.jawbreakers.candycraftce.recipe;

import cn.jawbreakers.candycraftce.init.CRecipes;
import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.*;
import net.minecraft.world.level.Level;

public class SugarFactoryRecipe extends SingleItemRecipe {
	private final boolean advanced;

	public SugarFactoryRecipe(Ingredient ingredient, ItemStack result, boolean advanced) {
		super(CRecipes.SUGAR_FACTORY_RECIPE.get(), CRecipes.SUGAR_FACTORY_SERIALIZER.get(), "", ingredient, result);
		this.advanced = advanced;
	}

	@Override
	public boolean matches(SingleRecipeInput input, Level level) {
		return this.ingredient.test(input.item());
	}

	@Override
	public boolean isSpecial() {
		return true;
	}

	public boolean getAdvanced() {
		return this.advanced;
	}

	public static class Serializer implements RecipeSerializer<SugarFactoryRecipe> {

		public static final MapCodec<SugarFactoryRecipe> CODEC = RecordCodecBuilder.mapCodec(i -> i.group(
			Ingredient.CODEC_NONEMPTY.fieldOf("ingredient").forGetter(o -> o.ingredient),
			ItemStack.STRICT_CODEC.fieldOf("result").forGetter(o -> o.result),
			Codec.BOOL.optionalFieldOf("advanced", false).forGetter(o -> o.advanced)
		).apply(i, SugarFactoryRecipe::new));

		public static final StreamCodec<RegistryFriendlyByteBuf, SugarFactoryRecipe> STREAM_CODEC = StreamCodec.composite(
			Ingredient.CONTENTS_STREAM_CODEC, o -> o.ingredient,
			ItemStack.STREAM_CODEC, o -> o.result,
			ByteBufCodecs.BOOL, o -> o.advanced,
			SugarFactoryRecipe::new
		);

		@Override
		public MapCodec<SugarFactoryRecipe> codec() {
			return CODEC;
		}

		@Override
		public StreamCodec<RegistryFriendlyByteBuf, SugarFactoryRecipe> streamCodec() {
			return STREAM_CODEC;
		}
	}
}