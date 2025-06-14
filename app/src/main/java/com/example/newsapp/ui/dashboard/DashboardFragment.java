package com.example.newsapp.ui.dashboard;

import android.content.Intent;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import com.example.newsapp.SavedArticle;
import androidx.annotation.NonNull;
import androidx.fragment.app.Fragment;

import com.example.newsapp.databinding.FragmentDashboardBinding;

public class DashboardFragment extends Fragment {

    private FragmentDashboardBinding binding;

    @Override
    public View onCreateView(@NonNull LayoutInflater inflater,
                             ViewGroup container, Bundle savedInstanceState) {
        binding = FragmentDashboardBinding.inflate(inflater, container, false);
        View root = binding.getRoot();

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

        return root;
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }
}
