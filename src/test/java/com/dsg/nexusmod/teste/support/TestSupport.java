package com.dsg.nexusmod.teste.support;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.atomic.AtomicReference;
import java.util.function.Consumer;

import javax.swing.JFrame;
import javax.swing.JPanel;
import javax.swing.SwingUtilities;

import com.dsg.nexusmod.controller.AbstractEventListener;
import com.dsg.nexusmod.controller.ControllerContent;
import com.dsg.nexusmod.controller.ControllerRoot;
import com.dsg.nexusmod.controller.MenuItem;
import com.dsg.nexusmod.events.EventBus;
import com.dsg.nexusmod.events.Subscription;
import com.dsg.nexusmod.osgi.HostEnvironment;
import com.dsg.nexusmod.osgi.PluginInstallService;
import com.dsg.nexusmod.osgi.PluginScope;
import com.dsg.nexusmod.osgi.PluginServices;
import com.dsg.nexusmod.osgi.Session;
import com.dsg.nexusmod.osgi.SimplePluginScope;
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

	public static final class FakeRoot implements ControllerRoot {
		public final List<String> opened = new ArrayList<>();
		public final List<String> toggled = new ArrayList<>();
		public final List<Object> firedObjects = new ArrayList<>();
		public final List<MenuItem> menuItems = new ArrayList<>();
		public final List<ControllerContent<? extends JPanel>> shownContents = new ArrayList<>();
		public final List<Notification> notifications = new ArrayList<>();
		public int refreshCount;
		public int closeCount;
		public int collapseCount;
		public int expandCount;

		@Override
		@SuppressWarnings("deprecation")
		public <T> void fireEvent(T event) {
			firedObjects.add(event);
		}

		@Override
		public <T> void registerEvent(Class<T> eventClass, AbstractEventListener<T> eventListener) {
		}

		@Override
		public void addMenuItem(MenuItem menuItem) {
			menuItems.add(menuItem);
		}

		@Override
		public void showContent(ControllerContent<? extends JPanel> controller) {
			shownContents.add(controller);
		}

		@Override
		public void addNotification(String message, TaskNotificationType type) {
			notifications.add(new Notification(message, type));
		}

		@Override
		public void removeMenu(String string) {
		}

		@Override
		public void removeMenuByPlugin(String pluginId) {
		}

		@Override
		public JFrame getFrame() {
			return null;
		}

		@Override
		public void updateAll(Class<?> lookAndFeel) {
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

		@Override
		@Deprecated
		public Session session() {
			return null;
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
