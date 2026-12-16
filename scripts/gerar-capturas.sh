#!/usr/bin/env bash
set -euo pipefail

# Gera as capturas de tela em docs/images/ usando os componentes Swing reais.
# Se um JAR do plugin icons-plugin existir em ../plugin-icons/target, ele é
# incluído no classpath para ilustrar também os ícones contribuídos.

cd "$(dirname "$0")/.."

mvn -B -q test-compile dependency:build-classpath \
  -Dmdep.outputFile=target/test-classpath.txt \
  -Dmdep.includeScope=test

CP="target/test-classes:target/classes:$(cat target/test-classpath.txt)"

ICONS_JAR=$(ls -1 ../plugin-icons/target/plugin-icons-*.jar 2>/dev/null | sort -V | tail -n 1 || true)
if [ -n "${ICONS_JAR:-}" ]; then
  CP="$CP:$ICONS_JAR"
  echo "Incluindo icons-plugin: $ICONS_JAR"
fi

OUTPUT="${1:-docs/images}"
java -Djava.awt.headless=true -cp "$CP" \
  com.dsg.nexusmod.teste.showcase.ShowcaseScreenshots "$OUTPUT"
