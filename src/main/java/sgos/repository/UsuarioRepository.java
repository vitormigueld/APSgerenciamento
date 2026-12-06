package sgos.repository;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import sgos.model.Usuario;

public interface UsuarioRepository extends JpaRepository<Usuario, Long> {
    Optional<Usuario> findByEmailAndSenha(String email, String senha);

    boolean existsByEmail(String emailLimpo);
}