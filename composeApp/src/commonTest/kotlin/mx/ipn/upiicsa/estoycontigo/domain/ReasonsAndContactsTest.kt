package mx.ipn.upiicsa.estoycontigo.domain

import mx.ipn.upiicsa.estoycontigo.data.prefs.decodeContacts
import mx.ipn.upiicsa.estoycontigo.data.prefs.encodeContacts
import mx.ipn.upiicsa.estoycontigo.domain.model.Emotion
import mx.ipn.upiicsa.estoycontigo.domain.model.MoodTag
import mx.ipn.upiicsa.estoycontigo.domain.model.TrustedContact
import mx.ipn.upiicsa.estoycontigo.domain.usecase.CopingTips
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNotEquals
import kotlin.test.assertTrue

class ReasonsAndContactsTest {
    @Test fun reasonsChangeWithEmotion() {
        assertNotEquals(MoodTag.forEmotion(Emotion.MUY_BIEN), MoodTag.forEmotion(Emotion.MUY_MAL))
        assertTrue(MoodTag.LOGRO in MoodTag.forEmotion(Emotion.MUY_BIEN))
        assertTrue(MoodTag.LOGRO !in MoodTag.forEmotion(Emotion.MUY_MAL))
        Emotion.entries.forEach { assertTrue(MoodTag.OTRO in MoodTag.forEmotion(it)) }
    }

    @Test fun dayTipsPutCrisisFirstAndHaveNoDuplicates() {
        val tips = CopingTips.tipsForDay(
            listOf(Emotion.BIEN to setOf(MoodTag.EXAMENES), Emotion.MUY_MAL to setOf(MoodTag.EXAMENES)),
        )
        assertEquals(tips.distinct(), tips)
        assertEquals(CopingTips.tipsFor(Emotion.MUY_MAL, emptySet()).first(), tips.first())
    }

    @Test fun contactsRoundTrip() {
        val list = listOf(TrustedContact("Mamá", "5512345678"), TrustedContact("", "+525598765432"))
        assertEquals(list, decodeContacts(encodeContacts(list)))
        assertEquals(emptyList(), decodeContacts(""))
    }
}
