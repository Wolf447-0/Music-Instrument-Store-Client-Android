package com.musicinstrumentstore.fragment.profile_fragment;

import android.content.res.ColorStateList;
import android.graphics.Color;
import android.os.Bundle;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.navigation.Navigation;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.Toast;

import com.google.android.material.card.MaterialCardView;
import com.musicinstrumentstore.R;
import com.musicinstrumentstore.network_service.RetrofitClient;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class SettingsFragment extends Fragment {
    private MaterialCardView brightTopicBtn, darkTopicBtn;
    private Button logOutOfProfile, removeProfile;

    @Override
    public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
    }

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_settings, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        initialize(view);
        brightTopicBtn.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                setColorAndStrokeWidth(brightTopicBtn);
                defoltColorAndStrokeWidth(darkTopicBtn);
            }
        });
        darkTopicBtn.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                setColorAndStrokeWidth(darkTopicBtn);
                defoltColorAndStrokeWidth(brightTopicBtn);
            }
        });

        logOutOfProfile.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                RetrofitClient.getInstance(getContext()).getProfileApi()
                        .logOut().enqueue(new Callback<Void>() {
                            @Override
                            public void onResponse(Call<Void> call, Response<Void> response) {
                                if (response.isSuccessful()) {
                                    Toast.makeText(getContext(), "Вы вышли из аккаунта", Toast.LENGTH_SHORT).show();
                                    Navigation.findNavController(view).navigate(R.id.settings_to_authorization);
                                }
                            }

                            @Override
                            public void onFailure(Call<Void> call, Throwable t) {
                                Toast.makeText(getContext(), "Ошибка сети", Toast.LENGTH_SHORT).show();
                            }
                        });
            }
        });

        removeProfile.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                RetrofitClient.getInstance(getContext()).getProfileApi()
                        .removeProfile().enqueue(new Callback<Void>() {
                            @Override
                            public void onResponse(Call<Void> call, Response<Void> response) {
                                if (response.isSuccessful()) {
                                    Toast.makeText(getContext(), "Вы удалили аккаунт", Toast.LENGTH_SHORT).show();
                                    Navigation.findNavController(view).navigate(R.id.settings_to_authorization);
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

    public void setColorAndStrokeWidth(MaterialCardView card) {
        card.setStrokeColor(Color.parseColor("#7A38FD"));
        card.setStrokeWidth(4);
    }

    public void defoltColorAndStrokeWidth(MaterialCardView card) {
        card.setStrokeColor((ColorStateList) null);
        card.setStrokeWidth(0);
    }

    public void initialize(View view) {
        brightTopicBtn = view.findViewById(R.id.brightTopic);
        darkTopicBtn = view.findViewById(R.id.darkTopic);
        logOutOfProfile = view.findViewById(R.id.log_out_profile_btn);
        removeProfile = view.findViewById(R.id.remove_profile_btn);
    }
}