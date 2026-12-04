package mx.ipn.upiicsa.estoycontigo

import mx.ipn.upiicsa.estoycontigo.data.local.entity.MoodEntryEntity
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class ExampleUnitTest {
    @Test
    fun nuevoRegistro_iniciaNoSincronizadoConIdValido() {
        val registro = MoodEntryEntity(emotion = "MAL", note = "Examen de Física mañana")
        assertFalse("Un registro nuevo debe iniciar pendiente de sincronizar", registro.isSynced)
        assertTrue("El UUID generado no debe estar vacío", registro.id.isNotBlank())
    }
}
