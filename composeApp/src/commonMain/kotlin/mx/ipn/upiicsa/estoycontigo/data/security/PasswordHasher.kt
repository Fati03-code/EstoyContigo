package mx.ipn.upiicsa.estoycontigo.data.security

import okio.ByteString
import okio.ByteString.Companion.encodeUtf8
import okio.ByteString.Companion.toByteString
import kotlin.random.Random

/** Hash con sal e iteraciones para la cuenta local; la contraseña nunca se guarda en claro. */
object PasswordHasher {
    private const val ITERATIONS = 20_000

    fun newSalt(random: Random = Random.Default): String = random.nextBytes(16).toByteString().hex()

    fun hash(password: String, saltHex: String): String {
        val salt = saltHex.encodeUtf8()
        var digest: ByteString = (saltHex + ":" + password).encodeUtf8().sha256()
        repeat(ITERATIONS) { digest = (digest.toByteArray() + salt.toByteArray()).toByteString().sha256() }
        return digest.hex()
    }

    fun verify(password: String, saltHex: String, expectedHex: String): Boolean {
        val actual = hash(password, saltHex)
        if (actual.length != expectedHex.length) return false
        var diff = 0
        for (i in actual.indices) diff = diff or (actual[i].code xor expectedHex[i].code)
        return diff == 0
    }
}
