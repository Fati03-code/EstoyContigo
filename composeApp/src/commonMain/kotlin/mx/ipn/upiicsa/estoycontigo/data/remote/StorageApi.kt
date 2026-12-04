package mx.ipn.upiicsa.estoycontigo.data.remote

import io.ktor.client.HttpClient
import io.ktor.client.request.bearerAuth
import io.ktor.client.request.delete
import io.ktor.client.request.get
import io.ktor.client.request.parameter
import io.ktor.client.request.patch
import io.ktor.client.request.setBody
import io.ktor.client.statement.bodyAsText
import io.ktor.http.ContentType
import io.ktor.http.HttpStatusCode
import io.ktor.http.contentType
import kotlin.io.encoding.Base64
import kotlin.io.encoding.ExperimentalEncodingApi
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.buildJsonObject
import kotlinx.serialization.json.jsonArray
import kotlinx.serialization.json.jsonObject
import kotlinx.serialization.json.jsonPrimitive
import kotlinx.serialization.json.put
import kotlinx.serialization.json.putJsonObject
import mx.ipn.upiicsa.estoycontigo.config.FirebaseConfig

/**
 * Fotos del diario guardadas como bytes en Firestore (users/{uid}/photos/{id}), porque
 * Cloud Storage exige el plan Blaze. Cada documento admite hasta [MAX_PHOTO_BYTES].
 */
@OptIn(ExperimentalEncodingApi::class)
class StorageApi(private val client: HttpClient, private val config: FirebaseConfig) {

    fun photoPath(uid: String, entryId: String) = "users/$uid/photos/$entryId"

    private fun url(path: String) = "${config.firestoreDocumentsUrl()}/$path"

    suspend fun uploadPhoto(idToken: String, path: String, bytes: ByteArray): String {
        require(bytes.size <= MAX_PHOTO_BYTES) { "Foto demasiado grande para respaldar" }
        val body = buildJsonObject {
            putJsonObject("fields") {
                putJsonObject("data") { put("bytesValue", Base64.encode(bytes)) }
                putJsonObject("size") { put("integerValue", bytes.size.toString()) }
            }
        }
        client.patch(url(path)) {
            bearerAuth(idToken)
            contentType(ContentType.Application.Json)
            setBody(body.toString())
        }.ensureSuccess()
        return path
    }

    suspend fun downloadPhoto(idToken: String, path: String): ByteArray {
        val text = client.get(url(path)) { bearerAuth(idToken) }.ensureSuccess().bodyAsText()
        val data = Json.parseToJsonElement(text).jsonObject["fields"]?.jsonObject?.get("data")
            ?.jsonObject?.get("bytesValue")?.jsonPrimitive?.content
            ?: error("Foto sin datos")
        return Base64.decode(data)
    }

    suspend fun listPhotos(idToken: String, uid: String): List<String> {
        val result = mutableListOf<String>()
        var pageToken: String? = null
        do {
            val text = client.get(url("users/$uid/photos")) {
                bearerAuth(idToken)
                parameter("pageSize", 300)
                parameter("mask.fieldPaths", "size")
                pageToken?.let { parameter("pageToken", it) }
            }.ensureSuccess().bodyAsText()
            val json = Json.parseToJsonElement(text).jsonObject
            json["documents"]?.jsonArray?.forEach { el ->
                el.jsonObject["name"]?.jsonPrimitive?.content
                    ?.let { "users/$uid/photos/${it.substringAfterLast('/')}" }
                    ?.let(result::add)
            }
            pageToken = json["nextPageToken"]?.jsonPrimitive?.content
        } while (pageToken != null)
        return result
    }

    suspend fun deletePhoto(idToken: String, path: String) {
        val response = client.delete(url(path)) { bearerAuth(idToken) }
        if (response.status != HttpStatusCode.NotFound) response.ensureSuccess()
    }

    companion object {
        /** Límite de Firestore: 1 MiB por documento, con margen para el nombre y los campos. */
        const val MAX_PHOTO_BYTES = 1_000_000
    }
}
