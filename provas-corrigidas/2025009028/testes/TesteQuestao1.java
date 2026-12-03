import static org.junit.jupiter.api.Assertions.assertAll;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.lang.reflect.Field;
import java.lang.reflect.Modifier;
import java.math.BigDecimal;
import java.util.Arrays;
import java.util.List;
import model.Aluno;
import model.Usuario;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

@DisplayName("Questão 1 — Aluno")
public final class TesteQuestao1 {
    @Test
    @DisplayName("A classe é pública, final e herda os dados comuns de Usuario")
    void testarHerancaEDados() throws Exception {
        int modificadores = Aluno.class.getModifiers();
        assertEquals(Usuario.class, Aluno.class.getSuperclass());
        assertTrue(Modifier.isPublic(modificadores) && Modifier.isFinal(modificadores));
        Aluno aluno = new Aluno(" A1 ", " Ana ", " ana@instituicao.br ", " 2026001 ");
        assertAll(
                () -> assertEquals("A1", aluno.obterIdentificador()),
                () -> assertEquals("Ana", aluno.obterNome()),
                () -> assertEquals("ana@instituicao.br", aluno.obterEmail()),
                () -> assertEquals("2026001", aluno.obterMatricula()));

        List<Field> camposTextuais = Arrays.stream(Aluno.class.getDeclaredFields())
                .filter(campo -> campo.getType() == String.class && !Modifier.isStatic(campo.getModifiers()))
                .toList();
        assertEquals(1, camposTextuais.size(), "A matrícula é o único atributo textual acrescentado por Aluno.");
        int modificadoresMatricula = camposTextuais.get(0).getModifiers();
        assertTrue(Modifier.isPrivate(modificadoresMatricula) && Modifier.isFinal(modificadoresMatricula),
                "A matrícula deve ser privada e final.");
        var construtor = FonteJava.metodo(Aluno.class, "<init>", "String", "String", "String", "String");
        assertTrue(FonteJava.chamadas(construtor).contains("super/3"));
    }

    @Test
    @DisplayName("A matrícula é obrigatória e validada com o rótulo Matrícula")
    void testarValidacaoMatricula() throws Exception {
        for (String matricula : new String[] {null, "", " "}) {
            var erro = assertThrows(IllegalArgumentException.class,
                    () -> new Aluno("A1", "Ana", "ana@instituicao.br", matricula));
            assertEquals("Matrícula deve ser informado.", erro.getMessage());
        }
        var construtor = FonteJava.metodo(Aluno.class, "<init>", "String", "String", "String", "String");
        assertTrue(FonteJava.chamadas(construtor).contains("exigirTexto/2"), "Use Validacao.exigirTexto no construtor.");
    }

    @Test
    @DisplayName("A política de empréstimo usa constantes privadas static final")
    void testarPolitica() throws IllegalAccessException {
        Usuario aluno = new Aluno("A1", "Ana", "ana@instituicao.br", "2026001");
        BigDecimal multa = new BigDecimal("1.00");
        assertAll(
                () -> assertEquals(3, aluno.obterLimiteLivros()),
                () -> assertEquals(7, aluno.obterPrazoDevolucao()),
                () -> assertEquals(0, multa.compareTo(aluno.obterMultaDiaria())));

        assertTrue(temConstante(3), "O limite deve ser uma constante privada static final.");
        assertTrue(temConstante(7), "O prazo deve ser uma constante privada static final.");
        assertTrue(temConstante(multa), "A multa deve ser uma constante privada static final.");
    }

    private static boolean temConstante(Object valor) throws IllegalAccessException {
        for (Field campo : Aluno.class.getDeclaredFields()) {
            int modificadores = campo.getModifiers();
            if (Modifier.isPrivate(modificadores) && Modifier.isStatic(modificadores) && Modifier.isFinal(modificadores)
                    && (campo.getType() == int.class || campo.getType() == BigDecimal.class)) {
                campo.setAccessible(true);
                Object valorCampo = campo.get(null);
                if (valor.equals(valorCampo)
                        || (valor instanceof BigDecimal esperado && valorCampo instanceof BigDecimal obtido
                                && esperado.compareTo(obtido) == 0)) {
                    return true;
                }
            }
        }
        return false;
    }

    @Test
    @DisplayName("A descrição sobrescrita inclui todos os dados e a matrícula")
    void testarDescricao() throws Exception {
        Usuario aluno = new Aluno("A1", "Ana", "ana@instituicao.br", "2026001");
        assertEquals("Aluno | A1 | Ana | ana@instituicao.br | Matrícula: 2026001", aluno.obterDescricao());
        assertTrue(FonteJava.temOverride(FonteJava.metodo(Aluno.class, "obterDescricao")), "Mantenha @Override.");
    }
}
