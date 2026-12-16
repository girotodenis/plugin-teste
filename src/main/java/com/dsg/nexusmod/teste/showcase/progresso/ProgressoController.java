package com.dsg.nexusmod.teste.showcase.progresso;

import java.awt.BorderLayout;
import java.awt.FlowLayout;

import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.SwingUtilities;

import com.dsg.nexusmod.osgi.PluginServices;
import com.dsg.nexusmod.teste.showcase.ShowcaseControllerSupport;
import com.dsg.nexusmod.teste.showcase.ShowcaseUi;
import com.dsg.nexusmod.ui.lifecycle.OnHide;

/**
 * Exemplo de trabalho em segundo plano com {@code SwingWorker}: publica
 * progresso para o rodapé, pode ser cancelado e é interrompido ao sair da tela.
 */
public class ProgressoController extends ShowcaseControllerSupport<JPanel> {

	private final JLabel statusLabel = new JLabel("Pronto para iniciar.");
	private final int delayMs;
	private TarefaProgresso task;

	public ProgressoController() {
		this((PluginServices) null, 200);
	}

	public ProgressoController(PluginServices services) {
		this(services, 200);
	}

	public ProgressoController(int delayMs) {
		this(null, delayMs);
	}

	public ProgressoController(PluginServices services, int delayMs) {
		super(new JPanel(), services);
		this.delayMs = delayMs;
		configurePage("Progresso em segundo plano",
				"O botão inicia um SwingWorker que publica o valor de 0 a 100 via Progress. "
						+ "O host atualiza a barra de progresso do rodapé enquanto a tarefa roda.");

		JPanel content = ShowcaseUi.verticalContent();
		ShowcaseUi.addRow(content, ShowcaseUi.sectionTitle("Demonstração"));
		JPanel buttons = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
		buttons.add(ShowcaseUi.button("Iniciar progresso", this::iniciar));
		buttons.add(ShowcaseUi.button("Cancelar", this::cancelar));
		ShowcaseUi.addRow(content, buttons);

		ShowcaseUi.addRow(content, ShowcaseUi.sectionTitle("Status"), 10);
		ShowcaseUi.addRow(content, statusLabel);
		ShowcaseUi.addRow(content, ShowcaseUi.code("new TarefaProgresso(events, status -> ...).execute()"));
		ShowcaseUi.addRow(content, ShowcaseUi.html("Ao navegar para outra tela, OnHide cancela a tarefa em andamento "
				+ "para não deixar trabalho órfão.", 620));
		ShowcaseUi.finishVertical(content);

		panel.add(content, BorderLayout.CENTER);
	}

	private void iniciar() {
		if (task != null && !task.isDone()) {
			statusLabel.setText("Já existe um processamento em andamento.");
			return;
		}
		statusLabel.setText("Iniciando...");
		task = new TarefaProgresso(events,
				mensagem -> SwingUtilities.invokeLater(() -> statusLabel.setText(mensagem)), delayMs);
		task.execute();
	}

	private void cancelar() {
		if (task != null && !task.isDone()) {
			statusLabel.setText("Cancelando...");
			task.cancel(true);
		} else {
			statusLabel.setText("Nenhum processamento em andamento.");
		}
	}

	@OnHide
	public void onHide() {
		if (task != null && !task.isDone()) {
			task.cancel(true);
		}
	}
}
