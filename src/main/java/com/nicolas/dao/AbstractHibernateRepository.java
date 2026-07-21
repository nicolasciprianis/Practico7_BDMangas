package com.nicolas.dao;

import com.nicolas.config.HibernateSessionManager;
import org.hibernate.Session;
import org.hibernate.Transaction;

import java.util.List;
import java.util.Optional;
import java.util.function.Consumer;
import java.util.function.Function;

public abstract class AbstractHibernateRepository<T, ID> implements Repository<T, ID> {
    private final Class<T> entityClass;

    protected AbstractHibernateRepository(Class<T> entityClass) {
        this.entityClass = entityClass;
    }

    @Override
    public T save(T entity) {
        executeInTransactionVoid(session -> session.persist(entity));
        return entity;
    }

    @Override
    public Optional<T> findById(ID id) {
        return executeRead(session -> Optional.ofNullable(session.find(entityClass, id)));
    }

    @Override
    public List<T> findAll() {
        String hql = "from " + entityClass.getSimpleName();
        return executeRead(session -> session.createQuery(hql, entityClass).getResultList());
    }

    @Override
    public T update(T entity) {
        return executeInTransaction(session -> {
            session.merge(entity);
            return entity;
        });
    }

    @Override
    public void deleteById(ID id) {
        executeInTransactionVoid(session -> {
            T entity = session.find(entityClass, id);
            if (entity != null) {
                session.remove(entity);
            }
        });
    }

    protected <R> R executeRead(Function<Session, R> action) {
        try (Session session = HibernateSessionManager.getInstance().openSession()) {
            return action.apply(session);
        } catch (RuntimeException exception) {
            throw new IllegalStateException("Error al leer " + entityClass.getSimpleName(), exception);
        }
    }

    protected void executeInTransactionVoid(Consumer<Session> action) {
        executeInTransaction(session -> {
            action.accept(session);
            return null;
        });
    }

    protected <R> R executeInTransaction(Function<Session, R> action) {
        Transaction transaction = null;
        try (Session session = HibernateSessionManager.getInstance().openSession()) {
            transaction = session.beginTransaction();
            R result = action.apply(session);
            transaction.commit();
            return result;
        } catch (RuntimeException exception) {
            rollbackQuietly(transaction, exception);
            throw new IllegalStateException("Error al escribir " + entityClass.getSimpleName(), exception);
        }
    }

    private void rollbackQuietly(Transaction transaction, RuntimeException originalException) {
        if (transaction == null) {
            return;
        }

        try {
            transaction.rollback();
        } catch (RuntimeException rollbackException) {
            originalException.addSuppressed(rollbackException);
        }
    }
}