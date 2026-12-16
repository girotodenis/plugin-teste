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
import com.dsg.nexusmod.controller.ControllerRoot;
import com.dsg.nexusmod.controller.MenuItem;
import com.dsg.nexusmod.osgi.CoreResourses;
import com.dsg.nexusmod.osgi.OsgiPlugin;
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

	private static CoreResourses resourses;

	public TesteActivator(PluginWrapper wrapper) {
		super(wrapper);
	}

	@Override
	public void start() {
		ExemploUiState.reset();
	}

	@Override
	public void stop() {
		ExemploUiState.reset();
	}

	@Override
	public void delete() {
		log.trace("delete");
		ExemploUiState.reset();
	}

	public static SettingsService settingsService() {
		return resourses == null ? null : resourses.getSettingsService();
	}

    @Extension
    public static class OsgiPluginImpl implements OsgiPlugin {
		@Override
		public void load(CoreResourses resourses) {
			TesteActivator.resourses = resourses;
		}
    }

	@Extension
	public static class ItemMenuImpl implements ItemMenu {

		@Override
		public void addItemMenu(ControllerRoot root, com.dsg.nexusmod.osgi.Plugin plugin) {
			addShowcaseItem(root, ShowcaseMenus.HOME, 1, "FileChooser.homeFolderIcon", ShowcaseHomeController::new);
			addShowcaseItem(root, ShowcaseMenus.NOTIFICACOES, 2, "OptionPane.informationIcon",
					NotificacoesController::new);
			addShowcaseItem(root, ShowcaseMenus.PROGRESSO, 3, "FileChooser.detailsViewIcon",
					ProgressoController::new);
			addShowcaseItem(root, ShowcaseMenus.MENUS, 4, "FileChooser.listViewIcon", MenusController::new);
			addShowcaseItem(root, ShowcaseMenus.PAINEIS, 5, "FileChooser.newFolderIcon",
					ExemploCentralController::new);
			addShowcaseItem(root, ShowcaseMenus.CORES, 6, "FileChooser.detailsViewIcon", CoresController::new);
			addShowcaseItem(root, ShowcaseMenus.ICONES, 7, "FileChooser.upFolderIcon", IconesController::new);
			addShowcaseItem(root, ShowcaseMenus.CONFIGURACOES, 8, "FileChooser.detailsViewIcon",
					ConfiguracaoController::new);
		}

		private static void addShowcaseItem(ControllerRoot root, String text, int order, String iconKey,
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
    public static class SettingsContributorImpl implements SettingsContributor {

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
			SettingsService settings = settingsService();
			JCheckBox check = new JCheckBox("Exibir dica de boas-vindas");
			check.setSelected(TesteSettings.isShowTip(settings));
			check.setEnabled(settings != null);
			check.addActionListener(e -> TesteSettings.setShowTip(settings, check.isSelected()));
			panel.add(check);
			return panel;
		}
    }

}