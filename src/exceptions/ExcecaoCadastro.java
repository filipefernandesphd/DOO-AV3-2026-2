package exceptions;

/** Sinaliza uma tentativa de cadastrar um identificador já utilizado. */
// AV3 - Questão 3: a relação de herança foi removida intencionalmente.
public final class ExcecaoCadastro {
    private static final long serialVersionUID = 1L;

    /**
     * Informa o motivo da rejeição do cadastro.
     * @param mensagem descrição do problema
     */
    public ExcecaoCadastro(String mensagem) {
        super(mensagem);
    }
}
