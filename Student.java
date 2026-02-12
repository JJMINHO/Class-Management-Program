import java.util.*;

public class Student extends User {
    private List<Subject> subjects = new ArrayList<>();
    private List<Questions> questions = new ArrayList<>();
    //클래스에서 사용할 리스트 선언

    public Student(String id, String pwd, String name, String email) {
        super(id, pwd, name, email);
    }
    //생성자

    public List<Questions> getQuestions() {
        return questions;
    }
    //학생이 했던 질문을 반환하는 메서드

    public List<Subject> getSubjects() {
        return subjects;
    }
    // 학생의 수강 교과목을 반환하는 메서드

    /** ▶ 성적 확인 메서드 **/
    public void grades() {
        System.out.println("성적 확인하기");

        double sum = 0;               // 단위수*학점의 합(전체 평점 연산에 필요)
        double overall_credits = 0; //전체 단위수의 합(전체 평점 연산에 필요)
        boolean anyGraded = false; // 한 과목이라도 학점이 입력된 상태인지 체크

        for (Subject sub : subjects) {
            String grade = sub.getGrade(this.getName());
            if (grade == null || grade.equals("N/A")) {
                System.out.println(sub.getName() + " : 성적 없음");
                continue;
            } //아직 성적이 입력되지 않은 경우
            
            anyGraded = true;
            System.out.println(sub.getName() + " : " + grade);

            int credit = sub.getcredit();
            switch (grade) {
                case "A+":
                    sum += 4.5 * credit;
                    overall_credits += credit;
                    break;
                case "A0":
                    sum += 4.0 * credit;
                    overall_credits += credit;
                    break;
                case "B+":
                    sum += 3.5 * credit;
                    overall_credits += credit;
                    break;
                case "B0":
                    sum += 3.0 * credit;
                    overall_credits += credit;
                    break;
                case "C+":
                    sum += 2.5 * credit;
                    overall_credits += credit;
                    break;
                case "C0":
                    sum += 2.0 * credit;
                    overall_credits += credit;
                    break;
                case "F":
                    overall_credits += credit;
                    break;
                default:
                    break;
            }
        }
        //학점에 따라 유리수로 변환하여 평점 연산

        if (!anyGraded) {
            System.out.println("성적 처리 이전입니다.");
        } else if (overall_credits > 0) {
            double gpa = sum / overall_credits;
            System.out.printf("GPA is %.2f%n", gpa);
        } else {
            System.out.println("수강하신 과목이 없습니다.");
        }
        //성적 출력
    }

    /** ▶ 질의응답 관련 메서드(학생 측) **/
    public void control_questions() {
        Scanner input = new Scanner(System.in);

        System.out.println("원하시는 메뉴를 입력하세요.");
        System.out.println("|| 1. 질문하기 | 2. 답변 확인하기 ||");
        int selection = input.nextInt();
        input.nextLine();

        if (selection == 1) {
            if (Main.professorList.isEmpty()) {
                System.out.println("등록된 교수가 없습니다.");
                return;
            } // 교수 db가 없는 경우 
            
            System.out.println("질문을 보낼 교수님을 선택해주세요:");
            for (int i = 0; i < Main.professorList.size(); i++) {
                Professor p = Main.professorList.get(i);
                System.out.println((i + 1) + ". " + p.getName() + " (" + p.getid() + ")");
            }
            int profChoice = input.nextInt();
            input.nextLine();
            if (profChoice < 1 || profChoice > Main.professorList.size()) {
                System.out.println("잘못된 입력입니다.");
                return;
            }
            Professor selectedProf = Main.professorList.get(profChoice - 1); // 질문을 할 교수 참조

            System.out.print("제목: ");
            String title = input.nextLine();
            System.out.print("질문 내용: ");
            String contents = input.nextLine();

            Questions q = new Questions(title, selectedProf.getName(), contents, this.getName(), "");
            //새로운 Questions 객체 생성

            this.questions.add(q);
            selectedProf.getQuestions().add(q);
            // 학생과 교수 각각의 question 리스트에 추가

            // 즉시 학생, 교수 DB 최신화
            PersonalDB.writePersonalInfo(this);
            PersonalDB.writePersonalInfo(selectedProf);

            System.out.println("질문 등록 완료!");
        }
        // 질문하기 선택
        else if (selection == 2) {
            // 2) 답변 확인하기
            if (questions.isEmpty()) {
                System.out.println("질문한 내용이 없습니다.");
                return;
            }
            System.out.println("==질문 목록==");
            for (int i = 0; i < questions.size(); i++) {
                Questions q = questions.get(i);
                System.out.println((i + 1) + ". " + q.getTitle());
            }

            int order;
            while (true) {
                System.out.print("답변을 확인할 질문 번호를 입력해주세요: ");
                order = input.nextInt();
                input.nextLine();
                if (order < 1 || order > questions.size()) {
                    System.out.println("잘못 입력하셨습니다. 번호를 다시 입력해주세요.");
                } else {
                    break;
                }
            }

            Questions q = questions.get(order - 1);
            System.out.println("질문: " + q.getTitle());
            System.out.println("답변: " + q.getAnswer());
        } 
        // 답변확인 선택
        else {
            System.out.println("잘못 입력하셨습니다.");
        }
    }

    /** ▶ 수강 과목 추가 **/
    public void addSubject(Subject new_subject) {
        subjects.add(new_subject);
    }

    /** ▶ 공지사항 확인 메서드 **/
    public void check_Notice() {
        Scanner input = new Scanner(System.in);

        List<Subject> my_subjects = this.getSubjects();
        if (my_subjects == null || my_subjects.isEmpty()) {
            System.out.println("수강 과목이 없습니다.");
            return;
        }

        for (int i = 1; i <= my_subjects.size(); i++) {
            System.out.println(i + ". " + my_subjects.get(i - 1).getName());
        }

        while (true) {
            System.out.print("공지를 확인할 과목의 번호를 입력하세요: ");
            int sel = input.nextInt();
            input.nextLine();
            if (sel > 0 && sel <= my_subjects.size()) {
                Subject target_subject = my_subjects.get(sel - 1);
                target_subject.showNotice();
                return;
            } else {
                System.out.println("잘못 입력하셨습니다. 다시 입력해주세요.");
            }
        }
    }

    @Override
    public void menu() {
        Scanner input = new Scanner(System.in);

        while (true) {
            if (subjects.size() == 0) {
                System.out.println("수강 과목이 없습니다. 로그아웃!");
                return;
            }

            System.out.println("원하시는 메뉴를 입력하세요");
            System.out.println("|| 1. 성적 확인 | 2. 질의응답 | 3. 공지사항 확인 | 4. 로그아웃 ||");

            int selection = input.nextInt();
            input.nextLine();

            switch (selection) {
                case 1:
                    grades();
                    break;
                case 2:
                    control_questions();
                    break;
                case 3:
                    check_Notice();
                    break;
                case 4:
                    return; // 로그아웃
                default:
                    System.out.println("잘못 입력하셨습니다.");
                    break;
            }
        }
    }
    //로그인시 메뉴 선택 메서드
}