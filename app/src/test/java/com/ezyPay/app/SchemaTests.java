package com.ezyPay.app;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import com.ezyPay.app.user.User;
import com.ezyPay.app.user.UserRepository;
import com.ezyPay.app.wallet.Account;
import com.ezyPay.app.wallet.AccountRepository;
import com.ezyPay.app.wallet.AccountType;
import jakarta.persistence.EntityManager;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Import;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.transaction.annotation.Transactional;

/** Checks the V1 schema against a real PostgreSQL. Each test is rolled back. */
@SpringBootTest
@Import(TestcontainersConfiguration.class)
@Transactional
class SchemaTests {

	@Autowired
	private JdbcTemplate jdbc;

	@Autowired
	private EntityManager entityManager;

	@Autowired
	private UserRepository users;

	@Autowired
	private AccountRepository accounts;

	@Test
	void flywayAppliedV1() {
		Boolean success = jdbc.queryForObject("select success from flyway_schema_history where version = '1'",
				Boolean.class);
		assertThat(success).isTrue();
	}

	@Test
	void balanceIsBigint() {
		String type = jdbc.queryForObject("""
				select data_type from information_schema.columns
				where table_schema = 'public' and table_name = 'account' and column_name = 'balance'
				""", String.class);
		assertThat(type).isEqualTo("bigint");
	}

	@Test
	void savesAndLoadsUserWithEmptyWallet() {
		User user = users.saveAndFlush(new User("alice@example.com"));
		Account wallet = accounts.saveAndFlush(new Account(user.getId(), AccountType.USER_WALLET));
		entityManager.clear(); // forget the objects, so the next lines really read the database

		assertThat(users.findById(user.getId()).orElseThrow().getEmail()).isEqualTo("alice@example.com");
		Account loaded = accounts.findById(wallet.getId()).orElseThrow();
		assertThat(loaded.getOwnerId()).isEqualTo(user.getId());
		assertThat(loaded.getType()).isEqualTo(AccountType.USER_WALLET);
		assertThat(loaded.getBalance()).isZero();
	}

	@Test
	void userWalletCannotGoBelowZero() {
		assertThatThrownBy(() -> insertAccount(AccountType.USER_WALLET, -1))
			.isInstanceOf(DataIntegrityViolationException.class)
			.hasMessageContaining("account_balance_not_negative");
	}

	@Test
	void bankClearingMayGoBelowZero() {
		assertThat(insertAccount(AccountType.BANK_CLEARING, -1)).isEqualTo(1);
	}

	@Test
	void duplicateEmailIsRejected() {
		users.saveAndFlush(new User("bob@example.com"));
		assertThatThrownBy(() -> users.saveAndFlush(new User("bob@example.com")))
			.isInstanceOf(DataIntegrityViolationException.class);
	}

	private int insertAccount(AccountType type, long balance) {
		return jdbc.update("insert into account (owner_id, type, balance) values (1, ?, ?)", type.name(), balance);
	}

}
