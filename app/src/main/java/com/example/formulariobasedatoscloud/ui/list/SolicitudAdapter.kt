package com.example.formulariobasedatoscloud.ui.list

import android.graphics.Color
import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.core.content.ContextCompat
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.example.formulariobasedatoscloud.R
import com.example.formulariobasedatoscloud.data.model.Solicitud
import com.example.formulariobasedatoscloud.databinding.ItemSolicitudBinding
import java.text.SimpleDateFormat
import java.util.*

class SolicitudAdapter : ListAdapter<Solicitud, SolicitudAdapter.SolicitudViewHolder>(SolicitudDiffCallback()) {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): SolicitudViewHolder {
        val binding = ItemSolicitudBinding.inflate(
            LayoutInflater.from(parent.context),
            parent,
            false
        )
        return SolicitudViewHolder(binding)
    }

    override fun onBindViewHolder(holder: SolicitudViewHolder, position: Int) {
        holder.bind(getItem(position))
    }

    class SolicitudViewHolder(
        private val binding: ItemSolicitudBinding
    ) : RecyclerView.ViewHolder(binding.root) {

        fun bind(solicitud: Solicitud) {
            binding.apply {
                // Título
                tvTitulo.text = solicitud.titulo
                
                // Descripción
                tvDescripcion.text = solicitud.descripcion
                
                // Prioridad con color según nivel
                tvPrioridad.text = "P: ${solicitud.prioridad}"
                tvPrioridad.setBackgroundColor(getPriorityColor(solicitud.prioridad))
                tvPrioridad.setTextColor(Color.WHITE)
                
                // Categoría
                tvCategoria.text = solicitud.categoria
                
                // Estado
                tvEstado.text = solicitud.estado
                tvEstado.setTextColor(
                    ContextCompat.getColor(
                        binding.root.context,
                        if (solicitud.estado == "Enviado") R.color.success else R.color.gray_medium
                    )
                )
                
                // Email
                tvEmail.text = solicitud.email
                
                // Fecha formateada
                tvFecha.text = solicitud.createdAt?.let { formatDate(it) } ?: "Sin fecha"
            }
        }

        /**
         * Retorna color según prioridad
         * 1 = Muy Alta (Rojo)
         * 2 = Alta (Naranja)
         * 3 = Media (Amarillo)
         * 4 = Baja (Azul)
         * 5 = Muy Baja (Verde)
         */
        private fun getPriorityColor(prioridad: Int): Int {
            return when (prioridad) {
                1 -> Color.parseColor("#D32F2F") // Rojo
                2 -> Color.parseColor("#F57C00") // Naranja
                3 -> Color.parseColor("#FBC02D") // Amarillo
                4 -> Color.parseColor("#1976D2") // Azul
                5 -> Color.parseColor("#388E3C") // Verde
                else -> Color.GRAY
            }
        }

        /**
         * Formatea la fecha en formato legible
         */
        private fun formatDate(dateString: String): String {
            return try {
                val inputFormat = SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss", Locale.getDefault())
                val outputFormat = SimpleDateFormat("dd/MM/yyyy HH:mm", Locale.getDefault())
                val date = inputFormat.parse(dateString)
                date?.let { outputFormat.format(it) } ?: dateString
            } catch (e: Exception) {
                dateString
            }
        }
    }

    class SolicitudDiffCallback : DiffUtil.ItemCallback<Solicitud>() {
        override fun areItemsTheSame(oldItem: Solicitud, newItem: Solicitud): Boolean {
            return oldItem.id == newItem.id
        }

        override fun areContentsTheSame(oldItem: Solicitud, newItem: Solicitud): Boolean {
            return oldItem == newItem
        }
    }
}
