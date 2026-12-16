package com.dsg.nexusmod.teste.paineis;

import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridLayout;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;

import com.dsg.nexusmod.controller.ControllerContent;
import com.dsg.nexusmod.controller.SidePanelHost;
import com.dsg.nexusmod.osgi.PluginServices;
import com.dsg.nexusmod.ui.lifecycle.OnChange;
import com.dsg.nexusmod.ui.lifecycle.OnDispose;
import com.dsg.nexusmod.ui.lifecycle.OnHide;
import com.dsg.nexusmod.ui.lifecycle.OnInit;

/**
 * Conteúdo de exemplo para os painéis laterais DOCKED e OVERLAY. Demonstra o
 * ciclo de vida {@link OnInit}/{@link OnChange}/{@link OnHide}/{@link OnDispose}
 * e a atualização do realce das ações de rodapé via
 * {@link SidePanelHost#refreshFooterActions()}.
 */
public class ExemploPainelController implements ControllerContent<JPanel> {

	private final String panelId;
	private final JPanel panel = new JPanel(new BorderLayout(10, 10));
	private final JLabel statusLabel = new JLabel();
	private final JLabel lifecycleLabel = new JLabel();
	private SidePanelHost root;
	private final ExemploUiState state;
	private int initCount;
	private int changeCount;
	private int hideCount;
	private int disposeCount;

	public ExemploPainelController(String panelId, String titulo, String descricao) {
		this(panelId, titulo, descricao, (PluginServices) null);
	}

	public ExemploPainelController(String panelId, String titulo, String descricao, PluginServices services) {
		this(panelId, titulo, descricao, ExemploUiState.from(services));
	}

	private ExemploPainelController(String panelId, String titulo, String descricao, ExemploUiState state) {
		this.panelId = panelId;
		this.state = state;
		panel.setBorder(BorderFactory.createEmptyBorder(12, 12, 12, 12));

		JLabel tituloLabel = new JLabel(titulo);
		tituloLabel.setFont(tituloLabel.getFont().deriveFont(Font.BOLD, 14f));
		JLabel descricaoLabel = new JLabel("<html><div style='width:260'>" + descricao + "</div></html>");
		JPanel topo = new JPanel(new GridLayout(0, 1, 0, 6));
		topo.add(tituloLabel);
		topo.add(descricaoLabel);
		panel.add(topo, BorderLayout.NORTH);

		JPanel botoes = new JPanel(new FlowLayout(FlowLayout.LEFT, 6, 6));
		JButton fechar = new JButton("Fechar painel");
		fechar.addActionListener(e -> {
			SidePanelHost current = root;
			if (current != null) {
				current.closeSidePanel();
			}
		});
		JButton recolher = new JButton("Recolher");
		recolher.addActionListener(e -> {
			SidePanelHost current = root;
			if (current != null) {
				current.collapseSidePanel();
			}
		});
		JButton expandir = new JButton("Expandir");
		expandir.addActionListener(e -> {
			SidePanelHost current = root;
			if (current != null) {
				current.expandSidePanel();
			}
		});
		botoes.add(fechar);
		botoes.add(recolher);
		botoes.add(expandir);
		panel.add(botoes, BorderLayout.CENTER);

		JPanel rodape = new JPanel(new GridLayout(0, 1, 0, 4));
		rodape.add(statusLabel);
		rodape.add(lifecycleLabel);
		panel.add(rodape, BorderLayout.SOUTH);
		atualizarLabels();
	}

	@Override
	public JPanel getPanel() {
		return panel;
	}

	@OnInit
	public void onInit(SidePanelHost contextApp) {
		this.root = contextApp;
		initCount++;
		atualizarLabels();
	}

	@OnChange
	public void onChage(SidePanelHost contextApp) {
		this.root = contextApp;
		changeCount++;
		state.setPanelVisible(panelId, true);
		atualizarLabels();
		refreshFooter();
	}

	@OnHide
	public void onHide() {
		hideCount++;
		state.setPanelVisible(panelId, false);
		atualizarLabels();
		refreshFooter();
	}

	@OnDispose
	public void onDispose() {
		disposeCount++;
		state.setPanelVisible(panelId, false);
		atualizarLabels();
		refreshFooter();
		this.root = null;
	}

	private void refreshFooter() {
		SidePanelHost current = root;
		if (current != null) {
			current.refreshFooterActions();
		}
	}

	private void atualizarLabels() {
		boolean visivel = state.isAnyVisible() && isPanelVisible();
		statusLabel.setText(visivel ? "Painel visível (expansível/recolhível pelo cabeçalho)"
				: "Painel oculto ou recolhido");
		lifecycleLabel.setText("init=" + initCount + " change=" + changeCount
				+ " hide=" + hideCount + " dispose=" + disposeCount);
	}

	private boolean isPanelVisible() {
		return ExemploUiState.DOCKED_PANEL_ID.equals(panelId)
				? state.isDockedVisible()
				: state.isOverlayVisible();
	}
}
