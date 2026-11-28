package com.missionapp;

import android.app.*;
import android.os.*;
import android.content.*;
import android.graphics.*;
import android.graphics.drawable.GradientDrawable;
import android.graphics.pdf.PdfDocument;
import android.database.Cursor;
import android.net.Uri;
import android.provider.MediaStore;
import android.text.*;
import android.text.style.*;
import android.webkit.WebView;
import android.view.*;
import android.view.inputmethod.InputMethodManager;
import android.widget.*;
import org.json.*;
import java.io.*;
import java.util.*;

public class MainActivity extends Activity {
    LinearLayout box;
    ScrollView scrollRoot;
    JSONObject cur;
    ArrayList<JSONObject> data = new ArrayList<>();

    final int DAILY=39000000, MULTI=35000000, SUBURB=15000000, HOLIDAY=16000000;

    String[] people={"احسان صنعتی","الهه ناجی","امیرمحمد گلک","امین ترابی نیا","بنفشه رئیسی دهکردی","بهمن لاله زارزاده","ستوده ملکی","سعید سوهانی","سوگند حداد","سهیل قاسم پور مطلق","سیدعلی سعادتمندی","علی رزاقی","فرزاد میرآبادی دستگردی","گویک کارپیانس","مریم فریدون فاراب","معصومه غلامی","مهدی جوادی مجره","مهدی شاهقلی دستگردی","مهدی فراهانی","مهدی مردانپورجرتوده","نیما فیروزان بلسی"};
    String[] devices={"ADVIA 2120","ADVIA 2120i","ADVIA 360","ADVIA 560","ADVIA Centaur CP","ADVIA Centaur XP","ADVIA Centaur XPT","ADVIA Chemistry 1800","Atellica CH 930 Analyzer","Atellica IM 1300 Analyzer","Atellica IM 1600 Analyzer","Atellica MagLine","Atellica Solution","Atellica UAS 800","BEP2000","BFT II","CLINITEK ADVANTUS","CLINITEK Novus","CLINITEK STATUS","epoc Host","epoc Reader","IMMULITE 2000","IMMULITE 2000 XPi","PCR QS 5","PFA-200","Prisca","RAPIDCHEM 744","RAPIDCHEM 754","RAPIDPoint 500","RL348EX","VersaCell X3"};
    String[] payers={"شخص","شرکت"};
    String[] cats={"هزینه شهر تهران","هزینه تردد بین شهری","هزینه تردد درون شهری","سایر هزینه ها"};
    String[] tehranItems={"بازار (خرید لوازم و ابزار کار)","ترمینال یا فرودگاه به منزل","سایت مشتری به سایت مشتری","سایت مشتری به شرکت","سایت مشتری به منزل","شرکت به ترمینال یا فرودگاه","شرکت به سایت مشتری","شرکت به منزل","فرودگاه یا ترمینال به شرکت","منزل به ترمینال یا فرودگاه","منزل به سایت مشتری","منزل به شرکت"};

    int bg, card, primary, primaryDark, border, text, muted, green, red;
    boolean darkMode=false;
    int palette(int id){ return getResources().getColor(id, getTheme()); }
    void applyColors(){
        darkMode=getPreferences(0).getBoolean("darkMode",false);
        if(darkMode){
            bg=palette(R.color.navy); card=palette(R.color.navy_surface); primary=palette(R.color.orange); primaryDark=palette(R.color.light_text);
            border=palette(R.color.dark_divider); text=palette(R.color.light_text); muted=palette(R.color.dark_muted); green=palette(R.color.teal); red=palette(R.color.orange);
        } else {
            bg=palette(R.color.background); card=palette(R.color.white); primary=palette(R.color.orange); primaryDark=palette(R.color.navy);
            border=palette(R.color.divider); text=palette(R.color.navy); muted=palette(R.color.muted); green=palette(R.color.teal_dark); red=palette(R.color.orange);
        }
        getWindow().setStatusBarColor(palette(R.color.navy));
        getWindow().setNavigationBarColor(palette(R.color.navy));
        getWindow().getDecorView().setSystemUiVisibility(0);
    }

    void toggleDarkMode(){
        getPreferences(0).edit().putBoolean("darkMode",!darkMode).apply();
        recreate();
    }

    public void onCreate(Bundle b){ super.onCreate(b); darkMode=getPreferences(0).getBoolean("darkMode",false); setTheme(darkMode?R.style.AppThemeDark:R.style.AppTheme); applyColors(); load(); if(AuthManager.required(this)){ loginScreen(null); } else { home(); maybeAskRestore(); startAuthCheck(); } }

    int dp(int v){ return Math.round(v*getResources().getDisplayMetrics().density); }

    TextView tv(String s,float z){
        TextView v=new TextView(this); v.setText(s); v.setTextSize(z); v.setTypeface(Typeface.create("tahoma",Typeface.NORMAL)); v.setTextColor(text);
        v.setPadding(dp(4),dp(2),dp(4),dp(2)); v.setGravity(Gravity.RIGHT|Gravity.CENTER_VERTICAL);
        v.setLayoutDirection(View.LAYOUT_DIRECTION_RTL); return v;
    }

    TextView label(String s){
        TextView v=tv(s,15); v.setTextColor(muted); v.setPadding(dp(2),dp(0),dp(2),dp(5));
        return v;
    }

    GradientDrawable shape(int color,float radius,int strokeColor){
        GradientDrawable g=new GradientDrawable(); g.setColor(color); g.setCornerRadius(dp(Math.round(radius)));
        if(strokeColor!=Color.TRANSPARENT) g.setStroke(Math.max(1,dp(1)),strokeColor); return g;
    }

    EditText ed(String hint){
        EditText v=new EditText(this); v.setHint(hint); v.setHintTextColor(palette(R.color.muted));
        v.setTypeface(Typeface.create("tahoma",Typeface.NORMAL)); v.setTextSize(18); v.setTextColor(text); v.setGravity(Gravity.RIGHT|Gravity.CENTER_VERTICAL);
        v.setSingleLine(true); v.setPadding(dp(14),dp(0),dp(14),dp(0)); v.setBackground(shape(card,14,border));
        v.setLayoutDirection(View.LAYOUT_DIRECTION_RTL);
        if(hint.contains("هزینه")||hint.contains("مبلغ")||hint.contains("روز")||hint.contains("شماره"))
            v.setInputType(android.text.InputType.TYPE_CLASS_NUMBER|android.text.InputType.TYPE_NUMBER_FLAG_DECIMAL);
        if(hint.contains("مبلغ")) addThousands(v);
        return v;
    }

    Button bt(String s){
        Button v=new Button(this); v.setText(s); v.setTypeface(Typeface.create("tahoma",Typeface.NORMAL)); v.setTextSize(17); v.setAllCaps(false); v.setTextColor(palette(R.color.navy));
        v.setPadding(dp(12),dp(4),dp(12),dp(4)); v.setMinHeight(dp(48)); v.setMinimumHeight(dp(48)); v.setGravity(Gravity.CENTER);
        v.setBackground(shape(primary,14,Color.TRANSPARENT)); return v;
    }

    Button secondary(String s){
        Button v=bt(s); v.setTextColor(palette(darkMode?R.color.teal:R.color.teal_dark)); v.setBackground(shape(card,14,palette(darkMode?R.color.teal:R.color.teal_dark))); v.setMinHeight(dp(48)); v.setTextSize(15); return v;
    }

    Spinner spinner(String[] a){
        Spinner s=new Spinner(this);
        ArrayAdapter<String> adapter=new ArrayAdapter<String>(this,android.R.layout.simple_spinner_item,a){
            @Override public View getView(int position,View convertView,android.view.ViewGroup parent){
                TextView v=(TextView)super.getView(position,convertView,parent);
                v.setTypeface(Typeface.create("tahoma",Typeface.NORMAL));v.setTextSize(17);v.setTextColor(text);v.setGravity(Gravity.CENTER_VERTICAL|Gravity.RIGHT);return v;
            }
            @Override public View getDropDownView(int position,View convertView,android.view.ViewGroup parent){
                TextView v=(TextView)super.getDropDownView(position,convertView,parent);
                v.setTypeface(Typeface.create("tahoma",Typeface.NORMAL));v.setTextSize(17);v.setTextColor(text);v.setBackgroundColor(card);v.setPadding(dp(18),dp(14),dp(18),dp(14));return v;
            }
        };
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        s.setAdapter(adapter);
        s.setBackground(shape(card,14,border)); s.setPadding(dp(10),dp(0),dp(10),dp(0)); s.setLayoutDirection(View.LAYOUT_DIRECTION_RTL);
        return s;
    }

    LinearLayout field(String name,View v){
        LinearLayout l=new LinearLayout(this); l.setOrientation(LinearLayout.VERTICAL); l.setPadding(dp(0),dp(3),dp(0),dp(3));
        TextView lab=label(name);
        lab.setTypeface(Typeface.create("tahoma",Typeface.NORMAL),Typeface.BOLD);
        lab.setTextColor(primaryDark);
        lab.setPadding(dp(10),dp(5),dp(10),dp(5));
        lab.setBackground(shape(darkMode?palette(R.color.navy_surface):palette(R.color.background),8,Color.TRANSPARENT));
        lab.setGravity(Gravity.RIGHT|Gravity.CENTER_VERTICAL);
        lab.setMinHeight(dp(38));
        lab.setSingleLine(false);
        lab.setMaxLines(2);
        LinearLayout.LayoutParams lp=new LinearLayout.LayoutParams(-1,-2);
        lp.bottomMargin=dp(6);
        l.addView(lab,lp);
        LinearLayout.LayoutParams vp=new LinearLayout.LayoutParams(-1,dp(54)); vp.topMargin=dp(0);
        l.addView(v,vp);
        return l;
    }

    LinearLayout section(String title){
        LinearLayout c=new LinearLayout(this); c.setOrientation(LinearLayout.VERTICAL); c.setPadding(dp(16),dp(14),dp(16),dp(14));
        c.setBackground(shape(card,18,border)); c.setLayoutDirection(View.LAYOUT_DIRECTION_RTL);
        TextView h=tv(title,18); h.setTextColor(primaryDark); h.setTypeface(Typeface.DEFAULT,Typeface.BOLD); h.setPadding(dp(0),dp(0),dp(0),dp(10));
        c.addView(h); box.addView(c,new LinearLayout.LayoutParams(-1,-2));
        Space sp=new Space(this); box.addView(sp,new LinearLayout.LayoutParams(dp(1),dp(10))); return c;
    }

    LinearLayout row(){
        LinearLayout r=new LinearLayout(this); r.setOrientation(LinearLayout.HORIZONTAL); r.setLayoutDirection(View.LAYOUT_DIRECTION_RTL);
        return r;
    }

    void add2(LinearLayout r,String n1,View v1,String n2,View v2){
        // Compact two-column layout: labels wrap, but the form does not grow excessively tall.
        r.setOrientation(LinearLayout.HORIZONTAL);
        r.setLayoutDirection(View.LAYOUT_DIRECTION_RTL);
        LinearLayout a=field(n1,v1),b=field(n2,v2);
        LinearLayout.LayoutParams ap=new LinearLayout.LayoutParams(0,-2,1f);
        ap.setMargins(dp(3),dp(0),dp(3),dp(0));
        LinearLayout.LayoutParams bp=new LinearLayout.LayoutParams(0,-2,1f);
        bp.setMargins(dp(3),dp(0),dp(3),dp(0));
        r.addView(a,ap);
        r.addView(b,bp);
    }

    boolean atHome=false, inWizard=false;

    void base(String title){
        atHome=false;
        box=new LinearLayout(this); box.setOrientation(LinearLayout.VERTICAL); box.setPadding(dp(12),dp(12),dp(12),dp(12));
        box.setBackgroundColor(bg); box.setLayoutDirection(View.LAYOUT_DIRECTION_RTL);
        scrollRoot=new ScrollView(this); scrollRoot.setFillViewport(true); scrollRoot.setBackgroundColor(bg); scrollRoot.addView(box);
        // Keep Android status/navigation bars visible; the system already insets this content.
        getWindow().getDecorView().setSystemUiVisibility(0);
        setContentView(scrollRoot);
        LinearLayout bar=new LinearLayout(this); bar.setPadding(dp(14),dp(10),dp(14),dp(10)); bar.setGravity(Gravity.CENTER_VERTICAL);
        bar.setBackground(shape(palette(R.color.navy),16,Color.TRANSPARENT));
        bar.setLayoutDirection(View.LAYOUT_DIRECTION_RTL);
        WebView brandMark=new WebView(this);
        brandMark.setBackgroundColor(Color.TRANSPARENT);
        brandMark.setVerticalScrollBarEnabled(false);
        brandMark.setHorizontalScrollBarEnabled(false);
        brandMark.setOverScrollMode(View.OVER_SCROLL_NEVER);
        brandMark.loadDataWithBaseURL("file:///android_asset/brand/","<html><body style='margin:0;background:transparent;display:flex;align-items:center;justify-content:center'><img src='logo-full.svg' style='width:48px;height:48px;object-fit:contain'/></body></html>","text/html","UTF-8",null);
        bar.addView(brandMark,new LinearLayout.LayoutParams(dp(52),dp(52)));
        TextView h=tv(title,21); h.setTextColor(palette(R.color.white)); h.setTypeface(Typeface.DEFAULT,Typeface.BOLD);
        bar.addView(h,new LinearLayout.LayoutParams(0,dp(60),1)); box.addView(bar);
        Space s=new Space(this); box.addView(s,new LinearLayout.LayoutParams(dp(1),dp(12)));
    }

    /** Amounts are rials: whole numbers with thousands separators. */
    String money(double x){ return String.format(Locale.US,"%,.0f",x); }
    /** For input fields: empty for zero, otherwise 1,234,567. */
    String moneyText(double v){ return v==0?"":String.format(Locale.US,"%,.0f",v); }

    /** Persian/Arabic digits and separators -> ASCII. */
    String normDigits(String s){
        if(s==null) return "";
        StringBuilder b=new StringBuilder();
        for(char c:s.toCharArray()){
            if(c>='\u06F0'&&c<='\u06F9') b.append((char)('0'+(c-'\u06F0')));
            else if(c>='\u0660'&&c<='\u0669') b.append((char)('0'+(c-'\u0660')));
            else if(c=='\u066C'||c=='\u060C') b.append(',');
            else if(c=='\u066B') b.append('.');
            else b.append(c);
        }
        return b.toString();
    }

    /** Live thousands separators for rial amount fields (digits only). */
    void addThousands(final EditText e){
        e.setKeyListener(android.text.method.DigitsKeyListener.getInstance("0123456789,\u06F0\u06F1\u06F2\u06F3\u06F4\u06F5\u06F6\u06F7\u06F8\u06F9\u0660\u0661\u0662\u0663\u0664\u0665\u0666\u0667\u0668\u0669\u066C\u060C"));
        e.addTextChangedListener(new android.text.TextWatcher(){
            boolean busy;
            public void beforeTextChanged(CharSequence a,int b,int c,int d){}
            public void onTextChanged(CharSequence a,int b,int c,int d){}
            public void afterTextChanged(android.text.Editable ed){
                if(busy) return; busy=true;
                try{
                    String curText=ed.toString();
                    int cursor=Math.min(e.getSelectionStart()<0?curText.length():e.getSelectionStart(),curText.length());
                    String before=normDigits(curText.substring(0,cursor)).replaceAll("[^0-9]","");
                    String digits=normDigits(curText).replaceAll("[^0-9]","");
                    if(digits.length()>15) digits=digits.substring(0,15);
                    String f=digits.isEmpty()?"":String.format(Locale.US,"%,d",Long.parseLong(digits));
                    if(!f.equals(curText)){
                        e.setText(f);
                        int cnt=0,pos=0; int want=Math.min(before.length(),digits.length());
                        while(pos<f.length()&&cnt<want){ if(Character.isDigit(f.charAt(pos))) cnt++; pos++; }
                        e.setSelection(Math.min(pos,f.length()));
                    }
                }catch(Exception ignored){}
                busy=false;
            }
        });
    }

    String normForm(String s){ return normDigits(s).replaceAll("\\s+","").toLowerCase(Locale.ROOT); }

    /** True if another saved mission already uses this form number. */
    boolean formExists(String form,JSONObject except){
        String f=normForm(form); if(f.isEmpty()) return false;
        for(JSONObject d:data) if(d!=except && f.equals(normForm(d.optString("form","")))) return true;
        return false;
    }
    String moneyInt(double x){ return String.format(Locale.US,"%,.0f",x); }

    String words(long n){
        String[] u={"صفر","یک","دو","سه","چهار","پنج","شش","هفت","هشت","نه","ده","یازده","دوازده","سیزده","چهارده","پانزده","شانزده","هفده","هجده","نوزده","بیست","بیست و یک","بیست و دو","بیست و سه","بیست و چهار","بیست و پنج","بیست و شش","بیست و هفت","بیست و هشت","بیست و نه"};
        String[] t={"","","بیست","سی","چهل","پنجاه","شصت","هفتاد","هشتاد","نود"};
        String[] h={"","یکصد","دویست","سیصد","چهارصد","پانصد","ششصد","هفتصد","هشتصد","نهصد"};
        if(n<30)return u[(int)n]; if(n<100)return t[(int)n/10]+(n%10>0?" و "+u[(int)n%10]:"");
        if(n<1000)return h[(int)n/100]+(n%100>0?" و "+words(n%100):"");
        if(n<1000000)return words(n/1000)+" هزار"+(n%1000>0?" و "+words(n%1000):"");
        if(n<1000000000)return words(n/1000000)+" میلیون"+(n%1000000>0?" و "+words(n%1000000):"");
        return words(n/1000000000)+" میلیارد"+(n%1000000000>0?" و "+words(n%1000000000):"");
    }

    String amountWords(double v){ return words(Math.round(v))+" ریال"; }
    double num(EditText e){ try{return Double.parseDouble(normDigits(e.getText().toString()).replace(",","").trim());}catch(Exception x){return 0;} }

    double expenseSum(JSONObject m,String cat){
        double s=0; JSONArray a=m.optJSONArray("expenses");
        if(a!=null) for(int i=0;i<a.length();i++){JSONObject o=a.optJSONObject(i); if(cat==null||cat.equals(o.optString("category")))s+=o.optDouble("amount");}
        return s;
    }
    double missionPay(JSONObject m){
        double d=m.optDouble("days",1),h=m.optDouble("holiday",0);
        if(m.optBoolean("suburb"))return d*SUBURB+h*HOLIDAY;
        return (d==1?DAILY:d*MULTI)+h*HOLIDAY;
    }
    double reimbursable(JSONObject m,String payerKey,String amountKey){return "شخص".equals(payer(m,payerKey))?m.optDouble(amountKey):0;}
    double total(JSONObject m){return missionPay(m)+reimbursable(m,"hotelPayer","hotel")+reimbursable(m,"goPayer","ticketGo")+reimbursable(m,"backPayer","ticketBack")+reimbursable(m,"cancelGoPayer","cancelGo")+reimbursable(m,"cancelBackPayer","cancelBack")+expenseSum(m,null);}
    String payer(JSONObject m,String key){return m.optString(key,"شخص");}

    void home(){
        if(AuthManager.required(this)){ loginScreen(null); return; }
        cleanOrphanAttachments();
        base("مدیریت مأموریت و هزینه‌ها");
        atHome=true; inWizard=false;
        final ArrayList<JSONObject> mine=new ArrayList<>(); for(JSONObject mm:data) if(isMine(mm)) mine.add(mm);
        TextView intro=tv("فرم مأموریت، محاسبات و روکش سند حسابداری",14); intro.setTextColor(muted); intro.setPadding(dp(4),dp(0),dp(4),dp(12)); box.addView(intro);
        if(AuthManager.isVerified(this)){
            LinearLayout ac=new LinearLayout(this); ac.setOrientation(LinearLayout.HORIZONTAL); ac.setGravity(Gravity.CENTER_VERTICAL); ac.setPadding(dp(12),dp(8),dp(8),dp(8));
            ac.setBackground(shape(card,14,border)); ac.setLayoutDirection(View.LAYOUT_DIRECTION_RTL);
            TextView at=tv("کاربر تأییدشده: "+AuthManager.name(this)+"\n"+AuthManager.email(this),13); at.setTextColor(muted);
            Button lo=secondary("خروج"); lo.setTextSize(13); lo.setMinHeight(dp(44)); lo.setOnClickListener(v->logout());
            ac.addView(at,new LinearLayout.LayoutParams(0,-2,1)); ac.addView(lo,new LinearLayout.LayoutParams(dp(72),dp(48)));
            box.addView(ac,new LinearLayout.LayoutParams(-1,-2));
            Space acSp=new Space(this); box.addView(acSp,new LinearLayout.LayoutParams(dp(1),dp(8)));
        }

        Button mode=secondary(darkMode?"تغییر به حالت روشن":"تغییر به حالت تاریک"); mode.setOnClickListener(v->toggleDarkMode()); box.addView(mode);
        Space modeSp=new Space(this); box.addView(modeSp,new LinearLayout.LayoutParams(dp(1),dp(8)));

        Button bk=secondary("پشتیبان‌گیری و بازیابی اطلاعات"); bk.setOnClickListener(v->backupScreen()); box.addView(bk);
        Space bkSp=new Space(this); box.addView(bkSp,new LinearLayout.LayoutParams(dp(1),dp(8)));
        if(prefs().getString(BackupManager.PREF_TREE,null)==null && !data.isEmpty()){
            LinearLayout warn=new LinearLayout(this); warn.setPadding(dp(14),dp(10),dp(14),dp(10)); warn.setBackground(shape(card,14,red)); warn.setLayoutDirection(View.LAYOUT_DIRECTION_RTL);
            TextView wt=tv("هشدار: اطلاعات مأموریت‌ها فقط داخل برنامه است و با حذف برنامه از بین می‌رود. برای محافظت از آن‌ها، پشتیبان‌گیری را فعال کنید.",14); wt.setTextColor(red); warn.addView(wt);
            warn.setOnClickListener(v->backupScreen()); box.addView(warn,new LinearLayout.LayoutParams(-1,-2));
            Space wSp=new Space(this); box.addView(wSp,new LinearLayout.LayoutParams(dp(1),dp(8)));
        }

        Button sg=secondary("امضای من (عکس امضا برای PDF)"); sg.setOnClickListener(v->signatureScreen()); box.addView(sg);
        Space sgSp=new Space(this); box.addView(sgSp,new LinearLayout.LayoutParams(dp(1),dp(8)));

        Button dash=secondary("داشبورد: مجموع روزها، تعطیلی‌ها و هزینه‌ها"); dash.setOnClickListener(v->dashboardScreen()); box.addView(dash);
        Space dashSp=new Space(this); box.addView(dashSp,new LinearLayout.LayoutParams(dp(1),dp(8)));

        Button n=bt("＋  ثبت مأموریت جدید"); n.setOnClickListener(v->{cur=new JSONObject();try{cur.put("expenses",new JSONArray());}catch(Exception e){}edit();}); box.addView(n);
        Space sp=new Space(this); box.addView(sp,new LinearLayout.LayoutParams(dp(1),dp(12)));

        TextView count=tv("مأموریت‌های ثبت‌شده  ("+mine.size()+")",17); count.setTypeface(Typeface.DEFAULT,Typeface.BOLD); box.addView(count);
        Space sp2=new Space(this); box.addView(sp2,new LinearLayout.LayoutParams(dp(1),dp(6)));

        if(mine.isEmpty()){
            LinearLayout empty=new LinearLayout(this); empty.setGravity(Gravity.CENTER); empty.setPadding(dp(20),dp(30),dp(20),dp(30)); empty.setBackground(shape(card,18,border));
            TextView e=tv("هنوز مأموریتی ثبت نشده است\nبرای شروع، «ثبت مأموریت جدید» را بزنید.",15); e.setGravity(Gravity.CENTER); e.setTextColor(muted); empty.addView(e); box.addView(empty);
        } else {
            for(JSONObject m:mine){
                LinearLayout c=new LinearLayout(this); c.setOrientation(LinearLayout.VERTICAL); c.setPadding(dp(16),dp(12),dp(16),dp(12)); c.setBackground(shape(card,16,border));
                TextView a=tv("فرم "+(m.optString("form").isEmpty()?"بدون شماره":m.optString("form"))+" — "+m.optString("subject","بدون موضوع"),18); a.setTypeface(Typeface.DEFAULT,Typeface.BOLD);
                TextView b=tv("شماره فرم: "+(m.optString("form").isEmpty()?"—":m.optString("form"))+"    |    مقصد: "+m.optString("destination","")+"    |    کارشناس: "+m.optString("person",""),15); b.setTextColor(muted);
                TextView z=tv("جمع قابل پرداخت: "+money(total(m))+" ریال",14); z.setTextColor(green); z.setTypeface(Typeface.DEFAULT,Typeface.BOLD);
                c.addView(a); c.addView(b); c.addView(z);
                final TextView rs=tv("",14); rs.setTypeface(Typeface.DEFAULT,Typeface.BOLD);
                final CheckBox rc=new CheckBox(this); rc.setText("هزینهٔ این مأموریت را دریافت کرده‌ام"); rc.setTypeface(Typeface.create("tahoma",Typeface.NORMAL)); rc.setTextColor(text); rc.setTextSize(15);
                rc.setChecked(isReceived(m));
                rs.setText(isReceived(m)?"دریافت شده":"هنوز دریافت نشده"); rs.setTextColor(isReceived(m)?green:RECEIVED_PENDING);
                rc.setOnCheckedChangeListener((bv,on)->{
                    try{ m.put("received",on); }catch(Exception ignored){}
                    rs.setText(on?"دریافت شده":"هنوز دریافت نشده"); rs.setTextColor(on?green:RECEIVED_PENDING);
                    save();
                });
                c.addView(rs); c.addView(rc);
                c.setOnClickListener(v->{cur=m;edit();}); box.addView(c);
                Space q=new Space(this); box.addView(q,new LinearLayout.LayoutParams(dp(1),dp(8)));
            }
        }
    }

    int index(String[] a,String s){for(int i=0;i<a.length;i++)if(a[i].equals(s))return i;return 0;}

    void edit(){
        base(cur.length()==0?"ثبت مأموریت جدید":"ویرایش مأموریت");

        EditText form=ed("شماره فرم"),service=ed("شماره سرویس"),subject=ed("موضوع"),dest=ed("مقصد"),start=ed("تاریخ شروع"),end=ed("تاریخ پایان"),startTime=ed("زمان شروع"),endTime=ed("زمان پایان"),days=ed("تعداد روز"),holiday=ed("تعداد روز تعطیل");
        EditText hotel=ed("مبلغ هتل"),go=ed("مبلغ بلیط رفت"),back=ed("مبلغ بلیط برگشت"),cancelGo=ed("مبلغ کنسلی رفت"),cancelBack=ed("مبلغ کنسلی برگشت"),goNo=ed("شماره بلیط رفت"),backNo=ed("شماره بلیط برگشت");
        Spinner ps=spinner(people),ds=spinner(devices),hp=spinner(payers),gp=spinner(payers),bp=spinner(payers),cgp=spinner(payers),cbp=spinner(payers);

        form.setText(cur.optString("form"));service.setText(cur.optString("service"));subject.setText(cur.optString("subject"));dest.setText(cur.optString("destination"));start.setText(cur.optString("start"));end.setText(cur.optString("end"));startTime.setText(cur.optString("startTime"));endTime.setText(cur.optString("endTime"));
        attachDatePicker(start); attachDatePicker(end);
        days.setText(String.valueOf(cur.optDouble("days",1))); holiday.setText(String.valueOf(cur.optDouble("holiday",0))); hotel.setText(String.valueOf(cur.optDouble("hotel",0)));go.setText(String.valueOf(cur.optDouble("ticketGo",0)));back.setText(String.valueOf(cur.optDouble("ticketBack",0)));cancelGo.setText(String.valueOf(cur.optDouble("cancelGo",0)));cancelBack.setText(String.valueOf(cur.optDouble("cancelBack",0)));goNo.setText(cur.optString("goNo"));backNo.setText(cur.optString("backNo"));
        ps.setSelection(index(people,cur.optString("person")));ds.setSelection(index(devices,cur.optString("device")));hp.setSelection(index(payers,payer(cur,"hotelPayer")));gp.setSelection(index(payers,payer(cur,"goPayer")));bp.setSelection(index(payers,payer(cur,"backPayer")));cgp.setSelection(index(payers,payer(cur,"cancelGoPayer")));cbp.setSelection(index(payers,payer(cur,"cancelBackPayer")));

        LinearLayout s1=section("اطلاعات اصلی مأموریت");
        LinearLayout r=row(); add2(r,"شماره فرم",form,"شماره سرویس",service);s1.addView(r);
        r=row(); add2(r,"نام کارشناس",ps,"دستگاه",ds);s1.addView(r);
        s1.addView(field("موضوع",subject)); s1.addView(field("مقصد",dest));
        r=row(); add2(r,"تاریخ شروع",start,"تاریخ پایان",end);s1.addView(r);
        r=row(); add2(r,"زمان شروع",startTime,"زمان پایان",endTime);s1.addView(r);
        r=row(); add2(r,"تعداد روز مأموریت",days,"تعداد روز تعطیل",holiday);s1.addView(r);

        LinearLayout s2=section("نوع مأموریت و محاسبه حق مأموریت");
        CheckBox suburb=new CheckBox(this); suburb.setText("مأموریت حومه تهران"); suburb.setTextSize(15); suburb.setChecked(cur.optBoolean("suburb",false)); suburb.setTextColor(text);
        s2.addView(suburb);
        TextView rule=tv("یک‌روزه: ۳۹,۰۰۰,۰۰۰  |  چندروزه: روزانه ۳۵,۰۰۰,۰۰۰  |  حومه: روزانه ۱۵,۰۰۰,۰۰۰  |  تعطیل: روزانه ۱۶,۰۰۰,۰۰۰ ریال",12); rule.setTextColor(muted); s2.addView(rule);

        LinearLayout s3=section("هتل، بلیط و کنسلی");
        r=row(); add2(r,"هزینه هتل",hotel,"پرداخت هتل توسط",hp);s3.addView(r);
        r=row(); add2(r,"بلیط رفت",go,"پرداخت بلیط رفت توسط",gp);s3.addView(r);
        r=row(); add2(r,"شماره بلیط رفت",goNo,"بلیط برگشت",back);s3.addView(r);
        r=row(); add2(r,"پرداخت بلیط برگشت توسط",bp,"شماره بلیط برگشت",backNo);s3.addView(r);
        r=row(); add2(r,"کنسلی بلیط رفت",cancelGo,"پرداخت کنسلی رفت توسط",cgp);s3.addView(r);
        r=row(); add2(r,"کنسلی بلیط برگشت",cancelBack,"پرداخت کنسلی برگشت توسط",cbp);s3.addView(r);

        LinearLayout s4=section("ریز هزینه‌ها");
        LinearLayout exList=new LinearLayout(this);exList.setOrientation(LinearLayout.VERTICAL);s4.addView(exList);
        TextView sum=tv("جمع قابل پرداخت: "+money(total(cur))+" ریال",18);sum.setTextColor(green);sum.setTypeface(Typeface.DEFAULT,Typeface.BOLD);sum.setGravity(Gravity.CENTER);sum.setPadding(dp(5),dp(14),dp(5),dp(14));s4.addView(sum);
        Button ex=bt("＋  افزودن ردیف هزینه");ex.setOnClickListener(v->expenseDialog(exList,sum));s4.addView(ex);render(exList,sum);

        LinearLayout actions=section("عملیات");
        Button save=bt("✓  ذخیره مأموریت"); save.setOnClickListener(v->{
            try{
                validate7(end.getText().toString());
                cur.put("form",form.getText().toString());cur.put("service",service.getText().toString());cur.put("person",ps.getSelectedItem().toString());cur.put("device",ds.getSelectedItem().toString());cur.put("subject",subject.getText().toString());cur.put("destination",dest.getText().toString());cur.put("start",start.getText().toString());cur.put("end",end.getText().toString());cur.put("startTime",startTime.getText().toString());cur.put("endTime",endTime.getText().toString());cur.put("days",num(days));cur.put("holiday",num(holiday));cur.put("suburb",suburb.isChecked());cur.put("hotel",num(hotel));cur.put("ticketGo",num(go));cur.put("ticketBack",num(back));cur.put("cancelGo",num(cancelGo));cur.put("cancelBack",num(cancelBack));cur.put("goNo",goNo.getText().toString());cur.put("backNo",backNo.getText().toString());cur.put("hotelPayer",hp.getSelectedItem().toString());cur.put("goPayer",gp.getSelectedItem().toString());cur.put("backPayer",bp.getSelectedItem().toString());cur.put("cancelGoPayer",cgp.getSelectedItem().toString());cur.put("cancelBackPayer",cbp.getSelectedItem().toString());
                if(!data.contains(cur))data.add(cur); save(); Toast.makeText(this,"مأموریت ذخیره شد",Toast.LENGTH_SHORT).show(); home();
            }catch(Exception e){toast(e.getMessage());}
        });
        Button pdf=secondary("تولید PDF با فرم رسمی"); pdf.setOnClickListener(v->pdf(cur));
        Button backBtn=secondary("‹  بازگشت"); backBtn.setOnClickListener(v->home());
        actions.addView(save); Space x=new Space(this);actions.addView(x,new LinearLayout.LayoutParams(dp(1),dp(6)));actions.addView(pdf);Space y=new Space(this);actions.addView(y,new LinearLayout.LayoutParams(dp(1),dp(6)));actions.addView(backBtn);
    }

    void expenseDialog(LinearLayout list,TextView sum){ expenseDialog(list,sum,-1); }

    String plainNumber(double v){ return v==Math.floor(v)?String.valueOf((long)v):String.valueOf(v); }

    /** idx < 0: add a new expense; idx >= 0: edit the expense at that position. */
    void expenseDialog(final LinearLayout list,final TextView sum,final int idx){
        JSONArray all=cur.optJSONArray("expenses");
        JSONObject old=(idx>=0&&all!=null)?all.optJSONObject(idx):null;
        LinearLayout l=new LinearLayout(this);l.setOrientation(LinearLayout.VERTICAL);l.setPadding(dp(10),dp(4),dp(10),dp(4));l.setBackgroundColor(bg);
        final Spinner cat=spinner(cats),ti=spinner(tehranItems); l.addView(field("نوع هزینه",cat));l.addView(field("شرح/مورد تهران",ti));
        final EditText date=ed("تاریخ"),desc=ed("شرح"),amount=ed("مبلغ"); final Spinner inv=spinner(new String[]{"دارد","ندارد"});
        attachDatePicker(date); l.addView(field("تاریخ",date));l.addView(field("شرح",desc));l.addView(field("فاکتور",inv));l.addView(field("مبلغ",amount));
        if(old!=null){
            cat.setSelection(index(cats,old.optString("category"))); ti.setSelection(index(tehranItems,old.optString("tehranItem")));
            date.setText(old.optString("date")); desc.setText(old.optString("desc")); inv.setSelection(hasInvoice(old)?0:1);
            amount.setText(moneyText(old.optDouble("amount",0)));
        }
        ti.setVisibility(cat.getSelectedItemPosition()==0?View.VISIBLE:View.GONE);
        cat.setOnItemSelectedListener(new android.widget.AdapterView.OnItemSelectedListener(){public void onItemSelected(android.widget.AdapterView<?> p,View v,int pos,long id){ti.setVisibility(pos==0?View.VISIBLE:View.GONE);}public void onNothingSelected(android.widget.AdapterView<?> p){}});
        ScrollView sv=new ScrollView(this); sv.addView(l);
        new AlertDialog.Builder(this).setTitle(idx>=0?"ویرایش هزینه":"افزودن هزینه").setView(sv).setNegativeButton("انصراف",null).setPositiveButton(idx>=0?"ذخیره تغییرات":"ثبت هزینه",(d,w)->{
            try{
                JSONArray a=cur.optJSONArray("expenses"); if(a==null){a=new JSONArray();cur.put("expenses",a);}
                JSONObject o=new JSONObject();o.put("category",cat.getSelectedItem().toString());o.put("tehranItem",ti.getSelectedItem().toString());o.put("date",date.getText().toString());o.put("desc",desc.getText().toString());o.put("hasInvoice",inv.getSelectedItemPosition()==0);o.put("amount",num(amount));
                if(idx>=0&&idx<a.length()) a.put(idx,o); else a.put(o);
                render(list,sum);
            }catch(Exception e){toast(e.getMessage());}
        }).show();
    }

    void render(final LinearLayout list,final TextView sum){
        list.removeAllViews(); final JSONArray a=cur.optJSONArray("expenses");
        if(a!=null) for(int i=0;i<a.length();i++){
            final int k=i; JSONObject o=a.optJSONObject(i); if(o==null) continue;
            LinearLayout r=new LinearLayout(this);r.setOrientation(LinearLayout.HORIZONTAL);r.setGravity(Gravity.CENTER_VERTICAL);r.setPadding(dp(8),dp(6),dp(8),dp(6));r.setBackground(shape(bg,12,border));r.setLayoutDirection(View.LAYOUT_DIRECTION_RTL);
            TextView t=tv((i+1)+"  "+o.optString("category")+"\n"+o.optString("desc")+"   |   "+money(o.optDouble("amount"))+" ریال   |   فاکتور "+(hasInvoice(o)?"دارد":"ندارد"),13);t.setTextColor(text);t.setLayoutDirection(View.LAYOUT_DIRECTION_RTL);
            Button edt=secondary("ویرایش");edt.setTextSize(13);edt.setMinHeight(dp(44));edt.setOnClickListener(v->expenseDialog(list,sum,k));
            Button del=secondary("حذف");del.setTextSize(13);del.setTextColor(red);del.setMinHeight(dp(44));
            del.setOnClickListener(v->new AlertDialog.Builder(this).setTitle("حذف هزینه").setMessage("این هزینه حذف شود؟").setNegativeButton("انصراف",null).setPositiveButton("حذف",(dd,ww)->{a.remove(k);render(list,sum);}).show());
            r.setOnClickListener(v->expenseDialog(list,sum,k));
            r.addView(t,new LinearLayout.LayoutParams(0,-2,1));
            LinearLayout.LayoutParams bp=new LinearLayout.LayoutParams(dp(72),dp(48)); bp.setMargins(dp(4),0,0,0);
            r.addView(edt,bp); r.addView(del,new LinearLayout.LayoutParams(dp(64),dp(48)));
            list.addView(r);Space sp=new Space(this);list.addView(sp,new LinearLayout.LayoutParams(dp(1),dp(6)));
        }
        sum.setText("جمع قابل پرداخت: "+money(total(cur))+" ریال");
    }

    void saveLocal(){try{JSONArray a=new JSONArray();for(JSONObject m:data)a.put(m);getPreferences(0).edit().putString("data",a.toString()).apply();}catch(Exception e){}}
    void save(){ saveLocal(); backupAuto(); }
    void load(){try{JSONArray a=new JSONArray(getPreferences(0).getString("data","[]"));for(int i=0;i<a.length();i++)data.add(a.getJSONObject(i));}catch(Exception e){}}
    // ---------- email login: verified once per device, then every entry belongs to that user ----------
    String authName(){ return AuthManager.isVerified(this)?AuthManager.name(this):null; }

    String normName(String s){
        if(s==null) return "";
        return s.replace('ي','ی').replace('ك','ک').replace("\u200c","").replaceAll("[\\s\\u200f\\u200e]+","").toLowerCase(Locale.ROOT);
    }
    boolean sameName(String a,String b){ return normName(a).equals(normName(b)); }

    /** Missions of other people are not shown or editable once a user is verified. */
    boolean isMine(JSONObject m){
        String me=authName(); if(me==null) return true;
        String p=m.optString("person","").trim();
        return p.isEmpty()||sameName(p,me);
    }

    android.os.CountDownTimer loginTimer;

    String loginError(JSONObject r){
        String e=r==null?"":r.optString("error","");
        switch(e){
            case "not_found": return "این ایمیل در فهرست پرسنل نیست. ایمیل سازمانی خود را وارد کنید.";
            case "inactive": return "حساب شما غیرفعال است. با مدیر سیستم تماس بگیرید.";
            case "rate_limited": return "درخواست کد بیش از حد مجاز شد. کمی بعد دوباره تلاش کنید.";
            case "mail_failed": return "ارسال ایمیل ناموفق بود. چند دقیقه بعد دوباره تلاش کنید.";
            case "expired": return "کد منقضی شده است. کد جدید بگیرید.";
            case "too_many": return "تعداد تلاش‌ها تمام شد. کد جدید بگیرید.";
            case "bad_code": return "کد اشتباه است. "+r.optInt("left",0)+" بار دیگر می‌توانید تلاش کنید.";
            default: return "خطای سرور. دوباره تلاش کنید.";
        }
    }

    void loginScreen(String notice){
        if(loginTimer!=null){ loginTimer.cancel(); loginTimer=null; }
        base("تأیید هویت");
        atHome=false; inWizard=false;
        TextView intro=tv("برای استفاده از برنامه، یک بار ایمیل سازمانی خود را تأیید کنید. این کار روی هر دستگاه فقط یک بار لازم است و بعد از آن فقط برای خودتان اطلاعات وارد می‌کنید.",14);
        intro.setTextColor(muted); intro.setPadding(dp(4),0,dp(4),dp(10)); box.addView(intro);
        if(notice!=null){ TextView nt=tv(notice,14); nt.setTextColor(red); nt.setPadding(dp(4),0,dp(4),dp(10)); box.addView(nt); }

        final LinearLayout c=section("ورود با ایمیل سازمانی");
        final EditText email=ed("ایمیل سازمانی");
        email.setInputType(android.text.InputType.TYPE_CLASS_TEXT|android.text.InputType.TYPE_TEXT_VARIATION_EMAIL_ADDRESS);
        email.setGravity(Gravity.LEFT|Gravity.CENTER_VERTICAL); email.setLayoutDirection(View.LAYOUT_DIRECTION_LTR);
        c.addView(field("ایمیل",email));
        final TextView msg=tv("",13); msg.setTextColor(muted); msg.setPadding(dp(4),dp(6),dp(4),dp(6));
        final Button send=bt("ارسال کد تأیید به ایمیل");

        final LinearLayout step2=new LinearLayout(this); step2.setOrientation(LinearLayout.VERTICAL); step2.setVisibility(View.GONE);
        final EditText code=ed("کد ۶ رقمی");
        code.setInputType(android.text.InputType.TYPE_CLASS_NUMBER); code.setFilters(new android.text.InputFilter[]{new android.text.InputFilter.LengthFilter(6)});
        code.setGravity(Gravity.CENTER); code.setTextSize(24); code.setLayoutDirection(View.LAYOUT_DIRECTION_LTR);
        step2.addView(field("کد تأیید",code));
        final Button verify=bt("تأیید و ورود");
        final Button resend=secondary("ارسال دوباره کد"); 
        final Button change=secondary("تغییر ایمیل");
        addBtn(step2,verify); addBtn(step2,resend); step2.addView(change,new LinearLayout.LayoutParams(-1,-2));

        c.addView(msg); addBtn(c,send); c.addView(step2,new LinearLayout.LayoutParams(-1,-2));

        final String[] pending={""};
        final Runnable[] cooldown={null};
        cooldown[0]=()->{
            if(loginTimer!=null) loginTimer.cancel();
            resend.setEnabled(false);
            loginTimer=new android.os.CountDownTimer(60000,1000){
                public void onTick(long ms){ resend.setText("ارسال دوباره کد ("+(ms/1000+1)+")"); }
                public void onFinish(){ resend.setText("ارسال دوباره کد"); resend.setEnabled(true); }
            }.start();
        };
        final Runnable[] doSend={null};
        doSend[0]=()->{
            final String em=AuthManager.normEmail(email.getText().toString());
            if(!android.util.Patterns.EMAIL_ADDRESS.matcher(em).matches()){ msg.setTextColor(red); msg.setText("ایمیل را درست وارد کنید."); return; }
            send.setEnabled(false); resend.setEnabled(false); msg.setTextColor(muted); msg.setText("در حال ارسال کد…");
            AuthManager.request(this,em,(res,net)->{
                send.setEnabled(true);
                if(net!=null||res==null){ resend.setEnabled(true); msg.setTextColor(red); msg.setText("اتصال به سرور برقرار نشد. اینترنت را بررسی کنید و دوباره تلاش کنید."); return; }
                if(res.optBoolean("ok")){
                    pending[0]=em; email.setEnabled(false); send.setVisibility(View.GONE); step2.setVisibility(View.VISIBLE);
                    msg.setTextColor(green); msg.setText("کد ۶ رقمی به "+em+" ارسال شد. اگر در صندوق ورودی نبود، پوشهٔ اسپم را هم نگاه کنید. کد تا ۱۰ دقیقه معتبر است.");
                    code.requestFocus(); cooldown[0].run();
                } else { resend.setEnabled(true); msg.setTextColor(red); msg.setText(loginError(res)); }
            });
        };
        send.setOnClickListener(v->doSend[0].run());
        resend.setOnClickListener(v->{ email.setEnabled(true); doSend[0].run(); });
        change.setOnClickListener(v->{ if(loginTimer!=null) loginTimer.cancel(); email.setEnabled(true); step2.setVisibility(View.GONE); send.setVisibility(View.VISIBLE); send.setEnabled(true); code.setText(""); msg.setText(""); });
        verify.setOnClickListener(v->{
            String cd=code.getText().toString().trim();
            if(cd.length()!=6){ msg.setTextColor(red); msg.setText("کد را ۶ رقمی وارد کنید."); return; }
            verify.setEnabled(false); msg.setTextColor(muted); msg.setText("در حال بررسی کد…");
            AuthManager.verify(this,pending[0],cd,(res,net)->{
                verify.setEnabled(true);
                if(net!=null||res==null){ msg.setTextColor(red); msg.setText("اتصال به سرور برقرار نشد. اینترنت را بررسی کنید و دوباره تلاش کنید."); return; }
                if(res.optBoolean("ok")){
                    if(loginTimer!=null){ loginTimer.cancel(); loginTimer=null; }
                    AuthManager.save(this,pending[0],res.optString("name",""),res.optString("token",""));
                    afterLogin();
                } else { msg.setTextColor(red); msg.setText(loginError(res)); }
            });
        });

        TextView foot=tv("کد تأیید فقط به ایمیل سازمانی ثبت‌شده در فهرست پرسنل ارسال می‌شود.",12); foot.setTextColor(muted); foot.setPadding(dp(4),dp(10),dp(4),dp(4)); box.addView(foot);
    }

    /** After a successful verification: take ownership of empty missions, offer to claim the others, then open the app. */
    void afterLogin(){
        final String me=authName();
        int others=0; boolean changed=false;
        for(JSONObject m:data){
            String p=m.optString("person","").trim();
            if(p.isEmpty()){ try{ m.put("person",me); changed=true; }catch(Exception ignored){} }
            else if(!sameName(p,me)) others++;
        }
        if(changed) save();
        home(); maybeAskRestore();
        if(others>0){
            final int n=others;
            new AlertDialog.Builder(this).setTitle("مأموریت‌های قبلی").setCancelable(false)
                .setMessage(n+" مأموریت قبلی روی این گوشی به نام کارشناس دیگری ثبت شده است. چون هر کاربر فقط برای خودش اطلاعات وارد می‌کند، می‌توانید آن‌ها را به نام خودتان ("+me+") تغییر دهید، یا بدون تغییر نگه دارید (دیگر نمایش داده نمی‌شوند).")
                .setPositiveButton("تغییر به نام من",(d,w)->{
                    for(JSONObject m:data){ if(!isMine(m)){ try{ m.put("person",me); }catch(Exception ignored){} } }
                    save(); home();
                })
                .setNegativeButton("نگه دار و پنهان کن",null).show();
        }
    }

    void logout(){
        new AlertDialog.Builder(this).setTitle("خروج از حساب").setMessage("با خروج، برای ورود دوباره باید ایمیل را دوباره با کد تأیید کنید. اطلاعات مأموریت‌ها پاک نمی‌شود.")
            .setNegativeButton("انصراف",null).setPositiveButton("خروج",(d,w)->{ AuthManager.clear(this); loginScreen(null); }).show();
    }

    /** If the server says this device is no longer allowed (e.g. employee removed), ask for verification again. */
    void startAuthCheck(){
        if(!AuthManager.isVerified(this)) return;
        AuthManager.check(this,(res,net)->{
            if(net==null&&res!=null&&!res.optBoolean("ok")&&"revoked".equals(res.optString("error"))){
                AuthManager.clear(this);
                loginScreen("دسترسی این دستگاه دیگر معتبر نیست. دوباره ایمیل خود را تأیید کنید.");
            }
        });
    }

    // ---------- signature image (per person, printed next to the name in the PDF) ----------
    static final int REQ_SIG=7104;
    Spinner sigSpinner; Runnable sigRefresh;

    SharedPreferences settings(){ return getSharedPreferences("mission_settings",0); }
    String sigPerson(){ return sigSpinner!=null&&sigSpinner.getSelectedItem()!=null?sigSpinner.getSelectedItem().toString():people[0]; }

    void signatureScreen(){
        base("امضای من");
        Button topBack=secondary("‹  بازگشت به صفحهٔ اصلی"); topBack.setOnClickListener(v->home()); box.addView(topBack);
        Space ts=new Space(this); box.addView(ts,new LinearLayout.LayoutParams(dp(1),dp(8)));

        LinearLayout c=section("امضای کدام کارشناس؟");
        sigSpinner=spinner(authName()!=null?new String[]{authName()}:people);
        if(authName()!=null) sigSpinner.setEnabled(false);
        String saved=settings().getString("sigPerson","");
        if(saved.isEmpty()){ for(String pn:people) if(SignatureStore.has(this,pn)){ saved=pn; break; } }
        sigSpinner.setSelection(index(people,saved));
        c.addView(field("کارشناس",sigSpinner));

        FrameLayout pv=new FrameLayout(this); pv.setBackground(shape(Color.WHITE,14,border));
        final ImageView iv=new ImageView(this); iv.setScaleType(ImageView.ScaleType.FIT_CENTER); iv.setPadding(dp(10),dp(10),dp(10),dp(10)); pv.addView(iv,new FrameLayout.LayoutParams(-1,-1));
        final TextView ph=tv("امضایی ثبت نشده است",14); ph.setTextColor(Color.GRAY); ph.setGravity(Gravity.CENTER); pv.addView(ph,new FrameLayout.LayoutParams(-1,-1));
        c.addView(pv,new LinearLayout.LayoutParams(-1,dp(150)));
        sigRefresh=()->{
            Bitmap b=SignatureStore.load(this,sigPerson());
            iv.setImageBitmap(b); ph.setVisibility(b==null?View.VISIBLE:View.GONE);
        };
        sigSpinner.setOnItemSelectedListener(new android.widget.AdapterView.OnItemSelectedListener(){
            public void onItemSelected(android.widget.AdapterView<?> p,View v,int pos,long id){ settings().edit().putString("sigPerson",sigPerson()).apply(); sigRefresh.run(); }
            public void onNothingSelected(android.widget.AdapterView<?> p){}
        });
        sigRefresh.run();

        LinearLayout a=section("عملیات");
        Button pick=bt("انتخاب عکس امضا"); pick.setOnClickListener(v->pickSignature()); addBtn(a,pick);
        Button rot=secondary("چرخاندن ۹۰ درجه"); rot.setOnClickListener(v->rotateSignature()); addBtn(a,rot);
        Button del=secondary("حذف امضا"); del.setTextColor(red);
        del.setOnClickListener(v->{
            if(!SignatureStore.has(this,sigPerson())){ msg("امضایی برای این کارشناس ثبت نشده است"); return; }
            new AlertDialog.Builder(this).setTitle("حذف امضا").setMessage("امضای "+sigPerson()+" حذف شود؟").setNegativeButton("انصراف",null)
                .setPositiveButton("حذف",(dd,ww)->{ SignatureStore.delete(this,sigPerson()); sigRefresh.run(); }).show();
        });
        addBtn(a,del);
        CheckBox show=new CheckBox(this); show.setText("چاپ امضا در خروجی PDF"); show.setTypeface(Typeface.create("tahoma",Typeface.NORMAL)); show.setTextColor(text); show.setTextSize(16);
        show.setChecked(SignatureStore.enabled(this)); show.setOnCheckedChangeListener((bv,on)->SignatureStore.setEnabled(this,on)); a.addView(show);

        TextView info=tv("امضای خود را با خودکار تیره روی کاغذ سفید بنویسید و با نور خوب از آن عکس بگیرید. برنامه سفیدی کاغذ را شفاف می‌کند و فقط خود امضا را نگه می‌دارد.\n\nدر PDF، امضا کنار نام همان کارشناس چاپ می‌شود (صفحه‌های ۱ تا ۳). برای هر کارشناس می‌توانید امضای جدا ثبت کنید؛ امضا فقط داخل برنامه ذخیره می‌شود و در فایل پشتیبان نیست.",13);
        info.setTextColor(muted); info.setPadding(dp(4),dp(10),dp(4),dp(4)); a.addView(info);
    }

    void pickSignature(){
        Intent i=new Intent(Intent.ACTION_OPEN_DOCUMENT); i.addCategory(Intent.CATEGORY_OPENABLE); i.setType("image/*");
        try{ startActivityForResult(i,REQ_SIG); }catch(Exception e){ msg("انتخاب عکس روی این گوشی ممکن نیست"); }
    }

    void importSignature(final Uri u){
        final String person=sigPerson();
        showBusy("در حال آماده‌سازی امضا…");
        new Thread(()->{
            String err=null;
            try{
                BitmapFactory.Options o=new BitmapFactory.Options(); o.inJustDecodeBounds=true;
                try(InputStream in=getContentResolver().openInputStream(u)){ BitmapFactory.decodeStream(in,null,o); }
                if(o.outWidth<=0) throw new Exception("bad");
                int ss=1; while(o.outWidth/ss>1600||o.outHeight/ss>1600) ss*=2;
                BitmapFactory.Options o2=new BitmapFactory.Options(); o2.inSampleSize=ss;
                Bitmap bmp;
                try(InputStream in=getContentResolver().openInputStream(u)){ bmp=BitmapFactory.decodeStream(in,null,o2); }
                if(bmp==null) throw new Exception("bad");
                int rot=0;
                try(InputStream in=getContentResolver().openInputStream(u)){
                    int ori=new android.media.ExifInterface(in).getAttributeInt(android.media.ExifInterface.TAG_ORIENTATION,1);
                    if(ori==6) rot=90; else if(ori==3) rot=180; else if(ori==8) rot=270;
                }catch(Exception ignored){}
                if(rot!=0){ Matrix mx=new Matrix(); mx.postRotate(rot); Bitmap r=Bitmap.createBitmap(bmp,0,0,bmp.getWidth(),bmp.getHeight(),mx,true); if(r!=bmp){ bmp.recycle(); bmp=r; } }
                Bitmap res=SignatureStore.process(bmp);
                bmp.recycle();
                if(res==null) err="امضایی در عکس پیدا نشد؛ عکس را روشن‌تر و روی کاغذ سفید بگیرید";
                else if(!SignatureStore.save(this,person,res)) err="ذخیرهٔ امضا ناموفق بود";
                else res.recycle();
            }catch(Exception e){ err="این عکس خوانده نشد"; }
            final String errF=err;
            runOnUiThread(()->{
                hideBusy();
                if(errF!=null) msg(errF); else msg("امضای "+person+" ذخیره شد");
                if(sigRefresh!=null) sigRefresh.run();
            });
        }).start();
    }

    void rotateSignature(){
        String person=sigPerson();
        Bitmap b=SignatureStore.load(this,person);
        if(b==null){ msg("امضایی برای این کارشناس ثبت نشده است"); return; }
        Matrix mx=new Matrix(); mx.postRotate(90);
        Bitmap r=Bitmap.createBitmap(b,0,0,b.getWidth(),b.getHeight(),mx,true);
        SignatureStore.save(this,person,r);
        if(sigRefresh!=null) sigRefresh.run();
    }

    // ---------- "expenses received" flag ----------
    boolean isReceived(JSONObject m){ return m.optBoolean("received",false); }
    int RECEIVED_PENDING=Color.parseColor("#D97706");

    // ---------- dashboard: totals of days, holidays, costs and mission pay ----------
    static final String[] MONTHS={"فروردین","اردیبهشت","خرداد","تیر","مرداد","شهریور","مهر","آبان","آذر","دی","بهمن","اسفند"};

    /** Jalali y/m/d of a stored date (yyyy/MM/dd or dd/MM/yyyy); null if it cannot be read. */
    int[] ymd(String raw){
        try{
            String[] p=normDigits(raw).trim().replace("-","/").split("/");
            if(p.length!=3) return null;
            int a=Integer.parseInt(p[0].trim()),b=Integer.parseInt(p[1].trim()),c=Integer.parseInt(p[2].trim());
            int y,m,d;
            if(p[0].trim().length()==4){y=a;m=b;d=c;} else if(p[2].trim().length()==4){y=c;m=b;d=a;} else return null;
            if(m<1||m>12) return null;
            return new int[]{y,m,d};
        }catch(Exception e){ return null; }
    }

    int[] missionDate(JSONObject m){ int[] d=ymd(m.optString("start","")); return d!=null?d:ymd(m.optString("end","")); }

    LinearLayout statCard(String label,String value,int valueColor){
        LinearLayout c=new LinearLayout(this); c.setOrientation(LinearLayout.VERTICAL); c.setPadding(dp(14),dp(12),dp(14),dp(12));
        c.setBackground(shape(card,16,border)); c.setLayoutDirection(View.LAYOUT_DIRECTION_RTL);
        TextView l=tv(label,13); l.setTextColor(muted);
        TextView v=tv(value,18); v.setTypeface(Typeface.DEFAULT,Typeface.BOLD); v.setTextColor(valueColor);
        c.addView(l); c.addView(v); return c;
    }

    void addStatRow(LinearLayout parent,View... cards){
        LinearLayout row=new LinearLayout(this); row.setOrientation(LinearLayout.HORIZONTAL); row.setLayoutDirection(View.LAYOUT_DIRECTION_RTL);
        for(View c:cards){ LinearLayout.LayoutParams lp=new LinearLayout.LayoutParams(0,-2,1); lp.setMargins(dp(4),dp(4),dp(4),dp(4)); row.addView(c,lp); }
        parent.addView(row,new LinearLayout.LayoutParams(-1,-2));
    }

    void dashboardScreen(){
        base("داشبورد");
        Button topBack=secondary("‹  بازگشت به صفحهٔ اصلی"); topBack.setOnClickListener(v->home()); box.addView(topBack);
        Space topSp=new Space(this); box.addView(topSp,new LinearLayout.LayoutParams(dp(1),dp(8)));
        TreeSet<Integer> years=new TreeSet<>(java.util.Collections.reverseOrder());
        LinkedHashSet<String> persons=new LinkedHashSet<>();
        for(JSONObject m:data){ if(!isMine(m)) continue; int[] d=missionDate(m); if(d!=null) years.add(d[0]); String pn=m.optString("person","").trim(); if(!pn.isEmpty()) persons.add(pn); }
        final ArrayList<String> yearOpts=new ArrayList<>(); yearOpts.add("همه سال‌ها"); for(int y:years) yearOpts.add(String.valueOf(y));
        final ArrayList<String> monthOpts=new ArrayList<>(); monthOpts.add("همه ماه‌ها"); for(String mn:MONTHS) monthOpts.add(mn);
        final ArrayList<String> personOpts=new ArrayList<>(); personOpts.add("همه"); personOpts.addAll(persons);

        LinearLayout f=section("بازهٔ نمایش");
        final Spinner ysp=spinner(yearOpts.toArray(new String[0])), msp=spinner(monthOpts.toArray(new String[0])), psp=spinner(personOpts.toArray(new String[0]));
        final Spinner rsp=spinner(new String[]{"همه","دریافت‌شده","دریافت‌نشده"});
        f.addView(field("سال",ysp)); f.addView(field("ماه",msp)); f.addView(field("وضعیت دریافت",rsp));
        if(persons.size()>1) f.addView(field("کارشناس",psp));
        TextView note=tv("بازه بر اساس تاریخ شروع مأموریت است. مأموریت‌های بدون تاریخ فقط در «همه سال‌ها» حساب می‌شوند.",12); note.setTextColor(muted); note.setPadding(dp(4),dp(6),dp(4),0); f.addView(note);

        final LinearLayout out=new LinearLayout(this); out.setOrientation(LinearLayout.VERTICAL);
        box.addView(out,new LinearLayout.LayoutParams(-1,-2));
        Space bs=new Space(this); box.addView(bs,new LinearLayout.LayoutParams(dp(1),dp(8)));
        Button back=secondary("‹  بازگشت"); back.setOnClickListener(v->home()); box.addView(back);

        android.widget.AdapterView.OnItemSelectedListener l=new android.widget.AdapterView.OnItemSelectedListener(){
            public void onItemSelected(android.widget.AdapterView<?> p,View v,int pos,long id){
                String y=ysp.getSelectedItemPosition()==0?null:yearOpts.get(ysp.getSelectedItemPosition());
                String pn=persons.size()>1&&psp.getSelectedItemPosition()>0?personOpts.get(psp.getSelectedItemPosition()):null;
                renderDashboard(out,y,msp.getSelectedItemPosition(),pn,rsp.getSelectedItemPosition());
            }
            public void onNothingSelected(android.widget.AdapterView<?> p){}
        };
        ysp.setOnItemSelectedListener(l); msp.setOnItemSelectedListener(l); psp.setOnItemSelectedListener(l); rsp.setOnItemSelectedListener(l);
        renderDashboard(out,null,0,null,0);
    }

    /** yearStr == null: all years; month 0: all months; person == null: everyone. */
    void renderDashboard(LinearLayout out,String yearStr,int month,String person,int recv){
        out.removeAllViews();
        ArrayList<JSONObject> sel=new ArrayList<>();
        for(JSONObject m:data){
            if(!isMine(m)) continue;
            if(person!=null&&!person.equals(m.optString("person","").trim())) continue;
            if(recv==1&&!isReceived(m)) continue; if(recv==2&&isReceived(m)) continue;
            int[] d=missionDate(m);
            if(yearStr!=null||month>0){
                if(d==null) continue;
                if(yearStr!=null&&d[0]!=Integer.parseInt(yearStr)) continue;
                if(month>0&&d[1]!=month) continue;
            }
            sel.add(m);
        }
        if(sel.isEmpty()){
            LinearLayout e=new LinearLayout(this); e.setGravity(Gravity.CENTER); e.setPadding(dp(20),dp(30),dp(20),dp(30)); e.setBackground(shape(card,18,border));
            TextView t=tv("در این بازه مأموریتی ثبت نشده است.",15); t.setTextColor(muted); t.setGravity(Gravity.CENTER); e.addView(t);
            out.addView(e); return;
        }
        double days=0,hol=0,pay=0,hotel=0,air=0,cancel=0,expAll=0,mine=0,tot=0; double recvTot=0,pendTot=0; int nRecv=0,nPend=0;
        double[] catSum=new double[cats.length];
        for(JSONObject m:sel){
            days+=m.optDouble("days",1); hol+=m.optDouble("holiday",0); pay+=missionPay(m);
            hotel+=m.optDouble("hotel",0); air+=m.optDouble("ticketGo",0)+m.optDouble("ticketBack",0); cancel+=m.optDouble("cancelGo",0)+m.optDouble("cancelBack",0);
            double ex=expenseSum(m,null); expAll+=ex;
            mine+=reimbursable(m,"hotelPayer","hotel")+reimbursable(m,"goPayer","ticketGo")+reimbursable(m,"backPayer","ticketBack")+reimbursable(m,"cancelGoPayer","cancelGo")+reimbursable(m,"cancelBackPayer","cancelBack")+ex;
            tot+=total(m);
            if(isReceived(m)){ recvTot+=total(m); nRecv++; } else { pendTot+=total(m); nPend++; }
            for(int i=0;i<cats.length;i++) catSum[i]+=expenseSum(m,cats[i]);
        }
        double allCost=hotel+air+cancel+expAll;

        LinearLayout g=new LinearLayout(this); g.setOrientation(LinearLayout.VERTICAL);
        addStatRow(g,statCard("تعداد مأموریت",String.valueOf(sel.size()),text),statCard("مجموع روزهای مأموریت",plainNumber(days)+" روز",text));
        addStatRow(g,statCard("مجموع روزهای تعطیل",plainNumber(hol)+" روز",text),statCard("حق مأموریت (ریال)",money(pay),green));
        addStatRow(g,statCard("مجموع هزینه‌ها (ریال)",money(allCost),text));
        addStatRow(g,statCard("جمع کل قابل پرداخت (ریال)\nحق مأموریت + هزینه‌های پرداخت‌شده توسط خودم",money(tot),green));
        addStatRow(g,statCard("دریافت‌شده ("+nRecv+" مأموریت)",money(recvTot)+" ریال",green),statCard("در انتظار دریافت ("+nPend+" مأموریت)",money(pendTot)+" ریال",RECEIVED_PENDING));
        out.addView(g,new LinearLayout.LayoutParams(-1,-2));

        Space sp=new Space(this); out.addView(sp,new LinearLayout.LayoutParams(dp(1),dp(6)));
        LinearLayout br=section("ریز هزینه‌ها (ریال)");
        String[][] rows={{"هتل",money(hotel)},{"بلیط هواپیما",money(air)},{"کنسلی بلیط",money(cancel)}};
        for(String[] r:rows) br.addView(dashLine(r[0],r[1]));
        for(int i=0;i<cats.length;i++) if(catSum[i]>0) br.addView(dashLine(cats[i],money(catSum[i])));
        br.addView(dashLine("پرداخت‌شده توسط خودم (قابل بازپرداخت)",money(mine)));
        br.addView(dashLine("پرداخت‌شده توسط شرکت",money(Math.max(0,allCost-mine))));

        // chart: per month of the chosen year, or per year when all years are shown
        if(month==0){
            LinkedHashMap<String,Double> buckets=new LinkedHashMap<>();
            if(yearStr!=null){ for(int i=0;i<12;i++) buckets.put(MONTHS[i],0.0); }
            else { TreeSet<Integer> ys=new TreeSet<>(); for(JSONObject m:sel){ int[] d=missionDate(m); if(d!=null) ys.add(d[0]); } for(int y:ys) buckets.put(String.valueOf(y),0.0); }
            for(JSONObject m:sel){
                int[] d=missionDate(m); if(d==null) continue;
                String k=yearStr!=null?MONTHS[d[1]-1]:String.valueOf(d[0]);
                if(buckets.containsKey(k)) buckets.put(k,buckets.get(k)+total(m));
            }
            if(buckets.size()>1||(buckets.size()==1&&yearStr!=null)){
                Space sp2=new Space(this); out.addView(sp2,new LinearLayout.LayoutParams(dp(1),dp(6)));
                LinearLayout ch=section(yearStr!=null?"جمع کل قابل پرداخت در ماه‌های سال "+yearStr:"جمع کل قابل پرداخت در هر سال");
                double max=0; for(double v:buckets.values()) max=Math.max(max,v);
                LinearLayout bars=new LinearLayout(this); bars.setOrientation(LinearLayout.HORIZONTAL); bars.setLayoutDirection(View.LAYOUT_DIRECTION_RTL); bars.setGravity(Gravity.BOTTOM);
                int bi=0;
                for(java.util.Map.Entry<String,Double> en:buckets.entrySet()){
                    bi++;
                    final String label=en.getKey(); final double v=en.getValue();
                    LinearLayout col=new LinearLayout(this); col.setOrientation(LinearLayout.VERTICAL); col.setGravity(Gravity.BOTTOM|Gravity.CENTER_HORIZONTAL);
                    View bar=new View(this); bar.setBackground(shape(v>0?green:border,4,v>0?green:border));
                    int h=max<=0?dp(2):Math.max(dp(2),(int)Math.round(dp(110)*v/max));
                    col.addView(bar,new LinearLayout.LayoutParams(dp(14),h));
                    TextView lb=tv(yearStr!=null?String.valueOf(bi):label,10); lb.setGravity(Gravity.CENTER); lb.setTextColor(muted); lb.setSingleLine(true);
                    col.addView(lb,new LinearLayout.LayoutParams(-2,-2));
                    col.setOnClickListener(x->msg(label+": "+money(v)+" ریال"));
                    bars.addView(col,new LinearLayout.LayoutParams(0,dp(134),1));
                }
                ch.addView(bars,new LinearLayout.LayoutParams(-1,-2));
                TextView hint=tv(yearStr!=null?"شمارهٔ زیر هر ستون، شمارهٔ ماه است. برای دیدن مبلغ، روی ستون بزنید.":"برای دیدن مبلغ هر ستون، روی آن بزنید.",12); hint.setTextColor(muted); hint.setPadding(dp(4),dp(6),dp(4),0); ch.addView(hint);
            }
        }
    }

    View dashLine(String label,String value){
        LinearLayout r=new LinearLayout(this); r.setOrientation(LinearLayout.HORIZONTAL); r.setLayoutDirection(View.LAYOUT_DIRECTION_RTL); r.setPadding(dp(4),dp(6),dp(4),dp(6));
        TextView a=tv(label,14); a.setTextColor(muted); TextView b=tv(value,15); b.setTypeface(Typeface.DEFAULT,Typeface.BOLD); b.setGravity(Gravity.LEFT);
        r.addView(a,new LinearLayout.LayoutParams(0,-2,1)); r.addView(b,new LinearLayout.LayoutParams(-2,-2));
        return r;
    }

    // ---------- Backup / restore (survives uninstall) ----------
    static final int REQ_TREE=7101, REQ_RESTORE=7102;
    static final java.util.concurrent.ExecutorService BK=java.util.concurrent.Executors.newSingleThreadExecutor();
    LinearLayout backupBox;

    SharedPreferences prefs(){ return getPreferences(0); }

    String stamp(){
        Calendar c=Calendar.getInstance();
        int[] j=gregorianToJalali(c.get(Calendar.YEAR),c.get(Calendar.MONTH)+1,c.get(Calendar.DAY_OF_MONTH));
        if(j==null) j=new int[]{c.get(Calendar.YEAR),c.get(Calendar.MONTH)+1,c.get(Calendar.DAY_OF_MONTH)};
        return String.format(Locale.US,"%04d/%02d/%02d  %02d:%02d",j[0],j[1],j[2],c.get(Calendar.HOUR_OF_DAY),c.get(Calendar.MINUTE));
    }

    void msg(String s){ Toast.makeText(this,s,Toast.LENGTH_LONG).show(); }

    /** Called from save(): silently rewrites the backup file if a folder was chosen. */
    void backupAuto(){
        final SharedPreferences p=prefs(); String t=p.getString(BackupManager.PREF_TREE,null); if(t==null)return;
        final String json=BackupManager.buildJson(data); if(json==null)return;
        final Context app=getApplicationContext(); final Uri tree=Uri.parse(t); final String when=stamp();
        BK.execute(()->{
            boolean ok=BackupManager.write(app,tree,json);
            SharedPreferences.Editor e=p.edit().putBoolean(BackupManager.PREF_ERR,!ok);
            if(ok) e.putString(BackupManager.PREF_LAST,when);
            e.apply();
        });
    }

    void backupNow(){
        final SharedPreferences p=prefs(); String t=p.getString(BackupManager.PREF_TREE,null);
        if(t==null){ pickFolder(); return; }
        final String json=BackupManager.buildJson(data); final Context app=getApplicationContext(); final Uri tree=Uri.parse(t); final String when=stamp();
        BK.execute(()->{
            boolean ok=BackupManager.write(app,tree,json);
            SharedPreferences.Editor e=p.edit().putBoolean(BackupManager.PREF_ERR,!ok);
            if(ok) e.putString(BackupManager.PREF_LAST,when);
            e.apply();
            runOnUiThread(()->{
                msg(ok?"پشتیبان ذخیره شد":"پشتیبان‌گیری ناموفق بود؛ پوشه را دوباره انتخاب کنید");
                if(box==backupBox) backupScreen();
            });
        });
    }

    void pickFolder(){
        Intent i=new Intent(Intent.ACTION_OPEN_DOCUMENT_TREE);
        i.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION|Intent.FLAG_GRANT_WRITE_URI_PERMISSION|Intent.FLAG_GRANT_PERSISTABLE_URI_PERMISSION|Intent.FLAG_GRANT_PREFIX_URI_PERMISSION);
        try{ startActivityForResult(i,REQ_TREE); }catch(Exception e){ msg("انتخاب پوشه روی این گوشی ممکن نیست"); }
    }

    void pickRestoreFile(){
        Intent i=new Intent(Intent.ACTION_OPEN_DOCUMENT); i.addCategory(Intent.CATEGORY_OPENABLE); i.setType("*/*");
        try{ startActivityForResult(i,REQ_RESTORE); }catch(Exception e){ msg("انتخاب فایل روی این گوشی ممکن نیست"); }
    }

    @Override protected void onActivityResult(int req,int res,Intent d){
        super.onActivityResult(req,res,d);
        if(req==REQ_ATTACH){
            if(res==RESULT_OK&&d!=null){
                ArrayList<Uri> picked=new ArrayList<>();
                ClipData cd=d.getClipData();
                if(cd!=null){ for(int i=0;i<cd.getItemCount();i++){ Uri u=cd.getItemAt(i).getUri(); if(u!=null) picked.add(u); } }
                else if(d.getData()!=null) picked.add(d.getData());
                importAttachments(picked);
            }
            return;
        }
        if(res!=RESULT_OK||d==null||d.getData()==null) return;
        Uri u=d.getData();
        if(req==REQ_TREE){
            try{ getContentResolver().takePersistableUriPermission(u,Intent.FLAG_GRANT_READ_URI_PERMISSION|Intent.FLAG_GRANT_WRITE_URI_PERMISSION); }catch(Exception e){ msg("دسترسی دائمی به این پوشه داده نشد؛ پوشهٔ دیگری انتخاب کنید"); return; }
            prefs().edit().putString(BackupManager.PREF_TREE,u.toString()).putBoolean(BackupManager.PREF_ERR,false).apply();
            Uri existing=BackupManager.findBackup(this,u);
            if(existing!=null){
                JSONArray a=BackupManager.parse(BackupManager.read(this,existing));
                if(a!=null && a.length()>0){ askRestore(a,true); return; }
            }
            backupNow();
        } else if(req==REQ_SIG){
            importSignature(u);
        } else if(req==REQ_RESTORE){
            JSONArray a=BackupManager.parse(BackupManager.read(this,u));
            if(a==null){ msg("این فایل، پشتیبان معتبر مأموریت‌ها نیست"); return; }
            askRestore(a,false);
        }
    }

    void applyRestore(JSONArray a,boolean replace){
        if(replace) data.clear();
        java.util.HashSet<String> have=new java.util.HashSet<>(); for(JSONObject m:data) have.add(m.toString());
        int added=0;
        int skipped=0;
        for(int i=0;i<a.length();i++){
            JSONObject m=a.optJSONObject(i); if(m==null) continue;
            if(!have.add(m.toString())) continue;
            if(formExists(m.optString("form",""),null)){ skipped++; continue; }
            data.add(m); added++;
        }
        save();
        msg("بازیابی انجام شد ("+added+" مأموریت)"+(skipped>0?"؛ "+skipped+" مأموریت با شمارهٔ فرم تکراری نادیده گرفته شد":""));
        home();
    }

    void askRestore(final JSONArray a,final boolean fromFolder){
        String head="در فایل پشتیبان "+a.length()+" مأموریت پیدا شد.";
        if(data.isEmpty()){
            String m=head+"\nبازیابی شود؟"+(fromFolder?"\n\nاگر بازیابی نکنید، با اولین ذخیرهٔ مأموریت، پشتیبان قدیمی در این پوشه بازنویسی می‌شود.":"");
            new AlertDialog.Builder(this).setTitle("بازیابی اطلاعات").setMessage(m)
                .setPositiveButton("بازیابی",(d,w)->applyRestore(a,true))
                .setNegativeButton(fromFolder?"نادیده گرفتن":"انصراف",(d,w)->{ if(fromFolder) backupNow(); })
                .show();
        } else {
            String m=head+"\nالان "+data.size()+" مأموریت هم داخل برنامه هست."+(fromFolder?"\n\nاگر «نادیده گرفتن» را بزنید، پشتیبان قدیمی بازنویسی می‌شود.":"");
            new AlertDialog.Builder(this).setTitle("بازیابی اطلاعات").setMessage(m)
                .setPositiveButton("افزودن به موارد فعلی",(d,w)->applyRestore(a,false))
                .setNeutralButton("جایگزین کردن همه",(d,w)->applyRestore(a,true))
                .setNegativeButton(fromFolder?"نادیده گرفتن":"انصراف",(d,w)->{ if(fromFolder) backupNow(); })
                .show();
        }
    }

    /** On a fresh install (no data yet) offer a one-time restore from a previous backup. */
    void maybeAskRestore(){
        SharedPreferences p=prefs();
        if(!data.isEmpty()||p.getBoolean(BackupManager.PREF_ASKED,false)) return;
        p.edit().putBoolean(BackupManager.PREF_ASKED,true).apply();
        new AlertDialog.Builder(this).setTitle("بازیابی اطلاعات قبلی؟")
            .setMessage("اگر قبلاً از مأموریت‌ها پشتیبان گرفته‌اید (مثلاً قبل از حذف برنامه)، می‌توانید فایل پشتیبان را انتخاب و بازیابی کنید.\n\nبعداً هم از «پشتیبان‌گیری و بازیابی اطلاعات» در صفحهٔ اصلی می‌شود.")
            .setPositiveButton("انتخاب فایل پشتیبان",(d,w)->pickRestoreFile())
            .setNegativeButton("شروع بدون اطلاعات",null).show();
    }

    void confirmDeleteAll(){
        final boolean hasTree=prefs().getString(BackupManager.PREF_TREE,null)!=null;
        AlertDialog.Builder b=new AlertDialog.Builder(this).setTitle("حذف همهٔ اطلاعات")
            .setMessage("همهٔ مأموریت‌های داخل برنامه پاک می‌شود."+(hasTree?"\n\n• «فقط اطلاعات برنامه»: فایل پشتیبان در پوشهٔ شما می‌ماند و پشتیبان‌گیری خودکار متوقف می‌شود.\n• «اطلاعات و پشتیبان»: فایل پشتیبان هم حذف می‌شود.":"\n\nاین کار قابل بازگشت نیست."))
            .setNegativeButton("لغو",null);
        if(hasTree){
            b.setPositiveButton("فقط اطلاعات برنامه",(d,w)->{ data.clear(); saveLocal(); deleteAllAttachmentFiles(); prefs().edit().remove(BackupManager.PREF_TREE).remove(BackupManager.PREF_LAST).apply(); msg("اطلاعات برنامه حذف شد؛ فایل پشتیبان باقی ماند"); home(); });
            b.setNeutralButton("اطلاعات و پشتیبان",(d,w)->{
                final Uri tree=Uri.parse(prefs().getString(BackupManager.PREF_TREE,"")); final Context app=getApplicationContext();
                data.clear(); saveLocal(); deleteAllAttachmentFiles(); prefs().edit().remove(BackupManager.PREF_TREE).remove(BackupManager.PREF_LAST).apply();
                BK.execute(()->BackupManager.deleteBackup(app,tree));
                msg("اطلاعات و فایل پشتیبان حذف شد"); home();
            });
        } else {
            b.setPositiveButton("حذف",(d,w)->{ data.clear(); saveLocal(); deleteAllAttachmentFiles(); msg("اطلاعات حذف شد"); home(); });
        }
        b.show();
    }

    void backupScreen(){
        base("پشتیبان‌گیری و بازیابی"); backupBox=box;
        final SharedPreferences p=prefs();
        final boolean on=p.getString(BackupManager.PREF_TREE,null)!=null;
        String last=p.getString(BackupManager.PREF_LAST,"");
        LinearLayout c=section("وضعیت پشتیبان خودکار");
        String status;
        if(!on) status="غیرفعال — اطلاعات فقط داخل برنامه است";
        else if(p.getBoolean(BackupManager.PREF_ERR,false)) status="آخرین پشتیبان‌گیری ناموفق بود؛ پوشه را دوباره انتخاب کنید";
        else status="فعال"+(last.isEmpty()?"":"\nآخرین پشتیبان: "+last);
        TextView st=tv(status,16); st.setTypeface(Typeface.DEFAULT,Typeface.BOLD); st.setTextColor(on&&!p.getBoolean(BackupManager.PREF_ERR,false)?green:red); c.addView(st);
        TextView info=tv("اطلاعات مأموریت‌ها داخل حافظهٔ خصوصی برنامه ذخیره می‌شود و با حذف برنامه پاک می‌شود. با انتخاب یک پوشه (مثلاً پوشهٔ Documents یا یک پوشهٔ جدید)، بعد از هر ذخیرهٔ مأموریت یک فایل پشتیبان در آن پوشه نوشته می‌شود که با حذف برنامه از بین نمی‌رود.\n\nبعد از نصب دوبارهٔ برنامه، «بازیابی از فایل پشتیبان» را بزنید و همان فایل را انتخاب کنید، یا همان پوشه را دوباره انتخاب کنید.\n\nفایل پشتیبان متن ساده است؛ آن را در جای امنی نگه دارید. اگر گوشی اجازهٔ انتخاب پوشه‌ای را نداد، یک پوشهٔ جدید بسازید.",14);
        info.setTextColor(muted); info.setPadding(dp(4),dp(10),dp(4),dp(4)); c.addView(info);

        LinearLayout a=section("عملیات");
        Button main=bt(on?"پشتیبان‌گیری همین حالا":"انتخاب پوشهٔ پشتیبان"); main.setOnClickListener(v->{ if(on) backupNow(); else pickFolder(); }); addBtn(a,main);
        if(on){ Button ch=secondary("تغییر پوشهٔ پشتیبان"); ch.setOnClickListener(v->pickFolder()); addBtn(a,ch); }
        Button rs=secondary("بازیابی از فایل پشتیبان"); rs.setOnClickListener(v->pickRestoreFile()); addBtn(a,rs);
        Button del=secondary("حذف همهٔ اطلاعات…"); del.setTextColor(red); del.setOnClickListener(v->confirmDeleteAll()); addBtn(a,del);
        Button back=secondary("‹  بازگشت"); back.setOnClickListener(v->home()); box.addView(back);
    }

    void addBtn(LinearLayout parent,Button b){
        parent.addView(b,new LinearLayout.LayoutParams(-1,-2));
        Space sp=new Space(this); parent.addView(sp,new LinearLayout.LayoutParams(dp(1),dp(8)));
    }

    // ---------- service numbers (several per mission, unique everywhere) ----------
    ArrayList<String> parseServices(String raw){
        ArrayList<String> out=new ArrayList<>();
        for(String t:normDigits(raw).split("[,\\u060C;\\s]+")){
            t=t.trim(); if(t.isEmpty()) continue;
            boolean dup=false; for(String o:out) if(o.equalsIgnoreCase(t)){dup=true;break;}
            if(!dup) out.add(t);
        }
        return out;
    }
    String joinServices(List<String> l){ StringBuilder b=new StringBuilder(); for(String x:l){ if(b.length()>0) b.append(", "); b.append(x); } return b.toString(); }

    /** Returns an error message if a service number is repeated in the list or used by another mission, else null. */
    String serviceConflict(String raw,JSONObject except){
        normDigits(raw);
        String[] all=normDigits(raw).split("[,\\u060C;\\s]+");
        HashSet<String> seen=new HashSet<>();
        for(String t:all){
            t=t.trim().toLowerCase(Locale.ROOT); if(t.isEmpty()) continue;
            if(!seen.add(t)) return "شماره سرویس "+t+" را بیش از یک بار وارد کرده‌اید";
        }
        for(JSONObject d:data){
            if(d==except) continue;
            for(String o:parseServices(d.optString("service",""))){
                if(seen.contains(o.toLowerCase(Locale.ROOT))) return "شماره سرویس "+o+" قبلاً در مأموریت فرم "+(d.optString("form").isEmpty()?"بدون شماره":d.optString("form"))+" ثبت شده است";
            }
        }
        return null;
    }

    String ensureUuid(JSONObject m){
        String u=m.optString("uuid","").trim();
        if(u.isEmpty()){ u=UUID.randomUUID().toString().toUpperCase(Locale.US); try{m.put("uuid",u);}catch(Exception ignored){} }
        return u;
    }

    // ---------- attachments (photos / PDFs) kept inside the app and appended to the PDF ----------
    static final int REQ_ATTACH=7103;
    LinearLayout attachList;
    AlertDialog busyDialog;

    File attachDir(JSONObject m){ return new File(getFilesDir(),"att/"+ensureUuid(m)); }

    void deleteRecursive(File f){
        if(f==null||!f.exists()) return;
        if(f.isDirectory()){ File[] c=f.listFiles(); if(c!=null) for(File x:c) deleteRecursive(x); }
        f.delete();
    }

    void deleteAllAttachmentFiles(){ deleteRecursive(new File(getFilesDir(),"att")); }

    /** Remove attachment folders that no longer belong to any saved mission (e.g. a discarded draft). */
    void cleanOrphanAttachments(){
        try{
            File root=new File(getFilesDir(),"att"); File[] dirs=root.listFiles(); if(dirs==null) return;
            HashSet<String> keep=new HashSet<>(); for(JSONObject m:data) keep.add(m.optString("uuid",""));
            for(File d:dirs) if(!keep.contains(d.getName())) deleteRecursive(d);
        }catch(Exception ignored){}
    }

    String fileSizeText(long b){
        if(b<1024) return b+" B";
        if(b<1024*1024) return String.format(Locale.US,"%.0f KB",b/1024.0);
        return String.format(Locale.US,"%.1f MB",b/(1024.0*1024.0));
    }

    String displayName(Uri u){
        Cursor c=null;
        try{
            c=getContentResolver().query(u,new String[]{android.provider.OpenableColumns.DISPLAY_NAME},null,null,null);
            if(c!=null&&c.moveToFirst()){ String n=c.getString(0); if(n!=null&&!n.isEmpty()) return n; }
        }catch(Exception ignored){} finally{ if(c!=null) c.close(); }
        String last=u.getLastPathSegment(); return last==null?"file":last;
    }

    void pickAttachments(){
        Intent i=new Intent(Intent.ACTION_OPEN_DOCUMENT); i.addCategory(Intent.CATEGORY_OPENABLE); i.setType("*/*");
        i.putExtra(Intent.EXTRA_MIME_TYPES,new String[]{"image/*","application/pdf"});
        i.putExtra(Intent.EXTRA_ALLOW_MULTIPLE,true);
        try{ startActivityForResult(i,REQ_ATTACH); }catch(Exception e){ msg("انتخاب فایل روی این گوشی ممکن نیست"); }
    }

    void showBusy(String text){
        try{ if(busyDialog!=null&&busyDialog.isShowing()) busyDialog.dismiss(); }catch(Exception ignored){}
        busyDialog=new AlertDialog.Builder(this).setMessage(text).setCancelable(false).show();
    }
    void hideBusy(){ try{ if(busyDialog!=null) busyDialog.dismiss(); }catch(Exception ignored){} busyDialog=null; }

    void importAttachments(final List<Uri> uris){
        if(uris.isEmpty()||cur==null) return;
        final JSONObject target=cur; final File dir=attachDir(target); dir.mkdirs();
        showBusy("در حال افزودن فایل‌ها…");
        new Thread(()->{
            final ArrayList<JSONObject> added=new ArrayList<>(); int bad=0; int n=0;
            for(Uri u:uris){
                try{
                    String name=displayName(u); String low=name.toLowerCase(Locale.ROOT);
                    String mime=getContentResolver().getType(u); if(mime==null) mime="";
                    boolean pdf=mime.equals("application/pdf")||low.endsWith(".pdf");
                    boolean img=mime.startsWith("image/")||low.matches(".*\\.(jpe?g|png|webp|gif|bmp|heic|heif)$");
                    if(!pdf&&!img){ bad++; continue; }
                    String ext=pdf?".pdf":(low.contains(".")?low.substring(low.lastIndexOf('.')):".jpg");
                    if(!ext.matches("\\.[a-z0-9]{2,5}")) ext=pdf?".pdf":".jpg";
                    String stored=System.currentTimeMillis()+"_"+(n++)+ext;
                    File out=new File(dir,stored);
                    try(InputStream in=getContentResolver().openInputStream(u); OutputStream os=new FileOutputStream(out)){
                        if(in==null){ bad++; continue; }
                        byte[] buf=new byte[16384]; int r; while((r=in.read(buf))>0) os.write(buf,0,r);
                    }
                    boolean ok;
                    if(pdf){
                        ok=false;
                        try(android.os.ParcelFileDescriptor fd=android.os.ParcelFileDescriptor.open(out,android.os.ParcelFileDescriptor.MODE_READ_ONLY)){
                            android.graphics.pdf.PdfRenderer r2=new android.graphics.pdf.PdfRenderer(fd); ok=r2.getPageCount()>0; r2.close();
                        }catch(Exception e){ ok=false; }
                    } else {
                        BitmapFactory.Options o=new BitmapFactory.Options(); o.inJustDecodeBounds=true; BitmapFactory.decodeFile(out.getAbsolutePath(),o);
                        ok=o.outWidth>0&&o.outHeight>0;
                    }
                    if(!ok){ out.delete(); bad++; continue; }
                    JSONObject a=new JSONObject(); a.put("name",name); a.put("file",stored); a.put("type",pdf?"pdf":"image"); a.put("size",out.length());
                    added.add(a);
                }catch(Exception e){ bad++; }
            }
            final int badF=bad;
            runOnUiThread(()->{
                hideBusy();
                try{
                    JSONArray arr=target.optJSONArray("attachments"); if(arr==null){ arr=new JSONArray(); target.put("attachments",arr); }
                    for(JSONObject a:added) arr.put(a);
                    if(data.contains(target)) save();
                }catch(Exception ignored){}
                renderAttachments();
                msg(added.size()+" فایل اضافه شد"+(badF>0?"؛ "+badF+" فایل پذیرفته نشد (فقط عکس و PDF سالم)":""));
            });
        }).start();
    }

    void loadThumb(final File f,final ImageView iv){
        new Thread(()->{
            try{
                BitmapFactory.Options o=new BitmapFactory.Options(); o.inJustDecodeBounds=true; BitmapFactory.decodeFile(f.getAbsolutePath(),o);
                int ss=1; while(o.outWidth/ss>240||o.outHeight/ss>240) ss*=2;
                o=new BitmapFactory.Options(); o.inSampleSize=ss;
                final Bitmap b=BitmapFactory.decodeFile(f.getAbsolutePath(),o);
                if(b!=null) runOnUiThread(()->iv.setImageBitmap(b));
            }catch(Throwable ignored){}
        }).start();
    }

    void renderAttachments(){
        if(attachList==null||cur==null) return;
        attachList.removeAllViews();
        final JSONArray arr=cur.optJSONArray("attachments");
        if(arr==null||arr.length()==0){
            TextView e=tv("هنوز فایلی اضافه نشده است.",14); e.setTextColor(muted); attachList.addView(e); return;
        }
        File dir=attachDir(cur);
        for(int i=0;i<arr.length();i++){
            final int k=i; final JSONObject a=arr.optJSONObject(i); if(a==null) continue;
            final File f=new File(dir,a.optString("file"));
            LinearLayout r=new LinearLayout(this); r.setOrientation(LinearLayout.HORIZONTAL); r.setGravity(Gravity.CENTER_VERTICAL);
            r.setPadding(dp(8),dp(6),dp(8),dp(6)); r.setBackground(shape(bg,12,border)); r.setLayoutDirection(View.LAYOUT_DIRECTION_RTL);
            View thumb;
            if("image".equals(a.optString("type"))){
                ImageView iv=new ImageView(this); iv.setScaleType(ImageView.ScaleType.CENTER_CROP); iv.setBackground(shape(card,8,border));
                if(f.exists()) loadThumb(f,iv); thumb=iv;
            } else {
                TextView pt=tv("PDF",14); pt.setGravity(Gravity.CENTER); pt.setTypeface(Typeface.DEFAULT,Typeface.BOLD); pt.setTextColor(red); pt.setBackground(shape(card,8,border)); thumb=pt;
            }
            TextView t=tv((i+1)+"  "+a.optString("name")+"\n"+fileSizeText(a.optLong("size"))+(f.exists()?"":"  (فایل پیدا نشد)"),13); t.setTextColor(text); t.setLayoutDirection(View.LAYOUT_DIRECTION_RTL);
            Button del=secondary("حذف"); del.setTextSize(13); del.setTextColor(red); del.setMinHeight(dp(44));
            del.setOnClickListener(v->new AlertDialog.Builder(this).setTitle("حذف فایل").setMessage("این فایل از مأموریت حذف شود؟").setNegativeButton("انصراف",null).setPositiveButton("حذف",(dd,ww)->{
                arr.remove(k); f.delete(); if(data.contains(cur)) save(); renderAttachments();
            }).show());
            LinearLayout.LayoutParams tp=new LinearLayout.LayoutParams(dp(56),dp(56)); tp.setMargins(0,0,dp(8),0);
            r.addView(thumb,tp); r.addView(t,new LinearLayout.LayoutParams(0,-2,1)); r.addView(del,new LinearLayout.LayoutParams(dp(64),dp(48)));
            attachList.addView(r); Space sp=new Space(this); attachList.addView(sp,new LinearLayout.LayoutParams(dp(1),dp(6)));
        }
    }

    boolean hasInvoice(JSONObject o){ return o.has("hasInvoice")?o.optBoolean("hasInvoice"):!o.optString("invoice","").trim().isEmpty(); }

    /** System back: sub-screens go back to the home page instead of closing the app. */
    @Override public void onBackPressed(){
        if(AuthManager.required(this)){ super.onBackPressed(); return; }
        if(atHome){ super.onBackPressed(); return; }
        if(inWizard){
            new AlertDialog.Builder(this).setTitle("بازگشت به صفحهٔ اصلی").setMessage("اطلاعاتی که ثبت نهایی نشده از بین می‌رود. بازگردید؟")
                .setNegativeButton("ماندن",null).setPositiveButton("بازگشت",(d,w)->home()).show();
            return;
        }
        home();
    }

    void toast(String s){Toast.makeText(this,"خطا: "+(s==null?"اطلاعات نامعتبر":s),Toast.LENGTH_LONG).show();}

    void attachDatePicker(final EditText target){
        target.setFocusable(false); target.setClickable(true); target.setCursorVisible(false);
        target.setOnClickListener(v->showJalaliDatePicker(target));
    }

    boolean jalaliLeap(int y){int r=y%33; return r==1||r==5||r==9||r==13||r==17||r==22||r==26||r==30;}
    void showJalaliDatePicker(final EditText target){
        int jy=1405,jm=1,jd=1;
        int[] curj=gregorianToJalali(Calendar.getInstance().get(Calendar.YEAR),Calendar.getInstance().get(Calendar.MONTH)+1,Calendar.getInstance().get(Calendar.DAY_OF_MONTH));
        if(curj!=null){jy=curj[0];jm=curj[1];jd=curj[2];}
        try{String[] p=target.getText().toString().replace("-","/").split("/");if(p.length==3){jy=Integer.parseInt(p[0]);jm=Integer.parseInt(p[1]);jd=Integer.parseInt(p[2]);}}catch(Exception ignored){}
        LinearLayout root=new LinearLayout(this);root.setOrientation(LinearLayout.HORIZONTAL);root.setGravity(Gravity.CENTER);root.setPadding(dp(12),dp(8),dp(12),dp(8));root.setLayoutDirection(View.LAYOUT_DIRECTION_RTL);
        Spinner ys=spinner(new String[]{"1403","1404","1405","1406","1407","1408","1409","1410","1411","1412","1413","1414","1415"});
        Spinner ms=spinner(new String[]{"فروردین","اردیبهشت","خرداد","تیر","مرداد","شهریور","مهر","آبان","آذر","دی","بهمن","اسفند"});
        Spinner ds=spinner(new String[]{"1","2","3","4","5","6","7","8","9","10","11","12","13","14","15","16","17","18","19","20","21","22","23","24","25","26","27","28","29","30","31"});
        ys.setSelection(Math.max(0,Math.min(12,jy-1403)));ms.setSelection(Math.max(0,jm-1));ds.setSelection(Math.max(0,jd-1));
        root.addView(ds,new LinearLayout.LayoutParams(0,dp(58),1));root.addView(ms,new LinearLayout.LayoutParams(0,dp(58),1));root.addView(ys,new LinearLayout.LayoutParams(0,dp(58),1));
        AlertDialog dlg=new AlertDialog.Builder(this).setTitle("انتخاب تاریخ شمسی").setView(root).setNegativeButton("انصراف",null).setPositiveButton("تأیید",null).create();
        dlg.setOnShowListener(x->dlg.getButton(AlertDialog.BUTTON_POSITIVE).setOnClickListener(v->{int y=1403+ys.getSelectedItemPosition(),m=1+ms.getSelectedItemPosition(),d=1+ds.getSelectedItemPosition();int max=m<=6?31:(m<=11?30:(jalaliLeap(y)?30:29));if(d>max)d=max;target.setText(String.format(Locale.US,"%04d/%02d/%02d",y,m,d));dlg.dismiss();}));
        dlg.show();
    }

    int[] jalaliToGregorianSafe(String value){
        try{
            String[] p=value.trim().replace("-","/").split("/");
            if(p.length!=3)return null;
            int jy=Integer.parseInt(p[0]),jm=Integer.parseInt(p[1]),jd=Integer.parseInt(p[2]);
            if(jy<1200||jy>1600||jm<1||jm>12||jd<1||jd>31)return null;
            int jy2=jy-979;
            int days=365*jy2+(jy2/33)*8+((jy2%33)+3)/4;
            if(jm<=6) days+=(jm-1)*31; else days+=(jm-7)*30+186;
            days+=jd-1;
            int gdn=days+79;
            int gy=1600+400*(gdn/146097); gdn%=146097;
            boolean leap=true;
            if(gdn>=36525){gdn--;gy+=100*(gdn/36524);gdn%=36524;if(gdn>=365)gdn++;else leap=false;}
            gy+=4*(gdn/1461);gdn%=1461;
            if(gdn>=366){leap=false;gdn--;gy+=gdn/365;gdn%=365;}
            int[] md={31,(leap?29:28),31,30,31,30,31,31,30,31,30,31};
            int gm=1;while(gm<=12&&gdn>=md[gm-1]){gdn-=md[gm-1];gm++;}
            return new int[]{gy,gm,gdn+1};
        }catch(Exception e){return null;}
    }

    int[] gregorianToJalali(int gy,int gm,int gd){int[] gdm={0,31,28,31,30,31,30,31,31,30,31,30,31};int gy2=gy-1600,gm2=gm-1,gd2=gd-1;int gdn=365*gy2+(gy2+3)/4-(gy2+99)/100+(gy2+399)/400;for(int i=0;i<gm2;i++)gdn+=gdm[i];if(gm2>1&&((gy%4==0&&gy%100!=0)||gy%400==0))gdn++;gdn+=gd2;int jdn=gdn-79;int j_np=jdn/12053;jdn%=12053;int jy=979+33*j_np+4*(jdn/1461);jdn%=1461;if(jdn>=366){jy+=(jdn-1)/365;jdn=(jdn-1)%365;}int jm=jdn<186?1+jdn/31:7+(jdn-186)/30;int jd=1+(jdn%(jdn<186?31:30));return new int[]{jy,jm,jd};}
    int days360(int sy,int sm,int sd,int ey,int em,int ed){if(sd==31)sd=30;if(ed==31&&(sd==30||sd==31))ed=30;return 360*(ey-sy)+30*(em-sm)+(ed-sd);}
    void validate7(String end){if(end==null||end.trim().isEmpty())return;try{String[] p=end.trim().replace("-","/").split("/");if(p.length!=3)return;int y=Integer.parseInt(p[0]),mo=Integer.parseInt(p[1]),da=Integer.parseInt(p[2]);int[] now=gregorianToJalali(Calendar.getInstance().get(Calendar.YEAR),Calendar.getInstance().get(Calendar.MONTH)+1,Calendar.getInstance().get(Calendar.DAY_OF_MONTH));int d;if(y>=1200&&y<1700)d=days360(y,mo,da,now[0],now[1],now[2]);else{Calendar e=Calendar.getInstance();e.setLenient(false);e.set(y,mo-1,da,0,0,0);e.getTime();Calendar n=Calendar.getInstance();n.set(Calendar.HOUR_OF_DAY,0);n.set(Calendar.MINUTE,0);n.set(Calendar.SECOND,0);n.set(Calendar.MILLISECOND,0);d=(int)((n.getTimeInMillis()-e.getTimeInMillis())/86400000L);}if(d>7)throw new IllegalArgumentException("بیشتر از ۷ روز از مأموریت گذشته و هزینه‌ها طبق Excel قابل پرداخت نیست");}catch(NumberFormatException x){}catch(IllegalArgumentException x){if(x.getMessage()!=null&&x.getMessage().contains("بیشتر از"))throw x;}}



    void pdf(JSONObject m){
        PdfGenerator.generateAndShare(this, m);
    }
}
