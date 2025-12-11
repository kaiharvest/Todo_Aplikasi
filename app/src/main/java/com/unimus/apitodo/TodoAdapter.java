package com.unimus.apitodo;

import android.annotation.SuppressLint;
import android.app.AlertDialog;
import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast; // Menambahkan import untuk Toast

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import java.util.List;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class TodoAdapter extends RecyclerView.Adapter<TodoAdapter.ViewHolder> {

    List<Todo> list;
    // ImageView btnDelete; // Ini tidak perlu lagi di sini, sudah ada di ViewHolder
    private Context context; // Tambahkan context untuk Toast

    public TodoAdapter(List<Todo> list) {
        this.list = list;
    }

    // Tambahkan setter untuk context jika adapter dibuat tanpa context
    public void setContext(Context context) {
        this.context = context;
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        this.context = parent.getContext(); // Inisialisasi context
        View v = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_todo, parent, false);
        return new ViewHolder(v);
    }


    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, @SuppressLint("RecyclerView") int position) {
        Todo todo = list.get(position);
        holder.title.setText(todo.getTitle());

        holder.btnUpdate.setOnClickListener(v -> {
            AlertDialog.Builder dialog = new AlertDialog.Builder(v.getContext());
            dialog.setTitle("Edit Tugas");

            // Gunakan layout custom untuk dialog agar lebih baik
            final EditText input = new EditText(v.getContext());
            input.setText(todo.getTitle());
            dialog.setView(input);

            dialog.setPositiveButton("Update", (d, w) -> {
                String newTitle = input.getText().toString().trim();
                if (newTitle.isEmpty()) {
                    Toast.makeText(context, "Judul Todo tidak boleh kosong", Toast.LENGTH_SHORT).show();
                    return;
                }

                ApiClient.getService().updateTodo(todo.getId(), newTitle)
                        .enqueue(new Callback<BasicResponse>() {
                            @Override
                            public void onResponse(@NonNull Call<BasicResponse> call, @NonNull Response<BasicResponse> response) {
                                if (response.isSuccessful() && response.body() != null && response.body().status) {
                                    todo.setTitle(newTitle);
                                    notifyItemChanged(position);
                                    Toast.makeText(context, response.body().message, Toast.LENGTH_SHORT).show();
                                } else {
                                    String errorMessage = "Gagal mengupdate Todo";
                                    if (response.body() != null && response.body().message != null) {
                                        errorMessage += ": " + response.body().message;
                                    }
                                    Toast.makeText(context, errorMessage, Toast.LENGTH_SHORT).show();
                                }
                            }

                            @Override
                            public void onFailure(@NonNull Call<BasicResponse> call, @NonNull Throwable t) {
                                Toast.makeText(context, "Error: " + t.getMessage(), Toast.LENGTH_SHORT).show();
                            }
                        });
            });

            dialog.setNegativeButton("Batal", null);
            dialog.show();
        });

        holder.btnDelete.setOnClickListener(v -> {
            new AlertDialog.Builder(context)
                    .setTitle("Hapus Todo")
                    .setMessage("Anda yakin ingin menghapus todo '" + todo.getTitle() + "'?")
                    .setPositiveButton("Ya", (dialog, which) -> {
                        ApiClient.getService().deleteTodo(todo.getId())
                                .enqueue(new Callback<BasicResponse>() {
                                    @Override
                                    public void onResponse(@NonNull Call<BasicResponse> call, @NonNull Response<BasicResponse> response) {
                                        if (response.isSuccessful() && response.body() != null && response.body().status) {
                                            list.remove(position);
                                            notifyItemRemoved(position);
                                            notifyItemRangeChanged(position, list.size());
                                            Toast.makeText(context, response.body().message, Toast.LENGTH_SHORT).show();
                                        } else {
                                            String errorMessage = "Gagal menghapus Todo";
                                            if (response.body() != null && response.body().message != null) {
                                                errorMessage += ": " + response.body().message;
                                            }
                                            Toast.makeText(context, errorMessage, Toast.LENGTH_SHORT).show();
                                        }
                                    }

                                    @Override
                                    public void onFailure(@NonNull Call<BasicResponse> call, @NonNull Throwable t) {
                                        Toast.makeText(context, "Error: " + t.getMessage(), Toast.LENGTH_SHORT).show();
                                    }
                                });
                    })
                    .setNegativeButton("Tidak", null)
                    .show();
        });
    }

    @Override
    public int getItemCount() {
        return list.size();
    }

    public static class ViewHolder extends RecyclerView.ViewHolder {
        TextView title;
        ImageView btnUpdate;
        ImageView btnDelete;

        public ViewHolder(View itemView) {
            super(itemView);
            title = itemView.findViewById(R.id.txtTitle);
            btnUpdate = itemView.findViewById(R.id.btnUpdate);
            btnDelete = itemView.findViewById(R.id.btnDelete);
        }
    }
}
