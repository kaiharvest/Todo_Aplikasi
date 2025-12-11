package com.unimus.apitodo;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import com.google.android.material.appbar.MaterialToolbar;

import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class MainActivity extends AppCompatActivity {

    MaterialToolbar toolbar;
    EditText inputTodo;
    Button btnAdd;
    RecyclerView rvTodo;
    TodoAdapter adapter;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);

        inputTodo = findViewById(R.id.inputTodo);
        btnAdd = findViewById(R.id.btnAdd);
        rvTodo = findViewById(R.id.rvTodo);
        rvTodo.setLayoutManager(new LinearLayoutManager(this));

        loadTodo();
        btnAdd.setOnClickListener(v->addTodo());

    }

    private void addTodo() {
        String title = inputTodo.getText().toString().trim();
        if (title.isEmpty()) {
            Toast.makeText(MainActivity.this, "Judul Todo tidak boleh kosong", Toast.LENGTH_SHORT).show();
            return;
        }

        ApiClient.getService().addTodo(title).enqueue(new Callback<BasicResponse>() {
            @Override
            public void onResponse(Call<BasicResponse> call, Response<BasicResponse> response) {
                if (response.isSuccessful() && response.body() != null && response.body().status) {
                    inputTodo.setText("");
                    Toast.makeText(MainActivity.this, response.body().message, Toast.LENGTH_SHORT).show();
                    loadTodo();
                } else {
                    Toast.makeText(MainActivity.this, "Gagal menambah Todo: " + response.body().message, Toast.LENGTH_SHORT).show();
                }
            }

            @Override
            public void onFailure(Call<BasicResponse> call, Throwable t) {
                Toast.makeText(MainActivity.this, "Error: " + t.getMessage(), Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void loadTodo() {
        ApiClient.getService().getTodo().enqueue(new Callback<TodoResponse>() {
            @Override
            public void onResponse(Call<TodoResponse> call, Response<TodoResponse> r) {
                if (r.isSuccessful() && r.body() != null && r.body().status){
                    adapter = new TodoAdapter(r.body().getData());
                    rvTodo.setAdapter(adapter);
                } else {
                    Toast.makeText(MainActivity.this, "Gagal memuat Todo: " + (r.body() != null ? r.body().status : "Unknown error"), Toast.LENGTH_SHORT).show();
                }
            }

            @Override
            public void onFailure(Call<TodoResponse> call, Throwable t) {
                Toast.makeText(MainActivity.this, "Error: " + t.getMessage(), Toast.LENGTH_SHORT).show();
            }
        });
    }


}