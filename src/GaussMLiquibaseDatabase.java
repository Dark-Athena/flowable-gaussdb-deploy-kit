import liquibase.database.DatabaseConnection;
import liquibase.database.core.MySQLDatabase;
import liquibase.exception.DatabaseException;

// For GaussDB M compatibility mode: MySQL-style backtick quoting and types.
// Register via META-INF/services/liquibase.database.Database, use instead of
// GaussLiquibaseDatabase (that one is for A/PG compatibility).
public class GaussMLiquibaseDatabase extends MySQLDatabase {

    @Override
    public boolean isCorrectDatabaseImplementation(DatabaseConnection conn) throws DatabaseException {
        String product = conn.getDatabaseProductName();
        return "GaussDB".equalsIgnoreCase(product) || "openGauss".equalsIgnoreCase(product);
    }

    @Override
    public String getDefaultDriver(String url) {
        if (url.startsWith("jdbc:gaussdb:")) return "com.huawei.gaussdb.jdbc.Driver";
        if (url.startsWith("jdbc:postgresql:")) return "org.postgresql.Driver";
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

    @Override
    public int getPriority() {
        return 10;
    }
}
