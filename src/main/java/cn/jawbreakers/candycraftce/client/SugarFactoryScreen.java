package cn.jawbreakers.candycraftce.client;

import cn.jawbreakers.candycraftce.CandyCraftCE;
import cn.jawbreakers.candycraftce.inventory.SugarFactoryMenu;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.player.Inventory;

public class SugarFactoryScreen extends AbstractContainerScreen<SugarFactoryMenu> {
	private static final ResourceLocation SUGAR_FACTORY = CandyCraftCE.prefix("textures/gui/sugar_factory.png");
	private static final ResourceLocation ADVANCED_SUGAR_FACTORY = CandyCraftCE.prefix("textures/gui/advanced_sugar_factory.png");

	public SugarFactoryScreen(SugarFactoryMenu menu, Inventory inventory, Component title) {
		super(menu, inventory, title);
		this.imageWidth = 174;
		this.imageHeight = 114;
	}

	@Override
	protected void renderBg(GuiGraphics graphics, float partialTick, int mouseX, int mouseY) {
		ResourceLocation texture = menu.isAdvanced() ? ADVANCED_SUGAR_FACTORY : SUGAR_FACTORY;
		int x = this.leftPos;
		int y = this.topPos;
		graphics.blit(texture, x, y, 0, 0, imageWidth, imageHeight);
	}

	@Override
	protected void renderLabels(GuiGraphics graphics, int mouseX, int mouseY) {
		graphics.drawCenteredString(font, title, imageWidth / 2, 8, 0xFFFFFF);
	}

	@Override
	public void render(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
		super.render(graphics, mouseX, mouseY, partialTick);
		renderTooltip(graphics, mouseX, mouseY);
	}
}