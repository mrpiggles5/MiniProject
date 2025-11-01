package cs.william.miniproject;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import com.google.firebase.auth.FirebaseAuth;

public class PlayerActivity extends AppCompatActivity {

    private Button btnPlayQuiz, btnLogoutPlayer;
    private FirebaseAuth auth;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_player);

        auth = FirebaseAuth.getInstance();
        btnPlayQuiz = findViewById(R.id.btnPlayQuiz);
        btnLogoutPlayer = findViewById(R.id.btnLogoutPlayer);

        btnPlayQuiz.setOnClickListener(v ->
                Toast.makeText(this, "Play quiz coming soon!", Toast.LENGTH_SHORT).show()
        );

        btnLogoutPlayer.setOnClickListener(v -> {
            auth.signOut();
            startActivity(new Intent(PlayerActivity.this, LoginActivity.class));
            finish();
        });
    }
}
