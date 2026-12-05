package com.ihor.expensetracker;

import android.os.Bundle;

import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.fragment.app.Fragment;
import androidx.fragment.app.FragmentManager;

import com.ihor.expensetracker.databinding.ActivityMainBinding;
import com.ihor.expensetracker.ui.OverviewFragment;
import com.ihor.expensetracker.ui.TransactionsFragment;

public class MainActivity extends AppCompatActivity {

    private ActivityMainBinding binding;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityMainBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        ViewCompat.setOnApplyWindowInsetsListener(binding.mainRoot, (v, insets) -> {
            Insets bars = insets.getInsets(
                    WindowInsetsCompat.Type.systemBars() | WindowInsetsCompat.Type.displayCutout());
            v.setPadding(bars.left, bars.top, bars.right, bars.bottom);
            return WindowInsetsCompat.CONSUMED;
        });

        binding.bottomNav.setOnItemSelectedListener(item -> {
            int id = item.getItemId();
            if (id == R.id.nav_overview) {
                showTab(new OverviewFragment());
            } else if (id == R.id.nav_transactions) {
                showTab(new TransactionsFragment());
            }
            return true;
        });

        // Tapping the current tab again closes an open form and returns to that tab
        binding.bottomNav.setOnItemReselectedListener(item ->
                getSupportFragmentManager().popBackStack(
                        null, FragmentManager.POP_BACK_STACK_INCLUSIVE));
    }

    private void showTab(Fragment fragment) {
        FragmentManager fm = getSupportFragmentManager();
        fm.popBackStack(null, FragmentManager.POP_BACK_STACK_INCLUSIVE); // forget any open form
        fm.beginTransaction().replace(R.id.fragmentContainer, fragment).commit();
    }

    /** Lets a fragment switch tabs, e.g. the "See all" button. */
    public void selectTab(int menuItemId) {
        binding.bottomNav.setSelectedItemId(menuItemId);
    }
}