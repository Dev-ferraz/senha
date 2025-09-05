package conexao_api_teste_01.cadastra_api.UsuarioController.UsuarioService;

import java.time.Instant;
import java.util.List;
import java.util.Optional;
import java.util.Random;
import java.util.UUID;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import conexao_api_teste_01.cadastra_api.UsuarioController.DTO.UsuarioDTO;
import conexao_api_teste_01.cadastra_api.UsuarioController.UsuarioEntity.ResetSenhaToken;
import conexao_api_teste_01.cadastra_api.UsuarioController.UsuarioEntity.UsuarioEntity;
import conexao_api_teste_01.cadastra_api.UsuarioController.UsuarioEntity.UsuarioVerificadorEntity;
import conexao_api_teste_01.cadastra_api.UsuarioController.UsuarioEntity.TipoSituacaoUsuario.TipoSituacaoUsuario;
import conexao_api_teste_01.cadastra_api.UsuarioController.UsuarioRepository.ResetSenhaTokenRepository;
import conexao_api_teste_01.cadastra_api.UsuarioController.UsuarioRepository.UsuarioRepository;
import conexao_api_teste_01.cadastra_api.UsuarioController.UsuarioRepository.UsuarioVerificadorRepository;
import jakarta.transaction.Transactional;
import lombok.extern.slf4j.Slf4j;

@Service
@Slf4j
public class UsuarioService {

    private static final long TOKEN_EXPIRACAO_SEGUNDOS = 60 * 30; // 30 minutos

    @Autowired
    private UsuarioRepository usuarioRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @Autowired
    private EmailService emailService;

    @Autowired
    private UsuarioVerificadorRepository usuarioVerificadorRepository;

    @Autowired
    private ResetSenhaTokenRepository resetSenhaTokenRepository;

    public List<UsuarioEntity> listaTodos() {
        return (List<UsuarioEntity>) usuarioRepository.findAll();
    }






    public void inserirNovoUsuario(UsuarioDTO usuario) {
    UsuarioEntity usuarioEntity = new UsuarioEntity(usuario);
    usuarioEntity.setSenha(passwordEncoder.encode(usuario.getSenha()));
    usuarioEntity.setSituacao(TipoSituacaoUsuario.PENDENTE);
    usuarioEntity = usuarioRepository.save(usuarioEntity);

    UsuarioVerificadorEntity verificador = new UsuarioVerificadorEntity();
    verificador.setUsuario(usuarioEntity);

    // Gera código numérico aleatório de 6 dígitos
    String codigoNumerico = gerarCodigoNumerico(6);
    verificador.setUuid(codigoNumerico);  // pode manter o campo uuid como String para guardar o número

    verificador.setDataExpiracao(Instant.now().plusMillis(900000)); // 15 minutos
    usuarioVerificadorRepository.save(verificador);

    try {
        usuarioEntity.setCodigoValidacao(codigoNumerico);
        usuarioRepository.save(usuarioEntity);
    } catch (Exception e) {
        log.warn("Erro ao armazenar o código de validação.", e);
    }

    enviarEmailDeConfirmacao(usuario.getEmail(), codigoNumerico);
    log.info("Usuário verificador salvo e email enviado para: {}", usuario.getEmail());
}

// Novo método para gerar código numérico com n dígitos
private String gerarCodigoNumerico(int length) {
    Random random = new Random();
    StringBuilder sb = new StringBuilder();
    for (int i = 0; i < length; i++) {
        sb.append(random.nextInt(10));  // 0-9
    }
    return sb.toString();
}

private void enviarEmailDeConfirmacao(String email, String codigoValidacao) {
    try {
        String mensagem = String.format(
            "Olá,\n\n" +
            "Cadastro em nosso sistema mania_a3d foi realizado com sucesso.\n\n" +
            "Seu código de validação é:\n\n" +
            "==============================\n" +
            "%s\n" +
            "==============================\n\n" +
            "[ Copiar código manualmente ]\n" +
            "Pressione Ctrl+C ou clique com o botão direito e escolha \"Copiar\".\n\n" +
            "Se você não realizou este cadastro, apenas ignore este e-mail.\n\n" +
            "Atenciosamente,\n" +
            "Equipe mania_a3d",
            codigoValidacao
        );

        emailService.enviarEmailTexto(email, "Confirmação de Cadastro", mensagem);
        log.info("E-mail de confirmação enviado para: {}", email);
    } catch (Exception e) {
        log.error("Erro ao enviar email para: {}", email, e);
        throw new RuntimeException("Erro ao enviar email de confirmação.");
    }
}



    public Optional<UsuarioEntity> buscarPorId(Long id) {
        return usuarioRepository.findById(id);
    }

    public ResponseEntity<String> verificarCadastro(String uuid) {
        UsuarioVerificadorEntity usuarioVerificacao = usuarioVerificadorRepository.findByUuid(uuid)
            .orElseThrow(() -> new IllegalArgumentException("Usuário não encontrado ou já verificado"));

        log.info("Verificando usuário: UUID={}, Expiração={}", usuarioVerificacao.getUuid(), usuarioVerificacao.getDataExpiracao());

        if (usuarioVerificacao.getDataExpiracao().isAfter(Instant.now())) {
            UsuarioEntity usuario = usuarioVerificacao.getUsuario();
            usuario.setSituacao(TipoSituacaoUsuario.ATIVO);
            usuarioRepository.save(usuario);
            usuarioVerificadorRepository.delete(usuarioVerificacao);
            log.info("Usuário {} ativado com sucesso!", usuario.getId());
            return ResponseEntity.ok("Usuário Verificado");
        } else {
            usuarioVerificadorRepository.delete(usuarioVerificacao);
            log.warn("Código expirado para UUID: {}", uuid);
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body("Código expirado, solicite um novo.");
        }
    }

    public UsuarioEntity inserir(UsuarioEntity usuario) {
        usuario.setSenha(passwordEncoder.encode(usuario.getSenha()));
        return usuarioRepository.save(usuario);
    }

    public UsuarioEntity alterar(Long id, UsuarioEntity usuarioAtualizado) {
        return usuarioRepository.findById(id)
            .map(usuario -> {
                usuario.setNome(usuarioAtualizado.getNome());
                usuario.setLogin(usuarioAtualizado.getLogin());
                usuario.setEmail(usuarioAtualizado.getEmail());
                usuario.setSenha(passwordEncoder.encode(usuarioAtualizado.getSenha()));
                return usuarioRepository.save(usuario);
            })
            .orElseThrow(() -> new IllegalArgumentException("Usuário não encontrado com o ID: " + id));
    }

    public void excluir(Long id) {
        usuarioRepository.deleteById(id);
    }

    public UsuarioEntity login(String username, String password) throws BadCredentialsException {
        UsuarioEntity usuario = usuarioRepository.findByLogin(username)
                .orElseThrow(() -> new BadCredentialsException("Usuário não encontrado"));

        if (!passwordEncoder.matches(password, usuario.getSenha())) {
            throw new BadCredentialsException("Senha incorreta");
        }

        return usuario;
    }



@Transactional
public void solicitarResetSenha(String email) {
    Optional<UsuarioEntity> usuarioOpt = usuarioRepository.findByEmail(email);
    if (!usuarioOpt.isPresent()) {
        log.warn("Solicitação de reset para e-mail inexistente: {}", email);
        throw new IllegalArgumentException("Email não cadastrado");
    }

    UsuarioEntity usuario = usuarioOpt.get();

    // Verifica se já existe um token válido para esse usuário
    Optional<ResetSenhaToken> tokenExistenteOpt = resetSenhaTokenRepository
        .findAllByUsuarioAndDataExpiracaoAfter(usuario, Instant.now())
        .stream()
        .findFirst();

    if (tokenExistenteOpt.isPresent()) {
        log.info("Token válido já existe para usuário {}", usuario.getId());
        throw new IllegalStateException("Um link de redefinição já foi enviado para esse e-mail. Verifique sua caixa de entrada.");
    }

    // Limpa tokens antigos antes de salvar um novo
    resetSenhaTokenRepository.deleteAllByUsuario(usuario);

    ResetSenhaToken token = new ResetSenhaToken();
    token.setToken(UUID.randomUUID().toString());
    token.setUsuario(usuario);
    token.setDataExpiracao(Instant.now().plusSeconds(TOKEN_EXPIRACAO_SEGUNDOS));

    resetSenhaTokenRepository.save(token);

    String url = "http://localhost:8080/Components_html/redefinir_senha_nova.html?token=" + token.getToken();
    String mensagem = String.format(
        "Olá %s,\n\nClique no link abaixo para redefinir sua senha:\n%s\n\nEste link expira em 10 minutos.\n\n" +
        "Em caso de dúvidas para redefinição de senha, entre em contato: maniaa3d@gmail.com\n\nEquipe mania_a3d",
        usuario.getNome(), url
    );

    emailService.enviarEmailTexto(email, "Redefinição de Senha - mania_a3d", mensagem);
}





@Transactional
public void redefinirSenha(String token, String novaSenha) {
    if (novaSenha == null || novaSenha.trim().isEmpty()) {
        throw new IllegalArgumentException("A nova senha não pode estar vazia.");
    }

    // Busca o token no banco
    ResetSenhaToken tokenEntity = resetSenhaTokenRepository.findByToken(token)
        .orElseThrow(() -> new IllegalArgumentException("Token inválido ou expirado."));

    // Verifica expiração
    if (tokenEntity.getDataExpiracao().isBefore(Instant.now())) {
        resetSenhaTokenRepository.delete(tokenEntity);
        throw new IllegalArgumentException("Token expirado. Solicite um novo link.");
    }

    // Atualiza a senha do usuário
    UsuarioEntity usuario = tokenEntity.getUsuario();
    usuario.setSenha(passwordEncoder.encode(novaSenha));
    usuarioRepository.save(usuario);

    // Limpa todos os tokens antigos desse usuário
    resetSenhaTokenRepository.deleteAllByUsuario(usuario);

    log.info("Senha redefinida com sucesso para o usuário ID {}", usuario.getId());
}












    
}


