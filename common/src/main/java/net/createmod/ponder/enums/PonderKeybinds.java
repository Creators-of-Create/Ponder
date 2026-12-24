package net.createmod.ponder.enums;

import java.util.function.Consumer;

import org.lwjgl.glfw.GLFW;

import net.createmod.catnip.client.ConflictSafeKeyMapping;
import net.createmod.catnip.platform.CatnipClientServices;
import net.minecraft.client.KeyMapping;
import net.minecraft.network.chat.Component;

public enum PonderKeybinds {

	PONDER("ponder", GLFW.GLFW_KEY_W),
	ROTATE_RIGHT("rotate_right", GLFW.GLFW_KEY_RIGHT),
	ROTATE_LEFT("rotate_left", GLFW.GLFW_KEY_LEFT),
	ROTATE_DOWN("rotate_down", GLFW.GLFW_KEY_DOWN),
	ROTATE_UP("rotate_up", GLFW.GLFW_KEY_UP),
	RESET_CAMERA("reset_camera", GLFW.GLFW_KEY_HOME);
	
	public static final String CATEGORY = "key.categories.ponder";

	private final KeyMapping mapping;

	PonderKeybinds(String description, int defaultKey) {
		this.mapping = new ConflictSafeKeyMapping("key.ponder." + description, defaultKey, CATEGORY);
	}

	public static void register(Consumer<KeyMapping> registrationCallback) {
		for (PonderKeybinds key : values()) {
			registrationCallback.accept(key.mapping);
		}
	}

	public boolean matches(int keyCode, int scanCode) {
	    return !this.mapping.isUnbound()
	            && this.mapping.matches(keyCode, scanCode);
	}

	public boolean isDown() {
		return !this.mapping.isUnbound() && CatnipClientServices.CLIENT_HOOKS.isKeyPressed(this.mapping);
	}

	public Component message() {
		return this.mapping.getTranslatedKeyMessage();
	}

}
