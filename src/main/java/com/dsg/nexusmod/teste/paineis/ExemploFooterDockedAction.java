package com.dsg.nexusmod.teste.paineis;

import java.util.List;

import org.pf4j.Extension;

import com.dsg.nexusmod.controller.UiHost;
import com.dsg.nexusmod.di.Inject;
import com.dsg.nexusmod.osgi.PluginServices;
import com.dsg.nexusmod.ui.FooterActionDefinition;
import com.dsg.nexusmod.ui.FooterActionProvider;

@Extension
public class ExemploFooterDockedAction implements FooterActionProvider {

	public static final String ID = "teste-plugin.footer-docked";

	@Inject
	PluginServices services;

	@Override
	public List<FooterActionDefinition> footerActions() {
		FooterActionDefinition action = FooterActionDefinition.builder()
				.id(ID)
				.tooltip("Alternar painel DOCKED (exemplo)")
				.iconDescription("FileChooser.detailsViewIcon")
				.order(10)
				.active(() -> ExemploUiState.from(services).isDockedVisible())
				.onAction(this::toggle)
				.build();
		return List.of(action);
	}

	private void toggle(UiHost root) {
		if (root == null) {
			return;
		}
		ExemploUiState state = ExemploUiState.from(services);
		boolean abrir = !state.isDockedVisible();
		if (abrir) {
			state.setPanelVisible(ExemploUiState.OVERLAY_PANEL_ID, false);
		}
		state.setPanelVisible(ExemploUiState.DOCKED_PANEL_ID, abrir);
		root.toggleSidePanel(ExemploUiState.DOCKED_PANEL_ID);
		root.refreshFooterActions();
	}
}
