package com.musicinstrumentstore.network_service.api_interface;

import com.musicinstrumentstore.network_service.dto.request.ProfileFullInfoRequestDto;
import com.musicinstrumentstore.network_service.dto.response.ProfileFullInfoResponseDto;
import com.musicinstrumentstore.network_service.dto.response.ProfileMinInfoResponseDto;

import retrofit2.Call;
import retrofit2.http.Body;
import retrofit2.http.GET;
import retrofit2.http.POST;

public interface ProfileApi {

    @GET("/profile")
    public Call<ProfileMinInfoResponseDto> getProfile();

    @GET("/profile/full")
    public Call<ProfileFullInfoResponseDto> getEditProfile();

    @POST("/profile/save")
    public Call<Void> saveNewProfile(@Body ProfileFullInfoRequestDto profileFullInfoResponseDto);

    @POST("/logout")
    public Call<Void> logOut();

    @POST("/profile/remove")
    public Call<Void> removeProfile();
}
