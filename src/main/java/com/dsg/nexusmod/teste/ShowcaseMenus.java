package com.dsg.nexusmod.teste;

/**
 * Itens de menu registrados pelo plugin. O texto também é usado pelo host para
 * gerar o id do item (espaços substituídos por {@code _}), por isso
 * {@link #eventMenuId(String)} mantém os eventos de badge/visibilidade
 * alinhados ao menu criado.
 */
public final class ShowcaseMenus {

	public static final String GROUP = "Teste";

	public static final String HOME = "Showcase";
	public static final String NOTIFICACOES = "Notificações";
	public static final String PROGRESSO = "Progresso";
	public static final String MENUS = "Menus e badges";
	public static final String PAINEIS = "Painéis e rodapé";
	public static final String CORES = "Paleta de cores";
	public static final String ICONES = "Ícones";
	public static final String CONFIGURACOES = "Tema e configurações";
	public static final String OAUTH = "OAuth";

	private ShowcaseMenus() {
	}

	/**
	 * Converte o texto do item de menu para o identificador usado por
	 * {@code ControllerRoot.menuEvent(menu, evento, valor)}.
	 */
	public static String eventMenuId(String menuText) {
		return menuText.trim().replaceAll(" ", "_");
	}
}
