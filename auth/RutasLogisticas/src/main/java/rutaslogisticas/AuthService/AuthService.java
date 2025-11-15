package rutaslogisticas.AuthService;

import org.springframework.security.authentication.DisabledException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import rutaslogisticas.JwtUtil.JwtUtil;
import rutaslogisticas.Register.RegisterRequest;
import rutaslogisticas.Repository.UserRepository;
import rutaslogisticas.entity.Role;
import rutaslogisticas.entity.User;

@Service
public class AuthService {
  private final UserRepository repo;
  private final PasswordEncoder encoder;
  private final JwtUtil jwt;

  public AuthService(UserRepository repo, PasswordEncoder encoder, JwtUtil jwt) {
    this.repo = repo;
    this.encoder = encoder;
    this.jwt = jwt;
  }

  /** Registro normal (solo ADMIN puede crear usuarios nuevos desde frontend) */
  public User register(RegisterRequest req) {
    if (repo.existsByEmail(req.getEmail())) {
      throw new IllegalArgumentException("Email ya registrado");
    }

    User u = new User();
    u.setName(req.getName());
    u.setEmail(req.getEmail());
    u.setPassword(encoder.encode(req.getPassword()));
    u.setRole(req.getRole() != null ? req.getRole() : Role.OPERADOR);
    u.setEstadoUsuario(true); // ✅ por defecto habilitado al registrar
    return repo.save(u);
  }

  /** Genera token JWT solo si el usuario está habilitado */
  public String createToken(User u) {
    // 🔒 Bloquear login si el usuario está inhabilitado
    if (!u.isEstadoUsuario()) {
      throw new DisabledException("La cuenta está inhabilitada. Contacte al administrador.");
    }

    return jwt.generateToken(u.getEmail(), u.getRole().name());
  }

  /** Devuelve el usuario por email, lanza error si no existe */
  public User getByEmail(String email) {
    User user = repo.findByEmail(email)
        .orElseThrow(() -> new IllegalArgumentException("Usuario no encontrado"));

    // 🔒 Bloquear obtención si el usuario está inhabilitado
    if (!user.isEstadoUsuario()) {
      throw new DisabledException("La cuenta está inhabilitada.");
    }

    return user;
  }
}



