package com.example.pomodoroapp.ui.auth;

import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.os.AsyncTask;
import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import com.example.pomodoroapp.R;
import com.example.pomodoroapp.data.database.AppDatabase;
import com.example.pomodoroapp.data.database.entity.User;
import com.example.pomodoroapp.ui.main.MainActivity;
import com.example.pomodoroapp.utils.HashUtils;

public class LoginActivity extends AppCompatActivity {

    private EditText etUsername, etPassword;
    private Button btnLogin;
    private TextView tvRegister;
    private ImageView ivLogo;
    private AppDatabase database;
    private SharedPreferences sharedPreferences;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_login);

        // Inisialisasi Database
        database = AppDatabase.getInstance(this);

        // SharedPreferences buat nyimpen user login session
        sharedPreferences = getSharedPreferences("pomodoro_prefs", Context.MODE_PRIVATE);

        initViews();

        // Hapus baris yang bikin error (ImageView udah di initViews)

        btnLogin.setOnClickListener(v -> performLogin());

        tvRegister.setOnClickListener(v -> {
            Intent intent = new Intent(LoginActivity.this, RegisterActivity.class);
            startActivity(intent);
        });
    }

    private void initViews() {
        etUsername = findViewById(R.id.et_login_username);
        etPassword = findViewById(R.id.et_login_password);
        btnLogin = findViewById(R.id.btn_login);
        tvRegister = findViewById(R.id.tv_register_link);
        ivLogo = findViewById(R.id.iv_logo);
        // ivLogo udah ada di layout, ga perlu diproses lebih lanjut
    }

    private void performLogin() {
        String username = etUsername.getText().toString().trim();
        String password = etPassword.getText().toString().trim();

        if (username.isEmpty()) {
            etUsername.setError("Username tidak boleh kosong");
            return;
        }

        if (password.isEmpty()) {
            etPassword.setError("Password tidak boleh kosong");
            return;
        }

        new LoginTask(username, password).execute();
    }

    private class LoginTask extends AsyncTask<Void, Void, User> {
        private String username;
        private String password;

        public LoginTask(String username, String password) {
            this.username = username;
            this.password = password;
        }

        @Override
        protected User doInBackground(Void... voids) {
            return database.userDao().getUserByUsername(username);
        }

        @Override
        protected void onPostExecute(User user) {
            if (user == null) {
                Toast.makeText(LoginActivity.this, "Username tidak ditemukan!", Toast.LENGTH_SHORT).show();
                return;
            }

            String hashedInputPassword = HashUtils.sha256(password);

            if (hashedInputPassword.equals(user.getPasswordHash())) {
                SharedPreferences.Editor editor = sharedPreferences.edit();
                editor.putInt("current_user_id", user.getId());
                editor.putString("current_username", user.getUsername());
                editor.apply();

                Toast.makeText(LoginActivity.this, "Login berhasil! Selamat datang " + user.getUsername(), Toast.LENGTH_SHORT).show();

                Intent intent = new Intent(LoginActivity.this, MainActivity.class);
                startActivity(intent);
                finish();
            } else {
                Toast.makeText(LoginActivity.this, "Password salah!", Toast.LENGTH_SHORT).show();
            }
        }
    }
}