package com.ezyPay.app.wallet;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.persistence.Version;

@Entity
@Table(name = "account")
public class Account {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long id;

	@Column(name = "owner_id", nullable = false, updatable = false)
	private long ownerId;

	// Stored as text, so reordering the enum can never change saved data.
	@Enumerated(EnumType.STRING)
	@Column(nullable = false, updatable = false, length = 20)
	private AccountType type;

	/** Whole yen. Never double or float. */
	@Column(nullable = false)
	private long balance;

	/** Hibernate increases this on every update and rejects updates based on stale data. */
	@Version
	@Column(nullable = false)
	private long version;

	/** Required by JPA. */
	protected Account() {
	}

	/** Every account starts at 0 yen. Money only arrives through the ledger (week 2). */
	public Account(long ownerId, AccountType type) {
		this.ownerId = ownerId;
		this.type = type;
	}

	public Long getId() {
		return id;
	}

	public long getOwnerId() {
		return ownerId;
	}

	public AccountType getType() {
		return type;
	}

	public long getBalance() {
		return balance;
	}

}
