package com.quicktix.platform.catalogue.config;

import java.util.Map;

import javax.sql.DataSource;

import jakarta.persistence.EntityManagerFactory;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.beans.factory.annotation.Value;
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
        basePackages = "com.quicktix.platform.catalogue.repository",
        entityManagerFactoryRef = "catalogueEntityManagerFactory",
        transactionManagerRef = "catalogueTransactionManager")
public class CataloguePersistenceConfig {

    @Value("${spring.jpa.hibernate.ddl-auto:update}")
    private String ddlAuto;

    @Bean
    @ConfigurationProperties("catalogue.datasource")
    DataSourceProperties catalogueDataSourceProperties() {
        return new DataSourceProperties();
    }

    @Bean
    @ConfigurationProperties("catalogue.datasource.hikari")
    DataSource catalogueDataSource() {
        return catalogueDataSourceProperties().initializeDataSourceBuilder().build();
    }

    @Bean
    LocalContainerEntityManagerFactoryBean catalogueEntityManagerFactory(
            EntityManagerFactoryBuilder builder,
            @Qualifier("catalogueDataSource") DataSource catalogueDataSource) {
        return builder.dataSource(catalogueDataSource)
                .packages("com.quicktix.platform.catalogue.entity")
                .persistenceUnit("catalogue")
                .properties(Map.of("hibernate.hbm2ddl.auto", ddlAuto))
                .build();
    }

    @Bean
    PlatformTransactionManager catalogueTransactionManager(
            @Qualifier("catalogueEntityManagerFactory") EntityManagerFactory catalogueEntityManagerFactory) {
        return new JpaTransactionManager(catalogueEntityManagerFactory);
    }
}
