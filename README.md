# plugin-teste

Plugin **Teste** (`teste-plugin`) do NexusMod — tela de testes/notificações,
exemplo de UI extensível (rodapé e painéis laterais `DOCKED`/`OVERLAY`), contribuição de
tema/settings e catálogo de ícones do plugin `plugin-icons`,
publicado de forma independente via **GitHub Pages**.

- Repositório: https://github.com/girotodenis/plugin-teste
- Página do plugin (GitHub Pages): https://girotodenis.github.io/plugin-teste/
- JAR publicado: `https://girotodenis.github.io/plugin-teste/releases/teste-plugin-<versao>.jar`

## Dependências

O descritor declara a dependência obrigatória do plugin de ícones:

```properties
plugin.dependencies=icons-plugin@>=1.0.0
```

Com isso o PF4J inicia `icons-plugin` antes deste plugin e delega a busca de
recursos (`/icons/catalog.properties` e os SVGs em `/icons/<conjunto>/<modo>/`)
para o classloader da dependência. Na tela **Tela de Teste**, a seção
**Ícones do plugin-icons** lista todos os temas e ícones fornecidos por ele
(Lucide, Tabler e Bootstrap Icons nas variantes dark e light).

Ao instalar pelo catálogo do NexusMod, `icons-plugin` é baixado e instalado
automaticamente; para instalação manual, copie
`icons-plugin-<versao>.jar` para a mesma pasta `plugins/` antes do
`teste-plugin`.

## Exemplo de UI de plugins (versão 1.1.4)

O plugin demonstra os pontos de extensão de UI da base:

- **Tela central:** menu **Teste → Exemplo de Painéis** (`ItemMenu` +
  `ControllerContent`) com botões para abrir/alternar/recolher/fechar os painéis
  e comparar com o caminho tradicional (**Teste → Tela de Teste**).
- **Rodapé:** ícone com ação direta que alterna o painel `DOCKED` (com realce
  `active()`) e ícone com menu (abrir/fechar `DOCKED`/`OVERLAY`, recolher,
  expandir, configurações globais).
- **Painéis laterais:** `Exemplo Docked` (`SidePanelMode.DOCKED`, colapsável,
  largura redimensionável) e `Exemplo Overlay` (`SidePanelMode.OVERLAY`,
  colapsável, flutua sem redimensionar o conteúdo central).

O estado do painel é atualizado no ciclo de vida
`OnInit`/`OnChange`/`OnHide`/`OnDispose`; a base persiste aberto, recolhido,
largura e painel ativo por painel e remove rodapé/painéis ao desinstalar ou
atualizar o plugin.

## Requisitos

- **Java 25+**
- **Maven 3.9+**
- Acesso à API base do NexusMod (`pf4j-common` versão `0.0.1`) no repositório
  Maven local. Na primeira vez (ou após mudanças na base):

```bash
git clone https://github.com/girotodenis/NexusMod.git
cd NexusMod
mvn -B -pl pf4j-common,ui-core -am install -DskipTests
```

## Compilar localmente

```bash
mvn -B -DskipTests package
```

O JAR é gerado em `target/plugin-teste-<versao>.jar`.

A versão tem uma única fonte de verdade: `<version>` no `pom.xml`. O Maven faz
o filtering de `src/main/resources/plugin.properties`, substituindo
`plugin.version=${project.version}` pela versão do POM dentro de
`target/classes/plugin.properties` e do JAR gerado.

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
   <version>1.1.4</version>
   ```

   Use SemVer (`MAJOR.MINOR.PATCH`). A tag deve ser exatamente `v` + essa
   versão. Não edite `plugin.version` no `plugin.properties` (ele usa
   `${project.version}`). Se a nova versão exigir uma versão mínima do
   NexusMod, ajuste `plugin.minAppVersion` em `plugin.properties`.

2. **Faça commit e push** da alteração na branch `main`:

   ```bash
   git add pom.xml src/main/resources/plugin.properties
   git commit -m "Bump plugin version to 1.1.4"
   git push origin main
   ```

3. **Crie e envie a tag** correspondente. Prefira tag anotada para que a
   mensagem seja publicada em `<notes>` no `plugin.xml`:

   ```bash
   git tag -a v1.1.4 -m "Descrição da mudança."
   git push origin v1.1.4
   ```

4. O workflow irá automaticamente:
   - instalar `pf4j-common` da base `girotodenis/NexusMod`;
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
   https://girotodenis.github.io/plugin-teste/releases/teste-plugin-1.1.4.jar
   ```

> Cada versão é imutável: não reutilize nem sobrescreva uma tag/JAR já
> publicado. Para corrigir algo, publique uma nova versão.

## Gerar o site localmente (opcional)

```bash
mvn -B -DskipTests package
python3 scripts/gerar-site.py \
  --jar target/plugin-teste-1.1.4.jar \
  --properties target/classes/plugin.properties \
  --version 1.1.4 \
  --notes "Descrição da mudança." \
  --output site
```

O diretório `site/` é ignorado pelo Git. Em cada deploy o GitHub Pages
publica o site gerado para a tag atual (o JAR fica em
`releases/teste-plugin-<versao>.jar`); o rollback para versões anteriores no
NexusMod usa o backup local do app.

## Catálogo XML

O catálogo central do NexusMod guarda apenas os dados de descoberta do
plugin (`id`, nome, descrição e URL). Os metadados da versão publicada ficam
no `plugin.xml` do próprio repositório do plugin, gerado pelo workflow:

```xml
<plugin id="teste-plugin">
  <name>Teste</name>
  <description>Tela teste com icones padrões do sistema e do plugin-icons</description>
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
  --description "Tela teste com icones padrões do sistema e do plugin-icons" \
  --url https://girotodenis.github.io/plugin-teste/
```

A URL do catálogo XML fica configurável em **Configurações → Plugins** no
NexusMod.

## Estrutura do repositório

```text
plugin-teste/
├── .github/workflows/publicar-pages.yml   # build + deploy no GitHub Pages
├── scripts/gerar-site.py                  # gera site/, plugin.xml e SHA256SUMS.txt
├── src/main/java/...                      # código do plugin (PF4J) e catálogo de ícones
├── src/main/resources/plugin.properties   # descritor (inclui homepage, minAppVersion e dependência)
├── pom.xml                                # build standalone (Java 25)
└── README.md
```
