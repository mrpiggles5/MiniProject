package cs.william.miniproject;

import android.os.Bundle;
import android.text.TextUtils;
import android.view.View;
import android.widget.*;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import com.google.firebase.auth.*;
import com.google.firebase.firestore.*;
import java.util.HashMap;
import java.util.Map;

public class LoginActivity extends AppCompatActivity {
    private EditText etEmail, etPassword;
    private Button btnRegister, btnLogin;
    private Spinner spinnerRole;
    private ProgressBar prog;
    private FirebaseAuth auth;
    private FirebaseFirestore db;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_login);
        etEmail = findViewById(R.id.etEmail);
        etPassword = findViewById(R.id.etPassword);
        btnRegister = findViewById(R.id.btnRegister);
        btnLogin = findViewById(R.id.btnLogin);
        spinnerRole = findViewById(R.id.spinnerRole);
        prog = findViewById(R.id.prog);

        auth = FirebaseAuth.getInstance();
        db = FirebaseFirestore.getInstance();

        btnRegister.setOnClickListener(v -> register());
        btnLogin.setOnClickListener(v -> login());
    }

    private void showProgress(boolean show) {
        prog.setVisibility(show? View.VISIBLE: View.GONE);
        btnLogin.setEnabled(!show);
        btnRegister.setEnabled(!show);
    }

    private void register() {
        String email = etEmail.getText().toString().trim();
        String pass = etPassword.getText().toString().trim();
        final String role = spinnerRole.getSelectedItem().toString();

        if (TextUtils.isEmpty(email) || TextUtils.isEmpty(pass)) {
            Toast.makeText(this, "Email & password required", Toast.LENGTH_SHORT).show();
            return;
        }
        showProgress(true);
        auth.createUserWithEmailAndPassword(email, pass)
                .addOnCompleteListener(task -> {
                    if (task.isSuccessful()) {
                        String uid = auth.getCurrentUser().getUid();
                        // Create users/{uid} doc with role
                        Map<String, Object> userDoc = new HashMap<>();
                        userDoc.put("role", role);
                        userDoc.put("email", email);
                        db.collection("users").document(uid).set(userDoc)
                                .addOnSuccessListener(aVoid -> {
                                    showProgress(false);
                                    Toast.makeText(this, "Registered as " + role, Toast.LENGTH_SHORT).show();
                                    // TODO: navigate to Admin/Player main
                                })
                                .addOnFailureListener(e -> {
                                    showProgress(false);
                                    Toast.makeText(this, "Firestore error: " + e.getMessage(), Toast.LENGTH_LONG).show();
                                });
                    } else {
                        showProgress(false);
                        Toast.makeText(this, "Register failed: " + task.getException().getMessage(), Toast.LENGTH_LONG).show();
                    }
                });
    }

    private void login() {
        String email = etEmail.getText().toString().trim();
        String pass = etPassword.getText().toString().trim();
        if (TextUtils.isEmpty(email) || TextUtils.isEmpty(pass)) {
            Toast.makeText(this, "Email & password required", Toast.LENGTH_SHORT).show();
            return;
        }
        showProgress(true);
        auth.signInWithEmailAndPassword(email, pass)
                .addOnCompleteListener(task -> {
                    if (task.isSuccessful()) {
                        String uid = auth.getCurrentUser().getUid();
                        // load role from Firestore
                        db.collection("users").document(uid).get()
                                .addOnSuccessListener(documentSnapshot -> {
                                    showProgress(false);
                                    if (documentSnapshot.exists()) {
                                        String role = documentSnapshot.getString("role");
                                        Toast.makeText(this, "Logged in as " + role, Toast.LENGTH_SHORT).show();
                                        if ("admin".equals(role)) {
                                            // TODO: start AdminMainActivity
                                        } else {
                                            // TODO: start PlayerMainActivity
                                        }
                                    } else {
                                        // if no role found treat as player (or force setup)
                                        Toast.makeText(this, "Role not set — treat as player", Toast.LENGTH_SHORT).show();
                                        // TODO: start PlayerMainActivity
                                    }
                                }).addOnFailureListener(e -> {
                                    showProgress(false);
                                    Toast.makeText(this, "Failed to load role: " + e.getMessage(), Toast.LENGTH_LONG).show();
                                });
                    } else {
                        showProgress(false);
                        Toast.makeText(this, "Login failed: " + task.getException().getMessage(), Toast.LENGTH_LONG).show();
                    }
                });
    }
}
