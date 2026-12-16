package com.dsg.nexusmod.teste.paineis;

import javax.swing.Icon;
import javax.swing.UIManager;

import org.pf4j.Extension;

import com.dsg.nexusmod.controller.ControllerContent;
import com.dsg.nexusmod.ui.SidePanelContributor;
import com.dsg.nexusmod.ui.SidePanelMode;
import com.dsg.nexusmod.osgi.PluginServices;
import com.dsg.nexusmod.osgi.PluginServicesAware;

@Extension
public class ExemploPainelOverlayContributor implements SidePanelContributor, PluginServicesAware {

	private PluginServices services;

	@Override
	public void bindServices(PluginServices services) {
		this.services = services;
	}

	@Override
	public String id() {
		return ExemploUiState.OVERLAY_PANEL_ID;
	}

	@Override
	public String title() {
		return "Exemplo Overlay";
	}

	@Override
	public Icon icon() {
		return UIManager.getIcon("FileChooser.listViewIcon");
	}

	@Override
	public SidePanelMode mode() {
		return SidePanelMode.OVERLAY;
	}

	@Override
	public int preferredWidth() {
		return 340;
	}

	@Override
	public int minWidth() {
		return 260;
	}

	@Override
	public int maxWidth() {
		return 480;
	}

	@Override
	public boolean collapsible() {
		return true;
	}

	@Override
	public boolean startCollapsed() {
		return false;
	}

	@Override
	public int order() {
		return 20;
	}

	@Override
	public ControllerContent<? extends javax.swing.JPanel> createController() {
		return new ExemploPainelController(id(), "Painel OVERLAY (exemplo)",
				"Painel ancorado à direita que flutua sobre o conteúdo sem redimensionar a tela central.", services);
	}
}
