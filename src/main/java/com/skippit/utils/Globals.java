package com.skippit.utils;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

@Component
public class Globals {

    public static String PROTOCOL;
    public static String BASE_DOMAIN;

    /**
     * Constructor
     *
     * @param protocol String
     * @param domain String
     */
    @Autowired
    private Globals(@Value("${skippit.web.protocol}") String protocol, @Value("${skippit.web.domain}") String domain) {
        Globals.PROTOCOL = protocol;
        Globals.BASE_DOMAIN = domain;
    }
}
