package model;

/** Um único exemplar físico; a disponibilidade é determinada pelos empréstimos ativos. */
public final class Livro {
    private final String identificador;
    private final String titulo;
    private final String autor;

    /**
     * Cria um exemplar com dados obrigatórios.
     * @param identificador identificador único do exemplar
     * @param titulo título do livro
     * @param autor autor do livro
     */
    public Livro(String identificador, String titulo, String autor) {
        this.identificador = Validacao.exigirTexto(identificador, "Identificador do livro");
        this.titulo = Validacao.exigirTexto(titulo, "Título");
        this.autor = Validacao.exigirTexto(autor, "Autor");
    }

    /**
     * Obtém o identificador do livro.
     * @return identificador único do exemplar
     */
    public String obterIdentificador() {
        return identificador;
    }

    /**
     * Obtém o título do livro.
     * @return título cadastrado
     */
    public String obterTitulo() {
        return titulo;
    }

    /**
     * Obtém o autor do livro.
     * @return autor cadastrado
     */
    public String obterAutor() {
        return autor;
    }
}
