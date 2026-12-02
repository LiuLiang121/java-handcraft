import java.util.Arrays;
import java.util.List;

public class Data {
    public static List<Student> students() {
        return Arrays.asList(
                new Student(1, "张三", "男", "一班", 92, 20),
                new Student(2, "李四", "女", "一班", 78, 21),
                new Student(3, "王五", "男", "二班", 85, 22),
                new Student(4, "赵六", "女", "二班", 96, 20),
                new Student(5, "钱七", "男", "三班", 58, 23),
                new Student(6, "孙八", "女", "三班", 73, 21),
                new Student(7, "周九", "男", "一班", 88, 22),
                new Student(8, "吴十", "女", "二班", 91, 20),
                new Student(9, "郑一", "男", "三班", 64, 24),
                new Student(10, "王二", "女", "一班", 99, 21)
        );
    }
}