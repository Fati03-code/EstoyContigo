package mx.ipn.upiicsa.estoycontigo.domain

import mx.ipn.upiicsa.estoycontigo.data.security.PasswordHasher
import kotlin.test.Test
import kotlin.test.assertFalse
import kotlin.test.assertNotEquals
import kotlin.test.assertTrue

class PasswordHasherTest {
    @Test fun verifiesOnlyTheRightPassword() {
        val salt = PasswordHasher.newSalt()
        val hash = PasswordHasher.hash("contraseña123", salt)
        assertTrue(PasswordHasher.verify("contraseña123", salt, hash))
        assertFalse(PasswordHasher.verify("contraseña124", salt, hash))
        assertFalse(hash.contains("contraseña123"))
    }

    @Test fun saltChangesTheHash() {
        assertNotEquals(PasswordHasher.hash("abcdefgh", PasswordHasher.newSalt()), PasswordHasher.hash("abcdefgh", PasswordHasher.newSalt()))
    }
}
