package com.musicinstrumentstore.fragment;

import android.os.Bundle;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.navigation.Navigation;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import com.facebook.shimmer.Shimmer;
import com.facebook.shimmer.ShimmerFrameLayout;
import com.google.android.material.button.MaterialButton;
import com.musicinstrumentstore.R;
import com.musicinstrumentstore.network_service.RetrofitClient;
import com.musicinstrumentstore.network_service.dto.response.ProfileMinInfoResponseDto;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class ProfileFragment extends Fragment {

    private ShimmerFrameLayout shimmerLayout;
    private LinearLayout linearLayout;
    private TextView userName, userPhone;
    MaterialButton editProfileBtn, paymentBtn, settingsBtn;

    @Override
    public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

    }

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_profile, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        shimmerLayout = view.findViewById(R.id.shimmerLayout_profile);
        linearLayout = view.findViewById(R.id.profile);
        userName = view.findViewById(R.id.user_name);
        userPhone = view.findViewById(R.id.user_phone);

        RetrofitClient.getInstance(getContext()).getProfileApi()
                .getProfile().enqueue(new Callback<ProfileMinInfoResponseDto>() {
                    @Override
                    public void onResponse(Call<ProfileMinInfoResponseDto> call, Response<ProfileMinInfoResponseDto> response) {

                        if (shimmerLayout != null) {
                            shimmerLayout.stopShimmer();
                            shimmerLayout.setVisibility(View.GONE);
                        }
                        if(response.isSuccessful() && response.body() != null){
                            linearLayout.setVisibility(View.VISIBLE);
                            userName.setText(response.body().getUserName());
                            userPhone.setText(response.body().getphoneNumber());
                        }
                        else {
                            Toast.makeText(getContext(), "Что-то пошло не так...", Toast.LENGTH_SHORT).show();
                        }
                    }

                    @Override
                    public void onFailure(Call<ProfileMinInfoResponseDto> call, Throwable t) {
                        if (shimmerLayout != null) {
                            shimmerLayout.stopShimmer();
                            shimmerLayout.setVisibility(View.GONE);
                        }
                        Toast.makeText(getContext(), "Ошибка сети", Toast.LENGTH_SHORT).show();
                    }
                });

        initializeBtn();

        View.OnClickListener onClickListener = new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Button button = (Button) v;
                int id = button.getId();
                if(id == R.id.change_data){
                    Navigation.findNavController(view).navigate(R.id.profile_to_edit_profile);
                }
                else if (id == R.id.payment) {
                    Navigation.findNavController(view).navigate(R.id.profile_to_payment);
                }
                else if (id == R.id.settings) {
                    Navigation.findNavController(view).navigate(R.id.profile_to_settings);
                }
            }
        };

        setListener(onClickListener);
    }

    private void setListener(View.OnClickListener onClickListener){
        editProfileBtn.setOnClickListener(onClickListener);
        paymentBtn.setOnClickListener(onClickListener);
        settingsBtn.setOnClickListener(onClickListener);
    }

    private void initializeBtn(){
        editProfileBtn = getView().findViewById(R.id.change_data);
        paymentBtn = getView().findViewById(R.id.payment);
        settingsBtn = getView().findViewById(R.id.settings);
    }


    @Override
    public void onResume() {
        super.onResume();
        if (shimmerLayout != null && shimmerLayout.getVisibility() == View.VISIBLE) {
            shimmerLayout.startShimmer();
        }
    }

    @Override
    public void onPause() {
        if (shimmerLayout != null) {
            shimmerLayout.stopShimmer();
        }
        super.onPause();
    }
}