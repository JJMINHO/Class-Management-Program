import java.io.*;

public abstract class DB_IO {
    public abstract void read(String file_name);
    public abstract void write(String file_name);
}
//DB input / output 클래스들의 추상클래스 선언