import controller.BibliotecaCtrl;
import model.Biblioteca;
import view.TerminalView;

/** Ponto de entrada do sistema de biblioteca. */
public final class App {
    private App() {
    }

    /**
     * Inicia o atendimento do administrador pelo terminal.
     *
     * @param argumentos argumentos de execução, não utilizados
     */
    public static void main(String[] argumentos) {
        new BibliotecaCtrl(new Biblioteca(), new TerminalView(System.in, System.out)).executar();
        
    }
}
