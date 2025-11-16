package com.example.zakatgoldcalculator;

import android.content.Intent;
import android.os.Bundle;
import android.view.Menu;
import android.view.MenuInflater;
import android.view.MenuItem;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.RadioButton;
import android.widget.RadioGroup;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

public class MainActivity extends AppCompatActivity {

    TextView tvtotalzakat, tvzakatpayable, tvtotalvalue;
    EditText etweight, etvalue;
    Button btncalculate, btnreset;
    RadioButton rbkeep, rbwear;
    RadioGroup rgGoldType;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_main);

        // Toolbar setup
        Toolbar myToolbar = findViewById(R.id.my_Toolbar);
        setSupportActionBar(myToolbar);

        // Initialize views
        etweight = findViewById(R.id.etweight);
        etvalue = findViewById(R.id.etvalue);
        rbkeep = findViewById(R.id.rbkeep);
        rbwear = findViewById(R.id.rbwear);
        tvtotalvalue = findViewById(R.id.tvtotalvalue);
        tvzakatpayable = findViewById(R.id.tvzakatpayable);
        tvtotalzakat = findViewById(R.id.tvtotalzakat);
        btncalculate = findViewById(R.id.btncalculate);
        btnreset = findViewById(R.id.btnreset);
        rgGoldType = findViewById(R.id.rgGoldType);

        // Calculate button listener
        btncalculate.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                calculateZakat();
            }
        });

        // Reset button listener
        btnreset.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                etweight.setText("");
                etvalue.setText("");
                rbkeep.setChecked(false);
                rbwear.setChecked(false);
                tvtotalvalue.setText("Total Gold Value: RM 0.00");
                tvzakatpayable.setText("Zakat Payable Value: RM 0.00");
                tvtotalzakat.setText("Total Zakat (2.5%): RM 0.00");
            }
        });

        // Handle system window insets
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });
    }

    // Inflate menu
    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
        MenuInflater inflater = getMenuInflater();
        inflater.inflate(R.menu.menu, menu);
        return true;
    }

    // Handle menu item clicks
    @Override
    public boolean onOptionsItemSelected(MenuItem item) {
        int id = item.getItemId();

        if (id == R.id.about) {
            Intent intent = new Intent(this, AboutActivity.class);
            startActivity(intent);
            return true;

        } else if (id == R.id.item_share) {
            Intent shareIntent = new Intent(Intent.ACTION_SEND);
            shareIntent.setType("text/plain");
            shareIntent.putExtra(Intent.EXTRA_TEXT, "Please use my application - https://t.co/app");
            startActivity(Intent.createChooser(shareIntent, null));
            return true;

        } else if (id == R.id.settings) {
            Toast.makeText(this, "Settings clicked", Toast.LENGTH_SHORT).show();
            return true;
        }

        return super.onOptionsItemSelected(item);
    }

    // Zakat calculation logic
    private void calculateZakat() {
        String weightStr = etweight.getText().toString().trim();
        String valueStr = etvalue.getText().toString().trim();

        if (weightStr.isEmpty() || valueStr.isEmpty()) {
            Toast.makeText(this, "Please fill all fields!", Toast.LENGTH_SHORT).show();
            return;
        }

        double weight, valuePerGram;
        try {
            weight = Double.parseDouble(weightStr);
            valuePerGram = Double.parseDouble(valueStr);
        } catch (NumberFormatException e) {
            Toast.makeText(this, "Please enter valid numbers!", Toast.LENGTH_SHORT).show();
            return;
        }

        double X; // Nisab threshold
        if (rbkeep.isChecked()) {
            X = 85.0;
        } else if (rbwear.isChecked()) {
            X = 200.0;
        } else {
            Toast.makeText(this, "Please select gold type (Keep or Wear)", Toast.LENGTH_SHORT).show();
            return;
        }

        double totalValue = weight * valuePerGram;
        double uruf = weight - X;
        if (uruf < 0) uruf = 0;
        double zakatPayableValue = uruf * valuePerGram;
        double totalZakat = zakatPayableValue * 0.025;

        tvtotalvalue.setText("Total Gold Value: RM " + String.format("%.2f", totalValue));
        tvzakatpayable.setText("Zakat Payable Value: RM " + String.format("%.2f", zakatPayableValue));
        tvtotalzakat.setText("Total Zakat (2.5%): RM " + String.format("%.2f", totalZakat));
    }
}
