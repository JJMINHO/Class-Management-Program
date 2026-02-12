import java.io.*;
import java.util.*;

public class PersonalDB {

    // 파일 이름 생성: user_<id>.txt
    public static String getFilename(User user) {
        return "user_" + user.getid() + ".txt";
    }

    //개인 DB 만드는 메서드(학생이면 “수강 과목 + 학점” / 교수면 “담당 과목” + 질문 리스트까지 함께 저장
    public static void writePersonalInfo(User user) {
        String filename = getFilename(user);

        try (PrintWriter writer = new PrintWriter(new File(filename))) {
            // ==== 사용자 정보 ====
            writer.println("##USER##");
            writer.println(user.getid() + " " + user.getpw() + " " + user.getName() + " " + user.getEmail());

            // ==== 과목(학생이면 수강 과목+학점, 교수면 담당 과목) ====
            writer.println("##SUBJECTS##");
            if (user instanceof Student) {
                Student s = (Student) user;
                for (Subject subj : s.getSubjects()) {
                    // Student 파일에는 “과목명 학점” 형태로 저장
                    String grade = subj.getGrade(s.getName());
                    if (grade == null) {
                        grade = "N/A";
                    }
                    writer.println(subj.getName() + " " + grade);
                }
            }
            else if (user instanceof Professor) {
                Professor p = (Professor) user;
                for (Subject subj : p.getSubjects()) {
                    // Professor 파일에는 “과목명”만 저장
                    writer.println(subj.getName());
                }
            }

            // ==== 질문 리스트 ====
            writer.println("##QUESTIONS##");
            if (user instanceof Student) {
                Student s = (Student) user;
                for (Questions q : s.getQuestions()) {
                    // Student 파일: title|professor|content|answer
                    writer.println(q.getTitle() + "|" + q.getProfessor() + "|" + q.getContent() + "|" + q.getAnswer());
                }
            }
            else if (user instanceof Professor) {
                Professor p = (Professor) user;
                for (Questions q : p.getQuestions()) {
                    // Professor 파일: title|student|content|answer
                    writer.println(q.getTitle() + "|" + q.getStudentName() + "|" + q.getContent() + "|" + q.getAnswer());
                }
            }
        }
        catch (IOException e) {
            System.out.println("[" + user.getName() + "] 정보 저장 실패: " + e.getMessage());
        }
    }

    //개인 DB를 불러오는 메서드
    public static void readPersonalInfo(User user) {
        String filename = getFilename(user);

        try (Scanner input = new Scanner(new File(filename))) {
            boolean readingSubjects  = false;
            boolean readingQuestions = false;

            // 1) 기존 메모리 초기화
            if (user instanceof Student) {
                ((Student) user).getSubjects().clear();
                ((Student) user).getQuestions().clear();
            }
            else if (user instanceof Professor) {
                ((Professor) user).getSubjects().clear();
                ((Professor) user).getQuestions().clear();
            }

            // 2) 파일에서 한 줄씩 읽으며 "Subjects" or "Questions" 블록 복원
            while (input.hasNextLine()) {
                String line = input.nextLine().trim();

                if (line.equals("##SUBJECTS##")) {
                    readingSubjects  = true;   // 과목 파트 시작
                    readingQuestions = false;
                    continue;
                }
                else if (line.equals("##QUESTIONS##")) {
                    readingSubjects  = false;
                    readingQuestions = true;   // 질문 파트 시작
                    continue;
                }

                if (readingSubjects) {
                    //   과목(Subjects) 복원 => Student 파일: "과목명 학점" / Professor 파일: "과목명"
                    String[] parts = line.split("\\s+");
                    if (parts.length >= 1) {
                        String subjName = parts[0];
                        Subject subjObj = SubjectDB.findSubjectByName(subjName);
                        if (subjObj != null) {
                            if (user instanceof Student) {
                                ((Student) user).addSubject(subjObj);
                            } else if (user instanceof Professor) {
                                ((Professor) user).addSubject(subjObj);
                            }
                        }
                    }
                }
                else if (readingQuestions) {
                    //    질문(Questions) 복원 => Student 파일: title|professor|content|answer
                    //                         => Professor 파일: title|student|content|answer
                    String[] data = line.split("\\|", -1);
                    if (data.length >= 4) {
                        if (user instanceof Student) {
                            // data[0]=title, data[1]=professor, data[2]=content, data[3]=answer
                            Questions q = new Questions(
                                data[0],          // title
                                data[1],          // professor
                                data[2],          // content
                                user.getName(),   // student (현재 user)
                                data[3]           // answer
                            );
                            ((Student) user).getQuestions().add(q);
                        } else if (user instanceof Professor) {
                            // data[0]=title, data[1]=student, data[2]=content, data[3]=answer
                            Questions q = new Questions(
                                data[0],            // title
                                user.getName(),     // professor (현재 user)
                                data[2],            // content
                                data[1],            // student
                                data[3]             // answer
                            );
                            ((Professor) user).getQuestions().add(q);
                        }
                    }
                }
            }
        }
        catch (FileNotFoundException e) {
            // 파일이 없으면 최초 실행 시 등 무시
        }
    }

    // 과목 이름으로 Main.subjectList에서 Subject 객체 찾기
    public static Subject findSubjectByName(String name) {
        for (Subject s : Main.subjectList) {
            if (s.getName().equals(name)) {
                return s;  // 이름이 일치하는 Subject 반환
            }
        }
        return null;
    }
}