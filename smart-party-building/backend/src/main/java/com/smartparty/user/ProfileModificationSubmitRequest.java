package com.smartparty.user;

import java.util.List;
import java.util.Map;

public class ProfileModificationSubmitRequest {
    private String reason;
    private Map<String, String> changes;
    private List<Map<String, Object>> attachments;

    public String getReason() {
        return reason;
    }

    public void setReason(String reason) {
        this.reason = reason;
    }

    public Map<String, String> getChanges() {
        return changes;
    }

    public void setChanges(Map<String, String> changes) {
        this.changes = changes;
    }

    public List<Map<String, Object>> getAttachments() {
        return attachments;
    }

    public void setAttachments(List<Map<String, Object>> attachments) {
        this.attachments = attachments;
    }
}
