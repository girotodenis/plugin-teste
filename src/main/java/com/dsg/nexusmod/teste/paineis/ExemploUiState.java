package com.dsg.nexusmod.teste.paineis;

import com.dsg.nexusmod.osgi.PluginServices;
import com.dsg.nexusmod.osgi.PluginSession;

/**
 * Estado compartilhado entre os contribuintes do exemplo. Vive no
 * {@link PluginSession} do plugin, sem fallback estático.
 */
public final class ExemploUiState {

	public static final String DOCKED_PANEL_ID = "teste-plugin.exemplo-docked";
	public static final String OVERLAY_PANEL_ID = "teste-plugin.exemplo-overlay";
	private static final String SESSION_KEY = "teste-plugin.exemplo-ui-state";

	private volatile boolean dockedVisible;
	private volatile boolean overlayVisible;

	public ExemploUiState() {
	}

	public static ExemploUiState from(PluginServices services) {
		if (services == null || services.scope() == null) {
			return new ExemploUiState();
		}
		PluginSession session = services.scope().session();
		return session.get(SESSION_KEY, ExemploUiState.class).orElseGet(() -> {
			ExemploUiState state = new ExemploUiState();
			session.put(SESSION_KEY, state);
			return state;
		});
	}

	public void clear() {
		dockedVisible = false;
		overlayVisible = false;
	}

	public boolean isDockedVisible() {
		return dockedVisible;
	}

	public boolean isOverlayVisible() {
		return overlayVisible;
	}

	public boolean isAnyVisible() {
		return dockedVisible || overlayVisible;
	}

	public void setPanelVisible(String panelId, boolean visible) {
		if (DOCKED_PANEL_ID.equals(panelId)) {
			dockedVisible = visible;
		} else if (OVERLAY_PANEL_ID.equals(panelId)) {
			overlayVisible = visible;
		}
	}
}
