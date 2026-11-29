# Sistema de biblioteca

## AV3 de Desenvolvimento Orientado a Objetos — 30/11/2026

Esta é a versão inicial da prova prática. Há quatro intervenções intencionais,
marcadas nos fontes com `AV3`: a implementação de `Aluno` foi removida, uma
assinatura em `Professor` foi alterada, a herança de `ExcecaoCadastro` foi
removida e duas sobrecargas de `Biblioteca` foram retiradas. **A versão inicial
não compila.** Reconstrua os trechos conforme o enunciado impresso, preservando
as regras de negócio e os demais arquivos.

A prova tem quatro questões com cinco alternativas cada, sendo apenas uma
verdadeira. Para cada questão, marque a alternativa na folha de respostas e
implemente a correção correspondente. **Entregue a folha de respostas
preenchida e assinada e o sistema implementado**, conforme as instruções
do caderno. A única fonte de consulta permitida é este projeto no computador.

Não modifique `testes/` nem `testar.sh`. Após resolver as quatro questões,
execute `sh testar.sh`; os
23 testes existentes devem passar. Para executar os testes sem internet,
o arquivo `lib/junit-platform-console-standalone-1.11.4.jar` deve estar
incluído na pasta `lib/` do material distribuído. O roteiro não faz download
quando esse arquivo já está presente. No laboratório, use JDK 17 ou superior
e um terminal com `sh` (Linux/macOS ou Git Bash no Windows), com `java` e
`javac` disponíveis.

Aplicação Java de terminal para o administrador cadastrar usuários e livros, registrar empréstimos e devoluções, consultar disponibilidades e listar empréstimos ativos. Cada livro representa um único exemplar físico. Os dados ficam somente na memória e são descartados ao encerrar o programa; não há banco de dados, frameworks na aplicação. Os testes utilizam JUnit 5.

## Requisitos e execução

É necessário um JDK 17 ou superior, com `java` e `javac` disponíveis no terminal. Os comandos a seguir devem ser executados dentro da pasta `sistema-biblioteca`:

```sh
mkdir -p bin
javac --release 17 -encoding UTF-8 -d bin src/App.java src/controller/*.java src/model/*.java src/view/*.java src/exceptions/*.java
java -cp bin App
```

No VS Code, abra a pasta `sistema-biblioteca` e execute o método `main` de `src/App.java`. A estrutura original de pastas `src`, `lib` e `bin` foi mantida; `lib` recebe o JUnit usado pelos testes. O ponto de entrada é a classe `App`.

## Uso

```text
===== SISTEMA DE BIBLIOTECA =====
1. Cadastrar usuário
2. Cadastrar livro
3. Listar usuários
4. Listar livros
5. Realizar empréstimo
6. Realizar devolução
7. Listar empréstimos ativos
0. Sair
```

Primeiro cadastre um usuário e um livro. No cadastro de usuário, escolha `1` para aluno, `2` para professor ou `3` para TAE e informe identificador, nome, e-mail e matrícula ou SIAPE. Para emprestar, informe os identificadores do usuário e do livro. Para devolver, informe o identificador do livro; o sistema apresenta a multa individual em reais, inclusive quando for zero. Os identificadores aceitam letras e números, diferenciam maiúsculas de minúsculas e não podem se repetir na mesma entidade. Os campos textuais são obrigatórios e os espaços nas extremidades são removidos.

Empréstimos e devoluções pelo menu usam a data atual do computador. Os prazos e atrasos são contados em dias corridos, incluindo fins de semana e feriados:

| Categoria | Limite de livros simultâneos | Prazo de devolução | Multa diária por livro |
| --- | --- | --- | --- |
| Aluno | 3 | 7 dias | R$ 1,00 |
| Professor | 5 | 15 dias | R$ 0,50 |
| TAE | 4 | 10 dias | R$ 0,75 |

A multa é calculada por livro: `dias de atraso × multa diária da categoria`. Devolver na data prevista ou antes dela não gera multa. Valores monetários utilizam `BigDecimal`. Um livro devolvido fica disponível novamente, e a vaga no limite do usuário é liberada; o registro anterior permanece na memória até o encerramento da sessão.

Não são permitidos identificadores duplicados, empréstimos para usuários ou livros não cadastrados, livros indisponíveis, empréstimos acima do limite ou devoluções sem empréstimo ativo. Entradas numéricas inválidas são tratadas e o menu continua disponível. Encerrar a entrada também encerra o programa.

Classes seguem PascalCase, métodos e variáveis seguem camelCase, e constantes usam letras maiúsculas com sublinhados. Em `controller`, os nomes terminam em `Ctrl`; em `view`, terminam em `View`.

## Organização e orientação a objetos

| Local | Responsabilidade |
| --- | --- |
| `src/App.java` | Iniciar a aplicação |
| `src/model` | Entidades, coleções em memória e regras de negócio em `Biblioteca` |
| `src/controller` | Interpretar os comandos e coordenar modelo e visão |
| `src/view` | Ler o terminal e apresentar mensagens, datas e valores |
| `src/exceptions` | Exceções personalizadas de cadastro e empréstimo |
| `testes` | Testes unitários e testes de interação com terminal simulado |

`Usuario` é uma classe abstrata com métodos concretos para os dados comuns e métodos abstratos para as políticas de empréstimo. `Aluno`, `Professor` e `Tae` usam herança e sobrescrita; o modelo aplica essas regras por polimorfismo, sem verificar a categoria para calcular prazo, limite ou multa. A interface `IPoliticaEmprestimo` contém somente métodos abstratos.

Os atributos são privados; identificadores e dados de cadastro são `final`. As regras fixas usam constantes `static final`, e as consultas retornam coleções não modificáveis. `Biblioteca` oferece sobrecargas de `realizarEmprestimo` e `devolverLivro` com a data atual ou com uma `LocalDate` explícita, utilizada nos testes. A disponibilidade é derivada dos empréstimos ativos. `ExcecaoCadastro` e `ExcecaoEmprestimo` representam as falhas de negócio; `NumberFormatException` e `IllegalArgumentException` tratam entradas inválidas. As classes e os métodos públicos possuem Javadoc.

## Testes

Os testes usam JUnit 5. Execute o roteiro abaixo em um terminal com `sh` para compilar com todos os avisos habilitados e executar os testes. O JUnit Platform Console Standalone 1.11.4 está em `lib/` e é reutilizado sem acesso à internet. Se o arquivo estiver ausente durante a prova, avise o professor; o roteiro tenta baixá-lo com `curl` somente quando não o encontra:

```sh
sh testar.sh
```

O roteiro verifica cadastros, duplicidade, campos obrigatórios, as três políticas, limites simultâneos, prazos, multas individuais, datas inválidas, disponibilidade, novo empréstimo após devolução, proteção das coleções e as opções do menu. Também verifica a recuperação após entradas inválidas e o encerramento da entrada. Qualquer falha produz um código de saída diferente de zero.

Para gerar a documentação Javadoc das classes da aplicação:

```sh
javadoc -encoding UTF-8 -docencoding UTF-8 -charset UTF-8 -d documentacao -sourcepath src src/App.java model controller view exceptions
```
