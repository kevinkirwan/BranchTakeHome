package com.kevinkirwansoftware.branchtakehome.data.remote

import java.io.IOException

class ApiException(
    val code: Int,
    message: String,
) : IOException("HTTP $code: $message")
