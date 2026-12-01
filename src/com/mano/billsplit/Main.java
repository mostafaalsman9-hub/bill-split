package com.mano.billsplit;

import android.app.Activity;
import android.app.AlertDialog;
import android.content.SharedPreferences;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.os.Bundle;
import android.text.InputType;
import android.view.Gravity;
import android.view.View;
import android.widget.*;
import org.json.*;
import java.util.*;

public class Main extends Activity {
    static final int BG = Color.parseColor("#0E0B1F"), CARD = Color.parseColor("#1E1A33"), ACC = Color.parseColor("#A78BFA"),
            TXT = Color.parseColor("#F2EFFA"), SUB = Color.parseColor("#9A94B8"), GRN = Color.parseColor("#4ADE80"),
            AMB = Color.parseColor("#FBBF24"), RD = Color.parseColor("#F87171"), DEEP = Color.parseColor("#2A2153");
    SharedPreferences sp; JSONArray people, exps; int tab = 0; LinearLayout body, tabs;

    int dp(int v) { return (int) (v * getResources().getDisplayMetrics().density); }
    GradientDrawable bg(int c, int r) { GradientDrawable g = new GradientDrawable(); g.setColor(c); g.setCornerRadius(dp(r)); return g; }
    TextView tv(String s, int size, int color, boolean bold) { TextView t = new TextView(this); t.setText(s); t.setTextSize(size); t.setTextColor(color); if (bold) t.setTypeface(Typeface.DEFAULT_BOLD); return t; }
    LinearLayout.LayoutParams lp(int top) { LinearLayout.LayoutParams p = new LinearLayout.LayoutParams(-1, -2); p.topMargin = dp(top); return p; }
    String money(double v) { if (Math.abs(v - Math.rint(v)) < 0.005) return String.format(Locale.US, "%.0f", v); return String.format(Locale.US, "%.2f", v); }
    EditText num(String h) { EditText e = new EditText(this); e.setHint(h); e.setInputType(InputType.TYPE_CLASS_NUMBER | InputType.TYPE_NUMBER_FLAG_DECIMAL); e.setSingleLine(true); return e; }
    EditText txt(String h) { EditText e = new EditText(this); e.setHint(h); e.setSingleLine(true); return e; }
    LinearLayout form(View... v) { LinearLayout f = new LinearLayout(this); f.setOrientation(LinearLayout.VERTICAL); f.setPadding(dp(20), dp(10), dp(20), 0); f.setLayoutDirection(View.LAYOUT_DIRECTION_RTL); for (View x : v) f.addView(x); return f; }
    double d(EditText e) { try { return Double.parseDouble(e.getText().toString().trim()); } catch (Exception x) { return -1; } }
    void save() { sp.edit().putString("p", people.toString()).putString("e", exps.toString()).apply(); render(); }

    @Override protected void onCreate(Bundle b) {
        super.onCreate(b); sp = getSharedPreferences("d", 0);
        try { people = new JSONArray(sp.getString("p", "[]")); } catch (Exception e) { people = new JSONArray(); }
        try { exps = new JSONArray(sp.getString("e", "[]")); } catch (Exception e) { exps = new JSONArray(); }
        ScrollView sv = new ScrollView(this); sv.setBackgroundColor(BG); sv.setLayoutDirection(View.LAYOUT_DIRECTION_RTL);
        LinearLayout c = new LinearLayout(this); c.setOrientation(LinearLayout.VERTICAL); c.setPadding(dp(16), dp(40), dp(16), dp(40)); sv.addView(c);
        c.addView(tv("➗ قسمة", 30, ACC, true));
        c.addView(tv("مين دفع كام ومين يدفع لمين", 14, SUB, false));
        tabs = new LinearLayout(this); c.addView(tabs, lp(12));
        body = new LinearLayout(this); body.setOrientation(LinearLayout.VERTICAL); c.addView(body, lp(10));
        setContentView(sv); render();
    }

    void render() {
        tabs.removeAllViews();
        String[] n = {"👥 الناس", "🧾 المصاريف", "✅ التسوية"};
        for (int i = 0; i < 3; i++) {
            final int k = i;
            TextView t = tv(n[i], 14, tab == i ? Color.BLACK : TXT, true);
            t.setPadding(dp(14), dp(10), dp(14), dp(10)); t.setBackground(bg(tab == i ? ACC : CARD, 14));
            LinearLayout.LayoutParams p = new LinearLayout.LayoutParams(-2, -2); p.setMarginEnd(dp(6));
            t.setOnClickListener(v -> { tab = k; render(); });
            tabs.addView(t, p);
        }
        body.removeAllViews(); if (tab == 0) ppl(); else if (tab == 1) list(); else settle();
    }

    List<String> names() { List<String> l = new ArrayList<>(); for (int i = 0; i < people.length(); i++) l.add(people.optString(i)); return l; }

    // paid minus owed per person
    LinkedHashMap<String, Double> balances() {
        LinkedHashMap<String, Double> m = new LinkedHashMap<>();
        for (String n : names()) m.put(n, 0.0);
        for (int i = 0; i < exps.length(); i++) {
            JSONObject e = exps.optJSONObject(i);
            double a = e.optDouble("a"); JSONArray sh = e.optJSONArray("s");
            if (sh == null || sh.length() == 0) continue;
            String payer = e.optString("p");
            if (m.containsKey(payer)) m.put(payer, m.get(payer) + a);
            double each = a / sh.length();
            for (int j = 0; j < sh.length(); j++) { String s = sh.optString(j); if (m.containsKey(s)) m.put(s, m.get(s) - each); }
        }
        return m;
    }

    void ppl() {
        TextView add = tv("＋ شخص", 16, Color.BLACK, true); add.setGravity(Gravity.CENTER);
        add.setPadding(dp(14), dp(14), dp(14), dp(14)); add.setBackground(bg(ACC, 16));
        add.setOnClickListener(v -> addPerson()); body.addView(add);
        if (people.length() == 0) { body.addView(tv("ابدأ بإضافة أسماء اللي معاك في العزومة أو الرحلة أو البيت، وبعدها سجّل المصاريف.", 14, SUB, false), lp(14)); return; }
        LinkedHashMap<String, Double> bal = balances();
        for (int i = 0; i < people.length(); i++) {
            final int k = i; final String n = people.optString(i); double v = bal.containsKey(n) ? bal.get(n) : 0;
            LinearLayout c = new LinearLayout(this); c.setOrientation(LinearLayout.HORIZONTAL); c.setGravity(Gravity.CENTER_VERTICAL);
            c.setPadding(dp(14), dp(14), dp(14), dp(14)); c.setBackground(bg(CARD, 14));
            TextView l = tv("👤 " + n, 17, TXT, true); l.setLayoutParams(new LinearLayout.LayoutParams(0, -2, 1));
            String s = Math.abs(v) < 0.005 ? "متساوي" : (v > 0 ? "له " + money(v) : "عليه " + money(-v));
            TextView r = tv(s, 14, Math.abs(v) < 0.005 ? SUB : (v > 0 ? GRN : RD), true);
            c.addView(l); c.addView(r);
            c.setOnLongClickListener(x -> { new AlertDialog.Builder(this).setMessage("حذف " + n + "؟ المصاريف المسجلة باسمه هتفضل لكن مش هتتحسب له.").setPositiveButton("حذف", (y, w) -> { people.remove(k); save(); }).setNegativeButton("إلغاء", null).show(); return true; });
            body.addView(c, lp(8));
        }
        body.addView(tv("ضغطة طويلة على الاسم تحذفه. الأسماء العربية كلها مقبولة، والبيانات على الجهاز فقط.", 12, SUB, false), lp(12));
    }

    void addPerson() {
        final EditText n = txt("الاسم (مثال: أحمد)");
        new AlertDialog.Builder(this).setTitle("شخص جديد").setView(form(n)).setPositiveButton("حفظ", (x, w) -> {
            String s = n.getText().toString().trim(); if (s.isEmpty()) { Toast.makeText(this, "اكتب الاسم", Toast.LENGTH_SHORT).show(); return; }
            for (String e : names()) if (e.equals(s)) { Toast.makeText(this, "الاسم موجود بالفعل", Toast.LENGTH_SHORT).show(); return; }
            people.put(s); save();
        }).setNegativeButton("إلغاء", null).show();
    }

    void list() {
        if (people.length() < 2) { body.addView(tv("ضيف شخصين على الأقل من تبويب الناس الأول.", 14, SUB, false), lp(10)); return; }
        TextView add = tv("＋ مصروف", 16, Color.BLACK, true); add.setGravity(Gravity.CENTER);
        add.setPadding(dp(14), dp(14), dp(14), dp(14)); add.setBackground(bg(ACC, 16));
        add.setOnClickListener(v -> addExp()); body.addView(add);
        if (exps.length() == 0) { body.addView(tv("سجّل أول مصروف: مين دفع، كام، وعلى مين.", 14, SUB, false), lp(14)); return; }
        double tot = 0; for (int i = 0; i < exps.length(); i++) tot += exps.optJSONObject(i).optDouble("a");
        LinearLayout s = new LinearLayout(this); s.setOrientation(LinearLayout.VERTICAL); s.setPadding(dp(16), dp(14), dp(16), dp(14)); s.setBackground(bg(DEEP, 18));
        s.addView(tv("إجمالي المصاريف", 13, SUB, false)); s.addView(tv(money(tot) + " ج.م", 22, TXT, true), lp(2));
        body.addView(s, lp(10));
        for (int i = exps.length() - 1; i >= 0; i--) {
            final int k = i; final JSONObject e = exps.optJSONObject(i);
            JSONArray sh = e.optJSONArray("s"); int n = sh == null ? 0 : sh.length();
            LinearLayout c = new LinearLayout(this); c.setOrientation(LinearLayout.VERTICAL); c.setPadding(dp(14), dp(12), dp(14), dp(12)); c.setBackground(bg(CARD, 12));
            c.addView(tv("🧾 " + e.optString("d"), 16, TXT, true));
            c.addView(tv(money(e.optDouble("a")) + " ج.م   •   دفعها " + e.optString("p") + "   •   على " + n + " أفراد", 13, AMB, true), lp(3));
            if (n > 0 && n < people.length()) { StringBuilder sb = new StringBuilder("بين: "); for (int j = 0; j < n; j++) { if (j > 0) sb.append("، "); sb.append(sh.optString(j)); } c.addView(tv(sb.toString(), 12, SUB, false), lp(2)); }
            c.setOnLongClickListener(x -> { new AlertDialog.Builder(this).setMessage("حذف المصروف؟").setPositiveButton("حذف", (y, w) -> { exps.remove(k); save(); }).setNegativeButton("إلغاء", null).show(); return true; });
            body.addView(c, lp(8));
        }
        body.addView(tv("ضغطة طويلة على المصروف تحذفه.", 12, SUB, false), lp(12));
    }

    void addExp() {
        final List<String> ns = names();
        final EditText desc = txt("على إيه؟ (مثال: عشاء)");
        final EditText amt = num("المبلغ (جنيه)");
        final Spinner payer = new Spinner(this);
        ArrayAdapter<String> ad = new ArrayAdapter<>(this, android.R.layout.simple_spinner_dropdown_item, ns); payer.setAdapter(ad);
        final LinearLayout boxes = new LinearLayout(this); boxes.setOrientation(LinearLayout.VERTICAL);
        final List<CheckBox> cbs = new ArrayList<>();
        for (String n : ns) { CheckBox cb = new CheckBox(this); cb.setText(n); cb.setTextColor(TXT); cb.setChecked(true); cbs.add(cb); boxes.addView(cb); }
        LinearLayout f = form(tv("مين دفع؟", 13, SUB, false), payer, amt, desc, tv("على مين؟ (شيل علامة اللي مش مشارك)", 13, SUB, false), boxes);
        ScrollView sv = new ScrollView(this); sv.addView(f);
        new AlertDialog.Builder(this).setTitle("مصروف جديد").setView(sv).setPositiveButton("حفظ", (x, w) -> {
            double a = d(amt); String ds = desc.getText().toString().trim();
            if (a <= 0) { Toast.makeText(this, "اكتب المبلغ", Toast.LENGTH_SHORT).show(); return; }
            if (ds.isEmpty()) ds = "مصروف";
            JSONArray sh = new JSONArray(); for (int i = 0; i < cbs.size(); i++) if (cbs.get(i).isChecked()) sh.put(ns.get(i));
            if (sh.length() == 0) { Toast.makeText(this, "اختار فرد واحد على الأقل", Toast.LENGTH_SHORT).show(); return; }
            try { JSONObject j = new JSONObject(); j.put("d", ds); j.put("a", a); j.put("p", ns.get(payer.getSelectedItemPosition())); j.put("s", sh); exps.put(j); save(); } catch (Exception e) {}
        }).setNegativeButton("إلغاء", null).show();
    }

    void settle() {
        LinkedHashMap<String, Double> bal = balances();
        if (people.length() < 2) { body.addView(tv("ضيف الناس والمصاريف الأول، وهنا يظهر مين يدفع لمين بالمبلغ بالظبط.", 14, SUB, false), lp(10)); return; }
        List<String> ns = new ArrayList<>(bal.keySet());
        List<Double> vs = new ArrayList<>();
        for (String n : ns) vs.add(bal.get(n));
        // largest creditor / debtor matching
        List<String> plan = new ArrayList<>();
        List<Double> amts = new ArrayList<>();
        boolean any = false;
        for (double v : vs) if (Math.abs(v) >= 0.01) any = true;
        int guard = 0;
        while (guard++ < 500) {
            int ci = -1, di = -1;
            for (int i = 0; i < vs.size(); i++) { if (vs.get(i) > 0.009 && (ci < 0 || vs.get(i) > vs.get(ci))) ci = i; if (vs.get(i) < -0.009 && (di < 0 || vs.get(i) < vs.get(di))) di = i; }
            if (ci < 0 || di < 0) break;
            double pay = Math.min(vs.get(ci), -vs.get(di));
            plan.add(ns.get(di) + " ← " + ns.get(ci)); amts.add(pay);
            vs.set(ci, vs.get(ci) - pay); vs.set(di, vs.get(di) + pay);
        }
        if (!any) { body.addView(tv("كل الحسابات متساوية 👌", 16, GRN, true), lp(10)); return; }
        LinearLayout s = new LinearLayout(this); s.setOrientation(LinearLayout.VERTICAL); s.setPadding(dp(16), dp(14), dp(16), dp(14)); s.setBackground(bg(DEEP, 18));
        s.addView(tv("عشان الكل يبقى متساوي", 13, SUB, false)); s.addView(tv(plan.size() + " تحويل بس", 20, TXT, true), lp(2));
        body.addView(s);
        for (int i = 0; i < plan.size(); i++) {
            LinearLayout c = new LinearLayout(this); c.setOrientation(LinearLayout.HORIZONTAL); c.setGravity(Gravity.CENTER_VERTICAL);
            c.setPadding(dp(14), dp(14), dp(14), dp(14)); c.setBackground(bg(CARD, 12));
            TextView l = tv(plan.get(i), 16, TXT, true); l.setLayoutParams(new LinearLayout.LayoutParams(0, -2, 1));
            c.addView(l); c.addView(tv(money(amts.get(i)) + " ج.م", 16, AMB, true));
            body.addView(c, lp(8));
        }
        body.addView(tv("الرصيد لكل واحد: اللي دفعه ناقص نصيبه من كل مصروف. لو حد دفع زيادة بياخد، ولو دفع أقل بيدفع. الأرقام بتتقرب لأقرب قرش.", 12, SUB, false), lp(12));
    }
}
