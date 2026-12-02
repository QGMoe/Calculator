package top.qiguaiaaaa.calculator;

import java.util.Stack;

import top.qiguaiaaaa.calculator.exception.CalculatingErrorExceptiion;

public class CalculatorCore {

    private BigNum now = new BigNum();

    /*
    当前计算方式
    -1为没有
    0为加
    1为减
    2为乘
    3为除
    4为幂运算
     */
    private Method method = Method.NO;
    private TypeMode typeMode = TypeMode.INT;

    private Stack<BigNum> history = new Stack<BigNum>();

    public void addNumber(int num){
        switch (typeMode){
            case INT:
                this.now.appendInt((byte) num);
                break;
            case FLOAT:
                this.now.appendFloat((byte) num);
                break;
        }

    }

    public void setNumber(double num){
        this.now = BigNum.phraseBigNum(num);

    }

    public void setTypeMode(TypeMode typeMode){
        this.typeMode = typeMode;
    }

    public BigNum getNow(){
        return now;
    }

    public void clearNow(){
        this.now = new BigNum();
        this.setTypeMode(TypeMode.INT);
    }

    public void clearAllNow(){
        this.history.clear();
        this.now = new BigNum();
        this.setTypeMode(TypeMode.INT);
        this.setMethod(Method.NO);
    }

    public void delete(){
        if(now.getFloatLength()!=0){
            this.now.deleteFloat();
        }else{
            this.now.moveInt(-1);
        }

    }

    public void logHistory(){
        this.history.push(now);
        this.now = new BigNum();
    }

    public void setMethod(Method method){
        this.method = method;
    }

    public void setOprator(Method method) throws CalculatingErrorExceptiion{
        if(this.getMethod() != Method.NO){
            this.calculate();
        }

        setMethod(method);
        this.logHistory();
        this.setTypeMode(CalculatorCore.TypeMode.INT);
    }

    public void calculate() throws CalculatingErrorExceptiion {
        if(history.empty()){
            return;
        }
        BigNum a = history.peek();

        try{
            switch (method){
                case PLUS:
                    now.plus(a);
                    this.setMethod(Method.NO);
                    break;
                case BY:
                    now.by(a);
                    this.setMethod(Method.NO);
                    break;
                case MINUS:
                    BigNum b = a.copy();
                    b.minus(now);
                    this.now = b;
                    this.setMethod(Method.NO);
                    break;
            }
        }catch (Exception e){
            this.setMethod(Method.NO);
            this.now = new BigNum();
            throw new CalculatingErrorExceptiion();
        }
    }

    public void updateTypeMode(){
        switch (typeMode){
            case FLOAT:
                if(this.now.getFloatLength() !=0){
                    break;
                }
                this.setTypeMode(TypeMode.INT);
                break;
            case INT:
                if(this.now.getFloatLength() ==0){
                    break;
                }
                this.setTypeMode(TypeMode.FLOAT);
                break;
        }
    }
    public void perCent(){
        byte[] gathered = this.now.getGathered();
        int fCount = this.now.getFloatLength();
        BigNum undot = new BigNum(gathered.length);
        undot.plus(new BigNum(gathered));
        undot.divideByFCount(fCount+2);
        this.now.setIntValue(undot.getIntValue());
        this.now.setFloatValue(undot.getFloatValue());
    }

    public enum TypeMode{
        INT,FLOAT;
    }

    public void changeSign(){
        this.now.setNegative(!this.now.isNegative());
    }

    public BigNum getLast(){
        if(this.history.empty()){
            return null;
        }
        return this.history.peek();
    }

    public enum Method{
        NO(""),
        PLUS("+"),
        MINUS("-"),
        BY("×"),
        DIVIDE("÷");

        private final String sign;
        Method(String sign){
            this.sign = sign;
        }

        public String getSign(){
            return this.sign;
        }
    }

    public Method getMethod(){
        return this.method;
    }

    public boolean isZero(){
        String show = this.now.toString();
        return show.equals("0");
    }

}
