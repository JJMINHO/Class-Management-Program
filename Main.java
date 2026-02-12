import java.io.File;
import java.util.*;

public class Main {
    public static List<Student> studentList   = new ArrayList<>(); //학생 명단
    public static List<Professor> professorList = new ArrayList<>(); // 교수 명단
    public static List<User> userList         = new ArrayList<>(); // 전체 이용자 명단
    public static List<Subject> subjectList   = new ArrayList<>(); // 교과목 명단
    //학사관리 프로그램에서 사용할 리스트 선언
    
    public static void main(String[] args) {
        UserDB userDB       = new UserDB();
        SubjectDB lectureDB = new SubjectDB();
        //유저, 교과목 객체 선언

        // 1. 사용자, 교과목 리스트 초기화 및 읽어오기
        studentList.clear();
        professorList.clear();
        userList.clear();
        subjectList.clear();
        //사용자(학생·교수) 리스트 초기화

        userDB.read("studentList.txt");     // Main.studentList, Main.userList에 학생 추가
        userDB.read("professorList.txt");   // Main.professorList, Main.userList에 교수 추가
        lectureDB.read("subjectList.txt");  // Main.subjectList에 Subject 객체 추가

        // 3. 과목별 파일이 없으면 파일 생성
        for(int i = 0; i < subjectList.size(); i++) 
        {   
            Subject subj = subjectList.get(i); // 루프의 매 반복마다 새로운 subject 객체 생성
            String fileName = "subject_" + subj.getName() + ".txt";
            File f = new File(fileName);
            if (!f.exists()) {
                lectureDB.writeDetails(subj);
            }
        }

        // 4. 과목별 파일에서 “학생·성적·학점”과 “공지사항”을 메모리로 복원
        for (Subject subj : subjectList) {
            lectureDB.readDetails(subj);
            // readDetails 내부에서 Score.setGrade(...)까지 하므로, 여기서는 cal_gpa 호출하지 않음
        }

        // 5. 학생 개인 파일에서 “수강 과목”과 “질문 리스트” 복원
        for (Student stu : studentList) {
            PersonalDB.readPersonalInfo(stu);
        }

        // 6. 학생 개인 정보에만 있고 과목 scoringList에 없는 경우, scoringList 동기화
        for (Student stu : studentList) {
            for (Subject enrolled : stu.getSubjects()) {
                boolean exists = false;
                for (Score sc : enrolled.getScoringList()) {
                    if (sc.getStudent().getid().equals(stu.getid())) {
                        exists = true;
                        break;
                    }
                }
                if (!exists) {
                    // 수강 인원 추가시, 원점수=0, 결석=0, 학점="N/A"로 리스트에 추가
                    Score newSc = new Score(stu, 0, 0);
                    newSc.setGrade("N/A");
                    enrolled.getScoringList().add(newSc);
                }
            }
        }

        // 7. “자동 학점 계산”:
        //    과목별 scoringList에 학점이 N/A인 학생이 하나라도 있으면 cal_gpa() 호출하여 학점 계산
        for (Subject subj : subjectList) {
            List<Score> sl = subj.getScoringList();
            if (sl.isEmpty()) continue;

            boolean needCalc = false;
            for (Score sc : sl) {
                if (sc.getGrade().equals("N/A")) {
                    needCalc = true;
                    break;
                }
            }

            if (needCalc) {
                // 모든 raw score·absence가 들어 왔다고 가정하고, grade 재계산
                subj.cal_gpa();  
                // cal_gpa() 내부에서 각 sc.setGrade(...) 후 writeDetails(subj) 호출함

                // → 여기서 학생 개인 파일에도 방금 계산된 grade를 반영
                for (Score sc : sl) {
                    PersonalDB.writePersonalInfo(sc.getStudent());
                }
            }
        }

        // 8. 6단계에서 보강된 신규 학생(grade="N/A")이 포함된 과목들은 writeDetails로 한번 더 덮어쓰기
        for (Subject subj : subjectList) {
            lectureDB.writeDetails(subj);
        }

        // 9. 교과목 리스트의 담당 교수 정보를 기반으로, 각 교수 클래스에 담당교과목 최신화
        for (Subject subj : subjectList) {
            for (Professor prof : professorList) {
                if (prof.getName().equals(subj.getProfessor())) {
                    boolean already = false;
                    for (Subject ex : prof.getSubjects()) {
                        if (ex.getName().equals(subj.getName())) {
                            already = true;
                            break;
                        }
                    }
                    if (!already) {
                        prof.getSubjects().add(subj);
                    }
                    break;
                }
            }
        }

        // 10) 로그인·메뉴 루프
        Scanner input = new Scanner(System.in);
        Manager admin = new Manager("admin", "1q2w3e4r", "administrator", "admin@seoultech.ac.kr");

        while (true) {
            User visitor = null;

            System.out.println("학생은 1번, 교수는 2번, 관리자는 3번, 프로그램 종료는 그 외의 번호를 눌러주세요.");
            int menu = input.nextInt();
            input.nextLine();

            if ((menu != 1 && menu != 2 && menu != 3) || menu == 0) {
                System.out.println("프로그램 종료");
                System.exit(0);
            }

            if (studentList.isEmpty() && menu == 1) {
                System.out.println("학사관리 프로그램에 등록된 학생이 없습니다.");
                break;
            }
            if (professorList.isEmpty() && menu == 2) {
                System.out.println("학사관리 프로그램에 등록된 교수가 없습니다.");
                break;
            }

            System.out.print("학번 / 사번 : ");
            String id = input.nextLine();
            System.out.print("PASSWORD : ");
            String passwd = input.nextLine();

            if (menu == 1) {
                for (Student s : studentList) {
                    if (s.getid().equals(id) && s.getpw().equals(passwd)) {
                        visitor = s;
                        break;
                    }
                }
            } else if (menu == 2) {
                for (Professor p : professorList) {
                    if (p.getid().equals(id) && p.getpw().equals(passwd)) {
                        visitor = p;
                        break;
                    }
                }
            } else if (menu == 3) {
                if (admin.id.equals(id) && admin.pwd.equals(passwd)) {
                    visitor = admin;
                }
            }

            if (visitor == null) {
                System.out.println("학번/사번 혹은 비밀번호가 틀립니다.");
                continue;
            } else {
                System.out.println("로그인!");
                // 로그인 직후, 개인 파일(과목+질문)만 다시 복원
                PersonalDB.readPersonalInfo(visitor);
            }

            visitor.menu();
        }

        // 11) 종료 전 데이터 저장
        userDB.write("studentList.txt");
        userDB.write("professorList.txt");
        userDB.write("userList.txt");
        lectureDB.write("subjectList.txt");
        for (Subject subj : subjectList) {
            lectureDB.writeDetails(subj);
        }
    }
}