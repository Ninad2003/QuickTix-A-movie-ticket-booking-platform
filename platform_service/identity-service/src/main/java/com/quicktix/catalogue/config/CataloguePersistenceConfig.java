package com.quicktix.catalogue.config;

import javax.sql.DataSource;

import org.springframework.boot.autoconfigure.jdbc.DataSourceProperties;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.boot.orm.jpa.EntityManagerFactoryBuilder;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.data.jpa.repository.config.EnableJpaRepositories;
import org.springframework.orm.jpa.JpaTransactionManager;
import org.springframework.orm.jpa.LocalContainerEntityManagerFactoryBean;
import org.springframework.transaction.PlatformTransactionManager;

@Configuration
@EnableJpaRepositories(
        basePackages = "com.quicktix.catalogue.repository",
        entityManagerFactoryRef = "catalogueEntityManagerFactory",
        transactionManagerRef = "catalogueTransactionManager")
public class CataloguePersistenceConfig {

    @Bean
    @ConfigurationProperties("catalogue.datasource")
    DataSourceProperties catalogueDataSourceProperties() {
        return new DataSourceProperties();
    }

    @Bean
    DataSource catalogueDataSource() {
        return catalogueDataSourceProperties().initializeDataSourceBuilder().build();
    }

    @Bean
    LocalContainerEntityManagerFactoryBean catalogueEntityManagerFactory(
            EntityManagerFactoryBuilder builder) {
        return builder.dataSource(catalogueDataSource())
                .packages("com.quicktix.catalogue.entity")
                .persistenceUnit("catalogue")
                .properties(java.util.Map.of(
                        "hibernate.hbm2ddl.auto", "update",
                        "hibernate.dialect", "org.hibernate.dialect.MySQL8Dialect"))
                .build();
    }

    @Bean
    PlatformTransactionManager catalogueTransactionManager(
            LocalContainerEntityManagerFactoryBean catalogueEntityManagerFactory) {
        return new JpaTransactionManager(catalogueEntityManagerFactory.getObject());
    }
}
