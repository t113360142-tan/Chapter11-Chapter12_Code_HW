package com.example.myapplication;

import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.os.Bundle;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ListView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import java.util.ArrayList;

public class MainActivity extends AppCompatActivity {
    private EditText ed_book, ed_price;
    private Button btn_query, btn_insert, btn_update, btn_delete;

    private ListView listView;
    private ArrayAdapter<String> adapter;
    private ArrayList<String> items = new ArrayList<>();

    // 建立 MyDBHelper 物件
    private SQLiteDatabase dbrw;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        // 連結畫面元件
        ed_book = findViewById(R.id.ed_book);
        ed_price = findViewById(R.id.ed_price);
        btn_query = findViewById(R.id.btn_query);
        btn_insert = findViewById(R.id.btn_insert);
        btn_update = findViewById(R.id.btn_update);
        btn_delete = findViewById(R.id.btn_delete);
        listView = findViewById(R.id.listView);

        // 宣告 Adapter，使用 simple_list_item_1 並連結 listView
        adapter = new ArrayAdapter<>(this, android.R.layout.simple_list_item_1, items);
        listView.setAdapter(adapter);

        // 取得資料庫實體
        dbrw = new MyDBHelper(this).getWritableDatabase();

        // 新增按鈕
        btn_insert.setOnClickListener(view -> {
            // 判斷是否沒有填入書名或價格
            if (ed_book.length() < 1 || ed_price.length() < 1) {
                Toast.makeText(MainActivity.this, "欄位請勿留空", Toast.LENGTH_SHORT).show();
            } else {
                try {
                    // 新增一筆資料進資料庫
                    dbrw.execSQL("INSERT INTO myTable(book, price) values(?,?)",
                            new Object[]{ed_book.getText().toString(), ed_price.getText().toString()});
                    Toast.makeText(MainActivity.this,
                            "新增書名" + ed_book.getText().toString() + " 價格" + ed_price.getText().toString(),
                            Toast.LENGTH_SHORT).show();
                    // 清空輸入框
                    ed_book.setText("");
                    ed_price.setText("");
                } catch (Exception e) {
                    e.printStackTrace();
                    Toast.makeText(MainActivity.this, "新增失敗:" + e.getMessage(), Toast.LENGTH_SHORT).show();
                }
            }
        });

        // 修改按鈕
        btn_update.setOnClickListener(view -> {
            // 判斷是否沒有填入書名或價格
            if (ed_book.length() < 1 || ed_price.length() < 1) {
                Toast.makeText(MainActivity.this, "欄位請勿留空", Toast.LENGTH_SHORT).show();
            } else {
                try {
                    // 更新 book 欄位為輸入字串 (ed_book) 的資料的 price 欄位數值
                    dbrw.execSQL("UPDATE myTable SET price = " + ed_price.getText().toString() +
                            " WHERE book LIKE '" + ed_book.getText().toString() + "'");
                    Toast.makeText(MainActivity.this,
                            "更新書名" + ed_book.getText().toString() + " 價格" + ed_price.getText().toString(),
                            Toast.LENGTH_SHORT).show();
                    // 清空輸入框
                    ed_book.setText("");
                    ed_price.setText("");
                } catch (Exception e) {
                    e.printStackTrace();
                    Toast.makeText(MainActivity.this, "更新失敗:" + e.getMessage(), Toast.LENGTH_SHORT).show();
                }
            }
        });

        // 刪除按鈕
        btn_delete.setOnClickListener(view -> {
            // 判斷是否沒有填入書名
            if (ed_book.length() < 1) {
                Toast.makeText(MainActivity.this, "請輸入書名", Toast.LENGTH_SHORT).show();
            } else {
                try {
                    // 從 myTable 資料表刪除 book 欄位為輸入字串 (ed_book) 的資料
                    dbrw.execSQL("DELETE FROM myTable WHERE book LIKE '" + ed_book.getText().toString() + "'");
                    Toast.makeText(MainActivity.this, "刪除書名" + ed_book.getText().toString(),
                            Toast.LENGTH_SHORT).show();
                    // 清空輸入框
                    ed_book.setText("");
                    ed_price.setText("");
                } catch (Exception e) {
                    e.printStackTrace();
                    Toast.makeText(MainActivity.this, "刪除失敗:" + e.getMessage(), Toast.LENGTH_SHORT).show();
                }
            }
        });

        // 查詢按鈕
        btn_query.setOnClickListener(view -> {
            Cursor c;
            // 判斷是否沒有填入書名或價格
            if (ed_book.length() < 1) {
                c = dbrw.rawQuery("SELECT * FROM myTable", null);
            } else {
                c = dbrw.rawQuery("SELECT * FROM myTable WHERE book LIKE '" +
                        ed_book.getText().toString() + "'", null);
            }

            // 從第一筆開始輸出
            c.moveToFirst();
            items.clear();
            Toast.makeText(MainActivity.this, "共有" + c.getCount() + "筆", Toast.LENGTH_SHORT).show();
            for (int i = 0; i < c.getCount(); i++) {
                // 加入列表的 items
                // 填入書名與價格
                items.add("書名:" + c.getString(0) + "\t\t\t\t價格:" + c.getInt(1));
                // 移動到下一筆
                c.moveToNext();
            }
            adapter.notifyDataSetChanged();
            // 使用後記得關閉 Cursor
            c.close();
        });
    }

    @Override
    public void onDestroy() {
        super.onDestroy();
        // 資料庫不使用時記得關閉
        dbrw.close();
    }
}
