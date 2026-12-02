package top.qiguaiaaaa.calculator;

import androidx.annotation.NonNull;

import top.qiguaiaaaa.calculator.utils.ArrayUtils;

public class BigNum {
    private byte[] intValue;
    private byte[] floatValue;

    private int big;

    private boolean isNegative;

    public BigNum(){
        init(new byte[512],false);
    }

    public BigNum(int big) {
        init(new byte[big],false);
    }

    public BigNum(byte[] intValue){
        init(intValue,false);
    }

    public BigNum(byte[] intValue,boolean isNegative){
        init(intValue,isNegative);
    }

    private void init(@NonNull byte[] intValue, boolean isNegative){
        this.intValue = intValue;
        this.floatValue = new byte[intValue.length];
        this.isNegative = isNegative;
        this.big = intValue.length;
    }

    public static BigNum phraseBigNum(long num){
        boolean isNegative = false;
        if(num < 0){
            isNegative = true;
            num *= -1L;
        }

        return phraseBigNum(num,isNegative);
    }

    public static BigNum phraseBigNum(long num , boolean isNegative){
        byte[] result = new byte[512];
        for(byte i = 0;num !=0;i++){
            result[i] = (byte) (num % 10);
            num /= 10;
        }
        return new BigNum(result,isNegative);
    }

    public static BigNum phraseBigNum(double num){
        boolean isNegative = false;
        if(num < 0){
            isNegative = true;
            num *= -1.0;
        }

        long intValue = (long) num;

        BigNum result = phraseBigNum(intValue,isNegative);

        num -= (double) intValue;

        byte[] floatValue = new byte[512];
        for(byte i = 0;num !=0;i++){
            num *=10.0;
            floatValue[i] = (byte) (num % 10);
            num -= floatValue[i];
        }

        result.setFloatValue(floatValue);
        return result;
    }

    public void setFloatValue(byte[] floatValue){
        this.floatValue = floatValue;
    }

    @NonNull
    @Override
    public String toString() {
        if(intValue == null || floatValue == null) {
            return "0";
        }

        boolean hasStart = false;

        int startIndex = this.getIntLength()-1;

        StringBuffer string = new StringBuffer();

        if(isNegative){
            string.append('-');
        }

        if(startIndex == -1){
            string.append('0');
        }

        for(int i = startIndex;i>=0;i--){
            string.append(intValue[i]);
        }

        int endIndex = this.getFloatLength()-1;

        if(endIndex == -1){
            return string.toString();
        }

        string.append('.');
        for(int i = 0;i<=endIndex;i++){
            string.append(floatValue[i]);
        }

        return string.toString();
    }

    public void plus(BigNum anotherNum){
        if(this.isNegative && !anotherNum.isNegative){
            anotherNum.setNegative(!anotherNum.isNegative);
            minus(anotherNum);
            return;
        }else if(!this.isNegative && anotherNum.isNegative){
            anotherNum.setNegative(!anotherNum.isNegative);
            minus(anotherNum);
            return;
        }

        byte[] b = anotherNum.getIntValue();
        byte[] f = anotherNum.getFloatValue();
        int bLength = Math.min(b.length,this.intValue.length);
        int fLength = Math.min(f.length,this.floatValue.length);

        int nextAdd = 0;
        for(int i =fLength-1;i>=0;i--){
            nextAdd = partPlus(this.floatValue,f,nextAdd,i);
        }
        for(int i =0;i<bLength;i++){
            nextAdd = partPlus(this.intValue,b,nextAdd,i);
        }
    }

    private static int partPlus(byte[] a,byte[] b,int nextAdd,int index){
        a[index] = (byte) (a[index] + b[index] + nextAdd);
        nextAdd = a[index] /10;
        a[index] %= 10;

        return nextAdd;
    }

    public void minus(BigNum anotherNum){
        if(this.isNegative && !anotherNum.isNegative){
            anotherNum.setNegative(true);
            this.plus(anotherNum);
        }else if(!this.isNegative && anotherNum.isNegative){
            anotherNum.setNegative(false);
            this.plus(anotherNum);
        }

        boolean isResultChangeChar = this.compare(anotherNum);

        byte[] b = anotherNum.getIntValue();
        byte[] f = anotherNum.getFloatValue();
        int bLength = Math.min(b.length,this.intValue.length);
        int fLength = Math.min(f.length,this.floatValue.length);

        int borrow = 0;

        if(isResultChangeChar){
            this.setNegative(!this.isNegative());
            byte[] af = this.floatValue.clone();
            byte[] ai = this.intValue.clone();

            for(int i =fLength-1;i>=0;i--){
                borrow = partMinus(f,af,borrow,i);
            }
            for(int i =0;i<bLength;i++){
                borrow = partMinus(b,ai,borrow,i);
            }

            this.floatValue = f;
            this.intValue = b;
        }else{

            for(int i =fLength-1;i>=0;i--){
                borrow = partMinus(this.floatValue,f,borrow,i);
            }
            for(int i =0;i<bLength;i++){
                borrow = partMinus(this.intValue,b,borrow,i);
            }
        }

    }

    private static int partMinus(byte[] a,byte[] b,int borrow,int index){
        if(a[index]-borrow<b[index]){
            a[index] = (byte) (a[index]+10-borrow-b[index]);
            borrow = 1;
        }else{
            a[index] = (byte) (a[index]-borrow-b[index]);
            borrow = 0;
        }

        return borrow;
    }

    public void by(BigNum anotherNum){
        byte[] b = anotherNum.getGathered();
        byte[] a = this.getGathered();

        boolean isResultNegative = anotherNum.isNegative ^ this.isNegative;

        int fCount = anotherNum.getFloatLength()+this.getFloatLength();

        int bLength = b.length;
        int aLength = a.length;

        BigNum[] results = new BigNum[bLength];

        for(int i =0;i<bLength;i++){
            byte c = b[i];
            if(c==0){
                continue;
            }
            results[i] = byOnlyACount(a,c,i);
        }

        BigNum unDotResult = new BigNum(this.intValue.length*2);

        for(BigNum bigNum:results){
            if(bigNum == null){
                continue;
            }
            unDotResult.plus(bigNum);
        }

        unDotResult.divideByFCount(fCount);
        this.setFloatValue(unDotResult.getFloatValue());
        this.setIntValue(unDotResult.getIntValue());
        this.setNegative(isResultNegative);
    }

    /*
    将intValue按照fCount规定的小数点右侧数字数量,切割intValue,并覆盖原有的两个Value;
     */
    public void divideByFCount(int fCount){
        byte[] floatValueNew = new byte[this.intValue.length];
        for(int i =fCount-1;i>=0;i--){
            floatValueNew[fCount-1-i] = this.intValue[i];
        }
        this.setFloatValue(floatValueNew);
        this.moveInt(fCount*-1);
    }

    public int getIntLength(){
        int length = 0;
        for(int i = intValue.length-1; i>=0; i--){
            if(intValue[i] !=0){
                length = i+1;
                break;
            }
        }
        return length;
    }

    public int getFloatLength(){
        int length = 0;
        for(int i = floatValue.length-1; i>=0; i--){
            if(floatValue[i] !=0){
                length = i+1;
                break;
            }
        }
        return length;
    }

    /*
    获取将整数和小数部分去除小数点后连在一起的byte数组
     */
    public byte[] getGathered(){
        int f = this.getFloatLength();
        byte[] gathered = new byte[this.intValue.length];
        for(int i = f-1;i>=0;i--){
            gathered[f-1-i] = this.floatValue[i];
        }
        System.arraycopy(this.intValue,0,gathered,f,this.intValue.length-f);
        return gathered;
    }

    /*
    将a乘以c返回结果
     */
    private static BigNum byOnlyACount(byte[] a,byte c,int move){
        int nextAdd = 0;
        byte[] result = new byte[a.length];
        for(int i = 0; i< a.length; i++){
            result[i] = (byte) (a[i] * c+ nextAdd);
            nextAdd = result[i] /10;
            result[i] %= 10;
        }
        BigNum r = new BigNum(result);
        r.moveInt(move);
        return r;
    }

    /*
    将intValue按照给定的distance移位,不足补零
     */
    public void moveInt(int distance){
        ArrayUtils.move(distance,this.intValue);
    }

    public void moveFloat(int distance){
        ArrayUtils.move(distance,this.floatValue);
    }

    public void deleteFloat(){
        this.floatValue[Math.max(this.getFloatLength()-1,0)] = 0;
    }

    public void appendInt(byte num){
        this.moveInt(1);
        this.intValue[0] = (byte)(num%10);
    }

    public void appendFloat(byte num){
        this.floatValue[this.getFloatLength()] = (byte)(num%10);
    }

    public byte[] getIntValue(){
        return this.intValue;
    }

    public byte[] getFloatValue(){
        return this.floatValue;
    }

    public boolean isNegative(){
        return this.isNegative;
    }

    public void setNegative(boolean isNegative){
        this.isNegative = isNegative;
    }

    public void setIntValue(byte[] intValue){
        this.intValue = intValue;
    }

    /*
    与另一个BigNum比较绝对值大小,如果这个BigNum比本身要大,则返回true
     */
    public boolean compare(BigNum num){
        int aLong = this.getIntLength();
        int bLong = num.getIntLength();

        if(aLong!=bLong){
            return aLong<bLong;
        }

        byte[] a = this.getGathered();
        byte[] b = num.getGathered();
        int maxIndex = Math.min(a.length,b.length) - 1;
        for(int i = maxIndex;i>=0;i--){
            if(a[i] == b[i])
                continue;
            return a[i]<b[i];
        }
        return false;
    }

    public BigNum copy(){
        BigNum r = new BigNum(this.intValue.clone(),this.isNegative);
        r.setFloatValue(this.getFloatValue().clone());
        return r;
    }


}
