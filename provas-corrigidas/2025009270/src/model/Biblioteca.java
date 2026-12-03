package model;

import exceptions.ExcecaoCadastro;
import exceptions.ExcecaoEmprestimo;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/** Armazena os dados em memória e aplica as regras de negócio da biblioteca. */
public final class Biblioteca {
    private final Map<String, Usuario> usuarios = new LinkedHashMap<>();
    private final Map<String, Livro> livros = new LinkedHashMap<>();
    private final List<Emprestimo> emprestimos = new ArrayList<>();
    private int proximoIdentificadorEmprestimo = 1;

    /** Cria uma biblioteca vazia, com armazenamento somente em memória. */
    public Biblioteca() {
    }

    /**
     * Cadastra um usuário sem substituir registros existentes.
     * @param usuario usuário a cadastrar
     * @throws ExcecaoCadastro se o identificador já existe
     */
    public void cadastrarUsuario(Usuario usuario) throws ExcecaoCadastro {
        if (usuario == null) {
            throw new IllegalArgumentException("Usuário deve ser informado.");
        }
        if (usuarios.containsKey(usuario.obterIdentificador())) {
            throw new ExcecaoCadastro("Já existe um usuário com esse identificador.");
        }
        usuarios.put(usuario.obterIdentificador(), usuario);
    }

    /**
     * Cadastra um exemplar sem substituir registros existentes.
     * @param livro livro a cadastrar
     * @throws ExcecaoCadastro se o identificador já existe
     */
    public void cadastrarLivro(Livro livro) throws ExcecaoCadastro {
        if (livro == null) {
            throw new IllegalArgumentException("Livro deve ser informado.");
        }
        if (livros.containsKey(livro.obterIdentificador())) {
            throw new ExcecaoCadastro("Já existe um livro com esse identificador.");
        }
        livros.put(livro.obterIdentificador(), livro);
    }

    /**
     * Consulta todos os usuários cadastrados.
     * @return cópia não modificável dos usuários, na ordem de cadastro
     */
    public List<Usuario> listarUsuarios() {
        return List.copyOf(usuarios.values());
    }

    /**
     * Consulta todos os exemplares cadastrados.
     * @return cópia não modificável dos livros, na ordem de cadastro
     */
    public List<Livro> listarLivros() {
        return List.copyOf(livros.values());
    }

    /**
     * Consulta apenas os empréstimos que permanecem ativos.
     * @return cópia não modificável dos empréstimos ainda não devolvidos
     */
    public List<Emprestimo> listarEmprestimosAtivos() {
        return emprestimos.stream().filter(Emprestimo::estaAtivo).toList();
    }

    /**
     * Consulta a disponibilidade do exemplar.
     * @param identificadorLivro identificador do livro
     * @return verdadeiro se cadastrado e sem empréstimo ativo
     */
    public boolean estaDisponivel(String identificadorLivro) {
        String identificador = Validacao.exigirTexto(identificadorLivro, "Identificador do livro");
        return livros.containsKey(identificador) && emprestimos.stream()
                .noneMatch(emprestimo -> emprestimo.estaAtivo()
                        && emprestimo.obterLivro().obterIdentificador().equals(identificador));
    }


    /**
     * Empresta um livro em uma data informada, aplicando a política do usuário.
     * @param identificadorUsuario identificador do usuário cadastrado
     * @param identificadorLivro identificador do exemplar cadastrado
     * @param dataEmprestimo data de início do empréstimo
     * @return empréstimo registrado com prazo calculado automaticamente
     * @throws ExcecaoEmprestimo se usuário ou livro não existir, estiver indisponível ou exceder o limite
     */
    
    public Emprestimo realizarEmprestimo(String identificadorUsuario, String identificadorLivro) throws ExcecaoEmprestimo{
        String codigoUsuario = Validacao.exigirTexto(identificadorUsuario, "Identificador do usuário");
        String codigoLivro = Validacao.exigirTexto(identificadorLivro, "Identificador do livro");

        LocalDate dataEmprestimo = LocalDate.now();
        
        if (dataEmprestimo == null) {
            throw new IllegalArgumentException("Data do empréstimo deve ser informada.");
        }
        Usuario usuario = usuarios.get(codigoUsuario);
        if (usuario == null) {
            throw new ExcecaoEmprestimo("Usuário não cadastrado.");
        }
        Livro livro = livros.get(codigoLivro);
        if (livro == null) {
            throw new ExcecaoEmprestimo("Livro não cadastrado.");
        }
        if (!estaDisponivel(codigoLivro)) {
            throw new ExcecaoEmprestimo("Livro indisponível para empréstimo.");
        }
        long quantidadeAtiva = emprestimos.stream()
                .filter(emprestimo -> emprestimo.estaAtivo() && emprestimo.obterUsuario() == usuario).count();
        if (quantidadeAtiva >= usuario.obterLimiteLivros()) {
            throw new ExcecaoEmprestimo("Limite de livros simultâneos atingido para este usuário.");
        }

        Emprestimo emprestimo = new Emprestimo(proximoIdentificadorEmprestimo, usuario, livro, dataEmprestimo);
        emprestimos.add(emprestimo);
        proximoIdentificadorEmprestimo++;
        return emprestimo;
    }


    public Emprestimo realizarEmprestimo(String identificadorUsuario, String identificadorLivro,
            LocalDate dataEmprestimo) throws ExcecaoEmprestimo {
        String codigoUsuario = Validacao.exigirTexto(identificadorUsuario, "Identificador do usuário");
        String codigoLivro = Validacao.exigirTexto(identificadorLivro, "Identificador do livro");
        if (dataEmprestimo == null) {
            throw new IllegalArgumentException("Data do empréstimo deve ser informada.");
        }
        Usuario usuario = usuarios.get(codigoUsuario);
        if (usuario == null) {
            throw new ExcecaoEmprestimo("Usuário não cadastrado.");
        }
        Livro livro = livros.get(codigoLivro);
        if (livro == null) {
            throw new ExcecaoEmprestimo("Livro não cadastrado.");
        }
        if (!estaDisponivel(codigoLivro)) {
            throw new ExcecaoEmprestimo("Livro indisponível para empréstimo.");
        }
        long quantidadeAtiva = emprestimos.stream()
                .filter(emprestimo -> emprestimo.estaAtivo() && emprestimo.obterUsuario() == usuario).count();
        if (quantidadeAtiva >= usuario.obterLimiteLivros()) {
            throw new ExcecaoEmprestimo("Limite de livros simultâneos atingido para este usuário.");
        }
        Emprestimo emprestimo = new Emprestimo(proximoIdentificadorEmprestimo, usuario, livro, dataEmprestimo);
        emprestimos.add(emprestimo);
        proximoIdentificadorEmprestimo++;
        return emprestimo;
    }


    /**
     * Devolve um livro e calcula a multa individual por dias corridos de atraso.
     * @param identificadorLivro identificador do exemplar
     * @param dataDevolucao data efetiva de devolução
     * @return multa do livro, igual a zero para devoluções no prazo
     * @throws ExcecaoEmprestimo se não houver empréstimo ativo ou a devolução anteceder o empréstimo
     */

    public BigDecimal devolverLivro(String identificadorLivro) throws ExcecaoEmprestimo{
        devolverLivro(StringidentificadorLivro, LocalDate.now());
    } 
    public BigDecimal devolverLivro(String identificadorLivro, LocalDate dataDevolucao) throws ExcecaoEmprestimo {
        String codigoLivro = Validacao.exigirTexto(identificadorLivro, "Identificador do livro");
        if (dataDevolucao == null) {
            throw new IllegalArgumentException("Data da devolução deve ser informada.");
        }
        Emprestimo emprestimo = emprestimos.stream()
                .filter(registro -> registro.estaAtivo()
                        && registro.obterLivro().obterIdentificador().equals(codigoLivro))
                .findFirst().orElseThrow(() -> new ExcecaoEmprestimo("Livro sem empréstimo ativo."));
        if (dataDevolucao.isBefore(emprestimo.obterDataEmprestimo())) {
            throw new ExcecaoEmprestimo("A devolução não pode ocorrer antes do empréstimo.");
        }
        emprestimo.registrarDevolucao(dataDevolucao);
        return emprestimo.obterMulta();
    }
}
