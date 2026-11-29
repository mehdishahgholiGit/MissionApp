package com.missionapp;

import android.os.*;
import android.app.TimePickerDialog;
import android.app.AlertDialog;
import android.app.DatePickerDialog;
import android.graphics.*;
import android.text.InputType;
import android.view.*;
import android.widget.*;
import org.json.*;
import java.util.*;

public class WizardActivity extends MainActivity {
    EditText form,service,subject,dest,start,end,startTime,endTime,days,holiday;
    EditText hotel,go,back,cancelGo,cancelBack,goNo,backNo;
    Spinner ps,ds,hp,gp,bp,cgp,cbp;
    CheckBox suburb;
    LinearLayout contentBox;
    int step=1;

    TextView stepTitle, stepHint, progressLabel;
    Button nextBtn, backBtn, homeBtn;
    LinearLayout expenseList;
    TextView expenseSum;

    public void edit(){
        // Recreate every input when opening another mission; never reuse detached views.
        step=1;
        form=null;
        attachList=null;
        ensureUuid(cur);
        inWizard=true;
        buildWizard();
    }

    void buildWizard(){
        // Explicitly disable edge-to-edge/fullscreen drawing on Android versions that
        // otherwise allow content to extend beneath status/navigation bars.
        getWindow().clearFlags(WindowManager.LayoutParams.FLAG_FULLSCREEN);
        getWindow().getDecorView().setSystemUiVisibility(0);
        if(Build.VERSION.SDK_INT >= Build.VERSION_CODES.R){
            getWindow().setDecorFitsSystemWindows(true);
        }
        base(data.contains(cur)?"ویرایش مأموریت":"مأموریت جدید");
        progressLabel=tv("مرحله ۱ از ۴",16);
        progressLabel.setTextColor(primary);
        progressLabel.setGravity(Gravity.CENTER);
        box.addView(progressLabel,new LinearLayout.LayoutParams(-1,dp(48)));

        stepTitle=tv("",23); stepTitle.setTypeface(Typeface.create("tahoma",Typeface.NORMAL),Typeface.BOLD);
        stepTitle.setTextColor(primaryDark); stepTitle.setGravity(Gravity.CENTER);
        box.addView(stepTitle,new LinearLayout.LayoutParams(-1,dp(52)));

        stepHint=tv("",16); stepHint.setTextColor(muted); stepHint.setGravity(Gravity.CENTER);
        box.addView(stepHint,new LinearLayout.LayoutParams(-1,dp(44)));

        contentBox=new LinearLayout(this); contentBox.setOrientation(LinearLayout.VERTICAL);
        contentBox.setPadding(dp(4),dp(4),dp(4),dp(8)); box.addView(contentBox,new LinearLayout.LayoutParams(-1,-2));

        LinearLayout nav=new LinearLayout(this); nav.setOrientation(LinearLayout.HORIZONTAL); nav.setLayoutDirection(View.LAYOUT_DIRECTION_RTL);
        backBtn=secondary("← قبلی"); backBtn.setOnClickListener(v->{if(step>1){step--;renderStep();}});
        nextBtn=bt("ادامه →"); nextBtn.setOnClickListener(v->{if(validateStep()){if(step<4){step++;renderStep();}else{finishMission();}}});
        // Three persistent actions: Continue/Confirm, Previous, and Home.
        homeBtn=secondary("⌂ خانه");
        homeBtn.setTextSize(13);
        homeBtn.setOnClickListener(v -> new AlertDialog.Builder(this)
            .setTitle("بازگشت به خانه")
            .setMessage("اطلاعات ثبت‌نشده ذخیره نمی‌شود. به صفحه اصلی برمی‌گردید؟")
            .setNegativeButton("ادامه فرم", (d,w)->{})
            .setPositiveButton("صفحه اصلی", (d,w)->home())
            .show());
        // Equal-width controls prevent the Home label from being squeezed off-screen.
        for(Button b : new Button[]{nextBtn,backBtn,homeBtn}){
            b.setMinWidth(0);
            b.setMinimumWidth(0);
            b.setMinHeight(dp(58));
            b.setMinimumHeight(dp(58));
            b.setPadding(dp(4),dp(2),dp(4),dp(2));
            b.setTextSize(17);
        }
        nextBtn.setText("ادامه");
        backBtn.setText("قبلی");
        homeBtn.setText("⌂ خانه");
        nav.addView(nextBtn,new LinearLayout.LayoutParams(0,-2,1f));
        nav.addView(backBtn,new LinearLayout.LayoutParams(0,-2,1f));
        nav.addView(homeBtn,new LinearLayout.LayoutParams(0,-2,1f));
        box.addView(nav);
        renderStep();

        // Keep wizard actions fixed and reachable while the form itself scrolls.
        box.removeView(nav);
        scrollRoot.removeView(box);
        LinearLayout page=new LinearLayout(this);
        page.setOrientation(LinearLayout.VERTICAL);
        page.setBackgroundColor(bg);
        ScrollView formScroll=new ScrollView(this);
        formScroll.setFillViewport(false);
        formScroll.setBackgroundColor(bg);
        formScroll.addView(box);
        page.setPadding(dp(8),dp(8),dp(8),dp(8));
        page.setFitsSystemWindows(true);
        formScroll.setClipToPadding(false);
        page.addView(formScroll,new LinearLayout.LayoutParams(-1,0,1f));
        nav.setPadding(dp(4),dp(4),dp(4),dp(4));
        nav.setGravity(Gravity.CENTER_VERTICAL);
        nav.setOrientation(LinearLayout.HORIZONTAL);
        nav.setBackground(shape(card,16,border));
        nav.setElevation(dp(8));
        page.setFocusableInTouchMode(true);
        nav.setFocusable(false);
        LinearLayout.LayoutParams navParams=new LinearLayout.LayoutParams(-1,-2);
        navParams.topMargin=dp(6);
        page.addView(nav,navParams);
        // Keep navigation as a sibling of the scroll view so it stays at the bottom.
        getWindow().setSoftInputMode(WindowManager.LayoutParams.SOFT_INPUT_ADJUST_RESIZE);
        getWindow().clearFlags(WindowManager.LayoutParams.FLAG_FULLSCREEN);
        getWindow().getDecorView().setSystemUiVisibility(0);
        setContentView(page);
    }

    void makeFields(){
        form=ed("شماره فرم"); service=ed("شماره سرویس");
        service.setInputType(InputType.TYPE_CLASS_TEXT|InputType.TYPE_TEXT_FLAG_MULTI_LINE); service.setSingleLine(false); service.setMinLines(2); service.setMaxLines(4); service.setGravity(Gravity.RIGHT|Gravity.TOP); service.setPadding(dp(14),dp(10),dp(14),dp(10)); subject=ed("موضوع"); dest=ed("مقصد");
        start=ed("تاریخ شروع"); end=ed("تاریخ پایان"); startTime=ed("زمان شروع"); endTime=ed("زمان پایان");
        days=ed("تعداد روز"); holiday=ed("تعداد روز تعطیل");
        hotel=ed("مبلغ هتل"); go=ed("مبلغ بلیط رفت"); back=ed("مبلغ بلیط برگشت");
        cancelGo=ed("مبلغ کنسلی رفت"); cancelBack=ed("مبلغ کنسلی برگشت");
        goNo=ed("شماره بلیط رفت"); backNo=ed("شماره بلیط برگشت");
        ps=spinner(authName()!=null?new String[]{authName()}:people); if(authName()!=null) ps.setEnabled(false); ds=spinner(devices); hp=spinner(payers); gp=spinner(payers); bp=spinner(payers); cgp=spinner(payers); cbp=spinner(payers);

        form.setText(cur.optString("form")); service.setText(cur.optString("service")); subject.setText(cur.optString("subject"));
        dest.setText(cur.optString("destination")); start.setText(cur.optString("start")); end.setText(cur.optString("end"));
        startTime.setText(cur.optString("startTime")); endTime.setText(cur.optString("endTime"));
        days.setText(plainNumber(cur.optDouble("days",1))); holiday.setText(plainNumber(cur.optDouble("holiday",0)));
        hotel.setText(moneyText(cur.optDouble("hotel",0))); go.setText(moneyText(cur.optDouble("ticketGo",0)));
        back.setText(moneyText(cur.optDouble("ticketBack",0))); cancelGo.setText(moneyText(cur.optDouble("cancelGo",0)));
        cancelBack.setText(moneyText(cur.optDouble("cancelBack",0))); goNo.setText(cur.optString("goNo")); backNo.setText(cur.optString("backNo"));
        ps.setSelection(index(people,cur.optString("person"))); ds.setSelection(index(devices,cur.optString("device")));
        hp.setSelection(index(payers,payer(cur,"hotelPayer"))); gp.setSelection(index(payers,payer(cur,"goPayer")));
        bp.setSelection(index(payers,payer(cur,"backPayer"))); cgp.setSelection(index(payers,payer(cur,"cancelGoPayer")));
        cbp.setSelection(index(payers,payer(cur,"cancelBackPayer")));
        attachDatePicker(start); attachDatePicker(end);
        attachTimePicker(startTime); attachTimePicker(endTime);
        suburb=new CheckBox(this); suburb.setText("مأموریت حومه تهران"); suburb.setTypeface(Typeface.create("tahoma",Typeface.NORMAL)); suburb.setTextColor(text); suburb.setTextSize(18); suburb.setChecked(cur.optBoolean("suburb",false));
    }


    void attachTimePicker(final EditText target){
        target.setFocusable(false);
        target.setClickable(true);
        target.setOnClickListener(v->{
            Calendar now=Calendar.getInstance();
            try{
                String[] p=target.getText().toString().split(":");
                if(p.length==2){now.set(Calendar.HOUR_OF_DAY,Integer.parseInt(p[0]));now.set(Calendar.MINUTE,Integer.parseInt(p[1]));}
            }catch(Exception ignored){}
            TimePickerDialog dlg=new TimePickerDialog(this,(view,hour,minute)->{
                target.setText(String.format(Locale.US,"%02d:%02d",hour,minute));
            },now.get(Calendar.HOUR_OF_DAY),now.get(Calendar.MINUTE),true);
            dlg.show();
        });
    }

    void detach(View v){ if(v!=null && v.getParent() instanceof ViewGroup) ((ViewGroup)v.getParent()).removeView(v); }

    /** Inputs are reused between steps; free them from their old rows before re-adding (fixes the crash on "قبلی"). */
    void detachInputs(){
        if(form==null) return;
        View[] all={form,service,subject,dest,start,end,startTime,endTime,days,holiday,hotel,go,back,cancelGo,cancelBack,goNo,backNo,ps,ds,hp,gp,bp,cgp,cbp,suburb};
        for(View v:all) detach(v);
    }

    void renderStep(){
        detachInputs();
        contentBox.removeAllViews();
        progressLabel.setText(new String[]{"","مرحله ۱ از ۴","مرحله ۲ از ۴","مرحله ۳ از ۴","مرحله ۴ از ۴"}[step]);
        stepTitle.setText(new String[]{"","۱. اطلاعات مأموریت","۲. زمان و نوع مأموریت","۳. هزینه‌ها","۴. بررسی نهایی"}[step]);
        stepHint.setText(new String[]{"","فقط اطلاعات پایه را وارد کنید","تاریخ و مدت مأموریت را مشخص کنید","فقط هزینه‌هایی را که واقعاً پرداخت کرده‌اید وارد کنید","قبل از ثبت، همه چیز را یک‌جا بررسی کنید"}[step]);
        if(form==null) makeFields();

        if(step==1){
            LinearLayout c=sectionLocal("اطلاعات ضروری");
            c.addView(field("نام کارشناس",ps)); c.addView(field("مقصد",dest)); c.addView(field("موضوع",subject));
            c.addView(field("شماره فرم",form)); c.addView(field("شماره سرویس (چند شماره را با ویرگول، فاصله یا خط جدید جدا کنید)",service));
            contentBox.addView(c);
        } else if(step==2){
            LinearLayout c=sectionLocal("زمان مأموریت");
            LinearLayout r=row(); add2(r,"تاریخ شروع",start,"تاریخ پایان",end); c.addView(r);
            r=row(); add2(r,"زمان شروع",startTime,"زمان پایان",endTime); c.addView(r);
            r=row(); add2(r,"تعداد روز مأموریت",days,"تعداد روز تعطیل",holiday); c.addView(r);
            c.addView(suburb);
            TextView rule=tv("حق مأموریت به‌صورت خودکار محاسبه می‌شود.",13);rule.setTextColor(muted);c.addView(rule);
            contentBox.addView(c);
        } else if(step==3){
            LinearLayout c=sectionLocal("هتل و بلیط");
            LinearLayout r=row(); add2(r,"هزینه هتل",hotel,"پرداخت هتل توسط",hp);c.addView(r);
            r=row();add2(r,"بلیط رفت",go,"پرداخت بلیط رفت توسط",gp);c.addView(r);
            r=row();add2(r,"شماره بلیط رفت",goNo,"بلیط برگشت",back);c.addView(r);
            r=row();add2(r,"پرداخت بلیط برگشت توسط",bp,"شماره بلیط برگشت",backNo);c.addView(r);
            r=row();add2(r,"کنسلی رفت",cancelGo,"پرداخت کنسلی رفت توسط",cgp);c.addView(r);
            r=row();add2(r,"کنسلی برگشت",cancelBack,"پرداخت کنسلی برگشت توسط",cbp);c.addView(r);
            contentBox.addView(c);

            LinearLayout e=sectionLocal("ریز هزینه‌ها");
            expenseList=new LinearLayout(this);expenseList.setOrientation(LinearLayout.VERTICAL);e.addView(expenseList);
            expenseSum=tv("جمع هزینه‌ها: "+money(expenseSum(cur,null))+" ریال",16);expenseSum.setTextColor(green);expenseSum.setGravity(Gravity.CENTER);
            e.addView(expenseSum);
            Button add=bt("＋ افزودن هزینه");add.setOnClickListener(v->expenseDialog(expenseList,expenseSum));e.addView(add);
            render(expenseList,expenseSum);
            contentBox.addView(e);

            Space aSp=new Space(this); contentBox.addView(aSp,new LinearLayout.LayoutParams(dp(1),dp(10)));
            LinearLayout at=sectionLocal("پیوست‌ها (عکس یا PDF)");
            TextView ah=tv("هر تعداد فایل اضافه کنید؛ بعد از صفحه‌های فرم، عیناً به انتهای PDF اضافه می‌شوند.",13); ah.setTextColor(muted); at.addView(ah);
            attachList=new LinearLayout(this); attachList.setOrientation(LinearLayout.VERTICAL); attachList.setPadding(0,dp(8),0,dp(4)); at.addView(attachList);
            Button addA=bt("＋ افزودن عکس یا PDF"); addA.setOnClickListener(v->pickAttachments()); at.addView(addA);
            renderAttachments();
            contentBox.addView(at);
        } else {
            LinearLayout c=sectionLocal("خلاصه مأموریت");
            summaryLine(c,"کارشناس",ps.getSelectedItem().toString());
            summaryLine(c,"مقصد",dest.getText().toString());
            summaryLine(c,"موضوع",subject.getText().toString());
            summaryLine(c,"تاریخ",start.getText().toString()+" تا "+end.getText().toString());
            summaryLine(c,"مدت",days.getText().toString()+" روز / "+holiday.getText().toString()+" روز تعطیل");
            summaryLine(c,"حق مأموریت",money(missionPay(cur))+" ریال");
            summaryLine(c,"سایر هزینه‌ها",money(expenseSum(cur,null))+" ریال");
            { JSONArray atts=cur.optJSONArray("attachments"); summaryLine(c,"پیوست‌ها",(atts==null?0:atts.length())+" فایل"); }
            summaryLine(c,"شماره سرویس",joinServices(parseServices(service.getText().toString())));
            TextView total=tv("جمع کل قابل پرداخت\n"+money(total(cur))+" ریال",21);total.setTextColor(green);total.setGravity(Gravity.CENTER);total.setTypeface(Typeface.DEFAULT,Typeface.BOLD);total.setPadding(dp(8),dp(22),dp(8),dp(22));c.addView(total);
            contentBox.addView(c);
            final CheckBox recv=new CheckBox(this); recv.setText("هزینهٔ این مأموریت را دریافت کرده‌ام"); recv.setTypeface(Typeface.create("tahoma",Typeface.NORMAL)); recv.setTextColor(text); recv.setTextSize(17);
            recv.setChecked(isReceived(cur));
            recv.setOnCheckedChangeListener((bv,on)->{ try{ cur.put("received",on); }catch(Exception ignored){} if(data.contains(cur)) save(); });
            contentBox.addView(recv);
            TextView note=tv("با ثبت نهایی، مأموریت ذخیره می‌شود و می‌توانید گزارش PDF را دریافت یا ارسال کنید.",13);note.setTextColor(muted);note.setGravity(Gravity.CENTER);contentBox.addView(note); Button pdfBtn=bt("دریافت / اشتراک PDF"); pdfBtn.setMinHeight(dp(64)); pdfBtn.setTextSize(16); pdfBtn.setOnClickListener(v->{sync();pdf(cur);}); contentBox.addView(pdfBtn,new LinearLayout.LayoutParams(-1,dp(64)));
        }
        backBtn.setVisibility(step==1?View.INVISIBLE:View.VISIBLE);
        nextBtn.setText(step==4?"✓ ثبت نهایی":"ادامه →");
        if(step==4) { nextBtn.setBackground(shape(primary,14,Color.TRANSPARENT)); nextBtn.setTextColor(palette(R.color.navy)); nextBtn.setTextSize(15); }
        else { nextBtn.setBackground(shape(primary,14,Color.TRANSPARENT)); nextBtn.setTextColor(palette(R.color.navy)); nextBtn.setTextSize(16); }
        stepTitle.invalidate();
        progressLabel.invalidate();
        // Start each step at the top while keeping the navigation bar reachable.
        if(scrollRoot!=null) scrollRoot.post(()->scrollRoot.scrollTo(0,0));
    }

    LinearLayout sectionLocal(String title){
        LinearLayout c=new LinearLayout(this);c.setOrientation(LinearLayout.VERTICAL);c.setPadding(dp(16),dp(14),dp(16),dp(14));
        c.setBackground(shape(card,18,border));c.setLayoutDirection(View.LAYOUT_DIRECTION_RTL);
        TextView h=tv(title,17);h.setTextColor(primaryDark);h.setTypeface(Typeface.DEFAULT,Typeface.BOLD);h.setPadding(dp(0),dp(0),dp(0),dp(10));c.addView(h);
        return c;
    }

    void summaryLine(LinearLayout c,String a,String b){
        LinearLayout r=new LinearLayout(this);r.setPadding(dp(10),dp(8),dp(10),dp(8));r.setGravity(Gravity.CENTER_VERTICAL);r.setLayoutDirection(View.LAYOUT_DIRECTION_RTL);
        TextView l=tv(a,13);l.setTextColor(muted);TextView v=tv(b.isEmpty()?"—":b,15);v.setTypeface(Typeface.DEFAULT,Typeface.BOLD);
        r.addView(l,new LinearLayout.LayoutParams(0,dp(42),1));r.addView(v,new LinearLayout.LayoutParams(0,dp(42),2));c.addView(r);
    }

    boolean validateStep(){
        try{
            if(step==1){
                if(ps.getSelectedItemPosition()==0 && people.length>1){} 
                String sErr=serviceConflict(service.getText().toString(),cur);
                if(sErr!=null){toast(sErr);return false;}
                String fno=form.getText().toString().trim();
                if(fno.isEmpty()){toast("شماره فرم را وارد کنید");return false;}
                if(formExists(fno,cur)){toast("مأموریتی با شماره فرم "+fno+" قبلاً ثبت شده است. شماره دیگری وارد کنید");return false;}
                if(dest.getText().toString().trim().isEmpty()){toast("مقصد را وارد کنید");return false;}
                if(subject.getText().toString().trim().isEmpty()){toast("موضوع مأموریت را وارد کنید");return false;}
            }
            if(step==2){
                if(start.getText().toString().trim().isEmpty()||end.getText().toString().trim().isEmpty()){toast("تاریخ شروع و پایان را انتخاب کنید");return false;}
                if(num(days)<=0){toast("تعداد روز باید بیشتر از صفر باشد");return false;}
                validate7(end.getText().toString());
            }
            sync();
            return true;
        }catch(Exception e){toast(e.getMessage());return false;}
    }

    void sync(){
        try{
            cur.put("form",form.getText().toString());cur.put("service",joinServices(parseServices(service.getText().toString())));
            cur.put("person",ps.getSelectedItem().toString());cur.put("device",ds.getSelectedItem().toString());
            cur.put("subject",subject.getText().toString());cur.put("destination",dest.getText().toString());
            cur.put("start",start.getText().toString());cur.put("end",end.getText().toString());
            cur.put("startTime",startTime.getText().toString());cur.put("endTime",endTime.getText().toString());
            cur.put("days",num(days));cur.put("holiday",num(holiday));cur.put("suburb",suburb.isChecked());
            cur.put("hotel",num(hotel));cur.put("ticketGo",num(go));cur.put("ticketBack",num(back));
            cur.put("cancelGo",num(cancelGo));cur.put("cancelBack",num(cancelBack));
            cur.put("goNo",goNo.getText().toString());cur.put("backNo",backNo.getText().toString());
            cur.put("hotelPayer",hp.getSelectedItem().toString());cur.put("goPayer",gp.getSelectedItem().toString());
            cur.put("backPayer",bp.getSelectedItem().toString());cur.put("cancelGoPayer",cgp.getSelectedItem().toString());
            cur.put("cancelBackPayer",cbp.getSelectedItem().toString());
        }catch(Exception e){}
    }

    void finishMission(){
        try{
            sync();
            validate7(end.getText().toString());
            String formNo=cur.optString("form","").trim();
            if(formNo.isEmpty()){toast("شماره فرم را وارد کنید تا مأموریت با همان شماره ذخیره شود");return;}
            String sErr=serviceConflict(cur.optString("service",""),cur);
            if(sErr!=null){toast(sErr);return;}
            if(formExists(formNo,cur)){toast("مأموریتی با شماره فرم "+formNo+" قبلاً ثبت شده است. شماره دیگری وارد کنید");return;}
            if(!data.contains(cur)) data.add(cur);
            save();
            new AlertDialog.Builder(this).setTitle("مأموریت ثبت شد").setMessage("اطلاعات با موفقیت ذخیره شد. آیا می‌خواهید همین حالا PDF را دریافت یا ارسال کنید؟").setNegativeButton("بعداً", (d,which)->home()).setPositiveButton("دریافت PDF", (d,which)->pdf(cur)).show();
        }catch(Exception e){toast(e.getMessage());}
    }
}
