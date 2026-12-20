package com.ihor.expensetracker.data;

import android.content.Context;
import androidx.room.Database;
import androidx.room.Room;
import androidx.room.RoomDatabase;
import androidx.annotation.NonNull;
import androidx.sqlite.db.SupportSQLiteDatabase;
import androidx.room.migration.Migration;

@Database(entities = {Category.class, Expense.class, Budget.class, Settings.class},
        version = 2, exportSchema = false)
public abstract class AppDatabase extends RoomDatabase {

    public abstract CategoryDAO categoryDao();
    public abstract ExpenseDAO expenseDao();
    public abstract BudgetDAO budgetDao();
    public abstract SettingsDAO settingsDao();

    private static volatile AppDatabase INSTANCE;

    static final Migration MIGRATION_1_2 = new Migration(1, 2) {
        @Override
        public void migrate(@NonNull SupportSQLiteDatabase db) {
            db.execSQL("ALTER TABLE settings ADD COLUMN monthlyBudget INTEGER NOT NULL DEFAULT 0");
        }
    };

    public static AppDatabase getInstance(Context context) {
        if (INSTANCE == null) {
            synchronized (AppDatabase.class) {
                if (INSTANCE == null) {
                    INSTANCE = Room.databaseBuilder(
                            context.getApplicationContext(),
                            AppDatabase.class,
                            "expense_tracker_db"
                    ).addCallback(SEED_CALLBACK)
                            .addMigrations(MIGRATION_1_2)
                            .build();
                }
            }
        }
        return INSTANCE;
    }
    private static final RoomDatabase.Callback SEED_CALLBACK = new RoomDatabase.Callback() {
        @Override
        public void onCreate(@NonNull SupportSQLiteDatabase db) {
            super.onCreate(db);
            String[][] defaults = {
                    {"Dining", "ic_dining"},
                    {"Groceries", "ic_groceries"},
                    {"Transport", "ic_transport"},
                    {"Shopping", "ic_shopping"},
                    {"Home", "ic_home"},
                    {"Health", "ic_health"},
                    {"Bills", "ic_bills"},
                    {"More", "ic_more"}
            };
            for (String[] c : defaults) {
                db.execSQL("INSERT INTO categories (name, icon) VALUES (?, ?)",
                        new Object[]{c[0], c[1]});
            }
        }
    };

}
