package com.nicolas.factory;

public class MySqlPersistenceFactory implements PersistenceFactory {
    private static final String MYSQL_CONFIG_RESOURCE = "hibernate/hibernate-mysql.cfg.xml";

    @Override
    public String getConfigResource() {
        return MYSQL_CONFIG_RESOURCE;
    }
}