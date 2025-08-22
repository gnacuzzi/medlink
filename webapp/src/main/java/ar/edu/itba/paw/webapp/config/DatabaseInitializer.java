package ar.edu.itba.paw.webapp.config;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.core.io.ClassPathResource;
import org.springframework.jdbc.datasource.init.ScriptUtils;
import org.springframework.stereotype.Component;

import javax.sql.DataSource;
import org.springframework.beans.factory.InitializingBean;

/**
 * Database initializer that runs the schema.sql script when the application
 * starts
 * Handles PostgreSQL-specific errors gracefully
 */
@Component
public class DatabaseInitializer implements InitializingBean {

    private final DataSource dataSource;

    @Autowired
    public DatabaseInitializer(DataSource dataSource) {
        this.dataSource = dataSource;
    }

    @Override
    public void afterPropertiesSet() throws Exception {
        try {
            System.out.println("Starting database initialization...");

            // First, try to create the user_role enum separately to handle the error
            // gracefully
            try {
                dataSource.getConnection().createStatement().execute(
                        "CREATE TYPE user_role AS ENUM ('medic', 'patient')");
                System.out.println("Created user_role enum successfully");
            } catch (Exception e) {
                if (e.getMessage().contains("already exists") || e.getMessage().contains("duplicate")) {
                    System.out.println("user_role enum already exists, continuing...");
                } else {
                    System.out.println("Warning: Could not create user_role enum: " + e.getMessage());
                }
            }

            // Create the set_updated_at function
            try {
                String functionSql = "CREATE OR REPLACE FUNCTION set_updated_at() " +
                        "RETURNS trigger AS $$ " +
                        "BEGIN " +
                        "  new.updated_at = now(); " +
                        "  RETURN new; " +
                        "END; " +
                        "$$ LANGUAGE plpgsql";
                dataSource.getConnection().createStatement().execute(functionSql);
                System.out.println("Created set_updated_at function successfully");
            } catch (Exception e) {
                System.out.println("Warning: Could not create set_updated_at function: " + e.getMessage());
            }

            // Now execute the rest of the schema (without the enum creation)
            System.out.println("Executing main schema...");
            ScriptUtils.executeSqlScript(dataSource.getConnection(), new ClassPathResource("schema.sql"));

            System.out.println("Database initialization completed successfully");

        } catch (Exception e) {
            System.err.println("Error during database initialization: " + e.getMessage());
            e.printStackTrace();
            throw new RuntimeException("Failed to initialize database", e);
        }
    }
}
