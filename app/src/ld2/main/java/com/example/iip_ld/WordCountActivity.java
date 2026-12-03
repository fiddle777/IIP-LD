package com.example.iip_ld;

import android.content.Intent;
import android.os.Bundle;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

public class WordCountActivity extends AppCompatActivity {
    // The text label that shows the text and then the result.
    private TextView countResult;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_word_count);
        // Take the text out of the Intent that opened this screen.
        String originalText = getIntent().getStringExtra(Intent.EXTRA_TEXT);
        countResult = findViewById(R.id.tvCountResult);
        // At first just show the text itself.
        countResult.setText(originalText);

        // Button "Paskaičiuok žodžius": count the words.
        findViewById(R.id.btnCalculateWords).setOnClickListener(v -> {
            // trim() removes spaces at the start and end.
            // split(" ") cuts the text at every space; the number of pieces = the number of words.
            String trimmedText = originalText.trim();
            int words = trimmedText.isEmpty() ? 0 : trimmedText.split(" ").length;
            countResult.setText("Sakinyje „" + originalText + "“ esti " + words + " žodžiai");
        });
    }

    // Runs when the phone's Back button is pressed.
    // Leave the result in the shared Intent (MainActivity reads it in onResume), then close.
    @Override
    public void onBackPressed() {
        MainActivity.wordCountIntent.putExtra("countedText", countResult.getText().toString());
        super.onBackPressed();
    }
}
