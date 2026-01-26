package ar.edu.itba.paw.persistence.config;

import java.util.Properties;

import javax.persistence.EntityManagerFactory;
import javax.sql.DataSource;

import org.hsqldb.jdbc.JDBCDriver;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.ComponentScan;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.io.Resource;
import org.springframework.jdbc.datasource.SimpleDriverDataSource;
import org.springframework.jdbc.datasource.init.DataSourceInitializer;
import org.springframework.jdbc.datasource.init.DatabasePopulator;
import org.springframework.jdbc.datasource.init.ResourceDatabasePopulator;
import org.springframework.lang.NonNull;
import org.springframework.orm.jpa.JpaTransactionManager;
import org.springframework.orm.jpa.LocalContainerEntityManagerFactoryBean;
import org.springframework.orm.jpa.vendor.HibernateJpaVendorAdapter;
import org.springframework.transaction.TransactionManager;
import org.springframework.transaction.annotation.EnableTransactionManagement;

import ar.edu.itba.paw.persistence.JpaTestUtils;

@ComponentScan({ "ar.edu.itba.paw.persistence" })
@Configuration
@EnableTransactionManagement
public class TestConfig {
    @Value("classpath:pgsql.sql")
    private Resource pgsql;

    @Value("classpath:schema.sql")
    private Resource schema;

    @Bean
    public DataSource dataSource() {
        final var ds = new SimpleDriverDataSource();

        ds.setDriverClass(JDBCDriver.class);

        ds.setUrl("jdbc:hsqldb:mem:paw");
        ds.setUsername("ha");
        ds.setPassword("");

        return ds;
    }

    @Bean
    public LocalContainerEntityManagerFactoryBean entityManagerFactory() {
        final var mef = new LocalContainerEntityManagerFactoryBean();
        mef.setPackagesToScan("ar.edu.itba.paw.models");
        mef.setDataSource(dataSource());

        final var vendorAdapter = new HibernateJpaVendorAdapter();
        mef.setJpaVendorAdapter(vendorAdapter);

        final var properties = new Properties();
        properties.setProperty("hibernate.hbm2ddl.auto", "none");
        properties.setProperty("hibernate.dialect", "org.hibernate.dialect.HSQLDialect");

        properties.setProperty("hibernate.show_sql", "true");
        properties.setProperty("format_sql", "true");

        mef.setJpaProperties(properties);

        return mef;
    }

    @Bean
    public DataSourceInitializer dsInitializer(final @NonNull DataSource ds) {
        final var dsi = new DataSourceInitializer();
        dsi.setDataSource(ds);
        dsi.setDatabasePopulator(dbPopulator());
        return dsi;
    }

    @SuppressWarnings("null")
    private @NonNull DatabasePopulator dbPopulator() {
        final var populator = new ResourceDatabasePopulator();

        populator.addScript(pgsql);
        populator.addScript(schema);
        JpaTestUtils.Preexisting.setup();

        return populator;
    }

    @Bean
    public TransactionManager transactionManager(final @NonNull EntityManagerFactory emf) {
        return new JpaTransactionManager(emf);
    }
}
