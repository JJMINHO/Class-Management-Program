import java.io.*;
import java.util.*;

public class SubjectDB extends DB_IO {

    @Override
    public void read(String file_name) {
        try {
            Scanner input = new Scanner(new File(file_name));

            while (input.hasNextLine()) {
                String line = input.nextLine().trim();
                // 한 줄을 읽어와 양쪽 공백을 제거한 후 변수에 저장
                if (line.isEmpty()) continue;  // 빈 줄은 건너뜀

                String[] data = line.split("\\s+"); 
                // 공백(스페이스, 탭 등) 하나 이상을 기준으로 문자열을 나눠 배열로 저장
                if (data.length == 4) {
                    String name      = data[0];                   // 과목 이름
                    String professor = data[1];                   // 담당 교수 이름
                    int code         = Integer.parseInt(data[2]); // 과목 코드
                    int credit       = Integer.parseInt(data[3]); // 학점 수

                    Subject lecture = new Subject(name, professor, code, credit);
                    Main.subjectList.add(lecture);  // Main.subjectList에 새 과목 추가
                }
            }
            input.close();
        } catch (IOException e) {
            System.out.println("교과목 정보를 불러오는데 실패했습니다. (" + e.getMessage() + ")");
        }
    }
    // 교과목 목록 파일을 읽어 Main.subjectList에 Subject 객체 추가

    @Override
    public void write(String file_name) {
        try {
            PrintWriter writer = new PrintWriter(new File(file_name));
            for (Subject lecture : Main.subjectList) {
                writer.println(
                    lecture.getName() + " " +
                    lecture.getProfessor() + " " +
                    lecture.getCode() + " " +
                    lecture.getcredit()
                );  // 과목명, 담당교수, 코드, 학점 순서로 한 줄에 출력
            }
            writer.close();
        } catch (IOException e) {
            System.out.println("교과목 데이터를 저장하는 데 실패했습니다. (" + e.getMessage() + ")");
        }
    }
    // Main.subjectList를 지정된 파일에 저장

    public void readDetails(Subject lecture) {
        String fileName = "subject_" + lecture.getName() + ".txt";
        try (Scanner input = new Scanner(new File(fileName))) {
            boolean readingStudents = false;
            boolean readingNotices  = false;

            while (input.hasNextLine()) {
                String line = input.nextLine().trim();
                if (line.equals("##STUDENTS##")) {
                    readingStudents = true;  // 학생 정보 파트 시작
                    readingNotices  = false;
                    continue;
                } else if (line.equals("##NOTICES##")) {
                    readingStudents = false;
                    readingNotices  = true;  // 공지사항 파트 시작
                    continue;
                }

                if (readingStudents) {
                    String[] parts = line.split("\\s+");
                    if (parts.length == 5) {
                        String stuId    = parts[0];                  // 학생 학번
                        String stuName  = parts[1];                  // 학생 이름
                        int rawScore    = Integer.parseInt(parts[2]); // 원점수
                        int absence     = Integer.parseInt(parts[3]); // 결석 횟수
                        String grade    = parts[4];                  // 학점

                        Student targetStudent = null;
                        for (Student s : Main.studentList) {
                            if (s.getid().equals(stuId)) {
                                targetStudent = s;
                                break;
                            }
                        }
                        if (targetStudent != null) {
                            Score sc = new Score(targetStudent, rawScore, absence);
                            sc.setGrade(grade);  // 파일에 저장된 학점 그대로 설정
                            lecture.getScoringList().add(sc);  // Subject 객체에 추가
                        }
                    }

                } else if (readingNotices) {
                    String[] parts = line.split("\\|", 2);
                    if (parts.length == 2) {
                        String title   = parts[0];  // 공지 제목
                        String content = parts[1];  // 공지 내용
                        Notice newNotice = new Notice(title, content);
                        lecture.getNotices().add(newNotice);  // Subject 객체에 공지 추가
                    }
                }
            }
        } catch (FileNotFoundException e) {
            // 과목별 파일이 없으면 새로 생성될 예정이므로 예외 무시
        }
    }
    // 과목별 파일에서 학생 정보(Score)와 공지사항(Notice) 복원

    public void writeDetails(Subject lecture) {
        String fileName = "subject_" + lecture.getName() + ".txt";

        try (PrintWriter writer = new PrintWriter(new File(fileName))) {
            writer.println("##STUDENTS##");
            for (Score sc : lecture.getScoringList()) {
                String stuId   = sc.getStudent().getid();   // 학생 학번
                String stuName = sc.getStudent().getName(); // 학생 이름
                int rawScore   = sc.getScore();             // 원점수
                int absence    = sc.getAbsence();           // 결석 횟수
                String grade   = sc.getGrade();             // 학점
                writer.println(stuId + " " + stuName + " " + rawScore + " " + absence + " " + grade);
                // 한 줄에 "학번 이름 원점수 결석 학점" 형식으로 출력
            }

            writer.println("##NOTICES##");
            for (Notice nt : lecture.getNotices()) {
                writer.println(nt.showtitle() + "|" + nt.contents());
                // 공지사항은 "제목|내용" 형식으로 구분자 '|' 사용
            }
        } catch (IOException e) {
            System.out.println("[" + lecture.getName() + "] 과목 파일 저장 실패: " + e.getMessage());
        }
    }
    // Subject 객체의 세부 정보(학생 성적 및 공지사항)를 파일에 저장

    public static Subject findSubjectByName(String name) {
        for (Subject s : Main.subjectList) {
            if (s.getName().equals(name)) {
                return s;  // 이름이 일치하는 Subject 객체 반환
            }
        }
        return null;
    }
    // Main.subjectList에서 과목 이름으로 Subject 객체 찾기
}