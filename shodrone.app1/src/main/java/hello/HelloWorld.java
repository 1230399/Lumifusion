package hello;

import controller.AuthController;
import controller.UserManagementController;
import domain.users.Role;
import domain.users.User;
import domain.valueObjects.Email;
import domain.valueObjects.Password;
import gui.MenuUI;
import repository.UserRepository;
import utils.NotificationService;
import utils.UnauthorizedException;

import java.io.FileInputStream;
import java.io.IOException;
import java.util.List;
import java.util.logging.LogManager;

public class HelloWorld {
    public static void main(String[] args) {
        enableFileLogs();
        //EntityManager em = JPAUtil.getEntityManager();

        UserRepository userRepository = new UserRepository();
        BootstrapData.initialize();

        for (User user : userRepository.findAll()) {
            System.out.println(user.getName().getFullName() + " " + user.getEmail().getEmail() + " " + user.getPassword().toString());
        }

        // Iniciar a UI principal
        MenuUI menuUI = new MenuUI(userRepository);
        menuUI.run();
/*        CustomersUI customersUI = new CustomersUI();
        customersUI.run();

        try {
            em.getTransaction().begin();
            //em.persist(e1);
            em.getTransaction().commit();
        } catch (Exception e) {
            if (em.getTransaction().isActive()) {
                em.getTransaction().rollback();
            }
            NotificationService.error("Erro ao persistir entidade: " + e.getMessage());
            e.printStackTrace();
        } finally {
            em.close();
        }

 */

    }

    private static void qualquercoisa(UserRepository userRepository) {
        String email1 = "admin1@shodrone.com";
        String password1 = "Password123!";
        String name = "John";
        String surname = "Doe";
        String phoneNumber = "912756199";
        UserManagementController userManagementController = new UserManagementController();
        userManagementController.createUser(password1, email1, name, surname, phoneNumber, List.of(Role.ADMIN));
        User u = userRepository.findByEmail(new Email(email1)).get();
        Email email = u.getEmail();
        Password password = u.getPassword();


        // Criar controller de autenticação
        AuthController authController = new AuthController(userRepository);

        try {
            // Tentar acessar funcionalidade protegida sem autenticação
            System.out.println("Usuário autenticado? " + authController.isAuthenticated());
            try {
                authController.ensurePermission(Role.CUSTOMER);
                System.out.println("Esta mensagem não será exibida porque o usuário não está autenticado");
            } catch (UnauthorizedException e) {
                System.out.println("Erro esperado: " + e.getMessage());
            }

            // Fazer ‘login’
            boolean loginSuccess = authController.login(email, password);
            System.out.println("Login bem-sucedido? " + loginSuccess);

            // Verificar autenticação
            System.out.println("Usuário autenticado? " + authController.isAuthenticated());

            // Verificar papéis
            System.out.println("Usuário é ADMIN? " + authController.hasRole(Role.ADMIN));
            System.out.println("Usuário é PROJECT_MANAGER? " + authController.hasRole(Role.CUSTOMER));
            System.out.println("Usuário é USER? " + authController.hasRole(Role.CRM_MANAGER));

            // Acessar funcionalidade protegida como PROJECT_MANAGER
            try {
                authController.ensurePermission(Role.CUSTOMER);
                System.out.println("Acesso permitido para PROJECT_MANAGER");
            } catch (UnauthorizedException e) {
                System.out.println("Este erro não deve ocorrer: " + e.getMessage());
            }

            // Acessar funcionalidade protegida como ‘USER’ (não tem permissão)
            try {
                authController.ensurePermission(Role.CRM_MANAGER);
                System.out.println("Esta mensagem não será exibida porque o usuário não tem papel USER");
            } catch (UnauthorizedException e) {
                System.out.println("Erro esperado: " + e.getMessage());
            }

            // Obter utilizador atual
            User currentUser = authController.getCurrentUser();
            System.out.println("Usuário atual: " + currentUser.getName().toString());

            // Fazer logout
            authController.logout();
            System.out.println("Usuário autenticado após logout? " + authController.isAuthenticated());

        } catch (Exception e) {
            e.printStackTrace();
        }
    }


    private static void enableFileLogs() {
        // Este try catch serve para não mostrar alertas desnecessários do jakarta/db.
        try {
            FileInputStream configFile = new FileInputStream("shodrone.app1/src/main/resources/logging.properties");
            LogManager.getLogManager().readConfiguration(configFile);
        } catch (IOException ex) {
            NotificationService.error("Erro ao carregar configuração de logging: " + ex.getMessage());
        }
    }
}