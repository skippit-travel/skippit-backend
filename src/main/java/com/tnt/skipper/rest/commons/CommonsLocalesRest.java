package com.tnt.skipper.rest.commons;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Arrays;
import java.util.List;
import java.util.Locale;

/**
 * @author TnT
 */
@RestController
@RequestMapping(value = "${skippit.rest.api-url}/commons/locales")
public class CommonsLocalesRest {

	/**
	 *
	 * @return The list of all supported locales
	 */
	@GetMapping
	public ResponseEntity<Object> get() {

		List<Locale> locales = Arrays.asList(
				Locale.ENGLISH,
				new Locale("el")
		);

		return ResponseEntity.ok(locales);
	}
}
