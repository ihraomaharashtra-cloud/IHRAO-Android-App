
package com.ihrao.app;

import android.app.Activity;
import android.os.Bundle;
import android.graphics.Color;
import android.view.Gravity;
import android.widget.TextView;
import android.widget.LinearLayout;
import android.widget.Button;
import android.widget.EditText;

public class MainActivity extends Activity {

    LinearLayout layout;
    String selectedLanguage = "mr";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        showLanguageScreen();
    }

    private void showLanguageScreen() {
        layout = new LinearLayout(this);
        layout.setOrientation(LinearLayout.VERTICAL);
        layout.setGravity(Gravity.CENTER);
        layout.setPadding(25, 25, 25, 25);
        layout.setBackgroundColor(Color.WHITE);

        addText("IHRAO", 36, Color.BLUE);
        addText("International Human Rights\nAmbassadors Organisation", 18, Color.BLACK);
        addText("Select Language / भाषा निवडा", 22, Color.BLACK);

        addButton("मराठी", "mr");
        addButton("हिंदी", "hi");
        addButton("English", "en");

        setContentView(layout);
    }

    private void addText(String value, int size, int color) {
        TextView text = new TextView(this);
        text.setText(value);
        text.setTextSize(size);
        text.setTextColor(color);
        text.setGravity(Gravity.CENTER);
        layout.addView(text);
    }

    private void addButton(String name, String language) {
        Button button = new Button(this);
        button.setText(name);
        layout.addView(button);
        button.setOnClickListener(v -> {
            selectedLanguage = language;
            showHomeScreen();
        });
    }

    private void showHomeScreen() {
        layout.removeAllViews();

        if (selectedLanguage.equals("mr")) {
            addText("IHRAO मुख्य पृष्ठ", 28, Color.BLUE);
            addMenu("सदस्य नोंदणी");
            addMenu("सदस्य लॉगिन");
            addMenu("डिजिटल ओळखपत्र");
            addMenu("तक्रार नोंदणी");
            addMenu("नियुक्तीपत्र");
            addMenu("पदाधिकारी यादी");
            addMenu("Admin Login");
        } else if (selectedLanguage.equals("hi")) {
            addText("IHRAO मुख्य पृष्ठ", 28, Color.BLUE);
            addMenu("सदस्य पंजीकरण");
            addMenu("सदस्य लॉगिन");
            addMenu("डिजिटल पहचान पत्र");
            addMenu("शिकायत पंजीकरण");
            addMenu("नियुक्ति पत्र");
            addMenu("पदाधिकारी सूची");
            addMenu("Admin Login");
        } else {
            addText("IHRAO Home Screen", 28, Color.BLUE);
            addMenu("Member Registration");
            addMenu("Member Login");
            addMenu("Digital ID Card");
            addMenu("Complaint Registration");
            addMenu("Appointment Letter");
            addMenu("Office Bearers");
            addMenu("Admin Login");
        }
    }

    private void addMenu(String name) {
        Button button = new Button(this);
        button.setText(name);
        layout.addView(button);

        if (name.equals("Admin Login")) {
            button.setOnClickListener(v -> showAdminLogin());
        }
    }

    private void showAdminLogin() {
        layout.removeAllViews();

        addText("IHRAO Admin Login", 28, Color.BLUE);

        EditText email = new EditText(this);
        email.setHint("Admin Email");
        email.setInputType(33);
        layout.addView(email);

        EditText password = new EditText(this);
        password.setHint("Password");
        password.setInputType(129);
        layout.addView(password);

        Button login = new Button(this);
        login.setText("Login");
        layout.addView(login);

        login.setOnClickListener(v ->
            addText("Firebase Login जोडण्याचे पुढील काम बाकी आहे.", 16, Color.RED)
        );
    }
}

