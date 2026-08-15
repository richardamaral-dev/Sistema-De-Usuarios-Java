import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import java.util.Scanner;


public class Main {

    public static void main(String[] args) {

        Scanner scanner = new Scanner(System.in);

        List<Usuario> usuarios = new ArrayList<>();

        int proximoId = 1;

        while (true) {

            System.out.println("\n===== SISTEMA DE USUÁRIOS =====");
            System.out.println("1 - Cadastrar usuário");
            System.out.println("2 - Listar usuários");
            System.out.println("3 - Buscar usuário");
            System.out.println("4 - Editar usuário");
            System.out.println("5 - Remover usuário");
            System.out.println("0 - Sair");

            System.out.print("Escolha uma opção: ");

            int opcao = lerInteiro(scanner);

            switch (opcao) {

                case 1: {
                    String nome = lerNomeValido(scanner);
                    String email = lerEmailValido(scanner);
                    int idade = lerIdadeValida(scanner);

                    Usuario usuario = new Usuario(proximoId, nome, email, idade);
                    usuarios.add(usuario);
                    proximoId++;

                    System.out.println("Usuário cadastrado com sucesso!");
                    break;
                }

                case 2: {
                    if (usuarios.isEmpty()) {
                        System.out.println("Nenhum usuário cadastrado.");
                    } else {
                        for (Usuario u : usuarios) {
                            exibirUsuario(u);
                        }
                    }
                    break;
                }

                case 3: {
                    System.out.print("Digite o ID do usuário que deseja buscar: ");
                    int idBusca = lerInteiro(scanner);

                    boolean usuarioEncontrado = false;

                    for (Usuario u : usuarios) {
                        if (u.getId() == idBusca) {
                            System.out.println("Usuário encontrado:");
                            exibirUsuario(u);
                            usuarioEncontrado = true;
                            break;
                        }
                    }

                    if (!usuarioEncontrado) {
                        System.out.println("Usuário não encontrado.");
                    }

                    break;
                }

                case 4: {
                    System.out.print("Digite o ID do usuário que deseja editar: ");
                    int idEditar = lerInteiro(scanner);

                    boolean usuarioEditado = false;

                    for (Usuario u : usuarios) {
                        if (u.getId() == idEditar) {
                            System.out.println("\n--- Editar usuário ---");
                            System.out.println("1 - Editar nome");
                            System.out.println("2 - Editar email");
                            System.out.println("3 - Editar idade");
                            System.out.print("Escolha o campo: ");

                            int campo = lerInteiro(scanner);

                            switch (campo) {
                                case 1:
                                    u.setNome(lerNomeValido(scanner));
                                    System.out.println("Nome atualizado!");
                                    break;
                                case 2:
                                    u.setEmail(lerEmailValido(scanner));
                                    System.out.println("Email atualizado!");
                                    break;
                                case 3:
                                    u.setIdade(lerIdadeValida(scanner));
                                    System.out.println("Idade atualizada!");
                                    break;
                                default:
                                    System.out.println("Opção inválida.");
                            }
                            usuarioEditado = true;
                            break;
                        }
                    }

                    if (!usuarioEditado) {
                        System.out.println("Usuário não encontrado.");
                    }

                    break;
                }

                case 5: {
                    System.out.print("Digite o ID do usuário que deseja remover: ");
                    int idRemover = lerInteiro(scanner);

                    boolean usuarioRemovido = false;

                    Iterator<Usuario> iterator = usuarios.iterator();

                    while (iterator.hasNext()) {
                        Usuario u = iterator.next();

                        if (u.getId() == idRemover) {
                            iterator.remove();
                            System.out.println("Usuário removido com sucesso.");
                            usuarioRemovido = true;
                            break;
                        }
                    }

                    if (!usuarioRemovido) {
                        System.out.println("Usuário não encontrado.");
                    }

                    break;
                }

                case 0:
                    System.out.println("Programa encerrado.");
                    scanner.close();
                    return;

                default:
                    System.out.println("Opção inválida.");
            }
        }
    }

    private static void exibirUsuario(Usuario u) {
        System.out.println("ID: " + u.getId());
        System.out.println("Nome: " + u.getNome());
        System.out.println("Email: " + u.getEmail());
        System.out.println("Idade: " + u.getIdade());
    }

    private static int lerInteiro(Scanner scanner) {
        while (!scanner.hasNextInt()) {
            System.out.println("Erro: digite um número válido.");
            scanner.next(); // descarta a entrada inválida
            System.out.print("Tente novamente: ");
        }
        int valor = scanner.nextInt();
        scanner.nextLine(); // limpa o \n restante do buffer
        return valor;
    }

    private static String lerNomeValido(Scanner scanner) {
        String nome;
        while (true) {
            System.out.print("Digite seu nome: ");
            nome = scanner.nextLine().trim();

            if (nome.isEmpty()) {
                System.out.println("Erro: o nome não pode ser vazio.");
            } else if (!nome.matches("[A-Za-zÀ-ÿ' -]+")) {
                System.out.println("Erro: o nome deve conter apenas letras e espaços.");
            } else {
                break;
            }
        }
        return nome;
    }

    private static String lerEmailValido(Scanner scanner) {
        String email;
        String regexEmail = "^[\\w.+-]+@[\\w-]+\\.[a-zA-Z]{2,}$";

        while (true) {
            System.out.print("Digite seu email: ");
            email = scanner.nextLine().trim();

            if (!email.matches(regexEmail)) {
                System.out.println("Erro: email inválido. Exemplo: nome@dominio.com");
            } else {
                break;
            }
        }
        return email;
    }

    private static int lerIdadeValida(Scanner scanner) {
        int idade;
        while (true) {
            System.out.print("Digite sua idade: ");

            if (!scanner.hasNextInt()) {
                System.out.println("Erro: digite um número válido.");
                scanner.next(); 
                continue;
            }

            idade = scanner.nextInt();
            scanner.nextLine(); 

            if (idade < 0 || idade > 130) {
                System.out.println("Erro: idade deve estar entre 0 e 130.");
            } else {
                break;
            }
        }
        return idade;
    }
}