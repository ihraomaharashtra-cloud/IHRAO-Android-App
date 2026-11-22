package com.ihrao.app;

import android.app.Activity;
import android.os.Bundle;
import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Date;
import java.util.Locale;
import android.graphics.pdf.PdfDocument;
import android.provider.MediaStore;
import android.content.ContentValues;
import java.io.OutputStream;
import android.graphics.Color;
import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.Typeface;
import android.graphics.pdf.PdfDocument;
import android.content.Intent;
import android.net.Uri;
import android.util.Base64;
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
import java.io.ByteArrayOutputStream;
import java.io.OutputStream;
import java.net.HttpURLConnection;
import java.net.URL;
import java.util.HashMap;
import java.util.ArrayList;
import java.util.Map;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import android.graphics.BitmapFactory;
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
    private static final int CREATE_LETTER_PDF = 502;
    private byte[] pendingLetterPdf;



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

private void showRegistration() {
        setupLayout();
        addText("IHRAO MEMBER REGISTRATION", 23, Color.BLUE);
        EditText name = addInput("पूर्ण नाव / Full Name", InputType.TYPE_CLASS_TEXT);
        EditText phone = addInput("मोबाईल नंबर", InputType.TYPE_CLASS_PHONE);
        EditText email = addInput("Email", InputType.TYPE_TEXT_VARIATION_EMAIL_ADDRESS);
        EditText address = addInput("पूर्ण पत्ता", InputType.TYPE_CLASS_TEXT);
        EditText password = addInput("Password (किमान 6 अक्षरे)", InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_VARIATION_PASSWORD);
        addButton("Register", () -> {
            String n = text(name), ph = text(phone), em = text(email), ad = text(address), pw = text(password);
            if (n.isEmpty() || ph.isEmpty() || em.isEmpty() || ad.isEmpty() || pw.length() < 6) {
                toast("सर्व माहिती भरा. Password किमान 6 अक्षरांचा असावा.");
                return;
            }
            auth.createUserWithEmailAndPassword(em, pw).addOnSuccessListener(result -> {
                FirebaseUser user = result.getUser();
                if (user == null) { toast("Registration failed"); return; }
                Map<String, Object> data = new HashMap<>();
                data.put("uid", user.getUid());
                data.put("name", n);
                data.put("phone", ph);
                data.put("email", em);
                data.put("address", ad);
                data.put("status", "pending");
                data.put("createdAt", FieldValue.serverTimestamp());
                data.put("memberId", "");
                db.collection("Members").document(user.getUid()).set(data)
                        .addOnSuccessListener(v -> {
                            toast("नोंदणी यशस्वी. Admin मंजुरीची प्रतीक्षा करा.");
                            showHomeScreen();
                        })
                    .addOnFailureListener(e -> toast("Firestore Error: " + e.getMessage()));
            }).addOnFailureListener(e -> toast("Registration Error: " + e.getMessage()));
        });
        addButton("Back", this::showHomeScreen);
    }

private void showMemberLogin() {
        setupLayout();
        addText("MEMBER LOGIN", 24, Color.BLUE);
        EditText email = addInput("Email", InputType.TYPE_TEXT_VARIATION_EMAIL_ADDRESS);
        EditText password = addInput("Password", InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_VARIATION_PASSWORD);
        addButton("Login", () -> login(email, password, false));
        addButton("Back", this::showHomeScreen);
    }

    private void showAdminLogin() {
        setupLayout();
        addText("IHRAO ADMIN LOGIN", 24, Color.BLUE);
        EditText email = addInput("Admin Email", InputType.TYPE_TEXT_VARIATION_EMAIL_ADDRESS);
        EditText password = addInput("Password", InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_VARIATION_PASSWORD);
        addButton("Admin Login", () -> login(email, password, true));
        addButton("Back", this::showHomeScreen);
    }

    private void login(EditText email, EditText password, boolean admin) {
        String em = text(email), pw = text(password);
        if (em.isEmpty() || pw.isEmpty()) { toast("Email आणि Password भरा"); return; }
        auth.signInWithEmailAndPassword(em, pw).addOnSuccessListener(result -> {
            FirebaseUser user = result.getUser();
            if (user == null) { toast("Login failed"); return; }
            if (admin) {
                db.collection("Admins").document(user.getUid()).get()
                        .addOnSuccessListener(doc -> {
                            String role = doc.getString("role");
                            if ("super_admin".equals(role) || "admin".equals(role)) {
                                currentRole = role;
                                showAdminDashboard();
                            } else {
                                auth.signOut();
                                toast("या खात्याला Admin परवानगी नाही.");
                            }
                        }).addOnFailureListener(e -> toast("Admin तपासणी अयशस्वी: " + e.getMessage()));
            } else {
                db.collection("Members").document(user.getUid()).get()
                        .addOnSuccessListener(doc -> {
                            if (!doc.exists()) { toast("Member record सापडला नाही."); return; }
                            if ("approved".equals(doc.getString("status"))) showMemberProfile(doc);
                            else toast("तुमचे खाते अजून मंजूर झालेले नाही.");
                        }).addOnFailureListener(e -> toast("Login Error: " + e.getMessage()));
            }
        }).addOnFailureListener(e -> toast("Login Error: " + e.getMessage()));
    }

private void showMemberProfile(DocumentSnapshot doc) {
        setupLayout();
        addText("IHRAO MEMBER PROFILE", 24, Color.BLUE);
        addText("Name: " + safe(doc, "name"), 18, Color.BLACK);
        addText("Mobile: " + safe(doc, "phone"), 18, Color.BLACK);
        addText("Email: " + safe(doc, "email"), 18, Color.BLACK);
        addText("Address: " + safe(doc, "address"), 18, Color.BLACK);
        addText("Member ID: " + safe(doc, "memberId"), 20, Color.rgb(0, 100, 0));
        addText("Designation: " + safe(doc, "designation"), 17, Color.BLACK);
        addText("District: " + safe(doc, "district"), 17, Color.BLACK);
        String photo = doc.getString("photoUrl");
        if (photo != null && !photo.isEmpty()) addText("Profile Photo URL: " + photo, 12, Color.DKGRAY);
        addButton("Update Profile", this::showUpdateProfile);
        addButton("Membership Details", this::showMembershipDetails);
        addButton("Notifications", this::showNotifications);
        addButton("Upload / Change Photo", () -> {
            Intent pick = new Intent(Intent.ACTION_GET_CONTENT);
            pick.setType("image/*");
            startActivityForResult(Intent.createChooser(pick, "Select Photo"), PICK_IMAGE);
        });
        addButton("Digital ID Card + QR", () -> showDigitalId(doc));
        addButton("Submit Complaint", this::showComplaintForm);
        addButton("My Appointment Letters", () -> showMyLetters(doc.getId()));
        addButton("Logout", () -> { auth.signOut(); showHomeScreen(); });
    }

private String safe(DocumentSnapshot doc, String key) {
        String value = doc.getString(key);
        return value == null ? "" : value;
    }

private void showDigitalId(DocumentSnapshot doc) {
        setupLayout();

        final int lightBlue = Color.rgb(135, 206, 250);

        LinearLayout card = new LinearLayout(this);
        card.setOrientation(LinearLayout.VERTICAL);
        card.setPadding(20, 20, 20, 20);

        android.graphics.drawable.GradientDrawable border =
                new android.graphics.drawable.GradientDrawable();
        border.setColor(Color.WHITE);
        border.setCornerRadius(18);
        border.setStroke(5, lightBlue);
        card.setBackground(border);

        // IHRAO LOGO
        ImageView logoView = new ImageView(this);
        Bitmap logo = BitmapFactory.decodeResource(
                getResources(), R.drawable.ihrao_logo);

        if (logo != null) {
            logoView.setImageBitmap(logo);
            logoView.setAdjustViewBounds(true);
            logoView.setMaxHeight(85);
            logoView.setScaleType(ImageView.ScaleType.FIT_CENTER);
            card.addView(logoView);
        }

            
        addIdCardText(card,
                "INTERNATIONAL HUMAN RIGHTS",
                16, Color.rgb(0, 70, 130), true);

        addIdCardText(card,
                "AMBASSADORS ORGANISATION",
                16, Color.rgb(0, 70, 130), true);

        addIdCardText(card,
                "MEMBER IDENTITY CARD",
                19, Color.BLUE, true);

        addIdCardText(card,
                "MCA Reg. No.: U85300PN2020NPL196631",
                11, Color.DKGRAY, false);

        addIdCardText(card,
                "NITI Unique ID: MH/2021/0276204",
                11, Color.DKGRAY, false);

        // MEMBER PHOTO AND DETAILS
        LinearLayout detailsRow = new LinearLayout(this);
        detailsRow.setOrientation(LinearLayout.HORIZONTAL);
        detailsRow.setGravity(Gravity.CENTER_VERTICAL);

    ImageView photoView = new ImageView(this);
        photoView.setBackgroundColor(Color.rgb(235, 240, 250));
        photoView.setScaleType(ImageView.ScaleType.CENTER_CROP);
        photoView.setImageResource(android.R.drawable.ic_menu_camera);

        LinearLayout.LayoutParams photoParams =
                new LinearLayout.LayoutParams(115, 135);
        photoParams.setMargins(0, 10, 15, 10);
        detailsRow.addView(photoView, photoParams);

        LinearLayout details = new LinearLayout(this);
        details.setOrientation(LinearLayout.VERTICAL);

        addIdCardText(details,
                "Name: " + safe(doc, "name"),
                14, Color.BLACK, true);

        addIdCardText(details,
                "Member ID: " + safe(doc, "memberId"),
                13, Color.rgb(0, 100, 0), true);

        addIdCardText(details,
                "Designation: " + safe(doc, "designation"),
                12, Color.BLACK, false);

        addIdCardText(details,
                "District: " + safe(doc, "district"),
                12, Color.BLACK, false);

        detailsRow.addView(details,
                new LinearLayout.LayoutParams(
                        0,
                        LinearLayout.LayoutParams.WRAP_CONTENT,
                        1));

     card.addView(detailsRow);

        // MEMBER PHOTO FROM CLOUDINARY
        String photoUrl = safe(doc, "photoUrl");

        if (!photoUrl.isEmpty()) {
            executor.execute(() -> {
                HttpURLConnection connection = null;
                try {
                    URL url = new URL(photoUrl);
                    connection = (HttpURLConnection) url.openConnection();
                    connection.setConnectTimeout(10000);
                    connection.setReadTimeout(10000);

                    Bitmap memberPhoto;
                    try (InputStream input = connection.getInputStream()) {
                        memberPhoto = BitmapFactory.decodeStream(input);
                    }

                 if (memberPhoto != null) {
                        runOnUiThread(() -> {
                            if (!isFinishing() && !isDestroyed()) {
                                photoView.setImageBitmap(memberPhoto);
                            }
                        });
                    }
                } catch (Exception e) {
                    runOnUiThread(() -> {
                        if (!isFinishing() && !isDestroyed()) {
                            toast("Member photo load झाले नाही.");
                        }
                    });
                } finally {
                    if (connection != null) {
                        connection.disconnect();
                    }
                }
            });
        }

    // QR CODE
        addIdCardText(card,
                "SCAN FOR MEMBER ID",
                12, Color.DKGRAY, true);

        ImageView qrView = new ImageView(this);

        try {
            String id = safe(doc, "memberId");

            if (!id.isEmpty()) {
                BitMatrix matrix = new QRCodeWriter().encode(
                        id,
                        BarcodeFormat.QR_CODE,
                        300,
                        300);

                Bitmap qrBitmap = Bitmap.createBitmap(
                        300,
                        300,
                        Bitmap.Config.ARGB_8888);

                for (int x = 0; x < 300; x++) {
                    for (int y = 0; y < 300; y++) {
                        qrBitmap.setPixel(
                                x,
                                y,
                                matrix.get(x, y) ? Color.BLACK : Color.WHITE);
                    }
                }

             qrView.setImageBitmap(qrBitmap);
                qrView.setAdjustViewBounds(true);

                LinearLayout.LayoutParams qrParams =
                        new LinearLayout.LayoutParams(150, 150);
                qrParams.gravity = Gravity.CENTER;
                card.addView(qrView, qrParams);
            } else {
                addIdCardText(card,
                        "Member ID उपलब्ध नाही",
                        12, Color.RED, true);
            }
        } catch (WriterException e) {
            toast("QR तयार करता आला नाही: " + e.getMessage());
        }

        // AUTHORISED SIGNATURE
        addIdCardText(card,
                "AUTHORISED SIGNATORY",
                12, Color.DKGRAY, true);

        ImageView signatureView = new ImageView(this);
        Bitmap signature = BitmapFactory.decodeResource(
                getResources(), R.drawable.avinash_signature);

        if (signature != null) {
            signatureView.setImageBitmap(signature);
            signatureView.setAdjustViewBounds(true);
            signatureView.setMaxHeight(65);
            signatureView.setScaleType(ImageView.ScaleType.FIT_CENTER);
            card.addView(signatureView);
        }

     addIdCardText(card,
                "Dr. Avinash D. Sakunde",
                13, Color.BLACK, true);

        addIdCardText(card,
                "International President - IHRAO",
                11, Color.DKGRAY, false);

        addIdCardText(card,
                "This card is subject to verification by IHRAO.",
                10, Color.GRAY, false);

        LinearLayout.LayoutParams cardParams =
                new LinearLayout.LayoutParams(
                        LinearLayout.LayoutParams.MATCH_PARENT,
                        LinearLayout.LayoutParams.WRAP_CONTENT);
        cardParams.setMargins(0, 12, 0, 12);
       layout.addView(card, cardParams);

addButton("Download ID Card (PDF)",
        () -> downloadIdCardPdf(card));

addButton("Back to Profile", this::reloadMemberProfile);
    }
private void downloadIdCardPdf(LinearLayout card) {
    try {
        card.setDrawingCacheEnabled(true);
        card.measure(
                View.MeasureSpec.makeMeasureSpec(800, View.MeasureSpec.EXACTLY),
                View.MeasureSpec.makeMeasureSpec(0, View.MeasureSpec.UNSPECIFIED));

        card.layout(0, 0, card.getMeasuredWidth(), card.getMeasuredHeight());

        Bitmap bitmap = Bitmap.createBitmap(
                card.getMeasuredWidth(),
                card.getMeasuredHeight(),
                Bitmap.Config.ARGB_8888);

        android.graphics.Canvas canvas = new android.graphics.Canvas(bitmap);
        card.draw(canvas);
        card.setDrawingCacheEnabled(false);

        PdfDocument pdf = new PdfDocument();
        PdfDocument.PageInfo pageInfo =
                new PdfDocument.PageInfo.Builder(595, 842, 1).create();

        PdfDocument.Page page = pdf.startPage(pageInfo);

        android.graphics.RectF rect = new android.graphics.RectF(
                50, 100, 545, 100 + (495f * bitmap.getHeight() / bitmap.getWidth()));

        page.getCanvas().drawBitmap(bitmap, null, rect, new android.graphics.Paint(
                android.graphics.Paint.ANTI_ALIAS_FLAG));

        pdf.finishPage(page);

        ContentValues values = new ContentValues();
        values.put(MediaStore.Downloads.DISPLAY_NAME,
                "IHRAO_ID_Card_" + System.currentTimeMillis() + ".pdf");
        values.put(MediaStore.Downloads.MIME_TYPE, "application/pdf");
        values.put(MediaStore.Downloads.IS_PENDING, 1);

        android.net.Uri uri = getContentResolver().insert(
                MediaStore.Downloads.EXTERNAL_CONTENT_URI, values);

        if (uri != null) {
            try (OutputStream output = getContentResolver().openOutputStream(uri)) {
                pdf.writeTo(output);
            }

            values.clear();
            values.put(MediaStore.Downloads.IS_PENDING, 0);
            getContentResolver().update(uri, values, null, null);

            toast("ID Card PDF Downloads मध्ये सेव्ह झाले.");
        } else {
            toast("PDF सेव्ह करता आले नाही.");
        }

        pdf.close();
        bitmap.recycle();

    } catch (Exception e) {
        toast("PDF Error: " + e.getMessage());
    }
}
private void addIdCardText(
            LinearLayout parent,
            String value,
            int size,
            int color,
            boolean bold) {

        TextView textView = new TextView(this);
        textView.setText(value);
        textView.setTextSize(size);
        textView.setTextColor(color);
        textView.setGravity(Gravity.CENTER);
        textView.setPadding(3, 5, 3, 5);

        if (bold) {
            textView.setTypeface(null, Typeface.BOLD);
        }

        parent.addView(textView);
    }

private void reloadMemberProfile() {
        if (auth.getCurrentUser() == null) { showHomeScreen(); return; }
        db.collection("Members").document(auth.getCurrentUser().getUid()).get()
                .addOnSuccessListener(this::showMemberProfile)
                .addOnFailureListener(e -> toast(e.getMessage()));
    }

private void showAdminDashboard() {
        setupLayout();
        addText("IHRAO ADMIN DASHBOARD", 24, Color.BLUE);
        addButton("All Members / Pending Approval", this::showMembers);
        addButton("Office Bearers Management", this::showBearersAdmin);
        addButton("View Complaints", this::showAllComplaints);
        addButton("Issue Appointment Letter", this::showIssueLetter);
        addButton("Send Notification to Members", this::showAdminNotificationScreen);
        addButton("Logout", () -> { auth.signOut(); currentRole = "member"; showHomeScreen(); });
    }

 private void showMembers() {
        setupLayout();
        addText("MEMBER MANAGEMENT", 23, Color.BLUE);
        if (!"super_admin".equals(currentRole)) {
            addText("Members list फक्त Super Admin साठी उपलब्ध आहे.", 16, Color.RED);
            addButton("Back", this::showAdminDashboard);
            return;
        }
        db.collection("Members").get().addOnSuccessListener(snapshot -> {
            for (DocumentSnapshot d : snapshot.getDocuments()) {
                addText(safe(d, "name") + " | " + safe(d, "phone") + " | " + safe(d, "status"), 16, Color.BLACK);
                if ("pending".equals(d.getString("status"))) {
                    addButton("Approve: " + safe(d, "name"), () -> showApprovalDialog(d));
                    addButton("Reject: " + safe(d, "name"), () -> rejectMember(d.getId()));
                }
            }
        }).addOnFailureListener(e -> toast("Members Error: " + e.getMessage()));
        addButton("Back", this::showAdminDashboard);
    }

 private void showApprovalDialog(DocumentSnapshot memberDoc) {
        LinearLayout box = new LinearLayout(this);
        box.setPadding(30, 20, 30, 10);
        box.setOrientation(LinearLayout.VERTICAL);
        EditText designation = new EditText(this);
        designation.setHint("Designation");
        EditText district = new EditText(this);
        district.setHint("District");
        box.addView(designation);
        box.addView(district);
        new android.app.AlertDialog.Builder(this)
                .setTitle("Approve Member")
                .setView(box)
                .setPositiveButton("Approve", (dialog, which) ->
                        approveMember(memberDoc.getId(), text(designation), text(district)))
                .setNegativeButton("Cancel", null).show();
    }

private void approveMember(String uid, String designation, String district) {
        if (designation.isEmpty() || district.isEmpty()) { toast("Designation आणि District भरा."); return; }
        com.google.firebase.firestore.DocumentReference member = db.collection("Members").document(uid);
        com.google.firebase.firestore.DocumentReference counter = db.collection("Counters").document("memberId");
    Calendar idCalendar = Calendar.getInstance();

SimpleDateFormat idDateFormat =
        new SimpleDateFormat("dd/MM/yyyy", Locale.getDefault());

String idIssuedDate = idDateFormat.format(idCalendar.getTime());

idCalendar.add(Calendar.YEAR, 2);

String idValidUpto = idDateFormat.format(idCalendar.getTime());        

        db.runTransaction(transaction -> {
            DocumentSnapshot counterDoc = transaction.get(counter);
            DocumentSnapshot memberDoc = transaction.get(member);
            if (!counterDoc.exists()) throw new IllegalStateException("Counters/memberId मध्ये lastNumber: 0 तयार करा.");
            if (!memberDoc.exists() || !"pending".equals(memberDoc.getString("status")))
                throw new IllegalStateException("Member pending स्थितीत नाही.");
            Long last = counterDoc.getLong("lastNumber");
            if (last == null) throw new IllegalStateException("Counter lastNumber चुकीचा आहे.");
            long next = last + 1;
            String memberId = String.format(java.util.Locale.US, "IHRAO-MH-%04d", next);
            Map<String, Object> counterUpdate = new HashMap<>();
            counterUpdate.put("lastNumber", next);
            transaction.update(counter, counterUpdate);
            Map<String, Object> updates = new HashMap<>();
            updates.put("status", "approved");
            updates.put("memberId", memberId);
            updates.put("approvedAt", FieldValue.serverTimestamp());
            updates.put("idIssuedDate", idIssuedDate);
            updates.put("idValidUpto", idValidUpto);
            updates.put("designation", designation);
            updates.put("district", district);
            transaction.update(member, updates);
            return memberId;
        }).addOnSuccessListener(id -> { toast("Approved! Member ID: " + id); showMembers(); })
          .addOnFailureListener(e -> toast("Approval Failed: " + e.getMessage()));
    }

private void rejectMember(String uid) {
        db.collection("Members").document(uid).update("status", "rejected")
                .addOnSuccessListener(v -> { toast("Member rejected"); showMembers(); })
                .addOnFailureListener(e -> toast("Reject Error: " + e.getMessage()));
    }

    private void showOfficeBearers() {
        setupLayout();
        addText("IHRAO OFFICE BEARERS", 23, Color.BLUE);
        db.collection("OfficeBearers").get().addOnSuccessListener(snapshot -> {
            if (snapshot.isEmpty()) addText("सध्या माहिती उपलब्ध नाही.", 16, Color.DKGRAY);
            for (DocumentSnapshot d : snapshot.getDocuments()) {
                addText(safe(d, "name") + "\n" + safe(d, "designation") + "\n" + safe(d, "district") + "\n" + safe(d, "phone"), 17, Color.BLACK);
            }
        }).addOnFailureListener(e -> toast("Office Bearers: Firestore Rules तपासा. " + e.getMessage()));
        addButton("Back", this::showHomeScreen);
    }

private void showBearersAdmin() {
        setupLayout();
        addText("OFFICE BEARERS MANAGEMENT", 22, Color.BLUE);
        EditText name = addInput("Name", InputType.TYPE_CLASS_TEXT);
        EditText designation = addInput("Designation", InputType.TYPE_CLASS_TEXT);
        EditText district = addInput("District", InputType.TYPE_CLASS_TEXT);
        EditText phone = addInput("Phone", InputType.TYPE_CLASS_PHONE);
        addButton("Add Office Bearer", () -> {
            Map<String, Object> data = new HashMap<>();
            data.put("name", text(name));
            data.put("designation", text(designation));
            data.put("district", text(district));
            data.put("phone", text(phone));
            if (text(name).isEmpty() || text(designation).isEmpty()) { toast("Name आणि Designation आवश्यक."); return; }
            db.collection("OfficeBearers").add(data)
                    .addOnSuccessListener(r -> toast("Office Bearer added"))
                    .addOnFailureListener(e -> toast("Add failed: " + e.getMessage()));
        });
        addButton("View Office Bearers", this::showOfficeBearers);
        addButton("Back", this::showAdminDashboard);
    }

private void showComplaintForm() {
        setupLayout();
        addText("SUBMIT COMPLAINT", 23, Color.BLUE);
        EditText subject = addInput("Complaint Subject", InputType.TYPE_CLASS_TEXT);
        EditText details = new EditText(this);
        details.setHint("Complaint Details");
        details.setMinLines(4);
        details.setGravity(Gravity.TOP);
        layout.addView(details);
        addButton("Submit", () -> {
            if (auth.getCurrentUser() == null) { toast("Login करा."); return; }
            Map<String, Object> data = new HashMap<>();
            data.put("uid", auth.getCurrentUser().getUid());
            data.put("subject", text(subject));
            data.put("details", details.getText().toString().trim());
            data.put("status", "submitted");
            data.put("createdAt", FieldValue.serverTimestamp());
            db.collection("Complaints").add(data)
                    .addOnSuccessListener(r -> { toast("Complaint submitted"); reloadMemberProfile(); })
                    .addOnFailureListener(e -> toast("Complaint failed: " + e.getMessage()));
        });
        addButton("Back", this::reloadMemberProfile);
    }

private void showAllComplaints() {
        setupLayout();
        addText("ALL COMPLAINTS", 23, Color.BLUE);
        db.collection("Complaints").get().addOnSuccessListener(snapshot -> {
            for (DocumentSnapshot d : snapshot.getDocuments()) {
                addText("Subject: " + safe(d, "subject") + "\nDetails: " + safe(d, "details") +
                        "\nStatus: " + safe(d, "status") + "\nMember UID: " + safe(d, "uid"), 16, Color.BLACK);
            }
        }).addOnFailureListener(e -> toast("Complaints access: Rules तपासा. " + e.getMessage()));
        addButton("Back", this::showAdminDashboard);
    }

 private void showIssueLetter() {
        setupLayout();
        addText("ISSUE APPOINTMENT LETTER", 22, Color.BLUE);
        addText("नियुक्ती पत्रासाठी Approved Member निवडा", 16, Color.DKGRAY);
        Spinner memberSpinner = new Spinner(this);
        ArrayList<DocumentSnapshot> approvedMembers = new ArrayList<>();
        ArrayAdapter<String> memberAdapter = new ArrayAdapter<>(this,
                android.R.layout.simple_spinner_item, new ArrayList<>());
        memberAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        memberSpinner.setAdapter(memberAdapter);
        layout.addView(memberSpinner);
        db.collection("Members").whereEqualTo("status", "approved").get()
                .addOnSuccessListener(members -> {
                    approvedMembers.clear();
                    memberAdapter.clear();
                    for (DocumentSnapshot member : members.getDocuments()) {
                        approvedMembers.add(member);
                        memberAdapter.add(safe(member, "name") + " | " + safe(member, "memberId")
                                + " | " + safe(member, "district"));
                    }
                    memberAdapter.notifyDataSetChanged();
                    if (approvedMembers.isEmpty()) toast("Approved Member उपलब्ध नाहीत.");
                })
                .addOnFailureListener(e -> toast("Members load failed: " + e.getMessage()));

        EditText title = addInput("Letter / Appointment Title", InputType.TYPE_CLASS_TEXT);
        EditText body = new EditText(this);
        body.setHint("Letter मजकूर");
     
    body.setSingleLine(false);
    body.setMinLines(2);
    body.setMaxLines(3);
    body.setGravity(Gravity.TOP);
    body.setTextSize(14);
    body.setVerticalScrollBarEnabled(true);
    body.setScrollBarStyle(View.SCROLLBARS_INSIDE_INSET);

LinearLayout.LayoutParams bodyParams =
        new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, 100);
bodyParams.setMargins(0, 0, 0, 0);
layout.addView(body, bodyParams);   
     addButton("Issue Letter", () -> {
            String letterTitle = text(title);
            String letterBody = body.getText().toString().trim();
            int selected = memberSpinner.getSelectedItemPosition();
            if (approvedMembers.isEmpty() || selected < 0 || selected >= approvedMembers.size()
                    || letterTitle.isEmpty() || letterBody.isEmpty()) {
                toast("Member निवडा आणि Title व Letter मजकूर भरा.");
                return;
            }
            if (auth.getCurrentUser() == null) {
                toast("Admin login आवश्यक आहे.");
                return;
            }

            DocumentSnapshot member = approvedMembers.get(selected);
            String memberUid = member.getId();
            if (!"approved".equals(member.getString("status"))) {
                toast("फक्त Approved Member साठी पत्र देता येईल.");
                return;
            }

                        Map<String, Object> data = new HashMap<>();
                        data.put("memberUid", memberUid);
                        data.put("memberName", safe(member, "name"));
                        data.put("memberId", safe(member, "memberId"));
                        data.put("designation", safe(member, "designation"));
                        data.put("district", safe(member, "district"));
                        data.put("title", letterTitle);
                        data.put("body", letterBody);
                        data.put("createdAt", FieldValue.serverTimestamp());
                        data.put("letterDate", new java.text.SimpleDateFormat(
                                "dd-MM-yyyy", java.util.Locale.getDefault()).format(new java.util.Date()));
                        data.put("issuedBy", auth.getCurrentUser().getUid());

            db.collection("AppointmentLetters").add(data)
                    .addOnSuccessListener(ref -> {
                        toast("Appointment Letter यशस्वीरित्या जारी झाले.");
                        showAdminDashboard();
                    })
                    .addOnFailureListener(e -> toast("Letter failed: " + e.getMessage()));
        });
        addButton("Back", this::showAdminDashboard);
    }

 private void showMyLetters(String uid) {
        setupLayout();
        addText("MY APPOINTMENT LETTERS", 22, Color.BLUE);
        TextView loading = new TextView(this);
        loading.setText("पत्रे लोड होत आहेत...");
        loading.setTextSize(16);
        layout.addView(loading);

    db.collection("AppointmentLetters").whereEqualTo("memberUid", uid).get()
                .addOnSuccessListener(snapshot -> {
                    layout.removeView(loading);
                    if (snapshot.isEmpty()) {
                        addText("अजून Appointment Letter उपलब्ध नाही.", 16, Color.DKGRAY);
                    }
                    for (DocumentSnapshot d : snapshot.getDocuments()) {
                        LinearLayout card = new LinearLayout(this);
                        card.setOrientation(LinearLayout.VERTICAL);
                        card.setPadding(16, 12, 16, 12);
                        card.setBackgroundColor(Color.rgb(235, 240, 250));

                        TextView heading = new TextView(this);
                        heading.setText(safe(d, "title"));
                        heading.setTextSize(18);
                        heading.setTextColor(Color.BLACK);

                        TextView details = new TextView(this);
                        details.setText("पद: " + safe(d, "designation")
                                + "\nजिल्हा: " + safe(d, "district")
                                + "\nदिनांक: " + safe(d, "letterDate"));
                        details.setTextSize(15);
                        details.setTextColor(Color.DKGRAY);

                        card.addView(heading);
                        card.addView(details);
                        layout.addView(card);
                        addButton("VIEW / DOWNLOAD PDF", () -> createAndSaveLetterPdf(d));
                    }
                })
                .addOnFailureListener(e -> {
                    loading.setText("Letters load failed: " + e.getMessage());
                    toast("Letters access: Firestore Rules तपासा. " + e.getMessage());
                });
        addButton("Back", this::reloadMemberProfile);
    }
private byte[] buildAppointmentPdf(DocumentSnapshot letter, Bitmap memberPhoto) throws Exception {

    PdfDocument pdf = new PdfDocument();

    Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);
    Paint linePaint = new Paint(Paint.ANTI_ALIAS_FLAG);

    final int pageWidth = 595;
    final int pageHeight = 842;
    final int margin = 42;

    PdfDocument.Page page = pdf.startPage(
            new PdfDocument.PageInfo.Builder(pageWidth, pageHeight, 1).create());

    Canvas canvas = page.getCanvas();

    // BACKGROUND IHRAO WATERMARK - KEEP ORIGINAL LOGO
    Bitmap watermark = BitmapFactory.decodeResource(
            getResources(), R.drawable.ihrao_logo);

    if (watermark != null) {
        Paint watermarkPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        watermarkPaint.setAlpha(20);
        watermarkPaint.setFilterBitmap(true);

        canvas.drawBitmap(watermark, null,
                new android.graphics.Rect(150, 300, 445, 620),
                watermarkPaint);

        watermark.recycle();
    }

    // OUTER ZIGZAG BORDER
    linePaint.setStyle(Paint.Style.STROKE);
    linePaint.setStrokeWidth(2.5f);
    linePaint.setColor(Color.rgb(90, 185, 190));

    for (int x = 15; x < 580; x += 18) {
        canvas.drawLine(x, 15, x + 9, 24, linePaint);
        canvas.drawLine(x + 9, 24, x + 18, 15, linePaint);
        canvas.drawLine(x, 827, x + 9, 818, linePaint);
        canvas.drawLine(x + 9, 818, x + 18, 827, linePaint);
    }

     for (int yy = 25; yy < 815; yy += 18) {
        canvas.drawLine(15, yy, 24, yy + 9, linePaint);
        canvas.drawLine(24, yy + 9, 15, yy + 18, linePaint);
        canvas.drawLine(580, yy, 571, yy + 9, linePaint);
        canvas.drawLine(571, yy + 9, 580, yy + 18, linePaint);
    }

    // INNER BORDER
    linePaint.setStrokeWidth(1);
    linePaint.setColor(Color.rgb(170, 215, 205));

    canvas.drawRoundRect(35, 35, 560, 807, 25, 25, linePaint);

    // ORIGINAL IHRAO LOGO - TOP CENTER
    Bitmap logo = BitmapFactory.decodeResource(
            getResources(), R.drawable.ihrao_logo);

    if (logo != null) {
        canvas.drawBitmap(logo, null,
                new android.graphics.Rect(242, 38, 350, 128), paint);
        logo.recycle();
    }

    // PRESIDENT DETAILS - LEFT
    paint.setTextAlign(Paint.Align.CENTER);
    paint.setColor(Color.rgb(35, 45, 90));
    paint.setTypeface(Typeface.create("serif", Typeface.BOLD));
    paint.setTextSize(11);

    canvas.drawText("DR. AVINASH D. SAKUNDE", 145, 75, paint);

    paint.setTextSize(9);
    paint.setTypeface(Typeface.create("serif", Typeface.BOLD));

    canvas.drawText("(International President)", 145, 94, paint);
    canvas.drawText("Email : avinashsakunde@gmail.com", 145, 110, paint);

    // ORGANIZATION DETAILS - RIGHT
    paint.setTextSize(11);
    paint.setTypeface(Typeface.create("serif", Typeface.BOLD));

    canvas.drawText("International Human Right", 450, 65, paint);
    canvas.drawText("Ambassadors Organization", 450, 82, paint);
    canvas.drawText("ISO - 9001:2015", 450, 99, paint);
    canvas.drawText("Associate with United Nation", 450, 116, paint);

    // THREE IDENTIFICATION BLOCKS
    paint.setTextSize(8.5f);
    paint.setTypeface(Typeface.create("sans-serif", Typeface.ITALIC));

    canvas.drawText("Government of India National", 125, 155, paint);
    canvas.drawText("Institution for Transforming India", 125, 167, paint);

    canvas.drawText("Government of India Ministry of", 297, 155, paint);
    canvas.drawText("Corporate Affairs", 297, 167, paint);

    canvas.drawText("Ministry of Social Justice and", 470, 155, paint);
    canvas.drawText("Empowerment Government of India", 470, 167, paint);

    paint.setTypeface(Typeface.create("sans-serif", Typeface.BOLD));
    paint.setTextSize(8);

    canvas.drawText("Unique ID : MH/2021/0276204", 125, 182, paint);
    canvas.drawText("Reg No. : U85300PN2020NPL196631", 297, 182, paint);
    canvas.drawText("Unique ID : AACCW8260H", 470, 182, paint);

    // HEADER LINE
    paint.setTextAlign(Paint.Align.LEFT);
    linePaint.setStrokeWidth(1.5f);

    canvas.drawLine(45, 200, 550, 200, linePaint);

    // MEMBER PHOTO - LEFT
    if (memberPhoto != null) {
        Paint photoPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        photoPaint.setFilterBitmap(true);

        android.graphics.Rect photoRect =
                new android.graphics.Rect(75, 225, 165, 340);

         canvas.drawRect(photoRect, linePaint);
        canvas.drawBitmap(memberPhoto, null, photoRect, photoPaint);
    }

    // MEMBER NAME AND APPOINTMENT TITLE - RIGHT
    paint.setTextAlign(Paint.Align.CENTER);
    paint.setColor(Color.BLACK);
    paint.setTypeface(Typeface.create("sans-serif", Typeface.BOLD));
    paint.setTextSize(15);

    canvas.drawText(safe(letter, "memberName"), 365, 245, paint);

    linePaint.setStrokeWidth(0.8f);
    canvas.drawLine(205, 257, 545, 257, linePaint);

    paint.setTextSize(21);
    paint.setTypeface(Typeface.create("sans-serif", Typeface.BOLD_ITALIC));

    canvas.drawText("APPOINTMENT LETTER", 375, 290, paint);

    canvas.drawLine(205, 300, 545, 300, linePaint);

    paint.setTextSize(13);
    paint.setTypeface(Typeface.create("sans-serif", Typeface.BOLD));

    canvas.drawText(safe(letter, "designation"), 375, 325, paint);

    // MEMBER INFORMATION
    paint.setTextAlign(Paint.Align.LEFT);
    paint.setTextSize(9);
    paint.setTypeface(Typeface.DEFAULT);
    paint.setColor(Color.BLACK);

    canvas.drawText("Member ID: " + safe(letter, "memberId"),
            75, 355, paint);

    canvas.drawText("District: " + safe(letter, "district"),
            75, 370, paint);

    canvas.drawText("Date: " + safe(letter, "letterDate"),
            75, 385, paint);

    // APPOINTMENT BODY
    paint.setTextSize(9.5f);
    paint.setTypeface(Typeface.create("sans-serif", Typeface.ITALIC));

    String bodyText = safe(letter, "body");

  
paint.setTextSize(9.5f);
paint.setTypeface(Typeface.create("sans-serif", Typeface.NORMAL));
paint.setColor(Color.BLACK);
paint.setTextAlign(Paint.Align.LEFT);

int bodyEndY = drawPdfWrapped(canvas, bodyText,
        55, 415, paint, 485);

if (bodyEndY > 550) {
    paint.setTextSize(8);
}
        


    // THREE SIGNATURES
    int signY = 575;

    int[] signatureResources = {
            R.drawable.satish_signature,
            R.drawable.afsar_signature,
            R.drawable.avinash_signature
    };

    String[] names = {
            "Dr. Satish Kelshikar",
            "Dr. Afsar Chand Qureshi",
            "Dr. Avinash D. Sakunde"
    };

    String[] designations = {
            "National President YW",
            "National President India",
            "International President"
    };

    for (int i = 0; i < 3; i++) {

        int centerX = 125 + (i * 172);

        Bitmap signature = BitmapFactory.decodeResource(
                getResources(), signatureResources[i]);

        if (signature != null) {
            android.graphics.Rect signatureRect =
                    new android.graphics.Rect(
                            centerX - 48, signY,
                            centerX + 48, signY + 38);

            canvas.drawBitmap(signature, null, signatureRect, paint);
            signature.recycle();
        }

        paint.setTextAlign(Paint.Align.CENTER);
        paint.setColor(Color.BLACK);
        paint.setTypeface(Typeface.create("sans-serif", Typeface.BOLD));
        paint.setTextSize(8);

        canvas.drawText(names[i], centerX, signY + 51, paint);

        paint.setTypeface(Typeface.DEFAULT);
        paint.setTextSize(7.5f);

        canvas.drawText("(" + designations[i] + ")",
                centerX, signY + 64, paint);
    }

    // CC SECTION
    paint.setTextAlign(Paint.Align.LEFT);
    paint.setColor(Color.rgb(0, 65, 110));
    paint.setTypeface(Typeface.create("sans-serif", Typeface.BOLD));
    paint.setTextSize(9);

    canvas.drawText("CC:", 55, 665, paint);

    paint.setColor(Color.BLACK);
    paint.setTextSize(8);

    canvas.drawText("1) National Human Rights Commission, New Delhi.",
            55, 682, paint);
    canvas.drawText("2) Ministry of Home Affairs, New Delhi.",
            55, 698, paint);
    canvas.drawText("3) Collectors and Superintendent of Police.",
            55, 714, paint);
    canvas.drawText("4) Chief Secretary, India Govt.",
            55, 730, paint);
    canvas.drawText("5) Concerned Offices of Govt. of India",
            55, 746, paint);

   
// AIAF LOGO - BOTTOM LEFT
Bitmap aiafLogo = BitmapFactory.decodeResource(
        getResources(), R.drawable.aiaf_logo);

if (aiafLogo != null) {
    canvas.drawBitmap(aiafLogo, null,
            new android.graphics.Rect(345, 650, 430, 735), paint);
    aiafLogo.recycle();
}

// ISO LOGO - BOTTOM RIGHT
Bitmap isoLogo = BitmapFactory.decodeResource(
        getResources(), R.drawable.iso_logo);

if (isoLogo != null) {
    canvas.drawBitmap(isoLogo, null,
            new android.graphics.Rect(440, 650, 525, 735), paint);
    isoLogo.recycle();
}
    
    // FOOTER
    linePaint.setStrokeWidth(1);
    canvas.drawLine(45, 760, 550, 760, linePaint);

    paint.setColor(Color.rgb(35, 45, 90));
    paint.setTypeface(Typeface.create("sans-serif", Typeface.BOLD));
    paint.setTextSize(8);

    canvas.drawText("International Office : 110 - Roehampton, Vale London, United Kingdom.",
            90, 778, paint);

    canvas.drawText("Head Office : A-5B/154 Shanti Kunj Paschim Vihar West New Delhi - 63.",
            90, 795, paint);

    canvas.drawText("Pune Office : 20/22, Vijaynagar Dighi, Pune - 411015.",
            90, 812, paint);

    canvas.drawText("Website: www.ihrao.org", 90, 825, paint);

    paint.setTextAlign(Paint.Align.LEFT);

    pdf.finishPage(page);

    ByteArrayOutputStream output = new ByteArrayOutputStream();

    pdf.writeTo(output);
    pdf.close();

    return output.toByteArray();
}   
    private void createAndSaveLetterPdf(DocumentSnapshot letter) {
    String memberUid = safe(letter, "memberUid");

    if (memberUid == null || memberUid.trim().isEmpty()) {
        saveAppointmentPdf(letter, null);
        return;
    }

    FirebaseFirestore.getInstance()
            .collection("Members")
            .document(memberUid)
            .get()
            .addOnSuccessListener(memberDoc -> {
                String photoUrl = safe(memberDoc, "photoUrl");

                if (photoUrl == null || photoUrl.trim().isEmpty()) {
                    saveAppointmentPdf(letter, null);
                    return;
                }

                executor.execute(() -> {
                    Bitmap memberPhoto = null;

                    try {
                        java.net.URL url = new java.net.URL(photoUrl);
                        java.net.HttpURLConnection connection =
                                (java.net.HttpURLConnection) url.openConnection();

                        connection.setConnectTimeout(10000);
                        connection.setReadTimeout(10000);
                        connection.connect();

                        try (java.io.InputStream input =
                                     connection.getInputStream()) {
                            memberPhoto = BitmapFactory.decodeStream(input);
                        }

                        connection.disconnect();

                    } catch (Exception e) {
                        android.util.Log.e("IHRAO", "Photo download failed", e);
                    }

                    Bitmap finalPhoto = memberPhoto;

                    runOnUiThread(() ->
                            saveAppointmentPdf(letter, finalPhoto));
                });
            })
            .addOnFailureListener(e -> saveAppointmentPdf(letter, null));
}

private void saveAppointmentPdf(DocumentSnapshot letter, Bitmap memberPhoto) {
    try {
        byte[] pdfBytes = buildAppointmentPdf(letter, memberPhoto);

        String fileName = "IHRAO_Appointment_" +
                safe(letter, "memberId") + ".pdf";

        android.content.ContentValues values =
                new android.content.ContentValues();

        values.put(android.provider.MediaStore.MediaColumns.DISPLAY_NAME, fileName);
        values.put(android.provider.MediaStore.MediaColumns.MIME_TYPE, "application/pdf");
        values.put(android.provider.MediaStore.MediaColumns.RELATIVE_PATH,
                android.os.Environment.DIRECTORY_DOWNLOADS);

        android.net.Uri uri = getContentResolver().insert(
                android.provider.MediaStore.Downloads.EXTERNAL_CONTENT_URI, values);

        if (uri == null) {
            toast("PDF save failed.");
            return;
        }

        try (java.io.OutputStream output =
                     getContentResolver().openOutputStream(uri)) {
            if (output == null) {
                toast("PDF output failed.");
                return;
            }
            output.write(pdfBytes);
        }

        toast("Appointment PDF Downloads मध्ये सेव्ह झाले.");

    } catch (Exception e) {
        toast("PDF Error: " + e.getMessage());
    }
}


private int drawPdfWrapped(Canvas canvas, String value, int x, int y, Paint paint, int maxWidth) {
    if (value == null || value.trim().isEmpty()) return y + 20;

    String[] paragraphs = value.split("\\n");

    for (String paragraph : paragraphs) {
        String remaining = paragraph.trim();

        if (remaining.isEmpty()) {
            y += 18;
            continue;
        }

        while (!remaining.isEmpty()) {
            int count = remaining.length();

            while (count > 1 &&
                    paint.measureText(remaining.substring(0, count)) > maxWidth) {
                count--;
            }

            canvas.drawText(remaining.substring(0, count), x, y, paint);
            y += 16;
            if (y > 545) return y;
            remaining = remaining.substring(count).trim();
        }

        y += 5;
    }

    return y;
}

// MEMBER: UPDATE PROFILE
    private void showUpdateProfile() {
        if (auth.getCurrentUser() == null) {
            toast("Login करा.");
            showHomeScreen();
            return;
        }

    setupLayout();
        addText("UPDATE MEMBER PROFILE", 23, Color.BLUE);
        String uid = auth.getCurrentUser().getUid();
        EditText name = addInput("Full Name", InputType.TYPE_CLASS_TEXT);
        EditText phone = addInput("Mobile Number", InputType.TYPE_CLASS_PHONE);
        EditText address = addInput("Address", InputType.TYPE_CLASS_TEXT);

        db.collection("Members").document(uid).get()
                .addOnSuccessListener(doc -> {
                    if (doc.exists()) {
                        name.setText(safe(doc, "name"));
                        phone.setText(safe(doc, "phone"));
                        address.setText(safe(doc, "address"));
                    }
                })
                .addOnFailureListener(e -> toast("Profile load failed: " + e.getMessage()));

        addButton("Save Changes", () -> {
            if (text(name).isEmpty() || text(phone).isEmpty() || text(address).isEmpty()) {
                toast("सर्व माहिती भरा.");
                return;
                }
            Map<String, Object> updates = new HashMap<>();
            updates.put("name", text(name));
            updates.put("phone", text(phone));
            updates.put("address", text(address));
            db.collection("Members").document(uid).update(updates)
                    .addOnSuccessListener(v -> {
                        toast("Profile updated");
                        reloadMemberProfile();
                    })
                    .addOnFailureListener(e -> toast("Update failed: " + e.getMessage()));
        });
        addButton("Back", this::reloadMemberProfile);
    }

// MEMBER: MEMBERSHIP DETAILS
    private void showMembershipDetails() {
        if (auth.getCurrentUser() == null) {
            toast("Login करा.");
            showHomeScreen();
            return;
        }
        setupLayout();
        addText("MEMBERSHIP DETAILS", 23, Color.BLUE);
        String uid = auth.getCurrentUser().getUid();
        TextView info = new TextView(this);
        info.setText("Loading membership details...");
        info.setTextSize(17);
        info.setTextColor(Color.BLACK);
        info.setPadding(8, 18, 8, 18);
        layout.addView(info);

    db.collection("Members").document(uid).get()
                .addOnSuccessListener(doc -> {
                    if (!doc.exists()) {
                        info.setText("Membership record not found.");
                        return;
                    }
                    String details = "Name: " + safe(doc, "name")
                            + "\n\nMember ID: " + safe(doc, "memberId")
                            + "\n\nMembership Status: " + safe(doc, "status")
                            + "\n\nDesignation: " + safe(doc, "designation")
                            + "\n\nDistrict: " + safe(doc, "district")
                            + "\n\nJoining Date: " + safe(doc, "joiningDate");
                    info.setText(details);
                })
                .addOnFailureListener(e -> info.setText("Error: " + e.getMessage()));
        addButton("Back", this::reloadMemberProfile);
    }

    // MEMBER: READ PERSONAL NOTIFICATIONS
    private void showNotifications() {
        if (auth.getCurrentUser() == null) {
            toast("Login करा.");
            showHomeScreen();
            return;
        }
        setupLayout();
        addText("IHRAO NOTIFICATIONS", 23, Color.BLUE);
        String uid = auth.getCurrentUser().getUid();
        TextView loading = new TextView(this);
        loading.setText("Loading notifications...");
        loading.setTextSize(16);
        layout.addView(loading);

    db.collection("Members").document(uid).collection("Notifications")
                .orderBy("createdAt", com.google.firebase.firestore.Query.Direction.DESCENDING)
                .get()
                .addOnSuccessListener(snapshot -> {
                    layout.removeView(loading);
                    if (snapshot.isEmpty()) {
                        addText("सध्या कोणतीही सूचना नाही.", 17, Color.DKGRAY);
                        return;
                    }
                    for (DocumentSnapshot d : snapshot.getDocuments()) {
                        LinearLayout card = new LinearLayout(this);
                        card.setOrientation(LinearLayout.VERTICAL);
                        card.setPadding(18, 14, 18, 14);
                        card.setBackgroundColor(Color.rgb(235, 240, 250));
                        TextView heading = new TextView(this);
                        heading.setText(safe(d, "title"));
                        heading.setTextSize(18);
                        heading.setTextColor(Color.BLACK);
                        TextView body = new TextView(this);
                        body.setText(safe(d, "message"));
                        body.setTextSize(16);
                        body.setTextColor(Color.DKGRAY);
                        TextView date = new TextView(this);
                        date.setText(safe(d, "date"));
                        date.setTextSize(12);
                        date.setTextColor(Color.GRAY);
                        card.addView(heading);
                        card.addView(body);
                        card.addView(date);
                        LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(
                                LinearLayout.LayoutParams.MATCH_PARENT,
                                LinearLayout.LayoutParams.WRAP_CONTENT);
                        params.setMargins(0, 8, 0, 8);
                        layout.addView(card, params);
                    }
                      })
                .addOnFailureListener(e -> loading.setText("Notifications load failed: " + e.getMessage()));
        addButton("Back", this::reloadMemberProfile);
    }

 // ADMIN: SEND NOTIFICATION TO ALL MEMBERS
    private void showAdminNotificationScreen() {
        if (auth.getCurrentUser() == null) {
            toast("Admin login आवश्यक आहे.");
            showHomeScreen();
            return;
        }
        setupLayout();
        addText("SEND NOTIFICATION", 23, Color.BLUE);
        EditText title = addInput("Notification Title", InputType.TYPE_CLASS_TEXT);
        EditText message = new EditText(this);
        message.setHint("Notification Message");
        message.setMinLines(4);
        message.setGravity(Gravity.TOP);
        layout.addView(message);

        addButton("Send to All Members", () -> {
            String t = text(title);
            String m = message.getText().toString().trim();
            if (t.isEmpty() || m.isEmpty()) {
                toast("Title आणि Message भरा.");
                return;
            }
            String adminUid = auth.getCurrentUser().getUid();
            db.collection("Admins").document(adminUid).get()
                    .addOnSuccessListener(adminDoc -> {
                        String role = adminDoc.getString("role");
                        if (!"admin".equals(role) && !"super_admin".equals(role)) {
                            toast("Admin permission नाही.");
                            return;
                               }
                        db.collection("Members").get()
                                .addOnSuccessListener(members -> {
                                    if (members.isEmpty()) {
                                        toast("Members उपलब्ध नाहीत.");
                                        return;
                                    }
                                    String date = new java.text.SimpleDateFormat(
                                            "dd-MM-yyyy HH:mm", java.util.Locale.getDefault())
                                            .format(new java.util.Date());
                                    sendNotificationBatches(members.getDocuments(), t, m, date, 0);
                                })
                                .addOnFailureListener(e -> toast("Members load failed: " + e.getMessage()));
                    })
                    .addOnFailureListener(e -> toast("Admin verification failed: " + e.getMessage()));
        });
        addButton("Back", this::showAdminDashboard);
    }

private void sendNotificationBatches(java.util.List<DocumentSnapshot> members,
                                         String title, String message, String date, int startIndex) {
        if (startIndex >= members.size()) {
            toast("सर्व सदस्यांना सूचना पाठवली.");
            showAdminDashboard();
            return;
        }
        com.google.firebase.firestore.WriteBatch batch = db.batch();
        int endIndex = Math.min(startIndex + 450, members.size());
        for (int i = startIndex; i < endIndex; i++) {
            DocumentSnapshot member = members.get(i);
            Map<String, Object> notification = new HashMap<>();
            notification.put("title", title);
            notification.put("message", message);
            notification.put("date", date);
            notification.put("createdAt", FieldValue.serverTimestamp());
            notification.put("read", false);
            batch.set(db.collection("Members").document(member.getId())
                    .collection("Notifications").document(), notification);
        }
        batch.commit()
                .addOnSuccessListener(v -> sendNotificationBatches(members, title, message, date, endIndex))
                .addOnFailureListener(e -> toast("Notification send failed: " + e.getMessage()));
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        if (requestCode == PICK_IMAGE && resultCode == RESULT_OK && data != null && data.getData() != null) {
            Uri uri = data.getData();
            uploadPhoto(uri);
            return;
        }

     if (requestCode == CREATE_LETTER_PDF) {
            if (resultCode == RESULT_OK && data != null && data.getData() != null && pendingLetterPdf != null) {
                Uri uri = data.getData();
                try {
                    try (OutputStream out = getContentResolver().openOutputStream(uri)) {
                        if (out == null) throw new Exception("PDF file उघडता आली नाही.");
                        out.write(pendingLetterPdf);
                        out.flush();
                    }
                    toast("PDF सेव्ह झाली.");
                    Intent viewIntent = new Intent(Intent.ACTION_VIEW);
                    viewIntent.setDataAndType(uri, "application/pdf");
                    viewIntent.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION);
                    try {
                        startActivity(viewIntent);
                    } catch (Exception noViewer) {
                        toast("PDF सेव्ह झाली. ती Files app मधून उघडा.");
                    }
                } catch (Exception e) {
                    toast("PDF save failed: " + e.getMessage());
                }
            }
            pendingLetterPdf = null;
        }
    }

private void uploadPhoto(Uri uri) {
        if (auth.getCurrentUser() == null) { toast("Login करा."); return; }
        toast("Photo upload सुरू आहे...");
        String uid = auth.getCurrentUser().getUid();
        executor.execute(() -> {
            HttpURLConnection connection = null;
            try {
                String boundary = "----IHRAO" + System.currentTimeMillis();
                URL url = new URL("https://api.cloudinary.com/v1_1/" + cloudinaryCloudName + "/image/upload");
                connection = (HttpURLConnection) url.openConnection();
                connection.setDoOutput(true);
                connection.setRequestMethod("POST");
                connection.setRequestProperty("Content-Type", "multipart/form-data; boundary=" + boundary);
                DataOutputStream out = new DataOutputStream(connection.getOutputStream());
                writeField(out, boundary, "upload_preset", cloudinaryUploadPreset);
                out.writeBytes("--" + boundary + "\r\n");
                out.writeBytes("Content-Disposition: form-data; name=\"file\"; filename=\"member.jpg\"\r\n");
                out.writeBytes("Content-Type: application/octet-stream\r\n\r\n");
                InputStream in = getContentResolver().openInputStream(uri);
                byte[] buffer = new byte[4096];
                int len;
                while ((len = in.read(buffer)) != -1) out.write(buffer, 0, len);
                in.close();
                out.writeBytes("\r\n--" + boundary + "--\r\n");
                out.flush();
                out.close();
                int response = connection.getResponseCode();
                InputStream responseStream = response >= 200 && response < 300 ?
                        connection.getInputStream() : connection.getErrorStream();
                java.io.ByteArrayOutputStream bytes = new java.io.ByteArrayOutputStream();
                byte[] b = new byte[2048];
                while ((len = responseStream.read(b)) != -1) bytes.write(b, 0, len);
                responseStream.close();
                String result = new String(bytes.toByteArray(), "UTF-8");
                if (response < 200 || response >= 300) throw new Exception("Cloudinary HTTP " + response + ": " + result);
                org.json.JSONObject json = new org.json.JSONObject(result);
                String imageUrl = json.getString("secure_url");
                runOnUiThread(() -> db.collection("Members").document(uid)
                        .update("photoUrl", imageUrl)
                        .addOnSuccessListener(v -> { toast("Photo uploaded"); reloadMemberProfile(); })
                        .addOnFailureListener(e -> toast("Photo saved नाही. Firestore Rules मध्ये photoUrl update परवानगी आवश्यक: " + e.getMessage())));
            } catch (Exception e) {
                runOnUiThread(() -> toast("Photo upload failed: " + e.getMessage()));
            } finally {
                if (connection != null) connection.disconnect();
            }
        });
    }

private void writeField(DataOutputStream out, String boundary, String name, String value) throws Exception {
    out.writeBytes("--" + boundary + "\r\n");
    out.writeBytes("Content-Disposition: form-data; name=\"" + name + "\"\r\n\r\n");
    out.writeBytes(value + "\r\n");
}

@Override
protected void onDestroy() {
    super.onDestroy();
    executor.shutdown();
}
}
