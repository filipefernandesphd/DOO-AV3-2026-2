import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import exceptions.ExcecaoEmprestimo;
import java.lang.reflect.Modifier;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.Arrays;
import java.util.List;
import model.Biblioteca;
import model.Emprestimo;
import model.Livro;
import model.Tae;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

@DisplayName("Questão 4 — Sobrecargas de Biblioteca")
public final class TesteQuestao4 {
    @Test
    @DisplayName("A sobrecarga de empréstimo registra e retorna o empréstimo de hoje")
    void testarEmprestimo() throws Exception {
        Biblioteca biblioteca = novaBiblioteca();
        LocalDate antes = LocalDate.now();
        Emprestimo emprestimo = biblioteca.realizarEmprestimo(" T1 ", " L1 ");
        verificarDataAtual(antes, emprestimo.obterDataEmprestimo());
        assertEquals(emprestimo.obterDataEmprestimo().plusDays(10), emprestimo.obterDataPrevistaDevolucao());
        assertSame(emprestimo, biblioteca.listarEmprestimosAtivos().get(0));
        assertFalse(biblioteca.estaDisponivel("L1"));
        assertThrows(ExcecaoEmprestimo.class, () -> biblioteca.realizarEmprestimo("T1", "L1"));
    }

    @Test
    @DisplayName("A sobrecarga de devolução registra a data atual e retorna a multa")
    void testarDevolucao() throws Exception {
        Biblioteca biblioteca = novaBiblioteca();
        LocalDate antes = LocalDate.now();
        Emprestimo emprestimo = biblioteca.realizarEmprestimo("T1", "L1", antes.minusDays(13));
        BigDecimal multa = biblioteca.devolverLivro(" L1 ");
        LocalDate devolucao = emprestimo.obterDataEfetivaDevolucao();
        verificarDataAtual(antes, devolucao);
        long atraso = ChronoUnit.DAYS.between(emprestimo.obterDataPrevistaDevolucao(), devolucao);
        assertEquals(new BigDecimal("0.75").multiply(BigDecimal.valueOf(atraso)), multa);
        assertTrue(biblioteca.estaDisponivel("L1"));
        assertTrue(biblioteca.listarEmprestimosAtivos().isEmpty());
        assertThrows(ExcecaoEmprestimo.class, () -> biblioteca.devolverLivro("L1"));
    }

    @Test
    @DisplayName("As duas sobrecargas declaram ExcecaoEmprestimo e delegam às versões com data")
    void testarDelegacao() throws Exception {
        verificarSobrecarga("realizarEmprestimo", Emprestimo.class, String.class, String.class);
        verificarSobrecarga("devolverLivro", BigDecimal.class, String.class);
    }

    private static Biblioteca novaBiblioteca() throws Exception {
        Biblioteca biblioteca = new Biblioteca();
        biblioteca.cadastrarUsuario(new Tae("T1", "Caio", "caio@instituicao.br", "456"));
        biblioteca.cadastrarLivro(new Livro("L1", "Orientação a objetos", "Autora"));
        return biblioteca;
    }

    private static void verificarDataAtual(LocalDate antes, LocalDate obtida) {
        LocalDate depois = LocalDate.now();
        assertTrue(obtida != null && !obtida.isBefore(antes) && !obtida.isAfter(depois), "Use a data atual.");
    }

    private static void verificarSobrecarga(String nome, Class<?> retorno, Class<?>... parametros) throws Exception {
        var metodo = Biblioteca.class.getMethod(nome, parametros);
        assertFalse(Modifier.isStatic(metodo.getModifiers()));
        assertEquals(retorno, metodo.getReturnType());
        assertArrayEquals(new Class<?>[] {ExcecaoEmprestimo.class}, metodo.getExceptionTypes());

        String[] nomesParametros = Arrays.stream(parametros).map(Class::getSimpleName).toArray(String[]::new);
        var arvore = FonteJava.metodo(Biblioteca.class, nome, nomesParametros);
        assertEquals(List.of("now/0", nome + "/" + (parametros.length + 1)), FonteJava.chamadas(arvore),
                nome + " deve apenas delegar à sobrecarga com data, usando LocalDate.now().");
    }
}
