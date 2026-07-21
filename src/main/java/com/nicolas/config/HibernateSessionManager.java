package com.nicolas.config;

import com.nicolas.factory.PersistenceFactory;
import com.nicolas.modelo.Manga;
import org.hibernate.Session;
import org.hibernate.SessionFactory;
import org.hibernate.cfg.Configuration;

public final class HibernateSessionManager {
    private static HibernateSessionManager instance;

    private final SessionFactory sessionFactory;
    private final String configResource;

    private HibernateSessionManager(PersistenceFactory persistenceFactory) {
        this.configResource = persistenceFactory.getConfigResource();
        this.sessionFactory = buildSessionFactory(this.configResource);
    }

    public static synchronized void initialize(PersistenceFactory persistenceFactory) {
        if (instance == null) {
            instance = new HibernateSessionManager(persistenceFactory);
            return;
        }

        String requestedResource = persistenceFactory.getConfigResource();
        if (!instance.configResource.equals(requestedResource)) {
            throw new IllegalStateException(
                    "HibernateSessionManager ya esta inicializado con " + instance.configResource);
        }
    }

    public static synchronized HibernateSessionManager getInstance() {
        if (instance == null) {
            throw new IllegalStateException("Inicializa HibernateSessionManager antes de usar cualquier DAO");
        }

        return instance;
    }

    public Session openSession() {
        return sessionFactory.openSession();
    }

    public synchronized void close() {
        if (sessionFactory.isOpen()) {
            sessionFactory.close();
        }
        instance = null;
    }

    private SessionFactory buildSessionFactory(String resource) {
        try {
            Configuration configuration = new Configuration();
            configuration.configure(resource);
            configuration.addAnnotatedClass(Manga.class);
            return configuration.buildSessionFactory();
        } catch (RuntimeException exception) {
            throw new IllegalStateException("No se pudo construir el SessionFactory usando " + resource, exception);
        }
    }
}