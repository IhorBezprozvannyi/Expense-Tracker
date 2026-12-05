package com.ihor.expensetracker.ui;

import android.view.LayoutInflater;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.ihor.expensetracker.data.Category;
import com.ihor.expensetracker.data.CategoryTotal;
import com.ihor.expensetracker.databinding.ItemCategoryTotalBinding;
import com.ihor.expensetracker.util.MoneyUtils;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class CategoryTotalAdapter extends RecyclerView.Adapter<CategoryTotalAdapter.ViewHolder> {

    private List<CategoryTotal> totals = new ArrayList<>();
    private Map<Integer, String> names = new HashMap<>();
    private long grandTotal = 0;

    public void setTotals(List<CategoryTotal> newTotals) {
        totals = newTotals;
        grandTotal = 0;
        for (CategoryTotal t : newTotals) grandTotal += t.total;
        notifyDataSetChanged();
    }

    public void setCategories(List<Category> categories) {
        names = new HashMap<>();
        for (Category c : categories) names.put(c.id, c.name);
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        return new ViewHolder(ItemCategoryTotalBinding.inflate(
                LayoutInflater.from(parent.getContext()), parent, false));
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        CategoryTotal t = totals.get(position);
        String name = names.get(t.categoryId);
        holder.binding.textName.setText(name != null ? name : "Unknown");
        holder.binding.textAmount.setText("€" + MoneyUtils.format(t.total));
        int percent = grandTotal == 0 ? 0 : (int) Math.round(100.0 * t.total / grandTotal);
        holder.binding.progress.setProgress(percent);
    }

    @Override
    public int getItemCount() {
        return totals.size();
    }

    static class ViewHolder extends RecyclerView.ViewHolder {
        final ItemCategoryTotalBinding binding;

        ViewHolder(ItemCategoryTotalBinding binding) {
            super(binding.getRoot());
            this.binding = binding;
        }
    }
}
