package com.musicinstrumentstore.network_service.api_interface;

import com.musicinstrumentstore.network_service.dto.response.ProductCardResponseDto;
import com.musicinstrumentstore.network_service.dto.response.CatalogProductsResponseDto;

import java.util.List;

import retrofit2.Call;
import retrofit2.http.DELETE;
import retrofit2.http.GET;
import retrofit2.http.POST;
import retrofit2.http.Path;
import retrofit2.http.Query;

public interface CatalogApi {

    @GET("/catalog/all")
    Call<List<CatalogProductsResponseDto>> getAllProduct(
            @Query("page") int page,
            @Query("size") int size
    );

    @GET("/catalog/category/{name}")
    Call<List<CatalogProductsResponseDto>> getAllFromCategory(
            @Path("name") String categoryName,
            @Query("page") int page,
            @Query("size") int size);

    @GET("/catalog/product/{id}")
    Call<ProductCardResponseDto> getProduct(@Path("id") int id);

    @GET("/catalog/search")
    Call<List<CatalogProductsResponseDto>> searchByName(
            @Query("name") String name,
            @Query("page") int page,
            @Query("size") int size);

    @GET("/catalog/search/hint")
    Call<List<String>> getHints(@Query("name") String name);
    @POST("/cart/add/{id}")
    Call<Void> addToCart(@Path("id") int id);
    @DELETE("/cart/remove/{id}")
    Call<Void> removeCard(@Path("id") int productId);

    @GET("/cart/products")
    Call<List<ProductCardResponseDto>> getAllBasketProduct();



}
