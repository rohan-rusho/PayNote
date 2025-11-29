package com.crificheyes.icrgfueahe;

import android.app.DatePickerDialog;
import android.os.Bundle;
import androidx.appcompat.app.AppCompatActivity;
import androidx.cardview.widget.CardView;
import androidx.appcompat.widget.AppCompatButton;
import android.view.View;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;
import android.content.ClipboardManager;
import android.content.ClipData;
import android.content.Context;
import android.content.Intent;

import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Date;
import java.util.Locale;

public class MainActivity extends AppCompatActivity {

    private EditText editTextBillName, editTextBillDate;
    private AppCompatButton btnCheck, btnCopy, btnShare, btnReset;
    private CardView resultCard;
    private TextView textPayNoteResult;
    private String resultText = "";

    private Calendar selectedDate = Calendar.getInstance();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        editTextBillName = findViewById(R.id.editTextBillName);
        editTextBillDate = findViewById(R.id.editTextBillDate);
        btnCheck = findViewById(R.id.btnCheckCountdown);
        btnCopy = findViewById(R.id.btnCopyPayNote);
        btnShare = findViewById(R.id.btnSharePayNote);
        btnReset = findViewById(R.id.btnResetPayNote);
        resultCard = findViewById(R.id.resultCardPayNote);
        textPayNoteResult = findViewById(R.id.textPayNoteResult);

        resultCard.setVisibility(View.VISIBLE);
        textPayNoteResult.setText("Countdown will appear here.");
        btnCopy.setVisibility(View.GONE);
        btnShare.setVisibility(View.GONE);

        final SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd", Locale.US);

        editTextBillDate.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                int y = selectedDate.get(Calendar.YEAR);
                int m = selectedDate.get(Calendar.MONTH);
                int d = selectedDate.get(Calendar.DAY_OF_MONTH);
                DatePickerDialog dialog = new DatePickerDialog(MainActivity.this, (dpView, year, month, day) -> {
                    selectedDate.set(year, month, day);
                    editTextBillDate.setText(sdf.format(selectedDate.getTime()));
                }, y, m, d);
                dialog.show();
            }
        });

        btnCheck.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                showCountdown();
            }
        });

        btnCopy.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                copyResult();
            }
        });

        btnShare.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                shareResult();
            }
        });

        btnReset.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                resetFields();
            }
        });
    }

    private void showCountdown() {
        String billName = editTextBillName.getText().toString().trim();
        String billDate = editTextBillDate.getText().toString().trim();

        if (billName.isEmpty() || billDate.isEmpty()) {
            Toast.makeText(this, "Enter both bill name and due date.", Toast.LENGTH_SHORT).show();
            return;
        }

        try {
            SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd", Locale.US);
            Date due = sdf.parse(billDate);
            Calendar today = Calendar.getInstance();
            today.set(Calendar.HOUR_OF_DAY, 0); today.set(Calendar.MINUTE, 0); today.set(Calendar.SECOND, 0); today.set(Calendar.MILLISECOND, 0);
            Calendar dueDay = Calendar.getInstance();
            dueDay.setTime(due);
            dueDay.set(Calendar.HOUR_OF_DAY, 0); dueDay.set(Calendar.MINUTE, 0); dueDay.set(Calendar.SECOND, 0); dueDay.set(Calendar.MILLISECOND, 0);

            long diffMillis = dueDay.getTimeInMillis() - today.getTimeInMillis();
            long daysLeft = diffMillis / (24 * 60 * 60 * 1000);

            if (daysLeft > 0) {
                resultText = billName + "\nDue in: " + daysLeft + " day" + (daysLeft == 1 ? "" : "s");
            } else if (daysLeft == 0) {
                resultText = billName + "\nDue today!";
            } else {
                resultText = billName + "\nOverdue by: " + Math.abs(daysLeft) + " day" + (Math.abs(daysLeft) == 1 ? "" : "s");
            }
            textPayNoteResult.setText(resultText);
            btnCopy.setVisibility(View.VISIBLE);
            btnShare.setVisibility(View.VISIBLE);

            editTextBillName.setText("");
            editTextBillDate.setText("");
        } catch (Exception e) {
            Toast.makeText(this, "Enter date as YYYY-MM-DD.", Toast.LENGTH_SHORT).show();
        }
    }

    private void copyResult() {
        if (resultText.isEmpty()) return;
        ClipboardManager clipboard = (ClipboardManager) getSystemService(Context.CLIPBOARD_SERVICE);
        ClipData clip = ClipData.newPlainText("PayNote Result", resultText);
        clipboard.setPrimaryClip(clip);
        Toast.makeText(this, "Copied!", Toast.LENGTH_SHORT).show();
    }

    private void shareResult() {
        if (resultText.isEmpty()) return;
        Intent shareIntent = new Intent(Intent.ACTION_SEND);
        shareIntent.setType("text/plain");
        shareIntent.putExtra(Intent.EXTRA_TEXT, resultText);
        startActivity(Intent.createChooser(shareIntent, "Share Result"));
    }

    private void resetFields() {
        editTextBillName.setText("");
        editTextBillDate.setText("");
        resultText = "";
        textPayNoteResult.setText("Countdown will appear here.");
        btnCopy.setVisibility(View.GONE);
        btnShare.setVisibility(View.GONE);
    }
}