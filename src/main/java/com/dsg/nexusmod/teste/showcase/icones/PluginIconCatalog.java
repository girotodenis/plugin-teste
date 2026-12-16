package com.dsg.nexusmod.teste.showcase.icones;

import java.io.IOException;
import java.io.InputStream;
import java.net.URL;
import java.util.ArrayList;
import java.util.List;
import java.util.Properties;

/**
 * Lê o catálogo de temas de ícones publicado pelo plugin {@code icons-plugin}
 * usando os recursos do classloader do plugin. O PF4J delega a busca de
 * recursos para os plugins declarados em {@code plugin.dependencies}.
 */
public final class PluginIconCatalog {

	public static final String CATALOG_RESOURCE = "/icons/catalog.properties";

	public record Icon(String id, String path, URL url) {
	}

	public record Theme(
			String id,
			String name,
			String set,
			String mode,
			String ink,
			String license,
			String source,
			List<Icon> icons) {

		public Theme {
			icons = List.copyOf(icons);
		}
	}

	private final List<Theme> themes;

	private PluginIconCatalog(List<Theme> themes) {
		this.themes = List.copyOf(themes);
	}

	public List<Theme> themes() {
		return themes;
	}

	public int totalIcons() {
		return themes.stream().mapToInt(theme -> theme.icons().size()).sum();
	}

	public static PluginIconCatalog load() {
		try (InputStream in = PluginIconCatalog.class.getResourceAsStream(CATALOG_RESOURCE)) {
			if (in == null) {
				return new PluginIconCatalog(List.of());
			}
			Properties properties = new Properties();
			properties.load(in);
			return fromProperties(properties);
		} catch (IOException e) {
			throw new IllegalStateException("Não foi possível ler o catálogo de ícones do icons-plugin", e);
		}
	}

	private static PluginIconCatalog fromProperties(Properties properties) {
		List<Theme> themes = new ArrayList<>();
		for (String token : properties.getProperty("themes", "").split(",")) {
			String themeId = token.trim();
			if (themeId.isEmpty()) {
				continue;
			}
			String prefix = "theme." + themeId + ".";
			String set = properties.getProperty(prefix + "set", "");
			String mode = properties.getProperty(prefix + "mode", "");
			List<Icon> icons = new ArrayList<>();
			for (String rawIcon : properties.getProperty(prefix + "icons", "").split(",")) {
				String iconId = rawIcon.trim();
				if (iconId.isEmpty()) {
					continue;
				}
				String path = "/icons/" + set + "/" + mode + "/" + iconId + ".svg";
				icons.add(new Icon(iconId, path, PluginIconCatalog.class.getResource(path)));
			}
			themes.add(new Theme(
					themeId,
					properties.getProperty(prefix + "name", themeId),
					set,
					mode,
					properties.getProperty(prefix + "ink", ""),
					properties.getProperty(prefix + "license", ""),
					properties.getProperty(prefix + "source", ""),
					icons));
		}
		return new PluginIconCatalog(themes);
	}
}
