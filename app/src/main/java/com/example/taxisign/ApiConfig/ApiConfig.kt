package com.example.taxisign

object ApiConfig {

    private const val BASE_URL =
        "http://192.168.1.33/taxisign_db/"

    const val REGISTER =
        BASE_URL + "registrar.php"

    const val LOGIN =
        BASE_URL + "login.php"
}