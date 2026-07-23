import java.io.File;
import java.io.FileWriter;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.util.Scanner;

public class App {

    Scanner sc = new Scanner(System.in);
    int lastId = 0; // 가장 최근 생성된 명언 번호. 번호 관리
    int lastIndex = 0; // 가장 최근 생성된 명언의 배열 인덱스. 배열 관리
    WiseSaying[] wiseSayings = new WiseSaying[10];

    static final String DB_PATH = "db/wiseSaying";

    public void run() {

        initDb();
        loadLastId();
        loadWiseSayings();

        System.out.println("== 명언 앱 ==");

        String cmd = "";
        while (!cmd.equals("종료")) {
            System.out.print("명령) ");
            cmd = sc.nextLine();

            if (cmd.equals("등록")) {
                actionWrite(); // mac : option + enter, win : alt + enter
            }
            else if (cmd.equals("목록")) {
                actionList();
            }
            else if (cmd.startsWith("삭제")) {
                actionDelete(cmd);
            }
            else if(cmd.startsWith("수정")) {
                actionModify(cmd);
            }else if (cmd.equals("빌드")) {          // ← 추가
                actionBuild();                          // ← 추가
            }
            else if (!cmd.equals("종료")) {
                System.out.println("존재하지 않는 명령어입니다.");
            }
        }
    }

    private void actionModify(String cmd) {
        String strId = cmd.substring(cmd.indexOf("=") + 1).trim();
        int id = Integer.parseInt(strId);

        int targetIdx = -1;

        for(int i = 0; i < lastIndex; i++) {
            WiseSaying w1 = wiseSayings[i];
            if(w1.getId() == id) {
                targetIdx = i;
            }
        }

        if(targetIdx == -1) {
            System.out.println("%d번 명언은 존재하지 않습니다.".formatted(id));
            return;
        }

        //수정 로직
        WiseSaying wiseSaying = wiseSayings[targetIdx];

//        명언(기존) : 과거에 집착하지 마라.
//                명언 : 현재와 자신을 사랑하라.
//                작가(기존) : 작자미상
//        작가 : 홍길동

        System.out.println("명언(기존)): %s".formatted(wiseSaying.getContent()));
        System.out.print("명언 : ");
        String content = sc.nextLine();
        wiseSaying.setContent(content);

        System.out.println("작가(기존) : %s".formatted(wiseSaying.getAuthor()));
        System.out.print("작가 : ");
        String author = sc.nextLine();
        wiseSaying.setAuthor(author);

        saveWiseSaying(wiseSaying);
    }

    private void actionDelete(String cmd) {

        // 삭제?id=4 에서 1만 가져오는 법
        // =까지 자르고, 그 뒤에 있는 1을 가져오기


        String strId = cmd.substring(cmd.indexOf("=") + 1).trim();
        int id = Integer.parseInt(strId);

        int targetIdx = -1;

        for(int i = 0; i < lastIndex; i++) {
            WiseSaying w1 = wiseSayings[i];
            if(w1.getId() == id) {
                targetIdx = i;
            }
        }

        if(targetIdx == -1) {
            System.out.println("%d번 명언은 존재하지 않습니다.".formatted(id));
            return;
        }

        for(int i = targetIdx; i < lastIndex; i++) {
            wiseSayings[i] = wiseSayings[i + 1];
        }
        --lastIndex;
    }

    private void actionList() {
        System.out.println("번호 / 작가 / 명언");
        System.out.println("----------------------");
        for (int i = lastIndex - 1; i >= 0; i--) {
            WiseSaying target = wiseSayings[i];
            System.out.println("%d / %s / %s.".formatted(target.getId(), target.getAuthor(), target.getContent()));
        }
    }

    private WiseSaying write(String content, String author) {
        ++lastId;
        WiseSaying w1 = new WiseSaying(lastId, content, author);
        wiseSayings[lastIndex] = w1;

        ++lastIndex;

        saveWiseSaying(w1);
        saveLastId();
        return w1;
    }

    private void actionWrite() {

        System.out.print("명언 : ");
        String content = sc.nextLine();
        System.out.print("작가 : ");
        String author = sc.nextLine();

        WiseSaying wiseSaying = write(content, author);
        System.out.println("%d번 명언이 등록되었습니다.".formatted(wiseSaying.getId()));
    }
    private void initDb() {
        File dir = new File(DB_PATH);
        if (!dir.exists()) {
            dir.mkdirs();
        }
    }

    private void saveWiseSaying(WiseSaying w) {
        String json = """
                {
                    "id": %d,
                    "content": "%s",
                    "author": "%s"
                }
                """.formatted(w.getId(), w.getContent(), w.getAuthor());

        String filePath = DB_PATH + "/" + w.getId() + ".json";

        try (FileWriter fw = new FileWriter(filePath)) {
            fw.write(json);
        } catch (IOException e) {
            System.out.println("파일 저장 실패: " + e.getMessage());
        }
    }

    private void saveLastId() {
        String filePath = DB_PATH + "/lastId.txt";
        try (FileWriter fw = new FileWriter(filePath)) {
            fw.write(String.valueOf(lastId));
        } catch (IOException e) {
            System.out.println("lastId 저장 실패: " + e.getMessage());
        }
    }

    private void loadLastId() {
        File file = new File(DB_PATH + "/lastId.txt");
        if (!file.exists()) return;

        try {
            String content = Files.readString(Paths.get(file.getPath())).trim();
            if (!content.isEmpty()) {
                lastId = Integer.parseInt(content);
            }
        } catch (IOException e) {
            System.out.println("lastId 로드 실패: " + e.getMessage());
        }
    }

    private void loadWiseSayings() {
        File dir = new File(DB_PATH);
        File[] files = dir.listFiles((d, name) -> name.endsWith(".json"));
        if (files == null) return;

        java.util.Arrays.sort(files, (f1, f2) -> {
            int id1 = Integer.parseInt(f1.getName().replace(".json", ""));
            int id2 = Integer.parseInt(f2.getName().replace(".json", ""));
            return Integer.compare(id1, id2);
        });

        for (File file : files) {
            try {
                String json = Files.readString(Paths.get(file.getPath()));
                WiseSaying w = parseWiseSaying(json);
                wiseSayings[lastIndex] = w;
                lastIndex++;
            } catch (IOException e) {
                System.out.println("파일 로드 실패: " + file.getName());
            }
        }
    }

    private WiseSaying parseWiseSaying(String json) {
        int id = Integer.parseInt(extractValue(json, "id").trim());
        String content = extractValue(json, "content");
        String author = extractValue(json, "author");
        return new WiseSaying(id, content, author);
    }

    private String extractValue(String json, String key) {
        String pattern = "\"" + key + "\"";
        int keyIndex = json.indexOf(pattern);
        int colonIndex = json.indexOf(":", keyIndex);
        int lineEnd = json.indexOf("\n", colonIndex);
        String raw = json.substring(colonIndex + 1, lineEnd).trim();
        raw = raw.replace(",", "");
        raw = raw.replace("\"", "");
        return raw;
    }
    private void actionBuild() {
        StringBuilder sb = new StringBuilder();
        sb.append("[\n");

        for (int i = 0; i < lastIndex; i++) {
            WiseSaying w = wiseSayings[i];

            sb.append("  {\n");
            sb.append("    \"id\": %d,\n".formatted(w.getId()));
            sb.append("    \"content\": \"%s\",\n".formatted(w.getContent()));
            sb.append("    \"author\": \"%s\"\n".formatted(w.getAuthor()));
            sb.append("  }");

            if (i < lastIndex - 1) {
                sb.append(","); // 마지막 항목이 아니면 콤마 추가
            }
            sb.append("\n");
        }

        sb.append("]");

        String filePath = DB_PATH + "/data.json";
        try (FileWriter fw = new FileWriter(filePath)) {
            fw.write(sb.toString());
            System.out.println("data.json 파일의 내용이 갱신되었습니다.");
        } catch (IOException e) {
            System.out.println("빌드 실패: " + e.getMessage());
        }
    }
}