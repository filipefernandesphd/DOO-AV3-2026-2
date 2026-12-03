package controller;

import exceptions.ExcecaoCadastro;
import exceptions.ExcecaoEmprestimo;
import java.util.List;
import java.util.NoSuchElementException;
import model.Aluno;
import model.Biblioteca;
import model.Livro;
import model.Professor;
import model.Tae;
import model.Usuario;
import view.TerminalView;
import java.time.LocalDate;

/** Coordena os comandos do administrador entre a visão e o modelo. */
public final class BibliotecaCtrl {
    private final Biblioteca biblioteca;
    private final TerminalView visao;
    private LocalDate dataDevolucao;

    /**
     * Associa os dados e a interface utilizados durante a sessão.
     * @param biblioteca modelo responsável pelas regras de negócio
     * @param visao interface de terminal
     */
    public BibliotecaCtrl(Biblioteca biblioteca, TerminalView visao) {
        this.biblioteca = biblioteca;
        this.visao = visao;
    }

    /** Executa o menu até a opção de saída ou o encerramento da entrada. */
    public void executar() {
        while (true) {
            try {
                visao.exibirMenu();
                int opcao = Integer.parseInt(visao.lerTexto("Informe uma opção"));
                switch (opcao) {
                    case 1 -> cadastrarUsuario();
                    case 2 -> cadastrarLivro();
                    case 3 -> visao.exibirUsuarios(biblioteca.listarUsuarios());
                    case 4 -> listarLivros();
                    case 5 -> realizarEmprestimo();
                    case 6 -> visao.exibirConfirmacaoDevolucao(
                            biblioteca.devolverLivro(visao.lerTexto("Identificador do livro"), dataDevolucao));
                    case 7 -> visao.exibirEmprestimos(biblioteca.listarEmprestimosAtivos());
                    case 0 -> {
                        visao.exibirMensagem("Sistema encerrado.");
                        return;
                    }
                    default -> visao.exibirMensagem("Opção inválida. Escolha uma opção do menu.");
                }
            } catch (NumberFormatException excecao) {
                visao.exibirMensagem("Entrada inválida. Informe um número inteiro para a opção ou categoria.");
            } catch (ExcecaoCadastro | ExcecaoEmprestimo | IllegalArgumentException excecao) {
                visao.exibirMensagem("Não foi possível concluir a operação: " + excecao.getMessage());
            } catch (NoSuchElementException excecao) {
                visao.exibirMensagem("Entrada encerrada. Sistema encerrado.");
                return;
            }
        }
    }

    private void cadastrarUsuario() throws ExcecaoCadastro {
        visao.exibirMensagem("Categorias: 1. Aluno | 2. Professor | 3. TAE");
        int categoria = Integer.parseInt(visao.lerTexto("Categoria"));
        if (categoria < 1 || categoria > 3) {
            throw new IllegalArgumentException("Categoria inválida. Escolha 1, 2 ou 3.");
        }
        String identificador = visao.lerTexto("Identificador do usuário");
        String nome = visao.lerTexto("Nome");
        String email = visao.lerTexto("E-mail");
        Usuario usuario = switch (categoria) {
            case 1 -> new Aluno(identificador, nome, email, visao.lerTexto("Matrícula"));
            case 2 -> new Professor(identificador, nome, email, visao.lerTexto("SIAPE"));
            case 3 -> new Tae(identificador, nome, email, visao.lerTexto("SIAPE"));
            default -> throw new IllegalArgumentException("Categoria inválida.");
        };
        biblioteca.cadastrarUsuario(usuario);
        visao.exibirMensagem("Usuário cadastrado com sucesso.");
    }

    private void cadastrarLivro() throws ExcecaoCadastro {
        String identificador = visao.lerTexto("Identificador do livro");
        String titulo = visao.lerTexto("Título");
        String autor = visao.lerTexto("Autor");
        biblioteca.cadastrarLivro(new Livro(identificador, titulo, autor));
        visao.exibirMensagem("Livro cadastrado com sucesso.");
    }

    private void listarLivros() {
        List<Livro> livros = biblioteca.listarLivros();
        if (livros.isEmpty()) {
            visao.exibirMensagem("Nenhum livro cadastrado.");
            return;
        }
        for (Livro livro : livros) {
            visao.exibirLivro(livro, biblioteca.estaDisponivel(livro.obterIdentificador()));
        }
    }

    private void realizarEmprestimo() throws ExcecaoEmprestimo {
        String identificadorUsuario = visao.lerTexto("Identificador do usuário");
        String identificadorLivro = visao.lerTexto("Identificador do livro");
        LocalDate dataEmprestimo = LocalDate.now();
        visao.exibirConfirmacaoEmprestimo(biblioteca.realizarEmprestimo(identificadorUsuario, identificadorLivro, dataEmprestimo));
    }
}
