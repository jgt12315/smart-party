package com.smartparty.record;

public class UploadRecord {
    private Long id;
    private Long userId;
    private String username;
    private String filename;
    private Long size;
    private String status; // 成功/失败
    private String type;
    private String url;
    private java.sql.Timestamp time;

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public Long getUserId() { return userId; }
    public void setUserId(Long userId) { this.userId = userId; }
    public String getUsername() { return username; }
    public void setUsername(String username) { this.username = username; }
    public String getFilename() { return filename; }
    public void setFilename(String filename) { this.filename = filename; }
    public Long getSize() { return size; }
    public void setSize(Long size) { this.size = size; }
    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }
    public String getType() { return type; }
    public void setType(String type) { this.type = type; }
    public String getUrl() { return url; }
    public void setUrl(String url) { this.url = url; }
    public java.sql.Timestamp getTime() { return time; }
    public void setTime(java.sql.Timestamp time) { this.time = time; }
}
