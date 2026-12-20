package com.anchormacro.mixin;

import com.anchormacro.AnchorMacroMod;
import com.anchormacro.AnchorMacroConfigScreen;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.screen.option.OptionsScreen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.text.Text;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(OptionsScreen.class)
public abstract class OptionsScreenMixin extends Screen {
	protected OptionsScreenMixin(Text title) {
		super(title);
	}

	@Inject(method = "init", at = @At("TAIL"))
	private void anchormacro$addConfigButton(CallbackInfo ci) {
		int x = this.width / 2 - 155;
		int y = this.height / 6 + 24 - 24; // one row above the top options row
		if (y < 6) y = 6;

		this.addDrawableChild(ButtonWidget.builder(Text.literal("Anchor Macro"), button -> {
			if (this.client != null) {
				this.client.setScreen(new AnchorMacroConfigScreen(this, AnchorMacroMod.getConfig()));
			}
		}).dimensions(x, y, 150, 20).build());
	}
}
