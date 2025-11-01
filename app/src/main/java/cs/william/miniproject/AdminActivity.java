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

public class AdminActivity extends AppCompatActivity {

    private EditText editQuizName, editCategory, editDifficulty;
    private Button btnCreateQuiz, btnLogoutAdmin;

    private FirebaseFirestore db;
    private FirebaseAuth auth;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_admin);

        db = FirebaseFirestore.getInstance();
        auth = FirebaseAuth.getInstance();

        editQuizName = findViewById(R.id.editQuizName);
        editCategory = findViewById(R.id.editCategory);
        editDifficulty = findViewById(R.id.editDifficulty);
        btnCreateQuiz = findViewById(R.id.btnCreateQuiz);
        btnLogoutAdmin = findViewById(R.id.btnLogoutAdmin);

        btnCreateQuiz.setOnClickListener(v -> createQuiz());
        btnLogoutAdmin.setOnClickListener(v -> {
            auth.signOut();
            startActivity(new Intent(AdminActivity.this, LoginActivity.class));
            finish();
        });
    }

    private void createQuiz() {
        String name = editQuizName.getText().toString().trim();
        String category = editCategory.getText().toString().trim();
        String difficulty = editDifficulty.getText().toString().trim();

        if (name.isEmpty() || category.isEmpty() || difficulty.isEmpty()) {
            Toast.makeText(this, "Please fill all fields", Toast.LENGTH_SHORT).show();
            return;
        }

        Map<String, Object> quiz = new HashMap<>();
        quiz.put("name", name);
        quiz.put("category", category);
        quiz.put("difficulty", difficulty);

        db.collection("quizzes")
                .add(quiz)
                .addOnSuccessListener(doc -> Toast.makeText(this, "Quiz created!", Toast.LENGTH_SHORT).show())
                .addOnFailureListener(e -> Toast.makeText(this, "Error: " + e.getMessage(), Toast.LENGTH_SHORT).show());
    }
}
