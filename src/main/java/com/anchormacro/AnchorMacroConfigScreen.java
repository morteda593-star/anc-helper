package com.anchormacro;

import com.anchormacro.config.AnchorMacroConfig;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.text.Text;
import org.lwjgl.glfw.GLFW;

public class AnchorMacroConfigScreen extends Screen {
	private final Screen parent;
	private final AnchorMacroConfig config;
	private boolean listeningForKey = false;
	private ButtonWidget toggleButton;
	private ButtonWidget keyButton;
	private boolean[] lastKeyState = new boolean[GLFW.GLFW_KEY_LAST + 1];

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
			snapshotKeys();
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
		String name = GLFW.glfwGetKeyName(keyCode, 0);
		if (name != null && !name.isEmpty()) {
			return name.toUpperCase();
		}
		// Fallback names for common keys
		return switch (keyCode) {
			case GLFW.GLFW_KEY_LEFT_SHIFT -> "Left Shift";
			case GLFW.GLFW_KEY_RIGHT_SHIFT -> "Right Shift";
			case GLFW.GLFW_KEY_LEFT_CONTROL -> "Left Ctrl";
			case GLFW.GLFW_KEY_RIGHT_CONTROL -> "Right Ctrl";
			case GLFW.GLFW_KEY_LEFT_ALT -> "Left Alt";
			case GLFW.GLFW_KEY_RIGHT_ALT -> "Right Alt";
			case GLFW.GLFW_KEY_TAB -> "Tab";
			case GLFW.GLFW_KEY_CAPS_LOCK -> "Caps Lock";
			case GLFW.GLFW_KEY_SPACE -> "Space";
			case GLFW.GLFW_KEY_ENTER -> "Enter";
			case GLFW.GLFW_KEY_BACKSPACE -> "Backspace";
			case GLFW.GLFW_KEY_INSERT -> "Insert";
			case GLFW.GLFW_KEY_DELETE -> "Delete";
			case GLFW.GLFW_KEY_HOME -> "Home";
			case GLFW.GLFW_KEY_END -> "End";
			case GLFW.GLFW_KEY_PAGE_UP -> "Page Up";
			case GLFW.GLFW_KEY_PAGE_DOWN -> "Page Down";
			default -> "Key " + keyCode;
		};
	}

	private void snapshotKeys() {
		if (this.client == null) return;
		long window = this.client.getWindow().getHandle();
		for (int k = GLFW.GLFW_KEY_SPACE; k <= GLFW.GLFW_KEY_LAST; k++) {
			lastKeyState[k] = GLFW.glfwGetKey(window, k) == GLFW.GLFW_PRESS;
		}
		// include mouse buttons range not tracked here (keyboard only as requested)
	}

	@Override
	public void tick() {
		super.tick();
		if (!listeningForKey || this.client == null) return;
		long window = this.client.getWindow().getHandle();
		for (int k = GLFW.GLFW_KEY_SPACE; k <= GLFW.GLFW_KEY_LAST; k++) {
			boolean down = GLFW.glfwGetKey(window, k) == GLFW.GLFW_PRESS;
			boolean wasDown = k < lastKeyState.length && lastKeyState[k];
			if (down && !wasDown) {
				if (k == GLFW.GLFW_KEY_ESCAPE) {
					listeningForKey = false;
					this.keyButton.setMessage(keyText());
					snapshotKeys();
					return;
				}
				config.triggerKey = k;
				config.save();
				listeningForKey = false;
				this.keyButton.setMessage(keyText());
				snapshotKeys();
				return;
			}
			if (k < lastKeyState.length) lastKeyState[k] = down;
		}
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
