package hello;

import domain.representative.Representative;
import jakarta.persistence.EntityManager;

import java.io.FileInputStream;
import java.io.IOException;
import java.util.logging.LogManager;

public class HelloWorld {
    public static void main(String[] args) {
        enableFileLogs();

        Exemplo exemplo = new Exemplo("Teste de Conexão 4363456");
        Representative e1 = new Representative("Ricardo", "Meireles", "CEO", "ric@gmail.com", "917634152");

        EntityManager em = JPAUtil.getEntityManager();

        try {
            em.getTransaction().begin();
            em.persist(exemplo);
            em.persist(e1);
            em.getTransaction().commit();
            System.out.println("Entidade salva com sucesso! ID: " + exemplo.getId());
        } catch (Exception e) {
            if (em.getTransaction().isActive()) {
                em.getTransaction().rollback();
            }
            System.err.println("Erro ao persistir entidade: " + e.getMessage());
            e.printStackTrace();
        } finally {
            em.close();
        }

        Greeter greeter = new Greeter();
        System.out.println(greeter.sayHello());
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