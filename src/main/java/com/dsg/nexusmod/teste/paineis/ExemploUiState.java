package com.dsg.nexusmod.teste.paineis;

/**
 * Estado compartilhado entre os contribuintes do exemplo (rodapé e painéis
 * laterais). Apenas flags de visibilidade, sem referências a componentes Swing,
 * para não prender o classloader do plugin.
 */
public final class ExemploUiState {

	public static final String DOCKED_PANEL_ID = "teste-plugin.exemplo-docked";
	public static final String OVERLAY_PANEL_ID = "teste-plugin.exemplo-overlay";

	private static final ExemploUiState INSTANCE = new ExemploUiState();

	private volatile boolean dockedVisible;
	private volatile boolean overlayVisible;

	private ExemploUiState() {
	}

	public static ExemploUiState get() {
		return INSTANCE;
	}

	public static void reset() {
		INSTANCE.dockedVisible = false;
		INSTANCE.overlayVisible = false;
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
