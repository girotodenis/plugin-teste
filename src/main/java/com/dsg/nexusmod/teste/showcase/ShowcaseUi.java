package com.dsg.nexusmod.teste.showcase;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Font;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;

import javax.swing.BorderFactory;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.UIManager;

/**
 * Componentes visuais reutilizados pelas telas do showcase.
 */
public final class ShowcaseUi {

	private ShowcaseUi() {
	}

	public static void configurePage(JPanel page, String title, String description, Runnable onBack) {
		page.setLayout(new BorderLayout(0, 12));
		page.setBorder(BorderFactory.createEmptyBorder(16, 16, 16, 16));

		JPanel header = new JPanel(new BorderLayout(12, 0));
		header.setOpaque(false);

		JPanel titles = new JPanel();
		titles.setOpaque(false);
		titles.setLayout(new BoxLayout(titles, BoxLayout.Y_AXIS));
		JLabel titleLabel = new JLabel(title);
		titleLabel.setFont(titleLabel.getFont().deriveFont(Font.BOLD, 20f));
		titleLabel.setAlignmentX(Component.LEFT_ALIGNMENT);
		titles.add(titleLabel);
		if (description != null && !description.isBlank()) {
			JLabel descLabel = html(description, 700);
			Color muted = UIManager.getColor("Label.disabledForeground");
			descLabel.setForeground(muted != null ? muted : Color.GRAY);
			descLabel.setBorder(BorderFactory.createEmptyBorder(6, 0, 0, 0));
			descLabel.setAlignmentX(Component.LEFT_ALIGNMENT);
			titles.add(descLabel);
		}
		header.add(titles, BorderLayout.CENTER);

		if (onBack != null) {
			JButton back = button("Voltar ao Showcase", onBack);
			JPanel nav = new JPanel(new BorderLayout());
			nav.setOpaque(false);
			nav.add(back, BorderLayout.NORTH);
			header.add(nav, BorderLayout.EAST);
		}

		page.add(header, BorderLayout.NORTH);
	}

	public static JLabel html(String text, int width) {
		return new JLabel("<html><div style='width:" + width + "'>" + text + "</div></html>");
	}

	public static JPanel verticalContent() {
		return new JPanel(new GridBagLayout());
	}

	public static void addRow(JPanel content, Component component) {
		addRow(content, component, 0);
	}

	public static void addRow(JPanel content, Component component, int topGap) {
		GridBagConstraints gbc = new GridBagConstraints();
		gbc.gridx = 0;
		gbc.gridy = content.getComponentCount();
		gbc.weightx = 1;
		gbc.fill = GridBagConstraints.HORIZONTAL;
		gbc.anchor = GridBagConstraints.NORTHWEST;
		gbc.insets = new Insets(topGap, 0, 6, 0);
		content.add(component, gbc);
	}

	public static void finishVertical(JPanel content) {
		GridBagConstraints gbc = new GridBagConstraints();
		gbc.gridx = 0;
		gbc.gridy = content.getComponentCount();
		gbc.weighty = 1;
		gbc.fill = GridBagConstraints.BOTH;
		content.add(new JPanel(), gbc);
	}

	public static JLabel sectionTitle(String text) {
		JLabel label = new JLabel(text);
		label.setFont(label.getFont().deriveFont(Font.BOLD, 14f));
		label.setAlignmentX(Component.LEFT_ALIGNMENT);
		return label;
	}

	public static JLabel code(String text) {
		JLabel label = new JLabel(text);
		label.setFont(new Font(Font.MONOSPACED, Font.PLAIN, 11));
		Color muted = UIManager.getColor("Label.disabledForeground");
		label.setForeground(muted != null ? muted : Color.GRAY);
		label.setAlignmentX(Component.LEFT_ALIGNMENT);
		return label;
	}

	public static JButton button(String text, Runnable action) {
		JButton button = new JButton(text);
		button.addActionListener(e -> action.run());
		return button;
	}

	public static JPanel card(String title, String description, String api, Runnable action) {
		JPanel card = new JPanel(new BorderLayout(0, 8));
		card.setBorder(BorderFactory.createCompoundBorder(
				BorderFactory.createLineBorder(borderColor(), 1, true),
				BorderFactory.createEmptyBorder(12, 12, 12, 12)));

		JPanel texts = new JPanel();
		texts.setOpaque(false);
		texts.setLayout(new BoxLayout(texts, BoxLayout.Y_AXIS));

		JLabel titleLabel = new JLabel(title);
		titleLabel.setFont(titleLabel.getFont().deriveFont(Font.BOLD, 15f));
		titleLabel.setAlignmentX(Component.LEFT_ALIGNMENT);
		texts.add(titleLabel);

		JLabel descLabel = html(description, 280);
		descLabel.setBorder(BorderFactory.createEmptyBorder(4, 0, 6, 0));
		descLabel.setAlignmentX(Component.LEFT_ALIGNMENT);
		texts.add(descLabel);

		JLabel apiLabel = code(api);
		texts.add(apiLabel);
		card.add(texts, BorderLayout.CENTER);

		JButton open = button("Abrir", action);
		open.setMargin(new Insets(4, 12, 4, 12));
		JPanel actions = new JPanel(new BorderLayout());
		actions.setOpaque(false);
		actions.add(open, BorderLayout.WEST);
		card.add(actions, BorderLayout.SOUTH);
		return card;
	}

	private static Color borderColor() {
		Color base = UIManager.getColor("Component.borderColor");
		if (base != null) {
			return base;
		}
		Color panel = UIManager.getColor("Panel.background");
		return panel != null ? panel.darker() : Color.GRAY;
	}
}
