import java.util.*;

public class Subject {
    private String name;        // 과목 이름
    private String professor;   // 담당 교수 이름
    private int code;           // 강의 코드 (1: 한국어, 2: 영어)
    private int credit;         // 학점(단위 수)

    private List<Score> scoringList = new ArrayList<>();
    private List<Notice> notices    = new ArrayList<>();
    //클래스에서 사용할 리스트 선언

    public Subject(String name, String professor, int code, int credit) {
        this.name      = name;
        this.professor = professor;
        this.code      = code;
        this.credit    = credit;
    }
    //생성자

    public String getName() {
        return name;
    }
    //과목 이름 반환 메서드

    public String getProfessor() {
        return professor;
    }
    //담당 교수 이름 반환 메서드

    public int getCode() {
        return code;
    }
    // 교과목 코드 반환 메서드

    public int getcredit() {
        return credit;
    }
    // 교과목 단위 수 반환 메서드

    public List<Score> getScoringList() {
        return scoringList;
    }
    // scoringList 반환 메서드

    public List<Notice> getNotices() {
        return notices;
    }
    //notices 리스트 반환 메서드

    public String getGrade(String stu) {
        for (Score s : scoringList) {
            if (s.getStudent().getName().equals(stu)) {
                return s.getGrade();
            }
        }
        return "N/A";
    }
    // 특정 학생의 학점 반환 메서드

    public void addScore(Student s, int rawScore, int absence) {
        // 새 Score 객체 생성
        Score sc = new Score(s, rawScore, absence);
        sc.setGrade("N/A");  // 아직 등급 미정
        scoringList.add(sc);

        // SubjectDB를 통해 바로 DB 최신화
        SubjectDB db = new SubjectDB();
        db.writeDetails(this);
    }
    //수강생이 추가된 경우 사용하는 메서드

    public void cal_gpa() {
        scoringList.sort((a, b) -> b.getScore() - a.getScore());
        //리스트를 원점수에 따라 내림차순 정렬
        int total = scoringList.size();
        for (int i = 0; i < total; i++) {
            Score sc = scoringList.get(i);
            double ratio = (i + 1) / (double) total;
            String grade;
            if (code == 1) {
                if (ratio <= 0.15)      grade = "A+";
                else if (ratio <= 0.30) grade = "A0";
                else if (ratio <= 0.50) grade = "B+";
                else if (ratio <= 0.70) grade = "B0";
                else if (ratio <= 0.85) grade = "C+";
                else                    grade = "C0";
            } // 한국어 강의 학점 계산
            else {
                if (ratio <= 0.20)      grade = "A+";
                else if (ratio <= 0.40) grade = "A0";
                else if (ratio <= 0.60) grade = "B+";
                else if (ratio <= 0.80) grade = "B0";
                else if (ratio <= 0.90) grade = "C+";
                else                    grade = "C0";
            } // 영어 강의 학점 계산
            if (sc.getAbsence() > 3) {
                grade = "F";
            } // 결석 3회 이상인 경우 F학점 부여
            sc.setGrade(grade);
            //성적 입력
        }

        // 계산이 끝나면 파일 업데이트
        SubjectDB db = new SubjectDB();
        db.writeDetails(this);
    }
    // 전체 학생 성적 계산을 위한 메서드

    public void addNotice(Notice new_notice) {
        notices.add(new_notice);
        SubjectDB db = new SubjectDB();
        db.writeDetails(this);
    }
    //공지를 추가하는 메서드

    public void showNotice() {
        Scanner input = new Scanner(System.in);

        if (notices.isEmpty()) {
            System.out.println("등록된 공지사항이 없습니다.");
            return;
        }

        System.out.println("확인하실 공지의 번호를 입력해주세요");
        for (int i = 0; i < notices.size(); i++) {
            System.out.println((i + 1) + ". " + notices.get(i).showtitle());
        }

        while (true) {
            int order = input.nextInt();
            input.nextLine();
            if (order >= 1 && order <= notices.size()) {
                Notice nt = notices.get(order - 1);
                System.out.println("제목 : " + nt.showtitle());
                System.out.println(nt.contents());
                return;
            } else {
                System.out.println("잘못 입력하셨습니다. 다시 입력해주세요.");
            }
        }
    }
    //공지사항을 출력하는 메서드

    public void insert_Student(Student new_student, int rawScore, int absence) {
        Score sc = new Score(new_student, rawScore, absence);
        sc.setGrade("N/A");
        scoringList.add(sc);
        SubjectDB db = new SubjectDB();
        db.writeDetails(this);
    }
    // 관리자가 수강정정 시 사용 (Score 없이 기본값 0,0 넣음) → 파일로 바로 저장

    public void showallgrades() {
        for (Score s : scoringList) {
            System.out.println("|" + s.getStudent().getName()
                + "| " + s.getScore() + "점 / 결석 " + s.getAbsence()
                + "회 / 학점: " + s.getGrade());
        }
    }
    // 교과목 전체점수 출력 메서드
}