package com.dsg.nexusmod.teste.showcase.notificacoes;

import java.awt.BorderLayout;
import java.awt.FlowLayout;

import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JTextField;

import com.dsg.nexusmod.osgi.PluginServices;
import com.dsg.nexusmod.teste.showcase.ShowcaseControllerSupport;
import com.dsg.nexusmod.teste.showcase.ShowcaseUi;
import com.dsg.nexusmod.ui.TaskNotificationType;

/**
 * Exemplo de {@code ControllerRoot.addNotification}: envia os cinco tipos de
 * notificação e uma mensagem longa para testar quebra de linha.
 */
public class NotificacoesController extends ShowcaseControllerSupport<JPanel> {

	private static final String MENSAGEM_LONGA = "Esta é uma mensagem muito longa que precisa quebrar a linha e "
			+ "ajustar o tamanho do card para baixo, demonstrando o comportamento da notificação no rodapé.";

	private final JTextField messageField = new JTextField("Mensagem de exemplo do plugin-teste", 36);
	private final JLabel statusLabel = new JLabel("Nenhuma notificação enviada ainda.");

	public NotificacoesController() {
		this(null);
	}

	public NotificacoesController(PluginServices services) {
		super(new JPanel(), services);
		configurePage("Notificações",
				"TaskNotificationType define a aparência da notificação exibida no canto da janela. "
						+ "Edite a mensagem, escolha um tipo e clique para enviar.");

		JPanel content = ShowcaseUi.verticalContent();
		ShowcaseUi.addRow(content, ShowcaseUi.sectionTitle("Mensagem"));
		JPanel messageRow = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 0));
		messageRow.add(messageField);
		ShowcaseUi.addRow(content, messageRow);
		ShowcaseUi.addRow(content, ShowcaseUi.code("notifications.addNotification(mensagem, TaskNotificationType.INFO)"));

		ShowcaseUi.addRow(content, ShowcaseUi.sectionTitle("Tipos de notificação"), 10);
		JPanel buttons = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
		for (TaskNotificationType type : TaskNotificationType.values()) {
			buttons.add(ShowcaseUi.button("Enviar " + type, () -> enviar(type, mensagemAtual())));
		}
		buttons.add(ShowcaseUi.button("Enviar mensagem longa", () -> enviar(TaskNotificationType.INFO, MENSAGEM_LONGA)));
		ShowcaseUi.addRow(content, buttons);

		ShowcaseUi.addRow(content, ShowcaseUi.html("Sucesso, informação, pergunta, aviso e erro usam o mesmo contrato; "
				+ "o host decide ícone, cor e tempo de exibição.", 640));
		ShowcaseUi.addRow(content, statusLabel, 12);
		ShowcaseUi.finishVertical(content);

		panel.add(content, BorderLayout.CENTER);
	}

	private String mensagemAtual() {
		String texto = messageField.getText();
		return texto == null || texto.isBlank() ? "Mensagem de exemplo do plugin-teste" : texto.trim();
	}

	private void enviar(TaskNotificationType type, String mensagem) {
		if (notifications != null) {
			notifications.addNotification(mensagem, type);
		}
		statusLabel.setText("Última notificação: " + type + " — " + mensagem);
	}
}
