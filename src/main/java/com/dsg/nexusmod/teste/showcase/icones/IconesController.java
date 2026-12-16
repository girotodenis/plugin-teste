package com.dsg.nexusmod.teste.showcase.icones;

import java.awt.BorderLayout;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Graphics;
import java.awt.GridLayout;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.Enumeration;
import java.util.List;
import java.util.Locale;

import javax.swing.BorderFactory;
import javax.swing.BoxLayout;
import javax.swing.Icon;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTabbedPane;
import javax.swing.JTextField;
import javax.swing.SwingConstants;
import javax.swing.UIManager;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;

import com.dsg.nexusmod.teste.showcase.ShowcaseControllerSupport;
import com.dsg.nexusmod.teste.showcase.ShowcaseUi;
import com.formdev.flatlaf.extras.FlatSVGIcon;

/**
 * Catálogo de ícones disponíveis para plugins: os ícones do {@code UIManager}
 * (Look & Feel atual) e os temas publicados pelo plugin {@code icons-plugin}.
 */
public class IconesController extends ShowcaseControllerSupport<JPanel> {

	private record SystemIcon(String key, Icon icon) {
	}

	private final List<SystemIcon> systemIcons = new ArrayList<>();
	private final PluginIconCatalog catalog;
	private final JPanel systemGrid = new JPanel(new GridLayout(0, 6, 8, 8));
	private final JPanel pluginContent = new JPanel();

	public IconesController() {
		super(new JPanel());
		configurePage("Ícones",
				"Cada Look & Feel expõe ícones pelo UIManager. O plugin icons-plugin, declarado em "
						+ "plugin.dependencies, fornece temas SVG adicionais lidos pelo classloader do PF4J.");

		coletarIconesDoSistema();
		catalog = PluginIconCatalog.load();

		JTabbedPane tabs = new JTabbedPane();
		tabs.addTab("Sistema (" + systemIcons.size() + ")", criarAbaSistema());
		tabs.addTab("icons-plugin (" + catalog.totalIcons() + ")", criarAbaPlugin());
		panel.add(tabs, BorderLayout.CENTER);
	}

	private void coletarIconesDoSistema() {
		Enumeration<Object> keys = UIManager.getDefaults().keys();
		while (keys.hasMoreElements()) {
			Object valor = keys.nextElement();
			if (valor instanceof String key) {
				Icon icon = UIManager.getIcon(key);
				if (icon != null) {
					systemIcons.add(new SystemIcon(key, new SafeIcon(icon)));
				}
			}
		}
		systemIcons.sort(Comparator.comparing(SystemIcon::key));
	}

	private JPanel criarAbaSistema() {
		JPanel tab = new JPanel(new BorderLayout(0, 8));
		tab.setBorder(BorderFactory.createEmptyBorder(8, 8, 8, 8));

		JTextField filtro = new JTextField();
		filtro.setToolTipText("Filtrar por chave do UIManager");
		JPanel topo = new JPanel(new BorderLayout(8, 0));
		topo.add(new JLabel("Filtrar:"), BorderLayout.WEST);
		topo.add(filtro, BorderLayout.CENTER);
		tab.add(topo, BorderLayout.NORTH);

		renderizarIconesSistema("");
		filtro.getDocument().addDocumentListener(new DocumentListener() {
			@Override public void insertUpdate(DocumentEvent e) { renderizarIconesSistema(filtro.getText()); }
			@Override public void removeUpdate(DocumentEvent e) { renderizarIconesSistema(filtro.getText()); }
			@Override public void changedUpdate(DocumentEvent e) { renderizarIconesSistema(filtro.getText()); }
		});

		JScrollPane scroll = new JScrollPane(systemGrid);
		scroll.setPreferredSize(new Dimension(900, 520));
		scroll.setBorder(BorderFactory.createEmptyBorder());
		scroll.getVerticalScrollBar().setUnitIncrement(16);
		tab.add(scroll, BorderLayout.CENTER);
		return tab;
	}

	private void renderizarIconesSistema(String filtro) {
		systemGrid.removeAll();
		String termo = filtro == null ? "" : filtro.trim().toLowerCase(Locale.ROOT);
		int mostrados = 0;
		for (SystemIcon entry : systemIcons) {
			if (!termo.isEmpty() && !entry.key().toLowerCase(Locale.ROOT).contains(termo)) {
				continue;
			}
			systemGrid.add(criarTile(entry.icon(), entry.key()));
			mostrados++;
		}
		if (mostrados == 0) {
			systemGrid.setLayout(new BorderLayout());
			systemGrid.add(new JLabel("Nenhum ícone corresponde ao filtro.", SwingConstants.CENTER),
					BorderLayout.CENTER);
		} else {
			systemGrid.setLayout(new GridLayout(0, 6, 8, 8));
		}
		systemGrid.revalidate();
		systemGrid.repaint();
	}

	private JPanel criarAbaPlugin() {
		JPanel tab = new JPanel(new BorderLayout(0, 8));
		tab.setBorder(BorderFactory.createEmptyBorder(8, 8, 8, 8));

		if (catalog.themes().isEmpty()) {
			JPanel vazio = new JPanel();
			vazio.setLayout(new BoxLayout(vazio, BoxLayout.Y_AXIS));
			vazio.add(ShowcaseUi.sectionTitle("icons-plugin não encontrado"));
			vazio.add(ShowcaseUi.html("Instale o plugin icons-plugin (versão >= 1.0.0) como dependência para "
					+ "disponibilizar os temas Lucide, Tabler e Bootstrap Icons nas variantes dark e light.", 620));
			vazio.add(ShowcaseUi.code("plugin.dependencies=icons-plugin@>=1.0.0"));
			tab.add(vazio, BorderLayout.NORTH);
			return tab;
		}

		JTextField filtro = new JTextField();
		filtro.setToolTipText("Filtrar por nome do ícone ou tema");
		JPanel topo = new JPanel(new BorderLayout(8, 0));
		topo.add(new JLabel("Filtrar:"), BorderLayout.WEST);
		topo.add(filtro, BorderLayout.CENTER);
		tab.add(topo, BorderLayout.NORTH);

		renderizarIconesPlugin("");
		filtro.getDocument().addDocumentListener(new DocumentListener() {
			@Override public void insertUpdate(DocumentEvent e) { renderizarIconesPlugin(filtro.getText()); }
			@Override public void removeUpdate(DocumentEvent e) { renderizarIconesPlugin(filtro.getText()); }
			@Override public void changedUpdate(DocumentEvent e) { renderizarIconesPlugin(filtro.getText()); }
		});

		JScrollPane scroll = new JScrollPane(pluginContent);
		scroll.setPreferredSize(new Dimension(900, 520));
		scroll.setBorder(BorderFactory.createEmptyBorder());
		scroll.getVerticalScrollBar().setUnitIncrement(16);
		tab.add(scroll, BorderLayout.CENTER);
		return tab;
	}

	private void renderizarIconesPlugin(String filtro) {
		pluginContent.removeAll();
		pluginContent.setLayout(new BoxLayout(pluginContent, BoxLayout.Y_AXIS));
		String termo = filtro == null ? "" : filtro.trim().toLowerCase(Locale.ROOT);

		for (PluginIconCatalog.Theme theme : catalog.themes()) {
			List<PluginIconCatalog.Icon> icones = theme.icons().stream()
					.filter(icon -> termo.isEmpty()
							|| icon.id().toLowerCase(Locale.ROOT).contains(termo)
							|| theme.id().toLowerCase(Locale.ROOT).contains(termo)
							|| theme.name().toLowerCase(Locale.ROOT).contains(termo))
					.toList();
			if (icones.isEmpty()) {
				continue;
			}
			JLabel titulo = new JLabel(theme.name() + " [" + theme.id() + "] — " + icones.size()
					+ " ícones (" + theme.license() + ")");
			titulo.setBorder(BorderFactory.createEmptyBorder(12, 0, 6, 0));
			pluginContent.add(titulo);

			JPanel grid = new JPanel(new GridLayout(0, 6, 8, 8));
			for (PluginIconCatalog.Icon icon : icones) {
				Icon svg = criarSvg(icon);
				grid.add(criarTile(svg, icon.id()));
			}
			pluginContent.add(grid);
		}
		if (pluginContent.getComponentCount() == 0) {
			JLabel vazio = new JLabel("Nenhum ícone corresponde ao filtro.");
			vazio.setBorder(BorderFactory.createEmptyBorder(16, 0, 0, 0));
			pluginContent.add(vazio);
		}
		pluginContent.revalidate();
		pluginContent.repaint();
	}

	private static Icon criarSvg(PluginIconCatalog.Icon icon) {
		if (icon.url() == null) {
			return null;
		}
		try {
			FlatSVGIcon svg = new FlatSVGIcon(icon.url());
			return svg.derive(20, 20);
		} catch (RuntimeException ex) {
			return null;
		}
	}

	/**
	 * Alguns ícones do Look & Feel assumem que foram instalados em um
	 * {@code JMenuItem} e lançam exceção ao pintar em outro componente. O
	 * wrapper isola o erro para não interromper a pintura da tela.
	 */
	private static final class SafeIcon implements Icon {
		private final Icon delegate;

		private SafeIcon(Icon delegate) {
			this.delegate = delegate;
		}

		@Override
		public void paintIcon(Component c, Graphics g, int x, int y) {
			try {
				delegate.paintIcon(c, g, x, y);
			} catch (RuntimeException ignored) {
				// mantém o tile vazio quando o Look & Feel não suporta o componente
			}
		}

		@Override
		public int getIconWidth() {
			return delegate.getIconWidth();
		}

		@Override
		public int getIconHeight() {
			return delegate.getIconHeight();
		}
	}

	private static JPanel criarTile(Icon icon, String label) {
		JPanel tile = new JPanel(new BorderLayout(0, 4));
		tile.setBorder(BorderFactory.createEmptyBorder(6, 4, 6, 4));
		tile.setPreferredSize(new Dimension(150, 64));
		tile.setToolTipText(label);

		JLabel iconLabel = new JLabel(icon, SwingConstants.CENTER);
		iconLabel.setPreferredSize(new Dimension(24, 24));
		tile.add(iconLabel, BorderLayout.CENTER);

		String texto = label.length() > 24 ? label.substring(0, 21) + "..." : label;
		JLabel nameLabel = new JLabel(texto, SwingConstants.CENTER);
		nameLabel.setFont(nameLabel.getFont().deriveFont(10f));
		tile.add(nameLabel, BorderLayout.SOUTH);
		return tile;
	}
}
