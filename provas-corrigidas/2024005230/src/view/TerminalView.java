package view;

import java.io.InputStream;
import java.io.PrintStream;
import java.math.BigDecimal;
import java.nio.charset.StandardCharsets;
import java.text.NumberFormat;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Locale;
import java.util.Scanner;
import model.Emprestimo;
import model.Livro;
import model.Usuario;

/** Apresenta informações e lê entradas do terminal, sem alterar os dados do model. */
public final class TerminalView {
    private static final DateTimeFormatter FORMATO_DATA = DateTimeFormatter.ofPattern("dd/MM/yyyy");
    private final Scanner entrada;
    private final PrintStream saida;
    private final NumberFormat formatoMoeda = NumberFormat.getCurrencyInstance(Locale.forLanguageTag("pt-BR"));

    /**
     * Define os canais de interação, permitindo também testar o terminal em memória.
     * @param entrada fluxo de entrada de texto em UTF-8
     * @param saida fluxo de saída das mensagens
     */
    public TerminalView(InputStream entrada, PrintStream saida) {
        this.entrada = new Scanner(entrada, StandardCharsets.UTF_8);
        this.saida = saida;
    }

    /** Apresenta as operações disponíveis ao administrador. */
    public void exibirMenu() {
        saida.println();
        saida.println("===== SISTEMA DE BIBLIOTECA =====");
        saida.println("1. Cadastrar usuário");
        saida.println("2. Cadastrar livro");
        saida.println("3. Listar usuários");
        saida.println("4. Listar livros");
        saida.println("5. Realizar empréstimo");
        saida.println("6. Realizar devolução");
        saida.println("7. Listar empréstimos ativos");
        saida.println("0. Sair");
    }

    /**
     * Solicita um campo e remove os espaços nas extremidades.
     * @param solicitacao mensagem que identifica o campo
     * @return texto informado
     * @throws java.util.NoSuchElementException se a entrada for encerrada
     */
    public String lerTexto(String solicitacao) {
        saida.print(solicitacao + ": ");
        saida.flush();
        return entrada.nextLine().strip();
    }

    /**
     * Apresenta uma mensagem ao administrador.
     * @param mensagem texto a exibir
     */
    public void exibirMensagem(String mensagem) {
        saida.println(mensagem);
    }

    /**
     * Lista os dados de cada categoria por meio de sobrescrita polimórfica.
     * @param usuarios usuários cadastrados
     */
    public void exibirUsuarios(List<Usuario> usuarios) {
        if (usuarios.isEmpty()) {
            exibirMensagem("Nenhum usuário cadastrado.");
            return;
        }
        for (Usuario usuario : usuarios) {
            exibirMensagem(usuario.obterDescricao());
        }
    }

    /**
     * Apresenta os dados e a disponibilidade de um exemplar.
     * @param livro exemplar cadastrado
     * @param disponivel disponibilidade calculada pelo modelo
     */
    public void exibirLivro(Livro livro, boolean disponivel) {
        exibirMensagem(livro.obterIdentificador() + " | " + livro.obterTitulo() + " | "
                + livro.obterAutor() + " | " + (disponivel ? "Disponível" : "Emprestado"));
    }

    /**
     * Lista os empréstimos ativos com as datas de início e de devolução prevista.
     * @param emprestimos empréstimos ainda não devolvidos
     */
    public void exibirEmprestimos(List<Emprestimo> emprestimos) {
        if (emprestimos.isEmpty()) {
            exibirMensagem("Nenhum empréstimo ativo.");
            return;
        }
        for (Emprestimo emprestimo : emprestimos) {
            exibirMensagem("Empréstimo " + emprestimo.obterIdentificador()
                    + " | Usuário: " + emprestimo.obterUsuario().obterIdentificador()
                    + " - " + emprestimo.obterUsuario().obterNome()
                    + " | Livro: " + emprestimo.obterLivro().obterIdentificador()
                    + " - " + emprestimo.obterLivro().obterTitulo()
                    + " | Empréstimo: " + formatarData(emprestimo.obterDataEmprestimo())
                    + " | Devolução prevista: " + formatarData(emprestimo.obterDataPrevistaDevolucao()));
        }
    }

    /**
     * Apresenta a confirmação do empréstimo e seu prazo.
     * @param emprestimo empréstimo registrado
     */
    public void exibirConfirmacaoEmprestimo(Emprestimo emprestimo) {
        exibirMensagem("Empréstimo " + emprestimo.obterIdentificador()
                + " realizado. Devolução prevista: " + formatarData(emprestimo.obterDataPrevistaDevolucao()));
    }

    /**
     * Apresenta a confirmação da devolução e a multa individual em reais.
     * @param multa multa calculada pelo modelo
     */
    public void exibirConfirmacaoDevolucao(BigDecimal multa) {
        exibirMensagem("Devolução realizada. Multa do livro: " + formatoMoeda.format(multa));
    }

    private String formatarData(LocalDate data) {
        return data.format(FORMATO_DATA);
    }
}
