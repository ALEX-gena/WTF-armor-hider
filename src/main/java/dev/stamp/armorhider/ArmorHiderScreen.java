package dev.stamp.armorhider;

import java.util.List;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.CycleButton;
import net.minecraft.client.gui.components.PlayerSkinWidget;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.inventory.InventoryScreen;
import net.minecraft.client.gui.screens.options.controls.KeyBindsScreen;
import net.minecraft.client.resources.DefaultPlayerSkin;
import net.minecraft.network.chat.CommonComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.EquipmentSlot;

public class ArmorHiderScreen extends Screen {
	private static final int BUTTON_WIDTH = 150;
	private static final int ROW = 22;
	private static final int VIEW_WIDTH = 75;
	private static final int VIEW_HEIGHT = 130;
	private static final int GAP = 5;
	private static final int PANEL_COLOR = 0x80000000;

	private int top;
	private int skinX;
	private int fullX;
	private int viewY;

	public ArmorHiderScreen() {
		super(Component.translatable("wtfarmorhider.title"));
	}

	@Override
	protected void init() {
		ArmorConfig config = ArmorHider.CONFIG;
		int left = (width - BUTTON_WIDTH - 2 * (VIEW_WIDTH + GAP)) / 2;
		top = Math.max(26, (height - 9 * ROW) / 2);
		skinX = left + BUTTON_WIDTH + GAP;
		fullX = skinX + VIEW_WIDTH + GAP;
		viewY = top + 14;

		int y = top;
		addRenderableWidget(CycleButton.onOffBuilder(config.enabled)
			.create(left, y, BUTTON_WIDTH, 20, Component.translatable("wtfarmorhider.enabled"), (button, value) -> config.enabled = value));
		for (EquipmentSlot slot : ArmorConfig.SLOTS) {
			y += ROW;
			addRenderableWidget(CycleButton.booleanBuilder(
					Component.translatable("wtfarmorhider.hidden"), Component.translatable("wtfarmorhider.shown"), config.hidden.contains(slot))
				.create(left, y, BUTTON_WIDTH, 20, Component.translatable("wtfarmorhider.slot." + slot.getName()),
					(button, value) -> config.setHidden(slot, value)));
		}
		y += ROW;
		addRenderableWidget(CycleButton.onOffBuilder(config.showInCombat)
			.create(left, y, BUTTON_WIDTH, 20, Component.translatable("wtfarmorhider.combat"), (button, value) -> config.showInCombat = value));
		y += ROW;
		addRenderableWidget(CycleButton.<Integer>builder(value -> Component.translatable("wtfarmorhider.seconds", value), config.combatSeconds)
			.withValues(List.of(5, 10, 15, 30, 60))
			.create(left, y, BUTTON_WIDTH, 20, Component.translatable("wtfarmorhider.combat_time"), (button, value) -> config.combatSeconds = value));
		y += ROW;
		addRenderableWidget(Button.builder(Component.translatable("controls.keybinds"),
				button -> minecraft.gui.setScreen(new KeyBindsScreen(this, minecraft.options)))
			.bounds(left, y, BUTTON_WIDTH, 20).build());
		addRenderableWidget(Button.builder(CommonComponents.GUI_DONE, button -> onClose())
			.bounds(skinX, y, 2 * VIEW_WIDTH + GAP, 20).build());

		PlayerSkinWidget skin = new PlayerSkinWidget(VIEW_WIDTH, VIEW_HEIGHT, minecraft.getEntityModels(),
			() -> minecraft.player == null ? DefaultPlayerSkin.getDefaultSkin() : minecraft.player.getSkin());
		skin.setPosition(skinX, viewY);
		addRenderableWidget(skin);
	}

	@Override
	public void extractBackground(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float partialTick) {
		super.extractBackground(graphics, mouseX, mouseY, partialTick);
		graphics.fill(skinX, viewY, skinX + VIEW_WIDTH, viewY + VIEW_HEIGHT, PANEL_COLOR);
		graphics.fill(fullX, viewY, fullX + VIEW_WIDTH, viewY + VIEW_HEIGHT, PANEL_COLOR);
	}

	@Override
	public void extractRenderState(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float partialTick) {
		super.extractRenderState(graphics, mouseX, mouseY, partialTick);
		graphics.centeredText(font, title, width / 2, top - 16, 0xFFFFFFFF);
		graphics.centeredText(font, Component.translatable("wtfarmorhider.view.skin"), skinX + VIEW_WIDTH / 2, top + 2, 0xFFFFFFFF);
		graphics.centeredText(font, Component.translatable("wtfarmorhider.view.full"), fullX + VIEW_WIDTH / 2, top + 2, 0xFFFFFFFF);
		if (minecraft.player != null) {
			InventoryScreen.extractEntityInInventoryFollowsMouse(graphics, fullX, viewY, fullX + VIEW_WIDTH, viewY + VIEW_HEIGHT,
				55, 0.0625F, mouseX, mouseY, minecraft.player);
		}
	}

	@Override
	public void removed() {
		ArmorHider.CONFIG.save();
	}

	@Override
	public boolean isPauseScreen() {
		return false;
	}
}
