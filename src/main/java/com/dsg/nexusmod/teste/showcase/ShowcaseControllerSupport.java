package com.dsg.nexusmod.teste.showcase;

import javax.swing.JPanel;

import com.dsg.nexusmod.controller.ControllerContent;
import com.dsg.nexusmod.controller.ControllerRoot;
import com.dsg.nexusmod.ui.lifecycle.OnChange;
import com.dsg.nexusmod.ui.lifecycle.OnInit;

/**
 * Base das telas centrais do showcase: guarda o {@link ControllerRoot} e
 * fornece a navegação de volta para a tela inicial.
 */
public abstract class ShowcaseControllerSupport<T extends JPanel> implements ControllerContent<T> {

	protected final T panel;
	protected ControllerRoot root;

	protected ShowcaseControllerSupport(T panel) {
		this.panel = panel;
	}

	@Override
	public T getPanel() {
		return panel;
	}

	@OnInit
	public void onInit(ControllerRoot contextApp) {
		this.root = contextApp;
	}

	@OnChange
	public void onChage(ControllerRoot contextApp) {
		this.root = contextApp;
	}

	protected void configurePage(String title, String description) {
		ShowcaseUi.configurePage(panel, title, description, this::voltarAoShowcase);
	}

	protected void voltarAoShowcase() {
		if (root != null) {
			root.showContent(new ShowcaseHomeController());
		}
	}
}
