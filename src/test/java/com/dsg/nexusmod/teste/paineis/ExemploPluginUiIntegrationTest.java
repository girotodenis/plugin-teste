package com.dsg.nexusmod.teste.paineis;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.awt.Component;
import java.awt.Container;
import java.awt.event.MouseEvent;
import java.util.ArrayList;
import java.util.List;

import javax.swing.JLabel;

import org.junit.jupiter.api.Test;

import com.dsg.nexusmod.teste.support.TestSupport;
import com.dsg.nexusmod.teste.support.TestSupport.FakeServices;
import com.dsg.nexusmod.teste.support.TestSupport.InMemorySettings;
import com.dsg.nexusmod.ui.FooterActionDefinition;
import com.dsg.nexusmod.ui.SidePanelDefinition;
import com.dsg.nexusmod.ui.SidePanelMode;
import com.dsg.ui.AppController;
import com.dsg.ui.JPanelApp;
import com.formdev.flatlaf.FlatDarculaLaf;

class ExemploPluginUiIntegrationTest {

	private static final String PLUGIN_ID = "teste-plugin";

	@Test
	void rodapeDiretoAlternaDockedColapsaEExpandir() throws Exception {
		TestSupport.onEdt(() -> {
			InMemorySettings settings = new InMemorySettings();
			FakeServices services = new FakeServices(settings);
			JPanelApp app = new JPanelApp(FlatDarculaLaf.class);
			AppController controller = new AppController(app, null);
			controller.setAppServices(null, settings);
			ExemploFooterDockedAction footerProvider = new ExemploFooterDockedAction();
			footerProvider.services = services;
			FooterActionDefinition footer = footerProvider.footerActions().get(0);
			ExemploPainelDockedContributor dockedProvider = new ExemploPainelDockedContributor();
			dockedProvider.services = services;
			ExemploPainelOverlayContributor overlayProvider = new ExemploPainelOverlayContributor();
			overlayProvider.services = services;
			dockedProvider.sidePanels().forEach(def -> controller.addSidePanel(def, PLUGIN_ID));
			overlayProvider.sidePanels().forEach(def -> controller.addSidePanel(def, PLUGIN_ID));
			controller.addFooterAction(footer, PLUGIN_ID);

			JLabel label = findLabelByTooltip(app, footer.tooltip());
			assertNotNull(label);
			assertFalse(label.isOpaque());

			click(label);
			assertTrue(controller.isSidePanelOpen());
			assertEquals(ExemploUiState.DOCKED_PANEL_ID, app.getActiveSidePanelId());
			assertEquals(SidePanelMode.DOCKED, app.getActiveSidePanelMode());
			assertTrue(footer.active());

			controller.collapseSidePanel();
			assertTrue(controller.isSidePanelCollapsed());
			assertFalse(footer.active());

			controller.expandSidePanel();
			assertFalse(controller.isSidePanelCollapsed());
			assertTrue(footer.active());

			click(findLabelByTooltip(app, footer.tooltip()));
			assertFalse(controller.isSidePanelOpen());
		});
	}

	@Test
	void menuAbreOverlayColapsavelComRealce() throws Exception {
		TestSupport.onEdt(() -> {
			InMemorySettings settings = new InMemorySettings();
			FakeServices services = new FakeServices(settings);
			JPanelApp app = new JPanelApp(FlatDarculaLaf.class);
			AppController controller = new AppController(app, null);
			controller.setAppServices(null, settings);
			ExemploFooterMenuAction provider = new ExemploFooterMenuAction();
			provider.services = services;
			FooterActionDefinition menu = provider.footerActions().get(0);
			ExemploPainelOverlayContributor overlayProvider = new ExemploPainelOverlayContributor();
			overlayProvider.services = services;
			overlayProvider.sidePanels().forEach(def -> controller.addSidePanel(def, PLUGIN_ID));
			controller.addFooterAction(menu, PLUGIN_ID);

			JLabel label = findLabelByTooltip(app, menu.tooltip());
			assertNotNull(label);
			assertFalse(menu.items().get(3).enabled());
			menu.items().get(1).action().accept(controller);

			assertTrue(controller.isSidePanelOpen());
			assertEquals(ExemploUiState.OVERLAY_PANEL_ID, app.getActiveSidePanelId());
			assertEquals(340, app.getSidePanelWidth(ExemploUiState.OVERLAY_PANEL_ID));
			assertTrue(menu.active());
			assertTrue(findLabelByTooltip(app, menu.tooltip()).isOpaque());
			assertTrue(menu.items().get(3).enabled());

			menu.items().get(1).action().accept(controller);
			assertFalse(controller.isSidePanelOpen());
			assertFalse(menu.active());
		});
	}

	@Test
	void estadoDoExemploEhPersistidoERestaurado() throws Exception {
		InMemorySettings settings = new InMemorySettings();
		TestSupport.onEdt(() -> {
			JPanelApp app = new JPanelApp(FlatDarculaLaf.class);
			AppController controller = new AppController(app, null);
			controller.setAppServices(null, settings);
			ExemploPainelDockedContributor provider = new ExemploPainelDockedContributor();
			provider.services = new FakeServices(settings);
			provider.sidePanels().forEach(def -> controller.addSidePanel(def, PLUGIN_ID));
			controller.openSidePanel(ExemploUiState.DOCKED_PANEL_ID);
			app.setSidePanelWidth(ExemploUiState.DOCKED_PANEL_ID, 420);
			controller.collapseSidePanel();

			assertTrue(controller.isSidePanelOpen());
			assertTrue(controller.isSidePanelCollapsed());
			assertEquals("true", settings.get("system",
					"sidePanel." + ExemploUiState.DOCKED_PANEL_ID + ".open", ""));
			assertEquals("420", settings.get("system",
					"sidePanel." + ExemploUiState.DOCKED_PANEL_ID + ".width", ""));
			assertEquals("true", settings.get("system",
					"sidePanel." + ExemploUiState.DOCKED_PANEL_ID + ".collapsed", ""));
		});

		TestSupport.onEdt(() -> {
			JPanelApp app = new JPanelApp(FlatDarculaLaf.class);
			AppController controller = new AppController(app, null);
			controller.setAppServices(null, settings);
			ExemploPainelDockedContributor provider = new ExemploPainelDockedContributor();
			provider.services = new FakeServices(settings);
			provider.sidePanels().forEach(def -> controller.addSidePanel(def, PLUGIN_ID));

			assertTrue(controller.isSidePanelOpen());
			assertTrue(controller.isSidePanelCollapsed());
			assertEquals(420, app.getSidePanelWidth(ExemploUiState.DOCKED_PANEL_ID));
		});
	}

	@Test
	void removerPluginLimpaRodapeEPaineisDoExemplo() throws Exception {
		TestSupport.onEdt(() -> {
			InMemorySettings settings = new InMemorySettings();
			FakeServices services = new FakeServices(settings);
			JPanelApp app = new JPanelApp(FlatDarculaLaf.class);
			AppController controller = new AppController(app, null);
			controller.setAppServices(null, settings);
			ExemploFooterDockedAction footerProvider = new ExemploFooterDockedAction();
			footerProvider.services = services;
			FooterActionDefinition footer = footerProvider.footerActions().get(0);
			ExemploFooterMenuAction menuProvider = new ExemploFooterMenuAction();
			menuProvider.services = services;
			FooterActionDefinition menu = menuProvider.footerActions().get(0);
			ExemploPainelDockedContributor dockedProvider = new ExemploPainelDockedContributor();
			dockedProvider.services = services;
			ExemploPainelOverlayContributor overlayProvider = new ExemploPainelOverlayContributor();
			overlayProvider.services = services;
			dockedProvider.sidePanels().forEach(def -> controller.addSidePanel(def, PLUGIN_ID));
			overlayProvider.sidePanels().forEach(def -> controller.addSidePanel(def, PLUGIN_ID));
			controller.addFooterAction(footer, PLUGIN_ID);
			controller.addFooterAction(menu, PLUGIN_ID);
			controller.openSidePanel(ExemploUiState.DOCKED_PANEL_ID);

			assertNotNull(findLabelByTooltip(app, footer.tooltip()));
			controller.removeMenuByPlugin(PLUGIN_ID);

			assertFalse(controller.isSidePanelOpen());
			assertFalse(app.hasSidePanel(ExemploUiState.DOCKED_PANEL_ID));
			assertFalse(app.hasSidePanel(ExemploUiState.OVERLAY_PANEL_ID));
			assertNull(findLabelByTooltip(app, footer.tooltip()));
			assertNull(findLabelByTooltip(app, menu.tooltip()));
		});
	}

	@Test
	void telaCentralConviveComPainelAberto() throws Exception {
		TestSupport.onEdt(() -> {
			InMemorySettings settings = new InMemorySettings();
			FakeServices services = new FakeServices(settings);
			JPanelApp app = new JPanelApp(FlatDarculaLaf.class);
			AppController controller = new AppController(app, null);
			controller.setAppServices(null, settings);
			ExemploPainelDockedContributor provider = new ExemploPainelDockedContributor();
			provider.services = services;
			provider.sidePanels().forEach(def -> controller.addSidePanel(def, PLUGIN_ID));
			controller.openSidePanel(ExemploUiState.DOCKED_PANEL_ID);

			ExemploCentralController central = new ExemploCentralController();
			controller.showContent(central);

			assertNotNull(central.getPanel().getParent());
			assertTrue(controller.isSidePanelOpen());
		});
	}

	private static void click(JLabel label) {
		assertNotNull(label);
		label.dispatchEvent(new MouseEvent(label, MouseEvent.MOUSE_CLICKED, System.currentTimeMillis(), 0, 4, 4, 1,
				false, MouseEvent.BUTTON1));
	}

	private static JLabel findLabelByTooltip(Container root, String tooltip) {
		for (JLabel label : findAll(root, JLabel.class)) {
			if (tooltip.equals(label.getToolTipText())) {
				return label;
			}
		}
		return null;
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
