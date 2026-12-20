package com.ihor.expensetracker.viewmodel;

import android.app.Application;

import androidx.annotation.NonNull;
import androidx.lifecycle.AndroidViewModel;
import androidx.lifecycle.LiveData;

import com.ihor.expensetracker.data.Category;
import com.ihor.expensetracker.data.Expense;
import com.ihor.expensetracker.data.ExpenseRepository;
import com.ihor.expensetracker.util.DateUtils;
import com.ihor.expensetracker.data.CategoryTotal;
import com.ihor.expensetracker.data.Settings;

import java.util.List;

public class ExpenseViewModel extends AndroidViewModel {

    private final ExpenseRepository repository;
    private final LiveData<List<Expense>> allExpenses;
    private final LiveData<List<Category>> allCategories;
    private final LiveData<Long> monthTotal;

    private final LiveData<Settings> settings;

    private final LiveData<List<CategoryTotal>> monthCategoryTotals;

    public ExpenseViewModel(@NonNull Application application) {
        super(application);
        repository = new ExpenseRepository(application);
        allExpenses = repository.getAllExpenses();
        allCategories = repository.getAllCategories();
        settings = repository.getSettings();

        long now = System.currentTimeMillis();
        monthTotal = repository.getTotalForRange(
                DateUtils.startOfMonth(now), DateUtils.endOfMonth(now));
        monthCategoryTotals = repository.getCategoryTotals(
                DateUtils.startOfMonth(now), DateUtils.endOfMonth(now));

    }

    public LiveData<List<Expense>> getAllExpenses() { return allExpenses; }
    public LiveData<List<Category>> getAllCategories() { return allCategories; }
    public LiveData<Settings> getSettings() { return settings; }
    public void setMonthlyBudget(long cents) { repository.setMonthlyBudget(cents); }

    public LiveData<Long> getMonthTotal() { return monthTotal; }

    public void addExpense(long amount, int categoryId, long date, String note) {
        Expense e = new Expense();
        e.amount = amount;
        e.categoryId = categoryId;
        e.date = date;
        e.note = note;
        repository.insertExpense(e);
    }

    public void updateExpense(Expense expense) { repository.updateExpense(expense); }
    public void deleteExpense(Expense expense) { repository.deleteExpense(expense); }
    public LiveData<List<CategoryTotal>> getMonthCategoryTotals() { return monthCategoryTotals; }
}
