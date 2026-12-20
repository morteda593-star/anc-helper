package com.anchormacro;

import com.anchormacro.config.AnchorMacroConfig;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.client.util.InputUtil;
import net.minecraft.text.Text;
import org.lwjgl.glfw.GLFW;

public class AnchorMacroConfigScreen extends Screen {
	private final Screen parent;
	private final AnchorMacroConfig config;
	private boolean listeningForKey = false;
	private ButtonWidget toggleButton;
	private ButtonWidget keyButton;

	public AnchorMacroConfigScreen(Screen parent, AnchorMacroConfig config) {
		super(Text.literal("Anchor Macro"));
		this.parent = parent;
		this.config = config;
	}

	@Override
	protected void init() {
		int centerX = this.width / 2;
		int centerY = this.height / 2;

		this.toggleButton = ButtonWidget.builder(toggleText(), button -> {
			config.enabled = !config.enabled;
			config.save();
			button.setMessage(toggleText());
		}).dimensions(centerX - 100, centerY - 24, 200, 20).build();
		this.addDrawableChild(this.toggleButton);

		this.keyButton = ButtonWidget.builder(keyText(), button -> {
			listeningForKey = !listeningForKey;
			button.setMessage(keyText());
		}).dimensions(centerX - 100, centerY + 4, 200, 20).build();
		this.addDrawableChild(this.keyButton);

		this.addDrawableChild(ButtonWidget.builder(Text.literal("Done"), button -> close())
				.dimensions(centerX - 100, centerY + 40, 200, 20)
				.build());
	}

	private Text toggleText() {
		return Text.literal("Macro: " + (config.enabled ? "ON" : "OFF"));
	}

	private Text keyText() {
		if (listeningForKey) {
			return Text.literal("Press a key...");
		}
		String keyName = getKeyName(config.triggerKey);
		return Text.literal("Trigger Key: " + keyName);
	}

	private String getKeyName(int keyCode) {
		if (keyCode <= 0 || keyCode == GLFW.GLFW_KEY_UNKNOWN) {
			return "None";
		}
		try {
			InputUtil.Key key = InputUtil.fromKeyCode(keyCode, 0);
			String translation = key.getLocalizedText().getString();
			if (translation != null && !translation.isEmpty()) {
				return translation;
			}
		} catch (Exception ignored) {
		}
		String name = GLFW.glfwGetKeyName(keyCode, 0);
		if (name != null && !name.isEmpty()) {
			return name.toUpperCase();
		}
		return "Key " + keyCode;
	}

	@Override
	public boolean keyPressed(int keyCode, int scanCode, int modifiers) {
		if (listeningForKey) {
			if (keyCode == GLFW.GLFW_KEY_ESCAPE) {
				listeningForKey = false;
				this.keyButton.setMessage(keyText());
				return true;
			}
			config.triggerKey = keyCode;
			config.save();
			listeningForKey = false;
			this.keyButton.setMessage(keyText());
			return true;
		}
		return super.keyPressed(keyCode, scanCode, modifiers);
	}

	@Override
	public void close() {
		if (this.client != null) {
			this.client.setScreen(this.parent);
		}
	}

	@Override
	public void render(DrawContext context, int mouseX, int mouseY, float delta) {
		super.render(context, mouseX, mouseY, delta);
		context.drawCenteredTextWithShadow(this.textRenderer, this.title, this.width / 2, this.height / 2 - 60, 0xFFFFFF);
		context.drawCenteredTextWithShadow(this.textRenderer, Text.literal("Set a trigger key, then use it in-game with no screen open."), this.width / 2, this.height / 2 - 46, 0xAAAAAA);
	}
}
