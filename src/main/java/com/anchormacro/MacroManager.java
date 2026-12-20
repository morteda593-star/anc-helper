package com.anchormacro;

import com.anchormacro.config.AnchorMacroConfig;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.item.Items;
import net.minecraft.text.Text;
import net.minecraft.util.ActionResult;
import net.minecraft.util.Hand;
import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.util.hit.HitResult;
import org.lwjgl.glfw.GLFW;

public class MacroManager {
	private enum State {
		IDLE,
		PLACE_ANCHOR,
		SWITCH_TO_GLOWSTONE,
		CHARGE_ANCHOR,
		SWITCH_BACK
	}

	private final AnchorMacroConfig config;
	private State state = State.IDLE;
	private int delayTicksLeft = 0;
	private int anchorSlot = -1;
	private int glowstoneSlot = -1;
	private int previousSelectedSlot = -1;
	private boolean triggerWasDown = false;

	public MacroManager(AnchorMacroConfig config) {
		this.config = config;
	}

	public AnchorMacroConfig getConfig() {
		return config;
	}

	public void tick(MinecraftClient client) {
		// Reset safely if not in a playable state
		if (client.player == null || client.world == null) {
			reset();
			triggerWasDown = false;
			return;
		}

		// If a screen is open, don't trigger and reset any in-progress macro
		if (client.currentScreen != null) {
			if (state != State.IDLE) {
				reset();
			}
			triggerWasDown = false;
			return;
		}

		if (!config.enabled) {
			if (state != State.IDLE) reset();
			triggerWasDown = isTriggerDown(client);
			return;
		}

		boolean down = isTriggerDown(client);
		boolean justPressed = down && !triggerWasDown;
		triggerWasDown = down;

		if (state == State.IDLE) {
			if (justPressed) {
				begin(client);
			}
			return;
		}

		// Running sequence
		if (delayTicksLeft > 0) {
			delayTicksLeft--;
			return;
		}

		step(client);
	}

	private void begin(MinecraftClient client) {
		anchorSlot = findHotbarSlot(client, Items.RESPAWN_ANCHOR);
		glowstoneSlot = findHotbarSlot(client, Items.GLOWSTONE);

		if (anchorSlot == -1 || glowstoneSlot == -1) {
			sendActionBar(client, Text.literal("\u00A7c[AnchorMacro] Missing " + (anchorSlot == -1 ? "Respawn Anchor" : "Glowstone") + " in hotbar."));
			reset();
			return;
		}

		previousSelectedSlot = client.player.getInventory().getSelectedSlot();
		// Start by switching to anchor then placing on next step tick
		state = State.PLACE_ANCHOR;
		delayTicksLeft = 0;
	}

	private void step(MinecraftClient client) {
		if (client.player == null || client.world == null || client.interactionManager == null) {
			reset();
			return;
		}
		// Safety: if a screen popped up mid-way
		if (client.currentScreen != null) {
			reset();
			return;
		}

		switch (state) {
			case PLACE_ANCHOR -> {
				// Ensure anchor selected
				selectSlot(client, anchorSlot);
				if (!isCrosshairOnBlock(client)) {
					sendActionBar(client, Text.literal("\u00A7c[AnchorMacro] Crosshair is not on a block."));
					reset();
					return;
				}
				if (!interactBlock(client)) {
					sendActionBar(client, Text.literal("\u00A7c[AnchorMacro] Failed to place anchor."));
					reset();
					return;
				}
				state = State.SWITCH_TO_GLOWSTONE;
				delayTicksLeft = config.stepDelayTicks;
			}
			case SWITCH_TO_GLOWSTONE -> {
				selectSlot(client, glowstoneSlot);
				state = State.CHARGE_ANCHOR;
				delayTicksLeft = config.stepDelayTicks;
			}
			case CHARGE_ANCHOR -> {
				// Charge the anchor we just placed (crosshair should still be on it)
				selectSlot(client, glowstoneSlot);
				if (!isCrosshairOnBlock(client)) {
					sendActionBar(client, Text.literal("\u00A7c[AnchorMacro] Crosshair lost the anchor."));
					reset();
					return;
				}
				if (!interactBlock(client)) {
					sendActionBar(client, Text.literal("\u00A7c[AnchorMacro] Failed to charge anchor."));
					reset();
					return;
				}
				state = State.SWITCH_BACK;
				delayTicksLeft = config.stepDelayTicks;
			}
			case SWITCH_BACK -> {
				// Switch back to the anchor slot (do NOT interact again)
				selectSlot(client, anchorSlot);
				sendActionBar(client, Text.literal("\u00A7a[AnchorMacro] Done."));
				reset();
			}
			case IDLE -> {
			}
		}
	}

	private boolean interactBlock(MinecraftClient client) {
		BlockHitResult blockHit = getCrosshairBlockHit(client);
		if (blockHit == null) return false;
		ActionResult result = client.interactionManager.interactBlock(client.player, Hand.MAIN_HAND, blockHit);
		if (result.isAccepted()) {
			client.player.swingHand(Hand.MAIN_HAND);
			return true;
		}
		return false;
	}

	private BlockHitResult getCrosshairBlockHit(MinecraftClient client) {
		if (client.crosshairTarget == null || client.crosshairTarget.getType() != HitResult.Type.BLOCK) {
			return null;
		}
		if (client.crosshairTarget instanceof BlockHitResult blockHit) {
			return blockHit;
		}
		return null;
	}

	private boolean isCrosshairOnBlock(MinecraftClient client) {
		return client.crosshairTarget != null && client.crosshairTarget.getType() == HitResult.Type.BLOCK;
	}

	private int findHotbarSlot(MinecraftClient client, net.minecraft.item.Item item) {
		for (int i = 0; i < 9; i++) {
			if (client.player.getInventory().getStack(i).isOf(item)) {
				return i;
			}
		}
		return -1;
	}

	private void selectSlot(MinecraftClient client, int slot) {
		if (slot >= 0 && slot < 9) {
			client.player.getInventory().setSelectedSlot(slot);
		}
	}

	private void sendActionBar(MinecraftClient client, Text message) {
		if (client.player != null) {
			client.player.sendMessage(message, true);
		}
	}

	private boolean isTriggerDown(MinecraftClient client) {
		int key = config.triggerKey;
		if (key == GLFW.GLFW_KEY_UNKNOWN || key <= 0) return false;
		long window = client.getWindow().getHandle();
		// Mouse buttons are GLFW_MOUSE_BUTTON_* (usually 0-7). Treat high values as keyboard.
		if (key >= GLFW.GLFW_MOUSE_BUTTON_1 && key <= GLFW.GLFW_MOUSE_BUTTON_8) {
			return GLFW.glfwGetMouseButton(window, key) == GLFW.GLFW_PRESS;
		}
		return GLFW.glfwGetKey(window, key) == GLFW.GLFW_PRESS;
	}

	public void reset() {
		state = State.IDLE;
		delayTicksLeft = 0;
		anchorSlot = -1;
		glowstoneSlot = -1;
		previousSelectedSlot = -1;
	}

	public boolean isRunning() {
		return state != State.IDLE;
	}
}
