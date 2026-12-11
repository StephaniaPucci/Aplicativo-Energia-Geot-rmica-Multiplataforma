package com.example.geotermiamultiplatarforma

import io.github.jan.supabase.createSupabaseClient
import io.github.jan.supabase.auth.Auth
import io.github.jan.supabase.postgrest.Postgrest

object SupabaseConfig {

    val client = createSupabaseClient(
        supabaseUrl = "https://vrmzucowtivcjcjdqgio.supabase.co",
        supabaseKey = "sb_publishable_ErVjNzReLLaYmdITNEsf1w_mfpoFWtm"
    ) {
        install(Auth) {
            host = "recuperar-senha"
            scheme = "com.example.geotermiamultiplatarforma"
        }
        install(Postgrest)
    }
}
