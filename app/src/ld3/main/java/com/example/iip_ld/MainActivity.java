package com.example.iip_ld;

import android.os.Bundle;
import android.widget.ArrayAdapter;
import android.widget.AutoCompleteTextView;
import android.widget.DatePicker;
import android.widget.EditText;
import android.widget.RatingBar;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.TimePicker;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.SwitchCompat;

import com.google.android.material.snackbar.Snackbar;

import java.io.FileOutputStream;
import java.io.IOException;

public class MainActivity extends AppCompatActivity {
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        // Connect Java variables to the controls in activity_main.xml.
        EditText name = findViewById(R.id.name);
        AutoCompleteTextView department = findViewById(R.id.department);
        RatingBar rating = findViewById(R.id.rating);
        TimePicker time = findViewById(R.id.time);
        DatePicker date = findViewById(R.id.date);
        Spinner city = findViewById(R.id.city);
        SwitchCompat active = findViewById(R.id.active);

        // Read the department list from strings.xml and use it for suggestions.
        // An Adapter turns a plain list of strings into rows the drop-down can show.
        String[] departments = getResources().getStringArray(R.array.departments);
        department.setAdapter(new ArrayAdapter<>(this,
                android.R.layout.simple_dropdown_item_1line, departments));
        // When a suggestion is tapped, show it in a Toast.
        department.setOnItemClickListener((parent, view, position, id) ->
                Toast.makeText(this, parent.getItemAtPosition(position).toString(),
                        Toast.LENGTH_SHORT).show());

        // Show the time in 24-hour format (no AM/PM).
        time.setIs24HourView(true);
        // The lab allows ratings from 1 to 4, so if it goes to 0, set it back to 1.
        rating.setOnRatingBarChangeListener((bar, value, fromUser) -> {
            if (value < 1) {
                bar.setRating(1);
            }
        });

        // "Saugoti" button: read the whole form and show the summary.
        findViewById(R.id.submit).setOnClickListener(view -> {
            String title = name.getText().toString().trim();
            // Join all values into one text with "+". getMonth() counts from 0, so we add 1.
            String summary = "Pavadinimas: " + title + "; sudėtingumas: " + (int) rating.getRating() + ";\n"
                    + "Laikas: " + time.getHour() + ":" + time.getMinute()
                    + ", data: " + date.getYear() + "-" + (date.getMonth() + 1) + "-" + date.getDayOfMonth() + "\n"
                    + "Padalinys: " + department.getText() + "; Miestas: " + city.getSelectedItem()
                    + "; Aktyvus: " + (active.isChecked() ? "Taip" : "Ne");
            // The file name is the name without spaces, plus ".txt".
            String fileName = title.replace(" ", "") + ".txt";

            // A Snackbar is a message bar at the bottom of the screen. It stays for 6000 ms (6 s).
            Snackbar snackbar = Snackbar.make(view, summary, 6000);
            // Let the summary use up to 10 lines (normally a Snackbar shows only 2).
            TextView message = snackbar.getView().findViewById(
                    com.google.android.material.R.id.snackbar_text);
            message.setMaxLines(10);

            // The button on the Snackbar: save the summary to a file.
            snackbar.setAction("Patvirtinu, informacija teisinga", action -> {
                try {
                    // openFileOutput creates the file in the app's private folder.
                    FileOutputStream file = openFileOutput(fileName, MODE_PRIVATE);
                    file.write(summary.getBytes());
                    file.close();
                    Toast.makeText(this, "Duomenys įrašyti sėkmingai:\n" + getFileStreamPath(fileName),
                            Toast.LENGTH_LONG).show();
                } catch (IOException e) {
                    Toast.makeText(this, "Nepavyko įrašyti duomenų", Toast.LENGTH_LONG).show();
                }
            });

            // Runs when the Snackbar closes. If it closed because the 6 seconds ran out,
            // the user did not confirm, so we tell them to try again.
            snackbar.addCallback(new Snackbar.Callback() {
                @Override
                public void onDismissed(Snackbar bar, int event) {
                    if (event == DISMISS_EVENT_TIMEOUT) {
                        Toast.makeText(MainActivity.this,
                                "Laikas baigėsi, bandykite dar kartą išsaugoti duomenis",
                                Toast.LENGTH_LONG).show();
                    }
                }
            });
            snackbar.show();
        });
    }
}
