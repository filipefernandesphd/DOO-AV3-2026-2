import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import org.junit.jupiter.api.function.Executable;

/** Verificações compartilhadas, implementadas com as asserções do JUnit. */
final class Verificacao {
    private Verificacao() {
    }

    static void igual(Object esperado, Object obtido) {
        assertEquals(esperado, obtido);
    }

    static void exigir(boolean condicao, String mensagem) {
        assertTrue(condicao, mensagem);
    }

    static void contem(String texto, String trecho) {
        assertTrue(texto.contains(trecho), () -> "Saída não contém: " + trecho + "\nSaída obtida:\n" + texto);
    }

    static void esperarExcecao(Class<? extends Exception> tipo, Executable acao) {
        assertThrows(tipo, acao);
    }
}
