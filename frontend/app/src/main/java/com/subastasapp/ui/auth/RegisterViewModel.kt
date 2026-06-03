package com.subastasapp.ui.auth

import android.net.Uri
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.subastasapp.data.model.request.CompleteRegistrationRequest
import com.subastasapp.data.model.request.PaymentMethodRequest
import com.subastasapp.data.model.response.PaymentMethodResponse
import com.subastasapp.data.repository.AuthRepository
import com.subastasapp.data.repository.UserRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import okhttp3.MediaType.Companion.toMediaTypeOrNull
import okhttp3.MultipartBody
import okhttp3.RequestBody.Companion.asRequestBody
import okhttp3.RequestBody.Companion.toRequestBody
import java.io.File

class RegisterViewModel(
    private val authRepository: AuthRepository,
    private val userRepository: UserRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow<UiState<Any>>(UiState.Idle)
    val uiState: StateFlow<UiState<Any>> = _uiState

    // Estado temporal para el flujo de 3 pasos
    var tempNombre = ""
    var tempApellido = ""
    var tempDomicilio = ""
    var tempPais = ""

    private val _paymentMethods = MutableStateFlow<List<PaymentMethodResponse>>(emptyList())
    val paymentMethods: StateFlow<List<PaymentMethodResponse>> = _paymentMethods

    fun registerStep1(
        nombre: String,
        apellido: String,
        domicilio: String,
        pais: String,
        frenteFile: File,
        dorsoFile: File
    ) {
        // En el backend real no hay soporte para fotos ni registro parcial.
        // Guardamos los datos localmente y avanzamos al paso 2.
        tempNombre = nombre
        tempApellido = apellido
        tempDomicilio = domicilio
        tempPais = pais
        _uiState.value = UiState.Success("Paso 1 completado")
    }

    fun completeRegistration(email: String, password: String) {
        viewModelScope.launch {
            _uiState.value = UiState.Loading
            try {
                // Ahora llamamos al ÚNICO endpoint real de registro del backend
                val request = com.subastasapp.data.model.request.RegisterRequest(
                    nombre = tempNombre,
                    apellido = tempApellido,
                    email = email,
                    password = password,
                    domicilioLegal = tempDomicilio,
                    paisOrigen = tempPais
                )
                
                val response = authRepository.register(request)
                if (response.isSuccessful) {
                    // El backend devuelve texto plano, no JSON, así que lo manejamos como éxito directamente
                    _uiState.value = UiState.Success("Paso 2 completado")
                } else {
                    val errorMsg = response.errorBody()?.string() ?: "Error desconocido"
                    _uiState.value = UiState.Error("Error: ${response.code()} - $errorMsg")
                }
            } catch (e: Exception) {
                _uiState.value = UiState.Error("Error de red: ${e.message}")
            }
        }
    }

    fun loadPaymentMethods() {
        // Simulado ya que no hay endpoint de user/payment-methods
        // En una app real, aquí llamaríamos a userRepository.getPaymentMethods()
    }

    fun addPaymentMethod(request: PaymentMethodRequest) {
        _uiState.value = UiState.Loading
        // Simulado: Agregamos localmente para la demo
        val newList = _paymentMethods.value.toMutableList()
        val description = when(request.type) {
            "BANK_ACCOUNT" -> "${request.banco} - ${request.cbu}"
            "CREDIT_CARD" -> "Visa **** ${request.numeroUltimos4}"
            else -> "Cheque ${request.banco} $${request.monto}"
        }
        newList.add(
            PaymentMethodResponse(
                id = (System.currentTimeMillis() % Int.MAX_VALUE).toInt(),
                tipo = request.type,
                descripcion = description,
                ultimosDigitos = request.numeroUltimos4,
                verificado = true
            )
        )
        _paymentMethods.value = newList
        _uiState.value = UiState.Success("Método agregado")
    }

    fun deletePaymentMethod(id: Int) {
        val newList = _paymentMethods.value.filter { it.id != id }
        _paymentMethods.value = newList
    }

    fun resetState() {
        _uiState.value = UiState.Idle
    }
}
