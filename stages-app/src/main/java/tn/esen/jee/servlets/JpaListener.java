package tn.esen.jee.servlets;

import jakarta.servlet.ServletContextEvent;
import jakarta.servlet.ServletContextListener;
import jakarta.servlet.annotation.WebListener;
import tn.esen.jee.dao.DataInitializer;
import tn.esen.jee.dao.JpaUtil;

@WebListener
public class JpaListener implements ServletContextListener {
    @Override
    public void contextInitialized(ServletContextEvent event) {
        JpaUtil.start();
        if (!"false".equalsIgnoreCase(System.getProperty("stage.seed.enabled"))) {
            DataInitializer.initializeIfEmpty();
        }
    }

    @Override
    public void contextDestroyed(ServletContextEvent event) {
        JpaUtil.stop();
    }
}
