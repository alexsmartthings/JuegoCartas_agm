package com.dedigo.pmdm06_juego;

import androidx.activity.result.ActivityResult;
import androidx.activity.result.ActivityResultCallback;
import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.appcompat.app.AppCompatActivity;
import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;

public class MainActivity extends AppCompatActivity {

    Button btJugar;
    TextView txtRecord;
    Toast toast;
    int record = 0;
    ActivityResultLauncher<Intent> activityResultLauncher = registerForActivityResult(
            new ActivityResultContracts.StartActivityForResult(),
            new ActivityResultCallback<ActivityResult>() {
                @Override
                public void onActivityResult(ActivityResult activityResult) {
                    int result = activityResult.getResultCode();
                    Intent data = activityResult.getData();
                    if (result == RESULT_OK) {
                        if (data != null) {
                            record = data.getIntExtra("record", 0);
                            txtRecord.setText("" + record);
                        }
                    }
                }
            }
    );

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        txtRecord = findViewById(R.id.txtRecord);
        txtRecord.setText("" + record);
        btJugar = findViewById(R.id.btnJugar);

        btJugar.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                toast = Toast.makeText(getApplicationContext(), "A jugar!", Toast.LENGTH_SHORT);
                toast.show();  //Muestra el mensaje
                jugar();
            }
        });
    }

    public void jugar() {
        Intent gameActivity = new Intent(this, GameActivity.class);
        gameActivity.putExtra("record", record);
        activityResultLauncher.launch(gameActivity);
    }
}