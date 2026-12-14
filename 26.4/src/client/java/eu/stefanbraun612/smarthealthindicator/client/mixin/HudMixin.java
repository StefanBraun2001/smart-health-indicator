package eu.stefanbraun612.smarthealthindicator.client.mixin;

import eu.stefanbraun612.smarthealthindicator.client.SmartHealthIndicatorClient;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.Hud;
import net.minecraft.client.gui.screens.Screen;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

// Vanilla skips the HUD elements (ours included) while the HUD is hidden with F1.
@Mixin(Hud.class)
abstract class HudMixin {
	@Inject(method = "extractRenderState", at = @At("TAIL"))
	private void smarthealthindicator$drawWhileHidden(GuiGraphicsExtractor graphics, CallbackInfo ci) {
		Minecraft client = Minecraft.getInstance();
		Screen screen = client.gui.screen();
		// With an in-game screen open the subtitle layer is still drawn, and Fabric draws
		// our element along with it - drawing here too would double it.
		if (client.gui.hud.isHidden() && SmartHealthIndicatorClient.config().showWhenHudHidden
				&& (screen == null || !screen.isInGameUi())) {
			SmartHealthIndicatorClient.overlay().extractRenderState(graphics);
		}
	}
}
