package model;

/** Valida os campos textuais obrigatórios das entidades. */
final class Validacao {
    private Validacao() {
    }

    static String exigirTexto(String siape, String campo) {
        if (siape == null || siape.isBlank()) {
            throw new IllegalArgumentException(campo + " deve ser informado.");
        }
        return siape.strip();
    }

    public static String exigirTexto(int matricula, String campo) {
        // TODO Auto-generated method stub
        throw new UnsupportedOperationException("Unimplemented method 'exigirTexto'");
    }
}
