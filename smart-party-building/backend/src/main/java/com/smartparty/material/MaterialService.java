package com.smartparty.material;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@Transactional
public class MaterialService {
    private final MaterialRepository repository;

    public MaterialService(MaterialRepository repository) {
        this.repository = repository;
    }

    public Material save(Material m) {
        return repository.save(m);
    }

    public List<Material> listByUser(String username) {
        List<Material> list = repository.findByUsername(username);
        list.sort((a,b)->Long.compare(b.getId(), a.getId()));
        return list;
    }

    public List<Material> listPending() {
        List<Material> list = repository.findByStatus("待审");
        list.sort((a,b)->Long.compare(b.getId(), a.getId()));
        return list;
    }

    public Material get(Long id) {
        return repository.findById(id).orElse(null);
    }

    public void update(Material m) {
        repository.save(m);
    }

    public int deleteByUser(Long userId, String username) {
        List<Material> toDelete = null;
        if (userId != null) {
            toDelete = repository.findByUserId(userId);
        } else if (username != null) {
            toDelete = repository.findByUsername(username);
        }
        if (toDelete != null && !toDelete.isEmpty()) {
            repository.deleteAll(toDelete);
            return toDelete.size();
        }
        return 0;
    }
}
