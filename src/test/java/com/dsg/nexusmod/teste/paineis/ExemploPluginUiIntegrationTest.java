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

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import com.dsg.nexusmod.teste.support.TestSupport;
import com.dsg.nexusmod.teste.support.TestSupport.InMemorySettings;
import com.dsg.nexusmod.ui.FooterMenuItem;
import com.dsg.nexusmod.ui.SidePanelMode;
import com.dsg.ui.AppController;
import com.dsg.ui.JPanelApp;
import com.formdev.flatlaf.FlatDarculaLaf;

class ExemploPluginUiIntegrationTest {

	private static final String PLUGIN_ID = "teste-plugin";

	@BeforeEach
	void resetState() {
		ExemploUiState.reset();
	}

	@Test
	void rodapeDiretoAlternaDockedColapsaEExpandir() throws Exception {
		TestSupport.onEdt(() -> {
			InMemorySettings settings = new InMemorySettings();
			JPanelApp app = new JPanelApp(FlatDarculaLaf.class);
			AppController controller = new AppController(app, null);
			controller.setAppServices(null, settings);
			ExemploFooterDockedAction footer = new ExemploFooterDockedAction();
			controller.addSidePanel(new ExemploPainelDockedContributor(), PLUGIN_ID);
			controller.addSidePanel(new ExemploPainelOverlayContributor(), PLUGIN_ID);
			controller.addFooterAction(footer, PLUGIN_ID);

			JLabel label = findLabelByTooltip(app, footer.tooltip());
			assertNotNull(label);
			assertFalse(label.isOpaque());

			click(label);
			assertTrue(controller.isSidePanelOpen());
			assertEquals(ExemploUiState.DOCKED_PANEL_ID, app.getActiveSidePanelId());
			assertEquals(SidePanelMode.DOCKED, app.getActiveSidePanelMode());
			assertTrue(footer.active());
			assertTrue(findLabelByTooltip(app, footer.tooltip()).isOpaque());

			controller.collapseSidePanel();
			assertTrue(controller.isSidePanelCollapsed());
			assertFalse(footer.active());
			assertFalse(findLabelByTooltip(app, footer.tooltip()).isOpaque());

			controller.expandSidePanel();
			assertFalse(controller.isSidePanelCollapsed());
			assertTrue(footer.active());

			click(findLabelByTooltip(app, footer.tooltip()));
			assertFalse(controller.isSidePanelOpen());
			assertFalse(footer.active());
		});
	}

	@Test
	void menuAbreOverlayColapsavelComRealce() throws Exception {
		TestSupport.onEdt(() -> {
			InMemorySettings settings = new InMemorySettings();
			JPanelApp app = new JPanelApp(FlatDarculaLaf.class);
			AppController controller = new AppController(app, null);
			controller.setAppServices(null, settings);
			ExemploFooterMenuAction menu = new ExemploFooterMenuAction();
			controller.addSidePanel(new ExemploPainelOverlayContributor(), PLUGIN_ID);
			controller.addFooterAction(menu, PLUGIN_ID);

			JLabel label = findLabelByTooltip(app, menu.tooltip());
			assertNotNull(label);
			assertFalse(label.isOpaque());

			List<FooterMenuItem> fechado = menu.menuItems();
			assertFalse(fechado.get(3).enabled());
			assertEquals("Abrir painel OVERLAY", fechado.get(1).text());
			fechado.get(1).action().accept(controller);

			assertTrue(controller.isSidePanelOpen());
			assertEquals(ExemploUiState.OVERLAY_PANEL_ID, app.getActiveSidePanelId());
			assertEquals(SidePanelMode.OVERLAY, app.getActiveSidePanelMode());
			assertEquals(340, app.getSidePanelWidth(ExemploUiState.OVERLAY_PANEL_ID));
			assertTrue(menu.active());
			assertTrue(findLabelByTooltip(app, menu.tooltip()).isOpaque());
			assertTrue(menu.menuItems().get(3).enabled());

			controller.collapseSidePanel();
			assertTrue(controller.isSidePanelCollapsed());
			assertFalse(menu.active());

			controller.expandSidePanel();
			assertFalse(controller.isSidePanelCollapsed());
			assertTrue(menu.active());

			menu.menuItems().get(1).action().accept(controller);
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
			controller.addSidePanel(new ExemploPainelDockedContributor(), PLUGIN_ID);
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
			assertEquals(ExemploUiState.DOCKED_PANEL_ID, settings.get("system", "sidePanel.active", ""));
		});

		ExemploUiState.reset();
		TestSupport.onEdt(() -> {
			JPanelApp app = new JPanelApp(FlatDarculaLaf.class);
			AppController controller = new AppController(app, null);
			controller.setAppServices(null, settings);
			controller.addSidePanel(new ExemploPainelDockedContributor(), PLUGIN_ID);

			assertTrue(controller.isSidePanelOpen());
			assertTrue(controller.isSidePanelCollapsed());
			assertEquals(420, app.getSidePanelWidth(ExemploUiState.DOCKED_PANEL_ID));
			assertEquals(ExemploUiState.DOCKED_PANEL_ID, app.getActiveSidePanelId());
		});
	}

	@Test
	void removerPluginLimpaRodapeEPaineisDoExemplo() throws Exception {
		TestSupport.onEdt(() -> {
			InMemorySettings settings = new InMemorySettings();
			JPanelApp app = new JPanelApp(FlatDarculaLaf.class);
			AppController controller = new AppController(app, null);
			controller.setAppServices(null, settings);
			ExemploFooterDockedAction footer = new ExemploFooterDockedAction();
			ExemploFooterMenuAction menu = new ExemploFooterMenuAction();
			controller.addSidePanel(new ExemploPainelDockedContributor(), PLUGIN_ID);
			controller.addSidePanel(new ExemploPainelOverlayContributor(), PLUGIN_ID);
			controller.addFooterAction(footer, PLUGIN_ID);
			controller.addFooterAction(menu, PLUGIN_ID);
			controller.openSidePanel(ExemploUiState.DOCKED_PANEL_ID);

			assertTrue(footer.active());
			assertNotNull(findLabelByTooltip(app, footer.tooltip()));
			assertNotNull(findLabelByTooltip(app, menu.tooltip()));

			controller.removeMenuByPlugin(PLUGIN_ID);

			assertFalse(controller.isSidePanelOpen());
			assertFalse(app.hasSidePanel(ExemploUiState.DOCKED_PANEL_ID));
			assertFalse(app.hasSidePanel(ExemploUiState.OVERLAY_PANEL_ID));
			assertNull(findLabelByTooltip(app, footer.tooltip()));
			assertNull(findLabelByTooltip(app, menu.tooltip()));
			assertFalse(footer.active());
			assertFalse(menu.active());
		});
	}

	@Test
	void telaCentralConviveComPainelAberto() throws Exception {
		TestSupport.onEdt(() -> {
			InMemorySettings settings = new InMemorySettings();
			JPanelApp app = new JPanelApp(FlatDarculaLaf.class);
			AppController controller = new AppController(app, null);
			controller.setAppServices(null, settings);
			controller.addSidePanel(new ExemploPainelDockedContributor(), PLUGIN_ID);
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
