package com.dsg.nexusmod.teste.showcase.menus;

import java.awt.BorderLayout;
import java.awt.FlowLayout;

import javax.swing.JLabel;
import javax.swing.JPanel;

import com.dsg.nexusmod.events.MenuItemBadgeChanged;
import com.dsg.nexusmod.events.MenuItemVisibilityChanged;
import com.dsg.nexusmod.osgi.PluginServices;
import com.dsg.nexusmod.teste.ShowcaseMenus;
import com.dsg.nexusmod.teste.showcase.ShowcaseControllerSupport;
import com.dsg.nexusmod.teste.showcase.ShowcaseUi;
import com.dsg.nexusmod.teste.showcase.notificacoes.NotificacoesController;

/**
 * Exemplo dos eventos de item de menu do host: {@code badgeNumber} e
 * {@code visible}. Também demonstra navegação programática com
 * {@code ControllerRoot.showContent}.
 */
public class MenusController extends ShowcaseControllerSupport<JPanel> {

	private final JLabel statusLabel = new JLabel("Nenhum evento enviado ainda.");
	private int badge;

	public MenusController() {
		this(null);
	}

	public MenusController(PluginServices services) {
		super(new JPanel(), services);
		configurePage("Menus e badges",
				"O item de menu \"Menus e badges\" reage aos eventos tipados MenuItemBadgeChanged e "
						+ "MenuItemVisibilityChanged. Oculte o item e restaure-o pelos botões desta tela.");

		JPanel content = ShowcaseUi.verticalContent();
		ShowcaseUi.addRow(content, ShowcaseUi.sectionTitle("Badge do item de menu"));
		JPanel badgeButtons = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
		badgeButtons.add(ShowcaseUi.button("Incrementar badge", this::incrementarBadge));
		badgeButtons.add(ShowcaseUi.button("Zerar badge", this::zerarBadge));
		ShowcaseUi.addRow(content, badgeButtons);
		ShowcaseUi.addRow(content, ShowcaseUi.code("events.publish(new MenuItemBadgeChanged(\"Menus_e_badges\", 1))"));

		ShowcaseUi.addRow(content, ShowcaseUi.sectionTitle("Visibilidade do item de menu"), 10);
		JPanel visibleButtons = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
		visibleButtons.add(ShowcaseUi.button("Ocultar item de menu", () -> visibilidade(false)));
		visibleButtons.add(ShowcaseUi.button("Mostrar item de menu", () -> visibilidade(true)));
		ShowcaseUi.addRow(content, visibleButtons);
		ShowcaseUi.addRow(content, ShowcaseUi.code("events.publish(new MenuItemVisibilityChanged(\"Menus_e_badges\", false))"));

		ShowcaseUi.addRow(content, ShowcaseUi.sectionTitle("Navegação programática"), 10);
		JPanel navButtons = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
		navButtons.add(ShowcaseUi.button("Abrir Notificações", () -> {
			if (root != null) {
				root.showContent(new NotificacoesController(services));
			}
		}));
		ShowcaseUi.addRow(content, navButtons);
		ShowcaseUi.addRow(content, ShowcaseUi.code("root.showContent(new NotificacoesController())"));

		ShowcaseUi.addRow(content, ShowcaseUi.sectionTitle("Status"), 10);
		ShowcaseUi.addRow(content, statusLabel);
		ShowcaseUi.finishVertical(content);

		panel.add(content, BorderLayout.CENTER);
	}

	private void incrementarBadge() {
		badge++;
		if (events != null) {
			events.publish(new MenuItemBadgeChanged(ShowcaseMenus.eventMenuId(ShowcaseMenus.MENUS), badge));
		}
		statusLabel.setText("badgeNumber = " + badge);
	}

	private void zerarBadge() {
		badge = 0;
		if (events != null) {
			events.publish(new MenuItemBadgeChanged(ShowcaseMenus.eventMenuId(ShowcaseMenus.MENUS), 0));
		}
		statusLabel.setText("badgeNumber = 0");
	}

	private void visibilidade(boolean visivel) {
		if (events != null) {
			events.publish(new MenuItemVisibilityChanged(ShowcaseMenus.eventMenuId(ShowcaseMenus.MENUS), visivel));
		}
		statusLabel.setText(visivel ? "Item de menu exibido." : "Item de menu ocultado (use o botão Mostrar para restaurar).");
	}
}
