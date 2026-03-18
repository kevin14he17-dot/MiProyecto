package com.minimarket.data.network

import com.minimarket.data.dto.*
import retrofit2.Response
import retrofit2.http.*

interface ApiService {

    @POST("api/auth/login")
    suspend fun login(@Body credentials: LoginRequest): Response<ApiResponse<LoginResponse>>

    @GET("api/reports/summary")
    suspend fun getDashboardSummary(): Response<ApiResponse<DashboardSummaryResponse>>

    @POST("api/sales")
    suspend fun createSale(@Body saleRequest: SaleRequest): Response<ApiResponse<SaleResponse>>

    @GET("api/products")
    suspend fun getProducts(
        @Query("page") page: Int = 1,
        @Query("limit") limit: Int = 100
    ): Response<ApiResponse<List<ProductResponse>>>

    @POST("api/products")
    suspend fun createProduct(@Body product: ProductRequest): Response<ApiResponse<ProductResponse>>

    @PUT("api/products/{id}")
    suspend fun updateProduct(
        @Path("id") id: Int,
        @Body product: ProductRequest
    ): Response<ApiResponse<ProductResponse>>

    @DELETE("api/products/{id}")
    suspend fun deleteProduct(@Path("id") id: Int): Response<ApiResponse<Unit>>

    @GET("api/inventory")
    suspend fun getInventory(
        @Query("page") page: Int = 1,
        @Query("limit") limit: Int = 50
    ): Response<ApiResponse<List<InventoryResponse>>>

    @POST("api/cash-drawer/open")
    suspend fun openCashDrawer(@Body request: OpenCashRequest): Response<ApiResponse<CashDrawerResponse>>

    @POST("api/cash-drawer/close")
    suspend fun closeCashDrawer(@Body request: CloseCashRequest): Response<ApiResponse<CashDrawerResponse>>

    @GET("api/cash-drawer/current")
    suspend fun getCurrentCashDrawer(): Response<ApiResponse<CashDrawerResponse>>

    @GET("api/cash-drawer/summary/{id}")
    suspend fun getCashSummary(@Path("id") id: Int): Response<ApiResponse<CashSummaryResponse>>

    @GET("api/reports/sales")
    suspend fun getSalesReport(@Query("days") days: Int = 7): Response<ApiResponse<List<SalesReportResponse>>>

    @GET("api/reports/top-products")
    suspend fun getTopProducts(@Query("limit") limit: Int = 10): Response<ApiResponse<List<TopProductResponse>>>
}
