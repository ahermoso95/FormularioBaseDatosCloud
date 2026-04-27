package com.example.formulariobasedatoscloud.data.repository

import com.example.formulariobasedatoscloud.data.model.ErrorType
import com.example.formulariobasedatoscloud.data.model.Solicitud
import com.example.formulariobasedatoscloud.data.remote.SupabaseClient
import io.github.jan.supabase.postgrest.from
import io.github.jan.supabase.postgrest.query.Order
import io.ktor.client.plugins.HttpRequestTimeoutException
import io.ktor.client.statement.HttpResponse
import io.ktor.http.HttpStatusCode
import java.io.IOException
import java.net.UnknownHostException

class SolicitudRepository {
    
    private val supabase = SupabaseClient.client
    
    /**
     * Inserta una nueva solicitud en Supabase
     * @throws RepositoryException con el tipo de error específico
     */
    suspend fun insertSolicitud(solicitud: Solicitud): Solicitud {
        try {
            val result = supabase.from("solicitudes")
                .insert(solicitud) {
                    select()
                }
                .decodeSingle<Solicitud>()
            
            return result
        } catch (e: Exception) {
            throw mapException(e)
        }
    }
    
    /**
     * Obtiene todas las solicitudes ordenadas por fecha descendente
     * @throws RepositoryException con el tipo de error específico
     */
    suspend fun getAllSolicitudes(): List<Solicitud> {
        try {
            val result = supabase.from("solicitudes")
                .select {
                    order("created_at", Order.DESCENDING)
                }
                .decodeList<Solicitud>()
            
            return result
        } catch (e: Exception) {
            throw mapException(e)
        }
    }
    
    /**
     * Mapea excepciones a RepositoryException con ErrorType apropiado
     * Proporciona mensajes amigables sin detalles técnicos
     */
    private fun mapException(e: Exception): RepositoryException {
        return when (e) {
            is UnknownHostException -> {
                RepositoryException(
                    "Sin conexión a internet. Verifica tu conexión.",
                    ErrorType.NETWORK,
                    e
                )
            }
            is IOException, is HttpRequestTimeoutException -> {
                RepositoryException(
                    "Error de conexión. Intenta nuevamente.",
                    ErrorType.NETWORK,
                    e
                )
            }
            else -> {
                // Intentar extraer código de estado HTTP si está disponible
                val errorMessage = e.message?.lowercase() ?: ""
                
                when {
                    errorMessage.contains("401") || errorMessage.contains("403") || 
                    errorMessage.contains("unauthorized") || errorMessage.contains("forbidden") -> {
                        RepositoryException(
                            "Error de autenticación. Contacta al administrador.",
                            ErrorType.PERMISSION,
                            e
                        )
                    }
                    errorMessage.contains("400") || errorMessage.contains("bad request") -> {
                        RepositoryException(
                            "Datos inválidos. Verifica el formulario.",
                            ErrorType.VALIDATION,
                            e
                        )
                    }
                    errorMessage.contains("500") || errorMessage.contains("502") || 
                    errorMessage.contains("503") || errorMessage.contains("504") ||
                    errorMessage.contains("server error") -> {
                        RepositoryException(
                            "Servidor no disponible. Intenta más tarde.",
                            ErrorType.SERVER,
                            e
                        )
                    }
                    errorMessage.contains("timeout") -> {
                        RepositoryException(
                            "La conexión tardó demasiado. Intenta nuevamente.",
                            ErrorType.NETWORK,
                            e
                        )
                    }
                    else -> {
                        RepositoryException(
                            "Error inesperado. Intenta nuevamente.",
                            ErrorType.UNKNOWN,
                            e
                        )
                    }
                }
            }
        }
    }
}

/**
 * Excepción personalizada para el repositorio
 */
class RepositoryException(
    override val message: String,
    val errorType: ErrorType,
    cause: Throwable? = null
) : Exception(message, cause)
