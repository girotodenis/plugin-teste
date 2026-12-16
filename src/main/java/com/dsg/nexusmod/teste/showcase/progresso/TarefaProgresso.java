package com.dsg.nexusmod.teste.showcase.progresso;

import java.util.List;
import java.util.concurrent.CancellationException;
import java.util.concurrent.ExecutionException;
import java.util.function.Consumer;

import javax.swing.SwingWorker;

import com.dsg.nexusmod.controller.ControllerRoot;
import com.dsg.nexusmod.model.Progress;

/**
 * Tarefa de exemplo executada fora da EDT. Publica {@link Progress} no
 * {@code ControllerRoot} para atualizar a barra de progresso do rodapé.
 */
public class TarefaProgresso extends SwingWorker<Void, Integer> {

	private final ControllerRoot root;
	private final Consumer<String> onStatus;
	private final int delayMs;

	public TarefaProgresso(ControllerRoot root, Consumer<String> onStatus) {
		this(root, onStatus, 200);
	}

	public TarefaProgresso(ControllerRoot root, Consumer<String> onStatus, int delayMs) {
		this.root = root;
		this.onStatus = onStatus;
		this.delayMs = Math.max(0, delayMs);
	}

	@Override
	protected Void doInBackground() throws Exception {
		for (int i = 0; i <= 100; i += 5) {
			if (isCancelled()) {
				return null;
			}
			if (i > 0 && delayMs > 0) {
				Thread.sleep(delayMs);
			}
			publish(i);
		}
		return null;
	}

	@Override
	protected void process(List<Integer> chunks) {
		if (chunks.isEmpty()) {
			return;
		}
		int latest = chunks.get(chunks.size() - 1);
		if (root != null) {
			root.fireEvent(new Progress(latest, "Processando... " + latest + "%"));
		}
		notificar("Progresso: " + latest + "%");
	}

	@Override
	protected void done() {
		if (isCancelled()) {
			if (root != null) {
				root.fireEvent(new Progress(0, "Processamento cancelado"));
			}
			notificar("Processamento cancelado.");
			return;
		}
		try {
			get();
			if (root != null) {
				root.fireEvent(new Progress(0, "Processamento concluído!"));
			}
			notificar("Processamento concluído!");
		} catch (CancellationException ex) {
			if (root != null) {
				root.fireEvent(new Progress(0, "Processamento cancelado"));
			}
			notificar("Processamento cancelado.");
		} catch (InterruptedException ex) {
			Thread.currentThread().interrupt();
			notificar("Processamento interrompido.");
		} catch (ExecutionException ex) {
			if (root != null) {
				root.fireEvent(new Progress(0, "Erro no processamento: " + ex.getMessage()));
			}
			notificar("Erro no processamento: " + ex.getMessage());
		}
	}

	private void notificar(String mensagem) {
		if (onStatus != null) {
			onStatus.accept(mensagem);
		}
	}
}
