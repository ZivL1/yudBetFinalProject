package com.katza.yudbetfinalproject;

import android.content.Intent;
import android.os.Bundle;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.lifecycle.ViewModelProvider;

import com.katza.yudbetfinalproject.viewmodels.NetworkViewModel;

public class BaseActivity extends AppCompatActivity {
    protected NetworkViewModel networkViewModel;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_base);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });
        networkViewModel = new ViewModelProvider(this).get(NetworkViewModel.class);
        networkViewModel.getIsConnected().observe(this, isConnected -> {
            if (Boolean.FALSE.equals(isConnected)) {
                Intent intent = new Intent(this, NoInternetActivity.class);
                intent.addFlags(Intent.FLAG_ACTIVITY_SINGLE_TOP);
                startActivity(intent);
            }
        });
    }
    protected boolean isNetworkAvailable() {
        return networkViewModel != null && networkViewModel.isNetworkAvailable();
    }

}