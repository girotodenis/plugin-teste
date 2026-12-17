package com.dsg.nexusmod.teste.showcase;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.awt.Color;
import java.awt.Component;
import java.awt.Container;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.atomic.AtomicBoolean;

import javax.swing.JButton;
import javax.swing.JCheckBox;
import javax.swing.JTabbedPane;
import javax.swing.SwingUtilities;

import org.junit.jupiter.api.Test;

import com.dsg.nexusmod.di.ApplicationComposer;
import com.dsg.nexusmod.controller.UiHost;
import com.dsg.nexusmod.events.MenuItemBadgeChanged;
import com.dsg.nexusmod.events.MenuItemVisibilityChanged;
import com.dsg.nexusmod.events.OpenSettingsRequested;
import com.dsg.nexusmod.controller.ControllerContent;
import com.dsg.nexusmod.model.Progress;
import com.dsg.nexusmod.teste.ShowcaseMenus;
import com.dsg.nexusmod.teste.TesteActivator;
import com.dsg.nexusmod.teste.TesteSettings;
import com.dsg.nexusmod.teste.paineis.ExemploCentralController;
import com.dsg.nexusmod.teste.showcase.config.ConfiguracaoController;
import com.dsg.nexusmod.teste.showcase.cores.CoresController;
import com.dsg.nexusmod.teste.showcase.cores.PaletaCores;
import com.dsg.nexusmod.teste.showcase.icones.IconesController;
import com.dsg.nexusmod.teste.showcase.menus.MenusController;
import com.dsg.nexusmod.teste.showcase.notificacoes.NotificacoesController;
import com.dsg.nexusmod.teste.showcase.progresso.ProgressoController;
import com.dsg.nexusmod.teste.support.TestSupport;
import com.dsg.nexusmod.teste.support.TestSupport.FakeRoot;
import com.dsg.nexusmod.teste.support.TestSupport.FakeServices;
import com.dsg.nexusmod.teste.support.TestSupport.InMemorySettings;
import com.dsg.nexusmod.ui.TaskNotificationType;

class ShowcaseTest {

	@Test
	void menuRegistraOsItensDoShowcaseOrdenados() {
		FakeRoot root = new FakeRoot();
		TesteActivator.ShowcaseExtension extension = new TesteActivator.ShowcaseExtension();
		new ApplicationComposer().configureExtension(extension, new FakeServices());
		extension.screens().forEach(root::addMenuItem);

		assertEquals(List.of(
				ShowcaseMenus.HOME,
				ShowcaseMenus.NOTIFICACOES,
				ShowcaseMenus.PROGRESSO,
				ShowcaseMenus.MENUS,
				ShowcaseMenus.PAINEIS,
				ShowcaseMenus.CORES,
				ShowcaseMenus.ICONES,
				ShowcaseMenus.CONFIGURACOES,
				ShowcaseMenus.OAUTH),
				root.menuItems.stream().map(item -> item.title()).toList());
		for (int i = 0; i < root.menuItems.size(); i++) {
			var item = root.menuItems.get(i);
			assertEquals(ShowcaseMenus.GROUP, item.group());
			assertEquals(i + 1, item.order());
			Object controller = item.create();
			assertNotNull(controller);
		}
	}

	@Test
	void homeAbreCadaExemplo() throws Exception {
		TestSupport.onEdt(() -> {
			FakeRoot root = new FakeRoot();
			ShowcaseHomeController home = new ShowcaseHomeController();
			home.onInit(root);
			home.onChage(root);

			List<JButton> abrir = findAll(home.getPanel(), JButton.class).stream()
					.filter(button -> "Abrir".equals(button.getText()))
					.toList();
			assertEquals(7, abrir.size());
			List<Class<?>> esperadas = List.of(
					NotificacoesController.class,
					ProgressoController.class,
					MenusController.class,
					ExemploCentralController.class,
					CoresController.class,
					IconesController.class,
					ConfiguracaoController.class);
			for (int i = 0; i < abrir.size(); i++) {
				abrir.get(i).doClick();
				assertEquals(esperadas.get(i), root.shownContents.get(i).getClass());
			}
		});
	}

	@Test
	void notificacoesEnviamTodosOsTiposEMensagemLonga() throws Exception {
		TestSupport.onEdt(() -> {
			FakeRoot root = new FakeRoot();
			NotificacoesController controller = new NotificacoesController();
			controller.onInit(root);

			for (TaskNotificationType type : TaskNotificationType.values()) {
				findButton(controller.getPanel(), "Enviar " + type).doClick();
			}
			findButton(controller.getPanel(), "Enviar mensagem longa").doClick();

			assertEquals(TaskNotificationType.values().length + 1, root.notifications.size());
			for (TaskNotificationType type : TaskNotificationType.values()) {
				assertTrue(root.notifications.stream().anyMatch(n -> n.type() == type));
			}
			String ultima = root.notifications.getLast().message();
			assertTrue(ultima.contains("muito longa"));
		});
	}

	@Test
	void menusDisparamEventosDeBadgeVisibilidadeENavegam() throws Exception {
		TestSupport.onEdt(() -> {
			FakeRoot root = new FakeRoot();
			FakeServices services = new FakeServices();
			MenusController controller = new MenusController(services);
			controller.onInit(root);

			findButton(controller.getPanel(), "Incrementar badge").doClick();
			findButton(controller.getPanel(), "Incrementar badge").doClick();
			findButton(controller.getPanel(), "Zerar badge").doClick();
			findButton(controller.getPanel(), "Ocultar item de menu").doClick();
			findButton(controller.getPanel(), "Mostrar item de menu").doClick();
			findButton(controller.getPanel(), "Abrir Notificações").doClick();

			assertEquals(List.of(
					new MenuItemBadgeChanged("Menus_e_badges", 1),
					new MenuItemBadgeChanged("Menus_e_badges", 2),
					new MenuItemBadgeChanged("Menus_e_badges", 0),
					new MenuItemVisibilityChanged("Menus_e_badges", false),
					new MenuItemVisibilityChanged("Menus_e_badges", true)),
					services.published.stream()
							.filter(event -> event instanceof MenuItemBadgeChanged
									|| event instanceof MenuItemVisibilityChanged)
							.toList());
			assertEquals(NotificacoesController.class, root.shownContents.getFirst().getClass());
		});
	}

	@Test
	void progressoExecutaWorkerEPublicaConclusao() throws Exception {
		FakeRoot root = new FakeRoot();
		FakeServices services = new FakeServices();
		ProgressoController controller = new ProgressoController(services, 1);
		TestSupport.onEdt(() -> {
			controller.onInit(root);
			findButton(controller.getPanel(), "Iniciar progresso").doClick();
		});

		boolean concluido = false;
		long deadline = System.currentTimeMillis() + 3000;
		while (System.currentTimeMillis() < deadline && !concluido) {
			Thread.sleep(20);
			AtomicBoolean encontrado = new AtomicBoolean();
			SwingUtilities.invokeAndWait(() -> encontrado.set(services.published.stream()
					.filter(Progress.class::isInstance)
					.map(Progress.class::cast)
					.anyMatch(progress -> progress.getMessage().contains("concluído"))));
			concluido = encontrado.get();
		}
		assertTrue(concluido, "Tarefa de progresso não concluiu no prazo");
	}

	@Test
	void configuracaoPersisteChaveEAbreConfiguracoesGlobais() throws Exception {
		InMemorySettings settings = new InMemorySettings();
		TestSupport.onEdt(() -> {
			FakeRoot root = new FakeRoot();
			FakeServices services = new FakeServices(settings);
			ConfiguracaoController controller = new ConfiguracaoController(settings, services);
			controller.onInit(root);
			controller.onChage(root);

			JCheckBox check = findAll(controller.getPanel(), JCheckBox.class).getFirst();
			assertFalse(check.isSelected());
			check.doClick();
			assertTrue(TesteSettings.isShowTip(settings));
			assertEquals("true", settings.get(TesteSettings.NAMESPACE, TesteSettings.SHOW_TIP, "false"));

			findButton(controller.getPanel(), "Abrir Configurações globais").doClick();
			assertTrue(services.published.stream().anyMatch(OpenSettingsRequested.class::isInstance));
		});
	}

	@Test
	void paletaGeraTonsEConverteCores() {
		List<Color> tons = PaletaCores.gerarTons(Color.RED, 50);
		assertEquals(101, tons.size());
		assertEquals(Color.RED, tons.get(50));
		assertEquals("#FF0000", PaletaCores.paraHex(Color.RED));
		assertEquals("255, 0, 0", PaletaCores.paraRgb(Color.RED));
	}

	@Test
	void iconesExibeAbasDoSistemaEPlugin() throws Exception {
		TestSupport.onEdt(() -> {
			FakeRoot root = new FakeRoot();
			IconesController controller = new IconesController();
			controller.onInit(root);
			JTabbedPane tabs = findAll(controller.getPanel(), JTabbedPane.class).getFirst();
			assertEquals(2, tabs.getTabCount());
			assertTrue(tabs.getTitleAt(0).startsWith("Sistema ("));
			assertTrue(tabs.getTitleAt(1).startsWith("icons-plugin ("));
		});
	}

	@Test
	void botaoVoltarRetornaAoShowcase() throws Exception {
		TestSupport.onEdt(() -> {
			FakeRoot root = new FakeRoot();
			NotificacoesController controller = new NotificacoesController();
			controller.onInit(root);
			findButton(controller.getPanel(), "Voltar ao Showcase").doClick();
			assertEquals(ShowcaseHomeController.class, root.shownContents.getFirst().getClass());
		});
	}

	private static JButton findButton(Container root, String text) {
		for (JButton button : findAll(root, JButton.class)) {
			if (text.equals(button.getText())) {
				return button;
			}
		}
		throw new AssertionError("Botão não encontrado: " + text);
	}

	private static <T extends Component> List<T> findAll(Container root, Class<T> type) {
		List<T> found = new ArrayList<>();
		for (Component component : root.getComponents()) {
			if (type.isInstance(component)) {
				found.add(type.cast(component));
			}
			if (component instanceof Container container) {
				found.addAll(findAll(container, type));
			}
		}
		return found;
	}
}
