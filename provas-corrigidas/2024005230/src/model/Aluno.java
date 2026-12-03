package model;

public final class Aluno extends Usuario{

    private static final int LIMITE_LIVROS = 5;
    private static final int PRAZO_DEVOLUCAO = 15;
    private static final BigDecimal MULTA_DIARIA = new BigDecimal("0.50");
    

    /**
     * Cria um aluno com dados obrigatórios.
     * @param identificador identificador único
     * @param nome nome do aluno
     * @param email endereço de correio eletrônico
     */
    public Aluno(String identificador, String nome, String email, String siape) {
        super(identificador, nome, email);
    }

    /** {@inheritDoc} */
    @Override
    public int obterLimiteLivros() {
        return LIMITE_LIVROS;
    }

    /** {@inheritDoc} */
    @Override
    public int obterPrazoDevolucao() {
        return PRAZO_DEVOLUCAO;
    }

    /** {@inheritDoc} */
    @Override
    public BigDecimal obterMultaDiaria() {
        return MULTA_DIARIA;
    }

}