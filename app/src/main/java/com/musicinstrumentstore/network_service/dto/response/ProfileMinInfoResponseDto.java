package com.musicinstrumentstore.network_service.dto.response;

public class ProfileMinInfoResponseDto {
    private String userName;
    private String phoneNumber;

    public ProfileMinInfoResponseDto(String userName, String phoneNumber) {
        this.userName = userName;
        this.phoneNumber = phoneNumber;
    }

    public String getUserName() {
        return userName;
    }

    public void setUserName(String userName) {
        this.userName = userName;
    }

    public String getphoneNumber() {
        return phoneNumber;
    }

    public void setphoneNumber(String phone) {
        this.phoneNumber = phone;
    }
}
