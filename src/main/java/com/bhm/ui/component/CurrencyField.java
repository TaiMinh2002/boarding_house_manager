package com.bhm.ui.component;

import com.bhm.util.AppFormat;

import javax.swing.*;
import javax.swing.text.AbstractDocument;
import javax.swing.text.AttributeSet;
import javax.swing.text.BadLocationException;
import javax.swing.text.Document;
import javax.swing.text.DocumentFilter;
import java.awt.event.FocusAdapter;
import java.awt.event.FocusEvent;

/**
 * Ô nhập liệu tiền tệ chuẩn dùng chung:
 * - Tự động phân cách hàng nghìn khi người dùng gõ (ví dụ: gõ 3500000 -> 3.500.000)
 * - Căn lề phải đúng chuẩn tài chính / kế toán
 * - Cung cấp getValue() trả về long và setValue(long)
 * - Tùy chọn cho phép nhập số âm (setAllowNegative) cho trường hợp giảm trừ
 */
public class CurrencyField extends JTextField {
    private boolean allowNegative = false;
    private boolean adjusting = false;

    public CurrencyField() {
        this(12, false);
    }

    public CurrencyField(int columns) {
        this(columns, false);
    }

    public CurrencyField(int columns, boolean allowNegative) {
        super(columns);
        this.allowNegative = allowNegative;
        setHorizontalAlignment(SwingConstants.RIGHT);
        setupFormatting();
    }

    public void setAllowNegative(boolean allowNegative) {
        this.allowNegative = allowNegative;
    }

    public boolean isAllowNegative() {
        return allowNegative;
    }

    /** Lấy giá trị tiền tệ nguyên (long) */
    public long getValue() {
        return AppFormat.parseCurrency(getText());
    }

    /** Đặt giá trị tiền và hiển thị format phân cách hàng nghìn */
    public void setValue(long amount) {
        adjusting = true;
        try {
            setText(amount == 0 ? "0" : AppFormat.formatCurrencyPlain(amount));
        } finally {
            adjusting = false;
        }
    }

    private void setupFormatting() {
        ((AbstractDocument) getDocument()).setDocumentFilter(new DocumentFilter() {
            @Override
            public void insertString(FilterBypass fb, int offset, String string, AttributeSet attr)
                    throws BadLocationException {
                if (adjusting) {
                    super.insertString(fb, offset, string, attr);
                    return;
                }
                updateFormatted(fb, offset, 0, string);
            }

            @Override
            public void replace(FilterBypass fb, int offset, int length, String text, AttributeSet attrs)
                    throws BadLocationException {
                if (adjusting) {
                    super.replace(fb, offset, length, text, attrs);
                    return;
                }
                updateFormatted(fb, offset, length, text);
            }

            @Override
            public void remove(FilterBypass fb, int offset, int length)
                    throws BadLocationException {
                if (adjusting) {
                    super.remove(fb, offset, length);
                    return;
                }
                updateFormatted(fb, offset, length, "");
            }
        });

        addFocusListener(new FocusAdapter() {
            @Override
            public void focusLost(FocusEvent e) {
                String t = getText().trim();
                if (!t.isEmpty() && !"-".equals(t)) {
                    setValue(getValue());
                }
            }
        });
    }

    private void updateFormatted(DocumentFilter.FilterBypass fb, int offset, int length, String text)
            throws BadLocationException {
        Document doc = fb.getDocument();
        String currentText = doc.getText(0, doc.getLength());
        StringBuilder sb = new StringBuilder(currentText);
        sb.replace(offset, offset + length, text == null ? "" : text);

        String newRaw = sb.toString().trim();
        if (newRaw.isEmpty()) {
            adjusting = true;
            try {
                fb.replace(0, doc.getLength(), "", null);
            } finally {
                adjusting = false;
            }
            return;
        }

        if (allowNegative && "-".equals(newRaw)) {
            adjusting = true;
            try {
                fb.replace(0, doc.getLength(), "-", null);
            } finally {
                adjusting = false;
            }
            return;
        }

        boolean isNeg = allowNegative && newRaw.startsWith("-");
        String digits = newRaw.replaceAll("[^\\d]", "");
        if (digits.isEmpty()) {
            adjusting = true;
            try {
                fb.replace(0, doc.getLength(), isNeg ? "-" : "", null);
            } finally {
                adjusting = false;
            }
            return;
        }

        long val;
        try {
            val = Long.parseLong(digits);
            if (isNeg) val = -val;
        } catch (NumberFormatException e) {
            return;
        }

        int targetDigitsBefore = countDigits(sb.substring(0, Math.min(offset + (text == null ? 0 : text.length()), sb.length())));
        String formatted = AppFormat.formatCurrencyPlain(val);

        adjusting = true;
        try {
            fb.replace(0, doc.getLength(), formatted, null);
            int newCaret = findCaretPosition(formatted, targetDigitsBefore, isNeg);
            setCaretPosition(Math.min(newCaret, formatted.length()));
        } finally {
            adjusting = false;
        }
    }

    private int countDigits(String s) {
        int cnt = 0;
        for (char c : s.toCharArray()) {
            if (Character.isDigit(c)) cnt++;
        }
        return cnt;
    }

    private int findCaretPosition(String formatted, int targetDigits, boolean isNeg) {
        if (targetDigits <= 0) return isNeg ? 1 : 0;
        int seenDigits = 0;
        int len = formatted.length();
        for (int i = 0; i < len; i++) {
            char c = formatted.charAt(i);
            if (Character.isDigit(c)) {
                seenDigits++;
                if (seenDigits >= targetDigits) {
                    return i + 1;
                }
            }
        }
        return len;
    }
}
