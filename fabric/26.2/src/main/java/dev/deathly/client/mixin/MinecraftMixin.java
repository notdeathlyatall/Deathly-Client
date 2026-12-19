package dev.deathly.client.mixin;

import dev.deathly.client.DeathlyClientGui;
import net.minecraft.client.Minecraft;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(Minecraft.class)
public class MinecraftMixin {
	private static boolean deathly$wasDown;
	private static java.lang.reflect.Field deathly$screenField;

	@Inject(method = "tick", at = @At("HEAD"))
	private void deathly$tick(CallbackInfo ci) {
		Minecraft mc = Minecraft.getInstance();
		boolean raw = mc.player != null && com.mojang.blaze3d.platform.InputConstants.isKeyDown(mc.getWindow(), com.mojang.blaze3d.platform.InputConstants.KEY_RSHIFT);
		if (raw && !deathly$wasDown && !deathly$screenOpen()) mc.setScreenAndShow(new DeathlyClientGui());
		deathly$wasDown = raw;
	}

	private static boolean deathly$screenOpen() {
		try {
			if (deathly$screenField == null) {
				for (java.lang.reflect.Field f : Minecraft.class.getDeclaredFields()) {
					if (f.getType() == net.minecraft.client.gui.screens.Screen.class) {
						f.setAccessible(true);
						deathly$screenField = f;
						break;
					}
				}
			}
			return deathly$screenField != null && deathly$screenField.get(null) != null;
		} catch (Throwable t) {
			return false;
		}
	}
}
