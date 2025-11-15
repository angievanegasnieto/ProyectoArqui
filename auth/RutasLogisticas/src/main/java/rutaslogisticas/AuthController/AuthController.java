package rutaslogisticas.AuthController;

import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.*;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;
import rutaslogisticas.Auth.AuthResponse;
import rutaslogisticas.AuthService.AuthService;
import rutaslogisticas.Login.LoginRequest;
import rutaslogisticas.Register.RegisterRequest;
import rutaslogisticas.View.UserView;
import rutaslogisticas.entity.User;

import java.util.Map;

@RestController
@RequestMapping("/auth")
public class AuthController {

  private final AuthenticationManager authManager;
  private final AuthService authService;

  public AuthController(AuthenticationManager am, AuthService as) {
    this.authManager = am;
    this.authService = as;
  }

  // --------------------- REGISTRO ---------------------
  @PostMapping("/register")
  public ResponseEntity<?> register(@Valid @RequestBody RegisterRequest reg) {
    try {
      User u = authService.register(reg);
      String token = authService.createToken(u);
      return ResponseEntity.status(201).body(new AuthResponse(
        new UserView(u.getId(), u.getName(), u.getEmail(), u.getRole().name()), token)
      );
    } catch (IllegalArgumentException e) {
      return ResponseEntity.status(409).body(Map.of("error", e.getMessage()));
    } catch (DisabledException e) {
      return ResponseEntity.status(HttpStatus.FORBIDDEN).body(Map.of("error", e.getMessage()));
    }
  }

  // --------------------- LOGIN ---------------------
  @PostMapping("/login")
  public ResponseEntity<?> login(@Valid @RequestBody LoginRequest req) {
    try {
      Authentication auth = authManager.authenticate(
        new UsernamePasswordAuthenticationToken(req.email, req.password)
      );

      User u = authService.getByEmail(auth.getName());
      String token = authService.createToken(u);

      return ResponseEntity.ok(new AuthResponse(
        new UserView(u.getId(), u.getName(), u.getEmail(), u.getRole().name()), token)
      );

    } catch (DisabledException e) {
      // 👇 Usuario inhabilitado
      return ResponseEntity.status(HttpStatus.FORBIDDEN)
              .body(Map.of("error", e.getMessage()));
    } catch (BadCredentialsException e) {
      // 👇 Contraseña incorrecta
      return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
              .body(Map.of("error", "Credenciales inválidas"));
    } catch (Exception e) {
      // 👇 Cualquier otro error inesperado
      return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
              .body(Map.of("error", "Error interno en el servidor"));
    }
  }

  // --------------------- PERFIL ---------------------
  @GetMapping("/me")
  public ResponseEntity<?> me(Authentication authentication) {
    if (authentication == null)
      return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(Map.of("error", "No autenticado"));

    User u = authService.getByEmail(authentication.getName());
    return ResponseEntity.ok(new UserView(u.getId(), u.getName(), u.getEmail(), u.getRole().name()));
  }
}
