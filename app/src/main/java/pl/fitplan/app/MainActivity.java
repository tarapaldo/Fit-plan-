package pl.fitplan.app;
import android.app.Activity; import android.os.Bundle; import android.widget.*;
public class MainActivity extends Activity { public void onCreate(Bundle b){super.onCreate(b); LinearLayout l=new LinearLayout(this); l.setOrientation(1); l.setPadding(32,64,32,32); TextView t=new TextView(this); t.setText("FitPlan — wersja testowa"); t.setTextSize(26); l.addView(t); setContentView(l); } }
