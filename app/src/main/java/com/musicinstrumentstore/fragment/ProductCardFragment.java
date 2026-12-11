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
    private final String BASE_URL = "http://192.168.1.13:8080";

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

        RetrofitClient.getInstance(getContext()).getCatalogApi()
                .getProduct(id).enqueue(new ApiCallback<ProductCardResponseDto>(this) {
                    @Override
                    protected void onSuccess(ProductCardResponseDto body) {
                        makeVisible(view);
                        String FullUrl = BASE_URL + body.getImageUrl();
                        Glide.with(getContext())
                                .load(FullUrl)
                                .error(R.drawable.image_error)
                                .into(imageProduct);
                        nameProduct.setText(body.getName());
                        descriptionProduct.setText(body.getDescription());
                        priceProduct.setText(body.getPrice() + " BYN");
                        categoryProduct.setText(body.getCategoryName());
                    }

                    @Override
                    protected void onFinish() {
                        if (shimmerLayout != null) {
                            shimmerLayout.stopShimmer();
                            shimmerLayout.setVisibility(View.GONE);
                        }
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
                        .enqueue(new ApiCallback<Void>(ProductCardFragment.this) {
                            @Override
                            protected void onSuccess(Void body) {
                                toast("Товар добавлен в корзину");
                                Navigation.findNavController(view).popBackStack();
                                BottomNavigationView bottomNav = requireActivity().findViewById(R.id.bottom_navigation); // подставь свой ID из activity_main.xml
                                bottomNav.setSelectedItemId(R.id.navigation_basket);
                            }
                            @Override
                            protected boolean isEmptyBodyAllowed() {
                                return true;
                            }
                            @Override
                            protected void onError(int code) {
                                toast("Что-то пошло не так");
                            }

                        });
            }
        });
    }

    private void initialize(View view) {
        categoryProduct = view.findViewById(R.id.productCategory);
        shimmerLayout = view.findViewById(R.id.shimmerLayout_card);
        imageProduct = view.findViewById(R.id.image_product_card);
        nameProduct = view.findViewById(R.id.product_name);
        priceProduct = view.findViewById(R.id.productPrice);
        descriptionProduct = view.findViewById(R.id.description_product);
        payBtn = view.findViewById(R.id.buy_now_btn);
        addToBasketBtn = view.findViewById(R.id.add_to_basket_btn);
    }

    private void makeVisible(View view) {
        imageProduct.setVisibility(View.VISIBLE);
        nameProduct.setVisibility(View.VISIBLE);
        descriptionProduct.setVisibility(View.VISIBLE);
        priceProduct.setVisibility(View.VISIBLE);
        categoryProduct.setVisibility(View.VISIBLE);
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