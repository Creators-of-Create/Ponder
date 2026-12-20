package net.createmod.catnip.api.client.gui;

import java.util.List;

import net.createmod.catnip.api.client.gui.widget.AbstractSimiWidget;
import net.createmod.catnip.impl.client.mixin.ScreenAccessor;
import net.minecraft.client.gui.components.Renderable;
import net.minecraft.client.gui.components.events.GuiEventListener;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.input.KeyEvent;
import net.minecraft.network.chat.Component;

public abstract class AbstractSimiScreen extends Screen implements CatnipScreenExtensions {
	protected AbstractSimiScreen(Component title) {
		super(title);
	}

	@Override
	public boolean isPauseScreen() {
		return false;
	}

	@Override
	public boolean shouldCloseOnE() {
		return true;
	}

	protected final List<Renderable> getRenderables() {
		return ((ScreenAccessor) this).catnip$getRenderables();
	}

	@Override
	public boolean keyPressed(KeyEvent event) {
		boolean keyPressed = super.keyPressed(event);
		if (keyPressed || getFocused() != null) {
			return keyPressed;
		}

		boolean consumed = false;
		for (GuiEventListener widget : children()) {
			if (widget instanceof AbstractSimiWidget simiWidget) {
				if (simiWidget.keyPressed(event))
					consumed = true;
			}
		}

		return consumed;
	}
}
