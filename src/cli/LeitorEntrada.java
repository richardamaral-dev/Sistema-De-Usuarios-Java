package cli;

import validation.UsuarioValidador;

import java.util.Scanner;

/**
 * Leitura e validação de entrada do usuário via console.
 * Fica isolada para que o Scanner não vaze para a camada de serviço.
 */
public class LeitorEntrada {

    private final Scanner scanner;

    public LeitorEntrada(Scanner scanner) {
        this.scanner = scanner;
    }

    public int lerInteiro(String mensagem) {
        System.out.print(mensagem);
        while (!scanner.hasNextInt()) {
            System.out.println("Erro: digite um número válido.");
            scanner.next();
            System.out.print("Tente novamente: ");
        }
        int valor = scanner.nextInt();
        scanner.nextLine();
        return valor;
    }

    public String lerNomeValido() {
        String nome;
        while (true) {
            System.out.print("Digite o nome: ");
            nome = scanner.nextLine().trim();

            if (nome.isEmpty()) {
                System.out.println("Erro: o nome não pode ser vazio.");
            } else if (!UsuarioValidador.nomeValido(nome)) {
                System.out.println("Erro: o nome deve conter apenas letras e espaços.");
            } else {
                break;
            }
        }
        return nome;
    }

    public String lerEmailValido() {
        String email;
        while (true) {
            System.out.print("Digite o email: ");
            email = scanner.nextLine().trim();

            if (!UsuarioValidador.emailValido(email)) {
                System.out.println("Erro: email inválido. Exemplo: nome@dominio.com");
            } else {
                break;
            }
        }
        return email;
    }

    public int lerIdadeValida() {
        int idade;
        while (true) {
            System.out.print("Digite a idade: ");

            if (!scanner.hasNextInt()) {
                System.out.println("Erro: digite um número válido.");
                scanner.next();
                continue;
            }

            idade = scanner.nextInt();
            scanner.nextLine();

            if (!UsuarioValidador.idadeValida(idade)) {
                System.out.println("Erro: idade deve estar entre 0 e 130.");
            } else {
                break;
            }
        }
        return idade;
    }
}
