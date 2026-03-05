package com.example.restworks.ui.adapter;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.cardview.widget.CardView;
import androidx.recyclerview.widget.RecyclerView;
import com.example.restworks.R;
import com.example.restworks.data.entity.User;
import java.util.ArrayList;
import java.util.List;

public class UserAdapter extends RecyclerView.Adapter<UserAdapter.UserViewHolder> {

    private List<User> users = new ArrayList<>();
    private OnUserClickListener listener;

    public interface OnUserClickListener {
        void onUserClick(User user);
        void onUserLongClick(User user);
    }

    public UserAdapter(OnUserClickListener listener) {
        this.listener = listener;
    }

    @NonNull
    @Override
    public UserViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View itemView = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_user, parent, false);
        return new UserViewHolder(itemView);
    }

    @Override
    public void onBindViewHolder(@NonNull UserViewHolder holder, int position) {
        User currentUser = users.get(position);
        holder.bind(currentUser);
    }

    @Override
    public int getItemCount() {
        return users.size();
    }

    public void submitList(List<User> newList) {
        this.users = newList != null ? newList : new ArrayList<>();
        notifyDataSetChanged();
    }

    class UserViewHolder extends RecyclerView.ViewHolder {
        private CardView cardUser;
        private TextView tvUserName;
        private TextView tvUserLogin;
        private TextView tvUserRole;

        public UserViewHolder(@NonNull View itemView) {
            super(itemView);
            cardUser = itemView.findViewById(R.id.card_user);
            tvUserName = itemView.findViewById(R.id.tv_user_name);
            tvUserLogin = itemView.findViewById(R.id.tv_user_login);
            tvUserRole = itemView.findViewById(R.id.tv_user_role);

            itemView.setOnClickListener(v -> {
                int position = getAdapterPosition();
                if (position != RecyclerView.NO_POSITION && listener != null) {
                    listener.onUserClick(users.get(position));
                }
            });

            itemView.setOnLongClickListener(v -> {
                int position = getAdapterPosition();
                if (position != RecyclerView.NO_POSITION && listener != null) {
                    listener.onUserLongClick(users.get(position));
                    return true;
                }
                return false;
            });
        }

        public void bind(User user) {
            tvUserName.setText(user.getFullName());
            tvUserLogin.setText("Логин: " + user.getUsername());

            String roleText = user.getRole().equals("admin") ? "Администратор" : "Официант";
            tvUserRole.setText(roleText);

            // Устанавливаем цвет в зависимости от роли
            if (user.getRole().equals("admin")) {
                tvUserRole.setTextColor(itemView.getContext().getColor(android.R.color.holo_purple));
            } else {
                tvUserRole.setTextColor(itemView.getContext().getColor(android.R.color.holo_green_dark));
            }
        }
    }
}