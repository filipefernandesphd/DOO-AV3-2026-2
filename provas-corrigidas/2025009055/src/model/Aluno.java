package model;

import java.math.BigDecimal;

/** Usuário Aluno: até três livros, por sete dias, com multa diária de R$ 1,00. */
public final class Aluno extends Usuario {
    private static final int LIMITE_LIVROS = 5;
    private static final int PRAZO_DEVOLUCAO = 15;
    private static final BigDecimal MULTA_DIARIA = new BigDecimal("0.50");
    private final String matricula;

    /**
     * Cria um professor com dados obrigatórios.
     * @param identificador identificador único
     * @param nome nome do aluno
     * @param email endereço de correio eletrônico
     * @param matricula matrícula escolar
     */
    public Aluno(String identificador, String nome, String email, String matricula) {
        super(identificador, nome, email);
        this.matricula = Validacao.exigirTexto(matricula, "Matrícula");
    }

    /**
     * Obtém o Matrícula do Aluno.
     * @return registro Matrícula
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
    public String obterDescricao(String prefixo) {
        return "Professor | " + super.obterDescricao() + " | Matrícula: " + matricula;
    }
}
