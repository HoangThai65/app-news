package com.example.newsapp.ui.home;

import android.os.AsyncTask;
import android.os.Bundle;

import androidx.appcompat.widget.SearchView;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.content.Intent;
import android.widget.Button;
import android.widget.Toast;

import com.example.newsapp.DetailActivity;
import com.example.newsapp.R;
import org.xmlpull.v1.XmlPullParser;
import org.xmlpull.v1.XmlPullParserFactory;
import java.io.InputStream;
import java.net.HttpURLConnection;
import java.net.URL;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Locale;

public class HomeFragment extends Fragment implements RssListAdapter.OnItemClickListener {
    private RecyclerView recyclerView;
    private RssListAdapter adapter;
    private List<RssItem> allItems = new ArrayList<>();
    private String currentRssUrl = "https://vnexpress.net/rss/giai-tri.rss";

    private Button btn1, btn2, btn3, btn4, btn5, btn6;

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {
        View root = inflater.inflate(R.layout.fragment_home, container, false);

        // RecyclerView setup
        recyclerView = root.findViewById(R.id.recyclerView);
        recyclerView.setLayoutManager(new LinearLayoutManager(getContext()));
        adapter = new RssListAdapter(new ArrayList<>(), this);
        recyclerView.setAdapter(adapter);

        // Buttons
        btn1 = root.findViewById(R.id.btn_1);
        btn2 = root.findViewById(R.id.btn_2);
        btn3 = root.findViewById(R.id.btn_3);
        btn4 = root.findViewById(R.id.btn_4);
        btn5 = root.findViewById(R.id.btn_5);
        btn6 = root.findViewById(R.id.btn_6);

        btn1.setOnClickListener(v -> loadFeed("https://vnexpress.net/rss/tin-noi-bat.rss"));
        btn2.setOnClickListener(v -> loadFeed("https://vnexpress.net/rss/suc-khoe.rss"));
        btn3.setOnClickListener(v -> loadFeed("https://vnexpress.net/rss/kinh-doanh.rss"));
        btn4.setOnClickListener(v -> loadFeed("https://vnexpress.net/rss/cuoi.rss"));
        btn5.setOnClickListener(v -> loadFeed("https://vnexpress.net/rss/thoi-su.rss"));
        btn6.setOnClickListener(v -> loadFeed("https://vnexpress.net/rss/phap-luat.rss"));

        // SearchView setup
        SearchView searchView = root.findViewById(R.id.search_view);
        searchView.setOnQueryTextListener(new SearchView.OnQueryTextListener() {
            @Override
            public boolean onQueryTextSubmit(String query) {
                filter(query);
                return true;
            }

            @Override
            public boolean onQueryTextChange(String newText) {
                filter(newText);
                return true;
            }

            private void filter(String keyword) {
                List<RssItem> filtered = new ArrayList<>();
                if (keyword == null || keyword.trim().isEmpty()) {
                    filtered.addAll(allItems);
                } else {
                    String lower = keyword.toLowerCase(Locale.getDefault());
                    for (RssItem item : allItems) {
                        if (item.getTitle().toLowerCase(Locale.getDefault()).contains(lower)) {
                            filtered.add(item);
                        }
                    }
                }
                adapter.updateItems(filtered);
            }
        });

        // Initial load
        loadFeed(currentRssUrl);

        return root;
    }

    private void loadFeed(String rssUrl) {
        currentRssUrl = rssUrl;
        adapter.updateItems(new ArrayList<>());
        new FetchFeedTask().execute(rssUrl);
    }

    @Override
    public void onItemClick(RssItem item) {
        Intent intent = new Intent(getContext(), DetailActivity.class);
        intent.putExtra("url", item.getLink());
        startActivity(intent);
    }

    private class FetchFeedTask extends AsyncTask<String, Void, ArrayList<RssItem>> {
        @Override
        protected ArrayList<RssItem> doInBackground(String... strings) {
            ArrayList<RssItem> items = new ArrayList<>();
            try {
                URL url = new URL(strings[0]);
                HttpURLConnection connection = (HttpURLConnection) url.openConnection();
                InputStream inputStream = connection.getInputStream();
                XmlPullParserFactory factory = XmlPullParserFactory.newInstance();
                XmlPullParser parser = factory.newPullParser();
                parser.setInput(inputStream, null);

                boolean insideItem = false;
                String title = null, link = null, imageUrl = null, pubDateRaw = null;

                int eventType = parser.getEventType();
                while (eventType != XmlPullParser.END_DOCUMENT) {
                    String tagName = parser.getName();
                    if (eventType == XmlPullParser.START_TAG) {
                        if ("item".equalsIgnoreCase(tagName)) {
                            insideItem = true;
                        } else if (insideItem) {
                            if ("title".equalsIgnoreCase(tagName)) {
                                title = parser.nextText();
                            } else if ("link".equalsIgnoreCase(tagName)) {
                                link = parser.nextText();
                            } else if ("pubDate".equalsIgnoreCase(tagName)) {
                                pubDateRaw = parser.nextText();
                            } else if ("description".equalsIgnoreCase(tagName)) {
                                String desc = parser.nextText();
                                int imgStart = desc.indexOf("src=\"");
                                if (imgStart != -1) {
                                    imgStart += 5;
                                    int imgEnd = desc.indexOf("\"", imgStart);
                                    if (imgEnd > imgStart) {
                                        imageUrl = desc.substring(imgStart, imgEnd);
                                    }
                                }
                            }
                        }
                    } else if (eventType == XmlPullParser.END_TAG && "item".equalsIgnoreCase(tagName)) {
                        if (title != null && link != null) {
                            // Format pubDate
                            String pubDate = pubDateRaw;
                            try {
                                SimpleDateFormat rssFormat = new SimpleDateFormat(
                                        "EEE, dd MMM yyyy HH:mm:ss Z", Locale.ENGLISH);
                                Date date = rssFormat.parse(pubDateRaw);
                                SimpleDateFormat displayFormat = new SimpleDateFormat(
                                        "EEE, dd MMM yyyy", Locale.ENGLISH);
                                pubDate = displayFormat.format(date);
                            } catch (ParseException e) {
                                e.printStackTrace();
                            }
                            items.add(new RssItem(title, link, imageUrl, pubDate));
                        }
                        insideItem = false;
                        title = link = imageUrl = pubDateRaw = null;
                    }
                    eventType = parser.next();
                }
            } catch (Exception e) {
                e.printStackTrace();
            }
            return items;
        }

        @Override
        protected void onPostExecute(ArrayList<RssItem> items) {
            if (items.isEmpty()) {
                Toast.makeText(getContext(), "Không tải được dữ liệu", Toast.LENGTH_SHORT).show();
            } else {
                allItems.clear();
                allItems.addAll(items);
                adapter.updateItems(new ArrayList<>(allItems));
            }
        }
    }
}
