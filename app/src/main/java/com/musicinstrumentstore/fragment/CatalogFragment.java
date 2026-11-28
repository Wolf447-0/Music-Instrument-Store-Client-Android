package com.musicinstrumentstore.fragment;

import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.widget.SearchView;
import androidx.fragment.app.Fragment;
import androidx.navigation.Navigation;
import androidx.recyclerview.widget.GridLayoutManager;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.facebook.shimmer.ShimmerFrameLayout;
import com.musicinstrumentstore.R;
import com.musicinstrumentstore.adapter.CatalogAdapter;
import com.musicinstrumentstore.adapter.HintAdapter;
import com.musicinstrumentstore.network_service.RetrofitClient;
import com.musicinstrumentstore.network_service.dto.response.CatalogProductsResponseDto;

import java.util.ArrayList;
import java.util.List;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class CatalogFragment extends Fragment {

    private RecyclerView catalogRecycler;
    private RecyclerView hintRecycler;
    private CatalogAdapter catalogAdapter;
    private List<CatalogProductsResponseDto> products;
    private ShimmerFrameLayout shimmerLayout;
    private SearchView searchView;
    private String currentSearchQuery = null;
    private String currentCategoryName = null;
    private int currentPage = 0;
    private final int PAGE_SIZE = 10;
    private boolean isLoading = false;
    private boolean isLastPage = false;
    private GridLayoutManager gridLayoutManager;
    private HintAdapter hintAdapter;
    private final Handler hintHandler = new Handler(Looper.getMainLooper());
    private Runnable hintRunnable;

    @Override
    public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
    }

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_catalog, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        products = new ArrayList<>();

        hintRecycler = view.findViewById(R.id.searchHintsRecycler);
        hintRecycler.setLayoutManager(new LinearLayoutManager(getContext()));
        hintAdapter = new HintAdapter(getContext(),new ArrayList<>(),name -> {
            cancelHintTimer();
            hintRecycler.setVisibility(View.GONE);
            searchView.setQuery(name, true);
        });
        hintRecycler.setAdapter(hintAdapter);
        searchView = view.findViewById(R.id.searchView);

        searchView.setOnQueryTextListener(new SearchView.OnQueryTextListener() {
            @Override
            public boolean onQueryTextSubmit(String query) {
                cancelHintTimer();
                hintRecycler.setVisibility(View.GONE);
                if (query != null && !query.trim().isEmpty()) {
                    currentSearchQuery = query.trim();
                    loadFirstPage();
                    searchView.clearFocus();
                }
                return true;
            }
            @Override
            public boolean onQueryTextChange(String newText) {
                cancelHintTimer();

                if (newText == null || newText.trim().isEmpty()) {
                    hintRecycler.setVisibility(View.GONE);
                    if (currentSearchQuery != null) {
                        currentSearchQuery = null;
                        loadFirstPage();
                    }
                } else {
                    hintRunnable = () -> loadHints(newText.trim());
                    hintHandler.postDelayed(hintRunnable, 400);
                }
                return true;
            }
        });

        searchView.setOnQueryTextFocusChangeListener((v, hasFocus) -> {
            if(hasFocus){
                if(hintAdapter.getItemCount() > 0){
                    hintRecycler.setVisibility(View.VISIBLE);
                }
            }
            else hintRecycler.setVisibility(View.GONE);
        });

        CatalogAdapter.OnProductCardClickListener onProductCardClickListener = new CatalogAdapter.OnProductCardClickListener() {
            @Override
            public void onProductCardClick(CatalogProductsResponseDto productCard, int position) {
                Bundle id = new Bundle();
                id.putInt("Product_id", productCard.getId());
                Navigation.findNavController(view).navigate(R.id.product_card, id);
            }

            @Override
            public void onAddToBasketProductCardClick(int productId) {
                RetrofitClient.getInstance(getContext()).getCatalogApi().addToCart(productId)
                        .enqueue(new Callback<Void>() {
                            @Override
                            public void onResponse(Call<Void> call, Response<Void> response) {
                                if (getContext() == null) return;
                                if (response.isSuccessful()) {
                                    Toast.makeText(getContext(), "Товар добавлен в корзину", Toast.LENGTH_SHORT).show();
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
        };

        catalogAdapter = new CatalogAdapter(getContext(), products, onProductCardClickListener);
        shimmerLayout = view.findViewById(R.id.shimmerLayout);

        catalogRecycler = view.findViewById(R.id.catalog_recycler);
        gridLayoutManager = new GridLayoutManager(getContext(), 2);
        catalogRecycler.setLayoutManager(gridLayoutManager);
        catalogRecycler.setAdapter(catalogAdapter);

        catalogRecycler.addOnScrollListener(new RecyclerView.OnScrollListener() {
            @Override
            public void onScrolled(@NonNull RecyclerView recyclerView, int dx, int dy) {
                super.onScrolled(recyclerView, dx, dy);

                if (dy > 0) {
                    int visibleItemCount = gridLayoutManager.getChildCount();
                    int totalItemCount = gridLayoutManager.getItemCount();
                    int pastVisibleItems = gridLayoutManager.findFirstVisibleItemPosition();

                    if (!isLoading && !isLastPage) {
                        if ((visibleItemCount + pastVisibleItems) >= totalItemCount) {
                            currentPage++;
                            loadNextPage();
                        }
                    }
                }
            }
        });

        if (getArguments() != null && getArguments().containsKey("CategoryName")) {
            currentCategoryName = getArguments().getString("CategoryName");
        } else {
            currentCategoryName = null;
        }

        loadFirstPage();
    }

    private void loadFirstPage() {
        isLoading = true;
        currentPage = 0;
        isLastPage = false;

        getCatalogCall(0).enqueue(new Callback<List<CatalogProductsResponseDto>>() {
            @Override
            public void onResponse(Call<List<CatalogProductsResponseDto>> call,
                                   Response<List<CatalogProductsResponseDto>> response) {
                isLoading = false;

                if (shimmerLayout != null) {
                    shimmerLayout.stopShimmer();
                    shimmerLayout.setVisibility(View.GONE);
                }

                if (response.isSuccessful() && response.body() != null) {
                    catalogRecycler.setVisibility(View.VISIBLE);
                    catalogAdapter.updateDate(response.body());
                    catalogRecycler.scrollToPosition(0);

                    if (response.body().size() < PAGE_SIZE) {
                        isLastPage = true;
                    }
                } else if (getContext() != null) {
                    Toast.makeText(getContext(), "Ошибка загрузки: " + response.code(), Toast.LENGTH_SHORT).show();
                }
            }

            @Override
            public void onFailure(Call<List<CatalogProductsResponseDto>> call, Throwable t) {
                isLoading = false;

                if (shimmerLayout != null) {
                    shimmerLayout.stopShimmer();
                    shimmerLayout.setVisibility(View.GONE);
                }
                if (getContext() != null) {
                    Toast.makeText(getContext(), "Ошибка сети", Toast.LENGTH_SHORT).show();
                }
            }
        });
    }

    private void loadNextPage() {
        isLoading = true;

        getCatalogCall(currentPage).enqueue(new Callback<List<CatalogProductsResponseDto>>() {
            @Override
            public void onResponse(Call<List<CatalogProductsResponseDto>> call,
                                   Response<List<CatalogProductsResponseDto>> response) {
                isLoading = false;

                if (response.isSuccessful() && response.body() != null) {
                    List<CatalogProductsResponseDto> newItems = response.body();
                    if (!newItems.isEmpty()) {
                        catalogAdapter.addItems(newItems);
                    }
                    if (newItems.size() < PAGE_SIZE) {
                        isLastPage = true;
                    }
                } else {
                    currentPage--;
                }
            }

            @Override
            public void onFailure(Call<List<CatalogProductsResponseDto>> call, Throwable t) {
                isLoading = false;
                currentPage--;
                if (getContext() != null) {
                    Toast.makeText(getContext(), "Ошибка сети", Toast.LENGTH_SHORT).show();
                }
            }
        });
    }

    private void loadHints(String query) {
        RetrofitClient.getInstance(getContext()).getCatalogApi()
                .getHints(query)
                .enqueue(new Callback<List<String>>() {
                    @Override
                    public void onResponse(Call<List<String>> call, Response<List<String>> response) {
                        if (getContext() == null || !searchView.hasFocus()) return;

                        if (response.isSuccessful() && response.body() != null && !response.body().isEmpty()) {
                            hintAdapter.updateHints(response.body());
                            hintRecycler.setVisibility(View.VISIBLE);
                        } else {
                            hintRecycler.setVisibility(View.GONE);
                        }
                    }

                    @Override
                    public void onFailure(Call<List<String>> call, Throwable t) {
                        hintRecycler.setVisibility(View.GONE);
                    }
                });
    }

    private Call<List<CatalogProductsResponseDto>> getCatalogCall(int page) {
        if (currentSearchQuery != null && !currentSearchQuery.isEmpty()) {
            return RetrofitClient.getInstance(getContext()).getCatalogApi()
                    .searchByName(currentSearchQuery, page, PAGE_SIZE);
        } else if (currentCategoryName != null) {
            return RetrofitClient.getInstance(getContext()).getCatalogApi()
                    .getAllFromCategory(currentCategoryName, page, PAGE_SIZE);
        } else {
            return RetrofitClient.getInstance(getContext()).getCatalogApi()
                    .getAllProduct(page, PAGE_SIZE);
        }
    }

    private void cancelHintTimer() {
        if (hintRunnable != null) {
            hintHandler.removeCallbacks(hintRunnable);
        }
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

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        cancelHintTimer();
    }
}