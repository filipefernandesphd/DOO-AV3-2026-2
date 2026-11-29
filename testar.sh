#!/bin/sh
set -eu

cd "$(dirname "$0")"
versao_junit=1.11.4
arquivo_junit="lib/junit-platform-console-standalone-${versao_junit}.jar"
if [ ! -f "$arquivo_junit" ]; then
    mkdir -p lib
    arquivo_temporario="${arquivo_junit}.tmp"
    trap 'rm -f "$arquivo_temporario"' EXIT HUP INT TERM
    curl -fLsS "https://repo.maven.apache.org/maven2/org/junit/platform/junit-platform-console-standalone/${versao_junit}/junit-platform-console-standalone-${versao_junit}.jar" -o "$arquivo_temporario"
    mv "$arquivo_temporario" "$arquivo_junit"
    trap - EXIT HUP INT TERM
fi
mkdir -p bin bin-testes
javac --release 17 -encoding UTF-8 -Xlint:all -Werror -d bin \
    src/App.java src/controller/*.java src/model/*.java src/view/*.java src/exceptions/*.java
javac --release 17 -encoding UTF-8 -Xlint:all -Werror -cp "bin:$arquivo_junit" -d bin-testes testes/*.java
java -jar "$arquivo_junit" execute --class-path "bin:bin-testes" --select-class TesteBiblioteca --select-class TesteBibliotecaCtrl --fail-if-no-tests
