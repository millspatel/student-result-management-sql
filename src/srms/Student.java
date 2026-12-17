package srms;

public class Student {

    private int studentId;
    private String rollNo;
    private String name;
    private String branch;
    private int semester;

    public Student(int studentId, String rollNo, String name, String branch, int semester) {
        this.studentId = studentId;
        this.rollNo = rollNo;
        this.name = name;
        this.branch = branch;
        this.semester = semester;
    }

    public Student(String rollNo, String name, String branch, int semester) {
        this(0, rollNo, name, branch, semester);
    }

    public int getStudentId() {
        return studentId;
    }

    public void setStudentId(int studentId) {
        this.studentId = studentId;
    }

    public String getRollNo() {
        return rollNo;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getBranch() {
        return branch;
    }

    public void setBranch(String branch) {
        this.branch = branch;
    }

    public int getSemester() {
        return semester;
    }

    public void setSemester(int semester) {
        this.semester = semester;
    }

    @Override
    public String toString() {
        return String.format("%-4d %-11s %-20s %-6s sem %d", studentId, rollNo, name, branch, semester);
    }
}
