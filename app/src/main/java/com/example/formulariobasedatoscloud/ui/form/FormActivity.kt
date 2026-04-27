package com.example.formulariobasedatoscloud.ui.form

import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.ArrayAdapter
import android.widget.Toast
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.core.widget.addTextChangedListener
import com.example.formulariobasedatoscloud.R
import com.example.formulariobasedatoscloud.data.model.ErrorType
import com.example.formulariobasedatoscloud.data.model.FormState
import com.example.formulariobasedatoscloud.databinding.ActivityFormBinding
import com.example.formulariobasedatoscloud.ui.list.ListActivity
import com.google.android.material.dialog.MaterialAlertDialogBuilder

class FormActivity : AppCompatActivity() {
    
    private lateinit var binding: ActivityFormBinding
    private val viewModel: FormViewModel by viewModels()
    
    private var selectedPrioridad = 0
    private var selectedCategoria = ""
    
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityFormBinding.inflate(layoutInflater)
        setContentView(binding.root)
        
        setupCategorias()
        setupListeners()
        setupObservers()
    }
    
    /**
     * Configura el dropdown de categorías
     */
    private fun setupCategorias() {
        val categorias = resources.getStringArray(R.array.categorias)
        val adapter = ArrayAdapter(this, android.R.layout.simple_dropdown_item_1line, categorias)
        binding.actvCategoria.setAdapter(adapter)
    }
    
    /**
     * Configura todos los listeners de la UI
     */
    private fun setupListeners() {
        // TextWatchers para validación en tiempo real
        binding.etTitulo.addTextChangedListener {
            val text = it.toString()
            viewModel.validateField("titulo", text)
            validateFormState()
        }
        
        binding.etDescripcion.addTextChangedListener {
            val text = it.toString()
            viewModel.validateField("descripcion", text)
            validateFormState()
        }
        
        binding.etEmail.addTextChangedListener {
            val text = it.toString()
            viewModel.validateField("email", text)
            validateFormState()
        }
        
        binding.actvCategoria.setOnItemClickListener { _, _, position, _ ->
            selectedCategoria = resources.getStringArray(R.array.categorias)[position]
            viewModel.validateField("categoria", selectedCategoria)
            validateFormState()
        }
        
        // RadioGroup para prioridad
        binding.rgPrioridad.setOnCheckedChangeListener { _, checkedId ->
            selectedPrioridad = when (checkedId) {
                R.id.rb1 -> 1
                R.id.rb2 -> 2
                R.id.rb3 -> 3
                R.id.rb4 -> 4
                R.id.rb5 -> 5
                else -> 0
            }
            viewModel.validateField("prioridad", "", selectedPrioridad)
            validateFormState()
        }
        
        // Botón enviar
        binding.btnEnviar.setOnClickListener {
            submitForm()
        }
        
        // Botón ver solicitudes
        binding.btnVerSolicitudes.setOnClickListener {
            val intent = Intent(this, ListActivity::class.java)
            startActivity(intent)
        }
    }
    
    /**
     * Configura los observers del ViewModel
     */
    private fun setupObservers() {
        // Observer de errores individuales
        viewModel.tituloError.observe(this) { error ->
            binding.tilTitulo.error = error
        }
        
        viewModel.descripcionError.observe(this) { error ->
            binding.tilDescripcion.error = error
        }
        
        viewModel.emailError.observe(this) { error ->
            binding.tilEmail.error = error
        }
        
        viewModel.categoriaError.observe(this) { error ->
            binding.tilCategoria.error = error
        }
        
        viewModel.prioridadError.observe(this) { error ->
            if (error != null) {
                binding.tvPrioridadError.text = error
                binding.tvPrioridadError.visibility = View.VISIBLE
            } else {
                binding.tvPrioridadError.visibility = View.GONE
            }
        }
        
        // Observer de validación del formulario
        viewModel.isFormValid.observe(this) { isValid ->
            binding.btnEnviar.isEnabled = isValid
        }
        
        // Observer del estado del formulario
        viewModel.formState.observe(this) { state ->
            handleFormState(state)
        }
    }
    
    /**
     * Valida el estado actual del formulario
     */
    private fun validateFormState() {
        viewModel.validateForm(
            binding.etTitulo.text.toString(),
            binding.etDescripcion.text.toString(),
            binding.etEmail.text.toString(),
            selectedCategoria,
            selectedPrioridad
        )
    }
    
    /**
     * Envía el formulario
     */
    private fun submitForm() {
        viewModel.submitSolicitud(
            binding.etTitulo.text.toString(),
            binding.etDescripcion.text.toString(),
            binding.etEmail.text.toString(),
            selectedCategoria,
            selectedPrioridad
        )
    }
    
    /**
     * Maneja los diferentes estados del formulario
     */
    private fun handleFormState(state: FormState) {
        when (state) {
            is FormState.Idle -> {
                showLoading(false)
                binding.tvEstado.visibility = View.GONE
            }
            
            is FormState.Loading -> {
                showLoading(true)
                binding.tvEstado.visibility = View.GONE
                binding.btnEnviar.isEnabled = false
            }
            
            is FormState.Success -> {
                showLoading(false)
                showSuccess(state.id)
            }
            
            is FormState.Error -> {
                showLoading(false)
                showError(state.message, state.errorType)
            }
        }
    }
    
    /**
     * Muestra/oculta el indicador de carga
     */
    private fun showLoading(isLoading: Boolean) {
        binding.progressBar.visibility = if (isLoading) View.VISIBLE else View.GONE
        binding.btnEnviar.isEnabled = !isLoading
        binding.btnVerSolicitudes.isEnabled = !isLoading
    }
    
    /**
     * Muestra mensaje de éxito
     */
    private fun showSuccess(id: String) {
        binding.tvEstado.apply {
            text = "✓ Solicitud enviada exitosamente"
            setTextColor(getColor(R.color.success))
            visibility = View.VISIBLE
        }
        
        Toast.makeText(this, "Solicitud creada con ID: $id", Toast.LENGTH_SHORT).show()
        
        // Limpiar formulario
        clearForm()
        
        // Resetear estado después de 3 segundos
        binding.tvEstado.postDelayed({
            viewModel.resetFormState()
        }, 3000)
    }
    
    /**
     * Muestra mensaje de error con opción de reintento
     */
    private fun showError(message: String, errorType: ErrorType) {
        binding.tvEstado.apply {
            text = "✗ $message"
            setTextColor(getColor(R.color.error))
            visibility = View.VISIBLE
        }
        
        // Mostrar diálogo según el tipo de error usando strings.xml
        when (errorType) {
            ErrorType.NETWORK -> {
                showRetryDialog(
                    getString(R.string.error_sin_conexion_titulo),
                    getString(R.string.error_sin_conexion_mensaje)
                )
            }
            ErrorType.PERMISSION -> {
                showInfoDialog(
                    getString(R.string.error_permisos_titulo),
                    getString(R.string.error_permisos_mensaje)
                )
            }
            ErrorType.SERVER -> {
                showRetryDialog(
                    getString(R.string.error_servidor_titulo),
                    getString(R.string.error_servidor_mensaje)
                )
            }
            ErrorType.VALIDATION -> {
                showInfoDialog(
                    getString(R.string.error_validacion_titulo),
                    getString(R.string.error_validacion_mensaje)
                )
            }
            ErrorType.UNKNOWN -> {
                showRetryDialog(
                    getString(R.string.error_desconocido_titulo),
                    getString(R.string.error_desconocido_mensaje)
                )
            }
        }
        
        // Permitir reintento
        binding.btnEnviar.isEnabled = true
    }
    
    /**
     * Muestra diálogo de reintento sin detalles técnicos
     */
    private fun showRetryDialog(title: String, message: String) {
        MaterialAlertDialogBuilder(this)
            .setTitle(title)
            .setMessage(message)
            .setPositiveButton(R.string.btn_reintentar) { _, _ ->
                submitForm()
            }
            .setNegativeButton(R.string.btn_cancelar) { dialog, _ ->
                dialog.dismiss()
                viewModel.resetFormState()
            }
            .setCancelable(false)
            .show()
    }
    
    /**
     * Muestra diálogo informativo sin detalles técnicos
     */
    private fun showInfoDialog(title: String, message: String) {
        MaterialAlertDialogBuilder(this)
            .setTitle(title)
            .setMessage(message)
            .setPositiveButton(R.string.btn_aceptar) { dialog, _ ->
                dialog.dismiss()
                viewModel.resetFormState()
            }
            .setCancelable(false)
            .show()
    }
    
    /**
     * Limpia el formulario
     */
    private fun clearForm() {
        binding.etTitulo.text?.clear()
        binding.etDescripcion.text?.clear()
        binding.etEmail.text?.clear()
        binding.actvCategoria.text?.clear()
        binding.rgPrioridad.clearCheck()
        selectedPrioridad = 0
        selectedCategoria = ""
        viewModel.clearErrors()
    }
}
