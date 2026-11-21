package com.musicinstrumentstore.network_service.dto.response;

public class ProfileFullInfoResponseDto {
    private String userName;
    private String email;
    private String phone;
    private String address;
    private String flat;

    public ProfileFullInfoResponseDto(String userName, String email, String phone, String flat, String address) {
        this.userName = userName;
        this.email = email;
        this.phone = phone;
        this.flat = flat;
        this.address = address;
    }

    public String getUserName() {
        return userName;
    }

    public void setUserName(String userName) {
        this.userName = userName;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getPhone() {
        return phone;
    }

    public void setPhone(String phone) {
        this.phone = phone;
    }

    public String getAddress() {
        return address;
    }

    public void setAddress(String address) {
        this.address = address;
    }

    public String getFlat() {
        return flat;
    }

    public void setFlat(String flat) {
        this.flat = flat;
    }
}
