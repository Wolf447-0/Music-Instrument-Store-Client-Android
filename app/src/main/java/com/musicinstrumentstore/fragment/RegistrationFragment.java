package com.musicinstrumentstore.fragment;

import android.os.Bundle;
import android.util.Patterns;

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
import com.musicinstrumentstore.network_service.dto.request.RegistrationRequestDto;
import com.musicinstrumentstore.network_service.dto.response.TokenResponseDto;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;


public class RegistrationFragment extends Fragment {

    private TextInputEditText username, email, password, address, flat, phone;
    private TextInputLayout tilUsername, tilEmail, tilPassword, tilAddress, tilFlat, tilPhone;
    private AppCompatButton regBtn;
    private ProgressBar progressBar;

    @Override
    public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
    }

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_registration, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        username = view.findViewById(R.id.etUsername);
        email = view.findViewById(R.id.etEmail);
        password = view.findViewById(R.id.etPassword);
        address = view.findViewById(R.id.etAddress);
        flat = view.findViewById(R.id.etFlat);
        phone = view.findViewById(R.id.etPhone);

        tilUsername = view.findViewById(R.id.tilUsername);
        tilEmail = view.findViewById(R.id.tilEmail);
        tilPassword = view.findViewById(R.id.tilPassword);
        tilAddress = view.findViewById(R.id.tilAddress);
        tilFlat = view.findViewById(R.id.tilFlat);
        tilPhone = view.findViewById(R.id.tilPhone);

        regBtn = view.findViewById(R.id.btnRegister);
        progressBar = view.findViewById(R.id.progressBar);
        TokenManager tokenManager = TokenManager.getInstance(getContext());

        regBtn.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {

                String newUserName = username.getText().toString().trim();
                String newEmail = email.getText().toString().trim();
                String newPassword = password.getText().toString().trim();
                String newAddress = address.getText().toString().trim();
                String flatText = flat.getText().toString().trim();
                String newPhone = phone.getText().toString().trim();

                if (!validate(newUserName, newEmail, newPassword, newAddress, flatText, newPhone)) return;

                int newFlat = Integer.parseInt(flatText);

                regBtn.setVisibility(View.INVISIBLE);
                progressBar.setVisibility(View.VISIBLE);
                RetrofitClient.getInstance(getContext()).getAuthApi()
                        .registerUser(new RegistrationRequestDto(newUserName,newEmail,newPassword,newAddress,newFlat,newPhone))
                        .enqueue(new ApiCallback<TokenResponseDto>(RegistrationFragment.this) {
                            @Override
                            protected void onSuccess(TokenResponseDto body) {
                                tokenManager.saveTokens(body.getMyAccessToken(), body.getMyRefreshToken());
                                Navigation.findNavController(view).navigate(R.id.reg_to_catalog);
                            }

                            @Override
                            protected void onError(int code) {
                                toast("Некорректные данные");
                            }

                            @Override
                            protected void onFinish(){
                                progressBar.setVisibility(View.GONE);
                                regBtn.setVisibility(View.VISIBLE);
                            }
                        });
            }
        });



    }

    private boolean validate(String name, String mail, String pass, String addr, String flatText, String tel) {
        boolean ok = true;

        if (name.length() < 3) { tilUsername.setError("Минимум 3 символа"); ok = false; }
        else tilUsername.setError(null);

        if (!Patterns.EMAIL_ADDRESS.matcher(mail).matches()) { tilEmail.setError("Некорректный email"); ok = false; }
        else tilEmail.setError(null);

        if (pass.length() < 6) { tilPassword.setError("Минимум 6 символов"); ok = false; }
        else tilPassword.setError(null);

        if (addr.isEmpty()) { tilAddress.setError("Введите адрес"); ok = false; }
        else tilAddress.setError(null);

        if (!flatText.matches("\\d{1,4}")) { tilFlat.setError("Введите номер квартиры"); ok = false; }
        else tilFlat.setError(null);

        if (tel.length() < 9) { tilPhone.setError("Некорректный телефон"); ok = false; }
        else tilPhone.setError(null);

        return ok;
    }
}