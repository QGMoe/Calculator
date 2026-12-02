package top.qiguaiaaaa.calculator.utils;

public class ArrayUtils {
    public static void move(int distance,byte[] target){
        if(distance >0){
            for(int i = target.length-1; i>=0; i--){
                perMove(i,distance,target);
            }
        }else if(distance <0){
            for(int i = 0; i< target.length; i++){
                perMove(i,distance,target);
            }
        }
    }

    public static void perMove(int i, int distance,byte[] target){
        int index = i+distance;
        if(index>= target.length || index<0){
            return;
        }
        target[index] = target[i];
        target[i] = 0;
    }
}
