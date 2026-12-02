package com.example.bugtracker

import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import retrofit2.http.Body
import retrofit2.http.DELETE
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.PUT
import retrofit2.http.Path

interface IssueApi {
    @GET("issues") suspend fun getIssues(): List<Issue>
    @GET("issues/{id}") suspend fun getIssue(@Path("id") id: String): Issue
    @POST("issues") suspend fun create(@Body issue: Issue): Issue
    @PUT("issues/{id}") suspend fun update(@Path("id") id: String, @Body issue: Issue): Issue
    @DELETE("issues/{id}") suspend fun delete(@Path("id") id: String)
}

object RetrofitClient {
    // 10.0.2.2 is the address of your PC as seen from the Android emulator
    private const val BASE_URL = "http://10.0.2.2:3000/"

    val api: IssueApi = Retrofit.Builder()
        .baseUrl(BASE_URL)
        .addConverterFactory(GsonConverterFactory.create())
        .build()
        .create(IssueApi::class.java)
}
