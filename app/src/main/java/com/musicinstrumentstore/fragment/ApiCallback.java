package com.musicinstrumentstore.fragment;

import android.widget.Toast;

import androidx.fragment.app.Fragment;


import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public abstract class ApiCallback<T> implements Callback<T> {
    private final Fragment fragment;

    protected ApiCallback(Fragment fragment) {
        this.fragment = fragment;
    }

    protected abstract void onSuccess(T body);

    protected void onError(int code) {
        toast("Что-то пошло не так");
    }

    protected void onNetworkError() {
        toast("Ошибка сети");
    }

    protected void onFinish() {
    }

    protected boolean isEmptyBodyAllowed() {
        return false;
    }

    @Override
    public void onResponse(Call<T> call, Response<T> response) {
        if (!isAlive()) return;
        onFinish();
        if (response.isSuccessful() && (response.body() != null || isEmptyBodyAllowed())) {
            onSuccess(response.body());
        } else {
            onError(response.code());
        }
    }

    @Override
    public void onFailure(Call<T> call, Throwable t) {
        if (call.isCanceled() || !isAlive()) return;
        onFinish();
        onNetworkError();
    }

    protected boolean isAlive() {
        return fragment.isAdded() && fragment.getView() != null;
    }

    protected void toast(String text) {
        if (isAlive()) Toast.makeText(fragment.requireContext(), text, Toast.LENGTH_SHORT).show();
    }
}

