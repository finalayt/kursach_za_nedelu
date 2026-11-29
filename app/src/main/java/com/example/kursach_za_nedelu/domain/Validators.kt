package com.example.kursach_za_nedelu.domain

/** Правило проверки значения. Возвращает текст ошибки или null, если значение верно. */
fun interface Validator<T> {
    fun validate(value: T): String?
}

class LoginValidator(private val minLength: Int = 3) : Validator<String> {
    override fun validate(value: String): String? =
        if (value.trim().length < minLength) "Логин должен быть не короче $minLength символов" else null
}

class PasswordValidator(private val minLength: Int = 6) : Validator<String> {
    override fun validate(value: String): String? =
        if (value.length < minLength) "Пароль должен быть не короче $minLength символов" else null
}

/** Пустая почта допустима, непустая должна иметь вид name@domain.zone. */
class EmailValidator : Validator<String> {
    private val pattern = Regex("^[^@\\s]+@[^@\\s]+\\.[^@\\s]+$")
    override fun validate(value: String): String? {
        val v = value.trim()
        return if (v.isEmpty() || pattern.matches(v)) null else "Некорректная почта"
    }
}

/** Пустой номер допустим, непустой: цифры, пробелы, скобки, дефисы, необязательный плюс. */
class PhoneValidator : Validator<String> {
    private val pattern = Regex("^\\+?[0-9\\s\\-()]{5,20}$")
    override fun validate(value: String): String? {
        val v = value.trim()
        return if (v.isEmpty() || pattern.matches(v)) null else "Некорректный номер телефона"
    }
}

class RatingValidator : Validator<Int> {
    override fun validate(value: Int): String? =
        if (value in 1..10) null else "Оценка должна быть от 1 до 10"
}
