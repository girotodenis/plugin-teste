package com.dsg.nexusmod.teste;

import java.util.List;

import org.pf4j.Extension;
import org.pf4j.Plugin;
import org.pf4j.PluginWrapper;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import com.dsg.nexusmod.di.Inject;
import com.dsg.nexusmod.osgi.PluginServices;
import com.dsg.nexusmod.teste.oauth.OAuthExemploController;
import com.dsg.nexusmod.teste.paineis.ExemploCentralController;
import com.dsg.nexusmod.teste.paineis.ExemploUiState;
import com.dsg.nexusmod.teste.showcase.ShowcaseHomeController;
import com.dsg.nexusmod.teste.showcase.config.ConfiguracaoController;
import com.dsg.nexusmod.teste.showcase.cores.CoresController;
import com.dsg.nexusmod.teste.showcase.icones.IconesController;
import com.dsg.nexusmod.teste.showcase.menus.MenusController;
import com.dsg.nexusmod.teste.showcase.notificacoes.NotificacoesController;
import com.dsg.nexusmod.teste.showcase.progresso.ProgressoController;
import com.dsg.nexusmod.ui.ScreenDefinition;
import com.dsg.nexusmod.ui.ScreenProvider;
import com.dsg.nexusmod.ui.SettingsContributor;
import com.dsg.nexusmod.ui.SettingsField;
import com.dsg.nexusmod.ui.ThemeContributor;
import com.dsg.nexusmod.ui.lifecycle.OnDispose;
import com.dsg.nexusmod.ui.lifecycle.OnInit;
import com.formdev.flatlaf.themes.FlatMacLightLaf;

public class TesteActivator extends Plugin {

	private static final Logger log = LoggerFactory.getLogger(TesteActivator.class);

	public TesteActivator(PluginWrapper wrapper) {
		super(wrapper);
	}

	@Override
	public void start() {
		log.debug("Plugin Teste iniciado");
	}

	@Override
	public void delete() {
		log.trace("delete");
	}

	@Extension
	public static class ShowcaseExtension implements ScreenProvider {

		@Inject
		private PluginServices services;

		@OnInit
		void onInit() {
			ExemploUiState.from(services);
			services.scope().session().put("teste-plugin.services", services);
		}

		@OnDispose
		void onDispose() {
			ExemploUiState.from(services).clear();
		}

		@Override
		public List<ScreenDefinition> screens() {
			return List.of(
					screen(ShowcaseMenus.HOME, 1, "FileChooser.homeFolderIcon",
							() -> new ShowcaseHomeController(services)),
					screen(ShowcaseMenus.NOTIFICACOES, 2, "OptionPane.informationIcon",
							() -> new NotificacoesController(services)),
					screen(ShowcaseMenus.PROGRESSO, 3, "FileChooser.detailsViewIcon",
							() -> new ProgressoController(services)),
					screen(ShowcaseMenus.MENUS, 4, "FileChooser.listViewIcon",
							() -> new MenusController(services)),
					screen(ShowcaseMenus.PAINEIS, 5, "FileChooser.newFolderIcon",
							() -> new ExemploCentralController(services)),
					screen(ShowcaseMenus.CORES, 6, "FileChooser.detailsViewIcon",
							() -> new CoresController(services)),
					screen(ShowcaseMenus.ICONES, 7, "FileChooser.upFolderIcon",
							IconesController::new),
					screen(ShowcaseMenus.CONFIGURACOES, 8, "FileChooser.detailsViewIcon",
							() -> new ConfiguracaoController(services != null ? services.settings() : null, services)),
					screen(ShowcaseMenus.OAUTH, 9, "OptionPane.informationIcon",
							() -> new OAuthExemploController(services)));
		}

		private static ScreenDefinition screen(String title, int order, String iconDescription,
				java.util.function.Supplier<Object> factory) {
			return ScreenDefinition.builder()
					.id("teste-plugin.screen." + ShowcaseMenus.eventMenuId(title).toLowerCase())
					.title(title)
					.group(ShowcaseMenus.GROUP)
					.order(order)
					.iconDescription(iconDescription)
					.factory(factory)
					.build();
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
		public String lookAndFeelClassName() {
			return FlatMacLightLaf.class.getName();
		}
	}

	@Extension
	public static class SettingsContributorImpl implements SettingsContributor {

		@Override
		public String id() {
			return TesteSettings.NAMESPACE;
		}

		@Override
		public String title() {
			return "Plugin Teste";
		}

		@Override
		public List<SettingsField> fields() {
			return List.of(SettingsField.bool(TesteSettings.SHOW_TIP, "Exibir dica de boas-vindas", false));
		}
	}
}
