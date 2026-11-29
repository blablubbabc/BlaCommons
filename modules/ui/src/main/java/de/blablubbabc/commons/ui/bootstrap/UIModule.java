package de.blablubbabc.commons.ui.bootstrap;

import de.blablubbabc.commons.bootstrap.BlaCommonsModule;
import de.blablubbabc.commons.ui.UISessionManager;

/**
 * The {@link BlaCommonsModule} of the UI module.
 */
public final class UIModule implements BlaCommonsModule {

	public static final UIModule INSTANCE = new UIModule();

	private UIModule() {
	}

	@Override
	public void onEnable() {
		UISessionManager.getInstance().onEnable();
	}

	@Override
	public void onDisable() {
		UISessionManager.getInstance().onDisable();
	}
}
