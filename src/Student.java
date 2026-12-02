public class Student {
    private int id;
    private String name;
    private String gender;    // "男" / "女"
    private String className;  // "一班" / "二班" / "三班"
    private int score;
    private int age;

    public Student(int id, String name, String gender, String className, int score, int age) {
        this.id = id;
        this.name = name;
        this.gender = gender;
        this.className = className;
        this.score = score;
        this.age = age;
    }

    public int getId() { return id; }
    public String getName() { return name; }
    public String getGender() { return gender; }
    public String getClassName() { return className; }
    public int getScore() { return score; }
    public int getAge() { return age; }

    @Override
    public String toString() {
        return name + "(" + className + "," + score + ")";
    }
}