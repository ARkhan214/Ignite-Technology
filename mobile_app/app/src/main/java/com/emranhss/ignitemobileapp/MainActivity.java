package com.emranhss.ignitemobileapp;

import android.content.Intent;
import android.graphics.Color;
import android.os.Bundle;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.google.android.material.button.MaterialButton;
import com.google.android.material.textfield.TextInputEditText;

import java.net.InetSocketAddress;
import java.net.Socket;
import java.io.PrintWriter;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class MainActivity extends AppCompatActivity {

    private ExecutorService executorService;
    private TextInputEditText etIp, etPort, etMessage;
    private TextView tvStatus;
    private MaterialButton btnSend, btnRefresh;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        // 1. Global Crash Handler (To prevent the app from closing on unexpected errors)
        Thread.setDefaultUncaughtExceptionHandler(new Thread.UncaughtExceptionHandler() {
            @Override
            public void uncaughtException(@NonNull Thread thread, @NonNull Throwable throwable) {
                // Print error stack trace for debugging
                throwable.printStackTrace();

                // Restart the app automatically
                Intent intent = new Intent(MainActivity.this, MainActivity.class);
                intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
                startActivity(intent);

                // Terminate the current crashed process
                android.os.Process.killProcess(android.os.Process.myPid());
                System.exit(1);
            }
        });

        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        // UI Inset Handling (For Edge-to-Edge support)
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        // Initialization
        etIp = findViewById(R.id.etIp);
        etPort = findViewById(R.id.etPort);
        etMessage = findViewById(R.id.etMessage);
        tvStatus = findViewById(R.id.tvStatus);
        btnSend = findViewById(R.id.btnSend);
        btnRefresh = findViewById(R.id.btnRefresh);

        executorService = Executors.newSingleThreadExecutor();

        btnSend.setOnClickListener(v -> sendData());
        btnRefresh.setOnClickListener(v -> resetFields());
    }

    private void sendData() {
        String ip = etIp.getText() != null ? etIp.getText().toString().trim() : "";
        String portStr = etPort.getText() != null ? etPort.getText().toString().trim() : "";
        String inputMessage = etMessage.getText() != null ? etMessage.getText().toString().trim() : "";

        if (ip.isEmpty() || portStr.isEmpty()) {
            updateStatus("Error: IP & Port required", Color.RED);
            return;
        }

        int port;
        try {
            port = Integer.parseInt(portStr);
        } catch (NumberFormatException e) {
            updateStatus("Error: Invalid Port Number", Color.RED);
            return;
        }

        final String finalMessage = inputMessage.isEmpty() ? "New Client Connected With Server" : inputMessage;

        executorService.execute(() -> {
            try {
                updateStatusOnMainThread("Status: Connecting...", Color.parseColor("#1A237E"));

                Socket socket = new Socket();
                // 7000 milliseconds (7 seconds) timeout set
                socket.connect(new InetSocketAddress(ip, port), 7000);

                PrintWriter out = new PrintWriter(socket.getOutputStream(), true);
                out.println(finalMessage);

                socket.close();

                updateStatusOnMainThread("Status: Data Sent Successfully!", Color.parseColor("#2E7D32"));

            } catch (java.net.SocketTimeoutException e) {
                updateStatusOnMainThread("Status: Timeout! Check IP or Server connection.", Color.RED);
            } catch (java.net.ConnectException e) {
                updateStatusOnMainThread("Status: Connection Refused! Is Server App running?", Color.RED);
            } catch (Exception e) {
                updateStatusOnMainThread("Status: Connection Failed! Check Network, IP Address & Port.", Color.RED);
            }
        });
    }

    private void resetFields() {
        if (etIp != null) etIp.setText("");
        if (etPort != null) etPort.setText("");
        if (etMessage != null) etMessage.setText("");
        updateStatus("Status: Ready", Color.parseColor("#757575"));
        Toast.makeText(this, "Fields cleared", Toast.LENGTH_SHORT).show();
    }

    private void updateStatusOnMainThread(String message, int color) {
        runOnUiThread(() -> {
            // Update only if activity is active to avoid potential crashes
            if (!isFinishing() && !isDestroyed()) {
                updateStatus(message, color);
            }
        });
    }

    private void updateStatus(String message, int color) {
        if (tvStatus != null) {
            tvStatus.setText(message);
            tvStatus.setTextColor(color);
        }
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        if (executorService != null) {
            executorService.shutdown();
        }
    }
}