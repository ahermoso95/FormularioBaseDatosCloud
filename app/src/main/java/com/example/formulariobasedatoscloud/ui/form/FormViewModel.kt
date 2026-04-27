package com.example.formulariobasedatoscloud.ui.form

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.formulariobasedatoscloud.data.model.FormState
import com.example.formulariobasedatoscloud.data.model.Solicitud
import com.example.formulariobasedatoscloud.data.repository.RepositoryException
import com.example.formulariobasedatoscloud.data.repository.SolicitudRepository
import com.example.formulariobasedatoscloud.utils.Validators
import kotlinx.coroutines.launch

class FormViewModel : ViewModel() {
    
    private val repository = SolicitudRepository()
    
    // Estado del formulario
    private val _formState = MutableLiveData<FormState>(FormState.Idle)
    val formState: LiveData<FormState> = _formState
    
    // Estado de validación del formulario
    private val _isFormValid = MutableLiveData(false)
    val isFormValid: LiveData<Boolean> = _isFormValid
    
    // Errores de validación individuales
    private val _tituloError = MutableLiveData<String?>()
    val tituloError: LiveData<String?> = _tituloError
    
    private val _descripcionError = MutableLiveData<String?>()
    val descripcionError: LiveData<String?> = _descripcionError
    
    private val _emailError = MutableLiveData<String?>()
    val emailError: LiveData<String?> = _emailError
    
    private val _categoriaError = MutableLiveData<String?>()
    val categoriaError: LiveData<String?> = _categoriaError
    
    private val _prioridadError = MutableLiveData<String?>()
    val prioridadError: LiveData<String?> = _prioridadError
    
    // Flag para prevenir doble envío
    private var isSubmitting = false
    
    /**
     * Valida un campo específico y actualiza su error
     */
    fun validateField(
        field: String,
        value: String,
        prioridad: Int = 0
    ) {
        when (field) {
            "titulo" -> {
                val result = Validators.validateTitulo(value)
                _tituloError.value = result.errorMessage
            }
            "descripcion" -> {
                val result = Validators.validateDescripcion(value)
                _descripcionError.value = result.errorMessage
            }
            "email" -> {
                val result = Validators.validateEmail(value)
                _emailError.value = result.errorMessage
            }
            "categoria" -> {
                val result = Validators.validateCategoria(value)
                _categoriaError.value = result.errorMessage
            }
            "prioridad" -> {
                val result = Validators.validatePrioridad(prioridad)
                _prioridadError.value = result.errorMessage
            }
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
    ) {
        // Validar cada campo
        validateField("titulo", titulo)
        validateField("descripcion", descripcion)
        validateField("email", email)
        validateField("categoria", categoria)
        validateField("prioridad", "", prioridad)
        
        // Actualizar estado general de validación
        _isFormValid.value = Validators.validateForm(
            titulo, descripcion, email, categoria, prioridad
        )
    }
    
    /**
     * Envía la solicitud a Supabase
     * Incluye protección anti-duplicado
     */
    fun submitSolicitud(
        titulo: String,
        descripcion: String,
        email: String,
        categoria: String,
        prioridad: Int
    ) {
        // Prevenir doble envío
        if (isSubmitting) {
            return
        }
        
        // Validar antes de enviar
        if (!Validators.validateForm(titulo, descripcion, email, categoria, prioridad)) {
            validateForm(titulo, descripcion, email, categoria, prioridad)
            return
        }
        
        isSubmitting = true
        _formState.value = FormState.Loading
        
        viewModelScope.launch {
            try {
                val solicitud = Solicitud(
                    titulo = titulo.trim(),
                    descripcion = descripcion.trim(),
                    email = email.trim(),
                    categoria = categoria,
                    prioridad = prioridad,
                    estado = "enviado"
                )
                
                val result = repository.insertSolicitud(solicitud)
                _formState.value = FormState.Success(result.id ?: "")
                
            } catch (e: RepositoryException) {
                _formState.value = FormState.Error(e.message, e.errorType)
            } catch (e: Exception) {
                _formState.value = FormState.Error(
                    "Error inesperado: ${e.message}",
                    com.example.formulariobasedatoscloud.data.model.ErrorType.UNKNOWN
                )
            } finally {
                // Permitir nuevo envío después de 2 segundos
                kotlinx.coroutines.delay(2000)
                isSubmitting = false
            }
        }
    }
    
    /**
     * Resetea el estado del formulario
     */
    fun resetFormState() {
        _formState.value = FormState.Idle
    }
    
    /**
     * Limpia todos los errores de validación
     */
    fun clearErrors() {
        _tituloError.value = null
        _descripcionError.value = null
        _emailError.value = null
        _categoriaError.value = null
        _prioridadError.value = null
        _isFormValid.value = false
    }
}
