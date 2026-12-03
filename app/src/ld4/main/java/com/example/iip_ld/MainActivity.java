package com.example.iip_ld;

import android.content.SharedPreferences;
import android.os.Bundle;
import android.view.GestureDetector;
import android.view.MotionEvent;
import android.webkit.WebView;
import android.webkit.WebViewClient;
import android.widget.EditText;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

public class MainActivity extends AppCompatActivity {
    private EditText address;               // the address box at the top
    private WebView browser;                // the area that shows the web page
    private SharedPreferences preferences;  // small storage that survives app restarts
    private boolean warnedAboutExit;        // true if we already showed the "next Back closes" warning

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        address = findViewById(R.id.address);
        browser = findViewById(R.id.browser);
        preferences = getPreferences(MODE_PRIVATE);

        // Many sites need JavaScript to show properly.
        browser.getSettings().setJavaScriptEnabled(true);
        // With a WebViewClient, clicked links open HERE instead of in the Chrome app.
        browser.setWebViewClient(new WebViewClient());

        // Double tap on the empty address box puts "https://www" in it.
        // GestureDetector is a helper that recognises gestures like double taps.
        GestureDetector doubleTap = new GestureDetector(this,
                new GestureDetector.SimpleOnGestureListener() {
                    @Override
                    public boolean onDoubleTapEvent(MotionEvent event) {
                        // Only when the finger is lifted after the 2nd tap, and the box is empty.
                        // post(...) runs the code right after the box finishes handling the tap,
                        // so the cursor ends up after "https://www".
                        if (event.getActionMasked() == MotionEvent.ACTION_UP && address.length() == 0) {
                            address.post(() -> {
                                address.setText("https://www");
                                address.setSelection(address.length());
                            });
                        }
                        return false;
                    }
                });
        // Give every touch on the address box to the gesture detector.
        // Returning false lets the box still work normally (cursor, keyboard...).
        address.setOnTouchListener((view, event) -> {
            doubleTap.onTouchEvent(event);
            return false;
        });

        // "Užkrauti tinklapį" button: open the typed address.
        findViewById(R.id.load_page).setOnClickListener(view -> {
            String url = address.getText().toString().trim();
            // Let the user type just "ktu.lt" - we add "https://" in front.
            if (!url.startsWith("http")) {
                url = "https://" + url;
            }
            warnedAboutExit = false;
            browser.loadUrl(url);
        });

        // Read the address saved last time ("" if there is none yet).
        String lastUrl = preferences.getString("lastUrl", "");
        if (lastUrl.isEmpty()) {
            // First start: show the instructions text (from strings.xml) as a tiny web page.
            browser.loadDataWithBaseURL(null, getString(R.string.browser_instructions),
                    "text/html", "UTF-8", null);
        } else {
            // Not the first start: show the last address and open that page.
            address.setText(lastUrl);
            browser.loadUrl(lastUrl);
        }
    }

    // Runs when the app goes off the screen (Home, Back, another app...).
    // We save the address of the page that is open right now.
    @Override
    protected void onStop() {
        super.onStop();
        String url = browser.getUrl();
        if (url != null && url.startsWith("http")) {
            preferences.edit().putString("lastUrl", url).apply();
        }
    }

    // Runs when the phone's Back button is pressed.
    @Override
    public void onBackPressed() {
        if (browser.canGoBack()) {
            // There is a previous page - go to it.
            browser.goBack();
            warnedAboutExit = false;
        } else if (warnedAboutExit) {
            // Already warned once - now close the app as usual.
            super.onBackPressed();
        } else {
            // Nowhere to go back: warn first.
            warnedAboutExit = true;
            Toast.makeText(this, R.string.back_warning, Toast.LENGTH_LONG).show();
        }
    }
}
