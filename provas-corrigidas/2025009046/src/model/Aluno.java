package model;

import java.math.BigDecimal;

public final class Aluno extends Usuario {
    private static final int LIMITE_LIVROS = 3;
    private static final int PRAZO_DEVOLUCAO = 7;
    private static final BigDecimal MULTA_DIARIA = new BigDecimal("1");
    private final String matricula;

    public Aluno(String identificador, String nome, String email, String matricula) {
        super(identificador, nome, email);
        this.matricula = matricula;
    }

    public String obterMatricula() {
        return matricula;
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

    public String obterDescricao(String prefixo) {
        return "Aluno | " + super.obterDescricao() + " | Matricula: " + matricula;
    }
}