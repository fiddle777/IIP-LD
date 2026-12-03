package com.example.iip_ld;

import android.app.TimePickerDialog;
import android.os.Bundle;
import android.view.ContextMenu;
import android.view.Menu;
import android.view.MenuItem;
import android.view.View;
import android.widget.TextView;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;

import java.util.Calendar;

public class MainActivity extends AppCompatActivity {
    private TextView timeResult;       // 1st row: shows the time difference result
    private TextView countResult;      // 2nd row: shows the character count result
    private TextView characterOutput;  // 3rd row: characters appear here one by one
    private String selectedText = "";  // text of the row that opened the context menu

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        timeResult = findViewById(R.id.time_result);
        countResult = findViewById(R.id.count_result);
        characterOutput = findViewById(R.id.character_output);

        // "These two rows have a context menu" (normally opened with a long press).
        registerForContextMenu(timeResult);
        registerForContextMenu(countResult);
        // Also open it with a normal short tap.
        timeResult.setOnClickListener(v -> openContextMenu(v));
        countResult.setOnClickListener(v -> openContextMenu(v));
    }

    // Android calls this once to build the options menu in the action bar.
    // "inflate" = turn the XML menu file into a real menu.
    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
        getMenuInflater().inflate(R.menu.actions, menu);
        return true;
    }

    // Android calls this when an options menu item is tapped. We check WHICH one by its id.
    @Override
    public boolean onOptionsItemSelected(MenuItem item) {
        if (item.getItemId() == R.id.exit) {
            // "Baigti" - close the app.
            finish();
            return true;
        }
        if (item.getItemId() == R.id.time_difference) {
            // "Valandų skirtumas" - open the time picker.
            chooseTime();
            return true;
        }
        return super.onOptionsItemSelected(item);
    }

    // Opens a clock dialog. After the user picks a time, shows the difference in minutes.
    private void chooseTime() {
        // Current time as "minutes since midnight".
        Calendar now = Calendar.getInstance();
        int nowMinutes = now.get(Calendar.HOUR_OF_DAY) * 60 + now.get(Calendar.MINUTE);

        TimePickerDialog picker = new TimePickerDialog(this, (view, hour, minute) -> {
            // Picked time as minutes since midnight, then subtract.
            // Math.abs makes the difference positive whether the time is earlier or later.
            int difference = Math.abs(nowMinutes - (hour * 60 + minute));
            String message = "Dabartinio ir pasirinkto laiko skirtumas: " + difference + " min.";

            // Show it in the first row AND in a pop-up window (AlertDialog).
            timeResult.setText(message);
            new AlertDialog.Builder(this)
                    .setTitle(R.string.time_title)
                    .setMessage(message)
                    .setPositiveButton(android.R.string.ok, null)
                    .show();
        }, now.get(Calendar.HOUR_OF_DAY), now.get(Calendar.MINUTE), true);
        picker.show();
    }

    // Android calls this to build the context menu. "view" is the row that was tapped.
    @Override
    public void onCreateContextMenu(ContextMenu menu, View view, ContextMenu.ContextMenuInfo info) {
        super.onCreateContextMenu(menu, view, info);
        // Remember the text of the tapped row.
        selectedText = ((TextView) view).getText().toString();
        getMenuInflater().inflate(R.menu.text_actions, menu);
    }

    // Android calls this when a context menu item is tapped.
    @Override
    public boolean onContextItemSelected(MenuItem item) {
        if (item.getItemId() == R.id.count_characters) {
            // Spaces and punctuation count too. Show the result in the 2nd row and in a pop-up.
            String message = "Simbolių skaičius tekste: " + selectedText.length();
            countResult.setText(message);
            new AlertDialog.Builder(this)
                    .setTitle(R.string.count_title)
                    .setMessage(message)
                    .setPositiveButton(android.R.string.ok, null)
                    .show();
            return true;
        }
        if (item.getItemId() == R.id.show_characters) {
            showCharacters(selectedText);
            return true;
        }
        return super.onContextItemSelected(item);
    }

    // Shows the text one character per second, using a background thread.
    private void showCharacters(String text) {
        characterOutput.setText("");

        // A Thread runs code "in parallel" with the rest of the app.
        // If we waited 1 second on the main (UI) thread, the whole app would freeze.
        new Thread(() -> {
            for (int i = 0; i < text.length(); i++) {
                // Wait 1000 ms = 1 second. Java requires the try/catch around sleep().
                try {
                    Thread.sleep(1000);
                } catch (InterruptedException e) {
                    return;
                }
                String character = String.valueOf(text.charAt(i));
                // Only the main (UI) thread may change what's on screen,
                // so we send this small job to it with runOnUiThread.
                runOnUiThread(() -> characterOutput.append(character));
            }
        }).start();
    }
}
