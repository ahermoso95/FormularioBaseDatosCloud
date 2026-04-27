package com.example.formulariobasedatoscloud.ui.list

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.formulariobasedatoscloud.data.model.ListState
import com.example.formulariobasedatoscloud.data.model.Solicitud
import com.example.formulariobasedatoscloud.data.repository.RepositoryException
import com.example.formulariobasedatoscloud.data.repository.SolicitudRepository
import kotlinx.coroutines.launch

class ListViewModel : ViewModel() {
    
    private val repository = SolicitudRepository()
    
    // Estado del listado
    private val _listState = MutableLiveData<ListState>(ListState.Loading)
    val listState: LiveData<ListState> = _listState
    
    init {
        loadSolicitudes()
    }
    
    /**
     * Carga todas las solicitudes desde Supabase
     * Ordenadas por fecha descendente
     */
    fun loadSolicitudes() {
        _listState.value = ListState.Loading
        
        viewModelScope.launch {
            try {
                val solicitudes = repository.getAllSolicitudes()
                
                if (solicitudes.isEmpty()) {
                    _listState.value = ListState.Empty
                } else {
                    // Ordenar por fecha descendente (más reciente primero)
                    val sortedSolicitudes = solicitudes.sortedByDescending { it.createdAt }
                    _listState.value = ListState.Success(sortedSolicitudes)
                }
                
            } catch (e: RepositoryException) {
                _listState.value = ListState.Error(e.message, e.errorType)
            } catch (e: Exception) {
                _listState.value = ListState.Error(
                    "Error inesperado: ${e.message}",
                    com.example.formulariobasedatoscloud.data.model.ErrorType.UNKNOWN
                )
            }
        }
    }
    
    /**
     * Recarga las solicitudes
     */
    fun retry() {
        loadSolicitudes()
    }
}
