package com.tnt.skipper.model.account.business;

/**
 *
 * @author TnT
 *
 */
public enum BusinessAccountType {

	SKIPPER("SKIPPER", "Skipper"),
	DECKHAND("DECKHAND", "Deckhand"),
	HOSTESS("HOSTESS", "Hostess");

	/**
	 * Constructor
	 *
	 * @param code
	 * @param descr
	 */
	BusinessAccountType(String code, String descr) {
		this.code = code;
		this.descr = descr;
	}

	private String code;
	private String descr;

	public String getCode() {
		return code;
	}

	public String getDescr() {
		return descr;
	}}
