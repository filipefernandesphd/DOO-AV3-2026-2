package model;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;

/** Registro de um livro emprestado, preservado após a devolução. */
public final class Emprestimo {
    private final int identificador;
    private final Usuario usuario;
    private final Livro livro;
    private final LocalDate dataEmprestimo;
    private final LocalDate dataPrevistaDevolucao;
    private LocalDate dataEfetivaDevolucao;

    Emprestimo(int identificador, Usuario usuario, Livro livro, LocalDate dataEmprestimo) {
        this.identificador = identificador;
        this.usuario = usuario;
        this.livro = livro;
        this.dataEmprestimo = dataEmprestimo;
        this.dataPrevistaDevolucao = dataEmprestimo.plusDays(usuario.obterPrazoDevolucao());
    }

    /**
     * Obtém o identificador do empréstimo.
     * @return identificador sequencial do empréstimo
     */
    public int obterIdentificador() {
        return identificador;
    }

    /**
     * Obtém o responsável pelo empréstimo.
     * @return usuário responsável pelo empréstimo
     */
    public Usuario obterUsuario() {
        return usuario;
    }

    /**
     * Obtém o livro associado ao empréstimo.
     * @return exemplar emprestado
     */
    public Livro obterLivro() {
        return livro;
    }

    /**
     * Consulta o início do empréstimo.
     * @return data do empréstimo
     */
    public LocalDate obterDataEmprestimo() {
        return dataEmprestimo;
    }

    /**
     * Consulta o prazo de devolução.
     * @return data limite calculada pela categoria do usuário
     */
    public LocalDate obterDataPrevistaDevolucao() {
        return dataPrevistaDevolucao;
    }

    /**
     * Consulta quando o livro foi devolvido.
     * @return data efetiva de devolução, ou nulo enquanto ativo
     */
    public LocalDate obterDataEfetivaDevolucao() {
        return dataEfetivaDevolucao;
    }

    /**
     * Verifica se o empréstimo continua ativo.
     * @return verdadeiro enquanto o livro não foi devolvido
     */
    public boolean estaAtivo() {
        return dataEfetivaDevolucao == null;
    }

    /**
     * Calcula a multa individual de um livro devolvido.
     * @return multa individual da devolução, ou zero enquanto ativo ou sem atraso
     */
    public BigDecimal obterMulta() {
        if (estaAtivo()) {
            return new BigDecimal("0.00");
        }
        long diasAtraso = Math.max(0, ChronoUnit.DAYS.between(dataPrevistaDevolucao, dataEfetivaDevolucao));
        return usuario.obterMultaDiaria().multiply(BigDecimal.valueOf(diasAtraso));
    }

    void registrarDevolucao(LocalDate dataDevolucao) {
        this.dataEfetivaDevolucao = dataDevolucao;
    }
}
