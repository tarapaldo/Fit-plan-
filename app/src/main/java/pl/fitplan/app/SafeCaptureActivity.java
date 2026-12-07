package pl.fitplan.app;
import android.os.Bundle;
import android.widget.Toast;
import com.journeyapps.barcodescanner.CaptureActivity;
public class SafeCaptureActivity extends CaptureActivity {
 private void failed(){setResult(RESULT_CANCELED);Toast.makeText(this,"Nie można uruchomić aparatu. Wpisz kod ręcznie.",Toast.LENGTH_LONG).show();finish();}
 @Override protected void onCreate(Bundle b){try{super.onCreate(b);}catch(RuntimeException e){failed();}}
 @Override protected void onResume(){try{super.onResume();}catch(RuntimeException e){failed();}}
 @Override public void onRequestPermissionsResult(int r,String[] p,int[] g){try{super.onRequestPermissionsResult(r,p,g);}catch(RuntimeException e){failed();}}
}
