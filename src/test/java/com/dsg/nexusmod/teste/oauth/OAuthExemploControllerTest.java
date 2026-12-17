package com.dsg.nexusmod.teste.oauth;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.awt.Component;
import java.awt.Container;
import java.time.Duration;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.function.Function;

import javax.swing.JButton;
import javax.swing.JLabel;

import org.junit.jupiter.api.Test;

import com.dsg.nexusmod.events.Subscription;
import com.dsg.nexusmod.json.JsonNull;
import com.dsg.nexusmod.json.JsonObject;
import com.dsg.nexusmod.rpc.PluginCapabilityChanged;
import com.dsg.nexusmod.rpc.PluginNotification;
import com.dsg.nexusmod.rpc.PluginRpcRequest;
import com.dsg.nexusmod.rpc.PluginRpcResponse;
import com.dsg.nexusmod.teste.support.TestSupport;
import com.dsg.nexusmod.teste.support.TestSupport.FakeRoot;
import com.dsg.nexusmod.teste.support.TestSupport.FakeServices;

class OAuthExemploControllerTest {

	private static final String TOKEN_1 = "eyJhbGciOiJIUzI1NiJ9.abcdefghijklmnop.qrstuvwxyz012345";
	private static final String TOKEN_2 = "eyJhbGciOiJIUzI1NiJ9.zyxwvutsrqponmlk.9876543210zyxwvu";

	@Test
	void tokenInfoMapeiaCamposEListaDeScopes() {
		JsonObject payload = JsonObject.builder()
				.put("providerId", "keycloak")
				.put("tokenType", "Bearer")
				.put("accessToken", "abc123")
				.put("expiresAt", "2026-12-17T12:00:00Z")
				.putStrings("scopes", List.of("openid", "profile"))
				.build();

		TokenInfo info = TokenInfo.from(payload);

		assertEquals("Bearer", info.tokenType());
		assertEquals("abc123", info.accessToken());
		assertEquals(Instant.parse("2026-12-17T12:00:00Z"), info.expiresAt());
		assertEquals(List.of("openid", "profile"), info.scopes());
	}

	@Test
	void tokenInfoAceitaScopesVazioEAusente() {
		TokenInfo vazio = TokenInfo.from(JsonObject.builder()
				.put("tokenType", "Bearer")
				.putStrings("scopes", List.of())
				.build());
		assertEquals(List.of(), vazio.scopes());

		TokenInfo ausente = TokenInfo.from(JsonObject.empty());
		assertNull(ausente.tokenType());
		assertNull(ausente.accessToken());
		assertNull(ausente.expiresAt());
		assertEquals(List.of(), ausente.scopes());
	}

	@Test
	void stateInfoMapeiaUsuarioEAceitaAusenteOuJsonNull() {
		StateInfo comUsuario = StateInfo.from(JsonObject.builder()
				.put("providerId", "keycloak")
				.put("state", "AUTHENTICATED")
				.put("user", JsonObject.builder()
						.put("subject", "sub-1")
						.put("displayName", "Alice Silva")
						.put("email", "alice@exemplo.com")
						.build())
				.build());
		assertEquals(new StateInfo("AUTHENTICATED", "sub-1", "Alice Silva", "alice@exemplo.com"), comUsuario);

		StateInfo semUsuario = StateInfo.from(JsonObject.builder().put("state", "UNAUTHENTICATED").build());
		assertEquals(new StateInfo("UNAUTHENTICATED", null, null, null), semUsuario);

		StateInfo usuarioNull = StateInfo.from(JsonObject.builder()
				.put("state", "UNAUTHENTICATED")
				.put("user", JsonNull.INSTANCE)
				.build());
		assertEquals(new StateInfo("UNAUTHENTICATED", null, null, null), usuarioNull);
	}

	@Test
	void mascaraTokenNuncaExibeValorCompleto() {
		assertEquals("***", OAuthExemploController.mascarar(null));
		assertEquals("***", OAuthExemploController.mascarar(""));
		assertEquals("***", OAuthExemploController.mascarar("curto123"));
		String mascarado = OAuthExemploController.mascarar(TOKEN_1);
		assertTrue(mascarado.startsWith("eyJh"));
		assertTrue(mascarado.endsWith("2345"));
		assertFalse(mascarado.contains(TOKEN_1));
	}

	@Test
	void telaDetectaProvedorEExecutaAcoesRpc() throws Exception {
		FakeServices services = new FakeServices();
		try (FakeOAuthResponder responder = new FakeOAuthResponder(services)) {
			responder.onSuccess("state", () -> estado("AUTHENTICATED", "Alice Silva", "alice@exemplo.com"))
					.onSuccess("login", () -> estado("AUTHENTICATED", "Alice Silva", "alice@exemplo.com"))
					.onSuccess("logout", () -> estado("UNAUTHENTICATED", null, null))
					.onSuccess("accessToken", () -> token(TOKEN_1))
					.onSuccess("forceRefresh", () -> token(TOKEN_2));

			FakeRoot root = new FakeRoot();
			OAuthExemploController controller = criar(services);
			TestSupport.onEdt(() -> controller.onInit(root));

			aguardar(() -> {
				assertNotNull(label(controller.getPanel(), "Plugin OAuth disponível"));
				assertTrue(button(controller.getPanel(), "Entrar").isEnabled());
				assertTrue(button(controller.getPanel(), "Sair").isEnabled());
				assertTrue(button(controller.getPanel(), "Obter token").isEnabled());
				assertTrue(button(controller.getPanel(), "Forçar refresh (simular 401)").isEnabled());
				assertTrue(label(controller.getPanel(), "Estado:").getText().contains("AUTHENTICATED"));
				String usuario = label(controller.getPanel(), "Usuário:").getText();
				assertTrue(usuario.contains("Alice Silva"));
				assertTrue(usuario.contains("alice@exemplo.com"));
			});
			assertTrue(responder.count("state") >= 1);

			TestSupport.onEdt(() -> button(controller.getPanel(), "Entrar").doClick());
			aguardar(() -> {
				assertEquals(1, responder.count("login"));
				assertTrue(button(controller.getPanel(), "Entrar").isEnabled());
				assertTrue(label(controller.getPanel(), "Estado:").getText().contains("AUTHENTICATED"));
			});

			TestSupport.onEdt(() -> button(controller.getPanel(), "Obter token").doClick());
			aguardar(() -> {
				assertEquals(1, responder.count("accessToken"));
				String texto = label(controller.getPanel(), "Token:").getText();
				assertEquals("Token: " + OAuthExemploController.mascarar(TOKEN_1), texto);
				assertFalse(texto.contains(TOKEN_1));
				assertTrue(label(controller.getPanel(), "Tipo do token:").getText().contains("Bearer"));
				assertTrue(label(controller.getPanel(), "Expiração:").getText().contains("2026-12-17T12:00:00Z"));
			});

			TestSupport.onEdt(() -> button(controller.getPanel(), "Forçar refresh (simular 401)").doClick());
			aguardar(() -> {
				assertEquals(1, responder.count("forceRefresh"));
				assertTrue(label(controller.getPanel(), "Token:")
						.getText().contains(OAuthExemploController.mascarar(TOKEN_2)));
			});

			TestSupport.onEdt(() -> button(controller.getPanel(), "Sair").doClick());
			aguardar(() -> {
				assertEquals(1, responder.count("logout"));
				assertTrue(label(controller.getPanel(), "Estado:").getText().contains("UNAUTHENTICATED"));
				assertEquals("Token: ***", label(controller.getPanel(), "Token:").getText());
				assertTrue(button(controller.getPanel(), "Sair").isEnabled());
			});
		}
	}

	@Test
	void notificacaoStateChangedAtualizaEstado() throws Exception {
		FakeServices services = new FakeServices();
		try (FakeOAuthResponder responder = new FakeOAuthResponder(services)) {
			responder.onSuccess("state", () -> estado("UNAUTHENTICATED", null, null));

			OAuthExemploController controller = criar(services);
			TestSupport.onEdt(() -> controller.onInit(new FakeRoot()));
			aguardar(() -> assertNotNull(label(controller.getPanel(), "Plugin OAuth disponível")));

			TestSupport.onEdt(() -> services.events().publish(new PluginNotification(
					OAuthProtocol.NOTIFICATION_TOPIC,
					estado("AUTHENTICATED", "Bob Souza", "bob@exemplo.com"))));

			aguardar(() -> {
				assertTrue(label(controller.getPanel(), "Estado:").getText().contains("AUTHENTICATED"));
				String usuario = label(controller.getPanel(), "Usuário:").getText();
				assertTrue(usuario.contains("Bob Souza"));
				assertTrue(usuario.contains("bob@exemplo.com"));
			});
		}
	}

	@Test
	void capabilityChangedDesabilitaEHabilitaBotoes() throws Exception {
		FakeServices services = new FakeServices();
		try (FakeOAuthResponder responder = new FakeOAuthResponder(services)) {
			responder.onSuccess("state", () -> estado("AUTHENTICATED", "Alice", "alice@exemplo.com"));

			OAuthExemploController controller = criar(services);
			TestSupport.onEdt(() -> controller.onInit(new FakeRoot()));
			aguardar(() -> assertTrue(button(controller.getPanel(), "Entrar").isEnabled()));

			TestSupport.onEdt(() -> services.events().publish(
					new PluginCapabilityChanged(OAuthProtocol.CAPABILITY, OAuthProtocol.PROVIDER_ID, false)));
			aguardar(() -> {
				assertFalse(button(controller.getPanel(), "Entrar").isEnabled());
				assertFalse(button(controller.getPanel(), "Sair").isEnabled());
				assertFalse(button(controller.getPanel(), "Obter token").isEnabled());
				assertFalse(button(controller.getPanel(), "Forçar refresh (simular 401)").isEnabled());
				assertEquals("Plugin OAuth não instalado", label(controller.getPanel(), "Plugin OAuth").getText());
			});

			TestSupport.onEdt(() -> services.events().publish(
					new PluginCapabilityChanged(OAuthProtocol.CAPABILITY, OAuthProtocol.PROVIDER_ID, true)));
			aguardar(() -> {
				assertTrue(button(controller.getPanel(), "Entrar").isEnabled());
				assertTrue(label(controller.getPanel(), "Plugin OAuth disponível").getText().contains("keycloak"));
			});
		}
	}

	@Test
	void erroDeRespostaApareceNaUi() throws Exception {
		FakeServices services = new FakeServices();
		try (FakeOAuthResponder responder = new FakeOAuthResponder(services)) {
			responder.onSuccess("state", () -> estado("UNAUTHENTICATED", null, null))
					.on("accessToken", request -> PluginRpcResponse.failure(request,
							OAuthProtocol.ERROR_NOT_AUTHENTICATED, "Nenhuma sessão OAuth ativa"));

			OAuthExemploController controller = criar(services);
			TestSupport.onEdt(() -> controller.onInit(new FakeRoot()));
			aguardar(() -> assertTrue(button(controller.getPanel(), "Obter token").isEnabled()));

			TestSupport.onEdt(() -> button(controller.getPanel(), "Obter token").doClick());
			aguardar(() -> {
				String erro = label(controller.getPanel(), "Erro:").getText();
				assertTrue(erro.contains("not_authenticated"));
				assertTrue(erro.contains("Nenhuma sessão OAuth ativa"));
				assertTrue(button(controller.getPanel(), "Obter token").isEnabled());
			});
			assertEquals("Token: ***", label(controller.getPanel(), "Token:").getText());
		}
	}

	@Test
	void semRespondedorMostraAvisoAposTimeoutSemExcecao() throws Exception {
		FakeServices services = new FakeServices();
		OAuthExemploController controller = criar(services);
		TestSupport.onEdt(() -> controller.onInit(new FakeRoot()));

		aguardar(() -> {
			assertEquals("Plugin OAuth não instalado", label(controller.getPanel(), "Plugin OAuth").getText());
			assertFalse(button(controller.getPanel(), "Entrar").isEnabled());
			assertFalse(button(controller.getPanel(), "Obter token").isEnabled());
			assertEquals("Estado: —", label(controller.getPanel(), "Estado:").getText());
		});
	}

	@Test
	void disposeFechaClientECancelaFuturoDoProbe() throws Exception {
		FakeServices services = new FakeServices();
		OAuthExemploController controller = criar(services);
		TestSupport.onEdt(() -> controller.onInit(new FakeRoot()));
		TestSupport.onEdt(controller::onDispose);

		assertNotNull(controller.client());
		assertThrows(IllegalStateException.class,
				() -> controller.client().onNotification(OAuthProtocol.NOTIFICATION_TOPIC, payload -> {
				}));

		TestSupport.onEdt(() -> services.events().publish(
				new PluginCapabilityChanged(OAuthProtocol.CAPABILITY, OAuthProtocol.PROVIDER_ID, false)));
		Thread.sleep(150);
		TestSupport.onEdt(() -> {
			assertEquals("Verificando plugin OAuth...",
					label(controller.getPanel(), "Verificando plugin OAuth").getText());
			assertFalse(button(controller.getPanel(), "Entrar").isEnabled());
		});
	}

	private static OAuthExemploController criar(FakeServices services) {
		return new OAuthExemploController(services, new OAuthExemploController.Timeouts(
				Duration.ofMillis(50), Duration.ofSeconds(1), Duration.ofSeconds(1), Duration.ofSeconds(1)));
	}

	private static JsonObject estado(String state, String displayName, String email) {
		JsonObject.Builder builder = JsonObject.builder()
				.put("providerId", OAuthProtocol.PROVIDER_ID)
				.put("state", state);
		if (displayName == null && email == null) {
			builder.put("user", JsonNull.INSTANCE);
		} else {
			builder.put("user", JsonObject.builder()
					.put("subject", "sub-1")
					.put("displayName", displayName)
					.put("email", email)
					.build());
		}
		return builder.build();
	}

	private static JsonObject token(String accessToken) {
		return JsonObject.builder()
				.put("providerId", OAuthProtocol.PROVIDER_ID)
				.put("tokenType", "Bearer")
				.put("accessToken", accessToken)
				.put("expiresAt", "2026-12-17T12:00:00Z")
				.putStrings("scopes", List.of("openid", "profile"))
				.build();
	}

	private static void aguardar(TestSupport.ThrowingRunnable verificacao) throws Exception {
		long deadline = System.currentTimeMillis() + 3000;
		AssertionError ultimo = null;
		while (System.currentTimeMillis() < deadline) {
			try {
				TestSupport.onEdt(verificacao);
				return;
			} catch (AssertionError error) {
				ultimo = error;
				Thread.sleep(20);
			}
		}
		throw ultimo != null ? ultimo : new AssertionError("Condição não atendida no prazo");
	}

	private static JButton button(Container root, String text) {
		for (JButton button : findAll(root, JButton.class)) {
			if (text.equals(button.getText())) {
				return button;
			}
		}
		throw new AssertionError("Botão não encontrado: " + text);
	}

	private static JLabel label(Container root, String prefix) {
		for (JLabel label : findAll(root, JLabel.class)) {
			if (label.getText() != null && label.getText().startsWith(prefix)) {
				return label;
			}
		}
		throw new AssertionError("Label não encontrado: " + prefix);
	}

	private static <T extends Component> List<T> findAll(Container root, Class<T> type) {
		List<T> found = new ArrayList<>();
		for (Component component : root.getComponents()) {
			if (type.isInstance(component)) {
				found.add(type.cast(component));
			}
			if (component instanceof Container container) {
				found.addAll(findAll(container, type));
			}
		}
		return found;
	}

	private static final class FakeOAuthResponder implements AutoCloseable {

		private final FakeServices services;
		private final Subscription subscription;
		private final List<PluginRpcRequest> requests = new CopyOnWriteArrayList<>();
		private final Map<String, Function<PluginRpcRequest, PluginRpcResponse>> handlers =
				new ConcurrentHashMap<>();

		FakeOAuthResponder(FakeServices services) {
			this.services = services;
			this.subscription = services.events().subscribe(PluginRpcRequest.class, request -> {
				requests.add(request);
				Function<PluginRpcRequest, PluginRpcResponse> handler = handlers.get(request.action());
				if (handler != null) {
					PluginRpcResponse response = handler.apply(request);
					if (response != null) {
						services.events().publish(response);
					}
				}
			});
		}

		FakeOAuthResponder on(String action, Function<PluginRpcRequest, PluginRpcResponse> handler) {
			handlers.put(action, handler);
			return this;
		}

		FakeOAuthResponder onSuccess(String action, java.util.function.Supplier<JsonObject> payload) {
			return on(action, request -> PluginRpcResponse.success(request, payload.get()));
		}

		long count(String action) {
			return requests.stream().filter(request -> action.equals(request.action())).count();
		}

		@Override
		public void close() {
			subscription.unsubscribe();
		}
	}
}
