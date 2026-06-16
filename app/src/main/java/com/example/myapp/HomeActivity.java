package com.example.myapp; // 본인 패키지명과 일치하는지 꼭 확인하세요!

import android.content.DialogInterface;
import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ListView;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;

import java.util.ArrayList;

public class HomeActivity extends AppCompatActivity {
    TextView tvStatus;
    ProgressBar pbCalorie;
    ListView lvFood;

    EditText edtFoodName, edtFoodCal;
    Button btnAddFood;

    // 오늘 음식 기록 끝 버튼 변수 선언
    Button btnFinishDay;

    int bmr, currentCal = 0;

    // ✨ [추가] 첫 화면에서 받아온 사용자 이름을 기억할 변수
    String userName;

    // 11장 응용: 동적 리스트뷰를 위한 어댑터와 데이터 리스트 선언
    ArrayAdapter<String> adapter;
    ArrayList<String> displayFoodNames; // 화면에 실제로 보여줄 추천 음식 리스트

    // 전체 음식 마스터 데이터베이스 (원본 데이터)
    final String[] masterFoodNames = {"양상추 샐러드", "닭가슴살 한 팩", "아침 사과", "찐 고구마", "치팅데이 피자", "치팅데이 치킨"};
    final int[] masterFoodCals = {150, 200, 80, 130, 800, 1000};

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_home);

        // 10장: 첫 번째 화면(MainActivity)에서 전송한 이름과 BMR 데이터 한 번에 받기
        Intent intent = getIntent();
        userName = intent.getStringExtra("USER_NAME"); // ✨ 이름 꺼내오기
        bmr = intent.getIntExtra("BMR_VALUE", 2000);

        tvStatus = findViewById(R.id.tvStatus);
        pbCalorie = findViewById(R.id.pbCalorie);
        lvFood = findViewById(R.id.lvFood);

        edtFoodName = findViewById(R.id.edtFoodName);
        edtFoodCal = findViewById(R.id.edtFoodCal);
        btnAddFood = findViewById(R.id.btnAddFood);

        // 오늘 음식 기록 끝 버튼 ID 연결
        btnFinishDay = findViewById(R.id.btnFinishDay);

        pbCalorie.setMax(bmr);

        // 11장: 어댑터뷰 초기화 및 리스트뷰 연결
        displayFoodNames = new ArrayList<>();
        adapter = new ArrayAdapter<>(this, android.R.layout.simple_list_item_1, displayFoodNames);
        lvFood.setAdapter(adapter);

        // 첫 실행 시 전체 UI와 추천 리스트 구성
        updateUI();

        // [기능 1] 추천 리스트뷰 항목 클릭 리스너
        lvFood.setOnItemClickListener(new AdapterView.OnItemClickListener() {
            @Override
            public void onItemClick(AdapterView<?> parent, View view, int position, long id) {
                // 현재 화면에 표시된 텍스트에서 음식 이름과 칼로리를 파싱합니다.
                String selectedItem = displayFoodNames.get(position);

                // 만약 안내 메시지(⚠️ 혹은 ❌)를 클릭한 경우는 예외 처리하여 실행하지 않음
                if (selectedItem.startsWith("⚠️") || selectedItem.startsWith("❌")) {
                    return;
                }

                String name = selectedItem.split(" \\(")[0];
                int cal = Integer.parseInt(selectedItem.split("\\(")[1].replace("kcal)", ""));

                checkAndAddCalorie(name, cal);
            }
        });

        // [기능 2] 직접 음식 입력 후 [기록] 버튼 클릭 리스너
        btnAddFood.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                if (edtFoodName.getText().toString().equals("") || edtFoodCal.getText().toString().equals("")) {
                    Toast.makeText(getApplicationContext(), "음식 이름과 칼로리를 모두 입력해 주세요!", Toast.LENGTH_SHORT).show();
                    return;
                }

                String name = edtFoodName.getText().toString();
                int cal = Integer.parseInt(edtFoodCal.getText().toString());

                checkAndAddCalorie(name, cal);

                edtFoodName.setText("");
                edtFoodCal.setText("");
            }
        });

        // ✨ [기능 3 수정] 오늘 음식 기록 끝 버튼 클릭 리스너 (성공/실패 모두 ResultActivity 화면으로 토스!)
        btnFinishDay.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                // 10장 인텐트: 결과 화면인 ResultActivity로 보낼 준비
                Intent resultIntent = new Intent(HomeActivity.this, ResultActivity.class);

                // 회원 이름, 현재 누적 칼로리, 목표 BMR을 패키지로 묶어서 전달
                resultIntent.putExtra("USER_NAME", userName);
                resultIntent.putExtra("FINAL_CAL", currentCal);
                resultIntent.putExtra("BMR_VALUE", bmr);

                // 03장 조건문 결과를 Boolean(true/false) 형태로 변환해서 동치 전달
                // 현재 칼로리가 bmr 이하이면 성공(true), 넘어가면 실패(false)
                resultIntent.putExtra("IS_SUCCESS", currentCal <= bmr);

                startActivity(resultIntent);
            }
        });
    }

    // 칼로리를 체크하고 더해주는 핵심 메소드
    void checkAndAddCalorie(String name, int cal) {
        if (currentCal + cal > bmr) {
            // 07장: 제한 칼로리를 아예 넘어서는 경우의 경고창
            AlertDialog.Builder dlg = new AlertDialog.Builder(HomeActivity.this);
            dlg.setTitle("칼로리 초과 경고!");
            dlg.setMessage("[" + name + "]을(를) 먹으면 오늘의 제한 칼로리를 넘습니다. 그래도 기록하시겠습니까?");
            dlg.setPositiveButton("먹기", new DialogInterface.OnClickListener() {
                @Override
                public void onClick(DialogInterface dialog, int which) {
                    currentCal += cal;
                    updateUI();
                }
            });
            dlg.setNegativeButton("참기", null);
            dlg.show();
        } else {
            currentCal += cal;
            updateUI();
            Toast.makeText(getApplicationContext(), name + " 기록 완료!", Toast.LENGTH_SHORT).show();
        }
    }

    // UI 갱신 및 남은 칼로리에 따른 추천 리스트 동적 필터링 메소드
    void updateUI() {
        int remain = bmr - currentCal;

        // 1. 상단 텍스트 및 프로그레스바 갱신
        tvStatus.setText("남은 칼로리: " + remain + " / " + bmr + " kcal");
        pbCalorie.setProgress(currentCal);

        // 2. 11장 데이터 동적 갱신: 기존 리스트를 비우고 조건에 맞는 음식만 새로 투입
        displayFoodNames.clear();

        // 03장 반복문/조건문: 남은 칼로리(remain) 이하인 안전한 음식만 선별
        for (int i = 0; i < masterFoodNames.length; i++) {
            if (masterFoodCals[i] <= remain) {
                displayFoodNames.add(masterFoodNames[i] + " (" + masterFoodCals[i] + "kcal)");
            }
        }

        // 3. 만약 남은 칼로리로 먹을 수 있는 추천 음시 없다면 안내 메시지 추가
        if (displayFoodNames.isEmpty() && remain > 0) {
            displayFoodNames.add("⚠️ 가벼운 곤약젤리나 물을 추천합니다!");
        } else if (remain <= 0) {
            displayFoodNames.add("❌ 오늘 제한 칼로리를 모두 소모했습니다!");
        }

        // 어댑터에게 데이터가 바뀌었으니 리스트뷰 화면을 새로고침하라고 명령
        adapter.notifyDataSetChanged();
    }
}