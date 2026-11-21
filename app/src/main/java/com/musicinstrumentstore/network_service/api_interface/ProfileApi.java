package com.musicinstrumentstore.network_service.api_interface;

import com.musicinstrumentstore.network_service.dto.response.ProfileFullInfoResponseDto;
import com.musicinstrumentstore.network_service.dto.response.ProfileMinInfoResponseDto;

import retrofit2.Call;
import retrofit2.http.GET;

public interface ProfileApi {

    @GET("/profile")
    public Call<ProfileMinInfoResponseDto> getProfile();

    @GET("/profile/full")
    public Call<ProfileFullInfoResponseDto> getEditProfile();
}
