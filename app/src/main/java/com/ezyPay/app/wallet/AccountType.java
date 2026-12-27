package com.ezyPay.app.wallet;

public enum AccountType {

	USER_WALLET,
	MERCHANT,
	/** Stands for the outside bank. The only type whose balance may go below zero. */
	BANK_CLEARING

}
