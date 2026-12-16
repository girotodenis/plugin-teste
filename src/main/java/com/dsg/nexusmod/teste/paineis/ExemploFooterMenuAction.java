package com.dsg.nexusmod.teste.paineis;

import java.util.Arrays;
import java.util.List;

import org.pf4j.Extension;

import com.dsg.nexusmod.controller.UiHost;
import com.dsg.nexusmod.di.Inject;
import com.dsg.nexusmod.events.OpenSettingsRequested;
import com.dsg.nexusmod.osgi.PluginServices;
import com.dsg.nexusmod.ui.FooterActionDefinition;
import com.dsg.nexusmod.ui.FooterActionProvider;

@Extension
public class ExemploFooterMenuAction implements FooterActionProvider {

	public static final String ID = "teste-plugin.footer-menu";

	@Inject
	PluginServices services;

	@Override
	public List<FooterActionDefinition> footerActions() {
		FooterActionDefinition action = FooterActionDefinition.builder()
				.id(ID)
				.tooltip("Ações dos painéis de exemplo")
				.iconDescription("FileChooser.listViewIcon")
				.order(20)
				.active(() -> ExemploUiState.from(services).isAnyVisible())
				.items(() -> {
					ExemploUiState state = ExemploUiState.from(services);
					boolean docked = state.isDockedVisible();
					boolean overlay = state.isOverlayVisible();
					boolean qualquerVisivel = docked || overlay;
					return Arrays.asList(
							new FooterActionDefinition.Item(docked ? "Fechar painel DOCKED" : "Abrir painel DOCKED",
									root -> alternar(root, ExemploUiState.DOCKED_PANEL_ID, docked)),
							new FooterActionDefinition.Item(overlay ? "Fechar painel OVERLAY" : "Abrir painel OVERLAY",
									root -> alternar(root, ExemploUiState.OVERLAY_PANEL_ID, overlay)),
							FooterActionDefinition.Item.separator(),
							new FooterActionDefinition.Item("Recolher painel", null, qualquerVisivel, root -> {
								root.collapseSidePanel();
								root.refreshFooterActions();
							}),
							new FooterActionDefinition.Item("Expandir painel", null, qualquerVisivel, root -> {
								root.expandSidePanel();
								root.refreshFooterActions();
							}),
							FooterActionDefinition.Item.separator(),
							new FooterActionDefinition.Item("Configurações globais", root -> {
								if (services != null && services.events() != null) {
									services.events().publish(new OpenSettingsRequested());
								}
							}));
				})
				.build();
		return List.of(action);
	}

	private void alternar(UiHost root, String panelId, boolean visivel) {
		if (root == null) {
			return;
		}
		ExemploUiState state = ExemploUiState.from(services);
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
