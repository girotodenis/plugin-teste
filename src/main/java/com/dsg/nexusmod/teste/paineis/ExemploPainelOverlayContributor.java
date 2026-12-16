package com.dsg.nexusmod.teste.paineis;

import java.util.List;

import org.pf4j.Extension;

import com.dsg.nexusmod.di.Inject;
import com.dsg.nexusmod.osgi.PluginServices;
import com.dsg.nexusmod.ui.SidePanelDefinition;
import com.dsg.nexusmod.ui.SidePanelMode;
import com.dsg.nexusmod.ui.SidePanelProvider;

@Extension
public class ExemploPainelOverlayContributor implements SidePanelProvider {

	@Inject
	PluginServices services;

	@Override
	public List<SidePanelDefinition> sidePanels() {
		SidePanelDefinition definition = SidePanelDefinition.builder()
				.id(ExemploUiState.OVERLAY_PANEL_ID)
				.title("Exemplo Overlay")
				.iconDescription("FileChooser.listViewIcon")
				.mode(SidePanelMode.OVERLAY)
				.preferredWidth(340)
				.minWidth(260)
				.maxWidth(480)
				.collapsible(true)
				.startCollapsed(false)
				.order(20)
				.factory(() -> new ExemploPainelController(ExemploUiState.OVERLAY_PANEL_ID,
						"Painel OVERLAY (exemplo)",
						"Painel ancorado à direita que flutua sobre o conteúdo sem redimensionar a tela central.",
						services))
				.build();
		return List.of(definition);
	}
}
