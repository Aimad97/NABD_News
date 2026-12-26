package com.example.nabd_news;

import android.content.Intent;
import android.os.Bundle;
import android.text.TextUtils;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.example.nabd_news.data.AuthRepository;
import com.example.nabd_news.data.UserAccount;
import com.example.nabd_news.utils.AppExecutors;
import com.example.nabd_news.utils.FieldErrors;
import com.example.nabd_news.utils.SessionManager;
import com.google.android.material.textfield.TextInputLayout;

public class LoginActivity extends AppCompatActivity {

    private TextInputLayout tilLogin, tilPassword;
    private EditText etLogin, etPassword;
    private Button btnLogin;
    private ProgressBar progressLogin;
    private TextView tvGoToRegister;
    private SessionManager sessionManager;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_login);

        sessionManager = new SessionManager(this);

        // Already logged in from a previous session? Skip straight to the app.
        // This is the persistence requirement in action: the session survives
        // the app being closed and reopened.
        if (sessionManager.isLoggedIn()) {
            goToMain();
            return;
        }

        tilLogin = findViewById(R.id.tilLogin);
        tilPassword = findViewById(R.id.tilPassword);
        etLogin = findViewById(R.id.etLogin);
        etPassword = findViewById(R.id.etPassword);
        btnLogin = findViewById(R.id.btnLogin);
        progressLogin = findViewById(R.id.progressLogin);
        tvGoToRegister = findViewById(R.id.tvGoToRegister);

        FieldErrors.clearOnEdit(tilLogin, tilPassword);
        btnLogin.setOnClickListener(v -> attemptLogin());
        tvGoToRegister.setOnClickListener(v ->
                startActivity(new Intent(LoginActivity.this, RegistreActivity.class)));
    }

    private void attemptLogin() {
        String login = etLogin.getText().toString().trim();
        String password = etPassword.getText().toString().trim();

        // --- Input validation (cahier des charges: sécurité) ---
        if (TextUtils.isEmpty(login)) {
            FieldErrors.show(tilLogin, getString(R.string.error_required));
            return;
        }
        if (TextUtils.isEmpty(password)) {
            FieldErrors.show(tilPassword, getString(R.string.error_required));
            return;
        }

        setLoading(true);

        // --- SQLite query and bcrypt check on a background thread; the ProgressBar
        // keeps the UI thread free. ---
        AuthRepository accounts = new AuthRepository(this);
        AppExecutors.diskIO(() -> {
            UserAccount user = accounts.login(login, password);
            AppExecutors.mainThread(() -> onLoginResult(user));
        });
    }

    private void onLoginResult(UserAccount user) {
        if (isFinishing() || isDestroyed()) return; // the user left the screen in the meantime
        setLoading(false);
        if (user == null) {
            // Same message for both causes: does not reveal which accounts exist
            FieldErrors.show(tilPassword, getString(R.string.error_login_failed));
            return;
        }
        sessionManager.saveSession(user.getId(), user.getUsername());
        Toast.makeText(this, R.string.login_success, Toast.LENGTH_SHORT).show();
        goToMain();
    }

    private void setLoading(boolean loading) {
        progressLogin.setVisibility(loading ? View.VISIBLE : View.GONE);
        btnLogin.setEnabled(!loading);
    }

    private void goToMain() {
        // Explicit Intent, passing data to the next screen
        // (cahier des charges: Intent explicite + transmission de données)
        Intent intent = new Intent(LoginActivity.this, MainActivity.class);
        intent.putExtra("username", sessionManager.getUsername());
        startActivity(intent);
        finish();
    }
}
