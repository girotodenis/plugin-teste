package com.dsg.nexusmod.teste.paineis;

import java.util.List;

import org.pf4j.Extension;

import com.dsg.nexusmod.di.Inject;
import com.dsg.nexusmod.osgi.PluginServices;
import com.dsg.nexusmod.ui.SidePanelDefinition;
import com.dsg.nexusmod.ui.SidePanelMode;
import com.dsg.nexusmod.ui.SidePanelProvider;

@Extension
public class ExemploPainelDockedContributor implements SidePanelProvider {

	@Inject
	PluginServices services;

	@Override
	public List<SidePanelDefinition> sidePanels() {
		SidePanelDefinition definition = SidePanelDefinition.builder()
				.id(ExemploUiState.DOCKED_PANEL_ID)
				.title("Exemplo Docked")
				.iconDescription("FileChooser.detailsViewIcon")
				.mode(SidePanelMode.DOCKED)
				.maxWidth(520)
				.order(10)
				.factory(() -> new ExemploPainelController(ExemploUiState.DOCKED_PANEL_ID,
						"Painel DOCKED (exemplo)",
						"Painel ao lado do conteúdo central que encolhe a área de conteúdo.", services))
				.build();
		return List.of(definition);
	}
}
