package cs.william.miniproject;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.firestore.FirebaseFirestore;

import java.util.HashMap;
import java.util.Map;

public class RegisterActivity extends AppCompatActivity {

    private EditText emailEditText, passwordEditText;
    private Button btnRegister, btnLoginRedirect, btnAdmin, btnPlayer;
    private String selectedRole = ""; // stores which role the user picks

    private FirebaseAuth mAuth;
    private FirebaseFirestore db;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_register);

        mAuth = FirebaseAuth.getInstance();
        db = FirebaseFirestore.getInstance();

        emailEditText = findViewById(R.id.editEmail);
        passwordEditText = findViewById(R.id.editPassword);
        btnRegister = findViewById(R.id.btnRegister);
        btnLoginRedirect = findViewById(R.id.btnLoginRedirect);
        btnAdmin = findViewById(R.id.btnAdmin);
        btnPlayer = findViewById(R.id.btnPlayer);

        // --- Role selection buttons ---
        btnAdmin.setOnClickListener(v -> {
            selectedRole = "admin";
            btnAdmin.setEnabled(false);
            btnPlayer.setEnabled(true);
            Toast.makeText(this, "Selected: Admin", Toast.LENGTH_SHORT).show();
        });

        btnPlayer.setOnClickListener(v -> {
            selectedRole = "player";
            btnPlayer.setEnabled(false);
            btnAdmin.setEnabled(true);
            Toast.makeText(this, "Selected: Player", Toast.LENGTH_SHORT).show();
        });

        // --- Register button ---
        btnRegister.setOnClickListener(v -> {
            String email = emailEditText.getText().toString().trim();
            String password = passwordEditText.getText().toString().trim();

            if (email.isEmpty() || password.isEmpty() || selectedRole.isEmpty()) {
                Toast.makeText(this, "Please fill all fields and select a role", Toast.LENGTH_SHORT).show();
                return;
            }

            mAuth.createUserWithEmailAndPassword(email, password)
                    .addOnSuccessListener(authResult -> {
                        // save user role in Firestore
                        Map<String, Object> user = new HashMap<>();
                        user.put("email", email);
                        user.put("role", selectedRole);

                        db.collection("users").document(mAuth.getCurrentUser().getUid())
                                .set(user)
                                .addOnSuccessListener(unused -> {
                                    Toast.makeText(this, "Registered successfully as " + selectedRole, Toast.LENGTH_SHORT).show();

                                    if (selectedRole.equals("admin")) {
                                        startActivity(new Intent(this, AdminActivity.class));
                                    } else {
                                        startActivity(new Intent(this, PlayerActivity.class));
                                    }
                                    finish();
                                })
                                .addOnFailureListener(e ->
                                        Toast.makeText(this, "Firestore error: " + e.getMessage(), Toast.LENGTH_SHORT).show());
                    })
                    .addOnFailureListener(e ->
                            Toast.makeText(this, "Registration failed: " + e.getMessage(), Toast.LENGTH_SHORT).show());
        });

        btnLoginRedirect.setOnClickListener(v -> {
            startActivity(new Intent(this, LoginActivity.class));
            finish();
        });
    }
}
