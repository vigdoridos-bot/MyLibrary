package com.example.mylibrary;

import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;
import java.util.HashMap;
import java.util.Map;
import androidx.activity.EdgeToEdge;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.google.android.gms.tasks.OnFailureListener;
import com.google.android.gms.tasks.OnSuccessListener;
import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.FirebaseFirestore;

public class MainActivity extends AppCompatActivity {
    FirebaseFirestore db;
    EditText etBook, etAuthor, etPages;
    TextView tvStatus;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        db = FirebaseFirestore.getInstance();
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_main);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

       EditText page = findViewById(R.id.etPages);
       EditText book = findViewById(R.id.etBook);
       EditText author = findViewById(R.id.etAuthor);
       Button btnSave = findViewById(R.id.btnSave);
       Button btnLoad = findViewById(R.id.btnLoad);
       TextView tvStatus = findViewById(R.id.tvStatus);
        btnLoad.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                tvStatus.setText("טוען...");

                db.collection("books").document("current").get()
                        .addOnSuccessListener(new OnSuccessListener<DocumentSnapshot>() {
                            @Override
                            public void onSuccess(DocumentSnapshot doc) {
                                book.setText(doc.getString("title"));
                                author.setText(doc.getString("author"));
                                tvStatus.setText("נטען מהענן");
                            }
                        })
                        .addOnFailureListener(new OnFailureListener() {
                            @Override
                            public void onFailure(@NonNull Exception e) {
                                tvStatus.setText("הטעינה נכשלה: " + e.getMessage());
                            }
                        });
            }
         });

        btnSave.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                // קריאת הטקסט מתבצעת ברגע הלחיצה, ולא בהפעלת המסך
                String etPage = page.getText().toString();
                String etBook = book.getText().toString();
                String etAuthor = author.getText().toString();

                if (etPage.isEmpty()) {
                    page.setError("חובה למלא     מספר עמודים");
                    page.requestFocus();

                }
                if (etBook.isEmpty()) {
                    book.setError("חובה למלא את שם הספר");
                    book.requestFocus();

                }
                if (etAuthor.isEmpty()) {
                    author.setError("חובה למלא את שם הסופר");
                    author.requestFocus();

                }
                if (!etPage.isEmpty() && !etBook.isEmpty() && !etAuthor.isEmpty()) {
                    Map<String, Object> book = new HashMap<>();
                    book.put("title", etBook);
                    book.put("author", etAuthor);
                    book.put("pages", Integer.parseInt(etPage));

                    tvStatus.setText("שומר...");

                    db.collection("books").document("current").set(book)
                            .addOnSuccessListener(new OnSuccessListener<Void>() {
                                @Override
                                public void onSuccess(Void unused) {
                                    tvStatus.setText("נשמר בענן");
                                    Toast.makeText(MainActivity.this, "הספר נשמר", Toast.LENGTH_SHORT).show();
                                }
                            })
                            .addOnFailureListener(new OnFailureListener() {
                                @Override
                                public void onFailure(@NonNull Exception e) {
                                    tvStatus.setText("השמירה נכשלה: " + e.getMessage());
                                }
                            });
                }
            }
        });
    }

}