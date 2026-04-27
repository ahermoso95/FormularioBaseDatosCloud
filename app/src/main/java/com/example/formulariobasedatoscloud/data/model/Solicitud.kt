package com.example.formulariobasedatoscloud.data.model

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class Solicitud(
    @SerialName("id")
    val id: String? = null,
    
    @SerialName("titulo")
    val titulo: String,
    
    @SerialName("descripcion")
    val descripcion: String,
    
    @SerialName("categoria")
    val categoria: String,
    
    @SerialName("prioridad")
    val prioridad: Int,
    
    @SerialName("email")
    val email: String,
    
    @SerialName("estado")
    val estado: String = "enviado",
    
    @SerialName("created_at")
    val createdAt: String? = null
)

// Estados del formulario
sealed class FormState {
    object Idle : FormState()
    object Loading : FormState()
    data class Success(val id: String) : FormState()
    data class Error(val message: String, val errorType: ErrorType) : FormState()
}

// Tipos de error
enum class ErrorType {
    NETWORK,        // Sin conexión
    PERMISSION,     // 401/403
    SERVER,         // 500
    VALIDATION,     // Datos inválidos
    UNKNOWN         // Otro error
}

// Estado de la lista
sealed class ListState {
    object Loading : ListState()
    data class Success(val solicitudes: List<Solicitud>) : ListState()
    object Empty : ListState()
    data class Error(val message: String, val errorType: ErrorType) : ListState()
}
