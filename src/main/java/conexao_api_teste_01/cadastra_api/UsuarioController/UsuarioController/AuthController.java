package conexao_api_teste_01.cadastra_api.UsuarioController.UsuarioController;



import java.util.Map;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.http.HttpStatus;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;

import conexao_api_teste_01.cadastra_api.UsuarioController.DTO.AcessDTO;
import conexao_api_teste_01.cadastra_api.UsuarioController.DTO.AuthenticationDTO;
import conexao_api_teste_01.cadastra_api.UsuarioController.Security.Validacao_JWT.JwtUtils;
import conexao_api_teste_01.cadastra_api.UsuarioController.UsuarioService.UserDetailsImpl;

@CrossOrigin
@RestController
@RequestMapping("/auth")
public class AuthController {

    @Autowired
    private AuthenticationManager authenticationManager;

    @Autowired
    private JwtUtils jwtUtils;

    @PostMapping("/login")
    public ResponseEntity<?> login(@RequestBody AuthenticationDTO authDto) {
        try {
            Authentication authentication = authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(authDto.getUsername(), authDto.getPassword())
            );
    
            SecurityContextHolder.getContext().setAuthentication(authentication);
    
            UserDetailsImpl userDetails = (UserDetailsImpl) authentication.getPrincipal();
            String jwt = jwtUtils.generateTokenFromUserDetailsImpl(userDetails);
    
            // ✅ Usando AcessDTO para retornar token e username
            AcessDTO response = new AcessDTO(jwt, userDetails.getUsername());
    
            return ResponseEntity.ok(response);
    
        } catch (BadCredentialsException e) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                                 .body(new AcessDTO("Falha na autenticação: " + e.getMessage()));
        }
    }

    @GetMapping("/validarToken")
public ResponseEntity<?> validarToken(@RequestHeader("Authorization") String authHeader) {
    try {
        // Remove o prefixo "Bearer "
        String token = authHeader.replace("Bearer ", "");

        if (jwtUtils.validateJwtToken(token)) {
            return ResponseEntity.ok("Token válido.");
        } else {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body("Token inválido.");
        }
    } catch (Exception e) {
        return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body("Erro ao validar o token: " + e.getMessage());
    }
}



}