package com.mano.weight;

import android.app.Activity;
import android.app.AlertDialog;
import android.content.Context;
import android.content.SharedPreferences;
import android.graphics.*;
import android.graphics.drawable.GradientDrawable;
import android.os.Bundle;
import android.text.InputType;
import android.view.Gravity;
import android.view.View;
import android.widget.*;
import org.json.*;
import java.text.SimpleDateFormat;
import java.util.*;

public class Main extends Activity {
    static final int BG = Color.parseColor("#0C1406"), CARD = Color.parseColor("#1A2A0E"), ACC = Color.parseColor("#A3E635"),
            TXT = Color.parseColor("#F5FDE6"), SUB = Color.parseColor("#A2B58A"), GRN = Color.parseColor("#4ADE80"), AMB = Color.parseColor("#FBBF24"), DEEP = Color.parseColor("#2F4A12");
    SharedPreferences sp; JSONArray ws; LinearLayout body;

    int dp(int v) { return (int) (v * getResources().getDisplayMetrics().density); }
    GradientDrawable bg(int c, int r) { GradientDrawable g = new GradientDrawable(); g.setColor(c); g.setCornerRadius(dp(r)); return g; }
    TextView tv(String s, int size, int color, boolean bold) { TextView t = new TextView(this); t.setText(s); t.setTextSize(size); t.setTextColor(color); if (bold) t.setTypeface(Typeface.DEFAULT_BOLD); return t; }
    LinearLayout.LayoutParams lp(int top) { LinearLayout.LayoutParams p = new LinearLayout.LayoutParams(-1, -2); p.topMargin = dp(top); return p; }
    String f1(double v) { return String.format(Locale.US, "%.1f", v); }
    double goal() { try { return Double.parseDouble(sp.getString("goal", "0")); } catch (Exception e) { return 0; } }
    void save() { sp.edit().putString("w", ws.toString()).apply(); render(); }

    class Chart extends View {
        Chart(Context c) { super(c); }
        @Override protected void onDraw(Canvas cv) {
            int n = Math.min(ws.length(), 30); if (n < 2) return;
            double mn = 1e9, mx = -1e9; double[] v = new double[n];
            for (int i = 0; i < n; i++) { v[i] = ws.optJSONObject(ws.length() - n + i).optDouble("v"); mn = Math.min(mn, v[i]); mx = Math.max(mx, v[i]); }
            double g = goal(); if (g > 0) { mn = Math.min(mn, g); mx = Math.max(mx, g); }
            if (mx - mn < 1) { mx += 0.5; mn -= 0.5; }
            float w = getWidth(), h = getHeight(), pd = dp(10);
            Paint p = new Paint(Paint.ANTI_ALIAS_FLAG); p.setStrokeWidth(dp(3)); p.setColor(ACC); p.setStyle(Paint.Style.STROKE);
            Path path = new Path();
            for (int i = 0; i < n; i++) { float x = pd + (w - 2 * pd) * i / (n - 1); float y = (float) (pd + (h - 2 * pd) * (1 - (v[i] - mn) / (mx - mn))); if (i == 0) path.moveTo(x, y); else path.lineTo(x, y); }
            cv.drawPath(path, p);
            if (g > 0) { Paint q = new Paint(Paint.ANTI_ALIAS_FLAG); q.setColor(AMB); q.setStrokeWidth(dp(1)); q.setPathEffect(new DashPathEffect(new float[]{dp(6), dp(6)}, 0)); float y = (float) (pd + (h - 2 * pd) * (1 - (g - mn) / (mx - mn))); cv.drawLine(pd, y, w - pd, y, q); }
        }
    }

    @Override protected void onCreate(Bundle b) {
        super.onCreate(b); sp = getSharedPreferences("d", 0);
        try { ws = new JSONArray(sp.getString("w", "[]")); } catch (Exception e) { ws = new JSONArray(); }
        ScrollView sv = new ScrollView(this); sv.setBackgroundColor(BG); sv.setLayoutDirection(View.LAYOUT_DIRECTION_RTL);
        LinearLayout c = new LinearLayout(this); c.setOrientation(LinearLayout.VERTICAL); c.setPadding(dp(16), dp(40), dp(16), dp(40)); sv.addView(c);
        c.addView(tv("⚖️ وزني", 30, ACC, true));
        c.addView(tv("سجل وزنك وشوف الاتجاه والفرق عن هدفك", 14, SUB, false));
        body = new LinearLayout(this); body.setOrientation(LinearLayout.VERTICAL); c.addView(body, lp(14));
        setContentView(sv); render();
    }

    void render() {
        body.removeAllViews(); int n = ws.length();
        TextView add = tv("＋ وزن النهارده", 17, Color.BLACK, true); add.setGravity(Gravity.CENTER); add.setPadding(dp(14), dp(15), dp(14), dp(15)); add.setBackground(bg(ACC, 16)); add.setOnClickListener(v -> addW()); body.addView(add);
        double g = goal();
        TextView gt = tv("🎯 الهدف: " + (g > 0 ? f1(g) + " كجم" : "غير محدد (دوس لتحديده)"), 14, ACC, true); gt.setPadding(dp(14), dp(12), dp(14), dp(12)); gt.setBackground(bg(CARD, 12)); gt.setOnClickListener(v -> setGoal()); body.addView(gt, lp(10));
        if (n == 0) { body.addView(tv("سجّل وزنك كل يوم أو كل أسبوع في نفس الوقت من اليوم (يفضل الصبح). هيظهر لك رسم واتجاه.", 14, SUB, false), lp(14)); return; }
        double first = ws.optJSONObject(0).optDouble("v"), last = ws.optJSONObject(n - 1).optDouble("v");
        LinearLayout s = new LinearLayout(this); s.setOrientation(LinearLayout.VERTICAL); s.setPadding(dp(16), dp(16), dp(16), dp(16)); s.setBackground(bg(DEEP, 20));
        s.addView(tv("آخر وزن", 13, SUB, false)); s.addView(tv(f1(last) + " كجم", 34, TXT, true), lp(2));
        double ch = last - first; s.addView(tv("من البداية: " + (ch > 0 ? "+" : "") + f1(ch) + " كجم", 14, Math.abs(ch) < 0.05 ? SUB : (g > 0 ? ((g < first) == (ch < 0) ? GRN : AMB) : TXT), true), lp(4));
        if (g > 0) { double rem = last - g; s.addView(tv(Math.abs(rem) < 0.05 ? "وصلت للهدف 🎉" : rem > 0 ? "باقي " + f1(rem) + " كجم للنزول للهدف" : "باقي " + f1(-rem) + " كجم للصعود للهدف", 14, TXT, true), lp(2)); }
        if (n >= 8) { double a = 0, b = 0; for (int i = 0; i < 7; i++) a += ws.optJSONObject(n - 1 - i).optDouble("v"); int c2 = Math.min(7, n - 7); for (int i = 0; i < c2; i++) b += ws.optJSONObject(n - 8 - i).optDouble("v"); double d = a / 7 - b / c2; s.addView(tv("متوسط آخر ٧ قياسات عن ما قبلها: " + (d > 0 ? "+" : "") + f1(d) + " كجم", 13, SUB, false), lp(4)); }
        body.addView(s, lp(12));
        if (n >= 2) { Chart ch2 = new Chart(this); ch2.setBackground(bg(CARD, 16)); body.addView(ch2, new LinearLayout.LayoutParams(-1, dp(150))); ((LinearLayout.LayoutParams) ch2.getLayoutParams()).topMargin = dp(10); }
        body.addView(tv("السجل", 16, TXT, true), lp(16));
        SimpleDateFormat f = new SimpleDateFormat("d/M/yyyy  h:mm a", Locale.US);
        for (int i = n - 1; i >= 0; i--) { final int k = i; JSONObject o = ws.optJSONObject(i); String d = ""; if (i > 0) { double x = o.optDouble("v") - ws.optJSONObject(i - 1).optDouble("v"); d = "   (" + (x > 0 ? "+" : "") + f1(x) + ")"; }
            TextView t = tv(f1(o.optDouble("v")) + " كجم" + d + "   •   " + f.format(new Date(o.optLong("t"))), 14, TXT, false); t.setPadding(dp(14), dp(11), dp(14), dp(11)); t.setBackground(bg(CARD, 12));
            t.setOnLongClickListener(x -> { new AlertDialog.Builder(this).setMessage("حذف القياس؟").setPositiveButton("حذف", (y, w) -> { ws.remove(k); save(); }).setNegativeButton("إلغاء", null).show(); return true; }); body.addView(t, lp(6)); }
        body.addView(tv("الخط البرتقالي المتقطع هو هدفك. الرسم لآخر ٣٠ قياس. ضغطة طويلة تحذف قياس. للمتابعة الشخصية وليس نصيحة طبية.", 12, SUB, false), lp(14));
    }

    void addW() {
        final EditText e = new EditText(this); e.setHint("الوزن بالكيلو (مثال 78.5)"); e.setInputType(InputType.TYPE_CLASS_NUMBER | InputType.TYPE_NUMBER_FLAG_DECIMAL); e.setSingleLine(true);
        LinearLayout f = new LinearLayout(this); f.setPadding(dp(20), dp(10), dp(20), 0); f.addView(e, new LinearLayout.LayoutParams(-1, -2));
        new AlertDialog.Builder(this).setTitle("وزن جديد").setView(f).setPositiveButton("حفظ", (x, w) -> { try { double v = Double.parseDouble(e.getText().toString().trim()); if (v < 20 || v > 400) throw new Exception(); JSONObject o = new JSONObject(); o.put("v", v); o.put("t", System.currentTimeMillis()); ws.put(o); save(); } catch (Exception ex) { Toast.makeText(this, "اكتب وزن بين ٢٠ و٤٠٠ كجم", Toast.LENGTH_SHORT).show(); } }).setNegativeButton("إلغاء", null).show();
    }

    void setGoal() {
        final EditText e = new EditText(this); e.setHint("الوزن المستهدف (كجم، 0 = بدون)"); e.setInputType(InputType.TYPE_CLASS_NUMBER | InputType.TYPE_NUMBER_FLAG_DECIMAL); e.setSingleLine(true);
        LinearLayout f = new LinearLayout(this); f.setPadding(dp(20), dp(10), dp(20), 0); f.addView(e, new LinearLayout.LayoutParams(-1, -2));
        new AlertDialog.Builder(this).setTitle("هدف الوزن").setView(f).setPositiveButton("حفظ", (x, w) -> { sp.edit().putString("goal", e.getText().toString().trim()).apply(); render(); }).setNegativeButton("إلغاء", null).show();
    }
}
