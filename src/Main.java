import cli.MenuCli;
import repository.UsuarioRepository;
import repository.UsuarioRepositoryEmMemoria;
import service.UsuarioService;

import java.util.Scanner;

public class Main {

    public static void main(String[] args) {
        Scanner scanner = new Scanner(System.in);
        UsuarioRepository repository = new UsuarioRepositoryEmMemoria();
        UsuarioService service = new UsuarioService(repository);

        new MenuCli(service, scanner).executar();
    }
}
