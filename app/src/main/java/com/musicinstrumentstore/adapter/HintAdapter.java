package com.musicinstrumentstore.adapter;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.musicinstrumentstore.R;

import java.util.List;

public class HintAdapter extends RecyclerView.Adapter<HintAdapter.ViewHolder> {
    private List<String> productNames;
    private final LayoutInflater inflater;
    private OnHintClickListener onHintClickListener;
    public interface OnHintClickListener{
        void OnHintClick(String name);
    }

    public HintAdapter(Context context, List<String> productNames, OnHintClickListener onHintClickListener) {
        this.inflater = LayoutInflater.from(context);
        this.productNames = productNames;
        this.onHintClickListener = onHintClickListener;
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        return new HintAdapter.ViewHolder(inflater.inflate(R.layout.hint,parent,false));
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        String name = productNames.get(position);
        holder.textView.setText(name);
        holder.itemView.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                int pos = holder.getAdapterPosition();
                if (pos != RecyclerView.NO_POSITION) {
                    onHintClickListener.OnHintClick(productNames.get(pos));
                }
            }
        });
    }

    @Override
    public int getItemCount() {
        return productNames.size();
    }

    public void updateHints(List<String> newNames){
        productNames.clear();
        productNames.addAll(newNames);
        notifyDataSetChanged();
    }

    public static class ViewHolder extends RecyclerView.ViewHolder{
        private TextView textView;
        ViewHolder(View view){
            super(view);
            textView = view.findViewById(R.id.textHint);
        }
    }
}
