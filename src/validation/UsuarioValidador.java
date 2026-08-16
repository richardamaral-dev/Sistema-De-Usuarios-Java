package validation;

/**
 * Regras de validação de dados de usuário, isoladas de qualquer
 * mecanismo de entrada (Scanner, HTTP, etc.) para permitir testes unitários.
 */
public final class UsuarioValidador {

    private static final String REGEX_NOME = "[A-Za-zÀ-ÿ' -]+";
    private static final String REGEX_EMAIL = "^[\\w.+-]+@[\\w-]+\\.[a-zA-Z]{2,}$";
    private static final int IDADE_MINIMA = 0;
    private static final int IDADE_MAXIMA = 130;

    private UsuarioValidador() {
    }

    public static boolean nomeValido(String nome) {
        return nome != null && !nome.trim().isEmpty() && nome.trim().matches(REGEX_NOME);
    }

    public static boolean emailValido(String email) {
        return email != null && email.trim().matches(REGEX_EMAIL);
    }

    public static boolean idadeValida(int idade) {
        return idade >= IDADE_MINIMA && idade <= IDADE_MAXIMA;
    }
}
