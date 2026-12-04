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
import android.net.Uri;
import android.os.Environment;
import java.io.OutputStream;
import android.graphics.Color;
import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.Typeface;
import android.graphics.pdf.PdfDocument;
import android.content.Intent;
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
        LinearLayout logoRow = new LinearLayout(this);
logoRow.setOrientation(LinearLayout.HORIZONTAL);
logoRow.setGravity(Gravity.CENTER);
logoRow.setPadding(0, 10, 0, 15);

int logoSize = (int) (95 * getResources().getDisplayMetrics().density);

int[] logos = {
        R.drawable.iso_logo,
        R.drawable.ihrao_logo,
        R.drawable.aiaf_logo
};

for (int logo : logos) {
    ImageView image = new ImageView(this);
    image.setImageResource(logo);
    image.setScaleType(ImageView.ScaleType.FIT_CENTER);

    LinearLayout.LayoutParams params =
            new LinearLayout.LayoutParams(0, logoSize, 1);

    params.setMargins(4, 0, 4, 0);
    logoRow.addView(image, params);
}

layout.addView(logoRow);
        addText("International Human Rights Ambassadors Organization", 17, Color.DKGRAY);
        addText("Ministry of Corporate Affairs | Bharat Sarkar", 14, Color.BLUE);
        addButton("सदस्य नोंदणी / Member Registration", this::showRegistration);
        addButton("सदस्य Login", this::showMemberLogin);
        addButton("Admin Login", this::showAdminLogin);
        addButton("Office Bearers", this::showOfficeBearers);
        addButton("भाषा / Language", this::showLanguage);
        addText("Official Website: https://www.ihrao.uk/", 14, Color.BLUE);
        addText("Official Email: info@ihrao.uk", 14, Color.BLUE);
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
        addButton("Forgot Username?", this::showForgotUsername);
        addButton("Forgot Password?", this::showForgotPassword);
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

    private void showForgotPassword() {
    setupLayout();
    addText("FORGOT PASSWORD", 24, Color.BLUE);

    EditText email = addInput(
            "Registered Email",
            InputType.TYPE_TEXT_VARIATION_EMAIL_ADDRESS
    );

    addButton("Send Reset Link", () -> {
        String em = text(email);

        if (em.isEmpty()) {
            toast("Registered Email टाका.");
            return;
        }

        auth.sendPasswordResetEmail(em)
                .addOnSuccessListener(v ->
                        toast("Password Reset Link Email वर पाठवली आहे."))
                .addOnFailureListener(e ->
                        toast("Reset Error: " + e.getMessage()));
    });

    addButton("Back to Login", this::showMemberLogin);
}

    private void showForgotUsername() {
    setupLayout();

    addText("FORGOT USERNAME", 24, Color.BLUE);
    addText("तुमचा Username म्हणजे Registration वेळी वापरलेला Email आहे.", 16, Color.DKGRAY);

    EditText email = addInput(
            "Registered Email",
            InputType.TYPE_TEXT_VARIATION_EMAIL_ADDRESS
    );

    addButton("Continue", () -> {
        String em = text(email);

     if (em.isEmpty()) {
            toast("Registered Email टाका.");
            return;
        }

        toast("तुमचा Login Username हा हाच Registered Email आहे: " + em);
    });

    addButton("Back to Login", this::showMemberLogin);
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
    Toast.makeText(this, "NEW ID CARD CODE", Toast.LENGTH_LONG).show();
    setupLayout();

    final int blue = Color.rgb(0, 70, 130);

    // ================= FRONT SIDE =================

    LinearLayout front = new LinearLayout(this);
    front.setOrientation(LinearLayout.VERTICAL);
    front.setPadding(16, 16, 16, 16);
    front.setBackground(createIdCardBorderBackground());

    addIhraoWatermark(front);

    // FRONT HEADER: ISO + IHRAO LOGOS
    LinearLayout logoRow = new LinearLayout(this);
    logoRow.setOrientation(LinearLayout.HORIZONTAL);
    logoRow.setGravity(Gravity.CENTER);

    ImageView isoLogo = new ImageView(this);
    isoLogo.setImageResource(R.drawable.iso_logo);
    isoLogo.setScaleType(ImageView.ScaleType.FIT_CENTER);

    ImageView ihraoLogo = new ImageView(this);
    ihraoLogo.setImageResource(R.drawable.ihrao_logo);
    ihraoLogo.setScaleType(ImageView.ScaleType.FIT_CENTER);

    LinearLayout.LayoutParams logoParams =
            new LinearLayout.LayoutParams(65, 65);
    logoParams.setMargins(12, 4, 12, 4);

    logoRow.addView(isoLogo, logoParams);
    logoRow.addView(ihraoLogo, logoParams);

    front.addView(logoRow);

    // ORGANISATION NAME
    addIdCardText(front, "INTERNATIONAL HUMAN RIGHTS",
            16, blue, true);

    addIdCardText(front, "AMBASSADORS ORGANISATION",
            16, blue, true);

    addIdCardText(front, "OFFICIAL MEMBER IDENTITY CARD",
            19, Color.BLUE, true);

    addIdCardText(front,
            "MCA Reg. No.: U85300PN2020NPL196631",
            10, Color.DKGRAY, false);

    addIdCardText(front,
            "NITI Unique ID: MH/2021/0276204",
            10, Color.DKGRAY, false);

    // PHOTO + DETAILS + QR
    LinearLayout mainRow = new LinearLayout(this);
    mainRow.setOrientation(LinearLayout.HORIZONTAL);
    mainRow.setGravity(Gravity.CENTER_VERTICAL);

    // MEMBER PHOTO
    ImageView photoView = new ImageView(this);
    photoView.setBackgroundColor(Color.rgb(235, 240, 250));
    photoView.setScaleType(ImageView.ScaleType.CENTER_CROP);
    photoView.setImageResource(android.R.drawable.ic_menu_camera);

    LinearLayout.LayoutParams photoParams =
            new LinearLayout.LayoutParams(105, 135);
    photoParams.setMargins(0, 5, 8, 5);

    mainRow.addView(photoView, photoParams);

    // MEMBER DETAILS
    LinearLayout details = new LinearLayout(this);
    details.setOrientation(LinearLayout.VERTICAL);

    addIdCardText(details, "Name: " + safe(doc, "name"),
            12, Color.BLACK, true);

    addIdCardText(details, "Member ID: " + safe(doc, "memberId"),
            11, Color.rgb(0, 100, 0), true);

    addIdCardText(details, "Designation: " + safe(doc, "designation"),
            10, Color.BLACK, false);

    addIdCardText(details, "District: " + safe(doc, "district"),
            10, Color.BLACK, false);

    LinearLayout.LayoutParams detailsParams =
            new LinearLayout.LayoutParams(
                    0,
                    LinearLayout.LayoutParams.WRAP_CONTENT,
                    1
            );

    detailsParams.setMargins(3, 0, 3, 0);
    mainRow.addView(details, detailsParams);

    // QR CODE
    LinearLayout qrColumn = new LinearLayout(this);
    qrColumn.setOrientation(LinearLayout.VERTICAL);
    qrColumn.setGravity(Gravity.CENTER);

    addIdCardText(qrColumn, "SCAN TO VERIFY",
            10, blue, true);

    ImageView qrView = new ImageView(this);

    String id = safe(doc, "memberId");

    try {
        if (!id.isEmpty()) {

            String qrContent =
                    "https://www.ihrao.uk/?memberId=" + Uri.encode(id);

            BitMatrix matrix = new QRCodeWriter().encode(
                    qrContent,
                    BarcodeFormat.QR_CODE,
                    300,
                    300
            );

            Bitmap qrBitmap = Bitmap.createBitmap(
                    300, 300, Bitmap.Config.ARGB_8888
            );

            for (int x = 0; x < 300; x++) {
                for (int y = 0; y < 300; y++) {
                    qrBitmap.setPixel(
                            x,
                            y,
                            matrix.get(x, y)
                                    ? Color.BLACK : Color.WHITE
                    );
                }
            }

            qrView.setImageBitmap(qrBitmap);

            LinearLayout.LayoutParams qrParams =
                    new LinearLayout.LayoutParams(105, 105);

            qrColumn.addView(qrView, qrParams);

        } else {
            addIdCardText(qrColumn, "ID उपलब्ध नाही",
                    10, Color.RED, true);
        }

    } catch (WriterException e) {
        addIdCardText(qrColumn, "QR Error",
                10, Color.RED, true);
    }

    LinearLayout.LayoutParams qrColumnParams =
            new LinearLayout.LayoutParams(
                    110,
                    LinearLayout.LayoutParams.WRAP_CONTENT
            );

    mainRow.addView(qrColumn, qrColumnParams);
    front.addView(mainRow);

    // LOAD MEMBER PHOTO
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

    // OFFICE DETAILS
    addIdCardText(front, "OFFICIAL OFFICE ADDRESSES",
            12, blue, true);

    addIdCardText(front,
            "International Office: 110 - Roehampton, Vale London, United Kingdom.",
            9, Color.DKGRAY, false);

    addIdCardText(front,
            "Head Office: A-5B /154 Shanti Kunj Paschim Vihar West New Delhi - 63.",
            9, Color.DKGRAY, false);

    addIdCardText(front,
            "Pune Office: 20 / 22, Vijaynagar Dighi, Pune - 15.",
            9, Color.DKGRAY, false);

    addIdCardText(front, "Email: info@ihrao.uk",
            10, blue, true);

    addIdCardText(front, "Website: www.ihrao.uk",
            10, blue, true);

    // AUTHORISED SIGNATURE
    ImageView signatureView = new ImageView(this);
    signatureView.setImageResource(R.drawable.avinash_signature);
    signatureView.setAdjustViewBounds(true);
    signatureView.setScaleType(ImageView.ScaleType.FIT_CENTER);

    LinearLayout.LayoutParams signParams =
            new LinearLayout.LayoutParams(150, 55);

    signParams.gravity = Gravity.CENTER;
    front.addView(signatureView, signParams);

    addIdCardText(front, "Dr. Avinash D. Sakunde",
            11, Color.BLACK, true);

    addIdCardText(front, "International President - IHRAO",
            10, Color.DKGRAY, false);

    // ================= BACK SIDE =================

    LinearLayout back = new LinearLayout(this);
    back.setOrientation(LinearLayout.VERTICAL);
    back.setPadding(22, 25, 22, 25);
    back.setBackground(createIdCardBorderBackground());

    addIhraoWatermark(back);

    // BACK SIDE THREE LOGOS
    LinearLayout backLogoRow = new LinearLayout(this);
    backLogoRow.setOrientation(LinearLayout.HORIZONTAL);
    backLogoRow.setGravity(Gravity.CENTER);

    int[] backLogos = {
            R.drawable.iso_logo,
            R.drawable.ihrao_logo,
            R.drawable.aiaf_logo
    };

    for (int logo : backLogos) {
        ImageView image = new ImageView(this);
        image.setImageResource(logo);
        image.setScaleType(ImageView.ScaleType.FIT_CENTER);

        LinearLayout.LayoutParams params =
                new LinearLayout.LayoutParams(55, 55);

        params.setMargins(8, 5, 8, 5);
        backLogoRow.addView(image, params);
    }

    back.addView(backLogoRow);

    addIdCardText(back, "INTERNATIONAL HUMAN RIGHTS",
            16, blue, true);

    addIdCardText(back, "AMBASSADORS ORGANISATION",
            16, blue, true);

    addIdCardText(back, "IMPORTANT INSTRUCTIONS",
            19, Color.BLUE, true);

    addIdCardText(back,
            "1. This card is the property of IHRAO.",
            13, Color.BLACK, false);

    addIdCardText(back,
            "2. This card must be carried by the registered member.",
            13, Color.BLACK, false);

    addIdCardText(back,
            "3. This card is valid only after verification by IHRAO.",
            13, Color.BLACK, false);

    addIdCardText(back,
            "4. This card must not be transferred to another person.",
            13, Color.BLACK, false);

    addIdCardText(back,
            "5. If this card is lost, inform the IHRAO office.",
            13, Color.BLACK, false);

    addIdCardText(back,
            "6. The organisation reserves the right to verify membership.",
            13, Color.BLACK, false);

    addIdCardText(back,
            "7. Misuse of this card is not permitted.",
            13, Color.BLACK, false);

    addIdCardText(back, "FOR VERIFICATION & ENQUIRY",
            14, blue, true);

    addIdCardText(back, "Email: info@ihrao.uk",
            12, Color.BLACK, true);

    addIdCardText(back, "Website: www.ihrao.uk",
            12, Color.BLACK, true);

    addIdCardText(back,
            "MCA Reg. No.: U85300PN2020NPL196631",
            11, Color.DKGRAY, false);

    addIdCardText(back,
            "NITI Unique ID: MH/2021/0276204",
            11, Color.DKGRAY, false);

    // DISPLAY BOTH SIDES
    LinearLayout.LayoutParams cardParams =
            new LinearLayout.LayoutParams(
                    LinearLayout.LayoutParams.MATCH_PARENT,
                    LinearLayout.LayoutParams.WRAP_CONTENT
            );

    cardParams.setMargins(0, 12, 0, 12);

    layout.addView(front, cardParams);

    addIdCardText(layout, "BACK SIDE",
            16, Color.BLUE, true);

    layout.addView(back, cardParams);

    addButton("Download ID Card (Front + Back PDF)",
            () -> downloadIdCardPdf(front, back));

    addButton("Back to Profile", this::reloadMemberProfile);
}

    private void addIhraoWatermark(LinearLayout card) {
    ImageView watermark = new ImageView(this);
    watermark.setImageResource(R.drawable.ihrao_logo);
    watermark.setAlpha(0.10f);
    watermark.setScaleType(ImageView.ScaleType.FIT_CENTER);

    watermark.setLayoutParams(new LinearLayout.LayoutParams(
            LinearLayout.LayoutParams.MATCH_PARENT, 180));

    card.addView(watermark, 0);
}  
// ================= WATERMARK BACKGROUND =================

private android.graphics.drawable.Drawable createIdCardBorderBackground() {
    final int gold = Color.rgb(212, 175, 55);
    final int navy = Color.rgb(0, 35, 90);
    final float density = getResources().getDisplayMetrics().density;
    final int outerWidth = Math.round(5 * density);
    final int innerWidth = Math.round(2 * density);
    final int innerInset = Math.round(8 * density);
    final float radius = 18 * density;

    android.graphics.drawable.GradientDrawable outer =
            new android.graphics.drawable.GradientDrawable();
    outer.setShape(android.graphics.drawable.GradientDrawable.RECTANGLE);
    outer.setColor(Color.TRANSPARENT);
    outer.setCornerRadius(radius);
    outer.setStroke(outerWidth, gold);

    android.graphics.drawable.GradientDrawable inner =
            new android.graphics.drawable.GradientDrawable();
    inner.setShape(android.graphics.drawable.GradientDrawable.RECTANGLE);
    inner.setColor(Color.TRANSPARENT);
    inner.setCornerRadius(Math.max(0, radius - innerInset));
    inner.setStroke(innerWidth, navy);

    android.graphics.drawable.LayerDrawable layers =
            new android.graphics.drawable.LayerDrawable(
                    new android.graphics.drawable.Drawable[]{
                            createIdWatermarkBackground(), outer, inner
                    });
    layers.setLayerInset(2, innerInset, innerInset, innerInset, innerInset);
    return layers;
}

private android.graphics.drawable.Drawable createIdWatermarkBackground() {

    Bitmap background = Bitmap.createBitmap(
            800, 1200, Bitmap.Config.ARGB_8888);

    android.graphics.Canvas canvas =
            new android.graphics.Canvas(background);

    canvas.drawColor(Color.WHITE);

    android.graphics.Paint paint = new android.graphics.Paint(
            android.graphics.Paint.ANTI_ALIAS_FLAG);

    paint.setAlpha(22);

    int[] logos = {
            R.drawable.ihrao_logo,
            R.drawable.aiaf_logo,
            R.drawable.iso_logo
    };

    int x = 90;

    for (int logoId : logos) {
        Bitmap logo = BitmapFactory.decodeResource(
                getResources(), logoId);

        if (logo != null) {
            android.graphics.RectF rect =
                    new android.graphics.RectF(
                            x, 430, x + 200, 630);

            canvas.drawBitmap(logo, null, rect, paint);
        }

        x += 210;
    }

    return new android.graphics.drawable.BitmapDrawable(
            getResources(), background);
}


// ================= PDF DOWNLOAD FRONT + BACK =================

private void downloadIdCardPdf(LinearLayout front, LinearLayout back) {

    PdfDocument pdf = null;

    try {
        pdf = new PdfDocument();

        LinearLayout[] cards = {front, back};

        for (int i = 0; i < cards.length; i++) {

            LinearLayout card = cards[i];

            card.measure(
                    View.MeasureSpec.makeMeasureSpec(
                            800, View.MeasureSpec.EXACTLY),
                    View.MeasureSpec.makeMeasureSpec(
                            0, View.MeasureSpec.UNSPECIFIED));

        card.layout(0, 0,
                    card.getMeasuredWidth(),
                    card.getMeasuredHeight());

            Bitmap bitmap = Bitmap.createBitmap(
                    card.getMeasuredWidth(),
                    card.getMeasuredHeight(),
                    Bitmap.Config.ARGB_8888);

            android.graphics.Canvas bitmapCanvas =
                    new android.graphics.Canvas(bitmap);

            card.draw(bitmapCanvas);

            PdfDocument.PageInfo pageInfo =
                    new PdfDocument.PageInfo.Builder(
                            595, 842, i + 1).create();

            PdfDocument.Page page = pdf.startPage(pageInfo);

            float availableWidth = 515f;
            float availableHeight = 762f;

            float scale = Math.min(
                    availableWidth / bitmap.getWidth(),
                    availableHeight / bitmap.getHeight());

            float drawWidth = bitmap.getWidth() * scale;
            float drawHeight = bitmap.getHeight() * scale;

            float left = (595f - drawWidth) / 2f;
            float top = (842f - drawHeight) / 2f;

            android.graphics.RectF rect =
                    new android.graphics.RectF(
                            left, top,
                            left + drawWidth,
                            top + drawHeight);

            android.graphics.Paint paint =
                    new android.graphics.Paint(
                            android.graphics.Paint.ANTI_ALIAS_FLAG);

            page.getCanvas().drawBitmap(
                    bitmap, null, rect, paint);

            pdf.finishPage(page);

            bitmap.recycle();
        }

    ContentValues values = new ContentValues();

        values.put(MediaStore.Downloads.DISPLAY_NAME,
                "IHRAO_ID_Card_" +
                        System.currentTimeMillis() + ".pdf");

        values.put(MediaStore.Downloads.MIME_TYPE,
                "application/pdf");

        values.put(MediaStore.Downloads.IS_PENDING, 1);

        android.net.Uri uri = getContentResolver().insert(
                MediaStore.Downloads.EXTERNAL_CONTENT_URI,
                values);

        if (uri != null) {

            try (OutputStream output =
                         getContentResolver().openOutputStream(uri)) {

                if (output == null) {
                    throw new Exception("PDF Output Stream उपलब्ध नाही.");
                }

                pdf.writeTo(output);
            }

            values.clear();
            values.put(MediaStore.Downloads.IS_PENDING, 0);

            getContentResolver().update(
                    uri, values, null, null);

            toast("Front आणि Back ID Card PDF Downloads मध्ये सेव्ह झाले.");

        } else {
            toast("PDF सेव्ह करता आले नाही.");
        }

    } catch (Exception e) {

        toast("PDF Error: " + e.getMessage());

    } finally {

        if (pdf != null) {
            pdf.close();
        }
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
        addButton("Refresh Members", this::showMembers);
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
        addButton("Back", () -> {
    if ("admin".equals(currentRole) || "super_admin".equals(currentRole)) {
        showAdminDashboard();
    } else {
        reloadMemberProfile();
    }
});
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
body.setMinLines(8);
body.setMaxLines(15);
body.setGravity(Gravity.TOP);
body.setTextSize(14);
body.setInputType(
        InputType.TYPE_CLASS_TEXT |
        InputType.TYPE_TEXT_FLAG_MULTI_LINE
);
body.setPadding(12, 12, 12, 12);
body.setVerticalScrollBarEnabled(true);

LinearLayout.LayoutParams bodyParams =
        new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                250
        );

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


private void createAndSaveLetterPdf(DocumentSnapshot letter) {
    toast("Appointment Letter PDF तयार होत आहे...");

    String uid = safe(letter, "memberUid");

    if (uid == null || uid.trim().isEmpty()) {
        toast("Member UID मिळाला नाही.");
        saveAppointmentPdf(letter, null);
        return;
    }

    db.collection("Members").document(uid).get()
            .addOnSuccessListener(memberDoc -> {

                if (!memberDoc.exists()) {
                    toast("Member माहिती मिळाली नाही.");
                    saveAppointmentPdf(letter, null);
                    return;
                }

                String photoUrl = safe(memberDoc, "photoUrl");

                if (photoUrl == null || photoUrl.trim().isEmpty()) {
                    toast("Member Photo URL उपलब्ध नाही.");
                    saveAppointmentPdf(letter, null);
                    return;
                }

                new Thread(() -> {
                    Bitmap memberPhoto = null;

                           try {
                        java.net.URL url = new java.net.URL(photoUrl);
                        java.net.HttpURLConnection connection =
                                (java.net.HttpURLConnection) url.openConnection();

                        connection.setConnectTimeout(15000);
                        connection.setReadTimeout(15000);
                        connection.connect();

                        try (java.io.InputStream input =
                                     connection.getInputStream()) {
                            memberPhoto = BitmapFactory.decodeStream(input);
                        }

                        connection.disconnect();

                    } catch (Exception e) {
                        android.util.Log.e("AppointmentPDF",
                                "Member photo download failed", e);
                    }

                    Bitmap finalPhoto = memberPhoto;

                    runOnUiThread(() ->
                            saveAppointmentPdf(letter, finalPhoto));

                }).start();
            })
            .addOnFailureListener(e -> {
                toast("Member Photo Load Failed: " + e.getMessage());
                saveAppointmentPdf(letter, null);
            });
}

private void showMyLetters(String uid) {
        setupLayout();
        addText("MY APPOINTMENT LETTERS", 22, Color.BLUE);
        TextView loading = new TextView(this);
        loading.setText("पत्रे लोड होत आहेत...");
        loading.setTextSize(16);
        layout.addView(loading);

    db.collection("AppointmentLetters")
        .whereEqualTo("memberUid", uid)
        .get()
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

    final int pageWidth = 595;
    final int pageHeight = 842;

    Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);
    Paint linePaint = new Paint(Paint.ANTI_ALIAS_FLAG);

    // ================= PAGE 1 =================

    PdfDocument.Page page1 = pdf.startPage(
            new PdfDocument.PageInfo.Builder(pageWidth, pageHeight, 1).create());

    Canvas canvas = page1.getCanvas();

    drawAppointmentPageFrame(canvas);

    // IHRAO LOGO
    Bitmap logo = BitmapFactory.decodeResource(
            getResources(), R.drawable.ihrao_logo);

    if (logo != null) {
        canvas.drawBitmap(logo, null,
                new android.graphics.Rect(242, 38, 350, 128), paint);
        logo.recycle();
    }

    // PRESIDENT DETAILS
    paint.setTextAlign(Paint.Align.CENTER);
    paint.setColor(Color.rgb(35, 45, 90));
    paint.setTypeface(Typeface.create("serif", Typeface.BOLD));
    paint.setTextSize(11);

    canvas.drawText("DR. AVINASH D. SAKUNDE", 145, 75, paint);

    paint.setTextSize(9);
    canvas.drawText("(International President)", 145, 94, paint);
    canvas.drawText("Email : avinashsakunde@gmail.com", 145, 110, paint);

    // ORGANIZATION DETAILS
    paint.setTextSize(11);
    canvas.drawText("International Human Right", 450, 65, paint);
    canvas.drawText("Ambassadors Organization", 450, 82, paint);
    canvas.drawText("ISO - 9001:2015", 450, 99, paint);
    canvas.drawText("Associate with United Nation", 450, 116, paint);

        // REGISTRATION DETAILS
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

    linePaint.setColor(Color.rgb(90, 185, 190));
    linePaint.setStrokeWidth(1.5f);
    canvas.drawLine(45, 200, 550, 200, linePaint);

    // MEMBER PHOTO
    if (memberPhoto != null) {
        Paint photoPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        photoPaint.setFilterBitmap(true);

        android.graphics.Rect photoRect =
                new android.graphics.Rect(75, 225, 165, 340);

    canvas.drawRect(photoRect, linePaint);
        canvas.drawBitmap(memberPhoto, null, photoRect, photoPaint);
    }

    // MEMBER NAME
    paint.setTextAlign(Paint.Align.CENTER);
    paint.setColor(Color.BLACK);
    paint.setTypeface(Typeface.create("sans-serif", Typeface.BOLD));
    paint.setTextSize(15);

    canvas.drawText(safe(letter, "memberName"), 365, 245, paint);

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

    canvas.drawText("Member ID: " + safe(letter, "memberId"), 75, 355, paint);
    canvas.drawText("District: " + safe(letter, "district"), 75, 370, paint);
    canvas.drawText("Date: " + safe(letter, "letterDate"), 75, 385, paint);

    // APPOINTMENT BODY - PAGE 1
    paint.setTextSize(9.5f);
    paint.setTypeface(Typeface.create("sans-serif", Typeface.NORMAL));
    paint.setColor(Color.BLACK);

    java.util.ArrayList<String> bodyLines =
            appointmentWrapLines(safe(letter, "body"), paint, 485);

    int bodyIndex = 0;
    int bodyY = 415;

    while (bodyIndex < bodyLines.size() && bodyY <= 585) {
        canvas.drawText(bodyLines.get(bodyIndex), 55, bodyY, paint);
        bodyY += 15;
        bodyIndex++;
    }

    // THREE OFFICIAL SIGNATURES - PAGE 1
    int signY = 625;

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

    drawAppointmentFooter(canvas, paint);

    pdf.finishPage(page1);


    // ================= PAGE 2 =================

    PdfDocument.Page page2 = pdf.startPage(
            new PdfDocument.PageInfo.Builder(pageWidth, pageHeight, 2).create());

    Canvas canvas2 = page2.getCanvas();

    drawAppointmentPageFrame(canvas2);

    paint.setTextAlign(Paint.Align.CENTER);
    paint.setColor(Color.rgb(35, 45, 90));
    paint.setTypeface(Typeface.create("sans-serif", Typeface.BOLD));
    paint.setTextSize(16);

    canvas2.drawText("APPOINTMENT LETTER - CONTINUED",
            297, 75, paint);

    linePaint.setColor(Color.rgb(90, 185, 190));
    linePaint.setStrokeWidth(1);
    canvas2.drawLine(45, 90, 550, 90, linePaint);

    // REMAINING APPOINTMENT BODY
    paint.setTextAlign(Paint.Align.LEFT);
    paint.setColor(Color.BLACK);
    paint.setTypeface(Typeface.create("sans-serif", Typeface.NORMAL));
    paint.setTextSize(9.5f);

    int page2Y = 115;

    while (bodyIndex < bodyLines.size() && page2Y <= 245) {
        canvas2.drawText(bodyLines.get(bodyIndex), 55, page2Y, paint);
        page2Y += 15;
        bodyIndex++;
    }

    page2Y += 15;

    // RESPONSIBILITIES
    page2Y = drawAppointmentSection(
            canvas2, paint, "RESPONSIBILITIES",
            "1. The appointed member shall work in accordance with the objectives and guidelines of the organization.\n" +
            "2. The member shall maintain discipline, honesty and professional conduct while performing assigned responsibilities.\n" +
            "3. The member shall respect the applicable laws, rules and regulations.\n" +
            "4. The member shall not misuse the organization's name, identity or documents.\n" +
            "5. The member shall submit reports and updates to the authorized office whenever required.",
            page2Y);

    page2Y += 12;

     // TERMS AND CONDITIONS
    page2Y = drawAppointmentSection(
            canvas2, paint, "TERMS & CONDITIONS",
            "1. This appointment is subject to the rules, policies and decisions of the organization.\n" +
            "2. The member shall not make any unauthorized commitment or financial promise on behalf of the organization.\n" +
            "3. Any change, suspension or termination of the appointment shall be as per the organization's applicable rules and procedures.\n" +
            "4. The member shall keep confidential any non-public information received during organizational work.\n" +
            "5. The appointment does not confer any government authority or statutory power.",
            page2Y);

    page2Y += 12;

    // DISCLAIMER
    page2Y = drawAppointmentSection(
            canvas2, paint, "DISCLAIMER",
            "This appointment letter is issued for organizational purposes only. The appointment does not make the member a government officer or provide police, judicial or other statutory powers. The member must not claim any authority that has not been specifically granted in writing by the competent authority. The organization and member shall act in accordance with applicable laws.",
            page2Y);

    // REGISTRATION DETAILS
    paint.setTextAlign(Paint.Align.LEFT);
    paint.setColor(Color.rgb(35, 45, 90));
    paint.setTypeface(Typeface.create("sans-serif", Typeface.BOLD));
    paint.setTextSize(8);

    canvas2.drawText("Registration No.: U85300PN2020NPL196631",
            55, 715, paint);

    canvas2.drawText("Unique ID: MH/2021/0276204",
            55, 729, paint);

    drawAppointmentFooter(canvas2, paint);

    pdf.finishPage(page2);

    ByteArrayOutputStream output = new ByteArrayOutputStream();

    pdf.writeTo(output);
    pdf.close();

    return output.toByteArray();
}


// ================= PAGE BORDER AND WATERMARK =================

private void drawAppointmentPageFrame(Canvas canvas) {

    Paint p = new Paint(Paint.ANTI_ALIAS_FLAG);

    Bitmap watermark = BitmapFactory.decodeResource(
            getResources(), R.drawable.ihrao_logo);

    if (watermark != null) {
        Paint wp = new Paint(Paint.ANTI_ALIAS_FLAG);
        wp.setAlpha(20);
        wp.setFilterBitmap(true);

        canvas.drawBitmap(watermark, null,
                new android.graphics.Rect(150, 300, 445, 620), wp);

        watermark.recycle();
    }

    p.setStyle(Paint.Style.STROKE);
    p.setStrokeWidth(2.5f);
    p.setColor(Color.rgb(90, 185, 190));

    for (int x = 15; x < 580; x += 18) {
        canvas.drawLine(x, 15, x + 9, 24, p);
        canvas.drawLine(x + 9, 24, x + 18, 15, p);
        canvas.drawLine(x, 827, x + 9, 818, p);
        canvas.drawLine(x + 9, 818, x + 18, 827, p);
    }

    for (int yy = 25; yy < 815; yy += 18) {
        canvas.drawLine(15, yy, 24, yy + 9, p);
        canvas.drawLine(24, yy + 9, 15, yy + 18, p);
        canvas.drawLine(580, yy, 571, yy + 9, p);
        canvas.drawLine(571, yy + 9, 580, yy + 18, p);
    }

    p.setStrokeWidth(1);
    p.setColor(Color.rgb(170, 215, 205));

    canvas.drawRoundRect(35, 35, 560, 807, 25, 25, p);
}


// ================= FOOTER AND BOTH LOGOS =================

private void drawAppointmentFooter(Canvas canvas, Paint paint) {

    Paint p = new Paint(Paint.ANTI_ALIAS_FLAG);

    Bitmap aiafLogo = BitmapFactory.decodeResource(
            getResources(), R.drawable.aiaf_logo);

    if (aiafLogo != null) {
        canvas.drawBitmap(aiafLogo, null,
                new android.graphics.Rect(55, 750, 105, 795), p);
        aiafLogo.recycle();
    }

    Bitmap isoLogo = BitmapFactory.decodeResource(
            getResources(), R.drawable.iso_logo);

    if (isoLogo != null) {
        canvas.drawBitmap(isoLogo, null,
                new android.graphics.Rect(115, 750, 165, 795), p);
        isoLogo.recycle();
    }

     p.setColor(Color.rgb(35, 45, 90));
    p.setTypeface(Typeface.create("sans-serif", Typeface.BOLD));
    p.setTextSize(7.5f);
    p.setTextAlign(Paint.Align.LEFT);

    canvas.drawText(
            "International Office : 110 - Roehampton, Vale London, United Kingdom.",
            180, 765, p);

    canvas.drawText(
            "Head Office : A-5B/154 Shanti Kunj Paschim Vihar West New Delhi - 63.",
            180, 780, p);

    canvas.drawText(
            "Pune Office : 20/22, Vijaynagar Dighi, Pune - 411015.",
            180, 795, p);

    canvas.drawText("Website: www.ihrao.org", 180, 810, p);
}


// ================= SECTION TEXT =================

private int drawAppointmentSection(
        Canvas canvas, Paint paint, String heading, String content, int y) {

    paint.setTextAlign(Paint.Align.LEFT);
    paint.setColor(Color.rgb(0, 65, 110));
    paint.setTypeface(Typeface.create("sans-serif", Typeface.BOLD));
    paint.setTextSize(11);

    canvas.drawText(heading, 55, y, paint);

    y += 17;

    paint.setColor(Color.BLACK);
    paint.setTypeface(Typeface.create("sans-serif", Typeface.NORMAL));
    paint.setTextSize(8.5f);

    String[] paragraphs = content.split("\\n");

    for (String paragraph : paragraphs) {

        String remaining = paragraph.trim();

        while (!remaining.isEmpty()) {

            int count = paint.breakText(
                    remaining, true, 485, null);

         if (count <= 0) break;

            String line = remaining.substring(0, count).trim();

            canvas.drawText(line, 55, y, paint);

            y += 13;
            remaining = remaining.substring(count).trim();
        }
    }

    return y;
}


// ================= WRAP APPOINTMENT BODY =================

private java.util.ArrayList<String> appointmentWrapLines(
        String value, Paint paint, int maxWidth) {

    java.util.ArrayList<String> lines =
            new java.util.ArrayList<>();

    if (value == null || value.trim().isEmpty()) {
        lines.add("");
        return lines;
    }

    String[] paragraphs = value.split("\\n");

    for (String paragraph : paragraphs) {

        String remaining = paragraph.trim();

        if (remaining.isEmpty()) {
            lines.add("");
            continue;
        }

        while (!remaining.isEmpty()) {

            int count = paint.breakText(
                    remaining, true, maxWidth, null);

            if (count <= 0) break;

            if (count < remaining.length()) {
                int space = remaining.lastIndexOf(' ', count);

                if (space > 0) {
                    count = space;
                }
            }

        lines.add(remaining.substring(0, count).trim());

            remaining = remaining.substring(count).trim();
        }
    }

    return lines;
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

private void saveAppointmentPdf(DocumentSnapshot letter, Bitmap memberPhoto) {
    try {
        byte[] pdfBytes = buildAppointmentPdf(letter, memberPhoto);

        if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.Q) {

            ContentValues values = new ContentValues();
            values.put(android.provider.MediaStore.MediaColumns.DISPLAY_NAME,
                    "Appointment_Letter_" + safe(letter, "memberId") + ".pdf");
            values.put(android.provider.MediaStore.MediaColumns.MIME_TYPE,
                    "application/pdf");
            values.put(android.provider.MediaStore.MediaColumns.RELATIVE_PATH,
                    Environment.DIRECTORY_DOWNLOADS);

            Uri uri = getContentResolver().insert(
                    android.provider.MediaStore.Downloads.EXTERNAL_CONTENT_URI,
                    values);

            if (uri == null) {
                toast("PDF Save करता आले नाही.");
                return;
            }

            java.io.OutputStream output =
                    getContentResolver().openOutputStream(uri);

            if (output != null) {
                output.write(pdfBytes);
                output.close();
                toast("Appointment PDF Downloads मध्ये सेव्ह झाले.");
            }

        } else {
            toast("PDF सेव्ह करण्यासाठी Android storage permission आवश्यक आहे.");
        }

    } catch (Exception e) {
        toast("PDF Error: " + e.getMessage());
        android.util.Log.e("AppointmentPDF", "PDF save failed", e);
    }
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
