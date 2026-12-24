package com.example.asf_jets.data.api

import com.example.asf_jets.data.model.BibitModel
import com.example.asf_jets.data.model.PesananModel
import com.example.asf_jets.data.model.StatusRequest
import com.example.asf_jets.data.model.UlasanModel
import com.example.asf_jets.data.model.UserModel
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.DELETE
import retrofit2.http.GET
import retrofit2.http.Headers
import retrofit2.http.PATCH
import retrofit2.http.POST
import retrofit2.http.Query

interface SupabaseApiService {

    @Headers(SupabaseConfig.H_KEY, SupabaseConfig.H_WRITE)
    @POST("users")
    suspend fun registerUser(@Body user: UserModel): Response<Unit>

    @Headers(SupabaseConfig.H_KEY, SupabaseConfig.H_READ)
    @GET("users")
    suspend fun getUserByUsername(
        @Query("username") username: String
    ): List<UserModel>

    @Headers(SupabaseConfig.H_KEY, SupabaseConfig.H_WRITE)
    @POST("pesanan")
    suspend fun buatPesanan(@Body pesanan: PesananModel): Response<Unit>

    @Headers(SupabaseConfig.H_KEY, SupabaseConfig.H_READ)
    @GET("pesanan")
    suspend fun getPesanan(
        @Query("username") usernameFilter: String,
        @Query("order") urutan: String
    ): List<PesananModel>

    @Headers(SupabaseConfig.H_KEY, SupabaseConfig.H_WRITE)
    @PATCH("pesanan")
    suspend fun ubahStatusPesanan(
        @Query("id") idFilter: String,
        @Body status: StatusRequest
    ): Response<Unit>

    @Headers(SupabaseConfig.H_KEY, SupabaseConfig.H_WRITE)
    @DELETE("pesanan")
    suspend fun hapusPesanan(@Query("id") idFilter: String): Response<Unit>

    @Headers(SupabaseConfig.H_KEY, SupabaseConfig.H_READ)
    @GET("ulasan")
    suspend fun getUlasan(@Query("order") urutan: String): List<UlasanModel>

    @Headers(SupabaseConfig.H_KEY, SupabaseConfig.H_WRITE)
    @POST("ulasan")
    suspend fun tambahUlasan(@Body ulasan: UlasanModel): Response<Unit>

    @Headers(SupabaseConfig.H_KEY, SupabaseConfig.H_WRITE)
    @PATCH("ulasan")
    suspend fun ubahUlasan(
        @Query("id") idFilter: String,
        @Body ulasan: UlasanModel
    ): Response<Unit>

    @Headers(SupabaseConfig.H_KEY, SupabaseConfig.H_WRITE)
    @DELETE("ulasan")
    suspend fun hapusUlasan(@Query("id") idFilter: String): Response<Unit>

    @Headers(SupabaseConfig.H_KEY, SupabaseConfig.H_READ)
    @GET("bibit")
    suspend fun getBibit(@Query("order") urutan: String): List<BibitModel>
}