package com.dsg.nexusmod.teste;

import javax.swing.Icon;
import javax.swing.JCheckBox;
import javax.swing.JPanel;
import javax.swing.UIManager;

import org.pf4j.Extension;
import org.pf4j.Plugin;
import org.pf4j.PluginWrapper;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import com.dsg.nexusmod.controller.ControllerContent;
import com.dsg.nexusmod.controller.MenuHost;
import com.dsg.nexusmod.controller.MenuItem;
import com.dsg.nexusmod.osgi.OsgiPlugin;
import com.dsg.nexusmod.osgi.PluginServices;
import com.dsg.nexusmod.osgi.PluginServicesAware;
import com.dsg.nexusmod.teste.paineis.ExemploCentralController;
import com.dsg.nexusmod.teste.paineis.ExemploUiState;
import com.dsg.nexusmod.teste.showcase.ShowcaseHomeController;
import com.dsg.nexusmod.teste.showcase.config.ConfiguracaoController;
import com.dsg.nexusmod.teste.showcase.cores.CoresController;
import com.dsg.nexusmod.teste.showcase.icones.IconesController;
import com.dsg.nexusmod.teste.showcase.menus.MenusController;
import com.dsg.nexusmod.teste.showcase.notificacoes.NotificacoesController;
import com.dsg.nexusmod.teste.showcase.progresso.ProgressoController;
import com.dsg.nexusmod.ui.ItemMenu;
import com.dsg.nexusmod.ui.SettingsContributor;
import com.dsg.nexusmod.ui.SettingsService;
import com.dsg.nexusmod.ui.ThemeContributor;
import com.formdev.flatlaf.themes.FlatMacLightLaf;

public class TesteActivator extends Plugin {

	private static final Logger log = LoggerFactory.getLogger(TesteActivator.class);

	public TesteActivator(PluginWrapper wrapper) {
		super(wrapper);
	}

	@Override
	public void start() {
		ExemploUiState.get().clear();
	}

	@Override
	public void stop() {
		ExemploUiState.get().clear();
	}

	@Override
	public void delete() {
		log.trace("delete");
		ExemploUiState.get().clear();
	}

	@Extension
	public static class OsgiPluginImpl implements OsgiPlugin {
		@Override
		public void configure(PluginServices services) {
			ExemploUiState.from(services);
			services.scope().session().put("teste-plugin.services", services);
		}
	}

	@Extension
	public static class ItemMenuImpl implements ItemMenu, PluginServicesAware {

		private PluginServices services;

		@Override
		public void bindServices(PluginServices services) {
			this.services = services;
		}

		@Override
		public void addItemMenu(MenuHost root, com.dsg.nexusmod.osgi.Plugin plugin) {
			addShowcaseItem(root, ShowcaseMenus.HOME, 1, "FileChooser.homeFolderIcon",
					() -> new ShowcaseHomeController(services));
			addShowcaseItem(root, ShowcaseMenus.NOTIFICACOES, 2, "OptionPane.informationIcon",
					() -> new NotificacoesController(services));
			addShowcaseItem(root, ShowcaseMenus.PROGRESSO, 3, "FileChooser.detailsViewIcon",
					() -> new ProgressoController(services));
			addShowcaseItem(root, ShowcaseMenus.MENUS, 4, "FileChooser.listViewIcon",
					() -> new MenusController(services));
			addShowcaseItem(root, ShowcaseMenus.PAINEIS, 5, "FileChooser.newFolderIcon",
					() -> new ExemploCentralController(services));
			addShowcaseItem(root, ShowcaseMenus.CORES, 6, "FileChooser.detailsViewIcon",
					() -> new CoresController(services));
			addShowcaseItem(root, ShowcaseMenus.ICONES, 7, "FileChooser.upFolderIcon",
					IconesController::new);
			addShowcaseItem(root, ShowcaseMenus.CONFIGURACOES, 8, "FileChooser.detailsViewIcon",
					() -> new ConfiguracaoController(services != null ? services.settings() : null, services));
		}

		private static void addShowcaseItem(MenuHost root, String text, int order, String iconKey,
				java.util.function.Supplier<ControllerContent<?>> controller) {
			root.addMenuItem(MenuItem.builder()
					.text(text)
					.group(ShowcaseMenus.GROUP)
					.order(order)
					.icon(menuIcon(iconKey))
					.controller(controller)
					.build());
		}

		private static Icon menuIcon(String key) {
			Icon icon = UIManager.getIcon(key);
			if (icon != null) {
				return icon;
			}
			return UIManager.getIcon("FileView.fileIcon");
		}
	}

	@Extension
	public static class ThemeContributorImpl implements ThemeContributor {
		@Override
		public String id() {
			return "mac-light-contribuido";
		}

		@Override
		public String name() {
			return "Mac Light (contribuído)";
		}

		@Override
		public Class<? extends javax.swing.LookAndFeel> lookAndFeel() {
			return FlatMacLightLaf.class;
		}
	}

	@Extension
	public static class SettingsContributorImpl implements SettingsContributor, PluginServicesAware {

		private PluginServices services;

		@Override
		public void bindServices(PluginServices services) {
			this.services = services;
		}

		@Override
		public String id() {
			return "teste-plugin";
		}

		@Override
		public String title() {
			return "Plugin Teste";
		}

		@Override
		public JPanel createPanel() {
			JPanel panel = new JPanel();
			SettingsService settings = services == null ? null : services.settings();
			JCheckBox check = new JCheckBox("Exibir dica de boas-vindas");
			check.setSelected(TesteSettings.isShowTip(settings));
			check.setEnabled(settings != null);
			check.addActionListener(e -> TesteSettings.setShowTip(settings, check.isSelected()));
			panel.add(check);
			return panel;
		}
	}
}
