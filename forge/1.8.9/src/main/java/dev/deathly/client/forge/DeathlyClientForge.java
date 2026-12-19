package dev.deathly.client.forge;

import net.minecraft.client.Minecraft;
import net.minecraft.client.settings.KeyBinding;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.fml.client.registry.ClientRegistry;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.common.event.FMLInitializationEvent;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import net.minecraftforge.fml.common.gameevent.InputEvent;
import net.minecraftforge.fml.relauncher.Side;
import org.lwjgl.input.Keyboard;

/**
 * Deathly Client mod entry. The only feature is the visual GUI screen,
 * opened with Right Shift. The GUI has no modules and no gameplay logic.
 */
@Mod(modid = "deathly_client", name = "Deathly Client", version = DeathlyClientForge.VERSION, clientSideOnly = true)
public class DeathlyClientForge {

	public static final String VERSION = "0.1.0";

	private static KeyBinding openGui;

	@Mod.EventHandler
	public void init(FMLInitializationEvent event) {
		if (event.getSide() == Side.CLIENT) {
			openGui = new KeyBinding("key.deathly_client.open", Keyboard.KEY_RSHIFT, "key.categories.deathly_client");
			ClientRegistry.registerKeyBinding(openGui);
			MinecraftForge.EVENT_BUS.register(this);
		}
	}

	@SubscribeEvent
	public void onKeyInput(InputEvent.KeyInputEvent event) {
		if (openGui != null && openGui.func_151470_d()) {
			Minecraft mc = Minecraft.func_71410_x();
			if (mc.field_71462_r == null) {
				mc.func_147108_a(new DeathlyGuiScreen());
			}
		}
	}
}
