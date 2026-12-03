import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import model.Professor;
import model.Usuario;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

@DisplayName("Questão 2 — Descrição de Professor")
public final class TesteQuestao2 {
    @Test
    @DisplayName("Uma referência Usuario chama a descrição do professor com SIAPE")
    void testarDespachoPolimorfico() {
        Usuario professor = new Professor("P1", "Beatriz", "beatriz@instituicao.br", "123");
        assertEquals("Professor | P1 | Beatriz | beatriz@instituicao.br | SIAPE: 123", professor.obterDescricao());
    }

    @Test
    @DisplayName("A assinatura sem parâmetros preserva @Override")
    void testarOverride() throws Exception {
        assertTrue(FonteJava.temOverride(FonteJava.metodo(Professor.class, "obterDescricao")), "Mantenha @Override.");
    }
}
