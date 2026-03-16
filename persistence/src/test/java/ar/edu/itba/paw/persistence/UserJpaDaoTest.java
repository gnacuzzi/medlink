package ar.edu.itba.paw.persistence;

import ar.edu.itba.paw.interfaces.UserDao;
import ar.edu.itba.paw.model.User;
import ar.edu.itba.paw.persistence.config.TestConfig;
import org.junit.Assert;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.annotation.Rollback;
import org.springframework.test.context.ContextConfiguration;
import org.springframework.test.context.junit4.SpringJUnit4ClassRunner;
import org.springframework.test.jdbc.JdbcTestUtils;
import org.springframework.transaction.annotation.Transactional;

import javax.persistence.EntityManager;
import javax.persistence.PersistenceContext;
import javax.sql.DataSource;
import java.time.LocalDate;
import java.util.Optional;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertTrue;

@RunWith(SpringJUnit4ClassRunner.class)
@ContextConfiguration(classes = {TestConfig.class})
@Transactional
public class UserJpaDaoTest {

	private static final String  ID_NUMBER = "DNI1234567";
	private static final String  FIRST     = "Ada";
	private static final String  LAST      = "Lovelace";
	private static final LocalDate DOB     = LocalDate.of(1990, 1, 1);
	private static final String  EMAIL     = "ada@example.com";
	private static final String  MOBILE    = "+54-11-5555-0000";
	private static final String  PWD_HASH  = "$2a$10$hashDeEjemplo";

	private static final String  PATIENT_EMAIL     = "marie@example.com";
	private static final String  MEDIC_EMAIL     = "albert@example.com";

	private static final String  TEST_ID_NUMBER_1 = "DNI1111111";

	private static final String  TEST_FIRST_NAME_1 = "John";
	private static final String  TEST_FIRST_NAME_2 = "Jane";
	private static final String  TEST_FIRST_NAME_3 = "Bob";


	private static final String  TEST_EMAIL_1 = "john@example.com";
	private static final String  TEST_EMAIL_2 = "jane@example.com";

	private static final String  TEST_MOBILE_1 = "+54-11-1111-1111";
	private static final String  TEST_MOBILE_2 = "+54-11-2222-2222";


	private JdbcTemplate jdbcTemplate;

	@Autowired
	private UserDao userDao;

	@Autowired
	private DataSource ds;

	@PersistenceContext
	private EntityManager em;

	@Before
	public void setUp() {
		jdbcTemplate = new JdbcTemplate(ds);
	}


	private String getUserIdByEmail(String email) {
		return jdbcTemplate.queryForObject(
				"SELECT id FROM users WHERE email = ?",
				String.class,
				email
		);
	}

	@Rollback
	@Test
	public void testCreate(){
		// 1. Precondiciones

		// 2. Ejercitar la class under class
		User user = userDao.create(new User("DNI9999999", FIRST, LAST, DOB, "create@example.com", "+54-11-9999-9999", PWD_HASH, "es_AR"));
		em.flush();

		//3. Postcondiciones
		assertNotNull(user);
		assertEquals(12, JdbcTestUtils.countRowsInTable(jdbcTemplate, "users"));
		int createdCount = JdbcTestUtils.countRowsInTableWhere(jdbcTemplate, "users", "id = '" + user.getId().toString() + "'");
		assertEquals(1, createdCount);
		assertEquals("DNI9999999", user.getIdNumber());
		assertEquals(FIRST, user.getFirstName());
		assertEquals(LAST, user.getLastName());
		assertEquals(DOB, user.getDateOfBirth());
		assertEquals("create@example.com", user.getEmail());
		assertEquals("+54-11-9999-9999", user.getMobile());
	}

	@Rollback
	@Test
	public void testFindByEmail() {
		// 1) Precondiciones

		// 2) Ejercitar
		User user = userDao.findByEmail(EMAIL).orElse(null);

		// 3) Postcondiciones
		assertNotNull(user);
		assertEquals(EMAIL, user.getEmail());
	}

	@Rollback
	@Test
	public void testFindByInvalidEmail(){
		// 1) Precondiciones

		// 2) Ejercitar
		User user = userDao.findByEmail(EMAIL + "invalid email!").orElse(null);

		// 3) Postcondiciones
		Assert.assertNull(user);
	}


	@Rollback
	@Test
	public void testFindByIdNumber(){
		// 1. Precondiciones

		// 2. Ejercitar la class under test
		User user = userDao.findByIdNumber(ID_NUMBER).orElse(null);

		//3. Postcondiciones
		assertNotNull(user);
		assertEquals(ID_NUMBER, user.getIdNumber());
	}

	@Rollback
	@Test
	public void testFindByInvalidIdNumber(){
		// 1. Precondiciones

		// 2. Ejercitar la class under test
		User user = userDao.findByIdNumber(ID_NUMBER + "invalid id number!").orElse(null);

		//3. Postcondiciones
		Assert.assertNull(user);
	}

	@Rollback
	@Test
	public void testIsMedic(){
		// 1. Precondiciones
		String medicUserId = getUserIdByEmail(MEDIC_EMAIL);

		// 2. Ejercitar la class under test
		boolean isMedic = userDao.isMedic(java.util.UUID.fromString(medicUserId));

		//3. Postcondiciones
		Assert.assertTrue(isMedic);
	}

	@Rollback
	@Test
	public void testNotIsMedic(){
		// 1. Precondiciones
		String medicUserId = getUserIdByEmail(EMAIL);

		// 2. Ejercitar la class under test
		boolean isMedic = userDao.isMedic(java.util.UUID.fromString(medicUserId));

		//3. Postcondiciones
		Assert.assertFalse(isMedic);
	}

	@Rollback
	@Test
	public void testIsPatient(){
		// 1. Precondiciones
		String patientUserId = getUserIdByEmail(PATIENT_EMAIL);

		// 2. Ejercitar la class under test
		boolean isPatient = userDao.isPatient(java.util.UUID.fromString(patientUserId));

		//3. Postcondiciones
		Assert.assertTrue(isPatient);
	}

	@Rollback
	@Test
	public void testNotIsPatient(){
		// 1. Precondiciones
		String patientUserId = getUserIdByEmail(EMAIL);

		// 2. Ejercitar la class under test
		boolean isPatient = userDao.isPatient(java.util.UUID.fromString(patientUserId));

		//3. Postcondiciones
		Assert.assertFalse(isPatient);
	}


	@Rollback
	@Test
	public void testDelete(){
		// 1. Precondiciones
		String userId = getUserIdByEmail(EMAIL);

		// 2. Ejercitar la class under test
		userDao.delete(java.util.UUID.fromString(userId));
		em.flush();

		//3. Postcondiciones
		assertEquals(10, JdbcTestUtils.countRowsInTable(jdbcTemplate, "users"));
		int deletedCount = JdbcTestUtils.countRowsInTableWhere(jdbcTemplate, "users", "id = '" + userId + "'");
		assertEquals(0, deletedCount);
	}

	@Rollback
	@Test
	public void testUpdatePasswordHash(){
		// 1. Precondiciones
		String userId = getUserIdByEmail(EMAIL);

		String newPasswordHash = "$2a$10$newHashExample";

		// 2. Ejercitar la class under test
		userDao.updatePasswordHash(java.util.UUID.fromString(userId), newPasswordHash);
		em.flush();

		//3. Postcondiciones
		String updatedPasswordHash = jdbcTemplate.queryForObject(
				"SELECT password_hash FROM users WHERE id = ?",
				String.class,
				userId
		);
		assertEquals(newPasswordHash, updatedPasswordHash);
		int pwCount = JdbcTestUtils.countRowsInTableWhere(jdbcTemplate, "users", "id = '" + userId + "' AND password_hash = '" + newPasswordHash.replace("'", "''") + "'");
		assertEquals(1, pwCount);
	}

	@Rollback
	@Test
	public void testUserFindByEmail(){
		// 1. Precondiciones

		// 2. Ejercitar la class under test
		Optional<User> userOpt = userDao.findByEmail(EMAIL);

		//3. Postcondiciones
		assertTrue(userOpt.isPresent());
		User user = userOpt.get();
		assertEquals(EMAIL, user.getEmail());
		assertEquals(FIRST, user.getFirstName());
		assertEquals(LAST, user.getLastName());
	}

	@Rollback
	@Test
	public void testIsEmailTakenTrue(){
		// 1. Precondiciones
		String userId1 = getUserIdByEmail(TEST_EMAIL_1);

		// 2. Ejercitar la class under test
		boolean isEmailTaken = userDao.isEmailTaken(TEST_EMAIL_2, null);

		// 3. Postcondiciones
		assertTrue(isEmailTaken);
	}

	@Rollback
	@Test
	public void testIsEmailTakenFalse(){
		// 1. Precondiciones
		String userId1 = getUserIdByEmail(TEST_EMAIL_1);

		// 2. Ejercitar la class under test
		String availableEmail = "available@example.com";
		boolean isEmailTaken = userDao.isEmailTaken(availableEmail, null);

		// 3. Postcondiciones
		Assert.assertFalse(isEmailTaken);
	}

	@Rollback
	@Test
	public void testIsEmailTakenNullExcludeUser(){
		// 1. Precondiciones

		// 2. Ejercitar la class under test
		boolean isEmailTaken = userDao.isEmailTaken(TEST_EMAIL_1, null);

		// 3. Postcondiciones
		assertTrue(isEmailTaken);
	}

	@Rollback
	@Test
	public void testIsMobileTakenTrue(){
		// 1. Precondiciones
		String userId1 = getUserIdByEmail(TEST_EMAIL_1);

		// 2. Ejercitar la class under test
		boolean isMobileTaken = userDao.isMobileTaken(TEST_MOBILE_2, null);

		// 3. Postcondiciones
		assertTrue(isMobileTaken);
	}

	@Rollback
	@Test
	public void testIsMobileTakenFalse(){
		// 1. Precondiciones
		String userId1 = getUserIdByEmail(TEST_EMAIL_1);

		// 2. Ejercitar la class under test
		String availableMobile = "+54-11-9999-9999";
		boolean isMobileTaken = userDao.isMobileTaken(availableMobile, null);

		// 3. Postcondiciones
		Assert.assertFalse(isMobileTaken);
	}


	@Rollback
	@Test
	public void testIsMobileTakenNullExcludeUser(){
		// 1. Precondiciones

		// 2. Ejercitar la class under test
		boolean isMobileTaken = userDao.isMobileTaken(TEST_MOBILE_1, null);

		// 3. Postcondiciones
		assertTrue(isMobileTaken);
	}

}
