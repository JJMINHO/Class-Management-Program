public class Questions {
    private String title;
    private String professor;   // 학생이 질문할 때 지정하는 교수 이름
    private String contents;    // 질문 내용
    private String answer;      // 교수의 답변
    private String student;     // 질문을 올린 학생 이름

    public Questions(String title, String professor, String contents, String student, String answer) {
        this.title = title;
        this.professor = professor;
        this.contents = contents;
        this.student = student;
        this.answer = answer;
    }
    //생성자

    public String getTitle() {
        return title;
    }
    //질문 제목 반환 메서드

    public String getProfessor() {
        return professor;
    }
    //질문 받은 교수를 반환하는 메서드

    public String getStudentName() {
        return student;
    }
    //질문을 올린 학생 이름을 반환하는 메서드

    public String getContent() {
        return contents;
    }
    //질문 내용을 반환하는 메서드

    public String getAnswer() {
        return answer;
    }
    //질문 답변을 반환하는 메서드

    public void setAnswer(String answer) {
        this.answer = answer;
    }
    //질문에 답변을 입력하기 위한 메서드

    @Override
    public String toString() {
        if (answer != null && !answer.isEmpty()) {
            return "답변 : " + answer;
        } else {
            return "답변 이전입니다.";
        }
    }
}