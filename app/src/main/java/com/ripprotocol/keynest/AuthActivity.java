package com.ripprotocol.keynest;

import android.text.InputType;
import android.view.MotionEvent;
import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;

public class AuthActivity extends AppCompatActivity {

    private EditText passwordInput;
    private Button loginButton;
    private SharedPreferences prefs;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_auth);

        // Инициализация компонентов
        passwordInput = findViewById(R.id.passwordInput);
        loginButton = findViewById(R.id.loginButton);

        // Глазок — показать/скрыть пароль
        passwordInput.setOnTouchListener(new View.OnTouchListener() {
            @Override
            public boolean onTouch(View v, MotionEvent event) {
                final int DRAWABLE_RIGHT = 2; // индекс правой drawable-иконки

                if (event.getAction() == MotionEvent.ACTION_UP) {
                    // Проверяем, кликнули ли именно по правой иконке
                    if (event.getRawX() >= (passwordInput.getRight() - passwordInput.getCompoundDrawables()[DRAWABLE_RIGHT].getBounds().width())) {
                        togglePasswordVisibility(passwordInput);
                        return true; // consumed
                    }
                }
                return false;
            }
        });

        // Настройка SharedPreferences для хранения мастер-пароля
        prefs = getSharedPreferences("KeyNestPrefs", MODE_PRIVATE);

        // Проверяем, установлен ли мастер-пароль
        String savedPassword = prefs.getString("master_password", null);

        if (savedPassword == null) {
            // Первый запуск — предлагаем установить пароль
            loginButton.setText("Установить пароль");
            loginButton.setOnClickListener(v -> setupMasterPassword());
        } else {
            // Не первый запуск — авторизация
            loginButton.setOnClickListener(v -> authenticate(savedPassword));
        }
    }

    private void setupMasterPassword() {
        String newPassword = passwordInput.getText().toString().trim();
        if (newPassword.isEmpty()) {
            Toast.makeText(this, "Введите пароль", Toast.LENGTH_SHORT).show();
            return;
        }

        // Сохраняем мастер-пароль
        SharedPreferences.Editor editor = prefs.edit();
        editor.putString("master_password", newPassword);
        editor.apply();

        Toast.makeText(this, "Пароль установлен!", Toast.LENGTH_SHORT).show();
        goToMainActivity();
    }

    private void authenticate(String savedPassword) {
        String inputPassword = passwordInput.getText().toString().trim();
        if (inputPassword.equals(savedPassword)) {
            goToMainActivity();
        } else {
            Toast.makeText(this, "Неверный пароль", Toast.LENGTH_SHORT).show();
        }
    }

    private void goToMainActivity() {
        Intent intent = new Intent(AuthActivity.this, MainActivity.class);
        startActivity(intent);
        finish(); // Закрываем AuthActivity, чтобы нельзя было вернуться назад
    }

    private void togglePasswordVisibility(EditText editText) {
        int inputType = editText.getInputType();
        boolean isPassword = (inputType == (InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_VARIATION_PASSWORD));

        if (isPassword) {
            // Показать
            editText.setInputType(InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_VARIATION_VISIBLE_PASSWORD);
            editText.setCompoundDrawablesWithIntrinsicBounds(0, 0, R.drawable.ic_eye_off, 0);
        } else {
            // Скрыть
            editText.setInputType(InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_VARIATION_PASSWORD);
            editText.setCompoundDrawablesWithIntrinsicBounds(0, 0, R.drawable.ic_eye, 0);
        }
        editText.setSelection(editText.getText().length());
    }
}