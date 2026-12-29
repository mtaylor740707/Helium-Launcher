package com.wkt21.helium;

import android.app.Activity;
import android.content.ComponentName;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.content.pm.ResolveInfo;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.widget.AdapterView;
import android.widget.BaseAdapter;
import android.widget.EditText;
import android.widget.GridView;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;

public class MainActivity extends Activity {
    private final List<ResolveInfo> apps = new ArrayList<ResolveInfo>();
    private final List<ResolveInfo> visibleApps = new ArrayList<ResolveInfo>();
    private PackageManager packageManager;
    private AppAdapter adapter;
    private EditText searchField;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        packageManager = getPackageManager();

        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setPadding(dp(16), dp(16), dp(16), dp(8));
        root.setBackgroundColor(0xFF0A0E14);

        TextView title = new TextView(this);
        title.setText("Helium");
        title.setTextColor(0xFFE6F1FF);
        title.setTextSize(24);
        title.setPadding(dp(4), dp(8), dp(4), dp(12));
        root.addView(title);

        searchField = new EditText(this);
        searchField.setSingleLine(true);
        searchField.setHint("Search apps");
        searchField.setTextColor(0xFFE6F1FF);
        searchField.setHintTextColor(0xFF8290A3);
        searchField.setPadding(dp(12), dp(8), dp(12), dp(8));
        searchField.setBackgroundColor(0xFF18212E);
        root.addView(searchField, new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, dp(48)));

        GridView grid = new GridView(this);
        grid.setNumColumns(GridView.AUTO_FIT);
        grid.setColumnWidth(dp(80));
        grid.setStretchMode(GridView.STRETCH_COLUMN_WIDTH);
        grid.setGravity(Gravity.CENTER);
        grid.setVerticalSpacing(dp(16));
        grid.setHorizontalSpacing(dp(8));
        grid.setPadding(0, dp(16), 0, 0);
        adapter = new AppAdapter();
        grid.setAdapter(adapter);
        grid.setOnItemClickListener(new AdapterView.OnItemClickListener() {
            @Override
            public void onItemClick(AdapterView<?> parent, View view, int position, long id) {
                ResolveInfo app = visibleApps.get(position);
                Intent launch = new Intent(Intent.ACTION_MAIN);
                launch.addCategory(Intent.CATEGORY_LAUNCHER);
                launch.setComponent(new ComponentName(
                        app.activityInfo.packageName, app.activityInfo.name));
                try {
                    startActivity(launch);
                } catch (android.content.ActivityNotFoundException e) {
                    Toast.makeText(MainActivity.this, "App is no longer available",
                            Toast.LENGTH_SHORT).show();
                    loadApps();
                }
            }
        });
        root.addView(grid, new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, 0, 1));

        searchField.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) { }

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                filterApps(s.toString());
            }

            @Override
            public void afterTextChanged(Editable s) { }
        });

        setContentView(root);
    }

    @Override
    protected void onResume() {
        super.onResume();
        if (adapter != null) {
            loadApps();
        }
    }

    private void loadApps() {
        Intent query = new Intent(Intent.ACTION_MAIN);
        query.addCategory(Intent.CATEGORY_LAUNCHER);
        apps.clear();
        apps.addAll(packageManager.queryIntentActivities(query, 0));
        Collections.sort(apps, new Comparator<ResolveInfo>() {
            @Override
            public int compare(ResolveInfo left, ResolveInfo right) {
                return left.loadLabel(packageManager).toString().compareToIgnoreCase(
                        right.loadLabel(packageManager).toString());
            }
        });
        filterApps(searchField.getText().toString());
    }

    private void filterApps(String query) {
        String normalizedQuery = query.trim().toLowerCase(Locale.ROOT);
        visibleApps.clear();
        for (ResolveInfo app : apps) {
            String label = app.loadLabel(packageManager).toString().toLowerCase(Locale.ROOT);
            if (label.contains(normalizedQuery)) {
                visibleApps.add(app);
            }
        }
        if (adapter != null) {
            adapter.notifyDataSetChanged();
        }
    }

    private int dp(int value) {
        return (int) (value * getResources().getDisplayMetrics().density + 0.5f);
    }

    private class AppAdapter extends BaseAdapter {
        @Override
        public int getCount() {
            return visibleApps.size();
        }

        @Override
        public Object getItem(int position) {
            return visibleApps.get(position);
        }

        @Override
        public long getItemId(int position) {
            return position;
        }

        @Override
        public View getView(int position, View convertView, ViewGroup parent) {
            LinearLayout cell = new LinearLayout(MainActivity.this);
            cell.setOrientation(LinearLayout.VERTICAL);
            cell.setGravity(Gravity.CENTER);
            cell.setPadding(dp(4), dp(4), dp(4), dp(4));

            ResolveInfo app = visibleApps.get(position);
            ImageView icon = new ImageView(MainActivity.this);
            icon.setImageDrawable(app.loadIcon(packageManager));
            cell.addView(icon, new LinearLayout.LayoutParams(dp(48), dp(48)));

            TextView label = new TextView(MainActivity.this);
            label.setText(app.loadLabel(packageManager));
            label.setTextColor(0xFFE6F1FF);
            label.setGravity(Gravity.CENTER);
            label.setTextSize(12);
            label.setMaxLines(2);
            label.setPadding(0, dp(4), 0, 0);
            cell.addView(label, new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));
            return cell;
        }
    }
}
