package com.example.iip_ld;

import android.os.Bundle;

import androidx.appcompat.app.AppCompatActivity;

public class MainActivity extends AppCompatActivity {
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        // After rotating the phone, Android puts the fragments back by itself.
        // So we add the list only the very first time (otherwise we'd get two lists).
        if (savedInstanceState == null) {
            // A "transaction" is a group of fragment changes applied together with commit().
            getSupportFragmentManager().beginTransaction()
                    .add(R.id.list_container, new TextListFragment())
                    .commit();
        }
    }
}
