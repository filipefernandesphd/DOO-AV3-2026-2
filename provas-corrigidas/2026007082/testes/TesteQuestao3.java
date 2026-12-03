import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import exceptions.ExcecaoCadastro;
import java.lang.reflect.Modifier;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

@DisplayName("Questão 3 — ExcecaoCadastro")
public final class TesteQuestao3 {
    @Test
    @DisplayName("ExcecaoCadastro herda diretamente de Exception")
    void testarExcecaoVerificada() {
        assertEquals(Exception.class, ExcecaoCadastro.class.getSuperclass());
    }

    @Test
    @DisplayName("O construtor preserva a mensagem e serialVersionUID")
    void testarConstrutorESerializacao() throws Exception {
        String mensagem = "Identificador já cadastrado.";
        assertEquals(mensagem, new ExcecaoCadastro(mensagem).getMessage());
        var construtor = FonteJava.metodo(ExcecaoCadastro.class, "<init>", "String");
        assertTrue(FonteJava.chamadas(construtor).contains("super/1"), "Encaminhe a mensagem à superclasse.");

        var serial = ExcecaoCadastro.class.getDeclaredField("serialVersionUID");
        int modificadores = serial.getModifiers();
        assertTrue(Modifier.isPrivate(modificadores) && Modifier.isStatic(modificadores) && Modifier.isFinal(modificadores));
        assertEquals(long.class, serial.getType());
        serial.setAccessible(true);
        assertEquals(1L, serial.getLong(null));
    }
}
