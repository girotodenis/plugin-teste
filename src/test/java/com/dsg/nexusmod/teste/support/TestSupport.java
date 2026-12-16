package com.dsg.nexusmod.teste.support;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.atomic.AtomicReference;
import java.util.function.Consumer;

import javax.swing.SwingUtilities;

import com.dsg.nexusmod.controller.UiHost;
import com.dsg.nexusmod.events.EventBus;
import com.dsg.nexusmod.events.Subscription;
import com.dsg.nexusmod.osgi.AppSettingsRepository;
import com.dsg.nexusmod.osgi.HostEnvironment;
import com.dsg.nexusmod.osgi.PluginInstallService;
import com.dsg.nexusmod.osgi.PluginScope;
import com.dsg.nexusmod.osgi.PluginServices;
import com.dsg.nexusmod.osgi.PluginSettingsRepository;
import com.dsg.nexusmod.osgi.SimplePluginScope;
import com.dsg.nexusmod.osgi.UnitOfWork;
import com.dsg.nexusmod.ui.ScreenDefinition;
import com.dsg.nexusmod.ui.SettingsContributor;
import com.dsg.nexusmod.ui.SettingsService;
import com.dsg.nexusmod.ui.TaskNotificationType;
import com.dsg.nexusmod.updates.DisabledPluginUpdateService;
import com.dsg.nexusmod.updates.PluginUpdateService;
import com.dsg.ui.HostEventBus;

public final class TestSupport {

	private TestSupport() {
	}

	public static void onEdt(ThrowingRunnable runnable) throws Exception {
		AtomicReference<Throwable> failure = new AtomicReference<>();
		SwingUtilities.invokeAndWait(() -> {
			try {
				runnable.run();
			} catch (Throwable t) {
				failure.set(t);
			}
		});
		if (failure.get() != null) {
			if (failure.get() instanceof AssertionError error) {
				throw error;
			}
			throw new AssertionError(failure.get());
		}
	}

	public interface ThrowingRunnable {
		void run() throws Exception;
	}

	public record Notification(String message, TaskNotificationType type) {
	}

	public static final class FakeRoot implements UiHost {
		public final List<String> opened = new ArrayList<>();
		public final List<String> toggled = new ArrayList<>();
		public final List<ScreenDefinition> menuItems = new ArrayList<>();
		public final List<Object> shownContents = new ArrayList<>();
		public final List<Notification> notifications = new ArrayList<>();
		public int refreshCount;
		public int closeCount;
		public int collapseCount;
		public int expandCount;

		@Override
		public void addMenuItem(ScreenDefinition screen) {
			menuItems.add(screen);
		}

		@Override
		public void showContent(Object screen) {
			shownContents.add(screen);
		}

		@Override
		public void addNotification(String message, TaskNotificationType type) {
			notifications.add(new Notification(message, type));
		}

		@Override
		public void refreshFooterActions() {
			refreshCount++;
		}

		@Override
		public void openSidePanel(String id) {
			opened.add(id);
		}

		@Override
		public void closeSidePanel() {
			closeCount++;
		}

		@Override
		public void toggleSidePanel(String id) {
			toggled.add(id);
		}

		@Override
		public void collapseSidePanel() {
			collapseCount++;
		}

		@Override
		public void expandSidePanel() {
			expandCount++;
		}
	}

	public static final class FakeServices implements PluginServices {
		private final SimplePluginScope scope = new SimplePluginScope("teste-plugin");
		private final HostEventBus delegateBus = new HostEventBus();
		public final List<Object> published = new ArrayList<>();
		private final EventBus recordingBus = new EventBus() {
			@Override
			public <T> Subscription subscribe(Class<T> eventType, Consumer<T> listener) {
				return delegateBus.subscribe(eventType, listener);
			}

			@Override
			public <T> void publish(T event) {
				published.add(event);
				delegateBus.publish(event);
			}
		};
		private final SettingsService settings;
		private final Map<String, Map<String, String>> pluginSettings = new LinkedHashMap<>();
		private final Map<String, String> appSettings = new LinkedHashMap<>();

		public FakeServices() {
			this(new InMemorySettings());
		}

		public FakeServices(SettingsService settings) {
			this.settings = settings;
		}

		public List<Object> publishedOf(Class<?> type) {
			return published.stream().filter(type::isInstance).toList();
		}

		@Override
		public PluginSettingsRepository pluginSettings() {
			return new PluginSettingsRepository() {
				@Override
				public String get(String pluginId, String key, String defaultValue) {
					return pluginSettings.getOrDefault(pluginId, Map.of()).getOrDefault(key, defaultValue);
				}

				@Override
				public void set(String pluginId, String key, String value) {
					pluginSettings.computeIfAbsent(pluginId, id -> new LinkedHashMap<>()).put(key, value);
				}

				@Override
				public Map<String, String> getAll(String pluginId) {
					return new LinkedHashMap<>(pluginSettings.getOrDefault(pluginId, Map.of()));
				}
			};
		}

		@Override
		public AppSettingsRepository appSettings() {
			return new AppSettingsRepository() {
				@Override
				public String get(String key, String defaultValue) {
					return appSettings.getOrDefault(key, defaultValue);
				}

				@Override
				public Optional<String> find(String key) {
					return Optional.ofNullable(appSettings.get(key));
				}

				@Override
				public void set(String key, String value) {
					appSettings.put(key, value);
				}
			};
		}

		@Override
		public UnitOfWork unitOfWork() {
			return new UnitOfWork() {
				@Override
				public void begin() {
				}

				@Override
				public void commit() {
				}

				@Override
				public void rollback() {
				}
			};
		}

		@Override
		public SettingsService settings() {
			return settings;
		}

		@Override
		public PluginInstallService install() {
			return null;
		}

		@Override
		public HostEnvironment environment() {
			return null;
		}

		@Override
		public EventBus events() {
			return recordingBus;
		}

		@Override
		public PluginUpdateService updates() {
			return new DisabledPluginUpdateService();
		}

		@Override
		public PluginScope scope() {
			return scope;
		}
	}

	public static final class InMemorySettings implements SettingsService {
		private final Map<String, Map<String, String>> data = new LinkedHashMap<>();

		@Override
		public String get(String pluginId, String key, String defaultValue) {
			Map<String, String> values = data.get(pluginId);
			if (values == null) {
				return defaultValue;
			}
			String value = values.get(key);
			return value == null ? defaultValue : value;
		}

		@Override
		public void set(String pluginId, String key, String value) {
			data.computeIfAbsent(pluginId, k -> new LinkedHashMap<>()).put(key, value);
		}

		@Override
		public Map<String, String> getAll(String pluginId) {
			return new LinkedHashMap<>(data.getOrDefault(pluginId, Map.of()));
		}

		@Override
		public void register(SettingsContributor contributor) {
		}

		@Override
		public List<SettingsContributor> getContributors() {
			return List.of();
		}
	}
}
