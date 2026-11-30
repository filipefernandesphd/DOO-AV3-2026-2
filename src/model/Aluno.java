package model;

import java.math.BigDecimal;

/** Usuário aluno: até três livros, por sete dias, com multa diária de um real. */
public final class Aluno extends Usuario {
    private static final int LIMITE_LIVROS = 3;
    private static final int PRAZO_DEVOLUCAO = 7;
    private static final BigDecimal MULTA_DIARIA = new BigDecimal("1.00");
    private final String matricula;

    /**
     * Cria um aluno com dados obrigatórios.
     * @param identificador identificador único
     * @param nome nome do aluno
     * @param email endereço de correio eletrônico
     * @param matricula matrícula institucional
     */
    public Aluno(String identificador, String nome, String email, String matricula) {
        super(identificador, nome, email);
        this.matricula = Validacao.exigirTexto(matricula, "Matrícula");
    }

    /**
     * Obtém a matrícula do aluno.
     * @return matrícula institucional
     */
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

    /** {@inheritDoc} */
    @Override
    public String obterDescricao() {
        return "Aluno | " + super.obterDescricao() + " | Matrícula: " + matricula;
    }
}
