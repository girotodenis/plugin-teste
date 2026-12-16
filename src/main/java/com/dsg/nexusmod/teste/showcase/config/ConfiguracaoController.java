package com.dsg.nexusmod.teste.showcase.config;

import java.awt.BorderLayout;
import java.awt.FlowLayout;

import javax.swing.JCheckBox;
import javax.swing.JLabel;
import javax.swing.JPanel;

import com.dsg.nexusmod.events.OpenSettingsRequested;
import com.dsg.nexusmod.osgi.PluginServices;
import com.dsg.nexusmod.teste.TesteSettings;
import com.dsg.nexusmod.teste.showcase.ShowcaseControllerSupport;
import com.dsg.nexusmod.teste.showcase.ShowcaseUi;
import com.dsg.nexusmod.ui.SettingsService;

/**
 * Explica as contribuições de tema e de configurações do plugin e permite
 * alternar a configuração persistida sem abrir a tela global.
 */
public class ConfiguracaoController extends ShowcaseControllerSupport<JPanel> {

	private final JLabel valorLabel = new JLabel();

	public ConfiguracaoController() {
		this((SettingsService) null, null);
	}

	public ConfiguracaoController(SettingsService settings) {
		this(settings, null);
	}

	public ConfiguracaoController(SettingsService settings, PluginServices services) {
		super(new JPanel(), services);
		configurePage("Tema e configurações",
				"O plugin contribui com um LookAndFeel e uma seção nas Configurações globais. "
						+ "A configuração abaixo usa o mesmo SettingsService da seção contribuída.");

		JPanel content = ShowcaseUi.verticalContent();
		ShowcaseUi.addRow(content, ShowcaseUi.sectionTitle("ThemeContributor"));
		ShowcaseUi.addRow(content, ShowcaseUi.html("<b>id:</b> mac-light-contribuido &nbsp; <b>nome:</b> Mac Light (contribuído) &nbsp; "
				+ "<b>classe:</b> com.formdev.flatlaf.themes.FlatMacLightLaf", 680));
		ShowcaseUi.addRow(content, ShowcaseUi.html("O tema aparece em Configurações globais → Aparência e é persistido pela base.", 680));
		ShowcaseUi.addRow(content, ShowcaseUi.code("public Class<? extends LookAndFeel> lookAndFeel() { return FlatMacLightLaf.class; }"));

		ShowcaseUi.addRow(content, ShowcaseUi.sectionTitle("SettingsContributor"), 10);
		ShowcaseUi.addRow(content, ShowcaseUi.html("A seção \"Plugin Teste\" registrada em Configurações globais exibe a mesma chave "
				+ "<code>teste-plugin / show_tip</code> editada aqui.", 680));
		JPanel checkRow = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 0));
		JCheckBox check = new JCheckBox("Exibir dica de boas-vindas");
		check.setSelected(TesteSettings.isShowTip(settings));
		check.setEnabled(settings != null);
		check.addActionListener(e -> {
			TesteSettings.setShowTip(settings, check.isSelected());
			atualizarValor(settings);
		});
		checkRow.add(check);
		ShowcaseUi.addRow(content, checkRow);
		atualizarValor(settings);
		ShowcaseUi.addRow(content, valorLabel);
		ShowcaseUi.addRow(content, ShowcaseUi.code("settings.set(\"teste-plugin\", \"show_tip\", \"true\")"));

		ShowcaseUi.addRow(content, ShowcaseUi.sectionTitle("Atalho"), 10);
		JPanel actions = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
		actions.add(ShowcaseUi.button("Abrir Configurações globais", () -> {
			if (events != null) {
				events.publish(new OpenSettingsRequested());
			}
		}));
		ShowcaseUi.addRow(content, actions);
		ShowcaseUi.addRow(content, ShowcaseUi.code("events.publish(new OpenSettingsRequested())"));
		ShowcaseUi.finishVertical(content);

		panel.add(content, BorderLayout.CENTER);
	}

	private void atualizarValor(SettingsService settings) {
		if (settings == null) {
			valorLabel.setText("SettingsService indisponível neste contexto.");
			return;
		}
		valorLabel.setText("Valor persistido: show_tip = "
				+ settings.get(TesteSettings.NAMESPACE, TesteSettings.SHOW_TIP, "false"));
	}
}
