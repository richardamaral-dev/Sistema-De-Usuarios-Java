package cli;

import model.Usuario;
import service.UsuarioNaoEncontradoException;
import service.UsuarioService;

import java.util.List;
import java.util.Scanner;

/**
 * Camada de apresentação: só lida com o loop de menu e I/O de console.
 * Toda regra de negócio fica em UsuarioService.
 */
public class MenuCli {

    private final UsuarioService service;
    private final LeitorEntrada leitor;
    private final Scanner scanner;

    public MenuCli(UsuarioService service, Scanner scanner) {
        this.service = service;
        this.scanner = scanner;
        this.leitor = new LeitorEntrada(scanner);
    }

    public void executar() {
        while (true) {
            exibirMenu();
            int opcao = leitor.lerInteiro("Escolha uma opção: ");

            switch (opcao) {
                case 1 -> cadastrar();
                case 2 -> listar();
                case 3 -> buscar();
                case 4 -> editar();
                case 5 -> remover();
                case 0 -> {
                    System.out.println("Programa encerrado.");
                    scanner.close();
                    return;
                }
                default -> System.out.println("Opção inválida.");
            }
        }
    }

    private void exibirMenu() {
        System.out.println("\n===== SISTEMA DE USUÁRIOS =====");
        System.out.println("1 - Cadastrar usuário");
        System.out.println("2 - Listar usuários");
        System.out.println("3 - Buscar usuário");
        System.out.println("4 - Editar usuário");
        System.out.println("5 - Remover usuário");
        System.out.println("0 - Sair");
    }

    private void cadastrar() {
        String nome = leitor.lerNomeValido();
        String email = leitor.lerEmailValido();
        int idade = leitor.lerIdadeValida();

        service.cadastrar(nome, email, idade);
        System.out.println("Usuário cadastrado com sucesso!");
    }

    private void listar() {
        List<Usuario> usuarios = service.listarTodos();
        if (usuarios.isEmpty()) {
            System.out.println("Nenhum usuário cadastrado.");
            return;
        }
        usuarios.forEach(u -> System.out.println(u + "\n"));
    }

    private void buscar() {
        int id = leitor.lerInteiro("Digite o ID do usuário que deseja buscar: ");
        try {
            Usuario usuario = service.buscarPorId(id);
            System.out.println("Usuário encontrado:");
            System.out.println(usuario);
        } catch (UsuarioNaoEncontradoException e) {
            System.out.println(e.getMessage());
        }
    }

    private void editar() {
        int id = leitor.lerInteiro("Digite o ID do usuário que deseja editar: ");

        try {
            service.buscarPorId(id);
        } catch (UsuarioNaoEncontradoException e) {
            System.out.println(e.getMessage());
            return;
        }

        System.out.println("\n--- Editar usuário ---");
        System.out.println("1 - Editar nome");
        System.out.println("2 - Editar email");
        System.out.println("3 - Editar idade");
        int campo = leitor.lerInteiro("Escolha o campo: ");

        switch (campo) {
            case 1 -> {
                service.editarNome(id, leitor.lerNomeValido());
                System.out.println("Nome atualizado!");
            }
            case 2 -> {
                service.editarEmail(id, leitor.lerEmailValido());
                System.out.println("Email atualizado!");
            }
            case 3 -> {
                service.editarIdade(id, leitor.lerIdadeValida());
                System.out.println("Idade atualizada!");
            }
            default -> System.out.println("Opção inválida.");
        }
    }

    private void remover() {
        int id = leitor.lerInteiro("Digite o ID do usuário que deseja remover: ");
        try {
            service.remover(id);
            System.out.println("Usuário removido com sucesso.");
        } catch (UsuarioNaoEncontradoException e) {
            System.out.println(e.getMessage());
        }
    }
}
