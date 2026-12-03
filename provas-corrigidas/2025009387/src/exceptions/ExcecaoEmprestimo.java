package exceptions;

/** Sinaliza o descumprimento de uma regra de empréstimo ou devolução. */
public final class ExcecaoEmprestimo extends Exception {
    private static final long serialVersionUID = 1L;

    /**
     * Informa o motivo da rejeição da operação.
     * @param mensagem descrição do problema
     */
    public ExcecaoEmprestimo(String mensagem) {
        super(mensagem);
    }
}
