package com.ihrao.app;

import android.app.Activity;
import android.os.Bundle;
import android.graphics.Color;
import android.graphics.Bitmap;
import android.content.Intent;
import android.net.Uri;
import android.view.Gravity;
import android.view.View;
import android.widget.*;
import android.text.InputType;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.FieldValue;
import com.google.firebase.firestore.SetOptions;

import com.google.zxing.BarcodeFormat;
import com.google.zxing.WriterException;
import com.google.zxing.common.BitMatrix;
import com.google.zxing.qrcode.QRCodeWriter;

import java.io.DataOutputStream;
import java.io.InputStream;
import java.net.HttpURLConnection;
import java.net.URL;
import java.util.HashMap;
import java.util.Map;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class MainActivity extends Activity {

    private LinearLayout layout;
    private FirebaseAuth auth;
    private FirebaseFirestore db;
    private String currentRole = "member";
    private String selectedLanguage = "mr";
    private String cloudinaryCloudName = "grogdsqs";
    private String cloudinaryUploadPreset = "ihrao_members";
    private final ExecutorService executor = Executors.newSingleThreadExecutor();
    private static final int PICK_IMAGE = 501;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        auth = FirebaseAuth.getInstance();
        db = FirebaseFirestore.getInstance();
        showHomeScreen();
    }

    private void setupLayout() {
        ScrollView scroll = new ScrollView(this);
        layout = new LinearLayout(this);
        layout.setOrientation(LinearLayout.VERTICAL);
        layout.setPadding(28, 24, 28, 28);
        layout.setBackgroundColor(Color.rgb(248, 250, 255));
        scroll.addView(layout);
        setContentView(scroll);
    }

    private void addText(String value, int size, int color) {
        TextView t = new TextView(this);
        t.setText(value);
        t.setTextSize(size);
        t.setTextColor(color);
        t.setPadding(4, 10, 4, 10);
        layout.addView(t);
    }

    private EditText addInput(String hint, int type) {
        EditText e = new EditText(this);
        e.setHint(hint);
        e.setTextSize(16);
        e.setSingleLine(true);
        e.setInputType(type);
        e.setPadding(12, 8, 12, 8);
        layout.addView(e);
        return e;
    }

    private void addButton(String title, Runnable action) {
        Button b = new Button(this);
        b.setText(title);
        b.setAllCaps(false);
        b.setTextSize(16);
        b.setOnClickListener(v -> action.run());
        LinearLayout.LayoutParams p = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT);
        p.setMargins(0, 7, 0, 7);
        layout.addView(b, p);
    }

    private void toast(String message) {
        Toast.makeText(this, message, Toast.LENGTH_LONG).show();
    }

    private String text(EditText e) {
        return e.getText().toString().trim();
    }
    
    private void showHomeScreen() {
        setupLayout();
        addText("IHRAO - महाराष्ट्र", 28, Color.BLUE);
        addText("Indian Human Rights Association", 16, Color.DKGRAY);
        addButton("सदस्य नोंदणी / Member Registration", this::showRegistration);
        addButton("सदस्य Login", this::showMemberLogin);
        addButton("Admin Login", this::showAdminLogin);
        addButton("Office Bearers", this::showOfficeBearers);
        addButton("भाषा / Language", this::showLanguage);
    }

private void showLanguage() {
   setupLayout();   
    addText("Select Language", 24, Color.BLUE);
        addButton("मराठी", () -> { selectedLanguage = "mr"; showHomeScreen(); });
        addButton("हिंदी", () -> { selectedLanguage = "hi"; showHomeScreen(); });
        addButton("English", () -> { selectedLanguage = "en"; showHomeScreen(); });
        addButton("Back", this::showHomeScreen);
    }
    public class MainActivity extends Activity {

    private LinearLayout layout;
    private FirebaseAuth auth;
    private FirebaseFirestore db;

    private String currentRole = "member";
    private String selectedLanguage = "mr";

    private String cloudinaryCloudName = "grogdsqs";
    private String cloudinaryUploadPreset = "ihrao_members";

    private final ExecutorService executor =
            Executors.newSingleThreadExecutor();

    private static final int PICK_IMAGE = 501;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        auth = FirebaseAuth.getInstance();
        db = FirebaseFirestore.getInstance();

        showHomeScreen();
    }
        // HOME SCREEN
private void showHomeScreen() {

    setup("IHRAO - Home");

    addButton("Member Login", () -> showMemberLogin());

    addButton("Admin Login", () -> showAdminLogin());

    addButton("New Member Registration", () -> showMemberRegistration());

    addButton("Language / भाषा", () -> showLanguageScreen());
}
        // MEMBER LOGIN
private void showMemberLogin() {

    setup("IHRAO Member Login");

    EditText email = addInput("Member Email");
    email.setInputType(33);

    EditText password = addInput("Password");
    password.setInputType(129);

    addButton("Login", () -> {

        String e = email.getText().toString().trim();
        String p = password.getText().toString().trim();

        if (e.isEmpty() || p.isEmpty()) {
            toast("Please enter email and password");
            return;
        }

        auth.signInWithEmailAndPassword(e, p)
            .addOnSuccessListener(result -> {

                String uid = auth.getCurrentUser().getUid();

                db.collection("users").document(uid)
                    .get()
                    .addOnSuccessListener(document -> {

                        if (document.exists()) {

                            currentRole = document.getString("role");

                            if (currentRole == null) {
                                currentRole = "member";
                            }

                            showMemberDashboard();

                        } else {
                            toast("Member record not found");
                            auth.signOut();
                        }
                    })
                    .addOnFailureListener(error ->
                        toast(error.getMessage())
                    );
            })
            .addOnFailureListener(error ->
                toast("Login Failed: " + error.getMessage())
            );
    });
}
        // MEMBER DASHBOARD
private void showMemberDashboard() {

    setup("IHRAO Member Dashboard");

    addButton("My Profile", () -> showMyProfile());

    addButton("Update Profile", () -> showUpdateProfile());

    addButton("Upload Photo", () -> uploadMemberPhoto());

    addButton("Membership Details", () -> showMembershipDetails());

    addButton("Notifications", () -> showNotifications());

    addButton("Logout", () -> {
        auth.signOut();
        currentRole = "member";
        showHomeScreen();
    });
}
        // MY PROFILE
private void showMyProfile() {

    setup("My Profile");

    if (auth.getCurrentUser() == null) {
        toast("Please login first");
        showHomeScreen();
        return;
    }

    String uid = auth.getCurrentUser().getUid();

    TextView info = new TextView(this);
    info.setText("Loading Profile...");
    info.setTextSize(17);
    info.setPadding(15, 20, 15, 20);
    layout.addView(info);

    db.collection("users")
        .document(uid)
        .get()
        .addOnSuccessListener(document -> {

            if (document.exists()) {

                StringBuilder profile = new StringBuilder();

                profile.append("Name: ")
                    .append(document.getString("name")).append("\n\n");

                profile.append("Email: ")
                    .append(document.getString("email")).append("\n\n");

                profile.append("Mobile: ")
                    .append(document.getString("mobile")).append("\n\n");

                profile.append("Membership ID: ")
                    .append(document.getString("membershipId")).append("\n\n");

                profile.append("Role: ")
                    .append(document.getString("role"));

                info.setText(profile.toString());

            } else {
                info.setText("Profile not found");
            }
        })
        .addOnFailureListener(error ->
            info.setText("Error: " + error.getMessage())
        );

    addButton("Back", () -> showMemberDashboard());
}
        // UPDATE PROFILE
private void showUpdateProfile() {

    setup("Update My Profile");

    if (auth.getCurrentUser() == null) {
        toast("Please login first");
        showHomeScreen();
        return;
    }

    String uid = auth.getCurrentUser().getUid();

    EditText name = addInput("Full Name");
    EditText mobile = addInput("Mobile Number");
    EditText address = addInput("Address");

    db.collection("users").document(uid)
        .get()
        .addOnSuccessListener(doc -> {

            if (doc.exists()) {
                name.setText(doc.getString("name"));
                mobile.setText(doc.getString("mobile"));
                address.setText(doc.getString("address"));
            }
        });

    addButton("Save Changes", () -> {

        Map<String, Object> data = new HashMap<>();

        data.put("name", name.getText().toString().trim());
        data.put("mobile", mobile.getText().toString().trim());
        data.put("address", address.getText().toString().trim());

        db.collection("users").document(uid)
            .update(data)
            .addOnSuccessListener(unused -> {
                toast("Profile Updated Successfully");
                showMyProfile();
            })
            .addOnFailureListener(error ->
                toast("Update Failed: " + error.getMessage())
            );
    });

    addButton("Back", () -> showMemberDashboard());
}
        import android.content.Intent;
import android.net.Uri;

import java.io.InputStream;
import java.io.ByteArrayOutputStream;
import java.io.OutputStream;
import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.net.HttpURLConnection;
import java.net.URL;
import java.util.UUID;

import org.json.JSONObject;
        // UPLOAD MEMBER PHOTO
private void uploadMemberPhoto() {

    if (auth.getCurrentUser() == null) {
        toast("Please login first");
        return;
    }

    Intent intent = new Intent(Intent.ACTION_GET_CONTENT);
    intent.setType("image/*");
    intent.addCategory(Intent.CATEGORY_OPENABLE);

    startActivityForResult(
        Intent.createChooser(intent, "Select Member Photo"),
        PICK_IMAGE
    );
}


// IMAGE PICK RESULT
@Override
protected void onActivityResult(
        int requestCode,
        int resultCode,
        Intent data) {

    super.onActivityResult(requestCode, resultCode, data);

    if (requestCode == PICK_IMAGE &&
            resultCode == RESULT_OK &&
            data != null &&
            data.getData() != null) {

        Uri imageUri = data.getData();

        toast("Uploading Photo...");

        uploadToCloudinary(imageUri);
    }
}


// CLOUDINARY UPLOAD
private void uploadToCloudinary(Uri imageUri) {

    String uid = auth.getCurrentUser().getUid();

    executor.execute(() -> {

        HttpURLConnection connection = null;

        try {

            InputStream inputStream =
                getContentResolver().openInputStream(imageUri);

            if (inputStream == null) {
                throw new Exception("Cannot read selected image");
            }

            ByteArrayOutputStream buffer =
                new ByteArrayOutputStream();

            byte[] bytes = new byte[8192];
            int length;

            while ((length = inputStream.read(bytes)) != -1) {
                buffer.write(bytes, 0, length);
            }

            inputStream.close();

            byte[] imageData = buffer.toByteArray();

            String mimeType =
                getContentResolver().getType(imageUri);

            if (mimeType == null ||
                    !mimeType.startsWith("image/")) {
                mimeType = "image/jpeg";
            }

            String boundary =
                "----IHRAO" + UUID.randomUUID().toString();

            URL url = new URL(
                "https://api.cloudinary.com/v1_1/"
                + cloudinaryCloudName
                + "/image/upload"
            );

            connection =
                (HttpURLConnection) url.openConnection();

            connection.setRequestMethod("POST");
            connection.setDoOutput(true);
            connection.setConnectTimeout(20000);
            connection.setReadTimeout(30000);

            connection.setRequestProperty(
                "Content-Type",
                "multipart/form-data; boundary=" + boundary
            );

            OutputStream output =
                connection.getOutputStream();

            String lineEnd = "\r\n";

            // UPLOAD PRESET
            output.write((
                "--" + boundary + lineEnd +
                "Content-Disposition: form-data; name=\"upload_preset\"" +
                lineEnd + lineEnd +
                cloudinaryUploadPreset + lineEnd
            ).getBytes("UTF-8"));

            // IMAGE FILE
            output.write((
                "--" + boundary + lineEnd +
                "Content-Disposition: form-data; name=\"file\"; filename=\"member.jpg\"" +
                lineEnd +
                "Content-Type: " + mimeType +
                lineEnd + lineEnd
            ).getBytes("UTF-8"));

            output.write(imageData);

            output.write((
                lineEnd + "--" + boundary + "--" + lineEnd
            ).getBytes("UTF-8"));

            output.flush();
            output.close();

            int responseCode =
                connection.getResponseCode();

            InputStream responseStream =
                responseCode >= 200 && responseCode < 300
                ? connection.getInputStream()
                : connection.getErrorStream();

            BufferedReader reader =
                new BufferedReader(
                    new InputStreamReader(responseStream)
                );

            StringBuilder response =
                new StringBuilder();

            String responseLine;

            while ((responseLine = reader.readLine()) != null) {
                response.append(responseLine);
            }

            reader.close();

            JSONObject json =
                new JSONObject(response.toString());

            if (responseCode >= 200 && responseCode < 300) {

                String photoUrl =
                    json.getString("secure_url");

                db.collection("users")
                    .document(uid)
                    .update("photoUrl", photoUrl)
                    .addOnSuccessListener(unused -> {

                        toast("Photo Uploaded Successfully!");

                        showMyProfile();

                    })
                    .addOnFailureListener(error -> {

                        toast("Firestore Error: " +
                            error.getMessage());
                    });

            } else {

                String errorMessage =
                    json.optJSONObject("error") != null
                    ? json.getJSONObject("error")
                        .optString("message")
                    : "Upload Failed";

                runOnUiThread(() ->
                    toast(errorMessage)
                );
            }

        } catch (Exception e) {

            runOnUiThread(() ->
                toast("Upload Error: " + e.getMessage())
            );

        } finally {

            if (connection != null) {
                connection.disconnect();
            }
        }
    });
}
        // MEMBERSHIP DETAILS
private void showMembershipDetails() {

    setup("Membership Details");

    if (auth.getCurrentUser() == null) {
        toast("Please login first");
        showHomeScreen();
        return;
    }

    String uid = auth.getCurrentUser().getUid();

    TextView info = new TextView(this);
    info.setText("Loading Membership Details...");
    info.setTextSize(17);
    info.setPadding(20, 20, 20, 20);

    layout.addView(info);

    db.collection("users")
        .document(uid)
        .get()
        .addOnSuccessListener(doc -> {

            if (doc.exists()) {

                String name = doc.getString("name");
                String membershipId = doc.getString("membershipId");
                String membershipType = doc.getString("membershipType");
                String status = doc.getString("status");
                String joiningDate = doc.getString("joiningDate");

                StringBuilder details = new StringBuilder();

                details.append("IHRAO MEMBERSHIP\n\n");

                details.append("Member Name: ")
                    .append(name == null ? "-" : name)
                    .append("\n\n");

                details.append("Membership ID: ")
                    .append(membershipId == null ? "-" : membershipId)
                    .append("\n\n");

                details.append("Membership Type: ")
                    .append(membershipType == null ? "-" : membershipType)
                    .append("\n\n");

                details.append("Status: ")
                    .append(status == null ? "-" : status)
                    .append("\n\n");

                details.append("Joining Date: ")
                    .append(joiningDate == null ? "-" : joiningDate);

                info.setText(details.toString());

            } else {
                info.setText("Membership record not found");
            }
        })
        .addOnFailureListener(error ->
            info.setText("Error: " + error.getMessage())
        );

    addButton("Back", () -> showMemberDashboard());
}
        // MEMBER NOTIFICATIONS
private void showNotifications() {

    setup("IHRAO Notifications");

    if (auth.getCurrentUser() == null) {
        toast("Please login first");
        showHomeScreen();
        return;
    }

    String uid = auth.getCurrentUser().getUid();

    TextView loading = new TextView(this);
    loading.setText("Loading Notifications...");
    loading.setTextSize(16);
    loading.setPadding(15, 20, 15, 20);

    layout.addView(loading);

    db.collection("users")
        .document(uid)
        .collection("notifications")
        .orderBy("createdAt",
            com.google.firebase.firestore.Query.Direction.DESCENDING)
        .get()
        .addOnSuccessListener(snapshot -> {

            layout.removeView(loading);

            if (snapshot.isEmpty()) {

                TextView empty = new TextView(this);
                empty.setText("No Notifications Available");
                empty.setTextSize(17);
                empty.setPadding(20, 30, 20, 30);

                layout.addView(empty);
                return;
            }

            for (DocumentSnapshot doc :
                    snapshot.getDocuments()) {

                String title = doc.getString("title");
                String message = doc.getString("message");
                String date = doc.getString("date");

                LinearLayout card = new LinearLayout(this);
                card.setOrientation(LinearLayout.VERTICAL);
                card.setPadding(20, 20, 20, 20);
                card.setBackgroundColor(Color.LTGRAY);

                TextView titleView = new TextView(this);
                titleView.setText(
                    title == null ? "Notification" : title
                );
                titleView.setTextSize(19);
                titleView.setTextColor(Color.BLACK);

                TextView messageView = new TextView(this);
                messageView.setText(
                    message == null ? "" : message
                );
                messageView.setTextSize(16);
                messageView.setTextColor(Color.BLACK);

                TextView dateView = new TextView(this);
                dateView.setText(
                    date == null ? "" : date
                );
                dateView.setTextSize(13);

                card.addView(titleView);
                card.addView(messageView);
                card.addView(dateView);

                LinearLayout.LayoutParams params =
                    new LinearLayout.LayoutParams(
                        -1, -2
                    );

                params.setMargins(10, 10, 10, 10);

                layout.addView(card, params);
            }
        })
        .addOnFailureListener(error -> {
            loading.setText(
                "Error: " + error.getMessage()
            );
        });

    addButton("Back", () -> showMemberDashboard());
}
       
    
