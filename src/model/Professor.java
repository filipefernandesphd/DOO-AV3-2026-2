package model;

import java.math.BigDecimal;

/** Usuário professor: até cinco livros, por quinze dias, com multa diária de R$ 0,50. */
public final class Professor extends Usuario {
    private static final int LIMITE_LIVROS = 5;
    private static final int PRAZO_DEVOLUCAO = 15;
    private static final BigDecimal MULTA_DIARIA = new BigDecimal("0.50");
    private final String siape;

    /**
     * Cria um professor com dados obrigatórios.
     * @param identificador identificador único
     * @param nome nome do professor
     * @param email endereço de correio eletrônico
     * @param siape registro institucional
     */
    public Professor(String identificador, String nome, String email, String siape) {
        super(identificador, nome, email);
        this.siape = Validacao.exigirTexto(siape, "SIAPE");
    }

    /**
     * Obtém o SIAPE do professor.
     * @return registro SIAPE
     */
    public String obterSiape() {
        return siape;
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
    // AV3 - Questão 2: a assinatura abaixo foi alterada intencionalmente.
    public String obterDescricao(String prefixo) {
        return "Professor | " + super.obterDescricao() + " | SIAPE: " + siape;
    }
}
