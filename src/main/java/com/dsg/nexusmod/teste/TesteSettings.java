package com.dsg.nexusmod.teste;

import com.dsg.nexusmod.ui.SettingsService;

/**
 * Namespace e chaves persistidas pelo plugin no {@link SettingsService}.
 */
public final class TesteSettings {

	public static final String NAMESPACE = "teste-plugin";
	public static final String SHOW_TIP = "show_tip";

	private TesteSettings() {
	}

	public static boolean isShowTip(SettingsService service) {
		return service != null && "true".equals(service.get(NAMESPACE, SHOW_TIP, "false"));
	}

	public static void setShowTip(SettingsService service, boolean value) {
		if (service != null) {
			service.set(NAMESPACE, SHOW_TIP, String.valueOf(value));
		}
	}
}
