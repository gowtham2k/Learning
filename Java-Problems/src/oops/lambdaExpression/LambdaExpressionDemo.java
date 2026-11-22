package oops.lambdaExpression;

public class LambdaExpressionDemo {
    void main(){

        Operations o1 = new Operations() {
            @Override
            public int add(int a, int b){
                return a+b;
            }
        };
        System.out.println(o1.add(10,20));

        /*
        Are we creating an object of the interface here?
        Not exactly! We are creating an object of an anonymous class that implements the Operation interface.
        Conceptually, Java treats it like this:

        Operations (interface)
        Declares add()

        Anonymous class
        Implements add()

        Object of anonymous class
        Referenced by o1


        The important distinction:
        - Operation is the reference type.
        - The anonymous class is the actual class of the object.
        - o1 is the reference variable holding that object.
**/

        OperationsImpl o2 = new OperationsImpl();
        System.out.println(o2.add(12,13));


        // we can short this using lambda expressions, instead of writing anonymous inner class or implementing the
        // interface and creating the impl class ie, OperationsImpl - we can simply use the lambda expression
        Operations o3 = (a, b) -> a+b;
        System.out.println(o3.add(13,15));
    }
}
