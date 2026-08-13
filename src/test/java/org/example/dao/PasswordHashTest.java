package org.example.dao;

import org.junit.jupiter.api.Test;
import org.mindrot.jbcrypt.BCrypt;

import static org.junit.jupiter.api.Assertions.assertTrue;

public class PasswordHashTest {

    public static final String SAMPLE_HASH_SQL = "$2a$10$W9GhLOWtci6ZZRmSEiWGp.hxNwGoq617/3.IMuckURcNSEcMKr84e";

    @Test
    void sampleHashMatches123456() {
        System.out.println("Verify sample hash -> " + BCrypt.checkpw("123456", SAMPLE_HASH_SQL));
        // In ra hash mới chuẩn cho "123456" nếu hash cũ không khớp
        System.out.println("Fresh hash for 123456 -> " + BCrypt.hashpw("123456", BCrypt.gensalt()));
        assertTrue(BCrypt.checkpw("123456", SAMPLE_HASH_SQL),
                "Sample hash in schema.sql does NOT match '123456'. Update schema.sql with output above.");
    }
}