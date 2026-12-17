package com.dsg.nexusmod.teste.oauth;

import com.dsg.nexusmod.json.JsonObject;

/**
 * DTO local do plugin-teste para o payload de estado devolvido pelo
 * {@code plugin-oauth} via RPC ({@code oauth.session / state}) ou notificação
 * ({@code oauth.state.changed}).
 */
public record StateInfo(String state, String subject, String displayName, String email) {

	public static StateInfo from(JsonObject payload) {
		JsonObject source = payload == null ? JsonObject.empty() : payload;
		String state = source.getString("state").orElse(null);
		JsonObject user = source.getObject("user").orElse(null);
		if (user == null) {
			return new StateInfo(state, null, null, null);
		}
		return new StateInfo(
				state,
				user.getString("subject").orElse(null),
				user.getString("displayName").orElse(null),
				user.getString("email").orElse(null));
	}
}
