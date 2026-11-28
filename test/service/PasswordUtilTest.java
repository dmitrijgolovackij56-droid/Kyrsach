package service;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

public class PasswordUtilTest {

    @Test
    public void samePasswordAndSaltGiveSameHash() {
        String hash1 = PasswordUtil.hash("secret123", "соль");
        String hash2 = PasswordUtil.hash("secret123", "соль");
        assertEquals(hash1, hash2);
    }

    @Test
    public void differentPasswordsGiveDifferentHashes() {
        String hash1 = PasswordUtil.hash("secret123", "соль");
        String hash2 = PasswordUtil.hash("secret124", "соль");
        assertNotEquals(hash1, hash2);
    }

    @Test
    public void sameChooseOfPasswordWithDifferentSaltGivesDifferentHashes() {
        String hash1 = PasswordUtil.hash("secret123", "соль1");
        String hash2 = PasswordUtil.hash("secret123", "соль2");
        assertNotEquals(hash1, hash2);
    }

    @Test
    public void hashIsNotThePasswordItself() {
        String hash = PasswordUtil.hash("secret123", "соль");
        assertNotEquals("secret123", hash);
    }

    @Test
    public void generatedSaltsAreDifferent() {
        String salt1 = PasswordUtil.generateSalt();
        String salt2 = PasswordUtil.generateSalt();
        assertNotEquals(salt1, salt2);
    }
}