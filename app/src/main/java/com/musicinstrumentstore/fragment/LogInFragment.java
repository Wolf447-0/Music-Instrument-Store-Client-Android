package com.musicinstrumentstore.fragment;

import android.os.Bundle;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.widget.AppCompatButton;
import androidx.fragment.app.Fragment;
import androidx.navigation.Navigation;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.ProgressBar;
import android.widget.Toast;

import com.google.android.material.textfield.TextInputEditText;
import com.google.android.material.textfield.TextInputLayout;
import com.musicinstrumentstore.R;
import com.musicinstrumentstore.network_service.RetrofitClient;
import com.musicinstrumentstore.network_service.TokenManager;
import com.musicinstrumentstore.network_service.dto.request.LogInRequestDto;
import com.musicinstrumentstore.network_service.dto.response.TokenResponseDto;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;


public class LogInFragment extends Fragment {

    private TextInputEditText username, password;
    private TextInputLayout tilUsername, tilPassword;
    private AppCompatButton logBtn;
    private ProgressBar progressBar;

    @Override
    public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
    }

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_log_in, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        username = view.findViewById(R.id.etLogin);
        password = view.findViewById(R.id.etPassword);
        tilUsername = view.findViewById(R.id.tilUsername);
        tilPassword = view.findViewById(R.id.tilPassword);


        logBtn = view.findViewById(R.id.btnLog);
        progressBar = view.findViewById(R.id.progressBar);
        TokenManager tokenManager = TokenManager.getInstance(getContext());

        logBtn.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                String newUserName = username.getText().toString().trim();
                String newPassword = password.getText().toString().trim();

                tilUsername.setError(newUserName.isEmpty() ? "Введите имя пользователя" : null);
                tilPassword.setError(newPassword.isEmpty() ? "Введите пароль" : null);
                if (newUserName.isEmpty() || newPassword.isEmpty()) return;

                logBtn.setVisibility(View.INVISIBLE);
                progressBar.setVisibility(View.VISIBLE);
                RetrofitClient.getInstance(getContext()).getAuthApi()
                        .loginUser(new LogInRequestDto(newUserName,newPassword))
                        .enqueue(new ApiCallback<TokenResponseDto>(LogInFragment.this) {
                            @Override
                            protected void onSuccess(TokenResponseDto body) {
                                tokenManager.saveTokens(body.getMyAccessToken(), body.getMyRefreshToken());
                                Navigation.findNavController(view).navigate(R.id.log_in_to_catalog);
                            }
                            @Override
                            protected void onError(int code) {
                                toast("Неверный логин или пароль");
                            }
                            @Override
                            protected void onFinish(){
                                progressBar.setVisibility(View.GONE);
                                logBtn.setVisibility(View.VISIBLE);
                            }

                        });
            }
        });


    }
}