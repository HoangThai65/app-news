package com.example.newsapp.ui.home;

import android.os.AsyncTask;
import android.os.Bundle;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.content.Intent;
import android.widget.Toast;

import com.example.newsapp.DetailActivity;
import com.example.newsapp.R;
import org.xmlpull.v1.XmlPullParser;
import org.xmlpull.v1.XmlPullParserFactory;
import java.io.InputStream;
import java.net.HttpURLConnection;
import java.net.URL;
import java.util.ArrayList;

public class HomeFragment extends Fragment implements RssListAdapter.OnItemClickListener {

    private RecyclerView recyclerView;
    private RssListAdapter adapter;
    private final String RSS_URL = "https://vnexpress.net/rss/giai-tri.rss";

    public View onCreateView(LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {
        View root = inflater.inflate(R.layout.fragment_home, container, false);
        recyclerView = root.findViewById(R.id.recyclerView);
        recyclerView.setLayoutManager(new LinearLayoutManager(getContext()));
        new FetchFeedTask().execute(RSS_URL);
        return root;
    }

    @Override
    public void onItemClick(RssItem item) {
        Intent intent = new Intent(getContext(),  DetailActivity.class);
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
                String title = null, link = null, imageUrl = null;

                int eventType = parser.getEventType();
                while (eventType != XmlPullParser.END_DOCUMENT) {
                    String tagName = parser.getName();
                    if (eventType == XmlPullParser.START_TAG) {
                        if (tagName.equalsIgnoreCase("item")) insideItem = true;
                        else if (insideItem) {
                            if (tagName.equalsIgnoreCase("title")) title = parser.nextText();
                            else if (tagName.equalsIgnoreCase("link")) link = parser.nextText();
                            else if (tagName.equalsIgnoreCase("description")) {
                                String desc = parser.nextText();
                                int imgStart = desc.indexOf("src=\"");
                                if (imgStart != -1) {
                                    imgStart += 5;
                                    int imgEnd = desc.indexOf("\"", imgStart);
                                    imageUrl = desc.substring(imgStart, imgEnd);
                                }
                            }
                        }
                    } else if (eventType == XmlPullParser.END_TAG && tagName.equalsIgnoreCase("item")) {
                        items.add(new RssItem(title, link, imageUrl));
                        insideItem = false;
                    }
                    eventType = parser.next();
                }
            } catch (Exception e) {
                e.printStackTrace();
            }
            return items;
        }
        //aa
        @Override
        protected void onPostExecute(ArrayList<RssItem> items) {
            if (items.isEmpty()) {
                Toast.makeText(getContext(), "Không tải được dữ liệu", Toast.LENGTH_SHORT).show();
            } else {
                adapter = new RssListAdapter(items, HomeFragment.this);
                recyclerView.setAdapter(adapter);
            }
        }
    }
}