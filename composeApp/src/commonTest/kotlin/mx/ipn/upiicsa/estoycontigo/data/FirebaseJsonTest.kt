package mx.ipn.upiicsa.estoycontigo.data

import kotlin.test.Test
import kotlin.test.assertTrue
import mx.ipn.upiicsa.estoycontigo.data.remote.FirebaseJson
import mx.ipn.upiicsa.estoycontigo.data.remote.dto.EmailPasswordRequest

class FirebaseJsonTest {
    @Test
    fun signInRequestAsksForRefreshToken() {
        val body = FirebaseJson.encodeToString(EmailPasswordRequest.serializer(), EmailPasswordRequest("a@b.mx", "12345678"))
        assertTrue("\"returnSecureToken\":true" in body, body)
    }
}
