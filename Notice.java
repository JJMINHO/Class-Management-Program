public class Notice {
    private String title; // 공지 제목
    private String content; // 공지 내용

    public Notice(String title, String content) {
        this.title = title;
        this.content = content;
    }

    public String showtitle() {
        return title;
    }
    //공지사항의 제목을 리턴하는 메서드

    public String contents() {
        return content;
    }
    //공지사항의 내용을 리턴하는 메서드
}
