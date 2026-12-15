package service;

import model.TutoringSession;
import java.util.Comparator;
import java.util.List;
import java.util.stream.Collectors;

public class ReportService {
    public List<TutoringSession> getSessionsByStatus(List<TutoringSession> sessions, TutoringSession.Status status) {
        return sessions.stream()
                .filter(s -> s.getStatus() == status)
                .collect(Collectors.toList());
    }

    public List<String> getTopSubjects(List<TutoringSession> sessions, int limit) {
        return sessions.stream()
                .map(TutoringSession::getSubject)
                .distinct()
                .sorted()
                .limit(limit)
                .collect(Collectors.toList());
    }
}