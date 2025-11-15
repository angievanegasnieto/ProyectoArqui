package rutaslogisticas.admin;

import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import rutaslogisticas.Repository.UserRepository;
import rutaslogisticas.entity.Role;
import rutaslogisticas.entity.User;

import java.util.List;

@Service
public class AdminUserService {

    private final UserRepository repo;
    private final PasswordEncoder encoder;

    public AdminUserService(UserRepository repo, PasswordEncoder encoder) {
        this.repo = repo;
        this.encoder = encoder;
    }

    public List<UserListItem> list() {
        return repo.findAll()
                .stream()
                .map(UserListItem::from)                     // <-- usa el from(u)
                .toList();
    }

    public UserListItem create(UserUpsertRequest req) {
        if (repo.existsByEmail(req.getEmail()))
            throw new IllegalArgumentException("El correo ya está registrado");

        User u = new User();
        u.setName(req.getName());
        u.setEmail(req.getEmail());
        u.setPassword(encoder.encode(req.getPassword()));
        u.setRole(req.getRole() != null ? req.getRole() : Role.OPERADOR);
        if (req.getEstadoUsuario() != null) u.setEstadoUsuario(req.getEstadoUsuario());

        u = repo.save(u);
        return UserListItem.from(u);                          // <-- incluye estadoUsuario
    }

    public void resetPassword(Long id, String password) {
        User user = repo.findById(id).orElseThrow();
        user.setPassword(encoder.encode(password));
        repo.save(user);
    }

    public UserListItem update(Long id, UserUpsertRequest req) {
        User u = repo.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Usuario no existe"));

        if (repo.existsByEmailAndIdNot(req.getEmail(), id))
            throw new IllegalArgumentException("El correo ya está registrado");

        if (req.getName() != null) u.setName(req.getName());
        if (req.getEmail() != null) u.setEmail(req.getEmail());
        if (req.getPassword() != null && !req.getPassword().isBlank()) {
            u.setPassword(encoder.encode(req.getPassword()));
        }
        if (req.getRole() != null) u.setRole(req.getRole());
        if (req.getEstadoUsuario() != null) u.setEstadoUsuario(req.getEstadoUsuario());

        u = repo.save(u);
        return UserListItem.from(u);                          // <-- incluye estadoUsuario
    }

    public void delete(Long id) {
        if (!repo.existsById(id)) throw new IllegalArgumentException("Usuario no existe");
        repo.deleteById(id);
    }
}

