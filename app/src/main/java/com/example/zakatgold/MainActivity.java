package com.example.zakatgold; // Replace with your actual package name

import android.content.Intent;
import android.graphics.Color;
import android.os.Bundle;
import android.view.Menu;
import android.view.MenuItem;
import android.widget.Button;
import android.widget.EditText;
import android.widget.RadioButton;
import android.widget.RadioGroup;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import java.util.Locale;

public class MainActivity extends AppCompatActivity {

    private EditText etWeight, etValue;
    private RadioGroup rgType;
    private RadioButton rbKeep, rbWear;
    private TextView tvTotalValue, tvZakatPayable, tvTotalZakat, tvNotice;

    // Replace with your actual GitHub repository URL
    private static final String APP_URL = "https://github.com/yourusername/ZakatGold";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        if (getSupportActionBar() != null) {
            getSupportActionBar().setTitle("ZakatGold");
        }

        etWeight = findViewById(R.id.etWeight);
        etValue = findViewById(R.id.etValue);
        rgType = findViewById(R.id.rgType);
        rbKeep = findViewById(R.id.rbKeep);
        rbWear = findViewById(R.id.rbWear);
        Button btnCalculate = findViewById(R.id.btnCalculate);
        Button btnReset = findViewById(R.id.btnReset);
        tvTotalValue = findViewById(R.id.tvTotalValue);
        tvZakatPayable = findViewById(R.id.tvZakatPayable);
        tvTotalZakat = findViewById(R.id.tvTotalZakat);
        tvNotice = findViewById(R.id.tvNotice);

        updateRadioColors();
        rgType.setOnCheckedChangeListener((group, checkedId) -> updateRadioColors());

        btnCalculate.setOnClickListener(v -> calculateZakat());
        btnReset.setOnClickListener(v -> resetFields());
    }

    private void updateRadioColors() {
        int activeTextColor = Color.parseColor("#08241C");
        int inactiveTextColor = Color.parseColor("#E5C158");
        rbKeep.setTextColor(rbKeep.isChecked() ? activeTextColor : inactiveTextColor);
        rbWear.setTextColor(rbWear.isChecked() ? activeTextColor : inactiveTextColor);
    }

    private void calculateZakat() {
        String weightStr = etWeight.getText().toString().trim();
        String valueStr = etValue.getText().toString().trim();

        if (weightStr.isEmpty()) {
            etWeight.setError("Please enter the gold weight in grams");
            etWeight.requestFocus();
            return;
        }
        if (valueStr.isEmpty()) {
            etValue.setError("Please enter the current gold value per gram");
            etValue.requestFocus();
            return;
        }

        double weight, value;
        try {
            weight = Double.parseDouble(weightStr);
            value = Double.parseDouble(valueStr);
        } catch (NumberFormatException e) {
            Toast.makeText(this, "Please enter valid numeric values.", Toast.LENGTH_SHORT).show();
            return;
        }

        if (weight <= 0 || value <= 0) {
            Toast.makeText(this, "Weight and gold value must be greater than 0.", Toast.LENGTH_SHORT).show();
            return;
        }

        double uruf = rbKeep.isChecked() ? 85.0 : 200.0;
        double totalGoldValue = weight * value;
        double payableWeight = Math.max(0.0, weight - uruf);
        double zakatPayableValue = payableWeight * value;
        double totalZakat = zakatPayableValue * 0.025;

        tvTotalValue.setText(String.format(Locale.US, "RM %.2f", totalGoldValue));
        tvZakatPayable.setText(String.format(Locale.US, "RM %.2f", zakatPayableValue));
        tvTotalZakat.setText(String.format(Locale.US, "RM %.2f", totalZakat));

        if (payableWeight == 0.0) {
            tvNotice.setText(String.format(Locale.US,
                    "Notice: Your gold weight does not exceed the %.0fg uruf threshold. No zakat is payable.", uruf));
        } else {
            tvNotice.setText(String.format(Locale.US,
                    "Notice: Your gold exceeds the %.0fg uruf by %.2fg. Zakat is payable at 2.5%%.", uruf, payableWeight));
        }
    }

    private void resetFields() {
        etWeight.setText("");
        etValue.setText("");
        etWeight.setError(null);
        etValue.setError(null);
        rbKeep.setChecked(true);
        updateRadioColors();
        tvTotalValue.setText("RM 0.00");
        tvZakatPayable.setText("RM 0.00");
        tvTotalZakat.setText("RM 0.00");
        tvNotice.setText("Enter your values above and tap Calculate Zakat.");
        Toast.makeText(this, "All fields have been reset.", Toast.LENGTH_SHORT).show();
    }

    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
        getMenuInflater().inflate(R.menu.menu_main, menu);
        return true;
    }

    @Override
    public boolean onOptionsItemSelected(MenuItem item) {
        int id = item.getItemId();
        if (id == R.id.action_share) {
            Intent shareIntent = new Intent(Intent.ACTION_SEND);
            shareIntent.setType("text/plain");
            shareIntent.putExtra(Intent.EXTRA_SUBJECT, "ZakatGold App");
            shareIntent.putExtra(Intent.EXTRA_TEXT, "Check out my ZakatGold calculator app here: " + APP_URL);
            startActivity(Intent.createChooser(shareIntent, "Share ZakatGold via"));
            return true;
        } else if (id == R.id.action_about) {
            startActivity(new Intent(this, AboutActivity.class));
            return true;
        }
        return super.onOptionsItemSelected(item);
    }
}