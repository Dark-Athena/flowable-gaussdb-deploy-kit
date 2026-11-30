import liquibase.database.DatabaseConnection;
import liquibase.database.core.PostgresDatabase;
import liquibase.exception.DatabaseException;

public class GaussLiquibaseDatabase extends PostgresDatabase {
    @Override
    public boolean isCorrectDatabaseImplementation(DatabaseConnection conn) throws DatabaseException {
        String product = conn.getDatabaseProductName();
        return "GaussDB".equalsIgnoreCase(product) || "openGauss".equalsIgnoreCase(product);
    }

    @Override
    public String getDefaultDriver(String url) {
        if (url.startsWith("jdbc:gaussdb:")) {
            return "com.huawei.gaussdb.jdbc.Driver";
        }
        if (url.startsWith("jdbc:postgresql:")) {
            return "org.postgresql.Driver";
        }
        return null;
    }

    @Override
    public String getShortName() {
        return "gaussdb";
    }
}