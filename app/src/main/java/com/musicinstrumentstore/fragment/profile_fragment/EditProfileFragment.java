package com.musicinstrumentstore.fragment.profile_fragment;

import android.os.Bundle;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.widget.AppCompatButton;
import androidx.fragment.app.Fragment;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;

import com.musicinstrumentstore.R;
import com.musicinstrumentstore.network_service.RetrofitClient;
import com.musicinstrumentstore.network_service.dto.request.ProfileFullInfoRequestDto;
import com.musicinstrumentstore.network_service.dto.response.ProfileFullInfoResponseDto;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class EditProfileFragment extends Fragment {
    private ProgressBar progressBar;
    private LinearLayout linearLayout;
    private EditText userAddress, userFlat, userPhone, userEmail;
    private TextView userName;
    private AppCompatButton saveBtn;

    @Override
    public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
    }

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_edit_profile, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        initialize(view);

        RetrofitClient.getInstance(getContext()).getProfileApi()
                .getEditProfile().enqueue(new Callback<ProfileFullInfoResponseDto>() {
                    @Override
                    public void onResponse(Call<ProfileFullInfoResponseDto> call, Response<ProfileFullInfoResponseDto> response) {
                        if (response.isSuccessful() && response.body() != null) {
                            linearLayout.setVisibility(View.VISIBLE);
                            progressBar.setVisibility(View.GONE);
                            userName.setText(response.body().getUserName());
                            userAddress.setText(response.body().getAddress());
                            userFlat.setText(response.body().getFlat());
                            userPhone.setText(response.body().getPhone());
                            userEmail.setText(response.body().getEmail());
                        } else {
                            Toast.makeText(getContext(), "Что-то пошло не так...", Toast.LENGTH_SHORT).show();
                        }
                    }

                    @Override
                    public void onFailure(Call<ProfileFullInfoResponseDto> call, Throwable t) {
                        Toast.makeText(getContext(), "Ошибка сети", Toast.LENGTH_SHORT).show();
                    }
                });

        saveBtn.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                RetrofitClient.getInstance(getContext()).getProfileApi()
                        .saveNewProfile(getNewInfo())
                        .enqueue(new Callback<Void>() {
                            @Override
                            public void onResponse(Call<Void> call, Response<Void> response) {
                                if (response.isSuccessful()) {
                                    Toast.makeText(getContext(), "Данные сохранены", Toast.LENGTH_SHORT).show();
                                }
                            }

                            @Override
                            public void onFailure(Call<Void> call, Throwable t) {
                                Toast.makeText(getContext(), "Ошибка сети", Toast.LENGTH_SHORT).show();
                            }
                        });
            }
        });

    }

    private ProfileFullInfoRequestDto getNewInfo(){
        return new ProfileFullInfoRequestDto(
                userEmail.getText().toString(),
                userPhone.getText().toString(),
                userFlat.getText().toString(),
                userAddress.getText().toString()
        );
    }

    private void initialize(View view) {
        linearLayout = view.findViewById(R.id.edit_profile_layout);
        progressBar = view.findViewById(R.id.progressBar_editProfile);
        userName = view.findViewById(R.id.userName);
        userAddress = view.findViewById(R.id.userAddress);
        userFlat = view.findViewById(R.id.userFlat);
        userPhone = view.findViewById(R.id.userPhone);
        userEmail = view.findViewById(R.id.userEmail);
        saveBtn = view.findViewById(R.id.save);
    }
}