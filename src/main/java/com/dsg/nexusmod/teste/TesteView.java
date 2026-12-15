package com.dsg.nexusmod.teste;

import java.awt.BorderLayout;
import java.awt.Font;
import java.awt.GridLayout;
import java.util.Enumeration;

import javax.swing.BorderFactory;
import javax.swing.BoxLayout;
import javax.swing.Icon;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.SwingConstants;
import javax.swing.UIManager;

import com.dsg.nexusmod.teste.icons.PluginIconCatalog;
import com.formdev.flatlaf.extras.FlatSVGIcon;

public class TesteView extends JPanel {
	
	public JButton button = new JButton("Teste badgeNumber");
	public JButton button2 = new JButton("Teste visible menu");
	public JButton button3 = new JButton("Teste de Cores");
	public JButton button4 = new JButton("Notificação info");
	public JButton button5 = new JButton("Notificação warn");
	public JButton button6 = new JButton("Notificação error");
	public JButton button7 = new JButton("Progress teste");
	
	public TesteView() {
		setLayout(new BorderLayout());

        JLabel titleLabel = new JLabel("Tela de teste");
        titleLabel.setFont(new Font("Arial", Font.BOLD, 16));
        add(titleLabel, BorderLayout.NORTH);

        JPanel content = new JPanel();
        content.setLayout(new BoxLayout(content, BoxLayout.Y_AXIS));
        content.add(createButtonsPanel());
        content.add(createSystemIconsSection());
        content.add(createPluginIconsSection());

        add(new JScrollPane(content), BorderLayout.CENTER);
	}

    private JPanel createButtonsPanel() {
        JPanel buttonPanel = new JPanel(new GridLayout(0, 3));
        buttonPanel.add(button);
        buttonPanel.add(button2);
        buttonPanel.add(button3);
        buttonPanel.add(button4);
        buttonPanel.add(button5);
        buttonPanel.add(button6);
        buttonPanel.add(button7);
        return buttonPanel;
    }

    private JPanel createSystemIconsSection() {
        JPanel section = new JPanel(new BorderLayout());
        section.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        section.add(sectionTitle("Ícones do sistema (UIManager)"), BorderLayout.NORTH);

        JPanel iconPanel = new JPanel(new GridLayout(0, 3));
        Enumeration<Object> keys = UIManager.getDefaults().keys();
        while (keys.hasMoreElements()) {
            Object valor = keys.nextElement();
            if (valor instanceof String key) {
                Icon icon = UIManager.getIcon(key);
                if (icon != null) {
                    JLabel iconLabel = new JLabel(key, icon, JLabel.CENTER);
                    iconLabel.setHorizontalAlignment(JLabel.CENTER);
                    iconPanel.add(iconLabel);
                }
            }
        }
        section.add(iconPanel, BorderLayout.CENTER);
        return section;
    }

    private JPanel createPluginIconsSection() {
        JPanel section = new JPanel();
        section.setLayout(new BoxLayout(section, BoxLayout.Y_AXIS));
        section.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        PluginIconCatalog catalog = PluginIconCatalog.load();
        section.add(sectionTitle("Ícones do plugin-icons (" + catalog.totalIcons()
                + " ícones em " + catalog.themes().size() + " temas)"));
        if (catalog.themes().isEmpty()) {
            section.add(new JLabel("Plugin icons-plugin não encontrado como dependência."));
            return section;
        }

        for (PluginIconCatalog.Theme theme : catalog.themes()) {
            JLabel themeTitle = new JLabel(theme.name() + " [" + theme.id() + "] — "
                    + theme.icons().size() + " ícones (" + theme.license() + ")");
            themeTitle.setBorder(BorderFactory.createEmptyBorder(12, 0, 4, 0));
            section.add(themeTitle);

            JPanel iconsPanel = new JPanel(new GridLayout(0, 4, 8, 8));
            for (PluginIconCatalog.Icon icon : theme.icons()) {
                Icon svgIcon = null;
                if (icon.url() != null) {
                    FlatSVGIcon svg = new FlatSVGIcon(icon.url());
                    svgIcon = svg.derive(20, 20);
                }
                JLabel iconLabel = new JLabel(icon.id(), svgIcon, SwingConstants.CENTER);
                iconLabel.setToolTipText(theme.id() + "/" + icon.id());
                iconsPanel.add(iconLabel);
            }
            section.add(iconsPanel);
        }
        return section;
    }

    private static JLabel sectionTitle(String text) {
        JLabel label = new JLabel(text);
        label.setFont(label.getFont().deriveFont(Font.BOLD, 14f));
        return label;
    }

}
