package _test;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.concurrent.Callable;

public class test {
    static String f(Runnable r) { return "R"; }
    static String f(Callable<Integer> c) { return "C"; }

    static String g(Object o) { return "O"; }
    static String g(long l) { return "L"; }
    static String g(Integer... i) { return "V"; }

    public static void main(String[] args) {
        List<Object> out = new ArrayList<>();

        out.add(f(() -> { throw new IllegalStateException(); }));   // 1

        char ch = 'x';
        out.add(g(ch));                                              // 2
        out.add(g((Integer) 5));                                     // 3

        int i = 0;
        out.add(true ? 'a' : 0);                                     // 4
        out.add(true ? 'a' : i);                                     // 5

        Integer n = null;
        try {
            Integer r = false ? 1 : n;                               // 6
            out.add(r);
        } catch (NullPointerException e) {
            out.add("NPE");
        }

        int[] arr = new int[3];
        int k = 0;
        arr[k] = k = 2;                                              // 7
        out.add(Arrays.toString(arr));

        short s = 1;
        s += 70000;                                                  // 8
        out.add(s);

        int x = 5;
        x += x++ + ++x;                                              // 9
        out.add(x);

        Integer a = 1000, b = 1000;
        out.add(a <= b && a >= b && a != b);                         // 10

        System.out.println(out);
    }
}
