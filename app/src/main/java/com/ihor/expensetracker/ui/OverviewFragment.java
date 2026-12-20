package com.ihor.expensetracker.ui;

import android.graphics.Color;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;
import androidx.recyclerview.widget.LinearLayoutManager;

import com.github.mikephil.charting.charts.PieChart;
import com.github.mikephil.charting.data.PieData;
import com.github.mikephil.charting.data.PieDataSet;
import com.github.mikephil.charting.data.PieEntry;
import com.github.mikephil.charting.formatter.PercentFormatter;
import com.github.mikephil.charting.utils.ColorTemplate;
import com.google.android.material.color.MaterialColors;
import com.ihor.expensetracker.MainActivity;
import com.ihor.expensetracker.R;
import com.ihor.expensetracker.data.Category;
import com.ihor.expensetracker.data.CategoryTotal;
import com.ihor.expensetracker.data.Expense;
import com.ihor.expensetracker.databinding.FragmentOverviewBinding;
import com.ihor.expensetracker.util.MoneyUtils;
import com.ihor.expensetracker.viewmodel.ExpenseViewModel;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

import android.text.InputType;
import android.widget.EditText;
import android.widget.FrameLayout;
import com.google.android.material.dialog.MaterialAlertDialogBuilder;

public class OverviewFragment extends Fragment {

    private FragmentOverviewBinding binding;
    private Map<Integer, String> categoryNames = new HashMap<>();
    private List<CategoryTotal> lastTotals = new ArrayList<>();

    private long lastSpent = 0;
    private long lastBudget = 0;
    private ExpenseViewModel viewModel;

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

        viewModel =
                new ViewModelProvider(requireActivity()).get(ExpenseViewModel.class);

        binding.textMonth.setText(
                new SimpleDateFormat("LLLL yyyy", Locale.getDefault()).format(new Date()));

        setupChart();

        ExpenseAdapter recentAdapter = new ExpenseAdapter();
        binding.recyclerRecent.setLayoutManager(new LinearLayoutManager(requireContext()));
        binding.recyclerRecent.setAdapter(recentAdapter);
        recentAdapter.setOnExpenseClickListener(this::openEditor);

        viewModel.getAllCategories().observe(getViewLifecycleOwner(), categories -> {
            recentAdapter.setCategories(categories);
            categoryNames = new HashMap<>();
            for (Category c : categories) categoryNames.put(c.id, c.name);
            refreshChart();
        });

        viewModel.getAllExpenses().observe(getViewLifecycleOwner(), expenses ->
                recentAdapter.submitList(
                        new ArrayList<>(expenses.subList(0, Math.min(5, expenses.size())))));

        viewModel.getMonthTotal().observe(getViewLifecycleOwner(), total -> {
            lastSpent = total == null ? 0 : total;
            binding.textMonthTotal.setText("€" + MoneyUtils.format(lastSpent));
            updateBudgetUi();
        });

        viewModel.getSettings().observe(getViewLifecycleOwner(), s -> {
            lastBudget = s == null ? 0 : s.monthlyBudget;
            updateBudgetUi();
        });

        binding.buttonEditBudget.setOnClickListener(v -> showBudgetDialog());

        viewModel.getMonthCategoryTotals().observe(getViewLifecycleOwner(), totals -> {
            lastTotals = totals;
            binding.textNoSpending.setVisibility(totals.isEmpty() ? View.VISIBLE : View.GONE);
            refreshChart();
        });

        binding.buttonSeeAll.setOnClickListener(v ->
                ((MainActivity) requireActivity()).selectTab(R.id.nav_transactions));
    }

    private void setupChart() {
        PieChart chart = binding.pieChart;
        int textColor = MaterialColors.getColor(chart, com.google.android.material.R.attr.colorOnSurface);

        chart.getDescription().setEnabled(false);
        chart.setDrawHoleEnabled(true);
        chart.setHoleColor(Color.TRANSPARENT);
        chart.setHoleRadius(60f);
        chart.setTransparentCircleRadius(0f);
        chart.setDrawEntryLabels(false);
        chart.setUsePercentValues(true);
        chart.setCenterTextSize(20f);
        chart.setCenterTextColor(textColor);
        chart.getLegend().setTextColor(textColor);
        chart.getLegend().setWordWrapEnabled(true);
    }

    private void refreshChart() {
        if (binding == null) return;
        PieChart chart = binding.pieChart;

        if (lastTotals.isEmpty()) {
            chart.setVisibility(View.GONE);
            return;
        }
        chart.setVisibility(View.VISIBLE);

        List<PieEntry> entries = new ArrayList<>();
        long sum = 0;
        for (CategoryTotal t : lastTotals) {
            String name = categoryNames.get(t.categoryId);
            String label = (name != null ? name : "Unknown") + " €" + MoneyUtils.format(t.total);
            entries.add(new PieEntry(t.total / 100f, label));
            sum += t.total;
        }

        List<Integer> colors = new ArrayList<>();
        for (int c : ColorTemplate.MATERIAL_COLORS) colors.add(c);
        for (int c : ColorTemplate.COLORFUL_COLORS) colors.add(c);

        PieDataSet set = new PieDataSet(entries, "");
        set.setColors(colors);
        set.setSliceSpace(2f);
        set.setValueTextSize(11f);
        set.setValueTextColor(Color.WHITE);

        PieData data = new PieData(set);
        data.setValueFormatter(new PercentFormatter(chart));

        chart.setData(data);
        chart.setCenterText("€" + MoneyUtils.format(sum));
        chart.invalidate();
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

    private void updateBudgetUi() {
        if (binding == null) return;

        if (lastBudget <= 0) {
            binding.textBudgetInfo.setText("No monthly budget set");
            binding.progressBudget.setVisibility(View.GONE);
            binding.buttonEditBudget.setText("Set budget");
            return;
        }

        long left = lastBudget - lastSpent;
        boolean over = left < 0;
        binding.textBudgetInfo.setText(over
                ? "€" + MoneyUtils.format(-left) + " over budget (€" + MoneyUtils.format(lastBudget) + ")"
                : "€" + MoneyUtils.format(left) + " left of €" + MoneyUtils.format(lastBudget));

        int normal = MaterialColors.getColor(binding.progressBudget,
                com.google.android.material.R.attr.colorPrimary);
        binding.progressBudget.setIndicatorColor(over ? Color.parseColor("#C62828") : normal);
        binding.progressBudget.setProgress(MoneyUtils.percentUsed(lastSpent, lastBudget));
        binding.progressBudget.setVisibility(View.VISIBLE);
        binding.buttonEditBudget.setText("Edit budget");
    }

    private void showBudgetDialog() {
        EditText input = new EditText(requireContext());
        input.setInputType(InputType.TYPE_CLASS_NUMBER | InputType.TYPE_NUMBER_FLAG_DECIMAL);
        input.setHint("Amount in €");
        if (lastBudget > 0) input.setText(MoneyUtils.format(lastBudget));

        FrameLayout holder = new FrameLayout(requireContext());
        int pad = (int) (20 * getResources().getDisplayMetrics().density);
        holder.setPadding(pad, pad / 2, pad, 0);
        holder.addView(input);

        new MaterialAlertDialogBuilder(requireContext())
                .setTitle("Monthly budget")
                .setView(holder)
                .setNegativeButton("Cancel", null)
                .setPositiveButton("Save", (dialog, which) -> {
                    long cents = MoneyUtils.parse(input.getText().toString());
                    if (cents >= 0) viewModel.setMonthlyBudget(cents); // invalid text gives -1: ignored
                })
                .show();
    }
}
