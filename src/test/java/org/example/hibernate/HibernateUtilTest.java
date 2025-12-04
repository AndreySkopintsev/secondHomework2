package org.example.hibernate;

import org.hibernate.Session;
import org.hibernate.SessionFactory;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.TestInstance;
import org.testcontainers.containers.PostgreSQLContainer;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;

import static org.junit.jupiter.api.Assertions.*;

@Testcontainers
@TestInstance(TestInstance.Lifecycle.PER_CLASS)
class HibernateUtilTest {

    @Container
    private static final PostgreSQLContainer<?> postgres = new PostgreSQLContainer<>("postgres:15-alpine")
            .withDatabaseName("testdb")
            .withUsername("test")
            .withPassword("test");

    @BeforeAll
    static void setupAll() {
        System.setProperty("hibernate.connection.driver_class", "org.postgresql.Driver");
        System.setProperty("hibernate.connection.url", postgres.getJdbcUrl());
        System.setProperty("hibernate.connection.username", postgres.getUsername());
        System.setProperty("hibernate.connection.password", postgres.getPassword());
        System.setProperty("hibernate.dialect", "org.hibernate.dialect.PostgreSQLDialect");
        System.setProperty("hibernate.hbm2ddl.auto", "create-drop");
        System.setProperty("hibernate.show_sql", "false");
    }

    @AfterAll
    static void tearDownAll() {
        HibernateUtil.shutdown();
    }

    @Test
    void getSessionFactory_ShouldReturnSameInstance_WhenCalledMultipleTimes() {
        
        SessionFactory factory1 = HibernateUtil.getSessionFactory();
        SessionFactory factory2 = HibernateUtil.getSessionFactory();

        
        assertNotNull(factory1);
        assertNotNull(factory2);
        assertSame(factory1, factory2);
    }

    @Test
    void getSessionFactory_ShouldCreateValidSessionFactory() {
        
        SessionFactory sessionFactory = HibernateUtil.getSessionFactory();

        
        assertNotNull(sessionFactory);
        assertFalse(sessionFactory.isClosed());
    }

    @Test
    void getSessionFactory_ShouldAllowOpeningSessions() {
        
        SessionFactory sessionFactory = HibernateUtil.getSessionFactory();

        
        Session session = sessionFactory.openSession();

        
        assertNotNull(session);
        assertTrue(session.isOpen());


        session.close();
        assertFalse(session.isOpen());
    }

    @Test
    void shutdown_ShouldCloseSessionFactory() {
        
        SessionFactory sessionFactory = HibernateUtil.getSessionFactory();

        
        HibernateUtil.shutdown();

        
        assertTrue(sessionFactory.isClosed());
    }

    @Test
    void getSessionFactory_ShouldRecreateFactory_AfterShutdown() {
        
        SessionFactory factory1 = HibernateUtil.getSessionFactory();
        HibernateUtil.shutdown();

        
        SessionFactory factory2 = HibernateUtil.getSessionFactory();

        
        assertNotNull(factory2);
        assertNotSame(factory1, factory2);
        assertFalse(factory2.isClosed());
    }
}