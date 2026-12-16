package com.dsg.nexusmod.teste.paineis;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.awt.Component;
import java.awt.Container;
import java.util.List;

import javax.swing.JButton;
import javax.swing.JPanel;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import com.dsg.nexusmod.events.OpenSettingsRequested;
import com.dsg.nexusmod.controller.ControllerContent;
import com.dsg.nexusmod.controller.MenuHost;
import com.dsg.nexusmod.controller.SidePanelHost;
import com.dsg.nexusmod.teste.TesteActivator;
import com.dsg.nexusmod.teste.support.TestSupport;
import com.dsg.nexusmod.teste.support.TestSupport.FakeRoot;
import com.dsg.nexusmod.teste.support.TestSupport.FakeServices;
import com.dsg.nexusmod.ui.FooterMenuItem;
import com.dsg.nexusmod.ui.SidePanelMode;

class ExemploUiExtensionsTest {

	@BeforeEach
	void resetState() {
		ExemploUiState.reset();
	}

	@Test
	void contribuidoresDescrevemDockedEOverlayColapsaveis() {
		ExemploPainelDockedContributor docked = new ExemploPainelDockedContributor();
		assertEquals(ExemploUiState.DOCKED_PANEL_ID, docked.id());
		assertEquals("Exemplo Docked", docked.title());
		assertEquals(SidePanelMode.DOCKED, docked.mode());
		assertEquals(380, docked.preferredWidth());
		assertEquals(280, docked.minWidth());
		assertEquals(520, docked.maxWidth());
		assertTrue(docked.collapsible());
		assertFalse(docked.startCollapsed());
		assertEquals(10, docked.order());
		ControllerContent<? extends JPanel> dockedController = docked.createController();
		assertInstanceOf(ExemploPainelController.class, dockedController);
		assertNotNull(dockedController.getPanel());

		ExemploPainelOverlayContributor overlay = new ExemploPainelOverlayContributor();
		assertEquals(ExemploUiState.OVERLAY_PANEL_ID, overlay.id());
		assertEquals(SidePanelMode.OVERLAY, overlay.mode());
		assertTrue(overlay.collapsible());
		assertFalse(overlay.startCollapsed());
		assertEquals(20, overlay.order());
		assertEquals(340, overlay.preferredWidth());
		assertEquals(260, overlay.minWidth());
		assertEquals(480, overlay.maxWidth());
		assertInstanceOf(ExemploPainelController.class, overlay.createController());
	}

	@Test
	void footerDiretoAlternaDockedEAtualizaRealce() {
		ExemploFooterDockedAction action = new ExemploFooterDockedAction();
		FakeRoot root = new FakeRoot();
		SidePanelHost host = root;
		assertFalse(action.active());

		action.onAction(host);
		assertEquals(List.of(ExemploUiState.DOCKED_PANEL_ID), root.toggled);
		assertTrue(action.active());
		assertTrue(root.refreshCount >= 1);

		action.onAction(host);
		assertEquals(2, root.toggled.size());
		assertFalse(action.active());
	}

	@Test
	void footerMenuTemItensDinamicosSeparadoresEAcoes() throws Exception {
		TestSupport.onEdt(() -> {
			ExemploFooterMenuAction action = new ExemploFooterMenuAction();
			FakeServices services = new FakeServices();
			action.bindServices(services);
			FakeRoot root = new FakeRoot();
			assertFalse(action.active());

			List<FooterMenuItem> fechado = action.menuItems();
			assertEquals(7, fechado.size());
			assertEquals("Abrir painel DOCKED", fechado.get(0).text());
			assertEquals("Abrir painel OVERLAY", fechado.get(1).text());
			assertTrue(fechado.get(2).isSeparator());
			assertEquals("Recolher painel", fechado.get(3).text());
			assertFalse(fechado.get(3).enabled());
			assertEquals("Expandir painel", fechado.get(4).text());
			assertFalse(fechado.get(4).enabled());
			assertTrue(fechado.get(5).isSeparator());
			assertEquals("Configurações globais", fechado.get(6).text());

			fechado.get(0).action().accept(root);
			assertEquals(List.of(ExemploUiState.DOCKED_PANEL_ID), root.opened);
			assertTrue(action.active());
			assertTrue(root.refreshCount >= 1);

			List<FooterMenuItem> aberto = action.menuItems();
			assertEquals("Fechar painel DOCKED", aberto.get(0).text());
			assertTrue(aberto.get(3).enabled());
			assertTrue(aberto.get(4).enabled());

			aberto.get(3).action().accept(root);
			assertEquals(1, root.collapseCount);
			aberto.get(4).action().accept(root);
			assertEquals(1, root.expandCount);
			aberto.get(6).action().accept(root);
			assertEquals(1, services.published.stream().filter(OpenSettingsRequested.class::isInstance).count());

			aberto.get(1).action().accept(root);
			assertEquals(List.of(ExemploUiState.DOCKED_PANEL_ID, ExemploUiState.OVERLAY_PANEL_ID), root.opened);
			ExemploUiState state = ExemploUiState.from(services);
			assertTrue(state.isOverlayVisible());
			assertFalse(state.isDockedVisible());
			List<FooterMenuItem> overlayAberto = action.menuItems();
			assertEquals("Abrir painel DOCKED", overlayAberto.get(0).text());
			assertEquals("Fechar painel OVERLAY", overlayAberto.get(1).text());

			overlayAberto.get(1).action().accept(root);
			assertEquals(1, root.closeCount);
			assertFalse(state.isOverlayVisible());
			assertFalse(action.active());
		});
	}

	@Test
	void controllerDoPainelDisparaCicloDeVidaEAtualizaRodape() throws Exception {
		TestSupport.onEdt(() -> {
			FakeRoot root = new FakeRoot();
			ExemploPainelController controller = new ExemploPainelController(
					ExemploUiState.DOCKED_PANEL_ID, "Título", "Descrição");

			controller.onInit(root);
			assertFalse(ExemploUiState.get().isDockedVisible());
			assertEquals(0, root.refreshCount);

			controller.onChage(root);
			assertTrue(ExemploUiState.get().isDockedVisible());
			assertEquals(1, root.refreshCount);

			JButton fechar = findButton(controller.getPanel(), "Fechar painel");
			assertNotNull(fechar);
			fechar.doClick();
			assertEquals(1, root.closeCount);

			controller.onHide();
			assertFalse(ExemploUiState.get().isDockedVisible());
			assertEquals(2, root.refreshCount);

			controller.onChage(root);
			assertTrue(ExemploUiState.get().isDockedVisible());
			controller.onDispose();
			assertFalse(ExemploUiState.get().isDockedVisible());
			assertEquals(4, root.refreshCount);
		});
	}

	@Test
	void telaCentralComparaCaminhosEItemMenuRegistraExemplo() throws Exception {
		TestSupport.onEdt(() -> {
			FakeRoot root = new FakeRoot();
			FakeServices services = new FakeServices();
			ExemploCentralController central = new ExemploCentralController(services);
			central.onInit(root);
			central.onChage(root);

			findButton(central.getPanel(), "Abrir DOCKED").doClick();
			findButton(central.getPanel(), "Alternar DOCKED").doClick();
			findButton(central.getPanel(), "Abrir OVERLAY").doClick();
			findButton(central.getPanel(), "Recolher painel").doClick();
			findButton(central.getPanel(), "Expandir painel").doClick();
			findButton(central.getPanel(), "Fechar painel").doClick();
			findButton(central.getPanel(), "Configurações globais").doClick();

			assertEquals(List.of(ExemploUiState.DOCKED_PANEL_ID, ExemploUiState.OVERLAY_PANEL_ID), root.opened);
			assertEquals(List.of(ExemploUiState.DOCKED_PANEL_ID), root.toggled);
			assertEquals(1, root.collapseCount);
			assertEquals(1, root.expandCount);
			assertEquals(1, root.closeCount);
			assertEquals(1, services.published.stream().filter(OpenSettingsRequested.class::isInstance).count());

			FakeRoot menuRoot = new FakeRoot();
			new TesteActivator.ItemMenuImpl().addItemMenu((MenuHost) menuRoot, null);
			var exemplo = menuRoot.menuItems.stream()
					.filter(item -> "Painéis e rodapé".equals(item.getText()))
					.findFirst()
					.orElseThrow();
			assertEquals("Teste", exemplo.getGroup());
			assertEquals(5, exemplo.getOrder());
			ControllerContent<?> content = exemplo.getController();
			assertInstanceOf(ExemploCentralController.class, content);
			assertSame(central.getPanel().getClass(), content.getPanel().getClass());
		});
	}

	private static JButton findButton(Container root, String text) {
		for (Component component : root.getComponents()) {
			if (component instanceof JButton button && text.equals(button.getText())) {
				return button;
			}
			if (component instanceof Container container) {
				JButton found = findButton(container, text);
				if (found != null) {
					return found;
				}
			}
		}
		return null;
	}
}
