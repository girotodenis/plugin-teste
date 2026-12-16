package com.dsg.nexusmod.teste.showcase;

import java.awt.BorderLayout;
import java.awt.GridLayout;
import java.util.function.Supplier;

import javax.swing.BorderFactory;
import javax.swing.JPanel;
import javax.swing.JScrollPane;

import com.dsg.nexusmod.controller.ControllerContent;
import com.dsg.nexusmod.osgi.PluginServices;
import com.dsg.nexusmod.teste.paineis.ExemploCentralController;
import com.dsg.nexusmod.teste.showcase.cores.CoresController;
import com.dsg.nexusmod.teste.showcase.config.ConfiguracaoController;
import com.dsg.nexusmod.teste.showcase.icones.IconesController;
import com.dsg.nexusmod.teste.showcase.menus.MenusController;
import com.dsg.nexusmod.teste.showcase.notificacoes.NotificacoesController;
import com.dsg.nexusmod.teste.showcase.progresso.ProgressoController;

public class ShowcaseHomeController extends ShowcaseControllerSupport<JPanel> {

	public ShowcaseHomeController() {
		this(null);
	}

	public ShowcaseHomeController(PluginServices services) {
		super(new JPanel(), services);
		ShowcaseUi.configurePage(panel, "Showcase do plugin Teste",
				"Plugin de referência do NexusMod. Cada cartão abaixo executa um exemplo funcional dos pontos de "
						+ "extensão da base; abra a seção correspondente no menu Teste ou clique em Abrir.",
				null);

		JPanel grid = new JPanel(new GridLayout(0, 2, 12, 12));
		grid.setBorder(BorderFactory.createEmptyBorder(0, 0, 8, 0));
		grid.add(ShowcaseUi.card("Notificações",
				"Dispara notificações dos cinco tipos de TaskNotificationType, incluindo uma mensagem longa.",
				"notifications.addNotification(msg, TaskNotificationType.INFO)",
				this::abrirNotificacoes));
		grid.add(ShowcaseUi.card("Progresso em segundo plano",
				"Executa uma tarefa com SwingWorker e publica o progresso na barra de status do rodapé.",
				"events.publish(new Progress(valor, texto))",
				this::abrirProgresso));
		grid.add(ShowcaseUi.card("Menus e badges",
				"Atualiza o badge e a visibilidade de um item do menu lateral via eventos tipados.",
				"events.publish(new MenuItemBadgeChanged(id, n))",
				this::abrirMenus));
		grid.add(ShowcaseUi.card("Painéis e rodapé",
				"Demonstra SidePanelContributor DOCKED/OVERLAY e FooterAction com realce de estado.",
				"SidePanelContributor, FooterAction, SidePanelHost",
				this::abrirPaineis));
		grid.add(ShowcaseUi.card("Paleta de cores",
				"Gera tons das cores base e, ao clicar em uma amostra, copia HEX/RGB e dispara notificação.",
				"Toolkit.getDefaultToolkit().getSystemClipboard()",
				this::abrirCores));
		grid.add(ShowcaseUi.card("Ícones",
				"Lista os ícones do UIManager e os temas fornecidos pelo plugin icons-plugin.",
				"UIManager.getIcon(key), FlatSVGIcon, PluginIconCatalog",
				this::abrirIcones));
		grid.add(ShowcaseUi.card("Tema e configurações",
				"Mostra o tema contribuído e a configuração persistente do plugin; abre as Configurações globais.",
				"ThemeContributor, SettingsContributor, SettingsService",
				this::abrirConfiguracoes));

		JScrollPane scroll = new JScrollPane(grid);
		scroll.setBorder(BorderFactory.createEmptyBorder());
		scroll.getVerticalScrollBar().setUnitIncrement(16);
		panel.add(scroll, BorderLayout.CENTER);
	}

	private void navegar(Supplier<ControllerContent<? extends JPanel>> tela) {
		if (root != null) {
			root.showContent(tela.get());
		}
	}

	private void abrirNotificacoes() {
		navegar(() -> new NotificacoesController(services));
	}

	private void abrirProgresso() {
		navegar(() -> new ProgressoController(services));
	}

	private void abrirMenus() {
		navegar(() -> new MenusController(services));
	}

	private void abrirPaineis() {
		navegar(() -> new ExemploCentralController(services));
	}

	private void abrirCores() {
		navegar(() -> new CoresController(services));
	}

	private void abrirIcones() {
		navegar(() -> new IconesController());
	}

	private void abrirConfiguracoes() {
		navegar(() -> new ConfiguracaoController(services == null ? null : services.settings(), services));
	}
}
