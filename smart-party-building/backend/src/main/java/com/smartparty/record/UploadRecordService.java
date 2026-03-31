package com.smartparty.record;

import org.springframework.stereotype.Service;

import java.sql.Timestamp;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.concurrent.atomic.AtomicLong;
import java.util.stream.Collectors;

@Service
public class UploadRecordService {
    private final List<UploadRecord> memory = Collections.synchronizedList(new ArrayList<>());
    private final AtomicLong idGen = new AtomicLong(1);

    public void add(Long userId, String username, String filename, long size, String status, String type, String url) {
        UploadRecord r = new UploadRecord();
        r.setUserId(userId); r.setUsername(username); r.setFilename(filename); r.setSize(size);
        r.setStatus(status); r.setType(type); r.setUrl(url);
        r.setTime(new Timestamp(System.currentTimeMillis()));
        r.setId(idGen.getAndIncrement()); memory.add(r);
    }

    public List<UploadRecord> pageMy(Long userId, String username, String status, String type, String keyword, Long start, Long end, int page, int size) {
        List<UploadRecord> list = filter(memory, userId, username, status, type, keyword, start, end);
        return paginate(list, page, size);
    }

    public List<UploadRecord> pageAdmin(Long userId, String username, String status, String type, String keyword, Long start, Long end, int page, int size) {
        List<UploadRecord> list = filter(memory, userId, username, status, type, keyword, start, end);
        return paginate(list, page, size);
    }

    public List<UploadRecord> listAdmin(Long userId, String username, String status, String type, String keyword, Long start, Long end) {
        return filter(memory, userId, username, status, type, keyword, start, end);
    }

    private List<UploadRecord> filter(List<UploadRecord> src, Long userId, String username, String status, String type, String keyword, Long start, Long end) {
        return src.stream()
                .filter(r -> userId == null || (r.getUserId() != null && r.getUserId().equals(userId)))
                .filter(r -> username == null || username.isEmpty() || username.equals(r.getUsername()))
                .filter(r -> status == null || status.isEmpty() || status.equals(r.getStatus()))
                .filter(r -> type == null || type.isEmpty() || (r.getType() != null && r.getType().toLowerCase().startsWith(type.toLowerCase())))
                .filter(r -> keyword == null || keyword.isEmpty() || (r.getFilename() != null && r.getFilename().toLowerCase().contains(keyword.toLowerCase())))
                .filter(r -> start == null || (r.getTime() != null && r.getTime().getTime() >= start))
                .filter(r -> end == null || (r.getTime() != null && r.getTime().getTime() <= end))
                .sorted((a,b)->Long.compare(b.getTime()!=null?b.getTime().getTime():0, a.getTime()!=null?a.getTime().getTime():0))
                .collect(Collectors.toList());
    }

    private List<UploadRecord> paginate(List<UploadRecord> list, int page, int size) {
        int from = Math.max(0, (page-1)*size);
        int to = Math.min(list.size(), from + size);
        return list.subList(from, to);
    }

    public int backfillUserId(com.smartparty.user.UserService userService) {
        int count = 0;
        synchronized (memory) {
            for (UploadRecord r : memory) {
                if (r.getUserId() == null) {
                    Long id = null;
                    if (r.getUsername() != null && r.getUsername().matches("\\d{11}")) {
                        id = Long.parseLong(r.getUsername());
                    } else {
                        com.smartparty.user.User u = userService.findByUsername(r.getUsername());
                        if (u != null) id = u.getId();
                    }
                    if (id != null) { r.setUserId(id); count++; }
                }
            }
        }
        return count;
    }

    public int deleteByUser(Long userId, String username) {
        int before = memory.size();
        synchronized (memory) {
            memory.removeIf(r -> (userId != null && userId.equals(r.getUserId())) || (username != null && username.equals(r.getUsername())));
        }
        return before - memory.size();
    }

    public boolean removeOwn(Long id, String username) {
        synchronized (memory) {
            for (int i = 0; i < memory.size(); i++) {
                UploadRecord r = memory.get(i);
                if (r.getId().equals(id) && username.equals(r.getUsername())) { memory.remove(i); return true; }
            }
        }
        return false;
    }

    public boolean removeAdmin(Long id) {
        synchronized (memory) {
            for (int i = 0; i < memory.size(); i++) {
                UploadRecord r = memory.get(i);
                if (r.getId().equals(id)) { memory.remove(i); return true; }
            }
        }
        return false;
    }
}
