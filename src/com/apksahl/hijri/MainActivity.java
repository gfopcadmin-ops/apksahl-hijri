package com.apksahl.hijri;

import android.app.Activity;
import android.os.Bundle;
import android.view.View;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.TextView;

import com.apksahl.uikit.Ui;

import java.util.Calendar;

/** محوّل التاريخ الهجري والميلادي — APKSahl. تقويم أم القرى عبر android.icu.util.HijriCalendar (بدون إنترنت). */
public class MainActivity extends Activity {
    private Ui u;
    private final int c1 = 0xFF3A3F8F, c2 = 0xFF6A6FD6;
    private final String[] GN = {"يناير", "فبراير", "مارس", "أبريل", "مايو", "يونيو", "يوليو", "أغسطس", "سبتمبر", "أكتوبر", "نوفمبر", "ديسمبر"};
    private final String[] HN = {"محرّم", "صفر", "ربيع الأول", "ربيع الآخر", "جمادى الأولى", "جمادى الآخرة", "رجب", "شعبان", "رمضان", "شوّال", "ذو القعدة", "ذو الحجة"};
    private final String[] WD = {"الأحد", "الاثنين", "الثلاثاء", "الأربعاء", "الخميس", "الجمعة", "السبت"};
    private boolean toHijri = true;
    private TextView tabGH, tabHG, big, sub, hint, labY, labM, labD;
    private EditText d, m, y;
    private LinearLayout out, res;

    @Override
    protected void onCreate(Bundle b) {
        super.onCreate(b);
        u = new Ui(this);
        u.statusBar(c1);
        LinearLayout root = u.col();
        root.setBackgroundColor(u.bg);
        root.addView(u.hero("أدوات APK سهل", "التاريخ الهجري", "حوّل بين التقويم الهجري (أم القرى) والميلادي في لحظة، مع اسم اليوم وشهر التقويمين.", c1, c2));

        LinearLayout body = u.body();
        LinearLayout card = u.card();
        LinearLayout tabs = u.row();
        tabs.setLayoutDirection(LinearLayout.LAYOUT_DIRECTION_LTR);
        tabGH = u.chip("ميلادي ← هجري", true, c1);
        tabHG = u.chip("هجري ← ميلادي", false, c1);
        LinearLayout.LayoutParams m1 = new LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f); m1.setMarginEnd(u.dp(8));
        tabs.addView(tabGH, m1); tabs.addView(tabHG, new LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f));
        card.addView(tabs, u.match(0));
        tabGH.setOnClickListener(new View.OnClickListener() { public void onClick(View v) { toHijri = true; sync(); } });
        tabHG.setOnClickListener(new View.OnClickListener() { public void onClick(View v) { toHijri = false; sync(); } });

        labelRow(card);
        LinearLayout row = u.row();
        row.setLayoutDirection(LinearLayout.LAYOUT_DIRECTION_LTR);
        d = u.input("اليوم", true); m = u.input("الشهر", true); y = u.input("السنة", true);
        LinearLayout.LayoutParams p2 = u.weight(1f); p2.setMarginEnd(u.dp(8));
        LinearLayout.LayoutParams p3 = u.weight(1f); p3.setMarginEnd(u.dp(8));
        row.addView(y, p3); row.addView(m, p2); row.addView(d, u.weight(1f));
        card.addView(row, u.match(4));
        hint = u.tv("مثال ميلادي: 1 / 3 / 2025  ←  يوافق 1 رمضان 1446 هـ", 12.5f, u.muted, false);
        card.addView(hint, u.match(8));
        TextView btn = u.button("حوّل التاريخ", c1, c2);
        card.addView(btn);
        body.addView(card);

        out = u.col();
        out.setBackground(u.rd(0xFF161A45, 22));
        out.setPadding(u.dp(18), u.dp(18), u.dp(18), u.dp(18));
        out.setLayoutParams(u.match(14));
        out.setVisibility(View.GONE);
        out.addView(u.tv("النتيجة", 13, 0xFFB4B9F5, true));
        big = u.tv("", 27, 0xFFFFFFFF, true);
        out.addView(big, u.match(4));
        sub = u.tv("", 13.5f, 0xFFF6D58E, true);
        out.addView(sub, u.match(6));
        body.addView(out);

        res = u.card();
        res.addView(u.tv("التقويم الآخر", 16, u.ink, true));
        res.addView(u.divider());
        final String[] keys = {"بالتقويم الميلادي", "بالتقويم الهجري", "اليوم", "بأرقام مختصرة"};
        final TextView[] vals = new TextView[4];
        for (int i = 0; i < 4; i++) {
            LinearLayout r = u.row();
            r.setPadding(0, u.dp(6), 0, u.dp(6));
            r.addView(u.tv(keys[i], 13.5f, u.muted, false), u.weight(1f));
            vals[i] = u.tv("—", 14, u.ink, true);
            r.addView(vals[i]);
            res.addView(r);
        }
        res.setVisibility(View.GONE);
        res.setTag(new Object[]{vals});
        body.addView(res);

        btn.setOnClickListener(new View.OnClickListener() { public void onClick(View v) { calc(vals, res); } });
        root.addView(body);
        setContentView(u.scroll(root));
    }

    private void labelRow(LinearLayout card) {
        LinearLayout r = u.row();
        r.setLayoutDirection(LinearLayout.LAYOUT_DIRECTION_LTR);
        labY = u.label("السنة"); labM = u.label("الشهر"); labD = u.label("اليوم");
        LinearLayout.LayoutParams p1 = u.weight(1f); p1.setMarginEnd(u.dp(8));
        LinearLayout.LayoutParams p2 = u.weight(1f); p2.setMarginEnd(u.dp(8));
        r.addView(labY, u.weight(1.3f)); r.addView(labM, u.weight(1f)); r.addView(labD, u.weight(1f));
        card.addView(r, u.match(14));
    }

    private void sync() {
        tabGH.setTextColor(toHijri ? 0xFFFFFFFF : u.ink); tabGH.setTypeface(toHijri ? Ui.heavy() : android.graphics.Typeface.DEFAULT);
        tabGH.setBackground(toHijri ? u.rd(c1, 20) : u.rdStroke(u.card, 20, u.line, 1.2f));
        tabHG.setTextColor(!toHijri ? 0xFFFFFFFF : u.ink); tabHG.setTypeface(!toHijri ? Ui.heavy() : android.graphics.Typeface.DEFAULT);
        tabHG.setBackground(!toHijri ? u.rd(c1, 20) : u.rdStroke(u.card, 20, u.line, 1.2f));
        hint.setText(toHijri ? "مثال ميلادي: 1 / 3 / 2025  ←  يوافق 1 رمضان 1446 هـ" : "مثال هجري: 1 / 9 / 1446  ←  يوافق 1 مارس 2025 م");
        hint.setTextColor(u.muted);
        out.setVisibility(View.GONE);
        res.setVisibility(View.GONE);
    }

    private void calc(TextView[] vals, LinearLayout res) {
        double dd = Ui.parse(d.getText().toString()), mm = Ui.parse(m.getText().toString()), yy = Ui.parse(y.getText().toString());
        if (Double.isNaN(dd) || Double.isNaN(mm) || Double.isNaN(yy) || dd != Math.floor(dd) || mm != Math.floor(mm) || yy != Math.floor(yy)) { hint.setText("أدخل اليوم والشهر والسنة بالأرقام."); hint.setTextColor(u.bad); out.setVisibility(View.GONE); res.setVisibility(View.GONE); return; }
        int di = (int) dd, mi = (int) mm, yi = (int) yy;
        try {
            android.icu.util.IslamicCalendar hc = new android.icu.util.IslamicCalendar(android.icu.util.ULocale.forLanguageTag("ar_SA"));
            hc.setCalculationType(android.icu.util.IslamicCalendar.CalculationType.ISLAMIC_UMALQURA);
            Calendar g = Calendar.getInstance();
            int gy, gm, gd, hy, hm, hd;
            if (toHijri) {
                if (yi < 1900 || yi > 2200) { hint.setText("أدخل سنة ميلادية بين 1900 و2200."); hint.setTextColor(u.bad); out.setVisibility(View.GONE); res.setVisibility(View.GONE); return; }
                Calendar tmp = Calendar.getInstance(); tmp.setLenient(false);
                try { tmp.clear(); tmp.set(yi, mi - 1, di, 12, 0, 0); tmp.getTimeInMillis(); } catch (Exception e) { hint.setText("التاريخ الميلادي غير صحيح. تحقق من اليوم والشهر."); hint.setTextColor(u.bad); out.setVisibility(View.GONE); res.setVisibility(View.GONE); return; }
                g = tmp;
                hc.setTimeInMillis(tmp.getTimeInMillis());
                gy = yi; gm = mi; gd = di;
                hy = hc.get(android.icu.util.Calendar.YEAR);
                hm = hc.get(android.icu.util.Calendar.MONTH) + 1;
                hd = hc.get(android.icu.util.Calendar.DAY_OF_MONTH);
            } else {
                if (yi < 1300 || yi > 1600) { hint.setText("أدخل سنة هجرية بين 1300 و1600."); hint.setTextColor(u.bad); out.setVisibility(View.GONE); res.setVisibility(View.GONE); return; }
                if (mi < 1 || mi > 12 || di < 1 || di > 30) { hint.setText("تحقق من اليوم (1–30) والشهر (1–12)."); hint.setTextColor(u.bad); out.setVisibility(View.GONE); res.setVisibility(View.GONE); return; }
                hc.setLenient(false);
                hc.clear();
                hc.set(android.icu.util.Calendar.YEAR, yi);
                hc.set(android.icu.util.Calendar.MONTH, mi - 1);
                hc.set(android.icu.util.Calendar.DATE, di);
                long ms;
                try { ms = hc.getTimeInMillis(); } catch (Exception e) { hint.setText("التاريخ الهجري غير صحيح — قد يكون اليوم 30 في شهر من 29 يوماً."); hint.setTextColor(u.bad); out.setVisibility(View.GONE); res.setVisibility(View.GONE); return; }
                g.setTimeInMillis(ms);
                gy = g.get(Calendar.YEAR); gm = g.get(Calendar.MONTH) + 1; gd = g.get(Calendar.DAY_OF_MONTH);
                hy = yi; hm = mi; hd = di;
            }
            String gstr = gd + " " + GN[gm - 1] + " " + gy + " م";
            String hstr = hd + " " + HN[hm - 1] + " " + hy + " هـ";
            String wd = WD[g.get(Calendar.DAY_OF_WEEK) - 1];
            hint.setTextColor(u.muted);
            big.setText(toHijri ? hstr : gstr);
            sub.setText("الموافق " + (toHijri ? gstr : hstr) + " — " + wd);
            vals[0].setText(gstr);
            vals[1].setText(hstr);
            vals[2].setText(wd);
            vals[3].setText(toHijri ? String.format("%04d/%02d/%02d هـ", hy, hm, hd) : String.format("%04d-%02d-%02d", gy, gm, gd));
            out.setVisibility(View.VISIBLE); res.setVisibility(View.VISIBLE);
        } catch (Throwable t) {
            hint.setText("تعذّر التحويل على هذا الجهاز: " + t.getClass().getSimpleName());
            hint.setTextColor(u.bad);
        }
    }
}
