package com.ihrao.app;

import android.app.Activity;
import android.os.Bundle;
import android.graphics.Color;
import android.view.Gravity;
import android.widget.TextView;
import android.widget.LinearLayout;
import android.widget.Button;

public class MainActivity extends Activity {

    private LinearLayout layout;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        showLanguageScreen();
    }

    private void showLanguageScreen() {
        layout = new LinearLayout(this);
        layout.setOrientation(LinearLayout.VERTICAL);
        layout.setGravity(Gravity.CENTER);
        layout.setPadding(30, 30, 30, 30);
        layout.setBackgroundColor(Color.WHITE);

        TextView title = new TextView(this);
        title.setText("IHRAO");
        title.setTextSize(36);
        title.setTextColor(Color.BLUE);
        title.setGravity(Gravity.CENTER);

        TextView subtitle = new TextView(this);
        subtitle.setText("International Human Rights\nAmbassadors Organisation");
        subtitle.setTextSize(18);
        subtitle.setTextColor(Color.BLACK);
        subtitle.setGravity(Gravity.CENTER);

        TextView heading = new TextView(this);
        heading.setText("Select Language / भाषा निवडा");
        heading.setTextSize(22);
        heading.setTextColor(Color.BLACK);
        heading.setGravity(Gravity.CENTER);

        layout.addView(title);
        layout.addView(subtitle);
        layout.addView(heading);

        addLanguageButton("मराठी", "mr");
        addLanguageButton("हिंदी", "hi");
        addLanguageButton("English", "en");

        setContentView(layout);
    }

    private void addLanguageButton(String name, String language) {
        Button button = new Button(this);
        button.setText(name);
        layout.addView(button);

        button.setOnClickListener(v -> showWelcome(language));
    }

    private void showWelcome(String language) {
        String message;

        if (language.equals("mr")) {
            message = "IHRAO मध्ये आपले स्वागत आहे";
        } else if (language.equals("hi")) {
            message = "IHRAO में आपका स्वागत है";
        } else {
            message = "Welcome to IHRAO";
        }

        layout.removeAllViews();

        TextView welcome = new TextView(this);
        welcome.setText(message);
        welcome.setTextSize(24);
        welcome.setTextColor(Color.BLUE);
        welcome.setGravity(Gravity.CENTER);

        layout.addView(welcome);
    }
}
        layout.removeAllViews();

        TextView welcome = new TextView(this);
        welcome.setText(message);
        welcome.setTextSize(24);
        welcome.setTextColor(Color.BLUE);
        welcome.setGravity(Gravity.CENTER);

        layout.addView(welcome);
    }
}
        layout.addView(welcome);
    }
}
