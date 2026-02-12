public class Score {
    private Student student; // 수강생 개인의 객체
    private int score; // 점수
    private int absence; // 결석 수
    private String grade; // 학점

    public Score(Student student, int score, int absence) {
        this.student = student;
        this.score = score;
        this.absence = absence;
        this.grade = "N/A";
    }
    //생성자

    public Student getStudent() {
        return student;
    }
    //학생 객체를 반환하는 메서드

    public int getScore() {
        return score;
    }
    // 점수를 반환하는 메서드

    public int getAbsence() {
        return absence;
    }
    //결석 수를 반환하는 메서드

    public String getGrade() {
        return grade;
    }
    //학점을 반환하는 메서드

    public void setGrade(String grade) {
        this.grade = grade;
    }
    //학점을 입력하는 메서드
}