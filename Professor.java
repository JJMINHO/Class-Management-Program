import java.util.*;

public class Professor extends User {
    private List<Subject> subjects;
    private List<Questions> questions = new ArrayList<>();

    public Professor(String id, String pwd, String name, String email) {
        super(id, pwd, name, email);
        subjects = new ArrayList<>();
    }

    public List<Subject> getSubjects() {
        return subjects;
    }

    public List<Questions> getQuestions() {
        return questions;
    }

    /** ▶ 공지사항 등록 메서드 **/
    public void notice() {
        Scanner input = new Scanner(System.in);

        if (subjects.isEmpty()) {
            System.out.println("담당 과목이 없습니다.");
            return;
        }

        System.out.println("어떤 과목의 공지사항을 등록하시겠습니까?");
        for (int i = 0; i < subjects.size(); i++) {
            System.out.println((i + 1) + ". " + subjects.get(i).getName());
        }

        int sel = input.nextInt();
        input.nextLine();

        if (sel < 1 || sel > subjects.size()) {
            System.out.println("잘못 입력하셨습니다.");
            return;
        }

        Subject target = subjects.get(sel - 1);
        // 공지사항을 입력할 교과목의 객체 선언

        System.out.print("제목: ");
        String title = input.nextLine();
        System.out.print("공지내용: ");
        String content = input.nextLine();

        Notice new_notice = new Notice(title, content);  // 새로운 공지사항 객체 선언
        target.addNotice(new_notice); // 객체에 새로운 공지사항 등록


        // 교수 개인 파일에도 맨 마지막에 공지사항이 추가된 상태로 저장
        PersonalDB.writePersonalInfo(this);

        System.out.println("공지 완료!");
    }

    /** ▶ 성적 입력 메서드 (학생 번호 선택 방식) **/
    public void evaluates() {
        Scanner input = new Scanner(System.in);

        if (subjects.isEmpty()) {
            System.out.println("담당 과목이 없습니다.");
            return;
        }

        System.out.println("성적을 입력할 과목의 번호를 선택하세요:");
        for (int i = 0; i < subjects.size(); i++) {
            System.out.println((i + 1) + ". " + subjects.get(i).getName());
        }

        int choice = input.nextInt();
        input.nextLine();
        if (choice < 1 || choice > subjects.size()) {
            System.out.println("잘못된 입력입니다.");
            return;
        }

        Subject ping = subjects.get(choice - 1);

        // 해당 과목에 등록된 학생 목록 출력
        List<Score> scoringList = ping.getScoringList();
        if (scoringList.isEmpty()) {
            System.out.println("이 과목에 등록된 학생이 없습니다.");
            return;
        }

        System.out.println("성적을 입력할 학생을 선택하세요:");
        for (int i = 0; i < scoringList.size(); i++) {
            Student s = scoringList.get(i).getStudent();
            System.out.println((i + 1) + ". " + s.getName() + " (" + s.getid() + ")");
        }

        int stuChoice = input.nextInt();
        input.nextLine();
        if (stuChoice < 1 || stuChoice > scoringList.size()) {
            System.out.println("잘못된 입력입니다.");
            return;
        }

        Student target = scoringList.get(stuChoice - 1).getStudent();

        System.out.print("원점수 입력: ");
        int score = input.nextInt();
        System.out.print("결석 수 입력: ");
        int absence = input.nextInt();
        input.nextLine();

        // 1) 기존 Score 객체가 있으면 덮어쓰기, 없으면 새로 추가
        boolean found = false;
        for (int i = 0; i < scoringList.size(); i++) {
            Score sc = scoringList.get(i);
            if (sc.getStudent().getid().equals(target.getid())) {
                Score newSc = new Score(target, score, absence);
                newSc.setGrade("N/A");  // 나중에 cal_gpa()가 실행되어 실제 학점이 매겨짐
                scoringList.set(i, newSc);
                found = true;
                break;
            }
        }
        if (!found) {
            // 과목에 등록된 적이 없는 학생이라면 addScore → 내부에서 cal_gpa() + writeDetails 호출됨
            ping.addScore(target, score, absence);
        } else {
            // 덮어쓴 뒤 전체 학점 재계산
            ping.cal_gpa();  // internal: sc.setGrade(...) + SubjectDB.writeDetails(ping)
        }

        // 교수 개인 파일에도 즉시 업데이트 (성적 정보 반영)
        PersonalDB.writePersonalInfo(this);

        System.out.println("성적 입력 및 학점 계산 완료!");
    }

    /** ▶ 학생으로부터 받은 질문을 리스트에 추가 **/
    public void addQuestion(Questions q) {
        questions.add(q);
    }

    /** ▶ 질문 답변 메서드 (교수 측) **/
    public void answers() {
        Scanner input = new Scanner(System.in);

        if (questions.isEmpty()) {
            System.out.println("받은 질문이 없습니다.");
            return;
        }

        System.out.println("==받은 질문 목록==");
        for (int i = 0; i < questions.size(); i++) {
            Questions q = questions.get(i);
            System.out.println((i + 1) + ". " + q.getTitle());
        }

        System.out.print("답변하실 질문 번호를 입력해주세요: ");
        int qnum = input.nextInt();
        input.nextLine();
        if (qnum < 1 || qnum > questions.size()) {
            System.out.println("잘못 입력하셨습니다.");
            return;
        }

        Questions selected = questions.get(qnum - 1);
        System.out.println("질문 내용: " + selected.getContent());
        System.out.print("답변 입력: ");
        String solution = input.nextLine();
        selected.setAnswer(solution);

        // 학생 측 질문 리스트에도 동일한 제목·교수인 경우 답변 동기화
        for (Student s : Main.studentList) {
            for (Questions stu_q : s.getQuestions()) {
                if (stu_q.getTitle().equals(selected.getTitle())
                        && stu_q.getProfessor().equals(this.getName())) {
                    stu_q.setAnswer(solution);
                }
            }
        }

        // 1) 교수 개인 파일에 저장
        PersonalDB.writePersonalInfo(this);

        // 2) 해당 질문을 받은 학생 개인 파일만 덮어쓰기
        for (Student s : Main.studentList) {
            for (Questions stu_q : s.getQuestions()) {
                if (stu_q.getTitle().equals(selected.getTitle())
                        && stu_q.getProfessor().equals(this.getName())) {
                    PersonalDB.writePersonalInfo(s);
                    break;
                }
            }
        }

        System.out.println("답변 등록 완료!");
    }

    /** ▶ 담당 과목 추가 (Manager.new_subject 등에서 호출) **/
    public void addSubject(Subject sub) {
        // 중복 검사
        for (Subject s : subjects) {
            if (s.getName().equals(sub.getName())) {
                return;
            }
        }
        subjects.add(sub);
        // 추가 즉시 교수 개인 파일에도 업데이트
        PersonalDB.writePersonalInfo(this);
    }

    @Override
    public void menu() {
        Scanner input = new Scanner(System.in);

        while (true) {
            System.out.println("|| 1. 공지 등록 | 2. 성적 입력 | 3. 질문 답변 | 4. 로그아웃 ||");
            int selection = input.nextInt();
            input.nextLine();

            switch (selection) {
                case 1:
                    notice();
                    break;
                case 2:
                    evaluates();
                    break;
                case 3:
                    answers();
                    break;
                case 4:
                    // 로그아웃 전에 개인 파일 업데이트
                    PersonalDB.writePersonalInfo(this);
                    return;
                default:
                    System.out.println("잘못 입력하셨습니다.");
            }
        }
    }
}