package com.dsg.nexusmod.teste.showcase;

import javax.swing.JPanel;

import com.dsg.nexusmod.controller.ControllerContent;
import com.dsg.nexusmod.controller.MenuHost;
import com.dsg.nexusmod.controller.NotificationService;
import com.dsg.nexusmod.events.EventBus;
import com.dsg.nexusmod.osgi.PluginServices;
import com.dsg.nexusmod.ui.lifecycle.OnChange;
import com.dsg.nexusmod.ui.lifecycle.OnInit;

/**
 * Base das telas centrais do showcase: guarda o {@link MenuHost} para
 * navegação e os serviços injetados pelo host.
 */
public abstract class ShowcaseControllerSupport<T extends JPanel> implements ControllerContent<T> {

	protected final T panel;
	protected final PluginServices services;
	protected MenuHost root;
	protected NotificationService notifications;
	protected EventBus events;

	protected ShowcaseControllerSupport(T panel) {
		this(panel, null);
	}

	protected ShowcaseControllerSupport(T panel, PluginServices services) {
		this.panel = panel;
		this.services = services;
		this.events = services == null ? null : services.events();
	}

	@Override
	public T getPanel() {
		return panel;
	}

	@OnInit
	public void onInit(MenuHost contextApp) {
		bindUi(contextApp);
	}

	@OnChange
	public void onChage(MenuHost contextApp) {
		bindUi(contextApp);
	}

	private void bindUi(MenuHost contextApp) {
		this.root = contextApp;
		if (contextApp instanceof NotificationService service) {
			this.notifications = service;
		}
		if (services != null && services.events() != null) {
			this.events = services.events();
		}
	}

	protected void configurePage(String title, String description) {
		ShowcaseUi.configurePage(panel, title, description, this::voltarAoShowcase);
	}

	protected void voltarAoShowcase() {
		if (root != null) {
			root.showContent(new ShowcaseHomeController(services));
		}
	}
}
