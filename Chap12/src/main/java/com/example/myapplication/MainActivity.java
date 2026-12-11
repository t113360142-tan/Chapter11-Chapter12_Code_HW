package com.example.myapplication;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;

import android.os.Bundle;
import android.util.Log;

import com.google.gson.Gson;

import java.io.IOException;

import okhttp3.Call;
import okhttp3.Callback;
import okhttp3.OkHttpClient;
import okhttp3.Request;
import okhttp3.Response;

public class MainActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        // 2. 定義 Button 的點擊事件
        findViewById(R.id.btn_search).setOnClickListener(v -> {
            // 3. 定義目標請求的 URL（已修正 lab12 中間的空白）
            String URL = "https://tools-api.italkutalk.com/java/lab12";

            // 4. 建立 Request 的請求物件，並設定 URL
            Request request = new Request.Builder().url(URL).build();

            // 5. 建立 OkHttpClient 物件
            OkHttpClient okHttpClient = UnSafeOkHttpClient.getUnsafeOkHttpClient();

            // 6. 透過 okHttpClient 的變數，使用 newCall() 發送請求，再透過 enqueue() 接收回傳
            okHttpClient.newCall(request).enqueue(new Callback() {
                @Override
                public void onFailure(@NonNull Call call, @NonNull IOException e) {
                    Log.e("查詢失敗", e.getMessage() != null ? e.getMessage() : "連線錯誤");
                }

                // 7. 當發送成功後，要執行的方法
                @Override
                public void onResponse(@NonNull Call call, @NonNull Response response) throws IOException {
                    // 判斷回傳的 HTTP 狀態碼是否為 200，以及回傳是否有值
                    if (response.code() == 200) {
                        if (response.body() == null) return;

                        // 使用 Gson 轉換伺服器回傳的 Response 資料
                        Data data = new Gson().fromJson(response.body().string(), Data.class);

                        // 建立 String Array 來儲存任何伺服器響應的資料
                        final String[] items = new String[data.result.results.length];

                        // 使用迴圈將資料填入 String Array 中
                        for (int i = 0; i < items.length; i++) {
                            items[i] = "\n列車即將進入:" + data.result.results[i].Station +
                                    "\n列車行駛目的地:" + data.result.results[i].Destination;
                        }

                        // 由於 API 請求屬於耗時任務，所以 OkHttp 請求會發生在背景執行緒
                        // 所以需要透過 runOnUiThread 切換執行緒回【主執行緒】
                        runOnUiThread(() -> {
                            new AlertDialog.Builder(MainActivity.this)
                                    .setTitle("台北捷運列車到站站名")
                                    .setItems(items, null)
                                    .show(); // 使用 Dialog 顯示伺服器回傳的資料
                        });
                    } else if (!response.isSuccessful()) {
                        Log.e("伺服器錯誤", response.code() + " " + response.message());
                    }
                }
            });
        });
    }
}