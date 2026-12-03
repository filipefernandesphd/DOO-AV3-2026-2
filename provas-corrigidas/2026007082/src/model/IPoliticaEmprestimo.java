package model;

import java.math.BigDecimal;

/** Contrato das regras de empréstimo de cada categoria de usuário. */
public interface IPoliticaEmprestimo {

    /**
     * Define o limite de empréstimos simultâneos.
     * @return quantidade máxima de livros emprestados simultaneamente
     */
    int obterLimiteLivros();

    /**
     * Define o prazo de cada empréstimo.
     * @return prazo de devolução em dias corridos
     */
    int obterPrazoDevolucao();

    /**
     * Define a multa diária por exemplar atrasado.
     * @return valor em reais da multa diária por livro
     */
    BigDecimal obterMultaDiaria();
}
