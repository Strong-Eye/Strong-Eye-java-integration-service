package school.sptech.service;

public class JiraIssueResult {
    private final String key;
    private final Long id;

    public JiraIssueResult(String key, Long id) {
        this.key = key;
        this.id = id;
    }

    public String getKey() { return key; }
    public Long getId() { return id; }
}
