package conexao_api_teste_01.cadastra_api.UsuarioController.UsuarioRepository;

import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import conexao_api_teste_01.cadastra_api.UsuarioController.UsuarioEntity.UsuarioEntity;

public interface UsuarioRepository extends JpaRepository<UsuarioEntity, Long> {
    boolean existsByLogin(String login);
    boolean existsByEmail(String email);
    Optional<UsuarioEntity> findByLogin(String login);
    Optional<UsuarioEntity> findByNomeAndLogin(String nome, String login);
    Optional<UsuarioEntity> findByEmail(String email);
    Optional<UsuarioEntity> findByEmailIgnoreCase(String email);
}
