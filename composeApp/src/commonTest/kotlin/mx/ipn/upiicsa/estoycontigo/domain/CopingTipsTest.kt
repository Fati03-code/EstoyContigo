package mx.ipn.upiicsa.estoycontigo.domain

import mx.ipn.upiicsa.estoycontigo.data.local.entity.MoodEntryEntity
import mx.ipn.upiicsa.estoycontigo.data.local.toDomain
import mx.ipn.upiicsa.estoycontigo.domain.model.Emotion
import mx.ipn.upiicsa.estoycontigo.domain.model.MoodTag
import mx.ipn.upiicsa.estoycontigo.domain.usecase.CopingTips
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class CopingTipsTest {
    @Test fun everyLevelAndReasonHasTips() {
        Emotion.entries.forEach { e ->
            assertTrue(CopingTips.tipsFor(e, emptySet()).isNotEmpty())
            MoodTag.entries.forEach { t -> assertTrue(CopingTips.tipsFor(e, setOf(t)).isNotEmpty(), "$e $t") }
        }
    }

    @Test fun veryBadAlwaysLeadsWithCrisisTip() {
        assertEquals(CopingTips.CRISIS_TIP, CopingTips.tipsFor(Emotion.MUY_MAL, setOf(MoodTag.EXAMENES)).first())
        assertTrue(CopingTips.CRISIS_TIP !in CopingTips.tipsFor(Emotion.MAL, setOf(MoodTag.EXAMENES)))
    }

    @Test fun legacyEmotionsMapToLevels() {
        assertEquals(Emotion.MAL, MoodEntryEntity(emotion = "ANSIEDAD").toDomain().emotion)
        assertEquals(Emotion.MUY_BIEN, MoodEntryEntity(emotion = "ALEGRIA").toDomain().emotion)
    }
}
