package com.example.formulariobasedatoscloud.ui.list

import android.os.Bundle
import android.view.View
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.formulariobasedatoscloud.R
import com.example.formulariobasedatoscloud.data.model.ErrorType
import com.example.formulariobasedatoscloud.data.model.ListState
import com.example.formulariobasedatoscloud.databinding.ActivityListBinding

class ListActivity : AppCompatActivity() {
    
    private lateinit var binding: ActivityListBinding
    private val viewModel: ListViewModel by viewModels()
    private val adapter = SolicitudAdapter()
    
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityListBinding.inflate(layoutInflater)
        setContentView(binding.root)
        
        setupToolbar()
        setupRecyclerView()
        setupListeners()
        setupObservers()
    }
    
    /**
     * Configura la toolbar
     */
    private fun setupToolbar() {
        binding.toolbar.setNavigationOnClickListener {
            finish()
        }
    }
    
    /**
     * Configura el RecyclerView
     */
    private fun setupRecyclerView() {
        binding.rvSolicitudes.apply {
            layoutManager = LinearLayoutManager(this@ListActivity)
            adapter = this@ListActivity.adapter
        }
    }
    
    /**
     * Configura los listeners
     */
    private fun setupListeners() {
        binding.btnRetry.setOnClickListener {
            viewModel.retry()
        }
    }
    
    /**
     * Configura los observers
     */
    private fun setupObservers() {
        viewModel.listState.observe(this) { state ->
            handleListState(state)
        }
    }
    
    /**
     * Maneja los diferentes estados del listado
     */
    private fun handleListState(state: ListState) {
        when (state) {
            is ListState.Loading -> {
                showLoading()
            }
            
            is ListState.Success -> {
                showContent(state.solicitudes)
            }
            
            is ListState.Empty -> {
                showEmptyState()
            }
            
            is ListState.Error -> {
                showError(state.message, state.errorType)
            }
        }
    }
    
    /**
     * Muestra el indicador de carga
     */
    private fun showLoading() {
        binding.apply {
            progressBar.visibility = View.VISIBLE
            rvSolicitudes.visibility = View.GONE
            llEmptyState.visibility = View.GONE
            llErrorState.visibility = View.GONE
        }
    }
    
    /**
     * Muestra el contenido con las solicitudes
     */
    private fun showContent(solicitudes: List<com.example.formulariobasedatoscloud.data.model.Solicitud>) {
        binding.apply {
            progressBar.visibility = View.GONE
            rvSolicitudes.visibility = View.VISIBLE
            llEmptyState.visibility = View.GONE
            llErrorState.visibility = View.GONE
        }
        
        adapter.submitList(solicitudes)
    }
    
    /**
     * Muestra el estado vacío
     */
    private fun showEmptyState() {
        binding.apply {
            progressBar.visibility = View.GONE
            rvSolicitudes.visibility = View.GONE
            llEmptyState.visibility = View.VISIBLE
            llErrorState.visibility = View.GONE
        }
    }
    
    /**
     * Muestra el estado de error con mensajes amigables según el tipo
     */
    private fun showError(message: String, errorType: ErrorType) {
        binding.apply {
            progressBar.visibility = View.GONE
            rvSolicitudes.visibility = View.GONE
            llEmptyState.visibility = View.GONE
            llErrorState.visibility = View.VISIBLE
            
            // Mostrar título y mensaje según el tipo de error
            when (errorType) {
                ErrorType.NETWORK -> {
                    tvErrorTitle.text = getString(R.string.error_sin_conexion_titulo)
                    tvErrorMessage.text = getString(R.string.error_sin_conexion_corto)
                }
                ErrorType.SERVER -> {
                    tvErrorTitle.text = getString(R.string.error_servidor_titulo)
                    tvErrorMessage.text = getString(R.string.error_servidor_corto)
                }
                ErrorType.PERMISSION -> {
                    tvErrorTitle.text = getString(R.string.error_permisos_titulo)
                    tvErrorMessage.text = getString(R.string.error_permisos_corto)
                }
                ErrorType.VALIDATION -> {
                    tvErrorTitle.text = getString(R.string.error_validacion_titulo)
                    tvErrorMessage.text = getString(R.string.error_validacion_corto)
                }
                ErrorType.UNKNOWN -> {
                    tvErrorTitle.text = getString(R.string.error_desconocido_titulo)
                    tvErrorMessage.text = getString(R.string.error_desconocido_corto)
                }
            }
        }
    }
}
