import java.util.*;
import java.io.File; 

public class Manager extends User {

    //Manager 클래스의 생성자
    public Manager(String id, String pwd, String name, String email) {
        super(id, pwd, name, email);
    }

    // 비밀번호/이메일 변경 메서드
    public void changing() {
        if (Main.userList.size() == 0) {
            System.out.println("변경할 정보가 없습니다.");
            return;
        }

        try{
            Scanner input = new Scanner(System.in);
            System.out.println("학생정보 수정은 1번, 교수 정보 수정은 2번을 입력해주세요");
            int sel = input.nextInt(); // 메서드에서 메뉴 선택을 위한 sel 변수 선언
            input.nextLine(); // 입력 버퍼를 비우기 위해 선언

            System.out.println("원하시는 메뉴를 입력해주세요.");
            System.out.print("|| 1. 비밀번호 변경 | 2. 이메일 변경 ||");
            sel = input.nextInt();
            input.nextLine();

            if (sel == 1) {
                System.out.println("비밀번호 변경을 원하는 이용자의 학번또는 사번을 입력해주세요");
                String id = input.nextLine();
                for (User u : Main.userList) {
                    if (u.id.equals(id)) {
                        System.out.print("새로운 비밀번호를 입력하세요: ");
                        u.pwd = input.nextLine();
                        PersonalDB.writePersonalInfo(u); // 비밀번호 변경 후, 개인별 db도 최신화
                        System.out.println("비밀번호 변경이 완료되었습니다.");
                        return;
                    }
                }
            System.out.println("학번 또는 사번을 잘못 입력하셨습니다.");

            } // 비밀번호 변경시
        
            else if (sel == 2) {
                System.out.println("이메일 변경을 원하는 이용자의 학번 또는 사번을 입력해주세요");
                String id = input.nextLine();
                for (User u : Main.userList) {
                    if (u.id.equals(id)) {
                        System.out.print("새로운 이메일을 입력하세요: ");
                        u.email = input.nextLine();
                        PersonalDB.writePersonalInfo(u); // 이메일 변경 후, 개인별 db도 최신화
                        System.out.println("이메일 변경이 완료되었습니다.");
                        return;
                    }
                }
                System.out.println("학번 또는 사번을 잘못 입력하셨습니다.");
            } // 이메일 변경시
            else {
                System.out.println("잘못 입력하셨습니다.");
            }
        }
        catch(InputMismatchException e) {
            System.out.println("숫자만 입력해 주십시오.");
        }
    }

    // 교수·학생 등록
    public void register() {
        Scanner input = new Scanner(System.in);
        System.out.println("학생을 추가하시려면 1번, 교수를 추가하시려면 2번을 입력해주세요.");
        int selection = input.nextInt();
        input.nextLine();

        System.out.print("학번 또는 사번을 입력해주세요: ");
        String id = input.nextLine();
        System.out.print("비밀번호를 입력해주세요: ");
        String password = input.nextLine();
        System.out.print("이름을 입력해주세요: ");
        String name = input.nextLine();
        System.out.print("이메일 주소를 입력해주세요: ");
        String email = input.nextLine();

        if (selection == 1) {
            Student member = new Student(id, password, name, email);
            Main.studentList.add(member);
            Main.userList.add(member);
            //각각 학생, 유저 명단에 인원 추가
            PersonalDB.writePersonalInfo(member);
            //추가한 인원의 개인 DB 생성
        } else if (selection == 2) {
            Professor member = new Professor(id, password, name, email);
            Main.professorList.add(member);
            Main.userList.add(member);
            //각각 교수, 유저 명단에 인원 추가
            PersonalDB.writePersonalInfo(member);
            //추가한 인원의 개인 DB 생성
        } else {
            System.out.println("잘못 입력하셨습니다.");
        }
    }

    // ▶ 교수·학생 삭제 (삭제 후 studentList/professorList/userList 에서 제거, 개인 파일 지우고 과목 DB에서도 삭제)
    public void delete() {
        if (Main.userList.size() == 0) {
            System.out.println("삭제할 정보가 없습니다.");
            return;
        }

        Scanner input = new Scanner(System.in);
        System.out.println("학생을 삭제하시려면 1번을, 교수를 삭제하시려면 2번을 입력해주세요.");
        int selection = input.nextInt();
        input.nextLine();

        System.out.print("삭제할 사용자의 ID를 입력해주세요: ");
        String deletedID = input.nextLine();

        if (selection == 1) {
            Student toRemove = null;
            for (Student s : Main.studentList) {
                if (s.getid().equals(deletedID)) {
                    toRemove = s;
                    break;
                }
            }
            if (toRemove != null) {
                // 1) studentList, userList에서 제거
                Main.studentList.remove(toRemove);
                Main.userList.remove(toRemove);
                // 2) 개인 파일 지우기
                File f = new File("user_" + deletedID + ".txt");
                if (f.exists()) f.delete();
                // 3) 이 학생이 등록된 모든 과목의 scoringList에서도 제거, 파일 업데이트
                SubjectDB db = new SubjectDB();
                for (Subject subj : Main.subjectList) {
                    subj.getScoringList().removeIf(sc -> sc.getStudent().getid().equals(deletedID));
                    db.writeDetails(subj);
                }
                return;
            }
            System.out.println("ID를 잘못 입력하셨습니다.");

        } else if (selection == 2) {
            Professor toRemove = null;
            for (Professor p : Main.professorList) {
                if (p.getid().equals(deletedID)) {
                    toRemove = p;
                    break;
                }
            }
            if (toRemove != null) {
                // 1) professorList, userList에서 제거
                Main.professorList.remove(toRemove);
                Main.userList.remove(toRemove);
                // 2) 개인 파일 지우기
                File f = new File("user_" + deletedID + ".txt");
                if (f.exists()) f.delete();
                // 3) 담당 과목이었던 과목들은 삭제하거나, 교수명만 공백으로 처리
                SubjectDB db = new SubjectDB();
                for (Subject subj : Main.subjectList) {
                    if (subj.getProfessor().equals(toRemove.getName())) {
                        // “담당교수” 필드를 공백으로 처리
                        subj = new Subject(subj.getName(), "", subj.getCode(), subj.getcredit());
                    }
                    db.writeDetails(subj);
                }
                return;
            }
            System.out.println("ID를 잘못 입력하셨습니다.");

        } else {
            System.out.println("잘못 입력하셨습니다.");
        }
    }

    // ▶ 새 과목 등록 (과목 생성 후 subjectList에 추가, 과목DB·교수 개인 파일 업데이트)
    public void new_subject() {
        Scanner input = new Scanner(System.in);
        System.out.println("강의명을 입력해주세요.");
        String name = input.nextLine();

        System.out.println("담당 교수를 선택해주세요.");
        for (int i = 0; i < Main.professorList.size(); i++) {
            System.out.println((i + 1) + ". " + Main.professorList.get(i).getName());
        }

        int sel;
        while (true) {
            sel = input.nextInt() - 1;
            input.nextLine();
            if (sel >= 0 && sel < Main.professorList.size()) {
                break;
            } else {
                System.out.println("잘못 입력하셨습니다. 다시 입력해주세요.");
            }
        }

        String professor = Main.professorList.get(sel).getName();

        System.out.println("교과목 코드를 입력해주세요. (1: 한국어 강의 / 2: 영어 강의)");
        int code = input.nextInt();
        input.nextLine();

        System.out.println("학점 단위 수를 입력해주세요.");
        int credit = input.nextInt();
        input.nextLine();

        Subject s = new Subject(name, professor, code, credit);
        Main.subjectList.add(s);

        // 교수 명단 최신화
        SubjectDB lectDB = new SubjectDB();
        lectDB.write("subjectList.txt");

        // 교수 개인 DB 최신화 (새 과목 추가)
        Main.professorList.get(sel).addSubject(s);
        PersonalDB.writePersonalInfo(Main.professorList.get(sel));

        // 과목별 DB 초기화
        lectDB.writeDetails(s);

        System.out.println("교과목 등록이 완료되었습니다.");
    }

    // ▶ 과목 삭제 (subjectList에서 제거, 과목DB 파일도 삭제, 연관 학생정보 클린업)
    public void delete_subject() {
        if (Main.subjectList.size() == 0) {
            System.out.println("삭제할 정보가 없습니다.");
            return;
        }

        Scanner input = new Scanner(System.in);
        System.out.println("삭제할 과목의 번호를 입력해주세요");
        for (int i = 0; i < Main.subjectList.size(); i++) {
            System.out.println((i + 1) + ". " + Main.subjectList.get(i).getName());
        }

        while (true) {
            int index = input.nextInt();
            input.nextLine();
            if (index > 0 && index <= Main.subjectList.size()) {
                Subject removed = Main.subjectList.remove(index - 1);
                //제거할 교과목의 객체 선언
                
                // 1. 교과목 목록 최신화
                SubjectDB lectDB = new SubjectDB();
                lectDB.write("subjectList.txt");

                // 2. subject_<과목명>.txt 파일 삭제
                File subjFile = new File("subject_" + removed.getName() + ".txt");
                if (subjFile.exists()) subjFile.delete();

                // 3. 교수 개인 DB의 교과목 목록에서 삭제
                for (Professor p : Main.professorList) {
                    p.getSubjects().removeIf(sub -> sub.getName().equals(removed.getName()));
                    PersonalDB.writePersonalInfo(p);
                }
                // 4. 학생 개인 DB의 교과목 목록에서 삭제
                for (Student st : Main.studentList) {
                    st.getSubjects().removeIf(sub -> sub.getName().equals(removed.getName()));
                    PersonalDB.writePersonalInfo(st);
                }
                return;
            } else {
                System.out.println("잘못 입력하셨습니다. 다시 입력해주세요.");
            }
        }
    }

    // ▶ 특정 학생의 수강 과목 추가
    public void add_Student() {
        Scanner input = new Scanner(System.in);
        System.out.println("수강 신청할 학생을 선택해주세요");
        for (int i = 0; i < Main.studentList.size(); i++) {
            System.out.println((i + 1) + ". " + Main.studentList.get(i).getName()
                + " | " + Main.studentList.get(i).getid());
        }

        int index_student = input.nextInt() - 1;
        input.nextLine();
        Student new_student = Main.studentList.get(index_student);

        System.out.println("수강 신청할 과목의 번호를 입력해주세요");
        for (int i = 0; i < Main.subjectList.size(); i++) {
            System.out.println((i + 1) + ". " + Main.subjectList.get(i).getName());
        }

        int index_subject = input.nextInt() - 1;
        input.nextLine();
        Subject new_subject = Main.subjectList.get(index_subject);
        //추가 수강할 과목의 객체 선언

        // 1. 과목 객체 내부에도 학생 추가 (원점수 : 0, 결석 : 0, 학점 : N/A)
        new_subject.insert_Student(new_student, 0, 0);
        // 2. 학생 객체의 교과목 리스트에도 추가
        new_student.getSubjects().add(new_subject);

        // 3. 학생 개인 DB 최신화
        PersonalDB.writePersonalInfo(new_student);

        System.out.println("수강정정 완료!");
    }

    @Override
    public void menu() {
        Scanner input = new Scanner(System.in);

        while (true) {
            System.out.println("원하시는 메뉴를 입력해주세요");
            System.out.println("|| 1. 사용자 추가 | 2. 사용자 삭제 | 3. 사용자 정보 수정 | 4. 수강정정 || ");
            System.out.println("|| 5. 새 교과목 등록 | 6. 교과목 삭제 | 7. 로그아웃 ||");
            int selection = input.nextInt();
            input.nextLine();

            switch (selection) {
                case 1:
                    register();
                    break;
                case 2:
                    delete();
                    break;
                case 3:
                    changing();
                    break;
                case 4:
                    add_Student();
                    break;
                case 5:
                    new_subject();
                    break;
                case 6:
                    delete_subject();
                    break;
                case 7:
                    System.out.println("로그아웃 완료!");
                    return;
                default:
                    System.out.println("잘못 입력하셨습니다.");
                    break;
            }
        }
    }
}