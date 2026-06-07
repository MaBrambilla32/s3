package com.minimarket;

import com.minimarket.security.service.CustomUserDetailsService;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.Bean;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;

@SpringBootApplication
public class MinimarketApplication {

    public static void main(String[] args) {
        SpringApplication.run(MinimarketApplication.class, args);
    }

    @Bean
    CommandLineRunner forzarUsuarioAdmin(JdbcTemplate jdbcTemplate) {
        return args -> {
            BCryptPasswordEncoder encoder = new BCryptPasswordEncoder();
            String hash = encoder.encode("admin");
            
            // Limpiamos datos viejos para evitar choques
            jdbcTemplate.execute("DELETE FROM usuario_roles");
            jdbcTemplate.execute("DELETE FROM usuario");
            jdbcTemplate.execute("DELETE FROM rol");

            // Insertamos directamente en tu Base de Datos
            jdbcTemplate.execute("INSERT INTO rol (id, nombre) VALUES (1, 'ROLE_ADMIN')");
            jdbcTemplate.execute("INSERT INTO usuario (id, username, password) VALUES (1, 'admin', '" + hash + "')");
            jdbcTemplate.execute("INSERT INTO usuario_roles (usuario_id, rol_id) VALUES (1, 1)");
            
            System.out.println("✅ ¡Usuario 'admin' con contraseña 'admin' insertado con ÉXITO por código!");
        };
    }
}