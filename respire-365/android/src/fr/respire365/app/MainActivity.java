package fr.respire365.app;

import android.Manifest;
import android.app.Activity;
import android.content.Intent;
import android.content.SharedPreferences;
import android.content.pm.PackageManager;
import android.content.res.ColorStateList;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.os.Build;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.view.Gravity;
import android.view.View;
import android.view.WindowInsets;
import android.view.WindowManager;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.ProgressBar;
import android.widget.ScrollView;
import android.widget.Spinner;
import android.widget.TextView;
import java.util.Locale;

public class MainActivity extends Activity {
    private static final int BG=Color.rgb(244,246,239), DARK=Color.rgb(16,43,41), INK=Color.rgb(22,51,47), MUTED=Color.rgb(96,116,106), LIGHT=Color.rgb(217,231,174), SOFT=Color.rgb(184,205,187);
    private final int[] seconds={3,4,5,6,7,8,10}, minutes={1,2,3,5,10,15,20};
    private final Handler ui=new Handler(Looper.getMainLooper());
    private TextView status,phase,detail,timer,notice;
    private Button start,testUp,testDown;
    private Spinner interval,duration;
    private ProgressBar progress;
    private BreathView circle;
    private boolean lastRunning=false, startPending=false;
    private long pendingUntil=0;
    private SharedPreferences prefs;
    
    @Override public void onCreate(Bundle b) {
        super.onCreate(b);
        prefs=getSharedPreferences("respire",MODE_PRIVATE);
        getWindow().getDecorView().setSystemUiVisibility(View.SYSTEM_UI_FLAG_LIGHT_STATUS_BAR|View.SYSTEM_UI_FLAG_LIGHT_NAVIGATION_BAR);
        if(Build.VERSION.SDK_INT>=35) getWindow().setDecorFitsSystemWindows(false);
        ScrollView scroll=new ScrollView(this);scroll.setFillViewport(true);scroll.setBackgroundColor(BG);
        LinearLayout root=new LinearLayout(this);root.setOrientation(LinearLayout.VERTICAL);root.setPadding(dp(20),dp(18),dp(20),dp(22));
        if(Build.VERSION.SDK_INT>=35) root.setOnApplyWindowInsetsListener((v,insets)->{
            android.graphics.Insets bars=insets.getInsets(WindowInsets.Type.systemBars());
            v.setPadding(dp(20)+bars.left,dp(18)+bars.top,dp(20)+bars.right,dp(22)+bars.bottom);
            return insets;
        });
        scroll.addView(root,new ScrollView.LayoutParams(-1,-2));setContentView(scroll);
        LinearLayout header=new LinearLayout(this);header.setGravity(Gravity.CENTER_VERTICAL);
        ImageView logo=new ImageView(this);logo.setImageResource(R.drawable.logo);logo.setContentDescription("Cœur Respire 365");logo.setBackground(round(DARK,15));logo.setClipToOutline(true);header.addView(logo,new LinearLayout.LayoutParams(dp(48),dp(48)));
        LinearLayout names=new LinearLayout(this);names.setOrientation(LinearLayout.VERTICAL);LinearLayout.LayoutParams nlp=new LinearLayout.LayoutParams(0,-2,1);nlp.leftMargin=dp(12);header.addView(names,nlp);
        names.addView(label("Respire 365",24,INK,true,Gravity.START));names.addView(label("Cohérence cardiaque",13,MUTED,false,Gravity.START));
        root.addView(header,new LinearLayout.LayoutParams(-1,-2));space(root,22);
        LinearLayout card=new LinearLayout(this);card.setOrientation(LinearLayout.VERTICAL);card.setGravity(Gravity.CENTER_HORIZONTAL);card.setPadding(dp(18),dp(20),dp(18),dp(20));card.setBackground(round(DARK,28));
        root.addView(card,new LinearLayout.LayoutParams(-1,-2));
        status=label("Sans son",13,SOFT,true,Gravity.CENTER);card.addView(status);
        circle=new BreathView(this);circle.setContentDescription("Guide visuel de respiration");card.addView(circle,new LinearLayout.LayoutParams(-1,dp(206)));
        phase=label("Prêt à respirer ?",26,Color.WHITE,true,Gravity.CENTER);card.addView(phase);
        detail=label("Montante : inspire · Descendante : expire",13,SOFT,false,Gravity.CENTER);card.addView(detail);
        space(card,15);timer=label("05:00",43,Color.WHITE,true,Gravity.CENTER);timer.setTypeface(Typeface.create("sans-serif-medium",Typeface.NORMAL));card.addView(timer);
        space(card,10);progress=new ProgressBar(this,null,android.R.attr.progressBarStyleHorizontal);progress.setMax(1000);progress.setProgressTintList(ColorStateList.valueOf(LIGHT));progress.setProgressBackgroundTintList(ColorStateList.valueOf(Color.rgb(54,85,75)));progress.setContentDescription("Progression");card.addView(progress,new LinearLayout.LayoutParams(-1,dp(6)));
        space(card,16);start=button("Démarrer",LIGHT,INK);card.addView(start,new LinearLayout.LayoutParams(-1,dp(54)));
        start.setOnClickListener(v->toggle());
        space(root,23);root.addView(label("Réglages",17,INK,true,Gravity.START));space(root,11);
        LinearLayout fields=new LinearLayout(this);fields.setOrientation(LinearLayout.HORIZONTAL);root.addView(fields,new LinearLayout.LayoutParams(-1,-2));
        interval=field(fields,"Intervalle",seconds," s",prefs.getInt("seconds",5),true);
        duration=field(fields,"Durée de séance",minutes," min",prefs.getInt("minutes",5),false);
        if(SessionService.running){select(interval,seconds,(int)(SessionService.stepMs/1000));select(duration,minutes,(int)(SessionService.durationMs/60000));}
        space(root,12);
        LinearLayout tests=new LinearLayout(this);root.addView(tests,new LinearLayout.LayoutParams(-1,-2));
        testUp=button("Tester ↑",Color.WHITE,INK);testDown=button("Tester ↓",Color.WHITE,INK);
        LinearLayout.LayoutParams a=new LinearLayout.LayoutParams(0,dp(48),1);a.rightMargin=dp(5);tests.addView(testUp,a);LinearLayout.LayoutParams z=new LinearLayout.LayoutParams(0,dp(48),1);z.leftMargin=dp(5);tests.addView(testDown,z);
        testUp.setContentDescription("Tester la vibration croissante");testDown.setContentDescription("Tester la vibration décroissante");
        testUp.setOnClickListener(v->test(true));testDown.setOnClickListener(v->test(false));
        space(root,12);notice=label("",13,MUTED,false,Gravity.CENTER);root.addView(notice,new LinearLayout.LayoutParams(-1,-2));
        notice.setText(Haptics.hasAmplitude(this)?"Variation d’intensité disponible sur ce téléphone.":"Si l’intensité n’est pas réglable, deux motifs distincts sont utilisés.");
        space(root,9);TextView note=label("Sans son. Android peut limiter les vibrations selon tes réglages système. L’application continue la séance en arrière-plan tant que le système le permet.",12,MUTED,false,Gravity.CENTER);root.addView(note);
        space(root,10);root.addView(label("Gratuit · Open source · Hors connexion",11,MUTED,false,Gravity.CENTER));
        render();
    }
    private int dp(float v){return Math.round(v*getResources().getDisplayMetrics().density);}
    private GradientDrawable round(int color,int radius){GradientDrawable d=new GradientDrawable();d.setColor(color);d.setCornerRadius(dp(radius));return d;}
    private TextView label(String t,float size,int color,boolean bold,int gravity){TextView v=new TextView(this);v.setText(t);v.setTextSize(size);v.setTextColor(color);v.setGravity(gravity);if(bold)v.setTypeface(Typeface.DEFAULT,Typeface.BOLD);return v;}
    private Button button(String text,int color,int ink){Button b=new Button(this);b.setText(text);b.setTextColor(ink);b.setTextSize(15);b.setTypeface(Typeface.DEFAULT,Typeface.BOLD);b.setAllCaps(false);b.setBackground(round(color,15));b.setStateListAnimator(null);b.setElevation(0);b.setPadding(dp(8),0,dp(8),0);b.setSoundEffectsEnabled(false);return b;}
    private void space(LinearLayout l,int n){View v=new View(this);l.addView(v,new LinearLayout.LayoutParams(1,dp(n)));}
    private Spinner field(LinearLayout row,String title,int[] nums,String unit,int value,boolean left){
        LinearLayout box=new LinearLayout(this);box.setOrientation(LinearLayout.VERTICAL);box.setPadding(dp(12),dp(10),dp(9),dp(8));box.setBackground(round(Color.WHITE,16));
        LinearLayout.LayoutParams lp=new LinearLayout.LayoutParams(0,-2,1);if(left)lp.rightMargin=dp(5);else lp.leftMargin=dp(5);row.addView(box,lp);
        box.addView(label(title,13,MUTED,true,Gravity.START));
        Spinner sp=new Spinner(this,Spinner.MODE_DROPDOWN);sp.setContentDescription(title);String[] strings=new String[nums.length];for(int i=0;i<nums.length;i++)strings[i]=nums[i]+unit;
        ArrayAdapter<String> ad=new ArrayAdapter<>(this,android.R.layout.simple_spinner_item,strings);ad.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);sp.setAdapter(ad);sp.setSoundEffectsEnabled(false);box.addView(sp,new LinearLayout.LayoutParams(-1,dp(42)));select(sp,nums,value);
        sp.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener(){public void onNothingSelected(AdapterView<?> p){}public void onItemSelected(AdapterView<?> p,View v,int pos,long id){if(v instanceof TextView){((TextView)v).setTextColor(INK);((TextView)v).setTextSize(19);((TextView)v).setTypeface(Typeface.DEFAULT,Typeface.BOLD);}if(interval!=null&&duration!=null&&!SessionService.running){prefs.edit().putInt("seconds",seconds[interval.getSelectedItemPosition()]).putInt("minutes",minutes[duration.getSelectedItemPosition()]).apply();SessionService.completed=false;render();}}});
        return sp;
    }
    private void select(Spinner sp,int[] options,int value){for(int i=0;i<options.length;i++)if(options[i]==value){sp.setSelection(i);return;}}
    private void test(boolean up){
        if(!Haptics.supported(this)){notice.setText("Vibreur non disponible.");return;}
        boolean accepted=Haptics.pulse(this,up);
        notice.setText(accepted?(up?"Test inspiration ↑":"Test expiration ↓")+". Si tu ne ressens rien, vérifie l’intensité des vibrations dans les réglages Samsung.":"La vibration n’a pas pu être demandée.");
    }
    private void toggle(){
        if(SessionService.running||startPending){
            startPending=false;
            startService(new Intent(this,SessionService.class).setAction(SessionService.STOP));return;
        }
        if(Build.VERSION.SDK_INT>=33&&checkSelfPermission(Manifest.permission.POST_NOTIFICATIONS)!=PackageManager.PERMISSION_GRANTED&&!prefs.getBoolean("asked_notifications",false)){
            prefs.edit().putBoolean("asked_notifications",true).apply();
            requestPermissions(new String[]{Manifest.permission.POST_NOTIFICATIONS},365);return;
        }
        begin();
    }
    @Override public void onRequestPermissionsResult(int code,String[] permissions,int[] results){
        super.onRequestPermissionsResult(code,permissions,results);
        // Une notification silencieuse permet d'arrêter la séance depuis l'extérieur de l'app.
        // La séance fonctionne même si le droit de notification a été refusé.
        if(code==365) begin();
    }
    private void begin(){
        int sec=seconds[interval.getSelectedItemPosition()],min=minutes[duration.getSelectedItemPosition()];
        prefs.edit().putInt("seconds",sec).putInt("minutes",min).apply();
        Intent i=new Intent(this,SessionService.class).setAction(SessionService.START).putExtra("seconds",sec).putExtra("minutes",min);
        try{startPending=true;pendingUntil=android.os.SystemClock.elapsedRealtime()+3000;startForegroundService(i);render();}catch(RuntimeException e){startPending=false;notice.setText("Impossible de lancer la séance. Réessaie depuis l’application ouverte.");render();}
    }
    private String fmt(long ms){long s=(Math.max(0,ms)+999)/1000;return String.format(Locale.FRANCE,"%02d:%02d",s/60,s%60);}
    private void render(){
        if(interval==null||duration==null||start==null||testUp==null)return;
        boolean running=SessionService.running;
        if(running)startPending=false;
        if(startPending&&android.os.SystemClock.elapsedRealtime()>pendingUntil)startPending=false;
        if(running!=lastRunning){lastRunning=running;if(running)getWindow().addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON);else getWindow().clearFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON);}
        boolean locked=running||startPending;
        interval.setEnabled(!locked);duration.setEnabled(!locked);testUp.setEnabled(!locked);testDown.setEnabled(!locked);testUp.setAlpha(locked?.5f:1f);testDown.setAlpha(locked?.5f:1f);
        start.setText(locked?"Arrêter":"Démarrer");
        if(running){
            long e=SessionService.elapsed(),step=SessionService.stepMs;int p=(int)(e/step);boolean up=p%2==0;
            status.setText("Séance en cours");phase.setText(up?"Inspire":"Expire");detail.setText((up?"Montante":"Descendante")+" · "+step/1000+" secondes");
            timer.setText(fmt(SessionService.durationMs-e));progress.setProgress((int)(1000d*e/SessionService.durationMs));circle.setBreath(up,(float)(e%step)/step,true);
        }else if(SessionService.completed){
            status.setText("Séance terminée");phase.setText("Bien joué !");detail.setText("Prends un instant pour toi.");timer.setText("00:00");progress.setProgress(1000);circle.setBreath(true,0,false);
        }else{
            status.setText(startPending?"Démarrage…":"Sans son");phase.setText("Prêt à respirer ?");detail.setText("Montante : inspire · Descendante : expire");
            timer.setText(fmt(minutes[duration.getSelectedItemPosition()]*60000L));progress.setProgress(0);circle.setBreath(true,0,false);
        }
    }
    private final Runnable display=new Runnable(){public void run(){render();ui.postDelayed(this,80);}};
    @Override protected void onResume(){super.onResume();ui.removeCallbacks(display);display.run();}
    @Override protected void onPause(){ui.removeCallbacks(display);super.onPause();}
    @Override protected void onDestroy(){ui.removeCallbacks(display);super.onDestroy();}
    private class BreathView extends View {
        private final Paint p=new Paint(Paint.ANTI_ALIAS_FLAG);private boolean up=true,playing=false;private float fraction=0;
        BreathView(Activity a){super(a);}
        void setBreath(boolean inhale,float t,boolean active){up=inhale;fraction=t;playing=active;invalidate();}
        @Override protected void onDraw(Canvas c){
            super.onDraw(c);float cx=getWidth()/2f,cy=getHeight()/2f,max=Math.min(getWidth(),getHeight())*.46f;
            p.setStyle(Paint.Style.STROKE);p.setStrokeWidth(dp(1));p.setColor(Color.rgb(54,87,78));
            c.drawCircle(cx,cy,max,p);c.drawCircle(cx,cy,max*.85f,p);c.drawCircle(cx,cy,max*.70f,p);
            p.setStyle(Paint.Style.FILL);float f=playing?(up?fraction:1-fraction):.5f;float r=max*(.48f+.39f*f);
            p.setColor(Color.rgb(169,199,131));c.drawCircle(cx,cy,r,p);p.setColor(LIGHT);c.drawCircle(cx,cy,r*.84f,p);
            float s=r*.35f;Path heart=new Path();heart.moveTo(cx,cy+s*.82f);heart.cubicTo(cx-s*1.6f,cy-s*.15f,cx-s*.82f,cy-s*1.25f,cx,cy-s*.52f);heart.cubicTo(cx+s*.82f,cy-s*1.25f,cx+s*1.6f,cy-s*.15f,cx,cy+s*.82f);heart.close();p.setColor(DARK);c.drawPath(heart,p);
        }
    }
}
