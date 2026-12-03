package model;

import java.math.BigDecimal;

public final class Aluno extends Usuario {
    private static final int LIMITE_LIVROS = 3;
    private static final int PRAZO_DEVOLUCAO = 7;
    private static final BigDecimal MULTA_DIARIA = new BigDecimal("1.00");
    private final String Matricula;

    public Aluno(String identificador, String nome, String email, String Matricula) {
        super(identificador, nome, email);
        this.Matricula = "2026" + Validacao.exigirTexto(Matricula, "MATRICULA");
    }

    public String obterMatricula() {
        return Matricula;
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

    /** {@inheritDoc} */
    @Override
    public String obterDescricao() {
        return "Aluno | " + super.obterDescricao() + " | Matricula: " + Matricula;
    }

}

