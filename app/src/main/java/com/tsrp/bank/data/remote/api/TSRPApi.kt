package com.tsrp.bank.data.remote.api

import com.tsrp.bank.data.remote.dto.AccountDto
import com.tsrp.bank.data.remote.dto.GenericResponse
import com.tsrp.bank.data.remote.dto.LoginRequest
import com.tsrp.bank.data.remote.dto.LoginResponse
import com.tsrp.bank.data.remote.dto.TransactionDto
import com.tsrp.bank.data.remote.dto.TransferRequest
import com.tsrp.bank.data.remote.dto.TransferResponse
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.Path
import retrofit2.http.Query

/**
 * Retrofit-ready API definition. The app works fully offline against Room;
 * these endpoints can be wired to a real backend without changing UI/ViewModels.
 */
interface TSRPApi {

    @POST("auth/login")
    suspend fun login(@Body req: LoginRequest): LoginResponse

    @POST("auth/logout")
    suspend fun logout(): GenericResponse

    @POST("auth/forgot")
    suspend fun forgotPassword(@Body body: Map<String, String>): GenericResponse

    @GET("accounts")
    suspend fun accounts(): List<AccountDto>

    @GET("accounts/{number}/transactions")
    suspend fun transactions(
        @Path("number") accountNumber: String,
        @Query("limit") limit: Int = 50
    ): List<TransactionDto>

    @POST("transfers")
    suspend fun transfer(@Body req: TransferRequest): TransferResponse
}