package model;

import java.io.Serializable;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

public class TutoringSession implements Serializable {
    private static final long serialVersionUID = 1L;

    public enum Status { SCHEDULED, COMPLETED }

    private String sessionId;
    private String learnerId;
    private String tutorId;
    private String skill;
    private Status status;
    private double ratingGiven;
    private String timestamp;

    public TutoringSession(String sessionId, String learnerId, String tutorId, String skill) {
        this.sessionId = sessionId;
        this.learnerId = learnerId;
        this.tutorId = tutorId;
        this.skill = skill.toLowerCase();
        this.status = Status.SCHEDULED;
        this.timestamp = LocalDateTime.now().format(DateTimeFormatter.ofPattern("dd-MMM-yyyy HH:mm"));
    }

    public void markCompleted(double rating) {
        this.status = Status.COMPLETED;
        this.ratingGiven = rating;
    }

    public String getSessionId() { return sessionId; }
    public String getLearnerId() { return learnerId; }
    public String getTutorId() { return tutorId; }
    public String getSkill() { return skill; }
    public Status getStatus() { return status; }

    @Override
    public String toString() {
        String ratingText = (status == Status.COMPLETED) ? String.format(" | Rated: %.1f★", ratingGiven) : "";
        return String.format("%s | Skill: %s | Learner: %s -> Tutor: %s | Status: %s (%s)%s",
                sessionId, skill.toUpperCase(), learnerId, tutorId, status, timestamp, ratingText);
    }
}