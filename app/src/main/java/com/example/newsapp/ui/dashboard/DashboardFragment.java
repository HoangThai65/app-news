package com.example.newsapp.ui.dashboard;

import android.content.Intent;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Toast;

import com.example.newsapp.LoginActivity;
import com.example.newsapp.SavedArticle;
import androidx.annotation.NonNull;
import androidx.fragment.app.Fragment;

import com.example.newsapp.databinding.FragmentDashboardBinding;
import com.google.firebase.auth.FirebaseAuth;

public class DashboardFragment extends Fragment {

    private FragmentDashboardBinding binding;

    @Override
    public View onCreateView(@NonNull LayoutInflater inflater,
                             ViewGroup container, Bundle savedInstanceState) {
        binding = FragmentDashboardBinding.inflate(inflater, container, false);
        View root = binding.getRoot();
        if (FirebaseAuth.getInstance().getCurrentUser() == null) {
            Intent intent = new Intent(getContext(), LoginActivity.class);
            intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
            startActivity(intent);
        }
        // Xử lý sự kiện click vào CardView "Cập nhật thông tin"
        binding.cardUpdateInfo.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                try {
                    // Khởi chạy UpdateProfileActivity bằng tên đầy đủ (tránh lỗi import)
                    Intent intent = new Intent(getContext(), Class.forName("com.example.newsapp.UpdateProfileActivity"));
                    startActivity(intent);
                } catch (ClassNotFoundException e) {
                    e.printStackTrace();
                }
            }
        });
        binding.cardSavedArticles.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                try {
                    // Khởi chạy UpdateProfileActivity bằng tên đầy đủ (tránh lỗi import)
                    Intent intent = new Intent(getContext(), Class.forName("com.example.newsapp.SavedArticlesActivity"));
                    startActivity(intent);
                } catch (ClassNotFoundException e) {
                    e.printStackTrace();
                }
            }
        });
        //Doc bao offline
        binding.cardOfflineArticles.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                try {
                    // Khởi chạy UpdateProfileActivity bằng tên đầy đủ (tránh lỗi import)
                    Intent intent = new Intent(getContext(), Class.forName("com.example.newsapp.OfflineArticlesActivity"));
                    startActivity(intent);
                } catch (ClassNotFoundException e) {
                    e.printStackTrace();
                }
            }
        });
        // Đổi mật khẩu
        binding.cardChangePassword.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                try {
                    // Khởi chạy màn hình đổi mật khẩu
                    Intent intent = new Intent(getContext(), Class.forName("com.example.newsapp.ChangePasswordActivity"));
                    startActivity(intent);
                } catch (ClassNotFoundException e) {
                    e.printStackTrace();
                }
            }
        });
        binding.cardLogout.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                FirebaseAuth.getInstance().signOut();  // Đăng xuất

                Toast.makeText(getContext(), "Đăng xuất thành công", Toast.LENGTH_SHORT).show();

                Intent intent = new Intent(getContext(), LoginActivity.class);
                intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
                startActivity(intent);
            }
        });
        return root;
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }
}
