package com.dsg.nexusmod.teste.oauth;

import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.time.Duration;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import java.util.concurrent.CancellationException;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.CompletionException;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.TimeoutException;
import java.util.function.Consumer;

import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.SwingUtilities;

import com.dsg.nexusmod.controller.MenuHost;
import com.dsg.nexusmod.events.Subscription;
import com.dsg.nexusmod.json.JsonObject;
import com.dsg.nexusmod.osgi.PluginServices;
import com.dsg.nexusmod.rpc.PluginCapabilityChanged;
import com.dsg.nexusmod.rpc.PluginRpcClient;
import com.dsg.nexusmod.rpc.PluginRpcResponse;
import com.dsg.nexusmod.teste.showcase.ShowcaseControllerSupport;
import com.dsg.nexusmod.teste.showcase.ShowcaseUi;
import com.dsg.nexusmod.ui.lifecycle.OnChange;
import com.dsg.nexusmod.ui.lifecycle.OnDispose;
import com.dsg.nexusmod.ui.lifecycle.OnInit;

/**
 * Exemplo de consumo do {@code plugin-oauth} exclusivamente por RPC sobre o
 * {@code EventBus}, com payloads {@link JsonObject}. Não depende de classes do
 * plugin provedor: se ele não estiver instalado, a tela abre normalmente com o
 * aviso e os botões desabilitados.
 */
public class OAuthExemploController extends ShowcaseControllerSupport<JPanel> {

	record Timeouts(Duration probe, Duration action, Duration token, Duration login) {

		static Timeouts defaults() {
			return new Timeouts(Duration.ofSeconds(2), Duration.ofSeconds(15),
					Duration.ofSeconds(15), Duration.ofMinutes(5));
		}
	}

	private final PluginRpcClient client;
	private final Timeouts timeouts;
	private final Set<CompletableFuture<?>> pendingFutures = ConcurrentHashMap.newKeySet();

	private final JLabel availabilityLabel = new JLabel("Verificando plugin OAuth...");
	private final JLabel stateLabel = new JLabel("Estado: —");
	private final JLabel userLabel = new JLabel("Usuário: —");
	private final JLabel tokenTypeLabel = new JLabel("Tipo do token: —");
	private final JLabel expirationLabel = new JLabel("Expiração: —");
	private final JLabel tokenLabel = new JLabel("Token: ***");
	private final JLabel errorLabel = new JLabel(" ");

	private final JButton loginButton;
	private final JButton logoutButton;
	private final JButton tokenButton;
	private final JButton refreshButton;

	private Subscription capabilitySubscription;
	private Subscription notificationSubscription;
	private CompletableFuture<PluginRpcResponse> probeFuture;

	private volatile boolean fechado;
	private boolean disponivel;
	private boolean operacaoEmAndamento;
	private boolean verificacaoIniciada;

	public OAuthExemploController() {
		this(null);
	}

	public OAuthExemploController(PluginServices services) {
		this(services, Timeouts.defaults());
	}

	OAuthExemploController(PluginServices services, Timeouts timeouts) {
		super(new JPanel(), services);
		this.timeouts = timeouts == null ? Timeouts.defaults() : timeouts;
		this.client = services != null && services.events() != null
				? new PluginRpcClient(services.events())
				: null;
		configurePage("OAuth via RPC (JsonObject)",
				"Consome a sessão do plugin OAuth apenas por RPC sobre o EventBus, com payloads JsonObject. "
						+ "Nenhuma classe do plugin provedor é importada; sem ele instalado, a tela exibe o aviso.");

		loginButton = ShowcaseUi.button("Entrar", () -> executar(OAuthProtocol.ACTION_LOGIN, timeouts.login(),
				response -> atualizarEstado(StateInfo.from(response.payload()))));
		logoutButton = ShowcaseUi.button("Sair", () -> executar(OAuthProtocol.ACTION_LOGOUT, timeouts.action(),
				response -> {
					atualizarEstado(StateInfo.from(response.payload()));
					limparToken();
				}));
		tokenButton = ShowcaseUi.button("Obter token", () -> executar(OAuthProtocol.ACTION_ACCESS_TOKEN,
				timeouts.token(), response -> atualizarToken(TokenInfo.from(response.payload()))));
		refreshButton = ShowcaseUi.button("Forçar refresh (simular 401)", () -> executar(
				OAuthProtocol.ACTION_FORCE_REFRESH, timeouts.action(),
				response -> atualizarToken(TokenInfo.from(response.payload()))));

		JPanel content = ShowcaseUi.verticalContent();
		ShowcaseUi.addRow(content, ShowcaseUi.sectionTitle("Disponibilidade"));
		ShowcaseUi.addRow(content, availabilityLabel);
		ShowcaseUi.addRow(content, ShowcaseUi.code(
				"client.onCapabilityChanged(\"oauth.session\", event -> enable(event.available()))"));

		ShowcaseUi.addRow(content, ShowcaseUi.sectionTitle("Sessão"), 10);
		ShowcaseUi.addRow(content, stateLabel);
		ShowcaseUi.addRow(content, userLabel);

		ShowcaseUi.addRow(content, ShowcaseUi.sectionTitle("Token"), 10);
		ShowcaseUi.addRow(content, tokenTypeLabel);
		ShowcaseUi.addRow(content, expirationLabel);
		ShowcaseUi.addRow(content, tokenLabel);

		ShowcaseUi.addRow(content, ShowcaseUi.sectionTitle("Ações RPC"), 10);
		JPanel buttons = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
		buttons.add(loginButton);
		buttons.add(logoutButton);
		buttons.add(tokenButton);
		buttons.add(refreshButton);
		ShowcaseUi.addRow(content, buttons);
		ShowcaseUi.addRow(content, errorLabel);
		ShowcaseUi.addRow(content, ShowcaseUi.code(
				"client.call(\"oauth.session\", \"accessToken\", JsonObject.empty(), Duration.ofSeconds(15))"));
		ShowcaseUi.addRow(content, ShowcaseUi.html("O token é exibido apenas mascarado; erros mostram "
				+ "errorCode e errorMessage. Notificações do tópico oauth.state.changed atualizam a sessão.", 640));
		ShowcaseUi.finishVertical(content);
		panel.add(content, BorderLayout.CENTER);

		if (client != null) {
			capabilitySubscription = client.onCapabilityChanged(OAuthProtocol.CAPABILITY,
					this::aoDisponibilidadeMudar);
			notificationSubscription = client.onNotification(OAuthProtocol.NOTIFICATION_TOPIC,
					this::aoReceberNotificacao);
		} else {
			definirDisponivel(false);
		}
		atualizarBotoes();
	}

	@OnInit
	@Override
	public void onInit(MenuHost contextApp) {
		super.onInit(contextApp);
		if (verificacaoIniciada) {
			return;
		}
		verificacaoIniciada = true;
		verificarProvedor();
	}

	@OnChange
	@Override
	public void onChage(MenuHost contextApp) {
		super.onChage(contextApp);
		if (disponivel) {
			atualizarEstadoRemoto();
		}
	}

	@OnDispose
	public void onDispose() {
		fechado = true;
		if (capabilitySubscription != null) {
			capabilitySubscription.unsubscribe();
		}
		if (notificationSubscription != null) {
			notificationSubscription.unsubscribe();
		}
		for (CompletableFuture<?> future : new ArrayList<>(pendingFutures)) {
			future.cancel(false);
		}
		pendingFutures.clear();
		if (probeFuture != null) {
			probeFuture.cancel(false);
		}
		if (client != null) {
			client.close();
		}
	}

	PluginRpcClient client() {
		return client;
	}

	static String mascarar(String token) {
		if (token == null || token.length() < 12) {
			return "***";
		}
		return token.substring(0, 4) + "..." + token.substring(token.length() - 4);
	}

	private void verificarProvedor() {
		if (fechado) {
			return;
		}
		if (client == null) {
			definirDisponivel(false);
			return;
		}
		CompletableFuture<PluginRpcResponse> future;
		try {
			future = client.call(OAuthProtocol.CAPABILITY, OAuthProtocol.ACTION_STATE,
					JsonObject.empty(), timeouts.probe());
		} catch (RuntimeException e) {
			definirDisponivel(false);
			return;
		}
		probeFuture = future;
		acompanhar(future);
		future.whenComplete((response, error) -> SwingUtilities.invokeLater(() -> {
			if (fechado) {
				return;
			}
			if (error != null) {
				if (!isCancellation(error) && !disponivel) {
					definirDisponivel(false);
				}
				return;
			}
			definirDisponivel(true);
			if (response.success()) {
				errorLabel.setText(" ");
				atualizarEstado(StateInfo.from(response.payload()));
			} else {
				mostrarErro(response);
			}
		}));
	}

	private void atualizarEstadoRemoto() {
		if (fechado || client == null || !disponivel) {
			return;
		}
		CompletableFuture<PluginRpcResponse> future;
		try {
			future = client.call(OAuthProtocol.CAPABILITY, OAuthProtocol.ACTION_STATE,
					JsonObject.empty(), timeouts.action());
		} catch (RuntimeException e) {
			return;
		}
		acompanhar(future);
		future.whenComplete((response, error) -> SwingUtilities.invokeLater(() -> {
			if (fechado || error != null) {
				return;
			}
			if (response.success()) {
				atualizarEstado(StateInfo.from(response.payload()));
			} else {
				mostrarErro(response);
			}
		}));
	}

	private void executar(String action, Duration timeout, Consumer<PluginRpcResponse> aoSucesso) {
		if (fechado || client == null || !disponivel || operacaoEmAndamento) {
			return;
		}
		operacaoEmAndamento = true;
		atualizarBotoes();
		errorLabel.setText("Executando " + action + "...");
		CompletableFuture<PluginRpcResponse> future;
		try {
			future = client.call(OAuthProtocol.CAPABILITY, action, JsonObject.empty(), timeout);
		} catch (RuntimeException e) {
			operacaoEmAndamento = false;
			errorLabel.setText("Erro: falha ao enviar " + action);
			atualizarBotoes();
			return;
		}
		acompanhar(future);
		future.whenComplete((response, error) -> SwingUtilities.invokeLater(() -> {
			if (fechado) {
				return;
			}
			operacaoEmAndamento = false;
			if (error != null) {
				if (!isCancellation(error)) {
					errorLabel.setText("Erro: " + (isTimeout(error) ? "timeout" : "falha na chamada " + action));
				}
			} else if (!response.success()) {
				mostrarErro(response);
			} else {
				errorLabel.setText(" ");
				if (aoSucesso != null) {
					aoSucesso.accept(response);
				}
			}
			atualizarBotoes();
		}));
	}

	private void aoDisponibilidadeMudar(PluginCapabilityChanged event) {
		if (!OAuthProtocol.PROVIDER_ID.equals(event.providerId())) {
			return;
		}
		boolean available = event.available();
		SwingUtilities.invokeLater(() -> {
			if (fechado) {
				return;
			}
			definirDisponivel(available);
			if (available) {
				atualizarEstadoRemoto();
			}
		});
	}

	private void aoReceberNotificacao(JsonObject payload) {
		StateInfo info = StateInfo.from(payload);
		SwingUtilities.invokeLater(() -> {
			if (fechado) {
				return;
			}
			if (!disponivel) {
				definirDisponivel(true);
			}
			atualizarEstado(info);
		});
	}

	private void definirDisponivel(boolean disponivel) {
		this.disponivel = disponivel;
		availabilityLabel.setText(disponivel
				? "Plugin OAuth disponível (" + OAuthProtocol.PROVIDER_ID + ")"
				: "Plugin OAuth não instalado");
		atualizarBotoes();
	}

	private void atualizarBotoes() {
		boolean habilitado = disponivel && !operacaoEmAndamento;
		loginButton.setEnabled(habilitado);
		logoutButton.setEnabled(habilitado);
		tokenButton.setEnabled(habilitado);
		refreshButton.setEnabled(habilitado);
	}

	private void atualizarEstado(StateInfo info) {
		stateLabel.setText("Estado: " + (isBlank(info.state()) ? "—" : info.state()));
		userLabel.setText("Usuário: " + descreverUsuario(info));
	}

	private void atualizarToken(TokenInfo token) {
		tokenTypeLabel.setText("Tipo do token: " + (isBlank(token.tokenType()) ? "—" : token.tokenType()));
		expirationLabel.setText("Expiração: "
				+ (token.expiresAt() == null ? "—" : token.expiresAt().toString()));
		tokenLabel.setText("Token: " + mascarar(token.accessToken()));
	}

	private void limparToken() {
		tokenTypeLabel.setText("Tipo do token: —");
		expirationLabel.setText("Expiração: —");
		tokenLabel.setText("Token: ***");
	}

	private void mostrarErro(PluginRpcResponse response) {
		String text = "Erro: " + response.errorCode();
		if (!isBlank(response.errorMessage())) {
			text += " — " + response.errorMessage();
		}
		errorLabel.setText(text);
	}

	private void acompanhar(CompletableFuture<?> future) {
		pendingFutures.add(future);
		future.whenComplete((result, error) -> pendingFutures.remove(future));
	}

	private static String descreverUsuario(StateInfo info) {
		if (info == null) {
			return "—";
		}
		String nome = !isBlank(info.displayName()) ? info.displayName()
				: (!isBlank(info.subject()) ? info.subject() : null);
		if (nome == null) {
			return isBlank(info.email()) ? "—" : info.email();
		}
		if (!isBlank(info.email()) && !info.email().equals(nome)) {
			return nome + " (" + info.email() + ")";
		}
		return nome;
	}

	private static boolean isBlank(String value) {
		return value == null || value.isBlank();
	}

	private static boolean isTimeout(Throwable error) {
		Throwable cause = unwrap(error);
		return cause instanceof TimeoutException;
	}

	private static boolean isCancellation(Throwable error) {
		Throwable cause = unwrap(error);
		return cause instanceof CancellationException;
	}

	private static Throwable unwrap(Throwable error) {
		Throwable cause = error;
		while (cause instanceof CompletionException && cause.getCause() != null) {
			cause = cause.getCause();
		}
		return cause;
	}
}
