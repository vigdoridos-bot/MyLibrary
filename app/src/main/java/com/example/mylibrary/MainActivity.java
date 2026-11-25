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
    EditText etBook, etAuthor, etPages,etRead;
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
        EditText pagesRead = findViewById(R.id.etRead);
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
                                if (!doc.exists()) {
                                    tvStatus.setText("עוד אין ספר שמור");
                                     return;
                                }
                                book.setText(doc.getString("title"));
                                author.setText(doc.getString("author"));


                                Long pages = doc.getLong("pages");
                                Long readLong = doc.getLong("pagesRead");

                                int total = 0;
                                if (pages != null) {
                                    total = pages.intValue();
                                }

                                int read = 0;
                                if (readLong != null) {
                                    read = readLong.intValue();
                                }

                                page.setText(String.valueOf(total));
                                pagesRead.setText(String.valueOf(read));

                                int percent = 0;
                                if (total > 0) {
                                    percent = (int) Math.round((read * 100.0) / total);
                                }

                                tvStatus.setText("קראת " + read + " מתוך " + total + " עמודים (" + percent + "%)");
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
                String etPage = page.getText().toString();
                String etRead = pagesRead.getText().toString();
                String etBook = book.getText().toString();
                String etAuthor = author.getText().toString();
                boolean flag =true;
                if(!etRead.isEmpty() && !etPage.isEmpty()){

                    int pageNum=Integer.parseInt(etPage);
                    int readNum=Integer.parseInt(etRead);
                    if(readNum < 0 || readNum > pageNum){
                        flag =false;
                        pagesRead.setError("מספר העמודים שקראת חייב להיות בין 1 ל-" + (pageNum));
                        pagesRead.requestFocus();
                    }
                }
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
                if (!etPage.isEmpty() && !etBook.isEmpty() && !etAuthor.isEmpty()&& flag) {
                    Map<String, Object> book = new HashMap<>();
                    book.put("title", etBook);
                    book.put("author", etAuthor);
                    book.put("pages", Integer.parseInt(etPage));
                    book.put("pagesRead", Integer.parseInt(etRead));

                    tvStatus.setText("שומר...");

                    db.collection("books").document("current").set(book)
                            .addOnSuccessListener(new OnSuccessListener<Void>() {
                                @Override
                                public void onSuccess(Void unused) {
                                    int pageNum = Integer.parseInt(etPage);
                                    int readNum = 0;
                                    if (!etRead.isEmpty()) {
                                        readNum = Integer.parseInt(etRead);
                                    }

                                    int percent = 0;
                                    if (pageNum > 0) {
                                        percent = (int) Math.round((readNum * 100.0) / pageNum);
                                    }

                                    tvStatus.setText("קראת " + readNum + " מתוך " + pageNum + " עמודים (" + percent + "%)");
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