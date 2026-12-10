
package com.gestorcombustible;

import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;

public class GeneradorPassword {

    public static void main(String[] args) {

        BCryptPasswordEncoder encoder = new BCryptPasswordEncoder();

        String passwordAdmin = "AdminDemo2026!";
        String passwordOperador = "OperadorDemo2026!";
        String passwordAuditor = "AuditorDemo2026!";

        System.out.println("HASH ADMIN:");
        System.out.println(encoder.encode(passwordAdmin));

        System.out.println("\nHASH OPERADOR:");
        System.out.println(encoder.encode(passwordOperador));

        System.out.println("\nHASH AUDITOR:");
        System.out.println(encoder.encode(passwordAuditor));
    }
}
