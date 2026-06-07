package com.minimarket.controller;

import com.minimarket.entity.Usuario;
import com.minimarket.entity.Rol;
import com.minimarket.repository.UsuarioRepository; // Asegúrate de importar tu repositorio
import com.minimarket.repository.RolRepository;     // Asegúrate de importar tu repositorio de roles
import com.minimarket.security.util.JwtUtil;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.crypto.password.PasswordEncoder; // Inyección para encriptar
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;

@RestController
@RequestMapping("/api/v2/auth")
public class AuthController {

    @Autowired
    private AuthenticationManager authenticationManager;

    @Autowired
    private JwtUtil jwtUtil;

    @Autowired
    private PasswordEncoder passwordEncoder; // 👈 Clave para encriptar bien las contraseñas

    @Autowired
    private UsuarioRepository usuarioRepository;

    @Autowired
    private RolRepository rolRepository;

    @PostMapping("/login")
    public Map<String, String> login(@RequestBody Map<String, String> loginRequest) {
        String username = loginRequest.get("username");
        String password = loginRequest.get("password");

        System.out.println("====== INTENTO DE LOGIN ======");
        System.out.println("Usuario recibido: " + username);
        System.out.println("Contraseña recibida: " + (password != null ? "***" : "null"));

        try {
            // 1. Validar las credenciales en la Base de Datos
            System.out.println("→ Enviando credenciales al AuthenticationManager...");
            Authentication authentication = authenticationManager.authenticate(
                    new UsernamePasswordAuthenticationToken(username, password)
            );
            System.out.println("✓ ¡Autenticación exitosa en Base de Datos!");

            // 2. Si es válido, obtener los detalles del usuario
            UserDetails userDetails = (UserDetails) authentication.getPrincipal();
            
            // Obtenemos el primer rol disponible
            String rol = userDetails.getAuthorities().stream()
                    .findFirst()
                    .map(auth -> auth.getAuthority())
                    .orElse("ROLE_USER");
            System.out.println("✓ Rol del usuario detectado: " + rol);

            // 3. Generar el Token JWT
            System.out.println("→ Generando Token JWT...");
            String token = jwtUtil.generateToken(userDetails.getUsername(), rol);
            System.out.println("✓ ¡Token generado con éxito!");

            // 4. Responder al cliente con el token
            Map<String, String> response = new HashMap<>();
            response.put("token", token);
            return response;

        } catch (BadCredentialsException e) {
            System.out.println("❌ ERROR: Contraseña incorrecta o usuario no encontrado ('Bad Credentials').");
            throw e;
        } catch (Exception e) {
            System.out.println("❌ ERROR INESPERADO EN EL LOGIN: " + e.getMessage());
            e.printStackTrace();
            throw e;
        }
    }

    // 🆕 NUEVO ENDPOINT DE REGISTRO
    @PostMapping("/register")
    public ResponseEntity<?> registrar(@RequestBody Map<String, String> registerRequest) {
        String username = registerRequest.get("username");
        String password = registerRequest.get("password");

        System.out.println("====== INTENTO DE REGISTRO ======");
        System.out.println("Usuario a registrar: " + username);

        // 1. Validar si el usuario ya existe en la BD
        if (usuarioRepository.existsByUsername(username)) {
            return ResponseEntity.badRequest().body(Map.of("mensaje", "Error: El nombre de usuario ya está en uso."));
        }

        try {
            // 2. Crear nuevo objeto Usuario
            Usuario nuevoUsuario = new Usuario();
            nuevoUsuario.setUsername(username);

            // 3. Encriptar la contraseña usando el BCrypt oficial del sistema
            String passwordEncriptada = passwordEncoder.encode(password);
            nuevoUsuario.setPassword(passwordEncriptada);
            System.out.println("✓ Contraseña encriptada correctamente con BCrypt.");

            // 4. Buscar el ROLE_CLIENTE en la base de datos para asignárselo
            Rol rolCliente = rolRepository.findByNombre("ROLE_CLIENTE")
                    .orElseThrow(() -> new RuntimeException("Error: El rol ROLE_CLIENTE no fue encontrado en la base de datos."));
            
            Set<Rol> roles = new HashSet<>();
            roles.add(rolCliente);
            nuevoUsuario.setRoles(roles);

            // 5. Guardar el usuario de forma definitiva
            usuarioRepository.save(nuevoUsuario);
            System.out.println("✓ ¡Usuario '" + username + "' guardado con éxito en la Base de Datos!");

            return ResponseEntity.ok(Map.of("mensaje", "¡Usuario registrado exitosamente con ROLE_CLIENTE!"));

        } catch (Exception e) {
            System.out.println("❌ ERROR AL REGISTRAR USUARIO: " + e.getMessage());
            return ResponseEntity.internalServerError().body(Map.of("mensaje", "Error interno al procesar el registro."));
        }
    }
}