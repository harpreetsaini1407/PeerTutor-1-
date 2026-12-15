package service;

import model.TutoringSession;
import model.User;
import java.io.*;
import java.util.*;
import java.util.stream.Collectors;

public class PeerTutorService {
    private Map<String, User> userRegistry = new HashMap<>();
    private Map<String, List<User>> skillDirectory = new HashMap<>();
    private List<TutoringSession> sessionLogs = new ArrayList<>();

    private static final int KARMA_PER_SESSION = 10;
    private static final String STORAGE_FILE = "peertutor_db.ser";

    public PeerTutorService() {
        loadFromDisk();
        if (userRegistry.isEmpty()) {
            seedSampleData();
        }
    }

    private void seedSampleData() {
        registerStudent("S101", "Aarav Sharma", "CSE", "Mon-Fri 5PM-7PM", Arrays.asList("java", "dsa", "sql"));
        registerStudent("S102", "Priya Verma", "ECE", "Weekends 10AM-2PM", Arrays.asList("python", "matlab", "circuits"));
        registerStudent("S103", "Rohan Mehta", "IT", "Tue & Thu 4PM-6PM", Arrays.asList("java", "web dev", "react"));
    }

    public String registerStudent(String id, String name, String dept, String availability, List<String> skills) {
        String cleanId = id.trim().toUpperCase();
        if (userRegistry.containsKey(cleanId)) {
            return "Error: Student ID " + cleanId + " already exists.";
        }
        User user = new User(cleanId, name, dept, availability);
        for (String s : skills) {
            user.addSkill(s);
            skillDirectory.computeIfAbsent(s.trim().toLowerCase(), k -> new ArrayList<>()).add(user);
        }
        userRegistry.put(cleanId, user);
        saveToDisk();
        return "Success: Registered " + user.getName() + " (Free: " + user.getAvailability() + ") with 50 Karma.";
    }

    public List<User> searchTutorsBySkill(String skill) {
        List<User> matches = skillDirectory.getOrDefault(skill.trim().toLowerCase(), Collections.emptyList());
        return matches.stream()
                .sorted(Comparator.comparingDouble(User::getAverageRating).reversed())
                .collect(Collectors.toList());
    }

    public String bookSession(String learnerId, String tutorId, String skill) {
        User learner = userRegistry.get(learnerId.trim().toUpperCase());
        User tutor = userRegistry.get(tutorId.trim().toUpperCase());

        if (learner == null || tutor == null) return "Error: Invalid Learner or Tutor ID.";
        if (learner.getStudentId().equals(tutor.getStudentId())) return "Error: Cannot book yourself.";
        if (!tutor.getSkillsOffered().contains(skill.trim().toLowerCase())) {
            return "Error: Tutor does not teach " + skill;
        }
        if (learner.getKarmaBalance() < KARMA_PER_SESSION) {
            return "Error: Insufficient Karma (Need " + KARMA_PER_SESSION + " pts). Teach a skill to earn more!";
        }

        String sessionId = "SES-" + (1000 + sessionLogs.size() + 1);
        TutoringSession session = new TutoringSession(sessionId, learner.getStudentId(), tutor.getStudentId(), skill);
        sessionLogs.add(session);
        saveToDisk();
        return "Session Booked! ID: " + sessionId + " (Complete it after tutoring to transfer Karma)";
    }

    public String completeAndRateSession(String sessionId, double rating) {
        for (TutoringSession s : sessionLogs) {
            if (s.getSessionId().equalsIgnoreCase(sessionId.trim())) {
                if (s.getStatus() == TutoringSession.Status.COMPLETED) {
                    return "Error: Session is already completed.";
                }
                User learner = userRegistry.get(s.getLearnerId());
                User tutor = userRegistry.get(s.getTutorId());

                if (!learner.debitKarma(KARMA_PER_SESSION)) {
                    return "Error: Learner no longer has enough Karma.";
                }
                tutor.creditKarma(KARMA_PER_SESSION);
                tutor.addRating(rating);
                s.markCompleted(rating);
                saveToDisk();
                return String.format("Completed %s! %d Karma transferred to %s. New Rating: %.1f★",
                        s.getSessionId(), KARMA_PER_SESSION, tutor.getName(), tutor.getAverageRating());
            }
        }
        return "Error: Session ID not found.";
    }

    public Collection<User> getAllUsers() { return userRegistry.values(); }
    public List<TutoringSession> getAllSessions() { return sessionLogs; }

    private void saveToDisk() {
        try (ObjectOutputStream oos = new ObjectOutputStream(new FileOutputStream(STORAGE_FILE))) {
            oos.writeObject(userRegistry);
            oos.writeObject(skillDirectory);
            oos.writeObject(sessionLogs);
        } catch (IOException e) {
            System.err.println("Failed to save data: " + e.getMessage());
        }
    }

    @SuppressWarnings("unchecked")
    private void loadFromDisk() {
        File f = new File(STORAGE_FILE);
        if (!f.exists()) return;
        try (ObjectInputStream ois = new ObjectInputStream(new FileInputStream(f))) {
            userRegistry = (Map<String, User>) ois.readObject();
            skillDirectory = (Map<String, List<User>>) ois.readObject();
            sessionLogs = (List<TutoringSession>) ois.readObject();
        } catch (Exception e) {
            System.err.println("Starting with fresh storage.");
        }
    }
} 