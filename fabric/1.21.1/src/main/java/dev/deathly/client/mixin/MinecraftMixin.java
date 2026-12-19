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

	@Inject(method = "tick", at = @At("HEAD"))
	private void deathly$tick(CallbackInfo ci) {
		Minecraft mc = Minecraft.getInstance();
		boolean raw = mc.player != null && com.mojang.blaze3d.platform.InputConstants.isKeyDown(mc.getWindow().getWindow(), com.mojang.blaze3d.platform.InputConstants.KEY_RSHIFT);
		if (raw && !deathly$wasDown && mc.screen == null) mc.setScreen(new DeathlyClientGui());
		deathly$wasDown = raw;
	}
}
