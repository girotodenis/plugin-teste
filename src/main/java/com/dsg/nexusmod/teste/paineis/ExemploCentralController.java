package com.dsg.nexusmod.teste.paineis;

import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridLayout;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;

import com.dsg.nexusmod.events.OpenSettingsRequested;
import com.dsg.nexusmod.controller.ControllerContent;
import com.dsg.nexusmod.controller.SidePanelHost;
import com.dsg.nexusmod.events.EventBus;
import com.dsg.nexusmod.osgi.PluginServices;
import com.dsg.nexusmod.ui.lifecycle.OnChange;
import com.dsg.nexusmod.ui.lifecycle.OnDispose;
import com.dsg.nexusmod.ui.lifecycle.OnHide;
import com.dsg.nexusmod.ui.lifecycle.OnInit;

/**
 * Tela central de comparação entre o caminho tradicional
 * ({@code ItemMenu} + {@code ControllerContent}) e os painéis laterais do
 * exemplo.
 */
public class ExemploCentralController implements ControllerContent<JPanel> {

	private final JPanel panel = new JPanel(new BorderLayout(10, 10));
	private final JLabel statusLabel = new JLabel();
	private SidePanelHost root;
	private final EventBus events;

	public ExemploCentralController() {
		this((PluginServices) null);
	}

	public ExemploCentralController(PluginServices services) {
		this.events = services == null ? null : services.events();
		panel.setBorder(BorderFactory.createEmptyBorder(16, 16, 16, 16));

		JLabel tituloLabel = new JLabel("Exemplo de UI de plugins — tela central");
		tituloLabel.setFont(tituloLabel.getFont().deriveFont(Font.BOLD, 16f));
		JLabel descricaoLabel = new JLabel("<html><div style='width:520'>"
				+ "Esta tela usa o caminho tradicional (ItemMenu + ControllerContent) e ocupa a área central. "
				+ "Os botões abaixo comandam os painéis laterais contribuídos pelo mesmo plugin: "
				+ "DOCKED (encolhe o conteúdo) e OVERLAY (flutua por cima sem redimensionar)."
				+ "</div></html>");
		JPanel topo = new JPanel(new GridLayout(0, 1, 0, 6));
		topo.add(tituloLabel);
		topo.add(descricaoLabel);
		panel.add(topo, BorderLayout.NORTH);

		JPanel botoes = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 8));
		botoes.add(criarBotao("Abrir DOCKED", "openDocked"));
		botoes.add(criarBotao("Alternar DOCKED", "toggleDocked"));
		botoes.add(criarBotao("Abrir OVERLAY", "openOverlay"));
		botoes.add(criarBotao("Alternar OVERLAY", "toggleOverlay"));
		botoes.add(criarBotao("Recolher painel", "collapse"));
		botoes.add(criarBotao("Expandir painel", "expand"));
		botoes.add(criarBotao("Fechar painel", "close"));
		botoes.add(criarBotao("Configurações globais", "settings"));
		panel.add(botoes, BorderLayout.CENTER);
		panel.add(statusLabel, BorderLayout.SOUTH);
		atualizarStatus();
	}

	@Override
	public JPanel getPanel() {
		return panel;
	}

	@OnInit
	public void onInit(SidePanelHost contextApp) {
		this.root = contextApp;
		atualizarStatus();
	}

	@OnChange
	public void onChage(SidePanelHost contextApp) {
		this.root = contextApp;
		atualizarStatus();
	}

	@OnHide
	public void onHide() {
	}

	@OnDispose
	public void onDispose() {
		this.root = null;
	}

	private JButton criarBotao(String texto, String acao) {
		JButton button = new JButton(texto);
		button.addActionListener(e -> executar(acao));
		return button;
	}

	private void executar(String acao) {
		SidePanelHost current = root;
		if (current == null) {
			return;
		}
		switch (acao) {
			case "openDocked" -> current.openSidePanel(ExemploUiState.DOCKED_PANEL_ID);
			case "toggleDocked" -> current.toggleSidePanel(ExemploUiState.DOCKED_PANEL_ID);
			case "openOverlay" -> current.openSidePanel(ExemploUiState.OVERLAY_PANEL_ID);
			case "toggleOverlay" -> current.toggleSidePanel(ExemploUiState.OVERLAY_PANEL_ID);
			case "collapse" -> current.collapseSidePanel();
			case "expand" -> current.expandSidePanel();
			case "close" -> current.closeSidePanel();
			case "settings" -> { if (events != null) { events.publish(new OpenSettingsRequested()); } }
			default -> {
			}
		}
		atualizarStatus();
	}

	private void atualizarStatus() {
		SidePanelHost current = root;
		if (current == null) {
			statusLabel.setText("Painel lateral: indisponível");
			return;
		}
		String estado = !current.isSidePanelOpen() ? "fechado"
				: current.isSidePanelCollapsed() ? "recolhido" : "aberto";
		statusLabel.setText("Painel lateral: " + estado);
	}
}
