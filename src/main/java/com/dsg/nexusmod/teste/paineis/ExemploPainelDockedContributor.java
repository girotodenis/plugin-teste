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
public class ExemploPainelDockedContributor implements SidePanelContributor, PluginServicesAware {

	private PluginServices services;

	@Override
	public void bindServices(PluginServices services) {
		this.services = services;
	}

	@Override
	public String id() {
		return ExemploUiState.DOCKED_PANEL_ID;
	}

	@Override
	public String title() {
		return "Exemplo Docked";
	}

	@Override
	public Icon icon() {
		return UIManager.getIcon("FileChooser.detailsViewIcon");
	}

	@Override
	public SidePanelMode mode() {
		return SidePanelMode.DOCKED;
	}

	@Override
	public int preferredWidth() {
		return 380;
	}

	@Override
	public int minWidth() {
		return 280;
	}

	@Override
	public int maxWidth() {
		return 520;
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
		return 10;
	}

	@Override
	public ControllerContent<? extends javax.swing.JPanel> createController() {
		return new ExemploPainelController(id(), "Painel DOCKED (exemplo)",
				"Painel ao lado do conteúdo, com largura redimensionável e colapso para faixa estreita.", services);
	}
}
