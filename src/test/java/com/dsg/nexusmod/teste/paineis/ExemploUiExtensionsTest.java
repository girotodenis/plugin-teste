package com.dsg.nexusmod.teste.paineis;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.awt.Component;
import java.awt.Container;
import java.util.List;

import javax.swing.JButton;

import org.junit.jupiter.api.Test;

import com.dsg.nexusmod.di.ApplicationComposer;
import com.dsg.nexusmod.events.OpenSettingsRequested;
import com.dsg.nexusmod.teste.TesteActivator;
import com.dsg.nexusmod.teste.support.TestSupport;
import com.dsg.nexusmod.teste.support.TestSupport.FakeRoot;
import com.dsg.nexusmod.teste.support.TestSupport.FakeServices;
import com.dsg.nexusmod.ui.FooterActionDefinition;
import com.dsg.nexusmod.ui.ScreenDefinition;
import com.dsg.nexusmod.ui.SidePanelDefinition;
import com.dsg.nexusmod.ui.SidePanelMode;

class ExemploUiExtensionsTest {

	@Test
	void contribuidoresDescrevemDockedEOverlayColapsaveis() {
		ExemploPainelDockedContributor dockedProvider = new ExemploPainelDockedContributor();
		dockedProvider.services = new FakeServices();
		SidePanelDefinition docked = dockedProvider.sidePanels().get(0);
		assertEquals(ExemploUiState.DOCKED_PANEL_ID, docked.id());
		assertEquals("Exemplo Docked", docked.title());
		assertEquals(SidePanelMode.DOCKED, docked.mode());
		assertEquals(380, docked.preferredWidth());
		assertEquals(280, docked.minWidth());
		assertEquals(520, docked.maxWidth());
		assertTrue(docked.collapsible());
		assertFalse(docked.startCollapsed());
		assertEquals(10, docked.order());
		assertInstanceOf(ExemploPainelController.class, docked.create());

		ExemploPainelOverlayContributor overlayProvider = new ExemploPainelOverlayContributor();
		overlayProvider.services = new FakeServices();
		SidePanelDefinition overlay = overlayProvider.sidePanels().get(0);
		assertEquals(ExemploUiState.OVERLAY_PANEL_ID, overlay.id());
		assertEquals(SidePanelMode.OVERLAY, overlay.mode());
		assertTrue(overlay.collapsible());
		assertFalse(overlay.startCollapsed());
		assertEquals(20, overlay.order());
		assertEquals(340, overlay.preferredWidth());
		assertEquals(260, overlay.minWidth());
		assertEquals(480, overlay.maxWidth());
		assertInstanceOf(ExemploPainelController.class, overlay.create());
	}

	@Test
	void footerDiretoAlternaDockedEAtualizaRealce() {
		ExemploFooterDockedAction provider = new ExemploFooterDockedAction();
		FakeServices services = new FakeServices();
		provider.services = services;
		FooterActionDefinition action = provider.footerActions().get(0);
		FakeRoot root = new FakeRoot();
		assertFalse(action.active());

		action.onAction(root);
		assertEquals(List.of(ExemploUiState.DOCKED_PANEL_ID), root.toggled);
		assertTrue(action.active());
		assertTrue(root.refreshCount >= 1);

		action.onAction(root);
		assertEquals(2, root.toggled.size());
		assertFalse(action.active());
	}

	@Test
	void footerMenuTemItensDinamicosSeparadoresEAcoes() throws Exception {
		TestSupport.onEdt(() -> {
			ExemploFooterMenuAction provider = new ExemploFooterMenuAction();
			FakeServices services = new FakeServices();
			provider.services = services;
			FooterActionDefinition action = provider.footerActions().get(0);
			FakeRoot root = new FakeRoot();
			assertFalse(action.active());

			List<FooterActionDefinition.Item> fechado = action.items();
			assertEquals(7, fechado.size());
			assertEquals("Abrir painel DOCKED", fechado.get(0).text());
			assertEquals("Abrir painel OVERLAY", fechado.get(1).text());
			assertTrue(fechado.get(2).isSeparator());
			assertEquals("Recolher painel", fechado.get(3).text());
			assertFalse(fechado.get(3).enabled());
			assertTrue(fechado.get(5).isSeparator());
			assertEquals("Configurações globais", fechado.get(6).text());

			fechado.get(0).action().accept(root);
			assertEquals(List.of(ExemploUiState.DOCKED_PANEL_ID), root.opened);
			assertTrue(action.active());
			assertTrue(root.refreshCount >= 1);

			List<FooterActionDefinition.Item> aberto = action.items();
			assertEquals("Fechar painel DOCKED", aberto.get(0).text());
			assertTrue(aberto.get(3).enabled());

			aberto.get(3).action().accept(root);
			assertEquals(1, root.collapseCount);
			aberto.get(4).action().accept(root);
			assertEquals(1, root.expandCount);
			aberto.get(6).action().accept(root);
			assertEquals(1, services.published.stream().filter(OpenSettingsRequested.class::isInstance).count());

			aberto.get(1).action().accept(root);
			ExemploUiState state = ExemploUiState.from(services);
			assertTrue(state.isOverlayVisible());
			assertFalse(state.isDockedVisible());
		});
	}

	@Test
	void controllerDoPainelDisparaCicloDeVidaEAtualizaRodape() throws Exception {
		TestSupport.onEdt(() -> {
			FakeRoot root = new FakeRoot();
			FakeServices services = new FakeServices();
			ExemploPainelController controller = new ExemploPainelController(
					ExemploUiState.DOCKED_PANEL_ID, "Título", "Descrição", services);
			ExemploUiState state = ExemploUiState.from(services);

			controller.onInit(root);
			assertFalse(state.isDockedVisible());
			assertEquals(0, root.refreshCount);

			controller.onChage(root);
			assertTrue(state.isDockedVisible());
			assertEquals(1, root.refreshCount);

			JButton fechar = findButton(controller.getPanel(), "Fechar painel");
			assertNotNull(fechar);
			fechar.doClick();
			assertEquals(1, root.closeCount);

			controller.onHide();
			assertFalse(state.isDockedVisible());
			assertEquals(2, root.refreshCount);

			controller.onChage(root);
			assertTrue(state.isDockedVisible());
			controller.onDispose();
			assertFalse(state.isDockedVisible());
			assertEquals(4, root.refreshCount);
		});
	}

	@Test
	void telaCentralComparaCaminhosEScreensDoPlugin() throws Exception {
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

			TesteActivator.ShowcaseExtension extension = new TesteActivator.ShowcaseExtension();
			new ApplicationComposer().configureExtension(extension, services);
			ScreenDefinition exemplo = extension.screens().stream()
					.filter(screen -> "Painéis e rodapé".equals(screen.title()))
					.findFirst()
					.orElseThrow();
			assertEquals("Teste", exemplo.group());
			assertEquals(5, exemplo.order());
			assertInstanceOf(ExemploCentralController.class, exemplo.create());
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
