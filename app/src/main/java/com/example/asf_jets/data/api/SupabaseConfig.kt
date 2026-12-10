package com.example.asf_jets.data.api

object SupabaseConfig {
    const val BASE_URL = "https://tkgtswnuskiapvswecyd.supabase.co/rest/v1/"

    const val API_KEY = "sb_publishable_9lsS7eNmrNnGRxDuzeTNKA_4mEtafeS"

    // Header yang dikirim di setiap request
    const val H_KEY = "apikey: $API_KEY"

    // Schema "mobile": GET memakai Accept-Profile, POST/PATCH/DELETE memakai Content-Profile
    const val H_READ = "Accept-Profile: mobile"
    const val H_WRITE = "Content-Profile: mobile"
}