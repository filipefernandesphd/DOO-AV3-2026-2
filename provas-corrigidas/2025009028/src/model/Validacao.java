package model;

/** Valida os campos textuais obrigatórios das entidades. */
public class Validacao {
    private Validacao() {
    }

    static String exigirTexto(String valor, String campo) {
        if (valor == null || valor.isBlank()) {
            throw new IllegalArgumentException(campo + " deve ser informado.");
        }
        return valor.strip();
    }
}