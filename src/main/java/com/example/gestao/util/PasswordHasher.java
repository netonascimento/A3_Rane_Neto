package com.example.gestao.util;

import org.mindrot.jbcrypt.BCrypt;

public final class PasswordHasher {
    private PasswordHasher() {
    }

    public static String hash(String senhaPura) {
        return BCrypt.hashpw(senhaPura, BCrypt.gensalt(10));
    }
}
