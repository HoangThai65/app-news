package com.example.newsapp.ui.notifications;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;

import com.example.newsapp.ui.notifications.ReadHistoryAdapter;
import com.example.newsapp.ReadHistoryItem;
import com.example.newsapp.databinding.FragmentNotificationsBinding;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.database.*;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class NotificationsFragment extends Fragment {

    private FragmentNotificationsBinding binding;
    private ReadHistoryAdapter adapter;
    private List<ReadHistoryItem> historyList = new ArrayList<>();
    private DatabaseReference historyRef;

    @Override
    public View onCreateView(@NonNull LayoutInflater inflater,
                             ViewGroup container, Bundle savedInstanceState) {
        binding = FragmentNotificationsBinding.inflate(inflater, container, false);

        // Khởi tạo RecyclerView
        binding.recyclerViewHistory.setLayoutManager(new LinearLayoutManager(getContext()));
        adapter = new ReadHistoryAdapter(new ArrayList<>(), getContext());
        binding.recyclerViewHistory.setAdapter(adapter);

        // Firebase
        String uid = FirebaseAuth.getInstance().getUid();
        if (uid != null) {
            historyRef = FirebaseDatabase.getInstance().getReference("users")
                    .child(uid)
                    .child("readHistory");

            // Chỉ dùng 1 listener duy nhất
            historyRef.addValueEventListener(new ValueEventListener() {
                @Override
                public void onDataChange(@NonNull DataSnapshot snapshot) {
                    List<ReadHistoryItem> tempList = new ArrayList<>();
                    for (DataSnapshot child : snapshot.getChildren()) {
                        ReadHistoryItem item = child.getValue(ReadHistoryItem.class);
                        if (item != null) {
                            tempList.add(item);
                        }
                    }

                    // Sắp xếp giảm dần theo thời gian đọc
                    tempList.sort((a, b) -> Long.compare(b.readAt, a.readAt));

                    // Cập nhật dữ liệu vào adapter
                    adapter.setData(tempList);
                    adapter.notifyDataSetChanged();
                }

                @Override
                public void onCancelled(@NonNull DatabaseError error) {
                    // Xử lý lỗi nếu cần
                }
            });
        }

        return binding.getRoot();
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }
}
