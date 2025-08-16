package com.example.kwality.controller;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.kwality.R;

import java.util.List;

public class InvoiceAdapter extends RecyclerView.Adapter<InvoiceAdapter.InvoiceViewHolder> {

    private final List<InvoiceItem> invoiceItems;
    private final OnInvoiceClickListener listener;

    public InvoiceAdapter(List<InvoiceItem> invoiceItems,OnInvoiceClickListener listener) {
        this.invoiceItems = invoiceItems;
        this.listener = listener;
    }

    @NonNull
    @Override
    public InvoiceViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_solicitacao, parent, false);
        return new InvoiceViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull InvoiceViewHolder holder, int position) {
        InvoiceItem item = invoiceItems.get(position);
        holder.tvTitle.setText(item.titulo);
        holder.tvSubtitle.setText(item.subtitulo);
        holder.ivIcon.setImageResource(item.iconResId);

        if (item.subtitulo != null && item.subtitulo.contains("UNPAID")) {
            holder.btnAction.setVisibility(View.VISIBLE);
        } else {
            holder.btnAction.setVisibility(View.GONE);
        }
        // Clique no botão
        holder.btnAction.setOnClickListener(v -> {
            if (listener != null) {
                listener.onButtonClick(item);
            }
        });

        // Clique no item inteiro
        holder.itemView.setOnClickListener(v -> {
            if (listener != null) {
                listener.onItemClick(item);
            }
        });
    }

    @Override
    public int getItemCount() {
        return invoiceItems.size();
    }

    static class InvoiceViewHolder extends RecyclerView.ViewHolder {
        ImageView ivIcon;
        TextView tvTitle;
        TextView tvSubtitle;
        Button btnAction;

        public InvoiceViewHolder(@NonNull View itemView) {
            super(itemView);
            ivIcon = itemView.findViewById(R.id.ivIcon);
            tvTitle = itemView.findViewById(R.id.tvTitle);
            tvSubtitle = itemView.findViewById(R.id.tvSubtitle);
            btnAction = itemView.findViewById(R.id.btnAction);
        }
    }

    public interface OnInvoiceClickListener {
        void onItemClick(InvoiceItem item);
        void onButtonClick(InvoiceItem item);
    }

}
