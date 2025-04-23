package hello;

import configuration.SecurityConfig;
import controllers.LoginController;
import controllers.RegisterUserController;
import controllers.UserManagementController;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import persistence.DataInitializer;
import repositories.Jpa.JpaUserRepository;
import repositories.RepositoryManager;
import services.AuthenticationService;
import services.AuthorizationService;
import services.CustomUserDetailsService;
import ui.LoginUI;
import ui.MainMenuUI;
import ui.UserManagementUI;

import java.io.FileInputStream;
import java.io.IOException;
import java.util.logging.LogManager;

@SpringBootApplication
public class LumiFusionApplication {

    public static void main(String[] args) throws Exception {
        enableFileLogs();


        RepositoryManager manager = RepositoryManager.getInstance();
        // Repositórios
        JpaUserRepository userRepository = manager.getUserRepository();

        // Password Encoder e UserDetailsService
        PasswordEncoder passwordEncoder = new BCryptPasswordEncoder();
        CustomUserDetailsService userDetailsService = new CustomUserDetailsService(userRepository);

        SecurityConfig securityConfig = new SecurityConfig(userDetailsService, userRepository, passwordEncoder);

        // Authentication Service e Authorization Service
        AuthenticationService authenticationService = securityConfig.configureAuthentication();
        AuthorizationService authorizationService = securityConfig.configureAuthorization();

        // Inicialização de dados
        DataInitializer dataInitializer = new DataInitializer(userRepository, passwordEncoder);
        dataInitializer.run();


        RegisterUserController registerUserController = new RegisterUserController(userRepository, authenticationService, authorizationService, passwordEncoder);
        UserManagementController userManagementController = new UserManagementController(userRepository, authenticationService, authorizationService);
        UserManagementUI userManagementUI = new UserManagementUI(userManagementController, registerUserController, passwordEncoder);

        MainMenuUI mainMenuUI = new MainMenuUI(authenticationService, userManagementUI);

        // Iniciando a aplicação
        LoginController loginController = new LoginController(authenticationService, mainMenuUI);
        LoginUI loginUI = new LoginUI(loginController, authenticationService);

        loginUI.showCommandMenu();

    }

    private static void enableFileLogs() {
        // Este try catch serve para não mostrar alertas desnecessários do jakarta/db.
        try {
            FileInputStream configFile = new FileInputStream("shodrone.app1/src/main/resources/logging.properties");
            LogManager.getLogManager().readConfiguration(configFile);
        } catch (IOException ex) {
            System.out.println("Erro ao carregar configuração de logging: " + ex.getMessage());
        }
    }

}
