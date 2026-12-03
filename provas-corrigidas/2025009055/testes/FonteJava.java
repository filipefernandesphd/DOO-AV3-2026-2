import static org.junit.jupiter.api.Assertions.fail;

import com.sun.source.tree.ClassTree;
import com.sun.source.tree.IdentifierTree;
import com.sun.source.tree.MemberSelectTree;
import com.sun.source.tree.MethodInvocationTree;
import com.sun.source.tree.MethodTree;
import com.sun.source.tree.NewClassTree;
import com.sun.source.tree.Tree;
import com.sun.source.util.JavacTask;
import com.sun.source.util.TreeScanner;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import javax.tools.ToolProvider;

/** Consulta a árvore sintática para verificar requisitos visíveis no fonte. */
final class FonteJava {
    private FonteJava() {
    }

    static MethodTree metodo(Class<?> classe, String nome, String... parametros) throws IOException {
        Path fonte = Path.of("src", classe.getName().replace('.', '/') + ".java");
        var compilador = ToolProvider.getSystemJavaCompiler();
        try (var arquivos = compilador.getStandardFileManager(null, null, StandardCharsets.UTF_8)) {
            var tarefa = (JavacTask) compilador.getTask(null, arquivos, null, List.of("-proc:none"), null,
                    arquivos.getJavaFileObjects(fonte));
            for (var unidade : tarefa.parse()) {
                for (Tree arvore : unidade.getTypeDecls()) {
                    if (arvore instanceof ClassTree tipo && tipo.getSimpleName().contentEquals(classe.getSimpleName())) {
                        for (Tree membro : tipo.getMembers()) {
                            if (membro instanceof MethodTree metodo && metodo.getName().contentEquals(nome)) {
                                var tipos = metodo.getParameters().stream()
                                        .map(parametro -> nomeSimples(parametro.getType())).toList();
                                if (tipos.equals(List.of(parametros))) {
                                    return metodo;
                                }
                            }
                        }
                    }
                }
            }
        }
        return fail("Declaração não encontrada em " + fonte + ": " + nome + List.of(parametros));
    }

    static boolean temOverride(MethodTree metodo) {
        return metodo.getModifiers().getAnnotations().stream()
                .anyMatch(anotacao -> nomeSimples(anotacao.getAnnotationType()).equals("Override"));
    }

    static List<String> chamadas(MethodTree metodo) {
        List<String> chamadas = new ArrayList<>();
        new TreeScanner<Void, Void>() {
            @Override
            public Void visitMethodInvocation(MethodInvocationTree chamada, Void contexto) {
                super.visitMethodInvocation(chamada, contexto);
                chamadas.add(nomeSimples(chamada.getMethodSelect()) + "/" + chamada.getArguments().size());
                return null;
            }

            @Override
            public Void visitNewClass(NewClassTree chamada, Void contexto) {
                chamadas.add("new " + chamada.getIdentifier());
                return super.visitNewClass(chamada, contexto);
            }
        }.scan(metodo.getBody(), null);
        return chamadas;
    }

    private static String nomeSimples(Tree arvore) {
        if (arvore instanceof IdentifierTree identificador) {
            return identificador.getName().toString();
        }
        if (arvore instanceof MemberSelectTree membro) {
            return membro.getIdentifier().toString();
        }
        return arvore.toString();
    }
}
