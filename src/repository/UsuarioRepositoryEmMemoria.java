package repository;

import model.Usuario;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

/**
 * Implementação em memória. Os dados são perdidos ao encerrar o programa;
 * troque por uma implementação com JDBC/JPA quando for adicionar persistência real.
 */
public class UsuarioRepositoryEmMemoria implements UsuarioRepository {

    private final Map<Integer, Usuario> usuarios = new LinkedHashMap<>();

    @Override
    public Usuario salvar(Usuario usuario) {
        usuarios.put(usuario.getId(), usuario);
        return usuario;
    }

    @Override
    public List<Usuario> listarTodos() {
        return new ArrayList<>(usuarios.values());
    }

    @Override
    public Optional<Usuario> buscarPorId(int id) {
        return Optional.ofNullable(usuarios.get(id));
    }

    @Override
    public boolean remover(int id) {
        return usuarios.remove(id) != null;
    }
}
