package com.dsg.nexusmod.teste.showcase.cores;

import java.awt.Color;
import java.awt.Cursor;
import java.awt.Dimension;
import java.util.ArrayList;
import java.util.List;
import java.util.function.Consumer;

import javax.swing.BorderFactory;
import javax.swing.JPanel;

/**
 * Utilitários da paleta de cores: gera tons claros/escuros das cores base do
 * Swing e converte para HEX/RGB.
 */
public final class PaletaCores {

	private static final List<Color> CORES_BASE = List.of(
			Color.BLACK, Color.BLUE, Color.CYAN, Color.DARK_GRAY, Color.GRAY,
			Color.GREEN, Color.LIGHT_GRAY, Color.MAGENTA, Color.ORANGE, Color.PINK,
			Color.RED, Color.WHITE, Color.YELLOW);

	private PaletaCores() {
	}

	public static List<Color> gerarCoresComTons() {
		List<Color> cores = new ArrayList<>();
		for (Color base : CORES_BASE) {
			cores.addAll(gerarTons(base, 50));
		}
		return cores;
	}

	public static List<Color> gerarTons(Color base, int numTons) {
		List<Color> tons = new ArrayList<>();
		int paso = 255 / numTons;
		for (int i = numTons; i >= 1; i--) {
			tons.add(new Color(
					Math.max(base.getRed() - i * paso, 0),
					Math.max(base.getGreen() - i * paso, 0),
					Math.max(base.getBlue() - i * paso, 0)));
		}
		tons.add(base);
		for (int i = 1; i <= numTons; i++) {
			tons.add(new Color(
					Math.min(base.getRed() + i * paso, 255),
					Math.min(base.getGreen() + i * paso, 255),
					Math.min(base.getBlue() + i * paso, 255)));
		}
		return tons;
	}

	public static JPanel criarAmostra(Color color, Consumer<Color> onPick) {
		JPanel amostra = new JPanel();
		amostra.setBackground(color);
		amostra.setPreferredSize(new Dimension(30, 30));
		amostra.setBorder(BorderFactory.createLineBorder(color.darker(), 1));
		amostra.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
		amostra.setToolTipText(paraHex(color) + " | RGB: " + paraRgb(color));
		amostra.addMouseListener(new java.awt.event.MouseAdapter() {
			@Override
			public void mouseClicked(java.awt.event.MouseEvent e) {
				if (onPick != null) {
					onPick.accept(color);
				}
			}
		});
		return amostra;
	}

	public static String paraHex(Color color) {
		return String.format("#%02X%02X%02X", color.getRed(), color.getGreen(), color.getBlue());
	}

	public static String paraRgb(Color color) {
		return String.format("%d, %d, %d", color.getRed(), color.getGreen(), color.getBlue());
	}
}
