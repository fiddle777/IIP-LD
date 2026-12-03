package com.example.iip_ld;

import android.content.Intent;
import android.os.Bundle;
import android.widget.EditText;

import androidx.appcompat.app.AppCompatActivity;

public class TextInputActivity extends AppCompatActivity {
    // The text box where the user types.
    private EditText textInput;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_text_input);
        textInput = findViewById(R.id.etInputText);
        // Pre-fill the box with the text MainActivity sent us (so the user can edit it).
        textInput.setText(getIntent().getStringExtra(Intent.EXTRA_TEXT));

        // The button: send the text back and close this screen.
        findViewById(R.id.btnConfirmText).setOnClickListener(v -> {
            sendTextBack();
            finish();
        });
    }

    // Runs when the phone's Back button is pressed.
    // We send the text back first, then let Android close the screen as usual.
    @Override
    public void onBackPressed() {
        sendTextBack();
        super.onBackPressed();
    }

    // Packs the typed text into an Intent and gives it back to MainActivity.
    // RESULT_OK tells MainActivity "everything went fine, here is the data".
    private void sendTextBack() {
        Intent result = new Intent();
        result.putExtra(Intent.EXTRA_TEXT, textInput.getText().toString());
        setResult(RESULT_OK, result);
    }
}
