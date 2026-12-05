package com.ihor.expensetracker.data;

import androidx.lifecycle.LiveData;
import androidx.room.Dao;
import androidx.room.Delete;
import androidx.room.Insert;
import androidx.room.Query;
import androidx.room.Update;

import java.util.List;

@Dao
public interface ExpenseDAO {

    @Insert
    void insert(Expense expense);

    @Update
    void update(Expense expense);

    @Delete
    void delete(Expense expense);

    @Query("SELECT * FROM expenses ORDER BY date DESC")
    LiveData<List<Expense>> getAllExpenses();

    @Query("SELECT SUM(amount) FROM expenses WHERE date BETWEEN :start AND :end")
    LiveData<Long> getTotalForRange(long start, long end);

    @Query("SELECT SUM(amount) FROM expenses WHERE categoryId = :categoryId AND date BETWEEN :start AND :end")
    LiveData<Long> getTotalForCategoryInRange(int categoryId, long start, long end);

    @Query("SELECT categoryId, SUM(amount) AS total FROM expenses " +
            "WHERE date BETWEEN :start AND :end GROUP BY categoryId ORDER BY total DESC")
    LiveData<List<CategoryTotal>> getCategoryTotals(long start, long end);
}