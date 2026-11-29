package de.blablubbabc.commons.ui;

import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

import org.bukkit.entity.Player;
import org.bukkit.event.inventory.InventoryCloseEvent;
import org.checkerframework.checker.nullness.qual.Nullable;

import de.blablubbabc.commons.bootstrap.BlaCommons;
import de.blablubbabc.commons.logging.Log;
import de.blablubbabc.commons.util.bukkit.SchedulerUtils;
import de.blablubbabc.commons.util.java.Unsafe;
import de.blablubbabc.commons.util.java.Validate;

/**
 * Keeps track of the active UI sessions of all players.
 * <p>
 * Each UI session is represented by the {@link View} that is currently open for a player.
 * <p>
 * The host plugin can optionally {@link #setSessionHandler(SessionHandler) set} a custom
 * {@link SessionHandler}.
 */
public final class UISessionManager {

	/**
	 * Adapter to hook into and alter certain behaviors of the {@link UISessionManager}.
	 */
	public interface SessionHandler {

		/**
		 * A {@link SessionHandler} with the default behavior.
		 */
		public static final SessionHandler DEFAULT = new SessionHandler() {
		};

		/**
		 * Checks whether the requested UI can be opened for the given player.
		 * <p>
		 * Implementations can for example call an event here.
		 * 
		 * @param viewProvider
		 *            the view provider, not <code>null</code>
		 * @param player
		 *            the player, not <code>null</code>
		 * @param silentRequest
		 *            whether the request is silent
		 * @param uiState
		 *            the UI state, not <code>null</code>
		 * @return <code>false</code> to cancel the opening of the UI
		 */
		public default boolean canOpenUI(
				ViewProvider viewProvider,
				Player player,
				boolean silentRequest,
				UIState uiState
		) {
			return true;
		}

		/**
		 * Called when a UI session has started, i.e. after the given {@link View} has been
		 * registered as the player's UI session, but before it is opened.
		 * <p>
		 * Can for example be used to track additional state for each session.
		 * <p>
		 * Every started UI session is eventually followed by exactly one call to
		 * {@link #onSessionEnded(View)}, also if the view fails to open.
		 * 
		 * @param view
		 *            the view, not <code>null</code>
		 */
		public default void onSessionStarted(View view) {
		}

		/**
		 * Called when a UI session has ended, i.e. after the given {@link View} has been removed as
		 * the player's UI session and has been marked as {@link View#isValid() invalid}, but before
		 * the view handles the closing of its inventory.
		 * 
		 * @param view
		 *            the view, not <code>null</code>
		 */
		public default void onSessionEnded(View view) {
		}

		/**
		 * Whether the verification that the inventory view a player interacts with matches the
		 * view's expected inventory view is disabled.
		 * 
		 * @return <code>true</code> to disable the verification
		 */
		public default boolean isInventoryVerificationDisabled() {
			return false;
		}
	}

	private static final UISessionManager INSTANCE = new UISessionManager();

	/**
	 * Gets the {@link UISessionManager} instance.
	 * 
	 * @return the instance, not <code>null</code>
	 */
	public static UISessionManager getInstance() {
		return INSTANCE;
	}

	private final UIListener uiListener = new UIListener(Unsafe.initialized(this));
	private SessionHandler sessionHandler = SessionHandler.DEFAULT;

	// Player id -> View
	private final Map<UUID, View> uiSessions = new HashMap<>();
	private final Collection<? extends View> uiSessionsView
			= Collections.unmodifiableCollection(uiSessions.values());

	private UISessionManager() {
	}

	/**
	 * Sets the {@link SessionHandler}.
	 * <p>
	 * By default, the {@link SessionHandler#DEFAULT default session handler} is used.
	 * <p>
	 * This is expected to be called before any UI sessions are started, e.g. during the host
	 * plugin's <code>onLoad</code>. Any active UI sessions are {@link #abortUISessions() aborted}
	 * before the session handler is replaced.
	 * <p>
	 * This is not safe to call during UI / inventory events!
	 * 
	 * @param sessionHandler
	 *            the session handler, not <code>null</code>
	 */
	public void setSessionHandler(SessionHandler sessionHandler) {
		Validate.notNull(sessionHandler, "sessionHandler is null");
		// End all active UI sessions with the previous session handler:
		this.abortUISessions();
		this.sessionHandler = sessionHandler;
	}

	/**
	 * Checks whether the verification that the inventory view a player interacts with matches the
	 * view's expected inventory view is disabled.
	 * 
	 * @return <code>true</code> if the verification is disabled
	 * @see SessionHandler#isInventoryVerificationDisabled()
	 */
	public boolean isInventoryVerificationDisabled() {
		return sessionHandler.isInventoryVerificationDisabled();
	}

	/**
	 * Enables the {@link UISessionManager}.
	 */
	public void onEnable() {
		uiListener.onEnable();
	}

	// Note: This method may also be called even when onEnabled has not been called yet, e.g.
	// because the plugin is being shut down during enabling.
	// Note: Further calls to abort UI sessions are allowed even after disabling.
	/**
	 * Disables the {@link UISessionManager} and {@link View#abort() aborts} all UI sessions.
	 */
	public void onDisable() {
		// Close all open views:
		this.abortUISessions();
		uiListener.onDisable();
	}

	/**
	 * Requests to open the UI of the given {@link ViewProvider} for the given player.
	 * 
	 * @param viewProvider
	 *            the view provider, not <code>null</code>
	 * @param player
	 *            the player, not <code>null</code>
	 * @return <code>true</code> if the UI was successfully opened
	 * @see #requestUI(ViewProvider, Player, boolean, UIState)
	 */
	public boolean requestUI(ViewProvider viewProvider, Player player) {
		return this.requestUI(viewProvider, player, false, UIState.EMPTY);
	}

	/**
	 * Requests to open the UI of the given {@link ViewProvider} for the given player.
	 * 
	 * @param viewProvider
	 *            the view provider, not <code>null</code>
	 * @param player
	 *            the player, not <code>null</code>
	 * @param uiState
	 *            the UI state to restore, not <code>null</code>
	 * @return <code>true</code> if the UI was successfully opened
	 * @see #requestUI(ViewProvider, Player, boolean, UIState)
	 */
	public boolean requestUI(ViewProvider viewProvider, Player player, UIState uiState) {
		return this.requestUI(viewProvider, player, false, uiState);
	}

	/**
	 * Requests to open the UI of the given {@link ViewProvider} for the given player.
	 * 
	 * @param viewProvider
	 *            the view provider, not <code>null</code>
	 * @param player
	 *            the player, not <code>null</code>
	 * @param silentRequest
	 *            <code>true</code> to not inform the player if they cannot open the UI currently
	 * @return <code>true</code> if the UI was successfully opened
	 * @see #requestUI(ViewProvider, Player, boolean, UIState)
	 */
	public boolean requestUI(ViewProvider viewProvider, Player player, boolean silentRequest) {
		return this.requestUI(viewProvider, player, silentRequest, UIState.EMPTY);
	}

	/**
	 * Requests to open the UI of the given {@link ViewProvider} for the given player.
	 * <p>
	 * The UI is not opened if the player is not online, if the view provider
	 * {@link ViewProvider#canOpen(Player, boolean) denies} the opening, if the player already has
	 * an active UI session for the same view provider, or if the {@link SessionHandler} cancels the
	 * {@link SessionHandler#canOpenUI(ViewProvider, Player, boolean, UIState) request}. Otherwise,
	 * any previous UI session of the player is ended and a new UI session is started for the newly
	 * created {@link View}.
	 * 
	 * @param viewProvider
	 *            the view provider, not <code>null</code>
	 * @param player
	 *            the player, not <code>null</code>
	 * @param silentRequest
	 *            <code>true</code> to not inform the player if they cannot open the UI currently
	 * @param uiState
	 *            the UI state to restore, not <code>null</code>
	 * @return <code>true</code> if the UI was successfully opened
	 */
	public boolean requestUI(
			ViewProvider viewProvider,
			Player player,
			boolean silentRequest,
			UIState uiState
	) {
		Validate.notNull(viewProvider, "viewProvider is null");
		Validate.notNull(player, "player is null");
		UIType uiType = viewProvider.getUIType();
		String uiIdentifier = uiType.getIdentifier();
		String playerName = player.getName();

		if (!player.isValid()) {
			Log.debug(() -> "Player " + playerName + " cannot open UI '" + uiIdentifier
					+ "': Player not connected.");
			return false;
		}

		if (!viewProvider.canOpen(player, silentRequest)) {
			Log.debug(() -> "Player " + playerName + " cannot open UI '" + uiIdentifier + "'.");
			return false;
		}

		View oldSession = this.getUISession(player);
		// Filter out duplicate open requests:
		if (oldSession != null && oldSession.getProvider().equals(viewProvider)) {
			Log.debug(() -> "UI '" + uiIdentifier + "'" + " is already open for player "
					+ playerName + ".");
			return false;
		}

		if (!sessionHandler.canOpenUI(viewProvider, player, silentRequest, uiState)) {
			Log.debug(() -> "Player " + playerName + " cannot open UI '" + uiIdentifier
					+ "': Canceled.");
			return false;
		}

		// Close any previous inventory view before we start a new UI session:
		// Opening a new inventory view should already automatically close any previous inventory.
		// However, we need to do this before we start the new UI session, otherwise the closing of
		// the previous inventory view is incorrectly interpreted as the new UI being closed, which
		// immediately ends the new UI session again (possibly even with the UI remaining open
		// without an active UI session).
		// Also, we cannot be sure what the view provider and view implementation actually do.
		// This will call a PlayerCloseInventoryEvent, which also ends any previous UI session.
		player.closeInventory();
		assert this.getUISession(player) == null;

		// Instantiate the new view:
		Log.debug(() -> "Opening UI '" + uiIdentifier + "' for player " + player.getName()
				+ " ...");
		View view = viewProvider.createView(player, uiState);
		if (view == null) {
			Log.debug(() -> "Failed to instantiate UI '" + uiIdentifier + "'!");
			return false;
		}

		// Register event handlers for any not yet handled types of inventory events:
		view.getAdditionalInventoryEvents().forEach(uiListener::registerEventType);

		// Register the new UI session:
		uiSessions.put(player.getUniqueId(), view);
		sessionHandler.onSessionStarted(view);

		// Open the view for the player:
		if (!view.open()) {
			Log.debug(() -> "Failed to open UI '" + uiIdentifier + "'!");
			this.endUISession(player, null);
			return false;
		}

		return true;
	}

	/**
	 * Gets all currently active UI sessions.
	 * 
	 * @return an unmodifiable view on the current {@link View}s
	 */
	public Collection<? extends View> getUISessions() {
		return uiSessionsView;
	}

	/**
	 * Gets all currently active UI sessions whose {@link ViewContext#getObject() context object} is
	 * the given object.
	 * 
	 * @param contextObject
	 *            the context object, not <code>null</code>
	 * @return the matching {@link View}s, not <code>null</code>
	 */
	public Collection<? extends View> getUISessionsForContext(Object contextObject) {
		Validate.notNull(contextObject, "contextObject is null");
		List<View> sessions = new ArrayList<>();
		uiSessionsView.forEach(uiSession -> {
			if (uiSession.getContext().getObject() == contextObject) {
				sessions.add(uiSession);
			}
		});
		return sessions;
	}

	/**
	 * Gets all currently active UI sessions of the given {@link UIType} whose
	 * {@link ViewContext#getObject() context object} is the given object.
	 * 
	 * @param contextObject
	 *            the context object, not <code>null</code>
	 * @param uiType
	 *            the UI type, not <code>null</code>
	 * @return the matching {@link View}s, not <code>null</code>
	 */
	public Collection<? extends View> getUISessionsForContext(Object contextObject, UIType uiType) {
		Validate.notNull(contextObject, "contextObject is null");
		Validate.notNull(uiType, "uiType is null");
		List<View> sessions = new ArrayList<>();
		uiSessionsView.forEach(uiSession -> {
			if (uiSession.getContext().getObject() == contextObject
					&& uiSession.getUIType() == uiType) {
				sessions.add(uiSession);
			}
		});
		return sessions;
	}

	/**
	 * Gets all currently active UI sessions of the given {@link UIType}.
	 * 
	 * @param uiType
	 *            the UI type, not <code>null</code>
	 * @return the matching {@link View}s, not <code>null</code>
	 */
	public Collection<? extends View> getUISessions(UIType uiType) {
		Validate.notNull(uiType, "uiType is null");
		List<View> sessions = new ArrayList<>();
		uiSessionsView.forEach(uiSession -> {
			if (uiSession.getUIType() == uiType) {
				sessions.add(uiSession);
			}
		});
		return sessions;
	}

	/**
	 * Gets the currently active UI session of the given player.
	 * 
	 * @param player
	 *            the player, not <code>null</code>
	 * @return the active {@link View}, or <code>null</code> if there is none
	 */
	public @Nullable View getUISession(Player player) {
		Validate.notNull(player, "player is null");
		return uiSessions.get(player.getUniqueId());
	}

	void onInventoryClose(InventoryCloseEvent closeEvent) {
		assert closeEvent != null;
		if (!(closeEvent.getPlayer() instanceof Player)) {
			return;
		}
		Player player = (Player) closeEvent.getPlayer();

		View session = this.getUISession(player);
		if (session == null) return;

		Log.debug(() -> "Player " + player.getName() + " closed UI '"
				+ session.getUIType().getIdentifier() + "'.");
		this.endUISession(player, closeEvent);
	}

	void onPlayerQuit(Player player) {
		// TODO This might have no effect, because CraftBukkit triggers an inventory close event
		// prior to the player quitting.
		this.endUISession(player, null);
	}

	// closeEvent can be null.
	void endUISession(Player player, @Nullable InventoryCloseEvent closeEvent) {
		assert player != null;
		View session = uiSessions.remove(player.getUniqueId());
		if (session == null) return;

		this.onSessionEnded(session, closeEvent);
	}

	// closeEvent can be null.
	private void onSessionEnded(View session, @Nullable InventoryCloseEvent closeEvent) {
		Log.debug(() -> "UI session '" + session.getUIType().getIdentifier()
				+ "' ended for player " + session.getPlayer().getName() + ".");
		session.onSessionEnd(); // Invalidate the session
		sessionHandler.onSessionEnded(session);
		session.onInventoryClose(closeEvent); // Inform the view
	}

	// Called by View.
	void abort(View uiSession) {
		assert uiSession != null;
		if (!uiSession.isValid()) return;

		Player player = uiSession.getPlayer();
		this.endUISession(player, null);
		player.closeInventory();
	}

	/**
	 * {@link View#abort() Aborts} all UI sessions.
	 * <p>
	 * This is not safe to call during UI / inventory events!
	 */
	public void abortUISessions() {
		// Copy to prevent concurrent modifications:
		new ArrayList<>(this.getUISessions()).forEach(View::abort);
		assert uiSessions.isEmpty();
	}

	/**
	 * {@link View#abort() Aborts} all UI sessions whose {@link ViewContext#getObject() context
	 * object} is the given object.
	 * <p>
	 * This is not safe to call during UI / inventory events!
	 * 
	 * @param contextObject
	 *            the context object, not <code>null</code>
	 */
	public void abortUISessionsForContext(Object contextObject) {
		// Note: The returned collection is already a copy.
		this.getUISessionsForContext(contextObject).forEach(View::abort);
	}

	/**
	 * {@link View#abort() Aborts} all UI sessions of the given {@link UIType} whose
	 * {@link ViewContext#getObject() context object} is the given object.
	 * <p>
	 * This is not safe to call during UI / inventory events!
	 * 
	 * @param contextObject
	 *            the context object, not <code>null</code>
	 * @param uiType
	 *            the UI type, not <code>null</code>
	 */
	public void abortUISessionsForContext(Object contextObject, UIType uiType) {
		// Note: The returned collection is already a copy.
		this.getUISessionsForContext(contextObject, uiType).forEach(View::abort);
	}

	/**
	 * {@link View#deactivateUI() Deactivates} all UIs whose {@link ViewContext#getObject() context
	 * object} is the given object and {@link View#abort() aborts} the UI sessions after a short
	 * delay (within the next tick).
	 * 
	 * @param contextObject
	 *            the context object, not <code>null</code>
	 */
	public void abortUISessionsForContextDelayed(Object contextObject) {
		Validate.notNull(contextObject, "context is null");

		// Deactivate currently active UIs for this subject:
		this.deactivateUIsForContext(contextObject);

		SchedulerUtils.runTaskOrOmit(BlaCommons.getPlugin(), () -> {
			this.abortUISessionsForContext(contextObject);
		});
	}

	/**
	 * {@link View#deactivateUI() Deactivates} all UIs of the given {@link UIType} whose
	 * {@link ViewContext#getObject() context object} is the given object and {@link View#abort()
	 * aborts} the UI sessions after a short delay (within the next tick).
	 * 
	 * @param contextObject
	 *            the context object, not <code>null</code>
	 * @param uiType
	 *            the UI type, not <code>null</code>
	 */
	public void abortUISessionsForContextDelayed(Object contextObject, UIType uiType) {
		Validate.notNull(contextObject, "context is null");
		Validate.notNull(uiType, "uiType is null");

		// Deactivate currently active UIs for this subject:
		this.deactivateUIsForContext(contextObject, uiType);

		SchedulerUtils.runTaskOrOmit(BlaCommons.getPlugin(), () -> {
			this.abortUISessionsForContext(contextObject, uiType);
		});
	}

	private void deactivateUIsForContext(Object contextObject) {
		assert contextObject != null;
		uiSessionsView.forEach(uiSession -> {
			if (uiSession.getContext().getObject() == contextObject) {
				uiSession.deactivateUI();
			}
		});
	}

	private void deactivateUIsForContext(Object contextObject, UIType uiType) {
		assert contextObject != null;
		uiSessionsView.forEach(uiSession -> {
			if (uiSession.getContext().getObject() == contextObject
					&& uiSession.getUIType() == uiType) {
				uiSession.deactivateUI();
			}
		});
	}
}
