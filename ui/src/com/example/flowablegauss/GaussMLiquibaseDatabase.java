package com.example.flowablegauss;

import liquibase.database.DatabaseConnection;
import liquibase.database.core.MySQLDatabase;
import liquibase.exception.DatabaseException;
import liquibase.statement.SqlStatement;
import liquibase.statement.core.RawCallStatement;

public class GaussMLiquibaseDatabase extends MySQLDatabase {

    @Override
    public boolean isCorrectDatabaseImplementation(DatabaseConnection conn) throws DatabaseException {
        String product = conn.getDatabaseProductName();
        return "GaussDB".equalsIgnoreCase(product) || "openGauss".equalsIgnoreCase(product);
    }

    @Override
    public String getDefaultDriver(String url) {
        if (url != null && url.startsWith("jdbc:gaussdb:")) {
            return "com.huawei.gaussdb.jdbc.Driver";
        }
        return null;
    }

    @Override
    public String getShortName() {
        return "gaussdbm";
    }

    @Override
    public boolean supportsCatalogs() {
        return false;
    }

    @Override
    public String getDefaultCatalogName() {
        return null;
    }

    // Liquibase's default is "call current_schema", which GaussDB M rejects.
    @Override
    protected SqlStatement getConnectionSchemaNameCallStatement() {
        return new RawCallStatement("select current_schema()");
    }

    @Override
    public int getPriority() {
        return 10;
    }
}