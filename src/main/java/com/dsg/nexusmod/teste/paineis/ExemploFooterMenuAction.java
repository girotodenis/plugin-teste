package com.dsg.nexusmod.teste.paineis;

import java.util.List;

import javax.swing.Icon;
import javax.swing.UIManager;

import org.pf4j.Extension;

import com.dsg.nexusmod.events.OpenSettingsRequested;
import com.dsg.nexusmod.controller.ControllerRoot;
import com.dsg.nexusmod.ui.FooterAction;
import com.dsg.nexusmod.ui.FooterMenuItem;

@Extension
public class ExemploFooterMenuAction implements FooterAction {

	public static final String ID = "teste-plugin.footer-menu";

	@Override
	public String id() {
		return ID;
	}

	@Override
	public String tooltip() {
		return "Ações dos painéis de exemplo";
	}

	@Override
	public Icon icon() {
		return UIManager.getIcon("FileChooser.listViewIcon");
	}

	@Override
	public int order() {
		return 20;
	}

	@Override
	public List<FooterMenuItem> menuItems() {
		ExemploUiState state = ExemploUiState.get();
		boolean docked = state.isDockedVisible();
		boolean overlay = state.isOverlayVisible();
		boolean qualquerVisivel = docked || overlay;
		return List.of(
				new FooterMenuItem(docked ? "Fechar painel DOCKED" : "Abrir painel DOCKED",
						root -> alternar(root, ExemploUiState.DOCKED_PANEL_ID, docked)),
				new FooterMenuItem(overlay ? "Fechar painel OVERLAY" : "Abrir painel OVERLAY",
						root -> alternar(root, ExemploUiState.OVERLAY_PANEL_ID, overlay)),
				FooterMenuItem.separator(),
				new FooterMenuItem("Recolher painel", null, qualquerVisivel,
						root -> {
							root.collapseSidePanel();
							root.refreshFooterActions();
						}),
				new FooterMenuItem("Expandir painel", null, qualquerVisivel,
						root -> {
							root.expandSidePanel();
							root.refreshFooterActions();
						}),
				FooterMenuItem.separator(),
				new FooterMenuItem("Configurações globais",
						root -> root.fireEvent(new OpenSettingsRequested())));
	}

	@Override
	public boolean active() {
		return ExemploUiState.get().isAnyVisible();
	}

	private static void alternar(ControllerRoot root, String panelId, boolean visivel) {
		if (root == null) {
			return;
		}
		ExemploUiState state = ExemploUiState.get();
		if (!visivel) {
			String outroPainel = ExemploUiState.DOCKED_PANEL_ID.equals(panelId)
					? ExemploUiState.OVERLAY_PANEL_ID
					: ExemploUiState.DOCKED_PANEL_ID;
			state.setPanelVisible(outroPainel, false);
		}
		state.setPanelVisible(panelId, !visivel);
		if (visivel) {
			root.closeSidePanel();
		} else {
			root.openSidePanel(panelId);
		}
		root.refreshFooterActions();
	}
}
