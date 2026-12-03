#!/bin/sh
set -eu

cd "$(dirname "$0")"
case "$#:${1-}" in
    0:|1:[1234]) ;;
    *) printf 'Uso: sh testar.sh [1|2|3|4]\n' >&2; exit 2 ;;
esac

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

temporario=$(mktemp -d)
trap 'rm -rf "$temporario"' EXIT
trap 'exit 1' HUP INT TERM

executar_junit() {
    classes=$1
    shift
    java -jar "$arquivo_junit" execute --class-path "$classes" --fail-if-no-tests \
        --disable-banner --disable-ansi-colors "$@"
}

testar_questao() {
    numero=$1
    shift
    destino="$temporario/q$numero"
    printf '\n=== Questão %s ===\n' "$numero"
    if ! javac --release 17 -encoding UTF-8 -sourcepath '' -cp "$arquivo_junit" -d "$destino" \
            "$@" testes/FonteJava.java "testes/TesteQuestao$numero.java"; then
        resultado='FALHOU (compilação)'
    elif executar_junit "$destino" --details=summary --select-class "TesteQuestao$numero"; then
        resultado='PASSOU'
    else
        resultado='FALHOU (testes)'
    fi
    printf 'Questão %s — %s\n' "$numero" "$resultado"
    [ "$resultado" = PASSOU ]
}

testar_por_numero() {
    case "$1" in
        1) testar_questao 1 src/model/IPoliticaEmprestimo.java src/model/Usuario.java \
                src/model/Validacao.java src/model/Aluno.java ;;
        2) testar_questao 2 src/model/IPoliticaEmprestimo.java src/model/Usuario.java \
                src/model/Validacao.java src/model/Professor.java ;;
        3) testar_questao 3 src/exceptions/ExcecaoCadastro.java ;;
        4)
            # A biblioteca precisa do contrato da exceção mesmo que a questão 3 tenha falhado.
            referencia="$temporario/ExcecaoCadastro.java"
            cp testes/apoio/ExcecaoCadastro.java.fixture "$referencia" || return 1
            testar_questao 4 "$referencia" src/exceptions/ExcecaoEmprestimo.java src/model/Biblioteca.java \
                src/model/IPoliticaEmprestimo.java src/model/Usuario.java src/model/Validacao.java \
                src/model/Tae.java src/model/Livro.java src/model/Emprestimo.java ;;
    esac
}

if [ "$#" -eq 1 ]; then
    testar_por_numero "$1"
    exit
fi

falhas=0
for questao in 1 2 3 4; do
    testar_por_numero "$questao" || falhas=$((falhas + 1))
done
if [ "$falhas" -ne 0 ]; then
    printf '\nQuestões aprovadas: %s de 4.\n' "$((4 - falhas))"
    exit 1
fi

printf '\n=== Testes gerais (23 testes) ===\n'
javac --release 17 -encoding UTF-8 -Xlint:all -Werror -d "$temporario/bin" \
    src/App.java src/controller/*.java src/model/*.java src/view/*.java src/exceptions/*.java
javac --release 17 -encoding UTF-8 -Xlint:all -Werror -cp "$temporario/bin:$arquivo_junit" -d "$temporario/bin-testes" \
    testes/Verificacao.java testes/TesteBiblioteca.java testes/TesteBibliotecaCtrl.java
executar_junit "$temporario/bin:$temporario/bin-testes" --select-class TesteBiblioteca --select-class TesteBibliotecaCtrl
