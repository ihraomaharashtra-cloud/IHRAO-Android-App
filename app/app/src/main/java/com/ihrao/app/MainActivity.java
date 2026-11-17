

package com.ihrao.app;

import android.app.Activity;
import android.os.Bundle;
import android.graphics.Color;
import android.view.Gravity;
import android.widget.*;
import com.google.firebase.auth.FirebaseAuth;

public class MainActivity extends Activity {

    LinearLayout layout;
    String selectedLanguage = "mr";
    FirebaseAuth auth;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        auth = FirebaseAuth.getInstance();
        showLanguageScreen();
    }

    private void showLanguageScreen() {
        layout = new LinearLayout(this);
        layout.setOrientation(LinearLayout.VERTICAL);
        layout.setGravity(Gravity.CENTER);
        layout.setPadding(25,25,25,25);
        layout.setBackgroundColor(Color.WHITE);

        addText("IHRAO",36,Color.BLUE);
        addText("International Human Rights\nAmbassadors Organisation",18,Color.BLACK);
        addText("भाषा निवडा / Select Language",22,Color.BLACK);

        addButton("मराठी","mr");
        addButton("हिंदी","hi");
        addButton("English","en");

        setContentView(layout);
    }

    private void addText(String value,int size,int color) {
        TextView text = new TextView(this);
        text.setText(value);
        text.setTextSize(size);
        text.setTextColor(color);
        text.setGravity(Gravity.CENTER);
        layout.addView(text);
    }

    private void addButton(String name,String language) {
        Button button = new Button(this);
        button.setText(name);
        layout.addView(button);
        button.setOnClickListener(v -> {
            selectedLanguage = language;
            showHomeScreen();
        });
    }

   private void showAdminHome() {
    layout.removeAllViews();

    addText("IHRAO Admin Dashboard", 26, Color.BLUE);
    addText("Admin Login Successful", 18, Color.GREEN);

    Button members = new Button(this);
    members.setText("Members Management");
    layout.addView(members);

    members.setOnClickListener(v -> showMembers());

    Button logout = new Button(this);
    logout.setText("Logout");
    layout.addView(logout);

    logout.setOnClickListener(v -> {
        auth.signOut();
        showLanguageScreen();
    });
}

private void showMembers() {
    layout.removeAllViews();

    addText("Members Management", 24, Color.BLUE);
    addText("Loading Members...", 16, Color.BLACK);

    Button back = new Button(this);
    back.setText("Back to Dashboard");
    layout.addView(back);
    back.setOnClickListener(v -> showAdminHome());

    db.collection("Members").get()
        .addOnSuccessListener(result -> {
            if (result.isEmpty()) {
                addText("No Members Found", 18, Color.RED);
            } else {
                result.forEach(document -> {
                    addText("Member ID: " + document.getId(),
                            16, Color.BLACK);
                    addText(String.valueOf(document.getData()),
                            14, Color.DKGRAY);
                });
            }
        })
        .addOnFailureListener(error -> {
            addText("Error: " + error.getMessage(),
                    14, Color.RED);
        });
}
}
