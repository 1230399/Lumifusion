package persistence;


import domain.Email;
import domain.Name;
import domain.Password;
import domain.PhoneNumber;
import domain._Users_.Role;
import domain._Users_.User;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import repositories.Jpa.JpaUserRepository;

@Component
public class DataInitializer implements CommandLineRunner {

    private final JpaUserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    @Autowired
    public DataInitializer(JpaUserRepository userRepository, PasswordEncoder passwordEncoder) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    public void run(String... args) {
        // Só adiciona os utilizadores se o repositório estiver vazio
        if (userRepository.findAll().isEmpty()) {
            System.out.println("Initializing data...");

            // Cria utilizador Admin
            createUser(
                    "admin@lumifusion.com",
                    "Admin123!",
                    "Admin",
                    "User",
                    "+351912345678",
                    Role.ADMIN
            );

            // Cria utilizador CRM ‘Gestor’
            createUser(
                    "crm@lumifusion.com",
                    "Manager123!",
                    "CRM",
                    "Manager",
                    "+351923456789",
                    Role.CRM_MANAGER
            );

            // Cria Utilizador Show Designer
            createUser(
                    "designer@lumifusion.com",
                    "Designer123!",
                    "Show",
                    "Designer",
                    "+351934567890",
                    Role.SHOW_DESIGNER
            );

            // Cria Utilizador Drone Tech
            createUser(
                    "drone@lumifusion.com",
                    "Drone123!",
                    "Drone",
                    "Technician",
                    "+351945678901",
                    Role.DRONE_TECH
            );

            // Cria utilizador Customer
            createUser(
                    "customer@example.com",
                    "Customer123!",
                    "Sample",
                    "Customer",
                    "+351956789012",
                    Role.CUSTOMER
            );

            System.out.println("Users registered successfully.");
        }


    }



    private void createUser(String email, String rawPassword, String firstName, String lastName,
                            String phoneNumber, Role role) {
        // Verifica se o utilizador já existe
        Email emailObj = new Email(email);
        if (userRepository.exists(emailObj)) {
            System.out.println("User already registered: " + email);
            return;
        }

        try {
            // Verifica se a senha é válida antes de codificar
            if (!Password.isValid(rawPassword)) {
                System.out.println("Invalid Password: " + email);
                return;
            }

            // Codifica a senha
            String encodedPassword = passwordEncoder.encode(rawPassword);

            // Cria o utilizador com os dados fornecidos
            User user = new User(
                    emailObj,
                    new Password(encodedPassword, true),  // Usa o construtor para senha já codificada
                    new Name(firstName, lastName),
                    new PhoneNumber(phoneNumber)
            );

            // Adiciona o papel/role ao Utilizador
            user.addRole(role);

            // Salva o utilizador no repositório
            userRepository.add(user);

            System.out.println("User created: " + email + " with role: " + role);
        } catch (Exception e) {
            System.out.println("Error creating user " + email + ": " + e.getMessage());
            e.printStackTrace();
        }
    }
}
