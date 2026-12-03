package exceptions;

/** Sinaliza uma tentativa de cadastrar um identificador já utilizado. */
public final class ExcecaoCadastro extends RuntimeException {
    private static final long serialVersionUID = 1L;

    /**
     * Informa o motivo da rejeição do cadastro.
     * @param mensagem descrição do problema
     */
    public ExcecaoCadastro(String mensagem) {
        super(mensagem);
    }
}
