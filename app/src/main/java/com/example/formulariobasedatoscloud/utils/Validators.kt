package com.example.formulariobasedatoscloud.utils

import android.util.Patterns

object Validators {
    
    /**
     * Valida el título (5-60 caracteres)
     */
    fun validateTitulo(titulo: String): ValidationResult {
        return when {
            titulo.isBlank() -> ValidationResult(false, "El título es requerido")
            titulo.length < 5 -> ValidationResult(false, "El título debe tener al menos 5 caracteres")
            titulo.length > 60 -> ValidationResult(false, "El título no puede exceder 60 caracteres")
            else -> ValidationResult(true)
        }
    }
    
    /**
     * Valida la descripción (20-500 caracteres)
     */
    fun validateDescripcion(descripcion: String): ValidationResult {
        return when {
            descripcion.isBlank() -> ValidationResult(false, "La descripción es requerida")
            descripcion.length < 20 -> ValidationResult(false, "La descripción debe tener al menos 20 caracteres")
            descripcion.length > 500 -> ValidationResult(false, "La descripción no puede exceder 500 caracteres")
            else -> ValidationResult(true)
        }
    }
    
    /**
     * Valida el email
     */
    fun validateEmail(email: String): ValidationResult {
        return when {
            email.isBlank() -> ValidationResult(false, "El email es requerido")
            !Patterns.EMAIL_ADDRESS.matcher(email).matches() -> 
                ValidationResult(false, "Email inválido")
            else -> ValidationResult(true)
        }
    }
    
    /**
     * Valida la categoría
     */
    fun validateCategoria(categoria: String): ValidationResult {
        return when {
            categoria.isBlank() || categoria == "Selecciona una categoría" -> 
                ValidationResult(false, "Debes seleccionar una categoría")
            else -> ValidationResult(true)
        }
    }
    
    /**
     * Valida la prioridad (1-5)
     */
    fun validatePrioridad(prioridad: Int): ValidationResult {
        return when {
            prioridad < 1 || prioridad > 5 -> 
                ValidationResult(false, "Debes seleccionar una prioridad")
            else -> ValidationResult(true)
        }
    }
    
    /**
     * Valida todo el formulario
     */
    fun validateForm(
        titulo: String,
        descripcion: String,
        email: String,
        categoria: String,
        prioridad: Int
    ): Boolean {
        return validateTitulo(titulo).isValid &&
                validateDescripcion(descripcion).isValid &&
                validateEmail(email).isValid &&
                validateCategoria(categoria).isValid &&
                validatePrioridad(prioridad).isValid
    }
}

/**
 * Resultado de validación
 */
data class ValidationResult(
    val isValid: Boolean,
    val errorMessage: String? = null
)
