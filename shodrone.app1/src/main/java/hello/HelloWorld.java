package hello;

import gui.CustomersUI;
import gui.UserManagementUI;
import utils.NotificationService;

import java.io.FileInputStream;
import java.io.IOException;
import java.util.logging.LogManager;

public class HelloWorld {
    public static void main(String[] args) {
        enableFileLogs();
        //EntityManager em = JPAUtil.getEntityManager();

        BootstrapData.initialize();
        UserManagementUI userManagementUI = new UserManagementUI();
        userManagementUI.show();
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