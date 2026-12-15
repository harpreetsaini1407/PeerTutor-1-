package util;

import model.TutoringSession;
import java.io.BufferedWriter;
import java.io.FileWriter;
import java.io.IOException;
import java.util.List;

public class CsvUtil {
    public static void exportSessionsToCsv(List<TutoringSession> sessions, String filePath) throws IOException {
        try (BufferedWriter writer = new BufferedWriter(new FileWriter(filePath))) {
            writer.write("SessionID,Subject,Status");
            writer.newLine();
            for (TutoringSession s : sessions) {
                writer.write(s.getId() + "," + s.getSubject() + "," + s.getStatus());
                writer.newLine();
            }
        }
    }
}