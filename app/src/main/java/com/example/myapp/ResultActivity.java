package com.example.myapp; // 본인 패키지명 확인!

import android.content.Intent;
import android.graphics.Color;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.TextView;
import androidx.appcompat.app.AppCompatActivity;

public class ResultActivity extends AppCompatActivity {
    LinearLayout layoutResult;
    TextView tvResultIcon, tvResultTitle, tvResultSub;
    Button btnRestart;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_result);

        layoutResult = findViewById(R.id.layoutResult);
        tvResultIcon = findViewById(R.id.tvResultIcon);
        tvResultTitle = findViewById(R.id.tvResultTitle);
        tvResultSub = findViewById(R.id.tvResultSub);
        btnRestart = findViewById(R.id.btnRestart);

        // 10장: HomeActivity가 보낸 데이터 보따리 풀기
        Intent intent = getIntent();
        String name = intent.getStringExtra("USER_NAME");
        boolean isSuccess = intent.getBooleanExtra("IS_SUCCESS", true);
        int finalCal = intent.getIntExtra("FINAL_CAL", 0);
        int bmr = intent.getIntExtra("BMR_VALUE", 2000);

        // 03장 조건문: 성공 여부(isSuccess)에 따라 화면 컬러와 텍스트를 완전히 다르게 기획
        if (isSuccess) {
            // 성공 시: 웅장한 다크네이비 배경 + 트로피 + 이름 칭찬
            layoutResult.setBackgroundColor(Color.parseColor("#020617"));
            tvResultIcon.setText("🏆");
            tvResultTitle.setText(name + "님, 오늘 미션 클리어!");
            tvResultTitle.setTextColor(Color.parseColor("#d946ef"));
            tvResultSub.setText("목표 " + bmr + "kcal 중 " + finalCal + "kcal 섭취!\n완벽한 자기 관리였습니다. 내일도 화이팅!");
        } else {
            // 실패 시: 경고를 주는 딥레드 배경 + 사이렌 + 이름 격려
            layoutResult.setBackgroundColor(Color.parseColor("#450a0a"));
            tvResultIcon.setText("📢");
            tvResultTitle.setText(name + "님, 아쉬운 결과예요.");
            tvResultTitle.setTextColor(Color.WHITE);
            tvResultSub.setText("목표 " + bmr + "kcal를 초과하여\n총 " + finalCal + "kcal를 섭취하셨습니다.\n내일은 조금 더 가볍게 먹어볼까요?");
        }

        // 처음 화면으로 돌아가기 기능
        btnRestart.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent i = new Intent(ResultActivity.this, MainActivity.class);
                i.setFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP); // 기존 화면 다 지우고 메인만 새로 열기
                startActivity(i);
            }
        });
    }
}