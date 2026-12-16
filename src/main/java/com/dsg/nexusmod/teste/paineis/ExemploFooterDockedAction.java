package com.dsg.nexusmod.teste.paineis;

import javax.swing.Icon;
import javax.swing.UIManager;

import org.pf4j.Extension;

import com.dsg.nexusmod.controller.SidePanelHost;
import com.dsg.nexusmod.osgi.PluginServices;
import com.dsg.nexusmod.osgi.PluginServicesAware;
import com.dsg.nexusmod.ui.FooterAction;

@Extension
public class ExemploFooterDockedAction implements FooterAction, PluginServicesAware {

	private PluginServices services;

	public static final String ID = "teste-plugin.footer-docked";

	@Override
	public String id() {
		return ID;
	}

	@Override
	public String tooltip() {
		return "Alternar painel DOCKED (exemplo)";
	}

	@Override
	public Icon icon() {
		return UIManager.getIcon("FileChooser.detailsViewIcon");
	}

	@Override
	public int order() {
		return 10;
	}

	@Override
	public void bindServices(PluginServices services) {
		this.services = services;
	}

	@Override
	public void onAction(SidePanelHost root) {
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

	@Override
	public boolean active() {
		return ExemploUiState.from(services).isDockedVisible();
	}
}
