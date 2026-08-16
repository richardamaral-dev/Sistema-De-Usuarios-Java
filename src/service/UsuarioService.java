package service;

import model.Usuario;
import repository.UsuarioRepository;
import validation.UsuarioValidador;

import java.util.List;
import java.util.concurrent.atomic.AtomicInteger;

/**
 * Regras de negócio do cadastro de usuários, independentes de como
 * os dados chegam (CLI hoje, poderia ser HTTP amanhã).
 */
public class UsuarioService {

    private final UsuarioRepository repository;
    private final AtomicInteger proximoId = new AtomicInteger(1);

    public UsuarioService(UsuarioRepository repository) {
        this.repository = repository;
    }

    public Usuario cadastrar(String nome, String email, int idade) {
        if (!UsuarioValidador.nomeValido(nome)) {
            throw new IllegalArgumentException("Nome inválido.");
        }
        if (!UsuarioValidador.emailValido(email)) {
            throw new IllegalArgumentException("Email inválido.");
        }
        if (!UsuarioValidador.idadeValida(idade)) {
            throw new IllegalArgumentException("Idade inválida.");
        }

        Usuario usuario = new Usuario(proximoId.getAndIncrement(), nome, email, idade);
        return repository.salvar(usuario);
    }

    public List<Usuario> listarTodos() {
        return repository.listarTodos();
    }

    public Usuario buscarPorId(int id) {
        return repository.buscarPorId(id)
                .orElseThrow(() -> new UsuarioNaoEncontradoException(id));
    }

    public Usuario editarNome(int id, String novoNome) {
        if (!UsuarioValidador.nomeValido(novoNome)) {
            throw new IllegalArgumentException("Nome inválido.");
        }
        Usuario usuario = buscarPorId(id);
        usuario.setNome(novoNome);
        return usuario;
    }

    public Usuario editarEmail(int id, String novoEmail) {
        if (!UsuarioValidador.emailValido(novoEmail)) {
            throw new IllegalArgumentException("Email inválido.");
        }
        Usuario usuario = buscarPorId(id);
        usuario.setEmail(novoEmail);
        return usuario;
    }

    public Usuario editarIdade(int id, int novaIdade) {
        if (!UsuarioValidador.idadeValida(novaIdade)) {
            throw new IllegalArgumentException("Idade inválida.");
        }
        Usuario usuario = buscarPorId(id);
        usuario.setIdade(novaIdade);
        return usuario;
    }

    public void remover(int id) {
        if (!repository.remover(id)) {
            throw new UsuarioNaoEncontradoException(id);
        }
    }
}
