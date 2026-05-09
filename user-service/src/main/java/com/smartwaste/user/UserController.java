package com.smartwaste.user;

import jakarta.validation.Valid;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import java.util.List;
import java.util.Map;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

@RestController
@RequestMapping("/api/users")
@CrossOrigin
public class UserController {
    private final UserRepository repository;

    public UserController(UserRepository repository) {
        this.repository = repository;
    }

    @GetMapping
    public List<AppUser> allUsers() {
        return repository.findAll();
    }

    @GetMapping("/{id}")
    public AppUser userById(@PathVariable("id") Long id) {
        return repository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "User not found"));
    }

    @PostMapping("/signup")
    @ResponseStatus(HttpStatus.CREATED)
    public AppUser signup(@Valid @RequestBody UserRequest request) {
        repository.findByEmail(request.email()).ifPresent(user -> {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Email already exists");
        });
        AppUser user = new AppUser();
        apply(user, request);
        return repository.save(user);
    }

    @PostMapping("/login")
    public Map<String, Object> login(@Valid @RequestBody LoginRequest request) {
        AppUser user = repository.findByEmail(request.email())
                .filter(candidate -> candidate.getPassword().equals(request.password()))
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Invalid credentials"));
        return Map.of(
                "token", "demo-token-" + user.getRole().name().toLowerCase() + "-" + user.getId(),
                "user", user
        );
    }

    @PutMapping("/{id}")
    public AppUser update(@PathVariable("id") Long id, @Valid @RequestBody UserRequest request) {
        AppUser user = userById(id);
        apply(user, request);
        return repository.save(user);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable("id") Long id) {
        repository.deleteById(id);
    }

    private void apply(AppUser user, UserRequest request) {
        user.setName(request.name());
        user.setEmail(request.email());
        user.setPassword(request.password());
        user.setArea(request.area());
        user.setPhone(request.phone());
        user.setRole(request.role());
    }

    public record UserRequest(
            @NotBlank String name,
            @Email @NotBlank String email,
            @NotBlank String password,
            @NotBlank String area,
            @NotBlank String phone,
            UserRole role
    ) {
    }

    public record LoginRequest(@Email @NotBlank String email, @NotBlank String password) {
    }
}
