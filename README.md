# plugin-teste

Plugin **Teste** (`teste-plugin`) do NexusMod, organizado como **showcase** de
referência para autores de plugins. Cada item do menu **Teste** demonstra um
ponto de extensão da base com código funcional, tela própria e documentação
para reutilizar.

- Repositório: https://github.com/girotodenis/plugin-teste
- Página do plugin (GitHub Pages): https://girotodenis.github.io/plugin-teste/
- JAR publicado: `https://girotodenis.github.io/plugin-teste/releases/teste-plugin-<versao>.jar`

![Tela inicial do showcase em Teste → Showcase](docs/images/showcase-home.png)

## Dependências

O descritor declara a dependência obrigatória do plugin de ícones:

```properties
plugin.dependencies=icons-plugin@>=1.0.0
```

Com isso o PF4J inicia `icons-plugin` antes deste plugin e delega a busca de
recursos (`/icons/catalog.properties` e os SVGs em `/icons/<conjunto>/<modo>/`)
para o classloader da dependência. O menu **Teste → Ícones** lista os temas e
ícones fornecidos por ele (Lucide, Tabler e Bootstrap Icons nas variantes dark e
light).

Ao instalar pelo catálogo do NexusMod, `icons-plugin` é baixado e instalado
automaticamente; para instalação manual, copie
`icons-plugin-<versao>.jar` para a mesma pasta `plugins/` antes do
`teste-plugin`.

## Menu do showcase

Os itens são registrados por `TesteActivator.ItemMenuImpl` no grupo **Teste**:

| Ordem | Item | O que demonstra | API principal | Código |
| --- | --- | --- | --- | --- |
| 1 | Showcase | Visão geral com cartões que navegam para cada exemplo | `ControllerRoot.showContent` | `showcase/ShowcaseHomeController.java` |
| 2 | Notificações | Os cinco tipos de `TaskNotificationType` e mensagem longa | `ControllerRoot.addNotification` | `showcase/notificacoes/NotificacoesController.java` |
| 3 | Progresso | `SwingWorker` publicando progresso no rodapé e cancelamento em `OnHide` | `Progress`, `fireEvent` | `showcase/progresso/ProgressoController.java`, `TarefaProgresso.java` |
| 4 | Menus e badges | Badge e visibilidade do item via eventos; navegação programática | `ControllerRoot.menuEvent` | `showcase/menus/MenusController.java` |
| 5 | Painéis e rodapé | Painéis laterais `DOCKED`/`OVERLAY`, `FooterAction` direto e com menu | `SidePanelContributor`, `FooterAction` | `paineis/` |
| 6 | Paleta de cores | Tela central própria com amostras, cópia HEX/RGB e notificação | `Toolkit.getDefaultToolkit().getSystemClipboard()` | `showcase/cores/CoresController.java`, `PaletaCores.java` |
| 7 | Ícones | Ícones do `UIManager` e catálogo do `icons-plugin`, com filtro | `UIManager.getIcon`, `FlatSVGIcon` | `showcase/icones/IconesController.java`, `PluginIconCatalog.java` |
| 8 | Tema e configurações | `ThemeContributor`, `SettingsContributor` e chave persistida | `ThemeContributor`, `SettingsService` | `showcase/config/ConfiguracaoController.java` |
| 9 | OAuth | Consome a sessão do `plugin-oauth` via RPC com `JsonObject`, sem depender do plugin provedor | `PluginRpcClient`, `PluginNotification`, `PluginCapabilityChanged` | `oauth/OAuthExemploController.java` |

Os itens também estão disponíveis em **Contribuições do plugin** no
`TesteActivator`:

- `ItemMenuImpl` — registra as telas centrais do grupo **Teste**;
- `ThemeContributorImpl` — contribui o tema **Mac Light (contribuído)**
  (`mac-light-contribuido`, `FlatMacLightLaf`);
- `SettingsContributorImpl` — contribui a seção **Plugin Teste** nas
  Configurações globais, com a chave `teste-plugin / show_tip`;
- `OsgiPluginImpl` — expõe o `CoreResourses` para o `SettingsService`.

## Exemplos em imagens

| Notificações | Progresso em segundo plano |
| --- | --- |
| ![Notificações](docs/images/notificacoes.png) | ![Progresso](docs/images/progresso.png) |

| Menus e badges | Painéis laterais e rodapé |
| --- | --- |
| ![Menus e badges](docs/images/menus-badges.png) | ![Painéis e rodapé](docs/images/paineis-rodape.png) |

| Paleta de cores | Ícones |
| --- | --- |
| ![Paleta de cores](docs/images/paleta-cores.png) | ![Ícones](docs/images/icones.png) |

| Tema e configurações | |
| --- | --- |
| ![Tema e configurações](docs/images/tema-configuracoes.png) | |

> As imagens são geradas dos componentes Swing reais em modo headless por
> [`scripts/gerar-capturas.sh`](scripts/gerar-capturas.sh). Para incluir os
> ícones do `icons-plugin` na captura, compile o plugin vizinho em
> `../plugin-icons` (o script inclui o JAR referenciado em
> `../plugin-icons/target` automaticamente).

## Como usar como referência para um plugin novo

### 1. Tela central: `ItemMenu` + `ControllerContent`

O host associa o item ao plugin automaticamente ao registrar o menu e exibe o
`JPanel` retornado por `getPanel()` na área central:

```java
@Extension
public class MeuMenu implements ItemMenu {
    @Override
    public void addItemMenu(ControllerRoot root, Plugin plugin) {
        root.addMenuItem(MenuItem.builder()
                .text("Meu exemplo")
                .group("Meu plugin")
                .order(10)
                .controller(MeuController::new)
                .build());
    }
}
```

A navegação entre telas é feita por `root.showContent(controller)`. O
`ShowcaseHomeController` usa esse recurso para abrir cada exemplo; as telas
filhas têm o botão **Voltar ao Showcase**, implementado em
`ShowcaseControllerSupport`. Use `() -> new MeuController()` para não manter
estado desnecessário entre navegações.

### 2. Ciclo de vida e threading

- `OnInit(root)` — primeira exibição; guarde o `ControllerRoot`.
- `OnChange(root)` — toda exibição (inclusive ao reabrir a tela).
- `OnHide()` — a tela deixou de estar visível; cancele tarefas e timers.
- `OnDispose()` — descarte definitivo (plugin desativado/removido).

`ProgressoController` demonstra o padrão: `TarefaProgresso` estende
`SwingWorker`, publica `Progress` via `root.fireEvent(...)` para atualizar a
barra do rodapé e cancela a execução em `OnHide`. Nunca bloqueie a EDT.

### 3. Notificações

```java
root.addNotification(mensagem, TaskNotificationType.INFO);
```

`NotificacoesController` permite editar a mensagem e disparar `SUCCESS`,
`INFO`, `QUESTION`, `WARN`, `ERROR` e uma mensagem longa para validar quebra de
linha.

### 4. Eventos de menu (`badgeNumber` e `visible`)

O item de menu é identificado pelo texto com espaços trocados por `_`. O helper
`ShowcaseMenus.eventMenuId(texto)` gera o mesmo identificador do host:

```java
root.menuEvent("Menus_e_badges", "badgeNumber", 1);
root.menuEvent("Menus_e_badges", "visible", false);
```

`MenusController` incrementa/limpa o badge e oculta/exibe o próprio item; como
a tela continua aberta, o botão **Mostrar item de menu** restaura o item.

### 5. Painéis laterais e rodapé

O diretório `paineis/` traz a implementação completa dos pontos de extensão de
UI documentados no guia
[`docs/extensoes-ui-plugins.md`](https://github.com/girotodenis/NexusMod/blob/main/docs/extensoes-ui-plugins.md)
do repositório da base:

- `ExemploPainelDockedContributor` — `SidePanelContributor` no modo `DOCKED`
  (redimensionável e colapsável);
- `ExemploPainelOverlayContributor` — `SidePanelContributor` no modo `OVERLAY`
  (flutua sobre o conteúdo central);
- `ExemploFooterDockedAction` — `FooterAction` com ação direta e realce via
  `active()`;
- `ExemploFooterMenuAction` — `FooterAction` com menu dinâmico, itens
  desabilitados e separador;
- `ExemploPainelController` — conteúdo dos painéis, com o ciclo de vida
  `OnInit`/`OnChange`/`OnHide`/`OnDispose` e atualização do rodapé via
  `refreshFooterActions()`;
- `ExemploCentralController` — tela central que comanda os painéis e compara
  com o caminho tradicional.

### 6. Tema e configurações

`ThemeContributorImpl` devolve `FlatMacLightLaf.class`; a base o exibe em
**Configurações globais → Aparência**. `SettingsContributorImpl` registra a
seção **Plugin Teste**. A persistência usa `TesteSettings`:

```java
TesteSettings.setShowTip(settingsService, true);
boolean ativo = TesteSettings.isShowTip(settingsService); // namespace teste-plugin / show_tip
```

`ConfiguracaoController` mostra o tema contribuído, alterna a chave persistida
e abre as configurações globais com `root.fireEvent("app.openSettings", true)`.

### 7. Ícones do sistema e do `icons-plugin`

`IconesController` tem duas abas com filtro:

- **Sistema** — chaves do `UIManager.getIcon(key)`/`getIcon` do Look & Feel
  atual. Alguns ícones do Metal/FlatLaf assumem `JMenuItem` ao pintar; o
  `SafeIcon` isola falhas de pintura para não derrubar a tela.
- **icons-plugin** — lê `/icons/catalog.properties` via
  `PluginIconCatalog.load()` e renderiza os SVGs com `FlatSVGIcon`. Sem a
  dependência instalada, a aba explica como instalar o `icons-plugin`.

### 8. Paleta de cores

`PaletaCores` gera 101 tons por cor base (50 mais escuros, a cor base e 50 mais
claros) e converte para HEX/RGB. `CoresController` exibe as amostras em grade,
copia o valor ao clicar e confirma com notificação de sucesso (ou aviso se a
área de transferência não estiver disponível).

### 9. OAuth via RPC (`JsonObject`)

A tela **Teste → OAuth** (`com.dsg.nexusmod.teste.oauth`) consome a sessão do
plugin `plugin-oauth` **apenas por RPC sobre o `EventBus`**, usando
`PluginRpcClient`, `PluginRpcRequest/Response`, `PluginNotification` e
`PluginCapabilityChanged` com payloads `JsonObject`. Não há dependência do JAR
do `plugin-oauth` no `pom.xml` nem em `plugin.dependencies`, e nenhuma classe
do provedor é importada:

- `OAuthProtocol` replica localmente o contrato público (`oauth.session`,
  provider `keycloak`, actions `state`, `accessToken`, `forceRefresh`, `login`,
  `logout`, tópico `oauth.state.changed` e códigos de erro);
- `TokenInfo.from(JsonObject)` e `StateInfo.from(JsonObject)` mapeiam os
  payloads recebidos para DTOs próprios do plugin-teste;
- `OAuthExemploController` detecta a disponibilidade com uma chamada `state`
  de timeout curto ao abrir (complementada por `onCapabilityChanged`), exibe
  estado, usuário, tipo/expiração do token e o token **mascarado**, e oferece
  os botões **Entrar** (timeout amplo para o login no navegador), **Sair**,
  **Obter token** e **Forçar refresh (simular 401)**. As chamadas são
  assíncronas e os callbacks atualizam a UI via `SwingUtilities.invokeLater`;
- erros (`success=false`) mostram `errorCode`/`errorMessage` em uma label
  curta; nenhum token completo é exibido ou registrado em log.

Como testar:

- **Sem o `plugin-oauth` instalado**: abra **Teste → OAuth**. Após o timeout
  curto da detecção inicial a tela mostra **“Plugin OAuth não instalado”**,
  abre normalmente e mantém os botões desabilitados.
- **Com o `plugin-oauth` instalado e configurado** (ver README do plugin
  provedor): a mensagem muda para **“Plugin OAuth disponível (keycloak)”**, os
  botões são habilitados e o estado atual é exibido. Use **Entrar** para
  autenticar no navegador, **Obter token** para ver o token mascarado,
  **Forçar refresh (simular 401)** para renovar e **Sair** para encerrar a
  sessão. Notificações de `oauth.state.changed` atualizam a tela ao vivo.

## Requisitos

- **Java 25+**
- **Maven 3.9+**
- Acesso à API base do NexusMod (`nexusmod-api` versão `1.0.0`) no repositório
  Maven local. Na primeira vez (ou após mudanças na base):

```bash
git clone https://github.com/girotodenis/NexusMod.git
cd NexusMod
mvn -B -pl nexusmod-presentation,nexusmod-infrastructure -am install -DskipTests
```

## Compilar e testar localmente

```bash
mvn -B test          # testes unitários e de integração da UI (headless)
mvn -B -DskipTests package
```

O JAR é gerado em `target/plugin-teste-<versao>.jar`.

A versão tem uma única fonte de verdade: `<version>` no `pom.xml`. O Maven faz
o filtering de `src/main/resources/plugin.properties`, substituindo
`plugin.version=${project.version}` pela versão do POM dentro de
`target/classes/plugin.properties` e do JAR gerado.

Os testes cobrem o registro dos 9 itens de menu, navegação da home, envio de
notificações, ciclo de vida e cancelamento do progresso, eventos de menu,
persistência da configuração, paleta de cores, abas de ícones, painéis
`DOCKED`/`OVERLAY`, rodapé, mapeamento e fluxo RPC da tela OAuth
(com respondedor fake e sem provedor) e limpeza ao remover o plugin.

## Gerar as capturas de tela localmente

```bash
./scripts/gerar-capturas.sh              # grava em docs/images/
./scripts/gerar-capturas.sh docs/images  # diretório de saída opcional
```

O script compila os testes, monta o classpath e executa
`ShowcaseScreenshots` em modo headless, pintando o `JPanelApp` real. Se existir
um JAR em `../plugin-icons/target/plugin-icons-*.jar`, ele é incluído para os
ícones do `icons-plugin` aparecerem na aba correspondente.

## Configurar o GitHub Pages (uma vez)

1. No repositório `girotodenis/plugin-teste`, abra **Settings → Pages**.
2. Em **Build and deployment → Source**, selecione **GitHub Actions**.
3. Não é necessário escolher branch/pasta: o workflow
   [`.github/workflows/publicar-pages.yml`](.github/workflows/publicar-pages.yml)
   faz build, gera o diretório `site/` e publica via `actions/deploy-pages`.
4. O repositório precisa ser público (ou o Pages habilitado no plano
   correspondente) e o GitHub precisa permitir os escopos do workflow
   (`contents: read`, `pages: write`, `id-token: write`).

Depois do primeiro deploy, a URL fica disponível em:

```text
https://girotodenis.github.io/plugin-teste/
```

## Como publicar uma nova versão

O workflow é disparado ao enviar uma tag `v*` e publica o plugin no GitHub
Pages.

1. **Atualize a versão** no `pom.xml`:

   ```xml
   <version>1.3.2</version>
   ```

   Use SemVer (`MAJOR.MINOR.PATCH`). A tag deve ser exatamente `v` + essa
   versão. Não edite `plugin.version` no `plugin.properties` (ele usa
   `${project.version}`). Se a nova versão exigir uma versão mínima do
   NexusMod, ajuste `plugin.minAppVersion` em `plugin.properties`.

2. **Faça commit e push** da alteração na branch `main`:

   ```bash
   git add pom.xml src/main/resources/plugin.properties
   git commit -m "Bump plugin version to 1.3.2"
   git push origin main
   ```

3. **Crie e envie a tag** correspondente. Prefira tag anotada para que a
   mensagem seja publicada em `<notes>` no `plugin.xml`:

   ```bash
   git tag -a v1.3.2 -m "Showcase com menus, exemplos documentados e capturas."
   git push origin v1.3.2
   ```

4. O workflow irá automaticamente:
   - instalar os módulos base do NexusMod (`nexusmod-presentation`,
     `nexusmod-infrastructure` e dependências, incluindo `nexusmod-api`);
   - compilar o plugin e gerar `target/plugin-teste-<versao>.jar`;
   - validar que a versão gerada em `target/classes/plugin.properties` é igual
     à tag;
   - gerar `site/index.html`, `site/plugin.xml`, `site/SHA256SUMS.txt` e
     `site/releases/teste-plugin-<versao>.jar`;
   - publicar `site/` no GitHub Pages.

   O `site/plugin.xml` contém todos os metadados da versão publicada:
   `version`, `downloadUrl`, `sha256`, `sizeBytes`, `minAppVersion`, `notes`
   (mensagem da tag) e `publishedAt`.

5. Confira os arquivos publicados:

   ```text
   https://girotodenis.github.io/plugin-teste/
   https://girotodenis.github.io/plugin-teste/plugin.xml
   https://girotodenis.github.io/plugin-teste/SHA256SUMS.txt
   https://girotodenis.github.io/plugin-teste/releases/teste-plugin-1.3.2.jar
   ```

> Cada versão é imutável: não reutilize nem sobrescreva uma tag/JAR já
> publicado. Para corrigir algo, publique uma nova versão.

## Gerar o site localmente (opcional)

```bash
mvn -B -DskipTests package
python3 scripts/gerar-site.py \
  --jar target/plugin-teste-1.3.2.jar \
  --properties target/classes/plugin.properties \
  --version 1.3.2 \
  --notes "Showcase com menus, exemplos documentados e capturas." \
  --output site
```

O diretório `site/` é ignorado pelo Git. Em cada deploy o GitHub Pages publica o
site gerado para a tag atual (o JAR fica em
`releases/teste-plugin-<versao>.jar`); o rollback para versões anteriores no
NexusMod usa o backup local do app.

## Catálogo XML

O catálogo central do NexusMod guarda apenas os dados de descoberta do plugin
(`id`, nome, descrição e URL). Os metadados da versão publicada ficam no
`plugin.xml` do próprio repositório do plugin, gerado pelo workflow:

```xml
<plugin id="teste-plugin">
  <name>Teste</name>
  <description>Showcase de extensões de UI, eventos, ícones e configurações para plugins do NexusMod</description>
  <url>https://girotodenis.github.io/plugin-teste/</url>
</plugin>
```

O app consulta `https://girotodenis.github.io/plugin-teste/plugin.xml` para
obter `version`, `downloadUrl`, `sha256`, `sizeBytes`, `minAppVersion`,
`notes` e `publishedAt`. Por isso, depois que o plugin já está cadastrado no
catálogo, **publicar uma nova versão não exige alterar o catálogo central**:
basta enviar a nova tag do plugin.

A dependência `icons-plugin` continua sendo resolvida pelo catálogo central:
ao instalar o `teste-plugin`, o app lê a entrada `icons-plugin` e baixa o
`plugin.xml` do `plugin-icons` automaticamente.

Se precisar ajustar nome, descrição ou URL no catálogo central, use o script
do repositório de catálogo:

```bash
python3 scripts/atualizar-catalogo.py \
  --id teste-plugin \
  --name "Teste" \
  --description "Showcase de extensões de UI, eventos, ícones e configurações para plugins do NexusMod" \
  --url https://girotodenis.github.io/plugin-teste/
```

A URL do catálogo XML fica configurável em **Configurações → Plugins** no
NexusMod.

## Estrutura do repositório

```text
plugin-teste/
├── .github/workflows/publicar-pages.yml   # build + deploy no GitHub Pages
├── docs/images/                            # capturas de tela do showcase
├── scripts/gerar-site.py                   # gera site/, plugin.xml e SHA256SUMS.txt
├── scripts/gerar-capturas.sh               # regenera docs/images/
├── src/main/java/com/dsg/nexusmod/teste/
│   ├── TesteActivator.java                 # extensões PF4J (menus, tema, settings)
│   ├── ShowcaseMenus.java                  # textos/ids dos itens de menu
│   ├── TesteSettings.java                  # namespace e chaves persistidas
│   ├── showcase/                           # telas centrais do showcase
│   │   ├── ShowcaseUi.java                 # layout e componentes reutilizados
│   │   ├── ShowcaseHomeController.java     # visão geral com cartões
│   │   ├── notificacoes/                   # TaskNotificationType
│   │   ├── progresso/                      # SwingWorker + Progress
│   │   ├── menus/                          # menuEvent (badge/visible)
│   │   ├── cores/                          # paleta de cores
│   │   ├── icones/                         # UIManager + icons-plugin
│   │   └── config/                         # tema e configurações
│   ├── oauth/                              # consumo RPC do plugin-oauth (JsonObject)
│   │   ├── OAuthExemploController.java     # tela, detecção e ações RPC
│   │   ├── OAuthProtocol.java              # constantes locais do protocolo
│   │   ├── StateInfo.java                  # DTO de estado
│   │   └── TokenInfo.java                  # DTO de token
│   └── paineis/                            # SidePanelContributor e FooterAction
├── src/main/resources/plugin.properties    # descritor (inclui homepage, minAppVersion e dependência)
├── pom.xml                                 # build standalone (Java 25)
└── README.md
```
