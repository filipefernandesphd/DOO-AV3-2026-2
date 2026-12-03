package model;

import java.math.BigDecimal;

/** Técnico administrativo em educação: quatro livros por dez dias e multa de R$ 0,75. */
public final class Tae extends Usuario {
    private static final int LIMITE_LIVROS = 4;
    private static final int PRAZO_DEVOLUCAO = 10;
    private static final BigDecimal MULTA_DIARIA = new BigDecimal("0.75");
    private final String siape;

    /**
     * Cria um técnico administrativo em educação.
     * @param identificador identificador único
     * @param nome nome do técnico
     * @param email endereço de correio eletrônico
     * @param siape registro institucional
     */
    public Tae(String identificador, String nome, String email, String siape) {
        super(identificador, nome, email);
        this.siape = Validacao.exigirTexto(siape, "SIAPE");
    }

    /**
     * Obtém o SIAPE do técnico administrativo em educação.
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
    public String obterDescricao() {
        return "TAE | " + super.obterDescricao() + " | SIAPE: " + siape;
    }
}
