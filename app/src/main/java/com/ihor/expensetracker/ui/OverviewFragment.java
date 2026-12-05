package com.ihor.expensetracker.ui;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;
import androidx.recyclerview.widget.LinearLayoutManager;

import com.ihor.expensetracker.MainActivity;
import com.ihor.expensetracker.R;
import com.ihor.expensetracker.data.Expense;
import com.ihor.expensetracker.databinding.FragmentOverviewBinding;
import com.ihor.expensetracker.util.MoneyUtils;
import com.ihor.expensetracker.viewmodel.ExpenseViewModel;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.Locale;

public class OverviewFragment extends Fragment {

    private FragmentOverviewBinding binding;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        binding = FragmentOverviewBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        ExpenseViewModel viewModel =
                new ViewModelProvider(requireActivity()).get(ExpenseViewModel.class);

        // Month name, e.g. "November 2026"
        binding.textMonth.setText(
                new SimpleDateFormat("LLLL yyyy", Locale.getDefault()).format(new Date()));

        // Recent expenses (reuses the same adapter as the Transactions screen)
        ExpenseAdapter recentAdapter = new ExpenseAdapter();
        binding.recyclerRecent.setLayoutManager(new LinearLayoutManager(requireContext()));
        binding.recyclerRecent.setAdapter(recentAdapter);
        recentAdapter.setOnExpenseClickListener(this::openEditor);

        // Totals per category
        CategoryTotalAdapter totalsAdapter = new CategoryTotalAdapter();
        binding.recyclerCategoryTotals.setLayoutManager(new LinearLayoutManager(requireContext()));
        binding.recyclerCategoryTotals.setAdapter(totalsAdapter);

        viewModel.getAllCategories().observe(getViewLifecycleOwner(), categories -> {
            recentAdapter.setCategories(categories);
            totalsAdapter.setCategories(categories);
        });

        viewModel.getAllExpenses().observe(getViewLifecycleOwner(), expenses ->
                recentAdapter.submitList(
                        new ArrayList<>(expenses.subList(0, Math.min(5, expenses.size())))));

        viewModel.getMonthTotal().observe(getViewLifecycleOwner(), total ->
                binding.textMonthTotal.setText(
                        "€" + MoneyUtils.format(total == null ? 0 : total)));

        viewModel.getMonthCategoryTotals().observe(getViewLifecycleOwner(), totals -> {
            totalsAdapter.setTotals(totals);
            binding.textNoSpending.setVisibility(totals.isEmpty() ? View.VISIBLE : View.GONE);
        });

        binding.buttonSeeAll.setOnClickListener(v ->
                ((MainActivity) requireActivity()).selectTab(R.id.nav_transactions));
    }

    private void openEditor(Expense expense) {
        requireActivity().getSupportFragmentManager()
                .beginTransaction()
                .replace(R.id.fragmentContainer, AddExpenseFragment.newInstance(expense))
                .addToBackStack(null)
                .commit();
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }
}
