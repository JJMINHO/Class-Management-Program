import java.io.*;
import java.util.*;

public class UserDB extends DB_IO {
    @Override
    public void read(String file_name) {
        try {
            Scanner input = new Scanner(new File(file_name));

            while (input.hasNextLine()) {
                String line = input.nextLine();
                String[] data = line.split("\\s+"); // 공백을 기준으로 ID, PW, 이름, 이메일 나누기

                if (data.length == 4) {
                    // 학생 ID 길이 8, 교수 ID 길이 5
                    if (data[0].length() == 8) {
                        Student s = new Student(data[0], data[1], data[2], data[3]);
                        Main.userList.add(s);      // 전체 이용자 목록에 학생 추가
                        Main.studentList.add(s);   // 학생 전용 목록에 추가
                    } else if (data[0].length() == 5) {
                        Professor p = new Professor(data[0], data[1], data[2], data[3]);
                        Main.userList.add(p);         // 전체 이용자 목록에 교수 추가
                        Main.professorList.add(p);    // 교수 전용 목록에 추가
                    }
                }
            }
            input.close();
        } catch (IOException e) {
            System.out.println("이용자 정보를 불러오는데 실패했습니다. (" + e.getMessage() + ")");
        }
    }
    // studentList.txt 혹은 professorList.txt 파일을 읽어와 User, Student, Professor 객체 생성 후 리스트에 저장

    @Override
    public void write(String file_name) {
        try {
            if (file_name.equals("studentList.txt")) {
                PrintWriter student_writer = new PrintWriter(new File(file_name));
                for (Student s : Main.studentList) {
                    student_writer.println(
                        s.getid() + " " + s.getpw() + " " + s.getName() + " " + s.getEmail()
                    ); // 학생 정보(ID PW 이름 이메일)를 한 줄씩 출력
                }
                student_writer.close();
            } else if (file_name.equals("professorList.txt")) {
                PrintWriter professor_writer = new PrintWriter(new File(file_name));
                for (Professor p : Main.professorList) {
                    professor_writer.println(
                        p.getid() + " " + p.getpw() + " " + p.getName() + " " + p.getEmail()
                    ); // 교수 정보(ID PW 이름 이메일)를 한 줄씩 출력
                }
                professor_writer.close();
            } else if (file_name.equals("userList.txt")) {
                PrintWriter writer = new PrintWriter(new File(file_name));
                for (User person : Main.userList) {
                    writer.println(
                        person.getid() + " " + person.getpw() + " " + person.getName() + " " + person.getEmail()
                    ); // 모든 이용자 정보(ID PW 이름 이메일)를 한 줄씩 출력
                }
                writer.close(); // 스트림을 닫아 파일 리소스 해제
            }
        } catch (IOException e) {
            System.out.println("이용자 데이터 저장 중 오류 발생. (" + e.getMessage() + ")");
        }
    }
    // Main.userList, Main.studentList, Main.professorList 내용을 대응하는 파일에 저장
}