import java.util.*;
import java.util.stream.*;

public class StreamExercises {

    public static void main(String[] args) {
        // 每写完一题，就把对应的调用打开注释，跑一次，看输出对不对
        // q1(); q2(); q3();
        System.out.println("先把 q1 写完再跑");
        q1();
        q2();
        q3();
        q4();
        q5();
        q6();
        q7();
        q8();



    }

    // 第 1 题：把所有学生的姓名收集成一个 List<String>
    static void q1() {
        List<Student> list = Data.students();
        //System.out.println(list);
        // 在这里写你的代码
        List <String> names = list.stream().map(Student::getName).collect(Collectors.toList());
        System.out.println(names);

    }
    static void q2() {
        List<Student> list = Data.students();
        List<Student> result =
                list.stream()
                        .filter(x -> x.getScore() >= 90)
                        .collect(Collectors.toList());
        System.out.println(result);

    }
    static void q3() {
        List<Student> list = Data.students();
        Map<String, List<Student>>map = list.stream()
                .collect(Collectors.groupingBy(Student::getClassName));
        System.out.println(map);
    }
    static void q4() {
        List<Student> list = Data.students();
        Map<String, Long> map = list.stream()
                .collect(Collectors.groupingBy(
                        Student::getClassName,
                        Collectors.counting()
                ));
        System.out.println(map);

    }
    static void q5() {

        List<Student> list = Data.students();
        Map<String, Double> map = list.stream()
                .collect(Collectors.groupingBy(
                        Student::getClassName,
                        Collectors.averagingDouble(Student::getScore)
                ));
        System.out.println(map);

    }
    static void q6() {
        List<Student> list = Data.students();

        int total = list.stream()
                .mapToInt(Student::getScore)   // 变成"整数流"
                .sum();                        // 求和

        System.out.println("总分: " + total);
    }
    static void q7() {
        List<Student> list = Data.students();

        List<Student> sorted = list.stream()
                .sorted(Comparator.comparingInt(Student::getScore).reversed())   // 按分数比，再反转
                .collect(Collectors.toList());

        sorted.forEach(System.out::println);
    }
    static void q8() {
        List<Student> list = Data.students();

        List<String> classes = list.stream()
                .map(Student::getClassName)   // 变成一串班级名（有重复）
                .distinct()                    // 去重
                .collect(Collectors.toList());

        System.out.println(classes);
    }

}