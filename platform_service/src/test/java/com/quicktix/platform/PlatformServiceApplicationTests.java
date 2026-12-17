package com.quicktix.platform;

import com.quicktix.platform.catalogue.scheduler.MovieStatusScheduler;
import jakarta.persistence.EntityManagerFactory;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.orm.jpa.JpaTransactionManager;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.transaction.PlatformTransactionManager;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertSame;

@SpringBootTest
@ActiveProfiles("test")
class PlatformServiceApplicationTests {

    @Autowired
    private MovieStatusScheduler movieStatusScheduler;

    @Autowired
    @Qualifier("catalogueEntityManagerFactory")
    private EntityManagerFactory catalogueEntityManagerFactory;

    @Autowired
    @Qualifier("catalogueTransactionManager")
    private PlatformTransactionManager catalogueTransactionManager;

    @Test
    void contextLoads() {
        assertSame(
                catalogueEntityManagerFactory,
                ((JpaTransactionManager) catalogueTransactionManager).getEntityManagerFactory());
        assertDoesNotThrow(() -> movieStatusScheduler.updateMovieStatuses());
    }
}
