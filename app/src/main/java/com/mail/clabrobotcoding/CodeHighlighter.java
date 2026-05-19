package com.mail.clabrobotcoding;

import android.graphics.Color;
import android.text.Editable;
import android.text.Spannable;
import android.text.TextWatcher;
import android.text.style.ForegroundColorSpan;

import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class CodeHighlighter implements TextWatcher {

    // กำหนดสีต่างๆ
    private static final int COLOR_KEYWORD = Color.parseColor("#569CD6"); // สีน้ำเงิน (void, main)
    private static final int COLOR_FUNCTION = Color.parseColor("#DCDCAA"); // สีเหลืองอ่อน (moveForward, attack)
    private static final int COLOR_BRACKET = Color.parseColor("#FFD700"); // สีทอง ({ })
    private static final int COLOR_COMMENT = Color.parseColor("#6A9955"); // สีเขียว (// comment)

    @Override
    public void beforeTextChanged(CharSequence s, int start, int count, int after) {}

    @Override
    public void onTextChanged(CharSequence s, int start, int before, int count) {}

    @Override
    public void afterTextChanged(Editable s) {
        // ล้างสีเก่าออกก่อน เพื่อคำนวณใหม่
        clearSpans(s);

        // 1. ระบายสี Keywords (void, main, for, int)
        highlightPattern(s, "\\b(void|main|for|int)\\b", COLOR_KEYWORD);

        // 2. ระบายสี Functions (moveForward, turnLeft, turnRight, attack)
        highlightPattern(s, "\\b(moveForward|turnLeft|turnRight|attack)(?=\\(\\))", COLOR_FUNCTION);

        // 3. ระบายสี ปีกกา { }
        highlightPattern(s, "[\\{\\}]", COLOR_BRACKET);

        // 4. ระบายสี Comment //
        highlightPattern(s, "//.*", COLOR_COMMENT);
    }

    private void clearSpans(Editable s) {
        ForegroundColorSpan[] spans = s.getSpans(0, s.length(), ForegroundColorSpan.class);
        for (ForegroundColorSpan span : spans) {
            s.removeSpan(span);
        }
    }

    private void highlightPattern(Editable s, String regex, int color) {
        Pattern pattern = Pattern.compile(regex);
        Matcher matcher = pattern.matcher(s);
        while (matcher.find()) {
            s.setSpan(new ForegroundColorSpan(color), matcher.start(), matcher.end(), Spannable.SPAN_EXCLUSIVE_EXCLUSIVE);
        }
    }
}
