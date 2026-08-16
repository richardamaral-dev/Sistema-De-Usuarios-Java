package service;

public class UsuarioNaoEncontradoException extends RuntimeException {

    public UsuarioNaoEncontradoException(int id) {
        super("Usuário com ID " + id + " não encontrado.");
    }
}
