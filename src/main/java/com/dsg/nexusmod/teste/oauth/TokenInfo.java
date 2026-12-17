package com.dsg.nexusmod.teste.oauth;

import java.time.Instant;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.List;

import com.dsg.nexusmod.json.JsonObject;
import com.dsg.nexusmod.json.JsonString;

/**
 * DTO local do plugin-teste para o payload de token devolvido pelo
 * {@code plugin-oauth} via RPC ({@code oauth.session / accessToken}).
 */
public record TokenInfo(String tokenType, String accessToken, Instant expiresAt, List<String> scopes) {

	public TokenInfo {
		scopes = scopes == null ? List.of() : List.copyOf(scopes);
	}

	public static TokenInfo from(JsonObject payload) {
		JsonObject source = payload == null ? JsonObject.empty() : payload;
		return new TokenInfo(
				source.getString("tokenType").orElse(null),
				source.getString("accessToken").orElse(null),
				parseInstant(source.getString("expiresAt").orElse(null)),
				scopes(source));
	}

	private static Instant parseInstant(String text) {
		if (text == null || text.isBlank()) {
			return null;
		}
		try {
			return Instant.parse(text);
		} catch (DateTimeParseException e) {
			return null;
		}
	}

	private static List<String> scopes(JsonObject source) {
		return source.getArray("scopes")
				.map(array -> {
					List<String> values = new ArrayList<>();
					array.values().forEach(value -> {
						if (value instanceof JsonString string) {
							values.add(string.value());
						}
					});
					return List.copyOf(values);
				})
				.orElse(List.of());
	}
}
