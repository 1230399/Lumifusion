package repositories.Jpa;

import domain.Email;
import domain._Users_.User;
import jakarta.persistence.NoResultException;
import jakarta.persistence.TypedQuery;
import jakarta.transaction.Transactional;
import org.springframework.context.annotation.Configuration;
import repositories.Interfaces.UserRepository;
import repositories.JpaRepository;

import java.util.List;
import java.util.Optional;

@Transactional
@Configuration
public class JpaUserRepository extends JpaRepository<User, Long> implements UserRepository {

    public JpaUserRepository() {
    }

    @Override
    protected String persistenceUnitName() {
        return "lumifusion";
    }

    @Override
    public User add(User user) {
        return super.add(user);
    }

    @Override
    public User update(User user) {
        return super.update(user);
    }

    @Override
    public Optional<User> findByEmail(Email email) {
        try {
            TypedQuery<User> query = entityManager().createQuery(
                    "SELECT u FROM User u WHERE u.email = :email", User.class);
            query.setParameter("email", email);
            return Optional.of(query.getSingleResult());
        } catch (NoResultException e) {
            return Optional.empty();
        }
    }

    @Override
    public List<User> findAll() {
        try {
            TypedQuery<User> query = entityManager().createQuery(
                    "SELECT u FROM User u", User.class);
            return query.getResultList();
        } catch (NoResultException e) {
            return List.of(); // Retorna uma lista vazia em vez de null
        }
    }

    @Override
    public boolean exists(Email email) {
        TypedQuery<Long> query = entityManager().createQuery(
                "SELECT COUNT(u) FROM User u WHERE u.email = :email", Long.class);
        query.setParameter("email", email);
        return query.getSingleResult() > 0;
    }
}