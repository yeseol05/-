package com.example.myapp; // 본인의 패키지명으로 꼭 유지하세요!

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.RadioButton;
import android.widget.RadioGroup;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;

public class MainActivity extends AppCompatActivity {
    // 위젯 변수 선언 (04장 기본 위젯)
    EditText edtName, edtHeight, edtWeight, edtAge;
    RadioGroup rGroupGender;
    RadioButton rBtnMale, rBtnFemale;
    Button btnCalc;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main); // activity_main.xml과 연결

        // 위젯 ID 연결 (04장)
        edtName = findViewById(R.id.edtName);
        edtHeight = findViewById(R.id.edtHeight);
        edtWeight = findViewById(R.id.edtWeight);
        edtAge = findViewById(R.id.edtAge);
        rGroupGender = findViewById(R.id.rGroupGender);
        rBtnMale = findViewById(R.id.rBtnMale);
        rBtnFemale = findViewById(R.id.rBtnFemale);
        btnCalc = findViewById(R.id.btnCalc);

        // [계산 및 로그인] 버튼 클릭 리스너 설정
        btnCalc.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                // 1. 공백 예외 처리 (04장 조건문 응용)
                String name = edtName.getText().toString();
                String heightStr = edtHeight.getText().toString();
                String weightStr = edtWeight.getText().toString();
                String ageStr = edtAge.getText().toString();

                if (name.equals("")) {
                    Toast.makeText(getApplicationContext(), "이름을 입력해 주세요!", Toast.LENGTH_SHORT).show();
                    return;
                }
                if (heightStr.equals("") || weightStr.equals("") || ageStr.equals("")) {
                    Toast.makeText(getApplicationContext(), "신체 정보를 모두 입력해 주세요!", Toast.LENGTH_SHORT).show();
                    return;
                }
                if (rGroupGender.getCheckedRadioButtonId() == -1) {
                    Toast.makeText(getApplicationContext(), "성별을 선택해 주세요!", Toast.LENGTH_SHORT).show();
                    return;
                }

                // 2. 03장 데이터 형변환: 입력받은 문자열을 연산을 위해 숫자로 변환
                double height = Double.parseDouble(heightStr);
                double weight = Double.parseDouble(weightStr);
                int age = Integer.parseInt(ageStr);
                int bmr = 0;

                // 3. 03장 조건문 알고리즘: Mifflin-St Jeor 공식 기반 BMR 산출 로직
                if (rBtnMale.isChecked()) {
                    // 남성 공식: 10W + 6.25H - 5A + 5
                    bmr = (int) ((10 * weight) + (6.25 * height) - (5 * age) + 5);
                } else if (rBtnFemale.isChecked()) {
                    // 여성 공식: 10W + 6.25H - 5A - 161
                    bmr = (int) ((10 * weight) + (6.25 * height) - (5 * age) - 161);
                }

                // 4. 10장 인텐트: 다른 화면(HomeActivity)으로 데이터 넘기며 전환
                Intent intent = new Intent(MainActivity.this, HomeActivity.class);
                intent.putExtra("USER_NAME", name);   // ✨ 1등 데이터: 사용자 이름 패스
                intent.putExtra("BMR_VALUE", bmr);    // ✨ 2등 데이터: 계산된 BMR 수치 패스
                startActivity(intent);
            }
        });
    }
}