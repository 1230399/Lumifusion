package repositories;


import repositories.Jpa.JpaUserRepository;

public class RepositoryManager {
    private static RepositoryManager instance;
    private JpaUserRepository userRepository;


    public RepositoryManager() {

    }

    public static RepositoryManager getInstance() {
        if (instance == null) {
            instance = new RepositoryManager();
        }
        return instance;
    }

    public RepositoryManager(JpaUserRepository userRepository) {
        this.userRepository = userRepository;
    }

    public JpaUserRepository getUserRepository() {
        if (userRepository == null) {
            userRepository = new JpaUserRepository();
        }
        return userRepository;
    }


}
