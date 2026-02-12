public abstract class User {
    protected String id; // 이용자의 id
    protected String pwd; // 이용자의 비밀번호
    protected String name; // 이용자의 이름
    protected String email; // 이용자의 이메일

    public User(String id, String pwd, String name, String email) {
        this.id = id;
        this.pwd = pwd;
        this.name = name;
        this.email = email;
    }

    public String getid() {
        return id;
    }
    //이용자 id 반환 메서드

    public String getpw() {
        return pwd;
    }
     //이용자 비밀번호 반환 메서드

    public String getName() {
        return name;
    }
     //이용자 이름 반환 메서드

    public String getEmail() {
        return email;
    }
     //이용자 이메일 반환 메서드

    public abstract void menu();
    // 메뉴선택을 위한 추상메서드
}