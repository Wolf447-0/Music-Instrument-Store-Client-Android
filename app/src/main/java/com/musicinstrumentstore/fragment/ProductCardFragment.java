package com.musicinstrumentstore.fragment;

import android.os.Bundle;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.navigation.Navigation;

import android.os.Handler;
import android.os.Looper;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import com.bumptech.glide.Glide;
import com.facebook.shimmer.ShimmerFrameLayout;
import com.google.android.material.bottomnavigation.BottomNavigationView;
import com.musicinstrumentstore.R;
import com.musicinstrumentstore.network_service.dto.response.ProductCardResponseDto;
import com.musicinstrumentstore.network_service.RetrofitClient;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;


public class ProductCardFragment extends Fragment {

    private ShimmerFrameLayout shimmerLayout;
    private ImageView imageProduct;
    private TextView nameProduct, descriptionProduct, priceProduct, categoryProduct;
    private Button payBtn, addToBasketBtn;
    private final String BASE_URL = "http://192.168.1.6:8080";

    @Override
    public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
    }

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_product_card, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        initialize(view);
        int id = getArguments().getInt("Product_id");

        RetrofitClient.getInstance(getContext()).getCatalogApi().getProduct(id).enqueue(new Callback<ProductCardResponseDto>() {
            @Override
            public void onResponse(Call<ProductCardResponseDto> call, Response<ProductCardResponseDto> response) {
                if (shimmerLayout != null) {
                    shimmerLayout.stopShimmer();
                    shimmerLayout.setVisibility(View.GONE);
                }
                if (response.isSuccessful() && response.body() != null){
                    imageProduct.setVisibility(View.VISIBLE);
                    nameProduct.setVisibility(View.VISIBLE);
                    descriptionProduct.setVisibility(View.VISIBLE);
                    priceProduct.setVisibility(View.VISIBLE);
                    categoryProduct.setVisibility(View.VISIBLE);
                    String FullUrl = BASE_URL + response.body().getImageUrl();
                    Glide.with(getContext())
                            .load(FullUrl)
                            .error(R.drawable.image_error)
                            .into(imageProduct);
                    nameProduct.setText(response.body().getName());
                    descriptionProduct.setText(response.body().getDescription());
                    priceProduct.setText(response.body().getPrice() + " BYN");
                    categoryProduct.setText(response.body().getCategoryName());
                }
            }

            @Override
            public void onFailure(Call<ProductCardResponseDto> call, Throwable t) {
                if (shimmerLayout != null) {
                    shimmerLayout.stopShimmer();
                    shimmerLayout.setVisibility(View.GONE);
                }
                Toast.makeText(getContext(), "Ошибка сети", Toast.LENGTH_SHORT).show();
            }
        });

        payBtn.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Navigation.findNavController(view).navigate(R.id.payment);
            }
        });

        addToBasketBtn.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                RetrofitClient.getInstance(getContext()).getCatalogApi().addToCart(id)
                        .enqueue(new Callback<Void>() {
                            @Override
                            public void onResponse(Call<Void> call, Response<Void> response) {
                                if (getContext() == null) return;
                                if (response.isSuccessful()) {
                                    Toast.makeText(getContext(), "Товар добавлен в корзину", Toast.LENGTH_SHORT).show();
                                    Navigation.findNavController(view).popBackStack();
                                    BottomNavigationView bottomNav = requireActivity().findViewById(R.id.bottom_navigation); // подставь свой ID из activity_main.xml
                                    bottomNav.setSelectedItemId(R.id.navigation_basket);
                                } else {
                                    Toast.makeText(getContext(), "Что-то пошло не так", Toast.LENGTH_SHORT).show();
                                }
                            }

                            @Override
                            public void onFailure(Call<Void> call, Throwable t) {
                                if (getContext() != null) {
                                    Toast.makeText(getContext(), "Ошибка сети", Toast.LENGTH_SHORT).show();
                                }
                            }
                        });
            }
        });
    }

    private void initialize(View view){
        categoryProduct = view.findViewById(R.id.productCategory);
        shimmerLayout = view.findViewById(R.id.shimmerLayout_card);
        imageProduct = view.findViewById(R.id.image_product_card);
        nameProduct = view.findViewById(R.id.product_name);
        priceProduct = view.findViewById(R.id.productPrice);
        descriptionProduct = view.findViewById(R.id.description_product);
        payBtn = view.findViewById(R.id.buy_now_btn);
        addToBasketBtn = view.findViewById(R.id.add_to_basket_btn);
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