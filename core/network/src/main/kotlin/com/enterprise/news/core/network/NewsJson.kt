package com.enterprise.news.core.network

import kotlinx.serialization.json.Json

/**
 * Lenient on purpose: a remote API is allowed to add fields or send nulls without crashing the app.
 */
internal val NewsJson = Json {
    ignoreUnknownKeys = true
    coerceInputValues = true
    explicitNulls = false
}
