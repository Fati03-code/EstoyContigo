package mx.ipn.upiicsa.estoycontigo.data.local

import mx.ipn.upiicsa.estoycontigo.data.local.entity.SupportServiceEntity
import mx.ipn.upiicsa.estoycontigo.domain.model.ServiceCategory

/**
 * Directorio precargado en Room para que funcione sin internet (alguien en crisis puede no tener datos).
 * Datos verificados en fuentes oficiales en noviembre de 2026. Revisar cada semestre y subir SEED_VERSION.
 */
object DirectorySeed {
    const val SEED_VERSION = 4
    const val VERIFIED_LABEL = "Información verificada en noviembre de 2026"

    const val LINEA_DE_LA_VIDA = "8009112000"
    const val EMERGENCIAS = "911"

    val services: List<SupportServiceEntity> = listOf(
        SupportServiceEntity(
            id = "linea_vida",
            name = "Línea de la Vida (CONASAMA)",
            description = "Orientación gratuita y confidencial en salud mental y adicciones: crisis emocionales, prevención del suicidio, ansiedad, depresión y estrés.",
            category = ServiceCategory.CRISIS.name,
            phone = LINEA_DE_LA_VIDA, phoneExtension = null, whatsapp = null, email = null,
            address = null,
            schedule = "24 horas, los 365 días",
            is24h = true, latitude = null, longitude = null,
            website = "https://www.gob.mx/conasama/es/articulos/linea-de-la-vida-800-911-2000",
            sortOrder = 0,
        ),
        SupportServiceEntity(
            id = "emergencias_911",
            name = "Emergencias 911",
            description = "Si tu vida o la de alguien más está en peligro inmediato.",
            category = ServiceCategory.CRISIS.name,
            phone = EMERGENCIAS, phoneExtension = null, whatsapp = null, email = null,
            address = null,
            schedule = "24 horas",
            is24h = true, latitude = null, longitude = null, website = null,
            sortOrder = 1,
        ),
        SupportServiceEntity(
            id = "orientacion_upiicsa",
            name = "Orientación Juvenil UPIICSA",
            description = "Apoyo psicológico de la escuela: atención de primer contacto y canalización, consejería educativa y talleres sobre estrés, ansiedad, autoestima y emociones.",
            category = ServiceCategory.UPIICSA.name,
            phone = "5556242000", phoneExtension = "70129", whatsapp = null,
            email = "orientacionupiicsa@ipn.mx",
            address = "Edificio de Gobierno, 1er piso. Av. Té 950, Granjas México, Iztacalco, CDMX",
            schedule = "Lunes a viernes 8:00–14:00 y 16:00–20:00",
            is24h = false, latitude = 19.3960254, longitude = -99.0923836,
            website = "https://www.upiicsa.ipn.mx/estudiantes/orientacion-juvenil.html",
            sortOrder = 2,
        ),
    )
}
