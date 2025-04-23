package hello;

import jakarta.persistence.EntityManager;

public class HelloWorld {
    public static void main(String[] args) {
        Exemplo exemplo = new Exemplo("Teste de Conexão H2");

        EntityManager em = JPAUtil.getEntityManager();

        try {
            em.getTransaction().begin();
            em.persist(exemplo);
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
}
