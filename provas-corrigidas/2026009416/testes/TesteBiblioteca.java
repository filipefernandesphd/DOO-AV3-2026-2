import org.junit.jupiter.api.Test;
import exceptions.ExcecaoCadastro;
import exceptions.ExcecaoEmprestimo;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import model.Aluno;
import model.Biblioteca;
import model.Emprestimo;
import model.Livro;
import model.Professor;
import model.Tae;
import model.Usuario;

/** Testes unitários das entidades e regras de negócio com JUnit. */
public final class TesteBiblioteca {
    private static final LocalDate DATA_INICIAL = LocalDate.of(2026, 11, 1);

    private static Aluno novoAluno() {
        return new Aluno("A1", "Ana", "ana@instituicao.br", "2026001");
    }

    private static Biblioteca novaBiblioteca() throws ExcecaoCadastro {
        Biblioteca biblioteca = new Biblioteca();
        biblioteca.cadastrarUsuario(novoAluno());
        biblioteca.cadastrarLivro(new Livro("L1", "Orientação a objetos", "Autora"));
        return biblioteca;
    }

    @Test
    void testarCadastros() throws Exception {
        Biblioteca biblioteca = novaBiblioteca();
        Professor professor = new Professor("P1", "Beatriz", "beatriz@instituicao.br", "123");
        Tae tecnico = new Tae("T1", "Caio", "caio@instituicao.br", "456");
        biblioteca.cadastrarUsuario(professor);
        biblioteca.cadastrarUsuario(tecnico);
        Verificacao.igual(3, biblioteca.listarUsuarios().size());
        Aluno aluno = (Aluno) biblioteca.listarUsuarios().get(0);
        Verificacao.igual("A1", aluno.obterIdentificador());
        Verificacao.igual("Ana", aluno.obterNome());
        Verificacao.igual("ana@instituicao.br", aluno.obterEmail());
        Verificacao.igual("2026001", aluno.obterMatricula());
        Verificacao.igual("123", professor.obterSiape());
        Verificacao.igual("456", tecnico.obterSiape());
        Verificacao.contem(aluno.obterDescricao(), "Aluno");
        Verificacao.contem(professor.obterDescricao(), "Professor");
        Verificacao.contem(tecnico.obterDescricao(), "TAE");
        Livro livro = biblioteca.listarLivros().get(0);
        Verificacao.igual("L1", livro.obterIdentificador());
        Verificacao.igual("Orientação a objetos", livro.obterTitulo());
        Verificacao.igual("Autora", livro.obterAutor());
        Verificacao.exigir(biblioteca.estaDisponivel("L1"), "Exemplar novo deve estar disponível.");
        Verificacao.exigir(!biblioteca.estaDisponivel("inexistente"), "Exemplar inexistente não está disponível.");
    }

    @Test
    void testarDuplicados() throws Exception {
        Biblioteca biblioteca = novaBiblioteca();
        Usuario original = biblioteca.listarUsuarios().get(0);
        Livro livroOriginal = biblioteca.listarLivros().get(0);
        Verificacao.esperarExcecao(ExcecaoCadastro.class, () -> biblioteca.cadastrarUsuario(
                new Professor(" A1 ", "Outro usuário", "outro@instituicao.br", "123")));
        Verificacao.esperarExcecao(ExcecaoCadastro.class,
                () -> biblioteca.cadastrarLivro(new Livro(" L1 ", "Outro título", "Outro autor")));
        Verificacao.igual(List.of(original), biblioteca.listarUsuarios());
        Verificacao.igual(List.of(livroOriginal), biblioteca.listarLivros());
    }

    @Test
    void testarCampos() throws Exception {
        Verificacao.esperarExcecao(IllegalArgumentException.class, () -> new Aluno(" ", "Ana", "a@b", "1"));
        Verificacao.esperarExcecao(IllegalArgumentException.class, () -> new Aluno("A1", null, "a@b", "1"));
        Verificacao.esperarExcecao(IllegalArgumentException.class, () -> new Aluno("A1", "Ana", "", "1"));
        Verificacao.esperarExcecao(IllegalArgumentException.class, () -> new Aluno("A1", "Ana", "a@b", ""));
        Verificacao.esperarExcecao(IllegalArgumentException.class, () -> new Professor("P1", "Bia", "b@c", null));
        Verificacao.esperarExcecao(IllegalArgumentException.class, () -> new Tae("T1", "Caio", "c@d", " "));
        Verificacao.esperarExcecao(IllegalArgumentException.class, () -> new Livro(null, "Título", "Autor"));
        Verificacao.esperarExcecao(IllegalArgumentException.class, () -> new Livro("L1", "", "Autor"));
        Verificacao.esperarExcecao(IllegalArgumentException.class, () -> new Livro("L1", "Título", " "));
        Biblioteca biblioteca = novaBiblioteca();
        Verificacao.esperarExcecao(IllegalArgumentException.class, () -> biblioteca.cadastrarUsuario(null));
        Verificacao.esperarExcecao(IllegalArgumentException.class, () -> biblioteca.cadastrarLivro(null));
        Verificacao.esperarExcecao(IllegalArgumentException.class,
                () -> biblioteca.realizarEmprestimo("", "L1", DATA_INICIAL));
        Verificacao.esperarExcecao(IllegalArgumentException.class,
                () -> biblioteca.devolverLivro(" ", DATA_INICIAL));
    }

    @Test
    void testarPoliticaAluno() throws Exception {
        testarPolitica(novoAluno(), 3, 7, "1.00");
    }

    @Test
    void testarPoliticaProfessor() throws Exception {
        testarPolitica(new Professor("P1", "Beatriz", "beatriz@instituicao.br", "123"), 5, 15, "0.50");
    }

    @Test
    void testarPoliticaTae() throws Exception {
        testarPolitica(new Tae("T1", "Caio", "caio@instituicao.br", "456"), 4, 10, "0.75");
    }

    private static void testarPolitica(Usuario usuario, int limite, int prazo, String multaDiaria) throws Exception {
        Biblioteca biblioteca = new Biblioteca();
        biblioteca.cadastrarUsuario(usuario);
        Verificacao.igual(limite, usuario.obterLimiteLivros());
        Verificacao.igual(prazo, usuario.obterPrazoDevolucao());
        Verificacao.igual(new BigDecimal(multaDiaria), usuario.obterMultaDiaria());
        for (int indice = 1; indice <= limite + 1; indice++) {
            biblioteca.cadastrarLivro(new Livro("L" + indice, "Livro " + indice, "Autor"));
        }
        for (int indice = 1; indice <= limite; indice++) {
            Emprestimo emprestimo = biblioteca.realizarEmprestimo(usuario.obterIdentificador(), "L" + indice, DATA_INICIAL);
            Verificacao.igual(indice, emprestimo.obterIdentificador());
            Verificacao.igual(DATA_INICIAL.plusDays(prazo), emprestimo.obterDataPrevistaDevolucao());
        }
        String livroExcedente = "L" + (limite + 1);
        Verificacao.esperarExcecao(ExcecaoEmprestimo.class,
                () -> biblioteca.realizarEmprestimo(usuario.obterIdentificador(), livroExcedente, DATA_INICIAL));
        Verificacao.igual(limite, biblioteca.listarEmprestimosAtivos().size());
        Verificacao.exigir(biblioteca.estaDisponivel(livroExcedente), "Tentativa rejeitada deve preservar o exemplar.");
        BigDecimal multa = biblioteca.devolverLivro("L1", DATA_INICIAL.plusDays(prazo + 3));
        Verificacao.igual(new BigDecimal(multaDiaria).multiply(new BigDecimal("3")), multa);
        Emprestimo novo = biblioteca.realizarEmprestimo(usuario.obterIdentificador(), livroExcedente,
                DATA_INICIAL.plusDays(prazo + 3));
        Verificacao.igual(limite + 1, novo.obterIdentificador());
        Verificacao.igual(limite, biblioteca.listarEmprestimosAtivos().size());
    }

    @Test
    void testarNaoCadastrados() throws Exception {
        Biblioteca biblioteca = novaBiblioteca();
        Verificacao.esperarExcecao(ExcecaoEmprestimo.class,
                () -> biblioteca.realizarEmprestimo("inexistente", "L1", DATA_INICIAL));
        Verificacao.esperarExcecao(ExcecaoEmprestimo.class,
                () -> biblioteca.realizarEmprestimo("A1", "inexistente", DATA_INICIAL));
        Verificacao.igual(0, biblioteca.listarEmprestimosAtivos().size());
        Verificacao.exigir(biblioteca.estaDisponivel("L1"), "Rejeição não deve reservar o livro.");
        Verificacao.igual(1, biblioteca.realizarEmprestimo("A1", "L1", DATA_INICIAL).obterIdentificador());
    }

    @Test
    void testarIndisponivel() throws Exception {
        Biblioteca biblioteca = novaBiblioteca();
        biblioteca.cadastrarUsuario(new Professor("P1", "Bia", "b@c", "1"));
        Emprestimo emprestimo = biblioteca.realizarEmprestimo("A1", "L1", DATA_INICIAL);
        Verificacao.esperarExcecao(ExcecaoEmprestimo.class,
                () -> biblioteca.realizarEmprestimo("P1", "L1", DATA_INICIAL));
        Verificacao.esperarExcecao(ExcecaoEmprestimo.class,
                () -> biblioteca.realizarEmprestimo("A1", "L1", DATA_INICIAL));
        Verificacao.igual(List.of(emprestimo), biblioteca.listarEmprestimosAtivos());
        Verificacao.igual(new BigDecimal("0.00"), emprestimo.obterMulta());
        Verificacao.igual(null, emprestimo.obterDataEfetivaDevolucao());
        Verificacao.exigir(!biblioteca.estaDisponivel("L1"), "Livro emprestado deve estar indisponível.");
    }

    @Test
    void testarSemMulta() throws Exception {
        for (int dias : new int[] {0, 6, 7}) {
            Biblioteca biblioteca = novaBiblioteca();
            Emprestimo emprestimo = biblioteca.realizarEmprestimo("A1", "L1", DATA_INICIAL);
            Verificacao.igual(new BigDecimal("0.00"), biblioteca.devolverLivro("L1", DATA_INICIAL.plusDays(dias)));
            Verificacao.igual(DATA_INICIAL.plusDays(dias), emprestimo.obterDataEfetivaDevolucao());
            Verificacao.exigir(!emprestimo.estaAtivo(), "Devolução deve encerrar o empréstimo.");
        }
    }

    @Test
    void testarMultasIndividuais() throws Exception {
        Biblioteca biblioteca = novaBiblioteca();
        biblioteca.cadastrarLivro(new Livro("L2", "Outro livro", "Autor"));
        Emprestimo primeiro = biblioteca.realizarEmprestimo("A1", "L1", DATA_INICIAL);
        Emprestimo segundo = biblioteca.realizarEmprestimo("A1", "L2", DATA_INICIAL.plusDays(2));
        Verificacao.igual(new BigDecimal("3.00"), biblioteca.devolverLivro("L1", DATA_INICIAL.plusDays(10)));
        Verificacao.igual(List.of(segundo), biblioteca.listarEmprestimosAtivos());
        Verificacao.igual(new BigDecimal("1.00"), biblioteca.devolverLivro("L2", DATA_INICIAL.plusDays(10)));
        Verificacao.igual(new BigDecimal("3.00"), primeiro.obterMulta());
        Verificacao.igual(new BigDecimal("1.00"), segundo.obterMulta());
        Verificacao.igual(0, biblioteca.listarEmprestimosAtivos().size());
    }

    @Test
    void testarNovoEmprestimo() throws Exception {
        Biblioteca biblioteca = novaBiblioteca();
        Emprestimo anterior = biblioteca.realizarEmprestimo("A1", "L1", DATA_INICIAL);
        biblioteca.devolverLivro("L1", DATA_INICIAL.plusDays(8));
        Verificacao.exigir(biblioteca.estaDisponivel("L1"), "Devolução deve liberar o exemplar.");
        Emprestimo atual = biblioteca.realizarEmprestimo("A1", "L1", DATA_INICIAL.plusDays(8));
        Verificacao.igual(2, atual.obterIdentificador());
        Verificacao.igual(List.of(atual), biblioteca.listarEmprestimosAtivos());
        Verificacao.igual(DATA_INICIAL.plusDays(8), anterior.obterDataEfetivaDevolucao());
        Verificacao.igual(new BigDecimal("1.00"), anterior.obterMulta());
        Verificacao.igual(DATA_INICIAL.plusDays(15), atual.obterDataPrevistaDevolucao());
        biblioteca.devolverLivro("L1", DATA_INICIAL.plusDays(15));
        Verificacao.igual(new BigDecimal("0.00"), atual.obterMulta());
        Verificacao.igual(new BigDecimal("1.00"), anterior.obterMulta());
    }

    @Test
    void testarDevolucaoInvalida() throws Exception {
        Biblioteca biblioteca = novaBiblioteca();
        Verificacao.esperarExcecao(ExcecaoEmprestimo.class, () -> biblioteca.devolverLivro("inexistente", DATA_INICIAL));
        Verificacao.esperarExcecao(ExcecaoEmprestimo.class, () -> biblioteca.devolverLivro("L1", DATA_INICIAL));
        Emprestimo emprestimo = biblioteca.realizarEmprestimo("A1", "L1", DATA_INICIAL);
        biblioteca.devolverLivro("L1", DATA_INICIAL.plusDays(8));
        Verificacao.esperarExcecao(ExcecaoEmprestimo.class, () -> biblioteca.devolverLivro("L1", DATA_INICIAL.plusDays(20)));
        Verificacao.igual(DATA_INICIAL.plusDays(8), emprestimo.obterDataEfetivaDevolucao());
        Verificacao.igual(new BigDecimal("1.00"), emprestimo.obterMulta());
    }

    @Test
    void testarDatas() throws Exception {
        Biblioteca biblioteca = novaBiblioteca();
        Verificacao.esperarExcecao(IllegalArgumentException.class, () -> biblioteca.realizarEmprestimo("A1", "L1", null));
        Emprestimo emprestimo = biblioteca.realizarEmprestimo("A1", "L1", DATA_INICIAL);
        Verificacao.esperarExcecao(IllegalArgumentException.class, () -> biblioteca.devolverLivro("L1", null));
        Verificacao.esperarExcecao(ExcecaoEmprestimo.class,
                () -> biblioteca.devolverLivro("L1", DATA_INICIAL.minusDays(1)));
        Verificacao.igual(null, emprestimo.obterDataEfetivaDevolucao());
        Verificacao.exigir(emprestimo.estaAtivo(), "Devolução inválida deve preservar o empréstimo ativo.");
        Verificacao.exigir(!biblioteca.estaDisponivel("L1"), "Devolução inválida não deve liberar o livro.");
    }

    @Test
    void testarColecoes() throws Exception {
        Biblioteca biblioteca = novaBiblioteca();
        biblioteca.realizarEmprestimo("A1", "L1", DATA_INICIAL);
        Verificacao.esperarExcecao(UnsupportedOperationException.class, () -> biblioteca.listarUsuarios().clear());
        Verificacao.esperarExcecao(UnsupportedOperationException.class, () -> biblioteca.listarLivros().clear());
        Verificacao.esperarExcecao(UnsupportedOperationException.class, () -> biblioteca.listarEmprestimosAtivos().clear());
        Verificacao.igual(1, biblioteca.listarUsuarios().size());
        Verificacao.igual(1, biblioteca.listarLivros().size());
        Verificacao.igual(1, biblioteca.listarEmprestimosAtivos().size());
    }

    @Test
    void testarDataAtual() throws Exception {
        Biblioteca biblioteca = novaBiblioteca();
        LocalDate antes = LocalDate.now();
        Emprestimo emprestimo = biblioteca.realizarEmprestimo(" A1 ", " L1 ");
        LocalDate depois = LocalDate.now();
        Verificacao.exigir(!emprestimo.obterDataEmprestimo().isBefore(antes)
                && !emprestimo.obterDataEmprestimo().isAfter(depois), "A sobrecarga deve usar a data atual.");
        Verificacao.igual(new BigDecimal("0.00"), biblioteca.devolverLivro(" L1 "));
        Verificacao.exigir(!emprestimo.obterDataEfetivaDevolucao().isBefore(antes)
                && !emprestimo.obterDataEfetivaDevolucao().isAfter(LocalDate.now()),
                "A devolução deve registrar a data atual.");
    }
}
