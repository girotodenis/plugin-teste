package com.dsg.nexusmod.teste.paineis;

import com.dsg.nexusmod.osgi.PluginServices;
import com.dsg.nexusmod.osgi.PluginSession;

/**
 * Estado compartilhado entre os contribuintes do exemplo. Em produção vive no
 * {@link PluginSession} do plugin; o fallback é usado apenas em testes que não
 * montam um plugin completo.
 */
public final class ExemploUiState {

	public static final String DOCKED_PANEL_ID = "teste-plugin.exemplo-docked";
	public static final String OVERLAY_PANEL_ID = "teste-plugin.exemplo-overlay";
	private static final String SESSION_KEY = "teste-plugin.exemplo-ui-state";

	private static final ExemploUiState TEST_FALLBACK = new ExemploUiState();

	private volatile boolean dockedVisible;
	private volatile boolean overlayVisible;

	public ExemploUiState() {
	}

	public static ExemploUiState from(PluginServices services) {
		if (services == null || services.scope() == null) {
			return TEST_FALLBACK;
		}
		PluginSession session = services.scope().session();
		return session.get(SESSION_KEY, ExemploUiState.class).orElseGet(() -> {
			ExemploUiState state = new ExemploUiState();
			session.put(SESSION_KEY, state);
			return state;
		});
	}

	public static ExemploUiState get() {
		return TEST_FALLBACK;
	}

	public static void reset() {
		TEST_FALLBACK.clear();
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
