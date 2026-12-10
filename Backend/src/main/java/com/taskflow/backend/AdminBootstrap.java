package com.taskflow.backend;

import com.taskflow.backend.service.AdminBootstrapService;
import java.io.Console;
import java.util.Arrays;
import java.util.Map;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.WebApplicationType;
import org.springframework.context.ConfigurableApplicationContext;

/** One-time local console tool; it never starts an HTTP server. */
public final class AdminBootstrap {
    private AdminBootstrap() {}

    public static void main(String[] args) {
        Console console = System.console();
        if (console == null) {
            System.err.println("Ejecuta esta herramienta desde una terminal interactiva.");
            System.exit(1);
        }
        char[] databasePassword = null;
        char[] password = null;
        char[] confirmation = null;
        boolean failed = false;
        try {
            String userIdInput = console.readLine("ID del integrante administrador: ");
            Long userId = Long.valueOf(userIdInput.strip());
            String email = console.readLine("Correo de acceso del administrador: ");
            password = console.readPassword("Nueva contraseña de TaskFlow (mínimo 12 caracteres): ");
            confirmation = console.readPassword("Repite la contraseña de TaskFlow: ");
            if (password == null || confirmation == null || !Arrays.equals(password, confirmation)) {
                throw new IllegalArgumentException("Las contraseñas no coinciden.");
            }
            String databaseUser = console.readLine("Usuario de PostgreSQL: ");
            databasePassword = console.readPassword("Contraseña de PostgreSQL: ");
            if (databasePassword == null) throw new IllegalArgumentException("Falta la contraseña de PostgreSQL.");
            System.setProperty("spring.datasource.username", databaseUser);
            System.setProperty("spring.datasource.password", new String(databasePassword));
            SpringApplication application = new SpringApplication(BackendApplication.class);
            application.setWebApplicationType(WebApplicationType.NONE);
            application.setDefaultProperties(Map.of("spring.devtools.restart.enabled", "false"));
            application.setLogStartupInfo(false);
            try (ConfigurableApplicationContext context = application.run()) {
                context.getBean(AdminBootstrapService.class)
                        .createFirstAdmin(userId, email, new String(password));
                console.printf("Cuenta administradora creada correctamente.%n");
            }
        } catch (Exception exception) {
            System.err.println("No se pudo crear la cuenta. Revisa el ID, los datos y que no exista ya una cuenta.");
            failed = true;
        } finally {
            if (databasePassword != null) Arrays.fill(databasePassword, '\0');
            if (password != null) Arrays.fill(password, '\0');
            if (confirmation != null) Arrays.fill(confirmation, '\0');
            System.clearProperty("spring.datasource.username");
            System.clearProperty("spring.datasource.password");
        }
        if (failed) System.exit(1);
    }
}
