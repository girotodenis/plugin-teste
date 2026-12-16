package com.dsg.nexusmod.teste.showcase;

import java.awt.Component;
import java.awt.Container;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.event.MouseEvent;
import java.awt.image.BufferedImage;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.atomic.AtomicReference;
import java.util.function.Supplier;

import javax.imageio.ImageIO;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.SwingUtilities;
import javax.swing.UIManager;

import com.dsg.nexusmod.controller.ControllerContent;
import com.dsg.nexusmod.di.ApplicationComposer;
import com.dsg.nexusmod.teste.TesteActivator;
import com.dsg.nexusmod.teste.paineis.ExemploCentralController;
import com.dsg.nexusmod.teste.paineis.ExemploFooterDockedAction;
import com.dsg.nexusmod.teste.paineis.ExemploFooterMenuAction;
import com.dsg.nexusmod.teste.paineis.ExemploPainelDockedContributor;
import com.dsg.nexusmod.teste.paineis.ExemploPainelOverlayContributor;
import com.dsg.nexusmod.teste.paineis.ExemploUiState;
import com.dsg.nexusmod.teste.showcase.config.ConfiguracaoController;
import com.dsg.nexusmod.teste.showcase.cores.CoresController;
import com.dsg.nexusmod.teste.showcase.icones.IconesController;
import com.dsg.nexusmod.teste.showcase.menus.MenusController;
import com.dsg.nexusmod.teste.showcase.notificacoes.NotificacoesController;
import com.dsg.nexusmod.teste.showcase.progresso.ProgressoController;
import com.dsg.nexusmod.teste.support.TestSupport.FakeServices;
import com.dsg.nexusmod.teste.support.TestSupport.InMemorySettings;
import com.dsg.ui.AppController;
import com.dsg.ui.JPanelApp;
import com.formdev.flatlaf.FlatDarculaLaf;

/**
 * Gera capturas de tela do showcase a partir dos componentes Swing reais,
 * sem abrir janela (modo headless). Uso: ver scripts/gerar-capturas.sh.
 */
public final class ShowcaseScreenshots {

	private static final int WIDTH = 1280;
	private static final int HEIGHT = 900;

	private ShowcaseScreenshots() {
	}

	public static void main(String[] args) throws Exception {
		Path output = Path.of(args.length > 0 ? args[0] : "docs/images");
		Files.createDirectories(output);

		Map<String, Supplier<ControllerContent<? extends JPanel>>> telas = new LinkedHashMap<>();
		telas.put("showcase-home", ShowcaseHomeController::new);
		telas.put("notificacoes", NotificacoesController::new);
		telas.put("progresso", ProgressoController::new);
		telas.put("menus-badges", MenusController::new);
		telas.put("paleta-cores", CoresController::new);
		telas.put("icones", IconesController::new);
		telas.put("tema-configuracoes", ConfiguracaoController::new);
		telas.put("paineis-rodape", ExemploCentralController::new);

		for (Map.Entry<String, Supplier<ControllerContent<? extends JPanel>>> entry : telas.entrySet()) {
			AtomicReference<Throwable> failure = new AtomicReference<>();
			SwingUtilities.invokeAndWait(() -> {
				try {
					gerarTela(output.resolve(entry.getKey() + ".png"), entry.getValue(),
							"paineis-rodape".equals(entry.getKey()));
				} catch (Throwable t) {
					failure.set(t);
				}
			});
			if (failure.get() != null) {
				throw new RuntimeException(failure.get());
			}
		}
	}

	private static void gerarTela(Path file, Supplier<ControllerContent<? extends JPanel>> tela, boolean abrirPainel)
			throws IOException {
		JPanelApp app = new JPanelApp(FlatDarculaLaf.class);
		AppController controller = new AppController(app, null);
		InMemorySettings settings = new InMemorySettings();
		FakeServices services = new FakeServices(settings);
		controller.setAppServices(null, settings);
		TesteActivator.ShowcaseExtension showcase = new TesteActivator.ShowcaseExtension();
		new ApplicationComposer().configureExtension(showcase, services);
		showcase.screens().forEach(screen -> controller.addMenuItem(screen, "teste-plugin"));
		app.loadMenu();
		ApplicationComposer composer = new ApplicationComposer();
		ExemploPainelDockedContributor panelDocked = new ExemploPainelDockedContributor();
		composer.configureExtension(panelDocked, services);
		ExemploPainelOverlayContributor panelOverlay = new ExemploPainelOverlayContributor();
		composer.configureExtension(panelOverlay, services);
		ExemploFooterDockedAction footerDocked = new ExemploFooterDockedAction();
		composer.configureExtension(footerDocked, services);
		ExemploFooterMenuAction footerMenu = new ExemploFooterMenuAction();
		composer.configureExtension(footerMenu, services);
		panelDocked.sidePanels().forEach(def -> controller.addSidePanel(def, "teste-plugin"));
		panelOverlay.sidePanels().forEach(def -> controller.addSidePanel(def, "teste-plugin"));
		footerDocked.footerActions().forEach(def -> controller.addFooterAction(def, "teste-plugin"));
		footerMenu.footerActions().forEach(def -> controller.addFooterAction(def, "teste-plugin"));
		app.setSize(WIDTH, HEIGHT);

		ControllerContent<? extends JPanel> content = file.getFileName().toString().startsWith("tema-configuracoes")
				? new ConfiguracaoController(settings)
				: tela.get();
		controller.showContent(content);
		for (int i = 0; i < 2; i++) {
			layoutRecursivo(app);
		}
		if (abrirPainel) {
			controller.openSidePanel(ExemploUiState.DOCKED_PANEL_ID);
			controller.showContent(new ExemploCentralController());
		}
		for (int i = 0; i < 4; i++) {
			layoutRecursivo(app);
		}
		expandirGrupoMenu(app);
		for (int i = 0; i < 2; i++) {
			layoutRecursivo(app);
		}
		render(app, file);
	}

	private static void expandirGrupoMenu(JPanelApp app) {
		for (JLabel label : findAll(app, JLabel.class)) {
			if ("Teste".equals(label.getText())) {
				label.dispatchEvent(new MouseEvent(label, MouseEvent.MOUSE_CLICKED,
						System.currentTimeMillis(), 0, 4, 4, 1, false, MouseEvent.BUTTON1));
				return;
			}
		}
	}

	private static void layoutRecursivo(Component component) {
		component.doLayout();
		if (component instanceof Container container) {
			for (Component child : container.getComponents()) {
				layoutRecursivo(child);
			}
		}
	}

	private static void render(JPanelApp app, Path file) throws IOException {
		BufferedImage image = new BufferedImage(WIDTH, HEIGHT, BufferedImage.TYPE_INT_RGB);
		Graphics2D graphics = image.createGraphics();
		try {
			graphics.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
			graphics.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING,
					RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
			graphics.setColor(UIManager.getColor("Panel.background"));
			graphics.fillRect(0, 0, WIDTH, HEIGHT);
			app.paint(graphics);
		} finally {
			graphics.dispose();
		}
		ImageIO.write(image, "png", file.toFile());
		System.out.println("Captura gerada: " + file);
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
