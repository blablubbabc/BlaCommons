package de.blablubbabc.commons.ui;

import java.util.List;

import de.blablubbabc.commons.ui.confirmations.ConfirmationUIType;

/**
 * The {@link UIType}s provided by the library.
 */
public final class DefaultUITypes {

	private static final List<? extends UIType> ALL_UI_TYPES = List.of(
			ConfirmationUIType.INSTANCE
	);

	/**
	 * Gets all {@link UIType}s provided by the library.
	 * 
	 * @return an unmodifiable view on the default UI types, not <code>null</code>
	 */
	public static List<? extends UIType> getAll() {
		return ALL_UI_TYPES;
	}

	private DefaultUITypes() {
	}
}
