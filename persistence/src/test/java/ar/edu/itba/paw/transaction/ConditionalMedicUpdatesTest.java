package ar.edu.itba.paw.transaction;

import ar.edu.itba.paw.interfaces.MedicDao;
import ar.edu.itba.paw.model.Medic;
import ar.edu.itba.paw.persistence.config.TestConfig;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.datasource.DriverManagerDataSource;
import org.springframework.test.context.ContextConfiguration;
import org.springframework.test.context.junit4.SpringJUnit4ClassRunner;
import org.springframework.transaction.PlatformTransactionManager;
import org.springframework.transaction.support.TransactionTemplate;

import javax.sql.DataSource;
import java.time.LocalDateTime;
import java.util.UUID;
import java.util.concurrent.Callable;
import java.util.concurrent.CyclicBarrier;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.concurrent.TimeUnit;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotEquals;
import static org.junit.Assert.assertTrue;

@RunWith(SpringJUnit4ClassRunner.class)
@ContextConfiguration(classes = ConditionalMedicUpdatesTest.ConcurrentTestConfig.class)
public class ConditionalMedicUpdatesTest {

    @Autowired private DataSource dataSource;
    @Autowired private MedicDao medicDao;
    @Autowired private PlatformTransactionManager transactionManager;

    @Test
    public void concurrentEditsFromTheSameRevisionOnlyPersistOneChange() throws Exception {
        final JdbcTemplate jdbc = new JdbcTemplate(dataSource);
        final UUID id = UUID.fromString(jdbc.queryForObject("""
                SELECT m.id FROM medics m JOIN users u ON u.id = m.user_id WHERE u.email = 'albert@example.com'
                """, String.class));
        final TransactionTemplate transaction = new TransactionTemplate(transactionManager);
        final LocalDateTime revision = transaction.execute(status -> medicDao.findById(id).orElseThrow().getUpdatedAt());
        final CyclicBarrier start = new CyclicBarrier(2);

        try (ExecutorService writers = Executors.newFixedThreadPool(2)) {
            final Future<Boolean> first = writers.submit(edit(transaction, start, id, revision, "Consultorio A"));
            final Future<Boolean> second = writers.submit(edit(transaction, start, id, revision, "Consultorio B"));

            final boolean firstSaved = first.get(10, TimeUnit.SECONDS);
            final boolean secondSaved = second.get(10, TimeUnit.SECONDS);
            final Medic stored = transaction.execute(status -> medicDao.findById(id).orElseThrow());

            assertNotEquals(firstSaved, secondSaved);
            assertEquals(firstSaved ? "Consultorio A" : "Consultorio B", stored.getName());
            assertTrue(stored.getUpdatedAt().isAfter(revision));
        }
    }

    private Callable<Boolean> edit(final TransactionTemplate transaction, final CyclicBarrier start,
                                   final UUID id, final LocalDateTime revision, final String name) {
        return () -> {
            start.await(5, TimeUnit.SECONDS);
            return transaction.execute(status -> {
                final Medic medic = medicDao.findByIdForUpdate(id).orElseThrow();
                if (!revision.equals(medic.getUpdatedAt())) {
                    return false;
                }
                medicDao.updateOfficeData(id, name, medic.getAddress(), medic.getCity(), medic.getPostalCode(),
                        medic.getCountry(), medic.getAppointmentDuration());
                return true;
            });
        };
    }

    @Configuration
    static class ConcurrentTestConfig extends TestConfig {

        @Bean
        @Override
        public DataSource dataSource() {
            return new DriverManagerDataSource("jdbc:hsqldb:mem:paw-conditional-updates", "ha", "");
        }
    }
}
