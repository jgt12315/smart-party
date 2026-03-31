package com.smartparty.user;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import jakarta.annotation.PostConstruct;
import java.io.*;
import java.nio.charset.StandardCharsets;
import java.sql.Timestamp;
import java.util.*;
import java.util.stream.Collectors;

@Service
@Transactional
public class UserService {
    private final UserRepository repository;
    private final UserDetailsRepository detailsRepository;
    private final BCryptPasswordEncoder encoder = new BCryptPasswordEncoder();

    @Value("${upload.path}")
    private String uploadPath;

    public UserService(UserRepository repository, UserDetailsRepository detailsRepository) {
        this.repository = repository;
        this.detailsRepository = detailsRepository;
    }

    private File dataFile() { return new File(uploadPath, "users.csv"); }

    @PostConstruct
    public void init() {
        if (repository.count() == 0) {
            File f = dataFile();
            if (f.exists()) {
                List<User> usersToSave = new ArrayList<>();
                try (BufferedReader br = new BufferedReader(new InputStreamReader(new FileInputStream(f), StandardCharsets.UTF_8))) {
                    String line;
                    while ((line = br.readLine()) != null) {
                        String[] p = line.split(",", -1);
                        if (p.length < 5) continue;
                        try {
                            User u = new User();
                            u.setId(Long.parseLong(p[0]));
                            u.setUsername(p[1]);
                            u.setName(p[2]);
                            u.setPasswordHash(p[3]);
                            u.setRole(p[4]);
                            u.setBranch(p.length > 5 ? p[5] : null);
                            u.setStudentNumberHash(p.length > 6 ? p[6] : null);
                            u.setClassName(p.length > 7 ? p[7] : null);
                            u.setMajor(p.length > 8 ? p[8] : null);
                            u.setPolitic(p.length > 9 ? p[9] : null);
                            u.setProfileCompleted(p.length > 10 && "true".equalsIgnoreCase(p[10]));
                            u.setDeactivated(p.length > 11 && "true".equalsIgnoreCase(p[11]));
                            u.setDeactivatedAt(p.length > 12 ? p[12] : null);
                            u.setRegisteredAt(p.length > 13 ? p[13] : null);
                            u.setLastLoginAt(p.length > 14 ? p[14] : null);
                            u.setContact(p.length > 15 ? p[15] : null);
                            usersToSave.add(u);
                        } catch (Exception e) {
                            // ignore bad lines
                        }
                    }
                    if (!usersToSave.isEmpty()) {
                        repository.saveAll(usersToSave);
                        org.slf4j.LoggerFactory.getLogger(UserService.class).info("Migrated {} users from CSV to DB", usersToSave.size());
                    }
                } catch (Exception e) {
                    org.slf4j.LoggerFactory.getLogger(UserService.class).error("Migration failed", e);
                }
            }
        }
        
        // Ensure admin exists
        if (repository.findByUsername("admin").isEmpty()) {
            User admin = new User();
            admin.setUsername("admin");
            admin.setName("System Administrator");
            admin.setPasswordHash(encoder.encode("admin123"));
            admin.setRole("ADMIN");
            admin.setProfileCompleted(true);
            admin.setRegisteredAt(new Timestamp(System.currentTimeMillis()).toString());
            repository.save(admin);
            org.slf4j.LoggerFactory.getLogger(UserService.class).info("Created default admin user");
        }
    }

    public boolean exists(Long id) { return repository.existsById(id); }
    public boolean existsUsername(String username) { if (username == null) return false; return repository.findByUsername(username).isPresent(); }
    public User findById(Long id) { return repository.findById(id).orElse(null); }
    public User findByUsername(String username) { return repository.findByUsername(username).orElse(null); }
    public List<User> listAll() { return repository.findAll(); }

    public List<User> listFiltered(String q, Long start, Long end, String status) {
        List<User> list = repository.findAll();
        list.sort(Comparator.comparing(User::getId));
        return list.stream()
                .filter(u -> q == null || q.isEmpty() ||
                        (u.getUsername()!=null && u.getUsername().contains(q)) ||
                        (u.getName()!=null && u.getName().contains(q)) ||
                        (u.getBranch()!=null && u.getBranch().contains(q)) ||
                        (String.valueOf(u.getId()).contains(q)))
                .filter(u -> status == null || status.isEmpty() ||
                        ("active".equalsIgnoreCase(status) && !u.isDeactivated()) ||
                        ("disabled".equalsIgnoreCase(status) && u.isDeactivated()))
                .filter(u -> start == null || (u.getRegisteredAt()!=null && parseTs(u.getRegisteredAt())>=start))
                .filter(u -> end == null || (u.getRegisteredAt()!=null && parseTs(u.getRegisteredAt())<=end))
                .collect(Collectors.toList());
    }

    private long parseTs(String s) {
        try { return java.sql.Timestamp.valueOf(s).getTime(); } catch (Exception e) { return 0L; }
    }

    public List<User> paginate(List<User> list, int page, int size) {
        int from = Math.max(0, (page-1)*size);
        int to = Math.min(list.size(), from + size);
        if (from >= list.size()) return Collections.emptyList();
        return list.subList(from, to);
    }

    public void register(Long id, String username, String name, String rawPassword, String major, String className) {
        if (username == null || name == null || rawPassword == null) throw new IllegalArgumentException("invalid");
        if (existsUsername(username)) throw new IllegalStateException("exists");
        User u = new User();
        u.setUsername(username);
        u.setName(name);
        u.setPasswordHash(encoder.encode(rawPassword));
        u.setRole("USER");
        u.setMajor(major);
        u.setClassName(className);
        u.setRegisteredAt(new Timestamp(System.currentTimeMillis()).toString());
        repository.save(u);
    }

    public void save(User user) {
        repository.save(user);
    }

    public boolean deleteById(Long id) {
        if (id == null) return false;
        Optional<User> opt = repository.findById(id);
        if (opt.isPresent()) {
            User removed = opt.get();
            repository.delete(removed);
            try { detailsRepository.deleteByUserId(id); } catch (Exception ignored) {}
            logChange(id, "delete", Map.of(
                    "name", removed.getName() != null ? removed.getName() : "",
                    "className", removed.getClassName() != null ? removed.getClassName() : "",
                    "branch", removed.getBranch() != null ? removed.getBranch() : "",
                    "politic", removed.getPolitic() != null ? removed.getPolitic() : ""
            ), Map.of("deleted", "true"));
            return true;
        }
        return false;
    }

    public boolean matches(User u, String rawPassword) { return u != null && encoder.matches(rawPassword, u.getPasswordHash()); }

    public void assignBranch(Long id, String branch) {
        repository.findById(id).ifPresent(u -> {
            u.setBranch(branch);
            repository.save(u);
        });
    }

    public void assignBranchBulk(List<Long> ids, String branch) {
        if (ids == null) return;
        List<User> users = repository.findAllById(ids);
        users.forEach(u -> u.setBranch(branch));
        repository.saveAll(users);
    }

    public boolean existsStudentNumberHash(String studentNumberHash) {
        if (studentNumberHash == null) return false;
        return repository.existsByStudentNumberHash(studentNumberHash);
    }

    private String sha256(String s) {
        try {
            java.security.MessageDigest md = java.security.MessageDigest.getInstance("SHA-256");
            byte[] b = md.digest(s.getBytes(StandardCharsets.UTF_8));
            StringBuilder sb = new StringBuilder();
            for (byte x : b) sb.append(String.format("%02x", x));
            return sb.toString();
        } catch (Exception e) { return null; }
    }

    public void submitProfile(Long id, String studentNumber, String name, String major, String className, String branch, String politic) {
        User u = repository.findById(id).orElseThrow(() -> new IllegalStateException("user not found"));
        String hash = sha256(studentNumber);
        
        Optional<User> other = repository.findByStudentNumberHash(hash);
        if (other.isPresent() && !other.get().getId().equals(id)) {
            throw new IllegalStateException("student number exists");
        }
        
        u.setStudentNumberHash(hash);
        u.setName(name);
        u.setMajor(major);
        u.setClassName(className);
        u.setBranch(branch);
        u.setPolitic(politic);
        u.setProfileCompleted(true);
        repository.save(u);
        
        Map<String, String> changes = new HashMap<>();
        changes.put("name", name); changes.put("major", major); changes.put("className", className); changes.put("branch", branch); changes.put("politic", politic);
        logChange(id, "submit", null, changes);
    }

    public void submitProfileDetails(Long id, UserDetails d) {
        if (id == null) throw new IllegalStateException("user not found");
        d.setUserId(id);
        detailsRepository.findByUserId(id).ifPresentOrElse(existing -> {
            existing.setGender(d.getGender());
            existing.setNation(d.getNation());
            existing.setNativeProvince(d.getNativeProvince());
            existing.setNativeCity(d.getNativeCity());
            existing.setNativeDistrict(d.getNativeDistrict());
            existing.setIdCard(d.getIdCard());
            existing.setBirthday(d.getBirthday());
            existing.setPhone(d.getPhone());
            existing.setHomeAddress(d.getHomeAddress());
            existing.setLeagueMember(d.getLeagueMember());
            existing.setPartyPost(d.getPartyPost());
            existing.setJoinPartyTime(d.getJoinPartyTime());
            existing.setExtraInfo(d.getExtraInfo());
            detailsRepository.save(existing);
        }, () -> detailsRepository.save(d));
    }

    public java.util.Optional<UserDetails> findDetailsByUserId(Long id) {
        if (id == null) return java.util.Optional.empty();
        return detailsRepository.findByUserId(id);
    }

    public void updateProfile(Long id, Map<String, String> changes) {
        User u = repository.findById(id).orElseThrow(() -> new IllegalStateException("user not found"));
        Map<String, String> before = new HashMap<>();
        before.put("name", u.getName()); before.put("major", u.getMajor()); before.put("className", u.getClassName()); before.put("branch", u.getBranch()); before.put("politic", u.getPolitic());
        
        if (changes.containsKey("name")) u.setName(changes.get("name"));
        if (changes.containsKey("major")) u.setMajor(changes.get("major"));
        if (changes.containsKey("className")) u.setClassName(changes.get("className"));
        if (changes.containsKey("branch")) u.setBranch(changes.get("branch"));
        if (changes.containsKey("politic")) u.setPolitic(changes.get("politic"));
        
        repository.save(u);
        logChange(id, "update", before, changes);
    }

    public void deactivate(Long id, String rawPassword) {
        User u = repository.findById(id).orElseThrow(() -> new IllegalStateException("user not found"));
        if (!matches(u, rawPassword)) throw new IllegalStateException("invalid password");
        u.setDeactivated(true);
        u.setDeactivatedAt(new Timestamp(System.currentTimeMillis()).toString());
        u.setName(null);
        u.setClassName(null);
        u.setBranch(null);
        u.setPolitic(null);
        repository.save(u);
        logChange(id, "deactivate", Map.of("name", u.getName()!=null?u.getName():"", "className", u.getClassName()!=null?u.getClassName():""), Map.of("deactivated", "true"));
    }

    public void touchLogin(Long id) { 
        repository.findById(id).ifPresent(u -> {
            u.setLastLoginAt(new Timestamp(System.currentTimeMillis()).toString());
            repository.save(u);
        });
    }

    private void logChange(Long id, String action, Map<String, String> before, Map<String, String> after) {
        File log = new File(uploadPath, "user_changes.log");
        try (BufferedWriter bw = new BufferedWriter(new OutputStreamWriter(new FileOutputStream(log, true), StandardCharsets.UTF_8))) {
            String ts = new Timestamp(System.currentTimeMillis()).toString();
            bw.write(ts + ", id=" + id + ", action=" + action + ", before=" + String.valueOf(before) + ", after=" + String.valueOf(after));
            bw.newLine();
        } catch (IOException ignored) {}
    }
    
    public Map<String, String> backup() {
        String ts = new java.text.SimpleDateFormat("yyyyMMdd_HHmmss").format(new java.util.Date());
        File dir = new File(uploadPath, "backups"); if (!dir.exists()) dir.mkdirs();
        File usersCsv = new File(dir, "users_"+ts+".csv");
        File detailsCsv = new File(dir, "user_details_"+ts+".csv");
        try (BufferedWriter uw = new BufferedWriter(new OutputStreamWriter(new FileOutputStream(usersCsv), StandardCharsets.UTF_8))) {
            uw.write("id,username,name,role,branch,className,major,politic,profileCompleted,deactivated,registeredAt,lastLoginAt\n");
            for (User u : repository.findAll()) {
                uw.write(String.join(",",
                        String.valueOf(u.getId()),
                        safe(u.getUsername()),
                        safe(u.getName()),
                        safe(u.getRole()),
                        safe(u.getBranch()),
                        safe(u.getClassName()),
                        safe(u.getMajor()),
                        safe(u.getPolitic()),
                        String.valueOf(u.isProfileCompleted()),
                        String.valueOf(u.isDeactivated()),
                        safe(u.getRegisteredAt()),
                        safe(u.getLastLoginAt())
                ));
                uw.newLine();
            }
        } catch (IOException e) { throw new RuntimeException(e); }
        try (BufferedWriter dw = new BufferedWriter(new OutputStreamWriter(new FileOutputStream(detailsCsv), StandardCharsets.UTF_8))) {
            dw.write("id,userId,gender,nation,province,city,district,idCard,birthday,phone,homeAddress,leagueMember\n");
            for (UserDetails d : detailsRepository.findAll()) {
                dw.write(String.join(",",
                        String.valueOf(d.getId()),
                        String.valueOf(d.getUserId()),
                        safe(d.getGender()),
                        safe(d.getNation()),
                        safe(d.getNativeProvince()),
                        safe(d.getNativeCity()),
                        safe(d.getNativeDistrict()),
                        maskIdCard(d.getIdCard()),
                        safe(d.getBirthday()),
                        maskPhone(d.getPhone()),
                        safe(d.getHomeAddress()),
                        String.valueOf(Boolean.TRUE.equals(d.getLeagueMember()))
                ));
                dw.newLine();
            }
        } catch (IOException e) { throw new RuntimeException(e); }
        return Map.of("users", usersCsv.getAbsolutePath(), "details", detailsCsv.getAbsolutePath());
    }

    private String safe(String s) { return s==null?"":s.replace("\n"," ").replace("\r"," "); }
    private String maskIdCard(String s) { if (s==null||s.length()<6) return ""; return s.substring(0,6)+"********"+s.substring(s.length()-4); }
    private String maskPhone(String s) { if (s==null||s.length()<7) return ""; return s.substring(0,3)+"****"+s.substring(s.length()-4); }
    
    public Map<String, Object> scanDuplicates(boolean repair) {
        return Map.of("dupIds", Collections.emptyMap(), "dupUsers", Collections.emptyMap());
    }
}
