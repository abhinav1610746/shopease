package com.shopease.app.ui.adapter;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.shopease.app.R;
import com.shopease.app.data.model.Address;

import java.util.ArrayList;
import java.util.List;

public class AddressAdapter extends RecyclerView.Adapter<AddressAdapter.AddressVH> {
    public interface OnAddressActionListener {
        void onSelect(Address address);
        void onEdit(Address address);
        void onDelete(Address address);
    }

    private List<Address> items = new ArrayList<>();
    private final OnAddressActionListener listener;

    public AddressAdapter(OnAddressActionListener listener) {
        this.listener = listener;
    }

    public void setItems(List<Address> list) {
        this.items = list != null ? list : new ArrayList<>();
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public AddressVH onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View v = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_address, parent, false);
        return new AddressVH(v);
    }

    @Override
    public void onBindViewHolder(@NonNull AddressVH holder, int position) {
        Address a = items.get(position);
        holder.tvFullName.setText(a.getFullName());
        holder.tvLabel.setText(a.getLabel() != null ? a.getLabel().toUpperCase() : "HOME");
        holder.tvDefault.setVisibility(a.isDefault() ? View.VISIBLE : View.GONE);
        holder.tvAddress.setText(a.getFormattedAddress());
        holder.tvPhone.setText("Phone: +91 " + a.getPhone());

        holder.itemView.setOnClickListener(v -> listener.onSelect(a));
        holder.btnEdit.setOnClickListener(v -> listener.onEdit(a));
        holder.btnDelete.setOnClickListener(v -> listener.onDelete(a));
    }

    @Override
    public int getItemCount() {
        return items.size();
    }

    static class AddressVH extends RecyclerView.ViewHolder {
        TextView tvFullName, tvLabel, tvDefault, tvAddress, tvPhone, btnEdit, btnDelete;

        AddressVH(@NonNull View v) {
            super(v);
            tvFullName = v.findViewById(R.id.tvFullName);
            tvLabel = v.findViewById(R.id.tvLabel);
            tvDefault = v.findViewById(R.id.tvDefault);
            tvAddress = v.findViewById(R.id.tvAddress);
            tvPhone = v.findViewById(R.id.tvPhone);
            btnEdit = v.findViewById(R.id.btnEdit);
            btnDelete = v.findViewById(R.id.btnDelete);
        }
    }
}
