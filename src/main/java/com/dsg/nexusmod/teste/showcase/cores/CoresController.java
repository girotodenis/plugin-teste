package com.dsg.nexusmod.teste.showcase.cores;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.GridLayout;
import java.awt.Toolkit;
import java.awt.datatransfer.StringSelection;

import javax.swing.BorderFactory;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;

import com.dsg.nexusmod.osgi.PluginServices;
import com.dsg.nexusmod.teste.showcase.ShowcaseControllerSupport;
import com.dsg.nexusmod.ui.TaskNotificationType;

/**
 * Exemplo de tela central própria: paleta de cores com cópia para a área de
 * transferência e feedback via notificação.
 */
public class CoresController extends ShowcaseControllerSupport<JPanel> {

	private final JLabel statusLabel = new JLabel("Clique em uma amostra para copiar HEX e RGB.");

	public CoresController() {
		this(null);
	}

	public CoresController(PluginServices services) {
		super(new JPanel(), services);
		configurePage("Paleta de cores",
				"Gera 50 tons mais claros e 50 mais escuros para cada cor base do Swing. "
						+ "Clique em uma amostra para copiar o valor HEX/RGB e exibir uma notificação.");

		JPanel grid = new JPanel(new GridLayout(0, 25, 3, 3));
		grid.setBorder(BorderFactory.createEmptyBorder(4, 0, 4, 0));
		for (Color color : PaletaCores.gerarCoresComTons()) {
			grid.add(PaletaCores.criarAmostra(color, this::copiar));
		}

		JScrollPane scroll = new JScrollPane(grid);
		scroll.setBorder(BorderFactory.createLineBorder(grid.getBackground().darker()));
		scroll.getVerticalScrollBar().setUnitIncrement(16);
		panel.add(scroll, BorderLayout.CENTER);
		panel.add(statusLabel, BorderLayout.SOUTH);
	}

	private void copiar(Color color) {
		String hex = PaletaCores.paraHex(color);
		String rgb = PaletaCores.paraRgb(color);
		String texto = "Hex: " + hex + " | RGB: " + rgb;
		boolean copiada = true;
		try {
			Toolkit.getDefaultToolkit().getSystemClipboard()
					.setContents(new StringSelection(texto), null);
		} catch (RuntimeException ex) {
			copiada = false;
		}
		String mensagem = (copiada ? "Cor copiada — " : "Cor selecionada — ") + texto;
		statusLabel.setText(mensagem);
		if (notifications != null) {
			notifications.addNotification(mensagem, copiada ? TaskNotificationType.SUCCESS : TaskNotificationType.WARN);
		}
	}
}
