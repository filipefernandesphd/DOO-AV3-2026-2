import org.junit.jupiter.api.Test;
import controller.BibliotecaCtrl;
import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import java.math.BigDecimal;
import java.nio.charset.StandardCharsets;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import model.Aluno;
import model.Biblioteca;
import model.Livro;
import model.Professor;
import model.Tae;
import view.TerminalView;

/** Testes da interação entre controlador, visão e modelo por entradas de terminal em memória. */
public final class TesteBibliotecaCtrl {
    private static String executar(Biblioteca biblioteca, String comandos) {
        ByteArrayInputStream entrada = new ByteArrayInputStream(comandos.getBytes(StandardCharsets.UTF_8));
        ByteArrayOutputStream resultado = new ByteArrayOutputStream();
        try (PrintStream saida = new PrintStream(resultado, true, StandardCharsets.UTF_8)) {
            new BibliotecaCtrl(biblioteca, new TerminalView(entrada, saida)).executar();
        }
        return resultado.toString(StandardCharsets.UTF_8).replace('\u00a0', ' ').replace('\u202f', ' ');
    }

    @Test
    void testarFluxoCompleto() {
        Biblioteca biblioteca = new Biblioteca();
        LocalDate antes = LocalDate.now();
        String resultado = executar(biblioteca, """
                1
                1
                A1
                Ana
                ana@instituicao.br
                2026001
                2
                L1
                Orientação a objetos
                Autora
                3
                4
                5
                A1
                L1
                7
                4
                6
                L1
                7
                4
                0
                """);
        Verificacao.contem(resultado, "===== SISTEMA DE BIBLIOTECA =====");
        Verificacao.contem(resultado, "Usuário cadastrado com sucesso.");
        Verificacao.contem(resultado, "Livro cadastrado com sucesso.");
        Verificacao.contem(resultado, "Aluno | A1 | Ana | ana@instituicao.br | Matrícula: 2026001");
        Verificacao.contem(resultado, "L1 | Orientação a objetos | Autora | Disponível");
        Verificacao.contem(resultado, "L1 | Orientação a objetos | Autora | Emprestado");
        Verificacao.contem(resultado, "Empréstimo 1 realizado. Devolução prevista:");
        Verificacao.contem(resultado, "Empréstimo 1 | Usuário: A1 - Ana | Livro: L1 - Orientação a objetos");
        DateTimeFormatter formato = DateTimeFormatter.ofPattern("dd/MM/yyyy");
        Verificacao.exigir(resultado.contains("Devolução prevista: " + antes.plusDays(7).format(formato))
                || resultado.contains("Devolução prevista: " + LocalDate.now().plusDays(7).format(formato)),
                "O menu deve apresentar a data prevista de devolução.");
        Verificacao.contem(resultado, "Devolução realizada. Multa do livro: R$ 0,00");
        Verificacao.contem(resultado, "Nenhum empréstimo ativo.");
        Verificacao.contem(resultado, "Sistema encerrado.");
        Verificacao.igual(1, biblioteca.listarUsuarios().size());
        Verificacao.igual(1, biblioteca.listarLivros().size());
        Verificacao.igual(0, biblioteca.listarEmprestimosAtivos().size());
        Verificacao.exigir(biblioteca.estaDisponivel("L1"), "O fluxo completo deve liberar o livro.");
    }

    @Test
    void testarCategorias() {
        Biblioteca biblioteca = new Biblioteca();
        String resultado = executar(biblioteca, """
                1
                1
                A1
                Ana
                ana@instituicao.br
                001
                1
                2
                P1
                Beatriz
                beatriz@instituicao.br
                123
                1
                3
                T1
                Caio
                caio@instituicao.br
                456
                3
                0
                """);
        Verificacao.igual(3, biblioteca.listarUsuarios().size());
        Verificacao.exigir(biblioteca.listarUsuarios().get(0) instanceof Aluno, "Categoria 1 deve criar aluno.");
        Verificacao.exigir(biblioteca.listarUsuarios().get(1) instanceof Professor, "Categoria 2 deve criar professor.");
        Verificacao.exigir(biblioteca.listarUsuarios().get(2) instanceof Tae, "Categoria 3 deve criar TAE.");
        Verificacao.contem(resultado, "Matrícula: 001");
        Verificacao.contem(resultado, "Professor | P1 | Beatriz | beatriz@instituicao.br | SIAPE: 123");
        Verificacao.contem(resultado, "TAE | T1 | Caio | caio@instituicao.br | SIAPE: 456");
    }

    @Test
    void testarListagensVazias() {
        String resultado = executar(new Biblioteca(), "3\n4\n7\n0\n");
        Verificacao.contem(resultado, "Nenhum usuário cadastrado.");
        Verificacao.contem(resultado, "Nenhum livro cadastrado.");
        Verificacao.contem(resultado, "Nenhum empréstimo ativo.");
    }

    @Test
    void testarEntradasInvalidas() {
        String resultado = executar(new Biblioteca(), "texto\n999999999999999999\n-1\n8\n\n1\ntexto\n1\n9\n3\n0\n");
        Verificacao.contem(resultado, "Entrada inválida. Informe um número inteiro");
        Verificacao.contem(resultado, "Opção inválida. Escolha uma opção do menu.");
        Verificacao.contem(resultado, "Categoria inválida. Escolha 1, 2 ou 3.");
        Verificacao.contem(resultado, "Nenhum usuário cadastrado.");
        Verificacao.contem(resultado, "Sistema encerrado.");
    }

    @Test
    void testarCampoVazio() {
        Biblioteca biblioteca = new Biblioteca();
        String resultado = executar(biblioteca, "1\n1\n\nAna\nana@instituicao.br\n001\n3\n0\n");
        Verificacao.contem(resultado, "Identificador do usuário deve ser informado.");
        Verificacao.igual(0, biblioteca.listarUsuarios().size());
        Verificacao.contem(resultado, "Sistema encerrado.");
    }

    @Test
    void testarExcecoes() throws Exception {
        Biblioteca biblioteca = new Biblioteca();
        biblioteca.cadastrarUsuario(new Aluno("A1", "Ana", "ana@instituicao.br", "001"));
        biblioteca.cadastrarLivro(new Livro("L1", "Livro", "Autora"));
        String resultado = executar(biblioteca, """
                1
                2
                A1
                Outro usuário
                outro@instituicao.br
                123
                2
                L1
                Outro título
                Outro autor
                5
                inexistente
                L1
                6
                L1
                5
                A1
                L1
                5
                A1
                L1
                0
                """);
        Verificacao.contem(resultado, "Já existe um usuário com esse identificador.");
        Verificacao.contem(resultado, "Já existe um livro com esse identificador.");
        Verificacao.contem(resultado, "Usuário não cadastrado.");
        Verificacao.contem(resultado, "Livro sem empréstimo ativo.");
        Verificacao.contem(resultado, "Livro indisponível para empréstimo.");
        Verificacao.contem(resultado, "Sistema encerrado.");
        Verificacao.igual(1, biblioteca.listarUsuarios().size());
        Verificacao.igual(1, biblioteca.listarLivros().size());
        Verificacao.igual(1, biblioteca.listarEmprestimosAtivos().size());
    }

    @Test
    void testarFimEntrada() {
        Biblioteca biblioteca = new Biblioteca();
        String resultado = executar(biblioteca, "1\n1\nA1\nAna\n");
        Verificacao.contem(resultado, "Entrada encerrada. Sistema encerrado.");
        Verificacao.igual(0, biblioteca.listarUsuarios().size());
        Verificacao.contem(executar(new Biblioteca(), ""), "Entrada encerrada. Sistema encerrado.");
    }

    @Test
    void testarFormatoMonetario() {
        ByteArrayOutputStream resultado = new ByteArrayOutputStream();
        try (PrintStream saida = new PrintStream(resultado, true, StandardCharsets.UTF_8)) {
            TerminalView visao = new TerminalView(new ByteArrayInputStream(new byte[0]), saida);
            visao.exibirConfirmacaoDevolucao(new BigDecimal("1.50"));
        }
        Verificacao.contem(resultado.toString(StandardCharsets.UTF_8).replace('\u00a0', ' '), "R$ 1,50");
    }
}
