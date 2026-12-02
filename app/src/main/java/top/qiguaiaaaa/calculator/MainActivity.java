package top.qiguaiaaaa.calculator;

import androidx.appcompat.app.AppCompatActivity;

import android.graphics.drawable.ColorDrawable;
import android.graphics.drawable.Drawable;
import android.os.Bundle;
import android.view.MotionEvent;
import android.view.View;
import android.widget.GridLayout;
import android.widget.TextView;

import java.util.HashMap;

import top.qiguaiaaaa.calculator.exception.CalculatingErrorExceptiion;

public class MainActivity extends AppCompatActivity implements View.OnTouchListener{

    private HashMap<Integer,Integer> rawColor = new HashMap<Integer,Integer>();

    protected CalculatorCore core = new CalculatorCore();
    private TextView display;
    private TextView historyDisplay;
    private TextView ac;

    private TextView currentMethod;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        display = findViewById(R.id.number_display);
        historyDisplay = findViewById(R.id.number_history);
        this.ac = findViewById(R.id.button_AC);
        GridLayout boardButton = findViewById(R.id.boardButton);
        this.currentMethod = findViewById(R.id.calculate_method);

        int totalCount = boardButton.getChildCount();
        for(int i =0;i<totalCount;i++){
            TextView view = (TextView) boardButton.getChildAt(i);
            view.setOnTouchListener(this);
        }

        this.updateDisplay();
    }

    public void onClick(View v) {
        int id = v.getId();

        try {
            if(id == R.id.button_0){
                core.addNumber(0);
            }else if(id == R.id.button_1){
                core.addNumber(1);
            }else if(id == R.id.button_2){
                core.addNumber(2);
            }else if(id == R.id.button_3){
                core.addNumber(3);
            }else if(id == R.id.button_4){
                core.addNumber(4);
            }else if(id == R.id.button_5){
                core.addNumber(5);
            }else if(id == R.id.button_6){
                core.addNumber(6);
            }else if(id == R.id.button_7){
                core.addNumber(7);
            }else if(id == R.id.button_8){
                core.addNumber(8);
            }else if(id == R.id.button_9){
                core.addNumber(9);
            }else if(id == R.id.button_dot){
                core.setTypeMode(CalculatorCore.TypeMode.FLOAT);
            }else if(id == R.id.button_pie){
                core.setNumber(Math.PI);
                core.updateTypeMode();
            }else if(id == R.id.button_AC){
                if (this.core.isZero()) {
                    core.clearAllNow();
                } else {
                    core.clearNow();
                }
            }else if(id == R.id.button_plus){
                core.setOprator(CalculatorCore.Method.PLUS);
            }else if(id == R.id.button_minus){
                core.setOprator(CalculatorCore.Method.MINUS);
            }else if(id == R.id.button_by){
                core.setOprator(CalculatorCore.Method.BY);
            }else if(id == R.id.button_perCent) {
                core.perCent();
                core.updateTypeMode();
            }else if(id == R.id.button_shift) {
                core.changeSign();
            }else if(id == R.id.button_calculate) {
                core.calculate();
                core.updateTypeMode();
            }else if(id == R.id.button_del){
                core.delete();
                core.updateTypeMode();
            }
        }catch (CalculatingErrorExceptiion e){
            this.showError();
            return;
        }


        updateDisplay();
    }

    @Override
    public boolean onTouch(View v, MotionEvent event) {
        switch(event.getActionMasked()){
            case MotionEvent.ACTION_DOWN:
                return this.onPress(v);
            case MotionEvent.ACTION_UP:
                this.onClick(v);
                return this.onUp(v);
        }
        return false;
    }

    private boolean onPress(View v){
        Drawable drawable = v.getBackground();
        int color = 0x00000000;
        if(drawable instanceof ColorDrawable){
            color = ((ColorDrawable)drawable).getColor();
        }else{
            return false;
        }
        rawColor.put(v.getId(),color);
        int red = (color>>16)&0xFF;
        int green = (color>>8)&0xFF;
        int blue = color&0xFF;

        red = upLightLevel(red);
        green = upLightLevel(green);
        blue = upLightLevel(blue);

        int newColor = red<<16;
        newColor |= green<<8;
        newColor |= blue;
        newColor |= 0xFF000000;
        v.setBackgroundColor(newColor);
        return true;
    }

    private boolean onUp(View v){
        int raw = rawColor.get(v.getId());
        v.setBackgroundColor(raw);
        return true;
    }

    private int upLightLevel(int color){
        double perCent = color/255.0;
        return (int)(255.0*(Math.min(perCent + 0.2,1.0))+0.5);
    }

    private void updateDisplay(){
        BigNum last = core.getLast();
        updateAC();
        this.currentMethod.setText(core.getMethod().getSign());
        this.historyDisplay.setText(""+(last==null?"":last.toString()));
        this.display.setText(""+core.getNow());
    }

    private void showError(){
        updateAC();
        this.currentMethod.setText(core.getMethod().getSign());
        this.display.setText("Error");
    }

    private void updateAC(){
        if(this.core.isZero()){
            this.ac.setText("AC");
        }else{
            this.ac.setText("C");
        }
    }
}