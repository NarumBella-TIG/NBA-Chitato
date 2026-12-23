package com.example.nba_chitato.Data.Api

import com.example.nba_chitato.Data.Model.HargaPupukModel
import com.example.nba_chitato.Data.Model.TransaksiModel
import com.example.nba_chitato.Data.Model.UserModel
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.DELETE
import retrofit2.http.GET
import retrofit2.http.Headers
import retrofit2.http.PATCH
import retrofit2.http.POST
import retrofit2.http.Query

// Accept-Profile untuk membaca (GET), Content-Profile untuk menulis (POST, PATCH, DELETE),
// keduanya berisi nama schema "mobile". Filter id memakai format id=eq.<angka>.
interface SupabaseApiService {

    /** ===== Tabel users ===== **/
    @Headers("apikey: $API_KEY", "Content-Profile: mobile")
    @POST("users")
    suspend fun register(@Body user: UserModel): Response<Unit>

    @Headers("apikey: $API_KEY", "Accept-Profile: mobile")
    @GET("users")
    suspend fun login(
        @Query("username") username: String, // eq.<username>
        @Query("password") password: String  // eq.<password>
    ): List<UserModel>

    /** ===== Tabel transaksi ===== **/
    @Headers("apikey: $API_KEY", "Accept-Profile: mobile")
    @GET("transaksi")
    suspend fun getTransaksi(
        @Query("username") username: String, // eq.<username>
        @Query("order") order: String = "created_at.desc"
    ): List<TransaksiModel>

    @Headers("apikey: $API_KEY", "Content-Profile: mobile")
    @POST("transaksi")
    suspend fun tambahTransaksi(@Body transaksi: TransaksiModel): Response<Unit>

    @Headers("apikey: $API_KEY", "Content-Profile: mobile")
    @PATCH("transaksi")
    suspend fun ubahTransaksi(@Query("id") id: String, @Body transaksi: TransaksiModel): Response<Unit>

    @Headers("apikey: $API_KEY", "Content-Profile: mobile")
    @DELETE("transaksi")
    suspend fun hapusTransaksi(@Query("id") id: String): Response<Unit>

    /** ===== Tabel harga_pupuk ===== **/
    @Headers("apikey: $API_KEY", "Accept-Profile: mobile")
    @GET("harga_pupuk")
    suspend fun getHargaPupuk(@Query("order") order: String = "id.asc"): List<HargaPupukModel>

    @Headers("apikey: $API_KEY", "Content-Profile: mobile")
    @POST("harga_pupuk")
    suspend fun tambahHargaPupuk(@Body pupuk: HargaPupukModel): Response<Unit>

    @Headers("apikey: $API_KEY", "Content-Profile: mobile")
    @PATCH("harga_pupuk")
    suspend fun ubahHargaPupuk(@Query("id") id: String, @Body pupuk: HargaPupukModel): Response<Unit>

    @Headers("apikey: $API_KEY", "Content-Profile: mobile")
    @DELETE("harga_pupuk")
    suspend fun hapusHargaPupuk(@Query("id") id: String): Response<Unit>
}
