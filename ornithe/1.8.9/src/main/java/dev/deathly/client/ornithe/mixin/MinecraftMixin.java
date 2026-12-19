package dev.deathly.client.ornithe.mixin;

import dev.deathly.client.ornithe.DeathlyClientGui;
import net.minecraft.client.Minecraft;
import org.lwjgl.input.Keyboard;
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
		boolean raw = mc.player != null && Keyboard.isKeyDown(Keyboard.KEY_RSHIFT);
		if (raw && !deathly$wasDown && mc.screen == null) mc.openScreen(new DeathlyClientGui());
		deathly$wasDown = raw;
	}
}
