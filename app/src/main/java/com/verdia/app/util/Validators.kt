package com.verdia.app.util

/** Validaciones de formularios (funciones puras, fáciles de testear). */
object Validators {
    private val EMAIL_REGEX = Regex("^[A-Za-z0-9._%+-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$")

    fun email(value: String): String? = when {
        value.isBlank() -> "Introduce tu email"
        !EMAIL_REGEX.matches(value.trim()) -> "El email no tiene un formato válido"
        else -> null
    }

    fun password(value: String): String? = when {
        value.length < 6 -> "Mínimo 6 caracteres"
        value.none { it.isDigit() } -> "Incluye al menos un número"
        else -> null
    }

    fun name(value: String): String? = when {
        value.isBlank() -> "Introduce tu nombre"
        value.trim().length < 2 -> "El nombre es demasiado corto"
        else -> null
    }

    fun confirm(password: String, confirm: String): String? =
        if (password != confirm) "Las contraseñas no coinciden" else null
}
