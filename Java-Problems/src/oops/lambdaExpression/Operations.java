package oops.lambdaExpression;

@FunctionalInterface
public interface Operations {

    int add(int a, int b);

    default int sub(int a, int b){
        return a-b;
    }
}
